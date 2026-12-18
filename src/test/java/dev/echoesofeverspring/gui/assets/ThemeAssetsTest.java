package dev.echoesofeverspring.gui.assets;

import static org.junit.jupiter.api.Assertions.*;

import dev.echoesofeverspring.gui.api.GuiTheme;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/** Checks the shipped theme art against the conventions the runtime resolver relies on. */
class ThemeAssetsTest {
    static final Path GUI = projectDir().resolve("src/main/resources/assets/everspring_gui/textures/gui");

    static Path projectDir() {
        return Path.of(System.getProperty("everspring_gui.projectDir", "."));
    }

    private static Set<String> files(Path root) throws IOException {
        if (!Files.isDirectory(root)) return Set.of();
        try (Stream<Path> s = Files.walk(root)) {
            return s.filter(Files::isRegularFile).map(p -> root.relativize(p).toString().replace('\\', '/'))
                .collect(Collectors.toCollection(TreeSet::new));
        }
    }

    private static BufferedImage png(Path p) throws IOException {
        BufferedImage im = ImageIO.read(p.toFile());
        assertNotNull(im, "unreadable PNG " + p);
        return im;
    }

    private static int alpha(BufferedImage im, int x, int y) {
        return im.getRGB(x, y) >>> 24;
    }

    @Test
    void everyThemeShipsTheSameFilesWithTheSameSizes() throws IOException {
        for (String tree : new String[] {"themes", "sprites/themes"}) {
            Set<String> spring = files(GUI.resolve(tree).resolve("spring"));
            assertFalse(spring.isEmpty(), tree + "/spring is empty");
            for (GuiTheme theme : GuiTheme.values()) {
                Set<String> other = files(GUI.resolve(tree).resolve(theme.id()));
                assertEquals(spring, other, tree + ": " + theme.id() + " must mirror spring file-for-file (missing files fall back to vanilla silently)");
            }
            for (String rel : spring) {
                if (!rel.endsWith(".png")) continue;
                BufferedImage a = png(GUI.resolve(tree).resolve("spring").resolve(rel));
                for (GuiTheme theme : GuiTheme.values()) {
                    BufferedImage b = png(GUI.resolve(tree).resolve(theme.id()).resolve(rel));
                    assertEquals(a.getWidth() + "x" + a.getHeight(), b.getWidth() + "x" + b.getHeight(), theme.id() + " " + rel);
                }
            }
        }
    }

    /** Vanilla 1.21.1 sizes of the HUD sprites we replace; a different size would stretch or misalign. */
    static final Map<String, int[]> HUD = Map.of(
        "hotbar", new int[] {182, 22},
        "hotbar_selection", new int[] {24, 23},
        "hotbar_offhand_left", new int[] {29, 24},
        "hotbar_offhand_right", new int[] {29, 24},
        "experience_bar_background", new int[] {182, 5},
        "experience_bar_progress", new int[] {182, 5});

    @Test
    void hudSpritesKeepVanillaGeometry() throws IOException {
        for (GuiTheme theme : GuiTheme.values()) {
            Path hud = GUI.resolve("sprites/themes").resolve(theme.id()).resolve("hud");
            for (var e : HUD.entrySet()) {
                BufferedImage im = png(hud.resolve(e.getKey() + ".png"));
                assertArrayEquals(e.getValue(), new int[] {im.getWidth(), im.getHeight()}, theme.id() + " " + e.getKey());
            }
            BufferedImage sel = png(hud.resolve("hotbar_selection.png"));
            for (int y = 4; y <= 19; y++)
                for (int x = 4; x <= 19; x++)
                    assertEquals(0, alpha(sel, x, y), theme.id() + " selection window must be clear at " + x + "," + y);
            assertTrue(alpha(sel, 1, 10) > 0 && alpha(sel, 22, 10) > 0, "selection frame");

            BufferedImage bar = png(hud.resolve("hotbar.png"));
            for (int slot = 0; slot < 9; slot++) {
                int x0 = 1 + 20 * slot;
                for (int y = 3; y <= 18; y++)
                    for (int x = x0 + 2; x <= x0 + 17; x++)
                        assertTrue(alpha(bar, x, y) < 255, theme.id() + " hotbar slot " + slot + " must stay translucent");
            }

            BufferedImage left = png(hud.resolve("hotbar_offhand_left.png"));
            BufferedImage right = png(hud.resolve("hotbar_offhand_right.png"));
            for (int y = 0; y < 24; y++) {
                for (int g = 0; g < 7; g++) {
                    assertEquals(0, alpha(left, 22 + g, y), theme.id() + " offhand_left gutter");
                    assertEquals(0, alpha(right, g, y), theme.id() + " offhand_right gutter");
                }
            }
            assertTrue(alpha(left, 3, 4) > 0 && alpha(right, 10, 4) > 0, "offhand item window starts where vanilla draws the item");
        }
    }

    @Test
    void cornerOrnamentsNeverReachTitlesOrSlots() throws IOException {
        for (GuiTheme theme : GuiTheme.values()) {
            for (String c : new String[] {"nw", "ne", "sw", "se"}) {
                BufferedImage im = png(GUI.resolve("themes").resolve(theme.id()).resolve("decor/container_corner_" + c + ".png"));
                assertEquals(32, im.getWidth());
                assertEquals(32, im.getHeight());
                for (int y = 0; y < 32; y++) {
                    for (int x = 0; x < 32; x++) {
                        if (alpha(im, x, y) == 0) continue;
                        int fromSide = c.endsWith("w") ? x : 31 - x;
                        int fromEdge = c.startsWith("n") ? y : 31 - y;
                        assertTrue(fromSide <= 6 || fromEdge <= 5,
                            theme.id() + " corner_" + c + " inks (" + x + "," + y + ") inside the panel content area");
                    }
                }
            }
        }
    }

    @Test
    void titleArtMatchesTheLayoutSizes() throws IOException {
        assertArrayEquals(new int[] {280, 48}, size(GUI.resolve("title/plate.png")));
        for (String state : new String[] {"normal", "hover", "inactive"})
            assertArrayEquals(new int[] {200, 20}, size(GUI.resolve("title/button_" + state + ".png")), state);
        int[] bg = size(GUI.resolve("title/background.png"));
        assertEquals(16 * bg[1], 9 * bg[0], "background is 16:9");
    }

    private static int[] size(Path p) throws IOException {
        BufferedImage im = png(p);
        return new int[] {im.getWidth(), im.getHeight()};
    }
}
