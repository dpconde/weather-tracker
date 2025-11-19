# WeatherTracker

## 📱 Project Overview

WeatherTracker is a weather forecasting application that provides daily and weekly weather information.
The app demonstrates modern Android development practices with a scalable, modular architecture following clean architecture principles.

## 📸 Screenshots

<div align="center">
  <img src="snapshots/weather_tracker_master.png" alt="Weekly Forecast Screen" width="300"/>
  <img src="snapshots/weather_tracker_detail.png" alt="Daily Forecast Detail Screen" width="300"/>
</div>

*Weekly forecast overview and detailed daily weather information*

## 🏗️ Architecture

The project follows **Clean Architecture** principles with a **multi-module structure** to ensure separation of concerns, testability, and scalability.

### Module Structure

```
app/                          # Main application module
├── core/
│   ├── data/                # Data layer implementation
│   ├── database/            # Local database (Room)
│   ├── domain/              # Business logic & use cases
│   ├── model/               # Domain models
│   ├── network/             # Network layer (Retrofit)
│   └── ui/                  # Shared UI components & theme
└── feature/
    ├── daily-forecast/      # Daily forecast feature module
    └── weekly-forecast/     # Weekly forecast feature module
```

### Architecture Layers

1. **Presentation Layer** (`feature/*`): ViewModels and UI components using Jetpack Compose
2. **Domain Layer** (`core/domain`): Business logic, use cases, and repository interfaces
3. **Data Layer** (`core/data`): Repository implementations coordinating between network and local data sources
4. **Network Layer** (`core/network`): API communication using Retrofit
5. **Database Layer** (`core/database`): Local data persistence using Room

## 🛠️ Technology Stack

### Core Technologies
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3
- **Build System**: Gradle with Kotlin DSL and Version Catalogs
- **Target SDK**: 36

### Key Libraries
- **Dependency Injection**: Dagger Hilt
- **Networking**: Retrofit + OkHttp
- **Database**: Room
- **Navigation**: Navigation Compose
- **Testing**: JUnit 4, Mockito, MockK, Espresso

## 🚀 Getting Started

### API Key Setup

This project uses the OpenWeatherMap API. You need to obtain a free API key and configure it:

1. **Get API Key**:
   - Visit [OpenWeatherMap](https://openweathermap.org/api)
   - Sign up for a free account
   - Generate an API key

2. **Configure API Key** (choose one method):

   **Method 1: local.properties (Recommended)**
   Create/edit `local.properties` in the project root:
   ```properties
   OPENWEATHER_API_KEY=your_api_key_here
   ```

   **Method 2: Environment Variable**
   ```bash
   export OPENWEATHER_API_KEY=your_api_key_here
   ```

### Installation

```bash
# Clone the repository
git clone https://github.com/yourusername/WeatherTracker.git
cd WeatherTracker

# Build the project
./gradlew build

# Install debug version to connected device/emulator
./gradlew installDebug
```

### Development Commands

```bash
# Build commands
./gradlew build                    # Build entire project
./gradlew assembleDebug           # Build debug APK
./gradlew assembleRelease         # Build release APK

# Testing
./gradlew test                    # Run unit tests
./gradlew connectedAndroidTest    # Run instrumented tests

# Code quality
./gradlew lint                    # Run Android lint checks
./gradlew lintDebug              # Run lint on debug variant

# Clean
./gradlew clean                   # Clean build artifacts
```

## 🎯 Architectural Decisions

### Why MVVM over MVI?

**MVVM (Model-View-ViewModel)** was chosen over **MVI (Model-View-Intent)** for the following reasons:

1. **Simplicity**: MVVM provides a straightforward approach to state management without the complexity of intent handling
2. **Android Integration**: Better integration with Android Architecture Components (ViewModel, StateFlow)
3. **Learning Curve**: Lower learning curve for developers familiar with Android development
4. **Testing**: Simpler unit testing of ViewModels without complex intent dispatching logic

### Why Retrofit over Ktor?

**Retrofit** was selected over **Ktor** for network communication:

1. **Maturity**: Retrofit is a mature, battle-tested library with extensive community support
2. **Android Ecosystem**: Deep integration with Android development tools and libraries
3. **Documentation**: Extensive documentation and learning resources available
4. **Familiarity**: Most Android developers are already familiar with Retrofit
5. **KMP**: The adoption of KMP not in the horizon

### Why Hilt over Koin?

**Dagger Hilt** was chosen over **Koin** for dependency injection:

1. **Compile-time Safety**: Compile-time dependency graph validation prevents runtime injection failures
2. **Performance**: No reflection usage leads to better runtime performance
3. **Google Support**: Official Google recommendation for Android dependency injection
4. **KMP**: The adoption of KMP not in the horizon

## 📈 Scalability

### Current Scalability Features

1. **Multi-Module Architecture**: Clear separation of concerns allows independent development and testing
2. **Clean Architecture**: Business logic isolation enables easy feature additions
3. **Repository Pattern**: Abstracted data access allows easy data source switching
4. **Use Cases**: Encapsulated business logic promotes reusability
5. **Dependency Injection**: Loose coupling enables easy testing and mocking
6. **Convention Plugins**: Consistent build configuration across modules

## Future Improvements

1. **Located data**: Implement a proper LocationProvider and store/retrieve cached data by location 
2. **Modular Navigation**: Implement feature-based navigation routing
3. **Internationalization**: Add multi-language support with resource modularization
4. **Monitoring & Analytics**: Implement comprehensive app performance monitoring
5. **Network Optimization**: Implement request batching and intelligent retry mechanisms (eg: exponential backoff)
6. **Build Flavors**: Automate builds for different environments
7. **Enhance CI/CD pipelines**: Automate UI testing, code quality checks, bundle distribution, releases/tag creation, etc.
8. **Background Processing**: Implement WorkManager for background data synchronization


## 🧪 Testing Strategy

The project implements comprehensive testing at multiple levels:

- **Unit Tests**: Business logic testing for use cases, repositories, and ViewModels
- **Integration Tests**: Database and network layer testing
- **UI Tests**: Compose UI testing with user interaction scenarios

## 🤖 Disclaimer

This project has been developed with the assistance of AI tools.

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
