-- 高校选课系统 建库建表及初始化脚本
-- 实验指南一 · 统一实验数据（所有学生完全一致）
--
-- 数据库产品：MySQL 8.x（推荐）
-- 执行方式：mysql -u <账号> -p < 本文件
-- 重复执行安全：使用 IF NOT EXISTS 建库建表，并用 DELETE 清空种子数据后重新插入，
-- 保证与统一数据完全一致；不会影响库中其他非实验数据表。
--
-- 学号与课程编号使用 utf8mb4_bin 排序规则，确保精确匹配（区分大小写、不忽略尾部空格）。

CREATE DATABASE IF NOT EXISTS course_system DEFAULT CHARACTER SET utf8mb4;

USE course_system;

CREATE TABLE IF NOT EXISTS student (
    student_id   VARCHAR(32)  CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
    student_name VARCHAR(64)  NOT NULL,
    password     VARCHAR(64)  NOT NULL,
    PRIMARY KEY (student_id)
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS course (
    course_id    VARCHAR(32)  CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
    course_name  VARCHAR(128) NOT NULL,
    teacher_name VARCHAR(64)  NOT NULL,
    credits      INT          NOT NULL,
    capacity     INT          NOT NULL,
    remaining    INT          NOT NULL,
    PRIMARY KEY (course_id)
) DEFAULT CHARSET = utf8mb4;

-- 统一种子数据
DELETE FROM course;
DELETE FROM student;

INSERT INTO student (student_id, student_name, password) VALUES
    ('20260001', '张三', 'demo123'),
    ('20260002', '李四', 'demo456');

INSERT INTO course (course_id, course_name, teacher_name, credits, capacity, remaining) VALUES
    ('CS001', 'Web应用开发', '王老师', 3, 40, 15),
    ('CS002', '计算机网络',   '李老师', 4, 50,  8),
    ('CS003', '数据库原理',   '张老师', 3, 40,  0),
    ('CS004', '操作系统',     '刘老师', 4, 60, 20);
