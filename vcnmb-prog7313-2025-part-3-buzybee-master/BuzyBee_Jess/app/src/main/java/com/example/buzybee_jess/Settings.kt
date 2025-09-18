package com.example.buzybee_jess

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class Settings : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var toggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvName = findViewById<TextView>(R.id.tvName2)
        val tvSurname = findViewById<TextView>(R.id.tvSurname)

        //Get logged-in user ID from SharedPrefs
        val shPref = getSharedPreferences("BeePrefs", MODE_PRIVATE)
        val userId = shPref.getString("userId", null)

        if (userId != null) {
            val dbRef = FirebaseDatabase.getInstance().getReference("Users")
            dbRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (userSnap in snapshot.children) {
                        val user = userSnap.getValue(User::class.java)
                        if (user?.id == userId) {
                            tvName.text =  user.name
                            tvSurname.text = user.surname
                            break
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {

                }
            })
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

            val btnDarkTime = findViewById<Button>(R.id.btnDarkMode)

            btnDarkTime.setOnClickListener {
                Toast.makeText(this,"Coming Soon to Buzy Bee!", Toast.LENGTH_SHORT).show()
            }

            //variable for reset password button
            val btnResetPassword = findViewById<Button>(R.id.btnGoalAdding)
            btnResetPassword.setOnClickListener {
                val intent = Intent(this, resetpassword_main::class.java)
                startActivity(intent)
            }

            val btnLogOut = findViewById<Button>(R.id.btnLogOut)
            btnLogOut.setOnClickListener {
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()

            }

        }

    }

