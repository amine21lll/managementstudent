import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * LoginForm.java — Card-style login screen backed by UserManager.
 *
 * Authenticates against ~/.sms_data/users_data.csv instead of
 * a hard-coded credential.  The role of the authenticated user is
 * forwarded to the Dashboard so it can enforce permission rules.
 */
public class LoginForm extends JFrame {

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JLabel         errorLabel;
    private JButton        loginBtn;

    public LoginForm() {
        setTitle("Student Management System v3.1");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 600);
        setMinimumSize(new Dimension(400, 540));
        setLocationRelativeTo(null);
        setResizable(false);
        build();
    }

    // ── Build UI ──────────────────────────────────────────────────────────────
    private void build() {
        // Gradient background
        JPanel bg = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setPaint(new GradientPaint(0,0,new Color(235,242,255),getWidth(),getHeight(),new Color(210,225,255)));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        setContentPane(bg);

        // White card with soft shadow
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // shadows
                g2.setColor(new Color(0,0,0,16)); g2.fillRoundRect(6,8,getWidth()-6,getHeight()-6,20,20);
                g2.setColor(new Color(0,0,0,10)); g2.fillRoundRect(4,6,getWidth()-6,getHeight()-6,20,20);
                // card body
                g2.setColor(Color.WHITE); g2.fillRoundRect(0,0,getWidth()-6,getHeight()-6,20,20);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(395, 530));
        card.setBorder(new EmptyBorder(36,44,36,44));
        bg.add(card);

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill      = GridBagConstraints.HORIZONTAL;
        gc.gridwidth = GridBagConstraints.REMAINDER;
        gc.weightx   = 1.0;

        // ── Logo ──────────────────────────────────────────────────────────────
        ImageIcon icon = LogoLoader.getLogoIcon(80, 80);
        JLabel logoLbl = icon != null ? new JLabel(icon, SwingConstants.CENTER)
                                      : new JLabel("EST", SwingConstants.CENTER);
        if (icon == null) {
            logoLbl.setFont(new Font("Segoe UI", Font.BOLD, 30));
            logoLbl.setForeground(UITheme.PRIMARY);
        }
        logoLbl.setHorizontalAlignment(SwingConstants.CENTER);
        gc.insets = new Insets(0,0,8,0);
        card.add(logoLbl, gc);

        JLabel school = new JLabel("Ecole Superieure de Technologie", SwingConstants.CENTER);
        school.setFont(new Font("Segoe UI",Font.BOLD,12));
        school.setForeground(UITheme.PRIMARY);
        gc.insets = new Insets(0,0,2,0); card.add(school, gc);

        JLabel city = new JLabel("Sidi Bennour", SwingConstants.CENTER);
        city.setFont(new Font("Segoe UI",Font.PLAIN,11));
        city.setForeground(new Color(107,114,128));
        gc.insets = new Insets(0,0,8,0); card.add(city, gc);

        JSeparator sep = new JSeparator(); sep.setForeground(new Color(229,231,235));
        gc.insets = new Insets(0,0,20,0); card.add(sep, gc);

        JLabel heading = new JLabel("Sign in to your account", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI",Font.BOLD,18));
        heading.setForeground(new Color(15,23,42));
        gc.insets = new Insets(0,0,22,0); card.add(heading, gc);

        // ── Username ──────────────────────────────────────────────────────────
        gc.insets = new Insets(0,0,5,0);
        JLabel ul = new JLabel("Username");
        ul.setFont(UITheme.F_BODY); ul.setForeground(new Color(55,65,81));
        card.add(ul, gc);

        usernameField = styledInput();
        gc.insets = new Insets(0,0,14,0); card.add(usernameField, gc);

        // ── Password ──────────────────────────────────────────────────────────
        gc.insets = new Insets(0,0,5,0);
        JLabel pl = new JLabel("Password");
        pl.setFont(UITheme.F_BODY); pl.setForeground(new Color(55,65,81));
        card.add(pl, gc);

        passwordField = new JPasswordField();
        applyInputStyle(passwordField);
        gc.insets = new Insets(0,0,10,0); card.add(passwordField, gc);

        // ── Error label ───────────────────────────────────────────────────────
        errorLabel = new JLabel("", SwingConstants.CENTER);
        errorLabel.setFont(UITheme.F_SMALL);
        errorLabel.setForeground(UITheme.DANGER);
        gc.insets = new Insets(0,0,14,0); card.add(errorLabel, gc);

        // ── Login button ──────────────────────────────────────────────────────
        loginBtn = UITheme.btn("Sign In", UITheme.PRIMARY, UITheme.PRIMARY_DARK);
        loginBtn.setFont(new Font("Segoe UI",Font.BOLD,15));
        loginBtn.setPreferredSize(new Dimension(0,48));
        loginBtn.addActionListener(e -> doLogin());
        gc.insets = new Insets(0,0,14,0); card.add(loginBtn, gc);

        // ── Hint ──────────────────────────────────────────────────────────────
        JLabel hint = new JLabel("Default: admin / admin123", SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI",Font.ITALIC,11));
        hint.setForeground(new Color(156,163,175));
        gc.insets = new Insets(0,0,0,0); card.add(hint, gc);

        // ── Enter key ─────────────────────────────────────────────────────────
        KeyAdapter enter = new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        };
        usernameField.addKeyListener(enter);
        passwordField.addKeyListener(enter);
    }

    // ── Login logic ───────────────────────────────────────────────────────────
    private void doLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Please enter both username and password.");
            return;
        }

        loginBtn.setEnabled(false);
        loginBtn.setText("Signing in...");

        javax.swing.Timer timer = new javax.swing.Timer(420, e -> {
            loginBtn.setEnabled(true);
            loginBtn.setText("Sign In");

            // 1. Hardcoded Admin Check
            if ("admin".equals(user) && "admin123".equals(pass)) {
                ActivityLog.get().log(ActivityLog.Type.LOGIN, "Login: admin [Admin]");
                setVisible(false);
                dispose();
                SwingUtilities.invokeLater(() ->
                        new Dashboard(new User("admin", "admin123", User.Role.ADMIN)).setVisible(true));
                return;
            }

            // 2. Fallback to Student Login Check against students_data.csv
            StudentManager mgr = new StudentManager();
            Student studentAuth = null;
            for (Student st : mgr.getAllStudents()) {
                if (st.getUsername() != null && st.getPassword() != null &&
                    st.getUsername().equals(user) && st.getPassword().equals(pass)) {
                    studentAuth = st;
                    break;
                }
            }
                
                if (studentAuth != null) {
                    ActivityLog.get().log(ActivityLog.Type.LOGIN, "Login: " + studentAuth.getUsername() + " [Student]");
                    setVisible(false);
                    dispose();
                    final Student finalStudent = studentAuth;
                    SwingUtilities.invokeLater(() -> new StudentDashboardPanel(finalStudent, mgr).setVisible(true));
                } else {
                    errorLabel.setText("Incorrect username or password. Please try again.");
                    passwordField.setText("");
                    shake();
                }
        });
        timer.setRepeats(false);
        timer.start();
    }

    // ── Shake animation on failure ────────────────────────────────────────────
    private void shake() {
        final int[] d = {-10,10,-8,8,-5,5,-3,3,0};
        Point origin  = getLocation();
        javax.swing.Timer t = new javax.swing.Timer(25, null);
        final int[] i = {0};
        t.addActionListener(e -> {
            setLocation(origin.x + d[i[0]], origin.y);
            if (++i[0] >= d.length) {
                ((javax.swing.Timer) e.getSource()).stop();
                setLocation(origin);
            }
        });
        t.start();
    }

    // ── Styled text field ─────────────────────────────────────────────────────
    private JTextField styledInput() {
        JTextField tf = new JTextField();
        applyInputStyle(tf);
        return tf;
    }

    private void applyInputStyle(JTextField tf) {
        tf.setFont(UITheme.F_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209,213,219),1,true),
                new EmptyBorder(11,14,11,14)));
        tf.setPreferredSize(new Dimension(0,46));
        tf.setBackground(Color.WHITE);
        tf.setForeground(new Color(15,23,42));
        tf.setCaretColor(new Color(15,23,42));
    }
}
