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
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class login : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val id = findViewById<EditText>(R.id.editTextID)
        val password = findViewById<EditText>(R.id.editTextPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnHyperlink = findViewById<Button>(R.id.btnHyperlink)

        btnLogin.setOnClickListener {
            //directing db to the Users
            val dbRef = database.getReference("Users")

            //db gets all of the Users information
            dbRef.get().addOnSuccessListener { snapshot ->
                var loggedIn = false
                for (userSnap in snapshot.children) {
                    val user = userSnap.getValue(User::class.java)
                    //does checks to see if the id and password match in the db
                    if (user?.id == id.text.toString()){
                        val saltBytes = hexStringToByteArray(user.salty ?: "")
                        val hashedInputPassword = hashPassword(password.text.toString(), saltBytes)

                        if(hashedInputPassword == user.password){
                            loggedIn = true
                            Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()

                            //testing sharedPreferences from class activity we did to carry the usersId across from login
                            val shPref = getSharedPreferences("BeePrefs", MODE_PRIVATE)
                            shPref.edit().putString("userId", user.id).apply()
                            //if successfully logged in, the user will go to the dashboard
                            val intent = Intent(this, dashboard::class.java)
                            startActivity(intent)
                            break
                        }

                    }
                }

                if (!loggedIn) {
                    //if unsuccessful on login, the user will get the below error message
                    Toast.makeText(this, "Invalid ID or Password", Toast.LENGTH_SHORT).show()
                }
            }
        }
        btnHyperlink.setOnClickListener {
            val intent = Intent(this, register::class.java)
            startActivity(intent)
        }
    }
    //https://www.baeldung.com/kotlin/string-hex-byte-array-conversion
    private fun hexStringToByteArray(hex: String): ByteArray {  //initialize a ByteArray
        val result = ByteArray(hex.length / 2) // half the length of the hex string
        for (i in result.indices) { //then loop through its indices
            val index = i * 2
            val byte = hex.substring(index, index + 2).toInt(16).toByte()
            result[i] = byte //At each index, we extract two hex digits, convert them to a byte, and store them in the array.
        }
        return result
    }



    //Rehashing Password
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


//GeeksForGeeks, 2025. Shared Preferences in Android with Examples. [online] Available at: https://www.geeksforgeeks.org/shared-preferences-in-android-with-examples/ [Accessed 18 April 2025].



