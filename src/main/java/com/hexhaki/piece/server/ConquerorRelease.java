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

import com.hexhaki.command.HakiCommands;
import com.hexhaki.data.ConquerorMode;
import com.hexhaki.data.HakiData;
import com.hexhaki.data.HakiType;
import com.hexhaki.gameplay.ConquerorLightningPath;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.network.HakiNetwork;
import com.hexhaki.network.msg.S2CHakiVisual;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.ConquerorStun;
import com.hexhaki.piece.haki.ReleaseRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Where the original's Conqueror's release asks HexPiece (calls redirected by {@code patch/PiecePatch.java} in
 * {@code HakiServerController.releaseConqueror} and {@code applyConqueror}).
 * <ul>
 *   <li>Every full-charge radial release is the supreme one, for everyone ({@link #joyBoy}; {@code /hp joyboy} says so,
 *       {@link #joyBoyCommand}).</li>
 *   <li>What is seen of a held release is HexPiece's own alone: the burst every client draws ({@link #burst}: client/haki/ReleaseFx, the
 *       releaser's own view filmed by client/haki/ReleaseCamera) and its lightning (the visual, {@link #visual}: client/haki/HakiStorm).
 *       The original's cinematic, its aftershocks and its puff on every body hit would play over that: none of them is let out
 *       ({@link #cinematic}, {@link #aftershocks}, {@link #hit}).</li>
 *   <li>What is heard of it is one explosion, the moment G is let go ({@link ConquerorSounds#explode}): the original's snap
 *       ({@link #sound}) and rumble ({@link #rumble}) are left out and its lightning lands silently.</li>
 *   <li>The visual goes out with a seed chosen here, as the original chose it (the player's random), kept for the moment: the fissures
 *       that open under the full release's storm and heal again ({@link #fissures}, {@link Fissures}) stand in for the original's
 *       permanent destruction, and what the lightning strikes is found from the same seed ({@link #struck}).</li>
 *   <li>Its targets ({@link #target}), its damage ({@link #hurt}: none) and its full charge's stun ({@link #forceMax}) are HexPiece's.
 *       How long it fells ({@link ConquerorStun#held}) is the same for every player: a held release fells what it takes in its radius
 *       and what its lightning strikes for its hold's stun (10 to 20 seconds). Each release is {@link #current} from its visual to its
 *       sounds, all within the original's {@code releaseConqueror}, in one server tick.</li>
 * </ul>
 */
public final class ConquerorRelease {
    /** The seed of each player's release just sent, by entity id (taken by the fissures in the same tick). */
    private static final Map<Integer, Long> SEEDS = WorldMemory.of(new HashMap<>());
    /** 2.4.9: the game tick each charging player's charge filled (a full charge's stun grows with how long G is held after). */
    private static final Map<UUID, Long> FULL_SINCE = WorldMemory.of(new HashMap<>());
    /** 2.4.9: the radial release being let out now (between its visual and its sounds, in one tick), or null. */
    static Release current;

    /** 2.4.9: a release being let out: who, when, its seed, charge, mastery and its stun (2.6.0: a tap's too). */
    static final class Release {
        final ServerPlayer player;
        final long tick;
        final long seed;
        final float power;
        final int mastery;
        boolean full; // (5.5.9: not final: no full storm before Advanced Conqueror's Haki)
        /** A tap (the cone): it fells every mob in its cone. */
        final boolean tap;
        final int stun;
        /** The bodies its lightning strikes (found before the original's push: 5.5.3, felled, never hurt). */
        List<LivingEntity> struck = List.of();
        /** How far out it takes what is about it (blocks; 0: not told yet). */
        double radius;

        Release(ServerPlayer player, long seed, float power, boolean tap) {
            this.tap = tap;
            this.player = player;
            this.tick = player.m_9236_().m_46467_();
            this.seed = seed;
            this.power = power;
            this.mastery = HakiData.mastery(player, HakiType.CONQUEROR);
            this.full = !tap && power >= 0.999F;
            Long since = FULL_SINCE.get(player.m_20148_());
            long heldAtFull = since == null ? 0L : Math.max(0L, this.tick - since);
            int stun = tap ? ConquerorStun.TAP : ConquerorStun.held(power, heldAtFull);
            // Advanced Conqueror's Haki holds them longer, and its Legend ranks do
            this.stun = (int) Math.round(stun * Rage.times(player) * advanced(player) * holds(player));
        }
    }

    private ConquerorRelease() {
    }

    /** How many times as long the Conqueror's Haki stuns and as hard it pushes: more once Advanced Conqueror's Haki is open. */
    static double advanced(ServerPlayer player) {
        return HakiGates.open(player, com.hexhaki.piece.quest.QuestBook.ADVANCED_CONQUEROR) ? com.hexhaki.piece.progress.ProgressRules.CONQUEROR_ADVANCED : 1.0;
    }

    /** How many times as long {@code player}'s Conqueror's Haki holds whom it fells (its Legend ranks; a player held by a player still climbs CrowdControl's ladder). */
    static double holds(ServerPlayer player) {
        return com.hexhaki.piece.progress.ProgressRules.conquerorHold(ProgressServer.points(player, com.hexhaki.piece.progress.Attribute.CONQUEROR));
    }

    /** The furthest a release reaches, whatever widens it (blocks): no world is loaded further off. */
    static final double FURTHEST = 240.0;

    /** How many times as wide {@code player}'s Conqueror's Haki reaches (their Conqueror points). */
    public static double range(ServerPlayer player) {
        return Rage.times(player) * com.hexhaki.piece.progress.ProgressRules.conquerorRange(ProgressServer.points(player, com.hexhaki.piece.progress.Attribute.CONQUEROR));
    }

    /** The release's JoyBoy switch: always on. */
    public static boolean joyBoy(Player player) {
        return true;
    }

    /** 4.2.3: whether the release under way is a tap (for {@link #cooldown}, asked later in the same release). */
    static boolean tapping;

    /** The original's {@code HakiServerController.visual}, with the seed kept. */
    public static void visual(ServerPlayer player, S2CHakiVisual.Visual visual, float power, int variant) {
        long seed = player.m_217043_().m_188505_();
        current = null;
        tapping = visual == S2CHakiVisual.Visual.CONQUEROR_TAP_CONE;
        boolean conqueror = visual == S2CHakiVisual.Visual.CONQUEROR_RELEASE || visual == S2CHakiVisual.Visual.CONQUEROR_TAP_CONE;
        if (conqueror && ConquerorClash.busy(player)) {
            return; // 3.8.2: in a clash: nothing else is let out
        }
        if (visual == S2CHakiVisual.Visual.CONQUEROR_RELEASE) {
            // a release held 2 seconds or more meeting another's charge near collides with it (server/ConquerorClash): it goes off as
            // neither release, the clash plays instead
            try {
                if (ConquerorClash.begin(player, power, ConquerorClash.held(player))) {
                    return;
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "ConquerorRelease.visual");
                // the release goes on as a release
            }
        }
        HakiFalls.released(player); // 2.4.4: the bodies it knocks down fall away from it
        if (visual == S2CHakiVisual.Visual.CONQUEROR_RELEASE) {
            SEEDS.put(player.m_19879_(), seed);
        }
        if (visual == S2CHakiVisual.Visual.CONQUEROR_TAP_CONE) {
            // The original's tap is never let out: not its look (the ring, the flash, the smoke, the cone's bolts), not its sound, not
            // its cone's damage (apply): a strong gust of wind blows in a cone ahead of the player instead (server/ConquerorGust)
            try {
                current = new Release(player, seed, power, true);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "ConquerorRelease.visual");
                current = null;
            }
            ConquerorGust.begin(player, seed);
            return;
        }
        if (visual == S2CHakiVisual.Visual.CONQUEROR_RELEASE) {
            hold(player, power);
            ConquerorSounds.explode(player, power, false); // the moment G is let go
            try {
                current = new Release(player, seed, power, false);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "ConquerorRelease.visual");
                current = null; // the release goes on as the original's
            }
        }
        HakiNetwork.tracking(player, new S2CHakiVisual(player.m_19879_(), visual, power, variant, seed));
    }

    /**
     * 4.2.3: the original's {@code conquerorReleaseCooldownTicks(charge)} (200 ticks plus up to 1000 by the charge), asked at the end
     * of the release: a tap's (the gust's) is {@link ConquerorGust#COOLDOWN}, a held release's {@link #HELD_LEAST} plus up to
     * {@link #HELD_MORE} by its charge.
     */
    public static long cooldown(int charge) {
        if (tapping) {
            tapping = false;
            return ConquerorGust.COOLDOWN;
        }
        double t = Math.max(0.0, Math.min(1.0, (charge - 4) / 96.0));
        return HELD_LEAST + Math.round(HELD_MORE * t);
    }

    /** 5.5.3: a held release's cooldown (ticks): 4 seconds plus up to 20 by its charge. */
    public static final long HELD_LEAST = 80L;
    public static final long HELD_MORE = 400L;

    /** In place of the supreme release's permanent destruction: fissures under the storm, that heal. */
    public static void fissures(ServerPlayer player, double radius) {
        Long seed = SEEDS.remove(player.m_19879_());
        if (seed != null && !ConquerorClash.busy(player)) {
            Fissures.open(player, seed, HakiData.mastery(player, HakiType.CONQUEROR));
        }
    }

    /**
     * The release's sounds ({@code HakiServerController.sound}, which plays each a second later, as the original's {@code delayedSound}
     * does): all but the full release's snap.
     */
    public static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        Release was = current;
        current = null; // the release is done (its sounds come last)
        if (was != null && was.tap && was.player == player) {
            return; // 5.5.3: the gust is heard as it blows (server/ConquerorGust)
        }
        if (ConquerorClash.busy(player)) {
            return; // 3.8.2: swallowed by a clash, which is heard instead
        }
        if (sound == ModSounds.CONQUEROR_SUPREME_SNAP.get()) {
            return; // a second late: the release has been heard as its explosion (ConquerorSounds.explode)
        }
        HakiServerController.delayedSound(player, sound, volume, pitch);
    }

    /**
     * The full release's camera cinematic ({@code HakiNetwork.to} in releaseConqueror): left out. It drew the view in just as the domes
     * went past it; the release is filmed by the releaser's own client instead (client/haki/ReleaseCamera).
     */
    public static void cinematic(ServerPlayer player, Object message) {
    }

    /** The full release's aftershocks ({@code scheduleAftershocks}: three more blasts seen, nothing done by them): left out. */
    public static void aftershocks(ServerPlayer player) {
    }

    /**
     * The sign of a hit on a body ({@code HakiNetwork.tracking} in applyConqueror: a circle and sparks of the original's on each of the
     * first few): not for a held release, whose front throws them where everybody sees it.
     */
    public static void hit(ServerPlayer player, Object message) {
        if (active(player) == null) {
            HakiNetwork.tracking(player, message);
        }
    }

    /** The full release's rumble ({@code scheduleSupremeAudio}): left out. */
    public static void rumble(ServerPlayer player) {
    }

    /** The release being let out by {@code player} now, or null. */
    static Release active(ServerPlayer player) {
        Release r = current;
        return r != null && r.player == player && r.tick == player.m_9236_().m_46467_() ? r : null;
    }

    /**
     * A radial release holds its releaser still while it plays: a full one for its raging storm (haki/ConquerorStorm.HOLD_FULL ticks), a partial one shorter by its charge. Their client takes no
     * movement keys that long (network/S2CHold, client/haki/ReleaseHold) and the server keeps them on their spot ({@link #held}): they
     * may still fall, never walk, jump or be pushed off it.
     */
    record Held(double x, double y, double z, long until) {
    }

    private static final Map<UUID, Held> HELD = WorldMemory.of(new HashMap<>());

    static void hold(ServerPlayer player, float power) {
        int ticks = ConquerorStorm.holdTicks(power);
        HELD.put(player.m_20148_(), new Held(player.m_20185_(), player.m_20186_(), player.m_20189_(), player.m_9236_().m_46467_() + ticks));
        com.hexhaki.piece.network.PieceNetwork.sendTo(player, new com.hexhaki.piece.network.S2CHold(ticks));
    }

    /** Each server tick: a held releaser kept on their spot (falling allowed, never rising off it). */
    static void held(ServerPlayer player) {
        Held h = HELD.get(player.m_20148_());
        if (h == null) {
            return;
        }
        if (player.m_9236_().m_46467_() >= h.until() || !player.m_6084_() || ConquerorClash.busy(player)) {
            HELD.remove(player.m_20148_());
            return;
        }
        double y = Math.min(h.y(), player.m_20186_());
        if (y < h.y()) {
            HELD.put(player.m_20148_(), new Held(h.x(), y, h.z(), h.until())); // falling: held where it has fallen to
        }
        double dx = player.m_20185_() - h.x();
        double dz = player.m_20189_() - h.z();
        if (dx * dx + dz * dz > 0.0025 || player.m_20186_() > y + 0.05) {
            player.m_6021_(h.x(), y, h.z());
        }
        Vec3 motion = player.m_20184_();
        player.m_20256_(new Vec3(0.0, Math.min(0.0, motion.f_82480_), 0.0));
        player.f_19864_ = true;
    }

    /** 2.4.9: called each server tick for a player (ConquerorCharge): the moment their Conqueror's charge fills is kept. */
    static void charging(ServerPlayer player, boolean charging, int charge) {
        held(player); // 4.5.0: the releaser held still while the release plays
        ConquerorClash.charging(player, charging); // 3.8.2: how long each has charged (a clash needs 2 seconds of it on both sides)
        UUID id = player.m_20148_();
        if (!charging) {
            FULL_SINCE.remove(id);
        } else if (charge >= 100 && !FULL_SINCE.containsKey(id)) {
            FULL_SINCE.put(id, player.m_9236_().m_46467_());
        }
    }

    static void loggedOut(UUID id) {
        FULL_SINCE.remove(id);
        HELD.remove(id);
    }

    /**
     * 2.4.9: the original's {@code applyConqueror} (the release's push, damage and effects on what is in its radius). A radial release:
     * what its lightning strikes is found first ({@link #hurt}); after it, a partial
     * charge fells what it takes in its radius and whatever its lightning struck for its stun, and a full
     * charge's lightning fells what it struck beyond the radius (its storm runs far past it). 2.6.0: a tap fells every body
     * it hit (the original stunned them 1.5 seconds) for {@link ConquerorStun#TAP}.
     */
    public static void apply(ServerPlayer player, double radius, float power, ConquerorMode mode, boolean joy, boolean maxHold, boolean tapped) {
        if (ConquerorClash.busy(player)) {
            return; // 3.8.2: swallowed by a clash
        }
        radius = Math.min(FURTHEST, radius * range(player)); // Conqueror's points widen it
        boolean fullShut = !tapped && !HakiGates.open(player, com.hexhaki.piece.quest.QuestBook.ADVANCED_CONQUEROR);
        if (fullShut) {
            // the full-power release (its storm, its forced stun) opens with Advanced Conqueror's Haki's quest; until then a full charge
            // lets out an ordinary release
            joy = false;
            maxHold = false;
            power = Math.min(power, 0.95F);
        }
        HakiAwe.released(player, radius, power, tapped); // what everybody about makes of it
        CarryServer.willed(player, radius, tapped); // ... and whoever is in their arms
        if (tapped) {
            return; // 5.5.3: a tap is the gust (server/ConquerorGust): the original's cone never let out
        }
        Release r = active(player);
        if (r != null && r.tap != tapped) {
            r = null; // not the release this is (never: one release a tick)
        }
        if (r != null && fullShut) {
            r.full = false; // 5.5.9: no full-power storm before Advanced Conqueror's Haki
        }
        if (r != null && !r.tap) {
            r.radius = radius; // whom it fells falls as its front reaches them (wait)
            try {
                r.struck = struck(r, radius);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "ConquerorRelease.apply");
                r.struck = List.of();
            }
        }
        HakiServerController.applyConqueror(player, radius, power, mode, joy, maxHold, tapped);
        if (r == null || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (r.tap) {
            return; // never: a tap returned above
        }
        burst(player, level, player.m_20182_(), radius, power, r.seed);
        // 5.5.3: nothing is hurt (hurt below, and no more blows on ships or halving by an evil release);
        // every mob and player in its radius is felled for its stun, and whatever its lightning struck beyond it
        // 4.2.4: a sea beast in the release's reach: spooked by a strong one, never stunned
        for (com.hexhaki.piece.npc.SeaBeast lord : level.m_6443_(com.hexhaki.piece.npc.SeaBeast.class,
            player.m_20191_().m_82400_(radius + 8.0), lord -> lord.m_6084_())) {
            SeaBeastServer.awed(player, lord);
        }
        if (!r.full) {
            for (LivingEntity body : taken(player, level, radius)) {
                hold(level, body, r.stun);
            }
        }
        for (LivingEntity body : r.struck) {
            if (body.m_6084_() && target(player, body)) {
                hold(level, body, r.stun);
            }
        }
        // everything in the radius is thrown straight back as the front reaches it, the harder the fuller the charge and the nearer it
        // stands: hard, but only as a body flies (server/Hurls: walls stop it); the clash's loser alone goes through blocks
        for (LivingEntity body : taken(player, level, radius)) {
            throwBack(player, level, body, r.full ? 1.0F : power, radius, r.stun);
        }
    }

    /** {@code body} thrown straight back from {@code player} by a release of {@code power} reaching {@code radius} blocks, once its front gets there. */
    static void throwBack(ServerPlayer player, ServerLevel level, LivingEntity body, float power, double radius, int stun) {
        try {
            if (!body.m_6084_() || body == player) {
                return;
            }
            Vec3 away = body.m_20182_().m_82546_(player.m_20182_());
            double far = Math.hypot(away.f_82479_, away.f_82481_);
            if (far < 1.0E-3) {
                away = player.m_20154_(); // on top of the releaser: ahead of them
                far = Math.max(1.0E-3, Math.hypot(away.f_82479_, away.f_82481_));
            }
            Hurls.hurl(level, body, away.f_82479_ / far, away.f_82481_ / far, ReleaseRules.force(power, away.m_82553_(), radius), wait(body),
                Math.max(40, stun));
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorRelease.throwBack");
            // a throw never stops the release
        }
    }

    /** Ticks until the front of the release being let out now reaches {@code body} (0: none is, or it is none of its). */
    static int wait(LivingEntity body) {
        Release r = current;
        if (r == null || r.tap || r.radius <= 0.0 || body == r.player || body.m_9236_() != r.player.m_9236_() || r.tick != body.m_9236_().m_46467_()) {
            return 0;
        }
        Vec3 at = r.player.m_20182_().m_82520_(0.0, r.player.m_20206_() * 0.5, 0.0);
        return ReleaseRules.ticks(ReleaseRules.arrives(reach(body.m_20191_(), at), r.radius));
    }

    /**
     * The release seen: every client near draws it going off at {@code feet} (client/haki/ReleaseFx), {@code radius} blocks out,
     * {@code power} its charge, with the ground's stones and dust where there is ground within
     * {@link com.hexhaki.piece.haki.GustRules#GROUND_DEPTH} blocks under it.
     */
    static void burst(LivingEntity user, ServerLevel level, Vec3 feet, double radius, float power, long seed) {
        Vec3 from = feet.m_82520_(0.0, 0.2, 0.0);
        net.minecraft.world.phys.BlockHitResult down = level.m_45547_(new net.minecraft.world.level.ClipContext(from,
            from.m_82520_(0.0, -com.hexhaki.piece.haki.GustRules.GROUND_DEPTH, 0.0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
            net.minecraft.world.level.ClipContext.Fluid.ANY, user));
        boolean ground = down.m_6662_() != net.minecraft.world.phys.HitResult.Type.MISS;
        PieceNetwork.around(user, new S2CUoFx(ConquerorAura.BURST, (int) (seed & 0x7FFFFFFF), user.m_19879_(), feet.f_82479_, feet.f_82480_, feet.f_82481_,
            ground ? (float) (down.m_82450_().f_82480_ - feet.f_82480_) : 0.0F, ground ? 1.0F : 0.0F, 0.0F, (float) radius,
            Math.max(0.0F, Math.min(1.0F, power)), 0.0F, 1.0F, ReleaseRules.ticks(ReleaseRules.life(power))));
    }

    /**
     * 2.4.9: the original's {@code forceMaxConquerorStun} (a full charge's stun on what is in its radius) for the releaser's stun
     * ({@link ConquerorStun#held}: longer the longer G was held); every body it fells is down (the ones already down too)
     * and slowed and weakened for exactly that long ({@link #hold}).
     */
    public static void forceMax(ServerPlayer player, double radius, int ticks) {
        if (ConquerorClash.busy(player)) {
            return; // 3.8.2: swallowed by a clash
        }
        if (!HakiGates.open(player, com.hexhaki.piece.quest.QuestBook.ADVANCED_CONQUEROR)) {
            return; // 5.5.9: the full-power release's forced stun opens with Advanced Conqueror's Haki's quest
        }
        radius *= range(player);
        Release r = active(player);
        int stun = r != null ? r.stun : ticks;
        HakiServerController.forceMaxConquerorStun(player, radius, stun);
        if (r == null || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        for (LivingEntity body : taken(player, level, radius)) {
            hold(level, body, stun);
        }
    }

    /** The bodies a release by {@code player} takes in its radius ({@link #target}), as the original's {@code forceMaxConquerorStun} finds them. */
    static List<LivingEntity> taken(ServerPlayer player, ServerLevel level, double radius) {
        Vec3 at = player.m_20182_().m_82520_(0.0, player.m_20206_() * 0.5, 0.0);
        return level.m_6443_(LivingEntity.class, player.m_20191_().m_82400_(radius + 2.0),
            e -> e != player && e.m_6084_() && reach(e.m_20191_(), at) <= radius && target(player, e));
    }

    /**
     * How far {@code box} is from {@code at} (0 inside it): a body is in a release's radius as soon as any part of it is, not only its feet (a tall mob's, a jumping player's, one on a step).
     */
    static double reach(net.minecraft.world.phys.AABB box, Vec3 at) {
        double dx = Math.max(0.0, Math.max(box.f_82288_ - at.f_82479_, at.f_82479_ - box.f_82291_));
        double dy = Math.max(0.0, Math.max(box.f_82289_ - at.f_82480_, at.f_82480_ - box.f_82292_));
        double dz = Math.max(0.0, Math.max(box.f_82290_ - at.f_82481_, at.f_82481_ - box.f_82293_));
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * 2.6.0: {@code body} down for exactly {@code ticks} (a release's whole stun): slowed and weakened that long (the original's shorter
     * effects taken off first) and fallen (HakiFalls: kept in the original's forced stun while it lies there; again while it is down,
     * it only stays down longer).
     */
    static void hold(ServerLevel level, LivingEntity body, int ticks) {
        if (!body.m_6084_() || com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return; // never a boss (a strong Haki spooks a sea beast instead: SeaBeastServer.awed)
        }
        int asked = ticks;
        ticks = CrowdControl.hard(body, null, ticks); // a player stunned by a player: the shared hard-control ladder's share
        if (ticks < asked) {
            HakiFalls.clamp(level, body, ticks); // the original's forced stun of a full charge no longer than that
        }
        if (ticks <= 0) {
            return;
        }
        body.m_21195_(MobEffects.f_19597_);
        body.m_21195_(MobEffects.f_19613_);
        body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, ticks, 10, false, false));
        body.m_7292_(new MobEffectInstance(MobEffects.f_19613_, ticks, 6, false, false));
        HakiFalls.knockDown(level, body, ticks, false, null, true);
    }

    /**
     * 2.4.9: whom the release takes ({@code isConquerorCombatTarget} in the original's {@code applyConqueror} and
     * {@code forceMaxConquerorStun}): every mob and player {@link #felled} allows, whoever
     * lets it out.
     */
    public static boolean target(ServerPlayer source, LivingEntity body) {
        if (ConquerorClash.busy(body)) {
            return false; // 3.8.2: two locked in a Conqueror's clash are beyond anyone else's release
        }
        if (SeaBeastServer.immune(body)) {
            SeaBeastServer.awed(source, body); // 4.2.4: the original's release never stuns a sea beast; a strong one spooks it
            return false;
        }
        // every release takes every mob and player in it (the original's own choice took only players, hostile mobs, bosses and a mob
        // after the releaser); it hurts no one
        return felled(source, body);
    }

    /**
     * A body any release may fell: a mob or a player, not the releaser, nor what they ride, nor what rides them, nor a player charging
     * their own Conqueror's Haki.
     */
    static boolean felled(ServerPlayer source, LivingEntity body) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return false; // a boss (the Kraken, its tentacles, Pyrrhax, a sea beast) is never pushed, thrown, felled or stunned by any
            // Conqueror's Haki (boss/BossGuard)
        }
        if (body instanceof ServerPlayer other && ConquerorClash.held(other) > 0) {
            return false; // a will gathering its own Conqueror's Haki stands against another's: the two clash (server/ConquerorClash) or
            // pass each other, the one charging never felled before a clash can begin
        }
        return body != source && (body instanceof Mob || body instanceof Player) && body != source.m_20202_() && body.m_20202_() != source
            && !Kin.of(source, body) // nor does it ever touch the releaser's own family
            && !CrewServer.mates(source, body); // 5.5.5: the Conqueror's Haki passes one's crewmates by (its gust too)
    }

    /**
     * 2.4.9: the release's damage ({@code LivingEntity.hurt} in the original's {@code applyConqueror}). 5.5.3: it hurts nothing,
     * whoever lets it out.
     */
    public static boolean hurt(LivingEntity body, DamageSource source, float amount) {
        return false;
    }

    /**
     * The bodies (mobs and players, not the releaser) the release's lightning strikes, as the clients draw it from its seed: a partial
     * charge's range lightning (the bolts {@code ConquerorLightningPath.generate} lays out from the releaser's feet; struck as the
     * original's charge lightning strikes, through the body's box grown by a little), or a full charge's storm ({@link ConquerorStorm}, laid on
     * the ground: struck where a strand runs by the body at its height).
     */
    static List<LivingEntity> struck(Release r, double radius) {
        ServerPlayer player = r.player;
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return List.of();
        }
        Vec3 at = player.m_20182_();
        List<ConquerorLightningPath.Bolt> bolts = r.full ? List.of() : ConquerorLightningPath.generate(r.power, r.mastery, r.seed, true);
        List<ConquerorStorm.Strand> storm = r.full ? ConquerorStorm.release(r.mastery, r.seed, true) : List.of();
        double reach = (r.full ? Math.max(radius, ConquerorStorm.reach(r.mastery)) : radius) + 3.0;
        double grow = 0.52 + 0.24 * r.power;
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity body : level.m_6443_(LivingEntity.class, player.m_20191_().m_82400_(reach),
            e -> e.m_6084_() && felled(player, e))) {
            AABB box = body.m_20191_().m_82400_(grow);
            boolean hit = false;
            for (ConquerorLightningPath.Bolt bolt : bolts) {
                List<Vec3> points = bolt.points();
                for (int i = 1; i < points.size() && !hit; i++) {
                    hit = box.m_82371_(at.m_82549_(points.get(i - 1)), at.m_82549_(points.get(i))).isPresent();
                }
                if (hit) {
                    break;
                }
            }
            if (!hit && !storm.isEmpty()) {
                double bottom = body.m_20096_() ? 0.0 : Math.max(0.0, body.m_20186_() - at.f_82480_);
                hit = ConquerorStorm.strikes(storm, body.m_20185_() - at.f_82479_, body.m_20189_() - at.f_82481_, bottom,
                    bottom + body.m_20206_(), body.m_20205_() / 2.0 + 0.6);
            }
            if (hit) {
                out.add(body);
            }
        }
        return out;
    }

    /**
     * The original's {@code animate} in the Conqueror's charge, release and tap: each will has its own clips for them
     * ({@link com.hexhaki.piece.haki.WillClips}); a clash and the Nika fruit's Gear 5 keep their own pose.
     */
    public static void animate(ServerPlayer player, String name, int fade) {
        if (ConquerorClash.busy(player)) {
            return; // 4.4.6: in a clash their pose is the clash's (a charge begun or a release let go meanwhile never replaces it)
        }
        if (CarryServer.carrying(player)) {
            return; // their arms hold somebody: the Haki goes out of them without a hand lifted
        }
        String chosen = name;
        try {
            chosen = ConquerorStun.animation(name);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorRelease.animate");
            // the original's
        }
        if (!NikaJump.willed(player, chosen, fade)) {
            HakiServerController.animate(player, com.hexhaki.piece.haki.WillClips.of(WillServer.will(player), chosen), fade);
        }
    }

    /** 4.4.6: a clip of the clash's own (server/ConquerorClash), played even while in it. */
    static void clashClip(ServerPlayer player, String name, int fade) {
        HakiServerController.animate(player, name, fade);
    }

    /** {@code /hp joyboy on|off}: there is no switch any more. */
    public static int joyBoyCommand(CommandSourceStack source, ServerPlayer player, boolean on) {
        HakiCommands.reply(source, "§eJoyBoy is not a switch any more: every full-charge Conqueror's release is the JoyBoy one, for everyone.");
        return 1;
    }
}
