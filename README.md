# Black Jack

A casino-grade, zero-dependency Black Jack game engineered for both **Native Desktop** (macOS, Windows, Linux) and **Web Browsers** (HTML5, CSS3, Web Audio API).

Featuring authentic Las Vegas casino rules, 2.5D dynamic chip stacks, customizable table felts, persistent multi-user profiles, 10 unlockable milestone trophies, and real-time procedural audio synthesis with zero external media files.

---

## Highlights

- **Dual Release Formats**: Run as a self-contained native desktop app (no Java installation required by end users) or host as a zero-dependency web application on GitHub Pages, Netlify, or Itch.io.
- **Authentic Vegas Rules**: 6-deck shoe with shuffle penetration, Natural 21 Black Jack paying 3:2, dealer stands on 17, insurance, double down, and surrender.
- **Procedural Audio Synthesizer**: Chip clinks, card snaps, win chimes, blackjack fanfares, and bust sounds generated dynamically via mathematical waveforms. No missing audio files, no CORS issues.
- **2.5D Realistic Chip Stacks**: Authentic casino denominations ($10, $25, $50, $100, $500) rendered with edge stripes, center inlays, and realistic stack physics.
- **10 Casino Achievements & Trophies**: Persistent milestone tracking with golden unlock notifications and an interactive trophy cabinet.
- **Local Profile Persistence**: Multi-user profiles with tracked bankrolls, lifetime hands won, win percentages, highest streaks, and total wagered amounts.
- **Customizable Felt Themes**: Emerald Green, Royal Navy Blue, High-Roller Onyx, and Burgundy Wine.
- **Strict Quality Standards**: 100% clean compilation with zero warnings under `javac -Xlint:all` and zero third-party runtime dependencies.

---

## Editions

### 1. Web Browser Edition (`web/`)
A lightweight, high-performance static web application built with vanilla HTML5, CSS3, and JavaScript. Optimized for touchscreens, mobile devices, tablets, and 4K desktop displays.

To preview locally:
```bash
python3 -m http.server 8000 --directory web
```
Then open `http://localhost:8000` in your browser.

