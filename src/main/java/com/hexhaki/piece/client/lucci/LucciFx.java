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
package com.hexhaki.piece.client.lucci;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.HexPiece;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.lucci.FangArt;
import com.hexhaki.piece.lucci.LucciBodies;
import com.hexhaki.piece.lucci.LucciForm;
import com.hexhaki.piece.lucci.LucciRules;
import com.hexhaki.piece.lucci.LucciScene;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.LucciMoves;
import com.hexhaki.piece.server.LucciServer;
import com.hexhaki.piece.sixpowers.Rankyaku;
import com.hexhaki.piece.ushi.UshiArt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The Neko Neko no Mi on every client: each player in a form drawn as it (HexB1tDev's hybrid, awakened form and transformation:
 * assets/hexhaki/lucci, read by dragon/DragonModel, posed by lucci/LucciForm and skinned on the CPU as the dragon is), swapped for the
 * human inside a cloud of smoke, turned the way its player looks (or held facing where a move locked it), its gait by how fast it goes
 * (the awakened form's gallop begun and ended through its own transitions), a move's clip over it, a held guard (lowered by its own
 * clip once awakened), a flinch when hurt and, now and then at rest, one of its idle one-shots. Awakened, its black flame ribbon is
 * part of its body, posed by every clip and always there, black fire burning along it. One's own camera pulled back to see the form
 * whole, the hands hidden. The moves' effects (server/LucciMoves, S2CUoFx 780 to
 * 799) as 3D geometry (lucci/FangArt) and, where the form slipped away, a fading ghost of its body.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class LucciFx {
    static final ResourceLocation ATLAS = new ResourceLocation("hexhaki", "textures/piece/lucci/atlas.png");
    static final String[] FILES = {"hybrid", "awakened", "awaken"};
    /** One's own camera behind the form's eyes (blocks): the hybrid's, the awakened form's. */
    static final double BACK_HYBRID = 6.5;
    static final double BACK_AWAKENED = 9.0;
    static final double FAR = 96.0;
    static final int MOST = 48;

    /** The two forms' models are the ones the moves read too (lucci/LucciScene); the awakening's is the client's alone. */
    private static final List<com.hexhaki.piece.Shelf<DragonModel>> MODELS = List.of(LucciScene.shelf(false), LucciScene.shelf(true),
        new com.hexhaki.piece.Shelf<>("/assets/hexhaki/lucci/awaken.sry", DragonModel::read));

    /** One player seen in a form. */
    static final class Entry {
        int phase;
        long since;
        int action = -1;
        long actionStart;
        int hold = -1;
        float holdWeight;
        float holdWeightO;
        long holdStart;
        float faceYaw;
        long faceUntil = -1;
        int idle;
        /** How many idle one-shots it has played (which comes next). */
        int extras;
        /** The awakened form galloping, or slowing toward its gallop's cycle boundary to stop; its transition (-1 none) and start. */
        boolean galloping;
        boolean stopping;
        int transition = -1;
        long transitionStart;
        float cycle;
        float cycleO;
        float speed;
        int hurtWas;
        long nextLook = 60;
        final DragonPose[] poses = new DragonPose[3];
        final float[][][] pos = new float[3][][];
        final float[][][] nrm = new float[3][][];
        /** The form's last place (world, absolute), for a ghost left where it slips from. */
        float[] lastPlace;
        /** The black fire on the mane and along the ribbon (world points, how many, how strong). */
        final double[] mane = new double[MANE.length * 3];
        int maneCount;
        float manePower;
        final double[] front = new double[FRONT * 3];
        int frontCount;
        float frontPower;
    }

    /** The mane's bones (the awakened form's; the transformation's own carry "a_" before them), where the black fire burns. */
    static final String[] MANE = {"swept_mane", "crown_center_flare", "crown_left_flare", "crown_right_flare", "nape_flame", "nape_left",
        "nape_right", "spine_flame", "mid_tongue", "shoulder_tongue", "rising_tongue"};
    /** The most points along the ribbon its black fire burns at. */
    static final int FRONT = LucciForm.RIBBON_FIRE_POINTS;
    /** The awakening's roar: the tick of the transformation the mane bursts into black fire at (its black mane coming in). */
    static final float ROAR = 26.0F;
    static final List<Puff> CLOUDS = new ArrayList<>();

    record Puff(Vec3 at, double radius, long born, int seed) {
    }

    /** {@code what} kind of ring it is (server/LucciMoves LIGHT and on), {@code dark} the awakened form's. */
    record Ring(Vec3 at, Vec3 d, double size, int what, boolean dark, long born, int seed) {
    }

    /** A ring of shock out of Heaven's Demise, whose look is its own. */
    static final int DEMISE = 9;

    record Burst(Vec3 at, Vec3 d, double size, double half, boolean dark, long born, int seed) {
    }

    /** The ground (or, {@code lie} null, the air) broken by a foot or a body. */
    record Slam(Vec3 at, double radius, com.hexhaki.piece.client.gura.GuraFx.Lie lie, boolean dark, long born, int seed) {
    }

    /** A ghost of a form's body where it slipped from: its skinned parts and their place as they were (world, absolute). */
    record Ghost(DragonModel model, float[][] pos, float[] place, Vec3 d, double height, Vec3 at, long born, int seed) {
    }

    static final class Blade {
        final int seed;
        final Vec3 from;
        final Vec3 d;
        final double width;
        final double reach;
        final double tilt;
        final boolean haki;
        final boolean dark;
        /** How long it is there: flown to its end, then hung there biting. */
        final int life;
        final long born;
        final double[] span;
        long ended = -1;

        Blade(int seed, Vec3 from, Vec3 d, double width, double reach, double tilt, boolean haki, boolean dark, int life, long born) {
            this.seed = seed;
            this.from = from;
            this.d = d;
            this.width = width;
            this.reach = reach;
            this.tilt = tilt;
            this.haki = haki;
            this.dark = dark;
            this.life = life;
            this.born = born;
            this.span = tilted(d, tilt);
        }
    }

    /** The span of a blade flying along {@code d}: level, turned about the flight by {@code tilt} degrees (Cross Cut's X). */
    public static double[] tilted(Vec3 d, double tilt) {
        double[] f = Rankyaku.frame(d.f_82479_, d.f_82480_, d.f_82481_);
        double t = Math.toRadians(tilt);
        double ux = f[1] * d.f_82481_ - f[2] * d.f_82480_;
        double uy = f[2] * d.f_82479_ - f[0] * d.f_82481_;
        double uz = f[0] * d.f_82480_ - f[1] * d.f_82479_;
        return new double[] {f[0] * Math.cos(t) + ux * Math.sin(t), f[1] * Math.cos(t) + uy * Math.sin(t), f[2] * Math.cos(t) + uz * Math.sin(t)};
    }

    static final Map<Integer, Entry> ENTRIES = new HashMap<>();
    static final List<Puff> PUFFS = new ArrayList<>();
    static final List<Ring> RINGS = new ArrayList<>();
    static final List<Ring> LAUNCHES = new ArrayList<>();
    static final List<Ring> DUSTS = new ArrayList<>();
    static final List<Ring> CUTS = new ArrayList<>();
    static final List<Ring> SLIPS = new ArrayList<>();
    static final List<Burst> CONES = new ArrayList<>();
    static final List<Ring> MEETS = new ArrayList<>();
    static final List<Slam> STOMPS = new ArrayList<>();
    static final List<Ghost> GHOSTS = new ArrayList<>();
    static final Map<Integer, Blade> BLADES = new HashMap<>();
    static long clock;
    private static boolean kitAdded;
    private static boolean fromFirstPerson;
    private static int seeds;

    private LucciFx() {
    }

    /** A form's model (null if it could not be read). */
    static DragonModel model(int i) {
        return i < 0 || i >= MODELS.size() ? null : MODELS.get(i).get();
    }

    /** Every form's model, read ahead of the first change. */
    public static void ahead() {
        MODELS.forEach(com.hexhaki.piece.Shelf::ahead);
    }

    /** The form one's own player is in (the panel lists its moves). */
    public static int selfPhase() {
        Player self = Minecraft.m_91087_().f_91074_;
        Entry e = self == null ? null : ENTRIES.get(self.m_19879_());
        return e == null ? LucciForm.HUMAN : e.phase;
    }

    static <T> void add(List<T> list, T item) {
        if (list.size() >= MOST) {
            list.remove(0);
        }
        list.add(item);
    }

    static Vec3 unit(Vec3 v) {
        return v.m_82556_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : v.m_82541_();
    }

    /** client/dragon/UoFx hands on the Neko Neko no Mi's messages (780 to 799). */
    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        Entry e = ENTRIES.get(m.user());
        switch (m.kind()) {
            case LucciServer.FORM -> form(m, at);
            case LucciMoves.CLIP -> {
                if (e == null) {
                    return;
                }
                if (m.bx() > 0.5F) {
                    int was = e.hold;
                    e.hold = m.id();
                    e.holdStart = clock;
                    if (was == LucciForm.GUARD_IDLE && e.hold < 0 && LucciForm.awakened(e.phase)) {
                        // the awakened guard lowered by its own clip, straight from the held guard
                        e.holdWeight = 0.0F;
                        e.holdWeightO = 0.0F;
                        e.action = LucciForm.LOWER_GUARD;
                        e.actionStart = clock;
                    }
                } else {
                    e.action = m.id();
                    e.actionStart = clock;
                }
                e.idle = 0;
            }
            case LucciMoves.FACE -> {
                if (e != null) {
                    e.faceYaw = m.bx();
                    e.faceUntil = m.ticks() > 0 ? clock + m.ticks() : -1;
                }
            }
            case LucciMoves.RING -> {
                boolean demise = AwakenedFx.demise(m.user());
                add(RINGS, new Ring(at, unit(a), demise ? m.bx() > 0.5F ? 1.3 : 0.7 : m.size(), demise ? DEMISE : (int) m.bx(), dark(e), clock, m.id()));
            }
            case LucciMoves.LAUNCH -> add(LAUNCHES, new Ring(at, unit(a), m.size(), 0, dark(e), clock, m.id()));
            case LucciMoves.DUST -> add(DUSTS, new Ring(at, unit(a), m.size(), 0, dark(e), clock, m.id()));
            case LucciMoves.CUT -> {
                Blade b = BLADES.get(m.id());
                add(CUTS, new Ring(at, unit(a), b == null ? 0.0 : b.tilt, b != null && b.haki ? 1 : 0, dark(e), clock, m.id()));
            }
            case LucciMoves.SLIP -> slip(m, at, unit(a));
            case LucciMoves.CONE -> add(CONES, new Burst(at, unit(a), m.size(), m.bx(), m.by() > 0.5F, clock, m.id()));
            case LucciMoves.MEET -> add(MEETS, new Ring(at, unit(a), m.size(), 0, dark(e), clock, m.id()));
            case LucciMoves.STOMP -> add(STOMPS, new Slam(at, m.size(), m.bx() > 0.5F ? null : lie(at, m.size(), m.id()), dark(e), clock, m.id()));
            case LucciMoves.BLADE -> {
                if (BLADES.size() < MOST) {
                    BLADES.put(m.id(), new Blade(m.id(), at, unit(a), m.bx(), m.size(), m.by(), m.bz() > 0.5F, dark(e), m.ticks(), clock));
                }
            }
            case LucciMoves.BLADE_END -> {
                Blade b = BLADES.get(m.id());
                if (b != null && b.ended < 0) {
                    b.ended = clock;
                }
            }
            default -> AwakenedFx.accept(m, e); // the awakened kit's (793 to 796)
        }
    }

    /** The ground a blow {@code radius} round {@code at} breaks up. */
    static com.hexhaki.piece.client.gura.GuraFx.Lie lie(Vec3 at, double radius, int seed) {
        return com.hexhaki.piece.client.gura.GuraFx.lie(at, com.hexhaki.piece.gura.QuakeArt::blowSlab, com.hexhaki.piece.gura.QuakeArt.BLOW_SLABS, radius,
            seed);
    }

    /** Whether an effect is the awakened form's (violet running into black, never the hybrid's steel and amber). */
    static boolean dark(Entry e) {
        return e != null && LucciForm.awakened(e.phase);
    }

    /** The light an effect's blades of air are drawn in. */
    static int[] air(boolean dark) {
        return dark ? FangArt.VIOLET : FangArt.STEEL;
    }

    /** The light the leopard's own blows are drawn in. */
    static int[] blow(boolean dark) {
        return dark ? FangArt.VIOLET : FangArt.AMBER;
    }

    /** A phase begun: the form seen (or let go), the body resized, the dust and one's own camera. */
    static void form(S2CUoFx m, Vec3 at) {
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        int phase = m.id();
        boolean self = minecraft.f_91074_ != null && minecraft.f_91074_.m_19879_() == m.user();
        Entry e = ENTRIES.get(m.user());
        if (phase == LucciForm.HUMAN) {
            ENTRIES.remove(m.user());
        } else {
            if (e == null) {
                e = new Entry();
                ENTRIES.put(m.user(), e);
            }
            if (e.phase != phase) {
                e.action = -1;
                e.hold = -1;
                e.faceUntil = -1;
            }
            e.phase = phase;
            e.since = clock - m.ticks();
        }
        LucciBodies.client(m.user(), phase);
        Entity entity = level == null ? null : level.m_6815_(m.user());
        if (entity != null) {
            entity.m_6210_();
        }
        if (m.bx() > 0.5F) {
            if (phase == LucciForm.AWAKENING) {
                add(PUFFS, new Puff(at, 1.9, clock, ++seeds));
            } else {
                // the change made inside a cloud of white smoke that hides the body whole (never a body swelling or shrinking)
                boolean big = phase == LucciForm.REVERT_AWAKENED;
                add(CLOUDS, new Puff(at, big ? LucciRules.AWAKENED_HEIGHT : 3.1, clock, ++seeds));
            }
        }
        if (self) {
            if (phase == LucciForm.SHIFT && m.ticks() == 0 && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
                minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
                fromFirstPerson = true;
            } else if (phase == LucciForm.HUMAN) {
                if (fromFirstPerson && minecraft.f_91066_.m_92176_() == CameraType.THIRD_PERSON_BACK) {
                    minecraft.f_91066_.m_92157_(CameraType.FIRST_PERSON);
                }
                fromFirstPerson = false;
            }
        }
    }

    /** A slip: wisps where the body stood and, for a form, a ghost of its body there as it was. */
    static void slip(S2CUoFx m, Vec3 at, Vec3 d) {
        add(SLIPS, new Ring(at, d, m.size(), 0, dark(ENTRIES.get(m.user())), clock, m.id()));
        ghost(m.user(), d, m.size(), at, m.id());
    }

    /** A fading ghost of {@code user}'s form as it is drawn now, drifting along {@code d}. */
    static void ghost(int user, Vec3 d, double height, Vec3 at, int seed) {
        Entry e = ENTRIES.get(user);
        if (e == null || e.lastPlace == null) {
            return;
        }
        int which = LucciForm.model(e.phase);
        DragonModel model = model(which);
        if (model == null || e.pos[which] == null) {
            return;
        }
        float[][] copy = new float[e.pos[which].length][];
        for (int i = 0; i < copy.length; i++) {
            copy[i] = e.pos[which][i] == null ? null : e.pos[which][i].clone();
        }
        add(GHOSTS, new Ghost(model, copy, e.lastPlace.clone(), d, height, at, clock, seed));
    }

    // ------------------------------------------------------------------------------------------------------ the ticks

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        if (!kitAdded) {
            kitAdded = true;
            ClientKits.KITS.put(Fruit.NEKO, new LucciClient());
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (selfPhase() != LucciForm.HUMAN && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            // the forms are only ever seen from outside: the view key skips first person while one is out
            minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
        }
        Iterator<Map.Entry<Integer, Entry>> it = ENTRIES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Entry> en = it.next();
            Entry e = en.getValue();
            if (!(level.m_6815_(en.getKey()) instanceof Player player)) {
                LucciBodies.client(en.getKey(), LucciForm.HUMAN);
                it.remove();
                continue;
            }
            int length = LucciForm.length(e.phase);
            if (length > 0 && clock - e.since >= length) {
                int next = LucciForm.next(e.phase);
                if (next == LucciForm.HUMAN) {
                    if (clock - e.since >= length + 20) { // the server's word never came: let it go
                        LucciBodies.client(en.getKey(), LucciForm.HUMAN);
                        it.remove();
                    }
                    continue;
                }
                e.phase = next;
                e.since += length;
                LucciBodies.client(en.getKey(), next);
            }
            motion(e, player);
        }
        AwakenedFx.tick();
        PUFFS.removeIf(p -> clock - p.born() > UshiArt.PUFF_LIFE);
        CLOUDS.removeIf(p -> clock - p.born() > com.hexhaki.piece.lucci.LeopardInk.SMOKE_LIFE);
        RINGS.removeIf(p -> clock - p.born() > Math.max(UshiArt.RING_LIFE, FangArt.REND_LIFE));
        LAUNCHES.removeIf(p -> clock - p.born() > FangArt.LAUNCH_LIFE);
        DUSTS.removeIf(p -> clock - p.born() > FangArt.BURST_LIFE);
        CUTS.removeIf(p -> clock - p.born() > FangArt.CUT_LIFE);
        SLIPS.removeIf(p -> clock - p.born() > FangArt.SLIP_LIFE);
        GHOSTS.removeIf(p -> clock - p.born() > GHOST_LIFE);
        CONES.removeIf(p -> clock - p.born() > FangArt.KING_LIFE);
        MEETS.removeIf(p -> clock - p.born() > FangArt.MEET_LIFE);
        STOMPS.removeIf(p -> clock - p.born() > FangArt.QUAKE_LIFE);
        BLADES.values().removeIf(b -> b.ended >= 0 && clock - b.ended > 5 || clock - b.born > 60);
    }

    static final double GHOST_LIFE = 12.0;

    /** Ticks at rest before a form's first idle one-shot, and the shortest and longest rest between two. */
    static final int FIRST_EXTRA = 60;
    static final int EXTRA_GAP = 140;
    static final int EXTRA_SPREAD = 160;

    /**
     * One tick of a form's motion: its gait's cycle (the awakened form's gallop entered through run_start and left at its cycle's
     * boundary through run_stop), the guard's weight, the idle's one-shots now and then, a flinch when hurt.
     */
    static void motion(Entry e, Player player) {
        double dx = player.m_20185_() - player.f_19790_;
        double dz = player.m_20189_() - player.f_19792_;
        e.speed = (float) Math.sqrt(dx * dx + dz * dz);
        float[] gaits = new float[3];
        boolean awakened = LucciForm.awakened(e.phase) || e.phase == LucciForm.REVERT_AWAKENED;
        boolean wrapped = false;
        if (awakened) {
            gallop(e);
        }
        float rate = awakened ? LucciForm.awakenedGait(e.speed, e.galloping, gaits) : LucciForm.gait(e.speed, gaits);
        float lead = gaits[2] > gaits[1] ? (awakened ? 0.5F : 0.54F) : 1.1F;
        e.cycleO = e.cycle;
        if (e.transition == LucciForm.RUN_START) {
            e.cycle = 0.0F; // the gallop begins where its way in ends
            e.cycleO = 0.0F;
        } else {
            e.cycle += rate * 0.05F / lead;
        }
        if (e.cycle >= 1.0F) {
            e.cycle -= 1.0F;
            e.cycleO -= 1.0F;
            wrapped = true;
        }
        if (wrapped && e.stopping) {
            // the gallop left at its cycle's boundary, where run_stop's first pose meets it
            e.stopping = false;
            e.galloping = false;
            e.transition = LucciForm.RUN_STOP;
            e.transitionStart = clock;
        }
        if (e.transition >= 0 && clock - e.transitionStart >= LucciForm.ticks(e.transition, true)) {
            e.transition = -1;
        }
        e.holdWeightO = e.holdWeight;
        e.holdWeight = e.hold >= 0 ? Math.min(1.0F, e.holdWeight + 0.25F) : Math.max(0.0F, e.holdWeight - 0.2F);
        boolean extra = e.action >= 0 && LucciForm.extra(e.action);
        boolean busy = e.action >= 0 && !extra && clock - e.actionStart < LucciForm.ticks(e.action, awakened) || e.hold >= 0
            || e.transition >= 0;
        e.idle = e.speed < 0.01F && !busy ? e.idle + 1 : 0;
        if (e.idle == 0) {
            e.nextLook = FIRST_EXTRA;
            if (extra && e.speed >= 0.01F) {
                e.action = -1; // a step cuts an idle one-shot short
            }
        } else if (e.idle >= e.nextLook && (e.phase == LucciForm.HYBRID || e.phase == LucciForm.AWAKENED)) {
            int[] pool = awakened ? LucciForm.AWAKENED_EXTRAS : LucciForm.HYBRID_EXTRAS;
            int pick = pool[Math.floorMod(player.m_19879_() * 31 + e.extras * 7 + e.extras / pool.length, pool.length)];
            e.extras++;
            e.action = pick;
            e.actionStart = clock;
            e.nextLook = e.idle + LucciForm.ticks(pick, awakened) + EXTRA_GAP + Math.floorMod(player.m_19879_() * 97 + e.extras * 53, EXTRA_SPREAD);
        }
        if (player.f_20916_ > 0 && e.hurtWas == 0 && !busy && (e.phase == LucciForm.HYBRID || e.phase == LucciForm.AWAKENED)) {
            e.action = LucciForm.HIT_RECOIL;
            e.actionStart = clock;
        }
        e.hurtWas = player.f_20916_;
    }

    /**
     * The awakened form's gallop a tick on: begun through run_start once it goes fast enough (from the upright stance, never a
     * crossfade with it), and, once it slows, run on in place to its cycle's boundary before run_stop takes it back up (motion).
     */
    static void gallop(Entry e) {
        if (e.phase != LucciForm.AWAKENED) {
            e.galloping = false;
            e.stopping = false;
            e.transition = -1;
            return;
        }
        boolean acting = e.action >= 0 && !LucciForm.extra(e.action) && clock - e.actionStart < LucciForm.ticks(e.action, true);
        if (!e.galloping) {
            if (e.speed >= LucciForm.GALLOP_ON && e.transition != LucciForm.RUN_STOP && !acting) {
                e.galloping = true;
                e.stopping = false;
                e.transition = LucciForm.RUN_START;
                e.transitionStart = clock;
                if (e.action >= 0 && LucciForm.extra(e.action)) {
                    e.action = -1;
                }
            }
        } else {
            e.stopping = e.speed < LucciForm.GALLOP_OFF && e.transition != LucciForm.RUN_START;
        }
    }

    // ------------------------------------------------------------------------------------------------------ the forms drawn

    static float ticks(Entry e, float partial) {
        return clock - e.since + partial;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hideHuman(RenderPlayerEvent.Pre event) {
        if (ENTRIES.isEmpty()) {
            return;
        }
        Player player = event.getEntity();
        Entry e = ENTRIES.get(player.m_19879_());
        if (e == null || !LucciForm.humanHidden(e.phase, ticks(e, event.getPartialTick()))) {
            return;
        }
        // in the world only (the inventory's portrait keeps the human)
        boolean world = com.hexhaki.fx.client.FxDraw.world(event.getPoseStack(), 0.0F, 0.0F, 0.0F).m_82554_(player.m_20318_(event.getPartialTick())
            .m_82546_(com.hexhaki.fx.client.FxDraw.camera().m_90583_())) < 8.0;
        if (world) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void hideHands(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        Entry e = minecraft.f_91074_ == null || ENTRIES.isEmpty() ? null : ENTRIES.get(minecraft.f_91074_.m_19879_());
        if (e != null && LucciForm.humanHidden(e.phase, ticks(e, event.getPartialTick()))) {
            event.setCanceled(true);
        }
    }

    static float wrap(float degrees) {
        float d = degrees % 360.0F;
        return d >= 180.0F ? d - 360.0F : d < -180.0F ? d + 360.0F : d;
    }

    /** The yaw a form is drawn at: locked by a move, else the way its player looks. */
    static float yaw(Entry e, Player player, float partial) {
        if (e.faceUntil >= 0 && clock + partial < e.faceUntil) {
            return e.faceYaw;
        }
        return player.f_20886_ + wrap(player.f_20885_ - player.f_20886_) * partial;
    }

    private static final LucciForm.Motion NOW = new LucciForm.Motion();

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || ENTRIES.isEmpty() && GHOSTS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        float partial = event.getPartialTick();
        Vec3 camera = event.getCamera().m_90583_();
        PoseStack stack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        boolean firstPerson = minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON;
        try {
            for (Map.Entry<Integer, Entry> en : ENTRIES.entrySet()) {
                Entry e = en.getValue();
                if (!(level.m_6815_(en.getKey()) instanceof Player player)) {
                    continue;
                }
                if (player == minecraft.f_91074_ && firstPerson) {
                    continue; // the eye is inside the form: only the world is seen
                }
                draw(e, player, stack, buffers, camera, partial, level);
            }
            ghosts(stack, buffers, camera, partial);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "LucciFx.render");
            ENTRIES.clear();
            GHOSTS.clear();
        }
    }

    static void draw(Entry e, Player player, PoseStack stack, MultiBufferSource.BufferSource buffers, Vec3 camera, float partial,
                     ClientLevel level) {
        float t = ticks(e, partial);
        int which = LucciForm.model(e.phase);
        DragonModel m = model(which);
        float grow = LucciForm.grow(e.phase, t);
        if (m == null || grow < 0.02F) {
            e.manePower = 0.0F;
            e.frontCount = 0;
            return;
        }
        if (e.poses[which] == null) {
            e.poses[which] = new DragonPose(m);
            e.pos[which] = new float[m.parts.length][];
            e.nrm[which] = new float[m.parts.length][];
            for (int i = 0; i < m.parts.length; i++) {
                e.pos[which][i] = new float[m.parts[i].vertices() * 3];
                e.nrm[which][i] = new float[m.parts[i].vertices() * 3];
            }
        }
        DragonPose pose = e.poses[which];
        boolean awakened = which == LucciForm.MODEL_AWAKENED;
        if (which == LucciForm.MODEL_AWAKEN) {
            pose.rest();
            DragonModel.Clip clip = m.clips.get("awaken");
            if (clip != null) {
                pose.clip(clip, Math.min(clip.seconds(), t / 20.0F), false, 1.0F);
            }
            pose.solve();
        } else {
            LucciForm.Motion mo = NOW;
            float speed = e.speed;
            if (awakened) {
                LucciForm.awakenedGait(speed, e.galloping, mo.gaits);
            } else {
                LucciForm.gait(speed, mo.gaits);
            }
            mo.transition = awakened && e.transition >= 0 ? e.transition : -1;
            mo.transitionTicks = clock - e.transitionStart + partial;
            mo.cycle = e.cycleO + (e.cycle - e.cycleO) * partial;
            if (mo.cycle < 0.0F) {
                mo.cycle += 1.0F;
            }
            mo.action = -1;
            mo.actionWeight = 0.0F;
            if (e.action >= 0) {
                float at = clock - e.actionStart + partial;
                float w = LucciForm.actionWeight(e.action, at, awakened);
                if (w <= 0.0F && at > 1.0F) {
                    e.action = -1;
                } else {
                    mo.action = e.action;
                    mo.actionTicks = at;
                    mo.actionWeight = w;
                }
            }
            float hw = e.holdWeightO + (e.holdWeight - e.holdWeightO) * partial;
            mo.hold = hw > 0.001F && e.hold >= 0 ? e.hold : hw > 0.001F ? LucciForm.GUARD_IDLE : -1;
            mo.holdTicks = clock - e.holdStart + partial;
            mo.holdWeight = hw;
            mo.look = player.f_19860_ + (player.m_146909_() - player.f_19860_) * partial;
            mo.turn = 0.0F;
            LucciForm.pose(m, pose, mo, (clock + partial) / 20.0F + (player.m_19879_() % 7) * 0.4F);
        }
        double x = player.f_19790_ + (player.m_20185_() - player.f_19790_) * partial;
        double y = player.f_19791_ + (player.m_20186_() - player.f_19791_) * partial;
        double z = player.f_19792_ + (player.m_20189_() - player.f_19792_) * partial;
        float s = LucciForm.SCALE * grow;
        float[] place = placement(x - camera.f_82479_, y - camera.f_82480_, z - camera.f_82481_, yaw(e, player, partial), s);
        e.lastPlace = placement(x, y, z, yaw(e, player, partial), s);
        Matrix4f view = stack.m_85850_().m_252922_();
        float[] mat = mul(view(view), place);
        float[] nm = normals(stack, place, s);
        int light = LevelRenderer.m_109541_(level, BlockPos.m_274561_(x, y + LucciRules.HYBRID_EYE, z));
        int overlay = com.hexhaki.piece.client.FormHurt.of(player);
        VertexConsumer body = buffers.m_6299_(RenderType.m_110458_(ATLAS));
        for (int i = 0; i < m.parts.length; i++) {
            DragonModel.Part part = m.parts[i];
            pose.skin(part, e.pos[which][i], e.nrm[which][i]); // the ribbon's links with the rest: one body, one texture
            emit(body, part, e.pos[which][i], e.nrm[which][i], mat, nm, part.kind == DragonModel.GLOW ? 0xF000F0 : light, overlay, 1.0F, 1.0F,
                1.0F, 1.0F);
        }
        buffers.m_109912_(RenderType.m_110458_(ATLAS));
        e.frontCount = 0;
        if (awakened) {
            // black fire burning along the whole ribbon, as on the mane
            e.frontPower = 0.75F;
            front(e, m, e.pos[which]);
        }
        mane(e, m, pose, which, t);
        if (awakened) {
            AwakenedFx.sample(player.m_19879_(), m, pose, e.lastPlace); // the limbs' places, for the cutscenes' trails and rings
        }
    }

    /**
     * The black fire on the mane {@code t} ticks into the phase: none until the awakening's roar, bursting at once to its full height at
     * {@link #ROAR}, settling into a lower burn that stays with the awakened form; the mane's bones' places kept for the effects pass.
     */
    static void mane(Entry e, DragonModel m, DragonPose pose, int which, float t) {
        float power = 0.0F;
        if (e.phase == LucciForm.AWAKENING) {
            power = t < ROAR ? 0.0F : Math.min(1.0F, (t - ROAR) / 2.0F);
        } else if (e.phase == LucciForm.AWAKENED) {
            power = 1.0F - 0.6F * Math.min(1.0F, t / 40.0F);
        } else if (e.phase == LucciForm.REVERT_AWAKENED) {
            power = Math.max(0.0F, 0.4F * (1.0F - t / LucciForm.SWAP));
        }
        e.manePower = power;
        e.maneCount = 0;
        if (power <= 0.02F || e.lastPlace == null) {
            return;
        }
        String prefix = which == LucciForm.MODEL_AWAKEN ? "a_" : "";
        float[] o = new float[3];
        for (String name : MANE) {
            int b = m.bone(prefix + name);
            if (b < 0) {
                continue;
            }
            pose.origin(b, o);
            double[] w = apply(e.lastPlace, o[0], o[1], o[2]);
            e.mane[e.maneCount * 3] = w[0];
            e.mane[e.maneCount * 3 + 1] = w[1];
            e.mane[e.maneCount * 3 + 2] = w[2];
            e.maneCount++;
        }
    }

    /** The ribbon's burning points this frame (LucciForm.ribbonFire: spread over its whole length), from its parts as just skinned. */
    static void front(Entry e, DragonModel m, float[][] pos) {
        if (e.lastPlace == null) {
            return;
        }
        int[] at = LucciForm.ribbonFire(m);
        for (int s = 0; s + 1 < at.length && e.frontCount < FRONT; s += 2) {
            DragonModel.Part part = m.parts[at[s]];
            float[] p = pos[at[s]];
            int n = at[s + 1];
            float x = 0.0F;
            float y = 0.0F;
            float z = 0.0F;
            for (int c = 0; c < 4; c++) {
                int k = part.quads[n * 4 + c];
                x += p[k * 3] * 0.25F;
                y += p[k * 3 + 1] * 0.25F;
                z += p[k * 3 + 2] * 0.25F;
            }
            double[] w = apply(e.lastPlace, x, y, z);
            e.front[e.frontCount * 3] = w[0];
            e.front[e.frontCount * 3 + 1] = w[1];
            e.front[e.frontCount * 3 + 2] = w[2];
            e.frontCount++;
        }
    }

    /** The place of a form (3 x 4, row-major): at the feet, turned to {@code yaw}, scaled; its model's front (-z) the way it faces. */
    static float[] placement(double x, double y, double z, float yaw, float s) {
        double a = Math.toRadians(180.0 - yaw);
        float c = (float) Math.cos(a);
        float sn = (float) Math.sin(a);
        return new float[] {c * s, 0.0F, sn * s, (float) x, 0.0F, s, 0.0F, (float) y, -sn * s, 0.0F, c * s, (float) z};
    }

    static double[] apply(float[] p, float x, float y, float z) {
        return new double[] {p[0] * x + p[1] * y + p[2] * z + p[3], p[4] * x + p[5] * y + p[6] * z + p[7], p[8] * x + p[9] * y + p[10] * z + p[11]};
    }

    static double[] turn(float[] p, float x, float y, float z) {
        double ox = p[0] * x + p[1] * y + p[2] * z;
        double oy = p[4] * x + p[5] * y + p[6] * z;
        double oz = p[8] * x + p[9] * y + p[10] * z;
        double l = Math.max(1.0E-9, Math.sqrt(ox * ox + oy * oy + oz * oz));
        return new double[] {ox / l, oy / l, oz / l};
    }

    /** The view's 3 x 4, read through the calls the original makes. */
    static float[] view(Matrix4f view) {
        Vector3f o = view.transformPosition(new Vector3f(0.0F, 0.0F, 0.0F));
        Vector3f ax = view.transformDirection(new Vector3f(1.0F, 0.0F, 0.0F));
        Vector3f ay = view.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F));
        Vector3f az = view.transformDirection(new Vector3f(0.0F, 0.0F, 1.0F));
        return new float[] {ax.x, ay.x, az.x, o.x, ax.y, ay.y, az.y, o.y, ax.z, ay.z, az.z, o.z};
    }

    /** The normals' 3 x 3: the view's turn times the place's, its scale taken out. */
    static float[] normals(PoseStack stack, float[] p, float s) {
        org.joml.Matrix3f turn = stack.m_85850_().m_252943_();
        Vector3f nx = turn.transform(new Vector3f(1.0F, 0.0F, 0.0F));
        Vector3f ny = turn.transform(new Vector3f(0.0F, 1.0F, 0.0F));
        Vector3f nz = turn.transform(new Vector3f(0.0F, 0.0F, 1.0F));
        float[] n = {nx.x, ny.x, nz.x, nx.y, ny.y, nz.y, nx.z, ny.z, nz.z};
        float[] out = new float[9];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                out[r * 3 + c] = (n[r * 3] * p[c] + n[r * 3 + 1] * p[4 + c] + n[r * 3 + 2] * p[8 + c]) / Math.max(1.0E-6F, s);
            }
        }
        return out;
    }

    /** a x b, both 3 x 4 affine row-major. */
    static float[] mul(float[] a, float[] b) {
        float[] o = new float[12];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 4; c++) {
                o[r * 4 + c] = a[r * 4] * b[c] + a[r * 4 + 1] * b[4 + c] + a[r * 4 + 2] * b[8 + c] + (c == 3 ? a[r * 4 + 3] : 0.0F);
            }
        }
        return o;
    }

    static void emit(VertexConsumer out, DragonModel.Part part, float[] pos, float[] nrm, float[] m, float[] n, int light, int overlay, float r,
                     float g, float b, float a) {
        int[] q = part.quads;
        float[] uv = part.uv;
        for (int i = 0; i < q.length; i++) {
            int k = q[i];
            float x = pos[k * 3];
            float y = pos[k * 3 + 1];
            float z = pos[k * 3 + 2];
            float nx = nrm == null ? 0.0F : nrm[k * 3];
            float ny = nrm == null ? 1.0F : nrm[k * 3 + 1];
            float nz = nrm == null ? 0.0F : nrm[k * 3 + 2];
            out.m_5954_(m[0] * x + m[1] * y + m[2] * z + m[3], m[4] * x + m[5] * y + m[6] * z + m[7], m[8] * x + m[9] * y + m[10] * z + m[11],
                r, g, b, a, uv[k * 2], uv[k * 2 + 1], overlay, light, n[0] * nx + n[1] * ny + n[2] * nz, n[3] * nx + n[4] * ny + n[5] * nz,
                n[6] * nx + n[7] * ny + n[8] * nz);
        }
    }

    /**
     * The ghosts a slip left: the body as it was, dark and fading, torn a little toward where it went. Unlit (they are drawn at full
     * light) and colour-only, as the game's own glowing layers: a translucent pass writing depth here, ahead of the water, left the
     * water undrawn behind a ghost.
     */
    static void ghosts(PoseStack stack, MultiBufferSource.BufferSource buffers, Vec3 camera, float partial) {
        if (GHOSTS.isEmpty()) {
            return;
        }
        Matrix4f view = stack.m_85850_().m_252922_();
        float[] v = view(view);
        VertexConsumer out = buffers.m_6299_(RenderType.m_234338_(ATLAS));
        for (Ghost g : GHOSTS) {
            double age = clock - g.born() + partial;
            float alpha = (float) (0.55 * (1.0 - age / GHOST_LIFE) * (1.0 - age / GHOST_LIFE));
            if (alpha < 0.01F) {
                continue;
            }
            float[] place = g.place().clone();
            double drift = 0.25 * age / GHOST_LIFE;
            place[3] += (float) (g.d().f_82479_ * drift - camera.f_82479_);
            place[7] -= (float) camera.f_82480_;
            place[11] += (float) (g.d().f_82481_ * drift - camera.f_82481_);
            float[] mat = mul(v, place);
            float[] nm = {0, 0, 0, 0, 1, 0, 0, 0, 0};
            for (int i = 0; i < g.model().parts.length; i++) {
                if (g.pos()[i] != null) {
                    emit(out, g.model().parts[i], g.pos()[i], null, mat, nm, 0xF000F0, 0, 0.12F, 0.06F, 0.2F, alpha);
                }
            }
        }
        buffers.m_109912_(RenderType.m_234338_(ATLAS));
    }

    // ------------------------------------------------------------------------------------------------------ one's own camera

    /**
     * One's own third-person camera in a form (client/dragon/DragonCamera.position asks): behind the form's eyes along the look's own
     * line, gliding out as the body swells, stopping short of any block between; null otherwise.
     */
    public static Vec3 camera(Entity entity, float partial) {
        Vec3 own = ownCamera(entity, partial);
        if (own == null) {
            return null;
        }
        Vec3 scene = AwakenedFx.camera(entity, partial, own);
        return scene != null ? scene : own; // Infinity Drive's or Heaven's Demise's cutscene first
    }

    /** One's own form camera, the cutscene aside (null: not in a form, or the first person). */
    static Vec3 ownCamera(Entity entity, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (ENTRIES.isEmpty() || entity == null || entity != minecraft.f_91074_) {
            return null;
        }
        Entry e = ENTRIES.get(entity.m_19879_());
        CameraType type = minecraft.f_91066_.m_92176_();
        if (e == null || type == CameraType.FIRST_PERSON) {
            return null;
        }
        float grown = LucciForm.camera(e.phase, ticks(e, partial));
        double most = LucciForm.awakened(e.phase) || e.phase == LucciForm.AWAKENING || e.phase == LucciForm.REVERT_AWAKENED ? BACK_AWAKENED
            : BACK_HYBRID;
        Vec3 eye = entity.m_20299_(partial);
        Vec3 look = entity.m_20252_(partial);
        if (type == CameraType.THIRD_PERSON_FRONT) {
            look = look.m_82490_(-1.0);
        }
        double back = 4.0 + (most - 4.0) * grown;
        return com.hexhaki.piece.client.dragon.DragonCamera.shoulder(entity, eye, look, back, type == CameraType.THIRD_PERSON_FRONT);
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ENTRIES.clear();
        LucciBodies.clear();
        PUFFS.clear();
        CLOUDS.clear();
        RINGS.clear();
        LAUNCHES.clear();
        DUSTS.clear();
        CUTS.clear();
        SLIPS.clear();
        GHOSTS.clear();
        CONES.clear();
        AwakenedFx.clear();
        MEETS.clear();
        STOMPS.clear();
        BLADES.clear();
        fromFirstPerson = false;
    }

    // ------------------------------------------------------------------------------------------------------ the effects drawn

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

    static boolean empty() {
        if (!(PUFFS.isEmpty() && CLOUDS.isEmpty() && RINGS.isEmpty() && LAUNCHES.isEmpty() && DUSTS.isEmpty() && CUTS.isEmpty() && SLIPS.isEmpty()
            && CONES.isEmpty() && MEETS.isEmpty() && STOMPS.isEmpty() && BLADES.isEmpty())) {
            return false;
        }
        return AwakenedFx.empty();
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || empty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        try {
            SINK.buffer = buffers.m_6299_(type);
            draw(event.getCamera().m_90583_(), event.getPartialTick());
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "LucciFx.stage");
        }
        FireMesh.palette(FireMesh.BAND);
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    /** World points (x, y, z each) made eye-relative. */
    static double[] relative(double[] world, int count, double cx, double cy, double cz) {
        double[] out = new double[count * 3];
        for (int i = 0; i < count; i++) {
            out[i * 3] = world[i * 3] - cx;
            out[i * 3 + 1] = world[i * 3 + 1] - cy;
            out[i * 3 + 2] = world[i * 3 + 2] - cz;
        }
        return out;
    }

    static boolean far(Vec3 at, Vec3 cam) {
        return at.m_82557_(cam) > FAR * FAR;
    }

    static void draw(Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        for (Puff p : PUFFS) {
            if (!far(p.at(), cam)) {
                UshiArt.puff(SINK, p.at().f_82479_ - cx, p.at().f_82480_ - cy, p.at().f_82481_ - cz, p.radius(), clock - p.born() + partial, p.seed());
            }
        }
        for (Puff p : CLOUDS) {
            if (!far(p.at(), cam)) {
                com.hexhaki.piece.lucci.LeopardInk.smoke(SINK, p.at().f_82479_ - cx, p.at().f_82480_ - cy, p.at().f_82481_ - cz, p.radius(),
                    clock - p.born() + partial, p.seed());
            }
        }
        // the black fire on the awakened mane and along its ribbon (Diable Jambe's fire, in black)
        for (Map.Entry<Integer, Entry> en : ENTRIES.entrySet()) {
            Entry e = en.getValue();
            if (e.manePower > 0.02F && e.maneCount > 0) {
                com.hexhaki.piece.blackleg.LegFire.flames(SINK, relative(e.mane, e.maneCount, cx, cy, cz), e.maneCount, 0.2, e.manePower,
                    clock + partial, com.hexhaki.piece.blackleg.LegFire.BLACK, 0.35, 0xA27CF2, en.getKey());
            }
            if (e.frontCount > 0 && e.frontPower > 0.02F) {
                com.hexhaki.piece.blackleg.LegFire.flames(SINK, relative(e.front, e.frontCount, cx, cy, cz), e.frontCount, 0.1, e.frontPower,
                    clock + partial, com.hexhaki.piece.blackleg.LegFire.BLACK, 0.35, 0xA27CF2, en.getKey() + 7);
            }
        }
        for (Ring r : RINGS) {
            if (far(r.at(), cam)) {
                continue;
            }
            double x = r.at().f_82479_ - cx;
            double y = r.at().f_82480_ - cy;
            double z = r.at().f_82481_ - cz;
            double age = clock - r.born() + partial;
            Vec3 d = r.d();
            switch (r.what()) {
                case DEMISE -> UshiArt.ring(SINK, x, y, z, d.f_82479_, d.f_82480_, d.f_82481_, r.size(), age, r.seed());
                case LucciMoves.AIR -> FangArt.ring(SINK, x, y, z, d.f_82479_, d.f_82480_, d.f_82481_, r.size(), age, air(r.dark()), r.seed());
                case LucciMoves.WARD -> FangArt.ward(SINK, x, y, z, d.f_82479_, d.f_82480_, d.f_82481_, age, blow(r.dark()), r.seed());
                default -> {
                    if (r.what() == LucciMoves.HEAVY && !r.dark()) {
                        // the hybrid's heavy blows are its claws; the awakened form's moves draw their own (AwakenedFx)
                        FangArt.rend(SINK, x, y, z, d.f_82479_, d.f_82480_, d.f_82481_, FireMesh.rand(r.seed(), 3) < 0.5 ? 1.05 : 2.1, r.size(), age,
                            FangArt.AMBER, r.seed());
                    } else {
                        FangArt.pierce(SINK, x, y, z, d.f_82479_, d.f_82480_, d.f_82481_, r.size(), age, blow(r.dark()), r.seed());
                    }
                }
            }
        }
        for (Ring r : LAUNCHES) {
            if (!far(r.at(), cam)) {
                FangArt.launch(SINK, r.at().f_82479_ - cx, r.at().f_82480_ - cy, r.at().f_82481_ - cz, r.d().f_82479_, r.d().f_82480_,
                    r.d().f_82481_, r.size(), clock - r.born() + partial, air(r.dark()), r.seed());
            }
        }
        for (Ring r : DUSTS) {
            if (!far(r.at(), cam)) {
                FangArt.burst(SINK, r.at().f_82479_ - cx, r.at().f_82480_ - cy, r.at().f_82481_ - cz, r.d().f_82479_, r.d().f_82481_,
                    clock - r.born() + partial, air(r.dark()), r.seed());
            }
        }
        for (Ring r : SLIPS) {
            if (!far(r.at(), cam)) {
                FangArt.slip(SINK, r.at().f_82479_ - cx, r.at().f_82480_ - cy, r.at().f_82481_ - cz, r.size(), r.d().f_82479_, r.d().f_82481_,
                    clock - r.born() + partial, air(r.dark()), r.seed());
            }
        }
        for (Ring c : CUTS) {
            if (!far(c.at(), cam)) {
                double[] span = tilted(c.d(), c.size());
                FangArt.cut(SINK, c.at().f_82479_ - cx, c.at().f_82480_ - cy, c.at().f_82481_ - cz, c.d().f_82479_, c.d().f_82480_, c.d().f_82481_,
                    span[0], span[1], span[2], clock - c.born() + partial, c.what() == 1 ? FangArt.COATED : air(c.dark()), c.seed());
            }
        }
        for (Burst b : CONES) {
            if (!far(b.at(), cam)) {
                FangArt.king(SINK, b.at().f_82479_ - cx, b.at().f_82480_ - cy, b.at().f_82481_ - cz, b.d().f_82479_, b.d().f_82480_, b.d().f_82481_,
                    b.size(), b.half(), clock - b.born() + partial, b.dark(), b.seed());
            }
        }
        for (Slam s : STOMPS) {
            if (!far(s.at(), cam)) {
                double x = s.at().f_82479_ - cx;
                double y = s.at().f_82480_ - cy;
                double z = s.at().f_82481_ - cz;
                double age = clock - s.born() + partial;
                if (s.lie() != null) {
                    FangArt.quake(SINK, x, y, z, s.radius(), age, air(s.dark()), s.seed(), s.lie().heights(), s.lie().colours());
                } else {
                    FangArt.boom(SINK, x, y, z, s.radius() * 0.7, age, 18.0, air(s.dark()), s.dark(), s.seed());
                }
            }
        }
        for (Ring r : MEETS) {
            if (!far(r.at(), cam)) {
                FangArt.meet(SINK, r.at().f_82479_ - cx, r.at().f_82480_ - cy, r.at().f_82481_ - cz, r.d().f_82479_, r.d().f_82480_, r.d().f_82481_,
                    LucciRules.CROSS_TILT, r.size(), clock - r.born() + partial, air(r.dark()), r.seed());
            }
        }
        for (Blade b : BLADES.values()) {
            double age = clock - b.born + partial;
            double run = Math.min(b.reach, LucciRules.BLADE_SPEED * age);
            Vec3 at = b.from.m_82549_(b.d.m_82490_(run));
            if (far(at, cam)) {
                continue;
            }
            double fade = b.ended >= 0 ? (clock - b.ended + partial) / 5.0 : (age - b.life) / 5.0;
            FangArt.fang(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, b.d.f_82479_, b.d.f_82480_, b.d.f_82481_, b.span[0],
                b.span[1], b.span[2], b.width, age, Math.max(0.0, Math.min(1.0, fade)), b.haki, b.dark, b.width >= LucciRules.RAKE_WIDTH, b.seed);
        }
        AwakenedFx.draw(SINK, cam, partial);
    }
}
