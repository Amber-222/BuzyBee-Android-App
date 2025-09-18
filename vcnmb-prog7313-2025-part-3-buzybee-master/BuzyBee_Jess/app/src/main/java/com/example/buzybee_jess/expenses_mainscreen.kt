package com.example.buzybee_jess

import android.R.attr.onClick
import android.app.DatePickerDialog
import android.content.ContentValues
import com.google.firebase.storage.FirebaseStorage
import androidx.core.content.FileProvider
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.registerForActivityResult
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import java.util.Calendar
import com.example.buzybee_jess.database
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

class expenses_mainscreen : AppCompatActivity() {

    //Initializing the Firebase Storage
    private lateinit var storage: FirebaseStorage

    //making this lateinit (georgie accent asb) variables

    private lateinit var ptExpenseName: EditText
    private lateinit var ptDate: EditText
    private lateinit var spinCategory: Spinner
    private lateinit var ptAmount: EditText //Replace Image View, still needs to be added!!!!
    private lateinit var tvImageUrl: TextView
    private lateinit var btnAdd: Button
    private lateinit var btnImageAdding: Button
    private lateinit var imgPreview: ImageView

    //Navigation
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var toggle: ActionBarDrawerToggle

    private val db = database.getReference("Expenses")

    private var imageUri: Uri? = null
    private val cameraRequest =
        1888 // 1888, a number that identifies a specific "request" you make from your app to something else


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_expenses_mainscreen)

        ptExpenseName = findViewById(R.id.etExpName)
        ptAmount = findViewById(R.id.etAmount)
        ptDate = findViewById(R.id.tbDate)
        spinCategory = findViewById(R.id.spinnerCategory)
        tvImageUrl = findViewById(R.id.tvImageUrlView)
        btnAdd = findViewById<Button>(R.id.btnExpenseAdding)
        btnImageAdding = findViewById<Button>(R.id.btnImageAdding)
        imgPreview = findViewById(R.id.imgPreview)
        //Storage





        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        naviagtionBar()

        spinCategory = findViewById<Spinner>(R.id.spinnerCategory)
        ptDate = findViewById<EditText>(R.id.tbDate)

        val categoryOptions = mutableListOf<String>()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categoryOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinCategory.adapter = adapter

// Firebase reference to categories node
        val catDb = database.getReference("Categories")

        catDb.addListenerForSingleValueEvent(object :
            com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                categoryOptions.clear()
                //Allows the category to shw that the log in user created
                val sharePreferences = getSharedPreferences("BeePrefs", MODE_PRIVATE)
                val userId = sharePreferences.getString("userId", null)
                Log.d("CategorySpinner", "Loaded userId from prefs: $userId")
                for (catSnapshot in snapshot.children) {
                    val categoryUserId = catSnapshot.child("userID").getValue(String::class.java)
                    if (categoryUserId?.trim() == userId?.trim()) {
                        val catName = catSnapshot.child("categoryName").getValue(String::class.java)
                        catName?.let { categoryOptions.add(it) }
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                Toast.makeText(
                    this@expenses_mainscreen,
                    "Failed to load categories",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        //date picker pop up for user input (StackOverflow, 2023)
        val calendar = Calendar.getInstance()
        val dateSetListener = { editText: EditText ->
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val date = "%04d-%02d-%02d".format(year, month + 1, dayOfMonth)
                    editText.setText(date)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        ptDate.setOnClickListener { dateSetListener(ptDate) }

        storage = FirebaseStorage.getInstance()
        btnImageAdding.setOnClickListener {
            checkPermissions()
        }
        btnAdd.setOnClickListener {
            addExpense()
        }

    }

    //So this code over here asks the user for permission if not granted
    private fun checkPermissions() {
        //(Stack Overflow, 2022a)
        if (ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            //If permission is granted then camera starts and the image will be stored in a folder in gallery
            cameraLaunch()
        } else {
            //if no permisiion first asks
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.CAMERA),
                CAMERA_PERMISSION_REQUEST_CODE
            )
        }
    }

    private fun cameraLaunch() {

        //renaming the image for the path
        val newImageName = "receipt_${System.currentTimeMillis()}.jpg"
//(Stack Overflow, 2022b)
        val imagevaluesName = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, newImageName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.DATE_TAKEN, System.currentTimeMillis())
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Receipts")
        }
        //(Android Developers, [n.d.])
        val resolver = contentResolver
        imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, imagevaluesName)
