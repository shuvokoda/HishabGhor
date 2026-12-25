package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.PartySummary
import com.example.data.model.PartyType
import com.example.ui.strings.AppStrings
import com.example.ui.strings.firstLetterAvatar
import com.example.ui.strings.formatRelativeDate
import com.example.ui.strings.formatTaka
import com.example.ui.strings.toLocalizedDigits
import com.example.ui.theme.CalmAvatarTones
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.NumberTextStyle
import com.example.ui.viewmodel.MainTab

/** Subtle press-scale feedback for thumb-friendly glass cards and action buttons */
@Composable
fun Modifier.calmPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pressScale"
    )
    return this.scale(scale)
}

@Composable
fun HishabTopHeader(
    strings: AppStrings,
    language: AppLanguage,
    subtitle: String? = null,
    isPinProtected: Boolean = false,
    settingsBadgeCount: Int = 0,
    onToggleLanguage: () -> Unit,
    onOpenSettings: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(15.dp),
                        ambientColor = colors.heroStart.copy(alpha = 0.25f),
                        spotColor = colors.heroEnd.copy(alpha = 0.35f)
                    )
                    .clip(RoundedCornerShape(15.dp))
                    .background(Brush.linearGradient(listOf(colors.heroStart, colors.heroEnd)))
                    .border(1.dp, Color.White.copy(alpha = 0.38f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = strings.appTitle,
                    tint = colors.heroGlowMint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = colors.inkPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isPinProtected) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.creditTint)
                                .border(0.8.dp, colors.creditBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = strings.pinProtectedBadge,
                                tint = colors.credit,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
                Text(
                    text = subtitle ?: strings.appSubtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Frosted Glass বাংলা / EN Toggle Pill
            GlassCard(
                shape = RoundedCornerShape(50),
                alphaTop = 0.90f,
                alphaBottom = 0.72f,
                elevation = 4.dp,
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onToggleLanguage)
                    .testTag("language_toggle_button")
            ) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = colors.teal,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (language == AppLanguage.BN) "বাং/EN" else "EN/বাং",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = colors.tealDeep
                        )
                    )
                }
            }

            if (onOpenSettings != null) {
                Box(contentAlignment = Alignment.Center) {
                    GlassCard(
                        shape = CircleShape,
                        alphaTop = 0.90f,
                        alphaBottom = 0.72f,
                        elevation = 4.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(onClick = onOpenSettings)
                            .testTag("header_settings_button")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.matchParentSize()) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = strings.settingsPanelTitle,
                                tint = colors.inkPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    if (settingsBadgeCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 4.dp, end = 4.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(colors.debit)
                                .border(1.5.dp, Color.White, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PartyAvatar(
    name: String,
    colorIndex: Int,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val tone = CalmAvatarTones[kotlin.math.abs(colorIndex) % CalmAvatarTones.size]
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(tone.background, tone.background.copy(alpha = 0.72f))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = firstLetterAvatar(name),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = HindSiliguriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.42f).sp,
                color = tone.content
            )
        )
    }
}

