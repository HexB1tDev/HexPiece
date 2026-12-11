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
package com.hexhaki.piece.client.phoenix;

import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.phoenix.PhoenixBlast;
import com.hexhaki.piece.phoenix.PhoenixClips;
import com.hexhaki.piece.phoenix.PhoenixFire;
import com.hexhaki.piece.phoenix.PhoenixForm;
import com.hexhaki.piece.phoenix.PhoenixMoveArt;
import com.hexhaki.piece.phoenix.PhoenixStrike;
import com.hexhaki.piece.server.PhoenixMoves;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 3.7.2: the Phoenix's moves on this client (server/PhoenixMoves' messages, kinds 401 to 405, handed on by PhoenixFx.accept): every fire
 * effect under way (drawn with the tongues after the particles: PhoenixFx.fire), what follows its user (the comet round the one dashing,
 * the wind and the burning leg at the top of Talon Slam, the streaks round Hawk Rush), the phoenix's pose for a move (its act: PhoenixFx
 * poses it) and the human's temporary phoenix wings (PhoenixFx draws them). The fire itself is phoenix/PhoenixMoveArt.
 */
final class PhoenixMoveFx {
    private PhoenixMoveFx() {
    }

    /** One effect: what it is, its phase, its user, when it began (PhoenixFx's clock), where, its way, how long. */
    static final class Fx {
        int kind;
        int phase;
        int user;
        int id;
        long start;
        double x;
        double y;
        double z;
        double ax;
        double ay;
        double az;
        boolean bird;
        int ticks;
        /** For an effect that follows its user: whether it is still on. */
        boolean on = true;
        /** 3.7.3: a ball's heart, a blast's radius. */
        double size;
        /**
         * After 4.8.2: the age (ticks) at which it was last told where it is (a curving sphere, a steered tornado: x, y, z and the way
         * are from then on).
         */
        float moved;
        /**
         * After 4.8.2: the age (ticks) at which a dive or a cannon's shot ended (-1: on still), and where (world): its trail is drawn to
         * there, fading.
         */
        float ended = -1.0F;
        double ex;
        double ey;
        double ez;
    }

    /**
     * A phoenix's pose for a move (server/PhoenixMoves.ACT_*), since when, for how long; 5.6.5: when the server let it go (-1 still held)
     * and the act before it (still letting go as this one comes in: the owner's clips cross-fade).
     */
    static final class Act {
        int act;
        long start;
        int ticks;
        long over = -1;
        Act before;
    }

    /** A human's temporary phoenix wings: since when, how long, their pose. */
    static final class Wings {
        long start;
        int ticks;
        int pose;
        /** Since when the flight's tail has been growing (-1: no tail: only the flight grows it, PhoenixMoves.WINGS_FLIGHT). */
        long tail = -1;
    }

    static final List<Fx> FX = new ArrayList<>();
    /** After 4.8.2: where one's own cannon's shot leaves in first person (x, y, z; [3] 1 when set for the message being taken). */
    static final double[] FIRST_FROM = new double[4];
    static final Map<Integer, Act> ACTS = new HashMap<>();
    static final Map<Integer, Wings> WINGS = new HashMap<>();

