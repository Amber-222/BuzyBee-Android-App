package com.example.buzybee_jess

data class User(
    val name: String = "",
    val surname: String = "",
    val id: String = "",
    val cellNumber: String = "",
    val password: String = "",
    val salty: String? = ""
)

