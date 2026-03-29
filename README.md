# ClassicSage - 四大名著智能可视化推演平台

> 一个基于 Spring Boot 的中国古典名著人物关系智能可视化平台，融合知识图谱、Text2SQL、RAG 检索、Multi-Agent 协作分析等 AI 能力，提供四大名著（红楼/水浒/三国/西游）的人物关系浏览、智能问答、自定义图谱推演等功能。

## 软件著作权

本项目已获得国家版权局计算机软件著作权登记（登记号：2025SR1362999）。

<p align="center">
  <img src="docs/copyright.jpg" alt="软件著作权登记证书" width="400"/>
</p>

## 项目概述

ClassicSage（**Classic** 经典 + **Sage** 贤智）是一个面向中国古典文学研究者和爱好者的智能可视化推演平台，采用 **前后端分离 + Text2SQL 单引擎** 架构。

平台主存采用 **MySQL** 承载四大名著的人物、关系、阵营、章节等核心数据，**Neo4j 极简化使用** 仅作多跳图遍历和前端力导图原生数据辅助。集成了 **DeepSeek AI** 驱动的自然语言转 SQL 智能问答、4 角色 **Multi-Agent 协作分析**、**RAG 检索增强** 以及用户自定义图谱 DIY 等特色功能，支持上传任意文本或输入书名一键生成人物关系图谱。

## 技术栈

| 层次 | 技术 |
|------|------|
| 框架 | Spring Boot 3.2.5 |
| 语言 | Java 17 |
| ORM | MyBatis-Plus 3.5.5 |
| 数据库 | MySQL 8.x（主存） |
| 图数据库 | Neo4j 5.x（辅助使用） |
| 缓存 | Redis + Lettuce 连接池 |
| 分布式协调 | Redisson 3.27（分布式锁、限流） |
| 消息队列 | RabbitMQ（5 业务队列 + 死信队列） |
| 脚本 | Lua（Redis 滑动窗口限流、原子更新） |
| AI 对话 | DeepSeek API（同步 + 流式 SSE） |
| 文档导出 | Apache POI 5.2（DOCX/MD/TXT） |
| JSON | Fastjson2 2.0 |
| 工具集 | Hutool 5.8 |
| 构建工具 | Maven |

## 项目结构

```
src/main/java/com/classicsage/
├── ClassicSageApplication.java    # 启动类
├── config/                        # 配置（Mybatis/Redis/Redisson/Neo4j/Rabbit/DeepSeek/CORS/线程池）
├── common/                        # 公共模块
│   ├── result/                    # Result 统一响应、ResultCode 状态码
│   ├── exception/                 # BizException、全局异常处理器
│   ├── enums/                     # BookCode/AgentType/DiySourceType/ReportFormat
│   └── constant/                  # 常量
├── controller/                    # 9 个 RESTful Controller
│   ├── ClassicBookController      # 四大名著通用接口
│   ├── DiyController              # 图谱 DIY
│   ├── KgqaController/AgentController/RagController/ReportController
│   └── ChapterController/BookController/IntegrationController/AdminController
├── service/ + service/impl/       # 9 套接口与实现
├── mapper/                        # MyBatis-Plus Mapper（13 张表）
├── entity/                        # 实体类（13 个 + BaseEntity）
├── dto/
│   ├── request/                   # 请求 DTO
│   └── response/                  # 响应 VO（GraphData、KgqaResponse、AgentResultDto 等）
├── engine/                        # 核心引擎层
│   ├── Text2SqlEngine             # 自然语言转 MySQL SQL
│   ├── RagEngine                  # TF-IDF + 中文 bigram 检索
│   ├── MultiAgentEngine           # 4 角色协作分析
│   └── TripleParser               # 三元组解析
├── client/DeepSeekClient.java     # DeepSeek API 客户端
├── neo4j/                         # 图数据库辅助层（Node + Repository）
├── mq/
│   ├── producer/                  # 5 个生产者
│   ├── consumer/                  # 5 个消费者
│   └── constant/                  # 队列常量
└── util/                          # ChineseTokenizer、RateLimiter
```

## 核心功能

### 四大名著模块 (`/api/{hong|shui|san|xi}/`)

- **人物名片墙** — 列出书籍下所有人物及阵营
- **人物详情** — 姓名、阵营、简介 HTML、相关关系图
- **模糊搜索** — 按姓名关键词检索
- **关系图谱** — 全部人物关系的 D3 力导图原生数据
- **智能问答** — 基于 Text2SQL 的自然语言问答（"宋江的兄弟是谁"）
- **关系词云** — 关系类型频率统计（眼球图/词云数据）
- **章节查询** — 章节列表与正文

### 图谱 DIY 模块 (`/api/diy/`)

- **TXT 上传** — 上传文本文件，DeepSeek 自动抽取人物关系
- **书名生成** — 输入书名/作品名，DeepSeek 在线生成关系三元组
- **DIY 图谱浏览** — 与四大名著相同的人物/关系/搜索/问答能力
- **RAG 增强** — 自动构建 TF-IDF 索引，支持原文片段检索

### Multi-Agent 分析 (`/api/agent/`)

4 个虚拟 Agent 链式协作（共用 DeepSeek，不同 System Prompt）：

```
Reader (阅读理解) → Extractor (知识抽取) → Reasoner (推理分析) → Writer (报告生成)
```

- **同步分析** — 一次性返回 4 个 Agent 结果
- **流式分析** — SSE 协议逐 Agent 推送，前端实时展示

### 报告导出 (`/api/report/`)

- **图谱统计分析** — 度中心性、阵营分布、关系类型频率、网络密度等
- **AI 深度报告** — DeepSeek 生成 800-1200 字的专业分析报告
- **多格式下载** — Markdown / TXT / DOCX（Apache POI 实现）

