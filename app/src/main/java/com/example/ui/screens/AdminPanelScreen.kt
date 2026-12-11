package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.MarketOrderEntity
import com.example.data.NewsItemEntity
import com.example.data.SupportTicketEntity
import com.example.data.UpiAccountEntity
import com.example.ui.TokenPayUiState
import com.example.ui.formatCurrencyInt
import com.example.ui.formatDecimal
import com.example.ui.formatTimestamp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PriceRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    uiState: TokenPayUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onCreateOrder: (channel: String, amountInr: Double, rewardPercent: Double, flatBonus: Double, walletProvider: String) -> Unit,
    onUpdateOrder: (
        order: MarketOrderEntity,
        channel: String,
        amountInr: Double,
        rewardPercent: Double,
        flatBonus: Double,
        walletProvider: String,
        isCompleted: Boolean
    ) -> Unit,
    onToggleOrderStatus: (MarketOrderEntity) -> Unit,
    onDeleteOrder: (Int) -> Unit,
    onActivateUpi: (UpiAccountEntity) -> Unit,
    onToggleUpiSelling: (UpiAccountEntity) -> Unit,
    onDeleteUpi: (Int) -> Unit,
    onResolveTicket: (SupportTicketEntity) -> Unit,
    onPublishNews: (title: String, summary: String, category: String) -> Unit,
    onDeleteNews: (Int) -> Unit,
    onUpdateRewardRate: (Double) -> Unit,
    onSetTokenBalance: (Double) -> Unit,
    onUpdateReceiveUpiId: (String) -> Unit,
    onUpdateAdminCredentials: (currentPassword: String, newAdminId: String, newPassword: String) -> Unit,
    onLockAdmin: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(1) }
    val tabs = listOf("Overview", "Manage Orders", "UPI & Users", "Support")

    var showCreateOrderSheet by remember { mutableStateOf(false) }
    var editingOrder by remember { mutableStateOf<MarketOrderEntity?>(null) }
    var showPublishNewsSheet by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "TokenPay Admin",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Operations & Marketplace Control",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to App",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onLockAdmin,
                        modifier = Modifier.testTag("admin_lock_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Lock Admin Panel",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepNavy
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title, maxLines = 1) }
                        )
                    }
                }

                when (selectedTab) {
                    0 -> AdminOverviewTab(
                        uiState = uiState,
                        onOpenOrders = { selectedTab = 1 },
                        onOpenUpi = { selectedTab = 2 },
                        onOpenSupport = { selectedTab = 3 },
                        onUpdateRewardRate = onUpdateRewardRate,
                        onSetTokenBalance = onSetTokenBalance,
                        onUpdateReceiveUpiId = onUpdateReceiveUpiId,
                        onUpdateAdminCredentials = onUpdateAdminCredentials
                    )

                    1 -> AdminOrdersTab(
                        orders = uiState.allOrders,
                        onOpenCreateOrder = { showCreateOrderSheet = true },
                        onEditOrder = { editingOrder = it },
                        onToggleOrderStatus = onToggleOrderStatus,
                        onDeleteOrder = onDeleteOrder
                    )

                    2 -> AdminUpiAndUsersTab(
                        accounts = uiState.upiAccounts,
                        onActivateUpi = onActivateUpi,
                        onToggleSelling = onToggleUpiSelling,
                        onDeleteUpi = onDeleteUpi
                    )

                    3 -> AdminSupportAndNewsTab(
                        tickets = uiState.supportTickets,
                        newsItems = uiState.newsItems,
                        transactionsCount = uiState.transactions.size,
                        onResolveTicket = onResolveTicket,
                        onOpenPublishNews = { showPublishNewsSheet = true },
                        onDeleteNews = onDeleteNews
                    )
                }
            }
        }
    }

    if (showCreateOrderSheet) {
        var channel by remember { mutableStateOf("UPI") }
        var amountText by remember { mutableStateOf("1000") }
        var rewardPctText by remember { mutableStateOf("5") }
        var flatBonusText by remember { mutableStateOf("0") }
        var walletText by remember { mutableStateOf("Paytm") }

        ModalBottomSheet(onDismissRequest = { showCreateOrderSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Create Marketplace Order",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("UPI", "USDT").forEach { ch ->
                        FilterChip(
                            selected = channel == ch,
                            onClick = {
                                channel = ch
                                walletText = if (ch == "UPI") "Paytm" else "USDT-TRC20"
                            },
                            label = { Text(ch) }
                        )
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter(Char::isDigit) },
                    label = { Text("Price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rewardPctText,
                        onValueChange = { rewardPctText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Reward %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = flatBonusText,
                        onValueChange = { flatBonusText = it.filter(Char::isDigit) },
                        label = { Text("Flat Bonus (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = walletText,
                    onValueChange = { walletText = it },
                    label = { Text("Wallet Provider") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        val pct = rewardPctText.toDoubleOrNull() ?: 5.0
                        val bonus = flatBonusText.toDoubleOrNull() ?: 0.0
                        if (amt >= 100.0) {
                            onCreateOrder(channel, amt, pct, bonus, walletText.ifBlank { "Paytm" })
                            showCreateOrderSheet = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Publish Order to Buy Tab")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showPublishNewsSheet) {
        var title by remember { mutableStateOf("") }
        var summary by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Update") }

        ModalBottomSheet(onDismissRequest = { showPublishNewsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Publish Home Announcement",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Update", "Notice", "Security", "Support").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Headline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Announcement Details") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (title.isNotBlank() && summary.isNotBlank()) {
                            onPublishNews(title.trim(), summary.trim(), category)
                            showPublishNewsSheet = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Publish Announcement")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
    editingOrder?.let { order ->
        var channel by remember(order.id) { mutableStateOf(order.channel) }
        var amountText by remember(order.id) { mutableStateOf(order.amountInr.toInt().toString()) }
        var rewardPctText by remember(order.id) { mutableStateOf(order.rewardPercent.toString()) }
        var flatBonusText by remember(order.id) { mutableStateOf(order.flatBonus.toInt().toString()) }
        var walletText by remember(order.id) { mutableStateOf(order.walletProvider) }
        var isCompleted by remember(order.id) { mutableStateOf(order.isCompleted) }

        ModalBottomSheet(onDismissRequest = { editingOrder = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Edit Order #${order.orderNo}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("UPI", "USDT").forEach { ch ->
                        FilterChip(
                            selected = channel == ch,
                            onClick = { channel = ch },
                            label = { Text(ch) }
                        )
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter(Char::isDigit) },
                    label = { Text("Price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rewardPctText,
                        onValueChange = { rewardPctText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Reward %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = flatBonusText,
                        onValueChange = { flatBonusText = it.filter(Char::isDigit) },
                        label = { Text("Flat Bonus (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = walletText,
                    onValueChange = { walletText = it },
                    label = { Text("Wallet Provider") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isCompleted) "Status: Completed" else "Status: Active",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Switch(
                        checked = isCompleted,
                        onCheckedChange = { isCompleted = it }
                    )
                }
                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: order.amountInr
                        val pct = rewardPctText.toDoubleOrNull() ?: order.rewardPercent
                        val bonus = flatBonusText.toDoubleOrNull() ?: order.flatBonus
                        if (amt >= 100.0) {
                            onUpdateOrder(
                                order,
                                channel,
                                amt,
                                pct,
                                bonus,
                                walletText.ifBlank { order.walletProvider },
                                isCompleted
                            )
                            editingOrder = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_save_order_button")
                ) {
                    Text("Save Order Changes")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AdminOverviewTab(
    uiState: TokenPayUiState,
    onOpenOrders: () -> Unit,
    onOpenUpi: () -> Unit,
    onOpenSupport: () -> Unit,
    onUpdateRewardRate: (Double) -> Unit,
    onSetTokenBalance: (Double) -> Unit,
    onUpdateReceiveUpiId: (String) -> Unit,
    onUpdateAdminCredentials: (currentPassword: String, newAdminId: String, newPassword: String) -> Unit
) {
    val activeOrders = uiState.orders.size
    val pendingUpis = uiState.upiAccounts.count { it.status != "ACTIVE" }
    val openTickets = uiState.supportTickets.count { it.status != "Resolved" }
    val totalTxVolume = uiState.transactions.sumOf { it.totalTokens }

    var balanceInput by remember(uiState.profile.tokenBalance) {
        mutableStateOf(formatDecimal(uiState.profile.tokenBalance))
    }
    var rewardInput by remember(uiState.profile.rewardRatePercent) {
        mutableStateOf(uiState.profile.rewardRatePercent.toInt().toString())
    }
    var receiveUpiInput by remember(uiState.profile.receiveUpiId) {
        mutableStateOf(uiState.profile.receiveUpiId)
    }
    var currentAdminPass by remember { mutableStateOf("") }
    var newAdminId by remember(uiState.profile.adminId) { mutableStateOf(uiState.profile.adminId) }
    var newAdminPass by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminKpiCard(
                    label = "Active Orders",
                    value = "$activeOrders",
                    accent = BrandBlue,
                    onClick = onOpenOrders,
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    label = "Tx Volume",
                    value = formatCurrencyInt(totalTxVolume),
                    accent = EmeraldGreen,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminKpiCard(
                    label = "Pending UPI",
                    value = "$pendingUpis",
                    accent = AmberGold,
                    onClick = onOpenUpi,
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    label = "Open Tickets",
                    value = "$openTickets",
                    accent = PriceRed,
                    onClick = onOpenSupport,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Wallet & Reward Control Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "User Account Controls (ID: ${uiState.profile.userId})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = balanceInput,
                            onValueChange = { balanceInput = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Wallet Token Balance") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                balanceInput.toDoubleOrNull()?.let { onSetTokenBalance(it) }
                            },
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("Apply")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = rewardInput,
                            onValueChange = { rewardInput = it.filter(Char::isDigit) },
                            label = { Text("Reward Tier (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                rewardInput.toDoubleOrNull()?.let { onUpdateRewardRate(it) }
                            },
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("Save %")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = receiveUpiInput,
                            onValueChange = { receiveUpiInput = it.trim() },
                            label = { Text("Order Receive UPI ID") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onUpdateReceiveUpiId(receiveUpiInput) },
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("Save UPI")
                        }
                    }
                }
            }
        }

        // Admin Security Credentials Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Admin Security (ID: ${uiState.profile.adminId})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    OutlinedTextField(
                        value = currentAdminPass,
                        onValueChange = { currentAdminPass = it },
                        label = { Text("Current Admin Password") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newAdminId,
                        onValueChange = { newAdminId = it },
                        label = { Text("Admin ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newAdminPass,
                        onValueChange = { newAdminPass = it },
                        label = { Text("New Admin Password (min 6 chars)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onUpdateAdminCredentials(currentAdminPass, newAdminId, newAdminPass)
                            currentAdminPass = ""
                            newAdminPass = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Update Admin Credentials")
                    }
                }
            }
        }

        // Recent Transactions Summary
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Recent Ledger Activity",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    if (uiState.transactions.isEmpty()) {
                        Text(
                            text = "No transactions yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        uiState.transactions.take(5).forEachIndexed { idx, tx ->
                            if (idx > 0) HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${tx.type} • ${tx.methodLabel}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = formatTimestamp(tx.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${formatDecimal(tx.totalTokens)} TKN",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandBlue
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            )
        }
    }
}

@Composable
private fun AdminOrdersTab(
    orders: List<MarketOrderEntity>,
    onOpenCreateOrder: () -> Unit,
    onEditOrder: (MarketOrderEntity) -> Unit,
    onToggleOrderStatus: (MarketOrderEntity) -> Unit,
    onDeleteOrder: (Int) -> Unit
) {
    var statusFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val activeCount = remember(orders) { orders.count { !it.isCompleted } }
    val completedCount = remember(orders) { orders.count { it.isCompleted } }

    val filteredOrders = remember(orders, statusFilter, searchQuery) {
        orders.filter { order ->
            val matchesStatus = when (statusFilter) {
                "Active" -> !order.isCompleted
                "Completed" -> order.isCompleted
                else -> true
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                order.orderNo.contains(q, ignoreCase = true) ||
                order.walletProvider.contains(q, ignoreCase = true) ||
                order.channel.contains(q, ignoreCase = true)
            matchesStatus && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = onOpenCreateOrder,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_create_order_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create New Marketplace Order")
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search order no, channel or wallet") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_order_search")
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = statusFilter == "All",
                        onClick = { statusFilter = "All" },
                        label = { Text("All (${orders.size})") }
                    )
                    FilterChip(
                        selected = statusFilter == "Active",
                        onClick = { statusFilter = "Active" },
                        label = { Text("Active ($activeCount)") }
                    )
                    FilterChip(
                        selected = statusFilter == "Completed",
                        onClick = { statusFilter = "Completed" },
                        label = { Text("Completed ($completedCount)") }
                    )
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "No matching orders found.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filteredOrders, key = { it.id }) { order ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${order.channel} • ₹${formatCurrencyInt(order.amountInr)}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (order.isCompleted) MaterialTheme.colorScheme.surfaceVariant else EmeraldSoft
                            ) {
                                Text(
                                    text = if (order.isCompleted) "Completed" else "Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (order.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else EmeraldGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = "No: ${order.orderNo} (${order.walletProvider})",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Reward: ${order.rewardPercent.toInt()}% + ₹${order.flatBonus.toInt()} • Total: ${formatDecimal(order.totalTokens)} Tokens",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandBlue
                        )

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onToggleOrderStatus(order) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (order.isCompleted) Icons.Rounded.Replay else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (order.isCompleted) AmberGold else EmeraldGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (order.isCompleted) "Reopen" else "Complete")
                            }

                            OutlinedButton(
                                onClick = { onEditOrder(order) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit Order",
                                    tint = BrandBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Edit")
                            }

                            IconButton(onClick = { onDeleteOrder(order.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete Order",
                                    tint = PriceRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUpiAndUsersTab(
    accounts: List<UpiAccountEntity>,
    onActivateUpi: (UpiAccountEntity) -> Unit,
    onToggleSelling: (UpiAccountEntity) -> Unit,
    onDeleteUpi: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(accounts, key = { it.id }) { acc ->
            val isActive = acc.status == "ACTIVE"
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${acc.providerName} (${acc.maskedPhone})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = acc.upiId,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isActive) EmeraldSoft else AmberSoft
                        ) {
                            Text(
                                text = if (isActive) "Active" else "Pending",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isActive) EmeraldGreen else AmberGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isActive) {
                            Button(
                                onClick = { onActivateUpi(acc) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Approve & Activate")
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Selling Enabled", style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = acc.isSelling,
                                    onCheckedChange = { onToggleSelling(acc) }
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteUpi(acc.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove UPI",
                                tint = PriceRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSupportAndNewsTab(
    tickets: List<SupportTicketEntity>,
    newsItems: List<NewsItemEntity>,
    transactionsCount: Int,
    onResolveTicket: (SupportTicketEntity) -> Unit,
    onOpenPublishNews: () -> Unit,
    onDeleteNews: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedButton(
                onClick = onOpenPublishNews,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_publish_news_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Publish Home Announcement")
            }
        }

        item {
            Text(
                text = "Support Tickets (${tickets.size}) • Ledger Entries: $transactionsCount",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        if (tickets.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "No support tickets submitted yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(tickets, key = { it.id }) { ticket ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ticket.subject, fontWeight = FontWeight.Bold)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (ticket.status == "Resolved") EmeraldSoft else AmberSoft
                            ) {
                                Text(
                                    text = ticket.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (ticket.status == "Resolved") EmeraldGreen else AmberGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = ticket.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (ticket.status != "Resolved") {
                            Button(onClick = { onResolveTicket(ticket) }) {
                                Text("Mark Resolved")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Published Announcements (${newsItems.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(newsItems, key = { it.id }) { news ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(news.title, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "${news.category} • ${news.timestampText}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteNews(news.id) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete News",
                            tint = PriceRed
                        )
                    }
                }
            }
        }
    }
}
