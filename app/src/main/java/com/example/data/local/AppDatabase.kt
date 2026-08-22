package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AuditLogEntry
import com.example.data.model.CustomerOrder
import com.example.data.model.ExtrusionBatch
import com.example.data.model.PipeProduct
import com.example.data.model.SalarySlip
import com.example.data.model.SalesInvoice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PipeProduct::class,
        ExtrusionBatch::class,
        CustomerOrder::class,
        SalesInvoice::class,
        SalarySlip::class,
        AuditLogEntry::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun batchDao(): BatchDao
    abstract fun orderDao(): OrderDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun salarySlipDao(): SalarySlipDao
    abstract fun auditDao(): AuditDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "karmakar_enterprise.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database)
                }
            }
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    // Check if products or slips are empty, if so, reseed test data
                    try {
                        val cursor = db.query("SELECT COUNT(*) FROM products")
                        if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
                            populateInitialData(database)
                        }
                        cursor.close()
                    } catch (e: Exception) {
                        populateInitialData(database)
                    }
                }
            }
        }
    }
}

suspend fun populateInitialData(db: AppDatabase) {
    // 1. Initial Pipe Catalog
    val sampleProducts = listOf(
        PipeProduct(
            id = "PIPE-CPVC-01",
            sku = "KE-CPVC-25MM-SDR11",
            name = "Karmakar ProFlow CPVC Hot & Cold Water Pipe",
            category = "CPVC Plumbing",
            diameterMm = 25,
            pressureClass = "SDR 11 (PN 28)",
            standardCode = "IS 15778 / ASTM D2846",
            wallThicknessMm = 2.3,
            pricePerMeter = 145.0,
            standardLengthMeters = 3.0,
            stockKharagpurMain = 1450,
            stockKolkataHub = 620,
            stockBasirhatHub = 540,
            stockDurgapurWarehouse = 480,
            stockSiliguriDepot = 310,
            reorderThreshold = 400,
            rawResinBlend = "Kaneka CPVC Resin + Organotin Stabilizer",
            description = "High heat-resistant chlorinated polyvinyl pipe rated up to 93°C for residential and industrial high-rise plumbing."
        ),
        PipeProduct(
            id = "PIPE-HDPE-02",
            sku = "KE-HDPE-110MM-PN16",
            name = "Karmakar MegaDuct PE100 HDPE High-Pressure Pipe",
            category = "HDPE Industrial",
            diameterMm = 110,
            pressureClass = "PN 16 (SDR 11)",
            standardCode = "IS 4984:2016",
            wallThicknessMm = 10.0,
            pricePerMeter = 680.0,
            standardLengthMeters = 6.0,
            stockKharagpurMain = 840,
            stockKolkataHub = 350,
            stockBasirhatHub = 260,
            stockDurgapurWarehouse = 290,
            stockSiliguriDepot = 180,
            reorderThreshold = 200,
            rawResinBlend = "High-Density Polyethylene PE-100 Carbon Black 2.5%",
            description = "Heavy duty infrastructure pipe for municipal water transmission, gas conveyance, and chemical slurries."
        ),
        PipeProduct(
            id = "PIPE-UPVC-03",
            sku = "KE-UPVC-160MM-SWR",
            name = "Karmakar DuraDrain Ringfit SWR Drainage Pipe",
            category = "UPVC SWR Drainage",
            diameterMm = 160,
            pressureClass = "Type B (Soil & Waste)",
            standardCode = "IS 13592:2013",
            wallThicknessMm = 4.0,
            pricePerMeter = 420.0,
            standardLengthMeters = 3.0,
            stockKharagpurMain = 1120,
            stockKolkataHub = 540,
            stockBasirhatHub = 430,
            stockDurgapurWarehouse = 380,
            stockSiliguriDepot = 210,
            reorderThreshold = 300,
            rawResinBlend = "Suspension PVC K-67 Resin + Calcium Zinc",
            description = "Lead-free acoustic dampening drainage pipe with integrated elastomeric rubber sealing ring."
        ),
        PipeProduct(
            id = "PIPE-HDPE-04",
            sku = "KE-HDPE-250MM-PN10",
            name = "Karmakar AquaLine Large-Bore HDPE Main",
            category = "HDPE Industrial",
            diameterMm = 250,
            pressureClass = "PN 10 (SDR 17)",
            standardCode = "IS 4984:2016",
            wallThicknessMm = 14.8,
            pricePerMeter = 1850.0,
            standardLengthMeters = 6.0,
            stockKharagpurMain = 320,
            stockKolkataHub = 110,
            stockBasirhatHub = 85,
            stockDurgapurWarehouse = 95,
            stockSiliguriDepot = 45,
            reorderThreshold = 100,
            rawResinBlend = "Bimodal PE100 Virgin Grade Granules",
            description = "Mining grade large bore discharge pipe with exceptional stress crack resistance."
        ),
        PipeProduct(
            id = "PIPE-PPR-05",
            sku = "KE-PPR-50MM-PN20",
            name = "Karmakar ThermoFusion PPR-C Composite Pipe",
            category = "PPR Industrial",
            diameterMm = 50,
            pressureClass = "PN 20",
            standardCode = "DIN 8077/8078 / IS 15801",
            wallThicknessMm = 8.3,
            pricePerMeter = 310.0,
            standardLengthMeters = 4.0,
            stockKharagpurMain = 920,
            stockKolkataHub = 410,
            stockBasirhatHub = 310,
            stockDurgapurWarehouse = 330,
            stockSiliguriDepot = 190,
            reorderThreshold = 250,
            rawResinBlend = "Polypropylene Random Copolymer Type-3 + Glass Fiber",
            description = "3-layer fiber reinforced pipe for central heating, air conditioning, and food-grade chemical lines."
        ),
        PipeProduct(
            id = "PIPE-CORR-06",
            sku = "KE-DWC-200MM-SN8",
            name = "Karmakar StormShield Double Wall Corrugated (DWC)",
            category = "Corrugated Drainage",
            diameterMm = 200,
            pressureClass = "Ring Stiffness SN 8",
            standardCode = "IS 16098 Part-2",
            wallThicknessMm = 2.8,
            pricePerMeter = 590.0,
            standardLengthMeters = 6.0,
            stockKharagpurMain = 640,
            stockKolkataHub = 280,
            stockBasirhatHub = 190,
            stockDurgapurWarehouse = 210,
            stockSiliguriDepot = 120,
            reorderThreshold = 150,
            rawResinBlend = "Modified HDPE Corrugated Profile + Anti-UV Agent",
            description = "High load highway culvert & stormwater underground drainage pipe with corrugated outer profile."
        ),
        PipeProduct(
            id = "PIPE-GI-07",
            sku = "KE-GI-32MM-HEAVY",
            name = "Karmakar ArmorShield GI Threaded Conduit",
            category = "Galvanized Steel",
            diameterMm = 32,
            pressureClass = "Class C (Heavy Duty)",
            standardCode = "IS 1239 (Part 1)",
            wallThicknessMm = 3.65,
            pricePerMeter = 290.0,
            standardLengthMeters = 6.0,
            stockKharagpurMain = 890,
            stockKolkataHub = 390,
            stockBasirhatHub = 275,
            stockDurgapurWarehouse = 310,
            stockSiliguriDepot = 140,
            reorderThreshold = 200,
            rawResinBlend = "High Purity Zinc Hot-Dip Galvanized Mild Steel",
            description = "Corrosion resistant fire sprinkler line and harsh environment industrial electrical conduit."
        )
    )
    db.productDao().insertProducts(sampleProducts)

    // 2. Initial Active & Recent Manufacturing Batches
    val sampleBatches = listOf(
        ExtrusionBatch(
            batchId = "KE-BCH-2026-089",
            lineId = "Extrusion Line #1 (Twin Screw)",
            productId = "PIPE-HDPE-02",
            productName = "Karmakar MegaDuct PE100 HDPE 110mm",
            targetMeters = 2500.0,
            producedMeters = 1940.0,
            scrapKg = 18.5,
            meltTempCelsius = 214.5,
            extrusionSpeedMPerMin = 4.2,
            status = "RUNNING",
            hydroPressureBar = 24.0,
            wallThicknessSampleMm = 10.04,
            operatorName = "R. Karmakar (Senior Tech)",
            shift = "Shift A (Morning)",
            notes = "Running at optimal melt viscosity. Calibration vacuum set to -0.42 bar."
        ),
        ExtrusionBatch(
            batchId = "KE-BCH-2026-088",
            lineId = "Extrusion Line #2 (Conical Twin)",
            productId = "PIPE-CPVC-01",
            productName = "Karmakar ProFlow CPVC 25mm",
            targetMeters = 4000.0,
            producedMeters = 4000.0,
            scrapKg = 12.0,
            meltTempCelsius = 198.0,
            extrusionSpeedMPerMin = 9.8,
            status = "QA_PASSED",
            hydroPressureBar = 32.5,
            wallThicknessSampleMm = 2.31,
            operatorName = "A. Banerjee",
            shift = "Shift B (Evening)",
            notes = "100-hour hydrostatic burst test passed in central laboratory. Staged for Kolkata hub transit."
        ),
        ExtrusionBatch(
            batchId = "KE-BCH-2026-087",
            lineId = "Extrusion Line #3 (Single Screw)",
            productId = "PIPE-CORR-06",
            productName = "Karmakar StormShield DWC 200mm",
            targetMeters = 1800.0,
            producedMeters = 1100.0,
            scrapKg = 34.0,
            meltTempCelsius = 205.0,
            extrusionSpeedMPerMin = 2.8,
            status = "PAUSED",
            hydroPressureBar = 12.0,
            wallThicknessSampleMm = 2.78,
            operatorName = "M. Ghosh",
            shift = "Shift A (Morning)",
            notes = "Temporarily paused for rotary cutter blade inspection & silicone lubrication."
        )
    )
    db.batchDao().insertBatches(sampleBatches)

    // 3. Initial Sample Orders & Deliveries
    val sampleOrders = listOf(
        CustomerOrder(
            orderId = "KE-ORD-8921",
            customerName = "L&T Construction (Kolkata Metro Project)",
            customerPhone = "+91 98310 99421",
            customerEmail = "procurement@ltmetro.com",
            branchDispatchedFrom = "Kharagpur Main Extrusion Plant",
            itemsSummary = "120 pcs x HDPE 110mm (6m) + 40 pcs x DWC 200mm (6m)",
            totalMeters = 960.0,
            subtotal = 548400.0,
            taxAmountGst = 98712.0,
            freightCharges = 12500.0,
            totalAmount = 659612.0,
            paymentMethod = "Corporate NEFT / RTGS",
            paymentStatus = "PAID_VERIFIED",
            orderStatus = "IN_TRANSIT",
            vehicleNumber = "WB-33-E-8902 (Tata Prima 28T)",
            driverName = "S. Mukherjee",
            driverPhone = "+91 98321 44021",
            deliveryDestination = "Sector V Salt Lake, Metro Pier 142 Site",
            etaMinutes = 35,
            currentLat = 22.5802,
            currentLng = 88.4231
        ),
        CustomerOrder(
            orderId = "KE-ORD-8920",
            customerName = "Kolkata Municipal Corporation (KMC Water Div)",
            customerPhone = "+91 94330 12589",
            customerEmail = "waterworks@kmcgov.in",
            branchDispatchedFrom = "Kolkata North Distribution Hub",
            itemsSummary = "200 pcs x CPVC 25mm (3m) + 80 pcs x UPVC 160mm (3m)",
            totalMeters = 840.0,
            subtotal = 187800.0,
            taxAmountGst = 33804.0,
            freightCharges = 4500.0,
            totalAmount = 226104.0,
            paymentMethod = "Company Credit Line (30 Days)",
            paymentStatus = "PAID_VERIFIED",
            orderStatus = "DELIVERED",
            vehicleNumber = "WB-19-B-4412 (Ashok Leyland Ecomet)",
            driverName = "B. Das",
            driverPhone = "+91 98745 11090",
            deliveryDestination = "Palmgrove Pumping Station, Ballygunge",
            etaMinutes = 0,
            currentLat = 22.5280,
            currentLng = 88.3650
        )
    )
    db.orderDao().insertOrders(sampleOrders)

    // 4. Initial Invoices
    val sampleInvoices = listOf(
        SalesInvoice(
            invoiceNumber = "INV-KE-2026-1049",
            orderId = "KE-ORD-8921",
            customerName = "L&T Construction (Kolkata Metro Project)",
            customerGstin = "19AAACL2382R1Z8",
            billingAddress = "Plot No. 4, L&T Metro Depot, Sector V, Salt Lake, Kolkata 700091",
            branchName = "Kharagpur Main Extrusion Plant",
            itemsJson = "[{\"name\":\"MegaDuct PE100 HDPE 110mm\",\"qty\":120,\"unit\":\"6m piece\",\"rate\":680.0,\"amount\":489600.0},{\"name\":\"StormShield DWC 200mm\",\"qty\":40,\"unit\":\"6m piece\",\"rate\":590.0,\"amount\":141600.0}]",
            subtotal = 548400.0,
            cgstAmount = 49356.0,
            sgstAmount = 49356.0,
            igstAmount = 0.0,
            totalTaxAmount = 98712.0,
            freightAmount = 12500.0,
            grandTotal = 659612.0,
            paymentMode = "NEFT / RTGS (Verified)",
            issuedBy = "Finance Desk - Karmakar Enterprise",
            qrVerificationCode = "KE-INV-VERIFY-1049-GSTN-VALID"
        ),
        SalesInvoice(
            invoiceNumber = "INV-KE-2026-1048",
            orderId = "KE-ORD-8920",
            customerName = "Kolkata Municipal Corporation",
            customerGstin = "19CALM00291K1D2",
            billingAddress = "5, S.N. Banerjee Road, KMC Central HQ, Kolkata 700013",
            branchName = "Kolkata North Distribution Hub",
            itemsJson = "[{\"name\":\"ProFlow CPVC 25mm\",\"qty\":200,\"unit\":\"3m piece\",\"rate\":145.0,\"amount\":87000.0},{\"name\":\"DuraDrain SWR 160mm\",\"qty\":80,\"unit\":\"3m piece\",\"rate\":420.0,\"amount\":100800.0}]",
            subtotal = 187800.0,
            cgstAmount = 16902.0,
            sgstAmount = 16902.0,
            igstAmount = 0.0,
            totalTaxAmount = 33804.0,
            freightAmount = 4500.0,
            grandTotal = 226104.0,
            paymentMode = "Government Credit Line (30 Days)",
            issuedBy = "Sales Billing - Kolkata Hub",
            qrVerificationCode = "KE-INV-VERIFY-1048-GSTN-VALID"
        )
    )
    db.invoiceDao().insertInvoices(sampleInvoices)

    // 5. Initial Employee Salary Slips
    val sampleSlips = listOf(
        SalarySlip(
            slipId = "SLIP-2026-07-KE102",
            employeeId = "EMP-KE-102",
            employeeName = "Subhashish Karmakar",
            designation = "Chief Production Engineer & Extrusion Lead",
            department = "Extrusion & Quality Assurance",
            monthYear = "July 2026",
            workingDays = 26,
            overtimeHours = 18.0,
            basicPay = 65000.0,
            dearnessAllowance = 12000.0,
            hra = 18000.0,
            overtimeBonus = 8500.0,
            pfDeduction = 7800.0,
            esiDeduction = 0.0,
            professionalTax = 200.0,
            netSalaryPayable = 95500.0,
            bankAccountMasked = "HDFC Bank - ****-****-9012",
            paymentDate = "01 Aug 2026",
            slipStatus = "DISBURSED (Direct Deposit)",
            plantBranch = "Kharagpur Main Extrusion Plant",
            paymentUtr = "UTR-HDFC-2026-99281044",
            disbursedBy = "Admin (A. Karmakar)"
        ),
        SalarySlip(
            slipId = "SLIP-2026-06-KE102",
            employeeId = "EMP-KE-102",
            employeeName = "Subhashish Karmakar",
            designation = "Chief Production Engineer & Extrusion Lead",
            department = "Extrusion & Quality Assurance",
            monthYear = "June 2026",
            workingDays = 25,
            overtimeHours = 12.0,
            basicPay = 65000.0,
            dearnessAllowance = 12000.0,
            hra = 18000.0,
            overtimeBonus = 5600.0,
            pfDeduction = 7800.0,
            esiDeduction = 0.0,
            professionalTax = 200.0,
            netSalaryPayable = 92600.0,
            bankAccountMasked = "HDFC Bank - ****-****-9012",
            paymentDate = "01 Jul 2026",
            slipStatus = "DISBURSED (Direct Deposit)",
            plantBranch = "Kharagpur Main Extrusion Plant",
            paymentUtr = "UTR-HDFC-2026-88129033",
            disbursedBy = "Admin (A. Karmakar)"
        ),
        SalarySlip(
            slipId = "SLIP-2026-07-KE205",
            employeeId = "EMP-KE-205",
            employeeName = "Rajesh Mondal",
            designation = "Senior Extruder Line Operator",
            department = "Extrusion Operations",
            monthYear = "July 2026",
            workingDays = 27,
            overtimeHours = 32.0,
            basicPay = 32000.0,
            dearnessAllowance = 6400.0,
            hra = 9600.0,
            overtimeBonus = 9800.0,
            pfDeduction = 3840.0,
            esiDeduction = 375.0,
            professionalTax = 150.0,
            netSalaryPayable = 53435.0,
            bankAccountMasked = "SBI - ****-****-3310",
            paymentDate = "01 Aug 2026",
            slipStatus = "DISBURSED (Direct Deposit)",
            plantBranch = "Kharagpur Bay #2",
            paymentUtr = "UTR-SBI-2026-44120932",
            disbursedBy = "Admin (A. Karmakar)"
        ),
        SalarySlip(
            slipId = "SLIP-2026-07-KE308",
            employeeId = "EMP-KE-308",
            employeeName = "Souvik Ghosh",
            designation = "Hub Logistics & POS Manager",
            department = "Supply Chain & Logistics",
            monthYear = "July 2026",
            workingDays = 26,
            overtimeHours = 14.0,
            basicPay = 38000.0,
            dearnessAllowance = 7600.0,
            hra = 11400.0,
            overtimeBonus = 4200.0,
            pfDeduction = 4560.0,
            esiDeduction = 0.0,
            professionalTax = 200.0,
            netSalaryPayable = 56440.0,
            bankAccountMasked = "Axis Bank - ****-****-5521",
            paymentDate = "01 Aug 2026",
            slipStatus = "DISBURSED (Direct Deposit)",
            plantBranch = "Basirhat Hub",
            paymentUtr = "UTR-AXIS-2026-11883920",
            disbursedBy = "Admin (A. Karmakar)"
        ),
        SalarySlip(
            slipId = "SLIP-2026-07-KE401",
            employeeId = "EMP-KE-401",
            employeeName = "Ananya Sen",
            designation = "Senior Sales & Commercial Executive",
            department = "Commercial Invoicing & Sales",
            monthYear = "July 2026",
            workingDays = 26,
            overtimeHours = 10.0,
            basicPay = 42000.0,
            dearnessAllowance = 8400.0,
            hra = 12600.0,
            overtimeBonus = 3500.0,
            pfDeduction = 5040.0,
            esiDeduction = 0.0,
            professionalTax = 200.0,
            netSalaryPayable = 61260.0,
            bankAccountMasked = "ICICI Bank - ****-****-7788",
            paymentDate = "01 Aug 2026",
            slipStatus = "DISBURSED (Direct Deposit)",
            plantBranch = "Kolkata North Distribution Hub",
            paymentUtr = "UTR-ICIC-2026-66291044",
            disbursedBy = "Admin (A. Karmakar)"
        ),
        SalarySlip(
            slipId = "SLIP-2026-07-KE512",
            employeeId = "EMP-KE-512",
            employeeName = "Amit Banerjee",
            designation = "Quality Control Inspector & Lab Incharge",
            department = "QA & Standards Compliance",
            monthYear = "July 2026",
            workingDays = 26,
            overtimeHours = 8.0,
            basicPay = 45000.0,
            dearnessAllowance = 9000.0,
            hra = 13500.0,
            overtimeBonus = 2800.0,
            pfDeduction = 5400.0,
            esiDeduction = 0.0,
            professionalTax = 200.0,
            netSalaryPayable = 64700.0,
            bankAccountMasked = "Punjab National Bank - ****-****-1092",
            paymentDate = "01 Aug 2026",
            slipStatus = "DISBURSED (Direct Deposit)",
            plantBranch = "Siliguri & North-East Depot",
            paymentUtr = "UTR-PNB-2026-33991044",
            disbursedBy = "Admin (A. Karmakar)"
        )
    )
    db.salarySlipDao().insertSalarySlips(sampleSlips)

    // 6. Initial Audit Logs
    val sampleAuditLogs = listOf(
        AuditLogEntry(
            actorName = "Admin (A. Karmakar)",
            role = "ADMIN",
            actionType = "PRICE_UPDATE",
            details = "Updated base price of Karmakar MegaDuct HDPE 110mm from ₹650/m to ₹680/m due to raw resin index surge.",
            severity = "WARNING"
        ),
        AuditLogEntry(
            actorName = "Plant Lead (S. Mukherjee)",
            role = "FACTORY_MANAGER",
            actionType = "BATCH_INITIATE",
            details = "Commissioned Batch KE-BCH-2026-089 for 2,500m on Extrusion Line #1.",
            severity = "INFO"
        ),
        AuditLogEntry(
            actorName = "POS Desk (T. Roy)",
            role = "SALES_STAFF",
            actionType = "INVOICE_GENERATED",
            details = "Issued Tax Invoice INV-KE-2026-1049 for L&T Construction total ₹659,612 with 18% GST.",
            severity = "INFO"
        ),
        AuditLogEntry(
            actorName = "System Security",
            role = "SYSTEM",
            actionType = "THIRD_PARTY_SYNC",
            details = "Synchronized 14 stock movements with Tally Prime & SAP Cloud ERP connector.",
            severity = "INFO"
        )
    )
    db.auditDao().insertAuditLogs(sampleAuditLogs)
}
