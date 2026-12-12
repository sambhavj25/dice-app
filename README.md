<div align="center">

<img src="./admin-web/dice-logo.svg" alt="DICE - Department of Interdisciplinary Courses in Engineering" width="320" />

# DICE App — Chitkara University

**Department of Interdisciplinary Courses in Engineering (DICE)**  
*Official Android Companion: Lab Announcements, Events, Hall of Fame, Open Projects, Opportunities & Community*

<p>
  <a href="https://github.com/sambhavj25/dice-app"><img src="https://img.shields.io/badge/Android_App-Kotlin_%2B_Compose-c81e1e?style=for-the-badge" alt="Android App" /></a>
  <a href="https://sehjalsaxena.github.io/dice-website/"><img src="https://img.shields.io/badge/DICE_Website-Live_Reference-111113?style=for-the-badge" alt="DICE Website Reference" /></a>
  <a href="https://github.com/sambhavj25/dice-app/commits/main"><img src="https://img.shields.io/badge/Branch-main-15803d?style=for-the-badge" alt="Main Branch" /></a>
</p>

<p>
  <img src="https://img.shields.io/badge/Kotlin-2.2.10-111113?style=flat-square&logo=kotlin&logoColor=facc15" alt="Kotlin 2.2.10" />
  <img src="https://img.shields.io/badge/Jetpack_Compose-2026.02.01-111113?style=flat-square&logo=jetpackcompose&logoColor=facc15" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Material_3-Adaptive_UI-111113?style=flat-square" alt="Material 3" />
  <img src="https://img.shields.io/badge/AGP-9.4.1-111113?style=flat-square&logo=android&logoColor=facc15" alt="AGP 9.4.1" />
  <img src="https://img.shields.io/badge/Min_SDK-26_(Android_8.0)-111113?style=flat-square" alt="Min SDK 26" />
  <img src="https://img.shields.io/badge/Backend-Supabase_(Planned)-15803d?style=flat-square&logo=supabase&logoColor=facc15" alt="Supabase" />
</p>

</div>

---

## Table of Contents

