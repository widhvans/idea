import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:permission_handler/permission_handler.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  static const platform = MethodChannel('com.example.secret_call/service');
  String _status = "Device Ready";
  bool _isServiceRunning = false;

  Future<void> _requestPermissions() async {
    Map<Permission, PermissionStatus> statuses = await [
      Permission.microphone,
      Permission.phone,
    ].request();

    if (statuses[Permission.microphone]!.isGranted &&
        statuses[Permission.phone]!.isGranted) {
      setState(() {
        _status = "Permissions Granted";
      });
    } else {
      setState(() {
        _status = "Permissions Denied";
      });
    }
  }

  Future<void> _toggleService() async {
    String response;
    try {
      if (_isServiceRunning) {
        final String result = await platform.invokeMethod('stopService');
        response = result;
        _isServiceRunning = false;
      } else {
        final String result = await platform.invokeMethod('startService');
        response = result;
        _isServiceRunning = true;
      }
    } on PlatformException catch (e) {
      response = "Failed to toggle service: '${e.message}'.";
    }

    setState(() {
      _status = response;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("SecretCall Research")),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Text(_status, style: Theme.of(context).textTheme.headlineSmall, textAlign: TextAlign.center),
            const SizedBox(height: 20),
            ElevatedButton(
              onPressed: _requestPermissions,
              child: const Text("Grant Permissions"),
            ),
            const SizedBox(height: 20),
            ElevatedButton(
              onPressed: _toggleService,
              style: ElevatedButton.styleFrom(
                backgroundColor: _isServiceRunning ? Colors.red : Colors.green,
                foregroundColor: Colors.white,
              ),
              child: Text(_isServiceRunning ? "Stop Service" : "Start Service"),
            ),
            const Padding(
              padding: EdgeInsets.all(20.0),
              child: Text(
                "Note: On Android 10+, 'VOICE_CALL' audio source is blocked. This app uses 'MIC' and requires 'READ_PHONE_STATE' to auto-trigger.",
                textAlign: TextAlign.center,
                style: TextStyle(color: Colors.grey),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
