package edu.course.dao;

import edu.course.model.Course;
import edu.course.model.StudentAccount;

import java.util.List;
import java.util.Set;

/** 数据访问接口：把「数据库」抽象成一组方法，Service/Controller 只依赖本接口。 */
public interface CourseDao {

    StudentAccount findStudentById(String studentId);

    List<Course> findAllCourses();

    Course findCourseById(String courseId);

    /** 剩余名额增减（delta 为负表示选课、为正表示退课），名额不足或课程不存在返回 false。 */
    boolean updateRemaining(String courseId, int delta);

    Set<String> findSelectedCourseIds(String studentId);

    boolean addSelection(String studentId, String courseId);

    boolean removeSelection(String studentId, String courseId);
}
