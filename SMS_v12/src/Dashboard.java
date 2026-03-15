import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Dashboard.java  — Main window, role-aware.
 *
 * ADMIN  → sees all 5 nav items (Home, Add, View, Stats, Manage Users)
 *          + full menu bar (File, Students, Statistics, Users, Help)
 *
 * STUDENT → sees only Home and Statistics
 *           nav items Add / View / Manage Users are hidden
 *           "Manage Users" menu is absent
 *           A locked banner is shown on restricted pages
 */
public class Dashboard extends JFrame {

    // ── State ─────────────────────────────────────────────────────────────────
    private final User             currentUser;
    private final StudentManager   mgr;
    private final boolean          isAdmin;

    private CardLayout             cardLayout;
    private FadingPanel            cards;
    
    // Custom panel for fade transitions
    private static class FadingPanel extends JPanel {
        private float alpha = 1.0f;
        public FadingPanel(LayoutManager layout) { super(layout); }
        public void setAlpha(float a) { this.alpha = a; repaint(); }
        @Override public void paint(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            super.paint(g2);
            g2.dispose();
        }
    }
    private AddStudentPanel        addPanel;
    private ViewStudentsPanel      viewPanel;
    private HomeDashboard          homePanel;
    private ManageUsersPanel       usersPanel;
    private RegisterUserPanel      registerPanel;
    private int                    activeNav = 0;
    private JButton[]              navBtns;

    // Card names
    static final String HOME  = "HOME";
    static final String ADD   = "ADD";
    static final String VIEW  = "VIEW";
    static final String STAT  = "STAT";
    static final String USERS = "USERS";
    static final String REG   = "REG";

    // Nav items:  {label, icon, minRole}   minRole: "all" or "admin"
    private static final String[][] NAV = {
        {"Dashboard",    "D", "all"  },
        {"Add Student",  "+", "admin"},
        {"View Students","=", "admin"},
        {"Statistics",   "~", "admin"},
        {"Manage Users", "U", "admin"},
    };

