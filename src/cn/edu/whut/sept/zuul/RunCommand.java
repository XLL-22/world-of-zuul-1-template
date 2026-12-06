package cn.edu.whut.sept.zuul;

/**
 * run 命令的处理类，从当前房间的怪物身边逃走。
 *
 * @author XLL-22
 * @version 1.0
 */
public class RunCommand implements GameCommand
{
    @Override
    public void execute(Game game, Command command)
    {
        game.run();
    }
}
