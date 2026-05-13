# 项目启动操作指南（Docker版 / 非Docker版）

> 适用仓库：`D:\new1\hanye-take-out`
>
> 当前三端说明：
> - 用户端 H5 + 骑手端 H5：同一个前端项目 `hanye-take-out-uniapp`（登录页切换角色）
> - 管理端：`hanye-take-out-vue3`
> - 后端：`hanye-take-out-springboot3`（端口 `8081`）

## 0. 环境准备

- JDK：17+
- Maven：3.9+
- Node.js：16+（推荐 20）
- npm：随 Node 安装
- MySQL：8.x
- Redis：7.x
- Docker Desktop（Docker 方案需要）

---

## 1. Docker版（推荐）

本方案使用 Docker 启动 **MySQL + Redis + 后端**，前端本地 `npm` 启动。

## 1.1 启动后端依赖（MySQL、Redis）

在 PowerShell 执行：

```powershell
# 1) 创建网络（已存在会报错，可忽略）
docker network create hanye-net

# 2) MySQL
# 如本机 3306 已被占用，可改成 -p 3307:3306，并在后端 JDBC URL 同步改端口
docker run -d --name hanye-mysql --network hanye-net `
  -e MYSQL_ROOT_PASSWORD=1234 `
  -p 3306:3306 `
  mysql:8.0 --default-authentication-plugin=mysql_native_password

# 3) Redis（容器内 6379，要求密码 123456）
# 如本机 6380 被占用，可改宿主端口，例如 -p 55000:6379
docker run -d --name hanye-redis --network hanye-net `
  -p 6380:6379 `
  redis:7.2 redis-server --requirepass 123456
```

## 1.2 初始化数据库

在仓库根目录 `D:\new1\hanye-take-out` 执行：

```powershell
docker exec -i hanye-mysql mysql -uroot -p1234 < .\hanye-take-out.sql
docker exec -i hanye-mysql mysql -uroot -p1234 < .\campus-dispatch.sql
docker exec -i hanye-mysql mysql -uroot -p1234 < .\h5-auth.sql
```

> SQL 导入顺序建议：
> 1. `hanye-take-out.sql`
> 2. `campus-dispatch.sql`
> 3. `h5-auth.sql`

## 1.3 构建后端 Jar

```powershell
cd D:\new1\hanye-take-out\hanye-take-out-springboot3
mvn -pl server -am clean package -DskipTests
```

成功后 Jar 路径通常为：

- `D:\new1\hanye-take-out\hanye-take-out-springboot3\server\target\server-1.0-SNAPSHOT.jar`

## 1.4 启动后端容器

```powershell
docker run -d --name hanye-backend --network hanye-net `
  -p 8081:8081 `
  -v "D:\new1\hanye-take-out\hanye-take-out-springboot3\server\target\server-1.0-SNAPSHOT.jar:/app/app.jar" `
  eclipse-temurin:17-jre `
  java -jar /app/app.jar `
  --spring.profiles.active=dev `
  --hanye.datasource.driver-class-name=com.mysql.cj.jdbc.Driver `
  --hanye.datasource.url=jdbc:mysql://hanye-mysql:3306/hanye_take_out `
  --hanye.datasource.username=root `
  --hanye.datasource.password=1234 `
  --hanye.redis.host=hanye-redis `
  --hanye.redis.port=6379 `
  --hanye.redis.password=123456 `
  --hanye.redis.database=1
```

查看日志：

```powershell
docker logs -f hanye-backend
```

## 1.5 启动前端（用户/骑手 H5、管理端）

### 1.5.1 用户端/骑手端 H5（uniapp）

```powershell
cd D:\new1\hanye-take-out\hanye-take-out-uniapp
npm install
npm run dev:h5
```

- 默认地址一般是：`http://localhost:5173`
- 用户端和骑手端是同一个页面，登录页切换“用户登录 / 骑手登录”。

### 1.5.2 管理端（vue3）

```powershell
cd D:\new1\hanye-take-out\hanye-take-out-vue3
npm install
npm run dev -- --port 5174
```

