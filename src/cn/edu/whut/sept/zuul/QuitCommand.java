package cn.edu.whut.sept.zuul;

/**
 * quit 命令的处理类，负责结束游戏。
 *
 * @author XLL-22
 * @version 1.0
 */
public class QuitCommand implements GameCommand
{
    /**
     * 执行 quit 命令。
     * @param game 当前游戏实例
     * @param command 玩家输入的命令对象
     */
    @Override
    public void execute(Game game, Command command)
    {
        game.quit(command);
    }
}
