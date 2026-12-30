package io.github.denis201git.tgspyglass.ui.screens

import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.denis201git.tgspyglass.data.AppNoticeManager
import io.github.denis201git.tgspyglass.data.ChannelRepository
import io.github.denis201git.tgspyglass.data.CustomFontManager
import io.github.denis201git.tgspyglass.data.FolderRepository
import io.github.denis201git.tgspyglass.data.allFolderOrderFromTabs
import io.github.denis201git.tgspyglass.data.buildFolderTabOrder
import io.github.denis201git.tgspyglass.data.folderIdsFromTabs
import io.github.denis201git.tgspyglass.data.moveFolderTabOrder
import io.github.denis201git.tgspyglass.data.preferences.MessageStyle
import io.github.denis201git.tgspyglass.model.Folder
import io.github.denis201git.tgspyglass.ui.components.AppIcons
import io.github.denis201git.tgspyglass.ui.components.ChannelOrderSheet
import io.github.denis201git.tgspyglass.ui.components.FolderContentsSheet
import io.github.denis201git.tgspyglass.ui.components.FolderNameDialog
import io.github.denis201git.tgspyglass.ui.localization.AppStrings
import io.github.denis201git.tgspyglass.ui.localization.LocalStrings
import io.github.denis201git.tgspyglass.ui.theme.AccentPalette
import io.github.denis201git.tgspyglass.ui.theme.AppFont
import io.github.denis201git.tgspyglass.ui.theme.AppTheme
import io.github.denis201git.tgspyglass.ui.theme.DividerShape
import io.github.denis201git.tgspyglass.ui.theme.TextAlignmentOption
import io.github.denis201git.tgspyglass.ui.theme.TextContrast
import io.github.denis201git.tgspyglass.ui.theme.TimeFormat
import io.github.denis201git.tgspyglass.ui.theme.fontFamilyFor
import io.github.denis201git.tgspyglass.ui.theme.fontFamilyForFile
import io.github.denis201git.tgspyglass.ui.theme.isDarkAppTheme
import io.github.denis201git.tgspyglass.ui.theme.isGruvboxTheme
import io.github.denis201git.tgspyglass.ui.theme.isSolarizedTheme
import io.github.denis201git.tgspyglass.ui.theme.previewAccentColor
import io.github.denis201git.tgspyglass.utils.AppInfo
import io.github.denis201git.tgspyglass.viewmodel.LanguageViewModel
import io.github.denis201git.tgspyglass.viewmodel.MediaSettingsViewModel
import io.github.denis201git.tgspyglass.viewmodel.MessageStyleViewModel
import io.github.denis201git.tgspyglass.viewmodel.ThemeViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val FONT_SAMPLE_LATIN = "the quick brown fox jumps over the …"
private const val FONT_SAMPLE_JAPANESE = "いろはにほへと ちりぬるを"
private const val FONT_SAMPLE_CYRILLIC = "Съешь же ещё этих мягких французских булок через ・"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    themeViewModel: ThemeViewModel = viewModel(),
    languageViewModel: LanguageViewModel = viewModel(),
    mediaSettingsViewModel: MediaSettingsViewModel = viewModel(),
    messageStyleViewModel: MessageStyleViewModel = viewModel(),
) {
    val currentTheme by themeViewModel.theme.collectAsState()
    val currentAccent by themeViewModel.accent.collectAsState()
    val currentFont by themeViewModel.font.collectAsState()
    val customFonts by themeViewModel.customFonts.collectAsState()
    val selectedCustomFontId by themeViewModel.selectedCustomFontId.collectAsState()
    val currentContrast by themeViewModel.textContrast.collectAsState()
    val channelCardBackground by themeViewModel.channelCardBackground.collectAsState()
    val channelDividers by themeViewModel.channelDividers.collectAsState()
    val messageDividers by themeViewModel.messageDividers.collectAsState()
    val dividerOpacity by themeViewModel.dividerOpacity.collectAsState()
    val dividerWidth by themeViewModel.dividerWidth.collectAsState()
    val dividerShape by themeViewModel.dividerShape.collectAsState()
    val textAlignment by themeViewModel.textAlignment.collectAsState()
    val timeFormat by themeViewModel.timeFormat.collectAsState()
    val compactChannelCards by themeViewModel.compactChannelCards.collectAsState()
    val showChannelAvatars by themeViewModel.showChannelAvatars.collectAsState()
    val fontScalePercent by themeViewModel.fontScalePercent.collectAsState()
    val allFolderOrder by themeViewModel.allFolderOrder.collectAsState()
    val currentLanguage by languageViewModel.language.collectAsState()
    val currentMediaSettings by mediaSettingsViewModel.settings.collectAsState()
    val currentMessageStyle by messageStyleViewModel.style.collectAsState()
    val folders by remember {
        FolderRepository.observeFolders()
    }.collectAsState(initial = emptyList())
    val allChannels by remember {
        ChannelRepository.observeChannels()
    }.collectAsState(initial = emptyList())
    val strings = LocalStrings.current
    val systemDark = isSystemInDarkTheme()
    val context = LocalContext.current

    val selectedCustomFont = customFonts.firstOrNull {
        it.id == selectedCustomFontId
    }

    var showThemeDialog by remember { mutableStateOf(false) }
    var showAccentDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showFontSizeDialog by remember { mutableStateOf(false) }
    var showContrastDialog by remember { mutableStateOf(false) }
    var showDividerStyleDialog by remember { mutableStateOf(false) }
    var showTextAlignmentDialog by remember { mutableStateOf(false) }
    var showTimeFormatDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showMediaDialog by remember { mutableStateOf(false) }
    var showMessagesStyleDialog by remember { mutableStateOf(false) }
    var showFoldersDialog by remember { mutableStateOf(false) }
    var folderContentsTarget by remember { mutableStateOf<Folder?>(null) }
    var showChannelOrderDialog by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var renamingFolder by remember { mutableStateOf<Folder?>(null) }
    var folderToDelete by remember { mutableStateOf<Folder?>(null) }
    val scope = rememberCoroutineScope()

    fun moveFolderTab(index: Int, moveUp: Boolean) {
        val tabs = buildFolderTabOrder(folders, allFolderOrder)
        val moved = moveFolderTabOrder(tabs, index, moveUp)
        if (moved == tabs) return
        val newAllOrder = allFolderOrderFromTabs(moved)
        val folderIds = folderIdsFromTabs(moved)
        scope.launch {
            FolderRepository.updateFolderOrder(folderIds)
            themeViewModel.setAllFolderOrder(newAllOrder)
        }
    }

    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            themeViewModel.importCustomFont(uri) { imported ->
                AppNoticeManager.show(
                    if (imported) strings.fontImported else strings.fontImportFailed
                )
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                TopAppBar(
                    title = {
                        Text(
                            text = strings.settings,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = AppIcons.ArrowBack(),
                                contentDescription = strings.back
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        // Transparent container avoids Material3's internal
                        // container color animation; this Box paints the
                        // animated scheme background in sync with the content.
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                        actionIconContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                SettingsNavigationRow(
                    headline = strings.appearance,
                    supporting = themeLabel(currentTheme, strings),
                    icon = AppIcons.Contrast(),
                    onClick = { showThemeDialog = true }
                )
            }

            item {
                SettingsNavigationRow(
                    headline = strings.accentColor,
                    supporting = accentLabel(currentAccent, strings),
                    icon = AppIcons.Palette(),
                    onClick = { showAccentDialog = true }
                )
            }

            item {
                SettingsNavigationRow(
                    headline = strings.font,
                    supporting = if (currentFont == AppFont.CUSTOM) {
                        selectedCustomFont?.name ?: strings.customFont
                    } else {
                        fontLabel(currentFont, strings)
                    },
                    icon = AppIcons.Font(),
                    onClick = { showFontDialog = true }
                )
            }

            item {
                SettingsNavigationRow(
                    headline = strings.fontSize,
                    supporting = "$fontScalePercent%",
                    icon = AppIcons.FontSize(),
                    onClick = { showFontSizeDialog = true }
                )
            }

            item {
                SettingsNavigationRow(
                    headline = strings.textContrast,
                    supporting = contrastLabel(currentContrast, strings),
                    icon = AppIcons.Palette(),
                    onClick = { showContrastDialog = true }
                )
            }

            item {
                SettingsNavigationRow(
                    headline = strings.textAlignment,
                    supporting = alignmentLabel(textAlignment, strings),
                    icon = AppIcons.AlignText(),
                    onClick = { showTextAlignmentDialog = true }
                )
            }

            item {
                SettingsNavigationRow(
                    headline = strings.timeFormat,
                    supporting = timeFormatLabel(timeFormat, strings),
                    icon = AppIcons.Schedule(),
                    onClick = { showTimeFormatDialog = true }
                )
            }

            item {
                SettingsSwitchRow(
                    headline = strings.channelCardBackground,
                    checked = channelCardBackground,
                    onCheckedChange = themeViewModel::setChannelCardBackground
                )
            }

            item {
                SettingsSwitchRow(
                    headline = strings.channelCompactView,
                    checked = compactChannelCards,
                    onCheckedChange = themeViewModel::setCompactChannelCards
                )
            }

            item {
                SettingsSwitchRow(
                    headline = strings.showChannelAvatars,
                    checked = showChannelAvatars,
                    onCheckedChange = themeViewModel::setShowChannelAvatars
                )
            }

            item {
                SettingsSwitchRow(
                    headline = strings.channelDividers,
                    checked = channelDividers,
                    onCheckedChange = themeViewModel::setChannelDividers
                )
            }

            item {
                SettingsSwitchRow(
                    headline = strings.messageDividers,
                    checked = messageDividers,
                    onCheckedChange = themeViewModel::setMessageDividers
                )
            }

            item {
                SettingsNavigationRow(
                    headline = strings.dividersStyle,
                    supporting = "${dividerShapeLabel(dividerShape, strings)} · ${
                        strings.dividerOpacity.lowercase()
                    } ${dividerOpacity}% · ${strings.dividerWidth.lowercase()} ${dividerWidth}%",
                    icon = AppIcons.Divider(),
                    onClick = { showDividerStyleDialog = true }
                )
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            item {
                SettingsNavigationRow(
                    headline = strings.messagesStyle,
                    supporting = when (currentMessageStyle) {
                        MessageStyle.CLASSIC -> strings.messagesStyleClassic
                        MessageStyle.BORDERLESS -> strings.messagesStyleBorderless
                    },
                    icon = AppIcons.Chat(),
                    onClick = { showMessagesStyleDialog = true }
                )
            }

            item {
                SettingsNavigationRow(
                    headline = strings.folders,
                    supporting = strings.foldersManageHint,
                    icon = AppIcons.Folder(),
                    onClick = { showFoldersDialog = true }
                )
            }

            item {
                SettingsNavigationRow(
                    headline = strings.channelOrder,
                    supporting = strings.channelOrderHint,
                    icon = AppIcons.Reorder(),
                    onClick = { showChannelOrderDialog = true }
                )
            }

            item {
                SettingsNavigationRow(
                    headline = strings.language,
                    supporting = languageLabel(currentLanguage),
                    icon = AppIcons.Language(),
                    onClick = { showLanguageDialog = true }
                )
            }

            item {
                SettingsNavigationRow(
                    headline = strings.downloadMedia,
                    supporting = strings.photosVideosFiles,
                    icon = AppIcons.VideoLibrary(),
                    onClick = { showMediaDialog = true }
                )
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            item {
                ListItem(
                    headlineContent = { Text(strings.appName) },
                    supportingContent = { Text(strings.version + " " + AppInfo.VERSION) },
                    leadingContent = {
                        Icon(
                            imageVector = AppIcons.Settings(),
                            contentDescription = null
                        )
                    }
                )

                ListItem(
                    headlineContent = { Text(strings.github) },
                    supportingContent = { Text(AppInfo.GITHUB_URL) },
                    leadingContent = {
                        Icon(
                            imageVector = AppIcons.Code(),
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, AppInfo.GITHUB_URL.toUri())
                        )
                    }
                )
            }
        }
    }

    if (showThemeDialog) {
        AppSettingsBottomSheet(
            title = strings.chooseTheme,
            onDismiss = { showThemeDialog = false }
        ) {
            AppTheme.entries.forEach { theme ->
                SelectionRow(
                    label = themeLabel(theme, strings),
                    selected = currentTheme == theme,
                    onClick = {
                        themeViewModel.setTheme(theme)
                        showThemeDialog = false
                    }
                )
            }
        }
    }

    if (showAccentDialog) {
        // Only needed for the accent preview swatches; compute it when the
        // sheet opens instead of on every entry to Settings.
        val dynamicPrimary = remember(currentTheme, systemDark) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                !isSolarizedTheme(currentTheme) &&
                !isGruvboxTheme(currentTheme)
            ) {
                val dark = isDarkAppTheme(currentTheme, systemDark)
                if (dark) {
                    dynamicDarkColorScheme(context).primary
                } else {
                    dynamicLightColorScheme(context).primary
                }
            } else {
                null
            }
        }
        AppSettingsBottomSheet(
            title = strings.chooseAccentColor,
            onDismiss = { showAccentDialog = false }
        ) {
            AccentPalette.entries.forEach { accent ->
                ListItem(
                    headlineContent = { Text(accentLabel(accent, strings)) },
                    leadingContent = {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    previewAccentColor(
                                        theme = currentTheme,
                                        accent = accent,
                                        systemDark = systemDark,
                                        dynamicPrimary = dynamicPrimary
                                    )
                                )
                        )
                    },
                    trailingContent = {
                        SelectionIndicator(selected = currentAccent == accent)
                    },
                    modifier = Modifier.noRippleClickable {
                        themeViewModel.setAccent(accent)
                        showAccentDialog = false
                    }
                )
            }
        }
    }

    if (showFontDialog) {
        AppSettingsBottomSheet(
            title = strings.chooseFont,
            onDismiss = { showFontDialog = false }
        ) {
            AppFont.entries
                .filter { it != AppFont.CUSTOM }
                .forEach { font ->
                    FontChoiceRow(
                        name = fontLabel(font, strings),
                        family = fontFamilyFor(font),
                        selected = currentFont == font,
                        onClick = {
                            themeViewModel.setFont(font)
                            showFontDialog = false
                        }
                    )
                }

            customFonts.forEach { entry ->
                FontChoiceRow(
                    name = entry.name,
                    family = fontFamilyForFile(
                        CustomFontManager.fontFile(context, entry.fileName)
                    ),
                    selected = currentFont == AppFont.CUSTOM &&
                        selectedCustomFontId == entry.id,
                    onClick = {
                        themeViewModel.selectCustomFont(entry.id)
                        showFontDialog = false
                    }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            ListItem(
                headlineContent = {
                    Text(
                        text = strings.addCustomFont,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                supportingContent = { Text(strings.customFontHint) },
                modifier = Modifier.noRippleClickable {
                    showFontDialog = false
                    fontPicker.launch(arrayOf("*/*"))
                }
            )
        }
    }

    if (showFontSizeDialog) {
        var fontScale by remember(fontScalePercent) {
            mutableFloatStateOf(fontScalePercent / 100f)
        }
        AppSettingsBottomSheet(
            title = strings.chooseFontSize,
            onDismiss = { showFontSizeDialog = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.fontSize,
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = "${(fontScale * 100).roundToInt()}%")
                }
                Slider(
                    value = fontScale,
                    onValueChange = { fontScale = it },
                    onValueChangeFinished = {
                        themeViewModel.setFontScalePercent(
                            (fontScale * 100).roundToInt()
                        )
                    },
                    valueRange = 0.75f..1.5f
                )
            }
        }
    }

    if (showContrastDialog) {
        AppSettingsBottomSheet(
            title = strings.chooseTextContrast,
            onDismiss = { showContrastDialog = false }
        ) {
            TextContrast.entries.forEach { contrast ->
                SelectionRow(
                    label = contrastLabel(contrast, strings),
                    selected = currentContrast == contrast,
                    onClick = {
                        themeViewModel.setTextContrast(contrast)
                        showContrastDialog = false
                    }
                )
            }
        }
    }

    if (showTextAlignmentDialog) {
        AppSettingsBottomSheet(
            title = strings.chooseTextAlignment,
            onDismiss = { showTextAlignmentDialog = false }
        ) {
            TextAlignmentOption.entries.forEach { option ->
                SelectionRow(
                    label = alignmentLabel(option, strings),
                    selected = textAlignment == option,
                    onClick = {
                        themeViewModel.setTextAlignment(option)
                        showTextAlignmentDialog = false
                    }
                )
            }
        }
    }

    if (showTimeFormatDialog) {
        AppSettingsBottomSheet(
            title = strings.chooseTimeFormat,
            onDismiss = { showTimeFormatDialog = false }
        ) {
            TimeFormat.entries.forEach { format ->
                SelectionRow(
                    label = timeFormatLabel(format, strings),
                    selected = timeFormat == format,
                    onClick = {
                        themeViewModel.setTimeFormat(format)
                        showTimeFormatDialog = false
                    }
                )
            }
        }
    }

    if (showDividerStyleDialog) {
        var opacity by remember(dividerOpacity) {
            mutableFloatStateOf(dividerOpacity / 100f)
        }
        var width by remember(dividerWidth) {
            mutableFloatStateOf(dividerWidth / 100f)
        }

        AppSettingsBottomSheet(
            title = strings.dividersStyle,
            onDismiss = { showDividerStyleDialog = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.dividerOpacity,
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = "${(opacity * 100).roundToInt()}%")
                }
                Slider(
                    value = opacity,
                    onValueChange = { opacity = it },
                    onValueChangeFinished = {
                        themeViewModel.setDividerOpacity(
                            (opacity * 100).roundToInt()
                        )
                    },
                    valueRange = 0.1f..1f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.dividerWidth,
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = "${(width * 100).roundToInt()}%")
                }
                Slider(
                    value = width,
                    onValueChange = { width = it },
                    onValueChangeFinished = {
                        themeViewModel.setDividerWidth(
                            (width * 100).roundToInt()
                        )
                    },
                    valueRange = 0.2f..1f
                )
            }

            Text(
                text = strings.dividerShape,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            DividerShape.entries.forEach { shape ->
                SelectionRow(
                    label = dividerShapeLabel(shape, strings),
                    selected = dividerShape == shape,
                    onClick = { themeViewModel.setDividerShape(shape) }
                )
            }
        }
    }

    if (showLanguageDialog) {
        AppSettingsBottomSheet(
            title = strings.chooseLanguage,
            onDismiss = { showLanguageDialog = false }
        ) {
            listOf(
                "English" to "en",
                "Русский" to "ru",
                "日本語" to "ja"
            ).forEach { (label, code) ->
                SelectionRow(
                    label = label,
                    selected = currentLanguage == code,
                    onClick = {
                        languageViewModel.setLanguage(code)
                        showLanguageDialog = false
                    }
                )
            }
        }
    }

    if (showMessagesStyleDialog) {
        AppSettingsBottomSheet(
            title = strings.chooseMessagesStyle,
            onDismiss = { showMessagesStyleDialog = false }
        ) {
            MessageStyle.entries.forEach { style ->
                SelectionRow(
                    label = when (style) {
                        MessageStyle.CLASSIC -> strings.messagesStyleClassic
                        MessageStyle.BORDERLESS -> strings.messagesStyleBorderless
                    },
                    selected = currentMessageStyle == style,
                    onClick = {
                        messageStyleViewModel.setStyle(style)
                        showMessagesStyleDialog = false
                    }
                )
            }
        }
    }

    if (showMediaDialog) {
        AppSettingsBottomSheet(
            title = strings.downloadMedia,
            onDismiss = { showMediaDialog = false }
        ) {
            SelectionRow(
                label = strings.photos,
                selected = currentMediaSettings.photos,
                onClick = {
                    mediaSettingsViewModel.setPhotos(!currentMediaSettings.photos)
                }
            )
            SelectionRow(
                label = strings.videos,
                selected = currentMediaSettings.videos,
                onClick = {
                    mediaSettingsViewModel.setVideos(!currentMediaSettings.videos)
                }
            )
            SelectionRow(
                label = strings.files,
                selected = currentMediaSettings.files,
                onClick = {
                    mediaSettingsViewModel.setFiles(!currentMediaSettings.files)
                }
            )
        }
    }

    if (showFoldersDialog) {
        AppSettingsBottomSheet(
            title = strings.folders,
            onDismiss = { showFoldersDialog = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showCreateFolderDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = AppIcons.Add(),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.createFolder)
                }

                Text(
                    text = strings.foldersMainHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (folders.isEmpty()) {
                    Text(
                        text = strings.noFolders,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                val tabs = buildFolderTabOrder(folders, allFolderOrder)
                val foldersById = remember(folders) {
                    folders.associateBy { it.id }
                }
                tabs.forEachIndexed { index, folderId ->
                    val isAll = folderId == null
                    val folder = folderId?.let { foldersById[it] }
                    if (!isAll && folder == null) return@forEachIndexed

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isAll) {
                                    strings.allFolders
                                } else {
                                    folder?.name.orEmpty()
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (index == 0) {
                                Text(
                                    text = strings.mainFolder,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (!isAll && folder != null) {
                                TextButton(onClick = { renamingFolder = folder }) {
                                    Text(strings.rename)
                                }
                                IconButton(onClick = { folderToDelete = folder }) {
                                    Icon(
                                        imageVector = AppIcons.Delete(),
                                        contentDescription = strings.delete
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!isAll && folder != null) {
                                OutlinedButton(
                                    onClick = { folderContentsTarget = folder },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = strings.folderContents,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { moveFolderTab(index, true) },
                                enabled = index > 0,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = strings.moveFolderUp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { moveFolderTab(index, false) },
                                enabled = index < tabs.lastIndex,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = strings.moveFolderDown,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (index < tabs.lastIndex) {
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    folderContentsTarget?.let { folder ->
        FolderContentsSheet(
            folder = folder,
            channels = allChannels,
            strings = strings,
            onDismiss = { folderContentsTarget = null },
            onCheckedChange = { channel, checked ->
                scope.launch {
                    ChannelRepository.setChannelFolder(
                        channel.telegramId,
                        if (checked) folder.id else null
                    )
                }
            }
        )
    }

    if (showChannelOrderDialog) {
        ChannelOrderSheet(
            channels = allChannels,
            strings = strings,
            onDismiss = { showChannelOrderDialog = false },
            onReorder = { orderedIds ->
                scope.launch {
                    ChannelRepository.reorderChannels(orderedIds)
                }
            }
        )
    }

    if (showCreateFolderDialog) {
        FolderNameDialog(
            title = strings.createFolder,
            confirmLabel = strings.create,
            onDismiss = { showCreateFolderDialog = false },
            onSubmit = { FolderRepository.createFolder(it) }
        )
    }

    renamingFolder?.let { folder ->
        FolderNameDialog(
            title = strings.renameFolder,
            confirmLabel = strings.save,
            initialName = folder.name,
            onDismiss = { renamingFolder = null },
            onSubmit = { FolderRepository.renameFolder(folder.id, it) }
        )
    }

    folderToDelete?.let { folder ->
        AlertDialog(
            onDismissRequest = { folderToDelete = null },
            title = {
                Text(
                    text = strings.deleteFolderTitle,
                    fontWeight = FontWeight.Bold
                )
            },
            text = { Text(strings.deleteFolderMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val tabs = buildFolderTabOrder(folders, allFolderOrder)
                        val remaining = tabs.filterNot { it == folder.id }
                        val newAllOrder = allFolderOrderFromTabs(remaining)
                        scope.launch {
                            FolderRepository.deleteFolder(folder.id)
                            themeViewModel.setAllFolderOrder(newAllOrder)
                        }
                        folderToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { folderToDelete = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun SettingsNavigationRow(
    headline: String,
    supporting: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(headline) },
        supportingContent = { Text(supporting) },
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null
            )
        },
        modifier = Modifier.clickable(onClick = onClick)
    )
}

@Composable
private fun SettingsSwitchRow(
    headline: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = { Text(headline) },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = null
            )
        },
        modifier = Modifier.noRippleClickable {
            onCheckedChange(!checked)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppSettingsBottomSheet(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        scrimColor = Color.Black.copy(alpha = 0.45f),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            content()
        }
    }
}

@Composable
private fun SelectionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(label) },
        trailingContent = { SelectionIndicator(selected = selected) },
        modifier = Modifier.noRippleClickable(onClick = onClick)
    )
}

@Composable
private fun FontChoiceRow(
    name: String,
    family: FontFamily,
    selected: Boolean,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = {
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = family
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                FontSample(FONT_SAMPLE_LATIN, family)
                FontSample(FONT_SAMPLE_JAPANESE, family)
                FontSample(FONT_SAMPLE_CYRILLIC, family)
            }
        },
        trailingContent = {
            SelectionIndicator(selected = selected)
        },
        modifier = Modifier.noRippleClickable(onClick = onClick)
    )
}

@Composable
private fun FontSample(
    text: String,
    family: FontFamily
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(fontFamily = family),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun SelectionIndicator(selected: Boolean) {
    val selectedColor = MaterialTheme.colorScheme.primary
    val borderColor = if (selected) {
        selectedColor
    } else {
        MaterialTheme.colorScheme.outline
    }

    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (selected) selectedColor else Color.Transparent)
            .border(1.5.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onPrimary)
            )
        }
    }
}

@Composable
private fun Modifier.noRippleClickable(onClick: () -> Unit): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    return clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick
    )
}

private fun themeLabel(theme: AppTheme, strings: AppStrings): String = when (theme) {
    AppTheme.SYSTEM -> strings.systemTheme
    AppTheme.LIGHT -> strings.lightTheme
    AppTheme.DARK -> strings.darkTheme
    AppTheme.AMOLED -> strings.amoledTheme
    AppTheme.SOLARIZED_LIGHT -> strings.solarizedLightTheme
    AppTheme.SOLARIZED_DARK -> strings.solarizedDarkTheme
    AppTheme.GRUVBOX_LIGHT -> strings.gruvboxLightTheme
    AppTheme.GRUVBOX_DARK -> strings.gruvboxDarkTheme
}

private fun accentLabel(accent: AccentPalette, strings: AppStrings): String = when (accent) {
    AccentPalette.SYSTEM -> strings.accentSystem
    AccentPalette.BLUE -> strings.accentBlue
    AccentPalette.TEAL -> strings.accentTeal
    AccentPalette.GREEN -> strings.accentGreen
    AccentPalette.YELLOW -> strings.accentYellow
    AccentPalette.ORANGE -> strings.accentOrange
    AccentPalette.RED -> strings.accentRed
    AccentPalette.MAGENTA -> strings.accentMagenta
    AccentPalette.VIOLET -> strings.accentViolet
    AccentPalette.GRAY -> strings.accentGray
    AccentPalette.WHITE -> strings.accentWhite
}

private fun fontLabel(font: AppFont, strings: AppStrings): String = when (font) {
    AppFont.SYSTEM -> strings.fontSystem
    AppFont.PT_MONO -> strings.fontPtMono
    AppFont.DROID_SANS_MONO -> strings.fontDroidSansMono
    AppFont.INTER -> strings.fontInter
    AppFont.GOOGLE_SANS -> strings.fontGoogleSans
    AppFont.CUSTOM -> strings.customFont
}

private fun contrastLabel(contrast: TextContrast, strings: AppStrings): String = when (contrast) {
    TextContrast.LOW -> strings.contrastLow
    TextContrast.NORMAL -> strings.contrastNormal
    TextContrast.HIGH -> strings.contrastHigh
    TextContrast.MAXIMUM -> strings.contrastMaximum
}

private fun alignmentLabel(
    alignment: TextAlignmentOption,
    strings: AppStrings
): String = when (alignment) {
    TextAlignmentOption.LEFT -> strings.alignLeft
    TextAlignmentOption.RIGHT -> strings.alignRight
    TextAlignmentOption.CENTER -> strings.alignCenter
    TextAlignmentOption.JUSTIFY -> strings.alignJustify
}

private fun timeFormatLabel(
    format: TimeFormat,
    strings: AppStrings
): String = when (format) {
    TimeFormat.HOUR_24 -> strings.timeFormat24
    TimeFormat.HOUR_12 -> strings.timeFormat12
}

private fun dividerShapeLabel(
    shape: DividerShape,
    strings: AppStrings
): String = when (shape) {
    DividerShape.STRAIGHT -> strings.dividerStraight
    DividerShape.WAVY -> strings.dividerWavy
}

private fun languageLabel(code: String): String = when (code) {
    "ru" -> "Русский"
    "ja" -> "日本語"
    else -> "English"
}
