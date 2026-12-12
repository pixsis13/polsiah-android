package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

enum class LeaderboardSort(val fieldName: String, val titleFa: String) {
    TOTAL_COINS("totalCoins", "بیشترین سکه"),
    DIAMONDS("diamonds", "بیشترین الماس"),
    SKINS("unlockedSkinsCount", "کلکسیون اسکین")
}

class GameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("کاربر باید با حساب گوگل وارد شده باشد.")
    }

    fun observePlayerProfile(userId: String): Flow<PlayerProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "کاربر احراز هویت شده تغییر کرده است." }
        val docRef = db.collection("users").document(userId)
        val path = docRef.path
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        PlayerProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensurePlayerProfile(
        userId: String,
        defaultDisplayName: String
    ): Result<PlayerProfile> {
        val userPath = "users/$userId"
        val lbPath = "leaderboard/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "کاربر احراز هویت شده تغییر کرده است." }

            val userRef = db.collection("users").document(uid)
            val snapshot = userRef.get().await()
            val profile = if (snapshot.exists()) {
                snapshot.toObject(
                    PlayerProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: createInitialProfile(uid, defaultDisplayName)
            } else {
                val initial = createInitialProfile(uid, defaultDisplayName)
                userRef.set(initial.toCreateMap()).await()
                initial
            }

            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnap = lbRef.get().await()
            if (!lbSnap.exists()) {
                lbRef.set(profile.toLeaderboardMap()).await()
            }
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "$userPath / $lbPath")
            Result.failure(e)
        }
    }

    suspend fun savePlayerProgress(profile: PlayerProfile): Result<Unit> {
        val userPath = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId) { "تغییر حساب غیرمجاز است." }
            val userRef = db.collection("users").document(uid)
            val lbRef = db.collection("leaderboard").document(uid)

            val batch = db.batch()
            batch.update(userRef, profile.toPartialUpdateMap())
            batch.set(lbRef, profile.toLeaderboardMap())
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userPath)
            Result.failure(e)
        }
    }

    fun observeLeaderboard(sort: LeaderboardSort): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .orderBy(sort.fieldName, Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    private fun createInitialProfile(uid: String, defaultName: String): PlayerProfile {
        val cleanName = defaultName.trim().take(30).ifEmpty { "بازیکن خزانه" }
        return PlayerProfile(
            userId = uid,
            displayName = cleanName,
            coins = 0L,
            totalCoins = 0L,
            diamonds = 0L,
            totalDiamondsFound = 0L,
            totalTaps = 0L,
            totalCrits = 0L,
            tapsSinceLastSkin = 0L,
            energy = 100L,
            lastEnergyRefillMs = System.currentTimeMillis(),
            equippedSkinId = "skin_001",
            unlockedSkinIds = listOf("skin_001"),
            upgradeLevels = emptyMap(),
            claimedAchievementIds = emptyList(),
            dailyStreak = 0L,
            lastDailyClaimDate = ""
        )
    }
}
