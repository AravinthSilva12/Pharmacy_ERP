package com.aravinth.pharmacyerp.presentation.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalMonoTypography = staticCompositionLocalOf<PharmacyMonoTypography> {
    error("PharmacyMonoTypography not provided")
}

val LocalExtendedColors = staticCompositionLocalOf<PharmacyExtendedColors> {
    error("PharmacyExtendedColors not provided")
}

@Composable
fun PharmacyTheme(content: @Composable () -> Unit) {
    val typography = rememberPharmacyTypography()
    val monoTypography = rememberMonoTypography()

    CompositionLocalProvider(
        LocalMonoTypography provides monoTypography,
        LocalExtendedColors provides LightPharmacyExtendedColors
    ) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = typography,
            content = content
        )
    }
}

object PharmacyTheme {
   val mono: PharmacyMonoTypography
   @Composable
   get() = LocalMonoTypography.current

   val colors: PharmacyExtendedColors
   @Composable
   get() = LocalExtendedColors.current
}