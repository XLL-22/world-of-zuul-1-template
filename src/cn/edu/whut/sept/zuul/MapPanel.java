package cn.edu.whut.sept.zuul;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Properties;

/**
 * 用 Java2D 画出来的 2.5D 等距校园地图。
 * 房间画成带侧墙的斜视角地板，出口是连线，当前房间高亮并显示玩家位置。
 * 房间坐标和标记都从 gameconfig.properties 读取。
 *
 * @author XLL-22
 * @version 1.0
 */
public class MapPanel extends JPanel
{
    private static final String CONFIG_FILE = "gameconfig.properties";

    private static final double ORIGIN_X = 320;
    private static final double ORIGIN_Y = 25;
    private static final double SCALE_X = 0.8;
    private static final double SCALE_Y = 0.42;

    private static final int HALF_WIDTH = 54;
    private static final int HALF_HEIGHT = 27;
    private static final int WALL_DEPTH = 16;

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
     * 设置当前房间，地图会重画高亮和玩家位置。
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
        g2.drawString("Campus Map - 2.5D", 18, 24);

        drawExits(g2);
        drawRooms(g2);
        drawLegend(g2);
    }

    /**
     * 把配置坐标投影成等距屏幕坐标。
     * @param node 房间节点
     * @return 屏幕坐标
     */
    private ScreenPoint project(RoomNode node)
    {
        int sx = (int) Math.round(ORIGIN_X + (node.x - node.y) * SCALE_X);
        int sy = (int) Math.round(ORIGIN_Y + (node.x + node.y) * SCALE_Y);
        return new ScreenPoint(sx, sy);
    }

    /**
     * 画房间之间的出口通道。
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
                ScreenPoint a = project(from);
                ScreenPoint b = project(to);
                g2.drawLine(a.x, a.y, b.x, b.y);
            }
        }
    }

    /**
     * 按从远到近的顺序画房间，避免侧墙盖住前面的地板。
     * @param g2 绘图对象
     */
    private void drawRooms(Graphics2D g2)
    {
        ArrayList<RoomNode> ordered = new ArrayList<>(nodes.values());
        ordered.sort(Comparator.comparingInt(node -> project(node).y));

        for(RoomNode node : ordered) {
            drawRoomTile(g2, node);
        }
    }

    /**
     * 画一个带侧墙的等距房间块。
     * @param g2 绘图对象
     * @param node 房间节点
     */
    private void drawRoomTile(Graphics2D g2, RoomNode node)
    {
        ScreenPoint p = project(node);
        boolean isCurrent = node.name.equals(currentRoomName);

        Color wallLeft = isCurrent ? new Color(214, 150, 45) : new Color(168, 182, 196);
        Color wallRight = isCurrent ? new Color(190, 125, 30) : new Color(145, 160, 176);
        Color floor = isCurrent ? new Color(255, 214, 102) : new Color(225, 235, 245);

        int[] leftX = {p.x - HALF_WIDTH, p.x, p.x, p.x - HALF_WIDTH};
        int[] leftY = {p.y, p.y + HALF_HEIGHT, p.y + HALF_HEIGHT + WALL_DEPTH, p.y + WALL_DEPTH};
        int[] rightX = {p.x, p.x + HALF_WIDTH, p.x + HALF_WIDTH, p.x};
        int[] rightY = {p.y + HALF_HEIGHT, p.y, p.y + WALL_DEPTH, p.y + HALF_HEIGHT + WALL_DEPTH};

        drawPolygon(g2, leftX, leftY, wallLeft, new Color(100, 115, 130));
        drawPolygon(g2, rightX, rightY, wallRight, new Color(100, 115, 130));

        int[] floorX = {p.x, p.x + HALF_WIDTH, p.x, p.x - HALF_WIDTH};
        int[] floorY = {p.y - HALF_HEIGHT, p.y, p.y + HALF_HEIGHT, p.y};
        drawPolygon(g2, floorX, floorY, floor,
                    isCurrent ? new Color(190, 110, 0) : new Color(85, 105, 125));

        Font font = new Font(Font.SANS_SERIF, Font.BOLD, 11);
        g2.setFont(font);
        FontMetrics metrics = g2.getFontMetrics(font);
        g2.setColor(new Color(35, 45, 55));
        g2.drawString(node.name, p.x - metrics.stringWidth(node.name) / 2, p.y + 4);

        if(node.required != null) {
            g2.setColor(new Color(140, 85, 20));
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
            g2.drawString("L", p.x + HALF_WIDTH - 14, p.y - 8);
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
            g2.fillOval(p.x - HALF_WIDTH + 8, p.y - 4, 9, 9);
        }

        if(showItems) {
            g2.setColor(new Color(60, 130, 210));
            g2.fillOval(p.x + HALF_WIDTH - 17, p.y - 4, 9, 9);
        }

        if(isCurrent) {
            drawPlayer(g2, p.x, p.y - HALF_HEIGHT + 6);
        }
    }

    /**
     * 画当前房间里的玩家标记。
     * @param g2 绘图对象
     * @param x 玩家横坐标
     * @param y 玩家纵坐标
     */
    private void drawPlayer(Graphics2D g2, int x, int y)
    {
        g2.setColor(new Color(35, 90, 170));
        g2.fillOval(x - 5, y - 10, 10, 10);
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(x, y, x, y + 10);
        g2.setStroke(new BasicStroke(1f));
    }

    /**
     * 画多边形并填色。
     * @param g2 绘图对象
     * @param xs 横坐标数组
     * @param ys 纵坐标数组
     * @param fill 填充颜色
     * @param border 边框颜色
     */
    private void drawPolygon(Graphics2D g2, int[] xs, int[] ys, Color fill, Color border)
    {
        Polygon polygon = new Polygon(xs, ys, xs.length);
        g2.setColor(fill);
        g2.fillPolygon(polygon);
        g2.setColor(border);
        g2.drawPolygon(polygon);
    }

    /**
     * 画图例。
     * @param g2 绘图对象
     */
    private void drawLegend(Graphics2D g2)
    {
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g2.setColor(new Color(90, 100, 110));
        g2.drawString("Yellow = current room   Blue figure = you   Red = monster   Blue dot = items   L = needs item",
                      18, getHeight() - 12);
    }

    /**
     * 屏幕坐标。
     */
    private static class ScreenPoint
    {
        final int x;
        final int y;

        ScreenPoint(int x, int y)
        {
            this.x = x;
            this.y = y;
        }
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
