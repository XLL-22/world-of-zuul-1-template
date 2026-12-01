package cn.edu.whut.sept.zuul;

/**
 * look 命令的处理类，显示当前房间的详细信息（包括房间内的物品）。
 *
 * @author XLL-22
 * @version 1.0
 */
public class LookCommand implements GameCommand
{
    /**
     * 执行 look 命令。
     * @param game 当前游戏实例
     * @param command 玩家输入的命令对象
     */
    @Override
    public void execute(Game game, Command command)
    {
        game.look();
    }
}
