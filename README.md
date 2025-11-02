# 订单管理系统

基于Spring Boot开发的订单管理系统，支持订单管理和角色管理功能，实现了基于角色的访问控制（RBAC）。

## 功能特性

- **订单管理**：创建、查看、编辑和删除订单
- **角色管理**：管理系统角色（仅管理员可用）
- **权限控制**：
  - 销售角色（SALES）：只能访问订单管理模块
  - 管理员角色（ADMIN）：可以访问所有模块

## 技术栈

- Spring Boot 3.1.5
- Spring Security（权限控制）
- Spring Data JPA（数据持久化）
- Thymeleaf（模板引擎）
- H2 Database（内存数据库，便于开发测试）
- Maven（项目构建）

## 项目结构

```
order-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/example/ordermanagement/
│   │   │   ├── controller/      # 控制器层
│   │   │   ├── service/          # 服务层
│   │   │   ├── repository/       # 数据访问层
│   │   │   ├── entity/           # 实体类
│   │   │   ├── config/         # 配置类
│   │   │   └── OrderManagementApplication.java
│   │   └── resources/
│   │       ├── templates/        # Thymeleaf模板
│   │       ├── static/css/       # CSS样式
│   │       └── application.yml   # 应用配置
│   └── test/
└── pom.xml
```

## 快速开始

### 前置要求

- JDK 17 或更高版本
- Maven 3.6 或更高版本

### 运行步骤

1. **克隆或下载项目到本地**

2. **进入项目目录**
   ```bash
   cd order-management-system
   ```

3. **编译项目**
   ```bash
   mvn clean compile
   ```

4. **运行应用**
   ```bash
   mvn spring-boot:run
   ```

5. **访问应用**
   - 打开浏览器访问：http://localhost:8080
   - 系统会自动跳转到登录页面

### 测试账号

系统初始化时会自动创建以下测试账号：

**管理员账号：**
- 用户名：`admin`
- 密码：`admin123`
- 权限：可以访问所有模块（订单管理、角色管理）

**销售账号：**
- 用户名：`sales`
- 密码：`sales123`
- 权限：只能访问订单管理模块

## 功能说明

### 订单管理

- **查看订单列表**：显示所有订单（销售只能看到自己创建的订单，管理员可以看到所有订单）
- **新建订单**：创建新订单，系统自动生成订单号
- **编辑订单**：修改订单信息
- **删除订单**：删除订单（销售只能删除自己创建的订单）

### 角色管理（仅管理员）

- **查看角色列表**：显示所有角色
- **新建角色**：创建新角色
- **编辑角色**：修改角色信息
- **删除角色**：删除角色

## 数据库

项目使用H2内存数据库，数据存储在内存中，应用重启后数据会重置。

### 访问H2控制台

应用运行后，可以访问 http://localhost:8080/h2-console 来查看和管理数据库：

- JDBC URL: `jdbc:h2:mem:testdb`
- 用户名: `sa`
- 密码: （空）

## 权限说明

### 销售角色（SALES）

- ✅ 可以访问订单管理模块
- ✅ 可以查看、创建、编辑、删除自己的订单
- ❌ 无法访问角色管理模块
- ❌ 无法查看其他用户创建的订单

### 管理员角色（ADMIN）

- ✅ 可以访问所有模块
- ✅ 可以查看、创建、编辑、删除所有订单
- ✅ 可以管理角色
- ✅ 拥有系统所有权限

## 开发说明

### 修改数据库

如果需要使用其他数据库（如MySQL、PostgreSQL），需要：

1. 在`pom.xml`中添加对应的数据库驱动依赖
2. 修改`application.yml`中的数据库连接配置
3. 更新JPA方言配置

### 自定义权限

权限配置在`SecurityConfig.java`中，可以根据需要修改：

```java
.requestMatchers("/orders/**").hasAnyRole("ADMIN", "SALES")
.requestMatchers("/roles/**").hasRole("ADMIN")
```

## 注意事项

- 这是一个演示项目，适用于学习和开发环境
- 生产环境使用需要：
  - 更换为生产级数据库（MySQL、PostgreSQL等）
  - 加强密码加密和安全性
  - 添加更完善的异常处理
  - 实现日志记录
  - 添加单元测试和集成测试

## 许可证

MIT License

