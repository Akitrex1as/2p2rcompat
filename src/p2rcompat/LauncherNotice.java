package p2rcompat;

import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

/** The window of {@link LauncherUpdate}, started as a separate program. Uses nothing but Java itself. */
public final class LauncherNotice {
    private LauncherNotice() {
    }

    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        JOptionPane pane = new JOptionPane("Cleanroom оновлено: " + args[0] + " → " + args[1] + ".\n\n"
                + "Натисни «Гаразд» і запусти гру ще раз.\nСвіти, налаштування й клавіші лишилися на місці.",
                JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{"Гаразд"}, "Гаразд");
        JDialog d = pane.createDialog("2P2R");
        d.setAlwaysOnTop(true);
        d.setAutoRequestFocus(false);                  // a key meant for another window must not close it unseen
        d.setVisible(true);
        System.exit(0);
    }
}
