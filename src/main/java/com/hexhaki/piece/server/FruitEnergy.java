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

import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CEnergy;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 3.2.0: each player's fruit energy, 0 to {@link #MOST}, its bar drawn over the food bar: every fruit move spends it (big moves and
 * ultimates more), it refills over time, and a move that cannot be afforded does not go off. Every fruit kit of HexPiece's (the Light, Gura, Magma,
 * Ice fruits and the dragon) asks {@link #afford} where its moves start (their {@code ready}) and {@link #spend}s where they begin their
 * cooldown (their {@code cool}): {@link #cost} per move, a right-click move's quick tap about a third of it. It refills
 * {@link #REFILL} a tick, after {@link #PAUSE} ticks of rest from the last move. Kept in memory (full again after a relog); its own
 * client's bar is told (S2CEnergy) whenever its whole number changes.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class FruitEnergy {
    public static final double MOST = 100.0;
    static final double REFILL = 0.16;
    static final int PAUSE = 20;
    /** A quick tap's share of its move's cost (a right-click move whose cooldown is this short or shorter is a tap). */
    static final double TAP_SHARE = 0.35;
    static final int TAP_COOLDOWN = 20;

    /** The energy each move costs (by its cooldown key); one not listed costs {@link #USUAL}. */
    static final Map<String, Integer> COSTS = new HashMap<>();
    static final int USUAL = 20;

    static {
        String[][] costs = {
            {"gura_kaishin", "25"}, {"gura_shima", "30"}, {"gura_kabutowari", "25"}, {"gura_tsunami", "35"}, {"gura_gekishin", "30"},
            {"gura_split", "30"}, {"gura_ultimate", "70"},
            {"hie_partisan", "25"}, {"hie_ice_time", "20"}, {"hie_ice_ball", "30"}, {"hie_pheasant", "30"}, {"hie_ice_age", "40"},
            {"hie_ice_road", "25"}, {"hie_glove", "20"},
            {"magu_dai_funka", "25"}, {"magu_meigo", "20"}, {"magu_ryusei", "35"}, {"magu_inugami", "30"}, {"magu_bakuretsu", "35"},
            {"magu_flow", "20"},
            {"noro_photon", "20"}, {"noro_spread", "25"}, {"noro_mirror", "25"}, {"noro_timesup", "20"}, {"noro_field", "40"},
            {"supa_slash", "20"}, {"supa_atomic", "30"}, {"supa_spiral", "30"}, {"supa_spurt", "30"}, {"supa_spider", "35"},
            {"supa_daisy", "30"}, {"supa_break", "40"},
            {"horo_negative", "25"}, {"horo_mini", "30"}, {"horo_toku", "40"}, {"horo_astral", "30"}, {"horo_network", "35"},
            {"ito_bullet", "15"}, {"ito_goshiki", "30"}, {"ito_overheat", "30"}, {"ito_parasite", "35"}, {"ito_web", "25"},
            {"ito_knight", "40"}, {"ito_cage", "60"}, {"ito_awaken", "50"},
            {"mochi_yaki", "30"}, {"mochi_muddle", "25"}, {"mochi_lotus", "30"}, {"mochi_chestnut", "30"}, {"mochi_anemone", "35"},
            {"mochi_buzzcut", "50"}, {"mochi_awaken", "50"},
            {"mochi_lance", "30"}, {"mochi_lasso", "20"}, {"mochi_oblivion", "35"}, {"mochi_power", "40"}, {"mochi_storm", "40"},
            {"mochi_scorch", "50"},
            {"pika_laser", "20"}, {"pika_yata", "15"}, {"pika_yasakani", "30"}, {"pika_lunge", "20"}, {"pika_light_kick", "30"},
            {"pika_clones", "35"},
            {"uo_air", "15"}, {"uo_breath", "30"}, {"uo_wind", "25"}, {"uo_embers", "20"}, {"uo_flame", "15"}, {"uo_blast", "40"},
            {"uo_bite", "20"},
            // 5.2.8: the Soru fruit's (its fire pours more out as it is held: FruitEnergy.drain)
            // 6.2.7: the Ushi Ushi no Mi's (the hybrid's M1 punches cost nothing, as any M1)
            {"ushi_shigan", "15"}, {"ushi_rankyaku", "20"}, {"ushi_soru", "15"}, {"ushi_one_two", "20"}, {"ushi_bigan", "25"},
            {"ushi_sweep", "30"}, {"ushi_sky", "30"}, {"ushi_axe", "35"},
            // 6.7.6: the Suna Suna no Mi's (a quarter less on sand or inside Ground Death's desert: SunaMoves.discount)
            {"suna_spada", "15"}, {"suna_barjan", "18"}, {"suna_sables", "25"}, {"suna_girasole", "30"}, {"suna_death", "55"},
            // 6.7.7: the Jiki Jiki no Mi's
            {"jiki_saw", "14"}, {"jiki_field", "23"}, {"jiki_fist", "19"}, {"jiki_boots", "22"}, {"jiki_beam", "55"},
            // 6.2.8: the Neko Neko no Mi's (the human's, the hybrid's, the awakened form's)
            {"lucci_shigan", "15"}, {"lucci_rankyaku", "25"}, {"lucci_soru", "15"}, {"lucci_tekkai", "25"}, {"lucci_kamie", "25"},
            {"lucci_cross", "50"}, {"lucci_barrage", "25"}, {"lucci_rake", "30"}, {"lucci_pounce", "35"}, {"lucci_wheel", "30"},
            {"lucci_guard", "25"}, {"lucci_rokuogan", "55"}, {"lucci_pistol", "35"}, {"lucci_sonic", "35"}, {"lucci_drive", "55"},
            {"lucci_demise", "90"},
            // 6.6.7: the Ryu Ryu no Mi's (the bites, its M1, cost nothing, as any M1; the beast's moves share the hybrid's names)
            {"allo_grasp", "30"}, {"allo_whip", "25"}, {"allo_roar", "40"}, {"allo_rush", "50"}, {"allo_extinction", "90"},
            // 6.5.7: the Mera Mera no Mi's
            {"mera_fist", "30"}, {"mera_fireflies", "25"}, {"mera_ace", "15"}, {"mera_lances", "30"}, {"mera_sun", "70"},
            // the Tori Tori no Mi, Model: Phoenix's (Flame Rush, the full phoenix's M1, costs nothing, as any M1)
            {"phoenix_bullets", "20"}, {"phoenix_flames", "30"}, {"phoenix_kick", "35"}, {"phoenix_rush", "0"}, {"phoenix_twister", "40"},
            {"phoenix_sun", "55"}, {"phoenix_kick_full", "40"},
            {"soru_beam", "10"}, {"soru_barrage", "25"}, {"soru_pocus", "40"}, {"soru_heavenly", "35"}, {"soru_ride", "8"}, {"soru_ride_storm", "30"}, {"soru_blitz", "40"}, {"soru_napoleon", "0"}, {"soru_ikoku", "30"}, {"soru_maser", "50"},
        };
        for (String[] c : costs) {
            COSTS.put(c[0], Integer.parseInt(c[1]));
        }
    }

    /** A player's energy and when it last spent. */
    static final class Pool {
        double energy = MOST;
        long spentAt = Long.MIN_VALUE / 4; // 4.7.0: never MIN_VALUE (now - it overflowed: no regain before the first spend)
        int sent = -1;
        long deniedAt = Long.MIN_VALUE / 4; // 4.7.0: never MIN_VALUE (now - it overflowed: the out-of-energy notice never came)
    }

    private static final Map<UUID, Pool> POOLS = WorldMemory.of(new HashMap<>());

    private FruitEnergy() {
    }

    static Pool pool(ServerPlayer player) {
        return POOLS.computeIfAbsent(player.m_20148_(), k -> new Pool());
    }

    /** The full energy {@code move} costs. */
    public static int cost(FruitMove move) {
        return move == null || move.cooldown() == null ? 0 : COSTS.getOrDefault(move.cooldown(), USUAL);
    }

    /** Whether {@code move}'s cost is listed (HudTests: every move of HexPiece's kits). */
    public static boolean listed(FruitMove move) {
        return move.cooldown() != null && COSTS.containsKey(move.cooldown());
    }

    /** The least {@code move} can cost (a right-click move's tap). */
    static double least(FruitMove move) {
        int full = cost(move);
        return move != null && "[RMB]".equals(move.key()) ? Math.max(4.0, full * TAP_SHARE) : full;
    }

    /**
     * Whether {@code player} has the energy to start {@code move} (creative and spectators always do); if not, the action bar says so
     * and its bar flashes (at most every 10 ticks).
     */
    public static boolean afford(ServerPlayer player, FruitMove move) {
        if (player.m_7500_() || player.m_5833_() || OpMode.on(player)) { // 3.6.2: op mode spends no energy (as the original's pay)
            return true;
        }
        Pool pool = pool(player);
        if (pool.energy + 1.0E-6 >= least(move) * SunaMoves.discount(player, move)) {
            return true;
        }
        long now = player.m_9236_().m_46467_();
        if (now - pool.deniedAt >= 10) {
            pool.deniedAt = now;
            PieceNetwork.sendTo(player, new S2CEnergy((int) Math.round(pool.energy * 10.0), true));
        }
        return false;
    }

    /** {@code move} began with a {@code cooldown}-tick cooldown: its energy is spent (a tap's share for a quick right-click). */
    public static void spend(ServerPlayer player, FruitMove move, int cooldown) {
        if (move != null && move.cooldown() != null) {
            PowerTalk.used(player, com.hexhaki.piece.npc.PowerLines.power(move.cooldown()), cost(move)); // whoever sees it has a word to say
        }
        if (player.m_7500_() || player.m_5833_() || OpMode.on(player)) {
            return;
        }
        int full = cost(move);
        if (full <= 0) {
            return;
        }
        double amount = "[RMB]".equals(move.key()) && cooldown <= TAP_COOLDOWN ? Math.max(4.0, full * TAP_SHARE) : full;
        Pool pool = pool(player);
        pool.energy = Math.max(0.0, pool.energy - amount * SunaMoves.discount(player, move));
        pool.spentAt = player.m_9236_().m_46467_();
        sync(player, pool);
    }

    /**
     * 5.2.8: a held move's energy poured out as it lasts ({@code amount} this tick; the Soru fruit's fire: "Gradually consumes Devil Fruit
     * energy ... Immediately stops when ... energy is depleted"): false once there is none left (creative, spectators and op mode never
     * run dry). The refill waits while it pours.
     */
    public static boolean drain(ServerPlayer player, double amount) {
        if (player.m_7500_() || player.m_5833_() || OpMode.on(player)) {
            return true;
        }
        Pool pool = pool(player);
        if (pool.energy <= 1.0E-6) {
            return false;
        }
        pool.energy = Math.max(0.0, pool.energy - Math.max(0.0, amount));
        pool.spentAt = player.m_9236_().m_46467_();
        sync(player, pool);
        return pool.energy > 1.0E-6;
    }

    static void sync(ServerPlayer player, Pool pool) {
        int whole = (int) Math.floor(pool.energy);
        if (whole != pool.sent) {
            pool.sent = whole;
            PieceNetwork.sendTo(player, new S2CEnergy((int) Math.round(pool.energy * 10.0), false));
        }
    }

    /** Refilling, after a short rest from the last move. */
    @SubscribeEvent
    public static void refill(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Pool pool = POOLS.get(player.m_20148_());
        if (pool == null) {
            if (player.f_19797_ % 20 == 0) {
                sync(player, pool(player)); // a new player's bar is told it is full
            }
            return;
        }
        if (pool.energy >= MOST) {
            if (pool.sent != (int) MOST) {
                sync(player, pool);
            }
            return;
        }
        if (player.m_9236_().m_46467_() - pool.spentAt < PAUSE) {
            return;
        }
        // 6.7.6: dehydration (server/SunaMoves) slows the refill, 14% a stack
        pool.energy = Math.min(MOST, pool.energy + REFILL * SunaMoves.recovery(player));
        sync(player, pool);
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        POOLS.remove(event.getEntity().m_20148_());
    }
}
