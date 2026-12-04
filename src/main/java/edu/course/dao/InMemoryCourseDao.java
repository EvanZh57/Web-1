package edu.course.dao;

import edu.course.model.Course;
import edu.course.model.StudentAccount;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 内存形式数据库：MySQL 不可用时回退使用，数据与 schema.sql 保持一致。 */
public final class InMemoryCourseDao implements CourseDao {

    private final Map<String, StudentAccount> students = new LinkedHashMap<>();
    private final Map<String, Course> courses = new LinkedHashMap<>();
    private final Map<String, Set<String>> selections = new LinkedHashMap<>();

    public InMemoryCourseDao() {
        students.put("20260001", new StudentAccount("20260001", "张三", "demo123"));
        students.put("20260002", new StudentAccount("20260002", "李四", "demo456"));

        courses.put("CS001", new Course("CS001", "Web应用开发", "张老师", 3, 40, 15, 1, 1, 2));
        courses.put("CS002", new Course("CS002", "数据库原理", "李老师", 4, 50, 8, 1, 3, 4));
        courses.put("CS003", new Course("CS003", "计算机网络", "王老师", 3, 40, 0, 2, 1, 2));
        courses.put("CS004", new Course("CS004", "软件工程", "赵老师", 4, 60, 20, 2, 3, 4));
    }

    @Override
    public synchronized StudentAccount findStudentById(String studentId) {
        return students.get(studentId);
    }

    @Override
    public synchronized List<Course> findAllCourses() {
        return new ArrayList<>(courses.values());
    }

    @Override
    public synchronized Course findCourseById(String courseId) {
        return courses.get(courseId);
    }

    @Override
    public synchronized boolean updateRemaining(String courseId, int delta) {
        Course course = courses.get(courseId);
        if (course == null || course.remaining() + delta < 0) {
            return false;
        }
        courses.put(courseId, withRemaining(course, course.remaining() + delta));
        return true;
    }

    @Override
    public synchronized Set<String> findSelectedCourseIds(String studentId) {
        Set<String> selected = selections.get(studentId);
        return selected == null ? Set.of() : new LinkedHashSet<>(selected);
    }

    @Override
    public synchronized boolean addSelection(String studentId, String courseId) {
        return selections.computeIfAbsent(studentId, key -> new LinkedHashSet<>()).add(courseId);
    }

    @Override
    public synchronized boolean removeSelection(String studentId, String courseId) {
        Set<String> selected = selections.get(studentId);
        return selected != null && selected.remove(courseId);
    }

    private static Course withRemaining(Course course, int remaining) {
        return new Course(course.courseId(), course.courseName(), course.teacherName(),
                course.credits(), course.capacity(), remaining,
                course.dayOfWeek(), course.startPeriod(), course.endPeriod());
    }
}
