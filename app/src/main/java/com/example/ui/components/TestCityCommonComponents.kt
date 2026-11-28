package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ScreenMetadata
import com.example.domain.model.SubjectProfile
import com.example.ui.state.TestCityUiState
import com.example.ui.theme.TestCityColors
import com.example.ui.theme.TestCityTheme

@Composable
fun TestCityBrandText(modifier: Modifier = Modifier) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold)) {
                append("Test")
            }
            withStyle(SpanStyle(color = TestCityColors.Blue, fontWeight = FontWeight.ExtraBold)) {
                append("City")
            }
        },
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier
    )
}

@Composable
fun TestCityPillBadge(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = TestCityColors.SkySoft,
    contentColor: Color = TestCityColors.BlueDeep
) {
    Surface(
        color = backgroundColor,
        contentColor = contentColor,
        shape = TestCityTheme.styles.pillShape,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun TestCityTopControlBar(
    currentScreen: ScreenMetadata,
    dirtyCacheCount: Int,
    onPrevScreen: () -> Unit,
    onNextScreen: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenAudit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = TestCityTheme.dimens
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.spaceLg, vertical = dimens.spaceSm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                ) {
                    TestCityBrandText()
                    TestCityPillBadge(text = "${currentScreen.id} / 100")
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onPrevScreen,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("prev_screen_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Oldingi ekran"
                        )
                    }
                    IconButton(
                        onClick = onNextScreen,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("next_screen_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Keyingi ekran"
                        )
                    }
                    IconButton(
                        onClick = onOpenCatalog,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_catalog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.GridView,
                            contentDescription = "100 ekran katalogi",
                            tint = TestCityColors.Blue
                        )
                    }
                    IconButton(
                        onClick = onOpenAudit,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_audit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = "API auditi va kesh",
                            tint = if (dirtyCacheCount > 0) TestCityColors.Blue else TestCityColors.Muted
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        }
    }
}

@Composable
fun TestCityScreenHeader(
    title: String,
    subtitle: String? = null,
    groupBadge: String = "TestCity",
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(27.dp),
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth().padding(bottom = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(
                    Color(0xFF291A68), Color(0xFF7136ED), Color(0xFFAA69F0)
                )))
                .padding(horizontal = 17.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.18f),
                modifier = Modifier.testTag("header_back_button")
            ) {
                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Orqaga",
                        tint = Color.White
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    maxLines = 2
                )
                if(!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = .84f),
                        maxLines = 3
                    )
                }
            }
        }
    }
}

@Composable
fun TestCityPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "primary_action_button"
) {
    val dimens = TestCityTheme.dimens
    val styles = TestCityTheme.styles
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = styles.buttonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = TestCityColors.Blue,
            contentColor = Color.White,
            disabledContainerColor = TestCityColors.Blue.copy(alpha = 0.45f),
            disabledContentColor = Color.White.copy(alpha = 0.8f)
        ),
        contentPadding = PaddingValues(horizontal = dimens.spaceLg, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimens.primaryButtonHeight)
            .padding(vertical = 5.dp)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun TestCitySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "secondary_action_button"
) {
    val dimens = TestCityTheme.dimens
    val styles = TestCityTheme.styles
    Button(
        onClick = onClick,
        shape = styles.buttonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        contentPadding = PaddingValues(horizontal = dimens.spaceLg, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimens.secondaryButtonHeight)
            .padding(vertical = 4.dp)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall
        )
    }
}

