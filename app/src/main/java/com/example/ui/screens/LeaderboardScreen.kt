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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LeaderboardEntry
import com.example.data.LeaderboardSort
import com.example.game.GameCatalog
import com.example.game.SkinCatalog
import com.example.ui.UiState
import com.example.ui.components.PixelCoinCanvas
import com.example.ui.components.PixelNumberText
import com.example.ui.components.PixelPanel
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.BlackMoneyCrimson
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EnergyGreen
import com.example.ui.theme.PixelBorderLight
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBlack
import com.example.ui.theme.VaultNavy
import com.example.ui.theme.VaultSurface

@Composable
fun LeaderboardScreen(
    currentUserId: String,
    activeSort: LeaderboardSort,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    onSelectSort: (LeaderboardSort) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "جدول رده‌بندی",
                    tint = CoinGold,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = "جدول رده‌بندی بازیکنان",
                    style = MaterialTheme.typography.titleLarge,
                    color = CoinGold
                )
            }

            // Sort Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LeaderboardSort.entries.forEach { sort ->
                    val selected = activeSort == sort
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (selected) CoinGold else VaultSurface, RectangleShape)
                            .border(1.5.dp, if (selected) Color.White else PixelBorderLight, RectangleShape)
                            .clickable { onSelectSort(sort) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = sort.titleFa,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) VaultBlack else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            when (leaderboardState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CoinGold)
                    }
                }
                is UiState.Error -> {
                    PixelPanel(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = BlackMoneyCrimson.copy(alpha = 0.16f),
                        borderColor = BlackMoneyCrimson
                    ) {
                        Text(
                            text = leaderboardState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                is UiState.Success -> {
                    val entries = leaderboardState.data
                    if (entries.isEmpty()) {
                        PixelPanel(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = VaultNavy
                        ) {
                            Text(
                                text = "هنوز بازیکنی ثبت نشده است. اولین نفر باش!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            itemsIndexed(entries, key = { _, item -> item.userId }) { index, entry ->
                                val rankPos = index + 1
                                val isMe = entry.userId == currentUserId
                                val skin = SkinCatalog.getById(entry.equippedSkinId)
                                val playerRank = GameCatalog.rankForCoins(entry.totalCoins)

                                val medalColor = when (rankPos) {
                                    1 -> CoinGold
                                    2 -> Color(0xFFE2E8F0)
                                    3 -> Color(0xFFCD7F32)
                                    else -> TextSecondary
                                }

                                PixelPanel(
                                    modifier = Modifier.fillMaxWidth(),
                                    backgroundColor = if (isMe) EnergyGreen.copy(alpha = 0.12f) else VaultNavy,
                                    borderColor = when {
                                        isMe -> EnergyGreen
                                        rankPos <= 3 -> medalColor
                                        else -> PixelBorderLight
                                    },
                                    contentPadding = PaddingValues(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            PixelNumberText(
                                                text = "#$rankPos",
                                                color = medalColor,
                                                fontSize = if (rankPos <= 3) 17 else 14,
                                                modifier = Modifier.width(38.dp)
                                            )
                                            PixelCoinCanvas(
                                                skin = skin,
                                                coinSize = 42.dp,
                                                showAura = rankPos <= 3
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (isMe) "${entry.displayName} (شما)" else entry.displayName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = if (isMe) EnergyGreen else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${playerRank.titleFa} • ${entry.unlockedSkinsCount} اسکین",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            val metricText = when (activeSort) {
                                                LeaderboardSort.TOTAL_COINS -> formatCompactNumber(entry.totalCoins)
                                                LeaderboardSort.DIAMONDS -> "${formatCompactNumber(entry.diamonds)} 💎"
                                                LeaderboardSort.SKINS -> "${entry.unlockedSkinsCount}/108"
                                            }
                                            val metricColor = when (activeSort) {
                                                LeaderboardSort.TOTAL_COINS -> CoinGold
                                                LeaderboardSort.DIAMONDS -> DiamondCyan
                                                LeaderboardSort.SKINS -> BlackMoneyCrimson
                                            }
                                            PixelNumberText(
                                                text = metricText,
                                                color = metricColor,
                                                fontSize = 14
                                            )
                                            Text(
                                                text = "${formatCompactNumber(entry.totalTaps)} کلیک",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
