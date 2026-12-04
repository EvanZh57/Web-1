package edu.course.controller;

import edu.course.model.Student;
import edu.course.service.CourseService;
import edu.course.service.CourseServiceImpl;
import edu.course.util.Json;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 控制器基类：SSO 顶号令牌表 + 会话校验 + JSON 输出辅助。 */
public abstract class BaseServlet extends HttpServlet {

    /** 学号 -> 最新登录令牌，实现「顶号」：新登录会让旧会话失效。 */
    protected static final Map<String, String> LOGIN_TOKENS = new ConcurrentHashMap<>();

    protected final CourseService service = CourseServiceImpl.getInstance();

    /** 校验当前会话是否有效（登录且未被顶号），返回学生身份或 null。 */
    protected Student currentStudent(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Student student = (Student) session.getAttribute("student");
        if (student == null) {
            return null;
        }
        String token = LOGIN_TOKENS.get(student.studentId());
        if (token == null) {
            return null;
        }
        Object sessionToken = session.getAttribute("token");
        if (!token.equals(sessionToken)) {
            session.invalidate();
            return null;
        }
        return student;
    }

    /** 要求登录：未登录时写出 401 并返回 null，调用方需立即 return。 */
    protected Student requireStudent(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Student student = currentStudent(req);
        if (student == null) {
            writeJson(resp, Json.UNAUTHORIZED, Json.error(Json.UNAUTHORIZED, "未登录或会话已失效"));
        }
        return student;
    }

    protected void writeJson(HttpServletResponse resp, int code, String json) throws IOException {
        resp.setStatus(Json.httpStatus(code));
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.print(json);
        out.flush();
    }
}
