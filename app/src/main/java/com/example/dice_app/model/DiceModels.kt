package com.example.dice_app.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.dice_app.R

enum class EventCategory(val label: String) {
    ALL("All"),
    WORKSHOP("Workshops"),
    HACKATHON("Hackathons"),
    SEMINAR("Seminars")
}

enum class EventStatus(val label: String) {
    UPCOMING("Upcoming"),
    POSTPONED("Postponed"),
    CANCELLED("Cancelled"),
    PAST("Completed")
}

@Immutable
data class EventFeedback(
    val rating: Int,
    val comment: String
)

@Immutable
data class EventPhoto(
    val id: String,
    val caption: String,
    val tag: String,
    val accentHex: Long,
    val imageUrl: String? = null,
    @DrawableRes val drawableResId: Int? = null
)

@Immutable
data class PastEventRecap(
    val attendanceCount: Int,
    val recapSummary: String,
    val highlights: List<String>,
    val outcomes: List<String>,
    val gallery: List<EventPhoto>
)

enum class ApplicationStatus(val label: String) {
    NOT_APPLIED("Not Applied"),
    PENDING("Pending Review"),
    ACCEPTED("Accepted"),
    REJECTED("Needs Revision")
}

enum class AnnouncementCategory(val label: String) {
    ALL("All"),
    GENERAL("General"),
    IMPORTANT("Important"),
    DEADLINES("Deadlines"),
    UPDATES("Updates")
}

enum class AnnouncementPriority(val label: String) {
    HIGH("High Priority"),
    MEDIUM("Medium"),
    NORMAL("Normal")
}

@Immutable
data class Announcement(
    val id: String,
    val title: String,
    val timeAgo: String,
    val description: String,
    val category: AnnouncementCategory = AnnouncementCategory.GENERAL,
    val priority: AnnouncementPriority = AnnouncementPriority.NORMAL,
    val issuedBy: String = "DICE Office · CUIET",
    val posterTitle: String? = null,
    val posterSubtitle: String? = null,
    val fullBody: List<String> = emptyList(),
    val isUnread: Boolean = false,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isMembersOnly: Boolean = false
)

@Immutable
data class DiceEvent(
    val id: String,
    val tag: String,
    val category: EventCategory,
    val shortDateTime: String,
    val fullDateTime: String,
    val title: String,
    val venue: String,
    val campus: String,
    val organizer: String,
    val registrationUrl: String,
    val registrationDeadline: String = "Open until seats fill",
    val status: EventStatus = EventStatus.UPCOMING,
    val statusNote: String? = null,
    val posterTagline: String = "HANDS-ON LAB SESSION",
    val startTimeMillis: Long = 1797568200000L,
    val endTimeMillis: Long = 1797579000000L,
    val isFeatured: Boolean = false,
    val isMembersOnly: Boolean = false,
    val aboutParagraphs: List<String>,
    val pastRecap: PastEventRecap? = null
)

enum class OpportunityCategory(val label: String) {
    ALL("All"),
    HACKATHONS("Hackathons"),
    INTERNSHIPS("Internships"),
    COMPETITIONS("Competitions"),
    WORKSHOPS("Workshops"),
    FELLOWSHIPS("Fellowships"),
    RESEARCH("Research")
}

@Immutable
data class DiceOpportunity(
    val id: String,
    val badge: String,
    val category: OpportunityCategory,
    val title: String,
    val organization: String,
    val subtitle: String,
    val description: String,
    val eligibility: String,
    val domain: String,
    val deadline: String,
    val expiresAtMillis: Long,
    val applyUrl: String
)

@Immutable
data class PartnerInstitution(
    val name: String,
    val tag: String
)

enum class AchievementCategory(val label: String) {
    ALL("All"),
    HACKATHONS("Hackathons"),
    COMPETITIONS("Competitions"),
    AWARDS("Funded & Grants"),
    MILESTONES("Research & Patents"),
    COLLABORATIONS("Collaborations")
}

@Immutable
data class DiceAchievement(
    val id: String,
    val title: String,
    val category: AchievementCategory,
    val badge: String,
    val dateLabel: String,
    val teamOrWinner: String,
    val highlightMetric: String,
    val shortSummary: String,
    val fullDescription: List<String>,
    val isFeatured: Boolean = false,
    val media: List<EventPhoto> = emptyList()
)

