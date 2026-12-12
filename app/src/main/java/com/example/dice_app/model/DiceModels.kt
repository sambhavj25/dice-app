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
    val mentor: String = "DICE Lab"
)

@Immutable
data class DiceApplication(
    val fullName: String = "",
    val rollNumber: String = "",
    val branchSemester: String = "",
    val track: String = "Robotics & Embedded",
    val pitch: String = "",
    val status: ApplicationStatus = ApplicationStatus.NOT_APPLIED,
    val whatsappInviteUrl: String = "https://chat.whatsapp.com/DICEChitkaraInviteDemo"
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
    val memberTrack: String = "Robotics & Embedded"
)

object DiceSampleData {
    val profile = StudentProfile(
        initials = "AS",
        name = "Aarav Sharma",
        firstName = "Aarav",
        rollNumber = "2310990142",
        email = "aarav2310990142@chitkara.edu.in",
        program = "B.E. CSE",
        department = "CSE",
        academicYear = "2nd Year",
        semester = "Semester 4",
        club = "DICE Robotics Club",
        badgeLabel = "CSE · 2nd Year",
        interests = listOf("Robotics & Drones", "Embedded Systems", "Edge AI & Vision"),
        isIdentityVerified = true,
        eventsRegistered = 3,
        activeProjects = 2,
        campus = "Chitkara Rajpura Campus",
        curriculumTag = "NEP 2020"
    )

    val announcements = listOf(
        Announcement(
            id = "ann-m1",
            title = "Lab Component Requisition & Soldering Bay Roster",
            timeAgo = "Members",
            description = "Submit Bill of Materials (BOM) for Phase-2 hardware builds before Wednesday 4 PM.",
            category = AnnouncementCategory.IMPORTANT,
            priority = AnnouncementPriority.HIGH,
            issuedBy = "DICE Lab Core · Turing 108",
            posterTitle = "DICE MEMBERS · INTERNAL LAB ROSTER",
            posterSubtitle = "Turing Block Lab 108 & 204 · Active Project Teams Only",
            fullBody = listOf(
                "Active DICE project teams can now submit BOM requests for LiPo packs, STM32/ESP32-S3 modules, and custom PCB fabrication batches.",
                "Lab soldering stations and CNC beds are reserved for DICE Members from 4:30 PM to 7:00 PM on weekdays."
            ),
            isUnread = true,
            isPinned = true,
            isMembersOnly = true
        ),
        Announcement(
            id = "ann-m2",
            title = "Internal Prototype Review: Project Leads Sync",
            timeAgo = "1h ago",
            description = "Mandatory hardware progress check with Dr. Rajneesh Talwar at Explore Lab.",
            category = AnnouncementCategory.DEADLINES,
            priority = AnnouncementPriority.HIGH,
            issuedBy = "DICE Faculty Mentors",
            fullBody = listOf(
                "All DICE project leads must bring working test rigs and updated patent/grant documentation for the bi-weekly mentor review."
            ),
            isUnread = true,
            isMembersOnly = true
        ),
        Announcement(
            id = "ann-0",
            title = "Winter Lab Allocation & Safety Briefing",
            timeAgo = "Pinned",
            description = "Mandatory ID card & safety induction for all DICE lab members before 16 Dec.",
            category = AnnouncementCategory.IMPORTANT,
            priority = AnnouncementPriority.HIGH,
            issuedBy = "Dr. Rajneesh Talwar · Dean DICE",
            posterTitle = "WINTER LAB INDUCTION 2026",
            posterSubtitle = "Turing Block Lab 101 · Mandatory for All Members",
            fullBody = listOf(
                "All newly onboarded and returning DICE students must complete the winter lab safety induction before accessing soldering stations, LiPo charging bays, and CNC tools.",
                "Carry your Chitkara University ID card and collect your updated lab access sticker at Turing Block Lab 101 between 10:00 AM and 4:00 PM."
            ),
            isUnread = true,
            isPinned = true
        ),
        Announcement(
            id = "ann-1",
            title = "Prototype review due Friday",
            timeAgo = "2h ago",
            description = "Upload your DECA hardware demo video before 5:00 PM.",
            category = AnnouncementCategory.DEADLINES,
            priority = AnnouncementPriority.HIGH,
            issuedBy = "DICE Evaluation Cell",
            posterTitle = "DECA MILESTONE SUBMISSION",
            posterSubtitle = "Deadline: Friday · 5:00 PM IST",
            fullBody = listOf(
                "Teams enrolled in Semester 4 DECA hardware tracks must upload a 90-second working prototype walkthrough along with their circuit schematic PDF.",
                "Late submissions will not be eligible for component reimbursement."
            ),
            isUnread = true
        ),
        Announcement(
            id = "ann-2",
            title = "IoT kit issue window",
            timeAgo = "5h ago",
            description = "Collect ESP32 boards at Turing Block Lab 108, 2:00–4:30 PM.",
            category = AnnouncementCategory.UPDATES,
            priority = AnnouncementPriority.MEDIUM,
            issuedBy = "DICE Inventory Desk",
            fullBody = listOf(
                "Fresh stock of ESP32-S3 DevKits, DHT22 sensors, and ultrasonic modules is now available for issued teams.",
                "One team representative must sign the inventory register with their roll number."
            ),
            isUnread = false
        ),
        Announcement(
            id = "ann-3",
            title = "Open Lab Hours Extended for Finals",
            timeAgo = "1d ago",
            description = "Turing Block Labs 108 & 204 will remain open until 7:30 PM on weekdays.",
            category = AnnouncementCategory.GENERAL,
            priority = AnnouncementPriority.NORMAL,
            issuedBy = "DICE Lab Coordinators",
            fullBody = listOf(
                "To support teams preparing for upcoming hackathons and end-semester hardware demos, extended evening access is enabled Monday through Friday."
            ),
            isUnread = false
        ),
        Announcement(
            id = "ann-4",
            title = "Autumn Showcase Winners Announced",
            timeAgo = "2w ago",
            description = "Congratulations to Team VoltSense and Team AgroDrone for securing DICE seed grants.",
            category = AnnouncementCategory.UPDATES,
            priority = AnnouncementPriority.NORMAL,
            issuedBy = "DICE Office · CUIET",
            posterTitle = "AUTUMN SHOWCASE HONORS",
            posterSubtitle = "Seed Grants Awarded · ₹30,000 Pool",
            fullBody = listOf(
                "Thank you to all 24 student teams who presented prototypes at Exploretorium Hall."
            ),
            isUnread = false,
            isArchived = true
        )
    )

