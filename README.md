# Echo Walk (FIT5046 Assessment 4)

Echo Walk is a Jetpack Compose fitness companion built for FIT5046 Assessment 4. The app simulates an eco-themed walking experience where users log steps, earn EcoPoints, plan workouts, and redeem trees. It showcases end-to-end Android development with Firebase authentication, Room persistence, Google Calendar integration, and Material 3 UI.

## Key Features

- **Authentication**  
  - Email/password sign-up and login with optional Remember me.  
  - Google Sign-In using Firebase Auth (with password reset support).
- **Dashboard**  
  - Live metrics for steps, distance, calories, heart rate, and active time (simulated via `SensorRepository`).  
  - Safety alert when heart rate passes a threshold and EcoPoints milestone toast when users reach 1,000 points.  
  - EcoPoints balance synced across sessions through Room + Firestore.
- **Workout Planning**  
  - Create, list, and delete running plans with distance and start time.  
  - Plans persist locally in Room.  
  - Optional Save & Sync to Calendar pushes events to Google Calendar via Retrofit + Google Calendar API.
- **History**  
  - Rolling five-day overview of steps, distance, calories, and active minutes with MPAndroidChart visualisation.  
  - Todays entry merges the latest dashboard metrics in real time.  
  - CSV seeds in `app/src/main/assets` allow deterministic history data.
- **Tree Store & EcoPoints**  
  - Browse the tree catalogue, search, favourite, and plant trees using EcoPoints.  
  - `My Trees` records redemptions; both screens backed by Room for offline support.
- **Profile Management**  
  - View and edit personal profile details saved to Firestore.  
  - Toggle a daily reminder backed by AlarmManager/Notification.  
  - Quick actions to open Tree Store, My Trees, adjust EcoPoints (for testing), and sign out.

## Architecture Overview

- **UI Layer**  Jetpack Compose screens (Dashboard, Plan, History, Profile, Tree Store, etc.) following Material 3 guidelines.
- **State Management**  MVVM with `ViewModel` + `StateFlow`/`MutableStateFlow` to drive composables reactively.
- **Data Layer**  
  - **Room** (`EcoPointsDatabase`) with DAOs for EcoPoints, plans, planted trees, and dashboard snapshots.  
  - **Repositories** (e.g., `EcoPointsRepository`, `PlanRepository`, `PlantedTreeRepository`) abstract storage concerns.  
  - **Firebase** for authentication and Firestore profile storage.  
  - **Google Calendar API** handled via `CalendarRetrofit` + `GoogleCalendarRepository`.  
  - **Sensor simulation** (`SensorRepository`, `SensorProvider`) feeds mock step and heart-rate data.

```
app/
 +-- src/main/java/com/example/fit5046assignment
      +-- calendar/              # Retrofit client + repository for Google Calendar API
      +-- data/                  # Room entities, DAOs, repositories, user models
      +-- reminder/              # AlarmManager + notification helpers
      +-- sensors/               # Simulated live metrics provider
      +-- ui/                    # Theme setup
      +-- DashboardScreen.kt     # Home dashboard composable
      +-- PlanScreen.kt          # Plans list & creation flow
      +-- HistoryScreen.kt       # Five-day history with charts
      +-- TreeStoreScreen.kt     # Searchable tree catalogue
      +-- ProfilePreferencesScreen.kt  # Profile & reminders
      +-- ...
```

## Tech Stack

- Kotlin, Jetpack Compose, Material 3, Navigation Compose
- Firebase Authentication & Firestore
- Room Persistence Library + KSP
- Retrofit, OkHttp, Moshi, Google Calendar API client
- MPAndroidChart for history graphs
- Coil for image loading
- AlarmManager & notifications for reminders
- Coroutines + StateFlow for reactive data streams

## Getting Started

1. **Clone the repo**
   ```bash
   git clone https://github.com/<your-org>/FIT5046-Group06.git
   cd FIT5046-Group06
   ```
2. **Firebase configuration**
   - Create a Firebase project (or reuse the assignment project).
   - Enable **Email/Password** and **Google** providers in Authentication.
   - Add Android app `com.example.fit5046assignment` with your debug SHA-1/256 fingerprints.  
     - For a default debug keystore:  
       `keytool -list -v -alias androiddebugkey -keystore %USERPROFILE%\.android\debug.keystore -storepass android -keypass android`
   - Download the latest `google-services.json` and place it in `app/`.
3. **Google APIs**
   - Enable Google Calendar API in the same Google Cloud project.  
   - Configure the OAuth consent screen and add your testers.  
   - Ensure the **Web client ID** in Firebase matches `res/values/strings.xml` (`default_web_client_id`).
4. **Sync & run**
   - Open the project in Android Studio (Giraffe+).  
   - Sync Gradle; confirm that Compose/Google services plugins resolve.  
   - Run the `app` configuration on an Android 8.0 (API 26) or higher emulator/device.

## Usage Notes

- The dashboard simulates live metrics; press **Start/Pause** to stream data.  
- A heart rate above 120 bpm triggers a safety alert banner.  
- Accumulated EcoPoints hit 1,000 triggers a milestone prompt; you can plant a tree from the Tree Store.  
- Plans saved while signed in with Google can be synced to the users calendar.  
- Daily reminders require granting notification permissions (Android 13+).

## Testing & Quality

- Compose preview tooling is enabled via `debugImplementation` dependencies.  
- Manual testing scenarios are documented in the assessment artefacts (Tree Store, Plan, Profile flows).  
- Add instrumentation/UI tests under `app/src/androidTest/java/` as needed.

## Contributors

- Wenshi Liao  Dashboard & History analytics, Room integration
- Sen Cao  Authentication flows, Google Sign-In, Calendar sync
- Tianze Shen  Tree Store & heart-rate safety experience
- Ruwang Lin  Profile, reminders, EcoPoints persistence

## License

This project is provided for the FIT5046 Echo Walk assignment. Use it for academic purposes only unless the owners grant permission.
