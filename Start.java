import java.awt.*;
import java.io.File;
import javax.swing.*;

/** Entry point: javac *.java && java Start */
public class Start {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            UIManager.put("OptionPane.background", Theme.PANEL);
            UIManager.put("Panel.background", Theme.PANEL);
            UIManager.put("OptionPane.messageForeground", Theme.TEXT);
            UIManager.put("OptionPane.messageFont", Theme.BODY);
            UIManager.put("Button.background", Theme.CARD);
            UIManager.put("Button.foreground", Theme.TEXT);
            UIManager.put("ToolTip.background", Theme.CARD);
            UIManager.put("ToolTip.foreground", Theme.TEXT);
            UIManager.put("Table.scrollPaneBorder", BorderFactory.createEmptyBorder());
            UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
            File dir = new File(System.getProperty("user.dir"));
            EmployeeStore store = new EmployeeStore(new File(dir, "employee_details.txt"));
            Auth auth = new Auth(new File(dir, "users.properties"));
            new LoginFrame(auth, store).setVisible(true);
        });
    }
}
