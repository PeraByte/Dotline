package com.koasac.dotsandboxes.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.koasac.dotsandboxes.game.GameViewModel
import com.koasac.dotsandboxes.game.model.BoardSize
import com.koasac.dotsandboxes.game.model.GameMode
import com.koasac.dotsandboxes.game.model.GameStatus
import com.koasac.dotsandboxes.ui.components.AppIcons
import com.koasac.dotsandboxes.ui.components.BoardView
import com.koasac.dotsandboxes.ui.components.IconPill
import com.koasac.dotsandboxes.ui.components.ResultDialog
import com.koasac.dotsandboxes.ui.components.ScoreBoard
import com.koasac.dotsandboxes.ui.components.TurnIndicator
import com.koasac.dotsandboxes.ui.theme.LocalAppPalette

@Composable
fun GameScreen(
    mode: GameMode,
    size: BoardSize,
    onBack: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val viewModel: GameViewModel = viewModel()

    LaunchedEffect(mode, size) { viewModel.configure(mode, size) }
    val state = viewModel.uiState

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconPill(AppIcons.Back, "Back", onClick = onBack)
            Text(
                text = when (mode) {
                    GameMode.PLAYER_VS_PLAYER -> "Player vs Player"
                    GameMode.PLAYER_VS_BOT -> "Player vs Bot"
                },
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            )
            IconPill(AppIcons.Refresh, "Restart", onClick = viewModel::restart)
        }

        Spacer(Modifier.height(18.dp))
        ScoreBoard(state)

        Spacer(Modifier.weight(1f))
        TurnIndicator(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp),
        )
        BoardView(
            state = state,
            onEdgeClicked = viewModel::onEdgeClicked,
        )
        Spacer(Modifier.weight(1f))

        Text(
            text = "Complete a box to claim it and earn another turn.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }

    if (state.status == GameStatus.FINISHED) {
        ResultDialog(
            state = state,
            onReplay = viewModel::restart,
            onHome = onBack,
        )
    }
}
