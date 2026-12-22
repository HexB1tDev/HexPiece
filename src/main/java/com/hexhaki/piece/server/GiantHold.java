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

import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.piece.gear.NikaHold;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 3.2.8 (the owner: "Giant is not holding the creatures right. Sometimes they get off the player's hand. It's overall really junky"):
 * the Gum-Gum Giant's grab, held in the fist. The original's GiantGrab moved the body to its hand on the server only; patch/PiecePatch
 * (giantHold) has it ask here: {@link #hand} in place of its own hand(...) (the fist as the model draws it, gear/NikaHold),
 * {@link #grabbed} as it grabs, {@link #holding} each tick it holds, {@link #letGo} as it lets go (throw, drop, or the body gone).
 * Every client then keeps the body in the giant's fist itself, every tick (client/gear/NikaHoldClient): {@link #HOLD} names who holds
 * whom (user the giant, id the body, ticks how long since the grab, x, y, z where it stood), {@link #LET_GO} ends it (user).
 */
public final class GiantHold {
    /** The Nika fruit's kinds of S2CUoFx: 160 to 179 (client/dragon/UoFx sends them to client/gear/NikaHoldClient). */
    public static final int HOLD = 160;
    public static final int LET_GO = 161;
    /** The original's GiantGrab.scale for a giant (its hand() times everything by it): the giant drawn four times the size. */
    public static final double SCALE = 4.0;

    private GiantHold() {
    }

    /**
     * How far the giant's hand reaches for a body, in the giant's sizes (from its own eye, FinalServerPatch.attackEye; the original's
     * 6, 24 blocks for a 4x giant, took bodies far beyond the arm): 2.25, 9 blocks, about 7 along the ground round the giant's feet.
     */
    public static final double REACH = 2.25;
    /** How near the look a body must be to be taken (the cosine; the original's 0.35 took bodies 70 degrees off it): about 45 degrees. */
    public static final double CONE = 0.7;

    /** Where each giant's held body stood when it was grabbed (it is carried from there into the fist, NikaHold.reach). */
    record Start(int held, Vec3 at) {
    }

    static final Map<UUID, Start> STARTS = WorldMemory.of(new HashMap<>());

    /**
     * Where GiantGrab.tick puts the body each tick: carried from where it stood into the fist over the grab's reach (NikaHold.reach,
     * the curve every client draws it on), then its middle in the fist (its feet half its height under it).
     */
    public static Vec3 hand(ServerPlayer player, LivingEntity held) {
        double[] fist = new double[3];
        NikaHold.fist(player.m_20185_(), player.m_20186_(), player.m_20189_(), player.f_20883_, SCALE, SCALE, fist);
        Vec3 in = new Vec3(fist[0], fist[1] - held.m_20206_() * 0.5, fist[2]);
        Start start = STARTS.get(player.m_20148_());
        if (start == null || start.held != held.m_19879_()) {
            return in;
        }
        double k = NikaHold.reach(GearData.integer(player, "grabTicks"));
        if (k >= 1.0) {
            return in;
        }
        return start.at.m_82549_(in.m_82546_(start.at).m_82490_(k));
    }

    /**
     * GiantGrab.grab has just taken {@code held}: everyone near is told, the body flying in from where it stands. A boss is never held
     * (boss/BossGuard): the grab is let go at once, before anyone is told, and the giant's fist closes on nothing.
     */
    /** About how long the Giant's fist holds a body (ticks), as the shared hard-control ladder counts it. */
    static final int GRAB_COUNTED = 60;

    public static void grabbed(ServerPlayer player, LivingEntity held) {
        // a player grabbed again and again by players (the shared hard-control ladder, server/CrowdControl) slips the fist as a boss does
        if (com.hexhaki.piece.boss.BossGuard.immovable(held) || !CrowdControl.allow(held, player, GRAB_COUNTED)) {
            GearData.integer(player, "grabHeld", 0);
            GearData.integer(player, "grabTicks", 0);
            return;
        }
        STARTS.put(player.m_20148_(), new Start(held.m_19879_(), held.m_20182_()));
        tell(player, held, 0);
    }

    /** Each tick GiantGrab.tick holds {@code held} (after it is moved): told again now and then, for anyone come near since. */
    public static void holding(ServerPlayer player, LivingEntity held) {
        int ticks = GearData.integer(player, "grabTicks");
        if (ticks % NikaHold.RESEND == 0) {
            tell(player, held, ticks);
        }
    }

    /** At the start of GiantGrab.clear: if it held a body, everyone near lets go of it. */
    public static void letGo(ServerPlayer player) {
        STARTS.remove(player.m_20148_());
        if (GearData.integer(player, "grabHeld") != 0) {
            PieceNetwork.around(player, S2CUoFx.of(LET_GO, 0, player.m_19879_()));
        }
    }

    private static void tell(ServerPlayer player, LivingEntity held, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(HOLD, held.m_19879_(), player.m_19879_(), held.m_20185_(), held.m_20186_(), held.m_20189_(),
            0, 0, 0, 0, 0, 0, 0, ticks));
    }
}
