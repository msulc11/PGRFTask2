package solid;

import transforms.Point3D;

public class Ball extends Solid{
    public Ball(){
        int m = 10;
        int n = 16;

        for (int j = 0; j <= m; j++) {
            double phi = Math.PI * j / m;
            double z = 0.5 * Math.cos(phi);
            double r = 0.5 * Math.sin(phi);
            for (int i = 0; i < n; i++) {
                double a = 2 * Math.PI * i / n;
                vb.add(new Point3D(r * Math.cos(a), r * Math.sin(a), z));
            }
        }

        for (int j = 0; j <= m; j++) {
            for (int i = 0; i < n; i++) {
                int current = j * n + i;
                int next = j * n + (i + 1) % n;

                ib.add(current);
                ib.add(next);

                if (j < m) {
                    ib.add(current);
                    ib.add(current + n);
                }
            }
        }
    }
}
