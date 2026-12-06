package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Set;
import java.util.HashMap;
import java.io.Serializable;

/**
 * 表示游戏中的一个房间。
 * 每个房间有描述、若干出口和可存放的物品。
 * 出口通过方向（如 east、west）映射到相邻房间。实现 Serializable 以支持存档。
 *
 * @author XLL-22
 * @version 1.0
 */
public class Room implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String description;
    private HashMap<String, Room> exits;
    private HashMap<String, Item> items;
    private String requiredItem;
    private NPC npc;
    private Monster monster;

    /**
     * 构造一个房间，初始化描述、空的出口表和空的物品表。
     * @param description 房间的文字描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new HashMap<>();
        this.requiredItem = null;
    }

    /**
     * 设置进入房间所需的物品。
     * @param itemName 物品名称，null 表示不需要
     */
    public void setRequiredItem(String itemName)
    {
        this.requiredItem = itemName;
    }

    /**
     * 获取进入房间所需的物品。
     * @return 物品名称，不需要则为 null
     */
    public String getRequiredItem()
    {
        return requiredItem;
    }

    /**
     * 设置房间里的 NPC。
     * @param npc NPC 对象
     */
    public void setNPC(NPC npc)
    {
        this.npc = npc;
    }

    /**
     * 获取房间里的 NPC。
     * @return NPC 对象，没有则返回 null
     */
    public NPC getNPC()
    {
        return npc;
    }

    /**
     * 设置房间里的怪物。
     * @param monster 怪物对象，null 表示没有怪物
     */
    public void setMonster(Monster monster)
    {
        this.monster = monster;
    }

    /**
     * 获取房间里的怪物。
     * @return 怪物对象，没有则返回 null
     */
    public Monster getMonster()
    {
        return monster;
    }

    /**
     * 清空房间里的怪物，击败怪物后调用。
     */
    public void removeMonster()
    {
        monster = null;
    }

    /**
     * 设置某个方向的出口连接到哪个房间。
     * @param direction 出口方向，如 "east"
     * @param neighbor 该方向连接的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 往房间里添加一个物品。
     * @param name 物品的名称，用于查找
     * @param item 物品对象
     */
    public void addItem(String name, Item item)
    {
        items.put(name, item);
    }

    /**
     * 按名称查找房间里的物品。
     * @param name 物品名称
     * @return 物品对象，不存在返回 null
     */
    public Item getItem(String name)
    {
        return items.get(name);
    }

    /**
     * 从房间里移除一个物品。
     * @param name 物品名称
     * @return 被移除的物品，不存在返回 null
     */
    public Item removeItem(String name)
    {
        return items.remove(name);
    }

    /**
     * 获取房间的简短描述。
     * @return 房间的描述文字
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，包括房间本身、出口和物品。
     * @return 包含房间描述、出口列表和物品列表的字符串
     */
    public String getLongDescription()
    {
        String result = "You are " + description + ".\n" + getExitString();
        result += "\n" + getItemString();
        if(monster != null && monster.isAlive()) {
            result += "\n" + monster.getLongDescription();
        }
        return result;
    }

    /**
     * 生成所有出口方向的描述字符串。
     * @return 以 "Exits:" 开头、后接各出口方向的字符串
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 生成房间里所有物品的描述字符串。
     * @return 房间物品列表的字符串
     */
    private String getItemString()
    {
        if(items.isEmpty()) {
            return "You see nothing here.";
        }
        String result = "You see:";
        for(String name : items.keySet()) {
            result += "\n  " + items.get(name).getLongDescription();
        }
        return result;
    }

    /**
     * 根据方向获取相邻房间。
     * @param direction 出口方向
     * @return 该方向的房间；若不存在返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 获取当前房间所有可用出口方向。
     * @return 出口方向列表
     */
    public ArrayList<String> getExitDirections()
    {
        ArrayList<String> directions = new ArrayList<>();
        directions.addAll(exits.keySet());
        return directions;
    }

    /**
     * 获取当前房间内所有物品名称。
     * @return 物品名称列表
     */
    public ArrayList<String> getItemNames()
    {
        ArrayList<String> names = new ArrayList<>();
        names.addAll(items.keySet());
        return names;
    }
}
