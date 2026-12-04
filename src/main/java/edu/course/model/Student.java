package edu.course.model;

/** 学生身份（不含密码），登录成功后返回给前端并存入 Session。 */
public record Student(String studentId, String studentName) {
}
