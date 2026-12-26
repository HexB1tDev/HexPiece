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
import com.hexhaki.piece.fleet.Figureheads;
import com.hexhaki.piece.fleet.ShipLight;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 5.2.6: her figurehead carving (fleet/Figureheads) drawn on her bow: a model fitted to her hull (its cubes in her own frame already), at
 * her origin and moved with her hull's bone exactly as her own figurehead is (every hull's {@code figurehead} bone and its parents pivot at
 * her origin, unturned: tools/figureheads.py checks it; 1.8.7: a design wears another hull's, moved to her bow: ShipType.carvings), on her own texture as painted (client/fleet/ShipTextures: her paint and livery on
 * it too) and lit by her lights as her model is. Her own figurehead bone is hidden meanwhile (client/fleet/FleetModel). One stand-in a
 * model (no controllers: a carving does not move of itself).
 */
final class Carving implements GeoAnimatable {
    private static final Map<String, Carving> MODELS = new HashMap<>();
    private static LitGeo<Carving> renderer;

    final ResourceLocation model;
    /** Her hull's atlas as the pack gives it (client/fleet/SolidPixels). */
    private final ResourceLocation atlas;
    /** Her texture as drawn now (set before each draw: the render thread alone draws). */
    ResourceLocation texture;
    private AnimatableInstanceCache cache;

    private Carving(ResourceLocation model, String hull) {
        this.model = model;
        this.atlas = new ResourceLocation("hexpiece", "textures/entity/ship/" + com.hexhaki.piece.fleet.ShipTypes.atlas(hull) + ".png");
    }

    /**
     * Her carving drawn, if she wears one: {@code pose} is her frame moved as her hull's bone moves her model
     * (client/fleet/FleetRenderer.hull), {@code texture} hers as drawn, {@code lights}/{@code frame} her lights (null: none).
     */
    static void draw(FleetShip ship, PoseStack pose, MultiBufferSource buffers, int light, ShipLight lights, Matrix4f frame,
                     ResourceLocation texture) {
        String id = ship.drawnFigurehead();
        if (id == null || id.isEmpty() || Figureheads.get(id) == null) {
            return;
        }
        com.hexhaki.piece.fleet.ShipType bare = ship.type.bare;
        String geo = Figureheads.geo(bare.carvings, id);
        Carving carving = MODELS.computeIfAbsent(geo, g -> new Carving(Furnishing.location(g), bare.carvings));
        carving.texture = texture;
        if (renderer == null) {
            renderer = new LitGeo<>(new Model());
        }
        renderer.solid(carving.atlas);
        renderer.light(lights, frame, ship.hullShown);
        pose.m_85836_();
        // GeoObjectRenderer centres a model on a block: undone, as for her own; 1.8.7: a design's carving set on her own bow
        pose.m_85837_(bare.carvingAt[0] - 0.5, bare.carvingAt[1] - 0.51, bare.carvingAt[2] - 0.5);
        try {
            renderer.render(pose, carving, buffers, null, null, light);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "Carving.draw");
            // a model missing from the pack: her carving is not drawn, never her whole ship
        } finally {
            renderer.light(null, null, null);
            pose.m_85849_();
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // none: a carving moves only with her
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

    /** Every carving's model, on her texture as drawn. */
    static final class Model extends GeoModel<Carving> {
        @Override
        public ResourceLocation getModelResource(Carving carving) {
            return carving.model;
        }

        @Override
        public ResourceLocation getTextureResource(Carving carving) {
            return carving.texture;
        }

        @Override
        public ResourceLocation getAnimationResource(Carving carving) {
            return Furnishing.ANIMATIONS;
        }
    }
}
