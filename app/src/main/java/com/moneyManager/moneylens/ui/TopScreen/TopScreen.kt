package com.moneyManager.moneylens.ui.TopScreen

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.moneyManager.moneylens.AnimationManager.AnimationManager.customFadingAnimation
import com.moneyManager.moneylens.AnimationManager.AnimationManager.customScalingAnimation
import com.moneyManager.moneylens.R
import com.moneyManager.moneylens.navigation.AppScreens
import com.moneyManager.moneylens.ui.Bottombar.BottomBar
import com.moneyManager.moneylens.ui.utils.isLandscape

@Composable
fun TopScreen(navController: NavHostController) {
    val viewModel = hiltViewModel<TopViewModal>()
    val bottomNavItems by viewModel.bottomNavItems.collectAsState()

    var showDownload by rememberSaveable { mutableStateOf(false) }

    fun openVoice() {
        showDownload = false
        navController.navigate(AppScreens.VoiceScreen) { launchSingleTop = true }
    }

    if (showDownload) {
        val state by viewModel.offlineAiState.collectAsStateWithLifecycle()
        if (state.isModelDownloaded) {
            LaunchedEffect(Unit) { openVoice() }
        } else {
            VoiceDownloadDialog(
                state = state,
                onDownload = viewModel::downloadModel,
                onUseBasic = ::openVoice,
                onDismiss = { showDownload = false }
            )
        }
    }

    Scaffold(
        //bottom bar
        bottomBar = {
            BottomBar(navController, bottomNavItems){

            }
        },
        // floating button to add money
        floatingActionButton = {
            TopScreenFAB(navController)
        }
    ) { padding ->
        TopScreenContents(
            viewModel = viewModel,
            onVoiceClick = {
                if (viewModel.isVoiceModelReady()) openVoice() else showDownload = true
            },
            modifier = Modifier.padding(padding)
        )
    }

}


@Composable
fun TopScreenContents(
    viewModel: TopViewModal,
    modifier: Modifier = Modifier,
    onVoiceClick: () -> Unit = {}
) {
    val totalBalance by viewModel.totalBalance.collectAsState()
    val totalIncome by viewModel.totalIncome.collectAsState()
    val totalExpenses by viewModel.totalExpenses.collectAsState()
    val annualExpenses by viewModel.annualExpenses.collectAsState()
    val monthlyBudgetLimit by viewModel.monthlyBudgetLimit.collectAsState()
    val annualBudgetLimit by viewModel.annualBudgetLimit.collectAsState()

    if (isLandscape()) {
        // Landscape: two-pane side-by-side layout
        TopLanscapeMode(
            totalBalance = totalBalance,
            totalIncome = totalIncome,
            totalExpenses = totalExpenses,
            annualExpenses = annualExpenses,
            monthlyBudgetLimit = monthlyBudgetLimit,
            annualBudgetLimit = annualBudgetLimit,
            modifier = modifier,
            onVoiceClick = onVoiceClick
        )
    } else {

        // Portrait: unchanged original layout
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(color = MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Top Bar
            TopBar(onVoiceClick = onVoiceClick)

            // Cards Section
            TopScreenCardSection(
                totalBalance = totalBalance,
                totalIncome = totalIncome,
                totalExpenses = totalExpenses
            )

            // Budget Progress Section
            BudgetProgressCard(
                monthlySpent = totalExpenses,
                monthlyLimit = monthlyBudgetLimit,
                annualSpent = annualExpenses,
                annualLimit = annualBudgetLimit
            )
            Spacer(Modifier.height(55.dp))
        }
    }
}


@Composable
fun TopLanscapeMode(
    totalBalance: Double,
    totalIncome: Double,
    totalExpenses: Double,
    annualExpenses: Double,
    monthlyBudgetLimit: Double,
    annualBudgetLimit: Double,
    modifier: Modifier = Modifier,
    onVoiceClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        // Left pane – TopBar + cards
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(end = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            TopBar(onVoiceClick = onVoiceClick)
            TopScreenCardSection(
                totalBalance = totalBalance,
                totalIncome = totalIncome,
                totalExpenses = totalExpenses
            )
        }

        // Right pane – budget progress
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            BudgetProgressCard(
                modifier = Modifier.fillMaxWidth(),
                monthlySpent = totalExpenses,
                monthlyLimit = monthlyBudgetLimit,
                annualSpent = annualExpenses,
                annualLimit = annualBudgetLimit
            )
        }
    }
}

@Composable
fun TopScreenFAB(navController: NavHostController) {
    var isToggled by remember { mutableStateOf(false) }
    var isAppeared by remember { mutableStateOf(false) }

    val animatedCorner by animateDpAsState(
        targetValue = if (isToggled) 28.dp else 12.dp,
        label = "cornerAnimation"
    )

    LaunchedEffect(Unit) {
        isAppeared = true
    }

        FloatingActionButton(
            onClick = {
                isToggled = !isToggled
                navController.navigate(AppScreens.SaveScreen()){
                    launchSingleTop = true
                }

            },
            modifier = Modifier.customScalingAnimation(isAppeared)
                .customFadingAnimation(isAppeared),
            shape = RoundedCornerShape(animatedCorner),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Icon(painter = painterResource(R.drawable.ic_add), contentDescription = null)
        }

}
