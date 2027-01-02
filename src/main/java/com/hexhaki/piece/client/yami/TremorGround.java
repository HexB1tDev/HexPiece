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
package com.hexhaki.piece.client.yami;

import com.hexhaki.piece.client.fx.GroundTone;
import com.hexhaki.piece.client.gura.HeaveDraw;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.yami.Glass;
import com.hexhaki.piece.yami.TremorBend;
import com.hexhaki.piece.yami.TremorSea;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * The ground under one blow of a stolen quake ({@link TremorBend}): its pieces thrown up, each out of the world's own blocks as they lay there,
 * turned over and slammed down on what the server has made of the ground by then (server/GroundBend), with the dust of it. Where the blow lands on
 * the sea, crowns of it go up instead ({@link TremorSea}). Nothing comes out of thin air.
 */
final class TremorGround {
    private static final Quaternionf TURN = new Quaternionf();
    /** How long its dust hangs there (ticks). */
    private static final double DUST = 30.0;

    /** One piece and its columns, over the ground it broke out of; where it comes down, once it is known. */
    private static final class Thrown {
        final TremorBend.Piece piece;
        final List<HeaveDraw.Column> columns;
        final double y;
        double rest = Double.NaN;

        Thrown(TremorBend.Piece piece, List<HeaveDraw.Column> columns, double y) {
            this.piece = piece;
            this.columns = columns;
            this.y = y;
        }
    }

    private final ClientLevel level;
    private final Vec3 at;
    private final TremorBend.Blow blow;
    private final List<Thrown> thrown = new ArrayList<>();
    private final List<double[]> spouts = new ArrayList<>();
    private final List<double[]> dusts;
    /** How light it is there, and how long all of it lasts. */
    private final double light;
    final double life;

    TremorGround(ClientLevel level, Vec3 at, TremorBend.Blow blow) {
        this.level = level;
        this.at = at;
        this.blow = blow;
        int foot = (int) Math.floor(at.f_82480_ - 0.01);
        List<TremorBend.Piece> pieces = TremorBend.pieces(blow, at.f_82479_, at.f_82481_);
        for (TremorBend.Piece p : pieces) {
            int[] xz = p.columns();
            List<HeaveDraw.Column> columns = new ArrayList<>(xz.length / 2);
            double top = 0.0;
            for (int i = 0; i < xz.length; i += 2) {
                HeaveDraw.Column c = HeaveDraw.column(level, xz[i], foot, xz[i + 1]);
                if (c != null) {
                    columns.add(c);
                    top += c.y() + 1;
                }
            }
            if (!columns.isEmpty()) {
                this.thrown.add(new Thrown(p, columns, top / columns.size()));
            }
        }
        for (double[] one : TremorSea.spouts(blow)) {
            double light = water(level, at.m_82520_(one[TremorSea.X], 0.0, one[TremorSea.Z]));
            if (light >= 0.0) {
                this.spouts.add(new double[] {one[0], one[1], one[2], one[3], one[4], light});
            }
        }
        BlockPos under = BlockPos.m_274561_(at.f_82479_, at.f_82480_ - 0.4, at.f_82481_);
        int tone = GroundTone.of(level, under, under);
        this.light = Math.max(0.15, (tone >>> 24) / 255.0);
        this.dusts = this.thrown.isEmpty() ? List.of() : TremorBend.dusts(blow, pieces);
        this.life = Math.max(Math.max(TremorBend.life(pieces), blow.reach() / blow.speed() + TremorSea.FALLS), this.dusts.isEmpty() ? 0.0 : blow.reach() / blow.speed() + DUST + 2.0);
    }

    /** How light the water at {@code at} is; -1: there is none. */
    static double water(ClientLevel level, Vec3 at) {
        BlockPos pos = BlockPos.m_274561_(at.f_82479_, at.f_82480_ - 0.4, at.f_82481_);
        return level.m_6425_(pos).m_76178_() ? -1.0 : Math.max(0.1, (GroundTone.of(level, pos, pos) >>> 24) / 255.0);
    }

    /** What is thrown up, {@code age} ticks after the blow, out of the world's blocks; how many it drew, {@code budget} at the most. */
    int blocks(PoseStack pose, MultiBufferSource buffers, BlockRenderDispatcher blocks, Vec3 cam, double age, int budget) {
        int drawn = 0;
        for (Thrown t : this.thrown) {
            TremorBend.Piece p = t.piece;
            if (!p.there(age)) {
                continue;
            }
            int cost = t.columns.size() * (p.single() ? 1 : 2);
            if (drawn + cost > budget) {
                break;
            }
            drawn += cost;
            double flown = p.flown(age);
            if (Double.isNaN(t.rest) && flown > 0.45) {
                t.rest = this.rest(t);
            }
            double down = Double.isNaN(t.rest) ? 0.0 : (t.rest - t.y) * Math.max(0.0, (flown - 0.45) / 0.55);
            double out = Math.max(0.0, age - p.delay());
            float size = p.single() ? (float) Math.max(0.05, Math.min(1.0, (p.delay() + p.flight() - age) / 3.0)) : 1.0F;
            pose.m_85836_();
            pose.m_85837_(p.x() + p.outX() * out - cam.f_82479_, t.y + p.lift(age) + down - cam.f_82480_, p.z() + p.outZ() * out - cam.f_82481_);
            pose.m_252781_(TURN.rotationAxis((float) p.tip(age), (float) p.ax(), 0.0F, (float) p.az()));
            pose.m_85841_(size, size, size);
            for (HeaveDraw.Column c : t.columns) {
                pose.m_85836_();
                pose.m_85837_(c.x() - p.x(), p.single() ? -0.5 : c.y() - t.y, c.z() - p.z());
                blocks.m_110912_(c.top(), pose, buffers, c.light(), OverlayTexture.f_118083_);
                if (!p.single() && c.under() != null) {
                    pose.m_85837_(0.0, -1.0, 0.0);
                    blocks.m_110912_(c.under(), pose, buffers, c.light(), OverlayTexture.f_118083_);
                }
                pose.m_85849_();
            }
            pose.m_85849_();
        }
        return drawn;
    }

    /** How high the ground lies now where {@code t} broke out of it: the middle of a few of its columns. */
    private double rest(Thrown t) {
        double sum = 0.0;
        int n = 0;
        int step = Math.max(1, t.columns.size() / 5);
        for (int i = 0; i < t.columns.size(); i += step) {
            HeaveDraw.Column was = t.columns.get(i);
            HeaveDraw.Column now = HeaveDraw.column(this.level, was.x(), was.y(), was.z());
            if (now != null) {
                sum += now.y() + 1;
                n++;
            }
        }
        return n == 0 ? t.y : sum / n;
    }

    /** The dust of it. */
    void dust(FireMesh.Sink sink, Vec3 cam, double age) {
        int i = 0;
        for (double[] d : this.dusts) {
            QuakeArt.dust(sink, d[0] - cam.f_82479_, this.at.f_82480_ - cam.f_82480_ - 0.2, d[1] - cam.f_82481_, d[3], d[4], 0.62, age - d[2], DUST, this.blow.seed() + 7 * i++, this.light);
        }
    }

    /** The sea thrown up, the blow's place at ({@code x}, {@code y}, {@code z}) round the eye. */
    void sea(Glass glass, double x, double y, double z, double age) {
        int i = 0;
        for (double[] one : this.spouts) {
            TremorSea.crown(glass, one, x + one[TremorSea.X], y, z + one[TremorSea.Z], one[5], age, this.blow.seed() + 13 * i++);
        }
    }
}
