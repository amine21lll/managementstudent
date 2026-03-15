import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * StudentProfileDialog.java
 * Full-screen modal profile card for a single student.
 *
 * Sections:
 *   LEFT  – Avatar (circular photo or initial), name, grade badge, actions
 *   RIGHT – Tabs: Details | Grade History | Notes
 */
public class StudentProfileDialog extends JDialog {

    private final Student        student;
    private final StudentManager mgr;
    private final Runnable       onUpdate;

    public StudentProfileDialog(Frame parent, Student s, StudentManager mgr, Runnable onUpdate) {
        super(parent, "Student Profile", true);
        this.student  = s;
        this.mgr      = mgr;
        this.onUpdate = onUpdate;
        setSize(820, 560);
        setMinimumSize(new Dimension(720, 480));
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        build();
    }

    private void build() {
        ThemeManager tm = ThemeManager.get();
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(tm.bg());
        setContentPane(root);

        root.add(buildLeft(),  BorderLayout.WEST);
        root.add(buildRight(), BorderLayout.CENTER);
        root.add(buildFooter(),BorderLayout.SOUTH);
    }

    // ── Left panel — avatar + summary ─────────────────────────────────────────
    private JPanel buildLeft() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel();
        p.setBackground(new Color(15,23,42));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(230, 0));
        p.setBorder(new EmptyBorder(36, 24, 30, 24));

        // Circular avatar
        JPanel avatar = buildAvatar(106);
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(avatar);
        p.add(Box.createVerticalStrut(18));

        // Name
        JLabel name = new JLabel(student.getFullName(), SwingConstants.CENTER);
        name.setFont(new Font("Segoe UI", Font.BOLD, 18));
        name.setForeground(Color.WHITE);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(name);
        p.add(Box.createVerticalStrut(6));

        // ID badge
        JLabel idLbl = new JLabel("ID: " + student.getId(), SwingConstants.CENTER);
        idLbl.setFont(UITheme.F_SMALL);
        idLbl.setForeground(new Color(148, 163, 184));
        idLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(idLbl);
        p.add(Box.createVerticalStrut(12));

        // Grade badge (coloured pill)
        JLabel gradeBadge = new JLabel("  " + student.getGrade() + "  ", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(gradeColor(student.getGrade()));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),getHeight(),getHeight());
                g2.dispose(); super.paintComponent(g);
            }
        };
        gradeBadge.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gradeBadge.setForeground(Color.WHITE);
        gradeBadge.setOpaque(false);
        gradeBadge.setAlignmentX(Component.CENTER_ALIGNMENT);
        gradeBadge.setBorder(new EmptyBorder(5,16,5,16));
        p.add(gradeBadge);
        p.add(Box.createVerticalStrut(20));

        // GPA display
        p.add(leftStat("GPA", String.format("%.1f", student.getGpa())));
        p.add(Box.createVerticalStrut(10));
        p.add(leftStat("Age", String.valueOf(student.getAge())));
        p.add(Box.createVerticalStrut(10));
        if (!student.getPhone().isEmpty()) {
            p.add(leftStat("Phone", student.getPhone()));
            p.add(Box.createVerticalStrut(10));
        }

        p.add(Box.createVerticalGlue());

        // Enrolled date
        if (student.getEnrolledAt() > 0) {
            JLabel enr = new JLabel("Enrolled: " + new SimpleDateFormat("dd MMM yyyy").format(new Date(student.getEnrolledAt())));
            enr.setFont(UITheme.F_SMALL);
            enr.setForeground(new Color(100, 116, 139));
            enr.setAlignmentX(Component.CENTER_ALIGNMENT);
            p.add(enr);
        }
        return p;
    }

    private JPanel leftStat(String label, String value) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(new Color(30, 41, 59));
        p.setBorder(new EmptyBorder(8, 12, 8, 12));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel l = new JLabel(label); l.setFont(UITheme.F_SMALL); l.setForeground(new Color(100,116,139));
        JLabel v = new JLabel(value); v.setFont(UITheme.F_BOLD);  v.setForeground(Color.WHITE);
        p.add(l, BorderLayout.WEST); p.add(v, BorderLayout.EAST);
        return p;
    }

    // ── Right panel — tabbed detail view ─────────────────────────────────────
    private JPanel buildRight() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(tm.bg());
        p.setBorder(new EmptyBorder(24, 24, 0, 24));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.F_BOLD);
        tabs.setBackground(tm.bg());
        tabs.addTab("  Details  ",  buildDetailsTab());
        tabs.addTab("  Grade History  ", buildGradeHistoryTab());
        tabs.addTab("  Notes  ",    buildNotesTab());
        p.add(tabs, BorderLayout.CENTER);
        return p;
    }

    // ── Tab 1: Details ────────────────────────────────────────────────────────
    private JPanel buildDetailsTab() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(tm.card());
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        String[][] rows = {
            {"Student ID",  student.getId()},
            {"Full Name",   student.getFullName()},
            {"Age",         student.getAge() + " years"},
            {"Email",       student.getEmail()},
            {"Phone",       student.getPhone().isEmpty() ? "—" : student.getPhone()},
            {"Grade",       student.getGrade()},
            {"GPA",         String.format("%.2f / 4.30", student.getGpa())},
            {"Address",     student.getAddress().isEmpty() ? "—" : student.getAddress()},
            {"Enrolled",    student.getEnrolledAt()>0 ? new SimpleDateFormat("EEEE, dd MMMM yyyy").format(new Date(student.getEnrolledAt())) : "—"},
        };

        GridBagConstraints lc = new GridBagConstraints();
        lc.anchor = GridBagConstraints.WEST; lc.insets = new Insets(8,6,8,24); lc.gridx=0;
        GridBagConstraints vc = new GridBagConstraints();
        vc.anchor = GridBagConstraints.WEST; vc.insets = new Insets(8,0,8,6);
        vc.gridx=1; vc.fill=GridBagConstraints.HORIZONTAL; vc.weightx=1;

        for (int i=0; i<rows.length; i++) {
            lc.gridy=i; vc.gridy=i;
            JLabel l = new JLabel(rows[i][0]+":");
            l.setFont(UITheme.F_SMALL_B); l.setForeground(tm.textSec());
            JLabel v = new JLabel(rows[i][1]);
            v.setFont(UITheme.F_BODY); v.setForeground(i==5?gradeColor(student.getGrade()):tm.textPri());
            if(i==5) v.setFont(UITheme.F_BOLD);
            p.add(l, lc); p.add(v, vc);
            if(i < rows.length-1) {
                GridBagConstraints sc = new GridBagConstraints();
                sc.gridy=i; sc.gridx=2; sc.insets=new Insets(0,0,0,0);
            }
        }
        return p;
    }

    // ── Tab 2: Grade History ──────────────────────────────────────────────────
    private JPanel buildGradeHistoryTab() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(tm.card());
        p.setBorder(new EmptyBorder(18, 20, 18, 20));

        java.util.List<String> gh = student.getGradeHistory();
        java.util.List<long[]> gt = student.getGradeTimestamps();

        if (gh.isEmpty()) {
            JLabel empty = new JLabel("No grade history available.", SwingConstants.CENTER);
            empty.setFont(UITheme.F_BODY); empty.setForeground(tm.textSec());
            p.add(empty, BorderLayout.CENTER);
            return p;
        }

        // Mini line chart of GPA over time
        double[] gpas = new double[gh.size()];
        String[] labels = new String[gh.size()];
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM");
        for (int i=0; i<gh.size(); i++) {
            gpas[i] = StudentManager.gradeGpa(gh.get(i));
            labels[i] = i<gt.size() ? sdf.format(new Date(gt.get(i)[0])) : "#"+i;
        }

        ChartPanel.LineChart lc = new ChartPanel.LineChart(labels, gpas, UITheme.ACCENT, "GPA trend");
        lc.setPreferredSize(new Dimension(0, 160));
        p.add(lc, BorderLayout.NORTH);

        // History table
        JPanel histList = new JPanel();
        histList.setBackground(tm.card());
        histList.setLayout(new BoxLayout(histList, BoxLayout.Y_AXIS));
        for (int i=gh.size()-1; i>=0; i--) {
            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setBackground(i%2==0?tm.card():tm.tableAlt());
            row.setBorder(new EmptyBorder(6,10,6,10));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

            String dateStr = i<gt.size() ? new SimpleDateFormat("dd MMM yyyy HH:mm").format(new Date(gt.get(i)[0])) : "";
            JLabel dateLbl = new JLabel(dateStr); dateLbl.setFont(UITheme.F_SMALL); dateLbl.setForeground(tm.textSec());
            JLabel gLbl = new JLabel(gh.get(i)); gLbl.setFont(UITheme.F_BOLD);
            gLbl.setForeground(gradeColor(gh.get(i)));
            JLabel gpaLbl = new JLabel("GPA " + String.format("%.1f", StudentManager.gradeGpa(gh.get(i))));
            gpaLbl.setFont(UITheme.F_SMALL); gpaLbl.setForeground(tm.textSec());

            row.add(dateLbl, BorderLayout.WEST);
            row.add(gLbl,    BorderLayout.CENTER);
            row.add(gpaLbl,  BorderLayout.EAST);
            histList.add(row);
        }

        JScrollPane sp = new JScrollPane(histList);
        sp.setBorder(BorderFactory.createLineBorder(tm.border(),1));
        sp.getViewport().setBackground(tm.card());
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    // ── Tab 3: Notes ──────────────────────────────────────────────────────────
    private JPanel buildNotesTab() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(tm.card());
        p.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel hint = new JLabel("Personal notes about this student:");
        hint.setFont(UITheme.F_SMALL); hint.setForeground(tm.textSec());
        p.add(hint, BorderLayout.NORTH);

        JTextArea ta = new JTextArea(student.getNotes());
        ta.setFont(UITheme.F_BODY);
        ta.setBackground(tm.inputBg()); ta.setForeground(tm.textPri());
        ta.setCaretColor(tm.textPri()); ta.setLineWrap(true); ta.setWrapStyleWord(true);
        ta.setBorder(new EmptyBorder(10,12,10,12));
        JScrollPane sp = new JScrollPane(ta);
        sp.setBorder(BorderFactory.createLineBorder(tm.inputBorder(),1));
        p.add(sp, BorderLayout.CENTER);

        JButton saveNotes = UITheme.btn("Save Notes", UITheme.ACCENT, UITheme.ACCENT_DARK);
        saveNotes.addActionListener(e -> {
            student.setNotes(ta.getText());
            mgr.updateStudent(student);
            if (onUpdate!=null) onUpdate.run();
            UITheme.toast((JFrame)getOwner(),"Notes saved!", UITheme.ACCENT, 2000);
        });
        JPanel btRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btRow.setBackground(tm.card()); btRow.add(saveNotes);
        p.add(btRow, BorderLayout.SOUTH);
        return p;
    }

    // ── Footer ────────────────────────────────────────────────────────────────
    private JPanel buildFooter() {
        ThemeManager tm = ThemeManager.get();
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 12));
        p.setBackground(tm.bg());
        p.setBorder(new MatteBorder(1,0,0,0, tm.border()));

        JButton closeBtn = UITheme.outlineBtn("Close", new Color(100,116,139));
        closeBtn.addActionListener(e -> dispose());
        p.add(closeBtn);
        return p;
    }

    // ── Avatar ────────────────────────────────────────────────────────────────
    private JPanel buildAvatar(int size) {
        JPanel av = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if (student.hasPhoto()) {
                    g2.setClip(new Ellipse2D.Double(0,0,getWidth(),getHeight()));
                    Image sc = new ImageIcon(student.getPhotoData()).getImage()
                        .getScaledInstance(getWidth(),getHeight(),Image.SCALE_SMOOTH);
                    g2.drawImage(sc,0,0,null);
                } else {
                    g2.setColor(gradeColor(student.getGrade()));
                    g2.fillOval(0,0,getWidth(),getHeight());
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Segoe UI",Font.BOLD,size/2));
                    String init = student.getFirstName().substring(0,1).toUpperCase();
                    FontMetrics fm=g2.getFontMetrics();
                    g2.drawString(init,(getWidth()-fm.stringWidth(init))/2, getHeight()/2+fm.getAscent()/2-2);
                }
                // Border ring
                g2.setClip(null);
                g2.setColor(new Color(255,255,255,40));
                g2.setStroke(new BasicStroke(3));
                g2.drawOval(2,2,getWidth()-4,getHeight()-4);
                g2.dispose();
            }
        };
        av.setOpaque(false);
        av.setPreferredSize(new Dimension(size,size));
        av.setMaximumSize(new Dimension(size,size));
        return av;
    }

    private static Color gradeColor(String g) {
        if(g==null) return UITheme.PRIMARY;
        if(g.startsWith("A")) return UITheme.ACCENT;
        if(g.startsWith("B")) return UITheme.PRIMARY;
        if(g.startsWith("C")) return UITheme.WARNING;
        return UITheme.DANGER;
    }
}
