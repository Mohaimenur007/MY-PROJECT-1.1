import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.Timer;

/** Animated sky background: white glass cubes and soft clouds over a faint moving grid. */
public class Scene3D extends JComponent {
    private static final double[][] V = { {-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1} };
    private static final int[][] F = { {0,1,2,3},{4,5,6,7},{0,1,5,4},{2,3,7,6},{1,2,6,5},{0,3,7,4} };
    private final double[][] cubes; // x, y, size, phase, colour index, depth
    private final Timer timer;
    private final long start = System.currentTimeMillis();
    private float intro = 0f;

    public Scene3D() {
        setOpaque(true);
        Random r = new Random(7);
        cubes = new double[9][];
        double[][] spots = { {0.14,0.24},{0.82,0.18},{0.9,0.62},{0.1,0.72},{0.32,0.86},{0.7,0.86},{0.55,0.12},{0.24,0.5},{0.78,0.42} };
        for (int i = 0; i < cubes.length; i++) cubes[i] = new double[] { spots[i][0], spots[i][1], 18 + r.nextInt(30), r.nextDouble() * 6, i % 3, 0.6 + r.nextDouble() * 0.6 };
        timer = new Timer(16, e -> { intro = Math.min(1f, intro + 0.02f); repaint(); });
    }
    @Override public void addNotify() { super.addNotify(); timer.start(); }
    @Override public void removeNotify() { timer.stop(); super.removeNotify(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight();
        double t = (System.currentTimeMillis() - start) / 1000.0;
        g2.setPaint(new GradientPaint(0, 0, Theme.SKY_A, 0, h, Theme.SKY_B));
        g2.fillRect(0, 0, w, h);
        // light from the top right, deeper blue bottom left, and slow drifting clouds
        paintGlow(g2, w * 0.8, 0, w * 0.6, Theme.alpha(Theme.SKY_C, 210));
        paintGlow(g2, w * 0.05, h, w * 0.5, new Color(15, 63, 166, 170));
        paintGlow(g2, w * 0.72 + Math.sin(t * 0.15) * 50, h * 0.22, w * 0.3, new Color(255, 255, 255, 70));
        paintGlow(g2, w * 0.28 + Math.cos(t * 0.12) * 40, h * 0.7, w * 0.26, new Color(255, 255, 255, 45));
        // perspective grid floor that scrolls towards the viewer
        double horizon = h * 0.58;
        g2.setStroke(new BasicStroke(1f));
        for (int i = -16; i <= 16; i++) {
            g2.setColor(new Color(255, 255, 255, 22));
            g2.draw(new Line2D.Double(w / 2.0 + i * 12, horizon, w / 2.0 + i * w * 0.18, h));
        }
        double scroll = (t * 0.35) % 1.0;
        for (int i = 0; i < 14; i++) {
            double k = (i + scroll) / 14.0, y = horizon + (h - horizon) * k * k;
            g2.setColor(new Color(255, 255, 255, (int) (6 + 34 * k)));
            g2.draw(new Line2D.Double(0, y, w, y));
        }
        // cubes, far ones first
        List<double[]> order = new ArrayList<double[]>(Arrays.asList(cubes));
        Collections.sort(order, (a, b) -> Double.compare(a[5], b[5]));
        for (double[] c : order) {
            double cx = c[0] * w, cy = c[1] * h + Math.sin(t * 0.9 + c[3]) * 10;
            double s = c[2] * c[5] * (0.4 + 0.6 * Theme.easeOut(intro));
            drawCube(g2, cx, cy, s, t * 0.5 + c[3], t * 0.7 + c[3] * 0.5, Color.WHITE, (float) Math.min(1, c[5]));
        }
        g2.dispose();
    }

    static void paintGlow(Graphics2D g2, double x, double y, double r, Color c) {
        RadialGradientPaint p = new RadialGradientPaint(new Point2D.Double(x, y), (float) r, new float[] { 0f, 1f }, new Color[] { c, Theme.alpha(c, 0) });
        g2.setPaint(p); g2.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
    }

    /** Draws one shaded cube rotated by (ax, ay) and centred at (cx, cy). */
    static void drawCube(Graphics2D g2, double cx, double cy, double size, double ax, double ay, Color col, float alpha) {
        double[][] p = new double[8][3];
        double ca = Math.cos(ax), sa = Math.sin(ax), cb = Math.cos(ay), sb = Math.sin(ay);
        for (int i = 0; i < 8; i++) {
            double x = V[i][0], y = V[i][1], z = V[i][2];
            double y1 = y * ca - z * sa, z1 = y * sa + z * ca;      // rotate around X
            double x2 = x * cb + z1 * sb, z2 = -x * sb + z1 * cb;   // rotate around Y
            double persp = 4.0 / (4.0 + z2);
            p[i][0] = cx + x2 * size * persp; p[i][1] = cy + y1 * size * persp; p[i][2] = z2;
        }
        Integer[] idx = { 0, 1, 2, 3, 4, 5 };
        final double[][] pp = p;
        Arrays.sort(idx, (a, b) -> Double.compare(depth(pp, F[b]), depth(pp, F[a])));
        for (int fi : idx) {
            int[] f = F[fi];
            Path2D path = new Path2D.Double();
            path.moveTo(p[f[0]][0], p[f[0]][1]);
            for (int k = 1; k < 4; k++) path.lineTo(p[f[k]][0], p[f[k]][1]);
            path.closePath();
            // light from the top left: brightness from the face normal
            double ux = p[f[1]][0] - p[f[0]][0], uy = p[f[1]][1] - p[f[0]][1], vx = p[f[3]][0] - p[f[0]][0], vy = p[f[3]][1] - p[f[0]][1];
            double cross = ux * vy - uy * vx;
            float light = (float) Math.max(0.25, Math.min(1, 0.55 + 0.45 * (-(p[f[0]][1] - cy) / (size + 1))));
            Color face = Theme.mix(Theme.alpha(col, Math.round(70 * alpha)), Theme.alpha(Color.WHITE, Math.round(60 * alpha)), light * 0.35f);
            if (cross != 0) { g2.setColor(face); g2.fill(path); }
            g2.setColor(Theme.alpha(Theme.mix(col, Color.WHITE, 0.35f), Math.round(200 * alpha)));
            g2.setStroke(new BasicStroke(1.3f)); g2.draw(path);
        }
    }
    private static double depth(double[][] p, int[] f) { return (p[f[0]][2] + p[f[1]][2] + p[f[2]][2] + p[f[3]][2]) / 4; }
}
