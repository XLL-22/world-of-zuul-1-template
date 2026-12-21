package cn.edu.whut.sept.zuul;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * World of Zuul 的 Swing 图形界面入口。
 * 游戏命令仍然交给 Game 和命令对象处理，界面只负责显示输出和提交输入。
 *
 * @author XLL-22
 * @version 1.0
 */
public class SwingGui
{
    private static final String[] DIRECTIONS = {"north", "south", "east", "west", "up", "down"};
    private static final String[] SLOT_VALUES = {"1", "2", "3"};

    private final Game game;
    private final MapPanel mapPanel;
    private final JTextArea outputArea;
    private final JTextField inputField;
    private final JButton sendButton;
    private final JComboBox<String> slotBox;
    private final JButton saveButton;
    private final JButton loadButton;
    private final JButton savesButton;
    private final JButton fightButton;
    private final JButton runButton;
    private final JButton lookButton;
    private final JButton backButton;
    private final JButton goalButton;
    private final JButton helpButton;
    private final JButton[] directionButtons;
    private final DefaultListModel<String> infoModel;
    private final PrintStream originalOut;

    /**
     * 启动图形界面。
     * @param args 命令行参数，图形界面不使用
     */
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(SwingGui::new);
    }

    /**
     * 构造窗口，把 Game 的输出接到文本区，并初始化方向按钮和侧栏。
     */
    public SwingGui()
    {
        game = new Game();
        originalOut = System.out;

        mapPanel = new MapPanel();

        outputArea = new JTextArea(14, 58);
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);

        System.setOut(new PrintStream(new TextAreaOutputStream(outputArea), true, StandardCharsets.UTF_8));

        inputField = new JTextField();
        sendButton = new JButton("Send");
        slotBox = new JComboBox<>(SLOT_VALUES);
        saveButton = new JButton("Save");
        loadButton = new JButton("Load");
        savesButton = new JButton("Saves");
        fightButton = new JButton("Fight");
        runButton = new JButton("Run");
        lookButton = new JButton("Look");
        backButton = new JButton("Back");
        goalButton = new JButton("Goal");
        helpButton = new JButton("Help");
        directionButtons = new JButton[DIRECTIONS.length];
        infoModel = new DefaultListModel<>();

        JFrame frame = new JFrame("World of Zuul - GUI");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout());
        JSplitPane centerSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                                                mapPanel, new JScrollPane(outputArea));
        centerSplit.setResizeWeight(0.45);
        centerSplit.setDividerLocation(380);
        mainPanel.add(centerSplit, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        JPanel commandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        commandPanel.add(lookButton);
        commandPanel.add(backButton);
        commandPanel.add(goalButton);
        commandPanel.add(helpButton);

        JPanel savePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        savePanel.add(slotBox);
        savePanel.add(saveButton);
        savePanel.add(loadButton);
        savePanel.add(savesButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(inputPanel, BorderLayout.NORTH);
        bottomPanel.add(commandPanel, BorderLayout.CENTER);
        bottomPanel.add(savePanel, BorderLayout.SOUTH);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        frame.add(mainPanel, BorderLayout.CENTER);

        JPanel sidePanel = new JPanel(new BorderLayout());
        JList<String> infoList = new JList<>(infoModel);
        sidePanel.add(new JScrollPane(infoList), BorderLayout.CENTER);

        JPanel directionPanel = new JPanel(new GridLayout(3, 2));
        for(int i = 0; i < DIRECTIONS.length; i++) {
            final String direction = DIRECTIONS[i];
            JButton button = new JButton(direction);
            button.addActionListener(e -> execute("go " + direction));
            directionButtons[i] = button;
            directionPanel.add(button);
        }

        JPanel combatPanel = new JPanel(new GridLayout(1, 2));
        combatPanel.add(fightButton);
        combatPanel.add(runButton);

        JPanel sideBottomPanel = new JPanel(new BorderLayout());
        sideBottomPanel.add(directionPanel, BorderLayout.NORTH);
        sideBottomPanel.add(combatPanel, BorderLayout.SOUTH);
        sidePanel.add(sideBottomPanel, BorderLayout.SOUTH);
        frame.add(sidePanel, BorderLayout.EAST);

        inputField.addActionListener(e -> execute(inputField.getText()));
        sendButton.addActionListener(e -> execute(inputField.getText()));
        saveButton.addActionListener(e -> execute("save " + slotBox.getSelectedItem()));
        loadButton.addActionListener(e -> execute("load " + slotBox.getSelectedItem()));
        savesButton.addActionListener(e -> execute("saves"));
        fightButton.addActionListener(e -> execute("fight"));
        runButton.addActionListener(e -> execute("run"));
        lookButton.addActionListener(e -> execute("look"));
        backButton.addActionListener(e -> execute("back"));
        goalButton.addActionListener(e -> execute("goal"));
        helpButton.addActionListener(e -> execute("help"));

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e)
            {
                System.setOut(originalOut);
            }
        });

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        System.out.println("Welcome to the World of Zuul (GUI)!");
        System.out.println("Type 'help' if you need help.");
        System.out.println(game.getCurrentRoom().getLongDescription());
        updateSidePanel();
    }

    /**
     * 提交一条命令并刷新侧栏。
     * @param commandLine 用户输入的一行命令
     */
    private void execute(String commandLine)
    {
        if(commandLine == null || commandLine.trim().isEmpty()) {
            return;
        }

        if(game.isWantToQuit()) {
            System.out.println("Game already ended. Close the window to exit.");
            return;
        }

        game.executeCommand(commandLine);
        inputField.setText("");
        updateSidePanel();

        if(game.isWantToQuit()) {
            System.out.println("Thank you for playing.  Good bye.");
            inputField.setEnabled(false);
            sendButton.setEnabled(false);
            slotBox.setEnabled(false);
            saveButton.setEnabled(false);
            loadButton.setEnabled(false);
            savesButton.setEnabled(false);
            fightButton.setEnabled(false);
            runButton.setEnabled(false);
            lookButton.setEnabled(false);
            backButton.setEnabled(false);
            goalButton.setEnabled(false);
            helpButton.setEnabled(false);
            for(JButton button : directionButtons) {
                button.setEnabled(false);
            }
        }
    }

    /**
     * 用当前游戏状态刷新方向按钮和物品列表。
     */
    private void updateSidePanel()
    {
        infoModel.clear();

        Room room = game.getCurrentRoom();
        Player player = game.getPlayer();

        mapPanel.setCurrentRoom(room);

        infoModel.addElement("Room: " + room.getShortDescription());
        infoModel.addElement("Health: " + player.getHealth() + "/" + player.getMaxHealth());
        infoModel.addElement("Score: " + game.getScore() + ", steps: " + game.getSteps());

        Monster monster = room.getMonster();
        boolean monsterAlive = monster != null && monster.isAlive();
        if(monsterAlive) {
            infoModel.addElement("Monster: " + monster.getLongDescription());
        }
        fightButton.setEnabled(monsterAlive);
        runButton.setEnabled(monsterAlive);

        ArrayList<String> exits = room.getExitDirections();
        for(int i = 0; i < DIRECTIONS.length; i++) {
            directionButtons[i].setEnabled(exits.contains(DIRECTIONS[i]));
        }

        infoModel.addElement("Exits:");
        if(exits.isEmpty()) {
            infoModel.addElement("  none");
        }
        else {
            for(String direction : exits) {
                infoModel.addElement("  " + direction);
            }
        }

        infoModel.addElement("Room items:");
        ArrayList<String> roomItems = room.getItemNames();
        if(roomItems.isEmpty()) {
            infoModel.addElement("  none");
        }
        else {
            for(String name : roomItems) {
                infoModel.addElement("  " + name + " - " + room.getItem(name).getLongDescription());
            }
        }

        infoModel.addElement("Carrying:");
        ArrayList<String> carriedItems = player.getItemNames();
        if(carriedItems.isEmpty()) {
            infoModel.addElement("  none");
        }
        else {
            for(String name : carriedItems) {
                infoModel.addElement("  " + name + " - " + player.getItem(name).getLongDescription());
            }
        }

        infoModel.addElement("Save slots:");
        for(String slot : SLOT_VALUES) {
            String status = game.hasSaveInSlot(slot) ? "saved" : "empty";
            infoModel.addElement("  slot " + slot + ": " + status);
        }
    }

    /**
     * 把 System.out 的文字追加到 JTextArea。
     */
    private static class TextAreaOutputStream extends OutputStream
    {
        private final JTextArea area;

        TextAreaOutputStream(JTextArea area)
        {
            this.area = area;
        }

        @Override
        public void write(int b)
        {
            append(String.valueOf((char) b));
        }

        @Override
        public void write(byte[] data, int offset, int length)
        {
            append(new String(data, offset, length, StandardCharsets.UTF_8));
        }

        private void append(String text)
        {
            SwingUtilities.invokeLater(() -> {
                area.append(text);
                area.setCaretPosition(area.getDocument().getLength());
            });
        }
    }
}
