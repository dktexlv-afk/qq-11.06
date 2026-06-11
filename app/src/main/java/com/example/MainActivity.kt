package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.EaseInOut
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.*
import com.example.ui.screens.*
import com.example.ui.viewmodel.QQViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContainer()
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    qqViewModel: QQViewModel = viewModel()
) {
    val selectedTab by qqViewModel.selectedTab.collectAsState()
    val profile by qqViewModel.profileState.collectAsState()
    val qrPoints by qqViewModel.qrPointsState.collectAsState()
    val shopItems by qqViewModel.shopItemsState.collectAsState()

    // Stepper & Active states
    val deployStep by qqViewModel.deployStep.collectAsState()
    val scannedStickerId by qqViewModel.scannedStickerId.collectAsState()
    val takenPhotoUri by qqViewModel.takenPhotoUri.collectAsState()
    val isScanBoostActive by qqViewModel.isScanBoostActive.collectAsState()
    val scanBoostTimeLeft by qqViewModel.scanBoostTimeLeft.collectAsState()
    val leaderboardAllTime by qqViewModel.leaderboardAllTime.collectAsState()

    // Host status messages
    val feedbackMessage by qqViewModel.feedbackMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            qqViewModel.clearFeedback()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBg),
        topBar = {
            // Main Top Bar branding header (matches screenshots layout)
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "QQ_PROTOCOL",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = CyberPrimary,
                        letterSpacing = 1.5.sp,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.drawBehind {
                            // Subtle futuristic bottom neon underline glow
                            drawLine(
                                color = CyberPrimary.copy(alpha = 0.5f),
                                start = Offset(-100f, size.height + 4.dp.toPx()),
                                end = Offset(size.width + 100f, size.height + 4.dp.toPx()),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { qqViewModel.selectTab(4) }) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profile",
                            tint = CyberPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                },
                actions = {
                    // Quick balance displayed in header
                    Row(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .background(CyberSurfaceVariant.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .border(1.dp, CyberGold.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .clickable { qqViewModel.selectTab(4) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.GeneratingTokens,
                            contentDescription = "Balance icon",
                            tint = CyberGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${profile.qqCoins} CR",
                            color = CyberGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = CyberSurface.copy(alpha = 0.85f),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            // Material 3 Custom styled dark bottom navigation view
            NavigationBar(
                containerColor = CyberSurface.copy(alpha = 0.9f),
                modifier = Modifier
                    .drawBehind {
                        drawLine(
                            color = CyberBorder,
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("app_navigation_bar"),
                tonalElevation = 8.dp
            ) {
                // Navigation items represent Map, Deploy, Cleaner, Ranks, More tabs
                val navItems = listOf(
                    NavItem("Карта", Icons.Default.Map, Icons.Outlined.Map, 0, "map_tab"),
                    NavItem("Разместить", Icons.Default.QrCodeScanner, Icons.Outlined.QrCodeScanner, 1, "deploy_tab"),
                    NavItem("Очистить", Icons.Default.Report, Icons.Outlined.Report, 2, "cleaner_tab"),
                    NavItem("Рейтинги", Icons.Default.Leaderboard, Icons.Outlined.Leaderboard, 3, "ranks_tab"),
                    NavItem("Ещё", Icons.Default.Person, Icons.Outlined.Person, 4, "more_tab")
                )

                navItems.forEach { navItem ->
                    val isSelected = selectedTab == navItem.index
                    val activeColor = if (isSelected) CyberPrimary else CyberTextSecondary

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { qqViewModel.selectTab(navItem.index) },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) navItem.selectedIcon else navItem.unselectedIcon,
                                contentDescription = navItem.label,
                                tint = activeColor,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = {
                            Text(
                                text = navItem.label,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Normal,
                                color = activeColor,
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = CyberPrimary.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier.testTag(navItem.testTag)
                    )
                }
            }
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .padding(horizontal = 16.dp)
            ) { data ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberSurfaceVariant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CyberPrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = data.visuals.message,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        // Content screen based on chosen tab index (with clean animated fade content transition)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CyberBg)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220, easing = EaseInOut)) with
                            fadeOut(animationSpec = tween(220, easing = EaseInOut))
                },
                label = "navigation_tabs_transition"
            ) { targetTabIndex ->
                when (targetTabIndex) {
                    0 -> MapScreen(
                        profile = profile,
                        qrPoints = qrPoints,
                        isScanBoostActive = isScanBoostActive,
                        scanBoostTimeLeft = scanBoostTimeLeft,
                        onSimulateScan = { qqViewModel.simulateRandomScanReceived() },
                        onDeployClick = { qqViewModel.selectTab(1) },
                        onEngagementTrigger = { engagementType ->
                            if (engagementType == "layers") {
                                qqViewModel.simulateRandomScanReceived() // bonus simulation
                            }
                        }
                    )
                    1 -> DeployScreen(
                        deployStep = deployStep,
                        scannedStickerId = scannedStickerId,
                        takenPhotoUri = takenPhotoUri,
                        onScanFinished = { tagId -> qqViewModel.scanStickerCode(tagId) },
                        onPhotoFinished = { qqViewModel.captureDeployPhoto() },
                        onCoordinatesSubmitted = { lat, lng -> qqViewModel.completeDeployment(lat, lng) },
                        onResetFlow = { qqViewModel.resetDeployFlow() }
                    )
                    2 -> CleanerScreen(
                        flaggedNodes = qrPoints.filter { it.status == "flagged" },
                        onCleanAction = { nodeId, nodeName ->
                            qqViewModel.completeCleanAction(nodeId, nodeName)
                        }
                    )
                    3 -> RanksScreen(
                        profile = profile,
                        leaderboardAllTime = leaderboardAllTime,
                        onFilterChanged = { allTime -> qqViewModel.setLeaderboardFilter(allTime) }
                    )
                    4 -> MoreScreen(
                        profile = profile,
                        shopItems = shopItems,
                        onPurchaseItem = { item -> qqViewModel.purchaseItem(item) },
                        onVerifySmartID = { qqViewModel.verifyViaSmartID() }
                    )
                }
            }
        }
    }
}

data class NavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val index: Int,
    val testTag: String
)
