# AI 运营平台架构规范

## 1. 整体架构

### 1.1 系统边界与开发范围

```mermaid
graph TB
    subgraph "外部系统【不在开发范围内】"
        AIApp[AI应用]
        Otel[Otel Collector]
        Flink[Flink算子]
        DataStoreDB[数据底座<br/>第三方数据库服务]
    end

    subgraph "当前开发范围【业务服务层】"
        DataStoreAPI[数据底座服务<br/>datastore-service<br/>查询API封装]
        Dashboard[看板服务<br/>dashboard-service]
        Observable[可观测服务<br/>observable-service]
        Evaluation[评估服务<br/>evaluation-service]
        Badcase[Badcase分析服务<br/>badcase-service]
    end

    subgraph "存储层【当前开发范围内】"
        PG[(PostgreSQL)]
        Redis[(Redis)]
    end

    subgraph "前端【当前开发范围内】"
        Web[Web管理端]
    end

    AIApp -->|上报trace| Otel
    Otel -->|推送数据| Flink
    Flink -->|写入| DataStoreDB
    
    DataStoreAPI -->|查询| DataStoreDB
    Observable --> DataStoreAPI
    Evaluation --> DataStoreAPI
    Dashboard --> DataStoreAPI
    
    Evaluation --> Badcase
    Badcase --> PG
    Dashboard --> Badcase
    Dashboard --> Evaluation
    Dashboard --> Observable
    
    Web -->|访问| Dashboard
    Web -->|访问| Observable
    Web -->|访问| Evaluation
    Web -->|访问| Badcase
```

### 1.2 数据采集链路（外部系统）

数据采集链路 **不在当前开发范围内**，由外部系统完成：

```mermaid
flowchart LR
    AIApp[AI应用] -->|Otel SDK<br/>埋点上报| Otel[Otel<br/>Collector]
    Otel -->|转发| Flink[Flink<br/>实时计算]
    Flink -->|写入| DS[数据底座<br/>第三方数据库]
    
    style AIApp fill:#f9f,stroke:#333,stroke-width:2px
    style Otel fill:#f9f,stroke:#333,stroke-width:2px
    style Flink fill:#f9f,stroke:#333,stroke-width:2px
    style DS fill:#f9f,stroke:#333,stroke-width:2px
```

**外部系统说明**：

| 组件 | 说明 | 负责方 |
|-----|------|-------|
| AI应用 | 产生AI调用数据的业务应用 | 业务团队 |
| Otel Collector | 采集并转发Trace/Span数据 | 基础设施团队 |
| Flink算子 | 解析、转换、写入数据底座 | 数据团队 |
| 数据底座数据库 | 第三方托管数据库服务 | 外部服务商 |

### 1.3 业务服务层架构（当前开发范围）

```mermaid
graph TB
    subgraph "业务服务层"
        DS[数据底座服务<br/>datastore-service<br/>8081]
        OBS[可观测服务<br/>observable-service<br/>8082]
        EVAL[评估服务<br/>evaluation-service<br/>8083]
        BAD[Badcase服务<br/>badcase-service<br/>8084]
        DASH[看板服务<br/>dashboard-service<br/>8085]
    end

    subgraph "数据存储"
        ExtDB[外部数据底座<br/>Trace/Span数据]
        PG[(PostgreSQL<br/>业务数据)]
        Redis[(Redis<br/>缓存)]
    end

    DS -->|查询| ExtDB
    OBS --> DS
    EVAL --> DS
    DASH --> DS
    DASH --> BAD
    DASH --> EVAL
    EVAL --> BAD
    
    BAD --> PG
    EVAL --> PG
    DASH --> Redis
```

### 1.4 数据流向图

```mermaid
flowchart LR
    subgraph "数据采集【外部】"
        A1[AI应用]
        A2[Otel Collector]
        A3[Flink算子]
    end

    subgraph "数据存储"
        B1[数据底座<br/>Trace/Span]
        B2[PostgreSQL<br/>业务数据]
    end

    subgraph "数据消费【当前开发】"
        C1[可观测服务]
        C2[评估服务]
        C3[看板服务]
    end

    subgraph "问题处理【当前开发】"
        D1[Badcase服务]
    end

    A1 -->|上报| A2
    A2 -->|转发| A3
    A3 -->|写入| B1
    
    B1 -->|查询| C1
    B1 -->|查询| C2
    B1 -->|聚合| C3
    C2 -->|判定结果| B2
    C2 -->|确认badcase| D1
    D1 -->|记录| B2
    C3 -->|待办| D1
```

