# 产品运营工具平台

一个基于 Spring Boot 3 + Vue 3 + MyBatis Plus 的 SaaS 租户管理后台系统。

## 技术栈

### 后端
- **Spring Boot 3.2.0** - 现代 Java Web 框架
- **MyBatis Plus 3.5.4** - ORM 框架，简化数据库操作
- **MySQL 8.0** - 数据库
- **Swagger/OpenAPI 3.0** - API 文档
- **Maven** - 项目构建工具

### 前端
- **Vue 3** - 渐进式 JavaScript 框架
- **TypeScript** - 类型安全的 JavaScript
- **Element Plus** - 企业级 UI 组件库
- **Vite** - 下一代前端构建工具

## 项目结构

```
product-ops-springboot/
├── src/
│   ├── main/
│   │   ├── java/com/productops/
│   │   │   ├── controller/      # 控制层
│   │   │   ├── service/         # 业务层
│   │   │   ├── mapper/          # 数据访问层
│   │   │   ├── entity/          # 实体类
│   │   │   ├── dto/             # 数据传输对象
│   │   │   ├── config/          # 配置类
│   │   │   └── utils/           # 工具类
│   │   └── resources/
│   │       ├── application.yml  # 应用配置
│   │       ├── schema.sql       # 数据库初始化脚本
│   │       └── mapper/          # MyBatis 映射文件
│   └── test/                    # 测试代码
├── pom.xml                      # Maven 依赖配置
└── README.md                    # 项目说明
```

## 核心功能

### 1. 租户管理（CRUD）
- 租户列表查询（支持分页、搜索、筛选）
- 租户创建、编辑、删除
- 租户详情查看

### 2. 功能开关管理
- 为租户配置功能模块
- 支持启用/禁用功能
- 功能权限控制

### 3. 版本控制
- 版本历史记录
- 版本激活/切换
- 版本信息管理

### 4. 资源统计
- 资源消耗记录
- 资源使用统计
- 数据可视化展示

### 5. 数据导出
- 支持 CSV 格式导出
- 支持 Excel 格式导出
- 自定义导出字段

## 快速开始

### 前置要求
- Java 17+
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+ (前端开发)

### 后端启动

1. **克隆项目**
   ```bash
   cd /home/ubuntu/product-ops-springboot
   ```

2. **配置数据库**
   - 修改 `src/main/resources/application.yml` 中的数据库连接信息
   - 执行 `src/main/resources/schema.sql` 初始化数据库

3. **编译项目**
   ```bash
   mvn clean package
   ```

4. **运行项目**
   ```bash
   java -jar target/product-ops-platform-1.0.0.jar
   ```

5. **访问 API 文档**
   - Swagger UI: http://localhost:8080/api/swagger-ui.html
   - OpenAPI JSON: http://localhost:8080/api/v3/api-docs

### 前端启动

1. **进入前端目录**
   ```bash
   cd frontend
   ```

2. **安装依赖**
   ```bash
   npm install
   ```

3. **启动开发服务器**
   ```bash
   npm run dev
   ```

4. **访问应用**
   - http://localhost:5173

## API 端点

### 租户管理
- `GET /api/tenants/list` - 获取租户列表
- `GET /api/tenants/{id}` - 获取租户详情
- `POST /api/tenants` - 创建租户
- `PUT /api/tenants/{id}` - 更新租户
- `DELETE /api/tenants/{id}` - 删除租户

### 功能开关
- `GET /api/features/{tenantId}` - 获取租户功能列表
- `POST /api/features` - 添加功能
- `PUT /api/features/{id}` - 更新功能
- `DELETE /api/features/{id}` - 删除功能

### 版本管理
- `GET /api/versions/{tenantId}` - 获取版本列表
- `POST /api/versions` - 创建版本
- `PUT /api/versions/{id}/activate` - 激活版本

### 资源统计
- `GET /api/resources/usage` - 获取资源使用记录
- `GET /api/resources/stats` - 获取资源统计数据
- `POST /api/resources/export` - 导出资源数据

## 数据库设计

### 表结构

#### tenants（租户表）
- id: 租户ID（主键）
- name: 租户名称
- company_name: 公司名称
- contact_person: 联系人
- contact_email: 联系邮箱
- contact_phone: 联系电话
- status: 租户状态（active/inactive/suspended）
- current_version: 当前版本
- created_at: 创建时间
- updated_at: 更新时间
- deleted: 逻辑删除标记

#### tenant_features（功能开关表）
- id: 功能开关ID
- tenant_id: 租户ID（外键）
- feature_name: 功能名称
- feature_key: 功能标识
- enabled: 是否启用
- created_at: 创建时间
- updated_at: 更新时间
- deleted: 逻辑删除标记

#### tenant_versions（版本表）
- id: 版本ID
- tenant_id: 租户ID（外键）
- version: 版本号
- description: 版本描述
- activated_at: 激活时间
- created_at: 创建时间
- deleted: 逻辑删除标记

#### resource_usage（资源消耗表）
- id: 记录ID
- tenant_id: 租户ID（外键）
- resource_type: 资源类型
- resource_name: 资源名称
- quantity: 数量
- unit: 单位
- cost: 成本
- recorded_at: 记录时间
- created_at: 创建时间
- deleted: 逻辑删除标记

## 配置说明

### application.yml 主要配置

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/product_ops
    username: root
    password: root

server:
  port: 8080
  servlet:
    context-path: /api
```

## 打包部署

### 打包为 JAR
```bash
mvn clean package
```

生成的 JAR 文件位于 `target/product-ops-platform-1.0.0.jar`

### 运行 JAR
```bash
java -jar product-ops-platform-1.0.0.jar
```

### 自定义配置运行
```bash
java -jar product-ops-platform-1.0.0.jar \
  --spring.datasource.url=jdbc:mysql://your-host:3306/product_ops \
  --spring.datasource.username=your-username \
  --spring.datasource.password=your-password \
  --server.port=8080
```

## 开发指南

### 添加新的 API 端点

1. **创建 Entity**（如果需要）
   ```java
   @Data
   @TableName("table_name")
   public class YourEntity {
       // 字段定义
   }
   ```

2. **创建 Mapper**
   ```java
   @Mapper
   public interface YourMapper extends BaseMapper<YourEntity> {
   }
   ```

3. **创建 Service**
   ```java
   public interface YourService extends IService<YourEntity> {
       // 业务方法
   }
   ```

4. **创建 Controller**
   ```java
   @RestController
   @RequestMapping("/your-endpoint")
   public class YourController {
       // API 方法
   }
   ```

### 代码规范

- 使用 Lombok 简化代码
- 使用 MyBatis Plus 的 LambdaQueryWrapper 进行查询
- 使用统一的 ApiResponse 返回结果
- 使用 @Transactional 管理事务
- 添加 Swagger 注解说明 API

## 常见问题

### Q: 如何修改数据库连接信息？
A: 修改 `src/main/resources/application.yml` 中的 `spring.datasource` 配置。

### Q: 如何启用日志输出？
A: 修改 `application.yml` 中的 `logging.level` 配置。

### Q: 如何添加新的依赖？
A: 在 `pom.xml` 中添加 `<dependency>` 标签，然后运行 `mvn clean install`。

## 许可证

Apache License 2.0

## 支持

如有问题或建议，请联系产品运营团队。
