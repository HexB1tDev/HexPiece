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
import com.hexhaki.piece.haki.ClashFinale;
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CRyou;
import com.hexhaki.piece.npc.Warlord;
import com.hexhaki.piece.npc.WarlordRules.Who;
import com.hexhaki.piece.npc.WarlordWill;
import com.hexhaki.piece.quest.Deed;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The warlords' Conqueror's Haki (npc/WarlordWill has its numbers). A charge of his is seen and heard as a player's: the charge's
 * lightning at his place on the original's rhythm, its held sound, his colour told to the clients as a player's is. A player's release
 * held long enough meets it, and the two collide (server/ConquerorClash takes him as a party). No release fells him: only a clash
 * beats his will.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WarlordHaki {
    /** A charge: whom he answers (null: gathered of his own accord), when it began, when its lightning last went out (ticks into it). */
    private static final class Charge {
        final UUID answering;
        final long since;
        long lastVisual = -1000L;

        Charge(UUID answering, long since) {
            this.answering = answering;
            this.since = since;
        }
    }

    private static final Map<Integer, Charge> CHARGES = WorldMemory.of(new HashMap<>());

    private WarlordHaki() {
    }

    /** Each tick of his mind in a fight: true while his Haki drives him (charging, in a clash, proud or broken after one). */
    public static boolean tick(Warlord w, ServerLevel level, long now) {
        if (ConquerorClash.busy(w)) {
            stand(w);
            return true;
        }
        Charge charge = CHARGES.get(w.m_19879_());
        if (charge != null) {
            return charging(w, level, now, charge);
        }
        if (w.act() == Warlord.PROUD || w.act() == Warlord.BROKEN || w.act() == Warlord.CLASHING || w.act() == Warlord.CHARGING
            || w.act() == Warlord.FISTED || w.act() == Warlord.PRESSING) {
            stand(w);
            if (now < w.hakiUntil) {
                return true;
            }
            w.stand(now, 10);
            return false;
        }
        if (now % 2L != 0L || now < w.hakiNext || !w.free()) {
            return false;
        }
        for (ServerPlayer p : level.m_6907_()) {
            if (w.fair(p) && !ConquerorClash.busy(p) && gathers(p) && p.m_20280_(w) <= WarlordWill.REACH * WarlordWill.REACH) {
                // his charge counts from theirs, so that both can come to the clash's two seconds together
                begin(w, level, now, p, now - Math.min(10L, ConquerorClash.held(p)));
                return true;
            }
        }
        LivingEntity foe = w.foe();
        if (w.phase() == 2 && w.act() == Warlord.STANDING && now >= w.gathersNext && foe != null
            && foe.m_20280_(w) < WarlordWill.GATHERS_NEAR * WarlordWill.GATHERS_NEAR) {
            w.gathersNext = now + WarlordWill.GATHERS_EVERY;
            begin(w, level, now, null, now);
            return true;
        }
        return false;
    }

    private static void begin(Warlord w, ServerLevel level, long now, ServerPlayer answering, long since) {
        CHARGES.put(w.m_19879_(), new Charge(answering == null ? null : answering.m_20148_(), since));
        w.will(Warlord.CHARGING);
        stand(w);
        if (answering != null) {
            w.turnTo(answering, 180.0F);
            String[] says = WarlordWill.answers(w.who());
            Bubbles.say(w, says[w.m_217043_().m_188503_(says.length)]);
        }
        tellColour(w);
        ConquerorAura.npcCharge(w, true, 100.0 / WarlordWill.chargeRate(w.who()));
    }

    /** A tick of his charge: true while it goes on. */
    private static boolean charging(Warlord w, ServerLevel level, long now, Charge charge) {
        stand(w);
        long ticks = now - charge.since;
        if (ticks < 0L) {
            end(w); // the clock was set back
            w.stand(now, 10);
            return false;
        }
        if (charge.answering == null) {
            w.turnTo(w.foe(), 6.0F);
            if (ticks >= WarlordWill.GATHERS) {
                release(w, level, now);
            }
        } else {
            ServerPlayer p = Hearts.find(level, charge.answering);
            if (p == null || !w.fair(p) || !gathers(p) || ConquerorClash.busy(p) || p.m_20280_(w) > WarlordWill.LETS_GO * WarlordWill.LETS_GO) {
                // let go too soon, or gone: his goes with it
                end(w);
                w.hakiNext = now + WarlordWill.REST_SHORT;
                w.stand(now, 6);
                return false;
            }
            w.turnTo(p, 20.0F);
            if (ticks >= WarlordWill.PATIENCE) {
                release(w, level, now);
            }
        }
        int power = WarlordWill.charge(w.who(), ticks);
        if (CHARGES.containsKey(w.m_19879_()) && ticks - charge.lastVisual >= WarlordWill.visualGap(power)) {
            charge.lastVisual = ticks;
            HakiNetwork.near(level, w.m_20185_(), w.m_20186_(), w.m_20189_(), 96.0, new S2CHakiVisual(w.m_19879_(), S2CHakiVisual.Visual.CONQUEROR_CHARGE,
                Math.max(4, power) / 100.0F, WarlordWill.mastery(w.who()), w.m_217043_().m_188505_()));
        }
        return true;
    }

    /** No will met his: it breaks over everyone near. */
    private static void release(Warlord w, ServerLevel level, long now) {
        end(w);
        w.hakiNext = now + WarlordWill.REST;
        w.will(Warlord.PROUD);
        w.hakiUntil = now + 24L;
        WarlordMoves.release(w, level);
    }

    private static void end(Warlord w) {
        if (CHARGES.remove(w.m_19879_()) != null) {
            ConquerorAura.npcCharge(w, false, 0.0);
        }
    }

    /** He falls, or the fight is over, in the middle of it. */
    public static void drop(Warlord w) {
        end(w);
    }

    // ------------------------------------------------------------------------------------------------------ the clash (server/ConquerorClash)

    /** Every warlord charging within {@code reach} of {@code at}. */
    static List<Warlord> chargers(ServerLevel level, Vec3 at, double reach) {
        if (CHARGES.isEmpty()) {
            return List.of();
        }
        return new ArrayList<>(level.m_6443_(Warlord.class, new AABB(at.f_82479_ - reach, at.f_82480_ - reach, at.f_82481_ - reach, at.f_82479_ + reach,
            at.f_82480_ + reach, at.f_82481_ + reach), w -> w.m_6084_() && CHARGES.containsKey(w.m_19879_())));
    }

    /** How long he has charged (ticks). */
    static long held(Warlord w) {
        Charge charge = CHARGES.get(w.m_19879_());
        return charge == null ? 0L : Math.max(0L, w.m_9236_().m_46467_() - charge.since);
    }

    /** His charge now (0..1, at least 0.04 as a player's). */
    static float power(Warlord w) {
        return Math.max(0.04F, WarlordWill.charge(w.who(), held(w)) / 100.0F);
    }

    /** His charge goes into a clash with {@code foe}: it ends without a release. */
    static void taken(Warlord w, LivingEntity foe) {
        end(w);
        w.turnTo(foe, 180.0F);
    }

    /** The clash over, {@code loser} beaten: he waits on them a moment. */
    static void won(Warlord w) {
        long now = w.m_9236_().m_46467_();
        w.hakiNext = now + WarlordWill.REST;
        w.hakiUntil = now + WarlordWill.PROUD;
    }

    /** The clash over, his will broken: down on a knee, open to every blow; {@code winner}'s deed. */
    static void lost(Warlord w, LivingEntity winner) {
        long now = w.m_9236_().m_46467_();
        w.hakiNext = now + WarlordWill.BROKEN + WarlordWill.REST;
        w.hakiUntil = now + WarlordWill.BROKEN;
        Bubbles.say(w, WarlordWill.broken(w.who()));
        if (winner instanceof ServerPlayer p) {
            Quests.post(p, Deed.CLASH, "warlord:" + w.who().key, 1);
        }
    }

    /** The clash came to nothing (even, or the other gone). */
    static void parted(Warlord w) {
        long now = w.m_9236_().m_46467_();
        w.hakiNext = now + WarlordWill.REST_SHORT;
        w.hakiUntil = now + 20L;
    }

    // ------------------------------------------------------------------------------------------------------ fist against fist (server/FistClash)

    /** A punch held this full (0 to 1) is answered with his own; how long he then waits before he answers another (ticks). */
    static final double FIST_ANSWERS = 0.5;
    private static final long FIST_REST = 700L;

    /** The nearest warlord within {@code reach} before {@code player} who answers their punch with his own, or null. */
    static Warlord fist(ServerLevel level, ServerPlayer player, double reach, long now) {
        Warlord best = null;
        double nearest = reach;
        for (Warlord w : level.m_6443_(Warlord.class, player.m_20191_().m_82400_(reach), w -> w.m_6084_() && w.free() && w.fair(player))) {
            double far = w.m_20182_().m_82554_(player.m_20182_());
            if (far <= nearest && now >= w.fistNext && WarlordWill.fists(w.who()) && !ConquerorClash.busy(w) && Kingbreaker.meets(level, player, w, false)) {
                best = w;
                nearest = far;
            }
        }
        if (best != null) {
            best.fistNext = now + FIST_REST;
            end(best);
            best.turnTo(player, 180.0F);
        }
        return best;
    }

    /** His fist went through: he waits on the one he beat. */
    static void fistWon(Warlord w) {
        w.will(Warlord.PROUD);
        w.hakiUntil = w.m_9236_().m_46467_() + WarlordWill.PROUD;
    }

    /** His fist gave way: down on a knee, open to every blow. */
    static void fistLost(Warlord w) {
        w.will(Warlord.BROKEN);
        w.hakiUntil = w.m_9236_().m_46467_() + WarlordWill.BROKEN;
        Bubbles.say(w, WarlordWill.broken(w.who()));
    }

    static void fistDrawn(Warlord w) {
        w.hakiUntil = w.m_9236_().m_46467_() + 20L;
        w.stand(w.m_9236_().m_46467_(), 20);
    }

    /** The clients near told his colours as a player's are (client/haki/RyouColors): his lightning and his clash in them. */
    static void tellColour(Warlord w) {
        ConquerorWill will = WarlordWill.will(w.who());
        PieceNetwork.around(w, new S2CRyou(w.m_19879_(), 0xFF000000 | will.haki.rim, 0xFF000000 | will.ryou.band));
    }

    /** The original's charging flag of {@code player}. */
    private static boolean gathers(ServerPlayer player) {
        try {
            return HakiData.flag(player, "conquerorCharging");
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "WarlordHaki.gathers");
            return false;
        }
    }

    private static void stand(Warlord w) {
        w.m_21573_().m_26573_();
        w.m_20256_(new Vec3(0.0, Math.min(0.0, w.m_20184_().f_82480_), 0.0));
    }

    /** How long he has yet to stand proud or broken, from the bar's shattering: the finale, then his own. */
    static int after(int state) {
        return ClashFinale.EXPLODE + 20 + (state == Warlord.BROKEN ? WarlordWill.BROKEN : WarlordWill.PROUD);
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        CHARGES.clear();
    }
}
