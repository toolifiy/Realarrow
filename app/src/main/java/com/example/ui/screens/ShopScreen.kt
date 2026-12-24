package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.key
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArrowCollection
import com.example.model.ArrowSkin
import com.example.model.ArrowSkinCatalog
import com.example.model.DotSkin
import com.example.model.DotSkinCatalog
import com.example.ui.components.ArrowPosition
import com.example.ui.components.drawSkinObject
import kotlin.math.cos
import kotlin.math.sin

enum class ShopTab { ARROW, DOT }

@Composable
fun ShopScreen(
    coins: Int,
    unlockedSkinIds: Set<String>,
    equippedSkinId: String,
    onBuySkin: (ArrowSkin) -> Unit,
    onEquipSkin: (String) -> Unit,
    unlockedDotIds: Set<String>,
    equippedDotId: String,
    onBuyDot: (DotSkin) -> Unit,
    onEquipDot: (String) -> Unit,
    onBack: () -> Unit,
    message: String?,
    onClearMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(ShopTab.ARROW) }

    // Keeps track of currently selected item for previewing in hero banner
    var previewSkin by remember(equippedSkinId) {
        mutableStateOf(ArrowSkinCatalog.getSkinById(equippedSkinId))
    }
    var previewDot by remember(equippedDotId) {
        mutableStateOf(DotSkinCatalog.getSkinById(equippedDotId))
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val arrowListState = rememberLazyListState()
    val dotListState = rememberLazyListState()

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onClearMessage()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFC))
            .testTag("shop_screen")
    ) {
        val screenHeight = maxHeight
        val isCompactScreen = screenHeight < 640.dp

        // Fixed stable order by price within each 10-arrow collection (never jumps on buy/equip)
        val classicArrowSkins = remember {
            ArrowSkinCatalog.allSkins
                .filter { it.collection == ArrowCollection.CLASSIC_SET }
                .sortedBy { it.price }
        }

        val elementalArrowSkins = remember {
            ArrowSkinCatalog.allSkins
                .filter { it.collection == ArrowCollection.ELEMENTAL_SET }
                .sortedBy { it.price }
        }

        val forgedArrowSkins = remember {
            ArrowSkinCatalog.allSkins
                .filter { it.collection == ArrowCollection.FORGED_SET }
                .sortedBy { it.price }
        }

        val mythicArrowSkins = remember {
            ArrowSkinCatalog.allSkins
                .filter { it.collection == ArrowCollection.MYTHIC_SET }
                .sortedBy { it.price }
        }

        val sortedDotSkins = remember {
            DotSkinCatalog.allSkins.sortedBy { it.price }
        }

        // Fixed header + category tabs + pinned preview hero; only the skin list underneath scrolls
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar (pinned)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("shop_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFF111111),
                        modifier = Modifier.size(26.dp)
                    )
                }

                Text(
                    text = "VAULT SHOP",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    color = Color(0xFF111111)
                )

                // Coin balance badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0x18000000)),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        com.example.ui.components.VibrantGoldenCoin(size = 18.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.AllInclusive,
                            contentDescription = "Infinite Coins",
                            tint = Color(0xFF111111),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Category Tabs (pinned)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Tab: Arrow Skins
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (isCompactScreen) 54.dp else 64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (activeTab == ShopTab.ARROW) Color(0xFF111111) else Color.White)
                        .border(
                            width = 2.dp,
                            color = if (activeTab == ShopTab.ARROW) Color(0xFF111111) else Color(0xFFE0E0E5),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { activeTab = ShopTab.ARROW }
                        .testTag("arrow_tab_box"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = if (activeTab == ShopTab.ARROW) Color.White else Color(0xFF666666),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ARROW",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = if (activeTab == ShopTab.ARROW) Color.White else Color(0xFF666666)
                        )
                    }
                }

                // Right Tab: Target Dot Skins
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (isCompactScreen) 54.dp else 64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (activeTab == ShopTab.DOT) Color(0xFF111111) else Color.White)
                        .border(
                            width = 2.dp,
                            color = if (activeTab == ShopTab.DOT) Color(0xFF111111) else Color(0xFFE0E0E5),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { activeTab = ShopTab.DOT }
                        .testTag("dot_tab_box"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.RadioButtonChecked,
                            contentDescription = null,
                            tint = if (activeTab == ShopTab.DOT) Color.White else Color(0xFF666666),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TARGET DOT",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            color = if (activeTab == ShopTab.DOT) Color.White else Color(0xFF666666)
                        )
                    }
                }
            }

            // Pinned Hero Preview Banner with symmetric directional slide transition
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    val forward = initialState == ShopTab.ARROW && targetState == ShopTab.DOT
                    val slideIn = slideInHorizontally(
                        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth -> if (forward) fullWidth else -fullWidth }
                    ) + fadeIn(animationSpec = tween(durationMillis = 260))
                    val slideOut = slideOutHorizontally(
                        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> if (forward) -fullWidth else fullWidth }
                    ) + fadeOut(animationSpec = tween(durationMillis = 220))
                    ContentTransform(
                        targetContentEnter = slideIn,
                        initialContentExit = slideOut,
                        targetContentZIndex = 1f,
                        sizeTransform = SizeTransform(clip = true)
                    )
                },
                label = "shop_hero_slide_transition"
            ) { tab ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    if (tab == ShopTab.ARROW) {
                        ArrowPreviewHero(skin = previewSkin, isCompact = isCompactScreen)
                    } else {
                        DotPreviewHero(dot = previewDot, isCompact = isCompactScreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Scrollable Skins List underneath with matching symmetric directional slide transition
            AnimatedContent(
                targetState = activeTab,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                transitionSpec = {
                    val forward = initialState == ShopTab.ARROW && targetState == ShopTab.DOT
                    val slideIn = slideInHorizontally(
                        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth -> if (forward) fullWidth else -fullWidth }
                    ) + fadeIn(animationSpec = tween(durationMillis = 260))
                    val slideOut = slideOutHorizontally(
                        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> if (forward) -fullWidth else fullWidth }
                    ) + fadeOut(animationSpec = tween(durationMillis = 220))
                    ContentTransform(
                        targetContentEnter = slideIn,
                        initialContentExit = slideOut,
                        targetContentZIndex = 1f,
                        sizeTransform = SizeTransform(clip = true)
                    )
                },
                label = "shop_list_slide_transition"
            ) { tab ->
                LazyColumn(
                    state = if (tab == ShopTab.ARROW) arrowListState else dotListState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp)
                ) {
                    if (tab == ShopTab.ARROW) {
                        // SET 1: Classic Arsenal (10/10)
                        item(key = "header_classic_arsenal") {
                            ArrowCollectionHeader(
                                title = ArrowCollection.CLASSIC_SET.title,
                                subtitle = ArrowCollection.CLASSIC_SET.subtitle,
                                count = classicArrowSkins.size,
                                capacity = ArrowCollection.CLASSIC_SET.capacity
                            )
                        }

                        items(classicArrowSkins, key = { it.id }) { skin ->
                            val isUnlocked = unlockedSkinIds.contains(skin.id)
                            val isEquipped = equippedSkinId == skin.id
                            val isSelected = previewSkin.id == skin.id

                            SkinItemCard(
                                name = skin.name,
                                description = skin.description,
                                price = skin.price,
                                isUnlocked = isUnlocked,
                                isEquipped = isEquipped,
                                isSelected = isSelected,
                                userCoins = coins,
                                previewContent = {
                                    SingleArrowStaticCanvas(
                                        skin = skin,
                                        angleDeg = -45f,
                                        showDot = false,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                },
                                onSelect = { previewSkin = skin },
                                onBuy = {
                                    previewSkin = skin
                                    onBuySkin(skin)
                                },
                                onEquip = {
                                    previewSkin = skin
                                    onEquipSkin(skin.id)
                                }
                            )
                        }

                        // SET 2: Elemental Arsenal (10/10)
                        item(key = "header_elemental_arsenal") {
                            Spacer(modifier = Modifier.height(6.dp))
                            ArrowCollectionHeader(
                                title = ArrowCollection.ELEMENTAL_SET.title,
                                subtitle = ArrowCollection.ELEMENTAL_SET.subtitle,
                                count = elementalArrowSkins.size,
                                capacity = ArrowCollection.ELEMENTAL_SET.capacity
                            )
                        }

                        items(elementalArrowSkins, key = { it.id }) { skin ->
                            val isUnlocked = unlockedSkinIds.contains(skin.id)
                            val isEquipped = equippedSkinId == skin.id
                            val isSelected = previewSkin.id == skin.id

                            SkinItemCard(
                                name = skin.name,
                                description = skin.description,
                                price = skin.price,
                                isUnlocked = isUnlocked,
                                isEquipped = isEquipped,
                                isSelected = isSelected,
                                userCoins = coins,
                                previewContent = {
                                    SingleArrowStaticCanvas(
                                        skin = skin,
                                        angleDeg = -45f,
                                        showDot = false,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                },
                                onSelect = { previewSkin = skin },
                                onBuy = {
                                    previewSkin = skin
                                    onBuySkin(skin)
                                },
                                onEquip = {
                                    previewSkin = skin
                                    onEquipSkin(skin.id)
                                }
                            )
                        }

                        // SET 3: Forged Arsenal (10/10)
                        item(key = "header_forged_arsenal") {
                            Spacer(modifier = Modifier.height(6.dp))
                            ArrowCollectionHeader(
                                title = ArrowCollection.FORGED_SET.title,
                                subtitle = ArrowCollection.FORGED_SET.subtitle,
                                count = forgedArrowSkins.size,
                                capacity = ArrowCollection.FORGED_SET.capacity
                            )
                        }

                        items(forgedArrowSkins, key = { it.id }) { skin ->
                            val isUnlocked = unlockedSkinIds.contains(skin.id)
                            val isEquipped = equippedSkinId == skin.id
                            val isSelected = previewSkin.id == skin.id

                            SkinItemCard(
                                name = skin.name,
                                description = skin.description,
                                price = skin.price,
                                isUnlocked = isUnlocked,
                                isEquipped = isEquipped,
                                isSelected = isSelected,
                                userCoins = coins,
                                previewContent = {
                                    SingleArrowStaticCanvas(
                                        skin = skin,
                                        angleDeg = -45f,
                                        showDot = false,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                },
                                onSelect = { previewSkin = skin },
                                onBuy = {
                                    previewSkin = skin
                                    onBuySkin(skin)
                                },
                                onEquip = {
                                    previewSkin = skin
                                    onEquipSkin(skin.id)
                                }
                            )
                        }

                        // SET 4: Mythic Arsenal (5/10)
                        item(key = "header_mythic_arsenal") {
                            Spacer(modifier = Modifier.height(6.dp))
                            ArrowCollectionHeader(
                                title = ArrowCollection.MYTHIC_SET.title,
                                subtitle = ArrowCollection.MYTHIC_SET.subtitle,
                                count = mythicArrowSkins.size,
                                capacity = ArrowCollection.MYTHIC_SET.capacity
                            )
                        }

                        items(mythicArrowSkins, key = { it.id }) { skin ->
                            val isUnlocked = unlockedSkinIds.contains(skin.id)
                            val isEquipped = equippedSkinId == skin.id
                            val isSelected = previewSkin.id == skin.id

                            SkinItemCard(
                                name = skin.name,
                                description = skin.description,
                                price = skin.price,
                                isUnlocked = isUnlocked,
                                isEquipped = isEquipped,
                                isSelected = isSelected,
                                userCoins = coins,
                                previewContent = {
                                    SingleArrowStaticCanvas(
                                        skin = skin,
                                        angleDeg = -45f,
                                        showDot = false,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                },
                                onSelect = { previewSkin = skin },
                                onBuy = {
                                    previewSkin = skin
                                    onBuySkin(skin)
                                },
                                onEquip = {
                                    previewSkin = skin
                                    onEquipSkin(skin.id)
                                }
                            )
                        }

                        if (mythicArrowSkins.size < ArrowCollection.MYTHIC_SET.capacity) {
                            item(key = "mythic_coming_soon") {
                                val remaining = ArrowCollection.MYTHIC_SET.capacity - mythicArrowSkins.size
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFF2F2F7),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = "$remaining more Mythic arrows coming soon",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF777777),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        item(key = "header_dot_designs") {
                            Text(
                                text = "DOT DESIGNS (${sortedDotSkins.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = Color(0xFF666666),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }

                        items(sortedDotSkins, key = { it.id }) { dot ->
                            val isUnlocked = unlockedDotIds.contains(dot.id)
                            val isEquipped = equippedDotId == dot.id
                            val isSelected = previewDot.id == dot.id

                            SkinItemCard(
                                name = dot.name,
                                description = dot.description,
                                price = dot.price,
                                isUnlocked = isUnlocked,
                                isEquipped = isEquipped,
                                isSelected = isSelected,
                                userCoins = coins,
                                previewContent = {
                                    SingleDotStaticCanvas(
                                        dot = dot,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                },
                                onSelect = { previewDot = dot },
                                onBuy = {
                                    previewDot = dot
                                    onBuyDot(dot)
                                },
                                onEquip = {
                                    previewDot = dot
                                    onEquipDot(dot.id)
                                }
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
private fun ArrowCollectionHeader(
    title: String,
    subtitle: String,
    count: Int,
    capacity: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp,
                color = Color(0xFF111111)
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = Color(0xFF777777)
            )
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (count >= capacity) Color(0xFF111111) else Color(0xFFEAEAEE)
        ) {
            Text(
                text = "$count / $capacity",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = if (count >= capacity) Color.White else Color(0xFF444444),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun ArrowPreviewHero(skin: ArrowSkin, isCompact: Boolean = false) {
    val infiniteTransition = rememberInfiniteTransition(label = "hero_rotate")
    val rotationDeg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_rotation"
    )

    Card(
        shape = RoundedCornerShape(if (isCompact) 16.dp else 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0x0F000000)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("arrow_preview_hero")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isCompact) 10.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(if (isCompact) 136.dp else 216.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFBFBFC)),
                contentAlignment = Alignment.Center
            ) {
                SingleArrowStaticCanvas(
                    skin = skin,
                    angleDeg = rotationDeg,
                    showDot = false,
                    maximizePreview = true,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(if (isCompact) 4.dp else 8.dp))

            Text(
                text = skin.name,
                fontSize = if (isCompact) 14.sp else 18.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                color = Color(0xFF111111)
            )
        }
    }
}

@Composable
private fun DotPreviewHero(dot: DotSkin, isCompact: Boolean = false) {
    val infiniteTransition = rememberInfiniteTransition(label = "dot_hero")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_pulse"
    )
    val dotRotationDeg = if (dot.rotatesClockwise) {
        val rot by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "dot_hero_spin_cw"
        )
        rot
    } else {
        0f
    }

    Card(
        shape = RoundedCornerShape(if (isCompact) 16.dp else 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0x0F000000)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dot_preview_hero")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isCompact) 10.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(if (isCompact) 136.dp else 216.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFBFBFC)),
                contentAlignment = Alignment.Center
            ) {
                SingleDotStaticCanvas(
                    dot = dot,
                    pulseScale = pulseScale,
                    rotationDeg = dotRotationDeg,
                    renderScale = if (isCompact) 2.95f else 4.92f,
                    modifier = Modifier.size(if (isCompact) 128.dp else 204.dp)
                )
            }

            Spacer(modifier = Modifier.height(if (isCompact) 4.dp else 8.dp))

            Text(
                text = dot.name,
                fontSize = if (isCompact) 14.sp else 18.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                color = Color(0xFF111111)
            )
        }
    }
}

@Composable
private fun SkinItemCard(
    name: String,
    description: String,
    price: Int,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    isSelected: Boolean,
    userCoins: Int,
    previewContent: @Composable () -> Unit,
    onSelect: () -> Unit,
    onBuy: () -> Unit,
    onEquip: () -> Unit
) {
    val cardState = when {
        isEquipped -> 2
        isUnlocked -> 1
        else -> 0
    }
    var previousUnlocked by remember { mutableStateOf(isUnlocked) }
    var previousEquipped by remember { mutableStateOf(isEquipped) }
    var flashActive by remember { mutableStateOf(false) }
    val popScale = remember { Animatable(1f) }
    val iconScale = remember { Animatable(1f) }

    LaunchedEffect(isUnlocked, isEquipped) {
        val justUnlocked = !previousUnlocked && isUnlocked
        val justEquipped = !previousEquipped && isEquipped
        previousUnlocked = isUnlocked
        previousEquipped = isEquipped

        if (justUnlocked || justEquipped) {
            flashActive = true
            popScale.snapTo(1f)
            iconScale.snapTo(1f)
            popScale.animateTo(
                targetValue = 1.035f,
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
            )
            iconScale.animateTo(
                targetValue = 1.14f,
                animationSpec = tween(durationMillis = 130, easing = FastOutSlowInEasing)
            )
            iconScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            kotlinx.coroutines.delay(180L)
            flashActive = false
        }
    }

    val targetBorderColor = when {
        flashActive -> Color(0xFF00C853)
        isSelected -> Color(0xFF111111)
        else -> Color(0xFFE5E5EA)
    }
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(durationMillis = 240),
        label = "skin_card_border_color"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (flashActive || isSelected) 2.dp else 1.dp,
        animationSpec = tween(durationMillis = 200),
        label = "skin_card_border_width"
    )
    val cardElevation by animateDpAsState(
        targetValue = when {
            flashActive -> 8.dp
            isSelected -> 4.dp
            else -> 1.dp
        },
        animationSpec = tween(durationMillis = 220),
        label = "skin_card_elevation"
    )
    val containerColor by animateColorAsState(
        targetValue = if (flashActive) Color(0xFFF3FBF5) else Color.White,
        animationSpec = tween(durationMillis = 240),
        label = "skin_card_bg_color"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = cardElevation),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            }
            .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
            .clickable { onSelect() }
            .testTag("skin_item_card_$name")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .graphicsLayer {
                        scaleX = iconScale.value
                        scaleY = iconScale.value
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF6F6F9)),
                contentAlignment = Alignment.Center
            ) {
                previewContent()
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111111)
                )
                Spacer(modifier = Modifier.height(2.dp))
                AnimatedContent(
                    targetState = cardState,
                    transitionSpec = {
                        (fadeIn(tween(200)) + slideInHorizontally(tween(200)) { 12 }) togetherWith
                            (fadeOut(tween(150)) + slideOutHorizontally(tween(150)) { -12 })
                    },
                    label = "skin_status_text_anim"
                ) { state ->
                    when (state) {
                        2 -> Text(
                            text = "Equipped",
                            fontSize = 11.sp,
                            color = Color(0xFF00C853),
                            fontWeight = FontWeight.Bold
                        )
                        1 -> Text(
                            text = "Unlocked",
                            fontSize = 11.sp,
                            color = Color(0xFF00C853),
                            fontWeight = FontWeight.Bold
                        )
                        else -> Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = null,
                                tint = Color(0xFFFFB300),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${com.example.util.FormatUtils.formatCoins(price)} Coins",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF444444)
                            )
                        }
                    }
                }
            }

            // Animated Equipped / Equip / Buy button right in place
            AnimatedContent(
                targetState = cardState,
                transitionSpec = {
                    (fadeIn(tween(220)) + scaleIn(
                        initialScale = 0.78f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )) togetherWith (fadeOut(tween(140)) + scaleOut(
                        targetScale = 0.8f,
                        animationSpec = tween(140)
                    ))
                },
                label = "skin_action_button_anim"
            ) { state ->
                when (state) {
                    2 -> {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFE8F5E9)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF2E7D32),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "ACTIVE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }
                    1 -> {
                        Button(
                            onClick = onEquip,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111111)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = "EQUIP",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    else -> {
                        val canAfford = true
                        Button(
                            onClick = onBuy,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (canAfford) Color(0xFFFFB300) else Color(0xFFE0E0E0)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (canAfford) Icons.Default.ShoppingCart else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = if (canAfford) Color.White else Color(0xFF888888),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = com.example.util.FormatUtils.formatCoins(price),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (canAfford) Color.White else Color(0xFF888888)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SingleArrowStaticCanvas(
    skin: ArrowSkin,
    angleDeg: Float,
    dotSkin: DotSkin = DotSkinCatalog.CLASSIC,
    showDot: Boolean = true,
    maximizePreview: Boolean = false,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val arrowBitmap = com.example.ui.components.rememberArrowImageBitmap(skin.imageResId)
    val dotBitmap = if (showDot) com.example.ui.components.rememberArrowImageBitmap(dotSkin.imageResId) else null
    val dotRotationDeg: Float
    val tipPulseScale: Float
    if (showDot) {
        val dotTransition = rememberInfiniteTransition(label = "arrow_tip_dot_anim")
        dotRotationDeg = if (dotSkin.rotatesClockwise) {
            val rot by dotTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2600, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "arrow_tip_dot_spin_cw"
            )
            rot
        } else {
            0f
        }
        val pulse by dotTransition.animateFloat(
            initialValue = 0.88f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(
                animation = tween(1050, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "arrow_tip_dot_pulse"
        )
        tipPulseScale = pulse
    } else {
        dotRotationDeg = 0f
        tipPulseScale = 1.0f
    }

    Canvas(modifier = modifier) {
        val cX = size.width / 2f
        val cY = size.height / 2f

        if (maximizePreview && !showDot && skin.isFullArrowImage && arrowBitmap != null) {
            // Center the full custom illustrated arrow PNG and fit its rotated bounding radius cleanly across 360°
            val boxSize = size.minDimension
            val aspect = arrowBitmap.height.toFloat() / arrowBitmap.width.toFloat()
            val diagFactor = kotlin.math.sqrt(1f + aspect * aspect)
            val drawW = (boxSize * 0.955f) / diagFactor
            val drawH = drawW * aspect
            translate(left = cX, top = cY) {
                rotate(degrees = angleDeg, pivot = Offset.Zero) {
                    drawImage(
                        image = arrowBitmap,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(arrowBitmap.width, arrowBitmap.height),
                        dstOffset = IntOffset(
                            x = (-drawW / 2f).roundToInt(),
                            y = (-drawH / 2f).roundToInt()
                        ),
                        dstSize = IntSize(
                            width = drawW.roundToInt().coerceAtLeast(1),
                            height = drawH.roundToInt().coerceAtLeast(1)
                        ),
                        filterQuality = FilterQuality.High
                    )
                }
            }
            return@Canvas
        }

        val strokeWidthPx: Float
        val headWingLengthPx: Float
        val arrowLength: Float
        if (maximizePreview && !showDot) {
            val boxSize = size.minDimension
            val maxSpan = boxSize * 0.955f
            strokeWidthPx = (boxSize * 0.092f).coerceAtLeast(3f)
            arrowLength = (maxSpan - strokeWidthPx).coerceAtLeast(boxSize * 0.5f)
            headWingLengthPx = arrowLength * (skin.headWingLengthDp / 185f)
        } else {
            val scaleFactor = (size.width / 180f).coerceIn(0.42f, 1.15f)
            strokeWidthPx = with(density) { (skin.strokeWidthDp * scaleFactor).dp.toPx() }.coerceAtLeast(3f)
            headWingLengthPx = with(density) { (skin.headWingLengthDp * scaleFactor).dp.toPx() }.coerceAtLeast(10f)
            arrowLength = size.width * 0.72f
        }
        val halfL = arrowLength / 2f

        val angleRad = Math.toRadians(angleDeg.toDouble())
        val tipX = (cX + halfL * cos(angleRad)).toFloat()
        val tipY = (cY + halfL * sin(angleRad)).toFloat()
        val tailX = (cX - halfL * cos(angleRad)).toFloat()
        val tailY = (cY - halfL * sin(angleRad)).toFloat()

        val pos = ArrowPosition(
            centerX = cX,
            centerY = cY,
            angleDeg = angleDeg,
            lengthPx = arrowLength,
            tipX = tipX,
            tipY = tipY,
            tailX = tailX,
            tailY = tailY
        )

        drawSkinObject(
            pos = pos,
            skin = skin,
            strokeWidthPx = strokeWidthPx,
            headWingLengthPx = headWingLengthPx,
            tipPulseScale = tipPulseScale,
            density = density,
            dotSkin = dotSkin,
            showArrow = true,
            showDot = showDot,
            arrowBitmap = arrowBitmap,
            dotBitmap = dotBitmap,
            dotRotationDeg = dotRotationDeg
        )
    }
}

@Composable
fun SingleDotStaticCanvas(
    dot: DotSkin,
    pulseScale: Float = 1.0f,
    rotationDeg: Float = 0f,
    renderScale: Float = 1.0f,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val dotBitmap = com.example.ui.components.rememberArrowImageBitmap(dot.imageResId)

    Canvas(modifier = modifier) {
        val cX = size.width / 2f
        val cY = size.height / 2f
        val centerOffset = Offset(cX, cY)

        if (dotBitmap != null) {
            // Render directly at target pixel size so the high-res PNG stays razor sharp
            val baseDiameterPx = with(density) { (dot.glowRadiusDp * 1.45f * renderScale).dp.toPx() }
            val maxSafePx = minOf(size.width, size.height) * 0.90f
            val drawSizePx = baseDiameterPx.coerceAtMost(maxSafePx).roundToInt().coerceAtLeast(1)
            val half = drawSizePx / 2
            translate(left = cX, top = cY) {
                rotate(degrees = rotationDeg, pivot = Offset.Zero) {
                    drawImage(
                        image = dotBitmap,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(dotBitmap.width, dotBitmap.height),
                        dstOffset = IntOffset(-half, -half),
                        dstSize = IntSize(drawSizePx, drawSizePx),
                        filterQuality = FilterQuality.High
                    )
                }
            }
            return@Canvas
        }

        val baseGlowRadiusPx = with(density) { dot.glowRadiusDp.dp.toPx() } * 0.45f
        val glowRadiusPx = baseGlowRadiusPx * pulseScale
        val coreRadiusPx = with(density) { 6.dp.toPx() }

        scale(scaleX = renderScale, scaleY = renderScale, pivot = centerOffset) {
            when (dot.style) {
            com.example.model.DotStyle.CLASSIC_TARGET -> {
                val orbR = coreRadiusPx * (1.72f + (pulseScale - 1f) * 0.18f)
                val outerHaloR = orbR * (1.42f + (pulseScale - 1f) * 0.16f)
                val rimStroke = with(density) { 1.15.dp.toPx() }
                // Soft radiant red outer glow matching user reference
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to dot.glowColor.copy(alpha = 0.85f),
                            0.46f to dot.glowColor.copy(alpha = 0.55f),
                            0.74f to dot.glowColor.copy(alpha = 0.20f),
                            1.0f to Color.Transparent
                        ),
                        center = centerOffset,
                        radius = outerHaloR
                    ),
                    radius = outerHaloR,
                    center = centerOffset
                )
                // Vivid solid scarlet orb core
                drawCircle(
                    color = dot.centerColor,
                    radius = orbR,
                    center = centerOffset
                )
                // Crisp dark maroon outer rim ring
                drawCircle(
                    color = dot.accentColor,
                    radius = orbR,
                    center = centerOffset,
                    style = Stroke(width = rimStroke)
                )
            }
            com.example.model.DotStyle.CROSSHAIR -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.35f), radius = glowRadiusPx, center = centerOffset)
                drawCircle(color = dot.glowColor, radius = coreRadiusPx * 1.8f, center = centerOffset, style = Stroke(width = with(density) { 1.2.dp.toPx() }))
                val arm = coreRadiusPx * 2.4f
                drawLine(color = dot.glowColor, start = Offset(cX - arm, cY), end = Offset(cX + arm, cY), strokeWidth = with(density) { 1.5.dp.toPx() })
                drawLine(color = dot.glowColor, start = Offset(cX, cY - arm), end = Offset(cX, cY + arm), strokeWidth = with(density) { 1.5.dp.toPx() })
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 0.6f, center = centerOffset)
            }
            com.example.model.DotStyle.PULSE_RINGS -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.25f), radius = glowRadiusPx * 1.3f, center = centerOffset)
                drawCircle(color = dot.glowColor.copy(alpha = 0.5f), radius = glowRadiusPx * 0.85f, center = centerOffset, style = Stroke(width = with(density) { 1.5.dp.toPx() }))
                drawCircle(color = dot.centerColor, radius = coreRadiusPx, center = centerOffset)
            }
            com.example.model.DotStyle.ENERGY_ORB -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.45f), radius = glowRadiusPx, center = centerOffset)
                drawCircle(color = dot.accentColor.copy(alpha = 0.8f), radius = coreRadiusPx * 1.4f, center = centerOffset)
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 0.9f, center = centerOffset)
            }
            com.example.model.DotStyle.STAR_CORE -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.4f), radius = glowRadiusPx, center = centerOffset)
                val rayLength = coreRadiusPx * 3.2f * pulseScale
                drawLine(color = dot.glowColor, start = Offset(cX - rayLength, cY), end = Offset(cX + rayLength, cY), strokeWidth = with(density) { 2.dp.toPx() }, cap = StrokeCap.Round)
                drawLine(color = dot.glowColor, start = Offset(cX, cY - rayLength), end = Offset(cX, cY + rayLength), strokeWidth = with(density) { 2.dp.toPx() }, cap = StrokeCap.Round)
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 1.1f, center = centerOffset)
            }
            com.example.model.DotStyle.DIAMOND_CRYSTAL -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.35f), radius = glowRadiusPx, center = centerOffset)
                val diamondPath = Path().apply {
                    moveTo(cX, cY - coreRadiusPx * 1.8f)
                    lineTo(cX + coreRadiusPx * 1.5f, cY)
                    lineTo(cX, cY + coreRadiusPx * 1.8f)
                    lineTo(cX - coreRadiusPx * 1.5f, cY)
                    close()
                }
                drawPath(path = diamondPath, color = dot.glowColor, style = Stroke(width = with(density) { 1.5.dp.toPx() }))
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 0.7f, center = centerOffset)
            }
            com.example.model.DotStyle.BIOHAZARD -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.3f), radius = glowRadiusPx, center = centerOffset)
                drawCircle(color = dot.glowColor, radius = coreRadiusPx * 1.8f, center = centerOffset, style = Stroke(width = with(density) { 2.dp.toPx() }))
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 0.9f, center = centerOffset)
            }
            com.example.model.DotStyle.CYBER_CHIP -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.3f), radius = glowRadiusPx, center = centerOffset)
                drawRect(color = dot.glowColor, topLeft = Offset(cX - coreRadiusPx * 1.2f, cY - coreRadiusPx * 1.2f), size = androidx.compose.ui.geometry.Size(coreRadiusPx * 2.4f, coreRadiusPx * 2.4f), style = Stroke(width = with(density) { 1.5.dp.toPx() }))
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 0.6f, center = centerOffset)
            }
            com.example.model.DotStyle.BLACK_HOLE -> {
                drawCircle(brush = Brush.radialGradient(listOf(dot.centerColor, dot.glowColor, Color.Transparent), center = centerOffset, radius = glowRadiusPx * 1.3f), radius = glowRadiusPx * 1.3f, center = centerOffset)
                drawCircle(color = Color(0xFF111122), radius = coreRadiusPx * 1.1f, center = centerOffset)
                drawCircle(color = dot.glowColor, radius = coreRadiusPx * 1.2f, center = centerOffset, style = Stroke(width = with(density) { 1.5.dp.toPx() }))
            }
            com.example.model.DotStyle.LOTUS_ZEN -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.3f), radius = glowRadiusPx, center = centerOffset)
                for (i in 0 until 6) {
                    val ang = Math.toRadians((i * 60).toDouble())
                    val px = (cX + coreRadiusPx * 1.2f * Math.cos(ang)).toFloat()
                    val py = (cY + coreRadiusPx * 1.2f * Math.sin(ang)).toFloat()
                    drawCircle(color = dot.glowColor, radius = coreRadiusPx * 0.5f, center = Offset(px, py))
                }
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 0.8f, center = centerOffset)
            }
            com.example.model.DotStyle.HEART_PULSE -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.35f), radius = glowRadiusPx, center = centerOffset)
                val heartPath = Path().apply {
                    moveTo(cX, cY + coreRadiusPx * 0.5f)
                    lineTo(cX - coreRadiusPx * 1.4f, cY - coreRadiusPx * 0.8f)
                    lineTo(cX - coreRadiusPx * 0.7f, cY - coreRadiusPx * 1.7f)
                    lineTo(cX, cY - coreRadiusPx * 0.6f)
                    lineTo(cX + coreRadiusPx * 0.7f, cY - coreRadiusPx * 1.7f)
                    lineTo(cX + coreRadiusPx * 1.4f, cY - coreRadiusPx * 0.8f)
                    close()
                }
                drawPath(path = heartPath, color = dot.glowColor)
            }
            com.example.model.DotStyle.RADAR_SWEEP -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.7f), radius = coreRadiusPx * 2.2f * pulseScale, center = centerOffset, style = Stroke(width = with(density) { 1.dp.toPx() }))
                val lineOffset = coreRadiusPx * 2.8f
                drawLine(color = dot.glowColor, start = Offset(cX - lineOffset, cY), end = Offset(cX + lineOffset, cY), strokeWidth = with(density) { 0.75.dp.toPx() })
                drawLine(color = dot.glowColor, start = Offset(cX, cY - lineOffset), end = Offset(cX, cY + lineOffset), strokeWidth = with(density) { 0.75.dp.toPx() })
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 0.6f, center = centerOffset)
            }
            com.example.model.DotStyle.SUN_FLARE -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.3f), radius = glowRadiusPx * 1.3f, center = centerOffset)
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 1.3f * pulseScale, center = centerOffset)
            }
            com.example.model.DotStyle.MAGIC_RUNE -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.35f), radius = glowRadiusPx, center = centerOffset)
                drawCircle(color = dot.glowColor, radius = coreRadiusPx * 1.8f, center = centerOffset, style = Stroke(width = with(density) { 1.2.dp.toPx() }))
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 0.8f, center = centerOffset)
            }
            com.example.model.DotStyle.SHIELD_AEGIS -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.32f), radius = glowRadiusPx, center = centerOffset)
                val shieldPath = Path().apply {
                    moveTo(cX, cY - coreRadiusPx * 1.8f)
                    lineTo(cX + coreRadiusPx * 1.4f, cY - coreRadiusPx * 0.9f)
                    lineTo(cX + coreRadiusPx * 1.1f, cY + coreRadiusPx * 1.3f)
                    lineTo(cX, cY + coreRadiusPx * 2.1f)
                    lineTo(cX - coreRadiusPx * 1.1f, cY + coreRadiusPx * 1.3f)
                    lineTo(cX - coreRadiusPx * 1.4f, cY - coreRadiusPx * 0.9f)
                    close()
                }
                drawPath(path = shieldPath, color = dot.glowColor)
                drawPath(path = shieldPath, color = Color.White, style = Stroke(width = with(density) { 1.2.dp.toPx() }))
            }
            com.example.model.DotStyle.SKULL_VIPER -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.3f), radius = glowRadiusPx, center = centerOffset)
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 1.2f, center = centerOffset)
                drawCircle(color = Color.White, radius = coreRadiusPx * 0.3f, center = Offset(cX - coreRadiusPx * 0.5f, cY - coreRadiusPx * 0.2f))
                drawCircle(color = Color.White, radius = coreRadiusPx * 0.3f, center = Offset(cX + coreRadiusPx * 0.5f, cY - coreRadiusPx * 0.2f))
            }
            com.example.model.DotStyle.YIN_YANG -> {
                val rad = coreRadiusPx * 1.8f
                drawCircle(color = Color.Black, radius = rad, center = centerOffset)
                drawCircle(color = Color.White, radius = rad, center = centerOffset, style = Stroke(width = with(density) { 1.5.dp.toPx() }))
                drawCircle(color = Color.White, radius = rad * 0.5f, center = Offset(cX, cY - rad * 0.5f))
                drawCircle(color = Color.Black, radius = rad * 0.5f, center = Offset(cX, cY + rad * 0.5f))
            }
            com.example.model.DotStyle.NEO_HEXAGON -> {
                val hexPath = Path()
                val radius = coreRadiusPx * 2.2f * pulseScale
                for (i in 0..5) {
                    val angle = Math.toRadians((i * 60).toDouble())
                    val hx = (cX + radius * Math.cos(angle)).toFloat()
                    val hy = (cY + radius * Math.sin(angle)).toFloat()
                    if (i == 0) hexPath.moveTo(hx, hy) else hexPath.lineTo(hx, hy)
                }
                hexPath.close()
                drawPath(path = hexPath, color = dot.glowColor, style = Stroke(width = with(density) { 1.5.dp.toPx() }))
                drawCircle(color = dot.centerColor, radius = coreRadiusPx, center = centerOffset)
            }
            com.example.model.DotStyle.EMERALD_GEM -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.35f), radius = glowRadiusPx, center = centerOffset)
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 1.2f, center = centerOffset)
                drawCircle(color = Color.White.copy(alpha = 0.6f), radius = coreRadiusPx * 0.4f, center = Offset(cX - coreRadiusPx * 0.4f, cY - coreRadiusPx * 0.4f))
            }
            com.example.model.DotStyle.SUPERNOVA_BLAST -> {
                drawCircle(brush = Brush.sweepGradient(listOf(Color(0xFFE040FB), Color(0xFF00E5FF), Color(0xFFFFEA00), Color(0xFFE040FB)), center = centerOffset), radius = coreRadiusPx * 2.2f, center = centerOffset)
                drawCircle(color = Color.White.copy(alpha = 0.7f), radius = coreRadiusPx * 1.1f, center = centerOffset)
            }
            com.example.model.DotStyle.ANCIENT_EYE -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.35f), radius = glowRadiusPx, center = centerOffset)
                val eyeWidth = coreRadiusPx * 2.2f
                val eyeHeight = coreRadiusPx * 1.2f
                val eyePath = Path().apply {
                    moveTo(cX - eyeWidth, cY)
                    quadraticTo(cX, cY - eyeHeight, cX + eyeWidth, cY)
                    quadraticTo(cX, cY + eyeHeight, cX - eyeWidth, cY)
                    close()
                }
                drawPath(path = eyePath, color = dot.centerColor, style = Stroke(width = with(density) { 1.8.dp.toPx() }))
                drawCircle(color = dot.glowColor, radius = coreRadiusPx * 0.7f, center = centerOffset)
                drawCircle(color = dot.accentColor, radius = coreRadiusPx * 0.35f, center = centerOffset)
            }
            com.example.model.DotStyle.SNOWFLAKE_ICE -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.3f), radius = glowRadiusPx, center = centerOffset)
                val armLen = coreRadiusPx * 2.2f * pulseScale
                for (i in 0 until 6) {
                    val ang = Math.toRadians((i * 60).toDouble())
                    val endX = (cX + armLen * Math.cos(ang)).toFloat()
                    val endY = (cY + armLen * Math.sin(ang)).toFloat()
                    drawLine(color = dot.glowColor, start = centerOffset, end = Offset(endX, endY), strokeWidth = with(density) { 1.6.dp.toPx() }, cap = StrokeCap.Round)
                    val midX = (cX + armLen * 0.6f * Math.cos(ang)).toFloat()
                    val midY = (cY + armLen * 0.6f * Math.sin(ang)).toFloat()
                    val pAng1 = ang + Math.PI / 4
                    val pAng2 = ang - Math.PI / 4
                    val pLen = armLen * 0.35f
                    drawLine(color = dot.accentColor, start = Offset(midX, midY), end = Offset((midX + pLen * Math.cos(pAng1)).toFloat(), (midY + pLen * Math.sin(pAng1)).toFloat()), strokeWidth = with(density) { 1.2.dp.toPx() })
                    drawLine(color = dot.accentColor, start = Offset(midX, midY), end = Offset((midX + pLen * Math.cos(pAng2)).toFloat(), (midY + pLen * Math.sin(pAng2)).toFloat()), strokeWidth = with(density) { 1.2.dp.toPx() })
                }
                drawCircle(color = Color.White, radius = coreRadiusPx * 0.5f, center = centerOffset)
            }
            com.example.model.DotStyle.FIRE_COMET -> {
                drawCircle(brush = Brush.radialGradient(listOf(dot.accentColor, dot.glowColor, Color.Transparent), center = centerOffset, radius = glowRadiusPx * 1.2f), radius = glowRadiusPx * 1.2f, center = centerOffset)
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 1.3f * pulseScale, center = centerOffset)
                drawCircle(color = dot.accentColor, radius = coreRadiusPx * 0.6f, center = centerOffset)
            }
            com.example.model.DotStyle.SHURIKEN_STAR -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.25f), radius = glowRadiusPx, center = centerOffset)
                val sPath = Path()
                val outerR = coreRadiusPx * 2.2f * pulseScale
                val innerR = coreRadiusPx * 0.7f
                for (i in 0 until 8) {
                    val r = if (i % 2 == 0) outerR else innerR
                    val ang = Math.toRadians((i * 45).toDouble())
                    val px = (cX + r * Math.cos(ang)).toFloat()
                    val py = (cY + r * Math.sin(ang)).toFloat()
                    if (i == 0) sPath.moveTo(px, py) else sPath.lineTo(px, py)
                }
                sPath.close()
                drawPath(path = sPath, color = dot.centerColor)
                drawPath(path = sPath, color = dot.glowColor, style = Stroke(width = with(density) { 1.4.dp.toPx() }))
                drawCircle(color = Color(0xFF1E1E24), radius = coreRadiusPx * 0.45f, center = centerOffset)
            }
            com.example.model.DotStyle.COMPASS_ROSE -> {
                drawCircle(color = dot.glowColor.copy(alpha = 0.35f), radius = glowRadiusPx, center = centerOffset)
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 1.8f, center = centerOffset, style = Stroke(width = with(density) { 1.5.dp.toPx() }))
                val armLen = coreRadiusPx * 2.2f * pulseScale
                for (i in 0 until 4) {
                    val ang = Math.toRadians((i * 90).toDouble())
                    val endX = (cX + armLen * Math.cos(ang)).toFloat()
                    val endY = (cY + armLen * Math.sin(ang)).toFloat()
                    drawLine(color = dot.accentColor, start = centerOffset, end = Offset(endX, endY), strokeWidth = with(density) { 2.dp.toPx() }, cap = StrokeCap.Round)
                }
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 0.7f, center = centerOffset)
                drawCircle(color = Color.White, radius = coreRadiusPx * 0.3f, center = centerOffset)
            }
            com.example.model.DotStyle.PRECISION_RING -> {
                drawCircle(
                    color = dot.glowColor.copy(alpha = 0.22f),
                    radius = glowRadiusPx,
                    center = centerOffset
                )
                val ringR = coreRadiusPx * 1.95f * pulseScale
                val ringStroke = with(density) { 2.dp.toPx() }
                val arcSize = androidx.compose.ui.geometry.Size(ringR * 2f, ringR * 2f)
                val arcTopLeft = Offset(cX - ringR, cY - ringR)
                for (startAng in listOf(-32f, 58f, 148f, 238f)) {
                    drawArc(
                        color = dot.accentColor,
                        startAngle = startAng,
                        sweepAngle = 64f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = ringStroke, cap = StrokeCap.Round)
                    )
                }
                val tickInner = ringR * 0.78f
                val tickOuter = ringR * 1.28f
                val tickStroke = with(density) { 1.6.dp.toPx() }
                for (i in 0 until 4) {
                    val ang = Math.toRadians((i * 90).toDouble())
                    drawLine(
                        color = dot.centerColor,
                        start = Offset((cX + tickInner * cos(ang)).toFloat(), (cY + tickInner * sin(ang)).toFloat()),
                        end = Offset((cX + tickOuter * cos(ang)).toFloat(), (cY + tickOuter * sin(ang)).toFloat()),
                        strokeWidth = tickStroke,
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 0.95f, center = centerOffset)
                drawCircle(color = Color.White, radius = coreRadiusPx * 0.42f, center = centerOffset)
            }
            com.example.model.DotStyle.ECLIPSE_HALO -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            dot.glowColor.copy(alpha = 0.55f),
                            dot.accentColor.copy(alpha = 0.25f),
                            Color.Transparent
                        ),
                        center = centerOffset,
                        radius = glowRadiusPx * 1.35f
                    ),
                    radius = glowRadiusPx * 1.35f,
                    center = centerOffset
                )
                drawCircle(color = dot.glowColor, radius = coreRadiusPx * 1.55f * pulseScale, center = centerOffset)
                drawCircle(color = dot.accentColor, radius = coreRadiusPx * 1.32f * pulseScale, center = centerOffset)
                drawCircle(color = dot.centerColor, radius = coreRadiusPx * 1.0f, center = centerOffset)
                drawCircle(
                    color = dot.accentColor,
                    radius = coreRadiusPx * 0.28f,
                    center = Offset(cX - coreRadiusPx * 0.34f, cY - coreRadiusPx * 0.34f)
                )
            }
            }
        }
    }
}
