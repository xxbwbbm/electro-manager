package View.Common;

import Common.AppTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

/**
 * Thanh điều hướng bên trái dùng chung cho cửa sổ Quản trị và Khách hàng.
 *
 * <pre>
 *  ┌──────────────────────┐
 *  │ ▣  Tổng quan         │  ← mục đang mở: nền chàm, chữ trắng đậm
 *  │ ◫  Mua hàng          │  ← hover: nền trắng 8%
 *  │ ...                  │
 *  ├──────────────────────┤
 *  │ (AK) Họ tên       ⋮  │  ← chip người dùng: avatar chữ cái đầu
 *  │      Tài khoản       │
 *  └──────────────────────┘
 * </pre>
 *
 * API giữ nguyên như ListMenu cũ (setMenu, setSelectedIndex, setFullName...) để các
 * cửa sổ và file .form không phải thay đổi.
 */
public class SideNav extends JPanel {

    /** Callback chọn mục menu — tương thích cả hai interface EventMenuSelected cũ. */
    public interface MenuSelection {
        void selected(int index);
    }

    private static final Color TEXT = new Color(0xC7D2FE);       // indigo-200
    private static final Color TEXT_HOVER = Color.WHITE;
    private static final Color HOVER_BG = new Color(255, 255, 255, 20);
    private static final Color AVATAR_BG = new Color(0x6366F1);  // indigo-500
    private static final int ITEM_HEIGHT = 42;
    private static final int RADIUS = 12;

    private MenuSelection selection;
    private Runnable eventProfile;
    private Runnable eventUserNameClicked;

    private final JPanel itemsPanel = new JPanel();
    private final List<Item> items = new ArrayList<>();
    private int selectedIndex = -1;

    private final JLabel nameLabel = new JLabel("Khách");
    private final JLabel roleLabel = new JLabel("Tài khoản của tôi");
    private final Avatar avatar = new Avatar();

    public SideNav() {
        setOpaque(false);
        setLayout(new BorderLayout());

        itemsPanel.setOpaque(false);
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        add(buildUserChip(), BorderLayout.SOUTH);
    }

    // ── API tương thích ListMenu cũ ───────────────────────────────────────────
    protected void setSelectionHandler(MenuSelection selection) {
        this.selection = selection;
    }

    public void addEventProfileClicked(Runnable eventProfile) {
        this.eventProfile = eventProfile;
    }

    public void addEventUserNameClicked(Runnable eventUserNameClicked) {
        this.eventUserNameClicked = eventUserNameClicked;
    }

    public void setFullName(String name) {
        String n = (name == null || name.isBlank()) ? "Khách" : name.trim();
        nameLabel.setText(n);
        nameLabel.setToolTipText(n);
        avatar.setInitials(initials(n));
        repaint();
    }

    /** Dòng phụ dưới tên (vd: "Quản trị viên", "Khách hàng"). */
    public void setRoleText(String role) {
        roleLabel.setText(role);
    }

    public void setMenu(String[] labels) {
        itemsPanel.removeAll();
        items.clear();
        selectedIndex = -1;
        for (int i = 0; i < labels.length; i++) {
            Item item = new Item(labels[i], i);
            items.add(item);
            itemsPanel.add(item);
            itemsPanel.add(Box.createVerticalStrut(4));
        }
        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

    public void setSelectedIndex(int index) {
        selectedIndex = index;
        for (Item item : items) {
            item.refresh();
        }
    }

    public void clearSelection() {
        setSelectedIndex(-1);
    }

    // ── Thành phần ────────────────────────────────────────────────────────────
    private final class Item extends JComponent {

        private final String text;
        private final int index;
        private final Icons.LineIcon icon;
        private boolean hover;

        Item(String text, int index) {
            this.text = text;
            this.index = index;
            this.icon = (Icons.LineIcon) Icons.of(Icons.forLabel(text), 20, TEXT);
            setToolTipText(text);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            Dimension d = new Dimension(236, ITEM_HEIGHT);
            setPreferredSize(d);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, ITEM_HEIGHT));
            setAlignmentX(LEFT_ALIGNMENT);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    setSelectedIndex(Item.this.index);
                    if (selection != null) {
                        selection.selected(Item.this.index);
                    }
                }
            });
        }

        void refresh() {
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
            boolean selected = selectedIndex == index;
            if (selected) {
                g2.setColor(AppTheme.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);
            } else if (hover) {
                g2.setColor(HOVER_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);
            }
            Color fg = selected || hover ? TEXT_HOVER : TEXT;
            icon.setColor(fg);
            icon.paintIcon(this, g2, 14, (getHeight() - 20) / 2);

            g2.setFont(AppTheme.font(selected ? Font.BOLD : Font.PLAIN, 14));
            g2.setColor(fg);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, 46, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    private JComponent buildUserChip() {
        JPanel chip = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS + 2, RADIUS + 2);
                g2.dispose();
            }
        };
        chip.setOpaque(false);
        chip.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 6));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        nameLabel.setFont(AppTheme.font(Font.BOLD, 13));
        nameLabel.setForeground(Color.WHITE);
        roleLabel.setFont(AppTheme.font(Font.PLAIN, 12));
        roleLabel.setForeground(TEXT);
        text.add(nameLabel);
        text.add(Box.createVerticalStrut(2));
        text.add(roleLabel);

        // Bấm vào avatar/tên → mở hồ sơ
        MouseAdapter openProfile = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (eventUserNameClicked != null) {
                    eventUserNameClicked.run();
                }
            }
        };
        for (JComponent c : new JComponent[]{avatar, text, nameLabel, roleLabel}) {
            c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            c.addMouseListener(openProfile);
        }

        // Nút "⋮" → menu tuỳ chọn (hồ sơ, đăng xuất...)
        JLabel more = new JLabel(Icons.of(Icons.Glyph.DOTS, 20, TEXT));
        more.setToolTipText("Tuỳ chọn tài khoản");
        more.setHorizontalAlignment(SwingConstants.CENTER);
        more.setPreferredSize(new Dimension(32, 32));
        more.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        more.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (eventProfile != null) {
                    eventProfile.run();
                }
            }
        });

        chip.add(avatar, BorderLayout.WEST);
        chip.add(text, BorderLayout.CENTER);
        chip.add(more, BorderLayout.EAST);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(8, 12, 16, 12));
        wrap.add(chip);
        return wrap;
    }

    static String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) {
            return "?";
        }
        String first = parts[parts.length == 1 ? 0 : parts.length - 2].substring(0, 1);
        String last = parts.length == 1 ? "" : parts[parts.length - 1].substring(0, 1);
        return (first + last).toUpperCase();
    }

    /** Avatar tròn với chữ cái đầu của tên (vd: "Huỳnh Châu Anh Khoa" → "AK"). */
    private static final class Avatar extends JComponent {

        private String initials = "?";

        Avatar() {
            setPreferredSize(new Dimension(36, 36));
        }

        void setInitials(String initials) {
            this.initials = initials;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int d = Math.min(getWidth(), getHeight());
            int y0 = (getHeight() - d) / 2;
            g2.setColor(AVATAR_BG);
            g2.fillOval(0, y0, d, d);
            g2.setColor(Color.WHITE);
            g2.setFont(AppTheme.font(Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(initials, (d - fm.stringWidth(initials)) / 2, y0 + (d - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
