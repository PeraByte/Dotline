# Dotline — Dots & Boxes

A premium, fully-offline **Dots and Boxes** (grid capture) game for Android, built
with **Kotlin + Jetpack Compose** and an MVVM architecture.

> Connect the dots. Capture the boxes. Conquer the grid.

---

## ✨ Features

- **Two game modes** — local *Player vs Player* (pass & play) and *Player vs Bot*
  with a genuinely strategic AI (captures when it can, plays safe, and sacrifices
  the smallest possible chain when forced).
- **Authentic rules** — completing the 4th side of a box claims it **and grants an
  extra turn**; the player with the most boxes when the grid fills up wins.
- **Three board sizes** — Small (4×4), Medium (5×5) and Large (6×6) dots.
- **Premium, animated UI** — animated line drawing, box-fill capture animation,
  animated turn transitions, tap feedback pulses, soft gradients and rounded cards.
- **Light & dark themes** — follows the system, with an in-app toggle.
- **HD branded backdrops** — every screen has its own high-resolution, theme-aware
  backdrop (gradient + soft brand glows + dot-grid + fine film grain).
- **Private** — no permissions, no network, no analytics, no third-party SDKs.

---

## 🧱 Tech stack

| Area            | Choice                                             |
|-----------------|----------------------------------------------------|
| Language        | Kotlin 2.0                                          |
| UI              | Jetpack Compose (Material 3)                         |
| Architecture    | MVVM (`GameViewModel` + immutable `GameUiState`)    |
| Splash          | Android 12+ SplashScreen API (`core-splashscreen`)  |
| Min / Target SDK| 24 / 35 (compileSdk 35 — AGP 8.6.1's tested level)  |
| Dependencies    | Compose BOM, Activity-Compose, Lifecycle-ViewModel, core-splashscreen — nothing heavy |

> **Targeting API 36 (Android 16)?** AGP 8.6.1 is only *tested* up to compileSdk 35,
> so `compileSdk = 36` shows an "untested" warning. To move to 36 cleanly, bump the
> toolchain in `gradle/libs.versions.toml` to a newer AGP (e.g. `agp = "8.9.1"`) and
> Gradle wrapper (`gradle-8.11.1`), then set `compileSdk`/`targetSdk = 36`. API 36
> isn't required by Google Play yet, so staying on 35 is recommended for now.

---

## 📂 Project structure

```
app/src/main/java/com/koasac/dotsandboxes/
├── MainActivity.kt                 # Splash install + edge-to-edge + Compose host
├── game/
│   ├── model/GameModels.kt         # Player, Edge, GameMode, BoardSize, GameUiState …
│   ├── GameEngine.kt               # Pure rules: grid, box detection, scoring
│   ├── BotPlayer.kt                # Strategic AI
│   └── GameViewModel.kt            # Turn flow, scoring, bot scheduling (MVVM)
└── ui/
    ├── DotlineApp.kt               # Theme + navigation + system bars
    ├── theme/                      # Color, Type, Theme (+ custom AppPalette)
    ├── navigation/AppNavigation.kt # Tiny back-stack navigator (no extra deps)
    ├── components/                 # Board, ScoreBoard, TurnIndicator, dialog, controls, icons
    └── screens/                    # Home, Game, About, Privacy
```

---

## 🚀 Getting started

### Option A — Android Studio (recommended)

1. Open **Android Studio** (Koala / Ladybug or newer).
2. **File → Open** and select this project folder.
3. Let Gradle sync. The project uses the version catalog in `gradle/libs.versions.toml`.
4. Pick a device/emulator (API 24+) and press **Run ▶**.

> The included `local.properties` points at the SDK. If your SDK lives elsewhere,
> update `sdk.dir` (or delete the file and let Studio regenerate it).

### Option B — Command line

```bash
# Debug APK
./gradlew assembleDebug

# Release App Bundle (minified + resource-shrunk, ready for Play)
./gradlew bundleRelease
```

The debug APK lands in `app/build/outputs/apk/debug/`, and the release bundle in
`app/build/outputs/bundle/release/`.

> Requires JDK 17–21. Android Studio's bundled JBR works out of the box.

---

## 📦 App size & HD assets

The release **AAB is ~37 MB** (verified). The Kotlin/Compose app itself is tiny
(~2 MB after R8); the size comes from the **HD branded backdrops** in
`app/src/main/res/drawable-nodpi/` (~36 MB across 8 images), which are intentionally
shipped to every device.

Relevant release settings in `app/build.gradle.kts`:

- `isMinifyEnabled = true` — R8 still shrinks/optimises the code.
- `isShrinkResources = false` — so the backdrop assets are always retained.
- `isCrunchPngs = false` — keeps the pre-rendered PNGs at their intended size.

### Adjusting the size
The backdrops are generated, so the footprint is fully tunable:

```powershell
# Smaller (e.g. ~18 MB total): lower resolution / grain
powershell -ExecutionPolicy Bypass -File tools/generate_backgrounds.ps1 -Width 900 -Height 1900 -Grain 0.04

# Larger: raise -Width / -Height / -Grain
powershell -ExecutionPolicy Bypass -File tools/generate_backgrounds.ps1 -Width 1320 -Height 2780 -Grain 0.07
```

> Want a **minimal** build instead? Delete `app/src/main/res/drawable-nodpi/bg_*.png`,
> remove the `backdropRes(...)` backdrop layer in `ui/DotlineApp.kt`, and set
> `isShrinkResources = true` — that yields a ~3–5 MB download.

---

## 🎨 Branding assets

Generated brand assets live in `branding/`:

- `logo_512.png` — 512×512 Play Store app icon
- `logo_mark_512.png` — transparent mark only
- `feature_graphic.png` — 1024×500 Play Store feature graphic

Regenerate them anytime with:

```powershell
# App icon + store assets
powershell -ExecutionPolicy Bypass -File tools/generate_icons.ps1

# HD per-screen backdrops (drawable-nodpi/bg_*.png)
powershell -ExecutionPolicy Bypass -File tools/generate_backgrounds.ps1
```

Launcher icons use an **adaptive icon** (vector foreground + colour background)
for API 26+, with generated PNG fallbacks for API 24–25.

---

## 📜 Privacy

Dotline collects nothing, tracks nothing and shares nothing — see
[`docs/PRIVACY_POLICY.md`](docs/PRIVACY_POLICY.md) for the plain-text version and
[`docs/privacy_policy_google_sites.html`](docs/privacy_policy_google_sites.html)
for a decorated, paste-ready Google Sites version.
