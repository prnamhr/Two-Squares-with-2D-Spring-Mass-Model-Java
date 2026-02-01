package massspring;

public class Point {

    double m;
    double x, y;
    double aX, aY;
    double vX, vY;
    double fX, fY;
    Spring up, down, left, right;

    int group = 0;
    double r = 4.0;
    int ii = -1, jj = -1; 

    public Point(double m, double x, double y, double vX, double vY, double fX, double fY,
                 Spring up, Spring down, Spring left, Spring right) {
        this.m = m;
        this.x = x;
        this.y = y;
        this.vX = vX;
        this.vY = vY;
        this.fX = fX;
        this.fY = fY;
        this.aX = fX / m;
        this.aY = fY / m;
        this.up = up;
        this.down = down;
        this.left = left;
        this.right = right;
    }

    public void move(double time) { x += vX * time; y += vY * time; }

    public void update(double time) {
        double fx = 0.0, fy = 0.0;

        if (left  != null && left.active)  { fx += left.getForceX();  fy += left.getForceY();  } // right end
        if (right != null && right.active) { fx -= right.getForceX(); fy -= right.getForceY(); } // left end
        if (up    != null && up.active)    { fx += up.getForceX();    fy += up.getForceY();    } // right end (vertical)
        if (down  != null && down.active)  { fx -= down.getForceX();  fy -= down.getForceY();  } // left end (vertical)

        Spring s;

        s = safeDiag(MassSpring.springsDiagDR, ii, jj);
        if (s != null && s.active) { fx += s.getForceX(); fy += s.getForceY(); }
        if (ii + 1 < 100 && jj + 1 < 100) {
            s = safeDiag(MassSpring.springsDiagDR, ii + 1, jj + 1);
            if (s != null && s.active) { fx -= s.getForceX(); fy -= s.getForceY(); }
        }

        s = safeDiag(MassSpring.springsDiagDL, ii, jj);
        if (s != null && s.active) { fx += s.getForceX(); fy += s.getForceY(); } 
        if (ii + 1 < 100 && jj - 1 >= 0) {
            s = safeDiag(MassSpring.springsDiagDL, ii + 1, jj - 1);
            if (s != null && s.active) { fx -= s.getForceX(); fy -= s.getForceY(); }
        }


        fX = fx; fY = fy;
        aX = fX / m; aY = fY / m;

        vX = (vX + aX * time) * MassSpring.DAMPING;
        vY = (vY + aY * time) * MassSpring.DAMPING;
    }

    private Spring safeDiag(Spring[][] arr, int i, int j) {
        if (i < 0 || j < 0 || i >= arr.length || j >= arr[i].length) return null;
        return arr[i][j];
    }
}
