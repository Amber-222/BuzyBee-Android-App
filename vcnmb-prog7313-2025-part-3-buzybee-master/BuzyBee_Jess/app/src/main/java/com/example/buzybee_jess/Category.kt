package com.example.buzybee_jess

data class Category (
    val categoryName : String = "",
    val budgetGoal : Double = 0.0,
    val userID : String = ""
) {
    override fun toString(): String {
        return categoryName
    }
}


