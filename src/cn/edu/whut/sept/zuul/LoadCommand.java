package cn.edu.whut.sept.zuul;

/**
 * load 命令的处理类，从指定槽位反序列化恢复游戏状态。
 * 命令写成 load 1、load 2 或 load 3；不带参数时读取槽位 1。
 *
 * @author XLL-22
 * @version 1.0
 */
public class LoadCommand implements GameCommand
{
    @Override
    public void execute(Game game, Command command)
    {
        game.loadGame(command);
    }
}
