package com.example.intentdemo

import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.IBinder
import android.provider.Settings
import android.widget.Toast

import android.util.Log

class MusicService : Service() {
    private var player: MediaPlayer? = null

    override fun onCreate() {
        super.onCreate()
        Log.d("MusicService", "Service created")
        player = MediaPlayer.create(this, Settings.System.DEFAULT_RINGTONE_URI)
        player?.isLooping = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("MusicService", "Service started")
        if (player == null) {
            // Fallback to alarm sound if ringtone fails
            player = MediaPlayer.create(this, Settings.System.DEFAULT_ALARM_ALERT_URI)
        }
        if (player == null) {
            // Final fallback to notification sound
            player = MediaPlayer.create(this, Settings.System.DEFAULT_NOTIFICATION_URI)
        }
        
        player?.isLooping = true
        player?.start()
        Toast.makeText(this, "Music Started", Toast.LENGTH_SHORT).show()
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        player = null
        Toast.makeText(this, "Music Stopped", Toast.LENGTH_SHORT).show()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}