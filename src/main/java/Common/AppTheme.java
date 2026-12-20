package Common;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.UIManager;

/**
 * Design system của ứng dụng: bảng màu, kiểu chữ và cấu hình FlatLaf dùng chung.
 *
 * <p><b>Ý tưởng:</b> cửa hàng linh kiện điện tử → lấy cảm hứng từ bo mạch in (PCB):
 * nền "board" chàm đậm cho khung điều hướng, đường mạch màu đồng làm điểm nhấn
 * duy nhất ở màn hình đăng nhập, còn vùng làm việc giữ trung tính (slate) để dữ
 * liệu là trọng tâm. Màu thao tác chính là chàm (indigo) — mọi nút "chính" dùng
 * cùng một màu, màu đỏ chỉ dành cho thao tác xoá.</p>
 *
 * <p>Cấu hình component (bo góc, chiều cao, bảng...) nằm ở
 * {@code src/main/resources/themes/FlatLightLaf.properties}.</p>
 *
 * Cách dùng: gọi {@link #setup()} một lần trước khi tạo cửa sổ đầu tiên.
 */
public final class AppTheme {

    // ── Bảng màu ──────────────────────────────────────────────────────────────
    /** Nền khung điều hướng (bo mạch). */
    public static final Color BOARD = new Color(0x1E1B4B);
    public static final Color BOARD_DEEP = new Color(0x13112E);
    /** Màu thao tác chính. */
    public static final Color PRIMARY = new Color(0x4F46E5);
    public static final Color PRIMARY_HOVER = new Color(0x4338CA);
    public static final Color PRIMARY_SOFT = new Color(0xEEF2FF);
    /** Điểm nhấn đồng — chỉ dùng cho hoạ tiết đường mạch. */
    public static final Color COPPER = new Color(0xC08A4F);

    /** Chữ & đường kẻ (thang slate). */
    public static final Color INK = new Color(0x0F172A);
    public static final Color TEXT = new Color(0x334155);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color LINE = new Color(0xE2E8F0);
    public static final Color SURFACE = new Color(0xF8FAFC);
    public static final Color WHITE = Color.WHITE;

    /** Màu trạng thái. */
    public static final Color SUCCESS = new Color(0x16A34A);
    public static final Color WARNING = new Color(0xD97706);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color NEUTRAL = new Color(0x64748B);

    // ── Kiểu chữ ──────────────────────────────────────────────────────────────
    /** Roboto được đóng gói kèm ứng dụng → hiển thị giống nhau trên mọi HĐH, đủ dấu tiếng Việt. */
    public static final String FONT_FAMILY = FlatRobotoFont.FAMILY;

    /** Thang cỡ chữ (px): chú thích 12 · thân 14 · tiêu đề mục 16 · tiêu đề trang 22 · hero 30. */
    public static final int SIZE_CAPTION = 12;
    public static final int SIZE_BODY = 14;
    public static final int SIZE_SECTION = 16;
    public static final int SIZE_TITLE = 22;
    public static final int SIZE_HERO = 30;

    private static boolean installed;

    private AppTheme() {
    }

    /** Cài đặt font, theme FlatLaf và các mặc định UI. An toàn khi gọi nhiều lần. */
    public static synchronized void setup() {
        if (installed) {
            return;
        }
        try {
            FlatRobotoFont.install();
            FlatLaf.setPreferredFontFamily(FlatRobotoFont.FAMILY);
            FlatLaf.setPreferredLightFontFamily(FlatRobotoFont.FAMILY_LIGHT);
            FlatLaf.setPreferredSemiboldFontFamily(FlatRobotoFont.FAMILY_SEMIBOLD);
        } catch (Throwable t) {
            System.err.println("[Theme] Không cài được font Roboto: " + t.getMessage());
        }

        FlatLaf.registerCustomDefaultsSource("themes");
        FlatLightLaf.setup();
        UIManager.put("defaultFont", font(Font.PLAIN, SIZE_BODY - 1));
        installed = true;
    }

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    /** Nút thao tác chính (nền chàm). */
    public static void primary(JButton button) {
        button.putClientProperty("FlatLaf.style",
                "background: #4F46E5; foreground: #FFFFFF; hoverBackground: #4338CA; "
                + "pressedBackground: #3730A3; borderWidth: 0; focusWidth: 0; arc: 10; font: bold");
    }

    /** Nút phụ (viền xám, nền trắng). */
    public static void secondary(JButton button) {
        button.putClientProperty("FlatLaf.style",
                "background: #FFFFFF; foreground: #334155; hoverBackground: #F1F5F9; "
                + "borderColor: #CBD5E1; arc: 10; font: bold");
    }

    /** Nút nguy hiểm (xoá). */
    public static void danger(JButton button) {
        button.putClientProperty("FlatLaf.style",
                "background: #DC2626; foreground: #FFFFFF; hoverBackground: #B91C1C; "
                + "pressedBackground: #991B1B; borderWidth: 0; focusWidth: 0; arc: 10; font: bold");
    }

    /** Màu hex dạng "#RRGGBB" của một {@link Color} — tiện cho FlatLaf.style. */
    public static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }
}
