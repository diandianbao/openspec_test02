## ADDED Requirements

### Requirement: Span 详情查询
系统 SHALL 提供 Span 详情查询功能，展示 Span 的完整信息。

#### Scenario: 查看 Span 详情
- **WHEN** 用户点击 Span 节点
- **THEN** 系统显示 Span 详情面板，包含 input、output、metadata 等信息

#### Scenario: 查看输入输出
- **WHEN** 用户查看 Span 详情
- **THEN** 系统显示该 Span 的 input 和 output 内容（支持格式化展示）

#### Scenario: 查看元数据
- **WHEN** 用户点击"Metadata"标签
- **THEN** 系统显示该 Span 的 metadata JSON 数据

#### Scenario: 查看 Token 用量
- **WHEN** Span 包含 token 用量信息
- **THEN** 系统显示 token_input 和 token_output

#### Scenario: 查看错误信息
- **WHEN** Span 状态为 FAILED
- **THEN** 系统显示 error_message 内容

#### Scenario: 复制 Span ID
- **WHEN** 用户点击 Span ID 旁的复制按钮
- **THEN** 系统将 Span ID 复制到剪贴板
