package massspring;

public class Spring {
    double k;
    Point left;
    Point right;

    double L0 = -1.0;      
    double breakStretch = 1.7;
    boolean active = false;

    public Spring(double k, Point left, Point right) {
        this.k = k;
        this.left = left;
        this.right = right;
        this.active = (left != null && right != null);
    }

    public Spring(double k) {
        this.k = k;
    }

    void captureRestIfNeeded() {
        if (L0 > 0 || left == null || right == null) return;
        double dx = right.x - left.x, dy = right.y - left.y;
        double d = Math.sqrt(dx*dx + dy*dy);
        L0 = (d > 1e-12) ? d : 1.0;
    }

    void preCheckBreak() {
        if (!active || left == null || right == null) return;
        if (L0 <= 0) captureRestIfNeeded();
        double dx = right.x - left.x, dy = right.y - left.y;
        double d2 = dx*dx + dy*dy;
        if (d2 < 1e-12) return;
        double d = Math.sqrt(d2);
        if (d > breakStretch * L0) active = false;
    }

    public double getForceX() {
        if (!active || left == null || right == null) return 0.0;
        double dx = right.x - left.x, dy = right.y - left.y;
        double d2 = dx*dx + dy*dy;
        if (d2 < 1e-12) return 0.0;
        double d = Math.sqrt(d2);
        if (L0 <= 0) L0 = d; 
        double stretch = d - L0;
        double f = -k * stretch; 
        double nx = dx / d;
        return f * nx;
    }

    public double getForceY() {
        if (!active || left == null || right == null) return 0.0;
        double dx = right.x - left.x, dy = right.y - left.y;
        double d2 = dx*dx + dy*dy;
        if (d2 < 1e-12) return 0.0;
        double d = Math.sqrt(d2);
        if (L0 <= 0) L0 = d;
        double stretch = d - L0;
        double f = -k * stretch;
        double ny = dy / d;
        return f * ny;
    }
}
