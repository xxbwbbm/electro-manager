package View.Common;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.text.Normalizer;
import javax.swing.Icon;

/**
 * Bộ icon nét mảnh (line icon) vẽ bằng Java2D — không cần file ảnh, sắc nét ở mọi
 * độ phân giải và tự đổi màu theo trạng thái (thường / hover / đang chọn).
 *
 * <p>Mọi icon được thiết kế trên lưới 24×24, nét 1.8px, đầu nét bo tròn — cùng một
 * "giọng" hình ảnh cho toàn bộ menu.</p>
 */
public final class Icons {

    public enum Glyph {
        DASHBOARD, CART, BOX, TOOL, RECEIPT, USERS, BADGE, WAREHOUSE, TAG, TRUCK,
        CALENDAR, SHIELD, HOME, CLOCK, GIFT, DOTS, CHEVRON_RIGHT
    }

    private Icons() {
    }

    public static Icon of(Glyph glyph, int size, Color color) {
        return new LineIcon(glyph, size, color);
    }

    /** Chọn icon theo nhãn menu tiếng Việt (không phân biệt dấu, hoa thường). */
    public static Glyph forLabel(String label) {
        String t = normalize(label);
        if (t.contains("tong quan")) return Glyph.DASHBOARD;
        if (t.contains("trang chu")) return Glyph.HOME;
        if (t.contains("mua hang") && t.contains("lich su")) return Glyph.CLOCK;
        if (t.contains("gio hang") || t.contains("mua hang")) return Glyph.CART;
        if (t.contains("san pham") || t.contains("quan ly sp")) return Glyph.BOX;
        if (t.contains("dich vu")) return Glyph.TOOL;
        if (t.contains("don hang") || t.contains("hoa don")) return Glyph.RECEIPT;
        if (t.contains("khach hang")) return Glyph.USERS;
        if (t.contains("nhan vien")) return Glyph.BADGE;
        if (t.contains("ton kho")) return Glyph.WAREHOUSE;
        if (t.contains("khuyen mai") || t.contains("voucher")) return Glyph.TAG;
        if (t.contains("nhap kho")) return Glyph.TRUCK;
        if (t.contains("cham cong") || t.contains("lich")) return Glyph.CALENDAR;
        if (t.contains("bao hanh")) return Glyph.SHIELD;
        return Glyph.DASHBOARD;
    }

