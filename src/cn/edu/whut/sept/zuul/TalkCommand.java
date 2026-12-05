package cn.edu.whut.sept.zuul;

/**
 * talk 命令的处理类，和当前房间的 NPC 对话。
 *
 * @author XLL-22
 * @version 1.0
 */
public class TalkCommand implements GameCommand
{
    @Override
    public void execute(Game game, Command command)
    {
        game.talk();
    }
}
