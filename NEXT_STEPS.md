# 后续安排

这份文件记录项目收尾状态和常用命令。

## 当前状态

- 当前本地 `dev`、`origin/dev`、`master`、`origin/master` 都在 `4b6532f`
- 2.5D 等距地图已合并到主线并推送，本地和远端四个引用同步
- `dev` 保留，不删除
- 功能开发已经结束，不再加新功能，除非明确要求

## 固定规矩

1. 日常开发只在 `dev` 上做。
2. 需要更新主线时，用 `master` 合并 `dev`，再推送 `master`。
3. 不删除 `dev` 分支。
4. 每次改完后先跑测试，测试过了再推。
5. 命令里不加 `cd`，默认已经在项目目录里。
6. 每次先说明这一步做了什么，再给 PowerShell 里可以直接复制的命令。

## 已经做完的内容

- README 运行说明
- Game 单元测试
- 配置文件驱动游戏世界
- JaCoCo 覆盖率报告
- 日志写入 `game.log`
- `save 1 / save 2 / save 3` 三个存档槽位
- `saves` 查看存档槽位
- `fight` / `run` 简单战斗
- 玩家生命值，战败后回起点
- 连续 `back`，并且读档后还能继续回退
- Swing 图形界面
- GUI 存档按钮：`Save` / `Load` / `Saves`
- GUI 战斗按钮：`Fight` / `Run`
- GUI 常用按钮：`Look` / `Back` / `Goal` / `Help`
- Java2D 图形地图：2.5D 等距房间方块、出口连线、当前位置、怪物和物品标记

## 剩下要做的事

### 1. 验证当前 GUI

打开图形界面，确认这些按钮能正常用：

- 输入框能手动输入命令
- 方向按钮能移动
- `Look` 能重新显示房间
- `Back` 能回退
- `Goal` 能看任务进度
- `Help` 能显示命令
- `Save` / `Load` / `Saves` 能配合槽位选择框使用
- `Fight` / `Run` 只有在有怪物时才亮
- 上方地图能看到 2.5D 等距房间方块、出口连线，当前房间会高亮并显示玩家位置

### 2. 做最后一次命令行验收

在命令行里再确认这些功能还在：

- `go north` 进入花园
- 花园里能遇到 `GuardDog`
- `fight` 能打死怪物
- `run` 能逃回上一间房
- `save 2` 存档
- `load 2` 读档
- `saves` 查看槽位
- 连续 `back` 能退回起点
- `quit` 能退出

### 3. 跑最终测试

每次改动后都跑：

```powershell
.\run-tests.bat
```

如果测试失败，先不推，等修好再推。

### 4. 检查文档是否一致

检查这几个文件：

- `README.md`
- `REPORT.md`
- `IDEA.md`

看里面写的命令、测试数量、功能说明是否和代码一致。现在记录的是：

- 37 个测试通过
- 覆盖率约 `44.4%`
- 图形界面入口是 `cn.edu.whut.sept.zuul.SwingGui`
- 图形地图类是 `cn.edu.whut.sept.zuul.MapPanel`

### 5. 如果发现问题

只在 `dev` 上修。

修完按这个顺序提交：

```powershell
git switch dev
git status -sb
.\run-tests.bat
if ($LASTEXITCODE -ne 0) { throw "测试失败，先别 push" }
git add .
git commit -m "这里写本次修改说明"
git push origin dev
git status -sb
git log --oneline --decorate -n 5
```

### 6. 如果没问题

保持现状：

- `dev` 和 `master` 保持同步
- 不再继续加新功能，除非明确说要加
- 如果以后在 `dev` 上继续修改，确认无误后再合并到 `master`

## 打开图形界面

先编译，再运行：

```powershell
javac -encoding UTF-8 -d out src\cn\edu\whut\sept\zuul\*.java
java -cp out cn.edu.whut.sept.zuul.SwingGui
```

## 日常推送顺序

只推 `dev`：

```powershell
git switch dev
git status -sb
.\run-tests.bat
if ($LASTEXITCODE -ne 0) { throw "测试失败，先别 push" }
git push origin dev
git status -sb
git log --oneline --decorate -n 5
```

## 同步主线

确认 `dev` 测试通过后，再把最新内容合到 `master`：

```powershell
git switch dev
git status -sb
.\run-tests.bat
if ($LASTEXITCODE -ne 0) { throw "测试失败，先别 push" }
git push origin dev
git switch master
git merge dev
git push origin master
git switch dev
git status -sb
git log --oneline --decorate -n 5
```

## 不安排的操作

这些不做：

```powershell
git branch -d dev
git push origin --delete dev
```
