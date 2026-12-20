package Tools;

import ConnectDB.ConnectionUtils;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

/**
 * Kiểm tra nhanh kết nối CSDL và sự tồn tại của các bảng mà ứng dụng sử dụng.
 *
 * <pre>
 * mvn -q compile exec:java -Dexec.mainClass=Tools.DbHealthCheck
 * </pre>
 *
 * Gộp các lớp thử nghiệm rời rạc trước đây (TestDB, CheckDb, ConnectDB.TestDB).
 */
public final class DbHealthCheck {

    /** Danh sách bảng được truy vấn trong code (Controller/*). */
    static final String[] REQUIRED_TABLES = {
        "TAI_KHOAN", "ACCOUNT_TOKEN", "ROLE_GROUP", "VAI_TRO", "CHUC_NANG",
        "ACCOUNT_ASSIGN_ROLE", "ACCOUNT_ASSIGN_ROLEGROUP", "ROLE_GROUP_ASSIGN_ROLE",
        "KHACH_HANG", "NHAN_VIEN", "CHI_NHANH", "NHA_CUNG_CAP",
        "LOAI_SAN_PHAM", "SAN_PHAM", "BIEN_THE_SAN_PHAM", "KHO_SERIAL", "TON_KHO",
        "PHIEU_NHAP", "CHI_TIET_PHIEU_NHAP",
        "HOA_DON", "CHI_TIET_HOA_DON", "BAO_HANH",
        "DICH_VU", "PHIEU_DICH_VU", "CHI_TIET_SU_DUNG_DICH_VU",
        "PHIEU_SUA_CHUA", "CHI_TIET_SU_DUNG_LINH_KIEN",
        "LOAI_KHUYEN_MAI", "KHUYEN_MAI", "VI_KHUYENMAI",
        "CA_LAM_VIEC", "LICH_LAM_VIEC", "CHAM_CONG", "NGAY_NGHI_CUA_HANG"
    };

    private DbHealthCheck() {
    }

    public static void main(String[] args) {
        try (Connection con = ConnectionUtils.getMyConnection()) {
            DatabaseMetaData meta = con.getMetaData();
            String schema = con.getSchema();
            System.out.printf("✓ Kết nối thành công: %s %s — schema %s%n",
                    meta.getDatabaseProductName(), meta.getDatabaseProductVersion().split("\\R")[0], schema);

            int missing = 0;
            for (String table : REQUIRED_TABLES) {
                try (ResultSet rs = meta.getTables(null, schema, table, new String[]{"TABLE", "VIEW"})) {
                    boolean exists = rs.next();
                    if (!exists) {
                        missing++;
                    }
                    System.out.printf("  %s %s%n", exists ? "✓" : "✗", table);
                }
            }
            System.out.println(missing == 0
                    ? "=> Đầy đủ bảng."
                    : "=> Thiếu " + missing + " bảng. Hãy chạy script trong thư mục database/.");
        } catch (Exception e) {
            System.err.println("✗ Không kết nối được CSDL: " + e.getMessage());
            System.exit(1);
        }
    }
}
