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
package com.hexhaki.piece.client;

import com.hexhaki.piece.client.gear.NikaWakeFx;
import com.hexhaki.piece.client.haki.ConquerorClashFx;
import com.hexhaki.piece.client.haki.RageFx;
import com.hexhaki.piece.client.npc.KissFx;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.6.9: one's own body locked (the owner, verbatim: "when you get ragdolled, the stun clearly isn't a stun. Players can still move.
 * Like, they can still use and use abilities while they're in the ragdoll state, which should not be possible"; "during the Conquerors
 * clash, people are being able to use their fruit abilities and everything else, bro. Their movement should be locked ... you can look
 * around and rotate, but like you shouldn't be able to ... move from the place or move your body around"; "during a ragdoll, the player
 * should be forced into first person"). Locked while knocked down (network/S2CLock from server/HakiFalls) and while in a Conqueror's
 * clash (client/haki/ConquerorClashFx): no walking, jumping or sneaking (the look stays free); no attacking, no using items; every
 * ability key of the original's (HakiKeys) and of HexPiece's (PieceKeys) swallowed at the tick's very start, before anything reads it.
 * In a clash every M1 click is a tap of the tug (taken here first: the original's fruit M1 cancelled them). Knocked down, the camera is
 * first person (the one chosen before comes back when they get up).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BodyLock {
    private static int stunLeft;
    /** Ticks held on the spot by WiFi Haki (server/WifiHold): locked, the camera left as it is. */
    private static int boundLeft;
    private static CameraType before;

    private BodyLock() {
    }

    /** S2CLock: knocked down for {@code ticks}; below 0, held standing for that many. */
    public static void stun(int ticks) {
        if (ticks < 0) {
            boundLeft = Math.max(boundLeft, -ticks);
            return;
        }
        stunLeft = Math.max(stunLeft, Math.max(0, ticks));
    }

    /** Up again at once, the camera chosen before the fall back (another scene takes the body over). */
    public static void free() {
        stunLeft = 0;
        boundLeft = 0;
        if (before != null) {
            Minecraft.m_91087_().f_91066_.m_92157_(before);
            before = null;
        }
    }

    public static boolean stunned() {
        return stunLeft > 0;
    }

    /** Whether the view is the ragdoll's first person now, until the one chosen before it is given back. */
    public static boolean fallen() {
        return stunLeft > 0 || before != null;
    }

    /** Whether the view is somebody else's now: the ragdoll's, or a scene's. */
    public static boolean elsewhere() {
        return fallen() || scene();
    }

    /** Whether one's own body is locked now (knocked down, in a clash, or in a scene that has it: {@link #scene}). */
    public static boolean locked() {
        return stunLeft > 0 || boundLeft > 0 || clash() || scene();
    }

    /** Whether one is in a clash that is won by tapping M1: of two wills, or of two fists. */
    private static boolean clash() {
        return ConquerorClashFx.inClash() || com.hexhaki.piece.client.fist.MeetFx.inIt();
    }

    private static void tap() {
        if (com.hexhaki.piece.client.fist.MeetFx.inIt()) {
            com.hexhaki.piece.client.fist.MeetFx.tap();
        } else {
            ConquerorClashFx.tap();
        }
    }

    /** Whether a scene has one's own body: the Nika fruit's awakening, a kiss, Rage, the Phoenix's Majestic Kick, a bed they rest in, a dance, something for two at a decoration, or the theft of the tremor. */
    static boolean scene() {
        return NikaWakeFx.holds() || KissFx.holds() || RageFx.holds() || com.hexhaki.piece.client.phoenix.PhoenixFx.holds() || RestClient.holds()
            || com.hexhaki.piece.client.cosy.CosyFx.holds() || com.hexhaki.piece.client.cosy.DanceFx.holds()
            || com.hexhaki.piece.client.cosy.StareFx.holds() || com.hexhaki.piece.client.cosy.DuoFx.holds() || com.hexhaki.piece.client.yami.TremorFilm.holds();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ == null) {
            stunLeft = 0;
            boundLeft = 0;
            before = null;
            return;
        }
        if (event.phase == TickEvent.Phase.END) {
            if (stunLeft > 0) {
                stunLeft--;
            }
            if (boundLeft > 0) {
                boundLeft--;
            }
            return;
        }
        boolean clash = clash();
        boolean held = scene();
        if (com.hexhaki.piece.client.cosy.CarryFx.holds()) {
            // somebody in the arms: they walk and look about as ever, but the hands are full
            swallow(minecraft.f_91066_.f_92096_);
            swallow(minecraft.f_91066_.f_92093_);
            swallow(minecraft.f_91066_.f_92094_);
            for (KeyMapping key : abilityKeys()) {
                // but the Conqueror's Haki, which takes no hands, and the switch of every power (client/CombatMode)
                if (key != com.hexhaki.client.HakiKeys.ARMAMENT && (key != com.hexhaki.client.HakiKeys.CONQUEROR || !com.hexhaki.piece.client.cosy.CarryFx.ready())) {
                    swallow(key);
                }
            }
        } else if (com.hexhaki.piece.client.gun.HoldupFx.speaks()) {
            // somebody held up: the keys are words to them (client/gun/HoldupFx reads them as they are pressed)
            for (KeyMapping key : abilityKeys()) {
                swallow(key);
            }
        }
        if (clash || stunLeft > 0 || boundLeft > 0 || held) {
            // M1: a tap of the tug in a clash, nothing knocked down
            while (minecraft.f_91066_.f_92096_.m_90859_()) {
                if (clash) {
                    tap();
                }
            }
            minecraft.f_91066_.f_92096_.m_7249_(false);
            while (held && minecraft.f_91066_.f_92095_.m_90859_()) {
                com.hexhaki.piece.client.cosy.CosyFx.clicked(); // in bed: to what there is to say
            }
            swallow(minecraft.f_91066_.f_92095_);
            for (KeyMapping key : abilityKeys()) {
                swallow(key);
            }
            if (held) {
                // nothing taken out, thrown, swapped or picked either
                swallow(minecraft.f_91066_.f_92092_);
                swallow(minecraft.f_91066_.f_92093_);
                swallow(minecraft.f_91066_.f_92094_);
                swallow(minecraft.f_91066_.f_92097_);
                for (KeyMapping key : minecraft.f_91066_.f_92056_) {
                    swallow(key);
                }
            }
        }
        // knocked down: first person (the camera chosen before comes back as they get up)
        try {
            if (stunLeft > 0) {
                if (before == null) {
                    before = com.hexhaki.piece.client.fist.MeetFx.own(minecraft.f_91066_.m_92176_()); // (never a scene's)
                }
                if (minecraft.f_91066_.m_92176_() != CameraType.FIRST_PERSON) {
                    minecraft.f_91066_.m_92157_(CameraType.FIRST_PERSON);
                }
            } else if (before != null) {
                minecraft.f_91066_.m_92157_(before);
                before = null;
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "BodyLock.tick");
            before = null; // the camera stays as it is
        }
    }

    static void swallow(KeyMapping key) {
        if (key == null) {
            return;
        }
        while (key.m_90859_()) {
            // the press is used up: nothing reads it
        }
        key.m_7249_(false);
    }

    /** The ability keys: the original's Haki and fruit keys (com.hexhaki.client.HakiKeys), HexPiece's styles' and fruits' (PieceKeys). */
    static KeyMapping[] abilityKeys() {
        return new KeyMapping[] {com.hexhaki.client.HakiKeys.ARMAMENT, com.hexhaki.client.HakiKeys.OBSERVATION,
            com.hexhaki.client.HakiKeys.CONQUEROR, com.hexhaki.client.HakiKeys.MODE, com.hexhaki.client.HakiKeys.ACOC,
            com.hexhaki.client.HakiKeys.DOMINION, com.hexhaki.client.HakiKeys.STRIKE, com.hexhaki.client.HakiKeys.CONVERGENCE,
            com.hexhaki.client.HakiKeys.MASTERY, com.hexhaki.client.HakiKeys.LOADOUT, com.hexhaki.client.HakiKeys.STAR_GUN,
            com.hexhaki.client.HakiKeys.SLOT_6, com.hexhaki.client.HakiKeys.SLOT_7, com.hexhaki.client.HakiKeys.SLOT_8,
            PieceKeys.SPECIAL_A, PieceKeys.SPECIAL_B, PieceKeys.EXTRA_C, PieceKeys.EXTRA_V, PieceKeys.EXTRA_B, PieceKeys.FRUIT_N,
            PieceKeys.FRUIT_M, PieceKeys.ARMAMENT};
    }

    /** No attacking, using or picking while locked (in a clash an attack that still comes is a tap). */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void interact(InputEvent.InteractionKeyMappingTriggered event) {
        if (!locked()) {
            return;
        }
        if (event.isAttack() && clash()) {
            tap();
        }
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    /** No walking, jumping or sneaking while locked (the look is free). */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void still(MovementInputUpdateEvent event) {
        if (event.getEntity() != Minecraft.m_91087_().f_91074_ || !locked()) {
            return;
        }
        net.minecraft.client.player.Input input = event.getInput();
        input.f_108566_ = 0.0F;
        input.f_108567_ = 0.0F;
        input.f_108572_ = false;
        input.f_108573_ &= KissFx.holds() && stunLeft == 0; // (the sneak key holds a kiss: server/RomanceActs)
    }
}
