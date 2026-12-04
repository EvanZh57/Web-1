package edu.course.dao;

/** 数据源工厂：优先 JDBC + MySQL，连接失败时自动回退内存实现。 */
public final class CourseDaoFactory {

    // 连接信息可用环境变量 COURSE_DB_URL / COURSE_DB_USER / COURSE_DB_PASSWORD 覆盖
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/course_system?useUnicode=true&characterEncoding=UTF-8" +
            "&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "123456";

    private static final CourseDao INSTANCE = create();

    private CourseDaoFactory() {
    }

    public static CourseDao get() {
        return INSTANCE;
    }

    private static CourseDao create() {
        String url = env("COURSE_DB_URL", DEFAULT_URL);
        String user = env("COURSE_DB_USER", DEFAULT_USER);
        String password = env("COURSE_DB_PASSWORD", DEFAULT_PASSWORD);
        try {
            MysqlCourseDao dao = new MysqlCourseDao(url, user, password);
            System.out.println("[CourseDaoFactory] 使用 MySQL 数据库：" + mask(url));
            return dao;
        } catch (Exception e) {
            System.err.println("[CourseDaoFactory] MySQL 连接失败，回退内存实现：" + e.getMessage());
            return new InMemoryCourseDao();
        }
    }

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    private static String mask(String url) {
        int query = url.indexOf('?');
        return query < 0 ? url : url.substring(0, query);
    }
}
