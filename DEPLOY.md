# Black Jack - Publishing & Deployment Guide

This project supports two release targets:
1. **Self-Contained Native Desktop App** (macOS `.app` / `.dmg`, Windows `.exe`, Linux `.deb`)
2. **Web Browser Edition** (`web/` - playable in any browser on desktop, tablet, or mobile)

---

## 1. Native Desktop App (No Java Installation Required by Players)

Using Java's built-in `jpackage` tool, the game is bundled into a native operating system application with an embedded lightweight runtime and a custom high-resolution casino app icon. End users **do not need Java installed** on their computers to play.

### macOS Native App Bundle

To build the native macOS application on your Mac:

```bash
# Run the automated build script
./scripts/package-mac.sh
```

This generates:
- **`dist/Black Jack.app`**: The native macOS application bundle. You can drag it into `/Applications` or double-click to launch directly.
- **`dist/BlackJack-macOS.zip`**: Compressed archive ready to send to friends or upload to itch.io / GitHub Releases.

To launch the native app directly from terminal:
```bash
open "dist/Black Jack.app"
```

### Windows Native Executable (`.exe`)

On Windows, run:
```cmd
scripts\package-windows.bat
```
This generates `dist\Black Jack\Black Jack.exe` with desktop and start menu shortcuts.

### Automated Multi-Platform GitHub Releases

A GitHub Actions workflow is included at [`.github/workflows/release-native.yml`](file:///.github/workflows/release-native.yml).
Whenever you tag a commit (e.g., `git tag v1.0.0 && git push origin v1.0.0`) or trigger it manually from the GitHub Actions tab, it compiles and packages native binaries simultaneously:
- **macOS**: `BlackJack.dmg` and `BlackJack-macOS.zip`
- **Windows**: `BlackJack-Windows.zip` (containing `Black Jack.exe`)
- **Linux**: `BlackJack-Linux.deb` and `BlackJack-Linux.tar.gz`

The release workflow automatically publishes these installers to your GitHub repository's **Releases** page so players worldwide can download the native binary for their platform.

---

## 2. Publishing the Web Game to the World (Free, Instant)

The `web/` folder is a self-contained, high-performance HTML5/CSS3/JavaScript web application with zero external dependencies and offline procedural sound synthesis.

### Option A: GitHub Pages (Under 1 Minute)
1. Commit and push this project to a GitHub repository.
2. In GitHub, go to **Settings** > **Pages**.
3. Under **Build and deployment**:
   - Source: `Deploy from a branch`
   - Branch: `main` (or `master`)
   - Folder: `/web`
4. Click **Save**. Within 60 seconds, your game is live globally at:
   `https://<your-username>.github.io/<repo-name>/`

### Option B: Netlify Drop (10 Seconds, No Code Needed)
1. Go to [https://app.netlify.com/drop](https://app.netlify.com/drop).
2. Drag and drop the `web/` folder directly onto the page.
3. Your game is immediately deployed with a custom HTTPS link.

### Option C: Itch.io (Playable in Browser)
1. Zip the contents inside `web/` (select `index.html`, `style.css`, `game.js`, `audio.js`, `achievements.js` and compress to `Blackjack-Web.zip`).
2. Go to [Itch.io Dashboard](https://itch.io/dashboard) > **Create New Project**.
3. Set **Kind of project** to **HTML** ("This file will be played in the browser").
4. Upload `Blackjack-Web.zip` and tick **"This file will be played in the browser"**.
5. Set Viewport dimensions: **1200 x 820** (responsive enabled).
6. Save and publish.

---

## 3. Desktop Standalone JAR Build (For Developers)

If you only want the lightweight cross-platform JAR:

```bash
# Using Java 21+
javac -Xlint:all -d target/classes $(find src/main/java -name "*.java")
cp src/main/resources/icon.png target/classes/icon.png
jar cfe target/Blackjack.jar blackjack.Main -C target/classes .

# Run the game
java -jar target/Blackjack.jar
```

---

## 4. Game Features Included in Both Versions
- **Official Vegas Rules**: 6-Deck casino shoe, Black Jack pays 3:2, dealer stands on 17, double down, surrender, and insurance.
- **10 Casino Achievements & Trophies**:
  - `First Victory` (Win your first hand)
  - `Natural 21` (Blackjack on initial deal)
  - `High Stakes` (Double down and win)
  - `Five-Card Charlie` (Draw 5 cards without busting)
  - `High Roller` ($500+ bet)
  - `Hot Streak` (3 consecutive wins)
  - `Unstoppable` (5 consecutive wins)
  - `High Society` ($5,000+ chip bankroll)
  - `Whale Status` ($10,000+ chip bankroll)
  - `The Comeback` (Win after falling below $50)
- **Custom App & Window Icon**: High-resolution luxury squircle casino medallion with playing cards and gold inlay chip.
- **Local Persistence**: Player accounts, win rates, bankrolls, and unlocked achievements persist automatically.
- **Procedural Audio**: Real-time synthesized chip clinks, card snaps, win chimes, and achievement fanfares.
- **Table Felt Themes**: Classic Emerald Green, Royal Navy Blue, High-Roller Onyx, and Burgundy Wine.
