package com.example.model

import androidx.compose.ui.graphics.Color

enum class DotStyle {
    CLASSIC_TARGET,   // Glowing dual circle bullseye
    CROSSHAIR,        // Tactical sniper crosshair with reticle lines
    PULSE_RINGS,      // Expanding ripple concentric radar waves
    ENERGY_ORB,       // Multi-layered plasma energy sphere
    STAR_CORE,        // 4-point glittering stellar star flare
    DIAMOND_CRYSTAL,  // Faceted crystal diamond prism
    BIOHAZARD,        // Radioactive toxic triple-arc biohazard
    CYBER_CHIP,       // Glowing silicon matrix microchip node
    BLACK_HOLE,       // Gravitational event horizon singularity
    LOTUS_ZEN,        // Peaceful blooming lotus flower petals
    HEART_PULSE,      // Beating arcade heart core
    RADAR_SWEEP,      // Tactical sweep sonar scanner
    SUN_FLARE,        // Blazing solar corona with radial flares
    MAGIC_RUNE,       // Ancient arcane glowing spell glyph
    SHIELD_AEGIS,     // Fortified defensive energy barrier
    SKULL_VIPER,      // Menacing pirate/assassin target skull
    YIN_YANG,         // Balanced dual-harmony orbit
    NEO_HEXAGON,      // High-tech sci-fi honeycomb hexagon
    EMERALD_GEM,      // Pristine faceted cut gemstone
    SUPERNOVA_BLAST,  // Primordial stellar explosion center
    ANCIENT_EYE,      // Egyptian Eye of Horus mystic golden glyph
    SNOWFLAKE_ICE,    // 6-pointed crystalline frozen frost snowflake
    FIRE_COMET,       // Molten blazing asteroid meteor core
    SHURIKEN_STAR,    // 4-bladed spinning ninja assassin steel star
    COMPASS_ROSE,     // Nautical 8-point golden sailor compass
    PRECISION_RING,   // Crisp segmented lock-on reticle ring with cyan core
    ECLIPSE_HALO      // Warm amber corona ring surrounding deep obsidian core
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
    val rotatesClockwise: Boolean = false
)

object DotSkinCatalog {
    val CLASSIC = DotSkin(
        id = "dot_classic",
        name = "Classic Ruby Dot",
        description = "Bold crimson orb wrapped in a crisp dark maroon rim with a breathing red glow.",
        price = 0,
        centerColor = Color(0xFFFF2E3B),
        glowColor = Color(0xFFFF1736),
        accentColor = Color(0xFF8B000A),
        style = DotStyle.CLASSIC_TARGET,
        glowRadiusDp = 22f
    )

    val APEX_LOCK = DotSkin(
        id = "dot_apex_lock",
        name = "Apex Lock",
        description = "Precision segmented reticle ring with electric cyan core and crisp crosshair ticks.",
        price = 200,
        centerColor = Color(0xFF00E5FF),
        glowColor = Color(0xFF0091EA),
        accentColor = Color(0xFF1A1A22),
        style = DotStyle.PRECISION_RING,
        glowRadiusDp = 22f
    )

    val ICE_VORTEX = DotSkin(
        id = "dot_ice_vortex",
        name = "Ice Vortex",
        description = "Glacial cyan energy cyclone spinning smoothly clockwise on its core axis.",
        price = 350,
        centerColor = Color(0xFF4DD0E1),
        glowColor = Color(0xFF00E5FF),
        accentColor = Color(0xFFE0F7FA),
        style = DotStyle.CLASSIC_TARGET,
        glowRadiusDp = 22f,
        imageResId = com.example.R.drawable.dot_skin_ice_vortex,
        rotatesClockwise = true
    )

    val SOLAR_ECLIPSE = DotSkin(
        id = "dot_solar_eclipse",
        name = "Solar Eclipse",
        description = "Blazing amber-gold corona ring circling a deep obsidian core with solar gleam.",
        price = 400,
        centerColor = Color(0xFF141418),
        glowColor = Color(0xFFFF9100),
        accentColor = Color(0xFFFFE57F),
        style = DotStyle.ECLIPSE_HALO,
        glowRadiusDp = 24f
    )

    val allSkins: List<DotSkin> = listOf(
        CLASSIC,
        APEX_LOCK,
        ICE_VORTEX,
        SOLAR_ECLIPSE
    )

    fun getSkinById(id: String): DotSkin {
        return allSkins.find { it.id == id } ?: CLASSIC
    }
}

