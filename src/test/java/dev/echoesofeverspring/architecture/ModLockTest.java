package dev.echoesofeverspring.architecture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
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
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Holds the code, {@code neoforge.mods.toml}, the build files and the resources to {@code mods.lock.json}. The lock is
 * the only place a third-party mod or a merged system is declared; a failure here means one side changed without the
 * other. Fix the drift by following docs/development/MOD_INTEGRATION.md, not by loosening a check.
 */
class ModLockTest {
    static final Path ROOT = Path.of(System.getProperty("echoesofeverspring.projectDir", "."));
    static final Path JAVA = ROOT.resolve("src/main/java");
    static final Path RESOURCES = ROOT.resolve("src/main/resources");
    static final String BASE = "dev.echoesofeverspring";
    static final String CLIENT = BASE + ".client";
    static final String GUIDE = " See docs/development/MOD_INTEGRATION.md.";

    /** Libraries that ship with Minecraft and NeoForge, plus our own code. Anything else must be a locked mod. */
    static final List<String> PLATFORM = List.of("java.", "javax.", "net.minecraft.", "net.neoforged.", "com.mojang.",
        BASE + ".", "org.slf4j.", "org.apache.logging.log4j.", "org.apache.commons.", "com.google.gson.",
        "com.google.common.", "org.joml.", "org.lwjgl.", "org.spongepowered.asm.", "it.unimi.dsi.fastutil.",
        "org.jetbrains.annotations.", "io.netty.", "org.junit.");
    /** Vanilla and NeoForge client code, which a dedicated server does not have. */
    static final List<String> CLIENT_ONLY = List.of("net.minecraft.client.", "com.mojang.blaze3d.",
        "net.neoforged.neoforge.client.");
    static final Pattern IMPORT = Pattern.compile("^import\\s+(?:static\\s+)?([\\w.]+?)(?:\\.\\*)?\\s*;", Pattern.MULTILINE);
    static final Pattern PACKAGE = Pattern.compile("^package\\s+([\\w.]+)\\s*;", Pattern.MULTILINE);

    record Source(Path file, String pkg, String className, String text, List<String> imports) {}

    record Declared(String modId, Map<String, String> fields) {}

    static final JsonObject LOCK = JsonParser.parseString(read(ROOT.resolve("mods.lock.json"))).getAsJsonObject();

    @Test
    void lockEntriesAreComplete() {
        List<String> problems = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        Set<String> modIds = new HashSet<>();
        Set<String> groups = LOCK.getAsJsonObject("groups").keySet();
        for (JsonObject mod : mods()) {
            String id = text(mod, "id");
            for (String field : List.of("id", "name", "modId", "version", "group", "side", "file", "url", "license")) {
                if (text(mod, field).isBlank()) {
                    problems.add(id + ": missing " + field);
                }
            }
            if (!ids.add(id) || !modIds.add(text(mod, "modId"))) {
                problems.add(id + ": duplicate id or modId");
            }
            if (!groups.contains(text(mod, "group"))) {
                problems.add(id + ": unknown group " + text(mod, "group"));
            }
            if (!Set.of("client", "both").contains(text(mod, "side"))) {
                problems.add(id + ": side must be client or both");
            }
            if (!text(mod, "sha512").matches("[0-9a-f]{128}")) {
                problems.add(id + ": sha512 must be the 128 hex digits printed by gradlew modLockReport");
            }
            if (!text(mod, "url").startsWith("https://")) {
                problems.add(id + ": url must be the official https download");
            }
            JsonObject source = mod.getAsJsonObject("source");
            String pin = switch (text(source, "type")) {
                case "modrinth" -> text(source, "project").isBlank() ? "" : text(source, "versionId");
                case "maven" -> text(source, "repository").isBlank() ? "" : text(source, "coordinate");
                default -> "";
            };
            if (pin.isBlank() || pin.contains("+") && text(source, "type").equals("maven") || pin.contains("latest")
                || pin.contains("[") || pin.contains("SNAPSHOT")) {
                problems.add(id + ": source must pin one exact published file");
            }
            if (text(mod, "side").equals("client")) {
                for (String pkg : strings(mod, "allowedIn")) {
                    if (!within(pkg, CLIENT)) {
                        problems.add(id + ": a client-only mod may be imported only under " + CLIENT);
                    }
                }
            }
        }
        assertNone(problems);
    }

