package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Room 类的单元测试，验证出口设置和物品管理。
 */
public class RoomTest
{
    @Test
    public void testSetAndGetExit()
    {
        Room room1 = new Room("room 1");
        Room room2 = new Room("room 2");
        room1.setExit("east", room2);
        assertSame(room2, room1.getExit("east"));
        assertNull(room1.getExit("west"));
    }

    @Test
    public void testAddAndRemoveItem()
    {
        Room room = new Room("test room");
        Item item = new Item("key", "a key", 1);
        room.addItem("key", item);
        assertSame(item, room.getItem("key"));
        assertTrue(room.getLongDescription().contains("a key"));

        Item removed = room.removeItem("key");
        assertSame(item, removed);
        assertNull(room.getItem("key"));
    }

    @Test
    public void testEmptyRoomDescription()
    {
        Room room = new Room("empty room");
        assertTrue(room.getLongDescription().contains("nothing"));
    }

    @Test
    public void testMonsterInRoom()
    {
        Room room = new Room("garden");
        Monster monster = new Monster("GuardDog", 8, 4, 80);
        room.setMonster(monster);

        assertSame(monster, room.getMonster());
        assertTrue(room.getLongDescription().contains("GuardDog"));

        room.removeMonster();
        assertNull(room.getMonster());
        assertFalse(room.getLongDescription().contains("GuardDog"));
    }

    @Test
    public void testExitAndItemNames()
    {
        Room room = new Room("lab");
        Room northRoom = new Room("north room");
        room.setExit("north", northRoom);
        room.addItem("key", new Item("key", "a key", 1));

        assertTrue(room.getExitDirections().contains("north"));
        assertTrue(room.getItemNames().contains("key"));
    }
}
