# DICE — Department of Interdisciplinary Courses in Engineering

Official mobile companion app for **DICE, Chitkara University (Rajpura Campus)** — built to connect students with lab announcements, workshops, hackathons, funded research projects, opportunities, Hall of Fame milestones, and the DICE student community.

---

## ✨ Key Features

### 🔐 Authentication & Onboarding
- **University Email Authentication**: Restricted to `@chitkara.edu.in` student accounts.
- **Multi-Step Onboarding**: Roll number & university email, identity verification, name input, academic details (`CSE`, `CSE-AIML`, `CSE-AIFT`, `ECE`, `ME` & year/semester), and interest selection.
- **Animated DICE Boot Intro**: Signature 3D isometric DICE cube & wordmark launch animation.

### 🏠 Home Dashboard & Navigation
- **Focused Home Feed**: Pinned & latest announcements, upcoming events, recommended opportunities, and quick navigation.
- **Explore Hub**: Cleanly organizes secondary sections (*Opportunities*, *Open Projects*, *DICE Hall of Fame*, *Past Events Archive*, *IdeaBox*, *Announcements*, and *DICE WhatsApp Group*).
- **Smooth Transitions & Back Stack**: Hardware-accelerated parallax push/pop transitions, directional tab switching, and preserved tab scroll state.

### 📅 Events, Past Archive & Calendar
- **Upcoming Events**: Category filters (*Workshops*, *Hackathons*, *Seminars*), featured hazard-bordered poster cards, external registration links, deadlines, bookmarking, sharing, **Add to Google Calendar**, and **Remind Me** toggles.
- **Past Events Archive**: Dedicated archive with attendance stats, highlights, outcomes, event feedback/ratings, and bundled in-app photo galleries with lightbox view.
- **Calendar & My Schedule**: Monthly calendar view, upcoming events, and saved personal schedule.

### 📢 Announcements & Notifications
- **Official Announcements**: Categories (*General*, *Important*, *Deadlines*, *Updates*), priority badges, pinned notices, read/unread tracking, poster banners, and announcement archive.
- **Notifications Inbox**: In-app notification center, deep links to target events/announcements/opportunities, mark-all-read, local push alerts, and granular notification preferences.

### 🏆 Hall of Fame, Opportunities & Projects
- **DICE Hall of Fame**: Real DICE milestones, hackathon wins (Plinth 1st Place, Internal SIH, IIT Jodhpur, IIT Mandi Xpecto, SAP Hackfest, Shopclues, PPCB), ₹11.5L+ funded grants, and 20+ patents with bundled in-app photography.
- **Opportunities**: Hackathons, internships, competitions, workshops, fellowships, and research opportunities with eligibility, deadlines, bookmarking, and automatic expiry of outdated listings.
- **Open Projects**: Browse active lab prototypes, required skills, faculty mentors, and apply to join student teams.

### 📝 Apply to DICE & Community
- **Membership Application**: Interactive form with **Branch** (`CSE`, `CSE-AIML`, `CSE-AIFT`, `ECE`, `ME`), **Semester** (`Semester 1`–`8`), and **10 Preferred Lab Track** dropdowns, plus live application status tracking (*Not Applied*, *Pending Review*, *Accepted*, *Needs Revision*).
- **DICE WhatsApp Group QR**: Dedicated scan-ready QR code page (accessible from Explore and unlocked upon application acceptance).

### 💡 IdeaBox, Search & Profile
- **IdeaBox**: Submit lab ideas, suggestions, and feedback with category selection and live status tracking (*Received*, *Under Review*, *Accepted*, *Declined*).
- **Universal Search & Discovery**: Search across announcements, events, past events, opportunities, and achievements with category filters and sorting (*Newest*, *Upcoming*, *Deadline*, *Interest Match*).
- **Student Profile & Settings**: Edit permitted profile details, manage interests, view saved events/opportunities/IdeaBox submissions, toggle app preferences, and sign out.

---

## 🛠️ Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin `2.2.10` |
| **UI Framework** | Jetpack Compose + Material 3 (Compose BOM `2026.02.01`) |
| **Typography** | `Space Grotesk` (Headings) & `Plus Jakarta Sans` (Body) |
| **Android SDK** | Min SDK `26` · Target / Compile SDK `37` |
| **Build System** | Gradle (`AGP 9.4.1`) |
| **Backend (In Progress)** | Supabase (Auth, Postgres, RLS, Storage, Edge Functions) |
| **Companion Web Admin** | `admin-web/` (HTML/CSS/JS) |

---

## 📁 Project Structure

```text
dice-app/
├── app/
│   ├── src/main/java/com/example/dice_app/
│   │   ├── auth/           # AuthRepository & session/profile persistence
│   │   ├── model/          # Data models, enums, and sample/real DICE data
│   │   ├── notifications/  # Local notification helper
│   │   ├── ui/
│   │   │   ├── components/ # Shared chrome, HazardBorderCard, DICE intro overlay
│   │   │   ├── screens/    # All app screens (Home, Events, Explore, Apply, etc.)
│   │   │   └── theme/      # Color palette, Typography, Theme
│   │   └── MainActivity.kt # Root navigation, state management & transitions
│   └── src/main/res/       # Adaptive launcher icons, vector logos, bundled media
├── admin-web/              # Web admin panel prototype
└── gradle/                 # Version catalog (libs.versions.toml)
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** (latest stable with JDK 11+)
- Android device or emulator running **Android 8.0 (API 26)+**

### Build & Run Locally
1. Clone the repository:
   ```bash
   git clone https://github.com/sambhavj25/dice-app.git
   cd dice-app
   ```
2. Open the project in **Android Studio**, or build the debug APK from the terminal:
   ```powershell
   .\gradlew.bat assembleDebug
   ```
3. *(Optional — for live Supabase auth)* Update `SUPABASE_URL` and `SUPABASE_ANON_KEY` in `app/src/main/java/com/example/dice_app/auth/AuthRepository.kt`.

---

## 👥 Team

- **Sehjal Saxena** — Team Leader
- **Sambhav Jain** — Teammate
- **Deepak Rawat** — Teammate

---

## 🗺️ Roadmap

- [x] Complete Android frontend UI/UX across all student workflows
- [x] Real DICE Hall of Fame data & bundled in-app event/achievement media
- [x] Custom DICE adaptive launcher icon, typography & hazard-strip design system
- [ ] Supabase backend integration (Auth, Postgres, RLS, Storage & Edge Functions)
- [ ] Live push notifications (FCM) & scheduled event reminders
- [ ] Admin web panel integration for posting content & reviewing applications
