package solid;

import transforms.Point3D;

public class Cylinder extends Solid{
    public Cylinder() {
        int n = 16;

        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            vb.add(new Point3D(0.5 * Math.cos(a), 0.5 * Math.sin(a), 0));
        }

        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            vb.add(new Point3D(0.5 * Math.cos(a), 0.5 * Math.sin(a), 1));
        }
        for (int i = 0; i < n; i++) {
            int next = (i + 1) % n;

            ib.add(i);
            ib.add(next);
            ib.add(n+i);
            ib.add(next+n);
            ib.add(n+i);
            ib.add(i);
        }

    }
}
