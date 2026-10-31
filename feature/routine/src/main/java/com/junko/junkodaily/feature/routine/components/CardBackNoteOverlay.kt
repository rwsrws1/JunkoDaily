package com.junko.junkodaily.feature.routine.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.junko.junkodaily.core.designsystem.components.ButtonPrimary
import com.junko.junkodaily.core.designsystem.components.ImageAreaCard
import com.junko.junkodaily.core.designsystem.isPhoneLandscape
import com.junko.junkodaily.core.designsystem.property.PresetShape
import com.junko.junkodaily.core.designsystem.toCompositeOverSurface
import com.junko.junkodaily.core.model.RoutineCardWithLog
import com.junko.junkodaily.feature.routine.LocalHandler
import com.junko.junkodaily.feature.routine.R
import com.junko.junkodaily.feature.routine.RoutineContract
import com.junko.junkodaily.feature.routine.composeColor
import kotlinx.coroutines.Dispatchers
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
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val isLandscape = adaptiveInfo.isPhoneLandscape()

    var isClosing by remember(activeCard.cardId, recordDate) { mutableStateOf(false) }

    var noteText by rememberSaveable(activeCard.cardId, recordDate.toString()) {
        mutableStateOf(activeCard.noteText)
    }
    var noteImage by rememberSaveable(activeCard.cardId, recordDate.toString()) {
        mutableStateOf(activeCard.noteImage)
    }
    var checkInCount by rememberSaveable(activeCard.cardId, recordDate.toString()) {
        mutableIntStateOf(activeCard.checkInCount.coerceAtLeast(1))
    }

    val sinkProgress = remember(activeCard.cardId, recordDate) { Animatable(0f) }
    val flipProgress = remember(activeCard.cardId, recordDate) { Animatable(0f) }
    val expandProgress = remember(activeCard.cardId, recordDate) { Animatable(0f) }

    LaunchedEffect(activeCard.cardId, recordDate) {
        sinkProgress.snapTo(0f)
        flipProgress.snapTo(0f)
        expandProgress.snapTo(0f)
        // 1. 卡片先略微下沉
        sinkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
        )
        // 2. 翻转到背面
        flipProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)
        )
        // 3. 放大到屏幕中间像一个弹窗那样
        expandProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
        )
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
                        noteText = noteText.trim(),
                        noteImage = noteImage,
                        checkInCount = checkInCount.coerceAtLeast(1)
                    )
                )
            }
            scope.launch {
                expandProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                )
                flipProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                )
                sinkProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                )
                onDismiss()
            }
        }
    }

    BackHandler {
        triggerClose(false)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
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

    val targetDialogWidthDp = if (isLandscape) 560.dp else 300.dp
    val targetDialogHeightDp = if (isLandscape) 310.dp else 480.dp

    val targetWidthPx = with(density) { targetDialogWidthDp.toPx() }
    val targetHeightPx = with(density) { targetDialogHeightDp.toPx() }

    val containerWidthPx = if (containerBounds.width > 0f) containerBounds.width else targetWidthPx * 1.2f
    val containerHeightPx = if (containerBounds.height > 0f) containerBounds.height else targetHeightPx * 1.2f

    val hasValidOrigin = originBounds != Rect.Zero && containerBounds != Rect.Zero
    val startWidthPx = if (hasValidOrigin) originBounds.width else with(density) { 100.dp.toPx() }
    val startHeightPx = if (hasValidOrigin) originBounds.height else with(density) { 150.dp.toPx() }
    val startLeftPx = if (hasValidOrigin) {
        originBounds.left - containerBounds.left
    } else {
        (containerWidthPx - startWidthPx) / 2f
    }
    val startTopPx = if (hasValidOrigin) {
        originBounds.top - containerBounds.top
    } else {
        (containerHeightPx - startHeightPx) / 2f
    }

    val targetLeftPx = (containerWidthPx - targetWidthPx) / 2f
    val targetTopPx = (containerHeightPx - targetHeightPx) / 2f

    val expand = expandProgress.value
    val sink = sinkProgress.value * (1f - expand)
    val sinkScale = lerp(1f, 0.90f, sink)
    val sinkOffsetYPx = with(density) { 6.dp.toPx() } * sink

    val currentWidthPx = lerp(startWidthPx, targetWidthPx, expand)
    val currentHeightPx = lerp(startHeightPx, targetHeightPx, expand)
    val currentLeftPx = lerp(startLeftPx, targetLeftPx, expand)
    val currentTopPx = lerp(startTopPx, targetTopPx, expand) + sinkOffsetYPx

    val currentWidthDp = with(density) { currentWidthPx.toDp() }
    val currentHeightDp = with(density) { currentHeightPx.toDp() }
    val cornerRadiusDp = with(density) {
        lerp(16.dp.toPx(), 28.dp.toPx(), expand).toDp()
    }
    val rotationYDeg = flipProgress.value * 180f
    val isShowingBack = rotationYDeg > 90f
    val backContentAlpha = ((expand - 0.2f) / 0.8f).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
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
                    scaleX = sinkScale
                    scaleY = sinkScale
                    rotationY = rotationYDeg
                    cameraDistance = 16f * this.density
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
            color = activeCard.composeColor.toCompositeOverSurface(),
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
                    Text(
                        text = activeCard.cardText,
                        modifier = Modifier.fillMaxWidth(0.9f),
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )
                    Spacer(Modifier.weight(1f))
                }
            } else {
                // 背面：翻转180度修正镜像，展示备注文字、可选图片、打卡次数与保存按钮
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationY = 180f
                            alpha = backContentAlpha
                        }
                        .padding(14.dp)
                ) {
                    if (expand > 0.2f) {
                        CardBackEditContent(
                            cardTitle = activeCard.cardText,
                            isLandscape = isLandscape,
                            noteText = noteText,
                            onNoteTextChange = { noteText = it },
                            noteImageBitmap = noteImageBitmap,
                            onPickImageClick = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onRemoveImageClick = { noteImage = "" },
                            checkInCount = checkInCount,
                            onDecrementCount = {
                                if (checkInCount > 1) checkInCount--
                            },
                            onIncrementCount = {
                                checkInCount++
                            },
                            onSaveClick = {
                                triggerClose(true)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CardBackEditContent(
    cardTitle: String,
    isLandscape: Boolean,
    noteText: String,
    onNoteTextChange: (String) -> Unit,
    noteImageBitmap: ImageBitmap?,
    onPickImageClick: () -> Unit,
    onRemoveImageClick: () -> Unit,
    checkInCount: Int,
    onDecrementCount: () -> Unit,
    onIncrementCount: () -> Unit,
    onSaveClick: () -> Unit
) {
    if (isLandscape) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NoteAndImageSection(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight(),
                cardTitle = cardTitle,
                noteText = noteText,
                onNoteTextChange = onNoteTextChange,
                noteImageBitmap = noteImageBitmap,
                onPickImageClick = onPickImageClick,
                onRemoveImageClick = onRemoveImageClick
            )
            Column(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(4.dp))
                CheckInCountSection(
                    checkInCount = checkInCount,
                    onDecrementCount = onDecrementCount,
                    onIncrementCount = onIncrementCount
                )
                SaveBackButton(
                    modifier = Modifier.fillMaxWidth(),
                    onSaveClick = onSaveClick
                )
            }
        }
    } else {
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
                noteText = noteText,
                onNoteTextChange = onNoteTextChange,
                noteImageBitmap = noteImageBitmap,
                onPickImageClick = onPickImageClick,
                onRemoveImageClick = onRemoveImageClick
            )

            CheckInCountSection(
                checkInCount = checkInCount,
                onDecrementCount = onDecrementCount,
                onIncrementCount = onIncrementCount
            )

            SaveBackButton(
                modifier = Modifier.fillMaxWidth(),
                onSaveClick = onSaveClick
            )
        }
    }
}

