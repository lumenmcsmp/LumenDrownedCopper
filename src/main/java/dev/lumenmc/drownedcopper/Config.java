package dev.lumenmc.drownedcopper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Settings at config/lumendrownedcopper.json. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Master switch: false leaves the vanilla drowned loot table alone. */
    public boolean enabled = true;
    /** Copper ingot chance (0..1) with no Looting. Vanilla is 0.11. */
    public double baseChance = 0.40;
    /** Extra chance per Looting level (Looting I gives base + bonus, each further level adds bonus again). Vanilla is 0.02. */
    public double lootingBonusPerLevel = 0.05;
    /** Ingots dropped on success. */
    public int amount = 1;

    public boolean clamp() {
        boolean changed = false;
        if (!(baseChance >= 0)) { baseChance = 0; changed = true; }
        if (baseChance > 1) { baseChance = 1; changed = true; }
        if (!(lootingBonusPerLevel >= 0)) { lootingBonusPerLevel = 0; changed = true; }
        if (lootingBonusPerLevel > 1) { lootingBonusPerLevel = 1; changed = true; }
        if (amount < 1) { amount = 1; changed = true; }
        if (amount > 64) { amount = 64; changed = true; }
        return changed;
    }

    /** Chance for a given Looting level (clamped to 1). */
    public double chanceAt(int lootingLevel) {
        if (lootingLevel <= 0) return baseChance;
        return Math.min(1.0, baseChance + lootingBonusPerLevel * lootingLevel);
    }

    /**
     * The vanilla {@code entities/drowned} loot table (rotten flesh pool unchanged, copper pool still needs
     * killed_by_player), with the copper numbers taken from this config.
     * Uses the 26.3 format ({@code modifier}, {@code condition}, {@code type}); the codec silently ignores unknown
     * keys, so a wrong name here means "no condition", not an error.
     */
    public JsonObject lootTableJson() {
        String count = amount == 1 ? "" : ",\"modifier\":[{\"type\":\"minecraft:set_count\",\"count\":" + amount + "}]";
        String json = """
            {"type":"minecraft:entity","random_sequence":"minecraft:entities/drowned","pools":[
              {"rolls":1,"entries":[{"type":"minecraft:item","name":"minecraft:rotten_flesh","modifier":[
                {"type":"minecraft:set_count","count":{"type":"minecraft:uniform","min":0,"max":2}},
                {"type":"minecraft:enchanted_count_increase","enchantment":"minecraft:looting","count":{"type":"minecraft:uniform","min":0.0,"max":1.0}}]}]},
              {"rolls":1,"condition":{"type":"minecraft:all_of","terms":[
                {"type":"minecraft:killed_by_player"},
                {"type":"minecraft:random_chance_with_enchanted_bonus","enchantment":"minecraft:looting",
                 "unenchanted_chance":%s,
                 "enchanted_chance":{"type":"minecraft:linear","base":%s,"per_level_above_first":%s}}]},
               "entries":[{"type":"minecraft:item","name":"minecraft:copper_ingot"%s}]}
            ]}
            """.formatted(num(baseChance), num(chanceAt(1)), num(lootingBonusPerLevel), count);
        return JsonParser.parseString(json).getAsJsonObject();
    }

    private static String num(double d) {
        return String.format(java.util.Locale.ROOT, "%.6f", d);
    }

    /** One-time migration from the pre-rename config: copies old to new only if new is missing; never deletes the old one. */
    public static boolean migrate(Path oldFile, Path newFile) throws IOException {
        if (Files.exists(newFile) || !Files.exists(oldFile)) return false;
        Files.createDirectories(newFile.getParent());
        Files.copy(oldFile, newFile);
        return true;
    }

    /** Parses JSON; null/blank gives defaults. Throws on malformed JSON. */
    public static Config parse(String json) {
        Config c = json == null || json.isBlank() ? null : GSON.fromJson(json, Config.class);
        if (c == null) c = new Config();
        c.clamp();
        return c;
    }

    /** Reads the file (creating it with defaults if missing). On bad JSON keeps {@code fallback} and leaves the file alone. */
    public static Config load(Path file, Config fallback) {
        try {
            if (Files.exists(file)) return parse(Files.readString(file));
            Config c = new Config();
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(c));
            return c;
        } catch (IOException | RuntimeException e) {
            LumenDrownedCopper.LOGGER.error("Could not read {}, keeping the previous settings", file, e);
            return fallback;
        }
    }
}