    static String normalize(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s.toLowerCase().trim(), Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}", "").replace('đ', 'd');
    }

    /** Icon có thể đổi màu (dùng cho trạng thái hover/selected). */
    public static final class LineIcon implements Icon {

        private final Glyph glyph;
        private final int size;
        private Color color;

        LineIcon(Glyph glyph, int size, Color color) {
            this.glyph = glyph;
            this.size = size;
            this.color = color;
        }

        public void setColor(Color color) {
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            double s = size / 24.0;
            g2.scale(s, s);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            draw(g2);
            g2.dispose();
        }

        private void draw(Graphics2D g) {
            switch (glyph) {
                case DASHBOARD:
                    g.draw(rr(3.5, 3.5, 7, 7, 2));
                    g.draw(rr(13.5, 3.5, 7, 7, 2));
                    g.draw(rr(3.5, 13.5, 7, 7, 2));
                    g.draw(rr(13.5, 13.5, 7, 7, 2));
                    break;
                case HOME:
                    g.draw(path(3.5, 11, 12, 4, 20.5, 11));
                    g.draw(path(5.5, 9.5, 5.5, 20, 18.5, 20, 18.5, 9.5));
                    g.draw(path(10, 20, 10, 14.5, 14, 14.5, 14, 20));
                    break;
                case CART:
                    g.draw(path(2.5, 4, 5, 4, 7.5, 15.5, 18.5, 15.5, 20.5, 7.5, 6, 7.5));
                    g.draw(new Ellipse2D.Double(8, 18, 2.6, 2.6));
                    g.draw(new Ellipse2D.Double(16, 18, 2.6, 2.6));
                    break;
                case BOX:
                    g.draw(path(12, 3, 20, 7.5, 20, 16.5, 12, 21, 4, 16.5, 4, 7.5, 12, 3));
                    g.draw(path(4, 7.5, 12, 12, 20, 7.5));
                    g.draw(new Line2D.Double(12, 12, 12, 21));
                    break;
                case TOOL:
                    // cờ lê: tay cầm chéo + đầu tròn có ngàm
                    g.draw(new Line2D.Double(5, 19, 12.5, 11.5));
                    Path2D head = new Path2D.Double();
                    head.moveTo(12.5, 11.5);
                    head.curveTo(11, 8, 13, 4, 17, 4);
                    head.lineTo(15, 7.5);
                    head.lineTo(16.5, 9);
                    head.lineTo(20, 7);
                    head.curveTo(20, 11, 16, 13, 12.5, 11.5);
                    g.draw(head);
                    break;
                case RECEIPT:
                    g.draw(path(5.5, 3.5, 18.5, 3.5, 18.5, 20.5, 16, 19, 13.5, 20.5, 11, 19, 8.5, 20.5, 5.5, 19, 5.5, 3.5));
                    g.draw(new Line2D.Double(9, 8.5, 15, 8.5));
                    g.draw(new Line2D.Double(9, 12, 15, 12));
                    g.draw(new Line2D.Double(9, 15.5, 12.5, 15.5));
                    break;
                case USERS:
                    g.draw(new Ellipse2D.Double(5.5, 4.5, 6, 6));
                    g.draw(arc(2.5, 13.5, 12, 14));
                    g.draw(new Ellipse2D.Double(14, 6, 4.5, 4.5));
                    g.draw(path(16, 13.8, 18.5, 13.8, 21.5, 16.5, 21.5, 19.5));
                    break;
                case BADGE:
                    g.draw(rr(4, 5, 16, 15, 3));
                    g.draw(new Ellipse2D.Double(9.5, 8.5, 5, 5));
                    g.draw(path(8, 17, 9.5, 15.2, 14.5, 15.2, 16, 17));
                    g.draw(new Line2D.Double(10, 3, 14, 3));
                    break;
                case WAREHOUSE:
                    g.draw(path(3, 9, 12, 4, 21, 9, 21, 20, 3, 20, 3, 9));
                    g.draw(path(7, 20, 7, 12.5, 17, 12.5, 17, 20));
                    g.draw(new Line2D.Double(7, 16, 17, 16));
                    break;
                case TAG:
                    g.draw(path(3.5, 4.5, 11.5, 4.5, 20, 13, 13, 20, 4.5, 11.5, 3.5, 4.5));
                    g.draw(new Ellipse2D.Double(7, 7.5, 2.4, 2.4));
                    break;
                case TRUCK:
                    g.draw(rr(2.5, 6, 11, 10, 1.5));
                    g.draw(path(13.5, 9, 17.5, 9, 21, 12.5, 21, 16, 13.5, 16));
                    g.draw(new Ellipse2D.Double(5, 15.5, 3.6, 3.6));
                    g.draw(new Ellipse2D.Double(15.5, 15.5, 3.6, 3.6));
                    break;
                case CALENDAR:
                    g.draw(rr(3.5, 5, 17, 15.5, 3));
                    g.draw(new Line2D.Double(3.5, 10, 20.5, 10));
                    g.draw(new Line2D.Double(8, 3, 8, 6.5));
                    g.draw(new Line2D.Double(16, 3, 16, 6.5));
                    g.draw(path(9, 15, 11, 17, 15, 13));
                    break;
                case SHIELD:
                    Path2D sh = new Path2D.Double();
                    sh.moveTo(12, 3);
                    sh.lineTo(19.5, 6);
                    sh.curveTo(19.5, 13, 17, 18, 12, 21);
                    sh.curveTo(7, 18, 4.5, 13, 4.5, 6);
                    sh.closePath();
                    g.draw(sh);
                    g.draw(path(8.8, 12, 11, 14.2, 15.5, 9.8));
                    break;
                case CLOCK:
                    g.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                    g.draw(path(12, 7.5, 12, 12, 15, 14));
                    break;
                case GIFT:
                    g.draw(rr(4, 9, 16, 11.5, 2));
                    g.draw(new Line2D.Double(3, 9, 21, 9));
                    g.draw(new Line2D.Double(12, 9, 12, 20.5));
                    g.draw(path(12, 9, 9, 5, 7, 7, 12, 9, 15, 5, 17, 7, 12, 9));
                    break;
                case DOTS:
                    g.fill(new Ellipse2D.Double(10.6, 4.6, 2.8, 2.8));
                    g.fill(new Ellipse2D.Double(10.6, 10.6, 2.8, 2.8));
                    g.fill(new Ellipse2D.Double(10.6, 16.6, 2.8, 2.8));
                    break;
                case CHEVRON_RIGHT:
                    g.draw(path(9.5, 6, 15.5, 12, 9.5, 18));
                    break;
                default:
                    break;
            }
        }

        private static RoundRectangle2D rr(double x, double y, double w, double h, double r) {
            return new RoundRectangle2D.Double(x, y, w, h, r * 2, r * 2);
        }

        private static Path2D path(double... pts) {
            Path2D p = new Path2D.Double();
            p.moveTo(pts[0], pts[1]);
            for (int i = 2; i < pts.length; i += 2) {
                p.lineTo(pts[i], pts[i + 1]);
            }
            return p;
        }

        /** Nửa trên elip làm "vai" người. */
        private static Path2D arc(double x1, double baseY, double x2, double topY) {
            Path2D p = new Path2D.Double();
            p.moveTo(x1, baseY + 6);
            p.curveTo(x1, baseY, x2, baseY, x2, baseY + 6);
            return p;
        }
    }
}
