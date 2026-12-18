import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;

/** Colours, fonts and the custom-painted widgets used across the app. */
public final class Theme {
    private Theme() {}

    // ---- palette -------------------------------------------------------
    public static final Color BG        = new Color(9, 12, 28);
    public static final Color PANEL     = new Color(14, 18, 40);
    public static final Color CARD      = new Color(21, 26, 54);
    public static final Color CARD_HI   = new Color(28, 34, 68);
    public static final Color SIDEBAR   = new Color(11, 14, 32);
    public static final Color BORDER    = new Color(42, 50, 92);
    public static final Color ACCENT    = new Color(80, 140, 255);
    public static final Color ACCENT2   = new Color(140, 92, 255);
    public static final Color CYAN      = new Color(34, 211, 238);
    public static final Color GREEN     = new Color(52, 211, 153);
    public static final Color AMBER     = new Color(251, 191, 36);
    public static final Color RED       = new Color(248, 90, 100);
    public static final Color TEXT      = new Color(232, 236, 255);
    public static final Color TEXT2     = new Color(150, 160, 198);
    public static final Color MUTED     = new Color(92, 102, 142);
    public static final Color[] SERIES  = { ACCENT, ACCENT2, CYAN, GREEN, AMBER, RED, new Color(244, 114, 182), new Color(163, 230, 53) };

