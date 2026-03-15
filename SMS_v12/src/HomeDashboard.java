import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * HomeDashboard.java  — Home / Overview page.
 *
 * Sections:
 *   1. Summary stat cards (Total / A-Grade / GPA)
 *   2. Mini bar chart (grade distribution)
 *   3. Best student highlight + quick actions
 *   4. Recent activity feed
 */
public class HomeDashboard extends JPanel {

    private final StudentManager mgr;
    private final Dashboard      dash;

    public HomeDashboard(StudentManager mgr, Dashboard dash) {
        this.mgr = mgr; this.dash = dash;
        setLayout(new BorderLayout());
        ThemeManager.get().addListener(this::rebuild);
        build();
    }

    public void refresh() { rebuild(); }
    private void rebuild() { removeAll(); build(); revalidate(); repaint(); }

    private void build() {
        ThemeManager tm = ThemeManager.get();
        setBackground(tm.bg());

        // ── Page header ───────────────────────────────────────────────────────
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(tm.bg());
        hdr.setBorder(new EmptyBorder(38,36,22,36));
        hdr.add(UITheme.cardStrip("Dashboard", "Welcome back. Here is today's overview of student performance"), BorderLayout.WEST);
        add(hdr, BorderLayout.NORTH);

        // ── Scrollable content ────────────────────────────────────────────────
        JPanel content = new JPanel();
        content.setBackground(tm.bg());
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(0,36,36,36));

        // Row 1 — Stat cards
        content.add(buildStatRow());
        content.add(vsp(28));

        // Row 2 — Mini chart + best student
        content.add(buildMiddleRow());
        content.add(vsp(28));

