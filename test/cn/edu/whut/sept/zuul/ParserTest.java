package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Parser 的单元测试，验证字符串行也能解析成命令，供图形界面使用。
 */
public class ParserTest
{
    @Test
    public void testParseLineWithTwoWords()
    {
        Parser parser = new Parser();
        Command command = parser.parseLine("go north");

        assertEquals("go", command.getCommandWord());
        assertEquals("north", command.getSecondWord());
        assertFalse(command.isUnknown());
    }

    @Test
    public void testParseLineWithOneWord()
    {
        Parser parser = new Parser();
        Command command = parser.parseLine("look");

        assertEquals("look", command.getCommandWord());
        assertFalse(command.hasSecondWord());
    }

    @Test
    public void testParseLineUnknownCommand()
    {
        Parser parser = new Parser();
        Command command = parser.parseLine("jump");

        assertTrue(command.isUnknown());
    }
}