    // ── Constructor ───────────────────────────────────────────────────────────
    public Dashboard(User currentUser) {
        this.currentUser = currentUser;
        this.isAdmin     = currentUser.isAdmin();
        this.mgr         = new StudentManager();

        setTitle("Student Management System v3.1 — EST Sidi Bennour");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1220, 760);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);

        ThemeManager.get().addListener(this::onThemeChange);
        build();
    }

    // ── Build ─────────────────────────────────────────────────────────────────
    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.bg());
        setContentPane(root);

        setJMenuBar(buildMenuBar());
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildTopBar(),  BorderLayout.NORTH);
        root.add(buildCards(),   BorderLayout.CENTER);
    }

    // ── Menu bar ──────────────────────────────────────────────────────────────
    private JMenuBar buildMenuBar() {
        JMenuBar mb = new JMenuBar();
        mb.setBackground(UITheme.SIDEBAR_BG); mb.setBorder(null);

        JMenu fileMenu = mkMenu("File",
                mkItem("Save Data", e -> saveData()), null,
                mkItem("Settings",  e -> openSettings()),
                null,
                mkItem("Logout",    e -> doLogout()),
                mkItem("Exit",      e -> System.exit(0)));
        mb.add(fileMenu);

        if (isAdmin) {
            mb.add(mkMenu("Students",
                    mkItem("Add Student",   e -> nav(ADD, 1)),
                    mkItem("View Students", e -> nav(VIEW, 2))));
        } else {
            mb.add(mkMenu("Students",
                    mkItem("View Students", e -> nav(VIEW, 2))));
        }

        mb.add(mkMenu("Statistics",
                mkItem("Statistics", e -> nav(STAT, 3))));

        if (isAdmin) {
            mb.add(mkMenu("Users",
                    mkItem("Manage Users",    e -> nav(USERS,4)),
                    mkItem("Create New User", e -> nav(REG,  5))));
        }

        mb.add(mkMenu("Help",
                mkItem("About",              e -> about()),
                mkItem("Data File Location", e -> dataInfo())));
        return mb;
    }

    private JMenu mkMenu(String t, JMenuItem... items) {
        JMenu m = new JMenu(t);
        m.setFont(UITheme.F_BODY); m.setForeground(Color.WHITE); m.setOpaque(false);
        for (JMenuItem i : items) { if (i==null) m.addSeparator(); else m.add(i); }
        return m;
    }
    private JMenuItem mkItem(String t, ActionListener al) {
        JMenuItem i = new JMenuItem(t); i.setFont(UITheme.F_BODY); i.addActionListener(al); return i;
    }

    // ── Top bar ───────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        ThemeManager tm = ThemeManager.get();
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(tm.topBar());
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0,0,1,0,tm.border()),
                new EmptyBorder(0,26,0,26)));
        bar.setPreferredSize(new Dimension(0,58));

        JLabel title = new JLabel("Student Management System");
        title.setFont(new Font("Segoe UI",Font.BOLD,16));
        title.setForeground(tm.textPri());
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT,14,0));
        right.setBackground(tm.topBar());
        right.setBorder(new EmptyBorder(13,0,13,0));

        // Clock
        JLabel clock = new JLabel();
        clock.setFont(UITheme.F_SMALL); clock.setForeground(tm.textSec());
        new javax.swing.Timer(1000, e ->
            clock.setText(new SimpleDateFormat("EEE dd MMM yyyy  HH:mm:ss").format(new Date()))
        ) {{ setInitialDelay(0); start(); }};

        // Role badge
        boolean admin = currentUser.isAdmin();
        JPanel roleBadge = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));
        roleBadge.setBackground(tm.topBar());
        JLabel dot = new JLabel("\u25cf");
        dot.setFont(new Font("Segoe UI",Font.PLAIN,9));
        dot.setForeground(admin ? UITheme.DANGER : UITheme.ACCENT);
        JLabel userLbl = new JLabel(currentUser.getUsername());
        userLbl.setFont(UITheme.F_BOLD); userLbl.setForeground(tm.textPri());
        JLabel roleLbl = new JLabel("[" + currentUser.getRoleLabel() + "]");
        roleLbl.setFont(UITheme.F_SMALL);
        roleLbl.setForeground(admin ? UITheme.DANGER : UITheme.ACCENT);
        roleBadge.add(dot); roleBadge.add(userLbl); roleBadge.add(roleLbl);

        // Theme toggle
        JButton themeBtn = UITheme.outlineBtn(
                ThemeManager.get().isDark() ? "Light Mode" : "Dark Mode", UITheme.PRIMARY);
        themeBtn.addActionListener(e -> {
            ThemeManager.get().toggle();
            themeBtn.setText(ThemeManager.get().isDark() ? "Light Mode" : "Dark Mode");
        });

        JButton logoutBtn = UITheme.outlineBtn("Logout", UITheme.DANGER);
        logoutBtn.addActionListener(e -> doLogout());

        right.add(clock); right.add(roleBadge); right.add(themeBtn); right.add(logoutBtn);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel();
        sb.setBackground(UITheme.SIDEBAR_BG);
        sb.setPreferredSize(new Dimension(232,0));
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));

        sb.add(buildLogoBlock());
        sb.add(sbDivider());
        sb.add(Box.createVerticalStrut(14));

        JLabel ml = new JLabel("  MENU");
        ml.setFont(new Font("Segoe UI",Font.BOLD,10));
        ml.setForeground(new Color(71,85,105));
        ml.setAlignmentX(Component.LEFT_ALIGNMENT);
        ml.setMaximumSize(new Dimension(232,18));
        sb.add(ml);
        sb.add(Box.createVerticalStrut(6));

        // Build only the nav items this role can see
        int visibleCount = 0;
        for (String[] nav : NAV) {
            if ("admin".equals(nav[2]) && !isAdmin) continue;
            visibleCount++;
        }
        navBtns = new JButton[visibleCount];
        int btnIdx = 0;
        for (int i = 0; i < NAV.length; i++) {
            if ("admin".equals(NAV[i][2]) && !isAdmin) continue;
            final int navIdx = i;
            navBtns[btnIdx] = buildNavBtn(NAV[i][1], NAV[i][0], i==4);
            navBtns[btnIdx].addActionListener(e -> handleNav(navIdx));
            sb.add(navBtns[btnIdx]);
            sb.add(Box.createVerticalStrut(2));
            btnIdx++;
        }
        markActive(0);

        sb.add(Box.createVerticalGlue());
        sb.add(sbDivider());

        // Role indicator at bottom
        JPanel roleBar = new JPanel(new FlowLayout(FlowLayout.CENTER,6,8));
        roleBar.setBackground(UITheme.SIDEBAR_BG);
        roleBar.setMaximumSize(new Dimension(232,38));
        JLabel roleInd = new JLabel(
                isAdmin ? "ADMIN MODE" : "STUDENT VIEW",
                SwingConstants.CENTER);
        roleInd.setFont(new Font("Segoe UI",Font.BOLD,10));
        roleInd.setForeground(isAdmin ? UITheme.DANGER : UITheme.ACCENT);
        JPanel rolePill = new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color c=isAdmin?UITheme.DANGER:UITheme.ACCENT;
                g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),22));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),getHeight(),getHeight());
                g2.dispose(); super.paintComponent(g);
            }
        };
        rolePill.setOpaque(false); rolePill.setBorder(new EmptyBorder(3,12,3,12));
        rolePill.add(roleInd,BorderLayout.CENTER);
        roleBar.add(rolePill);
        sb.add(roleBar);

        // Version footer
        JPanel fp = new JPanel(new FlowLayout(FlowLayout.CENTER,0,6));
        fp.setBackground(UITheme.SIDEBAR_BG);
        fp.setMaximumSize(new Dimension(232,30));
        JLabel ver = new JLabel("v3.1  —  EST Sidi Bennour");
        ver.setFont(new Font("Segoe UI",Font.PLAIN,10));
        ver.setForeground(new Color(71,85,105));
        fp.add(ver); sb.add(fp);

        return sb;
    }

    private JPanel buildLogoBlock() {
        JPanel blk = new JPanel(new GridBagLayout());
        blk.setBackground(UITheme.SIDEBAR_BG);
        blk.setMaximumSize(new Dimension(232,100));
        blk.setPreferredSize(new Dimension(232,100));
        blk.setBorder(new EmptyBorder(16,12,10,12));
        ImageIcon ic = LogoLoader.getLogoIcon(72,72);
        JLabel lbl = ic != null ? new JLabel(ic,SwingConstants.CENTER)
                                : new JLabel("EST",SwingConstants.CENTER);
        if (ic==null) { lbl.setFont(new Font("Segoe UI",Font.BOLD,26)); lbl.setForeground(Color.WHITE); }
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        blk.add(lbl); return blk;
    }

    private JButton buildNavBtn(String icon, String label, boolean isManageUsers) {
        JButton b = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                if (getBackground().equals(UITheme.SIDEBAR_ACTIVE)) {
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(37,99,235,35));
                    g2.fillRoundRect(6,1,getWidth()-12,getHeight()-2,8,8);
                    g2.setColor(UITheme.PRIMARY);
                    g2.fillRoundRect(2,6,4,getHeight()-12,3,3);
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        JPanel content = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        content.setOpaque(false);
        JLabel iconLbl = new JLabel(icon,SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI",Font.BOLD,13));
        iconLbl.setForeground(isManageUsers ? new Color(239,68,68) : new Color(148,163,184));
        iconLbl.setPreferredSize(new Dimension(26,26));
        iconLbl.setOpaque(true);
        iconLbl.setBackground(new Color(30,41,59));
        JLabel textLbl = new JLabel(label);
        textLbl.setFont(new Font("Segoe UI",Font.PLAIN,13));
        textLbl.setForeground(isManageUsers ? new Color(239,68,68) : new Color(148,163,184));
        content.add(iconLbl); content.add(textLbl);
        b.setLayout(new BorderLayout()); b.add(content);
        b.setBackground(UITheme.SIDEBAR_BG);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setContentAreaFilled(false); b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9,16,9,16));
        b.setMaximumSize(new Dimension(232,44));
        b.setPreferredSize(new Dimension(232,44));
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){if(!b.getBackground().equals(UITheme.SIDEBAR_ACTIVE)){b.setBackground(new Color(30,41,59));b.repaint();}}
            public void mouseExited (MouseEvent e){if(!b.getBackground().equals(UITheme.SIDEBAR_ACTIVE)){b.setBackground(UITheme.SIDEBAR_BG);b.repaint();}}
        });
        return b;
    }

    private void markActive(int navGlobalIdx) {
        activeNav = navGlobalIdx;
        // Map global NAV index to button array index
        int btnIdx = 0;
        for (int i=0; i<NAV.length; i++) {
            if ("admin".equals(NAV[i][2]) && !isAdmin) continue;
            boolean active = (i == navGlobalIdx);
            if (btnIdx < navBtns.length) {
                navBtns[btnIdx].setBackground(active ? UITheme.SIDEBAR_ACTIVE : UITheme.SIDEBAR_BG);
                for (Component c : ((JPanel)navBtns[btnIdx].getComponent(0)).getComponents()) {
                    if (c instanceof JLabel) {
                        boolean isManageUsers = (i==4);
                        ((JLabel)c).setForeground(active ? Color.WHITE
                                : isManageUsers ? new Color(239,68,68)
                                : new Color(148,163,184));
                    }
                }
                navBtns[btnIdx].repaint();
            }
            btnIdx++;
        }
    }

    private void handleNav(int navIdx) {
        switch (navIdx) {
            case 0: nav(HOME, 0); break;
            case 1: if (isAdmin) nav(ADD, 1); break;
            case 2: nav(VIEW, 2); if(viewPanel!=null) viewPanel.refresh(); break;
            case 3: nav(STAT, 3); break;
            case 4: if (isAdmin) nav(USERS,4); break;
        }
    }

    private JPanel sbDivider() {
        JPanel r=new JPanel(); r.setBackground(new Color(30,41,59));
        r.setMaximumSize(new Dimension(232,1)); r.setPreferredSize(new Dimension(232,1)); return r;
    }

    private JPanel buildCards() {
        cardLayout = new CardLayout();
        cards = new FadingPanel(cardLayout);
        cards.setBackground(UITheme.bg());

        homePanel = new HomeDashboard(mgr, this);
        cards.add(homePanel, HOME);

        if (isAdmin) {
            addPanel = new AddStudentPanel(mgr, () -> {
                if (viewPanel!=null) viewPanel.refresh();
                if (homePanel!=null) homePanel.refresh();
                nav(VIEW, 2);
            });
            cards.add(addPanel, ADD);
        } else {
            cards.add(lockedCard("Adding students requires Admin privileges."), ADD);
        }

        viewPanel = new ViewStudentsPanel(mgr, ()-> { if(isAdmin&&addPanel!=null) nav(ADD,1); });
        if (addPanel!=null) viewPanel.setAddPanel(addPanel);
        viewPanel.setReadOnly(!isAdmin);
        cards.add(viewPanel, VIEW);

        cards.add(new StatisticsPanel(mgr), STAT);

        if (isAdmin) {
            usersPanel   = new ManageUsersPanel(currentUser, () -> nav(REG, 5));
            registerPanel= new RegisterUserPanel(UserManager.get(), () -> {
                if (usersPanel!=null) nav(USERS,4);
            });
            cards.add(usersPanel,    USERS);
            cards.add(registerPanel, REG);
        }

        return cards;
    }

    /** A card shown to students when they try to access a restricted page. */
    private JPanel lockedCard(String message) {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(tm.bg());
        JPanel inner = new JPanel(new BorderLayout(0,16));
        inner.setBackground(tm.card());
        inner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.WARNING,2,true),
                new EmptyBorder(40,50,40,50)));

        JLabel icon = new JLabel("locked", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI",Font.BOLD,36));
        icon.setForeground(UITheme.WARNING);

        JLabel msg = new JLabel(message, SwingConstants.CENTER);
        msg.setFont(UITheme.F_HEAD); msg.setForeground(tm.textPri());

        JLabel hint = new JLabel("Contact your administrator to request access.", SwingConstants.CENTER);
        hint.setFont(UITheme.F_BODY); hint.setForeground(tm.textSec());

        inner.add(icon, BorderLayout.NORTH);
        inner.add(msg,  BorderLayout.CENTER);
        inner.add(hint, BorderLayout.SOUTH);
        p.add(inner);
        return p;
    }

    // ── Navigate ──────────────────────────────────────────────────────────────
    void nav(String card, int navIdx) {
        markActive(navIdx);
        // Subtle fade transition effect
        cards.setAlpha(0.4f);
        cardLayout.show(cards, card);
        Timer timer = new Timer(15, null);
        timer.addActionListener(new ActionListener() {
            float alpha = 0.4f;
            @Override public void actionPerformed(ActionEvent e) {
                alpha += 0.08f;
                if (alpha >= 1.0f) {
                    alpha = 1.0f;
                    cards.setAlpha(1.0f);
                    timer.stop();
                } else {
                    cards.setAlpha(alpha);
                }
            }
        });
        timer.start();
    }

    StudentManager getMgr()   { return mgr; }
    User getCurrentUser()     { return currentUser; }

    // ── Dialogs ───────────────────────────────────────────────────────────────
    private void about() {
        JOptionPane.showMessageDialog(this,
                "Student Management System v3.1\n\n"
                + "Ecole Superieure de Technologie — Sidi Bennour\n\n"
                + "Features:\n"
                + "  \u2022  Multi-user accounts with roles\n"
                + "  \u2022  JSON student data persistence\n"
                + "  \u2022  CSV user accounts persistence\n"
                + "  \u2022  4 custom Java2D charts\n"
                + "  \u2022  PDF report export\n"
                + "  \u2022  Dark / light mode\n"
                + "  \u2022  Activity log\n\n"
                + "Logged in as: " + currentUser.getUsername()
                + " [" + currentUser.getRoleLabel() + "]",
                "About", JOptionPane.INFORMATION_MESSAGE);
    }

    private void dataInfo() {
        JOptionPane.showMessageDialog(this,
                "Student data : " + CsvStore.getFilePath()
                + "\nUser accounts: " + UserManager.getFilePath(),
                "Data Files", JOptionPane.INFORMATION_MESSAGE);
    }

    private void saveData() {
        try {
            mgr.save();
            UserManager.get().save();
            UITheme.toast(this,"Data saved successfully!", UITheme.ACCENT, 2500);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Save failed: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openSettings() {
        new SettingsDialog(this, this::onThemeChange).setVisible(true);
    }

    // ── Theme change ──────────────────────────────────────────────────────────
    private void onThemeChange() {
        getContentPane().setBackground(UITheme.bg());
        if (cards!=null) cards.setBackground(UITheme.bg());
        SwingUtilities.updateComponentTreeUI(this);
        repaint(); revalidate();
    }

    // ── Logout ────────────────────────────────────────────────────────────────
    private void doLogout() {
        int ok = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?","Logout",JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            ActivityLog.get().log(ActivityLog.Type.LOGIN,
                    "Logout: " + currentUser.getUsername());
            dispose();
            SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
        }
    }
}
