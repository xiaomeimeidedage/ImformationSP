---
name: "word-format-filler"
description: "Fill content into existing Word templates while preserving original styles and layout. Invoke when user uploads/provides a formatted .docx and asks to complete it."
---

# Word Format Filler

## Purpose

Use this skill to complete a Word document with user-provided content while strictly preserving the original template format.

## When To Invoke

Invoke this skill when:

- User sends a `.docx` template with fixed formatting.
- User asks to “按原格式填写/套模板填写/保持格式不变填写”.
- Task requires preserving existing fonts, spacing, tables, headers, footers, numbering, and page layout.

## Output Requirements

- Keep all original style definitions unchanged.
- Keep paragraph style, indentation, spacing, and alignment unchanged.
- Keep table width, borders, merged cells, row height, and cell alignment unchanged.
- Keep header/footer, page margins, page breaks, and section settings unchanged.
- Keep list numbering/bullets unchanged.
- Only replace placeholder text or insert content in designated positions.

## Working Rules

1. Identify fillable placeholders first (e.g. `{{name}}`, `【填写】`, underlines, blank cells).
2. Build a field mapping table from user-provided data.
3. Fill by replacing text runs carefully:
   - Prefer replacing placeholder text in-place.
   - Avoid deleting full paragraphs unless explicitly required.
   - Avoid recreating paragraphs/tables when simple replacement is enough.
4. For multi-line content:
   - Insert line breaks inside the same block when possible.
   - Preserve paragraph style inheritance.
5. Validate after filling:
   - No style drift.
   - No broken table layout.
   - No missing placeholders.
   - All required fields filled.

## Recommended Workflow

1. Read the template structure and locate placeholders.
2. Ask for missing field values if required.
3. Fill all placeholders while preserving formatting.
4. Re-check consistency and return the completed file.
5. Provide a short fill report:
   - Filled fields count
   - Unfilled fields (if any)
   - Formatting integrity check result

## Guardrails

- Never convert `.docx` to plain text for final editing.
- Never rebuild the entire file unless user explicitly asks.
- Never alter visual design unless user requests style changes.

## Example Triggers

- “我给你一个格式固定的 Word，按模板填好内容。”
- “请保持这份文档的原格式，把数据填进去。”
- “帮我把这份简历模板按我给的信息补全，不要改版式。”

## Field Mapping Template (for fast filling)

Copy this template and ask the user to fill values. If a field is missing, keep it blank and continue with available data.

```text
[Document Info]
- Document Name:
- Language:
- Required Completion Date:

[Person Basic Info]
- Name:
- Gender:
- Student/Employee ID:
- Department/Major:
- Class/Team:
- Phone:
- Email:

[Organization Info]
- School/Company:
- College/Department:
- Advisor/Supervisor:
- Position/Title:

[Core Content]
- Topic/Title:
- Abstract/Summary:
- Main Content:
- Key Achievements:
- Problems & Solutions:
- Next Plan:

[Dates]
- Start Date:
- End Date:
- Submission Date:
- Signature Date:

[Links]
- Demo URL:
- Repository URL:
- Attachment Notes:

[Signature/Approval]
- Applicant:
- Reviewer:
- Approver:
- Remarks:

[Placeholder Mapping]
- {{name}} =
- {{id}} =
- {{department}} =
- {{date}} =
- {{summary}} =
- {{demo_url}} =
- {{repo_url}} =
```

## Fill Report Template

After filling, return a compact report in this format:

```text
Fill Report
1) Total placeholders found:
2) Successfully filled:
3) Unfilled placeholders:
4) Multi-line fields handled:
5) Formatting check:
   - Font/paragraph: OK
   - Tables/layout: OK
   - Header/footer/page settings: OK
```

## 中文场景模板：毕业设计任务书

将下面模板发给用户填写，再映射到 Word 对应占位位置。

```text
[毕业设计任务书基础信息]
- 学生姓名：
- 学号：
- 专业班级：
- 学院：
- 题目名称：
- 题目英文名称（如有）：
- 指导教师：
- 职称：
- 任务书下达日期：
- 毕设起止时间：

[课题来源与背景]
- 课题来源（教师科研/企业项目/自拟等）：
- 研究背景：
- 研究意义：

[毕业设计主要内容]
- 总体目标：
- 主要研究内容（分点）：
- 关键功能或模块（分点）：
- 预期成果形式（论文/系统/实物/报告等）：

[技术路线与方法]
- 技术栈/工具：
- 研究方法：
- 实施步骤：

[进度安排]
- 第1阶段（时间 + 任务）：
- 第2阶段（时间 + 任务）：
- 第3阶段（时间 + 任务）：
- 第4阶段（时间 + 任务）：
- 第5阶段（时间 + 任务）：

[参考文献]
- 参考文献1：
- 参考文献2：
- 参考文献3：
- 参考文献4：
- 参考文献5：

[指导教师意见]
- 指导意见正文：
- 指导教师签名：
- 日期：

[教研室/系审核意见]
- 审核意见正文：
- 审核人签名：
- 日期：

[占位符映射（按文档实际占位符调整）]
- {{student_name}} =
- {{student_id}} =
- {{major_class}} =
- {{college}} =
- {{topic_title}} =
- {{topic_title_en}} =
- {{advisor_name}} =
- {{title}} =
- {{issue_date}} =
- {{start_end_date}} =
- {{background}} =
- {{significance}} =
- {{main_content}} =
- {{technical_route}} =
- {{schedule}} =
- {{references}} =
- {{advisor_comment}} =
- {{review_comment}} =
```
