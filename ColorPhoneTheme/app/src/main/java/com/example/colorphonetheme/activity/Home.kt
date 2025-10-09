package com.example.colorphonetheme.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telecom.TelecomManager
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.colorphonetheme.R
import com.example.colorphonetheme.adapter.CallActionAdapter
import com.example.colorphonetheme.adapter.CallScreenAdapter
import com.example.colorphonetheme.adapter.CategoryAdapter
import com.example.colorphonetheme.databinding.ActivityHomeBinding
import com.example.colorphonetheme.model.CallAction
import com.example.colorphonetheme.model.CallScreen
import com.example.colorphonetheme.model.Category
import com.example.colorphonetheme.utils.DefaultDialerUtils.isDefaultDialer
import com.example.colorphonetheme.utils.DefaultDialerUtils.requestDefaultDialer
import com.example.colorphonetheme.utils.PermissionHelper
import com.example.colorphonetheme.utils.StatusBarUtils.setStatusBar

@Suppress("SameParameterValue")
@SuppressLint("InflateParams")
class Home : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var pickImageLauncher: ActivityResultLauncher<Intent>
    private lateinit var allCallScreenItems: List<CallScreen>
    private lateinit var callScreenAdp: CallScreenAdapter
    private var REQUEST_CODE_SET_DEFAULT_DIALER = 1001
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val allGranted = permissions.all { it.value }
            if (!allGranted) {
                PermissionHelper.showSettingsDialog(this)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        PermissionHelper.requestPermissionsIfNeeded(this, permissionLauncher)

        pickImageLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val imageUri = result.data?.data
                    if (imageUri != null) {
                        contentResolver.takePersistableUriPermission(
                            imageUri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )

                        val intent = Intent(this, SetScreen::class.java)
                        intent.putExtra("image_uri", imageUri.toString())
                        startActivity(intent)
                    }
                }
            }

        addListener()
        setStatusBar(window,true)
        callActionData()
        categoryData()
        callScreenData()
    }

    override fun onStart() {
        super.onStart()
        if (!isDefaultDialer(this)) {
            requestDefaultDialer(this)
        }
    }
    
    private fun addListener() {
        binding.imgSetting.setOnClickListener {
            val intent = Intent(this, Setting::class.java)
            startActivity(intent)
        }

        binding.imgFavorite.setOnClickListener {
            val intent = Intent(this, Favorite::class.java)
            startActivity(intent)
        }

        binding.tvSeeAll.setOnClickListener {
            val intent = Intent(this, ActionButtonScreen::class.java)
            startActivity(intent)
        }

        binding.imgFilter.setOnClickListener {
            addFilter()
        }

        binding.imgAdd.setOnClickListener {
            showGallery()
        }
    }

    private fun addFilter() {
        val inflater = LayoutInflater.from(this)
        val view = inflater.inflate(R.layout.popup_filter, null)

        val popupWindow = PopupWindow(
            view,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )
        popupWindow.setBackgroundDrawable(ColorDrawable())
        popupWindow.isOutsideTouchable = true
        popupWindow.elevation = 10f

        view.findViewById<TextView>(R.id.tvRandom).setOnClickListener {
            Toast.makeText(this, "Random", Toast.LENGTH_SHORT).show()
            popupWindow.dismiss()
        }
        view.findViewById<TextView>(R.id.tvPopular).setOnClickListener {
            Toast.makeText(this, "Popular", Toast.LENGTH_SHORT).show()
            popupWindow.dismiss()
        }
        view.findViewById<TextView>(R.id.tvNewest).setOnClickListener {
            Toast.makeText(this, "Newest", Toast.LENGTH_SHORT).show()
            popupWindow.dismiss()
        }

        popupWindow.showAsDropDown(binding.imgFilter, 0, 0)
    }

    private fun callActionData() {
        val callActionList = listOf(
            CallAction("call_receive.json", "call_cut.json"),
            CallAction("call_green.json", "call_red.json"),
            CallAction("call_receive.json", "call_cut.json"),
            CallAction("call_green.json", "call_red.json")
        )

        val callActionAda = CallActionAdapter(callActionList)
        binding.rvCallAction.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvCallAction.adapter = callActionAda
    }

    private fun categoryData() {
        val categories = listOf(
            Category("All"),
            Category("Love"),
            Category("AI"),
            Category("Anime"),
            Category("Cartoon"),
            Category("Car"),
            Category("Sport"),
            Category("Holiday")
        )
        val adapter = CategoryAdapter(categories) { selected ->
            filterCallScreenByCategory(selected.name)
        }
        binding.rvCategory.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvCategory.adapter = adapter
    }

    private fun callScreenData() {
        allCallScreenItems = listOf(
            CallScreen(R.drawable.w1, "All", "call_receive.json", "call_cut.json"),
            CallScreen(R.drawable.w2, "Love", "call_green.json", "call_red.json"),
            CallScreen(R.drawable.w3, "Love", "call_green.json", "call_red.json"),
            CallScreen(R.drawable.w4, "AI", "call_receive.json", "call_cut.json"),
            CallScreen(R.drawable.w5, "AI", "call_receive.json", "call_cut.json"),
            CallScreen(R.drawable.image, "Anime", "call_receive.json", "call_cut.json"),
            CallScreen(R.drawable.w6, "Cartoon", "call_receive.json", "call_cut.json"),
            CallScreen(R.drawable.w1, "Cartoon", "call_receive.json", "call_cut.json")

        )
        callScreenAdp = CallScreenAdapter(allCallScreenItems) {
            val intent = Intent(this, SetScreen::class.java)
            intent.putExtra("imgRes", it.imgRes)
            intent.putExtra("receiveAnim", it.receiveAnim)
            intent.putExtra("cutAnim", it.cutAnim)
            startActivity(intent)
        }
        binding.rvCallScreen.layoutManager = GridLayoutManager(this, 2)
        binding.rvCallScreen.adapter = callScreenAdp
    }

    private fun filterCallScreenByCategory(category: String) {
        val filteredList = if (category == "All") {
            allCallScreenItems
        } else {
            allCallScreenItems.filter { it.category == category }
        }
        callScreenAdp.updateList(filteredList)
    }

    private fun showGallery() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }
        pickImageLauncher.launch(intent)
    }


}