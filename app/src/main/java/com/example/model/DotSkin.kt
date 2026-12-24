package com.example.model

import androidx.compose.ui.graphics.Color

enum class DotCollection(val title: String, val subtitle: String, val capacity: Int) {
    CLASSIC_DOTS("CLASSIC DOTS", "Themed cores matching Classic Arsenal", 10),
    VORTEX_DOTS("VORTEX DOTS", "Spinning energy vortex cores", 10)
}

enum class DotStyle {
    CLASSIC_TARGET,    // Classic Minimal — crimson orb with dark maroon rim & breathing red glow
    CYBER_CIRCUIT,     // Cyber Circuit — dark chip core, cyan traces & rotating scan arc
    ROYAL_GOLD,        // Royal Gold — 24K beveled gold medallion with rotating star glint
    EMERALD_VIPER,     // Emerald Viper — jade scale ring with pulsing vertical viper eye
    CRIMSON_RUBY,      // Crimson Ruby — faceted scarlet ruby octagon with bright glint flare
    FROST_GLACIER,     // Frost Glacier — arctic cyan core with slowly spinning 6-point snowflake
    AMETHYST_CRYSTAL,  // Amethyst Crystal — violet hex prism pulsing with lavender starlight
    SOLAR_EMBER,       // Solar Ember — liquid amber-gold sun orb with spinning solar corona rays
    MAGMA_FORGE,       // Magma Forge — cracked obsidian shell pulsing with molten lava fissures
    COSMIC_NEBULA,     // Cosmic Nebula — indigo galaxy orb with orbiting cyan/magenta stardust

    // Legacy enum entries kept only for backwards compatibility if referenced
    CROSSHAIR,
    PULSE_RINGS,
    ENERGY_ORB,
    STAR_CORE,
    DIAMOND_CRYSTAL,
    BIOHAZARD,
    CYBER_CHIP,
    BLACK_HOLE,
    LOTUS_ZEN,
    HEART_PULSE,
    RADAR_SWEEP,
    SUN_FLARE,
    MAGIC_RUNE,
    SHIELD_AEGIS,
    SKULL_VIPER,
    YIN_YANG,
    NEO_HEXAGON,
    EMERALD_GEM,
    SUPERNOVA_BLAST,
    ANCIENT_EYE,
    SNOWFLAKE_ICE,
    FIRE_COMET,
    SHURIKEN_STAR,
    COMPASS_ROSE,
    PRECISION_RING,
    ECLIPSE_HALO
}

data class DotSkin(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,
    val centerColor: Color,
    val glowColor: Color,
    val accentColor: Color,
    val style: DotStyle,
    val glowRadiusDp: Float = 22f,
    val imageResId: Int? = null,
    val rotatesClockwise: Boolean = false,
    val collection: DotCollection = DotCollection.CLASSIC_DOTS
)

object DotSkinCatalog {
    // --- SET 1: CLASSIC DOTS (10/10) — matched 1-to-1 with Classic Arsenal arrow skins ---

    val CLASSIC = DotSkin(
        id = "dot_classic",
        name = "Classic Ruby Dot",
        description = "Bold crimson orb wrapped in a crisp dark maroon rim with a breathing red glow.",
        price = 0,
        centerColor = Color(0xFFFF2E3B),
        glowColor = Color(0xFFFF1736),
        accentColor = Color(0xFF8B000A),
        style = DotStyle.CLASSIC_TARGET,
        glowRadiusDp = 22f,
        collection = DotCollection.CLASSIC_DOTS
    )

    val CYBER_CIRCUIT = DotSkin(
        id = "dot_cyber_circuit",
        name = "Cyber Circuit Dot",
        description = "Midnight microchip core with pulsing neon cyan nodes and scanning arc.",
        price = 100,
        centerColor = Color(0xFF00E5FF),
        glowColor = Color(0xFF00B8FF),
        accentColor = Color(0xFF071A2F),
        style = DotStyle.CYBER_CIRCUIT,
        glowRadiusDp = 22f,
        collection = DotCollection.CLASSIC_DOTS
    )

    val ROYAL_GOLD = DotSkin(
        id = "dot_royal_gold",
        name = "Royal Gold Dot",
        description = "Beveled 24K ornate gold medallion shimmering with a rotating star glint.",
        price = 200,
        centerColor = Color(0xFFFFD54F),
        glowColor = Color(0xFFFFB300),
        accentColor = Color(0xFF7A4B00),
        style = DotStyle.ROYAL_GOLD,
        glowRadiusDp = 22f,
        collection = DotCollection.CLASSIC_DOTS
    )

