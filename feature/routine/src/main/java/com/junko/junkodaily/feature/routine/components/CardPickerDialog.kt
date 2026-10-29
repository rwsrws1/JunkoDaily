package com.junko.junkodaily.feature.routine.components

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.junko.junkodaily.core.designsystem.PresetColorList
import com.junko.junkodaily.core.designsystem.PresetFiveRandomColor
import com.junko.junkodaily.core.designsystem.adjustSaturationAndLightness
import com.junko.junkodaily.core.designsystem.components.ImageAreaCard
import com.junko.junkodaily.core.designsystem.components.OnboardingBubble
import com.junko.junkodaily.core.designsystem.isPhoneLandscape
import com.junko.junkodaily.core.designsystem.property.PresetImage
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.toArgbLong
import com.junko.junkodaily.core.designsystem.toComposeColor
import com.junko.junkodaily.core.designsystem.toCompositeOverSurface
import com.junko.junkodaily.core.model.RoutineCardWithLog
import com.junko.junkodaily.feature.routine.LocalHandler
import com.junko.junkodaily.feature.routine.R
import com.junko.junkodaily.feature.routine.RoutineContract
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FullscreenCustomOverlay(
    isShowCardPicker: Boolean,
    editingCard: RoutineCardWithLog? = null,
    showGuide: Boolean = false,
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
            CardPickerDialog(
                editingCard = editingCard,
                showGuide = showGuide,
                onDismiss = onDismiss
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun CardPickerDialog(
    modifier: Modifier = Modifier,
    editingCard: RoutineCardWithLog? = null,
    showGuide: Boolean = false,
    onDismiss: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isImeVisible = WindowInsets.isImeVisible
    var isTextFieldFocused by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var guideStep by rememberSaveable { mutableIntStateOf(0) }
    var containerBounds by remember { mutableStateOf(Rect.Zero) }
    var imageAreaBounds by remember { mutableStateOf(Rect.Zero) }
    var shapeRowBounds by remember { mutableStateOf(Rect.Zero) }
    var colorRowBounds by remember { mutableStateOf(Rect.Zero) }
    var sliderBounds by remember { mutableStateOf(Rect.Zero) }
    var nameFieldBounds by remember { mutableStateOf(Rect.Zero) }
    var checkBtnBounds by remember { mutableStateOf(Rect.Zero) }
    var selectedShapeIndex by rememberSaveable(editingCard?.cardId) { mutableIntStateOf(0) }
    var selectedColorIndex by rememberSaveable(editingCard?.cardId) { mutableIntStateOf(0) }

    var colorList by remember(editingCard) {
        mutableStateOf(
            if (editingCard != null) {
                listOf(editingCard.cardColor) + PresetColorList.filter { it != editingCard.cardColor }.shuffled().take(4)
            } else {
                PresetFiveRandomColor
            }
        )
    }
    var shapeList by remember(editingCard) {
        mutableStateOf(
            if (editingCard != null) {
                val currentShape = PresetShape.fromName(editingCard.cardShape)
                listOf(currentShape) + PresetShape.entries.filter { it != currentShape }.shuffled().take(4)
            } else {
                PresetShape.presetFiveRandomShape
            }
        )
    }

    val slideState = rememberSliderState(
        value = 1f,
        steps = 0, trackRange = 0f..2f
    )

    val interactionSources =
        remember { List(shapeList.size) { MutableInteractionSource() } }
    val targetColor = colorList[selectedColorIndex].toComposeColor()
        .adjustSaturationAndLightness(saturationFactor = slideState.value)
    val animColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec()
    )

    var isSelectImage by rememberSaveable(editingCard?.cardId) { mutableStateOf(false) }
    var selectImage by rememberSaveable(editingCard?.cardId) {
        mutableStateOf(editingCard?.cardImage ?: PresetImage.defaultImage.resName)
    }
    val initialImagePage = remember(editingCard) {
        PresetImage.allImages.indexOfFirst { it.resName == selectImage }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = initialImagePage,
        pageCount = { PresetImage.allImages.size }
    )
    val currentPresetImage = if (isSelectImage) {
        PresetImage.allImages[pagerState.currentPage]
    } else {
        PresetImage.fromResName(selectImage)
    }
    val defaultCardName = stringResource(currentPresetImage.nameResId)
    var textState by rememberSaveable(editingCard?.cardId) {
        mutableStateOf(editingCard?.cardText?.ifBlank { defaultCardName } ?: defaultCardName)
    }
    var isCustomText by rememberSaveable(editingCard?.cardId) {
        mutableStateOf(
            editingCard != null &&
                editingCard.cardText.isNotBlank() &&
                editingCard.cardText != defaultCardName
        )
    }
    val handler = LocalHandler.current

    LaunchedEffect(defaultCardName) {
        if (!isCustomText) {
            textState = defaultCardName
        }
    }

    LaunchedEffect(isSelectImage, pagerState.currentPage, guideStep, showGuide) {
        if (showGuide && isSelectImage && guideStep == 1 && pagerState.currentPage != initialImagePage) {
            guideStep = 2
        }
    }

    val adaptiveInfo = currentWindowAdaptiveInfo()

    @Composable
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    fun ColorShapeArea(modifier: Modifier) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.size(4.dp))
            Card(
                modifier = Modifier.width(IntrinsicSize.Min),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.inverseSurface
                )
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.size(8.dp))
                    Box(
                        modifier = Modifier.onGloballyPositioned { shapeRowBounds = it.boundsInRoot() }
                    ) {
                        ButtonGroup(
                            modifier = Modifier,
                            overflowIndicator = { menuState ->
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
                                                if (showGuide && guideStep == 3) {
                                                    guideStep = 4
                                                }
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
                                                    .size(24.dp)
                                                    .clip(shapeList[index].polygon.toShape())
                                                    .background(MaterialTheme.colorScheme.surface)
                                            )
                                        }
                                    },
                                    menuContent = {
                                        },
                                )
                            }
                        }
                    }
                    Spacer(Modifier.size(4.dp))
                    Row(
                        modifier = Modifier.onGloballyPositioned { colorRowBounds = it.boundsInRoot() },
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
                                    if (showGuide && guideStep == 4) {
                                        guideStep = 5
                                    }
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
                    Spacer(Modifier.size(8.dp))
                    Slider(
                        state = slideState,
                        modifier = Modifier.onGloballyPositioned { sliderBounds = it.boundsInRoot() },
                        enabled = true,
                        onValueChange = {
                            if (isSelectImage) {
                                selectImage =
                                    PresetImage.allImages[pagerState.currentPage].resName
                                isSelectImage = false
                            }
                            slideState.value = it
                            if (showGuide && guideStep == 5) {
                                guideStep = 6
                            }
                        },
                        onValueChangeFinished = null,
                        colors = SliderDefaults.colors(),
                        interactionSource = remember { MutableInteractionSource() })
                    Spacer(Modifier.size(8.dp))
                }
            }

            Spacer(Modifier.size(8.dp))

            Box(
                Modifier
                    .fillMaxWidth(0.75f)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(MaterialTheme.colorScheme.inverseSurface)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                        onValueChange = {
                            textState = it
                            isCustomText = it.isNotBlank() && it != defaultCardName
                            if (showGuide && guideStep == 6) {
                                guideStep = 7
                            }
                        },
                        modifier = Modifier
                            .height(30.dp)
                            .weight(1f)
                            .clip(MaterialTheme.shapes.medium)
                            .padding(horizontal = 5.dp)
                            .onGloballyPositioned { nameFieldBounds = it.boundsInRoot() }
                            .onFocusChanged { focusState ->
                                isTextFieldFocused = focusState.isFocused
                                if (focusState.isFocused && showGuide && guideStep == 6) {
                                    guideStep = 7
                                }
                            },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.surface
                        ),
                        cursorBrush = SolidColor(Color.White),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            }
                        ),
                        decorationBox = { innerTextField ->
                            // 使用 Box 配合 Alignment.CenterStart 实现绝对垂直居中
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (textState.isEmpty()) {
                                    // 如果需要占位符（Placeholder），可以在这里写
                                    Text(
                                        text = stringResource(R.string.card_name_placeholder),
                                        color = Color.Gray,
                                        maxLines = 1
                                    )
                                }
                                innerTextField() // 渲染实际的输入文本和光标
                            }
                        },
                    )

                    IconButton(
                        onClick = {
                            if (isSubmitting) return@IconButton
                            isSubmitting = true
                            val needWaitKeyboardHide = isImeVisible || isTextFieldFocused
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                            scope.launch {
                                if (needWaitKeyboardHide) {
                                    delay(200)
                                }
                                if (isSelectImage) {
                                    selectImage =
                                        PresetImage.allImages[pagerState.currentPage].resName
                                    isSelectImage = false
                                }
                                val finalCardText = textState.ifBlank { defaultCardName }
                                if (editingCard != null) {
                                    handler(
                                        RoutineContract.Intent.UpdateCard(
                                            cardId = editingCard.cardId,
                                            cardText = finalCardText,
                                            cardColor = targetColor.toArgbLong(),
                                            cardImage = selectImage,
                                            cardShape = shapeList[selectedShapeIndex].shapeName
                                        )
                                    )
                                } else {
                                    handler(
                                        RoutineContract.Intent.InsertCard(
                                            cardText = finalCardText,
                                            cardColor = targetColor.toArgbLong(),
                                            cardImage = selectImage,
                                            cardShape = shapeList[selectedShapeIndex].shapeName
                                        )
                                    )
                                }
                                onDismiss()
                            }
                        },
                        Modifier
                            .align(Alignment.CenterVertically)
                            .onGloballyPositioned { checkBtnBounds = it.boundsInRoot() },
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
            Spacer(Modifier.size(4.dp))
        }
    }

    @Composable
    fun ImageArea(modifier: Modifier) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            if (isSelectImage) {
                ImagePickPage(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f / 0.7f)
                        .onGloballyPositioned { imageAreaBounds = it.boundsInRoot() },
                    onImageSelect = {
                        selectImage = it
                        isSelectImage = false
                        val targetPage = PresetImage.allImages.indexOfFirst { img -> img.resName == it }
                        if (targetPage >= 0 && targetPage != pagerState.currentPage) {
                            scope.launch { pagerState.scrollToPage(targetPage) }
                        }
                        if (showGuide && guideStep <= 2) {
                            guideStep = 3
                        }
                    },
                    pagerState
                )
            } else {
                ImageAreaCard(
                    Modifier
                        .then(
                            if (adaptiveInfo.isPhoneLandscape()) Modifier.fillMaxHeight(0.8f)
                            else Modifier.fillMaxWidth(0.7f)
                        )
                        .aspectRatio(1 / 1f)
                        .onGloballyPositioned { imageAreaBounds = it.boundsInRoot() },
                    targetShape = shapeList[selectedShapeIndex].polygon,
                    imageColor = animColor,
                    onImageClick = {
                        isSelectImage = true
                        if (showGuide && guideStep == 0) {
                            guideStep = 1
                        }
                    },
                    selectImage = selectImage
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { containerBounds = it.boundsInRoot() }
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.Center)
                .width(if (adaptiveInfo.isPhoneLandscape()) 600.dp else 300.dp)
                .aspectRatio(if (adaptiveInfo.isPhoneLandscape()) 2.2f / 1f else 1f / 1.5f),
            shape = MaterialTheme.shapes.extraLarge,
            shadowElevation = 12.dp
        ) {
            if (adaptiveInfo.isPhoneLandscape()) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            animColor.toCompositeOverSurface()
                        )
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ImageArea(
                        Modifier
                            .fillMaxHeight()
                            .weight(1f)
                    )
                    ColorShapeArea(
                        Modifier
                            .fillMaxHeight()
                            .weight(1f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            animColor.toCompositeOverSurface()
                        )
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    ImageArea(Modifier.fillMaxWidth())
                    ColorShapeArea(Modifier.fillMaxWidth())
                }
            }
        }

        if (showGuide) {
            when (guideStep) {
                0 -> {
                    OnboardingBubble(
                        visible = true,
                        text = stringResource(R.string.hint_picker_click_image),
                        targetBounds = imageAreaBounds,
                        containerBounds = containerBounds,
                        showArrow = true,
                        preferAbove = true
                    )
                }

                1 -> {
                    OnboardingBubble(
                        visible = true,
                        text = "← ${stringResource(R.string.hint_picker_swipe_image)} →",
                        targetBounds = imageAreaBounds,
                        containerBounds = containerBounds,
                        showArrow = false,
                        preferAbove = true,
                        animateHorizontal = true
                    )
                }

                2 -> {
                    OnboardingBubble(
                        visible = true,
                        text = stringResource(R.string.hint_picker_confirm_image),
                        targetBounds = imageAreaBounds,
                        containerBounds = containerBounds,
                        showArrow = true,
                        preferAbove = true
                    )
                }

                3 -> {
                    OnboardingBubble(
                        visible = true,
                        text = stringResource(R.string.hint_picker_select_shape),
                        targetBounds = shapeRowBounds,
                        containerBounds = containerBounds,
                        showArrow = true,
                        preferAbove = true
                    )
                }

                4 -> {
                    OnboardingBubble(
                        visible = true,
                        text = stringResource(R.string.hint_picker_select_color),
                        targetBounds = colorRowBounds,
                        containerBounds = containerBounds,
                        showArrow = true,
                        preferAbove = true
                    )
                }

                5 -> {
                    OnboardingBubble(
                        visible = true,
                        text = "← ${stringResource(R.string.hint_picker_slide_shade)} →",
                        targetBounds = sliderBounds,
                        containerBounds = containerBounds,
                        showArrow = true,
                        preferAbove = true,
                        animateHorizontal = true
                    )
                }

                6 -> {
                    OnboardingBubble(
                        visible = true,
                        text = stringResource(R.string.hint_picker_enter_name),
                        targetBounds = nameFieldBounds,
                        containerBounds = containerBounds,
                        showArrow = true,
                        preferAbove = true
                    )
                }

                7 -> {
                    OnboardingBubble(
                        visible = true,
                        text = stringResource(R.string.hint_picker_confirm_card),
                        targetBounds = checkBtnBounds,
                        containerBounds = containerBounds,
                        showArrow = true,
                        preferAbove = true
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    FullscreenCustomOverlay(true, null, false, {})
}
