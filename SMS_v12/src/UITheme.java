import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * UITheme.java  — Central design system & widget factory.
 * Provides shared colours, fonts, and reusable component builders.
 */
public class UITheme {

    // ── Brand palette ─────────────────────────────────────────────────────────
    public static final Color PRIMARY        = new Color(37,  99, 235);
    public static final Color PRIMARY_DARK   = new Color(29,  78, 216);
    public static final Color PRIMARY_LIGHT  = new Color(219,234, 254);
    public static final Color ACCENT         = new Color(16, 185, 129);
    public static final Color ACCENT_DARK    = new Color( 5, 150, 105);
    public static final Color DANGER         = new Color(239, 68,  68);
    public static final Color DANGER_DARK    = new Color(185, 28,  28);
    public static final Color WARNING        = new Color(245,158,  11);
    public static final Color WARNING_DARK   = new Color(180,110,   0);
    public static final Color VIOLET         = new Color(139, 92, 246);
    public static final Color SIDEBAR_BG     = new Color( 15, 23,  42);
    public static final Color SIDEBAR_ACTIVE = new Color( 37, 99, 235);

    // ── Typography ────────────────────────────────────────────────────────────
    public static final Font F_DISPLAY = new Font("Segoe UI", Font.BOLD,  28);
    public static final Font F_TITLE   = new Font("Segoe UI", Font.BOLD,  20);
    public static final Font F_HEAD    = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font F_SUBHEAD = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font F_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font F_BOLD    = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font F_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font F_SMALL_B = new Font("Segoe UI", Font.BOLD,  11);
    public static final Font F_MONO    = new Font("Consolas",  Font.PLAIN, 12);
    public static final Font F_TH      = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font F_TD      = new Font("Segoe UI", Font.PLAIN, 13);

    // ── Quick access to ThemeManager tokens ───────────────────────────────────
    public static ThemeManager tm() { return ThemeManager.get(); }
    public static Color bg()     { return tm().bg(); }
    public static Color card()   { return tm().card(); }
    public static Color brd()    { return tm().border(); }
    public static Color tp()     { return tm().textPri(); }
    public static Color ts()     { return tm().textSec(); }
    public static Color ibg()    { return tm().inputBg(); }

    // ── Filled button ─────────────────────────────────────────────────────────
    public static JButton btn(String text, Color bg, Color hover) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(F_BOLD);
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 22, 10, 22));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(hover); }
            public void mouseExited (java.awt.event.MouseEvent e) { b.setBackground(bg); }
        });
        return b;
    }

    // ── Outline button ────────────────────────────────────────────────────────
    public static JButton smallActionBtn(String text, Color accent) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 10));
        b.setForeground(accent);
        b.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 20));
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 60), 1),
            new EmptyBorder(4, 10, 4, 10)
        ));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setContentAreaFilled(true);
        return b;
    }

    public static JButton outlineBtn(String text, Color color) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0,0,getWidth(),getHeight(),9,9);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1,1,getWidth()-2,getHeight()-2,9,9);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(F_BODY);
        b.setForeground(color);
        b.setBackground(tm().topBar());
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8,16,8,16));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(new Color(color.getRed(),color.getGreen(),color.getBlue(),22));
            }
            public void mouseExited(java.awt.event.MouseEvent e) { b.setBackground(tm().topBar()); }
        });
        return b;
    }

    // ── Styled input field ────────────────────────────────────────────────────
    public static JTextField field() {
        JTextField tf = new JTextField();
        tf.setFont(F_BODY);
        tf.setForeground(tp()); tf.setBackground(ibg()); tf.setCaretColor(tp());
        tf.setBorder(inputBorder());
        tf.setPreferredSize(new Dimension(0, 42));
        return tf;
    }

    public static Border inputBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(tm().inputBorder(), 1, true),
            new EmptyBorder(9, 13, 9, 13));
    }

    // ── Form label ────────────────────────────────────────────────────────────
    public static JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_BODY);
        l.setForeground(ts());
        return l;
    }

    // ── Section title ─────────────────────────────────────────────────────────
    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_HEAD);
        l.setForeground(tp());
        return l;
    }

    // ── Stat card (dashboard) ─────────────────────────────────────────────────
    public static JPanel cardStrip(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(0,4));
        p.setOpaque(false);
        JLabel t = new JLabel(title); t.setFont(F_DISPLAY); t.setForeground(tm().textPri());
        JLabel s = new JLabel(subtitle); s.setFont(F_BODY); s.setForeground(tm().textSec());
        p.add(t, BorderLayout.NORTH); p.add(s, BorderLayout.SOUTH);
        return p;
    }

    public static JPanel createCard() {
        return new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(card());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                // Subtle shadow
                g2.setColor(new Color(0,0,0,15));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
                g2.dispose();
            }
        };
    }

    public static JPanel statCard(String icon, String title, String value, Color accent) {
        JPanel p = new JPanel(new BorderLayout(0,10)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(card());
                g2.fillRoundRect(0,0,getWidth(),getHeight(),18,18);
                // Accent left border
                g2.setColor(accent);
                g2.fillRoundRect(0, 10, 5, getHeight()-20, 3, 3);
                // Subtle shadow
                g2.setColor(new Color(0,0,0,10));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,18,18);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(22, 26, 22, 26));

        // Icon circle
        JPanel iconBox = new JPanel(new GridBagLayout());
        iconBox.setOpaque(false);
        iconBox.setPreferredSize(new Dimension(48, 48));
        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),35));
                g2.fillOval(0,0,getWidth(),getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconLbl.setFont(new Font("Segoe UI",Font.BOLD,20));
        iconLbl.setForeground(accent);
        iconLbl.setPreferredSize(new Dimension(48,48));
        iconBox.add(iconLbl);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        top.setOpaque(false);
        top.add(iconBox);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI",Font.BOLD,32));
        valLbl.setForeground(tp());

        JLabel titLbl = new JLabel(title.toUpperCase());
        titLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titLbl.setForeground(ts());

        JPanel bot = new JPanel(new BorderLayout(0,0));
        bot.setOpaque(false);
        bot.add(valLbl, BorderLayout.NORTH);
        bot.add(titLbl, BorderLayout.SOUTH);

        p.add(top, BorderLayout.NORTH);
        p.add(bot, BorderLayout.CENTER);
        return p;
    }

    // ── Notification toast (static helper) ────────────────────────────────────
    public static void toast(JFrame parent, String message, Color color, int durationMs) {
        JWindow toast = new JWindow(parent);
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12,20,12,20));
        JLabel lbl = new JLabel(message);
        lbl.setFont(F_BOLD); lbl.setForeground(Color.WHITE);
        panel.add(lbl);
        toast.setContentPane(panel);
        toast.pack();
        // Position bottom-right of parent
        Point loc = parent.getLocationOnScreen();
        Dimension ps = parent.getSize();
        toast.setLocation(loc.x + ps.width - toast.getWidth() - 24,
                          loc.y + ps.height - toast.getHeight() - 60);
        toast.setAlwaysOnTop(true);
        toast.setVisible(true);
        new javax.swing.Timer(durationMs, e -> toast.dispose()) {{ setRepeats(false); start(); }};
    }

    // ── Separator ─────────────────────────────────────────────────────────────
    public static JPanel hRule() {
        JPanel r = new JPanel();
        r.setBackground(brd());
        r.setPreferredSize(new Dimension(Integer.MAX_VALUE, 1));
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return r;
    }
}
