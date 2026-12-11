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
package com.hexhaki.piece.soru;

/**
 * 5.2.8: the Soru Soru no Mi's sound events, each one of Minecraft's own (the owner, 3.9.6: "from now on all devil fruits are now gonna
 * have minecraft sounds"; sounds.json: {"name": "minecraft:...", "type": "event"}; HudTests checks each is there and points at
 * Minecraft's). Pure.
 */
public final class SoruSounds {
    public static final String BEAM_START = "piece.soru.beam_start";
    public static final String BEAM_LOOP = "piece.soru.beam_loop";
    public static final String GRAB_ZEUS = "piece.soru.grab_zeus";
    public static final String BOLT = "piece.soru.bolt";
    public static final String SEIZE = "piece.soru.seize";
    public static final String PULL = "piece.soru.pull";
    public static final String SNAP = "piece.soru.snap";
    public static final String TAKEN = "piece.soru.taken";
    public static final String KEPT = "piece.soru.kept";
    public static final String SPIT = "piece.soru.spit";
    /** 5.2.9: Heavenly Fire: Prometheus swelling into the sun, and hurled (the explosion is the Dragon's own, a CC0 recording). */
    public static final String HEAVEN_RISE = "piece.soru.heaven_rise";
    public static final String HEAVEN_THROW = "piece.soru.heaven_throw";
    /** 5.3.0: Thundercloud Rider: Zeus puffing up under the rider's feet, and puffing back down to his size. */
    public static final String RIDE_ON = "piece.soru.ride_on";
    public static final String RIDE_OFF = "piece.soru.ride_off";
    /** 5.3.1: Heavenly Feuer Blitz: the storm breaking (its bolts are Zeus's own {@link #BOLT}). */
    public static final String BLITZ = "piece.soru.blitz";
    /** 5.3.3: Zeus turning into his thundercloud under the rider. */
    public static final String STORM_ON = "piece.soru.storm_on";
    /** 5.3.2: Napoleon: born (a soul put into a hat), put on the head, angry, his blade snapping out of his crown, and drawn back in. */
    public static final String NAPOLEON_BORN = "piece.soru.napoleon_born";
    public static final String NAPOLEON_ON = "piece.soru.napoleon_on";
    public static final String NAPOLEON_GROWL = "piece.soru.napoleon_growl";
    public static final String NAPOLEON_SNAP = "piece.soru.napoleon_snap";
    public static final String NAPOLEON_SHEATHE = "piece.soru.napoleon_sheathe";

    /** Each event: its name, the Minecraft sound it plays, its volume and pitch, its subtitle. */
    public static final String[][] EVENTS = {
        {BEAM_START, "item.firecharge.use", "1.0", "0.7", "Prometheus breathes fire"},
        {BEAM_LOOP, "block.fire.ambient", "1.0", "0.7", "Fire roars"},
        {GRAB_ZEUS, "entity.phantom.flap", "1.0", "0.8", "Zeus grabbed"},
        {BOLT, "entity.lightning_bolt.impact", "0.6", "1.5", "Zeus strikes"},
        {SEIZE, "entity.player.attack.strong", "1.0", "0.7", "A face seized"},
        {PULL, "particle.soul_escape", "1.0", "0.7", "A soul is pulled"},
        {SNAP, "entity.illusioner.mirror_move", "1.0", "0.6", "The soul slips back"},
        {TAKEN, "entity.vex.charge", "1.0", "0.6", "A soul torn out"},
        {KEPT, "block.respawn_anchor.charge", "0.8", "1.4", "A soul is kept"},
        {SPIT, "entity.blaze.shoot", "0.8", "1.2", "A homie strikes"},
        {HEAVEN_RISE, "entity.blaze.burn", "1.0", "0.5", "Prometheus swells into a sun"},
        {HEAVEN_THROW, "entity.ghast.shoot", "1.0", "0.55", "Prometheus is hurled"},
        {RIDE_ON, "entity.puffer_fish.blow_up", "1.0", "0.6", "Zeus puffs up to be ridden"},
        {RIDE_OFF, "entity.puffer_fish.blow_out", "1.0", "0.7", "Zeus puffs back down"},
        {BLITZ, "item.trident.thunder", "1.0", "0.8", "A storm of fire and lightning breaks"},
        {STORM_ON, "item.trident.thunder", "1.0", "1.25", "Zeus darkens into a thundercloud"},
        {NAPOLEON_BORN, "particle.soul_escape", "1.0", "1.3", "A soul fills Napoleon"},
        {NAPOLEON_ON, "item.armor.equip_leather", "1.0", "0.9", "Napoleon is put on"},
        {NAPOLEON_GROWL, "entity.wolf.growl", "1.0", "0.6", "Napoleon growls"},
        {NAPOLEON_SNAP, "item.crossbow.loading_end", "1.0", "0.8", "Napoleon's blade snaps out"},
        {NAPOLEON_SHEATHE, "item.trident.return", "1.0", "0.75", "Napoleon's blade goes back in"},
    };

    private SoruSounds() {
    }
}
