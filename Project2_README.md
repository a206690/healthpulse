# SDG 3 Step Tracker — Project 2

**TM2213 Mobile Application Programming**
**Matric No:** A206690 **Name:** SUBOZIHAO **Instructor:** Rimaniza
**SDG 3:** Good Health and Well-being

Project 2 upgrades the Project 1 / Lab 5 app into a **fully connected, persistent and
hardware-aware** application. It keeps the same SDG 3 theme and grows from 6 screens
to **9 screens**.

---

## 1. What is new in Project 2

| Pillar (guideline) | Implementation | Where |
|---|---|---|
| **Local persistence — Room** | `records` table lives in SQLite; records survive app restart | `data/local/*`, `data/StepRepository.kt` |
| **Cloud — Firebase Firestore** | "Community Cloud" screen uploads the local rows to `community_records` and reads the newest 20 back | `data/cloud/FirestoreRepository.kt`, `ui/CloudScreen.kt` |
| **Internet — REST API** | "Environment" screen calls **Open-Meteo Air Quality** with Retrofit + Gson and shows US AQI, PM2.5, PM10, European AQI | `data/remote/AirQualityApi.kt`, `ui/EnvironmentScreen.kt` |
| **Hardware sensor** | "Motion Sensor" screen reads the **accelerometer**, counts steps with a low-pass filter + peak detection, and saves them to Room | `ui/MotionScreen.kt` |

### Screens (9)

| # | Screen | Purpose |
|---|---|---|
| 1 | Home | Dashboard: total steps, goal, menu to all screens |
| 2 | Log activity | Form that adds one Room record |
| 3 | History | List of Room records |
| 4 | Record detail (`record/{day}`) | Detail via navigation argument |
| 5 | Statistics | Totals, average, best/worst, goal days |
| 6 | Profile | Name + daily goal (ViewModel state) |
| 7 | **Environment** | Live air quality (REST API, Retrofit) |
| 8 | **Community Cloud** | Sync to Firestore + community feed |
| 9 | **Motion Sensor** | Accelerometer step counter |

All nine read from one `TrackerViewModel`, so the numbers stay consistent everywhere.

---

## 2. How the four pillars work

### Room (local)
`StepRecordEntity` (table `records`) → `StepRecordDao` → `StepRepository` →
`TrackerViewModel.records`. The DAO returns a `Flow`, so the UI updates by itself when a row
is inserted. Total steps on Home are computed from the rows (`combine(_profile, records)`),
so the Home card can never disagree with the History list.

### Retrofit (Internet)
```
GET https://air-quality-api.open-meteo.com/v1/air-quality
    ?latitude=2.9236&longitude=101.7747
    &current=pm2_5,pm10,us_aqi,european_aqi&timezone=auto
```
Free, no API key. `AirQualityApi` is the Retrofit interface; `AirQualityResponse` /
`AirQualityCurrent` are the Gson DTOs. The ViewModel calls it in `viewModelScope` and
publishes `AirUiState` (Idle / Loading / Success / Error). `INTERNET` permission is in the
manifest.

### Firestore (Cloud)
Collection `community_records`, document id `{matric}_{day}_{steps}` — the id is built from the
row content, so syncing the same list twice updates the same documents instead of creating
duplicates. `pushRecords()` uses a `WriteBatch`; `fetchCommunity()` orders by `updatedAt` and
takes 20 documents. `CloudUiState` mirrors the API state.

### Accelerometer (Sensor)
`SensorManager` + `TYPE_ACCELEROMETER`, registered in a `DisposableEffect` and unregistered in
`onDispose` (so it stops when you leave the screen). The magnitude is low-pass filtered
(`0.7 old + 0.3 new`); a step is counted when the value rises above **11.5 m/s²** and falls
back below **10.0 m/s²**, at least **300 ms** apart. "Save steps to Room" writes one row.

---

## 3. Project structure

