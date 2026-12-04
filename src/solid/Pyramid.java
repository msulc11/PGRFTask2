package solid;

import transforms.Point3D;

public class Pyramid extends Solid{
    public Pyramid(){
        vb.add(new Point3D(-0.5, -0.5, 0));
        vb.add(new Point3D(0.5, -0.5, 0));
        vb.add(new Point3D(0.5, 0.5, 0));
        vb.add(new Point3D(-0.5, 0.5, 0));
        vb.add(new Point3D(0, 0, 1));

        ib.add(0);
        ib.add(1);

        ib.add(1);
        ib.add(2);

        ib.add(0);
        ib.add(4);

        ib.add(1);
        ib.add(4);

        ib.add(2);
        ib.add(4);

        ib.add(3);
        ib.add(4);

        ib.add(3);
        ib.add(0);

        ib.add(3);
        ib.add(2);
    }
}