    // ---- fonts ---------------------------------------------------------
    private static final String FAMILY = pickFamily("Segoe UI", "Inter", "Helvetica Neue", "Arial", "Dialog");
    private static String pickFamily(String... names) {
        java.util.Set<String> have = new java.util.HashSet<String>(java.util.Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String n : names) if (have.contains(n)) return n;
        return "Dialog";
    }
    public static Font font(int style, float size) { return new Font(FAMILY, style, 12).deriveFont(style, size); }
    public static final Font H1 = font(Font.BOLD, 26f), H2 = font(Font.BOLD, 18f), H3 = font(Font.BOLD, 14f),
                             BODY = font(Font.PLAIN, 13f), SMALL = font(Font.PLAIN, 11.5f), LABEL = font(Font.BOLD, 11.5f);

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }
    public static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a))); }
    public static Color mix(Color a, Color b, float t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(Math.round(a.getRed() + (b.getRed() - a.getRed()) * t), Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                         Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t), Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }
    public static float ease(float t) { t = Math.max(0, Math.min(1, t)); return t * t * (3 - 2 * t); }
    public static float easeOut(float t) { t = Math.max(0, Math.min(1, t)); return 1 - (1 - t) * (1 - t) * (1 - t); }

    /** A ~60 fps timer that calls back with progress 0..1 over the given duration. */
    public static Timer animate(final int ms, final java.util.function.Consumer<Float> step, final Runnable done) {
        final long start = System.currentTimeMillis();
        final Timer t = new Timer(15, null);
        t.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                float p = Math.min(1f, (System.currentTimeMillis() - start) / (float) ms);
                step.accept(p);
                if (p >= 1f) { t.stop(); if (done != null) done.run(); }
            }
        });
        t.start();
        return t;
    }

    // ---- rounded card panel ---------------------------------------------
    public static class Card extends JPanel {
        private final int radius;
        public Card(LayoutManager lm, int radius) { super(lm); this.radius = radius; setOpaque(false); setBorder(new EmptyBorder(18, 20, 18, 20)); }
        public Card(LayoutManager lm) { this(lm, 18); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setPaint(new GradientPaint(0, 0, CARD_HI, 0, getHeight(), CARD));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.setColor(BORDER);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, radius, radius));
            g2.dispose();
        }
    }

    // ---- button with animated hover and press ----------------------------
    public static class Button extends JButton {
        private float hover = 0f, pressT = 0f; private Timer anim; private final Color base, fg; private final boolean ghost;
        public Button(String text, Color base, Color fg, boolean ghost) {
            super(text); this.base = base; this.fg = fg; this.ghost = ghost;
            setFont(H3); setForeground(fg); setFocusPainted(false); setBorderPainted(false); setContentAreaFilled(false); setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); setBorder(new EmptyBorder(10, 18, 10, 18));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { tweenHover(1f); }
                public void mouseExited(MouseEvent e)  { tweenHover(0f); }
                public void mousePressed(MouseEvent e) { pressT = 1f; repaint(); }
                public void mouseReleased(MouseEvent e){ pressT = 0f; repaint(); }
            });
        }
        public Button(String text) { this(text, ACCENT, Color.WHITE, false); }
        private void tweenHover(final float to) {
            if (anim != null) anim.stop();
            final float from = hover;
            anim = animate(180, p -> { hover = from + (to - from) * ease(p); repaint(); }, null);
        }
        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize(); return new Dimension(Math.max(d.width, 110), Math.max(d.height, 40));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int w = getWidth(), h = getHeight(); float lift = hover * 2f - pressT;
            g2.translate(0, -lift + 2);
            if (!ghost) {
                for (int i = 6; i >= 1; i--) { // soft glow that grows on hover
                    g2.setColor(alpha(base, Math.round(10 * hover)));
                    g2.fill(new RoundRectangle2D.Float(-i + 2, -i + 4, w + 2 * i - 4, h + 2 * i - 8, 16 + i, 16 + i));
                }
                Color top = mix(base, Color.WHITE, 0.12f + 0.1f * hover), bot = mix(base, ACCENT2, 0.35f);
                g2.setPaint(new GradientPaint(0, 0, top, w, h, bot));
                g2.fill(new RoundRectangle2D.Float(2, 2, w - 4, h - 6, 14, 14));
            } else {
                g2.setColor(alpha(base, Math.round(30 + 50 * hover)));
                g2.fill(new RoundRectangle2D.Float(2, 2, w - 4, h - 6, 14, 14));
                g2.setColor(alpha(base, 140));
                g2.draw(new RoundRectangle2D.Float(2.5f, 2.5f, w - 5, h - 7, 14, 14));
            }
            g2.setFont(getFont()); g2.setColor(isEnabled() ? fg : MUTED);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h - 4 + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    // ---- text field with placeholder and animated focus line --------------
    public static class Field extends JTextField {
        private final String hint; private float focus = 0f; private Timer anim; private boolean error;
        public Field(String hint) {
            this.hint = hint; setOpaque(false); setFont(BODY); setForeground(TEXT); setCaretColor(CYAN);
            setBorder(new EmptyBorder(10, 14, 10, 14)); setSelectionColor(alpha(ACCENT, 120));
            addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) { tween(1f); }
                public void focusLost(FocusEvent e) { tween(0f); }
            });
        }
        public void setError(boolean e) { error = e; repaint(); }
        private void tween(final float to) { if (anim != null) anim.stop(); final float from = focus; anim = animate(220, p -> { focus = from + (to - from) * ease(p); repaint(); }, null); }
        @Override public Dimension getPreferredSize() { Dimension d = super.getPreferredSize(); return new Dimension(d.width, 42); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(new Color(10, 13, 30));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
            Color line = error ? RED : mix(BORDER, ACCENT, focus);
            g2.setColor(line); g2.setStroke(new BasicStroke(1.2f + focus * 0.6f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, 12, 12));
            if (focus > 0.01f && !error) { // glowing bar that grows from the centre
                float bw = (getWidth() - 24) * focus;
                g2.setPaint(new GradientPaint(0, 0, CYAN, getWidth(), 0, ACCENT2));
                g2.fill(new RoundRectangle2D.Float((getWidth() - bw) / 2f, getHeight() - 3, bw, 2.2f, 2, 2));
            }
            g2.dispose();
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g3 = smooth(g); g3.setFont(BODY); g3.setColor(MUTED);
                FontMetrics fm = g3.getFontMetrics();
                g3.drawString(hint, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g3.dispose();
            }
        }
    }
    public static class PassField extends JPasswordField {
        public PassField(String hint) { setOpaque(false); setFont(BODY); setForeground(TEXT); setCaretColor(CYAN); setBorder(new EmptyBorder(10, 14, 10, 14)); this.hint = hint; }
        private final String hint; private boolean error;
        public void setError(boolean e) { error = e; repaint(); }
        @Override public Dimension getPreferredSize() { Dimension d = super.getPreferredSize(); return new Dimension(d.width, 42); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(new Color(10, 13, 30)); g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
            g2.setColor(error ? RED : isFocusOwner() ? ACCENT : BORDER); g2.setStroke(new BasicStroke(1.3f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, 12, 12));
            g2.dispose(); super.paintComponent(g);
            if (getPassword().length == 0 && !isFocusOwner()) {
                Graphics2D g3 = smooth(g); g3.setFont(BODY); g3.setColor(MUTED); FontMetrics fm = g3.getFontMetrics();
                g3.drawString(hint, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2); g3.dispose();
            }
        }
    }

    // ---- simple label helpers ---------------------------------------------
    public static JLabel label(String s, Font f, Color c) { JLabel l = new JLabel(s); l.setFont(f); l.setForeground(c); return l; }

    // ---- vector icons (no image files needed) -----------------------------
    public static void icon(Graphics2D g, String name, float x, float y, float s, Color c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y); g2.scale(s / 20f, s / 20f);
        g2.setColor(c); g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (name.equals("dashboard")) {
            g2.draw(new RoundRectangle2D.Float(2, 2, 7, 9, 2, 2)); g2.draw(new RoundRectangle2D.Float(11, 2, 7, 5, 2, 2));
            g2.draw(new RoundRectangle2D.Float(2, 13, 7, 5, 2, 2)); g2.draw(new RoundRectangle2D.Float(11, 9, 7, 9, 2, 2));
        } else if (name.equals("people")) {
            g2.draw(new Ellipse2D.Float(4, 3, 6, 6)); g2.draw(new Arc2D.Float(1, 11, 12, 10, 0, 180, Arc2D.OPEN));
            g2.draw(new Ellipse2D.Float(12, 4, 5, 5)); g2.draw(new Arc2D.Float(11, 11, 8, 8, 20, 150, Arc2D.OPEN));
        } else if (name.equals("add")) {
            g2.draw(new Ellipse2D.Float(2, 2, 16, 16)); g2.draw(new Line2D.Float(10, 6, 10, 14)); g2.draw(new Line2D.Float(6, 10, 14, 10));
        } else if (name.equals("settings")) {
            g2.draw(new Ellipse2D.Float(7, 7, 6, 6));
            for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4; g2.draw(new Line2D.Double(10 + Math.cos(a) * 5.5, 10 + Math.sin(a) * 5.5, 10 + Math.cos(a) * 8.5, 10 + Math.sin(a) * 8.5)); }
        } else if (name.equals("logout")) {
            g2.draw(new Line2D.Float(8, 10, 18, 10)); g2.draw(new Line2D.Float(14, 6, 18, 10)); g2.draw(new Line2D.Float(14, 14, 18, 10));
            Path2D p = new Path2D.Float(); p.moveTo(11, 3); p.lineTo(3, 3); p.lineTo(3, 17); p.lineTo(11, 17); g2.draw(p);
        } else if (name.equals("search")) {
            g2.draw(new Ellipse2D.Float(2, 2, 12, 12)); g2.draw(new Line2D.Float(12.5f, 12.5f, 18, 18));
        } else if (name.equals("edit")) {
            Path2D p = new Path2D.Float(); p.moveTo(3, 17); p.lineTo(4, 13); p.lineTo(14, 3); p.lineTo(17, 6); p.lineTo(7, 16); p.closePath(); g2.draw(p);
        } else if (name.equals("trash")) {
            g2.draw(new Line2D.Float(3, 5, 17, 5)); g2.draw(new RoundRectangle2D.Float(5, 5, 10, 13, 2, 2)); g2.draw(new Line2D.Float(8, 2.5f, 12, 2.5f));
        } else if (name.equals("money")) {
            g2.draw(new RoundRectangle2D.Float(1, 5, 18, 11, 3, 3)); g2.draw(new Ellipse2D.Float(7, 7.5f, 6, 6));
        } else if (name.equals("chart")) {
            g2.draw(new Line2D.Float(3, 17, 17, 17)); g2.draw(new Line2D.Float(5, 17, 5, 10)); g2.draw(new Line2D.Float(10, 17, 10, 4)); g2.draw(new Line2D.Float(15, 17, 15, 8));
        } else if (name.equals("cap")) {
            Path2D p = new Path2D.Float(); p.moveTo(1, 8); p.lineTo(10, 3); p.lineTo(19, 8); p.lineTo(10, 13); p.closePath(); g2.draw(p);
            g2.draw(new Arc2D.Float(5, 7, 10, 10, 180, 180, Arc2D.OPEN));
        } else if (name.equals("check")) {
            g2.draw(new Ellipse2D.Float(1, 1, 18, 18)); Path2D p = new Path2D.Float(); p.moveTo(6, 10); p.lineTo(9, 13); p.lineTo(14, 7); g2.draw(p);
        } else if (name.equals("alert")) {
            g2.draw(new Ellipse2D.Float(1, 1, 18, 18)); g2.draw(new Line2D.Float(10, 5.5f, 10, 11)); g2.fill(new Ellipse2D.Float(9, 13.5f, 2, 2));
        }
        g2.dispose();
    }
}
