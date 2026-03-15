import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;

/**
 * StudentDashboardPanel.java — Dedicated personal interface for students
 * Features role-based navigation with a modern sidebar layout.
 */
public class StudentDashboardPanel extends JFrame {

    private final Student        student;

    private CardLayout           cardLayout;
    private JPanel               cards;
    
    private int                  activeNav = 0;
    private JButton[]            navBtns;

    private static final String HOME  = "HOME";
    private static final String PROF  = "PROF";

    private static final String[][] NAV = {
        {"My Dashboard",  "D"},
        {"My Profile",    "U"}
    };

    public StudentDashboardPanel(Student student, StudentManager mgr) {
        this.student = student;

        setTitle("Student Dashboard — " + student.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1220, 760);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);

        ThemeManager.get().addListener(this::rebuild);
        build();
    }

    private void rebuild() {
        getContentPane().removeAll();
        build();
        revalidate();
        repaint();
    }

    private void build() {
        ThemeManager tm = ThemeManager.get();
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(tm.bg());
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildCards(), BorderLayout.CENTER);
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

        navBtns = new JButton[NAV.length];
        for (int i = 0; i < NAV.length; i++) {
            final int navIdx = i;
            navBtns[i] = buildNavBtn(NAV[i][1], NAV[i][0]);
            navBtns[i].addActionListener(e -> handleNav(navIdx));
            sb.add(navBtns[i]);
            sb.add(Box.createVerticalStrut(2));
        }
        markActive(0);

        sb.add(Box.createVerticalGlue());
        sb.add(sbDivider());

        JPanel roleBar = new JPanel(new FlowLayout(FlowLayout.CENTER,6,8));
        roleBar.setBackground(UITheme.SIDEBAR_BG);
        roleBar.setMaximumSize(new Dimension(232,38));
        JLabel roleInd = new JLabel("STUDENT PORTAL", SwingConstants.CENTER);
        roleInd.setFont(new Font("Segoe UI",Font.BOLD,10));
        roleInd.setForeground(UITheme.ACCENT);
        JPanel rolePill = new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color c=UITheme.ACCENT;
                g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),22));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),getHeight(),getHeight());
                g2.dispose(); super.paintComponent(g);
            }
        };
        rolePill.setOpaque(false); rolePill.setBorder(new EmptyBorder(3,12,3,12));
        rolePill.add(roleInd,BorderLayout.CENTER);
        roleBar.add(rolePill);
        sb.add(roleBar);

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

    private JButton buildNavBtn(String icon, String label) {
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
        iconLbl.setForeground(new Color(148,163,184));
        iconLbl.setPreferredSize(new Dimension(26,26));
        iconLbl.setOpaque(true);
        iconLbl.setBackground(new Color(30,41,59));
        JLabel textLbl = new JLabel(label);
        textLbl.setFont(new Font("Segoe UI",Font.PLAIN,13));
        textLbl.setForeground(new Color(148,163,184));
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

    private void markActive(int idx) {
        activeNav = idx;
        for (int i=0; i<NAV.length; i++) {
            boolean active = (i == idx);
            navBtns[i].setBackground(active ? UITheme.SIDEBAR_ACTIVE : UITheme.SIDEBAR_BG);
            for (Component c : ((JPanel)navBtns[i].getComponent(0)).getComponents()) {
                if (c instanceof JLabel) ((JLabel)c).setForeground(active ? Color.WHITE : new Color(148,163,184));
            }
            navBtns[i].repaint();
        }
    }

    private void handleNav(int navIdx) {
        markActive(navIdx);
        switch (navIdx) {
            case 0: cardLayout.show(cards, HOME); break;
            case 1: cardLayout.show(cards, PROF); break;
        }
    }

    private JPanel sbDivider() {
        JPanel r=new JPanel(); r.setBackground(new Color(30,41,59));
        r.setMaximumSize(new Dimension(232,1)); r.setPreferredSize(new Dimension(232,1)); return r;
    }

    // ── Top Bar ───────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        ThemeManager tm = ThemeManager.get();
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(tm.topBar());
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0,0,1,0,tm.border()),
                new EmptyBorder(0,26,0,26)));
        bar.setPreferredSize(new Dimension(0,58));

        JLabel title = new JLabel("Student Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(tm.textPri());
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setBackground(tm.topBar());
        right.setBorder(new EmptyBorder(13,0,13,0));

        JLabel clock = new JLabel();
        clock.setFont(UITheme.F_SMALL); clock.setForeground(tm.textSec());
        new javax.swing.Timer(1000, e ->
            clock.setText(new SimpleDateFormat("EEE dd MMM yyyy  HH:mm:ss").format(new Date()))
        ) {{ setInitialDelay(0); start(); }};

        JPanel roleBadge = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));
        roleBadge.setBackground(tm.topBar());
        JLabel dot = new JLabel("●");
        dot.setFont(new Font("Segoe UI",Font.PLAIN,9));
        dot.setForeground(UITheme.ACCENT);
        JLabel userLbl = new JLabel(student.getUsername());
        userLbl.setFont(UITheme.F_BOLD); userLbl.setForeground(tm.textPri());
        JLabel roleLbl = new JLabel("[Student]");
        roleLbl.setFont(UITheme.F_SMALL); roleLbl.setForeground(UITheme.ACCENT);
        roleBadge.add(dot); roleBadge.add(userLbl); roleBadge.add(roleLbl);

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

    // ── Cards ─────────────────────────────────────────────────────────────────
    private JPanel buildCards() {
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.setBackground(UITheme.bg());

        cards.add(buildHomeCard(), HOME);
        cards.add(buildProfileCard(), PROF);

        return cards;
    }

    private JPanel buildHomeCard() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(tm.bg());

        // Header Section
        JPanel hdr = new JPanel(new GridLayout(2, 1, 0, 8));
        hdr.setBackground(tm.bg());
        hdr.setBorder(new EmptyBorder(45, 40, 25, 40));
        JLabel title = new JLabel("Hello, " + student.getFirstName() + "!");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32)); title.setForeground(tm.textPri());
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub = new JLabel("Welcome back to your academic portal.");
        sub.setFont(UITheme.F_BODY); sub.setForeground(tm.textSec());
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        hdr.add(title); hdr.add(sub);
        p.add(hdr, BorderLayout.NORTH);

        // Center Content (Profile Card + Stats)
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(tm.bg());
        content.setBorder(new EmptyBorder(0, 40, 40, 40));

        content.add(Box.createVerticalStrut(20));

        // 2. Stats Grid
        JPanel statsGrid = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        statsGrid.setBackground(tm.bg());
        statsGrid.add(UITheme.statCard("U", "My Department", student.getDepartment().isEmpty() ? "N/A" : student.getDepartment(), UITheme.PRIMARY));
        statsGrid.add(UITheme.statCard("A", "Current Grade", student.getGrade(), UITheme.ACCENT));
        statsGrid.add(UITheme.statCard("G", "Cumulative GPA", String.format("%.2f", student.getGpa()), UITheme.WARNING));
        content.add(statsGrid);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setBackground(tm.bg());
        scroll.getViewport().setBackground(tm.bg());
        p.add(scroll, BorderLayout.CENTER);

        return p;
    }

    private JPanel miniInfo(String label, String value) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel l = new JLabel(label.toUpperCase());
        l.setFont(UITheme.F_SMALL_B); l.setForeground(ThemeManager.get().textSec());
        JLabel v = new JLabel(value);
        v.setFont(UITheme.F_HEAD); v.setForeground(ThemeManager.get().textPri());
        p.add(l, BorderLayout.NORTH); p.add(v, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildProfileCard() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(tm.bg());

        JPanel card = new JPanel(new BorderLayout(0, 32)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.get().card());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                // Subtle shadow
                g2.setColor(new Color(0, 0, 0, 15));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 24, 24);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(45, 55, 45, 55));
        card.setPreferredSize(new Dimension(860, 520));

        // Header Avatar
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        
        JPanel avCircle = new JPanel(new GridBagLayout()){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.PRIMARY);
                g2.fillOval(0,0,getWidth(),getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI",Font.BOLD,24));
                String init=student.getFirstName().substring(0,1).toUpperCase();
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(init,(getWidth()-fm.stringWidth(init))/2,getHeight()/2+fm.getAscent()/2-2);
                g2.dispose();
            }
        };
        avCircle.setPreferredSize(new Dimension(64,64)); avCircle.setOpaque(false);
        avCircle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel title = new JLabel("Academic Profile Information");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22)); title.setForeground(tm.textPri());
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        top.add(avCircle); top.add(Box.createVerticalStrut(12)); top.add(title);
        card.add(top, BorderLayout.NORTH);

        // Two Column Info
        JPanel columns = new JPanel(new GridLayout(1, 2, 70, 0));
        columns.setOpaque(false);

        JPanel leftCol = new JPanel();
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));
        leftCol.setOpaque(false);
        leftCol.add(infoRow("Student ID", student.getId())); leftCol.add(Box.createVerticalStrut(24));
        leftCol.add(infoRow("Full Name", student.getFullName())); leftCol.add(Box.createVerticalStrut(24));
        leftCol.add(infoRow("Email Address", student.getEmail()));

        JPanel rightCol = new JPanel();
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.setOpaque(false);
        rightCol.add(infoRow("Age", student.getAge() + " years old")); rightCol.add(Box.createVerticalStrut(24));
        rightCol.add(infoRow("Department", student.getDepartment().isEmpty() ? "Not Assigned" : student.getDepartment())); rightCol.add(Box.createVerticalStrut(24));
        rightCol.add(infoRow("Username", student.getUsername()));

        columns.add(leftCol);
        columns.add(rightCol);
        
        // Footer stats
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 0));
        footer.setOpaque(false);
        footer.setBorder(new MatteBorder(1,0,0,0, tm.border()));
        footer.add(Box.createVerticalStrut(40));
        
        JPanel gradeBox = infoRow("Current Grade", student.getGrade());
        JPanel gpaBox = infoRow("Cumulative GPA", String.format("%.2f", student.getGpa()));
        
        JPanel bottomRow = new JPanel(new GridLayout(1,2,70,0));
        bottomRow.setOpaque(false);
        bottomRow.add(gradeBox); bottomRow.add(gpaBox);
        
        JPanel centerContainer = new JPanel(new BorderLayout(0, 30));
        centerContainer.setOpaque(false);
        centerContainer.add(columns, BorderLayout.CENTER);
        centerContainer.add(bottomRow, BorderLayout.SOUTH);
        
        card.add(centerContainer, BorderLayout.CENTER);

        p.add(card);
        return p;
    }

    private JPanel infoRow(String label, String value) {
        JPanel r = new JPanel(new BorderLayout(0, 5));
        r.setOpaque(false);
        JLabel l = new JLabel(label.toUpperCase());
        l.setFont(UITheme.F_SMALL_B); l.setForeground(ThemeManager.get().textSec());
        JLabel v = new JLabel(value);
        v.setFont(UITheme.F_HEAD); v.setForeground(ThemeManager.get().textPri());
        r.add(l, BorderLayout.NORTH); r.add(v, BorderLayout.CENTER);
        return r;
    }



    private void doLogout() {
        int ok = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?","Logout",JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            ActivityLog.get().log(ActivityLog.Type.LOGIN, "Logout: " + student.getUsername() + " [Student]");
            dispose();
            SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
        }
    }
}

