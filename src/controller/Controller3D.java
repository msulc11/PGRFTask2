package controller;

import raster.RasterBufferedImage;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.*;
import transforms.*;
import view.Panel;

import java.awt.*;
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
    private Solid ball;
    private Solid curve;
    private int turns = 3;
    private int n = 100;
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

    //režim + osa dle které budeme rotovat nebo posouvat
    private String mode = "transform";
    private char axis = 'x';

    private boolean napoveda = true;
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
        ball = new Ball();
        ball.setModel(new Mat4Transl(-1.5, 0,0.5));
        cylinder.setModel(new Mat4Transl(1.5, 0, 0));
        solids.add(pyramid);
        solids.add(cylinder);
        solids.add(ball);
        curve = new Curve(turns, n);
        curve.setModel(new Mat4Transl(0.8, 1.5, 0));
        solids.add(curve);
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
                switch (e.getKeyCode()) {

                    case KeyEvent.VK_W       -> camera = camera.forward(0.1);
                    case KeyEvent.VK_S       -> camera = camera.backward(0.1);
                    case KeyEvent.VK_A       -> camera = camera.left(0.1);
                    case KeyEvent.VK_D       -> camera = camera.right(0.1);
                    case KeyEvent.VK_SHIFT   -> camera = camera.up(0.1);
                    case KeyEvent.VK_CONTROL -> camera = camera.down(0.1);
                    case KeyEvent.VK_Q       -> camera = camera.addAzimuth(0.05);
                    case KeyEvent.VK_E       -> camera = camera.addAzimuth(-0.05);

                    case KeyEvent.VK_P -> {
                        isPersp = !isPersp;
                        if (isPersp) {
                            renderer.setProj(persp);
                        } else {
                            renderer.setProj(ortho);
                        }
                    }


                    case KeyEvent.VK_G ->{
                        active++;
                        if (active == solids.size()) {
                            active = 0;
                        }
                    }
                    case KeyEvent.VK_H -> active = 0;
                    case KeyEvent.VK_J -> active = 1;
                    case KeyEvent.VK_K -> active = 2;
                    case KeyEvent.VK_L -> active = 3;

                    case KeyEvent.VK_1 -> {
                        turns--;
                        if (turns < 1) {
                            turns = 1;
                        }
                        Solid newCurve = new Curve(turns, n);
                        newCurve.setModel(curve.getModel());
                        solids.set(solids.indexOf(curve), newCurve);
                        curve = newCurve;
                    }
                    case KeyEvent.VK_2 -> {
                        turns++;
                        Solid newCurve = new Curve(turns, n);
                        newCurve.setModel(curve.getModel());
                        solids.set(solids.indexOf(curve), newCurve);
                        curve = newCurve;
                    }
                    case KeyEvent.VK_3 -> {
                        n -= 5;
                        if (n < 5) {
                            n = 5;
                        }
                        Solid newCurve = new Curve(turns, n);
                        newCurve.setModel(curve.getModel());
                        solids.set(solids.indexOf(curve), newCurve);
                        curve = newCurve;
                    }
                    case KeyEvent.VK_4 -> {
                        n += 5;
                        Solid newCurve = new Curve(turns, n);
                        newCurve.setModel(curve.getModel());
                        solids.set(solids.indexOf(curve), newCurve);
                        curve = newCurve;
                    }

                    case KeyEvent.VK_R -> mode = "rotate";
                    case KeyEvent.VK_T -> mode = "transform";
                    case KeyEvent.VK_U -> mode = "scale";
                    case KeyEvent.VK_X -> axis = 'x';
                    case KeyEvent.VK_Y -> axis = 'y';
                    case KeyEvent.VK_Z -> axis = 'z';

                    case KeyEvent.VK_N -> transformActive(-0.1, 0.9);
                    case KeyEvent.VK_M -> transformActive(0.1, 1.1);

                    case KeyEvent.VK_F1 -> napoveda = !napoveda;
                }
                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });
    }
    private void transformActive(double step, double scale) {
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
        if (mode.equals( "scale")) {
            Mat4 t;
            t = new Mat4Scale(scale);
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

        if (napoveda) {
            Graphics g = ((RasterBufferedImage) panel.getRaster()).getImage().getGraphics();
            g.setColor(Color.WHITE);

            String[] lines = {
                    "F1 - nápověda zap/vyp",
                    "WSADQE - pohyb kamery",
                    "Shift/Ctrl - nahoru dolu kamera",
                    "RTU - Rotace/Transformace/scale mod",
                    "XYZ - osa dle které chceme rotovat nebo posouvat",
                    "NM - rotování posouvání doprava doleva",
                    "P - perspektivni nebo otrho zobrazeni",
                    "G - cyklení přepinani aktivniho telesa",
                    "H - pyramida",
                    "j - valec",
                    "k - koule",
                    "L - spirála",
                    "1/2 - spirála: méně/více otáček",
                    "3/4 - spirála: přesnost"
            };

            for (int i = 0; i < lines.length; i++) {
                g.drawString(lines[i], 10, 20 + i * 16);
            }
        }

        Graphics g = ((RasterBufferedImage) panel.getRaster()).getImage().getGraphics();
        g.setColor(Color.YELLOW);
        switch (mode) {
            case "rotate" ->  g.drawString("Režim: Rotace ", 500, 20);
            case "transform" ->  g.drawString("Režim: Transformace ", 500, 20);
            case "scale" ->  g.drawString("Režim: Scale", 500, 20);
        }
        switch (axis) {
            case 'x' -> g.drawString("Osa: X ", 500, 40);
            case 'y' -> g.drawString("Osa: Y ", 500, 40);
            case 'z' -> g.drawString("Osa: Z ", 500, 40);
        }
        g.drawString("Spirála: otáčky " + turns + ", úseček " + n, 500, 60);
        panel.repaint();
    }
}
