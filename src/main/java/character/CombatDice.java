package character;

import java.util.Random;

/**
 * The dice for critical hits and dodges. One shared source, so a test or a simulation can seed it
 * and get the same fights every time.
 */
public final class CombatDice {
    private static Random random = new Random();

    private CombatDice() {}

    /** Makes every later roll repeatable. */
    public static void seed(long seed) {
        random = new Random(seed);
    }

    /** True with the given chance (0 = never, 1 = always). */
    /** A seeded pick of 0 to {@code bound - 1}, so a replayed fight picks the same targets. */
    public static int pick(int bound) {
        return random.nextInt(bound);
    }

    public static boolean roll(double chance) {
        return chance > 0 && random.nextDouble() < chance;
    }
}
