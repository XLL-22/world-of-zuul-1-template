# 软件工程实践（一）报告

## 1  任务概述

### 1.1  主要内容

本次实践以课程提供的 world-of-zuul 样例工程为对象，完成代码标注、设计改进、功能扩充、单元测试与版本管理，并提交实践报告。样例工程是一个基于控制台的文本冒险游戏，初始版本仅含 6 个 Java 类，支持 go、quit、help 三条命令，玩家在若干房间之间移动。

本次实践在保留原命令行入口 Main 的基础上，逐步扩充为一个功能较完整的单机游戏系统：包含 11 个房间组成的校园地图、物品与负重管理、三槽位存档读档、任务链与通关判定、怪物战斗与随机事件、配置驱动的世界构建，以及带 2.5D 图形地图的 Swing 图形界面。全部代码从 6 个类扩展到 39 个类，命令由 3 条增加到 19 条。

### 1.2  任务目的

任务目的有四项：理解代码规范及其在协作中的作用，认识代码改动对软件质量的影响，掌握基于 Git 的个人版本维护方法，掌握 Markdown 文档的编写。围绕这四项，实践按"标注—重构—扩充—测试—界面"的顺序推进，每一步都经过编译或测试验证后再提交。

## 2  任务分析

### 2.1  样例工程结构分析

初始工程位于 cn.edu.whut.sept.zuul 包下，由 Main、Game、Parser、CommandWords、Command、Room 六个类构成。Main 为入口，创建 Game 并调用 play；Game 负责建房间、连出口、读命令和分派执行；Parser 将输入行拆分为命令字与参数，经 CommandWords 校验后生成 Command；Room 用 HashMap 保存方向到相邻房间的映射。

原始 Room 已经采用 HashMap 管理出口，而非四个独立的方向字段，增加新方向只需调用 setExit，这一设计予以保留。类之间的关系为：Main 依赖 Game，Game 依赖 Parser 与 Room，Parser 依赖 CommandWords 并构造 Command。扩充后的系统结构如图 1 所示。

![图1 系统结构与类关系图](figures/arch.png)

### 2.2  工作重点

工作重点集中在两处。一是 Game 的 processCommand 方法，原实现为一串 if-else 分支，随命令数量增加会持续膨胀，且新增命令必须修改该方法，违背开闭原则。二是功能扩充，需在不破坏既有命令行行为的前提下，成体系地加入物品、玩家、存档、任务、战斗、事件与图形界面。

### 2.3  技术方案

针对命令分派，采用命令模式：定义 GameCommand 接口，声明 execute(Game, Command) 方法，每条命令对应一个实现类；Game 中以 HashMap<String, GameCommand> 保存命令字到处理对象的映射，processCommand 只做查表与调用。新增命令时编写新类并在 createCommands 中注册一行，无需再改分派逻辑。

其余主要技术方案如下：世界数据集中放入 gameconfig.properties，由 GameConfigLoader 读取并构建房间、出口、物品、NPC、怪物与进入条件；存档采用 Java 对象序列化，将游戏状态封装为 GameState 写入 gamestate1.ser 至 gamestate3.ser；随机事件抽象为 Event 接口，由具体事件类实现；图形界面新增 SwingGui 作为第二入口，把 Parser 拆出 parseLine(String)、Game 增加 executeCommand(String) 以复用同一套命令逻辑；图形地图由 MapPanel 用 Java2D 绘制，采用等距投影并按深度排序。

### 2.4  工程实施方案

实施按"标注—重构—扩充—测试—界面"顺序推进。先补齐 Javadoc 注释并编译验证，再完成命令模式重构并比对重构前后输出，之后分批加入功能，每完成一批即补充单元测试并运行全套测试，最后实现图形界面与地图。源码与配置分离，编译产物和存档文件不纳入版本控制。

### 2.5  工具使用方案

开发环境为 JDK 19，直接使用 javac、java 命令，未引入 Maven 或 Gradle。测试采用 junit-platform-console-standalone 1.10.0，覆盖率统计采用 JaCoCo，由根目录 run-tests.bat 串联编译、测试与报告生成。版本管理使用 Git，配合 dev 与 master 两条分支。文档使用 Markdown 编写，UML 类图使用 Mermaid 语法。日志通过 java.util.logging 输出到 game.log。

