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

import com.hexhaki.fx.Impact;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.style.FootingRules;
import com.hexhaki.piece.style.Hit;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * A player's footing against the sea's fighters ({@link FootingRules}): what every blow of theirs, a style's, a blade's or a gun's, leaves
 * of its hold and its throw. Asked before the blow lands ({@link #meet}) and told once it has hurt ({@link Met#land}).
 */
public final class Footing {
    /** A player's: until when no fighter holds them, and when they were last pushed. */
    private static final class Stand {
        long firm;
        long nudged = Long.MIN_VALUE / 2;
    }

    private static final Map<UUID, Stand> STANDS = WorldMemory.of(new HashMap<>());

    private Footing() {
    }

    /** A blow about to land on {@code body}, as it will be taken; how the body moved before it. */
    record Met(LivingEntity body, FootingRules.Taken taken, Stand stand, Vec3 was, boolean marked) {
        Hit.Weight weight() {
            return this.taken.weight();
        }

        int stun() {
            return this.taken.stun();
        }

        /** The blow has hurt them: {@code by}'s impact, thrown along {@code launch}, as much of both as is taken. */
        void land(LivingEntity by, Vec3 launch) {
            if (this.taken.stops()) {
                Impact.hit(by, this.body, StyleCombat.spec(this.taken.weight(), launch));
            } else {
                Vec3 push = launch.m_82490_(this.taken.thrown());
                boolean moved = this.taken.thrown() > 0.0;
                if (!moved) {
                    // (being hurt pushes too: one push at a time, whoever it comes from)
                    this.body.m_20256_(this.was);
                    this.body.f_19864_ = this.marked;
                }
                Impact.hit(by, this.body, new Impact.Spec(0, 0.12F, 0.12F, Impact.FLASH_NONE, 0.0F, moved ? push : null));
            }
            if (this.stand != null) {
                long now = CrowdControl.now(this.body);
                if (this.taken.holds()) {
                    this.stand.firm = now + this.taken.lasts() + FootingRules.GRACE;
                }
                if (this.taken.thrown() > 0.0) {
                    this.stand.nudged = now;
                }
            }
        }
    }

    /**
     * {@code body} open to {@code by}'s blow at once, whatever has just struck it: a string's blows follow one another faster than the game
     * lets anything be hurt. A player keeps the game's own half second against a grunt's and an officer's: a crowd's blows do not add up.
     */
    static void open(LivingEntity by, LivingEntity body) {
        if (!FootingRules.spares(body instanceof ServerPlayer, by instanceof SeaFighter fighter ? fighter.rank() : -1)) {
            body.f_19802_ = 0;
        }
    }

    /** How {@code body} takes {@code by}'s blow of {@code weight} and {@code stun}: as it is, but for a player struck by one of the sea's fighters. */
    static Met meet(LivingEntity by, LivingEntity body, Hit.Weight weight, int stun) {
        Vec3 was = body.m_20184_();
        if (!(body instanceof ServerPlayer) || !(by instanceof SeaFighter fighter)) {
            return new Met(body, FootingRules.whole(weight, stun), null, was, body.f_19864_);
        }
        long now = CrowdControl.now(body);
        if (STANDS.size() > 512) {
            STANDS.values().removeIf(s -> s.firm < now);
        }
        Stand stand = STANDS.computeIfAbsent(body.m_20148_(), id -> new Stand());
        return new Met(body, FootingRules.taken(fighter.rank(), weight, stun, now < stand.firm, now - stand.nudged < FootingRules.NUDGE_EVERY), stand, was,
            body.f_19864_);
    }

    /** Whether {@code weak} is one of the lesser fighters of the sea, whose blow never stops {@code strong}, a player's, by meeting it. */
    static boolean outmatched(LivingEntity strong, LivingEntity weak) {
        return strong instanceof ServerPlayer && weak instanceof SeaFighter fighter && fighter.rank() == 0;
    }
}
