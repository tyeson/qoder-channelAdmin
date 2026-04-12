---
name: 'requirement-processor'
description:
  'Processes user requirements into structured YAML format and saves to agentsTeam/requirements/ directory, then triggers Agent Team execution. Invoke when user wants to submit a new requirement or
  describes a feature/bug/task request.'
---

# Requirement Processor

This skill processes natural language requirement descriptions and converts them into structured YAML format following the project's template, then triggers the Agent Team workflow.

## When to Invoke

Invoke this skill when:

- User describes a new feature request
- User reports a bug that needs fixing
- User wants to submit a development task
- User mentions "new requirement", "submit requirement", "create task"
- User provides a description of work to be done

## Workflow

### Step 1: Collect Requirement Information

Ask the user for the following information (if not provided):

1. **Title** (required): Brief title for the requirement
2. **Description** (required): Detailed description of the requirement
3. **Priority** (optional): low | medium | high | critical (default: medium)
4. **Type** (optional): feature | bugfix | refactor | documentation (default: feature)
5. **Context** (optional): Related modules, tech stack, constraints
6. **Acceptance Criteria** (optional): Definition of done

### Step 2: Generate YAML File

Create a YAML file following this template:

```yaml
title: <requirement title>
description: |
  <detailed description>
priority: <priority level>
type: <requirement type>
context:
  related_modules:
    - <module 1>
    - <module 2>
  tech_stack:
    - <technology 1>
    - <technology 2>
acceptance_criteria:
  - <criterion 1>
  - <criterion 2>
attachments: []
```

### Step 3: Save to Requirements Directory

1. Generate a filename based on the title (kebab-case) + current date (yyyy-mm-dd)
2. Save the file to `agentsTeam/requirements/<filename>-<date>.yaml`
3. Confirm the file was created successfully

### Step 4: Trigger Agent Team

After saving the requirement file, announce that the Agent Team will be triggered:

```
✅ Requirement saved to: agentsTeam/requirements/<filename>.yaml
🚀 Agent Team workflow triggered!
```

## Example Usage

**User Input:**

> 我需要实现一个用户登录功能，支持用户名密码登录，记住登录状态，登录失败要有提示

**Skill Output:** Creates `agentsTeam/requirements/user-login-feature-2026-04-12.yaml`:

```yaml
title: 用户登录功能
description: |
  实现用户登录功能，包括：
  - 用户名密码登录
  - 记住登录状态
  - 登录失败提示
priority: medium
type: feature
context:
  related_modules: []
  tech_stack: []
acceptance_criteria:
  - 用户可以使用正确的用户名密码登录
  - 记住登录功能正常工作
  - 登录失败显示正确的错误提示
attachments: []
```

## File Naming Convention

Format: `<name>-<yyyy-mm-dd>.yaml`

Rules:

- Convert title to lowercase
- Replace spaces with hyphens
- Remove special characters
- Append current date in yyyy-mm-dd format

Examples:

- "用户登录功能" on 2026-04-12 → `user-login-feature-2026-04-12.yaml`
- "Fix checkout bug" on 2026-04-12 → `fix-checkout-bug-2026-04-12.yaml`
- "API优化" on 2026-04-15 → `api-optimization-2026-04-15.yaml`

## Notes

- Always confirm with user before saving if information is incomplete
- Use Chinese for the YAML content if the user's input is in Chinese
- Include any additional context the user provides
- The Agent Team will automatically pick up the new requirement file
