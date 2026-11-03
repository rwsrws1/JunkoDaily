package com.junko.junkodaily.feature.routine.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import com.junko.junkodaily.core.designsystem.R as DesignR
import com.junko.junkodaily.core.designsystem.property.PresetImage
import com.junko.junkodaily.core.designsystem.property.PresetImageCategory
import com.junko.junkodaily.core.designsystem.property.rememberPresetImagePainter
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ImagePickPage(
    modifier: Modifier = Modifier,
    selectedImage: String = PresetImage.defaultImage.resName,
    onImageSelect: (String) -> Unit = {},
    pagerState: PagerState
) {

    val splineDecay = rememberSplineBasedDecay<Float>()

    val customDecayFlingBehavior = PagerDefaults.flingBehavior(
        state = pagerState,
        pagerSnapDistance = PagerSnapDistance.atMost(pagerState.pageCount), // 允许连滑多页
        decayAnimationSpec = splineDecay,
        snapAnimationSpec = tween(durationMillis = 200) // 使用线性/缓动时间控制对齐时长
    )

    var selectImage by remember { mutableStateOf(selectedImage) }
    var showAssetPicker by remember { mutableStateOf(false) }
    val images = PresetImage.allImages

    Column(modifier = modifier) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            // 给左右留出内边距，让相邻卡片可见
            contentPadding = PaddingValues(horizontal = 80.dp),
            pageSpacing = 0.dp,
            flingBehavior = customDecayFlingBehavior
        ) { page ->
            // 计算当前页与活跃页面的相对偏移量：当前页为 0，左侧为正数，右侧为负数
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)

            Card(
                modifier = Modifier
                    .fillMaxHeight()
                    // 1. zIndex：确保前方的卡片始终覆盖在后方堆叠的卡片之上
                    .zIndex(if (pageOffset > 0) 100f - pageOffset else 100f + pageOffset)
                    .graphicsLayer {
                        val absOffset = pageOffset.absoluteValue.coerceIn(0f, 2f)

                        // 2. 缩放变换：非聚焦卡片按比例缩小
                        val scale = lerp(
                            start = 1f,
                            stop = 0.7f,
                            fraction = absOffset.coerceIn(0f, 1f)
                        )
                        scaleX = scale
                        scaleY = scale

                        // 3. 透明度渐变：离开屏幕中心的卡片淡出
                        alpha = lerp(
                            start = 1f,
                            stop = 0.5f,
                            fraction = absOffset.coerceIn(0f, 1f)
                        )

                        // 4. 位移抵消（实现堆叠收拢而不是直接滑出屏幕）
                        if (pageOffset > 0) {
                            // 左侧已滑过的卡片：抵抗部分位移，让它们在左侧挤压层叠
                            translationX = pageOffset * size.width * 0.5f
                        } else {
                            // 右侧待滑入的卡片：微调间距
                            translationX = pageOffset * size.width * 0.5f
                        }
                    }
                ,
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        rememberPresetImagePainter(images[page].resId),
                        null,
                        Modifier
                            .fillMaxHeight()
                            .aspectRatio(1f / 1f)
                            .clickable(
                                onClick = {
                                    selectImage = images[page].resName
                                    onImageSelect(selectImage)
                                },
                                indication = null,
                                interactionSource = null
                            ),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
        ImageCategoryOptions(
            pagerState = pagerState,
            images = images,
            moreSelected = showAssetPicker,
            onMoreClick = { showAssetPicker = true }
        )
    }
    if (showAssetPicker) {
        AssetIconPickerSheet(
            initialStorageKey = selectedImage,
            onDismiss = { showAssetPicker = false },
            onConfirm = { storageKey ->
                showAssetPicker = false
                selectImage = storageKey
                onImageSelect(storageKey)
            }
        )
    }
}

@Composable
private fun ImageCategoryOptions(
    pagerState: PagerState,
    images: List<PresetImage>,
    moreSelected: Boolean,
    onMoreClick: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val focusedPage = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
        .roundToInt()
        .coerceIn(0, images.lastIndex)
    val selectedCategory = images[focusedPage].category
    val activeColor = MaterialTheme.colorScheme.inverseSurface
    val inactiveColor = activeColor.copy(alpha = 0.4f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PresetImageCategory.entries.forEach { category ->
            val selected = category == selectedCategory
            val color by animateColorAsState(
                targetValue = if (selected) activeColor else inactiveColor,
                label = "imageCategoryColor"
            )
            Text(
                text = stringResource(category.labelResId),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        val targetPage = PresetImage.startPageOf(category)
                        scope.launch { pagerState.animateScrollToPage(targetPage) }
                    }
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                color = color,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
        val moreColor by animateColorAsState(
            targetValue = if (moreSelected) activeColor else inactiveColor,
            label = "imageMoreColor"
        )
        Text(
            text = stringResource(DesignR.string.preset_image_category_more),
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onMoreClick)
                .padding(horizontal = 2.dp, vertical = 4.dp),
            color = moreColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (moreSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Preview
@Composable
private fun Preview() {
    val pagerState = rememberPagerState(pageCount = { PresetImage.allImages.size })
    ImagePickPage(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
        pagerState = pagerState
    )
}
