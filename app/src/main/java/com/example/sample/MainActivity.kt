package com.example.sample

import android.app.AlertDialog
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sample.data.DataStore
import com.example.sample.data.model.Photo
import com.example.sample.data.model.PhotoItem
import com.example.sample.ui.adapter.PhotoAdapter
import com.example.sample.ui.adapter.SectionPhotoAdapter
import com.example.sample.ui.fragment.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.datepicker.MaterialDatePicker
import com.permissionx.guolindev.PermissionX
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PhotoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        requestNotificationPermission()
        recyclerView = findViewById(R.id.photoRecyclerView)
//        recyclerView.layoutManager = GridLayoutManager(this,3)
//
//        val samplePhotos = getSamplePhotos()
//        adapter = PhotoAdapter(samplePhotos)
//        recyclerView.adapter = adapter

        val photos = getSamplePhotos()
        val items = buildPhotoListGroupedByDate(photos)
        val adapter = SectionPhotoAdapter(items)
        recyclerView.adapter = adapter

        recyclerView.layoutManager = GridLayoutManager(this, 2).apply {
            spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return if (items[position] is PhotoItem.Header) 2 else 1 // Header full width
                }
            }
        }

//        val bottomSheet = BottomSheetDialog()
//        bottomSheet.show(supportFragmentManager, "MyBottomSheet")

        val button =  findViewById<MaterialButton>(R.id.button)

        // <---Popup menu--->
