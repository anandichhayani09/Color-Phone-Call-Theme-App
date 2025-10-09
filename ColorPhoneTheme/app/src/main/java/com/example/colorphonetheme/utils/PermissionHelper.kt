package com.example.colorphonetheme.utils

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityCompat.startActivityForResult
import androidx.core.content.ContextCompat

object PermissionHelper {

    private fun getRequiredPermissions(): Array<String> {
        val permissions = mutableListOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.ANSWER_PHONE_CALLS
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            permissions.add(Manifest.permission.READ_MEDIA_IMAGES) // Android 13+
        } else {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE) // Below Android 13
        }

        return permissions.toTypedArray()
    }

    fun hasAllPermissions(context: Context): Boolean {
        return getRequiredPermissions().all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun requestPermissionsIfNeeded(
        activity: Activity,
        launcher: ActivityResultLauncher<Array<String>>,
    ) {
        if (!hasAllPermissions(activity)) {
            launcher.launch(getRequiredPermissions())
        }
    }

    fun showSettingsDialog(context: Context, onCancel: (() -> Unit)? = null) {
        AlertDialog.Builder(context)
            .setTitle("Permissions Required")
            .setMessage("This feature needs access to Phone, Call Log, Contacts, and Notifications. Please grant them in Settings.")
            .setPositiveButton("Open Settings") { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
                context.startActivity(intent)
                if (context is Activity)
                    context.finish()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
                onCancel?.invoke()
            }
            .setCancelable(false)
            .show()
    }

}
