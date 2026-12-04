package edu.course.model;

/** 学生账户：DAO 层的存储单元，包含学号、姓名与登录密码；密码不对外序列化。 */
public record StudentAccount(String studentId, String studentName, String password) {
}
