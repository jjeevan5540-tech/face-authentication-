package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.EmployeeDao
import com.example.data.model.EmployeeEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EmployeeManagementTest {

    private lateinit var db: AppDatabase
    private lateinit var employeeDao: EmployeeDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        employeeDao = db.employeeDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun testInsertAndGetEmployee() = runBlocking {
        val employee = EmployeeEntity(
            employeeCode = "VT-201",
            fullName = "Kavita Rao",
            department = "Engineering",
            designation = "Lead Architect",
            email = "kavita.r@vervenest.com",
            photoBase64 = "test_photo_base64",
            faceVectorJson = "[]",
            status = "ACTIVE"
        )
        employeeDao.insertEmployee(employee)

        val retrieved = employeeDao.getEmployeeByCode("VT-201")
        assertNotNull(retrieved)
        assertEquals("Kavita Rao", retrieved?.fullName)
        assertEquals("Engineering", retrieved?.department)
    }

    @Test
    fun testUpdateEmployeeDetails() = runBlocking {
        val employee = EmployeeEntity(
            employeeCode = "VT-202",
            fullName = "Vikram Mehta",
            department = "Cloud & DevOps",
            designation = "DevOps Engineer",
            email = "vikram.m@vervenest.com",
            photoBase64 = "original_photo",
            faceVectorJson = "[]",
            status = "ACTIVE"
        )
        employeeDao.insertEmployee(employee)

        val updated = employee.copy(
            department = "AI Research",
            designation = "Principal AI Engineer",
            status = "ON_LEAVE"
        )
        employeeDao.updateEmployee(updated)

        val retrieved = employeeDao.getEmployeeByCode("VT-202")
        assertNotNull(retrieved)
        assertEquals("AI Research", retrieved?.department)
        assertEquals("Principal AI Engineer", retrieved?.designation)
        assertEquals("ON_LEAVE", retrieved?.status)
    }

    @Test
    fun testDeleteEmployee() = runBlocking {
        val employee = EmployeeEntity(
            employeeCode = "VT-203",
            fullName = "Sunil Patil",
            department = "Cyber Security",
            designation = "Security Analyst",
            email = "sunil.p@vervenest.com",
            photoBase64 = "test_photo",
            faceVectorJson = "[]",
            status = "ACTIVE"
        )
        employeeDao.insertEmployee(employee)

        val beforeDelete = employeeDao.getEmployeeByCode("VT-203")
        assertNotNull(beforeDelete)

        employeeDao.deleteEmployeeByCode("VT-203")

        val afterDelete = employeeDao.getEmployeeByCode("VT-203")
        assertNull("Deleted employee should not exist in database", afterDelete)
    }
}
