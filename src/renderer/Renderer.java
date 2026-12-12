package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

import java.util.Optional;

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
        lineRasterizer.setColor(solid.getColor());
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

            // Ořezání
            if (pA.getX() > pA.getW() && pB.getX() > pB.getW()) continue;
            if (pA.getX() < -pA.getW() && pB.getX() < -pB.getW()) continue;
            if (pA.getY() > pA.getW() && pB.getY() > pB.getW()) continue;
            if (pA.getY() < -pA.getW() && pB.getY() < -pB.getW()) continue;
            if (pA.getZ() < 0 && pB.getZ() < 0) continue;
            if (pA.getZ() > pA.getW() && pB.getZ() > pB.getW()) continue;

            // Dehomogenizace
            Optional<Vec3D> dehomogA = pA.dehomog();
            if (dehomogA.isEmpty()) {
                continue;
            }
            Vec3D vA = dehomogA.get();
            Optional<Vec3D> dehomogB = pB.dehomog();
            if (dehomogB.isEmpty()) {
                continue;
            }
            Vec3D vB = dehomogB.get();

            // Transformace do okna obrazovky
            double xA = (vA.getX() + 1) / 2 * (width - 1);
            double yA = (-vA.getY() + 1) / 2 * (height - 1);
            double xB = (vB.getX() + 1) / 2 * (width - 1);
            double yB = (-vB.getY() + 1) / 2 * (height - 1);

            // Rasterizace
            lineRasterizer.rasterize((int) Math.round(xA),(int) Math.round(yA) ,(int) Math.round(xB),(int) Math.round(yB));
        }
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}
