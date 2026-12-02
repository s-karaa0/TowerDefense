package org.example.towerdefense;

import javafx.scene.media.AudioClip;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    private static final Map<String, AudioClip> CLIPS = new HashMap<>();
    private static final Map<String, Long> LAST_PLAYED = new HashMap<>();
    private static boolean enabled = true;
    private static double masterVolume = 0.6;

    public static void setEnabled(boolean on) { enabled = on; }
    public static boolean isEnabled() { return enabled; }
    public static void setMasterVolume(double v) {
        masterVolume = Math.max(0, Math.min(1, v));
    }

    private static AudioClip load(String name) {
        if (CLIPS.containsKey(name)) return CLIPS.get(name);
        URL url = SoundManager.class.getResource("/sounds/" + name + ".wav");
        AudioClip clip = null;
        if (url == null) {
            System.err.println("Sound fehlt: /sounds/" + name + ".wav");
        } else {
            clip = new AudioClip(url.toExternalForm());
        }
        CLIPS.put(name, clip);
        return clip;
    }

    public static void play(String name, double volume, double pitchVariation, long minGapMs) {
        if (!enabled) return;

        long now = System.currentTimeMillis();
        Long last = LAST_PLAYED.get(name);
        if (last != null && now - last < minGapMs) return;
        LAST_PLAYED.put(name, now);

        AudioClip clip = load(name);
        if (clip == null) return;

        double rate = 1.0 + (Math.random() * 2 - 1) * pitchVariation;
        clip.play(volume * masterVolume, 0, rate, 0, 1);
    }

    public static void play(String name) {
        play(name, 1.0, 0.0, 0);
    }
}