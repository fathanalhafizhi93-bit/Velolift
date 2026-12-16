package com.fathan.ironpulse.model

import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppLanguage(val wireValue: String, val displayName: String) {
    ID("id", "Bahasa Indonesia"),
    EN("en", "English");

    fun t(idText: String, enText: String): String = if (this == EN) enText else idText

    companion object {
        fun fromWire(raw: String?): AppLanguage = if (raw == "en") EN else ID
    }
}

enum class ClockFormat(val wireValue: String) {
    H24("24h"),
    H12("12h");

    companion object {
        fun fromWire(raw: String?): ClockFormat = if (raw == "12h") H12 else H24
    }
}

enum class ClockStyle(
    val wireValue: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String,
    val badgeLabel: String
) {
    MODERN(
        wireValue = "modern",
        titleId = "Modern",
        titleEn = "Modern",
        subtitleId = "Plus Jakarta · Sans-serif geometris bersih & lencana detik pil",
        subtitleEn = "Plus Jakarta · Crisp geometric sans-serif with pill seconds",
        badgeLabel = "MOD"
    ),
    DIGITAL_LED(
        wireValue = "digital_led",
        titleId = "Digital LED",
        titleEn = "Digital LED",
        subtitleId = "7-segmen menyala presisi + bayangan matriks",
        subtitleEn = "Crisp 7-segment display with dimmed matrix",
        badgeLabel = "LED"
    ),
    FLIP_3D(
        wireValue = "flip_3d",
        titleId = "Flip 3D",
        titleEn = "Flip 3D",
        subtitleId = "Oswald · Ubin kartu mekanik berengsel tengah",
        subtitleEn = "Oswald · Split mechanical flap tiles",
        badgeLabel = "FLIP"
    ),
    SERIF_EDITORIAL(
        wireValue = "serif_editorial",
        titleId = "Serif Editorial",
        titleEn = "Serif Editorial",
        subtitleId = "Playfair · Tipografi klasik kontras & elegan",
        subtitleEn = "Playfair · High-contrast editorial serif",
        badgeLabel = "SERIF"
    ),
    CYBER_NEON(
        wireValue = "cyber_neon",
        titleId = "Cyber Neon",
        titleEn = "Cyber Neon",
        subtitleId = "Orbitron · Siku sudut HUD futuristik berpendar",
        subtitleEn = "Orbitron · Futuristic HUD bracket frame",
        badgeLabel = "HUD"
    ),
    SPORTY_STACKED(
        wireValue = "sporty_stacked",
        titleId = "Sporty Susun",
        titleEn = "Sporty Stacked",
        subtitleId = "Teko · Papan skor vertikal 2 baris atletik",
        subtitleEn = "Teko · Bold 2-line stacked scoreboard",
        badgeLabel = "2-ROW"
    ),
    DOT_MATRIX(
        wireValue = "dot_matrix",
        titleId = "Matriks LED",
        titleEn = "Dot Matrix",
        subtitleId = "Kisi titik LED 5x7 presisi ala jam dinding gym",
        subtitleEn = "Crisp 5x7 circular LED dot matrix grid",
        badgeLabel = "DOT"
    ),
    OUTLINE_STENCIL(
        wireValue = "outline_stencil",
        titleId = "Garis Stencil",
        titleEn = "Outline Stencil",
        subtitleId = "Chakra Petch · Angka garis luar berongga tegas",
        subtitleEn = "Chakra Petch · Crisp hollow outline numerals",
        badgeLabel = "STROKE"
    ),
    CHRONO_DUAL(
        wireValue = "chrono_dual",
        titleId = "Kronograf Dual",
        titleEn = "Chrono Dual",
        subtitleId = "Space Grotesk · Pemisah tajam & rel progres detik",
        subtitleEn = "Space Grotesk · Dual split tone with live second rail",
        badgeLabel = "SPLIT"
    ),
    RETRO_NIXIE(
        wireValue = "retro_nixie",
        titleId = "Retro Nixie",
        titleEn = "Retro Nixie",
        subtitleId = "Kapsul tabung kaca hangat bernuansa amber-oranye ala jam Nixie",
        subtitleEn = "Warm amber glowing glass Nixie tube capsules",
        badgeLabel = "NIXIE"
    ),
    CLASSIC_MINIMAL(
        wireValue = "classic_minimal",
        titleId = "Klasik Minimal",
        titleEn = "Classic Minimal",
        subtitleId = "Playfair · Tipografi Swiss klasik bersih & bingkai detik tipis",
        subtitleEn = "Playfair · Crisp Swiss classic numerals with framed seconds",
        badgeLabel = "CLASSIC"
    ),
    SPRINT_LAP(
        wireValue = "sprint_lap",
        titleId = "Sprint Lap",
        titleEn = "Sprint Lap",
        subtitleId = "Teko · Angka miring berkecepatan tinggi dengan garis lintasan atletik",
        subtitleEn = "Teko · Forward-angled stadium scoreboard with track stripe",
        badgeLabel = "LAP"
    ),
    RADIAL_ORBIT(
        wireValue = "radial_orbit",
        titleId = "Orbit Radial",
        titleEn = "Radial Orbit",
        subtitleId = "Orbitron · Angka futuristik dengan cincin detik 60-detik melingkar",
        subtitleEn = "Orbitron · Futuristic readout with live 60-second circular arc",
        badgeLabel = "ORBIT"
    ),
    TERMINAL_MONO(
        wireValue = "terminal_mono",
        titleId = "Terminal Mono",
        titleEn = "Terminal Mono",
        subtitleId = "JetBrains Mono · Konsol retro-futuristik dengan kursor detik berkedip",
        subtitleEn = "JetBrains Mono · Retro-futuristic console readout with cursor block",
        badgeLabel = "TERM"
    );

    companion object {
        fun fromWire(raw: String?): ClockStyle = when (raw) {
            "modern" -> MODERN
            "digital_led" -> DIGITAL_LED
            "flip_3d", "flip" -> FLIP_3D
            "serif_editorial", "minimal" -> SERIF_EDITORIAL
            "cyber_neon", "neon" -> CYBER_NEON
            "sporty_stacked", "sporty" -> SPORTY_STACKED
            "dot_matrix" -> DOT_MATRIX
            "outline_stencil" -> OUTLINE_STENCIL
            "chrono_dual" -> CHRONO_DUAL
            "retro_nixie" -> RETRO_NIXIE
            "classic_minimal" -> CLASSIC_MINIMAL
            "sprint_lap" -> SPRINT_LAP
            "radial_orbit" -> RADIAL_ORBIT
            "terminal_mono" -> TERMINAL_MONO
            else -> entries.firstOrNull { it.wireValue == raw } ?: MODERN
        }
    }
}

enum class ClockAnimation(
    val wireValue: String,
    val titleId: String,
    val titleEn: String,
    val shortTag: String
) {
    SLIDE_VERTICAL(
        wireValue = "slide_vertical",
        titleId = "Gulir Vertikal",
        titleEn = "Vertical Slide",
        shortTag = "SLIDE"
    ),
    FLIP_3D(
        wireValue = "flip_3d",
        titleId = "Lipat 3D",
        titleEn = "3D Flip",
        shortTag = "3D"
    ),
    GLIDE_HORIZONTAL(
        wireValue = "glide_horizontal",
        titleId = "Geser Samping",
        titleEn = "Side Glide",
        shortTag = "GLIDE"
    ),
    BOUNCE_POP(
        wireValue = "bounce_pop",
        titleId = "Pantul Pegas",
        titleEn = "Spring Pop",
        shortTag = "POP"
    ),
    SOFT_FADE(
        wireValue = "soft_fade",
        titleId = "Pudar Tenang",
        titleEn = "Soft Fade",
        shortTag = "FADE"
    ),
    ZOOM_BURST(
        wireValue = "zoom_burst",
        titleId = "Ledak Zoom",
        titleEn = "Zoom Burst",
        shortTag = "ZOOM"
    ),
    DROP_GRAVITY(
        wireValue = "drop_gravity",
        titleId = "Jatuh Gravitasi",
        titleEn = "Gravity Drop",
        shortTag = "DROP"
    ),
    SHUTTER_WIPE(
        wireValue = "shutter_wipe",
        titleId = "Tirai Geser",
        titleEn = "Shutter Wipe",
        shortTag = "WIPE"
    );

    companion object {
        fun fromWire(raw: String?): ClockAnimation =
            entries.firstOrNull { it.wireValue == raw } ?: SLIDE_VERTICAL
    }
}

