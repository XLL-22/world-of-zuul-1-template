package cn.edu.whut.sept.zuul;

/**
 * dance 命令的处理类，打印一段 ASCII 舞蹈动画。
 *
 * @author XLL-22
 * @version 1.0
 */
public class DanceCommand implements GameCommand
{
    @Override
    public void execute(Game game, Command command)
    {
        game.dance();
    }
}
