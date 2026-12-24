# 软件工程实践（一）报告

## 1  任务概述

这次实践的任务对象是课程给的样例工程 world-of-zuul，一个很简单的文本冒险游戏。刚 clone 下来的时候只有 6 个 Java 类，全在 `cn.edu.whut.sept.zuul` 包底下，跑起来只能在几个房间之间走来走去，命令只有 go、quit、help 三个。

任务本身分成四块：读代码并标注、改进一处设计、扩充若干功能、写单元测试，另外全程用 Git 维护版本，最后交一份报告。课程希望借这个过程把几件事串起来：看懂别人写的代码、明白代码改动会给质量带来什么影响、学会用 Javadoc 做注释、用 Git 管住自己的版本，以及用 Markdown 把东西写清楚。

我按这个顺序往下做，先标注再重构，然后一项一项加功能，每改完一轮就跑测试、提交，最后把图形界面和地图补上。下面按模板的几节把过程记下来。

## 2  任务分析

### 2.1  样例工程的结构

先把原始代码理了一遍。Main 是入口，只干一件事，new 一个 Game 再调 play()。Game 是主控，建房间、连出口、读命令、执行命令都归它管。Parser 负责把输入的一行字拆成命令字和参数，拿命令字去 CommandWords 里核对，合法才生成 Command。Room 存房间描述和出口，出口用 HashMap 按方向字符串映射到相邻房间。Command 就是一条命令的封装，存命令字和第二个单词。

几个类的关系大致是：Main 指向 Game，Game 分别依赖 Parser 和 Room，Parser 依赖 CommandWords 并生成 Command。这里有个细节，Room 已经用 HashMap 管出口了，不是教材最早那种 northExit、eastExit 四个独立字段的写法，说明模板本身已经改过一轮，加新方向只要调 setExit 就行，这个设计我就留着没动。

### 2.2  工作重点与技术方案

重点其实是两块，一块是重构，一块是扩充。

重构针对的是 Game 里的 `processCommand()`。原来是一串 if-else，三个命令还不显眼，但后面要加 look、back、items、take、drop、save、load、goal 这些，每加一个就得回来塞一个分支，方法会越胀越长，而且加新功能要动老代码。我的办法是改成命令模式：写一个 `GameCommand` 接口，里面一个 `execute` 方法，每条命令做一个类去实现它，Game 里放一个 HashMap 把命令字映射到命令对象。这样 `processCommand()` 只剩查表和调用，加新命令只要写一个新类、注册一行。原来的 printHelp、goRoom、quit 改成 public，不然命令类调不到。

扩充分两批。第一批是课程提示里列的三项：物品与 look、Player 与 items/take/drop、高级 back。第二批是我自己加的，包括存档读档、任务目标、战斗、Swing 图形界面和图形地图。

### 2.3  工具与实施方案

环境是 JDK 19，不用 Maven 也不用 Gradle，直接 javac 编译。项目里没有构建工具，我下了个 `junit-platform-console-standalone` 的 jar 放在 `lib` 下，写了个 `run-tests.bat` 一键编译、跑测试、出覆盖率报告，比临时搭一套 Maven 省事。覆盖率用 JaCoCo，命令行版游戏逻辑和图形界面分开，GUI 不进 JUnit。版本管理用 Git，日常在 `dev` 上开发，确认没问题再合到 `master`。游戏世界里房间、出口、物品、NPC、怪物、地图坐标都抽到 `gameconfig.properties`，改内容不用改 Java 代码。

### 2.4  重难点

难点一个是命令模式重构时怎么保证行为不变，另一个是存档要能跨版本兼容。再就是图形界面里把 `System.out` 临时接到文本区、关窗口再换回来，以及地图坐标怎么从配置读出来又能跟着当前房间动。这些都在实施过程中一个个解决了。

## 3  开发计划

整个项目按阶段推进，大致是下面这样：

| 阶段 | 主要工作 | 用到的工具 |
|---|---|---|
| 一 | 读样例工程、画 UML、补 Javadoc 注释 | Markdown、Mermaid、JDK |
| 二 | 把 `processCommand()` 重构成命令模式 | Git 分支、javac |
| 三 | 实现物品、Player、back 三项扩充 | JUnit 5、Git |
| 四 | 加存档、任务目标、战斗、配置驱动 | Java 序列化、properties |
| 五 | 做 Swing 图形界面与 Java2D 图形地图 | Swing、Java2D |
| 六 | 补单元测试、跑覆盖率、整理文档与版本 | JUnit 5、JaCoCo、Git |

管理上没什么复杂流程，就是每做完一块就提交一次，提交信息写清楚改了什么，测试过了再往主线上合。分支只留 `dev` 和 `master` 两条，`dev` 用来改，`master` 保持可运行的状态。文档跟着代码走，README 记怎么运行，REPORT 记怎么做的，IDEA 记还想加什么，NEXT_STEPS 记收尾状态，哪边改了另外几边一起对一遍。

## 4  软件配置计划

