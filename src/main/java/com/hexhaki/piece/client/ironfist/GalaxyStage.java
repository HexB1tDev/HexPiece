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
package com.hexhaki.piece.client.ironfist;

import com.hexhaki.HexHaki;
import com.hexhaki.piece.client.ClipPace;
import com.hexhaki.piece.client.galaxy.GalaxyVisuals;
import com.hexhaki.piece.ironfist.GalaxyClock;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Galaxy Impact's body and effects on every client: one {@link GalaxyVisuals} per caster and cast (client/galaxy), played on the
 * caster's move layer in place of a clip and fed before every frame from the move's own phases as GalaxyFx knows them (S2CUoFx from
 * server/IronFist). The visual only follows the move: its clock comes from {@link GalaxyClock#track} (the punch at the server's punch,
 * the beam's arrival at the force's landing), its size from the charge the keys earned, held from the run's end on, its pulse from a key
 * already accepted. The ascent and descent are the move's own (the server carries the body; the visual adds no lift of its own).
 * <p>A visual ends once, when its track runs out, when the move is cut short, when the caster dies, is replaced or leaves sight, on a
 * change of world or a disconnect, or when its clip or renderer fails; it then leaves the layer only if it is still the one playing
 * there, and the move itself goes on unchanged.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class GalaxyStage {
    /** The move layer the original plays its clips on (ClipPace's and the sword clips' layer). */
    static final ResourceLocation LAYER = HexHaki.id("haki_layer");
    /** Ticks the emitter outlives the longest move (the landing's recovery and a margin). */
    static final int MARGIN = (int) GalaxyClock.SETTLE + 40;

    /** One run's visual: the instance, the body and layer it plays on, the charge shown and when it was last eased. */
    static final class Show {
        final GalaxyVisuals visual;
        final AbstractClientPlayer body;
        final ModifierLayer<IAnimation> layer;
        double charge = -1.0;
        double last;
        boolean closed;

        Show(GalaxyVisuals visual, AbstractClientPlayer body, ModifierLayer<IAnimation> layer) {
            this.visual = visual;
            this.body = body;
            this.layer = layer;
        }
    }

    private GalaxyStage() {
    }

    @SuppressWarnings("unchecked")
    static ModifierLayer<IAnimation> layer(AbstractClientPlayer body) {
        IAnimation layer = PlayerAnimationAccess.getPlayerAssociatedData(body).get(LAYER);
        return layer instanceof ModifierLayer<?> modifier ? (ModifierLayer<IAnimation>) modifier : null;
    }

    /** Whether {@code playing} is {@code visual}, or a pace wrapped round it (client/ClipPace, a blow held on contact). */
    static boolean ours(IAnimation playing, GalaxyVisuals visual) {
        return playing == visual || ClipPace.inner(playing) == visual;
    }

    /** Every run's visual fed for the frame about to be drawn, before the camera, the bodies and the particles. */
    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START || GalaxyFx.RUNS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        float partial = event.renderTickTime;
        for (GalaxyFx.Run r : GalaxyFx.RUNS.values()) {
            try {
                feed(level, r, partial);
            } catch (RuntimeException | LinkageError e) {
                // the visual alone is dropped: the move goes on without it
                System.getLogger("hexhaki").log(System.Logger.Level.ERROR, "Galaxy Impact visual failed", e);
                end(r);
            }
        }
    }

    static void feed(ClientLevel level, GalaxyFx.Run r, float partial) {
        Show s = r.show;
        if (s != null && s.closed) {
            return;
        }
        Entity user = level.m_6815_(r.user);
        if (!(user instanceof AbstractClientPlayer body) || !body.m_6084_() || s != null && s.body != body) {
            end(r);
            return;
        }
        double now = GalaxyFx.clock() + partial;
        double t = now - r.born;
        double release = r.release < 0 ? Double.NaN : r.release - r.born;
        double punch = r.punch < 0 ? Double.NaN : r.punch - r.born;
        double tick = GalaxyClock.track(t, release, punch, r.power, r.drop);
        if (tick >= GalaxyClock.END) {
            end(r);
            return;
        }
        boolean first = s == null;
        if (first) {
            if (r.tried) {
                return;
            }
            r.tried = true;
            GalaxyVisuals visual = GalaxyVisuals.create(level, "slim".equals(body.m_108564_()), false, r.longest + MARGIN);
            if (visual == null) {
                return;
            }
            s = new Show(visual, body, layer(body));
            r.show = s;
        }
        double target = GalaxyClock.charge(t, release, r.hits);
        s.charge = s.charge < 0.0 ? target : GalaxyClock.ease(s.charge, target, t - s.last);
        s.last = t;
        double pulse = r.lastHit < 0 ? 0.0 : GalaxyClock.pulse(now - r.lastHit);
        Vec3 feet = body.m_20318_(partial);
        double turn = Math.IEEEremainder(body.f_20883_ - body.f_20884_, 360.0);
        double bodyYaw = body.f_20884_ + turn * partial;
        double aimYaw = Math.toDegrees(Math.atan2(-r.facing.f_82479_, r.facing.f_82481_));
        // the punch goes straight down to the ground under the fist: the ground under the start until the server names the point struck
        Vec3 aim = r.struck != null ? r.struck : new Vec3(feet.f_82479_, r.feet.f_82480_, feet.f_82481_);
        // the leap's dust raised from the ground the body left (the ascent is the move's own, far higher than the clip's)
        s.visual.sample(tick, s.charge, pulse, feet, bodyYaw, aimYaw, aim, r.feet);
        if (!s.visual.isActive()) {
            end(r);
            return;
        }
        if (s.layer != null) {
            IAnimation playing = s.layer.getAnimation();
            if (first || playing == null || !playing.isActive() && !ours(playing, s.visual)) {
                s.layer.setAnimation(s.visual);
            }
        }
        if (first) {
            s.visual.startParticles();
        }
    }

    /** Where {@code r}'s fist is drawn this frame (framing for GalaxyFx's shots), or null. */
    static Vec3 fist(GalaxyFx.Run r) {
        Show s = r.show;
        return s == null || s.closed ? null : s.visual.fist();
    }

    /** {@code r}'s visual ended (once): off its layer if still the one playing there, its effects gone. */
    static void end(GalaxyFx.Run r) {
        r.tried = true;
        Show s = r.show;
        if (s == null || s.closed) {
            return;
        }
        s.closed = true;
        try {
            if (s.layer != null && ours(s.layer.getAnimation(), s.visual)) {
                s.layer.setAnimation(null);
            }
        } finally {
            s.visual.close();
        }
    }
}
