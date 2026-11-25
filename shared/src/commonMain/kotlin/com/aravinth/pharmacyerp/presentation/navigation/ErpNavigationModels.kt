package com.aravinth.pharmacyerp.presentation.navigation

import kotlinx.serialization.Serializable

enum class NavigationMode {
    STATIC_RAIL,
    HAMBURGER
}

@Serializable sealed interface ErpRoute {

    @Serializable
    data object InventoryRoute : ErpRoute

    @Serializable
    data object ProcurementRoute : ErpRoute

    @Serializable
    data object BillingRoute : ErpRoute

    @Serializable
    data object AccountingRoute : ErpRoute

    @Serializable
    data object CrmRoute : ErpRoute


}

enum class ErpModule(
    val drawerLabel: String,
    val breadCrumbTitle: String,
    val defaultSubTab: String?,
    val route: ErpRoute
) {
    INVENTORY(
        drawerLabel = "Inventory Master",
        breadCrumbTitle = "Inventory",
        defaultSubTab = "Master Stock",
        route = ErpRoute.InventoryRoute
    ),

    Billing(
        drawerLabel = "POS Billing Counter",
        breadCrumbTitle = "Billing",
        defaultSubTab = null,
        route = ErpRoute.BillingRoute
    ),

    CRM(
        drawerLabel = "Customer/Patients",
        breadCrumbTitle = "CRM",
        defaultSubTab = null,
        route = ErpRoute.CrmRoute
    ),

    Accounting(
        drawerLabel = "Reports & Analytics",
        breadCrumbTitle = "Accounting",
        defaultSubTab = "Dashboard",
        route = ErpRoute.AccountingRoute
    ),

    PROCUREMENT(
        drawerLabel = "Purchase Orders",
        breadCrumbTitle = "Procurement",
        defaultSubTab = "Shortage & Demand",
        route = ErpRoute.ProcurementRoute
    )
}