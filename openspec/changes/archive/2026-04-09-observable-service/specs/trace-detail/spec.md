## ADDED Requirements

### Requirement: Trace 详情查询
系统 SHALL 提供 Trace 详情查询功能，展示完整的 Span 树形结构。

#### Scenario: 查看 Trace 详情
- **WHEN** 用户点击 Trace 列表中的某一行
- **THEN** 系统显示 Trace 详情页，包含完整的 Span 树形结构

#### Scenario: Span 树形展开/收起
- **WHEN** 用户点击 Span 节点的展开/收起按钮
- **THEN** 系统展开或收起该 Span 的子 Span 节点

#### Scenario: 显示 Trace 元数据
- **WHEN** 用户查看 Trace 详情
- **THEN** 系统显示 Trace 的元数据（app_name、status、total_latency、token 用量等）

#### Scenario: 显示 Span 概览
- **WHEN** 用户查看 Trace 详情
- **THEN** 系统显示每个 Span 的名称、类型、耗时、状态

#### Scenario: 关联原始 Trace 数据
- **WHEN** 用户点击"查看原始数据"按钮
- **THEN** 系统显示该 Trace 的完整 JSON 数据
