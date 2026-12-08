package dev.lumenmc.drownedcopper;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfigTest {
    @Test void defaults() {
        Config c = Config.parse(null);
        assertEquals(0.40, c.baseChance, 1e-9);
        assertEquals(1, c.amount);
        assertEquals(0.40, c.chanceAt(0), 1e-9);
        assertEquals(0.45, c.chanceAt(1), 1e-9);
        assertEquals(0.55, c.chanceAt(3), 1e-9);
    }

    @Test void clamps() {
        Config c = Config.parse("{\"baseChance\":5,\"lootingBonusPerLevel\":-1,\"amount\":0}");
        assertEquals(1.0, c.baseChance);
        assertEquals(0.0, c.lootingBonusPerLevel);
        assertEquals(1, c.amount);
        assertEquals(1.0, c.chanceAt(3));
    }

    @Test void tableJsonKeepsPlayerKillAndNumbers() {
        JsonObject t = Config.parse("{\"baseChance\":0.25,\"lootingBonusPerLevel\":0.1,\"amount\":2}").lootTableJson();
        String s = t.toString();
        assertTrue(s.contains("minecraft:killed_by_player"));
        assertTrue(s.contains("\"unenchanted_chance\":0.250000"));
        assertTrue(s.contains("\"base\":0.350000"));
        assertTrue(s.contains("\"per_level_above_first\":0.100000"));
        assertEquals(2, t.getAsJsonArray("pools").size());
    }

    /** With vanilla numbers the table must be exactly the one shipped in the Minecraft jar (catches format drift). */
    @Test void vanillaNumbersGiveTheVanillaTable() throws Exception {
        try (var in = getClass().getResourceAsStream("/data/minecraft/loot_table/entities/drowned.json")) {
            assertNotNull(in);
            var vanilla = com.google.gson.JsonParser.parseString(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
            Config c = Config.parse("{\"baseChance\":0.11,\"lootingBonusPerLevel\":0.02,\"amount\":1}");
            assertEquals(vanilla, c.lootTableJson());
        }
    }

    @Test void malformedThrows() {
        assertThrows(RuntimeException.class, () -> Config.parse("{baseChance:"));
    }

    @Test void migratesOldConfigOnce(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
        java.nio.file.Path old = dir.resolve("drownedcopper.json"), neu = dir.resolve("lumendrownedcopper.json");
        assertFalse(Config.migrate(old, neu));
        java.nio.file.Files.writeString(old, "{\"baseChance\":0.3}");
        assertTrue(Config.migrate(old, neu));
        assertEquals("{\"baseChance\":0.3}", java.nio.file.Files.readString(neu));
        assertTrue(java.nio.file.Files.exists(old));
        java.nio.file.Files.writeString(neu, "{\"baseChance\":0.9}");
        assertFalse(Config.migrate(old, neu));
        assertEquals("{\"baseChance\":0.9}", java.nio.file.Files.readString(neu));
    }
}
