# AgroWorld (Android)

Native Android app — package `com.project.agroworldapp`, version 3.0.6 (versionCode 6),
minSdk 21, targetSdk 32. Built in this Replit environment for sideloading as a debug APK.

## Build pipeline

- JDK 17 from Nix store: `/nix/store/bk2hgshkd3a9v4hrs9gjmxfkzvflgydx-openjdk-17.0.15+6`
- Android SDK installed under `/home/runner/workspace/.android-sdk`
- Workflow `Build APK` runs:
  `JAVA_HOME=… ANDROID_HOME=… PATH=… ./gradlew assembleDebug --no-daemon --console=plain`
- Output: `app/build/outputs/apk/debug/app-debug.apk` (~12 MB)
- Gradle 7.4, Android Gradle Plugin 7.3

## Architecture summary

- Single-module app, MVVM (Activity/Fragment + `AgroViewModel` via factory).
- Theme: `Theme.AgroWorld` (NoActionBar). All `getSupportActionBar()` calls are
  null-checked because the action bar is never created.
- Launcher: `SplashScreen` → `DashboardActivity` (no auth gate).

## Data sources (no auth, no Firebase)

| Surface           | Source                                                            |
|-------------------|-------------------------------------------------------------------|
| Weather           | OpenWeatherMap (`api.openweathermap.org/data/2.5/`)               |
| Articles content  | SheetDB (`sheetdb.io/api/v1/<sheet-id>`)                          |
| Shopping products | DummyJSON `/products` mapped to `ProductModel`                    |
| Book Vehicle      | DummyJSON `/products/category/vehicle` mapped to `VehicleModel`   |
| Cart              | Local `SharedPreferences` JSON (`utils/LocalCartStorage.java`)    |
| Payment history   | Local `SharedPreferences` JSON (`utils/LocalPaymentHistoryStorage.java`) |
| Tasks/Reminders   | Room DB (`db/FarmerDatabase`) + AlarmManager                      |
| Razorpay payments | Razorpay Checkout SDK (`BuildConfig.RAZORPAY_KEY_ID`)             |

DummyJSON wrapper lives in `network/dummyjson/` (`DummyJsonApi`,
`DummyProduct`, `DummyProductsResponse`). Prices from DummyJSON are converted to
INR (×83) for display.

## Removed (April 2026 refactor)

Firebase has been completely stripped:

- Plugins removed: `com.google.gms.google-services`, `com.google.firebase.crashlytics`
- Dependencies removed: firebase-bom, firebase-auth, firebase-storage,
  firebase-analytics, firebase-database, firebase-crashlytics, play-services-auth
- Files deleted: `app/google-services.json`,
  `SignInActivity`, `SignUpActivity`, `UserProfileActivity`,
  `ManufactureActivity`, `ManufactureDataActivity`,
  `TransportActivity`, `TransportDataActivity`,
  their layouts, the admin viewholders (`ProductAdminViewHolder`,
  `VehicleAdminViewHolder`) and admin listeners.
- `Constants.identifyUser`, `safeUserEmail(Context, FirebaseUser)` etc. were
  trimmed to context-only / no-arg variants.
- `LocalAssetLoader` and the `assets/sample_*.json` bundled fallbacks are gone
  now that the DummyJSON API is the source of truth.

## Useful files

- `app/build.gradle` — single-module dependencies (no Firebase)
- `build.gradle` — top-level plugins (no google-services classpath)
- `app/src/main/AndroidManifest.xml` — only the reachable activities are listed
- `app/src/main/java/com/project/agroworldapp/viewmodel/AgroViewModel.java`
  — central data fetcher; talks to OpenWeatherMap, SheetDB, DummyJSON, and
  the local SharedPreferences stores.
- `app/src/main/java/com/project/agroworldapp/utils/Constants.java`
  — shared helpers; logout, locale, validation, image binding.

## User preferences

- Cleartext HTTP allowed (`android:usesCleartextTraffic="true"`) so the
  in-app news WebViews keep working on `krishijagran.com`.
- App icon download URL (`Constants.APP_ICON_LINK`) now points to a public
  GitHub raw URL rather than the old Firebase Storage bucket.
