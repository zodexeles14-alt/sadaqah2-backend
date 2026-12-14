import 'package:flutter/material.dart';

import 'screens/donate_screen.dart';

void main() {
  runApp(const SadaqahApp());
}

class SadaqahApp extends StatelessWidget {
  const SadaqahApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Sadaqah',
      theme: ThemeData(colorSchemeSeed: Colors.green, useMaterial3: true),
      home: const DonateScreen(),
    );
  }
}
