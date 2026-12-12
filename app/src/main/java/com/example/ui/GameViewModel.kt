package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameRepository
import com.example.data.LeaderboardEntry
import com.example.data.LeaderboardSort
import com.example.data.PlayerProfile
import com.example.game.AchievementDefinition
import com.example.game.CoinSkin
import com.example.game.ComputedPlayerStats
import com.example.game.DailyRewardDefinition
import com.example.game.GameCatalog
import com.example.game.GameEngine
import com.example.game.SkinCatalog
import com.example.game.UpgradeCurrency
import com.example.game.UpgradeDefinition
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class TapBurstEvent(
    val id: Long,
    val coins: Long,
    val diamonds: Int,
    val isCrit: Boolean,
    val energySaved: Boolean,
    val comboTriggered: Boolean,
    val droppedSkin: CoinSkin?
)

class GameViewModel(
    private val repository: GameRepository,
    private val currentUserId: String,
    private val defaultDisplayName: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<PlayerProfile>>(UiState.Loading)
    val uiState: StateFlow<UiState<PlayerProfile>> = _uiState.asStateFlow()

    private val _secondsUntilNextEnergy = MutableStateFlow(0)
    val secondsUntilNextEnergy: StateFlow<Int> = _secondsUntilNextEnergy.asStateFlow()

    private val _tapBursts = MutableStateFlow<List<TapBurstEvent>>(emptyList())
    val tapBursts: StateFlow<List<TapBurstEvent>> = _tapBursts.asStateFlow()

    private val _droppedSkinModal = MutableStateFlow<CoinSkin?>(null)
    val droppedSkinModal: StateFlow<CoinSkin?> = _droppedSkinModal.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _leaderboardSort = MutableStateFlow(LeaderboardSort.TOTAL_COINS)
    val leaderboardSort: StateFlow<LeaderboardSort> = _leaderboardSort.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = _leaderboardSort
        .flatMapLatest { sort -> repository.observeLeaderboard(sort) }
        .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing leaderboard", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "خطا در دریافت جدول رده‌بندی"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private var activeProfile: PlayerProfile? = null
    private var hasDirtyTapChanges = false
    private var syncDebounceJob: Job? = null
    private var burstSeq = 0L

    init {
        initializeAndObserve()
        startSlowEnergyTicker()
    }

    private fun initializeAndObserve() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val ensureResult = repository.ensurePlayerProfile(currentUserId, defaultDisplayName)
            ensureResult.onFailure { err ->
                _uiState.value = UiState.Error(err.localizedMessage ?: "خطا در بارگذاری اطلاعات بازیکن")
                return@launch
            }

            repository.observePlayerProfile(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing player profile", rootError)
                    _uiState.value = UiState.Error(rootError.localizedMessage ?: "خطا در همگام‌سازی پروفایل")
                }
                .collect { remote ->
                    if (remote != null && !hasDirtyTapChanges) {
                        val (synced, secs) = GameEngine.applySlowEnergyRegen(remote, System.currentTimeMillis())
                        activeProfile = synced
                        _secondsUntilNextEnergy.value = secs
                        _uiState.value = UiState.Success(synced)
                    }
                }
        }
    }

    private fun startSlowEnergyTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = activeProfile ?: continue
                val now = System.currentTimeMillis()
                val (updated, secs) = GameEngine.applySlowEnergyRegen(current, now)
                _secondsUntilNextEnergy.value = secs
                if (updated.energy != current.energy) {
                    activeProfile = updated
                    _uiState.value = UiState.Success(updated)
                    if (!hasDirtyTapChanges) {
                        hasDirtyTapChanges = true
                        scheduleDebouncedSync()
                    }
                }
            }
        }
    }

    fun onCoinTapped() {
        val current = activeProfile ?: return
        val now = System.currentTimeMillis()
        val outcome = GameEngine.processTap(current, now)
        if (outcome == null) {
            _toastMessage.value = "انرژی تمام شد! بازیابی انرژی بسیار کند است؛ کمی صبر کن."
            return
        }

        activeProfile = outcome.updatedProfile
        _uiState.value = UiState.Success(outcome.updatedProfile)
        hasDirtyTapChanges = true

        val (_, secs) = GameEngine.applySlowEnergyRegen(outcome.updatedProfile, now)
        _secondsUntilNextEnergy.value = secs

        val event = TapBurstEvent(
            id = ++burstSeq,
            coins = outcome.coinsGained,
            diamonds = outcome.diamondsGained,
            isCrit = outcome.isCrit,
            energySaved = outcome.energySaved,
            comboTriggered = outcome.comboTriggered,
            droppedSkin = outcome.droppedSkin
        )
        _tapBursts.value = (_tapBursts.value + event).takeLast(14)

        viewModelScope.launch {
            delay(950L)
            _tapBursts.value = _tapBursts.value.filterNot { it.id == event.id }
        }

        if (outcome.droppedSkin != null) {
            _droppedSkinModal.value = outcome.droppedSkin
            flushProgressNow()
        } else if (outcome.diamondsGained > 0) {
            _toastMessage.value = "الماس شکار شد! +${outcome.diamondsGained} 💎"
            flushProgressNow()
        } else {
            scheduleDebouncedSync()
        }
    }

    fun dismissDroppedSkinModal() {
        _droppedSkinModal.value = null
    }

    fun equipSkin(skinId: String) {
        val current = activeProfile ?: return
        if (!current.unlockedSkinIds.contains(skinId)) return
        val updated = current.copy(equippedSkinId = skinId)
        commitImmediate(updated, "اسکین ${SkinCatalog.getById(skinId).nameFa} فعال شد!")
    }

    fun buySkin(skin: CoinSkin) {
        val current = activeProfile ?: return
        if (current.unlockedSkinIds.contains(skin.id)) {
            equipSkin(skin.id)
            return
        }
        if (skin.diamondPrice <= 0) {
            _toastMessage.value = "این اسکین فقط از طریق شانس کلیک یا دستاورد باز می‌شود!"
            return
        }
        if (current.diamonds < skin.diamondPrice) {
            _toastMessage.value = "الماس کافی نداری! (${skin.diamondPrice} الماس لازم است)"
            return
        }
        val updated = current.copy(
            diamonds = current.diamonds - skin.diamondPrice.toLong(),
            unlockedSkinIds = (current.unlockedSkinIds + skin.id).distinct(),
            equippedSkinId = skin.id
        )
        commitImmediate(updated, "اسکین ${skin.nameFa} خریداری و فعال شد!")
    }

    fun buyUpgrade(upgrade: UpgradeDefinition) {
        val current = activeProfile ?: return
        val currentLvl = (current.upgradeLevels[upgrade.id] ?: 0L).toInt()
        if (currentLvl >= upgrade.maxLevel) {
            _toastMessage.value = "این ارتقا به حداکثر سطح رسیده است."
            return
        }
        val cost = upgrade.costForLevel(currentLvl)
        val updated = when (upgrade.currency) {
            UpgradeCurrency.COINS -> {
                if (current.coins < cost) {
                    _toastMessage.value = "سکه کافی نیست!"
                    return
                }
                current.copy(
                    coins = current.coins - cost,
                    upgradeLevels = current.upgradeLevels + (upgrade.id to (currentLvl + 1).toLong())
                )
            }
            UpgradeCurrency.DIAMONDS -> {
                if (current.diamonds < cost) {
                    _toastMessage.value = "الماس کافی نیست!"
                    return
                }
                current.copy(
                    diamonds = current.diamonds - cost,
                    upgradeLevels = current.upgradeLevels + (upgrade.id to (currentLvl + 1).toLong())
                )
            }
        }
        commitImmediate(updated, "${upgrade.titleFa} به سطح ${currentLvl + 1} ارتقا یافت!")
    }

    fun claimAchievement(achievement: AchievementDefinition) {
        val current = activeProfile ?: return
        if (current.claimedAchievementIds.contains(achievement.id)) return
        val progress = GameEngine.metricValue(current, achievement.metric)
        if (progress < achievement.target) return

        val nextSkins = if (achievement.rewardSkinId != null && !current.unlockedSkinIds.contains(achievement.rewardSkinId)) {
            current.unlockedSkinIds + achievement.rewardSkinId
        } else current.unlockedSkinIds

        val updated = current.copy(
            coins = current.coins + achievement.rewardCoins,
            totalCoins = current.totalCoins + achievement.rewardCoins,
            diamonds = current.diamonds + achievement.rewardDiamonds,
            totalDiamondsFound = current.totalDiamondsFound + achievement.rewardDiamonds,
            unlockedSkinIds = nextSkins,
            claimedAchievementIds = (current.claimedAchievementIds + achievement.id).distinct()
        )
        val skinSuffix = if (achievement.rewardSkinId != null) " + اسکین ویژه!" else ""
        commitImmediate(updated, "پاداش ${achievement.titleFa} دریافت شد!$skinSuffix")
    }

    fun isDailyRewardAvailable(profile: PlayerProfile): Boolean {
        val today = todayDateKey()
        return profile.lastDailyClaimDate != today
    }

    fun nextDailyRewardDay(profile: PlayerProfile): Int {
        val next = ((profile.dailyStreak % 7L) + 1L).toInt()
        return next.coerceIn(1, 7)
    }

    fun claimDailyReward() {
        val current = activeProfile ?: return
        val today = todayDateKey()
        if (current.lastDailyClaimDate == today) {
            _toastMessage.value = "پاداش امروز را قبلاً دریافت کرده‌ای!"
            return
        }
        val dayIndex = nextDailyRewardDay(current)
        val reward: DailyRewardDefinition = GameCatalog.dailyRewards[dayIndex - 1]
        val stats = GameEngine.computeStats(current)

        var bonusDiamonds = reward.diamonds
        var nextSkins = current.unlockedSkinIds
        var skinUnlockedMsg = ""
        if (reward.bonusSkinId != null) {
            if (!nextSkins.contains(reward.bonusSkinId)) {
                nextSkins = nextSkins + reward.bonusSkinId
                skinUnlockedMsg = " + اسکین ویژه ${SkinCatalog.getById(reward.bonusSkinId).nameFa}!"
            } else {
                bonusDiamonds += 15L
                skinUnlockedMsg = " + ۱۵ الماس جایگزین!"
            }
        }

        val nextEnergy = if (reward.fullEnergyRefill) {
            maxOf(current.energy, stats.maxEnergy.toLong())
        } else current.energy

        val updated = current.copy(
            coins = current.coins + reward.coins,
            totalCoins = current.totalCoins + reward.coins,
            diamonds = current.diamonds + bonusDiamonds,
            totalDiamondsFound = current.totalDiamondsFound + bonusDiamonds,
            energy = nextEnergy,
            lastEnergyRefillMs = if (reward.fullEnergyRefill) System.currentTimeMillis() else current.lastEnergyRefillMs,
            unlockedSkinIds = nextSkins,
            dailyStreak = current.dailyStreak + 1L,
            lastDailyClaimDate = today
        )
        commitImmediate(updated, "پاداش ${reward.titleFa} دریافت شد!$skinUnlockedMsg")
    }

    fun updateDisplayName(newName: String) {
        val current = activeProfile ?: return
        val trimmed = newName.trim().take(30)
        if (trimmed.isEmpty()) {
            _toastMessage.value = "نام بازیکن نمی‌تواند خالی باشد."
            return
        }
        val updated = current.copy(displayName = trimmed)
        commitImmediate(updated, "نام پروفایل به «$trimmed» تغییر یافت.")
    }

    fun setLeaderboardSort(sort: LeaderboardSort) {
        _leaderboardSort.value = sort
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun computedStats(profile: PlayerProfile): ComputedPlayerStats {
        return GameEngine.computeStats(profile)
    }

    private fun commitImmediate(updated: PlayerProfile, successMessage: String) {
        activeProfile = updated
        _uiState.value = UiState.Success(updated)
        hasDirtyTapChanges = true
        _toastMessage.value = successMessage
        flushProgressNow()
    }

    private fun scheduleDebouncedSync() {
        syncDebounceJob?.cancel()
        syncDebounceJob = viewModelScope.launch {
            delay(1200L)
            flushProgressNow()
        }
    }

    fun flushProgressNow() {
        syncDebounceJob?.cancel()
        val snapshot = activeProfile ?: return
        if (!hasDirtyTapChanges) return
        viewModelScope.launch {
            val result = repository.savePlayerProgress(snapshot)
            result.onSuccess {
                hasDirtyTapChanges = false
            }.onFailure { err ->
                Log.w(TAG, "Failed to sync progress", err)
            }
        }
    }

    override fun onCleared() {
        val snapshot = activeProfile
        if (snapshot != null && hasDirtyTapChanges) {
            kotlinx.coroutines.CoroutineScope(NonCancellable).launch {
                repository.savePlayerProgress(snapshot)
            }
        }
        super.onCleared()
    }

    private fun todayDateKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    private companion object {
        const val TAG = "GameViewModel"
    }
}
