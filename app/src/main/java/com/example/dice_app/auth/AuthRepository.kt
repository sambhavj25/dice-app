package com.example.dice_app.auth

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.util.Patterns
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

sealed class AuthResult {
    data class Success(val email: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

object AuthRepository {
    private const val ALLOWED_DOMAIN = "@chitkara.edu.in"

    // Replace with your Supabase Project URL and Anon Key from:
    // Supabase Dashboard -> Project Settings -> API
    private const val SUPABASE_URL = "https://YOUR_PROJECT_REF.supabase.co"
    private const val SUPABASE_ANON_KEY = "YOUR_SUPABASE_ANON_KEY"

    private const val PREFS_NAME = "dice_supabase_auth"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_USER_EMAIL = "user_email"

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var prefs: SharedPreferences? = null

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
                val signedInEmail = response.optJSONObject("user")?.optString("email", email) ?: email

                mainHandler.post {
                    if (code in 200..299 && accessToken.isNotBlank()) {
                        saveSession(accessToken, signedInEmail)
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
                val createdEmail = response.optJSONObject("user")?.optString("email", email) ?: email

                mainHandler.post {
                    if (code in 200..299) {
                        if (accessToken.isNotBlank()) {
                            saveSession(accessToken, createdEmail)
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
        prefs?.edit()?.clear()?.apply()
    }

    private fun saveSession(accessToken: String, email: String) {
        prefs?.edit()
            ?.putString(KEY_ACCESS_TOKEN, accessToken)
            ?.putString(KEY_USER_EMAIL, email)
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
