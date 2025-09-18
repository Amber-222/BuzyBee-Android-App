package com.example.buzybee_jess

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class register : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val name = findViewById<EditText>(R.id.etName)
        val surname = findViewById<EditText>(R.id.etSurname)
        val id = findViewById<EditText>(R.id.etID)
        val cellNumber = findViewById<EditText>(R.id.etCell)
        val password = findViewById<EditText>(R.id.etPassword)
        val confirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val btnRegister = findViewById<Button>(R.id.button)

        btnRegister.setOnClickListener {
            //checking that passwords match
            if (password.text.toString() != confirmPassword.text.toString()) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            } else if (id.length() != 13) {
                Toast.makeText(this, "ID must be 13 digits long", Toast.LENGTH_SHORT).show()
            } else {
                val salty = generateSalty()
                val saltHex = salty.joinToString("") { "%02x".format(it) }
                val hashedPassword = hashPassword(password.text.toString(), salty)

                //creating the reference to the database for the users (CodingZest, 2022)
                val dbRef = database.getReference("Users")
                //basically the primary key for 'Users' in the db (CodingZest, 2022)
                val userId = dbRef.push().key!!
                val newUser = User(
                    name.text.toString(),
                    surname.text.toString(),
                    id.text.toString(),
                    cellNumber.text.toString(),
                    hashedPassword, //want to hash this as it was a big request from sir in class (NB!)
                    saltHex //saves the salt as well
                )

                //storing the user that has been registered, in the db (CodingZest, 2022)
                dbRef.child(userId).setValue(newUser).addOnCompleteListener {
                    //success toast message
                    Toast.makeText(this, "Successfully Registered", Toast.LENGTH_SHORT).show()
                    //if user registers, they go to the login page
                    val intent = Intent(this, intro_screen_one::class.java)
                    startActivity(intent)
                }.addOnFailureListener {
                    //unsuccessful register = toast message telling them 'failed to register' (CodingZest, 2022)
                    Toast.makeText(this, "Failed to register", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    //Generates the salt. As Piotr (2023) indicates Salt is a random value that is generated and added to the input data before it is hashed)
    private fun generateSalty(): ByteArray {
        val salty = ByteArray(16)
        val random = SecureRandom()
        random.nextBytes(salty)
        return salty
    }
    //Hashes a password using PBKDF2 with HMAC-SHA512.
    //The hashed password as a hexadecimal string
    private fun hashPassword(password: String, salt: ByteArray): String {
        val ALGORITHM = "PBKDF2WithHmacSHA512"
        val ITERATIONS = 120000
        val KEY_LENGTH = 512

        try {
            val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            val hash = factory.generateSecret(spec).encoded
            return hash.joinToString(" ") { "%02x".format(it) }
        } catch (e: Exception) {
            throw RuntimeException("Error hashing password", e)
        }

    }
}

    //References:
    //CodingZest. 4 April 2022. How to Insert Data in Firebase Realtime Database Kotlin | Firebase Realtime Database Tutorial Kotlin/ [video online]. Available at: <https://www.youtube.com/watch?v=miJooBq9iwE&t=465s> [Accessed 19 April 2025]
    //Piotr. 2023. Kotlin PBKDF2 Secure Password Hashing. [Online]. Available at: https://blog.codersee.com/kotlin-pbkdf2-secure-password-hashing/ [30 April 2025]




