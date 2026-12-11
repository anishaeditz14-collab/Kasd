package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.dataStore by preferencesDataStore(name = "tokenpay_user_prefs")

data class UserProfileState(
    val isLoggedIn: Boolean = false,
    val phoneNumber: String = "8051924810",
    val savedPassword: String = "TokenPay@123",
    val savePassword: Boolean = true,
    val userId: String = "1097867701",
    val tokenBalance: Double = 1968.55,
    val todayProfit: Double = 0.0,
    val rewardRatePercent: Double = 5.0,
    val autoSelling: Boolean = true,
    val teamCount: Int = 3,
    val totalCommission: Double = 0.0,
    val myTotalProfit: Double = 0.0,
    val todayDirectBuy: Double = 0.0,
    val todayDirectUsdt: Double = 0.0,
    val yesterdayTeamCommission: Double = 0.0,
    val todayTeamCommission: Double = 0.0,
    val receiveUpiId: String = "rajuearinghelp@fam",
    val adminId: String = "",
    val isAdminConfigured: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val PHONE_NUMBER = stringPreferencesKey("phone_number")
        val SAVED_PASSWORD = stringPreferencesKey("saved_password")
        val SAVE_PASSWORD = booleanPreferencesKey("save_password")
        val USER_ID = stringPreferencesKey("user_id")
        val TOKEN_BALANCE = doublePreferencesKey("token_balance")
        val TODAY_PROFIT = doublePreferencesKey("today_profit")
        val REWARD_RATE = doublePreferencesKey("reward_rate")
        val AUTO_SELLING = booleanPreferencesKey("auto_selling")
        val TEAM_COUNT = intPreferencesKey("team_count")
        val TOTAL_COMMISSION = doublePreferencesKey("total_commission")
        val MY_TOTAL_PROFIT = doublePreferencesKey("my_total_profit")
        val TODAY_DIRECT_BUY = doublePreferencesKey("today_direct_buy")
        val TODAY_DIRECT_USDT = doublePreferencesKey("today_direct_usdt")
        val YESTERDAY_TEAM_COMMISSION = doublePreferencesKey("yesterday_team_commission")
        val TODAY_TEAM_COMMISSION = doublePreferencesKey("today_team_commission")
        val RECEIVE_UPI_ID = stringPreferencesKey("receive_upi_id")
        val ADMIN_ID = stringPreferencesKey("admin_id")
        val ADMIN_PASSWORD_HASH = stringPreferencesKey("admin_password_hash")
    }

    val profileFlow: Flow<UserProfileState> = context.dataStore.data.map { prefs ->
        UserProfileState(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            phoneNumber = prefs[Keys.PHONE_NUMBER] ?: "8051924810",
            savedPassword = prefs[Keys.SAVED_PASSWORD] ?: "TokenPay@123",
            savePassword = prefs[Keys.SAVE_PASSWORD] ?: true,
            userId = prefs[Keys.USER_ID] ?: "1097867701",
            tokenBalance = prefs[Keys.TOKEN_BALANCE] ?: 1968.55,
            todayProfit = prefs[Keys.TODAY_PROFIT] ?: 0.0,
            rewardRatePercent = prefs[Keys.REWARD_RATE] ?: 5.0,
            autoSelling = prefs[Keys.AUTO_SELLING] ?: true,
            teamCount = prefs[Keys.TEAM_COUNT] ?: 3,
            totalCommission = prefs[Keys.TOTAL_COMMISSION] ?: 0.0,
            myTotalProfit = prefs[Keys.MY_TOTAL_PROFIT] ?: 0.0,
            todayDirectBuy = prefs[Keys.TODAY_DIRECT_BUY] ?: 0.0,
            todayDirectUsdt = prefs[Keys.TODAY_DIRECT_USDT] ?: 0.0,
            yesterdayTeamCommission = prefs[Keys.YESTERDAY_TEAM_COMMISSION] ?: 0.0,
            todayTeamCommission = prefs[Keys.TODAY_TEAM_COMMISSION] ?: 0.0,
            receiveUpiId = prefs[Keys.RECEIVE_UPI_ID] ?: "rajuearinghelp@fam",
            adminId = prefs[Keys.ADMIN_ID] ?: "",
            isAdminConfigured = !(prefs[Keys.ADMIN_ID].isNullOrBlank() || prefs[Keys.ADMIN_PASSWORD_HASH].isNullOrBlank())
        )
    }

    suspend fun login(phone: String, password: String, savePassword: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.PHONE_NUMBER] = phone
            prefs[Keys.SAVE_PASSWORD] = savePassword
            if (savePassword) {
                prefs[Keys.SAVED_PASSWORD] = password
            } else {
                prefs[Keys.SAVED_PASSWORD] = ""
            }
            if (!prefs.contains(Keys.USER_ID)) {
                prefs[Keys.USER_ID] = "1097867701"
            }
            if (!prefs.contains(Keys.TOKEN_BALANCE)) {
                prefs[Keys.TOKEN_BALANCE] = 1968.55
            }
        }
    }

    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
        }
    }

    suspend fun updatePassword(newPassword: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SAVED_PASSWORD] = newPassword
            prefs[Keys.SAVE_PASSWORD] = true
        }
    }

    suspend fun setAutoSelling(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_SELLING] = enabled
        }
    }

    suspend fun recordPurchase(
        addedTokens: Double,
        profitDelta: Double,
        isUsdt: Boolean,
        orderAmount: Double
    ) {
        context.dataStore.edit { prefs ->
            val currentBal = prefs[Keys.TOKEN_BALANCE] ?: 1968.55
            val currentTodayProfit = prefs[Keys.TODAY_PROFIT] ?: 0.0
            val currentTotalProfit = prefs[Keys.MY_TOTAL_PROFIT] ?: 0.0
            val currentTotalComm = prefs[Keys.TOTAL_COMMISSION] ?: 0.0
            val currentTodayTeamComm = prefs[Keys.TODAY_TEAM_COMMISSION] ?: 0.0
            val currentDirectBuy = prefs[Keys.TODAY_DIRECT_BUY] ?: 0.0
            val currentDirectUsdt = prefs[Keys.TODAY_DIRECT_USDT] ?: 0.0

            val commBonus = (profitDelta * 0.25)

            prefs[Keys.TOKEN_BALANCE] = currentBal + addedTokens
            prefs[Keys.TODAY_PROFIT] = currentTodayProfit + profitDelta
            prefs[Keys.MY_TOTAL_PROFIT] = currentTotalProfit + profitDelta
            prefs[Keys.TOTAL_COMMISSION] = currentTotalComm + commBonus
            prefs[Keys.TODAY_TEAM_COMMISSION] = currentTodayTeamComm + commBonus
            if (isUsdt) {
                prefs[Keys.TODAY_DIRECT_USDT] = currentDirectUsdt + orderAmount
            } else {
                prefs[Keys.TODAY_DIRECT_BUY] = currentDirectBuy + orderAmount
            }
        }
    }

    suspend fun recordSaleOrTransfer(deductTokens: Double, profitDelta: Double = 0.0) {
        context.dataStore.edit { prefs ->
            val currentBal = prefs[Keys.TOKEN_BALANCE] ?: 1968.55
            val currentTodayProfit = prefs[Keys.TODAY_PROFIT] ?: 0.0
            val currentTotalProfit = prefs[Keys.MY_TOTAL_PROFIT] ?: 0.0
            prefs[Keys.TOKEN_BALANCE] = (currentBal - deductTokens).coerceAtLeast(0.0)
            if (profitDelta > 0) {
                prefs[Keys.TODAY_PROFIT] = currentTodayProfit + profitDelta
                prefs[Keys.MY_TOTAL_PROFIT] = currentTotalProfit + profitDelta
            }
        }
    }

    suspend fun updateRewardRate(ratePercent: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REWARD_RATE] = ratePercent.coerceIn(0.0, 50.0)
        }
    }

    suspend fun setTokenBalance(newBalance: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TOKEN_BALANCE] = newBalance.coerceAtLeast(0.0)
        }
    }

    suspend fun updateReceiveUpiId(upiId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.RECEIVE_UPI_ID] = upiId.trim()
        }
    }

    suspend fun saveAdminCredentials(adminId: String, password: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltHex = salt.joinToString("") { "%02x".format(it) }
        val hashHex = sha256Hex("$saltHex:$password")
        context.dataStore.edit { prefs ->
            prefs[Keys.ADMIN_ID] = adminId.trim()
            prefs[Keys.ADMIN_PASSWORD_HASH] = "$saltHex:$hashHex"
        }
    }

    suspend fun verifyAdminCredentials(adminId: String, password: String): Boolean {
        val prefs = context.dataStore.data.first()
        val storedId = prefs[Keys.ADMIN_ID] ?: return false
        val storedSaltedHash = prefs[Keys.ADMIN_PASSWORD_HASH] ?: return false
        val parts = storedSaltedHash.split(":", limit = 2)
        if (parts.size != 2 || storedId != adminId.trim()) return false
        val computedHash = sha256Hex("${parts[0]}:$password")
        return MessageDigest.isEqual(
            computedHash.toByteArray(Charsets.UTF_8),
            parts[1].toByteArray(Charsets.UTF_8)
        )
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