@Immutable
data class DiceProject(
    val id: String,
    val code: String,
    val tag: String,
    val title: String,
    val description: String,
    val isOpenForApplications: Boolean = true,
    val rolesNeeded: List<String> = emptyList(),
    val mentor: String = "DICE Lab",
    val applyUrl: String = ""
)

@Immutable
data class DiceApplication(
    val fullName: String = "",
    val rollNumber: String = "",
    val branchSemester: String = "",
    val track: String = "Robotics & Embedded",
    val pitch: String = "",
    val status: ApplicationStatus = ApplicationStatus.NOT_APPLIED,
    val whatsappInviteUrl: String = ""
)

enum class IdeaBoxCategory(val label: String) {
    IDEAS("Ideas & Suggestions"),
    FEEDBACK("Student Feedback"),
    LABS("Labs & Equipment"),
    EVENTS("Events & Workshops")
}

enum class IdeaSubmissionStatus(val label: String) {
    RECEIVED("Received"),
    UNDER_REVIEW("Under Review"),
    ACCEPTED("Accepted"),
    DECLINED("Declined")
}

@Immutable
data class IdeaSubmission(
    val id: String,
    val title: String,
    val description: String,
    val category: IdeaBoxCategory,
    val status: IdeaSubmissionStatus,
    val submittedAt: String,
    val reviewerNote: String? = null
)

enum class NotificationType(val label: String) {
    ANNOUNCEMENT("Announcement"),
    EVENT("New Event"),
    DEADLINE("Deadline"),
    REMINDER("Event Reminder"),
    ALERT("Venue / Alert")
}

@Immutable
data class DiceNotification(
    val id: String,
    val type: NotificationType,
    val title: String,
    val message: String,
    val timeAgo: String,
    val isUnread: Boolean = true,
    val targetId: String? = null,
    val isMembersOnly: Boolean = false
)

@Immutable
data class NotificationPreferences(
    val pushEnabled: Boolean = true,
    val newAnnouncements: Boolean = true,
    val newEvents: Boolean = true,
    val opportunityDeadlines: Boolean = true,
    val eventReminders: Boolean = true,
    val cancellationAndVenueAlerts: Boolean = true
)

@Immutable
data class StudentProfile(
    val initials: String,
    val name: String,
    val firstName: String,
    val rollNumber: String,
    val email: String,
    val program: String,
    val department: String,
    val academicYear: String,
    val semester: String,
    val club: String,
    val badgeLabel: String,
    val interests: List<String>,
    val isIdentityVerified: Boolean,
    val eventsRegistered: Int,
    val activeProjects: Int,
    val campus: String,
    val curriculumTag: String,
    val isDiceMember: Boolean = false,
    val memberTrack: String = "Robotics & Embedded",
    val residenceType: String = ""
)

@Immutable
data class AppRemoteConfig(
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "DICE App is currently undergoing scheduled lab maintenance. Please check back shortly.",
    val bannerEnabled: Boolean = false,
    val bannerText: String = "",
    val minAppVersionCode: Int = 1,
    val labTimings: String = "Mon–Fri · 9:00 AM – 5:00 PM",
    val labLocation: String = "DICE Innovation Lab, Chitkara University",
    val contactEmail: String = "dice@chitkara.edu.in",
    val communityUrl: String = "https://sehjalsaxena.github.io/dice-website/",
    val enableIdeaBox: Boolean = true,
    val enableApplyDice: Boolean = true,
    val enableOpenProjects: Boolean = true
)

object DiceSampleData {
    val profile = StudentProfile(
        initials = "ST",
        name = "Chitkara Student",
        firstName = "Student",
        rollNumber = "",
        email = "",
        program = "B.E. CSE",
        department = "CSE",
        academicYear = "",
        semester = "",
        club = "DICE",
        badgeLabel = "",
        interests = emptyList(),
        isIdentityVerified = false,
        eventsRegistered = 0,
        activeProjects = 0,
        campus = "Chitkara Rajpura Campus",
        curriculumTag = "NEP 2020"
    )

