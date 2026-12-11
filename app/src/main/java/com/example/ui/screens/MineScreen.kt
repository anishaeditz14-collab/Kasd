package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserProfileState
import com.example.ui.HistoryFilter
import com.example.ui.formatCurrencyInt
import com.example.ui.formatDecimal
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PriceRed

@Composable
fun MineScreen(
    profile: UserProfileState,
    onOpenTransferTokens: () -> Unit,
    onOpenProfitSummary: () -> Unit,
    onOpenHistory: (HistoryFilter) -> Unit,
    onOpenBankCards: () -> Unit,
    onOpenEventCenter: () -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenModifyPassword: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onLogout: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Profile Header
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.img_user_avatar),
                                contentDescription = stringResource(R.string.avatar_cd),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Reward: ${profile.rewardRatePercent.toInt()}%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "ID: ${profile.userId}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onLogout,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Sign Out",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Logout")
                        }
                    }
                }
            }

            // Menu List Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Balance Row with Indian Flag Emblem
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenTransferTokens() }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IndiaEmblemIcon(modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(14.dp))
                                Text("Token", style = MaterialTheme.typography.bodyLarge)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = formatDecimal(profile.tokenBalance),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberGold
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        MineMenuRow(
                            icon = Icons.Rounded.CardGiftcard,
                            iconTint = PriceRed,
                            title = "Today Profit",
                            trailingValue = formatCurrencyInt(profile.todayProfit),
                            trailingColor = AmberGold,
                            onClick = onOpenProfitSummary
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        MineMenuRow(
                            icon = Icons.Rounded.ReceiptLong,
                            iconTint = BrandBlue,
                            title = "UPI Sell History",
                            onClick = { onOpenHistory(HistoryFilter.UPI_SELL) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        MineMenuRow(
                            icon = Icons.Rounded.CreditCard,
                            iconTint = Color(0xFF0284C7),
                            title = "My Bank Cards",
                            onClick = onOpenBankCards
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        MineMenuRow(
                            icon = Icons.Rounded.AccountBalance,
                            iconTint = BrandBlue,
                            title = "Bank Sell History",
                            onClick = { onOpenHistory(HistoryFilter.BANK_SELL) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        MineMenuRow(
                            icon = Icons.Rounded.History,
                            iconTint = Color(0xFF2563EB),
                            title = "Buy History",
                            onClick = { onOpenHistory(HistoryFilter.BUY) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        MineMenuRow(
                            icon = Icons.Rounded.SwapHoriz,
                            iconTint = EmeraldGreen,
                            title = "Transfer Token History",
                            onClick = { onOpenHistory(HistoryFilter.TRANSFER) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        MineMenuRow(
                            icon = Icons.Rounded.ConfirmationNumber,
                            iconTint = AmberGold,
                            title = "Event Center",
                            onClick = onOpenEventCenter
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        MineMenuRow(
                            icon = Icons.Rounded.PlayCircle,
                            iconTint = Color(0xFF1E293B),
                            title = "Tutorial",
                            onClick = onOpenTutorial
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        MineMenuRow(
                            icon = Icons.Rounded.SupportAgent,
                            iconTint = Color(0xFF6366F1),
                            title = "Official Service",
                            onClick = onOpenSupport
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        MineMenuRow(
                            icon = Icons.Rounded.LockReset,
                            iconTint = BrandBlue,
                            title = "Modify Password",
                            onClick = onOpenModifyPassword
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        MineMenuRow(
                            icon = Icons.Rounded.AdminPanelSettings,
                            iconTint = Color(0xFF0A1D4E),
                            title = "Admin Panel",
                            trailingValue = "Manage",
                            trailingColor = BrandBlue,
                            onClick = onOpenAdminPanel
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.local_mode_banner),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MineMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    trailingValue: String? = null,
    trailingColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = iconTint.copy(alpha = 0.12f),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (trailingValue != null) {
                Text(
                    text = trailingValue,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        color = trailingColor
                    )
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
