package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole(val displayName: String, val badgeColorHex: Long) {
    ADMIN("Administrator / CEO", 0xFFEF4444),
    FACTORY_MANAGER("Plant & Production Manager", 0xFFF97316),
    SALES_STAFF("Sales & POS Executive", 0xFF0EA5E9),
    PLANT_ENGINEER("Extrusion Engineer", 0xFF10B981),
    EMPLOYEE("Plant Employee / Self-Service", 0xFF8B5CF6),
    CUSTOMER("Client & B2B Contractor", 0xFFF59E0B)
}

enum class Permission(val code: String, val title: String, val description: String) {
    VIEW_DASHBOARD("view_dashboard", "View Executive & Production Dashboards", "Access real-time factory throughput, revenue, and KPI metrics"),
    MANAGE_PRODUCTS("manage_products", "Update Product Prices & Add SKUs", "Modify catalog prices, pipe dimensions, and standards"),
    MANAGE_STOCK("manage_stock", "Adjust Multi-Branch Stock", "Transfer and balance stock between 4 regional hubs"),
    MANAGE_BATCHES("manage_batches", "Create & Control Extrusion Batches", "Commission batches, pause lines, and log scrap"),
    OPERATE_POS("operate_pos", "Execute POS Counter Orders & Invoicing", "Fast billing, automatic GST calculation, and cash handover"),
    VIEW_FINANCIALS("view_financials", "View Revenue, Margins & Profit Metrics", "Inspect company EBITDA, gross margin, and ledger"),
    EXPORT_PDF("export_pdf", "Generate & Download Official PDF Reports", "Export formatted tax invoices and production summaries"),
    VIEW_EMPLOYEE_PORTAL("view_employee_portal", "Access Salary Slips & Benefits", "Inspect pay slips, shift rosters, and insurance"),
    MANAGE_USERS("manage_users", "Configure Role-Based Access Control", "Modify role permissions and user matrix"),
    CUSTOMER_PURCHASE("customer_purchase", "Seamless In-App Order & Delivery Track", "Order pipe consignments and view live GPS fleet")
}

data class User(
    val id: String,
    val username: String,
    val fullName: String,
    val email: String,
    val role: UserRole,
    val branch: String,
    val permissions: List<Permission>
)

@Entity(tableName = "products")
data class PipeProduct(
    @PrimaryKey val id: String,
    val sku: String,
    val name: String,
    val category: String, // CPVC, HDPE, UPVC, PPR, Corrugated, GI Conduit
    val diameterMm: Int, // e.g. 20, 25, 50, 110, 160, 250, 315, 400
    val pressureClass: String, // PN6, PN10, PN16, PN25, SDR 11, SDR 17
    val standardCode: String, // IS 4984:2016, ASTM D1785, IS 12818
    val wallThicknessMm: Double,
    val pricePerMeter: Double,
    val standardLengthMeters: Double, // standard pipe piece (3m or 6m)
    val stockKharagpurMain: Int,
    val stockKolkataHub: Int,
    val stockBasirhatHub: Int = 0,
    val stockDurgapurWarehouse: Int,
    val stockSiliguriDepot: Int,
    val reorderThreshold: Int,
    val rawResinBlend: String, // e.g., "K-67 Suspension PVC Resin + Impact Modifiers"
    val description: String
) {
    val totalStock: Int
        get() = stockKharagpurMain + stockKolkataHub + stockBasirhatHub + stockDurgapurWarehouse + stockSiliguriDepot

    fun getStockForBranch(branch: String): Int = when {
        branch.contains("Kharagpur", ignoreCase = true) -> stockKharagpurMain
        branch.contains("Basirhat", ignoreCase = true) -> stockBasirhatHub
        branch.contains("Kolkata", ignoreCase = true) -> stockKolkataHub
        branch.contains("Durgapur", ignoreCase = true) -> stockDurgapurWarehouse
        branch.contains("Siliguri", ignoreCase = true) -> stockSiliguriDepot
        else -> totalStock
    }
}

@Entity(tableName = "extrusion_batches")
data class ExtrusionBatch(
    @PrimaryKey val batchId: String,
    val lineId: String, // Extruder Line 1 to 4
    val productId: String,
    val productName: String,
    val targetMeters: Double,
    val producedMeters: Double,
    val scrapKg: Double,
    val meltTempCelsius: Double,
    val extrusionSpeedMPerMin: Double,
    val status: String, // "RUNNING", "PAUSED", "QA_INSPECTION", "COMPLETED", "DEFECTIVE"
    val hydroPressureBar: Double,
    val wallThicknessSampleMm: Double,
    val operatorName: String,
    val shift: String, // "Shift A (Morning)", "Shift B (Evening)", "Shift C (Night)"
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "orders")
data class CustomerOrder(
    @PrimaryKey val orderId: String,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String,
    val branchDispatchedFrom: String,
    val itemsSummary: String,
    val totalMeters: Double,
    val subtotal: Double,
    val taxAmountGst: Double,
    val freightCharges: Double,
    val totalAmount: Double,
    val paymentMethod: String, // "UPI / Instant Pay", "Corporate NEFT / RTGS", "Company Credit Line (30 Days)", "Cash on Delivery"
    val paymentStatus: String, // "PAID_VERIFIED", "PENDING_CREDIT", "PROCESSING"
    val orderStatus: String, // "ORDER_CONFIRMED", "EXTRUSION_STAGED", "LOADED_TRUCK", "IN_TRANSIT", "DELIVERED"
    val timestamp: Long = System.currentTimeMillis(),
    val vehicleNumber: String = "WB-33-E-8902",
    val driverName: String = "S. Mukherjee",
    val driverPhone: String = "+91 98321 44021",
    val deliveryDestination: String = "Kolkata Metro Rail Site, Sector V, Salt Lake",
    val etaMinutes: Int = 38,
    val currentLat: Double = 22.5802,
    val currentLng: Double = 88.4231
)

