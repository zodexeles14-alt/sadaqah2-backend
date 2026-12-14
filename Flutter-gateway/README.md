# Sadaqah Flutter app

1. Generate the platform folders once (android/ios): `flutter create .`
2. Android: in `android/app/src/main/AndroidManifest.xml` add
   `<uses-permission android:name="android.permission.INTERNET"/>` and, for local http testing,
   `android:usesCleartextTraffic="true"` on the `<application>` tag (remove for production).
3. Copy `env.example.json` to `env.json`, fill in your Flutterwave PUBLIC key.
4. Run: `flutter run --dart-define-from-file=env.json`