    val events = listOf(
        DiceEvent(
            id = "evt-1",
            tag = "Workshop",
            category = EventCategory.WORKSHOP,
            shortDateTime = "18 Dec · 10:00 AM",
            fullDateTime = "18 Dec 2026 · 10:00 AM – 1:00 PM",
            title = "Embedded AI & Edge Robotics",
            venue = "Turing Block, Lab 204",
            campus = "Chitkara University, Rajpura Campus",
            organizer = "DICE·CUIET · Dr. Anupma Gupta",
            registrationUrl = "https://forms.gle/dice-embedded-ai-workshop",
            registrationDeadline = "Register by 16 Dec · 6:00 PM",
            posterTagline = "ESP32-S3 · TINYML · COMPUTER VISION",
            startTimeMillis = 1797568200000L,
            endTimeMillis = 1797579000000L,
            isFeatured = true,
            aboutParagraphs = listOf(
                "Learn how to train lightweight computer vision models and deploy them directly on ESP32-S3 microcontrollers for real-time robotics navigation.",
                "Hosted by Dr. Anupma Gupta and the DICE Robotics Club. Hardware kits will be provided at the lab; please bring your laptop with Python 3.10+ installed."
            )
        ),
        DiceEvent(
            id = "evt-2",
            tag = "Hackathon",
            category = EventCategory.HACKATHON,
            shortDateTime = "21 Dec · 09:30 AM",
            fullDateTime = "21 Dec 2026 · 09:30 AM – 6:00 PM",
            title = "DICE Winter Hardware Sprint",
            venue = "Exploretorium Hall",
            campus = "Chitkara University, Rajpura Campus",
            organizer = "DICE·CUIET · Innovation Cell",
            registrationUrl = "https://forms.gle/dice-winter-hardware-sprint",
            registrationDeadline = "Register by 19 Dec · 11:59 PM",
            posterTagline = "9-HOUR RAPID PROTOTYPING SPRINT",
            startTimeMillis = 1797825600000L,
            endTimeMillis = 1797856200000L,
            isFeatured = true,
            aboutParagraphs = listOf(
                "A full-day rapid prototyping sprint focused on smart campus automation, energy monitoring, and assistive hardware.",
                "Teams of 2–4 students will receive microcontroller kits and mentor reviews from DICE faculty."
            )
        ),
        DiceEvent(
            id = "evt-3",
            tag = "Workshop",
            category = EventCategory.WORKSHOP,
            shortDateTime = "24 Dec · 02:00 PM",
            fullDateTime = "24 Dec 2026 · 02:00 PM – 5:00 PM",
            title = "VLSI & FPGA Prototyping Clinic",
            venue = "Picasso Block, Lab 302",
            campus = "Chitkara University, Rajpura Campus",
            organizer = "DICE·CUIET · VLSI Lab",
            registrationUrl = "https://forms.gle/dice-vlsi-fpga-clinic",
            registrationDeadline = "Register by 22 Dec",
            status = EventStatus.POSTPONED,
            statusNote = "Rescheduled from 20 Dec to 24 Dec due to semester lab maintenance.",
            posterTagline = "VERILOG SYNTHESIS ON ARTIX-7",
            aboutParagraphs = listOf(
                "Hands-on Verilog synthesis and timing analysis on Artix-7 FPGA boards.",
                "Open to 2nd and 3rd year engineering students interested in digital hardware design."
            )
        ),
        DiceEvent(
            id = "evt-4",
            tag = "Seminar",
            category = EventCategory.SEMINAR,
            shortDateTime = "06 Jan · 11:00 AM",
            fullDateTime = "06 Jan 2027 · 11:00 AM – 1:00 PM",
            title = "Smart Campus IoT Demo Day",
            venue = "Turing Block, Seminar Hall 1",
            campus = "Chitkara University, Rajpura Campus",
            organizer = "DICE·CUIET · IoT Guild",
            registrationUrl = "https://forms.gle/dice-iot-demo-day",
            registrationDeadline = "Register by 04 Jan",
            posterTagline = "LORAWAN & TELEMETRY SHOWCASE",
            aboutParagraphs = listOf(
                "Live showcase of student-built LoRaWAN environmental sensors, smart parking nodes, and lab telemetry dashboards.",
                "Includes Q&A with industry partners and patent cell advisors."
            )
        ),
        DiceEvent(
            id = "evt-m1",
            tag = "Lab Sync",
            category = EventCategory.WORKSHOP,
            shortDateTime = "19 Dec · 04:30 PM",
            fullDateTime = "19 Dec 2026 · 04:30 PM – 6:30 PM",
            title = "DICE Members Hardware & Patent Standup",
            venue = "Turing Block, Lab 108",
            campus = "Chitkara University, Rajpura Campus",
            organizer = "DICE Core Team",
            registrationUrl = "https://forms.gle/dice-member-standup",
            registrationDeadline = "DICE Members Only",
            posterTagline = "INTERNAL LAB REVIEW · MEMBERS ONLY",
            isMembersOnly = true,
            aboutParagraphs = listOf(
                "Closed-door progress sync for DICE Lab members working on funded grants, competition bots, and provisional patent filings."
            )
        ),
        DiceEvent(
            id = "evt-5",
            tag = "Workshop",
            category = EventCategory.WORKSHOP,
            shortDateTime = "14 Nov · 10:00 AM",
            fullDateTime = "14 Nov 2026 · 10:00 AM – 1:00 PM",
            title = "Drone Flight & ArduPilot Calibration",
            venue = "DICE Arena & Turing Lab 108",
            campus = "Chitkara University, Rajpura Campus",
            organizer = "DICE·CUIET · Robotics Club",
            registrationUrl = "https://forms.gle/dice-drone-calibration",
            registrationDeadline = "Closed",
            status = EventStatus.PAST,
            posterTagline = "PID TUNING & TELEMETRY LOGS",
            aboutParagraphs = listOf(
                "Completed hands-on session covering Pixhawk flight controller setup, ESC calibration, and autonomous waypoint missions."
            ),
            pastRecap = PastEventRecap(
                attendanceCount = 64,
                recapSummary = "64 students across CSE and ECE calibrated 8 quadcopters, tuned PID loops on test rigs, and executed autonomous waypoint flights at the DICE Arena.",
                highlights = listOf(
                    "Live Pixhawk & ArduPilot telemetry walkthrough",
                    "Hands-on ESC calibration and propeller safety checks",
                    "Outdoor autonomous square-mission flight demo"
                ),
                outcomes = listOf(
                    "64 Attendees",
                    "8 Drones Calibrated",
                    "3 New Robotics Leads Selected"
                ),
                gallery = listOf(
                    EventPhoto("ph-1", "Pixhawk wiring & bench calibration at Lab 108", "Bench Setup", 0xFF1E293B, drawableResId = R.drawable.photo_drone_workshop),
                    EventPhoto("ph-2", "Team hover test at DICE Arena", "Flight Test", 0xFF7F1D1D, drawableResId = R.drawable.photo_hero_prototyping),
                    EventPhoto("ph-3", "Mission Planner telemetry log review", "Telemetry", 0xFF14532D, drawableResId = R.drawable.photo_hero_showcase)
                )
            )
        ),
        DiceEvent(
            id = "evt-6",
            tag = "Hackathon",
            category = EventCategory.HACKATHON,
            shortDateTime = "22 Oct · 09:00 AM",
            fullDateTime = "22 Oct 2026 · 09:00 AM – 5:00 PM",
            title = "Autumn EV & Battery Ideathon",
            venue = "Exploretorium Hall",
            campus = "Chitkara University, Rajpura Campus",
            organizer = "DICE·CUIET · EV Lab",
            registrationUrl = "https://forms.gle/dice-ev-ideathon",
            registrationDeadline = "Closed",
            status = EventStatus.PAST,
            posterTagline = "BMS & THERMAL TELEMETRY CHALLENGE",
            aboutParagraphs = listOf(
                "18 student teams pitched battery management and thermal telemetry prototypes; top 3 teams received DICE seed grants."
            ),
            pastRecap = PastEventRecap(
                attendanceCount = 92,
                recapSummary = "An 8-hour hardware & software ideathon where 18 interdisciplinary teams prototyped CAN-bus BMS dashboards and thermal runaway alerts.",
                highlights = listOf(
                    "Keynote by EV powertrain industry mentors",
                    "Live CAN-bus sensor bench judging",
                    "Seed grant pitch finale at Exploretorium"
                ),
                outcomes = listOf(
                    "92 Participants",
                    "18 Prototypes Pitched",
                    "₹30,000 Seed Grants Awarded"
                ),
                gallery = listOf(
                    EventPhoto("ph-4", "Opening keynote at Exploretorium Hall", "Keynote", 0xFF3F2E18, drawableResId = R.drawable.photo_hero_showcase),
                    EventPhoto("ph-5", "Team VoltSense presenting CAN telemetry", "Demo", 0xFF991B1B, drawableResId = R.drawable.photo_agro_ebike),
                    EventPhoto("ph-6", "Winners with DICE faculty jury", "Awards", 0xFF1E1B4B, drawableResId = R.drawable.photo_hero_prototyping)
                )
            )
        ),
        DiceEvent(
            id = "evt-7",
            tag = "Seminar",
            category = EventCategory.SEMINAR,
            shortDateTime = "05 Oct · 11:00 AM",
            fullDateTime = "05 Oct 2026 · 11:00 AM – 1:00 PM",
            title = "Patent Filing & Hardware IP Clinic",
            venue = "Turing Block, Seminar Hall 1",
            campus = "Chitkara University, Rajpura Campus",
            organizer = "DICE·CUIET · IPR Cell",
            registrationUrl = "https://forms.gle/dice-ip-clinic",
            registrationDeadline = "Closed",
            status = EventStatus.PAST,
            posterTagline = "FROM LAB PROTOTYPE TO PATENT",
            aboutParagraphs = listOf(
                "Interactive seminar with Chitkara IPR Cell on prior-art search, provisional patent drafting, and hardware design protection."
            ),
            pastRecap = PastEventRecap(
                attendanceCount = 110,
                recapSummary = "Students learned how to convert semester hardware builds into provisional patent filings with live prior-art search demonstrations.",
                highlights = listOf(
                    "Prior-art database search workshop",
                    "Case study of DICE's EV Battery Telemetry patent",
                    "1-on-1 abstract review for 12 student teams"
                ),
                outcomes = listOf(
                    "110 Attendees",
                    "12 Abstracts Reviewed",
                    "4 Provisional Filings Initiated"
                ),
                gallery = listOf(
                    EventPhoto("ph-7", "IPR Cell session at Seminar Hall 1", "Seminar", 0xFF1F2937, drawableResId = R.drawable.photo_expert_session_01),
                    EventPhoto("ph-8", "1-on-1 patent abstract review desk", "Mentorship", 0xFF78350F, drawableResId = R.drawable.photo_hero_prototyping)
                )
            )
        )
    )

