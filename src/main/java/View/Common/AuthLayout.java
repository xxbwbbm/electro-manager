package View.Common;

import Common.AppTheme;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.net.URL;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Bố cục dùng chung cho các màn hình xác thực (đăng nhập, đăng ký, OTP, quên mật khẩu).
 *
 * <p>Các màn hình này được thiết kế bằng NetBeans GUI Builder (.form). Để không phá
 * file .form, lớp này <i>bọc lại</i> panel form đã sinh sẵn sau {@code initComponents()}:</p>
 * <pre>
 * ┌──────────────────────────┬───────────────────────────┐
 * │  [logo] Tên hệ thống     │                           │
 * │                          │      Tiêu đề (tuỳ chọn)   │
 * │  Câu giới thiệu lớn      │      ┌─────────────────┐  │
 * │                          │      │  panel form cũ  │  │
 * │   ╲__●  đường mạch đồng  │      └─────────────────┘  │
 * │  chú thích               │                           │
 * └──────────────────────────┴───────────────────────────┘
 * </pre>
 *
 * Cách dùng (trong constructor, sau initComponents):
 * <pre>AuthLayout.apply(this, jPanel3, "Đăng nhập", "Chào mừng bạn quay lại.");</pre>
 */
public final class AuthLayout {

    public static final String APP_NAME = "Electro Manager";
    private static final String TAGLINE = "Bán hàng, kho linh kiện và bảo hành trong cùng một ứng dụng.";
    private static final String CAPTION = "Hệ thống quản lý cửa hàng thiết bị điện tử & linh kiện";
    private static final Dimension WINDOW_SIZE = new Dimension(1080, 660);

    private AuthLayout() {
    }

