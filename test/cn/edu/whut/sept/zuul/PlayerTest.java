package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Player 类的单元测试，验证物品携带、负重计算和超重判断。
 */
public class PlayerTest
{
    @Test
    public void testAddItemAndWeight()
    {
        Room room = new Room("start");
        Player player = new Player("Tester", room);
        Item item = new Item("map", "a map", 2);

        assertTrue(player.addItem(item));
        assertSame(item, player.getItem("map"));
        assertTrue(player.getItemNames().contains("map"));
        assertEquals(2, player.getTotalWeight());
    }

    @Test
    public void testRemoveItem()
    {
        Room room = new Room("start");
        Player player = new Player("Tester", room);
        Item item = new Item("book", "a book", 3);
        player.addItem(item);

        Item removed = player.removeItem("book");
        assertSame(item, removed);
        assertNull(player.getItem("book"));
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    public void testOverweight()
    {
        Room room = new Room("start");
        Player player = new Player("Tester", room);
        Item heavy = new Item("safe", "a heavy safe", 25);

        assertFalse(player.addItem(heavy));
        assertNull(player.getItem("safe"));
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    public void testCurrentRoom()
    {
        Room room1 = new Room("room 1");
        Room room2 = new Room("room 2");
        Player player = new Player("Tester", room1);

        assertSame(room1, player.getCurrentRoom());
        player.setCurrentRoom(room2);
        assertSame(room2, player.getCurrentRoom());
    }

    @Test
    public void testHealth()
    {
        Room room = new Room("start");
        Player player = new Player("Tester", room);

        assertEquals(20, player.getHealth());
        assertEquals(20, player.getMaxHealth());
        assertTrue(player.isAlive());

        player.takeDamage(5);
        assertEquals(15, player.getHealth());

        player.takeDamage(100);
        assertEquals(0, player.getHealth());
        assertFalse(player.isAlive());

        player.resetHealth();
        assertEquals(20, player.getHealth());
        assertTrue(player.isAlive());
    }
}
