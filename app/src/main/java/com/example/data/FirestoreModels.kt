package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    val userId: String = "",
    val displayName: String = "بازیکن خزانه",
    val coins: Long = 0L,
    val totalCoins: Long = 0L,
    val diamonds: Long = 0L,
    val totalDiamondsFound: Long = 0L,
    val totalTaps: Long = 0L,
    val totalCrits: Long = 0L,
    val tapsSinceLastSkin: Long = 0L,
    val energy: Long = 100L,
    val lastEnergyRefillMs: Long = 0L,
    val equippedSkinId: String = "skin_001",
    val unlockedSkinIds: List<String> = listOf("skin_001"),
    val upgradeLevels: Map<String, Long> = emptyMap(),
    val claimedAchievementIds: List<String> = emptyList(),
    val dailyStreak: Long = 0L,
    val lastDailyClaimDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun normalizedName(fallback: String = "بازیکن خزانه"): String {
        val trimmed = displayName.trim().take(30)
        return trimmed.ifEmpty { fallback.take(30).ifEmpty { "بازیکن خزانه" } }
    }

    fun toCreateMap(): Map<String, Any> {
        val safeSkins = unlockedSkinIds.ifEmpty { listOf("skin_001") }.distinct().take(150)
        val safeEnergy = energy.coerceIn(0L, 100_000L)
        val safeStreak = dailyStreak.coerceIn(0L, 36_500L)
        return mapOf(
            "userId" to userId,
            "displayName" to normalizedName(),
            "coins" to coins.coerceAtLeast(0L),
            "totalCoins" to totalCoins.coerceAtLeast(0L),
            "diamonds" to diamonds.coerceAtLeast(0L),
            "totalDiamondsFound" to totalDiamondsFound.coerceAtLeast(0L),
            "totalTaps" to totalTaps.coerceAtLeast(0L),
            "totalCrits" to totalCrits.coerceAtLeast(0L),
            "tapsSinceLastSkin" to tapsSinceLastSkin.coerceAtLeast(0L),
            "energy" to safeEnergy,
            "lastEnergyRefillMs" to lastEnergyRefillMs.coerceAtLeast(0L),
            "equippedSkinId" to equippedSkinId.ifBlank { "skin_001" }.take(32),
            "unlockedSkinIds" to safeSkins,
            "upgradeLevels" to upgradeLevels.mapValues { it.value.coerceAtLeast(0L) },
            "claimedAchievementIds" to claimedAchievementIds.distinct().take(50),
            "dailyStreak" to safeStreak,
            "lastDailyClaimDate" to lastDailyClaimDate.take(20),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    fun toPartialUpdateMap(): Map<String, Any> {
        val safeSkins = unlockedSkinIds.ifEmpty { listOf("skin_001") }.distinct().take(150)
        val safeEnergy = energy.coerceIn(0L, 100_000L)
        val safeStreak = dailyStreak.coerceIn(0L, 36_500L)
        return mapOf(
            "displayName" to normalizedName(),
            "coins" to coins.coerceAtLeast(0L),
            "totalCoins" to totalCoins.coerceAtLeast(0L),
            "diamonds" to diamonds.coerceAtLeast(0L),
            "totalDiamondsFound" to totalDiamondsFound.coerceAtLeast(0L),
            "totalTaps" to totalTaps.coerceAtLeast(0L),
            "totalCrits" to totalCrits.coerceAtLeast(0L),
            "tapsSinceLastSkin" to tapsSinceLastSkin.coerceAtLeast(0L),
            "energy" to safeEnergy,
            "lastEnergyRefillMs" to lastEnergyRefillMs.coerceAtLeast(0L),
            "equippedSkinId" to equippedSkinId.ifBlank { "skin_001" }.take(32),
            "unlockedSkinIds" to safeSkins,
            "upgradeLevels" to upgradeLevels.mapValues { it.value.coerceAtLeast(0L) },
            "claimedAchievementIds" to claimedAchievementIds.distinct().take(50),
            "dailyStreak" to safeStreak,
            "lastDailyClaimDate" to lastDailyClaimDate.take(20),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    fun toLeaderboardMap(): Map<String, Any> {
        val safeSkinsCount = unlockedSkinIds.ifEmpty { listOf("skin_001") }.distinct().size.toLong().coerceIn(1L, 150L)
        return mapOf(
            "userId" to userId,
            "displayName" to normalizedName(),
            "equippedSkinId" to equippedSkinId.ifBlank { "skin_001" }.take(32),
            "coins" to coins.coerceAtLeast(0L),
            "totalCoins" to totalCoins.coerceAtLeast(0L),
            "diamonds" to diamonds.coerceAtLeast(0L),
            "unlockedSkinsCount" to safeSkinsCount,
            "totalTaps" to totalTaps.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    val userId: String = "",
    val displayName: String = "بازیکن خزانه",
    val equippedSkinId: String = "skin_001",
    val coins: Long = 0L,
    val totalCoins: Long = 0L,
    val diamonds: Long = 0L,
    val unlockedSkinsCount: Long = 1L,
    val totalTaps: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
