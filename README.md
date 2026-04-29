# 烟厂车间设备清洗管理系统

基于 Spring Boot 2.7 + Vue 3 的烟厂车间设备清洗管理系统。

## 项目结构

```
0429YanChangQingXi/
├── database/                    # 数据库脚本
│   └── init.sql                 # 数据库初始化脚本
├── backend/                     # 后端项目
│   ├── pom.xml                  # Maven 依赖配置
│   └── src/
│       └── main/
│           ├── java/com/tobacco/cleaning/
│           │   ├── CleaningManagementApplication.java  # 启动类
│           │   ├── common/      # 通用类
│           │   ├── config/      # 配置类
│           │   ├── controller/  # 控制器
│           │   ├── dto/         # 数据传输对象
│           │   ├── entity/      # 实体类
│           │   ├── exception/   # 异常处理
│           │   ├── mapper/      # MyBatis Mapper
│           │   ├── security/    # 安全配置
│           │   ├── service/     # 服务层
│           │   ├── util/        # 工具类
│           │   └── vo/          # 视图对象
│           └── resources/
│               └── application.yml  # 配置文件
└── frontend/                    # 前端项目
    ├── package.json             # Node 依赖配置
    ├── vite.config.js           # Vite 配置
    ├── index.html               # 入口 HTML
    └── src/
        ├── main.js              # 入口文件
        ├── App.vue              # 根组件
        ├── api/                 # API 接口
        ├── assets/              # 静态资源
        ├── components/          # 公共组件
        ├── layout/              # 布局组件
        ├── router/              # 路由配置
        ├── stores/              # Pinia 状态管理
        ├── styles/              # 样式文件
        ├── utils/               # 工具函数
        └── views/               # 页面组件
            ├── login/           # 登录页面
            ├── dashboard/       # 仪表盘
            ├── device/          # 设备管理
            ├── plan/            # 计划管理
            ├── task/            # 任务管理
            ├── inspection/      # 检验管理
            ├── inventory/       # 库存管理
            └── system/          # 系统管理
```

## 技术栈

### 后端技术栈
- **Spring Boot 2.7.18** - 核心框架
- **MyBatis Plus 3.5.3.1** - ORM 框架
- **MySQL 8.0** - 关系型数据库
- **Redis** - 缓存数据库
- **Spring Security** - 安全框架
- **JWT** - 令牌认证
- **Druid** - 数据库连接池
- **Knife4j** - API 文档
- **Hutool** - 工具类库

### 前端技术栈
- **Vue 3.2** - 前端框架
- **Element Plus 2.3** - UI 组件库
- **Vue Router 4.1** - 路由管理
- **Pinia 2.0** - 状态管理
- **Axios 1.3** - HTTP 客户端
- **Vite 4.2** - 构建工具
- **ECharts 5.4** - 图表库
- **Day.js** - 日期处理

## 功能模块

### 1. 设备信息管理模块
- 设备档案的增删改查
- 设备类型管理
- 设备状态监控（运行中/维护中/待清洗/停用）
- 设备统计分析

### 2. 清洗计划管理模块
- 周期性清洗计划创建与修改
- 计划状态管理（启用/禁用/暂停）
- 自动生成清洗任务
- 计划提醒功能

### 3. 清洗任务执行模块
- 任务派发与分配
- 任务状态跟踪（待分配/待执行/执行中/已完成）
- 任务进度更新
- 执行记录上传
- 任务统计分析

### 4. 清洗质量检验模块
- 检验标准管理
- 检验记录管理
- 合格率分析
- 检验结果统计

### 5. 清洗剂库存管理模块
- 清洗剂与工具管理
- 出入库记录
- 库存预警（低量预警）
- 库存统计

### 6. 系统管理模块
- 用户管理（增删改查、重置密码）
- 角色管理
- 菜单权限管理
- 操作日志

## 环境要求

### 后端环境
- **JDK 1.8+**
- **Maven 3.6+**
- **MySQL 8.0+**
- **Redis 5.0+**

### 前端环境
- **Node.js 16+**
- **npm 8+** 或 **yarn 1.22+**

## 安装与运行

### 步骤一：安装数据库

1. **创建数据库**
   ```sql
   CREATE DATABASE cleaning_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. **执行初始化脚本**
   - 使用 MySQL 客户端（如 Navicat、DataGrip 或命令行）
   - 执行 `database/init.sql` 脚本
   - 脚本包含表结构和初始化数据

### 步骤二：配置后端

1. **修改数据库配置**
   - 编辑 `backend/src/main/resources/application.yml`
   - 修改数据库连接信息：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/cleaning_management?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
       username: root
       password: your_password  # 修改为你的 MySQL 密码
   ```

2. **修改 Redis 配置**（如需要）
   ```yaml
   spring:
     redis:
       host: localhost
       port: 6379
       password: your_redis_password  # 如无密码可留空
   ```

### 步骤三：启动后端

1. **进入后端目录**
   ```bash
   cd backend
   ```

2. **编译项目**
   ```bash
   mvn clean package -DskipTests
   ```

