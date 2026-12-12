package com.aravinth.pharmacyerp.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aravinth.pharmacyerp.presentation.screens.accounting.AccountingScreen
import com.aravinth.pharmacyerp.presentation.screens.billing.BillingScreen
import com.aravinth.pharmacyerp.presentation.screens.crm.CrmScreen
import com.aravinth.pharmacyerp.presentation.screens.inventory.InventoryScreen
import com.aravinth.pharmacyerp.presentation.screens.procurement.ProcurementScreen

@Composable
fun ErpMainShell(navigationMode: NavigationMode) {
    val navController = rememberNavController()
    var currentModule by remember { mutableStateOf(ErpModule.INVENTORY) }
    var navigationMode by remember { mutableStateOf(NavigationMode.STATIC_RAIL) }
    var isDrawerExpanded by remember { mutableStateOf(false) }

    val headerBreadcrumb = if(currentModule.defaultSubTab != null) {
        "${currentModule.breadCrumbTitle} > ${currentModule.defaultSubTab}"
    } else {
        currentModule.breadCrumbTitle
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        //Top Bar
        Surface(modifier = Modifier.fillMaxWidth().height(44.dp),
            color = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary
        ) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
               ) {
                if(navigationMode == NavigationMode.HAMBURGER) {
                    IconButton(onClick = { isDrawerExpanded = true }) {
                        Icon(imageVector = Icons.Default.Menu, contentDescription = "Open Menu"
                        )
                    }
                }
                Text(text = headerBreadcrumb,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        //Main workspace body (Rail + Active screen + Overlay Drawer)
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (navigationMode == NavigationMode.STATIC_RAIL) {
                    ErpStaticRail(onExpand = { isDrawerExpanded = true })
                }

                NavHost(navController = navController,
                    startDestination = ErpRoute.InventoryRoute,
                    modifier = Modifier.weight(1f).fillMaxSize()) {
                    composable<ErpRoute.InventoryRoute> { InventoryScreen() }
                    composable<ErpRoute.ProcurementRoute> { ProcurementScreen() }
                    composable<ErpRoute.BillingRoute> { BillingScreen() }
                    composable<ErpRoute.AccountingRoute> { AccountingScreen() }
                    composable<ErpRoute.CrmRoute> { CrmScreen() }
                }
            }

            if(isDrawerExpanded) {
                ErpExpandedDrawer(
                    currentModule = currentModule,
                    onModuleSelect = { selectedModule ->
                         currentModule = selectedModule
                        navController.navigate(selectedModule.route) {
                            launchSingleTop = true
                        }
                    },
                    onCollapse = { isDrawerExpanded = false }
                )
            }
        }
    }
}