### 2.6  重难点分析

难点之一是在重构中保持外部行为不变，需保证命令字集合与执行结果与原版一致。难点之二是存档向后兼容，旧存档缺少 roomHistory 等新增字段时应能回退到默认处理而不报错。难点之三是图形界面与命令行的逻辑复用，通过拆分解析入口避免维护两套命令分派。难点之四是 2.5D 地图的遮挡关系，房间按投影后的纵坐标从远到近绘制，侧墙才不会盖住前方地板。

## 3  开发计划

### 3.1  各阶段计划与软件工程工具

开发分为六个阶段，各阶段任务、所用工具与产出如表 1 所示。

| 阶段 | 主要任务 | 主要工具 | 阶段产出 |
|---|---|---|---|
| 一 | 阅读样例工程、绘制 UML、补全 Javadoc | JDK、Markdown、Mermaid | 带注释的六个原始类 |
| 二 | 重构 processCommand 为命令模式 | Git、javac | GameCommand 接口与命令表 |
| 三 | 物品、Player、items/take/drop、连续 back | JUnit 5 | Item、Player 及对应命令类 |
| 四 | 存档槽位、任务链、战斗、随机事件、配置驱动 | Java 序列化、properties | GameState、Monster、Event、GameConfigLoader |
| 五 | Swing 图形界面与图形地图 | Swing、Java2D | SwingGui、MapPanel |
| 六 | 补充单元测试、覆盖率统计、文档整理 | JUnit 5、JaCoCo、Git | 测试类、覆盖率报告、四份文档 |

### 3.2  管理策略与方法

版本管理采用双分支策略，日常改动在 dev 分支提交，测试通过后合并至 master 并推送，dev 分支保留。提交按功能划分为独立记录，每次提交信息注明本次改动内容，便于回溯。每轮改动后先运行 run-tests.bat，确认全部测试通过再继续下一阶段；若测试失败，先定位修正，不将失败状态合并到主线。文档与代码同步维护，README 记录运行方式，REPORT 记录实现过程，IDEA 记录后续设想，NEXT_STEPS 记录收尾状态。

## 4  软件配置计划

### 4.1  编码规范

源文件统一使用 UTF-8 编码，因代码中含中文注释，编译命令固定携带 -encoding UTF-8，输出目录指定为 out，避免污染源码目录。类、方法与关键语句按 Javadoc 规范标注，类头部写明说明、作者与版本，方法注明 @param 与 @return。日志输出统一走 java.util.logging，不直接混用 System.err 打印错误信息。

### 4.2  命名规范

包名全小写，类名采用大驼峰，方法名与字段名采用小驼峰，常量全大写加下划线。命令处理类统一以 Command 结尾，如 GoCommand、SaveCommand；事件类以 Event 结尾，如 CatEvent、TrapEvent；配置键采用"房间名.属性"形式，如 outside.items、office.required。存档文件按 gamestate 加槽位号命名，扩展名为 .ser。

### 4.3  分支管理规范

仓库设 dev 与 master 两条分支。dev 为开发分支，承载全部功能提交；master 为稳定分支，始终保持可编译、可运行的状态。更新主线时由 master 合并 dev，采用快进合并，不删除 dev 分支。本地与远端保持同步，推送前确认工作区干净。

### 4.4  提交规范

提交信息采用"类型前缀加简短说明"的格式，功能改动使用 feat:，文档改动使用 docs:，说明部分写明具体改动对象，避免仅写"同步""更新"等笼统表述。合并或改写历史时使用 --force-with-lease，防止覆盖他人提交。

## 5  测试计划

### 5.1  测试任务规划

测试覆盖可脱离界面独立运行的模型与逻辑类：CommandWordsTest 校验合法与非法命令字，含 saves；ParserTest 校验 parseLine 对单词、两词及未知命令的处理；ItemTest 校验物品属性与描述；RoomTest 校验出口与物品增删、怪物显示；PlayerTest 校验拾取、负重上限、超重拦截与受伤恢复；MonsterTest 校验受击与存活状态；GameTest 校验移动、物品加分、进入条件、计步、存档槽位读写与非法槽位校验、连续 back 与读档恢复历史、saves 槽位状态判断。

### 5.2  测试工具

