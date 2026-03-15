import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * RegisterUserPanel.java  — Form to create a new system account.
 *
 * Accessible only to admins (the Dashboard hides the nav button for students).
 *
 * Validation:
 *   - All fields non-empty
 *   - Password and confirm-password must match
 *   - Password length >= 6
 *   - Username must not already exist
 */
public class RegisterUserPanel extends JPanel {

    private final UserManager mgr;
    private final Runnable    onCreated; // callback → refresh ManageUsersPanel

    // Form fields
    private JTextField     usernameFld;
    private JPasswordField passwordFld;
    private JPasswordField confirmFld;
    private JComboBox<String> roleBox;

    // Error labels
    private JLabel usernameErr, passwordErr, confirmErr;

    public RegisterUserPanel(UserManager mgr, Runnable onCreated) {
        this.mgr       = mgr;
        this.onCreated = onCreated;
        setLayout(new BorderLayout());
        ThemeManager.get().addListener(this::rebuild);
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

        JLabel title = new JLabel("Create New User");
        title.setFont(UITheme.F_DISPLAY);
        title.setForeground(tm.textPri());

        JLabel sub = new JLabel("Create accounts for admins and students. All fields are required.");
        sub.setFont(UITheme.F_BODY);
        sub.setForeground(tm.textSec());

        hdr.add(title, BorderLayout.NORTH);
        hdr.add(sub,   BorderLayout.SOUTH);
        add(hdr, BorderLayout.NORTH);

        // ── Two-column layout: form left, info panel right ────────────────────
        JPanel center = new JPanel(new GridLayout(1,2,22,0));
        center.setBackground(tm.bg());
        center.setBorder(new EmptyBorder(0,38,38,38));

        center.add(buildFormCard());
        center.add(buildInfoCard());
        add(center, BorderLayout.CENTER);
    }