    @Test
    void everyRequirementIsPinned() {
        List<String> problems = new ArrayList<>();
        Set<String> provided = new HashSet<>();
        Set<String> needed = new HashSet<>();
        for (JsonObject mod : mods()) {
            provided.add(text(mod, "modId"));
            provided.addAll(strings(mod, "provides"));
            needed.addAll(strings(mod, "requires"));
        }
        for (JsonObject mod : mods()) {
            for (String requirement : strings(mod, "requires")) {
                if (!provided.contains(requirement)) {
                    problems.add(text(mod, "id") + " requires " + requirement + ", which no locked mod provides");
                }
            }
            boolean used = mod.has("declared") || needed.contains(text(mod, "modId"))
                || strings(mod, "provides").stream().anyMatch(needed::contains);
            if (!used && text(mod, "keep").isBlank()) {
                problems.add(text(mod, "id") + " is neither declared by us nor required by a locked mod: remove it, or"
                    + " state why it stays in \"keep\"");
            }
        }
        assertNone(problems);
    }

    @Test
    void modsTomlMatchesTheLock() {
        List<String> problems = new ArrayList<>();
        Map<String, Declared> declared = new LinkedHashMap<>();
        for (Declared entry : modsToml()) {
            declared.put(entry.modId(), entry);
        }
        JsonObject platform = LOCK.getAsJsonObject("platform");
        expect(problems, declared.remove("neoforge"), "neoforge", "required", null, "BOTH",
            range -> range.startsWith("[" + text(platform, "neoforge") + ","));
        expect(problems, declared.remove("minecraft"), "minecraft", "required", null, "BOTH",
            range -> range.equals("[" + text(platform, "minecraft") + "]"));
        for (JsonObject mod : mods()) {
            if (!mod.has("declared")) {
                continue;
            }
            JsonObject want = mod.getAsJsonObject("declared");
            String side = text(mod, "side").equals("client") ? "CLIENT" : "BOTH";
            if (!text(want, "side").equals(side)) {
                problems.add(text(mod, "id") + ": declared.side must be " + side + " for side " + text(mod, "side"));
            }
            expect(problems, declared.remove(text(mod, "modId")), text(mod, "modId"), text(want, "type"),
                text(want, "ordering"), text(want, "side"), range -> range.equals(text(want, "versionRange")));
        }
        for (JsonObject module : modules()) {
            Declared entry = declared.remove(text(module, "standaloneModId"));
            if (entry == null || !"incompatible".equals(entry.fields().get("type"))) {
                problems.add("neoforge.mods.toml must declare " + text(module, "standaloneModId")
                    + " incompatible: the " + text(module, "id") + " module replaces that standalone mod");
            }
        }
        declared.keySet().forEach(modId -> problems.add("neoforge.mods.toml names " + modId
            + ", which mods.lock.json does not declare"));
        assertNone(problems);
    }

    @Test
    void buildFilesHoldNoModCoordinates() throws IOException {
        List<String> problems = new ArrayList<>();
        List<Path> buildFiles = new ArrayList<>(List.of(ROOT.resolve("build.gradle"), ROOT.resolve("settings.gradle")));
        try (Stream<Path> scripts = Files.list(ROOT.resolve("gradle"))) {
            scripts.filter(file -> file.toString().endsWith(".gradle")).forEach(buildFiles::add);
        }
        Pattern modrinthPin = Pattern.compile("maven\\.modrinth:[\\w-]+:\\w+");
        for (Path file : buildFiles) {
            String script = read(file);
            Matcher pin = modrinthPin.matcher(script);
            if (pin.find()) {
                problems.add(ROOT.relativize(file) + " pins " + pin.group() + "; pin it in mods.lock.json");
            }
            for (JsonObject mod : mods()) {
                JsonObject source = mod.getAsJsonObject("source");
                String key = text(source, "type").equals("maven") ? text(source, "coordinate") : text(source, "versionId");
                if (script.contains(key)) {
                    problems.add(ROOT.relativize(file) + " repeats the pin of " + text(mod, "id"));
                }
            }
        }
        assertNone(problems);
    }

    @Test
    void thirdPartyImportsStayInsideTheirPackages() {
        List<String> problems = new ArrayList<>();
        Set<String> usedPrefixes = new HashSet<>();
        for (Source source : sources(JAVA, ROOT.resolve("src/test/java"))) {
            for (String name : source.imports()) {
                if (PLATFORM.stream().anyMatch(name::startsWith)) {
                    continue;
                }
                JsonObject owner = null;
                for (JsonObject mod : mods()) {
                    for (String prefix : strings(mod, "javaPackages")) {
                        if (within(name, prefix)) {
                            owner = mod;
                            usedPrefixes.add(prefix);
                        }
                    }
                }
                if (owner == null) {
                    problems.add(source.className() + " imports " + name + ", which belongs to no locked mod");
                } else if (strings(owner, "allowedIn").stream().noneMatch(pkg -> within(source.pkg(), pkg))) {
                    problems.add(source.className() + " imports " + name + " (" + text(owner, "id")
                        + ") outside " + strings(owner, "allowedIn"));
                }
            }
        }
        for (JsonObject mod : mods()) {
            for (String prefix : strings(mod, "javaPackages")) {
                if (!usedPrefixes.contains(prefix)) {
                    problems.add(text(mod, "id") + ": nothing imports " + prefix + " any more; drop it from javaPackages");
                }
            }
        }
        assertNone(problems);
    }

