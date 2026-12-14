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
package com.hexhaki.piece.client.bakotsu;

import com.hexhaki.piece.bakotsu.BakoArt;
import com.hexhaki.piece.bakotsu.BakoForm;
import com.hexhaki.piece.client.haki.HakiBolts;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.BakoMoves;
import com.hexhaki.piece.hie.HieArt;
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
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Bakotsu's moves on every client (server/BakoMoves' messages, 602 to 618): each one kept for its life and drawn after the particles
 * as bakotsu/BakoArt builds it (the summoning circles, Phantom Rush's ghosts, the eruptions of ice, Underworld Pulse gathering and its
 * shockwave, Absolute Zero's beam from the jaws and the ice it plants and its blast, Death's Gallop's ghosts and hoofprints, Hell's
 * Stomp, the Frozen Underworld and its hands of the dead, the bite and the hoof slam), and the underworld's lightning thrown as the
 * house's 3D bolts in its violet. The ice its moves freeze (blocks, sheets, shatters) is the Ice fruit's, drawn by client/hie/HieFx.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BakoMoveFx {
    /** One effect: its kind, where (x, y, z), its other point (a), its numbers (b, size), when it began, its life, its seed. */
    record Effect(int kind, double x, double y, double z, double ax, double ay, double az, double bx, double by, double size, long start,
                  int life, int seed) {
    }

    /** Absolute Zero's beam: when it began, how long it lasts (client ticks), when it was stopped, and where it strikes (eased). */
    static final class Beam {
        long start;
        int life;
        long stop = -1;
        boolean struck;
        final double[] end = new double[3];
        final double[] was = new double[3];
        float endAt;
    }

    /** A ghost Death's Gallop left (BakoArt.ghostOf): the eye it was taken from, when. */
    record Ghost(float[][] mesh, double cx, double cy, double cz, float born) {
    }

    static final List<Effect> EFFECTS = new ArrayList<>();
    static final Map<Integer, Beam> BEAMS = new HashMap<>();
    static final List<Ghost> GHOSTS = new ArrayList<>();
    private static final int MOST = 200;
    private static final int MOST_GHOSTS = 6;
    static final double BEAM_WIDTH = 1.5;
    /** How long a Glacial Slash is still drawn after it stops (ticks). */
    static final int SLASH_FADE = 4;
    static long clock;

    private BakoMoveFx() {
    }

    static void accept(S2CUoFx m, long now) {
        clock = now;
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        switch (m.kind()) {
            case BakoMoves.BOLT -> {
                // the underworld's lightning: the release's own 3D bolts, falling from over its mark onto it, in the underworld's violet
                double[] to = {m.ax() - m.x(), m.ay() - m.y(), m.az() - m.z()};
                HakiBolts.sparks(level, BakoMoves.BOLT_COLOUR, m.x(), m.y(), m.z(),
                    com.hexhaki.piece.haki.ConquerorStorm.strike(new double[3], to, 1.0, 0.0F, level.m_46467_() * 31L + m.user()), 0.0, 0.0F);
                HakiBolts.zap(level, m.ax(), m.ay(), m.az(), 0.6F);
            }
            case BakoMoves.BEAM -> beam(m, now);
            default -> {
                if (EFFECTS.size() >= MOST) {
                    EFFECTS.remove(0);
                }
                int life = switch (m.kind()) {
                    case BakoMoves.STOMP, BakoMoves.PULSE -> m.ticks() + (int) HieArt.SHATTER_LIFE;
                    case BakoMoves.SLASH -> m.ticks() + SLASH_FADE;
                    default -> Math.max(1, m.ticks());
                };
                double x = m.x();
                double y = m.y();
                double z = m.z();
                // the bite's frost where the jaws are drawn shutting (its clip keeps the skull high), not where the server guessed
                if (m.kind() == BakoMoves.BITE && level.m_6815_(m.user()) instanceof Player biter && BakoFx.mouth(biter, 0.0F, MOUTH)) {
                    x = MOUTH[0];
                    y = MOUTH[1];
                    z = MOUTH[2];
                }
                EFFECTS.add(new Effect(m.kind(), x, y, z, m.ax(), m.ay(), m.az(), m.bx(), m.by(), m.size(), now, life, m.id() * 31 + m.user()));
            }
        }
    }

    /** Absolute Zero's beam: begun (id 1), where it strikes now (2), stopped (0). */
    static void beam(S2CUoFx m, long now) {
        if (m.id() == 1) {
            Beam b = new Beam();
            b.start = now;
            b.life = Math.max(1, m.ticks());
            BEAMS.put(m.user(), b);
            return;
        }
        Beam b = BEAMS.get(m.user());
        if (b == null) {
            return;
        }
        if (m.id() == 2) {
            float t = now;
            if (b.struck) {
                end(b, t, b.was);
            } else {
                b.was[0] = m.x();
                b.was[1] = m.y();
                b.was[2] = m.z();
            }
            b.end[0] = m.x();
            b.end[1] = m.y();
            b.end[2] = m.z();
            b.endAt = t;
            b.struck = true;
        } else if (b.stop < 0) {
            b.stop = now;
        }
    }

    /** Where {@code b} strikes at {@code now}: eased from where it was to where it was last told over the two ticks between. */
    static void end(Beam b, float now, double[] out) {
        double u = Math.max(0.0, Math.min(1.0, (now - b.endAt) / 2.0));
        double x = b.was[0] + (b.end[0] - b.was[0]) * u;
        double y = b.was[1] + (b.end[1] - b.was[1]) * u;
        double z = b.was[2] + (b.end[2] - b.was[2]) * u;
        out[0] = x;
        out[1] = y;
        out[2] = z;
    }

    /** A ghost of a galloping Bakotsu (client/bakotsu/BakoFx takes them as it draws one), its points relative to the eye then. */
    static void ghost(float[][] mesh, Vec3 camera, float now) {
        if (GHOSTS.size() >= MOST_GHOSTS) {
            GHOSTS.remove(0);
        }
        GHOSTS.add(new Ghost(mesh, camera.f_82479_, camera.f_82480_, camera.f_82481_, now));
    }

    static void tick(ClientLevel level, long now) {
        clock = now;
        if (!EFFECTS.isEmpty()) {
            EFFECTS.removeIf(e -> now - e.start() > e.life() + 2);
        }
        if (!GHOSTS.isEmpty()) {
            GHOSTS.removeIf(g -> now - g.born() > BakoArt.GHOST_LIFE + 1);
        }
        if (!BEAMS.isEmpty()) {
            BEAMS.entrySet().removeIf(e -> {
                Beam b = e.getValue();
                return now - b.start > b.life + 12 || b.stop >= 0 && now - b.stop > 10 || !(level.m_6815_(e.getKey()) instanceof Player);
            });
        }
    }

    /** How strong a beam is now (0 to 1): in over 3 ticks, out over 6 once it ends or is stopped. */
    static double strength(Beam b, float now) {
        double in = Math.min(1.0, (now - b.start) / 3.0);
        double end = b.stop >= 0 ? b.stop : b.start + b.life;
        double out = Math.max(0.0, Math.min(1.0, 1.0 - (now - end) / 6.0));
        return Math.max(0.0, in * out);
    }

    static void clear() {
        EFFECTS.clear();
        BEAMS.clear();
        GHOSTS.clear();
    }

    /** The house's quads (alpha blended, depth tested), camera-relative, through the game's own debugQuads type. */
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
    static final double[] MOUTH = new double[6];
    static final double[] END = new double[3];

    @SubscribeEvent
    public static void effects(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || EFFECTS.isEmpty() && BEAMS.isEmpty() && GHOSTS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        float partial = event.getPartialTick();
        float now = clock + partial;
        Vec3 cam = event.getCamera().m_90583_();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = event.getPoseStack().m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, com.hexhaki.piece.client.fx.PieceFx.density());
        try {
            SINK.buffer = buffers.m_6299_(type);
            for (Ghost g : GHOSTS) {
                BakoArt.ghost(SINK, g.mesh(), g.cx() - cam.f_82479_, g.cy() - cam.f_82480_, g.cz() - cam.f_82481_, now - g.born());
            }
            for (Effect e : EFFECTS) {
                draw(e, now, cam);
            }
            for (Map.Entry<Integer, Beam> e : BEAMS.entrySet()) {
                Entity user = level.m_6815_(e.getKey());
                if (!(user instanceof Player player)) {
                    continue;
                }
                Beam b = e.getValue();
                double on = strength(b, now);
                if (on <= 0.0 || !BakoFx.mouth(player, partial, MOUTH)) {
                    continue;
                }
                strikes(player, b, now, partial);
                BakoArt.beam(SINK, MOUTH[0] - cam.f_82479_, MOUTH[1] - cam.f_82480_, MOUTH[2] - cam.f_82481_, END[0] - cam.f_82479_,
                    END[1] - cam.f_82480_, END[2] - cam.f_82481_, BEAM_WIDTH, now - b.start, on, e.getKey());
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a Bakotsu move could not be drawn", failure);
            clear();
        }
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    /**
     * Where a beam strikes this frame (into END): one's own follows the crosshair at once (the camera's line through the aim's eye, the
     * first block on it, then the first block from the jaws onto that point; no shorter than where the server last said it stopped on
     * a foe), anyone else's eases between the points the server sends.
     */
    static void strikes(Player player, Beam b, float now, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (player == minecraft.f_91074_) {
            Vec3 eye = BakoFx.camera(player, partial);
            if (eye != null) {
                Vec3 look = player.m_20252_(partial);
                Vec3 from = new Vec3(MOUTH[0], MOUTH[1], MOUTH[2]);
                Vec3 target = clip(player, eye, eye.m_82549_(look.m_82490_(BakoMoves.ZERO_RANGE + BakoForm.CAMERA_BACK)));
                Vec3 way = target.m_82546_(from);
                if (way.m_82556_() < 4.0 || way.m_82541_().m_82526_(look) < 0.3) {
                    way = look;
                }
                Vec3 to = clip(player, from, from.m_82549_(way.m_82541_().m_82490_(BakoMoves.ZERO_RANGE)));
                if (b.struck) {
                    double told = Math.sqrt(sq(b.end[0] - MOUTH[0]) + sq(b.end[1] - MOUTH[1]) + sq(b.end[2] - MOUTH[2]));
                    double mine = to.m_82554_(from);
                    Vec3 toward = new Vec3(b.end[0] - MOUTH[0], b.end[1] - MOUTH[1], b.end[2] - MOUTH[2]);
                    if (told < mine - 1.5 && toward.m_82556_() > 1.0E-4 && toward.m_82541_().m_82526_(to.m_82546_(from).m_82541_()) > 0.97) {
                        to = from.m_82549_(to.m_82546_(from).m_82541_().m_82490_(told)); // stopped on a foe the server found
                    }
                }
                END[0] = to.f_82479_;
                END[1] = to.f_82480_;
                END[2] = to.f_82481_;
                return;
            }
        }
        if (b.struck) {
            end(b, now, END);
        } else {
            END[0] = MOUTH[0] + MOUTH[3] * 30.0;
            END[1] = MOUTH[1] + MOUTH[4] * 30.0;
            END[2] = MOUTH[2] + MOUTH[5] * 30.0;
        }
    }

    static double sq(double v) {
        return v * v;
    }

    static Vec3 clip(Player player, Vec3 from, Vec3 to) {
        HitResult hit = player.m_9236_().m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return hit.m_6662_() == HitResult.Type.MISS ? to : hit.m_82450_();
    }

    static void draw(Effect e, float now, Vec3 cam) {
        double age = now - e.start();
        if (age < 0.0) {
            return;
        }
        double x = e.x() - cam.f_82479_;
        double y = e.y() - cam.f_82480_;
        double z = e.z() - cam.f_82481_;
        if (x * x + y * y + z * z > 200.0 * 200.0) {
            return;
        }
        double shatter = HieArt.SHATTER_LIFE;
        switch (e.kind()) {
            case BakoMoves.CIRCLE -> BakoArt.circle(SINK, x, y, z, e.size(), age, e.life(), e.seed());
            case BakoMoves.RUSH -> BakoArt.rush(SINK, e.ax() - cam.f_82479_, e.ay() - cam.f_82480_, e.az() - cam.f_82481_, x, y, z, age,
                Math.max(1, e.life()), e.seed());
            case BakoMoves.SLASH -> {
                // the crescent where it has flown to: thrown from its point along its way at its speed, held where it broke
                double flown = Math.min(age, e.life() - SLASH_FADE) * e.bx();
                BakoArt.slash(SINK, x + e.ax() * flown, y + e.ay() * flown, z + e.az() * flown, e.ax(), e.ay(), e.az(), e.size(), e.by(),
                    age, e.life(), e.seed());
            }
            case BakoMoves.GATHER -> BakoArt.gather(SINK, x, y, z, age, e.life(), e.seed());
            case BakoMoves.PULSE -> BakoArt.pulse(SINK, x, y, z, e.size(), Math.max(1.0, e.bx()), age, e.life() - shatter, e.seed());
            case BakoMoves.DOMAIN -> BakoArt.domain(SINK, x, y, z, e.size(), age, e.life(), e.seed());
            case BakoMoves.BLAST -> BakoArt.blast(SINK, x, y, z, e.size(), age, e.life(), e.seed());
            case BakoMoves.STOMP -> BakoArt.stomp(SINK, x, y, z, e.size(), Math.max(1.0, e.bx()), age, e.life() - shatter, e.seed());
            case BakoMoves.GRASP -> BakoArt.grasp(SINK, x, y, z, e.ax(), e.size(), age, e.life(), e.seed());
            case BakoMoves.BITE -> BakoArt.bite(SINK, x, y, z, e.ax(), e.az(), e.size(), age, e.seed());
            case BakoMoves.SLAM -> BakoArt.slam(SINK, x, y, z, e.ax(), e.az(), e.size(), age, e.seed());
            case BakoMoves.CUT -> BakoArt.cut(SINK, x, y, z, e.ax(), e.ay(), e.az(), e.size(), age, e.life(), e.seed());
            case BakoMoves.CHILL -> BakoArt.chill(SINK, x, y, z, e.ax(), e.ay(), e.az(), e.size(), age, e.life(), e.seed());
            default -> {
            }
        }
    }
}
