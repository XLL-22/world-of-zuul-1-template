package cn.edu.whut.sept.zuul;

/**
 * saves 命令的处理类，列出三个存档槽位是否已有存档。
 *
 * @author XLL-22
 * @version 1.0
 */
public class SavesCommand implements GameCommand
{
    @Override
    public void execute(Game game, Command command)
    {
        game.listSaveSlots();
    }
}
