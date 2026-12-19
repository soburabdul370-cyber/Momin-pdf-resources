package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.PdfDocumentEntity
import com.example.ui.components.HeroSearchBar
import com.example.ui.components.InstantlyCyanSwoosh
import com.example.ui.components.MominBrandHeader
import com.example.ui.components.ReferenceFeatureCard
import com.example.ui.components.ReferencePdfResultRow
import com.example.ui.components.UserAvatarImage
import com.example.ui.components.WaveHeroContainer
import com.example.ui.components.WorksOfflineBanner
import com.example.ui.state.AppDestination
import com.example.ui.state.MainUiState
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.FeatureBlue
import com.example.ui.theme.FeatureBlueBg
import com.example.ui.theme.FeatureGreen
import com.example.ui.theme.FeatureGreenBg
import com.example.ui.theme.FeatureIndigo
import com.example.ui.theme.FeatureIndigoBg
import com.example.ui.theme.FeatureOrange
import com.example.ui.theme.FeatureOrangeBg
import com.example.ui.theme.FeaturePurple
import com.example.ui.theme.FeaturePurpleBg
import com.example.ui.theme.MintCyan
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.OnlineDotGreen
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.OnlineGreenBg
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.util.PopularSearchTerms

@Composable
fun HomeScreen(
    state: MainUiState,
    isExpanded: Boolean,
    isMedium: Boolean,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onVoiceSearchClick: () -> Unit,
    onImportClick: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onOpenDocument: (PdfDocumentEntity, Int, String) -> Unit,
    onHistoryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCompact = !isExpanded && !isMedium
    if (isCompact) {
        MobileReferenceHome(
            state = state,
            onQueryChange = onQueryChange,
            onSearch = onSearch,
            onClearSearch = onClearSearch,
            onVoiceSearchClick = onVoiceSearchClick,
            onNavigate = onNavigate,
            onOpenDocument = onOpenDocument,
            onHistoryClick = onHistoryClick,
            modifier = modifier,
        )
    } else {
        DesktopReferenceHome(
            state = state,
            onQueryChange = onQueryChange,
            onSearch = onSearch,
            onClearSearch = onClearSearch,
            onCategorySelected = onCategorySelected,
            onImportClick = onImportClick,
            onNavigate = onNavigate,
            onOpenDocument = onOpenDocument,
            onHistoryClick = onHistoryClick,
            modifier = modifier,
        )
    }
}

/**
 * 100% faithful recreation of the left Mobile Phone screen from the reference image.
 */
