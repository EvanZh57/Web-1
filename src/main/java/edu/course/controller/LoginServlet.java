package edu.course.controller;

import edu.course.model.Student;
import edu.course.util.Json;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.UUID;

/** 登录/登出：GET 查询登录态，POST 执行登录或登出。 */
@WebServlet("/api/login")
public final class LoginServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Student student = currentStudent(req);
        if (student == null) {
            writeJson(resp, Json.UNAUTHORIZED, Json.error(Json.UNAUTHORIZED, "未登录"));
        } else {
            writeJson(resp, Json.SUCCESS, Json.ok(Json.student(student)));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");

        if ("logout".equals(action)) {
            Student student = currentStudent(req);
            if (student != null) {
                LOGIN_TOKENS.remove(student.studentId());
            }
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            writeJson(resp, Json.SUCCESS, Json.ok("null"));
            return;
        }

        String studentId = trim(req.getParameter("studentId"));
        String password = trim(req.getParameter("password"));
        String captcha = trim(req.getParameter("captcha"));

        if (studentId == null || password == null) {
            writeJson(resp, Json.INVALID_PARAMETER, Json.error(Json.INVALID_PARAMETER, "缺少学号或密码"));
            return;
        }

        HttpSession session = req.getSession(true);
        // 验证码可选：仅当前端提交 captcha 且 Session 里存有验证码时才校验
        String captchaCode = (String) session.getAttribute("captcha");
        if (captcha != null && captchaCode != null && !captchaCode.equalsIgnoreCase(captcha)) {
            writeJson(resp, Json.INVALID_CREDENTIALS, Json.error(Json.INVALID_CREDENTIALS, "验证码错误"));
            return;
        }
        session.removeAttribute("captcha");

        Student student = service.login(studentId, password);
        if (student == null) {
            writeJson(resp, Json.INVALID_CREDENTIALS, Json.error(Json.INVALID_CREDENTIALS, "学号或密码错误"));
            return;
        }

        String token = UUID.randomUUID().toString();
        LOGIN_TOKENS.put(student.studentId(), token);
        session.setAttribute("student", student);
        session.setAttribute("token", token);
        session.setMaxInactiveInterval(1800);
        writeJson(resp, Json.SUCCESS, Json.ok(Json.student(student)));
    }

    private static String trim(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
