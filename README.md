# 🎬 Screeny - Movie & TV Show Discovery App

A modern Android application built with Jetpack Compose that allows users to explore popular movies and TV shows, search content, manage favorites, and create personalized profiles. The app uses [The Movie Database (TMDB) API](https://www.themoviedb.org/) to fetch up-to-date information about cinematic content.

## ✨ Features

### 🎥 Content Discovery
- **Movies & TV Shows**: Browse popular, top-rated, and upcoming releases
- **Advanced Search**: Search movies and TV shows with results sorted by rating
- **Genre Filtering**: Filter content by genres (Comedy, Drama, Horror, etc.)
- **Detailed Information**: View comprehensive details, cast, trailers, and similar content
- **Actor Profiles**: Explore actor biographies, filmography, and roles

### 👤 User Authentication & Profile
- **Guest Mode**: Full access without registration (favorites disabled)
- **User Registration**: Create account with email, password, and favorite genre selection
- **Profile Management**: Change password, update favorite genres, manage preferences
- **Personalized Favorites**: Save your favorite movies and TV shows (requires account)
- **Google Sign-In**: Quick authentication with Google account

### 🎨 User Interface
- **Material Design 3**: Modern and attractive interface
- **Dark/Light Theme**: Toggle between dark and light themes
- **Skeleton Loaders**: Elegant loading animations
- **Empty States**: Informative messages when no results are found
- **Intuitive Navigation**: Bottom navigation bar with 4 main sections
- **Portrait Only**: Optimized for portrait orientation

### 🔔 Push Notifications
- **Personalized Notifications**: Receive notifications about new releases based on favorite genres
- **OneSignal Integration**: Powered by OneSignal for reliable push notifications
- **Notification Preferences**: Enable/disable notifications from profile settings

### 🎯 Personalized Recommendations
- **"For You" Section**: Personalized movie and TV show recommendations based on favorite genres
- **Dynamic Content**: Recommendations vary to provide fresh content
- **Smart Filtering**: Recommendations hidden when genre filters are active

## 🏗️ Architecture

The app follows **Clean Architecture** principles with clear separation of concerns:

### Layer Structure

```
┌─────────────────────────────────────┐
│      Presentation Layer             │
│  (Screens, ViewModels, Components)  │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│        Domain Layer                  │
│     (Business Models, Use Cases)     │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│         Data Layer                   │
│  (Repositories, Data Sources, DTOs)  │
└──────────────────────────────────────┘
```

### Design Patterns

- **MVVM (Model-View-ViewModel)**: State management with `StateFlow` and `SharedFlow`
- **Repository Pattern**: Abstraction layer for data sources (API, Local DB)
- **Dependency Injection**: Dagger Hilt for managing dependencies
- **Reactive Programming**: Kotlin Coroutines Flow for asynchronous data streams

## 🛠️ Tech Stack & Libraries

### Core Framework
- **Kotlin**: 2.2.10
- **Jetpack Compose**: Modern declarative UI framework
- **Material Design 3**: Latest Material Design components
- **Android SDK**: Min API 26, Target API 36

### Architecture Components
- **ViewModel**: Lifecycle-aware state management
- **StateFlow/SharedFlow**: Reactive state handling
- **Navigation Compose**: Type-safe navigation between screens
- **Room Database**: Local SQLite database with migrations

### Dependency Injection
- **Dagger Hilt**: 2.59 - Dependency injection framework
- **KSP**: Kotlin Symbol Processing for annotation processing

### Networking
- **Retrofit**: 2.11.0 - Type-safe HTTP client
- **OkHttp**: 4.12.0 - HTTP client with interceptors
- **Gson**: JSON serialization/deserialization

### Image Loading
- **Coil**: 2.7.0 - Image loading library for Compose

### Asynchronous Operations
- **Kotlin Coroutines**: 1.9.0 - Coroutines for async operations
- **Flow**: Reactive streams for data handling

### Local Persistence
- **Room**: 2.7.0 - SQLite database abstraction
- **SharedPreferences**: User preferences storage

### Firebase Integration
- **Firebase Auth**: Email/password and Google Sign-In authentication
- **Firebase Cloud Messaging**: Push notification infrastructure
- **Firebase Analytics**: Usage analytics

### Push Notifications
- **OneSignal SDK**: 5.6.1+ - Push notification service

### Other Libraries
- **Splash Screen API**: Native splash screen support
- **Paging 3**: Pagination support (configured, ready for implementation)

## 📱 Project Structure

```
app/
├── src/main/java/com/tmdb/app/
│   ├── data/
│   │   ├── local/              # Room Database
│   │   │   ├── AppDatabase.kt  # Database definition
│   │   │   ├── FavoriteDao.kt # Favorites data access
│   │   │   ├── UserDao.kt     # User data access
│   │   │   ├── MovieCacheDao.kt # Cache data access
│   │   │   └── entities/      # Room entities
│   │   ├── remote/             # API layer
│   │   │   ├── TMDBApi.kt      # Retrofit API interface
│   │   │   ├── dto/            # Data Transfer Objects
│   │   │   └── FirebaseMessagingService.kt
│   │   └── repository/         # Data repositories
│   │       ├── MovieRepository.kt
│   │       ├── AuthRepository.kt
│   │       └── NotificationRepository.kt
│   ├── domain/
│   │   └── model/              # Domain models
│   │       └── Models.kt       # Movie, TVShow, Genre, etc.
│   ├── presentation/
│   │   ├── components/         # Reusable UI components
│   │   │   ├── MovieCard.kt
│   │   │   ├── SkeletonComponents.kt
│   │   │   └── EmptyState.kt
│   │   ├── navigation/         # Navigation setup
│   │   │   └── AppNavigation.kt
│   │   ├── screens/            # Main screens
│   │   │   ├── HomeScreen.kt
│   │   │   ├── SearchScreen.kt
│   │   │   ├── FavoritesScreen.kt
│   │   │   ├── MovieDetailScreen.kt
│   │   │   ├── ActorDetailScreen.kt
│   │   │   └── UserProfileScreen.kt
│   │   └── viewmodel/          # ViewModels
│   │       ├── HomeViewModel.kt
│   │       ├── SearchViewModel.kt
│   │       ├── AuthViewModel.kt
│   │       └── ...
│   ├── di/                     # Dependency injection
│   │   └── AppModule.kt        # Hilt modules
│   ├── util/                   # Utilities
│   │   ├── Constants.kt        # App constants
│   │   ├── ErrorType.kt       # Error handling
│   │   ├── ThemePreferences.kt
│   │   ├── NetworkMonitor.kt
│   │   └── OneSignalHelper.kt
│   └── ui/theme/               # Theme configuration
│       └── Theme.kt
├── src/main/res/
│   ├── values/strings.xml      # String resources
│   └── ...
└── build.gradle.kts            # App-level build config
```

## 🚀 Getting Started

### Prerequisites

- **Android Studio**: Hedgehog | 2023.1.1 or higher
- **JDK**: 11 or higher
- **Android SDK**: Minimum API 26 (Android 8.0), Target API 36
- **Kotlin**: 2.2.10
- **Gradle**: 9.1.0

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Screeny
   ```

2. **Get TMDB API Credentials**
   - Visit [The Movie Database](https://www.themoviedb.org/)
   - Create a free account
   - Go to **Settings** → **API**
   - Request an API Key (type "Developer")
   - Copy your **API Key** and **Access Token**

3. **Configure API Credentials**

   ⚠️ **IMPORTANT: Never commit your credentials to the repository**

   Create a `local.properties` file in the project root:
   ```properties
   TMDB_API_KEY=your_api_key_here
   TMDB_TOKEN=your_access_token_here
   ```

   The `local.properties` file is already in `.gitignore` and won't be committed.

4. **Firebase Configuration** (Optional - for push notifications)
   - Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
   - Copy `app/google-services.json.example` to `app/google-services.json`
   - Replace placeholder values with your Firebase project details
   - Configure OneSignal with Firebase Service Account JSON (see OneSignal dashboard)

5. **Build and Run**
   ```bash
   ./gradlew assembleDebug
   ```

## 🔄 How It Works

### Data Flow

1. **User Interaction** → Screen/Composable
2. **Screen** → Calls ViewModel function
3. **ViewModel** → Calls Repository method
4. **Repository** → Fetches from API or Local DB
5. **Data** → Flows back through Repository → ViewModel → Screen
6. **UI** → Updates reactively via StateFlow

### Key Features Implementation

#### Offline Caching
- Movies/TV shows are cached in Room database
- Cache expiration: 24 hours (configurable)
- Automatic fallback to cache when offline

#### Personalized Recommendations
- Fetches from multiple categories (popular, top-rated, upcoming)
- Filters by user's favorite genres
- Randomizes pages for variety
- Sorted by rating

#### Push Notifications
- User's favorite genres synced as OneSignal tags
- Scripts available to send notifications based on new releases
- Filtered by genre tags for personalized delivery

#### User Authentication
- Local authentication with email/password
- Google Sign-In integration
- Guest mode for browsing without account
- User data stored locally in Room database

## 📦 Dependencies

All dependencies are managed via `libs.versions.toml` for centralized version control.

### Key Dependencies

**UI & Compose:**
- Jetpack Compose BOM: 2024.09.00
- Material Design 3
- Navigation Compose: 2.8.4
- Coil: 2.7.0 (Image loading)

**Architecture:**
- Dagger Hilt: 2.59 (Dependency Injection)
- ViewModel & Lifecycle: 2.8.7
- Room: 2.7.0 (Local Database)

**Networking:**
- Retrofit: 2.11.0
- OkHttp: 4.12.0
- Gson: (via Retrofit converter)

**Firebase:**
- Firebase BOM: 34.10.0
- Firebase Auth
- Firebase Cloud Messaging
- Firebase Analytics

**Push Notifications:**
- OneSignal SDK: 5.6.1+

**Async:**
- Kotlin Coroutines: 1.9.0
- Kotlinx Coroutines Flow

See `gradle/libs.versions.toml` for complete version catalog.

## 🔐 Security

### Protected Files
The following files contain sensitive information and are **excluded from version control**:
- `local.properties` - TMDB API credentials
- `app/google-services.json` - Firebase project configuration
- Scripts with OneSignal API keys (`.ps1`, `.js`, `.py`, `.sh` files)
- Documentation files containing API keys

All sensitive files are excluded via `.gitignore`.

### Best Practices
- ✅ API keys stored in `local.properties` (not committed)
- ✅ ProGuard/R8 enabled for release builds
- ✅ Firebase API keys have restrictions configured
- ✅ OneSignal REST API keys in scripts (not committed)
- ✅ No hardcoded credentials in source code

## 📝 Configuration Files

### Required Setup
1. **`local.properties`** - TMDB API credentials
   - Copy `local.properties.example` to `local.properties`
   - Add your TMDB API Key and Access Token

2. **`app/google-services.json`** - Firebase config (if using Firebase features)
   - Copy `app/google-services.json.example` to `app/google-services.json`
   - Replace placeholder values with your Firebase project details

### Optional Configuration
- **OneSignal Setup** (for push notifications):
  - Update `ONESIGNAL_APP_ID` in `OneSignalHelper.kt` with your OneSignal App ID
  - Configure OneSignal dashboard with Firebase Service Account JSON

## 🧪 Testing

The project structure supports testing, though comprehensive test implementations are not included in this version. The architecture is designed to be testable with:
- ViewModel unit tests
- Repository tests with mock data sources
- UI tests with Compose testing framework


## 📄 License

This project is licensed under the MIT License. See the `LICENSE` file for details.

## 🤝 Contributing

Contributions are welcome! Please:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 👨‍💻 Author

Developed by Jhon Casique using Kotlin and Jetpack Compose

## 🙏 Acknowledgments

- [The Movie Database (TMDB)](https://www.themoviedb.org/) for providing the free API
- Android community for excellent tools and documentation
- OneSignal for push notification infrastructure
- Firebase team for authentication and messaging services

---

**Note**: This application is for educational and demonstration purposes. Ensure compliance with TMDB's terms of service when using their API.


## Pictures
<img width="591" height="1224" alt="imagen" src="https://github.com/user-attachments/assets/3c16531d-a8d0-4a9e-a1eb-2e0d88e70305" />

<img width="585" height="1225" alt="imagen" src="https://github.com/user-attachments/assets/6fb147e3-572a-428d-aa70-903f289558f5" />

<img width="588" height="1222" alt="imagen" src="https://github.com/user-attachments/assets/7eb3ebd9-eebb-4e3d-af94-6b1a89ef3f0a" />

<img width="586" height="1222" alt="imagen" src="https://github.com/user-attachments/assets/88d65e2d-ef40-4280-9bb9-b22e4486b417" />

<img width="584" height="1227" alt="imagen" src="https://github.com/user-attachments/assets/ab17ceb1-024b-48a1-8ed6-cef33db65171" />

<img width="585" height="1219" alt="imagen" src="https://github.com/user-attachments/assets/5a30cd74-5ad3-4837-a2c5-432ae63ed2fb" />

<img width="591" height="1227" alt="imagen" src="https://github.com/user-attachments/assets/137b4e3a-63ba-4909-9c06-fb346963e978" />

<img width="585" height="1212" alt="imagen" src="https://github.com/user-attachments/assets/e1f53da0-6251-40ce-9999-df7bb213e293" />

<img width="586" height="1219" alt="imagen" src="https://github.com/user-attachments/assets/2890f370-41b4-450b-9440-459516eefe55" />

<img width="581" height="1217" alt="imagen" src="https://github.com/user-attachments/assets/fc94d48c-e5dc-48b2-80c8-2d8fa2b98853" />





