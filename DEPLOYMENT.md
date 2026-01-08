# 产品运营工具平台 - 部署指南

## 项目概述

这是一个基于 Spring Boot 3 + Vue 3 的 SaaS 租户管理后台系统，采用单体架构，支持本地 JAR 部署。

## 系统要求

### 后端要求
- Java 17 或更高版本
- Maven 3.6 或更高版本
- MySQL 8.0 或更高版本

### 前端要求
- Node.js 16 或更高版本
- npm 或 yarn

## 项目结构

```
product-ops-springboot/
├── src/                          # 后端源代码
│   ├── main/
│   │   ├── java/com/productops/
│   │   │   ├── controller/       # 控制层
│   │   │   ├── service/          # 业务层
│   │   │   ├── mapper/           # 数据访问层
│   │   │   ├── entity/           # 实体类
│   │   │   ├── dto/              # 数据传输对象
│   │   │   ├── config/           # 配置类
│   │   │   └── utils/            # 工具类
│   │   └── resources/
│   │       ├── application.yml   # 应用配置
│   │       └── schema.sql        # 数据库初始化脚本
│   └── test/                     # 测试代码
├── frontend/                      # 前端项目
│   ├── src/
│   │   ├── pages/                # 页面组件
│   │   ├── layouts/              # 布局组件
│   │   ├── services/             # API 服务
│   │   ├── router/               # 路由配置
│   │   └── App.vue               # 根组件
│   ├── package.json              # 前端依赖
│   └── vite.config.ts            # Vite 配置
├── pom.xml                        # 后端依赖
└── README.md                      # 项目说明
```

## 部署步骤

### 第一步：准备数据库

1. **创建数据库**
   ```bash
   mysql -u root -p
   CREATE DATABASE product_ops CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   USE product_ops;
   ```

2. **初始化数据库表**
   ```bash
   mysql -u root -p product_ops < src/main/resources/schema.sql
   ```

### 第二步：配置后端