    static void accept(S2CUoFx m) {
        long now = PhoenixFx.clock;
        int phase = Math.round(m.bx());
        switch (m.kind()) {
            case PhoenixMoves.FLAME -> PhoenixBreath.accept(m.user(), phase == 1); // 3.7.7: the flamethrower
            case PhoenixMoves.ACT -> {
                Act had = ACTS.get(m.user());
                if (phase == 0) {
                    // 5.6.5: let go: its clip plays out its own follow-through (or eases off a held pose), then it is dropped (act)
                    if (had != null && had.over < 0) {
                        had.over = now;
                    }
                } else {
                    Act a = new Act();
                    a.act = phase;
                    a.start = now;
                    a.ticks = Math.max(1, m.ticks());
                    a.before = had;
                    if (had != null) {
                        had.before = null;
                    }
                    ACTS.put(m.user(), a);
                }
            }
            case PhoenixMoves.WINGS -> {
                Wings had = WINGS.get(m.user());
                if (phase == 0) {
                    // the flight over (landed, or the game's own jump twice): the wings and the tail burn away from now, as a move's do
                    if (had != null && now - had.start < had.ticks) {
                        had.ticks = (int) Math.max(1, now - had.start);
                    }
                } else if (had != null && now - had.start < had.ticks) {
                    // 3.7.6: wings already out (or still burning away): kept, held on for this move's ticks (they never burn in twice)
                    had.ticks = (int) (now - had.start) + Math.max(1, m.ticks());
                    had.pose = Math.round(m.by());
                    if (had.pose == PhoenixMoves.WINGS_FLIGHT && had.tail < 0) {
                        had.tail = now;
                    }
                } else {
                    Wings w = new Wings();
                    w.start = now;
                    w.ticks = Math.max(1, m.ticks());
                    w.pose = Math.round(m.by());
                    w.tail = w.pose == PhoenixMoves.WINGS_FLIGHT ? now : -1;
                    WINGS.put(m.user(), w);
                }
            }
            default -> {
                // a later phase ends what followed the user before it (the dash's comet, the burning leg, the rush)
                if (m.kind() == PhoenixMoves.TALON && phase == PhoenixMoves.TALON_BLAST || m.kind() == PhoenixMoves.HAWK
                    && (phase == PhoenixMoves.HAWK_END || phase == PhoenixMoves.HAWK_GRAB) || m.kind() == PhoenixMoves.FUJI
                    && phase == PhoenixMoves.FUJI_END || m.kind() == PhoenixMoves.INFERNO && phase == PhoenixMoves.VORTEX_BLAST) {
                    for (Fx f : FX) {
                        if (f.user == m.user() && f.kind == m.kind()) {
                            f.on = false;
                        }
                    }
                }
                // 3.7.3: Bluebird: a ball fired ends the charge; its blast ends the ball (by its id)
                if (m.kind() == PhoenixMoves.BLUE) {
                    for (Fx f : FX) {
                        if (f.kind == PhoenixMoves.BLUE && (f.phase == PhoenixMoves.BLUE_CHARGE && f.user == m.user() && phase != PhoenixMoves.BLUE_BOOM
                            || f.phase == PhoenixMoves.BLUE_FIRE && phase == PhoenixMoves.BLUE_BOOM && f.id == m.id())) {
                            f.on = false;
                        }
                    }
                }
                if (m.kind() == PhoenixMoves.HAWK && phase == PhoenixMoves.HAWK_END || m.kind() == PhoenixMoves.BLUE && phase == PhoenixMoves.BLUE_OFF) {
                    return;
                }
                // after 4.8.2: a sphere curving to its target, a tornado steered or on a slope: the one under way told where it is now
                if (m.kind() == PhoenixMoves.BLUE && phase == PhoenixMoves.BLUE_FIRE || m.kind() == PhoenixMoves.FUJI
                    && phase == PhoenixMoves.FUJI_TORNADO) {
                    for (Fx f : FX) {
                        if (f.kind == m.kind() && f.phase == phase && f.id == m.id() && f.user == m.user() && f.on) {
                            float age = now - f.start;
                            f.moved = age;
                            f.x = m.x();
                            f.y = m.y();
                            f.z = m.z();
                            f.ax = m.ax();
                            f.ay = m.ay();
                            f.az = m.az();
                            f.ticks = (int) age + m.ticks();
                            return;
                        }
                    }
                }
                // after 4.8.2: the Phoenix Brand's impact (or its end) ends its climb, its flare and its dive (the trail left to fade); the
                // Phoenix Cannon's shot ends its charge (the beak shuts), its blast ends the shot (its beam left to fade)
                if (m.kind() == PhoenixMoves.DIVE && (phase == PhoenixMoves.DIVE_BOOM || phase == PhoenixMoves.DIVE_OFF)
                    || m.kind() == PhoenixMoves.CANNON && phase != PhoenixMoves.CANNON_CHARGE) {
                    for (Fx f : FX) {
                        if (f.kind != m.kind()) {
                            continue;
                        }
                        float age = now - f.start;
                        if (f.kind == PhoenixMoves.DIVE && f.user == m.user()) {
                            if (f.phase == PhoenixMoves.DIVE_STRIKE && f.ended < 0.0F) {
                                f.ended = age;
                                boolean boom = phase == PhoenixMoves.DIVE_BOOM;
                                f.ex = boom ? m.x() : f.x;
                                f.ey = boom ? m.y() + 1.0 : f.y;
                                f.ez = boom ? m.z() : f.z;
                            } else if (f.phase != PhoenixMoves.DIVE_BOOM) {
                                f.on = false;
                            }
                        } else if (f.kind == PhoenixMoves.CANNON) {
                            if (f.phase == PhoenixMoves.CANNON_CHARGE && f.user == m.user() && phase != PhoenixMoves.CANNON_BOOM) {
                                f.on = false;
                            } else if (f.phase == PhoenixMoves.CANNON_FIRE && phase == PhoenixMoves.CANNON_BOOM && f.id == m.id() && f.ended < 0.0F) {
                                f.ended = age;
                                f.ex = m.x();
                                f.ey = m.y();
                                f.ez = m.z();
                            }
                        }
                    }
                    if (m.kind() == PhoenixMoves.CANNON && phase != PhoenixMoves.CANNON_BOOM) {
                        PhoenixBreath.charge(m.user(), false);
                    }
                    if (phase == PhoenixMoves.DIVE_OFF && m.kind() == PhoenixMoves.DIVE || phase == PhoenixMoves.CANNON_OFF && m.kind() == PhoenixMoves.CANNON) {
                        return;
                    }
                }
                if (m.kind() == PhoenixMoves.CANNON && phase == PhoenixMoves.CANNON_CHARGE) {
                    PhoenixBreath.charge(m.user(), true);
                }
                // after 4.8.2, one's own Phoenix Cannon in first person: its shot drawn from under the middle of the view (where its orb was),
                // not from the beak above the eye
                if (m.kind() == PhoenixMoves.CANNON && phase == PhoenixMoves.CANNON_FIRE) {
                    net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.m_91087_();
                    if (mc.f_91073_ != null && mc.f_91073_.m_6815_(m.user()) instanceof net.minecraft.world.entity.player.Player p && selfFirst(p)) {
                        double[] b = PhoenixBreath.beak(p, 1.0F);
                        FIRST_FROM[0] = b[0] + b[3] * 0.5;
                        FIRST_FROM[1] = b[1] + b[4] * 0.5;
                        FIRST_FROM[2] = b[2] + b[5] * 0.5;
                        FIRST_FROM[3] = 1.0;
                    }
                }
                // after 4.8.2: a brand told again (more keys on it, or burst): the one drawn on that foe replaced
                if (m.kind() == PhoenixMoves.BRAND) {
                    FX.removeIf(f -> f.kind == PhoenixMoves.BRAND && f.id == m.id() && f.phase == 0);
                }
                Fx f = new Fx();
                f.kind = m.kind();
                f.phase = phase;
                f.user = m.user();
                f.id = m.id();
                f.start = now;
                f.x = m.x();
                f.y = m.y();
                f.z = m.z();
                f.ax = m.ax();
                f.ay = m.ay();
                f.az = m.az();
                f.bird = m.by() > 0.5F;
                f.ticks = m.ticks();
                f.size = m.size();
                if (FIRST_FROM[3] > 0.0) {
                    f.x = FIRST_FROM[0];
                    f.y = FIRST_FROM[1];
                    f.z = FIRST_FROM[2];
                    FIRST_FROM[3] = 0.0;
                }
                FX.add(f);
            }
        }
    }

