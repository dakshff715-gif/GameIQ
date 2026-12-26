package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.EsportsBackground
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GameIQViewModel
import kotlinx.coroutines.launch

enum class GameIQRoute(
    val route: String,
    val title: String,
    val shortTitle: String,
    val icon: ImageVector,
    val showInBottomBar: Boolean = false
) {
    DASHBOARD("dashboard", "Home Dashboard", "Home", Icons.Filled.Dashboard, true),
    SELECT_GAME("select_game", "Select Game", "Games", Icons.Filled.SportsEsports, false),
    MY_STATS("my_stats", "My Statistics", "Stats", Icons.Filled.AddChart, true),
    AI_ANALYSIS("ai_analysis", "AI Analysis", "Analyze", Icons.Filled.AutoAwesome, true),
    AI_COACH("ai_coach", "AI Gaming Coach", "Coach", Icons.Filled.Chat, true),
    TRAINING("training", "Training Center", "Train", Icons.Filled.FitnessCenter, true),
    HISTORY("history", "Performance History", "History", Icons.Filled.Timeline, false),
    PROFILE("profile", "My Profile", "Profile", Icons.Filled.Person, false),
    SETTINGS("settings", "Settings", "Settings", Icons.Filled.Settings, false)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    viewModel: GameIQViewModel
) {
    val snapshot by viewModel.uiSnapshot.collectAsStateWithLifecycle()
    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val ocrState by viewModel.ocrState.collectAsStateWithLifecycle()
    val apiLookupState by viewModel.apiLookupState.collectAsStateWithLifecycle()
    val isCoachSending by viewModel.isCoachSending.collectAsStateWithLifecycle()
    val feedbackBanner by viewModel.feedbackBanner.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: GameIQRoute.DASHBOARD.route

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(feedbackBanner) {
        feedbackBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedbackBanner()
        }
    }

    fun navigateTo(route: GameIQRoute) {
        navController.navigate(route.route) {
            popUpTo(GameIQRoute.DASHBOARD.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 840.dp

        EsportsBackground(glowEnabled = snapshot.settings.neonGlowEffects) {
            if (isWideLayout) {
                // Desktop / Tablet Adaptive Esports Rail + Multi-Column Content
                Row(modifier = Modifier.fillMaxSize()) {
                    Surface(
                        modifier = Modifier
                            .width(236.dp)
                            .fillMaxHeight(),
                        color = ObsidianSurface.copy(alpha = 0.94f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "GAMEIQ",
                                style = MaterialTheme.typography.headlineMedium,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                            Text(
                                text = "Active: ${snapshot.selectedGame.shortName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonPurple,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            GameIQRoute.entries.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationDrawerItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = { Icon(dest.icon, contentDescription = dest.title) },
                                    label = { Text(dest.title) },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = CyberCyan.copy(alpha = 0.16f),
                                        selectedIconColor = CyberCyan,
                                        selectedTextColor = CyberCyan,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextPrimary
                                    ),
                                    modifier = Modifier.testTag("nav_rail_${dest.route}")
                                )
                            }
                        }
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                            GameIQNavHost(
                                navController = navController,
                                viewModel = viewModel,
                                snapshot = snapshot,
                                analysisState = analysisState,
                                ocrState = ocrState,
                                apiLookupState = apiLookupState,
                                isCoachSending = isCoachSending,
                                isWideLayout = true,
                                onNavigate = ::navigateTo
                            )
                        }
                    }
                }
            } else {
                // Mobile Layout: Drawer with ALL 9 sections + Top Bar + Bottom 5-hub NavigationBar
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerContainerColor = ObsidianSurface,
                            drawerContentColor = TextPrimary
                        ) {
                            Column(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "GAMEIQ • COMMAND HUB",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                                GameIQRoute.entries.forEach { dest ->
                                    NavigationDrawerItem(
                                        selected = currentRoute == dest.route,
                                        onClick = {
                                            navigateTo(dest)
                                            scope.launch { drawerState.close() }
                                        },
                                        icon = { Icon(dest.icon, contentDescription = dest.title) },
                                        label = { Text(dest.title) },
                                        colors = NavigationDrawerItemDefaults.colors(
                                            selectedContainerColor = CyberCyan.copy(alpha = 0.16f),
                                            selectedIconColor = CyberCyan,
                                            selectedTextColor = CyberCyan,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextPrimary
                                        ),
                                        modifier = Modifier.testTag("drawer_nav_${dest.route}")
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "App developed by DAKSH",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }
                ) {
                    Scaffold(
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            TopAppBar(
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = GameIQRoute.entries.firstOrNull { it.route == currentRoute }?.title ?: "GameIQ",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                },
                                navigationIcon = {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("open_drawer_button")
                                    ) {
                                        Icon(Icons.Filled.Menu, contentDescription = "Open navigation menu", tint = CyberCyan)
                                    }
                                },
                                actions = {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 10.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(GlassCardElevated)
                                            .clickable { navigateTo(GameIQRoute.SELECT_GAME) }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                            .testTag("topbar_game_pill")
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Filled.SportsEsports,
                                                contentDescription = "Select Game",
                                                tint = snapshot.selectedGame.accentColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = snapshot.selectedGame.shortName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = ObsidianVoid.copy(alpha = 0.88f)
                                )
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = ObsidianSurface.copy(alpha = 0.96f),
                                contentColor = CyberCyan
                            ) {
                                GameIQRoute.entries.filter { it.showInBottomBar }.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest) },
                                        icon = { Icon(dest.icon, contentDescription = dest.title) },
                                        label = { Text(dest.shortTitle) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = CyberCyan,
                                            selectedTextColor = CyberCyan,
                                            indicatorColor = CyberCyan.copy(alpha = 0.16f),
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${dest.route}")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                            GameIQNavHost(
                                navController = navController,
                                viewModel = viewModel,
                                snapshot = snapshot,
                                analysisState = analysisState,
                                ocrState = ocrState,
                                apiLookupState = apiLookupState,
                                isCoachSending = isCoachSending,
                                isWideLayout = false,
                                onNavigate = ::navigateTo
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameIQNavHost(
    navController: androidx.navigation.NavHostController,
    viewModel: GameIQViewModel,
    snapshot: com.example.ui.viewmodel.GameIQUiSnapshot,
    analysisState: com.example.domain.model.UiState<com.example.domain.model.AiAnalysisReport>,
    ocrState: com.example.domain.model.UiState<com.example.domain.model.OcrExtractionResult>,
    apiLookupState: com.example.domain.model.UiState<String>,
    isCoachSending: Boolean,
    isWideLayout: Boolean,
    onNavigate: (GameIQRoute) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = GameIQRoute.DASHBOARD.route
    ) {
        composable(GameIQRoute.DASHBOARD.route) {
            DashboardScreen(
                snapshot = snapshot,
                isWideLayout = isWideLayout,
                onNavigateToGames = { onNavigate(GameIQRoute.SELECT_GAME) },
                onNavigateToStatsInput = { onNavigate(GameIQRoute.MY_STATS) },
                onNavigateToAiAnalysis = { onNavigate(GameIQRoute.AI_ANALYSIS) },
                onNavigateToCoach = { onNavigate(GameIQRoute.AI_COACH) },
                onLoadSampleStats = { viewModel.loadSampleDemoStats() }
            )
        }
        composable(GameIQRoute.SELECT_GAME.route) {
            SelectGameScreen(
                snapshot = snapshot,
                isWideLayout = isWideLayout,
                onSelectGame = { id ->
                    viewModel.selectGame(id)
                    onNavigate(GameIQRoute.DASHBOARD)
                }
            )
        }
        composable(GameIQRoute.MY_STATS.route) {
            StatisticsInputScreen(
                snapshot = snapshot,
                ocrState = ocrState,
                apiLookupState = apiLookupState,
                onSaveStats = viewModel::saveGameStats,
                onScanScreenshot = viewModel::scanScreenshot,
                onVerifyMinecraftId = viewModel::verifyMinecraftId,
                onAddMatchLog = viewModel::addMatchLog,
                onImportMatchesCsv = viewModel::importMatchesCsv
            )
        }
        composable(GameIQRoute.AI_ANALYSIS.route) {
            AiAnalysisScreen(
                snapshot = snapshot,
                analysisState = analysisState,
                isPlaceholderAi = viewModel.isUsingPlaceholderAi,
                onRunAnalysis = viewModel::runAiAnalysis,
                onGoToStatsInput = { onNavigate(GameIQRoute.MY_STATS) }
            )
        }
        composable(GameIQRoute.AI_COACH.route) {
            AiCoachChatScreen(
                snapshot = snapshot,
                isSending = isCoachSending,
                isPlaceholderAi = viewModel.isUsingPlaceholderAi,
                onSendMessage = viewModel::sendCoachMessage,
                onClearChat = viewModel::clearCoachChat
            )
        }
        composable(GameIQRoute.TRAINING.route) {
            TrainingCenterScreen(
                snapshot = snapshot,
                onToggleTask = viewModel::toggleTrainingTask,
                onSaveReactionTime = viewModel::saveReactionTime
            )
        }
        composable(GameIQRoute.HISTORY.route) {
            PerformanceHistoryScreen(
                snapshot = snapshot,
                onDeleteMatch = viewModel::deleteMatch
            )
        }
        composable(GameIQRoute.PROFILE.route) {
            ProfileScreen(
                snapshot = snapshot,
                onUpdateProfile = viewModel::updateProfile,
                onLogout = viewModel::logout
            )
        }
        composable(GameIQRoute.SETTINGS.route) {
            SettingsScreen(
                snapshot = snapshot,
                onUpdateSettings = viewModel::updateSettings,
                onLoadSampleData = viewModel::loadSampleDemoStats,
                onClearAllGameData = viewModel::clearAllGameData
            )
        }
    }
}
