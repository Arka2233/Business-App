package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.populateInitialData
import com.example.data.model.AuditLogEntry
import com.example.data.model.CustomerOrder
import com.example.data.model.ExtrusionBatch
import com.example.data.model.PipeProduct
import com.example.data.model.SalarySlip
import com.example.data.model.SalesInvoice
import kotlinx.coroutines.flow.Flow

class KarmakarRepository(private val db: AppDatabase) {

    val allProducts: Flow<List<PipeProduct>> = db.productDao().getAllProducts()
    val allBatches: Flow<List<ExtrusionBatch>> = db.batchDao().getAllBatches()
    val allOrders: Flow<List<CustomerOrder>> = db.orderDao().getAllOrders()
    val allInvoices: Flow<List<SalesInvoice>> = db.invoiceDao().getAllInvoices()
    val allSalarySlips: Flow<List<SalarySlip>> = db.salarySlipDao().getAllSalarySlips()
    val recentAuditLogs: Flow<List<AuditLogEntry>> = db.auditDao().getRecentAuditLogs()

    suspend fun updateProductPrice(id: String, newPrice: Double, actor: String) {
        db.productDao().updateProductPrice(id, newPrice)
        db.auditDao().insertAuditLog(
            AuditLogEntry(
                actorName = actor,
                role = "ADMIN",
                actionType = "PRICE_UPDATE",
                details = "Updated pipe $id price to ₹$newPrice / meter",
                severity = "WARNING"
            )
        )
    }

    suspend fun updateProductStock(
        id: String,
        kharagpur: Int,
        kolkata: Int,
        basirhat: Int,
        durgapur: Int,
        siliguri: Int,
        actor: String
    ) {
        db.productDao().updateProductStock(id, kharagpur, kolkata, basirhat, durgapur, siliguri)
        db.auditDao().insertAuditLog(
            AuditLogEntry(
                actorName = actor,
                role = "INVENTORY_MANAGER",
                actionType = "STOCK_ADJUSTMENT",
                details = "Adjusted stock for $id across 5 branches (Total: ${kharagpur + kolkata + basirhat + durgapur + siliguri} pcs)",
                severity = "INFO"
            )
        )
    }

    suspend fun insertProduct(product: PipeProduct, actor: String) {
        db.productDao().insertProduct(product)
        db.auditDao().insertAuditLog(
            AuditLogEntry(
                actorName = actor,
                role = "ADMIN",
                actionType = "PRODUCT_CREATED",
                details = "Introduced new pipe SKU ${product.sku}: ${product.name}",
                severity = "INFO"
            )
        )
    }

    suspend fun insertBatch(batch: ExtrusionBatch, actor: String) {
        db.batchDao().insertBatch(batch)
        db.auditDao().insertAuditLog(
            AuditLogEntry(
                actorName = actor,
                role = "FACTORY_MANAGER",
                actionType = "BATCH_COMMISSIONED",
                details = "Started batch ${batch.batchId} (${batch.targetMeters}m target on ${batch.lineId})",
                severity = "INFO"
            )
        )
    }

    suspend fun updateBatchStatus(batchId: String, status: String, actor: String) {
        db.batchDao().updateBatchStatus(batchId, status)
        db.auditDao().insertAuditLog(
            AuditLogEntry(
                actorName = actor,
                role = "PLANT_ENGINEER",
                actionType = "BATCH_STATUS_CHANGE",
                details = "Batch $batchId transitioned to status: $status",
                severity = if (status == "DEFECTIVE") "CRITICAL" else "INFO"
            )
        )
    }

    suspend fun updateBatchOutput(batchId: String, produced: Double, scrap: Double) {
        db.batchDao().updateBatchOutput(batchId, produced, scrap)
    }

    suspend fun insertOrder(order: CustomerOrder) {
        db.orderDao().insertOrder(order)
        db.auditDao().insertAuditLog(
            AuditLogEntry(
                actorName = order.customerName,
                role = "CUSTOMER",
                actionType = "ORDER_PLACED",
                details = "Order ${order.orderId} placed for ₹${order.totalAmount} via ${order.paymentMethod}",
                severity = "INFO"
            )
        )
    }

    suspend fun updateOrderStatus(orderId: String, status: String, actor: String) {
        db.orderDao().updateOrderStatus(orderId, status)
        db.auditDao().insertAuditLog(
            AuditLogEntry(
                actorName = actor,
                role = "LOGISTICS_MANAGER",
                actionType = "ORDER_STATUS_UPDATE",
                details = "Order $orderId status updated to $status",
                severity = "INFO"
            )
        )
    }

    suspend fun insertInvoice(invoice: SalesInvoice, actor: String) {
        db.invoiceDao().insertInvoice(invoice)
        db.auditDao().insertAuditLog(
            AuditLogEntry(
                actorName = actor,
                role = "SALES_STAFF",
                actionType = "INVOICE_GENERATED",
                details = "Generated Invoice ${invoice.invoiceNumber} for ${invoice.customerName}, Grand Total: ₹${invoice.grandTotal}",
                severity = "INFO"
            )
        )
    }

    suspend fun insertSalarySlip(slip: SalarySlip, actor: String) {
        db.salarySlipDao().insertSalarySlip(slip)
        db.auditDao().insertAuditLog(
            AuditLogEntry(
                actorName = actor,
                role = "ADMIN",
                actionType = "SALARY_DISBURSED",
                details = "Disbursed salary slip ${slip.slipId} to ${slip.employeeName} (${slip.plantBranch}) for ₹${slip.netSalaryPayable} via ${slip.paymentUtr}",
                severity = "INFO"
            )
        )
    }

    suspend fun updateSalarySlipStatus(slipId: String, status: String, utr: String, actor: String) {
        db.salarySlipDao().updateSalarySlipStatus(slipId, status, utr)
        db.auditDao().insertAuditLog(
            AuditLogEntry(
                actorName = actor,
                role = "ADMIN",
                actionType = "SALARY_STATUS_UPDATE",
                details = "Updated salary slip $slipId to status: $status with UTR: $utr",
                severity = "INFO"
            )
        )
    }

    suspend fun deleteSalarySlip(slipId: String, actor: String) {
        db.salarySlipDao().deleteSalarySlip(slipId)
        db.auditDao().insertAuditLog(
            AuditLogEntry(
                actorName = actor,
                role = "ADMIN",
                actionType = "SALARY_SLIP_REVOKED",
                details = "Revoked salary slip $slipId",
                severity = "WARNING"
            )
        )
    }

    suspend fun resetAndSeedDatabase() {
        populateInitialData(db)
    }

    suspend fun insertAuditLog(log: AuditLogEntry) {
        db.auditDao().insertAuditLog(log)
    }
}
