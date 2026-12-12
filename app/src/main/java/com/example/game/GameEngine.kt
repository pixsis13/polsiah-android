package com.example.game

import com.example.data.PlayerProfile
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong
import kotlin.random.Random

data class ComputedPlayerStats(
    val equippedSkin: CoinSkin,
    val baseCoinsPerTap: Long,
    val coinMultiplier: Double,
    val effectiveCoinsPerTap: Long,
    val maxEnergy: Int,
    val regenSecondsPerEnergy: Double,
    val diamondDropChance: Double,
    val skinDropChance: Double,
    val critChance: Double,
    val energySaverChance: Double,
    val critDiamondChance: Double,
    val comboBonusCoins: Long
)

data class TapOutcome(
    val updatedProfile: PlayerProfile,
    val coinsGained: Long,
    val diamondsGained: Int,
    val droppedSkin: CoinSkin?,
    val isCrit: Boolean,
    val energySaved: Boolean,
    val comboTriggered: Boolean
)

object GameEngine {
    const val BASE_MAX_ENERGY = 100
    // Deliberately very slow & limited energy regeneration: 1 energy every 12 seconds (5 energy/min)
    const val BASE_REGEN_SECONDS = 12.0
    const val MIN_REGEN_SECONDS = 4.0

    fun computeStats(profile: PlayerProfile): ComputedPlayerStats {
        val skin = SkinCatalog.getById(profile.equippedSkinId)
        val levels = profile.upgradeLevels

        val tapLvl = (levels["tap_power"] ?: 0L).toInt()
        val tankLvl = (levels["energy_tank"] ?: 0L).toInt()
        val chargerLvl = (levels["slow_charger"] ?: 0L).toInt()
        val multLvl = (levels["coin_multiplier"] ?: 0L).toInt()
        val diaLvl = (levels["diamond_radar"] ?: 0L).toInt()
        val skinLvl = (levels["skin_magnet"] ?: 0L).toInt()
        val critLvl = (levels["crit_strike"] ?: 0L).toInt()
        val saverLvl = (levels["energy_saver"] ?: 0L).toInt()

        val skinFlatCoins = if (skin.perkType == SkinPerkType.FLAT_COIN_BONUS) skin.perkValue.toLong() else 0L
        val baseCoinsPerTap = 1L + tapLvl.toLong() + skinFlatCoins

        val skinMultBonus = if (skin.perkType == SkinPerkType.COIN_PERCENT_MULTIPLIER) skin.perkValue / 100.0 else 0.0
        val coinMultiplier = 1.0 + (multLvl * 0.10) + skinMultBonus

        val effectiveCoins = max(1L, (baseCoinsPerTap.toDouble() * coinMultiplier).roundToLong())

        val skinEnergyBonus = if (skin.perkType == SkinPerkType.MAX_ENERGY_BONUS) skin.perkValue.toInt() else 0
        val maxEnergy = BASE_MAX_ENERGY + (tankLvl * 20) + skinEnergyBonus

        // Slow & strictly limited regen: base 12s, reduced slightly by charger (0.3s/lvl) and skin %, capped at minimum 4.0s
        val afterUpgradeSec = (BASE_REGEN_SECONDS - (chargerLvl * 0.30)).coerceAtLeast(5.0)
        val skinRegenMult = if (skin.perkType == SkinPerkType.ENERGY_REGEN_BOOST) {
            1.0 - (skin.perkValue / 100.0).coerceAtMost(0.45)
        } else 1.0
        val regenSeconds = (afterUpgradeSec * skinRegenMult).coerceAtLeast(MIN_REGEN_SECONDS)

        // Base diamond chance: 0.45%, boosted by diamond_radar (+0.25% per lvl) & skin %
        val baseDiamond = 0.0045 + (diaLvl * 0.0025)
        val skinDiamondMult = if (skin.perkType == SkinPerkType.DIAMOND_CHANCE_BOOST) 1.0 + (skin.perkValue / 100.0) else 1.0
        val diamondChance = (baseDiamond * skinDiamondMult).coerceAtMost(0.18)

        // Base skin chance: 0.065% (rare, ~1 in 1500 taps base, boosted by upgrades & mercy pity)
        val baseSkin = 0.00065 + (skinLvl * 0.0004)
        val skinDropMult = if (skin.perkType == SkinPerkType.SKIN_CHANCE_BOOST) 1.0 + (skin.perkValue / 100.0) else 1.0
        val mercyBonus = when {
            profile.tapsSinceLastSkin >= 1800 -> 0.015
            profile.tapsSinceLastSkin >= 1000 -> 0.005
            profile.tapsSinceLastSkin >= 500 -> 0.0015
            else -> 0.0
        }
        val skinDropChance = ((baseSkin * skinDropMult) + mercyBonus).coerceAtMost(0.06)

        val skinCritBonus = if (skin.perkType == SkinPerkType.CRIT_CHANCE_BOOST) skin.perkValue / 100.0 else 0.0
        val critChance = (0.02 + critLvl * 0.015 + skinCritBonus).coerceAtMost(0.50)

        val skinSaverBonus = if (skin.perkType == SkinPerkType.ENERGY_SAVER_CHANCE) skin.perkValue / 100.0 else 0.0
        val energySaverChance = (saverLvl * 0.015 + skinSaverBonus).coerceAtMost(0.45)

        val critDiamondChance = if (skin.perkType == SkinPerkType.CRIT_DIAMOND_CHANCE) (skin.perkValue / 100.0).coerceAtMost(0.25) else 0.0
        val comboBonus = if (skin.perkType == SkinPerkType.COMBO_STREAK_BONUS) skin.perkValue.toLong() else 0L

        return ComputedPlayerStats(
            equippedSkin = skin,
            baseCoinsPerTap = baseCoinsPerTap,
            coinMultiplier = coinMultiplier,
            effectiveCoinsPerTap = effectiveCoins,
            maxEnergy = maxEnergy,
            regenSecondsPerEnergy = regenSeconds,
            diamondDropChance = diamondChance,
            skinDropChance = skinDropChance,
            critChance = critChance,
            energySaverChance = energySaverChance,
            critDiamondChance = critDiamondChance,
            comboBonusCoins = comboBonus
        )
    }

