/// Values are passed at run time, never hard-coded:
///   flutter run --dart-define-from-file=env.json
/// (copy env.example.json to env.json and fill it in; env.json is git-ignored)
class AppConfig {
  // 10.0.2.2 = your PC from the Android emulator.
  // On a real phone use your PC's IP, e.g. http://192.168.1.50:8080
  static const String backendBaseUrl =
      String.fromEnvironment('BACKEND_URL', defaultValue: 'http://10.0.2.2:8080');

  // Flutterwave PUBLIC key only. Never put the secret key or webhook hash in the app.
  static const String flutterwavePublicKey = String.fromEnvironment('FLW_PUBLIC_KEY');

  static const bool isTestMode = bool.fromEnvironment('FLW_TEST_MODE', defaultValue: true);
}
