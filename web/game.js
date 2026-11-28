/**
 * Black Jack - Core Game Engine
 * Author & Creator: codedingus
 * License: Open-play attribution required.
 * Unaltered attribution and watermarks must be preserved.
 */

const GAME_METADATA = Object.freeze({
    title: "Black Jack",
    creator: "codedingus",
    attribution: "Crafted by codedingus. All Rights Reserved.",
    version: "1.0.0"
});

console.log(`%c ♠ BLACK JACK ♠ %c Crafted by ${GAME_METADATA.creator} | Free to Play | All Rights Reserved`, 
    "background: #0f3d24; color: #d4af37; font-weight: bold; padding: 4px 8px; border-radius: 4px 0 0 4px;",
    "background: #111827; color: #e5e7eb; padding: 4px 8px; border-radius: 0 4px 4px 0;");

// Card Constants
const SUITS = ['♠', '♥', '♦', '♣'];
const RANKS = ['2', '3', '4', '5', '6', '7', '8', '9', '10', 'J', 'Q', 'K', 'A'];

class Card {
    constructor(suit, rank) {
        this.suit = suit;
        this.rank = rank;
        this.isRed = (suit === '♥' || suit === '♦');
        if (['J', 'Q', 'K'].includes(rank)) {
            this.value = 10;
        } else if (rank === 'A') {
            this.value = 11;
        } else {
            this.value = parseInt(rank, 10);
        }
    }
}

class Deck {
    constructor(numDecks = 6) {
        this.numDecks = numDecks;
        this.cards = [];
        this.reset();
    }

    reset() {
        this.cards = [];
        for (let d = 0; d < this.numDecks; d++) {
            for (const suit of SUITS) {
                for (const rank of RANKS) {
                    this.cards.push(new Card(suit, rank));
                }
            }
        }
        this.shuffle();
    }

    shuffle() {
        for (let i = this.cards.length - 1; i > 0; i--) {
            const j = Math.floor(Math.random() * (i + 1));
            [this.cards[i], this.cards[j]] = [this.cards[j], this.cards[i]];
        }
    }

    deal() {
        if (this.cards.length < 52) {
            this.reset();
        }
        return this.cards.pop();
    }

    get remaining() {
        return this.cards.length;
    }
}

class Hand {
    constructor() {
        this.cards = [];
    }

    addCard(card) {
        this.cards.push(card);
    }

    getValue() {
        let val = 0;
        let aces = 0;
        for (const card of this.cards) {
            val += card.value;
            if (card.rank === 'A') aces++;
        }
        while (val > 21 && aces > 0) {
            val -= 10;
            aces--;
        }
        return val;
    }

    isBlackjack() {
        return this.cards.length === 2 && this.getValue() === 21;
    }

    isBusted() {
        return this.getValue() > 21;
    }

    getDisplayScore() {
        const val = this.getValue();
        if (this.isBlackjack()) return '21 (BJ)';
        return `${val}`;
    }
}

class GameManager {
    constructor() {
        this.deck = new Deck(6);
        this.playerHand = null;
        this.dealerHand = null;
        this.state = 'BETTING'; // BETTING, PLAYING, DEALER_TURN, ROUND_OVER

        this.currentBet = 0;
        this.lastBet = 0;
        this.insuranceBet = 0;
        this.selectedChip = 50;
        this.wasDoubleDown = false;
        this.chipsBeforeHand = 1000;

        this.handHistory = [];
        this.totalDiscarded = 0;
        this.themes = ['theme-green', 'theme-blue', 'theme-onyx', 'theme-wine'];
        this.currentThemeIdx = 0;

        // User Manager
        this.initUsers();

        // UI references
        this.bindDOMElements();
        this.attachEventListeners();
        this.renderStartScreen();
    }

    // --- USER MANAGEMENT ---

    initUsers() {
        const stored = localStorage.getItem('blackjack_profiles');
        if (stored) {
            try {
                this.profiles = JSON.parse(stored);
            } catch (e) {
                this.profiles = [];
            }
        } else {
            this.profiles = [];
        }

        if (this.profiles.length === 0) {
            this.profiles.push({
                name: 'Player',
                tokens: 1000,
                wins: 0,
                losses: 0,
                pushes: 0,
                winStreak: 0,
                highestWinStreak: 0,
                achievements: []
            });
        }

        const activeName = localStorage.getItem('blackjack_active_user');
        this.activeUser = this.profiles.find(p => p.name === activeName) || this.profiles[0];
        this.saveProfiles();
    }

    saveProfiles() {
        localStorage.setItem('blackjack_profiles', JSON.stringify(this.profiles));
        localStorage.setItem('blackjack_active_user', this.activeUser.name);
    }

