package cn.edu.whut.sept.zuul;

/**
 * save 命令的处理类，将当前游戏状态序列化保存到文件。
 *
 * @author XLL-22
 * @version 1.0
 */
public class SaveCommand implements GameCommand
{
    @Override
    public void execute(Game game, Command command)
    {
        game.saveGame();
    }
}
