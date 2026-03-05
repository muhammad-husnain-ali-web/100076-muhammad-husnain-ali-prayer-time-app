# Prayer Time App 📿

A comprehensive Android application for displaying Islamic prayer times, finding the Qibla direction, and receiving timely Azan (call to prayer) notifications.

## Features

### 🕌 Prayer Times
- **Real-time Prayer Schedules**: Displays all five daily prayer times (Fajr, Dhuhr, Asr, Maghrib, Isha)
- **Location-based Times**: Automatically detects user's location and fetches accurate prayer times for their city
- **Hijri Calendar**: Shows the Islamic (Hijri) date alongside Gregorian date
- **12/24 Hour Format Toggle**: Switch between 12-hour and 24-hour time format preferences
- **Offline Support**: Caches prayer times locally for offline access

### 📍 Qibla Direction Finder
- **Real-time Compass**: Uses device sensors (accelerometer and magnetometer) to provide live compass functionality
- **Qibla Direction Calculation**: Calculates precise Qibla direction from user's current location to the Kaaba (Mecca)
- **Animated Arrow**: Smooth animation to guide users toward the Qibla direction

### 🔔 Azan Notifications
- **Scheduled Alerts**: Sets exact alarms for each prayer time
- **Notifications**: Sends notification at each prayer time
- **Azan Audio**: Plays Azan (call to prayer) sound when prayer time arrives
- **Persistent Reminders**: Works even when the app is closed

### 🎨 User Interface
- **Splash Screen**: Professional launch screen with branding
- **Intuitive Main Screen**: Clean display of prayer times and city information
- **Material Design**: Uses Material Design components for modern look and feel

## Technical Stack

### Languages & Frameworks
- **Language**: Java
- **Framework**: Android (API Level 24 - 36)
- **Build Tool**: Gradle with Kotlin DSL

### Key Dependencies
- **AndroidX**: AppCompat, Activity, ConstraintLayout
- **Google Material**: Material Design components
- **Google Play Services**: Fused Location Provider for accurate location services
- **Android Volley**: HTTP networking for API calls
- **Android Support Libraries**: Core functionality and backward compatibility

### APIs Used
- **Aladhan API**: aladhán.com for fetching accurate prayer times by city and method
- **Android Sensor API**: For compass and direction calculation
- **Android Location API**: For geolocation services

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/prayertimeapp/
│   │   │   ├── SplashActivity.java          # Splash/launching screen
│   │   │   ├── MainActivity.java            # Main app screen with prayer times
│   │   │   ├── QiblaActivity.java           # Qibla direction finder with compass
│   │   │   └── AzanReceiver.java            # Broadcast receiver for Azan notifications
│   │   ├── res/
│   │   │   ├── layout/                      # UI layouts
│   │   │   ├── values/                      # Strings, colors, styles
│   │   │   ├── drawable/                    # App icons and drawables
│   │   │   ├── mipmap/                      # App launcher icons
│   │   │   └── raw/                         # Audio files (Azan sound)
│   │   └── AndroidManifest.xml              # App configuration
│   └── test/                                # Unit tests
├── build.gradle.kts                         # App-level build configuration
└── proguard-rules.pro                       # ProGuard rules for code obfuscation

