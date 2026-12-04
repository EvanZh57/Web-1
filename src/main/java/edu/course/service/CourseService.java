package edu.course.service;

import edu.course.model.Course;
import edu.course.model.Student;

import java.util.List;

/** 业务层接口：封装登录、选课、退课等用例，Controller 只调用本接口。 */
public interface CourseService {

    record MergeFailure(String courseId, String message) {
    }

    record MergeResult(List<String> merged, List<MergeFailure> failures) {
    }

    Student login(String studentId, String password);

    List<Course> getAllCourses();

    List<Course> search(String keyword);

    List<Course> getSelectedCourses(String studentId);

    /** 选课，成功返回 null，失败返回原因。 */
    String enroll(String studentId, String courseId);

    /** 退课，成功返回 null，失败返回原因。 */
    String drop(String studentId, String courseId);

    MergeResult merge(String studentId, List<String> courseIds);
}
