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

import com.hexhaki.piece.clash.ClashRules;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShot;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.haki.Foresight;
import com.hexhaki.piece.haki.Strike;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CPerceive;
import com.hexhaki.piece.progress.Attribute;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What Visual Haki sees ahead for a player it is on for (haki/Foresight's rules, S2CPerceive's message, drawn by client/haki): of everybody
 * who means them harm and stands in plain sight, the blow they have on its way and where they will stand in a moment; and every shot in the
 * air that will reach them.
 *
 * <p>Only those the player has a clear line to are ever told of: a client never learns who is behind a wall, so none can show it.
 *
 * <p>When a blow lands is read from the attack itself, not guessed from how near somebody is: the clock of the move under way, or of the
 * one already settled on (haki/Strike.Thrower; a player's from server/Clashes). A creature of the game strikes once it is within its reach
 * and its arm is ready again. Where somebody will stand is read from the path they walk, or else from the way they have been moving.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Foreseer {
    /** Ticks between two looks, and between two checks of whether a body is still in plain sight. */
    static final int EVERY = 2;
    static final int SIGHT_EVERY = 4;
    /** How long somebody stays a foe after the last blow between the two (ticks). */
    static final int GRUDGE = 200;
    /** A blow is told of when its thrower is within its reach and this much more (blocks): a near miss is worth seeing. */
    static final double NEAR = 3.5;
    /** Where somebody has been, looks back: two stretches of this many looks each. */
    private static final int STRETCH = 2;
    private static final int KEPT = STRETCH * 2 + 1;
    /** The most of a player's own delay that is made up for (ticks), so that the ring closes while there is still time to move. */
    static final int MOST_LAG = 5;
    /** The ticks between two blows of a creature of the game, and what its arrows and its creeper's fuse take. */
    static final int REST = 20;
    static final int DRAWN = 20;
    static final int FUSE = 30;
    static final double BLAST = 6.0;
    static final double ARROW = 1.6;
    /** Slower than this (blocks a tick) a body is not going anywhere: pushed about, or turning on the spot. */
    static final double WALKS = 0.045;
    /** Ticks a creature that could strike stands there before it is taken to be at peace. */
    static final int IDLE = 6;
    /** In a brawl, nearer than this, only a step longer than this is an echo worth showing (blocks): the two are in each other's way. */
    static final double BRAWL = 3.5;
    static final double STEP = 1.5;

    /** One body's last places, on its ship's deck if it stands on one. */
    private static final class Trail {
        final double[][] at = new double[KEPT][];
        int count;
        int deck = -1;
        long last;
        /** The last time it could not have struck yet (a creature of the game's: its arm rested, or its foe out of reach). */
        long could;

        void add(Entity body, long now) {
            Entity ship = Decks.aboard(body);
            int on = ship == null ? -1 : ship.m_19879_();
            if (on != this.deck || now - this.last > EVERY * 3L) {
                this.count = 0;
                this.deck = on;
            }
            this.last = now;
            Vec3 p = ship == null ? body.m_20182_() : body.m_20182_().m_82546_(ship.m_20182_());
            System.arraycopy(this.at, 0, this.at, 1, KEPT - 1);
            this.at[0] = new double[] {p.f_82479_, p.f_82480_, p.f_82481_};
            this.count = Math.min(KEPT, this.count + 1);
        }

        /** Blocks a tick over the latest stretch ({@code older}: the one before it); null: not followed that long. */
        double[] pace(boolean older) {
            int from = older ? STRETCH : 0;
            if (this.count <= from + STRETCH) {
                return null;
            }
            double[] a = this.at[from + STRETCH];
            double[] b = this.at[from];
            double k = 1.0 / (STRETCH * EVERY);
            return new double[] {(b[0] - a[0]) * k, (b[1] - a[1]) * k, (b[2] - a[2]) * k};
        }

        /** Blocks a tick over the ground, over all that is kept: how fast its legs carry it, whatever its last step was. */
        double speed() {
            double way = 0.0;
            for (int k = 1; k < this.count; k++) {
                way += Math.hypot(this.at[k - 1][0] - this.at[k][0], this.at[k - 1][2] - this.at[k][2]);
            }
            return this.count < 2 ? 0.0 : way / ((this.count - 1) * EVERY);
        }
    }

    /** What is kept for one player while their Visual Haki is on. */
    private static final class Sight {
        final Map<Integer, Trail> trails = new HashMap<>();
        /** Whether a body was in plain sight when last looked at, and when that was. */
        final Map<Integer, Long> seen = new HashMap<>();
        final Trail own = new Trail();
        boolean told;
    }

    private static final Map<UUID, Sight> SIGHTS = WorldMemory.of(new HashMap<>());
    /** When a creature last struck at somebody (its arm rests after it). */
    private static final Map<Integer, Long> STRUCK = WorldMemory.of(new HashMap<>());

    private Foreseer() {
    }

    static void forget(UUID player) {
        SIGHTS.remove(player);
    }

    /** A creature's blow, whoever it was at: when its next can come is counted from it. */
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void struck(LivingAttackEvent event) {
        if (!ObservationServer.HELD.isEmpty() && event.getSource().m_7640_() instanceof Mob mob && !mob.m_9236_().f_46443_) {
            STRUCK.put(mob.m_19879_(), mob.m_9236_().m_46467_());
        }
    }

    /** A look ahead for {@code player}, told to their client. */
    static void look(ServerPlayer player) {
        long now = player.m_9236_().m_46467_();
        Sight sight = SIGHTS.computeIfAbsent(player.m_20148_(), id -> new Sight());
        sight.own.add(player, now);
        int points = ProgressServer.points(player, Attribute.VISUAL);
        boolean future = ObservationServer.future(player);
        double range = Foresight.range(points, future);
        int ahead = Foresight.ahead(points, future);
        int echo = Foresight.echo(points, future);
        int lag = Math.max(0, Math.min(MOST_LAG, Math.round(player.f_8943_ / 50.0F)));
        List<S2CPerceive.Mark> marks = new ArrayList<>();
        List<double[]> order = new ArrayList<>();
        List<LivingEntity> near = player.m_9236_().m_6443_(LivingEntity.class, player.m_20191_().m_82400_(range),
            e -> e != player && e.m_6084_() && !(e instanceof ArmorStand) && !e.m_5833_() && !e.m_20145_() && means(player, e)
                && gap(player, e) <= range);
        sight.trails.keySet().retainAll(near.stream().map(Entity::m_19879_).toList());
        for (LivingEntity body : near) {
            Trail trail = sight.trails.computeIfAbsent(body.m_19879_(), id -> new Trail());
            trail.add(body, now);
            if (!seen(player, body, sight, now)) {
                continue;
            }
            S2CPerceive.Mark mark = mark(player, body, trail, sight.own, now, ahead, echo, lag);
            if (mark != null) {
                // the soonest blow first, then the nearest
                boolean strike = mark.has(S2CPerceive.STRIKE);
                order.add(new double[] {marks.size(), (strike ? mark.lands() : 200.0) + gap(player, body) * 0.1});
                marks.add(mark);
            }
        }
        order.sort((a, b) -> Double.compare(a[1], b[1]));
        int n = Math.min(Foresight.most(points, future), order.size());
        S2CPerceive.Mark[] told = new S2CPerceive.Mark[n];
        for (int i = 0; i < n; i++) {
            told[i] = marks.get((int) order.get(i)[0]);
        }
        List<S2CPerceive.Flight> flights = new ArrayList<>();
        coming(player, range, ahead, lag, flights);
        flights.sort((a, b) -> Integer.compare(a.lands(), b.lands()));
        S2CPerceive.Flight[] shots = flights.subList(0, Math.min(Foresight.most(points, future), flights.size())).toArray(new S2CPerceive.Flight[0]);
        boolean empty = n == 0 && shots.length == 0;
        if (!empty || !sight.told) {
            PieceNetwork.sendTo(player, new S2CPerceive(true, told, shots));
        }
        sight.told = empty;
        if (now % 200 < EVERY) {
            STRUCK.values().removeIf(at -> now - at > 200);
            sight.seen.values().removeIf(at -> now - Math.abs(at) > 200);
        }
    }

    /** Whether {@code body} means {@code player} harm now: it is after them, can be at war with them, or the two traded blows just now. */
    static boolean means(ServerPlayer player, LivingEntity body) {
        if (body instanceof Strike.Thrower thrower && thrower.after(player) || body instanceof Mob mob && mob.m_5448_() == player) {
            return true;
        }
        if (body instanceof ServerPlayer other) {
            return other.m_7500_() ? player.m_21188_() == other : com.hexhaki.fruit.FruitUtil.foe(player, other);
        }
        return player.m_21188_() == body && player.f_19797_ - player.m_21213_() < GRUDGE;
    }

    /** From skin to skin, so that something huge is not out of range for where its middle is. */
    private static double gap(Entity player, Entity body) {
        return Math.max(0.0, Math.sqrt(body.m_20280_(player)) - body.m_20205_() * 0.5);
    }

    /** Whether nothing stands between {@code player}'s eyes and {@code body}'s eyes or middle: blocks, or a ship's hull. */
    private static boolean seen(ServerPlayer player, LivingEntity body, Sight sight, long now) {
        Long last = sight.seen.get(body.m_19879_());
        if (last != null && now - Math.abs(last) < SIGHT_EVERY) {
            return last > 0;
        }
        Vec3 eye = player.m_146892_();
        boolean clear = clear(player, eye, body.m_146892_()) || clear(player, eye, middle(body));
        sight.seen.put(body.m_19879_(), clear ? now : -now);
        return clear;
    }

    static boolean clear(ServerPlayer player, Vec3 from, Vec3 to) {
        return Hulls.clip(player.m_9236_(), from, to, player).m_6662_() == HitResult.Type.MISS;
    }

    private static Vec3 middle(Entity body) {
        return body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.55, 0.0);
    }

    private static S2CPerceive.Mark mark(ServerPlayer player, LivingEntity body, Trail trail, Trail own, long now, int ahead, int echo, int lag) {
        double distance = Math.sqrt(body.m_20280_(player));
        double[] v = trail.pace(false);
        double[] mine = own.pace(false);
        double closing = 0.0;
        if (v != null && mine != null && distance > 0.01) {
            Vec3 to = player.m_20182_().m_82546_(body.m_20182_());
            closing = ((v[0] - mine[0]) * to.f_82479_ + (v[1] - mine[1]) * to.f_82480_ + (v[2] - mine[2]) * to.f_82481_) / distance;
        }
        int flags = 0;
        int lands = 0;
        double reach = 0.0;
        Strike strike = strike(player, body, trail, now, distance, closing);
        if (strike != null && distance <= strike.reach() + NEAR && (strike.held() || strike.lands() >= now && strike.lands() - now <= ahead)) {
            flags |= S2CPerceive.STRIKE | (strike.flies() ? S2CPerceive.FLIES : 0) | (strike.held() ? S2CPerceive.HELD : 0)
                | (body instanceof ServerPlayer ? S2CPerceive.AHEAD : 0);
            lands = strike.held() ? 0 : (int) Math.max(0, strike.lands() - now - lag);
            reach = strike.reach();
        }
        float[] steps = v == null ? null : steps(player, body, trail, v, mine, echo);
        if (steps != null) {
            flags |= S2CPerceive.ECHO;
        }
        return flags == 0 ? null : new S2CPerceive.Mark(body.m_19879_(), flags, lands, (float) reach, steps);
    }

    // ------------------------------------------------------------------------------------------------------------------------- when

    /** The next blow {@code body} may strike {@code player} with; null: none is coming that can be told. */
    private static Strike strike(ServerPlayer player, LivingEntity body, Trail trail, long now, double distance, double closing) {
        if (body instanceof Strike.Thrower thrower) {
            return thrower.next(player, now, closing);
        }
        if (body instanceof ServerPlayer other) {
            return of(player, other, now, distance);
        }
        if (!(body instanceof Mob mob)) {
            return null;
        }
        if (mob instanceof Creeper creeper) {
            double swell = creeper.m_32320_(1.0F) * (FUSE - 2);
            return creeper.m_32310_() <= 0 || swell <= 0.0 ? null : Strike.blow(now + Math.max(0L, (long) (FUSE - swell)), BLAST);
        }
        UseAnim holds = mob.m_21205_().m_41780_();
        if (holds == UseAnim.BOW || holds == UseAnim.CROSSBOW) {
            if (!mob.m_6117_()) {
                return null;
            }
            return holds == UseAnim.CROSSBOW ? Strike.shot(Strike.UNKNOWN, ObservationServer.AIMED)
                : Strike.shot(now + Math.max(0, DRAWN - mob.m_21252_()) + Math.round(distance / ARROW), ObservationServer.AIMED);
        }
        if (mob.m_5448_() != player || mob.m_21051_(Attributes.f_22281_) == null) {
            return null;
        }
        // a creature's reach: its width and a half again each way, and half of whom it strikes (the game's own rule)
        double reach = Math.sqrt(mob.m_20205_() * mob.m_20205_() * 4.0 + player.m_20205_());
        long rested = STRUCK.getOrDefault(mob.m_19879_(), now - REST) + REST;
        double in = Foresight.strikes(distance, reach, closing, Math.max(0L, rested - now));
        if (in >= 1.0 || in < 0.0) {
            trail.could = now;
        }
        // it could have struck for a while and has not: it only stands there
        return in < 0.0 || now - trail.could > IDLE ? null : Strike.blow(now + (long) Math.ceil(in), reach);
    }

    /** Another player's blow: the one under way, or a shot or a move held on {@code player}. */
    private static Strike of(ServerPlayer player, ServerPlayer other, long now, double distance) {
        ClashRules.Blow blow = Clashes.blowOf(other, now);
        if (blow != null) {
            long lands = blow.kind() == ClashRules.Kind.BLADE ? SwordServer.cuts(other, now, blow.lands()) : blow.lands();
            return lands < now ? null : Strike.blow(lands, blow.reach());
        }
        if (distance > ObservationServer.AIMED || !ObservationServer.aims(other, player, distance)) {
            return null;
        }
        long fires = GunServer.fires(other, now);
        if (fires >= 0) {
            return Strike.shot(fires, ObservationServer.AIMED);
        }
        UseAnim uses = other.m_6117_() ? other.m_21211_().m_41780_() : UseAnim.NONE;
        boolean draws = uses == UseAnim.BOW || uses == UseAnim.CROSSBOW || uses == UseAnim.SPEAR;
        return draws || GunServer.aiming(other) || ClipHold.doing(other) != null ? Strike.shot(Strike.UNKNOWN, ObservationServer.AIMED) : null;
    }

    // ------------------------------------------------------------------------------------------------------------------------ where

    /** Where {@code body} will stand halfway through {@code ticks} and at their end, from where it is; null: it is not going anywhere. */
    private static float[] steps(ServerPlayer player, LivingEntity body, Trail trail, double[] v, double[] mine, int ticks) {
        if (Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]) < WALKS || body instanceof Creeper creeper && creeper.m_32310_() > 0) {
            return null; // it stands where it will stand
        }
        Vec3 from = body.m_20182_();
        Vec3[] to = null;
        if (body instanceof Mob mob && body.m_20096_() && !body.m_20069_()) {
            // a creature on its feet walks along its path or not at all: a lunge or a shove is over before it has gone anywhere
            to = along(player, mob, trail.speed(), mine == null ? new double[3] : mine, ticks);
            if (to == null) {
                return null;
            }
        } else {
            to = onward(body, trail, v, ticks);
        }
        Vec3 half = to[0].m_82546_(from);
        Vec3 end = to[1].m_82546_(from);
        if (end.m_82553_() < (body.m_20280_(player) < BRAWL * BRAWL ? STEP : Foresight.STIRS)) {
            return null;
        }
        return new float[] {(float) half.f_82479_, (float) half.f_82480_, (float) half.f_82481_, (float) end.f_82479_, (float) end.f_82480_,
            (float) end.f_82481_};
    }

    /**
     * Along the path it is walking, then after the player it follows, who goes on as they do ({@code mine} blocks a tick), and no nearer to
     * them than it comes; null: it follows none, or has stopped on it.
     */
    private static Vec3[] along(ServerPlayer player, Mob mob, double pace, double[] mine, int ticks) {
        Path path = mob.m_21573_().m_26570_();
        if (path == null || path.m_77399_() >= path.m_77398_() || pace < WALKS) {
            return null;
        }
        boolean after = means(player, mob);
        double stops = (mob.m_20205_() + player.m_20205_()) * 0.5 + 0.9;
        Vec3 at = mob.m_20182_();
        Vec3 whom = player.m_20182_();
        Vec3[] to = new Vec3[2];
        int node = path.m_77399_();
        int half = ticks / 2;
        for (int t = 1; t <= ticks; t++) {
            whom = whom.m_82520_(mine[0], 0.0, mine[2]);
            double left = pace;
            while (left > 1.0E-6) {
                double off = after ? Math.hypot(whom.f_82479_ - at.f_82479_, whom.f_82481_ - at.f_82481_) - stops : Double.MAX_VALUE;
                boolean walks = node < path.m_77398_();
                if (off <= 0.0 && Math.abs(whom.f_82480_ - at.f_82480_) < 2.0 || !walks && !after) {
                    break;
                }
                BlockPos p = walks ? path.m_77375_(node).m_77288_() : null;
                Vec3 next = walks ? new Vec3(p.m_123341_() + 0.5, p.m_123342_(), p.m_123343_() + 0.5) : new Vec3(whom.f_82479_, at.f_82480_, whom.f_82481_);
                double dx = next.f_82479_ - at.f_82479_;
                double dz = next.f_82481_ - at.f_82481_;
                double flat = Math.hypot(dx, dz);
                double go = Math.min(left, walks ? left : Math.max(0.0, off));
                if (walks && flat <= go) {
                    at = next;
                    left -= flat;
                    node++;
                    continue;
                }
                double k = flat < 1.0E-6 ? 0.0 : Math.min(1.0, go / flat);
                at = new Vec3(at.f_82479_ + dx * k, at.f_82480_ + (next.f_82480_ - at.f_82480_) * k, at.f_82481_ + dz * k);
                left = 0.0;
            }
            if (t == half) {
                to[0] = at;
            }
        }
        to[1] = at;
        return to;
    }

    /** As it has been moving: round the same bend, down if nothing holds it, up a step, and no further than a wall. */
    private static Vec3[] onward(LivingEntity body, Trail trail, double[] v, int ticks) {
        double[] w = trail.pace(true);
        w = w == null ? v : w;
        double span = STRETCH * EVERY;
        boolean walks = body.m_20096_();
        boolean floats = body.m_20068_() || body.m_20069_() || body.m_21255_() || body instanceof ServerPlayer p && p.m_150110_().f_35935_;
        AABB box = body.m_20191_();
        Vec3 from = body.m_20182_();
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;
        double fall = v[1];
        Vec3[] to = new Vec3[2];
        int half = ticks / 2;
        // a creature thrown or leaping is slowed by the air; whoever walks, runs or flies goes on as they do
        boolean drifts = body instanceof Mob && !floats;
        for (int t = 2; ; t += 2) {
            int until = Math.min(t, ticks);
            double[] flat = drifts ? Foresight.drift(v[0], v[2], until) : Foresight.steer(v[0], v[2], w[0], w[2], span, until);
            double nx = flat[0];
            double nz = flat[1];
            if (!free(body, box.m_82386_(nx, y, nz))) {
                if (walks && free(body, box.m_82386_(nx, y + 1.0, nz))) {
                    y += 1.0;
                } else if (free(body, box.m_82386_(nx, y, z))) {
                    nz = z; // along the wall
                } else if (free(body, box.m_82386_(x, y, nz))) {
                    nx = x;
                } else {
                    nx = x;
                    nz = z;
                }
            }
            x = nx;
            z = nz;
            if (floats) {
                double ny = y + v[1] * 2.0;
                y = free(body, box.m_82386_(x, ny, z)) ? ny : y;
            } else {
                for (int k = 0; k < 2; k++) {
                    fall = walks && fall <= 0.0 ? Math.min(fall, 0.0) - 0.08 : (fall - 0.08) * 0.98;
                    double ny = y + fall;
                    if (free(body, box.m_82386_(x, ny, z))) {
                        y = ny;
                    } else {
                        fall = 0.0;
                    }
                }
            }
            if (to[0] == null && until >= half) {
                to[0] = from.m_82520_(x, y, z);
            }
            if (until >= ticks) {
                to[1] = from.m_82520_(x, y, z);
                return to;
            }
        }
    }

    private static boolean free(LivingEntity body, AABB box) {
        return body.m_9236_().m_45756_(body, box.m_82400_(-0.01));
    }

    // ------------------------------------------------------------------------------------------------------------ what is in the air

    /** The shots in the air that will reach {@code player} within {@code ahead} ticks: arrows, balls, cannonballs, flying slashes. */
    private static void coming(ServerPlayer player, double range, int ahead, int lag, List<S2CPerceive.Flight> out) {
        for (Entity e : player.m_9236_().m_6443_(Entity.class, player.m_20191_().m_82400_(range),
            e -> e instanceof Projectile || e instanceof FleetShot || e instanceof com.hexhaki.piece.npc.KrakenBubble)) {
            if (e instanceof Projectile shot && shot.m_19749_() == player || e instanceof FleetShot ball && player.m_20148_().equals(ball.gunner())) {
                continue;
            }
            double falls = e.m_20068_() ? 0.0 : e instanceof AbstractArrow ? 0.05 : e instanceof ThrowableProjectile ? 0.03
                : e instanceof FleetShot ? FleetShot.GRAVITY : 0.0;
            flight(player, e.m_19879_(), e.m_20182_().m_82520_(0.0, e.m_20206_() * 0.5, 0.0), e.m_20184_(), falls, e.m_20205_() * 0.5, ahead, lag, out);
        }
        GunShots.coming(player, range, ahead, lag, out);
        HakiSlashes.coming(player, range, ahead, lag, out);
    }

    /** Adds the shot {@code id}, at {@code at} and flying {@code v} a tick, if it reaches {@code player} within {@code ahead} ticks. */
    static void flight(ServerPlayer player, int id, Vec3 at, Vec3 v, double falls, double wide, int ahead, int lag, List<S2CPerceive.Flight> out) {
        if (v.m_82556_() < 0.01) {
            return; // stuck in something, or lying about
        }
        AABB box = player.m_20191_().m_82400_(0.3 + Math.min(3.0, wide));
        Vec3 a = at;
        double down = 0.0;
        for (int t = 0; t < ahead; t++) {
            Vec3 b = a.m_82549_(v).m_82520_(0.0, -down, 0.0);
            Optional<Vec3> meets = box.m_82390_(a) ? Optional.of(a) : box.m_82371_(a, b);
            if (meets.isPresent()) {
                if (clear(player, at, meets.get())) {
                    out.add(new S2CPerceive.Flight(id, (float) at.f_82479_, (float) at.f_82480_, (float) at.f_82481_, (float) v.f_82479_,
                        (float) v.f_82480_, (float) v.f_82481_, (float) falls, Math.max(0, t + 1 - lag)));
                }
                return;
            }
            down += falls;
            a = b;
        }
    }
}
