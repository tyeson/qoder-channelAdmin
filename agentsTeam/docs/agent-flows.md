# Agent 交接流程说明

本文档描述 `Agent Team` 中各 Agent 的职责、输入输出和交接关系。

## 1. 需求分析师（requirement_analyst）

### 主要职责

- 解析用户需求
- 提取需求要点
- 生成技术规格
- 拆解任务
- 列出变更文件清单

### 输入

- requirement
- context

### 输出

- specification
- task_list
- affected_files
- design
- risks

### 交接

- 将输出发送给 `reviewer` 进行实施审查

## 2. 代码审核员（reviewer）

### 主要职责

- 审查实施方案
- 评估任务拆解和变更范围
- 识别风险和遗漏

### 输入

- specification
- task_list
- affected_files

### 输出

- review_status
- review_comments
- approved_files

### 交接

- 若 `approved`：将输出交给 `developer`
- 若 `rejected`：将结果退回 `requirement_analyst` 或要求补充说明

## 3. 开发工程师（developer）

### 主要职责

- 执行开发任务
- 实现功能或修复 Bug
- 生成代码变更和测试方案

### 输入

- specification
- task_list
- approved_files
- fix_plan（Bug 修复场景）

### 输出

- implementation
- code_changes
- tests

### 交接

- 将实现结果交给 `tester` 进行验证

## 4. 测试工程师（tester）

### 主要职责

- 验证实现结果
- 运行测试用例
- 识别残留缺陷

### 输入

- implementation
- specification
- code_changes
- bug_report（Bug 修复场景）

### 输出

- test_report
- bugs
- verification_result

### 交接

- 若发现缺陷：将结果退回 `developer` 修复
- 若通过：将报告交给 `reviewer`

## 5. 归档协调者（orchestrator）

### 主要职责

- 收集开发、测试、审核产物
- 生成归档包
- 清理临时文件
- 输出最终总结

### 输入

- requirement
- specification
- task_list
- code_changes
- test_report
- review_report
- verification_result

### 输出

- archive_path
- summary

## 6. 典型数据流

### 标准开发流程

1. `requirement_analyst` 生成需求分析结果
2. `reviewer` 审查输出并批准变更范围
3. `developer` 完成代码实现
4. `tester` 执行验证
5. `reviewer` 最终审核变更
6. `orchestrator` 归档产物

### Bug 修复流程

1. `developer` 调查 Bug
2. `developer` 修复代码
3. `tester` 验证修复
4. `orchestrator` 归档结果

### 快速任务流程

1. `developer` 执行简易任务
2. `tester` 验证结果
3. `orchestrator` 归档简易任务产物

## 7. 角色接口建议

- 每个 Agent 的输出建议使用标准化字段，便于后续 Agent 消费。
- `affected_files` 应包含完整路径，避免后续执行时路径不明确。
- `review_status`、`approval_status` 应统一为 `approved` / `rejected` / `needs_changes`。
- 交接时记录 `review_comments`、`bugs`、`verification_result`，便于审计与优化。
