import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;

/** Splash and sign-in window over the animated 3D scene. */
public class LoginFrame extends JFrame {
    private final Auth auth;
    private final EmployeeStore store;
    private final GlassCard card;
    private final Theme.Field user = new Theme.Field("Username");
    private final Theme.PassField pass = new Theme.PassField("Password");
    private final JLabel error = Theme.label(" ", Theme.SMALL, Theme.RED);
    private float splash = 0f; // 0..1 loading bar before the card appears

    public LoginFrame(Auth auth, EmployeeStore store) {
        super("Employee Management");
        this.auth = auth; this.store = store;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 680); setMinimumSize(new Dimension(900, 600)); setLocationRelativeTo(null);

        Scene3D scene = new Scene3D() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (splash < 1f) paintSplash(g);
            }
        };
        scene.setLayout(new GridBagLayout());
        setContentPane(scene);

        card = new GlassCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(34, 38, 30, 38));
        card.setPreferredSize(new Dimension(400, 470));

        LogoCube logo = new LogoCube(); logo.setAlignmentX(0f);
        card.add(logo); card.add(Box.createVerticalStrut(14));
        JLabel t1 = Theme.label("Welcome back", Theme.H1, Theme.TEXT); t1.setAlignmentX(0f);
        JLabel t2 = Theme.label("Sign in to manage your team", Theme.BODY, Theme.TEXT2); t2.setAlignmentX(0f);
        card.add(t1); card.add(Box.createVerticalStrut(4)); card.add(t2); card.add(Box.createVerticalStrut(24));
        for (JComponent c : new JComponent[] { user, pass }) { c.setAlignmentX(0f); c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44)); }
        card.add(user); card.add(Box.createVerticalStrut(12)); card.add(pass); card.add(Box.createVerticalStrut(8));
        error.setAlignmentX(0f); card.add(error); card.add(Box.createVerticalStrut(14));
        Theme.Button go = new Theme.Button("Sign in"); go.setAlignmentX(0f); go.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        card.add(go); card.add(Box.createVerticalStrut(16));
        JLabel hint = Theme.label("First time? Use java / 1234, then change it in Settings.", Theme.SMALL, Theme.MUTED); hint.setAlignmentX(0f);
        card.add(hint);
        card.setVisible(false);
        scene.add(card);

        ActionListener submit = e -> signIn();
        go.addActionListener(submit); user.addActionListener(e -> pass.requestFocusInWindow()); pass.addActionListener(submit);

        // splash: a loading bar, then the card slides up and fades in
        Theme.animate(1300, p -> { splash = p; scene.repaint(); }, () -> {
            card.setVisible(true); card.revalidate();
            Theme.animate(650, p -> { card.alpha = Theme.easeOut(p); card.dy = 40 * (1 - Theme.easeOut(p)); card.repaint(); }, () -> user.requestFocusInWindow());
        });
    }

    private void paintSplash(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getContentPane().getWidth(), h = getContentPane().getHeight();
        float a = 1f - Theme.ease((splash - 0.8f) / 0.2f);
        g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, a)));
        double t = System.currentTimeMillis() / 1000.0;
        Scene3D.drawCube(g2, w / 2.0, h / 2.0 - 50, 46, t * 1.3, t * 1.7, Theme.ACCENT, 1f);
        g2.setFont(Theme.H1); g2.setColor(Theme.TEXT);
        String s = "Employee Management"; FontMetrics fm = g2.getFontMetrics();
        g2.drawString(s, (w - fm.stringWidth(s)) / 2, h / 2 + 50);
        int bw = 240, bx = (w - bw) / 2, by = h / 2 + 76;
        g2.setColor(Theme.BORDER); g2.fill(new RoundRectangle2D.Float(bx, by, bw, 5, 5, 5));
        g2.setPaint(new GradientPaint(bx, 0, Theme.CYAN, bx + bw, 0, Theme.ACCENT2));
        g2.fill(new RoundRectangle2D.Float(bx, by, bw * Theme.ease(splash / 0.85f), 5, 5, 5));
        g2.dispose();
    }

    private void signIn() {
        boolean ok = auth.check(user.getText().trim(), pass.getPassword());
        user.setError(!ok); pass.setError(!ok);
        if (!ok) {
            error.setText("Wrong username or password. Try again.");
            final int x0 = 0;
            Theme.animate(420, p -> { card.dx = (float) (Math.sin(p * Math.PI * 6) * 12 * (1 - p)) + x0; card.repaint(); }, () -> { card.dx = 0; card.repaint(); });
            return;
        }
        error.setText(" ");
        Theme.animate(380, p -> { card.alpha = 1 - p; card.dy = -30 * p; card.repaint(); }, () -> {
            MainFrame m = new MainFrame(auth, store);
            m.setBounds(getBounds()); m.setVisible(true);
            dispose();
        });
    }

    /** Translucent card that can fade and slide as one piece. */
    static class GlassCard extends JPanel {
        float alpha = 0f, dx = 0f, dy = 40f;
        GlassCard() { setOpaque(false); }
        @Override public void paint(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(dx, dy);
            g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, alpha))));
            super.paint(g2); g2.dispose();
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            for (int i = 14; i > 0; i -= 2) { g2.setColor(new Color(0, 0, 0, 6)); g2.fill(new RoundRectangle2D.Float(-i / 2f, i / 2f, getWidth() + i, getHeight() + i / 2f, 30, 30)); }
            g2.setPaint(new GradientPaint(0, 0, new Color(30, 36, 76, 225), 0, getHeight(), new Color(16, 20, 46, 235)));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 26, 26));
            g2.setPaint(new GradientPaint(0, 0, Theme.alpha(Theme.CYAN, 140), getWidth(), getHeight(), Theme.alpha(Theme.ACCENT2, 90)));
            g2.setStroke(new BasicStroke(1.3f)); g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, getWidth() - 2, getHeight() - 2, 26, 26));
            g2.dispose();
        }
    }

    /** Small spinning cube used as the logo. */
    static class LogoCube extends JComponent {
        private final Timer t = new Timer(16, e -> repaint());
        LogoCube() { setPreferredSize(new Dimension(64, 64)); setMaximumSize(new Dimension(64, 64)); }
        @Override public void addNotify() { super.addNotify(); t.start(); }
        @Override public void removeNotify() { t.stop(); super.removeNotify(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            double s = System.currentTimeMillis() / 1000.0;
            Scene3D.paintGlow(g2, 32, 32, 34, Theme.alpha(Theme.ACCENT, 90));
            Scene3D.drawCube(g2, 32, 32, 17, s * 0.9, s * 1.3, Theme.CYAN, 1f);
            g2.dispose();
        }
    }
}
