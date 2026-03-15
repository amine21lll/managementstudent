import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * ChartPanel.java  — Custom Java2D chart widgets (zero external libraries).
 *
 * Provides: BarChart, PieChart (donut), LineChart.
 * Wrapped by ChartPanel (card with title).
 */
public class ChartPanel extends JPanel {

    public static final Color[] PALETTE = {
        new Color(37,  99, 235), new Color(16, 185, 129),
        new Color(245,158,  11), new Color(239, 68,  68),
        new Color(139, 92, 246), new Color(236, 72, 153),
        new Color( 20,184, 166), new Color(251,146,  60),
    };

    public ChartPanel(String title, JComponent chart) {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        applyCard();
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(UITheme.tp());
        lbl.setBorder(new EmptyBorder(4,4,4,4));
        add(lbl,  BorderLayout.NORTH);
        add(chart, BorderLayout.CENTER);
        ThemeManager.get().addListener(() -> {
            applyCard(); lbl.setForeground(UITheme.tp()); repaint();
        });
    }

    private void applyCard() {
        setBackground(UITheme.card());
        setBorder(new EmptyBorder(24,28,24,28));
    }
    
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(UITheme.card());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
        g2.setColor(new Color(0,0,0,15));
        g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
        g2.dispose();
    }

    // =========================================================================
    //  BAR CHART
    // =========================================================================
    public static class BarChart extends JComponent {
        private final String[] labels;
        private final double[] values;
        private final Color[]  colors;
        private int  hoveredBar = -1;

        public BarChart(String[] labels, double[] values, Color[] colors) {
            this.labels = labels; this.values = values; this.colors = colors;
            setPreferredSize(new Dimension(280, 220));
            setOpaque(false);
            addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                public void mouseMoved(java.awt.event.MouseEvent e) {
                    int h = computeHover(e.getX(), e.getY());
                    if (h != hoveredBar) { hoveredBar = h; repaint(); }
                }
            });
            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseExited(java.awt.event.MouseEvent e) {
                    hoveredBar = -1; repaint();
                }
            });
        }

        private int computeHover(int mx, int my) {
            int n=labels.length, padL=48, padR=14, padT=16, padB=46;
            int W=getWidth()-padL-padR;
            int gap=Math.max(5,8-n);
            int barW=Math.max(8,(W-gap*(n+1))/n);
            int startX=padL+gap;
            for(int i=0;i<n;i++){
                int bX=startX+i*(barW+gap);
                if(mx>=bX && mx<=bX+barW) return i;
            }
            return -1;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2=(Graphics2D)g.create();
            rh(g2);
            ThemeManager tm=ThemeManager.get();
            int padL=48,padR=14,padT=16,padB=46;
            int W=getWidth()-padL-padR, H=getHeight()-padT-padB;
            double maxV=1; for(double v:values) if(v>maxV) maxV=v;

            // Grid
            g2.setFont(new Font("Segoe UI",Font.PLAIN,10));
            for(int i=0;i<=5;i++){
                int y=padT+H-H*i/5;
                g2.setColor(tm.border()); g2.setStroke(dash());
                g2.drawLine(padL,y,padL+W,y); g2.setStroke(solid(1));
                g2.setColor(tm.textSec());
                String s=String.valueOf((int)(maxV*i/5));
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(s,padL-fm.stringWidth(s)-4,y+fm.getAscent()/2);
            }
            g2.setColor(tm.border()); g2.setStroke(solid(1));
            g2.drawLine(padL,padT+H,padL+W,padT+H);

            int n=labels.length, gap=Math.max(5,8-n);
            int barW=Math.max(8,(W-gap*(n+1))/n), bx=padL+gap;
            for(int i=0;i<n;i++){
                int bH=values[i]==0?0:Math.max(2,(int)(H*values[i]/maxV));
                int by=padT+H-bH;
                Color c=colors!=null&&i<colors.length?colors[i]:PALETTE[i%PALETTE.length];
                boolean hov=(i==hoveredBar);
                if(hov){g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),20));g2.fillRoundRect(bx-3,by-4,barW+6,bH+4,8,8);}
                GradientPaint gp=new GradientPaint(bx,by,hov?c.brighter():c,bx,by+bH,new Color(c.getRed(),c.getGreen(),c.getBlue(),170));
                g2.setPaint(gp); g2.fillRoundRect(bx,by,barW,bH,7,7);
                g2.setColor(new Color(255,255,255,50)); if(bH>8)g2.fillRoundRect(bx,by,barW,8,7,7);
                g2.setColor(hov?c.brighter():c); g2.setFont(new Font("Segoe UI",Font.BOLD,10));
                String vs=String.valueOf((int)values[i]); FontMetrics fm=g2.getFontMetrics();
                g2.drawString(vs,bx+(barW-fm.stringWidth(vs))/2,by-3);
                g2.setColor(tm.textSec()); g2.setFont(new Font("Segoe UI",Font.PLAIN,10));
                fm=g2.getFontMetrics(); g2.drawString(labels[i],bx+(barW-fm.stringWidth(labels[i]))/2,padT+H+16);
                bx+=barW+gap;
            }
            g2.dispose();
        }
    }

    // =========================================================================
    //  PIE / DONUT CHART
    // =========================================================================
    public static class PieChart extends JComponent {
        private final String[] labels;
        private final double[] values;
        private final Color[]  colors;
        private final boolean  donut;
        private int hoveredSlice=-1;

        public PieChart(String[] labels, double[] values, Color[] colors, boolean donut) {
            this.labels=labels; this.values=values; this.colors=colors; this.donut=donut;
            setPreferredSize(new Dimension(280,220)); setOpaque(false);
            addMouseMotionListener(new java.awt.event.MouseMotionAdapter(){
                public void mouseMoved(java.awt.event.MouseEvent e){
                    int h=computeHoverSlice(e.getX(),e.getY());
                    if(h!=hoveredSlice){hoveredSlice=h;repaint();}
                }
            });
            addMouseListener(new java.awt.event.MouseAdapter(){
                public void mouseExited(java.awt.event.MouseEvent e){hoveredSlice=-1;repaint();}
            });
        }

        private int computeHoverSlice(int mx,int my){
            double total=0; for(double v:values)total+=v; if(total==0)return -1;
            int pieW=(int)(getWidth()*0.56);
            int r=Math.min(pieW,getHeight())/2-14, cx=pieW/2+4, cy=getHeight()/2;
            double dx=mx-cx, dy=my-cy;
            if(Math.sqrt(dx*dx+dy*dy)>r) return -1;
            double angle=Math.toDegrees(Math.atan2(dy,dx))+90; if(angle<0)angle+=360;
            double cur=0;
            for(int i=0;i<values.length;i++){
                double sweep=360.0*values[i]/total;
                if(angle>=cur && angle<cur+sweep) return i;
                cur+=sweep;
            }
            return -1;
        }

        @Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create(); rh(g2);
            ThemeManager tm=ThemeManager.get();
            double total=0; for(double v:values)total+=v; if(total==0){g2.dispose();return;}
            int pieW=(int)(getWidth()*0.56);
            int r=Math.min(pieW,getHeight())/2-14, cx=pieW/2+4, cy=getHeight()/2;
            int innerR=donut?(int)(r*0.50):0;
            double angle=-90;
            for(int i=0;i<values.length;i++){
                if(values[i]==0)continue;
                double sweep=360.0*values[i]/total;
                Color c=colors!=null&&i<colors.length?colors[i]:PALETTE[i%PALETTE.length];
                boolean hov=(i==hoveredSlice);
                int ri=hov?r+4:r, xi=cx-ri, yi=cy-ri;
                g2.setColor(c);
                g2.fill(new Arc2D.Double(xi,yi,ri*2,ri*2,angle,sweep,Arc2D.PIE));
                g2.setColor(tm.card()); g2.setStroke(solid(hov?3:2));
                g2.draw(new Arc2D.Double(xi,yi,ri*2,ri*2,angle,sweep,Arc2D.PIE));
                g2.setStroke(solid(1));
                if(sweep>15){
                    double midA=Math.toRadians(angle+sweep/2);
                    int lr=donut?(int)(r*0.72):(int)(r*0.62);
                    int lx=cx+(int)(lr*Math.cos(midA)), ly=cy+(int)(lr*Math.sin(midA));
                    g2.setColor(Color.WHITE); g2.setFont(new Font("Segoe UI",Font.BOLD,10));
                    String pct=Math.round(values[i]*100/total)+"%";
                    FontMetrics fm=g2.getFontMetrics();
                    g2.drawString(pct,lx-fm.stringWidth(pct)/2,ly+fm.getAscent()/2);
                }
                angle+=sweep;
            }
            if(donut){
                g2.setColor(tm.card()); g2.fillOval(cx-innerR,cy-innerR,innerR*2,innerR*2);
                g2.setColor(tm.textPri()); g2.setFont(new Font("Segoe UI",Font.BOLD,14));
                String tot=String.valueOf((int)total); FontMetrics fm=g2.getFontMetrics();
                g2.drawString(tot,cx-fm.stringWidth(tot)/2,cy+fm.getAscent()/2-6);
                g2.setColor(tm.textSec()); g2.setFont(new Font("Segoe UI",Font.PLAIN,9));
                g2.drawString("students",cx-g2.getFontMetrics().stringWidth("students")/2,cy+10);
            }
            // Legend
            int legX=pieW+8, legY=cy-(labels.length*22)/2;
            g2.setFont(new Font("Segoe UI",Font.PLAIN,11));
            for(int i=0;i<labels.length;i++){
                if(values[i]==0)continue;
                Color c=colors!=null&&i<colors.length?colors[i]:PALETTE[i%PALETTE.length];
                g2.setColor(c); g2.fillRoundRect(legX,legY+i*22,11,11,4,4);
                g2.setColor(i==hoveredSlice?tm.textPri():tm.textPri());
                g2.drawString(labels[i]+" ("+(int)values[i]+")",legX+16,legY+i*22+10);
            }
            g2.dispose();
        }
    }

    // =========================================================================
    //  LINE / AREA CHART
    // =========================================================================
    public static class LineChart extends JComponent {
        private final String[] xLabels;
        private final double[] yValues;
        private final Color    lineColor;
        private final String   seriesName;

        public LineChart(String[] xL, double[] yV, Color lc, String sn){
            this.xLabels=xL; this.yValues=yV; this.lineColor=lc; this.seriesName=sn;
            setPreferredSize(new Dimension(280,200)); setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create(); rh(g2);
            ThemeManager tm=ThemeManager.get();
            if(xLabels.length<2){g2.dispose();return;}
            int padL=46,padR=14,padT=16,padB=40;
            int W=getWidth()-padL-padR, H=getHeight()-padT-padB;
            double minV=yValues[0],maxV=yValues[0];
            for(double v:yValues){if(v<minV)minV=v;if(v>maxV)maxV=v;}
            double lo=Math.max(0,minV-0.2), hi=maxV+0.2, span=hi-lo; if(span<0.1)span=0.1;
            // Grid
            g2.setFont(new Font("Segoe UI",Font.PLAIN,10));
            for(int i=0;i<=4;i++){
                int y=padT+H-H*i/4; g2.setColor(tm.border()); g2.setStroke(dash());
                g2.drawLine(padL,y,padL+W,y); g2.setStroke(solid(1));
                g2.setColor(tm.textSec()); String s=String.format("%.1f",lo+span*i/4);
                FontMetrics fm=g2.getFontMetrics(); g2.drawString(s,padL-fm.stringWidth(s)-3,y+fm.getAscent()/2);
            }
            g2.setColor(tm.border()); g2.setStroke(solid(1)); g2.drawLine(padL,padT+H,padL+W,padT+H);
            int n=xLabels.length; int[] px=new int[n],py=new int[n];
            for(int i=0;i<n;i++){px[i]=padL+(int)(W*i/(n-1.0));py[i]=padT+H-(int)(H*(yValues[i]-lo)/span);}
            // Area
            GeneralPath area=new GeneralPath(); area.moveTo(px[0],padT+H); area.lineTo(px[0],py[0]);
            for(int i=1;i<n;i++){double cpx=(px[i-1]+px[i])/2.0;area.curveTo(cpx,py[i-1],cpx,py[i],px[i],py[i]);}
            area.lineTo(px[n-1],padT+H); area.closePath();
            g2.setPaint(new GradientPaint(0,padT,new Color(lineColor.getRed(),lineColor.getGreen(),lineColor.getBlue(),65),0,padT+H,new Color(lineColor.getRed(),lineColor.getGreen(),lineColor.getBlue(),5)));
            g2.fill(area);
            // Line
            GeneralPath line=new GeneralPath(); line.moveTo(px[0],py[0]);
            for(int i=1;i<n;i++){double cpx=(px[i-1]+px[i])/2.0;line.curveTo(cpx,py[i-1],cpx,py[i],px[i],py[i]);}
            g2.setColor(lineColor); g2.setStroke(solid(2.5f)); g2.draw(line); g2.setStroke(solid(1));
            for(int i=0;i<n;i++){
                g2.setColor(tm.card()); g2.fillOval(px[i]-5,py[i]-5,10,10);
                g2.setColor(lineColor); g2.fillOval(px[i]-3,py[i]-3,6,6);
                g2.setColor(tm.textSec()); g2.setFont(new Font("Segoe UI",Font.PLAIN,10));
                FontMetrics fm=g2.getFontMetrics(); g2.drawString(xLabels[i],px[i]-fm.stringWidth(xLabels[i])/2,padT+H+16);
            }
            g2.setColor(lineColor); g2.setFont(new Font("Segoe UI",Font.BOLD,10));
            g2.fillRoundRect(padL+W-78,padT+4,9,9,3,3);
            g2.setColor(tm.textSec()); g2.drawString(seriesName,padL+W-64,padT+13);
            g2.dispose();
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    static void rh(Graphics2D g2){
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
    }
    static Stroke dash(){return new BasicStroke(1,0,0,1,new float[]{4,3},0);}
    static Stroke solid(float w){return new BasicStroke(w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND);}
}
