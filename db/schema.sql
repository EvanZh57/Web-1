-- 在线选课系统 MySQL 建库建表脚本（与 MysqlCourseDao 自动建表逻辑一致）
-- 应用启动时也会自动执行等价语句（createDatabaseIfNotExist + CREATE TABLE IF NOT EXISTS），
-- 本脚本用于手动初始化或课堂演示讲解。

CREATE DATABASE IF NOT EXISTS course_system DEFAULT CHARACTER SET utf8mb4;

USE course_system;

CREATE TABLE IF NOT EXISTS student (
    student_id   VARCHAR(32) PRIMARY KEY,
    student_name VARCHAR(64) NOT NULL,
    password     VARCHAR(64) NOT NULL
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS course (
    course_id    VARCHAR(32) PRIMARY KEY,
    course_name  VARCHAR(128) NOT NULL,
    teacher_name VARCHAR(64)  NOT NULL,
    credits      INT          NOT NULL,
    capacity     INT          NOT NULL,
    remaining    INT          NOT NULL,
    day_of_week  INT          NOT NULL DEFAULT 0,
    start_period INT          NOT NULL DEFAULT 0,
    end_period   INT          NOT NULL DEFAULT 0
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS selection (
    student_id VARCHAR(32) NOT NULL,
    course_id  VARCHAR(32) NOT NULL,
    PRIMARY KEY (student_id, course_id)
) DEFAULT CHARSET = utf8mb4;

-- 种子数据（幂等）
INSERT IGNORE INTO student (student_id, student_name, password) VALUES
    ('20260001', '张三', 'demo123'),
    ('20260002', '李四', 'demo456');

INSERT IGNORE INTO course
    (course_id, course_name, teacher_name, credits, capacity, remaining, day_of_week, start_period, end_period)
VALUES
    ('CS001', 'Web应用开发', '张老师', 3, 40, 15, 1, 1, 2),
    ('CS002', '数据库原理',   '李老师', 4, 50,  8, 1, 3, 4),
    ('CS003', '计算机网络',   '王老师', 3, 40,  0, 2, 1, 2),
    ('CS004', '软件工程',     '赵老师', 4, 60, 20, 2, 3, 4);
