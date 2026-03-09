import CardGame.CardAtk;
import CardGame.CardDf;
import CardGame.CardUlt;
import character.Enemy;
import character.Operator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoreMechanicsTest {

    private Operator player;
    private Enemy enemy;

    @BeforeEach
    void setUp() {
        // Setup: เลือด 100, Max 100, Atk 20, Def 10
        player = new Operator(100, 100, 20, 10);

        // Setup Enemy: เลือด 100, Max 100, Atk 15, Def 5
        enemy = new Enemy(100, 100, 15, 5);
    }

    @Test
    @DisplayName("Test 1: Normal Attack Logic (Atk + Card - EnemyDef)")
    void testAttackCalculation() {
        // สร้างการ์ดโจมตี (Strength 30)
        CardAtk atkCard = new CardAtk(30, 0, player);

        // สั่งโจมตีใส่ศัตรู
        atkCard.attack(enemy);

        // คำนวณ: (Card 30 + Player 20) - EnemyDef 5 = 45 Damage
        // HP ศัตรู: 100 - 45 = 55
        assertEquals(55, enemy.getHp(), "HP ศัตรูควรลดลงตามสูตรคำนวณดาเมจ");

        // ตรวจสอบ Side Effect: ต้องได้ Orb สะสม
        assertEquals(1, player.getUltOrbs(), "เมื่อโจมตีต้องได้ 1 Orb");
    }

    @Test
    @DisplayName("Test 2: Guard Logic & Defence Stacking")
    void testGuardMechanic() {
        // สร้างการ์ดป้องกัน (Defence 40)
        CardDf guardCard = new CardDf(0, 40, player);

        // สั่งป้องกัน
        guardCard.guard();

        // ตรวจสอบสถานะ isGuard
        assertTrue(player.isGuard(), "ตัวละครต้องติดสถานะ Guard");

        // คำนวณ Def: Base 10 + Card 40 = 50
        assertEquals(50, player.getDefence(), "ค่าพลังป้องกันรวมต้องเพิ่มขึ้นชั่วคราว");
    }

    @Test
    @DisplayName("Test 3: Ultimate Skill Resource Consumption")
    void testUltimateUsage() {
        // จำลองสถานการณ์เก็บ Orb ครบ 3
        player.setUltOrbs(3);

        // สร้างการ์ดอัลติ (Strength 50, Defence 20 - ใช้บัฟและฮีล)
        CardUlt ultCard = new CardUlt(50, 20, player);

        // สั่งใช้อัลติ
        ultCard.attack(player);

        // 1. Orb ต้องถูกใช้จนหมด
        assertEquals(0, player.getUltOrbs(), "Orbs ต้องรีเซ็ตเป็น 0 หลังใช้อัลติ");

        // 2. พลังโจมตีต้องเพิ่มขึ้น (Base 20 + Buff 50 = 70)
        assertEquals(70, player.getStrength(), "Strength ต้องเพิ่มขึ้นจากการบัฟของอัลติ");

        // 3. เลือดต้องเพิ่ม (Heal) -> เดิม 100 + Heal 70 = 170 -> แต่ติด MaxHP 100
        assertEquals(100, player.getHp(), "HP ต้องไม่เกิน MaxHP แม้จะฮีลเกิน");
    }
}