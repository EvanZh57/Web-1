package edu.course.dao;

import edu.course.model.Course;
import edu.course.model.StudentAccount;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** 基于 JDBC 的 MySQL 实现：启动时自动建表并写入种子数据（幂等）。 */
public final class MysqlCourseDao implements CourseDao {

    private final String url;
    private final String user;
    private final String password;

    public MysqlCourseDao(String url, String user, String password) throws SQLException {
        this.url = url;
        this.user = user;
        this.password = password;
        initSchema();
    }

    private Connection open() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private void initSchema() throws SQLException {
        try (Connection conn = open(); Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS student (" +
                    "student_id VARCHAR(32) PRIMARY KEY," +
                    "student_name VARCHAR(64) NOT NULL," +
                    "password VARCHAR(64) NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS course (" +
                    "course_id VARCHAR(32) PRIMARY KEY," +
                    "course_name VARCHAR(128) NOT NULL," +
                    "teacher_name VARCHAR(64) NOT NULL," +
                    "credits INT NOT NULL," +
                    "capacity INT NOT NULL," +
                    "remaining INT NOT NULL," +
                    "day_of_week INT NOT NULL DEFAULT 0," +
                    "start_period INT NOT NULL DEFAULT 0," +
                    "end_period INT NOT NULL DEFAULT 0)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS selection (" +
                    "student_id VARCHAR(32) NOT NULL," +
                    "course_id VARCHAR(32) NOT NULL," +
                    "PRIMARY KEY (student_id, course_id))");

            if (count(st, "student") == 0) {
                st.executeUpdate("INSERT INTO student (student_id, student_name, password) VALUES " +
                        "('20260001', '张三', 'demo123'), ('20260002', '李四', 'demo456')");
            }
            if (count(st, "course") == 0) {
                st.executeUpdate("INSERT INTO course (course_id, course_name, teacher_name, credits, capacity, remaining, day_of_week, start_period, end_period) VALUES " +
                        "('CS001', 'Web应用开发', '张老师', 3, 40, 15, 1, 1, 2)," +
                        "('CS002', '数据库原理', '李老师', 4, 50, 8, 1, 3, 4)," +
                        "('CS003', '计算机网络', '王老师', 3, 40, 0, 2, 1, 2)," +
                        "('CS004', '软件工程', '赵老师', 4, 60, 20, 2, 3, 4)");
            }
        }
    }

    private static int count(Statement st, String table) throws SQLException {
        try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Override
    public StudentAccount findStudentById(String studentId) {
        String sql = "SELECT student_id, student_name, password FROM student WHERE student_id = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new StudentAccount(rs.getString("student_id"),
                            rs.getString("student_name"), rs.getString("password"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询学生失败", e);
        }
    }

    @Override
    public List<Course> findAllCourses() {
        String sql = "SELECT course_id, course_name, teacher_name, credits, capacity, remaining, " +
                "day_of_week, start_period, end_period FROM course";
        List<Course> result = new ArrayList<>();
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapCourse(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询课程失败", e);
        }
        return result;
    }

    @Override
    public Course findCourseById(String courseId) {
        String sql = "SELECT course_id, course_name, teacher_name, credits, capacity, remaining, " +
                "day_of_week, start_period, end_period FROM course WHERE course_id = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCourse(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询课程失败", e);
        }
    }

    @Override
    public boolean updateRemaining(String courseId, int delta) {
        String sql = "UPDATE course SET remaining = remaining + ? WHERE course_id = ? AND remaining + ? >= 0";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setString(2, courseId);
            ps.setInt(3, delta);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("更新名额失败", e);
        }
    }

    @Override
    public Set<String> findSelectedCourseIds(String studentId) {
        String sql = "SELECT course_id FROM selection WHERE student_id = ?";
        Set<String> result = new LinkedHashSet<>();
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(rs.getString("course_id"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询选课记录失败", e);
        }
        return result;
    }

    @Override
    public boolean addSelection(String studentId, String courseId) {
        String sql = "INSERT INTO selection (student_id, course_id) VALUES (?, ?)";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, courseId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            throw new RuntimeException("写入选课记录失败", e);
        }
    }

    @Override
    public boolean removeSelection(String studentId, String courseId) {
        String sql = "DELETE FROM selection WHERE student_id = ? AND course_id = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, courseId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("删除选课记录失败", e);
        }
    }

    private static Course mapCourse(ResultSet rs) throws SQLException {
        return new Course(rs.getString("course_id"), rs.getString("course_name"),
                rs.getString("teacher_name"), rs.getInt("credits"), rs.getInt("capacity"),
                rs.getInt("remaining"), rs.getInt("day_of_week"),
                rs.getInt("start_period"), rs.getInt("end_period"));
    }
}
