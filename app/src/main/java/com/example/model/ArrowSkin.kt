package com.example.model

import androidx.compose.ui.graphics.Color

enum class ArrowTailStyle {
    CLASSIC_SOLID,
    RED_TIP_BEAM,
    REAL_ARCHER_ARROW,     // Realistic wooden shaft with eagle fletching & steel arrowhead
    BAMBOO_STICK,          // Natural green segmented bamboo shoot with leaf knots & sharp tip
    WOODEN_BRANCH_STICK,   // Rustic textured tree branch twig with bark ring details
    WATER_PIPE,            // Industrial copper/metallic plumber pipe with water jet nozzle
    CANDY_CANE,            // Crisp red and white spiral peppermint candy cane
    SNAKE_REALISTIC,       // Realistic slithering viper with scales, snake eyes & strike tongue
    DRAGON_KATANA,         // Authentic Japanese samurai katana blade with gold tsuba hilt
    LIGHTNING_BOLT,        // Sharp jagged electric storm zigzag with plasma orb tip
    NEON_CYBER,
    GOLDEN_CHROME,
    FIRE_EMBER,
    EMERALD_CRYSTAL,
    COSMIC_STAR,
    STEALTH_OBSIDIAN,
    RAINBOW_HYPER,
    MECHA_RAILGUN,
    ICE_SPIKE,
    ROYAL_SCEPTRE,
    SHADOW_ASSASSIN,
    TOXIC_PLAGUE,
    VALKYRIE_SPEAR,
    MAGMA_BURST,
    CHRONO_GEAR,
    BUBBLE_AQUA,
    PIXEL_RETRO,
    PIRATE_CUTLASS,
    ANGELIC_WING,
    VIKING_BATTLEAXE,
    ANUBIS_KHOPESH,
    NEON_LIGHTSABER,
    DRILL_ROCKET,
    DNA_HELIX,
    MAGIC_WAND_CRYSTAL,
    FISHBONE_HARPOON,
    GUITAR_HEADSTOCK,
    PENCIL_CRAYON,
    SCYTHE_REAPER,
    CIRCUIT_TRON,
    CACTUS_DESERT,
    FEATHER_QUILL,
    BICYCLE_CHAIN,
    LAVA_SWORD,
    CHESS_KNIGHT_LANCE,
    BARBED_WIRE,
    DIAMOND_PICKAXE,
    CHOPSTICKS_NOODLE,
    SPIDER_WEB_STRAND,
    LASER_GUN_BLASTER,
    OBSIDIAN_BLADE,
    ROYAL_GOLD_LANCE
}

data class ArrowSkin(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,
    val strokeColor: Color,
    val tipGlowColor: Color,
    val tipCenterColor: Color,
    val tailStyle: ArrowTailStyle,
    val strokeWidthDp: Float = 16f,
    val headWingLengthDp: Float = 75f,
    val headWingAngleDeg: Float = 36f,
    val glowRadiusDp: Float = 18f,
    val imageResId: Int? = null,
    val imageTailFraction: Float = 0.023f,
    val imageTipFraction: Float = 0.977f,
    val isFullArrowImage: Boolean = false
)

object ArrowSkinCatalog {
    val CLASSIC = ArrowSkin(
        id = "skin_classic",
        name = "Classic Minimal",
        description = "Pure black minimalist sharp arrow with high-visibility red laser tip.",
        price = 0,
        strokeColor = Color(0xFF111111),
        tipGlowColor = Color(0xFFFF3B30),
        tipCenterColor = Color(0xFFFF5A52),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f
    )

    val CYBER_CIRCUIT = ArrowSkin(
        id = "skin_cyber_circuit",
        name = "Cyber Circuit",
        description = "Glowing neon cyan circuit-trace arrow with deep midnight armor outline.",
        price = 250,
        strokeColor = Color(0xFF00B8FF),
        tipGlowColor = Color(0xFF00E5FF),
        tipCenterColor = Color(0xFFE0F7FA),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_cyber_circuit,
        imageTailFraction = 0.0227f,
        imageTipFraction = 0.9774f
    )

    val ROYAL_GOLD = ArrowSkin(
        id = "skin_royal_gold",
        name = "Royal Gold",
        description = "Ornate engraved 24K gold metallic arrow forged with crisp bevel shine.",
        price = 500,
        strokeColor = Color(0xFFD4A017),
        tipGlowColor = Color(0xFFFFB300),
        tipCenterColor = Color(0xFFFFF8E1),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_royal_gold,
        imageTailFraction = 0.0232f,
        imageTipFraction = 0.9774f
    )

    val EMERALD_VIPER = ArrowSkin(
        id = "skin_emerald_viper",
        name = "Emerald Viper",
        description = "Polished emerald dragon-scale shaft trimmed with golden-lime highlights.",
        price = 350,
        strokeColor = Color(0xFF0E7A4A),
        tipGlowColor = Color(0xFF00E676),
        tipCenterColor = Color(0xFFE8F5E9),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_emerald_viper,
        imageTailFraction = 0.023f,
        imageTipFraction = 0.977f
    )

