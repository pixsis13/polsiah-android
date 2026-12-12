package com.example

import com.example.data.PlayerProfile
import com.example.game.GameCatalog
import com.example.game.GameEngine
import com.example.game.SkinCatalog
import com.example.game.UpgradeCurrency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {
    @Test
    fun skinCatalogHasOver100UniqueSkinsWithAbilities() {
        val skins = SkinCatalog.allSkins
        assertTrue(skins.size >= 108)
        assertEquals(skins.size, skins.map { it.id }.toSet().size)
        assertTrue(skins.all { it.abilityTextFa.isNotBlank() && it.nameFa.isNotBlank() })
    }

    @Test
    fun upgradesHaveExponentialPricingAndBothCurrencies() {
        val coinUpgrades = GameCatalog.upgrades.filter { it.currency == UpgradeCurrency.COINS }
        val diamondUpgrades = GameCatalog.upgrades.filter { it.currency == UpgradeCurrency.DIAMONDS }
        assertTrue(coinUpgrades.isNotEmpty())
        assertTrue(diamondUpgrades.isNotEmpty())
        GameCatalog.upgrades.forEach { upgrade ->
            val c0 = upgrade.costForLevel(0)
            val c1 = upgrade.costForLevel(1)
            val c2 = upgrade.costForLevel(2)
            assertTrue(c1 > c0)
            assertTrue(c2 > c1)
        }
    }

    @Test
    fun energyRegenIsSlowAndCapped() {
        val baseProfile = PlayerProfile(userId = "u1", energy = 10L, lastEnergyRefillMs = 1_000_000L)
        val stats = GameEngine.computeStats(baseProfile)
        assertEquals(12.0, stats.regenSecondsPerEnergy, 0.01)

        // After 11 seconds -> still 0 gained
        val (after11s, secs11) = GameEngine.applySlowEnergyRegen(baseProfile, 1_011_000L)
        assertEquals(10L, after11s.energy)
        assertEquals(1, secs11)

        // After 24 seconds -> +2 energy
        val (after24s, _) = GameEngine.applySlowEnergyRegen(baseProfile, 1_024_000L)
        assertEquals(12L, after24s.energy)

        // Maxed upgrades + fastest regen skin must never go below MIN_REGEN_SECONDS (4.0s)
        val maxProfile = baseProfile.copy(
            equippedSkinId = SkinCatalog.allSkins.first { it.perkType.name == "ENERGY_REGEN_BOOST" }.id,
            upgradeLevels = mapOf("slow_charger" to 15L)
        )
        assertTrue(GameEngine.computeStats(maxProfile).regenSecondsPerEnergy >= GameEngine.MIN_REGEN_SECONDS)
    }

    @Test
    fun processTapStopsAtZeroEnergyAndAwardsCoins() {
        val emptyEnergy = PlayerProfile(userId = "u1", energy = 0L, lastEnergyRefillMs = 1_000_000L)
        assertNull(GameEngine.processTap(emptyEnergy, 1_001_000L))

        val ready = PlayerProfile(userId = "u1", energy = 50L, lastEnergyRefillMs = 1_000_000L)
        val outcome = GameEngine.processTap(ready, 1_001_000L, Random(42))
        assertNotNull(outcome)
        assertTrue(outcome!!.coinsGained >= 1L)
        assertEquals(1L, outcome.updatedProfile.totalTaps)
    }
}
