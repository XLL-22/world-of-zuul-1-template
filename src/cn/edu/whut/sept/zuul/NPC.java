package cn.edu.whut.sept.zuul;

import java.io.Serializable;

/**
 * 表示房间里的一个非玩家角色，玩家可以和它对话获得线索。
 *
 * @author XLL-22
 * @version 1.0
 */
public class NPC implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String name;
    private String message;

    /**
     * 构造一个 NPC。
     * @param name NPC 的名字
     * @param message 对话时说的话
     */
    public NPC(String name, String message)
    {
        this.name = name;
        this.message = message;
    }

    /**
     * 获取 NPC 名字。
     * @return NPC 名字
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取 NPC 的台词。
     * @return 对话内容
     */
    public String getMessage()
    {
        return message;
    }
}
