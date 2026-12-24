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

enum class ArrowCollection(val title: String, val subtitle: String, val capacity: Int) {
    CLASSIC_SET("CLASSIC ARSENAL", "Core signature blade designs", 10),
    ELEMENTAL_SET("ELEMENTAL ARSENAL", "Stylized classic-shape elemental arrows", 10),
    FORGED_SET("FORGED ARSENAL", "Sleek precision-forged tactical blades", 10),
    MYTHIC_SET("MYTHIC ARSENAL", "Custom illustrated weapon arrows", 10)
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
    val isFullArrowImage: Boolean = false,
    val collection: ArrowCollection = ArrowCollection.CLASSIC_SET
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
        price = 100,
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
        price = 200,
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
        price = 300,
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
        price = 850,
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
        price = 600,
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
        price = 500,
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

    val SOLAR_EMBER = ArrowSkin(
        id = "skin_solar_ember",
        name = "Solar Ember",
        description = "Radiant amber-gold metal forged with blazing solar flare plasma veins.",
        price = 700,
        strokeColor = Color(0xFFE65100),
        tipGlowColor = Color(0xFFFFC107),
        tipCenterColor = Color(0xFFFFF8E1),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_solar_ember,
        imageTailFraction = 0.023f,
        imageTipFraction = 0.977f,
        collection = ArrowCollection.CLASSIC_SET
    )

    val CRIMSON_RUBY = ArrowSkin(
        id = "skin_crimson_ruby",
        name = "Crimson Ruby",
        description = "Deep faceted ruby gemstone bar with glossy scarlet reflections and glint.",
        price = 400,
        strokeColor = Color(0xFF9C0A24),
        tipGlowColor = Color(0xFFFF1744),
        tipCenterColor = Color(0xFFFFCDD2),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_crimson_ruby,
        imageTailFraction = 0.023f,
        imageTipFraction = 0.977f,
        collection = ArrowCollection.CLASSIC_SET
    )

    val COSMIC_NEBULA = ArrowSkin(
        id = "skin_cosmic_nebula",
        name = "Cosmic Nebula",
        description = "Deep indigo galaxy swirling with magenta plasma, cyan clouds and gold stardust.",
        price = 1000,
        strokeColor = Color(0xFF4A148C),
        tipGlowColor = Color(0xFFD500F9),
        tipCenterColor = Color(0xFFFFF3E0),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_cosmic_nebula,
        imageTailFraction = 0.023f,
        imageTipFraction = 0.977f,
        collection = ArrowCollection.CLASSIC_SET
    )

    // --- ELEMENTAL ARSENAL (10/10) — classic chevron shape between Classic (0–1,500) and Forged (1,620–1,790) ---

    val GLACIER_FANG = ArrowSkin(
        id = "skin_glacier_fang",
        name = "Glacier Fang",
        description = "Frosted crystal ice arrow with hanging icicles and sharp glacial V-head.",
        price = 1800,
        strokeColor = Color(0xFF0288D1),
        tipGlowColor = Color(0xFF80DEEA),
        tipCenterColor = Color(0xFFFFFFFF),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_glacier_fang,
        imageTailFraction = 0.0074f,
        imageTipFraction = 0.9871f,
        isFullArrowImage = true,
        collection = ArrowCollection.ELEMENTAL_SET
    )

    val MOLTEN_SHARD = ArrowSkin(
        id = "skin_molten_shard",
        name = "Molten Shard",
        description = "Cracked volcanic obsidian chevron arrow dripping with blazing molten lava.",
        price = 1900,
        strokeColor = Color(0xFFD84315),
        tipGlowColor = Color(0xFFFF6D00),
        tipCenterColor = Color(0xFFFFE082),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_molten_shard,
        imageTailFraction = 0.0092f,
        imageTipFraction = 0.9899f,
        isFullArrowImage = true,
        collection = ArrowCollection.ELEMENTAL_SET
    )