        // Row 3 — Activity feed + quick actions
        content.add(buildBottomRow());

        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(null);
        sp.getViewport().setBackground(tm.bg());
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        add(sp, BorderLayout.CENTER);
    }

    // ── Row 1: stat cards ─────────────────────────────────────────────────────
    private JPanel buildStatRow() {
        ThemeManager tm = ThemeManager.get();
        JPanel row = new JPanel(new GridLayout(1,4,22,0));
        row.setBackground(tm.bg());
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE,135));
        row.add(UITheme.statCard("S","Total Students",    String.valueOf(mgr.getTotalStudents()),  UITheme.PRIMARY));
        row.add(UITheme.statCard("A","A-Grade Students",  String.valueOf(mgr.getAGradeCount()),    UITheme.ACCENT));
        row.add(UITheme.statCard("G","Average GPA",       String.format("%.2f",mgr.getAverageGpa()), UITheme.WARNING));
        row.add(UITheme.statCard("~","Avg Age",           String.format("%.1f",mgr.getAverageAge()), UITheme.VIOLET));
        return row;
    }

    // ── Row 2: mini chart + best student ─────────────────────────────────────
    private JPanel buildMiddleRow() {
        ThemeManager tm = ThemeManager.get();
        JPanel row = new JPanel(new GridLayout(1,2,22,0));
        row.setBackground(tm.bg());
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE,280));

        // Mini grade bar chart
        Map<String,Integer> dist = mgr.getGradeDistribution();
        String[] labels = dist.keySet().toArray(new String[0]);
        double[] vals   = new double[labels.length];
        Color[]  cols   = {UITheme.ACCENT,UITheme.PRIMARY,UITheme.WARNING,new Color(251,146,60),UITheme.DANGER};
        for(int i=0;i<labels.length;i++) vals[i]=dist.get(labels[i]);
        ChartPanel barCard = new ChartPanel("Grade Distribution Overview",
            new ChartPanel.BarChart(labels, vals, cols));
        row.add(barCard);

        // Best student card
        row.add(buildBestStudentCard());
        return row;
    }

    private JPanel buildBestStudentCard() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = UITheme.createCard();
        p.setLayout(new BorderLayout(0,18));
        p.setBorder(new EmptyBorder(24,28,24,28));

        JLabel title = new JLabel("Top Performer");
        title.setFont(UITheme.F_HEAD); title.setForeground(tm.textPri());
        p.add(title, BorderLayout.NORTH);

        Student top = mgr.getTopStudent();
        if(top!=null){
            JPanel center = new JPanel(new BorderLayout(20,0));
            center.setBackground(tm.card());

            // Avatar circle with initial
            JPanel avatar = new JPanel(new GridBagLayout()){
                @Override protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    if(top.hasPhoto()){
                        Image sc=new ImageIcon(top.getPhotoData()).getImage().getScaledInstance(getWidth(),getHeight(),Image.SCALE_SMOOTH);
                        g2.setClip(new java.awt.geom.Ellipse2D.Double(0,0,getWidth(),getHeight()));
                        g2.drawImage(sc,0,0,null);
                    } else {
                        g2.setColor(UITheme.ACCENT);
                        g2.fillOval(0,0,getWidth(),getHeight());
                        g2.setColor(Color.WHITE);
                        g2.setFont(new Font("Segoe UI",Font.BOLD,24));
                        String init=top.getFirstName().substring(0,1).toUpperCase();
                        FontMetrics fm=g2.getFontMetrics();
                        g2.drawString(init,(getWidth()-fm.stringWidth(init))/2,getHeight()/2+fm.getAscent()/2-2);
                    }
                    g2.dispose();
                }
            };
            avatar.setPreferredSize(new Dimension(68,68)); avatar.setOpaque(false);

            JPanel info = new JPanel(new BorderLayout(0,6));
            info.setBackground(tm.card());
            JLabel tag = new JLabel("HIGHEST GPA STUDENT");
            tag.setFont(new Font("Segoe UI",Font.BOLD,10)); tag.setForeground(UITheme.ACCENT);
            JLabel name = new JLabel(top.getFullName());
            name.setFont(new Font("Segoe UI",Font.BOLD,18)); name.setForeground(tm.textPri());

            // Badges row
            JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
            badgeRow.setOpaque(false);
            
            JLabel gBadge = new JLabel("  Grade " + top.getGrade() + "  ");
            gBadge.setFont(new Font("Segoe UI",Font.BOLD,11)); gBadge.setForeground(UITheme.ACCENT);
            gBadge.setBackground(new Color(16,185,129,25)); gBadge.setOpaque(true);
            gBadge.setBorder(new LineBorder(new Color(16,185,129,50),1,true));
            
            JLabel gpaBadge = new JLabel("  " + String.format("%.2f",top.getGpa()) + " GPA  ");
            gpaBadge.setFont(new Font("Segoe UI",Font.BOLD,11)); gpaBadge.setForeground(UITheme.WARNING);
            gpaBadge.setBackground(new Color(245,158,11,25)); gpaBadge.setOpaque(true);
            gpaBadge.setBorder(new LineBorder(new Color(245,158,11,50),1,true));
            
            badgeRow.add(gBadge); badgeRow.add(gpaBadge);

            JLabel email = new JLabel(top.getEmail());
            email.setFont(UITheme.F_SMALL); email.setForeground(tm.textSec());

            JPanel details = new JPanel();
            details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
            details.setBackground(tm.card());
            details.add(tag); details.add(Box.createVerticalStrut(2));
            details.add(name); details.add(Box.createVerticalStrut(8));
            details.add(badgeRow);
            
            info.add(details, BorderLayout.CENTER);
            info.add(email, BorderLayout.SOUTH);

            center.add(avatar, BorderLayout.WEST);
            center.add(info,   BorderLayout.CENTER);
            p.add(center, BorderLayout.CENTER);

            JLabel footer = new JLabel("Student ID: " + top.getId() + "   •   Age: " + top.getAge() + " years");
            footer.setFont(UITheme.F_SMALL); footer.setForeground(tm.textMuted());
            p.add(footer, BorderLayout.SOUTH);
        } else {
            JLabel empty = new JLabel("No students yet.", SwingConstants.CENTER);
            empty.setFont(UITheme.F_BODY); empty.setForeground(tm.textSec());
            p.add(empty, BorderLayout.CENTER);
        }
        return p;
    }

    // ── Row 3: activity feed + quick actions ──────────────────────────────────
    private JPanel buildBottomRow() {
        ThemeManager tm = ThemeManager.get();
        JPanel row = new JPanel(new GridLayout(1,2,16,0));
        row.setBackground(tm.bg());
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE,280));
        row.add(buildActivityFeed());
        row.add(buildQuickActions());
        return row;
    }

    private JPanel buildActivityFeed() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new BorderLayout(0,12));
        p.setBackground(tm.card());
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(tm.border(),1,true),
            new EmptyBorder(20,22,20,22)));

        JLabel title = new JLabel("Recent Activity");
        title.setFont(UITheme.F_HEAD); title.setForeground(tm.textPri());
        p.add(title, BorderLayout.NORTH);

        JPanel feed = new JPanel();
        feed.setBackground(tm.card());
        feed.setLayout(new BoxLayout(feed,BoxLayout.Y_AXIS));

        java.util.List<ActivityLog.Entry> entries = ActivityLog.get().getRecent(8);
        if(entries.isEmpty()){
            JLabel empty=new JLabel("No activity yet.");
            empty.setFont(UITheme.F_BODY); empty.setForeground(tm.textSec());
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            feed.add(empty);
        } else {
            for(ActivityLog.Entry e : entries){
                feed.add(buildActivityRow(e));
                feed.add(Box.createVerticalStrut(6));
            }
        }
        JScrollPane sp = new JScrollPane(feed);
        sp.setBorder(null); sp.getViewport().setBackground(tm.card());
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildActivityRow(ActivityLog.Entry e) {
        ThemeManager tm = ThemeManager.get();
        JPanel row = new JPanel(new BorderLayout(10,0));
        row.setBackground(tm.card());
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE,30));

        // Icon bubble
        JLabel iconLbl = new JLabel(e.icon(), SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(e.color().getRed(),e.color().getGreen(),e.color().getBlue(),28));
                g2.fillOval(0,0,getWidth(),getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconLbl.setFont(new Font("Segoe UI",Font.BOLD,11));
        iconLbl.setForeground(e.color());
        iconLbl.setPreferredSize(new Dimension(24,24));

        JLabel msg = new JLabel(e.message);
        msg.setFont(UITheme.F_SMALL); msg.setForeground(tm.textPri());

        JLabel time = new JLabel(e.timeAgo());
        time.setFont(UITheme.F_SMALL); time.setForeground(tm.textMuted());
        time.setPreferredSize(new Dimension(62,20));
        time.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(iconLbl, BorderLayout.WEST);
        row.add(msg,     BorderLayout.CENTER);
        row.add(time,    BorderLayout.EAST);
        return row;
    }

    private JPanel buildQuickActions() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new BorderLayout(0,14));
        p.setBackground(tm.card());
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(tm.border(),1,true),
            new EmptyBorder(20,22,20,22)));

        JLabel title = new JLabel("Quick Actions");
        title.setFont(UITheme.F_HEAD); title.setForeground(tm.textPri());
        p.add(title, BorderLayout.NORTH);

        JPanel btns = new JPanel(new GridLayout(6,1,0,8));
        btns.setBackground(tm.card());

        boolean admin = dash.getCurrentUser().isAdmin();

        JButton b2 = UITheme.btn("= View Students",      UITheme.ACCENT,   UITheme.ACCENT_DARK);
        JButton b3 = UITheme.btn("~ Statistics & Charts",UITheme.WARNING,  UITheme.WARNING_DARK);
        b2.setPreferredSize(new Dimension(Integer.MAX_VALUE,40));
        b3.setPreferredSize(new Dimension(Integer.MAX_VALUE,40));
        b2.addActionListener(e->{ dash.nav(Dashboard.VIEW,2); });
        b3.addActionListener(e->dash.nav(Dashboard.STAT,3));
        btns.add(b2); btns.add(b3);

        if (admin) {
            JButton b1 = UITheme.btn("+ Add New Student",    UITheme.PRIMARY,  UITheme.PRIMARY_DARK);
            JButton b4 = UITheme.btn("Manage Users",         UITheme.VIOLET,   new Color(109,40,217));
            JButton b5 = UITheme.btn("Save Data Now",        new Color(71,85,105), new Color(51,65,85));
            b1.setPreferredSize(new Dimension(Integer.MAX_VALUE,40));
            b4.setPreferredSize(new Dimension(Integer.MAX_VALUE,40));
            b5.setPreferredSize(new Dimension(Integer.MAX_VALUE,40));
            b1.addActionListener(e->dash.nav(Dashboard.ADD,1));
            b4.addActionListener(e->dash.nav(Dashboard.USERS,4));
            b5.addActionListener(e->{
                try{mgr.save();UserManager.get().save();UITheme.toast(dash,"Data saved!",UITheme.ACCENT,2000);}
                catch(Exception ex){JOptionPane.showMessageDialog(dash,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
            });
            btns.add(b1); btns.add(b4); btns.add(b5);
        }
        p.add(btns, BorderLayout.CENTER);
        return p;
    }

    private Component vsp(int h){
        JPanel g=new JPanel(); g.setOpaque(false);
        g.setMaximumSize(new Dimension(Integer.MAX_VALUE,h));
        g.setPreferredSize(new Dimension(0,h)); return g;
    }
}
