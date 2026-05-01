# OA 系统数据库清理报告

## 一、数据库概况

- **数据库名**: oa_system
- **总表数**: 160 张
- **数据库字符集**: utf8mb4 / utf8mb4_unicode_ci
- **主要业务表字符集**: utf8mb4_0900_ai_ci
- **Flowable 表字符集**: utf8mb4_unicode_ci / utf8mb3_bin

## 二、表分类分析

### 1. Flowable 工作流引擎表（共 82 张）

**问题**: Flowable 表全部为空（0条数据），说明工作流引擎已配置但未被实际使用。

**表清单**:
- ACT_* 表: 67 张（BPMN 流程引擎表）
- FLW_* 表: 7 张（Flowable 扩展表）
- DATABASECHANGELOG 表: 8 张（Liquibase 版本控制）

**数据情况**:
- 有少量数据的仅 DATABASECHANGELOG 表（记录迁移版本）
- 所有业务数据表（ACT_HI_*, ACT_RU_* 等）全部为空

**建议**: **保留** - 项目代码中集成了 Flowable，虽然暂未使用，但属于系统架构的一部分。

### 2. OA 业务表（55 张）

#### 有数据的表（32 张）:

| 表名 | 数据量 | 说明 |
|------|--------|------|
| sys_operation_log | 425 | 操作日志 |
| sys_role_permission | 85 | 角色权限关联 |
| sys_permission | 45 | 权限表 |
| sys_user | 24 | 用户表 |
| oa_approval_task | 20 | 审批任务 |
| oa_approval_log | 17 | 审批日志 |
| sys_user_role | 15 | 用户角色关联 |
| sys_position | 15 | 职位表 |
| oa_meeting | 15 | 会议表 |
| oa_file | 14 | 文件表 |
| oa_approval_record | 12 | 审批记录 |
| oa_asset_record | 11 | 资产记录 |
| oa_meeting_attendee | 10 | 会议参会人 |
| oa_form_category | 10 | 表单分类 |
| oa_approval_node | 9 | 审批节点 |
| sys_department | 9 | 部门表 |
| oa_leave_apply | 9 | 请假申请 |
| oa_invoice | 8 | 发票表 |
| oa_schedule | 6 | 日程表 |
| oa_file_version | 6 | 文件版本 |
| sys_role | 5 | 角色表 |
| oa_flow_template | 5 | 流程模板 |
| oa_approval_flow | 5 | 审批流程 |
| oa_meeting_room | 5 | 会议室 |
| sys_config | 5 | 系统配置 |
| oa_form_template | 4 | 表单模板 |
| oa_asset | 4 | 资产表 |
| oa_approval_type | 4 | 审批类型 |
| oa_schedule_category | 4 | 日程分类 |
| oa_task | 3 | 任务表 |
| oa_attendance | 3 | 考勤表 |
| oa_salary | 2 | 薪资表 |
| oa_form_version | 2 | 表单版本 |
| oa_form_log | 2 | 表单日志 |
| oa_form_instance | 2 | 表单实例 |
| oa_form_data_history | 2 | 表单数据历史 |
| oa_file_share | 2 | 文件分享 |
| oa_training | 1 | 培训表 |
| oa_ledger | 1 | 台账表 |

#### 空表（23 张）:

| 表名 | 说明 | 处理建议 |
|------|------|----------|
| oa_annual_leave | 年假记录 | 保留 |
| oa_approval_comment | 审批评论 | 保留 |
| oa_approval_delegate | 审批委托 | 保留 |
| oa_document | 文档管理 | 保留 |
| oa_document_read | 文档阅读记录 | 保留 |
| oa_employee_certificate | 员工证书 | 保留 |
| oa_employee_contract | 员工合同 | 保留 |
| oa_employee_education | 员工教育经历 | 保留 |
| oa_employee_family | 员工家庭成员 | 保留 |
| oa_employee_work_history | 员工工作经历 | 保留 |
| oa_expense_apply | 报销申请 | 保留 |
| oa_finance_ledger | 财务台账 | 保留 |
| oa_folder | 文件夹 | 保留 |
| oa_form_attachment | 表单附件 | 保留 |
| oa_form_datasource | 表单数据源 | 保留 |
| oa_form_permission | 表单权限 | 保留 |
| oa_form_print_log | 表单打印日志 | 保留 |
| oa_meeting_room_booking | 会议室预订 | 保留 |
| oa_message | 消息表 | 保留 |
| oa_overtime_apply | 加班申请 | 保留 |
| oa_purchase_apply | 采购申请 | 保留 |
| oa_training_participant | 培训参与人 | 保留 |
| oa_training_sign | 培训签到 | 保留 |
| oa_travel_apply | 出差申请 | 保留 |
| oa_video_conference | 视频会议 | 保留 |
| sys_employee | 员工表 | **合并到 sys_user** |
| sys_login_log | 登录日志 | 保留 |

