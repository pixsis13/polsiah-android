package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.GameRepository
import com.example.game.GameCatalog
import com.example.game.GameEngine
import com.example.ui.GameViewModel
import com.example.ui.UiState
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelVaultBackground
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.TapScreen
import com.example.ui.theme.BlackMoneyCrimson
import com.example.ui.theme.CoinGold
import com.example.ui.theme.PoolSiyahTheme
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBlack
import com.example.ui.theme.VaultNavy
import com.example.ui.theme.VaultSurface
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

sealed class AppRoute(
    val route: String,
    val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    data object Tap : AppRoute("tap", R.string.nav_tap, Icons.Filled.MonetizationOn, Icons.Outlined.MonetizationOn, "nav_tap")
    data object Shop : AppRoute("shop", R.string.nav_shop, Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_shop")
    data object Leaderboard : AppRoute("leaderboard", R.string.nav_leaderboard, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_leaderboard")
    data object Achievements : AppRoute("achievements", R.string.nav_achievements, Icons.Filled.MilitaryTech, Icons.Outlined.MilitaryTech, "nav_achievements")
    data object Profile : AppRoute("profile", R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                PoolSiyahTheme {
                    AppContent()
                }
            }
        }
    }
}

@Composable
fun AppContent() {
    val auth = remember { Firebase.auth }
    val currentUserState = remember { androidx.compose.runtime.mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUserState.value = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUserState.value
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUserState.value = auth.currentUser
            }
        )
    } else {
        val uid = user.uid
        val defaultName = user.displayName?.takeIf { it.isNotBlank() } ?: "بازیکن خزانه"
        key(uid) {
            AuthenticatedGameShell(
                currentUserId = uid,
                defaultDisplayName = defaultName,
                onSignedOut = {
                    currentUserState.value = auth.currentUser
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedGameShell(
    currentUserId: String,
    defaultDisplayName: String,
    onSignedOut: () -> Unit
) {
    val viewModel: GameViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GameViewModel(
                    repository = GameRepository(db),
                    currentUserId = currentUserId,
                    defaultDisplayName = defaultDisplayName
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val secondsUntilNextEnergy by viewModel.secondsUntilNextEnergy.collectAsStateWithLifecycle()
    val tapBursts by viewModel.tapBursts.collectAsStateWithLifecycle()
    val droppedSkinModal by viewModel.droppedSkinModal.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val leaderboardSort by viewModel.leaderboardSort.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    val navController = rememberNavController()
    val routes = remember {
        listOf(
            AppRoute.Tap,
            AppRoute.Shop,
            AppRoute.Leaderboard,
            AppRoute.Achievements,
            AppRoute.Profile
        )
    }

    val profile = (uiState as? UiState.Success)?.data
    val claimableAchievementsCount = remember(profile) {
        if (profile == null) 0
        else GameCatalog.achievements.count { ach ->
            !profile.claimedAchievementIds.contains(ach.id) &&
                GameEngine.metricValue(profile, ach.metric) >= ach.target
        }
    }
    val dailyAvailable = remember(profile) {
        profile != null && viewModel.isDailyRewardAvailable(profile)
    }

    Scaffold(
        containerColor = VaultBlack,
        contentWindowInsets = WindowInsets.navigationBars,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = VaultNavy,
                contentColor = CoinGold,
                tonalElevation = 0.dp
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                routes.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    val badgeCount = when (item) {
                        AppRoute.Achievements -> claimableAchievementsCount + (if (dailyAvailable) 1 else 0)
                        else -> 0
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        modifier = Modifier.testTag(item.testTag),
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (badgeCount > 0) {
                                        Badge(containerColor = BlackMoneyCrimson) {
                                            Text("$badgeCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(id = item.labelResId)
                                )
                            }
                        },
                        label = {
                            Text(
                                text = stringResource(id = item.labelResId),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CoinGold,
                            selectedTextColor = CoinGold,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = VaultSurface
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        PixelVaultBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = CoinGold)
                            Text(
                                text = "در حال باز کردن خزانه پول سیاه...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelPanel(
                            backgroundColor = VaultNavy,
                            borderColor = BlackMoneyCrimson
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                PixelButton(
                                    onClick = { viewModel.flushProgressNow() },
                                    modifier = Modifier.padding(top = 12.dp)
                                ) {
                                    Text("تلاش مجدد", color = VaultBlack)
                                }
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    val activeProfile = state.data
                    val stats = viewModel.computedStats(activeProfile)
                    NavHost(
                        navController = navController,
                        startDestination = AppRoute.Tap.route,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(AppRoute.Tap.route) {
                            TapScreen(
                                profile = activeProfile,
                                stats = stats,
                                secondsUntilNextEnergy = secondsUntilNextEnergy,
                                tapBursts = tapBursts,
                                droppedSkinModal = droppedSkinModal,
                                isDailyAvailable = dailyAvailable,
                                nextDailyDay = viewModel.nextDailyRewardDay(activeProfile),
                                onCoinTap = viewModel::onCoinTapped,
                                onDismissDroppedSkin = viewModel::dismissDroppedSkinModal,
                                onEquipSkin = viewModel::equipSkin,
                                onClaimDailyReward = viewModel::claimDailyReward
                            )
                        }
                        composable(AppRoute.Shop.route) {
                            ShopScreen(
                                profile = activeProfile,
                                onBuyUpgrade = viewModel::buyUpgrade,
                                onBuySkin = viewModel::buySkin,
                                onEquipSkin = viewModel::equipSkin
                            )
                        }
                        composable(AppRoute.Leaderboard.route) {
                            LeaderboardScreen(
                                currentUserId = currentUserId,
                                activeSort = leaderboardSort,
                                leaderboardState = leaderboardState,
                                onSelectSort = viewModel::setLeaderboardSort
                            )
                        }
                        composable(AppRoute.Achievements.route) {
                            AchievementsScreen(
                                profile = activeProfile,
                                isDailyAvailable = dailyAvailable,
                                nextDailyDay = viewModel.nextDailyRewardDay(activeProfile),
                                onClaimDailyReward = viewModel::claimDailyReward,
                                onClaimAchievement = viewModel::claimAchievement
                            )
                        }
                        composable(AppRoute.Profile.route) {
                            ProfileScreen(
                                profile = activeProfile,
                                stats = stats,
                                onUpdateDisplayName = viewModel::updateDisplayName,
                                onSignedOut = onSignedOut
                            )
                        }
                    }
                }
            }
        }
    }
}
