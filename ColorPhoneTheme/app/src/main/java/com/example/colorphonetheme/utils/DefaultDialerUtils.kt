package com.example.colorphonetheme.utils

import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.telecom.TelecomManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

object DefaultDialerUtils {

    const val REQUEST_CODE_SET_DEFAULT_DIALER = 1001

    fun isDefaultDialer(context: Context): Boolean {
        val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
        return context.packageName == telecomManager.defaultDialerPackage
    }

    fun requestDefaultDialer(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = activity.getSystemService(Context.ROLE_SERVICE) as RoleManager
            if (roleManager.isRoleAvailable(RoleManager.ROLE_DIALER) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_DIALER)) {

                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                activity.startActivityForResult(intent, REQUEST_CODE_SET_DEFAULT_DIALER)
            }
        } else {
            val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER)
                .putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, activity.packageName)
            activity.startActivityForResult(intent, REQUEST_CODE_SET_DEFAULT_DIALER)
        }
    }

    fun handleDialerResult(activity: Activity, resultCode: Int, onSuccess: () -> Unit, onFail: () -> Unit) {
        when (resultCode) {
            Activity.RESULT_OK -> {
                Toast.makeText(activity, "App is now the default dialer", Toast.LENGTH_SHORT).show()
                onSuccess()
            }
            Activity.RESULT_CANCELED -> {
                showManualInstructions(activity)
            }
            else -> {
                Toast.makeText(activity, "Unexpected result: $resultCode", Toast.LENGTH_SHORT).show()
                onFail()
            }
        }
    }

     fun showManualInstructions(context: Context) {
        AlertDialog.Builder(context)
            .setTitle("Set Default Phone App")
            .setMessage("To use call features, please set this app as your default phone app.")
            .setPositiveButton("Open Settings") { _, _ ->
                context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
            }
//            .setNegativeButton("Cancel", null)
            .show()
    }
}