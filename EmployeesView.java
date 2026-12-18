import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;

/** Searchable employee table with edit and delete. */
public class EmployeesView extends JPanel implements MainFrame.Page {
    private final MainFrame app;
    private final Theme.Field search = new Theme.Field("Search by name, ID, phone or job title");
    private final DefaultTableModel model = new DefaultTableModel(new String[] { "Employee", "ID", "Job title", "Phone", "Email", "Education", "Salary" }, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model) {
        @Override protected void configureEnclosingScrollPane() { super.configureEnclosingScrollPane(); Container p = SwingUtilities.getAncestorOfClass(JScrollPane.class, this); if (p != null) ((JScrollPane) p).setBorder(null); }
    };
    private final JLabel count = Theme.label("", Theme.SMALL, Theme.TEXT2);
    private final Theme.Button edit = new Theme.Button("Edit", Theme.ACCENT, Theme.TEXT, true), delete = new Theme.Button("Delete", Theme.RED, Theme.TEXT, true);
    private List<Employee> rows = new ArrayList<Employee>();
    private int hoverRow = -1; private float fade = 1f;

    public EmployeesView(MainFrame app) {
        super(new BorderLayout(0, 14)); this.app = app; setOpaque(false);
        JPanel bar = new JPanel(new BorderLayout(12, 0)); bar.setOpaque(false);
        JPanel sw = new JPanel(new BorderLayout()) {
            @Override protected void paintChildren(Graphics g) { super.paintChildren(g); Graphics2D g2 = Theme.smooth(g); Theme.icon(g2, "search", getWidth() - 34, 12, 18, Theme.MUTED); g2.dispose(); }
        };
        sw.setOpaque(false); sw.add(search); search.setBorder(new EmptyBorder(10, 14, 10, 40));
        bar.add(sw, BorderLayout.CENTER);
        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); acts.setOpaque(false);
        Theme.Button add = new Theme.Button("+  Add employee");
        acts.add(edit); acts.add(delete); acts.add(add);
        bar.add(acts, BorderLayout.EAST);
        add(bar, BorderLayout.NORTH);

