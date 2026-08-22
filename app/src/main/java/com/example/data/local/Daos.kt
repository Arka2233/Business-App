package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AuditLogEntry
import com.example.data.model.CustomerOrder
import com.example.data.model.ExtrusionBatch
import com.example.data.model.PipeProduct
import com.example.data.model.SalarySlip
import com.example.data.model.SalesInvoice
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY category ASC, diameterMm ASC")
    fun getAllProducts(): Flow<List<PipeProduct>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: String): PipeProduct?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<PipeProduct>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: PipeProduct)

    @Update
    suspend fun updateProduct(product: PipeProduct)

    @Query("UPDATE products SET pricePerMeter = :newPrice WHERE id = :id")
    suspend fun updateProductPrice(id: String, newPrice: Double)

    @Query("UPDATE products SET stockKharagpurMain = :kharagpur, stockKolkataHub = :kolkata, stockBasirhatHub = :basirhat, stockDurgapurWarehouse = :durgapur, stockSiliguriDepot = :siliguri WHERE id = :id")
    suspend fun updateProductStock(id: String, kharagpur: Int, kolkata: Int, basirhat: Int, durgapur: Int, siliguri: Int)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProduct(id: String)
}

@Dao
interface BatchDao {
    @Query("SELECT * FROM extrusion_batches ORDER BY timestamp DESC")
    fun getAllBatches(): Flow<List<ExtrusionBatch>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatches(batches: List<ExtrusionBatch>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: ExtrusionBatch)

    @Update
    suspend fun updateBatch(batch: ExtrusionBatch)

    @Query("UPDATE extrusion_batches SET status = :status WHERE batchId = :batchId")
    suspend fun updateBatchStatus(batchId: String, status: String)

    @Query("UPDATE extrusion_batches SET producedMeters = :produced, scrapKg = :scrap WHERE batchId = :batchId")
    suspend fun updateBatchOutput(batchId: String, produced: Double, scrap: Double)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<CustomerOrder>>

    @Query("SELECT * FROM orders WHERE customerEmail = :email OR customerPhone = :phone ORDER BY timestamp DESC")
    fun getOrdersForCustomer(email: String, phone: String): Flow<List<CustomerOrder>>

    @Query("SELECT * FROM orders WHERE orderId = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: String): CustomerOrder?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: CustomerOrder)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<CustomerOrder>)

    @Query("UPDATE orders SET orderStatus = :status WHERE orderId = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String)

    @Query("UPDATE orders SET currentLat = :lat, currentLng = :lng, etaMinutes = :eta WHERE orderId = :orderId")
    suspend fun updateDeliveryLocation(orderId: String, lat: Double, lng: Double, eta: Int)
}

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY timestamp DESC")
    fun getAllInvoices(): Flow<List<SalesInvoice>>

    @Query("SELECT * FROM invoices WHERE invoiceNumber = :invNumber LIMIT 1")
    suspend fun getInvoiceByNumber(invNumber: String): SalesInvoice?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: SalesInvoice)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoices(invoices: List<SalesInvoice>)
}

@Dao
interface SalarySlipDao {
    @Query("SELECT * FROM salary_slips ORDER BY paymentDate DESC, slipId DESC")
    fun getAllSalarySlips(): Flow<List<SalarySlip>>

    @Query("SELECT * FROM salary_slips WHERE employeeId = :employeeId ORDER BY paymentDate DESC")
    fun getSalarySlipsForEmployee(employeeId: String): Flow<List<SalarySlip>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalarySlips(slips: List<SalarySlip>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalarySlip(slip: SalarySlip)

    @Query("UPDATE salary_slips SET slipStatus = :status, paymentUtr = :utr WHERE slipId = :slipId")
    suspend fun updateSalarySlipStatus(slipId: String, status: String, utr: String)

    @Query("DELETE FROM salary_slips WHERE slipId = :slipId")
    suspend fun deleteSalarySlip(slipId: String)
}

@Dao
interface AuditDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 100")
    fun getRecentAuditLogs(): Flow<List<AuditLogEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntry)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AuditLogEntry>)
}
