import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameDashboard dashboard = new GameDashboard();
            dashboard.setVisible(true);
        });
    }
}
