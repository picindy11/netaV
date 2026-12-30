package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppCategory
import com.example.data.AppEntry
import com.example.data.AppLanguage
import com.example.data.CockpitStrings
import com.example.data.LauncherPrefs
import com.example.ui.components.AppTileCard
import com.example.ui.theme.LocalCockpitPalette
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerScreen(
    apps: List<AppEntry>,
    isLoading: Boolean,
    prefs: LauncherPrefs,
    strings: CockpitStrings,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onToggleHomePin: (String) -> Unit,
    onToggleDockPin: (String) -> Unit,
    onSetNavApp: (String) -> Unit,
    onSetMusicApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCockpitPalette.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(AppCategory.ALL) }
    var selectedAppForSheet by remember { mutableStateOf<AppEntry?>(null) }

    val filteredApps by remember(apps, searchQuery, selectedCategory, prefs.homePinnedPackages, prefs.dockPinnedPackages) {
        derivedStateOf {
            apps.filter { app ->
                val matchesQuery = searchQuery.isBlank() ||
                    app.label.contains(searchQuery, ignoreCase = true) ||
                    app.packageName.contains(searchQuery, ignoreCase = true)
                val matchesCategory = when (selectedCategory) {
                    AppCategory.ALL -> true
                    AppCategory.PINNED -> app.packageName in prefs.homePinnedPackages || app.packageName in prefs.dockPinnedPackages
                    AppCategory.DRIVE_MEDIA -> app.category == AppCategory.DRIVE_MEDIA
                    AppCategory.SYSTEM -> app.isSystemApp
                }
                matchesQuery && matchesCategory
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("apps_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.homeTab,
                        tint = palette.textPrimary,
                    )
                }
                Column {
                    Text(
                        text = strings.appsTab,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "${filteredApps.size} / ${apps.size}",
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        color = palette.textMuted,
                    )
                }
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("apps_refresh_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh apps",
                    tint = palette.accent,
                )
            }
        }

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = strings.searchAppsHint,
                    color = palette.textMuted,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = palette.accent,
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = palette.textSecondary,
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.glassCard,
                unfocusedContainerColor = palette.glassCard,
                focusedBorderColor = palette.accent,
                unfocusedBorderColor = palette.border,
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("apps_search_input"),
        )

        Spacer(Modifier.height(10.dp))

        // Category chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppCategory.entries.forEach { category ->
                val selected = selectedCategory == category
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = category },
                    label = {
                        Text(
                            text = if (prefs.language == AppLanguage.TH) category.labelTh else category.labelEn,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = palette.glassCard,
                        labelColor = palette.textSecondary,
                        selectedContainerColor = palette.accentSoft,
                        selectedLabelColor = palette.accent,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = palette.border,
                        selectedBorderColor = palette.accent,
                    ),
                    modifier = Modifier.testTag("apps_filter_${category.name.lowercase()}"),
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = strings.manageShortcutsTip,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        )

        Spacer(Modifier.height(6.dp))

        // Content grid
        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = palette.accent)
                }
            }
            filteredApps.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = null,
                            tint = palette.textMuted,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = strings.noAppsMatch,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textSecondary,
                        )
                    }
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 86.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp, top = 4.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        val badge = when {
                            app.packageName == prefs.preferredNavPackage -> strings.navAssigned
                            app.packageName == prefs.preferredMusicPackage -> strings.musicAssigned
                            app.packageName in prefs.dockPinnedPackages -> strings.dockAssigned
                            app.packageName in prefs.homePinnedPackages -> strings.homeAssigned
                            else -> null
                        }
                        AppTileCard(
                            app = app,
                            badgeText = badge,
                            onClick = { onLaunchApp(app.packageName) },
                            onLongClick = { selectedAppForSheet = app },
                        )
                    }
                }
            }
        }
    }

    // App options modal sheet
    val sheetApp = selectedAppForSheet
    if (sheetApp != null) {
        val isHomePinned = sheetApp.packageName in prefs.homePinnedPackages
        val isDockPinned = sheetApp.packageName in prefs.dockPinnedPackages

        ModalBottomSheet(
            onDismissRequest = { selectedAppForSheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface,
        ) {
            AppActionSheetContent(
                app = sheetApp,
                isHomePinned = isHomePinned,
                isDockPinned = isDockPinned,
                strings = strings,
                onOpen = {
                    selectedAppForSheet = null
                    onLaunchApp(sheetApp.packageName)
                },
                onToggleHomePin = {
                    onToggleHomePin(sheetApp.packageName)
                    selectedAppForSheet = null
                },
                onToggleDockPin = {
                    onToggleDockPin(sheetApp.packageName)
                    selectedAppForSheet = null
                },
                onSetNav = {
                    onSetNavApp(sheetApp.packageName)
                    selectedAppForSheet = null
                },
                onSetMusic = {
                    onSetMusicApp(sheetApp.packageName)
                    selectedAppForSheet = null
                },
                onOpenInfo = {
                    onOpenAppInfo(sheetApp.packageName)
                    selectedAppForSheet = null
                },
            )
        }
    }
}

@Composable
fun AppActionSheetContent(
    app: AppEntry,
    isHomePinned: Boolean,
    isDockPinned: Boolean,
    strings: CockpitStrings,
    onOpen: () -> Unit,
    onToggleHomePin: () -> Unit,
    onToggleDockPin: () -> Unit,
    onSetNav: () -> Unit,
    onSetMusic: () -> Unit,
    onOpenInfo: () -> Unit,
) {
    val palette = LocalCockpitPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp),
        ) {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon,
                    contentDescription = app.label,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.accentSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Apps, contentDescription = null, tint = palette.accent)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = app.packageName,
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        SheetOptionRow(Icons.Rounded.OpenInNew, strings.openApp, highlighted = true, onClick = onOpen)
        SheetOptionRow(Icons.Rounded.PushPin, if (isHomePinned) strings.unpinHome else strings.pinHome, onClick = onToggleHomePin)
        SheetOptionRow(Icons.Rounded.Dock, if (isDockPinned) strings.unpinDock else strings.pinDock, onClick = onToggleDockPin)
        SheetOptionRow(Icons.Rounded.Navigation, strings.setNavApp, onClick = onSetNav)
        SheetOptionRow(Icons.Rounded.LibraryMusic, strings.setMusicApp, onClick = onSetMusic)
        SheetOptionRow(Icons.Rounded.Info, strings.appInfo, onClick = onOpenInfo)
    }
}

@Composable
private fun SheetOptionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    highlighted: Boolean = false,
) {
    val palette = LocalCockpitPalette.current
    Surface(
        color = if (highlighted) palette.accentSoft else palette.cardElevated,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (highlighted) palette.accent.copy(alpha = 0.5f) else palette.border,
                RoundedCornerShape(16.dp),
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) palette.accent else palette.textPrimary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = if (highlighted) palette.accent else palette.textPrimary,
            )
        }
    }
}
