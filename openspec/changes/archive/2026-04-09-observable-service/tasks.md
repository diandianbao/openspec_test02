## 1. 后端项目搭建

- [x] 1.1 创建 observable-service 项目骨架（Spring Boot 3.4.5）
- [x] 1.2 配置 pom.xml 依赖（MyBatis-Plus、PostgreSQL、SpringDoc 等）
- [x] 1.3 配置 application.yml（环境变量注入、数据库连接）
- [x] 1.4 创建 OpenAPI 配置类
- [x] 1.5 配置 Logback JSON 日志

## 2. 数据层实现

- [x] 2.1 创建 Trace 实体类（Trace.java）
- [x] 2.2 创建 Span 实体类（Span.java）
- [x] 2.3 创建 TraceMapper 接口
- [x] 2.4 创建 SpanMapper 接口
- [x] 2.5 配置 MyBatis-Plus 分页插件

## 3. 服务层实现

- [x] 3.1 创建 TraceService 接口和实现
- [x] 3.2 实现 Trace 列表查询（分页、过滤、排序）
- [x] 3.3 实现 Trace 详情查询（包含 Span 树形结构）
- [x] 3.4 实现 Span 详情查询
- [x] 3.5 实现 Observations 查询（按类型过滤）

## 4. 控制器层实现

- [x] 4.1 创建 TraceController
- [x] 4.2 实现 GET /api/observable/traces 接口
- [x] 4.3 实现 GET /api/observable/traces/{traceId} 接口
- [x] 4.4 实现 GET /api/observable/spans/{spanId} 接口
- [x] 4.5 实现 GET /api/observable/observations 接口
- [x] 4.6 添加 OpenAPI 注解

## 5. 数据传输对象

- [x] 5.1 创建 TraceDTO
- [x] 5.2 创建 SpanDTO
- [x] 5.3 创建 TraceListResponse（分页响应）
- [x] 5.4 创建统一响应格式 Result<T>

## 6. 前端项目搭建

- [x] 6.1 创建前端路由配置（/observable/traces、/observable/traces/:id）
- [x] 6.2 创建 API 模块（observable.ts）
- [x] 6.3 创建类型定义（trace.d.ts、span.d.ts）

## 7. Traces 列表页实现

- [x] 7.1 创建 TraceList.vue 页面组件
- [x] 7.2 实现 Trace 表格展示（Element Plus Table）
- [x] 7.3 实现分页功能
- [x] 7.4 实现排序功能
- [x] 7.5 实现时间范围选择器

## 8. 过滤组件实现

- [x] 8.1 创建 TraceFilter.vue 组件
- [x] 8.2 实现 Environment 过滤
- [x] 8.3 实现 Trace Name 过滤
- [x] 8.4 实现 User ID 过滤
- [x] 8.5 实现 Session ID 过滤
- [x] 8.6 实现清除过滤功能

## 9. Trace 详情页实现

- [x] 9.1 创建 TraceDetail.vue 页面组件
- [x] 9.2 创建 SpanTree.vue 树形组件
- [x] 9.3 实现 Span 展开/收起功能
- [x] 9.4 创建 SpanDetail.vue 详情面板
- [x] 9.5 实现 input/output 格式化展示
- [x] 9.6 实现 Metadata 展示

## 10. Observations 页面实现

- [x] 10.1 创建 ObservationsView.vue 页面组件
- [x] 10.2 实现按类型过滤
- [x] 10.3 实现搜索功能

## 11. 集成测试

- [x] 11.1 配置测试数据库连接
- [x] 11.2 编写 Trace 查询 API 单元测试
- [x] 11.3 编写 Span 查询 API 单元测试
- [x] 11.4 前后端联调测试
- [x] 11.5 UI 测试和优化

## 12. 部署和文档

- [x] 12.1 创建 Dockerfile
- [x] 12.2 更新 docker-compose.yml
- [x] 12.3 编写 API 文档（Swagger）
- [x] 12.4 编写用户操作手册