    val announcements: List<Announcement> = emptyList()

    val events: List<DiceEvent> = DicePastChronicleData.events

    val projects: List<DiceProject> = listOf(
        DiceProject(
            id = "prj-track-01",
            code = "TRACK 01",
            tag = "Track 01",
            title = "Autonomous Grass Cutter",
            description = "Robotics & autonomous navigation build track inside the DICE lab.",
            isOpenForApplications = true,
            rolesNeeded = listOf("Robotics", "Embedded Systems"),
            mentor = "DICE Lab",
            applyUrl = "https://forms.gle/7LFZi1KhxaTjqkPX8"
        ),
        DiceProject(
            id = "prj-track-02",
            code = "TRACK 02",
            tag = "Track 02",
            title = "Drone-Based Campus Survey",
            description = "Aerial mapping, telemetry, and computer vision survey track.",
            isOpenForApplications = true,
            rolesNeeded = listOf("Drones", "Computer Vision"),
            mentor = "DICE Lab",
            applyUrl = "https://forms.gle/7LFZi1KhxaTjqkPX8"
        ),
        DiceProject(
            id = "prj-track-03",
            code = "TRACK 03",
            tag = "Track 03",
            title = "E-Bike BLDC Motor Installation",
            description = "EV powertrain, BLDC motor controller, and battery integration track.",
            isOpenForApplications = true,
            rolesNeeded = listOf("EV Powertrain", "Hardware"),
            mentor = "DICE Lab",
            applyUrl = "https://forms.gle/7LFZi1KhxaTjqkPX8"
        ),
        DiceProject(
            id = "prj-track-04",
            code = "TRACK 04",
            tag = "Track 04",
            title = "Voice-Controlled Wheelchair",
            description = "Assistive mobility hardware with voice command and safety sensors.",
            isOpenForApplications = true,
            rolesNeeded = listOf("Assistive IoT", "Embedded C"),
            mentor = "DICE Lab",
            applyUrl = "https://forms.gle/7LFZi1KhxaTjqkPX8"
        ),
        DiceProject(
            id = "prj-track-05",
            code = "TRACK 05",
            tag = "Track 05",
            title = "Smart Voice-Controlled Curtains",
            description = "Home/lab automation actuator and voice-interface build track.",
            isOpenForApplications = true,
            rolesNeeded = listOf("IoT", "Actuators"),
            mentor = "DICE Lab",
            applyUrl = "https://forms.gle/7LFZi1KhxaTjqkPX8"
        ),
        DiceProject(
            id = "prj-track-06",
            code = "TRACK 06",
            tag = "Track 06",
            title = "Smart Interacting Humanoid",
            description = "Interactive humanoid robotics, speech, and gesture control track.",
            isOpenForApplications = true,
            rolesNeeded = listOf("Robotics", "Edge AI"),
            mentor = "DICE Lab",
            applyUrl = "https://forms.gle/7LFZi1KhxaTjqkPX8"
        ),
        DiceProject(
            id = "prj-track-07",
            code = "TRACK 07",
            tag = "Track 07",
            title = "Smart Vending Machine",
            description = "Automated dispensing mechanics, UPI/QR flow, and inventory telemetry.",
            isOpenForApplications = true,
            rolesNeeded = listOf("Mechatronics", "IoT"),
            mentor = "DICE Lab",
            applyUrl = "https://forms.gle/7LFZi1KhxaTjqkPX8"
        )
    )

    val opportunities: List<DiceOpportunity> = emptyList()

    val partnerInstitutions = listOf(
        PartnerInstitution("Chitkara University", "Host Institution"),
        PartnerInstitution("IIT Mandi", "Xpecto '25 & '26"),
        PartnerInstitution("IIT Roorkee", "Cognizance '26"),
        PartnerInstitution("IIT Jodhpur", "3rd Place EdTech"),
        PartnerInstitution("IIT Ropar", "Awadh-TIF Funded"),
        PartnerInstitution("LNMIIT Jaipur", "1st Place Plinth '25"),
        PartnerInstitution("SAP University Alliances", "Hackfest '24"),
        PartnerInstitution("Shopclues", "Smart Cataloging"),
        PartnerInstitution("Punjab Pollution Control Board", "Waste Reduction"),
        PartnerInstitution("NewGen IEDC", "Seed Grants"),
        PartnerInstitution("CURIN", "Agro Expo"),
        PartnerInstitution("PSCST", "Vigyaan Manthan")
    )

