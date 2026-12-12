package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.PlayerProfile
import com.example.game.CoinSkin
import com.example.game.GameCatalog
import com.example.game.SkinCatalog
import com.example.game.SkinRarity
import com.example.game.SkinUnlockSource
import com.example.game.UpgradeCurrency
import com.example.game.UpgradeDefinition
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCoinCanvas
import com.example.ui.components.PixelNumberText
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelRarityChip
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
fun ShopScreen(
    profile: PlayerProfile,
    onBuyUpgrade: (UpgradeDefinition) -> Unit,
    onBuySkin: (CoinSkin) -> Unit,
    onEquipSkin: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Upgrades, 1 = 108 Skins
    var inspectedSkin by remember { mutableStateOf<CoinSkin?>(null) }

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
            // Balance Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PixelPanel(
                    modifier = Modifier.weight(1f),
                    backgroundColor = VaultNavy,
                    borderColor = CoinGold,
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(18.dp))
                        PixelNumberText(text = formatCompactNumber(profile.coins), color = CoinGold, fontSize = 15)
                    }
                }
                PixelPanel(
                    modifier = Modifier.weight(1f),
                    backgroundColor = VaultNavy,
                    borderColor = DiamondCyan,
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Diamond, contentDescription = null, tint = DiamondCyan, modifier = Modifier.size(18.dp))
                        PixelNumberText(text = formatCompactNumber(profile.diamonds), color = DiamondCyan, fontSize = 15)
                    }
                }
            }

            // Tab Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PixelButton(
                    onClick = { selectedTab = 0 },
                    backgroundColor = if (selectedTab == 0) CoinGold else VaultSurface,
                    contentColor = if (selectedTab == 0) VaultBlack else MaterialTheme.colorScheme.onSurface,
                    borderColor = if (selectedTab == 0) Color(0xFFFFF3B0) else PixelBorderLight,
                    modifier = Modifier.weight(1f),
                    testTag = "shop_tab_upgrades"
                ) {
                    Text(
                        text = "ارتقاها",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selectedTab == 0) VaultBlack else MaterialTheme.colorScheme.onSurface
                    )
                }
                PixelButton(
                    onClick = { selectedTab = 1 },
                    backgroundColor = if (selectedTab == 1) DiamondCyan else VaultSurface,
                    contentColor = if (selectedTab == 1) VaultBlack else MaterialTheme.colorScheme.onSurface,
                    borderColor = if (selectedTab == 1) Color(0xFFCFFAFE) else PixelBorderLight,
                    modifier = Modifier.weight(1f),
                    testTag = "shop_tab_skins"
                ) {
                    Text(
                        text = "اسکین‌ها (${profile.unlockedSkinIds.size}/${SkinCatalog.allSkins.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selectedTab == 1) VaultBlack else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (selectedTab == 0) {
                UpgradesList(profile = profile, onBuyUpgrade = onBuyUpgrade)
            } else {
                SkinsCatalogGrid(
                    profile = profile,
                    onInspectSkin = { inspectedSkin = it }
                )
            }
        }
    }

    if (inspectedSkin != null) {
        val skin = inspectedSkin!!
        val isOwned = profile.unlockedSkinIds.contains(skin.id)
        val isEquipped = profile.equippedSkinId == skin.id
        Dialog(onDismissRequest = { inspectedSkin = null }) {
            PixelPanel(
                backgroundColor = VaultNavy,
                borderColor = skin.rarity.color,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PixelCoinCanvas(skin = skin, coinSize = 128.dp)
                    Text(
                        text = skin.nameFa,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PixelRarityChip(label = skin.rarity.titleFa, color = skin.rarity.color)
                        PixelRarityChip(label = "#${skin.index}", color = TextSecondary)
                    }
                    PixelPanel(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = VaultBlack,
                        borderColor = PixelBorderLight,
                        contentPadding = PaddingValues(10.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "قابلیت ویژه اسکین",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = skin.abilityTextFa,
                                style = MaterialTheme.typography.titleMedium,
                                color = skin.rarity.color,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    when {
                        isEquipped -> {
                            PixelButton(
                                onClick = { inspectedSkin = null },
                                backgroundColor = EnergyGreen,
                                contentColor = VaultBlack,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("در حال استفاده ✓", color = VaultBlack, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        isOwned -> {
                            PixelButton(
                                onClick = {
                                    onEquipSkin(skin.id)
                                    inspectedSkin = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "equip_skin_dialog_button"
                            ) {
                                Text("تجهیز این اسکین", color = VaultBlack, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        skin.unlockSource == SkinUnlockSource.SHOP_OR_DROP -> {
                            val canAfford = profile.diamonds >= skin.diamondPrice
                            PixelButton(
                                onClick = {
                                    onBuySkin(skin)
                                    inspectedSkin = null
                                },
                                enabled = canAfford,
                                backgroundColor = DiamondCyan,
                                contentColor = VaultBlack,
                                borderColor = Color(0xFFCFFAFE),
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "buy_skin_dialog_button"
                            ) {
                                Icon(Icons.Default.Diamond, contentDescription = null, tint = VaultBlack, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (canAfford) "خرید با ${skin.diamondPrice} الماس" else "نیازمند ${skin.diamondPrice} الماس",
                                    color = if (canAfford) VaultBlack else TextSecondary,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                        skin.unlockSource == SkinUnlockSource.DROP_ONLY -> {
                            Text(
                                text = "فقط از طریق شانس بسیار نادر کلیک به دست می‌آید!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BlackMoneyCrimson,
                                textAlign = TextAlign.Center
                            )
                        }
                        else -> {
                            Text(
                                text = "از طریق تکمیل دستاوردهای خزانه آزاد می‌شود!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoinGold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpgradesList(
    profile: PlayerProfile,
    onBuyUpgrade: (UpgradeDefinition) -> Unit
) {
    val coinUpgrades = remember { GameCatalog.upgrades.filter { it.currency == UpgradeCurrency.COINS } }
    val diamondUpgrades = remember { GameCatalog.upgrades.filter { it.currency == UpgradeCurrency.DIAMONDS } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Text(
                text = "ارتقاهای سکه‌ای (قیمت تصاعدی)",
                style = MaterialTheme.typography.titleMedium,
                color = CoinGold
            )
        }
        items(coinUpgrades, key = { it.id }) { upgrade ->
            UpgradeCard(profile = profile, upgrade = upgrade, onBuy = { onBuyUpgrade(upgrade) })
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "ارتقاهای الماسی (شانس و قابلیت‌های ویژه)",
                style = MaterialTheme.typography.titleMedium,
                color = DiamondCyan
            )
        }
        items(diamondUpgrades, key = { it.id }) { upgrade ->
            UpgradeCard(profile = profile, upgrade = upgrade, onBuy = { onBuyUpgrade(upgrade) })
        }
    }
}

@Composable
private fun UpgradeCard(
    profile: PlayerProfile,
    upgrade: UpgradeDefinition,
    onBuy: () -> Unit
) {
    val level = (profile.upgradeLevels[upgrade.id] ?: 0L).toInt()
    val isMax = level >= upgrade.maxLevel
    val cost = upgrade.costForLevel(level)
    val isCoin = upgrade.currency == UpgradeCurrency.COINS
    val canAfford = !isMax && if (isCoin) profile.coins >= cost else profile.diamonds >= cost
    val accent = if (isCoin) CoinGold else DiamondCyan

    PixelPanel(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = VaultNavy,
        borderColor = accent.copy(alpha = 0.7f),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = upgrade.titleFa,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    PixelRarityChip(label = "LV $level/${upgrade.maxLevel}", color = accent)
                }
                Text(
                    text = upgrade.descriptionFa,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = upgrade.effectPerLevelFa,
                    style = MaterialTheme.typography.labelSmall,
                    color = EnergyGreen
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            PixelButton(
                onClick = onBuy,
                enabled = canAfford,
                backgroundColor = accent,
                contentColor = VaultBlack,
                borderColor = Color.White.copy(alpha = 0.7f),
                testTag = "buy_upgrade_${upgrade.id}",
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                if (isMax) {
                    Text("حداکثر", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = if (isCoin) Icons.Default.MonetizationOn else Icons.Default.Diamond,
                        contentDescription = null,
                        tint = if (canAfford) VaultBlack else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    PixelNumberText(
                        text = formatCompactNumber(cost),
                        color = if (canAfford) VaultBlack else TextSecondary,
                        fontSize = 13
                    )
                }
            }
        }
    }
}

private enum class SkinFilter(val titleFa: String) {
    ALL("همه ۱۰۸"),
    OWNED("باز شده"),
    SHOP("قابل خرید"),
    RARE_DROP("دراپ شانس"),
    BLACK_MONEY("پول سیاه")
}

@Composable
private fun SkinsCatalogGrid(
    profile: PlayerProfile,
    onInspectSkin: (CoinSkin) -> Unit
) {
    var activeFilter by remember { mutableStateOf(SkinFilter.ALL) }
    val filteredSkins = remember(activeFilter, profile.unlockedSkinIds) {
        when (activeFilter) {
            SkinFilter.ALL -> SkinCatalog.allSkins
            SkinFilter.OWNED -> SkinCatalog.allSkins.filter { profile.unlockedSkinIds.contains(it.id) }
            SkinFilter.SHOP -> SkinCatalog.allSkins.filter { it.unlockSource == SkinUnlockSource.SHOP_OR_DROP }
            SkinFilter.RARE_DROP -> SkinCatalog.allSkins.filter { it.unlockSource == SkinUnlockSource.DROP_ONLY }
            SkinFilter.BLACK_MONEY -> SkinCatalog.allSkins.filter { it.rarity == SkinRarity.BLACK_MONEY || it.rarity == SkinRarity.MYTHIC }
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SkinFilter.entries.forEach { filter ->
                val selected = activeFilter == filter
                Box(
                    modifier = Modifier
                        .background(if (selected) DiamondCyan else VaultSurface, RectangleShape)
                        .border(1.5.dp, if (selected) Color.White else PixelBorderLight, RectangleShape)
                        .clickable { activeFilter = filter }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = filter.titleFa,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) VaultBlack else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 108.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredSkins, key = { it.id }) { skin ->
                val owned = profile.unlockedSkinIds.contains(skin.id)
                val equipped = profile.equippedSkinId == skin.id
                PixelPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onInspectSkin(skin) },
                    backgroundColor = if (equipped) skin.rarity.color.copy(alpha = 0.16f) else VaultNavy,
                    borderColor = if (equipped) EnergyGreen else skin.rarity.color.copy(alpha = if (owned) 0.9f else 0.45f),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(contentAlignment = Alignment.TopEnd, modifier = Modifier.fillMaxWidth()) {
                            Box(modifier = Modifier.align(Alignment.Center)) {
                                PixelCoinCanvas(
                                    skin = skin,
                                    coinSize = 64.dp,
                                    showAura = owned
                                )
                            }
                            if (equipped) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "فعال",
                                    tint = EnergyGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else if (!owned) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "قفل",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = skin.nameFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = when {
                                equipped -> "فعال ✓"
                                owned -> "دارای اسکین"
                                skin.unlockSource == SkinUnlockSource.SHOP_OR_DROP -> "${skin.diamondPrice} 💎"
                                skin.unlockSource == SkinUnlockSource.DROP_ONLY -> "شانس کلیک"
                                else -> "دستاورد"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                equipped -> EnergyGreen
                                owned -> CoinGold
                                skin.unlockSource == SkinUnlockSource.SHOP_OR_DROP -> DiamondCyan
                                else -> BlackMoneyCrimson
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