    createProfile(name) {
        if (!name || !name.trim()) return null;
        const clean = name.trim();
        if (this.profiles.some(p => p.name.toLowerCase() === clean.toLowerCase())) {
            alert('A player with that name already exists.');
            return null;
        }
        const newPlayer = {
            name: clean,
            tokens: 1000,
            wins: 0,
            losses: 0,
            pushes: 0,
            winStreak: 0,
            highestWinStreak: 0,
            achievements: []
        };
        this.profiles.push(newPlayer);
        this.activeUser = newPlayer;
        this.saveProfiles();
        return newPlayer;
    }

    setActiveProfile(name) {
        const found = this.profiles.find(p => p.name.toLowerCase() === name.toLowerCase());
        if (found) {
            this.activeUser = found;
            this.saveProfiles();
            this.renderStartScreen();
            this.updateHeaderStats();
        }
    }

    resetActiveProfile() {
        if (!confirm(`Reset bankroll and stats for ${this.activeUser.name}?`)) return;
        this.activeUser.tokens = 1000;
        this.activeUser.wins = 0;
        this.activeUser.losses = 0;
        this.activeUser.pushes = 0;
        this.activeUser.winStreak = 0;
        this.saveProfiles();
        this.renderStartScreen();
        this.updateHeaderStats();
    }

    // --- DOM BINDINGS ---

    bindDOMElements() {
        // Screens
        this.startScreen = document.getElementById('start-screen');
        this.gameScreen = document.getElementById('game-screen');

        // Start screen elements
        this.heroAvatar = document.getElementById('user-avatar-initial');
        this.heroName = document.getElementById('user-hero-name');
        this.heroChips = document.getElementById('user-hero-chips');
        this.heroTrophies = document.getElementById('user-hero-trophies');
        this.heroWinRate = document.getElementById('hero-winrate');
        this.heroRecord = document.getElementById('hero-record');
        this.heroStreak = document.getElementById('hero-streak');

        // Header elements
        this.hdrPlayerName = document.getElementById('hdr-player-name');
        this.hdrChips = document.getElementById('hdr-chips');
        this.hdrBet = document.getElementById('hdr-bet');
        this.hdrStatsBadge = document.getElementById('hdr-stats-badge');

        // Table elements
        this.dealerCards = document.getElementById('dealer-cards');
        this.playerCards = document.getElementById('player-cards');
        this.dealerScoreLabel = document.getElementById('dealer-score-label');
        this.playerScoreLabel = document.getElementById('player-score-label');
        this.statusLabel = document.getElementById('game-status-label');
        this.bettingSpot = document.getElementById('betting-spot');
        this.betSpotSub = document.getElementById('bet-spot-sub');
        this.betAmountPill = document.getElementById('bet-amount-pill');
        this.shoeCount = document.getElementById('shoe-count');
        this.discardCount = document.getElementById('discard-count');
        this.outcomeBanner = document.getElementById('outcome-banner');
        this.bannerText = document.getElementById('banner-text');
        this.chipStackCanvas = document.getElementById('chip-stack-canvas');
        this.ctxStack = this.chipStackCanvas.getContext('2d');

        // Controls
        this.chipButtons = document.querySelectorAll('.chip-btn');
        this.btnClear = document.getElementById('btn-clear');
        this.btnDoubleBet = document.getElementById('btn-double-bet');
        this.btnAllIn = document.getElementById('btn-all-in');
        this.btnRebet = document.getElementById('btn-rebet');
        this.btnDeal = document.getElementById('btn-deal');

        this.btnHit = document.getElementById('btn-hit');
        this.btnStand = document.getElementById('btn-stand');
        this.btnDoubleDown = document.getElementById('btn-double-down');
        this.btnInsurance = document.getElementById('btn-insurance');
        this.btnSurrender = document.getElementById('btn-surrender');

        this.btnNewHand = document.getElementById('btn-new-hand');
        this.btnRebetDeal = document.getElementById('btn-rebet-deal');
    }

    // --- EVENT LISTENERS ---

