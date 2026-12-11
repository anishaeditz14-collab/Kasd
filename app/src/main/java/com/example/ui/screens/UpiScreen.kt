package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.UpiAccountEntity
import com.example.ui.formatDecimal
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PriceRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpiScreen(
    accounts: List<UpiAccountEntity>,
    onToggleSelling: (UpiAccountEntity) -> Unit,
    onActivateAccount: (UpiAccountEntity) -> Unit,
    onOpenLinkNewUpi: () -> Unit,
    onOpenUpiTutorial: () -> Unit,
    onSellViaUpi: (UpiAccountEntity, Double) -> Unit,
    onDeleteUpi: (Int) -> Unit
) {
    var mode by remember { mutableStateOf("Sell") }
    var operateAccount by remember { mutableStateOf<UpiAccountEntity?>(null) }
    var detailsAccount by remember { mutableStateOf<UpiAccountEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Notice & Buttons
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Changed your UPI ID? Please relink right away.",
                            color = PriceRed,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandBlueSoft,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onOpenUpiTutorial() }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "UPI Tutorial",
                                        color = BrandBlue,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                            Button(
                                onClick = onOpenLinkNewUpi,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("link_upi_button")
                            ) {
                                Text("Link New UPI", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Buy / Sell Segmented Toggle
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf("Buy", "Sell").forEach { option ->
                            val selected = mode == option
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                                shadowElevation = if (selected) 1.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { mode = option }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = option,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Linked UPI List
            items(accounts, key = { it.id }) { account ->
                UpiAccountCard(
                    account = account,
                    isSellMode = mode == "Sell",
                    onToggleSelling = { onToggleSelling(account) },
                    onOperate = { operateAccount = account },
                    onDetails = { detailsAccount = account },
                    onActivate = { onActivateAccount(account) }
                )
            }
        }
    }

    operateAccount?.let { account ->
        var sellAmount by remember(account.id) { mutableStateOf("500") }
        ModalBottomSheet(onDismissRequest = { operateAccount = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Operate ${account.providerName}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = account.upiId,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = sellAmount,
                    onValueChange = { sellAmount = it.filter(Char::isDigit) },
                    label = { Text("Sell Token Amount") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val amt = sellAmount.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            onSellViaUpi(account, amt)
                            operateAccount = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Sell Tokens to this UPI")
                }
                OutlinedButton(
                    onClick = {
                        onDeleteUpi(account.id)
                        operateAccount = null
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PriceRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Unlink UPI Account")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    detailsAccount?.let { account ->
        AlertDialog(
            onDismissRequest = { detailsAccount = null },
            title = { Text("${account.providerName} Details") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("UPI Handle: ${account.upiId}")
                    Text("Phone: ${account.maskedPhone}")
                    Text("Status: ${if (account.status == "ACTIVE") "Active" else "Pending Activation"}")
                    Text("Daily Limit: ₹${formatDecimal(account.dailyLimit)}")
                    Text("Received Today: ₹${formatDecimal(account.receivedToday)}")
                }
            },
            confirmButton = {
                TextButton(onClick = { detailsAccount = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun UpiAccountCard(
    account: UpiAccountEntity,
    isSellMode: Boolean,
    onToggleSelling: () -> Unit,
    onOperate: () -> Unit,
    onDetails: () -> Unit,
    onActivate: () -> Unit
) {
    val isActive = account.status == "ACTIVE"
    val (badgeColor, badgeLabel) = when {
        account.providerName.contains("Paytm", true) -> Color(0xFF002970) to "PB"
        account.providerName.contains("Mobikwik", true) -> Color(0xFF0066CC) to "M"
        account.providerName.contains("Phonepe", true) -> Color(0xFF5F259F) to "पे"
        account.providerName.contains("Amazon", true) -> Color(0xFFFF9900) to "A"
        else -> BrandBlue to "U"
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = CircleShape,
                        color = badgeColor,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = badgeLabel,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = account.providerName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = account.maskedPhone,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = account.upiId,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isActive) EmeraldSoft else AmberSoft
                ) {
                    Text(
                        text = if (isActive) "Active" else "No receive data",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isActive) EmeraldGreen else AmberGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isActive && account.isSelling) EmeraldSoft else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1.35f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (!isActive) "Need receive" else if (isSellMode) "Selling" else "Buying",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isActive && account.isSelling) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Switch(
                            checked = account.isSelling,
                            onCheckedChange = { onToggleSelling() },
                            enabled = isActive
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOperate,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text("Operate")
                }

                OutlinedButton(
                    onClick = onDetails,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandBlue),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text("Details")
                }
            }

            if (!isActive) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberSoft.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No receive yet",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AmberGold
                                )
                            )
                            Text(
                                text = "Activate account to start selling.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF78350F)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onActivate,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                        ) {
                            Text("Activate")
                        }
                    }
                }
            }
        }
    }
}
