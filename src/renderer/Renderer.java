package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

public class Renderer {
    private int width, height;
    private LineRasterizer lineRasterizer;

    private Mat4 view, proj;

    public Renderer(int width, int height, LineRasterizer lineRasterizer, Mat4 view, Mat4 proj) {
        this.width = width;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
        this.view = view;
        this.proj = proj;
    }


    public void render(Solid solid) {

        for(int i = 0; i < solid.getIb().size() - 1; i += 2) {
            int indexA = solid.getIb().get(i);
            int indexB = solid.getIb().get(i + 1);

            Point3D pA = solid.getVb().get(indexA);
            Point3D pB = solid.getVb().get(indexB);

//            // Model space -> world space
//            pA = pA.mul(solid.getModel());
//            pB = pB.mul(solid.getModel());
//            // World space -> view space
//            pA = pA.mul(view);
//            pB = pB.mul(view);
//            // View space -> clip space
//            pA = pA.mul(proj);
//            pB = pB.mul(proj);

            // MVP
            pA = pA.mul(solid.getModel()).mul(view).mul(proj);
            pB = pB.mul(solid.getModel()).mul(view).mul(proj);

            // TODO: ořezání

            // TODO: dehomogenizace
            // pozor na dělení nulou
            // Po dehomogenizaci je vhodné zavolat point.ingoreW() a dále pracovat s instancí třídy Vec3D

            // TODO: transformace do okna obrazovky

            // TODO: rasterizace
            /*
            lineRasterizer.rasterize(
                    (int) Math.round(vA.getX()),
                    (int) Math.round(vA.getY()),
                    (int) Math.round(vB.getX()),
                    (int) Math.round(vB.getY())
            );
             */
        }
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}
