package dev.echoesofeverspring.gui.fancymenu;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Validates fancymenu/ against FancyMenu 3.9.14's real parsing rules (de.keksuccino.fancymenu.util.
 * properties.PropertiesParser#deserializeSetFromFancyString, mirrored below) and against our assets.
 * FancyMenu silently ignores what it cannot parse, so these checks are the only early warning.
 */
class FancyMenuLayoutTest {
    static final Path ROOT = Path.of(System.getProperty("everspring_gui.projectDir", "."));
    static final Path FANCYMENU = ROOT.resolve("fancymenu");
    static final Path ASSETS = ROOT.resolve("src/main/resources/assets");

    /**
     * Title-screen widget ids FancyMenu 3.9.14 resolves on NeoForge 1.21.1 (TitleScreenWidgetIdentificationContext
     * + Layout). Its named language/accessibility ids key off "narrator.button.*", but 1.21.1 builds those buttons
     * from "options.language"/"options.accessibility", so they never match and are deliberately absent here.
     */
    static final Set<String> TITLE_WIDGETS = Set.of(
        "mc_titlescreen_singleplayer_button", "mc_titlescreen_multiplayer_button", "mc_titlescreen_realms_button",
        "mc_titlescreen_options_button", "mc_titlescreen_quit_button", "forge_titlescreen_mods_button",
        "mc_titlescreen_playdemo_button", "minecraft_logo_widget", "minecraft_splash_widget",
        "minecraft_branding_widget", "minecraft_realms_notification_icons_widget",
        // Stable numeric ids = "<|x|><|y|>" of the widget on FancyMenu's virtual 1000x1000 discovery pass
        // (ScreenWidgetDiscoverer#generateBaseId). NeoForge 21.1 TitleScreen#init: l = 1000/4 + 32 + 22 (Mods row),
        // language at (500 - 124, l + 84), accessibility at (500 + 104, l + 84).
        "376388", "604388");
    static final Set<String> ELEMENT_TYPES = Set.of("image", "text_v2");
    static final Set<String> PLACEHOLDERS = Set.of("local", "loadername", "mcversion");
    static final Set<String> VANILLA_LANG_KEYS = Set.of("menu.singleplayer", "menu.multiplayer", "menu.options", "menu.quit");
    static final Pattern PLACEHOLDER = Pattern.compile("\\{\"placeholder\":\"([a-z_]+)\"(?:,\"values\":\\{([^}]*)\\})?\\}");
    static final Pattern LOCAL_KEY = Pattern.compile("\"key\":\"([^\"]+)\"");
    static final Pattern LOCATION = Pattern.compile("\\[source:location]([a-z0-9_.-]+):([a-z0-9_./-]+)");

    record Container(String type, Map<String, String> props) {
        String get(String key) {
            return props.get(key);
        }
    }

    record Parsed(String type, List<Container> containers, List<String> problems) {
        List<Container> ofType(String t) {
            return containers.stream().filter(c -> c.type.equals(t)).toList();
        }
    }

    /** Line-for-line mirror of FancyMenu's parser, plus a list of lines it would mis-read or drop. */
    static Parsed parse(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<Container> out = new ArrayList<>();
        List<String> problems = new ArrayList<>();
        String type = null;
        Container current = null;
        boolean inside = false;
        int n = 0;
        for (String line : lines) {
            n++;
            String compact = line.replaceAll("[\\p{Z}\\s]+", "");
            if (compact.startsWith("type=") && !inside) {
                type = compact.split("=", 2)[1];
                continue;
            }
            if (compact.endsWith("{")) {
                if (compact.contains("=")) problems.add(n + ": a value ending in '{' opens a container: " + line.strip());
                if (inside) problems.add(n + ": container opened before the previous one closed");
                inside = true;
                current = new Container(compact.split("[{]")[0], new LinkedHashMap<>());
                continue;
            }
            if (compact.startsWith("}") && inside) {
                if (!compact.equals("}")) problems.add(n + ": text after '}' is dropped: " + line.strip());
                out.add(current);
                inside = false;
                continue;
            }
            if (inside && compact.contains("=")) {
                String value = line.split("=", 2)[1];
                if (value.startsWith(" ")) value = value.substring(1);
                String key = compact.split("=", 2)[0];
                if (current.props.put(key, value) != null) problems.add(n + ": duplicate key " + key);
                continue;
            }
            if (!compact.isEmpty()) problems.add(n + ": line is ignored by FancyMenu: " + line.strip());
        }
        if (inside) problems.add("EOF: container '" + current.type + "' never closed");
        return new Parsed(type, out, problems);
    }

