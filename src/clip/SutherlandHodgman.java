package clip;

import model.Edge;
import model.Point2D;
import model.Polygon;

public class SutherlandHodgman {

    public Polygon clip(Polygon subject, Polygon clipper) {
        // orientace ořezávacího polygonu: při opačném pořadí vrcholů se prohodí strana "uvnitř"
        double sign = area(clipper) > 0 ? 1 : -1;

        // 1. kopie ořezávaného polygonu, ať se nepřepíše ten nakreslený
        Polygon output = new Polygon();
        for (int i = 0; i < subject.getSize(); i++)
            output.addPoint(subject.getPoint(i));

        // 2. postupně ořezávám každou hranou ořezávacího polygonu
        for (int i = 0; i < clipper.getSize(); i++) {
            Point2D a = clipper.getPoint(i);
            Point2D b = clipper.getPoint((i + 1) % clipper.getSize());

            // výsledek předchozí hrany je vstupem pro tuhle hranu
            Polygon input = output;
            output = new Polygon();

            Edge clipEdge = new Edge(a, b);

            for (int j = 0; j < input.getSize(); j++) {
                // hrana ořezávaného polygonu z S (předchozí bod) do E (aktuální bod)
                Point2D e = input.getPoint(j);
                Point2D s = input.getPoint((j - 1 + input.getSize()) % input.getSize());

                boolean sInside = sign * clipEdge.sideDecide(s) >= 0;
                boolean eInside = sign * clipEdge.sideDecide(e) >= 0;

                if (sInside && eInside) {
                    // uvnitř -> uvnitř: přidám E
                    output.addPoint(e);
                } else if (sInside && !eInside) {
                    // uvnitř -> ven: přidám průsečík
                    output.addPoint(intersection(s, e, clipEdge));
                } else if (!sInside && eInside) {
                    // venku -> dovnitř: přidám průsečík a E
                    output.addPoint(intersection(s, e, clipEdge));
                    output.addPoint(e);
                }
                // venku -> venku: nepřidám nic
            }
        }

        return output;
    }

    // průsečík úsečky S-E s přímkou ořezávací hrany
    private Point2D intersection(Point2D s, Point2D e, Edge clipEdge) {
        double dS = clipEdge.sideDecide(s);
        double dE = clipEdge.sideDecide(e);

        // t říká, v jaké části cesty z S do E leží průsečík (0 = v S, 1 = v E)
        double t = dS / (dS - dE);

        int x = (int) Math.round(s.getX() + t * (e.getX() - s.getX()));
        int y = (int) Math.round(s.getY() + t * (e.getY() - s.getY()));
        return new Point2D(x, y);

    }

    private double area(Polygon p) {
        double sum = 0;
        for (int i = 0; i < p.getSize(); i++) {
            Point2D a = p.getPoint(i);
            Point2D b = p.getPoint((i + 1) % p.getSize());
            sum += a.getX() * b.getY() - b.getX() * a.getY();
        }
        return sum / 2;
    }
}
