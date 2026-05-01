# 企业级表单模块集成说明

## 一、模块概述

本表单模块是完整集成到现有 OA 系统的企业级表单解决方案，提供以下核心功能：

1. **表单管理**：分类管理、模板管理、版本控制
2. **可视化表单设计器**：拖拽式组件配置
3. **表单填报**：数据校验、附件上传、草稿保存
4. **审批流程集成**：与现有审批流程深度绑定
5. **数据中心**：我发起的、待审批、抄送、查询、统计

## 二、数据库集成

### 2.1 执行 SQL 脚本

执行 `sql/form_module.sql` 文件，将创建以下表：

| 表名 | 说明 |
|------|------|
| oa_form_category | 表单分类表 |
| oa_form_template | 表单模板表 |
| oa_form_instance | 表单实例表 |
| oa_form_data_history | 表单数据历史表 |
| oa_form_attachment | 表单附件表 |
| oa_form_version | 表单版本表 |
| oa_form_log | 表单操作日志表 |
| oa_form_permission | 表单权限配置表 |
| oa_form_datasource | 表单数据源配置表 |
| oa_form_print_log | 表单打印记录表 |

### 2.2 初始化数据

脚本自动插入：
- 6 个默认表单分类（行政办公、人事管理、财务管理、采购管理、资产管理、其他）
- 17 条权限菜单数据
- 角色权限关联数据

## 三、后端集成

### 3.1 目录结构

```
oa-backend/src/main/java/com/oa/
├── entity/form/           # 实体类
│   ├── OaFormCategory.java
│   ├── OaFormTemplate.java
│   ├── OaFormInstance.java
│   ├── OaFormDataHistory.java
│   ├── OaFormAttachment.java
│   ├── OaFormVersion.java
│   ├── OaFormLog.java
│   ├── OaFormPermission.java
│   └── OaFormDatasource.java
├── dto/form/              # 数据传输对象
│   ├── FormCategoryDTO.java
│   ├── FormTemplateDTO.java
│   ├── FormInstanceDTO.java
│   ├── FormQueryDTO.java
│   └── FormPermissionDTO.java
├── vo/form/               # 视图对象
│   ├── FormCategoryVO.java
│   ├── FormTemplateVO.java
│   ├── FormInstanceVO.java
│   ├── FormDetailVO.java
│   └── FormStatisticsVO.java
├── mapper/form/           # Mapper 接口
│   ├── OaFormCategoryMapper.java
│   ├── OaFormTemplateMapper.java
│   ├── OaFormInstanceMapper.java
│   ├── OaFormDataHistoryMapper.java
│   ├── OaFormAttachmentMapper.java
│   ├── OaFormVersionMapper.java
│   ├── OaFormLogMapper.java
│   └── OaFormPermissionMapper.java
├── service/form/          # 服务接口
│   ├── OaFormCategoryService.java
│   ├── OaFormTemplateService.java
│   ├── OaFormInstanceService.java
│   └── OaFormStatisticsService.java
├── service/form/impl/     # 服务实现
│   ├── OaFormCategoryServiceImpl.java
│   ├── OaFormTemplateServiceImpl.java
│   ├── OaFormInstanceServiceImpl.java
│   └── OaFormStatisticsServiceImpl.java
└── controller/form/       # 控制器
    ├── OaFormCategoryController.java
    ├── OaFormTemplateController.java
    ├── OaFormInstanceController.java
    └── OaFormStatisticsController.java
```

### 3.2 API 接口列表

| 接口路径 | 方法 | 说明 |
|---------|------|------|
| `/api/form/category/tree` | GET | 获取分类树 |
| `/api/form/category` | POST | 创建分类 |
| `/api/form/category` | PUT | 更新分类 |
| `/api/form/category/{id}` | DELETE | 删除分类 |
| `/api/form/template/page` | GET | 分页查询模板 |
| `/api/form/template/{id}` | GET | 获取模板详情 |
| `/api/form/template` | POST | 创建模板 |
| `/api/form/template` | PUT | 更新模板 |
| `/api/form/template/{id}` | DELETE | 删除模板 |
| `/api/form/template/{id}/publish` | PUT | 发布模板 |
| `/api/form/template/can-submit` | GET | 获取可发起的表单 |
| `/api/form/instance/page` | GET | 分页查询实例 |
| `/api/form/instance/{id}` | GET | 获取实例详情 |
| `/api/form/instance/draft` | POST | 保存草稿 |
| `/api/form/instance/submit` | POST | 提交表单 |
| `/api/form/instance/{id}/withdraw` | PUT | 撤回表单 |
| `/api/form/instance/mine` | GET | 我发起的表单 |
| `/api/form/instance/todo` | GET | 待审批表单 |
| `/api/form/instance/cc` | GET | 抄送我的表单 |
| `/api/form/statistics/overview` | GET | 统计概览 |

## 四、前端集成

### 4.1 目录结构

```
oa-frontend/src/
├── api/                   # API 接口
│   ├── formCategory.js
│   ├── formTemplate.js
│   ├── formInstance.js
│   └── formStatistics.js
└── views/form/            # 页面组件
    ├── category/          # 分类管理
    ├── template/          # 模板管理
    ├── design/            # 表单设计器
    │   └── components/
    │       ├── FormDesigner.vue
    │       ├── FormPreview.vue
    │       ├── preview/   # 组件预览
    │       └── property/  # 属性配置
    ├── fill/              # 表单填报
    ├── detail/            # 表单详情
    ├── mine/              # 我发起的
    ├── todo/              # 待审批
    ├── cc/                # 抄送我的
    ├── list/              # 数据查询
    └── statistics/        # 数据统计
```