    attachEventListeners() {
        // Start screen actions
        document.getElementById('btn-enter-table').addEventListener('click', () => {
            window.soundEngine.playClick();
            this.enterTable();
        });
        document.getElementById('btn-switch-user').addEventListener('click', () => {
            window.soundEngine.playClick();
            this.openUserSelectionModal();
        });
        document.getElementById('btn-new-user').addEventListener('click', () => {
            window.soundEngine.playClick();
            const name = prompt('Enter player name:');
            if (name) {
                if (this.createProfile(name)) {
                    this.renderStartScreen();
                }
            }
        });
        document.getElementById('btn-reset-user').addEventListener('click', () => {
            window.soundEngine.playClick();
            this.resetActiveProfile();
        });

        // Header controls
        document.getElementById('btn-leave-table').addEventListener('click', () => {
            window.soundEngine.playClick();
            document.getElementById('modal-confirm-leave').classList.add('active');
        });
        document.getElementById('btn-confirm-leave').addEventListener('click', () => {
            window.soundEngine.playClick();
            document.getElementById('modal-confirm-leave').classList.remove('active');
            this.leaveTable();
        });
        document.getElementById('btn-theme').addEventListener('click', () => {
            window.soundEngine.playClick();
            this.cycleTheme();
        });
        document.getElementById('btn-trophies').addEventListener('click', () => {
            window.soundEngine.playClick();
            window.achievementsManager.renderModal(this.activeUser);
            document.getElementById('modal-trophies').classList.add('active');
        });
        document.getElementById('btn-history').addEventListener('click', () => {
            window.soundEngine.playClick();
            this.renderHistoryModal();
            document.getElementById('modal-history').classList.add('active');
        });
        document.getElementById('btn-rebuy').addEventListener('click', () => {
            window.soundEngine.playClick();
            this.activeUser.tokens += 1000;
            this.saveProfiles();
            this.updateHeaderStats();
            this.updateControlStates();
            alert('Reloaded +$1,000 chips!');
        });
        document.getElementById('btn-rules').addEventListener('click', () => {
            window.soundEngine.playClick();
            document.getElementById('modal-rules').classList.add('active');
        });
        const soundBtn = document.getElementById('btn-sound');
        soundBtn.addEventListener('click', () => {
            const isMuted = window.soundEngine.toggleMute();
            soundBtn.textContent = isMuted ? 'SOUND: OFF' : 'SOUND: ON';
        });

        // Modal close buttons
        document.querySelectorAll('.btn-close-modal').forEach(btn => {
            btn.addEventListener('click', (e) => {
                window.soundEngine.playClick();
                e.target.closest('.modal-backdrop').classList.remove('active');
            });
        });

        // Chip selection
        this.chipButtons.forEach(btn => {
            btn.addEventListener('click', () => {
                const amt = parseInt(btn.dataset.amount, 10);
                this.selectChip(amt);
                this.addBet(amt);
            });
        });

        // Betting circle click
        this.bettingSpot.addEventListener('click', (e) => {
            if (this.state === 'BETTING') {
                this.addBet(this.selectedChip);
            }
        });
        this.bettingSpot.addEventListener('contextmenu', (e) => {
            e.preventDefault();
            if (this.state === 'BETTING' && this.currentBet > 0) {
                this.currentBet = Math.max(0, this.currentBet - this.selectedChip);
                window.soundEngine.playChip();
                this.updateHeaderStats();
                this.renderChipStack();
                this.updateControlStates();
            }
        });

        // Action Buttons
        this.btnClear.addEventListener('click', () => {
            if (this.state === 'BETTING') {
                this.currentBet = 0;
                window.soundEngine.playClick();
                this.updateHeaderStats();
                this.renderChipStack();
                this.updateControlStates();
            }
        });

        this.btnDoubleBet.addEventListener('click', () => {
            if (this.state === 'BETTING' && this.currentBet > 0) {
                if (this.currentBet * 2 <= this.activeUser.tokens) {
                    this.currentBet *= 2;
                    window.soundEngine.playChip();
                    this.updateHeaderStats();
                    this.renderChipStack();
                    this.updateControlStates();
                }
            }
        });

        this.btnAllIn.addEventListener('click', () => {
            if (this.state === 'BETTING' && this.activeUser.tokens > 0) {
                this.currentBet = this.activeUser.tokens;
                window.soundEngine.playChip();
                this.updateHeaderStats();
                this.renderChipStack();
                this.updateControlStates();
            }
        });

        this.btnRebet.addEventListener('click', () => {
            if (this.state === 'BETTING' && this.lastBet > 0 && this.lastBet <= this.activeUser.tokens) {
                this.currentBet = this.lastBet;
                window.soundEngine.playChip();
                this.updateHeaderStats();
                this.renderChipStack();
                this.updateControlStates();
            }
        });

        this.btnDeal.addEventListener('click', () => this.startDeal());
        this.btnHit.addEventListener('click', () => this.hit());
        this.btnStand.addEventListener('click', () => this.stand());
        this.btnDoubleDown.addEventListener('click', () => this.doubleDown());
        this.btnInsurance.addEventListener('click', () => this.takeInsurance());
        this.btnSurrender.addEventListener('click', () => this.surrender());
        this.btnNewHand.addEventListener('click', () => this.startNewRound());
        this.btnRebetDeal.addEventListener('click', () => {
            if (this.lastBet <= this.activeUser.tokens) {
                this.currentBet = this.lastBet;
                this.startDeal();
            }
        });

        // Keyboard navigation
        window.addEventListener('keydown', (e) => {
            if (e.key === ' ' || e.key === 'Enter') {
                e.preventDefault();
                if (this.state === 'BETTING' && this.currentBet > 0) this.startDeal();
                else if (this.state === 'PLAYING') this.hit();
                else if (this.state === 'ROUND_OVER') this.startNewRound();
            } else if (e.key === 's' || e.key === 'S') {
                if (this.state === 'PLAYING') this.stand();
            } else if (e.key === 'd' || e.key === 'D') {
                if (this.state === 'PLAYING' && this.canDoubleDown()) this.doubleDown();
            } else if (e.key === 'u' || e.key === 'U') {
                if (this.state === 'PLAYING' && this.canSurrender()) this.surrender();
            } else if (e.key === 'i' || e.key === 'I') {
                if (this.state === 'PLAYING' && this.canTakeInsurance()) this.takeInsurance();
            } else if (e.key >= '1' && e.key <= '5') {
                const map = { '1': 10, '2': 25, '3': 50, '4': 100, '5': 500 };
                this.selectChip(map[e.key]);
                if (this.state === 'BETTING') this.addBet(map[e.key]);
            } else if (e.key === 'Escape') {
                document.querySelectorAll('.modal-backdrop.active').forEach(m => m.classList.remove('active'));
            }
        });
    }

