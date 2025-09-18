package com.example.buzybee_jess

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import java.time.LocalDate

class goal_create : AppCompatActivity() {

    private lateinit var categorySpinner: Spinner
    private lateinit var timePeriodSpinner: Spinner
    private lateinit var goalAmountEditText: EditText
    private lateinit var addGoalButton: Button
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var toggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_goal_create)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets

        }
        naviagtionBar()


        categorySpinner = findViewById(R.id.spnCategory)
        timePeriodSpinner = findViewById(R.id.spnTimePeriod)
        goalAmountEditText = findViewById(R.id.tbExpense)
        addGoalButton = findViewById(R.id.btnAddGoal)

        val shPref = getSharedPreferences("BeePrefs", MODE_PRIVATE)
        val userId = shPref.getString("userId", "") ?: ""

        // for the time periods, im not sure if theres a way we can raher just read from the db to populate the spinner??
        val timePeriodOptions = listOf("1 Month", "3 Months", "6 Months", "12 Months") //Different options for the goal time period
        val timeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, timePeriodOptions)
        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        val spnTimePeriod = findViewById<Spinner>(R.id.spnTimePeriod)
        spnTimePeriod.adapter = timeAdapter

        val dbRef = Firebase.database.getReference("Categories")
        dbRef.get().addOnSuccessListener { snapshot ->
            val categories = mutableListOf<String>()
            for (categorySnapshot in snapshot.children) {
                val categoryName = categorySnapshot.child("categoryName").getValue(String::class.java)
                val categoryUserId = categorySnapshot.child("userID").getValue(String::class.java)

                if (categoryUserId == userId && categoryName != null) {
                    categories.add(categoryName)
                }
            }

            if (categories.isEmpty()) {
                categories.add("No categories found")
            }

            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
            categorySpinner.adapter = adapter
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to load categories", Toast.LENGTH_SHORT).show()
        }

        addGoalButton.setOnClickListener {
            val selectedCategory = categorySpinner.selectedItem.toString()
            val selectedTimePeriod = timePeriodSpinner.selectedItem.toString()
            val goalAmount = goalAmountEditText.text.toString().toDoubleOrNull()

            if (goalAmount == null || selectedCategory == "No categories found") {
                Toast.makeText(this, "Please enter a valid amount and select a category", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val startDate = LocalDate.now()
            val endDate = when (selectedTimePeriod) {
                "1 Month" -> startDate.plusMonths(1)
                "3 Months" -> startDate.plusMonths(3)
                "6 Months" -> startDate.plusMonths(6)
                "12 Months" -> startDate.plusMonths(12)
                else -> startDate
            }

            val dbGoalsRef = Firebase.database.getReference("Goals")

//Sharma, 2018

            dbGoalsRef.orderByChild("category").equalTo(selectedCategory)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        var goalUpdated = false

                        for (goalSnap in snapshot.children) {
                            //(Puffelen, 2022) Gets the raw data and makes it an object :GOAL (Key, Value)
                            val existingGoal = goalSnap.getValue(Goal::class.java)
                            //Checks if the existing goal
                            if (existingGoal?.id == userId) {
                                // Update Goal Object
                                val updatedGoal = existingGoal.copy(
                                    goalAmount = goalAmount,
                                    startDate = LocalDate.now().toString(),
                                    endDate = endDate.toString()
                                )

                                dbGoalsRef.child(goalSnap.key!!).setValue(updatedGoal)
                                    .addOnCompleteListener {
                                        Toast.makeText(this@goal_create, "Buzy Goal Updated", Toast.LENGTH_SHORT).show()
                                        goalAmountEditText.text.clear()
                                    }
                                    .addOnFailureListener {
                                        Toast.makeText(this@goal_create,"Update failed",Toast.LENGTH_SHORT).show()
                                    }

                                goalUpdated = true
                                break
                            }
                        }
                        if (!goalUpdated) {

                            val goalId = dbGoalsRef.push().key!!

                            val newGoal = Goal(
                                id = userId,
                                category = selectedCategory,
                                goalAmount = goalAmount,
                                startDate = startDate.toString(),
                                endDate = endDate.toString()
                            )

                            dbGoalsRef.child(goalId).setValue(newGoal).addOnCompleteListener {
                                Toast.makeText(this@goal_create, "New Goal Added", Toast.LENGTH_SHORT).show()
                                goalAmountEditText.text.clear()
                            }.addOnFailureListener {
                                Toast.makeText(this@goal_create, "Goal has not been added", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Toast.makeText(this@goal_create, "Database error", Toast.LENGTH_SHORT).show()
                    }
                })

        }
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
    }



//References:
//CodingZest. 4 April 2022. How to Insert Data in Firebase Realtime Database Kotlin | Firebase Realtime Database Tutorial Kotlin/ [video online]. Available at: <https://www.youtube.com/watch?v=miJooBq9iwE&t=465s> [Accessed 23 April 2025]
// Puffelen, F. 2022. How go get both both key and value from firebase database on kotlin. [Online].  Avaliable at: https://stackoverflow.com/questions/74846339/how-go-get-both-both-key-and-value-from-firebase-database-on-kotlin
//Sharma, V. 2018. How can I check if a value exists already in a Firebase data class Android. [Online]. Avaliable at: https://stackoverflow.com/questions/38948905/how-can-i-check-if-a-value-exists-already-in-a-firebase-data-class-android [Accessed 06 June 2025]
// https://stackoverflow.com/questions/76358963/kotlin-how-to-get-the-start-time-of-a-day-and-end-time-of-a-day
//https://www.geeksforgeeks.org/shared-preferences-in-android-with-examples/
