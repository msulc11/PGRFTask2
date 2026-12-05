package solid;

import transforms.Point3D;

public class Axis extends Solid{
    public Axis(Point3D end, int color){
        vb.add(new Point3D(0, 0, 0));
        vb.add((end));
        ib.add(0);
        ib.add(1);
        this.color= color;
    }
}
