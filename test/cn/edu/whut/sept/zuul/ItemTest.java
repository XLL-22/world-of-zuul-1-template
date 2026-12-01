package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Item 类的单元测试，验证物品属性读取和描述生成。
 */
public class ItemTest
{
    @Test
    public void testGetters()
    {
        Item item = new Item("map", "a campus map", 1);
        assertEquals("map", item.getName());
        assertEquals("a campus map", item.getDescription());
        assertEquals(1, item.getWeight());
    }

    @Test
    public void testGetLongDescription()
    {
        Item item = new Item("book", "a textbook", 3);
        String desc = item.getLongDescription();
        assertTrue(desc.contains("book"));
        assertTrue(desc.contains("a textbook"));
        assertTrue(desc.contains("3"));
    }
}
