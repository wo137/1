# Tasks

- [x] Task 1: 项目初始化与基础框架搭建
  - [x] SubTask 1.1: 创建Android项目，配置Kotlin + Gradle
  - [x] SubTask 1.2: 搭建项目架构（MVVM + Room + Retrofit）
  - [x] SubTask 1.3: 实现适老化基础UI主题（大字体、高对比度色彩方案）
  - [x] SubTask 1.4: 配置依赖项（Room、协程、ViewModel等）

- [x] Task 2: 使用时长监控模块
  - [x] SubTask 2.1: 实现UsageStatsManager数据采集Service
  - [x] SubTask 2.2: 实现权限引导界面（使用情况访问权限）
  - [x] SubTask 2.3: 实现本地SQLite数据存储（Room Entity + DAO）
  - [x] SubTask 2.4: 实现定时采集逻辑（每5分钟一次）

- [x] Task 3: 沉迷行为识别引擎
  - [x] SubTask 3.1: 实现三维度判定逻辑（单次时长/日累计/日总时长）
  - [x] SubTask 3.2: 实现可配置阈值管理
  - [x] SubTask 3.3: 实现渐进式干预触发器（轻度/中度/深度）

- [x] Task 4: 渐进式干预系统
  - [x] SubTask 4.1: 实现轻度提醒（弹窗+语音提示）
  - [x] SubTask 4.2: 实现深度干预（屏幕灰度化提醒）
  - [x] SubTask 4.3: 实现延迟处理逻辑（最多3次延迟）

- [x] Task 5: AI陪伴对话模块
  - [x] SubTask 5.1: 集成云端大模型API（对话接口封装）
  - [x] SubTask 5.2: 实现AI角色提示词系统（温暖、耐心、老朋友风格）
  - [x] SubTask 5.3: 实现AI主动发起对话逻辑（中度干预触发时）
  - [x] SubTask 5.4: 实现活动推荐引擎（根据时间段/天气推荐）
  - [x] SubTask 5.5: 实现对话界面UI

- [x] Task 6: 语音交互能力
  - [x] SubTask 6.1: 集成ASR语音识别（Android SpeechRecognizer）
  - [x] SubTask 6.2: 集成TTS语音播报（Android TextToSpeech）
  - [x] SubTask 6.3: 实现语音交互模式（默认开启播报）

- [x] Task 7: 配置中心
  - [x] SubTask 7.1: 实现老人自主配置界面（App阈值、提醒策略、AI偏好）
  - [x] SubTask 7.2: 实现子女配对码连接机制
  - [x] SubTask 7.3: 实现云端轻量同步（配置上传/下载）
  - [x] SubTask 7.4: 实现使用数据报告（日/周统计）

- [x] Task 8: 悬浮球与快捷入口
  - [x] SubTask 8.1: 实现桌面悬浮球（一键打开AI对话）
  - [x] SubTask 8.2: 实现通知栏快捷操作

- [x] Task 9: 集成测试与优化
  - [x] SubTask 9.1: 端到端流程测试（监控→识别→干预→AI引导）
  - [x] SubTask 9.2: 适老化体验优化（字体/按钮/操作流程验证）
  - [x] SubTask 9.3: 后台Service保活与电量优化

# Task Dependencies
- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 2]
- [Task 4] depends on [Task 3]
- [Task 5] depends on [Task 1]
- [Task 6] depends on [Task 5]
- [Task 7] depends on [Task 3]
- [Task 8] depends on [Task 5]
- [Task 9] depends on [Task 4, Task 5, Task 6, Task 7, Task 8]
- Task 2 和 Task 5 可并行开发
- Task 6 和 Task 7 可并行开发
