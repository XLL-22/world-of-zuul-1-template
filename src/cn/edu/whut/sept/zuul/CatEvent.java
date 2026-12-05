package cn.edu.whut.sept.zuul;

/**
 * 遇到猫的事件，打印一句话，没有实际影响。
 *
 * @author XLL-22
 * @version 1.0
 */
public class CatEvent implements Event
{
    @Override
    public void trigger(Game game)
    {
        System.out.println("A cat wanders by and stares at you. It does not seem to like you.");
    }
}
