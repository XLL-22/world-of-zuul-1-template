package cn.edu.whut.sept.zuul;

/**
 * save 命令的处理类，将当前游戏状态序列化保存到指定槽位。
 * 命令写成 save 1、save 2 或 save 3；不带参数时保存到槽位 1。
 *
 * @author XLL-22
 * @version 1.0
 */
public class SaveCommand implements GameCommand
{
    @Override
    public void execute(Game game, Command command)
    {
        game.saveGame(command);
    }
}
