# KelasKu

**KelasKu** adalah aplikasi Android yang dirancang untuk mendukung manajemen kelas dan pembelajaran digital. Aplikasi ini dibangun menggunakan teknologi modern Android seperti Jetpack Compose, Hilt, Room Database, dan Firebase.

## 🎯 Fitur Utama

- **Onboarding System** - Panduan pengenalan aplikasi untuk pengguna baru
- **Authentication** - Sistem login yang aman dengan Firebase
- **Class Management** - Manajemen pemilihan dan organisasi kelas
- **Real-time Notifications** - Notifikasi melalui Firebase Cloud Messaging (FCM)
- **Dark Mode Support** - Dukungan tema gelap untuk kenyamanan pengguna
- **Local Data Storage** - Penyimpanan data lokal menggunakan Room Database
- **User Preferences** - Preferensi pengguna dengan DataStore

## 🛠️ Tech Stack

### Android & Kotlin

- **Compose** - UI framework modern untuk Android
- **Navigation Compose** - Navigasi antar layar dengan Compose
- **Lifecycle** - Manajemen lifecycle dengan Jetpack Lifecycle

### Dependency Injection

- **Hilt** - Framework dependency injection untuk Android
- **KSP** - Kotlin Symbol Processing untuk code generation

### Database & Storage

- **Room** - Database SQLite dengan type-safe API
- **DataStore** - Penyimpanan preferensi pengguna yang modern

### Backend & Services

- **Firebase** - Backend services (Authentication, Cloud Messaging, dll)
- **Coil** - Image loading library

### Build Tools

- **Gradle Kotlin DSL** - Build configuration dalam Kotlin
- **Android Gradle Plugin 8.x** - Latest Android build system

### Target & Compatibility

- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 36 (Android 15)
- **Compile SDK**: 36
- **Java Version**: 11

## 📁 Struktur Proyek

```
KelasKu/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/mgalihpp/kelasku/
│   │   │   │   ├── data/              # Data layer (repositories, models)
│   │   │   │   ├── di/                # Dependency Injection (Hilt modules)
│   │   │   │   ├── service/           # Services (Firebase messaging, dll)
│   │   │   │   ├── ui/                # UI layer (screens, components, theme)
│   │   │   │   ├── KelasKuApp.kt      # Application class
│   │   │   │   ├── MainActivity.kt    # Main activity
│   │   │   │   └── MainViewModel.kt   # Main view model
│   │   │   └── res/                   # Resources (layouts, strings, colors, dll)
│   │   ├── test/                      # Unit tests
│   │   └── androidTest/               # Instrumentation tests
│   ├── build.gradle.kts               # App-level build configuration
│   └── google-services.json           # Firebase configuration
├── gradle/
│   ├── libs.versions.toml             # Version catalog
│   └── wrapper/                       # Gradle wrapper
├── build.gradle.kts                   # Root build configuration
├── settings.gradle.kts                # Gradle settings
├── gradle.properties                  # Gradle properties
└── README.md                          # File ini
```

## 🚀 Getting Started

### Prerequisites

- Android Studio (Arctic Fox atau lebih baru)
- Java 11 atau lebih baru
- Android SDK 36 atau lebih baru
- Gradle 8.x

### Installation

1. **Clone Repository**

   ```bash
   git clone <repository-url>
   cd KelasKu
   ```

2. **Setup Local Properties** (jika diperlukan)

   ```bash
   # Buat file local.properties di root project
   echo "sdk.dir=<path-to-your-android-sdk>" > local.properties
   ```

3. **Setup Firebase** (jika diperlukan)

   - Letakkan `google-services.json` di folder `app/`
   - Konfigurasi Firebase di [Firebase Console](https://console.firebase.google.com)

4. **Build & Run**

   ```bash
   # Menggunakan Gradle Wrapper
   ./gradlew build
   ./gradlew installDebug

   # Atau buka project di Android Studio dan jalankan melalui Run button
   ```

## 📱 Permission Requirements

Aplikasi memerlukan beberapa permission berikut:

- **INTERNET** - Untuk koneksi jaringan
- **ACCESS_NETWORK_STATE** - Untuk mengecek status jaringan
- **POST_NOTIFICATIONS** - Untuk notifikasi push
- **SCHEDULE_EXACT_ALARM** - Untuk penjadwalan alarm
- **RECEIVE_BOOT_COMPLETED** - Untuk menjalankan service setelah boot
- **VIBRATE** - Untuk feedback vibration
- **USE_EXACT_ALARM** - Untuk alarm yang akurat

## 🏗️ Architecture

Aplikasi mengikuti **MVVM (Model-View-ViewModel)** architecture pattern dengan clean architecture principles:

- **Data Layer** - Menangani semua operasi data (repositories, data sources)
- **Domain Layer** - Business logic dan use cases
- **UI Layer** - Presentation dengan Jetpack Compose

## 🔐 Authentication Flow

1. User membuka aplikasi untuk pertama kali → Onboarding
2. Setelah onboarding → Login Screen
3. User login dengan Firebase Authentication
4. Jika belum memilih kelas → Class Selection Screen
5. Masuk ke Home/Dashboard Screen

## 🔔 Notifications

Aplikasi menggunakan **Firebase Cloud Messaging (FCM)** untuk notifikasi real-time:

- Service: `KelasKuMessagingService`
- Default Channel ID: `kelasku_notifications`

## 📊 Database Schema

Data disimpan menggunakan **Room Database** dengan entities yang didefinisikan di package `data/`.

## 🎨 UI Components

Aplikasi menggunakan **Material Design 3** melalui Jetpack Compose dengan komponen-komponen yang dapat di-reuse di folder `ui/components/`.

## 🧪 Testing

- **Unit Tests** - Tersedia di `src/test/`
- **Instrumentation Tests** - Tersedia di `src/androidTest/`

Jalankan tests dengan:

```bash
./gradlew test                    # Unit tests
./gradlew connectedAndroidTest    # Instrumentation tests
```

## 📦 Build Variants

- **Debug** - Build untuk development dengan debugging features
- **Release** - Build production-ready dengan ProGuard obfuscation

```bash
./gradlew assembleDebug   # Build debug APK
./gradlew assembleRelease # Build release APK
```

## 📝 Configuration

### Version Management

Versi dan dependencies dikelola melalui `gradle/libs.versions.toml` untuk centralized version control.

### Min/Target SDK

- Min SDK: 26 (Android 8.0)
- Target SDK: 36 (Android 15)

## 🔄 Update Dependencies

```bash
./gradlew dependencyUpdates
```

## 🐛 Troubleshooting

### Gradle Sync Error

- Invalidate caches dan restart Android Studio
- Hapus folder `.gradle` dan `build/`
- Jalankan `./gradlew clean build`

### Firebase Issues

- Pastikan `google-services.json` sudah di-copy ke folder `app/`
- Check Firebase Console untuk verifikasi project

### Compose Version Issues

- Update ke latest Android Studio
- Pastikan `libs.versions.toml` sudah di-update

## 📄 License

MIT

## 👤 Author

**Muhammad Galih Pratama** - [@mgalihpp](https://github.com/mgalihpp)

## 📞 Support

Untuk pertanyaan atau issues, silakan buat [GitHub Issue](https://github.com/mgalihpp/kelasku/issues).

---

**Dibuat dengan ❤️ menggunakan Android & Kotlin**
