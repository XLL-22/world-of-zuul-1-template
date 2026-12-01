package cn.edu.whut.sept.zuul;

/**
 * go 命令的处理类，负责移动到指定方向的房间。
 *
 * @author XLL-22
 * @version 1.0
 */
public class GoCommand implements GameCommand
{
    /**
     * 执行 go 命令。
     * @param game 当前游戏实例
     * @param command 玩家输入的命令对象
     */
    @Override
    public void execute(Game game, Command command)
    {
        game.goRoom(command);
    }
}