编码上统一用 UTF-8，因为源码里有中文注释，编译命令固定带 `-encoding UTF-8`。注释照 Game 类的样例补 Javadoc，类上面写说明和作者版本，方法上面写 `@param`、`@return`，新加的类也按这个格式来。命名沿用 Java 常规，类名首字母大写，方法和字段小写驼峰，常量全大写，命令类统一叫 `XxxCommand`。

编译产物不进仓库，`out`、`test-out` 和 `coverage-report` 都写在忽略规则里，存档生成的 `.ser` 文件和 `game.log` 也一样，仓库里只放源码、测试、配置和文档。

分支管理就是前面说的两条：`dev` 开发，`master` 主线，不删 `dev`。需要更新主线时把 `dev` 合进 `master` 再推送。提交信息用 `feat:`、`docs:` 这类前缀加一句具体说明，让人看历史就知道这次改了哪块，不写空泛的话。

## 5  测试计划

测试用 JUnit 5，靠 `lib` 里的 standalone jar 直接跑，不引入构建工具。`run-tests.bat` 把编译主代码、编译测试、跑测试、生成 JaCoCo 报告串成一条命令，双击就能执行，测试不过就停下来不往后走。

测试覆盖的是能脱离界面单独跑的部分：Parser 的行解析和两词、单词、未知命令；Game 的移动、物品加分、进入条件、计步、存档槽位读写、非法槽位校验、连续 back、读档恢复历史、saves 槽位状态；Item、Room、Player 的属性和增删，Player 的超重与受伤恢复；Monster 的受击与存活；CommandWords 的合法命令检查。SwingGui 和 MapPanel 这类界面代码没有放进 JUnit，一是要起窗口不适合自动化，二是它们主要调已有的命令入口，所以覆盖率被这两个类拉低了一些。

现在一共 37 个测试方法，JaCoCo 行覆盖率约 44.4%。报告生成在 `coverage-report/index.html`，本地查看，不提交到仓库。

## 6  实施情况

### 6.1  代码标注与命令模式重构

先给 Main、Room、Parser、Command、CommandWords 五个类补了 Javadoc，只加注释没动逻辑，编译跑通 help、go east、quit 之后才提交。然后按 2.2 说的把 `processCommand()` 改成命令模式，写接口、拆命令类、在 Game 里建映射表。改完跑了一遍，输出和改之前一致，行为没变，只是结构干净了。后面连着加八个命令的时候确实没再碰过 `processCommand()`。

### 6.2  功能扩充

**物品和 look。** 新建 Item 类，三个属性是名字、描述、重量。Room 里加 HashMap 存物品，补了 addItem、getItem、removeItem，`getLongDescription()` 现在会把房间里的东西一起列出来。look 命令就是再打一遍当前房间的完整描述。

**Player 与 items/take/drop。** Player 存姓名、当前房间、携带物品、负重上限 20。捡东西前先算总重，超了不让捡。items 把房间里的和身上的一起打出来并带重量，take 和 drop 就是两个方向搬东西。

**back。** 最早用一个 previousRoom 存上个房间，只能退一步。后来改成用 ArrayList 当栈，每次成功移动把离开的房间压进去，back 从栈顶弹，重复输入可以沿走过的路线一路退回起点。run 也跟着从栈里退一步，战斗失败或传回起点时清空历史，存档的 GameState 里加了 roomHistory，读档后还能继续 back。

**存档读档与槽位。** 用 Java 序列化实现，Item、Room、Player 都 implements Serializable，另建 GameState 打包当前房间、上个房间、玩家、历史、通关标志和分数步数。`save 1/2/3` 分别写 `gamestate1.ser` 到 `gamestate3.ser`，load 读对应文件，不带参数默认槽位 1，槽位写错会提示重新输入。又加了 `saves` 命令，用 `File.exists()` 判断每个槽位有没有存档，输出 saved 或 empty。

**任务目标。** 集齐 map、book、key 三件算通关，take 完检查一遍，齐了就提示。`goal` 命令能看到每件的状态和 3/3 的进度，通关标志存进档里，读档不会丢。任务还带了先后依赖：先捡 map 才能进图书馆，拿 book 才能进地下室，拿 key 才能进办公室，位置关系写在配置里。

**战斗。** 新增 Monster 类，属性跟房间一起放在配置文件，格式是名字、生命值、伤害、奖励分。Room 加 monster 字段，还活着的怪物会显示在长描述里。Player 加了 health 和 maxHealth，初始 20。花园里放了一只 GuardDog，进去会提示 fight 或 run，怪物没解决前 go 和 back 都被拦住。玩家每次固定打 4 点，怪物没死才反击，打死就移除并加奖励分，玩家被打倒就回起点并回满血。FightCommand 和 RunCommand 同样注册进命令表。