单元测试基于 JUnit 5，通过 lib 目录下的 standalone jar 直接运行，不依赖构建工具。JaCoCo 以 javaagent 方式随测试进程启动，生成 coverage-report 目录下的 HTML 报告。run-tests.bat 依次完成主源码编译、测试源码编译、带覆盖率采集的测试执行与报告生成，任一步骤失败即中止。

### 5.3  主要测试规范

每个测试方法聚焦单一行为，通过断言验证返回值或状态变化，不依赖测试执行顺序。存档相关用例使用临时槽位并在测试后清理，避免相互覆盖。SwingGui 与 MapPanel 涉及窗口与绘图，不纳入自动化单元测试，其正确性通过实际运行图形界面核对。当前共 37 个测试方法，JaCoCo 行覆盖率约 44.4%，未覆盖部分主要为图形界面类及 Game 中的交互分支。

## 6  实施情况

### 6.1  功能设计方案及完成情况

代码标注与命令模式重构。按 Game 类的 Javadoc 风格，为 Main、Room、Parser、Command、CommandWords 及后续新增类补齐类说明与方法注释，仅加注释未改逻辑，编译并运行 help、go east、quit 验证后提交。随后引入 GameCommand 接口，将原有 help、go、quit 及新增命令逐一实现为独立类，并在 Game.createCommands 中注册，命令字总数扩展至 19 个。重构前后在相同输入序列下输出一致，processCommand 不再随命令增加而改动。

物品与 look。新建 Item 类，含名字、描述、重量三个属性；Room 增设 HashMap 保存物品，提供 addItem、getItem、removeItem，getLongDescription 一并列出房间内物品。look 命令重新输出当前房间完整描述。

玩家与 items/take/drop。新建 Player 类，保存姓名、当前房间、携带物品与负重上限，初始上限为 20。take 前先累计携带物品总重，超过上限则拒绝拾取并给出提示；drop 将物品放回当前房间；items 同时列出房间内与玩家携带的物品及各自重量。

连续 back。Game 以 ArrayList<Room> roomHistory 作为回退栈，每次成功移动将离开的房间压栈，back 从栈顶弹出并回到该房间，重复执行可沿原路退回起点。run 同样从栈中退一步，战斗失败或传回起点时清空历史。GameState 保存 roomHistory，读档后可继续回退；读取旧存档时该字段为空，回退到单步 previousRoom 记录。

存档读档与槽位。Item、Room、Player 实现 Serializable，GameState 封装当前房间、上一房间、玩家、房间历史、通关标志、分数与步数。save 后跟 1、2、3 分别写入 gamestate1.ser 至 gamestate3.ser，load 读取对应槽位，不带参数默认槽位 1，非法槽位提示重新输入。saves 命令用 File.exists 判断各槽位状态并输出 saved 或 empty。

任务链与通关判定。目标物品为 map、book、key 三件，按依赖顺序推进：起点拾取 map 后方可进入图书馆，图书馆取得 book 后方可进入地下室，地下室取得 key 后方可进入办公室。进入条件由配置文件的 required 字段指定，由 GoCommand 在移动前校验。take 之后检查三件是否集齐，集齐则置 gameWon 并输出通关提示；goal 命令显示三件物品的获取状态与进度，通关标志随存档保存。

战斗与生命值。新增 Monster 类，属性由配置文件 monster 字段按"名字:生命值:伤害:奖励分"解析。Room 保存怪物引用，长描述中显示仍存活的怪物。Player 增加 health 与 maxHealth，初始均为 20，受击后不低于 0。花园配置 GuardDog，进入后提示 fight 或 run，怪物未解决前 go 与 back 被拦截。玩家每次固定造成 4 点伤害，怪物未死亡才反击；击杀后移除怪物并加奖励分；玩家生命值降为 0 时送回起点并回满生命值。FightCommand 与 RunCommand 注册进命令表。

随机事件与 NPC。定义 Event 接口，实现 CatEvent、CoinEvent、TrapEvent，进入房间时按概率触发，分别对应偶遇猫、拾得金币、地板塌陷传回起点。NPC 类保存名字与台词，pub 中的 Bartender 通过 talk 命令给出线索。彩蛋命令 dance、sing 与查询命令 whereami 一并注册。