    val EMERALD_VIPER = DotSkin(
        id = "dot_emerald_viper",
        name = "Emerald Viper Dot",
        description = "Jade dragon-scale target ring with golden trim and pulsing serpent eye.",
        price = 300,
        centerColor = Color(0xFF00E676),
        glowColor = Color(0xFF0E7A4A),
        accentColor = Color(0xFFDCE775),
        style = DotStyle.EMERALD_VIPER,
        glowRadiusDp = 22f,
        collection = DotCollection.CLASSIC_DOTS
    )

    val CRIMSON_RUBY = DotSkin(
        id = "dot_crimson_ruby",
        name = "Crimson Ruby Dot",
        description = "Faceted blood-ruby gemstone orb with glossy crimson sparkle flare.",
        price = 400,
        centerColor = Color(0xFFFF1744),
        glowColor = Color(0xFFB71C1C),
        accentColor = Color(0xFFFFCDD2),
        style = DotStyle.CRIMSON_RUBY,
        glowRadiusDp = 22f,
        collection = DotCollection.CLASSIC_DOTS
    )

    val FROST_GLACIER = DotSkin(
        id = "dot_frost_glacier",
        name = "Frost Glacier Dot",
        description = "Arctic crystal core spinning gently with sharp icy snowflake arms.",
        price = 500,
        centerColor = Color(0xFFE1F5FE),
        glowColor = Color(0xFF00E5FF),
        accentColor = Color(0xFF0277BD),
        style = DotStyle.FROST_GLACIER,
        glowRadiusDp = 22f,
        collection = DotCollection.CLASSIC_DOTS
    )

    val AMETHYST_CRYSTAL = DotSkin(
        id = "dot_amethyst_crystal",
        name = "Amethyst Crystal Dot",
        description = "Faceted royal-violet hex prism pulsing with lavender starlight.",
        price = 600,
        centerColor = Color(0xFFE040FB),
        glowColor = Color(0xFF7B1FA2),
        accentColor = Color(0xFFF3E5F5),
        style = DotStyle.AMETHYST_CRYSTAL,
        glowRadiusDp = 22f,
        collection = DotCollection.CLASSIC_DOTS
    )

    val SOLAR_EMBER = DotSkin(
        id = "dot_solar_ember",
        name = "Solar Ember Dot",
        description = "Liquid amber-gold sun core surrounded by rotating solar flare rays.",
        price = 700,
        centerColor = Color(0xFFFFF8E1),
        glowColor = Color(0xFFFF9100),
        accentColor = Color(0xFFE65100),
        style = DotStyle.SOLAR_EMBER,
        glowRadiusDp = 22f,
        collection = DotCollection.CLASSIC_DOTS
    )

    val MAGMA_FORGE = DotSkin(
        id = "dot_magma_forge",
        name = "Magma Forge Dot",
        description = "Cracked volcanic obsidian orb glowing through breathing molten lava veins.",
        price = 850,
        centerColor = Color(0xFFFFD54F),
        glowColor = Color(0xFFFF3D00),
        accentColor = Color(0xFF211817),
        style = DotStyle.MAGMA_FORGE,
        glowRadiusDp = 22f,
        collection = DotCollection.CLASSIC_DOTS
    )

    val COSMIC_NEBULA = DotSkin(
        id = "dot_cosmic_nebula",
        name = "Cosmic Nebula Dot",
        description = "Deep indigo mini-galaxy orb with orbiting cyan, magenta and gold stardust.",
        price = 1000,
        centerColor = Color(0xFFFFFFFF),
        glowColor = Color(0xFFD500F9),
        accentColor = Color(0xFF00E5FF),
        style = DotStyle.COSMIC_NEBULA,
        glowRadiusDp = 22f,
        collection = DotCollection.CLASSIC_DOTS
    )

    // --- SET 2: VORTEX DOTS (1/10) — spinning energy vortex cores ---

    val ICE_VORTEX = DotSkin(
        id = "dot_ice_vortex",
        name = "Ice Vortex",
        description = "Glacial cyan energy cyclone spinning smoothly clockwise on its core axis.",
        price = 1200,
        centerColor = Color(0xFF4DD0E1),
        glowColor = Color(0xFF00E5FF),
        accentColor = Color(0xFFE0F7FA),
        style = DotStyle.CLASSIC_TARGET,
        glowRadiusDp = 22f,
        imageResId = com.example.R.drawable.dot_skin_ice_vortex,
        rotatesClockwise = true,
        collection = DotCollection.VORTEX_DOTS
    )

    val allSkins: List<DotSkin> = listOf(
        // Classic Dots (10/10)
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
        // Vortex Dots (1/10)
        ICE_VORTEX
    )

    fun getSkinById(id: String): DotSkin {
        return allSkins.find { it.id == id } ?: CLASSIC
    }
}
