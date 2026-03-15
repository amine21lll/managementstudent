import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;

/**
 * ViewStudentsPanel.java  — JTable view of all students.
 *
 * Features:
 *   • Live search filter
 *   • Sortable columns
 *   • Row hover highlight
 *   • Circular photo preview when row selected
 *   • Edit + Delete with confirmation
 *   • CSV export with activity log
 *   • Colour-coded grade cells
 */
public class ViewStudentsPanel extends JPanel {

    private final StudentManager  mgr;
    private final Runnable        onEdit;
    private       AddStudentPanel addPanel;

    private static final String[] COLS = {"ID","First Name","Last Name","Age","Email","Grade","Enrolled","Actions"};

    private DefaultTableModel            model;
    private JTable                       table;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField                   searchFld;
    private JLabel                       countLbl;
    private JLabel                       photoLbl;
    private int                          hovRow = -1;
    private boolean                      readOnly = false;

    public ViewStudentsPanel(StudentManager mgr, Runnable onEdit) {
        this.mgr = mgr; this.onEdit = onEdit;
        setLayout(new BorderLayout());
        ThemeManager.get().addListener(this::refresh);
        mgr.addChangeListener(this::refresh);
        build();
    }

    public void setAddPanel(AddStudentPanel ap) { this.addPanel = ap; }
    public void setReadOnly(boolean ro) { this.readOnly = ro; }

