// ignore_for_file: deprecated_member_use

import 'package:flutter/material.dart';

void main() {
  runApp(const SymmetricalGiggleApp());
}

/// Root widget for the Flutter client.
class SymmetricalGiggleApp extends StatelessWidget {
  /// Creates the application root.
  const SymmetricalGiggleApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Symmetrical Giggle',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.indigo),
        useMaterial3: true,
      ),
      home: const Scaffold(
        body: Center(
          child: Text('Symmetrical Giggle'),
        ),
      ),
    );
  }
}