## 架构亮点

### Text2SQL 单引擎

替代原 Python 系统的 LTP 分词 + 模式匹配 + Text2Cypher 双引擎方案，统一为 DeepSeek 直接生成 MySQL SELECT 语句。

```
用户问题 → DeepSeek (含 Schema + 12 类问法 Prompt) → SQL → JdbcTemplate 执行 → GraphData
```

内置 SQL 安全校验：仅放行 SELECT，关键字白名单防注入。

### MySQL 主存 + Neo4j 极简化

- **MySQL** 主存所有人物、关系、阵营、章节、RAG 索引、问答历史
- **Neo4j** 仅作辅助：偶尔的多跳关系遍历（如「林冲师父的徒弟」）+ 给前端力导图提供原生图数据
- 数据流：MySQL → RabbitMQ `kg.import.queue` → Neo4j（异步最终一致）

### 分布式协调

- **Redisson 分布式锁**：RAG 索引构建并发保护、Multi-Agent 任务幂等
- **Redis 缓存**：图谱 JSON / 人物简介 / KGQA 结果 / RAG 词汇表（多级 TTL）
- **Lua 脚本**：滑动窗口限流（DeepSeek 调用频次）、RAG 词汇表原子更新

### 异步消息队列

5 业务队列 + 死信兜底：

| 队列 | 触发场景 |
|---|---|
| `classicsage.kg.import.queue` | MySQL → Neo4j 异步同步 |
| `classicsage.rag.build.queue` | 上传后异步构建 RAG 索引 |
| `classicsage.agent.analyze.queue` | Multi-Agent 异步分析 |
| `classicsage.report.generate.queue` | 异步生成 AI 报告 |
| `classicsage.deepseek.relation.queue` | DIY 网络模式异步生成关系 |

## 数据库设计

共 13 张表：

| 表名 | 说明 |
|------|------|
| `t_book` | 书籍元数据（四大名著 + DIY） |
| `t_person` | 人物（替代 Neo4j Person 节点的主存） |
| `t_relation` | 关系（替代 Neo4j RELATION 边的主存） |
| `t_category` | 阵营字典（蜀魏吴 / 贾家王家 / 天罡地煞 / 取经天庭） |
| `t_relation_synonym` | 关系同义词字典（哥哥→兄弟、老婆→妻 等） |
| `t_chapter` | 章节内容 |
| `t_diy_book` | DIY 图谱元数据 |
| `t_rag_chunk` | RAG 文本分块 |
| `t_rag_vocabulary` | RAG 词汇表（TF-IDF 索引） |
| `t_kgqa_history` | 问答历史 |
| `t_agent_analysis` | Multi-Agent 分析记录 |
| `t_report` | 报告记录 |
| `t_text2sql_log` | Text2SQL 调用日志 |

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.x
- Redis 7.x
- RabbitMQ 3.12+
- Neo4j 5.x（可选，弱化使用）
- Maven 3.8+

### 配置

1. 创建数据库（启动时会自动执行 `schema.sql` + `data.sql`）：

```bash
mysql -u root -p -e "CREATE DATABASE classicsage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

2. 修改 `src/main/resources/application-dev.yml` 中的中间件连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/classicsage
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
  rabbitmq:
    host: localhost
    username: guest
    password: guest
  neo4j:
    uri: bolt://localhost:7687
    authentication:
      username: neo4j
      password: your_neo4j_password
```

3. 配置 DeepSeek API Key（必填，AI 能力依赖）：

```yaml
classicsage:
  deepseek:
    api-key: your_deepseek_api_key
```

### 启动

```bash
mvn spring-boot:run
```

或打包后启动：

```bash
mvn clean package -DskipTests
java -jar target/classicsage-platform.jar
```

服务启动后访问 `http://localhost:8080`。

### 关键 API

| 端点 | 说明 |
|------|------|
| `GET /api/book/list` | 列出所有书籍 |
| `GET /api/{book}/relation/all` | 获取某部书的全部关系图 |
| `POST /api/{book}/kgqa` | 智能问答（Text2SQL） |
| `POST /api/diy/upload` | 上传 TXT 生成 DIY 图谱 |
| `POST /api/diy/search` | 输入书名生成 DIY 图谱 |
| `POST /api/agent/analyze` | Multi-Agent 同步分析 |
| `POST /api/agent/analyze/stream` | Multi-Agent 流式分析（SSE） |
| `GET /api/report/analyze/{ownerKey}` | 图谱统计分析 |
| `POST /api/report/download` | 报告下载（MD/TXT/DOCX） |

## 特色设计

- **Text2SQL 智能问答** — DeepSeek 自动转换中文问法为 MySQL 查询，支持 12 种自然语言问法模式（A的X是谁/A和B什么关系/列出X阵营的人 等）
- **Multi-Agent 流式协作** — 1 个 LLM × 4 个 System Prompt 模拟多 Agent，SSE 协议实时推送
- **RAG 中文检索** — 自实现 TF-IDF + 字符 bigram 分词，无需依赖 Lucene/HanLP
- **统一图数据格式** — `GraphData{data, links}` 兼容前端 D3/ECharts 力导图原生格式
- **异步 + 分布式锁** — RAG 构建、Agent 任务、Neo4j 同步全异步化，Redisson 防并发冲突
- **报告多格式导出** — POI 实现 DOCX 表格、Markdown、纯文本三种格式，支持中文文件名 RFC 5987 编码

## 许可证

本项目仅供参考学习使用。

软件著作权归 尤赠贺、李盼达、王舜 所有。

## 注意

本项目开发周期为 2026 年 1 月至 2026 年 3 月，于2026年5月开源至GitHub。
