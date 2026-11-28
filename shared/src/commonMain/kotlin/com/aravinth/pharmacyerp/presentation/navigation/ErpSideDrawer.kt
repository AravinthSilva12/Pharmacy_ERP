package com.aravinth.pharmacyerp.presentation.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text


@Composable
fun ErpStaticRail(
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
    ) {
    Surface(modifier = modifier.fillMaxHeight().width(44.dp),
     border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
     color = MaterialTheme.colorScheme.surface,
     onClick = { onExpand() }
     ) {
         Column(
             Modifier.fillMaxSize().padding(top = 8.dp),
             horizontalAlignment = Alignment.CenterHorizontally,
         ) {
             Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                 contentDescription = "Expand Navigation Drawer")
         }
    }
}

@Composable
fun ErpExpandedDrawer(currentModule: ErpModule,
                      onModuleSelect: (ErpModule) -> Unit,
                      onCollapse: () -> Unit,
                      modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxHeight().width(220.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme
            .colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            //Top section: Close button + 5 module buttons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onCollapse) {
                    Icon(Icons.Default.Close, contentDescription = "Close Drawer")
                }
                ErpModule.entries.forEach {module ->
                    DrawerNavButton(
                        label = module.drawerLabel,
                        isSelected = module == currentModule,
                        onClick = {
                            onModuleSelect(module)
                            onCollapse()
                        }
                    )
                }
            }

            //Bottom Section: 3 Utility buttons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Notifications", "System Settings", "Help & Support" ).forEach {item ->
                    DrawerNavButton(
                        label = item,
                        isSelected = false,
                        onClick = onCollapse
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerNavButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
   val containerColor = if (isSelected) {
       MaterialTheme.colorScheme.primary
   } else {
       MaterialTheme.colorScheme.background
   }

   val contentColor = if (isSelected) {
       MaterialTheme.colorScheme.onPrimary
   } else {
       MaterialTheme.colorScheme.onSurface
   }

   Surface(onClick = onClick,
       shape = RoundedCornerShape(6.dp),
       color = containerColor,
       contentColor = contentColor,
       modifier = Modifier.fillMaxWidth()
   ) {
       Text(text = label,
           style = MaterialTheme.typography.labelMedium,
           modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
   }
}