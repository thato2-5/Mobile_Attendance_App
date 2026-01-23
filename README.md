# Attendance App

A mobile application for managing guest attendance at events, built with Kotlin and Android Jetpack components.

## Features

- **User Authentication**: Secure login system with forgot password functionality
- **Dashboard**: Overview of attendance statistics and quick actions
- **Attendance Management**: Track guest check-ins and check-outs with bulk operations
- **Notifications**: Real-time notifications for attendance updates and alerts
- **Background Processing**: Automated notification checks using WorkManager

## Screenshots

### App Screenshots
![Home Screen](Home.png)
![Dashboard View](Home01.png)
![Attendance Tracking](Home02.png)
![Additional View](Home04.png)
![Notification Center](Home05.png)
![Settings View](Home06.png)
![User Profile](Home07.png)
![Event Management](Home08.png)

## Tech Stack

- **Language**: Kotlin
- **Architecture**: MVVM with Repository pattern
- **UI**: Android Jetpack Navigation, View Binding, Data Binding
- **Networking**: Retrofit with OkHttp
- **Background Tasks**: WorkManager
- **Database**: Room (if applicable)
- **Dependency Injection**: Manual DI (can be upgraded to Hilt/Dagger)

## Requirements

- Android Studio Arctic Fox or later
- Minimum SDK: API 24 (Android 7.0)
- Target SDK: API 36 (Android 16)
- Java 11

## Setup Instructions

1. **Clone the repository**:
   ```bash
   git clone https://github.com/thato2-5/Mobile_Attendance_App.git
   cd Mobile_Attendance_App
   ```

2. **Open in Android Studio**:
   - Launch Android Studio
   - Select "Open an existing Android Studio project"
   - Navigate to the cloned directory and select it

3. **Build the project**:
   - Wait for Gradle sync to complete
   - Build → Make Project (Ctrl+F9)

## Running the App

### On Emulator
1. Create an Android Virtual Device (AVD) in Android Studio
2. Run → Run 'app' (Shift+F10)
3. Select your emulator from the device list

### On Physical Device
1. Enable Developer Options and USB Debugging on your device
2. Connect your device via USB
3. Run → Run 'app' (Shift+F10)
4. Allow USB debugging if prompted

## Build Configuration

The app uses Gradle with the following key configurations:

- **Compile SDK**: 36
- **Min SDK**: 24
- **Target SDK**: 36
- **Build Tools**: Latest stable version

### Key Dependencies

- AndroidX Libraries (AppCompat, ConstraintLayout, Lifecycle, Navigation)
- Material Design Components
- Retrofit for API calls
- OkHttp for networking
- WorkManager for background tasks
- JUnit and Espresso for testing

## Project Structure

```
app/src/main/java/com/example/guestattendance/
├── helper/          # Utility classes and helpers
├── model/           # Data models
├── network/         # API services and network configuration
├── repository/      # Data repositories
├── service/         # Background services
├── ui/              # UI components (Activities, Fragments, Adapters)
└── MainActivity.kt  # Main application entry point
```

## API Integration

The app integrates with a backend API for:
- User authentication
- Guest data management
- Attendance tracking
- Notification delivery

Configure your API endpoints in the network configuration files.

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## Testing

### Unit Tests
```bash
./gradlew test
```

### Instrumentation Tests
```bash
./gradlew connectedAndroidTest
```

## Permissions

The app requires the following permissions:
- `INTERNET`: For API communication
- `ACCESS_NETWORK_STATE`: To check network connectivity
- `POST_NOTIFICATIONS`: For push notifications
- `WAKE_LOCK`: For background task scheduling

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions:
- Create an issue in this repository
- Contact the development team

---

**Note**: This app is designed for event organizers to efficiently manage guest attendance. Ensure proper backend API setup before deployment.</content>
<parameter name="filePath">/workspaces/Mobile_Attendance_App/README.md