    val THORNWOOD_VINE = ArrowSkin(
        id = "skin_thornwood_vine",
        name = "Thornwood Vine",
        description = "Carved forest wood and emerald stone arrow wrapped in living leafy vines.",
        price = 1200,
        strokeColor = Color(0xFF2E7D32),
        tipGlowColor = Color(0xFF66BB6A),
        tipCenterColor = Color(0xFFE8F5E9),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_thornwood_vine,
        imageTailFraction = 0.0083f,
        imageTipFraction = 0.9909f,
        isFullArrowImage = true,
        collection = ArrowCollection.ELEMENTAL_SET
    )

    val VOLT_STRIKE = ArrowSkin(
        id = "skin_volt_strike",
        name = "Volt Strike",
        description = "High-voltage gold and cyan lightning crystal arrow with jagged energy wings.",
        price = 2000,
        strokeColor = Color(0xFF0277BD),
        tipGlowColor = Color(0xFFFFD600),
        tipCenterColor = Color(0xFFE0F7FA),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_volt_strike,
        imageTailFraction = 0.0091f,
        imageTipFraction = 0.9899f,
        isFullArrowImage = true,
        collection = ArrowCollection.ELEMENTAL_SET
    )

    val AMETHYST_SPIRE = ArrowSkin(
        id = "skin_amethyst_spire",
        name = "Amethyst Spire",
        description = "Translucent royal-violet crystal chevron sprouted with lavender prism shards.",
        price = 1300,
        strokeColor = Color(0xFF7B1FA2),
        tipGlowColor = Color(0xFFCE93D8),
        tipCenterColor = Color(0xFFF3E5F5),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_amethyst_spire,
        imageTailFraction = 0.0089f,
        imageTipFraction = 0.9902f,
        isFullArrowImage = true,
        collection = ArrowCollection.ELEMENTAL_SET
    )

    val TOXIC_CRYSTAL = ArrowSkin(
        id = "skin_toxic_crystal",
        name = "Toxic Crystal",
        description = "Neon acid-lime emerald crystal chevron arrow dripping glowing venom drops.",
        price = 1400,
        strokeColor = Color(0xFF2E7D32),
        tipGlowColor = Color(0xFF76FF03),
        tipCenterColor = Color(0xFFF1F8E9),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_toxic_crystal,
        imageTailFraction = 0.0086f,
        imageTipFraction = 0.9905f,
        isFullArrowImage = true,
        collection = ArrowCollection.ELEMENTAL_SET
    )

    val SOLAR_FLARE = ArrowSkin(
        id = "skin_solar_flare",
        name = "Solar Flare",
        description = "Golden amber sunstone chevron sculpted with blazing fiery crest flames.",
        price = 1600,
        strokeColor = Color(0xFFE65100),
        tipGlowColor = Color(0xFFFFC107),
        tipCenterColor = Color(0xFFFFF8E1),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_solar_flare,
        imageTailFraction = 0.0083f,
        imageTipFraction = 0.9909f,
        isFullArrowImage = true,
        collection = ArrowCollection.ELEMENTAL_SET
    )

    val SANDSTONE_RELIC = ArrowSkin(
        id = "skin_sandstone_relic",
        name = "Sandstone Relic",
        description = "Carved desert sandstone chevron inlaid with ancient gold and turquoise trim.",
        price = 1500,
        strokeColor = Color(0xFF8D6E63),
        tipGlowColor = Color(0xFF26C6DA),
        tipCenterColor = Color(0xFFFFF3E0),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_sandstone_relic,
        imageTailFraction = 0.0082f,
        imageTipFraction = 0.9910f,
        isFullArrowImage = true,
        collection = ArrowCollection.ELEMENTAL_SET
    )

    val CRIMSON_THORN = ArrowSkin(
        id = "skin_crimson_thorn",
        name = "Crimson Thorn",
        description = "Blood-ruby crystal chevron barbed with razor scarlet crystalline spines.",
        price = 1100,
        strokeColor = Color(0xFF8E0000),
        tipGlowColor = Color(0xFFFF1744),
        tipCenterColor = Color(0xFFFFCDD2),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_crimson_thorn,
        imageTailFraction = 0.0090f,
        imageTipFraction = 0.9901f,
        isFullArrowImage = true,
        collection = ArrowCollection.ELEMENTAL_SET
    )

