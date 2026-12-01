package cn.edu.whut.sept.zuul;

/**
 * 封装用户的一条命令，包含命令字和可选的第二单词（参数）。
 *
 * @author XLL-22
 * @version 1.0
 */
public class Command
{
    private String commandWord;
    private String secondWord;

    /**
     * 构造一条命令。
     * @param firstWord 命令字，如 "go"、"help"
     * @param secondWord 命令的第二单词，如方向 "north"
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令字。
     * @return 命令字字符串
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取命令的第二单词。
     * @return 第二单词字符串
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断命令是否无法识别。
     * @return 命令字为 null 时返回 true
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令是否带有第二单词。
     * @return 带有第二单词返回 true，否则 false
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
