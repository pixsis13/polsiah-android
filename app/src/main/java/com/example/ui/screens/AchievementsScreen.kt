package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.PlayerProfile
import com.example.game.AchievementDefinition
import com.example.game.GameCatalog
import com.example.game.GameEngine
import com.example.game.SkinCatalog
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCoinCanvas
import com.example.ui.components.PixelNumberText
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelProgressBar
import com.example.ui.components.PixelRarityChip
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EnergyGreen
import com.example.ui.theme.PixelBorderLight
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBlack
import com.example.ui.theme.VaultNavy

@Composable
fun AchievementsScreen(
    profile: PlayerProfile,
    isDailyAvailable: Boolean,
    nextDailyDay: Int,
    onClaimDailyReward: () -> Unit,
    onClaimAchievement: (AchievementDefinition) -> Unit
) {
    val claimedCount = profile.claimedAchievementIds.size
    val totalCount = GameCatalog.achievements.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = CoinGold, modifier = Modifier.size(26.dp))
                        Text("دستاوردها و پاداش‌ها", style = MaterialTheme.typography.titleLarge, color = CoinGold)
                    }
                    PixelRarityChip(label = "$claimedCount / $totalCount", color = EnergyGreen)
                }
            }

            // Daily Login Banner
            item {
                val todayReward = GameCatalog.dailyRewards[nextDailyDay - 1]
                PixelPanel(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = VaultNavy,
                    borderColor = if (isDailyAvailable) EnergyGreen else PixelBorderLight,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = CoinGold, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "پاداش ورود روزانه (${todayReward.titleFa})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "+${formatCompactNumber(todayReward.coins)} سکه و +${todayReward.diamonds} الماس" +
                                    if (todayReward.fullEnergyRefill) " + شارژ کامل انرژی" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DiamondCyan
                            )
                            Text(
                                text = "زنجیره ورود: ${profile.dailyStreak} روز متوالی",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        PixelButton(
                            onClick = onClaimDailyReward,
                            enabled = isDailyAvailable,
                            backgroundColor = EnergyGreen,
                            contentColor = VaultBlack,
                            borderColor = Color(0xFFB7FFBF),
                            testTag = "claim_daily_achievement_tab"
                        ) {
                            Text(
                                text = if (isDailyAvailable) "دریافت" else "گرفته شد",
                                color = if (isDailyAvailable) VaultBlack else TextSecondary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            items(GameCatalog.achievements, key = { it.id }) { ach ->
                val isClaimed = profile.claimedAchievementIds.contains(ach.id)
                val currentVal = GameEngine.metricValue(profile, ach.metric)
                val progress = (currentVal.toFloat() / ach.target.toFloat()).coerceIn(0f, 1f)
                val canClaim = !isClaimed && currentVal >= ach.target
                val bonusSkin = ach.rewardSkinId?.let { SkinCatalog.getById(it) }

                PixelPanel(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = VaultNavy,
                    borderColor = when {
                        isClaimed -> EnergyGreen.copy(alpha = 0.5f)
                        canClaim -> CoinGold
                        else -> PixelBorderLight
                    },
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = ach.titleFa,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isClaimed) EnergyGreen else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = ach.descriptionFa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                            if (bonusSkin != null) {
                                PixelCoinCanvas(skin = bonusSkin, coinSize = 44.dp, showAura = true)
                            }
                        }

                        PixelProgressBar(
                            progress = progress,
                            fillColor = if (isClaimed || canClaim) EnergyGreen else CoinGold,
                            height = 14.dp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                PixelNumberText(
                                    text = "${formatCompactNumber(currentVal.coerceAtMost(ach.target))} / ${formatCompactNumber(ach.target)}",
                                    color = TextSecondary,
                                    fontSize = 12
                                )
                                val rewardDesc = "+${formatCompactNumber(ach.rewardCoins)} سکه • +${ach.rewardDiamonds} 💎" +
                                    if (bonusSkin != null) " • اسکین ${bonusSkin.nameFa}" else ""
                                Text(
                                    text = rewardDesc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoinGold
                                )
                            }

                            when {
                                isClaimed -> {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EnergyGreen, modifier = Modifier.size(18.dp))
                                        Text("تکمیل شد", style = MaterialTheme.typography.labelLarge, color = EnergyGreen)
                                    }
                                }
                                canClaim -> {
                                    PixelButton(
                                        onClick = { onClaimAchievement(ach) },
                                        backgroundColor = CoinGold,
                                        contentColor = VaultBlack,
                                        testTag = "claim_ach_${ach.id}",
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("دریافت پاداش", color = VaultBlack, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                                else -> {
                                    PixelRarityChip(label = "در جریان", color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
