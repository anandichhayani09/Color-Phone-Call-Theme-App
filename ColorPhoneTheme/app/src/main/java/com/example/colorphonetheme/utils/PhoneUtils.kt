package com.example.colorphonetheme.utils

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import com.example.colorphonetheme.services.CallManager.currentCall

object PhoneUtils {

    fun answer() {
        currentCall?.answer(0)
    }

    fun disconnect() {
        currentCall?.disconnect()
    }

    fun normalizePhoneNumber(number: String): String {
        return number.replace(Regex("(?<!^)\\D"), "")
    }

    fun getContactName(context: Context, phoneNumber: String): String? {
        val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber))
        val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)

        context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                return cursor.getString(0)
            }
        }
        return null
    }
}