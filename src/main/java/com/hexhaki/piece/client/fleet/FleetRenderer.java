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

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.ShipLight;
import com.hexhaki.piece.fleet.ShipType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * 4.9.5: a ship of the fleet drawn: its GeckoLib model (client/fleet/FleetModel) in her frame between her last two ticks (her render space
 * is her gameplay frame: origin amidships at the waterline, +X starboard, -Z bow; turned to her heading by 180 - yaw about up, GeckoLib's
 * own block-centring undone), and the sea kept out of her hull: a depth-only plane at the waterline over the inside of her hull's outline,
 * just above and just below the water's surface (Minecraft's own water mask, as a boat's), so neither the deck's hatches nor her hold show
 * the sea's surface inside her.
 */
public class FleetRenderer extends EntityRenderer<FleetShip> {
    /** The mask's planes above and below the water's surface (blocks), its inset from her hull's skin, its steps along her length. */
    static final float MASK_GAP = 0.03F;
    static final double MASK_INSET = 0.06;
    static final double MASK_STEP = 0.25;

    private final FleetModel model;
    private final LitGeo<FleetShip> geo;
    private final ResourceLocation texture;
    /** Her hull's id: a flagship's and a design's banner sails are backed in leather (fleet/SailBacks). */
    private final String id;
    static final ResourceLocation SAIL_LEATHER = new ResourceLocation("hexhaki", "textures/piece/fleet/sail_leather.png");
    /** Her waterline's inside, a quad strip along her length: z, half width (once, from her type). */
    private double[] mask;

    public FleetRenderer(EntityRendererProvider.Context context, String id) {
        super(context);
        this.model = new FleetModel(id);
        this.geo = new LitGeo<>(this.model);
        this.id = id;
        this.texture = new ResourceLocation("hexpiece", "textures/entity/ship/" + com.hexhaki.piece.fleet.ShipTypes.atlas(id) + ".png");
    }

