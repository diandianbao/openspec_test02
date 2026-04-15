## ADDED Requirements

### Requirement: Trace 多维度过滤
系统 SHALL 提供多维度过滤功能，支持 Environment、Trace Name、User ID、Session ID、时间范围等过滤条件。

#### Scenario: 按 Environment 过滤
- **WHEN** 用户选择 Environment（如 default、production）
- **THEN** 系统只显示该 Environment 下的 Trace

#### Scenario: 按 Trace Name 过滤
- **WHEN** 用户输入或选择 Trace Name
- **THEN** 系统只显示匹配的 Trace

#### Scenario: 按 User ID 过滤
- **WHEN** 用户输入 User ID
- **THEN** 系统只显示该用户的 Trace

#### Scenario: 按 Session ID 过滤
- **WHEN** 用户输入 Session ID
- **THEN** 系统只显示该 Session 的 Trace

#### Scenario: 组合过滤
- **WHEN** 用户设置多个过滤条件（如 Environment + Trace Name + 时间范围）
- **THEN** 系统显示同时满足所有条件的 Trace

#### Scenario: 清除过滤
- **WHEN** 用户点击"Clear all"按钮
- **THEN** 系统清除所有过滤条件，显示默认 Trace 列表

#### Scenario: 过滤条件持久化
- **WHEN** 用户设置过滤条件后刷新页面
- **THEN** 系统保持当前过滤条件