### 1.5 服务职责说明

| 服务名称 | 端口 | 职责说明 |
|---------|------|---------|
| datastore-service | 8081 | 封装数据底座查询API，提供Trace/Span数据查询接口 |
| observable-service | 8082 | 调用链可视化、RAG流程展示、工具调用展示、reranker排序展示 |
| evaluation-service | 8083 | 自动评估(AI分析)、人工评估入口、评估规则配置、badcase判定 |
| badcase-service | 8084 | Badcase记录管理、问题分类、处理流程、关联原始数据 |
| dashboard-service | 8085 | 指标大屏、待办事项、实时数据刷新 |

### 1.6 服务间调用关系

```mermaid
graph LR
    subgraph "数据流向"
        ExtDB[外部数据底座] --> DS[数据底座服务]
        DS --> OBS[可观测服务]
        DS --> EVAL[评估服务]
        DS --> DASH[看板服务]
        
        EVAL --> BAD[Badcase服务]
        BAD --> DASH
    end
```

## 2. 后端技术栈

### 2.1 核心技术

| 技术 | 版本 | 说明 |
|-----|------|-----|
| Java | 21 (LTS) | 开发语言 |
| Spring Boot | 3.4.5 | 基础框架 |
| Spring MVC | 6.x | Web 框架（非 WebFlux） |
| MyBatis | 3.0.4 | 数据访问层 |
| MyBatis-Plus | 3.5.7 | ORM 框架 |
| PostgreSQL Driver | 42.7.3 | PostgreSQL 驱动 |
| Redis | - | 缓存 |
| Lombok | 1.18.36 | 代码生成 |
| MapStruct | 1.6.3 | 对象映射 |
| SpringDoc OpenAPI | 2.8.0 | OpenAPI 文档 |
| Jackson | 2.18.0 | JSON 处理 |
| Spring Boot Starter Validation | - | 参数校验 |

### 2.2 开发工具

| 工具 | 版本 | 说明 |
|-----|------|-----|
| Maven | 3.9+ | 项目构建 |
| IDEA | 2024.1+ | 开发 IDE |

## 3. 前端技术栈

| 技术 | 版本 | 说明 |
|-----|------|-----|
| Vue | 3.5.x | 框架 |
| Vite | 6.x | 构建工具 |
| Element Plus | 2.9.x | UI 组件库 |
| Vue Router | 4.x | 路由 |
| Pinia | 2.x | 状态管理 |
| Axios | 1.7.x | HTTP 客户端 |
| TypeScript | 5.x | 开发语言 |

## 4. 各服务详细设计

### 4.1 数据底座服务 (datastore-service)

**核心职责**：封装外部数据底座的查询接口，为业务服务层提供统一的 Trace/Span 数据查询能力

```mermaid
graph TB
    subgraph "数据底座服务【当前开发】"
        API[REST API]
        QueryService[查询服务]
        CacheService[缓存服务]
    end

    subgraph "外部系统"
        ExtDB[数据底座<br/>第三方数据库]
    end

    subgraph "存储层"
        Redis[(Redis<br/>查询缓存)]
    end

    subgraph "调用方"
        OBS[可观测服务]
        EVAL[评估服务]
        DASH[看板服务]
    end

    OBS -->|查询Trace/Span| API
    EVAL -->|查询Trace/Span| API
    DASH -->|聚合统计| API
    
    API --> QueryService
    QueryService -->|SQL查询| ExtDB
    QueryService --> CacheService
    CacheService --> Redis
```

**核心功能**：
- 封装外部数据底座的查询接口
- 提供 Trace 查询（按trace_id、app_name、时间范围等）
- 提供 Span 查询（按trace_id、type、时间范围等）
- 提供聚合统计接口（调用量、Token消耗、延迟分布等）
- 查询结果缓存（高频查询场景）
- 为其他业务服务提供统一的数据访问层