@Entity(tableName = "invoices")
data class SalesInvoice(
    @PrimaryKey val invoiceNumber: String,
    val orderId: String,
    val customerName: String,
    val customerGstin: String,
    val billingAddress: String,
    val branchName: String,
    val itemsJson: String, // Serialized list of items
    val subtotal: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val igstAmount: Double,
    val totalTaxAmount: Double,
    val freightAmount: Double,
    val grandTotal: Double,
    val paymentMode: String,
    val issuedBy: String,
    val timestamp: Long = System.currentTimeMillis(),
    val qrVerificationCode: String
)

@Entity(tableName = "salary_slips")
data class SalarySlip(
    @PrimaryKey val slipId: String,
    val employeeId: String,
    val employeeName: String,
    val designation: String,
    val department: String,
    val monthYear: String,
    val workingDays: Int,
    val overtimeHours: Double,
    val basicPay: Double,
    val dearnessAllowance: Double,
    val hra: Double,
    val overtimeBonus: Double,
    val pfDeduction: Double,
    val esiDeduction: Double,
    val professionalTax: Double,
    val netSalaryPayable: Double,
    val bankAccountMasked: String = "SBI - ****-****-6789",
    val paymentDate: String = "01 Aug 2026",
    val slipStatus: String = "DISBURSED (Direct Deposit)",
    val plantBranch: String = "Kharagpur Main Extrusion Plant",
    val paymentUtr: String = "UTR-HDFC-99281044",
    val disbursedBy: String = "Admin (A. Karmakar)"
) {
    val grossSalary: Double
        get() = basicPay + dearnessAllowance + hra + overtimeBonus

    val totalDeductions: Double
        get() = pfDeduction + esiDeduction + professionalTax
}

data class FutureBankAccount(
    val id: String,
    val bankName: String,
    val accountNumber: String,
    val ifscCode: String,
    val branchName: String,
    val accountType: String = "Corporate Current", // "Corporate Current", "Payroll Escrow", "Tax Reserve", "Cash Credit (CC)"
    val upiId: String = "",
    val effectiveDate: String = "01 Oct 2026",
    val isPennyDropVerified: Boolean = false,
    val verifiedBeneficiaryName: String = "KARMAKAR ENTERPRISE PRIVATE LIMITED",
    val verifiedUtr: String = "",
    val purpose: String = "Staff Salary Disbursement & Vendor Payouts",
    val isPrimary: Boolean = false
)

data class EmployeeLeaveRequest(
    val id: String,
    val employeeId: String,
    val employeeName: String,
    val leaveType: String, // "Medical Leave", "Casual Leave", "Privilege Leave", "Safety Comp-off"
    val startDate: String,
    val endDate: String,
    val daysCount: Int,
    val reason: String,
    val status: String = "APPROVED", // "APPROVED", "PENDING_APPROVAL", "REJECTED"
    val appliedOn: String = "15 Aug 2026"
)

data class EmployeeExpenseClaim(
    val id: String,
    val employeeId: String,
    val employeeName: String,
    val claimType: String, // "Overtime Allowance", "Plant Shift Travel", "Safety Gear & Tools", "Site Inspection TA/DA"
    val amount: Double,
    val billDate: String,
    val description: String,
    val status: String = "APPROVED & CREDITED", // "APPROVED & CREDITED", "UNDER_REVIEW", "SETTLED"
    val refNumber: String
)

data class CrossHubTransactionRecord(
    val id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val transactionType: String, // "SALARY_PAYROLL", "SALES_INVOICE", "STOCK_TRANSFER", "RAW_MATERIAL_PURCHASE", "POS_COUNTER_RECEIPT"
    val originBranch: String,
    val amount: Double,
    val referenceCode: String,
    val description: String,
    val syncStatus: String = "REPLICATED (5/5 Hubs)",
    val replicationHash: String,
    val plantNodes: List<String> = listOf(
        "Kharagpur Main Plant (Synced)",
        "Kolkata North Hub (Synced)",
        "Basirhat Hub (Synced)",
        "Durgapur Warehouse (Synced)",
        "Siliguri Depot (Synced)"
    )
)

@Entity(tableName = "audit_logs")
data class AuditLogEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val actorName: String,
    val role: String,
    val actionType: String,
    val details: String,
    val severity: String = "INFO" // "INFO", "WARNING", "CRITICAL"
)

