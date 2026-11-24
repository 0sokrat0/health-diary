package healthdiary.ui.common

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import healthdiary.R

@OptIn(ExperimentalTextApi::class)
private fun family(resource: Int, vararg weights: FontWeight) =
    FontFamily(
        weights.map { weight ->
            Font(
                resource,
                weight,
                variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
            )
        }
    )

private val Nunito =
    family(
        R.font.nunito,
        FontWeight.Normal,
        FontWeight.Medium,
        FontWeight.Bold,
        FontWeight.ExtraBold,
    )
private val Unbounded = family(R.font.unbounded, FontWeight.Medium, FontWeight.Bold)

private fun body(size: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(
        fontFamily = Nunito,
        fontSize = size.sp,
        lineHeight = (size * 1.45).sp,
        fontWeight = weight,
    )

private fun display(size: Int) =
    TextStyle(
        fontFamily = Unbounded,
        fontSize = size.sp,
        lineHeight = (size * 1.25).sp,
        fontWeight = FontWeight.Bold,
    )

val HealthTypography =
    Typography(
        displayLarge = display(48),
        displayMedium = display(40),
        displaySmall = display(32),
        headlineLarge = display(28),
        headlineMedium = display(22),
        headlineSmall = display(18),
        titleLarge = body(22, FontWeight.ExtraBold),
        titleMedium = body(17, FontWeight.ExtraBold),
        titleSmall = body(15, FontWeight.Bold),
        bodyLarge = body(17),
        bodyMedium = body(15),
        bodySmall = body(13),
        labelLarge = body(15, FontWeight.Bold),
        labelMedium = body(13, FontWeight.Bold),
        labelSmall = body(12, FontWeight.Bold),
    )
