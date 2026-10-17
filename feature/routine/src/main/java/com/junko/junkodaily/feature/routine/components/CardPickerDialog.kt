package com.junko.junkodaily.feature.routine.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowColumn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonGroupDefaults.connectedButtonCheckedShape
import androidx.compose.material3.ButtonGroupDefaults.connectedMiddleButtonPressShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonSize
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.junko.junkodaily.core.designsystem.PresetFiveRandomColor
import com.junko.junkodaily.core.designsystem.adjustSaturationAndLightness
import com.junko.junkodaily.core.designsystem.components.ImageAreaCard
import com.junko.junkodaily.core.designsystem.icons.AppIcons
import com.junko.junkodaily.core.designsystem.isPhoneLandscape
import com.junko.junkodaily.core.designsystem.property.PresetImage
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.toArgbLong
import com.junko.junkodaily.core.designsystem.toComposeColor
import com.junko.junkodaily.core.designsystem.toCompositeOverSurface
import com.junko.junkodaily.feature.routine.LocalHandler
import com.junko.junkodaily.feature.routine.R
import com.junko.junkodaily.feature.routine.RoutineContract

@Composable
fun FullscreenCustomOverlay(
    isShowCardPicker: Boolean,
    onDismiss: () -> Unit
) {
    if (isShowCardPicker) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(0.4f))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            // 消费掉当前事件中的所有按键变更，防止父组件或底层收到
                            event.changes.forEach { it.consume() }
                        }
                    }
                }
        ) {
        }
    }

    AnimatedVisibility(
        visible = isShowCardPicker,
        enter = fadeIn(
            animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
            initialAlpha = 0.5f
        ) +
                slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                ) +
                scaleIn(
                    initialScale = 0.6f,
                    animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                ),
        exit = fadeOut(
            animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
            targetAlpha = 0f
        ) +
                slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                ) +
                scaleOut(
                    targetScale = 0.6f,
                    animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                )
    ) {
        BackHandler {
            onDismiss()
        }
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CardPickerDialog(onDismiss = onDismiss)
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CardPickerDialog(modifier: Modifier = Modifier, onDismiss: () -> Unit = {}) {
    var selectedShapeIndex by remember { mutableIntStateOf(0) }
    var selectedColorIndex by remember { mutableIntStateOf(0) }

    var colorList by remember { mutableStateOf(PresetFiveRandomColor) }
    var shapeList by remember { mutableStateOf(PresetShape.presetFiveRandomShape) }

    val slideState = rememberSliderState(
        value = 1f,
        steps = 0, trackRange = 0f..2f
    )

    val interactionSources = remember { List(shapeList.size) { MutableInteractionSource() } }
    val targetColor = colorList[selectedColorIndex].toComposeColor()
        .adjustSaturationAndLightness(saturationFactor = slideState.value)
    val animColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec()
    )

    var isSelectImage by remember { mutableStateOf(false) }
    var selectImage by remember { mutableStateOf(PresetImage.defaultImage.resName) }
    var textState by remember { mutableStateOf("") }
    val handler = LocalHandler.current

    val pagerState = rememberPagerState(pageCount = { PresetImage.allImages.size })

    val adaptiveInfo = currentWindowAdaptiveInfo()

    Surface(
        modifier = Modifier
            .then(
                if (adaptiveInfo.isPhoneLandscape()) Modifier
                    .fillMaxHeight(0.8f)
                    .aspectRatio(2f / 1f)
                else Modifier
                    .fillMaxWidth(0.9f)
                    .aspectRatio(1f / 1.5f)
            ),
        shape = MaterialTheme.shapes.extraLarge,
        shadowElevation = 12.dp
    ) {
        FlowColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    animColor.toCompositeOverSurface()
                )
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalArrangement = Arrangement.Center,
            itemHorizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (isSelectImage) {
                Box(
                    Modifier.then(
                        if (adaptiveInfo.isPhoneLandscape()) Modifier
                            .fillMaxHeight(0.9f)
                            .aspectRatio(1f)
                        else Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f / 0.7f)
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    ImagePickPage(
                        modifier = Modifier
                            .then(
                                if (adaptiveInfo.isPhoneLandscape()) Modifier
                                    .fillMaxHeight()
                                else Modifier
                                    .fillMaxHeight(0.7f)
                            )
                            .fillMaxWidth(),
                        onImageSelect = {
                            selectImage = it
                            isSelectImage = false
                        },
                        pagerState
                    )
                }
            } else {
                ImageAreaCard(
                    Modifier
                        .then(
                            if (adaptiveInfo.isPhoneLandscape()) Modifier.fillMaxHeight(0.9f)
                            else Modifier.fillMaxWidth(0.7f)
                        )
                        .aspectRatio(1 / 1f),
                    targetShape = shapeList[selectedShapeIndex].polygon,
                    imageColor = animColor,
                    onImageClick = { isSelectImage = true },
                    selectImage = selectImage
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.weight(0.2f))
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .weight(3.5f),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.inverseSurface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.weight(0.1f))

                        Box(Modifier.fillMaxWidth(1f)) {
                            ButtonGroup(
                                modifier = Modifier.fillMaxWidth(),
                                overflowIndicator = { menuState ->
//                            ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
                                },
                                expandedRatio = ButtonGroupDefaults.ExpandedRatio,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                shapeList.forEachIndexed { index, label ->
                                    customItem(
                                        buttonGroupContent = {
                                            val contentPadding =
                                                PaddingValues(horizontal = 10.dp, vertical = 12.dp)
                                            val layoutDirection = LocalLayoutDirection.current

                                            ToggleButton(
                                                modifier =
                                                    Modifier.animateWidth(
                                                        interactionSource = interactionSources[index],
                                                        compressionLimit =
                                                            contentPadding.calculateEndPadding(
                                                                layoutDirection
                                                            ),
                                                    ),
                                                checked = selectedShapeIndex == index,
                                                onCheckedChange = {
                                                    if (isSelectImage) {
                                                        selectImage =
                                                            PresetImage.allImages[pagerState.currentPage].resName
                                                        isSelectImage = false
                                                    }
                                                    selectedShapeIndex = index
                                                },
                                                interactionSource = interactionSources[index],
                                                shapes = ButtonGroupDefaults.connectedMiddleButtonShapes(
                                                    shape = CircleShape,
                                                    pressedShape = connectedMiddleButtonPressShape,
                                                    checkedShape = connectedButtonCheckedShape,
                                                ),
                                                colors = ToggleButtonDefaults.colors(
                                                    containerColor = MaterialTheme.colorScheme.scrim.copy(
                                                        0.2f
                                                    ),
                                                    contentColor = MaterialTheme.colorScheme.surface.copy(
                                                        0.2f
                                                    ),
                                                    checkedContainerColor = MaterialTheme.colorScheme.surface.copy(
                                                        0.2f
                                                    ),
                                                    checkedContentColor = MaterialTheme.colorScheme.inverseSurface
                                                ),
                                                contentPadding = contentPadding,
                                            ) {
                                                Box(
                                                    Modifier
                                                        .size(25.dp)
                                                        .clip(shapeList[index].polygon.toShape())
                                                        .background(MaterialTheme.colorScheme.surface)
                                                )
                                            }
                                        },
                                        menuContent = {
//                                    DropdownMenuItem(
//                                        leadingIcon = { checkedIcons[index] },
//                                        text = { Text(label) },
//                                        onClick = {},
//                                        interactionSource = interactionSources[index],
//                                    )
                                        },
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.weight(0.1f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            colorList.forEachIndexed { index, color ->
                                ToggleButton(
                                    modifier = Modifier
                                        .then(
                                            if (selectedColorIndex == index) {
                                                Modifier.border(
                                                    2.dp,
                                                    Color.White,
                                                    MaterialTheme.shapes.medium
                                                )
                                            } else Modifier
                                        ),
                                    checked = selectedColorIndex == index,
                                    onCheckedChange = {
                                        if (isSelectImage) {
                                            selectImage =
                                                PresetImage.allImages[pagerState.currentPage].resName
                                            isSelectImage = false
                                        }
                                        selectedColorIndex = index
                                    },
                                    buttonSize = ToggleButtonSize.ExtraSmall,
                                    shapes = ButtonGroupDefaults.connectedMiddleButtonShapes(
                                        shape = CircleShape,
                                        pressedShape = connectedMiddleButtonPressShape,
                                        checkedShape = MaterialTheme.shapes.small,
                                    ),
                                    colors = ToggleButtonDefaults.colors(
                                        containerColor = color.toComposeColor(),
                                        contentColor = MaterialTheme.colorScheme.inverseSurface,
                                        checkedContainerColor = color.toComposeColor(),
                                        checkedContentColor = MaterialTheme.colorScheme.inverseSurface
                                    ),
                                    contentPadding = PaddingValues(
                                        horizontal = 10.dp,
                                        vertical = 10.dp
                                    ),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.weight(0.1f))

                        Slider(
                            state = slideState,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = true,
                            onValueChange = {
                                if (isSelectImage) {
                                    selectImage =
                                        PresetImage.allImages[pagerState.currentPage].resName
                                    isSelectImage = false
                                }
                                slideState.value = it
                            },
                            onValueChangeFinished = null,
                            colors = SliderDefaults.colors(),
                            interactionSource = remember { MutableInteractionSource() })

                        Spacer(Modifier.weight(0.1f))
                    }
                }
                Spacer(Modifier.weight(0.2f))
                Box(
                    Modifier
                        .fillMaxWidth(0.75f)
                        .weight(1f)
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(MaterialTheme.colorScheme.inverseSurface)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(Modifier.fillMaxWidth()) {

                        IconButton(
                            onClick = {
                                if (isSelectImage) {
                                    selectImage =
                                        PresetImage.allImages[pagerState.currentPage].resName
                                    isSelectImage = false
                                }
                                colorList = PresetFiveRandomColor
                                shapeList = PresetShape.presetFiveRandomShape
                            },
                            Modifier.align(Alignment.CenterVertically),
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = MaterialTheme.colorScheme.surface.copy(0.2f)
                            )
                        ) {
                            Icon(
                                painterResource(R.drawable.refresh_24px), null,
                                tint = MaterialTheme.colorScheme.surface
                            )
                        }

                        BasicTextField(
                            value = textState,
                            onValueChange = { textState = it },
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1f)
                                .clip(MaterialTheme.shapes.medium)
                                .padding(horizontal = 5.dp),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.surface
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            decorationBox = { innerTextField ->
                                // 使用 Box 配合 Alignment.CenterStart 实现绝对垂直居中
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (textState.isEmpty()) {
                                        // 如果需要占位符（Placeholder），可以在这里写
                                        Text(
                                            text = "起个名字吧！",
                                            color = Color.Gray,
                                        )
                                    }
                                    innerTextField() // 渲染实际的输入文本和光标
                                }
                            },
                        )

                        IconButton(
                            onClick = {
                                if (isSelectImage) {
                                    selectImage =
                                        PresetImage.allImages[pagerState.currentPage].resName
                                    isSelectImage = false
                                }
                                handler(
                                    RoutineContract.Intent.InsertCard(
                                        cardText = textState,
                                        cardColor = targetColor.toArgbLong(),
                                        cardImage = selectImage,
                                        cardShape = shapeList[selectedShapeIndex].shapeName
                                    )
                                )
                                onDismiss()
                            },
                            Modifier.align(Alignment.CenterVertically),
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = MaterialTheme.colorScheme.surface.copy(0.2f)
                            )
                        ) {
                            Icon(
                                painterResource(R.drawable.check_24px), null,
                                tint = MaterialTheme.colorScheme.surface
                            )
                        }
                    }
                }
                Spacer(Modifier.weight(0.1f))
            }
        }
    }

}

@Preview
@Composable
private fun Preview() {
    FullscreenCustomOverlay(true, {})
}