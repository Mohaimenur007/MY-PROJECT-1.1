import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.Timer;

/** Isometric 3D bar chart. Bars grow in one after another and lift when the mouse is over them. */
public class IsoBarChart extends JComponent {
    private List<String> labels = new ArrayList<String>();
    private List<Double> values = new ArrayList<Double>();
    private final String unit;
    private float grow = 0f; private int hover = -1; private final List<Shape> hit = new ArrayList<Shape>(); private final List<Rectangle> legendHit = new ArrayList<Rectangle>();
    private final float[] lift = new float[32];
    private final Timer liftTimer;

    public IsoBarChart(String unit) {
        this.unit = unit; setOpaque(false); setPreferredSize(new Dimension(420, 260));
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int h = -1; for (int i = 0; i < hit.size(); i++) if (hit.get(i).contains(e.getPoint()) || (i < legendHit.size() && legendHit.get(i).contains(e.getPoint()))) h = i;
                if (h != hover) { hover = h; setCursor(Cursor.getPredefinedCursor(h >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR)); }
            }
        });
        addMouseListener(new MouseAdapter() { public void mouseExited(MouseEvent e) { hover = -1; } });
        liftTimer = new Timer(16, e -> {
            boolean moving = false;
            for (int i = 0; i < lift.length; i++) { float to = i == hover ? 1f : 0f; float d = (to - lift[i]) * 0.2f; if (Math.abs(d) > 0.002f) { lift[i] += d; moving = true; } else lift[i] = to; }
            if (moving) repaint();
        });
    }
    @Override public void addNotify() { super.addNotify(); liftTimer.start(); }
    @Override public void removeNotify() { liftTimer.stop(); super.removeNotify(); }

    public void setData(Map<String, Double> data) {
        labels = new ArrayList<String>(data.keySet()); values = new ArrayList<Double>(data.values());
        if (labels.size() > 8) { labels = labels.subList(0, 8); values = values.subList(0, 8); }
        grow = 0f;
        Theme.animate(1100, p -> { grow = p; repaint(); }, null);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        hit.clear(); legendHit.clear();
        int n = labels.size(), w = getWidth(), h = getHeight();
        if (n == 0) { g2.setFont(Theme.BODY); g2.setColor(Theme.MUTED); g2.drawString("No employees yet", w / 2 - 50, h / 2); g2.dispose(); return; }
        double max = 1; for (double v : values) max = Math.max(max, v);
        double cos = Math.cos(Math.toRadians(30)), sin = 0.5;
        int legendW = 150;
        double slot = Math.min(64, (w - 60 - legendW) / (n * cos + 1.2)), bar = slot * 0.62;
        double baseX = 30 + slot * 0.4, baseY = h - 46, maxH = h - 110;
        // floor
        Path2D floor = new Path2D.Double();
        floor.moveTo(baseX - 14, baseY + 6); floor.lineTo(baseX + n * slot * cos + 10, baseY + 6 - n * slot * sin);
        floor.lineTo(baseX + n * slot * cos + 10 + bar * cos, baseY + 6 - n * slot * sin + bar * sin); floor.lineTo(baseX - 14 + bar * cos, baseY + 6 + bar * sin); floor.closePath();
        g2.setColor(Theme.alpha(Theme.ACCENT, 25)); g2.fill(floor); g2.setColor(Theme.alpha(Theme.ACCENT, 60)); g2.draw(floor);
        for (int i = 0; i < n; i++) {
            float local = Theme.easeOut((grow * (n + 2) - i) / 3f);
            double v = values.get(i), bh = Math.max(4, maxH * v / max) * local + lift[i] * 10;
            double x = baseX + i * slot * cos, y = baseY - i * slot * sin;
            Color c = Theme.SERIES[i % Theme.SERIES.length];
            // three visible faces of a box: left, right, top
            Path2D left = new Path2D.Double(); left.moveTo(x, y); left.lineTo(x + bar * cos, y + bar * sin); left.lineTo(x + bar * cos, y + bar * sin - bh); left.lineTo(x, y - bh); left.closePath();
            Path2D right = new Path2D.Double(); right.moveTo(x + bar * cos, y + bar * sin); right.lineTo(x + 2 * bar * cos, y); right.lineTo(x + 2 * bar * cos, y - bh); right.lineTo(x + bar * cos, y + bar * sin - bh); right.closePath();
            Path2D top = new Path2D.Double(); top.moveTo(x, y - bh); top.lineTo(x + bar * cos, y + bar * sin - bh); top.lineTo(x + 2 * bar * cos, y - bh); top.lineTo(x + bar * cos, y - bar * sin - bh); top.closePath();
            float hl = lift[i];
            g2.setPaint(new GradientPaint((float) x, (float) (y - bh), Theme.mix(c, Color.WHITE, 0.05f + 0.15f * hl), (float) x, (float) y, Theme.mix(c, Color.BLACK, 0.35f)));
            g2.fill(left);
            g2.setPaint(new GradientPaint((float) x, (float) (y - bh), Theme.mix(c, Color.BLACK, 0.2f - 0.1f * hl), (float) x, (float) y, Theme.mix(c, Color.BLACK, 0.6f)));
            g2.fill(right);
            g2.setColor(Theme.mix(c, Color.WHITE, 0.35f + 0.2f * hl)); g2.fill(top);
            g2.setColor(Theme.alpha(Color.WHITE, 60)); g2.setStroke(new BasicStroke(1f)); g2.draw(top);
            Area a = new Area(left); a.add(new Area(right)); a.add(new Area(top)); hit.add(a);
            // value on top, label underneath
            g2.setFont(Theme.LABEL); g2.setColor(Theme.alpha(Theme.TEXT, Math.round(255 * local)));
            String val = (v == Math.rint(v) ? String.valueOf((long) v) : String.format("%.1f", v)) + unit;
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(val, (float) (x + bar * cos - fm.stringWidth(val) / 2.0), (float) (y - bar * sin - bh - 8));
            // legend row
            int lx = w - legendW + 6, ly = 24 + i * 26;
            g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, local))));
            if (i == hover) { g2.setColor(Theme.alpha(Color.WHITE, 16)); g2.fill(new RoundRectangle2D.Float(lx - 6, ly - 15, legendW - 4, 23, 8, 8)); }
            g2.setColor(c); g2.fill(new RoundRectangle2D.Float(lx, ly - 9, 10, 10, 3, 3));
            g2.setFont(i == hover ? Theme.LABEL : Theme.SMALL); g2.setColor(i == hover ? Theme.TEXT : Theme.TEXT2);
            String lab = labels.get(i); FontMetrics lf = g2.getFontMetrics();
            while (lf.stringWidth(lab) > legendW - 44 && lab.length() > 3) lab = lab.substring(0, lab.length() - 2) + "…";
            g2.drawString(lab, lx + 16, ly);
            g2.drawString(val, w - 8 - lf.stringWidth(val), ly);
            g2.setComposite(AlphaComposite.SrcOver);
            hit.set(i, new Area(a)); legendHit.add(new Rectangle(lx - 6, ly - 15, legendW - 4, 23));
        }
        g2.dispose();
    }
}
