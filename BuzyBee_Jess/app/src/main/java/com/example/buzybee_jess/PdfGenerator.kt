package com.example.buzybee_jess

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.util.Log
import android.widget.Toast
import com.google.firebase.database.*
import java.io.File
import java.io.FileOutputStream

class PdfGenerator(private val context: Context, private val userId: String) {

    private val database = FirebaseDatabase.getInstance()

    fun generatePdf() {
        val userRef = database.getReference("Users") //gets users info from db
        val expenseRef = database.getReference("Expenses") //gets expense data from db
        val goalsRef = database.getReference("Goals") //gets goals data from db

        userRef.get().addOnSuccessListener { snapshot ->
            val user = snapshot.children
                .mapNotNull { it.getValue(User::class.java) }
                .firstOrNull { it.id == userId } //fetching logged in users info

            if (user != null) {
                //Fetch all expenses and filter those that belong to the user
                expenseRef.get().addOnSuccessListener { expenseSnapshot ->
                    val expenses = expenseSnapshot.children
                        .mapNotNull { it.getValue(Expense::class.java) }
                        .filter { it.id == userId } //gets all expenses then filters by userId

                    //Fetch all goals and filter those that belong to the user
                    goalsRef.get().addOnSuccessListener { goalsSnapshot ->
                        val goals = goalsSnapshot.children
                            .mapNotNull { it.getValue(Goal::class.java) }
                            .filter { it.id == userId }

                        //Now create the PDF with the gathered data
                        createPdf(user, expenses, goals)
                    }.addOnFailureListener { e ->
                        Toast.makeText(context, "Failed to fetch goals: ${e.message}", Toast.LENGTH_SHORT).show()
                        Log.e("PdfGenerator", "Failed to fetch goals", e) //error checking
                    }

                }.addOnFailureListener { e ->
                    Toast.makeText(context, "Failed to fetch expenses: ${e.message}", Toast.LENGTH_SHORT).show()
                    Log.e("PdfGenerator", "Failed to fetch expenses", e) //error checking
                }

            } else {
                Toast.makeText(context, "User not found", Toast.LENGTH_SHORT).show()
                Log.e("PdfGenerator", "User not found for ID: $userId") //error checking
            }

        }.addOnFailureListener { e ->
            Toast.makeText(context, "Failed to fetch user: ${e.message}", Toast.LENGTH_SHORT).show()
            Log.e("PdfGenerator", "Failed to fetch user", e) //error checking
        }
    }


    private fun createPdf(user: User?, expenses: List<Expense>, goals: List<Goal>) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(600, 800, 1).create() //(developer.android, 2025)
        val page = document.startPage(pageInfo)

        val canvas: Canvas = page.canvas
        val paintHead = Paint().apply { textSize = 20f; color = android.graphics.Color.DKGRAY; isFakeBoldText = true; android.graphics.Paint.Align.CENTER }
        val paint = Paint().apply { textSize = 15f }


        var y = 50 //y axis measurement of where pdf starts

        canvas.drawText("BuzyBee User Report", 220f, y.toFloat(), paintHead)
        y += 30 //30 units down from the start

        if (user != null) {
            canvas.drawText("Name: ${user.name} ${user.surname}", 40f, y.toFloat(), paint)
            y += 20 //20 units down
            canvas.drawText("Cell Number: ${user.cellNumber}", 40f, y.toFloat(), paint)
            y += 30 //30 units down
        } else {
            Log.e("PdfGenerator", "User data is null, cannot print to PDF") //error handling

        } //(GeeksForGeeks, 2025).


        canvas.drawText("Expenses:", 40f, y.toFloat(), paintHead)
        y += 20 //20 units down
        if (expenses.isEmpty()) {
            canvas.drawText("No expenses found.", 60f, y.toFloat(), paint)
            y += 20 //20 units down
        } else {
            for (expense in expenses) {
                canvas.drawText("- ${expense.expenseName}: R${expense.amount} [${expense.date} in ${expense.categoryName}]", 60f, y.toFloat(), paint)
                y += 20 //20 units down
                if (y > 800) break
            }
        } //(GeeksForGeeks, 2025).

        y += 20 //20 units down
        canvas.drawText("Goals:", 40f, y.toFloat(), paintHead)
        y += 20 //20 units down
        if (goals.isEmpty()) {
            canvas.drawText("No goals found.", 60f, y.toFloat(), paint)
        } else {
            for (goal in goals) {
                canvas.drawText("- ${goal.category}: R${goal.goalAmount} (${goal.startDate} to ${goal.endDate})", 60f, y.toFloat(), paint)
                y += 20 //20 units down
                if (y > 800) break //stops adding when text gets to bottom of page
            }
        } //(GeeksForGeeks, 2025).

        document.finishPage(page)

        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, "BuzyBee_Report_$userId.pdf") //names the pdf with the users id

        try {
            document.writeTo(FileOutputStream(file))
            Toast.makeText(context, "PDF saved to your downloads", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error saving PDF: ${e.message}", Toast.LENGTH_SHORT).show() //error checking
        }

        document.close()
    }
}
//References
//https://www.geeksforgeeks.org/generate-pdf-file-in-android-using-kotlin/
//https://developer.android.com/reference/android/graphics/pdf/PdfDocument.PageInfo
//https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/map-not-null.html
//https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/get-value.html
//https://www.youtube.com/watch?v=hkcoJ_K8LIg
