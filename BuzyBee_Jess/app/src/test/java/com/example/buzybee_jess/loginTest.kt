package com.example.buzybee_jess

import junit.framework.TestCase.assertFalse
import org.junit.Test

class loginTest {

    @Test
    fun noPassword(){
        val password = ""
        val isValid = password.isNotBlank()
        assertFalse("Password is blank", isValid)
    } //this is NOT a unit test for BuzyBee, its just an example of a unit test with hard coded values !!
}