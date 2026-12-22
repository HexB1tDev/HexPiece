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

import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.fruit.Fruits;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.pika.PikaSounds;
import com.hexhaki.fx.Impact;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.7.8: the Pika Pika no Mi's moves (server/PikaKit), as Borsalino uses them. Every hit, throw and move of the player is worked out
 * here on the server's ticks, each in step with its animation (tools/pika_anims.py keeps the same beats); what everyone sees is sent
 * as {@link S2CUoFx} kinds from {@link #LASER} on (client/pika/PikaFx draws them in 3D).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class PikaMoves {
    // ---- what the client draws (S2CUoFx kinds; 32 and up are the Light fruit's)
    /** A quick laser: x, y, z the fingertip, a where it struck, size its width. */
    public static final int LASER = 32;
    /** Light gathering at the fingertip (user), and let go. */
    public static final int CHARGE_ON = 33;
    public static final int CHARGE_OFF = 34;
    /** The charged beam: x, y, z the fingertip, a its end, size its width. */
    public static final int BEAM = 35;
    /** Light blowing up: x, y, z, size its radius. */
    public static final int BURST = 36;
    /** A kick or a cut landing: x, y, z where, a the way it went, ticks the step, size 1 when it struck someone. */
    public static final int KICK = 37;
    /** Yata no Kagami forming between the hands (user). */
    public static final int YATA_FORM = 38;
    /** Yata no Kagami's way: x, y, z from (the feet), a to. */
    public static final int YATA_PATH = 39;
    /** Yasakani no Magatama on and off (user): the light in the crossed hands. */
    public static final int VOLLEY_ON = 40;
    public static final int VOLLEY_OFF = 41;
    /** One bead: x, y, z from, a where it lands, ticks its flight, size its size. */
    public static final int BEAD = 42;
    /** Ama no Murakumo out (user, ticks how long) and away. */
    public static final int SWORD_ON = 43;
    public static final int SWORD_OFF = 44;
    /** A cut of the sword: x, y, z the hips, a the swing's axis, b (start, sweep, radius), ticks the cut. */
    public static final int SLASH = 45;
    /** The wave of light the fifth cut throws: x, y, z, a its step a tick, ticks its flight, size its width. */
    public static final int WAVE = 46;
    /** The light gathering in the leg (user), and let go. */
    public static final int KICK_CHARGE_ON = 47;
    public static final int KICK_CHARGE_OFF = 48;
    /** The speed-of-light kick: x, y, z from, a where it landed, id the one kicked (-1 none), size the charge. */
    public static final int LIGHT_KICK = 49;
    /** One clone: x, y, z where it rises from, a where it runs to, id who it runs at (-1 a place), ticks its number. */
    public static final int CLONE = 51;
    /** A blow through the body of light: x, y, z. */
    public static final int DODGE = 52;
    /** Falling on them as light: x, y, z where it lands, a from, size its radius. */
    public static final int DIVE = 53;
    /**
     * 2.9.6: the body gone as light (Z held): on (user; x, y, z the body's middle, a the way it goes, size blocks a tick, ticks the most it
     * lasts) and reformed (x, y, z where, a the way it was going).
     */
    public static final int LIGHT_ON = 54;
    public static final int LIGHT_OFF = 55;
    /** 2.9.6: the light reflected: x, y, z where, a the surface's normal (the way it was thrown back). */
    public static final int REFLECT = 56;
    /**
     * 2.9.6: a dash as light (the sprinting kick, the fall, the speed-of-light kick): user; x, y, z where the feet arrive, a where they
     * left, id whom it follows (-1 none), ticks how long it takes, bx how long the body hangs there after.
     */
    public static final int DASH = 57;

    // ---- numbers
    /**
     * 3.0.0 (the owner: "Z has no cooldown by the way"): Z had three uses that came back on their own and no cooldown at all (its light
     * never started one); now its cooldown (the move panel's, PikaKit.YATA's "pika_yata") starts the moment the light is a body again.
     */
    static final int Z_COOLDOWN = 80;
    /**
     * 2.9.6 (the owner: "1 Ability (Z) has to turn you into light itself, and travel in a beam where you're looking at and reflect
     * against any object/water"; asked, "Hold Z" and "Hit and pass through"): how fast the light goes (blocks a tick; the client moves
     * itself, the server's movement check allows under 10), the least and the most it lasts (ticks), how much of its speed the body
     * keeps when it reforms, and how fast a dash as light goes.
     */
    public static final double LIGHT_SPEED = 3.0;
    static final int LIGHT_MIN = 6;
    /**
     * 3.0.1 (the owner: "Also Z does not end till the user lets go of the Key"): no time limit while Z is held (it was 3 s); only a
     * 30 s safety, in case the key's release is never heard (a screen opened while holding it).
     */
    static final int LIGHT_MAX = 600;
    public static final double LIGHT_CARRY = 0.9;
    static final double DASH_SPEED = 6.0;
    static final double LASER_RANGE = 70.0;
    static final double BEAM_RANGE = 90.0;
    static final int BEAM_FULL = 40;
    /** 3.1.5: the beam drags whoever it crosses to its end at most this fast (blocks a tick), and never longer than this (ticks). */
    static final double DRAG_SPEED = 5.0;
    static final int DRAG_MOST = 12;
    static final int TAP = 6;
    static final int VOLLEY_MAX = 56;
    /**
     * 3.0.4 (the owner: "X move is causing extreme lag, and is shooting too fast, too many projectiles"): one slug every 5 ticks (was 2)
     * at {@link #VOLLEY_SPEED} blocks a tick (was 3.2), and where each lands a small flash of light (PikaFx), not a whole explosion.
     */
    static final int VOLLEY_EVERY = 5;
    static final double VOLLEY_SPEED = 2.2;
    static final int VOLLEY_WINDUP = 6;
    static final double VOLLEY_SPREAD = 8.0;
    static final int KICK_FULL = 40;
    static final double KICK_RANGE = 45.0;
    static final int CLONE_COUNT = 7;

    /** Each player's state of the kit. */
    static final class State {
        long busyUntil;
        long swordUntil;
        /** 2.9.7: Ama no Murakumo's lunge: cutting through whoever the body passes until, from where it was last tick, whom it cut. */
        long lungeUntil;
        Vec3 lungeLast;
        final java.util.Set<Integer> lungeHit = new java.util.HashSet<>();
        long chargeSince = -1;
        long kickChargeSince = -1;
        long volleySince = -1;
        boolean volleyFocus;
        int volleyBeads;
        int seed;
        /** 2.9.6: gone as light since (-1 not), let go and to reform at (0 not yet), where the body was last tick, the way it went. */
        long lightSince = -1;
        long lightStop;
        Vec3 lightLast;
        Vec3 lightWay;
        long reflectAt = -100;
        final java.util.Set<Integer> lightHit = new java.util.HashSet<>();
        /** 2.9.6: dashing as light (and hanging where it arrived) until. */
        long dashUntil;
    }

    /**
     * 3.0.9 (the owner: "while reflecting over water, the player sinks to the sea floor nearly instantly. while in yata no kagami, the
     * player NEVER suffers the effect of the sea"): the original's FruitServer.inSea asks here (PiecePatch VIRTUAL_REDIRECTS) whether the
     * player is in the water: never while their body is light (Z, its kick, a dash as light), so the sea neither sinks nor weakens
     * them nor cancels the light. 5.6.6 (the owner: "only disabled if the player is FULLY submerged in water not just touching it"):
     * otherwise only fully under water ({@link com.hexhaki.piece.FruitSea}), never while wading or swimming on top.
     */
    public static boolean inWater(net.minecraft.world.entity.player.Player player) {
        State s = STATES.get(player.m_20148_());
        if (s != null && player instanceof ServerPlayer server && moving(s, now(server))) {
            return false;
        }
        return com.hexhaki.piece.FruitSea.under(player);
    }

    /** 2.9.6: whether the body is light now (Z held, or a dash): no other move until it is a body again. */
    static boolean moving(State s, long now) {
        return s.lightSince >= 0 || now < s.dashUntil;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    private static final List<UoMoves.Live> LIVE = WorldMemory.of(new ArrayList<>());
    private static int next;

    private PikaMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, double bx, double by, double bz, double size, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(kind, id, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) a.f_82479_,
            (float) a.f_82480_, (float) a.f_82481_, (float) bx, (float) by, (float) bz, (float) size, ticks));
        // 3.1.5: with the Conqueror's Haki and Ryou on, a move with no explosion throws the Conqueror's lightning where it strikes (a kick
        // or a cut landing, the tap laser's end); explosions throw it themselves (UoMoves.explode)
        if (kind == KICK) {
            ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), at, 2.0 + size * 0.5);
        } else if (kind == LASER) {
            ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), a, 1.8);
        }
    }

    static void fx(ServerPlayer player, int kind) {
        PieceNetwork.around(player, S2CUoFx.of(kind, 0, player.m_19879_()));
    }

    static void sound(ServerPlayer player, Vec3 at, String name, float volume, float pitch) {
        // 2.9.0: the Light fruit's own web recordings (pika/PikaSounds), the original's sounds by their plain names otherwise
        SoundEvent event = name.startsWith("piece.") ? com.hexhaki.piece.PieceSounds.event(name) : Fruits.sound(name);
        if (event != null) {
            player.m_9236_().m_6263_(null, at.f_82479_, at.f_82480_, at.f_82481_, event, SoundSource.PLAYERS, volume, pitch);
        }
    }

    static boolean ready(ServerPlayer player, FruitMove move) {
        // 3.2.0: and the fruit energy for it (server/FruitEnergy)
        return move.cooldown() == null || FruitData.ready(player, move.cooldown()) && FruitEnergy.afford(player, move);
    }

    static void cool(ServerPlayer player, FruitMove move, int ticks) {
        FruitEnergy.spend(player, move, ticks); // 3.2.0: the move began: its energy is spent
        FruitData.cooldown(player, move.cooldown(), ticks);
        FruitServer.sync(player);
    }

    static void animate(ServerPlayer player, String name) {
        HakiServerController.animate(player, name, 1);
    }

    static void later(ServerPlayer player, int ticks, Runnable action) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        LIVE.add(new UoMoves.Later(level, now(player) + ticks, () -> {
            if (player.m_6084_()) {
                action.run();
            }
        }));
    }

    static boolean sneak(int flags) {
        return (flags & 1) != 0;
    }

    static boolean sword(ServerPlayer player) {
        return state(player).swordUntil > now(player);
    }

    // ------------------------------------------------------------------------------------------------------ aiming

    /** The right fingertip, out in front of the right shoulder at the eye's height less a little. */
    static Vec3 fingertip(ServerPlayer player) {
        Vec3 look = player.m_20154_();
        Vec3 side = look.m_82537_(new Vec3(0, 1, 0));
        side = side.m_82556_() < 1.0E-6 ? new Vec3(1, 0, 0) : side.m_82541_();
        return player.m_146892_().m_82549_(look.m_82490_(0.9)).m_82549_(side.m_82490_(0.36)).m_82520_(0.0, -0.22, 0.0);
    }

    /** The foe under the crosshair within {@code range} (a few degrees' allowance), or null. */
    static LivingEntity aimed(ServerPlayer player, double range, double slack) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        Vec3 end = eye.m_82549_(look.m_82490_(range));
        BlockHitResult wall = level.m_45547_(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double reach = wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_().m_82554_(eye) : range;
        Predicate<LivingEntity> foe = other -> FruitUtil.foe(player, other);
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity body : level.m_6443_(LivingEntity.class, UoMoves.box(eye, eye.m_82549_(look.m_82490_(reach))).m_82400_(slack * reach + 2.0),
            e -> e != player && e.m_6084_() && !e.m_5833_() && foe.test(e) && !BlockHomieServer.mine(player, e))) {
            Vec3 rel = StyleCombat.middle(body).m_82546_(eye);
            double along = rel.m_82526_(look);
            if (along < 0.5 || along > reach + 1.0) {
                continue;
            }
            double off = rel.m_82546_(look.m_82490_(along)).m_82553_();
            if (off > body.m_20205_() * 0.5 + 0.6 + along * slack) {
                continue;
            }
            double score = off / Math.max(1.0, along) + along * 0.002;
            if (score < bestScore) {
                bestScore = score;
                best = body;
            }
        }
        return best;
    }

    /** Where the eye's line meets a block within {@code range}, or its end. */
    static Vec3 point(ServerPlayer player, double range) {
        Vec3 eye = player.m_146892_();
        Vec3 end = eye.m_82549_(player.m_20154_().m_82490_(range));
        BlockHitResult wall = player.m_9236_().m_45547_(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_() : end;
    }

    static List<LivingEntity> foes(ServerPlayer player, Vec3 at, double radius) {
        Predicate<LivingEntity> foe = other -> FruitUtil.foe(player, other);
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity body : player.m_9236_().m_6443_(LivingEntity.class, UoMoves.box(at, at).m_82400_(radius + 1.0),
            e -> e != player && e.m_6084_() && !e.m_5833_() && foe.test(e) && !BlockHomieServer.mine(player, e))) {
            if (StyleCombat.middle(body).m_82554_(at) <= radius + body.m_20205_() * 0.5) {
                out.add(body);
            }
        }
        return out;
    }

    /** A hit: damage, then a throw (and Impact's weight). */
    static boolean hit(ServerPlayer player, LivingEntity body, float damage, Vec3 thrown, boolean heavy) {
        DamageSource source = StyleCombat.of(player);
        body.f_19802_ = 0;
        if (!body.m_6469_(source, damage)) {
            return false;
        }
        Impact.hit(player, body, StyleCombat.spec(heavy ? com.hexhaki.piece.style.Hit.Weight.HEAVY : com.hexhaki.piece.style.Hit.Weight.MEDIUM,
            thrown));
        return true;
    }

    /** Every foe in front within {@code reach} and {@code degrees} of the look: hit; returns how many. */
    static int cone(ServerPlayer player, double reach, double degrees, float damage, Vec3 thrown, boolean heavy) {
        ShipStrikes.ahead(player, reach, degrees, damage); // 5.4.0: the ships it meets
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        double cos = Math.cos(Math.toRadians(degrees));
        int n = 0;
        for (LivingEntity body : foes(player, eye.m_82549_(look.m_82490_(reach * 0.5)), reach)) {
            Vec3 rel = StyleCombat.middle(body).m_82546_(eye);
            double d = rel.m_82553_();
            if (d > reach + body.m_20205_() * 0.5 || d > 0.5 && rel.m_82490_(1.0 / d).m_82526_(look) < cos) {
                continue;
            }
            n += hit(player, body, damage, thrown, heavy) ? 1 : 0;
        }
        return n;
    }

    /** Light blowing up at {@code at}: damage falling off, a throw out; nothing broken (the owner's world stays). */
    static void burst(ServerPlayer player, Vec3 at, double radius, float damage, double knock) {
        UoMoves.explode(player, (ServerLevel) player.m_9236_(), at, new Vec3(0, 1, 0), radius, damage, 0, knock);
        fx(player, BURST, 0, at, Vec3.f_82478_, 0, 0, 0, radius, 0);
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    static void press(ServerPlayer player, int slot, int flags) {
        if (moving(state(player), now(player))) {
            return; // 2.9.6: light has no hands: nothing else until it is a body again
        }
        if (slot == PikaKit.YATA.slot()) {
            light(player); // 2.9.6: held, the body goes as light where it looks, reflected off whatever it meets
        } else if (slot == PikaKit.YASAKANI.slot()) {
            volley(player, sneak(flags));
        } else if (slot == PikaKit.MURAKUMO.slot()) {
            lunge(player);
        } else if (slot == PikaKit.LIGHT_KICK.slot()) {
            kickCharge(player);
        } else if (slot == PikaKit.CLONES.slot()) {
            clones(player);
        }
    }

    static void release(ServerPlayer player, int slot) {
        State s = state(player);
        if (slot == PikaKit.YASAKANI.slot() && s.volleySince >= 0) {
            stopVolley(player);
        } else if (slot == PikaKit.LIGHT_KICK.slot() && s.kickChargeSince >= 0) {
            lightKick(player);
        } else if (slot == PikaKit.YATA.slot() && s.lightSince >= 0) {
            // 2.9.6: let go: it reforms (a tap still goes LIGHT_MIN ticks)
            long at = s.lightSince + LIGHT_MIN;
            if (now(player) >= at) {
                lightOff(player);
            } else {
                s.lightStop = at;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ LMB: nothing

    /**
     * 2.9.7 (the owner: "get rid of the M1s entirely, of the light fruit"): the attack button does nothing with the Light fruit: no kicks,
     * no sprinting kick, no fall from the air, no cuts of the sword (Ama no Murakumo is a move of its own now, C).
     */
    static void attack(ServerPlayer player, int flags) {
    }

    /** Beside {@code target}, on the side toward the player, {@code gap} blocks off, facing it. */
    static Vec3 beside(ServerPlayer player, LivingEntity target, double gap) {
        Vec3 t = target.m_20182_();
        Vec3 back = player.m_20182_().m_82546_(t);
        back = new Vec3(back.f_82479_, 0, back.f_82481_);
        back = back.m_82556_() < 1.0E-6 ? player.m_20154_().m_82490_(-1) : back.m_82541_();
        return room(player, t, t.m_82549_(back.m_82490_(gap + target.m_20205_() * 0.5)));
    }

    /** {@code to}, or short of the first block between {@code from} and it (the player's box must fit). */
    static Vec3 room(ServerPlayer player, Vec3 from, Vec3 to) {
        Vec3 eyeFrom = from.m_82520_(0, 1.0, 0);
        Vec3 eyeTo = to.m_82520_(0, 1.0, 0);
        BlockHitResult wall = player.m_9236_().m_45547_(new ClipContext(eyeFrom, eyeTo, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 at = to;
        if (wall.m_6662_() == HitResult.Type.BLOCK) {
            Vec3 way = eyeTo.m_82546_(eyeFrom);
            double length = way.m_82553_();
            double keep = Math.max(0.0, wall.m_82450_().m_82554_(eyeFrom) - 0.8);
            at = length < 1.0E-6 ? from : from.m_82549_(way.m_82490_(keep / length));
        }
        for (int up = 0; up < 3; up++) {
            AABB box = player.m_20191_().m_82383_(at.m_82546_(player.m_20182_()));
            if (player.m_9236_().m_45756_(player, box)) {
                return at;
            }
            at = at.m_82520_(0, 1.0, 0);
        }
        return from;
    }

    // ------------------------------------------------------------------------------------------------------ RMB: the laser, the beam

    static void use(ServerPlayer player, int flags) {
        State s = state(player);
        long now = now(player);
        if (s.chargeSince >= 0 || s.volleySince >= 0 || s.kickChargeSince >= 0 || now < s.busyUntil || moving(s, now)) {
            return;
        }
        s.chargeSince = now;
        animate(player, "pika_laser_charge");
        fx(player, CHARGE_ON);
    }

    static void useUp(ServerPlayer player) {
        State s = state(player);
        if (s.chargeSince < 0) {
            return;
        }
        long held = now(player) - s.chargeSince;
        s.chargeSince = -1;
        fx(player, CHARGE_OFF);
        if (held < TAP) {
            if (ready(player, PikaKit.LASER)) {
                quickLaser(player);
            } else {
                animate(player, "pika_laser_end");
            }
        } else {
            beam(player, (float) Math.min(1.0, held / (double) BEAM_FULL));
        }
    }

    /** A finger pointed and a laser out of its tip: where it strikes, it blows up. */
    static void quickLaser(ServerPlayer player) {
        cool(player, PikaKit.LASER, 10);
        state(player).busyUntil = now(player) + 6;
        animate(player, "pika_laser");
        later(player, 2, () -> {
            Vec3 from = fingertip(player);
            LivingEntity target = aimed(player, LASER_RANGE, 0.02);
            Vec3 to = target != null ? StyleCombat.middle(target) : point(player, LASER_RANGE);
            fx(player, LASER, 0, from, to, 0, 0, 0, 0.22, 0);
            sound(player, from, PikaSounds.LASER, 1.0F, 1.0F);
            ShipStrikes.line(player, from, to, 0.4, 4.0F); // 5.4.0: the ships it burns through
            if (target != null) {
                hit(player, target, 4.0F, player.m_20154_().m_82490_(0.4).m_82520_(0, 0.25, 0), false);
            }
            // 3.0.2 (the owner: "the Right click (tap) should just be the laser (small) no explosion at the end"): only the laser and
            // its glint where it struck (LightArt.laser); no blast, no explosion sound
        });
    }

    /**
     * The light gathered at the fingertip let go: a beam burning through everything in its way, blowing up at its end. 3.1.5 (the owner:
     * "I think the beam should drag entities to the end of it and then explode, like the magma hound does"): whoever it crosses is burned
     * and dragged along it to its end ({@link #DRAG_SPEED} blocks a tick at most, all there by the same tick), and the end blows up the
     * moment they arrive, throwing them out.
     */
    static void beam(ServerPlayer player, float charge) {
        if (!ready(player, PikaKit.LASER)) {
            animate(player, "pika_laser_end");
            return;
        }
        cool(player, PikaKit.LASER, 40 + (int) (40 * charge));
        state(player).busyUntil = now(player) + 10;
        animate(player, "pika_laser_fire");
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 from = fingertip(player);
        Vec3 look = player.m_20154_();
        Vec3 to = point(player, BEAM_RANGE);
        double width = 0.7 + 1.3 * charge;
        fx(player, BEAM, 0, from, to, 0, 0, 0, width, 0);
        sound(player, from, PikaSounds.BEAM, 2.0F, 1.0F);
        double length = to.m_82554_(from);
        Vec3 way = to.m_82546_(from).m_82541_();
        ShipStrikes.line(player, from, to, width, 6.0F + 8.0F * charge); // 5.4.0: the ships it burns through
        List<LivingEntity> caught = new ArrayList<>();
        for (LivingEntity body : level.m_6443_(LivingEntity.class, UoMoves.box(from, to).m_82400_(width + 1.0),
            e -> e != player && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(player, e))) {
            Vec3 rel = StyleCombat.middle(body).m_82546_(from);
            double along = rel.m_82526_(way);
            if (along < 0 || along > length || rel.m_82546_(way.m_82490_(along)).m_82553_() > width + body.m_20205_() * 0.5) {
                continue;
            }
            hit(player, body, 6.0F + 8.0F * charge, way.m_82490_(0.2), false);
            caught.add(body);
        }
        // where they are dragged to: just short of the end (a wall's face, not inside it); how long it takes the farthest of them
        Vec3 end = to.m_82546_(way.m_82490_(Math.min(1.2, length * 0.5)));
        double farthest = 0.0;
        for (LivingEntity body : caught) {
            farthest = Math.max(farthest, StyleCombat.middle(body).m_82554_(end));
        }
        int drag = caught.isEmpty() ? 1 : (int) Math.max(3, Math.min(DRAG_MOST, Math.ceil(farthest / DRAG_SPEED)));
        LIVE.add(new UoMoves.Live() {
            int age;

            @Override
            public boolean tick(long t) {
                this.age++;
                if (this.age >= drag || !player.m_6084_()) {
                    // 3.0.5: 5 to 13 blocks, thrown 2.6 to 6 times as hard; 3.0.2: the blast is its own lingering burst
                    double radius = 5.0 + 8.0 * charge;
                    UoMoves.explode(player, level, to, look, radius, 5.0F + 7.0F * charge, 0, 2.6 + 3.4 * charge);
                    fx(player, BURST, 0, to, Vec3.f_82478_, 0, 0, 0, 3.0 + 5.0 * charge, 0);
                    Impact.quake(level, to, radius * 4.0, (float) Math.min(1.0, radius / 6.0), 12);
                    sound(player, to, PikaSounds.EXPLODE, 2.2F, 0.9F);
                    return true;
                }
                int left = Math.max(1, drag - this.age);
                for (LivingEntity body : caught) {
                    if (!body.m_6084_()) {
                        continue;
                    }
                    Vec3 want = end.m_82546_(StyleCombat.middle(body));
                    double d = want.m_82553_();
                    Vec3 v = d < 1.0E-3 ? Vec3.f_82478_ : want.m_82490_(Math.min(DRAG_SPEED, d / left) / d);
                    body.m_20334_(v.f_82479_, v.f_82480_, v.f_82481_);
                    body.f_19864_ = true;
                    body.f_19789_ = 0.0F;
                }
                return false;
            }

            @Override
            public ServerLevel level() {
                return level;
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ Z: Yata no Kagami

    /** The middle of the body (where the light is drawn while it is light). */
    static Vec3 centre(ServerPlayer player) {
        return player.m_20182_().m_82520_(0.0, 0.9, 0.0);
    }

    /**
     * 2.9.6 (the owner: "1 Ability (Z) has to turn you into light itself, and travel in a beam where you're looking at and reflect against
     * any object/water"; asked, they chose to hold Z and for the light to strike whoever it meets and go on through): Z pressed, the body
     * is light at once, the way the player looks, {@link #LIGHT_SPEED} blocks a tick. As at Egghead it is reflected off whatever it meets,
     * every block at any angle and the sea, so light thrown at the water comes back up off it. The player's own client moves the body
     * (client/pika/PikaFx.Glide: the game's own movement and collisions, so it is smooth on screen and the server's movement check agrees),
     * the server follows where it went: whoever the light passes through is struck once, every reflection seen and heard by everyone.
     * Let go of Z (a tap still lasts {@link #LIGHT_MIN} ticks; 3.0.1: held, it lasts as long as it is held) it is a body again where the light is,
     * keeping {@link #LIGHT_CARRY} of its speed. 3.0.0: its cooldown ({@link #Z_COOLDOWN}) starts as it is a body again.
     */
    static void light(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil || s.volleySince >= 0 || s.chargeSince >= 0 || s.kickChargeSince >= 0 || moving(s, now)
            || !ready(player, PikaKit.YATA) || player.m_20159_()) {
            return;
        }
        Vec3 look = player.m_20154_();
        s.lightSince = now;
        s.lightStop = 0;
        s.lightLast = centre(player);
        s.lightWay = look;
        s.reflectAt = -100; // never Long.MIN_VALUE: now - it would overflow
        s.lightHit.clear();
        player.f_19789_ = 0.0F;
        fx(player, LIGHT_ON, 0, s.lightLast, look, 0, 0, 0, LIGHT_SPEED, LIGHT_MAX);
        sound(player, s.lightLast, PikaSounds.ZIP, 1.0F, 1.0F);
    }

    /** A tick of the body as light: whoever it went through struck, a reflection seen and heard, reformed when its time is up. */
    static void lightTick(ServerPlayer player, State s, long now) {
        player.f_19789_ = 0.0F;
        Vec3 c = centre(player);
        Vec3 d = c.m_82546_(s.lightLast);
        double length = d.m_82553_();
        if (length > 0.05) {
            Vec3 way = d.m_82490_(1.0 / length);
            // 2.9.9 (the owner: "when Z collides with an entity it should be a kick like the reference I sent causing ragdoll after the
            // kick and a ton of knockback"): the first one the light meets is kicked, and the light is a body again there
            // 3.0.0 (the owner: "currently im stopping a bit after it, or on the side"): the server hears where the body is a tick late
            // and the light goes 3 blocks a tick, so it also looks a tick ahead (never through a wall), and zKick puts him in front
            LivingEntity first = null;
            double nearest = Double.MAX_VALUE;
            Vec3 ahead = c.m_82549_(way.m_82490_(LIGHT_SPEED));
            for (LivingEntity body : crossed(player, s.lightLast, ahead, 1.2)) {
                double along = StyleCombat.middle(body).m_82546_(s.lightLast).m_82526_(way);
                if (!s.lightHit.contains(body.m_19879_()) && along < nearest && seen(player, c, StyleCombat.middle(body))) {
                    nearest = along;
                    first = body;
                }
            }
            if (first != null) {
                zKick(player, s, first, way);
                return;
            }
            // light goes straight: a turn of more than a few degrees between two ticks is a reflection, at the corner
            if (length > 0.4) {
                if (s.lightWay != null && way.m_82526_(s.lightWay) < 0.985 && now - s.reflectAt > 1) {
                    Vec3 n = way.m_82546_(s.lightWay);
                    n = n.m_82556_() < 1.0E-6 ? new Vec3(0, 1, 0) : n.m_82541_();
                    fx(player, REFLECT, 0, s.lightLast, n, 0, 0, 0, 1.0, 0);
                    sound(player, s.lightLast, PikaSounds.REFLECT, 0.8F, 0.9F + player.m_9236_().m_213780_().m_188501_() * 0.25F);
                    s.reflectAt = now;
                }
                s.lightWay = way;
            }
        }
        s.lightLast = c;
        if (now - s.lightSince >= LIGHT_MAX || s.lightStop > 0 && now >= s.lightStop) {
            lightOff(player);
        }
    }

    /**
     * 2.9.9 (the owner, with a frame of Kizaru's light-speed kick sending Gear 5 Luffy flying: "when Z collides with an entity it should
     * be a kick like the reference I sent causing ragdoll after the kick and a ton of knockback"): the light meets {@code target} and is
     * Kizaru again, a flying kick driven into them (pika_z_kick), hanging there while it lands ({@link #Z_KICK_HOLD}); they are thrown
     * far along the light's way ({@link #Z_KICK_THROW}) with a trail of light, and knocked down where they land, ragdolled, for the rest
     * of {@link #Z_KICK_STUN} ticks (HakiFalls, as Blast Breath's blast does).
     */
    static void zKick(ServerPlayer player, State s, LivingEntity target, Vec3 way) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        long now = now(player);
        s.lightHit.add(target.m_19879_());
        s.lightSince = -1;
        s.lightStop = 0;
        cool(player, PikaKit.YATA, Z_COOLDOWN);
        s.dashUntil = now + Z_KICK_GLIDE + Z_KICK_HOLD;
        s.busyUntil = Math.max(s.busyUntil, now + Z_KICK_GLIDE + Z_KICK_HOLD);
        Vec3 flat = new Vec3(way.f_82479_, 0, way.f_82481_);
        if (flat.m_82556_() < 1.0E-4) {
            // straight down (or up) onto them: in front of them on the side he is on
            Vec3 side = target.m_20182_().m_82546_(player.m_20182_());
            flat = new Vec3(side.f_82479_, 0, side.f_82481_);
        }
        flat = flat.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : flat.m_82541_();
        // 3.0.0 (the owner: "when kicking, the player stops directly infront of the entity looking at it. currently im stopping a bit
        // after it, or on the side"; "sometimes looking behind me"): where he stands to kick is worked out here, directly in front of
        // them on the side the light came from, high enough that the kick meets their chest; his own client carries him there in
        // Z_KICK_GLIDE ticks (following them if they move) and turns him to them from there, and the kick lands as he arrives
        Vec3 t0 = target.m_20182_();
        // 3.0.1 (the owner: "If Z hits from above the entity make it slams the entity downwards, not to the side with a downwards kick
        // animation"): the light coming down on them steeply (or from over their head): he is over them, just in front, and drives an
        // axe kick down onto them (pika_z_slam), slamming them into the ground
        boolean above = way.f_82480_ < Z_SLAM_STEEP || player.m_20186_() > t0.f_82480_ + target.m_20206_() * 0.9;
        Vec3 stand;
        if (above) {
            Vec3 over = t0.m_82520_(0, target.m_20206_() * 0.5, 0);
            stand = room(player, over, t0.m_82546_(flat.m_82490_(target.m_20205_() * 0.5 + 0.35)).m_82520_(0, target.m_20206_() + 0.15, 0));
        } else {
            double lift = Math.max(0.0, target.m_20206_() * 0.6 - 1.15);
            stand = room(player, t0, t0.m_82546_(flat.m_82490_(target.m_20205_() * 0.5 + Z_KICK_GAP)).m_82520_(0, lift, 0));
        }
        Vec3 at = stand.m_82520_(0, 0.9, 0);
        fx(player, LIGHT_OFF, target.m_19879_(), at, way, Z_KICK_HOLD, Z_KICK_GLIDE, 0, 0, 0);
        if (above) {
            animate(player, "pika_z_slam"); // its heel comes down on its tick 2, as he arrives
        } else {
            later(player, Z_KICK_GLIDE - 1, () -> animate(player, "pika_z_kick"));
        }
        Vec3 aim = flat;
        later(player, Z_KICK_GLIDE, () -> kicked(player, target, aim, level, above));
    }

    /** 3.0.1: how steeply down (the light's way's y) the light must come for its kick to be a slam. */
    static final double Z_SLAM_STEEP = -0.55;

    /** 3.0.1: the ground under {@code body} (within {@code depth} blocks), or its feet. */
    static Vec3 point(LivingEntity body, double depth) {
        Vec3 feet = body.m_20182_();
        BlockHitResult ground = body.m_9236_().m_45547_(new ClipContext(feet.m_82520_(0, 0.2, 0), feet.m_82520_(0, -depth, 0),
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, body));
        return ground.m_6662_() == HitResult.Type.BLOCK ? ground.m_82450_() : feet;
    }

    /** Whether nothing solid stands between {@code from} and {@code to}. */
    static boolean seen(ServerPlayer player, Vec3 from, Vec3 to) {
        return player.m_9236_().m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).m_6662_()
            != HitResult.Type.BLOCK;
    }

    /** Z's kick landing: they go far along {@code flat} with a trail of light, and are knocked down where they land. */
    static void kicked(ServerPlayer player, LivingEntity target, Vec3 flat, ServerLevel level, boolean slam) {
        if (!target.m_6084_()) {
            return;
        }
        long now = now(player);
        Vec3 at = centre(player);
        // a slam drives them straight down into the ground (a burst of light where they hit it); a kick throws them far along the way
        Vec3 thrown = slam ? new Vec3(flat.f_82479_ * 0.3, -Z_KICK_THROW * 0.7, flat.f_82481_ * 0.3) : flat.m_82490_(Z_KICK_THROW).m_82520_(0, 1.15, 0);
        Vec3 struck = slam ? new Vec3(target.m_20185_(), target.m_20186_() + target.m_20206_() * 0.85, target.m_20189_()) : StyleCombat.middle(target);
        if (slam) {
            Vec3 ground = point(target, 6.0);
            fx(player, BURST, 0, ground, Vec3.f_82478_, 0, 0, 0, 2.6, 0);
            Impact.quake(level, ground, 30.0, 1.0F, 16);
            sound(player, ground, PikaSounds.EXPLODE, 1.4F, 1.1F);
        }
        if (hit(player, target, Z_KICK_DAMAGE, thrown, true)) {
            long start = now;
            LIVE.add(new UoMoves.Live() {
                int age;

                @Override
                public boolean tick(long t) {
                    this.age++;
                    if (!target.m_6084_()) {
                        return true;
                    }
                    if (this.age > (slam ? 1 : 4) && target.m_20096_() || this.age >= 40) {
                        HakiFalls.knockDown(level, target, (int) Math.max(40L, Z_KICK_STUN - (t - start)), false);
                        return true;
                    }
                    return false;
                }

                @Override
                public ServerLevel level() {
                    return level;
                }
            });
        }
        fx(player, LIGHT_KICK, target.m_19879_(), at, player.m_20182_(), thrown.f_82479_, thrown.f_82480_, thrown.f_82481_, 1.0, 0);
        fx(player, KICK, 0, struck, flat, 0, 0, 0, 3, 8);
        Impact.quake(level, struck, 28.0, 0.9F, 14);
        sound(player, struck, PikaSounds.KICK_BLAST, 1.8F, 0.9F);
    }

    /**
     * 2.9.9: Z's kick: how long he hangs where it lands (ticks), how hard they are thrown (blocks a tick), the blow, the ragdoll (ticks).
     * 3.0.0: how long the glide to the spot in front of them takes (ticks), and how far in front of their side he stands (blocks).
     */
    static final int Z_KICK_HOLD = 8;
    static final int Z_KICK_GLIDE = 2;
    static final double Z_KICK_GAP = 0.85;
    static final double Z_KICK_THROW = 4.6;
    static final float Z_KICK_DAMAGE = 9.0F;
    static final int Z_KICK_STUN = 100;

    /** The light a body again, where it is. */
    static void lightOff(ServerPlayer player) {
        State s = state(player);
        if (s.lightSince < 0) {
            return;
        }
        s.lightSince = -1;
        s.lightStop = 0;
        cool(player, PikaKit.YATA, Z_COOLDOWN);
        Vec3 way = s.lightWay != null ? s.lightWay : player.m_20154_();
        Vec3 at = centre(player);
        fx(player, LIGHT_OFF, 0, at, way, 0, 0, 0, 0, 0);
        sound(player, at, PikaSounds.ZIP, 0.8F, 1.3F);
        s.busyUntil = Math.max(s.busyUntil, now(player) + 3);
    }

    /** Every foe within {@code reach} of the light's way from {@code a} to {@code b}. */
    static List<LivingEntity> crossed(ServerPlayer player, Vec3 a, Vec3 b, double reach) {
        List<LivingEntity> out = new ArrayList<>();
        Vec3 way = b.m_82546_(a);
        double length = way.m_82553_();
        if (length < 1.0E-6) {
            return out;
        }
        Vec3 unit = way.m_82490_(1.0 / length);
        for (LivingEntity body : player.m_9236_().m_6443_(LivingEntity.class, UoMoves.box(a, b).m_82400_(reach + 1.0),
            e -> e != player && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(player, e))) {
            Vec3 rel = StyleCombat.middle(body).m_82546_(a);
            double along = Math.max(0.0, Math.min(length, rel.m_82526_(unit)));
            if (rel.m_82546_(unit.m_82490_(along)).m_82553_() <= body.m_20205_() * 0.5 + reach) {
                out.add(body);
            }
        }
        return out;
    }

    /**
     * 2.9.6 (the owner: "rework all of his abilities to be smooth"): across to {@code to} as light, no longer in one jump (a teleport
     * snapped the view): the player's own client carries the body there over a few ticks ({@link #DASH_SPEED} blocks a tick, following
     * {@code target} if it moves) and holds it there {@code hold} ticks; the body is light on the way. Returns the ticks it takes.
     */
    static int dash(ServerPlayer player, Vec3 to, LivingEntity target, int hold) {
        return dash(player, to, target, hold, DASH_SPEED, false);
    }

    /** As {@link #dash(ServerPlayer, Vec3, LivingEntity, int)}, {@code speed} blocks a tick; {@code seen}: the body is not light on the way. */
    static int dash(ServerPlayer player, Vec3 to, LivingEntity target, int hold, double speed, boolean seen) {
        State s = state(player);
        Vec3 from = player.m_20182_();
        int ticks = Math.max(2, (int) Math.ceil(to.m_82554_(from) / speed));
        s.dashUntil = now(player) + ticks + hold;
        player.f_19789_ = 0.0F;
        fx(player, DASH, target != null ? target.m_19879_() : -1, to, from, hold, seen ? 1 : 0, 0, 0, ticks);
        return ticks;
    }

    // ------------------------------------------------------------------------------------------------------ X: Yasakani no Magatama

    static void volley(ServerPlayer player, boolean focus) {
        State s = state(player);
        long now = now(player);
        if (s.volleySince >= 0 || now < s.busyUntil || !ready(player, PikaKit.YASAKANI)) {
            return;
        }
        s.volleySince = now;
        s.volleyFocus = focus;
        s.volleyBeads = 0;
        s.seed = ++next;
        animate(player, "pika_yasakani");
        fx(player, VOLLEY_ON);
        sound(player, player.m_20182_(), PikaSounds.SPARKLE, 1.0F, 0.9F);
        // up into the air, as over Marineford and Egghead (2.9.9: held there while it pours, no flying: the only flight is Z's)
        player.m_20334_(player.m_20184_().f_82479_ * 0.3, 0.75, player.m_20184_().f_82481_ * 0.3);
        player.f_19864_ = true;
    }

    static void stopVolley(ServerPlayer player) {
        State s = state(player);
        if (s.volleySince < 0) {
            return;
        }
        long held = now(player) - s.volleySince;
        s.volleySince = -1;
        cool(player, PikaKit.YASAKANI, 80 + (int) Math.min(VOLLEY_MAX, held) * 2);
        fx(player, VOLLEY_OFF);
        animate(player, "pika_yasakani_end");
    }

    /** A tick of the torrent: three beads from the crossed hands onto the ground where the player looks (all onto one when focused). */
    static void volleyTick(ServerPlayer player, State s, long now) {
        long held = now - s.volleySince;
        // held in the air while it pours (2.9.9: as before 2.9.7; the owner: "The only flight should be through Z")
        Vec3 v = player.m_20184_();
        player.m_20334_(v.f_82479_ * 0.6, held < VOLLEY_WINDUP ? v.f_82480_ : Math.max(-0.02, v.f_82480_ * 0.3), v.f_82481_ * 0.6);
        player.f_19864_ = true;
        player.f_19789_ = 0.0F;
        if (held > VOLLEY_MAX) {
            stopVolley(player);
            return;
        }
        if (held < VOLLEY_WINDUP) {
            return;
        }
        Vec3 hands = player.m_146892_().m_82549_(player.m_20154_().m_82490_(0.7)).m_82520_(0, -0.35, 0);
        LivingEntity target = s.volleyFocus ? aimed(player, 50.0, 0.06) : null;
        Vec3 centre = target != null ? StyleCombat.middle(target) : point(player, 50.0);
        double spread = target != null ? 1.4 : VOLLEY_SPREAD;
        ServerLevel level = (ServerLevel) player.m_9236_();
        // 2.9.0 (the owner: "The X move is shooting countless projectiles. It's way too many"): one bullet every other tick (three a
        // tick before: 210 over the 3.5 s), some 25 in all; 3.0.4: one every 5 ticks, some 10 in all
        if ((held - VOLLEY_WINDUP) % VOLLEY_EVERY != 0) {
            return;
        }
        for (int i = 0; i < 1; i++) {
            int k = s.volleyBeads++;
            double a = level.m_213780_().m_188500_() * Math.PI * 2.0;
            double r = spread * Math.sqrt(level.m_213780_().m_188500_());
            Vec3 land = centre.m_82520_(Math.cos(a) * r, 0, Math.sin(a) * r);
            Vec3 way = land.m_82546_(hands);
            double length = way.m_82553_();
            int flight = Math.max(2, (int) Math.ceil(length / VOLLEY_SPEED));
            fx(player, BEAD, k, hands, land, 0, 0, 0, target != null ? 0.55 : 0.7, flight);
            sound(player, hands, PikaSounds.ZAP, 0.7F, 0.9F + level.m_213780_().m_188501_() * 0.25F);
            Vec3 step = way.m_82490_(1.0 / flight);
            LIVE.add(new UoMoves.Live() {
                int age;
                Vec3 at = hands;

                @Override
                public boolean tick(long t) {
                    this.age++;
                    Vec3 to = this.at.m_82549_(step);
                    BlockHitResult wall = level.m_45547_(new ClipContext(this.at, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
                    boolean end = this.age >= flight || wall.m_6662_() == HitResult.Type.BLOCK;
                    if (!end) {
                        for (LivingEntity body : foes(player, to, 0.9)) {
                            end = true;
                            break;
                        }
                    }
                    this.at = wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_() : to;
                    if (end) {
                        UoMoves.explode(player, level, this.at, step.m_82541_(), target != null ? 1.6 : 2.2, target != null ? 1.2F : 2.0F, 0, 0.55);
                    }
                    return end;
                }

                @Override
                public ServerLevel level() {
                    return level;
                }
            });
        }
        if (held % 4 == 0) {
            sound(player, centre, PikaSounds.POP, 0.9F, 1.3F + level.m_213780_().m_188501_() * 0.3F);
        }
    }

    // ------------------------------------------------------------------------------------------------------ C: Ama no Murakumo

    /**
     * 2.9.7 (the owner: "adapt the other abilities to your reference gifs ... scrap moves if you can make better moves"; the sword's cuts
     * on the attack button went with every M1): as at Egghead, Ama no Murakumo drawn out of the joined hands and Kizaru flying at them
     * with it thrust out ahead (pika_lunge), {@link #LUNGE_SPEED} blocks a tick, seen (not as light: the sword leads), through whoever he
     * looks at and on {@link #LUNGE_PAST} blocks beyond them (or {@link #LUNGE_RANGE} where he looks), cutting everyone the blade passes;
     * where he arrives, one wide level cut (pika_sword_1) and a wave of light, and the sword is gone.
     */
    static void lunge(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil || moving(s, now) || !ready(player, PikaKit.MURAKUMO)) {
            return;
        }
        cool(player, PikaKit.MURAKUMO, 80);
        LivingEntity target = aimed(player, LUNGE_RANGE, 0.06);
        Vec3 from = player.m_20182_();
        Vec3 to;
        if (target != null) {
            Vec3 way = target.m_20182_().m_82546_(from);
            Vec3 flat = new Vec3(way.f_82479_, 0, way.f_82481_);
            flat = flat.m_82556_() < 1.0E-6 ? player.m_20154_() : flat.m_82541_();
            to = room(player, from, target.m_20182_().m_82549_(flat.m_82490_(LUNGE_PAST + target.m_20205_() * 0.5)));
        } else {
            to = room(player, from, point(player, LUNGE_RANGE).m_82546_(player.m_20154_().m_82490_(0.8)).m_82520_(0, -0.9, 0));
        }
        int ticks = Math.max(2, (int) Math.ceil(to.m_82554_(from) / LUNGE_SPEED));
        s.busyUntil = now + LUNGE_DRAW + ticks + 10;
        s.swordUntil = now + LUNGE_DRAW + ticks + 10;
        fx(player, SWORD_ON, 0, from, Vec3.f_82478_, 0, 0, 0, 0, LUNGE_DRAW + ticks + 10);
        animate(player, "pika_lunge");
        sound(player, from, PikaSounds.SWORD_ON, 1.0F, 1.0F);
        FruitServer.sync(player);
        later(player, LUNGE_DRAW, () -> {
            dash(player, to, null, 6, LUNGE_SPEED, true);
            s.lungeUntil = now(player) + ticks + 1;
            s.lungeLast = centre(player);
            s.lungeHit.clear();
            sound(player, player.m_20182_(), PikaSounds.ZIP, 1.0F, 0.85F);
        });
        later(player, LUNGE_DRAW + ticks, () -> {
            // arrived: the wide level cut, and the wave of light it throws
            animate(player, "pika_sword_1");
            sound(player, player.m_20182_(), PikaSounds.SWING, 1.1F, 0.9F);
        });
        later(player, LUNGE_DRAW + ticks + 2, () -> {
            Vec3 look = player.m_20154_();
            Vec3 flat = new Vec3(look.f_82479_, 0, look.f_82481_);
            flat = flat.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : flat.m_82541_();
            int n = cone(player, 5.5, 85, 6.0F, flat.m_82490_(1.4).m_82520_(0, 0.35, 0), true);
            Vec3 hips = player.m_20182_().m_82520_(0, 1.1, 0).m_82549_(flat.m_82490_(0.6));
            fx(player, SLASH, 0, hips, new Vec3(0, 1, 0).m_82549_(flat.m_82490_(0.3)), -Math.PI * 0.2 + Math.toRadians(-player.m_146908_()),
                Math.PI * 1.1, 3.4, n, 1);
            sound(player, hips, n > 0 ? PikaSounds.HIT_HEAVY : PikaSounds.WHOOSH, 1.1F, 1.0F);
            wave(player, flat);
        });
    }

    /** 2.9.7: Ama no Murakumo's lunge: blocks a tick, how far it reaches, how far past the one it is aimed at, the draw (ticks). */
    static final double LUNGE_SPEED = 2.6;
    static final double LUNGE_RANGE = 26.0;
    static final double LUNGE_PAST = 2.5;
    static final int LUNGE_DRAW = 3;

    /** A tick of the lunge: whoever the blade passed through is cut once. */
    static void lungeTick(ServerPlayer player, State s) {
        Vec3 c = centre(player);
        Vec3 way = c.m_82546_(s.lungeLast);
        if (way.m_82556_() > 1.0E-4) {
            Vec3 thrown = way.m_82541_().m_82490_(1.1).m_82520_(0, 0.35, 0);
            ShipStrikes.line(player, s.lungeLast, c, 1.6, 7.0F); // 5.4.0: the blade through a hull
            for (LivingEntity body : crossed(player, s.lungeLast, c, 1.6)) {
                if (s.lungeHit.add(body.m_19879_())) {
                    hit(player, body, 7.0F, thrown, true);
                    Vec3 at = StyleCombat.middle(body);
                    fx(player, KICK, 0, at, way, 0, 0, 0, 2, 9);
                    sound(player, at, PikaSounds.HIT_HEAVY, 1.0F, 1.05F);
                }
            }
        }
        s.lungeLast = c;
    }

    /** The lunge's last cut throws a wave of light: forward 24 blocks, cutting whatever it passes. */
    static void wave(ServerPlayer player, Vec3 flat) {
        Vec3 start = player.m_20182_().m_82520_(0, 1.0, 0).m_82549_(flat.m_82490_(1.2));
        Vec3 step = flat.m_82490_(2.4);
        int life = 10;
        fx(player, WAVE, 0, start, step, 0, 0, 0, 3.0, life);
        ServerLevel level = (ServerLevel) player.m_9236_();
        long born = now(player);
        List<LivingEntity> struck = new ArrayList<>();
        LIVE.add(new UoMoves.Live() {
            int age;

            @Override
            public boolean tick(long now) {
                this.age++;
                Vec3 at = start.m_82549_(step.m_82490_(this.age));
                ShipStrikes.sphere(player, at, 2.6, 5.0F); // 5.4.0: the wave through a hull
                for (LivingEntity body : foes(player, at, 2.6)) {
                    if (!struck.contains(body)) {
                        struck.add(body);
                        hit(player, body, 5.0F, flat.m_82520_(0, 0.3, 0), true);
                    }
                }
                return this.age >= life || now - born > life + 2;
            }

            @Override
            public ServerLevel level() {
                return level;
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ V: the speed-of-light kick

    static void kickCharge(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (s.kickChargeSince >= 0 || now < s.busyUntil || s.volleySince >= 0 || !ready(player, PikaKit.LIGHT_KICK)) {
            return;
        }
        s.kickChargeSince = now;
        animate(player, "pika_light_kick_charge");
        fx(player, KICK_CHARGE_ON);
        sound(player, player.m_20182_(), PikaSounds.SPARKLE, 0.6F, 1.4F);
    }

    /**
     * "Have you ever been kicked at the speed of light?": on the one looked at as light (a flash where you were), the kick, and they go
     * across the field; with no one there, a beam out of the leg.
     */
    static void lightKick(ServerPlayer player) {
        State s = state(player);
        long held = now(player) - s.kickChargeSince;
        s.kickChargeSince = -1;
        fx(player, KICK_CHARGE_OFF);
        float charge = (float) Math.min(1.0, held / (double) KICK_FULL);
        cool(player, PikaKit.LIGHT_KICK, 100 + (int) (60 * charge));
        s.busyUntil = now(player) + 10;
        LivingEntity target = aimed(player, KICK_RANGE, 0.06);
        Vec3 from = player.m_20182_();
        if (target != null) {
            // 3.0.4 (the owner: "Light kick should now be like V, kicks forward but much much farther with an impact frame and sending
            // through blocks (like Speed kick in HexGhoul)"): as HexGhoul's Speed Kick (Kizaru's kick), there as light to straight in
            // front of them on his side (a dash, following them), turned to them, the flying kick driven into their middle as he
            // arrives; an impact frame; and they are sent off straight away from him, low and very far, carried (no air drag), smashing
            // through every block up to iron on the way (the self-repairing Scars), stopped dead by anything harder, knocked down and
            // ragdolled where they come to rest
            Vec3 t = target.m_20182_();
            Vec3 flat = t.m_82546_(from);
            flat = new Vec3(flat.f_82479_, 0, flat.f_82481_);
            flat = flat.m_82556_() < 1.0E-6 ? new Vec3(player.m_20154_().f_82479_, 0, player.m_20154_().f_82481_) : flat;
            flat = flat.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : flat.m_82541_();
            double lift = Math.max(0.0, target.m_20206_() * 0.6 - 1.15);
            Vec3 to = room(player, t, t.m_82546_(flat.m_82490_(target.m_20205_() * 0.5 + Z_KICK_GAP)).m_82520_(0, lift, 0));
            int ticks = dash(player, to, target, LIGHT_KICK_HOLD);
            s.busyUntil = now(player) + ticks + LIGHT_KICK_HOLD;
            sound(player, from, PikaSounds.ZIP, 1.2F, 1.0F);
            Vec3 aim = flat;
            later(player, ticks - 1, () -> animate(player, "pika_z_kick"));
            later(player, ticks, () -> {
                sound(player, player.m_20182_(), PikaSounds.TRAVEL, 1.2F, 1.1F);
                if (target.m_6084_()) {
                    speedKick(player, target, aim, charge);
                }
            });
        } else {
            // no one there: the kick fires a beam out of the leg (as at Zoro)
            animate(player, "pika_light_kick");
            later(player, 2, () -> {
                Vec3 foot = player.m_20182_().m_82520_(0, 0.9, 0).m_82549_(player.m_20154_().m_82490_(0.8));
                Vec3 to = point(player, 40.0);
                fx(player, BEAM, 1, foot, to, 0, 0, 0, 0.8 + 0.8 * charge, 0);
                fx(player, BURST, 0, to, Vec3.f_82478_, 0, 0, 0, 2.0 + 2.0 * charge, 0); // 3.0.2: its blast lingers on its own
                sound(player, foot, PikaSounds.BEAM, 1.6F, 1.1F);
                UoMoves.explode(player, (ServerLevel) player.m_9236_(), to, player.m_20154_(), 3.0 + 3.0 * charge, 5.0F + 6.0F * charge, 0,
                    1.4 + 1.4 * charge);
                Impact.quake((ServerLevel) player.m_9236_(), to, 16.0, 0.5F, 10);
            });
        }
    }

    /**
     * 3.0.4: V's kick landing (HexGhoul's Speed Kick, the owner's word): the blow, an impact frame (the clash's: Clashes' S2CClash, no
     * Haki colours), and the launch ({@link Launch}): off along {@code flat} at {@link #V_SPEED} (more charged, faster), carried.
     */
    static void speedKick(ServerPlayer player, LivingEntity target, Vec3 flat, float charge) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        double speed = V_SPEED * (0.7 + 0.3 * charge);
        Vec3 thrown = flat.m_82490_(speed).m_82520_(0, V_UP, 0);
        Vec3 struck = StyleCombat.middle(target);
        if (!hit(player, target, 7.0F + 9.0F * charge, thrown, true)) {
            return;
        }
        float power = 1.6F + 1.0F * charge;
        PieceNetwork.around(player, new com.hexhaki.piece.network.S2CClash(++frames, struck.f_82479_, struck.f_82480_, struck.f_82481_,
            (float) flat.f_82479_, (float) flat.f_82481_, power, 0, 0, player.m_19879_(), target.m_19879_(), 0));
        fx(player, LIGHT_KICK, target.m_19879_(), struck, player.m_20182_(), thrown.f_82479_, thrown.f_82480_, thrown.f_82481_, charge, 0);
        fx(player, KICK, 0, struck, flat, 0, 0, 0, 3, 8);
        Impact.quake(level, struck, 24.0 + 16.0 * charge, 0.7F + 0.3F * charge, 14);
        sound(player, struck, PikaSounds.KICK_BLAST, 1.8F, 0.9F);
        LIVE.add(new Launch(level, player, target, flat, speed));
    }

    /** 3.0.4: V's launch: blocks a tick off the kick (at a full charge), up, ticks it is carried at most, blocks it may smash. */
    static final double V_SPEED = 4.6;
    static final double V_UP = 0.5;
    static final int V_FLIGHT = 60;
    static final int V_MOST_BLOCKS = 160;
    static final int V_MOST_A_TICK = 24;
    /** Nothing harder than iron (its destroy time) is smashed through; each block smashed takes this much of its speed. */
    static final float V_HARDEST = 5.0F;
    static final double V_PER_BLOCK = 0.96;
    private static int frames = 1 << 30;

    /**
     * 3.0.4: a body sent off by V's kick, as HexGhoul's BlockSmash carries the Speed Kick's: each tick it is driven on along the kick
     * (no drag), every block in its way this tick up to iron torn out through the self-repairing Scars (back after their 15 to 25 s,
     * never dropped) and a little of its speed with it; anything harder (or protected, or a block entity) stops it dead, and it hurts;
     * down on the ground after its first ticks, or its speed or time spent, it is knocked down there (ragdolled) for the rest of
     * {@link #Z_KICK_STUN} ticks.
     */
    static final class Launch implements UoMoves.Live {
        final ServerLevel level;
        final ServerPlayer owner;
        final LivingEntity body;
        final Vec3 carry;
        final long start;
        double speed;
        int flown;
        int broken;
        /** 3.1.1: what is seen and heard where it is stopped dead (the Gura fruit's Gekishin); null: the Light fruit's burst. */
        java.util.function.BiConsumer<ServerPlayer, Vec3> stopped;
        /** 3.4.0: the hardest block it tears through (the Light fruit's and Gekishin's: iron; Dawn Pistol's: obsidian). */
        float hardest = V_HARDEST;
        /** 3.4.1: its first ticks flown in a straight line along {@code carry}, no gravity (Dawn Pistol's); 0: the Light fruit's arc. */
        int straight;
        /** 3.4.1: what is seen and heard where it comes to rest (Dawn Pistol's crater and dust); null: nothing more. */
        java.util.function.BiConsumer<ServerPlayer, Vec3> landed;

        Launch(ServerLevel level, ServerPlayer owner, LivingEntity body, Vec3 carry, double speed) {
            this.level = level;
            this.owner = owner;
            this.body = body;
            this.carry = carry;
            this.speed = speed;
            this.start = level.m_46467_();
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (!this.body.m_6084_() || this.body.m_9236_() != this.level || com.hexhaki.piece.boss.BossGuard.immovable(this.body)) {
                return true; // a boss is never launched (boss/BossGuard)
            }
            this.flown++;
            boolean line = this.flown <= this.straight;
            if (this.flown > 2 && !line && this.body.m_20096_() || this.flown > V_FLIGHT || this.speed < 0.7) {
                return this.down(now);
            }
            Vec3 was = this.body.m_20184_();
            Vec3 velocity = line ? this.carry.m_82490_(this.speed) : new Vec3(this.carry.f_82479_ * this.speed,
                Math.max(was.f_82480_, this.flown <= 1 ? V_UP : -1.0), this.carry.f_82481_ * this.speed);
            net.minecraft.world.phys.AABB box = this.body.m_20191_();
            net.minecraft.world.phys.AABB path = box.m_82369_(velocity).m_82400_(0.05);
            Scars scars = Scars.of(this.level);
            List<double[]> supports = new ArrayList<>();
            for (net.minecraft.world.entity.decoration.HangingEntity hanging : this.level.m_6443_(
                net.minecraft.world.entity.decoration.HangingEntity.class, path.m_82400_(Scars.HANGING_CLEARANCE), e -> true)) {
                Vec3 p = hanging.m_20182_();
                supports.add(new double[] {p.f_82479_, p.f_82480_, p.f_82481_});
            }
            int broke = 0;
            boolean blocked = false;
            Vec3 hitAt = null;
            int floor = (int) Math.floor(box.f_82289_ + 0.05); // the ground it skims is not in its way
            for (int x = (int) Math.floor(path.f_82288_); x <= (int) Math.floor(path.f_82291_) && broke < V_MOST_A_TICK; x++) {
                for (int y = Math.max(floor, (int) Math.floor(path.f_82289_)); y <= (int) Math.floor(path.f_82292_) && broke < V_MOST_A_TICK; y++) {
                    for (int z = (int) Math.floor(path.f_82290_); z <= (int) Math.floor(path.f_82293_) && broke < V_MOST_A_TICK; z++) {
                        net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z);
                        net.minecraft.world.level.block.state.BlockState state = this.level.m_8055_(pos);
                        if (state.m_60795_() || state.m_60812_(this.level, pos).m_83281_()) {
                            continue; // air, or nothing to bump into (grass, flowers)
                        }
                        float hardness = state.m_60800_(this.level, pos);
                        boolean torn = this.broken < V_MOST_BLOCKS && hardness >= 0.0F && hardness <= this.hardest && scars.room()
                            && scars.tear(this.owner, pos, supports, -1L) == Scars.TORN;
                        if (torn) {
                            broke++;
                            this.broken++;
                            this.speed *= V_PER_BLOCK;
                        } else {
                            blocked = true;
                            if (hitAt == null) {
                                hitAt = new Vec3(x + 0.5, y + 0.5, z + 0.5);
                            }
                        }
                    }
                }
            }
            if (blocked) {
                // into something that holds: stopped dead, and it hurts
                this.body.m_20256_(new Vec3(0, Math.min(0.0, was.f_82480_), 0));
                this.body.f_19864_ = true;
                Vec3 at = hitAt.m_82546_(this.carry.m_82490_(0.5));
                if (this.stopped != null) {
                    this.stopped.accept(this.owner, at);
                } else {
                    fx(this.owner, BURST, 0, at, Vec3.f_82478_, 0, 0, 0, 1.6, 0);
                    sound(this.owner, at, PikaSounds.HIT_HEAVY, 1.4F, 0.7F);
                }
                if (this.speed > 1.0) {
                    this.body.f_19802_ = 0;
                    this.body.m_6469_(StyleCombat.of(this.owner), (float) ((this.speed - 1.0) * 2.5));
                }
                return this.down(now);
            }
            this.body.m_20256_(velocity);
            this.body.f_19864_ = true;
            this.body.f_19812_ = true;
            this.body.f_19789_ = 0.0F;
            return false;
        }

        /** Come to rest: knocked down, ragdolled, for the rest of the stun. */
        boolean down(long now) {
            if (this.landed != null) {
                this.landed.accept(this.owner, this.body.m_20182_());
            }
            HakiFalls.knockDown(this.level, this.body, (int) Math.max(40L, Z_KICK_STUN - (now - this.start)), false);
            return true;
        }
    }

    /** 2.9.0: the light kick: how high over his feet the kicking foot goes (blocks), how long he hangs there, the tick it lands. */
    static final int LIGHT_KICK_HOLD = 8;

    // ------------------------------------------------------------------------------------------------------ B: the clones

    /** As at Egghead: light thrown out of the body, every bead of it a Borsalino of light running at someone with a sword, cutting, bursting. */
    static void clones(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil || s.volleySince >= 0 || !ready(player, PikaKit.CLONES)) {
            return;
        }
        cool(player, PikaKit.CLONES, 300);
        s.busyUntil = now + 10;
        animate(player, "pika_clones");
        sound(player, player.m_20182_(), PikaSounds.SPARKLE, 1.2F, 1.0F);
        List<LivingEntity> near = foes(player, player.m_20182_().m_82549_(player.m_20154_().m_82490_(8.0)), 22.0);
        Vec3 me = player.m_20182_();
        near.sort((a, b) -> Double.compare(a.m_20182_().m_82557_(me), b.m_20182_().m_82557_(me)));
        Vec3 chest = player.m_20182_().m_82520_(0, 1.2, 0);
        ServerLevel level = (ServerLevel) player.m_9236_();
        for (int i = 0; i < CLONE_COUNT; i++) {
            LivingEntity target = near.isEmpty() ? null : near.get(i % near.size());
            double a = Math.toRadians(-player.m_146908_()) + (i - (CLONE_COUNT - 1) / 2.0) * 0.5;
            Vec3 spot = target != null ? target.m_20182_()
                : room(player, player.m_20182_(), player.m_20182_().m_82520_(Math.sin(a) * 9.0, 0, Math.cos(a) * 9.0));
            fx(player, CLONE, target != null ? target.m_19879_() : -1, chest, spot, 0, 0, 0, 0, i);
            if (target != null) {
                int index = i;
                for (int cut = 0; cut < 2; cut++) {
                    LIVE.add(new UoMoves.Later(level, now + 10 + cut * 6 + index % 3, () -> {
                        if (target.m_6084_() && target.m_20182_().m_82557_(player.m_20182_()) < 40 * 40) {
                            sound(player, target.m_20182_(), PikaSounds.SWING, 0.8F, 1.0F + 0.05F * (index % 4));
                            hit(player, target, 2.5F, target.m_20182_().m_82546_(player.m_20182_()).m_82541_().m_82490_(0.4).m_82520_(0, 0.2, 0), false);
                        }
                    }));
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the body of light

    static void dodged(ServerPlayer player, DamageSource source) {
        Vec3 at = source.m_7270_() == null ? FruitUtil.chest(player)
            : FruitUtil.chest(player).m_82549_(FruitUtil.flat(source.m_7270_().m_82546_(player.m_20182_())).m_82490_(0.3));
        fx(player, DODGE, 0, at, Vec3.f_82478_, 0, 0, 0, 0, 0);
        sound(player, at, PikaSounds.SPARKLE, 0.5F, 1.5F);
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    static void tick(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        long now = now(player);
        player.f_19789_ = 0.0F; // light takes no fall
        PikaKit.flight(player, false); // 2.9.9: no flight with the Light fruit (only Z); takes away what an older version gave
        if (s == null) {
            return;
        }
        if (s.volleySince >= 0) {
            volleyTick(player, s, now);
        }
        if (s.kickChargeSince >= 0 && now - s.kickChargeSince > KICK_FULL + 20) {
            lightKick(player);
        }
        if (s.chargeSince >= 0 && now - s.chargeSince > BEAM_FULL + 40) {
            useUp(player);
        }
        if (s.lightSince >= 0) {
            lightTick(player, s, now);
        }
        if (s.lungeUntil > 0) {
            lungeTick(player, s);
            if (now >= s.lungeUntil) {
                s.lungeUntil = 0;
            }
        }
        if (s.swordUntil > 0 && now >= s.swordUntil) {
            s.swordUntil = 0;
            fx(player, SWORD_OFF);
            FruitServer.sync(player);
        }
    }

    /** The fruit set aside or lost: nothing of it keeps going. */
    static void forget(ServerPlayer player) {
        State s = STATES.remove(player.m_20148_());
        if (s == null) {
            return;
        }
        if (s.swordUntil > now(player)) {
            FruitServer.sync(player); // 3.0.7: the state the clients hold says the sword is gone too
        }
        if (s.volleySince >= 0) {
            fx(player, VOLLEY_OFF);
        }
        if (s.chargeSince >= 0) {
            fx(player, CHARGE_OFF);
        }
        if (s.kickChargeSince >= 0) {
            fx(player, KICK_CHARGE_OFF);
        }
        if (s.lightSince >= 0) {
            fx(player, LIGHT_OFF, 0, centre(player), player.m_20154_(), 0, 0, 0, 0, 0);
        }
        if (s.swordUntil > now(player)) {
            fx(player, SWORD_OFF);
        }
    }

    static void clear() {
        STATES.clear();
        LIVE.clear();
    }

    @SubscribeEvent
    public static void pikaTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || LIVE.isEmpty()) {
            return;
        }
        long now = level.m_46467_();
        List<UoMoves.Live> due = new ArrayList<>();
        for (UoMoves.Live live : LIVE) {
            if (live.level() == level) {
                due.add(live);
            }
        }
        for (UoMoves.Live live : due) {
            boolean done;
            try {
                done = live.tick(now);
            } catch (RuntimeException failure) {
                done = true;
            }
            if (done) {
                LIVE.remove(live);
            }
        }
    }

}
