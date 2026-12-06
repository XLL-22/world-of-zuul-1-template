package cn.edu.whut.sept.zuul;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Properties;

/**
 * 从配置文件 gameconfig.properties 读取游戏世界定义，创建房间、出口、物品和 NPC。
 * 这样加房间或改物品只需改配置文件，不用动 Java 代码。
 *
 * @author XLL-22
 * @version 1.0
 */
public class GameConfigLoader
{
    private static final String CONFIG_FILE = "gameconfig.properties";

    /**
     * 加载配置文件并返回起点房间。
     * @return 游戏的起点房间
     */
    public static Room load()
    {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
        }
        catch (IOException e) {
            throw new RuntimeException("Cannot load " + CONFIG_FILE, e);
        }

        String[] roomNames = props.getProperty("rooms", "").split(",");
        HashMap<String, Room> rooms = new HashMap<>();

        for(String name : roomNames) {
            Room room = new Room(props.getProperty(name + ".desc", "a room"));
            rooms.put(name, room);
        }

        for(String name : roomNames) {
            Room room = rooms.get(name);
            String exits = props.getProperty(name + ".exits", "");
            if(!exits.isEmpty()) {
                for(String pair : exits.split(",")) {
                    String[] parts = pair.split(":");
                    room.setExit(parts[0], rooms.get(parts[1]));
                }
            }

            String required = props.getProperty(name + ".required");
            if(required != null) {
                room.setRequiredItem(required);
            }

            String npc = props.getProperty(name + ".npc");
            if(npc != null) {
                String[] parts = npc.split(":", 2);
                room.setNPC(new NPC(parts[0], parts[1]));
            }

            String monster = props.getProperty(name + ".monster");
            if(monster != null) {
                String[] parts = monster.split(":");
                if(parts.length != 4) {
                    throw new RuntimeException("Invalid monster config for room " + name);
                }
                room.setMonster(new Monster(parts[0], Integer.parseInt(parts[1]),
                                            Integer.parseInt(parts[2]), Integer.parseInt(parts[3])));
            }

            String items = props.getProperty(name + ".items", "");
            if(!items.isEmpty()) {
                for(String spec : items.split(",")) {
                    String[] parts = spec.split(":");
                    room.addItem(parts[0], new Item(parts[0], parts[1], Integer.parseInt(parts[2])));
                }
            }
        }

        return rooms.get(props.getProperty("start", roomNames[0]));
    }
}
