package com.example.colorphonetheme.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.colorphonetheme.activity.IncomingCall
import com.example.colorphonetheme.R
import com.example.colorphonetheme.utils.PhoneUtils.getContactName
import com.example.colorphonetheme.utils.PhoneUtils.normalizePhoneNumber

class IncomingCallService : Service() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val number = intent?.getStringExtra("incoming_number") ?: "Unknown"
        val name = getContactName(this, number) ?: "Unknown Caller"

        val normalizedNumber = normalizePhoneNumber(number)
        val prefs = getSharedPreferences("ContactWallpapers", MODE_PRIVATE)
        val imagePath = prefs.getString("$normalizedNumber-image", null)
        val isUri = prefs.getBoolean("$normalizedNumber-isUri", false)

        val largeIcon: Bitmap? = when {
            !imagePath.isNullOrEmpty() && isUri -> {
                try {
                    val uri = Uri.parse(imagePath)
                    val stream = contentResolver.openInputStream(uri)
                    BitmapFactory.decodeStream(stream)
                } catch (e: Exception) {
                    null
                }
            }
            !imagePath.isNullOrEmpty() -> {
                val resId = imagePath.toIntOrNull()
                resId?.let { BitmapFactory.decodeResource(resources, it) }
            }
            else -> null
        }

        val screenIntent = Intent(this, IncomingCall::class.java).apply {
            putExtra("incoming_name", name)
            putExtra("incoming_number", number)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        val pendingIntent = PendingIntent.getActivity(
            this, 0, screenIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, "call_channel")
            .setContentTitle(name)
            .setContentText(number)
            .setSmallIcon(R.drawable.ic_call)
            .setLargeIcon(largeIcon)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setContentIntent(pendingIntent)
            .setFullScreenIntent(pendingIntent, true)
            .setAutoCancel(false)

//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {  Android 12+
//            val person = androidx.core.app.Person.Builder()
//                .setName(name)
//                .setImportant(true)
//                .build()
//            notification.setStyle(
//                NotificationCompat.CallStyle.forIncomingCall(
//                    person, pendingIntent, pendingIntent
//                )
//            )
//        }

        startForeground(1, notification.build())

        //startActivity(screenIntent)

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "call_channel",
                "Incoming Call Channel",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Used to display incoming call UI"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
