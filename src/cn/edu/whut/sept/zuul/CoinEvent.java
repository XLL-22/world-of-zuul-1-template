package cn.edu.whut.sept.zuul;

/**
 * 金币事件，在当前房间放一枚金币。
 *
 * @author XLL-22
 * @version 1.0
 */
public class CoinEvent implements Event
{
    @Override
    public void trigger(Game game)
    {
        game.dropRandomCoin();
    }
}
