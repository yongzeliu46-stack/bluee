# 快速开始指南

## 5 分钟快速启动

### 前置条件
- Java 17+
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+

### 步骤 1：初始化数据库（1 分钟）

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE product_ops CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 导入初始化脚本
mysql -u root -p product_ops < src/main/resources/schema.sql
```

### 步骤 2：配置数据库连接（1 分钟）

编辑 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/product_ops
    username: root
    password: your_password
```

### 步骤 3：编译后端（2 分钟）

```bash
mvn clean package -DskipTests
```

### 步骤 4：启动应用（1 分钟）

```bash
java -jar target/product-ops-platform-1.0.0.jar
```

### 步骤 5：访问应用

打开浏览器访问：
- **前端应用**：http://localhost:8080
- **API 文档**：http://localhost:8080/api/swagger-ui.html

## 本地开发模式

### 启动后端（开发模式）

```bash
mvn spring-boot:run
```

后端运行在 http://localhost:8080

### 启动前端（开发模式）

```bash
cd frontend
npm install
npm run dev
```

前端运行在 http://localhost:5173，自动代理 API 请求到后端

## 常用命令

### 后端命令

```bash
# 清理构建
mvn clean

# 编译项目
mvn compile

# 运行测试
mvn test

# 打包项目
mvn package

# 启动开发服务器
mvn spring-boot:run

# 查看依赖树
mvn dependency:tree
```

### 前端命令

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview

# 代码检查
npm run lint
```

## 测试数据

系统启动后，可以通过 API 添加测试数据：

### 创建租户

```bash
curl -X POST http://localhost:8080/api/tenants \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试租户",
    "companyName": "测试公司",
    "contactPerson": "张三",
    "contactEmail": "zhangsan@example.com",
    "contactPhone": "13800138000",
    "status": "active",
    "currentVersion": "v1.0.0"
  }'
```

### 获取租户列表

```bash
curl http://localhost:8080/api/tenants/list?page=1&pageSize=20
```

### 添加功能开关

```bash
curl -X POST "http://localhost:8080/api/features?tenantId=1&featureName=数据分析&featureKey=analytics&enabled=1"
```

## 项目结构导览

### 后端关键文件

| 文件 | 说明 |
|------|------|
| `ProductOpsApplication.java` | 应用主启动类 |
| `controller/` | REST API 控制层 |
| `service/` | 业务逻辑层 |
| `mapper/` | 数据访问层 |
| `entity/` | 数据库实体类 |
| `config/` | 配置类（Swagger、MyBatis Plus等） |
| `application.yml` | 应用配置文件 |
| `schema.sql` | 数据库初始化脚本 |

### 前端关键文件

| 文件 | 说明 |
|------|------|
| `App.vue` | 根组件 |
| `main.ts` | 应用入口 |
| `router/` | 路由配置 |
| `pages/` | 页面组件 |
| `layouts/` | 布局组件 |
| `services/` | API 服务 |
| `vite.config.ts` | Vite 配置 |

## 常见问题

### Q: 启动时报错 "数据库连接失败"
**A:** 检查以下几点：
1. MySQL 服务是否运行
2. 数据库名称和连接字符串是否正确
3. 用户名和密码是否正确
4. 防火墙是否阻止了连接

### Q: 前端无法加载
**A:** 检查以下几点：
1. 后端服务是否正常运行
2. 前端是否正确配置了 API 代理
3. 浏览器控制台是否有错误信息

### Q: 如何修改应用端口
**A:** 编辑 `application.yml`：
```yaml
server:
  port: 9090
```

### Q: 如何查看 API 文档
**A:** 启动应用后访问：http://localhost:8080/api/swagger-ui.html

## 下一步

1. **了解项目架构**：阅读 `README.md`
2. **学习部署流程**：阅读 `DEPLOYMENT.md`
3. **开发新功能**：参考现有的 Controller、Service、Entity 模式
4. **查看 API 文档**：访问 Swagger UI

## 获取帮助

- 查看项目文档：`README.md`、`DEPLOYMENT.md`
- 查看 API 文档：http://localhost:8080/api/swagger-ui.html
- 检查日志输出：查看控制台或日志文件

祝您开发愉快！