data class CartItem(
    val product: PipeProduct,
    val quantityPieces: Int,
    val customLengthMeters: Double
) {
    val totalMeters: Double
        get() = quantityPieces * customLengthMeters

    val itemTotal: Double
        get() = totalMeters * product.pricePerMeter
}

data class BottleneckStage(
    val stageName: String,
    val currentThroughputMPerHour: Double,
    val nominalCapacityMPerHour: Double,
    val utilizationPercent: Int,
    val status: String, // "OPTIMAL", "CONGESTED", "BOTTLENECK", "MAINTENANCE"
    val activeOperator: String,
    val cycleTimeSeconds: Double
)

data class SupplyAlert(
    val id: String,
    val title: String,
    val description: String,
    val severity: String, // "CRITICAL", "WARNING", "INFO"
    val affectedLineOrSilo: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isActionRequired: Boolean = true
)

data class ThirdPartyApiStatus(
    val serviceName: String,
    val protocol: String,
    val status: String, // "CONNECTED", "SYNCING", "OFFLINE"
    val lastSyncTime: String,
    val pendingRecordsCount: Int,
    val latencyMs: Int
)

data class EnterpriseBankingDetails(
    val companyName: String = "Karmakar Enterprise Private Limited",
    val primaryBankName: String = "ICICI Bank Industrial & Commercial Banking",
    val primaryAccountHolder: String = "KARMAKAR ENTERPRISE PVT LTD",
    val primaryAccountNumber: String = "004205018924",
    val primaryIfscCode: String = "ICIC0000042",
    val primaryBranchName: String = "Kharagpur Main Commercial Branch",
    val primaryAccountType: String = "Corporate Current Account",
    val upiId: String = "karmakar.enterprise@icici",
    val corporatePan: String = "AABCK9902J",
    val gstin: String = "19AABCK9902J1ZX",
    val merchantGatewayId: String = "MID-KARM-CORP-9921",
    val isPennyDropVerified: Boolean = true,
    val lastVerifiedUtr: String = "UTR-NPCI-2026-9918234",
    // Future Transition Account
    val futureBankName: String = "State Bank of India (Industrial Corporate)",
    val futureAccountNumber: String = "389201948201",
    val futureIfscCode: String = "SBIN0001234",
    val futureBranchName: String = "Kolkata Commercial Head Branch",
    val futureScheduledCutoverDate: String = "15 Sep 2026",
    val isFutureAccountActive: Boolean = false,
    val isFuturePennyDropVerified: Boolean = false
)

val availableDemoUsers = listOf(
    User(
        id = "USR-01",
        username = "admin_karmakar",
        fullName = "Subhashish Karmakar",
        email = "subhashish@karmakarpipes.com",
        role = UserRole.ADMIN,
        branch = "Kharagpur Main Extrusion Plant",
        permissions = Permission.values().toList()
    ),
    User(
        id = "USR-02",
        username = "mgr_mukherjee",
        fullName = "S. Mukherjee",
        email = "mukherjee@karmakarpipes.com",
        role = UserRole.FACTORY_MANAGER,
        branch = "Kharagpur Main Extrusion Plant",
        permissions = listOf(
            Permission.VIEW_DASHBOARD,
            Permission.MANAGE_BATCHES,
            Permission.MANAGE_STOCK,
            Permission.EXPORT_PDF,
            Permission.VIEW_EMPLOYEE_PORTAL
        )
    ),
    User(
        id = "USR-03",
        username = "sales_roy",
        fullName = "Tanmoy Roy",
        email = "tanmoy.pos@karmakarpipes.com",
        role = UserRole.SALES_STAFF,
        branch = "Kolkata North Distribution Hub",
        permissions = listOf(
            Permission.VIEW_DASHBOARD,
            Permission.OPERATE_POS,
            Permission.MANAGE_STOCK,
            Permission.EXPORT_PDF
        )
    ),
    User(
        id = "USR-04",
        username = "eng_banerjee",
        fullName = "Anirban Banerjee",
        email = "anirban.qa@karmakarpipes.com",
        role = UserRole.PLANT_ENGINEER,
        branch = "Kharagpur Main Extrusion Plant",
        permissions = listOf(
            Permission.VIEW_DASHBOARD,
            Permission.MANAGE_BATCHES,
            Permission.VIEW_EMPLOYEE_PORTAL
        )
    ),
    User(
        id = "USR-05",
        username = "plant_staff_basirhat",
        fullName = "Partha Karmakar",
        email = "partha.basirhat@karmakarpipes.com",
        role = UserRole.EMPLOYEE,
        branch = "Basirhat Hub",
        permissions = listOf(
            Permission.VIEW_EMPLOYEE_PORTAL
        )
    ),
    User(
        id = "USR-06",
        username = "customer_b2b",
        fullName = "Gaurav Sen (Bengal Infra)",
        email = "sen@bengalinfra.in",
        role = UserRole.CUSTOMER,
        branch = "Kolkata North Distribution Hub",
        permissions = listOf(
            Permission.CUSTOMER_PURCHASE
        )
    )
)