配置驱动。GameConfigLoader 读取 gameconfig.properties，解析房间描述、出口、进入条件、物品、NPC、怪物与地图坐标，构建 11 个房间的连接关系。增删房间或调整物品只需修改配置，无需改动 Java 代码。

Swing 图形界面。SwingGui 作为独立入口，不改动 Main。窗口由文本输出区、命令输入框、方向按钮与右侧状态栏组成，状态栏显示房间、生命值、分数、步数、怪物与物品。按钮按当前房间出口启停，另设槽位选择框与 Save、Load、Saves 按钮，Fight、Run 按钮仅在存在存活怪物时启用，以及 Look、Back、Goal、Help 常用按钮。所有按钮统一调用 Game.executeCommand，界面将 System.out 临时重定向到文本区，关闭窗口时恢复原输出流。

图形地图。MapPanel 读取配置中的 pos 坐标，用等距投影公式 sx = ORIGIN_X + (x - y) * SCALE_X、sy = ORIGIN_Y + (x + y) * SCALE_Y 计算屏幕位置，将房间画为带侧墙的菱形地板，按投影纵坐标从远到近排序绘制。出口以连线表示，当前房间黄色高亮并绘制玩家标记，红点表示怪物、蓝点表示物品、字母 L 表示需要特定物品才能进入；当前房间的标记依据实时状态刷新，怪物被击杀或物品被拾取后相应标记消失。实际绘制效果如图 2 所示。

![图2 2.5D 图形地图](figures/map-2.5d.png)

### 6.2  运行结果

命令行入口 java -cp out cn.edu.whut.sept.zuul.Main 与图形入口 SwingGui 均可正常运行。按 outside 取 map、library 取 book、basement 取 key、office 通关的顺序可完成完整流程，goal 显示 3/3 并给出通关提示。花园遭遇 GuardDog 时 fight 与 run 均可执行，击杀后获得 80 奖励分，逃跑则退回上一房间。save 1/2/3 与 load 1/2/3 分别读写三个槽位，saves 正确列出槽位状态，连续 back 可退回起点，读档后仍可继续回退。图形界面中方向按钮随出口变化，地图随当前房间高亮，怪物与物品标记与游戏状态保持一致。

### 6.3  测试情况与修正结果

测试由最初 4 个类 11 个方法逐步扩充至 7 个类 37 个方法，全部通过。测试在多次改动中起到回归保护作用：调整 Player 超重判断与 GameState 历史字段后，运行全套测试即可确认既有行为未被破坏。开发期间曾因误删 Game.currentRoom 字段导致编译报出多处"找不到符号"，依据编译信息补回字段后恢复正常；该类问题在后续改动中通过先核对引用再修改声明避免。

### 6.4  软件代码提交情况

全部改动通过 Git 维护，按功能拆分为多次提交，从 Javadoc 标注、命令模式重构，到各项功能扩充、图形界面与 2.5D 地图，历史可逐条追溯。dev 与 master 保持同步，工作区干净，编译产物与存档文件未进入版本库。

## 7  实施过程问题记录与分析

### 7.1  误删字段导致编译失败

在扩充 Player 相关功能时误删了 Game 中的 currentRoom 字段声明，而十几个方法仍引用该字段，编译报出 12 处"找不到符号"。原因是修改字段声明前未检查引用范围。处理方式为补回字段声明并重新编译通过，后续调整字段时先核对引用位置再动手。

### 7.2  Git 推送认证失败

向 GitHub 推送时弹出登录框，输入账号密码始终不通过。原因是 GitHub 已停止使用账户密码进行 HTTPS 认证，需改用 Personal Access Token。生成 Token 并在推送时以 Token 作为密码后解决，生成过程中还需再次验证账户密码。

### 7.3  网络连接超时

多次推送出现 Failed to connect to github.com port 443，DNS 解析正常但 TCP 连接超时。经核查为本地到 GitHub 的网络链路不稳定，与仓库和代码无关。本地提交保持完整，待网络恢复后重试推送即可同步，未造成提交丢失。

### 7.4  提交信息表述笼统

曾为更新一行状态文档单独提交，信息写作"同步主线推送后的状态"，从历史记录不易看出改动内容。处理方式是将该提交撤销后以具体描述重新提交，并合并到相邻的功能提交中，使每次提交信息都能对应到明确的改动。

