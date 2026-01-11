package com.example.secret_call

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import android.util.Log

class CallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val stateStr = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            Log.d("CallReceiver", "Phone State: $stateStr")
            
            val serviceIntent = Intent(context, RecorderService::class.java)
            
            if (stateStr == TelephonyManager.EXTRA_STATE_OFFHOOK) {
                // Call Answered or Outgoing call started
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            } else if (stateStr == TelephonyManager.EXTRA_STATE_IDLE) {
                // Call Ended
                serviceIntent.action = "STOP_SERVICE"
                // We use startService to deliver the intent to the running service
                try {
                     context.startService(serviceIntent)
                } catch (e: Exception) {
                    // Service might not be running
                }
            }
        }
    }
}
