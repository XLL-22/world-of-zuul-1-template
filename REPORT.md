# 软件工程实践一 报告

## 一、样例工程的结构

刚把工程 clone 下来的时候，里面就 6 个 Java 类，全在 `cn.edu.whut.sept.zuul` 包底下。跑起来是个文本冒险游戏，玩家在几个房间之间走，命令只有 go、quit、help 三个，挺简陋的。

先说清楚几个类的分工。Main 是入口，就干一件事，new 一个 Game 然后调 play()。Game 是主控，创建房间、连出口、读命令、执行命令都归它管。Parser 负责解析输入，读一行字拆成命令字和参数，拿命令字去 CommandWords 里核对，合法才生成 Command。Room 是房间，出口用 HashMap 存，方向字符串映射到相邻房间。Command 就是一条命令的封装，存命令字和第二个单词。

它们的关系大概是这样：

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
        -processCommand(Command) boolean
        -goRoom(Command) void
    }
    class Parser {
        -CommandWords commands
        +getCommand() Command
        +showCommands() void
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(String) boolean
        +showAll() void
    }
    class Command {
        -String commandWord
        -String secondWord
        +isUnknown() boolean
    }
    class Room {
        -String description
        -HashMap~String, Room~ exits
        +setExit(String, Room) void
        +getLongDescription() String
        +getExit(String) Room
    }
    Main --> Game
    Game --> Parser
    Game --> Room
    Parser --> CommandWords
    Parser ..> Command