    /** How long an effect is drawn (ticks) after it begins. */
    static int life(Fx f) {
        return switch (f.kind) {
            case PhoenixMoves.FUJI -> f.phase == PhoenixMoves.FUJI_END ? PhoenixMoveArt.FUJI_BURST : f.phase == PhoenixMoves.FUJI_DASH ? f.ticks + 16
                : f.phase == PhoenixMoves.FUJI_TORNADO ? f.ticks + TORNADO_OUT : f.ticks + 2;
            case PhoenixMoves.TALON -> f.phase == PhoenixMoves.TALON_BLAST ? PhoenixMoveArt.TALON_CRATER : f.phase == PhoenixMoves.TALON_TOP ? 40
                : 12;
            case PhoenixMoves.HAWK -> f.phase == PhoenixMoves.HAWK_RUSH ? PhoenixMoveArt.HAWK_MOST + 4 : f.phase == PhoenixMoves.HAWK_GRAB
                ? PhoenixMoveArt.HAWK_WHIRL + 6 : f.phase == PhoenixMoves.HAWK_THROW ? (int) PhoenixBlast.BURST_LIFE : PhoenixMoveArt.HAWK_WRAP + 4;
            case PhoenixMoves.INFERNO -> switch (f.phase) {
                case PhoenixMoves.VORTEX_ON -> PhoenixMoveArt.VORTEX + 8;
                case PhoenixMoves.VORTEX_BLAST -> PhoenixMoveArt.VORTEX_BLAST_LIFE;
                case PhoenixMoves.VORTEX_RISE, PhoenixMoves.VORTEX_DIVE -> 14;
                default -> 14;
            };
            case PhoenixMoves.BLUE -> f.phase == PhoenixMoves.BLUE_BOOM ? (int) PhoenixBlast.BURST_LIFE : f.phase == PhoenixMoves.BLUE_CHARGE
                ? PhoenixMoveArt.BLUE_MOST + 30 : f.ticks + 2;
            case PhoenixMoves.BRAND -> f.phase == 0 ? f.ticks : (int) PhoenixBlast.BURST_LIFE;
            case PhoenixMoves.DIVE -> switch (f.phase) {
                case PhoenixMoves.DIVE_UP -> PhoenixStrike.DIVE_RISE + 10;
                case PhoenixMoves.DIVE_TOP -> 12;
                case PhoenixMoves.DIVE_STRIKE -> f.ended >= 0.0F ? (int) f.ended + PhoenixStrike.DIVE_TRAIL : f.ticks + PhoenixStrike.DIVE_TRAIL;
                default -> Math.max(PhoenixStrike.DIVE_PILLAR, (int) PhoenixBlast.BURST_LIFE);
            };
            case PhoenixMoves.CANNON -> switch (f.phase) {
                case PhoenixMoves.CANNON_CHARGE -> f.ticks + 4;
                case PhoenixMoves.CANNON_FIRE -> f.ended >= 0.0F ? (int) f.ended + PhoenixStrike.CANNON_TRAIL : f.ticks + PhoenixStrike.CANNON_TRAIL;
                default -> (int) PhoenixBlast.BURST_LIFE;
            };
            default -> 0;
        };
    }

