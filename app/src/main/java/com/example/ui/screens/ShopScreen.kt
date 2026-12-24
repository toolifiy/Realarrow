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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArrowCollection
import com.example.model.ArrowSkin
import com.example.model.ArrowSkinCatalog
import com.example.model.DotCollection
import com.example.model.DotSkin
import com.example.model.DotSkinCatalog
import com.example.ui.components.ArrowPosition
import com.example.ui.components.drawSkinObject
import com.example.ui.components.drawThemedDot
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
    modifier: Modifier = Modifier,
    trialSkinExpiries: Map<String, Long> = emptyMap(),
    trialDotExpiries: Map<String, Long> = emptyMap(),
    onTrySkinAd: (ArrowSkin) -> Unit = {},
    onTryDotAd: (DotSkin) -> Unit = {}
) {
    var activeTab by remember { mutableStateOf(ShopTab.ARROW) }
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        com.example.util.AdManager.preloadRewarded(context)
    }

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

        val classicDotSkins = remember {
            DotSkinCatalog.allSkins
                .filter { it.collection == DotCollection.CLASSIC_DOTS }
                .sortedBy { it.price }
        }

        val vortexDotSkins = remember {
            DotSkinCatalog.allSkins
                .filter { it.collection == DotCollection.VORTEX_DOTS }
                .sortedBy { it.price }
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
                    val nowMs = System.currentTimeMillis()
                    if (tab == ShopTab.ARROW) {
                        val previewTrialExpiry = trialSkinExpiries[previewSkin.id] ?: 0L
                        val canTrySkin = !unlockedSkinIds.contains(previewSkin.id) && previewTrialExpiry <= nowMs
                        ArrowPreviewHero(
                            skin = previewSkin,
                            isCompact = isCompactScreen,
                            canTryWithAd = canTrySkin,
                            onTryWithAd = { onTrySkinAd(previewSkin) }
                        )
                    } else {
                        val previewTrialExpiry = trialDotExpiries[previewDot.id] ?: 0L
                        val canTryDot = !unlockedDotIds.contains(previewDot.id) && previewTrialExpiry <= nowMs
                        DotPreviewHero(
                            dot = previewDot,
                            isCompact = isCompactScreen,
                            canTryWithAd = canTryDot,
                            onTryWithAd = { onTryDotAd(previewDot) }
                        )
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
                            val nowMs = System.currentTimeMillis()
                            val trialExpiry = trialSkinExpiries[skin.id] ?: 0L
                            val isTrialActive = trialExpiry > nowMs
                            val isUnlocked = unlockedSkinIds.contains(skin.id) || isTrialActive
                            val isEquipped = equippedSkinId == skin.id
                            val isSelected = previewSkin.id == skin.id
                            val trialHoursLeft = if (isTrialActive) (((trialExpiry - nowMs) / 3600_000L) + 1L).coerceAtMost(24L) else null

                            SkinItemCard(
                                name = skin.name,
                                description = skin.description,
                                price = skin.price,
                                isUnlocked = isUnlocked,
                                isEquipped = isEquipped,
                                isSelected = isSelected,
                                userCoins = coins,
                                trialHoursLeft = trialHoursLeft,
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
                            val nowMs = System.currentTimeMillis()
                            val trialExpiry = trialSkinExpiries[skin.id] ?: 0L
                            val isTrialActive = trialExpiry > nowMs
                            val isUnlocked = unlockedSkinIds.contains(skin.id) || isTrialActive
                            val isEquipped = equippedSkinId == skin.id
                            val isSelected = previewSkin.id == skin.id
                            val trialHoursLeft = if (isTrialActive) (((trialExpiry - nowMs) / 3600_000L) + 1L).coerceAtMost(24L) else null

                            SkinItemCard(
                                name = skin.name,
                                description = skin.description,
                                price = skin.price,
                                isUnlocked = isUnlocked,
                                isEquipped = isEquipped,
                                isSelected = isSelected,
                                userCoins = coins,
                                trialHoursLeft = trialHoursLeft,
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
                            val nowMs = System.currentTimeMillis()
                            val trialExpiry = trialSkinExpiries[skin.id] ?: 0L
                            val isTrialActive = trialExpiry > nowMs
                            val isUnlocked = unlockedSkinIds.contains(skin.id) || isTrialActive
                            val isEquipped = equippedSkinId == skin.id
                            val isSelected = previewSkin.id == skin.id
                            val trialHoursLeft = if (isTrialActive) (((trialExpiry - nowMs) / 3600_000L) + 1L).coerceAtMost(24L) else null

                            SkinItemCard(
                                name = skin.name,
                                description = skin.description,
                                price = skin.price,
                                isUnlocked = isUnlocked,
                                isEquipped = isEquipped,
                                isSelected = isSelected,
                                userCoins = coins,
                                trialHoursLeft = trialHoursLeft,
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
                            val nowMs = System.currentTimeMillis()
                            val trialExpiry = trialSkinExpiries[skin.id] ?: 0L
                            val isTrialActive = trialExpiry > nowMs
                            val isUnlocked = unlockedSkinIds.contains(skin.id) || isTrialActive
                            val isEquipped = equippedSkinId == skin.id
                            val isSelected = previewSkin.id == skin.id
                            val trialHoursLeft = if (isTrialActive) (((trialExpiry - nowMs) / 3600_000L) + 1L).coerceAtMost(24L) else null

                            SkinItemCard(
                                name = skin.name,
                                description = skin.description,
                                price = skin.price,
                                isUnlocked = isUnlocked,
                                isEquipped = isEquipped,
                                isSelected = isSelected,
                                userCoins = coins,
                                trialHoursLeft = trialHoursLeft,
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
                        item(key = "header_classic_dots") {
                            ArrowCollectionHeader(
                                title = DotCollection.CLASSIC_DOTS.title,
                                subtitle = DotCollection.CLASSIC_DOTS.subtitle,
                                count = classicDotSkins.size,
                                capacity = DotCollection.CLASSIC_DOTS.capacity
                            )
                        }

                        items(classicDotSkins, key = { it.id }) { dot ->
                            val nowMs = System.currentTimeMillis()
                            val trialExpiry = trialDotExpiries[dot.id] ?: 0L
                            val isTrialActive = trialExpiry > nowMs
                            val isUnlocked = unlockedDotIds.contains(dot.id) || isTrialActive
                            val isEquipped = equippedDotId == dot.id
                            val isSelected = previewDot.id == dot.id
                            val trialHoursLeft = if (isTrialActive) (((trialExpiry - nowMs) / 3600_000L) + 1L).coerceAtMost(24L) else null

                            SkinItemCard(
                                name = dot.name,
                                description = dot.description,
                                price = dot.price,
                                isUnlocked = isUnlocked,
                                isEquipped = isEquipped,
                                isSelected = isSelected,
                                userCoins = coins,
                                trialHoursLeft = trialHoursLeft,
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

                        item(key = "header_vortex_dots") {
                            Spacer(modifier = Modifier.height(10.dp))
                            ArrowCollectionHeader(
                                title = DotCollection.VORTEX_DOTS.title,
                                subtitle = DotCollection.VORTEX_DOTS.subtitle,
                                count = vortexDotSkins.size,
                                capacity = DotCollection.VORTEX_DOTS.capacity
                            )
                        }

                        items(vortexDotSkins, key = { it.id }) { dot ->
                            val nowMs = System.currentTimeMillis()
                            val trialExpiry = trialDotExpiries[dot.id] ?: 0L
                            val isTrialActive = trialExpiry > nowMs
                            val isUnlocked = unlockedDotIds.contains(dot.id) || isTrialActive
                            val isEquipped = equippedDotId == dot.id
                            val isSelected = previewDot.id == dot.id
                            val trialHoursLeft = if (isTrialActive) (((trialExpiry - nowMs) / 3600_000L) + 1L).coerceAtMost(24L) else null

                            SkinItemCard(
                                name = dot.name,
                                description = dot.description,
                                price = dot.price,
                                isUnlocked = isUnlocked,
                                isEquipped = isEquipped,
                                isSelected = isSelected,
                                userCoins = coins,
                                trialHoursLeft = trialHoursLeft,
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

                        if (vortexDotSkins.size < DotCollection.VORTEX_DOTS.capacity) {
                            item(key = "vortex_dots_coming_soon") {
                                val remaining = DotCollection.VORTEX_DOTS.capacity - vortexDotSkins.size
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F3F7)),
                                    border = BorderStroke(1.dp, Color(0x14000000)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "$remaining more Vortex dots coming soon",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF777777),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    )
                                }
                            }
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
private fun ArrowPreviewHero(
    skin: ArrowSkin,
    isCompact: Boolean = false,
    canTryWithAd: Boolean = false,
    onTryWithAd: () -> Unit = {}
) {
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
        Box(modifier = Modifier.fillMaxWidth()) {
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

            if (canTryWithAd) {
                TryWithAdCornerPill(
                    isCompact = isCompact,
                    onClick = onTryWithAd,
                    testTag = "try_arrow_ad_button",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(
                            top = if (isCompact) 4.dp else 8.dp,
                            end = if (isCompact) 6.dp else 10.dp
                        )
                )
            }
        }
    }
}

@Composable
private fun DotPreviewHero(
    dot: DotSkin,
    isCompact: Boolean = false,
    canTryWithAd: Boolean = false,
    onTryWithAd: () -> Unit = {}
) {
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
    val dotRotationDeg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (dot.rotatesClockwise) 2600 else 6000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "dot_hero_spin_continuous"
    )

    Card(
        shape = RoundedCornerShape(if (isCompact) 16.dp else 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0x0F000000)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dot_preview_hero")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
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

            if (canTryWithAd) {
                TryWithAdCornerPill(
                    isCompact = isCompact,
                    onClick = onTryWithAd,
                    testTag = "try_dot_ad_button",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(
                            top = if (isCompact) 4.dp else 8.dp,
                            end = if (isCompact) 6.dp else 10.dp
                        )
                )
            }
        }
    }
}

@Composable
private fun TryWithAdCornerPill(
    isCompact: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF111111))
                .padding(
                    horizontal = if (isCompact) 8.dp else 10.dp,
                    vertical = if (isCompact) 5.dp else 6.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Watch ad for 24h trial",
                tint = Color(0xFFFFD54F),
                modifier = Modifier.size(if (isCompact) 14.dp else 16.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "TRY 24H",
                fontSize = if (isCompact) 10.sp else 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
                color = Color.White,
                maxLines = 1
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
    trialHoursLeft: Long? = null,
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
                    color = Color(0xFF111111),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
                            text = if (trialHoursLeft != null) "Equipped • ${trialHoursLeft}h trial" else "Equipped",
                            fontSize = 11.sp,
                            color = Color(0xFF00C853),
                            fontWeight = FontWeight.Bold
                        )
                        1 -> Text(
                            text = if (trialHoursLeft != null) "Trial • ${trialHoursLeft}h left" else "Unlocked",
                            fontSize = 11.sp,
                            color = if (trialHoursLeft != null) Color(0xFFEF6C00) else Color(0xFF00C853),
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
        val rot by dotTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (dotSkin.rotatesClockwise) 2600 else 6000,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "arrow_tip_dot_spin_continuous"
        )
        dotRotationDeg = rot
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
            drawThemedDot(
                dot = dot,
                center = centerOffset,
                coreRadiusPx = coreRadiusPx,
                glowRadiusPx = glowRadiusPx,
                pulseScale = pulseScale,
                spinDeg = rotationDeg,
                density = density
            )
        }
    }
}
