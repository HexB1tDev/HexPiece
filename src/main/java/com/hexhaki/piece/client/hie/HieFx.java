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
package com.hexhaki.piece.client.hie;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.hie.GlacierArt;
import com.hexhaki.piece.hie.HieArt;
import com.hexhaki.piece.hie.HieSounds;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.HieMoves;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Hie Hie no Mi's moves as every client sees them (server/HieMoves sends S2CUoFx kinds 120 to 159; client/dragon/UoFx hands them here).
 * The frozen ground, and the core of every spire of Ice Age, is real ice the server puts in the world. Frozen bodies and the Ice Ball are
 * hie/HieArt's cut crystal, cracking and shattering, and the frost the cold blows leave creeps over a body as it turns blue; whatever
 * strikes, erupts or flies is hie/GlacierArt's: the partisans, the pheasant, the orb, spires bursting out of what was struck, Ice Age's
 * front and the field it raises, the skates' spray, the cold about the body of ice. All of it is drawn once a frame after the particles
 * through the game's own debugQuads type (alpha blended, depth tested, no culling; never additive, which some devices draw opaque),
 * eye-centred. Also here: the orb and the iced fist in the first-person hand's own pass (client/HandPass), one's own body carried by the
 * game's own movement (Ice Time's lunge, the skate), the loops held while ice gathers and while the skates go (client/LoopSound: faded out
 * the moment it ends), the attack button given back to the game's punch.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class HieFx {
    private static long clock;
    private static boolean kitAdded;

    /** One effect in the world. */
    record Spot(int kind, int id, int user, Vec3 at, Vec3 dir, Vec3 b, double size, int ticks, long born) {
    }

    /** A body frozen: where its feet are held, its half width and height, when it froze, how long it is held, inside an Ice Ball. */
    record Frozen(Vec3 at, double half, double height, long born, int life, boolean ball) {
        long until() {
            return this.born + this.life + 2;
        }
    }

    /** An Ice Ball's crystal prison: its middle, its radius, when it formed, how long it holds. */
    record Ball(Vec3 at, double radius, long born, int life, int seed) {
    }

    /** The frost on a body: how far it has spread (0 to 1), from the arm that struck, since and until when. */
    record Frost(double fraction, boolean arm, long since, long until) {
    }

    /** A spot's kind for a crystal shattering (a frozen body's, the Ice Ball's): out of the server's kinds. */
    static final int CRYSTAL = -1;

    /**
     * Ice Age running over the ground: where, its way, half width, reach, the ground's height under its front, and each of its spires
     * (hie/GlacierArt.ageSpire): {x, y, z of its foot, its way out (x, z), how tall, its lean, the tick the front is there, the blocks of its core},
     * its y worked out as the front comes to it.
     */
    record Sheet(Vec3 at, double fx, double fz, double half, double reach, double[] heights, double[][] spires, long born, int seed) {
    }

    static final int MOST_SPOTS = 96;
    /**
     * A frame draws at most so many frozen bodies, frosted bodies and crystal shatterings in full, and every one past {@link #LITE_FAR}
     * blocks cheaply (hie/HieArt.lite): a crowd frozen by Ice Age stays in the phone's budget.
     */
    static final int FULL_FROZEN = 6;
    static final int FULL_FROSTS = 6;
    static final int FULL_SHATTERS = 4;
    static final double LITE_FAR = 24.0;
    static final double FAR = 160.0;
    /** So many bodies freezing at once throw their cold and snow about; past them only the mark flashes. */
    static final int FULL_FREEZES = 5;
    /** Those with the body of ice near enough to be seen in their own cold, looked up every so many ticks. */
    static final int COLD_EVERY = 10;
    static final double COLD_FAR = 32.0;
    /** Ice Age's front: across its width so many points, out along its reach a height every so many blocks. */
    static final int SHEET_ACROSS = 9;
    static final double SHEET_STEP = 2.0;
    private static final List<Spot> SPOTS = new ArrayList<>();
    private static final List<Ball> BALLS = new ArrayList<>();
    private static final List<Sheet> SHEETS = new ArrayList<>();
    /** Everyone skating the Ice Road: since when (client ticks), until when at most. */
    static final Map<Integer, long[]> SKATERS = new HashMap<>();
    static final Map<Integer, Frozen> FROZEN = new HashMap<>();
    static final Map<Integer, Frost> FROSTS = new HashMap<>();
    /** Partisan's spears formed round each user: the tick each slot's spear took shape (-1: none). */
    static final Map<Integer, long[]> FORMS = new HashMap<>();
    static final Map<Integer, Long> GATHERS = new HashMap<>();
    static final Map<Integer, Long> COATS = new HashMap<>();
    /** The Ice Glove's gauntlet on each user's fist: {since when (client ticks), until when}. */
    static final Map<Integer, long[]> GLOVES = new HashMap<>();
    /** Everyone near with the Ice fruit's body on: flakes fall about them and their breath shows. */
    private static final List<Player> COLD = com.hexhaki.piece.client.ClientMemory.of(new ArrayList<>());
    static final double[] ROW = new double[SHEET_ACROSS * 3];

    private HieFx() {
    }

    static Entity entity(int id) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level == null ? null : level.m_6815_(id);
    }

    static boolean self(int id) {
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self != null && self.m_19879_() == id;
    }

    static boolean firstPerson(int id) {
        return self(id) && Minecraft.m_91087_().f_91066_.m_92176_() == net.minecraft.client.CameraType.FIRST_PERSON;
    }

    /** How far {@code id}'s Ice Glove has formed on its fist (0 to 1; -1 none): client/hie/HieClient draws it in the hand. */
    public static double glove(int id, float partial) {
        long[] g = GLOVES.get(id);
        if (g == null || clock > g[1]) {
            return -1.0;
        }
        return Math.max(0.0, Math.min(1.0, (clock + partial - g[0]) / 4.0));
    }

    /** client/HandPass: whether {@code id} has the Ice Ball's orb or the ice fist to draw on the first-person fist. */
    public static boolean handWanted(int id) {
        return GATHERS.containsKey(id) || COATS.containsKey(id);
    }

    /** client/HandPass: one's own orb gathering, or the ice coating the fist, in the hand's pass, on the fist. */
    public static void handPass(FireMesh.Sink sink, int id, float partial) {
        double[] v = com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-0.05);
        Long since = GATHERS.get(id);
        if (since != null) {
            GlacierArt.gather(sink, v[0], v[1], v[2], 0.12, clock - since + partial, id);
        }
        Long coat = COATS.get(id);
        if (coat != null) {
            GlacierArt.coat(sink, v[0], v[1], v[2], 0, 0, -1, 0.5, clock - coat + partial, id);
        }
    }

    static void add(Spot spot) {
        if (SPOTS.size() >= MOST_SPOTS) {
            SPOTS.remove(0);
        }
        SPOTS.add(spot);
    }

    static void frost(int user, java.util.function.BooleanSupplier on) {
        com.hexhaki.piece.client.LoopSound.play(HieSounds.FROST, entity(user), 0.7F, 1.1F, true, true, 1.2, on);
    }

    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        Vec3 b = new Vec3(m.bx(), m.by(), m.bz());
        switch (m.kind()) {
            case HieMoves.FREEZE -> {
                boolean ball = m.by() > 0.5F;
                Frozen old = FROZEN.get(m.id());
                // held longer: the same crystal (its age goes on), only its end moves
                long born = old != null && old.ball == ball ? old.born : clock;
                FROZEN.put(m.id(), new Frozen(at, m.size(), m.bx(), born, (int) (clock - born) + m.ticks(), ball));
                FROSTS.remove(m.id());
                if (old == null) {
                    add(new Spot(m.kind(), m.id(), m.user(), at, a, b, m.size(), 24, clock));
                }
            }
            case HieMoves.THAW -> {
                FROZEN.remove(m.id());
                if (m.by() > 0.5F && m.bz() < 0.5F) {
                    add(new Spot(CRYSTAL, m.id(), m.user(), at, a, b, m.size(), (int) HieArt.CRYSTAL_SHATTER_LIFE, clock)); // bx 1: smashed
                }
            }
            case HieMoves.CHILL -> FROSTS.put(m.id(), new Frost(m.size(), m.bx() > 0.5F, FROSTS.containsKey(m.id()) ? FROSTS.get(m.id()).since : clock,
                clock + m.ticks()));
            case HieMoves.SPEAR -> {
                int slot = (int) m.bz();
                long[] formed = FORMS.get(m.user());
                if (slot > 0 && formed != null && slot - 1 < formed.length) {
                    formed[slot - 1] = -1;
                }
                add(new Spot(m.kind(), m.id(), m.user(), at, a, b, m.size(), m.ticks(), clock));
            }
            case HieMoves.FORM -> {
                long[] formed = FORMS.computeIfAbsent(m.user(), k -> {
                    long[] slots = new long[HieMoves.SPEARS_MOST];
                    java.util.Arrays.fill(slots, -1L);
                    return slots;
                });
                boolean first = true;
                for (long f : formed) {
                    first &= f < 0;
                }
                if (m.id() >= 0 && m.id() < formed.length) {
                    formed[m.id()] = clock;
                }
                if (first) {
                    int user = m.user();
                    frost(user, () -> FORMS.containsKey(user));
                }
            }
            case HieMoves.FORM_OFF -> FORMS.remove(m.user());
            case HieMoves.BURST -> {
                int ended = (int) m.by();
                if (ended != 0) {
                    SPOTS.removeIf(s -> (s.kind == HieMoves.SPEAR || s.kind == HieMoves.ORB || s.kind == HieMoves.PHEASANT) && s.id == ended);
                }
                add(new Spot(m.kind(), m.id(), m.user(), at, a, b, m.size(), (int) GlacierArt.blowLife(m.size()), clock));
            }
            case HieMoves.GATHER -> {
                Long since = clock;
                long until = clock + m.ticks() + 1;
                GATHERS.put(m.user(), since);
                frost(m.user(), () -> since.equals(GATHERS.get(m.user())) && clock < until);
            }
            case HieMoves.ORB -> {
                GATHERS.remove(m.user());
                add(new Spot(m.kind(), m.id(), m.user(), at, a, b, m.size(), m.ticks(), clock));
            }
            case HieMoves.BALL -> {
                int orb = (int) m.by();
                SPOTS.removeIf(s -> s.kind == HieMoves.ORB && s.id == orb);
                BALLS.add(new Ball(at, m.size(), clock, m.ticks(), m.id()));
                add(new Spot(HieMoves.BALL, m.id(), m.user(), at, a, b, m.size(), 24, clock));
            }
            case HieMoves.SHATTER -> {
                BALLS.removeIf(b2 -> b2.seed == m.id());
                add(new Spot(CRYSTAL, m.id(), m.user(), at, a, new Vec3(1.0, 0.0, 0.0), m.size(), (int) HieArt.CRYSTAL_SHATTER_LIFE, clock));
            }
            case HieMoves.PHEASANT, HieMoves.GLOVE_HIT, HieMoves.SCATTER -> add(new Spot(m.kind(), m.id(), m.user(), at, a, b, m.size(), m.ticks(), clock));
            case HieMoves.SHEET -> SHEETS.add(new Sheet(at, a.f_82479_, a.f_82481_, m.bx(), m.size(), sheetHeights(at, a.f_82479_, a.f_82481_, m.bx(),
                m.size()), spires(at, Math.atan2(a.f_82481_, a.f_82479_), m.bx(), m.size(), m.id()), clock, m.id()));
            case HieMoves.ROAD -> {
                if (m.id() == 1) {
                    long[] skate = {clock, clock + Math.max(1, m.ticks()) + 10};
                    SKATERS.put(m.user(), skate);
                    com.hexhaki.piece.client.LoopSound.play(HieSounds.SKATE, entity(m.user()), 0.8F, 1.0F, true, true, 1.0,
                        () -> SKATERS.get(m.user()) == skate);
                } else {
                    SKATERS.remove(m.user());
                }
            }
            case HieMoves.SLIDE -> {
                if (self(m.user())) {
                    move = Move.dash(at, m.id(), m.ticks(), (int) m.bx());
                }
            }
            case HieMoves.COAT_ON -> COATS.put(m.user(), clock);
            case HieMoves.COAT_OFF -> COATS.remove(m.user());
            case HieMoves.GLOVE_ON -> GLOVES.put(m.user(), new long[] {clock, clock + m.ticks()});
            case HieMoves.GLOVE_OFF -> GLOVES.remove(m.user());
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the ground under it

    /** Ice Age's spires in the world, their feet not yet found (their y not a number): over the middle of the column their core stands on. */
    static double[][] spires(Vec3 at, double base, double half, double reach, int seed) {
        double[][] all = new double[GlacierArt.AGE_SPIRES][];
        for (int k = 0; k < all.length; k++) {
            double[] p = GlacierArt.ageSpire(seed, k, half, reach);
            double ox = Math.cos(base + p[0]);
            double oz = Math.sin(base + p[0]);
            all[k] = new double[] {Math.floor(at.f_82479_ + ox * p[1]) + 0.5, Double.NaN, Math.floor(at.f_82481_ + oz * p[1]) + 0.5, ox, oz, p[2], p[3],
                p[1] / HieArt.SHEET_SPEED, GlacierArt.ageCore(k, p[1])};
        }
        return all;
    }

    /** The ground found under each of Ice Age's spires as the front comes to it (a spire over nothing stays unseen). */
    static void ground(Sheet s, ClientLevel level) {
        double age = clock - s.born;
        for (double[] p : s.spires) {
            if (!Double.isNaN(p[1]) || age < p[7] - 1.0 || age > p[7] + 4.0) {
                continue;
            }
            BlockHitResult hit = level.m_45547_(new ClipContext(new Vec3(p[0], s.at.f_82480_ + 5.0, p[2]), new Vec3(p[0], s.at.f_82480_ - 9.0, p[2]),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, null));
            if (hit.m_6662_() == HitResult.Type.BLOCK) {
                p[1] = hit.m_82450_().f_82480_;
            }
        }
    }

    /** The ground's height (relative to {@code at}) under Ice Age's front, worked out once: [across][out]. */
    static double[] sheetHeights(Vec3 at, double fx, double fz, double half, double reach) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        int out = (int) Math.ceil(reach / SHEET_STEP) + 1;
        double[] heights = new double[SHEET_ACROSS * out];
        if (level == null) {
            return heights;
        }
        double base = Math.atan2(fz, fx);
        for (int i = 0; i < SHEET_ACROSS; i++) {
            double ang = base - half + 2.0 * half * i / (SHEET_ACROSS - 1);
            double y = at.f_82480_;
            for (int k = 0; k < out; k++) {
                double d = k * SHEET_STEP;
                double px = at.f_82479_ + Math.cos(ang) * d;
                double pz = at.f_82481_ + Math.sin(ang) * d;
                BlockHitResult hit = level.m_45547_(new ClipContext(new Vec3(px, y + 4.0, pz), new Vec3(px, y - 8.0, pz), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.ANY, null));
                if (hit.m_6662_() == HitResult.Type.BLOCK) {
                    y = hit.m_82450_().f_82480_;
                }
                heights[i * out + k] = y - at.f_82480_;
            }
        }
        return heights;
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        if (!kitAdded) {
            kitAdded = true;
            ClientKits.KITS.put(Fruit.HIE, new HieClient()); // a fruit the original never had: no client kit of its own
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.m_91104_()) {
            return;
        }
        SPOTS.removeIf(s -> clock - s.born > life(s) + 1);
        BALLS.removeIf(b -> clock > b.born + b.life + 3);
        SHEETS.removeIf(s -> clock - s.born > s.reach / HieArt.SHEET_SPEED + GlacierArt.AGE_AFTER);
        for (Sheet s : SHEETS) {
            ground(s, level);
        }
        if (clock % COLD_EVERY == 0) {
            cold(level, minecraft);
        }
        SKATERS.entrySet().removeIf(e -> clock > e.getValue()[1] || entity(e.getKey()) == null);
        FROZEN.values().removeIf(f -> clock > f.until());
        FROSTS.entrySet().removeIf(e -> clock > e.getValue().until || entity(e.getKey()) == null);
        FORMS.keySet().removeIf(id -> entity(id) == null);
        GATHERS.entrySet().removeIf(e -> clock - e.getValue() > HieMoves.GATHER_TICKS + 6 || entity(e.getKey()) == null);
        COATS.entrySet().removeIf(e -> clock - e.getValue() > 80 || entity(e.getKey()) == null);
        GLOVES.entrySet().removeIf(e -> clock > e.getValue()[1] || entity(e.getKey()) == null);
        if (move != null) {
            move(minecraft.f_91074_, level);
        } else {
            skate(minecraft.f_91074_);
        }
    }

    /** Whoever near has the Ice fruit's body on. */
    static void cold(ClientLevel level, Minecraft minecraft) {
        COLD.clear();
        Vec3 eye = minecraft.f_91063_.m_109153_().m_90583_();
        for (Player player : level.m_6907_()) {
            int id = player.m_19879_();
            if (COLD.size() < 6 && com.hexhaki.fruit.client.FruitClient.fruit(id) == Fruit.HIE && com.hexhaki.fruit.client.FruitClient.active(id)
                && player.m_6084_() && !player.m_20145_() && !player.m_5833_() && player.m_20182_().m_82557_(eye) < COLD_FAR * COLD_FAR) {
                COLD.add(player);
            }
        }
    }

    /**
     * One's own Ice Road skate: carried along the look, level, gathering its speed over HieMoves.SKATE_EASE ticks to HieMoves.SKATE_SPEED
     * (gravity kept, so it follows the ground and the ice formed under it; the jump is the player's own, and a ledge of one block is hopped),
     * its fall forgotten, until the server says it is over.
     */
    static void skate(net.minecraft.client.player.LocalPlayer self) {
        if (self == null || !SKATERS.containsKey(self.m_19879_()) || self.m_20159_()) {
            return;
        }
        Vec3 look = self.m_20154_();
        double l = Math.sqrt(look.f_82479_ * look.f_82479_ + look.f_82481_ * look.f_82481_);
        if (l < 1.0E-4) {
            return;
        }
        double go = Math.min(1.0, (clock - SKATERS.get(self.m_19879_())[0] + 1.0) / HieMoves.SKATE_EASE);
        double v = HieMoves.SKATE_SPEED * (0.4 + 0.6 * go * (2.0 - go));
        double up = self.f_19862_ && self.m_20096_() ? HOP : self.m_20184_().f_82480_;
        self.m_20334_(look.f_82479_ / l * v, up, look.f_82481_ / l * v);
        self.f_19789_ = 0.0F;
    }

    /** The hop over a ledge of one block (blocks a tick up). */
    static final double HOP = 0.46;

    static double life(Spot s) {
        return switch (s.kind) {
            case HieMoves.SPEAR, HieMoves.ORB, HieMoves.PHEASANT -> s.ticks + 2;
            case HieMoves.BURST -> GlacierArt.blowLife(s.size);
            case CRYSTAL -> HieArt.CRYSTAL_SHATTER_LIFE;
            case HieMoves.GLOVE_HIT -> GlacierArt.GLOVE_LIFE;
            case HieMoves.SCATTER -> GlacierArt.SCATTER_LIFE;
            default -> s.ticks;
        };
    }

    // ------------------------------------------------------------------------------------------------------ one's own slide

    /** Ice Time's lunge and the slide along the road: one's own body carried to a place over so many ticks (following whom it goes for), then held. */
    static final class Move {
        Vec3 to;
        int target;
        Vec3 targetFrom;
        int left;
        int hold;
        boolean holding;

        static Move dash(Vec3 to, int target, int ticks, int hold) {
            Move m = new Move();
            m.to = to;
            m.target = target;
            Entity e = target >= 0 ? entity(target) : null;
            m.targetFrom = e != null ? e.m_20182_() : null;
            m.left = Math.max(1, ticks);
            m.hold = hold;
            return m;
        }
    }

    static Move move;

    static void move(net.minecraft.client.player.LocalPlayer self, ClientLevel level) {
        Move m = move;
        if (self == null || !self.m_6084_() || self.m_20159_()) {
            move = null;
            return;
        }
        Vec3 pos = self.m_20182_();
        Entity e = m.target >= 0 ? level.m_6815_(m.target) : null;
        Vec3 to = m.to;
        if (e != null && m.targetFrom != null) {
            to = to.m_82549_(e.m_20182_().m_82546_(m.targetFrom));
        }
        Vec3 step;
        if (!m.holding) {
            step = to.m_82546_(pos).m_82490_(1.0 / Math.max(1, m.left));
            if (--m.left <= 0) {
                m.holding = true;
                if (e != null) {
                    face(self, to, e);
                }
            }
        } else {
            step = Vec3.f_82478_;
            if (--m.hold < 0) {
                move = null;
            }
        }
        self.m_20334_(step.f_82479_, step.f_82480_, step.f_82481_);
        self.f_19789_ = 0.0F;
    }

    static void face(net.minecraft.client.player.LocalPlayer self, Vec3 feet, Entity e) {
        Vec3 d = e.m_20182_().m_82520_(0, e.m_20206_() * 0.6, 0).m_82546_(feet.m_82520_(0, self.m_20192_(), 0));
        float yaw = (float) Math.toDegrees(Math.atan2(-d.f_82479_, d.f_82481_));
        float pitch = (float) -Math.toDegrees(Math.atan2(d.f_82480_, Math.sqrt(d.f_82479_ * d.f_82479_ + d.f_82481_ * d.f_82481_)));
        self.m_146922_(yaw);
        self.m_146926_(pitch);
        self.f_19859_ = yaw;
        self.f_19860_ = pitch;
        self.f_20885_ = yaw;
        self.f_20886_ = yaw;
    }

    @SubscribeEvent
    public static void steady(net.minecraftforge.client.event.MovementInputUpdateEvent event) {
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        boolean skating = self != null && move == null && SKATERS.containsKey(self.m_19879_());
        if (move == null && !skating || event.getEntity() != self) {
            return;
        }
        net.minecraft.client.player.Input input = event.getInput();
        input.f_108566_ = 0.0F;
        input.f_108567_ = 0.0F;
        input.f_108572_ &= skating; // a skater may jump
        input.f_108573_ = false;
    }

    /**
     * The attack button the game's own punch with the Ice fruit (not while the orb gathers, the fist is iced, the Ice Glove forms or one's
     * own slide goes).
     */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST, receiveCanceled = true)
    public static void punch(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack() || !event.isCanceled()) {
            return;
        }
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (self == null || move != null || glove(self.m_19879_(), 0.0F) >= 0.0 || GATHERS.containsKey(self.m_19879_()) || COATS.containsKey(self.m_19879_())
            || !com.hexhaki.fruit.client.FruitClient.active() || com.hexhaki.fruit.client.FruitClient.fruit(self.m_19879_()) != Fruit.HIE
            || !self.m_21205_().m_41619_()) {
            return;
        }
        event.setCanceled(false);
        event.setSwingHand(true);
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (com.hexhaki.piece.client.fx.Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    static final Writer SINK = new Writer();

    static boolean idle() {
        return SPOTS.isEmpty() && BALLS.isEmpty() && SHEETS.isEmpty() && SKATERS.isEmpty() && FROZEN.isEmpty() && FROSTS.isEmpty() && FORMS.isEmpty()
            && GATHERS.isEmpty() && COATS.isEmpty() && COLD.isEmpty();
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || idle()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        try {
            SINK.buffer = buffers.m_6299_(type);
            draw(level, cam, partial);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "HieFx.stage");
            clear();
        } finally {
            HieArt.lite = false;
        }
        FireMesh.palette(FireMesh.BAND);
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    static boolean far(Vec3 at, Vec3 cam) {
        return at.m_82557_(cam) > FAR * FAR;
    }

    static void draw(ClientLevel level, Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        // Ice Age: its front running out, and behind it the spires it raised
        for (Sheet s : SHEETS) {
            double age = clock - s.born + partial;
            if (far(s.at, cam)) {
                continue;
            }
            for (int k = 0; k < s.spires.length; k++) {
                double[] p = s.spires[k];
                if (!Double.isNaN(p[1]) && age > p[7]) {
                    GlacierArt.ageCluster(SINK, p[0] - cx, p[1] - cy, p[2] - cz, p[3], p[4], p[5], p[6], p[8] > 0.0, age - p[7],
                        s.seed + k * 31);
                }
            }
            double front = age * HieArt.SHEET_SPEED;
            if (front > s.reach + 1.0) {
                continue;
            }
            int out = (int) Math.ceil(s.reach / SHEET_STEP) + 1;
            int k = Math.min(out - 1, (int) Math.round(front / SHEET_STEP));
            double base = Math.atan2(s.fz, s.fx);
            for (int i = 0; i < SHEET_ACROSS; i++) {
                double ang = base - s.half + 2.0 * s.half * i / (SHEET_ACROSS - 1);
                ROW[i * 3] = s.at.f_82479_ + Math.cos(ang) * front - cx;
                ROW[i * 3 + 1] = s.at.f_82480_ + s.heights[i * out + k] - cy;
                ROW[i * 3 + 2] = s.at.f_82481_ + Math.sin(ang) * front - cz;
            }
            GlacierArt.ageFront(SINK, ROW, SHEET_ACROSS, base, s.half, 1.0 - front / (s.reach + 2.0), age, s.seed);
        }
        // the cold about whoever has the body of ice
        for (Player player : COLD) {
            if (player.m_9236_() != level || !player.m_6084_()) {
                continue;
            }
            Vec3 p = player.m_20318_(partial);
            double time = player.f_19797_ + partial;
            int id = player.m_19879_();
            GlacierArt.chill(SINK, p.f_82479_ - cx, p.f_82480_ - cy, p.f_82481_ - cz, player.m_20206_(), time, id);
            double breath = (time + id * 17) % GlacierArt.BREATHES;
            if (breath < GlacierArt.BREATH && !firstPerson(id)) {
                Vec3 look = player.m_20252_(partial);
                double l = Math.max(1.0E-4, Math.sqrt(look.f_82479_ * look.f_82479_ + look.f_82481_ * look.f_82481_));
                Vec3 mouth = player.m_20299_(partial);
                GlacierArt.breath(SINK, mouth.f_82479_ + look.f_82479_ / l * 0.3 - cx, mouth.f_82480_ - 0.12 - cy, mouth.f_82481_ + look.f_82481_ / l * 0.3 - cz,
                    look.f_82479_ / l, look.f_82481_ / l, breath, id);
            }
        }
        // every skater's spray and wind, where it is now (never left behind)
        for (Map.Entry<Integer, long[]> e : SKATERS.entrySet()) {
            Entity skater = entity(e.getKey());
            if (skater == null || far(skater.m_20182_(), cam)) {
                continue;
            }
            Vec3 p = skater.m_20318_(partial);
            double vx = skater.m_20185_() - skater.f_19790_;
            double vz = skater.m_20189_() - skater.f_19792_;
            GlacierArt.skate(SINK, p.f_82479_ - cx, p.f_82480_ - cy, p.f_82481_ - cz, vx, vz, skater.m_20206_(), clock - e.getValue()[0] + partial,
                e.getKey());
        }
        // every Ice Ball's crystal prison (cracking over its last ticks)
        for (Ball b : BALLS) {
            if (!far(b.at, cam)) {
                HieArt.prison(SINK, b.at.f_82479_ - cx, b.at.f_82480_ - cy, b.at.f_82481_ - cz, b.radius, clock - b.born + partial, b.life, b.seed);
            }
        }
        // every body frozen in crystal where it is held (inside an Ice Ball the ball is its crystal)
        int full = 0;
        for (Map.Entry<Integer, Frozen> e : FROZEN.entrySet()) {
            Frozen f = e.getValue();
            if (!f.ball && !far(f.at, cam)) {
                HieArt.lite = full >= FULL_FROZEN || f.at.m_82557_(cam) > LITE_FAR * LITE_FAR;
                full += HieArt.lite ? 0 : 1;
                HieArt.block(SINK, f.at.f_82479_ - cx, f.at.f_82480_ - cy, f.at.f_82481_ - cz, f.half, f.height, clock - f.born + partial, f.life, e.getKey());
            }
        }
        full = 0;
        // the frost on every frosted body, following it (from the arm that struck: up the right arm first)
        for (Map.Entry<Integer, Frost> e : FROSTS.entrySet()) {
            if (!(level.m_6815_(e.getKey()) instanceof net.minecraft.world.entity.LivingEntity body) || FROZEN.containsKey(e.getKey())) {
                continue;
            }
            Vec3 feet = body.m_20318_(partial);
            if (far(feet, cam) || firstPerson(e.getKey())) {
                continue;
            }
            Frost f = e.getValue();
            HieArt.lite = full >= FULL_FROSTS || feet.m_82557_(cam) > LITE_FAR * LITE_FAR;
            full += HieArt.lite ? 0 : 1;
            double age = clock - f.since + partial;
            double fade = Math.min(1.0, (f.until - clock - partial) / 10.0);
            double fraction = f.fraction * Math.max(0.0, fade);
            double half = body.m_20205_() * 0.5;
            double height = body.m_20206_();
            if (f.arm) {
                double yaw = Math.toRadians(body.f_20883_);
                HieArt.armFrost(SINK, feet.f_82479_ - cx, feet.f_82480_ - cy, feet.f_82481_ - cz, -Math.cos(yaw), -Math.sin(yaw), half, height, fraction,
                    age, e.getKey());
            } else {
                HieArt.frost(SINK, feet.f_82479_ - cx, feet.f_82480_ - cy, feet.f_82481_ - cz, half, height, fraction, age, e.getKey());
            }
        }
        // Partisan's spears in the air round their users, pointing where each looks
        for (Map.Entry<Integer, long[]> e : FORMS.entrySet()) {
            if (!(level.m_6815_(e.getKey()) instanceof Player player)) {
                continue;
            }
            Vec3 feet = player.m_20318_(partial);
            Vec3 look = player.m_20252_(partial);
            Vec3 flat = new Vec3(look.f_82479_, 0, look.f_82481_);
            flat = flat.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : flat.m_82541_();
            Vec3 right = new Vec3(-flat.f_82481_, 0, flat.f_82479_);
            Vec3 aim = player.m_20299_(partial).m_82549_(look.m_82490_(24.0));
            long[] formed = e.getValue();
            for (int k = 0; k < formed.length; k++) {
                if (formed[k] < 0) {
                    continue;
                }
                double[] s = HieArt.slot(k);
                double bob = Math.sin((clock + partial) * 0.12 + k) * 0.06;
                Vec3 p = feet.m_82549_(right.m_82490_(s[0])).m_82520_(0, s[1] + bob, 0).m_82549_(flat.m_82490_(-s[2]));
                Vec3 d = aim.m_82546_(p).m_82541_();
                double grow = (clock - formed[k] + partial) / 4.0;
                GlacierArt.partisan(SINK, p.f_82479_ - cx, p.f_82480_ - cy, p.f_82481_ - cz, d.f_82479_, d.f_82480_, d.f_82481_, HieArt.SPEAR_LENGTH,
                    Math.min(1.0, grow), 0.4 + k * 0.7, 1.0, e.getKey() * 31 + k);
            }
        }
        full = 0;
        int freezes = 0;
        HieArt.lite = false;
        for (Spot s : SPOTS) {
            if (far(s.at, cam)) {
                continue;
            }
            double age = clock - s.born + partial;
            double x = s.at.f_82479_ - cx;
            double y = s.at.f_82480_ - cy;
            double z = s.at.f_82481_ - cz;
            switch (s.kind) {
                case HieMoves.SPEAR, HieMoves.ORB, HieMoves.PHEASANT -> {
                    if (age <= s.ticks) {
                        flying(s, x + s.dir.f_82479_ * age, y + s.dir.f_82480_ * age, z + s.dir.f_82481_ * age, age);
                    }
                }
                case HieMoves.BURST -> {
                    double wl = s.dir.m_82553_();
                    GlacierArt.blow(SINK, x, y, z, wl < 1.0E-4 ? 0.0 : s.dir.f_82479_ / wl, wl < 1.0E-4 ? 1.0 : s.dir.f_82480_ / wl,
                        wl < 1.0E-4 ? 0.0 : s.dir.f_82481_ / wl, s.size, s.b.f_82479_, age, s.id);
                }
                case CRYSTAL -> {
                    HieArt.lite = full >= FULL_SHATTERS || s.at.m_82557_(cam) > LITE_FAR * LITE_FAR;
                    full += HieArt.lite ? 0 : 1;
                    HieArt.crystalShatter(SINK, x, y, z, s.size, age, s.id);
                    if (!HieArt.lite) {
                        GlacierArt.snow(SINK, x, y, z, s.size * 1.4, 18, age, HieArt.CRYSTAL_SHATTER_LIFE, s.id + 7);
                    }
                    if (s.b.f_82479_ > 0.5) {
                        GlacierArt.mark(SINK, x, y, z, s.size * 2.6, age, s.id); // smashed, or the Ice Ball breaking
                    }
                    HieArt.lite = false;
                }
                case HieMoves.SCATTER -> GlacierArt.scatter(SINK, x, y, z, s.size, age, s.id);
                case HieMoves.FREEZE -> {
                    // a body frozen in an instant (b: its height): the mark over it, the cold rolling off its foot, snow
                    double tall = s.b.f_82479_;
                    GlacierArt.mark(SINK, x, y + tall * 0.55, z, 0.8 + tall * 0.95, age, s.id);
                    if (freezes++ < FULL_FREEZES) {
                        GlacierArt.fog(SINK, x, y, z, 0.24, s.size + 0.75, 8, age, 16.0, s.id + 3);
                        GlacierArt.snow(SINK, x, y + tall * 0.6, z, 0.6 + tall * 0.5, 16, age, s.ticks, s.id + 5);
                    }
                }
                case HieMoves.BALL -> {
                    GlacierArt.mark(SINK, x, y, z, s.size * 2.7, age, s.id);
                    GlacierArt.fog(SINK, x, y - s.size * 0.72, z, 0.4, s.size * 1.35, 12, age, 20.0, s.id + 3);
                    GlacierArt.snow(SINK, x, y, z, s.size * 1.5, 34, age, s.ticks, s.id + 5);
                }
                case HieMoves.GLOVE_HIT -> GlacierArt.gloveBlow(SINK, x, y, z, s.dir.f_82479_, s.dir.f_82480_, s.dir.f_82481_, s.size, age, s.id);
                default -> {
                }
            }
        }
        // the orb gathering, the iced fist: on the posed fist (one's own in first person: in the hand's pass)
        for (Map.Entry<Integer, Long> e : GATHERS.entrySet()) {
            Vec3 fist = fist(level, e.getKey(), partial);
            if (fist != null) {
                GlacierArt.gather(SINK, fist.f_82479_ - cx, fist.f_82480_ - cy, fist.f_82481_ - cz, HieMoves.ORB_RADIUS, clock - e.getValue() + partial,
                    e.getKey());
            }
        }
        for (Map.Entry<Integer, Long> e : COATS.entrySet()) {
            Vec3 fist = fist(level, e.getKey(), partial);
            if (fist != null && level.m_6815_(e.getKey()) instanceof Player player) {
                Vec3 look = player.m_20252_(partial);
                GlacierArt.coat(SINK, fist.f_82479_ - cx, fist.f_82480_ - cy, fist.f_82481_ - cz, look.f_82479_, look.f_82480_, look.f_82481_, 1.0,
                    clock - e.getValue() + partial, e.getKey());
            }
        }
    }

    /** A partisan, the orb or the pheasant on its way, and the cold it draws after it. */
    static void flying(Spot s, double x, double y, double z, double age) {
        double vl = Math.max(1.0E-6, s.dir.m_82553_());
        double ux = s.dir.f_82479_ / vl;
        double uy = s.dir.f_82480_ / vl;
        double uz = s.dir.f_82481_ / vl;
        double back;
        double radius;
        switch (s.kind) {
            case HieMoves.SPEAR -> {
                GlacierArt.partisan(SINK, x, y, z, ux, uy, uz, s.size, 1.0, age * 0.5 + s.id, 1.0, s.id);
                back = s.size * 0.4;
                radius = 0.14;
            }
            case HieMoves.ORB -> {
                GlacierArt.orb(SINK, x, y, z, s.size, age, s.id);
                back = s.size * 0.4;
                radius = s.size;
            }
            default -> {
                GlacierArt.pheasant(SINK, x, y, z, ux, uy, uz, s.size, age, s.id);
                back = s.size * 0.6;
                radius = s.size * 0.5;
            }
        }
        GlacierArt.wake(SINK, x - ux * back, y - uy * back, z - uz * back, ux, uy, uz, radius, 2.5 + s.size, age, s.id);
    }

    /** {@code id}'s right fist this frame in the world (null in one's own first person: the hand's pass draws it there). */
    static Vec3 fist(ClientLevel level, int id, float partial) {
        if (!(level.m_6815_(id) instanceof Player player) || firstPerson(id)) {
            return null;
        }
        Vec3 fist = com.hexhaki.piece.client.FirstPersonLight.fist(player, partial);
        if (fist == null) {
            Vec3 look = player.m_20252_(partial);
            fist = player.m_20299_(partial).m_82549_(look.m_82490_(0.8)).m_82520_(0, -0.3, 0);
        }
        return fist;
    }

    static void clear() {
        SPOTS.clear();
        BALLS.clear();
        SHEETS.clear();
        SKATERS.clear();
        FROZEN.clear();
        FROSTS.clear();
        FORMS.clear();
        GATHERS.clear();
        COATS.clear();
        GLOVES.clear();
        COLD.clear();
        move = null;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
