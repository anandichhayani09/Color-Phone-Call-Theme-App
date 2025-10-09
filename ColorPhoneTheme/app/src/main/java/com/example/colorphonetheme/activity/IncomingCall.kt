package com.example.colorphonetheme.activity

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telephony.TelephonyManager
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.colorphonetheme.R
import com.example.colorphonetheme.databinding.ActivityIncomingCallBinding
import com.example.colorphonetheme.utils.PhoneUtils.answer
import com.example.colorphonetheme.utils.PhoneUtils.disconnect
import com.example.colorphonetheme.utils.PhoneUtils.normalizePhoneNumber
import com.example.colorphonetheme.utils.StatusBarUtils.setStatusBar

class IncomingCall : AppCompatActivity() {

    private lateinit var binding: ActivityIncomingCallBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityIncomingCallBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBar(window,true)

        val number = intent.getStringExtra("incoming_number") ?: "Caller Number"
        val incomingName = intent.getStringExtra("incoming_name") ?: "Caller Name"

        showContactWallpaper(number, incomingName)

        addListener()
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    override fun onResume() {
        super.onResume()
        registerReceiver(callEndReceiver, IntentFilter("CALL_ENDED"))
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(callEndReceiver)
    }

    private val callEndReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            finish()
        }
    }

    private fun addListener() {
        binding.animReceive.setOnClickListener {
            binding.animReceive.playAnimation()
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                acceptCall(this)
            } else {
                answer()
                Toast.makeText(this,"Accept call",Toast.LENGTH_SHORT).show()
            }
        }
        binding.animReject.setOnClickListener {
            binding.animReject.playAnimation()
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                rejectCall(this)
            } else {
                disconnect()
                Toast.makeText(this,"Reject call",Toast.LENGTH_SHORT).show()
            }
        }
    }

    @SuppressLint("PrivateApi")
    fun getTelephonyInterface(context: Context): Any? {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        try {
            val c = Class.forName(tm.javaClass.name)
            val m = c.getDeclaredMethod("getITelephony")
            m.isAccessible = true
            return m.invoke(tm)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    private fun acceptCall(context: Context) {
        try {
            val telephonyInterface = getTelephonyInterface(context)
            val method = telephonyInterface?.javaClass?.getMethod("answerRingingCall")
            method?.invoke(telephonyInterface)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun rejectCall(context: Context) {
        try {
            val telephonyInterface = getTelephonyInterface(context)
            val method = telephonyInterface?.javaClass?.getMethod("endCall")
            method?.invoke(telephonyInterface)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showContactWallpaper(number: String, incomingName: String) {
        val prefs = getSharedPreferences("ContactWallpapers", MODE_PRIVATE)
        val normalizeNumber = normalizePhoneNumber(number)

        val name = prefs.getString("$normalizeNumber-name", incomingName)
        val imagePath = prefs.getString("$normalizeNumber-image", "")
        val isUri = prefs.getBoolean("$normalizeNumber-isUri", false)

        Log.d("Incoming call", "Looking for key: $normalizeNumber-name → name=$name")

        binding.tvCallerName.text = name
        binding.tvNumber.text = number

        if (!imagePath.isNullOrEmpty()) {
            if (isUri) {
                binding.imgSetScreen.setImageURI(Uri.parse(imagePath))
            } else {
                val resId = imagePath.toIntOrNull()
                resId?.let { binding.imgSetScreen.setImageResource(it) }
            }
        } else {
            //binding.imgSetScreen.setImageResource(R.drawable.image)
        }
    }
}