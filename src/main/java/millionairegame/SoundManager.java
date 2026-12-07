package millionairegame;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

/**
 * Static audio utility managing sound effects (SFX), looping background music (BGM),
 * and mute states.
 * Uses lightweight {@link AudioClip} instances for instant short effects (such as button clicks)
 * and {@link MediaPlayer} for looping BGM and timed SFX that trigger post-audio callbacks.
 */
public class SoundManager {

    private static final AudioClip CLICK_SFX = loadClip("click.mp3"); // click would be audio clip
    private static AudioClip currentSfx;
    private static MediaPlayer sfxPlayer;
    private static MediaPlayer bgmPlayer;
    private static boolean muted = false;

    // Prevent instantiation of static utility class
    private SoundManager() {
    }

    private static AudioClip loadClip(String fileName) {
        URL url = SoundManager.class.getResource("sounds/" + fileName);
        if (url == null) {
            System.out.println("Warning: Missing sound file sounds/" + fileName);
            return null;
        }
        return new AudioClip(url.toExternalForm());
    }

    // Play short sound effects (clicks, right/wrong, lifelines)
    public static void playSfx(String fileName) {
        if (muted) return;

        // Use the preloaded clip for instant clicks
        if ("click.mp3".equals(fileName) && CLICK_SFX != null) {
            CLICK_SFX.play();
            return;
        }

        stopSfx();
        currentSfx = loadClip(fileName);
        if (currentSfx != null) {
            currentSfx.play();
        }
    }

    /**
     * Plays a sound effect and invokes a callback once playback finishes.
     * If audio is muted or the sound file is missing, {@code onFinished} runs immediately
     * so gameplay transitions are never blocked.
     *
     * @param fileName   name of the audio file inside the {@code sounds/} resource folder
     * @param onFinished optional callback executed when the audio ends (maybe {@code null})
     */
    public static void playTimedSfx(String fileName, Runnable onFinished) {
        if (muted) {
            if (onFinished != null) {
                onFinished.run();
            }
            return;
        }

        URL url = SoundManager.class.getResource("sounds/" + fileName);
        if (url == null) {
            System.out.println("Warning: Missing sound file sounds/" + fileName);
            if (onFinished != null) {
                onFinished.run();
            }
            return;
        }

        stopSfx();
        sfxPlayer = new MediaPlayer(new Media(url.toExternalForm()));
        sfxPlayer.setMute(muted);
        sfxPlayer.setOnEndOfMedia(() -> {
            stopSfx();
            if (onFinished != null) {
                onFinished.run();
            }
        });
        sfxPlayer.play();
    }

    // Stop any currently playing sound effect
    public static void stopSfx() {
        if (currentSfx != null) {
            currentSfx.stop();
            currentSfx = null;
        }
        if (sfxPlayer != null) {
            sfxPlayer.stop();
            sfxPlayer.dispose();
            sfxPlayer = null;
        }
    }

    // Play looping background music
    public static void playBgm(String fileName) {
        stopBgm();

        URL url = SoundManager.class.getResource("sounds/" + fileName);
        if (url == null) {
            System.out.println("Warning: Missing BGM file sounds/" + fileName);
            return;
        }

        bgmPlayer = new MediaPlayer(new Media(url.toExternalForm()));
        bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        bgmPlayer.setVolume(0.35);
        bgmPlayer.setMute(muted);
        bgmPlayer.play();
    }

    public static void pauseBgm() {
        if (bgmPlayer != null) {
            bgmPlayer.pause();
        }
    }

    public static void resumeBgm() {
        if (bgmPlayer != null && !muted) {
            bgmPlayer.play();
        }
    }

    public static void stopBgm() {
        if (bgmPlayer != null) {
            bgmPlayer.stop();
            bgmPlayer.dispose();
            bgmPlayer = null;
        }
    }

    public static void toggleMute() {
        muted = !muted;
        if (bgmPlayer != null) {
            bgmPlayer.setMute(muted);
        }
        if (sfxPlayer != null) {
            sfxPlayer.setMute(muted);
        }
        if (muted && currentSfx != null) {
            currentSfx.stop();
        }
    }

    public static boolean isMuted() {
        return muted;
    }
}