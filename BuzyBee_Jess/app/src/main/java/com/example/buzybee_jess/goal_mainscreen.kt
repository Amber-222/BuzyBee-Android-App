package com.example.buzybee_jess

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.drawerlayout.widget.DrawerLayout
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.navigation.NavigationView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Calendar

class goal_mainscreen : AppCompatActivity() {

    private lateinit var rootNode: FirebaseDatabase
    private lateinit var listGoals: ListView
    private lateinit var dbRef: DatabaseReference
    private lateinit var btnNewGoal: Button
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var barGraph: BarChart
    private lateinit var userId: String
    var goalDetails = mutableMapOf<String, Double>() //array to store goal amount and category name
    val dateFormat = SimpleDateFormat("yyyy-MM-dd")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_goal_mainscreen)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        naviagtionBar()

        listGoals = findViewById(R.id.listGoals)
        btnNewGoal = findViewById(R.id.btnGoalAdding)

        //accessing the sharedPreferences to get the userId
        val shPref = getSharedPreferences("BeePrefs", MODE_PRIVATE)
        //getting userid which was stored when the user logged in
        userId = shPref.getString("userId", "") ?:""

        rootNode = FirebaseDatabase.getInstance()
        dbRef = rootNode.getReference("Goals")

        getAllGoals() {
            updateBarChart()
        } //populate listviews with goals from db

        //make bar graph display goals for past month when no filter applied
        val calendar = Calendar.getInstance()
        val endDate = dateFormat.format(calendar.time) //get today's date
        calendar.add(Calendar.DAY_OF_YEAR, -30)
        val startDate = dateFormat.format(calendar.time) //get 30 days ago's date to form a range

        getSpecificGoals(startDate, endDate) {
            updateBarChart()
        }

        val btnNewGoal = findViewById<Button>(R.id.btnGoalAdding)

        btnNewGoal.setOnClickListener {
            val intent = Intent(this, goal_create::class.java)
            startActivity(intent)
        }
    }

    //METHOD TO EXTRACT ALL GOALS FROM THE DB
    fun getAllGoals(onComplete: () -> Unit) {
        val list = ArrayList<Goal>()
        val adapter = GoalAdapter(this, list)
        listGoals.adapter = adapter

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                list.clear()
                goalDetails.clear() //reset the list
                for (snapshot1 in snapshot.children) {
                    val goal = snapshot1.getValue(Goal::class.java)
                    val calendar = Calendar.getInstance()
                    val today = dateFormat.format(calendar.time) //get today's date
                    calendar.add(Calendar.DAY_OF_YEAR, -30)
                    val lastMonth = dateFormat.format(calendar.time) //get 30 days ago's date to form a range

                    if (goal?.id == userId && goal.endDate >= lastMonth && goal.endDate <= today) {
                        list.add(goal)

                        goalDetails.put(goal.category, goal.goalAmount) //repopulate the details of all active goals in the bar graphs list too
                    }
                }
                adapter.notifyDataSetChanged()

                if (list.isEmpty()) {
                    Toast.makeText(this@goal_mainscreen, "No goal data to show here", Toast.LENGTH_SHORT).show()
                }
                onComplete()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@goal_mainscreen, "Failed to load goals", Toast.LENGTH_SHORT).show()
            }
        })
    }

    //INFLATE THE MENU FOR SEARCH OPTIONS
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.search_menu, menu)
        return true
    }

    //CONNECT TO SEARCH BOX ON SCREEN
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.catSearch -> {
                goalSearchPopUp()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    //METHOD TO POP UP SEARCH BOX FOR FILTERS
    fun goalSearchPopUp() {
        val popUp = layoutInflater.inflate(
            R.layout.activity_goal_filter,
            null
        ) //connect to the search pop up screen
        //connect to all the components to get access to user inputs
        val startDate = popUp.findViewById<EditText>(R.id.edtStartDate)
        val endDate = popUp.findViewById<EditText>(R.id.edtEndDate)
        val btnSearch = popUp.findViewById<Button>(R.id.btnSearch)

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

        startDate.setOnClickListener { dateSetListener(startDate) }
        endDate.setOnClickListener { dateSetListener(endDate) }

        val dialog =
            AlertDialog.Builder(this).setTitle("Search Options").setView(popUp).create()

        btnSearch.setOnClickListener {
            val start = startDate.text.toString()
            val end = endDate.text.toString()
            dialog.dismiss()

            getSpecificGoals(start, end) {
                updateBarChart()
            }
        }
        dialog.show()
    }

    //METHOD TO FILTER THE GOALS BY DATE
    fun getSpecificGoals(startDate: String, endDate: String, onComplete: () -> Unit){
        goalDetails.clear() //clear the list before pulling new date ranges from the db

        val list = ArrayList<Goal>()
        val adapter = GoalAdapter(this, list)
        listGoals.adapter = adapter

        val goalRef = FirebaseDatabase.getInstance().getReference("Goals") //connect to the goals node in the db
        goalRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                //Log.d("Goals", "Record count: ${snapshot.childrenCount}") //debugging
                //Log.d("Goals", "Snapshot: ${snapshot.value}") //debugging
                list.clear()
                goalDetails.clear()
                for (goalSnap in snapshot.children) {
                    if (startDate == "" || endDate == "") {//if either of the date filters was left blank
                        Toast.makeText(
                            this@goal_mainscreen, "Please select a date range to look for", Toast.LENGTH_SHORT).show()
                        break
                    }
                    val goal = goalSnap.getValue(Goal::class.java)
                    Log.d("Goals", "Goal: ${goal.toString()}") //debugging
                    if (goal != null && goal.id == userId) { //if the goal belongs to the logged in user
                        val date = goal.endDate
                        val catName = goal.category
                        val amount = goal.goalAmount

                        if (date >= startDate && date <= endDate) { //all goals between specific dates entered
                            goalDetails.put(catName, amount) //store the goal's category and amount
                            list.add(goal)
                        }
                    }
                }

                if (goalDetails.isEmpty()) { //if no records match the filters
                    barGraph.isVisible = false //hide the bar graph until a new filter returns data
                    Toast.makeText(this@goal_mainscreen, "No goals found for this date range", Toast.LENGTH_SHORT).show()
                }
                else if (goalDetails.isNotEmpty()) {
                    barGraph.isVisible = true //show the bar graph
                }
                adapter.notifyDataSetChanged()
                onComplete()
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@goal_mainscreen, "Error extracting all goals", Toast.LENGTH_SHORT).show()
            }
        })
    }

    //METHOD TO SET UP THE BAR GRAPH
    fun updateBarChart() {
        val barChartEntries = mutableListOf<BarEntry>() //(Tukadiya, 2020)
        val chartLabels = mutableListOf<String>() //(Tukadiya, 2020)

        var x = 0

        for ((category, amount) in goalDetails) { //add bar chart details
            barChartEntries.add(BarEntry(x.toFloat(), amount.toFloat()))
            chartLabels.add(category)
            x++
        }

        val colors = listOf(
            Color.parseColor("#CFE4F7"), Color.parseColor("#7AB8DA"), Color.parseColor("#147AD6"),
            Color.parseColor("#004A99"), Color.parseColor("#9DCFFF"), Color.parseColor("#FFE27A"),
            Color.parseColor("#F2D16B"), Color.parseColor("#D69200"), Color.parseColor("#B3A369"),
            Color.parseColor("#FFD100")
        )

        val dataSet = BarDataSet(barChartEntries, "Goals")
        dataSet.colors = colors.shuffled().take(barChartEntries.size)
        dataSet.valueTextColor = Color.BLACK
        dataSet.valueTextSize = 14f
        val barData = BarData(dataSet)
        barData.barWidth = 0.9f

        barGraph = findViewById<BarChart>(R.id.goalGraph)
        barGraph.data = barData
        barGraph.setFitBars(true)
        barGraph.description.isEnabled = false

        barGraph.xAxis.apply {
            valueFormatter = IndexAxisValueFormatter(chartLabels)
            granularity = 1f
            setDrawLabels(true)
            position = XAxis.XAxisPosition.BOTTOM
        }

        val legend = barGraph.legend
        legend.isEnabled = true
        legend.textColor = Color.BLACK
        legend.textSize = 14f
        legend.verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
        legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
        legend.orientation = Legend.LegendOrientation.HORIZONTAL
        legend.setDrawInside(false)
        legend.isWordWrapEnabled = true
        legend.yEntrySpace = 10f
        legend.xEntrySpace = 10f

        barGraph.description.isEnabled = false
        barGraph.axisRight.isEnabled = false
        barGraph.setFitBars(true)
        barGraph.invalidate()
    }

    override fun onResume() {
        super.onResume()

        if (userId.isEmpty()) {
            userId = getSharedPreferences("BeePrefs", MODE_PRIVATE).getString("userId", "") ?: ""
        }
        else if (userId.isNotEmpty()) {
            getAllGoals() { //extract all goals from the db for the list view
                updateBarChart()
            }
        }
    }

    //Navigation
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
//Miamsa, M. 3 June 2022. (Kotlin) Implementing a Barchart and Piechart using MPAndroidChart. [Online]. Available at: <https://malcolmmaima.medium.com/kotlin-implementing-a-barchart-and-piechart-using-mpandroidchart-8c7643c4ba75> [Accessed 5 June 2025]
//StackOverflow. 27 March 2023. Two issues with DatePickerDialog (Android/Kotlin). [Online]. Available at: <https://stackoverflow.com/questions/75853428/two-issues-with-datepickerdialog-android-kotlin> [Accessed 23 April 2025]
//Tukadiya, R. 22 January 2020. Displaying a BarChart using mpandroidchart with kotlin. [Online]. Available at: <https://stackoverflow.com/questions/59854223/displaying-a-barchart-using-mpandroidchart-with-kotlin> [Accessed 22 April 2025]
//https://www.geeksforgeeks.org/shared-preferences-in-android-with-examples/