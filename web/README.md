# Black Jack - Web Browser Edition

A fully-fledged, zero-dependency, luxury Black Jack casino game built with modern HTML5, CSS3, and procedural Web Audio API.

---

## Live Publishing Options (Under 60 Seconds)

You can publish this web game to the world for free using any of the following platforms:

### 1. GitHub Pages (Recommended)
1. Push this repository to GitHub.
2. In your GitHub repository, navigate to **Settings** > **Pages**.
3. Under **Build and deployment** > **Branch**, select `main` (or `master`) and set folder to `/web` (or deploy from a `gh-pages` branch).
4. Click **Save**. Your game will be live globally at `https://<your-username>.github.io/<repo-name>/`!

### 2. Netlify Drop (Instant Drag & Drop)
1. Visit [Netlify Drop](https://app.netlify.com/drop).
2. Drag and drop the `web` folder directly onto the browser window.
3. Your game is instantly deployed with a custom live HTTPS URL (e.g., `https://blackjack-casino.netlify.app`).

### 3. Itch.io (HTML5 Playable in Browser)
1. Zip the contents of the `web` directory (`index.html`, `style.css`, `game.js`, `audio.js`, `achievements.js`).
2. Log into [Itch.io](https://itch.io) and create a **New Project**.
3. Set **Kind of project** to **HTML** ("This file will be played in the browser").
4. Upload your zip file and check the box **"This file will be played in the browser"**.
5. Save and publish!

### 4. Vercel
```bash
cd web
npx vercel deploy --prod
```

---

## Features
- **Authentic Casino Rules**: 6-deck casino shoe, Black Jack pays 3:2, dealer stands on 17, double down, surrender, and insurance.
- **10 Casino Achievements & Trophies**:
  - First Victory (Bronze)
  - Natural 21 (Silver)
  - High Stakes (Silver)
  - Five-Card Charlie (Gold)
  - High Roller (Gold)
  - Hot Streak (Silver)
  - Unstoppable (Gold)
  - High Society (Gold)
  - Whale Status (Platinum)
  - The Comeback (Platinum)
- **Procedural Web Audio API**: Crisp card snaps, chip clicks, win chimes, and achievement chimes without external audio dependencies.
- **Local Storage Multi-Profile System**: Player profiles, bankrolls, and statistics persist automatically across browser sessions.
- **Responsive Design**: Touch controls and responsive layout optimized for mobile phones, tablets, and 4K desktop screens.