    @Test
    void clientCodeStaysBehindItsBoundary() {
        List<String> problems = new ArrayList<>();
        Set<String> bridges = LOCK.getAsJsonObject("clientBridges").keySet();
        Set<String> crossing = new TreeSet<>();
        for (Source source : sources(JAVA)) {
            if (within(source.pkg(), CLIENT)) {
                continue;
            }
            for (String name : source.imports()) {
                if (CLIENT_ONLY.stream().anyMatch(name::startsWith)) {
                    problems.add(source.className() + " imports " + name + " outside " + CLIENT
                        + "; a dedicated server cannot load it");
                } else if (within(name, CLIENT)) {
                    crossing.add(source.className());
                }
            }
        }
        for (String className : crossing) {
            if (!bridges.contains(className)) {
                problems.add(className + " reaches into " + CLIENT + " without being a declared clientBridge");
            }
        }
        for (String bridge : bridges) {
            if (!crossing.contains(bridge)) {
                problems.add(bridge + " is a declared clientBridge that no longer imports client code");
            }
        }
        assertNone(problems);
    }

    @Test
    void everyPackageAndNamespaceHasAnOwner() throws IOException {
        List<String> problems = new ArrayList<>();
        Set<String> owned = new TreeSet<>(LOCK.getAsJsonObject("sharedPackages").keySet());
        Set<String> moduleIds = new HashSet<>(Set.of("core"));
        String entryPoint = read(JAVA.resolve("dev/echoesofeverspring/EchoesOfEverspring.java"));
        for (JsonObject module : modules()) {
            String id = text(module, "id");
            moduleIds.add(id);
            for (String pkg : strings(module, "packages")) {
                owned.add(pkg);
                if (!Files.isDirectory(JAVA.resolve(pkg.replace('.', '/')))) {
                    problems.add(id + ": package " + pkg + " does not exist");
                }
            }
            for (String key : List.of("commonEntry", "clientEntry")) {
                String entry = text(module, key);
                if (entry.isBlank()) {
                    continue;
                }
                if (!Files.isRegularFile(JAVA.resolve(entry.replace('.', '/') + ".java"))) {
                    problems.add(id + ": " + key + " " + entry + " does not exist");
                } else if (key.equals("clientEntry") != within(entry, CLIENT)) {
                    problems.add(id + ": " + key + " " + entry + " is on the wrong side of " + CLIENT);
                } else if (key.equals("commonEntry") && !entryPoint.contains("import " + entry + ";")) {
                    problems.add(id + ": EchoesOfEverspring does not call commonEntry " + entry);
                }
            }
            for (String group : strings(module, "groups")) {
                if (!LOCK.getAsJsonObject("groups").has(group)) {
                    problems.add(id + ": unknown group " + group);
                }
            }
        }
        for (Source source : sources(JAVA)) {
            if (owned.stream().noneMatch(pkg -> source.pkg().equals(pkg) || within(source.pkg(), pkg)
                && !LOCK.getAsJsonObject("sharedPackages").has(pkg))) {
                problems.add(source.className() + " is in a package no module owns");
            }
        }
        Set<String> namespaces = new TreeSet<>();
        for (String kind : List.of("assets", "data")) {
            try (Stream<Path> dirs = Files.list(RESOURCES.resolve(kind))) {
                dirs.filter(Files::isDirectory).forEach(dir -> namespaces.add(dir.getFileName().toString()));
            }
        }
        JsonObject declared = LOCK.getAsJsonObject("namespaces");
        assertEquals(new TreeSet<>(declared.keySet()), namespaces,
            "resource namespaces under assets/ and data/ must equal mods.lock.json \"namespaces\"." + GUIDE);
        for (String namespace : declared.keySet()) {
            JsonObject entry = declared.getAsJsonObject(namespace);
            if (!moduleIds.contains(text(entry, "owner")) || !Set.of("own", "legacy", "overlay").contains(text(entry, "kind"))) {
                problems.add("namespace " + namespace + ": owner must be a module id or core; kind own, legacy or overlay");
            }
        }
        assertNone(problems);
    }

