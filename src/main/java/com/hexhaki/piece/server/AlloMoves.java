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
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.allo.AlloForm;
import com.hexhaki.piece.allo.AlloRules;
import com.hexhaki.piece.allo.AlloScene;
import com.hexhaki.piece.allo.AlloSounds;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.style.Hit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Ryu Ryu no Mi's moves on the server (allo/AlloRules holds the numbers, allo/AlloForm the clips and the moments they strike on,
 * allo/AlloScene the jaws' place in every clip and the travelling moves' paths). Every move plays its form's own clip on every client
 * (S2CUoFx {@link #CLIP}) and lands on the beat its clip gives. Blows are the fruit's own damage, felt through the original's impact;
 * every hold, throw and stagger asks the bosses' guard at its door and goes through the shared crowd control. Effects go out as S2CUoFx
 * 832 to 849 (client/allo/AlloFx draws them). A change of form drops every blow still to land ({@link #forget}); cooldowns stay.
 */
public final class AlloMoves {
    /** A form's clip: id its number (AlloForm.CLIPS), bx 1 held looping (id -1: the hold let go). */
    public static final int CLIP = 832;
    /** The form drawn facing bx (degrees of yaw) for {@code ticks} (0: free); id 1: turned along X Calibur's path as well. */
    public static final int FACE = 833;
    /** A ring of shock where a blow lands: a its way, bx 1 heavy, size its radius. */
    public static final int RING = 834;
    /** The tail's sweep round the body: x, y, z the feet, size its radius, bx its height, by 1 the upward return, -1 round from the left (a its way). */
    public static final int SWEEP = 835;
    /** A roar: x, y, z the mouth, a its way, size its reach, bx its half-angle (0: all round, from a block under it), ticks how long it sounds. */
    public static final int ROAR = 836;
    /** A change's roar: a ring of breath out of the mouth, size its radius, bx 1 the beast's. */
    public static final int ROAR_RING = 837;
    /** The ground broken where something is driven into it: x, y, z the ground, size the radius, bx how hard (0 to 1). */
    public static final int CRACK = 838;
    /** X Calibur's X torn into the ground where its last blow lands: a its way, size its arms' length. */
    public static final int SCAR = 839;
    /** Extinction Event's crater: size its radius, ticks how long it stays. */
    public static final int CRATER = 840;
    /** A claw's stroke in the air: a its way, bx its tilt (degrees from level toward the right and up; 90 the arms crossed), size its reach. */
    public static final int CLAW = 841;
    /** The jaws snapping shut: a their way, bx 1 the beast's. */
    public static final int BITE = 842;
    /** Dust kicked up off the ground (none where there is no ground): size its radius. */
    public static final int DUST = 843;
    /** To the user and those near: Extinction Event under way, id the one hunted (-1 none), ticks into it. */
    public static final int SCENE = 844;
    /** A foot of the charge come down at x, y, z: size how far round it the ground jumps. */
    public static final int STOMP = 845;

    /** Extinction Event under way. */
    static final class Scene {
        int phase;
        long from;
        Vec3 start;
        float yaw;
        /** How much further (or nearer) than the scene the charge runs to meet the one hunted (blocks). */
        double delta;
        LivingEntity foe;
        /** The one hunted takes the blows where it stands (a boss, or one the crowd control will not let be held). */
        boolean still;
        boolean caught;
        Vec3 foeFrom;
        Vec3 landing;
        Vec3 crater;
    }

    /** X Calibur's rush under way. */
    static final class Rush {
        long from;
        Vec3 start;
        float yaw;
        double extra;
        double charge;
        LivingEntity aimed;
    }

    /** One user's moves under way. */
    static final class State {
        /** Changes whenever the form does or a move is dropped: a blow scheduled before it never lands. */
        int generation;
        long busyUntil;
        int biteStep = -1;
        long biteEnds;
        boolean biteQueued;
        /** Predator's Grasp: the one held in the jaws, until when, and the clip whose jaws hold it (since when, looped or not). */
        LivingEntity held;
        long heldUntil = -1;
        int heldClip = -1;
        long heldClipFrom;
        boolean heldLoop;
        boolean xDown;
        long carryUntil = -1;
        long returnUntil = -1;
        long roarFrom = -1;
        long caliburFrom = -1;
        Rush rush;
        long stampedeFrom = -1;
        long stampedeUntil = -1;
        boolean bDown;
        final List<LivingEntity> carried = new ArrayList<>();
        int blocked;
        /** How fast the user falls while a move carries it (blocks a tick), and when that was last reckoned. */
        double fall;
        long fallAt = -1;
        Scene scene;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    private static int seeds;

    private AlloMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** A change of form, death or leaving: every blow still to land dropped, the holds let go, the ultimate ended. */
    static void forget(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s != null) {
            s.generation++;
            s.busyUntil = 0;
            s.biteStep = -1;
            s.biteQueued = false;
            s.held = null;
            s.heldUntil = s.carryUntil = s.returnUntil = s.roarFrom = s.caliburFrom = s.stampedeFrom = s.stampedeUntil = -1;
            s.rush = null;
            s.carried.clear();
            s.scene = null;
        }
    }

    static void gone(ServerPlayer player) {
        STATES.remove(player.m_20148_());
    }

    static void clear() {
        STATES.clear();
    }

    /** {@code action} {@code ticks} from now, unless the move is dropped first. */
    static void later(ServerPlayer player, int ticks, Runnable action) {
        State s = state(player);
        int generation = s.generation;
        ItoMoves.later(player, ticks, () -> {
            if (state(player).generation == generation) {
                action.run();
            }
        });
    }

    static boolean open(ServerPlayer player, FruitMove move) {
        return FruitData.unlocked(player, move) && ItoMoves.ready(player, move) && !Powers.off(player);
    }

    static int phase(ServerPlayer player) {
        return AlloServer.phase(player);
    }

    static boolean beast(ServerPlayer player) {
        return phase(player) == AlloForm.BEAST;
    }

    static int length(ServerPlayer player, int clip) {
        return AlloForm.ticks(clip, beast(player));
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    /** One of the keys ({@code key} 0 X, 1 C, 2 V, 3 B, 5 M) down: the move of the form the user is in. */
    static void press(ServerPlayer player, int key) {
        int phase = phase(player);
        if (key < 0 || phase != AlloForm.HYBRID && phase != AlloForm.BEAST) {
            return;
        }
        State s = state(player);
        long now = now(player);
        boolean beast = phase == AlloForm.BEAST;
        if (key == 0) {
            s.xDown = true;
        } else if (key == 3) {
            s.bDown = true;
        }
        if (key == 1 && !beast && s.returnUntil >= 0 && now <= s.returnUntil && now >= s.busyUntil - 2) {
            whipReturn(player, s, now); // C again: the upward strike
            return;
        }
        if (now < s.busyUntil) {
            return;
        }
        switch (key) {
            case 0 -> {
                if (beast) {
                    jaws(player, s, now);
                } else {
                    grasp(player, s, now);
                }
            }
            case 1 -> whip(player, s, now, beast);
            case 2 -> inhale(player, s, now, beast);
            case 3 -> {
                if (beast) {
                    windup(player, s, now);
                } else {
                    ready(player, s, now);
                }
            }
            case 5 -> extinction(player, s, now);
            default -> {
            }
        }
    }

    /** A key let go: the carry ends with X, the roar goes out with V, X Calibur and the stampede with B. */
    static void release(ServerPlayer player, int key) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = now(player);
        switch (key) {
            case 0 -> {
                s.xDown = false;
                if (s.held != null && s.carryUntil >= now) {
                    s.carryUntil = -1;
                    shake(player, s);
                }
            }
            case 2 -> {
                if (s.roarFrom >= 0) {
                    roar(player, s, now);
                }
            }
            case 3 -> {
                s.bDown = false;
                if (s.caliburFrom >= 0) {
                    calibur(player, s, now);
                } else if (s.stampedeUntil >= 0) {
                    s.stampedeUntil = Math.max(now, s.stampedeFrom + 10);
                }
            }
            default -> {
            }
        }
    }

    /** The attack button: the bites, four in a row. */
    static void click(ServerPlayer player) {
        int phase = phase(player);
        if (phase != AlloForm.HYBRID && phase != AlloForm.BEAST || Powers.off(player) || !FruitData.unlocked(player, AlloKit.BITES)) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (s.biteStep >= 0 && now < s.biteEnds) {
            s.biteQueued = true;
            return;
        }
        if (now < s.busyUntil) {
            return;
        }
        int next = s.biteStep >= 0 && s.biteStep < AlloForm.BITES.length - 1 && now - s.biteEnds <= AlloRules.CHAIN ? s.biteStep + 1 : 0;
        bite(player, s, next, now);
    }

    /** Each tick of the user (server/AlloServer): the bites' queue, the jaws' hold, the rushes, the charges and the ultimate. */
    static void tick(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = now(player);
        if (s.biteQueued && now >= s.biteEnds) {
            s.biteQueued = false;
            bite(player, s, s.biteStep < AlloForm.BITES.length - 1 ? s.biteStep + 1 : 0, now);
        } else if (s.biteStep >= 0 && now > s.biteEnds + AlloRules.CHAIN) {
            s.biteStep = -1;
        }
        if (s.held != null) {
            if (now > s.heldUntil || !s.held.m_6084_() || s.held.m_9236_() != player.m_9236_()) {
                s.held = null;
            } else {
                place(player, s.held, jawsFeet(player, s));
            }
        }
        if (s.carryUntil >= 0 && now >= s.carryUntil && s.held != null) {
            s.carryUntil = -1;
            shake(player, s);
        }
        if (s.roarFrom >= 0 && now - s.roarFrom >= AlloRules.ROAR_CHARGE + 20) {
            roar(player, s, now); // held long past a full breath: it goes out
        }
        if (s.caliburFrom >= 0 && now - s.caliburFrom >= AlloForm.ticks(AlloForm.B_READY, false) + AlloRules.CALIBUR_CHARGE + 10) {
            calibur(player, s, now);
        }
        if (s.rush != null) {
            rushTick(player, s, now);
        }
        if (s.stampedeUntil >= 0) {
            stampedeTick(player, s, now);
        }
        if (s.scene != null) {
            sceneTick(player, s, now);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the helpers

    /** The form's flat facing (unit). */
    static Vec3 facing(ServerPlayer player) {
        return StyleCombat.facing(player);
    }

    /** {forward, up, right} from the feet along {@code yaw} into the world. */
    static Vec3 at(Vec3 feet, float yaw, double forward, double up, double right) {
        double[] o = AlloRules.ahead(feet.f_82479_, feet.f_82480_, feet.f_82481_, yaw, forward, right, up, new double[3]);
        return new Vec3(o[0], o[1], o[2]);
    }

    static Vec3 at(Vec3 feet, float yaw, double[] fur) {
        return at(feet, yaw, fur[0], fur[1], fur[2]);
    }

    /** Where the form's jaws are {@code ticks} into {@code clip} (its own bite_socket), in the world. */
    static Vec3 jaws(ServerPlayer player, int clip, double ticks, boolean loop) {
        return at(player.m_20182_(), player.m_146908_(), AlloScene.bite(beast(player), clip, ticks, loop));
    }

    /** Where the feet of the one held in the jaws go now. */
    static Vec3 jawsFeet(ServerPlayer player, State s) {
        Vec3 j = jaws(player, s.heldClip, now(player) - s.heldClipFrom, s.heldLoop);
        return new Vec3(j.f_82479_, Math.max(player.m_20186_(), j.f_82480_ - AlloScene.HELD_BELOW), j.f_82481_);
    }

    /** A blow with its ring of shock, its sound (null: the move's own is enough) and the Conqueror's lightning where it lands. */
    static boolean strike(ServerPlayer player, LivingEntity body, float damage, Vec3 push, Hit.Weight weight, Vec3 d, boolean heavy, String sound) {
        Vec3 at = StyleCombat.middle(body).m_82549_(d.m_82490_(-body.m_20205_() * 0.5));
        boolean landed = LucciMoves.hit(player, body, damage, push, weight);
        if (landed) {
            double size = (heavy ? 1.4 : 0.8) * (beast(player) || AlloForm.big(phase(player)) ? 1.8 : 1.0);
            ItoMoves.fx(player, RING, ++seeds, at, d, heavy ? 1 : 0, 0, size, 0);
            if (sound != null) {
                ItoMoves.sound(player, at, sound, 1.0F, 0.94F + player.m_217043_().m_188501_() * 0.12F);
            }
            ItoMoves.lightning(player, at);
        }
        return landed;
    }

    /** A throw of {@code blocks} along the flat of {@code d}. */
    static Vec3 thrown(Vec3 d, double blocks) {
        double[] t = AlloRules.throwing(blocks);
        Vec3 flat = new Vec3(d.f_82479_, 0.0, d.f_82481_);
        flat = flat.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : flat.m_82541_();
        return new Vec3(flat.f_82479_ * t[0], t[1], flat.f_82481_ * t[0]);
    }

    /** The foe in sight nearest along the look within {@code range} (null: none). */
    static LivingEntity sighted(ServerPlayer player, double range) {
        Vec3[] end = new Vec3[1];
        Vec3 eye = player.m_146892_();
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity body : StyleCombat.line(player, range, 1.2, other -> FruitUtil.foe(player, other), end)) {
            double d = StyleCombat.middle(body).m_82557_(eye);
            if (d < bestD) {
                bestD = d;
                best = body;
            }
        }
        return best;
    }

    /** The flat yaw (degrees, the game's) from {@code from} toward {@code to}; {@code fallback} when they stand together. */
    static float yawTo(Vec3 from, Vec3 to, float fallback) {
        double x = to.f_82479_ - from.f_82479_;
        double z = to.f_82481_ - from.f_82481_;
        return x * x + z * z < 1.0E-4 ? fallback : (float) Math.toDegrees(Math.atan2(-x, z));
    }

    /** Every foe round the feet within {@code radius} (to its near side) and between {@code low} and {@code high} over them. */
    static List<LivingEntity> around(ServerPlayer player, Vec3 at, double radius, double low, double high) {
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity body : ItoMoves.foes(player, at, radius + 3.0)) {
            double x = body.m_20185_() - at.f_82479_;
            double z = body.m_20189_() - at.f_82481_;
            double y = body.m_20186_() - at.f_82480_;
            if (Math.sqrt(x * x + z * z) - body.m_20205_() * 0.5 <= radius && y <= high && y + body.m_20206_() >= low) {
                out.add(body);
            }
        }
        return out;
    }

    /** A form's clip, played on every client near. */
    static void clip(ServerPlayer player, int clip) {
        ItoMoves.fx(player, CLIP, clip, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
    }

    /** A clip held looping over the gait ({@code clip} -1: let go). */
    static void hold(ServerPlayer player, int clip) {
        ItoMoves.fx(player, CLIP, clip, player.m_20182_(), Vec3.f_82478_, 1, 0, 0, 0);
    }

    /** The form drawn facing {@code yaw} for {@code ticks} (0: free); {@code path}: X Calibur's turns on top. */
    static void face(ServerPlayer player, float yaw, int ticks, boolean path) {
        ItoMoves.fx(player, FACE, path ? 1 : 0, player.m_20182_(), Vec3.f_82478_, yaw, 0, 0, ticks);
    }

    /** A brief stagger through the shared crowd control (a boss never: Clashes.stagger asks the guard). */
    static void stagger(ServerPlayer player, LivingEntity body, int ticks) {
        LucciMoves.stagger(player, body, ticks);
    }

    /** A push of the user's own along {@code v} (blocks a tick), its fall forgiven. */
    static void drive(ServerPlayer player, Vec3 v) {
        StyleCombat.push(player, v);
        player.f_19789_ = 0.0F;
    }

    /**
     * The user carried along the flat ({@code vx}, {@code vz}) this tick by a move of its own. Off a ledge it falls as any body does: the
     * fall is reckoned here from tick to tick, so no push ever holds it up in the air.
     */
    static void carry(ServerPlayer player, double vx, double vz) {
        State s = state(player);
        long now = now(player);
        double was = now - s.fallAt > 2 ? Math.min(player.m_20184_().f_82480_, 0.0) : s.fall;
        s.fallAt = now;
        s.fall = AlloRules.falling(was, player.m_20096_());
        drive(player, new Vec3(vx, Math.min(Math.min(player.m_20184_().f_82480_, 0.0), s.fall), vz));
    }

    /** The user driven toward {@code to} this tick over the ground (its own collisions kept), at most {@code most} blocks. */
    static void toward(ServerPlayer player, Vec3 to, double most) {
        Vec3 d = to.m_82546_(player.m_20182_());
        double len = Math.sqrt(d.f_82479_ * d.f_82479_ + d.f_82481_ * d.f_82481_);
        double k = len > most ? most / len : 1.0;
        carry(player, d.f_82479_ * k, d.f_82481_ * k);
    }

    /**
     * {@code body} held in the jaws (a boss never: its door asks the guard; a player through the shared crowd control), from
     * {@code clip}'s start, its own motion stilled.
     */
    static boolean seize(ServerPlayer player, State s, LivingEntity body, int clip, long clipFrom, boolean loop, int ticks) {
        if (BossGuard.immovable(body) || !CrowdControl.allow(body, player, ticks)) {
            return false;
        }
        s.held = body;
        s.heldUntil = now(player) + ticks;
        s.heldClip = clip;
        s.heldClipFrom = clipFrom;
        s.heldLoop = loop;
        place(player, body, jawsFeet(player, s));
        return true;
    }

    /** The jaws' hold moved onto {@code clip} from now. */
    static void heldOn(ServerPlayer player, State s, int clip, boolean loop) {
        s.heldClip = clip;
        s.heldClipFrom = now(player);
        s.heldLoop = loop;
    }

    /** A body set where a hold puts its feet (never into a wall; a boss never), its own motion stilled. */
    static void place(ServerPlayer player, LivingEntity body, Vec3 feet) {
        if (BossGuard.immovable(body)) {
            return;
        }
        AABB box = body.m_20191_().m_82386_(feet.f_82479_ - body.m_20185_(), feet.f_82480_ - body.m_20186_(), feet.f_82481_ - body.m_20189_());
        if (player.m_9236_().m_45756_(body, box)) {
            body.m_6021_(feet.f_82479_, feet.f_82480_, feet.f_82481_);
        }
        body.m_20256_(Vec3.f_82478_);
        body.f_19789_ = 0.0F;
    }

    static void letGo(State s) {
        s.held = null;
        s.heldUntil = -1;
        s.carryUntil = -1;
    }

    /** The ground under {@code at} (within 6 blocks down; the place itself if there is none). */
    static Vec3 ground(ServerPlayer player, Vec3 at) {
        net.minecraft.world.phys.BlockHitResult hit = player.m_9236_().m_45547_(new net.minecraft.world.level.ClipContext(
            at.m_82520_(0.0, 1.0, 0.0), at.m_82520_(0.0, -6.0, 0.0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
            net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        return hit.m_6662_() == net.minecraft.world.phys.HitResult.Type.MISS ? at : hit.m_82450_();
    }

    /** The ground close under {@code at} (within 2 blocks), or null: a blow struck in the air breaks nothing. */
    static Vec3 close(ServerPlayer player, Vec3 at) {
        Vec3 floor = ground(player, at);
        return floor == at || at.f_82480_ - floor.f_82480_ > 2.0 ? null : floor;
    }

    /**
     * The ground at {@code at} broken {@code radius} round by a blow of {@code power} (0 to 1), or, with no ground there, the blow's burst in the air
     * alone.
     */
    static void broken(ServerPlayer player, Vec3 at, Vec3 d, double radius, double power, String sound, float volume) {
        Vec3 floor = close(player, at);
        ItoMoves.sound(player, at, sound, volume, 0.94F + player.m_217043_().m_188501_() * 0.12F);
        if (floor != null) {
            ItoMoves.fx(player, CRACK, ++seeds, floor, d, (float) power, 0, radius, 0);
        } else {
            ItoMoves.fx(player, RING, ++seeds, at, new Vec3(0.0, -1.0, 0.0), 1, 0, radius * 0.6, 0);
        }
    }

    /** The screen of everyone near shaken. */
    static void quake(ServerPlayer player, Vec3 at, double radius, float strength, int ticks) {
        com.hexhaki.fx.Impact.quake((ServerLevel) player.m_9236_(), at, radius, strength, ticks);
    }

    // ------------------------------------------------------------------------------------------------------ the bites

    static void bite(ServerPlayer player, State s, int step, long now) {
        s.biteStep = step;
        int clip = AlloForm.M1_1 + step;
        s.biteEnds = now + length(player, clip);
        s.busyUntil = s.biteEnds;
        clip(player, clip);
        stepIn(player, step, beast(player));
        later(player, AlloForm.BITES[step], () -> biteLand(player, step));
    }

    /** A bite's own step in: with a foe ahead just out of the jaws' reach, the body goes with the head and closes on it. */
    static void stepIn(ServerPlayer player, int step, boolean beast) {
        if (!player.m_20096_()) {
            return;
        }
        double reach = beast ? AlloRules.BEAST_BITE_REACH : AlloRules.HYBRID_BITE_REACH;
        LivingEntity foe = null;
        double near = AlloRules.BITE_STEP + reach;
        for (LivingEntity body : LucciMoves.arc(player, near, AlloRules.BITE_ARC)) {
            double d = flat(player, body);
            if (d < near) {
                near = d;
                foe = body;
            }
        }
        double by = foe == null ? 0.0 : AlloRules.stepIn(near, reach);
        if (by <= 0.0) {
            return;
        }
        int ticks = AlloForm.BITES[step];
        Vec3 d = facing(player);
        for (int k = 0; k < ticks; k++) {
            later(player, k, () -> carry(player, d.f_82479_ * by / ticks, d.f_82481_ * by / ticks));
        }
    }

    /** How far {@code body}'s near side is over the flat. */
    private static double flat(ServerPlayer player, LivingEntity body) {
        double x = body.m_20185_() - player.m_20185_();
        double z = body.m_20189_() - player.m_20189_();
        return Math.sqrt(x * x + z * z) - body.m_20205_() * 0.5;
    }

    static void biteLand(ServerPlayer player, int step) {
        boolean beast = beast(player);
        boolean last = step == AlloForm.BITES.length - 1;
        int clip = AlloForm.M1_1 + step;
        Vec3 d = facing(player);
        Vec3 mouth = jaws(player, clip, AlloForm.BITES[step], false);
        float damage = (beast ? AlloRules.BEAST_BITES : AlloRules.HYBRID_BITES)[step];
        boolean any = false;
        for (LivingEntity body : LucciMoves.arc(player, beast ? AlloRules.BEAST_BITE_REACH : AlloRules.HYBRID_BITE_REACH, AlloRules.BITE_ARC)) {
            Vec3 push = last ? thrown(d, beast ? AlloRules.BEAST_BITE_THROW : AlloRules.HYBRID_BITE_THROW) : d.m_82490_(0.2);
            any |= strike(player, body, damage, push, last ? Hit.Weight.HEAVY : Hit.Weight.MEDIUM, d, last, last ? AlloSounds.HIT : null);
        }
        ShipStrikes.sphere(player, mouth, beast ? 2.8 : 1.4, damage); // the bite into a hull
        snap(player, mouth, d, beast, 1.0);
        if (!any) {
            AlloServer.missed(player);
            ItoMoves.lightning(player, mouth); // the Conqueror's lightning off a bite into the air too
        }
    }

    /** The jaws shutting at {@code mouth}: seen as the great jaws of light, and heard once, whatever they close on. */
    static void snap(ServerPlayer player, Vec3 mouth, Vec3 d, boolean beast, double size) {
        ItoMoves.fx(player, BITE, ++seeds, mouth, d, beast ? 1 : 0, 0, (beast ? AlloRules.BEAST_JAWS : AlloRules.HYBRID_JAWS) * size, 0);
        ItoMoves.sound(player, mouth, beast ? AlloSounds.CRUNCH : AlloSounds.BITE, beast ? 1.6F : 1.0F, 0.94F + player.m_217043_().m_188501_() * 0.12F);
    }

    // ------------------------------------------------------------------------------------------------------ Predator's Grasp (X)

    static void grasp(ServerPlayer player, State s, long now) {
        if (!open(player, AlloKit.GRASP)) {
            return;
        }
        ItoMoves.cool(player, AlloKit.GRASP, AlloRules.GRASP_COOL);
        s.busyUntil = now + AlloForm.ticks(AlloForm.X_GRAB, false) + 2;
        clip(player, AlloForm.X_GRAB);
        ItoMoves.sound(player, player.m_20182_(), AlloSounds.GROWL, 0.7F, 1.35F);
        LivingEntity prey = aloft(player);
        if (prey == null) {
            lunge(player, AlloRules.HYBRID_LUNGE, 2, AlloForm.GRAB_AT);
        } else {
            leap(player, prey, 1, AlloForm.GRAB_AT);
        }
        long from = now;
        later(player, AlloForm.GRAB_AT, () -> graspBite(player, from, prey));
    }

    /** The nearest foe in the air ahead (launched, thrown up, in flight) that a leap reaches, in the open; null: none. */
    static LivingEntity aloft(ServerPlayer player) {
        Vec3 feet = player.m_20182_();
        Vec3 d = facing(player);
        LivingEntity best = null;
        double near = AlloRules.LEAP;
        for (LivingEntity body : ItoMoves.foes(player, feet, AlloRules.LEAP + 2.0)) {
            Vec3 to = body.m_20182_().m_82546_(feet);
            double far = Math.sqrt(to.m_82556_());
            if (body.m_20096_() || far >= near || !AlloRules.aloft(to.f_82479_ * d.f_82479_ + to.f_82481_ * d.f_82481_,
                Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_), to.f_82480_) || !player.m_142582_(body)) {
                continue;
            }
            near = far;
            best = body;
        }
        return best;
    }

    /** The body thrown up at {@code prey}, its jaws where the prey is by the tick {@code to}. */
    static void leap(ServerPlayer player, LivingEntity prey, int from, int to) {
        ItoMoves.fx(player, DUST, ++seeds, player.m_20182_(), Vec3.f_82478_, 0, 0, 2.0, 0);
        for (int k = from; k < to; k++) {
            int left = to - k;
            later(player, k, () -> {
                if (!prey.m_6084_() || prey.m_9236_() != player.m_9236_()) {
                    return;
                }
                Vec3 mouth = jaws(player, AlloForm.X_GRAB, AlloForm.GRAB_AT, false).m_82546_(player.m_20182_());
                Vec3 way = StyleCombat.middle(prey).m_82549_(prey.m_20184_().m_82490_(0.5 * left)).m_82546_(mouth).m_82546_(player.m_20182_()).m_82490_(1.0 / left);
                double len = Math.sqrt(way.m_82556_());
                drive(player, len > AlloRules.LEAP_SPEED ? way.m_82490_(AlloRules.LEAP_SPEED / len) : way);
            });
        }
    }

    /** The body thrown forward {@code blocks} over the ticks from {@code from} to {@code to}. */
    static void lunge(ServerPlayer player, double blocks, int from, int to) {
        Vec3 d = facing(player);
        double each = blocks / Math.max(1, to - from);
        for (int k = from; k < to; k++) {
            later(player, k, () -> carry(player, d.f_82479_ * each, d.f_82481_ * each));
        }
    }

    /** The foe the jaws close on: the nearest within reach of the mouth, else the first down the lunge's lane. */
    static LivingEntity caught(ServerPlayer player, Vec3 mouth, double reach, double half) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity body : ItoMoves.foes(player, mouth, half + 2.0)) {
            double d = StyleCombat.middle(body).m_82554_(mouth) - body.m_20205_() * 0.5;
            if (d <= half + 0.6 && d < bestD) {
                bestD = d;
                best = body;
            }
        }
        if (best == null) {
            Vec3 from = player.m_20182_().m_82520_(0.0, Math.min(1.2, mouth.f_82480_ - player.m_20186_()), 0.0);
            best = LucciMoves.first(player, from, facing(player), reach, half);
        }
        return best;
    }

    static void graspBite(ServerPlayer player, long from, LivingEntity prey) {
        State s = state(player);
        long now = now(player);
        Vec3 d = facing(player);
        Vec3 mouth = jaws(player, AlloForm.X_GRAB, AlloForm.GRAB_AT, false);
        ShipStrikes.sphere(player, mouth, 1.4, AlloRules.SLAM_DAMAGE); // the grab into a hull
        snap(player, mouth, d, false, 1.15);
        boolean leapt = prey != null && prey.m_6084_() && prey.m_9236_() == player.m_9236_()
            && StyleCombat.middle(prey).m_82554_(mouth) - prey.m_20205_() * 0.5 <= AlloRules.LEAP_CATCH;
        LivingEntity body = leapt ? prey : caught(player, mouth, AlloRules.HYBRID_GRASP_REACH, AlloRules.HYBRID_GRASP_HALF);
        if (body == null) {
            AlloServer.missed(player);
            clip(player, AlloForm.X_MISS);
            s.busyUntil = now + AlloForm.ticks(AlloForm.X_MISS, false);
            ItoMoves.lightning(player, mouth);
            return;
        }
        strike(player, body, AlloRules.GRASP_BITE, d.m_82490_(0.1), Hit.Weight.MEDIUM, d, false, null);
        int most = AlloRules.CARRY_MOST + AlloForm.ticks(AlloForm.X_SHAKE, false) + AlloForm.ticks(AlloForm.X_SLAM, false) + 10;
        if (!body.m_6084_() || !seize(player, s, body, AlloForm.X_GRAB, from, false, most)) {
            s.busyUntil = now + 6; // a boss, or one that cannot be held: the bite alone
            return;
        }
        if (s.xDown) {
            hold(player, AlloForm.X_CARRY);
            heldOn(player, s, AlloForm.X_CARRY, true);
            s.carryUntil = now + AlloRules.CARRY_MOST;
            s.busyUntil = s.carryUntil + 60;
        } else {
            later(player, AlloForm.ticks(AlloForm.X_GRAB, false) - AlloForm.GRAB_AT, () -> shake(player, state(player)));
            s.busyUntil = now + 60;
        }
    }

    /** The one held shaken in the jaws, then thrown where the eyes look, or smashed down when they look down. */
    static void shake(ServerPlayer player, State s) {
        if (s.held == null) {
            return;
        }
        long now = now(player);
        s.carryUntil = -1;
        hold(player, -1);
        clip(player, AlloForm.X_SHAKE);
        heldOn(player, s, AlloForm.X_SHAKE, false);
        int shake = AlloForm.ticks(AlloForm.X_SHAKE, false);
        s.busyUntil = now + shake + Math.max(AlloForm.ticks(AlloForm.X_THROW, false), AlloForm.ticks(AlloForm.X_SLAM, false));
        for (int at : AlloRules.SHAKE_AT) {
            later(player, at, () -> {
                State t = state(player);
                if (t.held != null) {
                    Vec3 d = facing(player);
                    strike(player, t.held, AlloRules.SHAKE_DAMAGE, Vec3.f_82478_, null, d, false, AlloSounds.BITE);
                }
            });
        }
        later(player, shake, () -> {
            State t = state(player);
            if (t.held == null) {
                return;
            }
            if (AlloRules.slams(player.m_146909_())) {
                clip(player, AlloForm.X_SLAM);
                heldOn(player, t, AlloForm.X_SLAM, false);
                later(player, AlloForm.SLAM_AT, () -> slam(player, state(player)));
            } else {
                clip(player, AlloForm.X_THROW);
                heldOn(player, t, AlloForm.X_THROW, false);
                later(player, AlloForm.THROW_AT, () -> throwHeld(player, state(player)));
            }
        });
    }

    static void throwHeld(ServerPlayer player, State s) {
        LivingEntity body = s.held;
        letGo(s);
        if (body == null || !body.m_6084_()) {
            return;
        }
        Vec3 look = player.m_20154_();
        double[] t = AlloRules.throwing(AlloRules.THROW_BLOCKS);
        Vec3 v = new Vec3(look.f_82479_ * t[0], Math.max(t[1], look.f_82480_ * t[0] + t[1]), look.f_82481_ * t[0]);
        strike(player, body, AlloRules.THROW_DAMAGE, v, Hit.Weight.HEAVY, look, true, AlloSounds.TAIL);
        Knockdowns.knocked(body, v);
        if (body.m_6084_() && !BossGuard.immovable(body)) {
            ItoMoves.live(new Thrown(player, body, now(player)));
        }
    }

    /** A body thrown out of the jaws: whoever it flies into goes down with it, and where it comes down or a wall stops it the blow is as hard. */
    static final class Thrown implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final LivingEntity body;
        final long born;
        final java.util.Set<Integer> met = new java.util.HashSet<>();
        Vec3 at;

        Thrown(ServerPlayer user, LivingEntity body, long born) {
            this.user = user;
            this.level = (ServerLevel) body.m_9236_();
            this.body = body;
            this.born = born;
            this.at = StyleCombat.middle(body);
            this.met.add(body.m_19879_());
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            long age = now - this.born;
            if (age > AlloRules.THROWN_TICKS || !this.body.m_6084_() || !this.user.m_6084_() || this.body.m_9236_() != this.level
                || this.user.m_9236_() != this.level) {
                return true;
            }
            Vec3 to = StyleCombat.middle(this.body);
            Vec3 way = to.m_82546_(this.at);
            this.at = to;
            Vec3 on = way.m_82556_() < 1.0E-4 ? this.user.m_20154_() : way.m_82541_();
            for (LivingEntity other : ItoMoves.foes(this.user, to, 3.0)) {
                if (other.m_20191_().m_82381_(this.body.m_20191_().m_82400_(0.4)) && this.met.add(other.m_19879_())) {
                    Vec3 push = new Vec3(on.f_82479_ * 0.8, 0.35, on.f_82481_ * 0.8);
                    if (strike(this.user, other, AlloRules.CRASH_DAMAGE, push, Hit.Weight.HEAVY, on, true, AlloSounds.HIT)) {
                        Knockdowns.knocked(other, push);
                    }
                }
            }
            boolean down = age > 3 && this.body.m_20096_();
            if (!down && !(age > 1 && this.body.f_19862_)) {
                return false;
            }
            strike(this.user, this.body, AlloRules.CRASH_DAMAGE, new Vec3(0.0, 0.1, 0.0), Hit.Weight.MEDIUM, on, false, null);
            broken(this.user, down ? this.body.m_20182_() : to, on, AlloRules.CRASH_RADIUS, 0.35, AlloSounds.SLAM, 0.9F);
            quake(this.user, to, 12.0, 0.25F, 6);
            return true;
        }
    }

    static void slam(ServerPlayer player, State s) {
        LivingEntity body = s.held;
        letGo(s);
        if (body == null || !body.m_6084_()) {
            return;
        }
        Vec3 floor = ground(player, body.m_20182_());
        place(player, body, floor);
        Vec3 down = new Vec3(0.0, -1.0, 0.0);
        strike(player, body, AlloRules.SLAM_DAMAGE, new Vec3(0.0, 0.15, 0.0), Hit.Weight.HEAVY, down, true, null);
        stagger(player, body, 20);
        broken(player, floor, facing(player), 2.6, 0.55, AlloSounds.SLAM, 1.3F);
        quake(player, floor, 14.0, 0.4F, 8);
    }

    /** The beast's X: a lunge and a massive bite, then the head slammed into the ground with whatever it holds. */
    static void jaws(ServerPlayer player, State s, long now) {
        if (!open(player, AlloKit.JAWS)) {
            return;
        }
        ItoMoves.cool(player, AlloKit.JAWS, AlloRules.GRASP_COOL);
        int bite = AlloForm.ticks(AlloForm.X_BITE, true);
        s.busyUntil = now + bite + AlloForm.ticks(AlloForm.X_SLAM, true);
        clip(player, AlloForm.X_BITE);
        ItoMoves.sound(player, player.m_20182_(), AlloSounds.GROWL_BEAST, 1.5F, 1.2F);
        lunge(player, AlloRules.BEAST_LUNGE, 2, AlloForm.BITE_AT);
        long from = now;
        later(player, AlloForm.BITE_AT, () -> {
            State t = state(player);
            Vec3 d = facing(player);
            Vec3 mouth = jaws(player, AlloForm.X_BITE, AlloForm.BITE_AT, false);
            ShipStrikes.sphere(player, mouth, 3.0, AlloRules.BEAST_GRASP_BITE); // the bite into a hull
            snap(player, mouth, d, true, 1.15);
            LivingEntity body = caught(player, mouth, AlloRules.BEAST_GRASP_REACH, AlloRules.BEAST_GRASP_HALF);
            if (body == null) {
                AlloServer.missed(player);
                ItoMoves.lightning(player, mouth);
            } else {
                strike(player, body, AlloRules.BEAST_GRASP_BITE, d.m_82490_(0.1), Hit.Weight.HEAVY, d, true, null);
                if (body.m_6084_()) {
                    seize(player, t, body, AlloForm.X_BITE, from, false, bite + AlloForm.SLAM_AT + 4);
                }
            }
        });
        later(player, bite, () -> {
            State t = state(player);
            clip(player, AlloForm.X_SLAM);
            if (t.held != null) {
                heldOn(player, t, AlloForm.X_SLAM, false);
            }
        });
        later(player, bite + AlloForm.SLAM_AT, () -> beastSlam(player, state(player)));
    }

    static void beastSlam(ServerPlayer player, State s) {
        LivingEntity body = s.held;
        letGo(s);
        Vec3 d = facing(player);
        Vec3 head = jaws(player, AlloForm.X_SLAM, AlloForm.SLAM_AT, false);
        Vec3 floor = ground(player, new Vec3(head.f_82479_, player.m_20186_() + 1.0, head.f_82481_));
        if (body != null && body.m_6084_()) {
            place(player, body, floor);
            strike(player, body, AlloRules.BEAST_SLAM_DAMAGE, new Vec3(0.0, 0.2, 0.0), Hit.Weight.HEAVY, new Vec3(0.0, -1.0, 0.0), true, null);
            stagger(player, body, 24);
        }
        ShipStrikes.sphere(player, floor.m_82520_(0.0, 1.0, 0.0), AlloRules.BEAST_SLAM_RADIUS, AlloRules.BEAST_SLAM_DAMAGE); // the hulls it reaches
        for (LivingEntity other : around(player, floor, AlloRules.BEAST_SLAM_RADIUS, -1.5, 3.0)) {
            if (other == body) {
                continue;
            }
            Vec3 way = LucciMoves.way(player, floor, StyleCombat.middle(other));
            Vec3 push = thrown(way, 4.0).m_82520_(0.0, 0.25, 0.0);
            if (strike(player, other, AlloRules.BEAST_SLAM_AROUND, push, Hit.Weight.HEAVY, way, true, null)) {
                Knockdowns.knocked(other, push);
            }
        }
        broken(player, floor, d, AlloRules.BEAST_SLAM_RADIUS, 0.9, AlloSounds.SLAM, 2.2F);
        // the Conqueror's lightning out of the slam's burst, as wide as it
        ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), floor.m_82520_(0.0, 1.0, 0.0), AlloRules.BEAST_SLAM_RADIUS);
        quake(player, floor, 28.0, 0.7F, 14);
    }

    // ------------------------------------------------------------------------------------------------------ Cretaceous Whiplash (C)

    static void whip(ServerPlayer player, State s, long now, boolean beast) {
        if (!open(player, beast ? AlloKit.TWIN : AlloKit.WHIP)) {
            return;
        }
        ItoMoves.cool(player, beast ? AlloKit.TWIN : AlloKit.WHIP, AlloRules.WHIP_COOL);
        if (beast) {
            s.busyUntil = now + AlloForm.ticks(AlloForm.C_DOUBLE, true);
            clip(player, AlloForm.C_DOUBLE);
            for (int i = 0; i < AlloForm.DOUBLE_AT.length; i++) {
                int turn = i;
                int at = AlloForm.DOUBLE_AT[i];
                later(player, at - 3, () -> ItoMoves.sound(player, player.m_20182_(), AlloSounds.TAIL, 1.8F, turn == 0 ? 0.8F : 0.86F));
                later(player, at, () -> sweep(player, true, turn));
            }
            return;
        }
        int length = AlloForm.ticks(AlloForm.C_SWEEP, false);
        s.busyUntil = now + length;
        s.returnUntil = now + length + AlloRules.RETURN_WINDOW;
        clip(player, AlloForm.C_SWEEP);
        later(player, AlloForm.SWEEP_AT - 3, () -> ItoMoves.sound(player, player.m_20182_(), AlloSounds.TAIL, 1.1F, 1.0F));
        later(player, AlloForm.SWEEP_AT, () -> sweep(player, false, 0));
    }

    /** The tail round the body: every foe within its reach swept off its feet (the beast's thrown out). */
    static void sweep(ServerPlayer player, boolean beast, int turn) {
        Vec3 feet = player.m_20182_();
        double radius = beast ? AlloRules.BEAST_SWEEP_RADIUS : AlloRules.HYBRID_SWEEP_RADIUS;
        boolean any = false;
        ShipStrikes.ring(player, radius, beast ? AlloRules.BEAST_SWEEP_DAMAGE : AlloRules.SWEEP_DAMAGE); // the tail on a hull
        for (LivingEntity body : around(player, feet, radius, -1.0, beast ? 6.0 : 2.0)) {
            Vec3 way = LucciMoves.way(player, feet, StyleCombat.middle(body));
            Vec3 push = beast ? thrown(way, 7.0).m_82520_(0.0, 0.3, 0.0)
                : new Vec3(way.f_82479_ * AlloRules.SWEEP_PUSH * 0.4, 0.35, way.f_82481_ * AlloRules.SWEEP_PUSH * 0.4);
            if (strike(player, body, beast ? AlloRules.BEAST_SWEEP_DAMAGE : AlloRules.SWEEP_DAMAGE, push, Hit.Weight.HEAVY, way, beast,
                any ? null : AlloSounds.HIT)) {
                any = true;
                Knockdowns.knocked(body, push); // swept off its feet
                if (!beast) {
                    stagger(player, body, AlloRules.SWEPT);
                }
            }
        }
        // the beast's second turn goes back the other way, higher
        ItoMoves.fx(player, SWEEP, ++seeds, feet, facing(player), beast ? AlloRules.TWIN_HEIGHT[turn] : 0.7, turn == 1 ? -1 : 0, radius, 0);
        if (!any) {
            AlloServer.missed(player);
            ItoMoves.lightning(player, feet.m_82549_(facing(player).m_82490_(-radius * 0.7)).m_82520_(0.0, 1.0, 0.0));
        }
        if (beast) {
            quake(player, feet, 22.0, 0.35F, 8);
        }
    }

    /** C again after the sweep: the upward return, launching whoever is in front. */
    static void whipReturn(ServerPlayer player, State s, long now) {
        s.returnUntil = -1;
        s.busyUntil = now + AlloForm.ticks(AlloForm.C_RETURN, false);
        clip(player, AlloForm.C_RETURN);
        ItoMoves.sound(player, player.m_20182_(), AlloSounds.TAIL, 1.1F, 1.15F);
        later(player, AlloForm.RETURN_AT, () -> {
            Vec3 d = facing(player);
            boolean any = false;
            ShipStrikes.ahead(player, AlloRules.RETURN_REACH, 35.0, AlloRules.RETURN_DAMAGE);
            for (LivingEntity body : LucciMoves.arc(player, AlloRules.RETURN_REACH, AlloRules.RETURN_ARC)) {
                Vec3 up = new Vec3(d.f_82479_ * 0.3, AlloRules.LAUNCH_UP, d.f_82481_ * 0.3);
                any |= strike(player, body, AlloRules.RETURN_DAMAGE, up, Hit.Weight.HEAVY, new Vec3(0.0, 1.0, 0.0), true,
                    any ? null : AlloSounds.HIT);
            }
            ItoMoves.fx(player, SWEEP, ++seeds, player.m_20182_(), d, 1.0, 1, AlloRules.RETURN_REACH, 0);
            if (!any) {
                AlloServer.missed(player);
                ItoMoves.lightning(player, player.m_20182_().m_82549_(d.m_82490_(2.0)).m_82520_(0.0, 2.5, 0.0));
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ Tyrant's Roar (V)

    static void inhale(ServerPlayer player, State s, long now, boolean beast) {
        if (!open(player, beast ? AlloKit.QUAKE : AlloKit.ROAR)) {
            return;
        }
        s.roarFrom = now;
        s.busyUntil = Long.MAX_VALUE / 4;
        clip(player, AlloForm.V_INHALE);
        ItoMoves.sound(player, jaws(player, AlloForm.V_INHALE, 0, false), beast ? AlloSounds.GROWL_BEAST : AlloSounds.GROWL, beast ? 1.6F : 1.0F,
            1.0F);
        later(player, AlloForm.ticks(AlloForm.V_INHALE, beast), () -> {
            if (state(player).roarFrom >= 0) {
                hold(player, AlloForm.V_CHARGE);
            }
        });
    }

    /** V let go: a tap roars whole at once, a held breath goes out as far as it was charged. */
    static void roar(ServerPlayer player, State s, long now) {
        boolean beast = beast(player);
        int held = (int) (now - s.roarFrom);
        s.roarFrom = -1;
        ItoMoves.cool(player, beast ? AlloKit.QUAKE : AlloKit.ROAR, AlloRules.ROAR_COOL);
        hold(player, -1);
        if (held < 6) {
            int length = AlloForm.ticks(AlloForm.V_ROAR, beast);
            s.busyUntil = now + length;
            clip(player, AlloForm.V_ROAR);
            later(player, AlloForm.ROAR_AT, () -> blast(player, 0.0, length - AlloForm.ROAR_AT - 8));
            return;
        }
        double charge = AlloRules.charge(held);
        int release = AlloForm.ticks(AlloForm.V_RELEASE, beast);
        int sustain = AlloRules.sustain(charge);
        s.busyUntil = now + release + sustain + AlloForm.ticks(AlloForm.V_RECOVER, beast);
        clip(player, AlloForm.V_RELEASE);
        later(player, release - 3, () -> blast(player, charge, sustain));
        later(player, release, () -> hold(player, AlloForm.V_SUSTAIN));
        later(player, release + sustain, () -> {
            hold(player, -1);
            clip(player, AlloForm.V_RECOVER);
        });
    }

    /** The roar going out: the hybrid's down a cone ahead, the beast's all round; the projectiles in it turned away while it lasts. */
    static void blast(ServerPlayer player, double charge, int sustain) {
        boolean beast = beast(player);
        Vec3 mouth = jaws(player, AlloForm.V_SUSTAIN, 0, true);
        Vec3 d = beast ? facing(player) : player.m_20154_();
        double reach = beast ? AlloRules.beastRoarRadius(charge) : AlloRules.roarReach(charge);
        float damage = beast ? AlloRules.BEAST_ROAR_DAMAGE : AlloRules.ROAR_DAMAGE;
        Vec3 feet = player.m_20182_();
        // the roar on the hulls it reaches: all round the beast, down its cone from the hybrid
        if (beast) {
            ShipStrikes.ring(player, reach, damage);
        } else {
            ShipStrikes.cone(player, mouth, d, reach, AlloRules.ROAR_HALF, damage);
        }
        List<LivingEntity> struck = beast ? around(player, feet, reach, -3.0, 10.0) : cone(player, mouth, d, reach, AlloRules.ROAR_HALF);
        for (LivingEntity body : struck) {
            Vec3 from = beast ? feet : mouth;
            Vec3 way = LucciMoves.way(player, from, StyleCombat.middle(body));
            double fall = AlloRules.falloff(Math.max(0.0, StyleCombat.middle(body).m_82554_(from) - body.m_20205_() * 0.5), reach);
            if (charge >= AlloRules.GUARD_BREAK && body instanceof Player p && p.m_21254_()) {
                p.m_36384_(true); // the raised guard broken
            }
            Vec3 push = thrown(way, AlloRules.ROAR_PUSH * fall).m_82520_(0.0, 0.1, 0.0);
            if (strike(player, body, (float) (damage * fall), push, Hit.Weight.HEAVY, way, fall > 0.7, null)) {
                stagger(player, body, AlloRules.ROAR_STAGGER);
            }
        }
        if (struck.isEmpty()) {
            AlloServer.missed(player);
        }
        ItoMoves.fx(player, ROAR, ++seeds, beast ? feet.m_82520_(0.0, 1.0, 0.0) : mouth, d, beast ? 0.0 : AlloRules.ROAR_HALF, charge,
            reach, sustain);
        ItoMoves.sound(player, mouth, beast ? AlloSounds.BELLOW : AlloSounds.ROAR, beast ? 4.0F : 3.0F, (float) (1.04 - 0.1 * charge));
        if (beast) {
            ItoMoves.sound(player, feet, AlloSounds.SLAM, 2.0F, 0.75F);
            quake(player, feet, reach * 2.0 + 10.0, (float) (0.5 + 0.3 * charge), sustain + 10);
        } else {
            quake(player, mouth, reach + 8.0, (float) (0.2 + 0.25 * charge), sustain);
        }
        if (beast) {
            // the earthquake bursts out of the ground all round: the lightning thrown out of it, as wide as it
            ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), feet.m_82520_(0.0, 1.0, 0.0), reach);
        } else {
            ItoMoves.lightning(player, mouth);
        }
        for (int k = 0; k < sustain; k += 2) {
            later(player, k, () -> deflect(player, beast, reach));
        }
    }

    /** The foes within a cone from {@code from} along {@code d} (unit): {@code reach} long, {@code half} degrees each side. */
    static List<LivingEntity> cone(ServerPlayer player, Vec3 from, Vec3 d, double reach, double half) {
        List<LivingEntity> out = new ArrayList<>();
        double cos = Math.cos(Math.toRadians(half));
        for (LivingEntity body : ItoMoves.foes(player, from, reach + 2.0)) {
            Vec3 to = StyleCombat.middle(body).m_82546_(from);
            double len = Math.sqrt(to.m_82556_());
            if (len - body.m_20205_() * 0.5 <= reach && (len < 1.5 || to.m_82526_(d) / len >= cos)) {
                out.add(body);
            }
        }
        return out;
    }

    /** Every projectile inside the roar turned back the way it came. */
    static void deflect(ServerPlayer player, boolean beast, double reach) {
        Vec3 mouth = jaws(player, AlloForm.V_SUSTAIN, 0, true);
        Vec3 d = beast ? facing(player) : player.m_20154_();
        double cos = Math.cos(Math.toRadians(AlloRules.ROAR_HALF));
        AABB box = new AABB(mouth.f_82479_, mouth.f_82480_, mouth.f_82481_, mouth.f_82479_, mouth.f_82480_, mouth.f_82481_).m_82400_(reach);
        for (Projectile shot : player.m_9236_().m_6443_(Projectile.class, box, x -> x.m_6084_())) {
            if (shot.m_19749_() == player) {
                continue;
            }
            Vec3 to = shot.m_20182_().m_82546_(beast ? player.m_20182_() : mouth);
            double len = Math.sqrt(to.m_82556_());
            if (len > reach || len < 1.0E-3 || !beast && to.m_82526_(d) / len < cos) {
                continue;
            }
            Vec3 v = shot.m_20184_();
            if (v.m_82526_(to) >= 0.0) {
                continue; // already going away
            }
            double speed = Math.max(0.6, Math.sqrt(v.m_82556_()));
            shot.m_20256_(to.m_82490_(speed / len));
            shot.f_19864_ = true;
        }
    }

    // ------------------------------------------------------------------------------------------------------ X Calibur (B, hybrid)

    static void ready(ServerPlayer player, State s, long now) {
        if (!open(player, AlloKit.CALIBUR)) {
            return;
        }
        s.caliburFrom = now;
        s.busyUntil = Long.MAX_VALUE / 4;
        clip(player, AlloForm.B_READY);
        ItoMoves.sound(player, player.m_20182_(), AlloSounds.GROWL, 0.9F, 1.15F);
        later(player, AlloForm.ticks(AlloForm.B_READY, false), () -> {
            if (state(player).caliburFrom >= 0) {
                hold(player, AlloForm.B_CHARGE);
            }
        });
    }

    /** B let go (or held its longest): the dash at the foe in sight and the three blows. */
    static void calibur(ServerPlayer player, State s, long now) {
        int held = (int) (now - s.caliburFrom) - AlloForm.ticks(AlloForm.B_READY, false);
        s.caliburFrom = -1;
        ItoMoves.cool(player, AlloKit.CALIBUR, AlloRules.CALIBUR_COOL);
        hold(player, -1);
        Rush r = new Rush();
        r.from = now;
        r.start = player.m_20182_();
        r.charge = Math.max(0.0, Math.min(1.0, held / (double) AlloRules.CALIBUR_CHARGE));
        r.aimed = sighted(player, AlloRules.CALIBUR_REACH);
        r.yaw = r.aimed == null ? player.m_146908_() : yawTo(r.start, r.aimed.m_20182_(), player.m_146908_());
        double first = AlloScene.path(AlloScene.CALIBUR, AlloForm.CALIBUR_AT[0])[0];
        if (r.aimed != null && first > 0.5) {
            Vec3 to = r.aimed.m_20182_().m_82546_(r.start);
            double distance = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_) - r.aimed.m_20205_() * 0.5;
            double k = Math.max(0.0, Math.min(3.0, (distance - AlloRules.CALIBUR_CLAW * 0.5) / first));
            r.extra = (k - 1.0) * first;
        }
        s.rush = r;
        int length = AlloForm.ticks(AlloForm.B_X_CALIBUR, false);
        s.busyUntil = now + length;
        player.m_146922_(r.yaw);
        clip(player, AlloForm.B_X_CALIBUR);
        face(player, r.yaw, length, true);
        ItoMoves.sound(player, r.start, AlloSounds.TAIL, 1.0F, 1.3F);
        ItoMoves.fx(player, DUST, ++seeds, r.start, Vec3.f_82478_, 0, 0, 1.2, 0);
        for (int i = 0; i < AlloForm.CALIBUR_AT.length; i++) {
            int blow = i;
            later(player, AlloForm.CALIBUR_AT[i] - 2, () -> ItoMoves.sound(player, player.m_20182_(), AlloSounds.CLAW, blow == 2 ? 1.3F : 1.0F,
                blow == 2 ? 0.8F : 1.0F));
            later(player, AlloForm.CALIBUR_AT[i], () -> claw(player, blow));
        }
    }

    /** X Calibur's path: the body carried along its clip, the dash stretched to the foe. */
    static void rushTick(ServerPlayer player, State s, long now) {
        Rush r = s.rush;
        long t = now - r.from;
        int length = AlloScene.travelTicks(AlloScene.CALIBUR);
        if (t > length) {
            s.rush = null;
            return;
        }
        double[] p = AlloScene.path(AlloScene.CALIBUR, t + 1);
        double first = AlloScene.path(AlloScene.CALIBUR, AlloForm.CALIBUR_AT[0])[0];
        double stretch = first > 0.5 ? r.extra * Math.max(0.0, Math.min(1.0, AlloScene.path(AlloScene.CALIBUR,
            Math.min(t + 1, AlloForm.CALIBUR_AT[0]))[0] / first)) : 0.0;
        toward(player, at(r.start, r.yaw, p[0] + stretch, 0.0, p[2]), 2.5);
    }

    /** One of X Calibur's blows: the two diagonals, then the crossed blow from above that tears an X into the ground. */
    static void claw(ServerPlayer player, int blow) {
        State s = state(player);
        Rush r = s.rush;
        float yaw = r == null ? player.m_146908_() : r.yaw + (float) AlloScene.path(AlloScene.CALIBUR, now(player) - r.from)[3];
        double charge = r == null ? 0.0 : r.charge;
        boolean last = blow == AlloForm.CALIBUR_AT.length - 1;
        Vec3 feet = player.m_20182_();
        Vec3 d = at(Vec3.f_82478_, yaw, 1.0, 0.0, 0.0);
        Vec3 point = at(feet, yaw, last ? 2.0 : 1.8, last ? 2.0 : 2.4, 0.0);
        float damage = (float) (AlloRules.CALIBUR_DAMAGE[blow] * (1.0 + AlloRules.CALIBUR_CHARGED * charge));
        boolean any = false;
        Vec3 struckAt = null;
        ShipStrikes.sphere(player, point, AlloRules.CALIBUR_CLAW, damage); // the claw into a hull
        for (LivingEntity body : ItoMoves.foes(player, point, AlloRules.CALIBUR_CLAW + 1.5)) {
            if (StyleCombat.middle(body).m_82554_(point) - body.m_20205_() * 0.5 > AlloRules.CALIBUR_CLAW) {
                continue;
            }
            Vec3 push = last ? new Vec3(d.f_82479_ * 0.3, -0.6, d.f_82481_ * 0.3) : d.m_82490_(0.2);
            if (strike(player, body, damage, push, last ? Hit.Weight.HEAVY : Hit.Weight.MEDIUM, d, last, last || any ? null : AlloSounds.HIT)) {
                any = true;
                struckAt = body.m_20182_();
                stagger(player, body, last ? 20 : 12);
            }
        }
        ItoMoves.fx(player, CLAW, ++seeds, point, d, blow == 0 ? 40 : blow == 1 ? 140 : 90, charge, AlloRules.CALIBUR_CLAW, 0);
        if (last) {
            Vec3 there = struckAt != null ? struckAt : at(feet, yaw, 2.4, 0.5, 0.0);
            Vec3 floor = close(player, there);
            if (floor != null) {
                ItoMoves.fx(player, SCAR, ++seeds, floor, d, 0, charge, AlloRules.CALIBUR_SCAR, 0);
            } else {
                floor = there; // struck in the air: the burst alone, no ground torn
                ItoMoves.fx(player, RING, ++seeds, there, new Vec3(0.0, -1.0, 0.0), 1, 0, 2.4, 0);
            }
            ItoMoves.sound(player, floor, AlloSounds.SLAM, 1.6F, 1.05F);
            ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), floor.m_82520_(0.0, 0.8, 0.0), AlloRules.CALIBUR_SCAR);
            quake(player, floor, 16.0, 0.45F, 10);
        }
        if (!any) {
            AlloServer.missed(player);
            if (!last) {
                ItoMoves.lightning(player, point);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ Stampede (B, beast)

    static void windup(ServerPlayer player, State s, long now) {
        if (!open(player, AlloKit.STAMPEDE)) {
            return;
        }
        ItoMoves.cool(player, AlloKit.STAMPEDE, AlloRules.STAMPEDE_COOL);
        int windup = AlloForm.ticks(AlloForm.B_WINDUP, true);
        s.stampedeFrom = now + windup;
        s.stampedeUntil = s.stampedeFrom + AlloRules.STAMPEDE_MOST;
        s.carried.clear();
        s.blocked = 0;
        s.busyUntil = Long.MAX_VALUE / 4;
        clip(player, AlloForm.B_WINDUP);
        ItoMoves.sound(player, player.m_20182_(), AlloSounds.BELLOW, 3.0F, 1.12F);
        ItoMoves.fx(player, DUST, ++seeds, player.m_20182_(), Vec3.f_82478_, 0, 0, 4.0, 0);
    }

    /**
     * The charge goes through trees: their trunks and leaves in front of the chest are torn out as it comes to them, where the world lets
     * mobs grief, and grow back after a while (server/Scars). Anything built or dug of other stuff stops it.
     */
    static void trample(ServerPlayer player, Vec3 d) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        if (!IronFist.griefing(level)) {
            return;
        }
        List<int[]> cells = new ArrayList<>();
        Vec3 feet = player.m_20182_();
        double half = AlloRules.BEAST_WIDTH * 0.5 + 0.4;
        for (double ahead = half; ahead <= half + 2.0; ahead += 1.0) {
            for (double side = -half; side <= half; side += 1.0) {
                int x = (int) Math.floor(feet.f_82479_ + d.f_82479_ * ahead - d.f_82481_ * side);
                int z = (int) Math.floor(feet.f_82481_ + d.f_82481_ * ahead + d.f_82479_ * side);
                for (int up = 0; up <= (int) AlloRules.BEAST_HEIGHT && cells.size() < AlloRules.TRAMPLE; up++) {
                    int y = (int) Math.floor(feet.f_82480_ + 0.5) + up;
                    if (level.m_8055_(new net.minecraft.core.BlockPos(x, y, z)).m_204336_(TownGrowth.TREES)) {
                        cells.add(new int[] {x, y, z, 0});
                    }
                }
            }
        }
        IronFist.dig(level, player, cells, 0.0, Craters.REPAIR, 4);
    }

    static void stampedeTick(ServerPlayer player, State s, long now) {
        if (now < s.stampedeFrom) {
            return;
        }
        long t = now - s.stampedeFrom;
        if (t == 0) {
            hold(player, AlloForm.STAMPEDE);
        }
        if (now >= s.stampedeUntil || s.blocked >= 4) {
            endStampede(player, s, now);
            return;
        }
        Vec3 d = facing(player);
        carry(player, d.f_82479_ * AlloRules.STAMPEDE_SPEED, d.f_82481_ * AlloRules.STAMPEDE_SPEED);
        trample(player, d);
        s.blocked = player.f_19862_ && t > 4 ? s.blocked + 1 : 0;
        if (t % AlloRules.STOMP_EVERY == 0 && player.m_20096_()) {
            // the clip's own feet, each as it comes down: one as the loop begins, the other half-way through it
            boolean first = t / AlloRules.STOMP_EVERY % 2 == 0;
            double[] foot = AlloScene.foot(AlloForm.STAMPEDE, first ? 0.0 : AlloRules.STOMP_EVERY, first);
            Vec3 step = close(player, at(player.m_20182_(), player.m_146908_(), foot[0] + 0.5, 0.5, foot[2]));
            if (step != null) {
                ItoMoves.fx(player, STOMP, ++seeds, step, d, 0, 0, AlloRules.STOMP, 0);
                ItoMoves.sound(player, step, AlloSounds.STEP, 1.8F, 0.94F + player.m_217043_().m_188501_() * 0.12F);
                quake(player, step, 18.0, 0.25F, 6);
            }
        }
        Vec3 snout = jaws(player, AlloForm.STAMPEDE, t, true);
        Vec3 front = new Vec3(snout.f_82479_, player.m_20186_() + 1.2, snout.f_82481_);
        boolean every = t % AlloRules.STAMPEDE_EVERY == 0;
        if (every) {
            ShipStrikes.sphere(player, front, AlloRules.STAMPEDE_CATCH, AlloRules.STAMPEDE_DAMAGE); // the charge into a hull
        }
        for (LivingEntity body : ItoMoves.foes(player, front, AlloRules.STAMPEDE_CATCH + 2.0)) {
            if (StyleCombat.middle(body).m_82554_(front) - body.m_20205_() * 0.5 > AlloRules.STAMPEDE_CATCH || s.carried.contains(body)) {
                continue;
            }
            if (BossGuard.immovable(body) || !CrowdControl.allow(body, player, AlloRules.STAMPEDE_MOST + 20)) {
                if (every) {
                    strike(player, body, AlloRules.STAMPEDE_DAMAGE, Vec3.f_82478_, null, d, false, AlloSounds.HIT);
                }
                continue;
            }
            s.carried.add(body);
            strike(player, body, AlloRules.STAMPEDE_DAMAGE, Vec3.f_82478_, Hit.Weight.MEDIUM, d, true, AlloSounds.HIT);
        }
        float yaw = player.m_146908_();
        double[] o = AlloScene.bite(true, AlloForm.STAMPEDE, t, true);
        for (int i = 0; i < s.carried.size(); i++) {
            LivingEntity body = s.carried.get(i);
            if (!body.m_6084_() || body.m_9236_() != player.m_9236_()) {
                continue;
            }
            double side = (i % 2 == 0 ? 1 : -1) * ((i + 1) / 2) * 1.2;
            place(player, body, at(player.m_20182_(), yaw, o[0] + 0.6, Math.max(0.0, o[1] - 3.2), side));
            if (every) {
                strike(player, body, AlloRules.STAMPEDE_DAMAGE, Vec3.f_82478_, null, d, false, i == 0 ? AlloSounds.HIT : null);
            }
        }
    }

    /**
     * The charge's end: whoever it carries tossed high, or, carrying no one, the beast skids to a stop. Stopped by a wall, it goes into it
     * head first, and whoever is on the snout is crushed against it.
     */
    static void endStampede(ServerPlayer player, State s, long now) {
        if (s.blocked >= 4) {
            Vec3 d = facing(player);
            Vec3 at = player.m_20182_().m_82549_(d.m_82490_(AlloRules.BEAST_WIDTH * 0.5 + 1.0)).m_82520_(0.0, 3.0, 0.0);
            for (LivingEntity body : new ArrayList<>(s.carried)) {
                if (body.m_6084_() && body.m_9236_() == player.m_9236_()) {
                    strike(player, body, AlloRules.WALL_DAMAGE, Vec3.f_82478_, null, d, true, null);
                }
            }
            ItoMoves.fx(player, RING, ++seeds, at, d.m_82490_(-1.0), 1, 0, 3.6, 0);
            ItoMoves.fx(player, DUST, ++seeds, player.m_20182_().m_82549_(d.m_82490_(2.5)), Vec3.f_82478_, 0, 0, 4.0, 0);
            ItoMoves.sound(player, at, AlloSounds.SLAM, 2.4F, 0.85F);
            ItoMoves.lightning(player, at);
            quake(player, at, 26.0, 0.6F, 12);
        }
        s.blocked = 0;
        s.stampedeUntil = -1;
        s.stampedeFrom = -1;
        hold(player, -1);
        List<LivingEntity> carried = new ArrayList<>(s.carried);
        s.carried.clear();
        if (carried.isEmpty()) {
            clip(player, AlloForm.B_BRAKE);
            s.busyUntil = now + AlloForm.ticks(AlloForm.B_BRAKE, true);
            ItoMoves.fx(player, DUST, ++seeds, player.m_20182_().m_82549_(facing(player).m_82490_(6.0)), Vec3.f_82478_, 0, 0, 4.0, 0);
            ItoMoves.sound(player, player.m_20182_(), AlloSounds.STEP, 1.6F, 0.8F);
            AlloServer.missed(player);
            return;
        }
        clip(player, AlloForm.B_TOSS);
        s.busyUntil = now + AlloForm.ticks(AlloForm.B_TOSS, true);
        for (LivingEntity body : carried) {
            s.carried.add(body); // held on the snout until the toss
        }
        later(player, AlloForm.TOSS_AT, () -> {
            State t = state(player);
            Vec3 d = facing(player);
            for (LivingEntity body : new ArrayList<>(t.carried)) {
                if (!body.m_6084_()) {
                    continue;
                }
                Vec3 up = new Vec3(d.f_82479_ * AlloRules.TOSS_ON, AlloRules.TOSS_UP, d.f_82481_ * AlloRules.TOSS_ON);
                if (strike(player, body, AlloRules.TOSS_DAMAGE, up, Hit.Weight.HEAVY, new Vec3(0.0, 1.0, 0.0), true, AlloSounds.HIT)) {
                    Knockdowns.knocked(body, up);
                }
            }
            t.carried.clear();
            ItoMoves.sound(player, player.m_20182_(), AlloSounds.TAIL, 2.0F, 0.75F);
        });
        // held on the snout while the head swings up into the toss
        for (int k = 0; k < AlloForm.TOSS_AT; k++) {
            int tick = k;
            later(player, k, () -> {
                State t = state(player);
                double[] o = AlloScene.bite(true, AlloForm.B_TOSS, tick, false);
                for (int i = 0; i < t.carried.size(); i++) {
                    double side = (i % 2 == 0 ? 1 : -1) * ((i + 1) / 2) * 1.2;
                    place(player, t.carried.get(i), at(player.m_20182_(), player.m_146908_(), o[0], Math.max(0.0, o[1] - 3.0), side));
                }
            });
        }
    }

    // ------------------------------------------------------------------------------------------------------ Extinction Event (M)

    static void extinction(ServerPlayer player, State s, long now) {
        if (!open(player, AlloKit.EXTINCTION)) {
            return;
        }
        LivingEntity foe = sighted(player, AlloRules.EXTINCTION_REACH);
        if (foe == null) {
            Say.hint(player, Say.Look.FRUIT, "No prey in sight");
            return;
        }
        boolean beast = phase(player) == AlloForm.BEAST;
        ItoMoves.cool(player, AlloKit.EXTINCTION, AlloRules.EXTINCTION_COOL);
        Vec3 start = player.m_20182_();
        float yaw = yawTo(start, foe.m_20182_(), player.m_146908_());
        player.m_146922_(yaw);
        int phase = beast ? AlloForm.EXTINCTION_BEAST : AlloForm.EXTINCTION;
        AlloServer.enter(player, phase, false); // drops every move under way, then the scene begins
        Scene sc = new Scene();
        sc.phase = phase;
        sc.from = now;
        sc.start = start;
        sc.yaw = yaw;
        sc.foe = foe;
        sc.still = BossGuard.immovable(foe) || !CrowdControl.allow(foe, player, AlloForm.length(phase));
        String clip = AlloScene.travelling(phase);
        double charge = AlloScene.path(clip, AlloForm.EX_RISING)[0];
        double reach = AlloScene.jaws(phase, AlloForm.EX_RISING)[0];
        Vec3 to = foe.m_20182_().m_82546_(start);
        double distance = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
        sc.delta = Math.max(-charge, distance - reach);
        State t = state(player);
        t.scene = sc;
        t.busyUntil = now + AlloForm.length(phase);
        ItoMoves.fx(player, SCENE, foe.m_19879_(), start, Vec3.f_82478_, yaw, 0, 0, 0);
        ItoMoves.sound(player, start, beast ? AlloSounds.GROWL_BEAST : AlloSounds.GROWL, 2.0F, 0.9F);
    }

    /** The scene's frame: its start and facing. */
    static Vec3 scene(Scene sc, double forward, double up, double right) {
        return at(sc.start, sc.yaw, forward, up, right);
    }

    /** Where the one held in the scene's jaws goes, kept to the user as it truly stands. */
    static Vec3 heldInScene(ServerPlayer player, Scene sc, double t) {
        double[] foe = AlloScene.foe(sc.phase, t);
        double[] path = AlloScene.path(AlloScene.travelling(sc.phase), t);
        return at(player.m_20182_(), sc.yaw, foe[0] - path[0], foe[1] - path[1], foe[2] - path[2]);
    }

    static void sceneTick(ServerPlayer player, State s, long now) {
        Scene sc = s.scene;
        int length = AlloForm.length(sc.phase);
        long t = now - sc.from;
        if (t >= length || !AlloForm.extinction(phase(player))) {
            s.scene = null;
            return;
        }
        String clip = AlloScene.travelling(sc.phase);
        double charge = AlloScene.path(clip, AlloForm.EX_RISING)[0];
        double[] p = AlloScene.path(clip, t + 1);
        double share = t + 1 >= AlloForm.EX_RISING ? 1.0 : charge > 0.1 ? Math.max(0.0, Math.min(1.0, p[0] / charge)) : 1.0;
        toward(player, scene(sc, p[0] + sc.delta * share, 0.0, p[2]), 3.0);
        LivingEntity foe = sc.foe;
        boolean alive = foe != null && foe.m_6084_() && foe.m_9236_() == player.m_9236_();
        if (t == AlloForm.EX_RISING) {
            rising(player, s, sc, alive);
            if (s.scene == null) {
                return;
            }
        }
        beats(player, sc, t, alive);
        if (!alive || !sc.caught || sc.still || t < AlloForm.EX_RISING) {
            return;
        }
        // the one caught kept where the scene has it
        Vec3 want;
        if (t < AlloForm.EX_CATCH) {
            double u = (t - AlloForm.EX_RISING) / (double) (AlloForm.EX_CATCH - AlloForm.EX_RISING);
            double e = u * u * (3.0 - 2.0 * u);
            Vec3 to = heldInScene(player, sc, AlloForm.EX_CATCH);
            want = sc.foeFrom.m_82549_(to.m_82546_(sc.foeFrom).m_82490_(e)).m_82520_(0.0, Math.sin(Math.PI * u) * 1.5, 0.0);
        } else if (t <= AlloForm.EX_RELEASE) {
            want = heldInScene(player, sc, t);
        } else if (t <= AlloForm.EX_LANDING) {
            if (sc.landing == null) {
                double[] foe0 = AlloScene.foe(sc.phase, AlloForm.EX_LANDING);
                double[] path0 = AlloScene.path(clip, AlloForm.EX_RELEASE);
                sc.landing = ground(player, at(player.m_20182_(), sc.yaw, foe0[0] - path0[0], 1.0, foe0[2] - path0[2]));
                sc.foeFrom = foe.m_20182_();
            }
            double u = (t - AlloForm.EX_RELEASE) / (double) (AlloForm.EX_LANDING - AlloForm.EX_RELEASE);
            want = new Vec3(sc.foeFrom.f_82479_ + (sc.landing.f_82479_ - sc.foeFrom.f_82479_) * u,
                sc.foeFrom.f_82480_ + (sc.landing.f_82480_ - sc.foeFrom.f_82480_) * u * u,
                sc.foeFrom.f_82481_ + (sc.landing.f_82481_ - sc.foeFrom.f_82481_) * u);
        } else if (t < AlloForm.EX_SCOOP - 4) {
            want = sc.landing;
        } else if (t < AlloForm.EX_SCOOP) {
            double u = (t - (AlloForm.EX_SCOOP - 4)) / 4.0;
            Vec3 to = heldInScene(player, sc, AlloForm.EX_SCOOP);
            want = sc.landing.m_82549_(to.m_82546_(sc.landing).m_82490_(u));
        } else if (t <= AlloForm.EX_TOSS) {
            want = heldInScene(player, sc, t);
            sc.foeFrom = want;
        } else if (t < AlloForm.EX_AERIAL) {
            double u = (t - AlloForm.EX_TOSS) / (double) (AlloForm.EX_AERIAL - AlloForm.EX_TOSS);
            Vec3 to = heldInScene(player, sc, AlloForm.EX_AERIAL);
            double[] a = {sc.foeFrom.f_82479_ - sc.start.f_82479_, sc.foeFrom.f_82480_ - sc.start.f_82480_, sc.foeFrom.f_82481_ - sc.start.f_82481_};
            double[] b = {to.f_82479_ - sc.start.f_82479_, to.f_82480_ - sc.start.f_82480_, to.f_82481_ - sc.start.f_82481_};
            double[] f = AlloScene.flight(a, b, u);
            want = new Vec3(sc.start.f_82479_ + f[0], sc.start.f_82480_ + f[1], sc.start.f_82481_ + f[2]);
        } else if (t <= AlloForm.EX_IMPACT) {
            want = heldInScene(player, sc, t);
        } else {
            if (sc.crater == null) {
                sc.crater = ground(player, foe.m_20182_());
            }
            want = sc.crater;
        }
        place(player, foe, want);
    }

    /** The rising check: the charge either meets the one hunted or was dodged, which ends the ultimate there. */
    static void rising(ServerPlayer player, State s, Scene sc, boolean alive) {
        double[] jaws = AlloScene.jaws(sc.phase, AlloForm.EX_RISING);
        double[] path = AlloScene.path(AlloScene.travelling(sc.phase), AlloForm.EX_RISING);
        boolean hit = false;
        if (alive) {
            Vec3 rel = StyleCombat.middle(sc.foe).m_82546_(player.m_20182_());
            Vec3 f = at(Vec3.f_82478_, sc.yaw, 1.0, 0.0, 0.0);
            Vec3 r = at(Vec3.f_82478_, sc.yaw, 0.0, 0.0, 1.0);
            double along = rel.m_82526_(f);
            double side = rel.m_82526_(r) - (jaws[2] - path[2]);
            double width = sc.foe.m_20205_() * 0.5;
            hit = along >= -1.5 && along <= jaws[0] - path[0] + AlloRules.EXTINCTION_CATCH + width
                && Math.abs(side) <= AlloRules.EXTINCTION_CATCH + width && rel.f_82480_ >= -2.5 && rel.f_82480_ <= jaws[1] + 2.0;
        }
        if (!hit) {
            // dodged: the ultimate ends, its cooldown the shorter one
            MoveRests.rest(player, AlloKit.EXTINCTION, AlloRules.EXTINCTION_MISSED_COOL);
            com.hexhaki.fruit.FruitServer.sync(player);
            AlloServer.missed(player);
            Say.hint(player, Say.Look.FRUIT, "The prey slipped away");
            ItoMoves.sound(player, player.m_20182_(), AlloSounds.STEP, 1.2F, 1.1F);
            ItoMoves.fx(player, DUST, ++seeds, player.m_20182_(), Vec3.f_82478_, 0, 0, 2.5, 0);
            s.scene = null;
            AlloServer.enter(player, sc.phase == AlloForm.EXTINCTION_BEAST ? AlloForm.BEAST : AlloForm.HYBRID, false);
            return;
        }
        sc.caught = true;
        sc.foeFrom = sc.foe.m_20182_();
        int rest = AlloForm.length(sc.phase) - AlloForm.EX_RISING;
        if (!sc.still) {
            int ticks = CrowdControl.hard(sc.foe, player, rest);
            if (ticks > 0) {
                Clashes.stagger(sc.foe, now(player), ticks);
            }
        }
    }

    /** The scene's blows on their beats; a boss takes them where it stands. */
    static void beats(ServerPlayer player, Scene sc, long t, boolean alive) {
        LivingEntity foe = sc.foe;
        Vec3 d = at(Vec3.f_82478_, sc.yaw, 1.0, 0.0, 0.0);
        Vec3 there = alive ? StyleCombat.middle(foe) : player.m_20182_();
        boolean beast = AlloScene.beastJaws(sc.phase, t);
        if (t == AlloForm.EX_RISING && sc.caught) {
            blow(player, sc, AlloRules.EX_CHECK_DAMAGE, d, AlloSounds.HIT);
            ItoMoves.fx(player, DUST, ++seeds, foe.m_20182_(), Vec3.f_82478_, 0, 0, 2.0, 0);
        } else if (t == AlloForm.EX_CATCH && sc.caught) {
            blow(player, sc, AlloRules.EX_CATCH_DAMAGE, d, null);
            snap(player, there, d, beast, 1.0);
        } else if (t == AlloForm.EX_LANDING && sc.caught) {
            Vec3 floor = sc.landing != null ? sc.landing : ground(player, there);
            blow(player, sc, AlloRules.EX_LANDING_DAMAGE, new Vec3(0.0, -1.0, 0.0), null);
            broken(player, floor, d, 3.6, 0.7, AlloSounds.SLAM, 2.0F);
            quake(player, floor, 20.0, 0.5F, 10);
        } else if (t == AlloForm.EX_BEAST && sc.phase == AlloForm.EXTINCTION) {
            // the hybrid drops forward into the beast mid-hunt
            ItoMoves.sound(player, player.m_20182_(), AlloSounds.MORPH, 2.0F, 0.85F);
            ItoMoves.sound(player, player.m_20182_(), AlloSounds.BELLOW, 3.0F, 1.05F);
            ItoMoves.fx(player, DUST, ++seeds, player.m_20182_(), Vec3.f_82478_, 0, 0, 5.0, 0);
            ItoMoves.lightning(player, player.m_20182_().m_82520_(0.0, 5.0, 0.0));
        } else if (t == AlloForm.EX_SCOOP && sc.caught) {
            blow(player, sc, AlloRules.EX_SCOOP_DAMAGE, new Vec3(0.0, 1.0, 0.0), null);
            snap(player, there, new Vec3(d.f_82479_, 0.0, d.f_82481_), true, 0.8);
        } else if (t == AlloForm.EX_TOSS) {
            ItoMoves.sound(player, player.m_20182_(), AlloSounds.TAIL, 2.2F, 0.75F);
        } else if (t == AlloForm.EX_LEAP) {
            ItoMoves.fx(player, DUST, ++seeds, player.m_20182_(), Vec3.f_82478_, 0, 0, 6.0, 0);
            ItoMoves.sound(player, player.m_20182_(), AlloSounds.STEP, 2.4F, 0.75F);
            quake(player, player.m_20182_(), 24.0, 0.45F, 8);
        } else if (t == AlloForm.EX_AERIAL && sc.caught) {
            blow(player, sc, AlloRules.EX_AERIAL_DAMAGE, d, null);
            snap(player, there, d, true, 1.15);
        } else if (t == AlloForm.EX_IMPACT) {
            impact(player, sc, alive);
        } else if (t == AlloForm.EX_ROAR) {
            Vec3 head = player.m_20182_().m_82520_(0.0, 9.0, 0.0);
            ItoMoves.sound(player, head, AlloSounds.BELLOW, 4.0F, 0.94F);
            ItoMoves.fx(player, ROAR_RING, ++seeds, head, d, 1, 0, 9.0, 0);
            ItoMoves.lightning(player, head);
            quake(player, player.m_20182_(), 40.0, 0.6F, 30);
        }
        for (int rush : AlloForm.EX_RUSHES) {
            if (t == rush - 6) {
                ItoMoves.sound(player, player.m_20182_(), AlloSounds.STEP, 2.2F, 0.9F);
            } else if (t == rush && sc.caught) {
                blow(player, sc, AlloRules.EX_RUSH_DAMAGE, d, AlloSounds.HIT);
                ItoMoves.fx(player, DUST, ++seeds, alive ? foe.m_20182_() : player.m_20182_(), Vec3.f_82478_, 0, 0, 3.0, 0);
                quake(player, there, 20.0, 0.4F, 6);
            }
        }
    }

    /** One of the scene's blows on the one caught (no throw: the scene carries it). */
    static void blow(ServerPlayer player, Scene sc, float damage, Vec3 d, String sound) {
        LivingEntity foe = sc.foe;
        if (foe == null || !foe.m_6084_()) {
            return;
        }
        if (sc.still && StyleCombat.middle(foe).m_82554_(player.m_20182_()) > 40.0) {
            return; // a boss out of the scene's reach takes no blows
        }
        strike(player, foe, damage, Vec3.f_82478_, null, d, true, sound);
    }

    /** The plummet's end: the one caught driven into a crater, everyone else round it thrown out. */
    static void impact(ServerPlayer player, Scene sc, boolean alive) {
        LivingEntity foe = sc.foe;
        Vec3 floor = ground(player, alive && sc.caught ? foe.m_20182_() : player.m_20182_().m_82549_(at(Vec3.f_82478_, sc.yaw, 9.0, 0.0, 0.0)));
        sc.crater = floor;
        if (alive && sc.caught && !sc.still) {
            place(player, foe, floor);
        }
        if (sc.caught) {
            blow(player, sc, AlloRules.EX_IMPACT_DAMAGE, new Vec3(0.0, -1.0, 0.0), null);
        }
        ShipStrikes.sphere(player, floor.m_82520_(0.0, 1.0, 0.0), AlloRules.CRATER, com.hexhaki.piece.fleet.ShipBlows.ULTIMATE_BLOW); // Extinction
        for (LivingEntity other : around(player, floor, AlloRules.CRATER, -2.0, 4.0)) {
            if (other == foe) {
                continue;
            }
            Vec3 way = LucciMoves.way(player, floor, StyleCombat.middle(other));
            Vec3 push = thrown(way, 6.0).m_82520_(0.0, 0.35, 0.0);
            if (strike(player, other, AlloRules.CRATER_DAMAGE, push, Hit.Weight.HEAVY, way, true, null)) {
                Knockdowns.knocked(other, push);
            }
        }
        if (close(player, floor) != null) {
            ItoMoves.fx(player, CRATER, ++seeds, floor, Vec3.f_82478_, 0, 0, AlloRules.CRATER, 200);
        } else {
            ItoMoves.fx(player, RING, ++seeds, floor, new Vec3(0.0, -1.0, 0.0), 1, 0, AlloRules.CRATER * 0.7, 0); // brought down on nothing: the burst alone
        }
        ItoMoves.sound(player, floor, AlloSounds.FALL, 4.0F, 1.0F);
        ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), floor.m_82520_(0.0, 1.5, 0.0), AlloRules.CRATER);
        quake(player, floor, 48.0, 0.9F, 24);
    }
}