1. **编辑数据库配置**
   
   修改 `src/main/resources/application.yml`：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/product_ops
       username: root
       password: your_password
       driver-class-name: com.mysql.cj.jdbc.Driver
   
   server:
     port: 8080
     servlet:
       context-path: /api
   ```

2. **编译后端项目**
   ```bash
   mvn clean package
   ```

   生成的 JAR 文件位于：`target/product-ops-platform-1.0.0.jar`

### 第三步：构建前端

1. **安装前端依赖**
   ```bash
   cd frontend
   npm install
   ```

2. **构建前端项目**
   ```bash
   npm run build
   ```

   生成的文件位于：`frontend/dist/`

3. **复制前端文件到后端**
   ```bash
   # 返回项目根目录
   cd ..
   
   # 创建静态文件目录
   mkdir -p src/main/resources/static
   
   # 复制前端构建文件
   cp -r frontend/dist/* src/main/resources/static/
   ```

4. **重新编译后端（包含前端文件）**
   ```bash
   mvn clean package
   ```

### 第四步：运行应用

1. **启动后端服务**
   ```bash
   java -jar target/product-ops-platform-1.0.0.jar
   ```

2. **访问应用**
   - 前端：http://localhost:8080
   - Swagger API 文档：http://localhost:8080/api/swagger-ui.html

## 本地开发

### 后端开发

1. **启动后端开发服务器**
   ```bash
   mvn spring-boot:run
   ```

   后端服务运行在 http://localhost:8080

### 前端开发

1. **启动前端开发服务器**
   ```bash
   cd frontend
   npm run dev
   ```

   前端应用运行在 http://localhost:5173

   前端会自动代理 `/api` 请求到后端 `http://localhost:8080`

## 自定义配置

### 修改服务端口

编辑 `src/main/resources/application.yml`：
```yaml
server:
  port: 9090  # 改为需要的端口
```

### 修改数据库连接

编辑 `src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://your-host:3306/product_ops
    username: your-username
    password: your-password
```

### 启用日志输出

编辑 `src/main/resources/application.yml`：
```yaml
logging:
  level:
    root: INFO
    com.productops: DEBUG
```

## API 文档

启动应用后，访问 Swagger UI 查看完整的 API 文档：
- http://localhost:8080/api/swagger-ui.html

## 主要 API 端点

### 租户管理
- `GET /api/tenants/list` - 获取租户列表
- `GET /api/tenants/{id}` - 获取租户详情
- `POST /api/tenants` - 创建租户
- `PUT /api/tenants/{id}` - 更新租户
- `DELETE /api/tenants/{id}` - 删除租户

### 功能开关
- `GET /api/features/{tenantId}` - 获取租户功能列表
- `POST /api/features` - 添加功能
- `PUT /api/features/toggle` - 切换功能开关
- `DELETE /api/features` - 删除功能

### 版本管理
- `GET /api/versions/{tenantId}` - 获取版本列表
- `POST /api/versions` - 创建版本
- `PUT /api/versions/{versionId}/activate` - 激活版本

### 资源统计
- `GET /api/resources/usage/{tenantId}` - 获取资源使用记录
- `POST /api/resources/record` - 记录资源消耗
- `GET /api/resources/stats` - 获取资源统计数据
- `GET /api/resources/stats/{tenantId}` - 获取租户资源统计

### 数据导出
- `GET /api/export/tenants/csv` - 导出租户列表为 CSV
- `GET /api/export/tenants/excel` - 导出租户列表为 Excel
- `GET /api/export/resources/csv` - 导出资源统计为 CSV
- `GET /api/export/resources/excel` - 导出资源统计为 Excel

## 常见问题

### Q: 如何修改应用名称？
A: 修改 `pom.xml` 中的 `<name>` 标签，以及 `src/main/resources/application.yml` 中的相关配置。

### Q: 如何添加新的 API 端点？
A: 
1. 在 `entity/` 中创建实体类
2. 在 `mapper/` 中创建 Mapper 接口
3. 在 `service/` 中创建 Service 接口和实现类
4. 在 `controller/` 中创建 Controller 类

### Q: 前端如何修改 API 地址？
A: 修改 `frontend/src/services/api.ts` 中的 `baseURL` 配置。

### Q: 如何启用 HTTPS？
A: 在 `application.yml` 中添加 SSL 配置，并将证书文件放在 `src/main/resources/` 目录下。

### Q: 如何处理跨域问题？
A: 在 `config/` 目录中创建 CORS 配置类，配置允许的来源和方法。

## 性能优化建议

1. **数据库优化**
   - 为常用查询字段添加索引
   - 使用数据库连接池
   - 定期清理过期数据

2. **缓存策略**
   - 使用 Redis 缓存热点数据
   - 实现多级缓存

3. **前端优化**
   - 启用代码分割
   - 使用懒加载
   - 压缩静态资源

4. **服务器优化**
   - 调整 JVM 堆内存大小
   - 使用 CDN 加速静态资源
   - 配置反向代理

## 监控和日志

### 日志文件位置
日志文件默认输出到控制台，可配置输出到文件：

编辑 `src/main/resources/application.yml`：
```yaml
logging:
  file:
    name: logs/application.log
  level:
    root: INFO
```

### 应用监控
访问 Actuator 端点查看应用状态：
- http://localhost:8080/api/actuator/health

## 备份和恢复

### 数据库备份
```bash
mysqldump -u root -p product_ops > backup.sql
```

### 数据库恢复
```bash
mysql -u root -p product_ops < backup.sql
```

## 故障排查

### 1. 数据库连接失败
- 检查 MySQL 服务是否运行
- 验证数据库连接字符串
- 检查用户名和密码

### 2. 前端无法连接后端
- 检查后端服务是否运行
- 验证 API 代理配置
- 检查防火墙设置

### 3. 端口被占用
```bash
# Linux/Mac
lsof -i :8080

# Windows
netstat -ano | findstr :8080
```

## 支持和反馈

如有问题或建议，请联系产品运营团队。

## 许可证

Apache License 2.0