    static void tick() {
        long now = PhoenixFx.clock;
        Iterator<Fx> it = FX.iterator();
        while (it.hasNext()) {
            Fx f = it.next();
            if (now - f.start > life(f) || !f.on && follows(f) && now - f.start > 2) {
                it.remove();
            }
        }
        ACTS.values().removeIf(a -> now - a.start > a.ticks + 2);
        WINGS.values().removeIf(w -> now - w.start > w.ticks + PhoenixForm.ARM_LAST + 1);
    }

    /** Whether an effect follows its user (it ends when the next phase comes). */
    static boolean follows(Fx f) {
        return f.kind == PhoenixMoves.DIVE && (f.phase == PhoenixMoves.DIVE_UP || f.phase == PhoenixMoves.DIVE_TOP)
            || f.kind == PhoenixMoves.CANNON && f.phase == PhoenixMoves.CANNON_CHARGE
            || f.kind == PhoenixMoves.TALON && f.phase == PhoenixMoves.TALON_TOP || f.kind == PhoenixMoves.HAWK && f.phase == PhoenixMoves.HAWK_RUSH
            || f.kind == PhoenixMoves.BLUE && f.phase != PhoenixMoves.BLUE_BOOM || f.kind == PhoenixMoves.INFERNO && f.phase == PhoenixMoves.VORTEX_DIVE;
    }

    /** 3.7.5: how long the fire tornado takes to rise and to die out (ticks). */
    static final int TORNADO_IN = 8;
    static final int TORNADO_OUT = 12;


    /**
     * A phoenix's move into {@code mo} (5.6.5: the owner's clips, phoenix/PhoenixClips: the act, seconds into it, its length, seconds
     * since it was let go; the act before it as it lets go), {@code t} the clock (ticks, with the partial), {@code m} the full bird's
     * model (its clips' lengths: an act is dropped once its clip has played out). Returns the extra turn of its facing (degrees; 3.7.5
     * always none: the owner, "the phoenix should never do a 360") and puts a move's bank into {@code bank[0]} (none now: the clips bank).
     */
    static float act(int user, float t, PhoenixForm.Motion mo, float[] bank, DragonModel m) {
        mo.move = 0;
        mo.lastMove = 0;
        mo.moveOver = -1.0F;
        mo.lastOver = -1.0F;
        bank[0] = 0.0F;
        Act a = ACTS.isEmpty() ? null : ACTS.get(user);
        if (a == null) {
            return 0.0F;
        }
        if (fill(a, t, m, false, mo)) {
            ACTS.remove(user);
            return 0.0F;
        }
        if (a.before != null && (mo.moveAge > 0.25F || fill(a.before, t, m, true, mo))) {
            a.before = null;
            mo.lastMove = 0;
        }
        return 0.0F;
    }

    /** An act's clip time into {@code mo} (as the move, or as the one before it); true if its clip has played out (drop it). */
    static boolean fill(Act a, float t, DragonModel m, boolean before, PhoenixForm.Motion mo) {
        float age = Math.max(0.0F, (t - a.start) / 20.0F);
        float length = a.ticks / 20.0F;
        // held past its length without a word from the server: let go then
        float over = a.over >= 0 ? Math.max(0.0F, (t - a.over) / 20.0F) : age > length + 0.5F ? age - length - 0.5F : -1.0F;
        if (PhoenixClips.remaining(m, a.act, age, length, over) <= 0.0F) {
            return true;
        }
        if (before) {
            mo.lastMove = a.act;
            mo.lastAge = age;
            mo.lastLength = length;
            mo.lastOver = over;
        } else {
            mo.move = a.act;
            mo.moveAge = age;
            mo.moveLength = length;
            mo.moveOver = over;
        }
        return false;
    }

