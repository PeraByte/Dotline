package com.koasac.dotsandboxes.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.koasac.dotsandboxes.ui.components.BodyText
import com.koasac.dotsandboxes.ui.components.InfoCard
import com.koasac.dotsandboxes.ui.components.InfoScaffold
import com.koasac.dotsandboxes.ui.components.PolicySection
import com.koasac.dotsandboxes.ui.components.SectionTitle
import com.koasac.dotsandboxes.ui.theme.LocalAppPalette

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    val palette = LocalAppPalette.current
    InfoScaffold(title = "Privacy Policy", onBack = onBack) {
        Spacer(Modifier.height(8.dp))
        InfoCard {
            SectionTitle("Your privacy comes first")
            Spacer(Modifier.height(8.dp))
            Text(
                "Last updated: June 12, 2026",
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary,
            )
            Spacer(Modifier.height(12.dp))
            BodyText(
                "Dotline is built to be completely private. The game runs entirely on your " +
                    "device and does not collect, store, share or transmit any personal " +
                    "information. This policy explains exactly what that means.",
            )
        }

        Spacer(Modifier.height(16.dp))
        InfoCard {
            PolicySection(
                "1. No Data Collection",
                "We do not collect any personal data. The app has no sign-up, no login and no " +
                    "user profiles. We never ask for your name, email, phone number, location or " +
                    "any other personal information.",
            )
            Spacer(Modifier.height(18.dp))
            PolicySection(
                "2. Offline Gameplay",
                "Dotline works fully offline. The game does not connect to the internet, and no " +
                    "game data ever leaves your device. Everything you do stays on your phone.",
            )
            Spacer(Modifier.height(18.dp))
            PolicySection(
                "3. No Tracking or Analytics",
                "We do not use any analytics, advertising, tracking or third-party SDKs. There " +
                    "are no cookies, no advertising identifiers and no behavioural tracking of " +
                    "any kind.",
            )
            Spacer(Modifier.height(18.dp))
            PolicySection(
                "4. No Permissions",
                "The app requests no Android permissions. It does not access your contacts, " +
                    "camera, microphone, storage, location or any other sensitive feature of " +
                    "your device.",
            )
            Spacer(Modifier.height(18.dp))
            PolicySection(
                "5. Children's Privacy",
                "Because the app collects no data at all, it is safe for players of every age. " +
                    "No information is gathered from anyone, including children.",
            )
            Spacer(Modifier.height(18.dp))
            PolicySection(
                "6. Changes to This Policy",
                "If this policy ever changes, the updated version will be included in a future " +
                    "release of the app along with a revised \"last updated\" date.",
            )
            Spacer(Modifier.height(18.dp))
            PolicySection(
                "7. Contact",
                "If you have any questions about this privacy policy, you can reach us at " +
                    "amnadigitalstore@gmail.com.",
            )
        }

        Spacer(Modifier.height(16.dp))
        InfoCard {
            BodyText(
                "In short: Dotline collects nothing, tracks nothing and shares nothing. " +
                    "It's just a game.",
            )
        }
        Spacer(Modifier.height(28.dp))
    }
}