@Composable
fun PartySummaryCard(
    summary: PartySummary,
    strings: AppStrings,
    useBanglaDigits: Boolean,
    currencySymbol: String = "৳",
    hideAmounts: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val balance = summary.netBalance

    val badgeText = when {
        balance > 0.0 -> strings.receivableBadge
        balance < 0.0 -> strings.payableBadge
        else -> strings.settledBadge
    }
    val badgeColor = when {
        balance > 0.0 -> colors.credit
        balance < 0.0 -> colors.debit
        else -> colors.inkMuted
    }
    val badgeBg = when {
        balance > 0.0 -> colors.creditTint
        balance < 0.0 -> colors.debitTint
        else -> colors.subtleSurface
    }

    val lastTimeText = summary.lastTxTimestamp?.let {
        formatRelativeDate(it, strings, useBanglaDigits)
    } ?: strings.noTransactionsYet

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        alphaTop = 0.88f,
        alphaBottom = 0.70f,
        elevation = 5.dp,
        modifier = modifier
            .fillMaxWidth()
            .calmPressScale(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = colors.teal.copy(alpha = 0.14f)),
                onClick = onClick
            )
            .testTag("party_card_${summary.party.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PartyAvatar(
                name = summary.party.name,
                colorIndex = summary.party.avatarColorIndex,
                size = 48.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = summary.party.name,
                        style = MaterialTheme.typography.titleMedium.copy(color = colors.inkPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (summary.party.type == PartyType.SUPPLIER) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.tealSoft)
                                .border(0.7.dp, colors.tealTint, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = strings.supplierLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = colors.teal,
                                    fontSize = 10.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                val subtitle = if (!summary.lastTxNote.isNullOrBlank()) {
                    "${summary.lastTxNote} • $lastTimeText"
                } else {
                    val phoneDisplay = summary.party.phone.ifBlank { strings.noTransactionsYet }
                        .toLocalizedDigits(useBanglaDigits)
                    "$phoneDisplay • $lastTimeText"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (hideAmounts) "$currencySymbol ••••" else formatTaka(
                        amount = kotlin.math.abs(balance),
                        useBanglaDigits = useBanglaDigits,
                        currencySymbol = currencySymbol
                    ),
                    style = NumberTextStyle.copy(
                        fontSize = 16.sp,
                        color = badgeColor
                    )
                )
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg)
                        .border(0.7.dp, badgeColor.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = badgeColor,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingBottomNavBar(
    activeTab: MainTab,
    strings: AppStrings,
    onSelectTab: (MainTab) -> Unit,
    onQuickAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(
            shape = RoundedCornerShape(28.dp),
            alphaTop = 0.92f,
            alphaBottom = 0.78f,
            elevation = 14.dp,
            borderWidth = 1.3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomNavItem(
                    label = strings.navHome,
                    selected = activeTab == MainTab.HOME,
                    selectedIcon = Icons.Rounded.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    onClick = { onSelectTab(MainTab.HOME) },
                    testTag = "nav_home",
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = strings.navParties,
                    selected = activeTab == MainTab.PARTIES,
                    selectedIcon = Icons.Rounded.Group,
                    unselectedIcon = Icons.Outlined.Group,
                    onClick = { onSelectTab(MainTab.PARTIES) },
                    testTag = "nav_parties",
                    modifier = Modifier.weight(1f)
                )
                // Glowing Sapphire-Cyan Center Quick Entry Button
                val addInteraction = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .calmPressScale(addInteraction, 0.90f)
                        .clickable(
                            interactionSource = addInteraction,
                            indication = null,
                            onClick = onQuickAddClick
                        )
                        .padding(vertical = 2.dp)
                        .testTag("nav_quick_add"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .shadow(
                                elevation = 10.dp,
                                shape = CircleShape,
                                ambientColor = colors.heroEnd.copy(alpha = 0.40f),
                                spotColor = colors.heroGlowCyan.copy(alpha = 0.45f)
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart))
                            )
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(
                                    listOf(colors.heroGlowMint.copy(alpha = 0.85f), Color.White.copy(alpha = 0.45f))
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.navQuickAdd,
                            tint = Color.White,
                            modifier = Modifier.size(29.dp)
                        )
                    }
                }
                BottomNavItem(
                    label = strings.navReports,
                    selected = activeTab == MainTab.REPORTS,
                    selectedIcon = Icons.Rounded.Assessment,
                    unselectedIcon = Icons.Outlined.Assessment,
                    onClick = { onSelectTab(MainTab.REPORTS) },
                    testTag = "nav_reports",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors
    val tint by animateColorAsState(
        targetValue = if (selected) colors.teal else colors.inkMuted,
        label = "navTint"
    )
    val bg by animateColorAsState(
        targetValue = if (selected) colors.tealTint.copy(alpha = 0.65f) else Color.Transparent,
        label = "navBg"
    )

    Box(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(23.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = tint,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmptyLedgerState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_khata)
    } else {
        null
    }
    GlassCard(
        shape = RoundedCornerShape(26.dp),
        alphaTop = 0.85f,
        alphaBottom = 0.65f,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = R.drawable.img_empty_khata,
                contentDescription = title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(180.dp)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(20.dp))
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary),
                textAlign = TextAlign.Center
            )
        }
    }
}
