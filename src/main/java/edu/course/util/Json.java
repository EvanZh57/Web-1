package edu.course.util;

import edu.course.model.Course;
import edu.course.model.Student;

import java.util.List;

/** 手写 JSON 序列化：统一响应结构 {code, message, data}，不引入第三方库。 */
public final class Json {

    public static final int SUCCESS = 0;
    public static final int INVALID_CREDENTIALS = 1;
    public static final int INVALID_PARAMETER = 2;
    public static final int UNAUTHORIZED = 3;
    public static final int INTERNAL_ERROR = 4;

    private Json() {
    }

    public static String escape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    public static String course(Course c) {
        return "{\"courseId\":\"" + escape(c.courseId()) + "\"" +
                ",\"courseName\":\"" + escape(c.courseName()) + "\"" +
                ",\"teacherName\":\"" + escape(c.teacherName()) + "\"" +
                ",\"credits\":" + c.credits() +
                ",\"capacity\":" + c.capacity() +
                ",\"remaining\":" + c.remaining() +
                ",\"dayOfWeek\":" + c.dayOfWeek() +
                ",\"startPeriod\":" + c.startPeriod() +
                ",\"endPeriod\":" + c.endPeriod() +
                ",\"time\":\"" + escape(c.timeText()) + "\"}";
    }

    public static String student(Student s) {
        return "{\"studentId\":\"" + escape(s.studentId()) + "\"" +
                ",\"studentName\":\"" + escape(s.studentName()) + "\"}";
    }

    public static String courseArray(List<Course> courses) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < courses.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(course(courses.get(i)));
        }
        return sb.append("]").toString();
    }

    public static String stringArray(List<String> values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append("\"").append(escape(values.get(i))).append("\"");
        }
        return sb.append("]").toString();
    }

    public static String response(int code, String message, String data) {
        return "{\"code\":" + code +
                ",\"message\":\"" + escape(message) + "\"" +
                ",\"data\":" + data + "}";
    }

    public static String ok(String data) {
        return response(SUCCESS, "ok", data);
    }

    public static String error(int code, String message) {
        return response(code, message, "null");
    }

    /** 错误码 -> HTTP 状态码：成功 200，参数错误 400，凭证/未授权 401，服务器异常 500。 */
    public static int httpStatus(int code) {
        return switch (code) {
            case INVALID_PARAMETER -> 400;
            case INVALID_CREDENTIALS, UNAUTHORIZED -> 401;
            case INTERNAL_ERROR -> 500;
            default -> 200;
        };
    }
}
