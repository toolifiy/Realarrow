package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArrowMission
import com.example.model.ArrowSkin
import com.example.model.DotSkin
import com.example.model.GameStats
import com.example.ui.components.SettingsDialog
import com.example.ui.components.VibrantGoldenCoin
import com.example.util.FormatUtils

@Composable
fun HomeScreen(
    coins: Int,
    hearts: Int,
    bestTimeMs: Long,
    totalHits: Int,
    equippedSkin: ArrowSkin,
    equippedDot: DotSkin,
    coinsSpent: Int = 0,
    soundEnabled: Boolean,
    hapticEnabled: Boolean,
    showArrow: Boolean,
    showDot: Boolean,
    alignCenter: Boolean,
    totalXp: Int,
    gamesPlayed: Int,
    unlockedSkinIds: Set<String>,
    unlockedDotIds: Set<String>,
    claimedMissions: Set<String>,
    gameStats: GameStats? = null,
    onClaimMission: ((ArrowMission) -> Unit)? = null,
    onClaimMissionXp: (String, Int) -> Unit = { _, _ -> },
    onSoundToggle: (Boolean) -> Unit,
    onHapticToggle: (Boolean) -> Unit,
    onShowArrowToggle: (Boolean) -> Unit,
    onShowDotToggle: (Boolean) -> Unit,
    onAlignCenterToggle: (Boolean) -> Unit,
    onResetStats: () -> Unit,
    onStartGame: () -> Unit,
    onOpenShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    var showSettingsDialog by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "home_arrow_spin")
    val rotationDeg by infiniteTransition.animateFloat(
        initialValue = -30f,
        targetValue = 330f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    if (showSettingsDialog) {
        SettingsDialog(
            soundEnabled = soundEnabled,
            hapticEnabled = hapticEnabled,
            showArrow = showArrow,
            showDot = showDot,
            alignCenter = alignCenter,
            onSoundToggle = onSoundToggle,
            onHapticToggle = onHapticToggle,
            onShowArrowToggle = onShowArrowToggle,
            onShowDotToggle = onShowDotToggle,
            onAlignCenterToggle = onAlignCenterToggle,
            onResetStats = onResetStats,
            onDismiss = { showSettingsDialog = false }
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("home_screen")
    ) {
        val isCompactScreen = maxHeight < 640.dp

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 500.dp)
                .align(Alignment.Center)
                .padding(
                    horizontal = if (isCompactScreen) 16.dp else 22.dp,
                    vertical = if (isCompactScreen) 8.dp else 14.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "ARROW",
                        fontSize = if (isCompactScreen) 20.sp else 24.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp,
                        color = Color(0xFF111111)
                    )
                    Text(
                        text = "REFLEX",
                        fontSize = if (isCompactScreen) 11.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.5.sp,
                        color = Color(0xFF666666)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Daily 5 Hearts Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF222226),
                        modifier = Modifier.testTag("home_hearts_chip")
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

                    // Coins Chip (opens Shop)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF222226),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                if (hapticEnabled) view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                onOpenShop()
                            }
                            .testTag("home_coins_chip")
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

                    // Settings Button
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color(0xFF111111),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // 2. Level Progress Card
            val currentLevel = totalXp / 1000
            val currentLevelXp = totalXp % 1000
            val progressFraction = if (currentLevel >= 1_000_000) 1f else (currentLevelXp / 1000f).coerceIn(0f, 1f)

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8FA)),
                border = BorderStroke(2.dp, Color(0xFF222226)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = if (isCompactScreen) 6.dp else 10.dp)
                    .testTag("level_progress_card")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "👑", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (currentLevel >= 1_000_000) {
                                    "Lv. MAX"
                                } else {
                                    "Lv. ${FormatUtils.formatCoins(currentLevel)}"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF111111)
                            )
                        }
                        Text(
                            text = if (currentLevel >= 1_000_000) {
                                "∞ XP"
                            } else {
                                "${FormatUtils.formatCoins(currentLevelXp)} / 1,000 XP"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF666666)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFFE0E0E5))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFFFB300), Color(0xFFFFE082))
                                    )
                                )
                        )
                    }
                }
            }

            // 3. Center Arrow Showcase Card
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFC)),
                border = BorderStroke(1.dp, Color(0x14000000)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = if (isCompactScreen) 4.dp else 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isCompactScreen) 12.dp else 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val showcaseSize = if (isCompactScreen) 140.dp else 185.dp
                    Box(
                        modifier = Modifier.size(showcaseSize),
                        contentAlignment = Alignment.Center
                    ) {
                        SingleArrowStaticCanvas(
                            skin = equippedSkin,
                            angleDeg = rotationDeg,
                            dotSkin = equippedDot,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = equippedSkin.name.uppercase(),
                        fontSize = if (isCompactScreen) 14.sp else 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp,
                        color = Color(0xFF111111)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Stats Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0x14000000)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "BEST SPEED",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF888888),
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (bestTimeMs > 0) "${bestTimeMs}ms" else "--",
                                    fontSize = if (isCompactScreen) 16.sp else 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF111111)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0x14000000)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "TOTAL HITS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF888888),
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$totalHits",
                                    fontSize = if (isCompactScreen) 16.sp else 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF111111)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isCompactScreen) 8.dp else 12.dp))

            // 4. Bottom Action Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (isCompactScreen) 4.dp else 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (hapticEnabled) view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                        onStartGame()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF111111),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = if (isCompactScreen) 12.dp else 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_game_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "START GAME",
                        fontSize = if (isCompactScreen) 15.sp else 17.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                }

                OutlinedButton(
                    onClick = onOpenShop,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, Color(0xFF111111)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF111111)
                    ),
                    contentPadding = PaddingValues(vertical = if (isCompactScreen) 11.dp else 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_shop_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = null,
                        tint = Color(0xFF111111),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ARROW SKINS SHOP",
                        fontSize = if (isCompactScreen) 14.sp else 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    )
                }
            }
        }
    }
}
