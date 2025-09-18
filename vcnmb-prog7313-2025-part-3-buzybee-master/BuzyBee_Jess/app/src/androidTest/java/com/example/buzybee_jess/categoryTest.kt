package com.example.buzybee_jess

//import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.database.FirebaseDatabase
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class categoryTest {

    private lateinit var db: FirebaseDatabase //use for connecting to an emulator (Rashid, 2020)

    @Before
    fun setUp() {
        //use Firebase emulator (Rashid, 2020)
        db = FirebaseDatabase.getInstance()
        db.useEmulator("10.0.2.2", 9000) //10.0.2.2 = localhost for emulator (Rashid, 2020)
    }

    @Test
    fun addCategoryTest() {
        //CONNECT TO THE EMULATOR (Rashid, 2020)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val testRef = db.getReference("TestCategories")
        val key = testRef.push().key ?: return

        val newCategory = Category("Test Category", 150.0, "123456789") //SET UP DUMMY DATA FOR TESTING (Rashid, 2020)

        val signal = Object() //signal for async waiting for firebase (Rashid, 2020)

        testRef.child(key).setValue(newCategory).addOnCompleteListener { //PUSH TOT HE EMULATOR DATABASE (Rashid, 2020)
            synchronized(signal) {
                assertTrue(it.isSuccessful) //TEST IF THE EMULATOR RECEIVED THE DUMMY DATA (Rashid, 2020)
                signal.notify()
            }
        }

        synchronized(signal) { signal.wait(3000) }
    }

    @Test
    fun getAllCategoriesTest() {
        val testRef = db.getReference("TestCategories") //CONNECT TO EMULATOR DATABASE (Rashid, 2020)
        val signal = Object()

        testRef.get().addOnSuccessListener { snapshot ->
            val categories = mutableListOf<Category>()
            for (child in snapshot.children) {
                val category = child.getValue(Category::class.java) //EXTRACT A LIST OF ALL CATEGORIES IN THE EMULATOR (Rashid, 2020)
                if (category != null) {
                    categories.add(category)
                }
            }

            assertTrue("No Categories Found", categories.isNotEmpty()) //CHECK THAT CATEGORIES WERE IN THE EMULATOR (Rashid, 2020)
            assertTrue("Category Name Blank", categories.any { it.categoryName == "TestCategory" }) //CHECK THAT THE ADDED CATEGORY FROM THE ADD TEST HAS A NAME (Rashid, 2020)
            signal.notify()
        }.addOnFailureListener {
            fail("Read failed: ${it.message}")
            signal.notify()
        }

        synchronized(signal) { signal.wait(3000) }
    }

//  OLD TESTS WITHOUT DB
//    @Test
//    fun testAddCategory() {
//        //allows access to runtime of the create page
//        val scenario = ActivityScenario.launch(category_management::class.java) //create an variable for the class im testing in
//
//        scenario.onActivity { activity ->
//            val category = Category("Test", 200.0, "123456789")
//            activity.catList.add(category)
//            assert(activity.catList.contains(category))
//        }
//    }
//
//    @Test
//    fun testGetCategories() {
//        //allows access to runtime of the create page
//        val scenario = ActivityScenario.launch(category_management::class.java) //create an variable for the class im testing in
//
//        scenario.onActivity { activity ->
//            //create dummy data
//            val category1 = Category("Test Food", 100.0, "123456789")
//            val category2 = Category("Test Transport", 250.0, "123456789")
//            //add dummy data to list for testing
//            activity.catList.addAll(listOf(category1, category2))
//            val foodCategory = activity.catList.find { it.categoryName == "Test Food" }
//            val transportCategory = activity.catList.find { it.categoryName == "Test Transport" }
//
//            //check that the values don't pull as empty from the list
//            assert(foodCategory != null)
//            assert(transportCategory != null)
//            assert(foodCategory?.budgetGoal == 100.0)
//            assert(transportCategory?.budgetGoal == 250.0)
//            assert(foodCategory?.userID == "123456789")
//            assert(transportCategory?.userID == "123456789")
//        }
    //References:
        //* Rashid, B. 22 September 2020. Getting started with Firebase emulators suite for Android. [Online]. Available at: <https://medium.com/inspiredbrilliance/getting-started-with-firebase-emulators-suite-for-android-70c1bf87ffe> [Accessed 2 May 2025]
}