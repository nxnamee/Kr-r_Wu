package linewu;

import java.awt.image.BufferedImage;

/** Alpha blends a source color into a BufferedImage pixel (sRGB-ish, simple linear blend in 0..1). */
public final class PixelBlender {
    private PixelBlender() {}

    public static void blend(BufferedImage img, int x, int y, ColorRGB src, double alpha01) {
        if (alpha01 <= 0.0) return;
        if (x < 0 || y < 0 || x >= img.getWidth() || y >= img.getHeight()) return;

        int dstArgb = img.getRGB(x, y);
        int da = (dstArgb >>> 24) & 0xFF;
        int dr = (dstArgb >>> 16) & 0xFF;
        int dg = (dstArgb >>> 8) & 0xFF;
        int db = (dstArgb) & 0xFF;

        double dstA = da / 255.0;
        double dstR = dr / 255.0;
        double dstG = dg / 255.0;
        double dstB = db / 255.0;

        double srcA = clamp01(alpha01);

        // Standard Porter-Duff SRC_OVER
        double outA = srcA + dstA * (1.0 - srcA);
        double outR, outG, outB;
        if (outA <= 0.0) {
            outR = outG = outB = 0.0;
        } else {
            outR = (src.r() * srcA + dstR * dstA * (1.0 - srcA)) / outA;
            outG = (src.g() * srcA + dstG * dstA * (1.0 - srcA)) / outA;
            outB = (src.b() * srcA + dstB * dstA * (1.0 - srcA)) / outA;
        }

        int a = (int) Math.round(clamp01(outA) * 255.0);
        int r = (int) Math.round(clamp01(outR) * 255.0);
        int g = (int) Math.round(clamp01(outG) * 255.0);
        int b = (int) Math.round(clamp01(outB) * 255.0);
        int outArgb = (a << 24) | (r << 16) | (g << 8) | b;
        img.setRGB(x, y, outArgb);
    }

    private static double clamp01(double x) {
        if (x < 0.0) return 0.0;
        if (x > 1.0) return 1.0;
        return x;
    }
}
