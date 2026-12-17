package edu.course.service;

import edu.course.dao.CourseDao;
import edu.course.model.Course;
import edu.course.model.Student;
import edu.course.model.StudentAccount;

import java.util.ArrayList;
import java.util.List;

/** 业务逻辑层：验证学生身份、筛选可选课程。 */
public final class CourseService {

    private final CourseDao dao;

    public CourseService(CourseDao dao) {
        if (dao == null) {
            throw new NullPointerException("dao");
        }
        this.dao = dao;
    }

    public Student login(String studentId, String password) {
        if (studentId == null || studentId.isBlank() || password == null || password.isBlank()) {
            return null;
        }
        StudentAccount account = dao.findStudentById(studentId);
        if (account == null || !account.password().equals(password)) {
            return null;
        }
        return new Student(account.studentId(), account.studentName());
    }

    public List<Course> getAvailableCourses() {
        List<Course> result = new ArrayList<>();
        for (Course course : dao.findAllCourses()) {
            if (course.remaining() > 0) {
                result.add(course);
            }
        }
        return result;
    }
}