    // --- SCREEN NAVIGATION ---

    renderStartScreen() {
        const u = this.activeUser;
        this.heroAvatar.textContent = u.name.charAt(0).toUpperCase();
        this.heroName.textContent = u.name;
        this.heroChips.textContent = `$${u.tokens.toLocaleString()} CHIPS`;
        const achCount = u.achievements ? u.achievements.length : 0;
        this.heroTrophies.textContent = `${achCount} / 10 TROPHIES`;

        const totalHands = u.wins + u.losses + u.pushes;
        const winRate = totalHands > 0 ? ((u.wins / totalHands) * 100).toFixed(1) : '0.0';
        this.heroWinRate.textContent = `${winRate}%`;
        this.heroRecord.textContent = `${u.wins} - ${u.losses}`;
        this.heroStreak.textContent = `${u.winStreak}`;
    }

    enterTable() {
        this.startScreen.classList.remove('active');
        this.gameScreen.classList.add('active');
        this.updateHeaderStats();
        this.startNewRound();
    }

    leaveTable() {
        this.saveProfiles();
        this.gameScreen.classList.remove('active');
        this.startScreen.classList.add('active');
        this.renderStartScreen();
    }

    cycleTheme() {
        document.body.classList.remove(this.themes[this.currentThemeIdx]);
        this.currentThemeIdx = (this.currentThemeIdx + 1) % this.themes.length;
        document.body.classList.add(this.themes[this.currentThemeIdx]);
    }

    selectChip(amount) {
        this.selectedChip = amount;
        this.chipButtons.forEach(btn => {
            btn.classList.toggle('active', parseInt(btn.dataset.amount, 10) === amount);
        });
        this.betSpotSub.textContent = `+ $${amount} / CLICK`;
        window.soundEngine.playClick();
    }

    addBet(amount) {
        if (this.state !== 'BETTING') return;
        if (this.currentBet + amount <= this.activeUser.tokens) {
            this.currentBet += amount;
            window.soundEngine.playChip();
            this.updateHeaderStats();
            this.renderChipStack();
            this.updateControlStates();
        }
    }

    updateHeaderStats() {
        this.hdrPlayerName.textContent = this.activeUser.name;
        this.hdrChips.textContent = `$${this.activeUser.tokens.toLocaleString()}`;
        this.hdrBet.textContent = `$${this.currentBet.toLocaleString()}`;

        const total = this.activeUser.wins + this.activeUser.losses + this.activeUser.pushes;
        const pct = total > 0 ? Math.round((this.activeUser.wins / total) * 100) : 0;
        this.hdrStatsBadge.textContent = `W: ${this.activeUser.wins}  |  L: ${this.activeUser.losses}  |  P: ${this.activeUser.pushes} (${pct}%)`;

        this.betAmountPill.textContent = `$${this.currentBet.toLocaleString()}`;
        this.shoeCount.textContent = `${this.deck.remaining} Cards`;
        this.discardCount.textContent = `${this.totalDiscarded} Cards`;
    }

    // --- 2.5D CHIP STACK CANVAS RENDERING ---

