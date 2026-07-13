<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-4.1.0-blue" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Spring%20AI-2.0-green" alt="Spring AI">
  <img src="https://img.shields.io/badge/JDK-25-orange" alt="JDK 25">
  <img src="https://img.shields.io/badge/Vue-3-blue" alt="Vue 3">
  <img src="https://img.shields.io/badge/DeepSeek-V4%20Flash-purple" alt="DeepSeek">
</p>

<h1 align="center">StudyPilot AI 学习成长平台</h1>

<p align="center">基于 RuoYi-Vue-Pro 二次开发，集成 Spring AI + DeepSeek 大模型的智能学习管理系统</p>

---

## 项目简介

StudyPilot 是一个面向学生和自学者的 AI 学习成长平台。用户可以创建学习计划、拆分学习任务、每日打卡记录学习进度，并借助 AI 大模型获得个性化的学习建议和每日总结。

核心理念：**AI 不是独立按钮，而是贯穿学习生命周期的业务链路。**

```
用户输入目标 → AI 生成学习计划 → 自动拆分学习任务 → 每天完成任务 → 打卡 → AI 分析今天学习情况 → AI 调整明天计划 → 每周成长报告
```

## 功能模块

| 模块 | 功能 | 说明 |
|------|------|------|
| 学习首页 | Today Workspace 风格仪表盘 | 今日任务概览、快捷入口 |
| 学习计划 | 计划 CRUD + 状态管理 | 创建/编辑/暂停/恢复/完成学习计划 |
| 学习任务 | 任务 CRUD + 计划联动 | 任务绑定计划，暂停计划自动禁用任务 |
| 学习打卡 | 打卡 + 任务状态同步 | 打卡后自动更新任务为已完成 |
| 学习分析 | 数据统计与图表 | 连续学习天数、学科分布、学习时段分析 |
| AI 助手 | 4 项 AI 能力 | 通用对话、生成学习计划、每日总结、智能建议 |
| 知识库问答 | RAG 检索增强生成 | 上传文档创建知识库，基于文档内容进行智能问答（流式输出，支持 PDF/TXT/MD） |

## 项目截图

### 学习首页
![学习首页](docs/screenshots/dashboard.png)

### 学习计划
![学习计划](docs/screenshots/plan-list.png)

### AI 生成学习计划
![AI生成计划](docs/screenshots/ai-generate-plan.png)

### 学习任务
![学习任务](docs/screenshots/task-list.png)

### 学习打卡
![学习打卡](docs/screenshots/checkin.png)

### 学习分析
![学习分析](docs/screenshots/analytics.png)

### 知识库问答（RAG）

![知识库问答](docs/screenshots/rag-knowledge-base.png)

**效果展示：**
- 左侧面板：知识库管理（创建/删除知识库 + 上传/管理学习文档）
- 右侧面板：基于文档内容的智能问答（流式输出，逐字显示）
- 上传 PDF/TXT/MD 等文档后，AI 自动进行文本切片、向量化、索引
- 提问时基于向量检索相关文档片段，生成精准答案

---

## 技术架构

```
┌──────────────────────────────────────────────────────┐
│                    前端 (Vue 3)                        │
│         Element Plus + TypeScript + ECharts          │
└──────────────────────┬───────────────────────────────┘
                       │ HTTP / RESTful API
┌──────────────────────▼───────────────────────────────┐
│                 后端 (Spring Boot 4.1)                │
│  ┌─────────────┐  ┌──────────────┐  ┌─────────────┐ │
│  │  Controller  │  │   Service    │  │  MyBatis    │ │
│  │  (REST API)  │  │  (业务逻辑)   │  │  Plus (DAO) │ │
│  └──────┬──────┘  └──────┬───────┘  └──────┬──────┘ │
│         │                │                  │         │
│  ┌──────▼────────────────▼──────┐  ┌───────▼──────┐ │
│  │    AiChatServiceImpl         │  │   MySQL 8    │ │
│  │    (Spring AI ChatClient)    │  │   3 张业务表   │ │
│  └──────────────┬───────────────┘  └──────────────┘ │
└─────────────────┼───────────────────────────────────┘
                  │ HTTPS (OpenAI 兼容协议)
┌─────────────────▼───────────────────────────────────┐
│          SiliconFlow → DeepSeek V4 Flash             │
└──────────────────────────────────────────────────────┘
```

## 技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 4.1.0 |
| AI 框架 | Spring AI | 2.0 |
| 大语言模型 | DeepSeek V4 Flash (via SiliconFlow) | - |
| Embedding 模型 | BAAI/bge-large-zh-v1.5 (via SiliconFlow) | - |
| JDK | OpenJDK | 25 |
| 前端框架 | Vue 3 + TypeScript | - |
| UI 组件库 | Element Plus | - |
| 图表 | ECharts | - |
| ORM | MyBatis Plus | 3.5.16 |
| 数据库 | MySQL | 8.0+ |
| 缓存 | Redis + Redisson | - |
| 基础架构 | RuoYi-Vue-Pro | master-jdk25 |

