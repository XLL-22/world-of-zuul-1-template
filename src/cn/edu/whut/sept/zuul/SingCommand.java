package cn.edu.whut.sept.zuul;

/**
 * sing 命令的处理类，随机打印一句歌词。
 *
 * @author XLL-22
 * @version 1.0
 */
public class SingCommand implements GameCommand
{
    private static final String[] LYRICS = {
        "♪ Twinkle twinkle little star ~",
        "♪ La la la, I don't care ~",
        "♪ Walking on sunshine, woah oh ~",
        "♪ It's a beautiful day, don't let it get away ~"
    };

    @Override
    public void execute(Game game, Command command)
    {
        int i = (int)(Math.random() * LYRICS.length);
        System.out.println(LYRICS[i]);
    }
}
