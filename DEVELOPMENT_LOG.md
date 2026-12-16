# StudyFlow 开发日志

记录该项目开发过程，主要教程来自知识星球课程

## Day 1 — 搭建项目

### 完成内容
- 配置 Java 和 Maven 开发环境
- 创建 JavaFX 项目
- 成功运行第一个 JavaFX 窗口
- 配置项目基础结构

## Day 2 — 数据库初始化

### 完成内容
- 集成 SQLite JDBC
- 创建数据库连接管理类
- 完成数据库初始化
- 搭建基础桌面界面

## Day 3 — 数据模型与数据访问

### 完成内容
- 创建 Subject 和 Task 数据模型
- 使用 Enum 管理任务优先级和完成状态
- 实现 SubjectRepository
- 实现 TaskRepository
- 完成 Task 基础增删改查操作
- 添加 JUnit 5 测试并通过测试


## Day 4 — 整理业务逻辑
把数据库操作和业务逻辑进一步分开，完善了 Service 层。
完成的内容：

- 完成 SubjectService 和 TaskService
- 添加科目和学习任务的基本输入验证
- 使用 JUnit 5 编写单元测试
- 使用 Mockito 模拟 Repository，测试业务逻辑
- 完成 Service 层的基本测试

## Day 5 — My Tasks 页面

- 新建 TaskController
- 将 TaskService 和 SubjectService 连接到界面
- 实现学习任务列表
- 实现任务的添加、编辑和删除
- 增加任务优先级和完成状态选择
- 实现任务数据的读取和保存

## Day 6 -任务管理功能完善
- 增加了输入检查，避免创建没有名称或缺少必要信息的任务
- 调整按钮状态，只有选中后才能进行编辑等操作

## Day 7 — 测试和整理

- 完善任务和科目的单元测试，重新检查数据库的创建、查询、修改和删除操作。
- 测试非正常输入，如空任务名称、无效的任务ID
## Day 8 — Study Timer 基础功能

开始做学习计时器.
- 新建 TimerController
- 实现学习科目选择
- 增加学习任务关联
- 增加学习内容输入
- 实现 Start、Pause、Resume 和 Finish
- 实时显示学习时间
- 完善计时器页面的界面样式

## Day 9 — 学习记录持久化

- 解决了之前计时器的一个问题：关闭软件之后学习记录消失。
- 新建 StudySession 数据模型，以及对应的 Repository 和 Service。
- 补充了 StudySession 的单元测试。

## Day 10 — 学习历史记录

- 完成历史记录页面，把之前保存在数据库里的学习记录展示了出来。现在可以按照日期和学习科目筛选记录，也可以直接看到每次学习的具体内容和时长。
- 补充了筛选和时间计算方面的测试。
