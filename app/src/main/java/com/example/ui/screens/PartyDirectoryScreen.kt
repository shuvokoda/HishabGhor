package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.PartySummary
import com.example.data.model.PartyType
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.GlassCard
import com.example.ui.components.HishabTopHeader
import com.example.ui.components.PartySummaryCard
import com.example.ui.strings.AppStrings
import com.example.ui.strings.formatTaka
import com.example.ui.strings.toLocalizedDigits
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.NumberTextStyle

@Composable
fun PartyDirectoryScreen(
    strings: AppStrings,
    language: AppLanguage,
    useBanglaDigits: Boolean,
    currencySymbol: String,
    isPinProtected: Boolean,
    directoryTab: PartyType,
    parties: List<PartySummary>,
    onToggleLanguage: () -> Unit,
    onSelectDirectoryTab: (PartyType) -> Unit,
    onOpenParty: (Long) -> Unit,
    onAddPartyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors
    val netTotal = parties.sumOf { it.netBalance }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 178.dp)
        ) {
            item {
                HishabTopHeader(
                    strings = strings,
                    language = language,
                    subtitle = if (directoryTab == PartyType.CUSTOMER) strings.customersTab else strings.suppliersTab,
                    isPinProtected = isPinProtected,
                    onToggleLanguage = onToggleLanguage
                )
            }

            // Frosted Glass Segmented Switch: কাস্টমার | সাপ্লায়ার
            item {
                GlassCard(
                    shape = RoundedCornerShape(20.dp),
                    alphaTop = 0.72f,
                    alphaBottom = 0.56f,
                    elevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val isCust = directoryTab == PartyType.CUSTOMER
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(
                                    if (isCust) Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart))
                                    else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable { onSelectDirectoryTab(PartyType.CUSTOMER) }
                                .testTag("directory_tab_customer"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.customersTab,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (isCust) Color.White else colors.inkSecondary,
                                    fontWeight = if (isCust) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(
                                    if (!isCust) Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart))
                                    else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable { onSelectDirectoryTab(PartyType.SUPPLIER) }
                                .testTag("directory_tab_supplier"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.suppliersTab,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (!isCust) Color.White else colors.inkSecondary,
                                    fontWeight = if (!isCust) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }

            // Glass summary strip
            item {
                Spacer(modifier = Modifier.height(6.dp))
                GlassCard(
                    shape = RoundedCornerShape(18.dp),
                    alphaTop = 0.86f,
                    alphaBottom = 0.68f,
                    elevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val countStr = parties.size.toString().toLocalizedDigits(useBanglaDigits)
                        val labelType = if (directoryTab == PartyType.CUSTOMER) strings.customersTab else strings.suppliersTab
                        Text(
                            text = "${strings.totalLabel} $labelType: $countStr ${strings.countSuffix}".trim(),
                            style = MaterialTheme.typography.titleSmall.copy(color = colors.tealDeep)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val badgeColor = when {
                                netTotal > 0 -> colors.credit
                                netTotal < 0 -> colors.debit
                                else -> colors.inkSecondary
                            }
                            val status = when {
                                netTotal > 0 -> strings.receivableBadge
                                netTotal < 0 -> strings.payableBadge
                                else -> strings.settledBadge
                            }
                            Text(
                                text = formatTaka(kotlin.math.abs(netTotal), useBanglaDigits, currencySymbol = currencySymbol),
                                style = NumberTextStyle.copy(fontSize = 17.sp, color = badgeColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "($status)",
                                style = MaterialTheme.typography.labelMedium.copy(color = badgeColor)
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
                        onClick = { onOpenParty(summary.party.id) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Glossy floating gradient button above bottom navigation bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 104.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = colors.heroStart.copy(alpha = 0.25f),
                        spotColor = colors.heroEnd.copy(alpha = 0.35f)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(colors.heroEnd, colors.heroStart)))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.35f),
                        RoundedCornerShape(20.dp)
                    )
                    .clickable(onClick = onAddPartyClick)
                    .testTag("add_party_floating_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.addPartyButton,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
