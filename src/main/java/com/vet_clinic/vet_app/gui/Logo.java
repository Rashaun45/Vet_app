package com.vet_clinic.vet_app.gui;

import java.awt.Color;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * The clinic logo. If a file called logo.png is in src/main/resources it is used (scaled to fit);
 * otherwise a paw-print logo is drawn in the clinic colours. Every window asks this class for its icon,
 * so changing the logo in one place changes it everywhere.
 */
public final class Logo {

    private static final Color GREEN = new Color(0x8FBF9F);
    private static final Color YELLOW = new Color(0xF7E08A);
    private static final Color INK = new Color(0x2E4A3A);

    private static BufferedImage custom;
    private static boolean triedToLoad;

    private Logo() { }

    /** A square image of the logo, size x size pixels. */
    public static BufferedImage image(int size) {
        BufferedImage own = loadCustom();
        return own != null ? fit(own, size) : paw(size);
    }

    public static ImageIcon icon(int size) {
        return new ImageIcon(image(size));
    }

    /** Several sizes, so the title bar and the taskbar each pick a sharp one. */
    public static List<Image> windowIcons() {
        return List.of(image(16), image(32), image(64));
    }

    private static synchronized BufferedImage loadCustom() {
        if (!triedToLoad) {
            triedToLoad = true;
            try (InputStream in = Logo.class.getResourceAsStream("/logo.png")) {
                if (in != null) {
                    custom = ImageIO.read(in);
                }
            } catch (IOException e) {
                custom = null;       // fall back to the drawn logo
            }
        }
        return custom;
    }

    private static Graphics2D graphics(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g;
    }

    /** Scales the picture to fit inside a square, keeping its proportions. */
    private static BufferedImage fit(BufferedImage src, int size) {
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(out);
        double scale = Math.min((double) size / src.getWidth(), (double) size / src.getHeight());
        int w = Math.max(1, (int) Math.round(src.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(src.getHeight() * scale));
        g.drawImage(src, (size - w) / 2, (size - h) / 2, w, h, null);
        g.dispose();
        return out;
    }

    /** The default logo: a dark green paw print on a pastel green disc with a yellow ring. */
    private static BufferedImage paw(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(img);
        double s = size;
        double ring = Math.max(1.5, s * 0.055);

        g.setColor(YELLOW);
        g.fill(new Ellipse2D.Double(0, 0, s, s));
        g.setColor(GREEN);
        g.fill(new Ellipse2D.Double(ring, ring, s - 2 * ring, s - 2 * ring));

        g.setColor(INK);
        pad(g, s, 0.50, 0.65, 0.36, 0.28, 0);        // the big pad
        pad(g, s, 0.26, 0.46, 0.13, 0.18, -22);      // four toes
        pad(g, s, 0.41, 0.31, 0.14, 0.20, -8);
        pad(g, s, 0.59, 0.31, 0.14, 0.20, 8);
        pad(g, s, 0.74, 0.46, 0.13, 0.18, 22);
        g.dispose();
        return img;
    }

    private static void pad(Graphics2D g, double s, double cx, double cy, double w, double h, double degrees) {
        AffineTransform keep = g.getTransform();
        g.rotate(Math.toRadians(degrees), cx * s, cy * s);
        g.fill(new Ellipse2D.Double((cx - w / 2) * s, (cy - h / 2) * s, w * s, h * s));
        g.setTransform(keep);
    }
}