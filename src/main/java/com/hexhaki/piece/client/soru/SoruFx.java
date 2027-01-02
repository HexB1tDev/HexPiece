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
package com.hexhaki.piece.client.soru;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.fruit.client.FruitClient;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.haki.HakiBolts;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.dragon.UoFire;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.SoruMoves;
import com.hexhaki.piece.soru.HomieRig;
import com.hexhaki.piece.soru.SoruArt;
import com.hexhaki.piece.soru.SoruRules;
import com.hexhaki.piece.soru.SoulMotes;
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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * 5.2.8: the Soru Soru no Mi as every client sees it. Each owner's Prometheus (right) and Zeus (left) float by their shoulders in fruit
 * mode (their state from the fruit's view: soru/SoruRules.pack), following on springs, living and acting by soru/SoruArt, each in its
 * attack model while it attacks (a pop as it changes); the moves from server/SoruMoves's messages (S2CUoFx 520 to 523, client/dragon/UoFx
 * hands them here): Prometheus up over the shoulder breathing the Dragon fruit's fire beam out of his mouth onto the aim, Zeus grabbed and
 * held out spitting the Conqueror's lightning in deep purple, the soul pulled out of a body toward the hand and flying home, the homies'
 * own lunges. Drawn once a frame after the particles through the game's debugQuads type, eye-centred, as every fruit's 3D art is.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class SoruFx {
    private static long clock;
    private static boolean kitAdded;

    /** Zeus's lightning: a deep, saturated purple, never blue, yellow, pink or mostly white. */
    public static final int PURPLE = 0x7A1CE8;
    static final double FAR = 96.0;

    /** One owner's homies as drawn. */
    static final class Pair {
        /** Prometheus's place, then Zeus's (the world's), last tick's and their speed. */
        final double[] pos = new double[6];
        final double[] prev = new double[6];
        final double[] vel = new double[6];
        /** Where each one's mouth was last drawn (the world's: the bolts leave from it). */
        final double[] mouth = new double[6];
        boolean mouthed;
        boolean placed;
        double facing;
        int prometheus;
        int zeus;
        long prometheusAt = -100;
        long zeusAt = -100;
        /** Shown (fruit mode): eased in and out. */
        double shown;
        double shownPrev;
        long beamOn = -1;
        long beamOff = -1;
        long barrage = -1;
        int barrageTicks;
        Strike strike;
        int seed;
        /** 5.2.9, Heavenly Fire: rising and swelling since (-1 not), thrown (Prometheus drawn in flight, not here), on his way home since
         * (-1 not) and from where. */
        long heavenAt = -1;
        boolean thrown;
        long homeAt = -1;
        Vec3 homeFrom;
        /** 5.3.0, Thundercloud Rider: riding Zeus (as the server tells), since when that changed, how far into it he is (0 to 1: swollen
         * under the feet; back to 0 as he shrinks home), and the flight he answers to: the rider's last place and facing, his lean, bank
         * and squash (eased) and the rider's speed (blocks a tick). */
        boolean riding;
        long rideAt = -100;
        double grow;
        double growPrev;
        double lastX = Double.NaN;
        double lastY;
        double lastZ;
        double lastYaw;
        double lean;
        double leanPrev;
        double bank;
        double bankPrev;
        double squash;
        double squashPrev;
        double vx;
        double vy;
        double vz;
        /** 5.3.1, Heavenly Feuer Blitz: since when (-1 not), the storm's foot, where both homies left from; then on their way home since
         * (-1 not) and from where. */
        long blitzAt = -1;
        Vec3 blitzTo;
        final double[] blitzFrom = new double[6];
        long backAt = -1;
        final double[] backFrom = new double[6];
        /** 5.3.6, Maser Cannon: gathered by Napoleon's blade since when (-1 not). */
        long maserAt = -1;
    }

    /** A homie's own lunge: Prometheus or Zeus, at whom (and where they were), since when, how long. */
    record Strike(boolean prometheus, int foe, Vec3 at, long born, int ticks) {
    }

    /** Soul Pocus going on: on whom, since when, pulling since when (-1 not yet), how long the pull, the soul slipped back at (-1 not). */
    static final class Pocus {
        final int target;
        final long born;
        long pullAt = -1;
        int pull;
        long snapAt = -1;
        double pulledAtSnap;

        Pocus(int target, long born) {
            this.target = target;
            this.born = born;
        }
    }

    /** A taken soul flying home: whose, from where, since when, how long. */
    record Flight(int user, Vec3 from, long born, int ticks, int seed) {
    }

    /** 5.3.7: a soul flying from one point to another (into a block from the sword; up out of a Block Homie turning back). */
    record Gift(Vec3 from, Vec3 to, long born, int ticks, int seed) {
    }

    static final List<Gift> GIFTS = new ArrayList<>();

    static void gift(S2CUoFx m) {
        if (GIFTS.size() >= 32) {
            return;
        }
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        if (Math.round(m.bx()) == SoruMoves.INFUSE_GIVE) {
            GIFTS.add(new Gift(new Vec3(m.ax(), m.ay(), m.az()), at, clock, Math.max(1, m.ticks()), m.id()));
        } else {
            GIFTS.add(new Gift(at, at.m_82520_(0.0, 1.9, 0.0), clock, Math.max(1, m.ticks()), m.id()));
        }
    }

    /** 5.2.9: Prometheus hurled as the sun: whose, from, to, since when, how long his flight. */
    record Throw(int user, Vec3 from, Vec3 to, long born, int ticks, int seed) {
    }

    /** 5.3.1: Heavenly Feuer Blitz's storm: whose, its foot, since when (the homies' flight there first). */
    record Storm(int user, Vec3 at, long born, int seed) {
    }

    /** 5.3.1: where one of its bolts struck: the Dragon's fire bursting there. */
    record Burst(Vec3 at, long born, int seed) {
    }

    /** 5.2.9: where he landed: the Dragon's bomb, its size, since when, and the ground under each of its fires (found in tick). */
    record Boom(Vec3 at, double size, long born, int seed, double[] floor) {
    }

    /** Prometheus's spit (his own strike): from, to, since when. */
    record Spit(Vec3 from, Vec3 to, long born, int seed) {
    }

    static final Map<Integer, Pair> PAIRS = new HashMap<>();
    static final Map<Integer, Pocus> POCUSES = new HashMap<>();
    static final List<Flight> FLIGHTS = new ArrayList<>();
    static final List<Spit> SPITS = new ArrayList<>();
    static final List<Throw> THROWS = new ArrayList<>();
    static final List<Boom> BOOMS = new ArrayList<>();
    static final List<Storm> STORMS = new ArrayList<>();
    static final List<Burst> BURSTS = new ArrayList<>();

    /** Where a bolt of Zeus's has struck: its sparks. */
    record Zap(Vec3 at, long born, int seed) {
    }

    static final List<Zap> ZAPS = new ArrayList<>();
    /** How long those last (ticks). */
    static final double ZAP = 10.0;
    static final int SPIT_TICKS = 5;

    private SoruFx() {
    }

    /** The homies, read ahead of the first of them. */
    public static void ahead() {
        HomieDraw.ahead();
    }

    // ------------------------------------------------------------------------------------------------------ the messages

    public static void accept(S2CUoFx m) {
        switch (m.kind()) {
            case SoruMoves.BEAM -> {
                Pair p = pair(m.user());
                if (m.bx() > 0.5F) {
                    p.beamOn = clock;
                    p.beamOff = -1;
                    p.prometheus = SoruRules.ENRAGED;
                    p.prometheusAt = clock;
                } else if (p.beamOn >= 0 && p.beamOff < 0) {
                    p.beamOff = clock;
                }
            }
            case SoruMoves.BARRAGE -> {
                Pair p = pair(m.user());
                int phase = Math.round(m.bx());
                if (phase == SoruMoves.BARRAGE_GRAB) {
                    p.barrage = clock;
                    p.barrageTicks = m.ticks();
                    p.zeus = SoruRules.ENRAGED;
                    p.zeusAt = clock;
                } else if (phase == SoruMoves.BARRAGE_BOLT) {
                    bolt(p, new Vec3(m.ax(), m.ay(), m.az()), new Vec3(m.x(), m.y(), m.z()), clock * 31L + m.id());
                } else if (phase == SoruMoves.BARRAGE_RIDE_BOLT) {
                    // 5.3.3: Zeus's storm under the rider: from where he is drawn (his middle), else where the server reckons him
                    Vec3 from = p.placed ? new Vec3(p.pos[3], p.pos[4], p.pos[5]) : new Vec3(m.ax(), m.ay(), m.az());
                    bolt(p, from, new Vec3(m.x(), m.y(), m.z()), clock * 41L + m.id());
                } else {
                    p.barrage = -1;
                }
            }
            case SoruMoves.POCUS -> pocus(m);
            case SoruMoves.HEAVENLY -> heaven(m);
            case SoruMoves.BLITZ -> blitz(m);
            case SoruMoves.CONQUEST -> ConquestFx.accept(m); // 5.3.4: Napoleon's Conquest of the Sea
            case SoruMoves.IKOKU -> IkokuFx.accept(m); // 5.3.5: Ikoku Sovereignty
            case SoruMoves.MASER -> MaserFx.accept(m); // 5.3.6: Maser Cannon
            case SoruMoves.INFUSE -> gift(m); // 5.3.7: a soul into a block (a Block Homie), or out of it
            case SoruMoves.STRIKE -> {
                Pair p = pair(m.user());
                boolean prometheus = Math.round(m.bx()) == SoruMoves.STRIKE_PROMETHEUS;
                p.strike = new Strike(prometheus, m.id(), new Vec3(m.x(), m.y(), m.z()), clock, m.ticks());
                if (prometheus) {
                    p.prometheus = SoruRules.ENRAGED;
                    p.prometheusAt = clock;
                } else {
                    p.zeus = SoruRules.ENRAGED;
                    p.zeusAt = clock;
                }
            }
            default -> {
            }
        }
    }

    /** 5.2.9: Heavenly Fire's messages: the rise, the throw (from where he is drawn now), the blast, broken off. */
    static void heaven(S2CUoFx m) {
        Pair p = pair(m.user());
        int phase = Math.round(m.bx());
        switch (phase) {
            case SoruMoves.HEAVEN_RISE -> {
                p.heavenAt = clock;
                p.thrown = false;
                p.homeAt = -1;
                p.prometheus = SoruRules.ENRAGED;
                p.prometheusAt = clock;
            }
            case SoruMoves.HEAVEN_THROW -> {
                Vec3 from = p.placed ? new Vec3(p.pos[0], p.pos[1], p.pos[2]) : new Vec3(m.ax(), m.ay(), m.az());
                p.thrown = true;
                THROWS.removeIf(t -> t.user == m.user());
                if (THROWS.size() < 16) {
                    THROWS.add(new Throw(m.user(), from, new Vec3(m.x(), m.y(), m.z()), clock, Math.max(1, m.ticks()), (int) (clock * 7 + m.user())));
                }
            }
            case SoruMoves.HEAVEN_BOOM -> {
                Vec3 at = new Vec3(m.x(), m.y(), m.z());
                THROWS.removeIf(t -> t.user == m.user());
                if (BOOMS.size() < 8) {
                    BOOMS.add(new Boom(at, m.size(), clock, (int) (clock * 13 + m.user()), new double[SoruArt.GROUND_FLAMES]));
                }
                p.heavenAt = -1;
                p.thrown = false;
                p.homeAt = clock;
                p.homeFrom = at;
                p.prometheus = SoruRules.CALM;
                p.prometheusAt = clock;
            }
            default -> {
                p.heavenAt = -1;
                p.thrown = false;
                THROWS.removeIf(t -> t.user == m.user());
                p.prometheus = SoruRules.CALM;
                p.prometheusAt = clock;
            }
        }
    }

    /** 5.3.1: Heavenly Feuer Blitz's messages: the homies off to the storm, a bolt down through it, the storm over (both home). */
    static void blitz(S2CUoFx m) {
        Pair p = pair(m.user());
        int phase = Math.round(m.bx());
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        switch (phase) {
            case SoruMoves.BLITZ_START -> {
                p.blitzAt = clock;
                p.blitzTo = at;
                p.backAt = -1;
                p.homeAt = -1;
                System.arraycopy(p.pos, 0, p.blitzFrom, 0, 6);
                p.prometheus = SoruRules.ENRAGED;
                p.zeus = SoruRules.ENRAGED;
                p.prometheusAt = clock;
                p.zeusAt = clock;
                STORMS.removeIf(t -> t.user == m.user());
                if (STORMS.size() < 8) {
                    STORMS.add(new Storm(m.user(), at, clock, (int) (clock * 11 + m.user())));
                }
            }
            case SoruMoves.BLITZ_BOLT -> {
                // down from Zeus's mouth through the fire, bursting into it where it lands (fire and lightning
                // meet visibly)
                Vec3 from = p.placed ? new Vec3(p.pos[3], p.pos[4], p.pos[5]) : at.m_82520_(0.0, SoruRules.BLITZ_TALL, 0.0);
                bolt(p, from, at, clock * 37L + m.id());
                if (BURSTS.size() < 24) {
                    BURSTS.add(new Burst(at, clock, (int) (clock * 17 + m.id())));
                }
            }
            default -> {
                p.blitzAt = -1;
                p.backAt = clock;
                System.arraycopy(p.pos, 0, p.backFrom, 0, 6);
                p.prometheus = SoruRules.CALM;
                p.zeus = SoruRules.CALM;
                p.prometheusAt = clock;
                p.zeusAt = clock;
                STORMS.removeIf(t -> t.user == m.user());
            }
        }
    }

    /**
     * 5.3.6, Maser Cannon (client/soru/MaserFx): {@code user}'s homies gather by Napoleon's blade ({@code on}), or are home at once (the
     * owner: "After execution, Prometheus and Zeus immediately return to their normal models and positions").
     */
    static void maser(int user, boolean on) {
        Pair p = PAIRS.get(user);
        if (p == null) {
            return;
        }
        if (on) {
            p.maserAt = clock;
        } else if (p.maserAt >= 0) {
            p.maserAt = -1;
            p.placed = false; // home at once, not floated back
        }
    }

    /** Where the mouth of {@code user}'s Prometheus (else Zeus) was last drawn in the world, or null when he was not. */
    static double[] mouth(int user, boolean prometheus) {
        Pair p = PAIRS.get(user);
        int o = prometheus ? 0 : 3;
        return p == null || !p.mouthed || p.shown < 0.5 ? null : new double[] {p.mouth[o], p.mouth[o + 1], p.mouth[o + 2]};
    }

    static Pair pair(int user) {
        return PAIRS.computeIfAbsent(user, k -> {
            Pair p = new Pair();
            p.seed = 5 + Math.floorMod(user * 7, 13);
            return p;
        });
    }

    static void pocus(S2CUoFx m) {
        int phase = Math.round(m.bx());
        switch (phase) {
            case SoruMoves.POCUS_SEIZE -> POCUSES.put(m.user(), new Pocus(m.id(), clock));
            case SoruMoves.POCUS_PULL -> {
                Pocus p = POCUSES.computeIfAbsent(m.user(), k -> new Pocus(m.id(), clock));
                p.pullAt = clock;
                p.pull = Math.max(1, m.ticks());
            }
            case SoruMoves.POCUS_SNAP -> {
                Pocus p = POCUSES.get(m.user());
                if (p != null && p.snapAt < 0) {
                    p.pulledAtSnap = p.pullAt < 0 ? 0.0 : Math.min(1.0, (clock - p.pullAt) / (double) p.pull);
                    p.snapAt = clock;
                }
            }
            case SoruMoves.POCUS_TAKEN -> {
                POCUSES.remove(m.user());
                if (FLIGHTS.size() < 32) {
                    FLIGHTS.add(new Flight(m.user(), new Vec3(m.x(), m.y(), m.z()), clock, Math.max(1, m.ticks()), m.id()));
                }
            }
            default -> {
            }
        }
    }

    /** Zeus's bolt: from his mouth (as last drawn, else the server's reckoning) to {@code to}, in deep purple. */
    static void bolt(Pair p, Vec3 from, Vec3 to, long seed) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null) {
            return;
        }
        double fx = p.mouthed ? p.mouth[3] : from.f_82479_;
        double fy = p.mouthed ? p.mouth[4] : from.f_82480_;
        double fz = p.mouthed ? p.mouth[5] : from.f_82481_;
        HakiBolts.sparks(minecraft.f_91073_, PURPLE, fx, fy, fz, com.hexhaki.piece.haki.ConquerorStorm.between(new double[3],
            new double[] {to.f_82479_ - fx, to.f_82480_ - fy, to.f_82481_ - fz}, 1.15, 0.0F, seed), 0.0, 0.0F);
        HakiBolts.zap(minecraft.f_91073_, to.f_82479_, to.f_82480_, to.f_82481_, 0.5F);
        if (ZAPS.size() < 24) {
            ZAPS.add(new Zap(to, clock, (int) seed));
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
            ClientKits.KITS.put(Fruit.SORU, new SoruClient()); // a fruit the original never had: no client kit of its own
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            PAIRS.clear();
            POCUSES.clear();
            FLIGHTS.clear();
            GIFTS.clear();
            SPITS.clear();
            THROWS.clear();
            BOOMS.clear();
            STORMS.clear();
            BURSTS.clear();
            ZAPS.clear();
            return;
        }
        if (minecraft.m_91104_()) {
            return;
        }
        SoruClient.tickInput(minecraft);
        SoruClient.tickRide(minecraft);
        for (Player player : level.m_6907_()) {
            CompoundTag state = FruitClient.state(player.m_19879_());
            if (state == null || FruitClient.fruit(player.m_19879_()) != Fruit.SORU) {
                continue;
            }
            int packed = state.m_128451_("soruHomies");
            if (SoruRules.shown(packed) || PAIRS.containsKey(player.m_19879_())) {
                Pair p = pair(player.m_19879_());
                follow(level, player, p, packed);
                if (p.riding) {
                    // 5.3.0: standing on Zeus, not walking on air: the legs' stride stilled (the clip keys no leg, the rule for every
                    // fruit)
                    LivingEntity rider = player;
                    rider.f_267362_.m_267771_(0.0F);
                }
            }
        }
        for (Iterator<Map.Entry<Integer, Pair>> it = PAIRS.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Integer, Pair> e = it.next();
            Entity owner = level.m_6815_(e.getKey());
            Pair p = e.getValue();
            if (!(owner instanceof Player) || !owner.m_6084_() || FruitClient.fruit(owner.m_19879_()) != Fruit.SORU
                || p.shown <= 0.0 && p.shownPrev <= 0.0 && clock - p.prometheusAt > 4 && clock - p.zeusAt > 4 && p.homeAt < 0) {
                it.remove();
            }
        }
        POCUSES.entrySet().removeIf(e -> level.m_6815_(e.getKey()) == null || level.m_6815_(e.getValue().target) == null
            || e.getValue().snapAt >= 0 && clock - e.getValue().snapAt > 8 || clock - e.getValue().born > 260);
        FLIGHTS.removeIf(f -> clock - f.born > f.ticks + 6);
        GIFTS.removeIf(g -> clock - g.born > g.ticks + 6);
        SPITS.removeIf(s -> clock - s.born > SPIT_TICKS + UoFire.BURST_LIFE);
        THROWS.removeIf(t -> clock - t.born > t.ticks + 4);
        BOOMS.removeIf(b -> clock - b.born > Math.max(UoFire.BOMB_LIFE, SoruRules.HEAVEN_BURN));
        STORMS.removeIf(t -> clock - t.born > SoruRules.blitzLength() + 2);
        BURSTS.removeIf(b -> clock - b.born > UoFire.BURST_LIFE);
        ZAPS.removeIf(z -> clock - z.born > ZAP);
        for (Boom b : BOOMS) {
            if ((clock - b.born) % 10 == 2) { // after the crater is dug, then now and then (the ground can change under it)
                grounds(level, b);
            }
        }
    }

    /** Where each of a blast's ground fires stands: the top of the ground under it, near the blast's height (NaN: none, or water). */
    static void grounds(ClientLevel level, Boom b) {
        double[] spot = new double[2];
        int foot = (int) Math.floor(b.at.f_82480_);
        for (int i = 0; i < SoruArt.GROUND_FLAMES; i++) {
            SoruArt.groundFlame(i, b.seed, SoruRules.HEAVEN_BURN_RADIUS, spot);
            int x = (int) Math.floor(b.at.f_82479_ + spot[0]);
            int z = (int) Math.floor(b.at.f_82481_ + spot[1]);
            b.floor[i] = Double.NaN;
            for (int y = foot + 3; y >= foot - 6; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (!level.m_6425_(pos).m_76178_()) {
                    break; // water: no fire
                }
                if (!level.m_8055_(pos).m_60795_()) {
                    b.floor[i] = y + 1 - b.at.f_82480_;
                    break;
                }
            }
        }
    }

    /** One tick of a pair: its state, where each homie wants to be and the spring that takes it there. */
    static void follow(ClientLevel level, Player owner, Pair p, int packed) {
        boolean shown = SoruRules.shown(packed);
        int pr = SoruRules.prometheus(packed);
        int ze = SoruRules.zeus(packed);
        boolean beaming = p.beamOn >= 0 && p.beamOff < 0 && clock - p.beamOn <= SoruRules.BEAM_MAX + 20;
        boolean holding = p.barrage >= 0 && clock - p.barrage <= p.barrageTicks + 2;
        if (!beaming && p.beamOff >= 0 && clock - p.beamOff > 2) {
            p.beamOn = -1;
            p.beamOff = -1;
        }
        if (!holding) {
            p.barrage = -1;
        }
        Strike strike = p.strike;
        if (strike != null && clock - strike.born > strike.ticks) {
            p.strike = null;
            strike = null;
        }
        if (strike != null && clock - strike.born == SoruRules.STRIKE_AT) {
            strike(level, p, strike);
        }
        // the state the server tells wins once the message's own change has had its moment
        if (pr != p.prometheus && clock - p.prometheusAt > 3) {
            p.prometheus = pr;
            p.prometheusAt = clock;
        }
        if (ze != p.zeus && clock - p.zeusAt > 3) {
            p.zeus = ze;
            p.zeusAt = clock;
        }
        p.shownPrev = p.shown;
        p.shown = Math.max(0.0, Math.min(1.0, p.shown + (shown ? 0.14 : -0.2)));
        // the facing follows the owner's turn, eased
        double yaw = owner.m_146908_();
        double d = wrap(yaw - p.facing);
        p.facing = p.placed ? p.facing + d * 0.25 : yaw;
        Vec3 feet = owner.m_20182_();
        // 5.3.0, Thundercloud Rider: Zeus swoops under the feet and swells, leaning, banking and squashing with the flight
        boolean riding = SoruRules.riding(packed) && shown;
        if (riding != p.riding) {
            p.riding = riding;
            p.rideAt = clock;
        }
        p.growPrev = p.grow;
        p.grow = Math.max(0.0, Math.min(1.0, p.grow + (riding ? 1.0 / SoruRules.RIDE_SWOOP : -1.0 / 8.0)));
        if (Double.isNaN(p.lastX)) {
            p.lastX = feet.f_82479_;
            p.lastY = feet.f_82480_;
            p.lastZ = feet.f_82481_;
            p.lastYaw = yaw;
        }
        p.vx = feet.f_82479_ - p.lastX;
        p.vy = feet.f_82480_ - p.lastY;
        p.vz = feet.f_82481_ - p.lastZ;
        double turn = wrap(yaw - p.lastYaw);
        p.lastX = feet.f_82479_;
        p.lastY = feet.f_82480_;
        p.lastZ = feet.f_82481_;
        p.lastYaw = yaw;
        double heading = Math.toRadians(yaw);
        double forward = -p.vx * Math.sin(heading) + p.vz * Math.cos(heading);
        p.leanPrev = p.lean;
        p.bankPrev = p.bank;
        p.squashPrev = p.squash;
        p.lean += (SoruRules.rideLean(forward) - p.lean) * 0.18;
        p.bank += (SoruRules.rideBank(turn) - p.bank) * 0.18;
        p.squash += (SoruRules.rideSquash(p.vy) - p.squash) * 0.25;
        double[] want = new double[6];
        double[] at = new double[3];
        // Prometheus: by the right shoulder; over it and ahead while he breathes; high over the head swelling into the sun (5.2.9);
        // lunging at a foe
        boolean rising = p.heavenAt >= 0 && !p.thrown;
        if (p.homeAt >= 0 && clock - p.homeAt > SoruRules.HEAVEN_HOME) {
            p.homeAt = -1;
        }
        boolean homing = p.homeAt >= 0;
        if (rising) {
            Vec3 eye = owner.m_146892_();
            SoruRules.heavenHome(eye.f_82479_, eye.f_82480_, eye.f_82481_, p.facing, at);
        } else if (beaming) {
            Vec3 eye = owner.m_146892_();
            SoruRules.beamHome(eye.f_82479_, eye.f_82480_, eye.f_82481_, yaw, owner.m_146909_(), at);
        } else {
            SoruRules.anchor(feet.f_82479_, feet.f_82480_, feet.f_82481_, p.facing, true, p.prometheus == SoruRules.ENRAGED ? 1.0 : 0.0, at);
        }
        if (homing && p.homeFrom != null) {
            // from the blast back to his shoulder (soru/SoruRules.heavenHomeAt), a little arc over the way
            double k = SoruRules.heavenHomeAt(clock - p.homeAt);
            at[0] = p.homeFrom.f_82479_ + (at[0] - p.homeFrom.f_82479_) * k;
            at[1] = p.homeFrom.f_82480_ + (at[1] - p.homeFrom.f_82480_) * k + Math.sin(Math.PI * k) * 2.0;
            at[2] = p.homeFrom.f_82481_ + (at[2] - p.homeFrom.f_82481_) * k;
        }
        lunge(level, strike, true, at);
        System.arraycopy(at, 0, want, 0, 3);
        // Zeus: by the left shoulder; grabbed and held out ahead of the left hand while he fires; lunging
        if (riding) {
            // under the feet; swooping in, he comes from his place at the left low and from the side (never through the rider's body)
            double[] side = new double[3];
            SoruRules.anchor(feet.f_82479_, feet.f_82480_, feet.f_82481_, p.facing, false, 0.0, side);
            double away = 1.0 - p.grow;
            at[0] = feet.f_82479_ + (side[0] - feet.f_82479_) * away * 1.4;
            at[1] = feet.f_82480_ - SoruRules.rideDrop(p.grow);
            at[2] = feet.f_82481_ + (side[2] - feet.f_82481_) * away * 1.4;
        } else if (holding) {
            held(owner, clock - p.barrage, at);
        } else {
            SoruRules.anchor(feet.f_82479_, feet.f_82480_, feet.f_82481_, p.facing, false, p.zeus == SoruRules.ENRAGED ? 1.0 : 0.0, at);
        }
        lunge(level, strike, false, at);
        System.arraycopy(at, 0, want, 3, 3);
        // Maser Cannon: on either side of Napoleon's blade held out, Prometheus on its right, Zeus on its left
        boolean massing = p.maserAt >= 0 && clock - p.maserAt <= com.hexhaki.piece.soru.MaserRules.END + 20;
        if (!massing) {
            p.maserAt = -1;
        } else {
            Vec3 eye = owner.m_146892_();
            com.hexhaki.piece.soru.MaserRules.homie(eye.f_82479_, eye.f_82480_, eye.f_82481_, yaw, true, clock - p.maserAt, at);
            System.arraycopy(at, 0, want, 0, 3);
            com.hexhaki.piece.soru.MaserRules.homie(eye.f_82479_, eye.f_82480_, eye.f_82481_, yaw, false, clock - p.maserAt, at);
            System.arraycopy(at, 0, want, 3, 3);
        }
        // 5.3.1, Heavenly Feuer Blitz: both off to the storm on an arc and circling in it; after it, both straight home on an arc
        if (p.backAt >= 0 && clock - p.backAt > SoruRules.HEAVEN_HOME) {
            p.backAt = -1;
        }
        boolean blitzing = p.blitzAt >= 0 && p.blitzTo != null;
        boolean backing = p.backAt >= 0;
        if (blitzing) {
            double t = clock - p.blitzAt;
            double f = SoruRules.blitzFlight(t);
            double[] seat = new double[3];
            for (int k = 0; k < 2; k++) {
                SoruRules.blitzSeat(p.blitzTo.f_82479_, p.blitzTo.f_82480_, p.blitzTo.f_82481_, Math.max(0.0, t - SoruRules.BLITZ_FLY), k == 0, seat);
                for (int c = 0; c < 3; c++) {
                    double from = p.placed ? p.blitzFrom[k * 3 + c] : want[k * 3 + c];
                    want[k * 3 + c] = from + (seat[c] - from) * f + (c == 1 ? Math.sin(Math.PI * f) * 3.0 : 0.0);
                }
            }
            double storm = t - SoruRules.BLITZ_FLY;
            if (storm > 0 && ((long) storm) % 11 == 5 && SoruRules.blitzStrength(storm) > 0.4) {
                // Zeus's lightning leaping to Prometheus through the fire
                bolt(p, new Vec3(want[3], want[4], want[5]), new Vec3(want[0], want[1], want[2]), clock * 41L + p.seed);
            }
        } else if (backing) {
            double k = SoruRules.heavenHomeAt(clock - p.backAt);
            for (int c = 0; c < 6; c++) {
                want[c] = p.backFrom[c] + (want[c] - p.backFrom[c]) * k + (c % 3 == 1 ? Math.sin(Math.PI * k) * 1.5 : 0.0);
            }
        }
        System.arraycopy(p.pos, 0, p.prev, 0, 6);
        if (!p.placed || !blitzing && !backing && (!homing && !p.thrown && dist(p.pos, 0, want) > 16.0 || dist(p.pos, 3, want) > 16.0)) {
            System.arraycopy(want, 0, p.pos, 0, 6);
            System.arraycopy(want, 0, p.prev, 0, 6);
            java.util.Arrays.fill(p.vel, 0.0);
            p.placed = true;
        }
        for (int k = 0; k < 6; k++) {
            if (blitzing || backing) {
                p.pos[k] = want[k]; // on their own paths there and back
                p.vel[k] = 0.0;
                if (blitzing && clock - p.blitzAt <= 1 || backing && clock - p.backAt <= 1) {
                    p.prev[k] = want[k];
                }
                continue;
            }
            if (k < 3 && (homing || p.thrown)) {
                // on his way home he follows his own path; thrown, he is drawn in flight (and waits where he left)
                if (homing) {
                    p.pos[k] = want[k];
                    if (clock - p.homeAt <= 1) {
                        p.prev[k] = want[k]; // out of the blast, not streaking there from where he left
                    }
                }
                p.vel[k] = 0.0;
                continue;
            }
            if (k >= 3 && riding && clock - p.rideAt >= SoruRules.RIDE_SWOOP) {
                p.pos[k] = want[k]; // under the rider's feet: carried exactly, however fast they fly
                p.vel[k] = 0.0;
                continue;
            }
            // a spring, near critically damped: stiff while held in the hand, lunging or swooping under the rider, soft as they float
            // after their owner
            boolean quick = massing || (k < 3 ? beaming || rising || strike != null && strike.prometheus
                : holding || riding || strike != null && !strike.prometheus);
            double stiff = quick ? 0.34 : 0.11;
            double damp = quick ? 0.62 : 0.4;
            p.vel[k] += (want[k] - p.pos[k]) * stiff - p.vel[k] * damp;
            p.pos[k] += p.vel[k];
        }
        // the light where each floats (the suns are bright anyway: soru/SoruArt lights only the shaded parts by it)
    }

    static double dist(double[] pos, int o, double[] want) {
        double dx = pos[o] - want[o];
        double dy = pos[o + 1] - want[o + 1];
        double dz = pos[o + 2] - want[o + 2];
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** A striking homie out along the way to its foe (soru/SoruRules.lunge, lungeAt). */
    static void lunge(ClientLevel level, Strike strike, boolean prometheus, double[] at) {
        if (strike == null || strike.prometheus != prometheus) {
            return;
        }
        Vec3 foe = strike.at;
        if (level.m_6815_(strike.foe) instanceof LivingEntity body) {
            foe = body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.6, 0.0);
        }
        double dx = foe.f_82479_ - at[0];
        double dy = foe.f_82480_ - at[1];
        double dz = foe.f_82481_ - at[2];
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1.0E-3) {
            return;
        }
        double out = SoruRules.lunge(l) * SoruRules.lungeAt(clock - strike.born);
        at[0] += dx / l * out;
        at[1] += dy / l * out;
        at[2] += dz / l * out;
    }

    /**
     * Where Zeus is while the right click goes on ({@code t} ticks in): up to the left hand as it reaches for him (soru_point's reach at
     * 4, the grab at 7), then swung out ahead of it and held (soru/SoruRules.HELD_*, as the server's bolts reckon).
     */
    static void held(Player owner, double t, double[] out) {
        Vec3 eye = owner.m_146892_();
        Vec3 look = owner.m_20154_();
        Vec3 flat = new Vec3(look.f_82479_, 0.0, look.f_82481_);
        Vec3 left = flat.m_82556_() < 1.0E-6 ? new Vec3(1, 0, 0) : new Vec3(flat.f_82481_, 0.0, -flat.f_82479_).m_82541_();
        boolean first = firstPerson(owner);
        // before one's own eyes in the view's own frame, in the left hand wherever it looks (soru/SoulArms.HOLDS_ZEUS)
        Vec3 over = first ? look.m_82537_(left).m_82490_(SoruRules.FIRST_UP) : new Vec3(0.0, SoruRules.HELD_UP, 0.0);
        Vec3 out1 = eye.m_82549_(look.m_82490_(first ? SoruRules.FIRST_AHEAD : SoruRules.HELD_AHEAD))
            .m_82549_(left.m_82490_(first ? SoruRules.FIRST_LEFT : SoruRules.HELD_LEFT)).m_82549_(over);
        Vec3 reach = eye.m_82549_(left.m_82490_(0.9)).m_82549_(flat.m_82490_(0.2)).m_82520_(0.0, 0.9, 0.0);
        Vec3 v = t < 8 ? reach : out1;
        out[0] = v.f_82479_;
        out[1] = v.f_82480_;
        out[2] = v.f_82481_;
    }

    /** Whether {@code player} is the one looking through their own eyes. */
    static boolean firstPerson(Player player) {
        Minecraft minecraft = Minecraft.m_91087_();
        return player == minecraft.f_91074_ && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON;
    }

    static double wrap(double degrees) {
        double d = degrees % 360.0;
        if (d >= 180.0) {
            d -= 360.0;
        }
        if (d < -180.0) {
            d += 360.0;
        }
        return d;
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
    private static final Writer STEEL = new Writer();

    /** What Napoleon's blade throws off as it snaps out of his crown, {@code t} ticks after it, the pose in his blade form's own units. */
    public static void snap(PoseStack pose, MultiBufferSource buffers, double t) {
        STEEL.matrix = pose.m_85850_().m_252922_();
        STEEL.buffer = buffers.m_6299_(RenderType.m_269166_());
        com.hexhaki.piece.soru.SoulMotes.snap(STEEL, com.hexhaki.piece.soru.NapoleonRules.FOOT_AT[0], com.hexhaki.piece.soru.NapoleonRules.FOOT_AT[1],
            com.hexhaki.piece.soru.NapoleonRules.TIP_AT[0], com.hexhaki.piece.soru.NapoleonRules.TIP_AT[1], t, 5);
    }
    static final double[] MOUTH = new double[6];
    static final double[] SCENE = new double[2];

    /** The fire's aim: from Prometheus's mouth onto where his owner looks (straight). */
    static final class Aimer implements UoFire.Aim {
        final double[] now = new double[9];

        @Override
        public void at(double ago, double[] out) {
            System.arraycopy(this.now, 0, out, 0, 9);
        }
    }

    static final Aimer AIM = new Aimer();

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || PAIRS.isEmpty() && POCUSES.isEmpty() && FLIGHTS.isEmpty()
            && SPITS.isEmpty() && THROWS.isEmpty() && BOOMS.isEmpty() && GIFTS.isEmpty()) {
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
            for (Map.Entry<Integer, Pair> e : PAIRS.entrySet()) {
                if (level.m_6815_(e.getKey()) instanceof Player owner && owner.m_20182_().m_82554_(cam) < FAR) {
                    draw(level, owner, e.getValue(), cam, partial, null, null);
                }
            }
            for (Map.Entry<Integer, Pocus> e : POCUSES.entrySet()) {
                strand(minecraft, level, e.getKey(), e.getValue(), cam, partial);
            }
            for (Flight f : FLIGHTS) {
                if (level.m_6815_(f.user) instanceof Player user) {
                    Vec3 to = user.m_20318_(partial).m_82520_(0.0, user.m_20206_() * 0.6, 0.0);
                    double u = (clock - f.born + partial) / f.ticks;
                    SoruArt.soulFlight(SINK, f.from.f_82479_ - cam.f_82479_, f.from.f_82480_ - cam.f_82480_, f.from.f_82481_ - cam.f_82481_,
                        to.f_82479_ - cam.f_82479_, to.f_82480_ - cam.f_82480_, to.f_82481_ - cam.f_82481_, u, clock + partial, f.seed);
                }
            }
            for (Gift g : GIFTS) {
                SoruArt.soulFlight(SINK, g.from.f_82479_ - cam.f_82479_, g.from.f_82480_ - cam.f_82480_, g.from.f_82481_ - cam.f_82481_,
                    g.to.f_82479_ - cam.f_82479_, g.to.f_82480_ - cam.f_82480_, g.to.f_82481_ - cam.f_82481_, (clock - g.born + partial) / g.ticks,
                    clock + partial, g.seed);
            }
            for (Spit s : SPITS) {
                double age = clock - s.born + partial;
                if (age < SPIT_TICKS) {
                    double u = age / SPIT_TICKS;
                    Vec3 v = s.to.m_82546_(s.from);
                    Vec3 at = s.from.m_82549_(v.m_82490_(u));
                    Vec3 tail = s.from.m_82549_(v.m_82490_(Math.max(0.0, u - 0.5)));
                    SoulMotes.along(SINK, at.f_82479_ - cam.f_82479_, at.f_82480_ - cam.f_82480_, at.f_82481_ - cam.f_82481_, tail.f_82479_ - cam.f_82479_, tail.f_82480_ - cam.f_82480_,
                        tail.f_82481_ - cam.f_82481_, 0.45, 0.12, SoulMotes.GOLD, SoulMotes.EMBER, 18, age, 1.0, s.seed);
                    UoFire.fireball(SINK, at.f_82479_ - cam.f_82479_, at.f_82480_ - cam.f_82480_, at.f_82481_ - cam.f_82481_, v.f_82479_,
                        v.f_82480_, v.f_82481_, 0.35, age, v.m_82553_() * u, false, s.seed);
                } else {
                    UoFire.explosion(SINK, s.to.f_82479_ - cam.f_82479_, s.to.f_82480_ - cam.f_82480_, s.to.f_82481_ - cam.f_82481_, 1.0,
                        age - SPIT_TICKS, s.seed);
                    SoulMotes.burst(SINK, s.to.f_82479_ - cam.f_82479_, s.to.f_82480_ - cam.f_82480_, s.to.f_82481_ - cam.f_82481_, 1.6, age - SPIT_TICKS, UoFire.BURST_LIFE, SoulMotes.GOLD,
                        SoulMotes.EMBER, 26, s.seed);
                }
            }
            for (Throw t : THROWS) {
                if (t.from.m_82554_(cam) < FAR * 1.5 || t.to.m_82554_(cam) < FAR * 1.5) {
                    sunFlight(t, cam, partial, null, null);
                }
            }
            for (Storm t : STORMS) {
                if (t.at.m_82554_(cam) < FAR * 2.0) {
                    double storm = clock - t.born + partial - SoruRules.BLITZ_FLY;
                    SoruArt.firestorm(SINK, t.at.f_82479_ - cam.f_82479_, t.at.f_82480_ - cam.f_82480_, t.at.f_82481_ - cam.f_82481_,
                        SoruRules.BLITZ_RADIUS, SoruRules.BLITZ_TALL, storm, SoruRules.blitzStrength(storm), t.seed);
                }
            }
            for (Burst b : BURSTS) {
                if (b.at.m_82554_(cam) < FAR * 2.0) {
                    UoFire.explosion(SINK, b.at.f_82479_ - cam.f_82479_, b.at.f_82480_ - cam.f_82480_, b.at.f_82481_ - cam.f_82481_, 1.3,
                        clock - b.born + partial, b.seed);
                    SoulMotes.burst(SINK, b.at.f_82479_ - cam.f_82479_, b.at.f_82480_ - cam.f_82480_, b.at.f_82481_ - cam.f_82481_, 2.4, clock - b.born + partial, UoFire.BURST_LIFE,
                        SoulMotes.VOLT, SoulMotes.GOLD, 30, b.seed);
                }
            }
            for (Zap z : ZAPS) {
                SoulMotes.burst(SINK, z.at.f_82479_ - cam.f_82479_, z.at.f_82480_ - cam.f_82480_, z.at.f_82481_ - cam.f_82481_, 1.7, clock - z.born + partial, ZAP, SoulMotes.VOLT, SoulMotes.DEEP, 26,
                    z.seed);
                SoulMotes.arcs(SINK, z.at.f_82479_ - cam.f_82479_, z.at.f_82480_ - cam.f_82480_, z.at.f_82481_ - cam.f_82481_, 0.8, 4, clock + partial,
                    1.0 - (clock - z.born + partial) / ZAP, z.seed);
            }
            for (Boom b : BOOMS) {
                if (b.at.m_82554_(cam) < FAR * 2.0) {
                    UoFire.bomb(SINK, b.at.f_82479_ - cam.f_82479_, b.at.f_82480_ - cam.f_82480_, b.at.f_82481_ - cam.f_82481_, b.size,
                        clock - b.born + partial, b.seed);
                    SoulMotes.burst(SINK, b.at.f_82479_ - cam.f_82479_, b.at.f_82480_ - cam.f_82480_ + 1.0, b.at.f_82481_ - cam.f_82481_, b.size * 1.3, clock - b.born + partial,
                        UoFire.BOMB_LIFE, SoulMotes.GOLD, SoulMotes.EMBER, 80, b.seed);
                    if (clock - b.born >= 2) {
                        SoruArt.burningGround(SINK, b.at.f_82479_ - cam.f_82479_, b.at.f_82480_ - cam.f_82480_, b.at.f_82481_ - cam.f_82481_,
                            SoruRules.HEAVEN_BURN_RADIUS, clock - b.born + partial, SoruRules.HEAVEN_BURN, b.seed, b.floor);
                    }
                }
            }
            buffers.m_109912_(type);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "SoruFx.stage");
            buffers.m_109912_(type);
            PAIRS.clear(); // the homies never stop the game
            POCUSES.clear();
            FLIGHTS.clear();
            GIFTS.clear();
            SPITS.clear();
            THROWS.clear();
            BOOMS.clear();
            STORMS.clear();
            BURSTS.clear();
            ZAPS.clear();
        }
    }

    /** The homies themselves, among the world's other bodies and lit as they are; what they breathe, shed and throw comes after the
     * particles ({@link #stage}). */
    @SubscribeEvent
    public static void bodies(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || PAIRS.isEmpty() && THROWS.isEmpty()) {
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
        try {
            for (Map.Entry<Integer, Pair> e : PAIRS.entrySet()) {
                if (level.m_6815_(e.getKey()) instanceof Player owner && owner.m_20182_().m_82554_(cam) < FAR) {
                    draw(level, owner, e.getValue(), cam, partial, pose, buffers);
                }
            }
            for (Throw t : THROWS) {
                if (t.from.m_82554_(cam) < FAR * 1.5 || t.to.m_82554_(cam) < FAR * 1.5) {
                    sunFlight(t, cam, partial, pose, buffers);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "SoruFx.bodies");
            PAIRS.clear(); // the homies never stop the game
            THROWS.clear();
        }
    }

    /** The world's light where a homie is, as its model is lit by it. */
    static int packed(ClientLevel level, SoruArt.Pose pose, Vec3 cam) {
        return LevelRenderer.m_109541_(level, BlockPos.m_274561_(pose.x + cam.f_82479_, pose.y + cam.f_82480_, pose.z + cam.f_82481_));
    }

    /** One owner's pair: the two of them (into {@code bodies}), or, without it, what they shed and Prometheus's fire. */
    static void draw(ClientLevel level, Player owner, Pair p, Vec3 cam, float partial, PoseStack stack, MultiBufferSource bodies) {
        double shown = p.shownPrev + (p.shown - p.shownPrev) * partial;
        if (shown <= 0.01) {
            return;
        }
        double age = clock + partial + p.seed * 53;
        boolean calm = p.prometheus == SoruRules.CALM && p.zeus == SoruRules.CALM && p.beamOn < 0 && p.barrage < 0 && p.strike == null
            && p.heavenAt < 0 && p.homeAt < 0 && p.grow <= 0.0 && p.blitzAt < 0 && p.backAt < 0;
        boolean rising = p.heavenAt >= 0 && !p.thrown;
        int scene = calm ? SoruArt.scene(age, p.seed, SCENE) : SoruArt.REST;
        boolean beaming = p.beamOn >= 0;
        for (int k = 0; k < 2; k++) {
            boolean prometheus = k == 0;
            int o = k * 3;
            if (prometheus && p.thrown) {
                continue; // hurled: drawn in flight (sunFlight)
            }
            boolean angry = (prometheus ? p.prometheus : p.zeus) == SoruRules.ENRAGED;
            SoruArt.Pose pose = new SoruArt.Pose();
            pose.x = p.prev[o] + (p.pos[o] - p.prev[o]) * partial - cam.f_82479_;
            pose.y = p.prev[o + 1] + (p.pos[o + 1] - p.prev[o + 1]) * partial - cam.f_82480_;
            pose.z = p.prev[o + 2] + (p.pos[o + 2] - p.prev[o + 2]) * partial - cam.f_82481_;
            pose.age = age;
            pose.seed = p.seed;
            pose.yaw = p.facing;
            pose.alpha = shown;
            boolean held = !prometheus && p.barrage >= 0;
            // 5.3.3: Zeus ridden keeps his ride size in his storm (swollen more, he would rise into the rider's feet)
            double swell = prometheus && rising ? SoruRules.heavenSwell(clock - p.heavenAt + partial)
                : angry && (prometheus || p.grow <= 0.0) ? SoruRules.ENRAGED_GROWTH : 1.0;
            pose.scale = (prometheus ? SoruRules.PROMETHEUS_SCALE : SoruRules.ZEUS_SCALE) * swell
                * (held ? (firstPerson(owner) ? SoruRules.FIRST_SCALE : SoruRules.HELD_SCALE) : p.maserAt >= 0 ? com.hexhaki.piece.soru.MaserRules.DRAWN : 1.0)
                * (0.6 + 0.4 * shown);
            long changed = prometheus ? p.prometheusAt : p.zeusAt;
            double since = clock - changed + partial;
            pose.pop = since < 8.0 ? 1.0 - since / 8.0 : 0.0;
            SoruArt.idle(pose, prometheus, age);
            if (scene != SoruArt.REST) {
                SoruArt.act(pose, prometheus, scene, SCENE[0], SCENE[1]);
            }
            double grow = p.growPrev + (p.grow - p.growPrev) * partial;
            if (!prometheus && grow > 0.0) {
                // 5.3.0, ridden: swollen, facing the way the rider faces, leaning into the flight, banking into turns, squashed and
                // stretched as they drop and climb, his cloud never still (its shape animated continuously)
                pose.scale *= SoruRules.rideScale(grow);
                pose.pitch = (p.leanPrev + (p.lean - p.leanPrev) * partial) * grow;
                pose.roll = (p.bankPrev + (p.bank - p.bankPrev) * partial) * grow;
                pose.squash = pose.squash * (1.0 - grow) + (p.squashPrev + (p.squash - p.squashPrev) * partial) * grow
                    + 0.05 * Math.sin(age * 0.21) * grow;
                double speed = Math.sqrt(p.vx * p.vx + p.vy * p.vy + p.vz * p.vz);
                pose.jiggle = Math.max(pose.jiggle, (0.5 + Math.min(0.5, speed * 1.2)) * grow);
                pose.gazeX = 0.0;
                pose.gazeY = 0.3 * grow;
                if (bodies == null && p.riding && speed > 0.08) {
                    SoruArt.cloudWake(SINK, pose.x, pose.y, pose.z, p.vx, p.vy, p.vz, pose.scale, age, p.seed);
                }
            }
            // a homie at work looks where it works
            Vec3 target = null;
            if (prometheus && (beaming || rising)) {
                target = aimed(level, owner, partial);
            } else if (held) {
                target = owner.m_20299_(partial).m_82549_(owner.m_20252_(partial).m_82490_(20.0));
            } else if (p.strike != null && p.strike.prometheus == prometheus) {
                target = level.m_6815_(p.strike.foe) instanceof LivingEntity body ? body.m_20318_(partial).m_82520_(0.0, body.m_20206_() * 0.6, 0.0)
                    : p.strike.at;
            } else if (p.maserAt >= 0) {
                // his face to Napoleon's blade, to where on it he blasts
                double[] hilt = new double[3];
                double[] front = new double[3];
                MaserFx.blade(owner, partial, hilt, front);
                com.hexhaki.piece.soru.MaserRules.along(hilt, front, com.hexhaki.piece.soru.MaserMesh.struck(prometheus, clock - p.maserAt + partial), MOUTH);
                target = new Vec3(MOUTH[0], MOUTH[1], MOUTH[2]);
            }
            if (target != null) {
                double tx = target.f_82479_ - cam.f_82479_ - pose.x;
                double ty = target.f_82480_ - cam.f_82480_ - pose.y;
                double tz = target.f_82481_ - cam.f_82481_ - pose.z;
                double flat = Math.sqrt(tx * tx + tz * tz);
                pose.yaw = Math.toDegrees(Math.atan2(-tx, tz));
                pose.pitch = Math.max(-50.0, Math.min(50.0, Math.toDegrees(Math.atan2(-ty, flat))));
                pose.gazeX = 0.0;
                pose.gazeY = 0.0;
                pose.flare = 1.0;
                pose.fury = 1.0;
                pose.glare = 1.0;
                // its mouth is wide open for what comes out of it
                pose.roar = prometheus && beaming || held || p.strike != null && p.strike.prometheus == prometheus ? 1.0
                    : p.maserAt >= 0 ? com.hexhaki.piece.soru.MaserRules.fed(clock - p.maserAt + partial) : 0.0;
                pose.roarAt = age;
            }
            if (p.blitzAt >= 0 && p.blitzTo != null) {
                // 5.3.1: in the storm, grown and wild, both looking back at their owner (Zeus down over the funnel)
                double t = clock - p.blitzAt + partial;
                double f = SoruRules.blitzFlight(t);
                double strength = SoruRules.blitzStrength(t - SoruRules.BLITZ_FLY);
                pose.scale *= 1.0 + (SoruRules.BLITZ_GROW - 1.0) * f;
                Vec3 eye = owner.m_20299_(partial);
                double tx = eye.f_82479_ - cam.f_82479_ - pose.x;
                double tz = eye.f_82481_ - cam.f_82481_ - pose.z;
                pose.yaw = Math.toDegrees(Math.atan2(-tx, tz));
                pose.pitch = prometheus ? 0.0 : 25.0;
                pose.fury = 1.0;
                pose.flare = 1.0;
                pose.laugh = strength;
                pose.laughAt = t;
                if (bodies == null && prometheus) {
                    SoruArt.sunAura(SINK, pose.x, pose.y, pose.z, pose.yaw, pose.pitch, pose.scale * SUN_BODY, 0.5 + 0.5 * strength, pose.age,
                        p.seed);
                }
            }
            String form = prometheus ? angry ? HomieRig.PROMETHEUS_ENRAGED : HomieRig.PROMETHEUS_CALM
                : angry ? HomieRig.ZEUS_ENRAGED : HomieRig.ZEUS_CALM;
            if (bodies != null) {
                HomieDraw.draw(stack, bodies, form, pose, packed(level, pose, cam));
                continue;
            }
            if (prometheus && rising) {
                double t = clock - p.heavenAt + partial;
                SoruArt.sunAura(SINK, pose.x, pose.y, pose.z, pose.yaw, pose.pitch, pose.scale * SUN_BODY, Math.min(1.0, t / SoruRules.HEAVEN_RISE),
                    pose.age, p.seed);
            }
            HomieRig rig = HomieDraw.rig();
            if (rig == null) {
                continue;
            }
            SoruArt.mouth(rig.form(form), pose, MOUTH);
            p.mouth[o] = MOUTH[0] + cam.f_82479_;
            p.mouth[o + 1] = MOUTH[1] + cam.f_82480_;
            p.mouth[o + 2] = MOUTH[2] + cam.f_82481_;
            p.mouthed = true;
            if (prometheus && beaming) {
                fire(level, owner, p, target, cam, partial);
            }
        }
    }

    /** Prometheus's body's radius in his own model's units (his disc and the inner flames: the sun's fire starts there). */
    static final double SUN_BODY = 1.9;

    /**
     * 5.2.9: Prometheus hurled as the sun (soru/SoruRules.heavenAlong, heavenBow): his attack model at its full swell, facing the way he
     * flies, wrapped in the sun's fire, a great tail of the Dragon's fire streaming behind him.
     */
    static void sunFlight(Throw t, Vec3 cam, float partial, PoseStack stack, MultiBufferSource bodies) {
        double u = (clock - t.born + partial) / t.ticks;
        if (u > 1.0) {
            return;
        }
        double distance = t.to.m_82554_(t.from);
        double a = SoruRules.heavenAlong(u);
        double a2 = SoruRules.heavenAlong(Math.min(1.0, u + 0.05));
        double lift = SoruRules.heavenBow(u, distance);
        double lift2 = SoruRules.heavenBow(Math.min(1.0, u + 0.05), distance);
        Vec3 d = t.to.m_82546_(t.from);
        double x = t.from.f_82479_ + d.f_82479_ * a;
        double y = t.from.f_82480_ + d.f_82480_ * a + lift;
        double z = t.from.f_82481_ + d.f_82481_ * a;
        double vx = d.f_82479_ * (a2 - a);
        double vy = d.f_82480_ * (a2 - a) + lift2 - lift;
        double vz = d.f_82481_ * (a2 - a);
        double vl = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (vl < 1.0E-6) {
            vx = d.f_82479_;
            vy = d.f_82480_;
            vz = d.f_82481_;
            vl = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
        }
        double ux = vx / vl;
        double uy = vy / vl;
        double uz = vz / vl;
        double scale = SoruRules.PROMETHEUS_SCALE * SoruRules.heavenSwell(SoruRules.HEAVEN_RISE + 1);
        double radius = scale * SUN_BODY;
        double age = clock + partial;
        double ex = x - cam.f_82479_;
        double ey = y - cam.f_82480_;
        double ez = z - cam.f_82481_;
        // the comet's tail streaming back off his rim (he is its head)
        if (bodies == null) {
            SoruArt.sunTrail(SINK, ex, ey, ez, ux, uy, uz, radius, distance * a, age, t.seed);
        }
        SoruArt.Pose pose = new SoruArt.Pose();
        pose.x = ex;
        pose.y = ey;
        pose.z = ez;
        pose.age = age;
        pose.seed = t.seed;
        pose.scale = scale;
        pose.yaw = Math.toDegrees(Math.atan2(-ux, uz));
        pose.pitch = Math.max(-60.0, Math.min(60.0, Math.toDegrees(Math.atan2(-uy, Math.sqrt(ux * ux + uz * uz)))));
        pose.fury = 1.0;
        pose.flare = 1.0;
        pose.laugh = 1.0;
        pose.laughAt = age;
        if (bodies != null) {
            HomieDraw.draw(stack, bodies, HomieRig.PROMETHEUS_ENRAGED, pose, HomieDraw.FULL);
            return;
        }
        SoruArt.sunAura(SINK, ex, ey, ez, pose.yaw, pose.pitch, radius, 1.0, age, t.seed);
    }

    /** The homie's own strike, the tick it lands (its mouth as last drawn): Prometheus spits fire, Zeus throws a bolt. */
    static void strike(ClientLevel level, Pair p, Strike s) {
        Vec3 target = s.at;
        if (level.m_6815_(s.foe) instanceof LivingEntity body) {
            target = body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.6, 0.0);
        }
        int o = s.prometheus ? 0 : 3;
        Vec3 from = p.mouthed ? new Vec3(p.mouth[o], p.mouth[o + 1], p.mouth[o + 2]) : new Vec3(p.pos[o], p.pos[o + 1], p.pos[o + 2]);
        if (s.prometheus) {
            if (SPITS.size() < 16) {
                SPITS.add(new Spit(from, target, clock, (int) (clock * 13)));
            }
        } else {
            bolt(p, from, target, clock * 17L + s.foe);
        }
    }

    /** Where the owner aims: the first block along the look within the fire's reach (or its end). */
    static Vec3 aimed(ClientLevel level, Player owner, float partial) {
        Vec3 eye = owner.m_20299_(partial);
        Vec3 to = eye.m_82549_(owner.m_20252_(partial).m_82490_(SoruRules.BEAM_RANGE + 4.0));
        BlockHitResult wall = Hulls.clip(level, eye, to, owner);
        return wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_() : to;
    }

    /** Prometheus's beam (the Dragon fruit's fire beam) out of his mouth onto the aim, as far as the first wall. */
    static void fire(ClientLevel level, Player owner, Pair p, Vec3 target, Vec3 cam, float partial) {
        double age = clock - p.beamOn + partial - 6.0; // the fire leaves his mouth as the swipe ends (the server's first burn)
        if (age < 0.0 || target == null) {
            return;
        }
        double life = p.beamOff >= 0 ? p.beamOff - p.beamOn - 6.0 + 3.0 : SoruRules.BEAM_MAX + 6.0;
        double mx = MOUTH[0] + cam.f_82479_;
        double my = MOUTH[1] + cam.f_82480_;
        double mz = MOUTH[2] + cam.f_82481_;
        double dx = target.f_82479_ - mx;
        double dy = target.f_82480_ - my;
        double dz = target.f_82481_ - mz;
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1.0E-3) {
            return;
        }
        Vec3 from = new Vec3(mx, my, mz);
        Vec3 way = new Vec3(dx / l, dy / l, dz / l);
        double reach = SoruRules.BEAM_RANGE;
        BlockHitResult wall = Hulls.clip(level, from, from.m_82549_(way.m_82490_(reach)), owner);
        if (wall.m_6662_() == HitResult.Type.BLOCK) {
            reach = Math.max(1.5, wall.m_82450_().m_82554_(from));
        }
        AIM.now[0] = MOUTH[0];
        AIM.now[1] = MOUTH[1];
        AIM.now[2] = MOUTH[2];
        AIM.now[3] = way.f_82479_;
        AIM.now[4] = way.f_82480_;
        AIM.now[5] = way.f_82481_;
        AIM.now[6] = way.f_82479_;
        AIM.now[7] = way.f_82480_;
        AIM.now[8] = way.f_82481_;
        UoFire.fireBeam(SINK, AIM, age, life, 1.1, reach, owner.m_19879_());
        SoulMotes.beam(SINK, MOUTH[0], MOUTH[1], MOUTH[2], way.f_82479_, way.f_82480_, way.f_82481_, reach, age, life, owner.m_19879_());
    }

    /**
     * Soul Pocus as seen: the soul pulled out of the body toward the user's hand (soru/SoruArt.soulStrand), stretching as they back away;
     * when it slips back, the strand running back into the body.
     */
    static void strand(Minecraft minecraft, ClientLevel level, int userId, Pocus p, Vec3 cam, float partial) {
        if (p.pullAt < 0 && p.snapAt < 0 || !(level.m_6815_(userId) instanceof Player user)
            || !(level.m_6815_(p.target) instanceof LivingEntity body)) {
            return;
        }
        double pull;
        if (p.snapAt >= 0) {
            double back = (clock - p.snapAt + partial) / 6.0;
            if (back >= 1.0) {
                return;
            }
            pull = p.pulledAtSnap * (1.0 - back);
        } else {
            pull = Math.min(1.0, (clock - p.pullAt + partial) / p.pull);
        }
        Vec3 chest = body.m_20318_(partial).m_82520_(0.0, body.m_20206_() * 0.72, 0.0);
        Vec3 hand = hand(minecraft, user, partial);
        double reach = p.snapAt >= 0 ? 1.0 - (clock - p.snapAt + partial) / 6.0 : 1.0;
        Vec3 tip = chest.m_82549_(hand.m_82546_(chest).m_82490_(Math.max(0.05, reach)));
        SoruArt.soulStrand(SINK, chest.f_82479_ - cam.f_82479_, chest.f_82480_ - cam.f_82480_, chest.f_82481_ - cam.f_82481_,
            tip.f_82479_ - cam.f_82479_, tip.f_82480_ - cam.f_82480_, tip.f_82481_ - cam.f_82481_, pull, clock + partial, p.target);
    }

    /** The user's right hand (held out, as soru_pull holds it): in first person under the right of the view. */
    static Vec3 hand(Minecraft minecraft, Player user, float partial) {
        Vec3 eye = user.m_20299_(partial);
        Vec3 look = user.m_20252_(partial);
        Vec3 flat = new Vec3(look.f_82479_, 0.0, look.f_82481_);
        Vec3 right = flat.m_82556_() < 1.0E-6 ? new Vec3(-1, 0, 0) : new Vec3(-flat.f_82481_, 0.0, flat.f_82479_).m_82541_();
        if (firstPerson(user)) {
            return eye.m_82549_(look.m_82490_(0.75)).m_82549_(right.m_82490_(0.3)).m_82520_(0.0, -0.25, 0.0);
        }
        return eye.m_82549_(flat.m_82541_().m_82490_(0.75)).m_82549_(right.m_82490_(0.33)).m_82520_(0.0, -0.3, 0.0);
    }
}
