package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.model.Course;
import edu.course.service.CourseService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/** 控制层：返回可选课程列表，仅允许已登录（有效 Session）用户访问。 */
@WebServlet("/api/courses")
public class CourseServlet extends HttpServlet {

    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            HttpSession session = request.getSession(false);
            Object attr = session == null ? null : session.getAttribute("studentId");
            if (!(attr instanceof String studentId) || studentId.isEmpty()) {
                write(response, HttpServletResponse.SC_UNAUTHORIZED,
                        "UNAUTHORIZED", "请先登录", null);
                return;
            }

            List<Course> courses = service.getAvailableCourses();
            write(response, HttpServletResponse.SC_OK, "SUCCESS", "查询成功", coursesToJson(courses));
        } catch (Exception e) {
            log("查询课程失败", e);
            write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "INTERNAL_ERROR", "服务器内部错误", null);
        }
    }

    private static String coursesToJson(List<Course> courses) {
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < courses.size(); i++) {
            Course c = courses.get(i);
            if (i > 0) {
                sb.append(',');
            }
            sb.append("{\"courseId\":\"").append(escape(c.courseId())).append('"')
                    .append(",\"courseName\":\"").append(escape(c.courseName())).append('"')
                    .append(",\"teacherName\":\"").append(escape(c.teacherName())).append('"')
                    .append(",\"credits\":").append(c.credits())
                    .append(",\"capacity\":").append(c.capacity())
                    .append(",\"remaining\":").append(c.remaining())
                    .append('}');
        }
        sb.append(']');
        return sb.toString();
    }

    private static void write(HttpServletResponse response, int status,
                              String code, String message, String dataJson) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json; charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        String body = "{\"code\":\"" + code + "\",\"message\":\"" + escape(message)
                + "\",\"data\":" + (dataJson == null ? "null" : dataJson) + "}";
        response.getWriter().write(body);
    }

    private static String escape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}
