package com.junko.junkodaily.feature.routine.components

import com.junko.junkodaily.core.designsystem.R as R

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.junko.junkodaily.core.designsystem.components.ButtonPrimary
import com.junko.junkodaily.core.designsystem.components.ImageAreaCard
import com.junko.junkodaily.core.designsystem.components.OnboardingBubble
import com.junko.junkodaily.core.designsystem.isLandscapeMedium
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.theme.AppTheme
import com.junko.junkodaily.core.designsystem.fadedOneLevel
import com.junko.junkodaily.core.designsystem.isTabletLandscape
import com.junko.junkodaily.core.designsystem.isTabletPortrait
import com.junko.junkodaily.core.model.RoutineCardWithLog
import com.junko.junkodaily.feature.routine.LocalHandler
import com.junko.junkodaily.feature.routine.RoutineContract
import com.junko.junkodaily.feature.routine.composeColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CardBackNoteOverlay(
    activeCard: RoutineCardWithLog?,
    recordDate: LocalDate,
    originBounds: Rect,
    containerBounds: Rect,
    showCompleteHint: Boolean = false,
    onDismiss: () -> Unit
) {
    if (activeCard == null) return

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isImeVisible = WindowInsets.isImeVisible
    val handler = LocalHandler.current
    val isPreview = LocalInspectionMode.current
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val isLandscape = adaptiveInfo.isLandscapeMedium()
    val isTablet = adaptiveInfo.isTabletLandscape() || adaptiveInfo.isTabletPortrait()

    var isClosing by remember(activeCard.cardId, recordDate) { mutableStateOf(false) }

    var noteTextFieldValue by rememberSaveable(
        activeCard.cardId,
        recordDate.toString(),
        stateSaver = TextFieldValue.Saver
    ) {
        mutableStateOf(
            TextFieldValue(
                text = activeCard.noteText,
                selection = TextRange(activeCard.noteText.length)
            )
        )
    }
    var noteImage by rememberSaveable(activeCard.cardId, recordDate.toString()) {
        mutableStateOf(activeCard.noteImage)
    }

    val focusRequester = remember(activeCard.cardId, recordDate) { FocusRequester() }
    var isTextFieldFocused by remember { mutableStateOf(false) }
    var overlayBounds by remember { mutableStateOf(Rect.Zero) }
    var saveButtonBounds by remember { mutableStateOf(Rect.Zero) }
    var wasImeVisible by remember { mutableStateOf(false) }
    var keyboardWasShown by remember(activeCard.cardId, recordDate) { mutableStateOf(false) }
    LaunchedEffect(isImeVisible, isTextFieldFocused) {
        if (isImeVisible || isTextFieldFocused) {
            keyboardWasShown = true
        }
        if (wasImeVisible && !isImeVisible && isTextFieldFocused) {
            focusManager.clearFocus()
        }
        wasImeVisible = isImeVisible
    }

    val flipProgress = remember(activeCard.cardId, recordDate) {
        Animatable(if (isPreview) 1f else 0f)
    }
    val expandProgress = remember(activeCard.cardId, recordDate) {
        Animatable(if (isPreview) 1f else 0f)
    }

    LaunchedEffect(activeCard.cardId, recordDate) {
        if (isPreview) return@LaunchedEffect
        flipProgress.snapTo(0f)
        expandProgress.snapTo(0f)
        coroutineScope {
            launch {
                flipProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
                )
            }
            launch {
                expandProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    val triggerClose: (saveBeforeClose: Boolean) -> Unit = { saveBeforeClose ->
        if (!isClosing) {
            isClosing = true
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            if (saveBeforeClose) {
                handler(
                    RoutineContract.Intent.UpsertDailyLog(
                        cardId = activeCard.cardId,
                        recordDate = recordDate,
                        isCompleted = true,
                        completedAt = activeCard.completedAt ?: Instant.now(),
                        noteText = noteTextFieldValue.text.trim(),
                        noteImage = noteImage
                    )
                )
            }
            scope.launch {
                coroutineScope {
                    launch {
                        expandProgress.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        flipProgress.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                        )
                    }
                }
                onDismiss()
            }
        }
    }

    if (!isPreview) {
        BackHandler {
            triggerClose(false)
        }
    }

    val photoPickerLauncher = rememberNotePhotoPicker(enabled = !isPreview) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = copyNoteImageToInternalStorage(
                    context = context,
                    sourceUri = uri,
                    cardId = activeCard.cardId,
                    recordDate = recordDate
                )
                if (savedPath != null) {
                    noteImage = savedPath
                }
            }
        }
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

    val targetDialogWidthDp = if (isLandscape && !isTablet) 420.dp else 300.dp
    val targetDialogHeightDp = if (isLandscape && !isTablet) 310.dp else 420.dp

    val targetWidthPx = with(density) { targetDialogWidthDp.toPx() }
    val targetHeightPx = with(density) { targetDialogHeightDp.toPx() }

    // 浮层铺满窗口，卡片偏移相对浮层左上角。例行页在横屏时位于导航栏右侧，
    // 必须把页面在窗口中的偏移加回去，翻转起点和停留位置才会落在页面正中。
    val hasOverlayOrigin = overlayBounds.width > 0f && overlayBounds.height > 0f
    val overlayLeft = if (hasOverlayOrigin) overlayBounds.left else 0f
    val overlayTop = if (hasOverlayOrigin) overlayBounds.top else 0f
    val hasContainer = containerBounds.width > 0f && containerBounds.height > 0f
    val spaceLeft = if (hasContainer) containerBounds.left - overlayLeft else 0f
    val spaceTop = if (hasContainer) containerBounds.top - overlayTop else 0f
    val spaceWidth = if (hasContainer) {
        containerBounds.width
    } else {
        overlayBounds.width.takeIf { it > 0f } ?: targetWidthPx * 1.2f
    }
    val spaceHeight = if (hasContainer) {
        containerBounds.height
    } else {
        overlayBounds.height.takeIf { it > 0f } ?: targetHeightPx * 1.2f
    }

    val hasValidOrigin = originBounds.width > 0f && originBounds.height > 0f
    val startWidthPx = if (hasValidOrigin) originBounds.width else with(density) { 100.dp.toPx() }
    val startHeightPx = if (hasValidOrigin) originBounds.height else with(density) { 150.dp.toPx() }
    val startLeftPx = if (hasValidOrigin) {
        originBounds.left - overlayLeft
    } else {
        spaceLeft + (spaceWidth - startWidthPx) / 2f
    }
    val startTopPx = if (hasValidOrigin) {
        originBounds.top - overlayTop
    } else {
        spaceTop + (spaceHeight - startHeightPx) / 2f
    }

    val targetLeftPx = spaceLeft + (spaceWidth - targetWidthPx) / 2f
    val targetTopPx = spaceTop + (spaceHeight - targetHeightPx) / 2f

    val expand = expandProgress.value

    val currentWidthPx = lerp(startWidthPx, targetWidthPx, expand)
    val currentHeightPx = lerp(startHeightPx, targetHeightPx, expand)
    val currentLeftPx = lerp(startLeftPx, targetLeftPx, expand)
    val currentTopPx = lerp(startTopPx, targetTopPx, expand)

    val currentWidthDp = with(density) { currentWidthPx.toDp() }
    val currentHeightDp = with(density) { currentHeightPx.toDp() }
    val cornerRadiusDp = with(density) {
        lerp(16.dp.toPx(), 28.dp.toPx(), expand).toDp()
    }
    val rotationYDeg = flipProgress.value * 180f
    val isShowingBack = isPreview || rotationYDeg > 90f
    val backContentAlpha = ((expand - 0.2f) / 0.8f).coerceIn(0f, 1f)
    val autoShowKeyboard = activeCard.noteText.isBlank() && activeCard.noteImage.isBlank()
    val inputFinished = showCompleteHint &&
        !isClosing &&
        expand > 0.85f &&
        isShowingBack &&
        !isImeVisible &&
        !isTextFieldFocused &&
        (keyboardWasShown || noteTextFieldValue.text.isNotBlank() || noteImage.isNotBlank())
    val cardColor = activeCard.composeColor

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { overlayBounds = it.boundsInRoot() }
    ) {
        // 半透明遮罩背景（点击遮罩仅关闭不保存）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.4f * expand))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            if (expandProgress.value > 0.8f) {
                                triggerClose(false)
                            }
                        }
                    )
                }
        )

        Surface(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = currentLeftPx.roundToInt(),
                        y = currentTopPx.roundToInt()
                    )
                }
                .size(width = currentWidthDp, height = currentHeightDp)
                .graphicsLayer {
                    if (!isPreview) {
                        rotationY = rotationYDeg
                        cameraDistance = 16f * this.density
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            if (isImeVisible) {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            }
                        }
                    )
                },
            shape = RoundedCornerShape(cornerRadiusDp),
            color = cardColor.fadedOneLevel(),
            shadowElevation = lerp(6f, 16f, expand).dp
        ) {
            if (!isShowingBack) {
                // 正面：保持已打卡状态的卡片外观
                val shape = remember(activeCard.cardId, activeCard.cardShape) {
                    PresetShape.fromName(activeCard.cardShape).polygon
                }
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.weight(2f))
                    Box(Modifier.fillMaxWidth(0.9f), contentAlignment = Alignment.Center) {
                        ImageAreaCard(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .aspectRatio(1f),
                            targetShape = shape,
                            imageColor = activeCard.composeColor,
                            selectImage = activeCard.cardImage,
                            onImageClick = null,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    val cardTitleStyle = LocalTextStyle.current
                    val cardTitleHeight = with(LocalDensity.current) {
                        cardTitleStyle.lineHeight.toDp() * 2
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(cardTitleHeight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = activeCard.cardText,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            style = cardTitleStyle,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                }
            } else {
                // 背面：翻转180度修正镜像，展示备注文字、可选图片与保存按钮
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (!isPreview) {
                                rotationY = 180f
                            }
                            alpha = backContentAlpha
                        }
                        .padding(14.dp)
                ) {
                    if (expand > 0.2f) {
                        CardBackEditContent(
                            cardTitle = activeCard.cardText,
                            autoShowKeyboard = autoShowKeyboard,
                            noteTextFieldValue = noteTextFieldValue,
                            onNoteTextFieldValueChange = { noteTextFieldValue = it },
                            focusRequester = focusRequester,
                            onFocusChanged = { isTextFieldFocused = it },
                            onDone = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            },
                            noteImageBitmap = noteImageBitmap,
                            onPickImageClick = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                photoPickerLauncher?.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onRemoveImageClick = { noteImage = "" },
                            onSaveButtonPositioned = { saveButtonBounds = it },
                            onSaveClick = {
                                triggerClose(true)
                            },
                            cardColor = cardColor
                        )
                    }
                }
            }
        }

        if (inputFinished) {
            val buttonHeightPx = with(density) { 48.dp.toPx() }
            val outerPadPx = with(density) { 14.dp.toPx() }
            val fallbackButtonBounds = Rect(
                left = overlayLeft + targetLeftPx + outerPadPx,
                top = overlayTop + targetTopPx + targetHeightPx - outerPadPx - buttonHeightPx,
                right = overlayLeft + targetLeftPx + targetWidthPx - outerPadPx,
                bottom = overlayTop + targetTopPx + targetHeightPx - outerPadPx,
            )
            OnboardingBubble(
                visible = true,
                text = stringResource(R.string.hint_note_tap_complete),
                targetBounds = if (saveButtonBounds.width > 0f) saveButtonBounds else fallbackButtonBounds,
                containerBounds = if (overlayBounds.width > 0f) overlayBounds else containerBounds,
                showArrow = true,
                preferAbove = true
            )
        }
    }
}

