package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.io.File;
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

    @AfterEach
    public void cleanSaveFiles()
    {
        String[] fileNames = {"gamestate1.ser", "gamestate2.ser", "gamestate3.ser", "gamestate9.ser"};
        for(String fileName : fileNames) {
            File file = new File(fileName);
            if(file.exists()) {
                file.delete();
            }
        }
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

    @Test
    public void testSaveAndLoadSelectedSlot()
    {
        Game game = newGame();
        game.goRoom(new Command("go", "east"));
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
        assertEquals(1, game.getSteps());

        game.saveGame(new Command("save", "2"));
        game.goRoom(new Command("go", "west"));
        assertEquals("outside the main entrance of the university",
                     game.getCurrentRoom().getShortDescription());

        game.loadGame(new Command("load", "2"));
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
        assertEquals(1, game.getSteps());
    }

    @Test
    public void testDifferentSaveSlotsKeepDifferentStates()
    {
        Game game = newGame();
        game.takeItem(new Command("take", "map"));
        game.saveGame(new Command("save", "1"));

        game.goRoom(new Command("go", "east"));
        game.saveGame(new Command("save", "2"));

        game.loadGame(new Command("load", "1"));
        assertEquals("outside the main entrance of the university",
                     game.getCurrentRoom().getShortDescription());
        assertEquals(0, game.getSteps());

        game.loadGame(new Command("load", "2"));
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
        assertEquals(1, game.getSteps());
        assertNotNull(game.getPlayer().getItem("map"));
    }

    @Test
    public void testInvalidSaveSlotCreatesNoFile()
    {
        Game game = newGame();
        game.saveGame(new Command("save", "9"));
        assertFalse(new File("gamestate9.ser").exists());
    }

    @Test
    public void testFightDefeatsMonsterAndAddsScore()
    {
        Game game = newGame();
        game.goRoom(new Command("go", "north"));
        Room garden = game.getCurrentRoom();

        assertNotNull(garden.getMonster());
        assertEquals(0, game.getScore());

        game.fight();
        assertTrue(garden.getMonster().isAlive());
        assertEquals(16, game.getPlayer().getHealth());

        game.fight();
        assertNull(garden.getMonster());
        assertEquals(80, game.getScore());
    }

    @Test
    public void testRunFromMonsterGoesBackToOutside()
    {
        Game game = newGame();
        game.goRoom(new Command("go", "north"));
        assertEquals("in the campus garden", game.getCurrentRoom().getShortDescription());

        game.run();
        assertEquals("outside the main entrance of the university",
                     game.getCurrentRoom().getShortDescription());
        assertEquals(1, game.getSteps());
    }

    @Test
    public void testCannotLeaveWhileMonsterIsAlive()
    {
        Game game = newGame();
        game.goRoom(new Command("go", "north"));

        game.goRoom(new Command("go", "south"));
        assertEquals("in the campus garden", game.getCurrentRoom().getShortDescription());
    }

    @Test
    public void testDefeatReturnsToStartAndRestoresHealth()
    {
        Game game = newGame();
        game.goRoom(new Command("go", "north"));
        game.getPlayer().takeDamage(18);

        game.fight();

        assertEquals("outside the main entrance of the university",
                     game.getCurrentRoom().getShortDescription());
        assertEquals(20, game.getPlayer().getHealth());
    }

    @Test
    public void testExecuteCommandFromLine()
    {
        Game game = newGame();
        game.executeCommand("take map");
        assertNotNull(game.getPlayer().getItem("map"));
    }

    @Test
    public void testQuitFlag()
    {
        Game game = newGame();
        assertFalse(game.isWantToQuit());

        game.executeCommand("quit");
        assertTrue(game.isWantToQuit());
    }

    @Test
    public void testBackCanRetraceMultipleRooms()
    {
        Game game = newGame();
        game.takeItem(new Command("take", "map"));
        game.goRoom(new Command("go", "east"));
        game.goRoom(new Command("go", "north"));
        assertEquals("in the university library", game.getCurrentRoom().getShortDescription());

        game.goBack();
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());

        game.goBack();
        assertEquals("outside the main entrance of the university",
                     game.getCurrentRoom().getShortDescription());

        game.goBack();
        assertEquals("outside the main entrance of the university",
                     game.getCurrentRoom().getShortDescription());
    }

    @Test
    public void testSaveLoadKeepsBackHistory()
    {
        Game game = newGame();
        game.takeItem(new Command("take", "map"));
        game.goRoom(new Command("go", "east"));
        game.goRoom(new Command("go", "north"));
        game.saveGame(new Command("save", "3"));

        game.goBack();
        game.goBack();
        assertEquals("outside the main entrance of the university",
                     game.getCurrentRoom().getShortDescription());

        game.loadGame(new Command("load", "3"));
        assertEquals("in the university library", game.getCurrentRoom().getShortDescription());

        game.goBack();
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());

        game.goBack();
        assertEquals("outside the main entrance of the university",
                     game.getCurrentRoom().getShortDescription());
    }

    @Test
    public void testSaveSlotStatus()
    {
        Game game = newGame();
        assertFalse(game.hasSaveInSlot("1"));
        assertFalse(game.hasSaveInSlot("2"));

        game.saveGame(new Command("save", "2"));

        assertTrue(game.hasSaveInSlot("2"));
        assertFalse(game.hasSaveInSlot("1"));
        assertFalse(game.hasSaveInSlot("9"));
    }
}
