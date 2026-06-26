# Explorer - Offline-First Smart Travel Companion

Explorer is a secure, offline-first, Material 3-compliant travel assistance application built with Jetpack Compose and Kotlin. It is designed to empower travelers with offline navigation, verified points of interest, an AI-powered travel assistant, and a local distress/rescue communication network.

## Key Features

### 🗺️ Interactive Vector Maps & Local Cache
* **Dynamic Offline Grids**: Interactive custom Canvas rendering of regional street maps, parks, lakes, and marked coordinates.
* **Pre-Bundled Regions**: Manage and activate preloaded regional map grids and verified spot listings (e.g., Bangalore, Paris, Tokyo) for 100% offline usage.
* **Simulated Network Toggle**: Effortlessly toggle between online and offline states directly on the main interface to test caching behavior.

### 🔍 Explore Verified Points of Interest (POIs)
* **Categorized Discovery**: Rapidly search food spots, tourist locations, and accommodations.
* **Smart Filter & Search**: Instant filtering of saved POIs by name, subcategory, ratings, price levels, operating hours, and custom description tags.

### 🤖 Smart Travel AI Guide
* **Gemini API Integration**: Leverage the Gemini 3.5 Flash model directly within the app for travel assistance.
* **Intelligent Recommendations**: Ask for optimized scenic paths, custom itineraries, bus etiquette, or local tips.
* **Graceful Fallbacks**: Responsive loading states and offline notice fallbacks.

### 🛡️ Safety Hub & SOS Emergency Beacon
* **Safety Check-In Timer**: Configurable countdown thresholds (e.g., 10 seconds to 4 hours). If not canceled, it auto-triggers a distress alert.
* **Emergency Contacts**: Register up to 5 verified contact profiles with direct deletion/addition safeguards.
* **Helpline Card Decks**: Instant offline references containing local emergency numbers and essential survival guides (CPR, catastrophic bleeding, wild protocol).
* **SOS Active distress**: A high-impact blinking distress console displaying real-time live telemetry, rescue proximity estimates, and broadcast logs. Hides navigation to keep the user focused.

### 🤝 Volunteer Responder Portal
* **Helper Mode**: Volunteer to assist other travelers in danger. Enable scanning for local distress beacons.
* **Custom Alert Perimeter**: Set alert radii ranging from 500m to 5km.
* **Privacy-Preserving Alerts**: Interactive notification cards that conceal exact target details until a helper accepts the rescue request.

### 🔒 Privacy and Compliance (GDPR/CCPA)
* **Right to Access (Export)**: Instantly export all locally stored profile metadata, emergency logs, and contacts in standard JSON format.
* **Right to be Forgotten (Erase)**: Permanently purge all account data and settings from the local storage securely.

---

## Technical Stack & Architecture

* **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material Design 3 (M3) styling.
* **Language**: Kotlin with Coroutines and StateFlow for unidirectional data flow.
* **Architecture**: Model-View-ViewModel (MVVM) pattern with robust repository layering.
* **State Management**: Reactive state-driven UI employing standard Compose state collection (`collectAsState`).
* **Storage & Local DB**: Room Database (SQLite) for offline-first local data caching.
* **API Communication**: OkHttp / Retrofit for robust internet-dependent API calls (e.g. Gemini).

---

## Getting Started

### Prerequisites
* **Android SDK**: Compile SDK `34` or higher, Target SDK `34` or higher.
* **Kotlin**: JVM-target compiler matching the Gradle toolchain.

### Configuration & API Credentials
Explorer uses the Gemini API for smart travel recommendations. To set up your API key safely:
1. Open the **Secrets panel** in your AI Studio editor.
2. Add a new secret with the key `GEMINI_API_KEY`.
3. The Gradle build system will securely load the key during compilation using the Secrets Gradle Plugin.

> ⚠️ **Note**: Do not hardcode or commit keys to your repository.

### Running & Building
To compile and assemble the debug application package, execute:
```bash
gradle assembleDebug
```
For checking unit and state tests:
```bash
gradle :app:testDebugUnitTest
```
