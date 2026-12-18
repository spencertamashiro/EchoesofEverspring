package dev.echoesofeverspring.world.voidworld;

import dev.echoesofeverspring.client.voidworld.VoidPalette;
import dev.echoesofeverspring.client.voidworld.floor.RippleField;
import dev.echoesofeverspring.client.voidworld.floor.VoidFloorRenderer;
import dev.echoesofeverspring.client.voidworld.sky.BlackHole;
import dev.echoesofeverspring.client.voidworld.sky.SkyDome;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The textures come from tools/make_textures.py; these check they still fit the code that draws them. */
class TexturesTest {
    private static BufferedImage image(String name) throws IOException {
        Path path = DimensionDataTest.resources().resolve("assets/voidworld/textures/" + name);
        BufferedImage image = ImageIO.read(path.toFile());
        assertTrue(image != null, () -> "unreadable " + path);
        return image;
    }

    @Test
    void sizesMatchTheRenderer() throws IOException {
        for (SkyDome.Face face : SkyDome.FACES) {
            BufferedImage img = image("environment/sky_" + face.name() + ".png");
            assertEquals(SkyDome.FACE_TEXELS, img.getWidth());
            assertEquals(SkyDome.FACE_TEXELS, img.getHeight());
        }
        assertSize(image("environment/horizon_band.png"), SkyDome.FACE_TEXELS * 4, 128);
        assertSize(image("environment/black_hole_shadow.png"), BlackHole.COLUMNS, BlackHole.ROWS);
        assertSize(image("environment/black_hole_glow.png"), BlackHole.COLUMNS * BlackHole.ATLAS_COLUMNS,
                BlackHole.ROWS * BlackHole.ATLAS_ROWS);
        assertSize(image("environment/ripple.png"), 48 * RippleField.FRAMES, 48);
        assertSize(image("environment/contact_shadow.png"), 16, 16);
        assertSize(image("environment/floor_glints.png"), 64 * VoidFloorRenderer.GLINT_GRID, 64 * VoidFloorRenderer.GLINT_GRID);
        assertEquals(VoidFloorRenderer.GLINT_FRAMES, VoidFloorRenderer.GLINT_GRID * VoidFloorRenderer.GLINT_GRID);
        assertSize(image("block/void_floor.png"), 16, 16);
        assertSize(image("item/void_floor.png"), 16, 16);
    }

    private static void assertSize(BufferedImage img, int w, int h) {
        assertEquals(w, img.getWidth());
        assertEquals(h, img.getHeight());
    }

    /** The band's rows are in tan-space over exactly the half-angle the renderer's cylinder uses. */
    @Test
    void bandAngularPixelsMatchTheDome() throws IOException {
        BufferedImage band = image("environment/horizon_band.png");
        double degreesPerColumn = 360.0 / band.getWidth();
        double domeDegreesPerTexel = 90.0 / SkyDome.FACE_TEXELS;
        assertEquals(domeDegreesPerTexel, degreesPerColumn, 1e-9);
    }

    /**
     * Seams: just across every cube edge, the neighbouring face must continue the picture. Each edge is compared in
     * 16-texel runs (averaging out the dither) against a line of texels a few rows inside the same face. With the
     * right face table every edge scores under 2; a mirrored, rotated or swapped face scores over 14. (Checked by hand
     * against the darkened sky: east/west, north/south, up/down and north/east swapped, the up face turned, the north
     * face mirrored.)
     */
    @Test
    void cubeFacesMeetWithoutSeams() throws IOException {
        Map<String, BufferedImage> faces = new HashMap<>();
        for (SkyDome.Face f : SkyDome.FACES) faces.put(f.name(), image("environment/sky_" + f.name() + ".png"));
        int n = SkyDome.FACE_TEXELS, run = 16;
        for (SkyDome.Face face : SkyDome.FACES) {
            BufferedImage img = faces.get(face.name());
            for (int edge = 0; edge < 4; edge++) {
                boolean fixedA = edge < 2;
                float sign = edge % 2 == 0 ? 1 : -1;
                double seam = 0, interior = 0;
                for (int start = 0; start < n; start += run) {
                    double[] onSum = new double[3], acrossSum = new double[3], insideSum = new double[3];
                    for (int i = start; i < start + run; i++) {
                        float t = (i + 0.5F) / n * 2 - 1;
                        float[] on = coords(fixedA, sign * (1 - 1F / n), t);
                        float[] inside = coords(fixedA, sign * (1 - 9F / n), t);
                        float[] across = coords(fixedA, sign * (1 + 1F / n), t);
                        add(onSum, texel(img, on[0], on[1]));
                        add(insideSum, texel(img, inside[0], inside[1]));
                        add(acrossSum, sampleDirection(faces, face.direction(across[0], across[1])));
                    }
                    seam += distance(onSum, acrossSum) / run;
                    interior += distance(onSum, insideSum) / run;
                }
                double runs = n / (double) run, excess = (seam - interior) / runs;
                String where = face.name() + " edge " + edge;
                assertTrue(excess < 6, () -> "seam at " + where + ": " + excess);
            }
        }
    }

