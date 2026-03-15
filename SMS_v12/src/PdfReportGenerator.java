import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * PdfReportGenerator.java
 * Generates a professional multi-page PDF report in pure Java —
 * zero external libraries required. Uses a hand-written minimal PDF 1.4 writer.
 *
 * Pages:
 *   1 – Cover: logo, title, stats summary
 *   2+ – Student table (auto-paginated)
 *   Last – Grade statistics + bar chart
 */
public class PdfReportGenerator {

    // A4 in PDF points (72 pt = 1 inch)
    private static final int PW = 595, PH = 842;
    // Render at 1.5× for crisp text without being huge
    private static final int SC = 2, IW = PW * SC, IH = PH * SC;

    // ── Public entry point ────────────────────────────────────────────────────
    public static void generate(List<Student> students, StudentManager mgr,
                                byte[] logoData, File file) throws IOException {
        new PdfReportGenerator().run(students, mgr, logoData, file);
    }

    // ── Run ───────────────────────────────────────────────────────────────────
    private void run(List<Student> students, StudentManager mgr,
                     byte[] logoData, File file) throws IOException {

        String dateStr = new SimpleDateFormat("EEE, dd MMM yyyy  HH:mm:ss").format(new Date());

        // Render all pages to BufferedImage, then compress ONCE each
        List<byte[]> pageData = new ArrayList<>();
        pageData.add(compress(drawCoverPage(students, mgr, logoData, dateStr)));
        for (BufferedImage bi : drawTablePages(students))
            pageData.add(compress(bi));
        pageData.add(compress(drawStatsPage(students, mgr)));

        writePdf(pageData, file);
    }

    // =========================================================================
    // PAGE DRAWING
    // =========================================================================

    // ── Cover page ────────────────────────────────────────────────────────────
    private BufferedImage drawCoverPage(List<Student> students, StudentManager mgr,
                                        byte[] logoData, String dateStr) {
        BufferedImage img = blank();
        Graphics2D g = aa(img);

        // Blue header band
        g.setColor(new Color(37,99,235));
        g.fillRect(0, 0, IW, 320);

        // Decorative circles
        g.setColor(new Color(255,255,255,16));
        g.fillOval(IW-420,-150,520,520);
        g.setColor(new Color(255,255,255,9));
        g.fillOval(IW-260,-80,380,380);

        // Logo
        if (logoData != null) {
            try {
                BufferedImage logo = ImageIO.read(new ByteArrayInputStream(logoData));
                int lh=160, lw=(int)(logo.getWidth()*(double)lh/logo.getHeight());
                g.drawImage(logo, 60, 50, lw, lh, null);
            } catch (IOException ignored) {}
        }

        // School name
        g.setColor(Color.WHITE);
        g.setFont(font(Font.BOLD,26));
        g.drawString("Ecole Superieure de Technologie", 280, 110);
        g.setFont(font(Font.PLAIN,20));
        g.drawString("Sidi Bennour", 280, 148);

        // Report title
        g.setColor(new Color(37,99,235));
        g.setFont(font(Font.BOLD,58));
        centred(g,"STUDENT MANAGEMENT",IW/2,470);
        centred(g,"REPORT",IW/2,546);

        // Accent underline
        g.setColor(UITheme.ACCENT);
        g.fillRect(IW/2-130,566,260,6);

        // Date
        g.setColor(new Color(107,114,128));
        g.setFont(font(Font.PLAIN,20));
        centred(g,"Generated on  "+dateStr,IW/2,624);

        // Three stat cards
        int cW=280,cH=190,gap=24;
        int totalW=3*cW+2*gap, cx0=(IW-totalW)/2;
        statCard(g,cx0,        700,cW,cH,String.valueOf(students.size()),"Total Students", new Color(37,99,235));
        statCard(g,cx0+cW+gap, 700,cW,cH,String.valueOf(mgr.getAGradeCount()),"A-Grade Students",new Color(16,185,129));
        statCard(g,cx0+2*(cW+gap),700,cW,cH,String.format("%.2f",mgr.getAverageGpa()),"Average GPA",new Color(245,158,11));

        // Footer
        g.setColor(new Color(229,231,235));
        g.fillRect(0,IH-100,IW,1);
        g.setColor(new Color(156,163,175));
        g.setFont(font(Font.PLAIN,16));
        centred(g,"EST Sidi Bennour  •  Student Management System v2.0  •  Confidential",IW/2,IH-55);
        g.dispose();
        return img;
    }