- 建议管理端用 `5174`，避免和 uniapp H5 端口冲突。
- 访问：`http://localhost:5174`

## 1.6 启动成功自检

```powershell
# 后端
Invoke-WebRequest -UseBasicParsing http://localhost:8081

# 用户/骑手 H5
Invoke-WebRequest -UseBasicParsing http://localhost:5173

# 管理端（如果已启动）
Invoke-WebRequest -UseBasicParsing http://localhost:5174
```

> 说明：后端根路径返回 404 也可能是“服务已启动”的正常现象（未定义 `/` 路由）。

## 1.7 停止与清理

```powershell
# 停止
docker stop hanye-backend hanye-mysql hanye-redis

# 删除容器（可选）
docker rm hanye-backend hanye-mysql hanye-redis

# 删除网络（可选）
docker network rm hanye-net
```

---

## 2. 非 Docker 版（本机安装）

本方案 MySQL、Redis、后端、前端全部本机启动。

## 2.1 启动 MySQL 与 Redis

- MySQL：确保可用 `root/1234`（或你自己的账号密码）
- Redis：确保可用，建议端口 `6380`、密码 `123456`

> 若你本机 Redis 是 `6379` 且无密码，后面要改 `application-dev.yml`。

## 2.2 初始化数据库

在 MySQL 客户端导入：

1. `hanye-take-out.sql`
2. `campus-dispatch.sql`
3. `h5-auth.sql`

示例（PowerShell + mysql 命令行）：

```powershell
cd D:\new1\hanye-take-out
mysql -uroot -p1234 < .\hanye-take-out.sql
mysql -uroot -p1234 < .\campus-dispatch.sql
mysql -uroot -p1234 < .\h5-auth.sql
```

## 2.3 配置后端连接

编辑文件：

- `D:\new1\hanye-take-out\hanye-take-out-springboot3\server\src\main\resources\application-dev.yml`

至少确认：

```yaml
hanye:
  datasource:
    url: jdbc:mysql://localhost:3306/hanye_take_out
    username: root
    password: 1234
  redis:
    host: localhost
    port: 6380
    password: 123456
    database: 1
```

> 如果你的 Redis 在 `6379` 且无密码，改为：
>
> - `port: 6379`
> - `password:`（留空）

## 2.4 启动后端

```powershell
cd D:\new1\hanye-take-out\hanye-take-out-springboot3
mvn -pl server -am spring-boot:run -Dspring-boot.run.profiles=dev
```

启动成功后监听：`http://localhost:8081`

## 2.5 启动前端

### 2.5.1 用户/骑手 H5

```powershell
cd D:\new1\hanye-take-out\hanye-take-out-uniapp
npm install
npm run dev:h5
```

### 2.5.2 管理端（可选）

```powershell
cd D:\new1\hanye-take-out\hanye-take-out-vue3
npm install
npm run dev -- --port 5174
```

---

## 3. 常见问题

### 3.1 用户端接口 401

- 检查后端是否启动在 `8081`
- 检查是否已登录（H5 登录后 token 存在）
- 检查数据库是否执行了 `h5-auth.sql`（H5 账号密码依赖）

### 3.2 管理端请求失败

- 管理端代理写死了 `/api -> http://localhost:8081/admin`
- 后端不是 `8081` 时，需要改 `hanye-take-out-vue3/vite.config.ts`

### 3.3 端口冲突

- `5173` 被占用：
  - 管理端：`npm run dev -- --port 5174`
  - uniapp：`npm run dev:h5 -- --port 5175`

### 3.4 Docker 后端连不上 Redis/MySQL

- 若使用容器名连接，后端容器要和 MySQL/Redis 在同一 `docker network`
- 若使用 `host.docker.internal`，确保宿主服务端口映射正确

---

## 4. 推荐启动顺序

1. 启动 MySQL、Redis
2. 导入 SQL
3. 启动后端（8081）
4. 启动 uniapp H5（用户/骑手）
5. 启动管理端（可选）

按此顺序可最大程度减少“前端能开但接口全报错”的问题。
