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

import com.hexhaki.piece.ancient.AncientFit;
import com.hexhaki.piece.ancient.AncientGun;
import com.hexhaki.piece.ancient.AncientMount;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.ShipLight;
import com.hexhaki.piece.fleet.ShipType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The ancient cannons drawn on a ship, each its own model (assets/hexpiece/geo/cannons) on a carriage of its own where ancient/AncientMount has
 * it: turned, laid and run back as the gun whose place it took, whose own bones are hidden meanwhile (client/fleet/FleetModel). Its light
 * leaves the glass in its mouth (ancient/Bore), measured on the same mount. One stand-in a cannon, put back at rest after each.
 */
final class AncientGuns implements GeoAnimatable {
    private static final Map<AncientGun, AncientGuns> ALL = new EnumMap<>(AncientGun.class);
    private static final Model MODEL = new Model();
    private static LitGeo<AncientGuns> renderer;

    final ResourceLocation model;
    final ResourceLocation texture;
    private AnimatableInstanceCache cache;

    private AncientGuns(AncientGun gun) {
        this.model = new ResourceLocation("hexpiece", "geo/cannons/" + gun.model + ".geo.json");
        this.texture = new ResourceLocation("hexpiece", "textures/entity/cannons/" + gun.model + ".png");
    }

    /**
     * Hers drawn: {@code pose} is her frame moved as her hull's bone moves her model (client/fleet/FleetRenderer.hull), {@code lights} and
     * {@code frame} her lights (null: none).
     */
    static void draw(FleetShip ship, PoseStack pose, MultiBufferSource buffers, int light, ShipLight lights, Matrix4f frame) {
        if (ship.ancients.isEmpty()) {
            return;
        }
        if (renderer == null) {
            renderer = new LitGeo<>(MODEL);
        }
        renderer.light(lights, frame, ship.hullShown);
        float t = ship.renderPartial;
        for (Map.Entry<String, AncientFit> e : ship.ancients.entrySet()) {
            int g = ship.gunAt(e.getKey());
            if (g < 0 || !AncientMount.takes(ship.type, ship.type.guns.get(g))) {
                continue;
            }
            ShipType.Gun gun = ship.type.guns.get(g);
            AncientGuns shown = ALL.computeIfAbsent(e.getValue().gun, AncientGuns::new);
            double[] foot = AncientMount.foot(ship.type, gun);
            float size = (float) AncientMount.size(ship.type, gun);
            pose.m_85836_();
            pose.m_85837_(foot[0], foot[1], foot[2]);
            pose.m_252781_(Axis.f_252436_.m_252977_((float) AncientMount.heading(gun) + ship.gunYawO[g] + (ship.gunYaw[g] - ship.gunYawO[g]) * t));
            pose.m_85841_(size, size, size);
            pose.m_85837_(-0.5, -0.51, -0.5); // GeoObjectRenderer centres a model on a block: undone
            try {
                renderer.solid(shown.texture);
                stand(shown, Math.toRadians(ship.gunPitchO[g] + (ship.gunPitch[g] - ship.gunPitchO[g]) * t), ship.gunSlid[g] / size);
                renderer.render(pose, shown, buffers, null, null, light);
                stand(shown, 0.0, 0.0);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "AncientGuns.draw");
                // a model missing from the pack: that cannon is not drawn, never her whole ship
            }
            pose.m_85849_();
        }
        renderer.light(null, null, null);
    }

    /** Its barrel laid {@code up} (radians) and run back {@code back} blocks at its own size. */
    private static void stand(AncientGuns shown, double up, double back) {
        MODEL.getBakedModel(shown.model); // (its bones the ones asked for by name)
        GeoBone pitch = MODEL.getBone(AncientMount.PITCH).orElse(null);
        GeoBone slide = MODEL.getBone(AncientMount.SLIDE).orElse(null);
        if (pitch != null) {
            pitch.setRotX((float) up);
        }
        if (slide != null) {
            slide.setPosZ((float) (back * 16.0));
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // none: it moves as her gun does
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

    /** Every cannon's model on its own texture. */
    static final class Model extends GeoModel<AncientGuns> {
        @Override
        public ResourceLocation getModelResource(AncientGuns gun) {
            return gun.model;
        }

        @Override
        public ResourceLocation getTextureResource(AncientGuns gun) {
            return gun.texture;
        }

        @Override
        public ResourceLocation getAnimationResource(AncientGuns gun) {
            return Furnishing.ANIMATIONS;
        }
    }
}
