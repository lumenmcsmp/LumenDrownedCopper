package dev.lumenmc.drownedcopper.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/** Headless server test (./gradlew runServerTest). Config comes from prepareServerTest. */
public class ServerTest implements ModInitializer {
    private static final int KILLS = 100;
    private int ticks;
    private boolean failed;

    @Override
    public void onInitialize() {
        if (!Boolean.getBoolean("lumendrownedcopper.servertest")) return;
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    private void check(boolean ok, String what) {
        System.out.println("[ServerTest] " + (ok ? "PASS " : "FAIL ") + what);
        if (!ok) failed = true;
    }

    private void tick(MinecraftServer server) {
        if (++ticks == 2) server.overworld().setChunkForced(0, 0, true);
        if (ticks != 40) return;
        try {
            run(server);
        } catch (Throwable t) {
            t.printStackTrace();
            failed = true;
        }
        System.out.println("[ServerTest] " + (failed ? "FAILED" : "ALL OK"));
        server.halt(false);
        Runtime.getRuntime().halt(failed ? 1 : 0);
    }

    private record Drops(int copper, Set<Integer> copperPerKill, Set<Integer> fleshPerKill) {}

    private static int count(ServerLevel level, AABB area, Item item) {
        return level.getEntitiesOfClass(ItemEntity.class, area).stream()
                .filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
    }

    /** Kills KILLS drowned, by the player if given, otherwise with /kill-style damage. */
    private Drops kill(ServerLevel level, ServerPlayer killer) {
        AABB area = new AABB(-8, -64, -8, 16, -40, 16);
        int copper = 0;
        Set<Integer> perKill = new HashSet<>();
        Set<Integer> flesh = new HashSet<>();
        for (int i = 0; i < KILLS; i++) {
            level.getEntitiesOfClass(ItemEntity.class, area).forEach(ItemEntity::discard);
            Mob m = EntityTypes.DROWNED.create(level, EntitySpawnReason.COMMAND);
            m.setPos(4.5, -60, 4.5);
            level.addFreshEntity(m);
            if (killer == null) m.kill(level);
            else m.hurtServer(level, level.damageSources().playerAttack(killer), 10000);
            int c = count(level, area, Items.COPPER_INGOT);
            copper += c;
            perKill.add(c);
            flesh.add(count(level, area, Items.ROTTEN_FLESH));
            m.discard();
        }
        return new Drops(copper, perKill, flesh);
    }

    private boolean runs(MinecraftServer server, CommandSourceStack src, String command) {
        try {
            return server.getCommands().getDispatcher().execute(command, src) > 0;
        } catch (CommandSyntaxException e) {
            return false;
        }
    }

    private void run(MinecraftServer server) throws Exception {
        ServerLevel level = server.overworld();
        ServerPlayer player = FakePlayer.get(level);
        player.setPos(4.5, -60, 2.5);

        Drops env = kill(level, null);
        check(env.copper() == 0, "no player: no copper (got " + env.copper() + ")");
        check(env.fleshPerKill().equals(Set.of(0, 1, 2)), "rotten flesh 0..2 as vanilla (got " + env.fleshPerKill() + ")");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Drops plain = kill(level, player);
        check(plain.copper() == 0, "player, baseChance 0: no copper (got " + plain.copper() + ")");

        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        Drops looting = kill(level, player);
        check(looting.copperPerKill().equals(Set.of(3)), "Looting II: always amount=3 (got " + looting.copperPerKill() + ")");

        level.getGameRules().set(GameRules.MOB_DROPS, false, server);
        check(kill(level, player).copper() == 0, "mob_drops=false: no copper");
        level.getGameRules().set(GameRules.MOB_DROPS, true, server);

        Path config = FabricLoader.getInstance().getConfigDir().resolve("lumendrownedcopper.json");
        CommandSourceStack op = server.createCommandSourceStack();
        CommandSourceStack nobody = FakePlayer.get(level).createCommandSourceStack();
        for (String name : new String[]{"lumendrownedcopper", "drownedcopper"}) {
            check(runs(server, op, name + " reload"), "op: " + name + " reload");
            check(!runs(server, nobody, name + " reload"), "non-op: " + name + " reload refused");
        }
        Files.writeString(config, "{baseChance:");
        check(!runs(server, op, "lumendrownedcopper reload"), "broken config: reload reports failure");
        check(Files.readString(config).equals("{baseChance:"), "broken config left untouched");
    }
}
