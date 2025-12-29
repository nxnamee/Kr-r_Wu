package linewu;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public final class Demo {
    public static void main(String[] args) throws Exception {
        int w = 800;
        int h = 500;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        // background: opaque dark
        fill(img, 0xFF111418);

        // Some example lines
        WuLineDrawer.drawLineWu(img, 50, 50, ColorRGB.from255(255, 60, 60), 750, 80, ColorRGB.from255(60, 200, 255));
        WuLineDrawer.drawLineWu(img, 60, 450, ColorRGB.from255(255, 255, 80), 760, 120, ColorRGB.from255(180, 80, 255));
        WuLineDrawer.drawLineWu(img, 400, 30, ColorRGB.from255(120, 255, 120), 420, 470, ColorRGB.from255(255, 120, 120));
        WuLineDrawer.drawLineWu(img, 50, 250, ColorRGB.from255(255, 120, 20), 750, 250, ColorRGB.from255(20, 220, 120));

        File outDir = new File("out");
        //noinspection ResultOfMethodCallIgnored
        outDir.mkdirs();

        File out = new File(outDir, "wu_demo.png");
        ImageIO.write(img, "png", out);
        System.out.println("Wrote: " + out.getAbsolutePath());
    }

    private static void fill(BufferedImage img, int argb) {
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                img.setRGB(x, y, argb);
            }
        }
    }
}
