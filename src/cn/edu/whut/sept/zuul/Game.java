/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.ArrayList;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.IOException;

public class Game
{
    private static final String SAVE_FILE = "gamestate.ser";
    private static final String[] TARGET_ITEMS = {"map", "book", "key"};

    private Parser parser;
    private Room currentRoom;
    private Room startRoom;
    private Room previousRoom;
    private Player player;
    private HashMap<String, GameCommand> commands;
    private ArrayList<Event> events;
    private boolean wantToQuit;
    private boolean gameWon;
    private int score;
    private int steps;
    private boolean eventsEnabled;

    /**
     * 创建游戏并初始化内部数据和解析器.
     */
    public Game()
    {
        createRooms();
        startRoom = currentRoom;
        player = new Player("Explorer", currentRoom);
        parser = new Parser();
        createCommands();
        createEvents();
        wantToQuit = false;
        gameWon = false;
        score = 0;
        steps = 0;
        eventsEnabled = true;
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫，并往部分房间放置物品。
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;
        Room library, garden, cafe, dorm, gym, basement;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        library = new Room("in the university library");
        garden = new Room("in the campus garden");
        cafe = new Room("in the campus cafe");
        dorm = new Room("in a student dormitory");
        gym = new Room("in the university gym");
        basement = new Room("in the dark basement of the lab building");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        outside.setExit("north", garden);

        theater.setExit("west", outside);
        theater.setExit("north", library);

        library.setExit("south", theater);
        library.setExit("east", garden);

        garden.setExit("west", library);
        garden.setExit("south", outside);
        garden.setExit("east", cafe);

        cafe.setExit("west", garden);
        cafe.setExit("south", dorm);

        dorm.setExit("north", cafe);
        dorm.setExit("west", pub);
        dorm.setExit("south", gym);

        pub.setExit("east", outside);
        pub.setExit("north", dorm);

        gym.setExit("north", dorm);

        lab.setExit("north", outside);
        lab.setExit("east", office);
        lab.setExit("down", basement);

        office.setExit("west", lab);
        office.setRequiredItem("key");

        library.setRequiredItem("map");
        basement.setRequiredItem("book");

        basement.setExit("up", lab);

        // put items in rooms
        outside.addItem("map", new Item("map", "a campus map", 1));
        pub.addItem("beer", new Item("beer", "a cold beer", 2));
        lab.addItem("computer", new Item("computer", "a laptop computer", 5));
        library.addItem("book", new Item("book", "a book reveals the secret of the basement", 3));
        library.addItem("novel", new Item("novel", "an interesting novel", 2));
        garden.addItem("flower", new Item("flower", "a fresh flower", 1));
        cafe.addItem("coffee", new Item("coffee", "a cup of hot coffee", 1));
        dorm.addItem("coin", new Item("coin", "a shiny coin", 1));
        gym.addItem("dumbbell", new Item("dumbbell", "a heavy dumbbell", 10));
        basement.addItem("cookie", new Item("cookie", "a magic cookie", 1));
        basement.addItem("key", new Item("key", "a key to the admin office", 1));

        // put an NPC in the pub
        pub.setNPC(new NPC("Bartender", "Want to find the treasures? First grab the map outside, then it'll guide you into the library."));

        currentRoom = outside;  // start game outside
    }

    /**
     * 初始化所有命令及其处理对象。
     * 采用命令模式后，新增命令只需在此注册一个处理类。
     */
    private void createCommands()
    {
        commands = new HashMap<>();
        commands.put("help", new HelpCommand());
        commands.put("go", new GoCommand());
        commands.put("quit", new QuitCommand());
        commands.put("look", new LookCommand());
        commands.put("items", new ItemsCommand());
        commands.put("take", new TakeCommand());
        commands.put("drop", new DropCommand());
        commands.put("back", new BackCommand());
        commands.put("save", new SaveCommand());
        commands.put("load", new LoadCommand());
        commands.put("goal", new GoalCommand());
        commands.put("eat", new EatCommand());
        commands.put("dance", new DanceCommand());
        commands.put("sing", new SingCommand());
        commands.put("whereami", new WhereamiCommand());
        commands.put("talk", new TalkCommand());
    }

