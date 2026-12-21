package cn.edu.whut.sept.zuul;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Properties;

/**
 * 用 Java2D 画出来的校园地图面板。
 * 房间方块、出口连线、当前房间高亮和物品/怪物标记都从 gameconfig.properties 读取。
 *
 * @author XLL-22
 * @version 1.0
 */
public class MapPanel extends JPanel
{
    private static final String CONFIG_FILE = "gameconfig.properties";
    private static final int BOX_WIDTH = 92;
    private static final int BOX_HEIGHT = 34;

    private final Properties props = new Properties();
    private final ArrayList<String> roomNames = new ArrayList<>();
    private final HashMap<String, RoomNode> nodes = new HashMap<>();
    private Room currentRoom;
    private String currentRoomName;

    /**
     * 构造地图面板，读取配置并设置大小。
     */
    public MapPanel()
    {
        setPreferredSize(new Dimension(820, 430));
        setBackground(new Color(244, 248, 252));
        loadConfig();
        currentRoomName = props.getProperty("start", "outside");
    }

    /**
     * 读取房间坐标、出口和标记信息。
     */
    private void loadConfig()
    {
        try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
        }
        catch (IOException e) {
            throw new RuntimeException("Cannot load map config: " + CONFIG_FILE, e);
        }

        String rooms = props.getProperty("rooms", "");
        roomNames.addAll(Arrays.asList(rooms.split(",")));

        for(String name : roomNames) {
            RoomNode node = new RoomNode();
            node.name = name;
            node.description = props.getProperty(name + ".desc", "a room");
            node.required = props.getProperty(name + ".required");
            node.hasItems = !props.getProperty(name + ".items", "").isEmpty();
            node.hasMonster = props.getProperty(name + ".monster") != null;

            String pos = props.getProperty(name + ".pos", "0,0");
            String[] xy = pos.split(",");
            node.x = Integer.parseInt(xy[0]);
            node.y = Integer.parseInt(xy[1]);

            String exits = props.getProperty(name + ".exits", "");
            if(!exits.isEmpty()) {
                for(String pair : exits.split(",")) {
                    String[] parts = pair.split(":");
                    node.exits.add(parts[1]);
                }
            }

            nodes.put(name, node);
        }
    }

    /**
     * 获取地图上的房间数量。
     * @return 房间数量
     */
    public int getRoomCount()
    {
        return roomNames.size();
    }

    /**
     * 设置当前房间，地图会重画高亮和标记。
     * @param room 当前房间对象
     */
    public void setCurrentRoom(Room room)
    {
        currentRoom = room;
        currentRoomName = findRoomName(room);
        repaint();
    }

    /**
     * 根据房间描述在配置里找房间名。
     * @param room 当前房间对象
     * @return 配置里的房间名，找不到时返回起点
     */
    private String findRoomName(Room room)
    {
        if(room == null) {
            return props.getProperty("start", "outside");
        }

        for(String name : roomNames) {
            String desc = props.getProperty(name + ".desc", "");
            if(desc.equals(room.getShortDescription())) {
                return name;
            }
        }
        return props.getProperty("start", "outside");
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        g2.setColor(new Color(40, 55, 70));
        g2.drawString("Campus Map", 18, 24);

        drawExits(g2);
        drawRooms(g2);
        drawLegend(g2);
    }

    /**
     * 画房间之间的出口连线。
     * @param g2 绘图对象
     */
    private void drawExits(Graphics2D g2)
    {
        g2.setColor(new Color(170, 185, 200));
        g2.setStroke(new BasicStroke(2f));

        for(String name : roomNames) {
            RoomNode from = nodes.get(name);
            for(String target : from.exits) {
                if(name.compareTo(target) > 0) {
                    continue;
                }
                RoomNode to = nodes.get(target);
                if(to == null) {
                    continue;
                }
                g2.drawLine(from.x, from.y, to.x, to.y);
            }
        }
    }

    /**
     * 画每个房间的方块和标记。
     * @param g2 绘图对象
     */
    private void drawRooms(Graphics2D g2)
    {
        for(String name : roomNames) {
            RoomNode node = nodes.get(name);
            boolean isCurrent = name.equals(currentRoomName);

            if(isCurrent) {
                g2.setColor(new Color(255, 214, 102));
            }
            else {
                g2.setColor(new Color(225, 235, 245));
            }

            g2.fillRoundRect(node.x - BOX_WIDTH / 2, node.y - BOX_HEIGHT / 2,
                             BOX_WIDTH, BOX_HEIGHT, 10, 10);

            if(isCurrent) {
                g2.setColor(new Color(200, 120, 0));
                g2.setStroke(new BasicStroke(3f));
            }
            else {
                g2.setColor(new Color(85, 105, 125));
                g2.setStroke(new BasicStroke(1.5f));
            }
            g2.drawRoundRect(node.x - BOX_WIDTH / 2, node.y - BOX_HEIGHT / 2,
                             BOX_WIDTH, BOX_HEIGHT, 10, 10);

            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            g2.setColor(new Color(35, 45, 55));
            g2.drawString(node.name, node.x - BOX_WIDTH / 2 + 8, node.y + 4);

            if(node.required != null) {
                g2.setColor(new Color(140, 85, 20));
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
                g2.drawString("L", node.x + BOX_WIDTH / 2 - 14, node.y - BOX_HEIGHT / 2 + 12);
            }

            boolean showMonster = node.hasMonster;
            boolean showItems = node.hasItems;
            if(isCurrent && currentRoom != null) {
                Monster monster = currentRoom.getMonster();
                showMonster = monster != null && monster.isAlive();
                showItems = !currentRoom.getItemNames().isEmpty();
            }

            if(showMonster) {
                g2.setColor(new Color(205, 70, 70));
                g2.fillOval(node.x - BOX_WIDTH / 2 + 7, node.y - BOX_HEIGHT / 2 + 6, 8, 8);
            }

            if(showItems) {
                g2.setColor(new Color(60, 130, 210));
                g2.fillOval(node.x + BOX_WIDTH / 2 - 15, node.y + BOX_HEIGHT / 2 - 14, 8, 8);
            }
        }
    }

    /**
     * 画图例。
     * @param g2 绘图对象
     */
    private void drawLegend(Graphics2D g2)
    {
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g2.setColor(new Color(90, 100, 110));
        g2.drawString("Yellow = current room   Red = monster   Blue = items   L = needs item",
                      18, getHeight() - 12);
    }

    /**
     * 一个房间节点，只保存画图需要的数据。
     */
    private static class RoomNode
    {
        String name;
        String description;
        int x;
        int y;
        String required;
        boolean hasItems;
        boolean hasMonster;
        final ArrayList<String> exits = new ArrayList<>();
    }
}
