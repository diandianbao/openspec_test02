## Why

为 AI 运营平台提供完整的可观测性能力，使开发和运营团队能够可视化 AI 应用的调用链、分析 RAG 流程、追踪工具调用，从而快速定位问题、优化性能。参考 Langfuse 的 Tracing 界面设计，提供直观的 Trace 列表和详情展示。

## What Changes

- **新增可观测服务后端** (observable-service，端口 8082)
  - REST API 提供 Trace/Span 数据查询能力
  - 支持多维度过滤（时间范围、应用名称、Trace 名称、用户 ID、Session ID 等）
  - 支持分页查询和排序
  - OpenAPI 文档自动生成
- **新增可观测服务前端页面**
  - Traces 列表页：展示所有调用链，支持过滤和搜索
  - Trace 详情页：可视化展示完整的调用链（Span 树形结构）
  - Span 详情面板：展示每个 Span 的 input/output/metadata
  - Observations 页面：按 Span 类型查看统计数据
- **与数据底座服务集成**
  - 调用 datastore-service 查询 Trace/Span 数据
  - 封装统一的数据访问接口

## Capabilities

### New Capabilities

- `trace-list`: Trace 列表查询能力，支持分页、过滤、排序
- `trace-detail`: Trace 详情查询能力，包含完整的 Span 树形结构
- `span-detail`: Span 详情查询能力，包含 input/output/metadata 等完整信息
- `trace-filter`: 多维度过滤能力（Environment、Trace Name、User ID、Session ID、时间范围等）
- `observations-view`: 按类型查看 Span 统计数据

### Modified Capabilities

- `datastore-service`: 需要新增查询接口支持 Trace/Span 的多维度过滤查询

## Impact

- **后端**：新增 observable-service（Spring Boot 3.4.5 + MyBatis-Plus + PostgreSQL）
- **前端**：新增可观测服务页面（Vue 3 + Element Plus）
- **依赖**：依赖 datastore-service 提供查询接口
- **API**：新增 RESTful API，路径前缀 `/api/observable`
- **数据库**：查询外部数据底座的 trace 和 span 表
