package com.junko.junkodaily.feature.setting

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.junko.junkodaily.core.designsystem.Container
import com.junko.junkodaily.core.designsystem.ContainerLowest
import com.junko.junkodaily.core.designsystem.OnSurface
import com.junko.junkodaily.core.designsystem.R
import com.junko.junkodaily.core.designsystem.components.AppBarTitle
import com.junko.junkodaily.core.designsystem.components.ButtonPrimary
import com.junko.junkodaily.core.designsystem.components.FloatingActionButtonPrimary
import com.junko.junkodaily.core.designsystem.icons.AppIcons
import com.junko.junkodaily.core.designsystem.isPhoneLandscape
import com.junko.junkodaily.core.designsystem.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@Composable
fun SettingViewModelScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingViewModel,
    goBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingScreen(
        modifier = modifier,
        uiState = uiState,
        goBack = goBack,
        onExportData = viewModel::exportData,
        onImportData = { json ->
            viewModel.handleIntent(SettingContract.Intent.ImportData(json))
        },
        onDynamicColorChange = viewModel::setDynamicColor,
        onSingleEventOptionChange = viewModel::setSingleEventOption,
        onSoundEffectsDisabledChange = viewModel::setSoundEffectsDisabled,
        onVibrationDisabledChange = viewModel::setVibrationDisabled,
        onNoteImageDefaultExpandedChange = viewModel::setNoteImageDefaultExpanded,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingScreen(
    modifier: Modifier = Modifier,
    uiState: SettingContract.UiState = SettingContract.UiState(),
    goBack: () -> Unit = {},
    onExportData: suspend () -> String = { "" },
    onImportData: suspend (String) -> Unit = {},
    onDynamicColorChange: (Boolean) -> Unit = {},
    onSingleEventOptionChange: (Boolean) -> Unit = {},
    onSoundEffectsDisabledChange: (Boolean) -> Unit = {},
    onVibrationDisabledChange: (Boolean) -> Unit = {},
    onNoteImageDefaultExpandedChange: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val isLandscape = adaptiveInfo.isPhoneLandscape()
    var showBackButton by remember { mutableStateOf(false) }

    val versionName = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "1.0"
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onExportData()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                            outputStream.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Cannot open output stream")
                    }
                }.onSuccess {
                    Toast.makeText(
                        context,
                        resources.getString(R.string.export_data_success),
                        Toast.LENGTH_SHORT
                    ).show()
                }.onFailure { e ->
                    val errMsg = e.localizedMessage ?: resources.getString(R.string.unknown_error)
                    Toast.makeText(
                        context,
                        resources.getString(R.string.export_data_failed, errMsg),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.use { inputStream ->
                            inputStream.bufferedReader(Charsets.UTF_8).readText()
                        } ?: error("Cannot open input stream")
                    }
                    onImportData(json)
                }.onSuccess {
                    Toast.makeText(
                        context,
                        resources.getString(R.string.import_data_success),
                        Toast.LENGTH_SHORT
                    ).show()
                }.onFailure {
                    Toast.makeText(
                        context,
                        resources.getString(R.string.import_data_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        showBackButton = true
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Container),
        containerColor = Container,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    AppBarTitle(title = stringResource(R.string.settings_title))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Container
                )
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showBackButton,
                enter = scaleIn(
                    initialScale = 0f,
                    animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                ) + fadeIn(
                    animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                    initialAlpha = 0.5f
                ),
                exit = scaleOut(
                    targetScale = 0f,
                    animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                ) + fadeOut(
                    animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                    targetAlpha = 0f
                )
            ) {
                FloatingActionButtonPrimary(
                    modifier = Modifier
                        .windowInsetsPadding(
                            WindowInsets.displayCutout.only(WindowInsetsSides.End)
                        )
                        .navigationBarsPadding(),
                    onClick = goBack,
                    shape = CircleShape
                ) {
                    Icon(
                        painter = painterResource(AppIcons.back),
                        contentDescription = null,
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(if (isLandscape) 360.dp else 300.dp)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SettingSwitchOption(
                    title = stringResource(R.string.setting_dynamic_color_title),
                    description = stringResource(R.string.setting_dynamic_color_description),
                    checked = uiState.dynamicColorEnabled,
                    onCheckedChange = onDynamicColorChange,
                    enabled = !uiState.isProcessing
                )

                Spacer(modifier = Modifier.height(20.dp))

                SettingSwitchOption(
                    title = stringResource(R.string.setting_single_event_title),
                    description = stringResource(R.string.setting_single_event_description),
                    checked = uiState.singleEventOptionEnabled,
                    onCheckedChange = onSingleEventOptionChange,
                    enabled = !uiState.isProcessing
                )

                Spacer(modifier = Modifier.height(20.dp))

                SettingSwitchOption(
                    title = stringResource(R.string.setting_mute_sound_title),
                    description = stringResource(R.string.setting_mute_sound_description),
                    checked = uiState.soundEffectsDisabled,
                    onCheckedChange = onSoundEffectsDisabledChange,
                    enabled = !uiState.isProcessing
                )

                Spacer(modifier = Modifier.height(20.dp))

                SettingSwitchOption(
                    title = stringResource(R.string.setting_disable_vibration_title),
                    description = stringResource(R.string.setting_disable_vibration_description),
                    checked = uiState.vibrationDisabled,
                    onCheckedChange = onVibrationDisabledChange,
                    enabled = !uiState.isProcessing
                )

                Spacer(modifier = Modifier.height(20.dp))

                SettingSwitchOption(
                    title = stringResource(R.string.setting_image_default_expanded_title),
                    description = stringResource(R.string.setting_image_default_expanded_description),
                    checked = uiState.noteImageDefaultExpanded,
                    onCheckedChange = onNoteImageDefaultExpandedChange,
                    enabled = !uiState.isProcessing
                )

                Spacer(modifier = Modifier.height(20.dp))

                ButtonPrimary(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    isEnabled = !uiState.isProcessing,
                    onClick = {
                        val fileName = "junko_daily_backup_${LocalDate.now()}.json"
                        exportLauncher.launch(fileName)
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(AppIcons.export),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.export_routine_data),
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ButtonPrimary(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    isEnabled = !uiState.isProcessing,
                    onClick = {
                        importLauncher.launch(arrayOf("application/json", "*/*"))
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(AppIcons.import),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.import_routine_data),
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.app_version_format, versionName),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = OnSurface.copy(alpha = 0.6f)
                    )
                )
            }
        }
    }
}

@Composable
private fun SettingSwitchOption(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = OnSurface
            )
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.labelSmall.copy(
                color = OnSurface.copy(alpha = 0.6f)
            )
        )
    }
}

@Preview
@Composable
private fun SettingScreenPreview() {
    AppTheme {
        SettingScreen()
    }
}
