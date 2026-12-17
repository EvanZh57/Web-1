package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.model.Student;
import edu.course.service.CourseService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/** 控制层：处理登录请求，负责 Session 管理、参数校验与 JSON 响应。 */
@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession oldSession = request.getSession(false);
        try {
            if (request.getQueryString() != null || !isFormUrlEncoded(request.getContentType())) {
                invalidate(oldSession);
                write(response, HttpServletResponse.SC_BAD_REQUEST,
                        "INVALID_PARAMETER", "学号和密码参数无效", null);
                return;
            }

            String[] ids = request.getParameterValues("studentId");
            String[] pws = request.getParameterValues("password");
            if (ids == null || ids.length != 1 || pws == null || pws.length != 1) {
                invalidate(oldSession);
                write(response, HttpServletResponse.SC_BAD_REQUEST,
                        "INVALID_PARAMETER", "学号和密码参数无效", null);
                return;
            }

            String studentId = ids[0];
            String password = pws[0];
            if (studentId == null || studentId.isBlank() || password == null || password.isBlank()) {
                invalidate(oldSession);
                write(response, HttpServletResponse.SC_BAD_REQUEST,
                        "INVALID_PARAMETER", "学号和密码参数无效", null);
                return;
            }

            Student student = service.login(studentId, password);
            if (student == null) {
                invalidate(oldSession);
                write(response, HttpServletResponse.SC_UNAUTHORIZED,
                        "INVALID_CREDENTIALS", "学号或密码错误", null);
                return;
            }

            invalidate(oldSession);
            HttpSession session = request.getSession(true);
            session.setAttribute("studentId", student.studentId());
            session.setMaxInactiveInterval(1800);

            String data = "{\"studentId\":\"" + escape(student.studentId())
                    + "\",\"studentName\":\"" + escape(student.studentName()) + "\"}";
            write(response, HttpServletResponse.SC_OK, "SUCCESS", "登录成功", data);
        } catch (Exception e) {
            invalidate(request.getSession(false));
            log("登录处理失败", e);
            write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "INTERNAL_ERROR", "服务器内部错误", null);
        }
    }

    private static boolean isFormUrlEncoded(String contentType) {
        return contentType != null
                && contentType.toLowerCase().startsWith("application/x-www-form-urlencoded");
    }

    private static void invalidate(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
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