    /**
     * After 4.8.2 (the owner: "double check first person, make sure everything is in order"): whether {@code user} is this client's own
     * player seen in first person: what would close round the eye (a sheath of fire round the one moving, a flash round its chest, its
     * own pillar of fire) is left out for it, and what leaves from its beak or hands leaves from under the middle of the view.
     */
    static boolean selfFirst(Entity user) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.m_91087_();
        return user != null && user == mc.f_91074_ && mc.f_91066_.m_92176_() == net.minecraft.client.CameraType.FIRST_PERSON;
    }

    /** Every effect under way, eye-relative ({@code cam} the camera), {@code partial} into the tick. */
    static void draw(FireMesh.Sink sink, ClientLevel level, Vec3 cam, float partial) {
        float now = PhoenixFx.clock + partial;
        for (Fx f : FX) {
            float age = now - f.start;
            if (age < 0.0F) {
                continue;
            }
            double x = f.x - cam.f_82479_;
            double y = f.y - cam.f_82480_;
            double z = f.z - cam.f_82481_;
            Entity user = level.m_6815_(f.user);
            Vec3 at = user == null ? null : new Vec3(user.f_19790_ + (user.m_20185_() - user.f_19790_) * partial - cam.f_82479_,
                user.f_19791_ + (user.m_20186_() - user.f_19791_) * partial - cam.f_82480_,
                user.f_19792_ + (user.m_20189_() - user.f_19792_) * partial - cam.f_82481_);
            double big = f.bird ? 2.0 : 1.0;
            switch (f.kind) {
                case PhoenixMoves.FUJI -> fuji(sink, f, age, x, y, z, selfFirst(user) ? null : at, big);
                case PhoenixMoves.TALON -> talon(sink, f, age, x, y, z, at, user, partial);
                case PhoenixMoves.HAWK -> hawk(sink, f, age, x, y, z, selfFirst(user) ? null : at, level);
                case PhoenixMoves.INFERNO -> inferno(sink, f, age, x, y, z, at);
                case PhoenixMoves.BLUE -> blue(sink, f, age, x, y, z, user, partial, cam);
                case PhoenixMoves.BRAND -> brand(sink, f, age, x, y, z, level, partial, cam);
                case PhoenixMoves.DIVE -> dive(sink, f, age, x, y, z, at, cam, selfFirst(user));
                case PhoenixMoves.CANNON -> cannon(sink, f, age, x, y, z, user, partial, cam);
                default -> {
                }
            }
        }
        PhoenixBreath.draw(sink, level, cam, partial);
    }

    static void fuji(FireMesh.Sink sink, Fx f, float age, double x, double y, double z, Vec3 at, double big) {
        if (f.phase == PhoenixMoves.FUJI_CHARGE) {
            if (f.bird) {
                // the phoenix: flames scattering off it as its wings sweep forward
                if (at != null) {
                    PhoenixMoveArt.fujiCharge(sink, at.f_82479_, at.f_82480_ + 0.6, at.f_82481_, age, 2.2, f.id);
                }
            } else {
                PhoenixMoveArt.fujiCharge(sink, x, y, z, age, 1.0, f.id);
            }
        } else if (f.phase == PhoenixMoves.FUJI_TORNADO) {
            // 3.7.5: the phoenix's fire tornado, its foot running on the way it was sent, rising in and dying out
            double st = Math.min(1.0, age / TORNADO_IN) * Math.max(0.0, Math.min(1.0, (f.ticks + TORNADO_OUT - age) / TORNADO_OUT));
            double run = Math.min(age, f.ticks) - f.moved;
            PhoenixBlast.tornado(sink, x + f.ax * run, y + f.ay * run, z + f.az * run, age, st, f.size > 0.5 ? f.size : 1.0, f.id);
        } else if (f.phase == PhoenixMoves.FUJI_DASH) {
            double got = Math.min(1.0, age / Math.max(1, f.ticks));
            PhoenixMoveArt.fujiTrail(sink, x, y, z, f.ax, f.ay, f.az, got, age, big, f.id);
            double l = Math.sqrt(f.ax * f.ax + f.ay * f.ay + f.az * f.az);
            if (at != null && age < f.ticks && l > 1.0E-3) {
                PhoenixMoveArt.fujiSheath(sink, at.f_82479_, at.f_82480_ + (f.bird ? 1.6 : 1.0), at.f_82481_, f.ax / l, f.ay / l, f.az / l, age, big,
                    f.id);
            }
        } else {
            double l = Math.sqrt(f.ax * f.ax + f.az * f.az);
            PhoenixMoveArt.fujiBurst(sink, x, y, z, l < 1.0E-3 ? 0.0 : f.ax / l, l < 1.0E-3 ? 1.0 : f.az / l, age, big, f.id);
        }
    }

    static void talon(FireMesh.Sink sink, Fx f, float age, double x, double y, double z, Vec3 at, Entity user, float partial) {
        switch (f.phase) {
            case PhoenixMoves.TALON_CROUCH -> PhoenixMoveArt.fujiCharge(sink, x, y, z, age * 2.0, 0.7, f.id);
            case PhoenixMoves.TALON_LEAP -> PhoenixMoveArt.talonLeap(sink, x, y, z, age);
            case PhoenixMoves.TALON_TOP -> {
                if (at == null || !f.on) {
                    return;
                }
                if (age < f.ticks + 4) {
                    PhoenixMoveArt.talonWind(sink, at.f_82479_, at.f_82480_ + 1.0, at.f_82481_, age);
                }
                // the right leg lit (the clip phoenix_talon's leg: PhoenixMoveArt.talonLeg), from the top to the blast
                float clip = PhoenixMoveArt.TALON_CROUCH + PhoenixMoveArt.TALON_RISE + age;
                double yaw = user instanceof LivingEntity body ? Math.toRadians(body.f_20884_ + PhoenixFx.wrap(body.f_20883_ - body.f_20884_) * partial)
                    : 0.0;
                double rx = -Math.cos(yaw);
                double rz = -Math.sin(yaw);
                double fx = -Math.sin(yaw);
                double fz = Math.cos(yaw);
                double a = Math.toRadians(-PhoenixMoveArt.talonLeg(clip));
                double hx = at.f_82479_ + rx * 0.12;
                double hy = at.f_82480_ + 0.75;
                double hz = at.f_82481_ + rz * 0.12;
                double dy = -Math.cos(a);
                double dh = Math.sin(a);
                PhoenixMoveArt.legFire(sink, hx, hy, hz, hx + fx * dh * 0.72, hy + dy * 0.72, hz + fz * dh * 0.72, age, Math.min(1.0, age / 4.0), f.id);
            }
            default -> PhoenixMoveArt.talonBlast(sink, x, y, z, age, PhoenixMoveArt.TALON_RADIUS, f.id);
        }
    }

    static void hawk(FireMesh.Sink sink, Fx f, float age, double x, double y, double z, Vec3 at, ClientLevel level) {
        switch (f.phase) {
            case PhoenixMoves.HAWK_WRAP -> {
                if (at != null) {
                    PhoenixMoveArt.hawkFlash(sink, at.f_82479_, at.f_82480_ + 1.4, at.f_82481_, age);
                }
            }
            case PhoenixMoves.HAWK_RUSH -> {
                if (at == null || !f.on) {
                    return;
                }
                double l = Math.sqrt(f.ax * f.ax + f.ay * f.ay + f.az * f.az);
                if (l < 1.0E-3) {
                    return;
                }
                Entity e = level.m_6815_(f.user);
                Vec3 look = e != null ? e.m_20154_() : new Vec3(f.ax / l, f.ay / l, f.az / l);
                PhoenixMoveArt.hawkStreaks(sink, at.f_82479_, at.f_82480_ + 1.2, at.f_82481_, look.f_82479_, look.f_82480_, look.f_82481_, age, f.id);
                PhoenixMoveArt.fujiSheath(sink, at.f_82479_, at.f_82480_ + 1.2, at.f_82481_, look.f_82479_, look.f_82480_, look.f_82481_, age, 1.3, f.id);
            }
            case PhoenixMoves.HAWK_THROW -> {
                // 3.7.5: the one thrown goes in a blast of fire
                PhoenixBlast.explosion(sink, x, y, z, 2.6, age, f.id);
            }
            default -> {
                if (at != null) {
                    PhoenixMoveArt.hawkWhirl(sink, at.f_82479_, at.f_82480_ + 0.8, at.f_82481_, age);
                }
                PhoenixFire.touchdown(sink, x, y - 1.0, z, age * 0.7, f.id);
            }
        }
    }

    /** 3.7.3: Phoenix Inferno's fire: the wings forming, each kick, the landing burst; the whirlpool, the rise, the dive, the blast. */
    static void inferno(FireMesh.Sink sink, Fx f, float age, double x, double y, double z, Vec3 at) {
        switch (f.phase) {
            case PhoenixMoves.INFERNO_FORM, PhoenixMoves.INFERNO_LAND -> PhoenixMoveArt.burst(sink, x, y + (f.phase == PhoenixMoves.INFERNO_LAND ? 0.8 : 0.0),
                z, age, 1.0, f.id);
            case PhoenixMoves.INFERNO_KICK -> {
                double l = Math.sqrt(f.ax * f.ax + f.az * f.az);
                // the hip (on the kicking side) and the way of the kick
                double wx = l < 1.0E-3 ? 0.0 : f.ax / l;
                double wz = l < 1.0E-3 ? 1.0 : f.az / l;
                PhoenixMoveArt.kick(sink, x - wz * 0.12, y, z + wx * 0.12, wx, wz, age, f.bird, f.id);
            }
            case PhoenixMoves.VORTEX_ON -> PhoenixMoveArt.vortex(sink, x, y, z, age, PhoenixMoveArt.VORTEX_RADIUS, f.id);
            case PhoenixMoves.VORTEX_RISE -> PhoenixMoveArt.talonLeap(sink, x, y, z, age);
            case PhoenixMoves.VORTEX_DIVE -> {
                double l = Math.sqrt(f.ax * f.ax + f.ay * f.ay + f.az * f.az);
                if (at != null && f.on && l > 1.0E-3) {
                    PhoenixMoveArt.fujiSheath(sink, at.f_82479_, at.f_82480_ + 1.4, at.f_82481_, f.ax / l, f.ay / l, f.az / l, age, 1.8, f.id);
                }
            }
            default -> PhoenixMoveArt.vortexBlast(sink, x, y, z, age, PhoenixMoveArt.VORTEX_BLAST, f.id);
        }
    }

    /** 3.7.3: Bluebird's fire: the ball growing in front of the chest (the phoenix: the flames gathering, the orb), a ball in flight, its blast. */
    static void blue(FireMesh.Sink sink, Fx f, float age, double x, double y, double z, Entity user, float partial, Vec3 cam) {
        switch (f.phase) {
            case PhoenixMoves.BLUE_CHARGE -> {
                if (user == null || !f.on) {
                    return;
                }
                Vec3 eye = user.m_20299_(partial);
                Vec3 look = user.m_20252_(partial);
                double cx = eye.f_82479_ - cam.f_82479_;
                double cy = eye.f_82480_ - 0.4 - cam.f_82480_;
                double cz = eye.f_82481_ - cam.f_82481_;
                if (f.bird) {
                    // the phoenix: the flames gathering round it, the sphere growing at its chest to the size it flies at
                    PhoenixMoveArt.fujiCharge(sink, cx, cy - 0.4, cz, age, 2.4, f.id);
                    double orb = Math.min(1.0, age / 24.0);
                    PhoenixMoveArt.blueBall(sink, cx + look.f_82479_ * 2.6, cy + 0.8, cz + look.f_82481_ * 2.6, 0.6 + 1.6 * orb, age, f.id);
                } else if (selfFirst(user)) {
                    // after 4.8.2, in first person: held out under the middle of the view (it hid the crosshair 1.2 ahead of the eye)
                    PhoenixMoveArt.blueBall(sink, cx + look.f_82479_ * 2.4, cy + look.f_82480_ * 2.4 - 0.35, cz + look.f_82481_ * 2.4,
                        PhoenixMoveArt.blueSize(age) * 0.8, age, f.id);
                } else {
                    PhoenixMoveArt.blueBall(sink, cx + look.f_82479_ * 1.2, cy + look.f_82480_ * 1.2, cz + look.f_82481_ * 1.2,
                        PhoenixMoveArt.blueSize(age), age, f.id);
                }
            }
            case PhoenixMoves.BLUE_FIRE -> {
                if (!f.on) {
                    return;
                }
                double bx = x + f.ax * (age - f.moved);
                double by = y + f.ay * (age - f.moved);
                double bz = z + f.az * (age - f.moved);
                double l = Math.sqrt(f.ax * f.ax + f.ay * f.ay + f.az * f.az);
                // 3.7.6: the sphere of flames flying (no tail: "a sphere not a bird")
                PhoenixMoveArt.blueFlying(sink, bx, by, bz, l > 1.0E-3 ? f.ax / l : 0.0, l > 1.0E-3 ? f.ay / l : 0.0, l > 1.0E-3 ? f.az / l : 0.0,
                    age, f.size, f.id);
            }
            // 3.7.6: the sphere's blast, a great explosion (the bird of fire gone: "a sphere not a bird")
            default -> PhoenixMoveArt.blueBoom(sink, x, y, z, age, f.size, f.id);
        }
    }

    /**
     * After 4.8.2: the Phoenix Brand (the phoenix's V): the updraft of its climb and its sheath going up, the flare at the top, the dive
     * (the meteor round it, its trail from where it began, the mark where it will strike) and its trail left fading, the impact (its
     * rings, its blast and its pillar of fire). {@code at} the user's feet (eye-relative), or null.
     */
    static void dive(FireMesh.Sink sink, Fx f, float age, double x, double y, double z, Vec3 at, Vec3 cam, boolean first) {
        switch (f.phase) {
            case PhoenixMoves.DIVE_UP -> {
                PhoenixStrike.diveRise(sink, x, y, z, age, f.id);
                if (f.on && at != null && age < PhoenixStrike.DIVE_RISE && !first) {
                    PhoenixMoveArt.fujiSheath(sink, at.f_82479_, at.f_82480_ + 1.6, at.f_82481_, 0.0, 1.0, 0.0, age, 1.8, f.id);
                }
            }
            case PhoenixMoves.DIVE_TOP -> {
                if (at != null && f.on && !first) {
                    PhoenixStrike.diveTop(sink, at.f_82479_, at.f_82480_ + 1.6, at.f_82481_, age, f.id);
                }
            }
            case PhoenixMoves.DIVE_STRIKE -> {
                double tx = x + f.ax;
                double ty = y + f.ay;
                double tz = z + f.az;
                if (f.ended < 0.0F) {
                    PhoenixStrike.diveMark(sink, tx, ty, tz, age, Math.max(6.0, f.ticks * 0.6), f.id);
                    if (at != null) {
                        double hx = at.f_82479_;
                        double hy = at.f_82480_ + 1.6;
                        double hz = at.f_82481_;
                        double wx = tx - hx;
                        double wy = ty - hy;
                        double wz = tz - hz;
                        double l = Math.sqrt(wx * wx + wy * wy + wz * wz);
                        if (l > 1.0E-3 && first) {
                            // in first person: the rush of the dive round the view (no sheath round the eye), the trail ending behind it
                            PhoenixStrike.diveRush(sink, hx, hy, hz, wx / l, wy / l, wz / l, age, f.id);
                            PhoenixStrike.diveTrail(sink, x, y + 1.6, z, hx - wx / l * 3.0, hy - wy / l * 3.0, hz - wz / l * 3.0, 1.0, age, f.id);
                        } else if (l > 1.0E-3) {
                            PhoenixStrike.diveMeteor(sink, hx, hy, hz, wx / l, wy / l, wz / l, age, f.id);
                            PhoenixStrike.diveTrail(sink, x, y + 1.6, z, hx, hy, hz, 1.0, age, f.id);
                        }
                    }
                } else {
                    double fade = Math.max(0.0, 1.0 - (age - f.ended) / PhoenixStrike.DIVE_TRAIL);
                    PhoenixStrike.diveTrail(sink, x, y + 1.6, z, f.ex - cam.f_82479_, f.ey - cam.f_82480_, f.ez - cam.f_82481_, fade, age, f.id);
                }
            }
            default -> {
                PhoenixStrike.diveRings(sink, x, y, z, age, f.size);
                if (!first) {
                    // (in first person the eye is in the heart of it: its flash and its rings only, no fire round the eye)
                    PhoenixMoveArt.blueBoom(sink, x, y + 1.0, z, age, f.size, f.id);
                    PhoenixStrike.divePillar(sink, x, y, z, age, f.id);
                }
            }
        }
    }

    /**
     * After 4.8.2: the Phoenix Cannon (the phoenix's B): the orb charging in its open beak (where the beak was drawn: PhoenixBreath.beak),
     * the shot (its muzzle flash, the orb in flight, its beam of fire behind, left fading once it burst), its blast.
     */
    static void cannon(FireMesh.Sink sink, Fx f, float age, double x, double y, double z, Entity user, float partial, Vec3 cam) {
        switch (f.phase) {
            case PhoenixMoves.CANNON_CHARGE -> {
                if (!f.on || !(user instanceof net.minecraft.world.entity.player.Player player)) {
                    return;
                }
                double[] b = PhoenixBreath.beak(player, partial);
                PhoenixStrike.cannonCharge(sink, b[0] + b[3] * 0.5 - cam.f_82479_, b[1] + b[4] * 0.5 - cam.f_82480_, b[2] + b[5] * 0.5 - cam.f_82481_,
                    b[3], b[4], b[5], age, PhoenixStrike.charge(age), f.id);
            }
            case PhoenixMoves.CANNON_FIRE -> {
                double l = Math.sqrt(f.ax * f.ax + f.ay * f.ay + f.az * f.az);
                if (l < 1.0E-6) {
                    return;
                }
                double wx = f.ax / l;
                double wy = f.ay / l;
                double wz = f.az / l;
                PhoenixStrike.cannonMuzzle(sink, x, y, z, wx, wy, wz, age, f.id);
                double charge = f.size;
                if (f.ended < 0.0F) {
                    double run = Math.min(age, f.ticks);
                    double hx = x + f.ax * run;
                    double hy = y + f.ay * run;
                    double hz = z + f.az * run;
                    PhoenixStrike.cannonShot(sink, hx, hy, hz, wx, wy, wz, age, charge, f.id);
                    PhoenixStrike.cannonTrail(sink, x, y, z, hx, hy, hz, 1.0, charge, age, f.id);
                } else {
                    double fade = Math.max(0.0, 1.0 - (age - f.ended) / PhoenixStrike.CANNON_TRAIL);
                    PhoenixStrike.cannonTrail(sink, x, y, z, f.ex - cam.f_82479_, f.ey - cam.f_82480_, f.ez - cam.f_82481_, fade, charge, age, f.id);
                }
            }
            default -> {
                PhoenixMoveArt.blueBoom(sink, x, y, z, age, f.size, f.id);
                PhoenixStrike.diveRings(sink, x, y - 0.6, z, age, f.size * 0.7);
            }
        }
    }

    /**
     * After 4.8.2: the Blue Flame Brand on a foe (server/PhoenixMoves.brand; the message's id the foe's): small tongues of blue and gold
     * fire licking round its middle, more for each key's move on it (by), fading out at its end; burst (phase 1), a blast of fire there.
     */
    static void brand(FireMesh.Sink sink, Fx f, float age, double x, double y, double z, ClientLevel level, float partial, Vec3 cam) {
        if (f.phase != 0) {
            PhoenixBlast.explosion(sink, x, y, z, 2.0, age, f.id);
            return;
        }
        Entity body = level.m_6815_(f.id);
        if (body == null || !body.m_6084_()) {
            return;
        }
        double cx = body.f_19790_ + (body.m_20185_() - body.f_19790_) * partial - cam.f_82479_;
        double cy = body.f_19791_ + (body.m_20186_() - body.f_19791_) * partial - cam.f_82480_ + body.m_20206_() * 0.5;
        double cz = body.f_19792_ + (body.m_20189_() - body.f_19792_) * partial - cam.f_82481_;
        int keys = Math.max(1, Math.round(f.size > 0.0 ? (float) f.size : 1.0F));
        PhoenixMoveArt.brand(sink, cx, cy, cz, body.m_20205_(), body.m_20206_(), keys, age, f.ticks, f.id);
    }

    static void clear() {
        FX.clear();
        ACTS.clear();
        WINGS.clear();
        PhoenixBreath.clear();
    }
}