    // ── Table pages ───────────────────────────────────────────────────────────
    private static final String[] TH  = {"ID","First Name","Last Name","Age","Email","Grade"};
    private static final int[]   TCW  = {114,180,180,76,274,96}; // px at 2×

    private List<BufferedImage> drawTablePages(List<Student> students) {
        List<BufferedImage> pages = new ArrayList<>();
        int rowH=58, hdrH=72, topY=196, botY=IH-110;
        int rpp=(botY-topY-hdrH)/rowH;
        if(rpp<1)rpp=1;
        int tp=Math.max(1,(int)Math.ceil((double)students.size()/rpp));

        int tableW=0; for(int w:TCW)tableW+=w;
        int tx=(IW-tableW)/2;

        for(int p=0;p<tp;p++){
            BufferedImage img=blank();
            Graphics2D g=aa(img);
            pageHeader(g,"Student Data Table",p+1,tp);
            int from=p*rpp, to=Math.min(from+rpp,students.size());
            tableHeader(g,tx,topY);
            for(int i=from;i<to;i++)
                tableRow(g,students.get(i),tx,topY+hdrH+(i-from)*rowH,rowH,(i-from)%2==0);
            // Bottom border
            g.setColor(new Color(229,231,235));
            g.fillRect(tx,topY+hdrH+(to-from)*rowH,tableW,2);
            pageFooter(g,p+1,tp);
            g.dispose();
            pages.add(img);
        }
        return pages;
    }

    private void tableHeader(Graphics2D g, int x, int y) {
        int tableW=0; for(int w:TCW)tableW+=w;
        g.setColor(new Color(37,99,235));
        g.fillRoundRect(x,y,tableW,72,10,10);
        g.setColor(Color.WHITE);
        g.setFont(font(Font.BOLD,20));
        int cx=x;
        for(int i=0;i<TH.length;i++){
            FontMetrics fm=g.getFontMetrics();
            g.drawString(TH[i],cx+(TCW[i]-fm.stringWidth(TH[i]))/2,y+36+fm.getAscent()/2-2);
            cx+=TCW[i];
        }
    }

    private void tableRow(Graphics2D g, Student s, int x, int y, int h, boolean even) {
        int tableW=0; for(int w:TCW)tableW+=w;
        g.setColor(even?Color.WHITE:new Color(249,250,251));
        g.fillRect(x,y,tableW,h);
        g.setColor(new Color(229,231,235));
        g.fillRect(x,y+h-1,tableW,1);

        Color gc = s.getGrade().startsWith("A")?new Color(16,185,129)
                 : s.getGrade().startsWith("B")?new Color(37,99,235)
                 : s.getGrade().startsWith("C")?new Color(245,158,11)
                 : new Color(239,68,68);

        String[] vals={s.getId(),s.getFirstName(),s.getLastName(),
                       String.valueOf(s.getAge()),s.getEmail(),s.getGrade()};

        int cx=x;
        for(int i=0;i<vals.length;i++){
            g.setFont(i==5?font(Font.BOLD,19):font(Font.PLAIN,19));
            g.setColor(i==5?gc:new Color(55,65,81));
            FontMetrics fm=g.getFontMetrics();
            String v=vals[i];
            while(fm.stringWidth(v)>TCW[i]-14 && v.length()>6) v=v.substring(0,v.length()-3)+"..";
            g.drawString(v,cx+8,y+h/2+fm.getAscent()/2-3);
            cx+=TCW[i];
        }
    }

