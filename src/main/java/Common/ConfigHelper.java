package Common;

import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Đọc cấu hình ứng dụng (DB, SMTP, OTP...).
 *
 * <p>Thứ tự ưu tiên (nguồn sau ghi đè nguồn trước):</p>
 * <ol>
 *   <li>{@code classpath:application.properties} — tiện khi chạy trong IDE.</li>
 *   <li>{@code ./application.properties} — đặt cạnh file .jar.</li>
 *   <li>{@code ./config/application.properties} hoặc đường dẫn chỉ định qua
 *       {@code -Dapp.config=...}.</li>
 *   <li>Biến môi trường: tên khoá viết hoa, dấu chấm đổi thành gạch dưới
 *       (vd: {@code db.url} → {@code DB_URL}).</li>
 * </ol>
 *
 * File mẫu: {@code config/application.properties.example}.
 */
public final class ConfigHelper {

    private static final Properties PROPERTIES = new Properties();
    private static final StringBuilder LOADED_FROM = new StringBuilder();

    static {
        loadClasspath();
        loadFile(Path.of("application.properties"));
        String custom = System.getProperty("app.config");
        loadFile(custom != null && !custom.isBlank()
                ? Path.of(custom)
                : Path.of("config", "application.properties"));
        if (LOADED_FROM.length() == 0) {
            System.err.println("[Config] Không tìm thấy application.properties. "
                    + "Hãy copy config/application.properties.example thành config/application.properties.");
        }
    }

    private ConfigHelper() {
    }

    private static void loadClasspath() {
        try (InputStream input = ConfigHelper.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) {
                try (Reader reader = new java.io.InputStreamReader(input, StandardCharsets.UTF_8)) {
                    PROPERTIES.load(reader);
                }
                LOADED_FROM.append("classpath ");
            }
        } catch (Exception ex) {
            System.err.println("[Config] Lỗi đọc classpath:application.properties: " + ex.getMessage());
        }
    }

    private static void loadFile(Path path) {
        if (!Files.isRegularFile(path)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            PROPERTIES.load(reader);
            LOADED_FROM.append(path.toAbsolutePath()).append(' ');
        } catch (Exception ex) {
            System.err.println("[Config] Lỗi đọc " + path + ": " + ex.getMessage());
        }
    }

    /** Trả về giá trị cấu hình, ưu tiên biến môi trường; {@code null} nếu không có. */
    public static String getProperty(String key) {
        String env = System.getenv(key.toUpperCase().replace('.', '_'));
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        String value = PROPERTIES.getProperty(key);
        return value == null ? null : value.trim();
    }

    public static String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return value == null || value.isEmpty() ? defaultValue : value;
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(getProperty(key, String.valueOf(defaultValue)));
    }

    /** {@code true} nếu khoá có giá trị và không phải giá trị mẫu ("YOUR_..."). */
    public static boolean isSet(String key) {
        String value = getProperty(key);
        return value != null && !value.isEmpty() && !value.startsWith("YOUR_");
    }

    /** Mô tả các nguồn cấu hình đã nạp (phục vụ log/chẩn đoán). */
    public static String describeSources() {
        return LOADED_FROM.length() == 0 ? "(không có file)" : LOADED_FROM.toString().trim();
    }
}