**说明**：
- Trace/Span 数据的**写入**由外部 Flink 算子完成，不在当前开发范围
- 本服务仅提供**查询**能力，负责封装外部数据库的访问接口

**数据模型（外部数据底座）**：

以下为外部数据底座中由 Flink 算子写入的表结构，供查询参考：

数据底座核心包含两个表：`trace`（完整调用链）和 `span`（中间调用环节）。

```sql
-- 调用链（Trace）：表示一次完整的AI调用过程
CREATE TABLE trace (
    id BIGINT PRIMARY KEY,
    trace_id VARCHAR(64) NOT NULL UNIQUE,
    app_name VARCHAR(128) NOT NULL,
    input TEXT NOT NULL,
    output TEXT,
    token_input INT DEFAULT 0,
    token_output INT DEFAULT 0,
    total_latency_ms BIGINT,
    status VARCHAR(16) NOT NULL,
    error_message TEXT,
    metadata JSONB,
    started_at TIMESTAMP NOT NULL,
    ended_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_trace_app_name ON trace(app_name);
CREATE INDEX idx_trace_status ON trace(status);
CREATE INDEX idx_trace_started_at ON trace(started_at);

-- 调用环节（Span）：表示调用链中的每个中间步骤
CREATE TABLE span (
    id BIGINT PRIMARY KEY,
    trace_id VARCHAR(64) NOT NULL,
    span_id VARCHAR(64) NOT NULL,
    parent_span_id VARCHAR(64),
    type VARCHAR(32) NOT NULL,
    name VARCHAR(128),
    input TEXT,
    output TEXT,
    token_input INT DEFAULT 0,
    token_output INT DEFAULT 0,
    latency_ms BIGINT,
    status VARCHAR(16) NOT NULL,
    error_message TEXT,
    metadata JSONB,
    started_at TIMESTAMP NOT NULL,
    ended_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_span_trace_id ON span(trace_id);
CREATE INDEX idx_span_type ON span(type);
CREATE INDEX idx_span_started_at ON span(started_at);
```

**Span类型枚举**：

| 类型 | 说明 |
|-----|------|
| LLM | 大模型调用（Chat/Completion） |
| EMBEDDING | 文本向量化 |
| RETRIEVAL | 文档检索（从向量库/数据库检索） |
| RERANK | 检索结果重排序 |
| RAG | RAG完整流程（检索+生成） |
| TOOL | 工具/API调用 |
| AGENT | Agent规划或执行步骤 |
| MEMORY | 记忆管理（对话历史存取） |
| GUARDRAIL | 安全护栏（输入/输出过滤检查） |
| ROUTER | 路由分发（意图识别后的路由） |
| PLANNER | Agent规划阶段 |
| CHAIN | 链式调用（Pipeline中的某个环节） |
| CUSTOM | 自定义类型 |

**Span嵌套关系示意**：

```
Trace (完整调用)
├── Span (RAG)
│   ├── Span (EMBEDDING) - query向量化
│   ├── Span (RETRIEVAL) - 检索文档
│   ├── Span (RERANK) - 重排序
│   └── Span (LLM) - 生成回答
├── Span (TOOL) - 调用外部工具
├── Span (AGENT)
│   ├── Span (PLANNER) - 规划下一步
│   ├── Span (TOOL) - 执行工具
│   └── Span (LLM) - 总结结果
└── Span (GUARDRAIL) - 输出安全检查
```

### 4.2 可观测服务 (observable-service)

**核心职责**：展示 AI 应用的调用链和交互过程

```mermaid
graph TB
    subgraph "可观测服务"
        TraceViewer[调用链查看]
        RAGViewer[RAG流程展示]
        ToolViewer[工具调用展示]
        StatsService[统计服务]
    end

    subgraph "数据来源"
        DS[数据底座服务]
    end

    subgraph "前端展示"
        WebTrace[调用链可视化]
        WebRAG[RAG流程图]
        WebStats[统计图表]
    end

    DS --> TraceViewer
    DS --> RAGViewer
    DS --> StatsService
    TraceViewer --> WebTrace
    RAGViewer --> WebRAG
    StatsService --> WebStats
```