@Composable
internal fun CardBackEditContent(
    cardTitle: String,
    autoShowKeyboard: Boolean,
    noteTextFieldValue: TextFieldValue,
    onNoteTextFieldValueChange: (TextFieldValue) -> Unit,
    focusRequester: FocusRequester,
    onFocusChanged: (Boolean) -> Unit,
    onDone: () -> Unit,
    noteImageBitmap: ImageBitmap?,
    onPickImageClick: () -> Unit,
    onRemoveImageClick: () -> Unit,
    onSaveButtonPositioned: (Rect) -> Unit,
    onSaveClick: () -> Unit,
    cardColor: Color = MaterialTheme.colorScheme.primary,
    header: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        NoteAndImageSection(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            cardTitle = cardTitle,
            header = header,
            autoShowKeyboard = autoShowKeyboard,
            noteTextFieldValue = noteTextFieldValue,
            onNoteTextFieldValueChange = onNoteTextFieldValueChange,
            focusRequester = focusRequester,
            onFocusChanged = onFocusChanged,
            onDone = onDone,
            noteImageBitmap = noteImageBitmap,
            onPickImageClick = onPickImageClick,
            onRemoveImageClick = onRemoveImageClick
        )

        SaveBackButton(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { onSaveButtonPositioned(it.boundsInRoot()) },
            onSaveClick = onSaveClick,
            buttonColor = cardColor
        )
    }
}

