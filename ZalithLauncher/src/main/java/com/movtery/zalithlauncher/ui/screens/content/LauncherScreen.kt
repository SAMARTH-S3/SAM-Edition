/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.launch.SamPerformance
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.setting.RendererSettings
import com.movtery.zalithlauncher.ui.resolveAndroidString
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel

@Composable
fun LauncherScreen(backStackViewModel: ScreenBackStackViewModel, onLaunchGame: (Version?) -> Unit) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val profile = SamPerformance.fromName(RendererSettings.samProfile.state)
    var profilesOpen by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val palette = MaterialTheme.colorScheme
    val dark = palette.surface.luminance() < 0.45f
    val ink = if (dark) Color(0xFFE6F7F1) else Color(0xFF143D38)
    val stops = if (dark) listOf(Color(0xFF203D41), Color(0xFF15282F))
        else listOf(Color(0xFFD7F5E9), Color(0xFFE4EFF4))
    val accounts = { backStackViewModel.mainScreen.navigateTo(NormalNavKey.AccountManager(FirstLoginMenu.NORMAL)) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF122734)), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_launcher_foreground), null, Modifier.size(54.dp), tint = Color.Unspecified)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("SAM Edition", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Unofficial modified version · 5.0", style = MaterialTheme.typography.labelSmall)
            }
            Surface(onClick = accounts, shape = RoundedCornerShape(24.dp), color = palette.surfaceContainerHigh) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    account?.let { PlayerFace(account = it, avatarSize = 24.dp) }
                    Text(account?.username ?: "Add player", maxLines = 1, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(stops)).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Game instance", color = ink, style = MaterialTheme.typography.labelLarge)
            Text(version?.getVersionName() ?: "Install Minecraft", color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Row(Modifier.horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    when {
                        version == null -> backStackViewModel.navigateToDownload()
                        account == null -> accounts()
                        else -> onLaunchGame(version)
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF164E46), contentColor = Color.White)) {
                    Icon(painterResource(R.drawable.ic_play_arrow_filled), null, Modifier.size(20.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (version == null) "Get a version" else if (account == null) "Choose player" else "Play")
                }
                TextButton(onClick = { backStackViewModel.mainScreen.navigateTo(NormalNavKey.VersionsManager) }) {
                    Text("My versions", color = ink)
                }
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box {
                OutlinedButton(onClick = { profilesOpen = true }) { Text(profile.label) }
                DropdownMenu(expanded = profilesOpen, onDismissRequest = { profilesOpen = false }) {
                    SamPerformance.entries.forEach { choice ->
                        DropdownMenuItem(text = { Text(choice.label) }, onClick = { choice.select(); profilesOpen = false })
                    }
                }
            }
            OutlinedButton(onClick = {
                backStackViewModel.settingsScreen.clearWith(NormalNavKey.Settings.ControlManager)
                backStackViewModel.mainScreen.navigateTo(backStackViewModel.settingsScreen)
            }) { Text("Touch layouts") }
            OutlinedButton(onClick = { backStackViewModel.navigateToDownload() }) { Text("Downloads") }
        }
        val tasks by TaskSystem.tasksFlow.collectAsStateWithLifecycle()
        tasks.firstOrNull()?.let { task ->
            val progress by task.progress.collectAsStateWithLifecycle()
            val message by task.message.collectAsStateWithLifecycle()
            Text(message?.let { resolveAndroidString(it).text } ?: "Working…", maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (progress < 0f) LinearProgressIndicator(Modifier.fillMaxWidth())
            else LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        }
    }
}

private enum class Destination(val label: String, val icon: Int) {
    HOME("Home", R.drawable.ic_home_filled), VERSIONS("Versions", R.drawable.ic_folder_outlined),
    SERVERS("Servers", R.drawable.ic_dns_outlined), MODS("Mods", R.drawable.ic_extension_outlined),
    SETTINGS("Settings", R.drawable.ic_settings_filled)
}

@Composable
fun SamNavigation(model: ScreenBackStackViewModel) {
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val current = model.mainScreen.currentKey
    val selected = when (current) {
        is NestedNavKey.VersionSettings -> when (current.currentKey) {
            NormalNavKey.Versions.ServerList -> Destination.SERVERS
            NormalNavKey.Versions.ModsManager -> Destination.MODS
            else -> Destination.VERSIONS
        }
        is NestedNavKey.Settings -> Destination.SETTINGS
        NormalNavKey.VersionsManager -> Destination.VERSIONS
        NormalNavKey.LauncherMain, null -> Destination.HOME
        else -> null
    }
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 2.dp) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Destination.entries.forEach { item ->
                val tint = if (selected == item) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                Column(Modifier.weight(1f).clickable {
                    if (item != selected) {
                        model.mainScreen.clearWith(NormalNavKey.LauncherMain)
                        when (item) {
                            Destination.HOME -> Unit
                            Destination.VERSIONS -> model.mainScreen.navigateTo(NormalNavKey.VersionsManager)
                            Destination.SETTINGS -> model.mainScreen.navigateTo(model.settingsScreen)
                            Destination.MODS, Destination.SERVERS -> {
                                val active = version
                                if (active == null) model.navigateToDownload()
                                else {
                                    val key = NestedNavKey.VersionSettings(active)
                                    key.clearWith(if (item == Destination.SERVERS) NormalNavKey.Versions.ServerList else NormalNavKey.Versions.ModsManager)
                                    model.mainScreen.navigateTo(key)
                                }
                            }
                        }
                    }
                }.heightIn(min = 48.dp).padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Icon(painterResource(item.icon), null, Modifier.size(19.dp), tint = tint)
                    Text(item.label, style = MaterialTheme.typography.labelSmall, color = tint)
                }
            }
        }
    }
}
