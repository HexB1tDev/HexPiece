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
package com.hexhaki.piece.client.sword;

import com.hexhaki.piece.HexPiece;
import com.hexhaki.piece.sword.BladeCoat;
import com.hexhaki.piece.sword.BladeGlint;
import com.hexhaki.piece.sword.Katana;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 2.1.4: draws the owner's katanas and their saya from their own meshes and textures, in every place one is seen (in hand, at the
 * hip, in an item frame or on the ground: {@link KatanaItemRenderer}, {@link SwordLayer}).
 * <p>
 * The owner: "Improve the finish with crisp edges, convincing metal shading and controlled highlights that make the blades shine as
 * they move ... Keep the results compatible with the project's existing rendering pipeline." The whole mesh is drawn with the game's
 * own entity shading (its two lights and ambient, by each face's normal, crisp: cutout, no blur); then the blade alone once more,
 * additive: the light of the sky reflected off the steel, worked out from where each face of the blade points in view this frame
 * ({@link #shine}), a soft band that slides along the blade as it turns and flashes along the edge when it faces the sky. Nothing else
 * of the sword shines.
 * <p>
 * Frame: model pixels (the guard at y 0, the blade up +y, its edge to -x, the handle down -y), drawn at {@link #SCALE} (the meshes are
 * 27.5 pixels long: one of them is one of the game's).
 */
public final class KatanaRenderer {
    /** Model pixels to blocks: the owner's meshes are drawn in Minecraft pixels, so one of theirs is one of the game's (the whole
     * katana about 1.75 blocks, its blade about 1.3; the owner, on 0.62: "the sword is wayyyy too small"). */
    public static final float SCALE = 1.0F / 16.0F;

    /** 2.6.2: blocks per model px of {@code katana} as it is drawn ({@link Katana#size}: every blade but Yoru 1.25 times its mesh). */
    public static float px(Katana katana) {
        return SCALE * (katana == null ? 1.0F : katana.size());
    }
    /** Model pixels: about how long a katana is from pommel to tip, the middle of a sheathed one, and where the right fist's centre
     * grips the handle (the guard at 0, the fist's top just under it; tools/sword_anims.py uses the same). */
    public static final float LENGTH = 28.0F;
    /** 2.2.7: Yoru, pommel to point (model px). */
    public static final float YORU_LENGTH = 44.0F;
    public static final float MIDDLE = 7.4F;
    /** 6.8.5: the naginata (Murakumogiri), butt to point, and its middle (model px; its origin is at the middle of its shaft). */
    public static final float NAGINATA_LENGTH = 72.0F;
    public static final float NAGINATA_MIDDLE = 4.0F;

    /** 6.8.5: about how long {@code katana} is from pommel to point (model px). */
    public static float length(Katana katana) {
        return katana == Katana.MURAKUMOGIRI ? NAGINATA_LENGTH : katana.carry() == Katana.Carry.BACK ? YORU_LENGTH : LENGTH;
    }

    /** 6.8.5: the middle of {@code katana} sheathed (or, for a blade with no saya, of the whole of it), model px. */
    public static float middle(Katana katana) {
        return katana == Katana.MURAKUMOGIRI ? NAGINATA_MIDDLE : MIDDLE;
    }
    public static final float GRIP = -2.4F;
    static final ResourceLocation WHITE = ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png");
    static final int FULL_BRIGHT = 0xF000F0;
    /** Camera distances (blocks) within which the owner's full mesh, then the mid level of detail, are drawn (beyond: the far one). */
    static final float FULL_WITHIN = 2.5F;
    static final float MID_WITHIN = 10.0F;

    private KatanaRenderer() {
    }

    /** 5.7.8: each blade's texture made once (texture() is asked twice a frame for every blade drawn). */
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[Katana.values().length];
    /** Each blade's mesh and its saya's, without the distance. */
    private static final String[][] FILES = new String[Katana.values().length][];

    static {
        for (Katana k : Katana.values()) {
            TEXTURES[k.ordinal()] = ResourceLocation.m_214293_("hexhaki", "textures/katana/" + k.key() + ".png");
            FILES[k.ordinal()] = new String[] {"/assets/hexhaki/katana/" + k.key(), "/assets/hexhaki/katana/" + k.key() + "_sheath"};
        }
    }

    public static ResourceLocation texture(Katana katana) {
        return TEXTURES[katana.ordinal()];
    }

    /** The mesh at a level of detail ("" the whole mesh, "_mid", "_far"), or the nearest to it that is there ({@link KatanaMesh#at}). */
    static KatanaMesh mesh(Katana katana, boolean saya, String lod) {
        String file = file(katana, saya);
        return file == null ? null : KatanaMesh.at(file, lod);
    }

    /** The blade's or its saya's mesh; null: it has none (one tied on the back has no saya, Napoleon is a homie's model). */
    private static String file(Katana katana, boolean saya) {
        return katana == Katana.NAPOLEON || saya && katana.carry() == Katana.Carry.BACK ? null : FILES[katana.ordinal()][saya ? 1 : 0];
    }

    /** Every blade's far mesh read ahead, so that no blade seen for the first time holds a frame up. */
    public static void ahead() {
        for (Katana katana : Katana.values()) {
            for (boolean saya : new boolean[] {false, true}) {
                String file = file(katana, saya);
                if (file != null) {
                    KatanaMesh.ahead(file);
                }
            }
        }
    }

    /** The level of detail for a katana whose origin the pose puts {@code distance} blocks from the eye. */
    static String lod(PoseStack.Pose pose) {
        Vector3f origin = new Vector3f(0.0F, 0.0F, 0.0F);
        pose.m_252922_().transformPosition(origin);
        float distance = (float) Math.sqrt(origin.x * origin.x + origin.y * origin.y + origin.z * origin.z);
        return distance < FULL_WITHIN ? "" : distance < MID_WITHIN ? "_mid" : "_far";
    }

    /**
     * The blade (with its handle and guard) and/or the saya, in the current pose's frame (model pixels scaled by {@link #SCALE}).
     * {@code shine} 0 draws no highlight, 1 the full one.
     */
    public static void draw(PoseStack pose, MultiBufferSource buffers, Katana katana, boolean blade, boolean saya, int light, float shine) {
        draw(pose, buffers, katana, blade, saya, light, shine, 0.0F);
    }

    /**
     * 2.6.1 (the owner: "Haki coating is ONLY on the blade of the swords, never on the handle or saya", "progressive not instant (like
     * the arms slowly turning black)"): the sword with its steel (the mesh's 01_Blade part) coated {@code coat} of the way
     * ({@link BladeCoat}: from the guard up to the point, each vertex a little out of step), everything else (the habaki, guard, handle,
     * saya) in its own colours. Until 2.6.0 the whole sword, handle and guard too, went black at once through Armament's black buffers
     * (only the saya was kept out, 2.2.6). The glints run white over the black steel (the owner's unsheath reference).
     */
    public static void draw(PoseStack pose, MultiBufferSource buffers, Katana katana, boolean blade, boolean saya, int light, float shine,
                            float coat) {
        if (katana == Katana.NAPOLEON) {
            // 5.3.2: Napoleon is the owner's homie model (soru/homies.hom), not a katana mesh: his blade form in this same frame, his
            // dye and form as NapoleonDraw.use set them, the coat running up his steel; he has no saya
            if (blade) {
                pose.m_85836_();
                float px = px(katana);
                pose.m_85841_(px, px, px);
                NapoleonDraw.inKatanaFrame(pose, buffers, light, coat);
                pose.m_85849_();
            }
            return;
        }
        pose.m_85836_();
        float px = px(katana);
        pose.m_85841_(px, px, px);
        PoseStack.Pose last = pose.m_85850_();
        VertexConsumer solid = buffers.m_6299_(RenderType.m_110458_(texture(katana)));
        String lod = lod(last);
        KatanaMesh bladeMesh = blade ? mesh(katana, false, lod) : null;
        KatanaMesh sayaMesh = saya ? mesh(katana, true, lod) : null;
        if (sayaMesh != null) {
            quads(last, solid, sayaMesh, 0, sayaMesh.quadCount(), light);
        }
        if (bladeMesh != null) {
            if (coat <= 0.0F || bladeMesh.bladeCount <= 0 || !katana.blackens()) {
                quads(last, solid, bladeMesh, 0, bladeMesh.quadCount(), light);
            } else {
                int first = bladeMesh.bladeFirst;
                int end = first + bladeMesh.bladeCount;
                quads(last, solid, bladeMesh, 0, first, light);
                quads(last, solid, bladeMesh, end, bladeMesh.quadCount() - end, light);
                try {
                    // 6.8.5: measured from where the steel starts (the naginata's head is the top of a long shaft)
                    coated(last, solid, bladeMesh, first, bladeMesh.bladeCount, light, coat, katana.heel(),
                        Math.max(katana.heel() + 1.0F, katana.tip()));
                } catch (RuntimeException | LinkageError failure) {
                    com.hexhaki.piece.Guard.failed(failure, "KatanaRenderer.draw");
                    quads(last, solid, bladeMesh, first, bladeMesh.bladeCount, light); // 2.6.5: the bare steel, never a hole
                }
            }
            // 3.9.3 (the owner: "The mace's Texture is flickering repeatedly nonstop"): no glint on a mace. The glint is reckoned per
            // vertex from the normals, and the mace's iron is black with coarse normals: the white band jumped on and off its faces as
            // it moved. Its own atlas carries its cold sheen.
            if (shine > 0.0F && bladeMesh.bladeCount > 0 && katana.category() != Katana.Category.MACE) {
                // 2.1.9: alpha blended (some setups draw additive geometry opaque: the owner saw the sword's light as dark)
                // 2.6.3 (the owner: "the haki is not coating the very top of the blade well"): the white glint dimmed on coated steel
                highlight(last, buffers.m_6299_(RenderType.m_269166_()), bladeMesh, shine * (1.0F - 0.75F * Math.max(0.0F, Math.min(1.0F, coat))));
            }
            if (shine > 0.0F && BladeGlint.of(katana) && !lod.equals("_far")) {
                glint(last, buffers.m_6299_(RenderType.m_269166_()), bladeMesh, katana, (System.nanoTime() / 50_000_000.0) % 1.0E7);
            }
        }
        pose.m_85849_();
    }

    /** 2.6.4: the fully coated steel's multiplier (0..255): a very dark purple. */
    static final int COAT_R = 62;
    static final int COAT_G = 34;
    static final int COAT_B = 88;

    /** 2.6.1: the steel's quads, each vertex as black as the coat has made it ({@link BladeCoat#at}: by how far up the blade it is). */
    static void coated(PoseStack.Pose pose, VertexConsumer buffer, KatanaMesh mesh, int first, int count, int light, float coat, float heel,
                       float tip) {
        // 2.7.4: one call a vertex (client/render/Bulk), the pose multiplied in once
        float[] m = new float[12];
        float[] nm = new float[9];
        com.hexhaki.piece.client.render.Bulk.read(pose, m, nm);
        int[] q = mesh.quads;
        float[] p = mesh.pos;
        float[] t = mesh.uv;
        float[] n = mesh.nrm;
        for (int i = first * 4, end = (first + count) * 4; i < end; i++) {
            int v = q[i];
            // 2.6.4 (the owner: "the textures should blacken and turn very dark purple on the temper"): the steel multiplied toward a
            // very dark purple, not black: the temper's bright hamon still shows through, deep purple on near black
            float b = BladeCoat.at((p[v * 3 + 1] - heel) / (tip - heel), v, coat);
            int r = Math.round(255.0F - (255.0F - COAT_R) * b);
            int g = Math.round(255.0F - (255.0F - COAT_G) * b);
            int bl = Math.round(255.0F - (255.0F - COAT_B) * b);
            com.hexhaki.piece.client.render.Bulk.vertex(buffer, m, nm, p[v * 3], p[v * 3 + 1], p[v * 3 + 2], r / 255.0F, g / 255.0F, bl / 255.0F,
                1.0F, t[v * 2], t[v * 2 + 1], OverlayTexture.f_118083_, light, n[v * 3], n[v * 3 + 1], n[v * 3 + 2]);
        }
    }

    public static void quads(PoseStack.Pose pose, VertexConsumer buffer, KatanaMesh mesh, int first, int count, int light) {
        if (count <= 0) {
            return;
        }
        // 2.7.4 (the owner: "Smooth out the mod to avoid lag"): one call a vertex (client/render/Bulk), the pose multiplied in once
        float[] m = new float[12];
        float[] nm = new float[9];
        com.hexhaki.piece.client.render.Bulk.read(pose, m, nm);
        int[] q = mesh.quads;
        float[] p = mesh.pos;
        float[] t = mesh.uv;
        float[] n = mesh.nrm;
        for (int i = first * 4, end = (first + count) * 4; i < end; i++) {
            int v = q[i];
            com.hexhaki.piece.client.render.Bulk.vertex(buffer, m, nm, p[v * 3], p[v * 3 + 1], p[v * 3 + 2], 1.0F, 1.0F, 1.0F, 1.0F, t[v * 2],
                t[v * 2 + 1], OverlayTexture.f_118083_, light, n[v * 3], n[v * 3 + 1], n[v * 3 + 2]);
        }
    }

    /** 3.8.8: the whole mesh tinted (r, g, b): a gun's Haki ball, pure black. */
    public static void tinted(PoseStack.Pose pose, VertexConsumer buffer, KatanaMesh mesh, int light, float r, float g, float b) {
        float[] m = new float[12];
        float[] nm = new float[9];
        com.hexhaki.piece.client.render.Bulk.read(pose, m, nm);
        int[] q = mesh.quads;
        float[] p = mesh.pos;
        float[] t = mesh.uv;
        float[] n = mesh.nrm;
        for (int i = 0, end = q.length; i < end; i++) {
            int v = q[i];
            com.hexhaki.piece.client.render.Bulk.vertex(buffer, m, nm, p[v * 3], p[v * 3 + 1], p[v * 3 + 2], r, g, b, 1.0F, t[v * 2],
                t[v * 2 + 1], OverlayTexture.f_118083_, light, n[v * 3], n[v * 3 + 1], n[v * 3 + 2]);
        }
    }

    /** 2.2.7: Yoru's ropes ({@link com.hexhaki.piece.sword.BackCarry}), made once: body-part px. */
    private static java.util.List<com.hexhaki.piece.sword.BackCarry.Quad> ropes;

    /**
     * 2.2.7: the ropes that tie Yoru on, in the body part's frame (px scaled to blocks), lit by the game's entity light as the sword
     * is: the plain white texture tinted per corner by the hemp's strands.
     */
    public static void ropes(PoseStack pose, MultiBufferSource buffers, int light) {
        if (ropes == null) {
            ropes = com.hexhaki.piece.sword.BackCarry.ropes();
        }
        pose.m_85836_();
        pose.m_85841_(SCALE, SCALE, SCALE);
        PoseStack.Pose last = pose.m_85850_();
        Matrix4f matrix = last.m_252922_();
        Matrix3f normal = last.m_252943_();
        VertexConsumer buffer = buffers.m_6299_(RenderType.m_110458_(WHITE));
        for (com.hexhaki.piece.sword.BackCarry.Quad quad : ropes) {
            for (int k = 0; k < 4; k++) {
                int c = quad.rgb()[k];
                buffer.m_252986_(matrix, quad.xyz()[k * 3], quad.xyz()[k * 3 + 1], quad.xyz()[k * 3 + 2])
                    .m_6122_((c >> 16) & 255, (c >> 8) & 255, c & 255, 255).m_7421_(0.5F, 0.5F).m_86008_(OverlayTexture.f_118083_)
                    .m_85969_(light).m_252939_(normal, quad.normals()[k * 3], quad.normals()[k * 3 + 1], quad.normals()[k * 3 + 2])
                    .m_5752_();
            }
        }
        pose.m_85849_();
    }

    /** The blade's highlight: each corner as bright as {@link BladeGlint#sky} finds it this frame, added over the steel. */
    /** 3.9.5: how far toward the eye the glint is drawn (of its distance), and the frame it is then written in (view space as it is). */
    static final float GLINT_LIFT = 0.9995F;
    static final Matrix4f IDENTITY = new Matrix4f();

    static void highlight(PoseStack.Pose pose, VertexConsumer buffer, KatanaMesh mesh, float strength) {
        Matrix4f matrix = pose.m_252922_();
        Matrix3f normal = pose.m_252943_();
        int[] q = mesh.quads;
        float[] p = mesh.pos;
        float[] n = mesh.nrm;
        Vector3f view = new Vector3f();
        Vector3f at = new Vector3f();
        for (int i = mesh.bladeFirst * 4, end = (mesh.bladeFirst + mesh.bladeCount) * 4; i < end; i++) {
            int v = q[i];
            view.set(n[v * 3], n[v * 3 + 1], n[v * 3 + 2]);
            normal.transform(view);
            at.set(p[v * 3], p[v * 3 + 1], p[v * 3 + 2]);
            matrix.transformPosition(at);
            float light = BladeGlint.sky(view.x, view.y, view.z, at.x, at.y, at.z) * strength;
            // 3.9.5 (the owner, of Yoru's blade: "the texture is like bugging. It's only on one side though ... depends on the perspective"):
            // the glint lay exactly on the steel, its corners reckoned with other rounding than the steel's, so on one face it lost the
            // depth test in patches (the dark steel showing through in streaks). Lifted a hair toward the eye (view space: the eye at the
            // origin), it always lies over the steel; at any distance far less than the thinnest blade's thickness.
            at.set(at.x * GLINT_LIFT, at.y * GLINT_LIFT, at.z * GLINT_LIFT);
            buffer.m_252986_(IDENTITY, at.x, at.y, at.z).m_85950_(1.0F, 1.0F, 0.97F, Math.min(0.85F, light)).m_5752_();
        }
    }

    /** The light about a bared blade of the highest ranks (sword/BladeGlint): the gleam that runs up its steel, and the stars along it. */
    private static void glint(PoseStack.Pose pose, VertexConsumer buffer, KatanaMesh mesh, Katana katana, double time) {
        Matrix4f matrix = pose.m_252922_();
        Vector3f at = new Vector3f();
        int[] q = mesh.quads;
        float[] p = mesh.pos;
        float[] n = mesh.nrm;
        int rgb = BladeGlint.gleaming(katana, time);
        float r = (rgb >> 16 & 255) / 255.0F;
        float g = (rgb >> 8 & 255) / 255.0F;
        float b = (rgb & 255) / 255.0F;
        for (int i = mesh.bladeFirst * 4, end = (mesh.bladeFirst + mesh.bladeCount) * 4; i < end; i++) {
            int v = q[i] * 3;
            // (a hair over the steel and its highlight: view space, the eye at the origin)
            at.set(p[v] + n[v] * 0.06F, p[v + 1] + n[v + 1] * 0.06F, p[v + 2] + n[v + 2] * 0.06F);
            matrix.transformPosition(at);
            float lift = GLINT_LIFT * GLINT_LIFT;
            buffer.m_252986_(IDENTITY, at.x * lift, at.y * lift, at.z * lift).m_85950_(r, g, b, (float) BladeGlint.gleam(katana, p[v + 1], time)).m_5752_();
        }
        BladeGlint.stars(katana, time, (a, c, d, e, colour, ta, tc, td, te) -> {
            corner(matrix, at, buffer, a, colour, ta);
            corner(matrix, at, buffer, c, colour, tc);
            corner(matrix, at, buffer, d, colour, td);
            corner(matrix, at, buffer, e, colour, te);
        });
    }

    private static void corner(Matrix4f matrix, Vector3f at, VertexConsumer buffer, double[] p, int rgb, double alpha) {
        at.set((float) p[0], (float) p[1], (float) p[2]);
        matrix.transformPosition(at);
        buffer.m_252986_(IDENTITY, at.x, at.y, at.z).m_85950_((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F, (float) alpha).m_5752_();
    }
}