    /**
     * Thay nội dung cửa sổ bằng bố cục xác thực, tái sử dụng {@code formPanel}.
     *
     * @param title    tiêu đề hiển thị phía trên form; {@code null} nếu form đã có tiêu đề riêng
     * @param subtitle mô tả ngắn dưới tiêu đề; có thể {@code null}
     */
    public static void apply(JFrame frame, JPanel formPanel, String title, String subtitle) {
        Container parent = formPanel.getParent();
        if (parent != null) {
            parent.remove(formPanel);
        }
        styleForm(formPanel);

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        if (title != null) {
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(AppTheme.font(Font.BOLD, 28));
            titleLabel.setForeground(AppTheme.INK);
            titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 6, 0));
            column.add(titleLabel);
        }
        if (subtitle != null) {
            JLabel sub = new JLabel("<html><div style='width:280px'>" + subtitle + "</div></html>");
            sub.setFont(AppTheme.font(Font.PLAIN, 14));
            sub.setForeground(AppTheme.MUTED);
            sub.setAlignmentX(Component.LEFT_ALIGNMENT);
            sub.setBorder(BorderFactory.createEmptyBorder(0, 20, 4, 0));
            column.add(sub);
        }
        JComponent formBox = cropToContent(formPanel);
        formBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        column.add(formBox);

        JPanel formSide = new JPanel(new GridBagLayout());
        formSide.setBackground(Color.WHITE);
        formSide.add(column, new GridBagConstraints());

        JPanel root = new JPanel(new BorderLayout());
        root.add(new BrandPanel(), BorderLayout.WEST);
        root.add(formSide, BorderLayout.CENTER);

        frame.setContentPane(root);
        frame.setTitle(title != null ? title + " · " + APP_NAME : APP_NAME);
        URL logo = AuthLayout.class.getResource("/Default/Icon/logo.png");
        if (logo != null) {
            frame.setIconImage(new ImageIcon(logo).getImage());
        }
        frame.setMinimumSize(new Dimension(920, 600));
        frame.setSize(WINDOW_SIZE);
        frame.setLocationRelativeTo(null);
    }

    /**
     * Form do GUI Builder sinh ra có khoảng trống cố định phía trên/dưới (để căn giữa
     * trong khung 500px cũ). Cắt bỏ phần trống đó để tiêu đề và form liền mạch.
     */
    private static JComponent cropToContent(JPanel formPanel) {
        Dimension pref = formPanel.getPreferredSize();
        formPanel.setSize(pref);
        formPanel.doLayout();
        int top = Integer.MAX_VALUE;
        int bottom = 0;
        for (Component c : formPanel.getComponents()) {
            if (c.isVisible() && c.getHeight() > 0) {
                top = Math.min(top, c.getY());
                bottom = Math.max(bottom, c.getY() + c.getHeight());
            }
        }
        if (top == Integer.MAX_VALUE) {
            return formPanel;
        }
        final int pad = 16;
        final int offset = Math.max(0, top - pad);
        int height = Math.min(pref.height, bottom + pad) - offset;
        JPanel box = new JPanel(null) {
            @Override
            public void doLayout() {
                formPanel.setBounds(0, -offset, getWidth(), pref.height);
            }
        };
        box.setOpaque(false);
        box.add(formPanel);
        Dimension size = new Dimension(pref.width, height);
        box.setPreferredSize(size);
        box.setMaximumSize(size);
        return box;
    }

    /** Đồng bộ kiểu dáng các thành phần trong form cũ với design system. */
    private static void styleForm(JPanel formPanel) {
        formPanel.setOpaque(false);
        formPanel.setPreferredSize(new Dimension(340, formPanel.getPreferredSize().height));
        for (Component c : allComponents(formPanel)) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;
                AppTheme.primary(b);
                b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
                String t = b.getText();
                if (t != null && t.equalsIgnoreCase("Tiếp Theo")) {
                    b.setText("Tiếp tục");
                } else if (t != null && t.equalsIgnoreCase("Đăng Nhập")) {
                    b.setText("Đăng nhập");
                }
            } else if (c instanceof JTextField) {
                ((JTextField) c).putClientProperty("JComponent.minimumHeight", 40);
            } else if (c instanceof JLabel) {
                JLabel l = (JLabel) c;
                Font f = l.getFont();
                if (f != null && f.isBold() && f.getSize() >= 16) {
                    // tiêu đề có sẵn trong form → cùng thang chữ với tiêu đề AuthLayout
                    l.setFont(AppTheme.font(Font.BOLD, 26));
                    l.setForeground(AppTheme.INK);
                } else if (l.getCursor().getType() == java.awt.Cursor.HAND_CURSOR
                        || AppTheme.PRIMARY.equals(l.getForeground())) {
                    l.setForeground(AppTheme.PRIMARY);
                    l.setFont(AppTheme.font(Font.BOLD, 13));
                } else {
                    l.setForeground(AppTheme.TEXT);
                }
            }
        }
    }

    private static java.util.List<Component> allComponents(Container c) {
        java.util.List<Component> list = new java.util.ArrayList<>();
        for (Component child : c.getComponents()) {
            list.add(child);
            if (child instanceof Container) {
                list.addAll(allComponents((Container) child));
            }
        }
        return list;
    }

    /**
     * Panel thương hiệu: nền "bo mạch" chàm, ảnh góc làm việc mờ phía sau và hoạ tiết
     * đường mạch đồng — điểm nhấn thị giác duy nhất của màn hình.
     */
    static final class BrandPanel extends JComponent {

        private final Image photo;
        private final Image logo;

        BrandPanel() {
            URL p = AuthLayout.class.getResource("/Login/Theme/theme.jpg");
            URL l = AuthLayout.class.getResource("/Default/Icon/logo.png");
            photo = p != null ? new ImageIcon(p).getImage() : null;
            logo = l != null ? new ImageIcon(l).getImage() : null;
            setPreferredSize(new Dimension(520, 600));
            setLayout(new GridBagLayout());
            buildText();
        }

        private void buildText() {
            JPanel box = new JPanel();
            box.setOpaque(false);
            box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

            JLabel brand = new JLabel(APP_NAME);
            brand.setFont(AppTheme.font(Font.BOLD, 20));
            brand.setForeground(Color.WHITE);
            if (logo != null) {
                brand.setIcon(new ImageIcon(logo.getScaledInstance(36, 36, Image.SCALE_SMOOTH)));
                brand.setIconTextGap(12);
            }

            JLabel headline = new JLabel("<html><div style='width:340px'>" + TAGLINE + "</div></html>");
            headline.setFont(AppTheme.font(Font.BOLD, 28));
            headline.setForeground(Color.WHITE);
            headline.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

            JLabel caption = new JLabel(CAPTION);
            caption.setFont(AppTheme.font(Font.PLAIN, 14));
            caption.setForeground(new Color(0xC7D2FE));

            for (JComponent c : new JComponent[]{brand, headline, caption}) {
                c.setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            box.add(brand);
            box.add(javax.swing.Box.createVerticalStrut(120));
            box.add(headline);
            box.add(caption);

            GridBagConstraints gc = new GridBagConstraints();
            gc.anchor = GridBagConstraints.NORTHWEST;
            gc.weightx = 1;
            gc.weighty = 1;
            gc.insets = new Insets(48, 48, 48, 48);
            add(box, gc);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int w = getWidth();
            int h = getHeight();

            g2.setPaint(new GradientPaint(0, 0, AppTheme.BOARD, 0, h, AppTheme.BOARD_DEEP));
            g2.fillRect(0, 0, w, h);

            if (photo != null && photo.getWidth(null) > 0) {
                // ảnh phủ kín (cover) với độ mờ thấp: tạo chiều sâu, không tranh chữ
                double scale = Math.max((double) w / photo.getWidth(null), (double) h / photo.getHeight(null));
                int pw = (int) (photo.getWidth(null) * scale);
                int ph = (int) (photo.getHeight(null) * scale);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.16f));
                g2.drawImage(photo, (w - pw) / 2, (h - ph) / 2, pw, ph, null);
                g2.setComposite(AlphaComposite.SrcOver);
            }

            paintTraces(g2, w, h);
            g2.dispose();
        }

        /** Đường mạch kiểu PCB: đoạn thẳng + bẻ góc 45°, kết thúc bằng pad tròn. */
        private void paintTraces(Graphics2D g2, int w, int h) {
            Random rnd = new Random(7); // cố định → hoạ tiết giống nhau mỗi lần vẽ
            int step = 22;
            Color trace = new Color(AppTheme.COPPER.getRed(), AppTheme.COPPER.getGreen(), AppTheme.COPPER.getBlue(), 150);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 9; i++) {
                int x = w;
                int y = h - 40 - i * step;
                Path2D path = new Path2D.Double();
                path.moveTo(x, y);
                x -= 40 + rnd.nextInt(120);
                path.lineTo(x, y);
                int rise = (1 + rnd.nextInt(3)) * step;
                x -= rise;
                y -= rise;
                path.lineTo(x, y);
                x -= 20 + rnd.nextInt(90);
                path.lineTo(x, y);
                g2.setColor(trace);
                g2.draw(path);
                int r = 4;
                g2.setColor(AppTheme.BOARD_DEEP);
                g2.fillOval(x - r - 2, y - r - 2, (r + 2) * 2, (r + 2) * 2);
                g2.setColor(trace);
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(x - r, y - r, r * 2, r * 2);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            }
        }
    }
}
