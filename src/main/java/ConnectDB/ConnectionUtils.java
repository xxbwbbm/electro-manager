package ConnectDB;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Điểm truy cập kết nối CSDL dùng chung cho toàn bộ DAO.
 * Để kiểm tra kết nối từ dòng lệnh, dùng {@link Tools.DbHealthCheck}.
 */
public final class ConnectionUtils {

    private ConnectionUtils() {
    }

    /**
     * Mở một kết nối mới tới CSDL đang cấu hình. Người gọi chịu trách nhiệm đóng
     * kết nối (khuyến nghị dùng try-with-resources).
     */
    public static Connection getMyConnection() throws SQLException, ClassNotFoundException {
        return ConnectionOracle.getOracleConnection();
    }
}
