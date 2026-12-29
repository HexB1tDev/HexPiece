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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.fleet.Dockyard;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.ShipLight;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.model.GeoModel;
import org.joml.Matrix4f;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * A ship's furniture drawn in her frame, each piece the collection's own GeckoLib model (assets/hexpiece/geo/dockyard, its lit one for a
 * stove alight) on the collection's texture (5.2.5: or its own), at its place and turned by its place's yaw, exactly as fleet/Dockyard
 * places its solid and aims at it. One stand-in a model (no controllers: a piece does not move).
 */
final class Furnishing implements GeoAnimatable {
    /** Never fetched (no controllers), but GeckoLib asks: one of the fleet's own clips. */
    static final ResourceLocation ANIMATIONS = new ResourceLocation("hexpiece", "animations/cinderfin_sloop.animation.json");
    /** A stove alight is lit from within: its block light raised to the full (its fire glows in a dark hold). */
    static final int LIT = 0xF0;

    private static final Map<String, Furnishing> MODELS = new HashMap<>();
    private static final Model MODEL = new Model();
    private static LitGeo<Furnishing> renderer;

    final ResourceLocation model;
    /** 5.2.5: its texture (the collection's atlas, or the piece's own: the deck lantern's). */
    final ResourceLocation texture;
    private AnimatableInstanceCache cache;

    private Furnishing(ResourceLocation model, ResourceLocation texture) {
        this.model = model;
        this.texture = texture;
    }

    /**
     * The stand-in for a model named as the collection names it ("hexpiece:geo/dockyard/x.geo.json") on its texture (as named:
     * "hexpiece:textures/dockyard.png").
     */
    static Furnishing of(String geo, String texture) {
        return MODELS.computeIfAbsent(geo + "|" + texture, k -> new Furnishing(location(geo), location(texture)));
    }

    static ResourceLocation location(String name) {
        int colon = name.indexOf(':');
        return colon < 0 ? new ResourceLocation("hexpiece", name) : new ResourceLocation(name.substring(0, colon), name.substring(colon + 1));
    }

    /**
     * Her furniture drawn: {@code pose} is her frame (turned to her heading about her origin, before GeckoLib's block centring is undone
     * for her hull), as client/fleet/FleetRenderer has it for her own model.
     */
    static void draw(FleetShip ship, PoseStack pose, MultiBufferSource buffers, int light, ShipLight lights, Matrix4f frame) {
        String held = FurnitureAim.ghost(ship);
        if (ship.furniture.isEmpty() && held == null) {
            return;
        }
        Dockyard.Rooms rooms = ship.rooms();
        if (rooms == null) {
            return;
        }
        if (renderer == null) {
            renderer = new LitGeo<>(MODEL);
        }
        renderer.light(lights, frame, ship.hullShown); // 5.2.0: her lights on her furniture (a lamp alight is its own light, full)
        ResourceLocation chart = ChartTextures.of(ship); // 5.2.1: her journey, laid on each chart table's chart
        for (Map.Entry<String, String> e : ship.furniture.entrySet()) {
            Dockyard.Piece piece = Dockyard.piece(e.getValue());
            Dockyard.Socket at = Dockyard.hung(rooms.socket(ship.furniture, e.getKey()), piece); // 5.1.8: a wall's piece against its wall
            if (at == null || piece == null) {
                continue;
            }
            boolean lit = piece.litGeo() != null && ship.lit.contains(e.getKey());
            // 5.2.0: a lamp alight glows, its whole model at the full (it is the light)
            boolean glows = lit || Dockyard.LAMP.equals(piece.behavior()) && !ship.dark.contains(e.getKey());
            pose.m_85836_();
            pose.m_85837_(at.x(), at.y(), at.z());
            pose.m_252781_(Axis.f_252436_.m_252977_((float) at.yaw()));
            if (at.pitch() != 0.0) {
                pose.m_252781_(Axis.f_252529_.m_252977_((float) at.pitch())); // 5.2.4: a hung piece leaning as her wall leans
            }
            if (chart != null && piece.chart() != null) {
                chart(pose, buffers, piece.chart(), chart, chartLight(piece.chart(), at, light, lights));
            }
            pose.m_85837_(-0.5, -0.51, -0.5); // GeoObjectRenderer centres a model on a block: undone
            com.hexhaki.piece.fleet.Doors.Frame doorway = ship.type.hung.get(e.getKey());
            com.hexhaki.piece.fleet.Decor.Pose stands = doorway == null ? DecorFx.pose(ship, e.getKey(), piece.id(), at.yaw()) : leaves(ship, e.getKey(), doorway);
            try {
                Furnishing shown = of(doorway != null ? com.hexhaki.piece.fleet.Doors.geo(piece, doorway) : lit ? piece.litGeo() : piece.geo(), piece.texture());
                renderer.solid(shown.texture);
                if (stands != null) {
                    stand(shown, stands, false);
                }
                renderer.render(pose, shown, buffers, null, null, glows ? light | LIT : light);
                if (stands != null) {
                    stand(shown, stands, true); // (every piece of a kind is drawn from the one model)
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "Furnishing.draw");
                // a model missing from the pack: that piece is not drawn, never her whole ship
            }
            pose.m_85849_();
        }
        if (held != null) {
            likeness(ship, rooms, Dockyard.piece(held), pose, buffers, light);
        }
        renderer.light(null, null, null);
    }

