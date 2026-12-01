import com.badlogic.gdx.math.Interpolation;

public class Noise2D {

    // we're making this something you instance so that we can memoize corners at some point
    // plus configure settings like celSize and seed I guess
    public Noise2D() {
    }

    public double perlin2D(double x, double y) {

        final double celSize = 16;

        double[] dots = { 0, 0, 0, 0 };

        int celX = (int) Math.floor(x / celSize);
        int celY = (int) Math.floor(y / celSize);

        // for each corner of the cel this pixel belongs to, get the dot product between the random
        // vector determined by that corner's position and the vector from that corner to this pixel
        for (int i = 0; i < 4; i++) {

            int newCelX = celX + i % 2;
            int newCelY = celY + (i < 2 ? 0 : 1);

            double randomAngle = Math.sin(newCelX * 12.9898 + newCelY * 78.233) * 43758.5453123;
            randomAngle -= Math.floor(randomAngle);
            randomAngle *= Math.PI * 2.0;
        
            dots[i] = Math.cos(randomAngle) * (x / celSize - newCelX)
                    + Math.sin(randomAngle) * (y / celSize - newCelY);
        }

        // with all four dot products, interpolate them in 2D. that's the value!
        // Interpolation.smooth.apply(start, end, progress)
        x %= celSize;
        y %= celSize;

        if (x < 0)
            x += celSize;
        if (y < 0)
            y += celSize;

        double sx = fade(x / celSize);
        double sy = fade(y / celSize);

        double nx0 = lerp(dots[0], dots[1], sx);
        double nx1 = lerp(dots[2], dots[3], sx);

        return lerp(nx0, nx1, sy);
    }

    private static double fade(double t) {
        return t * t * (3 - 2 * t);
    }

    private static double lerp(double a, double b, double t) {
        return a + (-a + b) * t;
    }
}