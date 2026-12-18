package com.fathan.ironpulse.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.fathan.ironpulse.ui.theme.IronPulseIconButton
import com.fathan.ironpulse.ui.theme.IronPulseTextButton
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.data.GymPresets
import com.fathan.ironpulse.data.PresetExerciseTemplate
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BodyAtlasFilterResolver
import com.fathan.ironpulse.model.EquipmentBucket
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.MuscleRegion
import com.fathan.ironpulse.model.muscleGroup
import com.fathan.ironpulse.ui.components.AmbientPhaseBackdrop
import com.fathan.ironpulse.ui.components.ExerciseAtlasCard
import com.fathan.ironpulse.ui.components.ExerciseAtlasDetailSheetDialog
import com.fathan.ironpulse.ui.components.InteractiveBodyAtlasSelector
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.PolishedEmptyStateCard
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseThemeTokens
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassBar
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import java.util.Locale

private enum class LibraryCollectionMode {
    ALL,
    TODAY_FOCUS,
    FAVORITES
}

/**
 * Interactive Anatomical Exercise Atlas full-screen browser.
 * Combines:
 * - Tappable dual Front/Back Body Atlas selector + Muscle Group pills
 * - Quick Collections: All, Today's Focus recommendation, Persistent Favorites
 * - Fast Equipment Rail + Real-time Search
 * - Rich Cards showing Primary & Secondary muscle badges, 1-Tap Instant Add (+), & Queue Checkbox
 * - Floating Multi-Select Dock + Detail Sheet with live target Set/Rep/Weight/Rest editor
 */
