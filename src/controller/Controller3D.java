package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.*;
import transforms.*;
import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class Controller3D {
    private final Panel panel;
    // Rasterizers
    private LineRasterizer lineRasterizer;
    // Renderers
    private Renderer renderer;
    // Solids
    private Solid arrow;
    private Solid pyramid;
    private Solid cylinder;
    private Solid axisX = new Axis((new Point3D(1, 0, 0)), 0xff0000);
    private Solid axisY = new Axis((new Point3D(0, 1, 0)), 0x00ff00);
    private Solid axisZ = new Axis((new Point3D(0, 0, 1)), 0x0000ff);
    //camera + projekce
    private Camera camera;
    private Mat4 persp;
    private Mat4 ortho;
    private boolean isPersp = true;

    private int oldX, oldY;

    private List<Solid> solids = new ArrayList<>();
    private int active = 0;

    //režim + osa dl;e které budeme rotovat nebo posouvat
    private String mode = "transform";
    private char axis = 'x';
    public Controller3D(Panel panel) {
        this.panel = panel;

        // vytvořím kameru
        camera = new Camera()
                .withPosition(new Vec3D(0.2, -1.5, 1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-23))
                .withFirstPerson(true);

        // vytvořím perspekční matici
        persp = new Mat4PerspRH(
                Math.toRadians(90),
                panel.getRaster().getHeight() / (double) panel.getRaster().getWidth(),
                0.1,
                100
                );

        // vytvořím pravoúhlou matici: šířka a výška záběru ve scéně (poměr 4:3 jako okno), zn, zf
        ortho = new Mat4OrthoRH(4, 3, 0.1, 100);

        // Rasterizers
        lineRasterizer = new LineRasterizerGraphics(panel.getRaster());
        // Renderer
        renderer = new Renderer(
                panel.getRaster().getWidth(),
                panel.getRaster().getHeight(),
                lineRasterizer,
                camera.getViewMatrix(),
                persp
        );

        // Solids
        pyramid = new Pyramid();
        cylinder = new Cylinder();
        cylinder.setModel(new Mat4Transl(1.5, 0, 0));
        solids.add(pyramid);
        solids.add(cylinder);
        initListeners();

        drawScene();
    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                oldY = e.getY();
                oldX = e.getX();
            }

        });

        panel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int dx = oldX - e.getX();
                int dy = oldY - e.getY();

                camera = camera.addAzimuth(dx * 0.005);
                camera = camera.addZenith(dy * 0.005 );
                oldX = e.getX();
                oldY = e.getY();

                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_W){
                   camera =  camera.forward(0.1) ;
                }
                if (e.getKeyCode() == KeyEvent.VK_S){
                    camera =  camera.backward(0.1) ;
                }
                if (e.getKeyCode() == KeyEvent.VK_D){
                    camera =  camera.right(0.1) ;
                }
                if (e.getKeyCode() == KeyEvent.VK_A){
                    camera =  camera.left(0.1) ;
                }
                if (e.getKeyCode() == KeyEvent.VK_SHIFT){
                    camera =  camera.up(0.1) ;
                }
                if (e.getKeyCode() == KeyEvent.VK_CONTROL){
                    camera =  camera.down(0.1) ;
                }
                if (e.getKeyCode() == KeyEvent.VK_Q){
                    camera =  camera.addAzimuth(0.05) ;
                }
                if (e.getKeyCode() == KeyEvent.VK_E){
                    camera =  camera.addAzimuth(-0.05) ;
                }
                if (e.getKeyCode() == KeyEvent.VK_P){
                    isPersp = !isPersp;
                    if (isPersp) {
                        renderer.setProj(persp);
                    } else {
                        renderer.setProj(ortho);
                    }
                }
                //přechod mezi aktivnimi objekty
                if (e.getKeyCode() == KeyEvent.VK_G)
                {
                    active++;
                    if (active == solids.size()){
                        active = 0;
                    }
                }
                if (e.getKeyCode() == KeyEvent.VK_H)
                {
                   active = 0;
                }
                if (e.getKeyCode() == KeyEvent.VK_J)
                {
                  active = 1;
                }
                if (e.getKeyCode() == KeyEvent.VK_K)
                {
                  active = 2;
                }
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    mode = "rotate";
                }
                if (e.getKeyCode() == KeyEvent.VK_T) {
                    mode = "transform";
                }
                if (e.getKeyCode() == KeyEvent.VK_X) {
                    axis = 'x';
                }
                if (e.getKeyCode() == KeyEvent.VK_Y) {
                    axis = 'y';
                }
                if (e.getKeyCode() == KeyEvent.VK_Z) {
                    axis = 'z';
                }
                if (e.getKeyCode() == KeyEvent.VK_N) {
                    transformActive(-0.1);
                }
                if (e.getKeyCode() == KeyEvent.VK_M) {
                    transformActive(0.1);
                }
                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });
    }
    private void transformActive(double step) {
        Solid solid = solids.get(active);

        if (mode.equals("transform")) {
            Mat4 t;
            if (axis == 'x') {
                t = new Mat4Transl(step, 0, 0);
            } else if (axis == 'y') {
                t = new Mat4Transl(0, step, 0);
            } else {
                t = new Mat4Transl(0, 0, step);
            }
            solid.setModel(solid.getModel().mul(t));
        }

        if (mode.equals( "rotate")) {
            Mat4 t;
            if (axis == 'x') {
                t = new Mat4RotX(step);
            } else if (axis == 'y') {
                t = new Mat4RotY(step);
            } else {
                t = new Mat4RotZ(step);
            }
            solid.setModel(t.mul(solid.getModel()));
        }
    }

    private void drawScene() {
        panel.getRaster().clear();
        renderer.render(axisY);
        renderer.render(axisX);
        renderer.render(axisZ);

        for (int i = 0; i < solids.size(); i++) {
            Solid solid = solids.get(i);
            if (i == active) {
                solid.setColor(0xffff00);
            } else {
                solid.setColor(0xffffff);
            }
            renderer.render(solid);
        }

        panel.repaint();
    }
}
