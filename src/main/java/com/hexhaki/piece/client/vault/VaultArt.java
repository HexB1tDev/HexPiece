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
package com.hexhaki.piece.client.vault;

import com.hexhaki.piece.client.fleet.CrateHookRenderer;
import com.hexhaki.piece.ruin.Mesh;
import com.hexhaki.piece.server.RuinServer;
import com.hexhaki.piece.vault.Show;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;

/**
 * Draws what vault/Show and vault/Colossus say: sculptures of small blocks with the game's own block textures on them, shaded in their
 * nooks as the game shades blocks, and light. The faces that look away from the eye are left out. A sculpture is worked out on a thread of
 * its own the first time it is asked for and shows as soon as it is there.
 */
final class VaultArt implements Show.Out {
    static final int LIT = 0xF000F0;
    private static final Set<String> ASKED = ConcurrentHashMap.newKeySet();
    private static final ExecutorService THREAD = Executors.newSingleThreadExecutor(run -> {
        Thread t = new Thread(run, "HexPiece vault sculptures");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });

    private final float[] pose = new float[16];
    private final double[] m = new double[12];
    private final double[] corner = new double[20];
    private final float[] away = new float[18];
    private final List<double[]> faces = new ArrayList<>();
    private final List<int[]> colours = new ArrayList<>();
    private final CrateHookRenderer.Writer writer = new CrateHookRenderer.Writer();
    private VertexConsumer buffer;
    private int light;
    private int overlay;
    /** How much of its light a sculpture that is not a lamp gives of itself (0 to 1). */
    double glow;
    /** Turned and set down before anything of it is drawn: the whole of what is shown. */
    double[] whole;

    /** The sculpture {@code key}, or null while it is being made. */
    static Mesh mesh(String key) {
        Mesh known = Show.known(key);
        if (known == null && ASKED.add(key)) {
            THREAD.execute(() -> {
                try {
                    Show.mesh(key);
                } catch (RuntimeException failure) {
                    com.hexhaki.piece.Guard.failed(failure, "VaultArt: " + key);
                }
            });
        }
        return known;
    }

    void begin(PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
        stack.m_85850_().m_252922_().get(this.pose);
        this.buffer = buffers.m_6299_(RenderType.m_110458_(InventoryMenu.f_39692_));
        this.light = light;
        this.overlay = overlay;
        this.glow = 0.0;
        this.whole = null;
        this.faces.clear();
        this.colours.clear();
    }

    /** The light there is among it, last: it is seen through. */
    void end(PoseStack stack, MultiBufferSource buffers) {
        this.buffer = null;
        if (!this.faces.isEmpty()) {
            this.writer.buffer = buffers.m_6299_(RenderType.m_269166_());
            this.writer.matrix = stack.m_85850_().m_252922_();
            for (int i = 0; i < this.faces.size(); i++) {
                this.writer.quad(this.faces.get(i), this.colours.get(i));
            }
            this.writer.buffer = null;
        }
        this.faces.clear();
        this.colours.clear();
    }

    @Override
    public void face(double[] xyz, int a, int b, int c, int d) {
        double[] at = xyz;
        if (this.whole != null) {
            at = new double[12];
            for (int k = 0; k < 4; k++) {
                double[] p = Show.put(this.whole, xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2]);
                System.arraycopy(p, 0, at, k * 3, 3);
            }
        }
        this.faces.add(at);
        this.colours.add(new int[] {a, b, c, d});
    }

    @Override
    public void mesh(String key, double[] at, boolean bright) {
        Mesh mesh = mesh(key);
        if (mesh == null) {
            return;
        }
        double[] a = this.whole == null ? at : Show.then(at, this.whole);
        float[] p = this.pose;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 4; c++) {
                this.m[r * 4 + c] = p[r] * a[c] + p[4 + r] * a[4 + c] + p[8 + r] * a[8 + c] + (c == 3 ? p[12 + r] : 0.0);
            }
        }
        double[] t = this.m;
        double k = Math.sqrt(t[1] * t[1] + t[5] * t[5] + t[9] * t[9]);
        if (k < 1.0E-6) {
            return;
        }
        for (int w = 0; w < 6; w++) {
            int[] n = Mesh.NORMAL[w];
            for (int r = 0; r < 3; r++) {
                this.away[w * 3 + r] = (float) ((t[r * 4] * n[0] + t[r * 4 + 1] * n[1] + t[r * 4 + 2] * n[2]) / k);
            }
        }
        TextureAtlasSprite[] sprites = new TextureAtlasSprite[mesh.stones.length];
        for (int i = 0; i < sprites.length; i++) {
            sprites[i] = Minecraft.m_91087_().m_91289_().m_110910_(RuinServer.state(mesh.stones[i])).m_6160_();
        }
        int lit = bright ? LIT : this.glow > 0.0 ? own(this.light, this.glow) : this.light;
        double[] c = this.corner;
        int[] at4 = {0};
        Mesh.Corner to = (x, y, z, u, v) -> {
            int i = at4[0]++ * 5;
            c[i] = t[0] * x + t[1] * y + t[2] * z + t[3];
            c[i + 1] = t[4] * x + t[5] * y + t[6] * z + t[7];
            c[i + 2] = t[8] * x + t[9] * y + t[10] * z + t[11];
            c[i + 3] = u;
            c[i + 4] = v;
        };
        for (int i = 0; i < mesh.faces; i++) {
            int w = mesh.way[i] * 3;
            at4[0] = 0;
            mesh.corners(i, to);
            float nx = this.away[w];
            float ny = this.away[w + 1];
            float nz = this.away[w + 2];
            if (nx * c[0] + ny * c[1] + nz * c[2] >= 0.0) {
                continue; // it looks away from the eye
            }
            TextureAtlasSprite s = sprites[mesh.stone[i]];
            float u0 = s.m_118409_();
            float du = s.m_118410_() - u0;
            float v0 = s.m_118411_();
            float dv = s.m_118412_() - v0;
            for (int q = 0; q < 4; q++) {
                float shade = mesh.open[i * 4 + q];
                this.buffer.m_5954_((float) c[q * 5], (float) c[q * 5 + 1], (float) c[q * 5 + 2], shade, shade, shade, 1.0F, u0 + du * (float) c[q * 5 + 3], v0 + dv * (float) c[q * 5 + 4],
                    this.overlay, lit, nx, ny, nz);
            }
        }
    }

    /** {@code light} with at least so much of its own. */
    private static int own(int light, double glow) {
        int block = Math.max(light >> 4 & 15, (int) Math.round(15.0 * Math.min(1.0, glow)));
        return light & 0xFFFF0000 | block << 4;
    }
}
