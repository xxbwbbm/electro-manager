package Controller.SignIn;

import ConnectDB.ConnectionUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Xác thực đăng nhập bằng tên đăng nhập + mật khẩu (BCrypt).
 *
 * <p>Kết quả trả về là một trong các hằng số dưới đây (giữ dạng String để tương
 * thích với code cũ dùng {@code "ADMIN".equals(role)}).</p>
 */
public class LoginProcess {

    public static final String ROLE_ADMIN = AuthProcess.ROLE_ADMIN;
    public static final String ROLE_CUSTOMER = AuthProcess.ROLE_CUSTOMER;
    /** Sai tên đăng nhập hoặc mật khẩu. */
    public static final String RESULT_INVALID = AuthProcess.ROLE_INVALID;
    /** Tài khoản đã bị khoá (TAI_KHOAN.TRANG_THAI = 'Bị khóa'). */
    public static final String RESULT_LOCKED = "LOCKED";
    /** Lỗi hệ thống (mất kết nối CSDL, không tạo được phiên...). */
    public static final String RESULT_ERROR = "ERROR";

    private static final String STATUS_LOCKED = "Bị khóa";

    public String loginProcess(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isEmpty()) {
            return RESULT_INVALID;
        }

        String sql = "SELECT MA_TK, PASSWORD_HASH, MA_NV, TRANG_THAI FROM TAI_KHOAN WHERE TRIM(USERNAME) = ?";
        try (Connection con = ConnectionUtils.getMyConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return RESULT_INVALID;
                }
                String hash = rs.getString("PASSWORD_HASH");
                // Một số luồng cũ băm mật khẩu đã trim(), một số thì không → chấp nhận cả hai.
                boolean matched = Common.HashUtil.checkPassword(password, hash)
                        || (!password.equals(password.trim()) && Common.HashUtil.checkPassword(password.trim(), hash));
                if (!matched) {
                    return RESULT_INVALID;
                }

                String status = rs.getString("TRANG_THAI");
                if (status != null && STATUS_LOCKED.equalsIgnoreCase(status.trim())) {
                    return RESULT_LOCKED;
                }

                if (!AuthProcess.generateAndSaveToken(rs.getLong("MA_TK"))) {
                    return RESULT_ERROR;
                }
                return rs.getObject("MA_NV") != null ? ROLE_ADMIN : ROLE_CUSTOMER;
            }
        } catch (Exception ex) {
            System.err.println("[Login] Lỗi đăng nhập: " + ex.getMessage());
            return RESULT_ERROR;
        }
    }
}
