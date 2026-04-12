# 工作流字段说明

本文档说明 `agentsTeam/workflows/workflows.yaml` 和 `agentsTeam/workflows/trigger.yaml` 中的常用字段。

## 1. workflows.yaml 结构

### root

- `workflows`：工作流定义集合
- `state_management`：运行时状态管理配置
- `error_handling`：错误处理策略

### workflow 定义

每个工作流对象通常包含以下字段：

- `name`：工作流名称
- `description`：工作流描述
- `trigger`：触发条件和输入 schema
- `stages`：执行阶段列表
- `completion`：完成条件和输出定义

### trigger

- `type`：触发类型，例如 `new_requirement`、`bug_report`、`quick_task`
- `input_schema`：输入字段验证规则
  - `required`：必填字段列表
  - `properties`：字段类型和描述

### stages

每个阶段对象包含：

- `stage`：阶段标识
- `agent`：执行该阶段的 Agent
- `description`：阶段说明
- `type`：可选，手动阶段提示（如 `manual`）
- `trigger`：可选，阶段触发条件
- `inputs`：阶段输入字段列表
- `outputs`：阶段输出字段列表
- `timeout`：阶段超时时间（秒）
- `retry`：重试次数
- `loop_condition`：可选，循环执行条件
  - `check`：检查条件
  - `max_iterations`：最大迭代次数
  - `on_true`：条件为真时的行动
- `actions`：归档阶段等可执行动作列表

### completion

- `conditions`：完成判断表达式
- `outputs`：最终输出字段

## 2. trigger.yaml 结构

### trigger_types

定义触发源和触发方式：

- `automatic`：文件监听、Webhook、调度、消息队列
- `manual`：CLI、API、交互式输入

### trigger_rules

规则引擎用于将输入映射到工作流：

- `condition`：规则条件表达式
- `action.workflow`：匹配后要执行的工作流
- `params`：可选参数

常见规则示例：

- `priority == 'critical'` → `standard_dev_flow`
- `type == 'bug_report' and severity == 'critical'` → `bug_fix_flow`
- `complexity == 'low'` → `quick_task_flow`
- 默认规则 `true` → `standard_dev_flow`

### input_preprocessing

输入预处理通常包括：

- `parse_input`：根据数据格式解析需求
- `validate_input`：验证必填字段和格式
- `enrich_context`：补充项目/代码上下文

### output_postprocessing

输出后处理通常包括：

- `format_output`：格式化结果为 Markdown 或 JSON
- `notify_stakeholders`：发送通知
- `archive_results`：保存执行产物

## 3. 使用建议

- 所有 `Agent` 名称必须与 `workflow` 中引用一致。
- `input_schema` 中定义的字段应与 `requirements/template.yaml` 保持一致。
- 若触发规则依赖 `type` 或 `severity`，确保输入文档中包含相应字段。
- 手动阶段如 `implementation_review` 应明确 `required_actions` 和 `notification` 设置。

## 4. 典型字段说明

### requirement

用户提交的需求对象，包含 `title`、`description`、`priority`、`type`、`severity`、`complexity`、`context` 等。

### specification

需求分析后的技术规格说明，用于指导开发。

### task_list

任务拆解清单，通常包括任务 ID、描述、负责人、依赖关系和受影响文件。

### affected_files

变更文件清单，需包含完整路径，用于后续开发、审核和归档。

### review_status

实施审查结果，通常为 `approved` / `rejected` / `needs_changes`。

### approval_status

代码审核结果，同样建议使用 `approved` / `needs_changes` / `rejected`。

### archive_path

归档目录路径，工作流完成后生成。