### 4.2 路由配置

已添加到 `src/router/index.js`，路由结构：

```
/form
├── /form/category     - 表单分类
├── /form/template     - 表单模板
├── /form/design       - 表单设计（隐藏）
├── /form/fill         - 表单填报（隐藏）
├── /form/detail       - 表单详情（隐藏）
├── /form/mine         - 我发起的
├── /form/todo         - 待我审批
├── /form/cc           - 抄送我的
├── /form/list         - 数据查询
└── /form/statistics   - 数据统计
```

## 五、表单设计器支持的组件

| 组件类型 | 组件名称 | 属性配置 |
|---------|---------|---------|
| input | 单行文本 | 标签、字段名、占位提示、必填、只读、最大长度、校验规则 |
| textarea | 多行文本 | 标签、字段名、占位提示、必填、只读、行数 |
| number | 数字 | 标签、字段名、最小值、最大值、小数位数 |
| money | 金额 | 标签、字段名、小数位数 |
| select | 下拉选择 | 标签、字段名、选项配置 |
| radio | 单选框 | 标签、字段名、选项配置 |
| checkbox | 多选框 | 标签、字段名、选项配置 |
| date | 日期 | 标签、字段名、日期格式 |
| dateRange | 日期区间 | 标签、字段名 |
| time | 时间 | 标签、字段名 |
| imageUpload | 图片上传 | 标签、字段名、上传限制 |
| fileUpload | 附件上传 | 标签、字段名 |
| signature | 手写签名 | 标签、字段名 |
| deptSelect | 部门选择 | 标签、字段名、是否多选 |
| userSelect | 人员选择 | 标签、字段名、是否多选 |
| subForm | 子表单 | 标签、字段名、列配置 |

## 六、权限配置

已在数据库中配置以下权限：

| 权限编码 | 权限名称 | 类型 |
|---------|---------|------|
| form | 表单管理 | 菜单 |
| form:category | 表单分类 | 菜单 |
| form:template | 表单模板 | 菜单 |
| form:mine | 我发起的 | 菜单 |
| form:todo | 待我审批 | 菜单 |
| form:cc | 抄送我的 | 菜单 |
| form:list | 数据查询 | 菜单 |
| form:statistics | 数据统计 | 菜单 |
| form:detail | 表单详情 | 菜单（隐藏） |

权限分配：
- 超级管理员：拥有所有表单权限
- 普通员工：拥有基本表单权限（发起、查看）
- 部门负责人：拥有管理权限（设计、管理）

## 七、审批流程集成

### 7.1 流程绑定

表单模板可关联现有 OA 审批流程：

1. 在表单模板中选择 `formType = 2`（流程表单）
2. 选择关联的审批流程 `flowId`
3. 提交表单时自动创建审批记录

### 7.2 状态同步

| 表单状态 | 说明 | 审批状态 |
|---------|------|---------|
| 0 | 草稿 | - |
| 1 | 待审批 | 待审批 |
| 2 | 审批中 | 审批中 |
| 3 | 已通过 | 已通过 |
| 4 | 已拒绝 | 已拒绝 |
| 5 | 已撤回 | 已撤回 |

### 7.3 审批回调

在 `OaFormInstanceServiceImpl` 中实现审批回调：

```java
// 审批通过
public void onApprovalPassed(Long instanceId)

// 审批拒绝
public void onApprovalRejected(Long instanceId, String reason)

// 审批中
public void onApprovalProcessing(Long instanceId)
```

## 八、使用指南

### 8.1 创建表单流程

1. 管理员进入【表单分类】创建分类
2. 进入【表单模板】新增模板
3. 点击【设计】进入表单设计器
4. 拖拽组件配置表单
5. 配置权限和审批流程
6. 发布模板

### 8.2 填写表单流程

1. 用户进入【表单填报】
2. 选择要填写的表单
3. 填写表单内容
4. 保存草稿或提交
5. 在【我发起的】查看进度

### 8.3 审批表单流程

1. 审批人进入【待我审批】
2. 查看表单详情
3. 填写审批意见
4. 通过或拒绝

## 九、扩展说明

### 9.1 添加新组件

1. 在 `FormDesigner.vue` 的 `componentGroups` 中添加组件定义
2. 创建 `preview/xxxPreview.vue` 预览组件
3. 创建 `property/xxxProperty.vue` 属性配置组件
4. 在 `createComponent()` 方法中添加默认属性

### 9.2 数据联动

使用 `oa_form_datasource` 表配置数据源，支持：
- SQL 查询
- API 接口

### 9.3 打印模板

在表单模板中配置 `printTemplate` HTML 模板，支持：
- 自定义排版
- A4 格式
- 签名位置

## 十、注意事项

1. 数据库脚本执行前请备份
2. 权限配置需要重新登录生效
3. 表单设计器组件属性根据实际需求扩展
4. 审批流程集成需要在现有审批模块中添加回调
5. 文件上传路径需要与现有文件管理统一