### 7.5  2.5D 地图遮挡与标记同步

初版房间按配置顺序绘制时，前方房间的侧墙会盖住后方地板。原因是缺少深度排序。改为按投影纵坐标从远到近绘制后遮挡关系正常。另在动态标记上，非当前房间使用配置中的静态怪物与物品信息，当前房间改用实时对象状态，避免击杀怪物或拾取物品后标记仍残留。

## 8  任务总结

### 8.1  总体完成情况

对照任务要求，本次实践完成了全部既定内容：六个原始类的 Javadoc 标注，processCommand 向命令模式的重构，物品与 look、Player 与 items/take/drop、连续 back 三项扩充，以及存档槽位、任务链、战斗、随机事件、配置驱动、Swing 图形界面和 2.5D 图形地图等自主扩充；编写 37 个单元测试方法，覆盖核心模型与逻辑，行覆盖率约 44.4%；全部改动通过 Git 维护，dev 与 master 同步。

### 8.2  实践内容总览

为便于完整了解本实践最终交付的系统，下面按层次把全部内容列出。系统共 39 个 Java 类、19 条命令、11 个房间，加上配置文件、图形界面、地图与单元测试，构成如下整体。

| 层次 | 包含的类或文件 | 承担的功能 |
|---|---|---|
| 入口层 | Main、SwingGui | 命令行入口与图形界面入口，图形入口将输出重定向到文本区 |
| 控制层 | Game、Parser、CommandWords、Command、GameCommand | 世界初始化、命令解析与校验、命令表查表分派 |
| 命令层 | Go、Look、Items、Take、Drop、Back、Save、Load、Saves、Goal、Eat、Fight、Run、Talk、Whereami、Dance、Sing、Help、Quit（各 Command 类） | 19 条命令各自的处理逻辑，均实现 GameCommand 接口 |
| 模型层 | Room、Item、Player、Monster、NPC、Event、CatEvent、CoinEvent、TrapEvent | 房间、物品、玩家负重与生命值、怪物、对话角色与随机事件 |
| 支撑层 | GameConfigLoader、GameState、MapPanel、gameconfig.properties | 配置读取、存档状态封装、2.5D 地图绘制、世界数据定义 |
| 测试与文档 | 7 个测试类、README.md、REPORT.md、IDEA.md、NEXT_STEPS.md、run-tests.bat | 37 个单元测试、覆盖率报告、运行说明与实践记录 |

从玩法上看，系统在起点 outside 放置 map，凭 map 进入 library 取得 book，凭 book 进入 basement 取得 key，凭 key 进入 office 即完成三件宝物的任务链；途中 pub 的酒保给出线索，花园的 GuardDog 需要 fight 或 run 处理，随机事件在移动时按概率触发。物品按重量计入玩家负重，超过上限不能拾取，magic cookie 可提高负重上限。存档分为三个槽位，读档后房间历史与通关进度一并恢复，支持连续 back 回退。图形界面把上述命令固化为按钮和方向键，并在上方用 2.5D 地图实时显示当前房间、出口、怪物、物品与进入限制。

### 8.3  经验与收获

命令模式重构带来的收益最为明显。前期将分派逻辑改为查表调用后，后续十余条命令的加入都只需新增命令类并注册一行，processCommand 与既有代码保持稳定，切实体现出面向扩展设计对维护成本的影响。

测试的作用在多次迭代中得到验证。改动超重规则、存档结构与回退历史时，运行全套测试能够快速发现是否影响既有功能，比逐条手动试玩更可靠，也覆盖了若干容易遗漏的边界情况。

将房间、物品、怪物与地图坐标外置到配置文件，是结构上的一次调整。此后扩充世界内容不必修改 Java 代码，图形地图的布局也可通过修改 pos 坐标直接调整，逻辑与数据分离让程序更清晰，也更便于后续维护。

## 9  参考文献

- 《软件工程实践（一）》课程任务书与样例工程 README.md
- Oracle. Java Platform, Standard Edition 19 Documentation
- JUnit 5 User Guide, JUnit Platform Console Standalone 1.10.0
- JaCoCo Java Code Coverage Library Documentation
- Oracle. The Java Tutorials: Creating a GUI With Swing、2D Graphics
- GitHub Docs. Authenticating to GitHub with a Personal Access Token
