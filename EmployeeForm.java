import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicComboBoxUI;

/** Add / edit form with inline validation messages and a shake on errors. */
public class EmployeeForm extends JPanel implements MainFrame.Page {
    private final MainFrame app;
    private final Map<String, Theme.Field> fields = new LinkedHashMap<String, Theme.Field>();
    private final Map<String, JLabel> errors = new HashMap<String, JLabel>();
    private final JComboBox<String> education = new JComboBox<String>(new String[] { "SSC", "HSC", "Diploma", "BSc", "BBA", "BA", "MSc", "MBA", "MA", "PhD" });
    private final JLabel idLabel = Theme.label("", Theme.H2, Theme.CYAN);
    private final Theme.Card card;
    private Employee editing; private float shake = 0f;

    private static final String[][] SPEC = {
        { "name", "Full name", "e.g. Ayesha Rahman" }, { "fatherName", "Father's name", "e.g. Abdur Rahman" },
        { "dob", "Date of birth", "DD/MM/YYYY" }, { "phone", "Phone", "01XXXXXXXXX" },
        { "email", "Email", "name@company.com" }, { "nid", "NID number", "10, 13 or 17 digits" },
        { "designation", "Job title", "e.g. Data Analyst" }, { "salary", "Monthly salary (Tk)", "e.g. 45000" },
        { "address", "Address", "House, road, area, city" },
    };