enum class DayTimeMode(val wireValue: String) {
    AUTO("auto"),
    MORNING("morning"),
    AFTERNOON("afternoon"),
    NIGHT("night");

    companion object {
        fun fromWire(raw: String?): DayTimeMode =
            entries.firstOrNull { it.wireValue == raw } ?: AUTO
    }
}

enum class DayTimePhase(val wireValue: String) {
    MORNING("morning"),
    AFTERNOON("afternoon"),
    NIGHT("night");

    fun label(lang: AppLanguage): String = when (this) {
        MORNING -> lang.t("Pagi", "Morning")
        AFTERNOON -> lang.t("Siang / Sore", "Afternoon")
        NIGHT -> lang.t("Malam", "Night")
    }
}

const val LOCAL_OFFLINE_UID = "local_offline_user"

enum class StorageMode(val wireValue: String) {
    UNSELECTED("unselected"),
    LOCAL("local"),
    CLOUD("cloud");

    companion object {
        fun fromWire(raw: String?): StorageMode = when (raw) {
            LOCAL.wireValue -> LOCAL
            CLOUD.wireValue -> CLOUD
            else -> UNSELECTED
        }
    }
}

enum class UiTheme(
    val wireValue: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String,
    val isExclusive: Boolean
) {
    AMOLED_STEALTH(
        wireValue = "amoled-stealth",
        titleId = "Obsidian OLED",
        titleEn = "Obsidian OLED",
        subtitleId = "Hitam pekat OLED dengan aksen presisi dan kontras tinggi",
        subtitleEn = "True pitch-black OLED surfaces with sharp precision lines",
        isExclusive = false
    ),
    MATERIAL_YOU(
        wireValue = "material-you",
        titleId = "Tonal Velvet",
        titleEn = "Tonal Velvet",
        subtitleId = "Lapisan tonal lembut dengan bentuk pil modern",
        subtitleEn = "Soft tonal layers with rounded pill controls",
        isExclusive = false
    ),
    STUDIO_SLATE(
        wireValue = "studio-slate",
        titleId = "Studio Slate",
        titleEn = "Studio Slate",
        subtitleId = "Netral kontras tinggi ala ChatGPT & Gemini, pilih mode Gelap atau Terang langsung dengan border tipis rapi",
        subtitleEn = "High-contrast neutral slate inspired by ChatGPT & Gemini with direct Dark or Light toggle and crisp hairline borders",
        isExclusive = false
    ),
    FRUTIGER_AERO(
        wireValue = "frutiger-aero",
        titleId = "Sky Glass",
        titleEn = "Sky Glass",
        subtitleId = "Kaca bening modern di atas langit bersih dengan kontras tajam",
        subtitleEn = "Modern crystal-clear glass over clean atmospheric sky with sharp contrast",
        isExclusive = true
    ),
    GTA_VI(
        wireValue = "gta-vi",
        titleId = "Dusk Pastel",
        titleEn = "Dusk Pastel",
        subtitleId = "Senja Leonida ala GTA VI — langit ungu-coral, matahari emas terbenam, siluet palm & cyan",
        subtitleEn = "GTA VI Leonida sunset — violet-coral sky, golden setting sun, palm silhouettes & Vice cyan",
        isExclusive = true
    ),
    CHRISTMAS_PINE(
        wireValue = "christmas-pine",
        titleId = "Winter Pine · Natal",
        titleEn = "Winter Pine · Christmas",
        subtitleId = "Hijau pinus gelap, emas hangat, salju lembut & maskot topi musim dingin",
        subtitleEn = "Dark evergreen pine, warm gold, drifting snow & festive winter mascot",
        isExclusive = true
    ),
    GALAXY(
        wireValue = "galaxy",
        titleId = "Galaxy",
        titleEn = "Galaxy",
        subtitleId = "Luar angkasa dinamis — nebula bergeser, bintang kelap-kelip & bintang jatuh",
        subtitleEn = "Dynamic deep space — shifting nebula clouds, twinkling stars & shooting stars",
        isExclusive = true
    );

    companion object {
        fun fromWire(raw: String?): UiTheme = when (raw) {
            MATERIAL_YOU.wireValue -> MATERIAL_YOU
            STUDIO_SLATE.wireValue -> STUDIO_SLATE
            FRUTIGER_AERO.wireValue -> FRUTIGER_AERO
            GTA_VI.wireValue -> GTA_VI
            CHRISTMAS_PINE.wireValue -> CHRISTMAS_PINE
            GALAXY.wireValue -> GALAXY
            AMOLED_STEALTH.wireValue -> AMOLED_STEALTH
            // Default and retired themes (including matchday-pitch) route seamlessly to Studio Slate
            else -> STUDIO_SLATE
        }
    }
}

