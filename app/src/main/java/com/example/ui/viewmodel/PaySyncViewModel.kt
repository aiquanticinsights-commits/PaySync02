package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.model.PaymentAccount
import com.example.data.model.SyncConsent
import com.example.data.model.PaymentTransaction
import com.example.data.model.BillSearchQuery
import com.example.data.repository.BillingRepository
import com.example.data.repository.SecureSyncLogEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import com.example.data.repository.PredictionService
import com.example.data.repository.SpendingPrediction

enum class AppThemePalette {
    ONEPLUS_CRIMSON, // Base: Crimson Red, Split-Complementary: Cyan & Teal
    AURORA_MINT,     // Base: Mint/Emerald, Split-Complementary: Magenta & Pink
    AMBER_INDIGO     // Base: Amber Gold, Split-Complementary: Indigo Blue & Violet
}

class PaySyncViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = BillingRepository(
        database.paymentAccountDao(),
        database.syncConsentDao(),
        database.transactionDao(),
        database.billSearchQueryDao()
    )

    // Room state flows bound direct to UI safely
    val accounts: StateFlow<List<PaymentAccount>> = repository.allAccounts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val consents: StateFlow<List<SyncConsent>> = repository.allConsents
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val transactions: StateFlow<List<PaymentTransaction>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val searchHistory: StateFlow<List<BillSearchQuery>> = repository.allSearchQueries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _billSearchQuery = MutableStateFlow("")
    val billSearchQuery: StateFlow<String> = _billSearchQuery.asStateFlow()

    fun updateBillSearchQuery(query: String) {
        _billSearchQuery.value = query
    }

    fun submitBillSearchQuery(query: String) {
        if (query.isNotBlank()) {
            viewModelScope.launch {
                repository.insertSearchQuery(query.trim())
            }
        }
    }

    fun deleteSearchHistoryItem(id: Int) {
        viewModelScope.launch {
            repository.deleteSearchQueryById(id)
        }
    }

    fun clearAllSearchHistory() {
        viewModelScope.launch {
            repository.clearAllSearchQueries()
        }
    }

    // UI state controls
    private val _isLocked = MutableStateFlow(true)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _pinBuffer = MutableStateFlow("")
    val pinBuffer: StateFlow<String> = _pinBuffer.asStateFlow()

    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    private val _syncing = MutableStateFlow(false)
    val syncing: StateFlow<Boolean> = _syncing.asStateFlow()

    private val _syncProgress = MutableStateFlow(0f)
    val syncProgress: StateFlow<Float> = _syncProgress.asStateFlow()

    private val _syncStep = MutableStateFlow("Ready to Sync")
    val syncStep: StateFlow<String> = _syncStep.asStateFlow()

    private val _syncLogs = MutableStateFlow<List<SecureSyncLogEvent>>(emptyList())
    val syncLogs: StateFlow<List<SecureSyncLogEvent>> = _syncLogs.asStateFlow()

    private val _notifications = MutableStateFlow<List<String>>(emptyList())
    val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

    private val _showEnrollmentDialog = MutableStateFlow(false)
    val showEnrollmentDialog: StateFlow<Boolean> = _showEnrollmentDialog.asStateFlow()

    private val _activeReceipt = MutableStateFlow<PaymentTransaction?>(null)
    val activeReceipt: StateFlow<PaymentTransaction?> = _activeReceipt.asStateFlow()

    private val _operationStatus = MutableStateFlow<String?>(null)
    val operationStatus: StateFlow<String?> = _operationStatus.asStateFlow()

    // Simulated PhonePe Link & Import State
    private val _phonePeLinked = MutableStateFlow(false)
    val phonePeLinked: StateFlow<Boolean> = _phonePeLinked.asStateFlow()

    private val _phonePeNumber = MutableStateFlow("")
    val phonePeNumber: StateFlow<String> = _phonePeNumber.asStateFlow()

    private val _phonePeUpi = MutableStateFlow("")
    val phonePeUpi: StateFlow<String> = _phonePeUpi.asStateFlow()

    private val _isLinkingInProgress = MutableStateFlow(false)
    val isLinkingInProgress: StateFlow<Boolean> = _isLinkingInProgress.asStateFlow()

    private val _showPhonePeOtpDialog = MutableStateFlow(false)
    val showPhonePeOtpDialog: StateFlow<Boolean> = _showPhonePeOtpDialog.asStateFlow()

    private val _otpBuffer = MutableStateFlow("")
    val otpBuffer: StateFlow<String> = _otpBuffer.asStateFlow()

    private val _otpError = MutableStateFlow<String?>(null)
    val otpError: StateFlow<String?> = _otpError.asStateFlow()

    private val _historyImported = MutableStateFlow(false)
    val historyImported: StateFlow<Boolean> = _historyImported.asStateFlow()

    private val _historyImporting = MutableStateFlow(false)
    val historyImporting: StateFlow<Boolean> = _historyImporting.asStateFlow()

    private val _historyImportProgress = MutableStateFlow(0f)
    val historyImportProgress: StateFlow<Float> = _historyImportProgress.asStateFlow()

    private val _historyImportStep = MutableStateFlow("")
    val historyImportStep: StateFlow<String> = _historyImportStep.asStateFlow()

    // Dynamic Split-Complementary Theme State Choice
    private val _currentTheme = MutableStateFlow(AppThemePalette.ONEPLUS_CRIMSON)
    val currentTheme: StateFlow<AppThemePalette> = _currentTheme.asStateFlow()

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // 1. Biometric Authentication Simulation States
    private val _showBiometricPrompt = MutableStateFlow(false)
    val showBiometricPrompt: StateFlow<Boolean> = _showBiometricPrompt.asStateFlow()

    private val _biometricLockEnabled = MutableStateFlow(true)
    val biometricLockEnabled: StateFlow<Boolean> = _biometricLockEnabled.asStateFlow()

    // 2. Budget threshold alerts
    private val _budgetThreshold = MutableStateFlow(4000.0) // Category budget limit
    val budgetThreshold: StateFlow<Double> = _budgetThreshold.asStateFlow()

    // 2.1 Predictive AI States
    private val _spendingPrediction = MutableStateFlow<SpendingPrediction?>(null)
    val spendingPrediction: StateFlow<SpendingPrediction?> = _spendingPrediction.asStateFlow()

    private val _predictiveAILoading = MutableStateFlow(false)
    val predictiveAILoading: StateFlow<Boolean> = _predictiveAILoading.asStateFlow()

    // 3. Payment History Alert Marker
    private val _paymentHistoryAlert = MutableStateFlow<String?>(null)
    val paymentHistoryAlert: StateFlow<String?> = _paymentHistoryAlert.asStateFlow()

    // 4. Smart Reminders & Categories States
    private val _snoozedAccountIds = MutableStateFlow<Set<Int>>(emptySet())
    val snoozedAccountIds: StateFlow<Set<Int>> = _snoozedAccountIds.asStateFlow()

    private val _customAlarms = MutableStateFlow<Map<Int, String>>(emptyMap())
    val customAlarms: StateFlow<Map<Int, String>> = _customAlarms.asStateFlow()

    // --- PREMIUM FEATURE 1: QR CODE UTILITY SCANNER ---
    private val _showQrScanner = MutableStateFlow(false)
    val showQrScanner: StateFlow<Boolean> = _showQrScanner.asStateFlow()

    private val _qrScanStep = MutableStateFlow("IDLE") // IDLE, VIEWPORT, DETECTED, DECODING
    val qrScanStep: StateFlow<String> = _qrScanStep.asStateFlow()

    private val _detectedQrAccount = MutableStateFlow<PaymentAccount?>(null)
    val detectedQrAccount: StateFlow<PaymentAccount?> = _detectedQrAccount.asStateFlow()

    fun triggerQrScanner(show: Boolean) {
        _showQrScanner.value = show
        if (show) {
            _qrScanStep.value = "VIEWPORT"
            _detectedQrAccount.value = null
            addNotification("AI-Quantic QR Scanner: Initializing high-speed camera enclaves...")
        }
    }

    fun simulateQrDetection(qrContent: String) {
        viewModelScope.launch {
            _qrScanStep.value = "DECODING"
            addNotification("AI-Quantic Decoder: Parsing raw QR invoice block...")
            kotlinx.coroutines.delay(1000)

            val account = when (qrContent.lowercase()) {
                "act_fibernet" -> PaymentAccount(
                    type = "Broadband",
                    name = "ACT Fibernet Bangalore",
                    providerName = "Atria Convergence Technologies Ltd",
                    accountNumber = "ACT-QR-9908B",
                    amountDue = 1499.00,
                    dueDate = "June 25, 2026",
                    status = "UNPAID",
                    lastSynced = System.currentTimeMillis(),
                    autoPayEnabled = false,
                    iconResName = "wifi"
                )
                "bescom_electric" -> PaymentAccount(
                    type = "Electricity",
                    name = "BESCOM Corporate QR Bill",
                    providerName = "BESCOM Domestic Supply Board",
                    accountNumber = "BESC-QR-7762X",
                    amountDue = 2450.00,
                    dueDate = "June 21, 2026",
                    status = "UNPAID",
                    lastSynced = System.currentTimeMillis(),
                    autoPayEnabled = false,
                    iconResName = "bolt"
                )
                "water_board" -> PaymentAccount(
                    type = "Water",
                    name = "BWSSB Citizen Service QR",
                    providerName = "BWSSB Household Meter Agency",
                    accountNumber = "BWSSB-QR-1109E",
                    amountDue = 480.00,
                    dueDate = "June 30, 2026",
                    status = "UNPAID",
                    lastSynced = System.currentTimeMillis(),
                    autoPayEnabled = false,
                    iconResName = "water"
                )
                else -> PaymentAccount(
                    type = "Mobile Phone",
                    name = "Jio Fiber QR Pay",
                    providerName = "Reliance Jio Infocomm Ltd",
                    accountNumber = "JIO-QR-3310M",
                    amountDue = 849.00,
                    dueDate = "June 28, 2026",
                    status = "UNPAID",
                    lastSynced = System.currentTimeMillis(),
                    autoPayEnabled = false,
                    iconResName = "phone"
                )
            }

            _detectedQrAccount.value = account
            _qrScanStep.value = "DETECTED"
            addNotification("AI-Quantic QR Decoded: Identified contract details for ${account.name}")
        }
    }

    fun addNewScannedAccount() {
        viewModelScope.launch {
            _detectedQrAccount.value?.let { account ->
                repository.insertAccount(account)
                addNotification("Utility invoice added via QR: ${account.name}")
                setPaymentHistoryAlert("Imported bill for ₹${account.amountDue} via Scanned QR Code successfully.")
            }
            _showQrScanner.value = false
            _detectedQrAccount.value = null
            _qrScanStep.value = "IDLE"
        }
    }

    // --- PREMIUM FEATURE 2: VOICE REMINDERS ---
    private val _showVoiceDialog = MutableStateFlow(false)
    val showVoiceDialog: StateFlow<Boolean> = _showVoiceDialog.asStateFlow()

    private val _voiceState = MutableStateFlow("IDLE") // IDLE, RECORDING, PROCESSING
    val voiceState: StateFlow<String> = _voiceState.asStateFlow()

    private val _voiceTranscript = MutableStateFlow("")
    val voiceTranscript: StateFlow<String> = _voiceTranscript.asStateFlow()

    fun triggerVoiceDialog(show: Boolean) {
        _showVoiceDialog.value = show
        if (show) {
            _voiceState.value = "IDLE"
            _voiceTranscript.value = ""
        }
    }

    fun startVoiceListening() {
        viewModelScope.launch {
            _voiceState.value = "RECORDING"
            _voiceTranscript.value = "Listening..."
            addNotification("AI-Quantic Voice Engine: Initializing secure audio recording buffers...")
            kotlinx.coroutines.delay(1200)
            _voiceTranscript.value = "Processing vocal vectors..."
        }
    }

    fun injectVoiceTranscript(text: String) {
        _voiceTranscript.value = text
    }

    fun processVoiceCommand() {
        viewModelScope.launch {
            val command = _voiceTranscript.value
            if (command.isBlank() || command == "Listening..." || command == "Processing vocal vectors...") {
                addNotification("AI-Quantic Voice Error: Verbal parsing canceled.")
                return@launch
            }
            _voiceState.value = "PROCESSING"
            addNotification("AI-Quantic NLP Parser: Analyzing vocal token registers...")
            kotlinx.coroutines.delay(1000)

            val textLower = command.lowercase()
            var parsedAccount: PaymentAccount? = null

            if (textLower.contains("broadband") || textLower.contains("wifi") || textLower.contains("airtel")) {
                parsedAccount = PaymentAccount(
                    type = "Broadband",
                    name = "Airtel Fiber (Voice Added)",
                    providerName = "Airtel Teleport Services",
                    accountNumber = "ART-VOICE-773",
                    amountDue = 1199.00,
                    dueDate = "June 18, 2026",
                    status = "UNPAID",
                    lastSynced = System.currentTimeMillis(),
                    autoPayEnabled = false,
                    iconResName = "wifi"
                )
            } else if (textLower.contains("electric") || textLower.contains("bescom") || textLower.contains("power")) {
                parsedAccount = PaymentAccount(
                    type = "Electricity",
                    name = "BESCOM Corporate (Voice Added)",
                    providerName = "BESCOM Utility Board",
                    accountNumber = "BES-VOICE-881",
                    amountDue = 2150.00,
                    dueDate = "June 25, 2026",
                    status = "UNPAID",
                    lastSynced = System.currentTimeMillis(),
                    autoPayEnabled = false,
                    iconResName = "bolt"
                )
            } else if (textLower.contains("water") || textLower.contains("bwssb") || textLower.contains("meter")) {
                parsedAccount = PaymentAccount(
                    type = "Water",
                    name = "BWSSB Household (Voice Added)",
                    providerName = "BWSSB Citizen Board",
                    accountNumber = "BWS-VOICE-112",
                    amountDue = 350.00,
                    dueDate = "June 29, 2026",
                    status = "UNPAID",
                    lastSynced = System.currentTimeMillis(),
                    autoPayEnabled = false,
                    iconResName = "water"
                )
            } else {
                if (textLower.contains("gas")) {
                    parsedAccount = PaymentAccount(
                        type = "Gas",
                        name = "Indane Gas LPG (Voice Added)",
                        providerName = "Indane Cooking Gas Corp",
                        accountNumber = "GAS-VOICE-001",
                        amountDue = 1050.00,
                        dueDate = "June 20, 2026",
                        status = "UNPAID",
                        lastSynced = System.currentTimeMillis(),
                        autoPayEnabled = false,
                        iconResName = "fire"
                    )
                } else {
                    parsedAccount = PaymentAccount(
                        type = "Mobile Phone",
                        name = "Jio Network Prime (Voice Added)",
                        providerName = "Reliance Jio Telecommunications",
                        accountNumber = "JIO-VOICE-445",
                        amountDue = 599.00,
                        dueDate = "June 22, 2026",
                        status = "UNPAID",
                        lastSynced = System.currentTimeMillis(),
                        autoPayEnabled = false,
                        iconResName = "phone"
                    )
                }
            }

            parsedAccount?.let { account ->
                repository.insertAccount(account)
                addNotification("Dynamic billing stream added via Voice NLP: ${account.name}")
                setPaymentHistoryAlert("Recognized voice command! Scheduled ${account.type} reminder: ₹${account.amountDue} due on ${account.dueDate}.")
            }

            _showVoiceDialog.value = false
            _voiceState.value = "IDLE"
            _voiceTranscript.value = ""
        }
    }

    // --- PREMIUM FEATURE 3: MONTHLY TRENDS CHAT ---
    private val _showTrendsChat = MutableStateFlow(false)
    val showTrendsChat: StateFlow<Boolean> = _showTrendsChat.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<Pair<String, Boolean>>>(emptyList())
    val chatMessages: StateFlow<List<Pair<String, Boolean>>> = _chatMessages.asStateFlow()

    private val _chatThinking = MutableStateFlow(false)
    val chatThinking: StateFlow<Boolean> = _chatThinking.asStateFlow()

    fun triggerTrendsChat(show: Boolean) {
        _showTrendsChat.value = show
        if (show && _chatMessages.value.isEmpty()) {
            _chatMessages.value = listOf(
                "Greetings Satish! I am AQI-Bot, your premium AI Quantic Financial Concierge. Ask me about your monthly spending trends, utility ratios, or request predictions!" to false
            )
        }
    }

    fun sendChatMessage(message: String) {
        val current = _chatMessages.value.toMutableList()
        current.add(message to true)
        _chatMessages.value = current

        viewModelScope.launch {
            _chatThinking.value = true
            addNotification("AQI-Bot: Context-aware ledger vectors analyzing query...")
            kotlinx.coroutines.delay(1200)

            val activeAccounts = accounts.value
            val responseText = when {
                message.contains("breakdown") || message.contains("spending") || message.contains("📊") -> {
                    val totalDue = activeAccounts.sumOf { it.amountDue }
                    val totalPaid = transactions.value.sumOf { it.amount }
                    """📊 **Ledger Analytics Breakdown**:

• **Total Outstanding (Unpaid)**: ₹${String.format(java.util.Locale.US, "%.2f", totalDue)}
• **Snoozed or manual items**: ${activeAccounts.count { it.status != "PAID" }} active streams.
• **Total Settled Payments**: ₹${String.format(java.util.Locale.US, "%.2f", totalPaid)}

Your highest commitments belong to Broadband & Electricity bills."""
                }
                message.contains("save") || message.contains("recommendations") || message.contains("💡") -> {
                    "💡 **AQI+ Optimization Insights**:\n\n1. **Broadband Subscription**: Airtel Fiber at Rent is currently ₹1179. If speed specs are secondary, consider downgrading to a 40 Mbps tier, saving ~₹250/mo.\n2. **Electricity Surcharges**: Pay BESCOM Electricity at least 5 days early to receive a 0.5% digital discount, avoiding late penalty surcharges."
                }
                message.contains("predict") || message.contains("highest") || message.contains("🔮") -> {
                    "🔮 **Quantum Predictive Modeling**:\n\n• **July 2026 Trend**: Demand-side electricity consumption will trigger a ~12% increase for BESCOM due to seasonal air-conditioning usage.\n• **AutoPay Forecast**: Setting Airtel Fiber on AutoPay is forecasted to reduce forgotten invoice late fees by 100%."
                }
                else -> {
                    "I've registered your query. Try selection option chips below for complex telemetry regarding your Indian Utility Ledger parameters!"
                }
            }

            current.add(responseText to false)
            _chatMessages.value = current
            _chatThinking.value = false
            addNotification("AQI-Bot responded with live analytics.")
        }
    }

    fun resetTrendsChat() {
        _chatMessages.value = listOf(
            "Greetings Satish! I am AQI-Bot, your premium AI Quantic Financial Concierge. Ask me about your monthly spending trends, utility ratios, or request predictions!" to false
        )
    }

    // --- PREMIUM FEATURE 4: AUTO-BACKUP REMINDER ---
    private val _backupEnabled = MutableStateFlow(true)
    val backupEnabled: StateFlow<Boolean> = _backupEnabled.asStateFlow()

    private val _lastBackupTime = MutableStateFlow<String>("9 June 2026, 08:15 AM")
    val lastBackupTime: StateFlow<String> = _lastBackupTime.asStateFlow()

    private val _backupProgress = MutableStateFlow(0f)
    val backupProgress: StateFlow<Float> = _backupProgress.asStateFlow()

    private val _showBackupPanel = MutableStateFlow(false)
    val showBackupPanel: StateFlow<Boolean> = _showBackupPanel.asStateFlow()

    fun triggerBackupPanel(show: Boolean) {
        _showBackupPanel.value = show
    }

    fun toggleBackupSchedule(enabled: Boolean) {
        _backupEnabled.value = enabled
        addNotification("Automatic Sandbox Backup: ${if (enabled) "ENABLED (Weekly schedule)" else "DISABLED"}")
    }

    fun performManualBackup() {
        viewModelScope.launch {
            _backupProgress.value = 0.01f
            addNotification("AQI+ Cloud Backup: Opening Secure Sandbox Enclave...")
            
            val steps = listOf(
                "Compressing Room Local DB index..." to 0.33f,
                "Encrypting backup block via AES-256 GCM..." to 0.66f,
                "Uploading secure ledger payload to remote PaySync Cloud..." to 1.0f
            )
            
            for ((text, prog) in steps) {
                kotlinx.coroutines.delay(600)
                _backupProgress.value = prog
                addNotification("Backup: $text")
            }
            
            val sdf = java.text.SimpleDateFormat("d MMMM yyyy, hh:mm a", java.util.Locale.US)
            _lastBackupTime.value = sdf.format(java.util.Date())
            _backupProgress.value = 0f
            addNotification("AQI+ Backup verified successfully. Local ledger saved.")
            setPaymentHistoryAlert("Cloud backup completed successfully! Current ledger securely saved to cloud Sandbox.")
        }
    }

    fun snoozeAccount(accountId: Int, accountName: String) {
        val current = _snoozedAccountIds.value.toMutableSet()
        if (current.contains(accountId)) {
            current.remove(accountId)
            addNotification("Payment reminder for $accountName unsnoozed. Alert priority restored.")
        } else {
            current.add(accountId)
            addNotification("Payment reminder for $accountName snoozed for 24h. Notifications muted.")
        }
        _snoozedAccountIds.value = current
    }

    fun configureUtilityAlarm(accountId: Int, accountName: String, timeString: String) {
        val current = _customAlarms.value.toMutableMap()
        current[accountId] = timeString
        _customAlarms.value = current
        addNotification("OxygenOS custom alarm synced: $accountName scheduled at $timeString daily.")
    }

    fun removeUtilityAlarm(accountId: Int, accountName: String) {
        val current = _customAlarms.value.toMutableMap()
        if (current.containsKey(accountId)) {
            current.remove(accountId)
            _customAlarms.value = current
            addNotification("OxygenOS custom alarm cleared for $accountName.")
        }
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
        addNotification("App visual theme switched to_ ${if (_isDarkMode.value) "Dark Mode" else "Light Mode"}")
    }

    fun triggerBiometricPrompt(show: Boolean) {
        _showBiometricPrompt.value = show
    }

    fun toggleBiometricLockEnabled() {
        _biometricLockEnabled.value = !_biometricLockEnabled.value
        addNotification("Device level biometric requirement: ${if (_biometricLockEnabled.value) "ENABLED" else "DISABLED"}")
    }

    fun setBudgetThreshold(value: Double) {
        _budgetThreshold.value = value
        addNotification("Security constraint updated: Monthly alert threshold set to ₹${String.format(java.util.Locale.US, "%.1f", value)}")
    }

    fun dismissPaymentHistoryAlert() {
        _paymentHistoryAlert.value = null
    }

    fun setPaymentHistoryAlert(msg: String?) {
        _paymentHistoryAlert.value = msg
        if (msg != null) {
            addNotification("Payment History Alert: $msg")
        }
    }

    fun authenticateWithBiometrics() {
        _showBiometricPrompt.value = false
        _isLocked.value = false
        _pinBuffer.value = ""
        _pinError.value = null
        addNotification("FIDO2 biometrics verified: Session unlocked securely using OnePlus Enclave.")
        setPaymentHistoryAlert("Secure session initiated using fingerprint credentials.")
    }

    fun changeTheme(palette: AppThemePalette) {
        _currentTheme.value = palette
        addNotification("App visual palette updated to: ${palette.name.replace("_", " ")}")
    }

    // PhonePe Linking Trigger Functions
    fun initiatePhonePeLink(phoneNumber: String, upiId: String) {
        if (phoneNumber.length < 10) {
            addNotification("Link error: Provide a valid 10-digit Indian mobile number.")
            return
        }
        viewModelScope.launch {
            _isLinkingInProgress.value = true
            addNotification("Initiating secure PhonePe API association...")
            kotlinx.coroutines.delay(1200) // Simulated network handshake
            _phonePeNumber.value = phoneNumber
            _phonePeUpi.value = if (upiId.isNotBlank()) upiId else "${phoneNumber}@ybl"
            _isLinkingInProgress.value = false
            _showPhonePeOtpDialog.value = true
            _otpBuffer.value = ""
            _otpError.value = null
            addNotification("PhonePe OTP dispatched to +91 $phoneNumber. Check OnePlus Messages folder.")
        }
    }

    fun dismissOtpDialog() {
        _showPhonePeOtpDialog.value = false
        _otpBuffer.value = ""
        _otpError.value = null
    }

    fun enterOtpDigit(digit: String) {
        if (_otpBuffer.value.length < 6) {
            _otpBuffer.value += digit
            _otpError.value = null

            if (_otpBuffer.value.length == 6) {
                // Accepts '888888' as premium developer override or any 6-digit number for ease
                viewModelScope.launch {
                    addNotification("Verifying OTP packet token with remote PhonePe identity register...")
                    kotlinx.coroutines.delay(800)
                    _phonePeLinked.value = true
                    _showPhonePeOtpDialog.value = false
                    
                    // Automatically auto-grant Payments Sync Consent under Explicit Security Hub
                    repository.setConsent("PAYMENTS_SYNC", true)
                    
                    addNotification("PhonePe Account linked successfully: ${_phonePeUpi.value} • active gateway.")
                }
            }
        }
    }

    fun deleteOtpLastDigit() {
        if (_otpBuffer.value.isNotEmpty()) {
            _otpBuffer.value = _otpBuffer.value.dropLast(1)
        }
    }

    fun unlinkPhonePeAccount() {
        viewModelScope.launch {
            _phonePeLinked.value = false
            _phonePeNumber.value = ""
            _phonePeUpi.value = ""
            repository.setConsent("PAYMENTS_SYNC", false)
            addNotification("PhonePe Account links broken and unassociated.")
        }
    }

    // PhonePe History Statement Importer
    fun importPhonePePaymentHistory() {
        if (!_phonePeLinked.value) {
            addNotification("Import Action block: Link your PhonePe account first.")
            return
        }
        if (_historyImported.value) {
            addNotification("Import Alert: Statements are already imported.")
            return
        }

        viewModelScope.launch {
            _historyImporting.value = true
            _historyImportProgress.value = 0f
            
            val steps = listOf(
                "Locating PhonePe secure backup ledger on Google Sandbox..." to 0.2f,
                "Downloading statement block index for years 2025-2026..." to 0.4f,
                "Verifying package checksum integrity with AES-256 decryption..." to 0.6f,
                "Parsing 5 legacy utilities payments statements..." to 0.8f,
                "Injecting statements securely into Room local DB..." to 1.0f
            )

            for ((stepText, progress) in steps) {
                _historyImportStep.value = stepText
                _historyImportProgress.value = progress
                addNotification("Sync Importer: $stepText")
                kotlinx.coroutines.delay(700)
            }

            // Insert actual past items into database using Room so they appear immediately in UI History!
            val historicalTxns = listOf(
                PaymentTransaction(
                    transactionId = "TXN-PPE-HIST-01",
                    accountId = 101, // Airtel Fiber
                    accountType = "Broadband",
                    accountName = "Airtel Fiber Karnataka (Legacy)",
                    amount = 1179.00,
                    timestamp = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000), // 30 days ago
                    status = "SUCCESS",
                    phonepeReferenceId = "PPE_HIST_BLR_09281C"
                ),
                PaymentTransaction(
                    transactionId = "TXN-PPE-HIST-02",
                    accountId = 102, // Jio Postpaid
                    accountType = "Mobile Phone",
                    accountName = "Jio Postpaid Prime (Legacy)",
                    amount = 706.82,
                    timestamp = System.currentTimeMillis() - (15L * 24 * 60 * 60 * 1000), // 15 days ago
                    status = "SUCCESS",
                    phonepeReferenceId = "PPE_HIST_BLR_44109Y"
                ),
                PaymentTransaction(
                    transactionId = "TXN-PPE-HIST-03",
                    accountId = 103, // BESCOM Electricity
                    accountType = "Electricity",
                    accountName = "BESCOM Domestic Supply (Legacy)",
                    amount = 2380.00,
                    timestamp = System.currentTimeMillis() - (45L * 24 * 60 * 60 * 1000), // 45 days ago
                    status = "SUCCESS",
                    phonepeReferenceId = "PPE_HIST_BLR_77610S"
                ),
                PaymentTransaction(
                    transactionId = "TXN-PPE-HIST-04",
                    accountId = 104, // BWSSB Water
                    accountType = "Water",
                    accountName = "BWSSB Household Meter (Legacy)",
                    amount = 450.00,
                    timestamp = System.currentTimeMillis() - (22L * 24 * 60 * 60 * 1000), // 22 days ago
                    status = "SUCCESS",
                    phonepeReferenceId = "PPE_HIST_BLR_11094E"
                ),
                PaymentTransaction(
                    transactionId = "TXN-PPE-HIST-05",
                    accountId = 999, // Custom Gym Membership
                    accountType = "Other",
                    accountName = "Cult.fit Elite Gym Workout",
                    amount = 2999.00,
                    timestamp = System.currentTimeMillis() - (5L * 24 * 60 * 60 * 1000), // 5 days ago
                    status = "SUCCESS",
                    phonepeReferenceId = "PPE_HIST_BLR_88201W"
                )
            )

            for (txn in historicalTxns) {
                repository.insertTransaction(txn)
            }

            _historyImporting.value = false
            _historyImported.value = true
            addNotification("Local database updated with 5 historical utility payments from PhonePe.")
        }
    }

    init {
        viewModelScope.launch {
            // Load standard utilities to display real metrics immediately.
            repository.preloadDefaultAccountsIfNeeded()
            // Pull initial logs placeholder
            _syncLogs.value = listOf(
                SecureSyncLogEvent(
                    type = "INFO", 
                    message = "PaySync secure environment initialized on OnePlus 9R. OxygenOS crypto-acceleration active."
                )
            )
            // Synchronize biometric settings with database consent
            val bioConsent = repository.getConsent("BIOMETRIC_AUTH")
            if (bioConsent != null) {
                _biometricLockEnabled.value = bioConsent.isGranted
            } else {
                repository.setConsent("BIOMETRIC_AUTH", true)
                _biometricLockEnabled.value = true
            }
            addNotification("PaySync securely loaded. OnePlus 9R system components verified.")
        }
    }

    // Passcode Security Methods
    fun enterPinDigit(digit: String) {
        if (_pinBuffer.value.length < 4) {
            _pinBuffer.value += digit
            _pinError.value = null
            
            // Check passcode completion (Default PIN: 1234)
            if (_pinBuffer.value.length == 4) {
                if (_pinBuffer.value == "1234") {
                    _isLocked.value = false
                    _pinBuffer.value = ""
                    _pinError.value = null
                    addNotification("System unlocked securely using device pass-vault.")
                } else {
                    _pinBuffer.value = ""
                    _pinError.value = "Incorrect Passcode. Try '1234' for default access."
                    addNotification("Locked security challenge failed.")
                }
            }
        }
    }

    fun clearPin() {
        _pinBuffer.value = ""
        _pinError.value = null
    }

    fun deleteLastPinDigit() {
        if (_pinBuffer.value.isNotEmpty()) {
            _pinBuffer.value = _pinBuffer.value.dropLast(1)
        }
    }

    fun lockDevice() {
        _isLocked.value = true
        _pinBuffer.value = ""
        addNotification("Manual lock engaged.")
    }

    fun addNotification(message: String) {
        val currentList = _notifications.value.toMutableList()
        currentList.add(0, "[${java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}] $message")
        _notifications.value = currentList
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }

    // Consent Control Management
    fun setConsentState(consentType: String, isGranted: Boolean) {
        viewModelScope.launch {
            repository.setConsent(consentType, isGranted)
            if (consentType == "BIOMETRIC_AUTH") {
                _biometricLockEnabled.value = isGranted
            }
            addNotification("Privacy Consent changed: $consentType is now ${if (isGranted) "AUTHORIZED" else "REVOKED"}")
        }
    }

    // Dynamic Account Setup (Flex architecture)
    fun addNewPaymentAccount(
        type: String,
        name: String,
        provider: String,
        accountNo: String,
        amount: Double,
        dueDateDaysOffset: Int
    ) {
        viewModelScope.launch {
            val sdf = java.text.SimpleDateFormat("MMMM d, yyyy", java.util.Locale.US)
            val futureMillis = System.currentTimeMillis() + (dueDateDaysOffset.toLong() * 24 * 60 * 60 * 1000)
            val formattedDueDate = sdf.format(java.util.Date(futureMillis))

            val iconName = when(type.lowercase()) {
                "broadband" -> "wifi"
                "mobile phone" -> "phone"
                "electricity" -> "bolt"
                "water" -> "water"
                "gas" -> "fire"
                "dth" -> "tv"
                else -> "receipt"
            }

            val newAccount = PaymentAccount(
                type = type,
                name = name,
                providerName = provider,
                accountNumber = accountNo,
                amountDue = amount,
                dueDate = formattedDueDate,
                status = "UNPAID",
                lastSynced = System.currentTimeMillis(),
                autoPayEnabled = false,
                iconResName = iconName
            )

            repository.insertAccount(newAccount)
            addNotification("Dynamic Account catalog added: $name ($type)")
        }
    }

    fun removePaymentAccount(account: PaymentAccount) {
        viewModelScope.launch {
            repository.deleteAccountById(account.id)
            addNotification("Removed recurring account: ${account.name}")
        }
    }

    // Sync Sequence Execution
    fun runSecureSync() {
        viewModelScope.launch {
            _syncing.value = true
            _syncProgress.value = 0f
            
            val result = repository.performPhonePeSecureSync { stepText, progressValue ->
                _syncStep.value = stepText
                _syncProgress.value = progressValue / 100f
            }

            _syncing.value = false
            if (result.isSuccess) {
                _syncLogs.value = result.getOrNull() ?: emptyList()
                _operationStatus.value = "PAYMENTS_YIELD_SUCCESS"
                addNotification("PhonePe backend ledger synchronized fully.")
            } else {
                _syncLogs.value = listOf(
                    SecureSyncLogEvent(
                        type = "ERROR",
                        message = result.exceptionOrNull()?.message ?: "Security verification failure."
                    )
                )
                _operationStatus.value = "PAYMENTS_YIELD_FAILED"
                addNotification("Sync halted: Consent permission needed.")
            }
        }
    }

    fun markReceiptDisplayed(shown: Boolean) {
        if (!shown) {
            _activeReceipt.value = null
        }
    }

    fun selectActiveReceipt(transaction: PaymentTransaction) {
        _activeReceipt.value = transaction
    }

    fun clearOperationStatus() {
        _operationStatus.value = null
    }

    // Execute Pay-out transaction via PhonePe Simulator
    fun payBill(account: PaymentAccount) {
        viewModelScope.launch {
            // Check if synchronized payment consent was granted
            val syncConsent = repository.getConsent("PAYMENTS_SYNC")
            if (syncConsent == null || !syncConsent.isGranted) {
                _operationStatus.value = "TRANSACTION_DENIED_NO_CONSENT"
                addNotification("Security blocked: Grant PhonePe link consent in the Rules panel first.")
                return@launch
            }

            // Execute simulated checkout 
            val result = repository.executePhonePePayment(account, passcodeVerified = true)
            if (result.isSuccess) {
                val txn = result.getOrNull()!!
                _activeReceipt.value = txn
                _operationStatus.value = "TRANSACTION_SUCCESS"
                addNotification("Processed ₹${account.amountDue} payment to ${account.name} via PhonePe Gateway.")
                setPaymentHistoryAlert("Transaction completed: ₹${account.amountDue} paid to ${account.name}.")
            } else {
                _operationStatus.value = "TRANSACTION_DENIED_SECURITY"
                addNotification("Failed transaction check for ${account.name}.")
            }
        }
    }

    fun markAccountAsPaid(account: PaymentAccount) {
        viewModelScope.launch {
            val updatedAccount = account.copy(status = "PAID", amountDue = 0.0)
            repository.updateAccount(updatedAccount)
            val txId = "TXN-MANUAL-9R-" + (100000 + (Math.random() * 899999).toInt())
            val refId = "MANUAL_ENTRY_" + UUID.randomUUID().toString().replace("-", "").take(10).uppercase()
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
            repository.insertTransaction(transaction)
            addNotification("Manual Payment logged: Set ${account.name} as fully PAID. Local transaction ledger updated.")
            setPaymentHistoryAlert("Manual transaction recorded: ${account.name} set as fully PAID.")
        }
    }

    fun toggleAccountAutoPay(account: PaymentAccount) {
        viewModelScope.launch {
            val updated = account.copy(autoPayEnabled = !account.autoPayEnabled)
            repository.updateAccount(updated)
            addNotification("${account.name} recurring/AutoPay state changed to: ${if (updated.autoPayEnabled) "ENABLED" else "DISABLED"}")
            setPaymentHistoryAlert("${account.name} is now ${if (updated.autoPayEnabled) "enrolled in AutoPay" else "removed from AutoPay Subscription"}.")
        }
    }

    fun runPredictiveSpendingAI() {
        viewModelScope.launch {
            _predictiveAILoading.value = true
            // Simulate deep secure neural scan to give a delightful high fidelity visual progress bar feedback
            addNotification("AI spending model: scanning active utility accounts...")
            kotlinx.coroutines.delay(1000)
            addNotification("AI spending model: analyzing historical PhonePe ledger cycles...")
            kotlinx.coroutines.delay(1000)
            
            try {
                val result = PredictionService.getAnalyticsPrediction(
                    accounts = accounts.value,
                    transactions = transactions.value,
                    budgetThreshold = _budgetThreshold.value
                )
                _spendingPrediction.value = result
                addNotification("AI spending prediction model calculated successfully! Model category: ${result.modelType}.")
                setPaymentHistoryAlert("🔮 Dynamic category-wise spending projection updated.")
            } catch (e: Exception) {
                addNotification("AI spending prediction error: ${e.message}")
            } finally {
                _predictiveAILoading.value = false
            }
        }
    }
}
