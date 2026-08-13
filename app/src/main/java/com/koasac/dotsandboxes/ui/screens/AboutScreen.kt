package com.koasac.dotsandboxes.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.koasac.dotsandboxes.ui.components.AppLogo
import com.koasac.dotsandboxes.ui.components.BodyText
import com.koasac.dotsandboxes.ui.components.FeatureRow
import com.koasac.dotsandboxes.ui.components.InfoCard
import com.koasac.dotsandboxes.ui.components.InfoScaffold
import com.koasac.dotsandboxes.ui.components.SectionTitle
import com.koasac.dotsandboxes.ui.theme.LocalAppPalette

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val palette = LocalAppPalette.current
    InfoScaffold(title = "About", onBack = onBack) {
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppLogo(size = 84.dp)
            Spacer(Modifier.height(14.dp))
            Text("Dotline", style = MaterialTheme.typography.displayMedium, color = palette.textPrimary)
            Spacer(Modifier.height(4.dp))
            Text(
                "Connect. Capture. Conquer.",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textSecondary,
            )
        }

        Spacer(Modifier.height(24.dp))
        InfoCard {
            SectionTitle("A modern take on a timeless classic")
            Spacer(Modifier.height(10.dp))
            BodyText(
                "Dotline is a polished, offline take on the classic pencil-and-paper game of " +
                    "dots and boxes. Take turns drawing lines between dots — complete the fourth " +
                    "side of a box to claim it and earn another turn. When the grid is full, the " +
                    "player with the most boxes wins.",
            )
            Spacer(Modifier.height(12.dp))
            BodyText(
                "It looks simple, but every line is a decision. Open a chain too early and your " +
                    "opponent sweeps the board; play patiently and a single clever sacrifice can " +
                    "swing the whole match.",
            )
        }

        Spacer(Modifier.height(16.dp))
        InfoCard {
            SectionTitle("Why you'll love it")
            Spacer(Modifier.height(16.dp))
            FeatureRow(
                "Two ways to play",
                "Challenge a friend in local pass-and-play, or test yourself against a strategic AI opponent.",
                palette.playerOne,
            )
            Spacer(Modifier.height(16.dp))
            FeatureRow(
                "Designed to feel great",
                "Smooth line and capture animations, soft gradients and a clean, distraction-free board.",
                palette.playerTwo,
            )
            Spacer(Modifier.height(16.dp))
            FeatureRow(
                "Play anywhere",
                "Fully offline, no account, no ads interrupting your turn, and three board sizes to match your mood.",
                palette.playerOne,
            )
            Spacer(Modifier.height(16.dp))
            FeatureRow(
                "Light & dark",
                "A thoughtfully tuned theme that looks crisp day or night and adapts to your device.",
                palette.playerTwo,
            )
        }

        Spacer(Modifier.height(16.dp))
        InfoCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Version", style = MaterialTheme.typography.bodyLarge, color = palette.textSecondary)
                Text("1.0.0", style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "Made with care for players who love quick, strategic games.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
        Spacer(Modifier.height(28.dp))
    }
}