//         button.setOnClickListener {
//           val popupMenu = PopupMenu(this,button) // 'this' = context, 'button' = anchor view
//           popupMenu.menuInflater.inflate(R.menu.popup_menu, popupMenu.menu)
//
//           // Handle menu item clicks
//           popupMenu.setOnMenuItemClickListener { item ->
//               when (item.itemId) {
//                   R.id.action_edit -> {
//                       Toast.makeText(this, "Edit clicked", Toast.LENGTH_SHORT).show()
//                       true
//                   }
//                   R.id.action_delete -> {
//                       Toast.makeText(this, "Delete clicked", Toast.LENGTH_SHORT).show()
//                       true
//                   }
//                   R.id.action_share -> {
//                       Toast.makeText(this, "Share clicked", Toast.LENGTH_SHORT).show()
//                       true
//                   }
//                   else -> false
//               }
//           }
//
//           popupMenu.show()
//       }

        val spinner = findViewById<Spinner>(R.id.spinner)

        val dropList = listOf("Red", "Green", "Blue")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, dropList)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = spinnerAdapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: View?, position: Int, id: Long
            ) {
                val selected = dropList[position]
                Toast.makeText(this@MainActivity, "Selected: $selected", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

//        <---Default custom alert dialogue--->
//        button.setOnClickListener {
//            AlertDialog.Builder(this)
//                .setTitle("Delete Item")
//                .setMessage("Are you sure you want to delete this item?")
//                .setPositiveButton("Yes") { dialog, _ ->
//                    Toast.makeText(this, "Item Deleted", Toast.LENGTH_SHORT).show()
//                    dialog.dismiss()
//                }
//                .setNegativeButton("Cancel") { dialog, _ ->
//                    dialog.dismiss()
//                }
//                .show()
//        }


//        <----custom alert dialog--->
        button.setOnClickListener {

            val dialogView = layoutInflater.inflate(R.layout.custom_alert_dialog, null)

            val alertDialog = AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false) // User must press button
                .create()

            // Access buttons inside dialogView
            val cancelBtn = dialogView.findViewById<Button>(R.id.cancelButton)
            val confirmBtn = dialogView.findViewById<Button>(R.id.confirmButton)

            cancelBtn.setOnClickListener {
                alertDialog.dismiss()
            }

            confirmBtn.setOnClickListener {
                Toast.makeText(this, "Item Deleted", Toast.LENGTH_SHORT).show()
                alertDialog.dismiss()
            }

            alertDialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
            alertDialog.show()

        }

        findViewById<ImageView>(R.id.imageBtn).setOnClickListener {
            // Create DatePicker instance
            val datePicker =
                MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select Date")
//                    .setTheme(R.style.CustomDatePickerTheme)
                    .setSelection(MaterialDatePicker.todayInUtcMilliseconds()) // Default to today
                    .build()

           // Show DatePicker
            datePicker.show(supportFragmentManager, "DATE_PICKER")

          // Handle date selection
            datePicker.addOnPositiveButtonClickListener { selection ->
                val selectedDate = datePicker.headerText // e.g., "Aug 9, 2025"
                Toast.makeText(this, "Selected: $selectedDate", Toast.LENGTH_SHORT).show()
            }
        }



        // Data Store
        lifecycleScope.launch {
            DataStore.saveUserName(this@MainActivity,"ameer","123")

            DataStore.getUserName(this@MainActivity,"ameer").collect{
                 data -> Log.d("ameer",data)
            }

//            getUserName(this@MainActivity).collect { name ->
//                Log.d("DataStoreExample", "User Name: $name")
//            }
        }



    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
            PermissionX.init(this)
                .permissions(android.Manifest.permission.POST_NOTIFICATIONS)
                .onExplainRequestReason { scope, deniedList ->
                    scope.showRequestReasonDialog(
                        deniedList,
                        "We need notification permission to alert you about updates.",
                        "Allow",
                        "Cancel"
                    )
                }
                .request { allGranted, grantedList, deniedList ->
                    if (allGranted) {
                        // Permission granted — now you can show notifications
                        Toast.makeText(this, "Notifications permission is granted.", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Notifications are disabled.", Toast.LENGTH_SHORT).show()
                        requestNotificationPermission()
                    }
                }
        } else {
            // Below Android 13, no runtime permission is needed
//            sendNotification("Test Title", "Test Message")
        }
    }


    private fun buildPhotoListGroupedByDate(photos: List<Photo>): List<PhotoItem> {
        val groupedList = mutableListOf<PhotoItem>()
        var lastDate = ""

        photos.sortedByDescending { it.date }.forEach { photo ->
            if (photo.date != lastDate) {
                groupedList.add(PhotoItem.Header(photo.date))
                lastDate = photo.date
            }
            groupedList.add(PhotoItem.PhotoData(photo.imageUrl))
        }

        return groupedList
    }


    private fun getSamplePhotos(): List<Photo> {
        return listOf(
            Photo("2025-08-09", "https://images.unsplash.com/photo-1506744038136-46273834b3fb"),
            Photo("2025-08-09", "https://images.unsplash.com/photo-1503023345310-bd7c1de61c7d"),
            Photo("2025-08-09", "https://images.unsplash.com/photo-1469474968028-56623f02e42e"),
            Photo("2025-08-08", "https://images.unsplash.com/photo-1472214103451-9374bd1c798e"),
            Photo("2025-08-08", "https://images.unsplash.com/photo-1446776811953-b23d57bd21aa"),
            Photo("2025-08-07", "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee"),
            Photo("2025-08-07", "https://images.unsplash.com/photo-1469474968028-56623f02e42e"),
            Photo("2025-08-09", "https://images.unsplash.com/photo-1506744038136-46273834b3fb"),
            Photo("2025-08-09", "https://images.unsplash.com/photo-1503023345310-bd7c1de61c7d"),
            Photo("2025-08-09", "https://images.unsplash.com/photo-1469474968028-56623f02e42e"),
            Photo("2025-08-08", "https://images.unsplash.com/photo-1472214103451-9374bd1c798e"),
            Photo("2025-08-08", "https://images.unsplash.com/photo-1446776811953-b23d57bd21aa"),
            Photo("2025-08-07", "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee"),
            Photo("2025-08-07", "https://images.unsplash.com/photo-1469474968028-56623f02e42e")
        )
    }


}


