package cn.edu.whut.sept.zuul;

/**
 * whereami 命令的处理类，显示玩家当前位置。
 *
 * @author XLL-22
 * @version 1.0
 */
public class WhereamiCommand implements GameCommand
{
    @Override
    public void execute(Game game, Command command)
    {
        game.whereAmI();
    }
}
