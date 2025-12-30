# 🌆 CityEvent — Discover Your City

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin)
![Compose](https://img.shields.io/badge/UI-Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose)
![Appwrite](https://img.shields.io/badge/Backend-Appwrite-FD365B?style=for-the-badge&logo=appwrite)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

**CityEvent** is a modern Android application that helps users discover, save, and join events happening in their city.  
The app focuses on a **clean UI/UX**, **scalable architecture**, and **real-world backend integration** using Appwrite.

Built with **Jetpack Compose (Material 3)** and **MVVM architecture**, CityEvent is designed to be maintainable, testable, and easy to extend.

---

## 📱 Screenshots

| Onboarding | Login | Home | Event Details | Profile |
|:---:|:---:|:---:|:---:|:---:|
| <img src="screenshots/onboarding.png" width="160" /> | <img src="screenshots/login.png" width="160" /> | <img src="screenshots/home.png" width="160" /> | <img src="screenshots/detail.png" width="160" /> | <img src="screenshots/profile.png" width="160" /> |

> 📌 Place all screenshots inside a folder named `screenshots` in the root directory.

---

## ✨ Features

### 🔐 Authentication
- User Registration & Login (Email/Password)
- Secure session management via Appwrite Auth
- Auto-login persistence

### 🎉 Event Discovery
- Browse events by category (Music, Art, Tech, etc.)
- View detailed event information:
  - Date & Time
  - Location
  - Description
  - Event Poster

### 💾 Saved Events
- Bookmark favorite events
- View saved events anytime

### 👤 Profile Management
- Upload avatar using **Android Photo Picker** (privacy-friendly)
- Edit user profile information
- Notification preferences

### 🛠️ App Quality
- Graceful network error handling
- Optimized image loading to prevent OOM & GPU memory issues
- Clean separation of concerns (UI, Data, Navigation)

---

## 🛠️ Tech Stack

- **Language:** Kotlin (100%)
- **UI:** Jetpack Compose (Material Design 3)
- **Architecture:** MVVM (Model–View–ViewModel)
- **Async:** Kotlin Coroutines & StateFlow
- **Navigation:** Jetpack Navigation Compose
- **Image Loading:** Coil (optimized & resized loading)
- **Backend:** Appwrite
  - Authentication
  - Database
  - Storage (Buckets)

---

## 🚀 Getting Started

### Prerequisites
- Android Studio (Ladybug or newer recommended)
- JDK 17+
- Appwrite account (Cloud or Self-Hosted)

---

### Installation

#### 1️⃣ Clone the Repository
```bash
git clone [https://github.com/yourusername/CityEvent.git](https://github.com/yourusername/CityEvent.git)
cd CityEvent
```

#### 2️⃣ Appwrite Setup

- Create a new project in Appwrite Console.
- Enable Email / Password Authentication.
- Create a Database:
- Collection: events
- Create a Storage Bucket:
- Bucket name: posters
- Read permission: Role: Any

#### 3️⃣ Configure Appwrite Credentials

Update the credentials inside com/cityevent/di/AppwriteService.kt:

```Kotlin
object AppwriteService {
    private const val ENDPOINT = "[https://cloud.appwrite.io/v1](https://cloud.appwrite.io/v1)"
    private const val PROJECT_ID = "YOUR_PROJECT_ID"
    private const val BUCKET_ID = "YOUR_BUCKET_ID"
}
```
#### 4️⃣ Repository Configuration
- Make sure the Project ID used for image preview is consistent in: com/cityevent/data/repository/UserRepository.kt

#### 5️⃣ Build & Run
- Open project in Android Studio.
- Sync Gradle.
- Run on Emulator or Physical Device.

-----

### 📂 Project Structure
```
com.cityevent
├── data
│   ├── model
│   │   └── Data classes (User, Event, etc.)
│   └── repository
│       └── AuthRepository, UserRepository
│
├── di
│   └── Dependency Injection / Service Locator
│       └── AppwriteService
│
├── navigation
│   └── Navigation graph & route definitions
│
├── ui
│   ├── auth
│   │   └── Login & Register Screens + ViewModel
│   ├── screens
│   │   └── Home, Detail, Saved, Profile Screens + ViewModels
│   └── theme
│       └── Material 3 Theme (Color, Type, Shape)
│
└── MainActivity.kt
    └── Application entry point
```

-----

#### 🧠 Architecture Summary

- Pattern: MVVM
- Separation: UI – Data – Navigation
- Scalable: Easy to add new features or screens
- Testable: Logic separated from UI

-----

#### 🐛 Troubleshooting & Notes
- ❗ Image Loading Crash (SIGABRT): High-resolution images are resized using .size(600, 600) to prevent GPU memory overflow on certain devices.
- ❗ Appwrite Permissions: Ensure Storage Bucket allows Read access for Role: Any (Guest), otherwise images will not load.

-----

#### 🤝 Contributing
- Contributions are welcome and appreciated 💙
- Fork the repository
- Create a new branch (git checkout -b feature/AmazingFeature)
- Commit your changes (git commit -m "Add AmazingFeature")
- Push to your branch (git push origin feature/AmazingFeature)
- Open a Pull Request

-----

#### 📜 License

-Distributed under the MIT License.
- See LICENSE for more information.

-----

#### ✍️ Author
Muhammad Raihan Azmi 🎓 Information Technology Student

GitHub | LinkedIn

❤️ Made with Kotlin & Jetpack Compose
