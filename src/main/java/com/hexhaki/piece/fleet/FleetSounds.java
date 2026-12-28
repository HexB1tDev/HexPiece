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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.PieceSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 4.9.5: the fleet's sounds and smoke. The cannon is a CC0 recording (tools/fleet_sounds.py: an explosion's is never Minecraft's); the
 * rest are Minecraft's own (sounds.json): a step on her planks, a shot into the sea, her sails set, her anchor chain.
 */
public final class FleetSounds {
    public static final String CANNON = "piece.fleet.cannon";
    public static final String STEP = "piece.fleet.step";
    public static final String SPLASH = "piece.fleet.splash";
    public static final String SAILS = "piece.fleet.sails";
    public static final String ANCHOR = "piece.fleet.anchor";
    public static final String HIT = "piece.fleet.hit";
    public static final String SINK = "piece.fleet.sink";
    public static final String REPAIR = "piece.fleet.repair";
    /** Every one of them (PieceSounds registers them). */
    /** 5.0.2: her way through the sea (the mod's two sailing recordings, one into the other, round: client/fleet/SailingSound). */
    public static final String SAILING = "piece.fleet.sailing";
    /** 5.1.5: the washstand fills a bottle or a bucket (Minecraft's own fills). */
    public static final String FILL_BOTTLE = "piece.fleet.fill_bottle";
    public static final String FILL_BUCKET = "piece.fleet.fill_bucket";
    /** 5.1.8: a cannonball rammed into a gun, and a gun fired with nothing loaded (Minecraft's own). */
    public static final String LOAD = "piece.fleet.load";
    public static final String DRY = "piece.fleet.dry";
    /** 5.2.0: a lamp lit and put out (Minecraft's own: a flint and steel's strike, a candle snuffed). */
    public static final String LAMP_ON = "piece.fleet.lamp_on";
    public static final String LAMP_OUT = "piece.fleet.lamp_out";
    /**
     * 5.4.3: the crate spear thrown, splashing down, biting into a floating chest, reeled in, and the chest caught (Minecraft's own: a
     * fishing rod's cast, splash and reel, a trident's bite, an item picked up).
     */
    public static final String SPEAR_THROW = "piece.fleet.spear_throw";
    public static final String SPEAR_SPLASH = "piece.fleet.spear_splash";
    public static final String SPEAR_BITE = "piece.fleet.spear_bite";
    public static final String SPEAR_REEL = "piece.fleet.spear_reel";
    public static final String CRATE_CATCH = "piece.fleet.crate_catch";
    /** 6.0.8: a whirlpool's roar (Minecraft's own whirlpool and rain, pitched down), heard round it as it turns. */
    public static final String WHIRLPOOL = "piece.fleet.whirlpool";
    /** The deck scrubbed with a long brush (Minecraft's own brush). */
    public static final String SCRUB = "piece.fleet.scrub";
    /** Land called out from the deck by a woman, a man, a child, each in voices of their own (tools/hail_sounds.py, server/HailSounds). */
    public static final String LAND_WOMAN = "piece.fleet.land_woman";
    public static final String LAND_MAN = "piece.fleet.land_man";
    public static final String LAND_CHILD = "piece.fleet.land_child";
    public static final String[] ALL = {CANNON, STEP, SPLASH, SAILS, ANCHOR, HIT, SINK, REPAIR, SAILING, FILL_BOTTLE, FILL_BUCKET, LOAD, DRY,
        LAMP_ON, LAMP_OUT, SPEAR_THROW, SPEAR_SPLASH, SPEAR_BITE, SPEAR_REEL, CRATE_CATCH, WHIRLPOOL, SCRUB,
        LAND_WOMAN, LAND_MAN, LAND_CHILD};

    private FleetSounds() {
    }

