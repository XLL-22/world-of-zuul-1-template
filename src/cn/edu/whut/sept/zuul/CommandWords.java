package cn.edu.whut.sept.zuul;

/**
 * 保存游戏中所有合法的命令字，并提供查询和显示功能。
 *
 * @author XLL-22
 * @version 1.0
 */
public class CommandWords
{
    private static final String[] validCommands = {
            "go", "quit", "help", "look", "items", "take", "drop", "back", "save", "load", "saves", "goal", "eat", "dance", "sing", "whereami", "talk", "fight", "run"
    };

    /**
     * 构造命令字集合。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断字符串是否为合法命令字。
     * @param aString 待检查的字符串
     * @return 是合法命令字返回 true，否则 false
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 在控制台打印所有合法命令字。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