    renderChipStack() {
        const cvs = this.chipStackCanvas;
        const ctx = this.ctxStack;
        ctx.clearRect(0, 0, cvs.width, cvs.height);

        const promptEl = document.getElementById('bet-spot-prompt');
        if (this.currentBet <= 0) {
            promptEl.style.display = 'flex';
            return;
        }
        promptEl.style.display = 'none';

        // Greedy decomposition into chips
        const denoms = [
            { val: 500, color: '#7D28A5', stripe: '#F5AF2D' },
            { val: 100, color: '#1C1E24', stripe: '#D4AF37' },
            { val: 50,  color: '#D7262D', stripe: '#FFFFFF' },
            { val: 25,  color: '#188746', stripe: '#FFFFFF' },
            { val: 10,  color: '#1E64D2', stripe: '#FFFFFF' }
        ];

        let remainder = this.currentBet;
        const stack = [];
        for (const d of denoms) {
            while (remainder >= d.val && stack.length < 8) {
                stack.push(d);
                remainder -= d.val;
            }
        }

        const cx = cvs.width / 2;
        const baseY = cvs.height - 24;
        const chipW = 50;
        const chipH = 10;
        const layerOffset = 5;

        // Shadow on felt
        ctx.fillStyle = 'rgba(0, 0, 0, 0.45)';
        ctx.beginPath();
        ctx.ellipse(cx, baseY + 6, 26, 7, 0, 0, Math.PI * 2);
        ctx.fill();

        // Stack cylinders from bottom to top
        stack.forEach((chip, i) => {
            const x = cx - chipW / 2;
            const y = baseY - (i * layerOffset);

            // Cylinder body
            ctx.fillStyle = chip.color;
            ctx.beginPath();
            ctx.roundRect(x, y, chipW, chipH, 4);
            ctx.fill();

            // Edge spots
            ctx.fillStyle = chip.stripe;
            ctx.fillRect(x + 10, y, 4, chipH);
            ctx.fillRect(x + chipW - 14, y, 4, chipH);

            // Rim separation
            ctx.strokeStyle = 'rgba(0,0,0,0.4)';
            ctx.strokeRect(x, y, chipW, chipH);
        });

        // Top Chip Ellipse
        const topChip = stack[stack.length - 1];
        const topY = baseY - ((stack.length - 1) * layerOffset) - 4;
        const ew = chipW;
        const eh = 20;

        ctx.fillStyle = topChip.color;
        ctx.beginPath();
        ctx.ellipse(cx, topY + eh / 2, ew / 2, eh / 2, 0, 0, Math.PI * 2);
        ctx.fill();

        // Edge stripe tabs
        ctx.strokeStyle = topChip.stripe;
        ctx.lineWidth = 3;
        for (let a = 0; a < 4; a++) {
            const rad = (Math.PI / 4) + (a * Math.PI / 2);
            ctx.beginPath();
            ctx.moveTo(cx + Math.cos(rad) * (ew * 0.35), (topY + eh / 2) + Math.sin(rad) * (eh * 0.35));
            ctx.lineTo(cx + Math.cos(rad) * (ew * 0.48), (topY + eh / 2) + Math.sin(rad) * (eh * 0.48));
            ctx.stroke();
        }

        // Gold Ring
        ctx.strokeStyle = '#D4AF37';
        ctx.lineWidth = 1.5;
        ctx.beginPath();
        ctx.ellipse(cx, topY + eh / 2, ew * 0.3, eh * 0.3, 0, 0, Math.PI * 2);
        ctx.stroke();

        // Text
        ctx.fillStyle = topChip.val >= 100 ? '#FDE047' : '#FFFFFF';
        ctx.font = 'bold 11px Arial';
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText(`$${topChip.val}`, cx, topY + eh / 2 + 1);
    }

    // --- GAMEPLAY FLOW ---

    startDeal() {
        if (this.state !== 'BETTING' || this.currentBet <= 0) return;
        if (this.currentBet > this.activeUser.tokens) return;

        this.chipsBeforeHand = this.activeUser.tokens;
        this.activeUser.tokens -= this.currentBet;
        this.lastBet = this.currentBet;
        this.insuranceBet = 0;
        this.wasDoubleDown = false;
        this.state = 'PLAYING';

        this.hideOutcomeBanner();
        window.soundEngine.playCardSlide();

        this.playerHand = new Hand();
        this.dealerHand = new Hand();

        this.dealerCards.innerHTML = '';
        this.playerCards.innerHTML = '';

        // Deal 4 cards animated
        const dealSequence = [
            { target: 'player', card: this.deck.deal(), hidden: false },
            { target: 'dealer', card: this.deck.deal(), hidden: false },
            { target: 'player', card: this.deck.deal(), hidden: false },
            { target: 'dealer', card: this.deck.deal(), hidden: true }
        ];

        dealSequence.forEach((step, idx) => {
            setTimeout(() => {
                if (step.target === 'player') {
                    this.playerHand.addCard(step.card);
                    this.renderCard(this.playerCards, step.card, false);
                    this.playerScoreLabel.textContent = `Player : ${this.playerHand.getDisplayScore()}`;
                } else {
                    this.dealerHand.addCard(step.card);
                    this.renderCard(this.dealerCards, step.card, step.hidden);
                    if (!step.hidden) {
                        this.dealerScoreLabel.textContent = `Dealer : ${step.card.value}`;
                    }
                }
                window.soundEngine.playCardSlide();

                if (idx === dealSequence.length - 1) {
                    this.afterInitialDeal();
                }
            }, idx * 220);
        });

        this.updateHeaderStats();
        this.updateControlStates();
    }

