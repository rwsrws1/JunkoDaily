package com.junko.junkodaily.feature.routine.components

import android.app.Activity
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.indication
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.relocation.BringIntoViewResponder
import androidx.compose.foundation.relocation.bringIntoViewResponder
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonGroupDefaults.connectedButtonCheckedShape
import androidx.compose.material3.ButtonGroupDefaults.connectedMiddleButtonPressShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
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
import androidx.compose.material3.ripple
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import kotlin.math.roundToInt
import com.junko.junkodaily.core.designsystem.PresetColorList
import com.junko.junkodaily.core.designsystem.PresetFiveRandomColor
import com.junko.junkodaily.core.designsystem.adjustSaturationAndLightness
import com.junko.junkodaily.core.designsystem.components.ButtonPrimary
import com.junko.junkodaily.core.designsystem.components.ImageAreaCard
import com.junko.junkodaily.core.designsystem.components.OnboardingBubble
import com.junko.junkodaily.core.designsystem.isLandscapeMedium
import com.junko.junkodaily.core.designsystem.property.AssetIcons
import com.junko.junkodaily.core.designsystem.property.PresetImage
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.toArgbLong
import com.junko.junkodaily.core.designsystem.toComposeColor
import com.junko.junkodaily.core.designsystem.fadedOneLevel
import com.junko.junkodaily.core.designsystem.isTablet
import com.junko.junkodaily.core.designsystem.isTabletLandscape
import com.junko.junkodaily.core.designsystem.isTabletPortrait
import com.junko.junkodaily.core.model.RoutineCardWithLog
import com.junko.junkodaily.core.model.SingleEventKind
import com.junko.junkodaily.core.model.recordAnchor
import com.junko.junkodaily.feature.routine.LocalHandler
import com.junko.junkodaily.core.designsystem.R as R
import com.junko.junkodaily.feature.routine.RoutineContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.LocalDate

@Composable
fun FullscreenCustomOverlay(
    isShowCardPicker: Boolean,
    editingCard: RoutineCardWithLog? = null,
    showGuide: Boolean = false,
    onDismiss: () -> Unit,
    defaultImageKey: String = PresetImage.defaultImage.resName,
    initialCardName: String = "",
    onImageSelected: (String) -> Unit = {},
    onNameSelected: (String) -> Unit = {},
    eventDate: LocalDate = LocalDate.now(),
    singleEventMode: Boolean = false,
    singleEventKind: SingleEventKind = SingleEventKind.Event,
    onSingleEventKindSelected: (SingleEventKind) -> Unit = {},
) {
    var pickerSessionId by rememberSaveable { mutableIntStateOf(0) }
    var wasShowing by rememberSaveable { mutableStateOf(false) }
    var activeEditingCard by remember { mutableStateOf(editingCard) }
    var activeShowGuide by remember { mutableStateOf(showGuide) }

    if (isShowCardPicker) {
        if (!wasShowing || activeEditingCard?.cardId != editingCard?.cardId) {
            pickerSessionId++
        }
        activeEditingCard = editingCard
        activeShowGuide = showGuide
    }
    wasShowing = isShowCardPicker

    val view = LocalView.current
    val pinIme = isShowCardPicker && !showGuide && (
        (singleEventMode && editingCard == null) || editingCard?.recordAnchor() != null
        )
    DisposableEffect(pinIme) {
        if (!pinIme) return@DisposableEffect onDispose {}
        val window = (view.context as? Activity)?.window ?: return@DisposableEffect onDispose {}
        val previous = window.attributes.softInputMode
        val stateFlags = previous and WindowManager.LayoutParams.SOFT_INPUT_MASK_STATE
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING or stateFlags)
        onDispose {
            window.setSoftInputMode(previous)
        }
    }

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
        BackHandler(enabled = isShowCardPicker) {
            onDismiss()
        }
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            key(pickerSessionId) {
                CardPickerDialog(
                    editingCard = activeEditingCard,
                    showGuide = activeShowGuide,
                    defaultImageKey = defaultImageKey,
                    initialCardName = initialCardName,
                    onImageSelected = onImageSelected,
                    onNameSelected = onNameSelected,
                    eventDate = eventDate,
                    singleEventMode = singleEventMode,
                    singleEventKind = singleEventKind,
                    onSingleEventKindSelected = onSingleEventKindSelected,
                    onDismiss = onDismiss
                )
            }
        }
    }
}


