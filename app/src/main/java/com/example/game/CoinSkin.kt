package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RarityBlackMoney
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityMythic
import com.example.ui.theme.RarityRare

enum class SkinRarity(val titleFa: String, val color: Color, val order: Int) {
    COMMON("معمولی", RarityCommon, 1),
    RARE("کمیاب", RarityRare, 2),
    EPIC("حماسی", RarityEpic, 3),
    MYTHIC("افسانه‌ای", RarityMythic, 4),
    BLACK_MONEY("پول سیاه", RarityBlackMoney, 5)
}

enum class SkinUnlockSource {
    STARTER,
    SHOP_OR_DROP,
    DROP_ONLY,
    ACHIEVEMENT
}

enum class SkinPerkType {
    FLAT_COIN_BONUS,        // +value coins per tap
    COIN_PERCENT_MULTIPLIER,// +value% total coins per tap
    DIAMOND_CHANCE_BOOST,   // +value% multiplier on diamond drop chance (e.g., 25 = +25%)
    SKIN_CHANCE_BOOST,      // +value% multiplier on skin drop chance
    MAX_ENERGY_BONUS,       // +value max energy
    ENERGY_REGEN_BOOST,     // +value% faster energy regen (capped safely)
    CRIT_CHANCE_BOOST,      // +value% extra critical hit chance
    ENERGY_SAVER_CHANCE,    // +value% chance tap costs 0 energy
    CRIT_DIAMOND_CHANCE,    // +value% chance a crit also awards +1 diamond
    COMBO_STREAK_BONUS      // +value bonus coins every 10th tap
}

enum class CoinMotif(val grid: List<String>) {
    SIYAH_MARK(listOf(
        "....1111....",
        "..11222211..",
        ".1221111221.",
        ".121....121.",
        ".121.22.121.",
        ".1212222121.",
        ".1212222121.",
        ".121.22.121.",
        ".121....121.",
        ".1221111221.",
        "..11222211..",
        "....1111...."
    )),
    DIAMOND(listOf(
        "............",
        "...111111...",
        "..12211221..",
        ".1222112221.",
        ".1111221111.",
        ".1212222121.",
        "..12122121..",
        "...121121...",
        "....1221....",
        ".....11.....",
        "............",
        "............"
    )),
    CROWN(listOf(
        "............",
        ".1........1.",
        ".11..22..11.",
        ".121.22.121.",
        ".1221221221.",
        ".1222222221.",
        ".1121221211.",
        ".1222222221.",
        ".1111111111.",
        "..22222222..",
        "............",
        "............"
    )),
    SKULL(listOf(
        "...111111...",
        "..12222221..",
        ".1222222221.",
        ".1211221121.",
        ".1211221121.",
        ".1222112221.",
        "..12222221..",
        "...121212...",
        "...121212...",
        "....1111....",
        "............",
        "............"
    )),
    FLAME(listOf(
        ".....1......",
        "....121.....",
        "...1221.....",
        "..122211....",
        "..1212211...",
        ".122122211..",
        ".122221221..",
        ".122211221..",
        "..1221121...",
        "...12221....",
        "....111.....",
        "............"
    )),
    LIGHTNING(listOf(
        "......111...",
        ".....1221...",
        "....1221....",
        "...1221.....",
        "..12222221..",
        "..1112221...",
        "....1221....",
        "...1221.....",
        "..1221......",
        "..121.......",
        "..11........",
        "............"
    )),
    SWORD(listOf(
        ".........11.",
        "........121.",
        ".......121..",
        "......121...",
        ".....121....",
        "..1.121.....",
        "...121......",
        "..111.......",
        ".1211.......",
        "121..1......",
        "11..........",
        "............"
    )),
    SHIELD(listOf(
        "..11111111..",
        ".1222112221.",
        ".1222112221.",
        ".1211221121.",
        ".1222112221.",
        ".1222112221.",
        "..12222221..",
        "..12222221..",
        "...122221...",
        "....1221....",
        ".....11.....",
        "............"
    )),
    CRESCENT(listOf(
        "....11111...",
        "..11222211..",
        ".1222111....",
        ".1221.......",
        "1221.....2..",
        "1221....222.",
        "1221.....2..",
        ".1221.......",
        ".1222111....",
        "..11222211..",
        "....11111...",
        "............"
    )),
    EYE(listOf(
        "............",
        "....1111....",
        "..11222211..",
        ".1221111221.",
        "121122221121",
        "121221122121",
        "121221122121",
        "121122221121",
        ".1221111221.",
        "..11222211..",
        "....1111....",
        "............"
    )),
    STAR(listOf(
        ".....11.....",
        ".....11.....",
        "....1221....",
        ".1111221111.",
        "122222222221",
        "..12222221..",
        "...122221...",
        "..12211221..",
        ".1221..1221.",
        ".111....111.",
        "............",
        "............"
    )),
    CLOVER(listOf(
        "...11..11...",
        "..12211221..",
        "..12211221..",
        "...112211...",
        ".1122222211.",
        "122212212221",
        "122212212221",
        ".11..11..11.",
        ".....11.....",
        "....121.....",
        "....11......",
        "............"
    )),
    GHOST(listOf(
        "...111111...",
        "..12222221..",
        ".1222222221.",
        ".1211221121.",
        ".1211221121.",
        ".1222222221.",
        ".1222222221.",
        ".1222222221.",
        ".1212212211.",
        ".11.11.111..",
        "............",
        "............"
    )),
    ALIEN(listOf(
        "..1......1..",
        "...1....1...",
        "..11111111..",
        ".1222222221.",
        "121122221121",
        "121122221121",
        "122222222221",
        ".1221111221.",
        "..12222221..",
        "...1.11.1...",
        "............",
        "............"
    )),
    CHIP(listOf(
        "..1.1..1.1..",
        ".1111111111.",
        "..12222221..",
        "111211112111",
        "..12122121..",
        "111212212111",
        "..12111121..",
        "111222222111",
        "..11111111..",
        ".11.1..1.11.",
        "............",
        "............"
    )),
    PHOENIX(listOf(
        ".....11.....",
        "....1221....",
        ".1..1221..1.",
        "121.1221.121",
        "122122221221",
        ".1222112221.",
        "..12211221..",
        "...122221...",
        "..12122121..",
        ".121.11.121.",
        ".11......11.",
        "............"
    )),
    INFINITY(listOf(
        "............",
        "............",
        "..111..111..",
        ".1222112221.",
        "122112211221",
        "122112211221",
        ".1222112221.",
        "..111..111..",
        "............",
        "............",
        "............",
        "............"
    )),
    BLACK_VAULT(listOf(
        ".1111111111.",
        "122222222221",
        "121111111121",
        "121221122121",
        "121212212121",
        "121122221121",
        "121122221121",
        "121212212121",
        "121221122121",
        "121111111121",
        "122222222221",
        ".1111111111."
    ))
}