    afterInitialDeal() {
        const playerBJ = this.playerHand.isBlackjack();
        const dealerBJ = this.dealerHand.isBlackjack();

        if (playerBJ || dealerBJ) {
            this.revealDealerHoleCard();
            if (playerBJ && dealerBJ) {
                this.endRound('Push! Both have Blackjack', 'PUSH', this.currentBet);
            } else if (playerBJ) {
                const profit = Math.round(this.currentBet * 1.5);
                this.endRound(`BLACKJACK! 3:2 Payout! (+$${profit})`, 'BLACKJACK', this.currentBet + profit);
            } else {
                this.endRound('Dealer has Blackjack! Dealer Wins', 'LOSS', 0);
            }
        } else {
            this.statusLabel.textContent = 'Your Turn';
            this.updateControlStates();
        }
    }

    renderCard(container, card, isHidden) {
        const cardEl = document.createElement('div');
        cardEl.className = `playing-card ${isHidden ? 'flipped' : ''}`;
        cardEl.dataset.suit = card.suit;
        cardEl.dataset.rank = card.rank;

        cardEl.innerHTML = `
            <div class="card-inner">
                <div class="card-face ${card.isRed ? 'red' : ''}">
                    <div class="card-corner-top">
                        <span class="card-val">${card.rank}</span>
                        <span class="card-suit-pip">${card.suit}</span>
                    </div>
                    <div class="card-center-pip">${card.suit}</div>
                    <div class="card-corner-bottom">
                        <span class="card-val">${card.rank}</span>
                        <span class="card-suit-pip">${card.suit}</span>
                    </div>
                </div>
                <div class="card-back"></div>
            </div>
        `;
        container.appendChild(cardEl);
    }

    revealDealerHoleCard() {
        const holeCardEl = this.dealerCards.children[1];
        if (holeCardEl) {
            holeCardEl.classList.remove('flipped');
            window.soundEngine.playCardFlip();
        }
        this.dealerScoreLabel.textContent = `Dealer : ${this.dealerHand.getDisplayScore()}`;
    }

    hit() {
        if (this.state !== 'PLAYING') return;
        window.soundEngine.playCardSlide();
        const c = this.deck.deal();
        this.playerHand.addCard(c);
        this.renderCard(this.playerCards, c, false);
        this.playerScoreLabel.textContent = `Player : ${this.playerHand.getDisplayScore()}`;

        if (this.playerHand.isBusted()) {
            this.revealDealerHoleCard();
            this.endRound('BUST! Dealer Wins', 'LOSS', 0);
        } else if (this.playerHand.getValue() === 21) {
            this.stand();
        } else {
            this.updateControlStates();
        }
    }

    stand() {
        if (this.state !== 'PLAYING') return;
        this.state = 'DEALER_TURN';
        this.statusLabel.textContent = "Dealer's Turn";
        this.revealDealerHoleCard();
        this.updateControlStates();

        const dealerStep = () => {
            if (this.dealerHand.getValue() < 17) {
                setTimeout(() => {
                    window.soundEngine.playCardSlide();
                    const c = this.deck.deal();
                    this.dealerHand.addCard(c);
                    this.renderCard(this.dealerCards, c, false);
                    this.dealerScoreLabel.textContent = `Dealer : ${this.dealerHand.getDisplayScore()}`;
                    dealerStep();
                }, 400);
            } else {
                this.resolveFinalScores();
            }
        };

        setTimeout(dealerStep, 400);
    }

    resolveFinalScores() {
        const pScore = this.playerHand.getValue();
        const dScore = this.dealerHand.getValue();

        if (dScore > 21) {
            this.endRound(`Dealer Busts! You Win (+$${this.currentBet})`, 'WIN', this.currentBet * 2);
        } else if (pScore > dScore) {
            this.endRound(`You Win! (+$${this.currentBet})`, 'WIN', this.currentBet * 2);
        } else if (pScore < dScore) {
            this.endRound('Dealer Wins', 'LOSS', 0);
        } else {
            this.endRound('Push (Draw)', 'PUSH', this.currentBet);
        }
    }

    doubleDown() {
        if (!this.canDoubleDown()) return;
        this.wasDoubleDown = true;
        this.activeUser.tokens -= this.currentBet;
        this.currentBet *= 2;
        this.updateHeaderStats();
        this.renderChipStack();

        window.soundEngine.playCardSlide();
        const c = this.deck.deal();
        this.playerHand.addCard(c);
        this.renderCard(this.playerCards, c, false);
        this.playerScoreLabel.textContent = `Player : ${this.playerHand.getDisplayScore()}`;

        if (this.playerHand.isBusted()) {
            this.revealDealerHoleCard();
            this.endRound('BUST! Dealer Wins', 'LOSS', 0);
        } else {
            this.stand();
        }
    }

    surrender() {
        if (!this.canSurrender()) return;
        this.revealDealerHoleCard();
        const refund = Math.floor(this.currentBet / 2);
        this.endRound(`Surrendered: Returned $${refund}`, 'LOSS', refund);
    }

