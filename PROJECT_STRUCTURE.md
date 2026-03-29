# 智能会议室预约与管理系统 - 项目结构

## 📁 项目目录结构

```
Intelligent project/
├── 📄 README.md                    # 项目说明文档
├── 📄 API.md                       # RESTful API 接口文档
├── 📄 SMART_RECOMMENDATION_SYSTEM.md  # 智能推荐系统文档
├── 📄 设备连接接口文档.md            # 设备连接接口文档
├── 📄 pom.xml                      # Maven 项目配置文件
├── 📄 init.sql                     # 数据库初始化脚本
├── 📄 create-missing-tables.sql    # 补充表结构脚本
├── 📄 start.sh                     # Linux/Mac 启动脚本
├── 📄 .gitignore                   # Git 忽略文件配置
├── 📁 src/                         # 后端源代码目录
│   └── main/
│       ├── java/com/meeting/       # Java 源代码
│       └── resources/              # 配置文件
├── 📁 frontend-admin/              # 管理员前端项目
├── 📁 frontend-user/               # 用户前端项目
├── 📁 sql/                         # SQL 脚本目录
├── 📁 target/                      # Maven 编译输出目录
└── 📁 .idea/                       # IDE 配置目录
```

## 🎯 核心文件说明

### 📋 技术文档
- **README.md**: 项目整体介绍、快速开始指南
- **API.md**: 完整的 RESTful API 接口文档
- **SMART_RECOMMENDATION_SYSTEM.md**: 智能推荐算法详细说明
- **设备连接接口文档.md**: MQTT 设备连接接口文档

### 🗄️ 数据库文件
- **init.sql**: 数据库初始化脚本（包含所有核心表结构）
- **create-missing-tables.sql**: 权限管理相关补充表结构

### ⚙️ 配置文件
- **pom.xml**: Maven 依赖管理配置
- **start.sh**: 项目启动脚本

### 💻 源代码
- **src/**: Spring Boot 后端完整源代码
- **frontend-admin/**: Vue.js 管理员前端
- **frontend-user/**: Vue.js 用户前端

## 🚀 快速开始

### 1. 环境要求
- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+
- Redis 6.0+

### 2. 数据库初始化
```bash
mysql -u root -p < init.sql
mysql -u root -p < create-missing-tables.sql
```

### 3. 后端启动
```bash
cd src
mvn clean package
java -jar target/meeting-management-1.0.0.jar
```

### 4. 前端启动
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

## 📚 文档索引

| 文档名称 | 描述 | 适用对象 |
|---------|------|----------|
| README.md | 项目概述和快速开始 | 所有开发者 |
| API.md | RESTful API 接口文档 | 前端开发者、API 调用者 |
| SMART_RECOMMENDATION_SYSTEM.md | 智能推荐算法说明 | 算法开发者、产品经理 |
| 设备连接接口文档.md | MQTT 设备连接文档 | 硬件开发者、运维人员 |

## 🔧 技术栈

### 后端技术
- **框架**: Spring Boot 2.7+
- **安全**: Spring Security + JWT
- **数据库**: MyBatis-Plus + MySQL
- **缓存**: Redis
- **消息队列**: RabbitMQ
- **物联网**: MQTT
- **大模型**: 通义千问 API

### 前端技术
- **框架**: Vue.js 3+
- **UI组件**: Element Plus
- **状态管理**: Vuex
- **路由**: Vue Router
- **图表**: ECharts
- **HTTP客户端**: Axios

## 📊 项目特色

### 🎯 核心功能
- ✅ 用户权限管理 (RBAC)
- ✅ 会议室预约管理
- ✅ 智能设备控制 (MQTT)
- ✅ 故障上报处理
- ✅ 智能推荐算法
- ✅ 数据分析可视化
- ✅ 二维码签到

### 🌟 技术亮点
- 🔐 JWT 无状态认证
- 📊 实时数据分析
- 🤖 AI 大模型集成
- 📱 响应式设计
- 🔌 MQTT 物联网通信
- 📈 ECharts 可视化

---

**注意**: 本项目已经过清理，移除了所有开发过程中的临时文件和调试文档，只保留核心业务文件和技术文档，适合直接上传到 GitHub 进行展示和部署。

## 📞 联系方式

- 项目维护者: 炸宇
- 邮箱: 2388527437@qq.com
- 项目地址: https://github.com/your-username/intelligent-meeting-room
