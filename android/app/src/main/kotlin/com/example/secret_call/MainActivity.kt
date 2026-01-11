package com.example.secret_call

import android.content.Intent
import android.os.Build
import androidx.annotation.NonNull
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity: FlutterActivity() {
    private val CHANNEL = "com.example.secret_call/service"

    override fun configureFlutterEngine(@NonNull flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL).setMethodCallHandler { call, result ->
            if (call.method == "startService") {
                val serviceIntent = Intent(this, RecorderService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntent)
                } else {
                    startService(serviceIntent)
                }
                result.success("Service Started")
            } else if (call.method == "stopService") {
                val serviceIntent = Intent(this, RecorderService::class.java)
                serviceIntent.action = "STOP_SERVICE"
                startService(serviceIntent)
                result.success("Service Stopped")
            } else {
                result.notImplemented()
            }
        }
    }
}
