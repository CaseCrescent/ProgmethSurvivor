package UI;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Reads where the visible (non-transparent) pixels of a sprite picture really are.
 * Positions and reach are derived from this, so no sprite needs hand-tuned magic numbers.
 */
public final class SpriteMetrics {
    /** Pixels fainter than this count as empty. */
    private static final int ALPHA_CUTOFF = 40;
    private static final Map<Image, int[]> CACHE = java.util.Collections.synchronizedMap(new WeakHashMap<>());

    private SpriteMetrics() {}

    /** {minX, minY, maxX, maxY} of the visible pixels (picture pixels). Whole picture if fully empty. */
    public static int[] bounds(Image image) {
        return CACHE.computeIfAbsent(image, SpriteMetrics::scan);
    }

    /** Empty rows under the lowest visible pixel (picture pixels). */
    public static int bottomGap(Image image) {
        return (int) image.getHeight() - 1 - bounds(image)[3];
    }

    /** Visible height in picture pixels. */
    public static int bodyHeight(Image image) {
        int[] b = bounds(image);
        return b[3] - b[1] + 1;
    }

    /** Horizontal centre of the lowest 6% of the visible body, i.e. where the feet really are (picture pixels). */
    public static double feetCenterX(Image image) {
        return FEET_CACHE.computeIfAbsent(image, SpriteMetrics::scanFeet);
    }

    private static final Map<Image, Double> FEET_CACHE = java.util.Collections.synchronizedMap(new WeakHashMap<>());

    private static double scanFeet(Image image) {
        int[] b = bounds(image);
        PixelReader reader = image.getPixelReader();
        int band = Math.max(1, (int) Math.round((b[3] - b[1] + 1) * 0.06));
        int lo = (int) image.getWidth();
        int hi = -1;
        for (int y = b[3] - band + 1; y <= b[3]; y++) {
            for (int x = 0; x < (int) image.getWidth(); x++) {
                if (((reader.getArgb(x, y) >>> 24) & 0xFF) > ALPHA_CUTOFF) {
                    if (x < lo) lo = x;
                    if (x > hi) hi = x;
                }
            }
        }
        return hi < 0 ? image.getWidth() / 2.0 : (lo + hi) / 2.0;
    }

    private static final Map<Image, Double> HEAD_CACHE = java.util.Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * Horizontal centre of the head (picture pixels): the dark pixels in the top fifth of the visible body.
     * Sword glints and magic effects are bright or blue, so they are left out. Used to line up
     * pictures of one character whose canvases were cut differently.
     */
    public static double headCentreX(Image image) {
        return HEAD_CACHE.computeIfAbsent(image, SpriteMetrics::scanHead);
    }

    private static double scanHead(Image image) {
        int[] b = bounds(image);
        PixelReader reader = image.getPixelReader();
        int bottom = b[1] + Math.max(1, (b[3] - b[1] + 1) / 5);
        double sum = 0;
        int count = 0;
        for (int y = b[1]; y <= bottom; y++) {
            for (int x = b[0]; x <= b[2]; x++) {
                int argb = reader.getArgb(x, y);
                int r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, bl = argb & 0xFF;
                boolean solid = ((argb >>> 24) & 0xFF) >= 200;
                boolean dark = r + g + bl <= 210 && !(bl > r + 60 && bl > 120);
                if (solid && dark) {
                    sum += x;
                    count++;
                }
            }
        }
        return count == 0 ? (b[0] + b[2]) / 2.0 : sum / count;
    }

    private static int[] scan(Image image) {
        PixelReader reader = image.getPixelReader();
        int w = (int) image.getWidth();
        int h = (int) image.getHeight();
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (((reader.getArgb(x, y) >>> 24) & 0xFF) > ALPHA_CUTOFF) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        return maxX < 0 ? new int[]{0, 0, w - 1, h - 1} : new int[]{minX, minY, maxX, maxY};
    }
}
