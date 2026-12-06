package solid;

import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Mat4Transl;
import transforms.Point3D;

import java.util.ArrayList;
import java.util.List;

public abstract class Solid {
    protected List<Point3D> vb = new ArrayList<>();
    protected List<Integer> ib = new ArrayList<>();
    protected int color = 0xffffff;

    protected Mat4 model = new Mat4Identity();

    public List<Point3D> getVb() {
        return vb;
    }

    public List<Integer> getIb() {
        return ib;
    }

    public Mat4 getModel() {
        return model;
    }
    public Mat4 setModel(Mat4 model) {
        this.model = model;
        return model;
    }
    public int getColor(){
        return color;
    }
    public int setColor(int color){
        this.color = color;
        return color;
    }
}
