package com.example.game

import kotlin.math.pow
import kotlin.math.roundToLong

enum class UpgradeCurrency {
    COINS,
    DIAMONDS
}

data class UpgradeDefinition(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val currency: UpgradeCurrency,
    val baseCost: Long,
    val costGrowthFactor: Double,
    val maxLevel: Int,
    val effectPerLevelFa: String
) {
    fun costForLevel(currentLevel: Int): Long {
        if (currentLevel >= maxLevel) return Long.MAX_VALUE
        val raw = baseCost.toDouble() * costGrowthFactor.pow(currentLevel.toDouble())
        return raw.roundToLong().coerceAtLeast(baseCost)
    }
}

enum class AchievementMetric {
    TOTAL_TAPS,
    TOTAL_COINS,
    DIAMONDS_FOUND,
    SKINS_OWNED,
    TOTAL_UPGRADES,
    TOTAL_CRITS,
    DAILY_STREAK
}

data class AchievementDefinition(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val metric: AchievementMetric,
    val target: Long,
    val rewardCoins: Long,
    val rewardDiamonds: Long,
    val rewardSkinId: String? = null
)

data class DailyRewardDefinition(
    val day: Int,
    val titleFa: String,
    val coins: Long,
    val diamonds: Long,
    val fullEnergyRefill: Boolean = false,
    val bonusSkinId: String? = null
)

data class PlayerRank(
    val level: Int,
    val titleFa: String,
    val minTotalCoins: Long
)

object GameCatalog {
    val upgrades: List<UpgradeDefinition> = listOf(
        // Coin Upgrades
        UpgradeDefinition(
            id = "tap_power",
            titleFa = "قدرت ضربه",
            descriptionFa = "افزایش سکه پایه در هر بار کلیک روی سکه",
            currency = UpgradeCurrency.COINS,
            baseCost = 60L,
            costGrowthFactor = 1.75,
            maxLevel = 35,
            effectPerLevelFa = "+۱ سکه پایه در هر کلیک"
        ),
        UpgradeDefinition(
            id = "energy_tank",
            titleFa = "مخزن انرژی",
            descriptionFa = "افزایش ظرفیت مخزن انرژی برای کلیک‌های بیشتر",
            currency = UpgradeCurrency.COINS,
            baseCost = 100L,
            costGrowthFactor = 1.80,
            maxLevel = 25,
            effectPerLevelFa = "+۲۰ حداکثر انرژی"
        ),
        UpgradeDefinition(
            id = "slow_charger",
            titleFa = "شارژر هسته",
            descriptionFa = "بهبود جزئی در سرعت بسیار کند بازیابی انرژی",
            currency = UpgradeCurrency.COINS,
            baseCost = 220L,
            costGrowthFactor = 1.95,
            maxLevel = 15,
            effectPerLevelFa = "۰.۳ ثانیه سریع‌تر (حداقل ۴ ثانیه)"
        ),
        UpgradeDefinition(
            id = "coin_multiplier",
            titleFa = "ضریب پول سیاه",
            descriptionFa = "افزایش درصدی کل سکه‌های دریافتی در هر کلیک",
            currency = UpgradeCurrency.COINS,
            baseCost = 350L,
            costGrowthFactor = 2.05,
            maxLevel = 25,
            effectPerLevelFa = "+۱۰٪ ضریب سکه"
        ),
        // Diamond Upgrades
        UpgradeDefinition(
            id = "diamond_radar",
            titleFa = "رادار الماس",
            descriptionFa = "افزایش شانس یافتن الماس کمیاب هنگام کلیک",
            currency = UpgradeCurrency.DIAMONDS,
            baseCost = 3L,
            costGrowthFactor = 1.70,
            maxLevel = 20,
            effectPerLevelFa = "+۰.۲۵٪ شانس الماس"
        ),
        UpgradeDefinition(
            id = "skin_magnet",
            titleFa = "آهنربای اسکین",
            descriptionFa = "افزایش احتمال بسیار نادر دریافت اسکین تصادفی",
            currency = UpgradeCurrency.DIAMONDS,
            baseCost = 5L,
            costGrowthFactor = 1.82,
            maxLevel = 20,
            effectPerLevelFa = "+۰.۰۴٪ شانس اسکین"
        ),
        UpgradeDefinition(
            id = "crit_strike",
            titleFa = "ضربه بحرانی",
            descriptionFa = "احتمال زدن ضربه ۳ برابری روی سکه",
            currency = UpgradeCurrency.DIAMONDS,
            baseCost = 4L,
            costGrowthFactor = 1.75,
            maxLevel = 20,
            effectPerLevelFa = "+۱.۵٪ شانس ضربه بحرانی"
        ),
        UpgradeDefinition(
            id = "energy_saver",
            titleFa = "صرفه‌جوی انرژی",
            descriptionFa = "شانس اینکه کلیک بدون کاهش انرژی انجام شود",
            currency = UpgradeCurrency.DIAMONDS,
            baseCost = 6L,
            costGrowthFactor = 1.85,
            maxLevel = 15,
            effectPerLevelFa = "+۱.۵٪ شانس کلیک رایگان"
        )
    )

