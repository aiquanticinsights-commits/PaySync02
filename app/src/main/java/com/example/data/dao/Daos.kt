package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.PaymentAccount
import com.example.data.model.SyncConsent
import com.example.data.model.PaymentTransaction
import com.example.data.model.BillSearchQuery
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentAccountDao {
    @Query("SELECT * FROM payment_accounts ORDER BY id ASC")
    fun getAllAccounts(): Flow<List<PaymentAccount>>

    @Query("SELECT * FROM payment_accounts WHERE id = :id LIMIT 1")
    suspend fun getAccountById(id: Int): PaymentAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: PaymentAccount): Long

    @Update
    suspend fun updateAccount(account: PaymentAccount)

    @Query("DELETE FROM payment_accounts WHERE id = :id")
    suspend fun deleteAccountById(id: Int)
}

@Dao
interface SyncConsentDao {
    @Query("SELECT * FROM sync_consents")
    fun getAllConsentsFlow(): Flow<List<SyncConsent>>

    @Query("SELECT * FROM sync_consents WHERE consentType = :consentType LIMIT 1")
    suspend fun getConsentByType(consentType: String): SyncConsent?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsent(consent: SyncConsent)

    @Query("DELETE FROM sync_consents WHERE consentType = :consentType")
    suspend fun deleteConsentByType(consentType: String)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM payment_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<PaymentTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: PaymentTransaction)
}

@Dao
interface BillSearchQueryDao {
    @Query("SELECT * FROM bill_search_queries ORDER BY timestamp DESC")
    fun getAllQueries(): Flow<List<BillSearchQuery>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuery(query: BillSearchQuery)

    @Query("DELETE FROM bill_search_queries WHERE id = :id")
    suspend fun deleteQueryById(id: Int)

    @Query("DELETE FROM bill_search_queries WHERE queryKey = :queryKey")
    suspend fun deleteQueryByKey(queryKey: String)

    @Query("DELETE FROM bill_search_queries")
    suspend fun clearAllQueries()
}
