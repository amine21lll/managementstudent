import java.awt.*;
import java.awt.event.*;
import java.util.prefs.Preferences;
import javax.swing.*;
import javax.swing.border.*;

/**
 * SettingsDialog.java  — Application settings panel.
 *
 * Sections:
 *   1. Appearance   — theme, accent colour
 *   2. Data         — auto-save, data file location
 *   3. About        — version, credits
 */
public class SettingsDialog extends JDialog {

    private final Preferences prefs = Preferences.userNodeForPackage(SettingsDialog.class);
    private final Runnable    onApply;

    public SettingsDialog(Frame parent, Runnable onApply) {
        super(parent,"Settings",true);
        this.onApply = onApply;
        setSize(580,480);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        build();
    }

    private void build() {
        ThemeManager tm = ThemeManager.get();
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(tm.bg());
        setContentPane(root);

        // Left nav tabs
        JPanel left = new JPanel();
        left.setBackground(new Color(15,23,42));
        left.setLayout(new BoxLayout(left,BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(170,0));
        left.setBorder(new EmptyBorder(20,0,20,0));

        JLabel nav1 = navLabel("Appearance");
        JLabel nav2 = navLabel("Data");
        JLabel nav3 = navLabel("About");
        left.add(nav1); left.add(Box.createVerticalStrut(2));
        left.add(nav2); left.add(Box.createVerticalStrut(2));
        left.add(nav3);
        root.add(left, BorderLayout.WEST);

        // Right content — CardLayout
        CardLayout cl = new CardLayout();
        JPanel cards = new JPanel(cl);
        cards.setBackground(tm.bg());
        cards.add(buildAppearancePanel(), "APP");
        cards.add(buildDataPanel(),       "DATA");
        cards.add(buildAboutPanel(),       "ABOUT");
        root.add(cards, BorderLayout.CENTER);

        // Nav click handling
        JLabel[] navItems = {nav1,nav2,nav3};
        String[] cardNames = {"APP","DATA","ABOUT"};
        for (int i=0;i<navItems.length;i++){
            final int idx=i;
            navItems[i].addMouseListener(new MouseAdapter(){
                public void mouseClicked(MouseEvent e){
                    for(JLabel n:navItems) n.setBackground(new Color(15,23,42));
                    navItems[idx].setBackground(new Color(30,41,59));
                    cl.show(cards,cardNames[idx]);
                }
            });
        }
        nav1.setBackground(new Color(30,41,59)); // default selected

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT,12,10));
        footer.setBackground(tm.bg());
        footer.setBorder(new MatteBorder(1,0,0,0,tm.border()));
        JButton closeBtn = UITheme.btn("Close",UITheme.PRIMARY,UITheme.PRIMARY_DARK);
        closeBtn.addActionListener(e->dispose());
        footer.add(closeBtn);
        root.add(footer, BorderLayout.SOUTH);
    }

    private JLabel navLabel(String text) {
        JLabel l = new JLabel("  "+text, SwingConstants.LEFT);
        l.setFont(UITheme.F_BODY); l.setForeground(new Color(148,163,184));
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.setOpaque(true); l.setBackground(new Color(15,23,42));
        l.setBorder(new EmptyBorder(12,20,12,20));
        l.setMaximumSize(new Dimension(170,42));
        l.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){if(!l.getBackground().equals(new Color(30,41,59)))l.setForeground(Color.WHITE);}
            public void mouseExited (MouseEvent e){if(!l.getBackground().equals(new Color(30,41,59)))l.setForeground(new Color(148,163,184));}
        });
        return l;
    }

    // ── Appearance panel ──────────────────────────────────────────────────────
    private JPanel buildAppearancePanel() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(tm.bg()); p.setBorder(new EmptyBorder(28,28,28,28));
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor=GridBagConstraints.WEST; gc.fill=GridBagConstraints.HORIZONTAL;
        gc.insets=new Insets(0,0,20,0); gc.gridwidth=GridBagConstraints.REMAINDER;

        JLabel t = new JLabel("Appearance"); t.setFont(UITheme.F_HEAD); t.setForeground(tm.textPri());
        p.add(t,gc);

        // Theme toggle
        JPanel themeRow = new JPanel(new FlowLayout(FlowLayout.LEFT,14,0));
        themeRow.setBackground(tm.bg());
        JLabel tl = new JLabel("Theme:"); tl.setFont(UITheme.F_BODY); tl.setForeground(tm.textSec());
        JRadioButton light = new JRadioButton("Light");
        JRadioButton dark  = new JRadioButton("Dark");
        light.setBackground(tm.bg()); dark.setBackground(tm.bg());
        light.setForeground(tm.textPri()); dark.setForeground(tm.textPri());
        light.setFont(UITheme.F_BODY); dark.setFont(UITheme.F_BODY);
        ButtonGroup bg = new ButtonGroup();
        bg.add(light); bg.add(dark);
        if(tm.isDark()) dark.setSelected(true); else light.setSelected(true);
        light.addActionListener(e->{ThemeManager.get().setTheme(ThemeManager.Theme.LIGHT);if(onApply!=null)onApply.run();});
        dark.addActionListener(e->{ThemeManager.get().setTheme(ThemeManager.Theme.DARK);if(onApply!=null)onApply.run();});
        themeRow.add(tl); themeRow.add(light); themeRow.add(dark);
        p.add(themeRow,gc);

        // Sidebar colour hint
        JLabel colHint = new JLabel("The sidebar always uses the dark palette for readability.");
        colHint.setFont(UITheme.F_SMALL); colHint.setForeground(tm.textSec());
        p.add(colHint,gc);

        p.add(Box.createGlue(),new GridBagConstraints());
        return p;
    }

    // ── Data panel ────────────────────────────────────────────────────────────
    private JPanel buildDataPanel() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(tm.bg()); p.setBorder(new EmptyBorder(28,28,28,28));
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor=GridBagConstraints.WEST; gc.fill=GridBagConstraints.HORIZONTAL;
        gc.insets=new Insets(0,0,18,0); gc.gridwidth=GridBagConstraints.REMAINDER;

        JLabel t=new JLabel("Data & Storage"); t.setFont(UITheme.F_HEAD); t.setForeground(tm.textPri());
        p.add(t,gc);

        JLabel pathLbl=new JLabel("Data file location:");
        pathLbl.setFont(UITheme.F_BODY); pathLbl.setForeground(tm.textSec());
        p.add(pathLbl,gc);

        JTextField pathFld = new JTextField(CsvStore.getFilePath());
        pathFld.setFont(UITheme.F_MONO); pathFld.setEditable(false);
        pathFld.setBackground(tm.inputBg()); pathFld.setForeground(tm.textPri());
        pathFld.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(tm.inputBorder(),1,true),
            new EmptyBorder(8,10,8,10)));
        p.add(pathFld,gc);

        JLabel formatLbl=new JLabel("Storage format: JSON (UTF-8, human-readable)");
        formatLbl.setFont(UITheme.F_SMALL); formatLbl.setForeground(tm.textSec());
        p.add(formatLbl,gc);

        JButton openFolder = UITheme.outlineBtn("Open Folder...", UITheme.PRIMARY);
        openFolder.addActionListener(e->{
            try{Desktop.getDesktop().open(new java.io.File(CsvStore.getFilePath()).getParentFile());}
            catch(Exception ex){JOptionPane.showMessageDialog(this,"Cannot open folder.","Error",JOptionPane.ERROR_MESSAGE);}
        });
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        btnRow.setBackground(tm.bg()); btnRow.add(openFolder);
        p.add(btnRow,gc);

        p.add(Box.createGlue(),new GridBagConstraints());
        return p;
    }

    // ── About panel ───────────────────────────────────────────────────────────
    private JPanel buildAboutPanel() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(tm.bg()); p.setBorder(new EmptyBorder(28,28,28,28));
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor=GridBagConstraints.WEST; gc.fill=GridBagConstraints.HORIZONTAL;
        gc.insets=new Insets(0,0,14,0); gc.gridwidth=GridBagConstraints.REMAINDER;

        addAboutLine(p,gc,"Application","Student Management System");
        addAboutLine(p,gc,"Version","2.0 — Build 11");
        addAboutLine(p,gc,"Institution","Ecole Superieure de Technologie, Sidi Bennour");
        addAboutLine(p,gc,"Technology","Java Swing (JDK 11+) — Zero external libraries");
        addAboutLine(p,gc,"Charts","Custom Java2D — BarChart, PieChart, LineChart");
        addAboutLine(p,gc,"PDF Export","Pure Java PDF writer with FlateDecode compression");
        addAboutLine(p,gc,"Persistence","JSON (hand-written parser + serialiser)");
        addAboutLine(p,gc,"Credentials","admin / admin123");

        p.add(Box.createGlue(),new GridBagConstraints());
        return p;
    }

    private void addAboutLine(JPanel p, GridBagConstraints gc, String label, String value){
        JPanel row = new JPanel(new BorderLayout(14,0));
        row.setBackground(ThemeManager.get().bg());
        JLabel l=new JLabel(label+":"); l.setFont(UITheme.F_SMALL_B); l.setForeground(ThemeManager.get().textSec()); l.setPreferredSize(new Dimension(130,0));
        JLabel v=new JLabel(value);     v.setFont(UITheme.F_BODY);    v.setForeground(ThemeManager.get().textPri());
        row.add(l,BorderLayout.WEST); row.add(v,BorderLayout.CENTER);
        p.add(row,gc);
    }
}
