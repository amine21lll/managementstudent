import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;

/**
 * ImportDialog.java  — Import students from a CSV file.
 *
 * Expected CSV format (first row = header, ignored):
 *   Name, Age, Department, GPA, Username, Password
 *
 * Shows a preview table before importing.
 * Skips duplicates and invalid rows with inline feedback.
 */
public class ImportDialog extends JDialog {

    private final StudentManager mgr;
    private final Runnable       onImport;

    private java.util.List<Student> preview = new ArrayList<>();
    private DefaultTableModel previewModel;
    private JLabel statusLbl;
    private JButton importBtn;

    public ImportDialog(Frame parent, StudentManager mgr, Runnable onImport) {
        super(parent, "Import Students from CSV", true);
        this.mgr = mgr; this.onImport = onImport;
        setSize(760, 560);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        build();
    }

    private void build() {
        ThemeManager tm = ThemeManager.get();
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(tm.bg());
        setContentPane(root);

        // ── Header ────────────────────────────────────────────────────────────
        JPanel hdr = new JPanel(new BorderLayout(0,6));
        hdr.setBackground(tm.card());
        hdr.setBorder(new EmptyBorder(20,24,20,24));
        JLabel title = new JLabel("Import Students from CSV");
        title.setFont(UITheme.F_TITLE); title.setForeground(tm.textPri());
        JLabel hint = new JLabel("Expected columns: Name, Age, Department, GPA, Username, Password");
        hint.setFont(UITheme.F_SMALL); hint.setForeground(tm.textSec());
        hdr.add(title, BorderLayout.NORTH); hdr.add(hint, BorderLayout.SOUTH);
        root.add(hdr, BorderLayout.NORTH);

        // ── Center: template + preview table ─────────────────────────────────
        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setBackground(tm.bg());
        center.setBorder(new EmptyBorder(16, 20, 8, 20));

        // Action row
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actionRow.setBackground(tm.bg());
        JButton browseBtn = UITheme.btn("Browse CSV File...", UITheme.PRIMARY, UITheme.PRIMARY_DARK);
        browseBtn.addActionListener(e -> browseFile());
        JButton templateBtn = UITheme.outlineBtn("Download Template", UITheme.ACCENT);
        templateBtn.addActionListener(e -> downloadTemplate());
        statusLbl = new JLabel("No file selected.");
        statusLbl.setFont(UITheme.F_SMALL); statusLbl.setForeground(tm.textSec());
        actionRow.add(browseBtn); actionRow.add(templateBtn); actionRow.add(statusLbl);
        center.add(actionRow, BorderLayout.NORTH);

        // Preview table
        previewModel = new DefaultTableModel(new String[]{"","Name","Age","Department","GPA","Username","Password","Status"},0){
            public boolean isCellEditable(int r, int c){ return false; }
        };
        JTable previewTable = new JTable(previewModel);
        previewTable.setFont(UITheme.F_TD);
        previewTable.setRowHeight(36);
        previewTable.setBackground(tm.card());
        previewTable.setForeground(tm.textPri());
        previewTable.setShowVerticalLines(false);
        previewTable.setGridColor(tm.border());
        previewTable.getTableHeader().setFont(UITheme.F_TH);
        previewTable.getTableHeader().setBackground(tm.isDark()?new Color(30,41,59):new Color(248,250,252));
        previewTable.getTableHeader().setForeground(tm.textSec());
        previewTable.setSelectionBackground(tm.tableSel());

        // Status column renderer (coloured)
        previewTable.getColumnModel().getColumn(0).setMaxWidth(26);
        previewTable.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(t,v,s,f,r,c);
                String st=v!=null?v.toString():"";
                setForeground(st.equals("OK")?UITheme.ACCENT:st.startsWith("Skip")?UITheme.WARNING:UITheme.DANGER);
                setFont(UITheme.F_SMALL_B);
                return this;
            }
        });
        // Row number column
        previewTable.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(t,v,s,f,r,c);
                setFont(UITheme.F_SMALL); setForeground(ThemeManager.get().textSec());
                setHorizontalAlignment(SwingConstants.CENTER); return this;
            }
        });

        JScrollPane sp = new JScrollPane(previewTable);
        sp.setBorder(BorderFactory.createLineBorder(tm.border(),1));
        sp.getViewport().setBackground(tm.card());
        center.add(sp, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        // ── Footer ────────────────────────────────────────────────────────────
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(tm.bg());
        footer.setBorder(new EmptyBorder(10,20,16,20));

        JLabel countLbl = new JLabel("Select a CSV file to preview.");
        countLbl.setFont(UITheme.F_SMALL); countLbl.setForeground(tm.textSec());
        footer.add(countLbl, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        btns.setBackground(tm.bg());
        importBtn = UITheme.btn("Import Students", UITheme.ACCENT, UITheme.ACCENT_DARK);
        importBtn.setEnabled(false);
        importBtn.addActionListener(e -> doImport(countLbl));
        JButton cancelBtn = UITheme.outlineBtn("Cancel", new Color(100,116,139));
        cancelBtn.addActionListener(e -> dispose());
        btns.add(cancelBtn); btns.add(importBtn);
        footer.add(btns, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);
    }

    private void browseFile() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("CSV Files","csv","txt"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        loadCsv(fc.getSelectedFile());
    }

    private void loadCsv(File f) {
        preview.clear();
        previewModel.setRowCount(0);
        int ok=0, skip=0, err=0;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line; int rowNum=0;
            while ((line=br.readLine()) != null) {
                rowNum++;
                if (rowNum==1) { // skip header
                    if (line.toLowerCase().contains("id")) continue;
                }
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)",-1);
                if (parts.length < 6) {
                    previewModel.addRow(new Object[]{rowNum,"","","","","","","Error: need 6 columns"});
                    err++; continue;
                }
                String name   = clean(parts[0]);
                String ageS   = clean(parts[1]);
                String dept   = clean(parts[2]);
                String gpaS   = clean(parts[3]);
                String user   = clean(parts[4]);
                String pass   = clean(parts[5]);

                String status;
                Student candidate = null;
                if (name.isEmpty()||user.isEmpty()||pass.isEmpty()) {
                    status = "Error: missing fields"; err++;
                } else if (mgr.getAllStudents().stream().anyMatch(st -> st.getUsername().equalsIgnoreCase(user))) {
                    status = "Skip: Username exists"; skip++;
                } else {
                    try {
                        int age = Integer.parseInt(ageS);
                        double gpa = Double.parseDouble(gpaS);
                        if (age<5||age>120) throw new NumberFormatException();
                        candidate = new Student("U"+rowNum, name, "", age, user+"@mail.com", dept, gpa, user, pass);
                        status = "OK"; ok++;
                    } catch (NumberFormatException e) {
                        status = "Error: invalid number"; err++;
                    }
                }
                if (candidate != null) preview.add(candidate);
                previewModel.addRow(new Object[]{rowNum,name,ageS,dept,gpaS,user,"***",status});
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,"Cannot read file: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
            return;
        }

        statusLbl.setText(f.getName() + " loaded");
        importBtn.setEnabled(!preview.isEmpty());
    }

    private void doImport(JLabel countLbl) {
        int imported=0;
        for (Student s : preview) {
            if (mgr.addStudent(s)) imported++;
        }
        ActivityLog.get().log(ActivityLog.Type.EXPORT,"Imported "+imported+" students from CSV");
        if (onImport!=null) onImport.run();
        JOptionPane.showMessageDialog(this,"Successfully imported "+imported+" student(s).",
            "Import Complete",JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    private void downloadTemplate() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("students_template.csv"));
        fc.setFileFilter(new FileNameExtensionFilter("CSV Files","csv"));
        if (fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().endsWith(".csv")) f = new File(f.getPath()+".csv");
        try (PrintWriter pw = new PrintWriter(new FileWriter(f))) {
            pw.println("Name,Age,Department,GPA,Username,Password");
            pw.println("Mohammed Alami,21,Computer Science,3.5,malami,123456");
            pw.println("Fatima Bensouda,20,Math,3.8,fbensouda,123456");
            pw.println("Youssef Tazi,22,Physics,2.9,ytazi,123456");
            JOptionPane.showMessageDialog(this,"Template saved to:\n"+f.getAbsolutePath(),
                "Template Saved",JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String clean(String s) {
        if (s==null) return "";
        return s.trim().replaceAll("^\"|\"$","");
    }
}
