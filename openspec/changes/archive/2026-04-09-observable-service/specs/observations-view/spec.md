## ADDED Requirements

### Requirement: Observations 视图
系统 SHALL 提供 Observations 视图，按 Span 类型展示统计数据。

#### Scenario: 查看 Observations 列表
- **WHEN** 用户点击"Observations"标签页
- **THEN** 系统显示 Span 列表，按时间倒序排列

#### Scenario: 按类型过滤 Observations
- **WHEN** 用户选择 Span 类型（如 LLM、TOOL、RERANK 等）
- **THEN** 系统只显示该类型的 Span

#### Scenario: 查看 Observation 详情
- **WHEN** 用户点击某个 Observation
- **THEN** 系统显示该 Span 的详细信息（同 Span 详情）

#### Scenario: Observations 统计
- **WHEN** 用户查看 Observations 页面
- **THEN** 系统显示各类型 Span 的数量统计

#### Scenario: Observations 搜索
- **WHEN** 用户在搜索框输入关键词
- **THEN** 系统过滤显示匹配的 Observation（支持按 name、input、output 搜索）