@Composable
private fun NoteAndImageSection(
    modifier: Modifier = Modifier,
    cardTitle: String,
    autoShowKeyboard: Boolean,
    noteTextFieldValue: TextFieldValue,
    onNoteTextFieldValueChange: (TextFieldValue) -> Unit,
    focusRequester: FocusRequester,
    onFocusChanged: (Boolean) -> Unit,
    onDone: () -> Unit,
    noteImageBitmap: ImageBitmap?,
    onPickImageClick: () -> Unit,
    onRemoveImageClick: () -> Unit,
    header: (@Composable () -> Unit)? = null,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val isPreview = LocalInspectionMode.current

    LaunchedEffect(autoShowKeyboard) {
        if (!autoShowKeyboard || isPreview) return@LaunchedEffect
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (header != null) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                header()
            }
        } else {
            Text(
                text = cardTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.inverseSurface,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 备注文字输入区
                BasicTextField(
                    value = noteTextFieldValue,
                    onValueChange = onNoteTextFieldValueChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .onFocusChanged { onFocusChanged(it.isFocused) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { onDone() }
                    ),
                    decorationBox = { innerTextField ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (noteTextFieldValue.text.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.card_note_placeholder),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                                    )
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                // 可选的一张图片区域
                if (noteImageBitmap != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(onClick = onPickImageClick)
                    ) {
                        Image(
                            bitmap = noteImageBitmap,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f))
                                .clickable(onClick = onRemoveImageClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.remove_24px),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = Color.White
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                shape = MaterialTheme.shapes.medium
                            )
                            .clickable(onClick = onPickImageClick)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.landscape_2_24px),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.card_note_add_image),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SaveBackButton(
    modifier: Modifier = Modifier,
    onSaveClick: () -> Unit,
    buttonColor: Color = MaterialTheme.colorScheme.inverseSurface
) {
    ButtonPrimary(
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = MaterialTheme.colorScheme.surface
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        onClick = onSaveClick
    ) {
        Text(
            text = stringResource(R.string.picker_complete),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            painter = painterResource(R.drawable.check_24px),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.surface
        )
    }
}

