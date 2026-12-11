package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BankCardEntity
import com.example.data.NewsItemEntity
import com.example.data.SupportTicketEntity
import com.example.data.TransactionEntity
import com.example.data.UpiAccountEntity
import com.example.ui.HistoryFilter
import com.example.ui.formatDecimal
import com.example.ui.formatTimestamp
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PriceRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistorySheet(
    transactions: List<TransactionEntity>,
    initialFilter: HistoryFilter,
    onDismiss: () -> Unit
) {
    var activeFilter by remember(initialFilter) { mutableStateOf(initialFilter) }
    val filtered = remember(transactions, activeFilter) {
        when (activeFilter) {
            HistoryFilter.ALL -> transactions
            HistoryFilter.BUY -> transactions.filter { it.type == "BUY" }
            HistoryFilter.UPI_SELL -> transactions.filter { it.type == "UPI_SELL" }
            HistoryFilter.BANK_SELL -> transactions.filter { it.type == "BANK_SELL" }
            HistoryFilter.TRANSFER -> transactions.filter { it.type == "TRANSFER" }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .heightIn(max = 540.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Transaction History",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = activeFilter == HistoryFilter.ALL,
                    onClick = { activeFilter = HistoryFilter.ALL },
                    label = { Text("All") }
                )
                FilterChip(
                    selected = activeFilter == HistoryFilter.BUY,
                    onClick = { activeFilter = HistoryFilter.BUY },
                    label = { Text("Buy") }
                )
                FilterChip(
                    selected = activeFilter == HistoryFilter.UPI_SELL,
                    onClick = { activeFilter = HistoryFilter.UPI_SELL },
                    label = { Text("UPI Sell") }
                )
                FilterChip(
                    selected = activeFilter == HistoryFilter.BANK_SELL,
                    onClick = { activeFilter = HistoryFilter.BANK_SELL },
                    label = { Text("Bank Sell") }
                )
                FilterChip(
                    selected = activeFilter == HistoryFilter.TRANSFER,
                    onClick = { activeFilter = HistoryFilter.TRANSFER },
                    label = { Text("Transfer") }
                )
            }

            if (filtered.isEmpty()) {
                Text(
                    text = "No transactions recorded for this category yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.id }) { tx ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = tx.type.replace("_", " "),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (tx.type == "BUY") BrandBlue else EmeraldGreen
                                    )
                                    Text(
                                        text = "${formatDecimal(tx.totalTokens)} Token",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${tx.methodLabel} • Ref: ${tx.referenceNo}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = formatTimestamp(tx.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(shape = RoundedCornerShape(4.dp), color = EmeraldSoft) {
                                        Text(
                                            text = tx.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldGreen,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkUpiSheet(
    onAddUpi: (providerName: String, phone: String, upiId: String) -> Unit,
    onDismiss: () -> Unit
) {
    val providers = listOf("Paytm_business", "Phonepe", "Mobikwik", "Amazon", "GPay")
    var selectedProvider by remember { mutableStateOf(providers.first()) }
    var phone by remember { mutableStateOf("") }
    var upiHandle by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Link New UPI Account",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                providers.forEach { p ->
                    FilterChip(
                        selected = selectedProvider == p,
                        onClick = { selectedProvider = p },
                        label = { Text(p) }
                    )
                }
            }
            OutlinedTextField(
                value = phone,
                onValueChange = { if (it.length <= 12) phone = it.filter(Char::isDigit) },
                label = { Text("Registered Mobile Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = upiHandle,
                onValueChange = { upiHandle = it.trim() },
                label = { Text("UPI ID (e.g. name@ybl)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (phone.length >= 6 && upiHandle.contains("@")) {
                        onAddUpi(selectedProvider, phone, upiHandle)
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Link UPI Account")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankCardsSheet(
    cards: List<BankCardEntity>,
    onAddCard: (bankName: String, holder: String, number: String, ifsc: String) -> Unit,
    onDeleteCard: (Int) -> Unit,
    onSellToCard: (BankCardEntity, Double) -> Unit,
    onDismiss: () -> Unit
) {
    var showAddForm by remember { mutableStateOf(false) }
    var bankName by remember { mutableStateOf("") }
    var holderName by remember { mutableStateOf("") }
    var accountNum by remember { mutableStateOf("") }
    var ifsc by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .heightIn(max = 540.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Bank Cards",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                OutlinedButton(onClick = { showAddForm = !showAddForm }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (showAddForm) "View List" else "Add Card")
                }
            }

            if (showAddForm) {
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Bank Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = holderName,
                    onValueChange = { holderName = it },
                    label = { Text("Account Holder Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = accountNum,
                    onValueChange = { accountNum = it.filter(Char::isDigit) },
                    label = { Text("Account Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ifsc,
                    onValueChange = { ifsc = it.uppercase() },
                    label = { Text("IFSC Code") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (bankName.isNotBlank() && holderName.isNotBlank() && accountNum.length >= 6) {
                            onAddCard(bankName.trim(), holderName.trim(), accountNum, ifsc.trim().ifBlank { "BANK0001" })
                            showAddForm = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Save Bank Card")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(cards, key = { it.id }) { card ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(card.bankName, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${card.accountHolder} • ${card.maskedAccount}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono)
                                    )
                                    Text(
                                        text = "IFSC: ${card.ifscCode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = {
                                        onSellToCard(card, 500.0)
                                        onDismiss()
                                    }) {
                                        Text("Sell ₹500")
                                    }
                                    IconButton(onClick = { onDeleteCard(card.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete Card",
                                            tint = PriceRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferTokenSheet(
    currentBalance: Double,
    onTransfer: (recipientId: String, amount: Double) -> Unit,
    onDismiss: () -> Unit
) {
    var recipientId by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Transfer Tokens",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Available Balance: ${formatDecimal(currentBalance)} Token",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                color = BrandBlue
            )
            OutlinedTextField(
                value = recipientId,
                onValueChange = { recipientId = it.filter(Char::isDigit) },
                label = { Text("Recipient User ID") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Amount to Transfer") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (recipientId.length >= 4 && amt > 0.0) {
                        onTransfer(recipientId, amt)
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Confirm Transfer")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickSellSheet(
    currentBalance: Double,
    activeUpis: List<UpiAccountEntity>,
    bankCards: List<BankCardEntity>,
    onSellViaUpi: (Double, UpiAccountEntity) -> Unit,
    onSellViaBank: (Double, BankCardEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var amount by remember { mutableStateOf("300") }
    var selectedUpi by remember(activeUpis) { mutableStateOf(activeUpis.firstOrNull { it.status == "ACTIVE" }) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Sell Faster",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Available: ${formatDecimal(currentBalance)} Token",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                color = BrandBlue
            )
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter(Char::isDigit) },
                label = { Text("Sell Token Amount") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (activeUpis.any { it.status == "ACTIVE" }) {
                Text("Select Active UPI:", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    activeUpis.filter { it.status == "ACTIVE" }.forEach { upi ->
                        FilterChip(
                            selected = selectedUpi?.id == upi.id,
                            onClick = { selectedUpi = upi },
                            label = { Text("${upi.providerName} (${upi.upiId})") }
                        )
                    }
                }
            }
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    val target = selectedUpi
                    if (amt > 0 && target != null) {
                        onSellViaUpi(amt, target)
                        onDismiss()
                    }
                },
                enabled = selectedUpi != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Sell via Selected UPI")
            }
            if (bankCards.isNotEmpty()) {
                OutlinedButton(
                    onClick = {
                        val amt = amount.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            onSellViaBank(amt, bankCards.first())
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Sell via ${bankCards.first().bankName} (${bankCards.first().maskedAccount})")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportSheet(
    tickets: List<SupportTicketEntity>,
    onSubmitTicket: (subject: String, message: String) -> Unit,
    onDismiss: () -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .heightIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = BrandBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Official Online Support",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
            Text(
                text = "Desk Handle: @TokenPay_cs • Average response under 5 mins",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Issue Topic (e.g. Order Delay / UPI Activation)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Describe your request") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (subject.isNotBlank() && message.isNotBlank()) {
                        onSubmitTicket(subject.trim(), message.trim())
                        subject = ""
                        message = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Submit Support Ticket")
            }

            if (tickets.isNotEmpty()) {
                HorizontalDivider()
                Text("Recent Tickets", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tickets, key = { it.id }) { t ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(t.subject, fontWeight = FontWeight.SemiBold)
                                    Text(t.status, color = EmeraldGreen, style = MaterialTheme.typography.labelSmall)
                                }
                                Text(
                                    text = t.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun TutorialDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("How TokenPay Works") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. Link UPI: Go to the UPI tab and add your UPI handle, then tap Activate.")
                Text("2. Buy Tokens: Pick an offer in the Buy tab under UPI or USDT to credit Tokens + Rewards.")
                Text("3. Sell Faster: Toggle Auto Selling or use Sell Faster to settle Tokens to your active UPI or Bank Card.")
                Text("4. Team Tasks: Track your daily reward progress in the Team tab.")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Got It") }
        }
    )
}

@Composable
fun EventCenterDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Event Center") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("• Orders Under ₹1,000 Bonus: 5% + ₹6 extra Token reward per order.")
                Text("• USDT Settlement: 1 USDT ≈ 112 Token with priority order matching.")
                Text("• Daily Commission Goal: Reach 500 daily commission points in Team tab.")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun ModifyPasswordDialog(
    onUpdatePassword: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modify Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it; error = null },
                    label = { Text("New Password") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = confirmPass,
                    onValueChange = { confirmPass = it; error = null },
                    label = { Text("Confirm Password") },
                    singleLine = true
                )
                if (error != null) {
                    Text(error!!, color = PriceRed, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    newPass.length < 4 -> error = "Password must be at least 4 characters."
                    newPass != confirmPass -> error = "Passwords do not match."
                    else -> {
                        onUpdatePassword(newPass)
                        onDismiss()
                    }
                }
            }) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun SellSettingsDialog(
    autoSelling: Boolean,
    onToggleAutoSelling: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var minAmt by remember { mutableStateOf("100") }
    var maxAmt by remember { mutableStateOf("10000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sell Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = minAmt,
                    onValueChange = { minAmt = it.filter(Char::isDigit) },
                    label = { Text("Minimum Sell Amount (₹)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = maxAmt,
                    onValueChange = { maxAmt = it.filter(Char::isDigit) },
                    label = { Text("Maximum Sell Amount (₹)") },
                    singleLine = true
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleAutoSelling(!autoSelling) }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Auto Match Orders")
                    Text(
                        text = if (autoSelling) "ON" else "OFF",
                        fontWeight = FontWeight.Bold,
                        color = if (autoSelling) EmeraldGreen else PriceRed
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Save") }
        }
    )
}

@Composable
fun NewsDetailDialog(
    news: NewsItemEntity,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(news.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(news.summary, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = news.timestampText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
