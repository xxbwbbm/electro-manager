package Controller.Admin.CreateInvoicePanel;

import ConnectDB.ConnectionUtils;
import Model.KhachHang;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Nghiệp vụ hỗ trợ màn hình lập hoá đơn tại quầy.
 */
public class CreateInvoiceProcess {

    /** Tìm khách hàng theo số điện thoại; trả về {@code null} nếu không có. */
    public KhachHang getCustomerByPhone(String phone) throws Exception {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        String sql = "SELECT MA_KH, HO_TEN, SDT, DIA_CHI, EMAIL, DIEM_TICH_LUY FROM KHACH_HANG WHERE SDT = ?";
        try (Connection con = ConnectionUtils.getMyConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new KhachHang(
                            rs.getLong("MA_KH"),
                            rs.getString("HO_TEN"),
                            rs.getString("SDT"),
                            rs.getString("DIA_CHI"),
                            rs.getString("EMAIL"),
                            rs.getInt("DIEM_TICH_LUY"));
                }
            }
        }
        return null;
    }
}
