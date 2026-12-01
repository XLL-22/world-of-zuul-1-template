# 软件工程实践一 报告

## 一、样例工程代码结构分析

### 1.1 工程概述

这个样例工程是一个基于 Java 的文本冒险游戏 World of Zuul。玩家在几个房间组成的地图上移动，用英文命令 go、help、quit 来控制游戏。程序一共 6 个 Java 类，都放在 `cn.edu.whut.sept.zuul` 包下面。

### 1.2 UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }
    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play() void
        -createRooms() void
        -printWelcome() void
        -processCommand(Command) boolean
        -printHelp() void
        -goRoom(Command) void
        -quit(Command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands() void
    }
    class CommandWords {
        -String[] validCommands
        +CommandWords()
        +isCommand(String) boolean
        +showAll() boolean
    }
    class Command {
        -String commandWord
        -String secondWord
        +Command(String first, String second)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        -String description
        -HashMap~String, Room~ exits
        +Room(String description)
        +setExit(String direction, Room neighbor) void
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String direction) Room
    }

    Main --> Game : 创建并启动
    Game --> Parser : 使用
    Game --> Room : 管理当前房间
    Parser --> CommandWords : 使用
    Parser ..> Command : 创建
```

### 1.3 各类的职责

- Main：程序入口。只做一件事，创建 Game 对象然后调用 play 方法。
- Game：游戏主控。它创建所有房间并连成迷宫，持有当前房间和解析器，用主循环不断读命令、执行命令，直到玩家输入 quit。
- Parser：命令解析器。从控制台读一行输入，拆出命令字和第二个单词，再拿命令字去 CommandWords 里核对，合法就生成 Command 对象返回。
- CommandWords：保存所有合法命令字（目前只有 go、quit、help），提供查询和显示全部命令的功能。
- Command：一条命令的封装，记录命令字和参数，提供判断方法让 Game 知道命令是否合法、有没有第二单词。
- Room：房间。用 HashMap 存方向到相邻房间的映射，提供获取房间描述和出口信息的方法。

### 1.4 类之间的关系

整个程序的调用链很清晰：Main 启动 Game，Game 依赖 Parser 解析输入，Parser 依赖 CommandWords 核对命令字并创建 Command，Game 拿到 Command 后操作 Room。Game 和 Parser 是组合关系（Game 创建并持有 Parser），Parser 和 CommandWords 也是组合关系。Room 通过 HashMap 持有其他 Room 的引用，形成图状结构。

### 1.5 代码结构上的一点观察

Room 类已经用 HashMap 管理出口，说明模板本身做过一轮重构——早期版本是用 northExit、eastExit 等独立字段，加新方向就得改代码。现在的设计加方向只要在 createRooms 里调用 setExit 就行，不用动 Room 类。这一点值得在后面改进时保留。
