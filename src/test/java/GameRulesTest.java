import CardGame.CardAtk;
import CardGame.CardDf;
import CardGame.CardUlt;
import character.GameRules;
import character.Operator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The shared rule numbers: what the player is told must be what the game does. */
class GameRulesTest {

    @Test
    @DisplayName("The orb counter never goes above the number the Ultimate needs")
    void orbsAreCappedAtTheUltimateCost() {
        Operator hero = new Operator(100, 100, 100, 10);
        hero.setUltOrbs(GameRules.ORBS_FOR_ULTIMATE + 5);
        assertEquals(GameRules.ORBS_FOR_ULTIMATE, hero.getUltOrbs());
    }

    @Test
    @DisplayName("The Ultimate card does nothing below the orb cost and empties the orbs after")
    void ultimateNeedsTheFullCost() {
        Operator hero = new Operator(100, 150, 100, 10);
        CardUlt ult = new CardUlt(GameRules.X_ULT_BOOST, 0, hero);
        hero.setUltOrbs(GameRules.ORBS_FOR_ULTIMATE - 1);
        ult.attack(null);
        assertEquals(100, hero.getStrength(), "no boost without enough orbs");

        hero.setUltOrbs(GameRules.ORBS_FOR_ULTIMATE);
        ult.attack(null);
        assertEquals(150, hero.getStrength());
        assertEquals(0, hero.getUltOrbs());
    }

    @Test
    @DisplayName("Attack and Guard each give one orb")
    void attackAndGuardEachGiveOneOrb() {
        Operator hero = new Operator(150, 150, 150, 10);
        CardAtk attack = new CardAtk(GameRules.ATTACK_CARD_POWER, 0, hero);
        CardDf guard = new CardDf(0, GameRules.GUARD_DEF_BONUS, hero);
        hero.setAll(attack, guard, new CardUlt(GameRules.X_ULT_BOOST, 0, hero));
        hero.setTarget(new character.Enemy(5000, 5000, 45, 40));
        hero.attack();
        hero.guard();
        assertEquals(2, hero.getUltOrbs());
    }

    @Test
    @DisplayName("Guard adds its bonus once and does not stack")
    void guardDoesNotStack() {
        Operator hero = new Operator(150, 150, 150, 10);
        CardDf guard = new CardDf(0, GameRules.GUARD_DEF_BONUS, hero);
        hero.setAll(new CardAtk(10, 0, hero), guard, new CardUlt(50, 0, hero));
        hero.guard();
        hero.guard();
        assertEquals(10 + GameRules.GUARD_DEF_BONUS, hero.getDefence());
    }

    @Test
    @DisplayName("The deploy-card stat line and the battle operator come from the same table")
    void statsComeFromOneTable() {
        for (String name : new String[]{"X", "Kujo Jotaro", "King Noctis"}) {
            GameRules.Stats s = GameRules.baseStats(name);
            assertEquals("HP " + s.hp() + "   STR " + s.strength() + "   DEF " + s.defence(), s.line());
            assertTrue(s.hp() > 0 && s.strength() > 0 && s.defence() >= 0);
        }
    }

    @Test
    @DisplayName("Every ultimate summary quotes the real numbers")
    void ultimateSummariesQuoteTheNumbers() {
        assertTrue(GameRules.ultimateSummary("King Noctis").contains(String.valueOf(GameRules.NOCTIS_ULT_DAMAGE)));
        assertTrue(GameRules.ultimateSummary("King Noctis").contains(String.valueOf(GameRules.NOCTIS_DEF_BREAK)));
        assertTrue(GameRules.ultimateSummary("Kujo Jotaro").contains(String.valueOf(GameRules.JOTARO_ULT_DAMAGE)));
        assertTrue(GameRules.ultimateSummary("X").contains(String.valueOf(GameRules.X_ULT_BOOST)));
    }

    @Test
    @DisplayName("The How to play page quotes the live numbers and has no empty line")
    void howToPlayQuotesLiveNumbers() {
        String page = "";
        for (String[] line : GameRules.howToPlay()) {
            assertFalse(line[0].isBlank());
            assertFalse(line[1].isBlank());
            page += line[0] + " " + line[1] + "\n";
        }
        assertTrue(page.contains(GameRules.ACTIONS_PER_TURN + " actions"));
        assertTrue(page.contains(GameRules.ORBS_FOR_ULTIMATE + " orbs"));
        assertTrue(page.contains("+" + GameRules.GUARD_DEF_BONUS + " DEF"));
        assertTrue(page.contains("x" + CardAtk.CRIT_MULTIPLIER));
    }
}
