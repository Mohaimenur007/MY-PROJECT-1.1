import java.awt.*;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.*;

/** Change the sign-in name and password (stored hashed in users.properties). */
public class SettingsView extends JPanel implements MainFrame.Page {
    private final MainFrame app;
    private final Theme.PassField current = new Theme.PassField("Current password");
    private final Theme.Field newUser = new Theme.Field("New username");
    private final Theme.PassField newPass = new Theme.PassField("New password (at least 6 characters)");
    private final Theme.PassField confirm = new Theme.PassField("Repeat the new password");

    public SettingsView(MainFrame app) {
        super(new GridBagLayout()); this.app = app; setOpaque(false);
        Theme.Card card = new Theme.Card(null, 22);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS)); card.setBorder(new EmptyBorder(26, 30, 26, 30));
        card.setPreferredSize(new Dimension(460, 460));
        add(card);
        JLabel t = Theme.label("Sign-in details", Theme.H2, Theme.TEXT), s = Theme.label("Your password is saved as a salted hash, never as plain text.", Theme.SMALL, Theme.TEXT2);
        for (JComponent c : new JComponent[] { t, s }) { c.setAlignmentX(0f); card.add(c); card.add(Box.createVerticalStrut(4)); }
        card.add(Box.createVerticalStrut(18));
        String[] caps = { "CURRENT PASSWORD", "USERNAME", "NEW PASSWORD", "CONFIRM" };
        JComponent[] fs = { current, newUser, newPass, confirm };
        for (int i = 0; i < fs.length; i++) {
            JLabel l = Theme.label(caps[i], Theme.LABEL, Theme.TEXT2); l.setAlignmentX(0f); card.add(l); card.add(Box.createVerticalStrut(5));
            fs[i].setAlignmentX(0f); fs[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, 44)); card.add(fs[i]); card.add(Box.createVerticalStrut(12));
        }
        Theme.Button save = new Theme.Button("Update sign-in"); save.setAlignmentX(0f); save.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        card.add(Box.createVerticalStrut(6)); card.add(save);
        save.addActionListener(e -> save());
    }

    private void save() {
        char[] np = newPass.getPassword(), cp = confirm.getPassword();
        try {
            if (!app.auth.check(app.auth.username(), current.getPassword())) { current.setError(true); app.toast("The current password is wrong", false); return; }
            current.setError(false);
            String u = newUser.getText().trim();
            if (u.length() < 3 || u.contains(" ")) { newUser.setError(true); app.toast("Usernames need 3+ characters and no spaces", false); return; }
            if (np.length < 6) { newPass.setError(true); app.toast("Use at least 6 characters", false); return; }
            if (!Arrays.equals(np, cp)) { confirm.setError(true); app.toast("The two passwords do not match", false); return; }
            app.auth.set(u, np);
            newUser.setError(false); newPass.setError(false); confirm.setError(false);
            current.setText(""); newPass.setText(""); confirm.setText("");
            app.toast("Sign-in details updated", true);
            app.repaint();
        } finally { Arrays.fill(np, '\0'); Arrays.fill(cp, '\0'); }
    }

    public String title() { return "Settings"; }
    public String subtitle() { return "Change who can sign in"; }
    public void refresh() { newUser.setText(app.auth.username()); }
}