data class CoinPalette(
    val outerRim: Color,
    val innerRim: Color,
    val facePrimary: Color,
    val faceShadow: Color,
    val emblemPrimary: Color,
    val emblemAccent: Color,
    val aura: Color
)

data class CoinSkin(
    val id: String,
    val index: Int,
    val nameFa: String,
    val rarity: SkinRarity,
    val unlockSource: SkinUnlockSource,
    val diamondPrice: Int,
    val motif: CoinMotif,
    val palette: CoinPalette,
    val perkType: SkinPerkType,
    val perkValue: Double,
    val abilityTextFa: String
)

object SkinCatalog {
    private val themePalettes = listOf(
        // 0: Classic Obsidian Gold
        CoinPalette(Color(0xFF1A1D2E), Color(0xFFFFD23F), Color(0xFF2B2F4A), Color(0xFF181B2C), Color(0xFFFFD23F), Color(0xFFFFF3B0), Color(0xFFFFD23F)),
        // 1: Cyber Neon Cyan
        CoinPalette(Color(0xFF0A192F), Color(0xFF00E5FF), Color(0xFF112240), Color(0xFF071122), Color(0xFF00E5FF), Color(0xFFE0FBFC), Color(0xFF00E5FF)),
        // 2: Blood Crimson
        CoinPalette(Color(0xFF2B0A16), Color(0xFFFF3B5C), Color(0xFF4A1024), Color(0xFF210710), Color(0xFFFF6B8B), Color(0xFFFFD6DF), Color(0xFFFF3B5C)),
        // 3: Emerald Mint
        CoinPalette(Color(0xFF0B291E), Color(0xFF38E54D), Color(0xFF124231), Color(0xFF081F17), Color(0xFF6BF178), Color(0xFFD9FFE0), Color(0xFF38E54D)),
        // 4: Royal Amethyst
        CoinPalette(Color(0xFF1D0E33), Color(0xFFC084FC), Color(0xFF311854), Color(0xFF140924), Color(0xFFD8B4FE), Color(0xFFF5E8FF), Color(0xFFC084FC)),
        // 5: Solar Inferno
        CoinPalette(Color(0xFF331407), Color(0xFFFF7B00), Color(0xFF57240D), Color(0xFF240D04), Color(0xFFFFB703), Color(0xFFFFF1C2), Color(0xFFFF7B00)),
        // 6: Glacier Frost
        CoinPalette(Color(0xFF0F2438), Color(0xFF7DD3FC), Color(0xFF1B3B59), Color(0xFF0A1826), Color(0xFFBAE6FD), Color(0xFFFFFFFF), Color(0xFF7DD3FC)),
        // 7: Toxic Acid
        CoinPalette(Color(0xFF18240B), Color(0xFFA3E635), Color(0xFF293D13), Color(0xFF101707), Color(0xFFD9F99D), Color(0xFFF7FEE7), Color(0xFFA3E635)),
        // 8: Rose Quartz
        CoinPalette(Color(0xFF2E1023), Color(0xFFF472B6), Color(0xFF4D1A3B), Color(0xFF1F0A17), Color(0xFFFBCFE8), Color(0xFFFFF1F8), Color(0xFFF472B6)),
        // 9: Bronze Antique
        CoinPalette(Color(0xFF26170F), Color(0xFFD97706), Color(0xFF452B1C), Color(0xFF1A0F0A), Color(0xFFFBBF24), Color(0xFFFEF3C7), Color(0xFFD97706)),
        // 10: Midnight Silver
        CoinPalette(Color(0xFF161B26), Color(0xFFCBD5E1), Color(0xFF293245), Color(0xFF0F131C), Color(0xFFF1F5F9), Color(0xFFFFFFFF), Color(0xFF94A3B8)),
        // 11: Void Black-Money
        CoinPalette(Color(0xFF06060A), Color(0xFFFF2A5F), Color(0xFF120C1F), Color(0xFF040407), Color(0xFF00F5D4), Color(0xFFFFD23F), Color(0xFFFF2A5F))
    )

