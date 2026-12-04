# 高校选课系统（CourseSelectionSystem）

《WEB应用开发》实验指南（一）· 高校选课系统 —— 基于 Jakarta Servlet + Tomcat 的**五层分层架构**实现。

- **架构**：View（HTML/CSS/JS）→ Controller（Servlet）→ Service → DAO → Model
- **数据层**：JDBC + MySQL（默认 `course_system` 库），连接失败自动回退**内存实现**
- **约束**：仅使用 Servlet API + JDK 标准库 + MySQL JDBC 驱动，不引入任何第三方框架

---

## 一、环境要求

| 项 | 要求 |
|---|---|
| JDK | 17+（编译目标 `release=17`，本机 JDK 21 兼容） |
| Maven | 3.6+ |
| Tomcat | 10.1+（本机 11.0.27 已调通） |
| MySQL | 可选（8.x，本机 `localhost:3306`，账号 `root`/`123456`） |

---

## 二、构建与部署

```bash
# 1. 打包 WAR
mvn package

# 2. 部署：把 target/course-system.war 复制到 Tomcat 的 webapps 目录
#    cp target/course-system.war $CATALINA_HOME/webapps/

# 3. 启动 Tomcat 后访问
#    http://localhost:8080/course-system/index.html
```

> 应用启动时会**自动建库建表并写入种子数据**（幂等），无需手动初始化；如需手动建库可执行 `db/schema.sql`。

### 数据库连接（可选）

默认连接 `jdbc:mysql://localhost:3306/course_system`（`root`/`123456`）。可用环境变量覆盖：

| 环境变量 | 说明 | 默认 |
|---|---|---|
| `COURSE_DB_URL` | JDBC 连接串 | `jdbc:mysql://localhost:3306/course_system?...` |
| `COURSE_DB_USER` | 用户名 | `root` |
| `COURSE_DB_PASSWORD` | 密码 | `123456` |

**MySQL 连不上时**，`CourseDaoFactory` 会打印告警并自动回退到 `InMemoryCourseDao`（内存实现），功能完全一致，方便无数据库环境下演示。

---

## 三、测试账号

| 学号 | 姓名 | 密码 |
|---|---|---|
| 20260001 | 张三 | demo123 |
| 20260002 | 李四 | demo456 |

---

## 四、HTTP API

**统一响应**：`{"code": <int>, "message": "<文本>", "data": <任意>}`

**错误码**：`0 SUCCESS` / `1 INVALID_CREDENTIALS` / `2 INVALID_PARAMETER` / `3 UNAUTHORIZED` / `4 INTERNAL_ERROR`

| 方法 | 路径 | 说明 | 成功 data | 失败 |
|---|---|---|---|---|
| POST | `/api/login` | 登录（`studentId`/`password`/可选 `captcha`） | `{studentId, studentName}` | 1 / 2 |
| POST | `/api/login?action=logout` | 登出 | `null` | — |
| GET | `/api/login` | 登录状态 / SSO 顶号探测 | `{studentId, studentName}` | 3 UNAUTHORIZED |
| GET | `/api/courses` | 课程列表（需登录；`?keyword=` 搜索） | 课程数组 | 3 UNAUTHORIZED |
| GET | `/api/courses?public=1` | 匿名预览课程（加分项） | 课程数组 | — |
| POST | `/api/enroll` | 选课 / 退课（`action=enroll|drop` + `courseId`） | `null` | 2 / 3 |
| POST | `/api/enroll?action=merge` | 匿名购物车合并（多个 `courseId`） | `{merged, failures}` | 2 / 3 |
| GET | `/api/enroll` | 我的已选课程 | 课程数组 | 3 UNAUTHORIZED |
| GET | `/api/captcha` | 验证码图片（Session 存码） | PNG | — |

**课程字段**：`courseId` / `courseName` / `teacherName` / `credits` / `capacity` / `remaining` / `dayOfWeek` / `startPeriod` / `endPeriod` / `time`。

---

## 五、测试对照（T01–T15）

| 编号 | 场景 | 期望 |
|---|---|---|
| T01 | `20260001`/`demo123` 登录 | `code=0` |
| T02 | `20260002`/`demo456` 登录 | `code=0` |
| T03 | 错误密码 | `code=1` |
| T04 | 不存在账号 | `code=1` |
| T05 | 缺参数 | `code=2` |
| T06 | 未登录 `GET /api/courses` | `code=3`（401） |
| T07 | 已登录 `GET /api/courses` | `code=0`，返回全部 4 门（含已满） |
| T08 | 查看 CS003 | `remaining=0`（不可选） |
| T09 | 登录后携带 Cookie | `JSESSIONID` 保持会话 |
| T10 | 清除 Cookie 再请求 | `code=3` |
| T11 | 登出后再请求 | `code=3` |
| T12 | 分层验证 | DAO/Service/Model 职责分离 |
| T13 | Maven 打包 + Tomcat 部署 | `course-system.war` 可运行 |
| T14 | 选 CS003（满员） | 失败，remaining 不变 |
| T15 | 模拟 DAO 异常（选 `__FAIL__`） | `code=4`（500） |

**加分功能**：验证码登录、SSO 异地顶号（前端每 3s 轮询）、匿名选课+登录自动合并、课程搜索、时间冲突校验、12 学分上限校验。

---

## 六、目录结构

```
src/main/java/edu/course/
├── model/    Student / StudentAccount / Course（record）
├── dao/      CourseDao（接口）+ MysqlCourseDao + InMemoryCourseDao + CourseDaoFactory
├── service/  CourseService（接口）+ CourseServiceImpl
├── controller/ LoginServlet / CourseServlet / EnrollServlet / CaptchaServlet
└── util/     Json / CaptchaGenerator

src/main/webapp/
├── index.html        // 登录 + 课程列表（含验证码、匿名选课、搜索）
└── my-courses.html   // 我的选课（退课、学分汇总）

db/schema.sql         // MySQL 建表 + 种子数据
```
