package Controller.SignIn;

import ConnectDB.ConnectionUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;

/**
 * Quản lý phiên đăng nhập dựa trên token.
 *
 * <p>Token (UUID) được lưu ở bảng {@code ACCOUNT_TOKEN} (hạn 7 ngày) và cục bộ
 * qua {@link Common.TokenManager} (Java Preferences) để tự đăng nhập lần sau.</p>
 */
public class AuthProcess {

    /** Vai trò trả về sau khi xác thực. Nhân viên (có MA_NV) dùng giao diện quản trị. */
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CUSTOMER = "CUSTOMER";
    public static final String ROLE_INVALID = "INVALID";

    private static final String VALID_TOKEN_CONDITION =
            " atok.TOKEN_VALUE = ? AND atok.THOI_GIAN_HET_HAN > CURRENT_TIMESTAMP AND atok.TRANG_THAI = 'Y' ";

    /**
     * Tạo token mới cho tài khoản (vô hiệu hoá các token cũ) và lưu cục bộ.
     *
     * @return {@code true} nếu tạo phiên thành công
     */
    public static boolean generateAndSaveToken(long maTk) {
        String tokenValue = UUID.randomUUID().toString();

        try (Connection con = ConnectionUtils.getMyConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psInv = con.prepareStatement(
                    "UPDATE ACCOUNT_TOKEN SET TRANG_THAI = 'N' WHERE MA_TK = ?");
                 PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO ACCOUNT_TOKEN (MA_TK, TOKEN_VALUE, THOI_GIAN_HET_HAN, TRANG_THAI) "
                    + "VALUES (?, ?, CURRENT_TIMESTAMP + INTERVAL '7' DAY, 'Y')")) {
                psInv.setLong(1, maTk);
                psInv.executeUpdate();

                ps.setLong(1, maTk);
                ps.setString(2, tokenValue);
                ps.executeUpdate();
                con.commit();
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
            Common.TokenManager.saveLocalToken(tokenValue);
            Controller.Admin.PermissionService.clearCache();
            return true;
        } catch (Exception ex) {
            System.err.println("[Auth] Không lưu được token: " + ex.getMessage());
            return false;
        }
    }

    /** Kiểm tra token đã lưu và trả về vai trò, hoặc {@link #ROLE_INVALID}. */
    public static String validateToken() {
        String tokenValue = Common.TokenManager.getLocalToken();
        if (tokenValue == null || tokenValue.isEmpty()) {
            return ROLE_INVALID;
        }

        String sql = "SELECT tk.MA_NV, tk.TRANG_THAI FROM ACCOUNT_TOKEN atok "
                + "JOIN TAI_KHOAN tk ON atok.MA_TK = tk.MA_TK WHERE" + VALID_TOKEN_CONDITION;
        try (Connection con = ConnectionUtils.getMyConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tokenValue);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String status = rs.getString("TRANG_THAI");
                    if (status != null && "Bị khóa".equalsIgnoreCase(status.trim())) {
                        return ROLE_INVALID; // tài khoản bị khoá sau khi đã đăng nhập
                    }
                    return rs.getObject("MA_NV") != null ? ROLE_ADMIN : ROLE_CUSTOMER;
                }
            }
        } catch (Exception ex) {
            System.err.println("[Auth] Lỗi kiểm tra token: " + ex.getMessage());
        }
        return ROLE_INVALID;
    }

    /** Đăng xuất: thu hồi token trên CSDL, xoá cache quyền và token cục bộ. */
    public static void revokeToken() {
        String tokenValue = Common.TokenManager.getLocalToken();

        if (tokenValue != null && !tokenValue.isEmpty()) {
            try (Connection con = ConnectionUtils.getMyConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "UPDATE ACCOUNT_TOKEN SET TRANG_THAI = 'N' WHERE TOKEN_VALUE = ?")) {
                ps.setString(1, tokenValue);
                ps.executeUpdate();
            } catch (Exception ex) {
                System.err.println("[Auth] Lỗi thu hồi token: " + ex.getMessage());
            }
        }

        Controller.Admin.PermissionService.clearCache();
        Common.TokenManager.clearLocalToken();
    }

    /** Họ tên người đang đăng nhập (nhân viên hoặc khách hàng), mặc định "User". */
    public static String getFullNameFromToken() {
        String tokenValue = Common.TokenManager.getLocalToken();
        if (tokenValue == null || tokenValue.isEmpty()) {
            return "User";
        }

        String sql = "SELECT COALESCE(nv.HO_TEN, kh.HO_TEN) AS HO_TEN, tk.MA_NV "
                + "FROM ACCOUNT_TOKEN atok "
                + "JOIN TAI_KHOAN tk ON atok.MA_TK = tk.MA_TK "
                + "LEFT JOIN NHAN_VIEN nv ON tk.MA_NV = nv.MA_NV "
                + "LEFT JOIN KHACH_HANG kh ON tk.MA_KH = kh.MA_KH "
                + "WHERE" + VALID_TOKEN_CONDITION;
        try (Connection con = ConnectionUtils.getMyConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tokenValue);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("HO_TEN");
                    if (name != null && !name.isBlank()) {
                        return name;
                    }
                    return rs.getObject("MA_NV") != null ? "Admin" : "Customer";
                }
            }
        } catch (Exception ex) {
            System.err.println("[Auth] Lỗi lấy họ tên: " + ex.getMessage());
        }
        return "User";
    }
}