**核心功能**：
- 调用链详情查看（时间线展示）
- RAG 流程可视化（query → 检索 → rerank → 生成）
- 工具调用链展示
- 统计分析
  - 日调用量趋势
  - Token 消耗统计
  - 响应延迟分布
  - 成功率/失败率
  - 各模型调用占比

### 4.3 评估服务 (evaluation-service)

**核心职责**：对上报数据进行分析，判断是否为 badcase

```mermaid
graph TB
    subgraph "评估服务"
        TaskManager[任务管理]
        AIEvaluator[AI评估器]
        ManualEvaluator[人工评估入口]
        RuleEngine[规则引擎]
    end

    subgraph "数据来源"
        DS[数据底座服务]
    end

    subgraph "输出"
        BAD[Badcase服务]
        Result[评估结果]
    end

    DS -->|获取待评估数据| TaskManager
    TaskManager --> AIEvaluator
    TaskManager --> ManualEvaluator
    AIEvaluator --> RuleEngine
    ManualEvaluator --> Result
    AIEvaluator --> Result
    Result -->|确认badcase| BAD
```

**核心功能**：
- 自动评估
  - 调用大模型分析调用记录
  - 基于规则判断（延迟超时、token异常、错误响应等）
  - 输出评估结果和置信度
- 人工评估
  - 待评估队列
  - 人工标注界面
  - 评估历史记录
- 评估规则配置
  - 规则模板管理
  - 规则优先级

**数据模型**：
```sql
-- 评估任务
CREATE TABLE evaluation_task (
    id BIGINT PRIMARY KEY,
    trace_id VARCHAR(64) NOT NULL,
    task_type VARCHAR(16) NOT NULL,  -- AUTO/MANUAL
    status VARCHAR(16) NOT NULL,     -- PENDING/RUNNING/COMPLETED
    priority INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

-- 评估结果
CREATE TABLE evaluation_result (
    id BIGINT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    trace_id VARCHAR(64) NOT NULL,
    is_badcase BOOLEAN NOT NULL,
    confidence DECIMAL(3,2),  -- 置信度 0-1
    reason TEXT,
    category VARCHAR(64),     -- badcase分类
    evaluator VARCHAR(64),   -- AI / 用户名
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 4.4 Badcase分析服务 (badcase-service)

**核心职责**：管理 badcase 的发现、追踪和处理

```mermaid
graph TB
    subgraph "Badcase服务"
        RecordManager[记录管理]
        ProcessManager[流程管理]
        AnalysisService[分析统计]
    end

    subgraph "数据来源"
        EVAL[评估服务]
        DS[数据底座服务]
    end

    subgraph "流程状态"
        S1[新建]
        S2[待分配]
        S3[处理中]
        S4[待验证]
        S5[已关闭]
    end

    EVAL -->|确认badcase| RecordManager
    DS -->|关联原始数据| RecordManager
    RecordManager --> ProcessManager
    ProcessManager --> S1 --> S2 --> S3 --> S4 --> S5
    RecordManager --> AnalysisService
```

**核心功能**：
- Badcase 记录管理
  - 记录创建、编辑、删除
  - 关联原始调用数据
  - 问题分类与标签
- 处理流程
  - 新建 → 待分配 → 处理中 → 待验证 → 已关闭
  - 处理人分配
  - 处理意见记录
  - 状态流转历史
- 分析统计
  - badcase 趋势分析
  - 问题分类统计
  - 处理效率统计

**数据模型**：
```sql
-- Badcase记录
CREATE TABLE badcase_record (
    id BIGINT PRIMARY KEY,
    trace_id VARCHAR(64) NOT NULL,
    title VARCHAR(256) NOT NULL,
    description TEXT,
    category VARCHAR(64),
    severity VARCHAR(16),  -- LOW/MEDIUM/HIGH/CRITICAL
    status VARCHAR(16) NOT NULL DEFAULT 'NEW',
    assignee VARCHAR(64),
    creator VARCHAR(64) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    closed_at TIMESTAMP
);

