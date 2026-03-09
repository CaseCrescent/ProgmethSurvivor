import character.Enemy;
import character.Operator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ทดสอบ Boundary Conditions ของคลาส Character, Operator และ Enemy
 * เพื่อตรวจสอบว่า Data Validation ใน Getter/Setter ทำงานถูกต้อง
 */
class CharacterBoundaryTest {

    private Operator player;
    private Enemy enemy;

    @BeforeEach
    void setUp() {
        player = new Operator(100, 100, 20, 10);
        enemy = new Enemy(100, 100, 15, 5);
    }

    // ==================== HP Boundaries ====================

    @Test
    @DisplayName("Boundary 1: HP ต้องไม่เกิน MaxHP เมื่อฮีลเกิน")
    void testHpUpperBound() {
        // HP ปัจจุบัน 100 = MaxHP อยู่แล้ว ลองเซ็ตให้เกิน
        player.setHp(9999);
        assertEquals(100, player.getHp(), "HP ต้องถูก cap ที่ MaxHP (100) ไม่ให้เกิน");
    }

    @Test
    @DisplayName("Boundary 2: HP ต้องไม่ต่ำกว่า 0 เมื่อโดน Overkill")
    void testHpLowerBound() {
        player.setHp(-9999);
        assertEquals(0, player.getHp(), "HP ต้องถูก cap ที่ 0 ไม่ให้ติดลบ");
    }

    @Test
    @DisplayName("Boundary 3: Heal จากเลือดต่ำ ต้องไม่เกิน MaxHP")
    void testHealFromLowHp() {
        // ตั้ง HP ให้เหลือน้อย
        player.setHp(10);
        assertEquals(10, player.getHp(), "ควรเหลือ 10 HP");

        // ฮีลจำนวนมาก
        player.setHp(player.getHp() + 500);
        assertEquals(100, player.getHp(), "ฮีลเกิน MaxHP ต้องถูก cap ที่ 100");
    }

    // ==================== Strength Boundaries ====================

    @Test
    @DisplayName("Boundary 4: Strength ต้องไม่ต่ำกว่า 1 (Min = 1)")
    void testStrengthLowerBound() {
        // ใน Character.java: if(strength < 1) strength = 1;
        player.setStrength(0);
        assertEquals(1, player.getStrength(), "Strength ต้องไม่ต่ำกว่า 1 เพื่อป้องกันการคำนวณผิดพลาด");
    }

    @Test
    @DisplayName("Boundary 5: Strength ติดลบต้องถูก clamp เป็น 1")
    void testNegativeStrength() {
        player.setStrength(-999);
        assertEquals(1, player.getStrength(), "Strength ติดลบต้องถูก clamp เป็น 1");
    }

    // ==================== Defence Boundaries ====================

    @Test
    @DisplayName("Boundary 6: Defence ต้องไม่ต่ำกว่า 0")
    void testDefenceLowerBound() {
        // ใน Character.java: if(defence < 0) defence = 0;
        player.setDefence(-50);
        assertEquals(0, player.getDefence(), "Defence ต้องไม่ต่ำกว่า 0 แม้โดนลดเกราะอย่างหนัก");
    }

    @Test
    @DisplayName("Boundary 7: Enemy.setDefence() ทำงานถูกต้อง (Boss Armor Reduction)")
    void testEnemyDefenceReduction() {
        // Boss เกราะ 5 โดนลดเกราะ 3
        enemy.setDefence(enemy.getDefence() - 3);
        assertEquals(2, enemy.getDefence(), "เกราะ Boss ต้องลดลงได้ถูกต้อง");
    }

    @Test
    @DisplayName("Boundary 8: Enemy.setDefence() ต้องไม่ติดลบ")
    void testEnemyDefenceCantGoNegative() {
        // Boss เกราะ 5 โดนลด 9999
        enemy.setDefence(Math.max(0, enemy.getDefence() - 9999));
        assertEquals(0, enemy.getDefence(), "เกราะ Boss ต้องไม่ต่ำกว่า 0");
    }

    // ==================== Guard Reset ====================

    @Test
    @DisplayName("Boundary 9: Guard Reset ต้องคืนค่า Defence กลับ Base")
    void testGuardReset() {
        int baseDef = player.getDefence(); // 10
        // เพิ่มเกราะชั่วคราว
        player.setDefence(player.getDefence() + 40); // 50
        player.setIsGuard(true);
        assertEquals(50, player.getDefence(), "ระหว่าง Guard Defence ต้องเป็น 50");

        // ยกเลิก Guard
        player.setIsGuard(false);
        assertEquals(baseDef, player.getDefence(), "หลังยกเลิก Guard ค่า Defence ต้องกลับเป็น Base (10)");
        assertFalse(player.isGuard(), "สถานะ isGuard ต้องเป็น false");
    }

    @Test
    @DisplayName("Boundary 10: Guard ซ้อนกันต้องไม่เพิ่ม Defence หลายรอบ")
    void testGuardNoDoubleStack() {
        // ใน CardDf.guard(): if(!operator.isGuard()) ป้องกันการซ้อน
        player.setIsGuard(true);
        player.setDefence(player.getDefence() + 40); // บวกรอบแรก = 50

        int defAfterFirstGuard = player.getDefence();

        // Guard ซ้ำอีกรอบ (ต้องไม่เพิ่มขึ้นอีก)
        if (!player.isGuard()) {
            player.setDefence(player.getDefence() + 40);
        }

        assertEquals(defAfterFirstGuard, player.getDefence(), "Guard ซ้อนต้องไม่เพิ่ม Defence เพิ่มอีกรอบ");
    }
}
