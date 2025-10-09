package com.example.colorphonetheme.services

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telephony.TelephonyManager
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat

@Suppress("DEPRECATION")
@SuppressLint("UnsafeProtectedBroadcastReceiver")
class CallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {

            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            val number = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

            when (state) {
                TelephonyManager.EXTRA_STATE_RINGING -> {
                    val serviceIntent = Intent(context, IncomingCallService::class.java).apply {
                        putExtra("incoming_number", number)
                    }
                    ContextCompat.startForegroundService(context, serviceIntent)
                }

                TelephonyManager.EXTRA_STATE_IDLE,
                TelephonyManager.EXTRA_STATE_OFFHOOK -> {
                    // Notify activity to close if needed
                    val endIntent = Intent("CALL_ENDED")
                    context.sendBroadcast(endIntent)
                }
            }

//            if (state == TelephonyManager.EXTRA_STATE_RINGING && !number.isNullOrEmpty()) {
//                Log.d("CallReceiver", "Incoming call from $number")
//
//                val serviceIntent = Intent(context, IncomingCallService::class.java)
//                serviceIntent.putExtra("incoming_number", number)
//
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                    ContextCompat.startForegroundService(context, serviceIntent)
//                } else {
//                    context.startService(serviceIntent)
//                }
//            }
        }
    }
}

