package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.model.EmployeeEntity
import com.example.ui.screens.EmployeeCard
import com.example.ui.theme.VervenestTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val sampleEmployee = EmployeeEntity(
      employeeCode = "VT-101",
      fullName = "Aarav Sharma",
      department = "Engineering",
      designation = "Lead Architect",
      email = "aarav.s@vervenest.com",
      status = "ACTIVE",
      registeredDate = 1722470400000L,
      photoBase64 = "",
      faceVectorJson = "[0.1, 0.2, 0.3]"
    )

    composeTestRule.setContent {
      VervenestTheme {
        EmployeeCard(employee = sampleEmployee)
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