gradle/
└── libs.versions.toml                       # Centralized dependency versions
```

## Core Components

### 1. SplashActivity
- Entry point of the application
- Displays splash screen for 3 seconds
- Navigates to MainActivity after timeout

### 2. MainActivity
- **Prayer Times Display**: Shows all five prayer times with city name
- **Location Management**: Requests and handles location permissions
- **API Integration**: Fetches prayer times from Aladhan API
- **Local Storage**: Uses SharedPreferences for caching prayer times and settings
- **Time Format Switching**: Toggle between 12-hour and 24-hour formats
- **Notification Scheduling**: Creates exact alarm notifications for each prayer time
- **Offline Fallback**: Loads cached data if network is unavailable

### 3. QiblaActivity
- **Sensor Integration**: Uses accelerometer and magnetometer sensors
- **Compass Implementation**: Calculates device orientation using sensor fusion
- **Qibla Calculation**: Computes bearing from user's location to Mecca (21.4225°N, 39.8262°E)
- **Animated Arrow**: Smoothly rotates arrow to point toward Qibla direction
- **Real-time Updates**: Continuously updates as device orientation changes

### 4. AzanReceiver (BroadcastReceiver)
- **Notification Creation**: Builds and sends prayer time notifications
- **Audio Playback**: Plays Azan audio file when prayer time triggers
- **Notification Channel**: Creates Android O+ compatible notification channels

## Permissions

The app requires the following permissions (declared in AndroidManifest.xml):

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

- **INTERNET**: For fetching prayer times from API
- **ACCESS_FINE_LOCATION**: For precise location-based prayer time calculation
- **ACCESS_COARSE_LOCATION**: Fallback location access
- **SCHEDULE_EXACT_ALARM**: For exact alarm notifications at prayer times
- **POST_NOTIFICATIONS**: For sending notification alerts (Android 13+)

## Getting Started

### Prerequisites
- Android Studio (latest version)
- Android SDK API Level 24 or higher
- Gradle 8.13.2 or compatible version
- Java 1.8 or higher

### Installation & Setup

1. **Clone or Download the Project**
   ```bash
   cd "prayer time app"
   ```

2. **Open in Android Studio**
   - File → Open → Select the project folder
   - Let Android Studio sync the Gradle files

3. **Build the Project**
   - Build → Make Project
   - Or use terminal: `./gradlew build`

4. **Run the App**
   - Connect an Android device (API 24+) or start an emulator
   - Run → Run 'app'
   - Or use terminal: `./gradlew installDebug`

### Configuration

The app uses the following API endpoint:
```
https://api.aladhan.com/v1/timingsByCity?city={city}&country=PK&method=1
```

**Parameters**:
- `city`: User's city name (auto-detected from location)
- `country`: Set to Pakistan (PK) - can be modified for other regions
- `method`: Prayer time calculation method (1 = University of Islamic Sciences, Karachi)

## How It Works

### Prayer Time Flow
1. App requests location permission
2. Detects user's location using Fused Location Provider
3. Geocodes location to get city name
4. Fetches prayer times from Aladhan API
5. Caches times in SharedPreferences
6. Schedules exact alarms for each prayer time
7. Updates UI with formatted prayer times

### Qibla Direction Flow
1. User opens Qibla Activity from main screen
2. Sensors are registered (accelerometer and magnetometer)
3. Sensor data is fused to calculate device orientation
4. Bearing to Kaaba (Mecca) is calculated
5. Arrow is animated to point toward Qibla direction
6. Updates continuously as device moves

### Notification Flow
1. At scheduled prayer time, AlarmManager triggers the broadcast
2. AzanReceiver receives the broadcast
3. Notification is created and displayed
4. Azan audio file is played
5. User can tap notification to open the app

## Data Storage

The app uses **SharedPreferences** to store:
- Prayer times (Fajr, Dhuhr, Asr, Maghrib, Isha)
- City name
- Hijri date
- User's time format preference (12/24 hour)

**Storage Location**: App's private shared preferences directory

## API Reference

### Aladhan Prayer Times API
- **Endpoint**: `https://api.aladhan.com/v1/timingsByCity`
- **Method**: GET
- **Parameters**:
  - `city` (String): City name
  - `country` (String): Country code
  - `method` (Integer): Calculation method
- **Response**: JSON object with prayer times and Hijri date information

## Supported Android Versions

- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 36 (Android 15)
- **Compiled SDK**: API 36

## Future Enhancements

- [ ] Support for multiple prayer time calculation methods
- [ ] Support for more countries/regions
- [ ] Prayer time customization (notification sounds, snooze duration)
- [ ] Islamic calendar and event reminders
- [ ] Prayer status tracking and analytics
- [ ] Dark mode theme support
- [ ] Multiple location support
- [ ] Athan audio customization
- [ ] Prayer direction through 3D AR compass

## Troubleshooting

### Prayer Times Not Showing
- Check internet connection
- Verify location permissions are granted
- Ensure GPS is enabled on device
- App will fall back to cached data if API fails

### Location Not Detected
- Verify location permissions are granted
- Enable GPS/location services on device
- Ensure device has fresh location data
- Check if location services are available on emulator

### Qibla Direction Not Accurate
- Ensure device sensors are properly calibrated
- Avoid magnetic interference (metal objects, electronics)
- Allow the compass to stabilize for a few seconds
- Check if location permissions are granted

### Notifications Not Working
- Verify SCHEDULE_EXACT_ALARM permission is granted
- Check notification permissions (Android 13+)
- Ensure alarms are not disabled in battery settings
- Verify device time is correct

## License

This project is created for educational and practical use. 

## Contact & Support

For issues, suggestions, or improvements, please feel free to reach out.

---

**Made with ❤️ for the Islamic community**

May this app help you maintain the most important pillars of Islam - the five daily prayers (Salah).
