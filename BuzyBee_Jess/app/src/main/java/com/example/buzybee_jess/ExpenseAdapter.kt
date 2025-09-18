package com.example.buzybee_jess

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class ExpenseAdapter (context: Context, expenseList: List<Expense>) : ArrayAdapter<Expense>(context, 0, expenseList) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
    // Get the expense item at the current position
    val expense = getItem(position)

    // Reuse the view if possible, or inflate a new one if not
    val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.expense_items, parent, false)

    // Find the TextViews in the layout
    val expenseName = view.findViewById<TextView>(R.id.tvExpenseName)
    val expenseDate = view.findViewById<TextView>(R.id.tvExpenseDate)
    val expenseAmount = view.findViewById<TextView>(R.id.tvExpenseAmount)

    // Set the data for the current expense
    expenseName.text = expense?.expenseName
    expenseDate.text = expense?.date
    expenseAmount.text = "R ${expense?.amount}"

    // Return the completed view for the current list item
    return view
}
}