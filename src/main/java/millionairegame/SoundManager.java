package millionairegame;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

public class SoundManager {

    private static final AudioClip CLICK_SFX = loadClip("click.mp3");
    private static AudioClip currentSfx;
    private static MediaPlayer sfxPlayer;
    private static MediaPlayer bgmPlayer;
    private static boolean muted = false;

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

    // Play a sound effect and trigger a callback the exact moment it finishes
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

    public static boolean toggleMute() {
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
        return muted;
    }

    public static boolean isMuted() {
        return muted;
    }
}