@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
    ExperimentalFoundationApi::class,
)
@Composable
fun CardPickerDialog(
    modifier: Modifier = Modifier,
    editingCard: RoutineCardWithLog? = null,
    showGuide: Boolean = false,
    defaultImageKey: String = PresetImage.defaultImage.resName,
    initialCardName: String = "",
    onImageSelected: (String) -> Unit = {},
    onNameSelected: (String) -> Unit = {},
    eventDate: LocalDate = LocalDate.now(),
    singleEventMode: Boolean = false,
    singleEventKind: SingleEventKind = SingleEventKind.Event,
    onSingleEventKindSelected: (SingleEventKind) -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isImeVisible = WindowInsets.isImeVisible
    val focusRequester = remember { FocusRequester() }
    val textFieldInteractionSource = remember { MutableInteractionSource() }
    val nameFieldShakeOffset = remember { Animatable(0f) }
    var isTextFieldFocused by remember { mutableStateOf(false) }
    var wasImeVisible by remember { mutableStateOf(false) }
    val clearNameFieldFocus = {
        if (isTextFieldFocused) {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }
    LaunchedEffect(isImeVisible) {
        if (wasImeVisible && !isImeVisible && isTextFieldFocused) {
            focusManager.clearFocus()
        }
        wasImeVisible = isImeVisible
    }
    var isSubmitting by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val editingSingleEvent = editingCard?.recordAnchor() != null
    val creatingSingleEvent = singleEventMode && editingCard == null && !showGuide
    val singleEventEditorActive = creatingSingleEvent || editingSingleEvent
    var isNoteMode by rememberSaveable { mutableStateOf(singleEventEditorActive) }
    val flipProgress = remember { Animatable(if (isNoteMode) 1f else 0f) }
    var selectedKind by rememberSaveable(
        stateSaver = Saver(
            save = { it.storageValue },
            restore = { SingleEventKind.fromStorage(it) },
        )
    ) {
        mutableStateOf(
            if (editingSingleEvent && editingCard?.todoDate != null) {
                SingleEventKind.Todo
            } else if (editingSingleEvent) {
                SingleEventKind.Event
            } else {
                singleEventKind
            }
        )
    }
    var singleEventColor by rememberSaveable { mutableStateOf(PresetColorList.random()) }
    var singleEventShapeName by rememberSaveable {
        mutableStateOf(PresetShape.entries.random().shapeName)
    }
    var singleEventImageKey by rememberSaveable { mutableStateOf("") }
    val singleEventImageMutex = remember { Mutex() }
    val eventKindTitle = stringResource(R.string.single_event_kind_event)
    val todoKindTitle = stringResource(R.string.single_event_kind_todo)
    val singleEventTitle = if (selectedKind == SingleEventKind.Todo) todoKindTitle else eventKindTitle

    suspend fun resolveSingleEventImage(): String {
        return singleEventImageMutex.withLock {
            singleEventImageKey.ifBlank {
                randomAssetImageKey(context).also { singleEventImageKey = it }
            }
        }
    }

    LaunchedEffect(creatingSingleEvent) {
        if (creatingSingleEvent) {
            resolveSingleEventImage()
        }
    }
    LaunchedEffect(editingSingleEvent) {
        if (!editingSingleEvent) return@LaunchedEffect
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }
    var flipJob by remember { mutableStateOf<Job?>(null) }
    val noteFocusRequester = remember { FocusRequester() }
    var noteFieldFocused by remember { mutableStateOf(false) }
    var noteTextFieldValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        val initial = if (editingSingleEvent) editingCard?.noteText.orEmpty() else ""
        mutableStateOf(
            TextFieldValue(
                text = initial,
                selection = TextRange(initial.length)
            )
        )
    }
    var noteImage by rememberSaveable {
        mutableStateOf(if (editingSingleEvent) editingCard?.noteImage.orEmpty() else "")
    }
    val noteImageBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = noteImage) {
        value = if (noteImage.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(noteImage)
                    if (file.exists()) {
                        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                    } else {
                        null
                    }
                }.getOrNull()
            }
        }
    }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = copyNoteImageToInternalStorage(
                    context = context,
                    sourceUri = uri,
                    cardId = editingCard?.cardId ?: 0L,
                    recordDate = editingCard?.recordAnchor() ?: eventDate
                )
                if (savedPath != null) {
                    noteImage = savedPath
                }
            }
        }
    }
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
    val targetColor = when {
        creatingSingleEvent -> singleEventColor.toComposeColor()
        editingSingleEvent -> (editingCard?.cardColor ?: singleEventColor).toComposeColor()
        else -> colorList[selectedColorIndex].toComposeColor()
            .adjustSaturationAndLightness(saturationFactor = slideState.value)
    }
    val animColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec()
    )

    var showIconPicker by rememberSaveable(editingCard?.cardId) { mutableStateOf(false) }
    var selectImage by rememberSaveable(editingCard?.cardId) {
        mutableStateOf(
            editingCard?.cardImage?.takeIf { it.isNotBlank() } ?: defaultImageKey
        )
    }
    val currentPresetImage = if (AssetIcons.isAsset(selectImage)) {
        null
    } else {
        PresetImage.fromResName(selectImage)
    }
    val presetDefaultName = currentPresetImage?.let { stringResource(it.nameResId) }.orEmpty()
    var junkoNameApplyToken by remember { mutableIntStateOf(0) }
    var textFieldValue by rememberSaveable(editingCard?.cardId, stateSaver = TextFieldValue.Saver) {
        val initialText = when {
            editingCard != null -> editingCard.cardText.ifBlank { presetDefaultName }
            initialCardName.isNotBlank() -> initialCardName
            else -> presetDefaultName
        }
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(initialText.length)
            )
        )
    }
    var nameEditedByUser by rememberSaveable(editingCard?.cardId) {
        val initialText = textFieldValue.text
        mutableStateOf(
            editingCard != null &&
                initialText.isNotBlank() &&
                initialText != presetDefaultName
        )
    }
    val handler = LocalHandler.current

    LaunchedEffect(junkoNameApplyToken) {
        if (junkoNameApplyToken == 0) return@LaunchedEffect
        if (AssetIcons.isAsset(selectImage)) return@LaunchedEffect
        if (nameEditedByUser && textFieldValue.text.isNotBlank()) return@LaunchedEffect
        val name = presetDefaultName
        if (name.isBlank()) return@LaunchedEffect
        nameEditedByUser = false
        textFieldValue = TextFieldValue(
            text = name,
            selection = TextRange(name.length)
        )
    }

    LaunchedEffect(showGuide, guideStep) {
        if (showGuide && guideStep in 1..2) {
            guideStep = 0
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
            Column(
                modifier = Modifier.width(IntrinsicSize.Min),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.size(4.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { clearNameFieldFocus() })
                        },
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
                                                clearNameFieldFocus()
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
                                                    0.4f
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
                                                MaterialTheme.colorScheme.surface,
                                                MaterialTheme.shapes.medium
                                            )
                                        } else Modifier
                                    ),
                                checked = selectedColorIndex == index,
                                onCheckedChange = {
                                    clearNameFieldFocus()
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
                            clearNameFieldFocus()
                            slideState.value = it
                            if (showGuide && guideStep == 5) {
                                guideStep = 6
                            }
                        },
                        onValueChangeFinished = null,
                        colors = SliderDefaults.colors(
                            thumbColor = animColor,
                            activeTrackColor = animColor,
                            inactiveTrackColor = animColor.copy(alpha = 0.24f)
                        ),
                        interactionSource = remember { MutableInteractionSource() }
                    )
                    Spacer(Modifier.size(8.dp))
                }
            }

                Spacer(Modifier.size(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ButtonPrimary(
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.inverseSurface,
                            contentColor = MaterialTheme.colorScheme.surface
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        onClick = {
                            clearNameFieldFocus()
                            colorList = PresetFiveRandomColor
                            shapeList = PresetShape.presetFiveRandomShape
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.picker_random),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }

                    ButtonPrimary(
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { checkBtnBounds = it.boundsInRoot() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.inverseSurface,
                            contentColor = MaterialTheme.colorScheme.surface
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        onClick = {
                            if (isSubmitting || isNoteMode) return@ButtonPrimary
                            val finalCardText = textFieldValue.text.trim()
                            if (finalCardText.isEmpty()) {
                                scope.launch {
                                    nameFieldShakeOffset.snapTo(0f)
                                    val shakeOffsets = listOf(-12f, 12f, -10f, 10f, -6f, 6f, 0f)
                                    for (offset in shakeOffsets) {
                                        nameFieldShakeOffset.animateTo(
                                            targetValue = offset,
                                            animationSpec = tween(durationMillis = 45)
                                        )
                                    }
                                }
                                return@ButtonPrimary
                            }
                            if (creatingSingleEvent) {
                                val needWaitKeyboardHide = isImeVisible || isTextFieldFocused
                                focusManager.clearFocus(force = true)
                                keyboardController?.hide()
                                isNoteMode = true
                                flipJob?.cancel()
                                flipJob = scope.launch {
                                    if (needWaitKeyboardHide) {
                                        delay(200)
                                    }
                                    flipProgress.animateTo(
                                        targetValue = 1f,
                                        animationSpec = tween(
                                            durationMillis = 420,
                                            easing = FastOutSlowInEasing
                                        )
                                    )
                                }
                                return@ButtonPrimary
                            }
                            isSubmitting = true
                            if (editingCard == null) {
                                onImageSelected(selectImage)
                                onNameSelected(finalCardText)
                            }
                            val needWaitKeyboardHide = isImeVisible || isTextFieldFocused
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                            scope.launch {
                                if (needWaitKeyboardHide) {
                                    delay(200)
                                }
                                if (editingCard != null) {
                                    handler(
                                        RoutineContract.Intent.UpdateCard(
                                            cardId = editingCard.cardId,
                                            cardText = finalCardText,
                                            cardColor = targetColor.toArgbLong(),
                                            cardImage = selectImage,
                                            cardShape = shapeList[selectedShapeIndex].shapeName,
                                            singleEventDate = editingCard.singleEventDate,
                                            hidden = editingCard.hidden,
                                            todoSettledDate = editingCard.todoSettledDate,
                                            todoDate = editingCard.todoDate,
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
                        }
                    ) {
                        val goToNote = creatingSingleEvent
                        Text(
                            text = stringResource(
                                if (goToNote) R.string.picker_go_to_note else R.string.picker_complete
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            painter = painterResource(
                                if (goToNote) R.drawable.arrow_forward_24px else R.drawable.check_24px
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.surface
                        )
                    }
                }
                Spacer(Modifier.size(4.dp))
            }
        }
    }

    @Composable
    fun ImageArea(modifier: Modifier) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            BasicTextField(
                value = textFieldValue,
                onValueChange = {
                    textFieldValue = it
                    nameEditedByUser = it.text.isNotBlank() && it.text != presetDefaultName
                    if (showGuide && guideStep == 6) {
                        guideStep = 7
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .graphicsLayer {
                        translationX = nameFieldShakeOffset.value.dp.toPx()
                    }
                    .clip(MaterialTheme.shapes.medium)
                    .indication(textFieldInteractionSource, ripple(color = Color.White))
                    .focusRequester(focusRequester)
                    .onGloballyPositioned { nameFieldBounds = it.boundsInRoot() }
                    .onFocusChanged { focusState ->
                        isTextFieldFocused = focusState.isFocused
                            if (focusState.isFocused) {
                                textFieldValue = textFieldValue.copy(
                                    selection = TextRange(textFieldValue.text.length)
                                )
                                if (showGuide && guideStep == 6) {
                                guideStep = 7
                            }
                        }
                    },
                interactionSource = textFieldInteractionSource,
                singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    color = MaterialTheme.colorScheme.inverseSurface,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(
                    if (isTextFieldFocused) {
                        MaterialTheme.colorScheme.inverseSurface
                    } else {
                        Color.Transparent
                    }
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                ),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (textFieldValue.text.isEmpty()) {
                            Text(
                                text = stringResource(R.string.card_name_placeholder),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.6f),
                                    textAlign = TextAlign.Center
                                ),
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            innerTextField()
                        }
                        if (!isTextFieldFocused) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clickable(
                                        interactionSource = textFieldInteractionSource,
                                        indication = null,
                                        onClick = {
                                            textFieldValue = textFieldValue.copy(
                                                selection = TextRange(textFieldValue.text.length)
                                            )
                                            focusRequester.requestFocus()
                                            keyboardController?.show()
                                        }
                                    )
                            )
                        }
                    }
                },
            )

            Box(
                modifier = (if (adaptiveInfo.isLandscapeMedium() && !adaptiveInfo.isTablet()) {
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                } else {
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f / 0.7f)
                }).onGloballyPositioned { imageAreaBounds = it.boundsInRoot() },
                contentAlignment = Alignment.Center
            ) {
                ImageAreaCard(
                    Modifier
                        .fillMaxHeight(if (adaptiveInfo.isLandscapeMedium() && !adaptiveInfo.isTablet()) 0.8f else 1f)
                        .aspectRatio(1f),
                    targetShape = shapeList[selectedShapeIndex].polygon,
                    imageColor = animColor,
                    onImageClick = {
                        clearNameFieldFocus()
                        showIconPicker = true
                    },
                    selectImage = selectImage
                )
            }
        }
    }

    val flip = flipProgress.value
    val showingNoteBack = flip > 0.5f
    val isLandscapePicker = adaptiveInfo.isLandscapeMedium()
    val isTablet = adaptiveInfo.isTablet()
    val dialogWidth = lerp(
        if (isLandscapePicker && !isTablet) 600.dp else 300.dp,
        if (isLandscapePicker && !isTablet) 420.dp else 300.dp,
        flip
    )
    val dialogHeight = lerp(
        if (isLandscapePicker && !isTablet) 600.dp / 2.2f else 300.dp * 1.6f,
        if (isLandscapePicker && !isTablet) 310.dp else 420.dp,
        flip
    )
    var hostSize by remember { mutableStateOf(IntSize.Zero) }
    var noteAnchor by remember { mutableStateOf<IntOffset?>(null) }
    val layoutDensity = LocalDensity.current
    val cardWidthPx = with(layoutDensity) { dialogWidth.roundToPx() }
    val cardHeightPx = with(layoutDensity) { dialogHeight.roundToPx() }
    val centeredInHost = IntOffset(
        x = ((hostSize.width - cardWidthPx) / 2f).roundToInt(),
        y = ((hostSize.height - cardHeightPx) / 2f).roundToInt(),
    )
    SideEffect {
        if (
            singleEventEditorActive &&
            noteAnchor == null &&
            !isImeVisible &&
            hostSize.width > 0 &&
            hostSize.height > 0
        ) {
            noteAnchor = centeredInHost
        }
    }
    val pinnedNoteOffset = noteAnchor

    BackHandler(enabled = isNoteMode) {
        if (isSubmitting) return@BackHandler
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        if (singleEventEditorActive) {
            onDismiss()
            return@BackHandler
        }
        flipJob?.cancel()
        flipJob = scope.launch {
            flipProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
            isNoteMode = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (singleEventEditorActive) {
                    Modifier.bringIntoViewResponder(KeepInPlaceBringIntoView)
                } else {
                    Modifier
                }
            )
            .onSizeChanged { hostSize = it }
            .pointerInput(showingNoteBack) {
                detectTapGestures(onTap = {
                    if (showingNoteBack) {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    } else {
                        clearNameFieldFocus()
                    }
                })
            }
            .onGloballyPositioned { containerBounds = it.boundsInRoot() }
    ) {
        Surface(
            modifier = Modifier
                .then(
                    if (singleEventEditorActive && pinnedNoteOffset != null) {
                        Modifier.offset { pinnedNoteOffset }
                    } else {
                        Modifier.align(Alignment.Center)
                    }
                )
                .width(dialogWidth)
                .height(dialogHeight)
                .graphicsLayer {
                    rotationY = flip * 180f
                    cameraDistance = 16f * density
                }
                .pointerInput(showingNoteBack) {
                    detectTapGestures(onTap = {
                        if (showingNoteBack) {
                            if (isImeVisible || noteFieldFocused) {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            }
                        } else {
                            clearNameFieldFocus()
                        }
                    })
                },
            shape = MaterialTheme.shapes.extraLarge,
            color = animColor.fadedOneLevel(),
            shadowElevation = 12.dp
        ) {
            if (!showingNoteBack) {
                if (adaptiveInfo.isLandscapeMedium() && !adaptiveInfo.isTablet()) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                animColor.fadedOneLevel()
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
                                animColor.fadedOneLevel()
                            )
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ImageArea(Modifier.fillMaxWidth())
                        ColorShapeArea(Modifier.fillMaxWidth())
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationY = 180f
                            alpha = ((flip - 0.5f) / 0.5f).coerceIn(0f, 1f)
                        }
                        .padding(14.dp)
                ) {
                    CardBackEditContent(
                        cardTitle = if (singleEventEditorActive) singleEventTitle else textFieldValue.text.trim(),
                        header = if (singleEventEditorActive) {
                            {
                                val showTodoMoveHint = creatingSingleEvent &&
                                    selectedKind == SingleEventKind.Todo &&
                                    eventDate != LocalDate.now()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (showTodoMoveHint) {
                                        Text(
                                            text = stringResource(R.string.todo_moves_to_today),
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = MaterialTheme.colorScheme.inverseSurface,
                                            ),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                    } else {
                                        Spacer(Modifier.weight(1f))
                                    }
                                    SingleEventKindToggle(
                                        selected = selectedKind,
                                        onSelected = { kind ->
                                            if (selectedKind == kind) return@SingleEventKindToggle
                                            selectedKind = kind
                                            if (creatingSingleEvent) onSingleEventKindSelected(kind)
                                        }
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        autoShowKeyboard = creatingSingleEvent,
                        noteTextFieldValue = noteTextFieldValue,
                        onNoteTextFieldValueChange = { noteTextFieldValue = it },
                        focusRequester = noteFocusRequester,
                        onFocusChanged = { noteFieldFocused = it },
                        onDone = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        },
                        noteImageBitmap = noteImageBitmap,
                        onPickImageClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        onRemoveImageClick = { noteImage = "" },
                        onSaveButtonPositioned = {},
                        onSaveClick = saveNote@{
                            if (isSubmitting) return@saveNote
                            val finalCardText = if (singleEventEditorActive) {
                                singleEventTitle
                            } else {
                                textFieldValue.text.trim()
                            }
                            if (finalCardText.isEmpty()) return@saveNote
                            isSubmitting = true
                            if (!singleEventEditorActive) {
                                onImageSelected(selectImage)
                                onNameSelected(finalCardText)
                            }
                            val needWaitKeyboardHide = isImeVisible || noteFieldFocused
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                            scope.launch {
                                val editing = editingCard
                                val imageKey = when {
                                    creatingSingleEvent -> resolveSingleEventImage()
                                    editingSingleEvent -> editing?.cardImage.orEmpty()
                                    else -> selectImage
                                }
                                val shapeName = when {
                                    creatingSingleEvent -> singleEventShapeName
                                    editingSingleEvent -> editing?.cardShape.orEmpty()
                                    else -> shapeList[selectedShapeIndex].shapeName
                                }
                                val color = when {
                                    editingSingleEvent -> editing?.cardColor ?: targetColor.toArgbLong()
                                    else -> targetColor.toArgbLong()
                                }
                                if (needWaitKeyboardHide) {
                                    delay(200)
                                }
                                val existing = editing?.takeIf { editingSingleEvent }
                                if (existing != null) {
                                    val anchor = existing.recordAnchor() ?: eventDate
                                    val asTodo = selectedKind == SingleEventKind.Todo
                                    handler(
                                        RoutineContract.Intent.UpdateCard(
                                            cardId = existing.cardId,
                                            cardText = finalCardText,
                                            cardColor = color,
                                            cardImage = imageKey,
                                            cardShape = shapeName,
                                            singleEventDate = if (asTodo) null else anchor,
                                            hidden = existing.hidden,
                                            todoSettledDate = if (asTodo) existing.todoSettledDate else null,
                                            todoDate = if (asTodo) anchor else null,
                                        )
                                    )
                                    val noteRecordDate = anchor
                                    val noteCompleted = if (asTodo) {
                                        existing.todoSettledDate == anchor
                                    } else {
                                        true
                                    }
                                    handler(
                                        RoutineContract.Intent.UpsertDailyLog(
                                            cardId = existing.cardId,
                                            recordDate = noteRecordDate,
                                            isCompleted = noteCompleted,
                                            completedAt = existing.completedAt ?: Instant.now(),
                                            noteText = noteTextFieldValue.text.trim(),
                                            noteImage = noteImage,
                                        )
                                    )
                                } else {
                                    handler(
                                        RoutineContract.Intent.InsertSingleEventCard(
                                            cardText = finalCardText,
                                            cardColor = color,
                                            cardImage = imageKey,
                                            cardShape = shapeName,
                                            recordDate = eventDate,
                                            noteText = noteTextFieldValue.text.trim(),
                                            noteImage = noteImage,
                                            todoDate = if (selectedKind == SingleEventKind.Todo) {
                                                eventDate
                                            } else {
                                                null
                                            },
                                        )
                                    )
                                }
                                onDismiss()
                            }
                        }
                    )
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

    if (showIconPicker) {
        AssetIconPickerSheet(
            initialStorageKey = selectImage,
            showGuide = showGuide && guideStep <= 2,
            onDismiss = { showIconPicker = false },
            onConfirm = { storageKey ->
                showIconPicker = false
                selectImage = storageKey
                onImageSelected(storageKey)
                junkoNameApplyToken++
                if (showGuide && guideStep <= 2) {
                    guideStep = 3
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
private object KeepInPlaceBringIntoView : BringIntoViewResponder {
    override fun calculateRectForParent(localRect: Rect): Rect = Rect(0f, 0f, 1f, 1f)

    override suspend fun bringChildIntoView(localRect: () -> Rect?) = Unit
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SingleEventKindToggle(
    selected: SingleEventKind,
    onSelected: (SingleEventKind) -> Unit,
) {
    val eventLabel = stringResource(R.string.single_event_kind_event)
    val todoLabel = stringResource(R.string.single_event_kind_todo)
    val measure = if (eventLabel.length >= todoLabel.length) eventLabel else todoLabel
    Row(verticalAlignment = Alignment.CenterVertically) {
        SingleEventKind.entries.forEachIndexed { index, kind ->
            val shapes = when (index) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                else -> ButtonGroupDefaults.connectedTrailingButtonShapes()
            }
            val label = if (kind == SingleEventKind.Todo) todoLabel else eventLabel
            ToggleButton(
                checked = selected == kind,
                onCheckedChange = { checked ->
                    if (checked) onSelected(kind)
                },
                buttonSize = ToggleButtonSize.ExtraSmall,
                shapes = shapes,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = measure,
                        modifier = Modifier.alpha(0f),
                    )
                    Text(text = label)
                }
            }
        }
    }
}

private suspend fun randomAssetImageKey(context: Context): String {
    val icons = AssetIcons.sections(context)
        .flatMap { section -> section.groups }
        .flatMap { group -> group.icons }
    return icons.randomOrNull()?.let(AssetIcons::storageKey)
        ?: PresetImage.entries.random().resName
}

@Preview
@Composable
private fun Preview() {
    FullscreenCustomOverlay(true, null, false, {})
}
