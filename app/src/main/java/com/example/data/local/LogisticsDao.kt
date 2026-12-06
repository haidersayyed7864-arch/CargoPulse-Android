package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.InvoiceEntity
import com.example.data.model.PorterExpenseEntity
import com.example.data.model.QuotationEntity
import com.example.data.model.ShipmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LogisticsDao {

    // Shipments
    @Query("SELECT * FROM shipments ORDER BY createdAtMillis DESC")
    fun observeShipments(): Flow<List<ShipmentEntity>>

    @Query("SELECT COUNT(*) FROM shipments")
    suspend fun countShipments(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShipment(shipment: ShipmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShipments(shipments: List<ShipmentEntity>)

    @Update
    suspend fun updateShipment(shipment: ShipmentEntity)

    @Query("DELETE FROM shipments WHERE id = :id")
    suspend fun deleteShipment(id: Long)

    // Quotations
    @Query("SELECT * FROM quotations ORDER BY createdAtMillis DESC")
    fun observeQuotations(): Flow<List<QuotationEntity>>

    @Query("SELECT COUNT(*) FROM quotations")
    suspend fun countQuotations(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotation(quotation: QuotationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotations(quotations: List<QuotationEntity>)

    @Update
    suspend fun updateQuotation(quotation: QuotationEntity)

    @Query("DELETE FROM quotations WHERE id = :id")
    suspend fun deleteQuotation(id: Long)

    // Invoices (Billing)
    @Query("SELECT * FROM invoices ORDER BY createdAtMillis DESC")
    fun observeInvoices(): Flow<List<InvoiceEntity>>

    @Query("SELECT COUNT(*) FROM invoices")
    suspend fun countInvoices(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoices(invoices: List<InvoiceEntity>)

    @Update
    suspend fun updateInvoice(invoice: InvoiceEntity)

    @Query("DELETE FROM invoices WHERE id = :id")
    suspend fun deleteInvoice(id: Long)

    // Porter Expenses
    @Query("SELECT * FROM porter_expenses ORDER BY createdAtMillis DESC")
    fun observePorterExpenses(): Flow<List<PorterExpenseEntity>>

    @Query("SELECT COUNT(*) FROM porter_expenses")
    suspend fun countPorterExpenses(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPorterExpense(expense: PorterExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPorterExpenses(expenses: List<PorterExpenseEntity>)

    @Update
    suspend fun updatePorterExpense(expense: PorterExpenseEntity)

    @Query("DELETE FROM porter_expenses WHERE id = :id")
    suspend fun deletePorterExpense(id: Long)
}