    static Parsed layout() throws IOException {
        return parse(FANCYMENU.resolve("customization/everspring_title_screen.txt"));
    }

    static JsonObject lang() throws IOException {
        return JsonParser.parseString(Files.readString(ASSETS.resolve("everspring_gui/lang/en_us.json"))).getAsJsonObject();
    }

    @Test
    void layoutParsesCleanlyAsTitleScreenLayout() throws IOException {
        Parsed p = layout();
        assertEquals(List.of(), p.problems());
        assertEquals("fancymenu_layout", p.type());
        List<Container> meta = p.ofType("layout-meta");
        assertEquals(1, meta.size());
        assertEquals("title_screen", meta.get(0).get("identifier"));
        assertEquals("true", meta.get(0).get("is_enabled"));
        Container bg = p.ofType("menu_background").get(0);
        assertEquals("image", bg.get("background_type"));
        assertEquals("true", bg.get("show_background"), "FancyMenu 3.9.14 hides a background whose show_background is unset");
    }

    @Test
    void everyReferencedTextureShipsInOurJar() throws IOException {
        int refs = 0;
        for (Container c : layout().containers()) {
            for (String value : c.props().values()) {
                Matcher m = LOCATION.matcher(value);
                while (m.find()) {
                    refs++;
                    assertEquals("everspring_gui", m.group(1), "layout may only reference our own assets: " + value);
                    assertTrue(Files.isRegularFile(ASSETS.resolve(m.group(1)).resolve(m.group(2))), "missing asset " + m.group());
                }
                assertFalse(value.contains("[source:local]") || value.contains("[source:web]"), "player-local or web sources are not shippable: " + value);
            }
        }
        assertTrue(refs >= 6, "background, plate and button textures are referenced");
    }

    @Test
    void elementsUseKnownTypesWidgetsAndUniqueIds() throws IOException {
        Parsed p = layout();
        Set<String> ids = new HashSet<>();
        for (Container c : p.containers()) {
            String id = c.get("instance_identifier");
            if (id != null) assertTrue(ids.add(id), "duplicate instance_identifier " + id);
        }
        for (Container c : p.ofType("vanilla_button")) {
            assertEquals("vanilla_button", c.get("element_type"));
            assertTrue(TITLE_WIDGETS.contains(c.get("instance_identifier")), "unknown title widget " + c.get("instance_identifier"));
        }
        for (Container c : p.ofType("element")) {
            assertTrue(ELEMENT_TYPES.contains(c.get("element_type")), "unexpected element_type " + c.get("element_type"));
        }
    }

    @Test
    void placeholdersAreKnownAndLangKeysExist() throws IOException {
        JsonObject lang = lang();
        Set<String> used = new HashSet<>();
        for (Container c : layout().containers()) {
            for (String value : c.props().values()) {
                Matcher m = PLACEHOLDER.matcher(value);
                while (m.find()) {
                    assertTrue(PLACEHOLDERS.contains(m.group(1)), "unexpected placeholder " + m.group(1));
                    if (!m.group(1).equals("local")) continue;
                    Matcher k = LOCAL_KEY.matcher(m.group(2) == null ? "" : m.group(2));
                    assertTrue(k.find(), "local placeholder without key: " + m.group());
                    String key = k.group(1);
                    if (key.startsWith("everspring_gui.")) {
                        assertTrue(lang.has(key), "missing lang key " + key);
                        used.add(key);
                    } else {
                        assertTrue(VANILLA_LANG_KEYS.contains(key), "unexpected non-mod lang key " + key);
                    }
                }
            }
        }
        for (String key : lang.keySet()) {
            if (key.startsWith("everspring_gui.title_screen.")) assertTrue(used.contains(key), "unused lang key " + key);
            assertFalse(lang.get(key).getAsString().isBlank(), key);
        }
    }

