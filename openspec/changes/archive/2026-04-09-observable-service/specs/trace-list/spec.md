## ADDED Requirements

### Requirement: Trace 列表查询
系统 SHALL 提供 Trace 列表查询功能，支持分页、排序和基础过滤。

#### Scenario: 查询默认 Trace 列表
- **WHEN** 用户访问 Traces 页面
- **THEN** 系统显示最近 24 小时的 Trace 列表，按时间倒序排列，每页 20 条

#### Scenario: 分页查询
- **WHEN** 用户点击分页控件选择第 N 页
- **THEN** 系统显示第 N 页的 Trace 数据，保持当前过滤条件

#### Scenario: 按时间范围过滤
- **WHEN** 用户选择时间范围（如最近 7 天）
- **THEN** 系统只显示该时间范围内的 Trace

#### Scenario: 按应用名称过滤
- **WHEN** 用户输入应用名称并搜索
- **THEN** 系统只显示该应用的 Trace

#### Scenario: 按 Trace ID 搜索
- **WHEN** 用户输入 Trace ID 进行搜索
- **THEN** 系统显示匹配的 Trace（支持模糊匹配）

#### Scenario: 排序
- **WHEN** 用户点击 Timestamp 列标题
- **THEN** 系统按时间戳升序/降序切换排序
