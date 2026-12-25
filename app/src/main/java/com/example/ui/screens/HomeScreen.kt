package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.DashboardSummary
import com.example.data.model.HomeFilter
import com.example.data.model.PartySummary
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassQuickActionTile
import com.example.ui.components.HishabTopHeader
import com.example.ui.components.PartySummaryCard
import com.example.ui.strings.AppStrings
import com.example.ui.strings.formatTaka
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.NumberTextStyle

@Composable
fun HomeScreen(
    strings: AppStrings,
    language: AppLanguage,
    shopName: String,
    useBanglaDigits: Boolean,
    currencySymbol: String,
    isPinProtected: Boolean,
    settingsBadgeCount: Int = 0,
    balancesHidden: Boolean,
    dashboard: DashboardSummary,
    searchQuery: String,
    activeFilter: HomeFilter,
    parties: List<PartySummary>,
    onToggleLanguage: () -> Unit,
    onOpenSettings: (() -> Unit)? = null,
    onToggleBalancesHidden: () -> Unit,
    onQuickAddParty: () -> Unit,
    onQuickCashSale: () -> Unit,
    onQuickExpense: () -> Unit,
    onOpenReports: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (HomeFilter) -> Unit,
    onOpenParty: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 118.dp)
    ) {
        item {
            HishabTopHeader(
                strings = strings,
                language = language,
                subtitle = shopName,
                isPinProtected = isPinProtected,
                settingsBadgeCount = settingsBadgeCount,
                onToggleLanguage = onToggleLanguage,
                onOpenSettings = onOpenSettings
            )
        }

        // Breathtaking Glossy Sapphire-Aurora Hero Balance Card with Tap-to-Reveal pill
        item {
            GlassHeroSummaryCard(
                dashboard = dashboard,
                strings = strings,
                useBanglaDigits = useBanglaDigits,
                currencySymbol = currencySymbol,
                balancesHidden = balancesHidden,
                onToggleBalancesHidden = onToggleBalancesHidden,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        // bKash-inspired glossy 4-tile Quick Actions Grid
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = strings.quickActionsTitle,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassQuickActionTile(
                    icon = Icons.Rounded.PersonAddAlt1,
                    label = strings.quickAddParty,
                    gradientStart = colors.heroEnd,
                    gradientEnd = colors.heroStart,
                    testTag = "quick_action_add_party",
                    onClick = onQuickAddParty,
                    modifier = Modifier.weight(1f)
                )
                GlassQuickActionTile(
                    icon = Icons.Rounded.Storefront,
                    label = strings.quickCashSale,
                    gradientStart = Color(0xFF10B981),
                    gradientEnd = Color(0xFF047857),
                    testTag = "quick_action_sale",
                    onClick = onQuickCashSale,
                    modifier = Modifier.weight(1f)
                )
                GlassQuickActionTile(
                    icon = Icons.Rounded.ReceiptLong,
                    label = strings.quickExpense,
                    gradientStart = Color(0xFFF43F5E),
                    gradientEnd = Color(0xFFBE123C),
                    testTag = "quick_action_expense",
                    onClick = onQuickExpense,
                    modifier = Modifier.weight(1f)
                )
                GlassQuickActionTile(
                    icon = Icons.Rounded.Assessment,
                    label = strings.quickReport,
                    gradientStart = Color(0xFFF59E0B),
                    gradientEnd = Color(0xFFB45309),
                    testTag = "quick_action_report",
                    onClick = onOpenReports,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Frosted Glass Search bar
        item {
            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(
                shape = RoundedCornerShape(20.dp),
                alphaTop = 0.88f,
                alphaBottom = 0.72f,
                elevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = strings.searchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium.copy(color = colors.inkMuted)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = colors.teal
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = colors.inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.teal.copy(alpha = 0.55f),
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
            }
        }

        // Glossy Filter Pills
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filterItems = listOf(
                    HomeFilter.ALL to strings.filterAll,
                    HomeFilter.RECEIVABLE to strings.filterReceivable,
                    HomeFilter.PAYABLE to strings.filterPayable,
                    HomeFilter.SUPPLIER to strings.filterSupplier
                )
                filterItems.forEach { (filter, label) ->
                    val selected = activeFilter == filter
                    val activeBrush = when (filter) {
                        HomeFilter.RECEIVABLE -> Brush.linearGradient(listOf(colors.credit, Color(0xFF047857)))
                        HomeFilter.PAYABLE -> Brush.linearGradient(listOf(colors.debit, Color(0xFFBE123C)))
                        else -> Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart))
                    }
                    val textColor = when {
                        selected -> Color.White
                        filter == HomeFilter.RECEIVABLE -> colors.credit
                        filter == HomeFilter.PAYABLE -> colors.debit
                        else -> colors.inkSecondary
                    }
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) activeBrush
                                else Brush.linearGradient(
                                    listOf(Color.White.copy(alpha = 0.86f), Color.White.copy(alpha = 0.65f))
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.90f),
                                shape = RoundedCornerShape(50)
                            )
                            .clickable { onFilterChange(filter) }
                            .padding(horizontal = 18.dp)
                            .testTag("filter_${filter.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = textColor,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (parties.isEmpty()) {
            item {
                EmptyLedgerState(
                    title = strings.emptyPartiesTitle,
                    subtitle = strings.emptyPartiesSub
                )
            }
        } else {
            items(parties, key = { it.party.id }) { summary ->
                PartySummaryCard(
                    summary = summary,
                    strings = strings,
                    useBanglaDigits = useBanglaDigits,
                    currencySymbol = currencySymbol,
                    hideAmounts = balancesHidden,
                    onClick = { onOpenParty(summary.party.id) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun GlassHeroSummaryCard(
    dashboard: DashboardSummary,
    strings: AppStrings,
    useBanglaDigits: Boolean,
    currencySymbol: String,
    balancesHidden: Boolean,
    onToggleBalancesHidden: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors
    val heroGradient = Brush.linearGradient(
        colors = listOf(colors.heroStart, colors.heroMid, colors.heroEnd),
        start = Offset(0f, 0f),
        end = Offset(900f, 650f)
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.45f),
            colors.heroGlowCyan.copy(alpha = 0.35f),
            colors.heroGlowMint.copy(alpha = 0.28f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = colors.heroStart.copy(alpha = 0.30f),
                spotColor = colors.heroEnd.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(heroGradient)
            .border(1.3.dp, rimBrush, RoundedCornerShape(28.dp))
            .drawBehind {
                // Luminous aurora glass orbs inside the sapphire hero
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(colors.heroGlowCyan.copy(alpha = 0.34f), Color.Transparent),
                        center = Offset(size.width * 0.90f, size.height * 0.14f),
                        radius = size.minDimension * 0.72f
                    ),
                    radius = size.minDimension * 0.72f,
                    center = Offset(size.width * 0.90f, size.height * 0.14f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(colors.heroGlowMint.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(size.width * 0.08f, size.height * 0.92f),
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width * 0.08f, size.height * 0.92f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(colors.heroGlowIndigo.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.45f, size.height * 0.0f),
                        radius = size.minDimension * 0.50f
                    ),
                    radius = size.minDimension * 0.50f,
                    center = Offset(size.width * 0.45f, size.height * 0.0f)
                )
            }
            .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // bKash-style Tap-to-Reveal / Hide Balance pill at top
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = colors.heroGlowMint,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = strings.todayNetCash,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = colors.onTealMuted,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                        .clickable(onClick = onToggleBalancesHidden)
                        .padding(horizontal = 12.dp)
                        .testTag("balance_privacy_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (balancesHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (balancesHidden) strings.tapToViewBalance else strings.tapToHideBalance,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedContent(
                targetState = balancesHidden,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "heroCashAnim"
            ) { hidden ->
                Text(
                    text = if (hidden) "$currencySymbol • • • • •" else formatTaka(
                        amount = dashboard.todayNetCash,
                        useBanglaDigits = useBanglaDigits,
                        showPlusSign = true,
                        currencySymbol = currencySymbol
                    ),
                    style = NumberTextStyle.copy(
                        fontSize = 31.sp,
                        color = Color.White
                    ),
                    maxLines = 1,
                    modifier = Modifier.clickable(onClick = onToggleBalancesHidden)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(12.dp))

            // Inner frosted glass pods: মোট পাবো & মোট দিবো
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.08f))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 13.dp, vertical = 11.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(colors.heroGlowMint.copy(alpha = 0.26f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = null,
                                    tint = colors.heroGlowMint,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = strings.totalReceivable,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = colors.onTealMuted,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = if (balancesHidden) "$currencySymbol ••••" else formatTaka(
                                dashboard.totalReceivable,
                                useBanglaDigits,
                                currencySymbol = currencySymbol
                            ),
                            style = NumberTextStyle.copy(
                                fontSize = 21.sp,
                                color = Color(0xFFA7F3D0)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.08f))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 13.dp, vertical = 11.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFDA4AF).copy(alpha = 0.26f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = null,
                                    tint = Color(0xFFFDA4AF),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = strings.totalPayable,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = colors.onTealMuted,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = if (balancesHidden) "$currencySymbol ••••" else formatTaka(
                                dashboard.totalPayable,
                                useBanglaDigits,
                                currencySymbol = currencySymbol
                            ),
                            style = NumberTextStyle.copy(
                                fontSize = 21.sp,
                                color = Color(0xFFFFD6DF)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
