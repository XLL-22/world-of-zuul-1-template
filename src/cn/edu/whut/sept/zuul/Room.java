package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 表示游戏中的一个房间。
 * 每个房间有描述和若干出口，出口通过方向（如 east、west）映射到相邻房间。
 *
 * @author XLL-22
 * @version 1.0
 */
public class Room
{
    private String description;
    private HashMap<String, Room> exits;

    /**
     * 构造一个房间，初始化描述和空的出口表。
     * @param description 房间的文字描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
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
     * 获取房间的简短描述。
     * @return 房间的描述文字
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，包括房间本身和所有出口。
     * @return 包含房间描述和出口列表的字符串
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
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
     * 根据方向获取相邻房间。
     * @param direction 出口方向
     * @return 该方向的房间；若不存在返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