    /**
     * A step on her deck where the walker is: its own client hears its own (the walker's move runs there), everyone else the server's
     * (a player's move runs on both; a creature's only on the server).
     */
    static void step(Entity e) {
        SoundEvent sound = PieceSounds.event(STEP);
        if (sound == null) {
            return;
        }
        Level level = e.m_9236_();
        Player except = e instanceof Player p ? p : null;
        if (level.f_46443_ && except == null) {
            return;
        }
        level.m_6263_(except, e.m_20185_(), e.m_20186_(), e.m_20189_(), sound, except != null ? SoundSource.PLAYERS : SoundSource.NEUTRAL,
            0.15F, 0.9F + e.m_9236_().m_213780_().m_188501_() * 0.2F);
    }

    public static void at(Level level, double x, double y, double z, String name, float volume, float pitch) {
        SoundEvent sound = PieceSounds.event(name);
        if (sound != null) {
            level.m_6263_(null, x, y, z, sound, SoundSource.NEUTRAL, volume, pitch);
        }
    }

    /** One of Minecraft's own sounds, by its name. */
    static void own(Level level, double x, double y, double z, String name, float volume, float pitch) {
        level.m_6263_(null, x, y, z, SoundEvent.m_262824_(new net.minecraft.resources.ResourceLocation("minecraft", name)), SoundSource.BLOCKS, volume, pitch);
    }

    /** A gun's boom (heard far over the sea). */
    static void cannon(ServerLevel level, double x, double y, double z) {
        at(level, x, y, z, CANNON, 6.0F, 0.92F + level.m_213780_().m_188501_() * 0.16F);
    }

    /** The muzzle's flash and its smoke rolling out along the bore. */
    static void smoke(ServerLevel level, double x, double y, double z, double dx, double dy, double dz) {
        level.m_8767_(ParticleTypes.f_123744_, x + dx * 0.3, y + dy * 0.3, z + dz * 0.3, 10, 0.15, 0.15, 0.15, 0.06);
        for (int i = 1; i <= 4; i++) {
            double k = i * 0.6;
            level.m_8767_(ParticleTypes.f_123755_, x + dx * k, y + dy * k, z + dz * k, 6, 0.25 * i, 0.2 * i, 0.25 * i, 0.02);
        }
        level.m_8767_(ParticleTypes.f_123796_, x + dx * 1.2, y + dy * 1.2, z + dz * 1.2, 12, 0.5, 0.4, 0.5, 0.03);
    }

    /** A shell coming down on (x, y, z): the rush of it through the air. */
    static void whistle(Level level, double x, double y, double z) {
        level.m_6263_(null, x, y, z, SoundEvent.m_262824_(new net.minecraft.resources.ResourceLocation("minecraft", "entity.firework_rocket.launch")),
            SoundSource.NEUTRAL, 4.0F, 0.52F + level.m_213780_().m_188501_() * 0.08F);
    }

    /** One stroke of a warship's alarm bell, heard ashore. */
    public static void alarm(ServerLevel level, double x, double y, double z) {
        level.m_6263_(null, x, y, z, SoundEvent.m_262824_(new net.minecraft.resources.ResourceLocation("minecraft", "block.bell.use")), SoundSource.NEUTRAL,
            8.0F, 1.18F);
    }

    /** A Buster Call's siren, over the heads of those it is meant for. */
    public static void siren(ServerLevel level, double x, double y, double z) {
        level.m_6263_(null, x, y, z, SoundEvent.m_262824_(new net.minecraft.resources.ResourceLocation("minecraft", "event.raid.horn")), SoundSource.NEUTRAL, 6.0F, 0.72F);
    }

    /** Great guns far out at sea. */
    public static void far(ServerLevel level, double x, double y, double z) {
        at(level, x, y, z, CANNON, 2.6F, 0.5F + level.m_213780_().m_188501_() * 0.08F);
    }