enum class AppIconStyle(
    val wireValue: String,
    val aliasClassName: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String,
    val badgeLabel: String
) {
    STEALTH_OBSIDIAN(
        wireValue = "stealth-obsidian",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasStealthObsidian",
        titleId = "Obsidian OLED",
        titleEn = "Obsidian OLED",
        subtitleId = "Perisai heksagon taktis dengan petir cyan presisi",
        subtitleEn = "Tactical hexagon shield with precision cyan bolt",
        badgeLabel = "SHIELD"
    ),
    MATERIAL_VELVET(
        wireValue = "material-velvet",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasMaterialVelvet",
        titleId = "Tonal Velvet",
        titleEn = "Tonal Velvet",
        subtitleId = "Monogram pita V pahatan di atas cincin tonal berlapis",
        subtitleEn = "Sculpted ribbon V-monogram over layered tonal rings",
        badgeLabel = "MONO V"
    ),
    AERO_GLASS(
        wireValue = "aero-glass",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasAeroGlass",
        titleId = "Sky Glass",
        titleEn = "Sky Glass",
        subtitleId = "Prisma kristal faset dengan lambang barbel berlian",
        subtitleEn = "Faceted crystal prism framing a diamond barbell crest",
        badgeLabel = "PRISM"
    ),
    VICE_PASTEL(
        wireValue = "vice-pastel",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasVicePastel",
        titleId = "Dusk Pastel",
        titleEn = "Dusk Pastel",
        subtitleId = "Cakram matahari senja dengan sayap chevron V neon",
        subtitleEn = "Sunset horizon disc with twin neon V-wing chevrons",
        badgeLabel = "WINGS"
    ),
    CLASSIC_VOLT(
        wireValue = "classic-volt",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasClassicVolt",
        titleId = "Classic Volt",
        titleEn = "Classic Volt",
        subtitleId = "Piringan beban Olimpiade bertakik dengan hub V volt",
        subtitleEn = "Notched Olympic weight plate with electric volt V-hub",
        badgeLabel = "PLATE"
    ),
    TITANIUM_SILVER(
        wireValue = "titanium-silver",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasTitaniumSilver",
        titleId = "Titanium Silver",
        titleEn = "Titanium Silver",
        subtitleId = "Bingkai oktagonal baja CNC dengan dumbel presisi",
        subtitleEn = "Machined CNC octagonal collar with precision dumbbell",
        badgeLabel = "FORGED"
    ),
    CRIMSON_VOLT(
        wireValue = "crimson-volt",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasCrimsonVolt",
        titleId = "Crimson Volt",
        titleEn = "Crimson Volt",
        subtitleId = "Lambang armor bergerigi tertembus tombak petir merah",
        subtitleEn = "Serrated armor crest pierced by a crimson energy spear",
        badgeLabel = "BOLT"
    ),
    EMERALD_CARBON(
        wireValue = "emerald-carbon",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasEmeraldCarbon",
        titleId = "Emerald Carbon",
        titleEn = "Emerald Carbon",
        subtitleId = "Perisai anyaman karbon dengan siluet kettlebell & chevron",
        subtitleEn = "Carbon-weave shield housing a kettlebell & mint chevron",
        badgeLabel = "CARBON"
    ),
    ROYAL_GOLD(
        wireValue = "royal-gold",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasRoyalGold",
        titleId = "Royal Gold",
        titleEn = "Royal Gold",
        subtitleId = "Perisai mahkota faset dengan ukiran chevron ganda 24K",
        subtitleEn = "Faceted crown crest engraved with 24K double chevrons",
        badgeLabel = "CROWN"
    ),
    CYBER_SYNTHWAVE(
        wireValue = "cyber-synthwave",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasCyberSynthwave",
        titleId = "Cyber Synthwave",
        titleEn = "Cyber Synthwave",
        subtitleId = "Grid perspektif neon dengan prisma segitiga & kilat cyan",
        subtitleEn = "Neon perspective grid with laser triangle & cyan bolt",
        badgeLabel = "SYNTH"
    ),
    SOLAR_EMBER(
        wireValue = "solar-ember",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasSolarEmber",
        titleId = "Solar Ember",
        titleEn = "Solar Ember",
        subtitleId = "Cincin tempa vulkanik dengan inti bara paron menyala",
        subtitleEn = "Forged volcanic ring enclosing a molten anvil emblem",
        badgeLabel = "FORGE"
    ),
    NORDIC_FROST(
        wireValue = "nordic-frost",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasNordicFrost",
        titleId = "Nordic Frost",
        titleEn = "Nordic Frost",
        subtitleId = "Kristal es heksagonal dengan tombak rune V arktik",
        subtitleEn = "Hexagonal ice crystal centered with a Nordic V-spear",
        badgeLabel = "RUNE"
    ),
    SAKURA_BLOOM(
        wireValue = "sakura-bloom",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasSakuraBloom",
        titleId = "Sakura Bloom",
        titleEn = "Sakura Bloom",
        subtitleId = "Mandala kelopak lima sakura membingkai busur V minimalis",
        subtitleEn = "Five-petal sakura mandala framing a minimalist V-arc",
        badgeLabel = "PETAL"
    ),
    STUDIO_CERAMIC(
        wireValue = "studio-ceramic",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasStudioCeramic",
        titleId = "Studio Ceramic",
        titleEn = "Studio Ceramic",
        subtitleId = "Ubin putih arsitektural dengan bidikan & piringan kobalt",
        subtitleEn = "Architectural ceramic tile with crosshairs & cobalt plate",
        badgeLabel = "STUDIO"
    ),
    COSMIC_NEBULA(
        wireValue = "cosmic-nebula",
        aliasClassName = "com.fathan.ironpulse.LauncherAliasCosmicNebula",
        titleId = "Cosmic Nebula",
        titleEn = "Cosmic Nebula",
        subtitleId = "Cincin orbit planet & bintang nova dengan roket chevron V",
        subtitleEn = "Orbital planet ring & star nova with ascending V-crest",
        badgeLabel = "ORBIT"
    );

    companion object {
        fun fromWire(raw: String?): AppIconStyle =
            entries.firstOrNull { it.wireValue == raw } ?: STEALTH_OBSIDIAN

        fun forTheme(theme: UiTheme): AppIconStyle = when (theme) {
            UiTheme.AMOLED_STEALTH -> STEALTH_OBSIDIAN
            UiTheme.MATERIAL_YOU -> MATERIAL_VELVET
            UiTheme.STUDIO_SLATE -> TITANIUM_SILVER
            UiTheme.FRUTIGER_AERO -> AERO_GLASS
            UiTheme.GTA_VI -> VICE_PASTEL
            UiTheme.CHRISTMAS_PINE -> EMERALD_CARBON
            UiTheme.GALAXY -> COSMIC_NEBULA
        }
    }
}

enum class ThemeAnimationStyle(
    val wireValue: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String,
    val tagId: String,
    val tagEn: String
) {
    SILK_GLIDE(
        wireValue = "fluid",
        titleId = "Fluid Horizontal",
        titleEn = "Fluid Horizontal",
        subtitleId = "Transisi geser horizontal yang tenang, halus, dan cepat di semua elemen.",
        subtitleEn = "Calm, silky horizontal glide across all tabs, cards, and controls.",
        tagId = "Fluid",
        tagEn = "Fluid"
    );

    fun title(lang: AppLanguage): String = lang.t(titleId, titleEn)
    fun subtitle(lang: AppLanguage): String = lang.t(subtitleId, subtitleEn)
    fun tag(lang: AppLanguage): String = lang.t(tagId, tagEn)

    companion object {
        fun fromWire(raw: String?): ThemeAnimationStyle = SILK_GLIDE
    }
}

enum class ResolvedWorkoutCtaVisual(val wireValue: String) {
    STUDIO_SLATE_NATIVE("studio-slate-native"),
    OBSIDIAN_OLED_NATIVE("obsidian-oled-native"),
    TONAL_VELVET_NATIVE("tonal-velvet-native"),
    SKY_GLASS_NATIVE("sky-glass-native"),
    DUSK_PASTEL_NATIVE("dusk-pastel-native"),
    WINTER_PINE_NATIVE("winter-pine-native"),
    GALAXY_NATIVE("galaxy-native")
}

enum class WorkoutCtaTheme(
    val wireValue: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String,
    val badgeLabel: String
) {
    AUTO(
        wireValue = "auto",
        titleId = "Ikuti Tema Aktif",
        titleEn = "Follow Active Theme",
        subtitleId = "Setiap tema memakai gaya tombol Mulai Latihan khasnya masing-masing",
        subtitleEn = "Automatically switches to each theme's signature Start Workout style",
        badgeLabel = "AUTO"
    );

    fun resolveVisual(uiTheme: UiTheme): ResolvedWorkoutCtaVisual = when (uiTheme) {
        UiTheme.STUDIO_SLATE -> ResolvedWorkoutCtaVisual.STUDIO_SLATE_NATIVE
        UiTheme.AMOLED_STEALTH -> ResolvedWorkoutCtaVisual.OBSIDIAN_OLED_NATIVE
        UiTheme.MATERIAL_YOU -> ResolvedWorkoutCtaVisual.TONAL_VELVET_NATIVE
        UiTheme.FRUTIGER_AERO -> ResolvedWorkoutCtaVisual.SKY_GLASS_NATIVE
        UiTheme.GTA_VI -> ResolvedWorkoutCtaVisual.DUSK_PASTEL_NATIVE
        UiTheme.CHRISTMAS_PINE -> ResolvedWorkoutCtaVisual.WINTER_PINE_NATIVE
        UiTheme.GALAXY -> ResolvedWorkoutCtaVisual.GALAXY_NATIVE
    }

    companion object {
        fun fromWire(raw: String?): WorkoutCtaTheme = AUTO
    }
}

