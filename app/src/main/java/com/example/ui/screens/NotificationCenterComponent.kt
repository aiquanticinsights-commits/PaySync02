package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.draw.scale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PaymentAccount
import com.example.data.model.PaymentTransaction
import com.example.ui.viewmodel.PaySyncViewModel
import java.text.SimpleDateFormat
import java.util.*

enum class AlertStatus {
    OVERDUE,
    DUE_TODAY,
    DUE_SOON,
    PENDING,
    PAID
}

data class BillAlert(
    val account: PaymentAccount,
    val daysRemaining: Int,
    val status: AlertStatus
)

fun calculateDaysRemaining(dueDateStr: String): Int {
    return try {
        val sdf = SimpleDateFormat("MMMM d, yyyy", Locale.US)
        val dueDate = sdf.parse(dueDateStr) ?: return -999
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dueCal = Calendar.getInstance().apply {
            time = dueDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMs = dueCal.timeInMillis - todayCal.timeInMillis
        (diffMs / (24 * 60 * 60 * 1000)).toInt()
    } catch (e: Exception) {
        -999
    }
}

fun exportBillsToCsv(context: Context, accounts: List<PaymentAccount>, transactions: List<PaymentTransaction>) {
    val builder = StringBuilder()
    builder.append("=========================================\n")
    builder.append("   PAYSYNC SECURE SYSTEM - BILL LEDGER   \n")
    builder.append("=========================================\n")
    builder.append("Generated On: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}\n")
    builder.append("Device Status: Local Enclave Key Safe Active\n\n")
    
    builder.append("--- ACTIVE RECURRING BILLS INDEX ---\n")
    builder.append("ID, Type, Name, Provider, Account Number, Amount Due, Due Date, Status\n")
    accounts.forEach { acc ->
        builder.append("${acc.id}, \"${acc.type}\", \"${acc.name}\", \"${acc.providerName}\", \"${acc.accountNumber}\", ₹${acc.amountDue}, \"${acc.dueDate}\", \"${acc.status}\"\n")
    }
    
    builder.append("\n--- SYNCED TRANSACTION LEDGER HISTORY ---\n")
    builder.append("TXN ID, Account ID, Type, Recipient Name, AmountPaid, Timestamp, Status, PhonePe Master Ref\n")
    transactions.forEach { txn ->
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(txn.timestamp))
        builder.append("\"${txn.transactionId}\", ${txn.accountId}, \"${txn.accountType}\", \"${txn.accountName}\", ₹${txn.amount}, \"$dateStr\", \"${txn.status}\", \"${txn.phonepeReferenceId}\"\n")
    }
    
    val textToSend = builder.toString()
    
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, textToSend)
        putExtra(Intent.EXTRA_SUBJECT, "PaySync Bill Export Report")
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Export Bill Report via")
    context.startActivity(shareIntent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InteractiveNotificationAndAlertsCenter(
    viewModel: PaySyncViewModel,
    accounts: List<PaymentAccount>,
    transactions: List<PaymentTransaction>,
    primaryColor: Color,
    accentColor: Color,
    cardSlate: Color,
    dividerSlate: Color,
    subTextGray: Color,
    successGreen: Color,
    warningGold: Color,
    isDarkMode: Boolean,
    txtPrimary: Color
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    
    val budgetThreshold by viewModel.budgetThreshold.collectAsState()
    val paymentHistoryAlert by viewModel.paymentHistoryAlert.collectAsState()
    val snoozedAccountIds by viewModel.snoozedAccountIds.collectAsState()
    
    // Convert active accounts list to structured list of upcoming payment alerts and computed states
    val alerts = remember(accounts) {
        accounts.map { account ->
            val daysRemaining = calculateDaysRemaining(account.dueDate)
            val alertStatus = when {
                account.status == "PAID" -> AlertStatus.PAID
                daysRemaining < 0 -> AlertStatus.OVERDUE
                daysRemaining == 0 -> AlertStatus.DUE_TODAY
                daysRemaining <= 5 -> AlertStatus.DUE_SOON
                else -> AlertStatus.PENDING
            }
            BillAlert(
                account = account,
                daysRemaining = daysRemaining,
                status = alertStatus
            )
        }
    }

    val filteredAlerts = remember(alerts, searchQuery) {
        if (searchQuery.isBlank()) {
            alerts
        } else {
            alerts.filter { alert ->
                alert.account.name.contains(searchQuery, ignoreCase = true) ||
                alert.account.type.contains(searchQuery, ignoreCase = true) ||
                alert.account.providerName.contains(searchQuery, ignoreCase = true) ||
                alert.status.name.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    // Metrics for Alert Dashboard header
    val criticalCount = remember(alerts) {
        alerts.count { it.status == AlertStatus.OVERDUE || it.status == AlertStatus.DUE_TODAY || it.status == AlertStatus.DUE_SOON }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardSlate)
            .border(1.dp, dividerSlate, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // Center Header Title Section
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Alerts Hub icon",
                    tint = if (criticalCount > 0) primaryColor else successGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Smart Alerts & Bill Center",
                    color = txtPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // Critical count chip indicator
            if (criticalCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(primaryColor)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$criticalCount ALERTS",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = "ALL CLEAR",
                    color = successGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Calculates upcoming bill cycles in real-time, alerts on overdue streams, and exports standard statement index.",
            color = subTextGray,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Search Bar and Export buttons Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search bills & alert types...", fontSize = 11.sp, color = subTextGray) },
                singleLine = true,
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear Search", tint = subTextGray, modifier = Modifier.size(16.dp))
                        }
                    } else {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = subTextGray, modifier = Modifier.size(16.dp))
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = if (isDarkMode) Color(0xFF0F1012) else Color(0xFFF1F3F5),
                    unfocusedContainerColor = if (isDarkMode) Color(0xFF131518) else Color(0xFFF4F6F8),
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = txtPrimary,
                    unfocusedTextColor = txtPrimary
                ),
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("bill_alert_search_input")
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Export Bills to Share sheet Button
            IconButton(
                onClick = { exportBillsToCsv(context, accounts, transactions) },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = primaryColor,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .testTag("action_export_bills_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Export and share bills ledger database file",
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 1. PAYMENT HISTORY ALERT GLOWING BANNER
        if (paymentHistoryAlert != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.12f))
                    .border(1.dp, accentColor, RoundedCornerShape(12.dp))
                    .padding(12.dp)
                    .testTag("payment_history_alert_banner")
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Receipt,
                                contentDescription = "History match verify flag",
                                tint = accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "LATEST LEDGER UPDATE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = accentColor,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = paymentHistoryAlert ?: "",
                                fontSize = 11.sp,
                                color = txtPrimary,
                                lineHeight = 14.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = { viewModel.dismissPaymentHistoryAlert() },
                        modifier = Modifier
                            .size(24.dp)
                            .testTag("dismiss_history_alert_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss notification banner",
                            tint = subTextGray,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // 2. BUDGET THRESHOLD METRIC CALCULATION & ALERTS
        val totalPendingOutstanding = remember(accounts) {
            accounts.filter { it.status == "UNPAID" || it.status == "OVERDUE" }.sumOf { it.amountDue }
        }
        val isThresholdExceeded = totalPendingOutstanding > budgetThreshold

        if (isThresholdExceeded) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(primaryColor.copy(alpha = 0.12f))
                    .border(1.5.dp, primaryColor, RoundedCornerShape(12.dp))
                    .padding(12.dp)
                    .testTag("budget_threshold_alert_card")
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Budget Exceeded Exclamation Indicator",
                        tint = primaryColor,
                        modifier = Modifier
                            .size(20.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "CRITICAL OUTSTANDING BILLS WARNING",
                            color = primaryColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Your outstanding recurring bills (₹${String.format(Locale.US, "%.2f", totalPendingOutstanding)}) exceed your configured monthly safety threshold limit of ₹${String.format(Locale.US, "%.2f", budgetThreshold)}! Pay bills to secure compliance.",
                            color = txtPrimary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // 3. INTERACTIVE BUDGET LIMIT SETTINGS SLIDER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isDarkMode) Color(0xFF131518) else Color(0xFFF9FAFB))
                .border(1.dp, dividerSlate.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Configure Budget Warning Threshold",
                    color = txtPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "₹${String.format(Locale.US, "%.0f", budgetThreshold)}",
                    color = if (isThresholdExceeded) primaryColor else successGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.testTag("budget_threshold_display_value")
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            
            Slider(
                value = budgetThreshold.toFloat(),
                onValueChange = { viewModel.setBudgetThreshold(it.toDouble()) },
                valueRange = 1000f..10000f,
                steps = 9,
                colors = SliderDefaults.colors(
                    activeTrackColor = if (isThresholdExceeded) primaryColor else successGreen,
                    inactiveTrackColor = dividerSlate,
                    thumbColor = if (isThresholdExceeded) primaryColor else successGreen
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("budget_threshold_slider_control")
            )
            
            Text(
                text = "Adjust threshold limit to flag high aggregates. Safe limit (₹1000 - ₹10,000). Current status: ${if (isThresholdExceeded) "THRESHOLD EXCEEDED ⚠️" else "OUTSTANDING WITHIN SAFE BUDGET LIMITS ✅"}",
                color = subTextGray,
                fontSize = 9.sp,
                lineHeight = 12.sp
            )
        }

        // 4. SMART NOTIFICATION PREDICTIONS ENGINE BLOCK
        val upcomingUnpaidAlerts = remember(alerts, snoozedAccountIds) {
            alerts.filter { it.status != AlertStatus.PAID && !snoozedAccountIds.contains(it.account.id) }
        }

        if (upcomingUnpaidAlerts.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDarkMode) Color(0xFF131518) else Color(0xFFF9FAFB))
                    .border(1.dp, dividerSlate.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
                    .testTag("smart_reminders_predictions_desk")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "AI intelligence predictions icon",
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Smart PaySync Insights & Predictions",
                        color = txtPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                upcomingUnpaidAlerts.take(3).forEach { alert ->
                    val predictionText = when {
                        alert.status == AlertStatus.OVERDUE -> 
                            "⚠️ RISK: ${alert.account.name} is PAST DUE. Service suspension predicted if not settled within 48 hours."
                        alert.daysRemaining <= 2 ->
                            "⚡ IMMEDIATE: ${alert.account.name} payment contract is ending in ${alert.daysRemaining} days. AutoPay recommended."
                        else ->
                            "📈 ANALYTICS: ${alert.account.name} is due in ${alert.daysRemaining} days. Normal rate cycle predicted."
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .padding(top = 5.dp)
                                .clip(CircleShape)
                                .background(if (alert.status == AlertStatus.OVERDUE) primaryColor else warningGold)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = predictionText,
                            color = txtPrimary.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Alarms and Alerts Stream
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (filteredAlerts.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = "No alerts found",
                            tint = subTextGray.copy(alpha = 0.5f),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No matching bills or alerts found." else "No pending alarm streams.",
                            color = subTextGray,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                filteredAlerts.forEach { alert ->
                    AlertItemRow(
                        alert = alert,
                        viewModel = viewModel,
                        primaryColor = primaryColor,
                        accentColor = accentColor,
                        dividerSlate = dividerSlate,
                        subTextGray = subTextGray,
                        successGreen = successGreen,
                        warningGold = warningGold,
                        isDarkMode = isDarkMode,
                        txtPrimary = txtPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun AlertItemRow(
    alert: BillAlert,
    viewModel: PaySyncViewModel,
    primaryColor: Color,
    accentColor: Color,
    dividerSlate: Color,
    subTextGray: Color,
    successGreen: Color,
    warningGold: Color,
    isDarkMode: Boolean,
    txtPrimary: Color
) {
    val account = alert.account

    val snoozedAccountIds by viewModel.snoozedAccountIds.collectAsState()
    val customAlarms by viewModel.customAlarms.collectAsState()
    val isSnoozed = snoozedAccountIds.contains(account.id)
    val registeredAlarm = customAlarms[account.id]

    val (originalBadgeText, badgeBg, badgeTextColor) = when (alert.status) {
        AlertStatus.OVERDUE -> Triple(
            "OVERDUE",
            primaryColor.copy(alpha = 0.15f),
            primaryColor
        )
        AlertStatus.DUE_TODAY -> Triple(
            "DUE TODAY",
            warningGold.copy(alpha = 0.15f),
            warningGold
        )
        AlertStatus.DUE_SOON -> Triple(
            "DUE SOON (${alert.daysRemaining}d)",
            warningGold.copy(alpha = 0.1f),
            warningGold
        )
        AlertStatus.PENDING -> Triple(
            "IN STRIDE (${alert.daysRemaining}d)",
            subTextGray.copy(alpha = 0.15f),
            txtPrimary.copy(alpha = 0.8f)
        )
        AlertStatus.PAID -> Triple(
            "PAID 🎉",
            successGreen.copy(alpha = 0.15f),
            successGreen
        )
    }

    val badgeText = if (isSnoozed) "$originalBadgeText (SNOOZED 💤)" else originalBadgeText

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDarkMode) Color(0xFF131518) else Color(0xFFF9FAFB))
            .border(
                width = 1.dp,
                color = if (alert.status == AlertStatus.OVERDUE) primaryColor.copy(alpha = 0.3f) else dividerSlate.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Category icon mini helper
                    val categoryIcon = when (account.type.lowercase()) {
                        "broadband" -> Icons.Default.Wifi
                        "mobile phone" -> Icons.Default.PhoneAndroid
                        "electricity" -> Icons.Default.Bolt
                        "water" -> Icons.Default.WaterDrop
                        else -> Icons.Default.Receipt
                    }
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = account.type,
                        tint = if (alert.status == AlertStatus.OVERDUE) primaryColor else accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = account.name,
                        color = txtPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${account.providerName} • Due date: ${account.dueDate}",
                    color = subTextGray,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Amount or Badge Column
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (alert.status == AlertStatus.PAID) "₹0.00" else "₹${String.format(Locale.US, "%.2f", account.amountDue)}",
                    color = txtPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(badgeBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = badgeTextColor,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Recurring Bill Toggle Support
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = dividerSlate.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (account.autoPayEnabled) Icons.Default.Sync else Icons.Default.Refresh,
                    contentDescription = "Recurring schedule mode indicator",
                    tint = if (account.autoPayEnabled) successGreen else subTextGray,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "Recurring AutoPay Subscription",
                        color = txtPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (account.autoPayEnabled) "Auto-debited via PhonePe Register" else "Manual settlement on due date",
                        color = subTextGray,
                        fontSize = 9.sp
                    )
                }
            }
            
            Switch(
                checked = account.autoPayEnabled,
                onCheckedChange = { viewModel.toggleAccountAutoPay(account) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = successGreen,
                    checkedTrackColor = successGreen.copy(alpha = 0.3f),
                    uncheckedThumbColor = subTextGray,
                    uncheckedTrackColor = dividerSlate.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .scale(0.85f)
                    .testTag("recurring_toggle_switch_${account.id}")
            )
        }

        // Smart Payment Reminders segment: Snooze & Custom Alarms control panel
        if (alert.status != AlertStatus.PAID) {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = dividerSlate.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = if (isSnoozed) Icons.Default.Snooze else Icons.Default.Alarm,
                        contentDescription = "Notification reminder config icon",
                        tint = if (isSnoozed) warningGold else accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = if (isSnoozed) "Reminder Snoozed" else if (registeredAlarm != null) "Active System Alarm" else "Configure Smart Reminder",
                            color = txtPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isSnoozed) "Quieted for 24 hours" else if (registeredAlarm != null) "Simulated OxygenOS alarm set for $registeredAlarm" else "Notifies 3 days prior",
                            color = subTextGray,
                            fontSize = 9.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Snooze action button
                    IconButton(
                        onClick = { viewModel.snoozeAccount(account.id, account.name) },
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("action_snooze_btn_${account.id}")
                    ) {
                        Icon(
                            imageVector = if (isSnoozed) Icons.Default.Snooze else Icons.Default.NotificationsActive,
                            contentDescription = "Snooze current notification stream",
                            tint = if (isSnoozed) warningGold else subTextGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Alarm scheduling button (Toggles through Morning alarm, Evening alarm, and None)
                    IconButton(
                        onClick = {
                            val nextAlarm = when (registeredAlarm) {
                                null -> "09:00 AM"
                                "09:00 AM" -> "07:30 PM"
                                else -> null
                            }
                            if (nextAlarm != null) {
                                viewModel.configureUtilityAlarm(account.id, account.name, nextAlarm)
                            } else {
                                viewModel.removeUtilityAlarm(account.id, account.name)
                            }
                        },
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("action_alarm_schedule_btn_${account.id}")
                    ) {
                        Icon(
                            imageVector = if (registeredAlarm != null) Icons.Default.AlarmOn else Icons.Default.AlarmAdd,
                            contentDescription = "Toggle alarm schedule settings",
                            tint = if (registeredAlarm != null) successGreen else subTextGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Row of action drawer buttons to mark bills / process payment
        if (alert.status != AlertStatus.PAID) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = dividerSlate.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Secondary Button - Mark as Paid (Manual)
                Button(
                    onClick = { viewModel.markAccountAsPaid(account) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = successGreen.copy(alpha = 0.15f),
                        contentColor = successGreen
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("alert_mark_paid_btn_${account.id}")
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Tick", modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mark Paid", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Primary Button - Simulated Gateway Pay Now
                Button(
                    onClick = { viewModel.payBill(account) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryColor,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("alert_pay_now_btn_${account.id}")
                ) {
                    Icon(Icons.Default.Payment, contentDescription = "Debit card", modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pay Now", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
