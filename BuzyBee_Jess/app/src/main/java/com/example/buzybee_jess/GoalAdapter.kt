package com.example.buzybee_jess

import android.content.Context
import android.media.Image
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

class GoalAdapter(context: Context, goalList: List<Goal>) : ArrayAdapter<Goal>(context, 0, goalList) {

    private val dbRef = Firebase.database.getReference("Expenses")

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val goal = getItem(position)

        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.goal_items, parent, false)

        val category = view.findViewById<TextView>(R.id.tvGoalCategory)
        val limit = view.findViewById<TextView>(R.id.tvGoalLimit)
        val endDate = view.findViewById<TextView>(R.id.tvGoalEndDate)
        val progressBarGoal = view.findViewById<ProgressBar>(R.id.progressBarGoal)
        val tvProgress = view.findViewById<TextView>(R.id.tvGoalProgress)
        val tvLimitExceeded = view.findViewById<TextView>(R.id.tvLimitExceeded)
        val imageLimitedExceeded = view.findViewById<ImageView>(R.id.imageLimitedExceeded)

        category.text = goal?.category
        limit.text = "Limit: R${goal?.goalAmount}"
        endDate.text = "Ends: ${goal?.endDate}"


        val shPref = context.getSharedPreferences("BeePrefs", Context.MODE_PRIVATE)
        val userId = shPref.getString("userId", "") ?: ""

        dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var totalSpent =
                    0.0 //made it a double incase you add cents as we aere working with money

                for (expenseSnap in snapshot.children) {
                    val expense = expenseSnap.getValue(Expense::class.java)
                    if (expense != null && expense.categoryName == goal?.category && expense.id == userId) { //expense added gets added to the goal based on category
                        totalSpent += expense.amount.toDoubleOrNull() ?: 0.0
                    }
                }

                val percentComplete = (totalSpent / (goal?.goalAmount
                    ?: 1.0)) * 100 //percentage of the goal completed
                val progressPercent = if (totalSpent > (goal?.goalAmount ?: 0.0)) {
                    100.0 // Cap the progress bar at 100%
                } else {
                    percentComplete
                }
                //progress bar will stay at 100 if user overspends (this is where i want to not show that the user overspent)

                progressBarGoal.progress = progressPercent.toInt()
                tvProgress.text = if (totalSpent > (goal?.goalAmount ?: 0.0)) {
                    "Progress: Goal Reached!"
                } else {
                    "Progress: R%.2f / R%.2f".format(totalSpent, goal?.goalAmount)
                }
                //(kotlang, 2020) //this is where that change will be needed NB!!!!

                //Simple if statement to allow the user to see if the exceeded their expense limit or not - comes Mysticker Acivity by the progress bar
                if (totalSpent == 0.0) { //First Goal
                    //(Om Prakash Sharma, 2019) Visibility of the images
                    tvLimitExceeded.visibility = View.GONE
                    imageLimitedExceeded.visibility = View.VISIBLE
                    imageLimitedExceeded.setImageResource(R.drawable.baby_bee)

                } else if (totalSpent == (goal?.goalAmount ?: 1.0)) { //COmplete Goal
                    tvLimitExceeded.visibility = View.GONE
                    imageLimitedExceeded.visibility = View.VISIBLE
                    imageLimitedExceeded.setImageResource(R.drawable.queen_be)

                } else if (totalSpent > (goal?.goalAmount ?: 0.0)) { //Exceeded Goal
                    tvLimitExceeded.visibility = View.VISIBLE
                    imageLimitedExceeded.visibility = View.VISIBLE
                    imageLimitedExceeded.setImageResource(R.drawable.stop_bee)

                } else if ((totalSpent / (goal?.goalAmount ?: 1.0)) >= 0.5) { //Reached 50% of Goal
                    tvLimitExceeded.visibility = View.GONE
                    imageLimitedExceeded.visibility = View.VISIBLE
                    imageLimitedExceeded.setImageResource(R.drawable.fighter_bee)

                } else if ((totalSpent / (goal?.goalAmount ?: 1.0)) >= 0.1) { //Reached 10% of Goal
                    tvLimitExceeded.visibility = View.GONE
                    imageLimitedExceeded.visibility = View.VISIBLE
                    imageLimitedExceeded.setImageResource(R.drawable.worker_bee)

                } else {
                    tvLimitExceeded.visibility = View.GONE
                    imageLimitedExceeded.visibility = View.GONE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Error loading progress", Toast.LENGTH_SHORT).show()
            }
        })

        return view
    }
}

/*References
// https://discuss.kotlinlang.org/t/format-a-double-to-fixed-decimal-length/20074
//https://www.geeksforgeeks.org/progressbar-in-kotlin/
Om Prakash Sharma, 2019. How to set visibility in Kotlin? [Online]. Available at: https://stackoverflow.com/questions/49402001/how-to-set-visibility-in-kotlin [Accessed 6 June 2025]
Sharma, B. 2013. How to change ImageView source in android. [Online]. Available at: https://stackoverflow.com/questions/19535571/how-to-change-imageview-source-in-android [Accessed 6 June 2025]

 */