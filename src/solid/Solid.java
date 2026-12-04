package solid;

import transforms.Point3D;

import java.util.ArrayList;
import java.util.List;

public abstract class Solid {

    protected List<Point3D> vb = new ArrayList<>();
    protected List<Integer> ib = new ArrayList<>();

    public List<Point3D> getVb() {
        return vb;
    }

    public List<Integer> getIb() {
        return ib;
    }
}