@Composable
private fun NoteAndImageSection(
    modifier: Modifier = Modifier,
    cardTitle: String,
    noteText: String,
    onNoteTextChange: (String) -> Unit,
    noteImageBitmap: ImageBitmap?,
    onPickImageClick: () -> Unit,
    onRemoveImageClick: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = cardTitle,
            style = MaterialTheme.typography.titleMedium.copy(
                color = MaterialTheme.colorScheme.inverseSurface,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
                    value = noteText,
                    onValueChange = onNoteTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    decorationBox = { innerTextField ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (noteText.isEmpty()) {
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
                                painter = painterResource(R.drawable.close_24px),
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
private fun CheckInCountSection(
    checkInCount: Int,
    onDecrementCount: () -> Unit,
    onIncrementCount: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.inverseSurface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.card_check_in_count),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                )
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ButtonPrimary(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    isPressOnClick = true,
                    isEnabled = checkInCount > 1,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.inverseSurface,
                        disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
                        disabledContentColor = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.4f)
                    ),
                    contentPadding = PaddingValues(0.dp),
                    onClick = onDecrementCount
                ) {
                    Icon(
                        painter = painterResource(R.drawable.remove_24px),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "$checkInCount",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = MaterialTheme.colorScheme.surface,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.width(64.dp),
                    textAlign = TextAlign.Center
                )

                ButtonPrimary(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    isPressOnClick = true,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.inverseSurface
                    ),
                    contentPadding = PaddingValues(0.dp),
                    onClick = onIncrementCount
                ) {
                    Icon(
                        painter = painterResource(R.drawable.add_24px),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SaveBackButton(
    modifier: Modifier = Modifier,
    onSaveClick: () -> Unit
) {
    ButtonPrimary(
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.inverseSurface,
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

private suspend fun copyNoteImageToInternalStorage(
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
        val bitmap = context.contentResolver.openInputStream(sourceUri)?.use { input ->
            BitmapFactory.decodeStream(input, null, decodeOptions)
        } ?: return@withContext null

        FileOutputStream(destFile).use { out ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 82, out)
        }
        destFile.absolutePath
    }.getOrNull()
}