    val achievements = listOf(
        DiceAchievement(
            id = "ach-plinth-2025",
            title = "1st Position · Plinth 2025 SUST-AIN-A-THON",
            category = AchievementCategory.COMPETITIONS,
            badge = "1st Position",
            dateLabel = "Jan 2025",
            teamOrWinner = "DICE Team · LNMIIT Jaipur",
            highlightMetric = "1st Place Overall",
            shortSummary = "DICE team won First Position in Plinth 2025 SUST-AIN-A-THON held at LNMIIT Jaipur.",
            fullDescription = listOf(
                "Representing DICE Chitkara University at LNMIIT Jaipur (24–26 Jan 2025), the student team secured 1st Position in the sustainability & innovation track."
            ),
            isFeatured = true,
            media = listOf(
                EventPhoto("am-p1", "DICE team at LNMIIT Plinth 2025", "1st Position", 0xFF7F1D1D, drawableResId = R.drawable.photo_lnmiit_plinth_01),
                EventPhoto("am-p2", "Plinth 2025 project presentation", "Showcase", 0xFF1E293B, drawableResId = R.drawable.photo_lnmiit_plinth_02)
            )
        ),
        DiceAchievement(
            id = "ach-sih-2026",
            title = "Internal Smart India Hackathon (SIH) 2026",
            category = AchievementCategory.HACKATHONS,
            badge = "1,206 Students",
            dateLabel = "Sep 2026",
            teamOrWinner = "DICE · Chitkara University",
            highlightMetric = "1,206 Registrations",
            shortSummary = "Organized Internal SIH 2026 on 12 Sep 2026 with 1,206 interdisciplinary student innovators.",
            fullDescription = listOf(
                "The Department of Interdisciplinary Courses in Engineering (DICE), Chitkara University organized the Internal Smart India Hackathon (SIH) 2026 on 12 September 2026 with 1,206 students across departments.",
                "Enriched by speakers Dr. Naveen Babu (Pro Chancellor Academics), Dr. Nitya Parkash (CEO, Quality New Zealand Education), and Dr. Rajneesh Talwar (Professor & Dean, DICE)."
            ),
            isFeatured = true
        ),
        DiceAchievement(
            id = "ach-sih-2025",
            title = "Internal Smart India Hackathon (SIH) 2025",
            category = AchievementCategory.HACKATHONS,
            badge = "1,800 Students",
            dateLabel = "Sep 2025",
            teamOrWinner = "DICE × Institute Innovation Council",
            highlightMetric = "1,800 Participants",
            shortSummary = "Three-day Internal SIH (23–25 Sep 2025) across CSE, ECE, EE, BBA, BCA & Design.",
            fullDescription = listOf(
                "Organized by DICE in association with Institute Innovation Council from 23–25 September 2025 to select top teams for Smart India Hackathon in both software and hardware categories."
            ),
            isFeatured = false,
            media = listOf(
                EventPhoto("am-sih1", "SIH 2025 hardware & software judging", "SIH 2025", 0xFF1E293B, drawableResId = R.drawable.photo_sih_01),
                EventPhoto("am-sih2", "Student teams pitching prototypes", "SIH 2025", 0xFF7F1D1D, drawableResId = R.drawable.photo_sih_02)
            )
        ),
        DiceAchievement(
            id = "ach-iit-jodhpur-2026",
            title = "3rd Position · IIT Jodhpur EdTech Showcase",
            category = AchievementCategory.COMPETITIONS,
            badge = "3rd Position",
            dateLabel = "Jan 2026",
            teamOrWinner = "DICE Team · IIT Jodhpur",
            highlightMetric = "3rd Place · IIT Jodhpur",
            shortSummary = "Chitkara (DICE) secured 3rd Position at IIT Jodhpur's technical showcase.",
            fullDescription = listOf(
                "Competed against national teams at IIT Jodhpur over a 72-hour showcase and earned 3rd Position for interdisciplinary innovation."
            ),
            isFeatured = true,
            media = listOf(
                EventPhoto("am-j1", "DICE team at IIT Jodhpur showcase", "3rd Position", 0xFF14532D, drawableResId = R.drawable.photo_iit_jodhpur)
            )
        ),
        DiceAchievement(
            id = "ach-iit-mandi-2026",
            title = "IIT Mandi Xpecto 2026 & IIT Roorkee Cognizance",
            category = AchievementCategory.COMPETITIONS,
            badge = "National Techfest",
            dateLabel = "Mar 2026",
            teamOrWinner = "15-Student DICE Contingent",
            highlightMetric = "IIT Mandi & IIT Roorkee",
            shortSummary = "15-member DICE contingent competed in WedTech Hackathon, Messier Marathon, and Cognizance '26.",
            fullDescription = listOf(
                "From 13–15 March 2026, DICE teams represented Chitkara University at IIT Mandi Xpecto 2026 and IIT Roorkee Cognizance 2026."
            ),
            isFeatured = false,
            media = listOf(
                EventPhoto("am-m1", "DICE contingent at IIT Mandi Xpecto 2026", "Xpecto '26", 0xFF1E1B4B, drawableResId = R.drawable.photo_iit_mandi_01)
            )
        ),
        DiceAchievement(
            id = "ach-grant-farming",
            title = "AI-Driven Precision Farming with IoT & GIS",
            category = AchievementCategory.AWARDS,
            badge = "₹6,50,000 Grant",
            dateLabel = "Ongoing",
            teamOrWinner = "Mentor: Dr. Rajneesh Talwar",
            highlightMetric = "Awadh IIT Ropar-TIF",
            shortSummary = "₹6,50,000 funded research & prototype grant sponsored by Awadh IIT Ropar-TIF.",
            fullDescription = listOf(
                "Funded by Awadh IIT Ropar-TIF (₹6,50,000) under Dr. Rajneesh Talwar to build AI-driven precision agriculture telemetry combining IoT sensors and GIS mapping."
            ),
            isFeatured = true
        ),
        DiceAchievement(
            id = "ach-grant-newgen",
            title = "NewGen IEDC Seed Grants (E-Bike, Cold Storage, Wheelchair)",
            category = AchievementCategory.AWARDS,
            badge = "₹5,00,000 Total",
            dateLabel = "Completed & Ongoing",
            teamOrWinner = "Mentor: Dr. Rajneesh Talwar",
            highlightMetric = "3 NewGen IEDC Grants",
            shortSummary = "E-Bike (₹2,00,000), Cold Storage (₹1,50,000), and Voice-Control Smart Wheelchair (₹1,50,000).",
            fullDescription = listOf(
                "Three hardware prototypes funded by NewGen IEDC under Dr. Rajneesh Talwar: E-Bike (₹2,00,000, Completed), Cold Storage (₹1,50,000, Completed), and Affordable Remote/Voice Control Smart Wheelchair (₹1,50,000, Ongoing)."
            ),
            isFeatured = false
        ),
        DiceAchievement(
            id = "ach-patents-2026",
            title = "20 Patents & 9 Research Publications",
            category = AchievementCategory.MILESTONES,
            badge = "IP & Research",
            dateLabel = "2023 – 2026",
            teamOrWinner = "DICE Faculty & Student Inventors",
            highlightMetric = "20 Patents · 9 Papers",
            shortSummary = "20 published/filed patents and 9 indexed research publications across IoT, EVs, and Edge AI.",
            fullDescription = listOf(
                "DICE students and faculty have authored 20 patents and 9 research publications with QPS peaking at 99.33 in 2024 and ongoing 2026 research output."
            ),
            isFeatured = false
        ),
        DiceAchievement(
            id = "ach-sap-hackfest",
            title = "SAP National Hackfest '24 Regional Round",
            category = AchievementCategory.COLLABORATIONS,
            badge = "97 Teams · ~380 Students",
            dateLabel = "Apr 2024",
            teamOrWinner = "DICE × SAP University Alliances",
            highlightMetric = "3 Industry Themes",
            shortSummary = "Hosted SAP Hackfest '24 at Exploretorium on Disaster Management, Green Credits, and Renewable Energy.",
            fullDescription = listOf(
                "Hosted on 23 April 2024 at Exploretorium with 97 teams (~380 students) judged by 6 joint industry-academic panels led by Mr. Rahul Sachdev (SAP) and Dr. Rajneesh Talwar (Dean DICE)."
            ),
            isFeatured = false,
            media = listOf(
                EventPhoto("am-sap1", "SAP Hackfest '24 at Exploretorium", "SAP Hackfest", 0xFF3F2E18, drawableResId = R.drawable.photo_sap_hackfest_01)
            )
        ),
        DiceAchievement(
            id = "ach-shopclues",
            title = "Smart Cataloging Hackathon with Shopclues",
            category = AchievementCategory.COLLABORATIONS,
            badge = "Industry Collab",
            dateLabel = "2024",
            teamOrWinner = "DICE Explore Lab × Shopclues",
            highlightMetric = "2-Day Buildathon",
            shortSummary = "Two-day digital cataloging hackathon mentored by Shopclues industry engineers and Dr. Rajneesh Talwar.",
            fullDescription = listOf(
                "Students collaborated with Shopclues mentors over two days of web development, mentoring rounds, and final judging."
            ),
            isFeatured = false,
            media = listOf(
                EventPhoto("am-sc1", "Shopclues Smart Cataloging Hackathon", "Shopclues", 0xFF1F2937, drawableResId = R.drawable.photo_shopclues_01)
            )
        ),
        DiceAchievement(
            id = "ach-ppcb-2023",
            title = "Waste Reduction Hackathon with PPCB",
            category = AchievementCategory.COLLABORATIONS,
            badge = "Govt Collaboration",
            dateLabel = "2023",
            teamOrWinner = "DICE × Punjab Pollution Control Board",
            highlightMetric = "Hardware & Software Tracks",
            shortSummary = "2-day sustainability hackathon with PPCB engineers and Dr. Madhu Chitkara, Pro Chancellor.",
            fullDescription = listOf(
                "Evaluated by Mr. Rajeev Goyal and Er. Rohit Singla (PPCB) alongside Dr. Rajneesh Talwar, awarding winners across water contamination and PET plastic degradation tracks."
            ),
            isFeatured = false,
            media = listOf(
                EventPhoto("am-pp1", "PPCB Waste Reduction Hackathon awards", "PPCB", 0xFF14532D, drawableResId = R.drawable.photo_ppcb_01)
            )
        ),
        DiceAchievement(
            id = "ach-legacy-wins",
            title = "15+ National Podium Finishes (2022 – 2025)",
            category = AchievementCategory.COMPETITIONS,
            badge = "1st / 2nd / 3rd Places",
            dateLabel = "2022 – 2025",
            teamOrWinner = "DICE Competition Squads",
            highlightMetric = "IITs, IISF, MoHUA & More",
            shortSummary = "Podiums at TechQuake (1st/2nd/3rd), Hack IT Sapiens (1st/2nd), IIT Ropar (3rd), FITT-IIT Delhi (3rd), IISF Bhopal (3rd) & Swach Challenge (3rd).",
            fullDescription = listOf(
                "Highlights include: CURIN Agro Expo 2025 (2nd & 3rd), TechQuake 2023 (1st, 2nd & 3rd), Hack IT Sapiens Jaipur 2023 (1st & 2nd), IIT Ropar Energy Conservation Week (3rd), India International Science Festival Bhopal (3rd), Swach Technology Challenge MoHUA (3rd), FITT-IIT Delhi Tech. Future Hackathon (3rd), and CentuRITon Bengaluru (3rd)."
            ),
            isFeatured = false,
            media = listOf(
                EventPhoto("am-l1", "CURIN Agro Expo e-bike showcase", "Agro Expo", 0xFF78350F, drawableResId = R.drawable.photo_agro_ebike)
            )
        )
    )

    val ideaSubmissions: List<IdeaSubmission> = emptyList()

    val notifications: List<DiceNotification> = emptyList()
}