    private val prefixes = listOf(
        "سکه", "نشان", "مدال", "مُهر", "تاج", "تراشه", "نگین", "طلسم", "سپر"
    )
    private val adjectives = listOf(
        "تاریک", "نئونی", "یاقوتی", "زمردین", "بنفش", "آتشین",
        "یخی", "اسیدی", "صورتی", "برنزی", "نقره‌ای", "پول سیاه"
    )
    private val motifTitles = listOf(
        "سیاه‌چاله", "الماس", "تاج شاهی", "جمجمه", "شعله", "صاعقه",
        "شمشیر", "سپر", "هلال ماه", "چشم شب", "ستاره", "شبدر",
        "روح", "بیگانه", "سایبری", "ققنوس", "بی‌نهایت", "خزانه"
    )

    val allSkins: List<CoinSkin> by lazy { buildAll108Skins() }

    private fun buildAll108Skins(): List<CoinSkin> {
        val list = ArrayList<CoinSkin>(108)
        val motifs = CoinMotif.entries
        val perks = SkinPerkType.entries
        val achievementSkinIndices = setOf(15, 33, 54, 72, 90, 108)

        for (i in 1..108) {
            val id = String.format("skin_%03d", i)
            val paletteIdx = (i - 1) % themePalettes.size
            val motifIdx = ((i - 1) * 5 + (i - 1) / 12) % motifs.size
            val palette = themePalettes[paletteIdx]
            val motif = motifs[motifIdx]

            val rarity = when {
                i == 1 -> SkinRarity.COMMON
                i <= 36 -> SkinRarity.COMMON
                i <= 66 -> SkinRarity.RARE
                i <= 88 -> SkinRarity.EPIC
                i <= 102 -> SkinRarity.MYTHIC
                else -> SkinRarity.BLACK_MONEY
            }

            val unlockSource = when {
                i == 1 -> SkinUnlockSource.STARTER
                i in achievementSkinIndices -> SkinUnlockSource.ACHIEVEMENT
                rarity == SkinRarity.BLACK_MONEY && i % 2 == 1 -> SkinUnlockSource.DROP_ONLY
                i % 7 == 0 && rarity.order >= 3 -> SkinUnlockSource.DROP_ONLY
                else -> SkinUnlockSource.SHOP_OR_DROP
            }

            val diamondPrice = when (unlockSource) {
                SkinUnlockSource.STARTER -> 0
                SkinUnlockSource.ACHIEVEMENT -> 0
                SkinUnlockSource.DROP_ONLY -> 0
                SkinUnlockSource.SHOP_OR_DROP -> when (rarity) {
                    SkinRarity.COMMON -> 8 + (i % 7) * 2
                    SkinRarity.RARE -> 22 + (i % 9) * 4
                    SkinRarity.EPIC -> 55 + (i % 8) * 9
                    SkinRarity.MYTHIC -> 130 + (i % 6) * 20
                    SkinRarity.BLACK_MONEY -> 280 + (i % 4) * 45
                }
            }

            val perkType = if (i == 1) SkinPerkType.FLAT_COIN_BONUS else perks[(i * 3 + motifIdx) % perks.size]
            val tierScale = rarity.order
            val variant = ((i - 1) % 5) + 1
            val (perkValue, abilityText) = buildPerk(perkType, tierScale, variant, i == 1)

            val nameFa = when (i) {
                1 -> "سکه پول سیاه کلاسیک"
                108 -> "مُهر امپراتور پول سیاه"
                else -> "${prefixes[(i - 1) % prefixes.size]} ${motifTitles[motifIdx]} ${adjectives[paletteIdx]}"
            }

            list.add(
                CoinSkin(
                    id = id,
                    index = i,
                    nameFa = nameFa,
                    rarity = rarity,
                    unlockSource = unlockSource,
                    diamondPrice = diamondPrice,
                    motif = motif,
                    palette = palette,
                    perkType = perkType,
                    perkValue = perkValue,
                    abilityTextFa = abilityText
                )
            )
        }
        return list
    }