    val VOID_PRISM = ArrowSkin(
        id = "skin_void_prism",
        name = "Void Prism",
        description = "Midnight-indigo galaxy crystal chevron streaked with magenta and cyan light.",
        price = 1700,
        strokeColor = Color(0xFF311B92),
        tipGlowColor = Color(0xFFE040FB),
        tipCenterColor = Color(0xFFE0F7FA),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_void_prism,
        imageTailFraction = 0.0087f,
        imageTipFraction = 0.9905f,
        isFullArrowImage = true,
        collection = ArrowCollection.ELEMENTAL_SET
    )

    // --- FORGED ARSENAL (10/10) — tactical tier between Elemental (1,510–1,600) and Mythic (1,800–3,500) ---

    val STEEL_RANGER = ArrowSkin(
        id = "skin_steel_ranger",
        name = "Steel Ranger",
        description = "Brushed silver-steel shaft with dark grip bands and streamlined grey feathers.",
        price = 2200,
        strokeColor = Color(0xFF546E7A),
        tipGlowColor = Color(0xFFCFD8DC),
        tipCenterColor = Color(0xFFFFFFFF),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_steel_ranger,
        imageTailFraction = 0.0080f,
        imageTipFraction = 0.9912f,
        isFullArrowImage = true,
        collection = ArrowCollection.FORGED_SET
    )

    val BRONZE_SENTINEL = ArrowSkin(
        id = "skin_bronze_sentinel",
        name = "Bronze Sentinel",
        description = "Antique bronze shaft with engraved rings and beveled copper spearhead tip.",
        price = 2300,
        strokeColor = Color(0xFF8D5B32),
        tipGlowColor = Color(0xFFD7A16C),
        tipCenterColor = Color(0xFFFFE0B2),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_bronze_sentinel,
        imageTailFraction = 0.0079f,
        imageTipFraction = 0.9913f,
        isFullArrowImage = true,
        collection = ArrowCollection.FORGED_SET
    )

    val JADE_STRIKER = ArrowSkin(
        id = "skin_jade_striker",
        name = "Jade Striker",
        description = "Matte jade shaft bound in polished brass with leaf-shaped steel broadhead.",
        price = 2400,
        strokeColor = Color(0xFF1B6B4F),
        tipGlowColor = Color(0xFF4CAF7D),
        tipCenterColor = Color(0xFFE8F5E9),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_jade_striker,
        imageTailFraction = 0.0080f,
        imageTipFraction = 0.9912f,
        isFullArrowImage = true,
        collection = ArrowCollection.FORGED_SET
    )

    val COBALT_LANCE = ArrowSkin(
        id = "skin_cobalt_lance",
        name = "Cobalt Lance",
        description = "Anodized sapphire-cobalt shaft with twin swept vanes and silver lance tip.",
        price = 2600,
        strokeColor = Color(0xFF1A43A8),
        tipGlowColor = Color(0xFF5C8AFF),
        tipCenterColor = Color(0xFFE3F2FD),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_cobalt_lance,
        imageTailFraction = 0.0080f,
        imageTipFraction = 0.9912f,
        isFullArrowImage = true,
        collection = ArrowCollection.FORGED_SET
    )

    val AMBER_HORNET = ArrowSkin(
        id = "skin_amber_hornet",
        name = "Amber Hornet",
        description = "Matte carbon shaft banded in honey-amber with sharp gold stinger head.",
        price = 2500,
        strokeColor = Color(0xFFE69A00),
        tipGlowColor = Color(0xFFFFC107),
        tipCenterColor = Color(0xFFFFF8E1),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_amber_hornet,
        imageTailFraction = 0.0079f,
        imageTipFraction = 0.9913f,
        isFullArrowImage = true,
        collection = ArrowCollection.FORGED_SET
    )

