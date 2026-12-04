package edu.course.controller;

import edu.course.model.Course;
import edu.course.model.Student;
import edu.course.service.CourseService;
import edu.course.util.Json;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** 选课/退课/匿名合并：GET 查询已选课程，POST 执行 enroll/drop/merge。 */
@WebServlet("/api/enroll")
public final class EnrollServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Student student = requireStudent(req, resp);
        if (student == null) {
            return;
        }
        try {
            List<Course> courses = service.getSelectedCourses(student.studentId());
            writeJson(resp, Json.SUCCESS, Json.ok(Json.courseArray(courses)));
        } catch (Exception e) {
            writeJson(resp, Json.INTERNAL_ERROR, Json.error(Json.INTERNAL_ERROR, "服务器内部错误"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Student student = requireStudent(req, resp);
        if (student == null) {
            return;
        }
        String action = req.getParameter("action");
        String courseId = trim(req.getParameter("courseId"));

        if ("merge".equals(action)) {
            List<String> ids = new ArrayList<>();
            String[] values = req.getParameterValues("courseId");
            if (values != null) {
                for (String id : values) {
                    if (id != null && !id.isBlank()) {
                        ids.add(id.trim());
                    }
                }
            }
            try {
                CourseService.MergeResult result = service.merge(student.studentId(), ids);
                StringBuilder data = new StringBuilder();
                data.append("{\"merged\":").append(Json.stringArray(result.merged()))
                        .append(",\"failures\":[");
                for (int i = 0; i < result.failures().size(); i++) {
                    CourseService.MergeFailure f = result.failures().get(i);
                    if (i > 0) {
                        data.append(",");
                    }
                    data.append("{\"courseId\":\"").append(Json.escape(f.courseId()))
                            .append("\",\"message\":\"").append(Json.escape(f.message())).append("\"}");
                }
                data.append("]}");
                writeJson(resp, Json.SUCCESS, Json.ok(data.toString()));
            } catch (Exception e) {
                writeJson(resp, Json.INTERNAL_ERROR, Json.error(Json.INTERNAL_ERROR, "服务器内部错误"));
            }
            return;
        }

        if (courseId == null) {
            writeJson(resp, Json.INVALID_PARAMETER, Json.error(Json.INVALID_PARAMETER, "缺少课程编号"));
            return;
        }

        try {
            String error = "drop".equals(action)
                    ? service.drop(student.studentId(), courseId)
                    : service.enroll(student.studentId(), courseId);
            if (error == null) {
                writeJson(resp, Json.SUCCESS, Json.ok("null"));
            } else {
                writeJson(resp, Json.INVALID_PARAMETER, Json.error(Json.INVALID_PARAMETER, error));
            }
        } catch (Exception e) {
            writeJson(resp, Json.INTERNAL_ERROR, Json.error(Json.INTERNAL_ERROR, "服务器内部错误"));
        }
    }

    private static String trim(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
