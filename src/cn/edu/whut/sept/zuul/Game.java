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
import java.util.logging.Logger;
import java.util.logging.LogManager;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class Game
{
    private static final Logger LOGGER = Logger.getLogger(Game.class.getName());

    static {
        try (FileInputStream config = new FileInputStream("logging.properties")) {
            LogManager.getLogManager().readConfiguration(config);
        }
        catch (Exception e) {
            System.err.println("Warning: could not load logging.properties");
        }
    }

    private static final String DEFAULT_SAVE_SLOT = "1";
    private static final String SAVE_FILE_PREFIX = "gamestate";
    private static final String SAVE_FILE_SUFFIX = ".ser";
    private static final String[] SAVE_SLOTS = {"1", "2", "3"};
    private static final String[] TARGET_ITEMS = {"map", "book", "key"};
    private static final int PLAYER_DAMAGE = 4;

    private Parser parser;
    private Room currentRoom;
    private Room startRoom;
    private Room previousRoom;
    private ArrayList<Room> roomHistory;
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
        roomHistory = new ArrayList<>();
        wantToQuit = false;
        gameWon = false;
        score = 0;
        steps = 0;
        eventsEnabled = true;
    }

    /**
     * 从配置文件加载房间、出口、物品和 NPC，构建游戏世界。
     */
    private void createRooms()
    {
        try {
            currentRoom = GameConfigLoader.load();
            LOGGER.info("Game world loaded from gameconfig.properties.");
        }
        catch (RuntimeException e) {
            LOGGER.severe("Failed to load game config: " + e.getMessage());
            throw e;
        }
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
        commands.put("saves", new SavesCommand());
        commands.put("goal", new GoalCommand());
        commands.put("eat", new EatCommand());
        commands.put("dance", new DanceCommand());
        commands.put("sing", new SingCommand());
        commands.put("whereami", new WhereamiCommand());
        commands.put("talk", new TalkCommand());
        commands.put("fight", new FightCommand());
        commands.put("run", new RunCommand());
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

    /**
     * 执行一行文字命令，供图形界面调用。
     * 控制台仍然走 play() 里的 Scanner，这里只是换一个入口，命令处理逻辑不变。
     * @param inputLine 用户输入的一行命令
     */
    public void executeCommand(String inputLine)
    {
        System.out.println("> " + inputLine);
        processCommand(parser.parseLine(inputLine));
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
        System.out.println("Save and load support three slots: save 1, save 2, save 3. Use saves to list them.");
        System.out.println("When a monster appears, use fight or run.");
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

        Monster blockingMonster = currentRoom.getMonster();
        if(blockingMonster != null && blockingMonster.isAlive()) {
            System.out.println("The " + blockingMonster.getName() + " is blocking you. Use fight or run.");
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
            roomHistory.add(currentRoom);
            previousRoom = currentRoom;
            currentRoom = nextRoom;
            player.setCurrentRoom(currentRoom);
            steps++;
            System.out.println(currentRoom.getLongDescription());
            checkMonsterEncounter();

            Monster monster = currentRoom.getMonster();
            if(monster == null || !monster.isAlive()) {
                maybeTriggerEvent();
            }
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
        roomHistory.clear();
        previousRoom = null;
        player.setCurrentRoom(currentRoom);
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行back指令，沿走过的路线连续回退。
     */
    public void goBack()
    {
        Monster blockingMonster = currentRoom.getMonster();
        if(blockingMonster != null && blockingMonster.isAlive()) {
            System.out.println("The " + blockingMonster.getName() + " is blocking you. Use fight or run.");
            return;
        }

        if(roomHistory.isEmpty()) {
            System.out.println("You cannot go back. You are at the starting point.");
            return;
        }
        currentRoom = roomHistory.remove(roomHistory.size() - 1);
        previousRoom = roomHistory.isEmpty() ? null : roomHistory.get(roomHistory.size() - 1);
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
        LOGGER.info("Quest completed! Final score=" + score + ", steps=" + steps);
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
     * 进入有怪物的房间时给出战斗提示。
     */
    private void checkMonsterEncounter()
    {
        Monster monster = currentRoom.getMonster();
        if(monster != null && monster.isAlive()) {
            System.out.println("A " + monster.getName() + " blocks the way! Type 'fight' or 'run'.");
            LOGGER.info("Monster encountered: " + monster.getName());
        }
    }

    /**
     * 执行fight指令，攻击当前房间里的怪物。
     * 玩家先出手，怪物没死才会反击；玩家被打倒时回到起点并恢复生命值。
     */
    public void fight()
    {
        Monster monster = currentRoom.getMonster();
        if(monster == null || !monster.isAlive()) {
            System.out.println("There is nothing to fight here.");
            return;
        }

        System.out.println("You hit the " + monster.getName() + " for " + PLAYER_DAMAGE + " damage.");
        monster.takeDamage(PLAYER_DAMAGE);

        if(!monster.isAlive()) {
            int reward = monster.getReward();
            currentRoom.removeMonster();
            score += reward;
            LOGGER.info("Monster defeated: " + monster.getName() + ", reward=" + reward);
            System.out.println("The " + monster.getName() + " is defeated! (+" + reward + " points)");
            return;
        }

        int damage = monster.getDamage();
        player.takeDamage(damage);
        System.out.println("The " + monster.getName() + " hits you for " + damage + " damage.");
        System.out.println("Health: " + player.getHealth() + "/" + player.getMaxHealth());

        if(!player.isAlive()) {
            LOGGER.warning("Player defeated by " + monster.getName() + ". Returned to start.");
            System.out.println("You are knocked out by the " + monster.getName() + ".");
            currentRoom = startRoom;
            roomHistory.clear();
            previousRoom = null;
            player.setCurrentRoom(currentRoom);
            player.resetHealth();
            System.out.println("You wake up at the entrance. Health restored to " + player.getHealth() + ".");
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 执行run指令，从怪物身边逃回上一个房间。
     */
    public void run()
    {
        Monster monster = currentRoom.getMonster();
        if(monster == null || !monster.isAlive()) {
            System.out.println("There is nothing to run from.");
            return;
        }

        Room target = roomHistory.isEmpty() ? startRoom : roomHistory.remove(roomHistory.size() - 1);
        currentRoom = target;
        previousRoom = roomHistory.isEmpty() ? null : roomHistory.get(roomHistory.size() - 1);
        player.setCurrentRoom(currentRoom);
        LOGGER.info("Player ran away from " + monster.getName() + ".");
        System.out.println("You run away from the " + monster.getName() + ".");
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 根据槽位编号得到存档文件名，只接受 1、2、3。
     * @param slot 槽位编号
     * @return 对应的存档文件名，槽位不合法时返回 null
     */
    private static String getSaveFileName(String slot)
    {
        for(String validSlot : SAVE_SLOTS) {
            if(validSlot.equals(slot)) {
                return SAVE_FILE_PREFIX + slot + SAVE_FILE_SUFFIX;
            }
        }
        return null;
    }

    /**
     * 判断某个槽位是否已有存档。
     * @param slot 槽位编号
     * @return 有存档返回 true，槽位不合法或没有存档返回 false
     */
    public boolean hasSaveInSlot(String slot)
    {
        String fileName = getSaveFileName(slot);
        return fileName != null && new File(fileName).exists();
    }

    /**
     * 列出三个存档槽位的使用情况。
     */
    public void listSaveSlots()
    {
        System.out.println("Save slots:");
        for(String slot : SAVE_SLOTS) {
            String fileName = getSaveFileName(slot);
            String status = hasSaveInSlot(slot) ? "saved" : "empty";
            System.out.println("  slot " + slot + ": " + fileName + " - " + status);
        }
    }

    /**
     * 保存到默认槽位 1，保留旧的无参数调用方式。
     */
    public void saveGame()
    {
        saveGame(new Command("save", DEFAULT_SAVE_SLOT));
    }

    /**
     * 执行save指令，把当前状态保存到指定槽位。不带参数时使用槽位 1。
     * @param command 玩家输入的 save 命令，第二个单词是槽位编号
     */
    public void saveGame(Command command)
    {
        String slot = command != null && command.hasSecondWord()
                    ? command.getSecondWord().trim() : DEFAULT_SAVE_SLOT;
        String fileName = getSaveFileName(slot);
        if(fileName == null) {
            LOGGER.warning("Invalid save slot: " + slot);
            System.out.println("Use save 1, save 2 or save 3.");
            return;
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            GameState state = new GameState(currentRoom, previousRoom, roomHistory, player, gameWon, score, steps);
            oos.writeObject(state);
            LOGGER.info("Game saved to slot " + slot + ". Room=" + currentRoom.getShortDescription()
                        + ", score=" + score + ", steps=" + steps);
            System.out.println("Game saved to slot " + slot + " (" + fileName + ").");
        }
        catch (IOException e) {
            LOGGER.warning("Failed to save game to slot " + slot + ": " + e.getMessage());
            System.out.println("Failed to save game: " + e.getMessage());
        }
    }

    /**
     * 从默认槽位 1 读档，保留旧的无参数调用方式。
     */
    public void loadGame()
    {
        loadGame(new Command("load", DEFAULT_SAVE_SLOT));
    }

    /**
     * 执行load指令，从指定槽位恢复状态。不带参数时使用槽位 1。
     * @param command 玩家输入的 load 命令，第二个单词是槽位编号
     */
    public void loadGame(Command command)
    {
        String slot = command != null && command.hasSecondWord()
                    ? command.getSecondWord().trim() : DEFAULT_SAVE_SLOT;
        String fileName = getSaveFileName(slot);
        if(fileName == null) {
            LOGGER.warning("Invalid load slot: " + slot);
            System.out.println("Use load 1, load 2 or load 3.");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            GameState state = (GameState) ois.readObject();
            currentRoom = state.getCurrentRoom();
            player = state.getPlayer();
            player.setCurrentRoom(currentRoom);
            previousRoom = state.getPreviousRoom();
            roomHistory = state.getRoomHistory();
            if(roomHistory == null) {
                roomHistory = new ArrayList<>();
                if(previousRoom != null) {
                    roomHistory.add(previousRoom);
                }
            }
            if(roomHistory.isEmpty()) {
                previousRoom = null;
            }
            else {
                previousRoom = roomHistory.get(roomHistory.size() - 1);
            }
            gameWon = state.isGameWon();
            score = state.getScore();
            steps = state.getSteps();
            LOGGER.info("Game loaded from slot " + slot + ". Room=" + currentRoom.getShortDescription()
                        + ", score=" + score + ", steps=" + steps);
            System.out.println("Game loaded from slot " + slot + " (" + fileName + ").");
            System.out.println(currentRoom.getLongDescription());
        }
        catch (IOException | ClassNotFoundException e) {
            LOGGER.warning("Failed to load game from slot " + slot + ": " + e.getMessage());
            System.out.println("No saved game in slot " + slot + " or failed to load: " + e.getMessage());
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
     * 判断玩家是否已经输入 quit，供图形界面禁用输入框使用。
     * @return 已退出返回 true
     */
    public boolean isWantToQuit()
    {
        return wantToQuit;
    }

    /**
     * 关闭随机事件，供单元测试使用，避免测试结果受随机性影响。
     */
    public void disableEvents()
    {
        eventsEnabled = false;
    }
}