    /**
     * 初始化随机事件列表。
     */
    private void createEvents()
    {
        events = new ArrayList<>();
        events.add(new CatEvent());
        events.add(new CoinEvent());
        events.add(new TrapEvent());
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        while (! wantToQuit) {
            Command command = parser.getCommand();
            processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令。
     * 通过查表找到命令处理对象并调用，不再使用 if-else 分支堆砌。
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     */
    private void processCommand(Command command)
    {
        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return;
        }

        String commandWord = command.getCommandWord();
        GameCommand cmd = commands.get(commandWord);
        if(cmd != null) {
            cmd.execute(this, command);
        }
        else {
            System.out.println("I don't know what you mean...");
        }
    }

    // implementations of user commands:

    /**
     * 执行help指令，在终端打印游戏帮助信息.
     * 此处会输出游戏中用户可以输入的命令列表
     */
    public void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行go指令，向房间的指定方向出口移动。
     * @param command 玩家输入的 go 命令
     */
    public void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else if (nextRoom.getRequiredItem() != null && player.getItem(nextRoom.getRequiredItem()) == null) {
            System.out.println("You need the " + nextRoom.getRequiredItem() + " to enter.");
        }
        else {
            previousRoom = currentRoom;
            currentRoom = nextRoom;
            player.setCurrentRoom(currentRoom);
            steps++;
            System.out.println(currentRoom.getLongDescription());
            maybeTriggerEvent();
        }
    }

    /**
     * 每次移动后有 20% 概率触发一个随机事件。
     */
    private void maybeTriggerEvent()
    {
        if(eventsEnabled && Math.random() < 0.2) {
            Event event = events.get((int)(Math.random() * events.size()));
            event.trigger(this);
        }
    }

    /**
     * 在当前房间放一枚金币，供 CoinEvent 调用。
     */
    public void dropRandomCoin()
    {
        currentRoom.addItem("coin", new Item("coin", "a shiny coin", 1));
        System.out.println("Something glitters on the floor. A coin appeared!");
    }

    /**
     * 把玩家传送回起点，供 TrapEvent 调用。
     */
    public void teleportToStart()
    {
        System.out.println("The floor gives way! You fall and land back at the entrance.");
        currentRoom = startRoom;
        previousRoom = null;
        player.setCurrentRoom(currentRoom);
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行back指令，退回上一个房间。
     */
    public void goBack()
    {
        if(previousRoom == null) {
            System.out.println("You cannot go back. You are at the starting point.");
            return;
        }
        currentRoom = previousRoom;
        previousRoom = null;
        player.setCurrentRoom(currentRoom);
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行look指令，显示当前房间的完整描述（包括物品）。
     */
    public void look()
    {
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行items指令，显示房间内和玩家携带的物品及重量。
     */
    public void printItems()
    {
        System.out.println("Room items:");
        System.out.println(currentRoom.getLongDescription());
        System.out.println();
        System.out.println(player.getItemsDescription());
    }

    /**
     * 执行take指令，拾取当前房间内的物品。
     * @param command 玩家输入的 take 命令
     */
    public void takeItem(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Take what?");
            return;
        }

        String itemName = command.getSecondWord();
        Item item = currentRoom.getItem(itemName);
        if(item == null) {
            System.out.println("There is no such item here.");
            return;
        }

        if(player.addItem(item)) {
            currentRoom.removeItem(itemName);
            score += item.getWeight() * 10;
            System.out.println("You took the " + itemName + ". (+" + (item.getWeight() * 10) + " points)");
            checkWinCondition();
        }
        else {
            System.out.println("You cannot carry it. It is too heavy!");
        }
    }

    /**
     * 检查是否满足通关条件：集齐所有目标物品。
     */
    private void checkWinCondition()
    {
        if(gameWon) {
            return;
        }
        for(String target : TARGET_ITEMS) {
            if(player.getItem(target) == null) {
                return;
            }
        }
        gameWon = true;
        score += 500;
        System.out.println();
        System.out.println("*** CONGRATULATIONS! You collected all three treasures! ***");
        System.out.println("*** You have completed your quest. Type 'quit' to exit. ***");
        System.out.println("*** Final score: " + score + " points in " + steps + " steps. ***");
        System.out.println();
    }

    /**
     * 执行drop指令，丢弃玩家携带的物品到当前房间。
     * @param command 玩家输入的 drop 命令
     */
    public void dropItem(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return;
        }

        String itemName = command.getSecondWord();
        Item item = player.removeItem(itemName);
        if(item == null) {
            System.out.println("You are not carrying that.");
            return;
        }

        currentRoom.addItem(itemName, item);
        System.out.println("You dropped the " + itemName + ".");
    }

    /**
     * 执行eat指令，吃掉携带的 magic cookie 提升负重上限。
     * @param command 玩家输入的 eat 命令
     */
    public void eatCookie(Command command)
    {
        String itemName = command.hasSecondWord() ? command.getSecondWord() : "cookie";
        Item cookie = player.getItem(itemName);
        if(cookie == null) {
            System.out.println("You are not carrying a " + itemName + ".");
            return;
        }
        player.removeItem(itemName);
        player.setMaxWeight(player.getMaxWeight() + 10);
        System.out.println("You ate the " + itemName + ". Your carrying capacity increased!");
        System.out.println("Max weight is now " + player.getMaxWeight() + ".");
    }

    /**
     * 执行dance指令，打印一段跳舞的 ASCII 图案。
     */
    public void dance()
    {
        System.out.println("  \\o/   ~ dance ~");
        System.out.println("   |");
        System.out.println("  / \\");
    }

    /**
     * 执行whereami指令，显示当前所在房间。
     */
    public void whereAmI()
    {
        System.out.println("You are " + currentRoom.getShortDescription() + ".");
    }

    /**
     * 执行talk指令，和当前房间的 NPC 对话。
     */
    public void talk()
    {
        NPC npc = currentRoom.getNPC();
        if(npc == null) {
            System.out.println("There is nobody here to talk to.");
            return;
        }
        System.out.println(npc.getName() + ": \"" + npc.getMessage() + "\"");
    }

    /**
     * 执行save指令，将当前游戏状态序列化保存到文件。
     */
    public void saveGame()
    {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            GameState state = new GameState(currentRoom, previousRoom, player, gameWon, score, steps);
            oos.writeObject(state);
            System.out.println("Game saved to " + SAVE_FILE + ".");
        }
        catch (IOException e) {
            System.out.println("Failed to save game: " + e.getMessage());
        }
    }

