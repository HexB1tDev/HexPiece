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
package com.hexhaki.piece.server;

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.gun.BulletItem;
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.gun.GunAnims;
import com.hexhaki.piece.gun.GunItem;
import com.hexhaki.piece.gun.GunRules;
import com.hexhaki.piece.gun.GunSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CGun;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The guns on the server: one bullet at a time, loaded again by itself. Anyone holding a gun in the main hand: taken in hand it is spun into
 * the relaxed hold ({@link GunAnims#DRAW}), up while its owner looks down it ({@link GunAnims#RAISED}); M1 ({@code network/C2SGun}, with the point under the crosshair) from the hold, loaded, raises
 * it ({@link GunAnims#FIRE}, the clip of the look's pitch) and {@link GunRules#AIM} ticks later fires one ball ({@link GunShots}); {@link
 * GunRules#RELOAD_FROM} ticks after that the reload plays ({@link GunAnims#RELOAD}) and at its end it is loaded again. Put away mid-reload,
 * it comes back empty and reloads after its draw. Every shot takes a bullet from its owner's pack (gun/BulletItem; none in creative);
 * without one the gun only clicks, and it is loaded again as soon as there are some. What it is doing goes to everyone near ({@link S2CGun}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class GunServer {
    /** Ticks between two clicks of a gun with nothing to fire, while M1 is held down. */
    private static final int CLICK_REST = 12;

    private static final Map<UUID, Hold> HOLDS = WorldMemory.of(new HashMap<>());

    static final class Hold {
        int gun = -1;
        int anim = GunAnims.NONE;
        int start;
        boolean empty;
        boolean fired;
        Vec3 aim;
        /** When it last clicked on nothing. */
        int clicked = -CLICK_REST;
    }

    private GunServer() {
    }

    /** When the shot {@code player} has pulled the trigger of leaves the barrel; -1: none is on its way. */
    static long fires(ServerPlayer player, long now) {
        Hold hold = HOLDS.get(player.m_20148_());
        if (hold == null || hold.gun < 0 || hold.fired || !GunAnims.firing(hold.anim)) {
            return -1;
        }
        return now + Math.max(0, Gun.values()[hold.gun].spec().aim() - (now(player) - hold.start & 0x3FFFFFFF));
    }

    /** Whether {@code player} holds a loaded gun up to fire. */
    static boolean aiming(ServerPlayer player) {
        Hold hold = HOLDS.get(player.m_20148_());
        return hold != null && hold.gun >= 0 && !hold.empty && hold.anim == GunAnims.RAISED;
    }

    static int now(ServerPlayer player) {
        return (int) (player.m_9236_().m_46467_() & 0x3FFFFFFF);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Gun gun = GunItem.of(player.m_21205_());
        Hold hold = HOLDS.get(player.m_20148_());
        if (hold == null) {
            if (gun == null) {
                return;
            }
            hold = new Hold();
            HOLDS.put(player.m_20148_(), hold);
        }
        int now = now(player);
        int g = gun == null ? -1 : gun.ordinal();
        if (g != hold.gun) {
            hold.gun = g;
            hold.fired = true;
            set(player, hold, g < 0 ? GunAnims.NONE : GunAnims.DRAW, now);
            return;
        }
        if (g < 0) {
            return;
        }
        int t = (now - hold.start) & 0x3FFFFFFF;
        GunRules.Spec spec = gun.spec();
        if (hold.anim == GunAnims.DRAW && t >= spec.drawTicks()) {
            set(player, hold, hold.empty && armed(player) ? GunAnims.RELOAD : held(player), now);
        } else if ((hold.anim == GunAnims.HOLD || hold.anim == GunAnims.RAISED) && hold.empty && armed(player)) {
            set(player, hold, GunAnims.RELOAD, now); // bullets again
        } else if ((hold.anim == GunAnims.HOLD || hold.anim == GunAnims.RAISED) && hold.anim != held(player)) {
            set(player, hold, held(player), now);
        } else if (GunAnims.firing(hold.anim)) {
            if (!hold.fired && t >= spec.aim()) {
                hold.fired = true;
                if (free(player) || BulletItem.spend(player)) {
                    hold.empty = true;
                    shoot(player, gun, hold.aim);
                } else {
                    click(player, hold, now);
                }
            }
            if (t >= spec.fireTicks()) {
                set(player, hold, hold.empty && armed(player) ? GunAnims.RELOAD : held(player), now);
            }
        } else if (hold.anim == GunAnims.RELOAD) {
            double x = player.m_20185_();
            double z = player.m_20189_();
            if (t == spec.ballAt()) {
                PieceSounds.playAt(player, x, player.m_20186_() + 1.2, z, GunSounds.LOAD, 0.7F, gun.twoHanded() ? 0.95F : 1.15F);
            }
            if (t == spec.thumpAt()) {
                // 4.9.4: the Longarm's butt knocked down to seat the ball (a deep thud of the same load sound)
                PieceSounds.playAt(player, x, player.m_20186_() + 0.6, z, GunSounds.LOAD, 0.9F, 0.55F);
            }
            if (t == spec.cockAt()) {
                PieceSounds.playAt(player, x, player.m_20186_() + 1.2, z, GunSounds.COCK, 0.9F, 0.85F);
            }
            if (t >= spec.reload()) {
                hold.empty = false;
                if (spec.cockAt() < 0) {
                    PieceSounds.playAt(player, x, player.m_20186_() + 1.0, z, GunSounds.COCK, 0.8F, 1.0F);
                }
                set(player, hold, held(player), now);
            }
        }
    }

    /** What a loaded gun does with nobody firing it: up while its owner looks down it, else the relaxed hold. */
    private static int held(ServerPlayer player) {
        return HoldupServer.aims(player) ? GunAnims.RAISED : GunAnims.HOLD;
    }

    /** M1 with a gun: from the hold (or its draw), loaded, raise it and fire at {@code aim} (the point under the crosshair). */
    public static void fire(ServerPlayer player, Vec3 aim) {
        Hold hold = HOLDS.get(player.m_20148_());
        if (hold == null || hold.gun < 0
            || !(hold.anim == GunAnims.HOLD || hold.anim == GunAnims.RAISED || hold.anim == GunAnims.DRAW)
            || GunItem.of(player.m_21205_()) == null || player.m_5833_() || !player.m_6084_() || HakiFalls.helpless(player)) {
            return;
        }
        if (!armed(player)) {
            click(player, hold, now(player));
            return;
        }
        if (hold.empty) {
            return; // (loaded again in a moment)
        }
        // a point that is no number answers "no" to every check of shoot's: the ball goes along the look instead
        hold.aim = Double.isFinite(aim.f_82479_) && Double.isFinite(aim.f_82480_) && Double.isFinite(aim.f_82481_) ? aim : null;
        hold.fired = false;
        set(player, hold, (hold.anim == GunAnims.RAISED ? GunAnims.SHOT : GunAnims.FIRE) + GunAnims.bucket(player.m_146909_()), now(player));
    }

    /** Whether {@code player}'s guns fire without bullets: in creative, as a ship's do. */
    private static boolean free(ServerPlayer player) {
        return player.m_150110_().f_35937_;
    }

    /** Whether {@code player} has something to fire. */
    private static boolean armed(ServerPlayer player) {
        return free(player) || BulletItem.carried(player) > 0;
    }

    /** The trigger pulled on nothing: a click, and why. */
    private static void click(ServerPlayer player, Hold hold, int now) {
        if (((now - hold.clicked) & 0x3FFFFFFF) < CLICK_REST) {
            return;
        }
        hold.clicked = now;
        player.m_9236_().m_6263_(null, player.m_20185_(), player.m_20186_() + 1.2, player.m_20189_(),
            SoundEvent.m_262824_(new ResourceLocation("minecraft", "block.dispenser.fail")), SoundSource.PLAYERS, 0.6F, 1.5F);
        ShipyardServer.refuse(player, "No bullets");
    }

    /** The ball leaves the muzzle for the aim (the look itself if the aim sent is past the range or off the look). */
    static void shoot(ServerPlayer player, Gun gun, Vec3 aim) {
        GunRules.Spec spec = gun.spec();
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        Vec3 flat = new Vec3(-look.f_82481_, 0.0, look.f_82479_);
        Vec3 right = flat.m_82553_() < 1.0E-6 ? new Vec3(1.0, 0.0, 0.0) : flat.m_82541_();
        Vec3 up = right.m_82537_(look).m_82541_();
        Vec3 from = eye.m_82549_(look.m_82490_(spec.muzzleAhead())).m_82549_(right.m_82490_(spec.muzzleRight()))
            .m_82546_(up.m_82490_(spec.muzzleDown()));
        Vec3 dir = aim == null ? null : aim.m_82546_(from);
        if (dir == null || dir.m_82553_() < 0.5 || aim.m_82554_(eye) > spec.range() + 8.0
            || Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, dir.m_82541_().m_82526_(look))))) > GunRules.AIM_SLACK) {
            dir = eye.m_82549_(look.m_82490_(spec.range())).m_82546_(from);
        }
        boolean haki = com.hexhaki.data.HakiData.flag(player, "armamentOn");
        GunShots.fire(player, gun, from, dir.m_82541_(), haki);
        HoldupServer.fired(player);
        // 4.9.4: the Longarm's report louder and deeper than the pistol's crack
        float volume = gun.twoHanded() ? 3.0F : 2.2F;
        float pitch = gun.twoHanded() ? 0.72F : 1.0F;
        PieceSounds.playAt(player, from.f_82479_, from.f_82480_, from.f_82481_, GunSounds.SHOT, volume, haki ? pitch * 0.85F : pitch);
        if (haki) {
            PieceSounds.playAt(player, from.f_82479_, from.f_82480_, from.f_82481_, GunSounds.HAKI_SHOT, 1.2F, gun.twoHanded() ? 1.2F : 1.5F);
        }
    }

    static void set(ServerPlayer player, Hold hold, int anim, int now) {
        hold.anim = anim;
        hold.start = now;
        PieceNetwork.around(player, new S2CGun(player.m_19879_(), hold.gun, anim, now));
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer subject) {
            Hold hold = HOLDS.get(subject.m_20148_());
            if (hold != null && hold.gun >= 0) {
                PieceNetwork.sendTo(viewer, new S2CGun(subject.m_19879_(), hold.gun, hold.anim, hold.start));
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        HOLDS.remove(event.getEntity().m_20148_());
    }
}