    private void build() {
        ThemeManager tm = ThemeManager.get();
        setBackground(tm.bg());

        // ── Header ────────────────────────────────────────────────────────────
        JPanel hdr = new JPanel(new BorderLayout(0,6));
        hdr.setBackground(tm.bg());
        hdr.setBorder(new EmptyBorder(30,36,12,36));

        JPanel titleArea = new JPanel(new BorderLayout(0,3));
        titleArea.setBackground(tm.bg());
        JLabel title = new JLabel("Student Records");
        title.setFont(UITheme.F_DISPLAY); title.setForeground(tm.textPri());
        JLabel sub = new JLabel("Click column header to sort. Double-click row to edit.");
        sub.setFont(UITheme.F_SMALL); sub.setForeground(tm.textSec());
        titleArea.add(title, BorderLayout.NORTH);
        titleArea.add(sub,   BorderLayout.SOUTH);
        hdr.add(titleArea, BorderLayout.WEST);

        // Search + actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        actions.setBackground(tm.bg());
        actions.setBorder(new EmptyBorder(20,0,0,0));

        countLbl = new JLabel();
        countLbl.setFont(UITheme.F_SMALL); countLbl.setForeground(tm.textSec());
        actions.add(countLbl);

        searchFld = new JTextField(22);
        searchFld.setFont(UITheme.F_BODY);
        searchFld.setForeground(tm.textMuted());
        searchFld.setBackground(tm.inputBg());
        searchFld.setCaretColor(tm.textPri());
        searchFld.setText("Search students...");
        searchFld.setPreferredSize(new Dimension(0,38));
        searchFld.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(tm.inputBorder(),1,true),
            new EmptyBorder(7,14,7,14)));
        searchFld.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if(searchFld.getText().equals("Search students...")) {
                    searchFld.setText("");
                    searchFld.setForeground(tm.textPri());
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if(searchFld.getText().isEmpty()) {
                    searchFld.setText("Search students...");
                    searchFld.setForeground(tm.textMuted());
                }
            }
        });
        searchFld.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){ if(!searchFld.getText().equals("Search students...")) doFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e){ if(!searchFld.getText().equals("Search students...")) doFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e){ if(!searchFld.getText().equals("Search students...")) doFilter(); }
        });

        JButton exportBtn = UITheme.outlineBtn("Export CSV", UITheme.ACCENT);
        exportBtn.addActionListener(e->exportCSV());
        actions.add(countLbl); actions.add(Box.createHorizontalStrut(10));
        actions.add(searchFld); actions.add(exportBtn);
        hdr.add(actions, BorderLayout.EAST);
        add(hdr, BorderLayout.NORTH);

        // ── Table model ───────────────────────────────────────────────────────
        model = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return c == 7; }
            public Class<?> getColumnClass(int c) {
                return c==3 ? Integer.class : String.class;
            }
        };

        table = new JTable(model);
        table.setFont(UITheme.F_TD);
        table.setRowHeight(54);
        table.setShowVerticalLines(false);
        table.setGridColor(tm.border());
        table.setSelectionBackground(tm.tableSel());
        table.setSelectionForeground(tm.tableSelfg());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setIntercellSpacing(new Dimension(0,0));
        table.setBackground(tm.card());
        table.setForeground(tm.textPri());

        // Header
        JTableHeader th = table.getTableHeader();
        th.setFont(UITheme.F_TH);
        th.setBackground(tm.isDark()?new Color(30,41,59):new Color(248,250,252));
        th.setForeground(tm.textSec());
        th.setBorder(new MatteBorder(0,0,2,0,tm.border()));
        th.setPreferredSize(new Dimension(0,42));
        th.setReorderingAllowed(false);

        // Hover tracking
        table.addMouseMotionListener(new MouseMotionAdapter(){
            public void mouseMoved(MouseEvent e){
                int r=table.rowAtPoint(e.getPoint());
                if(r!=hovRow){hovRow=r;table.repaint();}
            }
        });
        table.addMouseListener(new MouseAdapter(){
            public void mouseExited(MouseEvent e){hovRow=-1;table.repaint();}
            public void mouseClicked(MouseEvent e){
                if(e.getClickCount()==2){
                    int r = table.rowAtPoint(e.getPoint());
                    if(r>=0){
                        Student s = (Student)model.getValueAt(table.convertRowIndexToModel(r), 7);
                        doEdit(s);
                    }
                }
            }
        });

        // Cell renderer
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,
                    boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(t,v,sel,foc,row,col);
                setBorder(new EmptyBorder(0,14,0,14));
                if(!sel){
                    if(row==hovRow) setBackground(tm.tableHov());
                    else setBackground(row%2==0?tm.card():tm.tableAlt());
                    setForeground(tm.textPri());
                    if(col==5){    // Grade column
                        String g=v!=null?v.toString():"";
                        setFont(UITheme.F_TH);
                        setForeground(g.startsWith("A")?UITheme.ACCENT:g.startsWith("B")?UITheme.PRIMARY:g.startsWith("C")?UITheme.WARNING:UITheme.DANGER);
                    } else if(col==6){ // Enrolled date
                        setFont(UITheme.F_SMALL); setForeground(tm.textSec());
                    } else {
                        setFont(UITheme.F_TD);
                    }
                } else {
                    setFont(col==5?UITheme.F_TH:UITheme.F_TD);
                }
                return this;
            }
        };
        for(int i=0;i<COLS.length-1;i++) table.getColumnModel().getColumn(i).setCellRenderer(renderer);

        // Actions column
        table.getColumnModel().getColumn(7).setCellRenderer(actionsRenderer());
        table.getColumnModel().getColumn(7).setCellEditor(actionsEditor());

        // Column widths
        int[] widths={72,120,120,55,190,62,110,180};
        for(int i=0;i<widths.length;i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        table.getSelectionModel().addListSelectionListener(e->{ if(!e.getValueIsAdjusting()) updatePhoto(); });

        // Photo panel
        photoLbl = new JLabel("",SwingConstants.CENTER){
            @Override protected void paintComponent(Graphics g){
                if(getIcon()!=null){
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setClip(new java.awt.geom.Ellipse2D.Double(8,8,getWidth()-16,getWidth()-16));
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        photoLbl.setFont(UITheme.F_SMALL); photoLbl.setForeground(tm.textSec());
        photoLbl.setPreferredSize(new Dimension(112,0));
        photoLbl.setVerticalAlignment(SwingConstants.TOP);
        photoLbl.setBackground(tm.card()); photoLbl.setOpaque(true);
        photoLbl.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0,1,0,0,tm.border()),
            new EmptyBorder(16,10,10,10)));
        photoLbl.setText("<html><center><br><br>Select<br>a row</center></html>");

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(tm.border(),1));
        scroll.getViewport().setBackground(tm.card());

        JPanel tableArea = new JPanel(new BorderLayout());
        tableArea.setBackground(tm.bg());
        tableArea.setBorder(new EmptyBorder(0,36,20,36));
        tableArea.add(scroll,   BorderLayout.CENTER);
        tableArea.add(photoLbl, BorderLayout.EAST);
        add(tableArea, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        SwingUtilities.invokeLater(()->{
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");
            model.setRowCount(0);
            for(Student s : mgr.getAllStudents())
                model.addRow(new Object[]{
                    s.getId(), s.getFirstName(), s.getLastName(), s.getAge(),
                    s.getEmail(), s.getGrade(),
                    s.getEnrolledAt()>0 ? sdf.format(new java.util.Date(s.getEnrolledAt())) : "",
                    s
                });
            updateCount();
        });
    }

    private TableCellRenderer actionsRenderer() {
        return (t,v,sel,foc,row,col) -> {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
            p.setBackground(row==hovRow ? ThemeManager.get().tableHov() : row%2==0 ? ThemeManager.get().card() : ThemeManager.get().tableAlt());
            if (sel) p.setBackground(ThemeManager.get().tableSel());
            
            JButton eb = UITheme.smallActionBtn("Edit", UITheme.PRIMARY);
            JButton db = UITheme.smallActionBtn("Delete", UITheme.DANGER);
            eb.setToolTipText("Modify student information");
            db.setToolTipText("Remove student record");
            
            p.add(eb); p.add(db);
            return p;
        };
    }

    private TableCellEditor actionsEditor() {
        return new DefaultCellEditor(new JTextField()) {
            private JPanel p;
            private Student s;
            @Override public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int row, int col) {
                s = (Student) v;
                p = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
                p.setBackground(ThemeManager.get().tableSel());
                JButton edit = UITheme.smallActionBtn("Edit", UITheme.PRIMARY);
                JButton del = UITheme.smallActionBtn("Delete", UITheme.DANGER);
                edit.setToolTipText("Modify student information");
                del.setToolTipText("Remove student record");
                edit.addActionListener(e -> { fireEditingStopped(); doEdit(s); });
                del.addActionListener(e -> { fireEditingStopped(); doDelete(s); });
                p.add(edit); p.add(del);
                return p;
            }
            @Override public Object getCellEditorValue() { return s; }
        };
    }

    private void doEdit(Student s){
        if(readOnly){JOptionPane.showMessageDialog(this,"You do not have permission to edit students.","Access Denied",JOptionPane.WARNING_MESSAGE);return;}
        if(addPanel!=null) addPanel.prefillForEdit(s);
        if(onEdit!=null) onEdit.run();
    }

    private void doDelete(Student s){
        if(readOnly){JOptionPane.showMessageDialog(this,"You do not have permission to delete students.","Access Denied",JOptionPane.WARNING_MESSAGE);return;}
        int ok=JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete student: "+s.getFullName()+"?\n" +
            "This will permanently erase their academic records and login account.",
            "Confirm Deletion",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
        if(ok==JOptionPane.YES_OPTION){
            mgr.deleteStudent(s.getId());
            UITheme.toast(SwingUtilities.getWindowAncestor(this), "Student record deleted", UITheme.DANGER, 2000);
            refresh();
        }
    }

    private void doFilter(){
        String t=searchFld.getText().trim();
        sorter.setRowFilter(t.isEmpty()?null:RowFilter.regexFilter("(?i)"+t));
        updateCount();
    }

    private void updateCount(){
        countLbl.setText(table.getRowCount()+" / "+mgr.getTotalStudents()+" students");
    }

    private void updatePhoto(){
        int vr=table.getSelectedRow();
        if(vr<0){photoLbl.setIcon(null);photoLbl.setText("<html><center>No<br>selection</center></html>");return;}
        String id=(String)model.getValueAt(table.convertRowIndexToModel(vr),0);
        Student s=mgr.findById(id);
        if(s!=null&&s.hasPhoto()){
            Image sc=new ImageIcon(s.getPhotoData()).getImage().getScaledInstance(92,92,Image.SCALE_SMOOTH);
            photoLbl.setIcon(new ImageIcon(sc)); photoLbl.setText("");
        } else {
            photoLbl.setIcon(null);
            photoLbl.setText("<html><center>No<br>photo</center></html>");
        }
    }


    private void exportCSV(){
        JFileChooser fc=new JFileChooser();
        fc.setSelectedFile(new File("students_"+new SimpleDateFormat("yyyyMMdd").format(new java.util.Date())+".csv"));
        fc.setFileFilter(new FileNameExtensionFilter("CSV Files","csv"));
        if(fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        File f=fc.getSelectedFile();
        if(!f.getName().endsWith(".csv")) f=new File(f.getPath()+".csv");
        try(PrintWriter pw=new PrintWriter(new FileWriter(f))){
            pw.println("ID,First Name,Last Name,Age,Email,Grade,GPA,Enrolled");
            SimpleDateFormat sdf=new SimpleDateFormat("dd/MM/yyyy");
            for(Student s:mgr.getAllStudents())
                pw.printf("%s,%s,%s,%d,%s,%s,%.2f,%s%n",
                    s.getId(),s.getFirstName(),s.getLastName(),s.getAge(),
                    s.getEmail(),s.getGrade(),s.getGpa(),
                    s.getEnrolledAt()>0?sdf.format(new java.util.Date(s.getEnrolledAt())):"");
            ActivityLog.get().log(ActivityLog.Type.EXPORT,"Exported "+mgr.getTotalStudents()+" students to CSV");
            JOptionPane.showMessageDialog(this,
                "Exported "+mgr.getTotalStudents()+" students to:\n"+f.getAbsolutePath(),
                "Export Complete",JOptionPane.INFORMATION_MESSAGE);
        }catch(IOException ex){
            JOptionPane.showMessageDialog(this,"Export failed: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void noSel(){
        JOptionPane.showMessageDialog(this,"Please select a student first.","No Selection",JOptionPane.INFORMATION_MESSAGE);
    }
}
