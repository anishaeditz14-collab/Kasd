package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

class TokenPayRepository(
    private val dao: TokenPayDao,
    private val prefs: UserPreferencesRepository
) {
    val profileFlow: Flow<UserProfileState> = prefs.profileFlow
    val activeOrdersFlow: Flow<List<MarketOrderEntity>> = dao.observeActiveOrders()
    val allOrdersFlow: Flow<List<MarketOrderEntity>> = dao.observeAllOrders()
    val upiAccountsFlow: Flow<List<UpiAccountEntity>> = dao.observeUpiAccounts()
    val transactionsFlow: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val bankCardsFlow: Flow<List<BankCardEntity>> = dao.observeBankCards()
    val newsFlow: Flow<List<NewsItemEntity>> = dao.observeNews()
    val supportTicketsFlow: Flow<List<SupportTicketEntity>> = dao.observeSupportTickets()

    suspend fun ensureSeeded() {
        if (dao.getOrderCount() == 0) {
            dao.insertOrders(sampleOrders())
        }
        if (dao.getUpiCount() == 0) {
            dao.insertUpiAccounts(
                listOf(
                    UpiAccountEntity(
                        providerName = "Amazon",
                        maskedPhone = "923****892",
                        upiId = "923****892@yapl",
                        status = "NO_RECEIVE_DATA",
                        isSelling = false,
                        needReceive = true,
                        dailyLimit = 25000.0,
                        receivedToday = 0.0,
                        mode = "Sell"
                    ),
                    UpiAccountEntity(
                        providerName = "Paytm_business",
                        maskedPhone = "953****761",
                        upiId = "pay****bpn@pty",
                        status = "ACTIVE",
                        isSelling = true,
                        needReceive = false,
                        dailyLimit = 100000.0,
                        receivedToday = 4200.0,
                        mode = "Sell"
                    ),
                    UpiAccountEntity(
                        providerName = "Mobikwik",
                        maskedPhone = "953****761",
                        upiId = "953****1-1@mbkns",
                        status = "ACTIVE",
                        isSelling = true,
                        needReceive = false,
                        dailyLimit = 50000.0,
                        receivedToday = 1500.0,
                        mode = "Sell"
                    ),
                    UpiAccountEntity(
                        providerName = "Paytm_business",
                        maskedPhone = "754****049",
                        upiId = "pay****nc3@pty",
                        status = "ACTIVE",
                        isSelling = true,
                        needReceive = false,
                        dailyLimit = 100000.0,
                        receivedToday = 3600.0,
                        mode = "Sell"
                    ),
                    UpiAccountEntity(
                        providerName = "Phonepe",
                        maskedPhone = "923****892",
                        upiId = "923****2-3@ybl",
                        status = "ACTIVE",
                        isSelling = true,
                        needReceive = false,
                        dailyLimit = 75000.0,
                        receivedToday = 900.0,
                        mode = "Sell"
                    )
                )
            )
        }
        if (dao.getBankCardCount() == 0) {
            dao.insertBankCard(
                BankCardEntity(
                    bankName = "HDFC Bank",
                    accountHolder = "Karan Singhania",
                    maskedAccount = "•••• 4821",
                    ifscCode = "HDFC0001420",
                    isPrimary = true
                )
            )
        }
        if (dao.getTransactionCount() == 0) {
            val now = System.currentTimeMillis()
            dao.insertTransactions(
                listOf(
                    TransactionEntity(
                        type = "BUY",
                        referenceNo = "6349698833670149",
                        amountInr = 500.0,
                        rewardTokens = 31.0,
                        totalTokens = 531.0,
                        methodLabel = "UPI • Paytm",
                        status = "Completed",
                        createdAt = now - 3_600_000L
                    ),
                    TransactionEntity(
                        type = "UPI_SELL",
                        referenceNo = "7741290418229103",
                        amountInr = 1200.0,
                        rewardTokens = 60.0,
                        totalTokens = 1200.0,
                        methodLabel = "Paytm_business",
                        status = "Completed",
                        createdAt = now - 7_200_000L
                    ),
                    TransactionEntity(
                        type = "TRANSFER",
                        referenceNo = "TR9910421882",
                        amountInr = 250.0,
                        rewardTokens = 0.0,
                        totalTokens = 250.0,
                        methodLabel = "To ID: 1098441209",
                        status = "Completed",
                        createdAt = now - 86_400_000L
                    )
                )
            )
        }
        if (dao.getNewsCount() == 0) {
            dao.insertNews(
                listOf(
                    NewsItemEntity(
                        title = "Contact Online Support",
                        summary = "24/7 verified support desk is available via the floating headset icon for order verification and UPI relinking help.",
                        timestampText = "2026-05-16 16:29:49",
                        category = "Support"
                    ),
                    NewsItemEntity(
                        title = "Reward Rate & Bonus Update",
                        summary = "Orders under ₹1,000 include 5% + ₹6 extra reward. USDT conversion rate is updated to 1 USDT ≈ 112 Token.",
                        timestampText = "2026-05-15 10:15:00",
                        category = "Update"
                    ),
                    NewsItemEntity(
                        title = "Keep UPI IDs Up to Date",
                        summary = "If your merchant or personal UPI handle changes, please relink and activate it under the UPI tab before selling.",
                        timestampText = "2026-05-14 09:00:00",
                        category = "Security"
                    )
                )
            )
        }
    }

    suspend fun login(phone: String, password: String, savePassword: Boolean) {
        prefs.login(phone, password, savePassword)
    }

    suspend fun logout() {
        prefs.logout()
    }

    suspend fun updatePassword(newPassword: String) {
        prefs.updatePassword(newPassword)
    }

    suspend fun setAutoSelling(enabled: Boolean) {
        prefs.setAutoSelling(enabled)
    }

    suspend fun completeBuyOrder(order: MarketOrderEntity, paymentLabel: String) {
        dao.updateOrder(order.copy(isCompleted = true))
        val rewardTokens = order.totalTokens - order.amountInr
        val isUsdt = order.channel == "USDT"
        prefs.recordPurchase(
            addedTokens = order.totalTokens,
            profitDelta = rewardTokens.coerceAtLeast(0.0),
            isUsdt = isUsdt,
            orderAmount = order.amountInr
        )
        dao.insertTransaction(
            TransactionEntity(
                type = "BUY",
                referenceNo = order.orderNo,
                amountInr = order.amountInr,
                rewardTokens = rewardTokens,
                totalTokens = order.totalTokens,
                methodLabel = "${order.channel} • $paymentLabel",
                status = "Completed"
            )
        )
    }

    suspend fun createSellOrder(amountInr: Double, channel: String, walletProvider: String) {
        val bonus = if (amountInr < 1000.0) 6.0 else 0.0
        val reward = (amountInr * 0.05) + bonus
        val total = amountInr + reward
        val orderNo = "63496${Random.nextInt(100000000, 999999999)}"
        dao.insertOrder(
            MarketOrderEntity(
                orderNo = orderNo,
                channel = channel,
                amountInr = amountInr,
                rewardPercent = 5.0,
                flatBonus = bonus,
                totalTokens = total,
                walletProvider = walletProvider
            )
        )
    }

    suspend fun refreshOrders() {
        dao.insertOrders(sampleOrders().take(4))
    }

    suspend fun sellViaUpi(amountTokens: Double, upiAccount: UpiAccountEntity) {
        val reward = amountTokens * 0.05
        prefs.recordSaleOrTransfer(deductTokens = amountTokens, profitDelta = reward)
        dao.updateUpiAccount(
            upiAccount.copy(receivedToday = upiAccount.receivedToday + amountTokens)
        )
        dao.insertTransaction(
            TransactionEntity(
                type = "UPI_SELL",
                referenceNo = "UPI${Random.nextInt(10000000, 99999999)}",
                amountInr = amountTokens,
                rewardTokens = reward,
                totalTokens = amountTokens,
                methodLabel = "${upiAccount.providerName} (${upiAccount.upiId})",
                status = "Completed"
            )
        )
    }

    suspend fun sellViaBank(amountTokens: Double, bankCard: BankCardEntity) {
        val reward = amountTokens * 0.05
        prefs.recordSaleOrTransfer(deductTokens = amountTokens, profitDelta = reward)
        dao.insertTransaction(
            TransactionEntity(
                type = "BANK_SELL",
                referenceNo = "BNK${Random.nextInt(10000000, 99999999)}",
                amountInr = amountTokens,
                rewardTokens = reward,
                totalTokens = amountTokens,
                methodLabel = "${bankCard.bankName} ${bankCard.maskedAccount}",
                status = "Completed"
            )
        )
    }

    suspend fun transferTokens(recipientId: String, amountTokens: Double) {
        prefs.recordSaleOrTransfer(deductTokens = amountTokens, profitDelta = 0.0)
        dao.insertTransaction(
            TransactionEntity(
                type = "TRANSFER",
                referenceNo = "TR${Random.nextInt(10000000, 99999999)}",
                amountInr = amountTokens,
                rewardTokens = 0.0,
                totalTokens = amountTokens,
                methodLabel = "To ID: $recipientId",
                status = "Completed"
            )
        )
    }

    suspend fun addUpiAccount(providerName: String, phone: String, upiId: String) {
        val masked = if (phone.length >= 6) {
            "${phone.take(3)}****${phone.takeLast(3)}"
        } else {
            phone
        }
        dao.insertUpiAccount(
            UpiAccountEntity(
                providerName = providerName,
                maskedPhone = masked,
                upiId = upiId,
                status = "NO_RECEIVE_DATA",
                isSelling = false,
                needReceive = true,
                mode = "Sell"
            )
        )
    }

    suspend fun toggleUpiSelling(account: UpiAccountEntity) {
        dao.updateUpiAccount(account.copy(isSelling = !account.isSelling))
    }

    suspend fun activateUpiAccount(account: UpiAccountEntity) {
        dao.updateUpiAccount(
            account.copy(
                status = "ACTIVE",
                isSelling = true,
                needReceive = false,
                receivedToday = account.receivedToday + 100.0
            )
        )
    }

    suspend fun deleteUpiAccount(id: Int) {
        dao.deleteUpiAccount(id)
    }

    suspend fun addBankCard(
        bankName: String,
        accountHolder: String,
        accountNumber: String,
        ifscCode: String
    ) {
        val masked = "•••• ${accountNumber.takeLast(4).padStart(4, '0')}"
        dao.insertBankCard(
            BankCardEntity(
                bankName = bankName,
                accountHolder = accountHolder,
                maskedAccount = masked,
                ifscCode = ifscCode.uppercase(),
                isPrimary = false
            )
        )
    }

    suspend fun deleteBankCard(id: Int) {
        dao.deleteBankCard(id)
    }

    suspend fun submitSupportTicket(subject: String, message: String) {
        dao.insertSupportTicket(SupportTicketEntity(subject = subject, message = message))
    }

    suspend fun adminCreateOrder(
        channel: String,
        amountInr: Double,
        rewardPercent: Double,
        flatBonus: Double,
        walletProvider: String
    ) {
        val reward = (amountInr * (rewardPercent / 100.0)) + flatBonus
        val total = amountInr + reward
        val orderNo = "63496${Random.nextInt(100000000, 999999999)}"
        dao.insertOrder(
            MarketOrderEntity(
                orderNo = orderNo,
                channel = channel,
                amountInr = amountInr,
                rewardPercent = rewardPercent,
                flatBonus = flatBonus,
                totalTokens = total,
                walletProvider = walletProvider
            )
        )
    }

    suspend fun adminDeleteOrder(id: Int) {
        dao.deleteOrder(id)
    }

    suspend fun adminUpdateOrder(
        order: MarketOrderEntity,
        channel: String,
        amountInr: Double,
        rewardPercent: Double,
        flatBonus: Double,
        walletProvider: String,
        isCompleted: Boolean
    ) {
        val reward = (amountInr * (rewardPercent / 100.0)) + flatBonus
        val total = amountInr + reward
        dao.updateOrder(
            order.copy(
                channel = channel,
                amountInr = amountInr,
                rewardPercent = rewardPercent,
                flatBonus = flatBonus,
                totalTokens = total,
                walletProvider = walletProvider,
                isCompleted = isCompleted
            )
        )
    }

    suspend fun adminToggleOrderStatus(order: MarketOrderEntity) {
        dao.updateOrder(order.copy(isCompleted = !order.isCompleted))
    }

    suspend fun adminResolveTicket(ticket: SupportTicketEntity) {
        dao.updateSupportTicket(ticket.copy(status = "Resolved"))
    }

    suspend fun adminPublishNews(title: String, summary: String, category: String) {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US)
        val ts = sdf.format(java.util.Date())
        dao.insertNewsItem(
            NewsItemEntity(
                title = title,
                summary = summary,
                timestampText = ts,
                category = category
            )
        )
    }

    suspend fun adminDeleteNews(id: Int) {
        dao.deleteNewsItem(id)
    }

    suspend fun adminUpdateRewardRate(ratePercent: Double) {
        prefs.updateRewardRate(ratePercent)
    }

    suspend fun adminSetTokenBalance(newBalance: Double) {
        prefs.setTokenBalance(newBalance)
    }

    suspend fun adminUpdateReceiveUpiId(upiId: String) {
        prefs.updateReceiveUpiId(upiId)
    }

    suspend fun saveAdminCredentials(adminId: String, password: String) {
        prefs.saveAdminCredentials(adminId, password)
    }

    suspend fun verifyAdminCredentials(adminId: String, password: String): Boolean {
        return prefs.verifyAdminCredentials(adminId, password)
    }

    private fun sampleOrders(): List<MarketOrderEntity> {
        val base = System.currentTimeMillis()
        return listOf(
            MarketOrderEntity(
                orderNo = "6349698833670149",
                channel = "UPI",
                amountInr = 300.0,
                rewardPercent = 5.0,
                flatBonus = 6.0,
                totalTokens = 321.0,
                walletProvider = "Paytm",
                createdAt = base
            ),
            MarketOrderEntity(
                orderNo = "6349693584629765",
                channel = "UPI",
                amountInr = 300.0,
                rewardPercent = 5.0,
                flatBonus = 6.0,
                totalTokens = 321.0,
                walletProvider = "PhonePe",
                createdAt = base - 1000
            ),
            MarketOrderEntity(
                orderNo = "6349687360282629",
                channel = "UPI",
                amountInr = 500.0,
                rewardPercent = 5.0,
                flatBonus = 6.0,
                totalTokens = 531.0,
                walletProvider = "MobiKwik",
                createdAt = base - 2000
            ),
            MarketOrderEntity(
                orderNo = "6349681294412088",
                channel = "UPI",
                amountInr = 1500.0,
                rewardPercent = 5.0,
                flatBonus = 0.0,
                totalTokens = 1575.0,
                walletProvider = "Paytm",
                createdAt = base - 3000
            ),
            MarketOrderEntity(
                orderNo = "6349674521009841",
                channel = "UPI",
                amountInr = 3500.0,
                rewardPercent = 5.0,
                flatBonus = 0.0,
                totalTokens = 3675.0,
                walletProvider = "Amazon",
                createdAt = base - 4000
            ),
            MarketOrderEntity(
                orderNo = "6349661904481205",
                channel = "UPI",
                amountInr = 6200.0,
                rewardPercent = 5.0,
                flatBonus = 0.0,
                totalTokens = 6510.0,
                walletProvider = "PhonePe",
                createdAt = base - 5000
            ),
            MarketOrderEntity(
                orderNo = "6349650188420911",
                channel = "UPI",
                amountInr = 8800.0,
                rewardPercent = 5.0,
                flatBonus = 0.0,
                totalTokens = 9240.0,
                walletProvider = "Paytm",
                createdAt = base - 6000
            ),
            MarketOrderEntity(
                orderNo = "6349642009128845",
                channel = "UPI",
                amountInr = 12000.0,
                rewardPercent = 5.0,
                flatBonus = 0.0,
                totalTokens = 12600.0,
                walletProvider = "MobiKwik",
                createdAt = base - 7000
            ),
            MarketOrderEntity(
                orderNo = "8841209334120012",
                channel = "USDT",
                amountInr = 5600.0, // 50 USDT
                rewardPercent = 5.0,
                flatBonus = 0.0,
                totalTokens = 5880.0,
                walletProvider = "USDT-TRC20",
                createdAt = base - 8000
            ),
            MarketOrderEntity(
                orderNo = "8841209334120049",
                channel = "USDT",
                amountInr = 11200.0, // 100 USDT
                rewardPercent = 5.0,
                flatBonus = 0.0,
                totalTokens = 11760.0,
                walletProvider = "USDT-BEP20",
                createdAt = base - 9000
            )
        )
    }
}
