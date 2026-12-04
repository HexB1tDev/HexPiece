package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.ShipClips;
import com.hexhaki.piece.fleet.ShipPose;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/**
 * 4.9.5: a ship of the fleet as the owner's GeckoLib model (assets/hexpiece/geo, textures/entity/ship, animations), her bones laid every
 * frame from her state between her last two ticks by fleet/ShipPose (her own clips sampled by hand: no GeckoLib controller).
 */
public class FleetModel extends GeoModel<FleetShip> {
    private final String id;
    private final ResourceLocation model;
    private final ResourceLocation texture;
    private final ResourceLocation animations;
    private ShipPose pose;
    private float[] gunYaw;
    private float[] gunPitch;
    private double[] since;

    public FleetModel(String id) {
        this.id = id;
        this.model = new ResourceLocation("hexpiece", "geo/" + id + ".geo.json");
        this.texture = new ResourceLocation("hexpiece", "textures/entity/ship/" + id + ".png");
        this.animations = new ResourceLocation("hexpiece", "animations/" + id + ".animation.json");
    }

    @Override
    public ResourceLocation getModelResource(FleetShip ship) {
        return this.model;
    }

    @Override
    public ResourceLocation getTextureResource(FleetShip ship) {
        return this.texture;
    }

    @Override
    public ResourceLocation getAnimationResource(FleetShip ship) {
        return this.animations;
    }

    @Override
    public void setCustomAnimations(FleetShip ship, long instanceId, AnimationState<FleetShip> state) {
        if (this.pose == null) {
            this.pose = new ShipPose(ship.type, ShipClips.get(this.id));
            int guns = ship.type.guns.size();
            this.gunYaw = new float[guns];
            this.gunPitch = new float[guns];
            this.since = new double[guns];
        }
        float t = ship.renderPartial;
        double now = ship.age + t;
        for (int g = 0; g < this.gunYaw.length; g++) {
            this.gunYaw[g] = ship.gunYawO[g] + (ship.gunYaw[g] - ship.gunYawO[g]) * t;
            this.gunPitch[g] = ship.gunPitchO[g] + (ship.gunPitch[g] - ship.gunPitchO[g]) * t;
            this.since[g] = (now - ship.gunFiredAt[g]) / 20.0;
        }
        Map<String, double[]> bones = this.pose.compute(now / 20.0, ship.speedShown, ship.sailShownO + (ship.sailShown - ship.sailShownO) * t,
            ship.anchorShownO + (ship.anchorShown - ship.anchorShownO) * t, ship.rudderShownO + (ship.rudderShown - ship.rudderShownO) * t,
            this.gunYaw, this.gunPitch, this.since, (now - ship.hurtAt) / 20.0, ship.sinkTicks > 0 ? (ship.sinkTicks - 1 + t) / 20.0 : -1.0);
        for (Map.Entry<String, double[]> e : bones.entrySet()) {
            GeoBone bone = this.getBone(e.getKey()).orElse(null);
            if (bone == null) {
                continue;
            }
            double[] p = e.getValue();
            bone.setRotX((float) p[0]);
            bone.setRotY((float) p[1]);
            bone.setRotZ((float) p[2]);
            bone.setPosX((float) p[3]);
            bone.setPosY((float) p[4]);
            bone.setPosZ((float) p[5]);
            bone.setScaleX((float) p[6]);
            bone.setScaleY((float) p[7]);
            bone.setScaleZ((float) p[8]);
        }
    }
}