enum class WorkoutCtaVariant(
    val wireValue: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String,
    val badgeLabel: String
) {
    CLASSIC(
        wireValue = "classic",
        titleId = "Classic Dock",
        titleEn = "Classic Dock",
        subtitleId = "Bilahan seimbang klasik dengan trek progres tipis di dasar",
        subtitleEn = "Balanced classic dock with clean bottom micro-progress rail",
        badgeLabel = "CLASSIC"
    ),
    PULSE_GLOW(
        wireValue = "pulse-glow",
        titleId = "Pulse Glow",
        titleEn = "Pulse Glow",
        subtitleId = "Kapsul penuh berpusat dengan cincin aura inti yang bernapas",
        subtitleEn = "Centered full-pill capsule with breathing core halo rings",
        badgeLabel = "PULSE"
    ),
    PROGRESS_FILL(
        wireValue = "progress-fill",
        titleId = "Progress Fill",
        titleEn = "Progress Fill",
        subtitleId = "Tangki progres meniskus hidup dengan persentase besar di kanan",
        subtitleEn = "Live meniscus fluid-fill backdrop with oversized % readout",
        badgeLabel = "FILL"
    ),
    NEXT_UP_FOCUS(
        wireValue = "next-up-focus",
        titleId = "Next-Up Focus",
        titleEn = "Next-Up Focus",
        subtitleId = "Kartu dua lapis menyorot gerakan berikutnya & panah geser cepat",
        subtitleEn = "Two-tier spotlight card featuring next exercise & sliding arrow",
        badgeLabel = "NEXT"
    ),
    KINETIC_BORDER(
        wireValue = "kinetic-border",
        titleId = "Kinetic Border",
        titleEn = "Kinetic Border",
        subtitleId = "Bentuk oktagon bertepi potong dengan sapuan cahaya mengorbit",
        subtitleEn = "Beveled octagon silhouette with orbiting perimeter light beam",
        badgeLabel = "ORBIT"
    ),
    WAVE_SURGE(
        wireValue = "wave-surge",
        titleId = "Wave Surge",
        titleEn = "Wave Surge",
        subtitleId = "Gelombang energi ganda mengalir dengan gelembung naik & badge apung",
        subtitleEn = "Dual flowing energy waves with rising bubbles & floating counter",
        badgeLabel = "WAVE"
    ),
    RADAR_SWEEP(
        wireValue = "radar-sweep",
        titleId = "Radar Sweep",
        titleEn = "Radar Sweep",
        subtitleId = "Cakram radar aktif dengan baji sapuan & bidik target di kanan",
        subtitleEn = "Active sonar dial with rotating sweep wedge & right target reticle",
        badgeLabel = "RADAR"
    ),
    SPLIT_DOCK(
        wireValue = "split-dock",
        titleId = "Split Dock",
        titleEn = "Split Dock",
        subtitleId = "Dua modul terpisah fisik: tombol mulai di kiri & kartu berikutnya di kanan",
        subtitleEn = "Two physically separated pods: launch pod left & next-up card right",
        badgeLabel = "SPLIT"
    ),
    SHIMMER_PRISM(
        wireValue = "shimmer-prism",
        titleId = "Shimmer Prism",
        titleEn = "Shimmer Prism",
        subtitleId = "Siluet prisma asimetris berkilau diagonal dengan lencana berlian",
        subtitleEn = "Asymmetric prism silhouette with diagonal sheen & diamond badge",
        badgeLabel = "PRISM"
    ),
    SPARK_LAUNCH(
        wireValue = "spark-launch",
        titleId = "Spark Launch",
        titleEn = "Spark Launch",
        subtitleId = "Rel percikan berkecepatan tinggi dengan blok panah kejar di ujung",
        subtitleEn = "High-speed bottom spark runner with kinetic chevron end-cap",
        badgeLabel = "SPARK"
    ),
    RADIAL_GAUGE(
        wireValue = "radial-gauge",
        titleId = "Radial Gauge",
        titleEn = "Radial Gauge",
        subtitleId = "Dial busur 240° interaktif di kanan membungkus ikon mulai & persen",
        subtitleEn = "Interactive 240° arc dial on the right wrapping play icon & %",
        badgeLabel = "DIAL"
    ),
    TICKET_STUB(
        wireValue = "ticket-stub",
        titleId = "Ticket Pass",
        titleEn = "Ticket Pass",
        subtitleId = "Siluet kartu tiket gym berlekuk dengan garis sobek & stub progres",
        subtitleEn = "Perforated gym-pass ticket silhouette with tear line & stub readout",
        badgeLabel = "PASS"
    ),
    CHRONO_PILL(
        wireValue = "chrono-pill",
        titleId = "Chrono Pill",
        titleEn = "Chrono Pill",
        subtitleId = "Dua tingkat kapsul krono dengan strip telemetri hidup di puncak",
        subtitleEn = "Two-tier stopwatch capsule topped by a live telemetry ticker",
        badgeLabel = "CHRONO"
    ),
    CHEVRON_RAIL(
        wireValue = "chevron-rail",
        titleId = "Chevron Rail",
        titleEn = "Chevron Rail",
        subtitleId = "Jalur balok segmen progres & tiga panah maju berkejaran di kanan",
        subtitleEn = "Segmented block progress rail & triple chasing launch chevrons",
        badgeLabel = "RAIL"
    ),
    MONOLITH_STACK(
        wireValue = "monolith-stack",
        titleId = "Monolith Deck",
        titleEn = "Monolith Deck",
        subtitleId = "Siluet dek bertumpuk 3D dengan kartu mengambang & trek progres",
        subtitleEn = "3D stacked deck silhouette with lifted launch card & progress rail",
        badgeLabel = "DECK"
    );

    companion object {
        fun fromWire(raw: String?): WorkoutCtaVariant =
            entries.firstOrNull { it.wireValue == raw } ?: CLASSIC
    }
}

@Immutable
data class ColorPresetOption(
    val id: String,
    val hex: String,
    val labelId: String,
    val labelEn: String
)

@Immutable
data class ColorPairTemplate(
    val id: String,
    val accentHex: String,
    val tintHex: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String,
    val badgeId: String = "",
    val badgeEn: String = ""
)

enum class PerformancePresetId {
    BALANCED,
    BATTERY,
    ULTRA
}

@Immutable
data class PerformancePreferences(
    val noAnimations: Boolean = false,
    val noAmbientGlow: Boolean = false,
    val staticMascot: Boolean = false
)

enum class DayKey(
    val key: String,
    val labelId: String,
    val labelEn: String,
    val shortId: String,
    val shortEn: String,
    val calendarDayOfWeek: Int
) {
    MON("mon", "Senin", "Monday", "SEN", "MON", Calendar.MONDAY),
    TUE("tue", "Selasa", "Tuesday", "SEL", "TUE", Calendar.TUESDAY),
    WED("wed", "Rabu", "Wednesday", "RAB", "WED", Calendar.WEDNESDAY),
    THU("thu", "Kamis", "Thursday", "KAM", "THU", Calendar.THURSDAY),
    FRI("fri", "Jumat", "Friday", "JUM", "FRI", Calendar.FRIDAY),
    SAT("sat", "Sabtu", "Saturday", "SAB", "SAT", Calendar.SATURDAY),
    SUN("sun", "Minggu", "Sunday", "MIN", "SUN", Calendar.SUNDAY);

    val label: String get() = labelId
    val shortLabel: String get() = shortId

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelId
    fun shortLabel(lang: AppLanguage): String = if (lang == AppLanguage.EN) shortEn else shortId

    companion object {
        fun fromKey(raw: String?): DayKey =
            entries.firstOrNull { it.key == raw } ?: MON

        fun fromCalendar(calendar: Calendar): DayKey {
            val dow = calendar.get(Calendar.DAY_OF_WEEK)
            return entries.firstOrNull { it.calendarDayOfWeek == dow } ?: MON
        }
    }
}

enum class MuscleGroup(val labelId: String, val labelEn: String) {
    DADA("Dada", "Chest"),
    PUNGGUNG("Punggung", "Back"),
    BAHU("Bahu", "Shoulders"),
    KAKI("Kaki", "Legs"),
    LENGAN("Lengan", "Arms"),
    CORE("Core", "Core"),
    KARDIO("Kardio", "Cardio");

    val label: String get() = labelId
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelId

    companion object {
        fun fromLabel(raw: String?): MuscleGroup =
            entries.firstOrNull {
                it.labelId.equals(raw, ignoreCase = true) ||
                    it.labelEn.equals(raw, ignoreCase = true)
            } ?: DADA
    }
}

enum class EquipmentBucket(val labelId: String, val labelEn: String) {
    ALL("Semua Alat", "All Gear"),
    BODYWEIGHT("Tanpa Alat", "Bodyweight"),
    BARBELL("Barbel / EZ", "Barbell / EZ"),
    DUMBBELL("Dumbbell", "Dumbbell"),
    KETTLEBELL("Kettlebell", "Kettlebell"),
    CABLE("Kabel", "Cable"),
    MACHINE("Mesin", "Machine"),
    CARDIO("Kardio", "Cardio");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelId

