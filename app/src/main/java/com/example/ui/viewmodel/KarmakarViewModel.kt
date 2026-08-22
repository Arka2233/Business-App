package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AuditLogEntry
import com.example.data.model.BottleneckStage
import com.example.data.model.CartItem
import com.example.data.model.CustomerOrder
import com.example.data.model.EnterpriseBankingDetails
import com.example.data.model.ExtrusionBatch
import com.example.data.model.Permission
import com.example.data.model.PipeProduct
import com.example.data.model.SalarySlip
import com.example.data.model.SalesInvoice
import com.example.data.model.SupplyAlert
import com.example.data.model.ThirdPartyApiStatus
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.remote.GeminiIndustrialAssistant
import com.example.data.repository.KarmakarRepository
import com.example.utils.PdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String, // "USER" or "AI"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class KarmakarViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: KarmakarRepository
    val database: AppDatabase

    // Pre-configured Enterprise User Profiles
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
            username = "emp_mondal",
            fullName = "Rajesh Mondal",
            email = "rajesh.m@karmakarpipes.com",
            role = UserRole.EMPLOYEE,
            branch = "Kharagpur Main Extrusion Plant",
            permissions = listOf(
                Permission.VIEW_EMPLOYEE_PORTAL
            )
        ),
        User(
            id = "USR-06",
            username = "client_arka",
            fullName = "Arka Sarkar (L&T Metro Project Lead)",
            email = "sarkararka8@gmail.com",
            role = UserRole.CUSTOMER,
            branch = "Kolkata Metro Site Pier 142",
            permissions = listOf(
                Permission.CUSTOMER_PURCHASE
            )
        )
    )

    private val _currentUser = MutableStateFlow<User?>(availableDemoUsers[0]) // Default Admin for quick preview
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Database Flows
    val products: StateFlow<List<PipeProduct>>
    val batches: StateFlow<List<ExtrusionBatch>>
    val orders: StateFlow<List<CustomerOrder>>
    val invoices: StateFlow<List<SalesInvoice>>
    val salarySlips: StateFlow<List<SalarySlip>>
    val auditLogs: StateFlow<List<AuditLogEntry>>

    // Search and Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedBranch = MutableStateFlow("All Branches")
    val selectedBranch: StateFlow<String> = _selectedBranch.asStateFlow()

    // POS Counter State
    private val _posCart = MutableStateFlow<List<CartItem>>(emptyList())
    val posCart: StateFlow<List<CartItem>> = _posCart.asStateFlow()

    private val _posCustomerName = MutableStateFlow("Walk-in Contractor")
    val posCustomerName: StateFlow<String> = _posCustomerName.asStateFlow()

    private val _posCustomerGstin = MutableStateFlow("19AABCK9902J1ZX")
    val posCustomerGstin: StateFlow<String> = _posCustomerGstin.asStateFlow()

    private val _posCustomerEmail = MutableStateFlow("sarkararka8@gmail.com")
    val posCustomerEmail: StateFlow<String> = _posCustomerEmail.asStateFlow()

    private val _posCustomerPhone = MutableStateFlow("+91 98321 00412")
    val posCustomerPhone: StateFlow<String> = _posCustomerPhone.asStateFlow()

    private val _posDeliveryAddress = MutableStateFlow("Site Pier 142, Metro Line 6 Extension, Sector V, Salt Lake, Kolkata")
    val posDeliveryAddress: StateFlow<String> = _posDeliveryAddress.asStateFlow()

    private val _posDiscountPercent = MutableStateFlow(0.0)
    val posDiscountPercent: StateFlow<Double> = _posDiscountPercent.asStateFlow()

    private val _posBranch = MutableStateFlow("Kolkata North Distribution Hub")
    val posBranch: StateFlow<String> = _posBranch.asStateFlow()

    // Customer E-Commerce Cart
    private val _customerCart = MutableStateFlow<List<CartItem>>(emptyList())
    val customerCart: StateFlow<List<CartItem>> = _customerCart.asStateFlow()

    // Selected Order for Live Tracking
    private val _activeTrackingOrder = MutableStateFlow<CustomerOrder?>(null)
    val activeTrackingOrder: StateFlow<CustomerOrder?> = _activeTrackingOrder.asStateFlow()

    // Live Factory Bottlenecks State
    private val _bottleneckStages = MutableStateFlow<List<BottleneckStage>>(
        listOf(
            BottleneckStage("1. Raw Resin Feeder", 5200.0, 5500.0, 94, "OPTIMAL", "Auto Hopper 1", 12.0),
            BottleneckStage("2. Extruder Barrel & Die", 4820.0, 5000.0, 96, "OPTIMAL", "M. Ghosh", 24.5),
            BottleneckStage("3. Vacuum Calibration Tank", 4100.0, 5000.0, 82, "BOTTLENECK", "Tank 2 Spray", 36.0),
            BottleneckStage("4. Water Cooling Baths", 4600.0, 4800.0, 95, "OPTIMAL", "Chiller Unit A", 28.0),
            BottleneckStage("5. Caterpillar Haul-Off", 4800.0, 5000.0, 96, "OPTIMAL", "Tractor Motor 4", 15.0),
            BottleneckStage("6. High-Speed Planetary Cutter", 3900.0, 5200.0, 75, "CONGESTED", "R. Mondal", 42.0),
            BottleneckStage("7. Automatic Socket Belling", 4400.0, 4800.0, 91, "OPTIMAL", "Heater Station", 22.0),
            BottleneckStage("8. Quality Burst & Hydro Lab", 4900.0, 5000.0, 98, "OPTIMAL", "A. Banerjee", 18.0)
        )
    )
    val bottleneckStages: StateFlow<List<BottleneckStage>> = _bottleneckStages.asStateFlow()

    // Live Automated Supply Chain & Downtime Alerts
    private val _supplyAlerts = MutableStateFlow<List<SupplyAlert>>(
        listOf(
            SupplyAlert(
                id = "ALT-101",
                title = "Raw Resin Silo #2 Threshold Low",
                description = "CPVC K-67 Suspension blend down to 14% (1.8 Tons). Automated supplier purchase order suggested.",
                severity = "CRITICAL",
                affectedLineOrSilo = "Silo #2 (CPVC)"
            ),
            SupplyAlert(
                id = "ALT-102",
                title = "Line #3 Planetary Cutter Blade Wear",
                description = "Vibration sensor detected 18% micro-eccentricity on rotary carbide blade. Scheduled replacement at shift change.",
                severity = "WARNING",
                affectedLineOrSilo = "Extrusion Line #3"
            ),
            SupplyAlert(
                id = "ALT-103",
                title = "Heater Zone 4 Temperature Deviation",
                description = "Extruder Barrel 2 melt temperature fluctuating (+4.2°C). Thermocouple recalibrated.",
                severity = "INFO",
                affectedLineOrSilo = "Extrusion Line #2"
            )
        )
    )
    val supplyAlerts: StateFlow<List<SupplyAlert>> = _supplyAlerts.asStateFlow()

    // Third-Party Inventory API Connectors
    private val _thirdPartyApis = MutableStateFlow<List<ThirdPartyApiStatus>>(
        listOf(
            ThirdPartyApiStatus("SAP S/4HANA Cloud ERP", "Enterprise Master ERP", "CONNECTED", "2 mins ago", 0, 42),
            ThirdPartyApiStatus("Tally Prime Connector v9.2", "Accounts & GST Invoicing", "CONNECTED", "Just now", 0, 28),
            ThirdPartyApiStatus("Kaneka / Reliance Polymer EDI", "Raw Material EDI Feed", "CONNECTED", "14 mins ago", 2, 95),
            ThirdPartyApiStatus("Fleetmatics Fleet GPS API", "Truck Logistics & Telemetry", "CONNECTED", "Live Streaming", 0, 19)
        )
    )
    val thirdPartyApis: StateFlow<List<ThirdPartyApiStatus>> = _thirdPartyApis.asStateFlow()

    // Dynamic RBAC Permission Matrix for Custom Staff Tuning
    private val _rolePermissions = MutableStateFlow<Map<UserRole, Set<Permission>>>(
        mapOf(
            UserRole.ADMIN to Permission.values().toSet(),
            UserRole.FACTORY_MANAGER to setOf(
                Permission.VIEW_DASHBOARD,
                Permission.MANAGE_BATCHES,
                Permission.MANAGE_STOCK,
                Permission.EXPORT_PDF,
                Permission.VIEW_EMPLOYEE_PORTAL
            ),
            UserRole.SALES_STAFF to setOf(
                Permission.VIEW_DASHBOARD,
                Permission.OPERATE_POS,
                Permission.MANAGE_STOCK,
                Permission.EXPORT_PDF
            ),
            UserRole.PLANT_ENGINEER to setOf(
                Permission.VIEW_DASHBOARD,
                Permission.MANAGE_BATCHES,
                Permission.VIEW_EMPLOYEE_PORTAL
            ),
            UserRole.EMPLOYEE to setOf(
                Permission.VIEW_EMPLOYEE_PORTAL
            ),
            UserRole.CUSTOMER to setOf(
                Permission.CUSTOMER_PURCHASE
            )
        )
    )
    val rolePermissions: StateFlow<Map<UserRole, Set<Permission>>> = _rolePermissions.asStateFlow()

    init {
        database = AppDatabase.getDatabase(application, viewModelScope)
        repository = KarmakarRepository(database)

        products = repository.allProducts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        batches = repository.allBatches.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        orders = repository.allOrders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        invoices = repository.allInvoices.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        salarySlips = repository.allSalarySlips.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        auditLogs = repository.recentAuditLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Select initial tracking order if available
        viewModelScope.launch {
            orders.collect { orderList ->
                if (_activeTrackingOrder.value == null && orderList.isNotEmpty()) {
                    _activeTrackingOrder.value = orderList.firstOrNull { it.orderStatus == "IN_TRANSIT" } ?: orderList.firstOrNull()
                }
            }
        }
    }

    // User Authentication & Role Methods
    fun switchUser(user: User) {
        _currentUser.value = user
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = user.fullName,
                    role = user.role.name,
                    actionType = "USER_LOGIN",
                    details = "User logged in as ${user.role.displayName} at branch ${user.branch}",
                    severity = "INFO"
                )
            )
        }
    }

    fun loginWithCredentials(usernameOrEmail: String, role: UserRole, branch: String) {
        val user = User(
            id = "USR-${UUID.randomUUID().toString().take(6).uppercase(Locale.ROOT)}",
            username = usernameOrEmail.trim(),
            fullName = usernameOrEmail.substringBefore("@").replace(".", " ").capitalizeWords(),
            email = if (usernameOrEmail.contains("@")) usernameOrEmail else "$usernameOrEmail@karmakarpipes.com",
            role = role,
            branch = branch,
            permissions = _rolePermissions.value[role]?.toList() ?: listOf(Permission.VIEW_DASHBOARD)
        )
        _currentUser.value = user
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = user.fullName,
                    role = user.role.name,
                    actionType = "USER_AUTHENTICATED",
                    details = "Authenticated session created for ${user.username} with role ${role.displayName}",
                    severity = "INFO"
                )
            )
        }
    }

    fun logout() {
        val prevUser = _currentUser.value
        if (prevUser != null) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.insertAuditLog(
                    AuditLogEntry(
                        actorName = prevUser.fullName,
                        role = prevUser.role.name,
                        actionType = "USER_LOGOUT",
                        details = "User logged out securely.",
                        severity = "INFO"
                    )
                )
            }
        }
        _currentUser.value = null
    }

    fun hasPermission(permission: Permission): Boolean {
        val user = _currentUser.value ?: return false
        val grantedForRole = _rolePermissions.value[user.role] ?: emptySet()
        return grantedForRole.contains(permission) || user.permissions.contains(permission) || user.role == UserRole.ADMIN
    }

    fun toggleRolePermission(role: UserRole, permission: Permission) {
        val currentSet = _rolePermissions.value[role]?.toMutableSet() ?: mutableSetOf()
        if (currentSet.contains(permission)) {
            currentSet.remove(permission)
        } else {
            currentSet.add(permission)
        }
        val newMap = _rolePermissions.value.toMutableMap()
        newMap[role] = currentSet
        _rolePermissions.value = newMap

        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "Admin",
                    role = "ADMIN",
                    actionType = "RBAC_PERMISSION_TOGGLE",
                    details = "Modified permission ${permission.title} for role ${role.displayName}",
                    severity = "WARNING"
                )
            )
        }
    }

    // Filter updates
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setSelectedCategory(cat: String) { _selectedCategory.value = cat }
    fun setSelectedBranch(branch: String) { _selectedBranch.value = branch }

    // Admin Product & Inventory Controls
    fun updateProductPrice(productId: String, newPrice: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateProductPrice(productId, newPrice, _currentUser.value?.fullName ?: "Admin")
        }
    }

    fun updateProductStock(
        productId: String,
        kharagpur: Int,
        kolkata: Int,
        durgapur: Int,
        siliguri: Int
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateProductStock(productId, kharagpur, kolkata, durgapur, siliguri, _currentUser.value?.fullName ?: "Inventory Manager")
        }
    }

    fun createNewProduct(product: PipeProduct) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertProduct(product, _currentUser.value?.fullName ?: "Admin")
        }
    }

    // Manufacturing & Batch Controls
    fun createBatch(batch: ExtrusionBatch) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertBatch(batch, _currentUser.value?.fullName ?: "Plant Manager")
        }
    }

    fun updateBatchStatus(batchId: String, status: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateBatchStatus(batchId, status, _currentUser.value?.fullName ?: "Plant Engineer")
        }
    }

    fun logBatchScrapAndOutput(batchId: String, produced: Double, scrap: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateBatchOutput(batchId, produced, scrap)
        }
    }

    // POS Functions
    fun setPosCustomer(name: String, gstin: String) {
        _posCustomerName.value = name
        _posCustomerGstin.value = gstin
    }

    fun setPosBranch(branch: String) {
        _posBranch.value = branch
    }

    fun setPosDiscount(discount: Double) {
        _posDiscountPercent.value = discount
    }

    fun addToPosCart(product: PipeProduct, pieces: Int, lengthMeters: Double) {
        val existing = _posCart.value.find { it.product.id == product.id && it.customLengthMeters == lengthMeters }
        if (existing != null) {
            _posCart.value = _posCart.value.map {
                if (it.product.id == product.id && it.customLengthMeters == lengthMeters) {
                    it.copy(quantityPieces = it.quantityPieces + pieces)
                } else it
            }
        } else {
            _posCart.value = _posCart.value + CartItem(product, pieces, lengthMeters)
        }
    }

    fun updatePosCartItemQuantity(index: Int, newQty: Int) {
        if (newQty <= 0) {
            _posCart.value = _posCart.value.filterIndexed { i, _ -> i != index }
        } else {
            _posCart.value = _posCart.value.mapIndexed { i, item ->
                if (i == index) item.copy(quantityPieces = newQty) else item
            }
        }
    }

    fun clearPosCart() {
        _posCart.value = emptyList()
    }

    fun setPosCustomerDetails(name: String, gstin: String, email: String, phone: String, address: String) {
        _posCustomerName.value = name
        _posCustomerGstin.value = gstin
        _posCustomerEmail.value = email
        _posCustomerPhone.value = phone
        _posDeliveryAddress.value = address
    }

    fun checkoutPos(
        paymentMode: String,
        transactionRef: String = "TXN-POS-${(100000..999999).random()}",
        customerName: String = _posCustomerName.value,
        customerGstin: String = _posCustomerGstin.value,
        customerEmail: String = _posCustomerEmail.value,
        customerPhone: String = _posCustomerPhone.value,
        deliveryAddress: String = _posDeliveryAddress.value,
        context: Context,
        onComplete: (SalesInvoice) -> Unit
    ) {
        val cartItems = _posCart.value
        if (cartItems.isEmpty()) return

        val subtotal = cartItems.sumOf { it.itemTotal } * (1.0 - (_posDiscountPercent.value / 100.0))
        val cgst = subtotal * 0.09
        val sgst = subtotal * 0.09
        val totalTax = cgst + sgst
        val freight = 1500.0 // Local flat transport charge
        val grandTotal = subtotal + totalTax + freight

        val invNumber = "INV-KE-2026-${(1050..9999).random()}"
        val orderId = "KE-ORD-${(8930..9999).random()}"

        val itemsSummary = cartItems.joinToString(", ") { "${it.quantityPieces} pcs x ${it.product.name} (${it.customLengthMeters}m)" }
        val totalMeters = cartItems.sumOf { it.totalMeters }

        val newInvoice = SalesInvoice(
            invoiceNumber = invNumber,
            orderId = orderId,
            customerName = customerName.ifBlank { "Direct POS Customer" },
            customerGstin = customerGstin.ifBlank { "19AABCK9902J1ZX" },
            billingAddress = deliveryAddress.ifBlank { "Counter Sale - ${_posBranch.value}" },
            branchName = _posBranch.value,
            itemsJson = itemsSummary,
            subtotal = subtotal,
            cgstAmount = cgst,
            sgstAmount = sgst,
            igstAmount = 0.0,
            totalTaxAmount = totalTax,
            freightAmount = freight,
            grandTotal = grandTotal,
            paymentMode = "$paymentMode (Txn: $transactionRef)",
            issuedBy = _currentUser.value?.fullName ?: "POS Executive",
            qrVerificationCode = "KE-POS-${invNumber}-VERIFIED-GST"
        )

        val newOrder = CustomerOrder(
            orderId = orderId,
            customerName = customerName.ifBlank { "Direct POS Customer" },
            customerPhone = customerPhone.ifBlank { "+91 98300 ${(10000..99999).random()}" },
            customerEmail = customerEmail.ifBlank { "sarkararka8@gmail.com" },
            branchDispatchedFrom = _posBranch.value,
            itemsSummary = itemsSummary,
            totalMeters = totalMeters,
            subtotal = subtotal,
            taxAmountGst = totalTax,
            freightCharges = freight,
            totalAmount = grandTotal,
            paymentMethod = paymentMode,
            paymentStatus = "PAID_VERIFIED",
            orderStatus = "DELIVERED",
            vehicleNumber = "Counter Delivery (Spot)",
            driverName = "Direct Counter Handover",
            driverPhone = "N/A",
            deliveryDestination = deliveryAddress.ifBlank { "${_posBranch.value} (Immediate Pickup)" },
            etaMinutes = 0
        )

        viewModelScope.launch(Dispatchers.IO) {
            repository.insertInvoice(newInvoice, _currentUser.value?.fullName ?: "POS Staff")
            repository.insertOrder(newOrder)
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "POS Staff",
                    role = "POS_BILLING",
                    actionType = "POS_PAYMENT_GATEWAY_SUCCESS",
                    details = "POS counter sale processed via $paymentMode (Ref: $transactionRef). Generated Tax Invoice #$invNumber for ₹${String.format(Locale.getDefault(), "%,.2f", grandTotal)}",
                    severity = "INFO"
                )
            )

            clearPosCart()
            onComplete(newInvoice)
        }
    }

    fun processDirectBuyNow(
        product: PipeProduct,
        pieces: Int,
        lengthMeters: Double,
        customerName: String,
        customerGstin: String,
        customerEmail: String,
        customerPhone: String,
        deliveryAddress: String,
        paymentMode: String,
        transactionRef: String,
        onComplete: (SalesInvoice) -> Unit
    ) {
        val rawSubtotal = pieces * lengthMeters * product.pricePerMeter
        val cgst = rawSubtotal * 0.09
        val sgst = rawSubtotal * 0.09
        val totalTax = cgst + sgst
        val freight = if (rawSubtotal > 15000) 1500.0 else 800.0
        val grandTotal = rawSubtotal + totalTax + freight

        val invNumber = "INV-KE-2026-${(1050..9999).random()}"
        val orderId = "KE-ORD-${(8930..9999).random()}"
        val itemsSummary = "$pieces pcs x ${product.name} (${lengthMeters}m @ ₹${product.pricePerMeter}/m)"
        val totalMeters = pieces * lengthMeters

        val newInvoice = SalesInvoice(
            invoiceNumber = invNumber,
            orderId = orderId,
            customerName = customerName.ifBlank { _currentUser.value?.fullName ?: "Direct Buyer" },
            customerGstin = customerGstin.ifBlank { "19AABCK9902J1ZX" },
            billingAddress = deliveryAddress.ifBlank { "Direct Counter Pickup - Kharagpur Plant" },
            branchName = _posBranch.value,
            itemsJson = itemsSummary,
            subtotal = rawSubtotal,
            cgstAmount = cgst,
            sgstAmount = sgst,
            igstAmount = 0.0,
            totalTaxAmount = totalTax,
            freightAmount = freight,
            grandTotal = grandTotal,
            paymentMode = "$paymentMode (Txn: $transactionRef)",
            issuedBy = _currentUser.value?.fullName ?: "Sales Desk",
            qrVerificationCode = "KE-POS-${invNumber}-VERIFIED-GST"
        )

        val newOrder = CustomerOrder(
            orderId = orderId,
            customerName = newInvoice.customerName,
            customerPhone = customerPhone.ifBlank { "+91 98321 00412" },
            customerEmail = customerEmail.ifBlank { _currentUser.value?.email ?: "sarkararka8@gmail.com" },
            branchDispatchedFrom = _posBranch.value,
            itemsSummary = itemsSummary,
            totalMeters = totalMeters,
            subtotal = rawSubtotal,
            taxAmountGst = totalTax,
            freightCharges = freight,
            totalAmount = grandTotal,
            paymentMethod = paymentMode,
            paymentStatus = "PAID_VERIFIED",
            orderStatus = "DELIVERED",
            vehicleNumber = "Direct Counter Handover",
            driverName = "Express Sales Desk",
            driverPhone = "N/A",
            deliveryDestination = newInvoice.billingAddress,
            etaMinutes = 0
        )

        viewModelScope.launch(Dispatchers.IO) {
            repository.insertInvoice(newInvoice, _currentUser.value?.fullName ?: "Sales Desk")
            repository.insertOrder(newOrder)
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "Sales Desk",
                    role = "SALES_COUNTER",
                    actionType = "DIRECT_BUY_NOW_PAYMENT_SUCCESS",
                    details = "Direct Buy Now purchase completed for ${product.name} ($pieces pcs). Payment: $paymentMode (Ref: $transactionRef). Generated Invoice #$invNumber",
                    severity = "INFO"
                )
            )
            onComplete(newInvoice)
        }
    }

    // Customer E-Commerce Storefront
    fun addToCustomerCart(product: PipeProduct, pieces: Int, lengthMeters: Double) {
        val existing = _customerCart.value.find { it.product.id == product.id && it.customLengthMeters == lengthMeters }
        if (existing != null) {
            _customerCart.value = _customerCart.value.map {
                if (it.product.id == product.id && it.customLengthMeters == lengthMeters) {
                    it.copy(quantityPieces = it.quantityPieces + pieces)
                } else it
            }
        } else {
            _customerCart.value = _customerCart.value + CartItem(product, pieces, lengthMeters)
        }
    }

    fun updateCustomerCartQty(index: Int, newQty: Int) {
        if (newQty <= 0) {
            _customerCart.value = _customerCart.value.filterIndexed { i, _ -> i != index }
        } else {
            _customerCart.value = _customerCart.value.mapIndexed { i, item ->
                if (i == index) item.copy(quantityPieces = newQty) else item
            }
        }
    }

    fun clearCustomerCart() {
        _customerCart.value = emptyList()
    }

    fun placeCustomerOrder(
        paymentMethod: String,
        destinationAddress: String,
        customerName: String,
        phone: String,
        email: String,
        onSuccess: (CustomerOrder) -> Unit
    ) {
        val cartItems = _customerCart.value
        if (cartItems.isEmpty()) return

        val subtotal = cartItems.sumOf { it.itemTotal }
        val taxGst = subtotal * 0.18 // 18% GST standard for HSN 3917
        val freight = 6500.0 // Heavy commercial carrier transit
        val grandTotal = subtotal + taxGst + freight
        val orderId = "KE-ORD-${(9000..9999).random()}"
        val invNumber = "INV-KE-2026-${(2000..9999).random()}"
        val itemsSummary = cartItems.joinToString(", ") { "${it.quantityPieces} pcs x ${it.product.name} (${it.customLengthMeters}m)" }
        val totalMeters = cartItems.sumOf { it.totalMeters }

        val order = CustomerOrder(
            orderId = orderId,
            customerName = customerName.ifBlank { _currentUser.value?.fullName ?: "Contractor Client" },
            customerPhone = phone.ifBlank { "+91 98321 00412" },
            customerEmail = email.ifBlank { _currentUser.value?.email ?: "sarkararka8@gmail.com" },
            branchDispatchedFrom = "Kharagpur Main Extrusion Plant",
            itemsSummary = itemsSummary,
            totalMeters = totalMeters,
            subtotal = subtotal,
            taxAmountGst = taxGst,
            freightCharges = freight,
            totalAmount = grandTotal,
            paymentMethod = paymentMethod,
            paymentStatus = if (paymentMethod.contains("Credit")) "PENDING_CREDIT" else "PAID_VERIFIED",
            orderStatus = "ORDER_CONFIRMED",
            vehicleNumber = "WB-33-E-8902 (Tata Heavy 28T)",
            driverName = "S. Mukherjee",
            driverPhone = "+91 98321 44021",
            deliveryDestination = destinationAddress.ifBlank { "Project Site, Sector V Salt Lake, Kolkata" },
            etaMinutes = 55,
            currentLat = 22.3300,
            currentLng = 87.3200
        )

        val invoice = SalesInvoice(
            invoiceNumber = invNumber,
            orderId = orderId,
            customerName = order.customerName,
            customerGstin = "19AABCK9902J1ZX",
            billingAddress = destinationAddress,
            branchName = "Kharagpur Main Extrusion Plant",
            itemsJson = itemsSummary,
            subtotal = subtotal,
            cgstAmount = taxGst / 2,
            sgstAmount = taxGst / 2,
            igstAmount = 0.0,
            totalTaxAmount = taxGst,
            freightAmount = freight,
            grandTotal = grandTotal,
            paymentMode = paymentMethod,
            issuedBy = "E-Commerce Gateway - Karmakar Enterprise",
            qrVerificationCode = "KE-ONLINE-${invNumber}-VERIFIED"
        )

        viewModelScope.launch(Dispatchers.IO) {
            repository.insertOrder(order)
            repository.insertInvoice(invoice, order.customerName)
            clearCustomerCart()
            _activeTrackingOrder.value = order
            onSuccess(order)

            // Simulate delivery dispatch transition
            delay(3000)
            repository.updateOrderStatus(orderId, "EXTRUSION_STAGED", "Automation")
            delay(4000)
            repository.updateOrderStatus(orderId, "LOADED_TRUCK", "Logistics")
            delay(4000)
            repository.updateOrderStatus(orderId, "IN_TRANSIT", "Fleet GPS")
        }
    }

    fun setActiveTrackingOrder(order: CustomerOrder) {
        _activeTrackingOrder.value = order
    }

    // Third-Party API Sync Trigger
    fun triggerThirdPartySync() {
        viewModelScope.launch(Dispatchers.IO) {
            _thirdPartyApis.value = _thirdPartyApis.value.map { it.copy(status = "SYNCING") }
            delay(1500)
            _thirdPartyApis.value = _thirdPartyApis.value.map {
                it.copy(
                    status = "CONNECTED",
                    lastSyncTime = "Just now",
                    pendingRecordsCount = 0,
                    latencyMs = (18..45).random()
                )
            }
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "Admin",
                    role = "SYSTEM_SYNC",
                    actionType = "THIRD_PARTY_SYNC_COMPLETE",
                    details = "Synchronized all stock and invoice ledgers with SAP Cloud, Tally Prime, and EDI streams.",
                    severity = "INFO"
                )
            )
        }
    }

    // PDF & Email Exporters
    fun exportInvoice(context: Context, invoice: SalesInvoice) {
        PdfExporter.exportInvoicePdf(context, invoice)
    }

    fun emailInvoiceToCustomer(context: Context, invoice: SalesInvoice, recipientEmail: String) {
        PdfExporter.emailInvoicePdfToCustomer(context, invoice, recipientEmail) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.insertAuditLog(
                    AuditLogEntry(
                        actorName = _currentUser.value?.fullName ?: "Billing Admin",
                        role = _currentUser.value?.role?.name ?: "ADMIN",
                        actionType = "EMAIL_INVOICE_SENT",
                        details = "Dispatched official Tax Invoice #${invoice.invoiceNumber} to $recipientEmail",
                        severity = "INFO"
                    )
                )
            }
        }
    }

    fun exportSalarySlip(context: Context, slip: SalarySlip) {
        PdfExporter.exportSalarySlipPdf(context, slip)
    }

    fun exportProductionReport(context: Context) {
        PdfExporter.exportProductionReportPdf(
            context = context,
            products = products.value,
            batches = batches.value
        )
    }

    // Admin Batch Price Adjustment
    fun applyBatchPriceAdjustment(category: String, percentageDelta: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val allProds = products.value
            val targetProducts = if (category == "All") allProds else allProds.filter { it.category.contains(category, ignoreCase = true) }
            for (p in targetProducts) {
                val newPrice = (p.pricePerMeter * (1.0 + (percentageDelta / 100.0))).coerceAtLeast(10.0)
                val roundedPrice = kotlin.math.round(newPrice * 10.0) / 10.0
                repository.updateProductPrice(p.id, roundedPrice, _currentUser.value?.fullName ?: "Admin")
            }
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "Admin",
                    role = "CATALOG_PRICING",
                    actionType = "BATCH_PRICE_UPDATE",
                    details = "Applied $percentageDelta% price adjustment across '$category' catalog (${targetProducts.size} SKUs updated)",
                    severity = "WARNING"
                )
            )
        }
    }

    // Multi-Branch Stock Transfer
    fun transferStockBetweenBranches(productId: String, fromBranch: String, toBranch: String, qty: Int) {
        if (qty <= 0) return
        viewModelScope.launch(Dispatchers.IO) {
            val product = products.value.find { it.id == productId } ?: return@launch
            var kharagpur = product.stockKharagpurMain
            var kolkata = product.stockKolkataHub
            var durgapur = product.stockDurgapurWarehouse
            var siliguri = product.stockSiliguriDepot

            // Deduct from source
            when {
                fromBranch.contains("Kharagpur", ignoreCase = true) -> kharagpur = (kharagpur - qty).coerceAtLeast(0)
                fromBranch.contains("Kolkata", ignoreCase = true) -> kolkata = (kolkata - qty).coerceAtLeast(0)
                fromBranch.contains("Durgapur", ignoreCase = true) -> durgapur = (durgapur - qty).coerceAtLeast(0)
                fromBranch.contains("Siliguri", ignoreCase = true) -> siliguri = (siliguri - qty).coerceAtLeast(0)
            }

            // Add to destination
            when {
                toBranch.contains("Kharagpur", ignoreCase = true) -> kharagpur += qty
                toBranch.contains("Kolkata", ignoreCase = true) -> kolkata += qty
                toBranch.contains("Durgapur", ignoreCase = true) -> durgapur += qty
                toBranch.contains("Siliguri", ignoreCase = true) -> siliguri += qty
            }

            repository.updateProductStock(productId, kharagpur, kolkata, durgapur, siliguri, _currentUser.value?.fullName ?: "Admin")
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "Admin",
                    role = "INVENTORY_CONTROL",
                    actionType = "BRANCH_STOCK_TRANSFER",
                    details = "Transferred $qty pcs of ${product.name} from $fromBranch to $toBranch",
                    severity = "INFO"
                )
            )
        }
    }

    // AI Industrial Assistant & Voice Chatbot
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = "AI",
                text = "Namaste! I am your **Karmakar Enterprise AI Industrial Assistant**.\n\nYou can ask me via text or voice about:\n• **Pipe Specs & SDR Calculations** (HDPE IS 4984, CPVC ASTM D2846, UPVC, PPR)\n• **Real-Time Factory Stock & Pricing** in ₹ INR across all 4 hubs\n• **Extrusion Line Troubleshooting** (melt temperature, ovality, burst tests)\n• **GST Billing (HSN 3917)** & Customer Invoice dispatch\n\nHow may I assist your operations today?"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    fun sendChatMessage(prompt: String) {
        if (prompt.isBlank() || _isAiGenerating.value) return
        val userMsg = ChatMessage(sender = "USER", text = prompt)
        _chatMessages.value = _chatMessages.value + userMsg
        _isAiGenerating.value = true

        viewModelScope.launch(Dispatchers.IO) {
            val liveContext = buildString {
                append("Active User: ${_currentUser.value?.fullName ?: "Client"} (${_currentUser.value?.role?.name ?: "USER"})\n")
                append("Products in Catalog: ${products.value.size} SKUs\n")
                append("Total Invoices: ${invoices.value.size}\n")
                append("Live Extrusion Batches: ${batches.value.count { it.status == "RUNNING" }} Active Lines\n")
            }

            val aiResponse = GeminiIndustrialAssistant.askAssistant(prompt, liveContext)
            val aiMsg = ChatMessage(sender = "AI", text = aiResponse)
            _chatMessages.value = _chatMessages.value + aiMsg
            _isAiGenerating.value = false
        }
    }

    // Live Enterprise Banking & Payment Gateway Details
    private val _enterpriseBankingDetails = MutableStateFlow(EnterpriseBankingDetails())
    val enterpriseBankingDetails: StateFlow<EnterpriseBankingDetails> = _enterpriseBankingDetails.asStateFlow()

    fun updateEnterpriseBanking(updated: EnterpriseBankingDetails) {
        _enterpriseBankingDetails.value = updated
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "Finance Admin",
                    role = "TREASURY_ADMIN",
                    actionType = "BANKING_CONFIG_UPDATE",
                    details = "Updated enterprise settlement bank (${updated.primaryBankName}, A/C: ****${updated.primaryAccountNumber.takeLast(4)}). IFSC: ${updated.primaryIfscCode}",
                    severity = "WARNING"
                )
            )
        }
    }

    fun applyScheduledFutureBanking() {
        val current = _enterpriseBankingDetails.value
        val transitioned = current.copy(
            primaryBankName = current.futureBankName,
            primaryAccountNumber = current.futureAccountNumber,
            primaryIfscCode = current.futureIfscCode,
            primaryBranchName = current.futureBranchName,
            isFutureAccountActive = true,
            isPennyDropVerified = current.isFuturePennyDropVerified
        )
        _enterpriseBankingDetails.value = transitioned
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "CFO Admin",
                    role = "TREASURY_ADMIN",
                    actionType = "BANK_TRANSITION_APPLIED",
                    details = "Executed automated transition to future bank account (${transitioned.primaryBankName}, A/C: ****${transitioned.primaryAccountNumber.takeLast(4)})",
                    severity = "CRITICAL"
                )
            )
        }
    }

    fun executePennyDropVerification(
        isFutureAccount: Boolean,
        accountNumber: String,
        ifscCode: String,
        bankName: String,
        onResult: (Boolean, String, String) -> Unit
    ) {
        val utr = "UTR-NPCI-${(100000..999999).random()}"
        val verifiedName = "KARMAKAR ENTERPRISE PVT LTD"
        if (isFutureAccount) {
            _enterpriseBankingDetails.value = _enterpriseBankingDetails.value.copy(
                isFuturePennyDropVerified = true
            )
        } else {
            _enterpriseBankingDetails.value = _enterpriseBankingDetails.value.copy(
                isPennyDropVerified = true,
                lastVerifiedUtr = utr
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "Treasury Admin",
                    role = "TREASURY_ADMIN",
                    actionType = "PENNY_DROP_VERIFIED",
                    details = "NPCI ₹1.00 Penny Drop success for $bankName ($ifscCode, A/C: ****${accountNumber.takeLast(4)}). UTR: $utr. Match: $verifiedName",
                    severity = "INFO"
                )
            )
        }
        onResult(true, utr, verifiedName)
    }

    // Supply Chain Alert Actions
    fun resolveSupplyAlert(alertId: String) {
        val target = _supplyAlerts.value.find { it.id == alertId }
        _supplyAlerts.value = _supplyAlerts.value.filter { it.id != alertId }
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "Plant Supervisor",
                    role = "SUPPLY_CHAIN",
                    actionType = "ALERT_RESOLVED",
                    details = "Resolved automated alert [$alertId] - ${target?.title ?: "Industrial Telemetry"}",
                    severity = "INFO"
                )
            )
        }
    }

    fun dispatchSiloRefill(alertId: String, siloName: String, tonnage: Double) {
        _supplyAlerts.value = _supplyAlerts.value.filter { it.id != alertId }
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "Supply Admin",
                    role = "SUPPLY_CHAIN",
                    actionType = "AUTO_RESIN_REFILL_DISPATCHED",
                    details = "Dispatched EDI purchase order for +${tonnage}T polymer compound to $siloName from Reliance / Kaneka Polymers",
                    severity = "WARNING"
                )
            )
        }
    }

    fun scheduleMaintenanceShift(alertId: String, equipmentName: String) {
        _supplyAlerts.value = _supplyAlerts.value.filter { it.id != alertId }
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "Engineering Head",
                    role = "MAINTENANCE",
                    actionType = "MAINTENANCE_SCHEDULED",
                    details = "Scheduled mechanical engineering maintenance & tool replacement shift for $equipmentName",
                    severity = "INFO"
                )
            )
        }
    }

    fun createSimulationAlert(title: String, description: String, severity: String, lineOrSilo: String) {
        val newAlert = SupplyAlert(
            id = "ALT-${(104..999).random()}",
            title = title,
            description = description,
            severity = severity,
            affectedLineOrSilo = lineOrSilo
        )
        _supplyAlerts.value = listOf(newAlert) + _supplyAlerts.value
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAuditLog(
                AuditLogEntry(
                    actorName = _currentUser.value?.fullName ?: "Simulation Engine",
                    role = "IOT_TELEMETRY",
                    actionType = "TELEMETRY_ANOMALY_TRIGGERED",
                    details = "Simulated automated sensor anomaly: $title ($lineOrSilo)",
                    severity = severity
                )
            )
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                sender = "AI",
                text = "Chat history cleared. How can I assist you with Karmakar Enterprise pipe manufacturing or orders?"
            )
        )
    }
}

private fun String.capitalizeWords(): String =
    split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