@Composable
fun TestCityActionRow(
    title: String,
    subtitle: String? = null,
    iconSymbol: String = "↗",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    testTag: String = "action_row"
) {
    val dimens = TestCityTheme.dimens
    val styles = TestCityTheme.styles
    Surface(
        onClick = onClick,
        shape = styles.rowShape,
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .heightIn(min = dimens.rowMinHeight)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spaceLg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(dimens.iconBoxSize)
                    .clip(styles.iconContainerShape)
                    .background(TestCityColors.SkySoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = iconSymbol,
                    color = TestCityColors.Blue,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "›",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun TestCityOptionRow(
    label: String,
    subtitle: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "option_row"
) {
    val dimens = TestCityTheme.dimens
    val styles = TestCityTheme.styles
    val border = if (selected) styles.selectedBorder else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    val bgColor = if (selected) TestCityColors.SkySelected else MaterialTheme.colorScheme.surface

    Surface(
        onClick = onClick,
        shape = styles.rowShape,
        color = bgColor,
        border = border,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .heightIn(min = dimens.rowMinHeight)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spaceLg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) TestCityColors.Ink else MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TestCityColors.Muted
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Tanlangan",
                    tint = TestCityColors.Blue
                )
            } else {
                Text(
                    text = "○",
                    color = TestCityColors.Muted,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> TestCityChipGroup(
    items: List<T>,
    selectedItem: T,
    labelMapper: (T) -> String = { it.toString() },
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val styles = TestCityTheme.styles
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            val isSelected = item == selectedItem
            Surface(
                onClick = { onSelect(item) },
                shape = styles.chipShape,
                color = if (isSelected) TestCityColors.Navy else MaterialTheme.colorScheme.surface,
                contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(
                    1.dp,
                    if (isSelected) TestCityColors.Navy else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelMapper(item),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun TestCityProgressBar(
    progressFraction: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = Color(0xFFE1E8F3),
    indicatorColor: Color = TestCityColors.Blue
) {
    val animated by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "testcity_progress"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(TestCityTheme.dimens.progressBarHeight)
            .clip(TestCityTheme.styles.pillShape)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(TestCityTheme.styles.pillShape)
                .background(indicatorColor)
        )
    }
}

@Composable
fun TestCityNoteBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = TestCityColors.NoteBg,
        contentColor = TestCityColors.NoteFg,
        shape = TestCityTheme.styles.chipShape,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(14.dp)
        )
    }
}

@Composable
fun TestCityAdBannerPlaceholder(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
            .clip(TestCityTheme.styles.chipShape)
            .background(TestCityColors.AdBg)
            .border(1.dp, TestCityColors.AdBorder, TestCityTheme.styles.chipShape)
            .padding(vertical = 14.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Reklama · sinov joyi",
                style = MaterialTheme.typography.labelSmall,
                color = TestCityColors.AdText
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Moslashuvchan banner joyi (AdMob inline adaptive)",
                style = MaterialTheme.typography.bodySmall,
                color = TestCityColors.AdText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SubjectRowItem(
    subject: SubjectProfile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val familyLabel = when (subject.family) {
        "humanities" -> "Gumanitar"
        "problem" -> "Masala va algoritmlar"
        "science" -> "Tabiiy fanlar"
        "language" -> "Tillar"
        "arts" -> "Amaliy va ijodiy fanlar"
        "economics" -> "Iqtisod"
        else -> subject.family
    }
    val iconSymbol = when (subject.family) {
        "problem" -> "∑"
        "language" -> "Aa"
        "science" -> "⚛"
        "arts" -> "✦"
        "economics" -> "↗"
        else -> "◈"
    }
    val gradesText = if (subject.grades.isNotEmpty()) {
        "${subject.grades.joinToString(", ")}-sinf"
    } else {
        "Profil bo‘yicha"
    }
    TestCityActionRow(
        title = subject.name,
        subtitle = "$familyLabel · $gradesText",
        iconSymbol = iconSymbol,
        onClick = onClick,
        modifier = modifier,
        testTag = "subject_row_${subject.code}"
    )
}

@Composable
fun TestCityBottomNavBar(
    currentKind: String,
    onSelectKind: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    data class NavTab(val label: String, val kind: String, val icon: ImageVector)

    val tabs = listOf(
        NavTab("Bosh", "home", Icons.Default.Home),
        NavTab("Testlar", "testhub", Icons.AutoMirrored.Filled.LibraryBooks),
        NavTab("O‘yinlar", "games", Icons.Default.SportsEsports),
        NavTab("Sertifikat", "certificates", Icons.Default.EmojiEvents),
        NavTab("Profil", "profile", Icons.Default.Person)
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        tabs.forEach { tab ->
            val selected = currentKind == tab.kind
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectKind(tab.kind) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF6C3CEB),
                    selectedTextColor = Color(0xFF6C3CEB),
                    indicatorColor = Color(0xFFF0E8FF),
                    unselectedIconColor = TestCityColors.Muted,
                    unselectedTextColor = TestCityColors.Muted
                ),
                modifier = Modifier.testTag("bottom_nav_${tab.kind}")
            )
        }
    }
}

@Composable
fun LocalFirstInspectorCard(
    state: TestCityUiState,
    onToggleExpanded: () -> Unit,
    onEvictExpiredCache: () -> Unit,
    onSyncDirty: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = TestCityTheme.styles.cardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 18.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpanded() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Storage,
                        contentDescription = null,
                        tint = TestCityColors.Blue,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Local-First Room Kesh · ${state.currentScreen.group}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "${state.activeCacheEntries.size} faol kesh · ${state.offlinePacks.size} offline paket · ${state.dirtyCacheCount} sinxron navbatda",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TestCityPillBadge(
                    text = if (state.isInspectorExpanded) "Yopish" else "Oqim & API"
                )
            }

            if (state.isInspectorExpanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Holat: ${state.currentApiStatus}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TestCityColors.Blue
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Oqim: ${state.currentRouteFlow}",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "API Shartnomalari:",
                    style = MaterialTheme.typography.labelMedium
                )
                state.currentApiContracts.forEach { endpoint ->
                    Surface(
                        color = TestCityColors.Paper,
                        shape = TestCityTheme.styles.chipShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                    ) {
                        Text(
                            text = endpoint,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TestCitySecondaryButton(
                        text = "TTL Tozalash",
                        onClick = onEvictExpiredCache,
                        modifier = Modifier.weight(1f),
                        testTag = "evict_expired_cache_button"
                    )
                    TestCitySecondaryButton(
                        text = "Sinxronlash (${state.dirtyCacheCount})",
                        onClick = onSyncDirty,
                        modifier = Modifier.weight(1f),
                        testTag = "sync_local_first_button"
                    )
                }
            }
        }
    }
}