**Swing 图形界面。** 新增 SwingGui 作为第二个入口，命令行版 Main 不动。窗口分三块：大文本区显示输出，下面输入框提交命令，右侧是状态栏和方向按钮。方向按钮按当前房间出口自动开关，状态栏显示房间、生命值、分数、步数、怪物和物品。后来又补了槽位选择框和 Save、Load、Saves 按钮，Fight、Run 按钮，以及 Look、Back、Goal、Help 四个常用按钮。按钮没有另写逻辑，还是调 `Game.executeCommand()`。为了不重写一套命令逻辑，把 Parser 拆出 `parseLine(String)`，Game 加了 `executeCommand(String)`，GUI 把输入框文字交给它，剩下的走原来那张命令表。输出接到文本区是临时替换 `System.out`，关窗口时换回来。

**图形地图。** 加了 MapPanel，用 Java2D 把地图画出来。最早是一张平面图，房间是圆角方块，后来改成 2.5D 等距视角：房间变成带侧墙的菱形地板，按配置坐标投影到屏幕上，再按 y 坐标从远到近画，侧墙就不会盖住前面的房间。出口是连线，当前房间黄色高亮并站一个蓝色小人，红点是怪物，蓝点是物品，L 是需要钥匙或书才能进的房间。房间坐标写在配置文件的 `.pos` 项里，调布局不用改 Java。

### 6.3  运行结果与测试情况

命令行版和图形界面都能从起点按 map、book、key 的顺序走到办公室通关，存档读档、战斗、连续 back、任务进度都在实际试玩里验证过。图形界面的地图会随当前房间高亮，怪物被打死后红点消失、物品拾取后蓝点消失，跟游戏状态对得上。

测试方面，一开始写了四个类 11 个方法，后来边加功能边补，GameTest 加了移动、存档、连续 back 和槽位校验，战斗补了 MonsterTest，做界面时补了 ParserTest，现在一共 37 个方法全部通过。跑 `run-tests.bat` 会同时生成 coverage-report，行覆盖率约 44.4%，SwingGui 和 MapPanel 没进 JUnit，Game 里也还有不少交互分支没测到。

### 6.4  代码提交情况

全部改动都通过 Git 维护，日常在 `dev` 上提交，确认测试通过后再合到 `master` 并推送。历史里按功能分成若干次提交，从注释、命令模式重构，到各项功能扩充，再到图形界面和地图，最后一次是「地图升级为 2.5D 等距视图」。仓库里 `dev` 和 `master` 保持同步，都指向同一个提交，工作区干净。

## 7  实施过程问题记录与分析

**误删字段导致编译报错。** 改 Player 相关代码的时候把 Game 里的 `currentRoom` 字段误删了，但十几个地方还在用，编译直接报了 12 个"找不到符号"。看错误信息就知道是字段少了，补回去就好。教训是改字段声明前得先看清谁在引用它。

**push 时登录不认。** 往 GitHub 推的时候弹出登录框，输账号密码一直不认，查了才知道 GitHub 早就不用密码了，要生成 Personal Access Token 当密码用，生成时还要再验一次账号密码，弄了一会儿才通。

**网络连不上 GitHub。** 有几次推送报 `Failed to connect to github.com port 443`，DNS 解析正常但连接超时，是网络链路的问题，跟仓库和代码无关。等一会儿或重试之后就通了，本地代码一直安全，没有因此丢过提交。

**提交信息起得太笼统。** 中途为更新一句状态文档单独提了一次，信息写了"同步主线推送后的状态"，看历史时不容易看出改了什么。后来把那条撤掉重新提交，再并把两条合成一条，让每次提交的信息都能对应上具体改动。

## 8  任务总结

做完整个流程，印象最深的不是加了哪些功能，而是重构那一步带来的好处。当时花时间把 if-else 改成命令模式，后面每加一个命令都顺，写个类注册一行就完事。要是当时没改，后面八个命令塞进 `processCommand()`，那段代码会很难看。这也算是切身体会到"改代码前先想结构"是什么意思。

测试也确实有用。改 Player 超重逻辑、动存档历史的时候，跑一遍测试就知道有没有把之前的东西弄坏，比手动一遍遍进游戏试快得多，而且能覆盖到一些容易漏的分支。

配置文件这一层也值得记一笔。把房间、物品、怪物、坐标都挪到 properties 以后，加内容不用再翻 Java 代码，地图布局改几个数字就行，结构比一开始清楚不少。

中间卡的几个地方，除了误删字段和 GitHub 登录，还有推送时的网络波动，基本都是靠看报错信息一点点定位的。整体下来，从读一份别人的代码开始，到标注、重构、扩充、测试、做界面，再到用 Git 把版本理顺，这套流程算是完整走了一遍。

## 9  参考文献

- 《软件工程实践（一）》课程任务书与样例工程 README.md
- Oracle. Java Platform, Standard Edition Documentation（JDK 19 API 文档）
- JUnit 5 User Guide, JUnit Platform Console Standalone 1.10.0
- JaCoCo Java Code Coverage Library Documentation
- Oracle. The Java Tutorials: Creating a GUI With Swing、2D Graphics
- GitHub Docs. Authenticating to GitHub with Personal Access Tokens