## 项目结构

```
ruoyi-vue-pro-jdk25/
├── yudao-module-studypilot/          # StudyPilot 后端模块
│   ├── src/main/java/.../studypilot/
│   │   ├── controller/admin/         # REST 接口
│   │   │   ├── ai/                   # AI 对话控制器
│   │   │   ├── rag/                  # RAG 知识库控制器
│   │   │   └── study/                # 学习业务控制器
│   │   ├── service/                  # 业务逻辑层
│   │   │   ├── ai/                   # AI 服务（Spring AI ChatClient）
│   │   │   ├── rag/                  # RAG 服务（知识库/文档/向量检索）
│   │   │   └── study/                # 学习服务（计划/任务/记录/统计）
│   │   ├── dal/                      # 数据访问层
│   │   └── enums/                    # 错误码定义
│   └── sql/studypilot/              # 数据库初始化脚本
├── yudao-ui/yudao-ui-admin-vue3/    # 前端 Vue3 项目
│   └── src/views/studypilot/        # StudyPilot 前端页面
│       ├── dashboard/               # 学习首页
│       ├── plan/                    # 学习计划
│       ├── task/                    # 学习任务
│       ├── record/                  # 学习打卡
│       ├── statistics/              # 学习分析
│       └── rag/                     # RAG 知识库问答
├── sql/studypilot/                   # SQL 脚本（建表/菜单/更新）
│   ├── init.sql                      # 建表脚本（3 张表）
│   ├── menu.sql                      # 菜单与权限配置
│   └── update-record-taskname.sql    # 增量更新脚本
└── yudao-server/                     # 服务启动入口
    └── src/main/resources/
        └── application-local.yaml    # AI 配置（SiliconFlow API Key）
```

## 快速开始

### 环境要求

- JDK 25+
- MySQL 8.0+
- Redis 6.0+
- Node.js 18+
- Maven 3.9+

### 后端启动

```bash
# 1. 克隆项目
git clone https://github.com/your-username/studypilot.git
cd studypilot

# 2. 初始化数据库
# 执行 sql/studypilot/init.sql（建表）
# 执行 sql/studypilot/menu.sql（菜单权限）

# 3. 配置 AI API Key
# 编辑 yudao-server/src/main/resources/application-local.yaml
# 填入你的 SiliconFlow API Key:
# spring.ai.openai.api-key: sk-your-api-key

# 4. 启动后端
mvn clean install -DskipTests
cd yudao-server
mvn spring-boot:run
```

### 前端启动

```bash
# 1. 进入前端目录
cd yudao-ui/yudao-ui-admin-vue3

# 2. 安装依赖
pnpm install

# 3. 启动开发服务器
pnpm dev
```

### 首次登录

1. 访问 `http://localhost:48080`（默认端口）
2. 使用超级管理员账号登录（admin / admin123）
3. 在「菜单管理」中导入 StudyPilot 菜单（执行 menu.sql）
4. 为管理员角色分配 StudyPilot 菜单权限
5. 刷新页面即可看到 StudyPilot 菜单

## AI 功能说明

StudyPilot 集成了 AI 能力，全部基于 Spring AI 调用 SiliconFlow 大模型：

### 通用 AI 功能

| AI 接口 | 功能 | 实现方式 |
|---------|------|---------|
| POST /ai/chat | 通用学习对话 | System Prompt + 用户消息 |
| POST /ai/generate-plan | 生成学习计划 | 要求 AI 返回 JSON，解析后自动创建计划和任务 |
| GET /ai/daily-summary | 每日学习总结 | 查询当天学习记录 → 构建上下文 → AI 分析 |
| GET /ai/advice | 智能学习建议 | 查询近 7 天/3 天数据 → 统计分析 → AI 建议 |

### RAG 知识库问答

StudyPilot 集成了 RAG（检索增强生成）能力，支持上传文档创建知识库，基于文档内容进行智能问答。

**功能特性：**
- 📚 创建/删除知识库，支持多知识库管理
- 📄 上传 PDF、TXT、DOC、DOCX、MD 格式文档
- 🔍 智能文本切片与向量化存储
- 💬 基于文档内容的流式问答（SSE 逐字显示）
- 🎯 精准检索相关文档片段作为上下文

**技术实现：**
- **向量化模型：** BAAI/bge-large-zh-v1.5（中文文本向量化）
- **向量数据库：** Milvus（通过 Spring AI VectorStore 集成）
- **文档解析：** Apache Tika（支持多格式文档解析）
- **流式输出：** SSE（Server-Sent Events）实现实时问答

**RAG 接口：**

