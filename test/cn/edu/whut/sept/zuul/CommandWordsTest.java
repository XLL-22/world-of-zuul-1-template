package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * CommandWords 类的单元测试，验证命令字识别。
 */
public class CommandWordsTest
{
    @Test
    public void testValidCommands()
    {
        CommandWords words = new CommandWords();
        assertTrue(words.isCommand("go"));
        assertTrue(words.isCommand("quit"));
        assertTrue(words.isCommand("help"));
        assertTrue(words.isCommand("look"));
        assertTrue(words.isCommand("items"));
        assertTrue(words.isCommand("take"));
        assertTrue(words.isCommand("drop"));
        assertTrue(words.isCommand("back"));
        assertTrue(words.isCommand("save"));
        assertTrue(words.isCommand("load"));
        assertTrue(words.isCommand("saves"));
    }

    @Test
    public void testInvalidCommand()
    {
        CommandWords words = new CommandWords();
        assertFalse(words.isCommand("fly"));
        assertFalse(words.isCommand(""));
        assertFalse(words.isCommand(null));
    }
}
