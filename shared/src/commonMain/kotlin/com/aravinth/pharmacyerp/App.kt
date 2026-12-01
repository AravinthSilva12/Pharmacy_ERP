package com.aravinth.pharmacyerp

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aravinth.pharmacyerp.presentation.navigation.ErpMainShell
import com.aravinth.pharmacyerp.presentation.navigation.NavigationMode
import com.aravinth.pharmacyerp.presentation.theme.PharmacyTheme

@Composable
@Preview
fun App(navigationMode: NavigationMode = NavigationMode.STATIC_RAIL) {
    PharmacyTheme {
        ErpMainShell( navigationMode = navigationMode)
    }
}