    val achievements: List<AchievementDefinition> = listOf(
        AchievementDefinition("ach_tap_1", "اولین جرقه", "۱۰۰ بار روی سکه کلیک کن", AchievementMetric.TOTAL_TAPS, 100, 150, 2),
        AchievementDefinition("ach_tap_2", "انگشتان سریع", "۱,۵۰۰ بار کلیک کن", AchievementMetric.TOTAL_TAPS, 1_500, 1_200, 6),
        AchievementDefinition("ach_tap_3", "ماشین کلیک", "۱۰,۰۰۰ بار کلیک کن", AchievementMetric.TOTAL_TAPS, 10_000, 8_000, 15, "skin_015"),
        AchievementDefinition("ach_tap_4", "افسانه ضربه", "۵۰,۰۰۰ بار کلیک کن", AchievementMetric.TOTAL_TAPS, 50_000, 35_000, 40, "skin_072"),

        AchievementDefinition("ach_coin_1", "کیسه اول", "در مجموع ۵,۰۰۰ سکه جمع کن", AchievementMetric.TOTAL_COINS, 5_000, 500, 3),
        AchievementDefinition("ach_coin_2", "صراف خزانه", "در مجموع ۵۰,۰۰۰ سکه جمع کن", AchievementMetric.TOTAL_COINS, 50_000, 4_000, 12),
        AchievementDefinition("ach_coin_3", "تاجر پول سیاه", "در مجموع ۵۰۰,۰۰۰ سکه جمع کن", AchievementMetric.TOTAL_COINS, 500_000, 25_000, 30, "skin_054"),
        AchievementDefinition("ach_coin_4", "امپراتور تاریکی", "در مجموع ۵,۰۰۰,۰۰۰ سکه جمع کن", AchievementMetric.TOTAL_COINS, 5_000_000, 150_000, 80, "skin_108"),

        AchievementDefinition("ach_dia_1", "شکارچی الماس", "۵ الماس پیدا کن یا به‌دست آور", AchievementMetric.DIAMONDS_FOUND, 5, 600, 4),
        AchievementDefinition("ach_dia_2", "معدن‌چی الماس", "۵۰ الماس جمع‌آوری کن", AchievementMetric.DIAMONDS_FOUND, 50, 5_000, 15),
        AchievementDefinition("ach_dia_3", "گنجینه درخشان", "۲۵۰ الماس جمع‌آوری کن", AchievementMetric.DIAMONDS_FOUND, 250, 25_000, 45, "skin_090"),

        AchievementDefinition("ach_skin_1", "کلکسیونر تازه‌کار", "۵ اسکین متفاوت باز کن", AchievementMetric.SKINS_OWNED, 5, 800, 5),
        AchievementDefinition("ach_skin_2", "نگهبان اسکین‌ها", "۲۰ اسکین متفاوت باز کن", AchievementMetric.SKINS_OWNED, 20, 6_000, 18, "skin_033"),
        AchievementDefinition("ach_skin_3", "استاد کلکسیون", "۵۰ اسکین متفاوت باز کن", AchievementMetric.SKINS_OWNED, 50, 40_000, 60),

        AchievementDefinition("ach_upg_1", "مهندس خزانه", "در مجموع ۱۵ ارتقا بخر", AchievementMetric.TOTAL_UPGRADES, 15, 1_500, 8),
        AchievementDefinition("ach_streak_1", "وفادار خزانه", "۷ روز متوالی پاداش روزانه بگیر", AchievementMetric.DAILY_STREAK, 7, 10_000, 25)
    )

    val dailyRewards: List<DailyRewardDefinition> = listOf(
        DailyRewardDefinition(1, "روز ۱", coins = 300, diamonds = 2),
        DailyRewardDefinition(2, "روز ۲", coins = 750, diamonds = 4),
        DailyRewardDefinition(3, "روز ۳", coins = 1_500, diamonds = 5, fullEnergyRefill = true),
        DailyRewardDefinition(4, "روز ۴", coins = 3_000, diamonds = 8),
        DailyRewardDefinition(5, "روز ۵", coins = 6_000, diamonds = 12),
        DailyRewardDefinition(6, "روز ۶", coins = 12_000, diamonds = 16, fullEnergyRefill = true),
        DailyRewardDefinition(7, "روز ۷ (جک‌پات)", coins = 30_000, diamonds = 30, fullEnergyRefill = true, bonusSkinId = "skin_024")
    )

    val ranks: List<PlayerRank> = listOf(
        PlayerRank(1, "تازه‌وارد خزانه", 0L),
        PlayerRank(2, "سکه جمع‌کن", 1_000L),
        PlayerRank(3, "شاگرد صراف", 5_000L),
        PlayerRank(4, "صراف شب", 20_000L),
        PlayerRank(5, "معامله‌گر پنهان", 75_000L),
        PlayerRank(6, "شکارچی الماس", 250_000L),
        PlayerRank(7, "کلکسیونر بزرگ", 800_000L),
        PlayerRank(8, "ارباب خزانه", 2_500_000L),
        PlayerRank(9, "فرمانروای سایه", 8_000_000L),
        PlayerRank(10, "امپراتور پول سیاه", 25_000_000L)
    )

    fun rankForCoins(totalCoins: Long): PlayerRank {
        return ranks.lastOrNull { totalCoins >= it.minTotalCoins } ?: ranks.first()
    }

    fun nextRankForCoins(totalCoins: Long): PlayerRank? {
        return ranks.firstOrNull { totalCoins < it.minTotalCoins }
    }
}