        style();
        JScrollPane sp = new JScrollPane(table) {
            @Override protected void paintComponent(Graphics g) { Graphics2D g2 = Theme.smooth(g); g2.setColor(Theme.CARD); g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 18, 18)); g2.dispose(); }
        };
        sp.setOpaque(false); sp.getViewport().setOpaque(false); sp.setBorder(null);
        sp.setViewportBorder(null);
        sp.getVerticalScrollBar().setUI(new SlimScroll()); sp.getVerticalScrollBar().setOpaque(false); sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
        JPanel tableCard = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) { Graphics2D g2 = Theme.smooth(g); g2.setColor(Theme.CARD); g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 18, 18)); g2.setColor(Theme.BORDER); g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, 18, 18)); g2.dispose(); }
        };
        tableCard.setOpaque(false); tableCard.setBorder(new EmptyBorder(8, 8, 8, 8)); tableCard.add(sp);
        add(tableCard, BorderLayout.CENTER);
        add(count, BorderLayout.SOUTH);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { fill(); } public void removeUpdate(DocumentEvent e) { fill(); } public void changedUpdate(DocumentEvent e) { fill(); }
        });
        add.addActionListener(e -> { app.form.startAdd(); app.show(app.form, true); });
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) editSelected(); }
            public void mouseExited(MouseEvent e) { hoverRow = -1; table.repaint(); }
        });
        table.addMouseMotionListener(new MouseMotionAdapter() { public void mouseMoved(MouseEvent e) { int r = table.rowAtPoint(e.getPoint()); if (r != hoverRow) { hoverRow = r; table.repaint(); } } });
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        updateButtons();
    }

    private void style() {
        table.setRowHeight(54); table.setShowGrid(false); table.setIntercellSpacing(new Dimension(0, 0));
        table.setOpaque(false); table.setFillsViewportHeight(true); table.setBackground(Theme.CARD); table.setForeground(Theme.TEXT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); table.setFocusable(false);
        JTableHeader h = table.getTableHeader(); h.setReorderingAllowed(false); h.setPreferredSize(new Dimension(10, 40));
        h.setDefaultRenderer((t, v, s, f, r, c) -> {
            JLabel l = Theme.label(String.valueOf(v).toUpperCase(), Theme.LABEL, Theme.MUTED);
            l.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(0, c == 0 ? 16 : 10, 0, 10)));
            l.setOpaque(true); l.setBackground(Theme.CARD); return l;
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                return new Cell(String.valueOf(v), r, c, sel);
            }
        });
        int[] widths = { 230, 70, 140, 120, 190, 80, 110 };
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    /** One painted table cell: avatar + name in the first column, a soft row highlight on hover. */
    class Cell extends JComponent {
        final String v; final int r, c; final boolean sel;
        Cell(String v, int r, int c, boolean sel) { this.v = v; this.r = r; this.c = c; this.sel = sel; }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            float a = Theme.easeOut(fade * 2.5f - r * 0.12f);
            g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0, Math.min(1, a))));
            Color bg = sel ? Theme.alpha(Theme.ACCENT, 70) : r == hoverRow ? Theme.alpha(Color.WHITE, 12) : new Color(0, 0, 0, 0);
            g2.setColor(bg); g2.fillRect(0, 3, getWidth(), getHeight() - 6);
            if (sel && c == 0) { g2.setColor(Theme.CYAN); g2.fill(new RoundRectangle2D.Float(0, 14, 3, getHeight() - 28, 3, 3)); }
            g2.setColor(Theme.alpha(Theme.BORDER, 120)); g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            int dx = Math.round((1 - a) * 16);
            if (c == 0) {
                Employee e = rows.get(r); Color col = Theme.SERIES[Math.abs(e.id.hashCode()) % Theme.SERIES.length];
                g2.setPaint(new GradientPaint(16, 10, col, 50, 44, Theme.mix(col, Theme.ACCENT2, 0.6f))); g2.fill(new Ellipse2D.Float(16 + dx, 11, 32, 32));
                g2.setFont(Theme.LABEL); g2.setColor(Color.WHITE); String ini = DashboardView.RecentList.initials(e.name);
                g2.drawString(ini, 32 + dx - g2.getFontMetrics().stringWidth(ini) / 2, 31);
                g2.setFont(Theme.H3); g2.setColor(Theme.TEXT); g2.drawString(DashboardView.RecentList.trim(e.name, 24), 58 + dx, 25);
                g2.setFont(Theme.SMALL); g2.setColor(Theme.TEXT2); g2.drawString("Born " + e.dob, 58 + dx, 41);
            } else if (c == 1) {
                g2.setFont(Theme.font(Font.BOLD, 12f)); int w = g2.getFontMetrics().stringWidth(v) + 16;
                g2.setColor(Theme.alpha(Theme.ACCENT2, 60)); g2.fill(new RoundRectangle2D.Float(10 + dx, 16, w, 22, 11, 11));
                g2.setColor(new Color(196, 181, 253)); g2.drawString(v, 18 + dx, 31);
            } else {
                g2.setFont(c == 6 ? Theme.H3 : Theme.BODY); g2.setColor(c == 6 ? Theme.GREEN : Theme.TEXT2);
                String s = v; FontMetrics fm = g2.getFontMetrics(); while (fm.stringWidth(s) > getWidth() - 20 && s.length() > 2) s = s.substring(0, s.length() - 2) + "…";
                g2.drawString(s, 10 + dx, 32);
            }
            g2.dispose();
        }
    }

    private void fill() {
        String q = search.getText().trim().toLowerCase();
        rows = new ArrayList<Employee>();
        for (Employee e : app.store.all())
            if (q.isEmpty() || (e.name + " " + e.id + " " + e.phone + " " + e.designation + " " + e.email).toLowerCase().contains(q)) rows.add(e);
        model.setRowCount(0);
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.US);
        for (Employee e : rows) model.addRow(new Object[] { e.name, e.id, e.designation, e.phone, e.email, e.education, "Tk " + nf.format(Math.round(e.salaryValue())) });
        count.setText("  Showing " + rows.size() + " of " + app.store.all().size() + " employees · double-click a row to edit");
        updateButtons();
    }

    private Employee selected() { int r = table.getSelectedRow(); return r < 0 ? null : rows.get(r); }
    private void updateButtons() { boolean s = table.getSelectedRow() >= 0; edit.setEnabled(s); delete.setEnabled(s); }

    private void editSelected() { Employee e = selected(); if (e == null) return; app.form.startEdit(e); app.show(app.form, true); }

    private void deleteSelected() {
        Employee e = selected(); if (e == null) return;
        int ok = JOptionPane.showConfirmDialog(this, "Remove " + e.name + " (ID " + e.id + ")?\nThis cannot be undone.", "Remove employee", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        try { app.store.remove(e.id); app.toast(e.name + " was removed", true); }
        catch (RuntimeException ex) { app.toast(ex.getMessage(), false); }
        fill();
    }

    public String title() { return "Employees"; }
    public String subtitle() { return "Search, edit and remove records"; }
    public void refresh() {
        fill();
        fade = 0f; Theme.animate(700, p -> { fade = p; table.repaint(); }, null);
    }

    /** Thin rounded scrollbar. */
    static class SlimScroll extends javax.swing.plaf.basic.BasicScrollBarUI {
        protected JButton createDecreaseButton(int o) { return zero(); } protected JButton createIncreaseButton(int o) { return zero(); }
        private JButton zero() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b; }
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {}
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) { Graphics2D g2 = Theme.smooth(g); g2.setColor(Theme.BORDER); g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y, r.width - 4, r.height, 6, 6)); g2.dispose(); }
    }
}
