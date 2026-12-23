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
package com.hexhaki.piece.client.gear;

import com.hexhaki.client.HakiClientState;
import com.hexhaki.client.HakiKeys;
import com.hexhaki.client.devilfruit.GearClientState;
import com.hexhaki.client.devilfruit.GearMovement;
import com.hexhaki.client.devilfruit.RemoteGearStates;
import com.hexhaki.network.GearAction;
import com.hexhaki.network.HakiNetwork;
import com.hexhaki.network.msg.C2SGearAction;
import com.hexhaki.piece.client.PieceKeys;
import com.hexhaki.piece.client.gomu.GomuFx;
import com.hexhaki.piece.gomu.GomuClock;
import com.hexhaki.piece.network.C2SGomu;
import com.hexhaki.piece.network.C2SNikaWhip;
import com.hexhaki.piece.gear.BoltClock;
import com.hexhaki.piece.gear.NikaGiant;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.server.GomuMoves;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Nika fruit's keys. The original's {@code GearKeys.tick} read the Haki keys; patch/PiecePatch.nikaKeys makes it ask {@link #tick}
 * first, which does it all: the fruit has the move keys from the moment it is eaten, as every other fruit (server/Transformed.fruitKeys),
 * and since the original's key handling goes no further once the fruit has them, Haki's own keys are read here too ({@link #haki}).
 * The left and the right click are the game's own in both forms.
 * <p>The base form (server/GomuMoves): Z Jet Pistol (held and let go), X Rocket, C Gatling (held), B Swing (held; a tap pulls its user to
 * the grip). Gear 5 has no key: a death brings it (server/NikaAwakening).
 * <p>Gear 5: Z ends it, X Goof Ball (held), C Dawn Whip, V Gum-Gum Gigante (again: out of it), B Rubber World (held; in a thunderstorm, the
 * look turned straight up: the storm's lightning, client/gear/BoltFx), N Star Gun, M the Bajrang Gun. Every move has its own
 * key whether Haki is on or not: Haki only strengthens it.
 * <p>The keys are the fruit's quick-slot keys as the player bound them (Z {@code SLOT_6}, X {@code MODE}, C {@code SLOT_7}, V
 * {@code SLOT_8}, B {@code STAR_GUN}), N {@link PieceKeys#FRUIT_N} and M {@link PieceKeys#FRUIT_M}.
 */
public final class NikaKeys {
    /** The original's {@code GearClientState.unlocked}: whether one's own Nika fruit has {@code ability}, bought in the Fruit tab. */
    public static boolean unlocked(com.hexhaki.devilfruit.data.GearAbility ability) {
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self != null && GearClientState.hasFruit && com.hexhaki.piece.progress.FruitUnlocks.nika(self,
            com.hexhaki.piece.progress.FruitUnlocks.gearMove(ability));
    }

    /** B let go within so many ticks is a tap. */
    static final int TAP = 5;
    private static boolean zDown;
    private static boolean xDown;
    private static boolean cDown;
    private static boolean bDown;
    /** B went down with the look turned to a storm's sky: a bolt was called, and no Rubber World is there to let go of. */
    private static boolean called;
    /** Which form the held keys were pressed in: they are let go in the same one. */
    private static boolean five;
    private static int bHeld;
    /** The Conqueror's key is down and its charge begun: it is let out as the key is let go. */
    private static boolean will;
    /** The attack button was down on the last tick (one flying slash a press). */
    private static boolean swung;

    private NikaKeys() {
    }

    /** Whether the moves are stronger now: as the server's {@code GearServerController.dawn}, Gear 5 with Armament or Ryou on. */
    public static boolean haki() {
        return GearClientState.gearFive && (HakiClientState.armamentOn || HakiClientState.acocOn);
    }

    static void send(GearAction action) {
        if (Minecraft.m_91087_().f_91074_ != null) { // in a world (the original asked for the connection: one comes with the player)
            HakiNetwork.CHANNEL.sendToServer(new C2SGearAction(action));
        }
    }

    static void send(int move, boolean down) {
        if (Minecraft.m_91087_().f_91074_ != null) {
            PieceNetwork.toServer(new C2SGomu(move, down));
        }
    }

    static KeyMapping z() {
        return HakiKeys.SLOT_6;
    }

    static KeyMapping x() {
        return HakiKeys.MODE;
    }

    static KeyMapping c() {
        return HakiKeys.SLOT_7;
    }

    static KeyMapping v() {
        return HakiKeys.SLOT_8;
    }

    static KeyMapping b() {
        return HakiKeys.STAR_GUN;
    }

    /** The original's {@code GearKeys.tick} with the fruit eaten: every key read here instead (true: the original's own does nothing). */
    public static boolean tick(Minecraft minecraft) {
        com.hexhaki.patch.GiantGrabClient.tick();
        GearMovement.tick();
        if (minecraft.f_91074_ == null) {
            releaseHeld();
            return true;
        }
        if (GearClientState.transforming()) {
            releaseHeld();
            drain();
            return true;
        }
        haki(minecraft);
        if (five != GearClientState.gearFive) {
            letGo();
            five = GearClientState.gearFive;
        }
        if (five) {
            awake(minecraft);
        } else {
            base(minecraft);
        }
        return true;
    }

    /**
     * Haki's keys, for this fruit's eater as for anyone: the Conqueror's (held and let go), Observation's, and the flying slash of a
     * sword swung with Armament on. Nothing begins under a screen or with the powers off; what was begun is let go.
     */
    static void haki(Minecraft minecraft) {
        boolean open = minecraft.f_91080_ == null && !com.hexhaki.binds.client.BindsClient.off() && HakiClientState.enabled;
        HakiKeys.toggles(open);
        boolean tapped = pressed(HakiKeys.CONQUEROR);
        boolean down = open && HakiKeys.CONQUEROR.m_90857_();
        if (open && (down || tapped) && !will) {
            HakiKeys.pressHaki(0);
            will = true;
        }
        if (will && !down) {
            HakiKeys.releaseHaki(0);
            will = false;
        }
        boolean swing = minecraft.f_91066_.f_92096_.m_90857_();
        if (open && swing && !swung && !GearClientState.gearFive && HakiClientState.armamentOn
            && minecraft.f_91074_.m_21205_().m_41720_() instanceof net.minecraft.world.item.SwordItem) {
            HakiKeys.send(com.hexhaki.network.HakiAction.HAKI_BLADE_SLASH);
        }
        swung = swing;
    }

    /** Whether {@code key} was pressed since the last tick (every press waiting taken). */
    static boolean pressed(KeyMapping key) {
        boolean out = false;
        while (key.m_90859_()) {
            out = true;
        }
        return out;
    }

    static void base(Minecraft minecraft) {
        // Jet Pistol: wound up while Z is held, thrown as it is let go
        boolean tapped = pressed(z());
        boolean down = z().m_90857_();
        if (down && !zDown || tapped && !down && !zDown) {
            send(GomuClock.JET, true);
        }
        if (!down && (zDown || tapped)) {
            send(GomuClock.JET, false);
        }
        zDown = down;
        if (pressed(x())) {
            send(GomuClock.ROCKET, true);
        }
        tapped = pressed(c());
        down = c().m_90857_();
        if (down && !cDown || tapped && !down && !cDown) {
            send(GomuClock.FLURRY, true);
        }
        if (!down && (cDown || tapped)) {
            send(GomuClock.FLURRY, false);
        }
        cDown = down;
        pressed(v()); // no move of the base form is on it: Gear 5 comes with a death alone (server/NikaAwakening)
        // Swing: held on the arm while B is held; a tap pulls its user to the grip
        tapped = pressed(b());
        down = b().m_90857_();
        if (down && !bDown || tapped && !down && !bDown) {
            bHeld = 0;
            GomuFx.rope(minecraft.f_91074_);
        }
        if (down) {
            bHeld++;
        } else if (bDown || tapped) {
            if (bHeld <= TAP) {
                GomuFx.ropeTapped();
            } else {
                GomuFx.ropeOff();
            }
        }
        bDown = down;
        pressed(PieceKeys.FRUIT_N);
        pressed(PieceKeys.FRUIT_M);
    }

    /** Whether one's own body is a Gum-Gum Giant's (or growing into one). */
    public static boolean giant() {
        Minecraft minecraft = Minecraft.m_91087_();
        RemoteGearStates.State state = minecraft.f_91074_ == null ? null : RemoteGearStates.get(minecraft.f_91074_.m_19879_());
        return GearClientState.gearFive && state != null && state.gearFive && state.targetScale > 1.05F;
    }

    /** A giant has its fists alone: the left click strikes with the game's own swing (server/GiantRules), the right click grabs. */
    static void giants() {
        if (xDown) {
            letGoGoof();
        }
        if (bDown) {
            letGoWorld();
        }
        xDown = false;
        bDown = false;
        if (pressed(v())) {
            send(GearAction.GIANT_START);
            send(GearAction.GIANT_RELEASE);
        }
        pressed(x());
        pressed(c());
        pressed(b());
        pressed(PieceKeys.FRUIT_N);
        pressed(PieceKeys.FRUIT_M);
    }

    /** The giant's left click: never at what stands before its user's own small eyes, but from the giant's. */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
    public static final class Clicks {
        private Clicks() {
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void click(InputEvent.InteractionKeyMappingTriggered event) {
            if (!event.isAttack() || !giant()) {
                return;
            }
            event.setCanceled(true);
            Minecraft minecraft = Minecraft.m_91087_();
            long now = minecraft.f_91073_ == null ? 0L : minecraft.f_91073_.m_46467_();
            boolean ready = now - struck >= NikaGiant.EVERY || now < struck;
            event.setSwingHand(ready);
            if (ready) {
                struck = now;
                send(GomuMoves.GIANT, true);
            }
        }
    }

    /** The game tick of the giant's last blow. */
    private static long struck;

    static void awake(Minecraft minecraft) {
        if (pressed(z())) {
            send(GearAction.GEAR_FIVE_TOGGLE);
        }
        if (giant()) {
            giants();
            return;
        }
        // Goof Ball: spun while X is held
        boolean tapped = pressed(x());
        boolean down = x().m_90857_();
        if (down && !xDown || tapped && !down && !xDown) {
            send(GearAction.WHIP);
        }
        if (!down && (xDown || tapped)) {
            letGoGoof();
        }
        xDown = down;
        if (pressed(c())) {
            send(GomuMoves.DAWN, true);
        }
        if (pressed(v())) {
            send(GearAction.GIANT_START);
            send(GearAction.GIANT_RELEASE);
        }
        tapped = pressed(b());
        down = b().m_90857_();
        if (down && !bDown || tapped && !down && !bDown) {
            called = BoltClock.calls(minecraft.f_91074_.m_146909_(), minecraft.f_91074_.m_9236_().m_46470_());
            if (called) {
                send(GomuMoves.STORM_CALL, true);
            } else {
                send(GearAction.RUBBER_WORLD_START);
            }
        }
        if (!down && (bDown || tapped)) {
            letGoWorld();
        }
        bDown = down;
        if (pressed(PieceKeys.FRUIT_N)) {
            send(GearAction.STAR_GUN);
        }
        if (pressed(PieceKeys.FRUIT_M)) {
            send(GomuMoves.BAJRANG, true);
        }
    }

    /** Rubber World let go of, if that is what B began. */
    static void letGoWorld() {
        if (!called) {
            send(GearAction.RUBBER_WORLD_RELEASE);
        }
        called = false;
    }

    static void letGoGoof() {
        if (Minecraft.m_91087_().f_91074_ != null) {
            PieceNetwork.toServer(new C2SNikaWhip());
        }
    }

    /** Everything held let go, the Conqueror's charge too (the original's {@code GearKeys.releaseHeld} asks this first). */
    public static void releaseHeld() {
        if (will && Minecraft.m_91087_().f_91074_ != null) {
            HakiKeys.releaseHaki(0);
        }
        will = false;
        letGo();
    }

    /** Every held move of the fruit let go. */
    static void letGo() {
        if (five) {
            if (xDown) {
                letGoGoof();
            }
            if (bDown) {
                letGoWorld();
            }
        } else {
            if (zDown) {
                send(GomuClock.JET, false);
            }
            if (cDown) {
                send(GomuClock.FLURRY, false);
            }
            if (bDown && Minecraft.m_91087_().f_91074_ != null) {
                GomuFx.ropeOff();
            }
        }
        zDown = false;
        xDown = false;
        cDown = false;
        bDown = false;
    }

    /** Every press waiting on the keys thrown away (the original's {@code GearKeys.drain} asks this first). */
    public static void drain() {
        for (KeyMapping key : new KeyMapping[] {z(), x(), c(), v(), b(), PieceKeys.FRUIT_N, PieceKeys.FRUIT_M, HakiKeys.CONQUEROR}) {
            pressed(key);
        }
    }
}
