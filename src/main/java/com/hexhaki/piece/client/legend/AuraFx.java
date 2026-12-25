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
package com.hexhaki.piece.client.legend;

import com.hexhaki.piece.client.PieceClient;
import com.hexhaki.piece.client.boss.BossWatch;
import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.client.fx.Shaders;
import com.hexhaki.piece.client.haki.ClashPortrait;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.legend.Aura;
import com.hexhaki.piece.legend.AuraArt;
import com.hexhaki.piece.legend.Crest;
import com.hexhaki.piece.legend.CrestArt;
import com.hexhaki.piece.legend.Sway;
import com.hexhaki.piece.network.S2CProfile;
import com.hexhaki.piece.npc.Kraken;
import com.hexhaki.piece.npc.KrakenTentacle;
import com.hexhaki.piece.npc.LegendBoss;
import com.hexhaki.piece.npc.Warlord;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * What players wear for show, told with their profile: an aura behind the back (legend/Aura, AuraArt) and an effect about the head
 * (legend/Crest, CrestArt), and what burns round a great foe of the Dread. No one's own is drawn in their first person, none of an unseen
 * or sneaking player's at all; the farther off, the fewer its shapes, and past {@link #FAR} none; the nearest wearers come first, and once
 * a frame has {@link #ROOM} shapes the rest are drawn with half of theirs. How each wearer moves is felt by both (legend/Sway), read from
 * where they are drawn; aboard a ship, from where they stand on her deck. The head effect sits where the player's model has its head in
 * that very frame ({@link CrestLayer}): a body drawn as something else, or not at all, wears none. Nothing is sent.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class AuraFx {
    /** How far an aura is drawn, and from where on it has fewer shapes (blocks); a great foe's is seen farther. */
    static final double FAR = 48.0;
    static final double NEAR = 10.0;
    static final double BOSS_FAR = 96.0;
    /** The most auras drawn at once: those of the first players the game lists within reach. */
    static final int MOST = 24;
    /** The shapes a frame holds before the wearers left are drawn with half of theirs. */
    static final int ROOM = 9000;
    /** How many frames a wearer not seen is remembered. */
    private static final int KEPT = 900;
    private static final Writer SINK = new Writer();
    private static final Map<Integer, Wearer> WEARERS = new HashMap<>();
    private static final List<Seen> NEAREST = new ArrayList<>();
    private static final Vector3f V = new Vector3f();
    private static int frame;
    private static boolean broken;

    private AuraFx() {
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || broken || Shaders.shadowPass()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.f_91074_ == null) {
            return;
        }
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        frame++;
        SINK.count = 0;
        SINK.buffer = null;
        SINK.buffers = minecraft.m_91269_().m_110104_();
        SINK.matrix = event.getPoseStack().m_85850_().m_252922_();
        try {
            nearest(minecraft, level, cam);
            boolean own = minecraft.f_91066_.m_92176_().m_90612_();
            for (int i = 0; i < Math.min(MOST, NEAREST.size()); i++) {
                Seen seen = NEAREST.get(i);
                wear(seen, partial, cam, own && seen.player == minecraft.m_91288_());
            }
            if (!BossWatch.none()) {
                foes(level, minecraft.f_91074_.m_20191_().m_82400_(BOSS_FAR), partial, cam, (level.m_46467_() % 24_000L + partial) / 20.0);
            }
        } catch (RuntimeException failure) {
            broken = true;
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: an aura could not be drawn, none are drawn any more", failure);
        }
        if (SINK.buffer != null) {
            SINK.buffers.m_109912_(RenderType.m_269166_());
        }
        SINK.buffer = null;
        SINK.buffers = null;
        SINK.matrix = null;
        NEAREST.clear();
        if (frame % KEPT == 0) {
            WEARERS.values().removeIf(w -> frame - w.used > KEPT);
        }
    }

    /** Everyone within reach who wears something that shows, the nearest first. */
    private static void nearest(Minecraft minecraft, ClientLevel level, Vec3 cam) {
        NEAREST.clear();
        if (ClashPortrait.hiding()) {
            return;
        }
        for (Player p : level.m_6907_()) {
            S2CProfile told = PieceClient.seen(p.m_19879_());
            if (told == null || told.aura().isEmpty() && told.head().isEmpty() || !p.m_6084_() || p.m_5833_() || p.m_20145_()) {
                continue;
            }
            if (p.m_6047_()) { // whoever sneaks is not given away; the aura comes back slowly once they stand up
                Wearer w = WEARERS.get(p.m_19879_());
                if (w != null) {
                    w.way.again();
                }
                continue;
            }
            double d = p.m_20182_().m_82554_(cam);
            if (d < FAR) {
                NEAREST.add(new Seen(p, told, d));
            }
        }
        NEAREST.sort(Comparator.comparingDouble(Seen::away));
    }

    /** One wearer's movement a frame on, then what they wear ({@code unseen}: their own eyes, nothing drawn). */
    private static void wear(Seen seen, float partial, Vec3 cam, boolean unseen) {
        Player p = seen.player;
        Wearer w = WEARERS.computeIfAbsent(p.m_19879_(), id -> new Wearer());
        w.used = frame;
        Vec3 at = place(p, partial, cam);
        double yaw = Math.toRadians(p.f_20884_ + Math.IEEEremainder(p.f_20883_ - p.f_20884_, 360.0) * partial);
        w.step(p, partial, at.m_82549_(cam), yaw);
        if (!w.aura.equals(seen.told.aura())) {
            w.aura = seen.told.aura();
            w.way.again();
        }
        if (unseen) {
            return;
        }
        double t = w.clock + p.m_19879_() % 97 * 0.37;
        double fine = detail(seen.away, FAR) * (SINK.count > ROOM ? 0.5 : 1.0);
        double alpha = Math.min(1.0, (FAR - seen.away) / 8.0);
        double tall = p.m_20206_() / 1.8;
        Aura aura = Aura.of(w.aura);
        if (aura != null && w.way.shown > 0.0 && !p.m_5803_() && !p.m_6067_() && !p.m_21255_()) {
            Glow.unit(SINK.matrix, at.f_82479_ + Math.sin(yaw) * 0.46 * tall, at.f_82480_ + 1.62 * tall, at.f_82481_ - Math.cos(yaw) * 0.46 * tall, false);
            AuraArt.draw(SINK, aura, at.f_82479_, at.f_82480_, at.f_82481_, p.m_20206_(), yaw, t, p.m_19879_() * 131, fine, alpha, w.way.shown);
            Glow.whole();
        }
        Crest crest = Crest.of(seen.told.head());
        if (crest != null && w.head == frame) {
            Glow.unit(SINK.matrix, w.top[0], w.top[1], w.top[2], CrestArt.sorted(crest));
            CrestArt.draw(SINK, crest, w.top[0], w.top[1], w.top[2], w.size, w.turn, w.bow, t, p.m_19879_() * 131, fine, alpha, w.way);
            Glow.whole();
        }
    }

    /**
     * The head of {@code id}'s model as it is drawn now (CrestLayer), in the view's space: the point it turns on, its crown and a point
     * before its face. Kept as the frame's own: where the middle of the head is from the eye, how large it is, which way it looks.
     */
    static void head(int id, Vector3f neck, Vector3f crown, Vector3f face, Matrix4f view) {
        Wearer w = WEARERS.computeIfAbsent(id, k -> new Wearer());
        double[] n = world(view, neck);
        double[] c = world(view, crown);
        double[] f = world(view, face);
        double ux = c[0] - n[0];
        double uy = c[1] - n[1];
        double uz = c[2] - n[2];
        w.size = Math.sqrt(ux * ux + uy * uy + uz * uz) / HEAD;
        w.top[0] = (n[0] + c[0]) / 2.0;
        w.top[1] = (n[1] + c[1]) / 2.0 + HEAD / 2.0 * w.size; // over its middle, however the body lies
        w.top[2] = (n[2] + c[2]) / 2.0;
        double fx = f[0] - n[0];
        double fy = f[1] - n[1];
        double fz = f[2] - n[2];
        w.turn = Math.atan2(-fx, fz);
        w.bow = Math.atan2(-fy, Math.max(1.0E-6, Math.hypot(fx, fz)));
        w.head = frame + 1; // drawn at the end of this frame
        w.used = frame;
    }

    /** A head's height in blocks, on a body of a player's own size. */
    static final double HEAD = 0.5 * 0.9375;

    /** A point of the view's space turned back to the world's ways, from the eye ({@code view}: the level's own turning, no scale in it). */
    private static double[] world(Matrix4f view, Vector3f at) {
        view.transformPosition(V.set(0.0F, 0.0F, 0.0F));
        double x = at.x - V.x;
        double y = at.y - V.y;
        double z = at.z - V.z;
        double ox = V.x;
        double oy = V.y;
        double oz = V.z;
        double[] out = new double[3];
        for (int k = 0; k < 3; k++) {
            view.transformPosition(V.set(k == 0 ? 1.0F : 0.0F, k == 1 ? 1.0F : 0.0F, k == 2 ? 1.0F : 0.0F));
            out[k] = (V.x - ox) * x + (V.y - oy) * y + (V.z - oz) * z;
        }
        return out;
    }

    /** The left game's wearers are forgotten. */
    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) {
        WEARERS.clear();
    }

    private record Seen(Player player, S2CProfile told, double away) {
    }

    /** What is kept of one wearer from frame to frame. */
    private static final class Wearer {
        final Sway way = new Sway();
        String aura = "";
        int used;
        /** Their own seconds: smooth, whatever the world's clock is set to. */
        double clock = Double.NaN;
        private int tick = Integer.MIN_VALUE;
        /** The ship they stand on (0: none), and where on her, a tick ago and now. */
        private int deck;
        private double lastX;
        private double lastZ;
        private double nowX;
        private double nowZ;
        /** The head as it was drawn, the frame it was drawn for. */
        int head = -1;
        final double[] top = new double[3];
        double size = 1.0;
        double turn;
        double bow;

        void step(Player p, float partial, Vec3 at, double yaw) {
            double clock = (p.f_19797_ % 1_728_000 + partial) / 20.0;
            double dt = Double.isNaN(this.clock) ? 0.0 : clock - this.clock;
            this.clock = clock;
            if (p.f_19797_ != this.tick) {
                this.tick = p.f_19797_;
                FleetShip ship = p.m_20202_() instanceof FleetShip s ? s : Decks.aboard(p);
                int on = ship == null ? 0 : ship.m_19879_() + 1;
                double x = p.m_20185_();
                double z = p.m_20189_();
                if (ship != null) {
                    double turn = Math.toRadians(ship.m_146908_());
                    double dx = x - ship.m_20185_();
                    double dz = z - ship.m_20189_();
                    x = dx * Math.cos(turn) + dz * Math.sin(turn);
                    z = dz * Math.cos(turn) - dx * Math.sin(turn);
                }
                this.lastX = on == this.deck ? this.nowX : x;
                this.lastZ = on == this.deck ? this.nowZ : z;
                this.nowX = x;
                this.nowZ = z;
                this.deck = on;
            }
            this.way.step(dt, at.f_82479_, at.f_82480_, at.f_82481_, yaw, this.deck, this.lastX + (this.nowX - this.lastX) * partial, this.deck == 0 ? at.f_82480_ : 0.0,
                this.lastZ + (this.nowZ - this.lastZ) * partial);
        }
    }

    /** What burns round the great foes of the Dread. */
    private static void foes(ClientLevel level, AABB about, float partial, Vec3 cam, double t) {
        for (LivingEntity e : level.m_6443_(LivingEntity.class, about, e -> e.m_6084_() && (e instanceof Warlord w && w.dread() > 0
            || e instanceof LegendBoss b && b.dread() > 0 && !(b instanceof KrakenTentacle) && !(b instanceof Kraken k && !k.risen())))) {
            int depth = e instanceof Warlord w ? w.dread() : ((LegendBoss) e).dread();
            Vec3 at = place(e, partial, cam);
            double wide = e instanceof Warlord ? 0.5 * e.m_20206_() : e.m_20205_();
            AuraArt.dread(SINK, at.f_82479_, at.f_82480_, at.f_82481_, e.m_20206_(), wide, depth, t, e.m_19879_() * 131, detail(e.m_20182_().m_82554_(cam), BOSS_FAR));
        }
    }

    private static Vec3 place(LivingEntity e, float partial, Vec3 cam) {
        return new Vec3(e.f_19790_ + (e.m_20185_() - e.f_19790_) * partial - cam.f_82479_, e.f_19791_ + (e.m_20186_() - e.f_19791_) * partial - cam.f_82480_,
            e.f_19792_ + (e.m_20189_() - e.f_19792_) * partial - cam.f_82481_);
    }

    /** How many of its shapes one {@code d} blocks off keeps. */
    static double detail(double d, double far) {
        return d < NEAR ? 1.0 : Math.max(0.25, 1.0 - 0.75 * (d - NEAR) / (far * 0.6));
    }

    private static final class Writer implements FireMesh.Sink {
        MultiBufferSource.BufferSource buffers;
        VertexConsumer buffer;
        Matrix4f matrix;
        /** The shapes of this frame so far. */
        int count;

        @Override
        public void quad(double[] xyz, int[] argb) {
            this.count++;
            if (Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            if (this.buffer == null) {
                this.buffer = this.buffers.m_6299_(RenderType.m_269166_());
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }
}
