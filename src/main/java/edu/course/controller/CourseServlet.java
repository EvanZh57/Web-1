package edu.course.controller;

import edu.course.model.Course;
import edu.course.util.Json;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** 课程列表/搜索：默认需登录，?public=1 支持匿名预览（加分项）。 */
@WebServlet("/api/courses")
public final class CourseServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!"1".equals(req.getParameter("public")) && requireStudent(req, resp) == null) {
            return;
        }

        String keyword = req.getParameter("keyword");
        try {
            List<Course> courses = (keyword == null || keyword.isBlank())
                    ? service.getAllCourses()
                    : service.search(keyword);
            writeJson(resp, Json.SUCCESS, Json.ok(Json.courseArray(courses)));
        } catch (Exception e) {
            writeJson(resp, Json.INTERNAL_ERROR, Json.error(Json.INTERNAL_ERROR, "服务器内部错误"));
        }
    }
}
