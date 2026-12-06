package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.InvoiceEntity
import com.example.data.model.LogisticsConverters
import com.example.data.model.PorterExpenseEntity
import com.example.data.model.QuotationEntity
import com.example.data.model.ShipmentEntity

@Database(
    entities = [
        ShipmentEntity::class,
        QuotationEntity::class,
        InvoiceEntity::class,
        PorterExpenseEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(LogisticsConverters::class)
abstract class CargoPulseDatabase : RoomDatabase() {
    abstract fun logisticsDao(): LogisticsDao

    companion object {
        @Volatile
        private var INSTANCE: CargoPulseDatabase? = null

        fun getInstance(context: Context): CargoPulseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CargoPulseDatabase::class.java,
                    "cargopulse_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
