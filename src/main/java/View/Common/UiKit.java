package View.Common;

import Common.AppTheme;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ContainerEvent;
import java.text.Normalizer;
import java.util.regex.Pattern;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

/**
 * UI kit: chuẩn hoá giao diện cho <b>mọi</b> màn hình chức năng.
 *
 * <p>Các màn hình được nhiều thành viên viết bằng GUI Builder, mỗi người một kiểu
 * màu nút, kiểu bảng, nền. Thay vì sửa tay ~20.000 dòng code sinh tự động (và phá
 * file .form), {@link #page(JComponent)} bọc màn hình vào khung trang chuẩn rồi
 * {@link #polish(Component)} duyệt cây component và áp các quy tắc:</p>
 *
 * <table>
 *   <caption>Quy tắc</caption>
 *   <tr><td>Nền</td><td>Trắng gần-trắng → thẻ trắng; xám nhạt → nền trang #F4F6FB.
 *       Màu nhấn có chủ đích (thẻ KPI, banner...) giữ nguyên.</td></tr>
 *   <tr><td>Nút</td><td>Chỉ 3 vai trò theo nhãn: <i>chính</i> (thêm/lưu/tạo/áp dụng…),
 *       <i>nguy hiểm</i> (xoá/khoá/huỷ đơn), <i>phụ</i> (còn lại).</td></tr>
 *   <tr><td>Bảng</td><td>Header xám nhạt chữ đậm, hàng 38px, chỉ kẻ ngang, chữ căn trái,
 *       số tiền/số lượng căn phải.</td></tr>
 *   <tr><td>Tiêu đề</td><td>Nhãn đậm ≥ 16px → tiêu đề trang 20px; "Cập nhật lúc…" → chú thích xám.</td></tr>
 *   <tr><td>Ô nhập</td><td>Bỏ viền tự vẽ (LineBorder/MatteBorder) để dùng viền bo góc chung.</td></tr>
 * </table>
 *
 * Component thêm vào sau (dữ liệu tải bất đồng bộ) cũng được chuẩn hoá nhờ
 * {@link #installAutoPolish()}.
 */
public final class UiKit {

    // ── Token ────────────────────────────────────────────────────────────────
    public static final Color PAGE = new Color(0xF4F6FB);
    public static final Color CARD = Color.WHITE;
    public static final Color LINE = new Color(0xE4E7EE);
    public static final Color HEADER_BG = new Color(0xF8FAFC);
    public static final Color HEADER_FG = new Color(0x475569);
    public static final int RADIUS = 14;

    private static final String POLISHED = "uikit.polished";
    private static final String ROOT = "uikit.root";
    /** Đặt client property này = TRUE để một component (và con của nó) không bị chuẩn hoá. */
    public static final String SKIP = "uikit.skip";

    private static final Pattern NUMERIC = Pattern.compile(
            "^[-+]?[\\d.,\\s]+(\\s?(đ|₫|vnd|vnđ|%|xu))?$", Pattern.CASE_INSENSITIVE);

    private static boolean autoInstalled;

    private UiKit() {
    }

    // ── Khung trang ───────────────────────────────────────────────────────────
    /**
     * Bọc màn hình chức năng vào khung trang chuẩn: nền #F4F6FB, lề 16/20px; nếu màn
     * hình có nền trắng thì nó trở thành một thẻ (card) bo góc 14px có viền mảnh.
     */
    public static JComponent page(JComponent content) {
        polish(content);
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(PAGE);
        page.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        page.putClientProperty(ROOT, Boolean.TRUE);

        if (content.isOpaque() && isWhite(content.getBackground())) {
            asCard(content);
        } else {
            content.setOpaque(true);
            content.setBackground(PAGE);
        }
        page.add(content, BorderLayout.CENTER);
        return page;
    }

