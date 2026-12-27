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

import com.hexhaki.fruit.client.FruitClient;

/**
 * 2.1.3: where the original's client code asks HexPiece (calls redirected by {@code patch/PiecePatch.java}'s CALL_REDIRECTS).
 */
public final class PieceHooks {
    private PieceHooks() {
    }

    /**
     * A kit fruit's M1 and right click ({@code FruitKeys}): the kit is active and the player is not in combat mode. R switches between
     * the two (the owner: "tapping R switches from Combat style and fruit (if any is eaten)"); the kit's bound abilities keep their keys.
     */
    /**
     * Whether {@code name} is one of the fruits' own clips that play on the fruit's own layer (the original's FruitAnimations), above its
     * stance and standing it down while they play, as the original's "light_" did (PiecePatch.fruitClips). In the first person the game's
     * own hand is drawn with them, moved by style/HandMoves (client/FirstPersonHand); with any other clip the original hides both arms. The
     * wills' clips of the Conqueror's Haki (haki/WillClips) play there too, whoever's they are.
     */
    public static boolean fruitClip(String name) {
        return com.hexhaki.piece.style.ClipLayers.fruit(name);
    }

    /**
     * 2.9.0: a player ({@code id}) was told to play the clip {@code name} (HakiAnimations.playRemote, before anything else): the Light
     * fruit's first person and fingertip follow it (client/FirstPersonLight), and the air steps' floats are ended on landing by it
     * (client/sixpowers/SixFx).
     */
    public static void played(int id, String name) {
        try {
            overWill(id, name);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "PieceHooks.played");
        }
        try {
            FirstPersonLight.played(id, name);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a clip could not be followed", failure);
        }
        try {
            com.hexhaki.piece.client.sixpowers.SixFx.played(id, name); // an air step's float, held until the feet land
            com.hexhaki.piece.client.ironfist.IronFx.played(id, name); // the breath on the Fist of Love
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a clip could not be followed", failure);
        }
    }

    /** The clip each player's Haki layer was last set playing (entity id -> its name), as {@link #played} heard it. */
    private static final java.util.Map<Integer, String> BENEATH = ClientMemory.of(new java.util.HashMap<>());

    /**
     * A body does one thing at a time, on whichever of the two layers that is seen (style/ClipLayers). A will's clip (the Conqueror's Haki held,
     * let go or tapped) gives way to whatever the player is set playing next, and to being told to stop: the fruit's layer lies over every
     * other, and without a fruit nothing else ever clears it. And a clip of the fruit's layer takes the place of the move beneath it, which
     * would show again, going round for ever, once the upper one is over.
     */
    private static void overWill(int id, String name) {
        net.minecraft.client.multiplayer.ClientLevel level = net.minecraft.client.Minecraft.m_91087_().f_91073_;
        net.minecraft.world.entity.Entity player = level == null ? null : level.m_6815_(id);
        if (player == null) {
            BENEATH.remove(id);
            return;
        }
        if (com.hexhaki.fruit.client.FruitAnimations.handles(name)) {
            if (com.hexhaki.piece.style.ClipLayers.replaced(BENEATH.get(id))) {
                clearBeneath(player, 4);
            }
            return; // (a clip of the same layer takes its place by itself)
        }
        if ("__clear__".equals(name)) {
            BENEATH.remove(id);
        } else {
            BENEATH.put(id, name);
        }
        if (com.hexhaki.piece.haki.WillClips.own(com.hexhaki.fruit.client.FruitAnimations.clip(player))) {
            com.hexhaki.fruit.client.FruitAnimations.play(id, "__clear__", 5);
        }
    }

    /** {@code player}'s Haki layer, faded out over {@code fade} ticks; the fruit's layer above it is left alone. */
    private static void clearBeneath(net.minecraft.world.entity.Entity player, int fade) {
        BENEATH.remove(player.m_19879_());
        if (player instanceof net.minecraft.client.player.AbstractClientPlayer body
            && dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess.getPlayerAssociatedData(body).get(com.hexhaki.HexHaki.id("haki_layer"))
                instanceof dev.kosmx.playerAnim.api.layered.ModifierLayer<?> layer) {
            layer.replaceAnimationWithFade(dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier.standardFadeIn(fade,
                dev.kosmx.playerAnim.core.util.Ease.INOUTQUAD), null);
        }
    }

    /** {@code player}'s charge is over (ConquerorAura.CHARGE_END): cut short with no release, its pose is let go too, on whichever layer. */
    public static void chargeOver(net.minecraft.world.entity.Entity player) {
        if (player == null) {
            return;
        }
        String clip = com.hexhaki.fruit.client.FruitAnimations.clip(player);
        if (com.hexhaki.piece.haki.WillClips.own(clip) && clip.endsWith("_charge")) {
            com.hexhaki.fruit.client.FruitAnimations.play(player.m_19879_(), "__clear__", 6);
        }
        if (com.hexhaki.piece.haki.WillClips.CHARGE.equals(BENEATH.get(player.m_19879_()))) {
            clearBeneath(player, 6);
        }
    }

    /** {@code player}'s held pose has outlived its move (server/PoseGuard): it is let go of. */
    public static void poseOver(net.minecraft.world.entity.Entity player) {
        if (player != null) {
            chargeOver(player);
            clearBeneath(player, 5);
        }
    }

    /**
     * The fruit's keys are live: the Fruit preset, or the Style preset with the secondary-preset key held, or a key the fruit owns still
     * held (client/SecondaryPreset: a charge started on the fruit's preset stays its own until let go); inside an M1 or M2 interaction,
     * only when the fruit owns that button.
     */
    public static boolean fruitKeysActive() {
        return FruitClient.active() && SecondaryPreset.fruitLive();
    }

    /**
     * The original's fruit attack and use handlers ({@code FruitKeys.tick}, {@code FruitKeys.interact}) are live: as
     * {@link #fruitKeysActive}, and only for a button the fruit has a move on in the form its eater is in ({@link #fruitButton}). Every other
     * button stays Minecraft's own (the punch, mining, doors and chests). Outside a press, while either is the fruit's, so that a button
     * held is followed and let go; once neither is, whatever was held is let go.
     */
    public static boolean fruitMouseActive() {
        if (!fruitKeysActive()) {
            return false;
        }
        return switch (SecondaryPreset.button) {
            case SecondaryPreset.ATTACK -> fruitButton(true);
            case SecondaryPreset.USE -> fruitButton(false);
            default -> fruitButton(true) || fruitButton(false);
        };
    }

    /** Whether the attack button ({@code attack}) or the use button is the fruit's now (style/FruitButtons). */
    public static boolean fruitButton(boolean attack) {
        net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.m_91087_().f_91074_;
        if (player == null) {
            return false;
        }
        com.hexhaki.fruit.Fruit fruit = FruitClient.fruit(player.m_19879_());
        return com.hexhaki.piece.style.FruitButtons.takes(fruit, com.hexhaki.fruit.client.ClientKits.get(fruit).moves(),
            move -> com.hexhaki.piece.progress.FruitUnlocks.unlocked(player, move), attack);
    }

    /**
     * 2.2.4 (the owner: "The keys should be usable just like that in any form"): the original's "powers off" switch (X without the Gomu
     * fruit, {@code BindsClient.off}) also silenced Armament, Observation, Ryou, the Haki leap and every Haki quick slot. Haki's keys
     * ({@code HakiKeys$ForgeBus.tick}, {@code movementInput}) no longer ask it: it turns the fruit off ({@code FruitClient.active} still
     * reads it), never Haki. Only an open screen pauses them, as before.
     */
    public static boolean hakiKeysOff() {
        // 3.5.9 (the owner: "HOLDING R will now fully disable all powers and abilities (but fruit passives)"): the powers-off bit is
        // the original's again (server/Powers), and it now holds Haki back too
        // with somebody in the arms the Conqueror's key is still heard (client/BodyLock leaves it alone, server/CarryServer answers it)
        return com.hexhaki.binds.client.BindsClient.off() && !com.hexhaki.piece.client.cosy.CarryFx.ready();
    }

    /** {@code HakiKeys$ForgeBus.movementInput}: whether the body moves Gear 5's way instead of Haki's (whose leap is anyone's with Armament). */
    public static boolean gearFeet() {
        return com.hexhaki.client.devilfruit.GearClientState.devilFruitMode()
            && (com.hexhaki.client.devilfruit.GearClientState.gearFive || com.hexhaki.client.devilfruit.GearClientState.transforming());
    }

    /**
     * The original's {@code HakiAnimations.OWN_FIRST_PERSON_ARM.contains(name)}: the clips PlayerAnimator leaves the first person alone
     * for. Its stretching moves (their first person is the stretched arm itself), Dawn Pistol's two clips, Gear 5's clips of the whole body
     * (gear/GearClips), Haki coming on over the hands ({@link #HARDENS}), and the Soul fruit's moves, whose first person is the game's own
     * hand on their hand tracks ({@link FirstPersonHand#haki}).
     */
    public static boolean ownFirstPerson(java.util.Set<?> own, Object name) {
        return own.contains(name) || com.hexhaki.piece.server.NikaPistol.CLIP_RIGHT.equals(name)
            || com.hexhaki.piece.server.NikaPistol.CLIP_LEFT.equals(name)
            || com.hexhaki.piece.cosy.CarryScene.CLIP.equals(name) || com.hexhaki.piece.cosy.CradleScene.CLIP.equals(name)
            || name instanceof String clip && (com.hexhaki.piece.gear.GearClips.BODY_ONLY.contains(clip) || HARDENS.contains(clip) || FirstPersonHand.haki(clip));
    }

    /**
     * The poses the Armament Haki and Ryou come on with. In the first person none is played: the game's own hand stays where it is and turns
     * black (client/haki/HakiSkin). Everyone else, and the third person, sees the pose.
     */
    static final java.util.Set<String> HARDENS = java.util.Set.of("armament_activate", "acoc_activate");

    /**
     * The original plays every other animation in first person with both arms hidden ({@code HakiAnimations.playRemote}). A style's blows,
     * the Light fruit's and the Uo Uo no Mi's human moves show the arms as they move there, as the Swordsman's swings do (the kicks' legs
     * are drawn by client/FirstPersonLegs); everything else keeps the original's choice.
     */
    public static dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration firstPersonArms(
        dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration config, String name) {
        if (name != null && (name.startsWith("style_") && !name.startsWith("style_swordsman") || name.startsWith("pika_")
            || name.startsWith("uo_") || name.startsWith("gura_") || name.startsWith("magu_") || name.startsWith("hie_")
            // 3.2.7: Dawn Whip's own clip shows the whip's very arms in first person, as gear5_whip does (the owner: first person is fine)
            || name.equals("gear5_dawn_whip")
            // 3.4.4: Goof Ball's spin-up: the arms windmilling in first person before the ball (then client/gear/NikaWhipClient's fists)
            || name.equals("gear5_goof_spin"))) {
            return config.setShowRightArm(true).setShowLeftArm(true);
        }
        return config;
    }
}