    fun matches(equipment: String): Boolean {
        if (this == ALL) return true
        val eq = equipment.lowercase(Locale.ROOT)
        return when (this) {
            ALL -> true
            BODYWEIGHT -> eq.contains("tanpa alat") || eq.contains("pull-up") || eq.contains("dip bar") || eq.contains("tali skipping") || eq.contains("bodyweight")
            BARBELL -> eq.contains("barbel") || eq.contains("ez-bar") || eq.contains("pelat")
            DUMBBELL -> eq.contains("dumbbell")
            KETTLEBELL -> eq.contains("kettlebell")
            CABLE -> eq.contains("kabel")
            MACHINE -> eq.contains("mesin")
            CARDIO -> eq.contains("kardio") || eq.contains("treadmill") || eq.contains("bike") || eq.contains("sepeda") || eq.contains("elliptical") || eq.contains("stair") || eq.contains("dayung") || eq.contains("skierg") || eq.contains("sled") || eq.contains("battle rope") || eq.contains("plyo")
        }
    }
}

enum class ExerciseTrackingMode(val wireValue: String) {
    REPS("reps"),
    TIMER("timer");

    companion object {
        fun fromWire(raw: String?): ExerciseTrackingMode =
            if (raw == "timer") TIMER else REPS
    }
}

enum class TimerDirection(val wireValue: String) {
    COUNTDOWN("countdown"),
    COUNTUP("countup");

    companion object {
        fun fromWire(raw: String?): TimerDirection =
            if (raw == "countup") COUNTUP else COUNTDOWN
    }
}

@Immutable
data class ExerciseItem(
    val id: String,
    val name: String,
    val muscleGroup: MuscleGroup,
    val equipment: String,
    val targetSets: Int,
    val targetReps: String,
    val targetWeightKg: Double,
    val restSeconds: Int,
    val notes: String,
    val trackingMode: ExerciseTrackingMode = ExerciseTrackingMode.REPS,
    val usesWeight: Boolean = true,
    val timerDirection: TimerDirection = TimerDirection.COUNTDOWN,
    val targetDurationSeconds: Int = 60
)

@Immutable
data class DaySchedule(
    val userId: String,
    val dayKey: DayKey,
    val isGymDay: Boolean,
    val alarmEnabled: Boolean,
    val alarmTime: String,
    val focusTitle: String,
    val ringtoneId: String = "default",
    val exercises: List<ExerciseItem> = emptyList()
)

@Immutable
data class WorkoutSetLog(
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val durationSeconds: Int = 0,
    val completed: Boolean = false,
    val medalVerified: Boolean = true,
    val completedAtEpochMs: Long = 0L
)

@Immutable
data class WorkoutLogEntry(
    val exerciseId: String,
    val name: String,
    val muscleGroup: MuscleGroup,
    val trackingMode: ExerciseTrackingMode = ExerciseTrackingMode.REPS,
    val usesWeight: Boolean = true,
    val timerDirection: TimerDirection = TimerDirection.COUNTDOWN,
    val targetDurationSeconds: Int = 60,
    val sets: List<WorkoutSetLog> = emptyList()
)

@Immutable
data class WorkoutLog(
    val userId: String,
    val dateKey: String,
    val dayKey: DayKey,
    val focusTitle: String,
    val entries: List<WorkoutLogEntry> = emptyList(),
    val completed: Boolean = false,
    val activeDurationSeconds: Int = 0,
    val firstSetElapsedMs: Long = 0L,
    val serverCreatedAtMs: Long = 0L,
    val serverUpdatedAtMs: Long = 0L
)

@Immutable
data class UserProfile(
    val userId: String,
    val displayName: String,
    val email: String,
    val defaultRingtoneId: String = "builtin_athletic_bell",
    val restRingtoneId: String = "builtin_kettlebell_chime",
    val volume: Double = 0.85,
    val notificationsEnabled: Boolean = false,
    val snoozeMinutes: Int = 5,
    val autoStartRestTimer: Boolean = true
)

enum class RingtoneStorageMode(val wireValue: String) {
    CLOUD("cloud"),
    LOCAL_IDB("local_idb");

    companion object {
        fun fromWire(raw: String?): RingtoneStorageMode =
            if (raw == "local_idb") LOCAL_IDB else CLOUD
    }
}

@Immutable
data class CustomRingtone(
    val id: String,
    val userId: String,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long,
    val durationSeconds: Int,
    val storageMode: RingtoneStorageMode,
    val audioDataUrl: String = ""
)

@Immutable
data class BuiltinRingtoneSpec(
    val id: String,
    val name: String,
    val descriptionId: String,
    val descriptionEn: String,
    val patternLabelId: String,
    val patternLabelEn: String
)

@Immutable
data class NextAlarmSummary(
    val dayKey: DayKey,
    val dayLabel: String,
    val alarmTime: String,
    val focusTitle: String,
    val isToday: Boolean,
    val triggerAtMillis: Long
)

enum class MascotMood(val wireValue: String) {
    WELCOME("welcome"),
    READY("ready"),
    STARTING("starting"),
    CLAP("clap"),
    MILESTONE("milestone"),
    TIMER_ACTIVE("timerActive"),
    REST("rest"),
    CELEBRATE("celebrate"),
    RESTDAY("restday")
}

enum class MascotPersonality(val wireValue: String) {
    PARTNER("partner"),
    COACH("coach");

    fun label(lang: AppLanguage): String = when (this) {
        PARTNER -> lang.t("Partner Ramah", "Friendly Partner")
        COACH -> lang.t("Coach Tegas", "Strict Coach")
    }

    fun tagline(lang: AppLanguage): String = when (this) {
        PARTNER -> lang.t(
            "Hangat, ekspresif, ceria — menemani tiap set dengan santai.",
            "Warm, expressive, upbeat — cheers you through every set."
        )
        COACH -> lang.t(
            "Disiplin fokus, alis tajam & tatapan serius — jaga teknik tanpa alasan.",
            "Disciplined focus, sharp brows & serious gaze — clean form, zero excuses."
        )
    }

    companion object {
        fun fromWire(value: String?): MascotPersonality =
            entries.firstOrNull { it.wireValue == value } ?: PARTNER
    }
}

enum class TimePhasePose {
    // Morning (9)
    TEA, COFFEE, STRETCH, PERK, WINK, SUNRISE, PROTEIN, SALUTE, SPARKLE,
    // Afternoon (9)
    HYDRATE, SHADES, FLEX, MUSIC, CURIOUS, BEAST, SWEAT, SMIRK, WHISTLE,
    // Night (9)
    SLEEP, YAWN, NIGHT_CHILL, STARGAZE, ZEN, COZY, DREAM, MOONLIT, RECHARGE
}

enum class MascotExpression {
    CHEERFUL,
    EXCITED,
    PROUD,
    FOCUSED,
    CURIOUS,
    PLAYFUL,
    SMIRK,
    COZY,
    SLEEPY,
    ENERGETIC,
    CALM,
    TEASING,
    SERIOUS,
    DETERMINED,
    GUARDED,
    ANNOYED,
    GRUMPY,
    SULKING,
    IMPRESSED
}

enum class BondStage(val minScore: Float) {
    STRANGER(0f),
    ACQUAINTANCE(0.32f),
    PARTNER(0.60f),
    BONDED(0.84f);

    fun label(lang: AppLanguage): String = when (this) {
        STRANGER -> lang.t("Baru Kenal", "New Acquaintance")
        ACQUAINTANCE -> lang.t("Mulai Akrab", "Warming Up")
        PARTNER -> lang.t("Rekan Latihan", "Training Partner")
        BONDED -> lang.t("Sahabat Sejati", "Trusted Bond")
    }

    companion object {
        fun fromScore(score: Float): BondStage = when {
            score >= BONDED.minScore -> BONDED
            score >= PARTNER.minScore -> PARTNER
            score >= ACQUAINTANCE.minScore -> ACQUAINTANCE
            else -> STRANGER
        }
    }
}

