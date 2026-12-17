# 数据库初始化说明（MySQL）

## 一、数据库产品及版本

- 产品：MySQL
- 版本：8.x（本机使用 8.x，`localhost:3306`）
- 库名：`course_system`
- 驱动 Maven 坐标：`com.mysql:mysql-connector-j:8.4.0`

## 二、安装 / 启动

启动本机 MySQL 服务（以 Windows 为例）：

```powershell
net start mysql80
```

（服务名按实际安装情况可能不同，例如 `mysql`。）

## 三、初始化步骤

在项目根目录执行，输入数据库账号密码后导入：

```powershell
mysql -u root -p < db/init.sql
```

该脚本会：

1. 创建数据库 `course_system`（若不存在）；
2. 创建 `student`、`course` 两张表（若不存在）；
3. 清空并重新写入统一实验数据（学号 / 课程编号使用二进制排序规则，精确匹配）。

脚本可重复执行，不会破坏库中其他非实验数据。

## 四、环境变量设置

DAO 层通过 `System.getenv` 读取以下三个环境变量。请在**启动 Tomcat 的进程**中设置（修改后需重启 Tomcat 生效）：

| 环境变量 | 说明 | 示例 |
|---|---|---|
| `COURSE_DB_URL` | JDBC 连接地址 | `jdbc:mysql://localhost:3306/course_system` |
| `COURSE_DB_USER` | 数据库账号 | `root` |
| `COURSE_DB_PASSWORD` | 数据库密码 | `your_password` |

### 在 IDEA 中设置

Run/Debug Configurations → Tomcat → Environment variables 中添加以上三个变量。

### 在命令行中设置（PowerShell）

```powershell
$env:COURSE_DB_URL="jdbc:mysql://localhost:3306/course_system"
$env:COURSE_DB_USER="root"
$env:COURSE_DB_PASSWORD="your_password"
```

> 建议使用仅能访问实验数据的专用账号，不使用数据库管理员账号运行 Web 应用。

## 五、连接测试

初始化并配置环境变量后，启动应用，用浏览器访问：

```
POST http://localhost:8080/course-system/api/login
Content-Type: application/x-www-form-urlencoded; charset=UTF-8

studentId=20260001&password=demo123
```

返回 `code=SUCCESS` 即表示数据库连接正常。