### 3. 问题表

| 表名 | 问题 | 处理建议 |
|------|------|----------|
| ACT_CMMN_HI_CASE_INST_copy1 | 明显的复制备份表 | **删除** |

## 三、字符集问题

**发现**: 无乱码问题。数据本身正确存储为 utf8mb4。

之前命令行显示 `?` 是因为 MySQL 客户端默认字符集设置问题，使用 `--default-character-set=utf8mb4` 参数即可正常显示中文。

**建议**: 无需修复字符集。

## 四、清理方案

### 第一步：备份数据库

```bash
# 创建备份目录
mkdir -p /tmp/oa_backup

# 全量备份
docker exec mysql8 mysqldump -uroot -p123456 --single-transaction --routines --triggers --events oa_system > /tmp/oa_backup/oa_system_full_$(date +%Y%m%d_%H%M%S).sql
```

### 第二步：删除无用表

只需删除一张明确无用的备份表：

```sql
-- 删除备份表
DROP TABLE IF EXISTS oa_system.ACT_CMMN_HI_CASE_INST_copy1;
```

### 第三步：清理 DATABASECHANGELOG 表（可选）

如果确定不再需要 Liquibase 版本追踪，可以清理，但建议保留。

## 五、最终保留的表结构

### 系统管理模块（sys_*）
- sys_user - 用户表
- sys_role - 角色表
- sys_permission - 权限表
- sys_user_role - 用户角色关联
- sys_role_permission - 角色权限关联
- sys_department - 部门表
- sys_position - 职位表
- sys_config - 系统配置
- sys_operation_log - 操作日志
- sys_login_log - 登录日志
- sys_employee - 员工扩展信息（考虑与 sys_user 合并）

### 审批管理模块（oa_approval_*）
- oa_approval_type - 审批类型
- oa_approval_flow - 审批流程配置
- oa_approval_node - 审批节点
- oa_approval_task - 审批任务
- oa_approval_record - 审批记录
- oa_approval_log - 审批日志
- oa_approval_comment - 审批评论
- oa_approval_delegate - 审批委托

### 申请模块
- oa_leave_apply - 请假申请
- oa_overtime_apply - 加班申请
- oa_travel_apply - 出差申请
- oa_expense_apply - 报销申请
- oa_purchase_apply - 采购申请
- oa_annual_leave - 年假记录

### 会议管理模块
- oa_meeting - 会议表
- oa_meeting_room - 会议室
- oa_meeting_room_booking - 会议室预订
- oa_meeting_attendee - 会议参会人
- oa_video_conference - 视频会议

### 文件管理模块
- oa_file - 文件表
- oa_file_version - 文件版本
- oa_file_share - 文件分享
- oa_folder - 文件夹
- oa_document - 文档管理
- oa_document_read - 文档阅读记录

### 表单模块
- oa_form_template - 表单模板
- oa_form_version - 表单版本
- oa_form_instance - 表单实例
- oa_form_category - 表单分类
- oa_form_data_history - 表单数据历史
- oa_form_log - 表单日志
- oa_form_attachment - 表单附件
- oa_form_datasource - 表单数据源
- oa_form_permission - 表单权限
- oa_form_print_log - 表单打印日志

### 其他业务模块
- oa_attendance - 考勤表
- oa_schedule - 日程表
- oa_schedule_category - 日程分类
- oa_task - 任务表
- oa_asset - 资产表
- oa_asset_record - 资产记录
- oa_invoice - 发票表
- oa_salary - 薪资表
- oa_ledger - 台账表
- oa_message - 消息表
- oa_training - 培训表
- oa_training_participant - 培训参与人
- oa_training_sign - 培训签到
- oa_flow_template - 流程模板
- oa_finance_ledger - 财务台账

### 员工档案模块
- oa_employee_certificate - 员工证书
- oa_employee_contract - 员工合同
- oa_employee_education - 员工教育经历
- oa_employee_family - 员工家庭成员
- oa_employee_work_history - 员工工作经历

### Flowable 工作流模块（保留，暂不使用）
- ACT_* - Flowable 引擎表（67张）
- FLW_* - Flowable 扩展表（7张）

## 六、结论

1. **无乱码问题** - 数据库字符集配置正确
2. **删除1张无用表** - ACT_CMMN_HI_CASE_INST_copy1
3. **保留所有业务表** - 包括空表（预留功能）
4. **保留 Flowable 表** - 系统架构组件，未来可能使用

---

*报告生成时间: 2026-04-02*
