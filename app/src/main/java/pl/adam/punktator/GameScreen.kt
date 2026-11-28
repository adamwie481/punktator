package pl.adam.punktator

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PositiveSteps = listOf(50L, 100L, 200L, 500L)   // +0,5 +1 +2 +5
private val NegativeSteps = listOf(-50L, -100L)             // -0,5 -1

@Composable
fun GameScreen(
    players: List<Player>,
    hasHistory: Boolean,
    undoLabel: String?,
    onAddPoints: (Int, Long) -> Unit,
    onUndo: () -> Unit,
    onFinish: () -> Unit
) {
    // rememberSaveable: otwarte okna przetrwają obrót ekranu.
    var customForPlayerId by rememberSaveable { mutableStateOf<Int?>(null) }
    var confirmFinish by rememberSaveable { mutableStateOf(false) }

    // Gdy są już jakieś punkty, "wstecz" i "ZAKOŃCZ" pytają o potwierdzenie.
    BackHandler(enabled = hasHistory) { confirmFinish = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Gra",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Button(
                onClick = { if (hasHistory) confirmFinish = true else onFinish() },
                modifier = Modifier.height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldColor,
                    contentColor = OnGoldColor
                )
            ) {
                Text(text = "ZAKOŃCZ", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items = players, key = { it.id }) { player ->
                PlayerCard(
                    player = player,
                    onAddPoints = { amount -> onAddPoints(player.id, amount) },
                    onCustom = { customForPlayerId = player.id }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onUndo,
            enabled = hasHistory,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = TextSecondary,
                disabledContentColor = DisabledContentColor
            )
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Undo, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (undoLabel != null) "COFNIJ: $undoLabel" else "COFNIJ",
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    customForPlayerId?.let { playerId ->
        players.firstOrNull { it.id == playerId }?.let { player ->
            CustomPointsDialog(
                playerName = player.name,
                onDismiss = { customForPlayerId = null },
                onConfirm = { amount ->
                    onAddPoints(playerId, amount)
                    customForPlayerId = null
                }
            )
        }
    }

    if (confirmFinish) {
        AlertDialog(
            onDismissRequest = { confirmFinish = false },
            containerColor = CardColor,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Zakończyć grę?") },
            text = { Text("Zobaczysz ranking końcowy. Wyniki są zapisane na telefonie.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmFinish = false
                        onFinish()
                    }
                ) {
                    Text("ZAKOŃCZ", color = GoldColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmFinish = false }) {
                    Text("WRÓĆ DO GRY", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun PlayerCard(
    player: Player,
    onAddPoints: (Long) -> Unit,
    onCustom: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = player.name,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                Text(
                    text = formatScore(player.score),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PositiveSteps.forEach { amount ->
                    PointButton(player.name, amount) { onAddPoints(amount) }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NegativeSteps.forEach { amount ->
                    PointButton(player.name, amount) { onAddPoints(amount) }
                }

                OutlinedButton(
                    onClick = onCustom,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "Własna liczba punktów dla ${player.name}" },
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldColor)
                ) {
                    Text("Własna")
                }
            }
        }
    }
}

@Composable
private fun RowScope.PointButton(
    playerName: String,
    amount: Long,
    onClick: () -> Unit
) {
    val negative = amount < 0

    Button(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .semantics { contentDescription = "$playerName ${formatDelta(amount)}" },
        contentPadding = PaddingValues(horizontal = 4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (negative) NegativeButtonColor else PositiveButtonColor,
            contentColor = if (negative) NegativeButtonText else GoldColor
        )
    ) {
        Text(text = formatDelta(amount), fontWeight = FontWeight.Bold)
    }
}
