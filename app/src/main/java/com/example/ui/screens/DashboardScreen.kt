package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import java.util.Locale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.PaymentAccount
import com.example.data.model.PaymentTransaction
import com.example.data.repository.SecureSyncLogEvent
import com.example.ui.viewmodel.PaySyncViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: PaySyncViewModel, modifier: Modifier = Modifier) {
    val accounts by viewModel.accounts.collectAsState()
    val consents by viewModel.consents.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    val syncing by viewModel.syncing.collectAsState()
    val syncProgress by viewModel.syncProgress.collectAsState()
    val syncStep by viewModel.syncStep.collectAsState()
    val syncLogs by viewModel.syncLogs.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val activeReceipt by viewModel.activeReceipt.collectAsState()
    val operationStatus by viewModel.operationStatus.collectAsState()

    // Simulated PhonePe connection and history import state flows
    val phonePeLinked by viewModel.phonePeLinked.collectAsState()
    val phonePeNumber by viewModel.phonePeNumber.collectAsState()
    val phonePeUpi by viewModel.phonePeUpi.collectAsState()
    val isLinkingInProgress by viewModel.isLinkingInProgress.collectAsState()
    val showPhonePeOtpDialog by viewModel.showPhonePeOtpDialog.collectAsState()
    val otpBuffer by viewModel.otpBuffer.collectAsState()
    val otpError by viewModel.otpError.collectAsState()
    val historyImported by viewModel.historyImported.collectAsState()
    val historyImporting by viewModel.historyImporting.collectAsState()
    val historyImportProgress by viewModel.historyImportProgress.collectAsState()
    val historyImportStep by viewModel.historyImportStep.collectAsState()

    var tempPhonePePhone by remember { mutableStateOf("") }
    var tempPhonePeUpi by remember { mutableStateOf("") }

    // Dialog state controllers
    var showAddDialog by remember { mutableStateOf(false) }
    var showConfirmDeleteAccount by remember { mutableStateOf<PaymentAccount?>(null) }
    var expandedLogsSection by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("All") }
    var showBiometricSettings by remember { mutableStateOf(false) }

    val showQrScanner by viewModel.showQrScanner.collectAsState()
    val showVoiceDialog by viewModel.showVoiceDialog.collectAsState()
    val showTrendsChat by viewModel.showTrendsChat.collectAsState()
    val showBackupPanel by viewModel.showBackupPanel.collectAsState()

    val billSearchQuery by viewModel.billSearchQuery.collectAsState()
    val searchHistory by viewModel.searchHistory.collectAsState()

    val filteredAccounts = remember(accounts, selectedCategory, billSearchQuery) {
        val baseList = if (selectedCategory == "All") {
            accounts
        } else {
            accounts.filter { it.type.equals(selectedCategory, ignoreCase = true) }
        }
        if (billSearchQuery.isBlank()) {
            baseList
        } else {
            baseList.filter {
                it.name.contains(billSearchQuery, ignoreCase = true) ||
                it.providerName.contains(billSearchQuery, ignoreCase = true) ||
                it.type.contains(billSearchQuery, ignoreCase = true) ||
                it.accountNumber.contains(billSearchQuery, ignoreCase = true)
            }
        }
    }

    // Consent helpers
    val isPaymentsSyncConsentGranted = consents.any { it.consentType == "PAYMENTS_SYNC" && it.isGranted }
    val isBiometricConsentGranted = consents.any { it.consentType == "BIOMETRIC_AUTH" && it.isGranted }
    val isNotificationConsentGranted = consents.any { it.consentType == "NOTIFICATIONS" && it.isGranted }
    val isAutopayConsentGranted = consents.any { it.consentType == "AUTOPAY_ENABLE" && it.isGranted }

    // Dynamic Split-Complementary Theme mapping
    val currentTheme by viewModel.currentTheme.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val txtPrimary = if (isDarkMode) Color.White else Color(0xFF111827)

    data class DashboardThemeColors(
        val primaryColor: Color,
        val accentColor: Color,
        val backgroundSlate: Color,
        val cardSlate: Color,
        val dividerSlate: Color,
        val surfaceWhite: Color,
        val subTextGray: Color,
        val successGreen: Color,
        val warningGold: Color
    )

    val themeConfig = when (currentTheme) {
        com.example.ui.viewmodel.AppThemePalette.ONEPLUS_CRIMSON -> DashboardThemeColors(
            primaryColor = Color(0xFFEB0029), // Crimson primary Red
            accentColor = Color(0xFF00E5FF), // Cyan/Teal second
            backgroundSlate = if (isDarkMode) Color(0xFF0F1012) else Color(0xFFF6F8FA), // Background slate
            cardSlate = if (isDarkMode) Color(0xFF1B1D21) else Color(0xFFFFFFFF), // Card slate
            dividerSlate = if (isDarkMode) Color(0xFF2C2F36) else Color(0xFFE2E4E8), // Divider slate
            surfaceWhite = if (isDarkMode) Color(0xFFE4E5E9) else Color(0xFF1B1D21), // Surface white
            subTextGray = if (isDarkMode) Color(0xFF8E9094) else Color(0xFF5E6166), // Sub text gray
            successGreen = Color(0xFF00C853), // Success green
            warningGold = Color(0xFFFFAB00)  // Warning gold
        )
        com.example.ui.viewmodel.AppThemePalette.AURORA_MINT -> DashboardThemeColors(
            primaryColor = Color(0xFF00E676), // Mint green primary
            accentColor = Color(0xFFE040FB), // Magenta accent second
            backgroundSlate = if (isDarkMode) Color(0xFF0A0F0D) else Color(0xFFF1F6F3), // Dark cosmic green-black
            cardSlate = if (isDarkMode) Color(0xFF121B18) else Color(0xFFFFFFFF), // Deep emerald card
            dividerSlate = if (isDarkMode) Color(0xFF1D2A25) else Color(0xFFDCE5E0), // Teal slate divider
            surfaceWhite = if (isDarkMode) Color(0xFFE2EBE6) else Color(0xFF111827), // Surface cool white
            subTextGray = if (isDarkMode) Color(0xFF8C9691) else Color(0xFF5A635E), // Cool sub text gray
            successGreen = Color(0xFF00E676), // Success green
            warningGold = Color(0xFFFFD600)  // Gold warning
        )
        com.example.ui.viewmodel.AppThemePalette.AMBER_INDIGO -> DashboardThemeColors(
            primaryColor = Color(0xFFFF9100), // Amber Gold primary
            accentColor = Color(0xFF2979FF), // Neon Indigo second
            backgroundSlate = if (isDarkMode) Color(0xFF090C15) else Color(0xFFEDEFF5), // Twilight blue-black background
            cardSlate = if (isDarkMode) Color(0xFF131828) else Color(0xFFFFFFFF), // Dark navy indigo card
            dividerSlate = if (isDarkMode) Color(0xFF1F263B) else Color(0xFFD6DBE8), // Indigo slate divider
            surfaceWhite = if (isDarkMode) Color(0xFFE5E7EB) else Color(0xFF111827), // Silver white surface
            subTextGray = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B), // Blue-gray sub text
            successGreen = Color(0xFF10B981), // Success emerald
            warningGold = Color(0xFFFBBF24)  // Warning gold
        )
    }

    val primaryColor = themeConfig.primaryColor
    val accentColor = themeConfig.accentColor
    val backgroundSlate = themeConfig.backgroundSlate
    val cardSlate = themeConfig.cardSlate
    val dividerSlate = themeConfig.dividerSlate
    val surfaceWhite = themeConfig.surfaceWhite
    val subTextGray = themeConfig.subTextGray
    val successGreen = themeConfig.successGreen
    val warningGold = themeConfig.warningGold

    val oxygenRed = primaryColor

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = backgroundSlate,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = oxygenRed,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("add_account_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Bill")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // top header spacing
                item { Spacer(modifier = Modifier.height(12.dp)) }

                // AI-QUANTIC INSIGHTS™ Branded Trademark Header representing global license
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardSlate)
                            .border(
                                BorderStroke(1.dp, oxygenRed.copy(alpha = 0.35f)),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Stylized microchip cybernetic vector logo Representation
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(oxygenRed.copy(alpha = 0.15f))
                                        .border(1.dp, oxygenRed.copy(alpha = 0.8f), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "AQ",
                                        color = oxygenRed,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "AI-QUANTIC INSIGHTS",
                                            color = Color.White,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.5.sp
                                        )
                                        Text(
                                            text = "™",
                                            color = oxygenRed,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(bottom = 6.dp)
                                        )
                                    }
                                    Text(
                                        text = "Patent & Security Authority Shield",
                                        color = subTextGray,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(oxygenRed.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "REGISTERED",
                                    color = oxygenRed,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }

                // Item 1: Oxygen OS Navigation Context Header
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardSlate)
                            .border(1.dp, dividerSlate, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(successGreen)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "OnePlus 9R Portal",
                                    color = txtPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.toggleDarkMode() },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("action_toggle_dark_mode")
                                ) {
                                    Icon(
                                        imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                        contentDescription = "Toggle Theme Mode",
                                        tint = if (isDarkMode) Color.White.copy(alpha = 0.82f) else Color(0xFF111827).copy(alpha = 0.82f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = { showBiometricSettings = true },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("action_biometric_settings_top")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Fingerprint,
                                        contentDescription = "Biometric Settings",
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = { viewModel.lockDevice() },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("action_lock_device")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Lock Device",
                                        tint = oxygenRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "PaySync Console",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = txtPrimary
                        )

                        Text(
                            text = "User: SatishSura2012@gmail.com",
                            fontSize = 12.sp,
                            color = subTextGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        Text(
                            text = "OxygenOS Client Engine: Active • Enclaves securely isolated containing local DB",
                            fontSize = 11.sp,
                            color = oxygenRed.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 6.dp)
                        )

                        Divider(color = dividerSlate.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp))

                        Text(
                            text = "Split-Complementary Visual Schemes:",
                            fontSize = 11.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            com.example.ui.viewmodel.AppThemePalette.values().forEach { palette ->
                                val isSelected = currentTheme == palette
                                val label = when (palette) {
                                    com.example.ui.viewmodel.AppThemePalette.ONEPLUS_CRIMSON -> "Crimson"
                                    com.example.ui.viewmodel.AppThemePalette.AURORA_MINT -> "Mint"
                                    com.example.ui.viewmodel.AppThemePalette.AMBER_INDIGO -> "Amber"
                                }
                                val accentIndicator = when (palette) {
                                    com.example.ui.viewmodel.AppThemePalette.ONEPLUS_CRIMSON -> Color(0xFFEB0029)
                                    com.example.ui.viewmodel.AppThemePalette.AURORA_MINT -> Color(0xFF00E676)
                                    com.example.ui.viewmodel.AppThemePalette.AMBER_INDIGO -> Color(0xFFFF9100)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) accentIndicator.copy(alpha = 0.15f) else dividerSlate.copy(alpha = 0.6f))
                                        .border(
                                            1.dp,
                                            if (isSelected) accentIndicator else Color.Transparent,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { viewModel.changeTheme(palette) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(accentIndicator)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = label,
                                            color = if (isSelected) Color.White else subTextGray,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // --- SPECIAL AI-QUANTIC SMART OPERATIONS ENCLAVE ---
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(BorderStroke(1.dp, oxygenRed.copy(alpha = 0.25f)), RoundedCornerShape(16.dp))
                            .testTag("smart_operations_enclave"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardSlate)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "AQI+ Smart Suite",
                                        tint = accentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "AI-Quantic Smart Enclave",
                                        color = txtPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(accentColor.copy(alpha = 0.12f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "AQI+ ACTIVE",
                                        color = accentColor,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Deploy advanced sandbox operations to expedite bill discovery, scheduling, cloud redundancy, and ledger trends.",
                                color = subTextGray,
                                fontSize = 10.sp,
                                lineHeight = 13.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // 1. QR Code Scanner Button
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (showQrScanner) oxygenRed.copy(alpha = 0.15f) else dividerSlate.copy(alpha = 0.4f))
                                        .border(
                                            1.dp,
                                            if (showQrScanner) oxygenRed else dividerSlate,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { viewModel.triggerQrScanner(true) }
                                        .padding(vertical = 10.dp)
                                        .testTag("action_show_qr_scanner"),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCode,
                                        contentDescription = "QR Scanner Link",
                                        tint = if (showQrScanner) oxygenRed else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "QR Scanner",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // 2. Voice Reminder Button
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (showVoiceDialog) oxygenRed.copy(alpha = 0.15f) else dividerSlate.copy(alpha = 0.4f))
                                        .border(
                                            1.dp,
                                            if (showVoiceDialog) oxygenRed else dividerSlate,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { viewModel.triggerVoiceDialog(true) }
                                        .padding(vertical = 10.dp)
                                        .testTag("action_show_voice_dialog"),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Voice input module",
                                        tint = if (showVoiceDialog) oxygenRed else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Voice Pay",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // 3. Monthly Trends Chat Button
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (showTrendsChat) oxygenRed.copy(alpha = 0.15f) else dividerSlate.copy(alpha = 0.4f))
                                        .border(
                                            1.dp,
                                            if (showTrendsChat) oxygenRed else dividerSlate,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { viewModel.triggerTrendsChat(true) }
                                        .padding(vertical = 10.dp)
                                        .testTag("action_show_trends_chat"),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Feedback,
                                        contentDescription = "Show Trends Chat",
                                        tint = if (showTrendsChat) oxygenRed else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Trends Chat",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // 4. Cloud Backup Button
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (showBackupPanel) oxygenRed.copy(alpha = 0.15f) else dividerSlate.copy(alpha = 0.4f))
                                        .border(
                                            1.dp,
                                            if (showBackupPanel) oxygenRed else dividerSlate,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { viewModel.triggerBackupPanel(true) }
                                        .padding(vertical = 10.dp)
                                        .testTag("action_show_backup_panel"),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Backup,
                                        contentDescription = "Cloud backup center",
                                        tint = if (showBackupPanel) oxygenRed else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Backup Center",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // PhonePe Account Link & Statement Importer Section
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardSlate)
                            .border(1.dp, dividerSlate, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        // Section Header
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF5F259F)) // PhonePe brand purple
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = "PhonePe link",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "PhonePe Connected Account",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Gateways & Statement Import Integration",
                                    color = subTextGray,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (!phonePeLinked) {
                            // Unlinked view: Invite to link
                            Text(
                                text = "Link your verified PhonePe account via UPI or mobile credentials to download pending utilities bills and automatically import payment history.",
                                color = subTextGray,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(bottom = 14.dp)
                            )

                            // Phone input field
                            OutlinedTextField(
                                value = tempPhonePePhone,
                                onValueChange = { if (it.length <= 10 && it.all { char -> char.isDigit() }) tempPhonePePhone = it },
                                label = { Text("Mobile Number (+91)") },
                                placeholder = { Text("Enter 10-digit registered number") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedLabelColor = oxygenRed,
                                    unfocusedLabelColor = subTextGray,
                                    focusedBorderColor = oxygenRed,
                                    unfocusedBorderColor = dividerSlate
                                ),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                ),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = "Phone",
                                        tint = subTextGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("phonepe_mobile_input"),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // UPI input field
                            OutlinedTextField(
                                value = tempPhonePeUpi,
                                onValueChange = { tempPhonePeUpi = it },
                                label = { Text("UPI ID (Optional)") },
                                placeholder = { Text("e.g. mobile@ybl") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedLabelColor = oxygenRed,
                                    unfocusedLabelColor = subTextGray,
                                    focusedBorderColor = oxygenRed,
                                    unfocusedBorderColor = dividerSlate
                                ),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.AccountCircle,
                                        contentDescription = "UPI",
                                        tint = subTextGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("phonepe_upi_input"),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    if (tempPhonePePhone.length == 10) {
                                        viewModel.initiatePhonePeLink(tempPhonePePhone, tempPhonePeUpi)
                                    } else {
                                        viewModel.addNotification("Please enter a valid 10-digit mobile number")
                                    }
                                },
                                enabled = !isLinkingInProgress,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF5F259F), // PhonePe Brand Purple
                                    disabledContainerColor = dividerSlate
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("link_phonepe_action_btn")
                            ) {
                                if (isLinkingInProgress) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Connecting...")
                                } else {
                                    Text("Link PhonePe Account", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        } else {
                            // Linked view: Manage with active credentials
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(backgroundSlate)
                                    .border(1.dp, dividerSlate, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Connected indicator",
                                            tint = successGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "ACTIVE CONNECTION",
                                            color = successGreen,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    
                                    // Clickable to Unlink
                                    Text(
                                        text = "Unlink Account",
                                        color = oxygenRed,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clickable { viewModel.unlinkPhonePeAccount() }
                                            .padding(4.dp)
                                            .testTag("unlink_phonepe_btn")
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Linked Mobile: +91 $phonePeNumber",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Linked UPI: $phonePeUpi",
                                    color = subTextGray,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Historical Sync Section
                            Text(
                                text = "HISTORY STATEMENT IMPORT",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            Text(
                                text = "Import past paid utilities from PhonePe local Sandbox secure transaction vaults. Adds 5 historical statements directly into your local database.",
                                color = subTextGray,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            if (!historyImported) {
                                Button(
                                    onClick = { viewModel.importPhonePePaymentHistory() },
                                    enabled = !historyImporting,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accentColor,
                                        contentColor = Color.Black
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                        .testTag("import_phonepe_history_btn")
                                ) {
                                    if (historyImporting) {
                                        CircularProgressIndicator(
                                            color = Color.Black,
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Importing Statements...", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = "History Icon",
                                            tint = Color.Black,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Import Payment History Ledger", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 12.sp)
                                    }
                                }

                                if (historyImporting) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(text = historyImportStep, color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text(text = "${(historyImportProgress * 100).toInt()}%", color = Color.White, fontSize = 10.sp)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { historyImportProgress },
                                            color = accentColor,
                                            trackColor = dividerSlate,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                        )
                                    }
                                }
                            } else {
                                // Already Imported Visual confirmation banner
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(successGreen.copy(alpha = 0.15f))
                                        .border(1.dp, successGreen.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Import success checked",
                                        tint = successGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Payment History Imported",
                                            color = successGreen,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "5 previous accounts statements integrated into SQLite database. Scroll down to look.",
                                            color = subTextGray,
                                            fontSize = 10.5.sp,
                                            lineHeight = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Show Imported Transactions log directly if there are any!
                if (transactions.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(cardSlate)
                                .border(1.dp, dividerSlate, RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = "Transactions list",
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Simulated Payment Archive",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(accentColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${transactions.size} Items",
                                        color = accentColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = "Select any transaction statement record below to inspect the secure cryptographically-signed PhonePe transaction receipt.",
                                color = subTextGray,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                            )

                            Divider(color = dividerSlate)
                            Spacer(modifier = Modifier.height(8.dp))

                            // List transactions
                            transactions.sortedByDescending { it.timestamp }.forEach { txn ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { viewModel.selectActiveReceipt(txn) }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(dividerSlate),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val historyIcon = when (txn.accountType.lowercase()) {
                                                "broadband" -> Icons.Default.Wifi
                                                "mobile phone" -> Icons.Default.Phone
                                                "electricity" -> Icons.Default.Bolt
                                                "water" -> Icons.Default.Water
                                                else -> Icons.Default.Receipt
                                            }
                                            Icon(
                                                imageVector = historyIcon,
                                                contentDescription = txn.accountType,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = txn.accountName,
                                                color = Color.White,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Ref: ${txn.transactionId} • ${java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date(txn.timestamp))}",
                                                color = subTextGray,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "₹" + String.format("%.2f", txn.amount),
                                            color = successGreen,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(successGreen.copy(alpha = 0.12f))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = txn.status,
                                                color = successGreen,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Divider(color = dividerSlate.copy(alpha = 0.5f))
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Item 2: Sync Consent Rules Toggle Room (Mandatory User authorization)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardSlate)
                            .border(1.dp, dividerSlate, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gavel,
                                contentDescription = "Legal rules",
                                tint = oxygenRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Explicit Security & Consent Hub",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Mandatory authorization choices required under RBI Payment Sandbox guidance before data-pull and Pay routings are processed.",
                            fontSize = 11.sp,
                            color = subTextGray,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )

                        Divider(color = dividerSlate)

                        // Toggle 1: Base Payment Sync Permission
                        ConsentRow(
                            title = "PhonePe Sync Ledger Authorization",
                            description = "Permissions requested to connect and retrieve billing items securely.",
                            isGranted = isPaymentsSyncConsentGranted,
                            onToggle = { viewModel.setConsentState("PAYMENTS_SYNC", it) },
                            accentColor = oxygenRed
                        )

                        // Toggle 2: Biometric auth re-verify
                        ConsentRow(
                            title = "Mandatory Transaction Token Lock",
                            description = "Require passcode/biometric validation instantly before firing checkouts.",
                            isGranted = isBiometricConsentGranted,
                            onToggle = { viewModel.setConsentState("BIOMETRIC_AUTH", it) },
                            accentColor = oxygenRed
                        )

                        // Toggle 3: Notification Due Alarms
                        ConsentRow(
                            title = "Live Push Notifications",
                            description = "Alerts OxygenOS notifications drawer regarding upcoming recurring due dates.",
                            isGranted = isNotificationConsentGranted,
                            onToggle = { viewModel.setConsentState("NOTIFICATIONS", it) },
                            accentColor = oxygenRed
                        )

                        // Toggle 4: Autopay Link
                        ConsentRow(
                            title = "Automated Autopay Routine",
                            description = "Grant PhonePe automated clearing houses permissions to trigger direct payments.",
                            isGranted = isAutopayConsentGranted,
                            onToggle = { viewModel.setConsentState("AUTOPAY_ENABLE", it) },
                            accentColor = oxygenRed
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showBiometricSettings = true },
                            colors = ButtonDefaults.buttonColors(containerColor = oxygenRed.copy(alpha = 0.15f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_biometric_settings_btn"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, oxygenRed.copy(alpha = 0.4f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = null,
                                tint = oxygenRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Manage Biometric Settings & Sandbox",
                                color = oxygenRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Item 3: PhonePe Sync Controller Status Visualizer
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardSlate)
                            .border(1.dp, dividerSlate, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = "PhonePe Ledger Synchronization",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Last synced status: ${if (isPaymentsSyncConsentGranted) "Authorized Connection" else "Consent Locked"}",
                                    color = if (isPaymentsSyncConsentGranted) successGreen else oxygenRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Button(
                                onClick = { viewModel.runSecureSync() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPaymentsSyncConsentGranted) oxygenRed else dividerSlate,
                                    disabledContainerColor = dividerSlate
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .testTag("sync_now_button")
                                    .height(36.dp),
                                enabled = !syncing
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (syncing) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Sync icon",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (syncing) "Syncing..." else "Sync Now",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Progress representation
                        if (syncing) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(text = syncStep, color = oxygenRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "${(syncProgress * 100).toInt()}%", color = Color.White, fontSize = 11.sp)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { syncProgress },
                                    color = oxygenRed,
                                    trackColor = dividerSlate,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Cryptographic Events Console Box
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(backgroundSlate)
                                .border(1.dp, dividerSlate, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedLogsSection = !expandedLogsSection },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Terminal,
                                        contentDescription = "Logs Terminal",
                                        tint = Color.Cyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Crypto & Handshake Handeler Logs",
                                        color = Color.White,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Icon(
                                    imageVector = if (expandedLogsSection) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Expand",
                                    tint = subTextGray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            AnimatedVisibility(
                                visible = expandedLogsSection || syncing,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                ) {
                                    if (syncLogs.isEmpty()) {
                                        Text(
                                            text = "No operational handshakes in current session.",
                                            color = subTextGray,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.sp
                                        )
                                    } else {
                                        syncLogs.forEach { log ->
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "=> [${log.type}] ${log.message}",
                                                color = when (log.type) {
                                                    "ERROR" -> oxygenRed
                                                    "SUCCESS" -> successGreen
                                                    "KEY_EXCHANGE" -> Color.Yellow
                                                    "DECRYPTION" -> Color.Magenta
                                                    else -> subTextGray
                                                },
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 9.sp,
                                                lineHeight = 12.sp
                                            )
                                            if (log.payloadPreview.isNotEmpty()) {
                                                Text(
                                                    text = "   DATA: ${log.payloadPreview}",
                                                    color = Color.Cyan,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 8.sp,
                                                    lineHeight = 11.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Item 4: Warning banner about missing Sync Concent if not authorized
                if (!isPaymentsSyncConsentGranted) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = warningGold.copy(alpha = 0.12f)),
                            border = BorderStroke(1.dp, warningGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Warning",
                                    tint = warningGold,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Synchronization Halted",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "PaySync requires explicit 'Sync Ledger' approval toggled in the Consent Hub above to communicate with PhonePe.",
                                        color = subTextGray,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    InteractiveAnalyticsDashboard(
                        viewModel = viewModel,
                        accounts = accounts,
                        transactions = transactions,
                        primaryColor = primaryColor,
                        accentColor = accentColor,
                        cardSlate = cardSlate,
                        dividerSlate = dividerSlate,
                        subTextGray = subTextGray,
                        successGreen = successGreen,
                        warningGold = warningGold
                    )
                }

                item {
                    InteractiveNotificationAndAlertsCenter(
                        viewModel = viewModel,
                        accounts = accounts,
                        transactions = transactions,
                        primaryColor = primaryColor,
                        accentColor = accentColor,
                        cardSlate = cardSlate,
                        dividerSlate = dividerSlate,
                        subTextGray = subTextGray,
                        successGreen = successGreen,
                        warningGold = warningGold,
                        isDarkMode = isDarkMode,
                        txtPrimary = txtPrimary
                    )
                }

                // Item 5: Dynamic Recurring Bills Ledger title
                item {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Active Utilities Ledger",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${accounts.count { it.status == "UNPAID" || it.status == "OVERDUE" }} items remaining",
                            color = oxygenRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Search & Filter utilities input
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        OutlinedTextField(
                            value = billSearchQuery,
                            onValueChange = { viewModel.updateBillSearchQuery(it) },
                            placeholder = { Text("Search by name, provider, account number...", color = subTextGray, fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search icon",
                                    tint = oxygenRed
                                )
                            },
                            trailingIcon = {
                                if (billSearchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { 
                                            viewModel.updateBillSearchQuery("") 
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Clear search",
                                            tint = subTextGray
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bill_search_input"),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    if (billSearchQuery.isNotBlank()) {
                                        viewModel.submitBillSearchQuery(billSearchQuery)
                                    }
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = oxygenRed,
                                unfocusedBorderColor = dividerSlate,
                                focusedContainerColor = cardSlate,
                                unfocusedContainerColor = cardSlate.copy(alpha = 0.5f)
                            )
                        )

                        // Search History Section
                        if (searchHistory.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_history_card"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = cardSlate.copy(alpha = 0.4f)),
                                border = BorderStroke(1.dp, dividerSlate.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.History,
                                                contentDescription = "Recent searches",
                                                tint = subTextGray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Recent Searches",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = "Clear All",
                                            color = oxygenRed,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clickable { viewModel.clearAllSearchHistory() }
                                                .testTag("clear_all_search_history_btn")
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        searchHistory.take(8).forEach { historyItem ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .background(dividerSlate.copy(alpha = 0.4f))
                                                    .border(1.dp, dividerSlate.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                                                    .clickable { 
                                                        viewModel.updateBillSearchQuery(historyItem.queryKey) 
                                                    }
                                                    .testTag("search_history_item_${historyItem.id}")
                                                    .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 6.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = historyItem.queryKey,
                                                        color = Color.White,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Delete search",
                                                        tint = subTextGray,
                                                        modifier = Modifier
                                                            .size(14.dp)
                                                            .clickable { 
                                                                viewModel.deleteSearchHistoryItem(historyItem.id) 
                                                            }
                                                            .padding(2.dp)
                                                            .testTag("delete_search_history_item_${historyItem.id}")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Billing Categories Filter Swiper Line
                item {
                    val billingCategories = listOf("All", "Broadband", "Mobile Phone", "Electricity", "Water", "DTH", "Gas", "Insurance")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        billingCategories.forEach { cat ->
                            val isSelected = selectedCategory == cat
                            // count unpaid bills
                            val unpaidCount = accounts.count { 
                                (cat == "All" || it.type.equals(cat, ignoreCase = true)) && 
                                (it.status == "UNPAID" || it.status == "OVERDUE") 
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(if (isSelected) oxygenRed else cardSlate)
                                    .border(1.dp, if (isSelected) oxygenRed else dividerSlate, RoundedCornerShape(32.dp))
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("category_chip_${cat.replace(" ", "_").lowercase()}")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = cat,
                                        color = if (isSelected) Color.White else txtPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (unpaidCount > 0) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color.White else oxygenRed)
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = unpaidCount.toString(),
                                                color = if (isSelected) oxygenRed else Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Statistics per Billing Category
                item {
                    val catTotalDue = accounts.filter { (selectedCategory == "All" || it.type.equals(selectedCategory, ignoreCase = true)) && it.status != "PAID" }.sumOf { it.amountDue }
                    val catTotalPaid = accounts.filter { (selectedCategory == "All" || it.type.equals(selectedCategory, ignoreCase = true)) && it.status == "PAID" }.sumOf { it.amountDue }
                    val totalAccsCount = accounts.count { selectedCategory == "All" || it.type.equals(selectedCategory, ignoreCase = true) }
                    val unpaidAccsCount = accounts.count { (selectedCategory == "All" || it.type.equals(selectedCategory, ignoreCase = true)) && it.status != "PAID" }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(1.dp, dividerSlate, RoundedCornerShape(12.dp))
                            .testTag("category_statistics_card"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = cardSlate)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (selectedCategory == "All") "📊 Aggregate Ledger Breakdown" else "📊 $selectedCategory Metrics Summary",
                                    color = txtPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$unpaidAccsCount Unpaid / $totalAccsCount Tracking",
                                    color = subTextGray,
                                    fontSize = 10.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text("Unpaid Outstanding", color = subTextGray, fontSize = 9.sp)
                                    Text("₹${String.format(Locale.US, "%.2f", catTotalDue)}", color = if (catTotalDue > 0) oxygenRed else successGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Total Paid Ledger", color = subTextGray, fontSize = 9.sp)
                                    Text("₹${String.format(Locale.US, "%.2f", catTotalPaid)}", color = successGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            
                            // Visual percentage outline bar
                            val totalSum = catTotalDue + catTotalPaid
                            val ratio = if (totalSum > 0) (catTotalPaid / totalSum).toFloat() else 1f
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(dividerSlate)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(successGreen)
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            ) {
                                Text(
                                    text = "0% Paid",
                                    color = subTextGray,
                                    fontSize = 8.sp
                                )
                                Text(
                                    text = "${String.format(Locale.US, "%.0f", ratio * 100)}% Settled",
                                    color = successGreen,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "100%",
                                    color = subTextGray,
                                    fontSize = 8.sp
                                )
                            }
                        }
                    }
                }

                // Grid representations of active utilities

                if (filteredAccounts.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(cardSlate)
                                .border(1.dp, dividerSlate, RoundedCornerShape(16.dp))
                                .padding(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Inbox,
                                    contentDescription = "Empty list",
                                    tint = subTextGray.copy(alpha = 0.5f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (accounts.isEmpty()) "All accounts cleared" else "No matching accounts",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (accounts.isEmpty()) "Add billing streams dynamically using the floating action button." else "No billing profiles configured under the $selectedCategory category.",
                                    color = subTextGray,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    items(filteredAccounts) { account ->
                        PaymentAccountCard(
                            account = account,
                            onPayNow = { viewModel.payBill(account) },
                            onDelete = { showConfirmDeleteAccount = account },
                            isSyncEnabled = isPaymentsSyncConsentGranted,
                            accentColor = oxygenRed,
                            cardColor = cardSlate,
                            dividerColor = dividerSlate,
                            successGreen = successGreen
                        )
                    }
                }

                // Item 6: Notifications & Security Audit Feed
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardSlate)
                            .border(1.dp, dividerSlate, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Local events",
                                    tint = successGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Local Notification Drawer",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (notifications.isNotEmpty()) {
                                Text(
                                    text = "Clear Drawer",
                                    color = oxygenRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable { viewModel.clearNotifications() }
                                        .padding(4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (notifications.isEmpty()) {
                            Text(
                                text = "Audit drawer empty.",
                                color = subTextGray,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 140.dp)
                                    .background(backgroundSlate, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                                    .verticalScrollEnabled() // wait, Column usually scrolls inside LazyColumn if we want, let's keep list compact or map
                            ) {
                                notifications.take(8).forEach { note ->
                                    Text(
                                        text = note,
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 10.5.sp,
                                        lineHeight = 14.sp,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // bottom spacer padding
                item { Spacer(modifier = Modifier.height(48.dp)) }
            }

            // Notification Banner alerts based on operation status
            OperationSnackBanner(
                status = operationStatus,
                onDismiss = { viewModel.clearOperationStatus() },
                oxygenRed = oxygenRed,
                successGreen = successGreen,
                warningGold = warningGold
            )
        }
    }

    // Modal 1: ADD UTILITY BILL DIALOG (Dynamic setup satisfying flexible architecture)
    if (showAddDialog) {
        AddPaymentDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { type, name, provider, accountNo, amount, dDays ->
                viewModel.addNewPaymentAccount(type, name, provider, accountNo, amount, dDays)
                showAddDialog = false
            },
            oxygenRed = oxygenRed,
            backgroundSlate = backgroundSlate,
            cardSlate = cardSlate,
            whiteText = surfaceWhite,
            grayText = subTextGray
        )
    }

    // Modal 2: DELETE CONFIRMATION DIALOG
    if (showConfirmDeleteAccount != null) {
        val accountToDelete = showConfirmDeleteAccount!!
        AlertDialog(
            onDismissRequest = { showConfirmDeleteAccount = null },
            containerColor = cardSlate,
            title = { Text("Remove Payment Stream?", color = Color.White) },
            text = {
                Text(
                    "You are removing recurring record validation for '${accountToDelete.name}'. History records associated with PhonePe will remain backed up securely.",
                    color = subTextGray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.removePaymentAccount(accountToDelete)
                        showConfirmDeleteAccount = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = oxygenRed)
                ) {
                    Text("Confirm Deletion", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDeleteAccount = null }) {
                    Text("Cancel", color = subTextGray)
                }
            }
        )
    }

    // --- SMART OPERATION OVERLAY 1: QR CODE UTILITY SCANNER ---
    if (showQrScanner) {
        val qrScanStep by viewModel.qrScanStep.collectAsState()
        val detectedQrAccount by viewModel.detectedQrAccount.collectAsState()

        Dialog(onDismissRequest = { viewModel.triggerQrScanner(false) }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("qr_scanner_dialog"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = cardSlate),
                border = BorderStroke(1.5.dp, oxygenRed.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AI-Quantic QR Scanner",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { viewModel.triggerQrScanner(false) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = subTextGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (qrScanStep == "VIEWPORT" || qrScanStep == "DECODING") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black)
                                .border(2.dp, if (qrScanStep == "DECODING") oxygenRed else dividerSlate, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.QrCode,
                                    contentDescription = "Viewport icon",
                                    tint = oxygenRed.copy(alpha = 0.7f),
                                    modifier = Modifier.size(54.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (qrScanStep == "DECODING") "Decoding ledger block..." else "Scan utility invoice QR...",
                                    color = if (qrScanStep == "DECODING") oxygenRed else subTextGray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .height(2.dp)
                                    .background(oxygenRed)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Select an invoice QR pattern below to simulate digital detection:",
                            color = subTextGray,
                            fontSize = 11.sp,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                "ACT Broadband Bengaluru (₹1499)" to "act_fibernet",
                                "BESCOM Corporate Grid (₹2450)" to "bescom_electric",
                                "BWSSB Household Meter (₹480)" to "water_board",
                                "Jio Network Fiber Base (₹849)" to "jio_mobile"
                            ).forEach { (label, payload) ->
                                Button(
                                    onClick = { viewModel.simulateQrDetection(payload) },
                                    modifier = Modifier.fillMaxWidth().height(42.dp).testTag("simulate_qr_$payload"),
                                    colors = ButtonDefaults.buttonColors(containerColor = dividerSlate.copy(alpha = 0.5f))
                                ) {
                                    Text(text = label, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }
                    } else if (qrScanStep == "DETECTED" && detectedQrAccount != null) {
                        val account = detectedQrAccount!!
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(oxygenRed.copy(alpha = 0.08f))
                                .border(1.dp, oxygenRed.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(oxygenRed.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = "Scanned", tint = oxygenRed)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Utility Invoice Identified!",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Contract Name", color = subTextGray, fontSize = 11.sp)
                                    Text(account.name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Divider(color = dividerSlate.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Category", color = subTextGray, fontSize = 11.sp)
                                    Text(account.type, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Divider(color = dividerSlate.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Account Ref", color = subTextGray, fontSize = 11.sp)
                                    Text(account.accountNumber, color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                                Divider(color = dividerSlate.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Amount Due", color = subTextGray, fontSize = 11.sp)
                                    Text("₹${account.amountDue}", color = oxygenRed, fontSize = 13.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { viewModel.triggerQrScanner(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = dividerSlate),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Rescan", color = Color.White, fontSize = 11.sp)
                            }
                            Button(
                                onClick = { viewModel.addNewScannedAccount() },
                                colors = ButtonDefaults.buttonColors(containerColor = oxygenRed),
                                modifier = Modifier.weight(1.5f).testTag("action_confirm_qr_bill")
                            ) {
                                Text("Add Reminder", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // --- SMART OPERATION OVERLAY 2: VOICE REMINDERS ---
    if (showVoiceDialog) {
        val voiceState by viewModel.voiceState.collectAsState()
        val voiceTranscript by viewModel.voiceTranscript.collectAsState()

        Dialog(onDismissRequest = { viewModel.triggerVoiceDialog(false) }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("voice_reminder_dialog"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = cardSlate),
                border = BorderStroke(1.5.dp, oxygenRed.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quantic Voice Reminders",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { viewModel.triggerVoiceDialog(false) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = subTextGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(
                                if (voiceState == "RECORDING") oxygenRed.copy(alpha = 0.2f)
                                else dividerSlate.copy(alpha = 0.5f)
                            )
                            .clickable { viewModel.startVoiceListening() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (voiceState == "RECORDING") Icons.Default.Mic else Icons.Default.PlayArrow,
                            contentDescription = "Voice prompt mic",
                            tint = if (voiceState == "RECORDING") oxygenRed else Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (voiceState == "RECORDING") "Listening for Satish..."
                               else if (voiceState == "PROCESSING") "Decoding vocal vectors..."
                               else "Tap button to speak reminder context",
                        color = if (voiceState == "RECORDING") oxygenRed else subTextGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(70.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.3f))
                            .border(1.dp, dividerSlate, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (voiceTranscript.isEmpty()) "Vocal transcripts will populate here..." else voiceTranscript,
                            color = if (voiceTranscript.isEmpty()) subTextGray else Color.White,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Or trigger instant pre-set verbal directives:",
                        color = subTextGray,
                        fontSize = 10.sp,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(
                            "⚡ Add Broadband bill of ₹1199 due soon" to "Add Broadband bill of 1199 rupees due in 10 days",
                            "🔥 Add Indane Gas bill of ₹1050" to "Add Indane LPG Gas bill of 1050 rupees",
                            "💡 Add BESCOM Power bill of ₹2150" to "Add BESCOM Electricity bill of 2150 rupees"
                        ).forEach { (label, command) ->
                            Button(
                                onClick = {
                                    viewModel.injectVoiceTranscript(command)
                                    viewModel.processVoiceCommand()
                                },
                                modifier = Modifier.fillMaxWidth().height(38.dp).testTag("voice_preset_${label.hashCode()}"),
                                colors = ButtonDefaults.buttonColors(containerColor = dividerSlate.copy(alpha = 0.5f))
                            ) {
                                Text(text = label, color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { viewModel.processVoiceCommand() },
                        enabled = voiceTranscript.isNotEmpty() && voiceTranscript != "Listening..." && voiceTranscript != "Processing vocal vectors...",
                        colors = ButtonDefaults.buttonColors(containerColor = oxygenRed),
                        modifier = Modifier.fillMaxWidth().height(42.dp).testTag("action_submit_voice_command")
                    ) {
                        Text("Simulate Vocal Dispatch", color = Color.White, fontSize = 11.sp)
                    }
                }
            }
        }
    }

    // --- SMART OPERATION OVERLAY 3: MONTHLY TRENDS CHAT BOT ---
    if (showTrendsChat) {
        val chatMessages by viewModel.chatMessages.collectAsState()
        val chatThinking by viewModel.chatThinking.collectAsState()
        var textInputState by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { viewModel.triggerTrendsChat(false) }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(520.dp)
                    .padding(4.dp)
                    .testTag("trends_chat_dialog"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = cardSlate),
                border = BorderStroke(1.5.dp, oxygenRed.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(successGreen)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Quantic Concierge (AQI-Bot)",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(onClick = { viewModel.triggerTrendsChat(false) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = subTextGray)
                        }
                    }

                    Divider(color = dividerSlate.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.2f))
                            .padding(8.dp)
                    ) {
                        androidx.compose.foundation.lazy.LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(chatMessages.size) { idx ->
                                val (msg, isUser) = chatMessages[idx]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.85f)
                                            .clip(
                                                RoundedCornerShape(
                                                    topStart = 12.dp,
                                                    topEnd = 12.dp,
                                                    bottomStart = if (isUser) 12.dp else 0.dp,
                                                    bottomEnd = if (isUser) 0.dp else 12.dp
                                                )
                                            )
                                            .background(
                                                if (isUser) oxygenRed.copy(alpha = 0.85f)
                                                else dividerSlate.copy(alpha = 0.7f)
                                            )
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = msg,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }
                            if (chatThinking) {
                                item {
                                    Row(horizontalArrangement = Arrangement.Start, modifier = Modifier.fillMaxWidth()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(dividerSlate.copy(alpha = 0.3f))
                                                .padding(8.dp)
                                        ) {
                                            Text(
                                                text = "AQI-Bot is thinking...",
                                                color = subTextGray,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "📊 Breakdown" to "Give me spending breakdown",
                            "💡 Optimizations" to "Give me optimization recommendations",
                            "🔮 July Model" to "Predict next month highest bill"
                        ).forEach { (chipLabel, promptString) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(dividerSlate.copy(alpha = 0.5f))
                                    .clickable { viewModel.sendChatMessage(promptString) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("chat_shortcut_${chipLabel.hashCode()}")
                            ) {
                                Text(text = chipLabel, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = textInputState,
                            onValueChange = { textInputState = it },
                            placeholder = { Text("Ask telemetry...", color = subTextGray, fontSize = 11.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("chat_message_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = oxygenRed,
                                unfocusedBorderColor = dividerSlate,
                                focusedContainerColor = dividerSlate.copy(alpha = 0.3f),
                                unfocusedContainerColor = dividerSlate.copy(alpha = 0.3f)
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(oxygenRed)
                                .clickable {
                                    if (textInputState.isNotBlank()) {
                                        viewModel.sendChatMessage(textInputState)
                                        textInputState = ""
                                    }
                                }
                                .testTag("action_send_chat_message"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    // --- SMART OPERATION OVERLAY 4: REDUNDANCY AUTO-BACKUP REMINDER ---
    if (showBackupPanel) {
        val backupEnabled by viewModel.backupEnabled.collectAsState()
        val lastBackupTime by viewModel.lastBackupTime.collectAsState()
        val backupProgress by viewModel.backupProgress.collectAsState()

        Dialog(onDismissRequest = { viewModel.triggerBackupPanel(false) }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("backup_panel_dialog"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = cardSlate),
                border = BorderStroke(1.5.dp, oxygenRed.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sandbox Synchronization",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { viewModel.triggerBackupPanel(false) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = subTextGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.15f))
                            .border(1.dp, dividerSlate, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-Backup Reminders",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Keep weekly alerts active to protect ledger entries securely.",
                                color = subTextGray,
                                fontSize = 9.sp,
                                lineHeight = 11.sp
                            )
                        }
                        Switch(
                            checked = backupEnabled,
                            onCheckedChange = { viewModel.toggleBackupSchedule(it) },
                            modifier = Modifier.testTag("toggle_auto_backup_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(dividerSlate.copy(alpha = 0.3f))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text("Last Sandbox Sync", color = subTextGray, fontSize = 9.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(lastBackupTime, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(dividerSlate.copy(alpha = 0.3f))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text("Storage Encryption", color = subTextGray, fontSize = 9.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("AES-256 GCM", color = successGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    if (backupProgress > 0f) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Uploading payload...", color = oxygenRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text("${String.format(Locale.US, "%.0f", backupProgress * 100)}%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = backupProgress,
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                                color = oxygenRed,
                                trackColor = dividerSlate
                            )
                        }
                    } else {
                        Button(
                            onClick = { viewModel.performManualBackup() },
                            colors = ButtonDefaults.buttonColors(containerColor = oxygenRed),
                            modifier = Modifier.fillMaxWidth().height(42.dp).testTag("action_trigger_backup")
                        ) {
                            Text("Trigger Manual Backup Now", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    // --- SMART OPERATION OVERLAY 4.5: BIOMETRIC SECURITY SETTINGS PAGE ---
    if (showBiometricSettings) {
        val biometricLockEnabled by viewModel.biometricLockEnabled.collectAsState()
        val isBiometricConsentGranted = consents.any { it.consentType == "BIOMETRIC_AUTH" && it.isGranted }
        
        // Sandbox tactile simulation states
        var isSimulatingScan by remember { mutableStateOf(false) }
        var scanProgress by remember { mutableStateOf(0f) }
        var scanStatusText by remember { mutableStateOf("Status: Ready. Place finger on FIDO2 sensor area below.") }
        var scanSuccess by remember { mutableStateOf(false) }

        LaunchedEffect(isSimulatingScan) {
            if (isSimulatingScan) {
                scanProgress = 0f
                scanSuccess = false
                scanStatusText = "Scanning: Initializing secure enclaves & reading ridge map..."
                while (scanProgress < 1f) {
                    kotlinx.coroutines.delay(120)
                    scanProgress += 0.1f
                }
                scanProgress = 1f
                scanSuccess = true
                scanStatusText = "FIDO2 Authenticated: Fingerprint verified securely."
                viewModel.addNotification("Fingerprint Sandbox Test: Ridge patterns matched securely with Node #04.")
            }
        }

        Dialog(onDismissRequest = { showBiometricSettings = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .testTag("biometric_settings_dialog"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = cardSlate),
                border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Title Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(accentColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "OnePlus Security Chamber",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Biometric & Security Settings Page",
                                    color = subTextGray,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        IconButton(onClick = { showBiometricSettings = false }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close settings page",
                                tint = subTextGray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Connection Badge
                    Row(
                        modifier = Modifier
                            .align(Alignment.Start)
                            .clip(RoundedCornerShape(8.dp))
                            .background(successGreen.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(successGreen))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ENCLAVE CONNECTED (AES-256 SECURE)",
                            color = successGreen,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Option 1: App lock toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.15f))
                            .border(1.dp, dividerSlate, RoundedCornerShape(12.dp))
                            .clickable { viewModel.toggleBiometricLockEnabled() }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "App Launcher Security Lock",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Requires PIN or fingerprint credentials to unlock the application session on launch.",
                                color = subTextGray,
                                fontSize = 9.5.sp,
                                lineHeight = 12.sp
                            )
                        }
                        Switch(
                            checked = biometricLockEnabled,
                            onCheckedChange = { viewModel.toggleBiometricLockEnabled() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = accentColor,
                                uncheckedThumbColor = Color(0xFF8E9094),
                                uncheckedTrackColor = Color(0xFF2C2F36)
                            ),
                            modifier = Modifier.testTag("biometric_enclave_protection_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Option 2: RBI checkout lock
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.15f))
                            .border(1.dp, dividerSlate, RoundedCornerShape(12.dp))
                            .clickable { viewModel.setConsentState("BIOMETRIC_AUTH", !isBiometricConsentGranted) }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "Transaction Outflow Authorization",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Requires biometric approval check immediately before any utility bill checkout is fired.",
                                color = subTextGray,
                                fontSize = 9.5.sp,
                                lineHeight = 12.sp
                            )
                        }
                        Switch(
                            checked = isBiometricConsentGranted,
                            onCheckedChange = { viewModel.setConsentState("BIOMETRIC_AUTH", it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = accentColor,
                                uncheckedThumbColor = Color(0xFF8E9094),
                                uncheckedTrackColor = Color(0xFF2C2F36)
                            ),
                            modifier = Modifier.testTag("biometric_rbi_transaction_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Fingerprint Testing Module
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.2f))
                            .border(1.dp, dividerSlate.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "FIDO2 FINGERPRINT HARDWARE SANDBOX",
                            color = accentColor,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Text(
                            text = scanStatusText,
                            color = if (scanSuccess) successGreen else Color.White,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        if (isSimulatingScan) {
                            LinearProgressIndicator(
                                progress = { scanProgress },
                                color = accentColor,
                                trackColor = dividerSlate,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        // Fingerprint scanner button
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(
                                    if (scanSuccess) successGreen.copy(alpha = 0.15f)
                                    else if (isSimulatingScan) accentColor.copy(alpha = 0.15f)
                                    else dividerSlate.copy(alpha = 0.4f)
                                )
                                .border(
                                    BorderStroke(
                                        2.dp,
                                        if (scanSuccess) successGreen
                                        else if (isSimulatingScan) accentColor
                                        else subTextGray
                                    ),
                                    CircleShape
                                )
                                .clickable(enabled = !isSimulatingScan) { isSimulatingScan = true }
                                .testTag("biometric_sandbox_finger_sensor"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = "Simulate fingerprint scan",
                                tint = if (scanSuccess) successGreen else if (isSimulatingScan) accentColor else Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { showBiometricSettings = false },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("action_close_biometric_settings_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Apply & Exit Chamber", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Modal 4: PhonePe OTP SECURE VERIFICATION popup
    if (showPhonePeOtpDialog) {
        Dialog(onDismissRequest = { viewModel.dismissOtpDialog() }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1035)), // PhonePe Deep Purple theme
                border = BorderStroke(1.5.dp, Color(0xFF5F259F))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Lock/OTP secure key icon
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF5F259F).copy(alpha = 0.2f))
                            .border(2.dp, Color(0xFF5F259F), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = "Secures OTP Key",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "PhonePe Security Hub",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "We have sent a 6-digit cryptographic verification code to +91 $phonePeNumber. Please input below to verify and sync securely.",
                        color = subTextGray,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Simulated Custom Numeric Otp Display row
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.4f))
                            .border(1.dp, Color(0xFF5F259F), RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 0 until 6) {
                                val digit = otpBuffer.getOrNull(i)?.toString() ?: ""
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (digit.isNotEmpty()) Color(0xFF5F259F) else Color(0xFF2C2F36))
                                        .border(1.dp, if (digit.isNotEmpty()) Color.White else Color.Transparent, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = digit,
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Custom Numerical Keyboard inside Otp Dialog
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("Clear", "0", "⌫")
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (row in rows) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                for (key in row) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF2C2F36))
                                            .clickable {
                                                when (key) {
                                                    "Clear" -> {
                                                        while(otpBuffer.isNotEmpty()) {
                                                            viewModel.deleteOtpLastDigit()
                                                        }
                                                    }
                                                    "⌫" -> viewModel.deleteOtpLastDigit()
                                                    else -> {
                                                        if (otpBuffer.length < 6) {
                                                            viewModel.enterOtpDigit(key)
                                                        }
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = key,
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Cancel text link
                    Text(
                        text = "Cancel Connection Setup",
                        color = subTextGray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { viewModel.dismissOtpDialog() }
                            .padding(8.dp)
                    )
                }
            }
        }
    }

    // Modal 3: SUCCESSFUL RECEIPT DRAWER popup
    if (activeReceipt != null) {
        val receipt = activeReceipt!!
        Dialog(onDismissRequest = { viewModel.markReceiptDisplayed(false) }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1035)), // PhonePe Deep Purple theme
                border = BorderStroke(1.5.dp, Color(0xFF5F259F))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Check mark circle
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(successGreen.copy(alpha = 0.2f))
                            .border(2.dp, successGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Success tick",
                            tint = successGreen,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "PhonePe Gateway Success",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Payment Dispatched Securely",
                        color = Color.Cyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Divider(color = Color(0xFF33205B))

                    Spacer(modifier = Modifier.height(14.dp))

                    ReceiptItem(label = "Billed Service", value = receipt.accountName, txtColor = Color.White)
                    ReceiptItem(label = "Category Type", value = receipt.accountType, txtColor = Color.White)
                    ReceiptItem(label = "Paid Gross Amount", value = "₹" + String.format("%.2f", receipt.amount), txtColor = successGreen)
                    ReceiptItem(label = "PhonePe Order ID", value = receipt.transactionId, txtColor = Color.Yellow)
                    ReceiptItem(label = "PhonePe Ref ID", value = receipt.phonepeReferenceId, txtColor = subTextGray)
                    ReceiptItem(label = "Settled Timestamp", value = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(receipt.timestamp)), txtColor = subTextGray)

                    Spacer(modifier = Modifier.height(14.dp))

                    Divider(color = Color(0xFF33205B))

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { viewModel.markReceiptDisplayed(false) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5F259F)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Acknowledge Payment Receipt", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ConsentRow(
    title: String,
    description: String,
    isGranted: Boolean,
    onToggle: (Boolean) -> Unit,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = description,
                color = Color(0xFF8E9094),
                fontSize = 11.sp,
                lineHeight = 14.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Switch(
            checked = isGranted,
            onCheckedChange = { onToggle(it) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = Color(0xFF8E9094),
                uncheckedTrackColor = Color(0xFF2C2F36)
            ),
            modifier = Modifier.testTag("consent_switch_" + title.replace(" ", "_").lowercase())
        )
    }
}

@Composable
fun PaymentAccountCard(
    account: PaymentAccount,
    onPayNow: () -> Unit,
    onDelete: () -> Unit,
    isSyncEnabled: Boolean,
    accentColor: Color,
    cardColor: Color,
    dividerColor: Color,
    successGreen: Color
) {
    val isPaid = account.status == "PAID"
    val systemIcon = when (account.iconResName) {
        "wifi" -> Icons.Default.Wifi
        "phone" -> Icons.Default.PhoneAndroid
        "bolt" -> Icons.Default.Bolt
        "water" -> Icons.Default.WaterDrop
        "fire" -> Icons.Default.LocalFireDepartment
        "tv" -> Icons.Default.Tv
        else -> Icons.Default.Receipt
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, dividerColor, RoundedCornerShape(16.dp))
            .testTag("account_card_${account.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isPaid) successGreen.copy(alpha = 0.15f) else accentColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = systemIcon,
                            contentDescription = account.type,
                            tint = if (isPaid) successGreen else accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = account.name,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${account.type} • ${account.providerName}",
                            color = Color(0xFF8E9094),
                            fontSize = 11.sp
                        )
                    }
                }

                // Delete tiny button with ripple target
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("delete_btn_${account.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Utility",
                        tint = Color(0xFF8E9094).copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Divider(color = dividerColor)

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Amount Due",
                        color = Color(0xFF8E9094),
                        fontSize = 11.sp
                    )
                    Text(
                        text = if (isPaid) "Settled" else "₹" + String.format("%.2f", account.amountDue),
                        color = if (isPaid) successGreen else Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isPaid) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(successGreen.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Paid tick",
                                tint = successGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "PAID",
                                color = successGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Due: " + account.dueDate,
                            color = Color(0xFFFFAB00),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = onPayNow,
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(30.dp)
                                .testTag("pay_button_${account.id}")
                        ) {
                            Text(
                                text = "Pay via PhonePe",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OperationSnackBanner(
    status: String?,
    onDismiss: () -> Unit,
    oxygenRed: Color,
    successGreen: Color,
    warningGold: Color
) {
    if (status == null) return

    val message = when (status) {
        "PAYMENTS_YIELD_SUCCESS" -> "✓ Sync Successful: Pulled the latest ledger packets from PhonePe secure cloud."
        "PAYMENTS_YIELD_FAILED" -> "✗ Sync Blocked: Ensure synchronization consent is authorized first."
        "TRANSACTION_DENIED_NO_CONSENT" -> "⚡ Payment Blocked: Consent is required before firing transactions."
        "TRANSACTION_DENIED_SECURITY" -> "✗ Security Exception: Payment denied on this OnePlus device."
        "TRANSACTION_SUCCESS" -> "✓ Payment executed successfully. View PhonePe order receipt above."
        else -> "Notice: Operation status changed."
    }

    val bannerColor = when {
        status.contains("SUCCESS") -> successGreen
        status.contains("FAILED") || status.contains("DENIED") -> oxygenRed
        else -> warningGold
    }

    LaunchedEffect(status) {
        kotlinx.coroutines.delay(4000)
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bannerColor)
            .clickable { onDismiss() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun AddPaymentDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, Double, Int) -> Unit,
    oxygenRed: Color,
    backgroundSlate: Color,
    cardSlate: Color,
    whiteText: Color,
    grayText: Color
) {
    var type by remember { mutableStateOf("Broadband") }
    var customType by remember { mutableStateOf("") }
    var showCustomTypeField by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("") }
    var accountNo by remember { mutableStateOf("") }
    var amountString by remember { mutableStateOf("") }
    var offsetDaysString by remember { mutableStateOf("7") }

    val categories = listOf("Broadband", "Mobile Phone", "Electricity", "Water", "Gas", "DTH", "Other (Custom Service/App)")
    var dropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = cardSlate),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("add_account_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Add Utility Record",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Introduce a dynamic billing stream directly matching OxygenOS specifications.",
                    fontSize = 11.sp,
                    color = grayText
                )

                // Category selection dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { dropdownExpanded = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Type: $type", color = Color.White, fontSize = 13.sp)
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.background(cardSlate)
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat, color = Color.White) },
                                onClick = {
                                    type = cat
                                    showCustomTypeField = cat.contains("Other")
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Dynamic Secure Gateway and Custom Field flexibility
                Card(
                    colors = CardDefaults.cardColors(containerColor = oxygenRed.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, oxygenRed.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Shield",
                            tint = oxygenRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Note: You can register any other payment app or custom recurring service. The final gateway process and secure settlement is always guided through PhonePe™.",
                            color = Color.White,
                            fontSize = 9.5.sp,
                            lineHeight = 13.sp
                        )
                    }
                }

                if (showCustomTypeField) {
                    OutlinedTextField(
                        value = customType,
                        onValueChange = { customType = it },
                        label = { Text("Enter Custom App/Service Type (e.g. GYM)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = oxygenRed,
                            unfocusedLabelColor = grayText,
                            focusedBorderColor = oxygenRed,
                            unfocusedBorderColor = grayText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_custom_type"),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name (e.g. Broadband Office)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = oxygenRed,
                        unfocusedLabelColor = grayText,
                        focusedBorderColor = oxygenRed,
                        unfocusedBorderColor = grayText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_account_name"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = provider,
                    onValueChange = { provider = it },
                    label = { Text("Service Provider (e.g. BESCOM)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = oxygenRed,
                        unfocusedLabelColor = grayText,
                        focusedBorderColor = oxygenRed,
                        unfocusedBorderColor = grayText
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("input_provider"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = accountNo,
                    onValueChange = { accountNo = it },
                    label = { Text("Subscriber ID / Consumer ID") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = oxygenRed,
                        unfocusedLabelColor = grayText,
                        focusedBorderColor = oxygenRed,
                        unfocusedBorderColor = grayText
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("input_account_no"),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = amountString,
                        onValueChange = { amountString = it },
                        label = { Text("Amount Due (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = oxygenRed,
                            unfocusedLabelColor = grayText,
                            focusedBorderColor = oxygenRed,
                            unfocusedBorderColor = grayText
                        ),
                        modifier = Modifier.weight(1f).testTag("input_amount"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = offsetDaysString,
                        onValueChange = { offsetDaysString = it },
                        label = { Text("Due in (Days)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = oxygenRed,
                            unfocusedLabelColor = grayText,
                            focusedBorderColor = oxygenRed,
                            unfocusedBorderColor = grayText
                        ),
                        modifier = Modifier.weight(1f).testTag("input_due_days"),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Discard", color = grayText)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val finalAmt = amountString.toDoubleOrNull() ?: 0.0
                            val finalDays = offsetDaysString.toIntOrNull() ?: 7
                            val finalType = if (showCustomTypeField && customType.isNotBlank()) customType else type
                            if (name.isNotBlank() && provider.isNotBlank()) {
                                onAdd(finalType, name, provider, accountNo, finalAmt, finalDays)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = oxygenRed),
                        modifier = Modifier.testTag("confirm_add_account")
                    ) {
                        Text("Add Account", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptItem(label: String, value: String, txtColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color(0xFFA592C4), fontSize = 11.sp)
        Text(
            text = value,
            color = txtColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 160.dp)
        )
    }
}

// Simple dynamic modifiers
fun Modifier.verticalScrollEnabled() = this // Placeholder

@Composable
fun InteractiveAnalyticsDashboard(
    viewModel: PaySyncViewModel,
    accounts: List<PaymentAccount>,
    transactions: List<PaymentTransaction>,
    primaryColor: Color,
    accentColor: Color,
    cardSlate: Color,
    dividerSlate: Color,
    subTextGray: Color,
    successGreen: Color,
    warningGold: Color
) {
    var activeTab by remember { mutableStateOf(0) } // 0: Pending Outstanding, 1: Spend Trends (Historical), 2: AI Predictions

    val unpaid = accounts.filter { it.status == "UNPAID" || it.status == "OVERDUE" }
    val totalOutstanding = unpaid.sumOf { it.amountDue }

    val totalPaid = transactions.sumOf { it.amount }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cardSlate)
            .border(BorderStroke(1.dp, dividerSlate), RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .background(cardSlate)
                .padding(20.dp)
        ) {
            // Dashboard Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(primaryColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PieChart,
                            contentDescription = "Analytics Hub",
                            tint = primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Analytics Dashboard",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Outstanding Bills & Spending Trends",
                            color = subTextGray,
                            fontSize = 11.sp
                        )
                    }
                }

                // Interactive Toggle
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(dividerSlate)
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeTab == 0) primaryColor else Color.Transparent)
                            .clickable { activeTab = 0 }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Bills",
                            color = if (activeTab == 0) Color.White else subTextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeTab == 1) primaryColor else Color.Transparent)
                            .clickable { activeTab = 1 }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Trends",
                            color = if (activeTab == 1) Color.White else subTextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeTab == 2) primaryColor else Color.Transparent)
                            .clickable { activeTab = 2 }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "AI Predict",
                            color = if (activeTab == 2) Color.White else subTextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (activeTab == 0) {
                // TAB 0: OUTSTANDING BILLS BREAKDOWN
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Total Outstanding Balance",
                            color = subTextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "₹${String.format("%,.2f", totalOutstanding)}",
                            color = if (totalOutstanding > 0) warningGold else successGreen,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "${unpaid.size} pending payment obligations",
                            color = subTextGray,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    // Circular Donut Progress Ring Center
                    Box(
                        modifier = Modifier.size(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (unpaid.isEmpty()) {
                            // Empty state: verified fully paid
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(successGreen.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "No outstanding",
                                    tint = successGreen,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        } else {
                            // Group and draw Donut Slice segments
                            val breakdownMap = unpaid.groupBy { it.type }
                                .mapValues { entry -> entry.value.sumOf { it.amountDue } }

                            Canvas(modifier = Modifier.size(80.dp)) {
                                var startAngle = -90f
                                breakdownMap.forEach { (type, amount) ->
                                    val sweepAngle = 360f * (amount.toFloat() / totalOutstanding.toFloat())
                                    drawArc(
                                        color = when (type.lowercase()) {
                                            "broadband" -> Color(0xFF2979FF)
                                            "mobile phone" -> Color(0xFF00E5FF)
                                            "electricity" -> Color(0xFFFFC400)
                                            "water" -> Color(0xFF00B0FF)
                                            "dth" -> Color(0xFFFF4081)
                                            "gas" -> Color(0xFFFF6E40)
                                            "insurance" -> Color(0xFFD500F9)
                                            else -> primaryColor
                                        },
                                        startAngle = startAngle,
                                        sweepAngle = sweepAngle,
                                        useCenter = false,
                                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    startAngle += sweepAngle
                                }
                            }
                            
                            // Center circle label
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${breakdownMap.size}",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Categories",
                                    color = subTextGray,
                                    fontSize = 8.sp
                                )
                            }
                        }
                    }
                }

                if (unpaid.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = dividerSlate.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "OUTSTANDING CATEGORY DISPERSION",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Show list of categories with inline miniature progress indicators
                    val categoryGroups = unpaid.groupBy { it.type }
                    categoryGroups.forEach { (type, items) ->
                        val amt = items.sumOf { it.amountDue }
                        val pct = (amt / totalOutstanding).toFloat()
                        val color = when (type.lowercase()) {
                            "broadband" -> Color(0xFF2979FF)
                            "mobile phone" -> Color(0xFF00E5FF)
                            "electricity" -> Color(0xFFFFC400)
                            "water" -> Color(0xFF00B0FF)
                            "dth" -> Color(0xFFFF4081)
                            "gas" -> Color(0xFFFF6E40)
                            "insurance" -> Color(0xFFD500F9)
                            else -> primaryColor
                        }

                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = type,
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = "₹${String.format("%,.2f", amt)} (${(pct * 100).toInt()}%)",
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { pct },
                                color = color,
                                trackColor = dividerSlate,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(2.5.dp))
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(successGreen.copy(alpha = 0.12f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Zero bills due",
                            tint = successGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Excellent: All outstanding utilities paid in full. There are no remaining liabilities due at this hour.",
                            color = successGreen,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            } else if (activeTab == 1) {
                // TAB 1: SPENDING TRENDLINES & HISTORICAL STATEMENTS
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "Settled Spending Volume",
                                color = subTextGray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "₹${String.format("%,.2f", totalPaid)}",
                                color = successGreen,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Based on ${transactions.size} PhonePe imports",
                                color = subTextGray,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        // Spark icon or trend direction representation
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(successGreen.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = "Trending Up",
                                tint = successGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (transactions.isEmpty()) {
                        // Empty trends state
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(dividerSlate.copy(alpha = 0.4f))
                                .border(1.dp, dividerSlate, RoundedCornerShape(16.dp))
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.QueryStats,
                                contentDescription = "No data",
                                tint = subTextGray,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Historical Ledger Empty",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Link your PhonePe account above and tap 'Import Payment History Ledger' to visualize real-time spending trends in this timeline.",
                                color = subTextGray,
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp).padding(top = 2.dp)
                            )
                        }
                    } else {
                        // Drawing modern glowing line chart of spending timeline
                        Text(
                            text = "CHRONOLOGICAL TRANSACTION TRENDLINE (₹)",
                            color = primaryColor,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        val sortedTxns = remember(transactions) { transactions.sortedBy { it.timestamp } }
                        val minTime = sortedTxns.first().timestamp
                        val maxTime = sortedTxns.last().timestamp
                        val maxAmt = remember(transactions) { (transactions.maxOfOrNull { it.amount } ?: 1.0) * 1.15 } // 15% headroom
                        val timeRange = if (maxTime == minTime) 1L else (maxTime - minTime)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .border(1.dp, dividerSlate, RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val width = size.width
                                val height = size.height

                                val padL = 36.dp.toPx()
                                val padR = 36.dp.toPx()
                                val padT = 16.dp.toPx()
                                val padB = 20.dp.toPx()

                                val graphW = width - padL - padR
                                val graphH = height - padT - padB

                                // Draw Y guide-lines (0%, 50%, 100%)
                                for (p in listOf(0f, 0.5f, 1f)) {
                                    val yGuide = padT + (1f - p) * graphH
                                    drawLine(
                                        color = dividerSlate.copy(alpha = 0.35f),
                                        start = Offset(padL, yGuide),
                                        end = Offset(width - padR, yGuide),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }

                                if (sortedTxns.size > 1) {
                                    val path = Path()
                                    val fillPath = Path()

                                    sortedTxns.forEachIndexed { idx, txn ->
                                        val pctX = (txn.timestamp - minTime).toFloat() / timeRange.toFloat()
                                        val pctY = (txn.amount / maxAmt).toFloat()

                                        val x = padL + pctX * graphW
                                        val y = padT + (1f - pctY) * graphH

                                        if (idx == 0) {
                                            path.moveTo(x, y)
                                            fillPath.moveTo(x, height - padB)
                                            fillPath.lineTo(x, y)
                                        } else {
                                            path.lineTo(x, y)
                                            fillPath.lineTo(x, y)
                                        }

                                        if (idx == sortedTxns.lastIndex) {
                                            fillPath.lineTo(x, height - padB)
                                            fillPath.close()
                                        }
                                    }

                                    // Draw glowing vertical gradient fill underneath path outline
                                    drawPath(
                                        path = fillPath,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(primaryColor.copy(alpha = 0.25f), Color.Transparent),
                                            startY = padT,
                                            endY = height - padB
                                        )
                                    )

                                    // Draw the path outline stroke
                                    drawPath(
                                        path = path,
                                        color = primaryColor,
                                        style = Stroke(
                                            width = 2.5.dp.toPx(),
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )

                                    // Draw Glowing Node Circles at indexes
                                    sortedTxns.forEach { txn ->
                                        val pctX = (txn.timestamp - minTime).toFloat() / timeRange.toFloat()
                                        val pctY = (txn.amount / maxAmt).toFloat()

                                        val x = padL + pctX * graphW
                                        val y = padT + (1f - pctY) * graphH

                                        // Halo glow rings
                                        drawCircle(
                                            color = primaryColor.copy(alpha = 0.35f),
                                            radius = 6.dp.toPx(),
                                            center = Offset(x, y)
                                        )
                                        // Core nodes
                                        drawCircle(
                                            color = Color.White,
                                            radius = 2.5.dp.toPx(),
                                            center = Offset(x, y)
                                        )
                                    }
                                } else if (sortedTxns.size == 1) {
                                    // Handle single point gracefully
                                    val txn = sortedTxns.first()
                                    val pctY = (txn.amount / maxAmt).toFloat()
                                    val x = padL + graphW / 2
                                    val y = padT + (1f - pctY) * graphH

                                    // Single centered node
                                    drawCircle(
                                        color = primaryColor,
                                        radius = 6.dp.toPx(),
                                        center = Offset(x, y)
                                    )
                                    drawCircle(
                                        color = Color.White,
                                        radius = 3.dp.toPx(),
                                        center = Offset(x, y)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Labels for axis
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val startLabel = java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault()).format(java.util.Date(minTime))
                            val endLabel = java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault()).format(java.util.Date(maxTime))
                            Text(
                                text = "Start: $startLabel",
                                color = subTextGray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Spending peaks at ₹${String.format("%.0f", transactions.maxOfOrNull { it.amount } ?: 0.0)}",
                                color = subTextGray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "End: ${endLabel}",
                                color = subTextGray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else if (activeTab == 2) {
                    // TAB 2: AI SPENDING PREDICTION ENGINE
                    val prediction by viewModel.spendingPrediction.collectAsState()
                    val isAILoading by viewModel.predictiveAILoading.collectAsState()
                    val budgetThreshold by viewModel.budgetThreshold.collectAsState()

                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (isAILoading) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(dividerSlate.copy(alpha = 0.4f))
                                    .border(1.dp, dividerSlate, RoundedCornerShape(16.dp))
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(
                                    color = primaryColor,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("ai_predictive_loader")
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Running AI Spending Projection...",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Scanning outstanding bill patterns, tracking payment frequencies, and querying secure LLM sandbox...",
                                    color = subTextGray,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 4.dp)
                                )
                            }
                        } else if (prediction == null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(dividerSlate.copy(alpha = 0.3f))
                                    .border(1.dp, dividerSlate, RoundedCornerShape(16.dp))
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(primaryColor.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = "AI Assistant",
                                        tint = primaryColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Quantic Predictive Modeling",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Execute a localized or Gemini-powered secure predictive forecast across bills, category risk channels, and digital savings opportunities.",
                                    color = subTextGray,
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 2.dp, bottom = 16.dp)
                                )
                                Button(
                                    onClick = { viewModel.runPredictiveSpendingAI() },
                                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                        .testTag("action_run_predictive_ai_btn"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Load AI Spending Projections", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            val pred = prediction!!
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Prediction summary total card
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(primaryColor.copy(alpha = 0.1f))
                                        .border(1.dp, primaryColor.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Next Month Predicted Total",
                                            color = subTextGray,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "₹${String.format("%,.2f", pred.projectedTotal)}",
                                            color = if (pred.projectedTotal > budgetThreshold) warningGold else successGreen,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(dividerSlate)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (pred.projectedTotal > budgetThreshold) "OVER BUDGET" else "SAFE",
                                            color = if (pred.projectedTotal > budgetThreshold) warningGold else successGreen,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Category-wise progress list
                                Text(
                                    text = "CATEGORY OUTFLOW PROJECTIONS",
                                    color = primaryColor,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                pred.projectedCategorySpending.forEach { (cat, amt) ->
                                    val fraction = if (pred.projectedTotal > 0) (amt / pred.projectedTotal).toFloat() else 0f
                                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = cat, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                            Text(
                                                text = "₹${String.format("%,.1f", amt)} (${(fraction * 100).toInt()}%)",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { fraction },
                                            color = when(cat.lowercase()) {
                                                "electricity" -> warningGold
                                                "broadband" -> Color(0xFF2979FF)
                                                "mobile phone" -> Color(0xFF00E5FF)
                                                else -> accentColor
                                            },
                                            trackColor = dividerSlate,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(2.5.dp))
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = dividerSlate.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(10.dp))

                                // Threat/Risks panel
                                Text(
                                    text = "🔮 DYNAMIC RISK VECTORS & THREAT ANALYSIS",
                                    color = Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                pred.risks.forEach { risk ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(text = "•", color = warningGold, fontSize = 12.sp, modifier = Modifier.padding(end = 6.dp))
                                        Text(text = risk, color = subTextGray, fontSize = 10.5.sp, lineHeight = 13.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Saving opportunity recommendations
                                Text(
                                    text = "💡 COST-OPTIMIZATION INSIGHTS",
                                    color = Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                pred.savings.forEach { saving ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(text = "•", color = successGreen, fontSize = 12.sp, modifier = Modifier.padding(end = 6.dp))
                                        Text(text = saving, color = subTextGray, fontSize = 10.5.sp, lineHeight = 13.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Model Badge
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(dividerSlate.copy(alpha = 0.4f))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Engine: ${pred.modelType}",
                                        color = subTextGray,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "RE-RUN FORECAST",
                                        color = accentColor,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier
                                            .clickable { viewModel.runPredictiveSpendingAI() }
                                            .testTag("action_re_run_ai_btn")
                                    )
                                }
                            }
                        }
                    }
                }
        }
    }
}
