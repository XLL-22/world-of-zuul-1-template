package cn.edu.whut.sept.zuul;

import java.io.Serializable;

/**
 * 表示一个物品，具有名称、描述和重量。
 * 物品可以放在房间中，也可以被玩家携带。实现 Serializable 以支持存档。
 *
 * @author XLL-22
 * @version 1.0
 */
public class Item implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String name;
    private String description;
    private int weight;

    /**
     * 构造一个物品。
     * @param name 物品名称
     * @param description 物品描述
     * @param weight 物品重量
     */
    public Item(String name, String description, int weight)
    {
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 获取物品名称。
     * @return 物品名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取物品描述。
     * @return 物品描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物品重量。
     * @return 物品重量
     */
    public int getWeight()
    {
        return weight;
    }

    /**
     * 获取物品的完整描述文字。
     * @return 包含名称、描述和重量的字符串
     */
    public String getLongDescription()
    {
        return name + ": " + description + " (weight: " + weight + ")";
    }
}
