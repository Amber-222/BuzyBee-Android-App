package com.example.buzybee_jess

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.highlight.Highlight
import com.google.android.material.navigation.NavigationView
import com.google.firebase.database.*
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import java.util.Calendar
import kotlin.collections.mutableListOf

lateinit var pieChart: PieChart

class category_management : AppCompatActivity() {
    val catList = mutableListOf<Category>() //create a list to store all categories
    val catCount = mutableMapOf<String, Int>() //list containing the category name and percentage
    val catTotals = mutableMapOf<String, Double>() //total amount spent per individual category

    private lateinit var db: DatabaseReference //connects to firebase

    //Navigation
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var catListView: ListView
    private lateinit var userId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_category_management)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        userId = getSharedPreferences("BeePrefs", MODE_PRIVATE).getString("userId", null).toString()

        val toolbar = findViewById<Toolbar>(R.id.toolbar) //connect to the tool bar box on the screen
        setSupportActionBar(toolbar)

        catListView = findViewById<ListView>(R.id.lstSummary) //connect to list on the screen

        pieChart = findViewById(R.id.pieChart) //connect to the visual pie chart (TechnoFolk, 2020)
        if (userId != null) {
            getAllCategories { //extract all categories from the db
                getAllExpenses(userId) { catTotals ->
                    Log.d("CATEGORIES", "Loaded category totals: $catTotals")
                }
            }
        }

        val btnCreate = findViewById<Button>(R.id.btnCreate)
        btnCreate.setOnClickListener {
            val intent = Intent(this, category_create::class.java)
            startActivity(intent)
        }

        //Navigation bar
        naviagtionBar()
    }

    //Navigation Bar Code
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

        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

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

    //METHOD TO READ ALL CATEGORY ENTRIES FROM DATABASE (testable)
    //--------------------------------------------------------------------------------------------------------------------
    fun getAllCategories(onComplete: () -> Unit): List<Category> {
        val dbRef = database.getReference("Categories") //connect to catgeories section of db (CodingZest, 2022)

        dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) { //(CodingZest, 2022)
                catList.clear()
                catCount.clear()
                catTotals.clear()
                for (catSnapshot in snapshot.children) { //look within categories section for individual entries (CodingZest, 2022)
                    var category = catSnapshot.getValue(Category::class.java) //extract the individual names (CodingZest, 2022)
                    if (category != null && category.userID == userId) {
                        catList.add(category)
                        var categoryName = category.categoryName
                        catCount.put(categoryName.toString(), 0) //every category count will start at 0
                        catTotals.put(categoryName.toString(), 0.0) //every category total will start at 0 too
                    }
                }
                Log.d("FIREBASE", "Categories: $catList") //DEBUG PURPOSES
                //Toast.makeText(this@category_management, "List of Cateogries extracted", Toast.LENGTH_SHORT).show()
                onComplete()
            }

            override fun onCancelled(error: DatabaseError) { //(CodingZest, 2022)
                Log.d("CATEGORIES", "Failed to load categories from db: ${error.message}")
                Toast.makeText(this@category_management, "Unsuccessful load of categories", Toast.LENGTH_SHORT).show()
            }
        })
        return catList //returns a completed list of all categories within the db
    }

    //METHOD TO READ ALL EXPENSE ENTRIES FROM DATABASE OF LOGGED IN USER (testable)
    //--------------------------------------------------------------------------------------------------------------------
    fun getAllExpenses(userId: String, onComplete: (Map<String, Double>) -> Unit) {
        val expenseRef = FirebaseDatabase.getInstance().getReference("Expenses") //connect tot eh expenses section of the db (CodingZest, 2022)
        expenseRef.addListenerForSingleValueEvent(object : ValueEventListener
        {
            override fun onDataChange(snapshot: DataSnapshot) //(CodingZest, 2022)
            {
                var totalExpenses = 0 //keeps track of how many expenses there are in db
                val categoryNames = catList.map { it.categoryName } //extract all the names of categories in list
                for (expenseSnap in snapshot.children) //within the expenses section fo the db (CodingZest, 2022)
                {
                    val expense = expenseSnap.getValue(Expense::class.java)
                    if (expense?.id == userId) //if the expense belongs to the logged in user
                    {
                        val category = expense.categoryName //extract the catgeory naem that expense is linked to
                        val amount = expense.amount.toDoubleOrNull() //extract the monetary amount spent on the category

                        if (!category.isEmpty() && amount != null && categoryNames.contains(category)) { //if an expense belongs to a category and the category is in the list of all categories
                            catCount[category] = catCount[category]!! + 1 //increment nr of expenses linked to that category
                            catTotals[category] = catTotals[category]!! + amount //tally up all the totals under this category
                            totalExpenses++ //increment total nr of expenses logged in db
                        }
                    }
                }
                updatePieChart(totalExpenses)
                populateTable(catTotals, "", "")
                onComplete(catTotals)
            }

            override fun onCancelled(error: DatabaseError) { //(CodingZest, 2022)
                Log.d("EXPENSES", "Failed to load expnses from db: ${error.message}")
                Toast.makeText(this@category_management, "Unsuccessful load of expenses", Toast.LENGTH_SHORT).show()
            }
        })
        //return catTotals //return a list of the totals of each individual category
    }

    //METHOD TO BUILD PIE CHART
    //--------------------------------------------------------------------------------------------------------------------
    fun updatePieChart(total: Int) { //takes in the total amount of expenses logged in db
        val pieEntries = ArrayList<PieEntry>() //kotlin list of pie entries (TechnoFolk, 2020)
        val categoryNames = catList.map { it.categoryName } //extract all the names of categories in list
        for ((category, count) in catCount) { //for each category and its total appearances across expenses
            if (categoryNames.contains(category)) { //if the category appears in the overall list
                val percentage = (count.toFloat() / total.toFloat()) * 100 //calculate its percentage
                pieEntries.add(PieEntry(percentage, category)) //add it as a segment to the pie chart (TechnoFolk, 2020)
            }
        }

        val colors =
            listOf( //create a list of colors specific to Buzy Bee's theme (TechnoFolk, 2020)
                Color.parseColor("#CFE4F7"), //pale blue
                Color.parseColor("#7AB8DA"), //light blue
                Color.parseColor("#147AD6"), //bright blue
                Color.parseColor("#004A99"), //navy blue
                Color.parseColor("#9DCFFF"),  //bright light blue
                Color.parseColor("#FFE27A"), //pale yellow
                Color.parseColor("#F2D16B"), //gold
                Color.parseColor("#D69200"), //rich gold
                Color.parseColor("#B3A369"), //mustard
                Color.parseColor("#FFD100")  //bright yellow
            )

        val legend = pieChart.legend //connect to the label section under the pie chart (TechnoFolk, 2020)
        legend.textColor = Color.BLACK //change labels under pie chart to black (TechnoFolk, 2020)
        legend.isEnabled = true
        legend.isWordWrapEnabled = true
        legend.verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
        legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
        legend.orientation = Legend.LegendOrientation.HORIZONTAL
        legend.setDrawInside(false)
        legend.yEntrySpace = 10f
        legend.xEntrySpace = 10f
        legend.textSize = 14f

        val dataSet = PieDataSet(pieEntries, "") //sets the data to the entries list created on top (TechnoFolk, 2020)
        dataSet.valueTextColor = Color.BLACK //text displays in black (TechnoFolk, 2020)
        dataSet.valueTextSize = 14f //(TechnoFolk, 2020)
        dataSet.colors = colors.shuffled().take(pieEntries.size) //adopt the color list above (TechnoFolk, 2020)
        val pieData = PieData(dataSet)
        pieChart.data = pieData //connect to the data (TechnoFolk, 2020)
        pieChart.setUsePercentValues(true) //percentages are enabled in the pie chart (TechnoFolk, 2020)
        pieChart.description.isEnabled = false
        pieChart.isDrawHoleEnabled = false //remove centre circle (TechnoFolk, 2020)
        pieChart.setEntryLabelColor(Color.TRANSPARENT) //labels are in black (TechnoFolk, 2020)
        pieChart.setEntryLabelTextSize(12f)
        pieChart.invalidate() //pie chart changes dynamically (TechnoFolk, 2020)
    }

    //METHOD TO DISPLAY ALL CATEGORY SUMS
    //--------------------------------------------------------------------------------------------------------------------
    fun populateTable(catTotals: Map<String, Double>, heading: String, dates: String) {
        //CHANGE HEADING OF TABLE DEPENDING ON SEARCH FILTERS
        val txtHeading = findViewById<TextView>(R.id.tvSummary)
        txtHeading.text = ""
        var title = ""
        if (heading == "" && dates == "") { //if no filters are applied
            title = "Summary"
        } else if (heading == "") { //if no category filter is chosen
            title = "Summary \n${dates}"
        } else {
            title = "Summary for ${heading} \n${dates}" //make heading more descriptive depending on filters
        }

        txtHeading.text = title

        val expenseDetails = mutableListOf<String>() //list to store details for the list veiw
        for ((category, total) in catTotals) { //read all the categories and totals from the map
            if (total != 0.00) {
                val item = "$category: R%.2f".format(total) //format to currency
                expenseDetails.add(item) //track all the details
            }
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, expenseDetails)
        catListView.adapter = adapter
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
                searchPopUp(userId)
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    //METHOD TO POP UP SEARCH FILTERS
    fun searchPopUp(userId: String) {
        val popUp = layoutInflater.inflate(
            R.layout.activity_category_filters,
            null
        ) //connect to the search pop up screen
        //connect to all the components to get access to user inputs
        val spinner = popUp.findViewById<Spinner>(R.id.spnCategories)
        val startDate = popUp.findViewById<EditText>(R.id.edtStartDate)
        val endDate = popUp.findViewById<EditText>(R.id.edtEndDate)
        val btnSearch = popUp.findViewById<Button>(R.id.btnSearch)

        //pull list of categories into the spinner
        val allOption = Category("-- All Categories --") //add option for users to remove category filter
        val categoryOptions = mutableListOf<Category>(allOption)
        categoryOptions.addAll(catList)

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categoryOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter //add the list to the spinner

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
            val selectedCategory = spinner.selectedItem as Category
            val start = startDate.text.toString()
            val end = endDate.text.toString()
            dialog.dismiss()

            getSpecificExpenses(selectedCategory, start, end)
        }
        dialog.show()
    }

    //METHOD TO EXTRACT SPECIFIC EXPENSES BASED ON THE DATE AND CATEGORY (testable)
    fun getSpecificExpenses(category: Category, startDate: String, endDate: String): Map<String, Double> {
        val individualExpenses =
            mutableMapOf<String, Double>() //to store individual expenses under a specific category
        val expenseRef = FirebaseDatabase.getInstance().getReference("Expenses")
        expenseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val specificTotals = mutableMapOf<String, Double>() //for monetary totals
                val specificCounts = mutableMapOf<String, Int>() //for nr of appearances
                var totalExpenses = 0
                var catTotal = 0.0

                for (expenseSnap in snapshot.children) {
                    if (startDate == "" || endDate == "") {//if either of the date filters was left blank
                        Toast.makeText(this@category_management, "Please select a date range to look for", Toast.LENGTH_SHORT).show()
                        break
                    }
                    val expense = expenseSnap.getValue(Expense::class.java)
                    if (expense?.id == userId) //if the expense belongs to the logged in user
                    {
                        val date = expense.date
                        val catName = expense.categoryName
                        val amount = expense.amount.toDoubleOrNull() ?: 0.0
                        val expName = expense.expenseName

                        if (category.categoryName == "-- All Categories --" && date >= startDate && date <= endDate) { //all categories between specific dates
                            specificCounts[catName] = (specificCounts[catName] ?: 0) + 1
                            specificTotals[catName] = (specificTotals[catName] ?: 0.0) + amount
                            totalExpenses++
                        } else if (catName == category.categoryName && date >= startDate && date <= endDate) { //specific chosen category
                            individualExpenses.put(
                                expName,
                                amount
                            ) //track individual expenses under this
                            specificTotals[catName] = (specificTotals[catName] ?: 0.0) + amount
                            catTotal =
                                catTotal + amount //track the overall total for the specific category across all its expenses
                            totalExpenses++
                        }
                    }
                }
                val heading: String
                if (category.categoryName == "-- All Categories --") {
                    heading = ""
                } else {
                    heading = "${category} (" + "R%.2f".format(catTotal) + ")"
                }
                val dates = "${startDate} to ${endDate}"

                var x: Int = 0
                var selectedCat: Int =
                    -1  //keep index of where that category is stored and placed in pie chart
                for (names in catList) {
                    if (names.equals(category)) { //if the category names match at this index
                        selectedCat = x //store the index at which it is found
                    }
                    x++ //otherwise keep looking for the category in the list
                }

                if (selectedCat != -1) { //if the category has an index
                    val highlight = Highlight(
                        selectedCat.toFloat(),
                        0f,
                        0
                    ) //connect to the segment that belongs tp that category
                    pieChart.highlightValue(highlight) //pass through tot he actual pie chart
                    populateTable(individualExpenses, heading, dates) //pass through the specific heading requirements and individual expenses
                } else {
                    pieChart.highlightValues(null) //unselect the pie chart slices
                    populateTable(specificTotals, heading, dates) //pass through the specific heading requirements and individual expenses
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@category_management,
                    "Error extracting all expenses",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
        return individualExpenses
    }

    override fun onResume() {
        super.onResume()
        if (userId != null) {
            getAllCategories { //extract all categories from the db
                getAllExpenses(userId) { catTotals ->
                    Log.d("CATEGORIES", "Loaded category totals: $catTotals")
                }
            }
        }
    }
    //References:
    //CodingZest. 4 April 2022. How to Insert Data in Firebase Realtime Database Kotlin | Firebase Realtime Database Tutorial Kotlin/ [video online]. Available at: <https://www.youtube.com/watch?v=miJooBq9iwE&t=465s> [Accessed 19 April 2025]
    //StackOverflow. 27 March 2023. Two issues with DatePickerDialog (Android/Kotlin). [Online]. Available at: <https://stackoverflow.com/questions/75853428/two-issues-with-datepickerdialog-android-kotlin> [Accessed 23 April 2025]
    //TechnoFolk. 1 December 2020. How to Implement Pie Chart in Android | Deep Dive into Pie Chart | Android | Kotlin | TechnoFolk. [video online]. Available at: <https://www.youtube.com/watch?v=-afwCc4qMl4> [Accessed 10 April 2025]
}