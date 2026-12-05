package millionairegame;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

public class SoundManager {

    private static MediaPlayer bgmPlayer;
    private static boolean muted = false;

    private SoundManager() {
    }

    // Play short sound effects (clicks, right/wrong, lifelines)
    public static void playSfx(String fileName) {
        if (muted) return;

        URL url = SoundManager.class.getResource("sounds/" + fileName);
        if (url == null) {
            System.out.println("Warning: Missing sound file sounds/" + fileName);
            return;
        }

        AudioClip clip = new AudioClip(url.toExternalForm());
        clip.play();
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
        return muted;
    }

    public static boolean isMuted() {
        return muted;
    }
}