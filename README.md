# DevTrack — Product Task & Issue Management

Offline Android task tracker built with Kotlin, Jetpack Compose, Material 3, ViewModel, StateFlow, Navigation Compose, Room and coroutines.

## Install into your existing Phase 3 project

This ZIP is a source overlay, not a standalone Gradle project or APK. Back up the current project (or commit it) first. Close or save your open editor tabs. Extract the archive and merge its `app` folder into your existing DevTrack project root, replacing matching files. Keep the existing `ui/theme` package, Gradle wrapper, AndroidManifest and resources. Delete the old `ui/components/TaskEditorDialog.kt` if you no longer need it; it is not used. Apply the four Gradle edits in `GRADLE_SETUP.txt` and sync. The package is `com.example.devtrack`. If your project uses `src/main/kotlin` instead of `src/main/java`, put the files in your existing package tree and avoid duplicates. If the namespace or theme name is different, adjust the imports and declarations consistently.

## Features

- Dashboard showing total, pending, in-progress and completed tasks, plus progress.
- Create/edit on a dedicated screen, delete confirmation and completion toggle.
- Case-insensitive title/description search; combined status and priority filters.
- Room persistence with auto-generated IDs; asynchronous operations and reactive reads.
- Input validation (3–100 title characters, max 1000 description characters), error messages and loading/empty states.
- Activity-scoped ViewModel; lifecycle-aware StateFlow collection; navigation by task ID.

## Architecture

Compose screen -> UI event -> TaskViewModel -> TaskRepository -> TaskDao -> Room.
Room emits Flow<List<Task>> -> ViewModel updates StateFlow<TaskUiState> -> Compose recomposes.

The database starts empty. Phase 3 sample data was in-memory only, and is not migrated. Sample tasks are shown in the dashboard Preview. The app uses the existing dark theme. A completed task toggles back to Pending. No cloud sync, authentication, network, Hilt or destructive migrations are included. The editor awaits a suspend save in its composition scope; leaving/recreating the editor during a save may cancel that wait, so after rotation check whether the task was committed before retrying. Search/filter state survives ordinary rotation via ViewModel but not process death. Editor input uses rememberSaveable. Task records persist across app restarts, except after uninstall/clear data. The Room schema is exported into app/schemas on build; commit this directory. For future schema changes, add migrations.

## Test

Run from Windows PowerShell in the project root:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

Manual verification:
1. Create three tasks; reject a blank title and accept a valid one.
2. Edit a task, verify the ID/total stay unchanged.
3. Mark one complete; check percentage and status counts.
4. Search by title and description; combine both filters; reset filters.
5. Cancel deletion, then confirm deletion; verify counts and empty state.
6. Rotate the device; confirm data remains. Close and reopen the app and confirm persistence.
7. Inspect Room in Android Studio App Inspection > Database Inspector (debug app, supported device).

Unit tests cover validation and filtering. No Android SDK or Gradle build was available in the preparation environment, so compilation and device tests are not verified.

## Git

Use the generated Android Studio .gitignore. Check that local.properties, .gradle/, build/, keystores and secrets are not staged. Keep source files, Gradle wrapper, version catalog and generated Room schemas.

```powershell
git init
git status
git add .
git diff --cached --stat
git commit -m "Build DevTrack offline task manager"
```

If Git already exists, skip git init. If Git requests identity, configure your own user.name and user.email. Never claim the project was independently built or tested if it was not.
