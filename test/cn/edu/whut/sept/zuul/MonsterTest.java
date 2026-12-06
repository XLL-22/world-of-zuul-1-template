package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Monster 类的单元测试，验证生命值变化和死亡判断。
 */
public class MonsterTest
{
    @Test
    public void testTakeDamageAndAliveStatus()
    {
        Monster monster = new Monster("GuardDog", 8, 4, 80);

        assertEquals("GuardDog", monster.getName());
        assertEquals(8, monster.getHealth());
        assertEquals(4, monster.getDamage());
        assertEquals(80, monster.getReward());
        assertTrue(monster.isAlive());

        monster.takeDamage(4);
        assertEquals(4, monster.getHealth());
        assertTrue(monster.isAlive());

        monster.takeDamage(10);
        assertEquals(0, monster.getHealth());
        assertFalse(monster.isAlive());
    }

    @Test
    public void testLongDescriptionContainsMonsterName()
    {
        Monster monster = new Monster("Rat", 5, 2, 20);
        assertTrue(monster.getLongDescription().contains("Rat"));
    }
}
