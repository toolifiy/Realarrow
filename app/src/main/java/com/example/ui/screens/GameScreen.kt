package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.model.ArrowSkin
import com.example.model.DotSkin
import com.example.ui.components.ArrowGameCanvas
import com.example.ui.components.VibrantGoldenCoin
import com.example.util.FormatUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun GameScreen(
    skin: ArrowSkin,
    dotSkin: DotSkin,
    coins: Int,
    hearts: Int,
    isArrowVisible: Boolean,
    lastReactionTimeMs: Long?,
    showReactionOverlay: Boolean,
    showBrokenHeartOverlay: Boolean = false,
    lastHitOffset: Offset?,
    soundEnabled: Boolean,
    hapticEnabled: Boolean,
    showArrow: Boolean,
    showDot: Boolean,
    alignCenter: Boolean,
    showOutPopup: Boolean,
    onArrowSpawned: () -> Unit,
    onRestartAfterOut: () -> Unit,
    onTipClicked: (reactionTimeMs: Long, tipOffset: Offset) -> Unit,
    onMissClicked: (touchOffset: Offset) -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
    onWatchRewardedForHeart: (onDone: () -> Unit) -> Unit = { onDone ->
        onRestartAfterOut()
        onDone()
    },
    onOutTimerExpired: () -> Unit = onBackToHome
) {
    val view = LocalView.current
    var liveElapsedMs by remember { mutableLongStateOf(0L) }
    var showExitConfirmation by remember { mutableStateOf(false) }

    // Timer loop for the active live reaction display
    LaunchedEffect(isArrowVisible) {
        if (isArrowVisible) {
            val start = System.currentTimeMillis()
            while (isActive) {
                liveElapsedMs = System.currentTimeMillis() - start
                delay(16L)
            }
        } else {
            liveElapsedMs = 0L
        }
    }

    if (showExitConfirmation) {
        ExitGameConfirmationDialog(
            onResume = { showExitConfirmation = false },
            onExit = {
                showExitConfirmation = false
                onBackToHome()
            }
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("game_screen")
    ) {
        val isCompactScreen = maxHeight < 640.dp

        // 1. TOP HEADER BAR
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = if (isCompactScreen) 6.dp else 12.dp)
                .zIndex(10f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Back button (triggers Exit confirmation popup)
                IconButton(
                    onClick = { showExitConfirmation = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("back_to_home_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF111111)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Infinite Lives & Coins Display
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Daily 5 Hearts Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF222226)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Daily Lives",
                                tint = if (hearts > 0) Color(0xFFFF4081) else Color(0xFF777777),
                                modifier = Modifier.size(if (isCompactScreen) 16.dp else 18.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "$hearts/5",
                                fontSize = if (isCompactScreen) 12.sp else 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }

                    // Coins Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF222226)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VibrantGoldenCoin(size = 18.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.AllInclusive,
                                contentDescription = "Infinite Coins",
                                tint = Color(0xFFFFD54F),
                                modifier = Modifier.size(if (isCompactScreen) 18.dp else 20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isCompactScreen) 4.dp else 8.dp))

            // Centered Live Reaction Timer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "REACTION TIME",
                    fontSize = if (isCompactScreen) 10.sp else 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = Color(0xFF888888)
                )

                val displayMs = if (isArrowVisible) liveElapsedMs else (lastReactionTimeMs ?: 0L)
                val displaySec = displayMs / 1000f

                Text(
                    text = String.format(Locale.US, "%.2fs", displaySec),
                    fontSize = if (isCompactScreen) 24.sp else 30.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    color = Color(0xFF111111)
                )
                Text(
                    text = "$displayMs ms",
                    fontSize = if (isCompactScreen) 11.sp else 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00C853)
                )
            }
        }

        // 2. Playable Interactive Arrow Canvas
        if (isArrowVisible) {
            ArrowGameCanvas(
                skin = skin,
                dotSkin = dotSkin,
                isArrowVisible = true,
                showArrow = showArrow,
                showDot = showDot,
                alignCenter = alignCenter,
                onArrowSpawned = { _ ->
                    liveElapsedMs = 0L
                    onArrowSpawned()
                },
                onTipClicked = { reactionTimeMs, tipOffset ->
                    if (hapticEnabled) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onTipClicked(reactionTimeMs, tipOffset)
                },
                onMissClicked = { touchOffset ->
                    if (hapticEnabled) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    onMissClicked(touchOffset)
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // 3. Crisp Reaction Result Feedback (0.5s pause between arrows)
        if (showReactionOverlay && !isArrowVisible && lastReactionTimeMs != null) {
            val sec = lastReactionTimeMs / 1000f

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(20.dp)
                    .zIndex(5f)
            ) {
                Text(
                    text = "HIT!",
                    fontSize = if (isCompactScreen) 16.sp else 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF00C853),
                    letterSpacing = 2.sp
                )
                Text(
                    text = String.format(Locale.US, "%.2fs", sec),
                    fontSize = if (isCompactScreen) 42.sp else 52.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF111111)
                )
                Text(
                    text = "$lastReactionTimeMs ms",
                    fontSize = if (isCompactScreen) 16.sp else 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00C853)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VibrantGoldenCoin(size = if (isCompactScreen) 18.dp else 22.dp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "+1 COIN",
                            fontSize = if (isCompactScreen) 12.sp else 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF2E7D32)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(if (isCompactScreen) 18.dp else 22.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "+5 XP",
                            fontSize = if (isCompactScreen) 12.sp else 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFF57F17)
                        )
                    }
                }
            }
        }

        // 3b. Broken Heart Overlay (shown on miss)
        if (showBrokenHeartOverlay && !isArrowVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .zIndex(6f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "💔",
                    fontSize = if (isCompactScreen) 72.sp else 92.sp
                )
            }
        }

        // 4. Bottom Instruction Text
        if (isArrowVisible && !showOutPopup) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = if (isCompactScreen) 12.dp else 24.dp)
                    .zIndex(2f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "TAP THE ARROW TIP!",
                    fontSize = if (isCompactScreen) 13.sp else 15.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    color = Color(0xFF111111),
                    textDecoration = TextDecoration.Underline,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 5. OUT OF HEARTS POPUP — 5s countdown + Rewarded Ad (+1 Heart) or Interstitial break on timeout
        if (showOutPopup) {
            val context = LocalContext.current
            val totalCountdownSeconds = 5.0f
            var countdownValue by remember { mutableFloatStateOf(totalCountdownSeconds) }
            var isAdStarting by remember { mutableStateOf(false) }
            var timerTriggered by remember { mutableStateOf(false) }
            var animatedScale by remember { mutableFloatStateOf(0.85f) }
            var animatedAlpha by remember { mutableFloatStateOf(0f) }

            LaunchedEffect(Unit) {
                com.example.util.AdManager.preloadRewarded(context)
                com.example.util.AdManager.preloadInterstitial(context)

                val animDuration = 220f
                val animStart = System.currentTimeMillis()
                while (isActive) {
                    val elapsed = System.currentTimeMillis() - animStart
                    if (elapsed >= animDuration) {
                        animatedScale = 1.0f
                        animatedAlpha = 1.0f
                        break
                    }
                    val progress = elapsed / animDuration
                    animatedScale = 0.85f + 0.15f * progress
                    animatedAlpha = progress
                    delay(16L)
                }
            }

            // 5-second countdown: stops immediately when user taps Watch Ad; if ignored, ends round with Interstitial break
            LaunchedEffect(isAdStarting) {
                if (isAdStarting || timerTriggered) return@LaunchedEffect
                val startRemaining = countdownValue
                val startTime = System.currentTimeMillis()
                while (countdownValue > 0f && isActive && !isAdStarting) {
                    delay(32L)
                    val passed = (System.currentTimeMillis() - startTime) / 1000f
                    countdownValue = (startRemaining - passed).coerceAtLeast(0f)
                }
                if (isActive && !isAdStarting && !timerTriggered && countdownValue <= 0f) {
                    timerTriggered = true
                    isAdStarting = true
                    onOutTimerExpired()
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88000000).copy(alpha = animatedAlpha * 0.6f))
                    .zIndex(100f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {},
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .widthIn(max = 380.dp)
                        .padding(16.dp)
                        .graphicsLayer(
                            scaleX = animatedScale,
                            scaleY = animatedScale,
                            alpha = animatedAlpha
                        )
                        .testTag("out_of_hearts_dialog")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(if (isCompactScreen) 18.dp else 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "💔",
                            fontSize = if (isCompactScreen) 40.sp else 52.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "OUT OF HEARTS!",
                            fontSize = if (isCompactScreen) 18.sp else 22.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp,
                            color = Color(0xFFE53935)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Prominent 5-second countdown pill
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFFFEBEE),
                            border = BorderStroke(1.dp, Color(0x44E53935))
                        ) {
                            Text(
                                text = String.format(Locale.US, "⏱ %.1fs left", countdownValue),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFD32F2F),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Watch a rewarded ad now to get +1 heart and keep playing, or the round ends when the timer hits 0.",
                            fontSize = if (isCompactScreen) 12.sp else 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF555555),
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                if (!isAdStarting && !timerTriggered) {
                                    isAdStarting = true
                                    onWatchRewardedForHeart {
                                        isAdStarting = false
                                    }
                                }
                            },
                            enabled = !isAdStarting,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF111111),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF444444),
                                disabledContentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("out_popup_ok_button")
                        ) {
                            if (isAdStarting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "LOADING AD...",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD54F),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "WATCH AD (+1 HEART)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        TextButton(
                            onClick = {
                                if (!isAdStarting) {
                                    timerTriggered = true
                                    onBackToHome()
                                }
                            },
                            enabled = !isAdStarting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("out_popup_exit_button")
                        ) {
                            Text(
                                text = "EXIT TO HOME",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF666666),
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExitGameConfirmationDialog(
    onResume: () -> Unit,
    onExit: () -> Unit
) {
    Dialog(
        onDismissRequest = onResume,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .background(Color(0x99000000))
                .padding(horizontal = 36.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 290.dp)
                    .testTag("exit_confirmation_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "EXIT GAME?",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp,
                        color = Color(0xFF111111)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Are you sure you want to go back to the home screen?",
                        fontSize = 13.sp,
                        color = Color(0xFF666666),
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OutlinedButton(
                            onClick = onResume,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, Color(0xFF111111)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF111111)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = "RESUME",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = onExit,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF111111),
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = "EXIT",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