    public EmployeeForm(MainFrame app) {
        super(new BorderLayout()); this.app = app; setOpaque(false);
        card = new Theme.Card(new BorderLayout(0, 18), 22) {
            @Override public void paint(Graphics g) { Graphics2D g2 = (Graphics2D) g.create(); g2.translate(shake, 0); super.paint(g2); g2.dispose(); }
        };
        card.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel head = new JPanel(new BorderLayout()); head.setOpaque(false);
        JPanel ht = new JPanel(); ht.setOpaque(false); ht.setLayout(new BoxLayout(ht, BoxLayout.Y_AXIS));
        ht.add(Theme.label("Employee details", Theme.H2, Theme.TEXT)); ht.add(Box.createVerticalStrut(3));
        ht.add(Theme.label("Every field is checked before saving. Phone numbers keep their leading 0.", Theme.SMALL, Theme.TEXT2));
        head.add(ht, BorderLayout.WEST);
        JPanel idBox = new JPanel(); idBox.setOpaque(false); idBox.setLayout(new BoxLayout(idBox, BoxLayout.Y_AXIS));
        JLabel idCap = Theme.label("EMPLOYEE ID", Theme.LABEL, Theme.MUTED); idCap.setAlignmentX(1f); idLabel.setAlignmentX(1f);
        idBox.add(idCap); idBox.add(idLabel); head.add(idBox, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout()); grid.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints(); c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.insets = new Insets(0, 0, 4, 18);
        int i = 0;
        for (String[] s : SPEC) {
            Theme.Field f = new Theme.Field(s[2]); fields.put(s[0], f);
            JLabel err = Theme.label(" ", Theme.SMALL, Theme.RED); errors.put(s[0], err);
            boolean wide = s[0].equals("address");
            int row = wide ? 4 : i / 2;
            c.gridx = wide ? 0 : i % 2; c.gridwidth = wide ? 2 : 1; c.gridy = row * 3;
            grid.add(Theme.label(s[1].toUpperCase(), Theme.LABEL, Theme.TEXT2), c);
            c.gridy++; grid.add(f, c); c.gridy++; grid.add(err, c);
            if (!wide) i++;
            f.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                void clear() { f.setError(false); err.setText(" "); }
                public void insertUpdate(javax.swing.event.DocumentEvent e) { clear(); } public void removeUpdate(javax.swing.event.DocumentEvent e) { clear(); } public void changedUpdate(javax.swing.event.DocumentEvent e) {}
            });
        }
        c.gridx = 0; c.gridwidth = 1; c.gridy = 15; grid.add(Theme.label("EDUCATION", Theme.LABEL, Theme.TEXT2), c);
        c.gridy = 16; styleCombo(education); grid.add(education, c);
        card.add(grid, BorderLayout.CENTER);

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); foot.setOpaque(false);
        Theme.Button cancel = new Theme.Button("Cancel", Theme.TEXT2, Theme.TEXT, true), save = new Theme.Button("Save employee");
        foot.add(cancel); foot.add(save);
        card.add(foot, BorderLayout.SOUTH);

        JScrollPane sp = new JScrollPane(card); sp.setOpaque(false); sp.getViewport().setOpaque(false); sp.setBorder(null);
        sp.getVerticalScrollBar().setUI(new EmployeesView.SlimScroll()); sp.getVerticalScrollBar().setUnitIncrement(16); sp.getVerticalScrollBar().setOpaque(false);
        add(sp);
        cancel.addActionListener(e -> app.show(app.employees, true));
        save.addActionListener(e -> save());
    }

    private static void styleCombo(JComboBox<String> cb) {
        cb.setFont(Theme.BODY); cb.setForeground(Theme.TEXT); cb.setBackground(new Color(10, 13, 30)); cb.setPreferredSize(new Dimension(10, 42));
        cb.setBorder(new LineBorder(Theme.BORDER, 1, true));
        cb.setUI(new BasicComboBoxUI() {
            protected JButton createArrowButton() {
                JButton b = new JButton() { protected void paintComponent(Graphics g) { Graphics2D g2 = Theme.smooth(g); g2.setColor(Theme.TEXT2); g2.setStroke(new BasicStroke(1.8f)); int x = getWidth() / 2, y = getHeight() / 2; g2.drawLine(x - 5, y - 2, x, y + 3); g2.drawLine(x, y + 3, x + 5, y - 2); g2.dispose(); } };
                b.setBorder(null); b.setContentAreaFilled(false); return b;
            }
            public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean f) { g.setColor(new Color(10, 13, 30)); g.fillRect(r.x, r.y, r.width, r.height); }
        });
        cb.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                JLabel lb = (JLabel) super.getListCellRendererComponent(l, v, i, s, f);
                lb.setBorder(new EmptyBorder(8, 12, 8, 12)); lb.setFont(Theme.BODY);
                lb.setBackground(s ? Theme.ACCENT : new Color(18, 22, 46)); lb.setForeground(Theme.TEXT); return lb;
            }
        });
    }

    public boolean isEditing() { return editing != null; }

    public void startAdd() { editing = null; for (Theme.Field f : fields.values()) f.setText(""); education.setSelectedItem("BSc"); idLabel.setText("#" + app.store.newId()); clearErrors(); }

    public void startEdit(Employee e) {
        editing = e.copy();
        fields.get("name").setText(e.name); fields.get("fatherName").setText(e.fatherName); fields.get("dob").setText(e.dob);
        fields.get("phone").setText(e.phone); fields.get("email").setText(e.email); fields.get("nid").setText(e.nid);
        fields.get("designation").setText(e.designation); fields.get("salary").setText(e.salary); fields.get("address").setText(e.address);
        education.setSelectedItem(e.education); if (education.getSelectedIndex() < 0) { education.addItem(e.education); education.setSelectedItem(e.education); }
        idLabel.setText("#" + e.id); clearErrors();
    }

    private void clearErrors() { for (String k : fields.keySet()) { fields.get(k).setError(false); errors.get(k).setText(" "); } }

    private void save() {
        Employee e = new Employee();
        e.name = v("name"); e.fatherName = v("fatherName"); e.dob = v("dob"); e.phone = v("phone").replace(" ", "").replace("-", "");
        e.email = v("email"); e.nid = v("nid").replace(" ", ""); e.designation = v("designation"); e.salary = v("salary").replace(",", ""); e.address = v("address");
        e.education = String.valueOf(education.getSelectedItem());
        e.id = idLabel.getText().replace("#", "");
        Map<String, String> err = EmployeeStore.validate(e);
        clearErrors();
        if (!err.isEmpty()) {
            for (Map.Entry<String, String> en : err.entrySet()) { fields.get(en.getKey()).setError(true); errors.get(en.getKey()).setText(en.getValue()); }
            fields.get(err.keySet().iterator().next()).requestFocusInWindow();
            Theme.animate(420, p -> { shake = (float) (Math.sin(p * Math.PI * 6) * 10 * (1 - p)); card.repaint(); }, () -> { shake = 0; card.repaint(); });
            app.toast("Please fix " + err.size() + (err.size() == 1 ? " field" : " fields"), false);
            return;
        }
        try {
            if (editing != null) { app.store.update(e); app.toast(e.name + " was updated", true); }
            else { app.store.add(e); app.toast(e.name + " was added", true); }
            editing = null;
            app.show(app.employees, true);
        } catch (RuntimeException ex) { app.toast(ex.getMessage(), false); }
    }
    private String v(String k) { return fields.get(k).getText().trim(); }

    public String title() { return editing != null ? "Edit employee" : "Add employee"; }
    public String subtitle() { return editing != null ? "Change the details and save. The old record is replaced." : "A new ID is created for each employee"; }
    public void refresh() {}
}
