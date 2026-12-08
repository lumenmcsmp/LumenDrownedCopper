package dev.leivur.drownedcopper;

import com.google.gson.JsonElement;
import com.mojang.brigadier.Command;
import com.mojang.serialization.JsonOps;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.storage.loot.LootTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public final class DrownedCopper implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("drownedcopper");
    private static final Identifier DROWNED = Identifier.parse("minecraft:entities/drowned");
    private static Path file;
    private static volatile Config config = new Config();

    @Override
    public void onInitialize() {
        file = FabricLoader.getInstance().getConfigDir().resolve("drownedcopper.json");
        config = Config.load(file, config);
        LOGGER.info("Drowned copper: {}% base, +{}% per Looting level, x{} (enabled={})",
                config.baseChance * 100, config.lootingBonusPerLevel * 100, config.amount, config.enabled);

        // Replace only the vanilla table; a datapack that overrides drowned.json still wins.
        LootTableEvents.REPLACE.register((key, original, source, registries) -> {
            Config c = config;
            if (!c.enabled || !key.identifier().equals(DROWNED) || !source.isBuiltin()) return null;
            var ops = RegistryOps.create(JsonOps.INSTANCE, registries);
            var parsed = LootTable.DIRECT_CODEC.parse(ops, (JsonElement) c.lootTableJson());
            if (parsed.result().isPresent()) LOGGER.info("Replaced entities/drowned (copper {}%)", c.baseChance * 100);
            return parsed.resultOrPartial(err -> LOGGER.error("Could not build the drowned loot table: {}", err)).orElse(null);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                dispatcher.register(Commands.literal("drownedcopper")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("reload").executes(ctx -> {
                            config = Config.load(file, config);
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "DrownedCopper: " + config.baseChance * 100 + "% base, +" + config.lootingBonusPerLevel * 100
                                            + "% per Looting level. Run /reload to apply."), true);
                            return Command.SINGLE_SUCCESS;
                        }))));
    }
}
