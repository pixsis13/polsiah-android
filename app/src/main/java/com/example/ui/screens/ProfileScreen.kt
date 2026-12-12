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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.credentials.CredentialManager
import com.example.auth.signOutUser
import com.example.data.PlayerProfile
import com.example.game.ComputedPlayerStats
import com.example.game.GameCatalog
import com.example.game.SkinCatalog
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
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBlack
import com.example.ui.theme.VaultNavy
import com.example.ui.theme.VaultSurface
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun ProfileScreen(
    profile: PlayerProfile,
    stats: ComputedPlayerStats,
    onUpdateDisplayName: (String) -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val email = remember { Firebase.auth.currentUser?.email ?: "" }

    var showEditNameDialog by remember { mutableStateOf(false) }
    var nameDraft by remember(profile.displayName) { mutableStateOf(profile.displayName) }

    val rank = GameCatalog.rankForCoins(profile.totalCoins)
    val nextRank = GameCatalog.nextRankForCoins(profile.totalCoins)
    val rankProgress = if (nextRank != null) {
        val span = (nextRank.minTotalCoins - rank.minTotalCoins).coerceAtLeast(1L)
        ((profile.totalCoins - rank.minTotalCoins).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    } else 1f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Person, contentDescription = null, tint = CoinGold, modifier = Modifier.size(26.dp))
                Text("پروفایل بازیکن", style = MaterialTheme.typography.titleLarge, color = CoinGold)
            }

            // Player Identity Card
            PixelPanel(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = VaultNavy,
                borderColor = CoinGold,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PixelCoinCanvas(skin = stats.equippedSkin, coinSize = 72.dp, showAura = true)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = {
                                    nameDraft = profile.displayName
                                    showEditNameDialog = true
                                },
                                modifier = Modifier.testTag("edit_name_button")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "ویرایش نام", tint = DiamondCyan, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (email.isNotBlank()) {
                            Text(text = email, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PixelRarityChip(label = "سطح ${rank.level}: ${rank.titleFa}", color = CoinGold)
                        }
                    }
                }
            }

            // Rank Progress
            PixelPanel(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = VaultNavy,
                borderColor = PixelBorderLight,
                contentPadding = PaddingValues(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (nextRank != null) "تا رتبه بعدی (${nextRank.titleFa})" else "بالاترین رتبه خزانه!",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (nextRank != null) {
                            PixelNumberText(
                                text = "${formatCompactNumber(profile.totalCoins)} / ${formatCompactNumber(nextRank.minTotalCoins)}",
                                color = CoinGold,
                                fontSize = 12
                            )
                        }
                    }
                    PixelProgressBar(progress = rankProgress, fillColor = CoinGold, height = 14.dp)
                }
            }

            // Comprehensive Stats Grid
            Text("آمار خزانه", style = MaterialTheme.typography.titleMedium, color = DiamondCyan)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox(
                    title = "کل سکه کسب‌شده",
                    value = formatCompactNumber(profile.totalCoins),
                    color = CoinGold,
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    title = "مجموع الماس",
                    value = formatCompactNumber(profile.totalDiamondsFound),
                    color = DiamondCyan,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox(
                    title = "تعداد کلیک‌ها",
                    value = formatCompactNumber(profile.totalTaps),
                    color = EnergyGreen,
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    title = "ضربات بحرانی",
                    value = formatCompactNumber(profile.totalCrits),
                    color = BlackMoneyCrimson,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox(
                    title = "اسکین‌های باز شده",
                    value = "${profile.unlockedSkinIds.size} / ${SkinCatalog.allSkins.size}",
                    color = CoinGold,
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    title = "دستاوردهای تکمیل‌شده",
                    value = "${profile.claimedAchievementIds.size} / ${GameCatalog.achievements.size}",
                    color = DiamondCyan,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox(
                    title = "رکورد ورود روزانه",
                    value = "${profile.dailyStreak} روز",
                    color = EnergyGreen,
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    title = "بازیابی هر ۱ انرژی",
                    value = "${String.format("%.1f", stats.regenSecondsPerEnergy)} ثانیه",
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Active Skin Details
            PixelPanel(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = VaultNavy,
                borderColor = stats.equippedSkin.rarity.color,
                contentPadding = PaddingValues(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("اسکین فعال: ${stats.equippedSkin.nameFa}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("قابلیت: ${stats.equippedSkin.abilityTextFa}", style = MaterialTheme.typography.bodyMedium, color = stats.equippedSkin.rarity.color)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            PixelButton(
                onClick = {
                    signOutUser(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = onSignedOut
                    )
                },
                backgroundColor = BlackMoneyCrimson,
                contentColor = Color.White,
                borderColor = Color(0xFFFFB3C1),
                modifier = Modifier.fillMaxWidth(),
                testTag = "sign_out_button"
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("خروج از حساب کاربری", color = Color.White, style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showEditNameDialog) {
        Dialog(onDismissRequest = { showEditNameDialog = false }) {
            PixelPanel(
                backgroundColor = VaultNavy,
                borderColor = DiamondCyan,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("تغییر نام نمایشی", style = MaterialTheme.typography.titleLarge, color = CoinGold)
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { if (it.length <= 30) nameDraft = it },
                        singleLine = true,
                        label = { Text("نام بازیکن (حداکثر ۳۰ حرف)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DiamondCyan,
                            unfocusedBorderColor = PixelBorderLight,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_name_input")
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PixelButton(
                            onClick = {
                                onUpdateDisplayName(nameDraft)
                                showEditNameDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "save_name_button"
                        ) {
                            Text("ذخیره", color = VaultBlack, style = MaterialTheme.typography.labelLarge)
                        }
                        PixelButton(
                            onClick = { showEditNameDialog = false },
                            backgroundColor = VaultSurface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            borderColor = PixelBorderLight
                        ) {
                            Text("انصراف", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBox(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    PixelPanel(
        modifier = modifier,
        backgroundColor = VaultNavy,
        borderColor = PixelBorderLight,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            PixelNumberText(text = value, color = color, fontSize = 15)
        }
    }
}
