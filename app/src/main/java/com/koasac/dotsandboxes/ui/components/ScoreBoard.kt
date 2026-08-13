package com.koasac.dotsandboxes.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.koasac.dotsandboxes.game.model.GameMode
import com.koasac.dotsandboxes.game.model.GameStatus
import com.koasac.dotsandboxes.game.model.GameUiState
import com.koasac.dotsandboxes.game.model.Player
import com.koasac.dotsandboxes.ui.theme.LocalAppPalette

fun playerLabel(mode: GameMode, player: Player): String = when (mode) {
    GameMode.PLAYER_VS_PLAYER -> if (player == Player.ONE) "Player 1" else "Player 2"
    GameMode.PLAYER_VS_BOT -> if (player == Player.ONE) "You" else "Bot"
}

@Composable
fun ScoreBoard(state: GameUiState, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PlayerScoreCard(
            label = playerLabel(state.mode, Player.ONE),
            score = state.scoreOne,
            accent = LocalAppPalette.current.playerOne,
            active = state.status == GameStatus.PLAYING && state.currentPlayer == Player.ONE,
            showExtraTurn = state.extraTurnAwarded && state.currentPlayer == Player.ONE,
            modifier = Modifier.weight(1f),
        )
        PlayerScoreCard(
            label = playerLabel(state.mode, Player.TWO),
            score = state.scoreTwo,
            accent = LocalAppPalette.current.playerTwo,
            active = state.status == GameStatus.PLAYING && state.currentPlayer == Player.TWO,
            showExtraTurn = state.extraTurnAwarded && state.currentPlayer == Player.TWO,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PlayerScoreCard(
    label: String,
    score: Int,
    accent: Color,
    active: Boolean,
    showExtraTurn: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val borderColor by animateColorAsState(
        targetValue = if (active) accent else palette.boardBorder,
        label = "scoreBorder",
    )
    val scale by animateFloatAsState(
        targetValue = if (active) 1f else 0.97f,
        label = "scoreScale",
    )
    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .background(palette.cardSurface)
            .border(BorderStroke(if (active) 2.dp else 1.dp, borderColor), RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                score.toString(),
                style = MaterialTheme.typography.displayMedium,
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold,
            )
            AnimatedVisibility(
                visible = showExtraTurn,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        "Extra turn!",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
