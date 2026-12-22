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

import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.style.FightSounds;
import com.hexhaki.piece.style.FightingStyle;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Black Leg's Diable Jambe on the server: N, in combat mode with Black Leg as the style, sets the leg alight and puts it out again.
 * While it burns every Black Leg blow is a fire blow (harder by {@link #DAMAGE}, setting what it strikes alight for {@link #BURN}
 * seconds), and with Armament Haki on the fire burns blue (Ifrit Jambe, drawn so on every client). Water puts it out, as does combat mode
 * turned off, another style or the powers taken away. Every client is told when it catches and when it dies, and again every
 * {@link #BEAT} ticks while it burns (so a player who comes near later sees it too): S2CUoFx {@link #LEG}.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BlackLeg {
    /** The leg alight: id the player, bx 1 lit (or still burning), 0 put out; by 1 blue (Armament Haki). */
    public static final int LEG = 700;
    /** A blow of a burning leg landed: x, y, z where, a the way it was kicked, by 1 blue. */
    public static final int SCORCH = 701;

    /** A blow of a burning leg hurts this many times as hard. */
    public static final float DAMAGE = 1.3F;
    /** Seconds what a burning leg strikes burns for. */
    public static final int BURN = 4;
    /** Ticks between the reminders to every client that the leg still burns. */
    public static final int BEAT = 40;
    /** The clip played as the leg is lit. */
    public static final String IGNITE_CLIP = "style_black_leg_ignite";
    /** Ticks between two crackles of the burning leg. */
    public static final int CRACKLE = 20;
    /** Ticks between two presses of N that count. */
    public static final int GAP = 10;

    static final class State {
        boolean lit;
        boolean blue;
        long since;
        long beat;
        /** Lit from the Fruit preset through the secondary-preset key: it burns on until put out, whatever the preset. */
        boolean secondary;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());

    private BlackLeg() {
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** Whether {@code user}'s leg burns now (a player of Black Leg who lit it). */
    public static boolean burning(LivingEntity user) {
        if (!(user instanceof ServerPlayer player)) {
            return false;
        }
        State s = STATES.get(player.m_20148_());
        return s != null && s.lit;
    }

    /** Whether {@code user}'s burning leg burns blue. */
    public static boolean blue(LivingEntity user) {
        if (!(user instanceof ServerPlayer player)) {
            return false;
        }
        State s = STATES.get(player.m_20148_());
        return s != null && s.lit && s.blue;
    }

    /** server/StyleServer: N pressed by a fighter of Black Leg in combat mode. */
    public static void toggle(ServerPlayer player) {
        State s = STATES.computeIfAbsent(player.m_20148_(), k -> new State());
        long now = now(player);
        if (now - s.since < GAP) {
            return;
        }
        if (s.lit) {
            out(player, s, now);
        } else if (!player.m_20069_()) {
            s.lit = true;
            s.secondary = !StyleServer.inCombat(player); // 6.2.5: lit from the Fruit preset (the secondary key): it burns on until put out
            s.blue = IronFist.armament(player);
            s.since = now;
            s.beat = now;
            Vec3 at = player.m_20182_();
            ItoMoves.fx(player, LEG, player.m_19879_(), at, Vec3.f_82478_, 1, s.blue ? 1 : 0, 0, 0);
            ItoMoves.sound(player, at, FightSounds.FLAME_IGNITE, 1.0F, s.blue ? 1.15F : 1.0F);
            // the Conqueror's lightning off the leg as it catches (Conqueror's Haki and Ryou on)
            ItoMoves.lightning(player, at.m_82520_(0.0, 0.6, 0.0));
            if (!StyleServer.busy(player)) {
                FruitUtil.animate(player, IGNITE_CLIP, 2); // a quick turn on the standing foot, the leg drawn up alight
            }
        }
    }

    static void out(ServerPlayer player, State s, long now) {
        s.lit = false;
        s.since = now;
        Vec3 at = player.m_20182_();
        ItoMoves.fx(player, LEG, player.m_19879_(), at, Vec3.f_82478_, 0, s.blue ? 1 : 0, 0, 0);
        ItoMoves.sound(player, at, FightSounds.FLAME_OUT, 0.8F, 1.0F);
    }

    /** The leg put out at once (combat mode off, the powers taken away). */
    public static void forget(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s != null && s.lit) {
            out(player, s, now(player));
        }
    }

    /**
     * server/StyleCombat: a Black Leg blow of {@code user} landed on {@code target} at {@code at}, kicked along {@code look}: a burning
     * leg sets it alight and shows the scorch (with the Conqueror's lightning, Conqueror's Haki and Ryou on).
     */
    public static void scorch(LivingEntity user, LivingEntity target, Vec3 at, Vec3 look) {
        if (!(user instanceof ServerPlayer player) || !burning(player)) {
            return;
        }
        target.m_20254_(BURN);
        ItoMoves.fx(player, SCORCH, player.m_19879_(), at, look, 0, blue(player) ? 1 : 0, 0, 0); // (its roar: the blow's, StyleCombat)
        ItoMoves.lightning(player, at);
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        State s = STATES.get(player.m_20148_());
        if (s == null || !s.lit) {
            return;
        }
        long now = now(player);
        PieceProfile profile = ProfileServer.of(player);
        if (!player.m_6084_() || player.m_20069_() || profile.style() != FightingStyle.BLACK_LEG
            || !StyleServer.inCombat(player) && !s.secondary) {
            out(player, s, now); // water, another style, combat mode off (not lit from the Fruit preset) or dead: the fire dies
            return;
        }
        if ((now - s.since) % CRACKLE == 0) {
            ItoMoves.sound(player, player.m_20182_(), FightSounds.FLAME_CRACKLE, 0.5F, s.blue ? 1.15F : 1.0F); // the leg crackles as it burns
        }
        boolean blue = IronFist.armament(player);
        if (blue != s.blue || now - s.beat >= BEAT) {
            s.blue = blue; // Armament Haki turned on or off while it burns: the fire turns with it
            s.beat = now;
            ItoMoves.fx(player, LEG, player.m_19879_(), player.m_20182_(), Vec3.f_82478_, 1, s.blue ? 1 : 0, 0, 1);
        }
    }

    @SubscribeEvent
    public static void stopping(net.minecraftforge.event.server.ServerStoppingEvent event) {
        STATES.clear();
    }

    @SubscribeEvent
    public static void loggedOut(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        STATES.remove(event.getEntity().m_20148_());
    }
}
