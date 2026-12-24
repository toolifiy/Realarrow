package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.model.ArrowSkinCatalog
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MyApplicationTheme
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
    composeTestRule.setContent {
      MyApplicationTheme {
        HomeScreen(
          coins = 12,
          hearts = 5,
          bestTimeMs = 380L,
          totalHits = 42,
          equippedSkin = ArrowSkinCatalog.CLASSIC,
          equippedDot = com.example.model.DotSkinCatalog.CLASSIC,
          soundEnabled = true,
          hapticEnabled = true,
          showArrow = true,
          showDot = true,
          alignCenter = false,
          totalXp = 250,
          gamesPlayed = 5,
          unlockedSkinIds = setOf("classic"),
          unlockedDotIds = setOf("classic_dot"),
          claimedMissions = emptySet(),
          onSoundToggle = {},
          onHapticToggle = {},
          onShowArrowToggle = {},
          onShowDotToggle = {},
          onAlignCenterToggle = {},
          onResetStats = {},
          onStartGame = {},
          onOpenShop = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
