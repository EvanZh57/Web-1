package edu.course.dao;

import edu.course.model.Course;
import edu.course.model.StudentAccount;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** 数据访问层：通过 JDBC 连接外部 MySQL 数据库，自行编写查询与结果映射。 */
public final class CourseDao {

    private final String url;
    private final String user;
    private final String password;

    static {
        // 容器内 DriverManager 可能先于本 webapp 类加载器初始化，需显式注册 MySQL 驱动
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public CourseDao() {
        this.url = System.getenv("COURSE_DB_URL");
        this.user = System.getenv("COURSE_DB_USER");
        this.password = System.getenv("COURSE_DB_PASSWORD");
    }

    private Connection open() throws SQLException {
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("未配置环境变量 COURSE_DB_URL");
        }
        return DriverManager.getConnection(url, user, password);
    }

    public StudentAccount findStudentById(String studentId) {
        if (studentId == null || studentId.isEmpty()) {
            return null;
        }
        String sql = "SELECT student_id, student_name, password FROM student WHERE student_id = ?";
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new StudentAccount(rs.getString("student_id"),
                            rs.getString("student_name"),
                            rs.getString("password"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询学生失败", e);
        }
    }

    public List<Course> findAllCourses() {
        String sql = "SELECT course_id, course_name, teacher_name, credits, capacity, remaining "
                + "FROM course ORDER BY course_id";
        List<Course> result = new ArrayList<>();
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Course(
                        rs.getString("course_id"),
                        rs.getString("course_name"),
                        rs.getString("teacher_name"),
                        rs.getInt("credits"),
                        rs.getInt("capacity"),
                        rs.getInt("remaining")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询课程失败", e);
        }
        return result;
    }
}
