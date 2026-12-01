package cn.edu.whut.sept.zuul;

/**
 * take 命令的处理类，拾取当前房间内的指定物品。
 *
 * @author XLL-22
 * @version 1.0
 */
public class TakeCommand implements GameCommand
{
    /**
     * 执行 take 命令。
     * @param game 当前游戏实例
     * @param command 玩家输入的命令对象
     */
    @Override
    public void execute(Game game, Command command)
    {
        game.takeItem(command);
    }
}
