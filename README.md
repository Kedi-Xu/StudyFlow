# StudyFlow

一个使用 Java 开发的个人学习时间管理桌面应用.

这个项目主要是为了解决日常学习中任务记录分散、学习时间难以统计的问题,我希望通过它记录每天的学习任务和实际学习时间，并逐渐完善学习数据统计功能。

## 使用的技术栈
- Java
- JavaFX
- SQLite
- JDBC
- Maven
- JUnit 5

## 主要功能

- 每日学习任务管理
- 学习计时与时间记录
- 历史学习记录查询
- 每周和每月学习统计

## 开发进度

目前已完成：

- JavaFX 项目初始化
- 基础桌面界面
- SQLite 数据库连接与初始化
- Subject 和 Task 数据模型
- Task Repository 基础数据操作
- JUnit 单元测试

其他功能正在开发中。

## 项目结构

项目采用分层结构，主要包括：

- `model`：数据模型
- `repository`：数据库操作
- `service`：业务逻辑
- `controller`：界面控制
- `view`：界面布局
- `database`：数据库初始化与连接

## 运行环境

- JDK 25
- Maven 3.10.2

项目仍在持续开发中。