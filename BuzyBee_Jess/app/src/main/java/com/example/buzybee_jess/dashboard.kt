package com.example.buzybee_jess

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import androidx.appcompat.app.ActionBarDrawerToggle
import android.content.Intent
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class dashboard : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var toggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //getting logged in users id from shared prefs
        val userId = getSharedPreferences("BeePrefs", MODE_PRIVATE).getString("userId", null)
        val expenseName = findViewById<TextView>(R.id.tvExpenseName)
        val expenseDate = findViewById<TextView>(R.id.tvExpenseDate)
        val listView = findViewById<ListView>(R.id.listRecentExpenses)


        if (userId != null){
            //firebase reference to the expenses table/node dingetjie
            val dbRef = database.getReference("Expenses")

            dbRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val userExpenses = mutableListOf<Expense>()

                    //getting only the logged in users expenses (by ID)
                    for (expenseSnap in snapshot.children) {
                        val expense = expenseSnap.getValue(Expense::class.java)
                        if (expense?.id == userId) {
                            userExpenses.add(expense)
                        }
                    }

                    //users expenses are sorted by date in descending order
                    //https://kotlinlang.org/docs/lambdas.html#it-implicit-name-of-a-single-parameter
                    userExpenses.sortByDescending { it.date }

                    //displaying the most recent expense in the yellow card, !!need to still make the view button work!!
                    if (userExpenses.isNotEmpty()) {
                        val latest = userExpenses[0]
                        expenseName.text = latest.expenseName
                        expenseDate.text = latest.date


                        //last 3 expenses in the list view
                        val recentExpenses = userExpenses.take(3)
                        val displayList = recentExpenses.map {
                            "${it.expenseName} : ${it.date}"
                        }
                        val adapter = ArrayAdapter(
                            this@dashboard,
                            android.R.layout.simple_list_item_1,
                            displayList
                        )
                        listView.adapter = adapter

                    } else {
                        //when a user has no submitted an expense
                        expenseName.text = "No expenses recorded..."
                        expenseDate.text = ""

                        val noExpenseMessage = listOf("no expenses recorded yet...")
                        val adapter = ArrayAdapter(this@dashboard, android.R.layout.simple_list_item_1, noExpenseMessage)
                        listView.adapter = adapter
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    //error handling in the case of the expenses not loading
                    Toast.makeText(this@dashboard, "Expenses have failed to load", Toast.LENGTH_SHORT).show()
                }
            })
        }

        val pdfButton = findViewById<Button>(R.id.btnGeneratePdf)
        pdfButton.setOnClickListener {
            val sharedPrefs = getSharedPreferences("BeePrefs", MODE_PRIVATE)
            val selectedUserId = sharedPrefs.getString("userId", "") ?: return@setOnClickListener

            val pdfGen = PdfGenerator(this, selectedUserId)
            pdfGen.generatePdf()
        }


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

//Foxandroid, 2023. Navigation Drawer using Kotlin in Android Studio || Slidable Menu with Navigation Drawer || Kotlin. [video online] Available at: https://www.youtube.com/watch?v=FbULaP71hXU
//GeeksForGeeks, 2025. Navigation Drawer in Android. [online] Available at: https://www.geeksforgeeks.org/navigation-drawer-in-android/
//KotlinLang, 2023. Higher-order functions and lambdas. [online] Available at: https://kotlinlang.org/docs/lambdas.html#it-implicit-name-of-a-single-parameter
//SmallAcademy, 2021. Implement Navigation Drawer in Kotlin | Android App Development Tutorial For Beginners. [video online] Available at: https://www.youtube.com/watch?v=l-jdSOUpSIA