```
app/src/main/java/com/example/a206690_subozihao_rimaniza_project2/
├── data/
│   ├── local/AppDatabase.kt, StepRecordDao.kt, StepRecordEntity.kt
│   ├── StepRepository.kt, TrackerData.kt
│   ├── remote/AirQualityApi.kt          (Retrofit interface + DTOs + service)
│   └── cloud/FirestoreRepository.kt     (Firebase Firestore)
├── ui/
│   ├── HomeScreen.kt, LogActivityScreen.kt, HistoryScreen.kt, DetailScreen.kt,
│   │   StatisticsScreen.kt, ProfileScreen.kt, ScreenComponents.kt
│   ├── EnvironmentScreen.kt, CloudScreen.kt, MotionScreen.kt   (new)
│   ├── TrackerViewModel.kt, UiStates.kt
│   ├── navigation/AppNavHost.kt
│   └── theme/*
└── MainActivity.kt
```

---

## 4. Firebase setup (required to enable the Cloud screen)

The project builds **without** Firebase so you can run the other screens immediately; the
Cloud screen shows "Not configured" until you do these steps.

1. Go to <https://console.firebase.google.com> → **Add project** → name it (e.g. `sdg3-tracker`).
2. In the project → **Add app** → Android. Package name: `com.example.a206690_subozihao_rimaniza_project2`.
3. Download **`google-services.json`**.
4. Put it in **`app/google-services.json`** (same folder as `app/build.gradle.kts`).
5. In the Firebase console → **Build → Firestore Database → Create database** →
   start in **test mode** (for the demo), region e.g. `asia-southeast1`.
6. Rebuild and run the app. The Cloud screen should now show **Firebase: Configured**.
   - **Sync my records to Firestore** uploads every Room row.
   - **Load community feed** reads them back.

`app/build.gradle.kts` applies the `google-services` plugin only when `app/google-services.json`
exists, so the build never breaks while the file is missing.

Security note: Firestore test mode expires after 30 days. For the demo it is fine; do not put
personal data in it.

---

## 5. Build and run

Requirements: Android Studio (AGP 9.4.1, Gradle 9.6.0, compileSdk 37), JDK 17, Android device
or emulator with API 24+.

```bash
# from the project folder
./gradlew assembleDebug          # builds app/build/outputs/apk/debug/app-debug.apk
```

Or open the folder in Android Studio → Run ▶ `app`.

---

## 6. Rubric mapping (Project 2 guidelines)

| Requirement | Where |
|---|---|
| SDG theme continued | SDG 3 Step Tracker — same theme, same data model |
| ≥ 7 screens | 9 screens (see table above) |
| Room | `data/local/*`, `TrackerViewModel.addRecord()` |
| Firestore | `data/cloud/FirestoreRepository.kt`, `CloudScreen.kt` |
| REST API | `data/remote/AirQualityApi.kt`, `EnvironmentScreen.kt` |
| Sensor | `MotionScreen.kt` (accelerometer) |
| README (description, SDG, setup, features) | this file |

---

## 7. Demo flow (for VSR video and live Q&A)

1. **Home** → Log activity → add a record → **History** shows it (Room, persists after restart).
2. **Statistics** → numbers update from the same shared ViewModel.
3. **Motion Sensor** → shake the phone → steps increase → **Save steps to Room**.
4. **Environment** → **Refresh live data** → US AQI / PM2.5 / PM10 from the internet.
5. **Community Cloud** → Sync → Load community feed (needs google-services.json).
6. **Code** → show `AirQualityApi` (Retrofit interface) and the `SensorEventListener`.

### Live modification prompts (Q&A)
- Change the API to another city: edit `BANGI_LAT` / `BANGI_LON` in `TrackerViewModel`.
- Change the step threshold: `11.5f` / `10.0f` in `MotionScreen`.
- Add a Room field: add a column to `StepRecordEntity`, bump the version, done.
- Change the Firestore collection name: `community_records` in `FirestoreRepository`.
