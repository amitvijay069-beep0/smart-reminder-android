Smart Reminder V3 Offline Android APK
A native Kotlin Android project. No Firebase, no website, no internet permission. Stores reminders on the phone with SharedPreferences JSON and uses AlarmManager for local alarms. Requires no Android Studio on your laptop: GitHub Actions builds the APK online.
Build using GitHub Actions
Extract this ZIP.
Upload the contents of `smart-reminder-v3-offline` to the ROOT of your existing `smart-reminder-android` repository, preserving nested directories and `.github/workflows/build-apk.yml`. Remove older Firebase-based Android files first to avoid conflicting builds. Use GitHub Desktop or GitHub CLI for easier folder upload.
GitHub > repository > Actions > Build Offline Reminder APK > Run workflow. It also runs on commits to `main`.
When the workflow succeeds, open the run > Artifacts > `smart-reminder-v3-offline-apk` > download ZIP.
Extract `app-debug.apk`, transfer to your phone and install it. This is a debug APK for personal testing, not a Play Store release.
Open it, allow notifications and enable precise alarms from the app button if Android offers the permission.
Add a reminder 3 minutes ahead. Minimize and lock your phone, then test notification and alarm UI.
Features in this starter
Local reminder creation and deletion; one-time, daily, weekly, monthly and yearly repeat.
Optional sound and vibration per reminder.
Full-screen alarm screen (when permitted by Android) with snooze 5/10/15 minutes and dismiss.
Local storage and alarm restoration after reboot.
Light, dark and battery-saving appearance.
Limitations and testing
Android 14+ may restrict full-screen intents and exact alarms. Enable permissions in device settings. Delivery is subject to OEM battery management and Do Not Disturb settings.
Alarm notification channels use the device's default notification sound; full-screen alarm uses the default alarm ringtone. User ringtone picker is not implemented yet.
This is a first functional version; advanced editing, categories, export/backup, Room database, and polished material UI are future enhancements.
Alarm metadata is local and not synchronized with the existing website. Deleting the app or its data removes reminders.
Full-screen alarm display is not guaranteed when phone is locked, depending on Android version and permission.
No actual APK is included: GitHub Actions compiles the source after upload. Test the resulting APK before depending on it for important events.