@Composable
fun ExerciseLibraryFullScreen(
    lang: AppLanguage,
    selectedDayLabel: String,
    existingNames: Set<String>,
    remainingSlots: Int,
    onAddSingle: (PresetExerciseTemplate) -> Unit,
    onAddBatch: (List<PresetExerciseTemplate>) -> Unit,
    onDismiss: () -> Unit,
    selectedDayFocusTitle: String = "",
    selectedDayMuscleGroups: List<MuscleGroup> = emptyList(),
    favoriteExerciseNames: Set<String> = emptySet(),
    onToggleFavorite: (String) -> Unit = {}
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations

    var query by remember { mutableStateOf("") }
    var collectionMode by remember { mutableStateOf(LibraryCollectionMode.ALL) }
    var atlasExpanded by remember { mutableStateOf(true) }
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(null) }
    var selectedRegion by remember { mutableStateOf<MuscleRegion?>(null) }
    var selectedBucket by remember { mutableStateOf(EquipmentBucket.ALL) }

    val queuedOrder = remember { mutableStateListOf<String>() }
    val queuedCustomTemplates = remember { mutableStateMapOf<String, PresetExerciseTemplate>() }
    var previewTemplate by remember { mutableStateOf<PresetExerciseTemplate?>(null) }

    BackHandler(onBack = onDismiss)

    val recommendedGroups = remember(selectedDayFocusTitle, selectedDayMuscleGroups) {
        BodyAtlasFilterResolver.resolveRecommendedGroups(
            focusTitle = selectedDayFocusTitle,
            existingMuscleGroups = selectedDayMuscleGroups
        )
    }

    val favoriteCount = remember(favoriteExerciseNames) {
        GymPresets.EXERCISE_SEARCH_INDEX.count { it.normalizedName in favoriteExerciseNames }
    }

    val filtered by remember(lang, favoriteExerciseNames, recommendedGroups) {
        derivedStateOf {
            val q = query.trim().lowercase(Locale.ROOT)
            val regionFilter = selectedRegion
            val muscleFilter = selectedMuscle
            val bucketFilter = selectedBucket

            val baseMatches = GymPresets.EXERCISE_SEARCH_INDEX.filter { entry ->
                val item = entry.template
                val matchCollection = when (collectionMode) {
                    LibraryCollectionMode.ALL -> true
                    LibraryCollectionMode.TODAY_FOCUS -> item.muscleGroup in recommendedGroups
                    LibraryCollectionMode.FAVORITES -> entry.normalizedName in favoriteExerciseNames
                }
                val matchRegion = regionFilter == null ||
                    regionFilter in entry.anatomy.primary ||
                    regionFilter in entry.anatomy.secondary
                val matchMuscle = muscleFilter == null || item.muscleGroup == muscleFilter
                val matchBucket = bucketFilter.matches(item.equipment)
                val matchQuery = entry.matchesQuery(q, lang)

                matchCollection && matchRegion && matchMuscle && matchBucket && matchQuery
            }

            // Boost primary muscle matches to the top when a specific MuscleRegion is selected
            if (regionFilter != null) {
                baseMatches.sortedByDescending { entry ->
                    when {
                        regionFilter in entry.anatomy.primary -> 2
                        regionFilter in entry.anatomy.secondary -> 1
                        else -> 0
                    }
                }
            } else if (collectionMode == LibraryCollectionMode.TODAY_FOCUS) {
                baseMatches.sortedBy { it.normalizedName in existingNames }
            } else {
                baseMatches
            }
        }
    }

    fun toggleQueueTemplate(template: PresetExerciseTemplate) {
        if (queuedOrder.contains(template.name)) {
            queuedOrder.remove(template.name)
            queuedCustomTemplates.remove(template.name)
        } else if (queuedOrder.size < remainingSlots) {
            queuedOrder.add(template.name)
            queuedCustomTemplates[template.name] = template
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("exercise_library_fullscreen")
    ) {
        AmbientPhaseBackdrop()

        Column(modifier = Modifier.fillMaxSize()) {
            // Pinned Glass Top Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .ironGlassBar(tokens, bottomHairlineColor = tokens.surfaceBorderColor)
                    .statusBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IronPulseIconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("exercise_library_back_button")
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.BACK,
                            contentDescription = lang.t("Kembali", "Back"),
                            tint = tokens.palette.onSurface,
                            size = 22.dp
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lang.t(
                                "Pustaka Gerakan (${GymPresets.EXERCISE_LIBRARY.size})",
                                "Exercise Library (${GymPresets.EXERCISE_LIBRARY.size})"
                            ),
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$selectedDayLabel · ${lang.t("${filtered.size} gerakan", "${filtered.size} movements")} · $remainingSlots ${lang.t("slot", "left")}",
                            fontFamily = tokens.fontPack.bodyFont,
                            fontSize = 11.5.sp,
                            color = if (remainingSlots <= 0) tokens.warningColor else tokens.palette.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Interactive Body Atlas Expand/Collapse Pill
                    IronPulseTonalSurface(
                        onClick = { atlasExpanded = !atlasExpanded },
                        shape = tokens.adaptiveShape(8.dp),
                        baseColor = if (atlasExpanded) tokens.accentColor.copy(alpha = 0.16f) else tokens.wellBg,
                        border = BorderStroke(
                            1.dp,
                            if (atlasExpanded) tokens.accentColor.copy(alpha = 0.55f) else tokens.subtleBorderColor
                        ),
                        modifier = Modifier.testTag("library_toggle_atlas_btn"),
                        visualModifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ThemedIcon(
                                icon = IronPulseIcon.EXERCISES,
                                contentDescription = null,
                                tint = if (atlasExpanded) tokens.accentTextColor else tokens.palette.onSurfaceVariant,
                                size = 15.dp
                            )
                            Text(
                                text = lang.t("Atlas", "Atlas"),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (atlasExpanded) tokens.accentTextColor else tokens.palette.onSurface
                            )
                        }
                    }
                }
            }

            // Responsive Main Content Container
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 1040.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
            ) {
                val isWideAtlas = maxWidth >= 780.dp && atlasExpanded && query.isBlank()
                Column(modifier = Modifier.fillMaxSize()) {
                    // Pinned Compact Search + Quick Collections + Equipment Strip
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = {
                                Text(lang.t("Cari gerakan, otot, atau alat...", "Search movement, muscle, or gear..."))
                            },
                            leadingIcon = {
                                ThemedIcon(IronPulseIcon.SEARCH, contentDescription = null, tint = tokens.accentColor, size = 18.dp)
                            },
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IronPulseIconButton(
                                        onClick = { query = "" }
                                    ) {
                                        ThemedIcon(IronPulseIcon.CLOSE, contentDescription = lang.t("Hapus", "Clear"), size = 18.dp)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = tokens.inputShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = tokens.accentColor,
                                unfocusedBorderColor = tokens.surfaceBorderColor,
                                focusedTextColor = tokens.palette.onSurface,
                                unfocusedTextColor = tokens.palette.onSurface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("exercise_library_search")
                        )

                        // Quick Collection Pills (All, Today's Focus, Favorites)
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            item(key = "col_all") {
                                AtlasCollectionChip(
                                    label = lang.t("Semua (${GymPresets.EXERCISE_LIBRARY.size})", "All (${GymPresets.EXERCISE_LIBRARY.size})"),
                                    icon = IronPulseIcon.EXERCISES,
                                    selected = collectionMode == LibraryCollectionMode.ALL,
                                    onClick = { collectionMode = LibraryCollectionMode.ALL },
                                    tokens = tokens,
                                    testTag = "library_collection_all"
                                )
                            }
                            item(key = "col_today_focus") {
                                val focusTagText = selectedDayFocusTitle.trim().takeIf { it.isNotBlank() }
                                val chipLabel = if (focusTagText != null) {
                                    lang.t("Fokus: $focusTagText", "Focus: $focusTagText")
                                } else {
                                    lang.t("Rekomendasi Hari Ini", "Today's Focus")
                                }
                                AtlasCollectionChip(
                                    label = chipLabel,
                                    icon = IronPulseIcon.SPARKLE,
                                    selected = collectionMode == LibraryCollectionMode.TODAY_FOCUS,
                                    onClick = {
                                        collectionMode = if (collectionMode == LibraryCollectionMode.TODAY_FOCUS) {
                                            LibraryCollectionMode.ALL
                                        } else {
                                            LibraryCollectionMode.TODAY_FOCUS
                                        }
                                    },
                                    tokens = tokens,
                                    testTag = "library_collection_today_focus"
                                )
                            }
                            item(key = "col_favorites") {
                                AtlasCollectionChip(
                                    label = lang.t("Favorit ($favoriteCount)", "Favorites ($favoriteCount)"),
                                    icon = IronPulseIcon.BOOKMARK,
                                    selected = collectionMode == LibraryCollectionMode.FAVORITES,
                                    onClick = {
                                        collectionMode = if (collectionMode == LibraryCollectionMode.FAVORITES) {
                                            LibraryCollectionMode.ALL
                                        } else {
                                            LibraryCollectionMode.FAVORITES
                                        }
                                    },
                                    tokens = tokens,
                                    testTag = "library_collection_favorites"
                                )
                            }
                        }

                        // Quick Equipment Rail
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(EquipmentBucket.entries, key = { it.name }) { bucket ->
                                val active = selectedBucket == bucket
                                IronPulseTonalSurface(
                                    onClick = {
                                        selectedBucket = if (active && bucket != EquipmentBucket.ALL) {
                                            EquipmentBucket.ALL
                                        } else {
                                            bucket
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    baseColor = if (active) tokens.accentColor.copy(alpha = 0.16f) else tokens.wellBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (active) tokens.accentColor else tokens.subtleBorderColor
                                    ),
                                    modifier = Modifier.testTag("library_equipment_chip_${bucket.name}"),
                                    visualModifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = bucket.label(lang),
                                            fontSize = 11.sp,
                                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            color = if (active) tokens.accentTextColor else tokens.palette.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Scrollable Catalog + Interactive Body Atlas Hero Selector
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isWideAtlas) {
                            Box(
                                modifier = Modifier
                                    .weight(0.92f)
                                    .padding(start = 16.dp, top = 4.dp, bottom = 16.dp)
                            ) {
                                InteractiveBodyAtlasSelector(
                                    selectedMuscleGroup = selectedMuscle,
                                    selectedRegion = selectedRegion,
                                    recommendedGroups = recommendedGroups,
                                    onSelectMuscleGroup = { nextGroup ->
                                        selectedMuscle = nextGroup
                                        selectedRegion = null
                                    },
                                    onSelectRegion = { nextRegion ->
                                        selectedRegion = nextRegion
                                        selectedMuscle = nextRegion?.muscleGroup()
                                    },
                                    onResetAll = {
                                        selectedMuscle = null
                                        selectedRegion = null
                                    },
                                    lang = lang,
                                    tokens = tokens
                                )
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .weight(1.25f)
                                .fillMaxSize()
                                .testTag("exercise_library_list"),
                            contentPadding = PaddingValues(
                                start = if (isWideAtlas) 0.dp else 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = if (queuedOrder.isNotEmpty()) 154.dp else 28.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!isWideAtlas && atlasExpanded && query.isBlank()) {
                                item(key = "interactive_body_atlas_item", contentType = "atlas_selector") {
                                    InteractiveBodyAtlasSelector(
                                        selectedMuscleGroup = selectedMuscle,
                                        selectedRegion = selectedRegion,
                                        recommendedGroups = recommendedGroups,
                                        onSelectMuscleGroup = { nextGroup ->
                                            selectedMuscle = nextGroup
                                            selectedRegion = null
                                        },
                                        onSelectRegion = { nextRegion ->
                                            selectedRegion = nextRegion
                                            selectedMuscle = nextRegion?.muscleGroup()
                                        },
                                        onResetAll = {
                                            selectedMuscle = null
                                            selectedRegion = null
                                        },
                                        lang = lang,
                                        tokens = tokens
                                    )
                                }
                            }

                        if (filtered.isEmpty()) {
                            item(key = "library_empty") {
                                PolishedEmptyStateCard(
                                    icon = if (collectionMode == LibraryCollectionMode.FAVORITES) {
                                        IronPulseIcon.BOOKMARK
                                    } else {
                                        IronPulseIcon.SEARCH
                                    },
                                    title = if (collectionMode == LibraryCollectionMode.FAVORITES && favoriteCount == 0) {
                                        lang.t("Belum ada gerakan favorit.", "No favorite movements yet.")
                                    } else {
                                        lang.t("Tidak ada gerakan yang cocok.", "No matching exercises found.")
                                    },
                                    description = if (collectionMode == LibraryCollectionMode.FAVORITES && favoriteCount == 0) {
                                        lang.t(
                                            "Ketuk ikon penanda pada kartu gerakan mana saja untuk menyimpannya di sini.",
                                            "Tap the bookmark icon on any movement card to save it here."
                                        )
                                    } else {
                                        lang.t(
                                            "Coba ubah kata kunci pencarian, area otot pada atlas, atau filter alat.",
                                            "Try adjusting your search keyword, body atlas selection, or gear filter."
                                        )
                                    },
                                    accentTint = tokens.infoColor,
                                    subtleSurface = true,
                                    modifier = Modifier.testTag("library_empty")
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = filtered,
                                key = { _, entry -> entry.template.name },
                                contentType = { _, _ -> "atlas_exercise_card" }
                            ) { _, entry ->
                                val tmpl = entry.template
                                val isAlreadyInDay = entry.normalizedName in existingNames
                                val isChecked = queuedOrder.contains(tmpl.name)
                                val isFav = entry.normalizedName in favoriteExerciseNames
                                val isRec = tmpl.muscleGroup in recommendedGroups

                                ExerciseAtlasCard(
                                    template = tmpl,
                                    anatomy = entry.anatomy,
                                    isAlreadyInDay = isAlreadyInDay,
                                    isCheckedInQueue = isChecked,
                                    isFavorite = isFav,
                                    isRecommendedForToday = isRec,
                                    remainingSlots = remainingSlots,
                                    lang = lang,
                                    tokens = tokens,
                                    onToggleQueue = { toggleQueueTemplate(tmpl) },
                                    onInstantAdd = { onAddSingle(tmpl) },
                                    onToggleFavorite = { onToggleFavorite(tmpl.name) },
                                    onOpenDetail = { previewTemplate = queuedCustomTemplates[tmpl.name] ?: tmpl }
                                )
                            }
                        }

                        if (queuedOrder.isEmpty()) {
                            item(key = "library_nav_spacer") {
                                Spacer(modifier = Modifier.navigationBarsPadding())
                            }
                        }
                    }
                    }
                }

                // Floating Multi-Select Dock (elevated above nav bar when >= 1 movement is queued)
                androidx.compose.animation.AnimatedVisibility(
                    visible = queuedOrder.isNotEmpty(),
                    enter = if (noAnim) {
                        EnterTransition.None
                    } else {
                        slideInVertically(tween(220)) { it / 2 } + fadeIn(tween(180))
                    },
                    exit = if (noAnim) {
                        ExitTransition.None
                    } else {
                        slideOutVertically(tween(180)) { it / 2 } + fadeOut(tween(150))
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exercise_library_floating_dock")
                            .ironGlassSurface(
                                tokens = tokens,
                                subtle = false,
                                borderOverride = tokens.accentColor.copy(alpha = 0.55f),
                                radiusOverride = tokens.cardRadius
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = lang.t(
                                    "Antrean Multi-Pilih (${queuedOrder.size}/$remainingSlots slot)",
                                    "Batch Queue (${queuedOrder.size}/$remainingSlots left)"
                                ),
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.accentTextColor
                            )
                            IronPulseTextButton(
                                onClick = {
                                    queuedOrder.clear()
                                    queuedCustomTemplates.clear()
                                },
                                contentColor = tokens.palette.onSurfaceVariant,
                                modifier = Modifier.testTag("library_queue_clear_button")
                            ) {
                                Text(
                                    text = lang.t("Bersihkan", "Clear"),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(queuedOrder, key = { it }) { name ->
                                IronPulseTonalSurface(
                                    onClick = {
                                        queuedOrder.remove(name)
                                        queuedCustomTemplates.remove(name)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    baseColor = tokens.wellBg,
                                    border = BorderStroke(0.9.dp, tokens.accentColor.copy(alpha = 0.40f)),
                                    visualModifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = name,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = tokens.palette.onSurface,
                                            maxLines = 1
                                        )
                                        ThemedIcon(
                                            icon = IronPulseIcon.CLOSE,
                                            contentDescription = lang.t("Hapus dari antrean", "Remove from queue"),
                                            tint = tokens.mutedTextColor,
                                            size = 12.dp
                                        )
                                    }
                                }
                            }
                        }

                        IronPulseButton(
                            onClick = {
                                val chosen = queuedOrder.mapNotNull { queuedCustomTemplates[it] }
                                onAddBatch(chosen)
                            },
                            enabled = queuedOrder.isNotEmpty() && remainingSlots > 0,
                            shape = tokens.buttonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.accentColor,
                                contentColor = tokens.onAccentColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("exercise_library_confirm_button")
                        ) {
                            ThemedIcon(IronPulseIcon.ADD, contentDescription = null, size = 18.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = lang.t(
                                    "Tambahkan Terpilih (${queuedOrder.size})",
                                    "Add Selected (${queuedOrder.size})"
                                ),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }

    val preview = previewTemplate
    if (preview != null) {
        val normPreviewName = preview.name.trim().lowercase(Locale.ROOT)
        val previewAnatomy = remember(preview.name, preview.muscleGroup, preview.equipment) {
            GymPresets.EXERCISE_SEARCH_INDEX
                .firstOrNull { it.normalizedName == normPreviewName }
                ?.anatomy
                ?: com.fathan.ironpulse.model.MuscleAnatomyResolver.resolve(
                    preview.name,
                    preview.muscleGroup,
                    preview.equipment
                )
        }
        val inQueue = queuedOrder.contains(preview.name)
        ExerciseAtlasDetailSheetDialog(
            template = preview,
            anatomy = previewAnatomy,
            isFavorite = normPreviewName in favoriteExerciseNames,
            isInQueue = inQueue,
            remainingSlots = remainingSlots,
            lang = lang,
            onToggleFavorite = { onToggleFavorite(preview.name) },
            onAddInstantWithTargets = { edited ->
                onAddSingle(edited)
                previewTemplate = null
            },
            onQueueWithTargets = { edited ->
                if (inQueue && edited == queuedCustomTemplates[preview.name]) {
                    queuedOrder.remove(preview.name)
                    queuedCustomTemplates.remove(preview.name)
                } else if (inQueue) {
                    queuedCustomTemplates[preview.name] = edited
                } else if (queuedOrder.size < remainingSlots) {
                    queuedOrder.add(preview.name)
                    queuedCustomTemplates[preview.name] = edited
                }
                previewTemplate = null
            },
            onDismiss = { previewTemplate = null }
        )
    }
}

@Composable
private fun AtlasCollectionChip(
    label: String,
    icon: IronPulseIcon,
    selected: Boolean,
    onClick: () -> Unit,
    tokens: IronPulseThemeTokens,
    testTag: String
) {
    val noAnim = tokens.performance.noAnimations
    val bg by animateColorAsState(
        targetValue = if (selected) tokens.accentColor else tokens.wellBg,
        animationSpec = tween(if (noAnim) 0 else 160),
        label = "atlasColBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) tokens.onAccentColor else tokens.palette.onSurface,
        animationSpec = tween(if (noAnim) 0 else 160),
        label = "atlasColFg"
    )

    IronPulseTonalSurface(
        onClick = onClick,
        shape = tokens.adaptiveShape(8.dp),
        baseColor = bg,
        isAccent = selected,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) tokens.accentColor else tokens.subtleBorderColor
        ),
        modifier = Modifier.testTag(testTag),
        visualModifier = Modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ThemedIcon(
                icon = icon,
                contentDescription = null,
                tint = if (selected) tokens.onAccentColor else tokens.accentTextColor,
                size = 14.dp
            )
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
