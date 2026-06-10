package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payment_accounts")
data class PaymentAccount(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String,               // "Broadband", "Mobile Phone", "Electricity", "Water", "DTH", "Gas", "Insurance"
    val name: String,               // e.g., "Airtel Fiber Broadband"
    val providerName: String,       // e.g., "Airtel", "BESCOM Karnataka", "Jio", "BWSSB Bengaluru"
    val accountNumber: String,       // e.g., consumer ID or subscriber ID
    val amountDue: Double,
    val dueDate: String,            // e.g. "June 15, 2026"
    val status: String,             // "UNPAID", "PAID", "OVERDUE"
    val lastSynced: Long,           // timestamp in milliseconds
    val autoPayEnabled: Boolean = false,
    val iconResName: String = ""    // descriptive string for finding suitable Material Icons (e.g. "wifi", "phone", "bolt", "water")
)

@Entity(tableName = "sync_consents")
data class SyncConsent(
    @PrimaryKey val consentType: String, // "PAYMENTS_SYNC", "BIOMETRIC_AUTH", "NOTIFICATIONS", "AUTOPAY_ENABLE"
    val isGranted: Boolean,
    val grantedAt: Long
)

@Entity(tableName = "payment_transactions")
data class PaymentTransaction(
    @PrimaryKey val transactionId: String, // e.g. "TXN-PHONEPE-9R-817291"
    val accountId: Int,
    val accountType: String,
    val accountName: String,
    val amount: Double,
    val timestamp: Long,
    val status: String,          // "SUCCESS", "PENDING", "FAILED"
    val phonepeReferenceId: String // "P9R20260608..."
)

@Entity(tableName = "bill_search_queries")
data class BillSearchQuery(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val queryKey: String,
    val timestamp: Long
)