    private static final com.hexhaki.piece.fleet.Decor.Pose LEAVES = new com.hexhaki.piece.fleet.Decor.Pose();

    /** The leaves of her door at {@code socket} as far open as they are now; {@code ship} null: a door not hung yet, shut. */
    private static com.hexhaki.piece.fleet.Decor.Pose leaves(FleetShip ship, String socket, com.hexhaki.piece.fleet.Doors.Frame frame) {
        LEAVES.bones.clear();
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.m_91087_();
        com.hexhaki.piece.fleet.Doors.pose(frame, ship == null ? 0.0 : ship.doorAngle(socket, ship.m_9236_().m_46467_() + (double) mc.m_91296_()), LEAVES);
        return LEAVES;
    }

    /** The piece in the player's hand as it would stand where they aim it, seen through: pale green where it fits, red where it does not. */
    private static void likeness(FleetShip ship, Dockyard.Rooms rooms, Dockyard.Piece piece, PoseStack pose, MultiBufferSource buffers, int light) {
        Dockyard.Socket at = piece == null ? null : Dockyard.hung(rooms.socket(ship.furniture, FurnitureAim.place(), piece.id()), piece);
        if (at == null) {
            return;
        }
        pose.m_85836_();
        pose.m_85837_(at.x(), at.y(), at.z());
        pose.m_252781_(Axis.f_252436_.m_252977_((float) at.yaw()));
        if (at.pitch() != 0.0) {
            pose.m_252781_(Axis.f_252529_.m_252977_((float) at.pitch()));
        }
        pose.m_85837_(-0.5, -0.51, -0.5);
        try {
            com.hexhaki.piece.fleet.Doors.Frame frame = com.hexhaki.piece.fleet.Doors.frame(rooms, at.socket());
            Furnishing shown = of(frame == null ? piece.geo() : com.hexhaki.piece.fleet.Doors.geo(piece, frame), piece.texture());
            com.hexhaki.piece.fleet.Decor.Pose stands = frame == null ? DecorFx.fresh(piece.id()) : leaves(null, at.socket(), frame);
            renderer.solid(shown.texture);
            if (FurnitureAim.fits()) {
                renderer.tint(0.80F, 1.0F, 0.84F, 0.72F);
            } else {
                renderer.tint(1.0F, 0.42F, 0.40F, 0.62F);
            }
            if (stands != null) {
                stand(shown, stands, false);
            }
            renderer.render(pose, shown, buffers, net.minecraft.client.renderer.RenderType.m_110473_(shown.texture), null, light);
            if (stands != null) {
                stand(shown, stands, true);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "Furnishing.likeness");
        }
        renderer.tint();
        pose.m_85849_();
    }

    /** The parts of {@code piece} put where {@code pose} has them, or all of those back at rest. */
    private static void stand(Furnishing piece, com.hexhaki.piece.fleet.Decor.Pose pose, boolean rest) {
        MODEL.getBakedModel(piece.model); // (its bones the ones asked for by name)
        for (Map.Entry<String, double[]> e : pose.bones.entrySet()) {
            software.bernie.geckolib.cache.object.GeoBone bone = MODEL.getBone(e.getKey()).orElse(null);
            if (bone == null) {
                continue;
            }
            double[] v = e.getValue();
            bone.setRotX(rest ? 0.0F : (float) Math.toRadians(v[com.hexhaki.piece.fleet.Decor.Pose.RX]));
            bone.setRotY(rest ? 0.0F : (float) Math.toRadians(v[com.hexhaki.piece.fleet.Decor.Pose.RY]));
            bone.setRotZ(rest ? 0.0F : (float) Math.toRadians(v[com.hexhaki.piece.fleet.Decor.Pose.RZ]));
            bone.setPosX(rest ? 0.0F : (float) -v[com.hexhaki.piece.fleet.Decor.Pose.X]); // (GeckoLib shifts along x the other way)
            bone.setPosY(rest ? 0.0F : (float) v[com.hexhaki.piece.fleet.Decor.Pose.Y]);
            bone.setPosZ(rest ? 0.0F : (float) v[com.hexhaki.piece.fleet.Decor.Pose.Z]);
            bone.setScaleX(rest ? 1.0F : (float) v[com.hexhaki.piece.fleet.Decor.Pose.SX]);
            bone.setScaleY(rest ? 1.0F : (float) v[com.hexhaki.piece.fleet.Decor.Pose.SY]);
            bone.setScaleZ(rest ? 1.0F : (float) v[com.hexhaki.piece.fleet.Decor.Pose.SZ]);
            bone.setHidden(!rest && v[com.hexhaki.piece.fleet.Decor.Pose.SX] < 0.01);
        }
    }

