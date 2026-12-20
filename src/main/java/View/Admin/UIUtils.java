package View.Admin;

import Common.AppTheme;
import javax.swing.JButton;

/**
 * Tiện ích định dạng nút cho các màn hình quản trị.
 *
 * <p>Trước đây mỗi loại nút có một màu riêng (xanh lá, xanh dương, tím, cyan...)
 * khiến giao diện rối mắt. Nay chỉ còn 3 vai trò theo design system
 * ({@link AppTheme}):</p>
 * <ul>
 *   <li><b>Nguy hiểm</b> (đỏ): xoá.</li>
 *   <li><b>Phụ</b> (viền xám): huỷ, quay lại, làm mới.</li>
 *   <li><b>Chính</b> (chàm): mọi thao tác còn lại — thêm, lưu, tìm, lọc, cập nhật...</li>
 * </ul>
 */
public final class UIUtils {

    private UIUtils() {
    }

    /** Định dạng nút dựa trên nhãn của nút. */
    public static void styleButton(JButton btn) {
        btn.setFocusPainted(false);
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn.setFont(AppTheme.font(java.awt.Font.BOLD, 13));

        String text = btn.getText() != null ? btn.getText().toLowerCase() : "";
        if (text.contains("xóa") || text.contains("xoá") || text.equals("x")) {
            AppTheme.danger(btn);
        } else if (text.contains("hủy") || text.contains("huỷ") || text.contains("quay lại")
                || text.contains("làm mới") || text.contains("đóng")) {
            AppTheme.secondary(btn);
        } else {
            AppTheme.primary(btn);
        }
    }
}
