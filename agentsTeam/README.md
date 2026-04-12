# Trae Dev Agent Team

## 项目概述

这是一个用于需求开发流程的智能代理团队仓库。它包含需求分析、开发、测试、审核、归档等全流程工作流定义，以及触发规则、Agent 配置、需求模板和示例文档。

## 目录结构

- `agent-team.yaml` - 主配置文件，定义调度、触发、执行、输出和归档规则。
- `agents/` - 各角色 Agent 的定义文件，包括能力、提示词和输出 schema。
- `workflows/` - workflow 定义与触发规则。
- `config/` - 额外配置文件，如 Trae 集成、归档设置。
- `docs/` - 体系结构说明、使用示例和字段说明。
  - `docs/quickstart.md`：快速启动指南
  - `docs/agent-flows.md`：Agent 交接流程说明
  - `docs/integration.md`：Trae 集成与通信说明
  - `docs/workflow-fields.md`：工作流字段说明
- `requirements/` - 需求模板与示例需求。
- `archive/` - 归档产物目录。
- `tools/` - 辅助工具配置。

## 关键文件说明

### `agent-team.yaml`

主配置包括：

- `team`：orchestrator 和 agent 列表
- `trigger`：自动/手动触发条件及输入要求
- `execution`：运行模式、超时和重试策略
- `output`：产物格式、目录和日志级别
- `archive`：归档开关、结构和清理策略

### `workflows/workflows.yaml`

定义了三类主要工作流：

- `standard_dev_flow`：标准需求开发流程
- `bug_fix_flow`：Bug 修复流程
- `quick_task_flow`：快速任务流程

已修复：

- `implementation_review` 阶段使用 `reviewer` 角色，而不是 `human_reviewer`。

### `workflows/trigger.yaml`

触发系统定义了：

- 自动触发方式：文件监听、Webhook、定时、消息队列
- 手动触发方式：CLI、API、交互式输入
- 规则引擎：根据 `type`、`severity`、`complexity` 等字段选择工作流

已修复：

- `bug_critical` 规则已匹配 `type == 'bug_report'`。

### `requirements/template.yaml`

需求模板已增强，支持以下字段：

- `title`
- `description`
- `priority`
- `type`
- `severity`
- `complexity`
- `context`
- `acceptance_criteria`
- `attachments`

## 典型使用流程

1. 编写需求文件，放入 `requirements/` 或通过 API/CLI 触发。
2. 触发 `workflows/trigger.yaml` 中定义的规则。
3. 通过 `workflows/workflows.yaml` 执行对应工作流。
4. 产物输出到 `agentsTeam/artifacts/`，归档到 `agentsTeam/archive/`。

## 快速启动

1. 复制 `requirements/template.yaml` 为新需求文件，例如 `requirements/new-feature.yaml`。
2. 填写 `title`、`description`、`priority`、`type`、`severity`、`complexity` 等字段。
3. 将需求保存到 `agentsTeam/requirements/`。
4. 启动 Agent Team，或通过托管平台/CLI 触发任务。
5. 检查 `agentsTeam/artifacts/` 中生成的产物和 `agentsTeam/archive/` 中归档结果。

## Agent 交接流程

当前 Agent 团队按照以下顺序协作：

1. `requirement_analyst`：分析需求，生成 `specification`、`task_list`、`affected_files`、`design`。
2. `reviewer`：对实施方案进行审查，输出 `review_status`、`review_comments` 和 `approved_files`。
3. `developer`：根据审查通过的规格实现代码，输出 `implementation`、`code_changes` 和测试建议。
4. `tester`：验证实现结果，输出 `test_report`、`bugs` 或 `verification_result`。
5. `reviewer`：再次审核代码变更，输出 `review_report` 和 `approval_status`。
6. `orchestrator`：收集产物并归档，生成 `archive_path` 和 `summary`。

更多详细流程见 `docs/agent-flows.md`。

## 需求编写建议

请尽量提供：

- 明确的功能描述
- 期望结果和验收标准
- 相关模块或技术栈上下文
- 优先级、严重程度和复杂度

示例字段：

```yaml
title: 添加用户登录功能
description: |
  需要实现用户名/密码登录、记住登录状态、错误提示。
priority: high
severity: medium
complexity: medium
context:
  related_modules:
    - 用户模块
    - 认证模块
acceptance_criteria:
  - 登录成功后跳转首页
  - 输入错误账号密码时显示提示
```

## 扩展说明

- 新增 Agent 时，请在 `agents/` 目录补充对应配置文件，并在 `agent-team.yaml` 的 `team.agents` 中注册。
- 新增工作流时，请在 `workflows/workflows.yaml` 中添加定义，并视情况更新 `workflows/trigger.yaml` 的规则。
- 归档结构可以在 `config/archive.yaml` 中调整。
- `core/communication.yaml` 定义 Agent 间通信协议、消息类型和状态共享方案。

## 通信协议说明

`core/communication.yaml` 定义了 Agent 团队的运行时通信机制：

- `protocol`：消息传递方式，可支持 `async` 或 `sync`。
- `message_bus`：内部消息总线，用于传递任务分配、结果、查询和通知。
- `shared_state`：集中式状态存储，保存当前任务、产物和上下文。
- `handoff_protocol`：Agent 交接流程，包括预交接、交接和后交接操作。

## 重要注意点

- `Agents` 名称必须与工作流中引用一致。
- 输入字段应与触发规则字段保持一致，如 `type`、`severity`、`complexity`。
- `agent-team.yaml` 中配置值已写为默认选项，避免运行时解析为非值。
