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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fx.Impact;
import com.hexhaki.piece.PieceConfig;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.jiki.JikiSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import static com.hexhaki.piece.jiki.ForgeClock.*;

/**
 * The Jiki Jiki no Mi on the server. Saw Barrage: three saws out of the split palm, each bending toward the foe nearest its line, biting into what
 * stops it, drawn home to the arm and cutting again on its way (pressed again, all at once). Scrap Dynamo: a ball of scrap thrown down that
 * unfolds into a field dragging foes to its middle and striking them; at its end, or pressed again, it is drawn in and goes off. Rocket
 * Fist: the fist flown through everything ahead and drawn home; pressed again, it shuts on whoever is by it and brings them along. Rocket
 * Boots: flight, the arm free for the other moves. Damned Punk: held, a cannon; let go, its beam and its blast. Magnetism, the passive, turns
 * shots back at their shooters and pushes off anyone holding metal close.
 * <p>
 * Times, ranges and cooldowns are jiki/ForgeClock's; the effects travel as S2CUoFx kinds 920 to 938 to client/jiki/JikiFx. With Ryou and the
 * Conqueror's Haki on, every move throws the Conqueror's lightning (visual only), out of a blast where a move ends in one.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class JikiMoves {
    static final Vec3 NONE = new Vec3(0, 0, 0);
    static final Vec3 UP = new Vec3(0, 1, 0);
    static final Map<UUID, State> all = WorldMemory.of(new HashMap<>());
    static final Map<Projectile, Boolean> bounced = WorldMemory.of(new WeakHashMap<>());

    /** A saw's cut going out, and coming home; what bleeds after. */
    static final float SAW_CUT = 5.0F;
    static final float SAW_BACK = 3.0F;
    static final float BLEED = 1.35F;
    /** How near its line a foe must be for a saw to bend to them (the cosine off it), and how far. */
    static final double SAW_CONE = 0.94;
    static final double SAW_SEEK = 24.0;
    /** The dynamo: what a pulse does, what its blast does and how far that goes; how hard it drags (blocks a tick, more on whoever wears or holds metal). */
    static final float ZAP = 2.4F;
    static final float CRUSHED = 9.0F;
    static final double CRUSH_REACH = 5.5;
    static final double DRAG = 0.055;
    static final double DRAG_METAL = 0.1;
    /** The fist: out, home; how near it somebody must be to be caught in it. */
    static final float FIST_BLOW = 15.0F;
    static final float FIST_BACK = 5.0F;
    static final double FIST_WIDE = 1.02;
    static final double FIST_CATCH = 2.6;
    /** The cannon's mouth on its wearer (jiki/ScrapArt.mouth at the recoil's start): right of the shoulder line, and ahead. */
    static final double MOUTH_SIDE = 0.868;
    static final double MOUTH_AHEAD = 2.6;
    /** How often the rock rumbles under the beam (ticks), so its explosion stays the one great sound. */
    static final int RUMBLE = 24;

    private static int seeds;

    private JikiMoves() {
    }

    static final class State {
        final ServerLevel level;
        int mode;
        long start;
        long last = -1;
        /** In flight on the boots until {@code flightEnd}; the speed it had before, and whether that flight was its own. */
        boolean flying;
        long flightEnd;
        boolean own;
        float speed;
        /** A clip outside a gesture (iron called home, taken in again) is over then; the saws of this throw have been held an arm out for. */
        long called;
        boolean caught;
        /** Damned Punk let go before the cannon was up. */
        boolean queued;
        Vec3 aim;
        Vec3 anchor;
        Vec3 muzzle;
        Vec3 landing;
        /** The fist: where it is, how far it flies (its whole range, or to the hull in its way), on its way home, holding on, when it is home. */
        Vec3 fist;
        double range = FIST_RANGE;
        boolean home;
        boolean held;
        long since;
        long joined;
        /** Damned Punk: its strength, how long its beam fires (ticks), and when the rock last rumbled under it. */
        double power;
        int lasts;
        int rumbled;
        final Set<Integer> struck = new HashSet<>();
        final List<Saw> saws = new ArrayList<>();
        final Map<LivingEntity, Long> bleed = new HashMap<>();
        Dynamo dynamo;

        State(ServerPlayer player) {
            this.level = (ServerLevel) player.m_9236_();
        }
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    static State state(ServerPlayer player) {
        return all.computeIfAbsent(player.m_20148_(), k -> new State(player));
    }

    static boolean ok(ServerPlayer player) {
        return player.m_6084_() && !player.m_5833_() && !player.m_213877_() && !Powers.off(player) && FruitData.owns(player) && FruitData.fruit(player) == Fruit.JIKI
            && !com.hexhaki.piece.FruitSea.under(player);
    }

    static void send(ServerPlayer player, int kind, int id, Vec3 at, Vec3 way, double size, int life) {
        send(player, kind, id, at, way, size, life, 0.0, 0.0);
    }

    /** As above, with {@code what}: which part of the effect this is ({@link com.hexhaki.piece.jiki.ForgeClock#OUT}), or how much ground is torn out; {@code more}: whom it is after. */
    static void send(ServerPlayer player, int kind, int id, Vec3 at, Vec3 way, double size, int life, double what, double more) {
        PieceNetwork.around(player, new S2CUoFx(kind, id, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) way.f_82479_, (float) way.f_82480_, (float) way.f_82481_, (float) what,
            (float) more, 0, (float) size, life));
    }

    /** Whether a move may break the ground here (the server's terrain setting; server/Craters keeps to the game's own rules). */
    static boolean terrain() {
        return PieceConfig.get(PieceConfig.TERRAIN, true);
    }

    static void sound(ServerPlayer player, Vec3 at, String name) {
        sound(player, at, name, 0.9F, 1.0F);
    }

    /** A sound heard {@code 16 x volume} blocks round (a blast far down the beam reaches the one who fired it). */
    static void sound(ServerPlayer player, Vec3 at, String name, float volume, float pitch) {
        PikaMoves.sound(player, at, name, volume, pitch);
    }

    static void push(LivingEntity body, Vec3 motion) {
        if (BossGuard.immovable(body)) {
            return;
        }
        body.m_20256_(motion);
        body.f_19864_ = true;
    }

    static Vec3 right(Vec3 way) {
        Vec3 side = way.m_82537_(UP);
        return side.m_82556_() < 1.0E-8 ? new Vec3(-1, 0, 0) : side.m_82541_();
    }

    static double[] vec(Vec3 v) {
        return new double[] {v.f_82479_, v.f_82480_, v.f_82481_};
    }

    static Vec3 vec(double[] v) {
        return new Vec3(v[0], v[1], v[2]);
    }

    /** A place on the arm held out along {@code way}: {@code side} right of the shoulder line, {@code ahead} of it. */
    static Vec3 mount(ServerPlayer player, Vec3 way, double side, double ahead) {
        return player.m_20182_().m_82520_(0.0, 1.375, 0.0).m_82549_(right(way).m_82490_(side)).m_82549_(way.m_82490_(ahead));
    }

    static void animate(ServerPlayer player, String clip) {
        PikaMoves.animate(player, clip);
    }

    /** A gesture begun: the body turned to the look, its clip, what every client draws of it for {@code ticks}. */
    static void pose(ServerPlayer player, State s, int mode, String clip, int ticks, int id) {
        s.mode = mode;
        s.start = now(player);
        s.called = 0;
        s.aim = player.m_20154_().m_82541_();
        s.struck.clear();
        animate(player, clip);
        send(player, mode, id, player.m_20182_(), s.aim, 1.0, ticks);
    }

    /** A gesture over: the arm at rest, or held back again on the boots' flight. */
    static void idle(ServerPlayer player, State s) {
        s.mode = IDLE;
        if (s.flying) {
            animate(player, "scrap_boots");
        }
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    static void input(ServerPlayer player, int kind, int key) {
        if (!ok(player)) {
            end(player);
            return;
        }
        State s = state(player);
        long now = now(player);
        List<FruitMove> moves = JikiKit.MOVES;
        if (s.mode == FORM && kind == 1 && key == JikiKit.PUNK.slot()) {
            s.queued = true;
            if (now - s.start >= UNFOLD) {
                fire(player, s, now - s.start);
            }
            return;
        }
        // the attack and use buttons are the game's own (client/PieceHooks.fruitMouseActive): the punch is a plain punch
        if (kind != 0) {
            return;
        }
        if (key == JikiKit.SAWS.slot() && again(player, s)) {
            return;
        }
        if (key == JikiKit.DYNAMO.slot() && s.dynamo != null && s.dynamo.up(now)) {
            if (s.dynamo.crush < 0) {
                call(player, s, "jiki_crush");
                s.dynamo.crush(player, now);
            }
            return;
        }
        if (key == JikiKit.FIST.slot() && s.mode == LAUNCH) {
            if (s.fist != null && !s.home) {
                s.held = true;
                homeward(player, s, now);
                animate(player, "jiki_grab");
            }
            return;
        }
        if (key == JikiKit.BOOTS.slot() && s.flying) {
            if (now > s.flightEnd - FLIGHT + 4 && s.mode != FORM && s.mode != FIRE) {
                land(player, s);
            }
            return;
        }
        if (s.mode != IDLE || player.m_20159_()) {
            return;
        }
        for (int i = 0; i < 5; i++) {
            FruitMove move = moves.get(i);
            if (key != move.slot()) {
                continue;
            }
            if (!FruitData.unlocked(player, move) || !PikaMoves.ready(player, move)) {
                return;
            }
            s.queued = false;
            switch (i) {
                case 0 -> {
                    s.caught = false;
                    pose(player, s, OPEN, "jiki_open", OPEN_TICKS, 0);
                }
                case 1 -> {
                    s.landing = MaguMoves.ground(s.level, PikaMoves.point(player, 24.0), 1.25, 28.0);
                    if (s.landing == null) {
                        return;
                    }
                    pose(player, s, THROW, "jiki_lob", THROW_TICKS, 0);
                }
                case 2 -> {
                    s.fist = null;
                    s.home = false;
                    s.held = false;
                    s.joined = 0;
                    pose(player, s, LAUNCH, "jiki_punch", FIST_AT + FIST + FIST_LOST + JOINED, 0);
                }
                case 3 -> lift(player, s);
                default -> {
                    pose(player, s, FORM, "scrap_form", HOLD + 2, 0);
                    return; // (its charge is heard on every client: client/jiki/JikiFx)
                }
            }
            PikaMoves.cool(player, move, COOLDOWN[i]);
            return;
        }
    }

    /** The arm flung out and pulled back to call iron: only where no other gesture is in the way. */
    static void call(ServerPlayer player, State s, String clip) {
        if (s.mode == IDLE) {
            animate(player, clip);
            s.called = now(player) + 18;
        }
        sound(player, player.m_20182_().m_82520_(0.0, 1.2, 0.0), JikiSounds.CALL);
    }

    /** The arm held out for the saws as the first of them is nearly home, where it is free to; and held back on the boots again once a clip like that is over. */
    static void takeIn(ServerPlayer player, State s, long now) {
        if (s.called != 0 && now >= s.called) {
            s.called = 0;
            if (s.mode == IDLE) {
                idle(player, s);
            }
        }
        if (s.caught || s.mode != IDLE || s.called != 0) {
            return;
        }
        for (Saw saw : s.saws) {
            if (saw.what == HOME && saw.at.m_82557_(player.m_20182_()) < 100.0) {
                s.caught = true;
                s.called = now + 20;
                animate(player, "jiki_catch");
                return;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ Z: Saw Barrage

    /** Saws out and not yet on their way home: called home, all at once. */
    static boolean again(ServerPlayer player, State s) {
        boolean out = false;
        for (Saw saw : s.saws) {
            if (saw.what != HOME) {
                out = true;
                saw.home(player);
            }
        }
        if (out) {
            call(player, s, "jiki_call");
        }
        return out;
    }

    /** Whom something sent from {@code from} along {@code way} goes after: the foe nearest its line ahead, no further off it than {@code cone}; or null. */
    static LivingEntity after(ServerPlayer player, Vec3 from, Vec3 way, double range, double cone) {
        return HoroMoves.after(player, from, way, range, cone);
    }

    static final class Saw {
        final int id = ++seeds;
        final LivingEntity after;
        Vec3 at;
        Vec3 way;
        int what = OUT;
        int age;
        double gone;
        final Set<Integer> cut = new HashSet<>();

        Saw(ServerPlayer player, Vec3 at, Vec3 way, int index) {
            this.at = at;
            this.way = way;
            this.after = JikiMoves.after(player, at, way, SAW_SEEK, SAW_CONE);
            JikiMoves.send(player, SAW, this.id, at, way, 1.0, index, OUT, this.after == null ? -1 : this.after.m_19879_());
        }

        void home(ServerPlayer player) {
            this.what = HOME;
            this.age = 0;
            this.cut.clear();
            JikiMoves.send(player, SAW, this.id, this.at, this.way, 1.0, 0, HOME, -1);
        }

        /** One tick on; true once it is back on the arm, or lost. */
        boolean tick(ServerPlayer player, State s, long now) {
            this.age++;
            if (this.what == STOPPED) {
                if (this.age >= BITE) {
                    this.home(player);
                }
                return false;
            }
            Vec3 from = this.at;
            if (this.what == HOME) {
                Vec3 hand = mount(player, player.m_20154_(), 0.41, 0.6).m_82546_(this.at);
                double far = hand.m_82553_();
                if (far < SAW_HOME + 0.4 || this.age > 60) {
                    if (this.age <= 60) {
                        sound(player, player.m_20182_().m_82520_(0.0, 1.2, 0.0), JikiSounds.JOIN, 0.5F, 1.35F);
                    }
                    JikiMoves.send(player, SAW, this.id, this.at, this.way, 1.0, 0, GONE, -1);
                    return true;
                }
                this.way = hand.m_82490_(1.0 / far);
                this.at = this.at.m_82549_(this.way.m_82490_(SAW_HOME));
            } else {
                if (this.after != null && this.after.m_6084_()) {
                    Vec3 to = StyleCombat.middle(this.after).m_82546_(this.at);
                    if (to.m_82526_(this.way) > 0.0) {
                        this.way = vec(turn(vec(this.way), vec(to.m_82541_()), SAW_TURN));
                    }
                }
                Vec3 next = this.at.m_82549_(this.way.m_82490_(SAW_SPEED));
                BlockHitResult wall = Hulls.clip(player.m_9236_(), this.at, next, player);
                this.gone += SAW_SPEED;
                if (wall.m_6662_() == HitResult.Type.BLOCK) {
                    this.at = wall.m_82450_().m_82549_(this.way.m_82490_(-0.25));
                    this.what = STOPPED;
                    this.age = 0;
                    JikiMoves.send(player, SAW, this.id, this.at, this.way, 1.0, BITE, STOPPED, -1);
                    sound(player, this.at, JikiSounds.BITE, 0.7F, 0.95F + 0.05F * (this.id % 3));
                } else {
                    this.at = next;
                    if (this.gone >= SAW_RANGE) {
                        this.home(player);
                    }
                }
            }
            float blow = this.what == HOME ? SAW_BACK : SAW_CUT;
            ShipStrikes.line(player, from, this.at, 0.6, blow); // the saw into a hull
            for (LivingEntity body : PikaMoves.crossed(player, from, this.at, 0.65)) {
                if (this.cut.add(body.m_19879_()) && MaguMoves.hurt(player, body, blow)) {
                    s.bleed.put(body, now + 60);
                    Vec3 middle = StyleCombat.middle(body);
                    JikiMoves.send(player, CUT, body.m_19879_(), middle, this.way, 1.0, 11);
                    sound(player, middle, JikiSounds.CUT, 0.8F, 0.95F + 0.05F * (this.id % 3));
                    ItoMoves.lightning(player, middle); // the Conqueror's lightning where the saw cuts
                }
            }
            return false;
        }
    }

    /** What the saws cut bleeds for three seconds. */
    static void bleeding(ServerPlayer player, State s, long now) {
        Iterator<Map.Entry<LivingEntity, Long>> it = s.bleed.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<LivingEntity, Long> e = it.next();
            LivingEntity body = e.getKey();
            long left = e.getValue() - now;
            if (left < 0 || body.m_9236_() != s.level || !body.m_6084_()) {
                it.remove();
                continue;
            }
            if (left < 60 && left % 15 == 0 && com.hexhaki.fruit.FruitUtil.foe(player, body)) {
                MaguMoves.hurt(player, body, BLEED);
            }
            if (left == 0) {
                it.remove();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ X: Scrap Dynamo

    /** The scrap thrown down: in the air until {@code lands}, then the field; {@code crush}: when it goes off, once it is being drawn in. */
    static final class Dynamo {
        final int id = ++seeds;
        final Vec3 foot;
        final long lands;
        long crush = -1;

        Dynamo(Vec3 foot, long lands) {
            this.foot = foot;
            this.lands = lands;
        }

        boolean up(long now) {
            return now >= this.lands + 4;
        }

        Vec3 core() {
            return this.foot.m_82520_(0.0, com.hexhaki.piece.jiki.Magnet.CORE, 0.0);
        }

        void crush(ServerPlayer player, long now) {
            this.crush = now + CRUSH;
            send(player, PIT, this.id, this.foot, UP, FIELD, CRUSH, STOPPED, -1);
            sound(player, this.core(), JikiSounds.CRUSH, 1.4F, 1.0F);
        }

        /** One tick of it; true once it is gone. */
        boolean tick(ServerPlayer player, State s, long now) {
            long t = now - this.lands;
            if (t < 0) {
                return false;
            }
            Vec3 core = this.core();
            if (t == 0) {
                send(player, PIT, this.id, this.foot, UP, FIELD, ZONE + CRUSH + 4, OUT, -1);
                sound(player, this.foot, JikiSounds.FIELD, 1.2F, 1.0F);
                Impact.quake(s.level, this.foot, 10, 0.25F, 5);
                ConquerorAura.mixed(player, core, 2.0, 5, -1.0); // the Conqueror's lightning out of the scrap as it lands
            }
            if (this.crush < 0 && t >= ZONE) {
                this.crush(player, now); // its time is over: it goes off by itself
            }
            List<LivingEntity> near = PikaMoves.foes(player, core, FIELD + 1.0);
            for (LivingEntity body : near) {
                drag(body, core, this.crush >= 0 ? 0.34 : metalled(body) ? DRAG_METAL : DRAG, this.crush >= 0 ? 1.0 : 0.34);
            }
            if (this.crush >= 0) {
                if (now >= this.crush) {
                    this.off(player, s, core);
                    return true;
                }
                return false;
            }
            if (t % 20 == 10) {
                ConquerorAura.mixed(player, core, FIELD * 0.8, 4, -1.0); // and over the charged field
            }
            if (t % PULSE == 0 && t > 0) {
                ShipStrikes.sphere(player, this.foot, FIELD, ZAP); // the charged field on a hull over it
                int shown = 0;
                for (LivingEntity body : near) {
                    Vec3 off = body.m_20182_().m_82546_(this.foot);
                    if (Math.abs(off.f_82480_) < 3.0 && Math.hypot(off.f_82479_, off.f_82481_) <= FIELD && MaguMoves.hurt(player, body, ZAP) && shown++ < 8) {
                        Vec3 middle = StyleCombat.middle(body);
                        send(player, CUT, body.m_19879_(), core, middle.m_82546_(core), 1.0, 8, STOPPED, -1);
                    }
                }
                sound(player, core, JikiSounds.PULSE, shown > 0 ? 0.9F : 0.55F, 0.95F + 0.05F * (t / PULSE % 3));
            }
            return false;
        }

        /** Drawn in, and off: everybody in reach hurt and thrown out. */
        void off(ServerPlayer player, State s, Vec3 core) {
            send(player, PIT, this.id, core, UP, CRUSH_REACH * 0.8, 0, GONE, -1);
            sound(player, core, JikiSounds.BLAST, 2.2F, 1.0F);
            Impact.quake(s.level, core, 26, 0.7F, 12);
            ConquerorAura.exploded(player, s.level, core, CRUSH_REACH); // the Conqueror's lightning thrown out of the blast
            ShipStrikes.sphere(player, core, CRUSH_REACH, CRUSHED);
            for (LivingEntity body : PikaMoves.foes(player, core, CRUSH_REACH)) {
                Vec3 way = StyleCombat.middle(body).m_82546_(core);
                if (MaguMoves.hurt(player, body, (float) (CRUSHED * (1.0 - 0.4 * clamp(way.m_82553_() / CRUSH_REACH))))) {
                    Vec3 flat = new Vec3(way.f_82479_, 0.0, way.f_82481_);
                    push(body, (flat.m_82556_() < 1.0E-4 ? MaguMoves.flat(player) : flat.m_82541_()).m_82490_(0.95).m_82520_(0.0, 0.42, 0.0));
                }
            }
        }
    }

    /** {@code body} drawn along the ground toward {@code core}, {@code pull} faster each tick up to {@code most}; let be once it is there. */
    static void drag(LivingEntity body, Vec3 core, double pull, double most) {
        Vec3 to = core.m_82546_(StyleCombat.middle(body));
        double far = Math.hypot(to.f_82479_, to.f_82481_);
        if (far < 1.1 || BossGuard.immovable(body)) {
            return;
        }
        Vec3 motion = body.m_20184_();
        double x = motion.f_82479_ + to.f_82479_ / far * pull;
        double z = motion.f_82481_ + to.f_82481_ / far * pull;
        double fast = Math.hypot(x, z);
        double least = Math.max(most, Math.hypot(motion.f_82479_, motion.f_82481_)); // (never slowing what flies faster of itself)
        double k = fast > least ? least / fast : 1.0;
        push(body, new Vec3(x * k, motion.f_82480_, z * k));
    }

    // ------------------------------------------------------------------------------------------------------ C: Rocket Fist

    static void fist(ServerPlayer player, State s, int age, long now) {
        if (age == FIST_AT) {
            s.fist = mount(player, s.aim, 0.41, 0.8);
            // a hull in its way stops it, as a wall of rock would not: it flies as far as her side
            Vec3 met = Hulls.first(s.level, player, s.fist, s.fist.m_82549_(s.aim.m_82490_(FIST_RANGE)), 0.6);
            s.range = met == null ? FIST_RANGE : Math.max(1.0, met.m_82554_(s.fist));
            s.muzzle = s.fist;
            send(player, ROCKET, 0, s.fist, s.aim, s.range, FIST, OUT, -1);
            sound(player, s.fist, JikiSounds.FIST, 1.3F, 1.0F);
            Impact.quake(s.level, s.fist, 8, 0.3F, 5);
            ConquerorAura.mixed(player, s.fist, 1.4, 4, -1.4); // the Conqueror's lightning out of the launch
        }
        if (s.fist == null) {
            return;
        }
        if (!s.home) {
            Vec3 next = s.muzzle.m_82549_(s.aim.m_82490_(Math.min(FIST, age - FIST_AT + 1) * s.range / FIST));
            ShipStrikes.line(player, s.fist, next, FIST_WIDE, FIST_BLOW); // the fist into a hull
            for (LivingEntity body : PikaMoves.crossed(player, s.fist, next, FIST_WIDE)) {
                if (s.struck.add(body.m_19879_()) && MaguMoves.hurt(player, body, FIST_BLOW)) {
                    push(body, s.aim.m_82490_(1.15).m_82520_(0.0, 0.22, 0.0));
                    slam(player, body, s.aim, 1.0);
                }
            }
            s.fist = next;
            if (age - FIST_AT >= FIST) {
                homeward(player, s, now);
            }
            return;
        }
        if (s.joined > 0) {
            if (now >= s.joined + JOINED) {
                idle(player, s);
            }
            return;
        }
        Vec3 hand = mount(player, player.m_20154_(), 0.41, 0.6);
        Vec3 way = hand.m_82546_(s.fist);
        double far = way.m_82553_();
        Vec3 from = s.fist;
        s.fist = far <= FIST_HOME ? hand : s.fist.m_82549_(way.m_82490_(FIST_HOME / far));
        for (LivingEntity body : PikaMoves.crossed(player, from, s.fist, s.held ? 1.5 : FIST_WIDE)) {
            if (s.struck.add(body.m_19879_()) && MaguMoves.hurt(player, body, FIST_BACK)) {
                slam(player, body, way.m_82490_(1.0 / Math.max(1.0E-6, far)), 0.6);
            }
            if (s.held && far > 3.4 && !BossGuard.immovable(body)) {
                // shut in the fist: brought along, set down before the one it belongs to
                Vec3 to = s.fist.m_82546_(StyleCombat.middle(body));
                push(body, way.m_82490_(Math.min(FIST_HOME, far) / far).m_82549_(to.m_82490_(0.35)));
                body.f_19789_ = 0.0F;
            }
        }
        if (far <= FIST_HOME || now - s.since >= FIST_LOST) {
            s.joined = now;
            sound(player, player.m_20182_().m_82520_(0.0, 1.2, 0.0), JikiSounds.JOIN, 1.0F, 1.0F);
            animate(player, "jiki_join");
            send(player, ROCKET, 0, hand, player.m_20154_(), 0.0, JOINED, GONE, -1);
        }
    }

    /** The fist turned home; {@code held}: whoever is by it goes with it. */
    static void homeward(ServerPlayer player, State s, long now) {
        s.home = true;
        s.since = now;
        s.struck.clear();
        if (s.held) {
            for (LivingEntity body : PikaMoves.foes(player, s.fist, FIST_CATCH)) {
                Vec3 to = s.fist.m_82546_(StyleCombat.middle(body));
                push(body, to.m_82490_(0.5));
            }
        }
        send(player, ROCKET, 0, s.fist, s.aim, 1.0, FIST_LOST, s.held ? STOPPED : HOME, -1);
        sound(player, s.fist, JikiSounds.CALL, 0.9F, s.held ? 0.85F : 1.0F);
    }

    static void slam(ServerPlayer player, LivingEntity body, Vec3 way, double size) {
        Vec3 middle = StyleCombat.middle(body);
        send(player, IRON, body.m_19879_(), middle, way, size, 14);
        sound(player, middle, JikiSounds.SLAM, (float) (0.6 + 0.5 * size), size < 1.0 ? 1.15F : 1.0F);
        ItoMoves.lightning(player, middle); // the Conqueror's lightning where the fist lands
    }

    // ------------------------------------------------------------------------------------------------------ V: Rocket Boots

    static void lift(ServerPlayer player, State s) {
        s.flying = true;
        s.start = now(player);
        s.flightEnd = s.start + FLIGHT;
        var abilities = player.m_150110_();
        s.speed = abilities.m_35942_();
        s.own = FlightBack.own(player);
        var tag = player.getPersistentData();
        tag.m_128379_("jiki_flying", true);
        tag.m_128379_("jiki_own", s.own);
        tag.m_128350_("jiki_speed", s.speed);
        abilities.f_35936_ = true;
        abilities.f_35935_ = true;
        abilities.m_35943_(0.091F);
        player.m_6885_();
        push(player, player.m_20184_().m_82520_(0.0, 0.42, 0.0));
        animate(player, "scrap_boots"); // the flight's own pose, looped until the boots land
        send(player, BOOTS, 0, player.m_20182_(), player.m_20154_(), 1.0, FLIGHT + 10);
        sound(player, player.m_20182_(), JikiSounds.BOOTS, 1.1F, 1.0F);
        ConquerorAura.mixed(player, player.m_20182_().m_82520_(0.0, 0.2, 0.0), 1.6, 5, -0.2); // the Conqueror's lightning out of the ignition
    }

    static void land(ServerPlayer player, State s) {
        if (!s.flying) {
            return;
        }
        s.flying = false;
        FlightBack.giveBack(player, s.own, s.speed);
        player.getPersistentData().m_128473_("jiki_flying");
        send(player, BOOTS, 0, player.m_20182_(), NONE, 0.0, 0);
        if (s.mode == IDLE) {
            animate(player, "scrap_rest");
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            var tag = player.getPersistentData();
            if (tag.m_128471_("jiki_flying")) {
                FlightBack.giveBack(player, tag.m_128471_("jiki_own"), tag.m_128457_("jiki_speed"));
                tag.m_128473_("jiki_flying");
            }
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            end(player);
        }
    }

    // ------------------------------------------------------------------------------------------------------ Magnetism

    private static final String[] METAL = {"sword", "katana", "kanabo", "mace", "yoru", "gryphon", "saber", "sabre", "cutlass", "blade", "trident", "rapier", "naginata", "halberd", "dagger", "scythe", "iron_axe", "golden_axe", "netherite_axe", "metal_axe", "bisento"};

    static boolean metal(String key) {
        if (key.contains("wooden_") || key.contains("stone_") || key.contains("bamboo_")) {
            return false;
        }
        for (String part : METAL) {
            if (key.contains(part)) {
                return true;
            }
        }
        return false;
    }

    static boolean metal(ItemStack stack) {
        return !stack.m_41619_() && metal(String.valueOf(ForgeRegistries.ITEMS.getKey(stack.m_41720_())));
    }

    /** Armour of metal: what the dynamo drags harder at. */
    static boolean plated(String key) {
        return key.contains("iron_") || key.contains("golden_") || key.contains("chainmail_") || key.contains("netherite_") || key.contains("steel");
    }

    /** Whether {@code body} holds metal or wears it on the chest. */
    static boolean metalled(LivingEntity body) {
        ItemStack chest = body.m_6844_(EquipmentSlot.CHEST);
        return metal(body.m_21205_()) || metal(body.m_21206_()) || !chest.m_41619_() && plated(String.valueOf(ForgeRegistries.ITEMS.getKey(chest.m_41720_())));
    }

    static boolean bullet(String id) {
        return id.contains("bullet") || id.endsWith(":musket_ball") || id.endsWith(":lead_shot") || id.endsWith(":pellet") || id.endsWith(":slug");
    }

    static void magnet(ServerPlayer player, State s, long now) {
        Vec3 center = player.m_20182_().m_82520_(0.0, 1.0, 0.0);
        AABB box = new AABB(center.f_82479_ - 8, center.f_82480_ - 8, center.f_82481_ - 8, center.f_82479_ + 8, center.f_82480_ + 8, center.f_82481_ + 8);
        for (Projectile shot : s.level.m_6443_(Projectile.class, box, x -> x.m_6084_())) {
            Entity owner = shot.m_19749_();
            if (owner == null || owner == player || owner.m_9236_() != s.level || !owner.m_6084_() || bounced.containsKey(shot)) {
                continue;
            }
            if (!bullet(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(shot.m_6095_())))) {
                continue;
            }
            Vec3 at = shot.m_20182_();
            Vec3 fast = shot.m_20184_();
            Vec3 to = center.m_82546_(at);
            double ahead = fast.m_82526_(to);
            if (ahead <= 0.0 || to.m_82546_(fast.m_82490_(clamp(ahead / Math.max(0.0001, fast.m_82556_())))).m_82556_() > 6.25) {
                continue;
            }
            Vec3 way = owner.m_20182_().m_82520_(0.0, owner.m_20206_() * 0.63, 0.0).m_82546_(at).m_82541_();
            bounced.put(shot, true);
            shot.m_5602_(player);
            shot.m_20256_(way.m_82490_(Math.max(0.72, fast.m_82553_())));
            shot.f_19864_ = true;
            turned(player, at, way);
        }
        if (now % 6 != 0) {
            return;
        }
        for (LivingEntity body : PikaMoves.foes(player, center, 3.8)) {
            if (!metal(body.m_21205_()) && !metal(body.m_21206_())) {
                continue;
            }
            Vec3 off = body.m_20182_().m_82546_(player.m_20182_());
            if (off.m_82556_() > 3.8 * 3.8 || BossGuard.immovable(body) || s.held) {
                continue;
            }
            Vec3 way = new Vec3(off.f_82479_, 0.0, off.f_82481_).m_82541_();
            if (way.m_82556_() < 0.01) {
                way = MaguMoves.flat(player);
            }
            push(body, way.m_82490_(0.63).m_82520_(0.0, Math.max(0.08, body.m_20184_().f_82480_), 0.0));
            send(player, SHIELD, body.m_19879_(), StyleCombat.middle(body), way, 1.0, 10);
        }
    }

    /** A shot sent back from {@code at} along {@code way}: seen and heard. */
    static void turned(ServerPlayer player, Vec3 at, Vec3 way) {
        send(player, SHIELD, 0, at, way, 1.0, 10);
        sound(player, at, JikiSounds.RETURN);
    }

    // ------------------------------------------------------------------------------------------------------ B: Damned Punk

    static void fire(ServerPlayer player, State s, long held) {
        if (!PikaMoves.ready(player, JikiKit.PUNK)) {
            end(player);
            return;
        }
        PikaMoves.cool(player, JikiKit.PUNK, COOLDOWN[4]);
        // the longer it was held the longer the beam fires before it explodes
        s.power = power(held);
        s.lasts = lasts(held);
        s.rumbled = -RUMBLE;
        s.anchor = player.m_20182_();
        pose(player, s, FIRE, "scrap_fire", s.lasts, 0);
        s.muzzle = mount(player, s.aim, MOUTH_SIDE, MOUTH_AHEAD);
        send(player, FLASH, 0, s.muzzle, s.aim, s.power, s.lasts); // and its roar with it, for as long as it lasts (client/jiki/JikiFx)
        Impact.quake(s.level, s.muzzle, 12, 0.35F, 6); // the recoil
        push(player, NONE);
        player.f_19789_ = 0.0F;
    }

    /** How far the beam reaches along {@code way} from {@code from} before a block stops it. */
    static double reach(ServerPlayer player, Vec3 from, Vec3 way) {
        BlockHitResult hit = Hulls.clip(player.m_9236_(), from, from.m_82549_(way.m_82490_(RANGE)), player);
        return hit.m_6662_() == HitResult.Type.BLOCK ? hit.m_82450_().m_82554_(from) : RANGE;
    }

    static void channel(ServerPlayer player, State s, int age) {
        // the beam swings after the look one step a tick (ForgeClock.turn: every client draws the same steps), from the barrel's mouth
        s.aim = vec(turn(vec(s.aim), vec(player.m_20154_()), TURN));
        s.muzzle = mount(player, s.aim, MOUTH_SIDE, MOUTH_AHEAD);
        double reach = reach(player, s.muzzle, s.aim);
        if (age >= s.lasts) {
            s.mode = RETURN;
            s.start = now(player);
            animate(player, "scrap_fold");
            Vec3 end = s.muzzle.m_82549_(s.aim.m_82490_(Math.max(0.0, reach - 0.3)));
            double r = 4.0 + 3.0 * s.power;
            // the blast tears the ground out round it (grown back as every crater is) and every client throws the torn blocks
            double crater = terrain() ? CRATER + CRATER_GROWTH * s.power : 0.0;
            send(player, BURST, ++seeds, end, s.aim, r, 48, crater, -1);
            if (crater > 0.0) {
                Craters.open(s.level, player, end, crater);
            }
            sound(player, end, JikiSounds.BURST, 8.0F, 1.0F); // by far the loudest thing the fruit does, heard 128 blocks round
            // the floor rocked under the blast: every screen far round it shaken hard, then a long aftershock
            Impact.quake(s.level, end, 64 + 40 * s.power, (float) (1.45 + 0.55 * s.power), 34);
            Impact.quake(s.level, s.anchor, 24, (float) (0.9 + 0.3 * s.power), 20);
            ConquerorAura.exploded(player, s.level, end, r); // the Conqueror's lightning thrown outward from the blast, not the beam
            ShipStrikes.sphere(player, end, r, (float) (13 + 17 * s.power)); // the hulls in the blast
            send(player, RETURN, 0, s.anchor, s.aim, 1.0, RECOVER);
            for (LivingEntity body : PikaMoves.foes(player, end, r)) {
                Vec3 way = StyleCombat.middle(body).m_82546_(end);
                if (MaguMoves.hurt(player, body, (float) ((13 + 17 * s.power) * (1.0 - 0.45 * clamp(way.m_82553_() / r))))) {
                    body.m_20254_(5);
                    push(body, way.m_82541_().m_82490_(1.24).m_82520_(0.0, 0.51, 0.0));
                }
            }
            return;
        }
        if (player.m_20182_().m_82546_(s.anchor).m_82556_() > 0.0004) {
            player.m_6021_(s.anchor.f_82479_, s.anchor.f_82480_, s.anchor.f_82481_);
        }
        push(player, NONE);
        player.f_19789_ = 0.0F;
        Vec3 end = s.muzzle.m_82549_(s.aim.m_82490_(Math.min(beam(age), reach)));
        // the beam rumbles the whole time it fires, and where a block stops it, it eats its way through a little at a time
        // (the shaking eases once it has settled, so a long beam stays easy on the eye)
        double shake = 1.0 - 0.5 * smooth((age - 20) / 20.0);
        if (age % 4 == 2) {
            Impact.quake(s.level, end, 28 + 14 * s.power, (float) ((0.4 + 0.3 * s.power) * shake), 6);
        }
        if (reach < RANGE && beam(age) >= reach && age % BORE_EVERY == 0 && terrain()) {
            double bore = BORE_SIZE + BORE_GROWTH * s.power;
            Vec3 face = s.muzzle.m_82549_(s.aim.m_82490_(reach + 0.45));
            Craters.open(s.level, player, face, bore);
            send(player, BORE, 0, face, s.aim, bore, BORE_EVERY, bore, -1);
            Impact.quake(s.level, face, 20 + 10 * s.power, (float) ((0.5 + 0.25 * s.power) * shake), 7);
            if (age - s.rumbled >= RUMBLE) {
                s.rumbled = age;
                sound(player, face, JikiSounds.QUAKE, 3.0F, 1.0F);
            }
        }
        Vec3 start = s.muzzle.m_82549_(s.aim.m_82490_(-2.28));
        if (age % 5 == 0) {
            ShipStrikes.line(player, start, end, width(s.power), (float) (2.1 + 2.3 * s.power)); // the beam burning into a hull
        }
        for (LivingEntity body : PikaMoves.crossed(player, start, end, width(s.power))) {
            Vec3 on = end.m_82546_(StyleCombat.middle(body));
            if (age % 5 == 0 || !s.struck.contains(body.m_19879_())) {
                if (!MaguMoves.hurt(player, body, (float) (2.1 + 2.3 * s.power))) {
                    continue;
                }
                body.m_20254_(4);
                s.struck.add(body.m_19879_());
            }
            if (s.struck.contains(body.m_19879_())) {
                push(body, on.m_82490_(Math.min(0.64, 2.18 / Math.max(0.01, on.m_82553_()))));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    static void tick(ServerPlayer player) {
        if (!ok(player)) {
            end(player);
            return;
        }
        State s = state(player);
        if (s.level != player.m_9236_()) {
            end(player);
            return;
        }
        long now = now(player);
        if (s.last == now) {
            return;
        }
        s.last = now;
        int age = (int) (now - s.start);
        magnet(player, s, now);
        if (s.flying && (now >= s.flightEnd || player.m_20159_() || !player.m_150110_().f_35935_) && s.mode != FIRE) {
            land(player, s);
        }
        switch (s.mode) {
            case OPEN -> {
                for (int i = 0; i < 3; i++) {
                    if (age == bladeTick(i)) {
                        Vec3 look = player.m_20154_().m_82541_();
                        Vec3 way = look.m_82549_(right(look).m_82490_((1 - i) * 0.105)).m_82541_();
                        Vec3 palm = mount(player, look, 0.41, 0.9);
                        s.saws.add(new Saw(player, palm, way, i));
                        sound(player, palm, JikiSounds.SAW, 0.9F, 0.94F + 0.06F * i);
                        if (i == 0) {
                            ConquerorAura.mixed(player, palm, 1.2, 4, -1.4); // the Conqueror's lightning out of the opened palm
                        }
                    }
                }
                if (age >= OPEN_TICKS) {
                    idle(player, s);
                }
            }
            case THROW -> {
                if (age == THROW_AT) {
                    Vec3 at = mount(player, s.aim, 0.41, 0.9);
                    s.dynamo = new Dynamo(s.landing, now + LOB);
                    send(player, ORB, s.dynamo.id, at, s.landing.m_82546_(at), 1.0, LOB);
                    sound(player, at, JikiSounds.THROW);
                    ConquerorAura.mixed(player, at, 1.2, 4, -1.4); // the Conqueror's lightning off the throwing hand
                }
                if (age >= THROW_TICKS) {
                    idle(player, s);
                }
            }
            case LAUNCH -> fist(player, s, age, now);
            case FORM -> {
                if (player.m_20159_() || age >= HOLD) {
                    end(player);
                    return;
                }
                if (age >= UNFOLD && s.queued) {
                    fire(player, s, age);
                }
            }
            case FIRE -> channel(player, s, age);
            case RETURN -> {
                if (age == 12) {
                    sound(player, player.m_20182_().m_82520_(0.0, 1.2, 0.0), JikiSounds.JOIN, 1.0F, 0.85F);
                }
                if (age >= RECOVER) {
                    idle(player, s);
                }
            }
            default -> {
            }
        }
        s.saws.removeIf(saw -> saw.tick(player, s, now));
        takeIn(player, s, now);
        bleeding(player, s, now);
        if (s.dynamo != null && s.dynamo.tick(player, s, now)) {
            s.dynamo = null;
        }
    }

    static void end(ServerPlayer player) {
        State s = all.remove(player.m_20148_());
        if (s == null) {
            return;
        }
        land(player, s);
        send(player, CLEAR, 0, player.m_20182_(), NONE, 0.0, 0);
        if (s.mode != IDLE) {
            animate(player, "scrap_rest");
        }
    }

    static void clear() {
        all.clear();
        bounced.clear();
    }
}
