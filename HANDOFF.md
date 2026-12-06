# 项目交接说明

## 当前状态

- 项目路径：`c:\Users\34123\Desktop\1\world-of-zuul-1-template`
- GitHub 仓库：`https://github.com/XLL-22/world-of-zuul-1-template`
- 当前分支：`dev`（12 月 5 日工作都在这个分支上，本地提交，未 push）
- `master` 分支：12 月 1 日的基础完成版，已 push，带 `v1.0` 标签（9 条提交）
- `dev` 分支：12 月 5 日的增强版，12 条本地提交未 push
- Java 环境：JDK 19.0.2，不需要 Maven/Gradle

## 已完成的工作

### master 分支（已 push，老师可见）

1. `docs: 为 Main/Room/Parser/Command/CommandWords 补充 Javadoc 注释`
2. `docs: 添加 REPORT.md，包含 UML 类图和代码结构分析`
3. `refactor: 使用命令模式重构 processCommand，消除 if-else 分支堆砌`
4. `feat: 添加物品系统和 look 命令`
5. `feat: 添加 Player 类和 items/take/drop 命令`
6. `feat: 添加 back 命令`
7. `test: 添加 JUnit 单元测试，覆盖 Item/Room/Player/CommandWords`（11 个测试）
8. `feat: 添加存档读档和任务目标系统`
9. `docs: 完善 REPORT.md`

### dev 分支（本地，未 push）

1. `feat: 扩展地图到 11 个房间`
2. `feat: 添加锁门与钥匙机制`
3. `feat: 添加 magic cookie 和 eat 命令`
4. `feat: 添加彩蛋命令 dance/sing/whereami`
5. `feat: 添加随机事件系统`
6. `feat: 添加 NPC 与 talk 对话命令`
7. `feat: 将通关改为有先后依赖的任务链`
8. `feat: 添加计分系统，通关统计总分和步数`
9. `docs: README 运行说明 + test: 补充 Game 类单元测试`（17 个测试）
10. `refactor: 抽取游戏配置到 properties 文件`
11. `build: 集成 JaCoCo 覆盖率报告; feat: 添加 java.util.logging 日志系统`

（合并提交时可能合并成更少的 commit，以实际 `git log` 为准）

## 技术架构

### 核心设计

- **命令模式**：`GameCommand` 接口 + 14 个命令类（`HelpCommand`、`GoCommand`、`TakeCommand` 等）。`Game` 里用 `HashMap<String, GameCommand> commands` 做分派，加新命令只要写新类 + 注册一行。
- **事件系统**：`Event` 接口 + `CatEvent`/`CoinEvent`/`TrapEvent`，进房间 20% 概率触发。`Game.disableEvents()` 供测试时关闭随机性。
- **配置驱动**：`gameconfig.properties` 定义房间、出口、物品、NPC、进入条件。`GameConfigLoader.load()` 读取并构建房间图。加房间/物品只改 properties，不改 Java。
- **任务链**：`Room.requiredItem` 字段控制进入条件。顺序：map → 图书馆(book) → 地下室(key) → 办公室 → 通关。
- **存档**：Java 序列化，`GameState` 封装状态，`gamestate.ser` 文件（gitignore 忽略）。
- **测试**：JUnit 5 standalone jar，`run-tests.bat` 一键运行，集成 JaCoCo 生成 `coverage-report/index.html`（gitignore 忽略）。

### 文件结构

```
根目录：
  gameconfig.properties   游戏世界配置
  logging.properties      日志配置
  run-tests.bat           测试 + 覆盖率脚本
  README.md               任务说明 + 运行说明
  REPORT.md               实践报告
  IDEA.md                 后续改进清单（含勾选状态）
  .gitignore              忽略编译产物、存档、日志、覆盖率报告

src/cn/edu/whut/sept/zuul/：
  Game.java               主控（最大，包含所有游戏逻辑）
  GameConfigLoader.java   配置加载器
  Room.java               房间（出口、物品、NPC、requiredItem）
  Player.java             玩家（携带物品、负重）
  Item.java               物品
  NPC.java                非玩家角色
  Event.java              事件接口
  CatEvent/CoinEvent/TrapEvent.java
  GameCommand.java        命令接口
  HelpCommand/GoCommand/QuitCommand/LookCommand/ItemsCommand/
  TakeCommand/DropCommand/BackCommand/SaveCommand/LoadCommand/
  GoalCommand/EatCommand/DanceCommand/SingCommand/WhereamiCommand/
  TalkCommand.java        14 个命令类
  GameState.java          存档状态
  Parser.java / Command.java / CommandWords.java / Main.java

test/cn/edu/whut/sept/zuul/：
  GameTest / ItemTest / RoomTest / PlayerTest / CommandWordsTest（17 个测试）

lib/：
  junit-platform-console-standalone-1.10.0.jar
  jacoco/lib/jacocoagent.jar, jacococli.jar
```

## 待办事项（IDEA.md 里未勾选的）

- [ ] Swing 图形界面：窗口 + 房间描述文本区 + 方向按钮 + 物品列表 + 命令输入框
- [ ] 多存档槽位：save 1 / save 2 / save 3
- [ ] 简单战斗：房间里有怪物，能打能跑

其中 Swing 界面是最亮眼的，用户之前说想做亮眼的，但还没决定做不做。

## 关键技术决策和踩坑记录

1. **命令模式重构**：`processCommand` 原来是 if-else 堆，改成 `HashMap` 查表 + `execute()`，前面 8 个命令（look/items/take/drop/back/save/load/goal）都是在重构后加的，加命令没再动过主控逻辑。
2. **key 位置**：原来 key 在 office 里但 office 要 key 才能进，死锁了，改到 basement。后来做任务链时把 `locked` 布尔值泛化成 `requiredItem` 字符串。
3. **随机事件干扰测试**：`GameTest.testRequiredItemBlocksEntry` 因为随机陷阱事件偶尔失败，加了 `disableEvents()` 开关，测试里先关掉事件。
4. **日志编码**：日志级别名默认本地化（中文"信息"），`type` 命令用 GBK 解码会乱码。解决：把 format 里的 `%4$s`（级别名）去掉，保留时间戳和消息。
5. **JaCoCo**：以 javaagent 方式挂在 JUnit 命令行上，报告写在 `coverage-report/`，不提交。README 里记录覆盖率约 67%。
6. **Git 推送认证**：GitHub 不接受账号密码，需 Personal Access Token（用户的 token 已配置在 Windows 凭据管理器里）。

## 用户偏好和沟通方式

- 用户喜欢"一步步教"：每一步给具体命令/操作，等用户做完反馈后再继续下一步。
- 用户不会的地方会直接说"没看懂""直接教我"，有时候分不清命令该输到游戏里还是 PowerShell 里（之前出现过把 git 命令输到游戏 `>` 提示符的情况）。给命令时要强调当前在哪个提示符。
- 用户很在意"过程痕迹"：知道老师看 GitHub 仓库，喜欢一条条小提交。
- 用户关心分支可见性：dev 分支本地提交未 push，只有合并到 master 并 push 后老师才默认看到。之前讨论过合并不会让分支消失，删分支要手动。
- 用户希望报告像学生自己写的，不要 AI 腔调。REPORT.md 已经是"学生自述"口吻。

## 下一步建议

1. 先确认 dev 上的 12 条提交（`git log --oneline`）。
2. 如果想做 Swing 界面，继续在 dev 上做。
3. 如果收工，执行：
   ```
   git checkout master
   git merge dev
   git push origin master
   ```
   然后决定是否删除 dev 分支。
4. 如果做完整合，去 GitHub 确认提交记录都在。
