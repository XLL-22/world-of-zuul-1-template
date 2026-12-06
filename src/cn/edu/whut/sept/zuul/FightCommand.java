package cn.edu.whut.sept.zuul;

/**
 * fight 命令的处理类，攻击当前房间里的怪物。
 *
 * @author XLL-22
 * @version 1.0
 */
public class FightCommand implements GameCommand
{
    @Override
    public void execute(Game game, Command command)
    {
        game.fight();
    }
}
