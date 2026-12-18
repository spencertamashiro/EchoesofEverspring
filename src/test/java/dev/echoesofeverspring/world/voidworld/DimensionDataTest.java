package dev.echoesofeverspring.world.voidworld;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.echoesofeverspring.world.voidworld.VoidWorld;
import dev.echoesofeverspring.client.voidworld.VoidPalette;
import dev.echoesofeverspring.world.voidworld.VoidDimension;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The dimension is pure data, which the game skips silently when it is wrong; these pin what the code relies on. */
class DimensionDataTest {
    static Path resources() {
        String dir = System.getProperty("voidworld.resources");
        assertTrue(dir != null, "the test task sets voidworld.resources");
        return Path.of(dir);
    }

    static JsonObject json(String path) throws IOException {
        return JsonParser.parseString(Files.readString(resources().resolve(path))).getAsJsonObject();
    }

    @Test
    void theFloorIsOneLayerOfVoidFloorAtTheExpectedHeight() throws IOException {
        JsonObject dimension = json("data/voidworld/dimension/the_void.json");
        assertEquals(VoidDimension.TYPE.location().toString(), dimension.get("type").getAsString());
        JsonObject settings = dimension.getAsJsonObject("generator").getAsJsonObject("settings");
        assertEquals("minecraft:flat", dimension.getAsJsonObject("generator").get("type").getAsString());
        assertFalse(settings.get("features").getAsBoolean());
        assertFalse(settings.get("lakes").getAsBoolean());
        assertEquals(0, settings.getAsJsonArray("structure_overrides").size());

        JsonObject type = json("data/voidworld/dimension_type/the_void.json");
        int y = type.get("min_y").getAsInt();
        String top = null;
        for (JsonElement layer : settings.getAsJsonArray("layers")) {
            JsonObject l = layer.getAsJsonObject();
            String block = l.get("block").getAsString();
            int height = l.get("height").getAsInt();
            if (!block.equals("minecraft:air")) {
                assertEquals(1, height, "the floor is a single layer");
                assertEquals(VoidDimension.FLOOR_LAYER_Y, y, "floor layer y");
                top = block;
            }
            y += height;
        }
        assertEquals(VoidWorld.id("void_floor").toString(), top);
        assertEquals(VoidDimension.FLOOR_TOP, (double) y);
        assertEquals(VoidDimension.ID.toString(), settings.get("biome").getAsString());
    }

    @Test
    void theDimensionTypeUsesOurEffectsAndHasNoDayOrSpawning() throws IOException {
        JsonObject type = json("data/voidworld/dimension_type/the_void.json");
        assertEquals(VoidDimension.EFFECTS.toString(), type.get("effects").getAsString());
        assertFalse(type.get("has_skylight").getAsBoolean());
        assertFalse(type.get("natural").getAsBoolean());
        assertFalse(type.get("bed_works").getAsBoolean());
        assertFalse(type.get("respawn_anchor_works").getAsBoolean());
        assertFalse(type.get("has_raids").getAsBoolean());
        assertTrue(type.has("fixed_time"));
        assertEquals(0, type.get("monster_spawn_light_level").getAsInt());
        assertEquals(0, type.get("monster_spawn_block_light_limit").getAsInt());
        int minY = type.get("min_y").getAsInt(), height = type.get("height").getAsInt();
        assertEquals(0, minY % 16);
        assertEquals(0, height % 16);
        assertTrue(type.get("logical_height").getAsInt() <= height);
    }

    @Test
    void theBiomeIsSilentEmptyAndMistColoured() throws IOException {
        JsonObject biome = json("data/voidworld/worldgen/biome/the_void.json");
        assertFalse(biome.get("has_precipitation").getAsBoolean());
        JsonObject effects = biome.getAsJsonObject("effects");
        assertEquals(VoidPalette.MIST, effects.get("fog_color").getAsInt());
        assertEquals(VoidPalette.MIST, effects.get("sky_color").getAsInt());
        assertEquals(VoidPalette.DEEP, effects.get("water_fog_color").getAsInt());
        for (String absent : new String[]{"music", "mood_sound", "additions_sound", "ambient_sound", "particle"}) {
            assertFalse(effects.has(absent), absent);
        }
        assertEquals(0, biome.getAsJsonObject("spawners").size());
        assertEquals(0, biome.getAsJsonArray("features").size());
    }

    @Test
    void tagsNameTheFloorAndTheMarkFreeEntities() throws IOException {
        for (String tag : new String[]{"wither_immune", "dragon_immune"}) {
            JsonArray values = json("data/minecraft/tags/block/" + tag + ".json").getAsJsonArray("values");
            assertTrue(values.contains(new com.google.gson.JsonPrimitive("voidworld:void_floor")), tag);
            assertFalse(json("data/minecraft/tags/block/" + tag + ".json").get("replace").getAsBoolean());
        }
        Path marks = resources().resolve("data/" + VoidDimension.NO_FLOOR_MARKS.location().getNamespace()
                + "/tags/entity_type/" + VoidDimension.NO_FLOOR_MARKS.location().getPath() + ".json");
        assertTrue(Files.isRegularFile(marks));
        JsonArray values = JsonParser.parseString(Files.readString(marks)).getAsJsonObject().getAsJsonArray("values");
        assertTrue(values.contains(new com.google.gson.JsonPrimitive("minecraft:block_display")));
    }

    @Test
    void everyCommandMessageIsTranslated() throws IOException {
        JsonObject lang = json("assets/voidworld/lang/en_us.json");
        for (String key : new String[]{"block.voidworld.void_floor", "commands.voidworld.missing_dimension",
                "commands.voidworld.already_inside", "commands.voidworld.not_inside", "commands.voidworld.moved"}) {
            assertTrue(lang.has(key), key);
        }
    }
}
