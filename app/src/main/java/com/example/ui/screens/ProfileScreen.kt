package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import com.example.ui.components.UserAvatarImage
import com.example.ui.components.WaveHeroContainer
import com.example.ui.state.MainUiState
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.util.formatFileSize

@Composable
fun ProfileScreen(
    state: MainUiState,
    isCompact: Boolean,
    onPickAvatarClick: () -> Unit,
    onResetAvatarClick: () -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onDarkModeToggle: (Boolean) -> Unit,
    onCaseSensitiveToggle: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onClearLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val horizontalPad = if (isCompact) 16.dp else 24.dp
    var showEditDialog by remember { mutableStateOf(false) }
    var showClearLibraryDialog by remember { mutableStateOf(false) }

    val totalBytes = remember(state.allDocuments) { state.allDocuments.sumOf { it.fileSizeBytes } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            WaveHeroContainer(
                cornerRadius = if (isCompact) 0.dp else 24.dp,
                drawBottomCutout = isCompact,
                modifier = Modifier.padding(horizontal = if (isCompact) 0.dp else horizontalPad, vertical = if (isCompact) 0.dp else 12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isCompact) {
                                Modifier
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 42.dp)
                            } else {
                                Modifier.padding(horizontal = 28.dp, vertical = 28.dp)
                            }
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onPickAvatarClick)
                            .testTag("profile_avatar_picker"),
                        contentAlignment = Alignment.BottomEnd,
                    ) {
                        UserAvatarImage(
                            avatarUri = state.userProfile.avatarUri,
                            size = 96.dp,
                            borderColor = PureWhite,
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(PureWhite)
                                .border(2.dp, PrimaryBlue, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = "Replace profile photo",
                                tint = PrimaryBlue,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = state.userProfile.displayName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                        )
                        Text(
                            text = state.userProfile.roleLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.82f),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showEditDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PrimaryBlue),
                            modifier = Modifier.height(48.dp).testTag("edit_profile_button"),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Profile", style = MaterialTheme.typography.labelLarge)
                        }
                        if (!state.userProfile.avatarUri.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = onResetAvatarClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Reset Photo")
                            }
                        }
                    }
                }
            }
        }

        // Offline Storage Stats Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPad),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatPillCard("PDFs", state.allDocuments.size.toString(), Modifier.weight(1f))
                StatPillCard("Pages", state.totalIndexedPages.toString(), Modifier.weight(1f))
                StatPillCard("Storage", formatFileSize(totalBytes), Modifier.weight(1f))
            }
        }

        // Preferences
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPad),
            ) {
                Column(modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))) {
                    PreferenceSwitchRow(
                        icon = Icons.Filled.DarkMode,
                        title = "Dark Blue Theme",
                        subtitle = "Switch between bright white and deep navy mode",
                        checked = state.userProfile.darkModeEnabled,
                        onCheckedChange = onDarkModeToggle,
                        testTag = "profile_dark_mode_switch",
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    PreferenceSwitchRow(
                        icon = Icons.Filled.ManageSearch,
                        title = "Case-Sensitive Search",
                        subtitle = "Distinguish uppercase and lowercase letters",
                        checked = state.userProfile.caseSensitiveSearch,
                        onCheckedChange = onCaseSensitiveToggle,
                        testTag = "profile_case_sensitive_switch",
                    )
                }
            }
        }

        // Data Management
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPad),
            ) {
                Column(modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))) {
                    ActionSettingsRow(
                        icon = Icons.Filled.History,
                        title = "Clear Search History",
                        subtitle = "${state.searchHistory.size} saved quer${if (state.searchHistory.size == 1) "y" else "ies"}",
                        isDestructive = false,
                        onClick = onClearHistory,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    ActionSettingsRow(
                        icon = Icons.Filled.DeleteSweep,
                        title = "Clear Offline PDF Library",
                        subtitle = "Removes all copied PDFs and search index from this app",
                        isDestructive = true,
                        onClick = { showClearLibraryDialog = true },
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(state.userProfile.displayName) }
        var roleInput by remember { mutableStateOf(state.userProfile.roleLabel) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile Label") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = roleInput,
                        onValueChange = { roleInput = it },
                        label = { Text("Workspace Role") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveProfile(nameInput, roleInput)
                        showEditDialog = false
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showClearLibraryDialog) {
        AlertDialog(
            onDismissRequest = { showClearLibraryDialog = false },
            title = { Text("Clear Offline Library?") },
            text = { Text("This deletes all ${state.allDocuments.size} indexed PDFs and bookmarks stored inside the app. Your original files elsewhere on the device are untouched.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearLibrary()
                        showClearLibraryDialog = false
                    },
                ) {
                    Text("Clear All", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearLibraryDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun StatPillCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTag))
    }
}

@Composable
private fun ActionSettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    if (isDestructive) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.primaryContainer
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
