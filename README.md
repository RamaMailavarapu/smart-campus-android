# Smart Campus Android App

An Android app for university students and staff: campus facilities, study space booking, food ordering, printers, sports, events and a campus map.

Built for my MSc Computer Science at Nottingham Trent University (2026). It is a student project, not an official university app.

## Features

- Register and log in with Firebase Authentication
- Book study spaces and see bookings in your profile
- Order food, with order notifications
- Demo payment screen with card format checks (no real payments)
- Google Maps campus view with directions
- Pages for facilities, printers, sports and campus events

## Built with

Java, Android SDK (min 24, target 36), Firebase Authentication, Cloud Firestore, Google Maps SDK, Navigation component, RecyclerView, Gradle Kotlin DSL.

## Run it

1. Create a Firebase project and put your own `google-services.json` in `app/`.
2. Put your own Google Maps key in `app/src/main/AndroidManifest.xml`. Do not commit it.
3. Open the project in Android Studio and run it.