@Composable
private fun MobileReferenceHome(
    state: MainUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onVoiceSearchClick: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onOpenDocument: (PdfDocumentEntity, Int, String) -> Unit,
    onHistoryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // 1. Clean White Top Brand Bar with Open Book Logo + Avatar with green dot
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            if (state.userProfile.darkModeEnabled) listOf(Color(0xFF061B4A), Color(0xFF0A2463))
                            else listOf(Color(0xFFF6FAFF), Color(0xFFEAF3FF))
                        )
                    )
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MominBrandHeader(
                        lightText = state.userProfile.darkModeEnabled,
                        showTagline = true,
                        logoSize = 44.dp,
                    )

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .clickable { onNavigate(AppDestination.PROFILE) }
                            .testTag("mobile_profile_avatar_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        UserAvatarImage(
                            avatarUri = state.userProfile.avatarUri,
                            size = 46.dp,
                            borderColor = Color(0xFF38A5FF),
                            showOnlineDot = true,
                        )
                    }
                }
            }
        }

        // 2. Royal Blue Wave Hero with "Find Any Information / from Your PDFs Instantly" + Voice Search Bar
        item {
            WaveHeroContainer(
                cornerRadius = 0.dp,
                showDigitalDots = false,
                showTranslucentBook = true,
                drawBottomCutout = false,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 26.dp, bottom = 46.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.Bold)) {
                                    append("Find Any Information\nfrom Your PDFs ")
                                }
                                withStyle(
                                    SpanStyle(
                                        color = MintCyan,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontStyle = FontStyle.Italic,
                                    )
                                ) {
                                    append("Instantly")
                                }
                            },
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 23.sp,
                                lineHeight = 30.sp,
                            ),
                        )
                        InstantlyCyanSwoosh(
                            modifier = Modifier
                                .padding(start = 132.dp)
                                .width(116.dp)
                                .height(12.dp),
                        )
                    }

                    HeroSearchBar(
                        query = state.searchQuery,
                        onQueryChange = onQueryChange,
                        onSearch = onSearch,
                        onClear = onClearSearch,
                        placeholder = "Search for anything...",
                        showVoiceButton = true,
                        onVoiceClick = onVoiceSearchClick,
                    )
                }
            }
        }

        // 3. Overlapping White Rounded Sheet containing 4 feature cards + Popular Searches + Works Offline Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-22).dp),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.background,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Exact 4 Feature Cards Row: All PDFs | AI Search | Categories | History
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReferenceFeatureCard(
                            title = "All PDFs",
                            subtitle = "(Search All)",
                            icon = Icons.Filled.Description,
                            iconColor = FeatureBlue,
                            haloColor = FeatureBlueBg,
                            onClick = { onNavigate(AppDestination.LIBRARY) },
                            testTag = "mobile_card_all_pdfs",
                            compact = true,
                            modifier = Modifier.weight(1f),
                        )
                        ReferenceFeatureCard(
                            title = "AI Search",
                            subtitle = "(Ask Anything)",
                            icon = Icons.Filled.Bolt,
                            iconColor = FeaturePurple,
                            haloColor = FeaturePurpleBg,
                            onClick = { onNavigate(AppDestination.SEARCH) },
                            testTag = "mobile_card_ai_search",
                            compact = true,
                            modifier = Modifier.weight(1f),
                        )
                        ReferenceFeatureCard(
                            title = "Categories",
                            subtitle = "(Browse)",
                            icon = Icons.Filled.Folder,
                            iconColor = FeatureGreen,
                            haloColor = FeatureGreenBg,
                            onClick = { onNavigate(AppDestination.BOOKMARKS) },
                            testTag = "mobile_card_categories",
                            compact = true,
                            modifier = Modifier.weight(1f),
                        )
                        ReferenceFeatureCard(
                            title = "History",
                            subtitle = "(Recent)",
                            icon = Icons.Filled.History,
                            iconColor = FeatureOrange,
                            haloColor = FeatureOrangeBg,
                            onClick = { onNavigate(AppDestination.RECENT) },
                            testTag = "mobile_card_history",
                            compact = true,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Show Search Results dynamically if user searched on mobile
                    if (state.isSearching) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = PrimaryBlue)
                        }
                    } else if (state.activeSubmittedQuery.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 6.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Results (${state.searchResults.size})",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Clear",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PrimaryBlue,
                                        modifier = Modifier.clickable(onClick = onClearSearch).padding(6.dp),
                                    )
                                }
                                if (state.searchResults.isEmpty()) {
                                    Text(
                                        text = "No matches found for \"${state.activeSubmittedQuery}\".",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 10.dp),
                                    )
                                } else {
                                    state.searchResults.take(4).forEachIndexed { i, item ->
                                        if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        ReferencePdfResultRow(
                                            title = item.documentTitle,
                                            description = item.snippet,
                                            category = item.category,
                                            pageLabel = "${item.pageNumber}/${item.totalPages}",
                                            highlightQuery = item.matchedQuery,
                                            caseSensitive = state.userProfile.caseSensitiveSearch,
                                            onViewPdf = {
                                                val doc = state.allDocuments.firstOrNull { it.id == item.documentId }
                                                    ?: PdfDocumentEntity(item.documentId, item.documentTitle, item.fileName, "", item.fileSizeBytes, item.totalPages, item.category)
                                                onOpenDocument(doc, item.pageNumber, item.matchedQuery)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Popular Searches Section (Exact match!)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = Color(0xFFFF5722),
                                    modifier = Modifier.size(21.dp),
                                )
                                Text(
                                    text = "Popular Searches",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.5.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onNavigate(AppDestination.SEARCH) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "See All",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryBlue,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PopularSearchTerms.forEach { term ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(4.dp, RoundedCornerShape(14.dp), ambientColor = PrimaryBlue.copy(alpha = 0.05f), spotColor = PrimaryBlue.copy(alpha = 0.08f))
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onHistoryClick(term) }
                                        .testTag("popular_search_${term.lowercase().replace(' ', '_')}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Search,
                                            contentDescription = null,
                                            tint = PrimaryBlue,
                                            modifier = Modifier.size(19.dp),
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = term,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = NavyDeep.copy(alpha = 0.7f),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Exact "Works Offline Too!" Gradient Banner
                    WorksOfflineBanner(
                        onClick = { onNavigate(AppDestination.LIBRARY) },
                    )
                }
            }
        }
    }
}

/**
 * 100% faithful recreation of the right Desktop/Tablet dashboard from the reference image.
 */
