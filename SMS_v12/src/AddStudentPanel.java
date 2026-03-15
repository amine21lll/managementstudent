import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * AddStudentPanel.java — Professional Admin Panel for creating Students.
 *
 * Requirements:
 * 1. Two column layout
 * 2. 9 Fields (mapped to Student model)
 * 3. Photo upload mock at bottom
 */
public class AddStudentPanel extends JPanel {

    private final StudentManager mgr;
    private final Runnable       onSave;

    // Fields
    private JTextField     idFld, firstFld, lastFld, ageFld;
    private JTextField     emailFld, gpaFld, userFld;
    private JComboBox<String> deptFld;
    private JPasswordField passFld;
    
    // UI Elements
    private JLabel         pageTitle;
    private Student        editing = null;

    // Inline errors
    private JLabel idErr, firstErr, lastErr, ageErr;
    private JLabel emailErr, deptErr, gpaErr, userErr, passErr;

    public AddStudentPanel(StudentManager mgr, Runnable onSave) {
        this.mgr = mgr; this.onSave = onSave;
        ThemeManager.get().addListener(this::rebuild);
        rebuild();
    }

    private void rebuild() {
        removeAll();
        ThemeManager tm=ThemeManager.get();
        setBackground(tm.bg());
        setLayout(new BorderLayout());

        // Header
        JPanel hdr = new JPanel(new BorderLayout(0,6));
        hdr.setBackground(tm.bg());
        hdr.setBorder(new EmptyBorder(30,36,12,36));

        pageTitle = new JLabel(editing==null ? "Add New Student" : "Edit Student — "+editing.getFullName());
        pageTitle.setFont(UITheme.F_DISPLAY); pageTitle.setForeground(tm.textPri());
        JLabel sub = new JLabel(editing==null ? "Fill in every required field below and click Save Student." : "Update details below.");
        sub.setFont(UITheme.F_BODY); sub.setForeground(tm.textSec());
        hdr.add(pageTitle, BorderLayout.NORTH);
        hdr.add(sub, BorderLayout.SOUTH);

        add(hdr, BorderLayout.NORTH);

        // Center Area Wrapper
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(tm.bg());
        centerWrapper.setBorder(new EmptyBorder(0, 36, 36, 36));

        // Form Card
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(tm.card());
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(tm.border(),1,true),
            new EmptyBorder(40,40,40,40)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTHWEST;
        gc.weightx = 0.5;

        // Left Column (Col 0)
        int rLeft = 0;
        gc.gridx = 0;
        
        gc.gridy = rLeft++; gc.insets = new Insets(0,0,4,20);
        formCard.add(mkLbl("Student ID *"), gc);
        idFld = mkInput();
        gc.gridy = rLeft++; gc.insets = new Insets(0,0,2,20);
        formCard.add(idFld, gc);
        idErr = mkErrLbl();
        gc.gridy = rLeft++; gc.insets = new Insets(0,5,16,20);
        formCard.add(idErr, gc);

        gc.gridy = rLeft++; gc.insets = new Insets(0,0,4,20);
        formCard.add(mkLbl("First Name *"), gc);
        firstFld = mkInput();
        gc.gridy = rLeft++; gc.insets = new Insets(0,0,2,20);
        formCard.add(firstFld, gc);
        firstErr = mkErrLbl();
        gc.gridy = rLeft++; gc.insets = new Insets(0,5,16,20);
        formCard.add(firstErr, gc);

        gc.gridy = rLeft++; gc.insets = new Insets(0,0,4,20);
        formCard.add(mkLbl("Last Name *"), gc);
        lastFld = mkInput();
        gc.gridy = rLeft++; gc.insets = new Insets(0,0,2,20);
        formCard.add(lastFld, gc);
        lastErr = mkErrLbl();
        gc.gridy = rLeft++; gc.insets = new Insets(0,5,16,20);
        formCard.add(lastErr, gc);

        gc.gridy = rLeft++; gc.insets = new Insets(0,0,4,20);
        formCard.add(mkLbl("Age *"), gc);
        ageFld = mkInput();
        gc.gridy = rLeft++; gc.insets = new Insets(0,0,2,20);
        formCard.add(ageFld, gc);
        ageErr = mkErrLbl();
        gc.gridy = rLeft++; gc.insets = new Insets(0,5,16,20);
        formCard.add(ageErr, gc);

        gc.gridy = rLeft++; gc.insets = new Insets(0,0,4,20);
        formCard.add(mkLbl("Photo (Optional)"), gc);
        JPanel photoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        photoRow.setBackground(tm.card());
        JPanel photoBox = new JPanel(new BorderLayout());
        photoBox.setPreferredSize(new Dimension(80, 80));
        photoBox.setBackground(tm.bg());
        photoBox.setBorder(BorderFactory.createLineBorder(tm.border(), 1, true));
        JLabel noPhotoLbl = new JLabel("No photo", SwingConstants.CENTER);
        noPhotoLbl.setFont(UITheme.F_SMALL); noPhotoLbl.setForeground(tm.textSec());
        photoBox.add(noPhotoLbl, BorderLayout.CENTER);
        JButton browseBtn = UITheme.outlineBtn("Browse...", UITheme.PRIMARY);
        photoRow.add(photoBox); photoRow.add(browseBtn);
        gc.gridy = rLeft++; gc.insets = new Insets(0,0,2,20);
        formCard.add(photoRow, gc);
        gc.gridy = rLeft++; gc.insets = new Insets(0,5,16,20);
        formCard.add(mkErrLbl(), gc); // Spacer


        // Right Column (Col 1)
        int rRight = 0;
        gc.gridx = 1;

        gc.gridy = rRight++; gc.insets = new Insets(0,20,4,0);
        formCard.add(mkLbl("Email *"), gc);
        emailFld = mkInput();
        gc.gridy = rRight++; gc.insets = new Insets(0,20,2,0);
        formCard.add(emailFld, gc);
        emailErr = mkErrLbl();
        gc.gridy = rRight++; gc.insets = new Insets(0,25,16,0);
        formCard.add(emailErr, gc);

        gc.gridy = rRight++; gc.insets = new Insets(0,20,4,0);
        formCard.add(mkLbl("Department *"), gc);
        deptFld = new JComboBox<>(new String[]{"GI", "GA", "TM", "LICENCE"});
        deptFld.setFont(UITheme.F_BODY); deptFld.setForeground(ThemeManager.get().textPri());
        deptFld.setBackground(ThemeManager.get().inputBg());
        deptFld.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ThemeManager.get().inputBorder(),1,true),
            new EmptyBorder(10,13,10,13)));
        deptFld.setPreferredSize(new Dimension(0,42));
        gc.gridy = rRight++; gc.insets = new Insets(0,20,2,0);
        formCard.add(deptFld, gc);
        deptErr = mkErrLbl();
        gc.gridy = rRight++; gc.insets = new Insets(0,25,16,0);
        formCard.add(deptErr, gc);

        gc.gridy = rRight++; gc.insets = new Insets(0,20,4,0);
        formCard.add(mkLbl("Grade / GPA *"), gc);
        gpaFld = mkInput();
        gc.gridy = rRight++; gc.insets = new Insets(0,20,2,0);
        formCard.add(gpaFld, gc);
        gpaErr = mkErrLbl();
        gc.gridy = rRight++; gc.insets = new Insets(0,25,16,0);
        formCard.add(gpaErr, gc);

        gc.gridy = rRight++; gc.insets = new Insets(0,20,4,0);
        formCard.add(mkLbl("Username *"), gc);
        userFld = mkInput();
        gc.gridy = rRight++; gc.insets = new Insets(0,20,2,0);
        formCard.add(userFld, gc);
        userErr = mkErrLbl();
        gc.gridy = rRight++; gc.insets = new Insets(0,25,16,0);
        formCard.add(userErr, gc);

        gc.gridy = rRight++; gc.insets = new Insets(0,20,4,0);
        formCard.add(mkLbl("Password *"), gc);
        passFld = new JPasswordField();
        passFld.setFont(UITheme.F_BODY); passFld.setForeground(tm.textPri());
        passFld.setBackground(tm.inputBg()); passFld.setCaretColor(tm.textPri());
        passFld.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(tm.inputBorder(),1,true),
            new EmptyBorder(10,13,10,13)));
        passFld.setPreferredSize(new Dimension(0,42));
        gc.gridy = rRight++; gc.insets = new Insets(0,20,2,0);
        formCard.add(passFld, gc);
        passErr = mkErrLbl();
        gc.gridy = rRight++; gc.insets = new Insets(0,25,16,0);
        formCard.add(passErr, gc);

        // Spacer to push the UI to the top left
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.setBackground(tm.bg());
        formContainer.add(formCard, BorderLayout.NORTH);

        centerWrapper.add(formContainer, BorderLayout.CENTER);

        // Bottom Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        actions.setBackground(tm.bg());
        actions.setBorder(new EmptyBorder(24, 0, 0, 0));
        JButton saveBtn = UITheme.btn(editing==null?"Save Student":"Update Student", UITheme.ACCENT, UITheme.ACCENT_DARK);
        saveBtn.setPreferredSize(new Dimension(160, 46));
        saveBtn.addActionListener(e->doSave());
        JButton clearBtn = UITheme.outlineBtn("Reset Defaults", new Color(100,116,139));
        clearBtn.setPreferredSize(new Dimension(140, 46));
        clearBtn.addActionListener(e->clearForm());
        actions.add(clearBtn); actions.add(saveBtn);

        centerWrapper.add(actions, BorderLayout.SOUTH);

        JScrollPane sp = new JScrollPane(centerWrapper);
        sp.setBorder(null); sp.setBackground(tm.bg());
        add(sp, BorderLayout.CENTER);
        
        if (editing != null) {
            idFld.setText(editing.getId());
            idFld.setEditable(false);
            firstFld.setText(editing.getFirstName());
            lastFld.setText(editing.getLastName());
            ageFld.setText(String.valueOf(editing.getAge()));
            emailFld.setText(editing.getEmail());
            deptFld.setSelectedItem(editing.getDepartment());
            gpaFld.setText(String.valueOf(editing.getGpa()));
            userFld.setText(editing.getUsername());
            userFld.setEditable(false);
            passFld.setText(editing.getPassword());
        }
    }

    private JTextField mkInput(){
        ThemeManager tm=ThemeManager.get();
        JTextField tf=new JTextField();
        tf.setFont(UITheme.F_BODY); tf.setForeground(tm.textPri());
        tf.setBackground(tm.inputBg()); tf.setCaretColor(tm.textPri());
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(tm.inputBorder(),1,true),
            new EmptyBorder(10,13,10,13)));
        tf.setPreferredSize(new Dimension(0,42));
        return tf;
    }

    private JLabel mkLbl(String t){
        JLabel l=new JLabel(t); l.setFont(UITheme.F_BODY); l.setForeground(ThemeManager.get().textSec()); return l;
    }

    private JLabel mkErrLbl() {
        JLabel l = new JLabel(" "); l.setFont(UITheme.F_SMALL); l.setForeground(UITheme.DANGER);
        return l;
    }

    private void showErr(JLabel lbl,String msg){ lbl.setText(msg); }
    private void clearErrors(){ 
        idErr.setText(" "); firstErr.setText(" "); lastErr.setText(" "); ageErr.setText(" ");
        emailErr.setText(" "); deptErr.setText(" "); gpaErr.setText(" "); 
        userErr.setText(" "); passErr.setText(" "); 
    }

    // ── Validation & Save ─────────────────────────────────────────────────────
    private boolean validateInput(){
        boolean ok=true;
        clearErrors();

        if (idFld.getText().trim().isEmpty()) { showErr(idErr,"Student ID required."); ok=false; }
        else if (editing == null && mgr.findById(idFld.getText().trim()) != null) {
            showErr(idErr,"Student ID already exists."); ok=false;
        }

        if (firstFld.getText().trim().isEmpty()) { showErr(firstErr,"First Name required."); ok=false; }
        if (lastFld.getText().trim().isEmpty()) { showErr(lastErr,"Last Name required."); ok=false; }

        try{
            int a=Integer.parseInt(ageFld.getText().trim());
            if(a<15||a>100) { showErr(ageErr,"Age must be 15–100."); ok=false; }
        }catch(Exception e){ showErr(ageErr,"Age must be a number."); ok=false; }

        if (emailFld.getText().trim().isEmpty() || !emailFld.getText().contains("@")) { showErr(emailErr,"Valid Email required."); ok=false; }
        if (deptFld.getSelectedItem() == null || deptFld.getSelectedItem().toString().trim().isEmpty()) { showErr(deptErr,"Department required."); ok=false; }

        try{
            double g=Double.parseDouble(gpaFld.getText().trim());
            if(g<0.0||g>4.3) { showErr(gpaErr,"GPA must be 0.0–4.3."); ok=false; }
        }catch(Exception e){ showErr(gpaErr,"GPA must be a number."); ok=false; }

        String uname = userFld.getText().trim();
        if (uname.isEmpty()) { showErr(userErr,"Username required."); ok=false; }
        else {
            if (editing == null) {
                boolean exists = mgr.getAllStudents().stream()
                    .anyMatch(s -> s.getUsername().equalsIgnoreCase(uname));
                if (exists) { showErr(userErr,"Username already taken."); ok=false; }
            }
        }

        if (new String(passFld.getPassword()).trim().isEmpty()) { showErr(passErr,"Password required."); ok=false; }

        return ok;
    }

    private void doSave(){
        if (!validateInput()) return;
        
        Student s = new Student(
            idFld.getText().trim(),
            firstFld.getText().trim(),
            lastFld.getText().trim(),
            Integer.parseInt(ageFld.getText().trim()),
            emailFld.getText().trim(),
            deptFld.getSelectedItem().toString().trim(),
            Double.parseDouble(gpaFld.getText().trim()),
            userFld.getText().trim(),
            new String(passFld.getPassword()).trim()
        );
        
        if (editing!=null) {
            if (!mgr.updateStudent(s)) {
                JOptionPane.showMessageDialog(this,"Update failed.","Error",JOptionPane.ERROR_MESSAGE); return;
            }
            JOptionPane.showMessageDialog(this,"Student updated successfully!","Updated",JOptionPane.INFORMATION_MESSAGE);
        } else {
            if (!mgr.addStudent(s)) {
                JOptionPane.showMessageDialog(this,"Failed to add student.","Error",JOptionPane.ERROR_MESSAGE); return;
            }
            JOptionPane.showMessageDialog(this,"Student added successfully!","Saved",JOptionPane.INFORMATION_MESSAGE);
        }
        clearForm();
        if (onSave!=null) onSave.run();
    }

    public void prefillForEdit(Student s){
        editing=s;
        rebuild();
    }

    public void clearForm(){
        editing=null;
        rebuild();
        SwingUtilities.invokeLater(()->{ if(idFld!=null) idFld.requestFocus(); });
    }
}
