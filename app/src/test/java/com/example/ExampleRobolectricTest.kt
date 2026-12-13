package com.example

import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.res.ResourcesCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.ui.modals.FontAuditModal
import com.example.ui.modals.FontAuditSamples
import com.example.ui.theme.ForgottenTempleTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appNameResourceMatchesPersianTitle() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("نشانِ معبد فراموش‌شده", appName)
    }

    @Test
    fun allFiveVazirmatnWeightResourcesLoad() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val fontResIds = listOf(
            R.font.vazirmatn_regular,
            R.font.vazirmatn_medium,
            R.font.vazirmatn_semibold,
            R.font.vazirmatn_bold,
            R.font.vazirmatn_extrabold
        )
        fontResIds.forEach { resId ->
            val typeface = ResourcesCompat.getFont(context, resId)
            assertNotNull("Expected Vazirmatn font resource $resId to load", typeface)
        }
    }

    @Test
    fun fontAuditModalRendersAllRequiredPersianSamplesInRtl() {
        var capturedDirection: LayoutDirection? = null
        composeTestRule.setContent {
            ForgottenTempleTheme {
                capturedDirection = LocalLayoutDirection.current
                FontAuditModal(onDismiss = {})
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(LayoutDirection.Rtl, capturedDirection)
        composeTestRule.onNodeWithTag("font_audit_modal").assertIsDisplayed()
        composeTestRule.onNodeWithText("آزمون فونت فارسی Vazirmatn").assertIsDisplayed()

        // Verify all 6 mandated Persian verification strings are present in the Font Audit screen
        for (sampleLine in FontAuditSamples.lines) {
            val matches = composeTestRule.onAllNodesWithText(sampleLine).fetchSemanticsNodes()
            assertTrue(
                "Expected FontAuditModal to render mandated Persian sample: $sampleLine",
                matches.isNotEmpty()
            )
        }
    }
}
