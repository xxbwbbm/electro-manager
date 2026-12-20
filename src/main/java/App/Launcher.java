package App;

import Controller.SignIn.AuthProcess;
import java.awt.EventQueue;

/**
 * Điểm khởi động duy nhất của ứng dụng.
 *
 * <ol>
 *   <li>Khởi tạo giao diện (Look &amp; Feel) dùng chung cho mọi cửa sổ.</li>
 *   <li>Kiểm tra phiên đăng nhập đã lưu (token) để mở đúng màn hình:
 *       nhân viên/quản trị → {@link View.Admin.Main}, khách hàng/khách vãng lai →
 *       {@link View.Customers.Main}.</li>
 * </ol>
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
        } catch (Exception ex) {
            System.err.println("Không thể khởi tạo FlatLaf: " + ex.getMessage());
        }

        EventQueue.invokeLater(() -> {
            String role = AuthProcess.validateToken();
            if (AuthProcess.ROLE_ADMIN.equals(role)) {
                new View.Admin.Main().setVisible(true);
            } else {
                // Khách hàng đã đăng nhập hoặc khách vãng lai đều vào trang mua sắm;
                // các chức năng cần đăng nhập sẽ tự chuyển sang màn hình đăng nhập.
                new View.Customers.Main().setVisible(true);
            }
        });
    }
}
