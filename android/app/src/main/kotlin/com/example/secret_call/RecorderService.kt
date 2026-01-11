package com.example.secret_call

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.app.NotificationCompat
import java.io.File
import java.io.IOException

class RecorderService : Service() {

    private var recorder: MediaRecorder? = null
    private var isRecording = false
    private val CHANNEL_ID = "SecretCallServiceChannel"
    private val TAG = "RecorderService"

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        // Register TelephonyCallback here if we want auto-triggering on create
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == "STOP_SERVICE") {
            stopRecording()
            stopSelf()
            return START_NOT_STICKY
        }

        startForeground(1, createNotification())

        if (!isRecording) {
            startRecording()
        }

        return START_STICKY
    }

    private fun startRecording() {
        val outputDir = getExternalFilesDir(null)
        val outputFile = File(outputDir, "recording_${System.currentTimeMillis()}.m4a")

        recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(this)
        } else {
            MediaRecorder()
        }

        try {
            // STRATEGY: Use MIC as we likely can't access VOICE_CALL on modern Android
            recorder?.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }
            isRecording = true
            Log.d(TAG, "Recording started: ${outputFile.absolutePath}")
        } catch (e: IOException) {
            Log.e(TAG, "prepare() failed", e)
        } catch (e: IllegalStateException) {
            Log.e(TAG, "start() failed", e)
        }
    }

    private fun stopRecording() {
        if (isRecording) {
            try {
                recorder?.apply {
                    stop()
                    release()
                }
                recorder = null
                isRecording = false
                Log.d(TAG, "Recording stopped")
            } catch (e: Exception) {
                Log.e(TAG, "Error stopping recorder", e)
            }
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("System Service")
            .setContentText("Audio processing active")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Secret Call Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        stopRecording()
        super.onDestroy()
    }
}