#### Instant Publishing
- **GitHub Pages**: Set repository **Settings** > **Pages** to deploy from branch `main` and folder `/web`. Live in under 60 seconds.
- **Netlify Drop**: Drag and drop the `web/` folder directly onto [app.netlify.com/drop](https://app.netlify.com/drop).
- **Itch.io**: Compress the contents of `web/` into a zip file and upload as an HTML5 in-browser playable game.

---

### 2. Native Desktop Edition (`src/`)
Built with Java 21 and Swing, utilizing Java's official `jpackage` bundler to package a self-contained native application that includes an optimized runtime and high-resolution squircle app icon.

#### Run Pre-Packaged Native macOS App
```bash
open "dist/Black Jack.app"
```

#### Build Native Desktop Packages Locally
- **macOS**:
  ```bash
  ./scripts/package-mac.sh
  ```
  Produces `dist/Black Jack.app` and `dist/BlackJack-macOS.zip`.
- **Windows**:
  ```cmd
  scripts\package-windows.bat
  ```
  Produces `dist\Black Jack\Black Jack.exe` with desktop and start menu shortcuts.
- **Cross-Platform Executable JAR**:
  ```bash
  javac -Xlint:all -d target/classes $(find src/main/java -name "*.java")
  cp src/main/resources/icon.png target/classes/icon.png
  jar cfe target/Blackjack.jar blackjack.Main -C target/classes .
  java -jar target/Blackjack.jar
  ```

---

## Casino Rules & Mechanics

| Rule | Specification |
| :--- | :--- |
| **Shoe Size** | 6 Standard 52-Card Decks (312 cards total) |
| **Cut Card / Shuffle** | Automatic reshuffle when 75% penetration is reached |
| **Black Jack Payout** | 3:2 on initial two-card 21 (`A♠` + `10/J/Q/K`) |
| **Dealer Rules** | Dealer stands on all 17s (hard and soft 17) |
| **Double Down** | Available on initial two-card hand; delivers exactly one card |
| **Insurance** | Offered when dealer shows an Ace; pays 2:1 against dealer Black Jack |
| **Surrender** | Late surrender available on initial two cards; refunds 50% of wager |
| **Table Minimum / Maximum** | $10 minimum bet / $2,500 maximum bet |

---

## Achievements & Trophies

Both editions feature 10 persistent casino milestone achievements:

| Trophy | Name | Requirement |
| :--- | :--- | :--- |
| [Trophy] | **First Victory** | Win your first hand at the table |
| [Trophy] | **Natural 21** | Deal a 2-card Black Jack (`A` + 10-value card) |
| [Trophy] | **High Stakes** | Double down and win the hand |
| [Trophy] | **Five-Card Charlie** | Accumulate 5 cards without busting |
| [Trophy] | **High Roller** | Place a single wager of $500 or more |
| [Trophy] | **Hot Streak** | Win 3 consecutive hands in a row |
| [Trophy] | **Unstoppable** | Win 5 consecutive hands in a row |
| [Trophy] | **High Society** | Reach a bankroll of $5,000 |
| [Trophy] | **Whale Status** | Reach a bankroll of $10,000 |
| [Trophy] | **The Comeback** | Win a hand after falling below $50 in chips |

---

## Repository Structure

```
BlackjackGame/
├── .github/
│   └── workflows/
│       └── release-native.yml      # CI/CD: Multi-platform native builds on release
├── scripts/
│   ├── GenerateIcon.java           # Vector-based casino app icon generator
│   ├── package-mac.sh              # macOS jpackage native build script
│   └── package-windows.bat         # Windows jpackage native build script
├── src/
│   ├── main/
│   │   ├── java/blackjack/         # Java Desktop application source
│   │   │   ├── Achievement.java    # Trophy milestone definitions & logic
│   │   │   ├── AchievementsDialog.java # Custom casino trophy cabinet modal
│   │   │   ├── BlackjackUI.java    # Main table UI & game loop
│   │   │   ├── CardPanel.java      # Anti-aliased playing card renderer
│   │   │   ├── CasinoTablePanel.java # Felt table & 2.5D chip tray
│   │   │   ├── ChipButton.java     # Interactive casino denomination chip
│   │   │   ├── GameManager.java    # Core deck, shoe, and betting engine
│   │   │   ├── HistoryDialog.java  # Custom session hand history modal
│   │   │   ├── Main.java           # Entrypoint & macOS dock integration
│   │   │   ├── Player.java         # Profile, stats, and achievements model
│   │   │   ├── SoundManager.java   # Procedural waveform audio synthesizer
│   │   │   ├── UserDialog.java     # Profile creation and edit dialog
│   │   │   ├── UserManager.java    # JSON multi-profile persistence
│   │   │   └── UserSelectFrame.java# Casino lobby & profile selector
│   │   └── resources/
│   │       └── icon.png            # Application & window icon
│   └── test/java/blackjack/        # Automated unit test suites
├── web/                            # Web Browser Edition
│   ├── index.html                  # Semantic responsive HTML5 markup
│   ├── style.css                   # Dark casino felt & chip styling
│   ├── game.js                     # 6-deck shoe, rules, and canvas chip renderer
│   ├── audio.js                    # Web Audio API procedural sound engine
│   ├── achievements.js             # Client achievement manager & notifications
│   └── README.md                   # Web publishing guide
├── DEPLOY.md                       # Comprehensive distribution guide
└── pom.xml                         # Maven configuration
```

---

## Multi-Platform Release Automation

An automated GitHub Actions workflow is provided in [`.github/workflows/release-native.yml`](file:///.github/workflows/release-native.yml).

Pushing a version tag triggers automated cross-compilation across runners:
```bash
git tag v1.0.0
git push origin v1.0.0
```
This automatically builds and attaches the following release assets to your GitHub Release:
- **macOS**: `BlackJack.dmg` and `BlackJack-macOS.zip`
- **Windows**: `BlackJack-Windows.zip` (containing `Black Jack.exe`)
- **Linux**: `BlackJack-Linux.deb` and `BlackJack-Linux.tar.gz`

---

## License

This project is open-source and available under the [MIT License](LICENSE).