//(Android Developers, [n.d.])
        if (imageUri != null) {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri)
            startActivityForResult(intent, cameraRequest)
        } else {
            Toast.makeText(this, "Image uri failure", Toast.LENGTH_SHORT).show()
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        //(Android Developers, [n.d.]
        if (requestCode == cameraRequest && resultCode == RESULT_OK && imageUri != null) {
            imgPreview.setImageURI(imageUri)
            //My sticker Activity
            val imageFileName =
                "receipts/${UUID.randomUUID()}_${System.currentTimeMillis()}.jpg"
            val storageRef = storage.reference.child(imageFileName)

            val uploadTask = storageRef.putFile(imageUri!!)

            //(Iqbal, 2023)  This section uploads the image to firebase. Iqbal (2023) uses BitMap and My Sticker activity doesnt, so
            //I went against it, YOLO.
            uploadTask.addOnSuccessListener {
                //this request the public url to be download and stored in the realtime database
                storageRef.downloadUrl.addOnSuccessListener { uri ->
                    val downloadUrl = uri.toString()
                    //This will help when we need to display the image later, it the whole firebase URL...
                    tvImageUrl.text = downloadUrl //
                    Toast.makeText(this, "Uploaded to Firebase", Toast.LENGTH_SHORT).show()
                }
            }.addOnFailureListener {
                Toast.makeText(this, "Upload Failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }

        } else {
            Toast.makeText(this, "Image not captured", Toast.LENGTH_SHORT).show()
        }
    }







    //Used the category code here
    private fun addExpense() : Boolean{
        var success = false

        val name = ptExpenseName.text.toString().trim()
        val amount = ptAmount.text.toString().trim()
        val date = ptDate.text.toString().trim()
        val category = spinCategory.selectedItem?.toString() ?: ""
        val imagePath = tvImageUrl.text.toString().trim()

        val shPref = getSharedPreferences("BeePrefs", MODE_PRIVATE)
        val userId = shPref.getString("userId", null)

        if (name.isEmpty() || amount.isEmpty() || date.isEmpty() || category.isEmpty() || imagePath.isEmpty() || userId == null) {
            Toast.makeText(this, "Please complete all fields", Toast.LENGTH_LONG).show()

        } else {
            val expenseID = db.push().key!!
            val expense = Expense(
                id = userId,
                expenseName = name,
                amount = amount,
                imageUrl = imagePath,
                categoryName = category,
                date = date
            )

            db.child(expenseID).setValue(expense)
                .addOnCompleteListener {
                    success = true
                    Toast.makeText(this, "Expense added!", Toast.LENGTH_SHORT).show()
                    ptExpenseName.setText("")
                    ptAmount.setText("")
                    ptDate.setText("")
                    spinCategory.setSelection(0)
                    tvImageUrl.text = ""
                    //(Stack Overflow, 2020)
                    imgPreview.setImageDrawable(null)

                }.addOnFailureListener {
                    Toast.makeText(this, "Failed to add expense", Toast.LENGTH_SHORT).show()
                }
        }

        return success

    }

    private fun naviagtionBar() {
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        drawerLayout = findViewById(R.id.drawer_layout)
        navView = findViewById(R.id.navigation_view)

        toggle = ActionBarDrawerToggle(
            this,
            drawerLayout,
            toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )

        //(Foxandroid, 2023; SmallAcademy, 2021).
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        //(GeeksForGeeks, 2025).
        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_dashboard -> {
                    val intent = Intent(this, dashboard::class.java)
                    startActivity(intent)
                    true
                }

                R.id.nav_add_expense -> {
                    val intent = Intent(this, expenses_mainscreen::class.java)
                    startActivity(intent)
                    true
                }

                R.id.nav_expense_history -> {
                    val intent = Intent(this, expense_history::class.java)
                    startActivity(intent)
                    true
                }

                R.id.nav_categories -> {
                    val intent = Intent(
                        this,
                        category_management::class.java
                    ) //not too sure which page this should point to? maybe expense history but then we can take it out of the nav?? my brain is fried
                    startActivity(intent)
                    true
                }

                R.id.nav_goals -> {
                    val intent = Intent(this, goal_mainscreen::class.java)
                    startActivity(intent)
                    true
                }

                R.id.nav_achievements -> {
                    val intent = Intent(this, achievements::class.java)
                    startActivity(intent)
                    true
                }

                R.id.nav_settings -> {
                    val intent = Intent(this, Settings::class.java)
                    startActivity(intent)
                    true
                }

                R.id.nav_logout -> {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    true
                }

                else -> false
            }
        }
    }


    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {

        //(Stack Overflow, 2022a)
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                cameraLaunch()
            } else {
                Toast.makeText(this, "Camera permission is required to take photos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100
    }
}


/*
REFEREENCES
Android Developers. [n.d.]. Take Photos. [online] Available at: https://developer.android.com/media/camera/camera-deprecated/photobasics
GeeksForGeeks, 2025. Navigation Drawer in Android. [online] Available at: https://www.geeksforgeeks.org/navigation-drawer-in-android/
Iqbal, A. 2023. Taking Picture from Camera and upload it to Firebase Cloud Storage |Kotlin | Android [online] Available at: https://medium.com/@amnaiqbal.01c/taking-picture-from-camera-and-upload-it-to-firebase-cloud-storage-kotlin-android-66f28ad042eb
Stack Overflow. 2019. Android permission to use camera and write to external storage. [online] Available at: https://stackoverflow.com/questions/53837153/android-permission-to-use-camera-and-write-to-external-storage
Stack Overflow. 2020. How to clear ImageView correctly? [online] Available at: https://stackoverflow.com/questions/9498094/how-to-clear-imageview-correctly/50448536#50448536
Stack Overflow. 2022a. How get permission for camera in Android specifically Marshmallow. [online] Available at: https://stackoverflow.com/questions/38552144/how-get-permission-for-camera-in-android-specifically-marshmallow
Stack Overflow. 2022b. Take photo in Android app and save it into gallery. [online] Available at: https://stackoverflow.com/questions/60027883/take-photo-in-android-app-and-save-it-into-gallery
 */