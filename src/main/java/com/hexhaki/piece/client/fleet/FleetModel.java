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

import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.ShipClips;
import com.hexhaki.piece.fleet.ShipPose;
import com.hexhaki.piece.fleet.ShipType;
import java.util.List;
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
    /** 5.2.6: her own figurehead's bone (every hull has one: the owner's carvings take its place, client/fleet/Carving). */
    static final String FIGUREHEAD = "figurehead";
    private final String id;
    private final ResourceLocation model;
    private final ResourceLocation texture;
    private final ResourceLocation animations;
    /** 5.0.4: her pose by her fitted type and rig (her guns and her rig's clips), her rigs' models and clips. */
    private final Map<String, ShipPose> poses = new java.util.LinkedHashMap<>(16, 0.75F, true) {
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, ShipPose> eldest) {
            return this.size() > MOST_POSES;
        }
    };
    /** The poses kept (1.8.8: a gun may stand anywhere, so there is no end of them). */
    static final int MOST_POSES = 64;
    /** 1.8.8: the slot whose gun alone is being drawn as it would stand (FleetRenderer.likeness), and how its roots are moved; null: she herself. */
    private String ghost;
    private Map<String, double[]> ghostRoots = Map.of();

    void ghost(String socket, Map<String, double[]> roots) {
        this.ghost = socket;
        this.ghostRoots = roots;
    }
    private final Map<String, ResourceLocation> resources = new java.util.HashMap<>();
    private float[] gunYaw = new float[0];
    private float[] gunPitch = new float[0];
    private double[] since = new double[0];

    public FleetModel(String id) {
        this.id = id;
        this.model = new ResourceLocation("hexpiece", "geo/" + id + ".geo.json");
        this.texture = new ResourceLocation("hexpiece", "textures/entity/ship/" + com.hexhaki.piece.fleet.ShipTypes.atlas(id) + ".png");
        this.animations = new ResourceLocation("hexpiece", "animations/" + id + ".animation.json");
    }

    /** A resource named as the catalog names it ("hexpiece:geo/rigs/x.geo.json"), made once. */
    private ResourceLocation resource(String name) {
        return this.resources.computeIfAbsent(name, n -> {
            int colon = n.indexOf(':');
            return new ResourceLocation(n.substring(0, colon), n.substring(colon + 1));
        });
    }

    @Override
    public ResourceLocation getModelResource(FleetShip ship) {
        ShipType.Rig rig = ship.type.rig(ship.rig);
        return rig == null || "working".equals(rig.id()) ? this.model : this.resource(rig.geo());
    }

    @Override
    public ResourceLocation getTextureResource(FleetShip ship) {
        // 5.0.5: her own paint and flag (or the menu's trial of them) on her own texture; the pack's atlas while she looks as built
        return ShipTextures.of(ship, this.texture);
    }

    @Override
    public ResourceLocation getAnimationResource(FleetShip ship) {
        ShipType.Rig rig = ship.type.rig(ship.rig);
        return rig == null || "working".equals(rig.id()) ? this.animations : this.resource(rig.animation());
    }

    /** Her clips' name (ShipClips: under assets/hexpiece/animations/) for her rig. */
    private String clips(FleetShip ship) {
        ShipType.Rig rig = ship.type.rig(ship.rig);
        if (rig == null || "working".equals(rig.id())) {
            return this.id;
        }
        String a = rig.animation().substring(rig.animation().indexOf(':') + 1);
        return a.substring("animations/".length(), a.length() - ".animation.json".length());
    }

    @Override
    public void setCustomAnimations(FleetShip ship, long instanceId, AnimationState<FleetShip> state) {
        String key = ship.type.installed + "|" + ship.rig + (ship.type.gunPlaces.isEmpty() ? "" : "|" + ship.type.gunPlaces);
        ShipPose pose = this.poses.computeIfAbsent(key, k -> new ShipPose(ship.type, ShipClips.get(this.clips(ship))));
        int guns = ship.gunYaw.length;
        if (this.gunYaw.length != guns) {
            this.gunYaw = new float[guns];
            this.gunPitch = new float[guns];
            this.since = new double[guns];
        }
        // 5.0.4: what she carries shown, what she does not hidden (the model holds every fitting: tools/fleet_merge.py)
        for (ShipType.Slot slot : ship.type.slots) {
            boolean on = ship.type.installed.contains(slot.socket()) && !ship.ancients.containsKey(slot.socket()); // (an ancient cannon stands there: client/fleet/AncientGuns)
            for (String name : slot.bones()) {
                GeoBone bone = this.getBone(name).orElse(null);
                if (bone != null) {
                    bone.setHidden(!on);
                }
            }
        }
        for (Map.Entry<String, Map<String, List<String>>> slot : ship.type.optionBones.entrySet()) {
            String chosen = ship.options.getOrDefault(slot.getKey(), "default");
            for (Map.Entry<String, List<String>> choice : slot.getValue().entrySet()) {
                boolean on = choice.getKey().equals(chosen);
                for (String name : choice.getValue()) {
                    GeoBone bone = this.getBone(name).orElse(null);
                    if (bone != null) {
                        bone.setHidden(!on);
                    }
                }
            }
        }
        // 5.4.2: the starters' jib never drawn (ShipPose.GONE: the owner's "weird sail in between the sails")
        for (String name : com.hexhaki.piece.fleet.ShipPose.GONE) {
            GeoBone gone = this.getBone(name).orElse(null);
            if (gone != null) {
                gone.setHidden(true);
            }
        }
        // 5.5.4: her hull shell's bones shown, every other shell's hidden (her model holds them all: tools/hull_shells.py)
        if (!ship.type.shellBones.isEmpty()) {
            java.util.List<String> worn = ship.drawnShellBones(); // (the shipwright's menu may be trying one on her)
            for (String name : ship.type.shellBones) {
                GeoBone bone = this.getBone(name).orElse(null);
                if (bone != null) {
                    bone.setHidden(!worn.contains(name));
                }
            }
        }
        // 5.2.6: her own figurehead (its bone's cubes and the look's choices under it) hidden while she wears a carving
        // (client/fleet/Carving draws it in its place); hidden, a bone hides its children too (GeckoLib's GeoBone.setHidden)
        GeoBone head = this.getBone(FIGUREHEAD).orElse(null);
        if (head != null) {
            String carving = ship.drawnFigurehead();
            head.setHidden(carving != null && !carving.isEmpty());
        }
        float t = ship.renderPartial;
        double now = ship.age + t;
        for (int g = 0; g < this.gunYaw.length; g++) {
            this.gunYaw[g] = ship.gunYawO[g] + (ship.gunYaw[g] - ship.gunYawO[g]) * t;
            this.gunPitch[g] = ship.gunPitchO[g] + (ship.gunPitch[g] - ship.gunPitchO[g]) * t;
            this.since[g] = (now - ship.gunFiredAt[g]) / 20.0;
        }
        Map<String, double[]> bones = pose.compute(now / 20.0, ship.speedShown, ship.sailShownO + (ship.sailShown - ship.sailShownO) * t,
            ship.anchorShownO + (ship.anchorShown - ship.anchorShownO) * t, ship.rudderShownO + (ship.rudderShown - ship.rudderShownO) * t,
            this.gunYaw, this.gunPitch, this.since, (now - ship.hurtAt) / 20.0, ship.sinkTicks > 0 ? (ship.sinkTicks - 1 + t) / 20.0 : -1.0);
        for (int g = 0; g < this.gunYaw.length; g++) {
            ship.gunSlid[g] = pose.slid(g); // (an ancient cannon's light leaves the barrel where it is drawn: client/ancient/AncientFx)
        }
        double[] hull = bones.get(com.hexhaki.piece.fleet.ShipPose.HULL);
        if (hull != null) {
            System.arraycopy(hull, 0, ship.hullShown, 0, 9); // 5.2.4: her furniture sways with her (client/fleet/FleetRenderer)
        }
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
        if (this.ghost != null) {
            for (String name : ship.type.bare.slot(this.ghost).bones()) {
                GeoBone bone = this.getBone(name).orElse(null);
                if (bone != null) {
                    bone.setHidden(false);
                }
            }
            for (Map.Entry<String, double[]> e : this.ghostRoots.entrySet()) {
                GeoBone bone = this.getBone(e.getKey()).orElse(null);
                if (bone != null) {
                    double[] m = e.getValue();
                    bone.setRotY((float) m[0]);
                    bone.setPosX((float) (-m[1] * 16.0));
                    bone.setPosY((float) (m[2] * 16.0));
                    bone.setPosZ((float) (m[3] * 16.0));
                }
            }
        }
    }
}
