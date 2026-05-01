# 企业OA办公系统

## 系统介绍

企业OA办公系统是一套完整的办公自动化系统，包含系统管理、流程审批、协同办公、人事管理、财务管理等核心功能模块。

## 技术栈

### 后端
- Spring Boot 2.7.x
- MyBatis-Plus
- MySQL 8.0
- Redis
- Spring Security + JWT

### 前端
- Vue 3
- Element Plus
- Pinia
- Vue Router
- Axios

## 环境要求

- JDK 8+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0
- Redis 6+

## 快速启动

### 1. 数据库准备

确保MySQL和Redis已启动，然后执行数据库初始化脚本：

```bash
mysql -u root -p < sql/init.sql
```

或使用Docker：

```bash
cat sql/init.sql | docker exec -i mysql mysql -uroot -p123456
```

### 2. 启动后端

Windows: 双击 `启动后端.bat`

或手动执行：
```bash
cd oa-backend
mvn spring-boot:run
```

后端服务地址: http://localhost:8080/api

### 3. 启动前端

Windows: 双击 `启动前端.bat`

或手动执行：
```bash
cd oa-frontend
npm install
npm run dev
```

前端服务地址: http://localhost:5173

## 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 超级管理员 |

## 功能模块

### 系统管理
- 用户管理：用户增删改查、分配角色、重置密码
- 角色管理：角色增删改查、分配权限
- 部门管理：部门树形结构管理
- 权限管理：菜单权限配置

### 流程审批
- 我的待办：处理待审批事项
- 我的已办：查看已处理事项
- 我发起的：查看发起的申请
- 请假申请：发起请假申请
- 加班申请：发起加班申请
- 出差申请：发起出差申请
- 报销申请：发起报销申请

### 协同办公
- 日程管理：个人日程安排
- 任务管理：任务创建与跟踪
- 会议管理：会议发起与签到
- 文件管理：文件上传与共享
- 消息中心：系统消息通知

### 人事管理
- 考勤管理：上下班打卡
- 薪资管理：工资条查看
- 培训管理：培训计划管理

### 财务管理
- 发票管理：发票上传与审核
- 财务台账：收支记录管理

### 数据统计
- 统计分析：各类数据图表展示

## 项目结构

```
oa/
├── oa-backend/          # 后端项目
│   ├── src/main/java/com/oa/
│   │   ├── config/      # 配置类
│   │   ├── controller/  # 控制器
│   │   ├── service/     # 服务层
│   │   ├── mapper/      # 数据访问
│   │   ├── entity/      # 实体类
│   │   ├── dto/         # 数据传输对象
│   │   ├── vo/          # 视图对象
│   │   ├── security/    # 安全相关
│   │   └── utils/       # 工具类
│   └── pom.xml
│
├── oa-frontend/         # 前端项目
│   ├── src/
│   │   ├── api/         # API接口
│   │   ├── views/       # 页面组件
│   │   ├── router/      # 路由配置
│   │   ├── stores/      # 状态管理
│   │   └── utils/       # 工具函数
│   └── package.json
│
├── sql/                 # 数据库脚本
│   └── init.sql
│
├── 启动后端.bat         # 后端启动脚本
├── 启动前端.bat         # 前端启动脚本
└── README.md            # 说明文档
```

## 许可证

MIT License
