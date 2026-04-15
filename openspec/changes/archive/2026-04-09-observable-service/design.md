## Context

AI 运营平台需要可观测性能力来监控和分析 AI 应用的运行情况。数据底座已通过 Otel + Flink 链路采集 Trace/Span 数据，当前需要构建可观测服务来展示这些数据。

参考 Langfuse 的 Tracing 界面设计，其核心功能包括：
- Traces 列表：展示调用链列表，支持多维度过滤
- Trace 详情：树形展示 Span 结构，支持展开/收起
- Span 详情：展示 input/output/metadata 等详细信息
- Observations：按类型统计 Span 数据

## Goals / Non-Goals

**Goals:**
- 实现 Trace 列表查询 API，支持分页、过滤、排序
- 实现 Trace 详情查询 API，返回完整 Span 树形结构
- 实现 Span 详情查询 API
- 实现前端 Traces 列表页，支持过滤和搜索
- 实现前端 Trace 详情页，可视化展示调用链
- 与 datastore-service 集成获取数据

**Non-Goals:**
- 数据采集和写入（由外部 Otel+Flink 完成）
- 性能监控和告警（后续迭代）
- 自定义仪表板（属于 dashboard-service 范畴）
- Session 维度的分析（后续迭代）

## Decisions

### 1. 后端技术选型

**决策**: Spring Boot 3.4.5 + Spring MVC + MyBatis-Plus

**理由**:
- 团队熟悉 Spring Boot 技术栈
- Spring MVC 成熟稳定，非 WebFlux 降低复杂度
- MyBatis-Plus 提供便捷的数据库操作
- 符合整体架构规范

**备选方案**: 
- Spring WebFlux：响应式编程适合高并发场景，但增加开发复杂度，当前 QPS 要求不高

### 2. 前端技术选型

**决策**: Vue 3 + Vite + Element Plus + TypeScript

**理由**:
- 符合整体架构规范
- Element Plus 提供丰富的表格和树形组件
- TypeScript 提供类型安全
- 组件化开发便于复用

### 3. API 设计风格

**决策**: RESTful API + OpenAPI 规范

**理由**:
- 符合整体架构规范
- 自动生成 Swagger 文档
- 便于前端调用和调试

**API 路径设计**:
- `GET /api/observable/traces` - Trace 列表
- `GET /api/observable/traces/{traceId}` - Trace 详情
- `GET /api/observable/spans/{spanId}` - Span 详情
- `GET /api/observable/observations` - Observations 列表

### 4. 数据处理策略

**决策**: 可观测服务直接查询 datastore-service，不缓存原始数据

**理由**:
- Trace/Span 数据量大，缓存成本高
- 数据主要由外部系统写入，查询模式以实时为主
- datastore-service 可负责缓存高频查询结果

**备选方案**:
- 可观测服务独立缓存：增加复杂度，收益有限

### 5. 前端组件设计

**决策**: 采用组件化设计，Traces 列表和详情分离

**组件结构**:
- `TraceList.vue`: Trace 列表页
- `TraceDetail.vue`: Trace 详情页
- `SpanTree.vue`: Span 树形展示组件
- `SpanDetail.vue`: Span 详情面板
- `TraceFilter.vue`: 过滤条件组件

## Risks / Trade-offs

| 风险 | 缓解措施 |
|------|----------|
| 数据量大导致查询慢 | 分页查询 + datastore-service 缓存 + 时间范围限制 |
| Span 树形结构复杂 | 前端懒加载，默认展开第一层 |
| 外部数据底座依赖 | 与 datastore-service 团队确认接口规范 |
| 过滤条件性能 | 建立合理索引，限制过滤组合复杂度 |

## Migration Plan

1. **Phase 1**: 后端 API 开发（observable-service）
   - 创建项目骨架
   - 实现 Trace 查询接口
   - 实现 Span 查询接口
   - 生成 OpenAPI 文档

2. **Phase 2**: 前端页面开发
   - 创建页面路由
   - 实现 Traces 列表页
   - 实现 Trace 详情页
   - 实现过滤组件

3. **Phase 3**: 集成测试
   - 联调 datastore-service
   - UI 测试和优化
   - 性能测试

**Rollback**: 新服务独立部署，不影响现有服务，回滚只需下线新服务

## Open Questions

1. 数据底座的表结构是否需要调整？（待与数据团队确认）
2. 过滤条件的性能边界？（待压力测试验证）
3. 是否需要支持导出功能？（后续迭代考虑）
