# JavaWeb Travel Project · 旅行预订系统

这是一个可以在本地体验的旅行预订项目。用户可以查酒店、机票、火车票和景点，选择预订项，再从个人中心查看订单。项目重点是让一次预订从 Vue 页面走到 Spring Boot 接口，最终写入 MySQL。

**第一次体验建议从酒店预订开始。** 在空的本地演示库启用下文的示例数据，登录后搜索酒店、查看房型并创建订单。先到用户中心确认订单，再尝试模拟支付并观察状态变化。演示数据不代表实时库存，模拟支付不会完成真实扣款。

**技术栈：** Vue 3 · Spring Boot · MyBatis · MySQL

## 系统架构概览

```mermaid
flowchart LR
  U["Vue 旅行预订界面"] --> A["Spring Boot Controller"]
  A --> B["Service 业务逻辑"]
  B --> C["MyBatis Mapper"]
  C <--> D[("MySQL")]
  B --> P["模拟支付 / 订单状态"]
  P --> B
  A --> U
```

以旅行查询、下单和订单状态流转为主要工程场景。模拟支付不是实际支付服务。

## 从一笔订单读懂代码

| 想看什么 | 从哪里开始 |
| --- | --- |
| 页面如何发起请求 | [Vue 页面](ctrip-clone/src/views/) 和 [订单 API](ctrip-clone/src/api/order.js) |
| 后端如何接收订单 | [OrderController](ctrip_backend_0.1/src/main/java/top/potatohub/ctrip/backend/controller/OrderController.java) |
| 订单如何生成编号、设置初始状态 | [OrderServiceV1](ctrip_backend_0.1/src/main/java/top/potatohub/ctrip/backend/service/OrderServiceV1.java) 在字段缺省时生成 UUID 并设为 `Pending` |
| 怎样查询当前用户的订单 | [OrderMapper](ctrip_backend_0.1/src/main/java/top/potatohub/ctrip/backend/mapper/OrderMapper.java) 提供按用户和订单编号查询的入口 |

## 本地运行

先创建独立的 MySQL 数据库 `ctrip_db`，不要指向已有业务库。[初始化程序](ctrip_backend_0.1/src/main/java/top/potatohub/ctrip/backend/config/DatabaseInitializer.java) 会在启动时建表，示例数据由开关控制。前后端分别在两个终端从仓库根目录启动。


后端需要 Java 8+ 和 MySQL。启动前至少配置以下环境变量：

```text
DB_URL=jdbc:mysql://localhost:3306/ctrip_db
DB_USERNAME=root
DB_PASSWORD=<your-database-password>
JWT_SECRET=<at-least-32-random-bytes>
```

仅在本地演示时可额外启用：

```text
SEED_DEMO_DATA=true
MOCK_PAYMENT_ENABLED=true
```

`SEED_DEMO_DATA` 会创建演示账号并刷新部分演示数据；`MOCK_PAYMENT_ENABLED` 会启用不具备真实签名校验的伪支付宝流程，二者都不应在生产环境开启。

```powershell
cd ctrip_backend_0.1
.\mvnw.cmd spring-boot:run
```

前端需要 Node.js 20.19+：

```powershell
cd ctrip-clone
npm ci
npm run dev
```

打开 Vite 输出的本地地址。开发服务器会把 `/api` 请求代理到 `http://localhost:8080`，若修改了后端端口，请同步调整 [Vite 配置](ctrip-clone/vite.config.js)。

## 验证

```powershell
cd ctrip_backend_0.1
.\mvnw.cmd test

cd ..\ctrip-clone
npm ci
npm run build
```

## 安全说明

- JWT 密钥和数据库凭据必须通过环境变量提供，不要提交到仓库。
- 用户资料接口只允许修改昵称和头像；邮箱、手机号、密码和权限需要独立验证流程。
- 当前未提供公开的“忘记密码”接口；接入邮件或短信服务并实现一次性验证码后再启用。
- 历史 SHA-512 密码会在用户成功登录时自动迁移到 BCrypt；完成迁移后应删除旧哈希兼容代码。


## 其他公开项目

[Me1ody AI Search](https://github.com/cottioverlook/me1ody-ai-search) 展示了另一种请求流程，从用户提问、检索网页到生成带出处的回答。