    private static void add(double[] sum, int rgb) {
        sum[0] += (rgb >> 16) & 0xFF;
        sum[1] += (rgb >> 8) & 0xFF;
        sum[2] += rgb & 0xFF;
    }

    private static double distance(double[] a, double[] b) {
        return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) + Math.abs(a[2] - b[2]);
    }

    private static float[] coords(boolean fixedA, float fixed, float running) {
        return fixedA ? new float[]{fixed, running} : new float[]{running, fixed};
    }

    private static int sampleDirection(Map<String, BufferedImage> faces, Vector3f d) {
        for (SkyDome.Face f : SkyDome.FACES) {
            float along = d.dot(f.forward());
            if (along <= 0) continue;
            Vector3f p = new Vector3f(d).div(along);
            float a = p.dot(f.right()), b = -p.dot(f.up());
            if (Math.abs(a) <= 1 && Math.abs(b) <= 1) return texel(faces.get(f.name()), a, b);
        }
        throw new AssertionError("direction on no face: " + d);
    }

    private static int texel(BufferedImage img, float a, float b) {
        int n = img.getWidth();
        int col = Math.min(n - 1, Math.max(0, (int) ((a + 1) / 2 * n)));
        int row = Math.min(n - 1, Math.max(0, (int) ((b + 1) / 2 * n)));
        return img.getRGB(col, row);
    }

    /** At the horizon the dome is the mist colour, which is also the fog colour, so fogged geometry melts into it. */
    @Test
    void horizonIsTheFogColour() throws IOException {
        BufferedImage north = image("environment/sky_north.png");
        int n = SkyDome.FACE_TEXELS;
        long r = 0, g = 0, b = 0;
        int count = 0;
        for (int col = 0; col < n; col++) {
            for (int row = n / 2 - 2; row < n / 2; row++) {
                int c = north.getRGB(col, row);
                r += (c >> 16) & 0xFF;
                g += (c >> 8) & 0xFF;
                b += c & 0xFF;
                count++;
            }
        }
        int mist = VoidPalette.MIST;
        double dr = r / (double) count - ((mist >> 16) & 0xFF), dg = g / (double) count - ((mist >> 8) & 0xFF),
                db = b / (double) count - (mist & 0xFF);
        double off = Math.sqrt(dr * dr + dg * dg + db * db);
        assertTrue(off < 5, () -> "horizon is " + off + " away from the fog colour");
    }

    /**
     * The shadow must sit where BlackHole says the hole is, read back through the renderer's own column and row
     * mapping; this catches the Python and Java constants drifting apart. The hole sits on the horizon, so the horizon
     * cuts the shadow: the bottom row is shadow. Its centre is one radius below its top edge, and its widest row, two
     * radii across, straddles BlackHole.AZIMUTH.
     */
    @Test
    void blackHoleShadowIsWhereTheRendererPutsIt() throws IOException {
        BufferedImage shadow = image("environment/black_hole_shadow.png");
        int mid = BlackHole.COLUMNS / 2, top = -1, bottom = -1;
        for (int row = 0; row < BlackHole.ROWS; row++) {
            if (opaque(shadow, mid, row)) {
                if (top < 0) top = row;
                bottom = row;
            }
        }
        assertTrue(top >= 0, "no shadow in the centre column");
        assertEquals(BlackHole.ROWS - 1, bottom, "the shadow should reach the horizon, which cuts it");
        int widest = 0, left = -1, right = -1;
        for (int row = 0; row < BlackHole.ROWS; row++) {
            int first = -1, last = -1;
            for (int col = 0; col < BlackHole.COLUMNS; col++) {
                if (opaque(shadow, col, row)) {
                    if (first < 0) first = col;
                    last = col;
                }
            }
            if (first >= 0 && last - first + 1 > widest) {
                widest = last - first + 1;
                left = first;
                right = last;
            }
        }
        double radius = widest * BlackHole.DEGREES_PER_COLUMN / 2;
        double centre = elevation(top) - radius;
        assertEquals(BlackHole.ELEVATION, centre, 0.5, () -> "shadow centred at " + centre + " degrees");
        assertEquals(BlackHole.AZIMUTH, (BlackHole.azimuth(left) + BlackHole.azimuth(right + 1)) / 2, 0.3);
        for (int row = 0; row < BlackHole.ROWS; row++) {
            for (int col = 0; col < BlackHole.COLUMNS; col++) {
                int a = shadow.getRGB(col, row) >>> 24;
                assertTrue(a == 0 || a == 255, "shadow alpha must be all or nothing");
            }
        }
    }

    private static boolean opaque(BufferedImage img, int col, int row) {
        return (img.getRGB(col, row) >>> 24) > 127;
    }

    private static double elevation(double rowEdge) {
        return Math.toDegrees(Math.atan((BlackHole.ROWS - rowEdge) * BlackHole.ROW_TAN));
    }

    /**
     * The glow fades to nothing before the top, left and right edges of every frame, so the segment never shows a cut
     * edge (the bottom edge is the horizon, continued by the reflection). The loop's last frame leads into the first as
     * smoothly as any frame leads into the next.
     */
    @Test
    void blackHoleGlowHasNoEdgesAndLoops() throws IOException {
        BufferedImage atlas = image("environment/black_hole_glow.png");
        int w = BlackHole.COLUMNS, h = BlackHole.ROWS;
        double[] step = new double[BlackHole.FRAMES];
        for (int f = 0; f < BlackHole.FRAMES; f++) {
            int x0 = (f % BlackHole.ATLAS_COLUMNS) * w, y0 = (f / BlackHole.ATLAS_COLUMNS) * h;
            String frame = "frame " + f;
            for (int i = 0; i < w; i++) assertEquals(0, brightness(atlas.getRGB(x0 + i, y0)), () -> "lit top edge, " + frame);
            for (int j = 0; j < h; j++) {
                assertEquals(0, brightness(atlas.getRGB(x0, y0 + j)), () -> "lit left edge, " + frame);
                assertEquals(0, brightness(atlas.getRGB(x0 + w - 1, y0 + j)), () -> "lit right edge, " + frame);
            }
            int g = (f + 1) % BlackHole.FRAMES;
            int x1 = (g % BlackHole.ATLAS_COLUMNS) * w, y1 = (g / BlackHole.ATLAS_COLUMNS) * h;
            long diff = 0;
            for (int j = 0; j < h; j++) {
                for (int i = 0; i < w; i++) {
                    diff += Math.abs(brightness(atlas.getRGB(x0 + i, y0 + j)) - brightness(atlas.getRGB(x1 + i, y1 + j)));
                }
            }
            step[f] = diff / (double) (w * h);
        }
        double min = Double.MAX_VALUE, max = 0;
        for (int f = 0; f < BlackHole.FRAMES - 1; f++) {
            min = Math.min(min, step[f]);
            max = Math.max(max, step[f]);
        }
        double wrap = step[BlackHole.FRAMES - 1], lo = min, hi = max;
        assertTrue(lo > 0, "the disk does not move");
        assertTrue(wrap >= lo * 0.8 && wrap <= hi * 1.25, () -> "loop seam " + wrap + " against steps " + lo + ".." + hi);
    }

    private static int brightness(int argb) {
        return ((argb >> 16) & 0xFF) + ((argb >> 8) & 0xFF) + (argb & 0xFF);
    }
}
