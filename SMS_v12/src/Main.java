import javax.swing.*;
import java.awt.*;

/**
 * Main.java  — Application entry point.
 * Sets system look-and-feel, configures global font/UI defaults,
 * then launches the LoginForm on the Swing EDT.
 */
public class Main {
    public static void main(String[] args) {
        // Use system L&F for native window decorations
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        // Global Swing defaults
        UIManager.put("OptionPane.messageFont", UITheme.F_BODY);
        UIManager.put("OptionPane.buttonFont",  UITheme.F_BOLD);
        UIManager.put("MenuItem.font",          UITheme.F_BODY);
        UIManager.put("Menu.font",              UITheme.F_BODY);
        UIManager.put("ToolTip.font",           UITheme.F_SMALL);
        UIManager.put("ComboBox.font",          UITheme.F_BODY);

        SwingUtilities.invokeLater(() -> {
            // Respect saved theme preference
            ThemeManager.get().getTheme(); // initialise singleton
            new LoginForm().setVisible(true);
        });
    }
}
