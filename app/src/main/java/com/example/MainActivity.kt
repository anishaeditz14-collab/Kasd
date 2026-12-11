package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Launch
import androidx.compose.material.icons.automirrored.rounded.Launch
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.NewsItemEntity
import com.example.ui.AppTab
import com.example.ui.HistoryFilter
import com.example.ui.TokenPayViewModel
import com.example.ui.formatCurrencyInt
import com.example.ui.screens.AdminAuthScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.BankCardsSheet
import com.example.ui.screens.BuyScreen
import com.example.ui.screens.EventCenterDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LinkUpiSheet
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MineScreen
import com.example.ui.screens.ModifyPasswordDialog
import com.example.ui.screens.NewsDetailDialog
import com.example.ui.screens.QuickSellSheet
import com.example.ui.screens.SellSettingsDialog
import com.example.ui.screens.SupportSheet
import com.example.ui.screens.TeamScreen
import com.example.ui.screens.TransactionHistorySheet
import com.example.ui.screens.TransferTokenSheet
import com.example.ui.screens.TutorialDialog
import com.example.ui.screens.UpiScreen
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.TokenPayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TokenPayTheme {
                TokenPayApp()
            }
        }
    }
}

private data class NavItemSpec(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TokenPayApp(viewModel: TokenPayViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (!uiState.isReady) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsStateWithLifecycle()
    val adminAuthError by viewModel.adminAuthError.collectAsStateWithLifecycle()
    var showAdminPanel by remember { mutableStateOf(false) }

    if (showAdminPanel) {
        if (!isAdminUnlocked) {
            AdminAuthScreen(
                isAdminConfigured = uiState.profile.isAdminConfigured,
                authError = adminAuthError,
                onClearError = { viewModel.clearAdminAuthError() },
                onCreateAdmin = { id, pass -> viewModel.createAdminCredentials(id, pass) },
                onLoginAdmin = { id, pass -> viewModel.loginAdmin(id, pass) },
                onBack = {
                    viewModel.clearAdminAuthError()
                    showAdminPanel = false
                }
            )
        } else {
            AdminPanelScreen(
                uiState = uiState,
                snackbarHostState = snackbarHostState,
                onBack = { showAdminPanel = false },
                onCreateOrder = { ch, amt, pct, bonus, wallet ->
                    viewModel.adminCreateOrder(ch, amt, pct, bonus, wallet)
                },
                onUpdateOrder = { order, ch, amt, pct, bonus, wallet, completed ->
                    viewModel.adminUpdateOrder(order, ch, amt, pct, bonus, wallet, completed)
                },
                onToggleOrderStatus = { viewModel.adminToggleOrderStatus(it) },
                onDeleteOrder = { viewModel.adminDeleteOrder(it) },
                onActivateUpi = { viewModel.activateUpiAccount(it) },
                onToggleUpiSelling = { viewModel.toggleUpiSelling(it) },
                onDeleteUpi = { viewModel.deleteUpiAccount(it) },
                onResolveTicket = { viewModel.adminResolveTicket(it) },
                onPublishNews = { title, summary, cat -> viewModel.adminPublishNews(title, summary, cat) },
                onDeleteNews = { viewModel.adminDeleteNews(it) },
                onUpdateRewardRate = { viewModel.adminUpdateRewardRate(it) },
                onSetTokenBalance = { viewModel.adminSetTokenBalance(it) },
                onUpdateReceiveUpiId = { viewModel.adminUpdateReceiveUpiId(it) },
                onUpdateAdminCredentials = { cur, newId, newPass ->
                    viewModel.updateAdminCredentials(cur, newId, newPass)
                },
                onLockAdmin = {
                    viewModel.lockAdminPanel()
                }
            )
        }
        return
    }

    if (!uiState.profile.isLoggedIn) {
        LoginScreen(
            initialPhone = uiState.profile.phoneNumber,
            initialPassword = uiState.profile.savedPassword,
            initialSavePassword = uiState.profile.savePassword,
            onLogin = { phone, password, save ->
                viewModel.login(phone, password, save)
            },
            onOpenAdmin = { showAdminPanel = true }
        )
        return
    }

    if (selectedTab != AppTab.Home) {
        BackHandler {
            viewModel.selectTab(AppTab.Home)
        }
    }

    var historyFilter by remember { mutableStateOf<HistoryFilter?>(null) }
    var showLinkUpi by remember { mutableStateOf(false) }
    var showBankCards by remember { mutableStateOf(false) }
    var showTransfer by remember { mutableStateOf(false) }
    var showQuickSell by remember { mutableStateOf(false) }
    var showSupport by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    var showEventCenter by remember { mutableStateOf(false) }
    var showModifyPassword by remember { mutableStateOf(false) }
    var showSellSettings by remember { mutableStateOf(false) }
    var showProfitDialog by remember { mutableStateOf(false) }
    var activeNews by remember { mutableStateOf<NewsItemEntity?>(null) }

    val navItems = remember {
        listOf(
            NavItemSpec(AppTab.Home, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            NavItemSpec(AppTab.Buy, R.string.nav_buy, Icons.Rounded.ConfirmationNumber, Icons.Outlined.ConfirmationNumber, "nav_buy"),
            NavItemSpec(AppTab.Upi, R.string.nav_upi, Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle, "nav_upi"),
            NavItemSpec(AppTab.Team, R.string.nav_team, Icons.AutoMirrored.Rounded.Launch, Icons.AutoMirrored.Outlined.Launch, "nav_team"),
            NavItemSpec(AppTab.Mine, R.string.nav_mine, Icons.Rounded.Person, Icons.Outlined.PersonOutline, "nav_mine")
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = when (selectedTab) {
                                    AppTab.Home -> stringResource(R.string.app_name)
                                    AppTab.Buy -> stringResource(R.string.nav_buy)
                                    AppTab.Upi -> stringResource(R.string.nav_upi)
                                    AppTab.Team -> stringResource(R.string.nav_team)
                                    AppTab.Mine -> stringResource(R.string.nav_mine)
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val isSelected = selectedTab == item.tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrandBlue,
                                    selectedTextColor = BrandBlue,
                                    indicatorColor = BrandBlue.copy(alpha = 0.12f)
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showSupport = true },
                    shape = CircleShape,
                    containerColor = Color(0xFFE0EBFF),
                    contentColor = Color(0xFF4338CA),
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("support_fab")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = stringResource(R.string.support_cd),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { item ->
                            val isSelected = selectedTab == item.tab
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (selectedTab) {
                        AppTab.Home -> HomeScreen(
                            profile = uiState.profile,
                            newsItems = uiState.newsItems,
                            onGoToBuy = { viewModel.selectTab(AppTab.Buy) },
                            onGoToUpi = { viewModel.selectTab(AppTab.Upi) },
                            onOpenBuyHistory = { historyFilter = HistoryFilter.BUY },
                            onOpenSellHistory = { historyFilter = HistoryFilter.UPI_SELL },
                            onToggleAutoSelling = { viewModel.toggleAutoSelling(it) },
                            onOpenQuickSell = { showQuickSell = true },
                            onOpenSellSettings = { showSellSettings = true },
                            onOpenNewsDetail = { activeNews = it },
                            onOpenSupport = { showSupport = true }
                        )

                        AppTab.Buy -> BuyScreen(
                            orders = uiState.orders,
                            receiveUpiId = uiState.profile.receiveUpiId,
                            onBuyOrder = { order, payment -> viewModel.buyOrder(order, payment) },
                            onCreateOrder = { amt, ch, wallet -> viewModel.createSellOrder(amt, ch, wallet) },
                            onRefreshOrders = { viewModel.refreshOrders() }
                        )

                        AppTab.Upi -> UpiScreen(
                            accounts = uiState.upiAccounts,
                            onToggleSelling = { viewModel.toggleUpiSelling(it) },
                            onActivateAccount = { viewModel.activateUpiAccount(it) },
                            onOpenLinkNewUpi = { showLinkUpi = true },
                            onOpenUpiTutorial = { showTutorial = true },
                            onSellViaUpi = { upi, amt -> viewModel.sellViaUpi(amt, upi) },
                            onDeleteUpi = { id -> viewModel.deleteUpiAccount(id) }
                        )

                        AppTab.Team -> TeamScreen(
                            profile = uiState.profile,
                            onShowMessage = { viewModel.showMessage(it) }
                        )

                        AppTab.Mine -> MineScreen(
                            profile = uiState.profile,
                            onOpenTransferTokens = { showTransfer = true },
                            onOpenProfitSummary = { showProfitDialog = true },
                            onOpenHistory = { filter -> historyFilter = filter },
                            onOpenBankCards = { showBankCards = true },
                            onOpenEventCenter = { showEventCenter = true },
                            onOpenTutorial = { showTutorial = true },
                            onOpenSupport = { showSupport = true },
                            onOpenModifyPassword = { showModifyPassword = true },
                            onOpenAdminPanel = { showAdminPanel = true },
                            onLogout = { viewModel.logout() }
                        )
                    }
                }
            }
        }
    }

    historyFilter?.let { filter ->
        TransactionHistorySheet(
            transactions = uiState.transactions,
            initialFilter = filter,
            onDismiss = { historyFilter = null }
        )
    }

    if (showLinkUpi) {
        LinkUpiSheet(
            onAddUpi = { provider, phone, upiId -> viewModel.addUpiAccount(provider, phone, upiId) },
            onDismiss = { showLinkUpi = false }
        )
    }

    if (showBankCards) {
        BankCardsSheet(
            cards = uiState.bankCards,
            onAddCard = { bank, holder, number, ifsc -> viewModel.addBankCard(bank, holder, number, ifsc) },
            onDeleteCard = { viewModel.deleteBankCard(it) },
            onSellToCard = { card, amt -> viewModel.sellViaBank(amt, card) },
            onDismiss = { showBankCards = false }
        )
    }

    if (showTransfer) {
        TransferTokenSheet(
            currentBalance = uiState.profile.tokenBalance,
            onTransfer = { recipient, amt -> viewModel.transferTokens(recipient, amt) },
            onDismiss = { showTransfer = false }
        )
    }

    if (showQuickSell) {
        QuickSellSheet(
            currentBalance = uiState.profile.tokenBalance,
            activeUpis = uiState.upiAccounts,
            bankCards = uiState.bankCards,
            onSellViaUpi = { amt, upi -> viewModel.sellViaUpi(amt, upi) },
            onSellViaBank = { amt, card -> viewModel.sellViaBank(amt, card) },
            onDismiss = { showQuickSell = false }
        )
    }

    if (showSupport) {
        SupportSheet(
            tickets = uiState.supportTickets,
            onSubmitTicket = { subj, msg -> viewModel.submitSupportTicket(subj, msg) },
            onDismiss = { showSupport = false }
        )
    }

    if (showTutorial) {
        TutorialDialog(onDismiss = { showTutorial = false })
    }

    if (showEventCenter) {
        EventCenterDialog(onDismiss = { showEventCenter = false })
    }

    if (showModifyPassword) {
        ModifyPasswordDialog(
            onUpdatePassword = { viewModel.updatePassword(it) },
            onDismiss = { showModifyPassword = false }
        )
    }

    if (showSellSettings) {
        SellSettingsDialog(
            autoSelling = uiState.profile.autoSelling,
            onToggleAutoSelling = { viewModel.toggleAutoSelling(it) },
            onDismiss = { showSellSettings = false }
        )
    }

    if (showProfitDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showProfitDialog = false },
            title = { Text("Profit Summary") },
            text = {
                Column {
                    Text("Today Profit: ${formatCurrencyInt(uiState.profile.todayProfit)} Tokens")
                    Text("Total Lifetime Profit: ${formatCurrencyInt(uiState.profile.myTotalProfit)} Tokens")
                    Text("Current Reward Tier: ${uiState.profile.rewardRatePercent.toInt()}%")
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showProfitDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    activeNews?.let { news ->
        NewsDetailDialog(news = news, onDismiss = { activeNews = null })
    }
}
