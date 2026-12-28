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

import com.hexhaki.data.HakiData;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.haki.HakiEnergy;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CLock;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * WiFi Haki's hold: whoever its lightning reaches is held where they stand for as long as the key is held, and is not hurt. A held
 * body does not move, strike, use an item, a fruit's power or a fighting style. The wielder pays for it in Energy all the while
 * ({@link HakiEnergy#WIFI}) and lets go when it runs out. A player held by a player climbs the shared ladder of hard controls
 * (server/CrowdControl), so one hold after another grows shorter and then does nothing; bosses, crewmates and family are never held.
 * The patch sends the original's choice of a target, its stop of the body and its damage here.
 */
public final class WifiHold {
    /** The longest a hold lasts (the original's own longest, ticks), what the ladder is asked for. */
    private static final int LONGEST = 120;
    /** Ticks a hold is renewed for each tick. */
    private static final int KEPT = 4;

    /** Who holds a body, until when at the latest, and the last tick it was held. */
    private static final class Hold {
        final UUID wielder;
        final long until;
        long last;

        Hold(UUID wielder, long until, long now) {
            this.wielder = wielder;
            this.until = until;
            this.last = now;
        }
    }

    private static final Map<UUID, Hold> HELD = WorldMemory.of(new HashMap<>());

    private WifiHold() {
    }

    /** The original's target (its {@code nearestOnSegment}), where it may be held; null: nobody. */
    public static LivingEntity choose(ServerPlayer player, Vec3 from, Vec3 to, double width) {
        LivingEntity body = HakiServerController.nearestOnSegment(player, from, to, width);
        if (body == null || !ConquerorRelease.felled(player, body) || SeaBeastServer.immune(body) || ConquerorClash.busy(body)
            || body instanceof ServerPlayer other && (!player.m_7099_(other) || other.m_7500_() || other.m_5833_())) {
            return null;
        }
        long now = player.m_9236_().m_46467_();
        HELD.values().removeIf(h -> now - h.last > KEPT);
        if (HELD.containsKey(body.m_20148_())) {
            return null; // in another's hold already
        }
        if (!player.m_142582_(body) || !EnergyServer.any(player)) {
            return body; // refused by the original's own next question
        }
        int ticks = CrowdControl.hard(body, player, LONGEST);
        if (ticks <= 0) {
            return null;
        }
        HELD.put(body.m_20148_(), new Hold(player.m_20148_(), now + ticks, now));
        return body;
    }

    /** In place of the original's stop of the body, each tick of the hold. */
    public static void hold(LivingEntity body, Vec3 still) {
        body.m_20256_(still);
        Hold h = HELD.get(body.m_20148_());
        if (h == null) {
            return;
        }
        long now = body.m_9236_().m_46467_();
        h.last = now;
        if (now >= h.until) {
            release(body, h);
            return;
        }
        body.f_19789_ = 0.0F; // held in the air, no fall gathers
        Pins.pin(body, now + KEPT);
        if (body instanceof ServerPlayer target) {
            target.m_5810_();
            PieceNetwork.sendTo(target, new S2CLock(-KEPT));
        }
    }

    /** In place of the original's damage, twice a second: the wielder's Energy pays for the hold; the body is not hurt. */
    public static boolean pulse(LivingEntity body, DamageSource source, float amount) {
        Entity by = source.m_7639_();
        if (by instanceof ServerPlayer wielder) {
            if (body instanceof Mob mob) {
                mob.m_6703_(wielder); // it knows who held it
            }
            if (!EnergyServer.pay(wielder, HakiData.maxEnergy(wielder) * HakiEnergy.WIFI)) {
                HELD.remove(body.m_20148_());
                HakiServerController.releaseSovereignStrike(wielder);
            }
        }
        return false;
    }

    private static void release(LivingEntity body, Hold h) {
        HELD.remove(body.m_20148_());
        if (body.m_9236_().m_46003_(h.wielder) instanceof ServerPlayer wielder) {
            HakiServerController.releaseSovereignStrike(wielder);
        }
    }
}
