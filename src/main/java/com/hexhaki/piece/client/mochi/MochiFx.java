package com.hexhaki.piece.client.mochi;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.mochi.MochiDraw;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.MochiMoves;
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
import net.minecraft.world.entity.LivingEntity;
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

/**
 * 3.5.5: the Mochi Mochi no Mi as every client sees it (server/MochiMoves sends S2CUoFx kinds 256 to 276; client/dragon/UoFx hands them
 * here), drawn once a frame after the particles through the game's own debugQuads type (alpha blended, depth tested), eye-centred
 * (mochi/MochiDraw, mochi/MochiArt: the house's banded solids, as the Light, Gura and Magma fruits'). The arms leave the user's
 * shoulders as they are now; with Armament on, every fist and its arm are black (the owner's rule). One's own Zan Giri wheel is carried
 * here (as Supa's dash: the user's own client moves the body), the body hidden while it rolls.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class MochiFx {
    private static long clock;
    private static boolean kitAdded;

    record Punch(int user, int which, double reach, long born, boolean coat, int seed) {
    }

    record Splat(Vec3 at, Vec3 way, double size, long born, int seed) {
    }

    record Boom(Vec3 at, double size, long born, int seed) {
    }

    /** Yaki Mochi's forearm swelling (by user). */
    record Swell(long born, long until, boolean coat) {
    }

    record Fist(Vec3 from, Vec3 step, long born, int flight, boolean coat, int seed, double charge) {
    }

    /**
     * 3.6.3: Buzz Cut Mochi (by user): the roll (its way so far, a point about every block, and when it passed each), then the cinematic
     * from the catch (where the user stood, the yaw they faced, the ones stuck to the ball).
     */
    static final class Buzz {
        final long born;
        final int ticks;
        final int seed;
        long caught = -1;
        long missed = -1;
        Vec3 feet;
        float yaw0;
        final java.util.Set<Integer> victims = new java.util.HashSet<>();
        final double[] path = new double[3 * MochiDraw.BUZZ_PATH_MOST];
        final double[] passed = new double[MochiDraw.BUZZ_PATH_MOST];
        int count;
        double rolled;
        Vec3 last;
        /** 3.6.6: Scorching Buzz Cut's (the fire over it: MochiV2.scorch*; 3.6.8: two more turns, a bigger crater). */
        boolean scorch;

        double turns() {
            return this.scorch ? MochiDraw.SCORCH_TURNS : MochiDraw.BUZZ_TURNS;
        }

        Buzz(long born, int ticks, int seed) {
            this.born = born;
            this.ticks = ticks;
            this.seed = seed;
        }

        boolean rolling(long clock) {
            return this.caught < 0 && this.missed < 0 || this.caught >= 0 && clock - this.caught < 2 || this.missed >= 0 && clock - this.missed < 2;
        }

        double since(long clock) {
            return this.caught < 0 ? -1.0 : clock - this.caught;
        }
    }

    /** 3.6.4: the Awakening coming on (where), a trident swing (by whom, which, its feet then), a trident's blow (where, which, the ground). */
    record AwakeBurst(Vec3 at, long born, int seed) {
    }

    record Swing(int user, int k, Vec3 feet, long born, int seed) {
    }

    record Struck(Vec3 at, int k, double ground, long born, int seed) {
    }

    /** 3.6.6: Power Mochi's donuts out (since when, gone since when: -1 while they last), a punch (whose, which donut, where it lands). */
    static final class PowerOn {
        final long born;
        final int seed;
        long gone = -1;

        PowerOn(long born, int seed) {
            this.born = born;
            this.seed = seed;
        }
    }

    record PowerHit(int user, int side, Vec3 at, long born, int seed) {
    }

    /** 3.6.6: Grilled Lance held (by user: since, until), in flight (by seed), and where it struck (the ground there). */
    record LanceHeld(long born, long until) {
    }

    record LanceFly(Vec3 from, Vec3 step, long born, int flight, int seed) {
    }

    record LanceHit(Vec3 at, double ground, long born, int seed) {
    }

    /** 3.6.6: Elastic Lasso (by user): whirled since, thrown when (-1 not yet), whom it caught (-1 none), where it goes, when they arrived. */
    static final class Lasso {
        final long born;
        long thrown = -1;
        int body = -1;
        Vec3 aim;
        long arrived = -1;
        /** 4.8.2: how long its band takes to shoot out (MochiV2.lassoShoot of the way from the hand to its end). */
        double shoot = com.hexhaki.piece.mochi.MochiV2.LASSO_SHOOT;

        Lasso(long born) {
            this.born = born;
        }
    }

    record Burst(Vec3 at, double size, long born, int seed) {
    }

    /** 3.6.6: Blazing Storm (by user): since when, the point it batters (eased from the last one over a volley). */
    static final class Storm {
        final long born;
        final int seed;
        Vec3 aim;
        Vec3 was;
        long aimed;

        Storm(long born, int seed, Vec3 aim) {
            this.born = born;
            this.seed = seed;
            this.aim = aim;
            this.was = aim;
            this.aimed = born;
        }
    }

    /** 3.6.6: Oblivion: the user's feet, the feet of the one it holds. */
    record Oblivion(Vec3 feet, Vec3 there, long born, int seed) {
    }

    /** 3.6.3: Buzz Cut Mochi's blow (the ball where it struck) and its slam's ground. */
    record BuzzMark(Vec3 at, long born, int seed, boolean ground, boolean scorch) {
    }

    record Stuck(Vec3 at, double height, long born, int ticks) {
    }

    /** 4.8.6: a great cloud of dust on its own (Thunder Bagua's crash, client/sword/SwordFx): the Buzz Cut slam's (MochiDraw.dust). */
    record Dust(Vec3 at, long born, int seed) {
    }

    /** 3.6.3: the reference's moves. */
    record Muddle(Vec3 at, Vec3 way, double length, long born, int ticks, int seed) {
    }

    /** 3.6.3: Lotus Mochi Combo's donut (by its user), the one its fist hit once known (-1 until then), and where they stood. */
    static final class Lotus {
        final int user;
        final long born;
        final boolean coat;
        final int seed;
        int body = -1;
        double ground = Double.NaN;

        Lotus(int user, long born, boolean coat, int seed) {
            this.user = user;
            this.born = born;
            this.coat = coat;
            this.seed = seed;
        }
    }

    /** 4.8.2: Lotus Mochi Combo (mochi/LotusArm) by its user: whom it is for (-1 a miss), since, where it was aimed, the way to them. */
    record Combo(int body, long born, boolean coat, int seed, Vec3 at, double fx, double fz) {
    }

    static final Map<Integer, Combo> COMBOS = new HashMap<>();

    /** 4.8.2: X's claw (MochiDraw.claw): where, since, Armament. */
    record ClawUp(Vec3 at, Vec3 way, long born, boolean coat, int seed) {
    }

    private static final List<ClawUp> CLAWS = new ArrayList<>();

    /** 3.6.3: the one the Lotus fist hit, thrown up from {@code ground} (feet) at {@code born}. */
    record LotusRise(int body, Vec3 ground, long born, int seed, double wx, double wz, boolean coat) {
    }

    /** 3.6.3: a Lotus blow in the air on {@code body} from {@code side}. */
    /** 3.6.3: the giant fist's donut {@code top} over {@code body}, the ground under them. */
    record LotusSlam(int body, Vec3 top, double ground, long born, boolean coat, int seed) {
    }

    /** 3.6.3: where the Lotus slam drove them into the ground. */
    record LotusGround(Vec3 at, long born, int seed) {
    }

    /** Chestnut Mochi's donut (by user): out until, its last spike. */
    static final class Chestnut {
        final long born;
        final long until;
        final int seed;
        final boolean coat;
        long ended = -1;
        long fired = -100;
        /** Where it hangs (fixed where it rose: it never follows its user), the way faced then, the ground under it then. */
        final Vec3 at;
        final Vec3 way;
        final double ground;

        Chestnut(long born, long until, int seed, boolean coat, Vec3 at, Vec3 way, double ground) {
            this.born = born;
            this.until = until;
            this.seed = seed;
            this.coat = coat;
            this.at = at;
            this.way = way;
            this.ground = ground;
        }
    }

    record Spike(int user, Vec3 at, long born, int seed) {
    }

    /** Mochi Anemone held (by user): its area, until when; ended once let go. */
    static final class Area {
        final Vec3 at;
        final double radius;
        final long born;
        final long until;
        final boolean coat;
        final int seed;
        long ended = -1;

        Area(Vec3 at, double radius, long born, long until, boolean coat, int seed) {
            this.at = at;
            this.radius = radius;
            this.born = born;
            this.until = until;
            this.coat = coat;
            this.seed = seed;
        }
    }

    record Strike(int user, int donut, Vec3 at, long born) {
    }

    static final int MOST = 64;
    static final double FAR = 160.0;
    private static final List<Punch> PUNCHES = new ArrayList<>();
    private static final List<Splat> SPLATS = new ArrayList<>();
    private static final List<Boom> BOOMS = new ArrayList<>();
    static final Map<Integer, Swell> SWELLS = new HashMap<>();
    static final Map<Integer, Fist> FISTS = new HashMap<>();
    static final Map<Integer, Buzz> WHEELS = new HashMap<>();
    private static final List<BuzzMark> MARKS = new ArrayList<>();
    private static final List<Dust> DUSTS = new ArrayList<>();

    /** 4.8.6: a great cloud of dust at {@code at} (the ground), as the Buzz Cut slam throws up. */
    public static void dust(Vec3 at) {
        add(DUSTS, new Dust(at, clock, (int) (at.f_82479_ * 31.0 + at.f_82481_ * 17.0) ^ (int) clock));
    }
    static final Map<Integer, Stuck> STUCKS = new HashMap<>();
    private static final List<Muddle> MUDDLES = new ArrayList<>();
    private static final List<Lotus> LOTUSES = new ArrayList<>();
    private static final List<LotusSlam> SLAMS = new ArrayList<>();
    private static final List<LotusRise> RISES = new ArrayList<>();
    private static final List<LotusGround> GROUNDS = new ArrayList<>();
    static final Map<Integer, Chestnut> CHESTNUTS = new HashMap<>();
    private static final List<Spike> SPIKES = new ArrayList<>();
    static final Map<Integer, Area> AREAS = new HashMap<>();
    private static final List<Strike> STRIKES = new ArrayList<>();
    /** 3.6.4: who is awakened (by entity id: the clock when last told; the server says it again every MochiMoves.AWAKE_RESEND ticks). */
    static final Map<Integer, Long> AWAKE = new HashMap<>();
    private static final List<AwakeBurst> BURSTS = new ArrayList<>();
    private static final List<Swing> SWINGS = new ArrayList<>();
    private static final List<Struck> STRUCK = new ArrayList<>();
    /** 3.6.6: Power Mochi's donuts (by user) and their punches. */
    static final Map<Integer, PowerOn> POWERS = new HashMap<>();
    private static final List<PowerHit> POWER_HITS = new ArrayList<>();
    /** 3.6.7: Mogura's swings (by user): when they began, when the last began, which it was. */
    static final Map<Integer, long[]> MOGURA = new HashMap<>();
    /** 3.6.6: Grilled Lance. */
    static final Map<Integer, LanceHeld> LANCES_HELD = new HashMap<>();
    static final Map<Integer, LanceFly> LANCES = new HashMap<>();
    private static final List<LanceHit> LANCE_HITS = new ArrayList<>();
    /** 3.6.6: Elastic Lasso, and the awakened Haki's pink bursts (the lasso's arrivals). */
    static final Map<Integer, Lasso> LASSOS = new HashMap<>();
    private static final List<Burst> PINK_BURSTS = new ArrayList<>();
    private static final List<Oblivion> OBLIVIONS = new ArrayList<>();
    static final Map<Integer, Storm> STORMS = new HashMap<>();
    /** How long the Anemone's rings and the Awakening's ground take to shrink away once ended. */
    /** 3.6.3: how long a donut takes to form and to go (ticks). */
    static final double FORM = 6.0;

    private MochiFx() {
    }

    static <T> void add(List<T> list, T value) {
        if (list.size() >= MOST) {
            list.remove(0);
        }
        list.add(value);
    }

    /**
     * The owner: "the awakening. I don't want the M1s. I just want default Minecraft M1s": awakened, the attack button is the game's own
     * punch again (the original's fruit keys take it otherwise), except while Power Mochi's donuts are out (their fists are the click).
     */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST, receiveCanceled = true)
    public static void vanillaPunch(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack() || !event.isCanceled()) {
            return;
        }
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (self == null || !com.hexhaki.fruit.client.FruitClient.active() || com.hexhaki.fruit.client.FruitClient.fruit(self.m_19879_()) != Fruit.MOCHI
            || !awakened(self.m_19879_())) {
            return;
        }
        PowerOn power = POWERS.get(self.m_19879_());
        if (power != null && power.gone < 0) {
            return;
        }
        event.setCanceled(false);
        event.setSwingHand(true);
    }

    static <T> void put(Map<Integer, T> map, int key, T value) {
        if (map.size() < MOST || map.containsKey(key)) {
            map.put(key, value);
        }
    }

    /** client/mochi/MochiClient: whether {@code user}'s Awakening is on (the panel shows the awakened moves). */
    static boolean awakened(int user) {
        Long last = AWAKE.isEmpty() ? null : AWAKE.get(user);
        return last != null && clock - last <= 2 * MochiMoves.AWAKE_RESEND + 10;
    }

    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        boolean coat = m.bz() > 0.5F;
        int phase = Math.round(m.bx());
        switch (m.kind()) {
            case MochiMoves.PUNCH -> add(PUNCHES, new Punch(m.user(), phase, m.size(), clock, coat, m.id() + m.user()));
            case MochiMoves.YAKI -> {
                if (phase == MochiMoves.YAKI_SWELL) {
                    put(SWELLS, m.user(), new Swell(clock, clock + m.ticks() + 2, coat));
                } else if (phase == MochiMoves.YAKI_FLY) {
                    SWELLS.remove(m.user());
                    put(FISTS, m.id(), new Fist(at, a, clock, m.ticks(), coat, m.id(), m.by()));
                } else {
                    SWELLS.remove(m.user());
                    FISTS.remove(m.id());
                }
            }
            case MochiMoves.WHEEL -> buzz(m, at, phase);
            case MochiMoves.STUCK -> {
                if (m.ticks() > 0) {
                    put(STUCKS, m.id(), new Stuck(at, m.size(), clock, m.ticks()));
                } else {
                    STUCKS.remove(m.id());
                }
            }
            case MochiMoves.SPLAT -> add(SPLATS, new Splat(at, unit(a), m.size(), clock, m.id()));
            case MochiMoves.BOOM -> add(BOOMS, new Boom(at, m.size(), clock, m.id()));
            case MochiMoves.MUDDLE -> add(MUDDLES, new Muddle(at, flat(a), m.size(), clock, m.ticks(), m.id()));
            case MochiMoves.CLAW -> add(CLAWS, new ClawUp(at, flat(a), clock, coat, m.id()));
            case MochiMoves.LOTUS -> lotus(m, at, a, phase, coat);
            case MochiMoves.CHESTNUT -> {
                if (phase == 1) {
                    put(CHESTNUTS, m.user(), new Chestnut(clock, clock + m.ticks(), m.id(), coat, at, flat(a), m.by()));
                } else {
                    Chestnut c = CHESTNUTS.get(m.user());
                    if (c != null && c.ended < 0) {
                        c.ended = clock;
                    }
                }
            }
            case MochiMoves.CHESTNUT_SPIKE -> {
                add(SPIKES, new Spike(m.user(), at, clock, m.id()));
                Chestnut c = CHESTNUTS.get(m.user());
                if (c != null) {
                    c.fired = clock;
                }
            }
            case MochiMoves.ANEMONE -> {
                if (phase == 1) {
                    put(AREAS, m.user(), new Area(at, m.size(), clock, clock + m.ticks(), coat, m.id()));
                } else {
                    Area n = AREAS.get(m.user());
                    if (n != null && n.ended < 0) {
                        n.ended = clock;
                    }
                }
            }
            case MochiMoves.ANEMONE_PUNCH -> add(STRIKES, new Strike(m.user(), m.id(), at, clock));
            case MochiMoves.AWAKEN -> {
                if (phase == 1) {
                    if (!awakened(m.user()) && m.by() < 0.5F) {
                        add(BURSTS, new AwakeBurst(at, clock, m.id()));
                    }
                    AWAKE.put(m.user(), clock);
                } else {
                    AWAKE.remove(m.user());
                    MOGURA.remove(m.user());
                }
            }
            case MochiMoves.POWER -> {
                PowerOn was = POWERS.get(m.user());
                if (phase == 1) {
                    if (was == null || was.gone >= 0) {
                        // told again for someone already out (by 1): their donuts shown formed, not formed again
                        put(POWERS, m.user(), new PowerOn(m.by() > 0.5F ? clock - (long) com.hexhaki.piece.mochi.MochiV2.POWER_FORM - 2 : clock, m.id()));
                    }
                } else if (was != null && was.gone < 0) {
                    was.gone = clock;
                }
            }
            case MochiMoves.POWER_PUNCH -> add(POWER_HITS, new PowerHit(m.user(), phase, at, clock, m.id()));
            case MochiMoves.LASSO -> {
                if (phase == MochiMoves.LASSO_WHIRL) {
                    put(LASSOS, m.user(), new Lasso(clock));
                } else if (phase == MochiMoves.LASSO_THROWN) {
                    Lasso l = LASSOS.get(m.user());
                    if (l != null) {
                        l.thrown = clock;
                        l.body = m.id();
                        l.aim = at;
                        Entity user = Minecraft.m_91087_().f_91073_ != null ? Minecraft.m_91087_().f_91073_.m_6815_(m.user()) : null;
                        double dist = user != null ? at.m_82554_(user.m_20182_().m_82520_(0.0, 1.2, 0.0)) : m.size();
                        l.shoot = com.hexhaki.piece.mochi.MochiV2.lassoShoot(dist);
                    }
                } else {
                    Lasso l = LASSOS.get(m.user());
                    if (l != null) {
                        l.arrived = clock;
                    }
                    add(PINK_BURSTS, new Burst(at, 1.8, clock, m.user() + (int) clock));
                }
            }
            case MochiMoves.OBLIVION -> add(OBLIVIONS, new Oblivion(at, at.m_82549_(a), clock, m.id()));
            case MochiMoves.STORM -> {
                if (phase == MochiMoves.STORM_ON) {
                    put(STORMS, m.user(), new Storm(clock, m.id(), at));
                } else {
                    Storm st = STORMS.get(m.user());
                    if (st != null) {
                        st.was = st.aim;
                        st.aim = at;
                        st.aimed = clock;
                    }
                }
            }
            case MochiMoves.LANCE -> {
                if (phase == MochiMoves.LANCE_HOLD) {
                    put(LANCES_HELD, m.user(), new LanceHeld(clock, clock + m.ticks() + 2));
                } else if (phase == MochiMoves.LANCE_FLY) {
                    LANCES_HELD.remove(m.user());
                    put(LANCES, m.id(), new LanceFly(at, a, clock, m.ticks(), m.id()));
                } else if (phase == MochiMoves.LANCE_HIT) {
                    LANCES.remove(m.id());
                    add(LANCE_HITS, new LanceHit(at, m.by(), clock, m.id()));
                } else {
                    LANCES_HELD.remove(m.user());
                }
            }
            case MochiMoves.TRIDENT -> {
                if (phase >= MochiMoves.TRIDENT_STRUCK) {
                    add(STRUCK, new Struck(at, phase - MochiMoves.TRIDENT_STRUCK, m.by(), clock, m.id()));
                } else {
                    ClientLevel world = Minecraft.m_91087_().f_91073_;
                    Entity user = world == null ? null : world.m_6815_(m.user());
                    if (user != null) {
                        AWAKE.put(m.user(), clock);
                        add(SWINGS, new Swing(m.user(), phase, user.m_20182_(), clock, m.id()));
                        // 3.6.7: Mogura out while the swings go on (formed out of mochi at the first)
                        long[] combo = MOGURA.get(m.user());
                        if (combo == null || clock - combo[1] > com.hexhaki.piece.mochi.MochiV2.TRIDENT_SWING + com.hexhaki.piece.mochi.MochiV2.MOGURA_LINGER
                            + com.hexhaki.piece.mochi.MochiV2.MOGURA_GONE) {
                            put(MOGURA, m.user(), new long[] {clock, clock, phase});
                        } else {
                            combo[1] = clock;
                            combo[2] = phase;
                        }
                    }
                }
            }
            default -> {
            }
        }
    }

    static boolean buzzDone(Buzz b) {
        return b.caught >= 0 ? clock - b.caught > MochiDraw.BUZZ_END + 2 : b.missed >= 0 ? clock - b.missed > MochiDraw.BUZZ_TILES
            : clock - b.born > b.ticks + MochiDraw.BUZZ_TILES;
    }

    /**
     * 3.6.3: each tick of Buzz Cut Mochi: the wheel's way recorded (the torn ground behind it), one's own body turned with the whirling
     * arm and kept still through the cinematic, the cutscene's third person on and off.
     */
    static void buzzTick(ClientLevel level) {
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        for (Map.Entry<Integer, Buzz> e : WHEELS.entrySet()) {
            Buzz b = e.getValue();
            Entity user = level.m_6815_(e.getKey());
            if (user == null) {
                continue;
            }
            if (b.caught < 0 && b.missed < 0) {
                Vec3 p = user.m_20182_();
                if (b.last != null) {
                    b.rolled += Math.hypot(p.f_82479_ - b.last.f_82479_, p.f_82481_ - b.last.f_82481_);
                }
                b.last = p;
                int n = b.count;
                double gap = n == 0 ? 99.0 : Math.hypot(p.f_82479_ - b.path[(n - 1) * 3], p.f_82481_ - b.path[(n - 1) * 3 + 2]);
                if (gap >= MochiDraw.BUZZ_TILE_GAP && n < b.passed.length && clock - b.born > 2) {
                    b.path[n * 3] = p.f_82479_;
                    b.path[n * 3 + 1] = p.f_82480_;
                    b.path[n * 3 + 2] = p.f_82481_;
                    b.passed[n] = clock;
                    b.count = n + 1;
                }
            }
            if (b.caught >= 0 && clock - b.caught < MochiDraw.BUZZ_END && user instanceof LivingEntity body) {
                // 3.6.9 (the owner: "the body of the player is not meant to move at all, its only the right arm"): the body held still
                // facing where it caught, only the arm (the mace) swinging round; 3.6.7: the look stays the player's own
                // the owner ("Your body should be more like adaptive to the movement"): twisting after the mace as it goes round
                float turned = MochiDraw.buzzBodyYaw(clock - b.caught, b.yaw0, b.turns());
                body.f_20884_ = turned;
                body.f_20883_ = turned;
                if (user == self) {
                    // held where it caught
                    self.m_20334_(0.0, Math.min(0.0, self.m_20184_().f_82480_), 0.0);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ 3.6.7: Buzz Cut's camera

    /**
     * 3.6.7 (the owner: "Buzz Cut Mochi is no longer a cutscene, you can look around, but the camera adapts to the height of the vertical
     * lift of the move, the hit player(s) dont get any special camera"): one's own third-person camera (never the first person, never the
     * ones caught) stays where the player looks, pulled back and up as the arm lifts the ball high so the lift stays in view
     * (client/dragon/DragonCamera.position asks); null otherwise.
     */
    private static final double[] CAM_ARM = new double[8];

    public static Vec3 camera(Entity entity, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (WHEELS.isEmpty() || entity != minecraft.f_91074_ || minecraft.f_91066_.m_92176_() != net.minecraft.client.CameraType.THIRD_PERSON_BACK) {
            return null;
        }
        Buzz b = WHEELS.get(entity.m_19879_());
        if (b == null || b.caught < 0 || b.feet == null) {
            return null;
        }
        double t = clock - b.caught + partial;
        if (t > MochiDraw.BUZZ_END) {
            return null;
        }
        // how high the giant ball is over the feet past a body's height (the arm shot up to 16 overhead lifts the camera most)
        double[] arm = MochiDraw.buzzArm(t, 0, 0, 0, b.yaw0, CAM_ARM, b.turns());
        double lift = Math.max(0.0, arm[1] + arm[4] * arm[6] - 2.5);
        if (lift < 0.05) {
            return null;
        }
        Vec3 eye = entity.m_20299_(partial);
        Vec3 look = entity.m_20252_(partial);
        double back = 4.0 + lift * 0.45;
        return eye.m_82546_(look.m_82490_(back)).m_82520_(0.0, lift * 0.6, 0.0);
    }

    /** 3.6.3: a Buzz Cut Mochi message (its phases: server/MochiMoves.BUZZ_*). */
    static void buzz(S2CUoFx m, Vec3 at, int phase) {
        Buzz b = WHEELS.get(m.user());
        switch (phase) {
            case MochiMoves.BUZZ_ROLLING -> {
                Buzz rolling = new Buzz(clock, m.ticks(), m.id());
                rolling.scorch = m.by() > 0.5F;
                put(WHEELS, m.user(), rolling);
                // the wheel's rumble only while it rolls (faded out the moment it catches or stops: never outlasting the roll)
                net.minecraft.client.multiplayer.ClientLevel level = Minecraft.m_91087_().f_91073_;
                Entity roller = level == null ? null : level.m_6815_(m.user());
                com.hexhaki.piece.client.LoopSound.play(com.hexhaki.piece.mochi.MochiSounds.ROLL, roller, 1.0F, 1.2F, true, false, 0.6,
                    () -> rolling.caught < 0 && rolling.missed < 0 && clock - rolling.born < rolling.ticks + 2 && WHEELS.get(m.user()) == rolling);
                if (self(m.user())) {
                    carry = new Carry(m.ticks());
                }
            }
            case MochiMoves.BUZZ_MISSED -> {
                if (b != null) {
                    b.missed = clock;
                }
                if (self(m.user())) {
                    stopCarry();
                }
            }
            case MochiMoves.BUZZ_CAUGHT -> {
                if (b != null) {
                    b.caught = clock;
                    b.feet = at;
                    b.scorch |= m.size() > 0.5F;
                    b.yaw0 = m.by();
                    b.victims.add(m.id());
                }
                if (self(m.user())) {
                    stopCarry();
                }
            }
            case MochiMoves.BUZZ_STUCK -> {
                if (b != null) {
                    b.victims.add(m.id());
                }
            }
            case MochiMoves.BUZZ_BLOW, MochiMoves.BUZZ_GROUND -> {
                // 3.6.7 (the owner: "I want 0 impact frames in this fruit, IMPACT FRAMES ARE ONLY FOR CLASHES"): none
                add(MARKS, new BuzzMark(at, clock, m.id(), phase == MochiMoves.BUZZ_GROUND, b != null && b.scorch || m.by() > 0.5F));
            }
            default -> {
            }
        }
    }

    /** 3.6.3: a Lotus Mochi Combo message (its phases: server/MochiMoves.LOTUS). */
    static void lotus(S2CUoFx m, Vec3 at, Vec3 a, int phase, boolean coat) {
        switch (phase) {
            case MochiMoves.LOTUS_PUNCH -> {
                Vec3 way = flat(a);
                put(COMBOS, m.user(), new Combo(m.id(), clock, coat, m.user() * 31 + (int) clock, at, way.f_82479_, way.f_82481_));
            }
            case MochiMoves.LOTUS_GROUND -> add(GROUNDS, new LotusGround(at, clock, m.id()));
            default -> {
            }
        }
    }

    static Vec3 unit(Vec3 v) {
        double l = v.m_82553_();
        return l < 1.0E-6 ? new Vec3(0, 0, 1) : v.m_82490_(1.0 / l);
    }

    static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.f_82479_, 0, v.f_82481_);
        return f.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : f.m_82541_();
    }

    static boolean self(int id) {
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self != null && self.m_19879_() == id;
    }

    // ------------------------------------------------------------------------------------------------------ one's own wheel

    /** Zan Giri Mochi: one's own body rolled to a place over so many ticks (the server snags whoever it meets on the way). */
    /** 3.6.3: one's own Buzz Cut wheel rolling (its own client moves it, where one looks: the reference's winding path). */
    static final class Carry {
        final int ticks;
        int age;

        Carry(int ticks) {
            this.ticks = Math.max(1, ticks);
        }
    }

    static Carry carry;

    static void stopCarry() {
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (carry != null && self != null) {
            Vec3 v = self.m_20184_();
            self.m_20334_(0.0, Math.min(0.0, v.f_82480_), 0.0);
        }
        carry = null;
    }

    static void roll(net.minecraft.client.player.LocalPlayer self) {
        Carry c = carry;
        if (self == null || !self.m_6084_() || self.m_20159_()) {
            carry = null;
            return;
        }
        // speeding up to its top speed, rolling where one looks, its own fall kept, never thrown up
        double speed = MochiDraw.BUZZ_SPEED * Math.min(1.0, (c.age + 2) / 12.0);
        Vec3 way = flat(self.m_20154_());
        self.m_20334_(way.f_82479_ * speed, Math.min(0.0, self.m_20184_().f_82480_), way.f_82481_ * speed);
        self.f_19789_ = 0.0F;
        if (++c.age >= c.ticks) {
            stopCarry();
        }
    }

    /** 3.6.7: one's own Buzz Cut swing going on (its user stands where it caught; the look stays free). */
    static boolean swinging() {
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        Buzz b = self == null || WHEELS.isEmpty() ? null : WHEELS.get(self.m_19879_());
        return b != null && b.caught >= 0 && clock - b.caught < MochiDraw.BUZZ_END;
    }

    @SubscribeEvent
    public static void steady(net.minecraftforge.client.event.MovementInputUpdateEvent event) {
        if (carry == null && !swinging() || event.getEntity() != Minecraft.m_91087_().f_91074_) {
            return;
        }
        net.minecraft.client.player.Input input = event.getInput();
        input.f_108566_ = 0.0F;
        input.f_108567_ = 0.0F;
        input.f_108572_ = false;
        input.f_108573_ = false;
    }

    /** The one rolling as a wheel is the wheel: their body is not drawn while it rolls. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void asWheel(RenderPlayerEvent.Pre event) {
        Buzz b = WHEELS.isEmpty() ? null : WHEELS.get(event.getEntity().m_19879_());
        if (b != null && b.rolling(clock)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void noHands(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ == null) {
            return;
        }
        int id = minecraft.f_91074_.m_19879_();
        Buzz b = WHEELS.isEmpty() ? null : WHEELS.get(id);
        if (b != null && b.rolling(clock)) {
            event.setCanceled(true);
            return;
        }
        // 4.8.2: Grilled Mochi's (and Grilled Lance's) forearm of mochi is one's hand in first person while it is held
        Lasso whirled = LASSOS.isEmpty() ? null : LASSOS.get(id);
        if (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND && (SWELLS.containsKey(id) || LANCES_HELD.containsKey(id)
            || whirled != null && whirled.thrown < 0)) {
            event.setCanceled(true);
            return;
        }
        // 3.6.3: one's own arm turned into mochi is not drawn as a hand too (the main hand the right arm, the off hand the left)
        int arms = mochiArms(id);
        if (arms != 0 && (arms & (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND ? RIGHT : LEFT)) != 0) {
            event.setCanceled(true);
        }
    }

    /** 3.6.3: a body's right and left arm, its right leg (mochiArms). */
    static final int RIGHT = 1;
    static final int LEFT = 2;
    static final int RIGHT_LEG = 4;
    /** 3.6.3: Yanagi Mochi's leg is mochi from the clip's lift (tick 3) until it comes back (3 ticks before its end). */
    static final double LEG_FROM = 3.0;
    static final double LEG_BACK = 3.0;

    /**
     * 3.6.3 (the owner: "The mochi M1s should turn the user's arms into the mochi not create another arm above it", "X Should also turn
     * the arms into mochi not create a layer above it"): which of {@code user}'s arms are mochi now ({@link #RIGHT}, {@link #LEFT}): a
     * punch's arm while it is out, both of Kaku Mochi's.
     */
    static int mochiArms(int user) {
        Buzz b = WHEELS.isEmpty() ? null : WHEELS.get(user);
        if (b != null && b.caught >= 0 && clock - b.caught < MochiDraw.BUZZ_END) {
            return RIGHT; // the right arm is mochi: raised up out of the shoulder into the mace (MochiDraw.buzzUpperArm, buzzMace)
        }
        // 4.8.2: Elastic Lasso: the right arm is the lasso from the press until it is back in the hand; Lotus Mochi Combo: its arm
        Lasso lasso = LASSOS.isEmpty() ? null : LASSOS.get(user);
        int arms = lasso != null && lassoArm(lasso) ? RIGHT : 0;
        // the owner: Grilled Mochi (Z) and Grilled Lance (awakened Z) turn the arm itself into the mochi while held
        if (SWELLS.containsKey(user) || LANCES_HELD.containsKey(user)) {
            arms |= RIGHT;
        }
        Combo combo = COMBOS.isEmpty() ? null : COMBOS.get(user);
        if (combo != null && clock - combo.born() <= com.hexhaki.piece.mochi.LotusArm.LIFE) {
            arms |= RIGHT;
        }
        if (PUNCHES.isEmpty()) {
            return arms;
        }
        for (Punch p : PUNCHES) {
            if (p.user == user && clock - p.born <= MochiDraw.PUNCH_LIFE) {
                arms |= p.which == 0 ? RIGHT : LEFT;
            }
        }
        return arms;
    }

    /**
     * Whether the lasso is the right arm now (the real one hidden). The owner (after 4.8.2: "after using the lasso, your arm disappears. It
     * eventually returns, it just takes a while"): a miss never arrives, so the arm stayed gone the longest hold's whole time (8 s); now
     * it is the lasso while whirled, while its band shoots out and springs back (a miss), or pulls whom it caught in and goes back into
     * the hand, never longer than the longest pull.
     */
    static boolean lassoArm(Lasso l) {
        if (clock - l.born >= com.hexhaki.piece.mochi.MochiV2.LASSO_MOST + 40) {
            return false;
        }
        if (l.thrown < 0) {
            return true;
        }
        double since = clock - l.thrown;
        double back = com.hexhaki.piece.mochi.MochiV2.LASSO_BACK;
        if (l.body < 0) {
            return since <= l.shoot * 2.0 + back;
        }
        if (l.arrived >= 0) {
            return clock - l.arrived <= back;
        }
        return since <= l.shoot + com.hexhaki.piece.mochi.MochiV2.LASSO_HOLD + com.hexhaki.piece.mochi.MochiV2.LASSO_PULL + 20.0 + back;
    }

    /**
     * 3.7.5 (the owner: "During every buzz cut mochi the head is not meant to spin or rotate when looking around"): through the whole move
     * (both versions) the head is drawn still, facing where the body faces (the body held at the catch: buzzTick), level, whatever the
     * user looks at; the look itself (the camera) is untouched: only this frame's drawing, put back as soon as the body is drawn.
     */
    private static float[] headWas;
    private static LivingEntity headOf;

    // LOWEST: after every other handler (one that cancels the drawing would leave no Post to put the head back: a cancelled event does
    // not reach this one)
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void stillHead(RenderPlayerEvent.Pre event) {
        Buzz b = WHEELS.get(event.getEntity().m_19879_());
        if (b == null || b.caught < 0 || clock - b.caught >= MochiDraw.BUZZ_END) {
            return;
        }
        LivingEntity body = event.getEntity();
        headWas = new float[] {body.f_20885_, body.f_20886_, body.m_146909_(), body.f_19860_};
        headOf = body;
        float turned = MochiDraw.buzzBodyYaw(clock - b.caught + event.getPartialTick(), b.yaw0, b.turns());
        body.f_20885_ = turned;
        body.f_20886_ = turned;
        body.m_146926_(0.0F);
        body.f_19860_ = 0.0F;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void headBack(RenderPlayerEvent.Post event) {
        if (headOf != null && headOf == event.getEntity() && headWas != null) {
            headOf.f_20885_ = headWas[0];
            headOf.f_20886_ = headWas[1];
            headOf.m_146926_(headWas[2]);
            headOf.f_19860_ = headWas[3];
        }
        headOf = null;
        headWas = null;
    }

    /** 3.6.3: the parts hidden for this frame's body (restored as it is drawn), or null. */
    private static net.minecraft.client.model.geom.ModelPart[] hidden;

    /** 3.6.3: an arm turned into mochi: the body's own arm (and its sleeve) not drawn while it is. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void hideArms(RenderPlayerEvent.Pre event) {
        int arms = mochiArms(event.getEntity().m_19879_());
        if (arms == 0 || event.isCanceled() || !(event.getRenderer().m_7200_() instanceof net.minecraft.client.model.PlayerModel<?> model)) {
            return;
        }
        hidden = new net.minecraft.client.model.geom.ModelPart[] {(arms & RIGHT) != 0 ? model.f_102811_ : null,
            (arms & RIGHT) != 0 ? model.f_103375_ : null, (arms & LEFT) != 0 ? model.f_102812_ : null, (arms & LEFT) != 0 ? model.f_103374_ : null,
            (arms & RIGHT_LEG) != 0 ? model.f_102813_ : null, (arms & RIGHT_LEG) != 0 ? model.f_103377_ : null};
        for (int k = 0; k < hidden.length; k++) {
            if (hidden[k] != null && hidden[k].f_104207_) {
                hidden[k].f_104207_ = false;
            } else {
                hidden[k] = null;
            }
        }
    }

    @SubscribeEvent
    public static void showArms(RenderPlayerEvent.Post event) {
        if (hidden != null) {
            for (net.minecraft.client.model.geom.ModelPart part : hidden) {
                if (part != null) {
                    part.f_104207_ = true;
                }
            }
            hidden = null;
        }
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
            ClientKits.KITS.put(Fruit.MOCHI, new MochiClient()); // the original has no client kit for it
        }
        if (empty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.m_91104_()) {
            return;
        }
        if (carry != null) {
            roll(minecraft.f_91074_);
        }
        PUNCHES.removeIf(p -> clock - p.born > MochiDraw.PUNCH_LIFE + 1);
        SPLATS.removeIf(s -> clock - s.born > MochiDraw.SPLAT_LIFE + 1);
        BOOMS.removeIf(b -> clock - b.born > MochiDraw.BOOM_LIFE + 1);
        SWELLS.entrySet().removeIf(e -> clock > e.getValue().until || level.m_6815_(e.getKey()) == null);
        FISTS.values().removeIf(f -> clock - f.born > f.flight + 1);
        WHEELS.entrySet().removeIf(e -> buzzDone(e.getValue()) || level.m_6815_(e.getKey()) == null);
        MARKS.removeIf(k -> clock - k.born > (k.ground ? MochiDraw.BUZZ_CRATER_LIFE : 12.0) + 1);
        DUSTS.removeIf(d -> clock - d.born > MochiDraw.BUZZ_CRATER_LIFE + 1);
        buzzTick(level);
        STUCKS.values().removeIf(s -> clock - s.born > s.ticks + 1);
        MUDDLES.removeIf(u -> clock - u.born > MochiDraw.MUDDLE_LIE + 1);
        LOTUSES.removeIf(l -> clock - l.born > MochiDraw.LOTUS_LIFE + 1);
        CLAWS.removeIf(c -> clock - c.born() > MochiDraw.CLAW_LIFE + 1);
        COMBOS.entrySet().removeIf(e -> clock - e.getValue().born() > com.hexhaki.piece.mochi.LotusArm.LIFE + 1);
        SLAMS.removeIf(l -> clock - l.born > MochiDraw.LOTUS_SLAM_LIFE + 1);
        RISES.removeIf(r -> clock - r.born > MochiDraw.LOTUS_GROUND - MochiDraw.LOTUS_LAUNCH + 2);
        GROUNDS.removeIf(g -> clock - g.born > MochiDraw.LOTUS_GROUND_LIFE + 1);
        CHESTNUTS.entrySet().removeIf(e -> e.getValue().ended >= 0 && clock - e.getValue().ended > MochiDraw.CHESTNUT_FALL + 2
            || clock > e.getValue().until + MochiDraw.CHESTNUT_FALL + 6 || level.m_6815_(e.getKey()) == null);
        SPIKES.removeIf(s -> clock - s.born > MochiDraw.SPIKE_LIFE + 1);
        AREAS.entrySet().removeIf(e -> e.getValue().ended >= 0 && clock - e.getValue().ended > MochiDraw.ANEMONE_LINGER + 1
            || clock > e.getValue().until + MochiDraw.ANEMONE_LINGER + 4);
        STRIKES.removeIf(s -> clock - s.born > MochiDraw.ANEMONE_PUNCH + 1);
        BURSTS.removeIf(b -> clock - b.born > com.hexhaki.piece.mochi.MochiV2.AWAKEN_LIFE + 1);
        SWINGS.removeIf(w -> clock - w.born > com.hexhaki.piece.mochi.MochiV2.TRIDENT_LIFE + 1);
        STRUCK.removeIf(w -> clock - w.born > com.hexhaki.piece.mochi.MochiV2.TRIDENT_LIFE + 1);
        POWERS.entrySet().removeIf(e -> e.getValue().gone >= 0 && clock - e.getValue().gone > com.hexhaki.piece.mochi.MochiV2.POWER_GONE + 1
            || clock - e.getValue().born > com.hexhaki.piece.mochi.MochiV2.POWER_TICKS + 2 * MochiMoves.AWAKE_RESEND || level.m_6815_(e.getKey()) == null);
        POWER_HITS.removeIf(h -> clock - h.born > com.hexhaki.piece.mochi.MochiV2.POWER_LIFE + 1);
        LANCES_HELD.entrySet().removeIf(e -> clock > e.getValue().until || level.m_6815_(e.getKey()) == null);
        MOGURA.values().removeIf(c -> clock - c[1] > com.hexhaki.piece.mochi.MochiV2.TRIDENT_SWING + com.hexhaki.piece.mochi.MochiV2.MOGURA_LINGER
            + com.hexhaki.piece.mochi.MochiV2.MOGURA_GONE + 1);
        LANCES.values().removeIf(f -> clock - f.born > f.flight + 1);
        LANCE_HITS.removeIf(h -> clock - h.born > com.hexhaki.piece.mochi.MochiV2.LANCE_LIFE + 1);
        LASSOS.entrySet().removeIf(e -> clock - e.getValue().born > com.hexhaki.piece.mochi.MochiV2.LASSO_LIFE + com.hexhaki.piece.mochi.MochiV2.LASSO_MOST + 40
            || e.getValue().arrived >= 0 && clock - e.getValue().arrived > com.hexhaki.piece.mochi.MochiV2.LASSO_BACK + 1
            || e.getValue().thrown >= 0 && !lassoArm(e.getValue()) && clock - e.getValue().thrown > e.getValue().shoot * 2.0 + 8.0
            || level.m_6815_(e.getKey()) == null);
        PINK_BURSTS.removeIf(b -> clock - b.born > com.hexhaki.piece.mochi.MochiV2.BURST_LIFE + 1);
        OBLIVIONS.removeIf(o -> clock - o.born > com.hexhaki.piece.mochi.MochiV2.OBL_LIFE + 1);
        STORMS.entrySet().removeIf(e -> clock - e.getValue().born > com.hexhaki.piece.mochi.MochiV2.STORM_LIFE + 1 || level.m_6815_(e.getKey()) == null);
    }

    static boolean empty() {
        return PUNCHES.isEmpty() && SPLATS.isEmpty() && BOOMS.isEmpty() && SWELLS.isEmpty() && FISTS.isEmpty() && WHEELS.isEmpty()
            && STUCKS.isEmpty() && MUDDLES.isEmpty() && LOTUSES.isEmpty() && COMBOS.isEmpty() && CLAWS.isEmpty() && SLAMS.isEmpty() && RISES.isEmpty()
            && GROUNDS.isEmpty() && CHESTNUTS.isEmpty()
            && SPIKES.isEmpty() && AREAS.isEmpty() && STRIKES.isEmpty() && MARKS.isEmpty() && DUSTS.isEmpty() && carry == null && BURSTS.isEmpty()
            && SWINGS.isEmpty() && STRUCK.isEmpty() && POWERS.isEmpty() && POWER_HITS.isEmpty() && LANCES_HELD.isEmpty() && LANCES.isEmpty()
            && LANCE_HITS.isEmpty() && LASSOS.isEmpty() && PINK_BURSTS.isEmpty() && OBLIVIONS.isEmpty() && STORMS.isEmpty() && MOGURA.isEmpty();
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    static final Writer SINK = new Writer();

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || empty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            SINK.buffer = buffers.m_6299_(type);
            draw(minecraft, level, cam, partial);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a Mochi fruit move could not be drawn", failure);
            clear();
        }
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    static boolean far(Vec3 at, Vec3 cam) {
        return at.m_82557_(cam) > FAR * FAR;
    }

    static boolean ownView(Minecraft minecraft, Entity user) {
        return user == minecraft.f_91074_ && minecraft.f_91066_.m_92176_() == net.minecraft.client.CameraType.FIRST_PERSON;
    }

    /** {@code degrees} brought within -180 to 180. */
    static float wrap(float degrees) {
        float d = degrees % 360.0F;
        return d >= 180.0F ? d - 360.0F : d < -180.0F ? d + 360.0F : d;
    }

    /** A body's turn (radians), its way (-sin, cos). */
    static double yaw(Entity user, float partial) {
        if (user instanceof LivingEntity body) {
            return Math.toRadians(body.f_20884_ + wrap(body.f_20883_ - body.f_20884_) * partial);
        }
        Vec3 look = flat(user.m_20252_(partial));
        return Math.atan2(-look.f_82479_, look.f_82481_);
    }

    /**
     * Where a mochi arm leaves {@code user} this frame: the right shoulder ({@code which} 0) or the left (1); in one's own first person
     * a little below and in front of the view on that side (the arm would fill the view from the shoulder).
     */
    static Vec3 shoulder(Minecraft minecraft, Entity user, int which, float partial) {
        double side = which == 0 ? 1.0 : -1.0;
        if (ownView(minecraft, user)) {
            Vec3 look = user.m_20252_(partial);
            Vec3 f = flat(look);
            Vec3 right = new Vec3(-f.f_82481_, 0, f.f_82479_);
            return user.m_20299_(partial).m_82549_(look.m_82490_(0.45)).m_82549_(right.m_82490_(0.4 * side)).m_82520_(0.0, -0.45, 0.0);
        }
        double y = yaw(user, partial);
        Vec3 right = new Vec3(-Math.cos(y), 0, -Math.sin(y));
        return user.m_20318_(partial).m_82520_(0.0, user.m_20206_() * 0.76, 0.0).m_82549_(right.m_82490_(0.36 * side));
    }

    /**
     * 3.5.5: where one's own held mochi sits in first person ({@code ahead} blocks along the look, low and to the right): Mochi Tsuki's
     * coils and drill and Yaki Mochi's swollen forearm, right at the eye, would fill the whole view.
     */
    static Vec3 ownHand(Entity user, double ahead, float partial) {
        Vec3 look = user.m_20252_(partial);
        Vec3 f = flat(look);
        Vec3 right = new Vec3(-f.f_82481_, 0, f.f_82479_);
        return user.m_20299_(partial).m_82549_(look.m_82490_(ahead)).m_82549_(right.m_82490_(0.55)).m_82520_(0.0, -0.6, 0.0);
    }

    static final double OWN_SWELL = 1.4;

    /** 4.8.2: one's own right arm's start in first person: below the view's lower right corner (its end never seen). */
    static Vec3 ownCorner(Entity user, float partial) {
        Vec3 look = user.m_20252_(partial);
        Vec3 f = flat(look);
        Vec3 right = new Vec3(-f.f_82481_, 0, f.f_82479_);
        return user.m_20299_(partial).m_82549_(look.m_82490_(0.45)).m_82549_(right.m_82490_(0.52)).m_82520_(0.0, -0.52, 0.0);
    }

    /** Where both shoulders' middle is (Kaku Mochi's arms rise from it). */
    static Vec3 chest(Entity user, float partial) {
        return user.m_20318_(partial).m_82520_(0.0, user.m_20206_() * 0.76, 0.0);
    }

    private static final double[] STRIKE = new double[MOST * 5];

    /** 3.6.4: a Lotus donut's place and way (the render thread only). */
    private static final double[] DONUT_AT = new double[6];
    /** 3.6.4: the bodies the Lotus combo has in the air turned like rag dolls this frame (their pose pushed: popped after they are drawn). */
    private static final java.util.Set<LivingEntity> TUMBLING = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

    /**
     * 3.6.4 (the owner: "pushed in ragdoll from side to side depending where he was punched from"): the one the Lotus combo has in the
     * air tumbles about its middle: thrown over backward as it is launched, then sent spinning over the way each blow drives it.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void lotusTumble(net.minecraftforge.client.event.RenderLivingEvent.Pre<?, ?> event) {
        if (!COMBOS.isEmpty()) {
            comboTumble(event);
        }
        if (RISES.isEmpty()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        LotusRise rise = null;
        for (LotusRise r : RISES) {
            if (r.body == entity.m_19879_()) {
                rise = r;
            }
        }
        if (rise == null || TUMBLING.contains(entity)) {
            return;
        }
        double age = clock + event.getPartialTick() - rise.born + MochiDraw.LOTUS_LAUNCH;
        if (age <= MochiDraw.LOTUS_LAUNCH || age >= MochiDraw.LOTUS_GROUND) {
            return;
        }
        float pivot = entity.m_20206_() * 0.5F;
        PoseStack stack = event.getPoseStack();
        stack.m_85836_();
        stack.m_252880_(0.0F, pivot, 0.0F);
        // the turns in world axes, the latest outermost: each blow's spin over the way it drives the body (about up x the drive), the
        // launch's throw over backward (about the across axis) first
        int[] air = MochiDraw.LOTUS_AIR;
        for (int i = air.length - 1; i >= 0; i--) {
            if (age <= air[i]) {
                continue;
            }
            MochiDraw.lotusDonut(i, rise.wx, rise.wz, DONUT_AT);
            double ax = DONUT_AT[5];
            double az = -DONUT_AT[3];
            double al = Math.hypot(ax, az);
            if (al > 1.0E-4) {
                double spin = 3.4 * ease((age - air[i]) / (MochiDraw.LOTUS_CARRY + 2.0));
                stack.m_252781_(new org.joml.Quaternionf().rotateAxis((float) spin, (float) (ax / al), 0.0F, (float) (az / al)));
            }
        }
        double up = ease((age - MochiDraw.LOTUS_LAUNCH) / MochiDraw.LOTUS_RISE);
        stack.m_252781_(new org.joml.Quaternionf().rotateAxis((float) (-1.3 * up), (float) -rise.wz, 0.0F, (float) rise.wx));
        stack.m_252880_(0.0F, -pivot, 0.0F);
        TUMBLING.add(entity);
    }

    /** 4.8.2: the one Lotus Mochi Combo has caught tumbles like a rag doll with each blow (mochi/LotusArm.tumble). */
    static void comboTumble(net.minecraftforge.client.event.RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (TUMBLING.contains(entity)) {
            return;
        }
        for (Combo c : COMBOS.values()) {
            if (c.body() != entity.m_19879_()) {
                continue;
            }
            double t = clock + event.getPartialTick() - c.born();
            int n = com.hexhaki.piece.mochi.LotusArm.tumble(t, c.fx(), c.fz(), TURNS);
            if (n == 0) {
                return;
            }
            float pivot = entity.m_20206_() * 0.5F;
            PoseStack stack = event.getPoseStack();
            stack.m_85836_();
            stack.m_252880_(0.0F, pivot, 0.0F);
            // the latest turn outermost
            for (int i = n - 1; i >= 0; i--) {
                stack.m_252781_(new org.joml.Quaternionf().rotateAxis((float) TURNS[i * 3 + 2], (float) TURNS[i * 3], 0.0F, (float) TURNS[i * 3 + 1]));
            }
            stack.m_252880_(0.0F, -pivot, 0.0F);
            TUMBLING.add(entity);
            return;
        }
    }

    private static final double[] TURNS = new double[12];

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void lotusTumbled(net.minecraftforge.client.event.RenderLivingEvent.Post<?, ?> event) {
        if (!TUMBLING.isEmpty() && TUMBLING.remove(event.getEntity())) {
            event.getPoseStack().m_85849_();
        }
    }

    static double ease(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return 1.0 - (1.0 - t) * (1.0 - t);
    }

    /** 3.6.4: a swing's trail's points (the render thread only). */
    private static final double[] TRAIL_IN = new double[3 * 32];
    private static final double[] TRAIL_OUT = new double[3 * 32];
    private static final double[] TRAIL_P = new double[3];
    private static final double[] TRAIL_W = new double[3];

    /**
     * 3.6.4: the Awakening's pieces: its burst as it comes on; each trident swing's trail (Mogura's shaft swept through, from the
     * very clip the user plays: client/npc/StylePoser and MochiV2.mogura, as client/mochi/MochiClient holds Mogura on the arm), the
     * spin's ink on the ground, the blows' marks.
     */
    static void drawAwake(Minecraft minecraft, ClientLevel level, Vec3 cam, float partial, double now, double cx, double cy, double cz) {
        for (AwakeBurst b : BURSTS) {
            if (!far(b.at, cam)) {
                com.hexhaki.piece.mochi.MochiV2.awaken(SINK, b.at.f_82479_ - cx, b.at.f_82480_ - cy, b.at.f_82481_ - cz, now - b.born, b.seed);
            }
        }
        for (Swing w : SWINGS) {
            Entity user = level.m_6815_(w.user);
            double age = now - w.born;
            if (w.k == 2) {
                com.hexhaki.piece.mochi.MochiV2.tridentSpin(SINK, w.feet.f_82479_ - cx, w.feet.f_82480_ + 0.02 - cy, w.feet.f_82481_ - cz,
                    user == null ? 0.0 : Math.toRadians(user.m_146908_() + 90.0), age, w.seed);
            }
            if (user == null || far(user.m_20182_(), cam) || ownView(minecraft, user)) {
                continue;
            }
            Vec3 feet = user.m_20318_(partial);
            com.hexhaki.piece.style.StyleShow.Place place = new com.hexhaki.piece.style.StyleShow.Place(feet.f_82479_ - cx, feet.f_82480_ - cy,
                feet.f_82481_ - cz, yaw(user, partial));
            double[] sweep = com.hexhaki.piece.mochi.MochiV2.TRIDENT_SWEEP[w.k];
            String clip = "mochi_trident_" + (w.k + 1);
            int n = 0;
            for (double u = sweep[0]; u <= Math.min(age, sweep[1]) + 1.0E-6 && n < 32; u += 0.4) {
                float[][] pose = com.hexhaki.piece.client.npc.StylePoser.sample(clip, (float) u);
                if (pose == null) {
                    break;
                }
                com.hexhaki.piece.mochi.MochiV2.mogura(pose, com.hexhaki.piece.mochi.MochiV2.CROSS * 0.3, 0, TRAIL_P);
                place.put(TRAIL_P, TRAIL_W);
                System.arraycopy(TRAIL_W, 0, TRAIL_IN, n * 3, 3);
                com.hexhaki.piece.mochi.MochiV2.mogura(pose, com.hexhaki.piece.mochi.MochiV2.TIP, 0, TRAIL_P);
                place.put(TRAIL_P, TRAIL_W);
                System.arraycopy(TRAIL_W, 0, TRAIL_OUT, n * 3, 3);
                n++;
            }
            double fade = 1.0 - Math.max(0.0, Math.min(1.0, (age - sweep[1]) / (com.hexhaki.piece.mochi.MochiV2.TRIDENT_LIFE - sweep[1])));
            com.hexhaki.piece.mochi.MochiV2.tridentTrail(SINK, TRAIL_IN, TRAIL_OUT, n, w.k == 2 || w.k == 3, fade);
        }
        for (Map.Entry<Integer, PowerOn> e : POWERS.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user == null || far(user.m_20182_(), cam)) {
                continue;
            }
            PowerOn p = e.getValue();
            double age = now - p.born;
            double gone = p.gone < 0 ? -1.0 : now - p.gone;
            Vec3 look = user.m_20252_(partial);
            for (int side = 0; side < 2; side++) {
                Vec3 at = powerPlace(minecraft, user, side, age, partial);
                // its fist out as a punch: the hole left empty while the bar is out
                double out = 0.0;
                for (PowerHit h : POWER_HITS) {
                    if (h.user == e.getKey() && h.side == side) {
                        out = Math.max(out, com.hexhaki.piece.mochi.MochiV2.powerOut(now - h.born));
                    }
                }
                com.hexhaki.piece.mochi.MochiV2.powerDonut(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, look.f_82479_, look.f_82480_,
                    look.f_82481_, age, gone, out, p.seed + side * 7);
            }
        }
        for (PowerHit h : POWER_HITS) {
            Entity user = level.m_6815_(h.user);
            PowerOn p = POWERS.get(h.user);
            if (user == null || p == null || far(h.at, cam)) {
                continue;
            }
            Vec3 from = powerPlace(minecraft, user, h.side, now - p.born, partial);
            com.hexhaki.piece.mochi.MochiV2.powerPunch(SINK, from.f_82479_ - cx, from.f_82480_ - cy, from.f_82481_ - cz, h.at.f_82479_ - cx,
                h.at.f_82480_ - cy, h.at.f_82481_ - cz, now - h.born, h.seed);
        }
        drawLance(minecraft, level, cam, partial, now, cx, cy, cz);
        drawMogura(minecraft, level, cam, partial, now, cx, cy, cz);
        drawLasso(minecraft, level, cam, partial, now, cx, cy, cz);
        for (Struck k : STRUCK) {
            if (!far(k.at, cam)) {
                com.hexhaki.piece.mochi.MochiV2.tridentMark(SINK, k.at.f_82479_ - cx, k.at.f_82480_ - cy, k.at.f_82481_ - cz, k.k, k.ground - cy,
                    now - k.born, k.seed);
            }
        }
    }

    /** 3.6.7: how much of Mogura is out in {@code user}'s hand (client/mochi/MochiClient draws it scaled so: 0 none). */
    static double moguraForm(int user, float partial) {
        long[] c = MOGURA.isEmpty() ? null : MOGURA.get(user);
        if (c == null) {
            return 0.0;
        }
        double now = clock + partial;
        return com.hexhaki.piece.mochi.MochiV2.moguraForm(now - c[0], now - c[1]);
    }

    private static final double[] MOGURA_BUTT = new double[3];
    private static final double[] MOGURA_TIP = new double[3];
    private static final double[] MOGURA_HAND = new double[3];

    /** 3.6.7: the mochi Mogura forms out of and goes back into, over its shaft as the swing's own clip holds it. */
    static void drawMogura(Minecraft minecraft, ClientLevel level, Vec3 cam, float partial, double now, double cx, double cy, double cz) {
        for (Map.Entry<Integer, long[]> e : MOGURA.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user == null || far(user.m_20182_(), cam) || ownView(minecraft, user)) {
                continue;
            }
            long[] c = e.getValue();
            double form = com.hexhaki.piece.mochi.MochiV2.moguraForm(now - c[0], now - c[1]);
            if (form < 0.02 || form > 0.98 && now - c[0] > com.hexhaki.piece.mochi.MochiV2.MOGURA_FORM + 1) {
                continue;
            }
            float[][] pose = com.hexhaki.piece.client.npc.StylePoser.sample("mochi_trident_" + (c[2] + 1), (float) Math.max(0.0, now - c[1]));
            if (pose == null) {
                continue;
            }
            Vec3 feet = user.m_20318_(partial);
            com.hexhaki.piece.style.StyleShow.Place place = new com.hexhaki.piece.style.StyleShow.Place(feet.f_82479_ - cx, feet.f_82480_ - cy,
                feet.f_82481_ - cz, yaw(user, partial));
            double f = Math.min(1.0, form);
            com.hexhaki.piece.mochi.MochiV2.mogura(pose, -com.hexhaki.piece.mochi.MochiV2.BACK * f, 0, TRAIL_P);
            place.put(TRAIL_P, MOGURA_BUTT);
            com.hexhaki.piece.mochi.MochiV2.mogura(pose, com.hexhaki.piece.mochi.MochiV2.TIP * f, 0, TRAIL_P);
            place.put(TRAIL_P, MOGURA_TIP);
            com.hexhaki.piece.mochi.MochiV2.mogura(pose, 0, 0, TRAIL_P);
            place.put(TRAIL_P, MOGURA_HAND);
            com.hexhaki.piece.mochi.MochiV2.moguraMochi(SINK, MOGURA_BUTT[0], MOGURA_BUTT[1], MOGURA_BUTT[2], MOGURA_TIP[0], MOGURA_TIP[1], MOGURA_TIP[2],
                MOGURA_HAND[0], MOGURA_HAND[1], MOGURA_HAND[2], form, now, e.getKey());
        }
    }

    /**
     * 3.6.6: Grilled Lance (MochiV2.lance*): the charge at the user's hand (in one's own first person low and to the right, as Grilled
     * Mochi's swell), the ball in flight, what it does where it strikes.
     */
    static void drawLance(Minecraft minecraft, ClientLevel level, Vec3 cam, float partial, double now, double cx, double cy, double cz) {
        for (Map.Entry<Integer, LanceHeld> e : LANCES_HELD.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user == null) {
                continue;
            }
            Vec3 look = user.m_20252_(partial);
            // the owner: "the awakened Z move also turns the fist into mochi like the normal Z move. It can create the same sphere and all,
            // but it needs to be the arm": the whole arm the mochi as Grilled Mochi's (the body's own hidden: mochiArms), the ball at its fist
            Vec3 root = shoulder(minecraft, user, 0, partial);
            double upper = MochiDraw.UPPER_ARM;
            double scale = 1.0;
            boolean own = ownView(minecraft, user);
            if (own) {
                // 4.8.2: one's own in the view's lower right corner, as Grilled Mochi's, pointed in at the crosshair
                root = ownCorner(user, partial);
                Vec3 d = user.m_20299_(partial).m_82549_(look.m_82490_(12.0)).m_82546_(root);
                look = d.m_82541_();
                upper = 0.0;
                scale = MochiDraw.OWN_FIST;
            }
            double age = now - e.getValue().born;
            double charge = Math.min(1.0, age / com.hexhaki.piece.mochi.MochiV2.LANCE_FULL);
            Vec3 hand = root.m_82549_(look.m_82490_(MochiDraw.swellReach(charge, age, scale, upper) - 0.2 * scale));
            if (!far(hand, cam)) {
                MochiDraw.swell(SINK, root.f_82479_ - cx, root.f_82480_ - cy, root.f_82481_ - cz, look.f_82479_, look.f_82480_, look.f_82481_, charge,
                    age, false, e.getKey(), user.m_20318_(partial).f_82480_ - cy, scale, upper);
                com.hexhaki.piece.mochi.MochiV2.lanceCharge(SINK, hand.f_82479_ - cx, hand.f_82480_ - cy, hand.f_82481_ - cz, look.f_82479_,
                    look.f_82480_, look.f_82481_, age, e.getKey(), com.hexhaki.piece.mochi.MochiV2.CHARGE_SCALE * scale);
            }
        }
        for (LanceFly f : LANCES.values()) {
            double age = now - f.born;
            Vec3 p = f.from.m_82549_(f.step.m_82490_(age));
            if (!far(p, cam)) {
                Vec3 u = unit(f.step);
                com.hexhaki.piece.mochi.MochiV2.lanceFly(SINK, p.f_82479_ - cx, p.f_82480_ - cy, p.f_82481_ - cz, u.f_82479_, u.f_82480_, u.f_82481_, age,
                    f.seed);
            }
        }
        for (LanceHit h : LANCE_HITS) {
            if (!far(h.at, cam)) {
                com.hexhaki.piece.mochi.MochiV2.lanceHit(SINK, h.at.f_82479_ - cx, h.at.f_82480_ - cy, h.at.f_82481_ - cz, h.ground - cy, now - h.born,
                    h.seed);
            }
        }
    }

    /**
     * 3.6.6: Elastic Lasso (MochiV2.lasso*): the whirl round the user, the throw's burst at the hand, the band from the hand to the one
     * it caught (where they are now: the server yanks them) or where it reached, the catch's burst, the arrivals' bursts.
     */
    static void drawLasso(Minecraft minecraft, ClientLevel level, Vec3 cam, float partial, double now, double cx, double cy, double cz) {
        for (Map.Entry<Integer, Lasso> e : LASSOS.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            Lasso l = e.getValue();
            if (user == null) {
                continue;
            }
            Vec3 feet = user.m_20318_(partial);
            if (far(feet, cam)) {
                continue;
            }
            Vec3 look = user.m_20252_(partial);
            boolean own = ownView(minecraft, user);
            // 4.8.2: whirled over the head while X is held (the raised hand swaying round with the loop), gone as it is thrown. The owner
            // ("in first person, like if you look around, like the arm moves. So basically, my right arm like shows from my left arm, and
            // you can rotate around"): in one's own view it turns with the look, never with the body (which lags behind the head, so the
            // arm drifted into the middle of the view and over to the left)
            Vec3 lookFlat = flat(look);
            double y0 = own ? Math.atan2(-lookFlat.f_82479_, lookFlat.f_82481_) : yaw(user, partial);
            double rx = -Math.cos(y0);
            double rz = -Math.sin(y0);
            double whirled = (l.thrown < 0 ? now : l.thrown) - l.born;
            double charge = (com.hexhaki.piece.mochi.MochiV2.lassoReach(whirled) - com.hexhaki.piece.mochi.MochiV2.LASSO_REACH)
                / (com.hexhaki.piece.mochi.MochiV2.LASSO_REACH_MOST - com.hexhaki.piece.mochi.MochiV2.LASSO_REACH);
            double off = l.thrown < 0 ? 1.0 : 1.0 - Math.min(1.0, (now - l.thrown) / 3.0);
            double spin = (now - l.born) * com.hexhaki.piece.mochi.MochiV2.LASSO_SPIN;
            Vec3 lead = new Vec3(rx * Math.cos(spin) + rz * Math.sin(spin), 0.0, rz * Math.cos(spin) - rx * Math.sin(spin));
            // the arm itself is the lasso: out of the right shoulder (in first person just off the view's right edge)
            Vec3 arm = own ? user.m_20299_(partial).m_82520_(rx * 0.42, -0.3, rz * 0.42).m_82549_(flat(look).m_82490_(0.1))
                : shoulder(minecraft, user, 0, partial);
            com.hexhaki.piece.mochi.MochiV2.lassoWhirl(SINK, feet.f_82479_ - cx, feet.f_82480_ - cy, feet.f_82481_ - cz, arm.f_82479_ - cx,
                arm.f_82480_ - cy, arm.f_82481_ - cz, now - l.born, charge, off, e.getKey(), rx, rz);
            if (l.thrown < 0) {
                continue;
            }
            // thrown: the arm whips out as the band, straight out of the shoulder
            Vec3 hand = own ? ownCorner(user, partial) : shoulder(minecraft, user, 0, partial);
            double age = now - l.thrown;
            // the throw's burst is quick (the reference's frames 21 to 23)
            com.hexhaki.piece.mochi.MochiV2.pinkBurst(SINK, hand.f_82479_ - cx + look.f_82479_ * 0.4, hand.f_82480_ - cy + look.f_82480_ * 0.4,
                hand.f_82481_ - cz + look.f_82481_ * 0.4, 1.4, age * 2.0, e.getKey() + 3);
            Entity body = l.body >= 0 ? level.m_6815_(l.body) : null;
            Vec3 end = body != null ? body.m_20318_(partial).m_82520_(0.0, body.m_20206_() * 0.5, 0.0) : l.aim;
            com.hexhaki.piece.mochi.MochiV2.lassoBand(SINK, hand.f_82479_ - cx, hand.f_82480_ - cy, hand.f_82481_ - cz, end.f_82479_ - cx,
                end.f_82480_ - cy, end.f_82481_ - cz, age, body != null, l.arrived >= 0 ? now - l.arrived : -1.0, e.getKey(), l.shoot);
            if (body != null && age >= l.shoot) {
                com.hexhaki.piece.mochi.MochiV2.pinkBurst(SINK, l.aim.f_82479_ - cx, l.aim.f_82480_ - cy, l.aim.f_82481_ - cz, 0.8,
                    age - l.shoot, e.getKey() + 5);
            }
        }
        for (Oblivion o : OBLIVIONS) {
            if (!far(o.there, cam) || !far(o.feet, cam)) {
                com.hexhaki.piece.mochi.MochiV2.oblivion(SINK, o.feet.f_82479_ - cx, o.feet.f_82480_ - cy, o.feet.f_82481_ - cz, o.there.f_82479_ - cx,
                    o.there.f_82480_ - cy, o.there.f_82481_ - cz, now - o.born, o.seed);
            }
        }
        for (Map.Entry<Integer, Storm> e : STORMS.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            Storm st = e.getValue();
            if (user == null) {
                continue;
            }
            Vec3 feet = user.m_20318_(partial);
            if (far(feet, cam)) {
                continue;
            }
            Vec3 f = flat(user.m_20252_(partial));
            double u = Math.max(0.0, Math.min(1.0, (now - st.aimed) / 4.0));
            Vec3 aim = st.was.m_82549_(st.aim.m_82546_(st.was).m_82490_(u));
            com.hexhaki.piece.mochi.MochiV2.storm(SINK, feet.f_82479_ - cx, feet.f_82480_ - cy, feet.f_82481_ - cz, f.f_82479_, f.f_82481_, aim.f_82479_ - cx,
                aim.f_82480_ - cy, aim.f_82481_ - cz, now - st.born, st.seed);
        }
        for (Burst b : PINK_BURSTS) {
            if (!far(b.at, cam)) {
                com.hexhaki.piece.mochi.MochiV2.pinkBurst(SINK, b.at.f_82479_ - cx, b.at.f_82480_ - cy, b.at.f_82481_ - cz, b.size, now - b.born, b.seed);
            }
        }
    }

    private static final double[] POWER_AT = new double[3];
    /** One's own Power Mochi donuts in first person: ahead, out to each side, down from the eye (half in view at its edges). */
    static final double FP_AHEAD = 2.0;
    static final double FP_OUT = 1.7;
    static final double FP_LOW = -0.55;

    /**
     * 3.6.6: where Power Mochi's donut {@code side} (0 the right) hangs: at the shoulder (MochiV2.powerAt) or, in one's own first person,
     * out at the edges of the view a little ahead and low (at the shoulder it would sit behind the eye).
     */
    static Vec3 powerPlace(Minecraft minecraft, Entity user, int side, double age, float partial) {
        if (ownView(minecraft, user)) {
            Vec3 look = user.m_20252_(partial);
            Vec3 f = flat(look);
            Vec3 right = new Vec3(-f.f_82481_, 0, f.f_82479_);
            return user.m_20299_(partial).m_82549_(look.m_82490_(FP_AHEAD)).m_82549_(right.m_82490_(side == 0 ? FP_OUT : -FP_OUT)).m_82520_(0.0,
                FP_LOW + 0.05 * Math.sin(age * 0.16 + side * 2.1), 0.0);
        }
        com.hexhaki.piece.mochi.MochiV2.powerAt(side, yaw(user, partial), age, POWER_AT);
        return user.m_20318_(partial).m_82520_(POWER_AT[0], POWER_AT[1], POWER_AT[2]);
    }

    /** The torn ground's points made camera-relative (the render thread only: no allocation a frame). */
    private static final double[] BUZZ_PATH = new double[3 * MochiDraw.BUZZ_PATH_MOST];
    private static final double[] BUZZ_AGES = new double[MochiDraw.BUZZ_PATH_MOST];
    private static final double[] BUZZ_ARM = new double[8];
    private static final double[] BUZZ_BEND = new double[4];

    /** 3.6.3: Buzz Cut Mochi: the wheel, the torn ground, the mace and the whirl, the blows and the crater (MochiDraw.buzz*). */
    static void drawBuzz(Minecraft minecraft, ClientLevel level, Vec3 cam, float partial, double now, double cx, double cy, double cz) {
        for (Map.Entry<Integer, Buzz> e : WHEELS.entrySet()) {
            Buzz b = e.getValue();
            Entity user = level.m_6815_(e.getKey());
            if (b.count > 0) {
                double[] path = BUZZ_PATH;
                double[] ages = BUZZ_AGES;
                for (int k = 0; k < b.count; k++) {
                    path[k * 3] = b.path[k * 3] - cx;
                    path[k * 3 + 1] = b.path[k * 3 + 1] - cy;
                    path[k * 3 + 2] = b.path[k * 3 + 2] - cz;
                    ages[k] = now - b.passed[k];
                }
                MochiDraw.buzzTiles(SINK, path, ages, b.count, b.seed);
            }
            if (user == null) {
                continue;
            }
            Vec3 feet = user.m_20318_(partial);
            if (far(feet, cam)) {
                continue;
            }
            double age = now - b.born;
            double r = MochiDraw.BUZZ_WHEEL;
            if (b.rolling(clock) && !(ownView(minecraft, user) && b.caught < 0 && b.missed < 0)) {
                // the wheel (not in one's own first person: it would close round the view), unrolling into the body once it stops
                double form = Math.min(1.0, age / 4.0);
                if (b.caught >= 0) {
                    form *= 1.0 - (now - b.caught) / 3.0;
                } else if (b.missed >= 0) {
                    form *= 1.0 - (now - b.missed) / 3.0;
                }
                Vec3 way = flat(user.m_20252_(partial));
                double speed = b.caught < 0 && b.missed < 0 ? Math.min(1.0, (age + 2) / 12.0) : 0.3;
                MochiDraw.buzzWheel(SINK, feet.f_82479_ - cx, feet.f_82480_ + r - cy, feet.f_82481_ - cz, way.f_82479_, way.f_82481_, b.rolled, speed,
                    Math.max(0.0, form), age, b.seed);
                if (b.scorch) {
                    com.hexhaki.piece.mochi.MochiV2.scorchWheel(SINK, feet.f_82479_ - cx, feet.f_82480_ + r - cy, feet.f_82481_ - cz, way.f_82479_,
                        way.f_82481_, b.rolled, speed, Math.max(0.0, form), age, b.seed);
                }
            }
            if (b.caught >= 0 && b.feet != null) {
                double t = now - b.caught;
                if (t > MochiDraw.BUZZ_END) {
                    continue;
                }
                // the owner ("if you fall down a block or you cast the move while you're like falling down, your arm is not gonna turn into
                // mochi"): drawn where the user is now (the server swings it from there too), never left where they caught
                Vec3 at = feet;
                double[] arm = MochiDraw.buzzArm(t, at.f_82479_, at.f_82480_, at.f_82481_, b.yaw0, BUZZ_ARM, b.turns());
                double[] bend = MochiDraw.buzzBend(t, b.yaw0, BUZZ_BEND, b.turns());
                MochiDraw.buzzUpperArm(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, MochiDraw.buzzBodyYaw(t, b.yaw0, b.turns()), b.yaw0,
                    arm[0] - cx, arm[1] - cy, arm[2] - cz, arm[3], arm[4], arm[5], MochiDraw.buzzSwell(t), t, b.turns());
                // 4.8.7: Scorching's head a lean spiked cone (MochiDraw.leanHead)
                MochiDraw.buzzMace(SINK, arm[0] - cx, arm[1] - cy, arm[2] - cz, arm[3], arm[4], arm[5], arm[6], MochiDraw.buzzSwell(t), bend[0],
                    bend[1], bend[2], bend[3], t, b.seed, b.scorch);
                if (b.scorch) {
                    com.hexhaki.piece.mochi.MochiV2.scorchBall(SINK, arm[0] + arm[3] * arm[6] - cx, arm[1] + arm[4] * arm[6] - cy,
                        arm[2] + arm[5] * arm[6] - cz, MochiDraw.buzzBall(t) * MochiDraw.LEAN_GIRTH, t, b.seed);
                    com.hexhaki.piece.mochi.MochiV2.scorchColumn(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, 6.5,
                        com.hexhaki.piece.mochi.MochiV2.scorchColumnAlpha(t), t, b.seed + 13);
                }
                if (t >= MochiDraw.BUZZ_HIT && t < MochiDraw.BUZZ_WHIRL + 4) {
                    double a = Math.min(1.0, (t - MochiDraw.BUZZ_HIT) / 6.0) * (1.0 - Math.max(0.0, (t - MochiDraw.BUZZ_WHIRL) / 4.0));
                    // Scorching: the white swirl faint under its ring of fire (the reference's disc is fire and dark bands)
                    MochiDraw.buzzVortex(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, Math.atan2(arm[5], arm[3]), arm[6],
                        b.scorch ? a * 0.4 : a);
                    if (b.scorch) {
                        com.hexhaki.piece.mochi.MochiV2.scorchWhirl(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz,
                            Math.atan2(arm[5], arm[3]), arm[6], a, t, b.seed + 9);
                    }
                }
            }
        }
        for (Dust d : DUSTS) {
            if (!far(d.at, cam)) {
                MochiDraw.dust(SINK, d.at.f_82479_ - cx, d.at.f_82480_ - cy, d.at.f_82481_ - cz, now - d.born, d.seed);
            }
        }
        for (BuzzMark k : MARKS) {
            if (far(k.at, cam)) {
                continue;
            }
            double age = now - k.born;
            if (k.ground) {
                MochiDraw.buzzCrater(SINK, k.at.f_82479_ - cx, k.at.f_82480_ - cy, k.at.f_82481_ - cz, age, k.seed,
                    k.scorch ? MochiDraw.SCORCH_CRATER_SCALE : 1.0);
                if (k.scorch) {
                    // 4.8.7 (the owner: "the awakening state should make a pretty substantial fucking explosion compared to the normal
                    // one"): Grilled Mochi's explosion, as big as Scorching Buzz Cut's blast (server/MochiMoves.SCORCH_BLAST)
                    MochiDraw.boom(SINK, k.at.f_82479_ - cx, k.at.f_82480_ + 0.5 - cy, k.at.f_82481_ - cz, MochiDraw.SCORCH_BOOM_SIZE, age, k.seed + 31);
                }
                if (k.scorch) {
                    com.hexhaki.piece.mochi.MochiV2.scorchCrater(SINK, k.at.f_82479_ - cx, k.at.f_82480_ - cy, k.at.f_82481_ - cz, age, k.seed + 15);
                }
            } else if (age < 12.0) {
                // the swing's blow: a burst of white and a ring of shock off the ball
                MochiDraw.splat(SINK, k.at.f_82479_ - cx, k.at.f_82480_ - cy, k.at.f_82481_ - cz, 0, 1, 0, 1.6, age, k.seed);
                com.hexhaki.piece.dragon.FireMesh.ring(SINK, k.at.f_82479_ - cx, k.at.f_82480_ - cy, k.at.f_82481_ - cz, 0, 1, 0, 1.0 + 5.0 * age / 12.0,
                    0.25, 0.1, 0xFFFFFF, 0.7 * (1.0 - age / 12.0));
            }
        }
    }

    /** 3.6.3: Lotus Mochi Combo, every phase of it (MochiDraw.lotus, lotusRise, lotusAir, lotusSlam, lotusGround). */
    static void drawLotus(Minecraft minecraft, ClientLevel level, Vec3 cam, float partial, double now, double cx, double cy, double cz) {
        // 4.8.2: the redone combo (mochi/LotusArm): the user's own arm from the shoulder to its fist, wherever the one caught is
        for (Map.Entry<Integer, Combo> e : COMBOS.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user == null) {
                continue;
            }
            Combo c = e.getValue();
            Vec3 from = ownView(minecraft, user) ? ownCorner(user, partial) : shoulder(minecraft, user, 0, partial);
            Entity body = c.body() >= 0 ? level.m_6815_(c.body()) : null;
            double tall = body != null ? body.m_20206_() : 1.8;
            Vec3 mid = body != null ? body.m_20318_(partial).m_82520_(0.0, tall * 0.5, 0.0) : c.at();
            if (far(mid, cam) && far(from, cam)) {
                continue;
            }
            double t = now - c.born();
            if (body == null && t >= com.hexhaki.piece.mochi.LotusArm.PUNCH) {
                // a miss: the arm hauled straight back
                t = com.hexhaki.piece.mochi.LotusArm.GROUND + (t - com.hexhaki.piece.mochi.LotusArm.PUNCH) * 1.6;
            }
            double[] f = com.hexhaki.piece.mochi.LotusArm.fist(t, from.f_82479_ - cx, from.f_82480_ - cy, from.f_82481_ - cz, mid.f_82479_ - cx,
                mid.f_82480_ - cy, mid.f_82481_ - cz, body == null ? 0.0 : tall, c.fx(), c.fz(), new double[7]);
            com.hexhaki.piece.mochi.LotusArm.draw(SINK, from.f_82479_ - cx, from.f_82480_ - cy, from.f_82481_ - cz, f, t, c.coat(), c.seed());
        }
        for (Lotus l : LOTUSES) {
            Entity user = level.m_6815_(l.user);
            if (user == null) {
                continue;
            }
            Vec3 feet = user.m_20318_(partial);
            if (far(feet, cam)) {
                continue;
            }
            Vec3 look = user.m_20252_(partial);
            Vec3 way = flat(look);
            double wx = way.f_82479_;
            double wz = way.f_82481_;
            double[] d = MochiDraw.lotusAt(wx, wz, new double[3]);
            if (ownView(minecraft, user)) {
                // one's own in first person: further ahead, so it stands in the view
                d[0] += wx * 2.3 - wz * 0.6;
                d[2] += wz * 2.3 + wx * 0.6;
            }
            // the left hand the ribbon leaves from (the left of the look: (wz, -wx))
            Vec3 hand = feet.m_82520_(wz * 0.4 + wx * 0.3, 1.3, -wx * 0.4 + wz * 0.3);
            Entity body = l.body >= 0 ? level.m_6815_(l.body) : null;
            Vec3 aim = body != null ? body.m_20318_(partial).m_82520_(0, body.m_20206_() * 0.55, 0)
                : user.m_20299_(partial).m_82549_(look.m_82490_(MochiMoves.LOTUS_REACH));
            MochiDraw.lotus(SINK, hand.f_82479_ - cx, hand.f_82480_ - cy, hand.f_82481_ - cz, feet.f_82479_ + d[0] - cx, feet.f_82480_ + d[1] - cy,
                feet.f_82481_ + d[2] - cz, wx, wz, aim.f_82479_ - cx, aim.f_82480_ - cy, aim.f_82481_ - cz, feet.f_82480_ - cy, now - l.born, l.coat,
                l.seed);
        }
        for (LotusRise r : RISES) {
            Entity body = level.m_6815_(r.body);
            Vec3 at = body != null ? body.m_20318_(partial) : r.ground;
            if (!far(at, cam)) {
                MochiDraw.lotusRise(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, r.ground.f_82480_ - cy, now - r.born, r.seed);
            }
        }
        // 3.6.4 (the owner: "from donut to donut carrying basically being glued with each punch to the next, fast"): each blow in the
        // air's donut where it stands from the launch, its fist on the body as it carries it on
        for (LotusRise r : RISES) {
            Entity body = level.m_6815_(r.body);
            if (body == null || far(r.ground, cam) && far(body.m_20182_(), cam)) {
                continue;
            }
            Vec3 mid = body.m_20318_(partial).m_82520_(0, body.m_20206_() * 0.55, 0);
            int[] air = MochiDraw.LOTUS_AIR;
            for (int i = 0; i < air.length; i++) {
                double age = now - (r.born + air[i] - MochiDraw.LOTUS_LAUNCH);
                if (age < -MochiDraw.LOTUS_AIR_EARLY || age > MochiDraw.LOTUS_AIR_LIFE) {
                    continue;
                }
                MochiDraw.lotusDonut(i, r.wx, r.wz, DONUT_AT);
                MochiDraw.lotusChain(SINK, r.ground.f_82479_ + DONUT_AT[0] - cx, r.ground.f_82480_ + DONUT_AT[1] - cy, r.ground.f_82481_ + DONUT_AT[2] - cz,
                    DONUT_AT[3], DONUT_AT[4], DONUT_AT[5], mid.f_82479_ - cx, mid.f_82480_ - cy, mid.f_82481_ - cz, age, r.coat, r.seed + 13 * i);
            }
        }
        for (LotusSlam l : SLAMS) {
            Entity body = level.m_6815_(l.body);
            Vec3 at = body != null ? body.m_20318_(partial) : new Vec3(l.top.f_82479_, l.ground, l.top.f_82481_);
            if (!far(l.top, cam)) {
                MochiDraw.lotusSlam(SINK, l.top.f_82479_ - cx, l.top.f_82480_ - cy, l.top.f_82481_ - cz, at.f_82479_ - cx, at.f_82480_ - cy,
                    at.f_82481_ - cz, l.ground - cy, now - l.born, l.coat, l.seed);
            }
        }
        for (LotusGround g : GROUNDS) {
            if (!far(g.at, cam)) {
                MochiDraw.lotusGround(SINK, g.at.f_82479_ - cx, g.at.f_82480_ - cy, g.at.f_82481_ - cz, now - g.born, g.seed);
            }
        }
    }

    static void draw(Minecraft minecraft, ClientLevel level, Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        double now = clock + partial;
        drawAwake(minecraft, level, cam, partial, now, cx, cy, cz);
        for (ClawUp c : CLAWS) {
            if (!far(c.at(), cam)) {
                MochiDraw.claw(SINK, c.at().f_82479_ - cx, c.at().f_82480_ - cy, c.at().f_82481_ - cz, c.way().f_82479_, c.way().f_82481_, now - c.born(),
                    c.coat(), c.seed());
            }
        }
        for (Muddle u : MUDDLES) {
            if (far(u.at, cam) && far(u.at.m_82549_(u.way.m_82490_(u.length)), cam)) {
                continue;
            }
            // 3.6.3: drawn from just before its splash (the dough engulfing the user), on the reference's beats
            MochiDraw.muddle(SINK, u.at.f_82479_ - cx, u.at.f_82480_ - cy, u.at.f_82481_ - cz, u.way.f_82479_, u.way.f_82481_, now - u.born, u.seed);
        }
        for (Map.Entry<Integer, Stuck> e : STUCKS.entrySet()) {
            Stuck s = e.getValue();
            Entity body = level.m_6815_(e.getKey());
            Vec3 feet = body != null ? body.m_20318_(partial) : s.at;
            if (far(feet, cam) || body != null && ownView(minecraft, body)) {
                continue;
            }
            double age = now - s.born;
            double fade = Math.min(1.0, age / 3.0) * Math.max(0.0, Math.min(1.0, (s.ticks - age) / 5.0));
            MochiDraw.stuck(SINK, feet.f_82479_ - cx, feet.f_82480_ - cy, feet.f_82481_ - cz, s.height, fade, age, e.getKey());
        }
        for (Punch p : PUNCHES) {
            Entity user = level.m_6815_(p.user);
            if (user == null) {
                continue;
            }
            Vec3 from = shoulder(minecraft, user, p.which, partial);
            Vec3 way = user.m_20252_(partial);
            boolean own = ownView(minecraft, user);
            if (own) {
                // the arm rises from below the view's corner (its end never seen), where the game's own hand would be
                Vec3 f = flat(way);
                Vec3 right = new Vec3(-f.f_82481_, 0, f.f_82479_);
                from = user.m_20299_(partial).m_82549_(way.m_82490_(0.35)).m_82549_(right.m_82490_(p.which == 0 ? 0.5 : -0.5)).m_82520_(0.0, -0.55, 0.0);
                // 4.8.2 (the owner: "Especially the first person is pretty fucking bad"): one's own arm comes out of the hand low at the
                // side of the view and stretches in to the crosshair (never a fist parallel to the look, filling the view beside it)
                Vec3 aim = user.m_20299_(partial).m_82549_(way.m_82490_(p.reach));
                Vec3 d = aim.m_82546_(from);
                way = d.m_82556_() < 1.0E-6 ? way : d.m_82541_();
            }
            if (!far(from, cam)) {
                MochiDraw.punch(SINK, from.f_82479_ - cx, from.f_82480_ - cy, from.f_82481_ - cz, way.f_82479_, way.f_82480_, way.f_82481_, p.reach,
                    now - p.born, p.coat, p.seed, p.which == 1, own);
            }
        }
        for (Map.Entry<Integer, Swell> e : SWELLS.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user == null) {
                continue;
            }
            Swell s = e.getValue();
            Vec3 look = user.m_20252_(partial);
            // the whole arm is the mochi (the body's own hidden: mochiArms), out of the shoulder along the aim
            Vec3 elbow = shoulder(minecraft, user, 0, partial);
            double upper = MochiDraw.UPPER_ARM;
            boolean own = ownView(minecraft, user);
            if (own) {
                // 4.8.2: one's own in the view's lower right corner, as the game's own hand, pointed in at the crosshair
                elbow = ownCorner(user, partial);
                Vec3 d = user.m_20299_(partial).m_82549_(look.m_82490_(12.0)).m_82546_(elbow);
                look = d.m_82541_();
                upper = 0.0;
            }
            if (!far(elbow, cam)) {
                double age = now - s.born;
                MochiDraw.swell(SINK, elbow.f_82479_ - cx, elbow.f_82480_ - cy, elbow.f_82481_ - cz, look.f_82479_, look.f_82480_, look.f_82481_,
                    MochiMoves.yakiCharge(age), age, s.coat, e.getKey(), user.m_20318_(partial).f_82480_ - cy, own ? MochiDraw.OWN_FIST : 1.0, upper);
            }
        }
        for (Fist f : FISTS.values()) {
            double age = now - f.born;
            if (age < MochiDraw.YAKI_PUFF && !far(f.from, cam)) {
                Vec3 u = unit(f.step);
                MochiDraw.yakiPuff(SINK, f.from.f_82479_ - cx, f.from.f_82480_ - cy, f.from.f_82481_ - cz, u.f_82479_, u.f_82480_, u.f_82481_, age,
                    f.seed + 11);
            }
            Vec3 p = f.from.m_82549_(f.step.m_82490_(age));
            if (!far(p, cam)) {
                Vec3 u = unit(f.step);
                MochiDraw.yaki(SINK, p.f_82479_ - cx, p.f_82480_ - cy, p.f_82481_ - cz, u.f_82479_, u.f_82480_, u.f_82481_, age, f.coat, f.seed,
                    f.charge);
            }
        }
        drawLotus(minecraft, level, cam, partial, now, cx, cy, cz);
        for (Map.Entry<Integer, Chestnut> e : CHESTNUTS.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user == null) {
                continue;
            }
            Chestnut c = e.getValue();
            Vec3 at = c.at;
            if (far(at, cam)) {
                continue;
            }
            // 3.6.3: on the reference's beats (MochiDraw.CHESTNUT_*): the comet out of the right hand, the disc tilted toward the aim, its
            // end (the server's, or its time run out) the fall onto the user and the splat round their feet
            Vec3 feet = user.m_20318_(partial);
            Vec3 way = c.way;
            Vec3 look = flat(user.m_20252_(partial));
            Vec3 hand = feet.m_82520_(-look.f_82481_ * 0.4 + look.f_82479_ * 0.2, 1.4, look.f_82479_ * 0.4 + look.f_82481_ * 0.2);
            double ended = c.ended >= 0 ? now - c.ended : now > c.until ? now - c.until : -1.0;
            MochiDraw.chestnut(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, hand.f_82479_ - cx, hand.f_82480_ - cy, hand.f_82481_ - cz,
                way.f_82479_, way.f_82481_, c.ground - cy, now - c.born, ended, now - c.fired, c.coat, c.seed);
        }
        for (Spike s : SPIKES) {
            Chestnut from0 = CHESTNUTS.get(s.user);
            Vec3 from = from0 != null ? from0.at : s.at;
            if (!far(s.at, cam)) {
                MochiDraw.spike(SINK, from.f_82479_ - cx, from.f_82480_ - cy, from.f_82481_ - cz, s.at.f_82479_ - cx, s.at.f_82480_ - cy, s.at.f_82481_ - cz,
                    now - s.born);
            }
        }
        for (Map.Entry<Integer, Area> e : AREAS.entrySet()) {
            Area n = e.getValue();
            if (far(n.at, cam)) {
                continue;
            }
            double age = now - n.born;
            // 3.6.3: its own art forms each donut and, let go, bursts the dome and leaves the splats (MochiDraw.anemoneArea)
            double ended = n.ended >= 0 ? now - n.ended : now > n.until ? now - n.until : -1.0;
            double form = 1.0;
            int count = 0;
            for (Strike s : STRIKES) {
                if (s.user != e.getKey() || count >= MOST) {
                    continue;
                }
                STRIKE[count * 5] = s.donut;
                STRIKE[count * 5 + 1] = s.at.f_82479_ - cx;
                STRIKE[count * 5 + 2] = s.at.f_82480_ - cy;
                STRIKE[count * 5 + 3] = s.at.f_82481_ - cz;
                STRIKE[count * 5 + 4] = now - s.born;
                count++;
            }
            MochiDraw.anemoneArea(SINK, n.at.f_82479_ - cx, n.at.f_82480_ - cy, n.at.f_82481_ - cz, n.radius, form, STRIKE, count, n.coat, age, n.seed,
                ended);
        }
        drawBuzz(minecraft, level, cam, partial, now, cx, cy, cz);
        for (Splat s : SPLATS) {
            if (!far(s.at, cam)) {
                MochiDraw.splat(SINK, s.at.f_82479_ - cx, s.at.f_82480_ - cy, s.at.f_82481_ - cz, s.way.f_82479_, s.way.f_82480_, s.way.f_82481_, s.size,
                    now - s.born, s.seed);
            }
        }
        for (Boom b : BOOMS) {
            if (!far(b.at, cam)) {
                MochiDraw.boom(SINK, b.at.f_82479_ - cx, b.at.f_82480_ - cy, b.at.f_82481_ - cz, b.size, now - b.born, b.seed);
            }
        }
    }

    static void clear() {
        PUNCHES.clear();
        SPLATS.clear();
        BOOMS.clear();
        SWELLS.clear();
        FISTS.clear();
        WHEELS.clear();
        STUCKS.clear();
        MUDDLES.clear();
        LOTUSES.clear();
        MARKS.clear();
        SLAMS.clear();
        RISES.clear();
        GROUNDS.clear();
        CHESTNUTS.clear();
        SPIKES.clear();
        AREAS.clear();
        STRIKES.clear();
        AWAKE.clear();
        BURSTS.clear();
        SWINGS.clear();
        STRUCK.clear();
        POWERS.clear();
        POWER_HITS.clear();
        LANCES_HELD.clear();
        LANCES.clear();
        LANCE_HITS.clear();
        LASSOS.clear();
        PINK_BURSTS.clear();
        OBLIVIONS.clear();
        STORMS.clear();
        MOGURA.clear();
        carry = null;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