enum class HistoryViewMode(val wireValue: String) {
    CALENDAR("calendar"),
    CHARTS_AND_PR("charts_pr"),
    MUSCLE_ANALYTICS("muscle_analytics")
}

enum class StatsViewMode(val wireValue: String) {
    CHARTS_AND_PR("charts_pr"),
    MUSCLE_ANALYTICS("muscle_analytics"),
    BODY_METRICS("body_metrics")
}

enum class AnalyticsPeriod(
    val days: Int?,
    val shortId: String,
    val shortEn: String,
    val labelId: String,
    val labelEn: String
) {
    DAYS_7(7, "7H", "7D", "7 Hari", "7 Days"),
    DAYS_30(30, "30H", "30D", "30 Hari", "30 Days"),
    DAYS_90(90, "90H", "90D", "90 Hari", "90 Days"),
    ALL_TIME(null, "Semua", "All", "Semua Waktu", "All Time");

    fun shortLabel(lang: AppLanguage): String = lang.t(shortId, shortEn)
    fun label(lang: AppLanguage): String = lang.t(labelId, labelEn)
}

@Immutable
data class MascotScreenContext(
    val tabName: String = "TODAY",
    val subViewTag: String? = null,
    val detailLabel: String? = null
)

@Immutable
data class MascotSpeechLine(
    val id: String,
    val headline: String,
    val subline: String,
    val expression: MascotExpression = MascotExpression.CHEERFUL
)

object GymModelHelpers {

