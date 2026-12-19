import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;

/** Colours, fonts and the custom-painted widgets used across the app. */
public final class Theme {
    private Theme() {}

    // ---- palette: light surfaces, one blue accent, lime for highlights ----
    public static final Color BG        = new Color(255, 255, 255);
    public static final Color PANEL     = new Color(255, 255, 255);
    public static final Color CARD      = new Color(255, 255, 255);
    public static final Color CARD_HI   = new Color(255, 255, 255);
    public static final Color SIDEBAR   = new Color(250, 250, 250);
    public static final Color GREY      = new Color(244, 244, 245);
    public static final Color BORDER    = new Color(228, 228, 231);
    public static final Color BORDER2   = new Color(212, 212, 216);
    public static final Color ACCENT    = new Color(37, 99, 235);
    public static final Color ACCENT2   = new Color(61, 134, 230);
    public static final Color SOFT      = new Color(239, 246, 255);
    public static final Color ACCENT_INK= new Color(30, 64, 175);
    public static final Color CYAN      = new Color(14, 165, 233);
    public static final Color GREEN     = new Color(22, 163, 74);
    public static final Color AMBER     = new Color(217, 119, 6);
    public static final Color RED       = new Color(220, 38, 38);
    public static final Color TEXT      = new Color(24, 24, 27);
    public static final Color TEXT2     = new Color(82, 82, 91);
    public static final Color MUTED     = new Color(161, 161, 170);
    public static final Color INK       = new Color(24, 24, 27);
    public static final Color LIME      = new Color(214, 244, 92);
    public static final Color LIME_INK  = new Color(27, 33, 8);
    public static final Color SKY_A     = new Color(21, 80, 200);
    public static final Color SKY_B     = new Color(61, 134, 230);
    public static final Color SKY_C     = new Color(156, 205, 244);
    public static final Color[] SERIES  = { new Color(29, 78, 216), new Color(37, 99, 235), new Color(59, 130, 246), new Color(96, 165, 250),
                                            new Color(147, 197, 253), new Color(14, 165, 233), new Color(56, 189, 248), new Color(125, 211, 252) };
    /** Soft avatar colours: background and text. */
    private static final Color[][] TINTS = { { new Color(224, 231, 255), new Color(55, 48, 163) }, { new Color(207, 250, 254), new Color(21, 94, 117) },
        { new Color(220, 252, 231), new Color(22, 101, 52) }, { new Color(255, 237, 213), new Color(154, 52, 18) }, { new Color(252, 231, 243), new Color(157, 23, 77) },
        { new Color(237, 233, 254), new Color(91, 33, 182) }, { new Color(254, 243, 199), new Color(146, 64, 14) }, { new Color(226, 232, 240), new Color(51, 65, 85) } };
    public static void avatar(Graphics2D g2, float x, float y, float d, String id, String name) {
        Color[] c = TINTS[Math.abs(id.hashCode()) % TINTS.length];
        g2.setColor(c[0]); g2.fill(new Ellipse2D.Float(x, y, d, d));
        g2.setFont(font(Font.BOLD, d * 0.36f)); g2.setColor(c[1]);
        String ini = DashboardView.RecentList.initials(name); FontMetrics fm = g2.getFontMetrics();
        g2.drawString(ini, x + (d - fm.stringWidth(ini)) / 2f, y + (d + fm.getAscent() - fm.getDescent()) / 2f);
    }
    /** Soft drop shadow under a rounded box. */
    public static void shadow(Graphics2D g2, float x, float y, float w, float h, float r, int strength) {
        for (int i = 1; i <= 6; i++) { g2.setColor(new Color(24, 24, 27, Math.max(1, strength - i))); g2.fill(new RoundRectangle2D.Float(x - i * .5f, y + i * .8f, w + i, h + i * .6f, r + i, r + i)); }
    }

    // ---- fonts ---------------------------------------------------------
    private static final String FAMILY = pickFamily("Inter", "Segoe UI", "Helvetica Neue", "Arial", "Dialog");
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
            g2.setColor(CARD);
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
            g2.translate(0, -lift * 0.5f + 1);
            float r = 12;
            if (!ghost) {
                if (isEnabled()) shadow(g2, 2, 2, w - 4, h - 6, r, 4 + Math.round(4 * hover));
                g2.setColor(isEnabled() ? mix(base, Color.BLACK, 0.12f * hover + 0.1f * pressT) : mix(base, Color.WHITE, 0.55f));
                g2.fill(new RoundRectangle2D.Float(2, 2, w - 4, h - 6, r, r));
            } else {
                g2.setColor(Color.WHITE); g2.fill(new RoundRectangle2D.Float(2, 2, w - 4, h - 6, r, r));
                g2.setColor(alpha(base, Math.round(20 * hover))); g2.fill(new RoundRectangle2D.Float(2, 2, w - 4, h - 6, r, r));
                g2.setColor(mix(BORDER2, base, 0.25f + 0.35f * hover));
                g2.draw(new RoundRectangle2D.Float(2.5f, 2.5f, w - 5, h - 7, r, r));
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
            this.hint = hint; setOpaque(false); setFont(BODY); setForeground(TEXT); setCaretColor(ACCENT);
            setBorder(new EmptyBorder(10, 14, 10, 14)); setSelectionColor(alpha(ACCENT, 60)); setSelectedTextColor(TEXT);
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
            paintBox(g2, getWidth(), getHeight(), focus, error);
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
        public PassField(String hint) { setOpaque(false); setFont(BODY); setForeground(TEXT); setCaretColor(ACCENT); setSelectionColor(alpha(ACCENT, 60)); setBorder(new EmptyBorder(10, 14, 10, 14)); this.hint = hint; }
        private final String hint; private boolean error;
        public void setError(boolean e) { error = e; repaint(); }
        @Override public Dimension getPreferredSize() { Dimension d = super.getPreferredSize(); return new Dimension(d.width, 42); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            paintBox(g2, getWidth(), getHeight(), isFocusOwner() ? 1f : 0f, error);
            g2.dispose(); super.paintComponent(g);
            if (getPassword().length == 0 && !isFocusOwner()) {
                Graphics2D g3 = smooth(g); g3.setFont(BODY); g3.setColor(MUTED); FontMetrics fm = g3.getFontMetrics();
                g3.drawString(hint, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2); g3.dispose();
            }
        }
    }

    /** White input box with a grey border, a blue ring when focused and a red one on error. */
    static void paintBox(Graphics2D g2, int w, int h, float focus, boolean error) {
        RoundRectangle2D box = new RoundRectangle2D.Float(2, 2, w - 5, h - 5, 10, 10);
        if (error || focus > 0.01f) { g2.setColor(error ? alpha(RED, 30) : alpha(ACCENT, Math.round(45 * focus))); g2.setStroke(new BasicStroke(4f)); g2.draw(box); }
        g2.setColor(Color.WHITE); g2.fill(box);
        g2.setColor(error ? RED : mix(BORDER2, ACCENT, focus)); g2.setStroke(new BasicStroke(1.2f)); g2.draw(box);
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
