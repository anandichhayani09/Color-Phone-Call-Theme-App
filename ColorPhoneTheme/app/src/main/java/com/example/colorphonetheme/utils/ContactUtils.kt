package com.example.colorphonetheme.utils

import android.content.Context
import android.provider.ContactsContract
import com.example.colorphonetheme.model.ContactModel


object ContactUtils {

    fun getAllContacts(context: Context): List<ContactModel> {
        val contactList = mutableListOf<ContactModel>()
        val cursor = context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            null, null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

            val seenNumbers = mutableSetOf<String>()

            while (it.moveToNext()) {
                val name = it.getString(nameIndex) ?: continue
                val number = it.getString(numberIndex)?.replace(" ", "") ?: continue

                if (number !in seenNumbers) {
                    contactList.add(ContactModel(name, number))
                    seenNumbers.add(number)
                }
            }
        }

        return contactList
    }
}