    /** Where a shell bursts ashore: the ground thrown up, a column of smoke over it. */
    static void earth(ServerLevel level, double x, double y, double z) {
        for (int i = 0; i < 5; i++) {
            net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.m_274561_(x + (i % 2 == 0 ? 0.0 : i - 2.0), y - 0.6, z + (i % 2 == 1 ? 0.0 : i * 0.5 - 1.0));
            net.minecraft.world.level.block.state.BlockState ground = level.m_8055_(at);
            if (!ground.m_60795_()) {
                level.m_46796_(2001, new net.minecraft.core.BlockPos(at.m_123341_(), at.m_123342_() + 1, at.m_123343_()),
                    net.minecraft.world.level.block.Block.m_49956_(ground));
            }
        }
        for (int i = 0; i < 6; i++) {
            level.m_8767_(ParticleTypes.f_123755_, x, y + 0.6 + i * 0.9, z, 7, 0.35 + i * 0.22, 0.4, 0.35 + i * 0.22, 0.02);
        }
        level.m_8767_(ParticleTypes.f_123796_, x, y + 0.4, z, 26, 1.6, 0.3, 1.6, 0.05);
    }

    /** A shot falling into the sea. */
    static void splash(ServerLevel level, double x, double y, double z) {
        at(level, x, y, z, SPLASH, 2.0F, 0.9F + level.m_213780_().m_188501_() * 0.2F);
        level.m_8767_(ParticleTypes.f_123769_, x, y + 0.5, z, 60, 0.6, 0.8, 0.6, 0.2);
        level.m_8767_(ParticleTypes.f_123804_, x, y + 1.0, z, 30, 0.4, 1.2, 0.4, 0.1);
    }

    /** Her sails set or taken in. */
    static void sails(FleetShip ship) {
        at(ship.m_9236_(), ship.m_20185_(), ship.m_20186_() + ship.type.deckY + 4.0, ship.m_20189_(), SAILS, 1.5F, 1.0F);
    }

    /** Her anchor let go or weighed. */
    static void anchor(FleetShip ship) {
        ShipType.Point p = ship.type.points.get("anchor_winch");
        double[] w = new double[3];
        if (p != null) {
            ship.frame.toWorld(p.x(), p.y(), p.z(), w);
        } else {
            w[0] = ship.m_20185_();
            w[1] = ship.m_20186_() + ship.type.deckY;
            w[2] = ship.m_20189_();
        }
        at(ship.m_9236_(), w[0], w[1], w[2], ANCHOR, 1.5F, 1.0F);
    }

    /** She is launched: the sea splashes along her waterline. */
    public static void launch(FleetShip ship) {
        if (!(ship.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        double[] w = new double[3];
        for (double z : new double[] {ship.type.minZ * 0.6, 0.0, ship.type.maxZ * 0.6}) {
            for (double x : new double[] {-1.0, 1.0}) {
                ship.frame.toWorld(x * Math.max(0.5, ship.type.halfWidth(z, 0.0)), 0.0, z, w);
                splash(level, w[0], w[1], w[2]);
            }
        }
    }

    /** Her hull hit: her planks splinter. */
    static void hit(FleetShip ship) {
        at(ship.m_9236_(), ship.m_20185_(), ship.m_20186_() + ship.type.deckY * 0.5, ship.m_20189_(), HIT, 3.0F,
            0.85F + ship.m_9236_().m_213780_().m_188501_() * 0.3F);
    }

    /** She goes down: her timbers break and the sea rushes in along her waterline. */
    static void sinking(FleetShip ship) {
        at(ship.m_9236_(), ship.m_20185_(), ship.m_20186_() + 1.0, ship.m_20189_(), SINK, 4.0F,
            0.8F + ship.m_9236_().m_213780_().m_188501_() * 0.2F);
        launch(ship);
    }

    /** A plank put into her hull. */
    public static void repair(FleetShip ship, Entity by) {
        at(ship.m_9236_(), by.m_20185_(), by.m_20186_(), by.m_20189_(), REPAIR, 1.0F, 0.9F + ship.m_9236_().m_213780_().m_188501_() * 0.2F);
    }
}
