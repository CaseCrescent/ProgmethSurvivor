package UI;

import application.SceneAndSoundManager;
import javafx.scene.media.AudioClip;
import java.util.Locale;
import java.util.Map;

/**
 * Plays sound effects at an even loudness.
 * <p>The recordings were made at very different levels (the loudest feels about 13 dB louder than the
 * quietest). Each file has a gain below, measured as the loudest 150 ms of the clip, so that a snap, a
 * slash and a Stand call all hit at about the same loudness. Then the Master and SFX settings apply on top.</p>
 */
public final class Sfx {
    /** Gain per file name (lower-case). A clip that is already quiet is left at 1.0. */
    private static final Map<String, Double> GAIN = Map.ofEntries(
            Map.entry("snap_sound.wav", 0.83),
            Map.entry("defense_sound.wav", 0.77),
            Map.entry("ultimate.wav", 0.66),
            Map.entry("slash_sound.wav", 0.58),
            Map.entry("block_sound.wav", 0.89),
            Map.entry("noculti_sound.wav", 0.62),
            Map.entry("ora.wav", 1.0),
            Map.entry("callstand.wav", 0.34),
            Map.entry("s_ap.wav", 0.35),
            Map.entry("oraora.wav", 0.39),
            Map.entry("death.wav", 0.50),
            Map.entry("attack.wav", 0.60));

    /**
     * Milliseconds from the start of each effect to the moment it is heard to "hit" (loudest point, measured
     * from the files). An impact sound is started this long before the picture where the blow lands.
     */
    private static final Map<String, Double> HIT_MS = Map.of(
            "slash_sound.wav", 280.0,
            "block_sound.wav", 180.0,
            "defense_sound.wav", 90.0,
            "ora.wav", 40.0,
            "snap_sound.wav", 20.0,
            "attack.wav", 20.0);

    private static final Map<String, AudioClip> CLIPS = new java.util.concurrent.ConcurrentHashMap<>();

    private Sfx() {}

    /** Plays the clip at the player's Master x SFX volume, levelled for its recording. */
    public static void play(AudioClip clip) {
        if (clip == null) return;
        clip.play(gainOf(clip) * SceneAndSoundManager.getSfxVolume() * SceneAndSoundManager.getMasterVolume());
    }

    /** Cuts every effect that is still sounding (a clip cannot be paused, only stopped). */
    public static void stopAll() {
        CLIPS.values().forEach(AudioClip::stop);
    }

    /** How long before the visual hit this effect has to be started. */
    public static double leadMillis(AudioClip clip) {
        return clip == null ? 0 : HIT_MS.getOrDefault(nameOf(clip), 0.0);
    }

    /** A shared effect by resource path, decoded once. {@code null} if it cannot be loaded: a missing sound never stops the game. */
    public static AudioClip clip(String resource) {
        return CLIPS.computeIfAbsent(resource, path -> {
            try {
                return new AudioClip(Sfx.class.getResource(path).toExternalForm());
            } catch (RuntimeException e) {
                System.out.println("Could not load sound: " + path);
                return null;
            }
        });
    }

    private static double gainOf(AudioClip clip) {
        return GAIN.getOrDefault(nameOf(clip), 1.0);
    }

    private static String nameOf(AudioClip clip) {
        String source = clip.getSource();
        return source.substring(source.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
    }
}
