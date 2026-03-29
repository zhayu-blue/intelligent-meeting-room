# 配置说明文档

## 🔐 敏感信息配置

为了保护你的 API 密钥和其他敏感信息，项目已经采用环境变量的方式来管理配置。

### 📋 配置步骤

#### 1. 创建环境变量文件

```bash
# 复制示例文件
cp .env.example .env
```

#### 2. 编辑环境变量文件

编辑 `.env` 文件，填入真实的配置值：

```bash
# 大模型API密钥 (通义千问)
DASHSCOPE_API_KEY=sk-your-real-api-key-here

# 数据库配置
DB_HOST=localhost
DB_PORT=3306
DB_NAME=meeting_management
DB_USERNAME=root
DB_PASSWORD=your_database_password

# Redis配置
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=your_redis_password

# JWT配置
JWT_SECRET=your_jwt_secret_key_here
JWT_EXPIRATION=86400

# MQTT配置
MQTT_BROKER_URL=tcp://localhost:1883
MQTT_USERNAME=your_mqtt_username
MQTT_PASSWORD=your_mqtt_password
```

#### 3. 设置环境变量

##### Linux/MacOS
```bash
# 临时设置
export DASHSCOPE_API_KEY=sk-your-real-api-key-here

# 永久设置 (添加到 ~/.bashrc 或 ~/.zshrc)
echo 'export DASHSCOPE_API_KEY=sk-your-real-api-key-here' >> ~/.bashrc
source ~/.bashrc
```

##### Windows
```cmd
# 临时设置
set DASHSCOPE_API_KEY=sk-your-real-api-key-here

# 永久设置 (系统环境变量)
# 1. 右键"此电脑" -> "属性" -> "高级系统设置" -> "环境变量"
# 2. 新建用户变量：DASHSCOPE_API_KEY，值为你的密钥
```

##### Docker 部署
```bash
docker run -e DASHSCOPE_API_KEY=sk-your-real-api-key-here your-app
```

##### IDE 配置
在 IntelliJ IDEA 或 Eclipse 中：
- Run/Debug Configurations → Environment variables
- 添加：`DASHSCOPE_API_KEY=sk-your-real-api-key-here`

### 🔧 配置文件说明

#### application.yml 中的环境变量引用

```yaml
bigmodel:
  enabled: true
  api:
    url: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
    key: ${DASHSCOPE_API_KEY:}  # 从环境变量读取
    model: qwen-turbo
```

`${DASHSCOPE_API_KEY:}` 的含义：
- 优先读取环境变量 `DASHSCOPE_API_KEY`
- 如果环境变量不存在，则使用空字符串（不会暴露默认值）

### 🔒 安全注意事项

#### ✅ 推荐做法
1. **永远不要**将真实的 API 密钥提交到代码仓库
2. **使用环境变量**管理所有敏感信息
3. **定期轮换** API 密钥
4. **限制权限**：为 API 密钥设置最小必要权限
5. **监控使用**：定期检查 API 使用情况

#### ❌ 禁止做法
1. 在代码中硬编码密钥
2. 将密钥提交到 Git 仓库
3. 在前端代码中暴露密钥
4. 在日志中打印密钥
5. 将密钥发送给不信任的第三方

### 🚀 部署配置

#### 生产环境配置

```bash
# 生产环境环境变量
export DASHSCOPE_API_KEY=sk-production-key
export DB_PASSWORD=strong-production-password
export REDIS_PASSWORD=redis-production-password
export JWT_SECRET=very-strong-jwt-secret-for-production
```

#### Docker Compose 配置

```yaml
version: '3.8'
services:
  app:
    image: intelligent-meeting-room:latest
    environment:
      - DASHSCOPE_API_KEY=${DASHSCOPE_API_KEY}
      - DB_PASSWORD=${DB_PASSWORD}
      - REDIS_PASSWORD=${REDIS_PASSWORD}
    env_file:
      - .env.production
```

#### Kubernetes 配置

```yaml
apiVersion: v1
kind: Secret
metadata:
  name: app-secrets
type: Opaque
data:
  DASHSCOPE_API_KEY: <base64-encoded-key>
  DB_PASSWORD: <base64-encoded-password>
---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: intelligent-meeting-room
spec:
  template:
    spec:
      containers:
      - name: app
        env:
        - name: DASHSCOPE_API_KEY
          valueFrom:
            secretKeyRef:
              name: app-secrets
              key: DASHSCOPE_API_KEY
```

###  获取帮助

如果遇到配置问题：
1. 检查环境变量是否正确设置
2. 查看应用日志中的错误信息
3. 确认 API 密钥的有效性和权限
4. 联系技术支持：2388527437@qq.com
5. 参考 [通义千问官方文档](https://help.aliyun.com/zh/dashscope/developer-reference/quick-start)