    val ARCTIC_SHARD = ArrowSkin(
        id = "skin_arctic_shard",
        name = "Arctic Shard",
        description = "Frosted pearl-silver arrow tipped with a sharp faceted glacial crystal.",
        price = 3000,
        strokeColor = Color(0xFF3E7FA3),
        tipGlowColor = Color(0xFF81D4FA),
        tipCenterColor = Color(0xFFFFFFFF),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_arctic_shard,
        imageTailFraction = 0.0080f,
        imageTipFraction = 0.9912f,
        isFullArrowImage = true,
        collection = ArrowCollection.FORGED_SET
    )

    val CRIMSON_VIPER = ArrowSkin(
        id = "skin_crimson_viper",
        name = "Crimson Viper",
        description = "Gunmetal steel shaft with glossy scarlet bands and forked viper broadhead.",
        price = 3100,
        strokeColor = Color(0xFFB71C1C),
        tipGlowColor = Color(0xFFEF5350),
        tipCenterColor = Color(0xFFFFEBEE),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_crimson_viper,
        imageTailFraction = 0.0078f,
        imageTipFraction = 0.9914f,
        isFullArrowImage = true,
        collection = ArrowCollection.FORGED_SET
    )

    val OBSIDIAN_EDGE = ArrowSkin(
        id = "skin_obsidian_edge",
        name = "Obsidian Edge",
        description = "Stealth matte-black carbon arrow with serrated obsidian broadhead blade.",
        price = 2800,
        strokeColor = Color(0xFF373244),
        tipGlowColor = Color(0xFF7E6FA3),
        tipCenterColor = Color(0xFFEDE7F6),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_obsidian_edge,
        imageTailFraction = 0.0080f,
        imageTipFraction = 0.9912f,
        isFullArrowImage = true,
        collection = ArrowCollection.FORGED_SET
    )

    val TITAN_BRASS = ArrowSkin(
        id = "skin_titan_brass",
        name = "Titan Brass",
        description = "Machined titanium-grey shaft with notched brass fins and hollow diamond tip.",
        price = 3300,
        strokeColor = Color(0xFF8C7335),
        tipGlowColor = Color(0xFFD9B85B),
        tipCenterColor = Color(0xFFFFF8E1),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_titan_brass,
        imageTailFraction = 0.0079f,
        imageTipFraction = 0.9913f,
        isFullArrowImage = true,
        collection = ArrowCollection.FORGED_SET
    )

    val PLASMA_DART = ArrowSkin(
        id = "skin_plasma_dart",
        name = "Plasma Dart",
        description = "Brushed chrome tactical arrow with compact fins and teal energy core tip.",
        price = 3500,
        strokeColor = Color(0xFF00798C),
        tipGlowColor = Color(0xFF26C6DA),
        tipCenterColor = Color(0xFFE0F7FA),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_plasma_dart,
        imageTailFraction = 0.0080f,
        imageTipFraction = 0.9912f,
        isFullArrowImage = true,
        collection = ArrowCollection.FORGED_SET
    )

    val DRAGON_FANG = ArrowSkin(
        id = "skin_dragon_fang",
        name = "Dragon Fang",
        description = "Obsidian dragon-rune shaft with forged ruby broadhead and blazing phoenix feathers.",
        price = 5000,
        strokeColor = Color(0xFFB71C1C),
        tipGlowColor = Color(0xFFFF5252),
        tipCenterColor = Color(0xFFFFD54F),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_dragon_fang,
        imageTailFraction = 0.0092f,
        imageTipFraction = 0.9901f,
        isFullArrowImage = true,
        collection = ArrowCollection.MYTHIC_SET
    )

    val CYBER_KATANA = ArrowSkin(
        id = "skin_cyber_katana",
        name = "Cyber Katana",
        description = "Brushed gunmetal shaft with holographic cyan plasma blade and razor energy fins.",
        price = 4500,
        strokeColor = Color(0xFF00ACC1),
        tipGlowColor = Color(0xFF00E5FF),
        tipCenterColor = Color(0xFFE0F7FA),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_cyber_katana,
        imageTailFraction = 0.0093f,
        imageTipFraction = 0.9899f,
        isFullArrowImage = true,
        collection = ArrowCollection.MYTHIC_SET
    )

