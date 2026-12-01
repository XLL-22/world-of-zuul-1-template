package cn.edu.whut.sept.zuul;

/**
 * back 命令的处理类，将玩家带回上一个房间。
 *
 * @author XLL-22
 * @version 1.0
 */
public class BackCommand implements GameCommand
{
    /**
     * 执行 back 命令。
     * @param game 当前游戏实例
     * @param command 玩家输入的命令对象
     */
    @Override
    public void execute(Game game, Command command)
    {
        game.goBack();
    }
}
