package cn.edu.whut.sept.zuul;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * 保存游戏存档所需的状态，包括当前房间、回退历史和玩家对象。
 * 通过 Java 序列化写入文件，读档时直接恢复这些对象。
 *
 * @author XLL-22
 * @version 1.0
 */
public class GameState implements Serializable
{
    private static final long serialVersionUID = 1L;

    private Room currentRoom;
    private Room previousRoom;
    private ArrayList<Room> roomHistory;
    private Player player;
    private boolean gameWon;
    private int score;
    private int steps;

    /**
     * 构造一个游戏状态快照。
     * @param currentRoom 当前房间
     * @param previousRoom 上一个房间
     * @param roomHistory 走过的房间历史，连续 back 会用到
     * @param player 玩家对象
     * @param gameWon 是否已通关
     * @param score 当前分数
     * @param steps 已走步数
     */
    public GameState(Room currentRoom, Room previousRoom, ArrayList<Room> roomHistory,
                     Player player, boolean gameWon, int score, int steps)
    {
        this.currentRoom = currentRoom;
        this.previousRoom = previousRoom;
        this.roomHistory = roomHistory;
        this.player = player;
        this.gameWon = gameWon;
        this.score = score;
        this.steps = steps;
    }

    /**
     * 兼容旧调用方式的历史构造函数。
     * @param currentRoom 当前房间
     * @param previousRoom 上一个房间
     * @param player 玩家对象
     * @param gameWon 是否已通关
     * @param score 当前分数
     * @param steps 已走步数
     */
    public GameState(Room currentRoom, Room previousRoom, Player player, boolean gameWon, int score, int steps)
    {
        this(currentRoom, previousRoom, null, player, gameWon, score, steps);
    }

    /**
     * 获取存档中的当前房间。
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 获取存档中的上一个房间。
     * @return 上一个房间
     */
    public Room getPreviousRoom()
    {
        return previousRoom;
    }

    /**
     * 获取存档中的回退历史。
     * @return 房间历史列表，旧存档可能返回 null
     */
    public ArrayList<Room> getRoomHistory()
    {
        return roomHistory;
    }

    /**
     * 获取存档中的玩家对象。
     * @return 玩家对象
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * 获取存档中是否已通关。
     * @return 已通关返回 true
     */
    public boolean isGameWon()
    {
        return gameWon;
    }

    /**
     * 获取存档中的分数。
     * @return 分数
     */
    public int getScore()
    {
        return score;
    }

    /**
     * 获取存档中的步数。
     * @return 步数
     */
    public int getSteps()
    {
        return steps;
    }
}
