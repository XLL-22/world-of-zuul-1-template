package cn.edu.whut.sept.zuul;

import java.io.Serializable;

/**
 * 表示房间里的怪物。怪物有名字、生命值、攻击力和击败后的奖励分。
 * 实现 Serializable，这样存档时可以连同房间一起保存。
 *
 * @author XLL-22
 * @version 1.0
 */
public class Monster implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String name;
    private int health;
    private int damage;
    private int reward;

    /**
     * 构造一个怪物。
     * @param name 怪物名字
     * @param health 初始生命值
     * @param damage 每次攻击造成的伤害
     * @param reward 击败后获得的分数
     */
    public Monster(String name, int health, int damage, int reward)
    {
        this.name = name;
        this.health = health;
        this.damage = damage;
        this.reward = reward;
    }

    /**
     * 获取怪物名字。
     * @return 怪物名字
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取当前生命值。
     * @return 当前生命值
     */
    public int getHealth()
    {
        return health;
    }

    /**
     * 获取怪物每次造成的伤害。
     * @return 伤害值
     */
    public int getDamage()
    {
        return damage;
    }

    /**
     * 获取击败怪物后的奖励分。
     * @return 奖励分
     */
    public int getReward()
    {
        return reward;
    }

    /**
     * 判断怪物是否还活着。
     * @return 生命值大于 0 返回 true
     */
    public boolean isAlive()
    {
        return health > 0;
    }

    /**
     * 怪物受到伤害，生命值不会低于 0。
     * @param amount 受到的伤害值
     */
    public void takeDamage(int amount)
    {
        health -= amount;
        if(health < 0) {
            health = 0;
        }
    }

    /**
     * 生成怪物的房间描述。
     * @return 怪物提示文字
     */
    public String getLongDescription()
    {
        return "A " + name + " is here. (health: " + health + ")";
    }
}
