package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.HashMap;
import java.io.Serializable;

/**
 * 表示游戏中的玩家，保存玩家姓名、所在房间和携带的物品。
 * 玩家携带物品有总重量上限，超过上限时不能拾取新物品。实现 Serializable 以支持存档。
 *
 * @author XLL-22
 * @version 1.0
 */
public class Player implements Serializable
{
    private static final long serialVersionUID = 2L;
    private static final int DEFAULT_HEALTH = 20;

    private String name;
    private Room currentRoom;
    private HashMap<String, Item> items;
    private int maxWeight;
    private int health;
    private int maxHealth;

    /**
     * 构造一个玩家。
     * @param name 玩家姓名
     * @param startRoom 玩家的初始房间
     */
    public Player(String name, Room startRoom)
    {
        this.name = name;
        this.currentRoom = startRoom;
        this.items = new HashMap<>();
        this.maxWeight = 20;
        this.health = DEFAULT_HEALTH;
        this.maxHealth = DEFAULT_HEALTH;
    }

    /**
     * 获取玩家姓名。
     * @return 玩家姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取玩家当前所在房间。
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 设置玩家当前所在房间。
     * @param room 新的房间
     */
    public void setCurrentRoom(Room room)
    {
        this.currentRoom = room;
    }

    /**
     * 拾取一个物品。若超过负重上限，返回 false 且不拾取。
     * @param item 要拾取的物品
     * @return 拾取成功返回 true，超重返回 false
     */
    public boolean addItem(Item item)
    {
        if(getTotalWeight() + item.getWeight() > maxWeight) {
            return false;
        }
        items.put(item.getName(), item);
        return true;
    }

    /**
     * 丢弃一个物品。
     * @param name 要丢弃的物品名称
     * @return 被丢弃的物品，不存在返回 null
     */
    public Item removeItem(String name)
    {
        return items.remove(name);
    }

    /**
     * 按名称查找玩家携带的物品。
     * @param name 物品名称
     * @return 物品对象，不存在返回 null
     */
    public Item getItem(String name)
    {
        return items.get(name);
    }

    /**
     * 计算玩家携带物品的总重量。
     * @return 总重量
     */
    public int getTotalWeight()
    {
        int total = 0;
        for(Item item : items.values()) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 获取负重上限。
     * @return 负重上限
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 设置负重上限，吃 magic cookie 后调用。
     * @param maxWeight 新的负重上限
     */
    public void setMaxWeight(int maxWeight)
    {
        this.maxWeight = maxWeight;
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
     * 获取生命值上限。
     * @return 生命值上限
     */
    public int getMaxHealth()
    {
        return maxHealth;
    }

    /**
     * 玩家受到伤害，生命值不会低于 0。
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
     * 判断玩家是否还活着。
     * @return 生命值大于 0 返回 true
     */
    public boolean isAlive()
    {
        return health > 0;
    }

    /**
     * 把生命值恢复到上限，战败后回起点时调用。
     */
    public void resetHealth()
    {
        health = maxHealth;
    }

    /**
     * 获取玩家携带的所有物品名称。
     * @return 物品名称列表
     */
    public ArrayList<String> getItemNames()
    {
        ArrayList<String> names = new ArrayList<>();
        names.addAll(items.keySet());
        return names;
    }

    /**
     * 生成玩家携带物品的描述文字。
     * @return 包含物品列表和总重量的字符串
     */
    public String getItemsDescription()
    {
        if(items.isEmpty()) {
            return "You are carrying nothing. (weight: 0/" + maxWeight + ")";
        }
        String result = "You are carrying:";
        for(Item item : items.values()) {
            result += "\n  " + item.getLongDescription();
        }
        result += "\nTotal weight: " + getTotalWeight() + "/" + maxWeight;
        return result;
    }
}