    /** One piece drawn by itself about its own middle, wherever {@code pose} is (the ring on its line: client/fleet/DecorFx). */
    static void alone(PoseStack pose, MultiBufferSource buffers, Dockyard.Piece piece, int light) {
        if (piece == null) {
            return;
        }
        if (renderer == null) {
            renderer = new LitGeo<>(MODEL);
        }
        double[] b = piece.bounds();
        pose.m_85836_();
        pose.m_85837_(-(b[0] + b[3]) * 0.5 - 0.5, -(b[1] + b[4]) * 0.5 - 0.51, -(b[2] + b[5]) * 0.5 - 0.5);
        try {
            Furnishing shown = of(piece.geo(), piece.texture());
            renderer.light(null, null, null);
            renderer.solid(shown.texture);
            renderer.render(pose, shown, buffers, null, null, light);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "Furnishing.alone");
            // its model missing from the pack: only its line is seen
        }
        pose.m_85849_();
    }

    /**
     * 5.2.1: her chart over a piece's chart face ({@code r}: min x, top y, min z, max x, max z, in the piece's frame as drawn), a hair
     * above it, laid as the face lays the pack's chart tile (tools/dockyard_assets.chart_face: the tile's left at max x, its top at max
     * z), so her journey reads the way the chart drawn there did.
     */
    static void chart(PoseStack pose, MultiBufferSource buffers, double[] r, ResourceLocation texture, int light) {
        com.mojang.blaze3d.vertex.VertexConsumer out = buffers.m_6299_(net.minecraft.client.renderer.RenderType.m_110458_(texture));
        PoseStack.Pose last = pose.m_85850_();
        Matrix4f m = last.m_252922_();
        org.joml.Vector3f n = last.m_252943_().transform(new org.joml.Vector3f(0.0F, 1.0F, 0.0F));
        float y = (float) (r[1] + 0.008);
        corner(out, m, r[3], y, r[4], 0.0F, 0.0F, light, n);
        corner(out, m, r[0], y, r[4], 1.0F, 0.0F, light, n);
        corner(out, m, r[0], y, r[2], 1.0F, 1.0F, light, n);
        corner(out, m, r[3], y, r[2], 0.0F, 1.0F, light, n);
    }

    private static void corner(com.mojang.blaze3d.vertex.VertexConsumer out, Matrix4f m, double x, float y, double z, float u, float v, int light,
                               org.joml.Vector3f n) {
        org.joml.Vector3f p = m.transformPosition(new org.joml.Vector3f((float) x, y, (float) z));
        out.m_5954_(p.x, p.y, p.z, 1.0F, 1.0F, 1.0F, 1.0F, u, v, net.minecraft.client.renderer.texture.OverlayTexture.f_118083_, light, n.x, n.y, n.z);
    }

    /** The light on a chart: her lights' at its middle (5.2.0) where brighter than the world's. */
    static int chartLight(double[] r, Dockyard.Socket at, int light, ShipLight lights) {
        if (lights == null) {
            return light;
        }
        double cx = (r[0] + r[3]) * 0.5;
        double cz = (r[2] + r[4]) * 0.5;
        double yaw = Math.toRadians(at.yaw());
        // the piece turned as Axis.YP.rotationDegrees turns it
        double x = at.x() + cx * Math.cos(yaw) + cz * Math.sin(yaw);
        double z = at.z() - cx * Math.sin(yaw) + cz * Math.cos(yaw);
        int lit = (int) Math.round(lights.at(x, at.y() + r[1], z, 0.0, 1.0, 0.0));
        return light & 0xFFFF0000 | Math.max(light & 0xFFFF, Math.min(ShipLight.FULL, lit));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // none: a piece of furniture stands still
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        if (this.cache == null) {
            this.cache = GeckoLibUtil.createInstanceCache(this);
        }
        return this.cache;
    }

    @Override
    public double getTick(Object object) {
        return 0.0;
    }

    /** Every piece's model and the collection's one texture. */
    static final class Model extends GeoModel<Furnishing> {
        @Override
        public ResourceLocation getModelResource(Furnishing piece) {
            return piece.model;
        }

        @Override
        public ResourceLocation getTextureResource(Furnishing piece) {
            return piece.texture;
        }

        @Override
        public ResourceLocation getAnimationResource(Furnishing piece) {
            return ANIMATIONS;
        }
    }
}
