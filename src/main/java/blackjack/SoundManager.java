package blackjack;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SoundManager {

    private static SoundManager instance;

    private boolean muted;
    private final ExecutorService soundPool;

    private byte[] chipSound;
    private byte[] chipShuffleSound;
    private byte[] cardSlideSound;
    private byte[] cardSnapSound;
    private byte[] cardFlipSound;
    private byte[] winSound;
    private byte[] blackjackSound;
    private byte[] bustSound;
    private byte[] pushSound;
    private byte[] clickSound;

    private static final AudioFormat FORMAT = new AudioFormat(44100f, 16, 1, true, false);

    private SoundManager() {
        this.muted = false;
        this.soundPool = Executors.newFixedThreadPool(3, r -> {
            Thread t = new Thread(r, "Blackjack-Audio-Thread");
            t.setDaemon(true);
            return t;
        });

        try {
            generateAudioClips();
        } catch (Throwable t) {
            // Audio generation fallback
            muted = true;
        }
    }

    public static synchronized SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public void toggleMute() {
        this.muted = !this.muted;
    }

    private void generateAudioClips() {
        chipSound = synthesizeChipClink();
        chipShuffleSound = synthesizeChipShuffle();
        cardSlideSound = synthesizeCardSlide();
        cardSnapSound = synthesizeCardSnap();
        cardFlipSound = synthesizeCardFlip();
        winSound = synthesizeWinChime();
        blackjackSound = synthesizeBlackjackFanfare();
        bustSound = synthesizeBustSound();
        pushSound = synthesizePushSound();
        clickSound = synthesizeClickSound();
    }

    private void playPcm(byte[] pcmData) {
        if (muted || pcmData == null || pcmData.length == 0) {
            return;
        }

        soundPool.submit(() -> {
            try {
                ByteArrayInputStream bais = new ByteArrayInputStream(pcmData);
                AudioInputStream ais = new AudioInputStream(bais, FORMAT, pcmData.length / 2);
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                clip.start();
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
            } catch (Throwable ignored) {
                // Ignore audio hardware errors
            }
        });
    }

    public void playChip() {
        playPcm(chipSound);
    }

    public void playChipShuffle() {
        playPcm(chipShuffleSound);
    }

    public void playCardSlide() {
        playPcm(cardSlideSound);
    }

    public void playCardSnap() {
        playPcm(cardSnapSound);
    }

    public void playCardFlip() {
        playPcm(cardFlipSound);
    }

    public void playWin() {
        playPcm(winSound);
    }

    public void playBlackjack() {
        playPcm(blackjackSound);
    }

    public void playAchievement() {
        playPcm(blackjackSound);
    }

    public void playBust() {
        playPcm(bustSound);
    }

    public void playPush() {
        playPcm(pushSound);
    }

    public void playClick() {
        playPcm(clickSound);
    }

    // --- Procedural PCM Waveform Synthesizers ---

    private byte[] synthesizeChipClink() {
        int sampleRate = 44100;
        double duration = 0.08; // 80ms
        int totalSamples = (int) (sampleRate * duration);
        byte[] buffer = new byte[totalSamples * 2];

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / sampleRate;
            double envelope = Math.exp(-t * 60.0);
            double wave1 = Math.sin(2.0 * Math.PI * 2800 * t);
            double wave2 = Math.sin(2.0 * Math.PI * 4200 * t) * 0.6;
            double wave3 = Math.sin(2.0 * Math.PI * 1400 * t) * 0.3;
            double sample = (wave1 + wave2 + wave3) * envelope * 0.45;

            short s = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, (int) (sample * 32767)));
            buffer[i * 2] = (byte) (s & 0xff);
            buffer[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return buffer;
    }

    private byte[] synthesizeCardSlide() {
        int sampleRate = 44100;
        double duration = 0.12; // 120ms
        int totalSamples = (int) (sampleRate * duration);
        byte[] buffer = new byte[totalSamples * 2];
        java.util.Random rnd = new java.util.Random(42);

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / sampleRate;
            // Attack-decay envelope for sliding
            double envelope = Math.sin(Math.PI * (t / duration));
            // Filtered white noise with subtle friction tone
            double noise = (rnd.nextDouble() * 2.0 - 1.0);
            double friction = Math.sin(2.0 * Math.PI * 750 * t) * 0.25;
            double sample = (noise * 0.75 + friction) * envelope * 0.25;

            short s = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, (int) (sample * 32767)));
            buffer[i * 2] = (byte) (s & 0xff);
            buffer[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return buffer;
    }

    private byte[] synthesizeCardFlip() {
        int sampleRate = 44100;
        double duration = 0.09; // 90ms
        int totalSamples = (int) (sampleRate * duration);
        byte[] buffer = new byte[totalSamples * 2];

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / sampleRate;
            double envelope = Math.exp(-t * 50.0);
            double freq = 900.0 - 400.0 * (t / duration);
            double sample = Math.sin(2.0 * Math.PI * freq * t) * envelope * 0.35;

            short s = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, (int) (sample * 32767)));
            buffer[i * 2] = (byte) (s & 0xff);
            buffer[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return buffer;
    }

    private byte[] synthesizeWinChime() {
        int sampleRate = 44100;
        double duration = 0.65; // 650ms
        int totalSamples = (int) (sampleRate * duration);
        byte[] buffer = new byte[totalSamples * 2];

        // Arpeggio notes: C5 (523), E5 (659), G5 (784), C6 (1046)
        double[] notes = { 523.25, 659.25, 783.99, 1046.50 };
        double noteDuration = 0.12;

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / sampleRate;
            double sample = 0.0;

            for (int n = 0; n < notes.length; n++) {
                double noteStart = n * noteDuration;
                if (t >= noteStart) {
                    double noteTime = t - noteStart;
                    double env = Math.exp(-noteTime * 6.0);
                    double harmonic1 = Math.sin(2.0 * Math.PI * notes[n] * noteTime);
                    double harmonic2 = Math.sin(2.0 * Math.PI * notes[n] * 2.0 * noteTime) * 0.3;
                    sample += (harmonic1 + harmonic2) * env * 0.25;
                }
            }

            short s = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, (int) (sample * 32767)));
            buffer[i * 2] = (byte) (s & 0xff);
            buffer[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return buffer;
    }

    private byte[] synthesizeBlackjackFanfare() {
        int sampleRate = 44100;
        double duration = 1.0; // 1.0s
        int totalSamples = (int) (sampleRate * duration);
        byte[] buffer = new byte[totalSamples * 2];

        // Fanfare notes: C5 (523), G5 (784), C6 (1046), E6 (1318), G6 (1568)
        double[] notes = { 523.25, 783.99, 1046.50, 1318.51, 1567.98 };
        double noteDuration = 0.14;

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / sampleRate;
            double sample = 0.0;

            for (int n = 0; n < notes.length; n++) {
                double noteStart = n * noteDuration;
                if (t >= noteStart) {
                    double noteTime = t - noteStart;
                    double decay = (n == notes.length - 1) ? 3.0 : 7.0;
                    double env = Math.exp(-noteTime * decay);
                    double tone = Math.sin(2.0 * Math.PI * notes[n] * noteTime);
                    double sparkle = Math.sin(2.0 * Math.PI * notes[n] * 3.0 * noteTime) * 0.15;
                    sample += (tone + sparkle) * env * 0.22;
                }
            }

            short s = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, (int) (sample * 32767)));
            buffer[i * 2] = (byte) (s & 0xff);
            buffer[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return buffer;
    }

    private byte[] synthesizeBustSound() {
        int sampleRate = 44100;
        double duration = 0.45; // 450ms
        int totalSamples = (int) (sampleRate * duration);
        byte[] buffer = new byte[totalSamples * 2];

        // Descending low notes: F3 (174), D3 (146), B2 (123)
        double[] notes = { 174.61, 146.83, 123.47 };
        double noteDuration = 0.13;

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / sampleRate;
            double sample = 0.0;

            for (int n = 0; n < notes.length; n++) {
                double noteStart = n * noteDuration;
                if (t >= noteStart) {
                    double noteTime = t - noteStart;
                    double env = Math.exp(-noteTime * 7.0);
                    double tone = Math.sin(2.0 * Math.PI * notes[n] * noteTime);
                    sample += tone * env * 0.3;
                }
            }

            short s = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, (int) (sample * 32767)));
            buffer[i * 2] = (byte) (s & 0xff);
            buffer[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return buffer;
    }

    private byte[] synthesizePushSound() {
        int sampleRate = 44100;
        double duration = 0.35; // 350ms
        int totalSamples = (int) (sampleRate * duration);
        byte[] buffer = new byte[totalSamples * 2];

        // Double neutral tone G4 (392)
        double noteFreq = 392.0;

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / sampleRate;
            double sample = 0.0;

            if (t < 0.12) {
                double env = Math.exp(-t * 12.0);
                sample = Math.sin(2.0 * Math.PI * noteFreq * t) * env * 0.25;
            } else if (t >= 0.15 && t < 0.30) {
                double t2 = t - 0.15;
                double env = Math.exp(-t2 * 12.0);
                sample = Math.sin(2.0 * Math.PI * noteFreq * t2) * env * 0.25;
            }

            short s = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, (int) (sample * 32767)));
            buffer[i * 2] = (byte) (s & 0xff);
            buffer[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return buffer;
    }

    private byte[] synthesizeClickSound() {
        int sampleRate = 44100;
        double duration = 0.03; // 30ms
        int totalSamples = (int) (sampleRate * duration);
        byte[] buffer = new byte[totalSamples * 2];

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / sampleRate;
            double env = Math.exp(-t * 120.0);
            double sample = Math.sin(2.0 * Math.PI * 1800.0 * t) * env * 0.2;

            short s = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, (int) (sample * 32767)));
            buffer[i * 2] = (byte) (s & 0xff);
            buffer[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return buffer;
    }

    private byte[] synthesizeChipShuffle() {
        int sampleRate = 44100;
        double duration = 0.22; // 220ms
        int totalSamples = (int) (sampleRate * duration);
        byte[] buffer = new byte[totalSamples * 2];

        double[] taps = { 0.0, 0.035, 0.075, 0.12, 0.165 };
        double[] freqs = { 2600.0, 3100.0, 2400.0, 3300.0, 2800.0 };

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / sampleRate;
            double sample = 0.0;

            for (int k = 0; k < taps.length; k++) {
                if (t >= taps[k]) {
                    double dt = t - taps[k];
                    double env = Math.exp(-dt * 65.0);
                    sample += Math.sin(2.0 * Math.PI * freqs[k] * dt) * env * 0.22;
                }
            }

            short s = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, (int) (sample * 32767)));
            buffer[i * 2] = (byte) (s & 0xff);
            buffer[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return buffer;
    }

    private byte[] synthesizeCardSnap() {
        int sampleRate = 44100;
        double duration = 0.05; // 50ms
        int totalSamples = (int) (sampleRate * duration);
        byte[] buffer = new byte[totalSamples * 2];

        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / sampleRate;
            double env = Math.exp(-t * 90.0);
            double noise = (Math.random() * 2.0 - 1.0) * 0.4;
            double tone = Math.sin(2.0 * Math.PI * 1200.0 * t) * 0.35;
            double sample = (noise + tone) * env * 0.35;

            short s = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, (int) (sample * 32767)));
            buffer[i * 2] = (byte) (s & 0xff);
            buffer[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return buffer;
    }
}