    @Test
    void restyledMenuFitsAt320x240AndDoesNotOverlap() throws IOException {
        // Everything in the centre stack shares the mid-centered anchor; offsets are from screen centre.
        List<int[]> boxes = new ArrayList<>();
        for (Container c : layout().containers()) {
            if (!"mid-centered".equals(c.get("anchor_point")) || "true".equals(c.get("is_hidden"))) continue;
            int x = Integer.parseInt(c.get("x")), y = Integer.parseInt(c.get("y"));
            int w = Integer.parseInt(c.get("width")), h = Integer.parseInt(c.get("height"));
            assertTrue(x >= -160 && x + w <= 160, c.get("instance_identifier") + " is wider than a 320-wide screen");
            assertTrue(y >= -104 && y + h <= 104, c.get("instance_identifier") + " leaves no room for the corner labels at 240 high");
            if (!"text_v2".equals(c.get("element_type")) && !"image".equals(c.get("element_type"))) boxes.add(new int[] {x, y, w, h});
        }
        assertEquals(6, boxes.size(), "four menu buttons plus language and accessibility");
        for (int i = 0; i < boxes.size(); i++)
            for (int j = i + 1; j < boxes.size(); j++)
                assertFalse(overlap(boxes.get(i), boxes.get(j)), "buttons overlap");
    }

    private static boolean overlap(int[] a, int[] b) {
        return a[0] < b[0] + b[2] && b[0] < a[0] + a[2] && a[1] < b[1] + b[3] && b[1] < a[1] + a[3];
    }

    @Test
    void titleScreenIsCustomizableAndEditorStaysHidden() throws IOException {
        Parsed menus = parse(FANCYMENU.resolve("customizablemenus.txt"));
        assertEquals(List.of(), menus.problems());
        assertEquals("customizablemenus", menus.type());
        assertTrue(menus.containers().stream().anyMatch(c -> c.type().equals("net.minecraft.client.gui.screens.TitleScreen")));

        String options = Files.readString(FANCYMENU.resolve("options.txt"));
        assertTrue(options.contains("B:show_customization_overlay = 'false';"), "players must not see the FancyMenu editor bar");
        assertTrue(options.contains("B:show_welcome_screen = 'false';"), "players must not see FancyMenu's welcome dialog");
    }

    @Test
    void parserMirrorFlagsTheFailureModesItExistsFor() throws IOException {
        Path tmp = Files.createTempFile("fm-layout", ".txt");
        try {
            Files.writeString(tmp, "type = fancymenu_layout\n\nelement {\n  label = broken {\n  x = 1\n}\n");
            assertFalse(parse(tmp).problems().isEmpty(), "a value ending in '{' must be reported");
            Files.writeString(tmp, "type = fancymenu_layout\n\nelement {\n  x = 1\n");
            assertFalse(parse(tmp).problems().isEmpty(), "an unclosed container must be reported");
            Files.writeString(tmp, "type = fancymenu_layout\n\nelement {\n  label = {\"placeholder\":\"local\",\"values\":{\"key\":\"a\"}}\n}\n");
            Parsed ok = parse(tmp);
            assertEquals(List.of(), ok.problems());
            assertEquals("{\"placeholder\":\"local\",\"values\":{\"key\":\"a\"}}", ok.containers().get(0).get("label"));
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
