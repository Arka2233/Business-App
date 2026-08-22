package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.Permission
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.ui.components.KarmakarBrandLogo
import com.example.ui.components.IndianSaffron
import com.example.ui.screens.AdminControlPanelScreen
import com.example.ui.screens.AdminSecurityScreen
import com.example.ui.screens.AiChatbotScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CustomerStoreScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeliveryTrackingScreen
import com.example.ui.screens.EmployeePortalScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.InvoicesScreen
import com.example.ui.screens.ManufacturingScreen
import com.example.ui.screens.PosScreen
import com.example.ui.theme.FactoryEmerald
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.KarmakarTheme
import com.example.ui.theme.PrecisionCyan
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.ui.viewmodel.KarmakarViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KarmakarTheme {
                KarmakarApp()
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Auth : Screen("auth", "Sign In", Icons.Default.AccountCircle)
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object AiAssistant : Screen("ai_assistant", "AI Assistant", Icons.Default.AutoAwesome)
    object AdminPanel : Screen("admin_panel", "Admin", Icons.Default.AdminPanelSettings)
    object Manufacturing : Screen("manufacturing", "Extrusion", Icons.Default.PrecisionManufacturing)
    object Inventory : Screen("inventory", "Products", Icons.Default.Inventory)
    object Pos : Screen("pos", "Sales & POS", Icons.Default.PointOfSale)
    object Invoices : Screen("invoices", "Invoices", Icons.Default.Receipt)
    object CustomerStore : Screen("customer_store", "Pipe Store", Icons.Default.ShoppingBag)
    object DeliveryTracking : Screen("delivery_tracking", "Delivery", Icons.Default.LocalShipping)
    object EmployeePortal : Screen("employee_portal", "HR & Salary", Icons.Default.Badge)
    object AdminSecurity : Screen("admin_security", "RBAC & APIs", Icons.Default.AdminPanelSettings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KarmakarApp(viewModel: KarmakarViewModel = viewModel()) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route
    val currentUser by viewModel.currentUser.collectAsState()

    var showSwitchUserModal by remember { mutableStateOf(false) }

    // Dynamic Navigation Items based on active user role and permissions
    val navigationItems = remember(currentUser) {
        val user = currentUser
        if (user == null) {
            listOf(Screen.Auth)
        } else when (user.role) {
            UserRole.ADMIN -> listOf(
                Screen.Dashboard,
                Screen.AdminPanel,
                Screen.AiAssistant,
                Screen.Manufacturing,
                Screen.Inventory,
                Screen.Pos,
                Screen.Invoices,
                Screen.CustomerStore,
                Screen.DeliveryTracking,
                Screen.EmployeePortal,
                Screen.AdminSecurity
            )
            UserRole.FACTORY_MANAGER -> listOf(
                Screen.Dashboard,
                Screen.AiAssistant,
                Screen.Manufacturing,
                Screen.Inventory,
                Screen.DeliveryTracking,
                Screen.EmployeePortal
            )
            UserRole.SALES_STAFF -> listOf(
                Screen.Dashboard,
                Screen.Pos,
                Screen.AiAssistant,
                Screen.Inventory,
                Screen.Invoices,
                Screen.DeliveryTracking
            )
            UserRole.PLANT_ENGINEER -> listOf(
                Screen.Dashboard,
                Screen.AiAssistant,
                Screen.Manufacturing,
                Screen.Inventory,
                Screen.EmployeePortal
            )
            UserRole.EMPLOYEE -> listOf(
                Screen.EmployeePortal,
                Screen.AiAssistant,
                Screen.Dashboard
            )
            UserRole.CUSTOMER -> listOf(
                Screen.CustomerStore,
                Screen.DeliveryTracking,
                Screen.AiAssistant,
                Screen.Invoices
            )
        }
    }

    val isAuthScreen = currentRoute == Screen.Auth.route || currentUser == null

    Scaffold(
        containerColor = Slate950,
        topBar = {
            if (!isAuthScreen && currentUser != null) {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Slate900
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KarmakarBrandLogo(size = 32.dp, animatedGlow = true)
                            Column(
                                verticalArrangement = Arrangement.spacedBy(0.dp)
                            ) {
                                Text(
                                    text = "KARMAKAR",
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp,
                                    lineHeight = 13.sp
                                )
                                Text(
                                    text = "ENTERPRISE",
                                    color = IndianSaffron,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp,
                                    lineHeight = 12.sp
                                )
                                Text(
                                    text = currentUser?.branch?.substringBefore(" ") ?: "Plant ERP",
                                    color = Slate400,
                                    fontSize = 9.5.sp
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        // User Role Pill
                        Row(
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Slate800)
                                .clickable { showSwitchUserModal = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(FactoryEmerald)
                            )
                            Text(
                                text = currentUser?.role?.displayName?.substringBefore(" ") ?: "User",
                                color = PrecisionCyan,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    actions = {
                        // AI Quick Launch Action
                        IconButton(
                            onClick = {
                                navController.navigate(Screen.AiAssistant.route) {
                                    launchSingleTop = true
                                }
                            },
                            modifier = Modifier.testTag("top_ai_assistant_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Voice & Chatbot",
                                tint = PrecisionCyan
                            )
                        }

                        IconButton(
                            onClick = { showSwitchUserModal = true },
                            modifier = Modifier.testTag("switch_user_top_action")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Switch User / Role",
                                tint = FlameOrange
                            )
                        }

                        IconButton(
                            onClick = {
                                viewModel.logout()
                                navController.navigate(Screen.Auth.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            modifier = Modifier.testTag("logout_top_action")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = "Logout",
                                tint = Slate400
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (!isAuthScreen && navigationItems.size > 1) {
                NavigationBar(
                    containerColor = Slate900,
                    contentColor = FlameOrange,
                    tonalElevation = 0.dp,
                    modifier = Modifier.border(1.dp, Slate800)
                ) {
                    // Show up to 5 bottom tabs
                    navigationItems.take(5).forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = FlameOrange,
                                selectedTextColor = FlameOrange,
                                unselectedIconColor = Slate400,
                                unselectedTextColor = Slate400,
                                indicatorColor = Slate800
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (currentUser == null) Screen.Auth.route else Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Auth.route) {
                AuthScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {
                        val destination = when (viewModel.currentUser.value?.role) {
                            UserRole.CUSTOMER -> Screen.CustomerStore.route
                            UserRole.EMPLOYEE -> Screen.EmployeePortal.route
                            UserRole.SALES_STAFF -> Screen.Pos.route
                            else -> Screen.Dashboard.route
                        }
                        navController.navigate(destination) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToBatches = { navController.navigate(Screen.Manufacturing.route) },
                    onNavigateToPos = { navController.navigate(Screen.Pos.route) },
                    onNavigateToInventory = { navController.navigate(Screen.Inventory.route) },
                    onNavigateToDelivery = { navController.navigate(Screen.DeliveryTracking.route) }
                )
            }

            composable(Screen.AiAssistant.route) {
                AiChatbotScreen(viewModel = viewModel)
            }

            composable(Screen.AdminPanel.route) {
                AdminControlPanelScreen(viewModel = viewModel)
            }

            composable(Screen.Manufacturing.route) {
                ManufacturingScreen(viewModel = viewModel)
            }

            composable(Screen.Inventory.route) {
                InventoryScreen(viewModel = viewModel)
            }

            composable(Screen.Pos.route) {
                PosScreen(
                    viewModel = viewModel,
                    onViewInvoices = { navController.navigate(Screen.Invoices.route) }
                )
            }

            composable(Screen.Invoices.route) {
                InvoicesScreen(viewModel = viewModel)
            }

            composable(Screen.CustomerStore.route) {
                CustomerStoreScreen(
                    viewModel = viewModel,
                    onOrderPlaced = { order ->
                        viewModel.setActiveTrackingOrder(order)
                        navController.navigate(Screen.DeliveryTracking.route)
                    }
                )
            }

            composable(Screen.DeliveryTracking.route) {
                DeliveryTrackingScreen(viewModel = viewModel)
            }

            composable(Screen.EmployeePortal.route) {
                EmployeePortalScreen(viewModel = viewModel)
            }

            composable(Screen.AdminSecurity.route) {
                AdminSecurityScreen(viewModel = viewModel)
            }
        }
    }

    // Switch User Quick Dialog
    if (showSwitchUserModal) {
        Dialog(onDismissRequest = { showSwitchUserModal = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(18.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Slate800))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Quick Switch Enterprise Profile",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    viewModel.availableDemoUsers.forEach { u ->
                        val isCurrent = currentUser?.id == u.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isCurrent) FlameOrange.copy(alpha = 0.15f) else Slate850)
                                .clickable {
                                    viewModel.switchUser(u)
                                    showSwitchUserModal = false
                                    val targetRoute = when (u.role) {
                                        UserRole.CUSTOMER -> Screen.CustomerStore.route
                                        UserRole.EMPLOYEE -> Screen.EmployeePortal.route
                                        UserRole.SALES_STAFF -> Screen.Pos.route
                                        else -> Screen.Dashboard.route
                                    }
                                    navController.navigate(targetRoute) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(u.fullName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("${u.role.displayName} • ${u.branch.substringBefore(" ")}", color = Slate400, fontSize = 10.5.sp)
                            }
                            if (isCurrent) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(FlameOrange)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("ACTIVE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
