package pl.adam.punktator

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.remember

/**
 * Dialog własnej liczby punktów. Znak wybiera się przełącznikiem "Dodaj/Odejmij",
 * bo klawiatura dziesiętna na wielu telefonach nie ma minusa.
 */
@Composable
fun CustomPointsDialog(
    playerName: String,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var text by rememberSaveable { mutableStateOf("") }
    var subtract by rememberSaveable { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val parsed = parsePoints(text)
    val amount = parsed?.let { if (subtract && it > 0) -it else it }
    val isError = text.isNotBlank() && parsed == null
    val canConfirm = amount != null && amount != 0L

    fun confirm() {
        if (amount != null && amount != 0L) onConfirm(amount)
    }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardColor,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Własne punkty: $playerName", maxLines = 2) },
        text = {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !subtract,
                        onClick = { subtract = false },
                        label = { Text("Dodaj") }
                    )
                    FilterChip(
                        selected = subtract,
                        onClick = { subtract = true },
                        label = { Text("Odejmij") }
                    )
                }

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(12) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .focusRequester(focusRequester),
                    singleLine = true,
                    isError = isError,
                    label = { Text("Np. 3,5") },
                    supportingText = {
                        Text(
                            if (isError) "Wpisz liczbę (maks. 2 miejsca po przecinku)"
                            else "Maks. 2 miejsca po przecinku"
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { confirm() }),
                    colors = punktatorFieldColors(container = BackgroundColor)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { confirm() }, enabled = canConfirm) {
                Text(
                    text = "ZATWIERDŹ",
                    color = if (canConfirm) GoldColor else DisabledContentColor,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "ANULUJ", color = TextSecondary)
            }
        }
    )
}