    @Test
    void thirdPartyMixinsArePinnedExactly() {
        List<String> problems = new ArrayList<>();
        Set<String> declaredMixins = new HashSet<>();
        for (JsonObject mod : mods()) {
            List<String> mixins = strings(mod, "mixins");
            declaredMixins.addAll(mixins);
            for (String mixin : mixins) {
                if (!Files.isRegularFile(JAVA.resolve(mixin.replace('.', '/') + ".java"))) {
                    problems.add(text(mod, "id") + ": mixin " + mixin + " does not exist");
                }
            }
            String range = mod.has("declared") ? text(mod.getAsJsonObject("declared"), "versionRange") : "";
            if (!mixins.isEmpty() && !range.matches("\\[[^,\\]]+\\]")) {
                problems.add(text(mod, "id") + ": a mixin patches its internals, so declared.versionRange must be one"
                    + " exact version such as [1.2.3]");
            }
        }
        for (Source source : sources(JAVA)) {
            if (!source.text().contains("@Mixin")) {
                continue;
            }
            for (JsonObject mod : mods()) {
                boolean targetsMod = strings(mod, "javaPackages").stream().anyMatch(source.text()::contains);
                if (targetsMod && !declaredMixins.contains(source.className())) {
                    problems.add(source.className() + " patches " + text(mod, "id")
                        + " but is not listed in that entry's \"mixins\"");
                }
            }
        }
        assertNone(problems);
    }

    // -- helpers ------------------------------------------------------------------------------------------------

    static void expect(List<String> problems, Declared actual, String modId, String type, String ordering, String side,
                       java.util.function.Predicate<String> range) {
        if (actual == null) {
            problems.add("neoforge.mods.toml does not declare " + modId);
            return;
        }
        Map<String, String> fields = actual.fields();
        if (!type.equals(fields.get("type")) || !side.equals(fields.get("side"))
            || ordering != null && !ordering.equals(fields.get("ordering"))
            || !range.test(fields.getOrDefault("versionRange", ""))) {
            problems.add("neoforge.mods.toml entry for " + modId + " " + fields + " differs from mods.lock.json");
        }
    }

    /** The [[dependencies.echoesofeverspring]] tables of neoforge.mods.toml, which only holds quoted string values. */
    static List<Declared> modsToml() {
        List<Declared> entries = new ArrayList<>();
        Map<String, String> current = null;
        Pattern pair = Pattern.compile("^\\s*(\\w+)\\s*=\\s*\"([^\"]*)\"");
        for (String line : read(RESOURCES.resolve("META-INF/neoforge.mods.toml")).split("\\R")) {
            if (line.trim().startsWith("[[")) {
                current = line.trim().equals("[[dependencies.echoesofeverspring]]") ? new LinkedHashMap<>() : null;
                if (current != null) {
                    entries.add(new Declared("", current));
                }
            } else if (current != null) {
                Matcher matcher = pair.matcher(line);
                if (matcher.find()) {
                    current.put(matcher.group(1), matcher.group(2));
                }
            }
        }
        return entries.stream().map(entry -> new Declared(entry.fields().get("modId"), entry.fields())).toList();
    }

    static List<Source> sources(Path... roots) {
        List<Source> sources = new ArrayList<>();
        for (Path root : roots) {
            try (Stream<Path> files = Files.walk(root)) {
                for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                    String text = read(file);
                    Matcher pkg = PACKAGE.matcher(text);
                    assertTrue(pkg.find(), file + " has no package declaration");
                    List<String> imports = new ArrayList<>();
                    for (Matcher matcher = IMPORT.matcher(text); matcher.find(); ) {
                        imports.add(matcher.group(1));
                    }
                    String simpleName = file.getFileName().toString().replace(".java", "");
                    sources.add(new Source(file, pkg.group(1), pkg.group(1) + "." + simpleName, text, imports));
                }
            } catch (IOException exception) {
                throw new IllegalStateException(exception);
            }
        }
        return sources;
    }

    /** True when {@code name} is {@code pkg} itself or anything below it. */
    static boolean within(String name, String pkg) {
        return name.equals(pkg) || name.startsWith(pkg + ".");
    }

    static List<JsonObject> mods() {
        return objects("mods");
    }

    static List<JsonObject> modules() {
        return objects("modules");
    }

    static List<JsonObject> objects(String key) {
        List<JsonObject> objects = new ArrayList<>();
        LOCK.getAsJsonArray(key).forEach(element -> objects.add(element.getAsJsonObject()));
        return objects;
    }

    static String text(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value == null || value.isJsonNull() ? "" : value.getAsString();
    }

    static List<String> strings(JsonObject object, String key) {
        List<String> values = new ArrayList<>();
        if (object.has(key)) {
            object.getAsJsonArray(key).forEach(element -> values.add(element.getAsString()));
        }
        return values;
    }

    static String read(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
    }

    static void assertNone(List<String> problems) {
        assertTrue(problems.isEmpty(), () -> String.join("\n", problems) + "\n" + GUIDE.trim());
    }
}
