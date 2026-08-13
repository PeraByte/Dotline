package com.koasac.dotsandboxes.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.koasac.dotsandboxes.game.model.BoardSize
import com.koasac.dotsandboxes.game.model.GameMode
import com.koasac.dotsandboxes.ui.components.AppIcons
import com.koasac.dotsandboxes.ui.components.AppLogo
import com.koasac.dotsandboxes.ui.components.IconPill
import com.koasac.dotsandboxes.ui.components.ModeCard
import com.koasac.dotsandboxes.ui.components.SegmentedSelector
import com.koasac.dotsandboxes.ui.components.clickableNoRipple
import com.koasac.dotsandboxes.ui.theme.LocalAppPalette

@Composable
fun HomeScreen(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onStart: (GameMode, BoardSize) -> Unit,
    onAbout: () -> Unit,
    onPrivacy: () -> Unit,
) {
    val palette = LocalAppPalette.current
    var selectedSize by rememberSaveable { mutableStateOf(BoardSize.MEDIUM) }

    var shown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val appear by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(durationMillis = 520),
        label = "homeAppear",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .graphicsLayer {
                alpha = appear
                translationY = (1f - appear) * 40f
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            IconPill(
                icon = if (isDark) AppIcons.Sun else AppIcons.Moon,
                contentDescription = "Toggle theme",
                onClick = onToggleTheme,
            )
        }

        Spacer(Modifier.height(20.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppLogo(size = 92.dp)
            Spacer(Modifier.height(18.dp))
            Text(
                "Dotline",
                style = MaterialTheme.typography.displayLarge,
                color = palette.textPrimary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Connect the dots. Capture the boxes.",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(34.dp))
        SectionLabel("Choose a mode")
        Spacer(Modifier.height(12.dp))
        ModeCard(
            title = "Player vs Player",
            subtitle = "Pass & play on one device",
            icon = AppIcons.People,
            accent = palette.playerOne,
            onClick = { onStart(GameMode.PLAYER_VS_PLAYER, selectedSize) },
        )
        Spacer(Modifier.height(12.dp))
        ModeCard(
            title = "Player vs Bot",
            subtitle = "Outsmart the strategic AI",
            icon = AppIcons.Bot,
            accent = palette.playerTwo,
            onClick = { onStart(GameMode.PLAYER_VS_BOT, selectedSize) },
        )

        Spacer(Modifier.height(28.dp))
        SectionLabel("Board size")
        Spacer(Modifier.height(12.dp))
        SegmentedSelector(
            options = BoardSize.entries,
            selected = selectedSize,
            label = { "${it.label}  ${it.dots}×${it.dots}" },
            onSelected = { selectedSize = it },
        )

        Spacer(Modifier.height(32.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FooterButton("About", AppIcons.Info, onAbout, Modifier.weight(1f))
            FooterButton("Privacy", AppIcons.Lock, onPrivacy, Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = LocalAppPalette.current.textSecondary,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun FooterButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardSurface)
            .border(BorderStroke(1.dp, palette.boardBorder), RoundedCornerShape(16.dp))
            .clickableNoRipple(interaction, onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
    }
}