-- 处理历史
CREATE TABLE badcase_history (
    id BIGINT PRIMARY KEY,
    badcase_id BIGINT NOT NULL,
    action VARCHAR(32) NOT NULL,  -- CREATE/ASSIGN/COMMENT/CLOSE/REOPEN
    from_status VARCHAR(16),
    to_status VARCHAR(16),
    operator VARCHAR(64) NOT NULL,
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 4.5 看板服务 (dashboard-service)

**核心职责**：展示运营指标和待办事项

```mermaid
graph TB
    subgraph "看板服务"
        MetricsCollector[指标收集]
        TodoManager[待办管理]
        RealtimePush[实时推送]
    end

    subgraph "数据来源"
        DS[数据底座服务]
        OBS[可观测服务]
        BAD[Badcase服务]
        EVAL[评估服务]
    end

    subgraph "前端展示"
        Metrics[指标大屏]
        Todo[待办列表]
    end

    DS -->|聚合查询| MetricsCollector
    OBS -->|统计数据| MetricsCollector
    BAD -->|待处理| TodoManager
    EVAL -->|待评估| TodoManager
    
    MetricsCollector --> Metrics
    TodoManager --> Todo
    RealtimePush --> Metrics
    RealtimePush --> Todo
```

**核心功能**：
- 指标大屏
  - AI 调用量趋势图
  - Token 消耗统计
  - 响应延迟分布
  - 成功率/失败率
  - Badcase 数量趋势
  - 各模型调用占比
- 待办事项
  - 待处理 Badcase 数量
  - 待评估任务数量
  - 超时告警
- 实时刷新
  - WebSocket 推送
  - 定时轮询

## 5. 配置管理规范

### 5.1 环境变量

所有配置必须通过环境变量注入：

```bash
# 数据库
SPRING_DATASOURCE_URL=jdbc:postgresql://${POSTGRES_HOST:localhost}:${POSTGRES_PORT:5432}/${POSTGRES_DATABASE:ai_platform}
SPRING_DATASOURCE_USERNAME=${POSTGRES_USERNAME:postgres}
SPRING_DATASOURCE_PASSWORD=${POSTGRES_PASSWORD:password}

# Redis
SPRING_DATA_REDIS_HOST=${REDIS_HOST:localhost}
SPRING_DATA_REDIS_PORT=${REDIS_PORT:6379}

# 应用
SERVER_PORT=${SERVER_PORT:8080}
SPRING_PROFILES_ACTIVE=${SPRING_PROFILES_ACTIVE:dev}
APPLICATION_NAME=${APPLICATION_NAME:ai-platform-service}
```

## 6. 日志规范

### 6.1 结构化日志

所有服务使用 JSON 格式结构化日志：

```xml
<appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
    <encoder class="com.aiplatform.common.log.JsonEncoder"/>
</appender>
```

### 6.2 日志字段

| 字段 | 类型 | 说明 |
|-----|------|-----|
| timestamp | String | 时间戳 |
| level | String | 日志级别 |
| message | String | 日志消息 |
| traceId | String | 链路ID |
| application | String | 应用名 |

## 7. OpenAPI 规范

所有服务自动生成 OpenAPI 文档：

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.8.0</version>
</dependency>
```

访问地址：
- Swagger UI: `/swagger-ui.html`
- OpenAPI JSON: `/v3/api-docs`

## 8. 项目目录结构

```
ai-platform/
├── pom.xml
├── docker-compose.yml
├── services/
│   ├── datastore-service/
│   ├── observable-service/
│   ├── evaluation-service/
│   ├── badcase-service/
│   └── dashboard-service/
├── common/
│   ├── common-core/
│   ├── common-redis/
│   └── common-swagger/
└── docs/
```

## 9. 统一响应格式

```java
@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;
    private Long timestamp;
    private String traceId;
}

@Data
public class PageResult<T> {
    private List<T> records;
    private Long total;
    private Long pageNum;
    private Long pageSize;
}
```

## 10. Docker 部署

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
      POSTGRES_DB: ai_platform
    ports:
      - "5432:5432"

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"

  datastore-service:
    build: ./services/datastore-service
    ports:
      - "8081:8081"
    depends_on:
      - postgres
      - redis
```

