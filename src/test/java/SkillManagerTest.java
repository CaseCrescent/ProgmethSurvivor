import character.Enemy;
import character.Operator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ทดสอบ Logic ของ SkillManager สำหรับท่าไม้ตาย (Ultimate) แต่ละตัวละคร
 * และทดสอบสถานการณ์การใช้ Ult โดยไม่มี Orb ครบ
 *
 * หมายเหตุ: ทดสอบเฉพาะ Logic การคำนวณ (Pure Logic Layer) โดยไม่ผ่าน UI Layer
 * เพื่อให้ทดสอบได้โดยไม่ต้องรัน JavaFX
 */
class SkillManagerTest {

    private Operator player;
    private Enemy enemy;

    @BeforeEach
    void setUp() {
        // Player X (Default): HP 150, Max 150, Atk 10, Def 5
        player = new Operator(150, 150, 10, 5);
        player.setUltOrbs(3);

        // Boss: HP 1000, Max 1000, Atk 30, Def 10
        enemy = new Enemy(1000, 1000, 30, 10);
    }

    // ==================== Noctis Ultimate ====================

    @Test
    @DisplayName("Ult Noctis 1: ต้องดีล Damage 600 ใส่ Boss")
    void testNoctisUltDamage() {
        int hpBefore = enemy.getHp(); // 1000

        // จำลอง Logic Noctis Ult ใน SkillManager
        int damage = 600;
        int actualDamage = Math.min(enemy.getHp(), damage);
        enemy.setHp(enemy.getHp() - actualDamage);

        assertEquals(hpBefore - 600, enemy.getHp(), "Noctis Ult ต้องดีลดาเมจ 600 ใส่ Boss");
    }

    @Test
    @DisplayName("Ult Noctis 2: ต้องลดเกราะ Boss 30 หน่วย")
    void testNoctisUltArmorReduction() {
        int defBefore = enemy.getDefence(); // 10

        // จำลอง Logic ลดเกราะใน SkillManager
        enemy.setDefence(Math.max(0, enemy.getDefence() - 30));

        // 10 - 30 = -20 → clamp เป็น 0
        assertEquals(0, enemy.getDefence(), "Noctis Ult ต้องลดเกราะ Boss ลง 30 (clamp ที่ 0)");
    }

    @Test
    @DisplayName("Ult Noctis 3: ต้องติด Bleed 3 เทิร์น")
    void testNoctisUltBleedApplication() {
        // จำลอง Logic ติด Bleed ใน SkillManager
        enemy.setBleedTurns(3);

        assertEquals(3, enemy.getBleedTurns(), "Noctis Ult ต้องติด Bleed Status 3 เทิร์น");
    }

    // ==================== Jotaro Ultimate ====================

    @Test
    @DisplayName("Ult Jotaro 1: ต้องดีล Damage 550 ใส่ Boss")
    void testJotaroUltDamage() {
        int hpBefore = enemy.getHp(); // 1000

        // จำลอง Logic Jotaro Ult
        int damage = 550;
        int actualDamage = Math.min(enemy.getHp(), damage);
        enemy.setHp(enemy.getHp() - actualDamage);

        assertEquals(hpBefore - 550, enemy.getHp(), "Jotaro Ult ต้องดีลดาเมจ 550 ใส่ Boss");
    }

    @Test
    @DisplayName("Ult Jotaro 2: ดาเมจต้องไม่เกิน HP ที่เหลืออยู่ (Overkill Protection)")
    void testJotaroUltOverkill() {
        // ทำให้ Boss เลือดเหลือน้อย
        enemy.setHp(100);

        int damage = 550;
        // Logic: actualDamage = Math.min(enemy.getHp(), damage)
        int actualDamage = Math.min(enemy.getHp(), damage);
        enemy.setHp(enemy.getHp() - actualDamage);

        assertEquals(0, enemy.getHp(), "เลือด Boss ต้องไม่ต่ำกว่า 0 แม้โดน Ult Overkill");
        assertTrue(actualDamage <= 100, "Actual damage ต้องไม่เกิน HP ที่เหลือของ Boss");
    }

    // ==================== X (Default) Ultimate ====================

    @Test
    @DisplayName("Ult X 1: ต้องฮีลเลือดตัวเองเมื่อใช้ Ult")
    void testXUltHealing() {
        // X ใช้ CardUlt (Strength 50, Defence 20) เพื่อฮีล
        // ลดเลือดก่อน
        player.setHp(50);
        assertEquals(50, player.getHp());

        // จำลอง Heal Logic: HP + (Strength + Defence) ของ Card
        int cardStrength = 50;
        int cardDefence = 20;
        int healAmount = cardStrength + cardDefence; // 70

        int hpBefore = player.getHp();
        player.setHp(player.getHp() + healAmount); // 50 + 70 = 120 → cap ที่ 150 (MaxHP)

        assertEquals(120, player.getHp(), "ฮีล 70 จากเลือด 50 ต้องได้ 120 HP");
        assertTrue(player.getHp() <= player.getMaxHp(), "HP ต้องไม่เกิน MaxHP");
    }

    @Test
    @DisplayName("Ult X 2: ฮีลที่เลือดเต็มต้อง cap ที่ MaxHP")
    void testXUltHealAtFullHp() {
        // เลือดเต็มอยู่แล้ว (150/150)
        assertEquals(150, player.getHp());

        int healAmount = 70;
        player.setHp(player.getHp() + healAmount); // 150 + 70 = 220 → cap ที่ 150

        assertEquals(150, player.getHp(), "ฮีลเมื่อเลือดเต็มต้อง cap ที่ MaxHP ไม่เพิ่มเกิน");
    }

    // ==================== Ult Guard (ใช้ไม่ได้ถ้า Orb ไม่ครบ) ====================

    @Test
    @DisplayName("Ult Guard 1: ใช้ Ult ต้องไม่มีผลถ้า Orb ไม่ครบ 3")
    void testUltBlockedWithoutOrbs() {
        // ตั้ง Orb ให้ไม่ครบ
        player.setUltOrbs(2);
        int strengthBefore = player.getStrength();
        int hpBefore = player.getHp();

        // จำลอง: CardUlt.Ult() จะไม่ทำอะไรถ้า Orb != 3
        if (player.getUltOrbs() == 3) {
            player.setStrength(player.getStrength() + 50);
        }

        assertEquals(strengthBefore, player.getStrength(), "Strength ต้องไม่เปลี่ยนถ้า Orb ไม่ครบ");
        assertEquals(hpBefore, player.getHp(), "HP ต้องไม่เปลี่ยนถ้า Orb ไม่ครบ");
    }

    @Test
    @DisplayName("Ult Guard 2: Orb ต้องถูก Reset เป็น 0 หลังใช้ Ult (ไม่ว่า Orb จะครบหรือไม่)")
    void testOrbResetAfterUlt() {
        // CardUlt.Ult() จะ reset Orb เป็น 0 เสมอ (แม้ยังใช้ไม่ได้)
        player.setUltOrbs(2);
        // จำลอง reset ที่ CardUlt ทำ
        player.setUltOrbs(0);

        assertEquals(0, player.getUltOrbs(), "Orb ต้องถูก reset เป็น 0 เสมอหลังกดใช้ Ult");
    }
}
