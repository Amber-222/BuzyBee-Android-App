package com.example.buzybee_jess

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.GridLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.*

class expense_history : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var db: DatabaseReference

    //https://developer.android.com/training/data-storage/shared-preferences
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var expenseName: TextView
    private lateinit var expenseDate: TextView
    private lateinit var listView: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_expense_history)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        naviagtionBar()




        listView = findViewById<ListView>(R.id.lvExpenseMainScreen)

        val userId = getSharedPreferences("BeePrefs", MODE_PRIVATE).getString("userId", null)


        if (userId != null) {

            db = FirebaseDatabase.getInstance().reference.child("Expenses")
            pullExpensefromDatabase(userId)
        } else {
            Toast.makeText(this, "User ID not found", Toast.LENGTH_SHORT).show()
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

    //This method will fetch the data and display it
    private fun pullExpensefromDatabase(userId: String) {

        db.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val userExpenses = mutableListOf<Expense>()

                    //getting only the logged in users expenses (by ID)
                    for (expenseSnap in snapshot.children){
                        val expense = expenseSnap.getValue(Expense::class.java)
                        if (expense?.id == userId) {
                            userExpenses.add(expense)
                        }
                    }

                    userExpenses.sortByDescending { it.date }

                    //https://www.geeksforgeeks.org/arrayadapter-in-android-with-example/
                    //https://guides.codepath.com/android/Using-an-ArrayAdapter-with-ListView
                    val adapter = ExpenseAdapter(this@expense_history, userExpenses)
                    listView.adapter = adapter

                    listView.setOnItemClickListener { parent, view, position, id ->
                        val selectedExpense = userExpenses[position]

                        val intent = Intent(this@expense_history, expense_details::class.java)
                        intent.putExtra("expenseName", selectedExpense.expenseName)
                        intent.putExtra("amount", selectedExpense.amount)
                        intent.putExtra("date", selectedExpense.date)
                        intent.putExtra("expenseImage", selectedExpense.imageUrl)
                        startActivity(intent)
                    }

                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@expense_history,
                        "Failed to load expenses",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })


    }
}