    takeInsurance() {
        if (!this.canTakeInsurance()) return;
        const cost = Math.floor(this.currentBet / 2);
        this.activeUser.tokens -= cost;
        this.insuranceBet = cost;
        window.soundEngine.playChip();
        this.updateHeaderStats();
        this.btnInsurance.classList.add('hidden');
        alert(`Insurance placed: $${cost}`);
    }

    canDoubleDown() {
        return this.state === 'PLAYING' &&
               this.playerHand && this.playerHand.cards.length === 2 &&
               this.activeUser.tokens >= this.currentBet;
    }

    canSurrender() {
        return this.state === 'PLAYING' &&
               this.playerHand && this.playerHand.cards.length === 2;
    }

    canTakeInsurance() {
        return this.state === 'PLAYING' &&
               this.insuranceBet === 0 &&
               this.dealerHand && this.dealerHand.cards.length > 0 &&
               this.dealerHand.cards[0].rank === 'A' &&
               this.activeUser.tokens >= Math.floor(this.currentBet / 2);
    }

    endRound(message, outcome, payout) {
        this.state = 'ROUND_OVER';
        this.statusLabel.textContent = message;

        // Sound effect
        if (outcome === 'BLACKJACK') window.soundEngine.playBlackjack();
        else if (outcome === 'WIN') window.soundEngine.playWin();
        else if (outcome === 'PUSH') window.soundEngine.playPush();
        else window.soundEngine.playBust();

        // Banner overlay
        this.showOutcomeBanner(message, outcome);

        // Insurance resolution
        let insuranceProfit = 0;
        if (this.insuranceBet > 0) {
            if (this.dealerHand.isBlackjack()) {
                const insWin = this.insuranceBet * 3;
                this.activeUser.tokens += insWin;
                insuranceProfit = this.insuranceBet * 2;
            } else {
                insuranceProfit = -this.insuranceBet;
            }
            this.insuranceBet = 0;
        }

        // Payout
        this.activeUser.tokens += payout;
        const netProfit = (payout - this.currentBet) + insuranceProfit;

        // Stats update
        if (outcome === 'WIN' || outcome === 'BLACKJACK') {
            this.activeUser.wins++;
            this.activeUser.winStreak++;
            if (this.activeUser.winStreak > this.activeUser.highestWinStreak) {
                this.activeUser.highestWinStreak = this.activeUser.winStreak;
            }
        } else if (outcome === 'LOSS') {
            this.activeUser.losses++;
            this.activeUser.winStreak = 0;
        } else {
            this.activeUser.pushes++;
        }

        // Hand History (Persistent Lifetime History per User)
        if (!this.activeUser.history) {
            this.activeUser.history = [];
        }
        const record = {
            id: this.activeUser.history.length + 1,
            outcome: outcome,
            bet: this.currentBet,
            profit: netProfit,
            pScore: this.playerHand ? this.playerHand.getDisplayScore() : '-',
            dScore: this.dealerHand ? this.dealerHand.getDisplayScore() : '-',
            timestamp: new Date().toLocaleDateString() + ' ' + new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
        };
        this.handHistory.push(record);
        this.activeUser.history.push(record);

        this.totalDiscarded += (this.playerHand.cards.length + this.dealerHand.cards.length);

        // Check Achievements
        window.achievementsManager.checkRound(this.activeUser, outcome, {
            currentBet: this.currentBet,
            wasDoubleDown: this.wasDoubleDown,
            playerCardsCount: this.playerHand.cards.length,
            playerScore: this.playerHand.getValue(),
            chipsBeforeHand: this.chipsBeforeHand
        });

        this.saveProfiles();
        this.updateHeaderStats();
        this.updateControlStates();
    }

    startNewRound() {
        this.state = 'BETTING';
        this.currentBet = 0;
        this.hideOutcomeBanner();
        this.statusLabel.textContent = 'Place Your Bet';

        this.dealerCards.innerHTML = '';
        this.playerCards.innerHTML = '';
        this.dealerScoreLabel.textContent = 'Dealer : ?';
        this.playerScoreLabel.textContent = 'Player : 0';

        this.renderChipStack();
        this.updateHeaderStats();
        this.updateControlStates();
    }

    showOutcomeBanner(text, outcome) {
        this.bannerText.textContent = text;
        const box = document.getElementById('banner-box');
        if (outcome === 'BLACKJACK') {
            box.style.borderColor = '#FDE047';
            this.bannerText.style.color = '#FDE047';
        } else if (outcome === 'WIN') {
            box.style.borderColor = '#4ADE80';
            this.bannerText.style.color = '#4ADE80';
        } else if (outcome === 'PUSH') {
            box.style.borderColor = '#93C5FD';
            this.bannerText.style.color = '#93C5FD';
        } else {
            box.style.borderColor = '#F87171';
            this.bannerText.style.color = '#F87171';
        }
        this.outcomeBanner.classList.add('show');
    }

    hideOutcomeBanner() {
        this.outcomeBanner.classList.remove('show');
    }

