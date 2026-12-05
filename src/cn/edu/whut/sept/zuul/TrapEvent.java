package cn.edu.whut.sept.zuul;

/**
 * 陷阱事件，把玩家传送回起点。
 *
 * @author XLL-22
 * @version 1.0
 */
public class TrapEvent implements Event
{
    @Override
    public void trigger(Game game)
    {
        game.teleportToStart();
    }
}