    private val dateKeySdf = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }
    private val hhmmSdf = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("HH:mm", Locale.US)
    }
    private val readableEnSdf = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US)
    }
    private val readableIdSdf = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.forLanguageTag("id-ID"))
    }
    private val longTodayEnSdf = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.US)
    }
    private val longTodayIdSdf = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))
    }

    val BUILTIN_RINGTONES: List<BuiltinRingtoneSpec> = listOf(
        BuiltinRingtoneSpec(
            id = "builtin_athletic_bell",
            name = "Athletic Bell",
            descriptionId = "Denting bel sasana tinju & angkat beban yang tegas.",
            descriptionEn = "Crisp boxing & strength gym bell ring.",
            patternLabelId = "3 Nada · Tegas",
            patternLabelEn = "3 Tones · Crisp"
        ),
        BuiltinRingtoneSpec(
            id = "builtin_arena_horn",
            name = "Arena Horn",
            descriptionId = "Sinyal pembuka arena berenergi tinggi untuk sesi pagi.",
            descriptionEn = "High-energy arena opener signal for morning sessions.",
            patternLabelId = "Brass Synth · Keras",
            patternLabelEn = "Brass Synth · Loud"
        ),
        BuiltinRingtoneSpec(
            id = "builtin_digital_pulse",
            name = "Digital Pulse",
            descriptionId = "Bip kronometer presisi cepat untuk fokus interval.",
            descriptionEn = "Sharp digital chronometer beep for interval focus.",
            patternLabelId = "Pulsa Cepat · Presisi",
            patternLabelEn = "Fast Pulse · Precise"
        ),
        BuiltinRingtoneSpec(
            id = "builtin_kettlebell_chime",
            name = "Kettlebell Chime",
            descriptionId = "Lonceng logam jernih yang ideal untuk akhir waktu istirahat.",
            descriptionEn = "Clean metallic chime ideal for rest completion.",
            patternLabelId = "Lonceng Jernih · Sedang",
            patternLabelEn = "Clear Chime · Medium"
        ),
        BuiltinRingtoneSpec(
            id = "builtin_sprint_interval",
            name = "Sprint Interval",
            descriptionId = "Arpeggio naik progresif untuk memacu adrenalin.",
            descriptionEn = "Progressive rising arpeggio to fire up intensity.",
            patternLabelId = "Progresif · Dinamis",
            patternLabelEn = "Progressive · Dynamic"
        )
    )

    val ACCENT_COLOR_PRESETS: List<ColorPresetOption> = listOf(
        ColorPresetOption("lime", "#C8FF2E", "Hijau Limau", "Velolift Lime"),
        ColorPresetOption("hyper-cyan", "#00E5FF", "Hyper Cyan", "Hyper Cyan"),
        ColorPresetOption("cyan", "#38BDF8", "Biru Pixel", "Pixel Sky"),
        ColorPresetOption("sky-ice", "#7DD3FC", "Biru Es Pastel", "Pastel Ice Sky"),
        ColorPresetOption("electric-violet", "#8B5CF6", "Ungu Elektrik", "Electric Violet"),
        ColorPresetOption("violet", "#B69DF8", "Lavender M3", "Material Lavender"),
        ColorPresetOption("neon-magenta", "#FF2E93", "Magenta Neon", "Neon Magenta"),
        ColorPresetOption("crimson", "#FB7185", "Merah Rose", "Crimson Rose"),
        ColorPresetOption("pastel-peach", "#FDA4AF", "Pastel Peach", "Pastel Peach"),
        ColorPresetOption("plasma-orange", "#FF6B2C", "Oranye Plasma", "Plasma Orange"),
        ColorPresetOption("coral", "#FB923C", "Terakota", "Terracotta Clay"),
        ColorPresetOption("amber", "#FBBF24", "Emas Amber", "Solar Amber"),
        ColorPresetOption("cyber-mint", "#00F5B8", "Mint Siber", "Cyber Mint"),
        ColorPresetOption("emerald", "#34D399", "Hijau Sage", "Forest Sage"),
        ColorPresetOption("teal", "#2DD4BF", "Teal Samudra", "Ocean Teal"),
        ColorPresetOption("yaru-orange", "#E95420", "Oranye Yaru", "Yaru Orange")
    )

    val MATERIAL_TINT_PRESETS: List<ColorPresetOption> = listOf(
        ColorPresetOption("slate", "#161A23", "Obsidian Slate", "Obsidian Slate"),
        ColorPresetOption("charcoal-onyx", "#111317", "Charcoal Onyx", "Charcoal Onyx"),
        ColorPresetOption("gunmetal", "#12151B", "Carbon Gunmetal", "Carbon Gunmetal"),
        ColorPresetOption("deep-navy", "#10192E", "Biru Laut Pekat", "Deep Navy"),
        ColorPresetOption("sapphire", "#162238", "Midnight Sapphire", "Midnight Sapphire"),
        ColorPresetOption("midnight-plum", "#1A1226", "Plum Malam", "Midnight Plum"),
        ColorPresetOption("violet", "#23163D", "Deep Violet", "Deep Violet"),
        ColorPresetOption("lavender-mist", "#2B243D", "Kabut Lavender", "Lavender Mist"),
        ColorPresetOption("dusty-rose", "#2D1F28", "Mawar Pastel", "Dusty Rose"),
        ColorPresetOption("sage-dusk", "#182824", "Sage Senja", "Sage Dusk"),
        ColorPresetOption("emerald", "#112922", "Smoked Emerald", "Smoked Emerald"),
        ColorPresetOption("mocha-espresso", "#211916", "Mocha Espresso", "Mocha Espresso"),
        ColorPresetOption("graphite", "#25201D", "Warm Graphite", "Warm Graphite"),
        ColorPresetOption("powder-slate", "#222B3A", "Abu Samudra", "Powder Slate"),
        ColorPresetOption("crystal", "#2C364A", "Crystal Frost", "Crystal Frost"),
        ColorPresetOption("aero-sky", "#1B334B", "Aero Sapphire", "Aero Sapphire"),
        ColorPresetOption("yaru-dark", "#2C2C2C", "Yaru Charcoal", "Yaru Charcoal")
    )

    val COLOR_PAIR_TEMPLATES: List<ColorPairTemplate> = listOf(
        ColorPairTemplate(
            id = "velolift-signature",
            accentHex = "#C8FF2E",
            tintHex = "#161A23",
            titleId = "Velolift Signature",
            titleEn = "Velolift Signature",
            subtitleId = "Limau tajam & obsidian matte",
            subtitleEn = "Sharp lime & matte obsidian",
            badgeId = "Klasik",
            badgeEn = "Classic"
        ),
        ColorPairTemplate(
            id = "cyber-neon",
            accentHex = "#00E5FF",
            tintHex = "#10192E",
            titleId = "Cyber Neon",
            titleEn = "Cyber Neon",
            subtitleId = "Cyan elektrik & biru malam pekat",
            subtitleEn = "Electric cyan & deep navy",
            badgeId = "Neon",
            badgeEn = "Neon"
        ),
        ColorPairTemplate(
            id = "electric-berry",
            accentHex = "#FF2E93",
            tintHex = "#1A1226",
            titleId = "Electric Berry",
            titleEn = "Electric Berry",
            subtitleId = "Magenta neon & plum tengah malam",
            subtitleEn = "Neon magenta & midnight plum",
            badgeId = "Neon",
            badgeEn = "Neon"
        ),
        ColorPairTemplate(
            id = "royal-lavender",
            accentHex = "#B69DF8",
            tintHex = "#2B243D",
            titleId = "Royal Lavender",
            titleEn = "Royal Lavender",
            subtitleId = "Lavender lembut & kabut ungu",
            subtitleEn = "Soft lavender & purple mist",
            badgeId = "Pastel",
            badgeEn = "Pastel"
        ),
        ColorPairTemplate(
            id = "arctic-mint",
            accentHex = "#00F5B8",
            tintHex = "#182824",
            titleId = "Arctic Mint",
            titleEn = "Arctic Mint",
            subtitleId = "Mint siber segar & sage senja",
            subtitleEn = "Crisp cyber mint & sage dusk",
            badgeId = "Neon",
            badgeEn = "Neon"
        ),
        ColorPairTemplate(
            id = "crimson-carbon",
            accentHex = "#FB7185",
            tintHex = "#111317",
            titleId = "Crimson Carbon",
            titleEn = "Crimson Carbon",
            subtitleId = "Rose tegas & hitam arang pekat",
            subtitleEn = "Bold crimson & charcoal onyx",
            badgeId = "Gelap",
            badgeEn = "Dark"
        ),
        ColorPairTemplate(
            id = "solar-ember",
            accentHex = "#FF6B2C",
            tintHex = "#211916",
            titleId = "Solar Ember",
            titleEn = "Solar Ember",
            subtitleId = "Oranye plasma & espresso hangat",
            subtitleEn = "Plasma orange & warm espresso",
            badgeId = "Cerah",
            badgeEn = "Vivid"
        ),
        ColorPairTemplate(
            id = "soft-blossom",
            accentHex = "#FDA4AF",
            tintHex = "#2D1F28",
            titleId = "Soft Blossom",
            titleEn = "Soft Blossom",
            subtitleId = "Peach pastel lembut & mawar teduh",
            subtitleEn = "Soft pastel peach & dusty rose",
            badgeId = "Pastel",
            badgeEn = "Pastel"
        ),
        ColorPairTemplate(
            id = "oceanic-pastel",
            accentHex = "#7DD3FC",
            tintHex = "#222B3A",
            titleId = "Oceanic Pastel",
            titleEn = "Oceanic Pastel",
            subtitleId = "Biru es pastel & abu samudra tenang",
            subtitleEn = "Pastel ice blue & powder slate",
            badgeId = "Pastel",
            badgeEn = "Pastel"
        )
    )

    fun resolveDayTimePhase(mode: DayTimeMode, now: Calendar = Calendar.getInstance()): DayTimePhase {
        when (mode) {
            DayTimeMode.MORNING -> return DayTimePhase.MORNING
            DayTimeMode.AFTERNOON -> return DayTimePhase.AFTERNOON
            DayTimeMode.NIGHT -> return DayTimePhase.NIGHT
            DayTimeMode.AUTO -> Unit
        }
        val hour = now.get(Calendar.HOUR_OF_DAY)
        return when {
            hour in 5..10 -> DayTimePhase.MORNING
            hour in 11..17 -> DayTimePhase.AFTERNOON
            else -> DayTimePhase.NIGHT
        }
    }

    fun formatLocalDateKey(date: Date = Date()): String =
        (dateKeySdf.get() ?: SimpleDateFormat("yyyy-MM-dd", Locale.US)).format(date)

    fun formatHHMM(date: Date = Date()): String =
        (hhmmSdf.get() ?: SimpleDateFormat("HH:mm", Locale.US)).format(date)

    fun getTodayDayKey(): DayKey = DayKey.fromCalendar(Calendar.getInstance())

    fun formatAlarmTime(hhmm: String, clockFormat: ClockFormat, lang: AppLanguage): String {
        if (clockFormat == ClockFormat.H24) return hhmm
        val parts = hhmm.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: return hhmm
        val m = parts.getOrNull(1)?.toIntOrNull() ?: return hhmm
        val isPm = h >= 12
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        val suffix = if (lang == AppLanguage.ID) {
            when {
                h < 5 -> "Dini hari"
                h < 11 -> "Pagi"
                h < 15 -> "Siang"
                h < 19 -> "Sore"
                else -> "Malam"
            }
        } else {
            if (isPm) "PM" else "AM"
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, suffix)
    }

    fun formatReadableDate(dateKey: String, lang: AppLanguage): String {
        val parser = dateKeySdf.get() ?: SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = runCatching { parser.parse(dateKey) }.getOrNull() ?: return dateKey
        val fmt = if (lang == AppLanguage.EN) {
            readableEnSdf.get() ?: SimpleDateFormat("EEE, dd MMM yyyy", Locale.US)
        } else {
            readableIdSdf.get() ?: SimpleDateFormat("EEE, dd MMM yyyy", Locale.forLanguageTag("id-ID"))
        }
        return fmt.format(parsed)
    }

    fun formatLongTodayDate(now: Date, lang: AppLanguage): String {
        val fmt = if (lang == AppLanguage.EN) {
            longTodayEnSdf.get() ?: SimpleDateFormat("EEEE, d MMMM yyyy", Locale.US)
        } else {
            longTodayIdSdf.get() ?: SimpleDateFormat("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))
        }
        return fmt.format(now)
    }

    fun formatCompactDuration(totalSeconds: Int, lang: AppLanguage): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return if (mins > 0 && secs > 0) {
            if (lang == AppLanguage.EN) "${mins}m ${secs}s" else "${mins}m ${secs}d"
        } else if (mins > 0) {
            if (lang == AppLanguage.EN) "$mins min" else "$mins menit"
        } else {
            if (lang == AppLanguage.EN) "$secs sec" else "$secs detik"
        }
    }

    fun formatTimerClock(totalSeconds: Int): String = formatRestDuration(totalSeconds)

    fun formatRestDuration(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    fun formatWeight(weightKg: Double): String {
        return if (weightKg % 1.0 == 0.0) {
            weightKg.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", weightKg)
        }
    }

    fun sanitizeExerciseItem(item: ExerciseItem): ExerciseItem {
        val safeUsesWeight = resolveUsesWeight(
            usesWeight = item.usesWeight,
            trackingMode = item.trackingMode,
            targetWeightKg = item.targetWeightKg,
            equipment = item.equipment
        )
        val safeTargetDuration = resolveTargetDurationSeconds(
            targetDurationSeconds = item.targetDurationSeconds,
            targetReps = item.targetReps
        )
        return item.copy(
            name = item.name.trim().take(60).ifEmpty { "Gerakan Baru" },
            equipment = item.equipment.trim().take(40).ifEmpty {
                if (safeUsesWeight) "Bebas" else "Tanpa Alat"
            },
            targetSets = item.targetSets.coerceIn(1, 12),
            targetReps = item.targetReps.trim().take(20).ifEmpty { "10" },
            targetWeightKg = if (safeUsesWeight) item.targetWeightKg.coerceIn(0.0, 999.0) else 0.0,
            restSeconds = item.restSeconds.coerceIn(15, 600),
            notes = item.notes.trim().take(200),
            usesWeight = safeUsesWeight,
            targetDurationSeconds = safeTargetDuration
        )
    }

    fun resolveUsesWeight(
        usesWeight: Boolean? = null,
        trackingMode: ExerciseTrackingMode? = null,
        targetWeightKg: Double? = null,
        equipment: String? = null
    ): Boolean {
        if (usesWeight != null) return usesWeight
        if ((targetWeightKg ?: 0.0) > 0.0) return true
        if (trackingMode == ExerciseTrackingMode.TIMER) return false
        val eq = (equipment ?: "").lowercase(Locale.ROOT)
        if (eq.contains("tanpa alat") || eq.contains("bodyweight") || eq.contains("no equipment")) {
            return false
        }
        return true
    }

    fun resolveTargetDurationSeconds(
        targetDurationSeconds: Int? = null,
        targetReps: String? = null
    ): Int {
        if (targetDurationSeconds != null && targetDurationSeconds > 0) {
            return targetDurationSeconds.coerceIn(5, 10800)
        }
        val raw = (targetReps ?: "").trim().lowercase(Locale.ROOT)
        if (raw.isNotEmpty()) {
            val mmss = Regex("^(\\d{1,3}):(\\d{1,2})$").find(raw)
            if (mmss != null) {
                val m = mmss.groupValues[1].toIntOrNull() ?: 0
                val s = mmss.groupValues[2].toIntOrNull() ?: 0
                if (m * 60 + s > 0) return (m * 60 + s).coerceAtMost(10800)
            }
            val num = Regex("\\d+").find(raw)?.value?.toIntOrNull()
            if (num != null && num > 0) {
                if (raw.contains("menit") || raw.contains("min") || Regex("\\bm\\b").containsMatchIn(raw)) {
                    return (num * 60).coerceAtMost(10800)
                }
                return num.coerceAtMost(10800)
            }
        }
        return 60
    }

    fun buildEntriesFromSchedule(
        exercises: List<ExerciseItem>,
        existingEntries: List<WorkoutLogEntry> = emptyList()
    ): List<WorkoutLogEntry> {
        val existingMap = existingEntries.associateBy { it.exerciseId }
        return exercises.take(30).map { ex ->
            val safeUsesWeight = resolveUsesWeight(ex.usesWeight, ex.trackingMode, ex.targetWeightKg, ex.equipment)
            val safeDuration = resolveTargetDurationSeconds(ex.targetDurationSeconds, ex.targetReps)
            val prev = existingMap[ex.id]
            if (prev != null && prev.sets.isNotEmpty()) {
                prev.copy(
                    name = ex.name,
                    muscleGroup = ex.muscleGroup,
                    trackingMode = ex.trackingMode,
                    usesWeight = safeUsesWeight,
                    timerDirection = ex.timerDirection,
                    targetDurationSeconds = safeDuration,
                    sets = prev.sets.map { s ->
                        s.copy(
                            weightKg = if (safeUsesWeight) s.weightKg else 0.0,
                            durationSeconds = if (s.durationSeconds > 0) {
                                s.durationSeconds
                            } else if (ex.trackingMode == ExerciseTrackingMode.TIMER) {
                                safeDuration
                            } else {
                                0
                            }
                        )
                    }
                )
            } else {
                val setsCount = ex.targetSets.coerceIn(1, 12)
                val parsedReps = Regex("\\d+").find(ex.targetReps)?.value?.toIntOrNull()
                val defaultReps = if (parsedReps != null && parsedReps > 0) parsedReps else 10
                WorkoutLogEntry(
                    exerciseId = ex.id,
                    name = ex.name,
                    muscleGroup = ex.muscleGroup,
                    trackingMode = ex.trackingMode,
                    usesWeight = safeUsesWeight,
                    timerDirection = ex.timerDirection,
                    targetDurationSeconds = safeDuration,
                    sets = (1..setsCount).map { idx ->
                        WorkoutSetLog(
                            setNumber = idx,
                            weightKg = if (safeUsesWeight) ex.targetWeightKg else 0.0,
                            reps = if (ex.trackingMode == ExerciseTrackingMode.TIMER) 1 else defaultReps,
                            durationSeconds = if (ex.trackingMode == ExerciseTrackingMode.TIMER) safeDuration else 0,
                            completed = false
                        )
                    }
                )
            }
        }
    }

    fun computeNextAlarm(
        schedules: Map<DayKey, DaySchedule>,
        lang: AppLanguage = AppLanguage.ID
    ): NextAlarmSummary? {
        val now = Calendar.getInstance()
        var best: NextAlarmSummary? = null

        for (dayMeta in DayKey.entries) {
            val sched = schedules[dayMeta] ?: continue
            if (!sched.isGymDay || !sched.alarmEnabled) continue
            val parts = sched.alarmTime.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: continue
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: continue
            if (hour !in 0..23 || minute !in 0..59) continue

            val candidate = Calendar.getInstance().apply {
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
            }
            val currentDow = now.get(Calendar.DAY_OF_WEEK)
            var dayOffset = (dayMeta.calendarDayOfWeek - currentDow + 7) % 7
            if (dayOffset == 0 && candidate.timeInMillis <= now.timeInMillis) {
                dayOffset = 7
            }
            candidate.add(Calendar.DAY_OF_YEAR, dayOffset)

            val summary = NextAlarmSummary(
                dayKey = dayMeta,
                dayLabel = dayMeta.label(lang),
                alarmTime = sched.alarmTime,
                focusTitle = sched.focusTitle,
                isToday = dayOffset == 0,
                triggerAtMillis = candidate.timeInMillis
            )
            if (best == null || summary.triggerAtMillis < best.triggerAtMillis) {
                best = summary
            }
        }
        return best
    }

    fun resolveRingtoneName(
        ringtoneId: String?,
        defaultRingtoneId: String,
        customRingtones: List<CustomRingtone>
    ): Pair<String, String> {
        val targetId = if (ringtoneId.isNullOrBlank() || ringtoneId == "default") {
            defaultRingtoneId.ifBlank { "builtin_athletic_bell" }
        } else {
            ringtoneId
        }
        BUILTIN_RINGTONES.firstOrNull { it.id == targetId }?.let {
            return it.id to it.name
        }
        customRingtones.firstOrNull { it.id == targetId }?.let {
            return it.id to it.name
        }
        return "builtin_athletic_bell" to "Athletic Bell"
    }

    /**
     * Exact port of JS computeWeeklyStreak: counts consecutive Monday-based weeks
     * with at least one completed workout log.
     */
    fun computeWeeklyStreak(logs: List<WorkoutLog>): Int {
        val completedWeeks = mutableSetOf<String>()
        val sdf = dateKeySdf.get() ?: SimpleDateFormat("yyyy-MM-dd", Locale.US)
        for (log in logs) {
            val hasCompleted = log.completed || log.entries.any { e -> e.sets.any { s -> s.completed } }
            if (!hasCompleted) continue
            val d = runCatching { sdf.parse(log.dateKey) }.getOrNull() ?: continue
            completedWeeks += mondayKeyForDate(d)
        }
        if (completedWeeks.isEmpty()) return 0

        val cursor = mondayCalendarForDate(Date())
        var curKey = formatLocalDateKey(cursor.time)
        if (curKey !in completedWeeks) {
            cursor.add(Calendar.DAY_OF_YEAR, -7)
            curKey = formatLocalDateKey(cursor.time)
        }
        var streak = 0
        while (curKey in completedWeeks) {
            streak += 1
            cursor.add(Calendar.DAY_OF_YEAR, -7)
            curKey = formatLocalDateKey(cursor.time)
        }
        return streak
    }

    private fun mondayCalendarForDate(date: Date): Calendar {
        return Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            val dow = get(Calendar.DAY_OF_WEEK)
            val diffFromMonday = if (dow == Calendar.SUNDAY) -6 else Calendar.MONDAY - dow
            add(Calendar.DAY_OF_YEAR, diffFromMonday)
        }
    }

    private fun mondayKeyForDate(date: Date): String = formatLocalDateKey(mondayCalendarForDate(date).time)
}
