package com.aravinth.pharmacyerp.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import pharmacyerp.shared.generated.resources.Res
import pharmacyerp.shared.generated.resources.inter_bold
import pharmacyerp.shared.generated.resources.inter_extrabold
import pharmacyerp.shared.generated.resources.inter_medium
import pharmacyerp.shared.generated.resources.inter_regular
import pharmacyerp.shared.generated.resources.inter_semibold
import pharmacyerp.shared.generated.resources.jetbrains_mono_bold
import pharmacyerp.shared.generated.resources.jetbrains_mono_extrabold
import pharmacyerp.shared.generated.resources.jetbrains_mono_medium
import pharmacyerp.shared.generated.resources.jetbrains_mono_regular
import pharmacyerp.shared.generated.resources.jetbrains_mono_semibold
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp


@Composable
fun rememberInterFont(): FontFamily {
   return FontFamily(
       Font(resource = Res.font.inter_regular, weight = FontWeight.Normal),
       Font(resource = Res.font.inter_medium, weight = FontWeight.Medium),
       Font(resource = Res.font.inter_semibold, weight = FontWeight.SemiBold),
       Font(resource = Res.font.inter_bold, weight = FontWeight.Bold),
       Font(resource = Res.font.inter_extrabold, weight = FontWeight.ExtraBold)
    )
}

@Composable
fun rememberMonoFont(): FontFamily {
     return FontFamily(
         Font(resource = Res.font.jetbrains_mono_regular, weight = FontWeight.Normal),
         Font(resource = Res.font.jetbrains_mono_medium, weight = FontWeight.Medium),
         Font(resource = Res.font.jetbrains_mono_semibold, weight = FontWeight.SemiBold),
         Font(resource = Res.font.jetbrains_mono_bold, weight = FontWeight.Bold),
         Font(resource = Res.font.jetbrains_mono_extrabold, weight = FontWeight.ExtraBold)
     )
}

@Composable
fun rememberPharmacyTypography(): Typography {
    val interFont = rememberInterFont()
    val displayLarge = TextStyle(
        fontFamily = interFont,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    )

    val headlineSmall = TextStyle(
        fontFamily = interFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    )

    val titleLarge = TextStyle(
        fontFamily = interFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    )

    val titleMedium = TextStyle(
        fontFamily = interFont,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp
    )

    val bodyMedium = TextStyle(
        fontFamily = interFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )

    val bodySmall = TextStyle(
        fontFamily = interFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )

    val labelMedium = TextStyle(
        fontFamily = interFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )

return Typography(displayLarge = displayLarge,
     headlineSmall = headlineSmall,
    titleLarge = titleLarge,
    titleMedium = titleMedium,
    bodyMedium = bodyMedium,
    bodySmall = bodySmall,
    labelMedium = labelMedium)
}

data class PharmacyMonoTypography(
    val displayLarge: TextStyle,
    val titleLarge: TextStyle,
    val bodyMedium: TextStyle,
    val bodySmall: TextStyle,
    val labelSmall: TextStyle
)

@Composable
fun rememberMonoTypography(): PharmacyMonoTypography {
    val monoFont = rememberMonoFont()

    val displayLarge = TextStyle(
        fontFamily = monoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp)

    val titleLarge = TextStyle(
        fontFamily = monoFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp)

    val bodyMedium = TextStyle(
        fontFamily = monoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp)

    val bodySmall = TextStyle(
        fontFamily = monoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp)

    val labelSmall = TextStyle(
        fontFamily = monoFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp)

    return PharmacyMonoTypography(
        displayLarge = displayLarge,
        titleLarge = titleLarge,
        bodyMedium = bodyMedium,
        bodySmall = bodySmall,
        labelSmall = labelSmall
    )
}
