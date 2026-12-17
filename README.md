# 高校选课系统（course-system）

《WEB应用开发》实验指南（一）· 高校选课系统 —— 基于 Jakarta Servlet + 原生前端 + MySQL 的**四层分层架构**实现。

- **架构**：View（HTML/CSS/JS）→ Controller（Servlet）→ Service → DAO（→ 外部数据库），公共 Model 供后端各层复用
- **约束**：仅使用 Servlet API + JDK 标准库 + MySQL JDBC 驱动，不引入任何第三方框架

---

## 一、环境版本

| 项 | 版本 |
|---|---|
| JDK | 17（`maven.compiler.release=17`） |
| Maven | 3.9.x |
| Tomcat | 10.1.x（Jakarta Servlet 6.0） |
| MySQL | 8.x |
| 数据库驱动 | `com.mysql:mysql-connector-j:8.4.0` |

## 二、构建与部署

```bash
# 打包（生成 target/course-system.war）
mvn clean package

# 将 WAR 部署到 Tomcat 的 webapps 目录后启动，访问：
#   http://localhost:8080/course-system/index.html
```

前后端均部署到同一 Tomcat Web 应用，不启动额外前端服务。

## 三、数据库初始化与连接配置

1. 启动 MySQL，执行 `db/init.sql` 建库建表并写入统一实验数据（详见 `db/README.md`）。
2. 在启动 Tomcat 的进程中设置环境变量：

| 环境变量 | 说明 |
|---|---|
| `COURSE_DB_URL` | JDBC 连接地址，如 `jdbc:mysql://localhost:3306/course_system` |
| `COURSE_DB_USER` | 数据库账号 |
| `COURSE_DB_PASSWORD` | 数据库密码 |

3. 重启 Tomcat 使环境变量生效。

## 四、测试账号

| 学号 | 姓名 | 密码 |
|---|---|---|
| 20260001 | 张三 | demo123 |
| 20260002 | 李四 | demo456 |

## 五、HTTP API 简介

统一响应：`Content-Type: application/json; charset=UTF-8`、`Cache-Control: no-store`，顶层含 `code`（String）、`message`（String）、`data` 三个字段。

| 方法 | 路径 | 说明 | 成功 data |
|---|---|---|---|
| POST | `/api/login` | 登录（`studentId` / `password` 表单参数） | `{studentId, studentName}` |
| GET | `/api/courses` | 浏览可选课程（需有效会话） | 课程数组（`remaining > 0`） |

错误码：`SUCCESS` / `INVALID_CREDENTIALS`（401）/ `INVALID_PARAMETER`（400）/ `UNAUTHORIZED`（401）/ `INTERNAL_ERROR`（500）。

## 六、四层职责

| 层 | 目录 | 职责 |
|---|---|---|
| View | `src/main/webapp/` | 表单、交互、调用 API、渲染与错误提示 |
| Controller | `edu.course.controller` | Servlet 映射、参数解析、Session 管理、HTTP 状态码与 JSON 响应 |
| Service | `edu.course.service` | 验证学生身份、筛选可选课程 |
| DAO | `edu.course.dao` | 数据库连接、查询、结果映射与资源释放 |

公共 Model 位于 `edu.course.model`：`Student`、`StudentAccount`、`Course`。

## 七、验收测试

已完成并验证 `实验指南一` 第 11 节的测试清单（T01–T15），包括登录成功 / 学号或密码错误 / 参数无效 / 未登录访问 / 会话保持 / 清除 Cookie / 满员课程过滤 / 真实数据库查询（T14 修改 `remaining` 立即生效）/ 数据库不可用返回 500（T15）等。

## 八、已知问题

- 无。未实现注册、注销、选课、退课、验证码、分页、搜索等额外功能（按指南要求不增加）。

## 九、目录结构

```
course-system/
├── pom.xml
├── README.md
├── db/                          # 初始化脚本与说明
│   ├── init.sql
│   └── README.md
└── src/main/
    ├── java/edu/course/
    │   ├── controller/          # LoginServlet、CourseServlet
    │   ├── service/             # CourseService
    │   ├── dao/                 # CourseDao
    │   └── model/               # Student、StudentAccount、Course
    └── webapp/
        ├── index.html
        ├── courses.html
        ├── css/
        └── js/
```
