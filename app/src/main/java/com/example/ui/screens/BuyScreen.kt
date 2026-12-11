package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MarketOrderEntity
import com.example.ui.formatCurrencyInt
import com.example.ui.formatDecimal
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PriceRed

private enum class AmountRangeChip(val label: String, val min: Double?, val max: Double?) {
    ALL("All", null, null),
    R0("0~999", 0.0, 999.0),
    R1000("1000~2999", 1000.0, 2999.0),
    R3000("3000~4999", 3000.0, 4999.0),
    R5000("5000~7999", 5000.0, 7999.0),
    R8000("8000~9999", 8000.0, 9999.0),
    OVER("Over 10000", 10000.0, null)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyScreen(
    orders: List<MarketOrderEntity>,
    receiveUpiId: String = "rajuearinghelp@fam",
    onBuyOrder: (MarketOrderEntity, String) -> Unit,
    onCreateOrder: (amountInr: Double, channel: String, walletProvider: String) -> Unit,
    onRefreshOrders: () -> Unit
) {
    var selectedChannel by remember { mutableStateOf("UPI") }
    var filtersExpanded by remember { mutableStateOf(true) }
    var minText by remember { mutableStateOf("") }
    var maxText by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedWallet by remember { mutableStateOf("All Wallets") }
    var walletMenuOpen by remember { mutableStateOf(false) }
    var selectedChip by remember { mutableStateOf(AmountRangeChip.ALL) }

    var confirmingOrder by remember { mutableStateOf<MarketOrderEntity?>(null) }
    var showCreateOrderSheet by remember { mutableStateOf(false) }

    val filteredOrders = remember(
        orders, selectedChannel, minText, maxText, searchQuery, selectedWallet, selectedChip
    ) {
        val minVal = minText.toDoubleOrNull() ?: selectedChip.min
        val maxVal = maxText.toDoubleOrNull() ?: selectedChip.max
        orders.filter { order ->
            val matchesChannel = order.channel == selectedChannel
            val matchesMin = minVal == null || order.amountInr >= minVal
            val matchesMax = maxVal == null || order.amountInr <= maxVal
            val matchesWallet = selectedWallet == "All Wallets" ||
                order.walletProvider.equals(selectedWallet, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                order.orderNo.contains(searchQuery.trim(), ignoreCase = true) ||
                order.walletProvider.contains(searchQuery.trim(), ignoreCase = true)
            matchesChannel && matchesMin && matchesMax && matchesWallet && matchesQuery
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            TabRow(
                selectedTabIndex = if (selectedChannel == "UPI") 0 else 1,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = selectedChannel == "UPI",
                    onClick = { selectedChannel = "UPI" },
                    text = { Text("UPI", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedChannel == "USDT",
                    onClick = { selectedChannel = "USDT" },
                    text = { Text("USDT", fontWeight = FontWeight.SemiBold) }
                )
            }

            // Filter Header Card
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { filtersExpanded = !filtersExpanded },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = if (filtersExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Toggle filters",
                                tint = BrandBlue
                            )
                        }

                        OutlinedTextField(
                            value = minText,
                            onValueChange = { minText = it.filter(Char::isDigit) },
                            label = { Text("Min") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = maxText,
                            onValueChange = { maxText = it.filter(Char::isDigit) },
                            label = { Text("Max") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(onClick = onRefreshOrders) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh Orders",
                                tint = BrandBlue
                            )
                        }
                    }

                    if (filtersExpanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                OutlinedButton(
                                    onClick = { walletMenuOpen = true },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(selectedWallet)
                                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                                }
                                DropdownMenu(
                                    expanded = walletMenuOpen,
                                    onDismissRequest = { walletMenuOpen = false }
                                ) {
                                    val walletOptions = if (selectedChannel == "UPI") {
                                        listOf("All Wallets", "Paytm", "PhonePe", "MobiKwik", "Amazon")
                                    } else {
                                        listOf("All Wallets", "USDT-TRC20", "USDT-BEP20")
                                    }
                                    walletOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                selectedWallet = option
                                                walletMenuOpen = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Order No or Wallet") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706)
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AmountRangeChip.entries.forEach { chip ->
                                FilterChip(
                                    selected = selectedChip == chip,
                                    onClick = {
                                        selectedChip = chip
                                        minText = ""
                                        maxText = ""
                                    },
                                    label = { Text(chip.label) }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${filteredOrders.size} active $selectedChannel orders",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = { showCreateOrderSheet = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Post Sell Order")
                        }
                    }
                }
            }

            if (filteredOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No matching orders",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Adjust filters or tap Refresh to load available offers.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onRefreshOrders) {
                            Text("Refresh Orders")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredOrders, key = { it.id }) { order ->
                        OrderCard(
                            order = order,
                            onBuyClick = { confirmingOrder = order }
                        )
                    }
                }
            }
        }
    }

    confirmingOrder?.let { order ->
        val clipboardManager = LocalClipboardManager.current
        val fallbackUpi = stringResource(R.string.payment_receive_upi_id)
        val activeUpiId = receiveUpiId.ifBlank { fallbackUpi }
        var chosenPayment by remember(order.id, activeUpiId) {
            mutableStateOf("${order.walletProvider} ($activeUpiId)")
        }
        var utrNumber by remember(order.id) { mutableStateOf("") }
        var upiCopied by remember(order.id) { mutableStateOf(false) }

        ModalBottomSheet(onDismissRequest = { confirmingOrder = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Confirm Token Purchase",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Order No: ${order.orderNo}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider()

                // Payment Receive QR Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = null,
                                tint = BrandBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.payment_qr_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = BrandBlue
                            )
                        }
                        Text(
                            text = stringResource(R.string.payment_qr_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Image(
                            painter = painterResource(id = R.drawable.img_payment_qr),
                            contentDescription = stringResource(R.string.payment_qr_cd),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(210.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .testTag("order_payment_qr_image")
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "UPI ID",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = activeUpiId,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("order_payment_upi_text")
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(activeUpiId))
                                        upiCopied = true
                                    },
                                    modifier = Modifier.testTag("copy_upi_id_button")
                                ) {
                                    Icon(
                                        imageVector = if (upiCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                        contentDescription = stringResource(R.string.copy_upi_id),
                                        tint = if (upiCopied) EmeraldGreen else BrandBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(if (upiCopied) R.string.upi_copied else R.string.copy_upi_id),
                                        color = if (upiCopied) EmeraldGreen else BrandBlue,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Order Price")
                    Text(
                        text = "₹${formatCurrencyInt(order.amountInr)}",
                        fontWeight = FontWeight.Bold,
                        color = PriceRed
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Reward (${order.rewardPercent.toInt()}%${if (order.flatBonus > 0) " + ₹${order.flatBonus.toInt()}" else ""})")
                    Text(
                        text = "+${formatCurrencyInt(order.totalTokens - order.amountInr)} Tokens",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total You Receive", fontWeight = FontWeight.Bold)
                    Text(
                        text = "${formatDecimal(order.totalTokens)} Token",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        color = BrandBlue
                    )
                }
                OutlinedTextField(
                    value = chosenPayment,
                    onValueChange = { chosenPayment = it },
                    label = { Text("Payment Method") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = utrNumber,
                    onValueChange = { utrNumber = it.trim() },
                    label = { Text("UTR / Payment Ref No. (Optional)") },
                    placeholder = { Text("e.g. 12-digit UPI UTR") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("utr_input")
                )
                Button(
                    onClick = {
                        val baseMethod = chosenPayment.ifBlank { "$activeUpiId (${order.walletProvider})" }
                        val finalMethod = if (utrNumber.isNotBlank()) "$baseMethod • UTR:$utrNumber" else baseMethod
                        onBuyOrder(order, finalMethod)
                        confirmingOrder = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_buy_button")
                ) {
                    Text("Confirm & Credit ${formatDecimal(order.totalTokens)} Tokens")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showCreateOrderSheet) {
        var amountInput by remember { mutableStateOf("500") }
        var walletInput by remember { mutableStateOf(if (selectedChannel == "UPI") "Paytm" else "USDT-TRC20") }
        ModalBottomSheet(onDismissRequest = { showCreateOrderSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Post New $selectedChannel Order",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter(Char::isDigit) },
                    label = { Text("Amount in INR (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = walletInput,
                    onValueChange = { walletInput = it },
                    label = { Text("Wallet Provider") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val amt = amountInput.toDoubleOrNull() ?: 0.0
                        if (amt >= 100.0) {
                            onCreateOrder(amt, selectedChannel, walletInput.ifBlank { "Paytm" })
                            showCreateOrderSheet = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Publish Order")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun OrderCard(
    order: MarketOrderEntity,
    onBuyClick: () -> Unit
) {
    val rewardAmt = order.totalTokens - order.amountInr
    val rewardLabel = buildString {
        append("Reward ${order.rewardPercent.toInt()}%")
        if (order.flatBonus > 0) append("+${order.flatBonus.toInt()}")
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "No:${order.orderNo}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMono,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = rewardLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Price",
                        style = MaterialTheme.typography.labelMedium,
                        color = PriceRed
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹ ${formatCurrencyInt(order.amountInr)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            color = PriceRed
                        )
                    )
                }

                Text(
                    text = "+",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                Column(modifier = Modifier.weight(0.9f)) {
                    Text(
                        text = "Reward",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatCurrencyInt(rewardAmt),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Text(
                    text = "=",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                Column(modifier = Modifier.weight(1.1f)) {
                    Text(
                        text = "Token",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrandBlue
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatDecimal(order.totalTokens),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            color = BrandBlue
                        )
                    )
                }

                Button(
                    onClick = onBuyClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("buy_order_button")
                ) {
                    Text("Buy", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
