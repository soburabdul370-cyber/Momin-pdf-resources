package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.state.AppDestination
import com.example.ui.theme.CrownGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyFooter
import com.example.ui.theme.NavySidebar
import com.example.ui.theme.NavySidebarBottom
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateText
import com.example.ui.theme.VividAzure

private data class SidebarItemSpec(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val DesktopSidebarItems = listOf(
    SidebarItemSpec(AppDestination.HOME, "Dashboard", Icons.Filled.Home, Icons.Outlined.Home),
    SidebarItemSpec(AppDestination.LIBRARY, "PDF Manager", Icons.Filled.Description, Icons.Outlined.Description),
    SidebarItemSpec(AppDestination.SEARCH, "Search Manager", Icons.Filled.Search, Icons.Outlined.Search),
    SidebarItemSpec(AppDestination.UPDATE_MANAGER, "Update Manager", Icons.Filled.Sync, Icons.Outlined.Sync),
    SidebarItemSpec(AppDestination.RECENT, "User Activity", Icons.Filled.Assessment, Icons.Outlined.Assessment),
    SidebarItemSpec(AppDestination.BACKUP, "Backup & Restore", Icons.Filled.CloudUpload, Icons.Outlined.CloudUpload),
    SidebarItemSpec(AppDestination.PROFILE, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings),
    SidebarItemSpec(AppDestination.ABOUT, "About", Icons.Filled.Info, Icons.Outlined.Info),
)

private val TopNavbarLinks = listOf(
    AppDestination.HOME to "Home",
    AppDestination.LIBRARY to "All PDFs",
    AppDestination.BOOKMARKS to "Categories",
    AppDestination.ABOUT to "About",
    AppDestination.CONTACT to "Contact",
)

/**
 * Exact Desktop Top Navbar matching the reference image.
 */
@Composable
fun DesktopTopNavbar(
    currentDestination: AppDestination,
    isDarkMode: Boolean,
    avatarUri: String?,
    onNavigate: (AppDestination) -> Unit,
    onToggleDarkMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, ambientColor = PrimaryBlue.copy(alpha = 0.08f), spotColor = PrimaryBlue.copy(alpha = 0.12f)),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(68.dp)
                .background(
                    Brush.horizontalGradient(
                        if (isDarkMode) listOf(Color(0xFF061B4A), Color(0xFF092561))
                        else listOf(Color(0xFFF6FAFF), Color(0xFFFFFFFF), Color(0xFFEEF5FF))
                    )
                )
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left Logo
            Box(
                modifier = Modifier
                    .clickable { onNavigate(AppDestination.HOME) }
                    .padding(vertical = 4.dp),
            ) {
                MominBrandHeader(
                    lightText = isDarkMode,
                    showTagline = false,
                    logoSize = 38.dp,
                )
            }

            // Center Nav Links
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TopNavbarLinks.forEach { (dest, label) ->
                    val selected = currentDestination == dest
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (selected) Brush.horizontalGradient(listOf(PrimaryBlue, VividAzure))
                                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            )
                            .clickable { onNavigate(dest) }
                            .padding(horizontal = if (selected) 18.dp else 14.dp)
                            .testTag("navbar_link_${dest.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            ),
                            color = if (selected) PureWhite else if (isDarkMode) PureWhite.copy(alpha = 0.85f) else SlateText,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Right Moon dark mode button & Avatar dropdown
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    onClick = onToggleDarkMode,
                    shape = CircleShape,
                    color = if (isDarkMode) Color(0xFF143578) else PureWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("navbar_theme_toggle"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Toggle dark mode",
                            tint = if (isDarkMode) CrownGold else NavyDeep,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onNavigate(AppDestination.PROFILE) }
                        .padding(start = 2.dp, end = 6.dp, top = 2.dp, bottom = 2.dp)
                        .testTag("navbar_profile_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    UserAvatarImage(
                        avatarUri = avatarUri,
                        size = 40.dp,
                        borderColor = PrimaryBlue,
                        showOnlineDot = false,
                    )
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Profile menu",
                        tint = if (isDarkMode) PureWhite else NavyDeep,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

/**
 * Exact Dark Navy Left Sidebar matching the reference image with glowing cyan waves
 * and the bottom "Premium Search Engine" golden crown card.
 */
@Composable
fun DesktopDarkSidebar(
    currentDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .width(226.dp)
            .fillMaxHeight()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NavyDeep, NavySidebar, NavySidebarBottom),
                )
            ),
    ) {
        SidebarSilkWaveOverlay(modifier = Modifier.matchParentSize())

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 14.dp, vertical = 18.dp),
        ) {
            DesktopSidebarItems.forEach { item ->
                val selected = currentDestination == item.destination
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .height(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) {
                                Brush.horizontalGradient(listOf(PrimaryBlue, VividAzure))
                            } else {
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .then(
                            if (selected) Modifier.border(1.5.dp, SkyHighlight, RoundedCornerShape(12.dp))
                            else Modifier
                        )
                        .clickable { onNavigate(item.destination) }
                        .padding(horizontal = 14.dp)
                        .testTag("sidebar_${item.destination.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = if (selected) PureWhite else PureWhite.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) PureWhite else PureWhite.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))
            Spacer(modifier = Modifier.height(18.dp))

            // Bottom "Premium Search Engine" golden crown card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyElevated.copy(alpha = 0.65f))
                    .border(1.dp, SkyHighlight.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                    .clickable { onNavigate(AppDestination.SEARCH) }
                    .padding(vertical = 18.dp, horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = null,
                        tint = CrownGold,
                        modifier = Modifier.size(34.dp),
                    )
                    Text(
                        text = "Premium\nSearch Engine",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = 18.sp,
                        ),
                        color = PureWhite,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Fast • Secure • Reliable",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = PureWhite.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * Compact dark navy rail for portrait tablet (600dp..839dp).
 */
@Composable
fun TabletDarkRail(
    currentDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(74.dp)
            .fillMaxHeight()
            .background(Brush.verticalGradient(listOf(NavyDeep, NavySidebar, NavySidebarBottom)))
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        DesktopSidebarItems.forEach { item ->
            val selected = currentDestination == item.destination
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) PrimaryBlue else Color.Transparent)
                    .then(
                        if (selected) Modifier.border(1.dp, SkyHighlight, RoundedCornerShape(12.dp))
                        else Modifier
                    )
                    .clickable { onNavigate(item.destination) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                    tint = if (selected) PureWhite else PureWhite.copy(alpha = 0.75f),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

/**
 * Exact Deep Navy Desktop Footer Bar matching the reference screenshot.
 */
@Composable
fun DesktopFooterBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(NavyFooter)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 24.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "© 2026 MOMIN PDF SEARCH. All Rights Reserved.",
            style = MaterialTheme.typography.bodySmall,
            color = PureWhite.copy(alpha = 0.82f),
        )
        Text(
            text = "Made with ❤️ by Momin07",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = PureWhite.copy(alpha = 0.9f),
        )
    }
}

/**
 * Exact Mobile Bottom Navigation Bar with elevated glowing circular center Sparkle FAB.
 */
@Composable
fun MobileBottomNavBar(
    currentDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    ambientColor = NavyDeep.copy(alpha = 0.14f),
                    spotColor = NavyDeep.copy(alpha = 0.22f),
                ),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MobileBottomItem(
                    label = "Home",
                    selected = currentDestination == AppDestination.HOME,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    isPrimaryPill = true,
                    onClick = { onNavigate(AppDestination.HOME) },
                    testTag = "bottom_nav_home",
                    modifier = Modifier.weight(1f),
                )
                MobileBottomItem(
                    label = "Search",
                    selected = currentDestination == AppDestination.SEARCH,
                    selectedIcon = Icons.Filled.Search,
                    unselectedIcon = Icons.Outlined.Search,
                    isPrimaryPill = false,
                    onClick = { onNavigate(AppDestination.SEARCH) },
                    testTag = "bottom_nav_search",
                    modifier = Modifier.weight(1f),
                )

                // Center space reserved for elevated glowing Sparkle FAB
                Spacer(modifier = Modifier.width(68.dp))

                MobileBottomItem(
                    label = "Files",
                    selected = currentDestination == AppDestination.LIBRARY,
                    selectedIcon = Icons.Filled.Folder,
                    unselectedIcon = Icons.Outlined.FolderOpen,
                    isPrimaryPill = false,
                    onClick = { onNavigate(AppDestination.LIBRARY) },
                    testTag = "bottom_nav_files",
                    modifier = Modifier.weight(1f),
                )
                MobileBottomItem(
                    label = "Profile",
                    selected = currentDestination == AppDestination.PROFILE,
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.PersonOutline,
                    isPrimaryPill = false,
                    onClick = { onNavigate(AppDestination.PROFILE) },
                    testTag = "bottom_nav_profile",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Elevated glowing blue Sparkle FAB centered above bottom bar
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-14).dp)
                .size(62.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    ambientColor = PrimaryBlue.copy(alpha = 0.45f),
                    spotColor = ElectricCyan.copy(alpha = 0.55f),
                )
                .clip(CircleShape)
                .background(PureWhite)
                .padding(3.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(PrimaryBlue, VividAzure, ElectricCyan))
                )
                .clickable { onNavigate(AppDestination.SEARCH) }
                .testTag("bottom_center_sparkle_fab"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "AI Smart Search",
                tint = PureWhite,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

@Composable
private fun MobileBottomItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    isPrimaryPill: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val activeBg = if (selected && isPrimaryPill) PrimaryBlue else if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val activeTint = if (selected && isPrimaryPill) PureWhite else if (selected) PrimaryBlue else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(activeBg)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = activeTint,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected && isPrimaryPill) PureWhite else if (selected) PrimaryBlue else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}
