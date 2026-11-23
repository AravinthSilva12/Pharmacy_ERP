package com.aravinth.pharmacyerp.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.draganddrop.DragData
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

//Inter type
val DisplayLarge = TextStyle()
val HeadLineMedium = TextStyle()
val TitleLarge = TextStyle()
val TitleMedium = TextStyle()
val BodyMedium = TextStyle()
val BodySmall = TextStyle()
val LabelMedium = TextStyle()

//Monospace type
val MonoDisplayLarge = TextStyle()
val MonoTitleMedium = TextStyle()
val MonoBodyMedium = TextStyle()
val MonoBodySmall = TextStyle()
val MonoLabelSmall = TextStyle()

val PharmacyTypography = Typography(
      displayLarge = TextStyle(
          fontFamily = FontFamily.SansSerif,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 28.sp,
          lineHeight = 36.sp
      ),

      headlineMedium = TextStyle(
          fontFamily = FontFamily.SansSerif,
          fontWeight = FontWeight.Medium,
          fontSize = 22.sp,
          lineHeight = 28.sp
      ),





)
