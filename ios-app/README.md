# Employee Tracker for iOS

This is a separate SwiftUI/Xcode app that uses Core Location and the existing Employee Tracker backend API.

## Open and run

1. On a Mac with Xcode 15 or newer, open `EmployeeTracker.xcodeproj`.
2. Select the `EmployeeTracker` target, choose your Apple development team under **Signing & Capabilities**, and change the bundle identifier if your team requires a unique one.
3. Select a physical iPhone and run the app. Background location behavior should be checked on a real device.
4. Enter the employee name and start tracking. When iOS asks, allow location while using the app and then change access to **Always** in the system prompt or Settings.
5. Confirm the green active state and first GPS fix. Home and lock the phone; tracking should continue with the iOS location indicator visible. Use **Stop Tracking** to end it.

The app targets iOS 16 and sends the same registration, tracking, and location payloads used by the Android tracker. The project enables the `location` background mode and requests Always authorization. iOS still controls background execution and may pause or terminate location work under system conditions; do not force quit the app while tracking.

This project was prepared on Windows, so it must be opened and built on macOS with Xcode before it can be installed or signed for distribution.
