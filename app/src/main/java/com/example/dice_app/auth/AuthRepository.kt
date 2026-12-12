package com.example.dice_app.auth

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.util.Patterns
import androidx.compose.runtime.Immutable
import com.example.dice_app.BuildConfig
import com.example.dice_app.model.DiceSampleData
import com.example.dice_app.model.StudentProfile
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

sealed class AuthResult {
    data class Success(val email: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

enum class ThemeMode(val label: String) {
    SYSTEM("Follow Device"),
    LIGHT("Light"),
    DARK("Obsidian Dark")
}

@Immutable
data class AppPreferences(
    val playIntroOnLaunch: Boolean = true,
    val showQuickNavOnHome: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

object AuthRepository {
    private const val ALLOWED_DOMAIN = "@chitkara.edu.in"

    // Replace with your Supabase Project URL and Anon Key from:
    // Supabase Dashboard -> Project Settings -> API
    internal val SUPABASE_URL: String get() = BuildConfig.SUPABASE_URL
    internal val SUPABASE_ANON_KEY: String get() = BuildConfig.SUPABASE_ANON_KEY

    private const val PREFS_NAME = "dice_supabase_auth"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_ONBOARDED = "onboarding_completed"
    private const val KEY_VERIFIED = "identity_verified"
    private const val KEY_FULL_NAME = "profile_full_name"
    private const val KEY_ROLL_NUMBER = "profile_roll_number"
    private const val KEY_DEPARTMENT = "profile_department"
    private const val KEY_ACADEMIC_YEAR = "profile_academic_year"
    private const val KEY_SEMESTER = "profile_semester"
    private const val KEY_CAMPUS = "profile_campus"
    private const val KEY_INTERESTS = "profile_interests"
    private const val KEY_CLUB = "profile_club"
    private const val KEY_RESIDENCE_TYPE = "profile_residence_type"
    private const val KEY_PREF_INTRO = "app_pref_intro"
    private const val KEY_PREF_QUICKNAV = "app_pref_quicknav"
    private const val KEY_PREF_DARK_MODE = "app_pref_dark_mode"
    private const val KEY_PREF_THEME_MODE = "app_pref_theme_mode"

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var prefs: SharedPreferences? = null
    @Volatile
    private var suspendedMessage: String? = null

    fun consumeSuspensionMessage(): String? {
        val msg = suspendedMessage
        suspendedMessage = null
        return msg
    }

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    fun isAllowedChitkaraEmail(rawEmail: String): Boolean {
        val email = rawEmail.trim().lowercase()
        return Patterns.EMAIL_ADDRESS.matcher(email).matches() && email.endsWith(ALLOWED_DOMAIN)
    }

    fun currentUserEmail(): String? {
        val email = prefs?.getString(KEY_USER_EMAIL, null)
        val token = prefs?.getString(KEY_ACCESS_TOKEN, null)
        return if (!email.isNullOrBlank() && !token.isNullOrBlank() && isAllowedChitkaraEmail(email)) {
            email
        } else {
            null
        }
    }

    fun currentAccessToken(): String? = prefs?.getString(KEY_ACCESS_TOKEN, null)

    fun currentUserId(): String? = prefs?.getString(KEY_USER_ID, null)

    /**
     * Verifies against Supabase Auth (`/auth/v1/user`) that the current user still exists
     * and their JWT is still valid. Returns `false` only when Supabase explicitly rejects
     * the session (HTTP 401/403/404); returns `true` on transient network errors so offline
     * usage isn't disrupted.
     */
    fun isSessionStillValid(): Boolean {
        val token = currentAccessToken() ?: return false
        if (!isConfigured()) return true
        return runCatching {
            val connection = (URL("$SUPABASE_URL/auth/v1/user").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("apikey", SUPABASE_ANON_KEY)
                setRequestProperty("Authorization", "Bearer $token")
            }
            val code = connection.responseCode
            if (code in listOf(401, 403, 404)) return@runCatching false
            val isSuspended = fetchAndCacheProfileFromSupabase(
                token,
                currentUserId().orEmpty(),
                currentUserEmail().orEmpty()
            )
            !isSuspended
        }.getOrDefault(true)
    }

    fun signIn(
        rawEmail: String,
        password: String,
        onComplete: (AuthResult) -> Unit
    ) {
        val email = rawEmail.trim().lowercase()
        if (!isAllowedChitkaraEmail(email)) {
            onComplete(AuthResult.Error("Only @chitkara.edu.in emails are allowed."))
            return
        }
        if (password.length < 6) {
            onComplete(AuthResult.Error("Password must be at least 6 characters."))
            return
        }
        if (!isConfigured()) {
            onComplete(AuthResult.Error("Set SUPABASE_URL and SUPABASE_ANON_KEY in AuthRepository.kt."))
            return
        }

        executor.execute {
            try {
                val payload = JSONObject()
                    .put("email", email)
                    .put("password", password)
                val (code, response) = postJson(
                    "$SUPABASE_URL/auth/v1/token?grant_type=password",
                    payload
                )
                val accessToken = response.optString("access_token", "")
                val userObj = response.optJSONObject("user")
                val userId = userObj?.optString("id", "").orEmpty()
                val signedInEmail = userObj?.optString("email", email) ?: email

                var isSuspended = false
                if (code in 200..299 && accessToken.isNotBlank()) {
                    saveSession(accessToken, signedInEmail, userId)
                    isSuspended = fetchAndCacheProfileFromSupabase(accessToken, userId, signedInEmail)
                    if (isSuspended) {
                        signOut()
                    }
                }

                mainHandler.post {
                    if (isSuspended) {
                        onComplete(AuthResult.Error(consumeSuspensionMessage() ?: "Your account has been suspended by DICE Admin."))
                    } else if (code in 200..299 && accessToken.isNotBlank()) {
                        onComplete(AuthResult.Success(signedInEmail))
                    } else {
                        onComplete(AuthResult.Error(extractError(response, "Sign in failed (HTTP $code).")))
                    }
                }
            } catch (e: Exception) {
                mainHandler.post {
                    onComplete(AuthResult.Error(e.localizedMessage ?: "Could not reach Supabase."))
                }
            }
        }
    }

    fun signUp(
        rawEmail: String,
        password: String,
        onComplete: (AuthResult) -> Unit
    ) {
        val email = rawEmail.trim().lowercase()
        if (!isAllowedChitkaraEmail(email)) {
            onComplete(AuthResult.Error("Only @chitkara.edu.in emails are allowed."))
            return
        }
        if (password.length < 6) {
            onComplete(AuthResult.Error("Password must be at least 6 characters."))
            return
        }
        if (!isConfigured()) {
            onComplete(AuthResult.Error("Set SUPABASE_URL and SUPABASE_ANON_KEY in AuthRepository.kt."))
            return
        }

        executor.execute {
            try {
                val payload = JSONObject()
                    .put("email", email)
                    .put("password", password)
                val (code, response) = postJson("$SUPABASE_URL/auth/v1/signup", payload)
                val accessToken = response.optString("access_token", "")
                val userObj = response.optJSONObject("user")
                val userId = userObj?.optString("id", "").orEmpty()
                val createdEmail = userObj?.optString("email", email) ?: email

                mainHandler.post {
                    if (code in 200..299) {
                        if (accessToken.isNotBlank()) {
                            saveSession(accessToken, createdEmail, userId)
                        }
                        onComplete(AuthResult.Success(createdEmail))
                    } else {
                        onComplete(AuthResult.Error(extractError(response, "Account creation failed (HTTP $code).")))
                    }
                }
            } catch (e: Exception) {
                mainHandler.post {
                    onComplete(AuthResult.Error(e.localizedMessage ?: "Could not reach Supabase."))
                }
            }
        }
    }

    fun signOut() {
        prefs?.edit()
            ?.remove(KEY_ACCESS_TOKEN)
            ?.remove(KEY_USER_ID)
            ?.remove(KEY_USER_EMAIL)
            ?.remove(KEY_ONBOARDED)
            ?.remove(KEY_VERIFIED)
            ?.remove(KEY_FULL_NAME)
            ?.remove(KEY_ROLL_NUMBER)
            ?.remove(KEY_DEPARTMENT)
            ?.remove(KEY_ACADEMIC_YEAR)
            ?.remove(KEY_SEMESTER)
            ?.remove(KEY_CAMPUS)
            ?.remove(KEY_INTERESTS)
            ?.remove(KEY_CLUB)
            ?.remove(KEY_RESIDENCE_TYPE)
            ?.apply()
    }

    fun isOnboardingCompleted(): Boolean =
        prefs?.getBoolean(KEY_ONBOARDED, false) ?: false

    fun saveOnboardingProfile(
        email: String,
        fullName: String,
        rollNumber: String,
        department: String,
        academicYear: String,
        semester: String,
        campus: String,
        residenceType: String = "Day Scholar",
        interests: List<String>
    ) {
        prefs?.edit()
            ?.putString(KEY_USER_EMAIL, email)
            ?.putBoolean(KEY_VERIFIED, true)
            ?.putBoolean(KEY_ONBOARDED, true)
            ?.putString(KEY_FULL_NAME, fullName.trim())
            ?.putString(KEY_ROLL_NUMBER, rollNumber.trim())
            ?.putString(KEY_DEPARTMENT, department)
            ?.putString(KEY_ACADEMIC_YEAR, academicYear)
            ?.putString(KEY_SEMESTER, semester)
            ?.putString(KEY_CAMPUS, campus)
            ?.putString(KEY_RESIDENCE_TYPE, residenceType)
            ?.putString(KEY_INTERESTS, interests.joinToString("|"))
            ?.apply()

        upsertProfileToSupabase(
            email = email,
            fullName = fullName.trim(),
            rollNumber = rollNumber.trim(),
            department = department,
            academicYear = academicYear,
            semester = semester,
            campus = campus,
            residenceType = residenceType,
            interests = interests
        )
    }

    fun loadStudentProfile(): StudentProfile {
        val base = DiceSampleData.profile
        val p = prefs ?: return base
        val savedName = p.getString(KEY_FULL_NAME, null)?.takeIf { it.isNotBlank() } ?: return base
        val savedEmail = p.getString(KEY_USER_EMAIL, null) ?: base.email
        val savedRoll = p.getString(KEY_ROLL_NUMBER, null)?.takeIf { it.isNotBlank() } ?: base.rollNumber
        val dept = p.getString(KEY_DEPARTMENT, null) ?: base.department
        val year = p.getString(KEY_ACADEMIC_YEAR, null) ?: base.academicYear
        val sem = p.getString(KEY_SEMESTER, null) ?: base.semester
        val campus = p.getString(KEY_CAMPUS, null) ?: base.campus
        val rawInterests = p.getString(KEY_INTERESTS, null).orEmpty()
        val interests = if (rawInterests.isBlank()) base.interests else rawInterests.split("|").filter { it.isNotBlank() }
        val club = p.getString(KEY_CLUB, null)?.takeIf { it.isNotBlank() } ?: base.club
        val residenceType = p.getString(KEY_RESIDENCE_TYPE, null).orEmpty()
        val parts = savedName.trim().split(Regex("\\s+"))
        val initials = parts.take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "ST" }
        val firstName = parts.firstOrNull() ?: savedName

        return base.copy(
            initials = initials,
            name = savedName,
            firstName = firstName,
            rollNumber = savedRoll,
            email = savedEmail,
            program = "B.E. $dept",
            department = dept,
            academicYear = year,
            semester = sem,
            club = club,
            badgeLabel = "$dept · $year",
            interests = interests,
            isIdentityVerified = p.getBoolean(KEY_VERIFIED, true),
            campus = campus,
            residenceType = residenceType
        )
    }

    fun updatePermittedProfile(
        fullName: String,
        department: String,
        academicYear: String,
        semester: String,
        residenceType: String,
        club: String
    ) {
        prefs?.edit()
            ?.putString(KEY_FULL_NAME, fullName.trim())
            ?.putString(KEY_DEPARTMENT, department)
            ?.putString(KEY_ACADEMIC_YEAR, academicYear)
            ?.putString(KEY_SEMESTER, semester)
            ?.putString(KEY_RESIDENCE_TYPE, residenceType)
            ?.putString(KEY_CLUB, club.trim())
            ?.apply()

        patchProfileInSupabase(
            JSONObject()
                .put("full_name", fullName.trim())
                .put("department", department)
                .put("academic_year", academicYear)
                .put("semester", semester)
                .put("residence_type", residenceType)
                .put("club", club.trim())
        )
    }

    fun updateInterests(interests: List<String>) {
        prefs?.edit()
            ?.putString(KEY_INTERESTS, interests.joinToString("|"))
            ?.apply()

        patchProfileInSupabase(
            JSONObject().put("interests", JSONArray(interests))
        )
    }

    fun loadAppPreferences(): AppPreferences {
        val p = prefs ?: return AppPreferences()
        val savedThemeName = p.getString(KEY_PREF_THEME_MODE, null)
        val themeMode = if (savedThemeName != null) {
            ThemeMode.entries.firstOrNull { it.name == savedThemeName } ?: ThemeMode.SYSTEM
        } else if (p.contains(KEY_PREF_DARK_MODE)) {
            if (p.getBoolean(KEY_PREF_DARK_MODE, false)) ThemeMode.DARK else ThemeMode.LIGHT
        } else {
            ThemeMode.SYSTEM
        }
        return AppPreferences(
            playIntroOnLaunch = p.getBoolean(KEY_PREF_INTRO, true),
            showQuickNavOnHome = p.getBoolean(KEY_PREF_QUICKNAV, true),
            themeMode = themeMode
        )
    }

    fun saveAppPreferences(appPrefs: AppPreferences) {
        prefs?.edit()
            ?.putBoolean(KEY_PREF_INTRO, appPrefs.playIntroOnLaunch)
            ?.putBoolean(KEY_PREF_QUICKNAV, appPrefs.showQuickNavOnHome)
            ?.putString(KEY_PREF_THEME_MODE, appPrefs.themeMode.name)
            ?.apply()
    }

    private fun fetchAndCacheProfileFromSupabase(accessToken: String, userId: String, email: String): Boolean {
        if (!isConfigured()) return false
        var isSuspended = false
        runCatching {
            val queries = buildList {
                if (userId.isNotBlank()) add("profiles?id=eq.$userId&select=*")
                if (email.isNotBlank()) add("profiles?email=eq.${URLEncoder.encode(email.trim().lowercase(), "UTF-8")}&select=*")
            }
            for (query in queries) {
                val connection = (URL("$SUPABASE_URL/rest/v1/$query").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    setRequestProperty("apikey", SUPABASE_ANON_KEY)
                    setRequestProperty("Authorization", "Bearer $accessToken")
                }
                if (connection.responseCode in 200..299) {
                    val text = connection.inputStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                    val arr = if (text.isBlank()) JSONArray() else JSONArray(text)
                    if (arr.length() > 0) {
                        val obj = arr.getJSONObject(0)
                        if (obj.optBoolean("is_suspended", false)) {
                            val reason = obj.optString("suspension_reason", "").trim()
                            suspendedMessage = if (reason.isNotBlank()) {
                                "Account suspended: $reason"
                            } else {
                                "Your account has been suspended by DICE Admin."
                            }
                            isSuspended = true
                            return@runCatching
                        }
                        val fullName = obj.optString("full_name", "").trim()
                        if (fullName.isNotBlank()) {
                            val interestsArr = obj.optJSONArray("interests")
                            val interests = buildList {
                                if (interestsArr != null) {
                                    for (i in 0 until interestsArr.length()) {
                                        val item = interestsArr.optString(i).trim()
                                        if (item.isNotBlank()) add(item)
                                    }
                                }
                            }
                            prefs?.edit()
                                ?.putString(KEY_USER_EMAIL, obj.optString("email", email).ifBlank { email })
                                ?.putBoolean(KEY_VERIFIED, obj.optBoolean("is_verified", true))
                                ?.putBoolean(KEY_ONBOARDED, true)
                                ?.putString(KEY_FULL_NAME, fullName)
                                ?.putString(KEY_ROLL_NUMBER, obj.optString("roll_number", ""))
                                ?.putString(KEY_DEPARTMENT, obj.optString("department", "CSE"))
                                ?.putString(KEY_ACADEMIC_YEAR, obj.optString("academic_year", "2nd Year"))
                                ?.putString(KEY_SEMESTER, obj.optString("semester", "Semester 4"))
                                ?.putString(KEY_CAMPUS, obj.optString("campus", "Chitkara Rajpura Campus"))
                                ?.putString(KEY_CLUB, obj.optString("club", "DICE"))
                                ?.putString(KEY_RESIDENCE_TYPE, obj.optString("residence_type", ""))
                                ?.putString(KEY_INTERESTS, interests.joinToString("|"))
                                ?.apply()
                            return@runCatching
                        }
                    }
                }
            }
        }
        return isSuspended
    }

    private fun upsertProfileToSupabase(
        email: String,
        fullName: String,
        rollNumber: String,
        department: String,
        academicYear: String,
        semester: String,
        campus: String,
        residenceType: String,
        interests: List<String>
    ) {
        val token = currentAccessToken() ?: return
        val userId = currentUserId() ?: return
        if (!isConfigured()) return

        executor.execute {
            runCatching {
                val payload = JSONObject()
                    .put("id", userId)
                    .put("email", email)
                    .put("full_name", fullName)
                    .put("roll_number", rollNumber)
                    .put("department", department)
                    .put("academic_year", academicYear)
                    .put("semester", semester)
                    .put("campus", campus)
                    .put("club", "DICE")
                    .put("residence_type", residenceType)
                    .put("interests", JSONArray(interests))
                    .put("is_verified", true)

                val code = postProfileUpsert(token, payload)
                if (code !in 200..299) {
                    // Retry without residence_type in case 004_add_residence_type.sql hasn't been applied yet
                    payload.remove("residence_type")
                    postProfileUpsert(token, payload)
                }
            }
        }
    }

    private fun postProfileUpsert(token: String, payload: JSONObject): Int {
        val connection = (URL("$SUPABASE_URL/rest/v1/profiles").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("apikey", SUPABASE_ANON_KEY)
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
        }
        connection.outputStream.use { os ->
            os.write(payload.toString().toByteArray(Charsets.UTF_8))
        }
        return connection.responseCode
    }

    private fun patchProfileInSupabase(fields: JSONObject) {
        val token = currentAccessToken() ?: return
        val userId = currentUserId() ?: return
        if (!isConfigured()) return

        executor.execute {
            runCatching {
                val connection = (URL("$SUPABASE_URL/rest/v1/profiles?id=eq.$userId").openConnection() as HttpURLConnection).apply {
                    requestMethod = "PATCH"
                    connectTimeout = 15_000
                    readTimeout = 15_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("apikey", SUPABASE_ANON_KEY)
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Prefer", "return=minimal")
                }
                connection.outputStream.use { os ->
                    os.write(fields.toString().toByteArray(Charsets.UTF_8))
                }
                connection.responseCode
            }
        }
    }

    private fun saveSession(accessToken: String, email: String, userId: String = "") {
        prefs?.edit()
            ?.putString(KEY_ACCESS_TOKEN, accessToken)
            ?.putString(KEY_USER_EMAIL, email)
            ?.apply {
                if (userId.isNotBlank()) putString(KEY_USER_ID, userId)
            }
            ?.apply()
    }

    private fun extractError(response: JSONObject, fallback: String): String {
        return response.optString("msg")
            .ifBlank { response.optString("error_description") }
            .ifBlank { response.optString("message") }
            .ifBlank { fallback }
    }

    private fun isConfigured(): Boolean {
        return !SUPABASE_URL.contains("YOUR_PROJECT_REF") &&
            !SUPABASE_ANON_KEY.contains("YOUR_SUPABASE_ANON_KEY")
    }

    private fun postJson(urlString: String, body: JSONObject): Pair<Int, JSONObject> {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("apikey", SUPABASE_ANON_KEY)
            setRequestProperty("Authorization", "Bearer $SUPABASE_ANON_KEY")
        }
        connection.outputStream.use { os ->
            os.write(body.toString().toByteArray(Charsets.UTF_8))
        }
        val code = connection.responseCode
        val stream = if (code in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream ?: connection.inputStream
        }
        val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
        val json = if (text.isBlank()) JSONObject() else JSONObject(text)
        return code to json
    }
}
