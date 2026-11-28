package pl.adam.punktator

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

internal val BackgroundColor = Color(0xFF0F0F0F)
internal val CardColor = Color(0xFF1A1A1A)
internal val CardColorLight = Color(0xFF222222)
internal val GoldColor = Color(0xFFD6B36A)
internal val OnGoldColor = Color(0xFF17120A)
internal val TextPrimary = Color(0xFFF5F5F5)
internal val TextSecondary = Color(0xFFBDBDBD)
internal val BorderColor = Color(0xFF3A3A3A)
internal val NegativeColor = Color(0xFFE57373)

internal val PositiveButtonColor = Color(0xFF3A301F)
internal val NegativeButtonColor = Color(0xFF352020)
internal val NegativeButtonText = Color(0xFFFF9E9E)
internal val DisabledContainerColor = Color(0xFF3A3A3A)
internal val DisabledContentColor = Color(0xFF777777)

private val PunktatorDarkColors = darkColorScheme(
    primary = GoldColor,
    onPrimary = OnGoldColor,
    primaryContainer = Color(0xFF4A3A1E),
    onPrimaryContainer = Color(0xFFFFEBC1),
    secondary = GoldColor,
    onSecondary = OnGoldColor,
    secondaryContainer = Color(0xFF3B3120),
    onSecondaryContainer = Color(0xFFFFEBC1),
    background = BackgroundColor,
    onBackground = TextPrimary,
    surface = CardColor,
    onSurface = TextPrimary,
    surfaceVariant = CardColorLight,
    onSurfaceVariant = TextSecondary,
    outline = BorderColor,
    error = NegativeColor,
    onError = Color.Black
)

@Composable
fun PunktatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PunktatorDarkColors,
        content = content
    )
}

/** Wspólne kolory pól tekstowych (wcześniej skopiowane w dwóch miejscach). */
@Composable
internal fun punktatorFieldColors(container: Color = CardColor) =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GoldColor,
        unfocusedBorderColor = BorderColor,
        focusedLabelColor = GoldColor,
        unfocusedLabelColor = TextSecondary,
        cursorColor = GoldColor,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedContainerColor = container,
        unfocusedContainerColor = container,
        errorContainerColor = container
    )