    val MAGMA_FORGE = ArrowSkin(
        id = "skin_magma_forge",
        name = "Magma Forge",
        description = "Cracked volcanic obsidian bar split with blazing molten lava veins.",
        price = 650,
        strokeColor = Color(0xFFD84315),
        tipGlowColor = Color(0xFFFF6D00),
        tipCenterColor = Color(0xFFFFE082),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_magma_forge,
        imageTailFraction = 0.023f,
        imageTipFraction = 0.977f
    )

    val AMETHYST_CRYSTAL = ArrowSkin(
        id = "skin_amethyst_crystal",
        name = "Amethyst Crystal",
        description = "Faceted royal violet prism glowing with shimmering lavender starlight.",
        price = 850,
        strokeColor = Color(0xFF7B1FA2),
        tipGlowColor = Color(0xFFE040FB),
        tipCenterColor = Color(0xFFF3E5F5),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_amethyst_crystal,
        imageTailFraction = 0.023f,
        imageTipFraction = 0.977f
    )

    val FROST_GLACIER = ArrowSkin(
        id = "skin_frost_glacier",
        name = "Frost Glacier",
        description = "Arctic cyan crystal ice packed with sharp frost cracks and diamond glitter.",
        price = 1100,
        strokeColor = Color(0xFF0288D1),
        tipGlowColor = Color(0xFF00E5FF),
        tipCenterColor = Color(0xFFE1F5FE),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_frost_glacier,
        imageTailFraction = 0.023f,
        imageTipFraction = 0.977f
    )

    val COSMIC_NEBULA = ArrowSkin(
        id = "skin_cosmic_nebula",
        name = "Cosmic Nebula",
        description = "Deep indigo galaxy swirling with magenta plasma, cyan clouds and gold stardust.",
        price = 1500,
        strokeColor = Color(0xFF4A148C),
        tipGlowColor = Color(0xFFD500F9),
        tipCenterColor = Color(0xFFFFF3E0),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_cosmic_nebula,
        imageTailFraction = 0.023f,
        imageTipFraction = 0.977f
    )

    val DRAGON_FANG = ArrowSkin(
        id = "skin_dragon_fang",
        name = "Dragon Fang",
        description = "Obsidian dragon-rune shaft with forged ruby broadhead and blazing phoenix feathers.",
        price = 1800,
        strokeColor = Color(0xFFB71C1C),
        tipGlowColor = Color(0xFFFF5252),
        tipCenterColor = Color(0xFFFFD54F),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_dragon_fang,
        imageTailFraction = 0.0092f,
        imageTipFraction = 0.9901f,
        isFullArrowImage = true
    )

    val CYBER_KATANA = ArrowSkin(
        id = "skin_cyber_katana",
        name = "Cyber Katana",
        description = "Brushed gunmetal shaft with holographic cyan plasma blade and razor energy fins.",
        price = 2100,
        strokeColor = Color(0xFF00ACC1),
        tipGlowColor = Color(0xFF00E5FF),
        tipCenterColor = Color(0xFFE0F7FA),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_cyber_katana,
        imageTailFraction = 0.0093f,
        imageTipFraction = 0.9899f,
        isFullArrowImage = true
    )

    val SAKURA_SPIRIT = ArrowSkin(
        id = "skin_sakura_spirit",
        name = "Sakura Spirit",
        description = "Rose-gold lacquered arrow entwined with cherry blossoms and rose-quartz tip.",
        price = 2400,
        strokeColor = Color(0xFFAD1457),
        tipGlowColor = Color(0xFFFF80AB),
        tipCenterColor = Color(0xFFFCE4EC),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_sakura_spirit,
        imageTailFraction = 0.0092f,
        imageTipFraction = 0.9901f,
        isFullArrowImage = true
    )

    val STORM_MJOLNIR = ArrowSkin(
        id = "skin_storm_mjolnir",
        name = "Storm Mjolnir",
        description = "Titanium sapphire spear crackling with high-voltage cyan lightning and wing fins.",
        price = 2800,
        strokeColor = Color(0xFF1565C0),
        tipGlowColor = Color(0xFF40C4FF),
        tipCenterColor = Color(0xFFFFFFFF),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_storm_mjolnir,
        imageTailFraction = 0.0092f,
        imageTipFraction = 0.9900f,
        isFullArrowImage = true
    )

    val VOID_SOVEREIGN = ArrowSkin(
        id = "skin_void_sovereign",
        name = "Void Sovereign",
        description = "Mythic obsidian and 24K gold arrow powered by a pulsing violet void core.",
        price = 3500,
        strokeColor = Color(0xFF4A148C),
        tipGlowColor = Color(0xFFE040FB),
        tipCenterColor = Color(0xFFFFE57F),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_void_sovereign,
        imageTailFraction = 0.0089f,
        imageTipFraction = 0.9903f,
        isFullArrowImage = true
    )

    val allSkins: List<ArrowSkin> = listOf(
        CLASSIC,
        CYBER_CIRCUIT,
        EMERALD_VIPER,
        ROYAL_GOLD,
        MAGMA_FORGE,
        AMETHYST_CRYSTAL,
        FROST_GLACIER,
        COSMIC_NEBULA,
        DRAGON_FANG,
        CYBER_KATANA,
        SAKURA_SPIRIT,
        STORM_MJOLNIR,
        VOID_SOVEREIGN
    )

    fun getSkinById(id: String): ArrowSkin {
        return allSkins.find { it.id == id } ?: CLASSIC
    }
}

