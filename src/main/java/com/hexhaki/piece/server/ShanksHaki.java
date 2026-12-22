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
import com.hexhaki.network.HakiNetwork;
import com.hexhaki.network.msg.S2CHakiVisual;
import com.hexhaki.piece.haki.HakiColour;
import com.hexhaki.piece.haki.RyouColour;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CRyou;
import com.hexhaki.piece.npc.Shanks;
import com.hexhaki.piece.npc.ShanksRules;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.6.5: Shanks's Conqueror's Haki (npc/ShanksRules has the owner's words and the numbers). A player within {@link ShanksRules#REACH}
 * starting to charge their Conqueror's release is answered: he stands, turns to them and charges his own, seen and heard as a player's
 * (the original's charge lightning, S2CHakiVisual CONQUEROR_CHARGE at his place, on the original's rhythm; the charge's held sound;
 * the good charge clip on his model; his colour, the red with the pure black core, told to the clients as a player's is; 4.6.9 his
 * lines in a speech bubble over his head while threatened). When the
 * player lets go after two seconds or more, their release meets his charge: the clash (server/ConquerorClash takes him as a party).
 * When they let go sooner, stop charging or go, he lets his charge go with it, quietly. A player's release or stare never fells him
 * (ConquerorRelease.target, ConquerorGust: a will as strong stands in its wind): only a clash beats him.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ShanksHaki {
    /** A charge of his: whom he answers, when it began (game tick), when its lightning last went out (ticks into it). */
    static final class Charge {
        final UUID answering;
        final long since;
        long lastVisual = -1000;

        Charge(UUID answering, long since) {
            this.answering = answering;
            this.since = since;
        }
    }

    static final Map<Integer, Charge> CHARGES = WorldMemory.of(new HashMap<>());
    /** 4.6.9: when his last threatened line was said (by his entity id, game tick). */
    static final Map<Integer, Long> SAID = WorldMemory.of(new HashMap<>());

    private ShanksHaki() {
    }

    /** Each tick of his brain (npc/Shanks.paused): true while his Haki drives him (charging, or in a clash). */
    public static boolean tick(Shanks shanks, ServerLevel level, long now) {
        try {
            if (ConquerorClash.busy(shanks)) {
                stand(shanks);
                return true;
            }
            Charge charge = CHARGES.get(shanks.m_19879_());
            if (charge != null) {
                ServerPlayer player = find(level, charge.answering);
                if (player == null || !player.m_6084_() || player.m_5833_() || !charging(player) || ConquerorClash.busy(player)
                    || player.m_20280_(shanks) > ShanksRules.LETS_GO * ShanksRules.LETS_GO) {
                    letGo(shanks);
                    return false;
                }
                stand(shanks);
                shanks.faceTo(player);
                // 4.6.9: threatened: a new line in his bubble now and then while the charge goes on
                Long said = SAID.get(shanks.m_19879_());
                if (said == null || now - said >= ShanksRules.THREAT_EVERY) {
                    threatened(shanks, now);
                }
                long ticks = now - charge.since;
                int power = ShanksRules.charge(ticks);
                if (ticks - charge.lastVisual >= ShanksRules.visualGap(power)) {
                    charge.lastVisual = ticks;
                    Vec3 at = shanks.m_20182_();
                    HakiNetwork.near(level, at.f_82479_, at.f_82480_, at.f_82481_, 96.0, new S2CHakiVisual(shanks.m_19879_(),
                        S2CHakiVisual.Visual.CONQUEROR_CHARGE, Math.max(4, power) / 100.0F, ShanksRules.MASTERY, shanks.m_217043_().m_188505_()));
                }
                return true;
            }
            // done with a clash's clip (won or lost): back to himself
            if (shanks.conquerorClip() != 0 && ((now & 0x3FFFFFFF) - shanks.clipStart() & 0x3FFFFFFF) > 90) {
                shanks.clip(0);
            }
            if (now % 2 != 0 || HakiFalls.down(shanks)) {
                return false;
            }
            for (ServerPlayer player : level.m_6907_()) {
                if (player.m_6084_() && !player.m_5833_() && !ConquerorClash.busy(player) && charging(player)
                    && player.m_20280_(shanks) <= ShanksRules.REACH * ShanksRules.REACH) {
                    begin(shanks, player, level, now);
                    return true;
                }
            }
        } catch (RuntimeException failure) {
            CHARGES.remove(shanks.m_19879_()); // his Haki never stops the game
        }
        return false;
    }

    /** He answers {@code player}'s charge with his own. */
    static void begin(Shanks shanks, ServerPlayer player, ServerLevel level, long now) {
        // answered at once, his charge counts from theirs (both reach the clash's two seconds together: "he also lets go at the same time")
        CHARGES.put(shanks.m_19879_(), new Charge(player.m_20148_(), now - Math.min(10L, ConquerorClash.held(player))));
        shanks.clip(ShanksRules.CHARGE);
        shanks.faceTo(player);
        stand(shanks);
        tellColour(shanks);
        ConquerorAura.npcCharge(shanks, true, 100.0 / ShanksRules.chargeRate());
        threatened(shanks, now);
    }

    /** 4.6.9: a threatened line in his bubble (the owner's own, "Are you sure you want to do this?", first; then others, never twice running). */
    static void threatened(Shanks shanks, long now) {
        Long said = SAID.get(shanks.m_19879_());
        int index = said == null ? 0 : 1 + shanks.m_217043_().m_188503_(ShanksRules.THREATENED.length - 1);
        int code = ShanksRules.say(ShanksRules.SAY_THREATENED, index);
        if (code == shanks.bubble()) {
            code = ShanksRules.say(ShanksRules.SAY_THREATENED, index + 1);
        }
        shanks.say(code);
        SAID.put(shanks.m_19879_(), now);
    }

    /** His charge let go (the one he answered let go, or went): no release of his own. */
    static void letGo(Shanks shanks) {
        SAID.remove(shanks.m_19879_());
        if (CHARGES.remove(shanks.m_19879_()) != null) {
            ConquerorAura.npcCharge(shanks, false, 0.0);
            if (!ConquerorClash.busy(shanks)) {
                shanks.clip(0);
            }
        }
    }

    /** True while {@code shanks} charges his Conqueror's Haki. */
    public static boolean charging(Shanks shanks) {
        return CHARGES.containsKey(shanks.m_19879_());
    }

    /** How long {@code shanks} has charged (ticks; 0 when not). */
    static long held(Shanks shanks) {
        Charge charge = CHARGES.get(shanks.m_19879_());
        return charge == null ? 0L : Math.max(0L, shanks.m_9236_().m_46467_() - charge.since);
    }

    /** His charge now (0..1, at least 0.04 as a player's). */
    static float power(Shanks shanks) {
        return Math.max(0.04F, ShanksRules.charge(held(shanks)) / 100.0F);
    }

    /** Every Shanks charging within {@code reach} of {@code at} in {@code level}. */
    static List<Shanks> chargers(ServerLevel level, Vec3 at, double reach) {
        List<Shanks> out = new ArrayList<>();
        if (CHARGES.isEmpty()) {
            return out;
        }
        for (Shanks shanks : level.m_6443_(Shanks.class, new net.minecraft.world.phys.AABB(at.f_82479_ - reach, at.f_82480_ - reach,
            at.f_82481_ - reach, at.f_82479_ + reach, at.f_82480_ + reach, at.f_82481_ + reach),
            s -> s.m_6084_() && CHARGES.containsKey(s.m_19879_()))) {
            out.add(shanks);
        }
        return out;
    }

    /** His charge goes into a clash (server/ConquerorClash): it ends without a release; the clash poses him. */
    static void taken(Shanks shanks) {
        SAID.remove(shanks.m_19879_());
        if (CHARGES.remove(shanks.m_19879_()) != null) {
            ConquerorAura.npcCharge(shanks, false, 0.0);
        }
    }

    /** The clash over: he won, and spares the one he beat (never their foe for it; a new blow makes them one again). */
    static void won(Shanks shanks, LivingEntity loser) {
        shanks.spare(loser);
        shanks.say(ShanksRules.say(ShanksRules.SAY_SPARED, shanks.m_217043_().m_188503_(ShanksRules.SPARED.length)));
    }

    /** 4.6.9: the clash over, he lost: a line of his (he takes it well). */
    static void lost(Shanks shanks) {
        shanks.say(ShanksRules.say(ShanksRules.SAY_BEATEN, shanks.m_217043_().m_188503_(ShanksRules.BEATEN.length)));
    }

    /** The clients near told his colour as a player's is (client/haki/RyouColors: his lightning and his clash in it). */
    static void tellColour(Shanks shanks) {
        PieceNetwork.around(shanks, new S2CRyou(shanks.m_19879_(), 0xFF000000 | HakiColour.RED.rim, 0xFF000000 | RyouColour.RED_YELLOW.band));
    }

    /** The original's charging flag of {@code player}. */
    static boolean charging(ServerPlayer player) {
        try {
            return HakiData.flag(player, "conquerorCharging");
        } catch (RuntimeException failure) {
            return false;
        }
    }

    static ServerPlayer find(ServerLevel level, UUID id) {
        for (ServerPlayer player : level.m_6907_()) {
            if (player.m_20148_().equals(id)) {
                return player;
            }
        }
        return null;
    }

    /** He stands where he is: no path, no walk. */
    static void stand(Shanks shanks) {
        shanks.m_21573_().m_26573_();
        Vec3 motion = shanks.m_20184_();
        shanks.m_20256_(new Vec3(0.0, Math.min(0.0, motion.f_82480_), 0.0));
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        CHARGES.clear();
        SAID.clear();
    }
}
