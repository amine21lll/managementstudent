import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/**
 * ManageUsersPanel.java  — View and manage all system user accounts.
 *
 * Admin-only panel. Shows a table of all users with inline
 * delete and edit password options. Includes a summary strip
 * and a link to RegisterUserPanel.
 */
public class ManageUsersPanel extends JPanel {

    private final User             currentUser;
    private final Runnable         onRegisterNew;

    private DefaultTableModel      model;
    private JTable                 table;
    private JLabel                 countLbl;
    private int                    hovRow = -1;
    private static final String[] COLS = {"Username","Role","Actions"};

    public ManageUsersPanel(User currentUser, Runnable onRegisterNew) {
        this.currentUser   = currentUser;
        this.onRegisterNew = onRegisterNew;
        setLayout(new BorderLayout());
        ThemeManager.get().addListener(this::rebuild);
        UserManager.get().addChangeListener(this::refreshTable);
        build();
    }

    private void rebuild() { removeAll(); build(); revalidate(); repaint(); }

    // ── Build UI ──────────────────────────────────────────────────────────────
    private void build() {
        ThemeManager tm = ThemeManager.get();
        setBackground(tm.bg());

        // ── Page header ───────────────────────────────────────────────────────
        JPanel hdr = new JPanel(new BorderLayout(0,5));
        hdr.setBackground(tm.bg());
        hdr.setBorder(new EmptyBorder(32,38,18,38));

        JPanel titleArea = new JPanel(new BorderLayout(0,3));
        titleArea.setBackground(tm.bg());
        JLabel title = new JLabel("User Management");
        title.setFont(UITheme.F_DISPLAY); title.setForeground(tm.textPri());
        JLabel sub = new JLabel("Manage all accounts that can log into the system.");
        sub.setFont(UITheme.F_BODY); sub.setForeground(tm.textSec());
        titleArea.add(title, BorderLayout.NORTH);
        titleArea.add(sub,   BorderLayout.SOUTH);
        hdr.add(titleArea, BorderLayout.WEST);

        JButton addBtn = UITheme.btn("+ Create New User", UITheme.ACCENT, UITheme.ACCENT_DARK);
        addBtn.setPreferredSize(new Dimension(170,42));
        addBtn.addActionListener(e -> { if (onRegisterNew != null) onRegisterNew.run(); });
        hdr.add(addBtn, BorderLayout.EAST);

        // ── Summary strip ─────────────────────────────────────────────────────
        JPanel strip = new JPanel(new FlowLayout(FlowLayout.LEFT,14,0));
        strip.setBackground(tm.bg());
        strip.setBorder(new EmptyBorder(0,38,14,38));

        countLbl = new JLabel();
        countLbl.setFont(UITheme.F_SMALL); countLbl.setForeground(tm.textSec());

        JPanel adminBadge  = miniStatBadge("Admins",  String.valueOf(UserManager.get().countAdmins()),  UITheme.DANGER);
        strip.add(adminBadge); strip.add(countLbl);

        // Combine header + strip
        JPanel topArea = new JPanel(new BorderLayout());
        topArea.setBackground(tm.bg());
        topArea.add(hdr,   BorderLayout.NORTH);
        topArea.add(strip, BorderLayout.SOUTH);
        add(topArea, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────────────────────────────
        model = new DefaultTableModel(COLS,0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 2; }
        };

        table = new JTable(model);
        table.setFont(UITheme.F_TD);
        table.setRowHeight(54);
        table.setShowVerticalLines(false);
        table.setGridColor(tm.border());
        table.setBackground(tm.card());
        table.setForeground(tm.textPri());
        table.setSelectionBackground(tm.tableSel());
        table.setSelectionForeground(tm.tableSelfg());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setIntercellSpacing(new Dimension(0,0));

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(280);

        // Header
        JTableHeader th = table.getTableHeader();
        th.setFont(UITheme.F_TH);
        th.setBackground(tm.isDark()?new Color(30,41,59):new Color(248,250,252));
        th.setForeground(tm.textSec());
        th.setBorder(new MatteBorder(0,0,2,0,tm.border()));
        th.setPreferredSize(new Dimension(0,44));
        th.setReorderingAllowed(false);

        // Custom cell renderers
        table.getColumnModel().getColumn(0).setCellRenderer(usernameRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(roleRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(actionsRenderer());
        table.getColumnModel().getColumn(2).setCellEditor(actionsEditor());

        // Hover effect
        table.addMouseMotionListener(new MouseMotionAdapter(){
            public void mouseMoved(MouseEvent e){
                int r=table.rowAtPoint(e.getPoint());
                if(r!=hovRow){hovRow=r;table.repaint();}
            }
        });
        table.addMouseListener(new MouseAdapter(){
            public void mouseExited(MouseEvent e){hovRow=-1;table.repaint();}
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(tm.border(),1));
        sp.getViewport().setBackground(tm.card());

        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setBackground(tm.bg());
        tableWrap.setBorder(new EmptyBorder(0,38,22,38));
        tableWrap.add(sp, BorderLayout.CENTER);
        add(tableWrap, BorderLayout.CENTER);

        refreshTable();
    }

    // ── Table Populating ──────────────────────────────────────────────────────
    private void refreshTable() {
        SwingUtilities.invokeLater(() -> {
            model.setRowCount(0);
            List<User> admins = UserManager.get().getAllAdmins();
            for (User u : admins) {
                model.addRow(new Object[]{u.getUsername(), u.getRoleLabel(), u});
            }
            countLbl.setText(admins.size() + " Admin accounts");
        });
    }

    // ── Renderers & Editors ───────────────────────────────────────────────────
    private TableCellRenderer actionsRenderer() {
        return (t,v,sel,foc,row,col) -> {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
            p.setBackground(row==hovRow ? ThemeManager.get().tableHov() : row%2==0 ? ThemeManager.get().card() : ThemeManager.get().tableAlt());
            
            p.add(UITheme.smallActionBtn("Edit", UITheme.PRIMARY));
            p.add(UITheme.smallActionBtn("Delete", UITheme.DANGER));
            
            return p;
        };
    }

    private TableCellEditor actionsEditor() {
        return new DefaultCellEditor(new JTextField()) {
            private JPanel p;
            private User user;

            @Override public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int row, int col) {
                user = (User) v;
                p = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
                p.setBackground(ThemeManager.get().tableSel());

                JButton edit = UITheme.smallActionBtn("Edit", UITheme.PRIMARY);
                JButton del = UITheme.smallActionBtn("Delete", UITheme.DANGER);

                edit.addActionListener(e -> { fireEditingStopped(); showEditDialog(user); });
                del.addActionListener(e -> { fireEditingStopped(); deleteUser(user); });

                p.add(edit); p.add(del);
                return p;
            }
            @Override public Object getCellEditorValue() { return user; }
        };
    }

    private void showEditDialog(User u) {
        String oldUn = u.getUsername();
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill=GridBagConstraints.HORIZONTAL; gc.gridwidth=GridBagConstraints.REMAINDER;
        gc.insets=new Insets(4,0,4,0);

        JLabel ul = new JLabel("Username:");
        ul.setFont(UITheme.F_SMALL_B); ul.setForeground(ThemeManager.get().textSec());
        JTextField unFld = new JTextField(oldUn, 20);
        unFld.setFont(UITheme.F_BODY); unFld.setPreferredSize(new Dimension(0,38));

        JLabel pl = new JLabel("New Password (leave blank to keep):");
        pl.setFont(UITheme.F_SMALL_B); pl.setForeground(ThemeManager.get().textSec());
        JPasswordField pwFld = new JPasswordField(20);
        pwFld.setFont(UITheme.F_BODY); pwFld.setPreferredSize(new Dimension(0,38));

        p.add(ul, gc); p.add(unFld, gc);
        p.add(pl, gc); p.add(pwFld, gc);

        int res = JOptionPane.showConfirmDialog(this, p, "Edit User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String newUn = unFld.getText().trim();
            String newPw = new String(pwFld.getPassword());
            if (newUn.isEmpty()) return;
            
            if (UserManager.get().updateUser(oldUn, newUn, newPw, u.getRole())) {
                JOptionPane.showMessageDialog(this, "User updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Update failed. Username may be taken or demotion restricted.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteUser(User u) {
        if (u.getUsername().equalsIgnoreCase(currentUser.getUsername())) {
            JOptionPane.showMessageDialog(this, "You cannot delete your own account while logged in.", "Not Allowed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete user \"" + u.getUsername() + "\"?\nThis cannot be undone.", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (UserManager.get().deleteUser(u.getUsername())) {
                JOptionPane.showMessageDialog(this, "User deleted.");
            } else {
                JOptionPane.showMessageDialog(this, "Cannot delete. At least one admin must remain.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    // ── Table Helpers ─────────────────────────────────────────────────────────
    private TableCellRenderer usernameRenderer() {
        return new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t,Object v,
                    boolean sel,boolean foc,int row,int col) {
                super.getTableCellRendererComponent(t,v,sel,foc,row,col);
                ThemeManager tm=ThemeManager.get();
                setBorder(new EmptyBorder(0,20,0,14));
                setFont(UITheme.F_BOLD);
                setBackground(row==hovRow?tm.tableHov():row%2==0?tm.card():tm.tableAlt());
                if(!sel) setForeground(tm.textPri()); return this;
            }
        };
    }

    private TableCellRenderer roleRenderer() {
        return new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int row,int col) {
                JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,20,12));
                ThemeManager tm=ThemeManager.get();
                p.setBackground(row==hovRow?tm.tableHov():row%2==0?tm.card():tm.tableAlt());
                String role = v!=null?v.toString():"";
                boolean isAdmin = "Admin".equals(role);
                Color accent = isAdmin ? UITheme.DANGER : UITheme.ACCENT;
                JLabel pill = new JLabel("  "+role.toUpperCase()+"  "){
                    @Override protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),35));
                        g2.fillRoundRect(0,0,getWidth(),getHeight(),getHeight(),getHeight());
                        g2.dispose(); super.paintComponent(g);
                    }
                };
                pill.setFont(UITheme.F_SMALL_B); pill.setForeground(accent);
                pill.setOpaque(false); pill.setBorder(new EmptyBorder(3,8,3,8));
                p.add(pill); return p;
            }
        };
    }

    // ── Mini stat badge ───────────────────────────────────────────────────────
    private JPanel miniStatBadge(String label, String value, Color accent) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4));
        p.setBackground(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),14));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),50),1,true),
                new EmptyBorder(2,10,2,10)));
        JLabel n = new JLabel(value); n.setFont(new Font("Segoe UI",Font.BOLD,16)); n.setForeground(accent);
        JLabel l = new JLabel(label); l.setFont(UITheme.F_SMALL); l.setForeground(ThemeManager.get().textSec());
        p.add(n); p.add(l); return p;
    }

}
