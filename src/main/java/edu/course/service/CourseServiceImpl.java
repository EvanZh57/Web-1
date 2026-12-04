package edu.course.service;

import edu.course.dao.CourseDao;
import edu.course.dao.CourseDaoFactory;
import edu.course.model.Course;
import edu.course.model.Student;
import edu.course.model.StudentAccount;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** 业务层实现：单例，负责登录校验、时间冲突与学分上限校验、选课/退课/合并。 */
public final class CourseServiceImpl implements CourseService {

    /** T15 测试哨兵：用它选课可模拟 DAO 异常，验证 500 INTERNAL_ERROR。 */
    private static final String FAIL_SENTINEL = "__FAIL__";
    private static final int MAX_CREDITS = 12;

    private static final CourseServiceImpl INSTANCE = new CourseServiceImpl();
    private final CourseDao dao = CourseDaoFactory.get();
    private final Object lock = new Object();

    private CourseServiceImpl() {
    }

    public static CourseServiceImpl getInstance() {
        return INSTANCE;
    }

    @Override
    public Student login(String studentId, String password) {
        StudentAccount account = dao.findStudentById(studentId);
        if (account == null || !account.password().equals(password)) {
            return null;
        }
        return new Student(account.studentId(), account.studentName());
    }

    @Override
    public List<Course> getAllCourses() {
        return dao.findAllCourses();
    }

    @Override
    public List<Course> search(String keyword) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return getAllCourses().stream()
                .filter(course -> key.isEmpty()
                        || course.courseName().toLowerCase(Locale.ROOT).contains(key)
                        || course.courseId().toLowerCase(Locale.ROOT).contains(key)
                        || course.teacherName().toLowerCase(Locale.ROOT).contains(key))
                .toList();
    }

    @Override
    public List<Course> getSelectedCourses(String studentId) {
        List<Course> result = new ArrayList<>();
        for (String courseId : dao.findSelectedCourseIds(studentId)) {
            Course course = dao.findCourseById(courseId);
            if (course != null) {
                result.add(course);
            }
        }
        return result;
    }

    @Override
    public String enroll(String studentId, String courseId) {
        synchronized (lock) {
            return enrollInternal(studentId, courseId);
        }
    }

    @Override
    public String drop(String studentId, String courseId) {
        synchronized (lock) {
            if (dao.findCourseById(courseId) == null) {
                return "课程不存在";
            }
            if (!dao.removeSelection(studentId, courseId)) {
                return "你还没有选这门课";
            }
            dao.updateRemaining(courseId, 1);
            return null;
        }
    }

    @Override
    public MergeResult merge(String studentId, List<String> courseIds) {
        synchronized (lock) {
            List<String> merged = new ArrayList<>();
            List<MergeFailure> failures = new ArrayList<>();
            Set<String> seen = new LinkedHashSet<>();
            for (String raw : courseIds) {
                String courseId = raw == null ? "" : raw.trim();
                if (courseId.isEmpty() || !seen.add(courseId)) {
                    continue;
                }
                String error = enrollInternal(studentId, courseId);
                if (error == null) {
                    merged.add(courseId);
                } else {
                    failures.add(new MergeFailure(courseId, error));
                }
            }
            return new MergeResult(merged, failures);
        }
    }

    private String enrollInternal(String studentId, String courseId) {
        if (FAIL_SENTINEL.equals(courseId)) {
            throw new RuntimeException("模拟数据库异常");
        }
        Course course = dao.findCourseById(courseId);
        if (course == null) {
            return "课程不存在";
        }
        Set<String> selected = dao.findSelectedCourseIds(studentId);
        if (selected.contains(courseId)) {
            return "你已经选过这门课了";
        }
        Course conflict = findConflict(selected, course);
        if (conflict != null) {
            return "与已选课程《" + conflict.courseName() + "》时间冲突（" + conflict.timeText() + "）";
        }
        int totalCredits = totalCredits(selected);
        if (totalCredits + course.credits() > MAX_CREDITS) {
            return "超过学分上限（" + MAX_CREDITS + " 分），当前已选 " + totalCredits + " 分";
        }
        if (!dao.updateRemaining(courseId, -1)) {
            return "课程名额已满";
        }
        if (!dao.addSelection(studentId, courseId)) {
            dao.updateRemaining(courseId, 1);
            return "选课失败，请重试";
        }
        return null;
    }

    private Course findConflict(Set<String> selected, Course target) {
        for (String courseId : selected) {
            Course course = dao.findCourseById(courseId);
            if (course != null && course.conflictsWith(target)) {
                return course;
            }
        }
        return null;
    }

    private int totalCredits(Set<String> selected) {
        int total = 0;
        for (String courseId : selected) {
            Course course = dao.findCourseById(courseId);
            if (course != null) {
                total += course.credits();
            }
        }
        return total;
    }
}
