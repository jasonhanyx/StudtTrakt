# StudyTrakt

A native, offline-first Android study tracker inspired by Trakt.tv — organize university subjects like TV series, chapters as seasons, and lectures as episodes.

## Overview

StudyTrakt maps academic coursework onto a familiar media-tracking hierarchy:

- **Subject = Series** (with poster/backdrop imagery, instructor & TA info, department, semester, rating, and notes)
- **Season = Chapter / Unit** (ordered units inside each subject, with per-season progress, info, and reviews)
- **Episode = Lecture** (ordered lectures with duration, overview, notes, external links, and study status)
- **Study History = Watch History** (chronological audit log of status transitions)

All data is stored locally on-device with Room. No account, backend, or internet connection is required.

## Features

- **Dashboard**: Overall academic progress (separating Reached vs. Completed), Continue Studying carousel, 2-column Subject poster grid, and Recently Studied feed.
- **Trakt-Style Subject Details**: Blurred backdrop derived from the subject poster, centered poster card, staff & semester metadata, 5-star personal rating, action bar, horizontal Seasons carousel, and subject-level resource links.
- **Season Details**: Horizontal season switcher carousel and three tabs — **Episodes** (progress & remaining duration, episode cards), **Info** (chapter metadata & links), and **Reviews** (chapter rating, review, and private notes).
- **Episode Details**: Lecture hero header, quick status selector, Start/Stop study session timer, rating & notes, external source links (YouTube, PDF, slides, web), and per-episode activity history.
- **3-Status Academic Tracking**:
  - `UP TO`: Single active frontier marker per subject indicating the latest reached lecture.
  - `DONE`: Studied and completed lecture with preserved completion timestamp.
  - `CANCELED`: Excluded from applicable syllabus counts, remaining counts, and completion percentage denominators.
  - `NOT STARTED`: Implicit initial state for unstarted lectures.
- **Long-Press Multi-Selection**: Select multiple Subjects, Seasons, Episodes, or Source Links for single-item editing, moving between containers, or bulk deletion with confirmation.
- **Study History & Statistics**: Filterable chronological timeline (`All`, `Up To`, `Done`, `Canceled`) with direct episode navigation, plus session-based recorded study time, status counts, and 7-day / 30-day activity charts.
- **Liquid Glass UI**: Floating capsule bottom navigation, floating top toolbars, and segmented controls powered by `io.github.kyant0:backdrop` with graceful translucent fallbacks on older Android versions.

## Tech Stack

- **Language**: Kotlin `2.3.10`
- **UI**: Jetpack Compose (BOM `2024.11.00`), Material 3, Navigation Compose `2.8.4`
- **Liquid Glass**: `io.github.kyant0:backdrop:1.0.6`
- **Persistence**: Room `2.7.1` (with KSP `2.3.6` and lossless schema migrations `v1 -> v4`)
- **Images**: Coil `2.7.0`
- **Build**: Android Gradle Plugin `8.9.1`, Gradle `8.11.1`, `compileSdk = 36`, `minSdk = 26`, `targetSdk = 35`

## Project Structure

```text
app/src/main/java/com/studytrakt/app/
├── MainActivity.kt                 # Root navigation & floating Liquid Glass bottom bar
├── StudyTraktApp.kt                # Application class holding database & repository
├── data/
│   ├── Converters.kt               # Room type converters with legacy status mapping
│   ├── Entities.kt                 # Subject, Season, Lecture, SourceLink, History, Session
│   ├── LectureStatus.kt            # UP_TO, DONE, CANCELED, NOT_STARTED + legacy display labels
│   ├── StudyRepository.kt          # Single source of truth for CRUD, bulk ops & sessions
│   ├── StudyTraktDao.kt            # Room DAO queries, transactions & ProgressMetrics
│   └── StudyTraktDatabase.kt       # Room database (v4) with MIGRATION_1_2..MIGRATION_3_4
└── ui/
    ├── StudyTraktViewModel.kt      # StateFlows for Dashboard, History & Statistics
    ├── components/
    │   ├── Components.kt           # Shared cards, badges, progress bars & selection bar
    │   ├── Dialogs.kt              # AddSubject, Metadata, Poster, Season, Episode & Link dialogs
    │   └── LiquidGlass.kt          # GlassSurface, GlassCard, GlassNavigationBar, GlassToolbar
    ├── screens/
    │   ├── DashboardScreen.kt
    │   ├── SubjectDetailScreen.kt
    │   ├── SeasonDetailScreen.kt
    │   ├── EpisodeDetailScreen.kt
    │   ├── HistoryScreen.kt
    │   └── StatisticsScreen.kt
    └── theme/
        ├── Color.kt
        └── Theme.kt
```

## Setup & Build

### Prerequisites

- JDK 17 or JDK 21
- Android SDK with `platforms;android-36` and `build-tools;36.0.0`

### Build & Test

1. Clone the repository:
   ```bash
   git clone https://github.com/jasonhanyx/StudtTrakt.git
   cd StudtTrakt
   ```
2. Create `local.properties` in the project root pointing to your Android SDK (ignored by Git):
   ```properties
   sdk.dir=C\:\\Users\\<your-user>\\AppData\\Local\\Android\\Sdk
   ```
3. Run unit tests and build the debug APK:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
   The generated APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Screenshots

| Dashboard | Subject Details | Season Details |
| :---: | :---: | :---: |
| *Screenshot placeholder* | *Screenshot placeholder* | *Screenshot placeholder* |

| Episode Details | Study History | Statistics |
| :---: | :---: | :---: |
| *Screenshot placeholder* | *Screenshot placeholder* | *Screenshot placeholder* |

## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
