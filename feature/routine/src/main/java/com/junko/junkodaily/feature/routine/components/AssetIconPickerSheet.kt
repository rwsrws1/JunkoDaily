package com.junko.junkodaily.feature.routine.components

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.junko.junkodaily.core.designsystem.R
import com.junko.junkodaily.core.designsystem.components.ButtonPrimary
import com.junko.junkodaily.core.designsystem.components.OnboardingBubble
import com.junko.junkodaily.feature.routine.R as RoutineR
import com.junko.junkodaily.core.designsystem.property.AssetIconGroup
import com.junko.junkodaily.core.designsystem.property.AssetIconImage
import com.junko.junkodaily.core.designsystem.property.AssetIconSection
import com.junko.junkodaily.core.designsystem.property.AssetIcons
import com.junko.junkodaily.core.designsystem.property.PresetImage
import com.junko.junkodaily.core.designsystem.property.rememberPresetImagePainter
import com.junko.junkodaily.core.designsystem.theme.AppTheme
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetIconPickerSheet(
    initialStorageKey: String?,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    showGuide: Boolean = false,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    val sheetWidth = with(density) { windowSize.width.toDp() }
    val sheetHeight = with(density) { windowSize.height.toDp() } - 96.dp

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = sheetWidth,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        AssetIconPickerContent(
            initialStorageKey = initialStorageKey,
            onConfirm = onConfirm,
            showGuide = showGuide,
            modifier = Modifier
                .fillMaxWidth()
                .height(sheetHeight)
        )
    }
}

