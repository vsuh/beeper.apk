package com.beeper.vscraft

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import java.util.Calendar

class BeeperService : Service() {

    companion object {
        const val ACTION_TICK = "com.beeper.vscraft.ACTION_TICK"
        const val CHANNEL_ID = "beeper_channel"
        const val NOTIFICATION_ID = 101
    }

    private var mediaPlayer: MediaPlayer? = null
    private var isDebugFirstTickDone = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
        
        // Initial setup
        val config = ConfigManager.getConfig(this)
        if (config != null) {
            if (config.BP_DBUG && !isDebugFirstTickDone) {
                isDebugFirstTickDone = true
                playTick()
            }
            scheduleNextTick(config)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_TICK) {
            val config = ConfigManager.getConfig(this)
            if (config != null) {
                if (shouldTickNow(config)) {
                    playTick()
                }
                scheduleNextTick(config)
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Beeper Service"
            val descriptionText = "Service for playing periodic ticks"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Beeper is running")
            .setContentText("Periodic audio tick is active")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun playTick() {
        try {
            mediaPlayer?.release()
            
            val afd = assets.openFd("tick.wav")
            mediaPlayer = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                
                // Use ALARM stream to bypass silent mode
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val attributes = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    setAudioAttributes(attributes)
                }
                
                setOnCompletionListener {
                    it.release()
                    mediaPlayer = null
                }
                
                prepare()
                start()
            }
            afd.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun scheduleNextTick(config: BeeperConfig) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java)
        
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        
        val pendingIntent = PendingIntent.getBroadcast(this, 0, intent, flags)

        val cal = Calendar.getInstance()
        val currentMinute = cal.get(Calendar.MINUTE)
        
        // Calculate next minute multiple of BP_PERIOD_MINUTES
        val remainder = currentMinute % config.BP_PERIOD_MINUTES
        val minutesToAdd = config.BP_PERIOD_MINUTES - remainder
        
        cal.add(Calendar.MINUTE, minutesToAdd)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        
        val triggerTime = cal.timeInMillis
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
    }

    private fun shouldTickNow(config: BeeperConfig): Boolean {
        if (config.BP_DBUG) return true
        
        val cal = Calendar.getInstance()
        
        // Android Calendar SUNDAY = 1, MONDAY = 2, ..., SATURDAY = 7
        // Config: 1 - Mon, 2 - Tue, ..., 7 - Sun
        val currentDay = cal.get(Calendar.DAY_OF_WEEK)
        val mappedDay = if (currentDay == Calendar.SUNDAY) 7 else currentDay - 1
        
        if (!config.BP_WEEKDAYS.contains(mappedDay)) {
            return false
        }
        
        val currentHour = cal.get(Calendar.HOUR_OF_DAY)
        val currentMinute = cal.get(Calendar.MINUTE)
        
        val beginParts = config.BP_BEGIN_TIME.split(":")
        val finishParts = config.BP_FINISH_TIME.split(":")
        
        if (beginParts.size == 2 && finishParts.size == 2) {
            val beginHour = beginParts[0].toIntOrNull() ?: 0
            val beginMin = beginParts[1].toIntOrNull() ?: 0
            val finishHour = finishParts[0].toIntOrNull() ?: 23
            val finishMin = finishParts[1].toIntOrNull() ?: 59
            
            val currentTotal = currentHour * 60 + currentMinute
            val beginTotal = beginHour * 60 + beginMin
            val finishTotal = finishHour * 60 + finishMin
            
            if (currentTotal in beginTotal..finishTotal) {
                return true
            }
        }
        
        return false
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
