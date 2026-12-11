package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "market_orders")
data class MarketOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderNo: String,
    val channel: String, // "UPI" or "USDT"
    val amountInr: Double,
    val rewardPercent: Double,
    val flatBonus: Double,
    val totalTokens: Double,
    val walletProvider: String, // "Paytm", "PhonePe", "MobiKwik", "Amazon"
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "upi_accounts")
data class UpiAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val providerName: String, // "Amazon", "Paytm_business", "Mobikwik", "Phonepe", "GPay"
    val maskedPhone: String,
    val upiId: String,
    val status: String, // "ACTIVE" or "NO_RECEIVE_DATA"
    val isSelling: Boolean = true,
    val needReceive: Boolean = false,
    val dailyLimit: Double = 50000.0,
    val receivedToday: Double = 0.0,
    val mode: String = "Sell" // "Buy" or "Sell"
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "BUY", "UPI_SELL", "BANK_SELL", "TRANSFER"
    val referenceNo: String,
    val amountInr: Double,
    val rewardTokens: Double,
    val totalTokens: Double,
    val methodLabel: String,
    val status: String, // "Completed", "Processing"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bank_cards")
data class BankCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bankName: String,
    val accountHolder: String,
    val maskedAccount: String,
    val ifscCode: String,
    val isPrimary: Boolean = false
)

@Entity(tableName = "news_items")
data class NewsItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val summary: String,
    val timestampText: String,
    val category: String
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val message: String,
    val status: String = "Open",
    val createdAt: Long = System.currentTimeMillis()
)
