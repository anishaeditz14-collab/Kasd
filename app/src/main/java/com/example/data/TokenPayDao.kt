package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TokenPayDao {
    // Market Orders
    @Query("SELECT * FROM market_orders WHERE isCompleted = 0 ORDER BY createdAt DESC")
    fun observeActiveOrders(): Flow<List<MarketOrderEntity>>

    @Query("SELECT * FROM market_orders ORDER BY isCompleted ASC, createdAt DESC")
    fun observeAllOrders(): Flow<List<MarketOrderEntity>>

    @Query("SELECT COUNT(*) FROM market_orders")
    suspend fun getOrderCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<MarketOrderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: MarketOrderEntity)

    @Update
    suspend fun updateOrder(order: MarketOrderEntity)

    @Query("DELETE FROM market_orders WHERE id = :id")
    suspend fun deleteOrder(id: Int)

    // UPI Accounts
    @Query("SELECT * FROM upi_accounts ORDER BY id ASC")
    fun observeUpiAccounts(): Flow<List<UpiAccountEntity>>

    @Query("SELECT COUNT(*) FROM upi_accounts")
    suspend fun getUpiCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpiAccounts(accounts: List<UpiAccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpiAccount(account: UpiAccountEntity)

    @Update
    suspend fun updateUpiAccount(account: UpiAccountEntity)

    @Query("DELETE FROM upi_accounts WHERE id = :id")
    suspend fun deleteUpiAccount(id: Int)

    // Transactions
    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun getTransactionCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(items: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(item: TransactionEntity)

    // Bank Cards
    @Query("SELECT * FROM bank_cards ORDER BY isPrimary DESC, id DESC")
    fun observeBankCards(): Flow<List<BankCardEntity>>

    @Query("SELECT COUNT(*) FROM bank_cards")
    suspend fun getBankCardCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBankCard(card: BankCardEntity)

    @Query("DELETE FROM bank_cards WHERE id = :id")
    suspend fun deleteBankCard(id: Int)

    // News
    @Query("SELECT * FROM news_items ORDER BY id DESC")
    fun observeNews(): Flow<List<NewsItemEntity>>

    @Query("SELECT COUNT(*) FROM news_items")
    suspend fun getNewsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(items: List<NewsItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewsItem(item: NewsItemEntity)

    @Query("DELETE FROM news_items WHERE id = :id")
    suspend fun deleteNewsItem(id: Int)

    // Support Tickets
    @Query("SELECT * FROM support_tickets ORDER BY createdAt DESC")
    fun observeSupportTickets(): Flow<List<SupportTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportTicket(ticket: SupportTicketEntity)

    @Update
    suspend fun updateSupportTicket(ticket: SupportTicketEntity)
}
