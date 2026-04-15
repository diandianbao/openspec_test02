# AI 运营平台 - 可观测服务用户操作手册

## 1. 系统简介

可观测服务（Observable Service）是 AI 运营平台的核心组件，用于可视化和分析 AI 应用的调用链数据。参考 Langfuse 的设计，提供直观的 Trace 列表、详情展示和 Observations 统计功能。

### 核心功能
- **Traces 列表**：查看所有 AI 调用链，支持多维度过滤
- **Trace 详情**：可视化展示完整的 Span 树形结构
- **Span 详情**：查看每个环节的 input/output/metadata
- **Observations**：按类型统计和查看所有 Span 数据

---

## 2. 快速开始

### 2.1 开发环境启动

**后端服务**：
```bash
cd services/observable-service
mvn spring-boot:run
```

访问 Swagger 文档：http://localhost:8082/swagger-ui.html

**前端应用**：
```bash
cd web
pnpm install
pnpm dev
```

访问前端界面：http://localhost:3000

### 2.2 Docker 部署

```bash
# 启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

访问地址：
- 前端界面：http://localhost
- 后端 API：http://localhost:8082
- Swagger 文档：http://localhost:8082/swagger-ui.html

---

## 3. 功能使用指南

### 3.1 Traces 列表页

**访问路径**：`/observable/traces`

**功能说明**：
- 显示所有 Trace 记录的列表
- 支持按应用名称、状态、时间范围过滤
- 支持分页和排序

**操作步骤**：

1. **查看 Trace 列表**
   - 默认显示最近 20 条记录
   - 可按需调整每页显示数量（10/20/50/100）

2. **过滤查询**
   - 应用名称：输入应用名称进行搜索
   - 状态：选择 SUCCESS（成功）或 FAILED（失败）
   - 时间范围：选择起止时间
   - 点击"搜索"按钮执行查询
   - 点击"重置"按钮清除所有过滤条件

3. **查看 Trace 详情**
   - 点击 Trace ID 链接或"详情"按钮
   - 跳转到 Trace 详情页

4. **排序**
   - 点击表头"耗时 (ms)"或"开始时间"进行排序
   - 点击可在升序/降序间切换

**界面元素**：
```
┌─────────────────────────────────────────────────────────┐
│  [应用名称输入框] [状态下拉框] [时间范围选择器]         │
│  [搜索] [重置]                                          │
├─────────────────────────────────────────────────────────┤
│ Trace ID    │ 应用名称 │ 状态 │ 耗时 │ Token │ 时间   │
├─────────────────────────────────────────────────────────┤
│ trace-123   │ chatbot  │ ✓    │ 150  │ 10/20 │ 10:00  │
│ trace-456   │ agent    │ ✗    │ 200  │ 15/30 │ 10:05  │
└─────────────────────────────────────────────────────────┘
[ 总数：100  < 1 2 3 ... 10 >  每页：20 条 ]
```

### 3.2 Trace 详情页

**访问路径**：`/observable/traces/{traceId}`

**功能说明**：
- 展示单个 Trace 的完整信息
- 树形展示所有 Span 及其层级关系
- 查看每个 Span 的详细信息

**操作步骤**：

1. **查看 Trace 基本信息**
   - 应用名称、状态、总耗时
   - Token 用量、开始/结束时间

2. **浏览调用链**
   - 左侧显示 Span 树形结构
   - 点击 Span 节点展开/收起子 Span
   - 点击 Span 节点在右侧查看详细信息

3. **查看 Span 详情**
   - 基本信息：类型、名称、状态、耗时
   - Input 标签页：查看输入内容
   - Output 标签页：查看输出内容
   - Metadata 标签页：查看元数据（JSON 格式）
   - Error 标签页：查看错误信息（如果有）

4. **返回上一级**
   - 点击左上角返回按钮回到列表页

**界面布局**：
```
┌──────────────────────────────────────────────────────────┐
│ ← Trace 详情  [trace-123]                                │
├──────────────────────────────────────────────────────────┤
│ Trace 信息                                               │
│ 应用：chatbot │ 状态：SUCCESS │ 耗时：150ms │ Token:10/20│
├───────────────────┬──────────────────────────────────────┤
│ 调用链（左侧）    │ Span 详情（右侧）                     │
│                   │                                      │
│ ▼ LLM             │ Span ID: span-001                    │
│   ├─ RETRIEVAL    │ 类型：LLM                            │
│   └─ RERANK       │ 耗时：100ms                          │
│ ▼ TOOL            │                                      │
│                   │ [Input] [Output] [Metadata] [Error] │
│                   │                                      │
│                   │ {                                    │
│                   │   "input": "用户问题..."             │
│                   │ }                                    │
└───────────────────┴──────────────────────────────────────┘
```

### 3.3 Observations 页面

**访问路径**：`/observable/observations`

**功能说明**：
- 查看所有 Span 记录的列表
- 按 Span 类型过滤和统计
- 支持搜索功能

**操作步骤**：

1. **查看 Observations 列表**
   - 默认显示所有类型的 Span
   - 分页浏览更多记录

2. **按类型过滤**
   - 选择 Span 类型（LLM/TOOL/RAG 等）
   - 列表自动刷新显示过滤结果

3. **搜索**
   - 在搜索框输入关键词
   - 按 Enter 键执行搜索
   - 支持搜索 Span 名称、input/output 内容

4. **查看 Span 详情**
   - 点击"详情"按钮
   - 弹出对话框显示 Span 详细信息

5. **关联 Trace**
   - 点击 Trace ID 链接
   - 跳转到对应的 Trace 详情页

**Span 类型说明**：

| 类型 | 说明 | 标签颜色 |
|-----|------|---------|
| LLM | 大模型调用 | 默认 |
| EMBEDDING | 文本向量化 | 绿色 |
| RETRIEVAL | 文档检索 | 蓝色 |
| RERANK | 重排序 | 橙色 |
| RAG | RAG 完整流程 | 灰色 |
| TOOL | 工具调用 | 绿色 |
| AGENT | Agent 步骤 | 蓝色 |
| MEMORY | 记忆管理 | 橙色 |
| GUARDRAIL | 安全护栏 | 红色 |

---

## 4. 常见问题

### Q1: 如何查看某个 AI 应用的所有调用记录？

**A:** 在 Traces 列表页的"应用名称"过滤框中输入应用名称，点击搜索即可。

### Q2: 如何定位失败的调用？

**A:** 
1. 在 Traces 列表页选择状态为"FAILED"
2. 查看错误提示
3. 点击详情查看具体的 Span 和错误信息

### Q3: 如何查看 RAG 流程的完整链路？

**A:**
1. 在 Traces 列表找到对应的 RAG 调用
2. 进入详情页
3. 在调用链中查看 RETRIEVAL → RERANK → LLM 的完整过程

### Q4: Token 用量如何计算？

**A:** 
- Token Input：请求发送的 Token 数量
- Token Output：响应返回的 Token 数量
- 总用量 = Input + Output

### Q5: 如何导出调用数据？

**A:** 当前版本暂不支持导出功能，可通过 API 接口获取数据：
```bash
curl http://localhost:8082/api/observable/traces?pageNum=1&pageSize=100
```

---

## 5. API 接口说明

### 5.1 获取 Trace 列表

**请求**：
```http
GET /api/observable/traces?pageNum=1&pageSize=20&appName=chatbot&status=SUCCESS
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [...],
    "total": 100,
    "pageNum": 1,
    "pageSize": 20,
    "pages": 5
  }
}
```

### 5.2 获取 Trace 详情

**请求**：
```http
GET /api/observable/traces/{traceId}
```

**响应**：
```json
{
  "code": 200,
  "data": {
    "id": 123,
    "traceId": "trace-xxx",
    "appName": "chatbot",
    "input": "...",
    "output": "...",
    "tokenInput": 10,
    "tokenOutput": 20,
    "totalLatencyMs": 150,
    "status": "SUCCESS",
    "startedAt": "2024-01-01T10:00:00",
    "spans": [...]
  }
}
```

### 5.3 获取 Span 详情

**请求**：
```http
GET /api/observable/spans/{spanId}
```

### 5.4 获取 Observations 列表

**请求**：
```http
GET /api/observable/observations?pageNum=1&pageSize=20&type=LLM
```

---

## 6. 环境变量配置

| 变量名 | 说明 | 默认值 |
|-------|------|--------|
| SERVER_PORT | 服务端口 | 8082 |
| SPRING_PROFILES_ACTIVE | 运行环境 | dev |
| POSTGRES_HOST | PostgreSQL 主机 | localhost |
| POSTGRES_PORT | PostgreSQL 端口 | 5432 |
| POSTGRES_DATABASE | 数据库名 | ai_platform |
| POSTGRES_USERNAME | 数据库用户名 | postgres |
| POSTGRES_PASSWORD | 数据库密码 | postgres |
| REDIS_HOST | Redis 主机 | localhost |
| REDIS_PORT | Redis 端口 | 6379 |

---

## 7. 技术支持

### 7.1 日志查看

**控制台日志**：
```bash
docker-compose logs observable-service
```

**日志文件**：
```bash
# 默认日志路径
/var/log/observable-service/application.log
```

### 7.2 健康检查

```bash
curl http://localhost:8082/actuator/health
```

### 7.3 问题反馈

如遇到问题，请提供以下信息：
1. 问题描述
2. 复现步骤
3. 相关 Trace ID
4. 错误日志

---

## 8. 更新日志

### v1.0.0 (2024-01-01)
- ✅ 初始版本发布
- ✅ Traces 列表和详情
- ✅ Span 树形展示
- ✅ Observations 统计
- ✅ 多维度过滤
- ✅ Docker 部署支持

---

**文档版本**: v1.0.0  
**最后更新**: 2026-04-09
