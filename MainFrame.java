import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.*;

/** Main window: animated sidebar, page transitions and toast messages. */
public class MainFrame extends JFrame {
    public interface Page { String title(); String subtitle(); void refresh(); }

    final Auth auth; final EmployeeStore store;
    private final Stage stage = new Stage();
    private final Sidebar sidebar;
    private final JLabel title = Theme.label("", Theme.H1, Theme.TEXT), subtitle = Theme.label("", Theme.BODY, Theme.TEXT2);
    private final Toasts toasts = new Toasts();
    final DashboardView dashboard; final EmployeesView employees; final EmployeeForm form; final SettingsView settings;

    public MainFrame(Auth auth, EmployeeStore store) {
        super("Employee Management");
        this.auth = auth; this.store = store;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1040, 640));

        dashboard = new DashboardView(this); employees = new EmployeesView(this); form = new EmployeeForm(this); settings = new SettingsView(this);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.BG); g2.fillRect(0, 0, getWidth(), getHeight());
                Scene3D.paintGlow(g2, getWidth() * 0.9, 0, 420, Theme.alpha(Theme.ACCENT2, 40));
                Scene3D.paintGlow(g2, getWidth() * 0.35, getHeight(), 380, Theme.alpha(Theme.ACCENT, 26));
                g2.dispose();
            }
        };
        sidebar = new Sidebar();
        root.add(sidebar, BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout()); main.setOpaque(false); main.setBorder(new EmptyBorder(26, 30, 22, 30));
        JPanel head = new JPanel(); head.setOpaque(false); head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.add(title); head.add(Box.createVerticalStrut(4)); head.add(subtitle); head.setBorder(new EmptyBorder(0, 4, 18, 0));
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        top.add(head, BorderLayout.WEST);
        top.add(new UserChip(), BorderLayout.EAST);
        main.add(top, BorderLayout.NORTH);
        main.add(stage, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);
        setGlassPane(toasts); toasts.setVisible(true);
        show(dashboard, false);
    }

    /** Switches page with a slide-and-fade transition. */
    public void show(JComponent page, boolean animate) {
        Page p = (Page) page;
        p.refresh();
        title.setText(p.title()); subtitle.setText(p.subtitle());
        sidebar.select(page);
        stage.swap(page, animate);
    }

    public void toast(String text, boolean ok) { toasts.push(text, ok); }

    // ------------------------------------------------------------------ stage
    static class Stage extends JPanel {
        private BufferedImage from, to; private float t = 1f; private Timer anim;
        Stage() { super(new BorderLayout()); setOpaque(false); }
        void swap(JComponent next, boolean animate) {
            if (anim != null) anim.stop();
            boolean canAnimate = animate && getComponentCount() > 0 && getWidth() > 0;
            from = canAnimate ? snapshot() : null;
            removeAll(); add(next); revalidate(); validate();
            if (!canAnimate) { t = 1f; repaint(); return; }
            to = snapshot(); t = 0f;
            anim = Theme.animate(360, p -> { t = p; repaint(); }, () -> { from = to = null; repaint(); });
        }
        private BufferedImage snapshot() {
            BufferedImage img = new BufferedImage(Math.max(1, getWidth()), Math.max(1, getHeight()), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics(); doLayoutTree(this); super.paint(g); g.dispose(); return img;
        }
        private static void doLayoutTree(Container c) { c.doLayout(); for (Component k : c.getComponents()) if (k instanceof Container) doLayoutTree((Container) k); }
        @Override public void paint(Graphics g) {
            if (t >= 1f || from == null || to == null) { super.paint(g); return; }
            Graphics2D g2 = (Graphics2D) g.create();
            float e = Theme.easeOut(t);
            g2.setComposite(AlphaComposite.SrcOver.derive(1 - e)); g2.drawImage(from, Math.round(-40 * e), 0, null);
            g2.setComposite(AlphaComposite.SrcOver.derive(e)); g2.drawImage(to, Math.round(40 * (1 - e)), 0, null);
            g2.dispose();
        }
    }

    // ---------------------------------------------------------------- sidebar
    class Sidebar extends JComponent {
        final String[][] items = { { "dashboard", "Dashboard" }, { "people", "Employees" }, { "add", "Add employee" }, { "settings", "Settings" } };
        int selected = 0, hover = -1; float pillY = 0f, hoverGlow[] = new float[5]; Timer pillAnim; final Timer glowTimer;
        Sidebar() {
            setPreferredSize(new Dimension(236, 10));
            addMouseMotionListener(new MouseMotionAdapter() { public void mouseMoved(MouseEvent e) { hover = itemAt(e.getY()); setCursor(Cursor.getPredefinedCursor(hover >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR)); } });
            addMouseListener(new MouseAdapter() {
                public void mouseExited(MouseEvent e) { hover = -1; }
                public void mouseClicked(MouseEvent e) {
                    int i = itemAt(e.getY());
                    if (i == 0) MainFrame.this.show(dashboard, true);
                    else if (i == 1) MainFrame.this.show(employees, true);
                    else if (i == 2) { form.startAdd(); MainFrame.this.show(form, true); }
                    else if (i == 3) MainFrame.this.show(settings, true);
                    else if (i == 4) signOut();
                }
            });
            glowTimer = new Timer(16, e -> { boolean m = false; for (int i = 0; i < hoverGlow.length; i++) { float to = i == hover ? 1f : 0f; float d = (to - hoverGlow[i]) * 0.2f; if (Math.abs(d) > 0.003f) { hoverGlow[i] += d; m = true; } else hoverGlow[i] = to; } if (m) repaint(); });
            glowTimer.start();
            pillY = rowY(0);
        }
        int rowY(int i) { return i < 4 ? 120 + i * 52 : getHeight() - 76; }
        int itemAt(int y) { for (int i = 0; i < 5; i++) if (y >= rowY(i) && y < rowY(i) + 44) return i; return -1; }
        void select(JComponent page) {
            int i = page == dashboard ? 0 : page == employees ? 1 : page == form ? (form.isEditing() ? 1 : 2) : 3;
            if (pillAnim != null) pillAnim.stop();
            final float fromY = pillY; final int toY = rowY(i); selected = i;
            pillAnim = Theme.animate(300, p -> { pillY = fromY + (toY - fromY) * Theme.easeOut(p); repaint(); }, null);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(Theme.SIDEBAR); g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Theme.BORDER); g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
            double s = System.currentTimeMillis() / 1000.0;
            Scene3D.paintGlow(g2, 42, 52, 30, Theme.alpha(Theme.ACCENT, 80));
            Scene3D.drawCube(g2, 42, 52, 12, s * 0.8, s * 1.1, Theme.CYAN, 1f);
            g2.setFont(Theme.H3); g2.setColor(Theme.TEXT); g2.drawString("Employee", 68, 48);
            g2.setFont(Theme.SMALL); g2.setColor(Theme.TEXT2); g2.drawString("Management", 68, 64);
            g2.setFont(Theme.LABEL); g2.setColor(Theme.MUTED); g2.drawString("MENU", 24, 108);
            // sliding selection pill
            g2.setPaint(new GradientPaint(16, 0, Theme.alpha(Theme.ACCENT, 70), getWidth() - 16, 0, Theme.alpha(Theme.ACCENT2, 30)));
            g2.fill(new RoundRectangle2D.Float(14, pillY, getWidth() - 28, 44, 14, 14));
            g2.setColor(Theme.CYAN); g2.fill(new RoundRectangle2D.Float(14, pillY + 12, 3.5f, 20, 3, 3));
            for (int i = 0; i < 5; i++) {
                String[] it = i < 4 ? items[i] : new String[] { "logout", "Sign out" };
                int y = rowY(i);
                if (hoverGlow[i] > 0.01f && i != selected) { g2.setColor(Theme.alpha(Color.WHITE, Math.round(14 * hoverGlow[i]))); g2.fill(new RoundRectangle2D.Float(14, y, getWidth() - 28, 44, 14, 14)); }
                Color c = i == selected ? Theme.TEXT : Theme.mix(Theme.TEXT2, Theme.TEXT, hoverGlow[i]);
                Theme.icon(g2, it[0], 30 + hoverGlow[i] * 3, y + 12, 20, i == 4 ? Theme.mix(Theme.TEXT2, Theme.RED, hoverGlow[i]) : c);
                g2.setFont(i == selected ? Theme.H3 : Theme.font(Font.PLAIN, 14f)); g2.setColor(c);
                g2.drawString(it[1], 62 + hoverGlow[i] * 3, y + 27);
            }
            g2.setFont(Theme.SMALL); g2.setColor(Theme.MUTED); g2.drawString("Data: employee_details.txt", 24, getHeight() - 20);
            g2.dispose();
            if (isShowing()) repaint(40, 0, 0, 90, 100); // keep the logo cube turning
        }
    }

    private void signOut() {
        LoginFrame l = new LoginFrame(auth, store);
        l.setBounds(getBounds()); l.setVisible(true); dispose();
    }

    class UserChip extends JComponent {
        UserChip() { setPreferredSize(new Dimension(190, 46)); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(Theme.CARD); g2.fill(new RoundRectangle2D.Float(0, 2, getWidth() - 1, 42, 22, 22));
            g2.setColor(Theme.BORDER); g2.draw(new RoundRectangle2D.Float(0.5f, 2.5f, getWidth() - 2, 41, 22, 22));
            g2.setPaint(new GradientPaint(6, 6, Theme.ACCENT, 38, 38, Theme.ACCENT2)); g2.fill(new Ellipse2D.Float(6, 7, 32, 32));
            String u = auth.username(); g2.setFont(Theme.H3); g2.setColor(Color.WHITE);
            g2.drawString(u.substring(0, 1).toUpperCase(), 17, 28);
            g2.setColor(Theme.TEXT); g2.drawString(u, 48, 22);
            g2.setFont(Theme.SMALL); g2.setColor(Theme.GREEN); g2.drawString("● Admin", 48, 37);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ toasts
    static class Toasts extends JComponent {
        final List<Object[]> items = new ArrayList<Object[]>(); final Timer timer;
        Toasts() { setOpaque(false); timer = new Timer(16, e -> { long now = System.currentTimeMillis(); items.removeIf(o -> now - (Long) o[2] > 3200); repaint(); if (items.isEmpty()) ((Timer) e.getSource()).stop(); }); }
        void push(String text, boolean ok) { items.add(new Object[] { text, ok, System.currentTimeMillis() }); timer.start(); }
        @Override public boolean contains(int x, int y) { return false; } // never blocks clicks
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g); long now = System.currentTimeMillis(); int y = 18;
            for (int i = 0; i < items.size(); i++) {
                Object[] o = items.get(i); float age = (now - (Long) o[2]) / 1000f;
                float in = Theme.easeOut(age / 0.35f), out = 1 - Theme.ease((age - 2.7f) / 0.5f), a = Math.min(in, out);
                String s = (String) o[0]; boolean ok = (Boolean) o[1];
                g2.setFont(Theme.H3); int w = g2.getFontMetrics().stringWidth(s) + 70, h = 50;
                int x = (getWidth() - w) / 2 + 118;
                g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0, a)));
                g2.translate(0, Math.round((1 - in) * -20));
                g2.setColor(new Color(0, 0, 0, 90)); g2.fill(new RoundRectangle2D.Float(x + 2, y + 6, w, h, 16, 16));
                g2.setColor(new Color(24, 30, 62)); g2.fill(new RoundRectangle2D.Float(x, y, w, h, 16, 16));
                Color c = ok ? Theme.GREEN : Theme.RED;
                g2.setColor(Theme.alpha(c, 160)); g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, 16, 16));
                Theme.icon(g2, ok ? "check" : "alert", x + 16, y + 15, 20, c);
                g2.setColor(Theme.TEXT); g2.drawString(s, x + 48, y + 30);
                // shrinking time bar
                float left = Math.max(0, 1 - age / 3.2f);
                g2.setColor(Theme.alpha(c, 180)); g2.fill(new RoundRectangle2D.Float(x + 12, y + h - 5, (w - 24) * left, 2.5f, 2, 2));
                g2.translate(0, -Math.round((1 - in) * -20));
                y += h + 10;
            }
            g2.dispose();
        }
    }
}
