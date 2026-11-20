package blackjack;

import java.awt.Image;
import java.awt.Taskbar;
import java.awt.Toolkit;
import java.net.URL;
import javax.swing.SwingUtilities;

public class Main {

    public static Image getAppIcon() {
        try {
            URL url = Main.class.getResource("/icon.png");
            if (url != null) {
                return Toolkit.getDefaultToolkit().getImage(url);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public static void main(String[] args) {
        System.setProperty("apple.awt.application.name", "Black Jack");
        try {
            Image icon = getAppIcon();
            if (icon != null && Taskbar.isTaskbarSupported()) {
                Taskbar taskbar = Taskbar.getTaskbar();
                if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
                    taskbar.setIconImage(icon);
                }
            }
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new UserSelectFrame());
    }

}

