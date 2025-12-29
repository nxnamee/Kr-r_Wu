package linewu;

/** Simple immutable RGB color with components in [0..1]. */
public record ColorRGB(double r, double g, double b) {
    public ColorRGB {
        r = clamp01(r);
        g = clamp01(g);
        b = clamp01(b);
    }

    public static ColorRGB from255(int r, int g, int b) {
        return new ColorRGB(r / 255.0, g / 255.0, b / 255.0);
    }

    public static ColorRGB lerp(ColorRGB a, ColorRGB b, double t) {
        t = clamp01(t);
        return new ColorRGB(
                a.r + (b.r - a.r) * t,
                a.g + (b.g - a.g) * t,
                a.b + (b.b - a.b) * t
        );
    }

    public int toArgb255(double alpha01) {
        int a = (int) Math.round(clamp01(alpha01) * 255.0);
        int rr = (int) Math.round(clamp01(r) * 255.0);
        int gg = (int) Math.round(clamp01(g) * 255.0);
        int bb = (int) Math.round(clamp01(b) * 255.0);
        return (a << 24) | (rr << 16) | (gg << 8) | bb;
    }

    private static double clamp01(double x) {
        if (x < 0.0) return 0.0;
        if (x > 1.0) return 1.0;
        return x;
    }
}
