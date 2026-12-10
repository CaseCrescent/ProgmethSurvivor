package UI;

import javafx.scene.image.Image;

import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Every game picture, decoded once. {@link #preload} reads the large sets in the background while the menu is
 * showing, so the first battle does not stop to decode them.
 */
public final class Images {
    private static final Map<String, Image> CACHE = new ConcurrentHashMap<>();
    private static boolean preloading;
    private static final String[] SOUNDS = {
            "/sound/snap_sound.wav", "/sound/defense_sound.wav", "/sound/ultimate.wav", "/sound/callstand.wav",
            "/sound/s_ap.wav", "/sound/slash_sound.WAV", "/sound/block_sound.wav", "/sound/noculti_sound.WAV",
            "/sound/oraora.wav", "/sound/death.wav", "/sound/attack.wav", "/Stand/ora.wav"};

    private Images() {}

    public static Image get(String path) {
        return CACHE.computeIfAbsent(path, Images::read);
    }

    private static Image read(String path) {
        InputStream in = Images.class.getResourceAsStream(path);
        if (in == null) throw new IllegalArgumentException("Missing picture: " + path);
        return new Image(in);
    }

    public static synchronized void preload() {
        if (preloading) return;
        preloading = true;
        Thread loader = new Thread(() -> {
            try {
                for (int i = 0; i < 22; i++) get("/Noctis/n_" + i + ".png");
                for (int i = 0; i < 9; i++) {
                    get("/Noctis/dash_" + i + ".png");
                    get("/Noctis/back_" + i + ".png");
                }
                for (int i = 1; i <= 3; i++) get("/skillcard" + i + ".png");
                get("/Progmeth.png");
                get("/HpBar/bar.png");
                for (int i = 1; i <= 3; i++) get("/char" + i + ".png");
                for (String sound : SOUNDS) Sfx.clip(sound);
                // measure the big sprites now: reading every pixel in the middle of a move drops frames
                CACHE.forEach((path, image) -> {
                    if (!path.startsWith("/Noctis/")) return;
                    SpriteMetrics.bounds(image);
                    SpriteMetrics.feetCenterX(image);
                    SpriteMetrics.headCentreX(image);
                });
                get("/background.png");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage()); // the screen that needs it reports it again
            }
        }, "picture-preload");
        loader.setDaemon(true);
        loader.setPriority(Thread.MIN_PRIORITY);
        loader.start();
    }
}
