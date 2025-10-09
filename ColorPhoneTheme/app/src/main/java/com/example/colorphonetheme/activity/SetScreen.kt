@file:Suppress("DEPRECATION", "SameParameterValue")

package com.example.colorphonetheme.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telecom.TelecomManager
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.colorphonetheme.R
import com.example.colorphonetheme.databinding.ActivitySetScreenBinding
import com.example.colorphonetheme.utils.ContactUtils
import com.example.colorphonetheme.utils.DefaultDialerUtils
import com.example.colorphonetheme.utils.DefaultDialerUtils.isDefaultDialer
import com.example.colorphonetheme.utils.DefaultDialerUtils.requestDefaultDialer
import com.example.colorphonetheme.utils.DefaultDialerUtils.showManualInstructions
import com.example.colorphonetheme.utils.PermissionHelper
import com.example.colorphonetheme.utils.StatusBarUtils.setStatusBar

@Suppress("NAME_SHADOWING")
class SetScreen : AppCompatActivity() {

    private lateinit var binding: ActivitySetScreenBinding
    private var imageRes: Int = -1
    private var imageUriString: String? = null
    private var isImage: Boolean = false
    private val REQUEST_CODE_SET_DEFAULT_DIALER = 1001
    private var isDialerCheckComplete = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!PermissionHelper.hasAllPermissions(this)) {
            showSettings(this)
            return
        }

        enableEdgeToEdge()
        binding = ActivitySetScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        imageRes = intent.getIntExtra("imgRes", -1)
        imageUriString = intent.getStringExtra("image_uri")
        isImage = !imageUriString.isNullOrEmpty()

        if (imageRes != -1) {
            setWallpaper(imageRes)
        }
        else if (!imageUriString.isNullOrEmpty()) {
            setImage(Uri.parse(imageUriString))
        }

        addListener()
        setStatusBar(window,false)
    }

    private fun showSettings(context: Context) {
        android.app.AlertDialog.Builder(context)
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
            .setCancelable(false)
            .show()
    }

    override fun onStart() {
        super.onStart()
        if (isDefaultDialer(this)) {
            addListener()
        } else {
            requestDefaultDialer(this)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == DefaultDialerUtils.REQUEST_CODE_SET_DEFAULT_DIALER) {
            DefaultDialerUtils.handleDialerResult(
                this,
                resultCode,
                onSuccess = { addListener() },
                onFail = { addListener() } // or disable listener if you prefer
            )
        }
    }


    private fun addListener() {
        binding.imgBack.setOnClickListener {
            setResult(Activity.RESULT_OK)
            finish()
        }

        binding.tvApply.setOnClickListener {
            if (!isDefaultDialer(this)) {
                showManualInstructions(this)
                Toast.makeText(this, "Please set this app as the default dialer to continue", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            applyListener()
        }
    }

    @SuppressLint("InflateParams")
    private fun applyListener() {
        val view = layoutInflater.inflate(R.layout.set_theme_dialog, null)

        val contact = view.findViewById<TextView>(R.id.tvContact)
        val everyone = view.findViewById<TextView>(R.id.tvEveryone)

        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .setCancelable(true)
            .create()

        contact.setOnClickListener {
            val intent = Intent(this,Contact::class.java)
            if (isImage) {
                intent.putExtra("image_uri", imageUriString)
                intent.putExtra("is_uri", true)
            } else {
                intent.putExtra("imgRes", imageRes)
                intent.putExtra("is_uri", false)
            }
            Log.d("setScreen", "Wallpaper applied to contacts $isImage, $imageRes, $imageUriString")
            startActivity(intent)
            dialog.dismiss()
            finish()
        }

        everyone.setOnClickListener {
            val contacts = ContactUtils.getAllContacts(this)
            val prefs = getSharedPreferences("ContactWallpapers", MODE_PRIVATE)
            val editor = prefs.edit()

            for (contact in contacts) {
                editor.putString("${contact.number}-name", contact.name)
                if (isImage) {
                    editor.putString("${contact.number}-image", imageUriString)
                    editor.putBoolean("${contact.number}-isUri", true)
                } else {
                    editor.putString("${contact.number}-image", imageRes.toString())
                    editor.putBoolean("${contact.number}-isUri", false)
                }
            }
            Log.d("setScreen", "Wallpaper applied to all contacts ${contacts.size}, $isImage, $imageRes, $imageUriString")

            editor.apply()
            val i = Intent(this,Home::class.java)
            startActivity(i)
            finish()
            dialog.dismiss()
        }

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    private fun setWallpaper(imageRes: Int) {
        Log.d("SetScreen", "Setting wallpaper from resource: $imageRes")
        binding.imgSetScreen.setImageResource(imageRes)
    }

    private fun setImage(imageUri: Uri) {
        Log.d("SetScreen", "Setting wallpaper from URI: $imageUri")
        binding.imgSetScreen.setImageURI(imageUri)
    }

}