# JavaWeb Travel Project · 旅行预订系统

![Booking → Pending → Paid → Refunded](docs/flow.svg)

这是一个可以在本地体验的旅行预订项目。用户可以查酒店、机票、火车票和景点，选择预订项，再从个人中心查看订单。项目重点是让一次预订从 Vue 页面走到 Spring Boot 接口，最终写入 MySQL。

**第一次体验建议从酒店预订开始。** 在空的本地演示库启用下文的示例数据，登录后搜索酒店、查看房型并创建订单。先到用户中心确认订单，再尝试模拟支付并观察状态变化。演示数据不代表实时库存，模拟支付不会完成真实扣款。

**技术栈：** Vue 3 · Spring Boot · MyBatis · MySQL

## 本地运行截图

2026-12-28 在 Windows 上用 Chromium 156 截取。Vue 运行在 5174，Spring Boot 运行在 8080，使用独立 MySQL 演示库。下图是房型列表与订单卡片的局部截图，灰条遮挡了订单号。房价和库存均为演示数据，酒店配图使用仓库自带示意图。

![酒店详情中的四种房型和预订按钮](docs/screenshots/selection.png)

**订单 A · 直接取消**　预订豪华套房，点击“仅创建订单，暂不支付”。在“我的订单”找到待支付记录，点击“取消订单”并确认，刷新后显示“已取消”。

![豪华套房订单取消后的状态](docs/screenshots/cancelled.png)

**订单 B · 模拟支付后退款**　预订标准间，点击“确认模拟支付”。页面把后端的 `Paid` 显示为“已完成”。点击“申请退款”并确认，刷新后显示“已退款”。整个过程不发生真实扣款或退款。

![模拟支付后出现申请退款按钮](docs/screenshots/paid.png)

![同一笔标准间订单退款后的状态](docs/screenshots/refund.png)

## 用两笔订单看懂取消逻辑

在 [本地演示环境](#本地运行) 中用同一个测试账号创建两笔订单。记录各自的订单号，然后分别走下面两条路径。图中展示的是预期的业务流程，付款与退款都只用于演示。

```mermaid
flowchart TD
  A[Vue 提交订单] --> B[Spring Boot 绑定当前用户]
  B --> C[MyBatis 写入 MySQL]
  C --> D[Pending 待付款]
  D -->|直接取消| E[Cancelled 已取消]
  D -->|模拟付款| F[Paid 已付款]
  F -->|取消| G[Refunded 已退款]
```

| 观察点 | 操作和预期 |
| --- | --- |
| 订单 A | 待付款时调用 `POST /api/orders/{id}/cancel`，再查询该订单，预期状态为 `Cancelled`。 |
| 订单 B | 先调用 `POST /api/orders/{id}/pay`，确认状态为 `Paid`，随后取消，预期状态为 `Refunded`。 |
| 重复取消 | 对已取消或已退款的记录再次执行取消，服务应拒绝请求。刷新后核对状态是否保持。 |

从浏览器的网络面板查看请求，用 `GET /api/orders/{id}` 对照页面显示。取消分支由 `OrderServiceV1.cancelOrder` 根据当前用户和订单状态决定。若看到退款状态，只表示本地记录已更新。

## 从一笔订单读懂代码

| 想看什么 | 从哪里开始 |
| --- | --- |
| 页面如何发起请求 | [Vue 页面](ctrip-clone/src/views/) 和 [订单 API](ctrip-clone/src/api/order.js) |
| 后端如何接收订单 | [OrderController](ctrip_backend_0.1/src/main/java/top/potatohub/ctrip/backend/controller/OrderController.java) |
| 订单如何生成编号、设置初始状态 | [OrderServiceV1](ctrip_backend_0.1/src/main/java/top/potatohub/ctrip/backend/service/OrderServiceV1.java) 在创建订单时统一生成新的 UUID 作为订单编号，并将初始状态设为 `Pending` |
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

按锁文件中 Vite 的要求，前端使用 Node.js 20.19.0 及以上的 20.x 版本，或 22.12.0 及以上版本。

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
