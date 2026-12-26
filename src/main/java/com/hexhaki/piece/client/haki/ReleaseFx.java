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
package com.hexhaki.piece.client.haki;

import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.fx.ClashCamera;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.haki.GustArt;
import com.hexhaki.piece.haki.GustRules;
import com.hexhaki.piece.haki.HakiColour;
import com.hexhaki.piece.haki.ReleaseArt;
import com.hexhaki.piece.haki.ReleaseRules;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.ConquerorAura;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A held Conqueror's release, drawn for everybody near (haki/ReleaseArt has the shapes, haki/ReleaseRules their times): while G is held the
 * ground's own stones break loose and hang trembling round whoever holds it ({@link ConquerorAura#CHARGE} to
 * {@link ConquerorAura#CHARGE_END}); let go ({@link ConquerorAura#BURST}), all of it is drawn in and goes off, the dust rolling after
 * it. A charge given up lets the stones sink back. The view trembles with it: narrowed as the charge fills and thrown open as it goes off
 * (one's own), shaken as the front passes (everybody's), all within the player's own camera settings; one's own full release is
 * filmed instead (ReleaseCamera). The day goes dark with it (ReleaseSky). Its lightning and its sounds are the release's own (HakiStorm,
 * ConquerorChargeSound), and nothing else is drawn of it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ReleaseFx {
    /** Further off than this (blocks) neither is drawn. */
    static final double FAR = 128.0;
    /** Stones given up on sink back into the ground in so many ticks. */
    static final int SINKS = 14;
    /** A charge nobody ended (its word lost) is let go after so long (ticks). */
    static final int MOST = 1200;
    /** A charge being held darkens the day this far round it (blocks). */
    static final double GATHERS = 20.0;
    /** The colour of stones where the ground has none of its own. */
    static final int STONE = 0x707070;
    private static final Map<Integer, Charge> CHARGES = ClientMemory.of(new HashMap<>());
    private static final List<Burst> BURSTS = ClientMemory.of(new ArrayList<>());
    private static long clock;

    /** One charge being held: since when, how fast it fills, the ground under it; {@code over}: when it was given up (-1: held still). */
    static final class Charge {
        final long since;
        final double fills;
        final int seed;
        int[] ground = {STONE};
        double floor;
        boolean grounded;
        long over = -1L;

        Charge(long since, double fills, int seed) {
            this.since = since;
            this.fills = fills;
            this.seed = seed;
        }

        double fill(double now) {
            double held = ReleaseRules.fill((this.over < 0L ? now : this.over) - this.since, this.fills);
            return this.over < 0L ? held : held * Math.max(0.0, 1.0 - (now - this.over) / SINKS);
        }
    }

    /** One going off: where (the feet, the ground under them), its radius and charge, how the stones hung as it was let go. */
    private record Burst(int user, Vec3 at, double floor, boolean grounded, double radius, double power, double fill, double hung, int rgb, int core,
                         int[] ground, int seed, int life, long born) {
        /** Where its scene is at {@code now}. */
        double scene(double now) {
            return ReleaseRules.scene(now - this.born);
        }
    }

    private ReleaseFx() {
    }

    static long clock() {
        return clock;
    }

    /** How far the day has gone dark for somebody looking from {@code eye}: the most any charge or release near makes it (0: not at all). */
    static double dark(Vec3 eye, double partial) {
        if (CHARGES.isEmpty() && BURSTS.isEmpty()) {
            return 0.0;
        }
        double now = clock + partial;
        double dark = 0.0;
        Minecraft minecraft = Minecraft.m_91087_();
        for (Map.Entry<Integer, Charge> e : CHARGES.entrySet()) {
            Entity user = minecraft.f_91073_ == null ? null : minecraft.f_91073_.m_6815_(e.getKey());
            if (user != null) {
                dark = Math.max(dark, ReleaseRules.gloom(e.getValue().fill(now)) * ReleaseRules.dims(user.m_20182_().m_82554_(eye), GATHERS));
            }
        }
        for (Burst b : BURSTS) {
            dark = Math.max(dark, ReleaseRules.dusk(b.scene(now), b.power()) * ReleaseRules.dims(b.at().m_82554_(eye), b.radius() + 12.0));
        }
        return dark;
    }

    private static int seed(int user) {
        return (user * 7919) & 0xFFFF;
    }

    /** ConquerorSparksClient: {@code m}'s user began to charge, or its charge is over. */
    static void charge(S2CUoFx m) {
        if (m.kind() == ConquerorAura.CHARGE) {
            CHARGES.put(m.user(), new Charge(clock, m.size(), seed(m.user())));
            return;
        }
        Charge c = CHARGES.get(m.user());
        if (c != null && c.over < 0L) {
            c.over = clock; // let go of with nothing let out (a release has taken it already)
        }
    }

    /** ConquerorSparksClient: a release goes off. */
    static void burst(ClientLevel level, Entity user, S2CUoFx m) {
        Charge c = CHARGES.remove(m.user());
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        double power = m.by();
        double fill = c == null ? 0.25 + 0.75 * power : Math.max(0.25, c.fill(clock));
        double hung = c == null ? 0.0 : clock - c.since;
        int rgb = HakiBolts.colorOf(user);
        if (user != null && user == Minecraft.m_91087_().f_91074_) {
            ReleaseCamera.begin(user, at, m.bx(), power, clock);
        }
        BURSTS.add(new Burst(m.user(), at, m.ax(), m.ay() > 0.0F, m.bx(), power, fill, hung, rgb, HakiColour.bodyFor(rgb),
            ground(level, at.m_82520_(0.0, m.ax(), 0.0)), seed(m.user()), Math.max(1, m.ticks()), clock));
    }

    /** The colours of the ground about {@code at} (on it): what lies on top at four places round it, and what is under that. */
    static int[] ground(ClientLevel level, Vec3 at) {
        int[] out = new int[8];
        int n = 0;
        for (int k = 0; k < 4; k++) {
            double x = at.f_82479_ + (k < 2 ? 0.0 : k == 2 ? 2.0 : -2.0);
            double z = at.f_82481_ + (k < 2 ? k * 2.0 : -1.0);
            for (int down = 0; down < 2; down++) {
                BlockPos pos = new BlockPos((int) Math.floor(x), (int) Math.floor(at.f_82480_ - 0.2) - down, (int) Math.floor(z));
                BlockState state = level.m_8055_(pos);
                int c = state.m_60795_() || !state.m_60819_().m_76178_() ? 0 : com.hexhaki.piece.client.fx.GroundTone.of(level, pos,
                    new BlockPos(pos.m_123341_(), pos.m_123342_() + down, pos.m_123343_()));
                if (c != 0) {
                    out[n++] = c;
                }
            }
        }
        return n == 0 ? new int[] {STONE} : java.util.Arrays.copyOf(out, n);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.m_91087_().m_91104_()) {
            return;
        }
        clock++;
        BURSTS.removeIf(b -> clock - b.born() > b.life());
        if (CHARGES.isEmpty()) {
            return;
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            CHARGES.clear();
            return;
        }
        for (Iterator<Map.Entry<Integer, Charge>> it = CHARGES.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Integer, Charge> e = it.next();
            Charge c = e.getValue();
            long held = clock - c.since;
            Entity user = level.m_6815_(e.getKey());
            if (user == null || held > MOST || c.over >= 0L && clock - c.over > SINKS) {
                it.remove();
            } else if (held == ReleaseRules.STIRS || held > ReleaseRules.STIRS && held % 10 == 0) {
                under(level, user, c);
            }
        }
    }

    /** The ground under {@code user}: how far down, and its colours. */
    private static void under(ClientLevel level, Entity user, Charge c) {
        Vec3 feet = user.m_20182_();
        for (int down = 0; down <= (int) GustRules.GROUND_DEPTH; down++) {
            BlockPos pos = new BlockPos((int) Math.floor(feet.f_82479_), (int) Math.floor(feet.f_82480_ - 0.05) - down, (int) Math.floor(feet.f_82481_));
            BlockState state = level.m_8055_(pos);
            if (!state.m_60795_() && state.m_60819_().m_76178_()) {
                c.grounded = true;
                c.floor = down == 0 ? 0.0 : Math.floor(feet.f_82480_ - 0.05) - down + 1.0 - feet.f_82480_;
                c.ground = ground(level, feet.m_82520_(0.0, c.floor, 0.0));
                return;
            }
        }
        c.grounded = false;
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || CHARGES.isEmpty() && BURSTS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        GustFx.SINK.buffer = buffers.m_6299_(type);
        GustFx.SINK.matrix = event.getPoseStack().m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        double now = clock + partial;
        try {
            for (Map.Entry<Integer, Charge> e : CHARGES.entrySet()) {
                Entity user = level.m_6815_(e.getKey());
                Charge c = e.getValue();
                double fill = c.fill(now);
                if (user == null || fill <= 0.0) {
                    continue;
                }
                Vec3 at = user.m_20318_(partial).m_82546_(cam);
                if (at.m_82556_() < FAR * FAR) {
                    ReleaseArt.gather(GustFx.SINK, at.f_82479_, at.f_82480_ + c.floor, at.f_82481_, 0.62 * user.m_20206_() - c.floor, fill, now - c.since,
                        HakiBolts.colorOf(user), c.ground, c.grounded, c.seed);
                }
            }
            for (Burst b : BURSTS) {
                Vec3 at = b.at().m_82546_(cam);
                if (at.m_82556_() > FAR * FAR) {
                    continue;
                }
                double age = b.scene(now);
                double floor = at.f_82480_ + b.floor();
                ReleaseArt.burst(GustFx.SINK, at.f_82479_, floor, at.f_82481_, 1.15 - b.floor(), age, b.radius(), b.power(), b.fill(), b.hung(), b.rgb(),
                    b.core(), b.ground(), b.grounded(), b.seed());
                if (b.grounded()) {
                    GustArt.releaseDust(GustFx.SINK, at.f_82479_, floor, at.f_82481_, b.radius(), b.power(), age - ReleaseRules.DRAWN, b.seed());
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ReleaseFx.stage");
            CHARGES.clear(); // a look never stops the game
            BURSTS.clear();
        }
        buffers.m_109912_(type);
        GustFx.SINK.buffer = null;
    }

    /** The view shaken: a tremor under one's own charge, a blow as a front passes. */
    @SubscribeEvent
    public static void shake(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (CHARGES.isEmpty() && BURSTS.isEmpty() || minecraft.f_91074_ == null || ReleaseCamera.filming()) {
            return;
        }
        sway(event, 1.0);
    }

    /** The view swayed by every charge and front felt where one stands, {@code share} of it. */
    static void sway(ViewportEvent.ComputeCameraAngles event, double share) {
        Minecraft minecraft = Minecraft.m_91087_();
        double now = clock + event.getPartialTick();
        Charge own = CHARGES.get(minecraft.f_91074_.m_19879_());
        double amp = own == null ? 0.0 : ReleaseRules.tremor(own.fill(now));
        for (Burst b : BURSTS) {
            amp += ReleaseRules.shake(b.scene(now), minecraft.f_91074_.m_20182_().m_82554_(b.at()), b.radius(), b.power());
        }
        amp *= share * ClashCamera.intensity();
        if (amp > 0.004) {
            event.setPitch((float) (event.getPitch() + amp * 0.55 * Math.sin(now * 2.7)));
            event.setYaw((float) (event.getYaw() + amp * 0.4 * Math.sin(now * 2.1 + 1.3)));
            event.setRoll((float) (event.getRoll() + amp * Math.sin(now * 1.9 + 0.6)));
        }
    }

    /** One's own view: drawn in with the will, thrown open with it (as far as the game's own FOV Effects setting lets it). */
    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (CHARGES.isEmpty() && BURSTS.isEmpty() || minecraft.f_91074_ == null || !event.usedConfiguredFov() || ReleaseCamera.filming()) {
            return;
        }
        int self = minecraft.f_91074_.m_19879_();
        double now = clock + event.getPartialTick();
        Charge own = CHARGES.get(self);
        double wider = own == null ? 0.0 : ReleaseRules.narrows(own.fill(now));
        for (Burst b : BURSTS) {
            if (b.user() == self) {
                wider += ReleaseRules.opens(b.scene(now), b.fill(), b.power());
            }
        }
        if (Math.abs(wider) > 5.0E-4) {
            event.setFOV(event.getFOV() * (1.0 + wider * minecraft.f_91066_.m_231925_().m_231551_()));
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        CHARGES.clear();
        BURSTS.clear();
    }
}