    /** Biến một panel thành thẻ trắng bo góc có viền mảnh. */
    public static void asCard(JComponent c) {
        c.setOpaque(true);
        c.setBackground(CARD);
        c.putClientProperty(FlatClientProperties.STYLE, "arc: " + RADIUS);
        Border inner = c.getBorder();
        Border line = new FlatLineBorder(new Insets(6, 8, 6, 8), LINE, 1f, RADIUS);
        c.setBorder(inner == null || inner instanceof javax.swing.plaf.UIResource
                ? line : BorderFactory.createCompoundBorder(line, inner));
    }

    /**
     * Tự chuẩn hoá các component được thêm vào sau khi màn hình đã hiển thị (vd: thẻ
     * sản phẩm, hàng dữ liệu tải từ CSDL). Chỉ áp dụng bên trong khung {@link #page}.
     */
    public static synchronized void installAutoPolish() {
        if (autoInstalled) {
            return;
        }
        autoInstalled = true;
        Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
            if (e.getID() == ContainerEvent.COMPONENT_ADDED) {
                ContainerEvent ce = (ContainerEvent) e;
                Component child = ce.getChild();
                if (insidePage(ce.getContainer())) {
                    SwingUtilities.invokeLater(() -> polish(child));
                }
            }
        }, AWTEvent.CONTAINER_EVENT_MASK);

        // Hộp thoại thêm/sửa do các màn hình tự tạo (JDialog) cũng theo cùng chuẩn.
        // Bỏ qua hộp thoại JOptionPane (đã được FlatLaf định dạng sẵn).
        Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
            if (e.getID() == java.awt.event.WindowEvent.WINDOW_OPENED && e.getSource() instanceof javax.swing.JDialog) {
                javax.swing.JDialog d = (javax.swing.JDialog) e.getSource();
                JComponent content = (JComponent) d.getContentPane();
                if (!containsOptionPane(content)) {
                    content.putClientProperty(ROOT, Boolean.TRUE);
                    polish(content);
                    d.repaint();
                }
            }
        }, AWTEvent.WINDOW_EVENT_MASK);
    }

    private static boolean containsOptionPane(Container c) {
        for (Component k : c.getComponents()) {
            if (k instanceof javax.swing.JOptionPane
                    || (k instanceof Container && containsOptionPane((Container) k))) {
                return true;
            }
        }
        return false;
    }

    private static boolean insidePage(Component c) {
        for (Component p = c; p != null; p = p.getParent()) {
            if (p instanceof JComponent && ((JComponent) p).getClientProperty(ROOT) == Boolean.TRUE) {
                return true;
            }
        }
        return false;
    }

    // ── Chuẩn hoá ─────────────────────────────────────────────────────────────
    public static void polish(Component c) {
        if (c instanceof JComponent) {
            JComponent jc = (JComponent) c;
            if (jc.getClientProperty(SKIP) == Boolean.TRUE) {
                return;
            }
            if (jc.getClientProperty(POLISHED) == Boolean.TRUE) {
                // đã xử lý; vẫn duyệt con vì có thể có con mới
                polishChildren(c);
                return;
            }
            jc.putClientProperty(POLISHED, Boolean.TRUE);
        }

        if (c instanceof JTable) {
            table((JTable) c);
        } else if (c instanceof JScrollPane) {
            scrollPane((JScrollPane) c);
        } else if (c instanceof javax.swing.JCheckBox || c instanceof javax.swing.JRadioButton) {
            font(c);
        } else if (c instanceof JToggleButton) {
            chip((JToggleButton) c);
        } else if (c instanceof JButton) {
            button((JButton) c);
        } else if (c instanceof JLabel) {
            label((JLabel) c);
        } else if (c instanceof JTextField || c instanceof JComboBox || c instanceof JSpinner) {
            input((JComponent) c);
        } else if (c instanceof JTabbedPane) {
            font(c);
        } else if (c instanceof JPanel) {
            panel((JPanel) c);
        }
        polishChildren(c);
    }

    private static void polishChildren(Component c) {
        if (c instanceof Container && !(c instanceof JTable) && !(c instanceof JComboBox)) {
            for (Component child : ((Container) c).getComponents()) {
                polish(child);
            }
        }
    }

    private static void panel(JPanel p) {
        Color bg = p.getBackground();
        if (p.isOpaque() && bg != null && !(bg instanceof javax.swing.plaf.UIResource)) {
            if (isWhite(bg)) {
                p.setBackground(CARD);
            } else if (isNeutralLight(bg)) {
                p.setBackground(PAGE);
            }
        }
        Border b = p.getBorder();
        if (b instanceof TitledBorder) {
            // Khung có tiêu đề kiểu Windows cũ → thẻ trắng có tiêu đề bên trong
            String title = ((TitledBorder) b).getTitle();
            p.setOpaque(true);
            p.setBackground(CARD);
            p.putClientProperty(FlatClientProperties.STYLE, "arc: " + RADIUS);
            p.setBorder(new CardTitleBorder(title));
        } else if (b instanceof LineBorder && !(b instanceof javax.swing.plaf.UIResource)) {
            p.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
            p.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), LINE, 1f, 10));
        } else if (b instanceof javax.swing.border.CompoundBorder
                && ((javax.swing.border.CompoundBorder) b).getOutsideBorder() instanceof LineBorder) {
            // khung bọc ô tìm kiếm / khối tự vẽ viền vuông → viền mảnh bo góc chung
            p.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
            p.setBorder(BorderFactory.createCompoundBorder(
                    new FlatLineBorder(new Insets(0, 0, 0, 0), new Color(0xCBD5E1), 1f, 10),
                    ((javax.swing.border.CompoundBorder) b).getInsideBorder()));
        }
    }

    // ── Nút ───────────────────────────────────────────────────────────────────
    enum Role { PRIMARY, SECONDARY, DANGER }

    static Role roleOf(String text) {
        String t = normalize(text);
        if (t.isEmpty()) {
            return Role.SECONDARY;
        }
        if (t.matches(".*\\b(xoa|khoa tai khoan|khoa tk|huy don|huy phieu|tu choi|dang xuat)\\b.*") || t.equals("x")) {
            return Role.DANGER;
        }
        if (t.matches(".*\\b(tra cuu|tim kiem)\\b.*") && t.split(" ").length <= 3) {
            return t.startsWith("tim") ? Role.SECONDARY : Role.PRIMARY;
        }
        if (t.matches(".*\\b(huy|dong|quay lai|tro ve|lam moi|nhap lai|cap nhat lai|tai lai|bo qua|xem|loc|tim|kiem tra|cap nhat)\\b.*")
                && !t.matches(".*\\b(luu|xac nhan|them|tao)\\b.*")) {
            return Role.SECONDARY;
        }
        if (t.matches(".*\\b(them|tao|luu|ap dung|xac nhan|thanh toan|dat hang|mua|dang nhap|dang ky|tiep tuc|gui|chon|doi|nhap kho|cham cong|kich hoat|hoan tat|in)\\b.*")
                || t.startsWith("+")) {
            return Role.PRIMARY;
        }
        return Role.SECONDARY;
    }

    private static void button(JButton b) {
        String text = b.getText();
        boolean iconOnly = (text == null || text.isBlank()) && b.getIcon() != null;
        if (iconOnly || !b.isContentAreaFilled() && !b.isBorderPainted()) {
            b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
            return;
        }
        restoreButtonBorder(b);
        Role role = roleOf(text);
        b.putClientProperty("uikit.role", role.name());
        // xoá style + màu tự đặt trước đó (vd: setBackground(cyan) sau UIUtils.styleButton)
        b.putClientProperty(FlatClientProperties.STYLE, null);
        b.setBackground(null);
        b.setForeground(null);
        switch (role) {
            case PRIMARY:
                AppTheme.primary(b);
                break;
            case DANGER:
                b.putClientProperty(FlatClientProperties.STYLE,
                        "background: #FFFFFF; foreground: #DC2626; hoverBackground: #FEF2F2; "
                        + "pressedBackground: #FEE2E2; borderColor: #FCA5A5; arc: 10; font: bold");
                break;
            default:
                AppTheme.secondary(b);
        }
        b.setFocusPainted(false);
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        b.setFont(AppTheme.font(Font.BOLD, Math.max(13, Math.min(14, b.getFont().getSize()))));
        lockHoverColors(b, role);
        b.setContentAreaFilled(true);
        b.setBorderPainted(true);
        b.setOpaque(false);
    }

    /**
     * Viền tự đặt (EmptyBorder để tạo khoảng đệm, LineBorder màu...) làm FlatLaf không vẽ
     * nền/viền bo góc cho nút. Chuyển khoảng đệm sang margin và dùng lại viền chuẩn.
     */
    private static void restoreButtonBorder(AbstractButton b) {
        Border border = b.getBorder();
        if (border == null || border instanceof javax.swing.plaf.UIResource) {
            return;
        }
        Insets pad = null;
        Border probe = border;
        if (probe instanceof javax.swing.border.CompoundBorder) {
            probe = ((javax.swing.border.CompoundBorder) probe).getInsideBorder();
        }
        if (probe instanceof javax.swing.border.EmptyBorder) {
            pad = ((javax.swing.border.EmptyBorder) probe).getBorderInsets();
        }
        Border def = UIManager.getBorder(b instanceof JToggleButton ? "ToggleButton.border" : "Button.border");
        if (def != null) {
            b.setBorder(def);
        }
        if (pad != null) {
            b.setMargin(new Insets(Math.max(4, pad.top - 2), pad.left, Math.max(4, pad.bottom - 2), pad.right));
        }
    }

    /** Nút dạng "chip" lọc (JToggleButton): viền mảnh, đang chọn → nền chàm chữ trắng. */
    private static void chip(JToggleButton b) {
        restoreButtonBorder(b);
        b.setBackground(null);
        b.setForeground(null);
        b.setContentAreaFilled(true);
        b.putClientProperty(FlatClientProperties.STYLE,
                "background: #FFFFFF; borderColor: #CBD5E1; hoverBackground: #F1F5F9; "
                + "selectedBackground: #4F46E5; selectedForeground: #FFFFFF; arc: 999; margin: 6,14,6,14; font: -1");
        b.setFocusPainted(false);
    }

    /**
     * Nhiều màn hình tự đổi màu nút khi rê chuột (mouseEntered → setBackground(...)),
     * làm nút "nhảy" về màu cũ. Bỏ qua các thay đổi màu xảy ra trong sự kiện chuột;
     * hiệu ứng hover đã do FlatLaf đảm nhiệm. Thay đổi màu có chủ đích ngoài sự kiện
     * chuột (vd: đánh dấu nút đang chọn) vẫn được giữ.
     */
    private static void lockHoverColors(JButton b, Role role) {
        if (b.getClientProperty("uikit.hoverLock") != null) {
            return;
        }
        b.putClientProperty("uikit.hoverLock", Boolean.TRUE);
        final Color bg = role == Role.PRIMARY ? AppTheme.PRIMARY : Color.WHITE;
        final Color fg = role == Role.PRIMARY ? Color.WHITE : role == Role.DANGER ? AppTheme.DANGER : AppTheme.TEXT;
        java.beans.PropertyChangeListener guard = e -> {
            AWTEvent cur = java.awt.EventQueue.getCurrentEvent();
            if (cur instanceof java.awt.event.MouseEvent && cur.getSource() == b) {
                int id = cur.getID();
                if (id == java.awt.event.MouseEvent.MOUSE_ENTERED || id == java.awt.event.MouseEvent.MOUSE_EXITED
                        || id == java.awt.event.MouseEvent.MOUSE_PRESSED || id == java.awt.event.MouseEvent.MOUSE_RELEASED) {
                    Color want = "background".equals(e.getPropertyName()) ? bg : fg;
                    if (!want.equals(e.getNewValue())) {
                        SwingUtilities.invokeLater(() -> {
                            if ("background".equals(e.getPropertyName())) {
                                b.setBackground(want);
                            } else {
                                b.setForeground(want);
                            }
                        });
                    }
                }
            }
        };
        b.addPropertyChangeListener("background", guard);
        b.addPropertyChangeListener("foreground", guard);
    }

    // ── Nhãn ──────────────────────────────────────────────────────────────────
    private static void label(JLabel l) {
        Font f = l.getFont();
        String text = l.getText() == null ? "" : l.getText();
        String t = normalize(text);
        if (f == null) {
            return;
        }
        if (t.startsWith("cap nhat luc") || t.startsWith("chua cap nhat") || t.startsWith("lan cap nhat")) {
            l.setFont(AppTheme.font(Font.PLAIN, 12));
            l.setForeground(AppTheme.MUTED);
            return;
        }
        boolean emoji = f.getFamily().toLowerCase().contains("emoji");
        if (f.isBold() && f.getSize() >= 16 && !emoji && l.getIcon() == null && !text.startsWith("<html")
                && !isColorful(l.getForeground())) {
            // tiêu đề trang / tiêu đề khối lớn
            l.setFont(AppTheme.font(Font.BOLD, f.getSize() >= 18 ? 20 : 17));
            l.setForeground(AppTheme.INK);
            return;
        }
        font(l);
        Color fg = l.getForeground();
        if (fg != null && !(fg instanceof javax.swing.plaf.UIResource) && isNeutral(fg)) {
            int avg = (fg.getRed() + fg.getGreen() + fg.getBlue()) / 3;
            if (avg < 70) {
                l.setForeground(AppTheme.INK);
            } else if (avg < 170) {
                l.setForeground(AppTheme.MUTED);
            }
        }
    }

    // ── Ô nhập ────────────────────────────────────────────────────────────────
    private static void input(JComponent c) {
        font(c);
        Border b = c.getBorder();
        if (b instanceof LineBorder || b instanceof MatteBorder
                || (b instanceof javax.swing.border.CompoundBorder && !(b instanceof javax.swing.plaf.UIResource))) {
            String key = c instanceof JComboBox ? "ComboBox.border"
                    : c instanceof JSpinner ? "Spinner.border" : "TextField.border";
            Border def = UIManager.getBorder(key);
            if (def != null) {
                c.setBorder(def);
            }
        }
        Color bg = c.getBackground();
        if (bg != null && !(bg instanceof javax.swing.plaf.UIResource) && isNeutralLight(bg) && c.isEnabled()) {
            c.setBackground(Color.WHITE);
        }
    }

    // ── Bảng ──────────────────────────────────────────────────────────────────
    private static void table(JTable t) {
        t.setRowHeight(Math.max(38, t.getRowHeight()));
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(0xEEF1F5));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(AppTheme.PRIMARY_SOFT);
        t.setSelectionForeground(AppTheme.BOARD);
        t.setForeground(AppTheme.INK);
        t.setBackground(Color.WHITE);
        if (!t.getFont().getFamily().toLowerCase().contains("emoji")) {
            t.setFont(AppTheme.font(Font.PLAIN, 13));
        }
        t.setFillsViewportHeight(true);

        // Ô dữ liệu: thay renderer mặc định (thường bị đặt căn giữa) bằng renderer chuẩn
        CellRenderer cell = new CellRenderer();
        if (isPlainRenderer(t.getDefaultRenderer(Object.class))) {
            t.setDefaultRenderer(Object.class, cell);
        }
        for (Class<?> k : new Class<?>[]{String.class, Number.class, Integer.class, Long.class, Double.class}) {
            if (isPlainRenderer(t.getDefaultRenderer(k))) {
                t.setDefaultRenderer(k, cell);
            }
        }
        for (int i = 0; i < t.getColumnModel().getColumnCount(); i++) {
            TableColumn col = t.getColumnModel().getColumn(i);
            String header = normalize(String.valueOf(col.getHeaderValue()));
            TableCellRenderer r = col.getCellRenderer();
            if (header.startsWith("trang thai") || header.equals("tinh trang")) {
                // Mọi cột trạng thái dùng chung một kiểu "huy hiệu" (badge) màu theo ý nghĩa
                col.setCellRenderer(new StatusRenderer());
            } else if (r != null && isPlainRenderer(r)) {
                col.setCellRenderer(cell);
            } else if (r != null && !(r instanceof ActionDecorator)) {
                // Renderer tự viết (vd: cột "Thao tác" chứa nút) → đồng bộ kiểu nút bên trong
                col.setCellRenderer(new ActionDecorator(r));
            }
            col.setHeaderRenderer(null);
        }

        JTableHeader h = t.getTableHeader();
        if (h != null) {
            h.setDefaultRenderer(new HeaderRenderer());
            h.setBackground(HEADER_BG);
            h.setForeground(HEADER_FG);
            h.setFont(AppTheme.font(Font.BOLD, 12));
            h.setPreferredSize(new Dimension(h.getPreferredSize().width, 40));
            h.setReorderingAllowed(false);
            h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        }
    }

    private static boolean isPlainRenderer(TableCellRenderer r) {
        if (r == null) {
            return false;
        }
        Class<?> k = r.getClass();
        return k == DefaultTableCellRenderer.class
                || k == DefaultTableCellRenderer.UIResource.class
                || k.getName().startsWith("javax.swing.JTable$")
                || (k.isAnonymousClass() && k.getSuperclass() == DefaultTableCellRenderer.class
                    && declaresOnlyAlignment(k));
    }

    /** Renderer ẩn danh chỉ dùng để căn giữa (khối khởi tạo, không override phương thức). */
    private static boolean declaresOnlyAlignment(Class<?> k) {
        return k.getDeclaredMethods().length == 0;
    }

    private static void scrollPane(JScrollPane sp) {
        Component view = sp.getViewport().getView();
        if (sp.getBorder() instanceof TitledBorder) {
            String title = ((TitledBorder) sp.getBorder()).getTitle();
            sp.setOpaque(true);
            sp.setBackground(CARD);
            sp.getViewport().setBackground(CARD);
            sp.putClientProperty(FlatClientProperties.STYLE, "arc: " + RADIUS);
            sp.setBorder(new CardTitleBorder(title));
        } else if (view instanceof JTable) {
            sp.setBorder(new FlatLineBorder(new Insets(0, 0, 0, 0), LINE, 1f, 0));
            sp.getViewport().setBackground(Color.WHITE);
        } else if (sp.getBorder() instanceof LineBorder) {
            sp.setBorder(new FlatLineBorder(new Insets(0, 0, 0, 0), LINE, 1f, 0));
        }
        sp.getVerticalScrollBar().setUnitIncrement(Math.max(16, sp.getVerticalScrollBar().getUnitIncrement()));
    }

    /** Viền thẻ bo góc + tiêu đề khối đặt bên trong, phía trên nội dung. */
    public static final class CardTitleBorder extends javax.swing.border.AbstractBorder {
        private final String title;

        public CardTitleBorder(String title) {
            this.title = title == null ? "" : title;
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(title.isEmpty() ? 12 : 40, 14, 12, 14);
            return insets;
        }

        @Override
        public void paintBorder(Component c, java.awt.Graphics g, int x, int y, int w, int h) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(LINE);
            g2.drawRoundRect(x, y, w - 1, h - 1, RADIUS, RADIUS);
            if (!title.isEmpty()) {
                g2.setFont(AppTheme.font(Font.BOLD, 14));
                g2.setColor(AppTheme.INK);
                g2.drawString(title, x + 16, y + 26);
            }
            g2.dispose();
        }
    }

    /** Ý nghĩa của một giá trị trạng thái → màu huy hiệu. */
    public enum Tone { SUCCESS, WARNING, DANGER, INFO, NEUTRAL }

    public static Tone toneOf(String status) {
        String t = normalize(status);
        if (t.isEmpty()) return Tone.NEUTRAL;
        if (t.matches(".*(huy|khoa|ngung|het han|het hieu luc|het hang|nghi viec|da xoa|tu choi|that bai|loi).*")) return Tone.DANGER;
        if (t.matches(".*(cho |chua |dang xu ly|tam |sap |dang dat|bao tri).*") || t.startsWith("cho")) return Tone.WARNING;
        if (t.matches(".*(dang giao|dang chuan bi|dang van chuyen|da duyet|da xac nhan|moi).*")) return Tone.INFO;
        if (t.matches(".*(hoat dong|hoan thanh|hoan tat|da thanh toan|da giao|con |kinh doanh|kich hoat|da nhap|dang lam|con hang|con ban|thanh cong|co tk).*")) return Tone.SUCCESS;
        return Tone.NEUTRAL;
    }

    /** Màu [nền, chữ] cho từng tông. */
    public static Color[] toneColors(Tone tone) {
        switch (tone) {
            case SUCCESS: return new Color[]{new Color(0xDCFCE7), new Color(0x15803D)};
            case WARNING: return new Color[]{new Color(0xFEF3C7), new Color(0xB45309)};
            case DANGER:  return new Color[]{new Color(0xFEE2E2), new Color(0xB91C1C)};
            case INFO:    return new Color[]{new Color(0xE0E7FF), new Color(0x4338CA)};
            default:      return new Color[]{new Color(0xF1F5F9), new Color(0x475569)};
        }
    }

    /** Huy hiệu trạng thái bo tròn, dùng cho mọi cột "Trạng thái". */
    public static final class StatusRenderer extends DefaultTableCellRenderer {
        private Color pillBg = Color.WHITE;
        private Color rowBg = Color.WHITE;

        StatusRenderer() {
            setHorizontalAlignment(SwingConstants.LEADING);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, sel, false, row, col);
            String text = value == null ? "" : String.valueOf(value).trim();
            Color[] c = toneColors(toneOf(text));
            pillBg = text.isEmpty() ? null : c[0];
            rowBg = sel ? table.getSelectionBackground() : Color.WHITE;
            setText(text);
            setForeground(c[1]);
            setFont(AppTheme.font(Font.BOLD, 12));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 12));
            return this;
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (pillBg != null) {
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                java.awt.FontMetrics fm = g2.getFontMetrics(getFont());
                int w = Math.min(getWidth() - 20, fm.stringWidth(getText()) + 20);
                int h = 22;
                g2.setColor(pillBg);
                g2.fillRoundRect(12, (getHeight() - h) / 2, w, h, h, h);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Bọc renderer tự viết: nếu ô hiển thị nút (vd: "Sửa", "Xoá", "Chi tiết") thì đổi
     * sang kiểu nút nhỏ viền mảnh — bảng nhiều hàng không bị "ngập" nút màu đặc.
     */
    static final class ActionDecorator implements TableCellRenderer {
        private final TableCellRenderer inner;

        ActionDecorator(TableCellRenderer inner) {
            this.inner = inner;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean focus, int row, int col) {
            Component c = inner.getTableCellRendererComponent(table, value, sel, focus, row, col);
            decorate(c);
            return c;
        }

        private static void decorate(Component c) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;
                if (b.getClientProperty("uikit.cell") == null) {
                    b.putClientProperty("uikit.cell", Boolean.TRUE);
                    boolean danger = roleOf(b.getText()) == Role.DANGER;
                    b.putClientProperty(FlatClientProperties.STYLE, danger
                            ? "background: #FFFFFF; foreground: #DC2626; borderColor: #FCA5A5; arc: 8; font: bold -1; margin: 2,10,2,10"
                            : "background: #FFFFFF; foreground: #4F46E5; borderColor: #C7D2FE; arc: 8; font: bold -1; margin: 2,10,2,10");
                    b.setBackground(null);
                    b.setForeground(null);
                    b.setContentAreaFilled(true);
                    b.setBorderPainted(true);
                }
            } else if (c instanceof Container) {
                for (Component k : ((Container) c).getComponents()) {
                    decorate(k);
                }
            }
        }
    }

    /** Header bảng: căn trái, đệm 12px, chữ đậm xám đậm, nền xám rất nhạt. */
    static final class HeaderRenderer extends DefaultTableCellRenderer {
        HeaderRenderer() {
            setHorizontalAlignment(SwingConstants.LEADING);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, false, false, row, col);
            setFont(AppTheme.font(Font.BOLD, 12));
            setForeground(HEADER_FG);
            setBackground(HEADER_BG);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    /** Ô dữ liệu: đệm 12px; số / tiền tệ căn phải để dễ so sánh theo cột. */
    public static final class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, sel, false, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            boolean numeric = value instanceof Number
                    || (value instanceof String && !((String) value).isBlank() && NUMERIC.matcher(((String) value).trim()).matches()
                        && ((String) value).trim().length() > 3);
            setHorizontalAlignment(numeric ? SwingConstants.RIGHT : SwingConstants.LEADING);
            if (!sel) {
                setBackground(Color.WHITE);
                setForeground(AppTheme.INK);
            }
            return this;
        }
    }

    // ── Tiện ích ──────────────────────────────────────────────────────────────
    private static void font(Component c) {
        Font f = c.getFont();
        if (f != null && !f.getFamily().equals(AppTheme.FONT_FAMILY) && !f.getFamily().toLowerCase().contains("emoji")
                && !(f instanceof javax.swing.plaf.UIResource)) {
            c.setFont(AppTheme.font(f.getStyle(), f.getSize()));
        }
    }

    static boolean isWhite(Color c) {
        return c != null && c.getRed() >= 250 && c.getGreen() >= 250 && c.getBlue() >= 250;
    }

    static boolean isNeutral(Color c) {
        int max = Math.max(c.getRed(), Math.max(c.getGreen(), c.getBlue()));
        int min = Math.min(c.getRed(), Math.min(c.getGreen(), c.getBlue()));
        return max - min <= 16;
    }

    /** Xám rất nhạt trung tính (nền phụ) — không bao gồm màu nhấn có chủ đích. */
    static boolean isNeutralLight(Color c) {
        return c != null && isNeutral(c) && Math.min(c.getRed(), Math.min(c.getGreen(), c.getBlue())) >= 232;
    }

    private static boolean isColorful(Color c) {
        return c != null && !isNeutral(c);
    }

    static String normalize(String s) {
        if (s == null) {
            return "";
        }
        String n = Normalizer.normalize(s.toLowerCase().trim(), Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}", "").replace('đ', 'd').replaceAll("<[^>]+>", "").trim();
    }

    /** Gán vai trò nút thủ công khi nhãn không đủ rõ (vd: nút icon "+" ). */
    public static void role(AbstractButton b, String role) {
        JButton jb = b instanceof JButton ? (JButton) b : null;
        if (jb == null) {
            return;
        }
        switch (role) {
            case "primary":
                AppTheme.primary(jb);
                break;
            case "danger":
                AppTheme.danger(jb);
                break;
            default:
                AppTheme.secondary(jb);
        }
        jb.putClientProperty(POLISHED, Boolean.TRUE);
    }
}
