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
package com.hexhaki.piece.client.ironfist;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gura.GuraArt;
import com.hexhaki.piece.ironfist.GalaxyArt;
import com.hexhaki.piece.ironfist.GalaxyKeys;
import com.hexhaki.piece.ironfist.IronArt;
import com.hexhaki.piece.ironfist.IronMove;
import com.hexhaki.piece.ironfist.IronSounds;
import com.hexhaki.piece.network.C2SStyleAction;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.IronFist;
import com.hexhaki.piece.ui.GalaxyKeysView;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Galaxy Impact as every client sees it, and its cutscene on the user's own screen (server/IronFist sends its phases as S2CUoFx kind
 * IronFist.IMPACT; client/ironfist/IronFx hands them here and draws through {@link #draw}).
 * <p>The cutscene, all in the third person: a close-up in front of the face as the user raises the fist before it and looks at it while it
 * starts to glow, slowly pushed in; then, pulled back and down with the body, a low shot in front of the crouch, the leap filmed from the ground as the body shoots fist first {@link IronMove#IMPACT_HEIGHT} blocks into the sky,
 * the galaxy opening overhead seen from below the raised fist, then a shot from below and behind, the galaxy filling the sky over the
 * body, while the keys run ({@link GalaxyKeys}, drawn by {@link GalaxyKeysView}): ten arrows, the arrow keys or W, A, S and D, each to be
 * pressed in time. Every hit pours the galaxy into the fist; the faster the keys, the sooner the punch. A perfect run plays the whole
 * cinematic: a push in low on the raised fist as the galaxy is poured into it, the punch straight down at the world below, the camera
 * following the force down to the ground, a wide shot of the dome, and back to
 * the player's own camera for the way down. A wrong key or a slow one throws the punch at once: weaker and smaller, filmed from the
 * player's own camera.
 * <p>Every shot is kept clear of blocks (client/dragon/DragonCamera.clip) and blended into the next where it would otherwise jump; the
 * player's own camera comes back exactly as it was.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class GalaxyFx {
    /** One user's Galaxy Impact as this client knows it (clock ticks; -1 for what has not come yet). */
    static final class Run {
        final int user;
        final long born;
        final int seed;
        final Vec3 feet;
        /** The way the user faced when it began (flat, unit): the shots are placed by it. */
        final Vec3 facing;
        final int longest;
        long release = -1;
        double power = 1.0;
        long punch = -1;
        Vec3 struck;
        double drop;
        double dome = IronMove.IMPACT_DOME;
        int hits;
        long lastHit = -1;

        Run(int user, long born, int seed, Vec3 feet, Vec3 facing, int longest) {
            this.user = user;
            this.born = born;
            this.seed = seed;
            this.feet = feet;
            this.facing = facing;
            this.longest = longest;
        }

        boolean perfect() {
            return this.power >= 1.0;
        }

        /** When the move is over for the body (clock): the way down done. */
        long over() {
            if (this.punch >= 0) {
                return this.punch + IronMove.impactHang(this.power) + IronMove.IMPACT_DOWN;
            }
            if (this.release >= 0) {
                return this.release + IronMove.impactAfter(this.power);
            }
            return this.born + this.longest;
        }
    }

    static final Map<Integer, Run> RUNS = new HashMap<>();
    /** One's own keys (null until they come up) and what has been told to the server. */
    static GalaxyKeys keys;
    static boolean sent;
    static int told;
    /** The player's own camera type before the cutscene took it over. */
    static CameraType saved;
    /** How long the white of the dome stays on the screen, and how far off it is seen. */
    static final double WHITE_TICKS = 14.0;
    static final double SEEN = 600.0;

    private GalaxyFx() {
    }

    static long clock() {
        return IronFx.clock;
    }

    static Run own() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self == null ? null : RUNS.get(self.m_19879_());
    }

    // ------------------------------------------------------------------------------------------------------ the server's word

    static void accept(S2CUoFx m, int phase, Vec3 at, Vec3 a) {
        int user = m.user();
        boolean self = IronFx.self(user);
        long now = clock();
        Run run = RUNS.get(user);
        switch (phase) {
            case 1 -> {
                RUNS.put(user, new Run(user, now, m.id(), at, IronFx.unit(new Vec3(a.f_82479_, 0, a.f_82481_)), m.ticks()));
                if (self) {
                    keys = null;
                    sent = false;
                    told = 0;
                    com.hexhaki.piece.client.LoopSound.play(IronSounds.RUMBLE, Minecraft.m_91087_().f_91074_, 0.8F, 0.6F, true, true, 1.0,
                        () -> {
                            Run r = own();
                            return r != null && r.punch < 0;
                        });
                }
            }
            case 4 -> {
                if (run != null && !self) {
                    run.hits = Math.max(run.hits, Math.round(m.by()));
                    run.lastHit = now;
                }
            }
            case 3 -> {
                if (run != null) {
                    if (run.release < 0) {
                        run.release = now;
                    }
                    run.power = m.by();
                    run.dome = m.size();
                    if (self && keys != null && !keys.ended()) {
                        keys = null; // the server threw it by itself (the keys never reached it in time)
                        sent = true;
                    }
                }
            }
            case 2 -> {
                if (run != null) {
                    run.punch = now;
                    run.struck = at;
                    run.drop = m.by();
                    run.dome = m.size();
                    run.power = m.ticks() / 100.0;
                    if (run.release < 0) {
                        run.release = now - IronMove.impactWindup(run.power);
                    }
                }
            }
            default -> {
                RUNS.remove(user);
                if (self) {
                    keys = null;
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    /** IronFx's tick: the keys' time, the runs forgotten when long over, the camera type. */
    static void tick(Minecraft minecraft, ClientLevel level) {
        long now = clock();
        Run own = own();
        if (own != null && own.release < 0) {
            double t = now - own.born;
            if (keys == null && t >= IronMove.IMPACT_KEYS_FROM) {
                keys = new GalaxyKeys(own.seed, now);
            }
            if (keys != null && keys.tick(now)) {
                missed(minecraft);
            }
            if (keys != null && keys.ended()) {
                release(own, now);
            }
        }
        RUNS.values().removeIf(r -> now > (r.punch >= 0 ? r.punch + 200 : r.born + r.longest + 40) || level.m_6815_(r.user) == null);
        cinema(minecraft);
    }

    /** One's own run over: told to the server, the punch on its way. */
    static void release(Run own, long now) {
        if (!sent) {
            sent = true;
            PieceNetwork.toServer(new C2SStyleAction(IronFist.GALAXY + keys.hits()));
        }
        own.release = now;
        own.power = IronMove.impactPower(keys.hits());
        own.hits = keys.hits();
    }

    static void missed(Minecraft minecraft) {
        com.hexhaki.piece.client.LoopSound.play(IronSounds.SLAM, minecraft.f_91074_, 1.0F, 0.55F, false, false, 1.0, () -> true);
    }

    /** The keys pressed while they run: the arrow keys or W, A, S and D (and nothing else is done with them meanwhile). */
    @SubscribeEvent
    public static void key(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (keys == null || keys.ended() || event.getAction() != 1 || minecraft.f_91080_ != null || minecraft.f_91074_ == null) {
            return;
        }
        int arrow = GalaxyKeys.arrow(event.getKey());
        if (arrow < 0) {
            return;
        }
        long now = clock();
        int result = keys.press(arrow, now);
        Run own = own();
        if (result == GalaxyKeys.HIT) {
            if (own != null) {
                own.hits = keys.hits();
                own.lastHit = now;
            }
            int hits = keys.hits();
            com.hexhaki.piece.client.LoopSound.play(IronSounds.IRON, minecraft.f_91074_, 0.7F, 0.9F + 0.07F * hits, false, false, 1.0,
                () -> true);
            if (hits < GalaxyKeys.COUNT && hits > told) {
                told = hits;
                PieceNetwork.toServer(new C2SStyleAction(IronFist.GALAXY_HIT + hits));
            }
        } else if (result == GalaxyKeys.MISS) {
            missed(minecraft);
        }
        if (own != null && keys.ended() && own.release < 0) {
            release(own, now);
        }
    }

    // ------------------------------------------------------------------------------------------------------ one's own body

    /** Whether one's own body is carried by Galaxy Impact now. */
    static boolean riding() {
        Run own = own();
        return own != null && clock() < own.over();
    }

    /** One's own body this tick: still through the crouch, shot up, held in the sky, brought down after the punch. */
    static void ride(LocalPlayer self) {
        Run own = own();
        if (own == null || self == null || !self.m_6084_() || self.m_20159_()) {
            return;
        }
        long now = clock();
        if (now >= own.over()) {
            return;
        }
        double up;
        if (own.punch >= 0) {
            up = IronMove.impactDescent(now + 1 - own.punch, own.power);
        } else {
            up = IronMove.impactRise(now + 1 - own.born);
        }
        Vec3 want = own.feet.m_82520_(0, up, 0);
        Vec3 step = want.m_82546_(self.m_20182_());
        self.m_20334_(step.f_82479_, step.f_82480_, step.f_82481_);
        self.f_19789_ = 0.0F;
    }

    // ------------------------------------------------------------------------------------------------------ the cutscene's camera

    /** Shots: where the camera is round the body (cylindrical, about the body's axis, turned from the facing) and where it looks. */
    record Shot(double turn, double out, double up, double lookUp) {
    }

    /** Below the body, in front and to the right, looking up past the raised fist into the galaxy opening overhead. */
    static final Shot BELOW = new Shot(Math.toRadians(60.0), 9.0, -7.0, 3.5);
    /** Below and behind the body, the galaxy filling the sky over it, while the keys run (it drifts round slowly). */
    static final Shot KEYS = new Shot(Math.toRadians(180.0), 10.0, -3.5, 3.0);
    /** A perfect run: pushed in low on the raised fist, in front and to the right, as the galaxy is poured into it. */
    static final Shot GATHER = new Shot(Math.toRadians(55.0), 5.2, 0.0, 1.6);
    /** How long the blends from the galaxy's opening to the keys, and from a broken run back to the player's camera, last (ticks). */
    static final double BLEND_KEYS = 12.0;
    /** The look at the fist: a close-up turned this far toward the body's left from straight in front, pushed in from OPEN_OUT to
     *  OPEN_OUT - OPEN_PUSH, looking at a point between the raised fist and the face (OPEN_AIM up, OPEN_SIDE to the right). */
    static final double OPEN_TURN = Math.toRadians(16.0);
    static final double OPEN_OUT = 1.9;
    static final double OPEN_PUSH = 0.5;
    static final double OPEN_AIM = 1.45;
    static final double OPEN_SIDE = 0.14;
    /** The pull back from the close-up into the crouch's shot as the body drops (ticks). */
    static final double OPEN_BLEND = 5.0;
    /** How far out the crane swings on its way round under the body from the opening shot to the keys'. */
    static final double SWING = 3.0;
    static final double BLEND_BACK = 12.0;
    /** The force followed down from this far off its line; the dome then filmed from this far and this high over the ground. */
    static final double FOLLOW = 24.0;
    static final double WIDE = 78.0;
    static final double WIDE_UP = 26.0;
    static final double WIDE_TICKS = 22.0;

    /** Whether one's own cutscene is on (third person, the camera filmed). */
    static boolean filming(Minecraft minecraft) {
        Run own = own();
        return own != null && clock() < own.over() + 1;
    }

    /** The third person through the whole cutscene, the player's own camera type back at the end. */
    static void cinema(Minecraft minecraft) {
        Run own = own();
        boolean on = filming(minecraft);
        if (on) {
            if (saved == null) {
                saved = minecraft.f_91066_.m_92176_();
            }
            if (minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK) {
                minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
            }
        } else if (saved != null) {
            minecraft.f_91066_.m_92157_(saved);
            saved = null;
        }
    }

    static double smooth(double t) {
        double u = t < 0.0 ? 0.0 : t > 1.0 ? 1.0 : t;
        return u * u * (3.0 - 2.0 * u);
    }

    static Vec3 lerp(Vec3 a, Vec3 b, double u) {
        return a.m_82549_(b.m_82546_(a).m_82490_(u));
    }

    /** A shot's camera place about the body's feet {@code body}, turned {@code drift} more. */
    static Vec3 place(Shot s, Run r, Vec3 body, double drift) {
        double a = Math.atan2(r.facing.f_82481_, r.facing.f_82479_) + s.turn + drift;
        return body.m_82520_(Math.cos(a) * s.out, s.up, Math.sin(a) * s.out);
    }

    /** Two shots blended (in angle, distance and height about the body, so a crane move swings round the galaxy's rim, never through it). */
    static Vec3[] blend(Shot a, Shot b, double u, Run r, Vec3 body, double driftA, double driftB, double swing) {
        double e = smooth(u);
        double turnA = a.turn + driftA;
        double turnB = b.turn + driftB;
        double d = Math.IEEEremainder(turnB - turnA, 2 * Math.PI);
        double turn = turnA + d * e;
        double out = a.out + (b.out - a.out) * e + swing * Math.sin(Math.PI * e);
        double up = a.up + (b.up - a.up) * e;
        double look = a.lookUp + (b.lookUp - a.lookUp) * e;
        double base = Math.atan2(r.facing.f_82481_, r.facing.f_82479_);
        Vec3 cam = body.m_82520_(Math.cos(base + turn) * out, up, Math.sin(base + turn) * out);
        return new Vec3[] {cam, body.m_82520_(0, look, 0)};
    }

    /** The look at the fist, {@code t} ticks in: the close-up in front of the face and the raised fist, pushed in slowly. */
    static Vec3[] look(Run r, Vec3 body, double t) {
        Vec3 f = r.facing;
        Vec3 right = new Vec3(-f.f_82481_, 0, f.f_82479_);
        double out = OPEN_OUT - OPEN_PUSH * smooth(t / IronMove.IMPACT_LOOK);
        Vec3 aim = body.m_82549_(right.m_82490_(OPEN_SIDE)).m_82549_(f.m_82490_(0.15)).m_82520_(0, OPEN_AIM, 0);
        Vec3 way = f.m_82490_(Math.cos(OPEN_TURN)).m_82549_(right.m_82490_(-Math.sin(OPEN_TURN)));
        return new Vec3[] {aim.m_82549_(way.m_82490_(out)).m_82520_(0, -0.08, 0), aim};
    }

    /** The player's own third-person camera (4 blocks behind the eye along the look). */
    static Vec3[] plain(Entity self, float partial) {
        Vec3 eye = self.m_20299_(partial);
        Vec3 look = self.m_20252_(partial);
        return new Vec3[] {eye.m_82546_(look.m_82490_(4.0)), eye};
    }

    /**
     * The camera's place and the point it looks at, {@code t} ticks into one's own run, or null for the player's own camera. The feet's
     * place {@code body} this frame.
     */
    static Vec3[] shot(Entity self, Run r, double t, float partial) {
        Vec3 body = self.m_20318_(partial);
        Vec3 f = r.facing;
        Vec3 right = new Vec3(-f.f_82481_, 0, f.f_82479_);
        double now = clock() + partial;
        if (t < IronMove.IMPACT_LOOK) {
            return look(r, body, Math.max(0.0, t));
        }
        if (t < IronMove.IMPACT_JUMP) {
            // the crouch: low in front and to the left, pushing in a little on the coiled body, pulled back into from the close-up
            double u = (t - IronMove.IMPACT_LOOK) / (IronMove.IMPACT_JUMP - IronMove.IMPACT_LOOK);
            double out = 4.0 - 0.6 * smooth(u);
            Vec3 cam = r.feet.m_82549_(f.m_82490_(out)).m_82549_(right.m_82490_(-1.5)).m_82520_(0, 0.45, 0);
            Vec3 at = body.m_82520_(0, 0.9, 0);
            double back = smooth((t - IronMove.IMPACT_LOOK) / OPEN_BLEND);
            if (back < 1.0) {
                Vec3[] close = look(r, body, IronMove.IMPACT_LOOK);
                return new Vec3[] {lerp(close[0], cam, back), lerp(close[1], at, back)};
            }
            return new Vec3[] {cam, at};
        }
        if (t < IronMove.IMPACT_TOP) {
            // the leap, filmed from the ground: the camera left there, rising a little after the body as it shoots up
            double u = (t - IronMove.IMPACT_JUMP) / (IronMove.IMPACT_TOP - IronMove.IMPACT_JUMP);
            Vec3 cam = r.feet.m_82549_(f.m_82490_(9.0)).m_82549_(right.m_82490_(-4.0)).m_82520_(0, 1.2 + 18.0 * smooth(u), 0);
            return new Vec3[] {cam, body.m_82520_(0, 1.0, 0)};
        }
        boolean keysUp = r.release < 0 || r.release - r.born > t;
        double drift = 0.004 * Math.max(0.0, t - IronMove.IMPACT_KEYS_FROM);
        if (keysUp) {
            if (t < IronMove.IMPACT_KEYS_FROM - BLEND_KEYS / 2) {
                double slow = 0.006 * (t - IronMove.IMPACT_TOP);
                return new Vec3[] {place(BELOW, r, body, slow), body.m_82520_(0, BELOW.lookUp, 0)};
            }
            double u = (t - (IronMove.IMPACT_KEYS_FROM - BLEND_KEYS / 2)) / BLEND_KEYS;
            if (u < 1.0) {
                return blend(BELOW, KEYS, u, r, body, 0.006 * (t - IronMove.IMPACT_TOP), drift, SWING);
            }
            return new Vec3[] {place(KEYS, r, body, drift), body.m_82520_(0, KEYS.lookUp, 0)};
        }
        double since = t - (r.release - r.born);
        double held = r.release - r.born - IronMove.IMPACT_KEYS_FROM;
        double keyDrift = 0.004 * Math.max(0.0, held);
        if (!r.perfect()) {
            // a broken run: straight back to the player's own camera
            Vec3[] own = plain(self, partial);
            Vec3[] from = {place(KEYS, r, body, keyDrift), body.m_82520_(0, KEYS.lookUp, 0)};
            double u = smooth(since / BLEND_BACK);
            if (u >= 1.0) {
                return null;
            }
            return new Vec3[] {lerp(from[0], own[0], u), lerp(from[1], own[1], u)};
        }
        double windup = IronMove.impactWindup(r.power);
        if (r.punch < 0 || since < windup) {
            // the galaxy gathered into the fist: pushed in on it
            double u = Math.min(1.0, since / windup);
            return blend(KEYS, GATHER, u, r, body, keyDrift, 0.0, 0.0);
        }
        double a = now - r.punch;
        double land = r.drop / IronMove.IMPACT_FALL;
        Vec3 fist = body.m_82520_(0, 1.3, 0);
        Vec3 side = right;
        if (a < land + 2.0) {
            // the force followed down from the side, the camera falling with its head
            double head = Math.min(r.drop, a * IronMove.IMPACT_FALL);
            double catchUp = smooth(a / 4.0);
            Vec3 gathered = place(GATHER, r, body, 0.0);
            Vec3 follow = fist.m_82549_(side.m_82490_(FOLLOW)).m_82549_(f.m_82490_(6.0)).m_82520_(0, -head + 6.0, 0);
            Vec3 cam = lerp(gathered, follow, catchUp);
            Vec3 look = lerp(fist, fist.m_82520_(0, -head - 2.0, 0), catchUp);
            return new Vec3[] {cam, look};
        }
        double hang = IronMove.impactHang(r.power);
        Vec3 ground = r.struck != null ? r.struck : r.feet;
        Vec3 near = ground.m_82549_(side.m_82490_(FOLLOW)).m_82549_(f.m_82490_(6.0)).m_82520_(0, 8.0, 0);
        double turn = Math.atan2(side.f_82481_, side.f_82479_) + 0.004 * (a - land);
        Vec3 wide = ground.m_82520_(Math.cos(turn) * WIDE, WIDE_UP, Math.sin(turn) * WIDE);
        double out = smooth((a - land - 2.0) / WIDE_TICKS);
        Vec3 cam = lerp(near, wide, out);
        Vec3 look = ground.m_82520_(0, 2.0 + 6.0 * out, 0);
        double back = (a - hang + 4.0) / 16.0;
        if (back > 0.0) {
            // the way down: back to the player's own camera
            Vec3[] own = plain(self, partial);
            double u = smooth(back);
            if (u >= 1.0) {
                return null;
            }
            return new Vec3[] {lerp(cam, own[0], u), lerp(look, own[1], u)};
        }
        return new Vec3[] {cam, look};
    }

    /** client/dragon/DragonCamera (through IronFx.camera): one's own camera through the cutscene, or null. */
    static Vec3 camera(Entity entity, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        Run own = own();
        if (entity != minecraft.f_91074_ || own == null || minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return null;
        }
        Vec3[] s = shot(entity, own, clock() - own.born + partial, partial);
        if (s == null) {
            return null;
        }
        return com.hexhaki.piece.client.dragon.DragonCamera.shot(entity, s[1], s[0]);
    }

    @SubscribeEvent
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        Run own = own();
        if (own == null || minecraft.f_91074_ == null || minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return;
        }
        float partial = (float) event.getPartialTick();
        Vec3[] s = shot(minecraft.f_91074_, own, clock() - own.born + partial, partial);
        if (s == null) {
            return;
        }
        Vec3 cam = com.hexhaki.piece.client.dragon.DragonCamera.shot(minecraft.f_91074_, s[1], s[0]);
        Vec3 to = s[1].m_82546_(cam);
        double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
        if (flat < 1.0E-4 && Math.abs(to.f_82480_) < 1.0E-4) {
            return;
        }
        event.setYaw((float) Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_)));
        event.setPitch((float) Math.max(-89.0, Math.min(89.0, -Math.toDegrees(Math.atan2(to.f_82480_, flat)))));
    }

    /** The leap widens the view as the body shoots up, and the punch's flash does for a moment. */
    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        Run own = own();
        if (own == null || !event.usedConfiguredFov()) {
            return;
        }
        double t = clock() - own.born + event.getPartialTick();
        double kick = 0.0;
        if (t > IronMove.IMPACT_JUMP && t < IronMove.IMPACT_TOP + 10) {
            double u = (t - IronMove.IMPACT_JUMP) / (IronMove.IMPACT_TOP + 10 - IronMove.IMPACT_JUMP);
            kick = 14.0 * Math.sin(Math.PI * u) * (1.0 - u * 0.5);
        }
        if (own.punch >= 0) {
            double a = clock() - own.punch + event.getPartialTick();
            if (a >= 0.0 && a < 8.0) {
                kick = Math.max(kick, (own.perfect() ? 10.0 : 5.0) * (1.0 - a / 8.0));
            }
        }
        if (Math.abs(kick) > 0.01) {
            event.setFOV(event.getFOV() + kick);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the screen

    /** How dark the world goes round a Galaxy Impact charging near, and how white its blast lights it (0 to 1 each). */
    static void screen(Minecraft minecraft, float partial, double[] out) {
        out[0] = 0.0;
        out[1] = 0.0;
        if (minecraft.f_91074_ == null) {
            return;
        }
        Vec3 eye = minecraft.f_91074_.m_20299_(partial);
        double now = clock() + partial;
        for (Run r : RUNS.values()) {
            double t = now - r.born;
            if (r.feet.m_82554_(eye) < 200.0 && t > IronMove.IMPACT_TOP && (r.punch < 0 || now < r.punch + 2)) {
                double charge = IronMove.impactCharge(t, r.hits);
                double fade = r.release < 0 ? 1.0 : Math.max(0.0, 1.0 - (now - r.release) / 14.0);
                out[0] = Math.max(out[0], (0.18 + 0.27 * charge) * smooth((t - IronMove.IMPACT_TOP) / 16.0) * Math.max(fade, r.perfect() ? 1.0 : 0.0));
            }
            if (r.punch >= 0 && r.struck != null) {
                double a = now - r.punch - (r.drop / IronMove.IMPACT_FALL + 4.0);
                double d = r.struck.m_82554_(eye);
                if (a >= 0.0 && a < WHITE_TICKS && d < SEEN) {
                    double strength = r.perfect() ? 0.9 : 0.4;
                    out[1] = Math.max(out[1], strength * (1.0 - a / WHITE_TICKS) * Math.max(0.2, 1.0 - d / SEEN));
                }
            }
        }
    }

    private static final double[] SCREEN = new double[2];

    static void overlay(net.minecraft.client.gui.GuiGraphics graphics, int width, int height, float partial) {
        if (RUNS.isEmpty()) {
            return;
        }
        screen(Minecraft.m_91087_(), partial, SCREEN);
        if (SCREEN[0] > 0.01) {
            graphics.m_280509_(0, 0, width, height, (int) (SCREEN[0] * 255) << 24 | 0x0A0204);
        }
        if (SCREEN[1] > 0.01) {
            graphics.m_280509_(0, 0, width, height, (int) (SCREEN[1] * 255) << 24 | 0xFFF6DC);
        }
    }

    private static final GalaxyKeysView.State VIEW = new GalaxyKeysView.State();

    /** The keys over everything else while they run, and a moment after (its verdict). */
    static void keysOverlay(net.minecraft.client.gui.GuiGraphics graphics, int width, int height, float partial) {
        GalaxyKeys k = keys;
        Run own = own();
        if (k == null || own == null) {
            return;
        }
        double now = clock() + partial;
        double since = k.ended() ? now - k.endedAt() : -1.0;
        if (since > GalaxyKeysView.FADE) {
            return;
        }
        GalaxyKeysView.State s = VIEW;
        s.keys = k.keys();
        s.hits = k.hits();
        s.missed = k.missed();
        s.left = k.left(now);
        s.sinceHit = k.sinceHit(now);
        s.age = now - own.born - IronMove.IMPACT_KEYS_FROM;
        s.shown = smooth(s.age / 8.0);
        s.since = since;
        s.perfect = k.perfect();
        Minecraft minecraft = Minecraft.m_91087_();
        GalaxyKeysView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width, height, s);
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerGalaxyKeys(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_galaxy_keys", (gui, graphics, partialTick, width, height) -> keysOverlay(graphics, width, height,
                partialTick));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    static boolean empty() {
        return RUNS.isEmpty();
    }

    private static final GalaxyArt.Beat BEAT = new GalaxyArt.Beat();

    static GalaxyArt.Beat beat(Run r, double now) {
        GalaxyArt.Beat b = BEAT;
        b.t = now - r.born;
        b.release = r.release < 0 ? Double.NaN : r.release - r.born;
        b.power = r.power;
        b.windup = IronMove.impactWindup(r.power);
        b.punch = r.punch < 0 ? Double.NaN : r.punch - r.born;
        b.charge = IronMove.impactCharge(b.t, r.hits);
        b.sinceHit = r.lastHit < 0 ? 1.0E9 : now - r.lastHit;
        return b;
    }

    /** Every Galaxy Impact in sight (IronFx.draw, eye-centred on {@code cam}). */
    static void draw(FireMesh.Sink sink, Minecraft minecraft, ClientLevel level, Vec3 cam, float partial) {
        double now = clock() + partial;
        for (Run r : RUNS.values()) {
            Entity user = level.m_6815_(r.user);
            if (user == null || IronFx.far(r.feet, cam, IronFx.FAR_IMPACT)) {
                continue;
            }
            run(sink, minecraft, user, r, now, partial, cam);
        }
    }

    static void run(FireMesh.Sink sink, Minecraft minecraft, Entity user, Run r, double now, float partial, Vec3 cam) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        GalaxyArt.Beat b = beat(r, now);
        double t = b.t;
        double x = r.feet.f_82479_ - cx;
        double y = r.feet.f_82480_ - cy;
        double z = r.feet.f_82481_ - cz;
        Vec3 fist = IronFx.fist(minecraft, user, partial);
        double fx = fist.f_82479_ - cx;
        double fy = fist.f_82480_ - cy;
        double fz = fist.f_82481_ - cz;
        boolean punched = r.punch >= 0;
        // the look at the fist and the crouch: the fist starts to glow and spark (the ground left alone: nothing at the feet in the close-up)
        if (t < IronMove.IMPACT_JUMP) {
            double glow = smooth(t / IronMove.IMPACT_LOOK);
            IronArt.fistGlow(sink, fx, fy, fz, 0.15 + 0.35 * glow, now, r.seed);
            if (t > 6.0) {
                IronArt.sparks(sink, fx, fy, fz, 0.35 + 0.3 * glow, t, r.seed);
            }
        } else if (t < IronMove.IMPACT_JUMP + 24) {
            // the leap: the ground blown out under the feet
            double a = t - IronMove.IMPACT_JUMP;
            double u = Math.min(1.0, a / 18.0);
            IronArt.groundRing(sink, x, y, z, 1.0 + 30.0 * (1.0 - (1.0 - u) * (1.0 - u)), 0.85 * (1.0 - u));
            IronArt.dustWall(sink, x, y, z, 2.0 + 18.0 * u, 3.0, 0.6 * (1.0 - u), now, r.seed);
            GuraArt.quake(sink, x, y, z, 9.0, 1.0, a, r.seed);
        }
        if (t >= IronMove.IMPACT_JUMP && t < IronMove.IMPACT_TOP + 4) {
            Vec3 body = user.m_20318_(partial).m_82520_(0, 1.0, 0);
            double speed = Math.max(0.3, IronMove.impactRise(t + 1) - IronMove.impactRise(t));
            IronArt.trail(sink, body.f_82479_ - cx, body.f_82480_ - cy, body.f_82481_ - cz, 0, 1, 0, speed, 0.55, t, r.seed);
        }
        // in the sky: the fist charged by the galaxy, brighter with every key; the galaxy itself, the punch's force
        if (t >= IronMove.IMPACT_TOP && (!punched || now < r.punch + 3)) {
            double pulse = b.sinceHit < GalaxyArt.PULSE ? 0.35 * (1.0 - b.sinceHit / GalaxyArt.PULSE) : 0.0;
            double gather = Double.isNaN(b.release) ? 0.0 : GalaxyArt.collapse(b);
            IronArt.fistGlow(sink, fx, fy, fz, Math.min(1.0, 0.3 + 0.6 * b.charge + pulse + 0.4 * gather), now, r.seed);
        }
        Vec3 feet = user.m_20318_(partial);
        double drop = punched ? r.drop : Math.max(1.0, fist.f_82480_ - r.feet.f_82480_);
        GalaxyArt.scene(sink, b, feet.f_82479_ - cx, feet.f_82480_ - cy, feet.f_82481_ - cz, fx, fy, fz, drop, now, r.seed);
        if (punched && r.struck != null) {
            strike(sink, r, now, cx, cy, cz);
        }
    }

    /** Where the force lands: the point, the ground drawn in, the quake, the dome, the rings, the dust, and a perfect run's galaxy. */
    static void strike(FireMesh.Sink sink, Run r, double now, double cx, double cy, double cz) {
        double age = now - r.punch;
        double land = r.drop / IronMove.IMPACT_FALL;
        double x = r.struck.f_82479_ - cx;
        double y = r.struck.f_82480_ - cy;
        double z = r.struck.f_82481_ - cz;
        double dome = r.dome;
        double size = dome / IronMove.IMPACT_DOME;
        double a = age - land;
        if (a >= 0.0 && a < 8.0) {
            IronArt.point(sink, x, y + 0.5, z, (1.2 + a * 0.3) * Math.max(0.5, size), 1.0 - Math.max(0.0, a - 4.0) / 4.0, now, r.seed);
            double pull = Math.min(1.0, a / 4.0);
            IronArt.groundRing(sink, x, y, z, 10.0 * size * (1.0 - pull) + 0.5, 0.6 * (1.0 - pull));
        }
        if (a >= 0.0) {
            GuraArt.quake(sink, x, y, z, dome, 1.0, a * 0.8, r.seed);
            if (r.perfect()) {
                GalaxyArt.bloom(sink, x, y, z, a, now, r.seed);
            }
        }
        double b = a - 4.0;
        if (b < 0.0) {
            return;
        }
        double ticks = IronMove.impactDomeTicks(r.power);
        double u = Math.min(1.0, b / ticks);
        double grow = 1.0 - (1.0 - u) * (1.0 - u);
        double domeFade = b <= ticks ? 1.0 : Math.max(0.0, 1.0 - (b - ticks) / 18.0);
        IronArt.dome(sink, x, y, z, dome * grow, domeFade, now, r.seed);
        // the rings over the ground at their own speeds, the fastest far beyond the dome
        double[] reach = {dome * 1.05, 90.0 * size, 140.0 * size};
        double[] speed = {ticks, 26.0, 22.0};
        for (int k = 0; k < 3; k++) {
            double v = b / speed[k];
            if (v < 1.0) {
                IronArt.groundRing(sink, x, y, z, reach[k] * (1.0 - (1.0 - v) * (1.0 - v)), 0.8 * (1.0 - v));
            }
        }
        // one wall of dust following the dome out, then lingering over the battlefield
        double dustAlpha = Math.min(0.75, b / 6.0) * Math.max(0.0, 1.0 - (b - 60.0) / 90.0);
        IronArt.dustWall(sink, x, y, z, dome * grow * 0.96, (6.0 + 8.0 * grow) * Math.max(0.5, size), dustAlpha, now, r.seed);
    }

    static void clear() {
        RUNS.clear();
        keys = null;
        restore();
    }

    static void restore() {
        if (saved != null) {
            Minecraft.m_91087_().f_91066_.m_92157_(saved);
            saved = null;
        }
    }
}
