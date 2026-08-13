package com.koasac.dotsandboxes.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.koasac.dotsandboxes.game.model.GameMode
import com.koasac.dotsandboxes.game.model.GameUiState
import com.koasac.dotsandboxes.game.model.Player
import com.koasac.dotsandboxes.ui.theme.LocalAppPalette

/**
 * Match-over dialog: outcome headline, final score summary and replay / home actions.
 */
@Composable
fun ResultDialog(
    state: GameUiState,
    onReplay: () -> Unit,
    onHome: () -> Unit,
) {
    val palette = LocalAppPalette.current

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.8f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "dialogScale",
    )

    val winner = state.winner
    val humanWon = state.mode == GameMode.PLAYER_VS_BOT && winner == Player.ONE
    val botWon = state.mode == GameMode.PLAYER_VS_BOT && winner == Player.TWO

    val headline: String
    val accent: Color
    when {
        winner == null -> {
            headline = "It's a draw!"
            accent = palette.playerOne
        }
        humanWon -> {
            headline = "You win!"
            accent = palette.playerOne
        }
        botWon -> {
            headline = "Bot wins"
            accent = palette.playerTwo
        }
        else -> {
            headline = "${playerLabel(state.mode, winner)} wins!"
            accent = palette.playerColor(winner.index)
        }
    }

    Dialog(
        onDismissRequest = { /* require an explicit choice */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        Column(
            modifier = Modifier
                .scale(scale)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(palette.cardElevatedSurface)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                AppLogo(size = 40.dp)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                headline,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Final score",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
            )
            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ScoreSummaryTile(
                    label = playerLabel(state.mode, Player.ONE),
                    score = state.scoreOne,
                    accent = palette.playerOne,
                    highlight = winner == Player.ONE,
                    modifier = Modifier.weight(1f),
                )
                ScoreSummaryTile(
                    label = playerLabel(state.mode, Player.TWO),
                    score = state.scoreTwo,
                    accent = palette.playerTwo,
                    highlight = winner == Player.TWO,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(22.dp))
            GradientButton(
                text = "Play again",
                icon = AppIcons.Refresh,
                gradient = listOf(palette.playerOne, palette.playerOne.copy(alpha = 0.78f)),
                onClick = onReplay,
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.cardSurface)
                    .clickable(onClick = onHome),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Back to home",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun ScoreSummaryTile(
    label: String,
    score: Int,
    accent: Color,
    highlight: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (highlight) accent.copy(alpha = 0.12f) else palette.cardSurface)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            score.toString(),
            style = MaterialTheme.typography.displayMedium,
            color = palette.textPrimary,
            fontWeight = FontWeight.Bold,
        )
    }
}