    /**
     * Applies slow elapsed energy regeneration based on [lastEnergyRefillMs] and returns
     * Pair(updatedProfile, secondsUntilNextEnergy).
     */
    fun applySlowEnergyRegen(profile: PlayerProfile, nowMs: Long): Pair<PlayerProfile, Int> {
        val stats = computeStats(profile)
        val currentEnergy = profile.energy.toInt().coerceIn(0, stats.maxEnergy)
        if (currentEnergy >= stats.maxEnergy) {
            return profile.copy(
                energy = stats.maxEnergy.toLong(),
                lastEnergyRefillMs = nowMs
            ) to 0
        }

        val intervalMs = (stats.regenSecondsPerEnergy * 1000.0).roundToLong().coerceAtLeast(1000L)
        val elapsedMs = (nowMs - profile.lastEnergyRefillMs).coerceAtLeast(0L)
        val gained = (elapsedMs / intervalMs).toInt()
        val newEnergy = min(stats.maxEnergy, currentEnergy + gained)

        val updatedRefillMs = if (newEnergy >= stats.maxEnergy) {
            nowMs
        } else if (gained > 0) {
            profile.lastEnergyRefillMs + (gained.toLong() * intervalMs)
        } else {
            profile.lastEnergyRefillMs
        }

        val remainderMs = if (newEnergy >= stats.maxEnergy) 0L else (intervalMs - (nowMs - updatedRefillMs)).coerceIn(0L, intervalMs)
        val secondsLeft = ((remainderMs + 999L) / 1000L).toInt()

        val updated = if (newEnergy.toLong() != profile.energy || updatedRefillMs != profile.lastEnergyRefillMs) {
            profile.copy(
                energy = newEnergy.toLong(),
                lastEnergyRefillMs = updatedRefillMs
            )
        } else profile

        return updated to secondsLeft
    }

