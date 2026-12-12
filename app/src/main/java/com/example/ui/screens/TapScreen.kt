package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.PlayerProfile
import com.example.game.CoinSkin
import com.example.game.ComputedPlayerStats
import com.example.game.GameCatalog
import com.example.ui.TapBurstEvent
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCoinCanvas
import com.example.ui.components.PixelNumberText
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelProgressBar
import com.example.ui.components.PixelRarityChip
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.BlackMoneyCrimson
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.EnergyGreen
import com.example.ui.theme.PixelBorderLight
import com.example.ui.theme.PixelFontFamily
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBlack
import com.example.ui.theme.VaultNavy
import com.example.ui.theme.VaultSurface
import kotlinx.coroutines.delay

@Composable
fun TapScreen(
    profile: PlayerProfile,
    stats: ComputedPlayerStats,
    secondsUntilNextEnergy: Int,
    tapBursts: List<TapBurstEvent>,
    droppedSkinModal: CoinSkin?,
    isDailyAvailable: Boolean,
    nextDailyDay: Int,
    onCoinTap: () -> Unit,
    onDismissDroppedSkin: () -> Unit,
    onEquipSkin: (String) -> Unit,
    onClaimDailyReward: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var showDailyDialog by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }

    val coinScale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1.0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 700f),
        label = "coinScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "coinShine")
    val shinePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shine"
    )

    val rank = GameCatalog.rankForCoins(profile.totalCoins)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top HUD: Coins, Diamonds, Rank & Daily Reward Button
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelPanel(
                        modifier = Modifier.weight(1f),
                        backgroundColor = VaultNavy,
                        borderColor = CoinGold,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = "سکه",
                                tint = CoinGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = "سکه",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                PixelNumberText(
                                    text = formatCompactNumber(profile.coins),
                                    color = CoinGold,
                                    fontSize = 17
                                )
                            }
                        }
                    }

                    PixelPanel(
                        modifier = Modifier.weight(0.85f),
                        backgroundColor = VaultNavy,
                        borderColor = DiamondCyan,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Diamond,
                                contentDescription = "الماس",
                                tint = DiamondCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = "الماس",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                PixelNumberText(
                                    text = formatCompactNumber(profile.diamonds),
                                    color = DiamondCyan,
                                    fontSize = 17
                                )
                            }
                        }
                    }
                }

                // Rank & Daily Reward Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelPanel(
                        backgroundColor = VaultSurface,
                        borderColor = PixelBorderLight,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PixelNumberText(
                                text = "LV.${rank.level}",
                                color = CoinGold,
                                fontSize = 12
                            )
                            Text(
                                text = rank.titleFa,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    PixelButton(
                        onClick = { showDailyDialog = true },
                        backgroundColor = if (isDailyAvailable) EnergyGreen else VaultSurface,
                        contentColor = if (isDailyAvailable) VaultBlack else TextSecondary,
                        borderColor = if (isDailyAvailable) Color(0xFFB7FFBF) else PixelBorderLight,
                        testTag = "daily_reward_button",
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = "پاداش روزانه",
                            tint = if (isDailyAvailable) VaultBlack else CoinGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isDailyAvailable) "پاداش روزانه!" else "روز $nextDailyDay",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isDailyAvailable) VaultBlack else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Center Coin Stage + Active Skin Ability Pill + Floating Popups
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                PixelPanel(
                    backgroundColor = VaultNavy.copy(alpha = 0.9f),
                    borderColor = stats.equippedSkin.rarity.color,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stats.equippedSkin.nameFa,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            PixelRarityChip(
                                label = stats.equippedSkin.rarity.titleFa,
                                color = stats.equippedSkin.rarity.color
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stats.equippedSkin.abilityTextFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = stats.equippedSkin.rarity.color,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(250.dp)
                        .testTag("tap_coin_button")
                        .pointerInput(profile.energy > 0) {
                            detectTapGestures(
                                onPress = {
                                    isPressed = true
                                    try {
                                        awaitRelease()
                                    } finally {
                                        isPressed = false
                                    }
                                },
                                onTap = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCoinTap()
                                }
                            )
                        }
                ) {
                    PixelCoinCanvas(
                        skin = stats.equippedSkin,
                        coinSize = 224.dp,
                        showAura = true,
                        shinePhase = shinePhase,
                        modifier = Modifier.scale(coinScale)
                    )

                    // Floating tap popups
                    tapBursts.forEachIndexed { idx, burst ->
                        FloatingTapBadge(
                            burst = burst,
                            horizontalSeed = ((burst.id % 5) - 2).toInt() * 24,
                            verticalSeed = idx * 8
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quick live probabilities
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "+${stats.effectiveCoinsPerTap} سکه/کلیک",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoinGold
                    )
                    Text(
                        text = "شانس الماس: ${String.format("%.2f%%", stats.diamondDropChance * 100)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DiamondCyan
                    )
                    Text(
                        text = "شانس اسکین: ${String.format("%.3f%%", stats.skinDropChance * 100)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BlackMoneyCrimson
                    )
                }
            }

            // Bottom Slow Energy Panel
            PixelPanel(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = VaultNavy,
                borderColor = if (profile.energy > 0) EnergyGreen else BlackMoneyCrimson,
                contentPadding = PaddingValues(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "انرژی",
                                tint = EnergyGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "انرژی خزانه",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        PixelNumberText(
                            text = "${profile.energy} / ${stats.maxEnergy}",
                            color = EnergyGreen,
                            fontSize = 15
                        )
                    }

                    PixelProgressBar(
                        progress = if (stats.maxEnergy > 0) profile.energy.toFloat() / stats.maxEnergy.toFloat() else 0f,
                        fillColor = if (profile.energy > 0) EnergyGreen else BlackMoneyCrimson,
                        height = 18.dp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val timerText = if (profile.energy >= stats.maxEnergy) {
                            "پر شده"
                        } else {
                            String.format("00:%02d تا +1 انرژی", secondsUntilNextEnergy)
                        }
                        Text(
                            text = if (profile.energy >= stats.maxEnergy) "مخزن انرژی کامل است" else "بازیابی آهسته: هر ${String.format("%.1f", stats.regenSecondsPerEnergy)} ثانیه ۱ واحد",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        PixelNumberText(
                            text = if (profile.energy >= stats.maxEnergy) "MAX" else String.format("00:%02d", secondsUntilNextEnergy),
                            color = if (profile.energy >= stats.maxEnergy) CoinGold else DiamondCyan,
                            fontSize = 13
                        )
                    }
                }
            }
        }
    }

    // Rare Skin Drop Celebration Modal
    if (droppedSkinModal != null) {
        Dialog(onDismissRequest = onDismissDroppedSkin) {
            PixelPanel(
                backgroundColor = VaultNavy,
                borderColor = droppedSkinModal.rarity.color,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "اسکین کمیاب شکار شد!",
                        style = MaterialTheme.typography.titleLarge,
                        color = CoinGold
                    )
                    PixelCoinCanvas(skin = droppedSkinModal, coinSize = 120.dp)
                    Text(
                        text = droppedSkinModal.nameFa,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    PixelRarityChip(
                        label = droppedSkinModal.rarity.titleFa,
                        color = droppedSkinModal.rarity.color
                    )
                    Text(
                        text = droppedSkinModal.abilityTextFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = droppedSkinModal.rarity.color,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PixelButton(
                            onClick = {
                                onEquipSkin(droppedSkinModal.id)
                                onDismissDroppedSkin()
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "equip_dropped_skin_button"
                        ) {
                            Text("تجهیز فوری", color = VaultBlack, style = MaterialTheme.typography.labelLarge)
                        }
                        PixelButton(
                            onClick = onDismissDroppedSkin,
                            backgroundColor = VaultSurface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            borderColor = PixelBorderLight,
                            modifier = Modifier.weight(0.7f)
                        ) {
                            Text("بستن", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    // 7-Day Daily Login Reward Modal
    if (showDailyDialog) {
        Dialog(onDismissRequest = { showDailyDialog = false }) {
            PixelPanel(
                backgroundColor = VaultNavy,
                borderColor = CoinGold,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "تقویم پاداش ورود روزانه",
                        style = MaterialTheme.typography.titleLarge,
                        color = CoinGold
                    )
                    Text(
                        text = "رکورد فعلی: ${profile.dailyStreak} روز",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    GameCatalog.dailyRewards.forEach { dayReward ->
                        val isCurrent = dayReward.day == nextDailyDay
                        val isPastInCycle = dayReward.day < nextDailyDay && (profile.dailyStreak % 7L) > 0L
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isCurrent) CoinGold.copy(alpha = 0.14f) else VaultBlack,
                                    RectangleShape
                                )
                                .border(
                                    1.5.dp,
                                    if (isCurrent) CoinGold else PixelBorderLight,
                                    RectangleShape
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dayReward.titleFa,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isCurrent) CoinGold else MaterialTheme.colorScheme.onSurface
                            )
                            val rewardParts = buildList {
                                add("+${formatCompactNumber(dayReward.coins)} سکه")
                                add("+${dayReward.diamonds} الماس")
                                if (dayReward.fullEnergyRefill) add("شارژ کامل")
                                if (dayReward.bonusSkinId != null) add("اسکین ویژه")
                            }.joinToString(" • ")
                            Text(
                                text = if (isPastInCycle) "دریافت شده ✓" else rewardParts,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isPastInCycle) EnergyGreen else DiamondCyan
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PixelButton(
                            onClick = {
                                onClaimDailyReward()
                                showDailyDialog = false
                            },
                            enabled = isDailyAvailable,
                            modifier = Modifier.weight(1f),
                            testTag = "claim_daily_modal_button"
                        ) {
                            Text(
                                text = if (isDailyAvailable) "دریافت پاداش امروز" else "امروز دریافت شد",
                                color = if (isDailyAvailable) VaultBlack else TextSecondary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        PixelButton(
                            onClick = { showDailyDialog = false },
                            backgroundColor = VaultSurface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            borderColor = PixelBorderLight
                        ) {
                            Text("بستن", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingTapBadge(
    burst: TapBurstEvent,
    horizontalSeed: Int,
    verticalSeed: Int
) {
    var started by remember(burst.id) { mutableStateOf(false) }
    LaunchedEffect(burst.id) { started = true }

    val yOffset by animateFloatAsState(
        targetValue = if (started) -110f - verticalSeed else -20f,
        animationSpec = tween(durationMillis = 850),
        label = "floatY"
    )
    val alpha by animateFloatAsState(
        targetValue = if (started) 0f else 1f,
        animationSpec = tween(durationMillis = 850),
        label = "floatAlpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .offset { IntOffset(horizontalSeed, yOffset.toInt()) }
            .alpha(alpha)
    ) {
        Text(
            text = if (burst.isCrit) "CRIT +${burst.coins}!" else "+${burst.coins}",
            fontFamily = PixelFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (burst.isCrit) 20.sp else 16.sp,
            color = if (burst.isCrit) BlackMoneyCrimson else CoinGold
        )
        if (burst.diamonds > 0) {
            Text(
                text = "+${burst.diamonds} DIAMOND!",
                fontFamily = PixelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = DiamondCyan
            )
        }
    }
}