    // ── Statistics page ───────────────────────────────────────────────────────
    private BufferedImage drawStatsPage(List<Student> students, StudentManager mgr) {
        BufferedImage img=blank(); Graphics2D g=aa(img);
        pageHeader(g,"Grade Statistics Summary",1,1);

        int y=210;
        // Bar chart
        String[] gkeys={"A","B","C","D","F"};
        Color[]  gcols={new Color(16,185,129),new Color(37,99,235),
                        new Color(245,158,11),new Color(251,146,60),new Color(239,68,68)};
        double[] gvals=new double[5];
        for(int i=0;i<5;i++) gvals[i]=mgr.countGrade(gkeys[i]);

        barChart(g,gkeys,gvals,gcols,70,y,IW-140,370,"Students per Grade Group");
        y+=410;

        // Distribution table
        g.setColor(new Color(37,99,235));
        g.setFont(font(Font.BOLD,26));
        g.drawString("Grade Distribution",70,y);
        y+=38;

        int[] cws={200,120,120,200};
        String[] ths2={"Grade Group","Students","Percentage","Progress"};
        int tW=cws[0]+cws[1]+cws[2]+cws[3];
        // Header
        g.setColor(new Color(37,99,235));
        g.fillRoundRect(70,y,tW,56,8,8);
        g.setColor(Color.WHITE);
        g.setFont(font(Font.BOLD,18));
        int cx=70;
        for(int i=0;i<ths2.length;i++){
            g.drawString(ths2[i],cx+10,y+36);
            cx+=cws[i];
        }
        y+=56;

        String[] gfull={"A+ / A / A-","B+ / B / B-","C+ / C / C-","D","F"};
        int total=students.size();
        for(int i=0;i<5;i++){
            g.setColor(i%2==0?Color.WHITE:new Color(249,250,251));
            g.fillRect(70,y,tW,52);
            g.setColor(new Color(229,231,235));
            g.fillRect(70,y+51,tW,1);

            int cnt=(int)gvals[i];
            int pct=total==0?0:(int)Math.round(gvals[i]*100/total);

            g.setFont(font(Font.BOLD,18)); g.setColor(gcols[i]);
            g.drawString(gfull[i],80,y+34);
            g.setFont(font(Font.PLAIN,18)); g.setColor(new Color(55,65,81));
            g.drawString(String.valueOf(cnt),70+cws[0]+10,y+34);
            g.drawString(pct+"%",70+cws[0]+cws[1]+10,y+34);
            // Progress bar
            int bx=70+cws[0]+cws[1]+cws[2]+10, by=y+18, bw=cws[3]-24, bh=16;
            g.setColor(new Color(229,231,235));
            g.fillRoundRect(bx,by,bw,bh,bh,bh);
            if(pct>0){g.setColor(gcols[i]);g.fillRoundRect(bx,by,(int)(bw*pct/100.0),bh,bh,bh);}
            y+=52;
        }
        g.setColor(new Color(229,231,235));
        g.fillRect(70,y,tW,2);

        pageFooter(g,1,1);
        g.dispose();
        return img;
    }

    // ── Native bar chart ──────────────────────────────────────────────────────
    private void barChart(Graphics2D g,String[] labels,double[] vals,Color[] cols,
                           int x,int y,int w,int h,String title){
        g.setColor(new Color(37,99,235)); g.setFont(font(Font.BOLD,26));
        g.drawString(title,x,y); y+=38; h-=38;

        double maxV=1; for(double v:vals)if(v>maxV)maxV=v;
        int pL=56,pB=52,cW=w-pL-16,cH=h-pB-16;

        // Grid
        g.setFont(font(Font.PLAIN,16));
        Stroke dsh=new BasicStroke(1,0,0,1,new float[]{6,4},0);
        for(int i=0;i<=5;i++){
            int gy=y+cH-cH*i/5;
            g.setColor(new Color(229,231,235)); g.setStroke(dsh);
            g.drawLine(x+pL,gy,x+pL+cW,gy); g.setStroke(new BasicStroke(1));
            g.setColor(new Color(156,163,175));
            String lbl=String.valueOf((int)(maxV*i/5));
            FontMetrics fm=g.getFontMetrics();
            g.drawString(lbl,x+pL-fm.stringWidth(lbl)-5,gy+fm.getAscent()/2);
        }
        g.setColor(new Color(229,231,235)); g.setStroke(new BasicStroke(1));
        g.fillRect(x+pL,y,2,cH); g.fillRect(x+pL,y+cH,cW,2);

        int n=labels.length,gap=28;
        int bw=Math.max(10,(cW-gap*(n+1))/n);
        int bx=x+pL+gap;
        for(int i=0;i<n;i++){
            int bH=vals[i]==0?0:Math.max(2,(int)(cH*vals[i]/maxV));
            int by=y+cH-bH;
            Color c=cols!=null&&i<cols.length?cols[i]:ChartPanel.PALETTE[i%ChartPanel.PALETTE.length];
            g.setPaint(new GradientPaint(bx,by,c,bx,by+bH,
                new Color(c.getRed(),c.getGreen(),c.getBlue(),160)));
            g.fillRoundRect(bx,by,bw,bH,8,8);
            // value
            g.setColor(c); g.setFont(font(Font.BOLD,18));
            String vs=String.valueOf((int)vals[i]);
            FontMetrics fm=g.getFontMetrics();
            g.drawString(vs,bx+(bw-fm.stringWidth(vs))/2,by-6);
            // label
            g.setColor(new Color(107,114,128)); g.setFont(font(Font.PLAIN,18));
            fm=g.getFontMetrics();
            g.drawString(labels[i],bx+(bw-fm.stringWidth(labels[i]))/2,y+cH+40);
            bx+=bw+gap;
        }
    }

