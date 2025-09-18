package com.example.buzybee_jess

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import android.content.Intent
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class resetpassword_main : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_resetpassword_main)

        //Database connection (global use)
        val user = database.getReference("Users")

        //Variables used to change password
        val btnResetPw = findViewById<Button>(R.id.btnGoalAdding)
        val tbNewPassword = findViewById<EditText>(R.id.tbExpense)
        val tbConfirmPassword = findViewById<EditText>(R.id.tbConfirmPassword)
        val tbIDsa = findViewById<EditText>(R.id.tbSouthAfricanID)

        //button operations
        btnResetPw.setOnClickListener {
            val saID = tbIDsa.text.toString().trim()
            val cPassword = tbConfirmPassword.text.toString().trim()
            val nPassword = tbNewPassword.text.toString().trim()

            //Error handling: all fields have to be filled before reseting password
            if (saID.isEmpty() || nPassword.isEmpty() || cPassword.isEmpty()) {
                //The toast shows the message
                Toast.makeText(this, "Please fill all fields. Dankie", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            //Check if the password and confirm password is the same
            if (nPassword != cPassword) {
                //The toast shows the message
                Toast.makeText(this, "Both Passwords have to match.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            //This will check if The id is present (ID EXIST)
            val idChecker = user.orderByChild("id").equalTo(saID)

            idChecker.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    //checks if the id is there
                    if (snapshot.exists()) {
                        for (userUpdate in snapshot.children) {

                            //Generates salt and hashes the new password as well.
                            val salty = generateSalty()
                            val hashedPassword = hashPassword(nPassword, salty)

                            userUpdate.ref.child("password").setValue(hashedPassword)
                            userUpdate.ref.child("salty").setValue(salty.joinToString("") { "%02x".format(it) })
                                .addOnCompleteListener {
                                    Toast.makeText(
                                        this@resetpassword_main,
                                        "Whoop Whoop, passwsord has been changed",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    //Over here this is when it will change back to the seetings page
                                    //It will only be done after the password will be updated successfully, that is why it
                                    //is in the addOnCompleteListener method and not after the addOnFailureListener method

                                    val intent = Intent(this@resetpassword_main, Settings::class.java)
                                    startActivity(intent)

                                }
                                .addOnFailureListener {
                                    //Have to use @resetpassword_main because makeText KEEPS ON ERRORING!!
                                    Toast.makeText(
                                        this@resetpassword_main,
                                        "Oh no, Password was not updated",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        }

                    } else {
                        Toast.makeText(this@resetpassword_main, "ID not found.", Toast.LENGTH_SHORT)
                            .show()
                    }
                }

                //I am added this in case there is an error with the database so that we can know where to look!
                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@resetpassword_main,
                        "Database Error:  ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        }
    }
    private fun generateSalty(): ByteArray {
        val salty = ByteArray(16)
        val random = SecureRandom()
        random.nextBytes(salty)
        return salty
    }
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




/*

AndroidMate, 2025. How to Update Entry in Firebase Database Based on an Attribute Value. [online] Available at: https://www.youtube.com/watch?v=3AFGljftCzo&ab_channel=AndroidMate](https://www.youtube.com/watch?v=3AFGljftCzo&ab_channel=AndroidMate)
Stack Overflow, 2025. How to Update Entry in Firebase Database Based on an Attribute Value. [online] Available at: https://stackoverflow.com/questions/70728670/how-to-update-entry-in-firebase-database-based-on-an-attribute-value](https://stackoverflow.com/questions/70728670/how-to-update-entry-in-firebase-database-based-on-an-attribute-value)
Firebase, 2025. Update Data in Firebase. [online] Available at: https://firebase.google.com/docs/database/android/read-and-write#kotlin_2](https://firebase.google.com/docs/database/android/read-and-write#kotlin_2)
Stack Overflow, 2025. Password Should be Twinning. [online] Available at: https://stackoverflow.com/questions/18838779/how-to-compare-two-edittext-fields-in-android](https://stackoverflow.com/questions/18838779/how-to-compare-two-edittext-fields-in-android)
Stack Overflow, 2025. ID Searcher in Firebase Database. [online] Available at: https://stackoverflow.com/questions/38618953/how-to-do-a-simple-search-in-string-in-firebase-database](https://stackoverflow.com/questions/38618953/how-to-do-a-simple-search-in-string-in-firebase-database)
Stack Overflow, 2025. Check if ID Exists in Firebase Android. [online] Available at: https://stackoverflow.com/questions/36838410/check-if-id-exists-in-firebase-android](https://stackoverflow.com/questions/36838410/check-if-id-exists-in-firebase-android)
Stack Overflow, 2025. Change of Password in Android Studio. [online] Available at: https://stackoverflow.com/questions/74282683/change-of-password-android-studio/74287209](https://stackoverflow.com/questions/74282683/change-of-password-android-studio/74287209)
Stack Overflow, 2025. Forgot Password in Firebase for Android. [online] Available at: https://stackoverflow.com/questions/42800349/forgot-password-in-firebase-for-android](https://stackoverflow.com/questions/42800349/forgot-password-in-firebase-for-android)
Stack Overflow, 2025. Firebase Database Error: onDataChange and onCancelled Not Being Called. [online] Available at: https://stackoverflow.com/questions/39021378/android-firebase-ondatachange-and-oncancelled-not-being-called-with-no-int](https://stackoverflow.com/questions/39021378/android-firebase-ondatachange-and-oncancelled-not-being-called-with-no-int)

 */