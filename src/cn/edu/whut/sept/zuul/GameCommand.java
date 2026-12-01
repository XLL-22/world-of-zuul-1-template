package cn.edu.whut.sept.zuul;

/**
 * 命令处理接口，所有具体命令类都实现它。
 * 采用命令模式，把"命令字"和"处理逻辑"分离，使新增命令无需修改 Game 的分支结构。
 *
 * @author XLL-22
 * @version 1.0
 */
public interface GameCommand
{
    /**
     * 执行该命令。
     * @param game 当前游戏实例，命令通过它访问游戏状态
     * @param command 玩家输入的命令对象
     */
    void execute(Game game, Command command);
}