    // ── Page decorations ──────────────────────────────────────────────────────
    private void pageHeader(Graphics2D g,String sec,int n,int tot){
        g.setColor(new Color(37,99,235));
        g.fillRect(0,0,IW,150);
        g.setColor(Color.WHITE); g.setFont(font(Font.BOLD,30));
        g.drawString("Student Management Report",54,64);
        g.setFont(font(Font.PLAIN,20));
        g.setColor(new Color(186,210,254));
        g.drawString(sec,54,108);
        String pg="Page "+n+" of "+tot;
        FontMetrics fm=g.getFontMetrics();
        g.drawString(pg,IW-fm.stringWidth(pg)-50,108);
    }

    private void pageFooter(Graphics2D g,int n,int tot){
        g.setColor(new Color(229,231,235));
        g.fillRect(0,IH-96,IW,1);
        g.setColor(new Color(156,163,175)); g.setFont(font(Font.PLAIN,16));
        g.drawString("EST Sidi Bennour  •  Student Management System v2.0",54,IH-50);
        String pg="Page "+n+" of "+tot;
        FontMetrics fm=g.getFontMetrics();
        g.drawString(pg,IW-fm.stringWidth(pg)-54,IH-50);
    }

    private void statCard(Graphics2D g,int x,int y,int w,int h,
                           String value,String label,Color accent){
        g.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),14));
        g.fillRoundRect(x,y,w,h,16,16);
        g.setColor(accent); g.setStroke(new BasicStroke(2.5f));
        g.drawRoundRect(x,y,w,h,16,16); g.setStroke(new BasicStroke(1));
        g.setColor(accent); g.fillRoundRect(x,y+h-8,w,8,6,6);
        g.setFont(font(Font.BOLD,44)); centred(g,value,x+w/2,y+h/2+8);
        g.setColor(new Color(107,114,128)); g.setFont(font(Font.PLAIN,17));
        centred(g,label,x+w/2,y+h-26);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static BufferedImage blank(){return new BufferedImage(IW,IH,BufferedImage.TYPE_INT_RGB);}
    private static Graphics2D aa(BufferedImage img){
        Graphics2D g=img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,     RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,        RenderingHints.VALUE_RENDER_QUALITY);
        g.setColor(Color.WHITE); g.fillRect(0,0,IW,IH);
        return g;
    }
    private static Font font(int style,int size){return new Font("Segoe UI",style,size);}
    private static void centred(Graphics2D g,String t,int cx,int y){
        FontMetrics fm=g.getFontMetrics();
        g.drawString(t,cx-fm.stringWidth(t)/2,y);
    }

    // =========================================================================
    // COMPRESSION: BufferedImage → deflated raw-RGB bytes (used in PDF stream)
    // =========================================================================
    private static byte[] compress(BufferedImage img) throws IOException {
        // Ensure TYPE_INT_RGB
        if(img.getType()!=BufferedImage.TYPE_INT_RGB){
            BufferedImage c=new BufferedImage(img.getWidth(),img.getHeight(),BufferedImage.TYPE_INT_RGB);
            c.createGraphics().drawImage(img,0,0,null); img=c;
        }
        ByteArrayOutputStream raw=new ByteArrayOutputStream(IW*IH*3);
        for(int y=0;y<img.getHeight();y++)
            for(int x=0;x<img.getWidth();x++){
                int rgb=img.getRGB(x,y);
                raw.write((rgb>>16)&0xFF);
                raw.write((rgb>>8) &0xFF);
                raw.write( rgb     &0xFF);
            }
        // Deflate
        java.util.zip.Deflater def=new java.util.zip.Deflater(java.util.zip.Deflater.BEST_SPEED);
        def.setInput(raw.toByteArray()); def.finish();
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        byte[] buf=new byte[65536];
        while(!def.finished()){int n=def.deflate(buf);out.write(buf,0,n);}
        def.end();
        return out.toByteArray();
    }

    // =========================================================================
    // MINIMAL PDF 1.4 WRITER
    // Objects:
    //   1 = Catalog  2 = Pages
    //   3..2+N       = Image XObjects
    //   3+N..2+2N    = Content streams
    //   3+2N..2+3N   = Page dictionaries
    // =========================================================================
    private void writePdf(List<byte[]> pageData, File file) throws IOException {
        int N=pageData.size();
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        // Object offsets (index = obj number)
        int[] off=new int[3+3*N+1];

        ws(out,"%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n");

        // obj 1 – Catalog
        off[1]=out.size();
        ws(out,"1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        // obj 2 – Pages (kids point to page dicts starting at 3+2N)
        StringBuilder kids=new StringBuilder("[");
        for(int i=0;i<N;i++){if(i>0)kids.append(' ');kids.append(3+2*N+i).append(" 0 R");}
        kids.append(']');
        off[2]=out.size();
        ws(out,"2 0 obj\n<< /Type /Pages /Kids "+kids+" /Count "+N+" >>\nendobj\n");

        // obj 3..2+N – Image XObjects (one per page, raw-RGB + FlateDecode)
        for(int i=0;i<N;i++){
            off[3+i]=out.size();
            byte[] d=pageData.get(i);
            ws(out,(3+i)+" 0 obj\n<< /Type /XObject /Subtype /Image"
                +" /Width "+IW+" /Height "+IH
                +" /ColorSpace /DeviceRGB /BitsPerComponent 8"
                +" /Filter /FlateDecode /Length "+d.length
                +" >>\nstream\n");
            out.write(d);
            ws(out,"\nendstream\nendobj\n");
        }

        // obj 3+N..2+2N – Content streams
        for(int i=0;i<N;i++){
            off[3+N+i]=out.size();
            // Scale image to page size and flip y (PDF y=0 is bottom)
            String cs="q "+PW+" 0 0 "+PH+" 0 0 cm /Im"+i+" Do Q";
            byte[] cb=cs.getBytes("ISO-8859-1");
            ws(out,(3+N+i)+" 0 obj\n<< /Length "+cb.length+" >>\nstream\n");
            out.write(cb);
            ws(out,"\nendstream\nendobj\n");
        }

        // obj 3+2N..2+3N – Page dictionaries
        for(int i=0;i<N;i++){
            off[3+2*N+i]=out.size();
            ws(out,(3+2*N+i)+" 0 obj\n"
                +"<< /Type /Page /Parent 2 0 R"
                +" /MediaBox [0 0 "+PW+" "+PH+"]"
                +" /Contents "+(3+N+i)+" 0 R"
                +" /Resources << /XObject << /Im"+i+" "+(3+i)+" 0 R >> >>"
                +" >>\nendobj\n");
        }

        // xref
        int xrefOff=out.size(), total=3+3*N;
        ws(out,"xref\n0 "+total+"\n");
        ws(out,"0000000000 65535 f \n");
        for(int i=1;i<total;i++) ws(out,String.format("%010d 00000 n \n",off[i]));
        ws(out,"trailer\n<< /Size "+total+" /Root 1 0 R >>\nstartxref\n"+xrefOff+"\n%%EOF\n");

        try(FileOutputStream fos=new FileOutputStream(file)){ fos.write(out.toByteArray()); }
    }

    private static void ws(OutputStream o,String s) throws IOException {
        o.write(s.getBytes("ISO-8859-1"));
    }
}