```

这里有个细节值得提一下。Room 已经用 HashMap 管出口了，不是教材里最早那种 northExit、eastExit 四个独立字段的写法。也就是说模板本身已经改过一轮，加新方向只要调 setExit 就行。这个设计我觉得没问题，后面就留着没动。

## 二、加注释

Game 类本来就有 Javadoc，类说明、作者版本、方法上的 @param @return 都挺全。README 里说"可参考 Game 类的标注样例"，意思就是照着这个补其他的。我给 Main、Room、Parser、Command、CommandWords 五个类都补了：类上面一段说明，方法上面写参数和返回值。后来新加的类也按这个格式写。

只加注释，没碰逻辑。加完编译跑了一遍，help、go east、quit 都正常，才提交。

## 三、processCommand 那个问题

README 专门点名了 processCommand。原来的写法是一串 if-else：

```java
if (commandWord.equals("help")) { printHelp(); }
else if (commandWord.equals("go")) { goRoom(command); }
else if (commandWord.equals("quit")) { wantToQuit = quit(command); }
```

现在只有三个命令还不觉得怎样，但后面我要加 look、back、items、take、drop、save、load、goal 八个，每加一个就得回来塞一个 else if，方法越写越长。而且加新功能得改老代码，这点很别扭。

我改成命令模式。写了个 GameCommand 接口，里面一个 execute 方法，每个命令做一个类去实现它。Game 里放个 HashMap 做映射：

```java
commands.put("help", new HelpCommand());
commands.put("go", new GoCommand());
// ...
```

processCommand 就剩查表和调用：

```java
GameCommand cmd = commands.get(commandWord);
if (cmd != null) {
    cmd.execute(this, command);
}
```

这样加新命令只要写个新类、注册一行。后面连着加八个命令的时候确实省事，没再动过 processCommand。原来的 printHelp、goRoom、quit 改成 public 了，不然命令类调不到。

改完跑了一遍，输出和改之前一模一样。这个重构没改变程序行为，只是里面干净了。

## 四、三项功能扩充

**物品和 look。** 新建 Item 类，三个属性：名字、描述、重量。Room 里加了个 HashMap 存物品，加了 addItem、getItem、removeItem。getLongDescription 现在会把房间里的东西也列出来。look 命令就是再打一遍当前房间的完整描述。我在五个房间各放了一件东西，测试的时候好歹有点东西可看。

**Player 和 items/take/drop。** Player 存姓名、当前房间、携带的物品、负重上限 20。捡东西前先算总重，超了就不让捡。items 把房间里的和身上的一起打出来，带重量。take 和 drop 就是两个方向搬东西。

这批改的时候出过一次岔子。我把 Game 里的 currentRoom 字段误删了，但十几个地方还在用，编译直接报了 12 个"找不到符号"。一看错误信息就知道是字段少了，补回去就好了。也算个教训，改字段声明的时候得看清楚。

**back。** 最早加了个 previousRoom，走之前把老房间存下来，back 就回去，回完清空，所以只能退一步。后来 README 里提到的高级 back 也补上了：Game 里改用 ArrayList 当栈，每次成功移动把离开的房间压进去，back 就从栈顶弹出，重复输入可以沿着走过的路线一路退回起点。run 也跟着从栈里退一步，战斗失败或传送回起点时把历史清空。存档的 GameState 里加了 roomHistory，读档后还能继续 back；旧存档没有这个字段时会退回原来的单步记录。

## 五、自己加的几项

课程说明写的是"包括但不限于"，README 也说可以自己设计功能，所以后面又加了几项。

**存档读档和槽位。** 用 Java 的序列化做的。Item、Room、Player 都 implements Serializable，另建了个 GameState 把当前房间、上个房间、玩家、是否通关打包。后来按 IDEA.md 里的想法改成三个槽位：save 后面跟 1、2、3，分别写 gamestate1.ser、gamestate2.ser、gamestate3.ser；load 后面跟同样的数字读对应文件。不带参数时还是用槽位 1，算是兼容最早的写法。槽位写错会提示 "Use save 1, save 2 or save 3."，不会生成乱七八糟的文件。这些 .ser 文件都加进 .gitignore 了，不会传上去。后来又加了 saves 命令，用 File.exists() 判断每个槽位有没有存档，输出 saved 或 empty，省得每次去文件夹里找。测试里分别存了起点和教室两个状态，再 load 回来，房间和步数都对，三个槽位不会互相覆盖。

**任务目标。** 给游戏加了个通关条件，集齐 map、book、key 三件就算赢。take 完检查一遍，齐了就打一段恭喜的话。goal 命令能看到每件的状态和进度。通关标志也存进档了，读档不会丢。试的时候按顺序把三件捡齐，提示正常弹出来，goal 显示 3/3。

**简单战斗。** 新增 Monster 类，怪物属性和房间一起放在配置文件里，格式是名字、生命值、伤害、奖励分。Room 里加了一个 monster 字段，getLongDescription 会把还活着的怪物显示出来。Player 加了 health 和 maxHealth，初始都是 20，受击后生命值不会小于 0。花园里放了一只 GuardDog，进去以后会提示 fight 或 run。怪物没解决前，go 和 back 都会被拦住，只能打或者跑。战斗逻辑写在 Game 里：玩家每次固定打 4 点，怪物没死才反击；打死怪物就移除它并加奖励分；玩家被打倒就回起点，生命值恢复满。new 了两个命令类 FightCommand 和 RunCommand，还是走原来的命令表，没有往 processCommand 里塞 if。

**Swing 图形界面。** 新增 SwingGui 作为第二个入口，原来的 Main 不动，命令行还能照常用。窗口分三块：大文本区显示游戏输出，下面输入框提交命令，右侧是状态栏和方向按钮。方向按钮按当前房间的出口自动开关，状态栏显示房间、生命值、分数、步数、怪物和物品。后来又在输入框下面加了槽位选择框和 Save、Load、Saves 三个按钮，侧栏也显示三个槽位状态。方向按钮下面还加了 Fight 和 Run，只有当前房间有怪物时才亮起来。输入框和存档按钮之间又补了 Look、Back、Goal、Help 四个常用按钮。按钮没有另写逻辑，还是调用 Game.executeCommand("save 1")、Game.executeCommand("fight") 这类命令。为了不在 Game 里重写一套命令逻辑，只把 Parser 拆出 parseLine(String)，再让 Game 加了 executeCommand(String)；GUI 把输入框里的文字交给这个方法，剩下的还是走原来那张命令表。输出接到文本区是临时替换 System.out，关窗口时再换回来。后来又加了 MapPanel，用 Java2D 把地图真正画出来。最早是一张平面图，房间是圆角方块；后来改成了 2.5D 等距视角，房间变成带侧墙的菱形地板，按配置坐标投影到屏幕上，再按 y 坐标从远到近画，侧墙就不会盖住前面的房间。出口还是连线，当前房间用黄色高亮，上面站一个蓝色小人，红点是怪物，蓝点是物品，L 是需要钥匙或书才能进的房间。房间坐标放在配置文件的 .pos 项里，所以调地图布局不用改 Java 代码。

## 六、测试

README 要求写单元测试。项目里没有 Maven 也没有 Gradle，我没去搭那套东西，直接下了个 junit-platform-console-standalone 的 jar，写个 run-tests.bat 一键编译运行，这样简单点。

一开始写了四个测试类，一共 11 个方法。Item 测属性和描述。Room 测出口、物品增删。Player 测捡东西、重量、超重、换房间。CommandWords 测合法和非法的命令字。后来 GameTest 又补了移动、物品加分、进入条件、计步、存档槽位读写和非法槽位校验；战斗补了 MonsterTest，RoomTest 和 PlayerTest 加了怪物显示、受伤恢复的用例；做图形界面时又补了 ParserTest，测 parseLine 的两词、单词和未知命令。高级 back 加了连续回退和读档恢复历史的用例；saves 加了槽位状态判断，CommandWordsTest 也补了 saves 的合法命令检查。现在一共 37 个方法。run-tests.bat 接了 JaCoCo，跑完会生成 coverage-report/index.html。行覆盖率大概 44.4%，SwingGui 和 MapPanel 没有放进 JUnit 跑，Game 里也还有不少交互分支没测。地图改成 2.5D 之后多了一批绘图方法，这些都没被测试覆盖，覆盖率比之前低了一点。

[run-tests.bat](run-tests.bat) 在根目录，双击就能跑。

## 七、回头看

做完整个流程，印象最深的其实不是加了哪些功能，是重构那一步带来的好处。当时花时间把 if-else 改成命令模式，后面每加一个命令都特别顺，写个类注册一行就完事。要是当时没改，后面八个命令塞进去，processCommand 会难看得没法看。

测试也有用。改 Player 超重逻辑的时候，跑一遍测试就知道有没有把之前的东西弄坏，比手动一遍遍试游戏快多了。

中间卡了两个地方，一个是前面说的误删字段，另一个是 push 的时候 Git 弹出登录框，输账号密码一直不认，后来查了才知道 GitHub 早就不用密码了，得生成 Personal Access Token 当密码用。生成 Token 那步还要再输一次账号密码验证，搞了会儿才弄明白。
