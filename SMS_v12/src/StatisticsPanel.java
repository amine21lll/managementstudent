import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.*;

/**
 * StatisticsPanel.java  — Full statistics page with 3 charts + PDF export.
 */
public class StatisticsPanel extends JPanel {

    private final StudentManager mgr;

    public StatisticsPanel(StudentManager mgr) {
        this.mgr = mgr;
        setLayout(new BorderLayout());
        ThemeManager.get().addListener(this::rebuild);
        build();
    }

    private void rebuild() { removeAll(); build(); revalidate(); repaint(); }

    private void build() {
        ThemeManager tm = ThemeManager.get();
        setBackground(tm.bg());

        // Header
        JPanel hdr = new JPanel(new BorderLayout(0,4));
        hdr.setBackground(tm.bg());
        hdr.setBorder(new EmptyBorder(30,36,16,36));

        JPanel titleArea=new JPanel(new BorderLayout(0,3));
        titleArea.setBackground(tm.bg());
        JLabel title=new JLabel("Statistics & Analytics");
        title.setFont(UITheme.F_DISPLAY); title.setForeground(tm.textPri());
        JLabel sub=new JLabel("Visual overview — charts powered by Java2D, no external libraries");
        sub.setFont(UITheme.F_BODY); sub.setForeground(tm.textSec());
        titleArea.add(title,BorderLayout.NORTH); titleArea.add(sub,BorderLayout.SOUTH);
        hdr.add(titleArea,BorderLayout.CENTER);
        hdr.add(pdfButton(),BorderLayout.EAST);
        add(hdr,BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel();
        content.setBackground(tm.bg());
        content.setLayout(new BoxLayout(content,BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(0,36,36,36));

        // Stat cards row
        JPanel r1=new JPanel(new GridLayout(1,3,18,0));
        r1.setBackground(tm.bg()); r1.setMaximumSize(new Dimension(Integer.MAX_VALUE,140));
        r1.add(UITheme.statCard("S","Total Students",   String.valueOf(mgr.getTotalStudents()),UITheme.PRIMARY));
        r1.add(UITheme.statCard("A","A-Grade Students", String.valueOf(mgr.getAGradeCount()),UITheme.ACCENT));
        r1.add(UITheme.statCard("G","Average GPA",      String.format("%.2f",mgr.getAverageGpa()),UITheme.WARNING));
        content.add(r1); content.add(vsp(20));

        // Top student + avg age
        Student top=mgr.getTopStudent();
        if(top!=null){ content.add(buildInfoRow(top)); content.add(vsp(20)); }

        // Charts row 1: grade bar + grade pie
        JPanel cr1=new JPanel(new GridLayout(1,2,18,0));
        cr1.setBackground(tm.bg()); cr1.setMaximumSize(new Dimension(Integer.MAX_VALUE,300));
        cr1.add(gradeBarCard()); cr1.add(gradePieCard());
        content.add(cr1); content.add(vsp(18));

        // Charts row 2: age dist bar + GPA line
        JPanel cr2=new JPanel(new GridLayout(1,2,18,0));
        cr2.setBackground(tm.bg()); cr2.setMaximumSize(new Dimension(Integer.MAX_VALUE,290));
        cr2.add(ageBarCard()); cr2.add(gpaLineCard());
        content.add(cr2); content.add(vsp(18));

        // Grade breakdown table
        content.add(buildBreakdownTable());

        JScrollPane sp=new JScrollPane(content);
        sp.setBorder(null); sp.getViewport().setBackground(tm.bg());
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        add(sp,BorderLayout.CENTER);
    }

    // ── Info row: top student + avg age ───────────────────────────────────────
    private JPanel buildInfoRow(Student top) {
        ThemeManager tm=ThemeManager.get();
        JPanel row=new JPanel(new GridLayout(1,2,18,0));
        row.setBackground(tm.bg()); row.setMaximumSize(new Dimension(Integer.MAX_VALUE,90));

        // Top student
        JPanel tp=card();
        tp.setLayout(new BorderLayout(14,0));
        JLabel rank=new JLabel("#1",SwingConstants.CENTER);
        rank.setFont(new Font("Segoe UI",Font.BOLD,32)); rank.setForeground(UITheme.ACCENT);
        rank.setPreferredSize(new Dimension(54,54));
        JPanel info=new JPanel(new BorderLayout(0,3)); info.setBackground(tm.card());
        JLabel tag=new JLabel("TOP STUDENT"); tag.setFont(UITheme.F_SMALL_B); tag.setForeground(UITheme.ACCENT);
        JLabel nm=new JLabel(top.getFullName()); nm.setFont(UITheme.F_HEAD); nm.setForeground(tm.textPri());
        JLabel dt=new JLabel("ID: "+top.getId()+"   Grade: "+top.getGrade()+"   GPA: "+String.format("%.1f",top.getGpa()));
        dt.setFont(UITheme.F_SMALL); dt.setForeground(tm.textSec());
        info.add(tag,BorderLayout.NORTH); info.add(nm,BorderLayout.CENTER); info.add(dt,BorderLayout.SOUTH);
        tp.add(rank,BorderLayout.WEST); tp.add(info,BorderLayout.CENTER);
        row.add(tp);

        // Avg age
        JPanel ap=card(); ap.setLayout(new BorderLayout(0,4));
        JLabel atag=new JLabel("AVERAGE AGE"); atag.setFont(UITheme.F_SMALL_B); atag.setForeground(UITheme.WARNING);
        JLabel aval=new JLabel(String.format("%.1f years",mgr.getAverageAge()));
        aval.setFont(new Font("Segoe UI",Font.BOLD,26)); aval.setForeground(tm.textPri());
        JLabel asub=new JLabel("across "+mgr.getTotalStudents()+" students");
        asub.setFont(UITheme.F_SMALL); asub.setForeground(tm.textSec());
        ap.add(atag,BorderLayout.NORTH); ap.add(aval,BorderLayout.CENTER); ap.add(asub,BorderLayout.SOUTH);
        row.add(ap);

        return row;
    }

    // ── Chart builders ────────────────────────────────────────────────────────
    private ChartPanel gradeBarCard(){
        String[] lbl={"A","B","C","D","F"};
        Color[]  col={UITheme.ACCENT,UITheme.PRIMARY,UITheme.WARNING,new Color(251,146,60),UITheme.DANGER};
        double[] val=new double[5];
        for(int i=0;i<5;i++) val[i]=mgr.countGrade(lbl[i]);
        return new ChartPanel("Grade Distribution (Bar)",new ChartPanel.BarChart(lbl,val,col));
    }

    private ChartPanel gradePieCard(){
        String[] lbl={"A Grades","B Grades","C Grades","D/F Grades"};
        Color[]  col={UITheme.ACCENT,UITheme.PRIMARY,UITheme.WARNING,UITheme.DANGER};
        double[] val={mgr.countGrade("A"),mgr.countGrade("B"),mgr.countGrade("C"),mgr.countGrade("D")+mgr.countGrade("F")};
        return new ChartPanel("Grade Distribution (Donut)",new ChartPanel.PieChart(lbl,val,col,true));
    }

    private ChartPanel ageBarCard(){
        Map<String,Integer> dist=mgr.getAgeDistribution();
        String[] lbl=dist.keySet().toArray(new String[0]);
        double[] val=new double[lbl.length];
        Color[]  col={new Color(139,92,246),new Color(37,99,235),new Color(16,185,129),new Color(245,158,11)};
        int i=0; for(Map.Entry<String,Integer> e:dist.entrySet()) val[i++]=e.getValue();
        return new ChartPanel("Age Distribution",new ChartPanel.BarChart(lbl,val,col));
    }

    private ChartPanel gpaLineCard(){
        // GPA by age bucket
        String[] buckets={"<=18","19-20","21-22","23+"};
        double[][] acc=new double[4][2];
        for(Student s:mgr.getAllStudents()){
            int a=s.getAge();
            int b=a<=18?0:a<=20?1:a<=22?2:3;
            acc[b][0]+=StudentManager.gradeGpa(s.getGrade()); acc[b][1]++;
        }
        double[] val=new double[4];
        for(int i=0;i<4;i++) val[i]=acc[i][1]==0?0:acc[i][0]/acc[i][1];
        return new ChartPanel("Avg GPA by Age Group",
            new ChartPanel.LineChart(buckets,val,UITheme.PRIMARY,"Avg GPA"));
    }

    // ── Grade breakdown table ─────────────────────────────────────────────────
    private JPanel buildBreakdownTable(){
        ThemeManager tm=ThemeManager.get();
        JPanel p=card(); p.setLayout(new BorderLayout(0,14));
        JLabel title=new JLabel("Detailed Grade Breakdown");
        title.setFont(UITheme.F_HEAD); title.setForeground(tm.textPri());
        p.add(title,BorderLayout.NORTH);

        JPanel rows=new JPanel(new GridLayout(5,1,0,8));
        rows.setBackground(tm.card());
        String[] names={"A  (A+, A, A-)","B  (B+, B, B-)","C  (C+, C, C-)","D","F"};
        String[] keys ={"A","B","C","D","F"};
        Color[]  cols ={UITheme.ACCENT,UITheme.PRIMARY,UITheme.WARNING,new Color(251,146,60),UITheme.DANGER};
        int tot=mgr.getTotalStudents();
        for(int i=0;i<5;i++){
            int cnt=mgr.countGrade(keys[i]);
            rows.add(bRow(names[i],cnt,tot==0?0:(double)cnt/tot,cols[i]));
        }
        p.add(rows,BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,220));
        return p;
    }

    private JPanel bRow(String lbl,int cnt,double pct,Color color){
        ThemeManager tm=ThemeManager.get();
        JPanel row=new JPanel(new BorderLayout(10,0));
        row.setBackground(tm.card());
        JLabel l=new JLabel(lbl); l.setFont(UITheme.F_BODY); l.setForeground(tm.textSec());
        l.setPreferredSize(new Dimension(138,0)); row.add(l,BorderLayout.WEST);
        JPanel track=new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g){
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int h=12,y=(getHeight()-h)/2;
                g2.setColor(tm.border()); g2.fillRoundRect(0,y,getWidth(),h,h,h);
                int fw=(int)(getWidth()*pct);
                if(fw>0){g2.setColor(color);g2.fillRoundRect(0,y,fw,h,h,h);}
                g2.dispose();
            }
        };
        track.setOpaque(false); row.add(track,BorderLayout.CENTER);
        JLabel c=new JLabel(cnt+"  ("+Math.round(pct*100)+"%)");
        c.setFont(UITheme.F_SMALL); c.setForeground(color);
        c.setPreferredSize(new Dimension(70,0)); c.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(c,BorderLayout.EAST); return row;
    }

    // ── PDF button ────────────────────────────────────────────────────────────
    private JButton pdfButton(){
        JButton btn=UITheme.btn("Generate PDF Report",UITheme.DANGER,UITheme.DANGER_DARK);
        btn.addActionListener(e->generatePdf());
        return btn;
    }

    private void generatePdf(){
        JFileChooser fc=new JFileChooser();
        fc.setSelectedFile(new File("StudentReport.pdf"));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files","pdf"));
        JFrame parent=(JFrame)SwingUtilities.getWindowAncestor(this);
        if(fc.showSaveDialog(parent)!=JFileChooser.APPROVE_OPTION) return;
        File f=fc.getSelectedFile();
        if(!f.getName().toLowerCase().endsWith(".pdf")) f=new File(f.getPath()+".pdf");
        final File out=f;

        JDialog prog=new JDialog(parent,"Generating PDF...",true);
        JPanel pp=new JPanel(new BorderLayout(0,12));
        pp.setBorder(new EmptyBorder(24,32,24,32)); pp.setBackground(Color.WHITE);
        JLabel msg=new JLabel("Building report, please wait...",SwingConstants.CENTER);
        msg.setFont(UITheme.F_BODY);
        JProgressBar bar=new JProgressBar(); bar.setIndeterminate(true);
        bar.setPreferredSize(new Dimension(280,6));
        pp.add(msg,BorderLayout.NORTH); pp.add(bar,BorderLayout.CENTER);
        prog.setContentPane(pp); prog.setSize(360,110);
        prog.setLocationRelativeTo(parent);
        prog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        SwingWorker<Void,Void> worker=new SwingWorker<Void,Void>(){
            String error;
            @Override protected Void doInBackground(){
                try{
                    byte[] logo=LogoLoader.getLogoRawBytes();
                    PdfReportGenerator.generate(mgr.getAllStudents(),mgr,logo,out);
                    ActivityLog.get().log(ActivityLog.Type.EXPORT,"PDF report generated: "+out.getName());
                }catch(Exception ex){error=ex.getMessage()!=null?ex.getMessage():ex.getClass().getSimpleName();}
                return null;
            }
            @Override protected void done(){
                prog.dispose();
                if(error!=null){JOptionPane.showMessageDialog(parent,"PDF failed:\n"+error,"Error",JOptionPane.ERROR_MESSAGE);}
                else{
                    int c=JOptionPane.showConfirmDialog(parent,"PDF saved!\n\n"+out.getAbsolutePath()+"\n\nOpen folder?","PDF Generated",JOptionPane.YES_NO_OPTION,JOptionPane.INFORMATION_MESSAGE);
                    if(c==JOptionPane.YES_OPTION){try{Desktop.getDesktop().open(out.getParentFile());}catch(Exception ignored){}}
                }
            }
        };
        worker.execute(); prog.setVisible(true);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JPanel card(){
        ThemeManager tm=ThemeManager.get();
        JPanel p=new JPanel();
        p.setBackground(tm.card());
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(tm.border(),1,true),
            new EmptyBorder(18,22,18,22)));
        return p;
    }
    private Component vsp(int h){
        JPanel g=new JPanel(); g.setOpaque(false);
        g.setMaximumSize(new Dimension(Integer.MAX_VALUE,h));
        g.setPreferredSize(new Dimension(0,h)); return g;
    }
}
