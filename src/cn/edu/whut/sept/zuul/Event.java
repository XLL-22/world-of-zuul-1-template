package cn.edu.whut.sept.zuul;

/**
 * 随机事件接口。进入房间时可能触发一个事件。
 * 不同事件实现此接口，方便继续扩展。
 *
 * @author XLL-22
 * @version 1.0
 */
public interface Event
{
    /**
     * 触发该事件。
     * @param game 当前游戏实例，事件通过它访问和修改游戏状态
     */
    void trigger(Game game);
}
