package fs.cty.aphrodite

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import fs.cty.aphrodite.features.home.ui.HomeScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun incrementButton_clicksCorrectly() {
        var incrementClicked = false

        composeTestRule.setContent {
            HomeScreen(
                counter = 0,
                onIncrement = { incrementClicked = true },
                onSendNotification = {},
                onDismissNotification = {},
                onNotificationIdChanged = {}
            )
        }

        composeTestRule.onNodeWithText("Increment").performClick()
        assert(incrementClicked)
    }
}