@Composable
private fun AssetIconPickerContent(
    initialStorageKey: String?,
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier,
    showGuide: Boolean = false,
) {
    val context = LocalContext.current
    var sections by remember { mutableStateOf<List<AssetIconSection>?>(null) }
    LaunchedEffect(Unit) {
        sections = AssetIcons.sections(context)
    }

    val loaded = sections
    if (loaded == null) {
        Box(modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val tabs = remember(loaded) { pickerTabs(loaded) }
    val cells = remember(loaded) { buildCells(loaded) }
    val sectionStarts = remember(cells, tabs) {
        IntArray(tabs.size) { section ->
            cells.indexOfFirst { it.sectionIndex == section && it is PickerCell.SectionTitle }
                .coerceAtLeast(0)
        }
    }
    val gridState = rememberLazyGridState()
    val tabState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var selectedKey by remember(initialStorageKey) {
        mutableStateOf(initialStorageKey)
    }
    var pinnedSection by remember { mutableIntStateOf(-1) }
    var pinToken by remember { mutableIntStateOf(0) }
    var scrollJob by remember { mutableStateOf<Job?>(null) }

    val spySection by remember(cells) {
        derivedStateOf { visibleSectionIndex(cells, gridState) }
    }
    val activeSection = if (pinnedSection >= 0) pinnedSection else spySection

    LaunchedEffect(gridState) {
        gridState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start) {
                pinToken += 1
                pinnedSection = -1
            }
        }
    }

    LaunchedEffect(cells, initialStorageKey) {
        val key = initialStorageKey ?: return@LaunchedEffect
        val index = cells.indexOfFirst { it is PickerCell.Icon && it.storageKey == key }
        if (index >= 0) gridState.scrollToItem(index)
    }
    LaunchedEffect(activeSection, tabs.size) {
        if (tabs.isNotEmpty()) {
            tabState.animateScrollToItem(activeSection.coerceIn(0, tabs.lastIndex))
        }
    }

    val activeColor = MaterialTheme.colorScheme.inverseSurface
    val inactiveColor = activeColor.copy(alpha = 0.4f)
    var containerBounds by remember { mutableStateOf(Rect.Zero) }
    var confirmButtonBounds by remember { mutableStateOf(Rect.Zero) }

    Box(modifier.onGloballyPositioned { containerBounds = it.boundsInRoot() }) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            LazyRow(
                state = tabState,
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(tabs.size, key = { tabs[it].id }) { index ->
                    val selected = index == activeSection
                    val color by animateColorAsState(
                        targetValue = if (selected) activeColor else inactiveColor,
                        label = "assetCategoryColor"
                    )
                    Text(
                        text = tabs[index].title(),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val start = sectionStarts.getOrElse(index) { return@clickable }
                                val token = pinToken + 1
                                pinToken = token
                                pinnedSection = index
                                scrollJob?.cancel()
                                scrollJob = scope.launch {
                                    try {
                                        gridState.scrollToSectionStart(start)
                                    } finally {
                                        if (pinToken == token && visibleSectionIndex(cells, gridState) == index) {
                                            pinnedSection = -1
                                        }
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        color = color,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
            val confirmEnabled = selectedKey != null
            ButtonPrimary(
                modifier = Modifier.onGloballyPositioned { confirmButtonBounds = it.boundsInRoot() },
                isEnabled = confirmEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = activeColor,
                    contentColor = MaterialTheme.colorScheme.surface,
                    disabledContainerColor = activeColor.copy(alpha = 0.12f),
                    disabledContentColor = inactiveColor
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 4.dp),
                onClick = {
                    val key = selectedKey ?: return@ButtonPrimary
                    onConfirm(key)
                }
            ) {
                Text(
                    text = stringResource(R.string.confirm),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        if (cells.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.asset_icon_empty),
                    color = inactiveColor,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            val columns = if (
                LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
            ) {
                10
            } else {
                5
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                state = gridState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 4.dp,
                    bottom = 12.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(
                    items = cells,
                    key = { it.key },
                    span = { cell ->
                        if (cell is PickerCell.Icon) {
                            GridItemSpan(1)
                        } else {
                            GridItemSpan(maxLineSpan)
                        }
                    },
                    contentType = { cell ->
                        when (cell) {
                            is PickerCell.Icon -> "icon"
                            is PickerCell.SectionTitle -> "section"
                            is PickerCell.GroupTitle -> "group"
                        }
                    }
                ) { cell ->
                    when (cell) {
                        is PickerCell.SectionTitle -> Text(
                            text = cell.title(),
                            modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 4.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = activeColor
                        )
                        is PickerCell.GroupTitle -> Text(
                            text = cell.title(),
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 2.dp),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        is PickerCell.Icon -> {
                            val selected = cell.storageKey == selectedKey
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) activeColor.copy(alpha = 0.12f) else Color.Transparent
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 0.dp,
                                        color = if (selected) activeColor else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedKey = cell.storageKey }
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when (val icon = cell.icon) {
                                    is PickerIcon.Asset -> AssetIconImage(
                                        assetPath = icon.assetPath,
                                        contentDescription = iconLabel(icon.assetPath),
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    is PickerIcon.Preset -> Image(
                                        painter = rememberPresetImagePainter(icon.image.resId),
                                        contentDescription = stringResource(icon.image.nameResId),
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
        if (showGuide) {
            OnboardingBubble(
                visible = true,
                text = stringResource(RoutineR.string.hint_picker_tap_confirm),
                targetBounds = confirmButtonBounds,
                containerBounds = containerBounds,
                modifier = Modifier.zIndex(1f),
                showArrow = true,
                preferAbove = false
            )
        }
    }
}

private sealed interface PickerCell {
    val key: String
    val sectionIndex: Int

    data class SectionTitle(
        override val key: String,
        override val sectionIndex: Int,
        val titleResId: Int?,
        val titleFallback: String,
    ) : PickerCell

    data class GroupTitle(
        override val key: String,
        override val sectionIndex: Int,
        val titleResId: Int?,
        val titleFallback: String,
    ) : PickerCell

    data class Icon(
        override val key: String,
        override val sectionIndex: Int,
        val icon: PickerIcon,
    ) : PickerCell {
        val storageKey: String get() = icon.storageKey
    }
}

private sealed interface PickerIcon {
    val storageKey: String

    data class Asset(val assetPath: String) : PickerIcon {
        override val storageKey: String get() = AssetIcons.storageKey(assetPath)
    }

    data class Preset(val image: PresetImage) : PickerIcon {
        override val storageKey: String get() = image.resName
    }
}

private data class PickerTab(
    val id: String,
    @StringRes val titleResId: Int?,
    val titleFallback: String,
)

private fun pickerTabs(sections: List<AssetIconSection>): List<PickerTab> {
    return buildList {
        add(
            PickerTab(
                id = JUNKO_SECTION_ID,
                titleResId = R.string.asset_icon_category_junko,
                titleFallback = ""
            )
        )
        sections.forEach { section ->
            add(PickerTab(section.id, section.titleResId, section.titleFallback))
        }
    }
}

private fun buildCells(sections: List<AssetIconSection>): List<PickerCell> {
    return buildList {
        add(
            PickerCell.SectionTitle(
                key = "section-$JUNKO_SECTION_ID",
                sectionIndex = 0,
                titleResId = R.string.asset_icon_category_junko,
                titleFallback = ""
            )
        )
        PresetImage.allImages.forEach { image ->
            add(
                PickerCell.Icon(
                    key = "preset-${image.resName}",
                    sectionIndex = 0,
                    icon = PickerIcon.Preset(image)
                )
            )
        }
        sections.forEachIndexed { index, section ->
            val sectionIndex = index + 1
            add(
                PickerCell.SectionTitle(
                    key = "section-${section.id}",
                    sectionIndex = sectionIndex,
                    titleResId = section.titleResId,
                    titleFallback = section.titleFallback
                )
            )
            section.groups.forEachIndexed { groupIndex, group ->
                if (group.hasTitle) {
                    add(
                        PickerCell.GroupTitle(
                            key = "group-${section.id}-$groupIndex",
                            sectionIndex = sectionIndex,
                            titleResId = group.titleResId,
                            titleFallback = group.titleFallback
                        )
                    )
                }
                group.icons.forEach { path ->
                    add(
                        PickerCell.Icon(
                            key = path,
                            sectionIndex = sectionIndex,
                            icon = PickerIcon.Asset(path)
                        )
                    )
                }
            }
        }
    }
}

private const val JUNKO_SECTION_ID = "junko"

/** Headers already within a couple of rows can ease into place. */
private const val NEARBY_SECTION_ITEM_DISTANCE = 8

/**
 * [LazyGridState.animateScrollToItem] moves the viewport across every cell in
 * between. This grid is the full icon catalog, so a farther tab composes and
 * decodes more images and drops more frames. Jump unless the header is already
 * nearby.
 */
private suspend fun LazyGridState.scrollToSectionStart(index: Int) {
    val distance = abs(index - firstVisibleItemIndex)
    if (distance <= NEARBY_SECTION_ITEM_DISTANCE) {
        animateScrollToItem(index)
    } else {
        scrollToItem(index)
    }
}

private val AssetIconGroup.hasTitle: Boolean
    get() = titleResId != null || titleFallback.isNotEmpty()

@Composable
private fun PickerTab.title(): String = titled(titleResId, titleFallback)

@Composable
private fun PickerCell.SectionTitle.title(): String = titled(titleResId, titleFallback)

@Composable
private fun PickerCell.GroupTitle.title(): String = titled(titleResId, titleFallback)

@Composable
private fun titled(titleResId: Int?, titleFallback: String): String {
    return if (titleResId != null) stringResource(titleResId) else titleFallback
}

@Preview(showBackground = true, widthDp = 390, heightDp = 720)
@Composable
private fun AssetIconPickerSheetPreview() {
    AppTheme {
        AssetIconPickerContent(
            initialStorageKey = null,
            onConfirm = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(640.dp)
        )
    }
}

private fun visibleSectionIndex(
    cells: List<PickerCell>,
    gridState: LazyGridState,
): Int {
    if (cells.isEmpty()) return 0
    val lastVisibleIndex = gridState.layoutInfo.visibleItemsInfo.maxOfOrNull { it.index }
    val index = if (lastVisibleIndex != null && lastVisibleIndex >= cells.lastIndex) {
        lastVisibleIndex
    } else {
        gridState.firstVisibleItemIndex
    }
    return cells[index.coerceIn(0, cells.lastIndex)].sectionIndex
}

private fun iconLabel(assetPath: String): String {
    return assetPath.substringAfterLast('/')
        .removeSuffix(".webp")
        .removeSuffix("_3d_default")
        .removeSuffix("_3d")
        .replace('_', ' ')
}