internal suspend fun copyNoteImageToInternalStorage(
    context: Context,
    sourceUri: Uri,
    cardId: Long,
    recordDate: LocalDate
): String? = withContext(Dispatchers.IO) {
    runCatching {
        val dir = File(context.filesDir, "note_images").apply { mkdirs() }
        val safeDate = recordDate.toString().replace("[^a-zA-Z0-9_-]".toRegex(), "_")
        val destFile = File(dir, "note_${cardId}_${safeDate}_${System.currentTimeMillis()}.jpg")

        val boundsOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            BitmapFactory.decodeStream(input, null, boundsOptions)
        }

        val maxDim = max(boundsOptions.outWidth, boundsOptions.outHeight)
        var sampleSize = 1
        while (maxDim / sampleSize > 1280) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
        }
        val rawBitmap = context.contentResolver.openInputStream(sourceUri)?.use { input ->
            BitmapFactory.decodeStream(input, null, decodeOptions)
        } ?: return@withContext null

        val mimeType = (boundsOptions.outMimeType ?: context.contentResolver.getType(sourceUri) ?: "").lowercase()
        val isHeifOrAvif = mimeType.contains("heif") || mimeType.contains("heic") || mimeType.contains("avif")
        val orientation = readImageOrientation(context, sourceUri)
        val finalBitmap = applyExifOrientation(rawBitmap, orientation, isHeifOrAvif)

        FileOutputStream(destFile).use { out ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
        }
        if (finalBitmap !== rawBitmap) {
            rawBitmap.recycle()
        }
        destFile.absolutePath
    }.getOrNull()
}

