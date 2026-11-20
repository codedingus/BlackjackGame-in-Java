/**
 * Black Jack - Casino Achievements & Milestones Engine
 */

const ACHIEVEMENTS_DATA = [
    {
        id: "FIRST_WIN",
        title: "First Victory",
        desc: "Win your first hand at the table.",
        tier: "BRONZE"
    },
    {
        id: "NATURAL_21",
        title: "Natural 21",
        desc: "Hit a natural Blackjack on initial deal.",
        tier: "SILVER"
    },
    {
        id: "DOUBLE_DOWN_HERO",
        title: "High Stakes",
        desc: "Double down and win the hand.",
        tier: "SILVER"
    },
    {
        id: "FIVE_CARD_CHARLIE",
        title: "Five-Card Charlie",
        desc: "Draw 5 cards without busting.",
        tier: "GOLD"
    },
    {
        id: "HIGH_ROLLER",
        title: "High Roller",
        desc: "Place a single bet of $500 or more.",
        tier: "GOLD"
    },
    {
        id: "WIN_STREAK_3",
        title: "Hot Streak",
        desc: "Win 3 consecutive hands in a row.",
        tier: "SILVER"
    },
    {
        id: "WIN_STREAK_5",
        title: "Unstoppable",
        desc: "Win 5 consecutive hands in a row.",
        tier: "GOLD"
    },
    {
        id: "BANKROLL_5K",
        title: "High Society",
        desc: "Grow your bankroll to $5,000 chips.",
        tier: "GOLD"
    },
    {
        id: "BANKROLL_10K",
        title: "Whale Status",
        desc: "Grow your bankroll to $10,000 chips.",
        tier: "PLATINUM"
    },
    {
        id: "SURVIVOR",
        title: "The Comeback",
        desc: "Win a hand after having less than $50 chips.",
        tier: "PLATINUM"
    }
];

class AchievementsManager {
    constructor() {
        this.achievements = ACHIEVEMENTS_DATA;
    }

    getAll() {
        return this.achievements;
    }

    checkRound(player, outcome, handContext) {
        if (!player) return [];
        const newlyUnlocked = [];

        const tryUnlock = (id) => {
            if (!player.achievements) player.achievements = [];
            if (!player.achievements.includes(id)) {
                player.achievements.push(id);
                const found = this.achievements.find(a => a.id === id);
                if (found) {
                    newlyUnlocked.push(found);
                }
            }
        };

        // High Roller
        if (handContext.currentBet >= 500) {
            tryUnlock("HIGH_ROLLER");
        }

        // Win-dependent
        if (outcome === "WIN" || outcome === "BLACKJACK") {
            tryUnlock("FIRST_WIN");

            if (outcome === "BLACKJACK") {
                tryUnlock("NATURAL_21");
            }

            if (handContext.wasDoubleDown) {
                tryUnlock("DOUBLE_DOWN_HERO");
            }

            if (handContext.playerCardsCount >= 5 && handContext.playerScore <= 21) {
                tryUnlock("FIVE_CARD_CHARLIE");
            }

            if (player.winStreak >= 3) {
                tryUnlock("WIN_STREAK_3");
            }
            if (player.winStreak >= 5) {
                tryUnlock("WIN_STREAK_5");
            }

            if (handContext.chipsBeforeHand < 50) {
                tryUnlock("SURVIVOR");
            }
        }

        // Bankroll thresholds
        if (player.tokens >= 5000) {
            tryUnlock("BANKROLL_5K");
        }
        if (player.tokens >= 10000) {
            tryUnlock("BANKROLL_10K");
        }

        if (newlyUnlocked.length > 0) {
            if (window.soundEngine) {
                window.soundEngine.playAchievement();
            }
            newlyUnlocked.forEach((ach, index) => {
                setTimeout(() => {
                    this.showToast(ach);
                }, index * 1200);
            });
        }

        return newlyUnlocked;
    }

    showToast(ach) {
        const toast = document.getElementById('achievement-toast');
        const titleEl = document.getElementById('toast-title');
        const descEl = document.getElementById('toast-desc');

        if (!toast || !titleEl || !descEl) return;

        titleEl.textContent = `TROPHY UNLOCKED [${ach.tier}]`;
        descEl.textContent = `${ach.title} - ${ach.desc}`;

        toast.classList.add('show');
        setTimeout(() => {
            toast.classList.remove('show');
        }, 3500);
    }

    renderModal(player) {
        const container = document.getElementById('trophies-list');
        const summaryEl = document.getElementById('trophies-summary');
        const fillEl = document.getElementById('trophy-progress-fill');
        if (!container) return;

        const unlocked = (player && player.achievements) ? player.achievements : [];
        const total = this.achievements.length;
        const count = unlocked.length;
        const pct = Math.round((count / total) * 100);

        if (summaryEl) summaryEl.textContent = `${count} / ${total} UNLOCKED (${pct}%)`;
        if (fillEl) fillEl.style.width = `${pct}%`;

        container.innerHTML = '';
        this.achievements.forEach(ach => {
            const isUnlocked = unlocked.includes(ach.id);
            const card = document.createElement('div');
            card.className = `achievement-card ${isUnlocked ? 'unlocked' : ''}`;
            card.innerHTML = `
                <div class="ach-icon">${isUnlocked ? '★' : '•'}</div>
                <div class="ach-info">
                    <div class="ach-title">${ach.title} <span class="ach-tier">[${ach.tier}]</span></div>
                    <div class="ach-desc">${ach.desc}</div>
                </div>
                <div class="ach-status">${isUnlocked ? 'UNLOCKED' : 'LOCKED'}</div>
            `;
            container.appendChild(card);
        });
    }
}

window.achievementsManager = new AchievementsManager();