    val projects = listOf(
        DiceProject(
            id = "prj-1",
            code = "PRJ-09",
            tag = "Grant · Patent Filed",
            title = "EV Battery Thermal Telemetry",
            description = "Real-time CAN bus sensor array for two-wheeler electric packs.",
            isOpenForApplications = true,
            rolesNeeded = listOf("Embedded C", "PCB Design"),
            mentor = "Dr. R. Sharma"
        ),
        DiceProject(
            id = "prj-2",
            code = "PRJ-07",
            tag = "Robotics Lab",
            title = "Autonomous Campus Drone",
            description = "Vision-guided quadcopter for agricultural field mapping.",
            isOpenForApplications = true,
            rolesNeeded = listOf("Computer Vision", "ROS2"),
            mentor = "Dr. Anupma Gupta"
        ),
        DiceProject(
            id = "prj-3",
            code = "PRJ-04",
            tag = "Assistive IoT",
            title = "Haptic Sign-Language Glove",
            description = "Flex-sensor wearable translating gestures into spoken audio.",
            isOpenForApplications = false,
            rolesNeeded = listOf("Team Full"),
            mentor = "Prof. K. Mehta"
        )
    )

    val opportunities = listOf(
        DiceOpportunity(
            id = "opp-1",
            badge = "₹15,000 Grant",
            category = OpportunityCategory.RESEARCH,
            title = "DICE Undergraduate Research Fellowship",
            organization = "DICE Research Cell · CUIET",
            subtitle = "Paid semester research track in Edge AI, ROS2, and EV telemetry.",
            description = "Work 1-on-1 with DICE faculty leads on publishable hardware/AI systems, with lab access, component grants up to ₹15,000, and patent filing support.",
            eligibility = "B.E. 2nd & 3rd Year (CGPA ≥ 7.5)",
            domain = "Robotics & Drones",
            deadline = "Apply by 28 Dec 2026",
            expiresAtMillis = 1798482600000L, // Dec 28, 2026
            applyUrl = "https://forms.gle/dice-research-fellowship"
        ),
        DiceOpportunity(
            id = "opp-2",
            badge = "₹1,50,000 Pool",
            category = OpportunityCategory.HACKATHONS,
            title = "National Smart Mobility Hackathon",
            organization = "Chitkara × Industry Partners",
            subtitle = "36-hour hardware & embedded telemetry buildathon.",
            description = "Build smart two-wheeler BMS, road-safety vision, or V2X IoT prototypes. Top 3 teams receive cash prizes and pre-incubation at DICE.",
            eligibility = "Teams of 2–4 · All Engineering Branches",
            domain = "EV & Power Systems",
            deadline = "Apply by 24 Dec 2026",
            expiresAtMillis = 1798137000000L, // Dec 24, 2026
            applyUrl = "https://forms.gle/dice-smart-mobility-hack"
        ),
        DiceOpportunity(
            id = "opp-3",
            badge = "Summer 2027",
            category = OpportunityCategory.INTERNSHIPS,
            title = "Embedded Firmware & IoT Intern",
            organization = "Bosch Mobility Lab (Partner)",
            subtitle = "6-month industry internship on STM32 & CAN-FD firmware.",
            description = "Hands-on automotive sensor calibration, RTOS task scheduling, and hardware-in-the-loop testing with DICE industry partners.",
            eligibility = "B.E. 3rd Year CSE / ECE / EE",
            domain = "Embedded Systems",
            deadline = "Apply by 05 Jan 2027",
            expiresAtMillis = 1799173800000L, // Jan 5, 2027
            applyUrl = "https://forms.gle/dice-bosch-iot-intern"
        ),
        DiceOpportunity(
            id = "opp-4",
            badge = "National",
            category = OpportunityCategory.COMPETITIONS,
            title = "Robocon India · Autonomous Bot Trials",
            organization = "DICE Robotics Guild",
            subtitle = "Represent Chitkara University at the national robotics arena.",
            description = "Open trials for mechanical CAD designers, PCB layout engineers, and ROS2 vision programmers for the 2027 Robocon squad.",
            eligibility = "All Undergraduate Years · Portfolio Required",
            domain = "Robotics & Drones",
            deadline = "Apply by 22 Dec 2026",
            expiresAtMillis = 1797964200000L, // Dec 22, 2026
            applyUrl = "https://forms.gle/dice-robocon-trials"
        ),
        DiceOpportunity(
            id = "opp-5",
            badge = "Fellowship",
            category = OpportunityCategory.FELLOWSHIPS,
            title = "Chitkara Hardware Innovation Fellow",
            organization = "CURIN & DICE",
            subtitle = "Year-long fellowship for student patent & product founders.",
            description = "Includes dedicated workbench at Turing Block, IPR filing fee waiver, and mentorship from startup founders.",
            eligibility = "Students with 1+ Working Prototype",
            domain = "Patent & Grants",
            deadline = "Apply by 10 Jan 2027",
            expiresAtMillis = 1799605800000L, // Jan 10, 2027
            applyUrl = "https://forms.gle/dice-innovation-fellow"
        ),
        DiceOpportunity(
            id = "opp-6",
            badge = "Hands-on",
            category = OpportunityCategory.WORKSHOPS,
            title = "PCB Design & KiCad Fabrication Bootcamp",
            organization = "DICE Electronics Lab",
            subtitle = "2-day intensive from schematic capture to 4-layer Gerber files.",
            description = "Design your own ESP32 carrier board and get your first batch fabricated through the DICE lab quota.",
            eligibility = "1st & 2nd Year Students",
            domain = "VLSI & FPGA",
            deadline = "Apply by 26 Dec 2026",
            expiresAtMillis = 1798309800000L, // Dec 26, 2026
            applyUrl = "https://forms.gle/dice-kicad-bootcamp"
        ),
        DiceOpportunity(
            id = "opp-expired",
            badge = "Closed",
            category = OpportunityCategory.HACKATHONS,
            title = "Autumn IoT Sprint (Expired Sample)",
            organization = "DICE·CUIET",
            subtitle = "This outdated opportunity is automatically hidden by expiry check.",
            description = "Expired entry to demonstrate automatic filtering of outdated opportunities.",
            eligibility = "All Years",
            domain = "IoT & LoRaWAN",
            deadline = "Closed 01 Nov 2026",
            expiresAtMillis = 1793471400000L, // Nov 1, 2026 (past)
            applyUrl = "https://forms.gle/expired"
        )
    )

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

