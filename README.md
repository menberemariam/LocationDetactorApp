# 📍 Location Detector App

An Android application built with Java that detects and displays the user's real-time location using GPS and Android Location Services. The app integrates Google Maps to visualize the user's current position and demonstrates the implementation of location-based services in Android.

---

## 📱 Features

- 📍 Detects the user's current GPS location
- 🗺️ Displays the location on Google Maps
- 🔄 Real-time location updates
- 🔐 Runtime location permission handling
- 📌 Shows latitude and longitude coordinates
- ⚡ Fast and lightweight Android application
- 📱 Simple and user-friendly interface

---

## 📸 Screenshots

> Add screenshots of the application here.

Example:

- Home Screen
- Google Maps View
- Current Location Marker
- Permission Request Screen

---

## 🛠️ Technologies Used

- Java
- Android Studio
- Android SDK
- Google Maps SDK
- Google Play Services
- GPS / Location Services
- XML Layouts
- Gradle

---

## 📂 Project Structure

```
LocationDetactorApp/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │
│   └── build.gradle
│
├── gradle/
├── README.md
└── build.gradle
```

---

## 🚀 Getting Started

### Prerequisites

- Android Studio
- Android SDK
- Google Maps API Key
- Android device or emulator with Google Play Services

---

### Installation

1. Clone the repository

```bash
git clone https://github.com/menberemariam/LocationDetactorApp.git
```

2. Open the project in Android Studio.

3. Add your Google Maps API key to the project.

4. Sync Gradle.

5. Run the application on an emulator or Android device.

---

## 📍 How It Works

1. The application requests location permissions.
2. GPS is enabled on the device.
3. Android Location Services retrieve the user's current location.
4. The location is displayed on Google Maps.
5. The application continuously updates the user's location as they move.

---

## 🔒 Permissions

The application requires the following permissions:

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION"/>

<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION"/>
```

---

## 🎯 Learning Objectives

This project demonstrates:

- Android application development
- Google Maps integration
- GPS and location tracking
- Runtime permission management
- Android UI development
- Mobile application architecture

---

## 💡 Future Improvements

- Route navigation
- Place search
- Geofencing
- Distance calculation
- Location history
- Offline maps
- Dark mode support
- Live location sharing

---

## 👩‍💻 Author

**Menberemariyam Teshome Asrat**

GitHub:
https://github.com/menberemariam

---

## 📄 License

This project is licensed under the MIT License.
