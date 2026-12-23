/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.server;

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CBossIntro;
import com.hexhaki.piece.network.S2CBossShake;
import com.hexhaki.piece.npc.Kraken;
import com.hexhaki.piece.npc.LegendBoss;
import com.hexhaki.piece.npc.RedDragon;
import com.hexhaki.piece.wanted.WantedRules;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The legendary bosses at large (the Kraken, npc/Kraken; Pyrrhax the Red Dragon, npc/RedDragon): a little rare, never impossible to
 * find: now and then, near a player out at open sea, the Kraken may rise
 * (never as a sea beast's spawn); near a player on an island's ground, Pyrrhax may land (only on islands); never two of a
 * kind at once, and after one is beaten or gone, none of that kind for a long while ({@link BossRules#REST}). Operators call them with
 * /hp kraken and /hp dragon. Their introductions and screen shakes go to everyone near; beaten, each leaves a mythical chest (great ores
 * and foods, a mythical fruit scroll: a mythical treasure map) and pays everyone who hurt it (its one-time quest, a great deal of XP).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BossServer {
    /** The live bosses by kind ("kraken", "dragon"), and when each kind may come again (game time). */
    private static final Map<String, UUID> LIVE = WorldMemory.of(new HashMap<>());
    private static final Map<String, Long> REST_UNTIL = new HashMap<>();
    private static final Map<UUID, Long> LOOKED = WorldMemory.of(new HashMap<>());

    private BossServer() {
    }

    // ------------------------------------------------------------------------------------------------------------------ at large

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p) || !(p.m_9236_() instanceof ServerLevel level)
            || level.m_46472_() != Level.f_46428_ || p.m_5833_()) {
            return;
        }
        long now = level.m_46467_();
        Long last = LOOKED.get(p.m_20148_());
        if (last == null || now - last < 0) {
            LOOKED.put(p.m_20148_(), now);
            return;
        }
        if (now - last < BossRules.LOOK_EVERY) {
            return;
        }
        LOOKED.put(p.m_20148_(), now);
        RandomSource random = level.m_213780_();
        if (SeaShipsServer.atSea(level, p.m_20185_(), p.m_20189_()) && WorldEvents.clearOfIslands(p.m_20185_(), p.m_20189_(), level.m_7328_())
            && random.m_188500_() < BossRules.KRAKEN_CHANCE && free(level, "kraken", now)) {
            kraken(level, p, false);
        } else if (onIsland(level, p) && random.m_188500_() < BossRules.DRAGON_CHANCE && free(level, "dragon", now)) {
            dragon(level, p, false);
        }
    }

    static boolean onIsland(ServerLevel level, ServerPlayer p) {
        if (!p.m_20096_() || p.m_20069_()) {
            return false;
        }
        long island = WantedRules.island(p.m_20185_(), p.m_20189_());
        double[] shape = WantedServer.shape(level, island);
        return shape != null && WantedRules.on(p.m_20185_(), p.m_20189_(), island, shape);
    }

    /** Whether no {@code kind} is about and its rest is over. */
    static boolean free(ServerLevel level, String kind, long now) {
        UUID live = LIVE.get(kind);
        if (live != null && level.m_8791_(live) instanceof LegendBoss b && b.m_6084_()) {
            return false;
        }
        LIVE.remove(kind);
        Long rest = REST_UNTIL.get(kind);
        return rest == null || now >= rest || rest - now > BossRules.REST * 2;
    }

    static int near(ServerLevel level, double x, double z, double reach) {
        int n = 0;
        for (ServerPlayer p : level.m_6907_()) {
            n += !p.m_5833_() && Math.hypot(p.m_20185_() - x, p.m_20189_() - z) < reach ? 1 : 0;
        }
        return Math.max(1, n);
    }

    /** The Kraken out on deep water before {@code p} ({@code ordered}: an operator's, whatever the odds); null if no sea there takes it. */
    public static Kraken kraken(ServerLevel level, ServerPlayer p, boolean ordered) {
        double look = Math.toRadians(p.m_146908_());
        for (double d = ordered ? 36.0 : 70.0; d <= 110.0; d += 8.0) {
            for (double aside : new double[] {0.0, 30.0, -30.0, 60.0, -60.0}) {
                double a = look + Math.toRadians(aside);
                double x = p.m_20185_() - Math.sin(a) * d;
                double z = p.m_20189_() + Math.cos(a) * d;
                if (SeaShipsServer.depth(level, x, z) < 10 || SeaShipsServer.depth(level, x + BossRules.RING, z) < 6
                    || SeaShipsServer.depth(level, x - BossRules.RING, z) < 6 || SeaShipsServer.depth(level, x, z + BossRules.RING) < 6
                    || SeaShipsServer.depth(level, x, z - BossRules.RING) < 6) {
                    continue;
                }
                Kraken k = PieceEntities.KRAKEN.get().m_20615_(level);
                if (k == null) {
                    return null;
                }
                k.m_7678_(x, level.m_5736_() - 0.5, z, (float) Math.toDegrees(a) + 180.0F, 0.0F);
                k.setup(BossRules.toughness(near(level, x, z, 96.0)));
                level.m_7967_(k);
                LIVE.put("kraken", k.m_20148_());
                tellNear(level, x, z, "The sea churns... §7something vast stirs beneath the waves.");
                return k;
            }
        }
        return null;
    }

    /**
     * Pyrrhax coming down on dry ground before {@code p}, facing them; null if no ground there takes it. However it comes (found or
     * called), its entrance flies it in from far off and high up beyond where it lands (npc/RedDragon.enter: its spawn clip), so the
     * ground is chosen where its flight in clears the land behind it when it can.
     */
    public static RedDragon dragon(ServerLevel level, ServerPlayer p, boolean ordered) {
        double look = Math.toRadians(p.m_146908_());
        for (int pass = 0; pass < 2; pass++) {
            for (double d = BossRules.ENTER_NEAR; d <= BossRules.ENTER_FAR; d += 5.0) {
                for (double aside : new double[] {0.0, 35.0, -35.0, 70.0, -70.0}) {
                    double a = look + Math.toRadians(aside);
                    int x = (int) Math.floor(p.m_20185_() - Math.sin(a) * d);
                    int z = (int) Math.floor(p.m_20189_() + Math.cos(a) * d);
                    BlockPos column = BlockPos.m_274561_(x, level.m_5736_(), z);
                    if (!level.m_46749_(column)) {
                        continue;
                    }
                    int y = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                    if (y <= level.m_5736_() || !level.m_6425_(BlockPos.m_274561_(x, y - 1, z)).m_76178_()) {
                        continue; // dry ground only
                    }
                    if (pass == 0 && !clearBehind(level, x + 0.5, y, z + 0.5, a)) {
                        continue;
                    }
                    RedDragon dragon = PieceEntities.RED_DRAGON.get().m_20615_(level);
                    if (dragon == null) {
                        return null;
                    }
                    dragon.m_7678_(x + 0.5, y, z + 0.5, (float) Math.toDegrees(a) + 180.0F, 0.0F);
                    dragon.f_20883_ = (float) Math.toDegrees(a) + 180.0F;
                    dragon.f_20885_ = dragon.f_20883_;
                    dragon.setup(BossRules.toughness(near(level, x, z, 96.0)));
                    dragon.enter();
                    level.m_7967_(dragon);
                    LIVE.put("dragon", dragon.m_20148_());
                    tellNear(level, x, z, "A shadow passes over the island... §7wings like sails, and the smell of smoke.");
                    return dragon;
                }
            }
        }
        return null;
    }

    /**
     * Whether its flight in (npc/RedDragon's spawn clip: from {@link com.hexhaki.piece.boss.BossMotion#SPAWN_BEHIND} beyond where it
     * lands and {@link com.hexhaki.piece.boss.BossMotion#SPAWN_UP} up, down to the ground) passes over the land behind (x, y, z), which
     * lies away from its foe along {@code a} (radians, the way from its foe to it).
     */
    static boolean clearBehind(ServerLevel level, double x, int y, double z, double a) {
        for (double back = 12.0; back <= com.hexhaki.piece.boss.BossMotion.SPAWN_BEHIND; back += 12.0) {
            int bx = (int) Math.floor(x - Math.sin(a) * back);
            int bz = (int) Math.floor(z + Math.cos(a) * back);
            if (!level.m_46749_(BlockPos.m_274561_(bx, level.m_5736_(), bz))) {
                continue; // not loaded: nothing there to pass through as drawn
            }
            double over = y + com.hexhaki.piece.boss.BossMotion.SPAWN_UP * back / com.hexhaki.piece.boss.BossMotion.SPAWN_BEHIND;
            if (level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) > over) {
                return false;
            }
        }
        return true;
    }

    static void tellNear(ServerLevel level, double x, double z, String text) {
        for (ServerPlayer p : level.m_6907_()) {
            if (Math.hypot(p.m_20185_() - x, p.m_20189_() - z) < 160.0) {
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the show

    /** Its introduction for everyone near it. */
    public static void intro(ServerLevel level, LegendBoss boss, String name, String title, int ticks) {
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_20280_(boss) < BossRules.INTRO_REACH * BossRules.INTRO_REACH) {
                PieceNetwork.sendTo(p, new S2CBossIntro(boss.m_19879_(), name, title, ticks));
            }
        }
        com.hexhaki.piece.PieceSounds.play(boss, com.hexhaki.piece.boss.BossSounds.INTRO, 4.0F, 0.6F);
    }

    /** The screen of everyone within {@code reach} of (x, y, z) shaken: {@code strength} at its heart, fading to a third at the edge. */
    public static void shake(ServerLevel level, double x, double y, double z, double strength, int ticks, double reach) {
        for (ServerPlayer p : level.m_6907_()) {
            double d = Math.sqrt((p.m_20185_() - x) * (p.m_20185_() - x) + (p.m_20186_() - y) * (p.m_20186_() - y)
                + (p.m_20189_() - z) * (p.m_20189_() - z));
            if (d < reach) {
                PieceNetwork.sendTo(p, new S2CBossShake((float) (strength * (1.0 - 0.66 * d / reach)), ticks));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the end

    /** One beaten: its mythical chest where it fell, everyone who hurt it paid (its one-time quest, XP), its kind resting. */
    public static void fallen(ServerLevel level, LegendBoss boss) {
        String kind = boss.bossId();
        if (!"kraken".equals(kind) && !"dragon".equals(kind)) {
            return;
        }
        LIVE.remove(kind);
        REST_UNTIL.put(kind, level.m_46467_() + BossRules.REST);
        RandomSource r = level.m_213780_();
        List<ItemStack> stacks = new ArrayList<>();
        for (String[] item : BossRules.CHEST) {
            net.minecraft.world.item.Item it = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(item[0]));
            if (it != null) {
                stacks.add(com.hexhaki.piece.hexes.HexItem.stack(it, Integer.parseInt(item[1])));
            }
        }
        stacks.addAll(com.hexhaki.piece.fleet.FloatingCrate.stacks(com.hexhaki.piece.fleet.CrateLoot.beast(r::m_188503_)));
        ItemStack scroll = TreasureServer.draw(level, boss.m_20185_(), boss.m_20189_(), BossRules.SCROLL_RANK, r);
        if (scroll != null && !scroll.m_41619_()) {
            stacks.add(r.m_188503_(stacks.size() + 1), scroll);
        }
        if (com.hexhaki.piece.treasure.TreasureRules.root(com.hexhaki.piece.treasure.TreasureRules.ROOT_BEAST, r::m_188503_)) {
            stacks.add(r.m_188503_(stacks.size() + 1), new ItemStack(com.hexhaki.piece.PieceItems.MAGICAL_ROOT.get(), 1));
        }
        double y = "kraken".equals(kind) ? level.m_5736_() + 0.5 : boss.m_20186_() + 1.0;
        com.hexhaki.piece.fleet.FloatingCrate.throwUp(level, boss.m_20185_(), y + 2.0, boss.m_20189_(), 0.0, 0.35, 0.0, stacks, BossRules.CHEST_RANK);
        String name = "kraken".equals(kind) ? "The Kraken" : "Pyrrhax, the Crimson Tyrant";
        for (ServerPlayer p : level.m_6907_()) {
            // 5.6.7: only to those who fought it or saw it fall, never the whole server
            if (boss.hurtBy().contains(p.m_20148_()) || p.m_20280_(boss) < 128.0 * 128.0) {
                Say.to(p, Say.BOSS, name, "fallen, a mythical chest where it fell");
            }
        }
        for (UUID id : boss.hurtBy()) {
            ServerPlayer p = level.m_7654_().m_6846_().m_11259_(id);
            if (p != null) {
                Quests.post(p, com.hexhaki.piece.quest.Deed.KILL, "boss:" + kind, 1);
                if (com.hexhaki.data.HakiData.flag(p, "armamentOn")) {
                    // 6.7.2: each fighter with Armament on as it falls, not only the last blow's (Galaxy Impact's trial)
                    Quests.post(p, com.hexhaki.piece.quest.Deed.KILL_COATED, "boss:" + kind, 1);
                }
                ProgressServer.award(p, com.hexhaki.piece.progress.ProgressConfig.get().xp("legend"), "a legend beaten");
            }
        }
    }

    /** The full review (5.7.1): a player's look-out clock let go when they leave. */
    @SubscribeEvent
    public static void loggedOut(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        LOOKED.remove(event.getEntity().m_20148_());
    }

    /** One gone with no one near: its kind rests a little (a third of the while). */
    public static void gone(ServerLevel level, LegendBoss boss) {
        LIVE.remove(boss.bossId());
        REST_UNTIL.put(boss.bossId(), level.m_46467_() + BossRules.REST / 3);
    }
}