    fun processTap(profile: PlayerProfile, nowMs: Long, random: Random = Random.Default): TapOutcome? {
        val (syncedProfile, _) = applySlowEnergyRegen(profile, nowMs)
        if (syncedProfile.energy <= 0L) return null

        val stats = computeStats(syncedProfile)
        val energySaved = random.nextDouble() < stats.energySaverChance
        val nextEnergy = if (energySaved) syncedProfile.energy else (syncedProfile.energy - 1L).coerceAtLeast(0L)
        val nextRefillMs = if (syncedProfile.energy >= stats.maxEnergy && !energySaved) {
            nowMs
        } else syncedProfile.lastEnergyRefillMs

        val isCrit = random.nextDouble() < stats.critChance
        val newTapCount = syncedProfile.totalTaps + 1L
        val comboTriggered = stats.comboBonusCoins > 0L && (newTapCount % 10L == 0L)

        val baseTap = stats.effectiveCoinsPerTap * (if (isCrit) 3L else 1L)
        val coinsGained = baseTap + (if (comboTriggered) stats.comboBonusCoins else 0L)

        var diamondsGained = 0
        if (random.nextDouble() < stats.diamondDropChance) {
            diamondsGained += 1
        }
        if (isCrit && stats.critDiamondChance > 0.0 && random.nextDouble() < stats.critDiamondChance) {
            diamondsGained += 1
        }

        // Very rare skin drop roll
        var droppedSkin: CoinSkin? = null
        var nextTapsSinceSkin = syncedProfile.tapsSinceLastSkin + 1L
        var nextUnlocked = syncedProfile.unlockedSkinIds
        if (random.nextDouble() < stats.skinDropChance) {
            val dropCandidates = SkinCatalog.allSkins.filter {
                (it.unlockSource == SkinUnlockSource.SHOP_OR_DROP || it.unlockSource == SkinUnlockSource.DROP_ONLY) &&
                    !nextUnlocked.contains(it.id)
            }
            if (dropCandidates.isNotEmpty()) {
                val chosen = pickWeightedSkin(dropCandidates, random)
                droppedSkin = chosen
                nextUnlocked = nextUnlocked + chosen.id
                nextTapsSinceSkin = 0L
            } else {
                // Player already owns every drop skin: award bonus diamonds!
                diamondsGained += 10
                nextTapsSinceSkin = 0L
            }
        }

        val updated = syncedProfile.copy(
            coins = syncedProfile.coins + coinsGained,
            totalCoins = syncedProfile.totalCoins + coinsGained,
            diamonds = syncedProfile.diamonds + diamondsGained.toLong(),
            totalDiamondsFound = syncedProfile.totalDiamondsFound + diamondsGained.toLong(),
            totalTaps = newTapCount,
            totalCrits = syncedProfile.totalCrits + (if (isCrit) 1L else 0L),
            tapsSinceLastSkin = nextTapsSinceSkin,
            energy = nextEnergy,
            lastEnergyRefillMs = nextRefillMs,
            unlockedSkinIds = nextUnlocked
        )

        return TapOutcome(
            updatedProfile = updated,
            coinsGained = coinsGained,
            diamondsGained = diamondsGained,
            droppedSkin = droppedSkin,
            isCrit = isCrit,
            energySaved = energySaved,
            comboTriggered = comboTriggered
        )
    }

    private fun pickWeightedSkin(candidates: List<CoinSkin>, random: Random): CoinSkin {
        val weights = candidates.map { skin ->
            when (skin.rarity) {
                SkinRarity.COMMON -> 60.0
                SkinRarity.RARE -> 26.0
                SkinRarity.EPIC -> 10.0
                SkinRarity.MYTHIC -> 3.0
                SkinRarity.BLACK_MONEY -> 1.0
            }
        }
        val total = weights.sum()
        var r = random.nextDouble() * total
        for (i in candidates.indices) {
            r -= weights[i]
            if (r <= 0.0) return candidates[i]
        }
        return candidates.last()
    }

    fun metricValue(profile: PlayerProfile, metric: AchievementMetric): Long {
        return when (metric) {
            AchievementMetric.TOTAL_TAPS -> profile.totalTaps
            AchievementMetric.TOTAL_COINS -> profile.totalCoins
            AchievementMetric.DIAMONDS_FOUND -> profile.totalDiamondsFound
            AchievementMetric.SKINS_OWNED -> profile.unlockedSkinIds.size.toLong()
            AchievementMetric.TOTAL_UPGRADES -> profile.upgradeLevels.values.sum()
            AchievementMetric.TOTAL_CRITS -> profile.totalCrits
            AchievementMetric.DAILY_STREAK -> profile.dailyStreak
        }
    }
}
