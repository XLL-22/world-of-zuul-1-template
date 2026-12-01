package cn.edu.whut.sept.zuul;

/**
 * help 命令的处理类，打印游戏帮助信息。
 *
 * @author XLL-22
 * @version 1.0
 */
public class HelpCommand implements GameCommand
{
    /**
     * 执行 help 命令。
     * @param game 当前游戏实例
     * @param command 玩家输入的命令对象
     */
    @Override
    public void execute(Game game, Command command)
    {
        game.printHelp();
    }
}
