package com.example.buzybee_jess

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide

class expense_details : AppCompatActivity() {

    private lateinit var tvExpenseName1: TextView
    private lateinit var tvExpenseDate1: TextView
    private lateinit var tvExpenseAmount1: TextView
    private lateinit var btnViewReceipt1: Button
    private lateinit var imgExpenseImage1: ImageView
    private lateinit var iBtnBack: ImageButton

    private var imageUrl : String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_expense_details)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvExpenseName1 = findViewById(R.id.tvDetailExpenseName)
        tvExpenseDate1 = findViewById(R.id.tvDetailExpenseDate)
        tvExpenseAmount1 = findViewById(R.id.tvDetailExpenseAmount)
        btnViewReceipt1 = findViewById(R.id.btnViewReceipt)
        imgExpenseImage1 = findViewById(R.id.imgReceiptPreview)
        iBtnBack = findViewById(R.id.iBtnBack)

        val expenseName = intent.getStringExtra("expenseName")
        val expenseDate = intent.getStringExtra("date")
        val expenseAmount = intent.getStringExtra("amount")
        imageUrl = intent.getStringExtra("expenseImage")

        tvExpenseName1.text = expenseName
        tvExpenseDate1.text = expenseDate
        tvExpenseAmount1.text = "R${expenseAmount}"

//(Iqbal, 2023) This section pulls the image from Firebase so that it can be viewed.
        if (!imageUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(imageUrl)
                .into(imgExpenseImage1)
        } else {
            Toast.makeText(this, "No receipt uploaded for this expense", Toast.LENGTH_SHORT).show()
        }


        btnViewReceipt1.setOnClickListener {
            if (!imageUrl.isNullOrEmpty()) {
                val intent = Intent(Intent.ACTION_VIEW)
                intent.setDataAndType(Uri.parse(imageUrl), "image/*")
                startActivity(intent)
            } else {
                Toast.makeText(this, "No receipt to view", Toast.LENGTH_SHORT).show()
            }
        }

        iBtnBack.setOnClickListener {
            val intent = Intent(this, expense_history::class.java)
            startActivity(intent)
        }
    }
}

/*
REFERENCES
================
Iqbal, A. 2023. Taking Picture from Camera and upload it to Firebase Cloud Storage |Kotlin | Android [online] Available at: https://medium.com/@amnaiqbal.01c/taking-picture-from-camera-and-upload-it-to-firebase-cloud-storage-kotlin-android-66f28ad042eb

 */