    updateControlStates() {
        const isBetting = (this.state === 'BETTING');
        const isPlaying = (this.state === 'PLAYING');
        const isOver = (this.state === 'ROUND_OVER');

        // Chips
        this.chipButtons.forEach(btn => {
            const amt = parseInt(btn.dataset.amount, 10);
            btn.disabled = !isBetting || (this.currentBet + amt > this.activeUser.tokens);
        });

        // Betting buttons
        this.btnClear.classList.toggle('hidden', !isBetting);
        this.btnClear.disabled = !isBetting || this.currentBet <= 0;

        this.btnDoubleBet.classList.toggle('hidden', !isBetting);
        this.btnDoubleBet.disabled = !isBetting || this.currentBet <= 0 || (this.currentBet * 2 > this.activeUser.tokens);

        this.btnAllIn.classList.toggle('hidden', !isBetting);
        this.btnAllIn.disabled = !isBetting || this.activeUser.tokens <= 0;

        this.btnRebet.classList.toggle('hidden', !isBetting);
        this.btnRebet.disabled = !isBetting || this.lastBet <= 0 || (this.lastBet > this.activeUser.tokens);

        this.btnDeal.classList.toggle('hidden', !isBetting);
        this.btnDeal.disabled = !isBetting || this.currentBet <= 0;

        // Playing buttons
        this.btnHit.classList.toggle('hidden', !isPlaying);
        this.btnStand.classList.toggle('hidden', !isPlaying);
        this.btnDoubleDown.classList.toggle('hidden', !isPlaying);
        this.btnDoubleDown.disabled = !this.canDoubleDown();

        this.btnInsurance.classList.toggle('hidden', !isPlaying || !this.canTakeInsurance());
        this.btnSurrender.classList.toggle('hidden', !isPlaying);
        this.btnSurrender.disabled = !this.canSurrender();

        // Round Over buttons
        this.btnNewHand.classList.toggle('hidden', !isOver);
        this.btnRebetDeal.classList.toggle('hidden', !isOver);
        this.btnRebetDeal.disabled = !isOver || this.lastBet <= 0 || (this.lastBet > this.activeUser.tokens);
    }

    // --- MODALS ---

    openUserSelectionModal() {
        const list = document.getElementById('user-selection-list');
        list.innerHTML = '';

        this.profiles.forEach(p => {
            const row = document.createElement('div');
            row.className = `user-item-row ${p.name === this.activeUser.name ? 'active' : ''}`;
            row.innerHTML = `
                <div class="user-item-name">${p.name} ${p.name === this.activeUser.name ? '<span style="color:#4ADE80; font-size:11px;">[ACTIVE]</span>' : ''}</div>
                <div class="user-item-chips">$${p.tokens.toLocaleString()}</div>
            `;
            row.addEventListener('click', () => {
                this.setActiveProfile(p.name);
                document.getElementById('modal-users').classList.remove('active');
            });
            list.appendChild(row);
        });

        document.getElementById('btn-modal-create-user').onclick = () => {
            const name = prompt('Enter player name:');
            if (name && this.createProfile(name)) {
                this.openUserSelectionModal();
            }
        };

        document.getElementById('modal-users').classList.add('active');
    }

    renderHistoryModal() {
        const tbody = document.getElementById('history-table-body');
        const summary = document.getElementById('history-summary');
        if (!tbody) return;

        const historyList = (this.activeUser && this.activeUser.history && this.activeUser.history.length > 0)
            ? this.activeUser.history
            : this.handHistory;

        if (historyList.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="empty-msg">No lifetime hands recorded yet for this profile.</td></tr>';
            if (summary) summary.textContent = `${this.activeUser ? this.activeUser.name : 'Player'} • Lifetime Profit: $0`;
            return;
        }

        let totalProfit = 0;
        tbody.innerHTML = '';
        historyList.slice().reverse().forEach(h => {
            totalProfit += h.profit;
            const tr = document.createElement('tr');
            const pClass = h.profit > 0 ? 'profit-pos' : (h.profit < 0 ? 'profit-neg' : 'profit-zero');
            const sign = h.profit > 0 ? '+' : '';
            tr.innerHTML = `
                <td>#${h.id}</td>
                <td><strong>${h.outcome}</strong></td>
                <td>$${h.bet}</td>
                <td class="${pClass}">${sign}$${h.profit}</td>
                <td>${h.pScore} vs ${h.dScore}</td>
            `;
            tbody.appendChild(tr);
        });

        if (summary) {
            const sign = totalProfit > 0 ? '+' : '';
            const userStr = this.activeUser ? this.activeUser.name : 'Player';
            summary.textContent = `${userStr} • ${historyList.length} Lifetime Hands • All-Time Profit: ${sign}$${totalProfit.toLocaleString()}`;
        }
    }
}

// Bootstrap
window.addEventListener('DOMContentLoaded', () => {
    window.gameManager = new GameManager();
});

