package com.aravinth.pharmacyerp.presentation.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable

//Brand
    val BrandPrimary = Color(0xFF172554)
    val BrandSecondary = Color(0xFF2563EB)
    val SurfaceBackground = Color(0xFFF3F4F6)
    val PanelBorderColor = Color(0xFFD1D5DB)

    //Text
    val PrimaryText = Color(0xFF111827)
    val SecondaryText = Color(0xFF475569)
    val OnBrandText = Color(0xFFFFFFFF)

    //State
    val Error = Color(0xFFB91C1C)
    val Warning = Color(0xFF946000)
    val Success = Color(0xFF137333)
    val Info = Color(0xFF334155)

val LightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = OnBrandText,
    secondary = BrandSecondary,
    onSecondary = OnBrandText,
    background = SurfaceBackground,
    surface = OnBrandText,
    onBackground = PrimaryText,
    onSurface = PrimaryText,
    onSurfaceVariant = SecondaryText,
    outlineVariant = PanelBorderColor,
    error = Error,
    onError = OnBrandText
)

@Immutable
data class PharmacyExtendedColors(
    val error: Color,
    val warning: Color,
    val success: Color,
    val info: Color
)

val LightPharmacyExtendedColors = PharmacyExtendedColors(
    error = Error,
    warning = Warning,
    success = Success,
    info = Info
)