    val ideaSubmissions = listOf(
        IdeaSubmission(
            id = "IDB-104",
            title = "Weekend Soldering & PCB Rework Clinic",
            description = "Host a 2-hour peer-led SMD soldering clinic every alternate Saturday for 1st-year students.",
            category = IdeaBoxCategory.IDEAS,
            status = IdeaSubmissionStatus.ACCEPTED,
            submittedAt = "08 Dec 2026",
            reviewerNote = "Approved by DICE Lab Leads — scheduled for Jan 2027."
        ),
        IdeaSubmission(
            id = "IDB-102",
            title = "Add Oscilloscope Probes to Lab 108",
            description = "Two bench oscilloscopes in Turing Lab 108 need replacement 10x probes for analog labs.",
            category = IdeaBoxCategory.LABS,
            status = IdeaSubmissionStatus.UNDER_REVIEW,
            submittedAt = "04 Dec 2026",
            reviewerNote = "Inventory check in progress with lab technician."
        ),
        IdeaSubmission(
            id = "IDB-098",
            title = "Feedback on Embedded AI Workshop Pace",
            description = "The TinyML deployment demo was great; sharing the dataset repo 24h earlier would help everyone.",
            category = IdeaBoxCategory.FEEDBACK,
            status = IdeaSubmissionStatus.RECEIVED,
            submittedAt = "10 Dec 2026"
        ),
        IdeaSubmission(
            id = "IDB-091",
            title = "24/7 Overnight Lab Access Without Mentor",
            description = "Requesting unmonitored overnight access to high-voltage battery benches.",
            category = IdeaBoxCategory.LABS,
            status = IdeaSubmissionStatus.DECLINED,
            submittedAt = "25 Nov 2026",
            reviewerNote = "High-voltage benches require faculty/safety supervision per university policy."
        )
    )