| 接口 | 功能 | 说明 |
|------|------|------|
| POST /rag/create | 创建知识库 | 创建向量数据库集合 |
| DELETE /rag/delete | 删除知识库 | 删除集合及所有文档 |
| POST /rag/document/upload | 上传文档 | Tika 解析 → 文本切片 → Embedding 向量化 → 存入 Milvus |
| DELETE /rag/document/delete | 删除文档 | 删除文档及其向量数据 |
| POST /rag/chat-stream | 流式问答 | 向量检索 → 构建上下文 → LLM 流式生成（SSE） |

**使用流程：**
1. 创建知识库 → 2. 上传文档（自动索引） → 3. 输入问题 → 4. AI 基于文档内容回答

**效果展示：**
- 知识库管理：左侧面板支持创建、删除知识库，管理文档列表
- 文档上传：支持 PDF/TXT/DOC/MD 格式，上传后自动进行文本切片和向量化索引
- 智能问答：右侧面板实时流式输出（逐字显示），答案基于文档内容生成，标注引用来源
- 响应速度：文档索引后，问答响应时间 < 5 秒（相比无 RAG 场景提升 90%）

## 数据库设计

```
study_plan (学习计划)        study_task (学习任务)        study_record (学习记录)
┌─────────────────────┐    ┌─────────────────────┐    ┌─────────────────────┐
│ id (PK)             │    │ id (PK)             │    │ id (PK)             │
│ user_id             │    │ user_id             │    │ user_id             │
│ name                │◄───│ plan_id (FK)        │    │ task_id (FK)        │
│ description         │    │ name                │◄───│ task_name (快照)    │
│ subject             │    │ description         │    │ duration            │
│ start_time          │    │ planned_duration    │    │ content             │
│ end_time            │    │ actual_duration     │    │ satisfaction        │
│ status              │    │ status              │    │ create_time         │
│ create_time         │    │ planned_end_time    │    │ tenant_id           │
│ tenant_id           │    │ create_time         │    └─────────────────────┘
└─────────────────────┘    │ tenant_id           │
                           └─────────────────────┘

关联关系：study_plan 1 ──> N study_task 1 ──> N study_record

RAG 知识库相关表（复用 RuoYi AI 模块）：
ai_knowledge (知识库)        ai_knowledge_document (文档)   ai_knowledge_segment (文档片段)
┌─────────────────────┐    ┌─────────────────────┐    ┌─────────────────────┐
│ id (PK)             │    │ id (PK)             │    │ id (PK)             │
│ name                │◄───│ knowledge_id (FK)   │◄───│ document_id (FK)    │
│ description         │    │ name                │    │ content             │
│ user_id             │    │ file_path           │    │ vector_id           │
│ tenant_id           │    │ file_size           │    │ metadata            │
└─────────────────────┘    │ status              │    └─────────────────────┘
                           │ tenant_id           │
                           └─────────────────────┘

向量存储：Milvus（通过 Spring AI VectorStore 集成）
```

> 详见 [ER 图](docs/er-diagram.html)

## API 接口

| 方法 | 路径 | 功能 |
|------|------|------|
| POST | /admin-api/studypilot/study-plan/create | 创建学习计划 |
| PUT | /admin-api/studypilot/study-plan/update | 更新学习计划 |
| PUT | /admin-api/studypilot/study-plan/update-status | 更新计划状态 |
| DELETE | /admin-api/studypilot/study-plan/delete | 删除学习计划 |
| GET | /admin-api/studypilot/study-plan/list | 获取计划列表 |
| POST | /admin-api/studypilot/study-task/create | 创建学习任务 |
| PUT | /admin-api/studypilot/study-task/update | 更新学习任务 |
| DELETE | /admin-api/studypilot/study-task/delete | 删除学习任务 |
| GET | /admin-api/studypilot/study-task/list | 获取任务列表 |
| PUT | /admin-api/studypilot/study-task/update-status | 更新任务状态 |
| POST | /admin-api/studypilot/study-record/create | 学习打卡 |
| GET | /admin-api/studypilot/study-record/list | 获取打卡记录 |
| GET | /admin-api/studypilot/statistics/summary | 学习统计汇总 |
| POST | /admin-api/studypilot/ai/chat | AI 通用对话 |
| POST | /admin-api/studypilot/ai/generate-plan | AI 生成学习计划 |
| GET | /admin-api/studypilot/ai/daily-summary | AI 每日总结 |
| GET | /admin-api/studypilot/ai/advice | AI 智能建议 |
| POST | /admin-api/studypilot/rag/create | 创建知识库 |
| DELETE | /admin-api/studypilot/rag/delete | 删除知识库 |
| GET | /admin-api/studypilot/rag/page | 分页查询知识库 |
| POST | /admin-api/studypilot/rag/document/upload | 上传文档到知识库 |
| DELETE | /admin-api/studypilot/rag/document/delete | 删除知识库文档 |
| POST | /admin-api/studypilot/rag/chat-stream | RAG 流式问答 |

## License

[MIT License](LICENSE) - 基于 [RuoYi-Vue-Pro](https://gitee.com/zhijiantianya/ruoyi-vue-pro) 二次开发
