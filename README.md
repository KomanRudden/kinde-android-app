# Kinde Android App

This is a Kotlin Android application that demonstrates the integration with the Kinde SDK for authentication and entitlements management.

## Features

- **Login Screen**: A welcome screen with a "Login with Kinde" button that redirects to `koman.kinde.com`
- **Landing Page**: An authenticated user screen with a "Get Entitlements" button
- **Entitlements Display**: Shows the user's entitlements in JSON format after calling the SDK's `getEntitlements()` method
- **Logout Functionality**: Allows users to logout and return to the login screen

## Project Structure

```
android-app/
├── app/
│   ├── src/main/
│   │   ├── java/com/kinde/androidapp/
│   │   │   ├── MainActivity.kt          # Login screen
│   │   │   └── LandingActivity.kt       # Authenticated user screen
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml    # Login screen layout
│   │   │   │   └── activity_landing.xml # Landing page layout
│   │   │   └── values/
│   │   │       ├── strings.xml
│   │   │       ├── colors.xml
│   │   │       └── themes.xml
│   │   ├── AndroidManifest.xml          # App configuration with Kinde settings
│   │   └── libs/
│   │       └── kinde-sdk-debug.aar      # Kinde SDK library
│   └── build.gradle                     # App module dependencies
├── build.gradle                         # Project build configuration
├── settings.gradle                      # Project settings
└── local.properties                     # Android SDK path
```

## Prerequisites

1. **Android SDK**: Make sure you have Android SDK installed
2. **Java 11+**: The project uses modern Android Gradle Plugin
3. **Kinde Account**: You'll need a Kinde account and app configuration

## Setup Instructions

### 1. Android SDK Setup

Ensure you have Android SDK installed. If using Ubuntu:
```bash
sudo apt update
sudo apt install android-sdk
```

Create or update `local.properties`:
```properties
sdk.dir=/usr/lib/android-sdk
```

### 2. Kinde Configuration

Update `app/src/main/AndroidManifest.xml` with your Kinde configuration:
```xml
<meta-data
    android:name="au.kinde.domain"
    android:value="koman.kinde.com" />
<meta-data
    android:name="au.kinde.clientId"
    android:value="YOUR_ACTUAL_CLIENT_ID" />
```

Replace `YOUR_ACTUAL_CLIENT_ID` with your actual Kinde client ID.

### 3. Build the Application

```bash
cd android-app
./gradlew assembleDebug
```

### 4. Install and Run

With an Android device connected or emulator running:
```bash
./gradlew installDebug
```

## Development Workflow

### Making Changes to the Kinde SDK

When you make changes to the Kinde SDK and want to test them in the app:

1. **Rebuild the SDK**:
   ```bash
   cd ../kinde-sdk-android
   ./gradlew :sdk:assembleDebug
   ```

2. **Copy the updated AAR**:
   ```bash
   cp sdk/build/outputs/aar/sdk-debug.aar ../android-app/app/libs/kinde-sdk-debug.aar
   ```

3. **Rebuild the Android app**:
   ```bash
   cd ../android-app
   ./gradlew assembleDebug
   ```

4. **Install the updated app**:
   ```bash
   ./gradlew installDebug
   ```

### Quick Reload Script

For faster development, you can use this script to rebuild both SDK and app:

```bash
#!/bin/bash
echo "Building Kinde SDK..."
cd ../kinde-sdk-android
./gradlew :sdk:assembleDebug

echo "Copying SDK to app..."
cp sdk/build/outputs/aar/sdk-debug.aar ../android-app/app/libs/kinde-sdk-debug.aar

echo "Building Android app..."
cd ../android-app
./gradlew assembleDebug

echo "Installing app..."
./gradlew installDebug

echo "Done!"
```

Save this as `reload.sh` and make it executable:
```bash
chmod +x reload.sh
./reload.sh
```

## Code Overview

### MainActivity.kt
- Implements the login screen
- Initializes the Kinde SDK
- Handles authentication callbacks via `SDKListener`
- Navigates to landing page on successful authentication

### LandingActivity.kt
- Shows authenticated user interface
- Implements "Get Entitlements" functionality
- Displays entitlements data in JSON format
- Handles logout functionality

### Key Dependencies
- **Kinde SDK**: Local AAR file for authentication and entitlements
- **Retrofit**: HTTP client (embedded in SDK)
- **AppAuth**: OAuth2 library (embedded in SDK)
- **Gson**: JSON parsing for displaying entitlements
- **Coroutines**: For async API calls

## Kinde SDK Usage

### Authentication
```kotlin
val kindeSDK = KindeSDK(
    activity = this,
    loginRedirect = "kinde.sdk://kinde",
    logoutRedirect = "kinde.sdk://kinde", 
    sdkListener = this
)

// Login
kindeSDK.login()

// Check if authenticated
if (kindeSDK.isAuthenticated()) {
    // User is logged in
}

// Logout
kindeSDK.logout()
```

### Entitlements
```kotlin
// Get all entitlements
val entitlements = kindeSDK.getEntitlements()

// Get single entitlement
val entitlement = kindeSDK.getEntitlement()
```

### SDK Callbacks
```kotlin
override fun onNewToken(token: String) {
    // New token received
}

override fun onLogout() {
    // User logged out
}

override fun onException(exception: Exception) {
    // Handle errors
}
```

## Troubleshooting

### Build Issues
1. **SDK location not found**: Ensure `local.properties` has correct Android SDK path
2. **Java version errors**: Use Java 11 or higher
3. **Plugin version conflicts**: Ensure Gradle and plugin versions are compatible

### Runtime Issues  
1. **Authentication fails**: Check Kinde domain and client ID in AndroidManifest.xml
2. **Redirect not working**: Verify redirect URIs match the ones configured in Kinde dashboard
3. **Entitlements empty**: Ensure your Kinde user has entitlements configured

### SDK Development
1. **Changes not reflected**: Make sure to rebuild SDK AAR and copy to app/libs/
2. **Dependencies missing**: Check that all SDK dependencies are declared in app build.gradle

## Additional Resources

- [Kinde Android SDK Documentation](https://kinde.com/docs/developer-tools/android-sdk/)
- [Android Development Guide](https://developer.android.com/guide)
- [Kinde Authentication Guide](https://kinde.com/docs/)

## License

This project is for development and testing purposes with the Kinde SDK.