    private fun buildPerk(
        perkType: SkinPerkType,
        tierScale: Int,
        variant: Int,
        isStarter: Boolean
    ): Pair<Double, String> {
        if (isStarter) return 0.0 to "اسکین پایه خزانه (بدون پاداش اضافه)"
        return when (perkType) {
            SkinPerkType.FLAT_COIN_BONUS -> {
                val bonus = (tierScale * tierScale * 2 + variant * tierScale).toDouble()
                bonus to "+${bonus.toInt()} سکه اضافه در هر کلیک"
            }
            SkinPerkType.COIN_PERCENT_MULTIPLIER -> {
                val pct = (tierScale * 14 + variant * 4).toDouble()
                pct to "+${pct.toInt()}٪ ضریب درآمد سکه"
            }
            SkinPerkType.DIAMOND_CHANCE_BOOST -> {
                val pct = (tierScale * 20 + variant * 6).toDouble()
                pct to "+${pct.toInt()}٪ افزایش شانس یافتن الماس"
            }
            SkinPerkType.SKIN_CHANCE_BOOST -> {
                val pct = (tierScale * 22 + variant * 8).toDouble()
                pct to "+${pct.toInt()}٪ افزایش شانس دراپ اسکین"
            }
            SkinPerkType.MAX_ENERGY_BONUS -> {
                val extra = (tierScale * 25 + variant * 8).toDouble()
                extra to "+${extra.toInt()} ظرفیت حداکثر انرژی"
            }
            SkinPerkType.ENERGY_REGEN_BOOST -> {
                val pct = (tierScale * 7 + variant * 2).coerceAtMost(45).toDouble()
                pct to "+${pct.toInt()}٪ سرعت بازیابی انرژی"
            }
            SkinPerkType.CRIT_CHANCE_BOOST -> {
                val pct = (tierScale * 3 + variant).coerceAtMost(22).toDouble()
                pct to "+${pct.toInt()}٪ شانس ضربه بحرانی (۳ برابر)"
            }
            SkinPerkType.ENERGY_SAVER_CHANCE -> {
                val pct = (tierScale * 4 + variant * 2).coerceAtMost(28).toDouble()
                pct to "${pct.toInt()}٪ شانس کلیک بدون مصرف انرژی"
            }
            SkinPerkType.CRIT_DIAMOND_CHANCE -> {
                val pct = (tierScale * 2 + variant).coerceAtMost(16).toDouble()
                pct to "${pct.toInt()}٪ شانس الماس جایزه هنگام ضربه بحرانی"
            }
            SkinPerkType.COMBO_STREAK_BONUS -> {
                val bonus = (tierScale * 12 + variant * 5).toDouble()
                bonus to "هر ۱۰ کلیک پیاپی +${bonus.toInt()} سکه جایزه"
            }
        }
    }

    fun getById(id: String): CoinSkin = allSkins.firstOrNull { it.id == id } ?: allSkins.first()
}