    @Override
    public void m_7392_(FleetShip ship, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!ship.ready()) {
            return;
        }
        if (ship.previewDesign != null && DesignTrial.draw(ship, partial, pose, buffers, light)) {
            return; // 1.8.7: the hull the shipwright's menu tries her as, in her place
        }
        this.drawn(ship, partial, pose, buffers, light);
    }

    /** She as she lies: her sea mask, her model, her furniture, her carving and her gangway. */
    void drawn(FleetShip ship, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        ship.renderPartial = partial;
        double turn = ship.frame.yaw - ship.before.yaw;
        float heading = (float) Math.toDegrees(ship.before.yaw + turn * partial);
        pose.m_85836_();
        pose.m_252781_(Axis.f_252436_.m_252977_(180.0F - heading));
        if (ship.sinkTicks == 0) {
            this.mask(ship.type, pose, buffers); // sinking, the sea comes in
        }
        // How far off her hull the viewer is: her lights and her furniture only drawn near enough to be made out (fleet/ShipDetail)
        double off = off(ship);
        // 5.2.0: her lanterns, lamps and stoves alight light her model and her furniture, vertex by vertex (client/fleet/ShipLights)
        ShipLight lights = com.hexhaki.piece.fleet.ShipDetail.lights(off) ? ShipLights.field(ship) : null;
        Matrix4f frame = new Matrix4f(pose.m_85850_().m_252922_()); // (copied: the pose is moved on below)
        pose.m_85836_();
        pose.m_85837_(-0.5, -0.51, -0.5);
        this.geo.solid(this.texture);
        this.geo.light(lights, frame, ship.hullShown); // (posed for this frame as her model is, before its first cube)
        this.backs(ship);
        this.geo.sails(ShipTextures.sails(ship));
        try {
            this.geo.render(pose, ship, buffers, null, null, light);
        } finally {
            this.geo.light(null, null, null);
        }
        this.geo.putBacks(buffers, SAIL_LEATHER);
        this.geo.putSails(buffers);
        pose.m_85849_();
        // 5.1.6: her furniture, in her frame; 5.2.4: after her model, rocking with her hull as her model does (its bone as just drawn)
        pose.m_85836_();
        hull(pose, ship.hullShown);
        if (com.hexhaki.piece.fleet.ShipDetail.furniture(off)) {
            Furnishing.draw(ship, pose, buffers, light, lights, frame);
        }
        Carving.draw(ship, pose, buffers, light, lights, frame, ShipTextures.of(ship, this.texture)); // 5.2.6: her figurehead carving
        AncientGuns.draw(ship, pose, buffers, light, lights, frame);
        pose.m_85849_();
        GangwayDraw.draw(ship, pose, buffers, light, partial);
        this.likeness(ship, pose, buffers, light);
        pose.m_85849_();
    }

    /** The bones of the gun last drawn alone, by its slot ({@link #likeness}). */
    private String gunOf = "";
    private java.util.Set<String> gunBones = java.util.Set.of();

    /** 1.8.8: the gun in the player's hand as it would stand where they aim it (client/fleet/GunHand), seen through: pale green, or red. */
    private void likeness(FleetShip ship, PoseStack pose, MultiBufferSource buffers, int light) {
        com.hexhaki.piece.fleet.GunPlaces.Aim at = com.hexhaki.piece.client.fx.Shaders.shadowPass() ? null : GunHand.ghost(ship);
        if (at == null) {
            return;
        }
        java.util.Map<String, double[]> roots = com.hexhaki.piece.fleet.GunPlaces.roots(ship.type.bare, at);
        if (!at.socket().equals(this.gunOf)) {
            this.gunOf = at.socket();
            this.gunBones = com.hexhaki.piece.fleet.GunPlaces.bones(ship.type.bare, at.socket());
        }
        this.geo.only(this.gunBones);
        this.model.ghost(at.socket(), roots);
        if (at.why() == null) {
            this.geo.tint(0.80F, 1.0F, 0.84F, 0.72F);
        } else {
            this.geo.tint(1.0F, 0.42F, 0.40F, 0.62F);
        }
        pose.m_85836_();
        pose.m_85837_(-0.5, -0.51, -0.5);
        this.geo.backs(null, 0, 0);
        this.geo.sails(null);
        ResourceLocation own = ShipTextures.of(ship, this.texture);
        try {
            this.geo.render(pose, ship, buffers, RenderType.m_110473_(own), null, light);
        } finally {
            this.geo.tint();
            this.geo.only(null);
            this.model.ghost(null, java.util.Map.of());
            pose.m_85849_();
        }
    }

    /** Her banner sails' backs in leather if she is a flagship or a design (fleet/SailBacks): her flag tiles and her atlas's size; else none. */
    void backs(FleetShip ship) {
        if (ship.type == null || !com.hexhaki.piece.fleet.SailBacks.backed(this.id, ship.type.bare.design)) {
            this.geo.backs(null, 0, 0);
            return;
        }
        ShipTextures.base(com.hexhaki.piece.fleet.ShipTypes.atlas(this.id));
        int[] size = ShipTextures.size(this.id);
        this.geo.backs(ship.type.flagTiles, size == null ? 512 : size[0], size == null ? 512 : size[1]);
    }

    /** 5.5.2: how far the viewer (this client's player) is off her hull (blocks: from her origin, less her reach; 0 aboard). */
    static double off(FleetShip ship) {
        net.minecraft.client.player.LocalPlayer p = net.minecraft.client.Minecraft.m_91087_().f_91074_;
        if (p == null) {
            return 0.0;
        }
        double dx = p.m_20185_() - ship.frame.x;
        double dy = p.m_20186_() - ship.frame.y;
        double dz = p.m_20189_() - ship.frame.z;
        return Math.max(0.0, Math.sqrt(dx * dx + dy * dy + dz * dz) - ship.radius());
    }

    /**
     * {@code pose} moved as her hull's bone ({@code bone}: fleet/ShipPose.HULL's pose) moves her model, as GeckoLib does it
     * (RenderUtils.prepMatrixForBone about her origin: moved, turned about z, y, x, scaled): fleet/ShipPose.swayed's.
     */
    static void hull(PoseStack pose, double[] bone) {
        pose.m_85837_(-bone[3] / 16.0, bone[4] / 16.0, bone[5] / 16.0);
        if (bone[2] != 0.0) {
            pose.m_252781_(Axis.f_252403_.m_252977_((float) Math.toDegrees(bone[2])));
        }
        if (bone[1] != 0.0) {
            pose.m_252781_(Axis.f_252436_.m_252977_((float) Math.toDegrees(bone[1])));
        }
        if (bone[0] != 0.0) {
            pose.m_252781_(Axis.f_252529_.m_252977_((float) Math.toDegrees(bone[0])));
        }
        pose.m_85841_((float) bone[6], (float) bone[7], (float) bone[8]);
    }

    /** From a place of her frame to where it is drawn now, from her own place in the world ({@code Entity.getPosition}): her heading and her hull's rocking. */
    public static Matrix4f deck(FleetShip ship, float partial) {
        PoseStack pose = new PoseStack();
        double turn = ship.frame.yaw - ship.before.yaw;
        pose.m_252781_(Axis.f_252436_.m_252977_(180.0F - (float) Math.toDegrees(ship.before.yaw + turn * partial)));
        hull(pose, ship.hullShown);
        return pose.m_85850_().m_252922_();
    }

    /**
     * 5.1.2: her model drawn for a menu (the shipwright's counter's stage, client/fleet/CounterScreen): in her own frame, about her own
     * origin, as {@code pose} turns and scales her; no water mask (there is no sea in a menu).
     */
    public void menu(FleetShip ship, PoseStack pose, MultiBufferSource buffers, int light) {
        ship.renderPartial = 1.0F;
        this.geo.solid(this.texture);
        pose.m_85836_();
        pose.m_85836_();
        pose.m_85837_(-0.5, -0.51, -0.5);
        this.backs(ship);
        this.geo.sails(ShipTextures.sails(ship));
        this.geo.render(pose, ship, buffers, null, null, light);
        this.geo.putBacks(buffers, SAIL_LEATHER);
        this.geo.putSails(buffers);
        pose.m_85849_();
        hull(pose, ship.hullShown); // 5.2.4: her furniture rocks with her hull
        Furnishing.draw(ship, pose, buffers, light, null, null);
        Carving.draw(ship, pose, buffers, light, null, null, ShipTextures.of(ship, this.texture)); // 5.2.6
        AncientGuns.draw(ship, pose, buffers, light, null, null);
        pose.m_85849_();
    }

    /** The water mask: her waterline's inside, both faces, just above and just below the surface. */
    void mask(ShipType type, PoseStack pose, MultiBufferSource buffers) {
        if (this.mask == null) {
            this.mask = strip(type);
        }
        double[] m = this.mask;
        if (m.length < 4) {
            return;
        }
        VertexConsumer vc = buffers.m_6299_(RenderType.m_110478_());
        Matrix4f mat = pose.m_85850_().m_252922_();
        for (float y : new float[] {MASK_GAP, -MASK_GAP}) {
            for (int i = 0; i + 3 < m.length; i += 2) {
                float z0 = (float) m[i];
                float w0 = (float) m[i + 1];
                float z1 = (float) m[i + 2];
                float w1 = (float) m[i + 3];
                // seen from above
                vc.m_252986_(mat, -w0, y, z0).m_5752_();
                vc.m_252986_(mat, -w1, y, z1).m_5752_();
                vc.m_252986_(mat, w1, y, z1).m_5752_();
                vc.m_252986_(mat, w0, y, z0).m_5752_();
                // seen from below
                vc.m_252986_(mat, w0, y, z0).m_5752_();
                vc.m_252986_(mat, w1, y, z1).m_5752_();
                vc.m_252986_(mat, -w1, y, z1).m_5752_();
                vc.m_252986_(mat, -w0, y, z0).m_5752_();
            }
        }
    }

    /** Her hull's half width at the waterline along her length, inset: z0, w0, z1, w1, ... where she has a hull there. */
    static double[] strip(ShipType type) {
        java.util.List<Double> out = new java.util.ArrayList<>();
        for (double z = type.minZ; z <= type.maxZ + 1e-9; z += MASK_STEP) {
            double w = type.halfWidth(z, 0.0) - MASK_INSET;
            if (w > 0.0) {
                out.add(z);
                out.add(w);
            }
        }
        double[] a = new double[out.size()];
        for (int i = 0; i < a.length; i++) {
            a[i] = out.get(i);
        }
        return a;
    }

    @Override
    public ResourceLocation m_5478_(FleetShip ship) {
        return this.texture;
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            for (java.util.Map.Entry<String, net.minecraftforge.registries.RegistryObject<net.minecraft.world.entity.EntityType<FleetShip>>> e
                : PieceEntities.FLEET.entrySet()) {
                String ship = e.getKey();
                event.registerEntityRenderer(e.getValue().get(), c -> new FleetRenderer(c, ship));
            }
            event.registerEntityRenderer(PieceEntities.FLEET_SHOT.get(), ShotRenderer::new);
            event.registerEntityRenderer(PieceEntities.FLEET_CRATE.get(), CrateRenderer::new); // 5.4.3
            event.registerEntityRenderer(PieceEntities.FLEET_CRATE_HOOK.get(), CrateHookRenderer::new);
            event.registerEntityRenderer(PieceEntities.FLEET_BOARDING_HOOK.get(), BoardingHookRenderer::new); // 5.4.9
            event.registerEntityRenderer(PieceEntities.WHIRLPOOL.get(), WhirlpoolRenderer::new); // 6.0.8
            event.registerEntityRenderer(PieceEntities.BURIED_CHEST.get(), com.hexhaki.piece.client.treasure.BuriedChestRenderer::new); // 5.4.4
            event.registerEntityRenderer(PieceEntities.ISLAND_FLAG.get(), com.hexhaki.piece.client.siege.IslandFlagRenderer::new);
        }
    }
}