private fun readImageOrientation(context: Context, sourceUri: Uri): Int {
    val fdOrientation = runCatching {
        context.contentResolver.openFileDescriptor(sourceUri, "r")?.use { pfd ->
            ExifInterface(pfd.fileDescriptor).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_UNDEFINED
            )
        } ?: ExifInterface.ORIENTATION_UNDEFINED
    }.getOrDefault(ExifInterface.ORIENTATION_UNDEFINED)

    if (fdOrientation != ExifInterface.ORIENTATION_UNDEFINED &&
        fdOrientation != ExifInterface.ORIENTATION_NORMAL
    ) {
        return fdOrientation
    }

    val streamOrientation = runCatching {
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            ExifInterface(input).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_UNDEFINED
            )
        } ?: ExifInterface.ORIENTATION_UNDEFINED
    }.getOrDefault(ExifInterface.ORIENTATION_UNDEFINED)

    if (streamOrientation != ExifInterface.ORIENTATION_UNDEFINED &&
        streamOrientation != ExifInterface.ORIENTATION_NORMAL
    ) {
        return streamOrientation
    }

    val mediaStoreDegrees = runCatching {
        context.contentResolver.query(
            sourceUri,
            arrayOf(MediaStore.Images.ImageColumns.ORIENTATION),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(MediaStore.Images.ImageColumns.ORIENTATION)
                if (index >= 0 && !cursor.isNull(index)) cursor.getInt(index) else 0
            } else {
                0
            }
        } ?: 0
    }.getOrDefault(0)

    return when ((mediaStoreDegrees % 360 + 360) % 360) {
        90 -> ExifInterface.ORIENTATION_ROTATE_90
        180 -> ExifInterface.ORIENTATION_ROTATE_180
        270 -> ExifInterface.ORIENTATION_ROTATE_270
        else -> ExifInterface.ORIENTATION_NORMAL
    }
}

private fun applyExifOrientation(
    bitmap: Bitmap,
    orientation: Int,
    isHeifOrAvif: Boolean
): Bitmap {
    if (isHeifOrAvif) {
        val isQuarterTurn = orientation == ExifInterface.ORIENTATION_ROTATE_90 ||
            orientation == ExifInterface.ORIENTATION_ROTATE_270 ||
            orientation == ExifInterface.ORIENTATION_TRANSPOSE ||
            orientation == ExifInterface.ORIENTATION_TRANSVERSE
        // Android 的 HeifDecoder 默认已在解码阶段应用了 irot 旋转；若解码后已是竖图则无需二次旋转
        if (!isQuarterTurn || bitmap.height >= bitmap.width) {
            return bitmap
        }
    }

    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
            matrix.setRotate(180f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.setRotate(90f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.setRotate(-90f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
        else -> return bitmap
    }

    return runCatching {
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }.getOrDefault(bitmap)
}

@Composable
private fun rememberNotePhotoPicker(
    enabled: Boolean,
    onResult: (Uri?) -> Unit,
): ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?>? {
    if (!enabled) return null
    return rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = onResult,
    )
}

private val PreviewRecordDate: LocalDate = LocalDate.of(2026, 11, 6)

private fun previewNoteCard(noteText: String) = RoutineCardWithLog(
    cardId = 1L,
    cardText = "晨间拉伸",
    cardColor = 0xFF6B8F71,
    cardShape = "Heart",
    isCompleted = true,
    noteText = noteText,
)

@Composable
private fun CardBackNoteOverlayPreviewFrame(
    noteText: String,
    showCompleteHint: Boolean = false,
) {
    AppTheme {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val bounds = with(LocalDensity.current) {
                Rect(0f, 0f, maxWidth.toPx(), maxHeight.toPx())
            }
            CardBackNoteOverlay(
                activeCard = previewNoteCard(noteText),
                recordDate = PreviewRecordDate,
                originBounds = Rect.Zero,
                containerBounds = bounds,
                showCompleteHint = showCompleteHint,
                onDismiss = {},
            )
        }
    }
}

@Preview(name = "备注为空", showBackground = true, widthDp = 390, heightDp = 780)
@Composable
private fun CardBackNoteOverlayEmptyPreview() {
    CardBackNoteOverlayPreviewFrame(noteText = "")
}

@Preview(name = "已填写并提示完成", showBackground = true, widthDp = 390, heightDp = 780)
@Composable
private fun CardBackNoteOverlayFilledPreview() {
    CardBackNoteOverlayPreviewFrame(
        noteText = "今天练了 20 分钟，肩颈舒服多了。",
        showCompleteHint = true,
    )
}

@Preview(name = "横屏", showBackground = true, widthDp = 840, heightDp = 400)
@Composable
private fun CardBackNoteOverlayLandscapePreview() {
    CardBackNoteOverlayPreviewFrame(noteText = "散步 30 分钟")
}
