# 多源信息智能聚合平台 - 启动说明

## 项目概述
这是一个基于Spring Boot + Vue 3的多源信息智能聚合与推送平台，具有以下功能：
- 多信息源自动抓取
- NLP智能识别截止日期
- 个性化提醒（站内信/邮件/微信）
- 智能推荐系统
- 日历集成可视化

## 项目结构
```
项目根目录/
├── backend/          # Spring Boot后端项目
│   ├── src/main/java/com/infoagg/
│   │   ├── controller/    # RESTful API接口
│   │   ├── service/       # 业务逻辑层
│   │   ├── mapper/        # 数据访问层
│   │   ├── entity/        # 数据库实体
│   │   └── utils/         # 工具类
│   └── pom.xml           # Maven配置
├── frontend/         # Vue 3前端项目
│   ├── src/views/    # 页面组件
│   ├── src/components/# 可复用组件
│   └── package.json  # 依赖配置
└── 启动脚本/         # 各种启动脚本
```

## 启动脚本说明

### 启动项目.bat (简化版启动脚本)
- **特点**: 直接使用MySQL数据库，一键启动，无需选择
- **功能**:
  - 自动检查Java和Node.js环境
  - 清理占用端口，避免冲突
  - 智能检测已编译的jar文件
  - 自动启动MySQL数据库后端服务
  - 自动启动Vue前端开发服务器
  - 自动打开浏览器访问系统

- **数据库**: 使用MySQL数据库，数据持久化存储
- **访问地址**: http://localhost:3000
- **API文档**: http://localhost:8080/api/swagger-ui.html

## 演示账号
- **管理员**: admin / 123456
- **学生1**: student1 / 123456  
- **学生2**: student2 / 123456

**注意**: 所有演示账号的密码都是 `123456`

## 环境要求
1. **Java**: JDK 8+ (推荐JDK 11或17)
2. **Node.js**: 16+ (推荐18+)
3. **Maven**: 3.6+ (可选，用于编译)
4. **MySQL**: 8.0+ (可选，如果使用MySQL配置)

## 快速启动步骤

### 方法1: 使用启动脚本（推荐）
1. 确保MySQL服务已启动（端口3306）
2. 双击运行 `启动项目.bat`
3. 等待脚本自动启动所有服务
4. 访问 http://localhost:3000 使用系统

### 方法2: 手动启动
1. **启动MySQL数据库**:
   - 确保MySQL服务已启动
   - 创建数据库: `CREATE DATABASE info_aggregation;`

2. **启动后端服务**:
   ```bash
   cd backend
   java -jar target/info-aggregation-platform-1.0.0.jar
   ```

3. **启动前端服务**:
   ```bash
   cd frontend
   npm run dev
   ```

4. 访问 http://localhost:3000

## 数据库配置

### MySQL数据库（默认配置）
- **端口**: 3306
- **数据库名**: info_aggregation
- **用户名**: root
- **密码**: 123456
- **自动初始化**: 系统启动时会自动创建表和初始化数据

## 常见问题

### 1. 端口占用问题
- 脚本会自动清理占用端口
- 如果仍有问题，手动执行:
  ```bash
  taskkill /F /IM java.exe
  taskkill /F /IM node.exe
  ```

### 2. 环境检查失败
- 确保Java和Node.js已正确安装并添加到PATH
- 验证安装:
  ```bash
  java -version
  node --version
  ```

### 3. 前端无法访问
- 等待1-2分钟让开发服务器完全启动
- 检查前端终端输出的实际端口号
- 如果3000端口被占用，会自动使用其他端口

### 4. 后端启动失败
- 检查Java版本（需要JDK 8+）
- 确保端口8080未被占用
- 查看后端终端输出的错误信息

## 项目特色功能
1. **智能爬虫系统** - 多信息源自动抓取
2. **NLP时间提取** - HanLP智能识别截止日期
3. **个性化提醒** - 站内信/邮件/微信提醒
4. **智能推荐** - 基于标签的内容匹配
5. **日历集成** - 截止日期可视化
6. **现代化架构** - Spring Boot + Vue 3前后端分离

## 技术支持
- 项目文档: 查看 `运行说明.html`
- API文档: http://localhost:8080/api/swagger-ui.html
- 数据库管理: http://localhost:8080/api/h2-console

---
**最后更新**: 2026-03-16
**版本**: 1.0.0