    val SAKURA_SPIRIT = ArrowSkin(
        id = "skin_sakura_spirit",
        name = "Sakura Spirit",
        description = "Rose-gold lacquered arrow entwined with cherry blossoms and rose-quartz tip.",
        price = 4000,
        strokeColor = Color(0xFFAD1457),
        tipGlowColor = Color(0xFFFF80AB),
        tipCenterColor = Color(0xFFFCE4EC),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_sakura_spirit,
        imageTailFraction = 0.0092f,
        imageTipFraction = 0.9901f,
        isFullArrowImage = true,
        collection = ArrowCollection.MYTHIC_SET
    )

    val STORM_MJOLNIR = ArrowSkin(
        id = "skin_storm_mjolnir",
        name = "Storm Mjolnir",
        description = "Titanium sapphire spear crackling with high-voltage cyan lightning and wing fins.",
        price = 5800,
        strokeColor = Color(0xFF1565C0),
        tipGlowColor = Color(0xFF40C4FF),
        tipCenterColor = Color(0xFFFFFFFF),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_storm_mjolnir,
        imageTailFraction = 0.0092f,
        imageTipFraction = 0.9900f,
        isFullArrowImage = true,
        collection = ArrowCollection.MYTHIC_SET
    )

    val VOID_SOVEREIGN = ArrowSkin(
        id = "skin_void_sovereign",
        name = "Void Sovereign",
        description = "Mythic obsidian and 24K gold arrow powered by a pulsing violet void core.",
        price = 6500,
        strokeColor = Color(0xFF4A148C),
        tipGlowColor = Color(0xFFE040FB),
        tipCenterColor = Color(0xFFFFE57F),
        tailStyle = ArrowTailStyle.CLASSIC_SOLID,
        strokeWidthDp = 16f,
        headWingLengthDp = 75f,
        imageResId = com.example.R.drawable.arrow_skin_void_sovereign,
        imageTailFraction = 0.0089f,
        imageTipFraction = 0.9903f,
        isFullArrowImage = true,
        collection = ArrowCollection.MYTHIC_SET
    )

    val allSkins: List<ArrowSkin> = listOf(
        // Tier 1: Classic Arsenal (0 – 1k)
        CLASSIC,
        CYBER_CIRCUIT,
        ROYAL_GOLD,
        EMERALD_VIPER,
        CRIMSON_RUBY,
        FROST_GLACIER,
        AMETHYST_CRYSTAL,
        SOLAR_EMBER,
        MAGMA_FORGE,
        COSMIC_NEBULA,
        // Tier 2: Elemental Arsenal (1.1k – 2k)
        CRIMSON_THORN,
        THORNWOOD_VINE,
        AMETHYST_SPIRE,
        TOXIC_CRYSTAL,
        SANDSTONE_RELIC,
        SOLAR_FLARE,
        VOID_PRISM,
        GLACIER_FANG,
        MOLTEN_SHARD,
        VOLT_STRIKE,
        // Tier 3: Forged Arsenal (2.2k – 3.5k)
        STEEL_RANGER,
        BRONZE_SENTINEL,
        JADE_STRIKER,
        AMBER_HORNET,
        COBALT_LANCE,
        OBSIDIAN_EDGE,
        ARCTIC_SHARD,
        CRIMSON_VIPER,
        TITAN_BRASS,
        PLASMA_DART,
        // Tier 4: Mythic Arsenal (4k – 6.5k)
        SAKURA_SPIRIT,
        CYBER_KATANA,
        DRAGON_FANG,
        STORM_MJOLNIR,
        VOID_SOVEREIGN
    )

    fun getSkinById(id: String): ArrowSkin {
        return allSkins.find { it.id == id } ?: CLASSIC
    }
}

