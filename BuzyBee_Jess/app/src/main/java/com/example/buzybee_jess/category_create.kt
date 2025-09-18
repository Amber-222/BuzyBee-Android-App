package com.example.buzybee_jess

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView

class category_create : AppCompatActivity() {
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var edtCatName: EditText
    private lateinit var edtBudgetAmount: EditText
    private lateinit var btnCatCreate: Button
    private lateinit var userId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_category_create)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        userId = getSharedPreferences("BeePrefs", MODE_PRIVATE).getString("userId", null).toString()
        edtCatName = findViewById<EditText>(R.id.txtCatName)
        edtBudgetAmount = findViewById<EditText>(R.id.txtBudgetAmount)
        btnCatCreate = findViewById<Button>(R.id.btnCreateCategory)
        naviagtionBar()

        btnCatCreate.setOnClickListener {
            var catName = edtCatName.text
            var budgetAmount = edtBudgetAmount.text
            if (catName.isEmpty() && budgetAmount.isEmpty()) { //if the user didn't enter any details
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_LONG)
                    .show() //display to user to enter details
            } else if (catName.isEmpty()) { //if the name was left blank
                Toast.makeText(this, "Please give your category a name", Toast.LENGTH_LONG)
                    .show() //display to user to enter details
            } else if (budgetAmount.isEmpty()) { //if the goal was left blank
                Toast.makeText(
                    this,
                    "Please give your category a goal to stay under",
                    Toast.LENGTH_LONG
                ).show() //display to user to enter details
            } else { //all details were entered
                addCategory(catName.toString(), budgetAmount.toString().toDoubleOrNull())
            }
        }
    }

    //METHOD TO READ ADD NEW CATEGORY RECORD TO DATABASE (testable)
    //--------------------------------------------------------------------------------------------------------------------
    fun addCategory(catName: String, budgetAmount: Double?): Boolean {
        var success = false

        //access the global database variable to send data through (CodingZest, 2022)
        val dbRef = database.getReference("Categories")

        val addCategory = Category(catName.toString(), budgetAmount.toString().toDouble(), userId) //CATEGORY BELONGS TO LOGGED IN USER WHO MADE IT
        val catID = dbRef.push().key!! //create unique ID for data record (CodingZest, 2022)
        dbRef.child(catID).setValue(addCategory) //link the new category to the generated ID (CodingZest, 2022)
            .addOnCompleteListener{ //(CodingZest, 2022)
                success = true //if the data is pushed to firebase, set success variable to true
                Toast.makeText(this, "New Category Saved", Toast.LENGTH_SHORT).show()
                edtCatName.setText("")
                edtBudgetAmount.setText("")
            }.addOnFailureListener{ //if something goes wrong, print to user it failed (CodingZest, 2022)
                Toast.makeText(this, "Unsuccessful Add", Toast.LENGTH_SHORT).show()
            }

        return success //return whether the category record was added to the database or not
    }

    private fun naviagtionBar(){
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

        //(Foxandroid, 2023 and SmallAcademy, 2021).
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


    //References:
    //CodingZest. 4 April 2022. How to Insert Data in Firebase Realtime Database Kotlin | Firebase Realtime Database Tutorial Kotlin/ [video online]. Available at: <https://www.youtube.com/watch?v=miJooBq9iwE&t=465s> [Accessed 19 April 2025]
    }
