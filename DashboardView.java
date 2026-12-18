import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.*;

/** Overview page: count-up KPI cards, a 3D bar chart, an animated donut and the latest employees. */
public class DashboardView extends JPanel implements MainFrame.Page {
    private final MainFrame app;
    private final Kpi[] kpis = { new Kpi("people", "Employees", Theme.ACCENT), new Kpi("money", "Monthly payroll", Theme.GREEN),
                                 new Kpi("chart", "Average salary", Theme.CYAN), new Kpi("cap", "Job titles", Theme.ACCENT2) };
    private final IsoBarChart bars = new IsoBarChart("");
    private final Donut donut = new Donut();
    private final RecentList recent = new RecentList();

    public DashboardView(MainFrame app) {
        super(new BorderLayout(0, 18)); this.app = app; setOpaque(false);
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0)); row.setOpaque(false);
        for (Kpi k : kpis) row.add(k);
        add(row, BorderLayout.NORTH);

        JPanel mid = new JPanel(new GridBagLayout()); mid.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints(); c.fill = GridBagConstraints.BOTH; c.weighty = 1;
        c.gridx = 0; c.weightx = 0.5; c.insets = new Insets(0, 0, 0, 16); mid.add(card("Headcount by job title", "3D view · hover a bar", bars), c);
        c.gridx = 1; c.weightx = 0.25; mid.add(card("Education", "share of the team", donut), c);
        c.gridx = 2; c.weightx = 0.25; c.insets = new Insets(0, 0, 0, 0); mid.add(card("Recently added", "newest first", recent), c);
        add(mid, BorderLayout.CENTER);
    }

    private static JComponent card(String t, String s, JComponent body) {
        Theme.Card c = new Theme.Card(new BorderLayout(0, 10));
        JPanel h = new JPanel(); h.setOpaque(false); h.setLayout(new BoxLayout(h, BoxLayout.Y_AXIS));
        h.add(Theme.label(t, Theme.H2, Theme.TEXT)); h.add(Box.createVerticalStrut(2)); h.add(Theme.label(s, Theme.SMALL, Theme.MUTED));
        c.add(h, BorderLayout.NORTH); c.add(body, BorderLayout.CENTER);
        return c;
    }

    public String title() { return "Dashboard"; }
    public String subtitle() { return "Your team at a glance"; }

    public void refresh() {
        List<Employee> all = app.store.all();
        double total = 0; Map<String, Double> byTitle = new LinkedHashMap<String, Double>(); Map<String, Double> byEdu = new TreeMap<String, Double>();
        for (Employee e : all) {
            total += e.salaryValue();
            String d = e.designation.isEmpty() ? "Other" : e.designation;
            byTitle.put(d, byTitle.getOrDefault(d, 0.0) + 1);
            String ed = e.education.isEmpty() ? "Other" : e.education;
            byEdu.put(ed, byEdu.getOrDefault(ed, 0.0) + 1);
        }
        List<Map.Entry<String, Double>> sorted = new ArrayList<Map.Entry<String, Double>>(byTitle.entrySet());
        Collections.sort(sorted, (a, b) -> Double.compare(b.getValue(), a.getValue()));
        Map<String, Double> top = new LinkedHashMap<String, Double>(); for (Map.Entry<String, Double> en : sorted) top.put(en.getKey(), en.getValue());
        kpis[0].animateTo(all.size(), "", "");
        kpis[1].animateTo(total, "Tk ", "");
        kpis[2].animateTo(all.isEmpty() ? 0 : total / all.size(), "Tk ", "");
        kpis[3].animateTo(byTitle.size(), "", "");
        bars.setData(top);
        donut.setData(byEdu);
        List<Employee> rev = new ArrayList<Employee>(all); Collections.reverse(rev);
        recent.setData(rev.subList(0, Math.min(6, rev.size())));
    }

    // ------------------------------------------------------------ KPI card
    static class Kpi extends Theme.Card {
        final String icon, name; final Color color; double value, shown; String pre = "", post = ""; float hover; Timer ht;
        Kpi(String icon, String name, Color color) {
            super(null); this.icon = icon; this.name = name; this.color = color; setPreferredSize(new Dimension(200, 112));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { tween(1); } public void mouseExited(MouseEvent e) { tween(0); }
            });
        }
        void tween(float to) { if (ht != null) ht.stop(); final float f = hover; ht = Theme.animate(200, p -> { hover = f + (to - f) * Theme.ease(p); repaint(); }, null); }
        void animateTo(double v, String pre, String post) {
            this.pre = pre; this.post = post; final double from = 0; value = v;
            Theme.animate(1000, p -> { shown = from + (v - from) * Theme.easeOut(p); repaint(); }, null);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.translate(0, -3 * hover);
            super.paintComponent(g2);
            Scene3D.paintGlow(g2, getWidth() - 30, 26, 60 + 20 * hover, Theme.alpha(color, Math.round(45 + 40 * hover)));
            g2.setColor(Theme.alpha(color, 50)); g2.fill(new RoundRectangle2D.Float(18, 18, 38, 38, 12, 12));
            Theme.icon(g2, icon, 27, 27, 20, color);
            g2.setFont(Theme.SMALL); g2.setColor(Theme.TEXT2); g2.drawString(name, 68, 33);
            g2.setFont(Theme.font(Font.BOLD, 24f)); g2.setColor(Theme.TEXT);
            g2.drawString(pre + NumberFormat.getIntegerInstance(Locale.US).format(Math.round(shown)) + post, 18, 90);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------ donut
    static class Donut extends JComponent {
        List<String> keys = new ArrayList<String>(); List<Double> vals = new ArrayList<Double>(); float sweep = 0f; int hover = -1;
        Donut() {
            setPreferredSize(new Dimension(200, 240));
            addMouseMotionListener(new MouseMotionAdapter() { public void mouseMoved(MouseEvent e) { int h = -1; for (int i = 0; i < keys.size(); i++) if (new Rectangle(0, legendY(i) - 12, getWidth(), 20).contains(e.getPoint())) h = i; if (h != hover) { hover = h; repaint(); } } });
            addMouseListener(new MouseAdapter() { public void mouseExited(MouseEvent e) { hover = -1; repaint(); } });
        }
        int legendY(int i) { int d = Math.min(getWidth() - 40, getHeight() - 30 - keys.size() * 22); return 18 + d + 22 + i * 22; }
        void setData(Map<String, Double> m) { keys = new ArrayList<String>(m.keySet()); vals = new ArrayList<Double>(m.values()); sweep = 0; Theme.animate(1100, p -> { sweep = Theme.easeOut(p); repaint(); }, null); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            double total = 0; for (double v : vals) total += v;
            int d = Math.max(60, Math.min(getWidth() - 40, getHeight() - 30 - keys.size() * 22)), x = (getWidth() - d) / 2, y = 8;
            if (total == 0) { g2.setColor(Theme.BORDER); g2.setStroke(new BasicStroke(16)); g2.draw(new Ellipse2D.Float(x + 8, y + 8, d - 16, d - 16)); g2.dispose(); return; }
            double start = 90;
            for (int i = 0; i < vals.size(); i++) {
                double ext = -360 * vals.get(i) / total * sweep;
                Color c = Theme.SERIES[(i + 2) % Theme.SERIES.length];
                float grow = i == hover ? 6 : 0;
                g2.setColor(c); g2.setStroke(new BasicStroke(18 + grow, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
                g2.draw(new Arc2D.Double(x + 10, y + 10, d - 20, d - 20, start, ext + (ext < -2 ? 1.5 : 0), Arc2D.OPEN));
                start += ext;
            }
            g2.setFont(Theme.font(Font.BOLD, 22f)); g2.setColor(Theme.TEXT);
            String s = String.valueOf(Math.round(total)); FontMetrics fm = g2.getFontMetrics();
            g2.drawString(s, x + (d - fm.stringWidth(s)) / 2, y + d / 2 + 4);
            g2.setFont(Theme.SMALL); g2.setColor(Theme.TEXT2); fm = g2.getFontMetrics();
            g2.drawString("people", x + (d - fm.stringWidth("people")) / 2, y + d / 2 + 20);
            for (int i = 0; i < keys.size(); i++) {
                int ly = legendY(i); Color c = Theme.SERIES[(i + 2) % Theme.SERIES.length];
                g2.setColor(c); g2.fill(new RoundRectangle2D.Float(8, ly - 9, 10, 10, 3, 3));
                g2.setFont(i == hover ? Theme.H3 : Theme.BODY); g2.setColor(i == hover ? Theme.TEXT : Theme.TEXT2); g2.drawString(keys.get(i), 26, ly);
                String pc = Math.round(100 * vals.get(i) / total) + "%"; g2.drawString(pc, getWidth() - 8 - g2.getFontMetrics().stringWidth(pc), ly);
            }
            g2.dispose();
        }
    }

    // ------------------------------------------------------------ recent list
    static class RecentList extends JComponent {
        List<Employee> data = new ArrayList<Employee>(); float in = 1f;
        RecentList() { setPreferredSize(new Dimension(220, 240)); }
        void setData(List<Employee> d) { data = new ArrayList<Employee>(d); in = 0; Theme.animate(800, p -> { in = p; repaint(); }, null); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            if (data.isEmpty()) { g2.setFont(Theme.BODY); g2.setColor(Theme.MUTED); g2.drawString("Nobody added yet", 4, 24); }
            for (int i = 0; i < data.size(); i++) {
                float a = Theme.easeOut(in * 2.2f - i * 0.22f); if (a <= 0) continue;
                Employee e = data.get(i); int y = i * 50 + Math.round((1 - a) * 14);
                g2.setComposite(AlphaComposite.SrcOver.derive(a));
                Color c = Theme.SERIES[Math.abs(e.id.hashCode()) % Theme.SERIES.length];
                g2.setPaint(new GradientPaint(0, y, c, 36, y + 36, Theme.mix(c, Theme.ACCENT2, 0.6f))); g2.fill(new Ellipse2D.Float(0, y + 4, 36, 36));
                g2.setFont(Theme.H3); g2.setColor(Color.WHITE); String ini = initials(e.name); FontMetrics fm = g2.getFontMetrics();
                g2.drawString(ini, 18 - fm.stringWidth(ini) / 2, y + 27);
                g2.setColor(Theme.TEXT); g2.drawString(trim(e.name, 20), 48, y + 19);
                g2.setFont(Theme.SMALL); g2.setColor(Theme.TEXT2); g2.drawString(trim(e.designation, 22) + " · #" + e.id, 48, y + 36);
            }
            g2.dispose();
        }
        static String initials(String n) { String[] p = n.trim().split("\\s+"); String s = p[0].isEmpty() ? "?" : p[0].substring(0, 1); if (p.length > 1) s += p[p.length - 1].substring(0, 1); return s.toUpperCase(); }
        static String trim(String s, int n) { return s.length() > n ? s.substring(0, n - 1) + "…" : s; }
    }
}
