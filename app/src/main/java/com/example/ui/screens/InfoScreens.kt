package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.MominBrandHeader
import com.example.ui.components.WaveHeroContainer
import com.example.ui.state.MainUiState
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.util.formatFileSize

@Composable
fun UpdateManagerScreen(
    state: MainUiState,
    isCompact: Boolean,
    onRefreshIndex: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalBytes = state.allDocuments.sumOf { it.fileSizeBytes }
    val pad = if (isCompact) 16.dp else 24.dp

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            WaveHeroContainer(
                cornerRadius = if (isCompact) 0.dp else 22.dp,
                drawBottomCutout = isCompact,
                showDigitalDots = !isCompact,
                modifier = Modifier.padding(horizontal = if (isCompact) 0.dp else pad, vertical = if (isCompact) 0.dp else 12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isCompact) Modifier.windowInsetsPadding(WindowInsets.statusBars).padding(18.dp, 18.dp, 18.dp, 36.dp) else Modifier.padding(28.dp)),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Update Manager", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                    Text("Verify offline PDF index health and synchronize newly imported documents.", style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.85f))
                }
            }
        }

        item {
            InfoActionCard(
                icon = Icons.Filled.Sync,
                title = "Offline Index Status",
                body = "${state.allDocuments.size} PDFs • ${state.totalIndexedPages} searchable pages • ${formatFileSize(totalBytes)} stored locally.",
                ctaLabel = "Refresh & Verify Index",
                onCtaClick = onRefreshIndex,
                modifier = Modifier.padding(horizontal = pad),
            )
        }

        item {
            InfoActionCard(
                icon = Icons.Filled.UploadFile,
                title = "Add New PDF Documents",
                body = "Import additional PDF files from your device to expand your offline searchable library immediately.",
                ctaLabel = "Import PDFs",
                onCtaClick = onImportClick,
                modifier = Modifier.padding(horizontal = pad),
            )
        }
    }
}

@Composable
fun BackupRestoreScreen(
    state: MainUiState,
    isCompact: Boolean,
    onImportClick: () -> Unit,
    onRestoreStarters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pad = if (isCompact) 16.dp else 24.dp
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            WaveHeroContainer(
                cornerRadius = if (isCompact) 0.dp else 22.dp,
                drawBottomCutout = isCompact,
                showDigitalDots = !isCompact,
                modifier = Modifier.padding(horizontal = if (isCompact) 0.dp else pad, vertical = if (isCompact) 0.dp else 12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isCompact) Modifier.windowInsetsPadding(WindowInsets.statusBars).padding(18.dp, 18.dp, 18.dp, 36.dp) else Modifier.padding(28.dp)),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Backup & Restore", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                    Text("Offline-first local storage keeps your PDF library fast, private, and available anytime.", style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.85f))
                }
            }
        }

        item {
            InfoActionCard(
                icon = Icons.Filled.CloudDone,
                title = "Works Offline Automatically",
                body = "Every imported PDF is saved privately inside the app so searches never require an internet connection.",
                ctaLabel = "Import Backup PDFs",
                onCtaClick = onImportClick,
                modifier = Modifier.padding(horizontal = pad),
            )
        }

        item {
            InfoActionCard(
                icon = Icons.Filled.Security,
                title = "Restore Starter Reference Library",
                body = "If you previously cleared the library, restore the starter Bangladesh Education System & Government Notice 2025 PDFs.",
                ctaLabel = "Restore Starter PDFs",
                onCtaClick = onRestoreStarters,
                modifier = Modifier.padding(horizontal = pad),
            )
        }
    }
}

@Composable
fun AboutContactScreen(
    isContact: Boolean,
    isCompact: Boolean,
    modifier: Modifier = Modifier,
) {
    val pad = if (isCompact) 16.dp else 24.dp
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            WaveHeroContainer(
                cornerRadius = if (isCompact) 0.dp else 22.dp,
                drawBottomCutout = isCompact,
                showDigitalDots = !isCompact,
                modifier = Modifier.padding(horizontal = if (isCompact) 0.dp else pad, vertical = if (isCompact) 0.dp else 12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isCompact) Modifier.windowInsetsPadding(WindowInsets.statusBars).padding(18.dp, 20.dp, 18.dp, 38.dp) else Modifier.padding(28.dp)),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MominBrandHeader(lightText = true, showTagline = true, logoSize = 44.dp)
                    Text(
                        text = if (isContact) "Contact & Support" else "About MOMIN PDF SEARCH",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                    )
                }
            }
        }

        if (isContact) {
            item {
                InfoRowCard(
                    icon = Icons.Filled.Email,
                    title = "Developer Support",
                    subtitle = "MOMIN PDF SEARCH • Momin07\nMade with ❤️ for fast, accessible offline document search.",
                    modifier = Modifier.padding(horizontal = pad),
                )
            }
            item {
                InfoRowCard(
                    icon = Icons.Filled.Public,
                    title = "Official Credits",
                    subtitle = "© 2026 MOMIN PDF SEARCH. All Rights Reserved.",
                    modifier = Modifier.padding(horizontal = pad),
                )
            }
        } else {
            item {
                InfoRowCard(
                    icon = Icons.Filled.Info,
                    title = "Smart Search • Smart Access",
                    subtitle = "MOMIN PDF SEARCH indexes full text from local PDF documents so you can find any passage in milliseconds — online or offline.",
                    modifier = Modifier.padding(horizontal = pad),
                )
            }
            item {
                InfoRowCard(
                    icon = Icons.Filled.Security,
                    title = "Private & Offline Ready",
                    subtitle = "Documents stay strictly on your device using Android's zero-permission document picker and built-in PDF viewer.",
                    modifier = Modifier.padding(horizontal = pad),
                )
            }
        }
    }
}

@Composable
private fun InfoActionCard(
    icon: ImageVector,
    title: String,
    body: String,
    ctaLabel: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(21.dp))
                }
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
            }
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(
                onClick = onCtaClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue, contentColor = PureWhite),
                modifier = Modifier.height(46.dp),
            ) {
                Text(ctaLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun InfoRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(22.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
