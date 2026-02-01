package massspring;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class MassSpring extends JPanel {

    static Point[][]  points      = new Point[100][100];
    static Spring[][] springsVer  = new Spring[111][111];
    static Spring[][] springsHor  = new Spring[111][111];
    static Spring[][] springsDiagDR = new Spring[111][111]; 
    static Spring[][] springsDiagDL = new Spring[111][111]; 

    static final int    WIDTH = 1000;
    static final int    HEIGHT = 700;
    static final int    N = 14;             
    static final double SPACING = 16.0;  
    static final double MASS = 1.0;
    static final double K = 140.0;           
    static final double K_DIAG = K * 0.5;    
    static final double DAMPING = 0.995;     
    static final double DT = 0.096;         
    static final double R = 4.0;          
    static final double BREAK_STRETCH = 1.7;  
    static final double REST_T = 0.25;   

    static final int ROW0 = 15;
    static final int COL_LEFT  = 14; 
    static final int COL_RIGHT = 48; 

    private final Timer timer;

    public MassSpring() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.white);

        for (int i = 0; i < 111; i++) {
            for (int j = 0; j < 111; j++) {
                springsVer[i][j]   = new Spring(K);
                springsHor[i][j]   = new Spring(K);
                springsDiagDR[i][j]= new Spring(K_DIAG);
                springsDiagDL[i][j]= new Spring(K_DIAG);
            }
        }

        buildBody(ROW0, COL_LEFT,  +80.0, 0); 
        buildBody(ROW0, COL_RIGHT, -80.0, 1); 

        wireSprings();

        timer = new Timer((int)Math.round(DT * 1000), e -> {
            stepIntegratePositions();
            resolveInterBodyCollisions();
            preCheckBreakageAllSprings();
            foreachPoint(p -> p.update(DT));
            wallBounces();
            repaint();
        });
        timer.start();
    }

    private void buildBody(int i0, int j0, double vx0, int group) {
        for (int i = i0; i < i0 + N; i++) {
            for (int j = j0; j < j0 + N; j++) {
                double x = j * SPACING;
                double y = i * SPACING;
                points[i][j] = new Point(
                        MASS, x, y,
                        vx0, 0.0,
                        0.0, 0.0,
                        springsVer[i][j], springsVer[i+1][j], 
                        springsHor[i][j], springsHor[i][j+1]  
                );
                points[i][j].group = group;
                points[i][j].r = R;
                points[i][j].ii = i; points[i][j].jj = j; 
            }
        }
    }

    private void wireSprings() {
        for (int i = 0; i < 100; i++) {
            for (int j = 0; j < 100; j++) {
                Point p = points[i][j];
                if (p == null) continue;

                if (i >= 1 && points[i-1][j] != null) {
                    Spring s = springsVer[i][j];
                    s.left  = points[i-1][j];
                    s.right = points[i][j];
                    s.breakStretch = BREAK_STRETCH;
                    s.active = true;
                    s.captureRestIfNeeded();
                } else {
                    springsVer[i][j].left = springsVer[i][j].right = p;
                    springsVer[i][j].active = false;
                }

                if (j >= 1 && points[i][j-1] != null) {
                    Spring s = springsHor[i][j];
                    s.left  = points[i][j-1];
                    s.right = points[i][j];
                    s.breakStretch = BREAK_STRETCH;
                    s.active = true;
                    s.captureRestIfNeeded();
                } else {
                    springsHor[i][j].left = springsHor[i][j].right = p;
                    springsHor[i][j].active = false;
                }

                if (i >= 1 && j >= 1 && points[i-1][j-1] != null) {
                    Spring s = springsDiagDR[i][j];
                    s.left  = points[i-1][j-1];
                    s.right = points[i][j];
                    s.breakStretch = BREAK_STRETCH;
                    s.active = true;
                    s.captureRestIfNeeded();
                } else {
                    springsDiagDR[i][j].left = springsDiagDR[i][j].right = p;
                    springsDiagDR[i][j].active = false;
                }

                if (i >= 1 && j+1 < 100 && points[i-1][j+1] != null) {
                    Spring s = springsDiagDL[i][j];
                    s.left  = points[i-1][j+1];
                    s.right = points[i][j];
                    s.breakStretch = BREAK_STRETCH;
                    s.active = true;
                    s.captureRestIfNeeded();
                } else {
                    springsDiagDL[i][j].left = springsDiagDL[i][j].right = p;
                    springsDiagDL[i][j].active = false;
                }

                if (i == 99) {
                    springsVer[i+1][j].left = springsVer[i+1][j].right = p;
                    springsVer[i+1][j].active = false;
                }
                if (j == 99) {
                    springsHor[i][j+1].left = springsHor[i][j+1].right = p;
                    springsHor[i][j+1].active = false;
                }
            }
        }
    }

    private void stepIntegratePositions() {

        foreachPoint(p -> {
            p.x += p.vX * DT;
            p.y += p.vY * DT;
        });
    }

    private void resolveInterBodyCollisions() {
        ArrayList<Point> A = new ArrayList<>();
        ArrayList<Point> B = new ArrayList<>();
        foreachPoint(p -> { if (p.group == 0) A.add(p); else if (p.group == 1) B.add(p); });

        for (Point a : A) for (Point b : B) {
            double dx = b.x - a.x, dy = b.y - a.y;
            double minD = a.r + b.r;
            double d2 = dx*dx + dy*dy;
            if (d2 < minD*minD && d2 > 1e-12) {
                double d = Math.sqrt(d2);
                double nx = dx / d, ny = dy / d;

                double pen = (minD - d) * 0.5;
                a.x -= nx * pen; a.y -= ny * pen;
                b.x += nx * pen; b.y += ny * pen;

                double rvx = b.vX - a.vX, rvy = b.vY - a.vY;
                double rvn = rvx*nx + rvy*ny;
                if (rvn < 0) {
                    double j = -(1.0 + REST_T) * rvn / (1.0/a.m + 1.0/b.m);
                    double imp = j / a.m * 0.5;
                    a.vX -= nx * imp; a.vY -= ny * imp;
                    b.vX += nx * imp; b.vY += ny * imp;
                }
            }
        }
    }

    private void preCheckBreakageAllSprings() {
        for (int i = 0; i < 111; i++) {
            for (int j = 0; j < 111; j++) {
                springsVer[i][j].preCheckBreak();
                springsHor[i][j].preCheckBreak();
                springsDiagDR[i][j].preCheckBreak();
                springsDiagDL[i][j].preCheckBreak();
            }
        }
    }


    private void wallBounces() {
        foreachPoint(p -> {
            if (p.x < p.r) { p.x = p.r; p.vX = -p.vX * REST_T; }
            if (p.x > WIDTH - p.r) { p.x = WIDTH - p.r; p.vX = -p.vX * REST_T; }
            if (p.y < p.r) { p.y = p.r; p.vY = -p.vY * REST_T; }
            if (p.y > HEIGHT - p.r) { p.y = HEIGHT - p.r; p.vY = -p.vY * REST_T; }
        });
    }


    private interface POp { void run(Point p); }
    private void foreachPoint(POp op) {
        for (int i = 0; i < 100; i++)
            for (int j = 0; j < 100; j++) {
                Point p = points[i][j];
                if (p != null) op.run(p);
            }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setStroke(new BasicStroke(1f));
        g2.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i < 111; i++) {
            for (int j = 0; j < 111; j++) {
                drawSpringLine(g2, springsVer[i][j]);
                drawSpringLine(g2, springsHor[i][j]);
                drawSpringLine(g2, springsDiagDR[i][j]);
                drawSpringLine(g2, springsDiagDL[i][j]);
            }
        }


        for (int i = 0; i < 100; i++) {
            for (int j = 0; j < 100; j++) {
                Point p = points[i][j];
                if (p == null) continue;
                g2.setColor(p.group == 0 ? new Color(200,0,0) : new Color(0,90,200));
                int px = (int)(p.x - R), py = (int)(p.y - R);
                g2.fillOval(px, py, (int)(2*R), (int)(2*R));
            }
        }

        g2.dispose();
    }

    private void drawSpringLine(Graphics2D g2, Spring s) {
        if (s == null || !s.active || s.left == null || s.right == null) return;
        g2.drawLine((int)s.left.x, (int)s.left.y, (int)s.right.x, (int)s.right.y);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("2D Spring-Mass Collision (برخورد) + Breaking");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            MassSpring panel = new MassSpring();
            f.setContentPane(panel);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
