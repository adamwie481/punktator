package pl.adam.punktator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val MAX_NAME_LENGTH = 24

@Composable
fun SetupScreen(
    players: List<Player>,
    canStart: Boolean,
    onAdd: () -> Unit,
    onNameChange: (Int, String) -> Unit,
    onRemove: (Int) -> Unit,
    onStart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Punktator",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = "Nowa gra",
            fontSize = 20.sp,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (players.isEmpty()) {
                item {
                    Text(
                        text = "Dodaj graczy, żeby zacząć grę.",
                        color = TextSecondary,
                        fontSize = 16.sp
                    )
                }
            }

            items(items = players, key = { it.id }) { player ->
                OutlinedTextField(
                    value = player.name,
                    onValueChange = { onNameChange(player.id, it.take(MAX_NAME_LENGTH)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Nazwa gracza") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    colors = punktatorFieldColors(),
                    trailingIcon = {
                        IconButton(onClick = { onRemove(player.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Usuń gracza ${player.name}",
                                tint = TextSecondary
                            )
                        }
                    }
                )
            }
        }

        OutlinedButton(
            onClick = onAdd,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldColor)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "DODAJ GRACZA", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onStart,
            enabled = canStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldColor,
                contentColor = OnGoldColor,
                disabledContainerColor = DisabledContainerColor,
                disabledContentColor = DisabledContentColor
            )
        ) {
            Text(text = "START", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}