@Composable
private fun DesktopReferenceHome(
    state: MainUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onImportClick: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onOpenDocument: (PdfDocumentEntity, Int, String) -> Unit,
    onHistoryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val desktopPills = listOf("Bangladesh", "Education", "Technology", "Business", "More +")

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val showHeroPortrait = maxWidth >= 660.dp
        val sideBySideBottom = maxWidth >= 700.dp
        val isWideDesktop = maxWidth >= 900.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Large Electric Blue Gradient Wave Hero with Portrait & Category Pills
            item {
                WaveHeroContainer(
                    cornerRadius = 0.dp,
                    showDigitalDots = true,
                    showTranslucentBook = false,
                    drawBottomCutout = false,
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Seamlessly blended user portrait on the right
                        if (showHeroPortrait) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .width(if (isWideDesktop) 300.dp else 230.dp)
                                    .height(if (isWideDesktop) 290.dp else 245.dp),
                            ) {
                                // Glowing cyan ring behind portrait
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .offset(x = (-10).dp, y = 10.dp)
                                        .size(210.dp)
                                        .clip(CircleShape)
                                        .border(2.5.dp, ElectricCyan.copy(alpha = 0.72f), CircleShape),
                                )
                                Image(
                                    painter = painterResource(id = R.drawable.img_hero_portrait),
                                    contentDescription = "Momin hero portrait",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(topStart = 28.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                                // Soft left edge fade so portrait melts cleanly into the blue hero
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(72.dp)
                                        .align(Alignment.CenterStart)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFF0B5AE5), Color.Transparent)
                                            )
                                        ),
                                )
                            }
                        }

                        // Left hero text, search bar, and pills
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(if (showHeroPortrait) 0.68f else 1f)
                                .padding(start = 28.dp, end = 24.dp, top = 26.dp, bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                                Text(
                                    text = "MOMIN",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontSize = if (isWideDesktop) 40.sp else 32.sp,
                                        lineHeight = if (isWideDesktop) 42.sp else 34.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.5.sp,
                                    ),
                                    color = PureWhite,
                                )
                                Text(
                                    text = "PDF SEARCH",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontSize = if (isWideDesktop) 38.sp else 30.sp,
                                        lineHeight = if (isWideDesktop) 40.sp else 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.5.sp,
                                    ),
                                    color = ElectricCyan,
                                )
                            }

                            Text(
                                text = "Smart Search • Smart Access",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = PureWhite.copy(alpha = 0.94f),
                            )

                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = PureWhite, fontWeight = FontWeight.Medium)) {
                                        append("Find Any Information from\nYour PDFs ")
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = MintCyan,
                                            fontWeight = FontWeight.Bold,
                                            fontStyle = FontStyle.Italic,
                                        )
                                    ) {
                                        append("Instantly")
                                    }
                                },
                                style = MaterialTheme.typography.titleMedium.copy(lineHeight = 23.sp),
                            )

                            Spacer(Modifier.height(2.dp))

                            HeroSearchBar(
                                query = state.searchQuery,
                                onQueryChange = onQueryChange,
                                onSearch = onSearch,
                                onClear = onClearSearch,
                                placeholder = "Search for anything...",
                                modifier = Modifier.fillMaxWidth(),
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 4.dp),
                            ) {
                                items(desktopPills) { pill ->
                                    Surface(
                                        onClick = {
                                            if (pill == "More +") {
                                                onNavigate(AppDestination.BOOKMARKS)
                                            } else {
                                                onCategorySelected(pill)
                                                onHistoryClick(pill)
                                            }
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        color = PureWhite.copy(alpha = 0.18f),
                                        modifier = Modifier
                                            .height(30.dp)
                                            .border(1.dp, PureWhite.copy(alpha = 0.25f), RoundedCornerShape(999.dp)),
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = pill,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = PureWhite,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Five White Floating Dashboard Feature Cards Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ReferenceFeatureCard(
                        title = "All PDFs",
                        subtitle = "Search All",
                        icon = Icons.Filled.Description,
                        iconColor = FeatureBlue,
                        haloColor = FeatureBlueBg,
                        onClick = { onNavigate(AppDestination.LIBRARY) },
                        testTag = "feature_card_all_pdfs",
                        modifier = Modifier.weight(1f),
                    )
                    ReferenceFeatureCard(
                        title = "AI Search",
                        subtitle = "Ask Anything",
                        icon = Icons.Filled.Bolt,
                        iconColor = FeaturePurple,
                        haloColor = FeaturePurpleBg,
                        onClick = { onNavigate(AppDestination.SEARCH) },
                        testTag = "feature_card_ai_search",
                        modifier = Modifier.weight(1f),
                    )
                    ReferenceFeatureCard(
                        title = "Categories",
                        subtitle = "Browse",
                        icon = Icons.Filled.GridView,
                        iconColor = FeatureGreen,
                        haloColor = FeatureGreenBg,
                        onClick = { onNavigate(AppDestination.BOOKMARKS) },
                        testTag = "feature_card_categories",
                        modifier = Modifier.weight(1f),
                    )
                    ReferenceFeatureCard(
                        title = "History",
                        subtitle = "Recent",
                        icon = Icons.Filled.History,
                        iconColor = FeatureOrange,
                        haloColor = FeatureOrangeBg,
                        onClick = { onNavigate(AppDestination.RECENT) },
                        testTag = "feature_card_history",
                        modifier = Modifier.weight(1f),
                    )
                    ReferenceFeatureCard(
                        title = "Offline",
                        subtitle = "Supported",
                        icon = Icons.Filled.CloudDone,
                        iconColor = FeatureIndigo,
                        haloColor = FeatureIndigoBg,
                        onClick = { onNavigate(AppDestination.BACKUP) },
                        testTag = "feature_card_offline",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 3. Bottom Two-Column Split: Search Results (Online) + Quick Access
            item {
                if (sideBySideBottom) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        DesktopSearchResultsCard(
                            state = state,
                            onClearSearch = onClearSearch,
                            onOpenDocument = onOpenDocument,
                            modifier = Modifier.weight(1.9f),
                        )
                        DesktopQuickAccessCard(
                            onNavigate = onNavigate,
                            onImportClick = onImportClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        DesktopSearchResultsCard(
                            state = state,
                            onClearSearch = onClearSearch,
                            onOpenDocument = onOpenDocument,
                        )
                        DesktopQuickAccessCard(
                            onNavigate = onNavigate,
                            onImportClick = onImportClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopSearchResultsCard(
    state: MainUiState,
    onClearSearch: () -> Unit,
    onOpenDocument: (PdfDocumentEntity, Int, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(18.dp), ambientColor = PrimaryBlue.copy(alpha = 0.06f), spotColor = PrimaryBlue.copy(alpha = 0.12f)),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            // Card Header: Bolt icon + "Search Results" + green "● Online" pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = if (state.activeSubmittedQuery.isNotBlank()) {
                            "Search Results (${state.searchResults.size})"
                        } else {
                            "Search Results"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.activeSubmittedQuery.isNotBlank()) {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onClearSearch)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(OnlineGreenBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(OnlineDotGreen),
                        )
                        Text(
                            text = "Online",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = OnlineGreen,
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            when {
                state.isSearching -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(26.dp), color = PrimaryBlue)
                    }
                }

                state.activeSubmittedQuery.isNotBlank() -> {
                    if (state.searchResults.isEmpty()) {
                        Text(
                            text = "No matching PDF passages found for \"${state.activeSubmittedQuery}\".",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 22.dp),
                        )
                    } else {
                        state.searchResults.take(5).forEachIndexed { idx, item ->
                            if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            ReferencePdfResultRow(
                                title = item.documentTitle,
                                description = item.snippet,
                                category = item.category,
                                pageLabel = "${item.pageNumber}-${item.totalPages}",
                                highlightQuery = item.matchedQuery,
                                caseSensitive = state.userProfile.caseSensitiveSearch,
                                onViewPdf = {
                                    val doc = state.allDocuments.firstOrNull { it.id == item.documentId }
                                        ?: PdfDocumentEntity(item.documentId, item.documentTitle, item.fileName, "", item.fileSizeBytes, item.totalPages, item.category)
                                    onOpenDocument(doc, item.pageNumber, item.matchedQuery)
                                },
                            )
                        }
                    }
                }

                else -> {
                    // Default reference featured entries
                    val displayDocs = state.allDocuments.take(2)
                    displayDocs.forEachIndexed { idx, doc ->
                        if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        val desc = when (doc.title) {
                            "Bangladesh Education System" -> "Complete information about Bangladesh education system, history and development..."
                            "Government Notice 2025" -> "Latest government circular and notice..."
                            else -> "Indexed offline PDF document ready for instant keyword search and preview..."
                        }
                        ReferencePdfResultRow(
                            title = doc.title,
                            description = desc,
                            category = doc.category,
                            pageLabel = "1-${doc.pageCount}",
                            onViewPdf = { onOpenDocument(doc, 1, "") },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopQuickAccessCard(
    onNavigate: (AppDestination) -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(18.dp), ambientColor = PrimaryBlue.copy(alpha = 0.06f), spotColor = PrimaryBlue.copy(alpha = 0.12f)),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.RocketLaunch,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(21.dp),
                )
                Text(
                    text = "Quick Access",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            QuickAccessLinkRow(Icons.Filled.Description, "View All PDFs") { onNavigate(AppDestination.LIBRARY) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            QuickAccessLinkRow(Icons.Filled.Sync, "Update Data") { onNavigate(AppDestination.UPDATE_MANAGER) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            QuickAccessLinkRow(Icons.Filled.Settings, "App Settings") { onNavigate(AppDestination.PROFILE) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            QuickAccessLinkRow(Icons.Filled.PersonOutline, "About Us") { onNavigate(AppDestination.ABOUT) }
        }
    }
}

@Composable
private fun QuickAccessLinkRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryBlue,
            modifier = Modifier.size(19.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = PrimaryBlue,
            modifier = Modifier.size(17.dp),
        )
    }
}
