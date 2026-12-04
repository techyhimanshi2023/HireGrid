# HireGrid 📱

**HireGrid** is an Android application built using Kotlin and Jetpack Compose. It is designed around the recruitment and hiring domain, providing an Android-based platform with structured navigation, session management, and network communication.

## 🚀 Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Android Studio | Development environment |
| Jetpack Compose | Modern declarative UI |
| Material 3 | UI components and theming |
| Navigation Compose | Screen navigation |
| Retrofit | API communication |
| OkHttp | HTTP networking |
| Gson | JSON serialization and deserialization |
| Kotlin Coroutines | Asynchronous operations |
| DataStore Preferences | Local preference and session storage |
| Gradle Kotlin DSL | Build configuration |

## ✨ Technical Highlights

- **Modern UI:** Built with Jetpack Compose and Material 3.
- **Navigation:** Uses Navigation Compose for application navigation.
- **Session Management:** Implements a dedicated SessionManager using DataStore.
- **API Integration:** Uses Retrofit and OkHttp for network communication.
- **Session Synchronization:** Initializes session synchronization with the networking layer.
- **Theming:** Includes a dedicated HireGrid theme.
- **Modular Architecture:** Organizes application components into separate packages.

## 📂 Project Structure

```text
HireGrid/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/com/hiregrid/app/
│           │   ├── core/
│           │   │   ├── datastore/
│           │   │   ├── network/
│           │   │   └── ui/
│           │   │       └── theme/
│           │   │
│           │   ├── presentation/
│           │   │   └── navigation/
│           │   │
│           │   └── MainActivity.kt
│           │
│           └── AndroidManifest.xml
│
├── gradle/
│   └── wrapper/
│
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── hiregrid.db
```

## ⚙️ Getting Started

### Prerequisites

Make sure you have the following installed:

- Android Studio
- JDK 17
- Android SDK 34
- Gradle (configured through the Gradle Wrapper)

### Installation

**1. Clone the repository**

```bash
git clone https://github.com/techyhimanshi2023/HireGrid.git
```

**2. Open the project**

Open Android Studio and select the cloned HireGrid project.

**3. Sync Gradle**

Allow Android Studio to download the required dependencies and synchronize the Gradle project.

**4. Run the application**

- Start an Android emulator or connect an Android device.
- Click the Run button in Android Studio.
- Select your target device and launch the application.

## 📦 Dependencies

The project uses the following major libraries:

- AndroidX Core KTX
- AndroidX Lifecycle
- Jetpack Compose
- Material 3
- Navigation Compose
- Retrofit 2
- OkHttp
- Gson
- Kotlin Coroutines
- DataStore Preferences

## 🛠️ Build Configuration

| Configuration | Version |
|---|---|
| Kotlin | 1.9.23 |
| Android Gradle Plugin | 8.3.2 |
| Compile SDK | 34 |
| Target SDK | 34 |
| Minimum SDK | 24 |
| Java | 17 |
| App Version | 1.0.0 |

## 🔮 Future Improvements

Potential areas for further development include:

- Enhanced recruitment and candidate management workflows.
- Improved user experience and interface design.
- Additional authentication and session management capabilities.
- Advanced search and filtering functionality.
- Expanded application testing and performance optimization.

## 👩‍💻 Author

**Himanshi**

GitHub: [@techyhimanshi2023](https://github.com/techyhimanshi2023)

## 📄 License

This project is available for educational and development purposes. Add a suitable open-source license if you intend to distribute or reuse the project publicly.

---

⭐ If you find this project interesting, consider giving the repository a star!
