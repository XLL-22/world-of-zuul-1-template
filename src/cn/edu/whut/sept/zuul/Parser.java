package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 命令解析器：读取用户输入，拆分为命令字和参数，并生成 Command 对象。
 *
 * @author XLL-22
 * @version 1.0
 */
public class Parser
{
    private CommandWords commands;
    private Scanner reader;

    /**
     * 构造解析器，初始化命令字集合和输入扫描器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 读取一行输入并解析为命令。
     * 若命令字合法，返回包含该命令字的 Command；否则返回未知命令。
     * @return 解析后的 Command 对象
     */
    public Command getCommand()
    {
        System.out.print("> ");
        return parseLine(reader.nextLine());
    }

    /**
     * 把一行字符串解析为命令，供图形界面等非控制台入口调用。
     * @param inputLine 用户输入的一行文字
     * @return 解析后的 Command 对象
     */
    public Command parseLine(String inputLine)
    {
        String word1 = null;
        String word2 = null;

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 显示所有可用的命令字。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