    val notifications = listOf(
        DiceNotification(
            id = "not-m1",
            type = NotificationType.ANNOUNCEMENT,
            title = "Members Only: Lab BOM Requisition Open",
            message = "Submit Phase-2 hardware BOM before Wednesday 4 PM at Turing Lab 108.",
            timeAgo = "15m ago",
            isUnread = true,
            targetId = "ann-m1",
            isMembersOnly = true
        ),
        DiceNotification(
            id = "not-1",
            type = NotificationType.ALERT,
            title = "Schedule Update: VLSI & FPGA Clinic",
            message = "Rescheduled from 20 Dec to 24 Dec (2:00 PM) at Picasso Block Lab 302.",
            timeAgo = "30m ago",
            isUnread = true,
            targetId = "evt-3"
        ),
        DiceNotification(
            id = "not-2",
            type = NotificationType.ANNOUNCEMENT,
            title = "New Announcement: Winter Lab Briefing",
            message = "Mandatory ID card & safety induction before 16 Dec at Lab 101.",
            timeAgo = "2h ago",
            isUnread = true,
            targetId = "ann-0"
        ),
        DiceNotification(
            id = "not-3",
            type = NotificationType.DEADLINE,
            title = "Deadline Soon: Robocon Bot Trials",
            message = "Applications close on 22 Dec 2026. Submit your portfolio link.",
            timeAgo = "4h ago",
            isUnread = true,
            targetId = "opp-4"
        ),
        DiceNotification(
            id = "not-4",
            type = NotificationType.EVENT,
            title = "New Event: Embedded AI & Edge Robotics",
            message = "18 Dec · 10:00 AM at Turing Block Lab 204. Seats filling fast.",
            timeAgo = "1d ago",
            isUnread = false,
            targetId = "evt-1"
        ),
        DiceNotification(
            id = "not-5",
            type = NotificationType.REMINDER,
            title = "Reminder: DICE Winter Hardware Sprint",
            message = "Starts 21 Dec at 09:30 AM in Exploretorium Hall.",
            timeAgo = "2d ago",
            isUnread = false,
            targetId = "evt-2"
        )
    )
}