3. **运行项目**
   - 方式一：使用 IDEA 运行 `CleaningManagementApplication.java`
   - 方式二：使用命令行运行
   ```bash
   mvn spring-boot:run
   ```
   - 方式三：运行打包后的 jar
   ```bash
   java -jar target/cleaning-management-1.0.0.jar
   ```

4. **验证启动**
   - 访问 http://localhost:8080/api/doc.html 查看 API 文档
   - 默认端口：8080
   - API 前缀：/api

### 步骤四：安装前端依赖

1. **进入前端目录**
   ```bash
   cd frontend
   ```

2. **安装依赖**
   ```bash
   npm install
   ```
   或使用 yarn：
   ```bash
   yarn install
   ```

### 步骤五：启动前端

1. **开发模式运行**
   ```bash
   npm run dev
   ```
   或使用 yarn：
   ```bash
   yarn dev
   ```

2. **访问系统**
   - 访问地址：http://localhost:3000
   - 默认端口：3000

3. **生产环境打包**
   ```bash
   npm run build
   ```
   打包后的文件在 `dist` 目录

## 默认账号

系统初始化了以下用户账号：

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | 123456 | 超级管理员 | 拥有所有权限 |
| device_admin | 123456 | 设备管理员 | 负责设备信息管理 |
| cleaner | 123456 | 清洗人员 | 负责执行清洗任务 |
| inspector | 123456 | 质检员 | 负责清洗质量检验 |
| inventory_admin | 123456 | 库存管理员 | 负责库存管理 |

## API 文档

后端启动后，访问以下地址查看 API 文档：

- **Knife4j 文档**：http://localhost:8080/api/doc.html
- **Swagger 原始文档**：http://localhost:8080/api/v2/api-docs
- **Druid 监控**：http://localhost:8080/api/druid
  - 用户名：admin
  - 密码：admin123

## 主要 API 接口

### 认证接口
- `POST /api/auth/login` - 用户登录
- `GET /api/auth/info` - 获取当前用户信息
- `POST /api/auth/logout` - 用户登出

### 设备管理接口
- `GET /api/device/info/page` - 分页查询设备列表
- `GET /api/device/info/{id}` - 获取设备详情
- `POST /api/device/info` - 新增设备
- `PUT /api/device/info` - 修改设备
- `DELETE /api/device/info/{id}` - 删除设备
- `GET /api/device/info/statistics` - 获取设备统计

### 任务管理接口
- `GET /api/task/page` - 分页查询任务列表
- `POST /api/task` - 新增临时任务
- `PUT /api/task/assign/{taskId}/{executorId}` - 派发任务
- `PUT /api/task/start/{taskId}` - 开始任务
- `PUT /api/task/progress/{taskId}/{progress}` - 更新任务进度
- `PUT /api/task/complete/{taskId}` - 完成任务

### 库存管理接口
- `GET /api/inventory/item/page` - 分页查询物品列表
- `POST /api/inventory/item/stock-in/{itemId}/{quantity}` - 入库
- `POST /api/inventory/item/stock-out/{itemId}/{quantity}` - 出库
- `GET /api/inventory/item/low-stock` - 获取低库存预警列表

### 系统管理接口
- `GET /api/system/user/page` - 分页查询用户列表
- `POST /api/system/user` - 新增用户
- `PUT /api/system/user` - 修改用户
- `DELETE /api/system/user/{id}` - 删除用户
- `PUT /api/system/user/reset-password/{id}` - 重置密码

## 注意事项

1. **数据库配置**：请确保 MySQL 服务已启动，并且已创建数据库
2. **Redis 配置**：如未安装 Redis，可临时注释掉 Redis 相关配置（不推荐）
3. **密码加密**：用户密码使用 BCrypt 加密，初始化密码为 `123456`
4. **跨域配置**：前端已配置代理，开发环境无需额外处理跨域
5. **端口冲突**：如 8080 或 3000 端口被占用，请修改配置文件

## 常见问题

### Q1: 数据库连接失败
- 检查 MySQL 服务是否启动
- 检查用户名密码是否正确
- 检查数据库是否已创建

### Q2: Redis 连接失败
- 检查 Redis 服务是否启动
- 检查 Redis 配置是否正确
- 如无需 Redis，可临时修改配置

### Q3: 前端无法访问后端 API
- 检查后端服务是否启动
- 检查前端代理配置是否正确
- 检查端口是否被防火墙拦截

### Q4: 登录失败
- 确认数据库已执行初始化脚本
- 确认用户名密码正确（默认 admin/123456）
- 检查后端控制台是否有错误信息

## 开发说明

### 后端开发规范
- 遵循 RESTful API 设计规范
- 使用统一响应格式 `Result<T>`
- 使用 MyBatis Plus 进行数据操作
- 使用 Spring Security + JWT 进行认证授权

### 前端开发规范
- 使用 Vue 3 Composition API
- 使用 Pinia 进行状态管理
- 使用 Element Plus UI 组件
- 遵循 Vue 3 官方风格指南

## 许可证

本项目仅供学习参考使用。

---

**如有问题，请查看控制台日志或联系开发人员。**
