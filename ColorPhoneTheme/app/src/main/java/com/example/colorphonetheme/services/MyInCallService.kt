package com.example.colorphonetheme.services

import android.content.Intent
import android.telecom.Call
import android.telecom.InCallService
import android.util.Log
import android.widget.Toast
import com.example.colorphonetheme.activity.IncomingCall
import com.example.colorphonetheme.utils.PhoneUtils.getContactName


class MyInCallService : InCallService() {

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        CallManager.currentCall = call
        call.registerCallback(Callback())

        val number = call.details.handle?.schemeSpecificPart ?: "Unknown"
        val name = getContactName(this,number) ?: "Unknown"

        val intent = Intent(this, IncomingCall::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("incoming_number", number)
            putExtra("incoming_name", name)
        }
        startActivity(intent)
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        Log.d("InCallService", "onCallRemoved")
        CallManager.currentCall = null
        // Broadcast to close the IncomingCall UI
        val intent = Intent("CALL_ENDED")
        sendBroadcast(intent)
    }

    private inner class Callback : Call.Callback()  {
        override fun onStateChanged(call: Call, state: Int) {
            super.onStateChanged(call, state)
            Log.d("InCallService", "Call state changed: $state")

            when (state) {
                Call.STATE_DISCONNECTED -> Toast.makeText(this@MyInCallService, "Call Ended", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

object CallManager {
    var currentCall: Call? = null
}