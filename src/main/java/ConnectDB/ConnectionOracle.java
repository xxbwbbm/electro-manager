package ConnectDB;

import Common.ConfigHelper;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Tạo kết nối JDBC tới Oracle từ cấu hình {@code db.url / db.username / db.password}.
 */
public final class ConnectionOracle {

    private static final String DRIVER = "oracle.jdbc.OracleDriver";

    /** Thời gian chờ tối đa khi mở kết nối (giây) — tránh treo giao diện khi DB không phản hồi. */
    private static final int LOGIN_TIMEOUT_SECONDS = ConfigHelper.getInt("db.login.timeout", 10);

    private ConnectionOracle() {
    }

    public static Connection getOracleConnection() throws ClassNotFoundException, SQLException {
        String url = ConfigHelper.getProperty("db.url");
        String user = ConfigHelper.getProperty("db.username");
        String password = ConfigHelper.getProperty("db.password");

        if (!ConfigHelper.isSet("db.url") || !ConfigHelper.isSet("db.username")) {
            throw new SQLException("Chưa cấu hình kết nối CSDL (db.url / db.username). "
                    + "Xem config/application.properties.example. Nguồn đã nạp: "
                    + ConfigHelper.describeSources());
        }

        Class.forName(DRIVER);
        DriverManager.setLoginTimeout(LOGIN_TIMEOUT_SECONDS);
        return DriverManager.getConnection(url, user, password);
    }
}
