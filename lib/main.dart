import 'package:flutter/material.dart';
import 'home_screen.dart';

void main() {
  runApp(const SecretCallApp());
}

class SecretCallApp extends StatelessWidget {
  const SecretCallApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'SecretCall',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.deepPurple),
        useMaterial3: true,
      ),
      home: const HomeScreen(),
    );
  }
}