    /**
     * 执行load指令，从文件反序列化恢复游戏状态。
     */
    public void loadGame()
    {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SAVE_FILE))) {
            GameState state = (GameState) ois.readObject();
            currentRoom = state.getCurrentRoom();
            previousRoom = state.getPreviousRoom();
            player = state.getPlayer();
            gameWon = state.isGameWon();
            score = state.getScore();
            steps = state.getSteps();
            System.out.println("Game loaded from " + SAVE_FILE + ".");
            System.out.println(currentRoom.getLongDescription());
        }
        catch (IOException | ClassNotFoundException e) {
            System.out.println("No saved game found or failed to load: " + e.getMessage());
        }
    }

    /**
     * 执行goal指令，显示任务目标和当前进度。
     */
    public void showGoal()
    {
        System.out.println("Your quest: map -> library -> basement -> office");
        int count = 0;
        for(String target : TARGET_ITEMS) {
            boolean has = player.getItem(target) != null;
            System.out.println("  " + target + ": " + (has ? "collected" : "not found"));
            if(has) {
                count++;
            }
        }
        System.out.println("Progress: " + count + "/" + TARGET_ITEMS.length);
        System.out.println("Score: " + score + " points, " + steps + " steps.");
        if(gameWon) {
            System.out.println("Quest complete! You are a true explorer.");
        }
        else if(player.getItem("map") == null) {
            System.out.println("Next: find the map outside the main entrance.");
        }
        else if(player.getItem("book") == null) {
            System.out.println("Next: the map guides you into the library. Find the book there.");
        }
        else if(player.getItem("key") == null) {
            System.out.println("Next: the book reveals the basement entrance. Find the key down there.");
        }
        else {
            System.out.println("Next: go to the admin office with the key.");
        }
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出.
     * @param command 玩家输入的 quit 命令
     */
    public void quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
        }
        else {
            wantToQuit = true;
        }
    }

    /**
     * 获取当前房间，供单元测试使用。
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 获取玩家对象，供单元测试使用。
     * @return 玩家对象
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * 获取当前分数，供单元测试使用。
     * @return 分数
     */
    public int getScore()
    {
        return score;
    }

    /**
     * 获取已走步数，供单元测试使用。
     * @return 步数
     */
    public int getSteps()
    {
        return steps;
    }

    /**
     * 关闭随机事件，供单元测试使用，避免测试结果受随机性影响。
     */
    public void disableEvents()
    {
        eventsEnabled = false;
    }
}
