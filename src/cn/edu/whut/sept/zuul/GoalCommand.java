package cn.edu.whut.sept.zuul;

/**
 * goal 命令的处理类，显示当前任务目标和完成进度。
 *
 * @author XLL-22
 * @version 1.0
 */
public class GoalCommand implements GameCommand
{
    @Override
    public void execute(Game game, Command command)
    {
        game.showGoal();
    }
}
