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
 * 5.1.6 (the owner's cabin collection, its Integration.md: "For local vertex p in blocks, apply shipTransform *
 * translate(socket.position_blocks) * rotateY(socket.yaw_degrees) * p ... through the existing Gecko renderer"): a ship's furniture
 * drawn in her frame, each piece the collection's own GeckoLib model (assets/hexpiece/geo/dockyard, its lit one for a stove alight) on
 * the collection's texture, at its place and turned by its place's yaw, exactly as fleet/Dockyard places its solid and aims at it.
 * One stand-in a model (no controllers: a piece does not move).
 */
final class Furnishing implements GeoAnimatable {
    static final ResourceLocation TEXTURE = new ResourceLocation("hexpiece", "textures/dockyard.png");
    /** Never fetched (no controllers), but GeckoLib asks: one of the fleet's own clips. */
    static final ResourceLocation ANIMATIONS = new ResourceLocation("hexpiece", "animations/cinderfin_sloop.animation.json");
    /** A stove alight is lit from within: its block light raised to the full (its fire glows in a dark hold). */
    static final int LIT = 0xF0;

    private static final Map<String, Furnishing> MODELS = new HashMap<>();
    private static LitGeo<Furnishing> renderer;

    final ResourceLocation model;
    private AnimatableInstanceCache cache;

    private Furnishing(ResourceLocation model) {
        this.model = model;
    }

    /** The stand-in for a model named as the collection names it ("hexpiece:geo/dockyard/x.geo.json"). */
    static Furnishing of(String geo) {
        return MODELS.computeIfAbsent(geo, g -> {
            int colon = g.indexOf(':');
            return new Furnishing(colon < 0 ? new ResourceLocation("hexpiece", g) : new ResourceLocation(g.substring(0, colon), g.substring(colon + 1)));
        });
    }

    /**
     * Her furniture drawn: {@code pose} is her frame (turned to her heading about her origin, before GeckoLib's block centring is undone
     * for her hull), as client/fleet/FleetRenderer has it for her own model.
     */
    static void draw(FleetShip ship, PoseStack pose, MultiBufferSource buffers, int light, ShipLight lights, Matrix4f frame) {
        if (ship.furniture.isEmpty()) {
            return;
        }
        Dockyard.Rooms rooms = ship.rooms();
        if (rooms == null) {
            return;
        }
        if (renderer == null) {
            renderer = new LitGeo<>(new Model());
        }
        renderer.light(lights, frame); // 5.2.0: her lights on her furniture (a lamp alight is its own light, full)
        for (Map.Entry<String, String> e : ship.furniture.entrySet()) {
            Dockyard.Piece piece = Dockyard.piece(e.getValue());
            Dockyard.Socket at = Dockyard.hung(rooms.socket(e.getKey()), piece); // 5.1.8: a wall's piece against its wall
            if (at == null || piece == null) {
                continue;
            }
            boolean lit = piece.litGeo() != null && ship.lit.contains(e.getKey());
            // 5.2.0: a lamp alight glows, its whole model at the full (it is the light)
            boolean glows = lit || Dockyard.LAMP.equals(piece.behavior()) && !ship.dark.contains(e.getKey());
            pose.m_85836_();
            pose.m_85837_(at.x(), at.y(), at.z());
            pose.m_252781_(Axis.f_252436_.m_252977_((float) at.yaw()));
            pose.m_85837_(-0.5, -0.51, -0.5); // GeoObjectRenderer centres a model on a block: undone
            try {
                renderer.render(pose, of(lit ? piece.litGeo() : piece.geo()), buffers, null, null, glows ? light | LIT : light);
            } catch (RuntimeException failure) {
                // a model missing from the pack: that piece is not drawn, never her whole ship
            }
            pose.m_85849_();
        }
        renderer.light(null, null);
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
            return TEXTURE;
        }

        @Override
        public ResourceLocation getAnimationResource(Furnishing piece) {
            return ANIMATIONS;
        }
    }
}
