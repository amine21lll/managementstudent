import javax.swing.*;
/**
 * StatisticsWindow.java — Modal dialog wrapping StatisticsPanel.
 */
public class StatisticsWindow extends JDialog {
    public StatisticsWindow(JFrame parent, StudentManager mgr) {
        super(parent,"Statistics — EST Sidi Bennour",true);
        setSize(860,700); setLocationRelativeTo(parent);
        setContentPane(new StatisticsPanel(mgr));
    }
}
