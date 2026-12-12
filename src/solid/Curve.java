package solid;

import transforms.Point3D;

// spirála
public class Curve extends Solid {
    public Curve(int turns, int n) {
        for (int i = 0; i <= n; i++) {
            double t = (double) i / n;
            double a = 2 * Math.PI * turns * t;
            double x = 0.5 * Math.cos(a);
            double y = 0.5 * Math.sin(a);
            double z = t;
            vb.add(new Point3D(x, y, z));
        }

        for (int i = 0; i < n; i++) {
            ib.add(i);
            ib.add(i + 1);
        }
    }
}
