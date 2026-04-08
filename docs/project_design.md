# 飞行棋 (Ludo) - Java GUI 桌面游戏 设计文档

## 1. 系统架构

```mermaid
flowchart TD
    A[Main 入口] --> B[GameFrame 主窗口]
    B --> C[BoardPanel 棋盘绘制]
    B --> D[ControlPanel 控制面板]
    D --> E[DicePanel 骰子区域]
    D --> F[玩家信息 & 游戏日志]
    B --> G[GameEngine 游戏引擎]
    G --> H[Player 玩家模型]
    G --> I[Piece 棋子模型]
    G --> J[Dice 骰子逻辑]
```

> 说明：棋盘格子坐标与绘制逻辑统一在 `BoardPanel` 中完成（通过 `Constants.TRACK_COORDS` 等常量定义格子位置），无需独立的 Board/Cell 类。玩家信息显示与游戏日志由 `ControlPanel` 统一承担，无需独立的 InfoPanel。

## 2. 飞行棋规则

1. 2-4人游戏，每人4枚棋子，分红/黄/蓝/绿四色
2. 掷骰子决定行动：
   - 掷出6：可选择起飞一枚新棋子，或移动已起飞棋子6步；额外获得一次掷骰机会
   - 掷出其他：移动已起飞棋子对应步数
3. 棋子在公共跑道上按顺时针移动，共52格公共格
4. 踩到对方棋子：对方棋子被击退回基地
5. 踩到与自己颜色相同的跳跃格：前进4格
6. 棋子走完一圈进入本色终点通道（6格），精确到达终点即完成
7. 四枚棋子全部到达终点的玩家获胜

## 3. 模块划分

| 包名 | 职责 |
|------|------|
| com.ludo | Main入口 |
| com.ludo.model | 数据模型：Player, Piece, Dice |
| com.ludo.engine | 游戏引擎：GameEngine（回合管理、规则判定） |
| com.ludo.ui | 界面：GameFrame, BoardPanel, ControlPanel, DicePanel, StartDialog |
| com.ludo.util | 工具：Constants（颜色/尺寸常量） |

## 4. UI 规范

| 属性 | 值 |
|------|----|
| 窗口尺寸 | 950 x 720 |
| 棋盘区域 | 660 x 660 (左侧) |
| 控制面板 | 280 x 720 (右侧) |
| 红色 | #E74C3C |
| 黄色 | #F5A623 |
| 蓝色 | #4A90D9 |
| 绿色 | #27AE60 |
| 背景色 | #ECF0F1 |
| 棋盘底色 | #FAFAFA |
| 字体 | SansSerif |

## 5. 运行验证

本项目需通过以下方式验证交付一致性：

1. 编译验证：`mvn clean compile` 无错误
2. 单元测试：`mvn test` 全部通过
3. 运行验证：`mvn exec:java` 启动后，手动验证以下场景：
   - 启动对话框正确显示，可选择 2/3/4 人
   - 关闭对话框时弹出友好提示，可重新选择或退出
   - 掷骰子、棋子移动、击退、跳跃、终点通道、获胜判定均符合规则
   - 掷出 6 时获得额外回合
   - 游戏结束后可选择再来一局
