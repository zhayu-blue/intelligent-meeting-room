# 🏢 智能会议室预约与管理系统

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7+-green.svg)](https://spring.io/projects/spring-boot)
[![Vue.js](https://img.shields.io/badge/Vue.js-3.0+-brightgreen.svg)](https://vuejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

基于 Spring Boot + Vue.js 的智能会议室预约与管理系统，集成了物联网设备控制、智能推荐算法、数据分析可视化等先进功能，为企业提供完整的会议室管理解决方案。

## ✨ 核心功能

### 🔐 用户管理
- JWT 无状态身份认证
- RBAC 细粒度权限控制
- 用户注册、登录、个人信息管理

### 🏢 会议室管理
- 会议室信息维护
- 智能设备配置
- 会议室状态管理（启用/禁用/维护）

### 📅 预约管理
- 智能冲突检测
- 预约审核流程
- 二维码签到机制
- 预约状态跟踪

### 🔌 设备控制
- MQTT 物联网通信
- 远程设备控制
- 实时状态监控
- 批量操作支持

### 🛠️ 故障管理
- 故障快速上报
- 流程化处理
- 状态全程跟踪
- 图片上传支持

### 🤖 智能推荐
- 加权推荐算法
- 个性化推荐
- 需求预测分析
- 推荐策略配置

### 📊 数据分析
- 使用统计报表
- ECharts 可视化
- AI 深度分析（通义千问）
- 数据导出功能

## 🏗️ 技术架构

### 后端技术栈
```
Spring Boot 2.7+          # 主框架
Spring Security + JWT     # 安全认证
MyBatis-Plus             # ORM框架
MySQL 8.0+               # 数据库
Redis 6.0+               # 缓存
RabbitMQ                 # 消息队列
MQTT                     # 物联网通信
通义千问 API             # AI大模型
```

### 前端技术栈
```
Vue.js 3.0+              # 前端框架
Element Plus             # UI组件库
Vuex                     # 状态管理
Vue Router               # 路由管理
ECharts                  # 图表库
Axios                    # HTTP客户端
```

## 🚀 快速开始

### 环境要求
- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- Node.js 16+

### 1. 克隆项目
```bash
git clone https://github.com/your-username/intelligent-meeting-room.git
cd intelligent-meeting-room
```

### 2. 环境配置
```bash
# 复制环境变量模板
cp .env.example .env

# 编辑环境变量，填入真实配置
nano .env
```

### 3. 数据库初始化
```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE meeting_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 导入表结构（推荐使用完整初始化脚本）
mysql -u root -p meeting_management < database-init.sql
```

### 4. 后端启动
```bash
cd src
mvn clean package
java -jar target/meeting-management-1.0.0.jar
```

### 5. 前端启动
```bash
# 管理员端
cd frontend-admin
npm install
npm run serve

# 用户端
cd frontend-user
npm install
npm run serve
```

### 6. 访问系统
- 管理员端: http://localhost:8081
- 用户端: http://localhost:8080
- 默认管理员账号: admin

## 📚 文档目录

| 文档 | 描述 |
|------|------|
| [API.md](./API.md) | RESTful API 接口文档 |
| [设备连接接口文档.md](./设备连接接口文档.md) | MQTT 设备连接文档 |
| [CONFIGURATION.md](./CONFIGURATION.md) | 配置说明文档 |
| [PROJECT_STRUCTURE.md](./PROJECT_STRUCTURE.md) | 项目结构说明 |

## 🎯 系统截图

### 管理员端
- 会议室管理界面
- 设备控制界面
- 数据分析界面
- 用户管理界面

### 用户端
- 会议室预约界面
- 智能推荐界面
- 个人中心界面
- 二维码签到界面

## 🔧 配置说明

### 环境变量配置
```bash
# 大模型API密钥
DASHSCOPE_API_KEY=your_dashscope_api_key_here

# 数据库配置
DB_HOST=localhost
DB_PORT=3306
DB_NAME=meeting_management
DB_USERNAME=meeting_management
DB_PASSWORD=your_database_password

# JWT配置
JWT_SECRET=your_jwt_secret_key_here_at_least_32_characters_long
JWT_EXPIRATION=86400000

# Redis配置
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=your_redis_password

# MQTT配置
MQTT_BROKER_URL=tcp://localhost:1883
MQTT_USERNAME=your_mqtt_username
MQTT_PASSWORD=your_mqtt_password
```

## 🌟 项目亮点

1. **智能化**: 集成 AI 大模型，提供智能推荐和数据分析
2. **物联网**: 基于 MQTT 协议的设备控制
3. **安全性**: JWT + RBAC 权限控制
4. **可视化**: ECharts 图表展示
5. **移动端**: 响应式设计，支持移动设备

## 📊 功能完成度

| 模块 | 完成度 | 说明 |
|------|--------|------|
| 用户管理 | 100% | 注册、登录、权限管理 |
| 会议室管理 | 100% | 增删改查、设备配置 |
| 预约管理 | 100% | 申请、审核、签到 |
| 设备控制 | 100% | MQTT 远程控制 |
| 故障管理 | 100% | 上报、处理、跟踪 |
| 智能推荐 | 100% | 加权算法推荐 |
| 数据分析 | 100% | 统计、可视化、AI分析 |

## 🤝 贡献指南

1. Fork 本项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 📞 联系方式

- 项目维护者: 炸宇
- 邮箱: 2388527437@qq.com
- 项目地址: https://github.com/your-username/intelligent-meeting-room

## 🙏 致谢

感谢以下开源项目的支持：
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Vue.js](https://vuejs.org/)
- [Element Plus](https://element-plus.org/)
- [ECharts](https://echarts.apache.org/)
- [MyBatis-Plus](https://baomidou.com/)
