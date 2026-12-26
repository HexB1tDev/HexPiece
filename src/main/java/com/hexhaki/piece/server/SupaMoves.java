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
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.fx.Impact;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.supa.SupaArt;
import com.hexhaki.piece.supa.SupaPace;
import com.hexhaki.piece.supa.SupaSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Supa Supa no Mi's moves (server/SupaKit has their keys and words). A body made of blades fights by flow: the claws chain into one
 * another, a press just before the body is free is kept, not lost, they can be used while skating, a dash gathers and settles (supa/SupaPace)
 * and what it hits stays with it, and most moves answer a second press: the X in flight stops and saws where it is, the drills are driven
 * home at once, the skater whirls round and throws a cut off the skates, Spider's steel bursts, Sparkling Daisy goes back through whoever it
 * passed, the whirl lets its blades go. What is thrown goes where the crosshair rests, or at the foe it just misses. Everyone sees it through
 * one small message, {@link S2CUoFx} (kinds {@link #PARTS} to {@link #THRUST}, within 200 to 219): which blades a body has out, which clip its
 * edges are cutting in, and the cuts in the air (client/supa/SupaFx, supa/SupaArt, supa/SupaSteel).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class SupaMoves {
    // ---- what the clients draw (S2CUoFx kinds 200 to 219 are the Supa fruit's)
    /** Which blades a body has out: user, bx the mask (ARMS, CLAWS, DRILLS, SKATES, STEEL), size Spider's stored blows (0 to 1), ticks how long. */
    public static final int PARTS = 200;
    /** A flying slash: id its seed, x, y, z from, a its step a tick, bx 1 an X (Atomic Spar), by its tilt, size its scale, ticks its flight. */
    public static final int SLASH = 201;
    /** A flying slash ending: id its seed, x, y, z where, a its way, bx 1 against something solid. */
    public static final int SLASH_END = 202;
    /** One of the fruit's clips begins on a body: user, id its place in SupaArt.CLIPS (its edges' trails, the held blade growing). */
    public static final int CLIP = 203;
    /** A cut landing: x, y, z where, a its way, bx the gash's angle, by its length (0 none), size how many sparks. */
    public static final int HIT = 204;
    /** A blow glancing off the steel body: x, y, z where, a its way. */
    public static final int GLANCE = 205;
    /**
     * One's own dash and its wake: user, x, y, z to, a from, bx how long it gathers, by 0 Spiral Hollow, 1 Sparkling Daisy, size 1 when it is held
     * to its line (through the air) and 0 when the body keeps its own fall (over the ground), ticks (0: it stops here).
     */
    public static final int DASH = 206;
    /** Atomic Spar's X left glowing on a body: id the body, ticks until it bursts. */
    public static final int BRAND = 207;
    /** Blades flung out all round: x, y, z the middle, size how far, bx how many, by 1 with ground under them to break. */
    public static final int BURST = 208;
    /** Sparkling Daisy's flower of cuts: id the body, x, y, z its middle, size, ticks until it opens. */
    public static final int BLOOM = 209;
    /** Atomic Spar's X stopped and sawing: id its seed, x, y, z where, a its way, size its reach, ticks how long. */
    public static final int SAW = 210;
    /** Spiral Hollow driven home: x, y, z where, a its way, size. */
    public static final int THRUST = 211;

    /** The blade masks (client/supa/SupaFx has the same). */
    static final int ARMS = 1;
    static final int CLAWS = 2;
    static final int DRILLS = 4;
    static final int SKATES = 8;
    static final int STEEL = 16;

    // ---- numbers
    /** The N key's ability number (client/FruitKeyN). */
    static final int N_SLOT = 40;
    /** RMB held longer than this (ticks) charges the slash, fully in {@link #CHARGE_FULL} more. */
    static final int TAP = 5;
    public static final int CHARGE_FULL = 30;
    /** A flying slash: speed (blocks a tick), how far, its reach round its middle (times its scale), its roll. */
    public static final double SLASH_SPEED = 1.7;
    static final double SLASH_RANGE = 24.0;
    static final double SLASH_REACH = 1.2;
    static final double SLASH_TILT = 0.5;
    /** How far beside the crosshair (blocks a block of range) a foe is still found by what is thrown. */
    static final double SLACK = 0.05;
    /** A press this long before the body is free is kept until it is (ticks). */
    static final int EARLY = 6;
    /** Spar Claw: four blows, each so many ticks after the one before (tools/supa_anims.CHAIN), a rest after the last; its reach, its arc. */
    static final int CLAW_EVERY = 6;
    static final int CLAW_REST = 11;
    static final int CLAW_CHAIN = 4;
    /** The chain is forgotten when no blow follows for this long; a press this early is kept for when the next blow is due. */
    static final int CLAW_FORGET = 14;
    static final int CLAW_EARLY = 5;
    static final double CLAW_REACH = 3.4;
    static final double CLAW_ARC = 78.0;
    /** Atomic Spar: how long its mark glows on a body before it bursts. */
    public static final int BRAND_WAIT = 8;
    /** The X stopped in the air: how long it saws there, its reach, how often it cuts, how far it draws people in. */
    public static final int SAW_TICKS = 24;
    public static final double SAW_REACH = 2.5;
    static final int SAW_EVERY = 4;
    static final double SAW_DRAW = 5.0;
    /** Spiral Hollow: how far; how often the drills bite whoever is on them. */
    static final double SPIRAL_LENGTH = 13.0;
    static final int SPIRAL_BITE = 3;
    /** Looked up this steeply from the ground (or from the air), it is driven along the look; no steeper down than this. */
    static final double SPIRAL_RISE = 0.35;
    static final double SPIRAL_DIVE = -0.8;
    /** Atomic Spurt: how long, its cut's reach, one stride clip after another (tools/supa_anims.skate). */
    public static final int SPURT_TICKS = 112;
    static final double SPURT_REACH = 1.7;
    static final int STRIDE_FIRST = 40;
    static final int STRIDES = 36;
    /** The skater's whirl: when its cut goes, how far, its size; what it does to those beside the skater. */
    static final int SPIN_AT = 4;
    static final double SPIN_RANGE = 18.0;
    static final double SPIN_SCALE = 2.1;
    static final double SPIN_REACH = 3.2;
    /** Spider: how long; the blows it can store. */
    public static final int SPIDER_TICKS = 160;
    static final int STORED_MOST = 10;
    /** Sparkling Daisy: how far it looks for its target, how far past it; its petals open this long after the blade has passed. */
    static final double DAISY_RANGE = 16.0;
    static final double DAISY_PAST = 3.2;
    public static final int DAISY_BREATH = 10;
    /** Spar Break: the whirl's length (tools/supa_anims.WHIRL), when it starts cutting, its reach, a cut every so many ticks. */
    public static final int BREAK_TICKS = 31;
    static final int BREAK_FROM = 6;
    public static final double BREAK_REACH = 3.8;
    static final int BREAK_EVERY = 4;

    private static final UUID STRIDE = UUID.fromString("6f0f6a3e-5a0c-4a6b-9a57-2f3c7d1be701");

    static final class State {
        long busyUntil;
        long useSince = -1;
        boolean charging;
        /** Which arm throws the next slash. */
        boolean left;
        long clawNext;
        long clawLast = Long.MIN_VALUE / 2;
        boolean clawKept;
        int claws;
        int mask;
        long maskUntil;
        long spurtUntil = -1;
        long strideNext;
        long spiderUntil = -1;
        int stored;
        long breakUntil = -1;
        long breakFrom;
        /** The key pressed just before the body was free ({@link #USE} the use button), and when; -1 none. */
        int kept = -1;
        long keptAt;
        /** Atomic Spar's X while it flies. */
        Slash cross;
        /** The dash under way. */
        Dash dash;
        /** Whether the skater has whirled round in this skating. */
        boolean spun;
        /** Sparkling Daisy: whom it passed, held shut until it opens; a second pass asked for, or made. */
        LivingEntity daisy;
        long daisyOpens;
        boolean daisyAgain;
        boolean daisyBack;
        final Map<Integer, Long> cut = new HashMap<>();
    }

    /** The use button among the kept presses. */
    static final int USE = -2;

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    private static final List<UoMoves.Live> LIVE = WorldMemory.of(new ArrayList<>());
    private static final Map<String, long[]> HEARD = WorldMemory.of(new HashMap<>());
    private static int seeds;

    private SupaMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, double bx, double by, double size, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(kind, id, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) a.f_82479_,
            (float) a.f_82480_, (float) a.f_82481_, (float) bx, (float) by, 0, (float) size, ticks));
    }

    static void sound(ServerPlayer player, Vec3 at, String name, float volume, float pitch) {
        SoundEvent event = com.hexhaki.piece.PieceSounds.event(name);
        if (event != null) {
            player.m_9236_().m_6263_(null, at.f_82479_, at.f_82480_, at.f_82481_, event, SoundSource.PLAYERS, volume, pitch);
        }
    }

    /** At most {@code most} of one event of one user's in any {@code gap} ticks (a crowd cut at once is one or two sounds). */
    static void sounds(ServerPlayer player, Vec3 at, String name, float volume, float pitch, int most, int gap) {
        long now = now(player);
        long[] heard = HEARD.computeIfAbsent(player.m_20148_() + name, k -> new long[] {Long.MIN_VALUE / 2, 0});
        if (now - heard[0] >= gap || now < heard[0]) {
            heard[0] = now;
            heard[1] = 0;
        }
        if (heard[1]++ < most) {
            sound(player, at, name, volume, pitch);
        }
    }

    static boolean ready(ServerPlayer player, FruitMove move) {
        return MoveRests.ready(player, move);
    }

    static void cool(ServerPlayer player, FruitMove move, int ticks) {
        MoveRests.start(player, move, ticks);
        FruitServer.sync(player);
    }

    /** One of the fruit's clips on the body, and every client told, so that its edges leave their trails. */
    static void animate(ServerPlayer player, String name) {
        HakiServerController.animate(player, name, 1);
        told(player, name);
    }

    /** The same for a clip held only as long as its move ({@code ticks}). */
    static void hold(ServerPlayer player, String name, int ticks) {
        ClipHold.play(player, name, ticks);
        told(player, name);
    }

    private static void told(ServerPlayer player, String name) {
        fx(player, CLIP, SupaArt.CLIPS.indexOf(name), player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
    }

    static void later(ServerPlayer player, int ticks, Runnable action) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        LIVE.add(new UoMoves.Later(level, now(player) + Math.max(0, ticks), () -> {
            if (player.m_6084_()) {
                action.run();
            }
        }));
    }

    static boolean busy(State s, long now) {
        return s.useSince >= 0 || now < s.busyUntil || now < s.breakUntil;
    }

    /** {@code mask} out on the user for {@code ticks} (beside what Spider and Atomic Spurt keep out), told to everyone near. */
    static void parts(ServerPlayer player, State s, int mask, int ticks) {
        s.mask = mask;
        s.maskUntil = now(player) + ticks;
        send(player, s);
    }

    /** What the user's body shows now: the move's blades, Spider's steel, Atomic Spurt's skates. */
    static void send(ServerPlayer player, State s) {
        long now = now(player);
        // each kind for as long as it is out: a claw put away leaves the skates under the feet
        part(player, s.mask, s.maskUntil - now, s);
        part(player, STEEL, s.spiderUntil - now, s);
        part(player, SKATES, s.spurtUntil - now, s);
    }

    private static void part(ServerPlayer player, int mask, long ticks, State s) {
        if (mask != 0) {
            fx(player, PARTS, 0, player.m_20182_(), Vec3.f_82478_, mask, 0, s.stored / (double) STORED_MOST, (int) Math.max(0, ticks));
        }
    }

    static Vec3 flat(ServerPlayer player) {
        return MaguMoves.flat(player);
    }

    static Vec3 chest(ServerPlayer player) {
        return player.m_146892_().m_82520_(0.0, -0.4, 0.0);
    }

    /** The level way from {@code from} to {@code to}, {@code otherwise} if they stand on one another. */
    static Vec3 level(Vec3 from, Vec3 to, Vec3 otherwise) {
        Vec3 way = new Vec3(to.f_82479_ - from.f_82479_, 0, to.f_82481_ - from.f_82481_);
        return way.m_82556_() < 1.0E-4 ? otherwise : way.m_82541_();
    }

    /** A cut lands on {@code body}: damage, a push, a gash of light at {@code angle} and sparks (the Conqueror's lightning at the strike). */
    static void cut(ServerPlayer player, LivingEntity body, float damage, Vec3 push, double angle) {
        if (bite(player, body, damage, push, angle)) {
            StyleCombat.push(body, body.m_20184_().m_82490_(0.3).m_82549_(push));
        }
    }

    /** The same without moving {@code body}; whether it was hurt. */
    static boolean bite(ServerPlayer player, LivingEntity body, float damage, Vec3 way, double angle) {
        Vec3 at = StyleCombat.middle(body);
        boolean hurt = MaguMoves.hurt(player, body, damage);
        Vec3 off = way.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : way.m_82541_();
        double length = Math.min(1.9, 0.7 + damage * 0.075) * Math.max(0.8, Math.min(1.8, body.m_20206_() / 1.8));
        fx(player, HIT, ++seeds, at, off, angle, length, Math.min(1.0, damage / 10.0), 0);
        sounds(player, at, SupaSounds.CUT, 0.9F, 0.95F + (seeds % 5) * 0.04F, 2, 3);
        lightning(player, at, 2.0, 5);
        return hurt;
    }

    /** Per user: when the strikes' lightning may next go (ticks). */
    private static final Map<UUID, Long> BOLTS = WorldMemory.of(new HashMap<>());
    static final int BOLT_GAP = 4;

    /**
     * The Conqueror's lightning at a strike (visual only, gated on the Conqueror's Haki and Ryou inside ConquerorAura), at most once every
     * {@link #BOLT_GAP} ticks a user: Spar Break or Atomic Spurt through a crowd is one burst at a time, never a flood of bolts.
     */
    static void lightning(ServerPlayer player, Vec3 at, double radius, int count) {
        long now = now(player);
        Long next = BOLTS.get(player.m_20148_());
        if (next != null && now < next && now >= next - BOLT_GAP) {
            return;
        }
        if (ConquerorAura.mixed(player, at, radius, count, -1.0)) {
            BOLTS.put(player.m_20148_(), now + BOLT_GAP);
        }
    }

    /** The way from {@code from} to what the crosshair rests on, or to the foe it just misses. */
    static Vec3 aim(ServerPlayer player, Vec3 from, double range) {
        LivingEntity body = PikaMoves.aimed(player, range, SLACK);
        Vec3 look = player.m_20154_();
        Vec3 eye = player.m_146892_();
        Vec3 end = body != null ? StyleCombat.middle(body) : Hulls.clip((ServerLevel) player.m_9236_(), eye, eye.m_82549_(look.m_82490_(range)), player).m_82450_();
        Vec3 way = end.m_82546_(from);
        // too close to tell, or behind the hand: straight along the look
        return way.m_82553_() < 1.5 || way.m_82526_(look) <= 0.0 ? look : way.m_82541_();
    }

    /** Whether there is ground close under {@code player} to break. */
    static boolean grounded(ServerPlayer player) {
        return ItoMoves.ground((ServerLevel) player.m_9236_(), player.m_20182_(), 0.5, 1.2) != null;
    }

    /** Living foes in front of {@code player} within {@code reach} and {@code arc} degrees each side of the look. */
    static List<LivingEntity> ahead(ServerPlayer player, double reach, double arc) {
        List<LivingEntity> out = new ArrayList<>();
        Vec3 eye = chest(player);
        Vec3 look = flat(player);
        double cos = Math.cos(Math.toRadians(arc));
        for (LivingEntity body : PikaMoves.foes(player, eye, reach)) {
            Vec3 d = StyleCombat.middle(body).m_82546_(eye);
            Vec3 f = new Vec3(d.f_82479_, 0, d.f_82481_);
            double l = f.m_82553_();
            if (l < 0.6 || f.m_82526_(look) / l >= cos) {
                out.add(body);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    static void press(ServerPlayer player, int slot) {
        State s = state(player);
        long now = now(player);
        if (player.m_20159_() || again(player, s, slot, now)) {
            return;
        }
        if (busy(s, now)) {
            keep(s, now, slot);
            return;
        }
        if (slot == N_SLOT) {
            sparBreak(player, s);
        } else if (slot == SupaKit.ATOMIC.slot()) {
            atomicSpar(player, s);
        } else if (slot == SupaKit.SPIRAL.slot()) {
            spiralHollow(player, s);
        } else if (slot == SupaKit.SPURT.slot()) {
            if (now < s.spurtUntil) {
                skaterSpin(player, s);
            } else {
                atomicSpurt(player, s);
            }
        } else if (slot == SupaKit.SPIDER.slot()) {
            if (now < s.spiderUntil) {
                spiderBurst(player, s);
            } else {
                spider(player, s);
            }
        } else if (slot == SupaKit.DAISY.slot()) {
            sparklingDaisy(player, s);
        }
    }

    /** The second press of a move still under way, whatever the body is doing: whether there was one to answer it. */
    private static boolean again(ServerPlayer player, State s, int slot, long now) {
        if (slot == SupaKit.ATOMIC.slot() && s.cross != null) {
            s.cross.stop(player);
            return true;
        }
        if (slot == SupaKit.SPIRAL.slot() && s.dash != null && s.dash.kind == 0) {
            s.dash.home |= now - s.dash.begun > SupaPace.DRILL_WIND;
            return true;
        }
        if (slot == SupaKit.DAISY.slot() && s.daisy != null && !s.daisyBack) {
            s.daisyAgain = true; // carried out by the tick, once the blade is through
            return true;
        }
        if (slot == N_SLOT && now < s.breakUntil) {
            if (now - s.breakFrom > BREAK_FROM + BREAK_EVERY) {
                s.breakUntil = now;
                animate(player, "supa_break_end");
            }
            return true;
        }
        return false;
    }

    /** A press the body is not free for yet, kept if it is about to be (the last one pressed counts). */
    private static void keep(State s, long now, int key) {
        if (s.useSince < 0 && Math.max(s.busyUntil, s.breakUntil) - now <= EARLY) {
            s.kept = key;
            s.keptAt = now;
        }
    }

    // ------------------------------------------------------------------------------------------------------ LMB: Spar Claw

    /** The attack button: the next blow of the claws' chain, or the press kept for the moment it is due. */
    static void claw(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (player.m_20159_() || s.useSince >= 0 || now < s.breakUntil) {
            return;
        }
        if (now < s.clawNext || now < s.busyUntil) {
            s.clawKept |= Math.max(s.clawNext, s.busyUntil) - now <= CLAW_EARLY;
            return;
        }
        s.clawKept = false;
        s.claws = now - s.clawLast > CLAW_EVERY + CLAW_FORGET ? 0 : s.claws % CLAW_CHAIN;
        int blow = s.claws++;
        s.clawLast = now;
        s.clawNext = now + (blow == CLAW_CHAIN - 1 ? CLAW_REST : CLAW_EVERY);
        s.strideNext = s.clawNext + 4;
        parts(player, s, CLAWS, 22);
        switch (blow) {
            case 0 -> animate(player, "supa_claw_1");
            case 1 -> animate(player, "supa_claw_2");
            case 2 -> animate(player, "supa_claw_3");
            default -> animate(player, "supa_claw_4");
        }
        sound(player, chest(player), SupaSounds.CLAW, 0.85F + blow * 0.07F, blow == 3 ? 0.9F : 1.0F + blow * 0.05F);
        close(player, s);
        boolean last = blow == CLAW_CHAIN - 1;
        float damage = last ? 6.0F : 4.0F;
        double arc = last ? 180.0 : CLAW_ARC;
        int lands = last ? 3 : 2;
        boolean[] met = ClashBoard.swing(player, now, now + lands, CLAW_REACH, damage, com.hexhaki.piece.clash.ClashRules.Kind.BLADE);
        later(player, lands, () -> {
            if (ClashBoard.lands(player, met)) {
                return; // met by a blow coming back: the clash played instead
            }
            Vec3 f = flat(player);
            ShipStrikes.cone(player, chest(player), f, CLAW_REACH, Math.min(arc, 90.0), damage);
            for (LivingEntity body : ahead(player, CLAW_REACH, arc)) {
                Vec3 side = new Vec3(-f.f_82481_, 0, f.f_82479_);
                Vec3 push = switch (blow) {
                    case 0 -> f.m_82490_(0.18).m_82549_(side.m_82490_(0.12));
                    case 1 -> f.m_82490_(0.18).m_82549_(side.m_82490_(-0.12));
                    case 2 -> f.m_82490_(0.12).m_82520_(0, 0.42, 0);
                    default -> level(player.m_20182_(), body.m_20182_(), f).m_82490_(0.95).m_82520_(0, 0.32, 0);
                };
                cut(player, body, damage, push, blow == 0 ? -0.9 : blow == 1 ? 0.9 : blow == 2 ? 1.4 : 0.1);
            }
        });
    }

    /** A step in toward whoever the claws are meant for when they stand just out of reach (never while skating: the feet have their own way). */
    static void close(ServerPlayer player, State s) {
        if (now(player) < s.spurtUntil || !player.m_20096_()) {
            return;
        }
        LivingEntity near = null;
        double best = 5.2;
        for (LivingEntity body : ahead(player, 5.2, 32.0)) {
            double d = body.m_20182_().m_82554_(player.m_20182_()) - body.m_20205_() * 0.5;
            if (d < best) {
                best = d;
                near = body;
            }
        }
        if (near != null && best > 1.9) {
            StyleCombat.push(player, level(player.m_20182_(), near.m_20182_(), flat(player)).m_82490_(Math.min(0.62, (best - 1.5) * 0.34)));
        }
    }

    // ------------------------------------------------------------------------------------------------------ RMB: Flying Slash

    static void use(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (player.m_20159_()) {
            return;
        }
        if (busy(s, now)) {
            keep(s, now, USE);
            return;
        }
        if (!ready(player, SupaKit.SLASH)) {
            return;
        }
        s.useSince = now;
        s.charging = false;
    }

    static void useUp(ServerPlayer player) {
        State s = state(player);
        if (s.useSince < 0) {
            if (s.kept == USE) {
                s.kept = -1; // let go before the body was free: a quick one, thrown as soon as it is
                later(player, (int) Math.max(0, Math.max(s.busyUntil, s.breakUntil) - now(player)), () -> {
                    if (!busy(s, now(player)) && ready(player, SupaKit.SLASH)) {
                        throwSlash(player, s, 0.0, false);
                    }
                });
            }
            return;
        }
        long held = now(player) - s.useSince;
        double charge = s.charging ? Math.max(0.0, Math.min(1.0, (held - TAP) / (double) CHARGE_FULL)) : 0.0;
        boolean charged = s.charging;
        s.useSince = -1;
        s.charging = false;
        throwSlash(player, s, charge, charged);
    }

    /** The slash let go: its size and damage by {@code charge} (0 a tap, 1 full); taps go off one arm and then the other. */
    static void throwSlash(ServerPlayer player, State s, double charge, boolean charged) {
        cool(player, SupaKit.SLASH, charge <= 0.0 ? 12 : 28 + (int) (36 * charge));
        s.busyUntil = now(player) + (charged ? 9 : 6);
        s.strideNext = s.busyUntil + 3;
        boolean left = !charged && s.left;
        s.left = !charged && !s.left;
        if (charged) {
            animate(player, "supa_release");
        } else if (left) {
            animate(player, "supa_slash_l");
        } else {
            animate(player, "supa_slash_r");
        }
        parts(player, s, ARMS, 18);
        sound(player, chest(player), charge > 0.35 ? SupaSounds.GREAT : SupaSounds.SLASH, 1.0F + (float) charge * 0.3F, 1.0F);
        double scale = 1.0 + 1.6 * charge;
        float damage = (float) (5.5 + 8.5 * charge);
        double range = SLASH_RANGE + 14.0 * charge;
        later(player, 2, () -> {
            Vec3 from = chest(player).m_82549_(player.m_20154_().m_82490_(0.9));
            shoot(player, from, aim(player, from, range), scale, damage, range, false, charged ? SLASH_TILT * 0.4 : left ? -SLASH_TILT : SLASH_TILT);
        });
    }

    /** A crescent (or Atomic Spar's X, {@code cross}) flying from {@code from} along {@code way}, cutting through everyone it meets. */
    static Slash shoot(ServerPlayer player, Vec3 from, Vec3 way, double scale, float damage, double range, boolean cross, double tilt) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 step = way.m_82541_().m_82490_(SLASH_SPEED);
        int flight = (int) Math.ceil(range / SLASH_SPEED);
        int seed = ++seeds;
        fx(player, SLASH, seed, from, step, cross ? 1 : 0, tilt, scale, flight);
        Slash slash = new Slash(player, level, from, step, flight, seed, scale, damage, cross, tilt);
        LIVE.add(slash);
        return slash;
    }

    /** A flying cut. */
    static final class Slash implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        Vec3 at;
        final Vec3 step;
        int left;
        final int seed;
        final double scale;
        final float damage;
        /** Atomic Spar's: whoever it cuts is left marked with an X that bursts a moment later. */
        final boolean cross;
        final double tilt;
        final Set<Integer> struck = new HashSet<>();
        /** Its flight in the clashes: a flying blade meets other projectiles and coated blows where they touch. */
        final ClashFlights.Flight clash;
        float power = 1.0F;
        /** Stopped in the air (Atomic Spar pressed again): how many ticks of sawing are left, -1 while it flies. */
        int sawing = -1;

        Slash(ServerPlayer user, ServerLevel level, Vec3 at, Vec3 step, int left, int seed, double scale, float damage, boolean cross, double tilt) {
            this.user = user;
            this.level = level;
            this.at = at;
            this.step = step;
            this.left = left;
            this.seed = seed;
            this.scale = scale;
            this.damage = damage;
            this.cross = cross;
            this.tilt = tilt;
            this.clash = ClashFlights.shot(user, false, null, com.hexhaki.piece.clash.ClashRules.Kind.BLADE, com.hexhaki.piece.clash.Attack.Look.STEEL,
                step.m_82553_() * left, SLASH_REACH * scale, 0.0, damage, scale > 1.2, at, step, 0.6 * scale);
        }

        @Override
        public ServerLevel level() {
            return level;
        }

        /** Atomic Spar pressed again: the X stops where it is and saws there. */
        void stop(ServerPlayer player) {
            if (sawing >= 0) {
                return;
            }
            sawing = SAW_TICKS;
            state(player).cross = null;
            ClashFlights.close(clash);
            fx(user, SLASH_END, seed, at, step, 2, tilt, scale, 0);
            fx(user, SAW, seed, at, step.m_82541_(), 0, 0, SAW_REACH, SAW_TICKS);
            sound(user, at, SupaSounds.SAW, 1.3F, 1.0F);
        }

        private void gone() {
            State s = STATES.get(user.m_20148_());
            if (s != null && s.cross == this) {
                s.cross = null;
            }
        }

        /** The saw: whoever is near drawn in and cut again and again, then all of it thrown out at once. */
        private boolean saws() {
            if (!user.m_6084_()) {
                return true;
            }
            if (sawing-- <= 0) {
                blades(user, at, SAW_REACH + 1.0, 6.0F * power, 10, false);
                return true;
            }
            boolean cuts = sawing % SAW_EVERY == 0;
            if (cuts) {
                ShipStrikes.sphere(user, at, SAW_REACH, 2.0F * power);
            }
            for (LivingEntity body : PikaMoves.foes(user, at, SAW_DRAW)) {
                Vec3 middle = StyleCombat.middle(body);
                Vec3 in = at.m_82546_(middle);
                double far = in.m_82553_();
                StyleCombat.push(body, body.m_20184_().m_82490_(0.4).m_82549_(far < 0.2 ? Vec3.f_82478_ : in.m_82490_(Math.min(0.42, 0.12 + 0.1 * far) / far)));
                if (cuts && far < SAW_REACH + body.m_20205_() * 0.5) {
                    bite(user, body, 2.0F * power, step.m_82541_(), sawing * 0.7);
                }
            }
            return false;
        }

        @Override
        public boolean tick(long now) {
            if (sawing >= 0) {
                return this.saws();
            }
            boolean over = this.flies();
            if (over) {
                this.gone();
            }
            return over;
        }

        private boolean flies() {
            if (left-- <= 0 || !user.m_6084_()) {
                fx(user, SLASH_END, seed, at, step, 0, tilt, scale, 0);
                ClashFlights.close(clash);
                return true;
            }
            Vec3 to = at.m_82549_(step);
            ClashFlights.Met met = ClashFlights.sweep(clash, at, to);
            if (met != null && met.stopped()) {
                // met and spent in the clash: it breaks where they met, harming no one
                fx(user, SLASH_END, seed, met.at(), step, 1, tilt, scale, 0);
                ConquerorAura.exploded(user, level, met.at(), 1.2);
                ClashFlights.close(clash);
                return true;
            }
            if (met != null) {
                power = (float) met.left();
            }
            BlockHitResult block = Hulls.clip(level, at, to, user);
            Vec3 end = block.m_6662_() == HitResult.Type.BLOCK ? block.m_82450_() : to;
            ShipStrikes.line(user, at, end, SLASH_REACH * scale, damage);
            for (LivingEntity body : PikaMoves.crossed(user, at, end, SLASH_REACH * scale)) {
                if (struck.add(body.m_19879_())) {
                    cut(user, body, damage * power, step.m_82541_().m_82490_(cross ? 0.25 : 0.5 + 0.2 * scale).m_82520_(0, 0.15, 0), tilt);
                    if (cross) {
                        brand(user, body, 5.0F * power);
                    }
                }
            }
            if (end != to) {
                ClashFlights.close(clash);
                fx(user, SLASH_END, seed, end, step, 1, tilt, scale, 0);
                sounds(user, end, SupaSounds.CLANG, 0.9F + 0.2F * (float) scale, 1.0F, 1, 4);
                if (scale > 1.5) {
                    ConquerorAura.exploded(user, level, end, 1.6 * scale);
                }
                return true;
            }
            at = to;
            return false;
        }
    }

    // ------------------------------------------------------------------------------------------------------ Z: Atomic Spar

    /** Both arm blades cross and rip apart: an X flies out, cuts through everyone in its way and marks them ({@link Slash#stop} its second press). */
    static void atomicSpar(ServerPlayer player, State s) {
        if (!ready(player, SupaKit.ATOMIC)) {
            return;
        }
        cool(player, SupaKit.ATOMIC, 120);
        s.busyUntil = now(player) + 12;
        s.strideNext = s.busyUntil + 3;
        animate(player, "supa_spar");
        parts(player, s, ARMS, 24);
        sound(player, chest(player), SupaSounds.DRAW, 0.9F, 1.0F);
        later(player, 5, () -> {
            Vec3 from = chest(player).m_82549_(player.m_20154_().m_82490_(0.8));
            sound(player, from, SupaSounds.GREAT, 1.1F, 1.1F);
            s.cross = shoot(player, from, aim(player, from, 20.0), 1.7, 7.0F, 20.0, true, 0.0);
        });
    }

    /** Atomic Spar's X glowing on {@code body}, bursting open {@link #BRAND_WAIT} ticks later. */
    static void brand(ServerPlayer player, LivingEntity body, float damage) {
        fx(player, BRAND, body.m_19879_(), StyleCombat.middle(body), Vec3.f_82478_, 0, 0, Math.max(0.8, body.m_20206_() * 0.5), BRAND_WAIT);
        later(player, BRAND_WAIT, () -> {
            if (!body.m_6084_() || body.m_9236_() != player.m_9236_()) {
                return;
            }
            Vec3 at = StyleCombat.middle(body);
            if (MaguMoves.hurt(player, body, damage)) {
                StyleCombat.push(body, new Vec3(body.m_20184_().f_82479_, 0.38, body.m_20184_().f_82481_));
            }
            sounds(player, at, SupaSounds.MARK, 1.1F, 1.0F, 1, 3);
            ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), at, 2.4);
        });
    }

    // ------------------------------------------------------------------------------------------------------ the dashes

    /** What a dash does each tick: {@code k} its tick, the body there, the step it is taking. */
    interface Along {
        void tick(int k, Vec3 at, Vec3 step);
    }

    /**
     * One's own dash from {@code from} to {@code to} ({@code kind} 0 Spiral Hollow, 1 Sparkling Daisy): the user's own client carries the body by
     * supa/SupaPace, over the ground with its own weight (past a ledge it falls, up a block it climbs), or {@code held} to its line through the
     * air; {@code along} runs every tick of it where the body really is, {@code over} once, at its end or as soon as it is driven {@link #home}.
     */
    static final class Dash implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final int kind;
        final Vec3 whole;
        final long begun;
        final int wind;
        final int ticks;
        final Along along;
        final Runnable over;
        /** Ended by the second press. */
        boolean home;

        Dash(ServerPlayer user, Vec3 from, Vec3 to, int kind, boolean held, Along along, Runnable over) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.kind = kind;
            this.whole = to.m_82546_(from);
            this.wind = kind == 0 ? SupaPace.DRILL_WIND : SupaPace.DAISY_WIND;
            this.ticks = SupaPace.ticks(this.whole.m_82553_(), kind == 0 ? SupaPace.DRILL_SPEED : SupaPace.DAISY_SPEED, this.wind);
            this.begun = now(user);
            this.along = along;
            this.over = over;
            State s = state(user);
            s.dash = this;
            s.busyUntil = this.begun + this.ticks + 6;
            s.strideNext = s.busyUntil + 6;
            user.f_19789_ = 0.0F;
            fx(user, DASH, 0, to, from, this.wind, kind, held ? 1 : 0, this.ticks);
            climbs(user, s);
            LIVE.add(this);
        }

        @Override
        public ServerLevel level() {
            return level;
        }

        @Override
        public boolean tick(long now) {
            State s = STATES.get(user.m_20148_());
            if (s == null || s.dash != this) {
                return true;
            }
            int k = (int) (now - begun);
            if (user.m_6084_() && user.m_9236_() == level && !home && k <= ticks) {
                user.f_19789_ = 0.0F;
                if (k > wind) {
                    along.tick(k, user.m_20182_(), whole.m_82490_(SupaPace.at(k, wind, ticks) - SupaPace.at(k - 1, wind, ticks)));
                }
                return false;
            }
            s.dash = null;
            climbs(user, s);
            if (user.m_6084_() && user.m_9236_() == level) {
                if (home) {
                    fx(user, DASH, 0, user.m_20182_(), user.m_20182_(), 0, kind, 0, 0);
                    s.busyUntil = now + 6;
                    s.strideNext = s.busyUntil + 6;
                }
                over.run();
            }
            return true;
        }
    }

    /** Where a dash from {@code from} can get to; over the ground (not {@code held}) a single block in the way is climbed, not run into. */
    private static Vec3 reach(ServerPlayer player, Vec3 from, Vec3 to, boolean held) {
        double up = held ? 0.0 : 0.15; // (the line runs a block above it: just over the block's top)
        return PikaMoves.room(player, from.m_82520_(0, up, 0), to.m_82520_(0, up, 0)).m_82520_(0, -up, 0);
    }

    /** Single blocks are no obstacle to a dash or to the skates. */
    static void climbs(ServerPlayer player, State s) {
        ProgressServer.modifier(player, net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), STRIDE, "Supa Supa stride",
            s.dash != null || now(player) < s.spurtUntil ? 0.6 : 0.0);
    }

    // ------------------------------------------------------------------------------------------------------ X: Spiral Hollow

    /**
     * Drills of blades round both forearms, a charge that takes whoever it meets along on them, and a last thrust that throws them off (at once,
     * when the key is pressed again). Over the ground it runs level; from the air, or looked up from the ground, it is driven along the look.
     */
    static void spiralHollow(ServerPlayer player, State s) {
        if (!ready(player, SupaKit.SPIRAL)) {
            return;
        }
        cool(player, SupaKit.SPIRAL, 160);
        Vec3 from = player.m_20182_();
        Vec3 look = player.m_20154_();
        boolean held = !player.m_20096_() || look.f_82480_ > SPIRAL_RISE;
        LivingEntity target = PikaMoves.aimed(player, SPIRAL_LENGTH + 2.0, SLACK);
        Vec3 way = held ? new Vec3(look.f_82479_, Math.max(SPIRAL_DIVE, look.f_82480_), look.f_82481_).m_82541_()
            : target != null ? level(from, target.m_20182_(), flat(player)) : flat(player);
        Vec3 to = reach(player, from, from.m_82549_(way.m_82490_(SPIRAL_LENGTH)), held);
        boolean wall = to.m_82554_(from) < SPIRAL_LENGTH - 1.0;
        Set<LivingEntity> caught = new LinkedHashSet<>();
        Dash dash = new Dash(player, from, to, 0, held, (k, at, step) -> {
            Vec3 point = at.m_82549_(way.m_82490_(1.5)).m_82520_(0, 1.0, 0);
            ShipStrikes.sphere(player, point, 1.8, 3.0F);
            caught.addAll(PikaMoves.foes(player, point, 1.8));
            for (LivingEntity body : List.copyOf(caught)) {
                if (!body.m_6084_() || body.m_20182_().m_82554_(at) > 6.0) {
                    continue;
                }
                // kept on the drills' points: carried with the dash, not pushed out of it
                Vec3 there = at.m_82549_(way.m_82490_(1.9 + body.m_20205_() * 0.5));
                Vec3 pull = there.m_82546_(body.m_20182_()).m_82490_(0.5).m_82549_(step);
                StyleCombat.push(body, pull.m_82553_() > 2.4 ? pull.m_82541_().m_82490_(2.4) : pull);
                if (k % SPIRAL_BITE == 0) {
                    bite(player, body, 2.0F, way, k * 0.9);
                }
            }
        }, () -> {
            animate(player, "supa_drill_end");
            parts(player, s, DRILLS, 16);
            later(player, 2, () -> thrust(player, way, caught, wall));
        });
        parts(player, s, DRILLS, dash.ticks + 16);
        hold(player, "supa_drill", dash.ticks + 3);
        sound(player, from, SupaSounds.DRAW, 1.0F, 0.9F);
        later(player, SupaPace.DRILL_WIND, () -> sound(player, player.m_20182_(), SupaSounds.GREAT, 0.9F, 0.8F));
    }

    /** The last thrust: everyone on the drills thrown off their points; against a wall ({@code wall}) driven into it. */
    private static void thrust(ServerPlayer player, Vec3 way, Set<LivingEntity> caught, boolean wall) {
        Vec3 point = player.m_20182_().m_82549_(way.m_82490_(2.0)).m_82520_(0, 1.0, 0);
        caught.addAll(PikaMoves.foes(player, point, 2.4));
        for (LivingEntity body : List.copyOf(caught)) {
            if (body.m_6084_() && body.m_20182_().m_82554_(point) < 5.0) {
                cut(player, body, wall ? 8.0F : 6.0F, way.m_82490_(1.45).m_82520_(0, 0.42, 0), 0.3);
            }
        }
        ShipStrikes.sphere(player, point, 2.4, 6.0F);
        fx(player, THRUST, ++seeds, point, way, 0, 0, 1.15, 0);
        sound(player, point, SupaSounds.THRUST, 1.3F, 1.0F);
        ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), point, 2.8);
        Impact.quake((ServerLevel) player.m_9236_(), point, 14.0, 0.35F, 6);
    }

    // ------------------------------------------------------------------------------------------------------ C: Atomic Spurt

    /** Blades from the feet: skating for {@link #SPURT_TICKS} (the user's own client does the skating), cutting whoever is passed. */
    static void atomicSpurt(ServerPlayer player, State s) {
        if (!ready(player, SupaKit.SPURT)) {
            return;
        }
        cool(player, SupaKit.SPURT, 260);
        long now = now(player);
        s.spurtUntil = now + SPURT_TICKS;
        s.busyUntil = now + 4;
        s.strideNext = now + STRIDE_FIRST;
        s.cut.clear();
        s.spun = false;
        climbs(player, s);
        hold(player, "supa_skate", STRIDE_FIRST + 1);
        sound(player, player.m_20182_(), SupaSounds.DRAW, 0.9F, 1.2F);
        send(player, s);
    }

    /** Pressed again, once a skating: the skater whirls round on one blade and throws a wide low cut off the other. */
    static void skaterSpin(ServerPlayer player, State s) {
        if (s.spun) {
            return;
        }
        s.spun = true;
        s.busyUntil = now(player) + 10;
        s.strideNext = s.busyUntil + 1;
        animate(player, "supa_spin");
        parts(player, s, ARMS, 16);
        sound(player, player.m_20182_(), SupaSounds.GREAT, 1.0F, 1.2F);
        later(player, SPIN_AT, () -> {
            Vec3 middle = StyleCombat.middle(player);
            ShipStrikes.sphere(player, middle, SPIN_REACH, 5.0F);
            for (LivingEntity body : PikaMoves.foes(player, middle, SPIN_REACH)) {
                cut(player, body, 5.0F, level(player.m_20182_(), body.m_20182_(), flat(player)).m_82490_(0.7).m_82520_(0, 0.3, 0), 0.1);
            }
            Vec3 from = player.m_20182_().m_82520_(0, 0.75, 0).m_82549_(flat(player).m_82490_(0.9));
            shoot(player, from, aim(player, from, SPIN_RANGE), SPIN_SCALE, 9.0F, SPIN_RANGE, false, 0.12);
        });
    }

    static void skating(ServerPlayer player, State s, long now) {
        if (now >= s.strideNext && !busy(s, now) && s.spurtUntil - now > 6) {
            s.strideNext = now + STRIDES;
            hold(player, "supa_stride", (int) Math.min(STRIDES + 1, s.spurtUntil - now));
        }
        Vec3 middle = StyleCombat.middle(player);
        ShipStrikes.sphere(player, middle, SPURT_REACH, 5.0F);
        for (LivingEntity body : PikaMoves.foes(player, middle, SPURT_REACH)) {
            Long last = s.cut.get(body.m_19879_());
            if (last == null || now - last >= 10) {
                s.cut.put(body.m_19879_(), now);
                Vec3 v = player.m_20184_();
                Vec3 side = level(player.m_20182_(), body.m_20182_(), flat(player));
                cut(player, body, 5.0F, side.m_82490_(0.45).m_82549_(new Vec3(v.f_82479_, 0, v.f_82481_).m_82490_(0.5)).m_82520_(0, 0.25, 0), -0.25);
            }
        }
    }

    static void spurtEnds(ServerPlayer player, State s) {
        s.spurtUntil = -1;
        climbs(player, s);
        part(player, SKATES, 0, s);
    }

    // ------------------------------------------------------------------------------------------------------ V: Spider

    /** The whole body steel for {@link #SPIDER_TICKS}: blows glance off (SupaKit.blocks) and are stored, the user a little slower. */
    static void spider(ServerPlayer player, State s) {
        if (!ready(player, SupaKit.SPIDER)) {
            return;
        }
        cool(player, SupaKit.SPIDER, 360);
        long now = now(player);
        s.spiderUntil = now + SPIDER_TICKS;
        s.stored = 0;
        s.busyUntil = now + 8;
        s.strideNext = Math.max(s.strideNext, now + 14);
        animate(player, "supa_spider");
        player.m_7292_(new MobEffectInstance(MobEffects.f_19597_, SPIDER_TICKS, 0, false, false, true));
        sound(player, player.m_20182_(), SupaSounds.STEEL, 1.1F, 1.0F);
        send(player, s);
    }

    /** V again: the steel let go in a ring of blades, the stronger the more blows it has turned aside. */
    static void spiderBurst(ServerPlayer player, State s) {
        long now = now(player);
        int stored = s.stored;
        s.busyUntil = now + 12;
        s.strideNext = s.busyUntil + 3;
        animate(player, "supa_burst");
        parts(player, s, ARMS, 22);
        sound(player, player.m_20182_(), SupaSounds.DRAW, 1.1F, 0.8F);
        later(player, 4, () -> {
            s.spiderUntil = -1;
            s.stored = 0;
            player.m_21195_(MobEffects.f_19597_);
            part(player, STEEL, 0, s);
            Vec3 middle = StyleCombat.middle(player);
            double reach = 4.0 + 0.25 * stored;
            blades(player, middle, reach, 6.0F + stored, 12 + stored, grounded(player));
        });
    }

    /**
     * Blades thrown out all round ({@code count} seen), everyone within {@code reach} cut and thrown away from the middle; {@code ground}: what lies
     * under them breaks with it.
     */
    static void blades(ServerPlayer player, Vec3 middle, double reach, float damage, int count, boolean ground) {
        ShipStrikes.sphere(player, middle, reach, damage);
        for (LivingEntity body : PikaMoves.foes(player, middle, reach)) {
            cut(player, body, damage, level(middle, body.m_20182_(), flat(player)).m_82490_(1.0).m_82520_(0, 0.42, 0), 0.15);
        }
        fx(player, BURST, ++seeds, middle, Vec3.f_82478_, count, ground ? 1 : 0, reach + 0.8, 0);
        sound(player, middle, SupaSounds.BLAST, 1.4F, 1.0F);
        ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), middle, reach + 1.0);
        Impact.quake((ServerLevel) player.m_9236_(), middle, 16.0, 0.4F, 8);
    }

    /** Whether {@code source} names a blow struck with a blade in hand: a sword, an axe, one of the mod's katanas. */
    static boolean bladed(DamageSource source) {
        if (!(source.m_7639_() instanceof LivingEntity attacker) || source.m_7640_() != attacker) {
            return false;
        }
        Item held = attacker.m_21205_().m_41720_();
        return held instanceof SwordItem || held instanceof AxeItem || held instanceof com.hexhaki.piece.sword.KatanaItem;
    }

    /** SupaKit.blocks: Slashing Immunity and Spider (see there). */
    static boolean blocks(ServerPlayer player, DamageSource source) {
        if (FruitServer.hakiInfused(source)) {
            return false; // Armament Haki cuts steel
        }
        Entity attacker = source.m_7639_();
        State s = STATES.get(player.m_20148_());
        boolean spider = s != null && now(player) < s.spiderUntil;
        boolean blade = bladed(source);
        if (!blade && !(spider && attacker != null)) {
            return false;
        }
        Vec3 at = StyleCombat.middle(player);
        Vec3 way = level(at, attacker != null ? attacker.m_20182_() : at, flat(player));
        Vec3 hit = at.m_82549_(way.m_82490_(0.35));
        fx(player, GLANCE, ++seeds, hit, way, 0, 0, 0, 0);
        sounds(player, hit, SupaSounds.GLANCE, 0.9F, 1.0F, 1, 4);
        if (spider && s.stored < STORED_MOST) {
            s.stored++;
            part(player, STEEL, s.spiderUntil - now(player), s);
        }
        // Spider: a bare fist that strikes the steel is cut
        if (spider && attacker instanceof LivingEntity fist && source.m_7640_() == fist && fist.m_21205_().m_41619_() && fist != player
            && fist.m_20182_().m_82554_(player.m_20182_()) < 5.0) {
            long now = now(player);
            Long last = s.cut.get(fist.m_19879_());
            if (last == null || now - last >= 10) {
                s.cut.put(fist.m_19879_(), now);
                cut(player, fist, 3.0F, way.m_82490_(0.3), 0.6);
            }
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------------ B: Sparkling Daisy

    /**
     * A lunge straight through the one looked at; a breath with the back turned; then a flower of cuts opens on them. Pressed again before it has
     * opened, the blade goes back through them the other way, and the flower opens the wider for it.
     */
    static void sparklingDaisy(ServerPlayer player, State s) {
        if (!ready(player, SupaKit.DAISY)) {
            return;
        }
        cool(player, SupaKit.DAISY, 180);
        LivingEntity target = PikaMoves.aimed(player, DAISY_RANGE, 0.06);
        Vec3 from = player.m_20182_();
        Vec3 way = target != null ? level(from, target.m_20182_(), flat(player)) : flat(player);
        Vec3 end = target != null ? target.m_20182_().m_82549_(way.m_82490_(target.m_20205_() * 0.5 + DAISY_PAST)) : from.m_82549_(way.m_82490_(10.0));
        s.daisy = target;
        s.daisyAgain = false;
        s.daisyBack = false;
        s.daisyOpens = Long.MAX_VALUE;
        sound(player, from, SupaSounds.DRAW, 1.0F, 1.1F);
        lunge(player, s, target, from, end, way);
    }

    /** One pass of Sparkling Daisy from {@code from} to {@code end} through {@code target} (null: through nobody), {@link State#daisyBack} the second. */
    private static void lunge(ServerPlayer player, State s, LivingEntity target, Vec3 from, Vec3 end, Vec3 way) {
        boolean held = !player.m_20096_() || Math.abs(end.f_82480_ - from.f_82480_) > 1.1;
        Vec3 to = reach(player, from, end, held);
        Set<Integer> struck = new HashSet<>();
        Dash dash = new Dash(player, from, to, 1, held, (k, at, step) -> {
            Vec3 body = at.m_82520_(0, 1.0, 0);
            ShipStrikes.sphere(player, body, 1.7, 6.0F);
            for (LivingEntity other : PikaMoves.foes(player, body, 1.7)) {
                if (other != target && struck.add(other.m_19879_())) {
                    cut(player, other, 6.0F, level(at, other.m_20182_(), way).m_82490_(0.4).m_82549_(way.m_82490_(0.3)).m_82520_(0, 0.25, 0), 0.15);
                }
            }
        }, () -> {
        });
        double part = target == null ? 0.85 : Math.min(1.0, target.m_20182_().m_82554_(from) / Math.max(0.1, to.m_82554_(from)));
        int through = Math.max(SupaPace.DAISY_WIND + 1, SupaPace.when(part, SupaPace.DAISY_WIND, dash.ticks));
        parts(player, s, ARMS, through + 26);
        boolean back = s.daisyBack;
        if (back) {
            animate(player, "supa_daisy_back");
        } else {
            hold(player, "supa_daisy", through + 1);
        }
        s.busyUntil = now(player) + Math.max(dash.ticks, through) + 10;
        s.strideNext = s.busyUntil + 6;
        later(player, through - 1, () -> {
            if (!back) {
                animate(player, "supa_daisy_cut");
            }
            sound(player, player.m_20182_(), SupaSounds.PASS, 1.2F, back ? 1.1F : 1.0F);
        });
        if (target == null) {
            return;
        }
        later(player, through, () -> {
            if (!target.m_6084_() || target.m_20182_().m_82554_(player.m_20182_()) > 7.0) {
                if (s.daisyBack && target.m_6084_()) {
                    // missed on the way back: the first cut opens all the same
                    s.daisyBack = false;
                    s.daisyAgain = false;
                    s.daisyOpens = now(player) + 2;
                    bloom(player, target, way, 1.0, 2);
                } else {
                    s.daisy = null;
                }
                return;
            }
            bite(player, target, 4.0F, way, 0.12);
            StyleCombat.push(target, Vec3.f_82478_);
            target.m_7292_(new MobEffectInstance(MobEffects.f_19597_, DAISY_BREATH + 2, 4, false, false, false));
            s.daisyOpens = now(player) + DAISY_BREATH;
            bloom(player, target, way, s.daisyBack ? 1.35 : 1.0, DAISY_BREATH);
        });
    }

    /** The flower on {@code target}, {@code size} of its usual size, {@code wait} ticks before it opens (sent again, it waits anew). */
    private static void bloom(ServerPlayer player, LivingEntity target, Vec3 way, double size, int wait) {
        fx(player, BLOOM, target.m_19879_(), StyleCombat.middle(target), way, 0, 0, Math.max(0.9, target.m_20206_() * 0.62) * size, wait);
    }

    /** Each tick while somebody passed by Sparkling Daisy has not come apart yet: the way back when it is asked for, the flower when it is time. */
    private static void daisy(ServerPlayer player, State s, long now) {
        LivingEntity target = s.daisy;
        if (!target.m_6084_() || target.m_9236_() != player.m_9236_()) {
            s.daisy = null;
            return;
        }
        if (s.daisyOpens == Long.MAX_VALUE && s.dash == null && now > s.busyUntil + 4) {
            s.daisy = null; // the blade never got there
            return;
        }
        if (s.daisyAgain && !s.daisyBack && s.dash == null && s.daisyOpens != Long.MAX_VALUE) {
            Vec3 from = player.m_20182_();
            Vec3 way = level(from, target.m_20182_(), flat(player).m_82490_(-1.0));
            s.daisyBack = true;
            s.daisyOpens = Long.MAX_VALUE;
            bloom(player, target, way, 1.0, 30);
            target.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 20, 4, false, false, false));
            lunge(player, s, target, from, target.m_20182_().m_82549_(way.m_82490_(target.m_20205_() * 0.5 + DAISY_PAST)), way);
            return;
        }
        if (now < s.daisyOpens) {
            return;
        }
        s.daisy = null;
        Vec3 at = StyleCombat.middle(target);
        if (MaguMoves.hurt(player, target, s.daisyBack ? 15.0F : 11.0F)) {
            StyleCombat.push(target, level(target.m_20182_(), player.m_20182_(), flat(player)).m_82490_(0.35).m_82520_(0, 0.5, 0));
        }
        sound(player, at, SupaSounds.BLOOM, 1.4F, s.daisyBack ? 0.94F : 1.0F);
        ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), at, 3.0);
        Impact.quake((ServerLevel) player.m_9236_(), at, 14.0, 0.35F, 6);
    }

    // ------------------------------------------------------------------------------------------------------ N: Spar Break

    /**
     * The whole body whirled round, both arm blades out: it draws in and cuts everyone near, and ends in a ring of blades thrown out (at once, when
     * the key is pressed again).
     */
    static void sparBreak(ServerPlayer player, State s) {
        if (!ready(player, SupaKit.BREAK)) {
            return;
        }
        cool(player, SupaKit.BREAK, 220);
        long now = now(player);
        s.breakFrom = now;
        s.breakUntil = now + BREAK_TICKS;
        s.strideNext = s.breakUntil + 10;
        hold(player, "supa_break", BREAK_TICKS + 11);
        parts(player, s, ARMS, BREAK_TICKS + 14);
        sound(player, player.m_20182_(), SupaSounds.DRAW, 1.0F, 0.9F);
    }

    static void breakTick(ServerPlayer player, State s, long now) {
        long age = now - s.breakFrom;
        Vec3 middle = StyleCombat.middle(player);
        if (now >= s.breakUntil) {
            s.breakUntil = -1;
            s.busyUntil = now + 6;
            blades(player, middle, BREAK_REACH + 0.8, 6.0F, 14, grounded(player));
            return;
        }
        if (age < BREAK_FROM || age % 2 != 0) {
            return;
        }
        boolean cuts = (age - BREAK_FROM) % BREAK_EVERY == 0;
        if (cuts) {
            ShipStrikes.sphere(player, middle, BREAK_REACH, 3.0F);
        }
        for (LivingEntity body : PikaMoves.foes(player, middle, BREAK_REACH + 1.6)) {
            Vec3 out = level(player.m_20182_(), body.m_20182_(), flat(player));
            double far = body.m_20182_().m_82554_(player.m_20182_());
            // drawn in to where the blades pass, and round with them
            Vec3 round = new Vec3(out.f_82481_, 0, -out.f_82479_);
            StyleCombat.push(body, out.m_82490_(Math.max(-0.4, Math.min(0.2, (2.3 - far) * 0.3))).m_82549_(round.m_82490_(0.28)).m_82520_(0, 0.06, 0));
            if (cuts && far < BREAK_REACH + body.m_20205_()) {
                bite(player, body, 3.0F, round, 0.1 * (age % 3 - 1));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the ticks

    /** Each tick of a player with the kit: a press kept, a held RMB turning into a charge, the skating, the whirl, steel ending. */
    static void tick(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = now(player);
        if (s.useSince >= 0 && !s.charging && now - s.useSince >= TAP) {
            s.charging = true;
            animate(player, "supa_draw");
            parts(player, s, ARMS, CHARGE_FULL + 120);
            sound(player, chest(player), SupaSounds.DRAW, 0.9F, 1.1F);
        }
        if (s.useSince >= 0 && s.charging && now - s.useSince >= TAP + CHARGE_FULL + 100) {
            useUp(player); // held far past full: let go of itself
        }
        if (s.clawKept && now >= s.clawNext && now >= s.busyUntil) {
            claw(player);
        }
        if (s.kept != -1 && !busy(s, now)) {
            int key = s.kept;
            s.kept = -1;
            if (now - s.keptAt <= EARLY + 2) {
                if (key == USE) {
                    use(player);
                } else {
                    press(player, key);
                }
            }
        }
        if (s.daisy != null) {
            daisy(player, s, now);
        }
        if (s.breakUntil >= 0) {
            breakTick(player, s, now);
        }
        if (now < s.spurtUntil) {
            skating(player, s, now);
        } else if (s.spurtUntil >= 0) {
            spurtEnds(player, s);
        }
        if (s.spiderUntil >= 0 && now >= s.spiderUntil) {
            s.spiderUntil = -1;
            s.stored = 0;
            part(player, STEEL, 0, s);
        }
    }

    static void forget(ServerPlayer player) {
        State s = STATES.remove(player.m_20148_());
        if (s != null) {
            fx(player, PARTS, 0, player.m_20182_(), Vec3.f_82478_, ARMS | CLAWS | DRILLS | SKATES | STEEL, 0, 0, 0);
            fx(player, CLIP, -1, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
            s.spurtUntil = -1;
            s.dash = null;
            climbs(player, s);
        }
    }

    static void clear() {
        STATES.clear();
        LIVE.clear();
        HEARD.clear();
        BOLTS.clear();
    }

    /** The world's tick: the cuts in flight and everything timed. */
    @SubscribeEvent
    public static void supaTick(TickEvent.LevelTickEvent event) {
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
                com.hexhaki.piece.Guard.failed(failure, "SupaMoves.supaTick");
                done = true;
            }
            if (done) {
                LIVE.remove(live);
            }
        }
    }
}
