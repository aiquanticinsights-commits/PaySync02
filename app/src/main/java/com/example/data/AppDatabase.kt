package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.PaymentAccountDao
import com.example.data.dao.SyncConsentDao
import com.example.data.dao.TransactionDao
import com.example.data.dao.BillSearchQueryDao
import com.example.data.model.PaymentAccount
import com.example.data.model.SyncConsent
import com.example.data.model.PaymentTransaction
import com.example.data.model.BillSearchQuery

@Database(
    entities = [PaymentAccount::class, SyncConsent::class, PaymentTransaction::class, BillSearchQuery::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun paymentAccountDao(): PaymentAccountDao
    abstract fun syncConsentDao(): SyncConsentDao
    abstract fun transactionDao(): TransactionDao
    abstract fun billSearchQueryDao(): BillSearchQueryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "paysync_secure_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
