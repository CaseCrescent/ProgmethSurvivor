import CardGame.CardAtk;
import CardGame.CardUlt;
import character.Enemy;
import character.Operator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameScenarioTest {

    private Operator player;
    private Enemy enemy;

    @BeforeEach
    void setUp() {
        player = new Operator(50, 100, 10, 5); // เลือดเหลือครึ่งหลอด
        enemy = new Enemy(100, 100, 10, 50);   // ศัตรูเกราะหนามาก (Def 50)
    }

    @Test
    @DisplayName("Scenario 1: Negative Damage Protection (ตีไม่เข้า)")
    void testNegativeDamage() {
        // Player Atk 10 + Card 10 = 20 Damage
        // Enemy Def 50
        // Result: 20 - 50 = -30 (ถ้าไม่กันไว้ เลือดศัตรูจะเพิ่ม!)
        CardAtk weakCard = new CardAtk(10, 0, player);

        weakCard.attack(enemy);

        assertEquals(100, enemy.getHp(), "เลือดศัตรูต้องไม่เพิ่มขึ้น หากดาเมจน้อยกว่าเกราะ (Min Damage should be 0)");
    }

    @Test
    @DisplayName("Scenario 2: Enemy Bleed Logic")
    void testEnemyBleedStatus() {
        // จำลองสถานะเลือดไหล 3 เทิร์น
        enemy.setBleedTurns(3);

        // ตรวจสอบว่าค่าถูกเซ็ตจริง
        assertEquals(3, enemy.getBleedTurns(), "Enemy ต้องจำค่าจำนวนเทิร์นเลือดไหลได้");

        // จำลอง Logic การลดเลือด (เหมือนใน EnemyAI)
        int bleedDmg = character.GameRules.BLEED_DAMAGE_PER_TURN;
        int expected = Math.max(0, enemy.getHp() - bleedDmg);
        enemy.setHp(enemy.getHp() - bleedDmg);
        enemy.setBleedTurns(enemy.getBleedTurns() - 1);

        assertEquals(expected, enemy.getHp(), "Enemy ต้องเสียเลือดจากสถานะ Bleed");
        assertEquals(2, enemy.getBleedTurns(), "จำนวนเทิร์น Bleed ต้องลดลง");
    }

    @Test
    @DisplayName("Scenario 3: Ultimate Orbs Cap (เก็บ Orb เกิน)")
    void testOrbOverflow() {
        player.setUltOrbs(3);

        // ลองเพิ่ม Orb อีก 1 (รวมเป็น 4)
        player.setUltOrbs(player.getUltOrbs() + 1);

        // Logic ใน Operator.java เขียนดักไว้ว่า if(Obs>3) this.UltOrbs = 3;
        assertEquals(3, player.getUltOrbs(), "Orbs ต้องไม่เกิน 3 แม้จะเก็บเพิ่ม");
    }

    @Test
    @DisplayName("Scenario 4: HP Boundary (เลือดติดลบ)")
    void testHpLowerBound() {
        // โดนดาเมจหนักมาก 9999
        player.setHp(player.getHp() - 9999);

        // Logic ใน Character.java ดักไว้ว่า if(hp < 0) hp = 0;
        assertEquals(0, player.getHp(), "HP ต้องไม่ต่ำกว่า 0");
    }
}