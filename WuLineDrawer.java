package linewu;

import java.awt.image.BufferedImage;

/**
 * Xiaolin Wu anti-aliased line drawing with color interpolation along the segment.
 *
 * Contract:
 * - Inputs: endpoints (x0,y0)->(x1,y1) in double, colors at endpoints, target image.
 * - Output: modifies image in-place by alpha blending pixels.
 */
public final class WuLineDrawer {
    private WuLineDrawer() {}

    public static void drawLineWu(
            BufferedImage img,
            double x0, double y0, ColorRGB c0,
            double x1, double y1, ColorRGB c1
    ) {
        // Degenerate case
        if (x0 == x1 && y0 == y1) {
            PixelBlender.blend(img, (int) Math.round(x0), (int) Math.round(y0), c0, 1.0);
            return;
        }

        boolean steep = Math.abs(y1 - y0) > Math.abs(x1 - x0);
        if (steep) {
            double t;
            t = x0; x0 = y0; y0 = t;
            t = x1; x1 = y1; y1 = t;
        }

        // Ensure left-to-right
        if (x0 > x1) {
            double tx = x0; x0 = x1; x1 = tx;
            double ty = y0; y0 = y1; y1 = ty;
            ColorRGB tc = c0; c0 = c1; c1 = tc;
        }

        double dx = x1 - x0;
        double dy = y1 - y0;
        double gradient = (dx == 0.0) ? 0.0 : (dy / dx);

        // Helpers
        java.util.function.DoubleUnaryOperator fpart = (x) -> x - Math.floor(x);
        java.util.function.DoubleUnaryOperator rfpart = (x) -> 1.0 - fpart.applyAsDouble(x);

        // 1) first endpoint
        double xEnd = round(x0);
        double yEnd = y0 + gradient * (xEnd - x0);
        double xGap = rfpart.applyAsDouble(x0 + 0.5);
        int xPxl1 = (int) xEnd;
        int yPxl1 = ipart(yEnd);

        double tStart = 0.0;
        ColorRGB cStart = ColorRGB.lerp(c0, c1, tStart);
        plot(img, steep, xPxl1, yPxl1, cStart, rfpart.applyAsDouble(yEnd) * xGap);
        plot(img, steep, xPxl1, yPxl1 + 1, cStart, fpart.applyAsDouble(yEnd) * xGap);

        double intery = yEnd + gradient;

        // 2) second endpoint
        xEnd = round(x1);
        yEnd = y1 + gradient * (xEnd - x1);
        xGap = fpart.applyAsDouble(x1 + 0.5);
        int xPxl2 = (int) xEnd;
        int yPxl2 = ipart(yEnd);

        double tEnd = 1.0;
        ColorRGB cEnd = ColorRGB.lerp(c0, c1, tEnd);
        plot(img, steep, xPxl2, yPxl2, cEnd, rfpart.applyAsDouble(yEnd) * xGap);
        plot(img, steep, xPxl2, yPxl2 + 1, cEnd, fpart.applyAsDouble(yEnd) * xGap);

        // 3) main loop
        int xStart = xPxl1 + 1;
        int xStop = xPxl2 - 1;

        // Parameterize along x in the transformed space.
        // This matches classic Wu: we step integer x.
        double xSpan = (xPxl2 - xPxl1);
        if (xSpan <= 0.0) return;

        for (int x = xStart; x <= xStop; x++) {
            double t = (x - xPxl1) / xSpan; // 0..1
            ColorRGB c = ColorRGB.lerp(c0, c1, t);
            int y = ipart(intery);
            plot(img, steep, x, y, c, rfpart.applyAsDouble(intery));
            plot(img, steep, x, y + 1, c, fpart.applyAsDouble(intery));
            intery += gradient;
        }
    }

    private static void plot(BufferedImage img, boolean steep, int x, int y, ColorRGB c, double alpha) {
        if (alpha <= 0.0) return;
        if (steep) {
            PixelBlender.blend(img, y, x, c, alpha);
        } else {
            PixelBlender.blend(img, x, y, c, alpha);
        }
    }

    private static int ipart(double x) {
        return (int) Math.floor(x);
    }

    private static double round(double x) {
        return Math.floor(x + 0.5);
    }
}
