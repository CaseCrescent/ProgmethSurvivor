import CardGame.CardAtk;
import CardGame.CardDf;
import CardGame.CardUlt;
import character.CombatDice;
import character.CombatProfile;
import character.Enemy;
import character.Operator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Critical hits and dodges: the rules only (no screen needed). */
class CombatRulesTest {
    private Operator hero;
    private Enemy boss;
    private CardAtk attackCard;

    @BeforeEach
    void setUp() {
        CombatDice.seed(12345);
        hero = new Operator(150, 150, 150, 10);
        attackCard = new CardAtk(10, 0, hero);
        hero.setAll(attackCard, new CardDf(0, 20, hero), new CardUlt(50, 0, hero));
        boss = new Enemy(5000, 5000, 45, 40);
        hero.setTarget(boss);
    }

    @Test
    @DisplayName("No crit chance: damage is always strength + card - armour (120)")
    void noCritChanceMeansNormalDamage() {
        hero.setCritChance(0);
        for (int i = 0; i < 50; i++) {
            hero.attack();
            assertEquals(120, attackCard.actualDamage());
            assertFalse(attackCard.wasCritical());
        }
    }

    @Test
    @DisplayName("A crit deals 1.5 times the normal damage (180) and takes the same HP off the boss")
    void critDealsOneAndAHalfTimes() {
        hero.setCritChance(0.95);
        int sawCrit = 0;
        for (int i = 0; i < 200 && sawCrit == 0; i++) {
            int before = boss.getHp();
            hero.attack();
            if (attackCard.wasCritical()) {
                sawCrit++;
                assertEquals(180, attackCard.actualDamage());
                assertEquals(180, before - boss.getHp());
            }
        }
        assertTrue(sawCrit > 0, "with a 95% chance a crit must show up");
    }

    @Test
    @DisplayName("An attack that does no damage (armour too high) can never crit")
    void zeroDamageNeverCrits() {
        boss.setDefence(1000);
        hero.setCritChance(0.95);
        for (int i = 0; i < 100; i++) {
            hero.attack();
            assertEquals(0, attackCard.actualDamage());
            assertFalse(attackCard.wasCritical());
        }
    }

    @Test
    @DisplayName("Crit rate over many rolls stays close to the chance")
    void critRateMatchesChance() {
        int crits = 0, n = 20000;
        for (int i = 0; i < n; i++) if (CombatDice.roll(0.20)) crits++;
        assertEquals(0.20, crits / (double) n, 0.02);
    }

    @Test
    @DisplayName("Same seed gives the same rolls (so simulations can be repeated)")
    void seedMakesRollsRepeatable() {
        CombatDice.seed(99);
        boolean[] first = new boolean[30];
        for (int i = 0; i < first.length; i++) first[i] = CombatDice.roll(0.5);
        CombatDice.seed(99);
        for (int i = 0; i < first.length; i++) assertEquals(first[i], CombatDice.roll(0.5));
    }

    @Test
    @DisplayName("Chance 0 never happens, chance above the cap is cut to 95%")
    void chanceLimits() {
        for (int i = 0; i < 1000; i++) assertFalse(CombatDice.roll(0));
        hero.setDodgeChance(5);
        assertEquals(0.95, hero.getDodgeChance(), 1e-9);
        hero.setCritChance(-1);
        assertEquals(0, hero.getCritChance(), 1e-9);
    }

    @Test
    @DisplayName("Noctis dodges most, X is in the middle, Jotaro dodges least")
    void dodgeOrderMatchesTheCharacters() {
        double noctis = CombatProfile.of("King Noctis").dodge();
        double x = CombatProfile.of("X").dodge();
        double jotaro = CombatProfile.of("Kujo Jotaro").dodge();
        assertTrue(noctis > x && x > jotaro);
    }

    @Test
    @DisplayName("apply() writes the profile into the operator")
    void applyCopiesProfile() {
        CombatProfile.apply("King Noctis", hero);
        assertEquals(CombatProfile.of("King Noctis").crit(), hero.getCritChance(), 1e-9);
        assertEquals(CombatProfile.of("King Noctis").dodge(), hero.getDodgeChance(), 1e-9);
    }

    @Test
    @DisplayName("A crit still gives one ultimate orb, like a normal attack")
    void critStillGivesOneOrb() {
        hero.setCritChance(0.95);
        hero.attack();
        assertEquals(1, hero.getUltOrbs());
    }
}
