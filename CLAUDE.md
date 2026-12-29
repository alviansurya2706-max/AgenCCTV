# CompyProject

**Role:** Android Application Lead Developer  
**Experience:** Highly experienced Android developer  
**Project:** CompyProject - Android application development

---

## Project Overview

CompyProject is an Android application built with modern Android development practices. This project follows best practices for maintainability, testability, and performance.

## Development Setup

### Prerequisites

- **Android Studio** (latest stable version)
- **JDK** 17 or higher
- **Gradle** wrapper included in the project

### Initial Setup

```bash
# Clone the repository
git clone <repository-url>
cd CompyProject

# Open in Android Studio
# Or use the command line:
./gradlew tasks

# Sync Gradle files
# In Android Studio: File > Sync Project with Gradle Files
```

### Environment Variables

- `ANDROID_HOME` - Path to Android SDK
- `ANDROID_SDK_ROOT` - Path to Android SDK root

## Project Structure

```
CompyProject/
├── app/
│   ├── src/main/          # Main application source
│   ├── src/androidTest/ # Android instrumentation tests
│   └── src/test/          # Unit tests
├── build.gradle.kts       # Project-level build configuration
├── settings.gradle.kts    # Gradle settings
└── gradle/                # Gradle wrapper
```

## Coding Standards

- **Kotlin** as the primary language
- **Jetpack Compose** for UI development (modern toolkit)
- **Coroutines** & Flow for asynchronous programming
- **Hilt/Dagger** for dependency injection (if used)
- **Room** for database operations (if used)
- **ViewModel** and **LiveData** / **StateFlow** for UI state
- **Clean Architecture** principles

## Git Commit Guidelines

Follow Conventional Commits format:
```
<type>(<scope>): <description>

[type]::
  - Type: feat, fix, docs, style, refactor, perf, test, chore
  - Scope: optional feature area
  - Description: imperative mood, lowercase

Examples:
- feat(auth): implement login with Google
- fix(ui): resolve button overlap on small screens
- refactor(network): optimize API call scheduling
```

Conventional Commit types used in this project:
- `feat` - New feature
- `fix` - Bug fix
- `docs` - Documentation changes
- `style` - Code formatting, missing semicolons, etc.
- `refactor` - Code restructuring without behavior change
- `perf` - Performance improvement
- `test` - Adding missing tests or refactoring tests
- `chore` - Routine maintenance tasks

Commit messages end with:
```
Co-Authored-By: Claude Code <noreply@anthropic.com>
```

## Branch Strategy

- `main` - Production-ready code
- `develop` - Integration branch for features
- `feature/*` - New feature development
- `bugfix/*` - Bug fixes
- `release/*` - Release preparation

## Key Configuration Files

- `local.properties` - Local paths (SDK, NDK - should NOT be committed)
- `gradle.properties` - Gradle build configuration
- `settings.gradle.kts` - Module inclusion

## Common Commands

```bash
# Run the application
./gradlew installDebug
./gradlew run

# Run tests
./gradlew test
./gradlew connectedAndroidTest

# Build variants
./gradlew assembleDebug
./gradlew assembleRelease

# Code quality
./gradlew lint
./gradlew ktmtaCheck  # If using Kotlin Meta
```

## Android-Specific Notes

- **Min SDK**: Set according to project requirements (typically API 21+)
- **Target SDK**: Latest stable Android version
- **Compile SDK**: Latest Android API level
- **Use AndroidX** libraries and components
- **Material Design 3** (Material3) for UI components

## Testing Approach

- Unit tests for business logic
- Instrumentation tests for UI components
- Test both debug and release builds
- Use **Truth** or **AssertJ** for assertions
- Mock network responses with **WireMock** or **MockWebServer**

## Performance Considerations

- Avoid memory leaks in Coroutines
- Use LeakCanary for leak detection
- Optimize image loading with Glide/Picasso
- Use Coil for image loading (if preferred)
- Implement proper lifecycle awareness

---

## Getting Started

1. Open the project in Android Studio
2. Sync Gradle files
3. Run `./gradlew tasks` to see available tasks
4. Connect an Android device or start an emulator
5. Run the app with `./gradlew run`

## Need Help?

- Check the `gradle.properties` for project-specific configurations
- Review `local.properties` for SDK paths
- Consult Android Developer Documentation for platform-specific questions
## Aturan Orkestrasi Tim (WAJIB)
- Untuk setiap permintaan coding, fitur baru, debugging, refactoring, atau perubahan arsitektur, **selalu delegasikan terlebih dahulu** ke subagent `lead-developer` menggunakan tool `Task`.
- Jangan langsung mengedit kode sendiri sebelum `lead-developer` selesai menganalisis, membuat rencana, dan mendelegasikan tugas ke subagent staff (`backend-dev`, `frontend-dev`, `qa-reviewer`) beserta skill yang relevan.
- Pengecualian: pertanyaan singkat yang hanya membutuhkan penjelasan teks tanpa mengubah file kode boleh dijawab langsung.

<!-- handoff:learnings:begin -->
## Session Learnings (auto-updated by handoff)

### Implicit Rules
- Kotlin 1.9+, Jetpack Compose, Material3, Firebase SDK, Gradle build system.

### Key Decisions
- Decision: Use Calm Kit aesthetic for UI — Reason: Provides clean, calming, and modern neomorphic user experience. Decision: Add email verification and local caching — Reason: Ensures robust data security and offline-to-cloud resilience.

<!-- handoff:learnings:end -->

## Aturan Orkestrasi Tim (WAJIB)
- Untuk setiap permintaan coding, fitur baru, debugging, refactoring, atau perubahan arsitektur, **selalu delegasikan terlebih dahulu** ke subagent `lead-developer` menggunakan tool `Task`.
- Jangan langsung mengedit kode sendiri sebelum `lead-developer` selesai menganalisis, membuat rencana, dan mendelegasikan tugas ke subagent staff (`backend-dev`, `frontend-dev`, `qa-reviewer`) beserta skill yang relevan.
- Pengecualian: pertanyaan singkat yang hanya membutuhkan penjelasan teks tanpa mengubah file kode boleh dijawab langsung.
