package edu.course.model;

/** 课程实体；dayOfWeek/startPeriod/endPeriod 为时间冲突校验所需的扩展字段（加分项）。 */
public record Course(String courseId, String courseName, String teacherName,
                     int credits, int capacity, int remaining,
                     int dayOfWeek, int startPeriod, int endPeriod) {

    private static final String[] WEEK_DAYS = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    public String timeText() {
        return WEEK_DAYS[dayOfWeek] + " " + startPeriod + "-" + endPeriod + "节";
    }

    /** 两门课是否在同一天且节次有重叠。 */
    public boolean conflictsWith(Course other) {
        return dayOfWeek == other.dayOfWeek
                && startPeriod <= other.endPeriod
                && other.startPeriod <= endPeriod;
    }
}
