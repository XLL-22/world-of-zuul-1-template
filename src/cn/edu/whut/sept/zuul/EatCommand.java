package cn.edu.whut.sept.zuul;

/**
 * eat 命令的处理类，吃掉携带的 magic cookie 提升负重上限。
 *
 * @author XLL-22
 * @version 1.0
 */
public class EatCommand implements GameCommand
{
    @Override
    public void execute(Game game, Command command)
    {
        game.eatCookie(command);
    }
}
