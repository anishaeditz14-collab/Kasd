package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BankCardEntity
import com.example.data.MarketOrderEntity
import com.example.data.NewsItemEntity
import com.example.data.SupportTicketEntity
import com.example.data.TokenPayRepository
import com.example.data.TransactionEntity
import com.example.data.UpiAccountEntity
import com.example.data.UserPreferencesRepository
import com.example.data.UserProfileState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    Home, Buy, Upi, Team, Mine
}

enum class HistoryFilter {
    ALL, BUY, UPI_SELL, BANK_SELL, TRANSFER
}

data class TokenPayUiState(
    val profile: UserProfileState = UserProfileState(),
    val orders: List<MarketOrderEntity> = emptyList(),
    val allOrders: List<MarketOrderEntity> = emptyList(),
    val upiAccounts: List<UpiAccountEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val bankCards: List<BankCardEntity> = emptyList(),
    val newsItems: List<NewsItemEntity> = emptyList(),
    val supportTickets: List<SupportTicketEntity> = emptyList(),
    val isReady: Boolean = false
)

class TokenPayViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val prefsRepo = UserPreferencesRepository(application)
    private val repository = TokenPayRepository(database.tokenPayDao(), prefsRepo)

    private val _selectedTab = MutableStateFlow(AppTab.Home)
    val selectedTab: StateFlow<AppTab> = _selectedTab

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    private val _isAdminUnlocked = MutableStateFlow(false)
    val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked

    private val _adminAuthError = MutableStateFlow<String?>(null)
    val adminAuthError: StateFlow<String?> = _adminAuthError

    private val _isReady = MutableStateFlow(false)

    val uiState: StateFlow<TokenPayUiState> = combine(
        repository.profileFlow,
        repository.activeOrdersFlow,
        repository.allOrdersFlow,
        repository.upiAccountsFlow,
        repository.transactionsFlow,
        repository.bankCardsFlow,
        repository.newsFlow,
        repository.supportTicketsFlow,
        _isReady
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        TokenPayUiState(
            profile = values[0] as UserProfileState,
            orders = values[1] as List<MarketOrderEntity>,
            allOrders = values[2] as List<MarketOrderEntity>,
            upiAccounts = values[3] as List<UpiAccountEntity>,
            transactions = values[4] as List<TransactionEntity>,
            bankCards = values[5] as List<BankCardEntity>,
            newsItems = values[6] as List<NewsItemEntity>,
            supportTickets = values[7] as List<SupportTicketEntity>,
            isReady = values[8] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TokenPayUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isReady.value = true
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun login(phone: String, password: String, savePassword: Boolean) {
        viewModelScope.launch {
            repository.login(phone.trim(), password, savePassword)
            _selectedTab.value = AppTab.Home
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _selectedTab.value = AppTab.Home
        }
    }

    fun updatePassword(newPassword: String) {
        viewModelScope.launch {
            repository.updatePassword(newPassword)
            _snackbarMessage.value = "Password updated successfully"
        }
    }

    fun toggleAutoSelling(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoSelling(enabled)
            _snackbarMessage.value = if (enabled) {
                "Auto Selling enabled"
            } else {
                "Auto Selling paused"
            }
        }
    }

    fun buyOrder(order: MarketOrderEntity, paymentLabel: String) {
        viewModelScope.launch {
            repository.completeBuyOrder(order, paymentLabel)
            _snackbarMessage.value = "Purchased ${formatDecimal(order.totalTokens)} Tokens!"
        }
    }

    fun createSellOrder(amountInr: Double, channel: String, walletProvider: String) {
        viewModelScope.launch {
            repository.createSellOrder(amountInr, channel, walletProvider)
            _snackbarMessage.value = "Order listed on $channel marketplace"
        }
    }

    fun refreshOrders() {
        viewModelScope.launch {
            repository.refreshOrders()
            _snackbarMessage.value = "Marketplace orders refreshed"
        }
    }

    fun sellViaUpi(amountTokens: Double, upiAccount: UpiAccountEntity) {
        val currentBal = uiState.value.profile.tokenBalance
        if (amountTokens <= 0.0 || amountTokens > currentBal) {
            _snackbarMessage.value = "Insufficient token balance"
            return
        }
        viewModelScope.launch {
            repository.sellViaUpi(amountTokens, upiAccount)
            _snackbarMessage.value = "Sold ${formatDecimal(amountTokens)} Tokens via ${upiAccount.providerName}"
        }
    }

    fun sellViaBank(amountTokens: Double, bankCard: BankCardEntity) {
        val currentBal = uiState.value.profile.tokenBalance
        if (amountTokens <= 0.0 || amountTokens > currentBal) {
            _snackbarMessage.value = "Insufficient token balance"
            return
        }
        viewModelScope.launch {
            repository.sellViaBank(amountTokens, bankCard)
            _snackbarMessage.value = "Sold ${formatDecimal(amountTokens)} Tokens to ${bankCard.bankName}"
        }
    }

    fun transferTokens(recipientId: String, amountTokens: Double) {
        val currentBal = uiState.value.profile.tokenBalance
        if (amountTokens <= 0.0 || amountTokens > currentBal) {
            _snackbarMessage.value = "Insufficient token balance"
            return
        }
        viewModelScope.launch {
            repository.transferTokens(recipientId, amountTokens)
            _snackbarMessage.value = "Transferred ${formatDecimal(amountTokens)} Tokens to $recipientId"
        }
    }

    fun addUpiAccount(providerName: String, phone: String, upiId: String) {
        viewModelScope.launch {
            repository.addUpiAccount(providerName, phone, upiId)
            _snackbarMessage.value = "$providerName UPI linked. Activate to start selling."
        }
    }

    fun toggleUpiSelling(account: UpiAccountEntity) {
        viewModelScope.launch {
            repository.toggleUpiSelling(account)
        }
    }

    fun activateUpiAccount(account: UpiAccountEntity) {
        viewModelScope.launch {
            repository.activateUpiAccount(account)
            _snackbarMessage.value = "${account.providerName} UPI activated for selling"
        }
    }

    fun deleteUpiAccount(id: Int) {
        viewModelScope.launch {
            repository.deleteUpiAccount(id)
            _snackbarMessage.value = "UPI account removed"
        }
    }

    fun addBankCard(bankName: String, holderName: String, accountNumber: String, ifscCode: String) {
        viewModelScope.launch {
            repository.addBankCard(bankName, holderName, accountNumber, ifscCode)
            _snackbarMessage.value = "$bankName card linked"
        }
    }

    fun deleteBankCard(id: Int) {
        viewModelScope.launch {
            repository.deleteBankCard(id)
            _snackbarMessage.value = "Bank card removed"
        }
    }

    fun submitSupportTicket(subject: String, message: String) {
        viewModelScope.launch {
            repository.submitSupportTicket(subject, message)
            _snackbarMessage.value = "Support ticket submitted"
        }
    }

    fun adminCreateOrder(
        channel: String,
        amountInr: Double,
        rewardPercent: Double,
        flatBonus: Double,
        walletProvider: String
    ) {
        viewModelScope.launch {
            repository.adminCreateOrder(channel, amountInr, rewardPercent, flatBonus, walletProvider)
            _snackbarMessage.value = "Admin order published to $channel"
        }
    }

    fun adminDeleteOrder(id: Int) {
        viewModelScope.launch {
            repository.adminDeleteOrder(id)
            _snackbarMessage.value = "Order deleted"
        }
    }

    fun adminUpdateOrder(
        order: MarketOrderEntity,
        channel: String,
        amountInr: Double,
        rewardPercent: Double,
        flatBonus: Double,
        walletProvider: String,
        isCompleted: Boolean
    ) {
        viewModelScope.launch {
            repository.adminUpdateOrder(
                order = order,
                channel = channel,
                amountInr = amountInr,
                rewardPercent = rewardPercent,
                flatBonus = flatBonus,
                walletProvider = walletProvider,
                isCompleted = isCompleted
            )
            _snackbarMessage.value = "Order #${order.orderNo} updated"
        }
    }

    fun adminToggleOrderStatus(order: MarketOrderEntity) {
        viewModelScope.launch {
            repository.adminToggleOrderStatus(order)
            _snackbarMessage.value = if (!order.isCompleted) {
                "Order #${order.orderNo} marked Completed"
            } else {
                "Order #${order.orderNo} reopened as Active"
            }
        }
    }

    fun adminResolveTicket(ticket: SupportTicketEntity) {
        viewModelScope.launch {
            repository.adminResolveTicket(ticket)
            _snackbarMessage.value = "Ticket marked Resolved"
        }
    }

    fun adminPublishNews(title: String, summary: String, category: String) {
        viewModelScope.launch {
            repository.adminPublishNews(title, summary, category)
            _snackbarMessage.value = "Announcement published to Home"
        }
    }

    fun adminDeleteNews(id: Int) {
        viewModelScope.launch {
            repository.adminDeleteNews(id)
            _snackbarMessage.value = "Announcement removed"
        }
    }

    fun adminUpdateRewardRate(ratePercent: Double) {
        viewModelScope.launch {
            repository.adminUpdateRewardRate(ratePercent)
            _snackbarMessage.value = "Reward rate updated to ${ratePercent.toInt()}%"
        }
    }

    fun adminSetTokenBalance(newBalance: Double) {
        viewModelScope.launch {
            repository.adminSetTokenBalance(newBalance)
            _snackbarMessage.value = "Wallet balance set to ${formatDecimal(newBalance)}"
        }
    }

    fun adminUpdateReceiveUpiId(upiId: String) {
        val cleaned = upiId.trim()
        if (!cleaned.contains("@")) {
            _snackbarMessage.value = "Enter a valid UPI ID (e.g. name@fam)"
            return
        }
        viewModelScope.launch {
            repository.adminUpdateReceiveUpiId(cleaned)
            _snackbarMessage.value = "Payment Receive UPI updated to $cleaned"
        }
    }

    fun clearAdminAuthError() {
        _adminAuthError.value = null
    }

    fun createAdminCredentials(adminId: String, password: String) {
        val trimmedId = adminId.trim()
        if (trimmedId.length < 3) {
            _adminAuthError.value = "Admin ID must be at least 3 characters."
            return
        }
        if (password.length < 6) {
            _adminAuthError.value = "Admin password must be at least 6 characters."
            return
        }
        viewModelScope.launch {
            repository.saveAdminCredentials(trimmedId, password)
            _adminAuthError.value = null
            _isAdminUnlocked.value = true
            _snackbarMessage.value = "Admin ID '$trimmedId' created"
        }
    }

    fun loginAdmin(adminId: String, password: String) {
        viewModelScope.launch {
            val ok = repository.verifyAdminCredentials(adminId, password)
            if (ok) {
                _adminAuthError.value = null
                _isAdminUnlocked.value = true
            } else {
                _adminAuthError.value = "Invalid Admin ID or password."
            }
        }
    }

    fun updateAdminCredentials(currentPassword: String, newAdminId: String, newPassword: String) {
        val currentId = uiState.value.profile.adminId
        val trimmedNewId = newAdminId.trim().ifBlank { currentId }
        if (trimmedNewId.length < 3 || newPassword.length < 6) {
            _snackbarMessage.value = "Admin ID (3+ chars) and new password (6+ chars) required"
            return
        }
        viewModelScope.launch {
            val verified = repository.verifyAdminCredentials(currentId, currentPassword)
            if (!verified) {
                _snackbarMessage.value = "Current admin password is incorrect"
                return@launch
            }
            repository.saveAdminCredentials(trimmedNewId, newPassword)
            _snackbarMessage.value = "Admin ID & password updated"
        }
    }

    fun lockAdminPanel() {
        _isAdminUnlocked.value = false
        _adminAuthError.value = null
    }
}
