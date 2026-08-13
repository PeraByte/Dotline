package com.koasac.dotsandboxes.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.koasac.dotsandboxes.game.model.GameMode
import com.koasac.dotsandboxes.game.model.GameUiState
import com.koasac.dotsandboxes.game.model.Player
import com.koasac.dotsandboxes.ui.theme.LocalAppPalette

/**
 * Centered pill that animates between turns. Shows whose move it is, or a
 * "thinking" state while the bot plays.
 */
@Composable
fun TurnIndicator(state: GameUiState, modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current
    val accent = palette.playerColor(state.currentPlayer.index)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        AnimatedContent(
            targetState = Triple(state.currentPlayer, state.isBotThinking, state.extraTurnAwarded),
            transitionSpec = {
                (slideInVertically { it / 2 } + fadeIn(tween(220))) togetherWith
                    (slideOutVertically { -it / 2 } + fadeOut(tween(160)))
            },
            label = "turn",
        ) { (player, thinking, extra) ->
            val label = when {
                thinking -> "Bot is thinking…"
                else -> {
                    val name = playerLabel(state.mode, player)
                    val possessive = if (state.mode == GameMode.PLAYER_VS_BOT && player == Player.ONE) {
                        "Your turn"
                    } else {
                        "$name's turn"
                    }
                    if (extra) "$possessive · go again!" else possessive
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.12f))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
