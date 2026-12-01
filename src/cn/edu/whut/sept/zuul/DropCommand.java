package cn.edu.whut.sept.zuul;

/**
 * drop 命令的处理类，丢弃玩家携带的指定物品到当前房间。
 *
 * @author XLL-22
 * @version 1.0
 */
public class DropCommand implements GameCommand
{
    /**
     * 执行 drop 命令。
     * @param game 当前游戏实例
     * @param command 玩家输入的命令对象
     */
    @Override
    public void execute(Game game, Command command)
    {
        game.dropItem(command);
    }
}