    // ── Form card ─────────────────────────────────────────────────────────────
    private JPanel buildFormCard() {
        ThemeManager tm = ThemeManager.get();
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(tm.card());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(tm.border(),1,true),
                new EmptyBorder(28,32,28,32)));

        GridBagConstraints lc = gbc(0,0,false);
        GridBagConstraints fc = gbc(1,0,true);
        GridBagConstraints ec = gbc(1,0,true);
        lc.insets = new Insets(8,0,2,18);
        fc.insets = new Insets(8,0,0,0);
        ec.insets = new Insets(0,0,6,0);

        int row = 0;

        // ── Username ──────────────────────────────────────────────────────────
        lc.gridy=row; card.add(mkLbl("Username"), lc);
        usernameFld = mkField();
        fc.gridy=row++; card.add(usernameFld, fc);
        ec.gridy=row++;
        usernameErr = mkErrLbl();
        card.add(usernameErr, ec);

        // ── Password ──────────────────────────────────────────────────────────
        lc.gridy=row; card.add(mkLbl("Password  (min. 6 chars)"), lc);
        passwordFld = new JPasswordField();
        styleInput(passwordFld);
        fc.gridy=row++; card.add(passwordFld, fc);
        ec.gridy=row++;
        passwordErr = mkErrLbl();
        card.add(passwordErr, ec);

        // ── Confirm password ──────────────────────────────────────────────────
        lc.gridy=row; card.add(mkLbl("Confirm Password"), lc);
        confirmFld = new JPasswordField();
        styleInput(confirmFld);
        fc.gridy=row++; card.add(confirmFld, fc);
        ec.gridy=row++;
        confirmErr = mkErrLbl();
        card.add(confirmErr, ec);

        // ── Role ──────────────────────────────────────────────────────────────
        lc.gridy=row; card.add(mkLbl("Role"), lc);
        roleBox = new JComboBox<>(new String[]{"Admin"});
        roleBox.setFont(UITheme.F_BODY);
        roleBox.setBackground(ThemeManager.get().inputBg());
        roleBox.setPreferredSize(new Dimension(0,42));
        roleBox.setEnabled(false); // Lock to Admin
        fc.gridy=row++; card.add(roleBox, fc);

        // Role hint
        GridBagConstraints hintGc = gbc(1,0,true);
        hintGc.gridy=row++; hintGc.insets=new Insets(3,0,20,0);
        JLabel roleHint = new JLabel("Student accounts are created via Add Student.");
        roleHint.setFont(UITheme.F_SMALL);
        roleHint.setForeground(ThemeManager.get().textSec());
        card.add(roleHint, hintGc);

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,12,0));
        btnRow.setBackground(ThemeManager.get().card());

        JButton createBtn = UITheme.btn("Create User", UITheme.ACCENT, UITheme.ACCENT_DARK);
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createBtn.setPreferredSize(new Dimension(148,46));
        createBtn.addActionListener(e -> doCreate());

        JButton clearBtn = UITheme.outlineBtn("Clear", new Color(100,116,139));
        clearBtn.setPreferredSize(new Dimension(96,46));
        clearBtn.addActionListener(e -> clearForm());

        btnRow.add(createBtn); btnRow.add(clearBtn);

        GridBagConstraints bc = gbc(0,0,true);
        bc.gridy=row; bc.gridwidth=2; bc.anchor=GridBagConstraints.WEST;
        card.add(btnRow, bc);

        return card;
    }

    // ── Info / role description card ──────────────────────────────────────────
    private JPanel buildInfoCard() {
        ThemeManager tm = ThemeManager.get();
        JPanel card = new JPanel();
        card.setBackground(tm.card());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(tm.border(),1,true),
                new EmptyBorder(28,28,28,28)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.add(sectionLabel("Role Permissions", UITheme.PRIMARY));
        card.add(Box.createVerticalStrut(18));

        card.add(roleBlock("Admin",
                new String[]{
                    "Full dashboard access",
                    "Add / edit / delete students",
                    "Manage user accounts",
                    "Import CSV / Export CSV",
                    "Generate PDF reports",
                    "View statistics & charts"
                }, UITheme.DANGER, tm));
        card.add(Box.createVerticalStrut(18));

        card.add(roleBlock("Student",
                new String[]{
                    "Student accounts are created automatically",
                    "when adding a new student to the system.",
                    "Use the Add Student page for this."
                }, UITheme.ACCENT, tm));

        card.add(Box.createVerticalStrut(22));
        card.add(sectionLabel("Current Accounts", UITheme.WARNING));
        card.add(Box.createVerticalStrut(10));
        card.add(buildUserCountRow(tm));

        return card;
    }

    private JLabel sectionLabel(String text, Color accent) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.F_HEAD);
        l.setForeground(accent);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel roleBlock(String role, String[] perms, Color accent, ThemeManager tm) {
        JPanel p = new JPanel();
        p.setBackground(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),14));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),60),1,true),
                new EmptyBorder(12,14,12,14)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 999));

        JLabel roleLabel = new JLabel(role + " Role");
        roleLabel.setFont(UITheme.F_SUBHEAD);
        roleLabel.setForeground(accent);
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(roleLabel);
        p.add(Box.createVerticalStrut(8));

        for (String perm : perms) {
            JLabel pl = new JLabel("  \u2022  " + perm);
            pl.setFont(UITheme.F_SMALL);
            pl.setForeground(tm.textPri());
            pl.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(pl);
            p.add(Box.createVerticalStrut(3));
        }
        return p;
    }

    private JPanel buildUserCountRow(ThemeManager tm) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,14,0));
        p.setBackground(tm.card());
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,46));

        p.add(countBadge(String.valueOf(UserManager.get().countAdmins()),  "Admins",  UITheme.DANGER,  tm));
        p.add(countBadge(String.valueOf(UserManager.get().countStudentRole()), "Students", UITheme.ACCENT, tm));
        p.add(countBadge(String.valueOf(UserManager.get().getTotalUsers()),     "Total",    UITheme.PRIMARY, tm));
        return p;
    }

    private JPanel countBadge(String num, String label, Color accent, ThemeManager tm) {
        JPanel p = new JPanel(new BorderLayout(6,0));
        p.setBackground(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),14));
        p.setBorder(new EmptyBorder(6,12,6,12));
        JLabel n = new JLabel(num); n.setFont(new Font("Segoe UI",Font.BOLD,18)); n.setForeground(accent);
        JLabel l = new JLabel(" " + label); l.setFont(UITheme.F_SMALL); l.setForeground(tm.textSec());
        p.add(n,BorderLayout.WEST); p.add(l,BorderLayout.EAST);
        return p;
    }

    // ── Validation + save ─────────────────────────────────────────────────────
    private void doCreate() {
        clearErrors();
        boolean ok = true;

        String username = usernameFld.getText().trim();
        String password = new String(passwordFld.getPassword());
        String confirm  = new String(confirmFld.getPassword());
        String roleStr  = (String) roleBox.getSelectedItem();
        User.Role role  = User.Role.ADMIN; // Forced to ADMIN

        if (username.isEmpty()) {
            showErr(usernameErr, "Username cannot be empty."); ok = false;
        } else if (username.length() < 3) {
            showErr(usernameErr, "Username must be at least 3 characters."); ok = false;
        } else if (UserManager.get().findByUsername(username) != null) {
            showErr(usernameErr, "Username already exists."); ok = false;
        }

        if (password.isEmpty()) {
            showErr(passwordErr, "Password cannot be empty."); ok = false;
        } else if (password.length() < 6) {
            showErr(passwordErr, "Password must be at least 6 characters."); ok = false;
        }

        if (confirm.isEmpty()) {
            showErr(confirmErr, "Please confirm the password."); ok = false;
        } else if (!password.equals(confirm)) {
            showErr(confirmErr, "Passwords do not match."); ok = false;
        }

        if (!ok) return;

        User newUser = new User(username, password, role);
        if (!UserManager.get().addUser(newUser)) {
            showErr(usernameErr, "Failed to create user. Username may be taken."); return;
        }

        JOptionPane.showMessageDialog(this,
                "User \"" + username + "\" created successfully!\nRole: " + roleStr,
                "User Created", JOptionPane.INFORMATION_MESSAGE);

        clearForm();
        if (onCreated != null) onCreated.run();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void clearForm() {
        usernameFld.setText(""); passwordFld.setText(""); confirmFld.setText("");
        roleBox.setSelectedIndex(0); clearErrors();
        usernameFld.requestFocus();
    }

    private void clearErrors() {
        usernameErr.setText(" "); passwordErr.setText(" "); confirmErr.setText(" ");
        resetBorder(usernameFld); resetBorder(passwordFld); resetBorder(confirmFld);
    }

    private void showErr(JLabel lbl, String msg) {
        lbl.setText(msg);
    }

    private void resetBorder(JTextField tf) {
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.get().inputBorder(),1,true),
                new EmptyBorder(10,13,10,13)));
    }

    private JTextField mkField() {
        ThemeManager tm = ThemeManager.get();
        JTextField tf = new JTextField();
        styleInput(tf);
        return tf;
    }

    private void styleInput(JTextField tf) {
        ThemeManager tm = ThemeManager.get();
        tf.setFont(UITheme.F_BODY);
        tf.setForeground(tm.textPri());
        tf.setBackground(tm.inputBg());
        tf.setCaretColor(tm.textPri());
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(tm.inputBorder(),1,true),
                new EmptyBorder(10,13,10,13)));
        tf.setPreferredSize(new Dimension(0,42));
    }

    private JLabel mkLbl(String t) {
        JLabel l = new JLabel(t);
        l.setFont(UITheme.F_BODY);
        l.setForeground(ThemeManager.get().textSec());
        return l;
    }

    private JLabel mkErrLbl() {
        JLabel l = new JLabel(" ");
        l.setFont(UITheme.F_SMALL);
        l.setForeground(UITheme.DANGER);
        return l;
    }

    private GridBagConstraints gbc(int x, int y, boolean fill) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx  = x; gc.gridy = y;
        gc.anchor = GridBagConstraints.WEST;
        if (fill) { gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 0.5; }
        return gc;
    }
}
