package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Game 类的单元测试，验证移动、物品转移、关卡条件等行为。
 * 每个测试都关闭随机事件，避免结果受随机性影响。
 */
public class GameTest
{
    private Game newGame()
    {
        Game game = new Game();
        game.disableEvents();
        return game;
    }

    @Test
    public void testGoRoom()
    {
        Game game = newGame();
        game.goRoom(new Command("go", "east"));
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
    }

    @Test
    public void testGoRoomNoExit()
    {
        Game game = newGame();
        game.goRoom(new Command("go", "east"));
        game.goRoom(new Command("go", "east"));
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
    }

    @Test
    public void testTakeItemAddsScore()
    {
        Game game = newGame();
        game.takeItem(new Command("take", "map"));
        assertNotNull(game.getPlayer().getItem("map"));
        assertEquals(10, game.getScore());
        assertNull(game.getCurrentRoom().getItem("map"));
    }

    @Test
    public void testRequiredItemBlocksEntry()
    {
        Game game = newGame();
        game.goRoom(new Command("go", "east"));
        game.goRoom(new Command("go", "north"));
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());

        game.goRoom(new Command("go", "west"));
        game.takeItem(new Command("take", "map"));
        game.goRoom(new Command("go", "east"));
        game.goRoom(new Command("go", "north"));
        assertEquals("in the university library", game.getCurrentRoom().getShortDescription());
    }

    @Test
    public void testEatCookieWithoutCookie()
    {
        Game game = newGame();
        game.eatCookie(new Command("eat", "cookie"));
        assertEquals(20, game.getPlayer().getMaxWeight());
    }

    @Test
    public void testStepsCount()
    {
        Game game = newGame();
        game.goRoom(new Command("go", "east"));
        game.goRoom(new Command("go", "west"));
        assertEquals(2, game.getSteps());
    }
}