- [Overview](#overview)
- [Key Engineered Features](#key-engineered-features)
- [Screens & Navigation Routes](#screens--navigation-routes)
- [Design System & Performance](#design-system--performance)
- [Repository Structure](#repository-structure)
- [Local Development & Build](#local-development--build)
- [Backend Integration (Supabase)](#backend-integration-supabase)
- [Roadmap](#roadmap)
- [Built by Team Runtime](#built-by-team-runtime)

---

## Overview

The official native Android application for the **Department of Interdisciplinary Courses in Engineering (DICE)** at **Chitkara University, Rajpura Campus (Punjab, India)**.

Built around the same tactile visual identity as the physical DICE campus workspace and [`dice-website`](https://sehjalsaxena.github.io/dice-website/)—amber-and-black hazard borders, warm paper-stone surfaces (`#FAF8F4`), deep obsidian cards (`#111113`), the 3D isometric DICE vector mark, and `Space Grotesk` + `Plus Jakarta Sans` typography—the app brings DICE announcements, events, Hall of Fame achievements, open lab projects, opportunities, and student onboarding into a fast, mobile-first experience.

### What’s Inside
- **Complete Student Onboarding**: `@chitkara.edu.in` email authentication, identity verification, roll number, branch (`CSE`, `CSE-AIML`, `CSE-AIFT`, `ECE`, `ME`), year/semester, and interest selection
- **Real DICE Hall of Fame & Bundled Media**: Plinth 1st Place, Internal SIH, IIT Jodhpur, IIT Mandi Xpecto, SAP Hackfest, Shopclues, PPCB, **₹11.5L+ funded grants**, and **20+ patents** with 14 bundled in-app photos
- **End-to-End Student Workflows**: Events + Past Archive, Calendar & Schedule, IdeaBox, Opportunities with auto-expiry, Open Projects, Apply to DICE, WhatsApp Community QR, Notifications, and Universal Search

---

## Key Engineered Features

| Module | Highlights |
| :--- | :--- |
| **Boot Intro & Branding** | Signature 3D isometric DICE cube & wordmark boot animation, custom adaptive launcher icon, and `HazardBorderCard` poster frames |
| **Auth & Onboarding** | Multi-step `@chitkara.edu.in` login/signup, verification flow, academic setup (`CSE`, `CSE-AIML`, `CSE-AIFT`, `ECE`, `ME`), and interest picker |
| **Home & Explore Hub** | Focused Home feed (pinned notices, upcoming events, recommended opportunities) paired with a clean **Explore** hub for secondary modules |
| **Events & Past Archive** | Category filters (*Workshops*, *Hackathons*, *Seminars*), Google Calendar export, **Event Passes**, bookmarks, reminders, ratings, and swipeable/zoomable photo galleries |
| **Announcements & Alerts** | Pinned & priority badges, read/unread state, official dark hazard-bordered poster banners, and notification inbox with granular preferences |
| **Apply & WhatsApp QR** | Dropdown selectors for Branch, Semester (`1–8`), and **10 Lab Tracks**, live application status, and dedicated scan-ready **DICE WhatsApp Group QR** page |
| **IdeaBox & Discovery** | Submit ideas/feedback with status tracking (*Received*, *Under Review*, *Accepted*, *Declined*) + Universal Search with compact Date & Sort dropdowns |
| **Profile & Dark Mode** | Full-screen sub-pages (*Edit Profile*, *Manage Interests*, *My Event Passes*, *Saved Items*, *App Preferences*, *About DICE*) and **Obsidian Dark Mode** |
| **Persistence & Polish** | `DiceRepository` local `SharedPreferences` persistence, `PullToRefreshBox` + shimmer skeletons, actionable empty states, `imePadding()`, Share actions, and haptics |

---

## Screens & Navigation Routes

Top-level navigation uses a persistent `DiceTopBar` + `DiceBottomBar` shell with preserved tab scroll state (`SaveableStateHolder`) and smooth parallax push/pop transitions (`MainActivity.kt`):

| Route / Tab | Screen | Purpose |
| :--- | :--- | :--- |
| `DiceTab.HOME` | `HomeScreen` | Personalized student dashboard & quick navigation |
| `DiceTab.EVENTS` | `EventsScreen` | Upcoming events, filters, calendar & archive shortcuts |
| `DiceTab.EXPLORE` | `ExploreHubScreen` | Hub for Opportunities, Projects, Hall of Fame, Archive, IdeaBox, Announcements & WhatsApp QR |
| `DiceTab.APPLY` | `ApplyDiceScreen` | DICE membership form with dropdowns & application status tracker |
| `DiceTab.PROFILE` | `ProfileScreen` | Student info, edit permitted fields, interests, saved items & app preferences |
| `DiceRoute.EventDetail` | `EventDetailScreen` | Full event poster, venue/time details, external registration & reminders |
| `DiceRoute.PastArchive` / `PastEventDetail` | `PastEventsArchiveScreen` | Conducted event recaps, outcomes, ratings & bundled photo gallery |
| `DiceRoute.AchievementsList` / `AchievementDetail` | `AchievementsScreen` | DICE Hall of Fame milestones, grants, patents & in-app media |
| `DiceRoute.OpportunitiesList` / `OpportunityDetail` | `OpportunitiesScreen` | Hackathons, internships, fellowships & research (auto-expires outdated items) |
| `DiceRoute.ProjectsList` | `ProjectsScreen` | Browse open DICE lab prototypes & apply to join teams |
| `DiceRoute.AnnouncementsList` / `AnnouncementDetail` | `AnnouncementsScreen` | Official notices, priority tags, poster banners & archive |
| `DiceRoute.Calendar` | `CalendarScheduleScreen` | Monthly calendar view, saved events & personal schedule |
| `DiceRoute.IdeaBox` | `IdeaBoxScreen` | Submit ideas/feedback & track review status |
| `DiceRoute.WhatsAppQr` | `WhatsAppQrScreen` | Scan-ready DICE WhatsApp group QR code & join guide |
| `DiceRoute.EditProfile` | `EditProfileScreen` | Full-screen editor for permitted student profile fields |
| `DiceRoute.ManageInterests` | `ManageInterestsScreen` | Full-screen domain interest selector |
| `DiceRoute.EventPasses` | `MyEventPassesScreen` | Registered event passes with scannable `EventPassDialog` |
| `DiceRoute.SavedItems` | `SavedItemsScreen` | Filterable list of saved events & opportunities |
| `DiceRoute.AppPreferencesRoute` | `AppPreferencesScreen` | Intro animation, Quick Nav & Obsidian Dark Mode toggles |
| `DiceRoute.AboutDice` | `AboutDiceScreen` | DICE mission, campus lab spaces & official website link |
| `DiceRoute.Search` | `SearchDiscoveryScreen` | Universal search with category, date & sort filters |
| `DiceRoute.Notifications` | `NotificationsScreen` | In-app notification inbox & alert preferences |

---

## Design System & Performance

- **Typography**: Bundled `Space Grotesk` (Bold/SemiBold headings) and `Plus Jakarta Sans` (body copy) in `res/font/`.
- **Visual Language**: Light stone canvas (`#F9F9F8`) + **Obsidian / Carbon Zinc Dark Mode** (`#0D0D10` / `#16161A`), DICE crimson (`#B91C1C` / `#EF4444`), and cached `drawWithCache` diagonal hazard-stripe paths (`HazardStripeBar` & `HazardBorderCard`).
- **Smooth Transitions**: Hardware-accelerated `AnimatedContent` with `CubicBezierEasing` parallax push/pop (`targetContentZIndex` ordering) and zero `Scaffold` padding jumps between tabs and detail routes.
- **Offline-Ready Assets**: All 14 real event/achievement photos are bundled in `res/drawable-nodpi/` for instant rendering with zero network latency.

---

## Repository Structure

```text
dice-app/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/dice_app/
│   │   │   ├── auth/           # AuthRepository (session, profile & preferences persistence)
│   │   │   ├── data/           # Async suspend DiceRepository & LocalDiceRepository (swappable backend contract)
│   │   │   ├── model/          # DiceModels.kt (data classes, enums & real DICE data)
│   │   │   ├── notifications/  # DiceNotificationHelper.kt (local push alerts)
│   │   │   ├── ui/
│   │   │   │   ├── components/ # DiceChrome, HazardBorderCard, PhotoLightboxDialog, EventPassDialog, DiceSkeletons
│   │   │   │   ├── screens/    # All 25+ Compose screens & Profile sub-pages
│   │   │   │   └── theme/      # Color.kt (Light & Obsidian Dark), Type.kt, Theme.kt
│   │   │   ├── viewmodel/      # DiceViewModel & DiceUiState (StateFlow, viewModelScope, loading/refresh/error)
│   │   │   └── MainActivity.kt # Root auth/onboarding flow, back stack & M3 Shared-Axis/Fade-Through transitions
│   │   └── res/
│   │       ├── drawable/       # Adaptive icon, vector DICE logos (light & dark)
│   │       ├── drawable-nodpi/ # Bundled achievement/event photos & launcher logo PNG
│   │       ├── font/           # Space Grotesk & Plus Jakarta Sans
│   │       └── values/         # strings.xml ("DICE"), themes.xml
│   ├── src/test/               # Unit tests (DiceRepositoryTest)
│   └── build.gradle.kts
├── admin-web/                  # Companion web admin panel prototype (HTML/CSS/JS)
└── gradle/libs.versions.toml   # Dependency version catalog
```

---

## Local Development & Build

### Prerequisites
- **Android Studio** (latest stable with JDK 11+)
- Android device or emulator running **Android 8.0 (API 26)+**

### Commands
```powershell
git clone https://github.com/sambhavj25/dice-app.git
cd dice-app

# Run JVM unit tests
.\gradlew.bat testDebugUnitTest

# Build debug APK
.\gradlew.bat assembleDebug

# Install directly to a connected device via ADB
.\gradlew.bat installDebug
```

---

## Backend Integration (Supabase)

Frontend state and UI workflows are decoupled behind [`DiceViewModel.kt`](./app/src/main/java/com/example/dice_app/viewmodel/DiceViewModel.kt), the async `suspend` [`DiceRepository.kt`](./app/src/main/java/com/example/dice_app/data/DiceRepository.kt) contract, [`AuthRepository.kt`](./app/src/main/java/com/example/dice_app/auth/AuthRepository.kt), and [`DiceModels.kt`](./app/src/main/java/com/example/dice_app/model/DiceModels.kt) — with `isLoading` shimmer skeletons, `PullToRefreshBox`, and `DiceErrorBanner` retry handling already wired into feeds.

To connect your Supabase project:
1. Implement `SupabaseDiceRepository : DiceRepository` and assign it to `DiceRepositoryProvider.current` (replacing all hardcoded `DiceSampleData` in one place).
2. Set `SUPABASE_URL` and `SUPABASE_ANON_KEY` in `app/src/main/java/com/example/dice_app/auth/AuthRepository.kt`.
3. Configure `@chitkara.edu.in` domain enforcement, Postgres tables, RLS policies, and Storage buckets (`event-media`, `achievements-media`, `announcement-posters`, `community-assets`).

---

## Roadmap

- [x] Complete Jetpack Compose frontend across all student, onboarding & Profile sub-pages
- [x] Real DICE Hall of Fame dataset & bundled in-app event/achievement photography
- [x] Custom DICE adaptive launcher icon, typography, Obsidian Dark Mode & hazard-border design system
- [x] Async `suspend` `DiceRepository` + `DiceViewModel` (`StateFlow`), pull-to-refresh, shimmer skeletons, error retry banner & unit tests
- [ ] Supabase backend integration (Auth, Postgres, RLS, Storage & Edge Functions)
- [ ] Real-time FCM push notifications & scheduled event reminders
- [ ] Admin web panel integration (`admin-web/`) for publishing content & reviewing applications

---

## Built by Team Runtime

Created for the **Department of Interdisciplinary Courses in Engineering (Chitkara University)** by **Team Runtime**, led by **Sehjal Saxena**:

| Member | Role & Focus | GitHub |
| :--- | :--- | :--- |
| **Sehjal Saxena** | **Team Leader** · Full Jetpack Compose frontend, 5-step onboarding, DICE vector logos & adaptive launcher icon, intro animation, typography & hazard-strip design system, real Hall of Fame data & bundled media, navigation & performance optimization, `admin-web` prototype, and documentation | <a href="https://github.com/sehjalsaxena"><img src="https://img.shields.io/badge/sehjalsaxena-111113?style=flat-square&logo=github&logoColor=facc15" alt="Sehjal Saxena on GitHub" /></a> |
| **Sambhav Jain** | **Team Member** · Repository initialization, Supabase `@chitkara.edu.in` email authentication setup (`AuthRepository.kt`), and repository maintenance | <a href="https://github.com/sambhavj25"><img src="https://img.shields.io/badge/sambhavj25-111113?style=flat-square&logo=github&logoColor=facc15" alt="Sambhav Jain on GitHub" /></a> |
| **Deepak Rawat** | **Team Member** · Collaborative project development and testing support | <a href="https://github.com/DeepakRawat420"><img src="https://img.shields.io/badge/DeepakRawat420-111113?style=flat-square&logo=github&logoColor=facc15" alt="Deepak Rawat on GitHub" /></a> |
