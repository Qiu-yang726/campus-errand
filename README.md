# 校园跑腿服务系统（帮帮跑）

《数字化系统开发课程设计》课程设计源代码
广东理工学院 信息技术学院 · 24 本科软件工程 智能软件开发 1 班
小组成员：张正彬（2412402100130，组长）、邱铭洋（2412402100116）、林鸿泽（2412402100117）、郭俊强（2412402100128）
指导教师：孟晓伟

## 一、项目结构

```
campus-errand/
├── campus-errand-server/     后端：Spring Boot 2.7 + MyBatis-Plus + MySQL 8 + Redis
│   ├── pom.xml
│   ├── sql 说明见根目录 sql/
│   └── src/main/java/com/campus/errand/
│       ├── common/           统一返回、业务异常、全局异常处理
│       ├── config/           分页插件、跨域、拦截器、密码加密、演示数据初始化
│       ├── controller/       认证、任务、订单、跑腿员、钱包、评价、分类、AI、统计
│       ├── service/          业务逻辑（发布冻结、抢单加锁、结算抽成、信用分联动）
│       ├── mapper/           MyBatis-Plus 数据访问 + 统计 SQL
│       ├── entity/           8 张表对应实体
│       ├── dto / vo          请求参数与返回对象
│       ├── interceptor/      JWT 登录拦截
│       ├── task/             超时任务定时释放
│       └── util/             JWT、编号生成、地理距离、敏感词、大模型客户端
├── campus-errand-web/        网页端：Vue 3 + Vite + Element Plus + ECharts
│   └── src/{api,views,layout,router,store,utils}
├── app/                      移动端：uni-app（H5 / 微信小程序）
│   └── src/pages/{index,publish,order,mine}
├── sql/campus_errand.sql     建库建表脚本（8 张表）
└── docs/接口说明.md           接口清单与调用示例
```

## 二、运行环境

| 组件 | 版本要求 |
| --- | --- |
| JDK | 1.8 及以上 |
| Maven | 3.6+ |
| MySQL | 8.0 |
| Redis | 5.0+（用于验证码、令牌、编号自增） |
| Node.js | 18+（网页端与移动端 H5） |

## 三、启动步骤

1. **建表**：用 Navicat 或命令行执行 `sql/campus_errand.sql`。
2. **改配置**：在 `campus-errand-server/src/main/resources/application.yml` 中修改数据库账号密码、Redis 地址；
   大模型接口把 `ai.api-key` 换成自己的密钥，或设置环境变量 `AI_API_KEY`（不配置也能跑，AI 客服会返回兜底话术）。
3. **启动后端**：
   ```bash
   cd campus-errand-server
   mvn spring-boot:run
   ```
   首次启动会自动写入演示账号与任务分类，控制台提示 `http://localhost:8080`。
4. **启动网页端**：
   ```bash
   cd campus-errand-web
   npm install
   npm run dev
   ```
   浏览器打开 http://localhost:5173 ，接口通过 Vite 代理转发到 8080。
5. **启动移动端（H5）**：
   ```bash
   cd app
   npm install
   npm run dev:h5
   ```
   手机浏览器打开 http://localhost:5174 ；微信小程序用 HBuilderX 导入本目录后运行到微信开发者工具。

## 四、演示账号（首次启动自动创建，密码均为 123456）

| 账号 | 角色 | 说明 |
| --- | --- | --- |
| admin | 管理员 | 认证审核、任务管理、数据大屏 |
| runner01 / runner02 / runner03 | 跑腿员 | 抢单、配送、结算（对应邱铭洋、林鸿泽、郭俊强） |
| 2024001 | 学生 | 发布任务、评价（张正彬） |
| 2024002 | 学生 | 发布任务 |

## 五、核心业务规则（与课程设计报告第 3、4 章一致）

- 发布任务：余额校验 → 冻结悬赏金额 → 落库 → 写钱包流水；
- 抢单：认证通过 + 信用分 ≥ 60 + 进行中订单 < 3 → **带状态条件的更新语句**抢锁，防止并发重复接单；
- 订单状态机：`pending → accepted → delivering → finished`，取消只允许在 `pending`；
- 结算：订单完成时按 10% 抽取平台佣金，90% 结算给跑腿员，冻结金额解冻；
- 超时释放：`@Scheduled` 每 5 分钟扫描过期任务，置为 `expired` 并原路退款；
- 信用分：5 星 +2、4 星 +1、3 星 0、2 星 -2、1 星 -4，区间 0–100，低于 60 暂停接单；
- AI 客服：系统提示词注入平台规则与用户身份，取最近 3 轮上下文，失败返回兜底话术，会话与 token 消耗落库。

## 六、接口清单

| 模块 | 方法与路径 |
| --- | --- |
| 认证 | GET /api/auth/captcha、POST /api/auth/login、POST /api/auth/register、POST /api/auth/logout、GET /api/auth/me、PUT /api/auth/password |
| 任务 | POST /api/task、GET /api/task/page、GET /api/task/{id}、GET /api/task/nearby、PUT /api/task/accept/{id}、PUT /api/task/cancel/{id} |
| 订单 | GET /api/order/page、GET /api/order/{id}、GET /api/order/{id}/track、PUT /api/order/{id}/status |
| 跑腿员 | POST /api/runner/cert、GET /api/runner/cert/mine、GET /api/runner/page、PUT /api/runner/audit |
| 钱包 | GET /api/wallet/summary、GET /api/wallet/records、POST /api/wallet/recharge、POST /api/wallet/withdraw |
| 评价 | POST /api/review、GET /api/review/page、PUT /api/review/reply/{id}、GET /api/review/avg |
| 分类 | GET /api/category/list、POST /api/category、DELETE /api/category/{id} |
| AI | POST /api/ai/chat、GET /api/ai/history |
| 统计 | GET /api/stat/overview?date=YYYY-MM-DD |

所有接口统一返回 `{ code, message, data }`，除登录、验证码外均需请求头 `Authorization: Bearer <token>`。

## 七、代码管理说明

- 建议分组：`server`（张正彬）、`web`（邱铭洋）、`app + sql`（林鸿泽）、`测试与文档`（郭俊强）。
- 组长需在 Gitee / GitHub 建立**公开**仓库，把仓库地址提交到博思平台，并按任务书要求把地址保留在文档中。
- 提交前请删除 `target/`、`node_modules/`、`dist/` 等编译产物（各目录已提供 `.gitignore`）。

## 八、注意事项

- 演示环境的充值、提现为模拟流程，未接入真实支付；证件照片、任务图片使用图片地址占位。
- 身份证号在页面展示前应做脱敏（`410***********1234`），真实项目需补齐。
- Redis 不可用时验证码、令牌校验会失败，请先启动 Redis。
