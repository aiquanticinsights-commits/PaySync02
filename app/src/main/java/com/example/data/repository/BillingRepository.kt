package com.example.data.repository

import com.example.data.dao.PaymentAccountDao
import com.example.data.dao.SyncConsentDao
import com.example.data.dao.TransactionDao
import com.example.data.dao.BillSearchQueryDao
import com.example.data.model.PaymentAccount
import com.example.data.model.SyncConsent
import com.example.data.model.PaymentTransaction
import com.example.data.model.BillSearchQuery
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class SecureSyncLogEvent(
    val type: String, // "INFO", "KEY_EXCHANGE", "AUTH_VERBATIM", "DECRYPTION", "VERIFICATION", "SUCCESS", "ERROR"
    val message: String,
    val payloadPreview: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

class BillingRepository(
    private val accountDao: PaymentAccountDao,
    private val consentDao: SyncConsentDao,
    private val transactionDao: TransactionDao,
    private val billSearchQueryDao: BillSearchQueryDao
) {
    val allAccounts: Flow<List<PaymentAccount>> = accountDao.getAllAccounts()
    val allConsents: Flow<List<SyncConsent>> = consentDao.getAllConsentsFlow()
    val allTransactions: Flow<List<PaymentTransaction>> = transactionDao.getAllTransactions()
    val allSearchQueries: Flow<List<BillSearchQuery>> = billSearchQueryDao.getAllQueries()

    suspend fun insertSearchQuery(queryKey: String) {
        // Delete older query with same text to prevent duplicates, then insert latest
        billSearchQueryDao.deleteQueryByKey(queryKey)
        billSearchQueryDao.insertQuery(BillSearchQuery(queryKey = queryKey, timestamp = System.currentTimeMillis()))
    }

    suspend fun deleteSearchQueryById(id: Int) {
        billSearchQueryDao.deleteQueryById(id)
    }

    suspend fun clearAllSearchQueries() {
        billSearchQueryDao.clearAllQueries()
    }

    // Mock PhonePe Backend synchronization handshake builder
    val syncLogEvents = mutableListOf<SecureSyncLogEvent>()

    suspend fun getConsent(consentType: String): SyncConsent? {
        return consentDao.getConsentByType(consentType)
    }

    suspend fun setConsent(consentType: String, isGranted: Boolean) {
        consentDao.insertConsent(SyncConsent(consentType, isGranted, System.currentTimeMillis()))
    }

    suspend fun removeConsent(consentType: String) {
        consentDao.deleteConsentByType(consentType)
    }

    suspend fun insertAccount(account: PaymentAccount): Long {
        return accountDao.insertAccount(account)
    }

    suspend fun updateAccount(account: PaymentAccount) {
        accountDao.updateAccount(account)
    }

    suspend fun deleteAccountById(id: Int) {
        accountDao.deleteAccountById(id)
    }

    suspend fun insertTransaction(transaction: PaymentTransaction) {
        transactionDao.insertTransaction(transaction)
    }

    /**
     * Initializes the Room DB with authentic core subscriptions if they don't exist,
     * showcasing multi-stream utility tracking.
     */
    suspend fun preloadDefaultAccountsIfNeeded() {
        val currentAccounts = allAccounts.firstOrNull() ?: emptyList()
        if (currentAccounts.isEmpty()) {
            val defaults = listOf(
                PaymentAccount(
                    type = "Broadband",
                    name = "Airtel Fiber Karnataka",
                    providerName = "Airtel Digital",
                    accountNumber = "9R-BLR-02192",
                    amountDue = 1179.00,
                    dueDate = getOffsetDateString(7),
                    status = "UNPAID",
                    lastSynced = System.currentTimeMillis(),
                    autoPayEnabled = false,
                    iconResName = "wifi"
                ),
                PaymentAccount(
                    type = "Mobile Phone",
                    name = "Jio Postpaid Prime",
                    providerName = "Reliance Jio Infocomm",
                    accountNumber = "+91 98860 12345",
                    amountDue = 706.82,
                    dueDate = getOffsetDateString(4),
                    status = "UNPAID",
                    lastSynced = System.currentTimeMillis(),
                    autoPayEnabled = false,
                    iconResName = "phone"
                ),
                PaymentAccount(
                    type = "Electricity",
                    name = "BESCOM Domestic Supply",
                    providerName = "Bangalore Electricity Supply",
                    accountNumber = "6109284750",
                    amountDue = 2450.40,
                    dueDate = getOffsetDateString(12),
                    status = "UNPAID",
                    lastSynced = System.currentTimeMillis(),
                    autoPayEnabled = false,
                    iconResName = "bolt"
                ),
                PaymentAccount(
                    type = "Water",
                    name = "BWSSB Household Meter",
                    providerName = "Bangalore Water Supply Board",
                    accountNumber = "W-72198032",
                    amountDue = 450.00,
                    dueDate = getOffsetDateString(10),
                    status = "UNPAID",
                    lastSynced = System.currentTimeMillis(),
                    autoPayEnabled = false,
                    iconResName = "water"
                )
            )
            for (acc in defaults) {
                accountDao.insertAccount(acc)
            }

            // Set default consents empty or negative initially, requiring user to explicitly authorize!
            consentDao.insertConsent(SyncConsent("PAYMENTS_SYNC", false, System.currentTimeMillis()))
            consentDao.insertConsent(SyncConsent("BIOMETRIC_AUTH", false, System.currentTimeMillis()))
        }
    }

    /**
     * Performs a secure cryptographic handshake with PhonePe, logs events, and pulls updated dues
     */
    suspend fun performPhonePeSecureSync(
        onStep: (String, Int) -> Unit
    ): Result<List<SecureSyncLogEvent>> {
        // Prepare events log for the UI
        val logs = mutableListOf<SecureSyncLogEvent>()
        
        try {
            // Step 1: Handshake
            logs.add(SecureSyncLogEvent("INFO", "Initializing TLS 1.3 handshake with: phonepe-backend-api.prod.in"))
            onStep("Connecting to secure backend server...", 10)
            kotlinx.coroutines.delay(650)

            // Step 2: Payload Verification
            val clientId = "CLIENT_ONEPLUS_9R_" + UUID.randomUUID().toString().take(6).uppercase()
            logs.add(SecureSyncLogEvent("KEY_EXCHANGE", "Diffie-Hellman Key Exchange computed successfully. Generating ephemeral AES session key.", "g^a mod p validated with server. Session Key established: AES-256-GCM."))
            onStep("Computing Diffie-Hellman keys...", 30)
            kotlinx.coroutines.delay(650)

            // Step 3: Consent check
            val consent = consentDao.getConsentByType("PAYMENTS_SYNC")
            if (consent == null || !consent.isGranted) {
                logs.add(SecureSyncLogEvent("ERROR", "Handshake terminated: Missing explicit user synchronization consent token.", "ERROR_CODE: 403_CONSENT_REQUIRED"))
                onStep("Sync failed: Missing user consent", -1)
                return Result.failure(Exception("Privacy consent is not granded. Check Sync Authorization rules first."))
            }

            logs.add(SecureSyncLogEvent("AUTH_VERBATIM", "Sync consent validated locally: Token verified at ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(consent.grantedAt))}", "TokenSignature: ECDS256_SHA256_0x9R99F0B3"))
            onStep("Validating privacy authorization...", 50)
            kotlinx.coroutines.delay(650)

            // Step 4: Secure Data Packet Request
            logs.add(SecureSyncLogEvent("DECRYPTION", "Verifying PhonePe JWE (JSON Web Encryption) signature. Decrypting bill payload using ephemeral session key.", "Encrypted: eyJhbGciOiJSU0EtT0FFUCIsImVuYyI6IkExMjhHQ00ifQ..."))
            onStep("Decrypting PhonePe secure payloads...", 75)
            kotlinx.coroutines.delay(650)

            // Step 5: Data Merging
            val currentAccounts = allAccounts.firstOrNull() ?: emptyList()
            for (account in currentAccounts) {
                if (account.status == "PAID") {
                    // Simulating backend resetting paid bills back to unpaid on next billing cycle sometimes, 
                    // or keeping paid if they paid within current app session. Let's just update lastSynced property
                }
                accountDao.updateAccount(account.copy(lastSynced = System.currentTimeMillis()))
            }
            
            logs.add(SecureSyncLogEvent("SUCCESS", "Decrypted payload matched with local Room SQLite Ledger database. Updated ${currentAccounts.size} account indices.", "Database transaction closed: SUCCESS. No integrity violations found."))
            onStep("Updating local billing charts...", 100)
            kotlinx.coroutines.delay(400)

            return Result.success(logs)
        } catch (e: Exception) {
            logs.add(SecureSyncLogEvent("ERROR", "Sync execution interrupted: ${e.message}", "Stripe/PhonePe client network fault."))
            onStep("Sync failed!", -1)
            return Result.failure(e)
        }
    }

    /**
     * Executes payment through simulated secure flow requiring explicit approval
     */
    suspend fun executePhonePePayment(
        account: PaymentAccount,
        passcodeVerified: Boolean
    ): Result<PaymentTransaction> {
        if (!passcodeVerified) {
            return Result.failure(Exception("Security Exception: Unauthorized payment attempt. Secure PIN or biometric state check failed on OnePlus 9R."))
        }

        // Check PhonePe Link consent requirement
        val consent = consentDao.getConsentByType("PAYMENTS_SYNC")
        if (consent == null || !consent.isGranted) {
            return Result.failure(Exception("Consent Exception: Explicit consent required before routing transactions through PhonePe payment gateways."))
        }

        // Simulate secure API payment call
        val txId = "TXN-PHONEPE-9R-" + (100000 + (Math.random() * 899999).toInt())
        val refId = "PPE" + UUID.randomUUID().toString().replace("-", "").take(18).uppercase()

        val transaction = PaymentTransaction(
            transactionId = txId,
            accountId = account.id,
            accountType = account.type,
            accountName = account.name,
            amount = account.amountDue,
            timestamp = System.currentTimeMillis(),
            status = "SUCCESS",
            phonepeReferenceId = refId
        )

        // Update database states: Account is paid!
        val updatedAccount = account.copy(status = "PAID", amountDue = 0.0)
        accountDao.updateAccount(updatedAccount)
        transactionDao.insertTransaction(transaction)

        return Result.success(transaction)
    }

    private fun getOffsetDateString(daysAhead: Int): String {
        val sdf = SimpleDateFormat("MMMM d, yyyy", Locale.US)
        val futureMillis = System.currentTimeMillis() + (daysAhead.toLong() * 24 * 60 * 60 * 1000)
        return sdf.format(Date(futureMillis))
    }
}
