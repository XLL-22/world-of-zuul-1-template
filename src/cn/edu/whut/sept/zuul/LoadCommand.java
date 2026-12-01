package cn.edu.whut.sept.zuul;

/**
 * load 命令的处理类，从文件反序列化恢复游戏状态。
 *
 * @author XLL-22
 * @version 1.0
 */
public class LoadCommand implements GameCommand
{
    @Override
    public void execute(Game game, Command command)
    {
        game.loadGame();
    }
}
