package cn.edu.whut.sept.zuul;

/**
 * items 命令的处理类，显示当前房间和玩家携带的所有物品及总重量。
 *
 * @author XLL-22
 * @version 1.0
 */
public class ItemsCommand implements GameCommand
{
    /**
     * 执行 items 命令。
     * @param game 当前游戏实例
     * @param command 玩家输入的命令对象
     */
    @Override
    public void execute(Game game, Command command)
    {
        game.printItems();
    }
}
