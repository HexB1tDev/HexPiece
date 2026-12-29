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
import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.ito.ItoAwaken;
import com.hexhaki.piece.ito.ItoSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Ito Ito no Mi's moves (server/ItoKit names the keys). What everyone sees is one small {@link S2CUoFx} (kinds {@link #SLASH} to
 * {@link #SKY_STRING}, 240 to 254: the kind is one byte) and every client draws the strings from it (client/ito/ItoFx, ito/Silk,
 * ito/ItoArt); with Armament on (bz 1) every string is coated violet black. The animations are tools/ito_anims.py's. With the Conqueror's
 * Haki and Ryou on, every string that strikes throws the Conqueror's lightning and every blast throws it out of itself.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ItoMoves {
    // ---- what the clients draw (S2CUoFx kinds 240 to 255 are the Ito fruit's; bz 1: Armament on, the strings coated)
    /** The attack button's lash: id which way, user, x, y, z the chest, a the facing, size its reach. */
    public static final int SLASH = 240;
    /** A string bullet flying: id its seed, x, y, z from, a its step a tick, ticks its flight. */
    public static final int BULLET = 241;
    /**
     * Strings striking: id its seed, x, y, z where, a the way, bx what (HIT_*), size how big; by 1: the bullet of that id is spent.
     * {@link #HIT_BOUND}: id the body wrapped in the web, ticks how long.
     */
    public static final int HIT = 242;
    /**
     * Goshikito: id its seed, user, x, y, z where the strings are raked from (the chest), a the way (unit, the whole look), size their
     * length: five strings stand up out of the raised hand, then are raked down through the air on {@link #GOSHIKI_RAKE}.
     */
    public static final int GOSHIKI = 243;
    /**
     * Overheat: id its seed, user; bx {@link #HEAT_CHARGE} (the rope winding in front of the fist; ticks the longest hold),
     * {@link #HEAT_FIRE} (x, y, z where it leaves the fist, a its step a tick, by the charge 0 to 1, size how far it flies before it
     * explodes, ticks its flight) or {@link #HEAT_DROP} (the charge let go of with nothing fired).
     */
    public static final int OVERHEAT = 244;
    public static final int HEAT_CHARGE = 0;
    public static final int HEAT_FIRE = 1;
    public static final int HEAT_DROP = 2;
    /** Parasite: id the one held, user, ticks how long (0: let go); bx 1: flung away, the threads parting. */
    public static final int PARASITE = 245;
    /**
     * Spider's Web: user, x, y, z its middle, a its facing (out, away from its user), size its radius, ticks how long (0: down); bx 1:
     * thrown from there, a its step a tick, ticks its flight.
     */
    public static final int WEB = 246;
    /**
     * Strings bursting out in every direction: id its seed, x, y, z where, a the way it came (or zero), bx what (SCATTER_*), size how far
     * they fly: a knight's or the shut cage's burst, Overheat's explosion; {@link #SCATTER_WOVEN}: a Black Knight being woven (id its body).
     */
    public static final int SCATTER = 247;
    public static final int SCATTER_WHITE = 0;
    public static final int SCATTER_HEAT = 1;
    public static final int SCATTER_WOVEN = 2;
    /** The sixteen lances letting go together: a black star of spikes. */
    public static final int SCATTER_STAR = 3;
    /**
     * The Birdcage: user; bx {@link #CAGE_CHARGING} (the stream of strings poured up out of the hand, growing the cage; ticks
     * the longest hold), {@link #CAGE_STANDING} (x, y, z its middle on the ground, size its radius, ticks how long it stands) or
     * {@link #CAGE_CLOSING} (as standing, ticks how long it takes to shut); ticks 0: down.
     */
    public static final int CAGE = 248;
    public static final int CAGE_STANDING = 0;
    public static final int CAGE_CLOSING = 1;
    public static final int CAGE_CHARGING = 2;
    /**
     * The Awakening without Haki (ito/ItoAwaken), its breaker of string: id its seed, user, x, y, z its user's feet, a from there to where it
     * comes down, size what it strikes.
     */
    public static final int BREAKER = 249;
    /** The Awakening with Haki, its sixteen lances: id its seed, user, ticks {@link ItoAwaken#BREAKS} (0: called off, they come apart). */
    public static final int SIXTEEN = 250;
    /**
     * Sky Road: user; bx 1 on (ticks how long at the most, x, y, z the feet), 0 off. The runner's own client moves it (client/ito/SkyRoad),
     * every client draws its strings and poses it.
     */
    public static final int SKY = 251;
    /** Self-Surgery: user, ticks how long the stitching shows. */
    public static final int STITCH = 252;
    /** One of the sixteen thrown: id which, user, x, y, z where its point ends, bx the body it stands in (its id; -1 none), ticks its flight. */
    public static final int LANCE = 253;
    /**
     * Sky Road's string or step (the runner's own client throws it: network/C2SItoSky): user; id ROPE_SWING or ROPE_HANG (x, y, z the
     * anchor, by the string's length), SKY_FLY (no string held: bx the trick, SKY_LET_GO, SKY_LEAP, SKY_DROP) or SKY_STEP (x, y, z the
     * step, by the way it faces, bx the foot). Its own client already has it.
     */
    public static final int SKY_STRING = 254;
    public static final int ROPE_SWING = 1;
    public static final int ROPE_HANG = 2;
    public static final int SKY_FLY = 3;
    public static final int SKY_STEP = 4;
    public static final int SKY_LET_GO = 0;
    public static final int SKY_LEAP = 1;
    public static final int SKY_DROP = 2;
    public static final int SKY_BACKFLIP = 3;
    /** How far from the runner a string's anchor or a step may be; at most this many a runner a tick (anything past it is dropped). */
    static final double SKY_REACH = 48.0;
    static final int SKY_PER_TICK = 2;

    /** What a HIT is. */
    public static final int HIT_STRING = 0;
    public static final int HIT_CAGE = 1;
    public static final int HIT_WEB = 2;
    /** Goshikito's five cuts across a body; somebody wrapped in the thrown web. */
    public static final int HIT_FIVE = 3;
    public static final int HIT_BOUND = 4;

    // ---- numbers
    /** The N and M keys' ability numbers (client/FruitKeyN), the air step's. */
    static final int N_SLOT = 40;
    static final int M_SLOT = 41;
    static final int SKY_SLOT = 42;
    /** String Slash: one lash every so many ticks, its reach, half its arc (degrees), its damage. */
    static final int SLASH_EVERY = 8;
    public static final double SLASH_REACH = 4.5;
    static final double SLASH_ARC = 70.0;
    /** Tamaito: held longer than this (ticks) a burst, one every so many ticks, at most so many; speed, range, damage. */
    static final int TAP = 5;
    static final int BURST_EVERY = 4;
    public static final int BURST_MOST = 6;
    public static final double BULLET_SPEED = 2.4;
    static final double BULLET_RANGE = 40.0;
    static final double BULLET_REACH = 0.6;
    /**
     * Goshikito: how long the five strings are, the tick of ito_goshiki they come down on, how wide they rake each side (at the hand, at
     * their ends), how far over the way they still catch somebody (they come down from above) and how far under it; the damage.
     */
    public static final double GOSHIKI_LENGTH = 22.0;
    public static final int GOSHIKI_RAKE = 5;
    static final double GOSHIKI_NEAR = 1.0;
    static final double GOSHIKI_WIDTH = 3.0;
    static final double GOSHIKI_OVER = 3.0;
    static final double GOSHIKI_UNDER = 1.5;
    static final float GOSHIKI_DAMAGE = 12.0F;
    /**
     * Overheat: full in {@link #HEAT_FULL} ticks, let go by itself at {@link #HEAT_MOST}; the whip's speed, its reach at no charge and at
     * full, the blast where it lands (it never comes back).
     */
    public static final int HEAT_FULL = 30;
    /** How hard the release kicks the user back at a full charge (blocks a tick). */
    static final double HEAT_KICK = 0.45;
    public static final int HEAT_MOST = 96;
    public static final double HEAT_SPEED = 5.0;
    public static final double HEAT_REACH_LEAST = 18.0;
    public static final double HEAT_REACH_MOST = 40.0;
    /**
     * Parasite: how far it reaches, how long it holds; flung away: how fast (blocks a tick), how long it may still crash into somebody,
     * what the throw and the crash do.
     */
    static final double PARASITE_RANGE = 24.0;
    public static final int PARASITE_TICKS = 100;
    static final double FLING_SPEED = 1.9;
    static final int FLING_TICKS = 16;
    static final float FLING_DAMAGE = 5.0F;
    static final float CRASH_DAMAGE = 7.0F;
    /**
     * Spider's Web: how far ahead, its radius, how long; thrown: its speed, its flight (ticks), how many it wraps, how long they hang in it
     * (ticks), what it does to them.
     */
    static final double WEB_AHEAD = 2.2;
    public static final double WEB_RADIUS = 2.4;
    public static final int WEB_TICKS = 120;
    static final double WEB_SPEED = 1.35;
    static final int WEB_FLIGHT = 18;
    static final int WEB_MOST = 4;
    static final int WEB_BIND = 40;
    static final float WEB_DAMAGE = 5.0F;
    /**
     * Black Knight, a real body (ito/StringKnight): how long it lasts, its reach, a cut every so many ticks, how far it looks for foes, how
     * far it strays from its weaver before it walks back, the burst's reach and damage, the rest after it bursts.
     */
    public static final int KNIGHT_TICKS = 600;
    static final double KNIGHT_REACH = 2.2;
    static final int KNIGHT_EVERY = 14;
    static final double KNIGHT_SEEK = 16.0;
    static final double KNIGHT_STRAY = 6.0;
    public static final double KNIGHT_BURST = 4.5;
    static final float KNIGHT_BURST_DAMAGE = 8.0F;
    static final int KNIGHT_REST = 200;
    /**
     * The Birdcage: the smallest and largest radius, the hold that reaches the largest, the longest hold, how long it stands, how long it
     * takes to shut (very slowly: half a minute), how small it shuts, the shut cage's blow (at its middle; half of it at the edge of its
     * burst) and how far that reaches, how small it is when its strings begin to draw blood, and how often at most.
     */
    public static final double CAGE_LEAST = 8.0;
    public static final double CAGE_RADIUS = 40.0;
    public static final int CAGE_FULL = 80;
    public static final int CAGE_HOLD_MOST = 96;
    public static final int CAGE_TICKS = 900;
    public static final int CAGE_CLOSE = 600;
    public static final double CAGE_SHUT = 1.2;
    public static final float CAGE_DAMAGE = 40.0F;
    public static final double CAGE_BURST = 7.0;
    public static final double CAGE_TIGHT = 9.0;
    static final int CAGE_BLEED_EVERY = 60;
    /**
     * Sky Road has no time limit: it lasts until the ground (SKY_MOST only keeps the clients' count of it far away); the rest after it, and
     * how long on the ground ends it.
     */
    public static final int SKY_MOST = Integer.MAX_VALUE / 4;
    static final int SKY_REST = 30;
    static final int SKY_GROUNDED = 3;
    /** Self-Surgery: below this share of the health, once in so many ticks, healing so long. */
    static final double SURGERY_BELOW = 1.0 / 3.0;
    static final int SURGERY_EVERY = 1200;
    static final int SURGERY_TICKS = 120;


    static final class State {
        long busyUntil;
        long useSince = -1;
        int sent;
        long nextBullet;
        long slashNext;
        int slashes;
        LivingEntity held;
        long heldUntil;
        double heldDistance;
        long webUntil = -1;
        Vec3 webAt;
        Vec3 webFacing;
        final List<Projectile> caught = new ArrayList<>();
        long heatSince = -1;
        int heatSeed;
        /** Where the user was a tick ago and how they have been going since: their own steps, which no motion on the server shows. */
        Vec3 stood;
        Vec3 going = Vec3.f_82478_;
        com.hexhaki.piece.ito.StringKnight knight;
        /** The sixteen lances wound or thrown now (the Awakening with Haki), or null. */
        Sixteen sixteen;
        long cageSince = -1;
        long cageUntil = -1;
        long cageFrom;
        Vec3 cageAt;
        double cageR;
        long closeFrom = -1;
        final Map<Integer, Long> cut = new HashMap<>();
        long skyUntil = -1;
        long skyNext;
        int skyGrounded;
        boolean skyMayfly;
        boolean skyFall;
        long skyHeardAt;
        int skyHeard;
        long surgeryNext;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    private static final List<UoMoves.Live> LIVE = WorldMemory.of(new ArrayList<>());
    private static final Map<String, long[]> HEARD = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> BOLTS = WorldMemory.of(new HashMap<>());
    static final int BOLT_GAP = 4;
    private static int seeds;

    private ItoMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** Armament on: the strings coated black-purple (and cutting deeper). */
    static boolean coated(ServerPlayer player) {
        try {
            return com.hexhaki.data.HakiData.flag(player, "armamentOn");
        } catch (RuntimeException e) {
            com.hexhaki.piece.Guard.failed(e, "ItoMoves.coated");
            return false;
        }
    }

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, double bx, double by, double size, int ticks) {
        fxAs(player, player.m_19879_(), kind, id, at, a, bx, by, size, ticks);
    }

    /** As {@link #fx}, its user another body (the Black Knight's own lashes). */
    static void fxAs(ServerPlayer player, int user, int kind, int id, Vec3 at, Vec3 a, double bx, double by, double size, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(kind, id, user, at.f_82479_, at.f_82480_, at.f_82481_, (float) a.f_82479_,
            (float) a.f_82480_, (float) a.f_82481_, (float) bx, (float) by, coated(player) ? 1 : 0, (float) size, ticks));
    }

    /** Something of a move's that goes on by itself, ticked until it says it is over. */
    static void live(UoMoves.Live live) {
        LIVE.add(live);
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

    /** The Conqueror's lightning where a string strikes (POINT ONE; visual only), at most once every {@link #BOLT_GAP} ticks a user. */
    static void lightning(ServerPlayer player, Vec3 at) {
        long now = now(player);
        Long next = BOLTS.get(player.m_20148_());
        if (next != null && now < next && now >= next - BOLT_GAP) {
            return;
        }
        if (ConquerorAura.mixed(player, at, 2.0, 5, -1.0)) {
            BOLTS.put(player.m_20148_(), now + BOLT_GAP);
        }
    }

    static boolean ready(ServerPlayer player, FruitMove move) {
        return MoveRests.ready(player, move);
    }

    static void cool(ServerPlayer player, FruitMove move, int ticks) {
        MoveRests.start(player, move, ticks);
        FruitServer.sync(player);
    }

    static void animate(ServerPlayer player, String name) {
        HakiServerController.animate(player, name, 1);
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
        return s.useSince >= 0 || s.heatSince >= 0 || s.cageSince >= 0 || now < s.busyUntil;
    }

    /** The user's foes near {@code at}, never their own Black Knight. */
    static List<LivingEntity> foes(ServerPlayer player, Vec3 at, double radius) {
        List<LivingEntity> out = PikaMoves.foes(player, at, radius);
        out.removeIf(body -> body instanceof com.hexhaki.piece.ito.StringKnight knight && knight.weaver() == player);
        return out;
    }

    static Vec3 flat(ServerPlayer player) {
        return MaguMoves.flat(player);
    }

    static Vec3 chest(Entity player) {
        return player.m_146892_().m_82520_(0.0, -0.4, 0.0);
    }

    /** Strings cut {@code body}: damage (more with Armament), a push, the Conqueror's lightning at the strike. */
    static void cut(ServerPlayer player, LivingEntity body, float damage, Vec3 push) {
        cut(player, body, damage, push, HIT_STRING, true);
    }

    /** As {@link #cut}: {@code what} is drawn on it (HIT_*), {@code heard} false where the blow has a sound of its own already. */
    static void cut(ServerPlayer player, LivingEntity body, float damage, Vec3 push, int what, boolean heard) {
        Vec3 at = StyleCombat.middle(body);
        if (MaguMoves.hurt(player, body, damage)) {
            StyleCombat.push(body, body.m_20184_().m_82490_(0.3).m_82549_(push));
        }
        Vec3 way = push.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : push.m_82541_();
        fx(player, HIT, ++seeds, at, way, what, 0, Math.min(1.5, 0.5 + damage / 10.0), 0);
        if (heard) {
            sounds(player, at, ItoSounds.SLICE, 0.9F, 0.95F + (seeds % 5) * 0.04F, 2, 3);
        }
        lightning(player, at);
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

    /** The point looked at: the first block along the look within {@code range}, or the end of it. */
    static Vec3 looked(ServerPlayer player, double range) {
        Vec3 eye = player.m_146892_();
        Vec3 to = eye.m_82549_(player.m_20154_().m_82490_(range));
        BlockHitResult block = Hulls.clip(player.m_9236_(), eye, to, player);
        return block.m_6662_() == HitResult.Type.BLOCK ? block.m_82450_() : to;
    }

    /** The solid ground under {@code at} (from {@code up} over it to {@code down} under it); null where there is none, or its land is not there. */
    static Vec3 ground(ServerLevel level, Vec3 at, double up, double down) {
        if (!Loaded.chunk(level, (int) Math.floor(at.f_82479_) >> 4, (int) Math.floor(at.f_82481_) >> 4)) {
            return null;
        }
        Vec3 from = at.m_82520_(0.0, up, 0.0);
        BlockHitResult block = level.m_45547_(new ClipContext(from, at.m_82520_(0.0, -down, 0.0), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, null));
        return block.m_6662_() == HitResult.Type.BLOCK ? block.m_82450_() : null;
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    static void press(ServerPlayer player, int slot) {
        State s = state(player);
        long now = now(player);
        if (slot == SKY_SLOT) {
            sky(player, s);
            return;
        }
        if (slot == ItoKit.PARASITE.slot() && s.held != null) {
            fling(player, s); // the second press: flung away
            return;
        }
        if (slot == N_SLOT && s.cageUntil >= 0) {
            cageClose(player, s); // the second press: the cage closes
            return;
        }
        if (slot == ItoKit.KNIGHT.slot() && s.knight != null && s.knight.m_6084_()) {
            knightBurst(player, s.knight); // the second press: the knight bursts into strings
            return;
        }
        if (slot == ItoKit.WEB.slot() && s.webUntil >= 0) {
            if (!busy(s, now)) {
                webThrow(player, s); // the second press: the web thrown
            }
            return;
        }
        if (busy(s, now) || player.m_20159_()) {
            return;
        }
        if (slot == N_SLOT) {
            cageCharge(player, s);
        } else if (slot == M_SLOT) {
            awaken(player, s);
        } else if (slot == ItoKit.GOSHIKI.slot()) {
            goshikito(player, s);
        } else if (slot == ItoKit.OVERHEAT.slot()) {
            heatCharge(player, s);
        } else if (slot == ItoKit.PARASITE.slot()) {
            parasite(player, s);
        } else if (slot == ItoKit.WEB.slot()) {
            web(player, s);
        } else if (slot == ItoKit.KNIGHT.slot()) {
            blackKnight(player, s);
        }
    }

    /** A held key let go (Overheat on X, the Birdcage on N). */
    static void pressUp(ServerPlayer player, int slot) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        if (slot == ItoKit.OVERHEAT.slot() && s.heatSince >= 0) {
            heatFire(player, s);
        } else if (slot == N_SLOT && s.cageSince >= 0) {
            cageCast(player, s);
        }
    }

    // ------------------------------------------------------------------------------------------------------ LMB: String Slash

    /** The attack button: strings lashing out of the fingers every {@link #SLASH_EVERY} ticks, one way then the other. */
    static void slash(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (busy(s, now) || now < s.slashNext || player.m_20159_()) {
            return;
        }
        s.slashNext = now + SLASH_EVERY;
        s.slashes++;
        int which = s.slashes % 2;
        // the String fruit's own whip of the hand (tools/ito_anims.py): forehand (the strings swept right to left), then backhand
        animate(player, which == 0 ? "ito_slash_1" : "ito_slash_2");
        sound(player, chest(player), ItoSounds.SWISH, 0.8F, 1.1F + which * 0.1F);
        boolean[] cut = ClashBoard.swing(player, now, now + 2, SLASH_REACH, 4.5, com.hexhaki.piece.clash.ClashRules.Kind.BLADE);
        later(player, 2, () -> {
            if (ClashBoard.lands(player, cut)) {
                return; // met by a blow coming back: the clash played instead
            }
            Vec3 f = flat(player);
            fx(player, SLASH, which, chest(player), f, which, 0, SLASH_REACH, 0);
            ShipStrikes.cone(player, chest(player), f, SLASH_REACH, SLASH_ARC, 4.5F);
            for (LivingEntity body : ahead(player, SLASH_REACH, SLASH_ARC)) {
                if (body instanceof com.hexhaki.piece.ito.StringKnight knight && knight.weaver() == player) {
                    continue;
                }
                Vec3 side = new Vec3(-f.f_82481_, 0, f.f_82479_).m_82490_(which == 0 ? 0.15 : -0.15);
                cut(player, body, 4.5F, f.m_82490_(0.25).m_82549_(side).m_82520_(0, 0.1, 0));
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ RMB: Tamaito

    static void use(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (busy(s, now) || player.m_20159_() || !ready(player, ItoKit.BULLET)) {
            return;
        }
        s.useSince = now;
        s.sent = 0;
        s.nextBullet = now + TAP;
        animate(player, "ito_shot");
        shoot(player, s);
    }

    static void useUp(ServerPlayer player) {
        State s = state(player);
        if (s.useSince < 0) {
            return;
        }
        boolean burst = s.sent > 1;
        cool(player, ItoKit.BULLET, burst ? 30 + 5 * s.sent : 18);
        s.useSince = -1;
        s.busyUntil = now(player) + 5;
    }

    /** One string bullet off the fingertip, along the look. */
    static void shoot(ServerPlayer player, State s) {
        s.sent++;
        Vec3 look = player.m_20154_();
        Vec3 from = chest(player).m_82549_(look.m_82490_(0.8));
        Vec3 step = look.m_82490_(BULLET_SPEED);
        int flight = (int) Math.ceil(BULLET_RANGE / BULLET_SPEED);
        int seed = ++seeds;
        fx(player, BULLET, seed, from, step, 0, 0, 1.0, flight);
        sounds(player, from, ItoSounds.SHOT, 0.9F, 0.95F + (seed % 4) * 0.05F, 2, 3);
        LIVE.add(new Bullet(player, (ServerLevel) player.m_9236_(), from, step, flight, seed));
    }

    /** A string bullet: through every body in its way (each struck once), stopped by a wall. */
    static final class Bullet implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        Vec3 at;
        final Vec3 step;
        int left;
        final int seed;
        final Set<Integer> struck = new HashSet<>();
        /** Its flight in the clashes (THE WILL OF BATTLE): a string bullet meets other projectiles and coated blows where they touch. */
        final ClashFlights.Flight clash;
        float power = 1.0F;

        Bullet(ServerPlayer user, ServerLevel level, Vec3 at, Vec3 step, int left, int seed) {
            this.user = user;
            this.level = level;
            this.at = at;
            this.step = step;
            this.left = left;
            this.seed = seed;
            this.clash = ClashFlights.shot(user, false, com.hexhaki.piece.clash.Attack.Weight.QUICK, com.hexhaki.piece.clash.ClashRules.Kind.BLADE,
                com.hexhaki.piece.clash.Attack.Look.STRING, BULLET_RANGE, BULLET_REACH + 0.1, 0.0, 4.0, false, at, step, 0.0);
        }

        @Override
        public ServerLevel level() {
            return level;
        }

        @Override
        public boolean tick(long now) {
            if (left-- <= 0 || !user.m_6084_()) {
                ClashFlights.close(clash);
                return true;
            }
            Vec3 to = at.m_82549_(step);
            ClashFlights.Met met = ClashFlights.sweep(clash, at, to);
            if (met != null && met.stopped()) {
                // met and spent in the clash: it snaps where they met, harming no one
                fx(user, HIT, seed, met.at(), step.m_82541_().m_82490_(-1.0), HIT_STRING, 1, 0.6, 0);
                ConquerorAura.exploded(user, level, met.at(), 1.0);
                ClashFlights.close(clash);
                return true;
            }
            if (met != null) {
                power = (float) met.left();
            }
            BlockHitResult block = Hulls.clip(level, at, to, user);
            Vec3 end = block.m_6662_() == HitResult.Type.BLOCK ? block.m_82450_() : to;
            Vec3 hull = ShipStrikes.hull(user, at, end, BULLET_REACH);
            if (hull != null) {
                end = hull;
                ShipStrikes.sphere(user, hull, BULLET_REACH, 4.0F);
            }
            for (LivingEntity body : PikaMoves.crossed(user, at, end, BULLET_REACH)) {
                if (struck.add(body.m_19879_())) {
                    cut(user, body, 4.0F * power, step.m_82541_().m_82490_(0.35).m_82520_(0, 0.05, 0));
                }
            }
            if (end != to) {
                fx(user, HIT, seed, end, step.m_82541_().m_82490_(-1.0), HIT_STRING, 1, 0.6, 0);
                ClashFlights.close(clash);
                return true;
            }
            at = to;
            return false;
        }
    }

    // ------------------------------------------------------------------------------------------------------ Z: Goshikito

    /**
     * Goshikito: the hand raised high, five strings of five colours standing up out of its fingers (ito_goshiki), then raked down through the
     * air along the look, or along the way to whoever is aimed at: everyone within {@link #GOSHIKI_LENGTH} the strings come down on is cut
     * on {@link #GOSHIKI_RAKE}, on the ground or in the air, wherever its user stands or flies; no string goes through a wall.
     */
    static void goshikito(ServerPlayer player, State s) {
        if (!ready(player, ItoKit.GOSHIKI)) {
            return;
        }
        Vec3 from = chest(player);
        Vec3 way = player.m_20154_();
        LivingEntity aimed = PikaMoves.aimed(player, GOSHIKI_LENGTH + 2.0, 0.15);
        if (aimed != null && !(aimed instanceof com.hexhaki.piece.ito.StringKnight)) {
            Vec3 d = StyleCombat.middle(aimed).m_82546_(from);
            if (d.m_82553_() > 1.0) {
                way = d.m_82541_();
            }
        }
        cool(player, ItoKit.GOSHIKI, 160);
        s.busyUntil = now(player) + 12;
        animate(player, "ito_goshiki");
        fx(player, GOSHIKI, ++seeds, from, way, 0, 0, GOSHIKI_LENGTH, 0);
        sound(player, from, ItoSounds.RAKE, 1.6F, 1.0F); // (its crack falls on the tick the strings do)
        Vec3 along = way;
        later(player, GOSHIKI_RAKE, () -> rake(player, along));
    }

    /**
     * Whether Goshikito's strings come down on a body: {@code along} the way, {@code across} it and {@code over} it (blocks, from the chest
     * they are raked from), {@code half} the body's half width, {@code tall} its half height. They fan out toward their ends and come down
     * from above, so they catch somebody further over the way than under it.
     */
    static boolean raked(double along, double across, double over, double half, double tall) {
        double width = GOSHIKI_NEAR + (GOSHIKI_WIDTH - GOSHIKI_NEAR) * Math.max(0.0, Math.min(1.0, along / GOSHIKI_LENGTH));
        return along >= 0.3 - half && along <= GOSHIKI_LENGTH + half && Math.abs(across) <= width + half && over <= GOSHIKI_OVER + tall
            && over >= -GOSHIKI_UNDER - tall;
    }

    /** The five strings landing: everyone they come down on cut, the Conqueror's lightning out of the strike. */
    static void rake(ServerPlayer player, Vec3 way) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 from = chest(player);
        double flat = Math.hypot(way.f_82479_, way.f_82481_);
        Vec3 right = flat < 1.0E-5 ? new Vec3(1, 0, 0) : new Vec3(-way.f_82481_ / flat, 0, way.f_82479_ / flat);
        Vec3 up = right.m_82537_(way);
        Vec3 end = from.m_82549_(way.m_82490_(GOSHIKI_LENGTH));
        BlockHitResult wall = Hulls.clip(level, from, end, player);
        if (wall.m_6662_() == HitResult.Type.BLOCK) {
            end = wall.m_82450_();
        }
        ShipStrikes.line(player, from, end, GOSHIKI_WIDTH, GOSHIKI_DAMAGE);
        for (LivingEntity body : foes(player, from.m_82549_(way.m_82490_(GOSHIKI_LENGTH * 0.5)), GOSHIKI_LENGTH * 0.5 + GOSHIKI_WIDTH + 1.0)) {
            Vec3 middle = StyleCombat.middle(body);
            Vec3 d = middle.m_82546_(from);
            if (raked(d.m_82526_(way), d.m_82526_(right), d.m_82526_(up), body.m_20205_() * 0.5, body.m_20206_() * 0.5)
                && Hulls.clip(level, from, middle, player).m_6662_() != HitResult.Type.BLOCK) {
                cut(player, body, GOSHIKI_DAMAGE, way.m_82490_(0.35).m_82520_(0.0, -0.2, 0.0), HIT_FIVE, false);
            }
        }
        Vec3 middle = from.m_82549_(end.m_82546_(from).m_82490_(0.5));
        ConquerorAura.exploded(player, level, middle, 4.0);
        Impact.quake(level, middle, 20.0, 0.3F, 6);
    }

    // ------------------------------------------------------------------------------------------------------ X: Overheat

    /** Overheat held: one arm pointed ahead (ito_heat_charge) while the red-hot string winds itself in front of the fist. */
    static void heatCharge(ServerPlayer player, State s) {
        if (!ready(player, ItoKit.OVERHEAT)) {
            return;
        }
        s.heatSince = now(player);
        s.heatSeed = ++seeds;
        animate(player, "ito_heat_charge");
        fx(player, OVERHEAT, s.heatSeed, chest(player), player.m_20154_(), HEAT_CHARGE, 0, 0, HEAT_MOST);
        // (its sound is played on each client while the string winds, and faded out when it is let go: client/ito/ItoFx)
    }

    /** How full Overheat's charge is after {@code held} ticks (a tap still fires a short one). */
    public static double heatCharge(double held) {
        return Math.max(0.15, Math.min(1.0, held / HEAT_FULL));
    }

    /**
     * Overheat let go: the whip fired along the look from the fist, {@link #HEAT_SPEED} a tick, never drawn back: it explodes where it
     * lands (the first body or block in its way, or the end of its reach), the blast burning and throwing; the Conqueror's lightning out of
     * the blast (UoMoves.explode).
     */
    static void heatFire(ServerPlayer player, State s) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        long now = now(player);
        double c = heatCharge(now - s.heatSince);
        int seed = s.heatSeed;
        s.heatSince = -1;
        cool(player, ItoKit.OVERHEAT, (int) (80 + 60 * c));
        s.busyUntil = now + 8;
        animate(player, "ito_heat_fire");
        Vec3 look = player.m_20154_();
        Vec3 from = chest(player).m_82549_(look.m_82490_(0.8));
        double reach = HEAT_REACH_LEAST + (HEAT_REACH_MOST - HEAT_REACH_LEAST) * c;
        Vec3 to = from.m_82549_(look.m_82490_(reach));
        BlockHitResult block = Hulls.clip(level, from, to, player);
        Vec3 end = block.m_6662_() == HitResult.Type.BLOCK ? block.m_82450_() : to;
        Vec3 hull = ShipStrikes.hull(player, from, end, 0.8);
        if (hull != null) {
            end = hull;
        }
        double best = from.m_82554_(end);
        for (LivingEntity body : PikaMoves.crossed(player, from, end, 0.8)) {
            if (body instanceof com.hexhaki.piece.ito.StringKnight knight && knight.weaver() == player) {
                continue;
            }
            Vec3 m = StyleCombat.middle(body);
            double d = m.m_82546_(from).m_82526_(look);
            if (d > 0 && d < best) {
                best = d;
                end = from.m_82549_(look.m_82490_(d));
            }
        }
        double length = from.m_82554_(end);
        int flight = Math.max(1, (int) Math.ceil(length / HEAT_SPEED));
        fx(player, OVERHEAT, seed, from, look.m_82490_(HEAT_SPEED), HEAT_FIRE, c, length, flight);
        sound(player, from, ItoSounds.BURN, 1.4F, 1.1F - 0.2F * (float) c);
        // the release kicks the user back a step, on top of the way they are going, and shakes the ground round them; the Conqueror's
        // lightning out of the palm
        Vec3 v = s.going;
        double kick = HEAT_KICK * c;
        player.m_20334_(v.f_82479_ - look.f_82479_ * kick, v.f_82480_ + Math.max(0.0, -look.f_82480_) * kick * 0.5, v.f_82481_ - look.f_82481_ * kick);
        player.f_19864_ = true;
        Impact.quake(level, from, 12.0 + 10.0 * c, 0.25F + 0.25F * (float) c, 6);
        lightning(player, from);
        Vec3 at = end;
        later(player, flight, () -> {
            double radius = 2.2 + 2.6 * c;
            UoMoves.explode(player, level, at, look, radius, (float) (8.0 + 10.0 * c), (int) (3 + 4 * c), 1.0 + 0.8 * c);
            fx(player, SCATTER, seed, at, look, SCATTER_HEAT, 0, radius * 1.6, 0);
            sound(player, at, ItoSounds.BLAST, 2.0F, 1.1F - 0.15F * (float) c);
            Impact.quake(level, at, 18.0 + 10.0 * c, 0.3F + 0.2F * (float) c, 8);
        });
    }

    // ------------------------------------------------------------------------------------------------------ C: Parasite

    /** Threads into the one looked at: for {@link #PARASITE_TICKS} it is moved where the user looks, not by itself; again: {@link #fling}. */
    static void parasite(ServerPlayer player, State s) {
        if (!ready(player, ItoKit.PARASITE)) {
            return;
        }
        LivingEntity target = PikaMoves.aimed(player, PARASITE_RANGE, 0.08);
        if (target == null || com.hexhaki.piece.boss.BossGuard.immovable(target)) {
            sound(player, chest(player), ItoSounds.SWISH, 0.6F, 1.4F); // the threads find no one (a boss is never puppeted)
            return;
        }
        if (!CrowdControl.allow(target, player, PARASITE_TICKS)) {
            sound(player, chest(player), ItoSounds.SWISH, 0.6F, 1.4F); // a player puppeted again and again: the threads slip off
            return;
        }
        cool(player, ItoKit.PARASITE, 300);
        s.busyUntil = now(player) + 8;
        s.held = target;
        s.heldUntil = now(player) + PARASITE_TICKS;
        s.heldDistance = Math.max(3.0, Math.min(10.0, target.m_20182_().m_82554_(player.m_20182_())));
        animate(player, "ito_parasite");
        fx(player, PARASITE, target.m_19879_(), StyleCombat.middle(target), Vec3.f_82478_, 0, 0, 0, PARASITE_TICKS);
        sound(player, StyleCombat.middle(target), ItoSounds.PULL, 1.0F, 1.0F);
        lightning(player, StyleCombat.middle(target));
    }

    static void parasiteTick(ServerPlayer player, State s, long now) {
        LivingEntity body = s.held;
        if (now >= s.heldUntil || !body.m_6084_() || body.m_9236_() != player.m_9236_() || body.m_20182_().m_82554_(player.m_20182_()) > 48.0) {
            release(player, s);
            return;
        }
        Vec3 want = player.m_146892_().m_82549_(player.m_20154_().m_82490_(s.heldDistance)).m_82520_(0.0, -body.m_20206_() * 0.5, 0.0);
        Vec3 pull = want.m_82546_(body.m_20182_()).m_82490_(0.35);
        double l = pull.m_82553_();
        if (l > 1.0) {
            pull = pull.m_82490_(1.0 / l);
        }
        body.m_20256_(pull);
        body.f_19864_ = true;
        body.f_19789_ = 0.0F;
        if (body instanceof Mob mob) {
            mob.m_6710_(null);
            mob.m_21573_().m_26573_();
        }
    }

    static void release(ServerPlayer player, State s) {
        if (s.held != null) {
            fx(player, PARASITE, s.held.m_19879_(), StyleCombat.middle(s.held), Vec3.f_82478_, 0, 0, 0, 0);
        }
        s.held = null;
    }

    /**
     * C again: the held body flung away along the look, the threads parting behind it. Hurt by the throw, and once more, with whoever it
     * crashes into or against whatever wall stops it ({@link Flung}).
     */
    static void fling(ServerPlayer player, State s) {
        LivingEntity body = s.held;
        s.held = null;
        s.busyUntil = now(player) + 8;
        Vec3 at = StyleCombat.middle(body);
        fx(player, PARASITE, body.m_19879_(), at, Vec3.f_82478_, 1, 0, 0, 0);
        animate(player, "ito_fling");
        sound(player, at, ItoSounds.FLING, 1.4F, 1.0F);
        if (!body.m_6084_() || body.m_9236_() != player.m_9236_()) {
            return;
        }
        MaguMoves.hurt(player, body, FLING_DAMAGE);
        lightning(player, at);
        Vec3 look = player.m_20154_();
        boolean down = look.f_82480_ < -0.3; // (thrown at the ground, it is dashed against it)
        body.m_20256_(new Vec3(look.f_82479_ * FLING_SPEED, down ? look.f_82480_ * FLING_SPEED : Math.max(0.25, look.f_82480_ * FLING_SPEED + 0.15),
            look.f_82481_ * FLING_SPEED));
        body.f_19864_ = true;
        LIVE.add(new Flung(player, body, down, now(player)));
    }

    /** A body flung from the threads: the first it crashes into goes down with it; a wall that stops it is as hard. */
    static final class Flung implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final LivingEntity body;
        final boolean down;
        final long born;
        Vec3 at;

        Flung(ServerPlayer user, LivingEntity body, boolean down, long born) {
            this.user = user;
            this.level = (ServerLevel) body.m_9236_();
            this.body = body;
            this.down = down;
            this.born = born;
            this.at = StyleCombat.middle(body);
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            long age = now - this.born;
            if (age > FLING_TICKS || !this.body.m_6084_() || !this.user.m_6084_() || this.body.m_9236_() != this.level) {
                return true;
            }
            Vec3 to = StyleCombat.middle(this.body);
            Vec3 way = to.m_82546_(this.at);
            LivingEntity met = null;
            for (LivingEntity other : foes(this.user, to, 2.0)) {
                if (other != this.body && other.m_20191_().m_82400_(0.35).m_82381_(this.body.m_20191_())) {
                    met = other;
                    break;
                }
            }
            this.at = to;
            if (met == null && !(age > 1 && (this.body.f_19862_ || this.down && this.body.m_20096_()))) {
                return age > 4 && this.body.m_20096_();
            }
            Vec3 on = way.m_82556_() < 1.0E-4 ? this.user.m_20154_() : way.m_82541_();
            cut(this.user, this.body, CRASH_DAMAGE, on.m_82490_(-0.25).m_82520_(0.0, 0.15, 0.0), HIT_STRING, false);
            if (met != null) {
                cut(this.user, met, CRASH_DAMAGE, on.m_82490_(0.7).m_82520_(0.0, 0.25, 0.0), HIT_STRING, false);
            }
            sound(this.user, to, ItoSounds.CRASH, 1.5F, 1.0F);
            Impact.quake(this.level, to, 12.0, 0.25F, 5);
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------------------ V: Spider's Web

    /** A web of string in front for {@link #WEB_TICKS}: shots stop in it, blows from the front are caught; again: {@link #webThrow}. */
    static void web(ServerPlayer player, State s) {
        if (!ready(player, ItoKit.WEB)) {
            return;
        }
        cool(player, ItoKit.WEB, 240);
        long now = now(player);
        s.busyUntil = now + 8;
        s.webUntil = now + WEB_TICKS;
        s.webFacing = flat(player);
        s.webAt = chest(player).m_82549_(s.webFacing.m_82490_(WEB_AHEAD));
        animate(player, "ito_web");
        fx(player, WEB, 0, s.webAt, s.webFacing, 0, 0, WEB_RADIUS, WEB_TICKS);
        sound(player, s.webAt, ItoSounds.WEB, 1.0F, 1.0F);
    }

    static void webTick(ServerPlayer player, State s, long now) {
        if (now >= s.webUntil) {
            webEnd(player, s);
            return;
        }
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 c = s.webAt;
        Vec3 n = s.webFacing;
        for (Projectile shot : level.m_6443_(Projectile.class, UoMoves.box(c, c).m_82400_(WEB_RADIUS + 3.0), e -> e.m_6084_())) {
            if (shot.m_19749_() == player || s.caught.contains(shot)) {
                continue;
            }
            Vec3 d = shot.m_20182_().m_82546_(c);
            double depth = d.m_82526_(n);
            Vec3 flatPart = d.m_82546_(n.m_82490_(depth));
            if (depth > -0.4 && depth < 1.2 && flatPart.m_82553_() < WEB_RADIUS) {
                // caught: held fast in the strings (given back its fall when the web goes)
                shot.m_20256_(Vec3.f_82478_);
                Borrowed.weight(shot);
                s.caught.add(shot);
                fx(player, HIT, ++seeds, shot.m_20182_(), n.m_82490_(-1.0), HIT_WEB, 0, 0.6, 0);
                sounds(player, shot.m_20182_(), ItoSounds.CAUGHT, 0.9F, 1.0F, 1, 4);
            }
        }
        for (Projectile shot : s.caught) {
            if (shot.m_6084_()) {
                shot.m_20256_(Vec3.f_82478_);
            }
        }
    }

    static void webEnd(ServerPlayer player, State s) {
        if (s.webUntil < 0) {
            return;
        }
        s.webUntil = -1;
        for (Projectile shot : s.caught) {
            if (shot.m_6084_()) {
                Borrowed.weightBack(shot);
            }
        }
        s.caught.clear();
        fx(player, WEB, 0, s.webAt != null ? s.webAt : player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
    }

    /**
     * V again: the web thrown forward along the look. The shots it caught fly on with it as its thrower's own; the first bodies it meets
     * are wrapped in it ({@link ThrownWeb}).
     */
    static void webThrow(ServerPlayer player, State s) {
        Vec3 look = player.m_20154_();
        Vec3 at = s.webAt;
        long now = now(player);
        s.webUntil = -1;
        s.busyUntil = now + 8;
        for (Projectile shot : s.caught) {
            if (shot.m_6084_()) {
                Borrowed.weightBack(shot);
                shot.m_5602_(player);
                shot.m_20256_(look.m_82490_(2.2));
                shot.f_19864_ = true;
            }
        }
        s.caught.clear();
        animate(player, "ito_web_throw");
        Vec3 step = look.m_82490_(WEB_SPEED);
        fx(player, WEB, 0, at, step, 1, 0, WEB_RADIUS, WEB_FLIGHT);
        sound(player, at, ItoSounds.FLING, 1.2F, 0.9F);
        LIVE.add(new ThrownWeb(player, at, step));
    }

    /** The web on its way: it wraps the first bodies it meets (up to {@link #WEB_MOST} in one tick) and is gone; a wall stops it. */
    static final class ThrownWeb implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final Vec3 step;
        final Vec3 way;
        Vec3 at;
        int left = WEB_FLIGHT;

        ThrownWeb(ServerPlayer user, Vec3 at, Vec3 step) {
            this.user = user;
            this.level = (ServerLevel) user.m_9236_();
            this.at = at;
            this.step = step;
            this.way = step.m_82541_();
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (this.left-- <= 0 || !this.user.m_6084_()) {
                return true;
            }
            Vec3 to = this.at.m_82549_(this.step);
            int wrapped = 0;
            for (LivingEntity body : foes(this.user, to, WEB_RADIUS + WEB_SPEED + 1.0)) {
                Vec3 d = StyleCombat.middle(body).m_82546_(this.at);
                double along = d.m_82526_(this.way);
                double half = body.m_20205_() * 0.5;
                if (along < -0.5 - half || along > WEB_SPEED + half || d.m_82546_(this.way.m_82490_(along)).m_82553_() > WEB_RADIUS + half) {
                    continue;
                }
                bind(this.user, body, this.way);
                if (++wrapped >= WEB_MOST) {
                    break;
                }
            }
            boolean wall = Hulls.clip(this.level, this.at, to, this.user).m_6662_() == HitResult.Type.BLOCK;
            if (wrapped > 0) {
                ShipStrikes.sphere(this.user, to, WEB_RADIUS, WEB_DAMAGE);
                sounds(this.user, to, ItoSounds.CAUGHT, 1.3F, 0.8F, 1, 2);
            }
            if (wrapped > 0 || wall) {
                fx(this.user, WEB, 0, to, Vec3.f_82478_, 0, 0, 0, 0);
                return true;
            }
            this.at = to;
            return false;
        }
    }

    /** {@code body} wrapped in the thrown web: cut a little and held where it stands for {@link #WEB_BIND} ticks (a boss only cut). */
    static void bind(ServerPlayer player, LivingEntity body, Vec3 way) {
        boolean holds = !com.hexhaki.piece.boss.BossGuard.immovable(body);
        int ticks = holds ? CrowdControl.hard(body, player, WEB_BIND) : 0; // (a player bound by players again and again: the shared ladder's share)
        cut(player, body, WEB_DAMAGE, ticks > 0 ? Vec3.f_82478_ : way.m_82490_(0.3), HIT_STRING, false);
        if (ticks <= 0 || !body.m_6084_()) {
            return;
        }
        fx(player, HIT, body.m_19879_(), body.m_20182_(), way, HIT_BOUND, 0, body.m_20206_(), ticks);
        LIVE.add(new Bound(player, body, now(player) + ticks));
    }

    /** A body wrapped in the web: put back where it was caught once it has moved, its fall kept. */
    static final class Bound implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final LivingEntity body;
        final long until;
        Vec3 at;

        Bound(ServerPlayer user, LivingEntity body, long until) {
            this.user = user;
            this.level = (ServerLevel) body.m_9236_();
            this.body = body;
            this.until = until;
            this.at = body.m_20182_();
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (now >= this.until || !this.body.m_6084_() || this.body.m_9236_() != this.level) {
                return true;
            }
            Vec3 p = this.body.m_20182_();
            this.at = new Vec3(this.at.f_82479_, Math.min(this.at.f_82480_, p.f_82480_), this.at.f_82481_);
            double dx = p.f_82479_ - this.at.f_82479_;
            double dz = p.f_82481_ - this.at.f_82481_;
            if (dx * dx + dz * dz > 36.0) {
                return true; // (carried off by something stronger: a teleport)
            }
            if (dx * dx + dz * dz > 0.01 || p.f_82480_ > this.at.f_82480_ + 0.01) {
                this.body.m_6021_(this.at.f_82479_, this.at.f_82480_, this.at.f_82481_);
            }
            Vec3 v = this.body.m_20184_();
            this.body.m_20256_(new Vec3(0.0, Math.min(0.0, v.f_82480_), 0.0));
            if (this.body instanceof Mob mob) {
                mob.m_21573_().m_26573_();
            }
            return false;
        }
    }

    /** A blow from in front of a user behind the web is caught in it (true: stopped). */
    static boolean blocks(ServerPlayer player, DamageSource source) {
        State s = STATES.get(player.m_20148_());
        if (s == null || s.webUntil < 0 || s.webAt == null) {
            return false;
        }
        Entity from = source.m_7640_() != null ? source.m_7640_() : source.m_7639_();
        if (from == null || from == player) {
            return false;
        }
        Vec3 d = from.m_20182_().m_82546_(player.m_20182_());
        Vec3 f = new Vec3(d.f_82479_, 0, d.f_82481_);
        double l = f.m_82553_();
        if (l < 0.3 || f.m_82526_(s.webFacing) / l < 0.25) {
            return false;
        }
        fx(player, HIT, ++seeds, s.webAt, s.webFacing.m_82490_(-1.0), HIT_WEB, 0, 0.9, 0);
        sounds(player, s.webAt, ItoSounds.CAUGHT, 1.0F, 0.9F, 1, 4);
        return true;
    }

    // ------------------------------------------------------------------------------------------------------ B: Black Knight

    /**
     * Black Knight: a clone of the user woven of string, a real body ({@link com.hexhaki.piece.ito.StringKnight}, the user's own
     * skin on every client): it follows its weaver, roams round them, fights their foes, can be struck and killed; killed, pressed again
     * or out of time it bursts into strings ({@link #knightBurst}).
     */
    static void blackKnight(ServerPlayer player, State s) {
        if (!ready(player, ItoKit.KNIGHT)) {
            return;
        }
        ServerLevel level = (ServerLevel) player.m_9236_();
        com.hexhaki.piece.ito.StringKnight knight = com.hexhaki.piece.PieceEntities.KNIGHT.get().m_20615_(level);
        if (knight == null) {
            return;
        }
        cool(player, ItoKit.KNIGHT, KNIGHT_TICKS + KNIGHT_REST);
        long now = now(player);
        s.busyUntil = now + 10;
        Vec3 f = flat(player);
        Vec3 right = new Vec3(-f.f_82481_, 0, f.f_82479_);
        Vec3 at = player.m_20182_().m_82549_(right.m_82490_(1.4)).m_82549_(f.m_82490_(0.6));
        Vec3 g = ground(level, at, 1.5, 4.0);
        Vec3 feet = g != null ? g : player.m_20182_();
        knight.m_7678_(feet.f_82479_, feet.f_82480_, feet.f_82481_, player.m_146908_(), 0.0F);
        knight.weave(player, coated(player), now + KNIGHT_TICKS);
        level.m_7967_(knight);
        s.knight = knight;
        animate(player, "ito_knight");
        fx(player, SCATTER, knight.m_19879_(), feet, Vec3.f_82478_, SCATTER_WOVEN, 0, knight.m_20206_(), 0);
        sound(player, feet.m_82520_(0, 1, 0), ItoSounds.WEAVE, 1.2F, 1.0F);
    }

    /**
     * Each tick of a knight on the server (StringKnight's own AI step): its weaver gone (a reload, the fruit set aside) it unravels at
     * once; out of time it bursts; else it fights the nearest foe of its weaver within {@link #KNIGHT_SEEK}, or follows its weaver and
     * roams round them.
     */
    public static void knightTick(com.hexhaki.piece.ito.StringKnight knight, ServerLevel level) {
        ServerPlayer owner = knight.weaver();
        State s = owner == null ? null : STATES.get(owner.m_20148_());
        if (owner == null || s == null || s.knight != knight || !owner.m_6084_() || owner.m_9236_() != level) {
            knight.m_146870_();
            return;
        }
        long now = level.m_46467_();
        if (knight.f_19797_ < com.hexhaki.piece.ito.Silk.WEAVING) {
            return; // it is still being woven
        }
        if (now >= knight.until()) {
            knightBurst(owner, knight);
            return;
        }
        LivingEntity foe = knight.foe();
        if (foe != null && (!foe.m_6084_() || foe.m_9236_() != level || foe.m_20280_(knight) > 24 * 24 || foe == owner)) {
            foe = null;
        }
        if (com.hexhaki.piece.npc.PathPace.beat(now, knight, foe == null ? 5 : 10)) {
            LivingEntity nearest = null;
            double best = Double.MAX_VALUE;
            for (LivingEntity body : foes(owner, knight.m_20182_(), KNIGHT_SEEK)) {
                double d = body.m_20280_(knight);
                if (body != knight && d < best) {
                    best = d;
                    nearest = body;
                }
            }
            if (nearest != null && (foe == null || best < foe.m_20280_(knight) * 0.6)) {
                foe = nearest;
            }
        }
        knight.foe(foe);
        double fromOwner = Math.sqrt(knight.m_20280_(owner));
        if (fromOwner > 28.0) {
            // left far behind: woven again beside its weaver
            Vec3 f = flat(owner);
            Vec3 at = owner.m_20182_().m_82549_(new Vec3(-f.f_82481_, 0, f.f_82479_).m_82490_(1.4));
            knight.m_6021_(at.f_82479_, at.f_82480_, at.f_82481_);
            knight.m_21573_().m_26573_();
            return;
        }
        if (foe != null) {
            knight.m_21563_().m_24960_(foe, 30.0F, 30.0F);
            double d = Math.sqrt(foe.m_20280_(knight));
            if (d > KNIGHT_REACH + foe.m_20205_() * 0.5) {
                knight.pace().chase(knight, foe, 1.35, now, 5);
                return;
            }
            knight.m_21573_().m_26573_();
            knight.face(foe);
            if (now >= knight.nextCut()) {
                knightCut(owner, knight, foe, now);
            }
            return;
        }
        if (fromOwner > KNIGHT_STRAY) {
            knight.pace().chase(knight, owner, 1.25, now, 10); // follows its weaver
        } else if (now >= knight.nextWander() && knight.m_21573_().m_26571_()) {
            // roams round its weaver
            knight.nextWander(now + 50 + knight.m_217043_().m_188503_(70));
            double angle = knight.m_217043_().m_188500_() * Math.PI * 2;
            double reach = 2.0 + knight.m_217043_().m_188500_() * 3.5;
            knight.m_21573_().m_26519_(owner.m_20185_() + Math.cos(angle) * reach, owner.m_20186_(), owner.m_20189_() + Math.sin(angle) * reach, 0.9);
        }
    }

    /** The knight's lash: the same strings as its weaver's String Slash, out of its own hand; the mob it cuts turns on it. */
    static void knightCut(ServerPlayer owner, com.hexhaki.piece.ito.StringKnight knight, LivingEntity foe, long now) {
        int which = knight.cut(now, KNIGHT_EVERY);
        Vec3 way = foe.m_20182_().m_82546_(knight.m_20182_());
        way = new Vec3(way.f_82479_, 0, way.f_82481_);
        way = way.m_82556_() < 1.0E-6 ? flat(owner) : way.m_82541_();
        fxAs(owner, knight.m_19879_(), SLASH, which, knight.m_146892_().m_82520_(0.0, -0.4, 0.0), way, which, 0, SLASH_REACH, 0);
        Vec3 side = new Vec3(-way.f_82481_, 0, way.f_82479_).m_82490_(which == 0 ? 0.15 : -0.15);
        cut(owner, foe, 5.0F, way.m_82490_(0.35).m_82549_(side).m_82520_(0, 0.12, 0));
        if (foe instanceof Mob mob && mob.m_6084_()) {
            mob.m_6710_(knight); // it fights back: the knight can be killed
        }
        sounds(owner, knight.m_20182_(), ItoSounds.SWISH, 0.8F, 1.15F, 1, 4);
    }

    /**
     * The knight bursts into strings (killed, its key pressed again, or out of time): white strings fly out every way, cutting
     * everyone of its weaver's foes within {@link #KNIGHT_BURST}; the Conqueror's lightning out of the burst; then it is gone and the
     * move rests {@link #KNIGHT_REST} ticks.
     */
    public static void knightBurst(ServerPlayer owner, com.hexhaki.piece.ito.StringKnight knight) {
        if (knight.burst()) {
            return;
        }
        ServerLevel level = (ServerLevel) knight.m_9236_();
        Vec3 at = StyleCombat.middle(knight);
        if (owner != null) {
            fx(owner, SCATTER, ++seeds, at, Vec3.f_82478_, SCATTER_WHITE, 0, KNIGHT_BURST * 1.4, 0);
            ShipStrikes.sphere(owner, at, KNIGHT_BURST, KNIGHT_BURST_DAMAGE);
            for (LivingEntity body : foes(owner, at, KNIGHT_BURST)) {
                if (body == knight || body.m_20280_(knight) > KNIGHT_BURST * KNIGHT_BURST) {
                    continue;
                }
                Vec3 out = StyleCombat.middle(body).m_82546_(at);
                out = out.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : out.m_82541_();
                cut(owner, body, KNIGHT_BURST_DAMAGE, out.m_82490_(0.7).m_82520_(0, 0.35, 0), HIT_STRING, false);
            }
            ConquerorAura.exploded(owner, level, at, KNIGHT_BURST);
            sound(owner, at, ItoSounds.BURST, 1.6F, 1.0F);
            State s = STATES.get(owner.m_20148_());
            if (s != null && s.knight == knight) {
                s.knight = null;
                MoveRests.brief(owner, ItoKit.KNIGHT, KNIGHT_REST);
                FruitServer.sync(owner);
            }
        }
        knight.m_146870_();
    }

    // ------------------------------------------------------------------------------------------------------ N: Birdcage

    /** The Birdcage's radius after {@code held} ticks of the stream: the longer it is held, the bigger. */
    public static double cageSize(double held) {
        double t = Math.max(0.0, Math.min(1.0, held / CAGE_FULL));
        return CAGE_LEAST + (CAGE_RADIUS - CAGE_LEAST) * t;
    }

    /** N held: the arm pointed at the sky (ito_cage_charge), a steady stream of strings pouring up out of the hand. */
    static void cageCharge(ServerPlayer player, State s) {
        if (!ready(player, ItoKit.CAGE)) {
            return;
        }
        s.cageSince = now(player);
        animate(player, "ito_cage_charge");
        fx(player, CAGE, 0, player.m_20182_(), Vec3.f_82478_, CAGE_CHARGING, 0, 0, CAGE_HOLD_MOST);
        // (its sound is a loop on each client while the strings pour up, faded out when they stop: client/ito/ItoFx)
    }

    /** N let go (or held its longest): the strings spread down from the height they reached into the cage, round the user. */
    static void cageCast(ServerPlayer player, State s) {
        long now = now(player);
        double radius = cageSize(now - s.cageSince);
        s.cageSince = -1;
        cool(player, ItoKit.CAGE, CAGE_TICKS + 300);
        s.busyUntil = now + 10;
        s.cageUntil = now + CAGE_TICKS;
        s.cageFrom = now;
        s.closeFrom = -1;
        s.cageR = radius;
        Vec3 g = ground((ServerLevel) player.m_9236_(), player.m_20182_(), 0.5, 6.0);
        s.cageAt = g != null ? g : player.m_20182_();
        s.cut.clear();
        animate(player, "ito_cage_cast");
        fx(player, CAGE, 0, s.cageAt, Vec3.f_82478_, CAGE_STANDING, 0, radius, CAGE_TICKS);
        sound(player, s.cageAt.m_82520_(0, 2, 0), ItoSounds.CAGE, 2.5F, 1.0F);
    }

    /**
     * N pressed again: the cage slowly closes ({@link #CAGE_CLOSE} ticks). Nobody is pulled to the middle: inside it everyone moves as they
     * like, and only its wall sweeps in whoever it reaches ({@link #cageShove}).
     */
    static void cageClose(ServerPlayer player, State s) {
        if (s.closeFrom >= 0) {
            return;
        }
        long now = now(player);
        s.closeFrom = now;
        s.cageUntil = now + CAGE_CLOSE;
        animate(player, "ito_cage_close");
        fx(player, CAGE, 0, s.cageAt, Vec3.f_82478_, CAGE_CLOSING, 0, s.cageR, CAGE_CLOSE);
        sound(player, s.cageAt.m_82520_(0, 2, 0), ItoSounds.CAGE, 2.5F, 0.7F);
    }

    /** The cage's radius now: standing, its own; closing, shutting in to {@link #CAGE_SHUT} (every client works it out the same). */
    public static double cageRadius(double radius, double closing, double close) {
        return com.hexhaki.piece.ito.ItoArt.closing(radius, CAGE_SHUT, closing, close);
    }

    static void cageTick(ServerPlayer player, State s, long now) {
        boolean closing = s.closeFrom >= 0;
        if (now >= s.cageUntil) {
            if (closing) {
                cageShut(player, s);
            } else {
                cageEnd(player, s);
            }
            return;
        }
        if ((now - s.cageFrom) % 2 != 0) {
            return;
        }
        double r = closing ? cageRadius(s.cageR, now - s.closeFrom, CAGE_CLOSE) : s.cageR;
        // how fast the wall comes in (blocks a tick), closing
        double sweep = closing ? Math.max(0.0, r - cageRadius(s.cageR, now - s.closeFrom + 1, CAGE_CLOSE)) : 0.0;
        Vec3 c = s.cageAt;
        for (LivingEntity body : foes(player, c, Math.max(r, s.cageR) + 2.0)) {
            Vec3 m = StyleCombat.middle(body);
            Vec3 d = m.m_82546_(c);
            // the cage is a whole sphere round its middle (as drawn: its strings go on down into the ground)
            Vec3 dd = d;
            double dist = dd.m_82553_();
            if (dist < 1.0E-4) {
                continue;
            }
            double gap = dist - r;
            Vec3 out = dd.m_82490_(1.0 / dist);
            // inside it they move freely; only its wall moves them: closing, it sweeps in whoever it reaches (caught inside when it
            // began to close); standing, it pushes back in whoever is inside and keeps out whoever is outside
            boolean inside = closing ? dist < s.cageR + 0.5 : gap < 0.0;
            Vec3 v = body.m_20184_();
            double[] shove = cageShove(out.f_82479_, out.f_82480_, out.f_82481_, gap, v.f_82479_, v.f_82480_, v.f_82481_, inside, sweep, dist);
            if (shove == null) {
                continue;
            }
            body.m_20256_(new Vec3(shove[0], shove[1], shove[2]));
            body.f_19864_ = true;
            body.f_19789_ = 0.0F;
            // its strings push and never cut; drawn tight at the end, they draw a little blood from whoever they press on
            boolean tight = closing && r <= CAGE_TIGHT;
            Long last = s.cut.get(body.m_19879_());
            if (last == null || now - last >= (tight ? CAGE_BLEED_EVERY : 10)) {
                s.cut.put(body.m_19879_(), now);
                fx(player, HIT, ++seeds, c.m_82549_(out.m_82490_(r)), out, HIT_CAGE, 0, 0.8, 0);
                if (tight) {
                    com.hexhaki.gore.Gore.bleed(player, body, 1, 40);
                }
            }
        }
    }

    /** How near its wall (blocks, either side) the cage's strings reach a body. */
    public static final double CAGE_TOUCH = 1.2;
    /** How hard the wall pushes a body it touches (blocks a tick, on top of the wall's own speed in). */
    public static final double CAGE_PUSH = 0.3;

    /**
     * What the cage's wall does to a body: (ox, oy, oz) the way from the cage's middle to it (unit), {@code gap} how far it is
     * outside the wall (negative: inside), (vx, vy, vz) its velocity, {@code inside} on the cage's inner side, {@code sweep} how fast the
     * wall comes in (0 standing). Away from the wall: null, left alone, free to move. Touching it: its velocity with the part going
     * through the wall taken away (it slides along the wall as it likes) and pushed {@link #CAGE_PUSH} plus the wall's own speed back to
     * its side (inside: in toward the middle, swept along as the wall closes; outside: out, kept out).
     */
    public static double[] cageShove(double ox, double oy, double oz, double gap, double vx, double vy, double vz, boolean inside, double sweep) {
        return cageShove(ox, oy, oz, gap, vx, vy, vz, inside, sweep, Double.MAX_VALUE);
    }

    /** As above, {@code dist} blocks off its middle: nobody is pushed past it (shut small, its walls would throw a body to and fro). */
    public static double[] cageShove(double ox, double oy, double oz, double gap, double vx, double vy, double vz, boolean inside, double sweep,
                                     double dist) {
        if (Math.abs(gap) > CAGE_TOUCH && !(inside && gap > 0.0)) {
            return null;
        }
        // the way back to its side of the wall: in for the inside, out for the outside
        double sx = inside ? -ox : ox;
        double sy = inside ? -oy : oy;
        double sz = inside ? -oz : oz;
        double into = vx * sx + vy * sy + vz * sz;
        double push = inside ? Math.min(CAGE_PUSH + sweep, dist * 0.35) : CAGE_PUSH;
        // only the part of its own velocity heading through the wall is taken away
        double through = Math.min(0.0, into);
        double nx = vx - sx * through + sx * push;
        double ny = vy - sy * through + sy * push;
        double nz = vz - sz * through + sz * push;
        return new double[] {nx, Math.max(ny, Math.min(vy, 0.0)), nz};
    }

    /**
     * The cage shut: the strings burst out of its middle, and that is its blow: whoever is caught within {@link #CAGE_BURST} blocks of it takes
     * {@link #CAGE_DAMAGE} (half of it at the edge) and is left bleeding (the original's own wounds, gore/Gore.bleed), the Conqueror's lightning
     * out of the burst. Who stands further off, on ground the cage has long left behind, is not touched.
     */
    static void cageShut(ServerPlayer player, State s) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 c = s.cageAt;
        ShipStrikes.sphere(player, c, CAGE_BURST, CAGE_DAMAGE);
        for (LivingEntity body : foes(player, c, CAGE_BURST + 1.0)) {
            float blow = cageBlow(StyleCombat.middle(body).m_82554_(c));
            if (blow <= 0.0F) {
                continue;
            }
            cut(player, body, blow, new Vec3(0, 0.25, 0), HIT_FIVE, false);
            com.hexhaki.gore.Gore.bleed(player, body, 2, 100);
        }
        fx(player, SCATTER, ++seeds, c.m_82520_(0, 1.0, 0), Vec3.f_82478_, SCATTER_WHITE, 0, 7.0, 0);
        ConquerorAura.exploded(player, level, c.m_82520_(0, 1.0, 0), 5.0);
        sound(player, c.m_82520_(0, 1, 0), ItoSounds.BURST, 2.4F, 0.75F);
        Impact.quake(level, c, 24.0, 0.5F, 10);
        cageEnd(player, s);
    }

    /** What the shut cage's burst does {@code away} blocks from its middle. */
    public static float cageBlow(double away) {
        return away > CAGE_BURST ? 0.0F : CAGE_DAMAGE * (float) (1.0 - 0.5 * Math.max(0.0, away - 2.5) / (CAGE_BURST - 2.5));
    }

    static void cageEnd(ServerPlayer player, State s) {
        if (s.cageUntil < 0) {
            return;
        }
        s.cageUntil = -1;
        s.closeFrom = -1;
        s.cut.clear();
        fx(player, CAGE, 0, s.cageAt != null ? s.cageAt : player.m_20182_(), Vec3.f_82478_, CAGE_STANDING, 0, 0, 0);
    }

    // ------------------------------------------------------------------------------------------------------ M: Awakening

    /** The Awakening (ito/ItoAwaken): with Armament on the sixteen lances, without it the breaker of string. */
    static void awaken(ServerPlayer player, State s) {
        if (s.sixteen != null || !ready(player, ItoKit.AWAKEN)) {
            return;
        }
        if (coated(player)) {
            s.sixteen = new Sixteen(player, s, now(player));
            LIVE.add(s.sixteen);
        } else {
            breaker(player, s);
        }
    }

    /**
     * The breaker: the ground rears up as string on both sides of its user and comes down on whoever they look at, or on the spot they look
     * at, {@link ItoAwaken#CRASH} ticks later (where it was aimed: whoever walks out of it in time is missed).
     */
    static void breaker(ServerPlayer player, State s) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        cool(player, ItoKit.AWAKEN, ItoAwaken.BREAKER_COOL);
        s.busyUntil = now(player) + ItoAwaken.CRASH + 3;
        animate(player, "ito_breaker");
        Vec3 feet = player.m_20182_();
        LivingEntity aimed = target(player, ItoAwaken.BREAKER_REACH + 2.0, 0.12);
        Vec3 spot = aimed != null ? aimed.m_20182_() : looked(player, ItoAwaken.BREAKER_REACH);
        Vec3 way = flat(player);
        if (Math.hypot(spot.f_82479_ - feet.f_82479_, spot.f_82481_ - feet.f_82481_) < ItoAwaken.BREAKER_LEAST) {
            // never down on its own user: as far ahead as there is room for
            Vec3 from = chest(player);
            BlockHitResult wall = Hulls.clip(level, from, from.m_82549_(way.m_82490_(ItoAwaken.BREAKER_LEAST)), player);
            Vec3 end = wall.m_82450_();
            spot = new Vec3(end.f_82479_, aimed != null ? spot.f_82480_ : feet.f_82480_, end.f_82481_);
        }
        Vec3 under = ground(level, spot, 1.0, 3.0);
        Vec3 at = under != null ? under : spot;
        int seed = ++seeds;
        fx(player, BREAKER, seed, feet, at.m_82546_(feet), 0, 0, ItoAwaken.BREAKER_RADIUS, ItoAwaken.CRASH);
        sound(player, feet, ItoSounds.GROUND, 2.0F, 0.9F);
        later(player, ItoAwaken.CRASH, () -> {
            if (STATES.get(player.m_20148_()) == s) {
                breaks(player, level, at, way);
            }
        });
    }

    /** The breaker down at {@code at}: everyone it reaches struck and thrown outward, hardest at its heart, nobody through a wall. */
    static void breaks(ServerPlayer player, ServerLevel level, Vec3 at, Vec3 way) {
        Vec3 heart = at.m_82520_(0.0, 0.9, 0.0).m_82546_(way.m_82490_(0.4));
        for (LivingEntity body : foes(player, heart, ItoAwaken.BREAKER_RADIUS)) {
            Vec3 d = StyleCombat.middle(body).m_82546_(heart);
            double off = Math.max(0.0, d.m_82553_() - body.m_20205_() * 0.5);
            if (off > ItoAwaken.BREAKER_RADIUS || Hulls.clip(level, heart, StyleCombat.middle(body), player).m_6662_() == HitResult.Type.BLOCK) {
                continue;
            }
            cut(player, body, ItoAwaken.breakerDamage(off), outward(d, way).m_82490_(1.1).m_82520_(0.0, 0.6, 0.0), HIT_STRING, false);
            com.hexhaki.gore.Gore.bleed(player, body, 2, 80);
        }
        sound(player, heart, ItoSounds.BURST, 2.4F, 0.75F);
        sound(player, heart, ItoSounds.SPIKE, 1.8F, 0.7F);
        ConquerorAura.exploded(player, level, heart, ItoAwaken.BREAKER_RADIUS);
        Impact.quake(level, heart, 30.0, 0.6F, 12);
    }

    /** The flat unit way out from a burst's middle ({@code d} from there to a body), or the user's own way right at its middle. */
    private static Vec3 outward(Vec3 d, Vec3 way) {
        Vec3 out = new Vec3(d.f_82479_, 0.0, d.f_82481_);
        return out.m_82556_() < 0.04 ? way : out.m_82541_();
    }

    /** A body the Soul fruit's homies go for (server/SoruMoves, server/BlockHomieServer): a monster, a mob after the user, or whoever last hurt the user. */
    static boolean hostile(ServerPlayer player, LivingEntity body) {
        if (body.m_6095_().m_20674_() == net.minecraft.world.entity.MobCategory.MONSTER) {
            return true;
        }
        if (body instanceof net.minecraft.world.entity.Mob mob && mob.m_5448_() == player) {
            return true;
        }
        return player.m_21188_() == body;
    }

    /** As {@link PikaMoves#aimed}, never the user's own Black Knight. */
    static LivingEntity target(ServerPlayer player, double range, double slack) {
        LivingEntity body = PikaMoves.aimed(player, range, slack);
        return body instanceof com.hexhaki.piece.ito.StringKnight knight && knight.weaver() == player ? null : body;
    }

    /**
     * The sixteen lances at work: wound behind their user, thrown two at a time where the user looks as each pair leaves, standing where they
     * struck, letting go all at once. A lost fruit, a death or another world calls them off.
     */
    static final class Sixteen implements UoMoves.Live {
        /** Where a lance ended, and the body it stands in (null: none). */
        private record Stood(LivingEntity body, Vec3 at) {
        }

        final ServerPlayer user;
        final State state;
        final ServerLevel level;
        final long born;
        private final List<Stood> stood = new ArrayList<>();

        Sixteen(ServerPlayer user, State state, long now) {
            this.user = user;
            this.state = state;
            this.level = (ServerLevel) user.m_9236_();
            this.born = now;
            cool(user, ItoKit.AWAKEN, ItoAwaken.SIXTEEN_COOL);
            state.busyUntil = now + ItoAwaken.WOVEN + ItoAwaken.THROWS * ItoAwaken.GAP + 2;
            animate(user, "ito_sixteen");
            fx(user, SIXTEEN, ++seeds, user.m_20182_(), Vec3.f_82478_, 0, 0, 0, ItoAwaken.BREAKS);
            sound(user, chest(user), ItoSounds.WEAVE, 1.8F, 0.75F);
        }

        @Override
        public ServerLevel level() {
            return level;
        }

        void off() {
            if (state.sixteen == this) {
                state.sixteen = null;
                fx(user, SIXTEEN, 0, user.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
            }
        }

        @Override
        public boolean tick(long now) {
            if (state.sixteen != this) {
                return true; // called off
            }
            if (!user.m_6084_() || user.m_9236_() != level || STATES.get(user.m_20148_()) != state) {
                off();
                return true;
            }
            int age = (int) (now - born);
            for (int k = 0; k < ItoAwaken.LANCES; k += 2) {
                if (age == ItoAwaken.leaves(k)) {
                    pair(k);
                }
            }
            if (age < ItoAwaken.BREAKS) {
                return false;
            }
            state.sixteen = null;
            letGo();
            return true;
        }

        /** Lances {@code k} and {@code k + 1} thrown at whoever the user looks at now, or where they look. */
        private void pair(int k) {
            LivingEntity body = target(user, ItoAwaken.RANGE, 0.06);
            Vec3 eye = user.m_146892_();
            Vec3 to = body != null ? StyleCombat.middle(body) : looked(user, ItoAwaken.RANGE);
            Vec3 way = to.m_82546_(eye);
            way = way.m_82556_() < 1.0E-6 ? user.m_20154_() : way.m_82541_();
            Vec3 hull = body != null ? null : ShipStrikes.hull(user, eye, to, 0.6);
            if (hull != null) {
                to = hull;
                ShipStrikes.sphere(user, hull, 1.0, 2.0F * ItoAwaken.PAIR_DAMAGE);
            }
            Vec3 end = to;
            int flight = ItoAwaken.flight(end.m_82554_(eye));
            double[] seat = new double[3];
            Vec3 face = flat(user);
            for (int i = 0; i < 2; i++) {
                ItoAwaken.seat(k + i, face.f_82479_, face.f_82481_, seat);
                Vec3 from = user.m_20182_().m_82520_(seat[0], seat[1], seat[2]);
                // each stands a little apart from the others, its point through what it struck
                double side = (user.m_217043_().m_188500_() - 0.5) * (body != null ? body.m_20205_() * 0.7 : 1.3);
                double high = (user.m_217043_().m_188500_() - 0.5) * (body != null ? body.m_20206_() * 0.6 : 0.7);
                Vec3 on = end.m_82520_(-face.f_82481_ * side, high, face.f_82479_ * side);
                Vec3 along = on.m_82546_(from);
                along = along.m_82556_() < 1.0E-6 ? way : along.m_82541_();
                Vec3 point = on.m_82549_(along.m_82490_(body != null ? 1.2 : 0.7));
                stood.add(new Stood(body, point));
                fx(user, LANCE, k + i, point, Vec3.f_82478_, body != null ? body.m_19879_() : -1, 0, 0, flight);
            }
            sounds(user, eye, ItoSounds.SHOT, 1.1F, 0.7F + 0.03F * k, 1, 2);
            lightning(user, eye.m_82549_(way.m_82490_(1.5)));
            Vec3 last = way;
            later(user, flight, () -> {
                if (STATES.get(user.m_20148_()) != state) {
                    return;
                }
                for (LivingEntity struck : PikaMoves.crossed(user, eye, end.m_82549_(last.m_82490_(0.6)), ItoAwaken.WIDE)) {
                    if (struck instanceof com.hexhaki.piece.ito.StringKnight knight && knight.weaver() == user) {
                        continue;
                    }
                    cut(user, struck, ItoAwaken.PAIR_DAMAGE, last.m_82490_(0.12), HIT_STRING, false);
                    struck.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 14, 1, false, false, false));
                }
                sounds(user, end, ItoSounds.SPIKE, 1.2F, 1.1F, 1, 3);
            });
        }

        /** All of them letting go: each knot of lances standing together is one burst, the harder the more of them there are. */
        private void letGo() {
            List<Vec3> middles = new ArrayList<>();
            List<Integer> many = new ArrayList<>();
            for (Stood one : stood) {
                Vec3 at = one.body != null && one.body.m_6084_() && one.body.m_9236_() == level ? StyleCombat.middle(one.body) : one.at;
                int into = -1;
                for (int i = 0; i < middles.size() && into < 0; i++) {
                    into = middles.get(i).m_82554_(at) <= ItoAwaken.TOGETHER ? i : -1;
                }
                if (into < 0) {
                    middles.add(at);
                    many.add(1);
                } else {
                    int n = many.get(into);
                    middles.set(into, middles.get(into).m_82490_(n).m_82549_(at).m_82490_(1.0 / (n + 1)));
                    many.set(into, n + 1);
                }
            }
            for (int i = 0; i < middles.size(); i++) {
                Vec3 at = middles.get(i);
                int n = many.get(i);
                double radius = ItoAwaken.breakRadius(n);
                for (LivingEntity body : foes(user, at, radius)) {
                    Vec3 d = StyleCombat.middle(body).m_82546_(at);
                    if (d.m_82553_() - body.m_20205_() * 0.5 <= radius) {
                        cut(user, body, ItoAwaken.BREAK_DAMAGE * n, outward(d, flat(user)).m_82490_(0.3 + 0.05 * n).m_82520_(0.0, 0.2 + 0.025 * n, 0.0), HIT_STRING, false);
                        com.hexhaki.gore.Gore.bleed(user, body, 2, 80);
                    }
                }
                fx(user, SCATTER, ++seeds, at, Vec3.f_82478_, SCATTER_STAR, 0, radius, 0);
                sounds(user, at, ItoSounds.BURST, 2.0F, 0.85F, 2, 3);
                ConquerorAura.exploded(user, level, at, radius);
                if (i == 0) {
                    Impact.quake(level, at, 26.0, 0.3F + 0.02F * n, 10);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the passives

    /**
     * Sky Road: the jump pressed again in the air: the user is held up by strings to anchors in the sky and runs through it,
     * moved by their own client (client/ito/SkyRoad: momentum, arcs, the slingshot, the hover) as the Light fruit's glide is; here only
     * what the server must keep: the player may fly while it lasts (so no server kicks a floating runner; flying itself is kept off), no
     * fall is counted, and it ends on the ground ({@link #SKY_GROUNDED} ticks), fully under water, or on riding or dying (never on a
     * timer). A second air jump while it runs is the runner going up (the client), never a toggle.
     */
    static void sky(ServerPlayer player, State s) {
        long now = now(player);
        if (s.skyUntil >= 0 || now < s.skyNext || player.m_20096_() || player.m_150110_().f_35935_ || com.hexhaki.piece.FruitSea.taken(player)
            || player.m_20159_()) {
            return;
        }
        s.skyUntil = now + SKY_MOST;
        s.skyGrounded = 0;
        Abilities abilities = player.m_150110_();
        s.skyMayfly = abilities.f_35936_;
        abilities.f_35936_ = true;
        abilities.f_35935_ = false;
        player.m_6885_();
        player.f_19789_ = 0.0F;
        fx(player, SKY, 0, player.m_20182_(), Vec3.f_82478_, 1, 0, 0, SKY_MOST);
        sound(player, player.m_20182_(), ItoSounds.STEP, 0.9F, 0.9F);
    }

    static void skyTick(ServerPlayer player, State s, long now) {
        Abilities abilities = player.m_150110_();
        if (abilities.f_35935_ && !player.m_7500_() && !player.m_5833_()) {
            abilities.f_35935_ = false; // never the game's own flight (a double tap of the jump key): the strings carry them
            player.m_6885_();
        }
        player.f_19789_ = 0.0F;
        s.skyGrounded = player.m_20096_() ? s.skyGrounded + 1 : 0;
        if (s.skyGrounded >= SKY_GROUNDED || player.m_20159_() || !player.m_6084_() || com.hexhaki.piece.FruitSea.taken(player)) {
            skyEnd(player, s);
        }
    }

    /**
     * A runner's own client threw a string, let one go or stepped on one (network/C2SItoSky): only while its Sky Road runs, near it,
     * at most {@link #SKY_PER_TICK} a tick; passed to everyone near (SKY_STRING), with a soft sound: a string's flick as one is thrown, a
     * swish as a swing lets go or a leap leaves, a faint swish under a step.
     */
    public static void skyString(ServerPlayer player, int mode, double x, double y, double z, float length, int extra) {
        State s = STATES.get(player.m_20148_());
        if (s == null || s.skyUntil < 0 || mode < ROPE_SWING || mode > SKY_STEP || !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
            || !Float.isFinite(length)) {
            return;
        }
        long now = now(player);
        if (s.skyHeardAt != now) {
            s.skyHeardAt = now;
            s.skyHeard = 0;
        }
        Vec3 at = new Vec3(x, y, z);
        if (++s.skyHeard > SKY_PER_TICK || at.m_82554_(player.m_20182_()) > SKY_REACH) {
            return;
        }
        fx(player, SKY_STRING, mode, at, Vec3.f_82478_, Math.max(0, Math.min(3, extra)), Math.max(-360.0F, Math.min(360.0F, length)), 0, 0);
        Vec3 by = player.m_20182_();
        if (mode == ROPE_SWING || mode == ROPE_HANG) {
            sounds(player, by, STEP_SOUND, 0.7F, 1.25F, 1, 4);
        } else if (mode == SKY_FLY && extra != SKY_DROP) {
            sounds(player, by, ItoSounds.SWISH, 0.55F, 1.1F, 1, 6);
        } else if (mode == SKY_STEP) {
            sounds(player, by, STEP_SOUND, 0.3F, 1.5F, 1, 4);
        }
    }

    static final String STEP_SOUND = ItoSounds.STEP;

    /** Sky Road over: the player's own flight given back as it was; the fall from here never hurts (until they land). */
    static void skyEnd(ServerPlayer player, State s) {
        if (s.skyUntil < 0) {
            return;
        }
        s.skyUntil = -1;
        s.skyNext = now(player) + SKY_REST;
        s.skyFall = !player.m_20096_();
        Abilities abilities = player.m_150110_();
        boolean creative = player.m_7500_() || player.m_5833_();
        abilities.f_35936_ = creative || s.skyMayfly;
        if (!creative) {
            abilities.f_35935_ = false;
        }
        player.m_6885_();
        fx(player, SKY, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
    }

    /** Self-Surgery: below a third of the health, once a minute, strings stitch the wounds (healing a few seconds). */
    static void surgery(ServerPlayer player, State s, long now) {
        if (now < s.surgeryNext || player.m_21223_() >= player.m_21233_() * SURGERY_BELOW || !player.m_6084_()) {
            return;
        }
        s.surgeryNext = now + SURGERY_EVERY;
        player.m_7292_(new MobEffectInstance(MobEffects.f_19605_, SURGERY_TICKS, 1, false, false, true));
        fx(player, STITCH, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 60);
        sound(player, chest(player), ItoSounds.PULL, 0.8F, 1.3F);
    }

    // ------------------------------------------------------------------------------------------------------ the ticks

    /** Each tick of a player with the kit: the burst, Parasite, the web, the knight, the cage, the sky steps, Self-Surgery. */
    static void tick(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        Vec3 stands = player.m_20182_();
        if (s.stood != null) {
            Vec3 step = stands.m_82546_(s.stood);
            s.going = step.m_82556_() > 9.0 ? Vec3.f_82478_ : step; // (a teleport is no step)
        }
        s.stood = stands;
        if (s.useSince >= 0 && now - s.useSince >= TAP && s.sent < BURST_MOST && now >= s.nextBullet) {
            if (s.sent == 1) {
                animate(player, "ito_burst");
            }
            s.nextBullet = now + BURST_EVERY;
            shoot(player, s);
        }
        if (s.held != null) {
            parasiteTick(player, s, now);
        }
        if (s.webUntil >= 0) {
            webTick(player, s, now);
        }
        if (s.heatSince >= 0 && now - s.heatSince >= HEAT_MOST) {
            heatFire(player, s); // held its longest: it goes by itself
        }
        if (s.cageSince >= 0 && now - s.cageSince >= CAGE_HOLD_MOST) {
            cageCast(player, s);
        }
        if (s.knight != null && !s.knight.m_6084_()) {
            s.knight = null;
        }
        if (s.cageUntil >= 0) {
            cageTick(player, s, now);
        }
        if (s.skyUntil >= 0) {
            skyTick(player, s, now);
        } else if (s.skyFall) {
            player.f_19789_ = 0.0F; // the strings let go in the air: no fall damage for that drop
            s.skyFall = !player.m_20096_() && !player.m_20069_();
        }
        surgery(player, s, now);
    }

    static void forget(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        release(player, s);
        webEnd(player, s);
        skyEnd(player, s);
        if (s.heatSince >= 0) {
            s.heatSince = -1;
            fx(player, OVERHEAT, s.heatSeed, chest(player), Vec3.f_82478_, HEAT_DROP, 0, 0, 0);
        }
        if (s.cageSince >= 0) {
            s.cageSince = -1;
            fx(player, CAGE, 0, player.m_20182_(), Vec3.f_82478_, CAGE_STANDING, 0, 0, 0);
        }
        if (s.knight != null && s.knight.m_6084_()) {
            knightBurst(player, s.knight);
        }
        cageEnd(player, s);
        if (s.sixteen != null) {
            s.sixteen.off();
        }
        STATES.remove(player.m_20148_());
    }

    /** The server stopping (before the save): every caught shot given back its fall, everything dropped. */
    static void clear() {
        for (State s : STATES.values()) {
            if (s.knight != null && s.knight.m_6084_()) {
                s.knight.m_146870_(); // never saved: a knight without its weaver unravels
            }
            for (Projectile shot : s.caught) {
                if (shot.m_6084_()) {
                    Borrowed.weightBack(shot);
                }
            }
            s.caught.clear();
        }
        STATES.clear();
        LIVE.clear();
        HEARD.clear();
        BOLTS.clear();
    }

    /** The world's tick: the bullets in flight, the waves and everything timed. */
    @SubscribeEvent
    public static void itoTick(TickEvent.LevelTickEvent event) {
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
                com.hexhaki.piece.Guard.failed(failure, "ItoMoves.itoTick");
                done = true;
            }
            if (done) {
                LIVE.remove(live);
            }
        }
    }
}
