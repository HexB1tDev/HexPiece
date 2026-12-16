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
import com.hexhaki.data.HakiType;
import com.hexhaki.gameplay.ConquerorLightningPath;
import com.hexhaki.piece.haki.BattleOfWills;
import com.hexhaki.piece.haki.ClashFinale;
import com.hexhaki.piece.haki.ConquerorClashRules;
import com.hexhaki.piece.haki.ConquerorMix;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CConquerorClash;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 3.8.2: the Conqueror's Haki clash ({@link ConquerorClashRules}). Two hostile parties: one lets out a release held 2 seconds or more
 * ({@link ConquerorRelease#visual}) while the other has been charging 2 seconds or more, each within the other's release radius.
 * Neither release goes off as a release: they collide. Both are held where they stand, facing each other; the impact and its ring at
 * the meeting point, the pressure wave, both colours' lightning flying out (the clients, {@link S2CConquerorClash}). All the while a
 * wind blows out of the bubble round them: any body (not the two) that comes inside it or near its skin is blasted out level through
 * everything in its way and falls ragdolled ({@link Blast}).
 *
 * <p>6.2.6 (THE WILL OF BATTLE, stage 6): the contest between them is the Battle of Wills ({@code haki/BattleOfWills}): timing
 * opportunities after the introduction, each press timed here ({@link #tap}: by the tick it arrived and the player's measured round
 * trip, once per opportunity), an NPC side by its own rule; decided by the server alone, a draw when even. 4.4.6: both pose pushing their
 * will (conqueror_clash), no other clip of theirs over it; once decided the winner shows their will (their clip by their look), the loser
 * is overwhelmed, the bar shatters and the winner's cut-in plays on the clients (haki/ClashFinale), the bubble swells; at
 * ClashFinale.EXPLODE it bursts and the loser is thrown level, ploughing through what it may break (server/Scars: grown back later),
 * felled no longer than ConquerorClashRules.PVP_STUN between players and then protected a moment from the winner's follow-ups
 * (clash/ClashHooks). A draw throws both apart and fells neither ({@link #drawn}); a party gone (death, logout, another dimension, a
 * spectator) ends the clash at once and lets the other go ({@link #release}).
 * 4.6.5: a party is a player or Shanks (npc/Shanks charging in answer: server/ShanksHaki); his mastery, colour, alignment and will his
 * own (npc/ShanksRules, haki/ConquerorWill.SHANKS), his attempts by his rule, his clips on his model; winning, he spares the one he beat.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ConquerorClash {
    /** One clash. A let the release out; B was charging. */
    static final class Clash {
        final int id;
        final ServerLevel level;
        /** 4.6.5: a player, or Shanks (npc/Shanks: server/ShanksHaki); A let the release out (always a player), B was charging. */
        final LivingEntity a;
        final LivingEntity b;
        final Vec3 atA;
        final Vec3 atB;
        final Vec3 middle;
        final double radius;
        final long start;
        final int masteryA;
        final int masteryB;
        final int colorA;
        final int colorB;
        /** 4.4.6: each one's alignment (the winner's line and the look of their picture: haki/ClashFinale). */
        final int alignA;
        final int alignB;
        /** 4.4.9: each one's Conqueror's will (haki/ConquerorWill code: the winner's line). */
        final int willA;
        final int willB;
        double v;
        /** 6.2.6: the Battle of Wills (haki/BattleOfWills), from the end of the introduction. */
        final BattleOfWills.Contest contest;
        /** 1 A won, -1 B won, 0 still on. */
        int won;
        long wonAt;
        /** 6.2.6: the contest ended even: no winner, both thrown apart. */
        boolean draw;

        Clash(int id, ServerLevel level, LivingEntity a, LivingEntity b) {
            this.id = id;
            this.level = level;
            this.a = a;
            this.b = b;
            this.atA = a.m_20182_();
            this.atB = b.m_20182_();
            // 4.7.1: the bubble's heart the middle of the line between their eyes (as the clients draw it)
            this.middle = this.atA.m_82549_(this.atB).m_82490_(0.5).m_82520_(0.0,
                ((a.m_146892_().f_82480_ - a.m_20186_()) + (b.m_146892_().f_82480_ - b.m_20186_())) / 2.0, 0.0);
            this.radius = ConquerorClashRules.bubble(this.atA.m_82554_(this.atB));
            this.start = level.m_46467_();
            this.masteryA = mastery(a);
            this.masteryB = mastery(b);
            this.colorA = color(a);
            this.colorB = color(b);
            this.alignA = alignment(a);
            this.alignB = alignment(b);
            this.willA = will(a);
            this.willB = will(b);
            long seed = (long) id * 0x9E3779B97F4A7C15L ^ this.start * 0xC2B2AE3D27D4EB4FL;
            this.contest = new BattleOfWills.Contest(this.start + ConquerorClashRules.INTRO, seed, this.masteryA, this.masteryB);
        }

        long age() {
            return this.level.m_46467_() - this.start;
        }

        boolean has(Entity e) {
            return e == this.a || e == this.b;
        }

        S2CConquerorClash message(int phase) {
            return new S2CConquerorClash(this.id, phase, this.a.m_19879_(), this.b.m_19879_(), this.atA.f_82479_, this.atA.f_82480_,
                this.atA.f_82481_, this.atB.f_82479_, this.atB.f_82480_, this.atB.f_82481_, (float) this.radius, (float) this.v,
                this.colorA, this.colorB, (int) this.age(), this.alignA, this.alignB, this.willA, this.willB, this.contest.seed(),
                (short) this.masteryA, (short) this.masteryB, this.contest.bits());
        }
    }

    /** A body blasted out (the bubble's wind, or the loser thrown): flown level through everything, then let down where there is room. */
    static final class Blast {
        final Entity body;
        final ServerLevel level;
        final double dx;
        final double dz;
        final double y;
        int left;
        /** 4.8.1: who threw it (null: it flies through everything, as before), and its speed now (blocks a tick) as it ploughs. */
        LivingEntity owner;
        double speed;
        /** After 4.8.2: told where it came down (Thunder Bagua's blast: server/SwordServer.thunderBagua), or null. */
        java.util.function.Consumer<Vec3> landed;

        Blast(Entity body, ServerLevel level, double dx, double dz, int ticks) {
            this.body = body;
            this.level = level;
            this.dx = dx;
            this.dz = dz;
            this.y = body.m_20186_();
            this.left = ticks;
        }
    }

    /** 4.8.1: where a ploughing body came down: dust lingering there a while. */
    record Dust(ServerLevel level, double x, double y, double z, long until) {
    }

    static final java.util.List<Dust> DUSTS = new java.util.ArrayList<>();
    static final int DUST_TICKS = 50;

    static final Map<Integer, Clash> CLASHES = new HashMap<>();
    static final Map<UUID, Clash> BY_PLAYER = new HashMap<>();
    static final Map<Integer, Blast> BLASTS = new HashMap<>();
    /** When each charging player began to charge (game tick). */
    static final Map<UUID, Long> CHARGING_SINCE = new HashMap<>();
    static int next = 1;

    private ConquerorClash() {
    }

    /** Each server tick for a player (ConquerorRelease.charging): when their charge began is kept. */
    static void charging(ServerPlayer player, boolean charging) {
        UUID id = player.m_20148_();
        if (!charging) {
            CHARGING_SINCE.remove(id);
        } else if (!CHARGING_SINCE.containsKey(id)) {
            CHARGING_SINCE.put(id, player.m_9236_().m_46467_());
        }
    }

    /** How long {@code player} has been charging G (ticks; 0 when not). */
    static long held(ServerPlayer player) {
        Long since = CHARGING_SINCE.get(player.m_20148_());
        return since == null ? 0L : Math.max(0L, player.m_9236_().m_46467_() - since);
    }

    /** A party's alignment (0 if it cannot be read; 4.6.5: Shanks's his own, good). */
    static int alignment(LivingEntity party) {
        if (party instanceof com.hexhaki.piece.npc.Shanks) {
            return com.hexhaki.piece.npc.ShanksRules.ALIGNMENT;
        }
        try {
            return party instanceof ServerPlayer player ? ProfileServer.of(player).alignment() : 0;
        } catch (RuntimeException failure) {
            return 0;
        }
    }

    /** 4.6.5: a party's Conqueror's mastery (a player's own; Shanks's an Emperor's: npc/ShanksRules.MASTERY). */
    static int mastery(LivingEntity party) {
        if (party instanceof ServerPlayer player) {
            return HakiData.mastery(player, HakiType.CONQUEROR);
        }
        return party instanceof com.hexhaki.piece.npc.Shanks ? com.hexhaki.piece.npc.ShanksRules.MASTERY : 0;
    }

    /** 4.6.5: a party's Haki colour (a player's will's; Shanks's the red with the pure black core). */
    static int color(LivingEntity party) {
        return party instanceof ServerPlayer player ? RyouServer.color(player) : 0xFF000000 | com.hexhaki.piece.haki.HakiColour.RED.rim;
    }

    /** 4.6.5: a party's will (haki/ConquerorWill code: a player's; Shanks's his own, with his own lines). */
    static int will(LivingEntity party) {
        if (party instanceof ServerPlayer player) {
            return WillServer.will(player).ordinal();
        }
        return party instanceof com.hexhaki.piece.npc.Shanks ? com.hexhaki.piece.haki.ConquerorWill.SHANKS.ordinal() : 0;
    }

    /** 4.6.5: a clip of the clash's on a party (a player's through the original's animations; Shanks's on his model). */
    static void clip(LivingEntity party, String name, int fade) {
        if (party instanceof ServerPlayer player) {
            // after 4.8.2: with a weapon (anything) in hand the clash moves the body and the legs only, the arms left to the
            // blade's own animations (the clips' _armed copies: tools/clash_armed_clips.py)
            ConquerorRelease.clashClip(player, player.m_21205_().m_41619_() ? name : name + "_armed", fade);
        } else if (party instanceof com.hexhaki.piece.npc.Shanks shanks) {
            shanks.clip(com.hexhaki.piece.npc.ShanksRules.clip(name));
        }
    }

    /** True while {@code player} is in a clash: their release is swallowed by it, they are held where they stand. */
    public static boolean busy(Entity player) {
        return player != null && BY_PLAYER.containsKey(player.m_20148_());
    }

    /**
     * {@code player} lets their radial release out ({@code power} 0..1), G held {@code releaseHeld} ticks: a clash with another player
     * charging near, if there is one ({@link ConquerorClashRules#clashes}); true if it began (the release is then swallowed by it).
     */
    static boolean begin(ServerPlayer player, float power, long releaseHeld) {
        if (!(player.m_9236_() instanceof ServerLevel level) || busy(player) || releaseHeld < ConquerorClashRules.HOLD_LEAST) {
            return false;
        }
        double radius = ConquerorLightningPath.radius(HakiData.mastery(player, HakiType.CONQUEROR), power);
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (ServerPlayer other : level.m_6907_()) {
            if (other == player || !other.m_6084_() || other.m_5833_() || busy(other) || !HakiData.flag(other, "conquerorCharging")
                || !hostile(player, other)) {
                continue; // 6.2.6: crewmates and allies never clash their wills
            }
            double distance = other.m_20182_().m_82554_(player.m_20182_());
            float charge = Math.max(0.04F, Math.min(1.0F, HakiData.integer(other, "conquerorCharge") / 100.0F));
            double theirs = ConquerorLightningPath.radius(HakiData.mastery(other, HakiType.CONQUEROR), charge);
            if (ConquerorClashRules.clashes(releaseHeld, held(other), distance, radius, theirs) && distance < bestDistance) {
                best = other;
                bestDistance = distance;
            }
        }
        // 4.6.5: Shanks charging in answer (server/ShanksHaki) clashes as a player charging would
        for (com.hexhaki.piece.npc.Shanks shanks : ShanksHaki.chargers(level, player.m_20182_(), radius + 2.0)) {
            if (busy(shanks)) {
                continue;
            }
            double distance = shanks.m_20182_().m_82554_(player.m_20182_());
            double theirs = ConquerorLightningPath.radius(com.hexhaki.piece.npc.ShanksRules.MASTERY, ShanksHaki.power(shanks));
            if (ConquerorClashRules.clashes(releaseHeld, ShanksHaki.held(shanks), distance, radius, theirs) && distance < bestDistance) {
                best = shanks;
                bestDistance = distance;
            }
        }
        if (best == null) {
            return false;
        }
        // the other's charge goes into the clash: it is let go of without a release of its own
        if (best instanceof ServerPlayer other) {
            try {
                HakiData.flag(other, "conquerorCharging", false);
                HakiData.integer(other, "conquerorCharge", 0);
                HakiData.integer(other, "conquerorChargeTicks", 0);
            } catch (RuntimeException failure) {
                // the charge is the original's; the clash goes on
            }
        } else if (best instanceof com.hexhaki.piece.npc.Shanks shanks) {
            ShanksHaki.taken(shanks);
        }
        CHARGING_SINCE.remove(best.m_20148_());
        Clash clash = new Clash(next++, level, player, best);
        CLASHES.put(clash.id, clash);
        BY_PLAYER.put(player.m_20148_(), clash);
        BY_PLAYER.put(best.m_20148_(), clash);
        face(clash.a, clash.atA, clash.atB);
        face(clash.b, clash.atB, clash.atA);
        clip(clash.a, "conqueror_clash", 4);
        clip(clash.b, "conqueror_clash", 4);
        Vec3 meet = meeting(clash);
        // 5.0.3: the wills colliding heard as HexPiece's own clash recording, alone. 5.1.8: played by each client that sees the clash
        // begin (client/haki/ConquerorClashFx: the opening recording, then this
        // first collision and the struggle if it goes on long enough), not from here
        send(clash, S2CConquerorClash.START);
        try {
            com.hexhaki.fx.Impact.quake(level, meet, clash.radius * 2.5, 1.0F, 30);
        } catch (RuntimeException failure) {
            // the shake is the original's
        }
        return true;
    }

    /** Turns {@code party} at {@code at} to face {@code toward} (4.6.5: an NPC set there, body and head turned). */
    static void face(LivingEntity party, Vec3 at, Vec3 toward) {
        double dx = toward.f_82479_ - at.f_82479_;
        double dz = toward.f_82481_ - at.f_82481_;
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        if (party instanceof ServerPlayer player) {
            player.m_8999_(player.m_284548_(), at.f_82479_, at.f_82480_, at.f_82481_, yaw, 0.0F);
            return;
        }
        party.m_7678_(at.f_82479_, at.f_82480_, at.f_82481_, yaw, 0.0F);
        party.f_20883_ = yaw;
        party.f_20885_ = yaw;
    }

    /** Where the two Haki meet now: 4.7.1 the middle of the line between their eyes (as the clients draw it). */
    static Vec3 meeting(Clash clash) {
        double t = ConquerorClashRules.meeting(clash.v);
        Vec3 eyeA = clash.atA.m_82520_(0.0, clash.a.m_146892_().f_82480_ - clash.a.m_20186_(), 0.0);
        Vec3 eyeB = clash.atB.m_82520_(0.0, clash.b.m_146892_().f_82480_ - clash.b.m_20186_(), 0.0);
        return eyeA.m_82549_(eyeB.m_82546_(eyeA).m_82490_(t));
    }

    /** 6.2.6: whether {@code a} and {@code b} are foes (their wills clash only then: no friendly fire, no clash with one's crew). */
    static boolean hostile(ServerPlayer a, ServerPlayer b) {
        try {
            return com.hexhaki.fruit.FruitUtil.foe(a, b) && com.hexhaki.fruit.FruitUtil.foe(b, a);
        } catch (RuntimeException failure) {
            return true;
        }
    }

    /**
     * 6.2.6 (THE WILL OF BATTLE): M1 pressed by {@code player} in their clash's Battle of Wills (C2SConquerorTap, packet {@code seq}):
     * timed here, by the tick it arrived and the player's own measured round trip (haki/BattleOfWills.pressedAt), taken once per timing
     * opportunity, a duplicate, a spam press or one outside the contest rejected. Nothing the client says about timing or grade is used.
     */
    public static void tap(ServerPlayer player, int seq) {
        Clash clash = BY_PLAYER.get(player.m_20148_());
        if (clash == null || clash.won != 0 || clash.draw) {
            return;
        }
        int side = player == clash.a ? 0 : player == clash.b ? 1 : -1;
        if (side < 0) {
            return;
        }
        BattleOfWills.Press press = clash.contest.press(side, clash.level.m_46467_(), latency(player), seq);
        if (press.taken()) {
            clash.v = clash.contest.bar();
            send(clash, S2CConquerorClash.TUG); // the grade seen at once
        }
    }

    /** A player's measured round trip (ms), 0 if it cannot be read. */
    static int latency(ServerPlayer player) {
        try {
            return Math.max(0, player.f_8943_);
        } catch (RuntimeException failure) {
            return 0;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Iterator<Clash> it = CLASHES.values().iterator();
        while (it.hasNext()) {
            Clash clash = it.next();
            boolean done;
            try {
                done = step(clash);
            } catch (RuntimeException failure) {
                done = true; // a clash that fails ends, never the server
            }
            if (done) {
                it.remove();
                BY_PLAYER.remove(clash.a.m_20148_(), clash);
                BY_PLAYER.remove(clash.b.m_20148_(), clash);
            }
        }
        if (!DUSTS.isEmpty()) {
            dust(DUSTS.get(0).level().m_46467_());
        }
        Iterator<Blast> blasts = BLASTS.values().iterator();
        while (blasts.hasNext()) {
            Blast blast = blasts.next();
            try {
                if (fly(blast)) {
                    blasts.remove();
                    spare(blast.body, SPARE_AFTER); // 5.5.3: its landing never hurts
                }
            } catch (RuntimeException failure) {
                blasts.remove();
            }
        }
    }

    /** 5.5.3: ticks after a Conqueror's throw lands, or its gust's push, that a fall never hurts its body. */
    public static final int SPARE_AFTER = 100;
    /** 5.5.3: bodies whose falls do not hurt, by entity id: until which game tick. */
    static final Map<Integer, Long> SPARED = new HashMap<>();

    /**
     * 5.5.3: {@code body}, thrown or pushed by a Conqueror's Haki (which never deals damage itself), takes no fall
     * damage for {@code ticks} (a throw let down off a ledge, a gust that pushed it off a cliff).
     */
    public static void spare(Entity body, int ticks) {
        if (body != null && !body.m_9236_().f_46443_) {
            long now = body.m_9236_().m_46467_();
            if (SPARED.size() > 256) {
                SPARED.values().removeIf(until -> until < now); // the long gone (one world's clock is enough to tell)
            }
            SPARED.merge(body.m_19879_(), now + ticks, Math::max);
        }
    }

    /** 5.5.3: a spared body's fall hurts nothing. */
    @SubscribeEvent
    public static void fell(LivingFallEvent event) {
        LivingEntity body = event.getEntity();
        if (body == null || body.m_9236_().f_46443_) {
            return;
        }
        Long until = SPARED.get(body.m_19879_());
        if (until != null && body.m_9236_().m_46467_() <= until || BLASTS.containsKey(body.m_19879_())) {
            event.setCanceled(true);
        }
    }

    /** One tick of a clash; true when it is over. */
    static boolean step(Clash clash) {
        boolean aHere = here(clash, clash.a);
        boolean bHere = here(clash, clash.b);
        if (!aHere || !bHere) {
            release(clash);
            send(clash, S2CConquerorClash.GONE);
            return true;
        }
        long age = clash.age();
        if (clash.draw) {
            return drawn(clash, age);
        }
        if (clash.won == 0) {
            hold(clash.a, clash.atA);
            hold(clash.b, clash.atB);
            if (age >= ConquerorClashRules.INTRO) {
                long now = clash.level.m_46467_();
                double t = now - clash.contest.start();
                // 4.6.5, 6.2.6: an NPC side (Shanks) makes its attempt as each region's middle comes, by its own rule (npc/ShanksRules)
                for (int side = 0; side < 2; side++) {
                    LivingEntity party = side == 0 ? clash.a : clash.b;
                    if (party instanceof ServerPlayer) {
                        continue;
                    }
                    for (int k = 0; k < BattleOfWills.OPPORTUNITIES; k++) {
                        if (t >= BattleOfWills.middle(clash.contest.seed(), k) && clash.contest.grade(side, k) == BattleOfWills.Grade.NONE) {
                            BattleOfWills.Grade g = com.hexhaki.piece.npc.ShanksRules.grade(clash.contest.seed(), k);
                            clash.contest.npc(side, k, g, g == BattleOfWills.Grade.PERFECT ? 0.5 : com.hexhaki.piece.npc.ShanksRules.GOOD_OFF);
                        }
                    }
                }
                clash.v = clash.contest.bar();
                if (clash.contest.over(now)) {
                    clash.won = clash.contest.winner();
                    clash.wonAt = age;
                    if (clash.won == 0) {
                        // 6.2.6: an even contest: a draw, never decided by who is A
                        clash.draw = true;
                        clash.v = 0.0;
                        send(clash, S2CConquerorClash.DRAW);
                        return false;
                    }
                    clash.v = clash.won;
                    LivingEntity winner = clash.won > 0 ? clash.a : clash.b;
                    LivingEntity loser = clash.won > 0 ? clash.b : clash.a;
                    // 4.4.6: the winner shows their will (their cut-in shows them so: haki/ClashFinale), the loser is overwhelmed
                    clip(winner, ClashFinale.winClip(ClashFinale.look(clash.won > 0 ? clash.alignA : clash.alignB)), 3);
                    clip(loser, ClashFinale.LOSE_CLIP, 2);
                    send(clash, S2CConquerorClash.WON);
                } else if (age % 2 == 0) {
                    send(clash, S2CConquerorClash.TUG);
                }
            }
            // 4.4.6: the struggle's wind and lightning are the clients' (client/haki/ClashStormSound, the lightning bangs)
            wind(clash);
            return false;
        }
        // 4.4.6: the bar shatters, the winner's cut-in (the clients: haki/ClashFinale), the bubble swelling in the winner's colour;
        // then it explodes and the loser is blown away, stunned
        LivingEntity winner = clash.won > 0 ? clash.a : clash.b;
        LivingEntity loser = clash.won > 0 ? clash.b : clash.a;
        hold(winner, clash.won > 0 ? clash.atA : clash.atB);
        long since = age - clash.wonAt;
        if (since < ClashFinale.EXPLODE) {
            hold(loser, clash.won > 0 ? clash.atB : clash.atA);
            wind(clash);
            // 5.0.3: the clash's own recording alone (the Gura fruit's crack and rumble borrowed here are gone)
            return false;
        }
        Vec3 meet = loser.m_20182_().m_82520_(0.0, 1.2, 0.0);
        Vec3 mid = clash.middle;
        // 5.0.3: the bubble bursting heard as one of HexPiece's own Conqueror's recordings, alone (two old blasts, two quakes and the
        // impact were five at once); sent at the explosion's SCALE: heard as far, at its own loudness
        com.hexhaki.piece.PieceSounds.playAt(winner, mid.f_82479_, mid.f_82480_, mid.f_82481_, ConquerorMix.EXPLOSION, ConquerorMix.SCALE, 0.9F);
        try {
            com.hexhaki.fx.Impact.quake(clash.level, mid, clash.radius * 3.0, 1.4F, 36);
        } catch (RuntimeException failure) {
            // the shake is the original's
        }
        double dx = loser.m_20185_() - winner.m_20185_();
        double dz = loser.m_20189_() - winner.m_20189_();
        double l = Math.max(1.0E-6, Math.hypot(dx, dz));
        // 6.2.6 (THE WILL OF BATTLE): between two players the loser is down no longer than ConquerorClashRules.PVP_STUN (ConquerorRelease.hold
        // is where the shared crowd-control ladder applies to it), then briefly protected from the winner's follow-ups; Shanks's as before
        boolean pvp = winner instanceof ServerPlayer && loser instanceof ServerPlayer;
        int stun = com.hexhaki.piece.boss.BossGuard.immovable(loser) ? 0 : ConquerorClashRules.loserStun(alignment(winner), pvp);
        // 5.5.3: the winner's blow does not hurt the loser; the loser is thrown, felled and spared its fall
        BY_PLAYER.remove(loser.m_20148_(), clash);
        // 4.8.1: ploughing through the blocks in its way until its momentum is spent, down in its crater (torn out through server/Scars:
        // nothing dropped, protected and claimed blocks left, the mobGriefing rule obeyed, everything grown back later: no lasting damage)
        throwThrough(clash.level, loser, winner, dx / l * ConquerorClashRules.THROW_SPEED, dz / l * ConquerorClashRules.THROW_SPEED,
            Math.max(1, stun));
        if (stun > 0) {
            ConquerorRelease.hold(clash.level, loser, stun);
        }
        if (pvp) {
            com.hexhaki.piece.clash.ClashHooks.protect(loser, winner, ConquerorClashRules.PLOUGH_MOST + stun + ConquerorClashRules.PROTECT);
        }
        send(clash, S2CConquerorClash.END);
        if (winner instanceof com.hexhaki.piece.npc.Shanks shanks) {
            ShanksHaki.won(shanks, loser); // 4.6.5: he spares the one he beat
        }
        if (loser instanceof com.hexhaki.piece.npc.Shanks shanks) {
            ShanksHaki.lost(shanks); // 4.6.9: he takes it well
        }
        return true;
    }

    /**
     * 6.2.6: a drawn Battle of Wills: the bar shatters at its middle, the bubble swells in both colours and bursts, and both are thrown
     * apart level (through nothing), briefly down, neither stunned nor protected; both released.
     */
    static boolean drawn(Clash clash, long age) {
        long since = age - clash.wonAt;
        hold(clash.a, clash.atA);
        hold(clash.b, clash.atB);
        if (since < ClashFinale.EXPLODE) {
            wind(clash);
            return false;
        }
        Vec3 mid = clash.middle;
        com.hexhaki.piece.PieceSounds.playAt(clash.a, mid.f_82479_, mid.f_82480_, mid.f_82481_, ConquerorMix.EXPLOSION, ConquerorMix.SCALE, 1.0F);
        try {
            com.hexhaki.fx.Impact.quake(clash.level, mid, clash.radius * 2.5, 1.1F, 28);
        } catch (RuntimeException failure) {
            // the shake is the original's
        }
        double dx = clash.b.m_20185_() - clash.a.m_20185_();
        double dz = clash.b.m_20189_() - clash.a.m_20189_();
        double l = Math.max(1.0E-6, Math.hypot(dx, dz));
        BY_PLAYER.remove(clash.a.m_20148_(), clash);
        BY_PLAYER.remove(clash.b.m_20148_(), clash);
        int downA = com.hexhaki.piece.clash.ClashHooks.control(clash.b, clash.a, ConquerorClashRules.DRAW_DOWN);
        int downB = com.hexhaki.piece.clash.ClashHooks.control(clash.a, clash.b, ConquerorClashRules.DRAW_DOWN);
        launch(clash.level, clash.a, -dx / l * ConquerorClashRules.DRAW_SPEED, -dz / l * ConquerorClashRules.DRAW_SPEED,
            ConquerorClashRules.DRAW_TICKS, Math.max(1, downA));
        launch(clash.level, clash.b, dx / l * ConquerorClashRules.DRAW_SPEED, dz / l * ConquerorClashRules.DRAW_SPEED,
            ConquerorClashRules.DRAW_TICKS, Math.max(1, downB));
        spare(clash.a, SPARE_AFTER);
        spare(clash.b, SPARE_AFTER);
        send(clash, S2CConquerorClash.END);
        for (LivingEntity party : new LivingEntity[] {clash.a, clash.b}) {
            if (party instanceof com.hexhaki.piece.npc.Shanks shanks) {
                ShanksHaki.lost(shanks);
            }
        }
        return true;
    }

    /**
     * 6.2.6: a clash ended early (a party died, left, changed dimension or became a spectator): whoever is still here is let go at
     * once, their clash pose cleared; nothing else follows.
     */
    static void release(Clash clash) {
        for (LivingEntity party : new LivingEntity[] {clash.a, clash.b}) {
            BY_PLAYER.remove(party.m_20148_(), clash);
            if (party instanceof ServerPlayer player && player.m_6084_() && !player.m_213877_()) {
                try {
                    ConquerorRelease.clashClip(player, "__clear__", 3);
                } catch (RuntimeException failure) {
                    // the pose is the original's
                }
            } else if (party instanceof com.hexhaki.piece.npc.Shanks shanks && shanks.m_6084_()) {
                ShanksHaki.lost(shanks);
            }
        }
    }

    /** {@code player} still in the clash's world, alive, here. */
    static boolean here(Clash clash, LivingEntity player) {
        return player.m_6084_() && !player.m_213877_() && player.m_9236_() == clash.level && !player.m_5833_();
    }

    /** {@code player} held where they stood (back if they drift off it), unmoving (4.6.5: an NPC's path stopped too). */
    static void hold(LivingEntity player, Vec3 at) {
        if (player instanceof net.minecraft.world.entity.Mob mob) {
            mob.m_21573_().m_26573_();
        }
        if (player.m_20182_().m_82557_(at) > 0.09) {
            player.m_6021_(at.f_82479_, at.f_82480_, at.f_82481_);
        }
        player.m_20256_(Vec3.f_82478_);
        player.f_19864_ = true;
    }

    /** The bubble's wind: every body but the two that is in it or near its skin is blasted out. */
    static void wind(Clash clash) {
        double reach = clash.radius + ConquerorClashRules.SKIN;
        AABB box = new AABB(clash.middle.f_82479_ - reach, clash.middle.f_82480_ - reach, clash.middle.f_82481_ - reach,
            clash.middle.f_82479_ + reach, clash.middle.f_82480_ + reach, clash.middle.f_82481_ + reach);
        List<Entity> caught = new ArrayList<>();
        for (Entity e : clash.level.m_45933_(null, box)) {
            if (clash.has(e) || BLASTS.containsKey(e.m_19879_()) || e.m_5833_() || !e.m_6084_() || e.m_20159_() || busy(e)
                || com.hexhaki.piece.boss.BossGuard.immovable(e)) {
                continue; // a boss stands in the clash's wind
            }
            if (ConquerorClashRules.caught(e.m_20182_().m_82554_(clash.middle), clash.radius)) {
                caught.add(e);
            }
        }
        for (Entity e : caught) {
            double dx = e.m_20185_() - clash.middle.f_82479_;
            double dz = e.m_20189_() - clash.middle.f_82481_;
            double l = Math.hypot(dx, dz);
            if (l < 1.0E-3) {
                double a = e.m_19879_() * 2.399963;
                dx = Math.cos(a);
                dz = Math.sin(a);
                l = 1.0;
            }
            launch(clash.level, e, dx / l * ConquerorClashRules.BLAST_SPEED, dz / l * ConquerorClashRules.BLAST_SPEED,
                ConquerorClashRules.BLAST_TICKS, ConquerorClashRules.BLAST_DOWN);
        }
    }

    /**
     * 4.8.1: {@code body} thrown by {@code owner} level at ({@code dx}, {@code dz}) a tick, ploughing through the blocks
     * in its way until its momentum is spent ({@link #plough}), felled for {@code down}.
     */
    /**
     * After 4.8.2: Thunder Bagua's throw (server/SwordServer.thunderBagua): {@code body} hurled level through what it can break, as the
     * clash's loser is, {@code landed} told where it comes down (or where it died on the way).
     */
    static void hurl(ServerLevel level, Entity body, LivingEntity owner, double dx, double dz, int down, java.util.function.Consumer<Vec3> landed) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            landed.accept(body.m_20182_()); // a boss is never thrown: the landing's blast comes where it stands
            return;
        }
        throwThrough(level, body, owner, dx, dz, down);
        Blast blast = BLASTS.get(body.m_19879_());
        if (blast != null) {
            blast.landed = landed;
        }
    }

    static void throwThrough(ServerLevel level, Entity body, LivingEntity owner, double dx, double dz, int down) {
        launch(level, body, dx, dz, ConquerorClashRules.PLOUGH_MOST, down);
        Blast blast = BLASTS.get(body.m_19879_());
        if (blast != null) {
            blast.owner = owner;
            blast.speed = Math.sqrt(dx * dx + dz * dz);
        }
    }

    /** {@code body} sent flying level at ({@code dx}, {@code dz}) a tick for {@code ticks}, through everything; a body that lives falls ragdolled for {@code down}. */
    static void launch(ServerLevel level, Entity body, double dx, double dz, int ticks, int down) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return; // a boss is never sent flying (boss/BossGuard)
        }
        BLASTS.put(body.m_19879_(), new Blast(body, level, dx, dz, ticks));
        body.m_20256_(new Vec3(dx, 0.0, dz));
        body.f_19864_ = true;
        if (body instanceof LivingEntity living) {
            HakiFalls.knockDown(level, living, down, false);
        }
    }

    /** One tick of a blasted body's flight; true when it is down. */
    static boolean fly(Blast blast) {
        Entity body = blast.body;
        if (body.m_213877_() || !body.m_6084_() || body.m_9236_() != blast.level) {
            if (blast.landed != null && body.m_9236_() == blast.level) {
                blast.landed.accept(body.m_20182_()); // after 4.8.2: Thunder Bagua's blast where it died
            }
            return true;
        }
        if (blast.owner != null) {
            return plough(blast);
        }
        double x = body.m_20185_() + blast.dx;
        double z = body.m_20189_() + blast.dz;
        body.m_6021_(x, blast.y, z);
        body.m_20256_(new Vec3(blast.dx, 0.0, blast.dz));
        body.f_19864_ = true;
        if (--blast.left > 0) {
            return false;
        }
        // let down where there is room: straight up out of whatever it flew into
        for (int up = 0; up < 48 && !blast.level.m_45786_(body); up++) {
            body.m_6021_(body.m_20185_(), Math.floor(body.m_20186_()) + 1.0, body.m_20189_());
        }
        body.m_20256_(new Vec3(blast.dx * 0.15, 0.0, blast.dz * 0.15));
        body.f_19864_ = true;
        return true;
    }

    /**
     * 4.8.1: one tick of a thrown body's flight, half a block at a time: every
     * block its body would be in bursts (its own break, seen and heard) and is torn out as a crater's are (server/Scars: nothing dropped,
     * protected and claimed blocks and block entities left, grown back {@link Craters#REPAIR} later, the mobGriefing rule obeyed; with
     * none of that allowed it flies through as before), each taking its hardness's share of the speed (ConquerorClashRules.breakCost);
     * an unbreakable block stops it dead. Its speed spent: down where it is, a small crater round it, a burst of dust that lingers.
     */
    static boolean plough(Blast blast) {
        Entity body = blast.body;
        ServerLevel level = blast.level;
        double length = Math.max(1.0E-6, Math.sqrt(blast.dx * blast.dx + blast.dz * blast.dz));
        double ux = blast.dx / length;
        double uz = blast.dz / length;
        boolean griefing = level.m_46469_().m_46207_(net.minecraft.world.level.GameRules.f_46132_);
        double moved = 0.0;
        boolean stopped = false;
        while (moved < blast.speed && blast.speed > ConquerorClashRules.PLOUGH_STOP) {
            double step = Math.min(0.5, blast.speed - moved);
            double nx = body.m_20185_() + ux * step;
            double nz = body.m_20189_() + uz * step;
            net.minecraft.world.phys.AABB box = body.m_20191_();
            double ox = nx - body.m_20185_();
            double oy = blast.y - body.m_20186_();
            double oz = nz - body.m_20189_();
            double cost = smash(blast, level, griefing, box.f_82288_ + ox, box.f_82289_ + oy, box.f_82290_ + oz, box.f_82291_ + ox,
                box.f_82292_ + oy, box.f_82293_ + oz);
            if (cost < 0.0) {
                stopped = true;
                break;
            }
            blast.speed -= cost * step / 0.5;
            body.m_6021_(nx, blast.y, nz);
            moved += step;
        }
        blast.speed *= ConquerorClashRules.PLOUGH_DRAG;
        body.m_20256_(new Vec3(ux * blast.speed, 0.0, uz * blast.speed));
        body.f_19864_ = true;
        if (!stopped && blast.speed > ConquerorClashRules.PLOUGH_STOP && --blast.left > 0) {
            return false;
        }
        // down: in its crater (out of a block only if it is still in one it could not break)
        for (int up = 0; up < 48 && !level.m_45786_(body); up++) {
            body.m_6021_(body.m_20185_(), Math.floor(body.m_20186_()) + 1.0, body.m_20189_());
        }
        body.m_20256_(Vec3.f_82478_);
        body.f_19864_ = true;
        Vec3 at = body.m_20182_();
        if (griefing) {
            Craters.open(level, blast.owner, at.m_82520_(0.0, 0.4, 0.0), 1.6);
        }
        level.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123796_, at.f_82479_, at.f_82480_ + 0.4, at.f_82481_, 40, 1.3, 0.4, 1.3, 0.09);
        level.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123759_, at.f_82479_, at.f_82480_ + 0.5, at.f_82481_, 24, 0.9, 0.5, 0.9, 0.06);
        level.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123755_, at.f_82479_, at.f_82480_ + 0.3, at.f_82481_, 12, 1.0, 0.3, 1.0, 0.03);
        // 5.0.3: no borrowed quake boom where a hurled body comes down (Thunder Bagua's own blast is heard there: SwordServer.baguaBlast)
        DUSTS.add(new Dust(level, at.f_82479_, at.f_82480_, at.f_82481_, level.m_46467_() + DUST_TICKS));
        if (blast.landed != null) {
            blast.landed.accept(at); // after 4.8.2: Thunder Bagua's blast where it came down
        }
        return true;
    }

    /**
     * 4.8.1: every block in the box (min to max) bursts and is torn out (the speed it costs), or -1 when an unbreakable block is in the way.
     * A block it may not tear (claimed, protected, a block entity, no mobGriefing, the scars' budget spent) it passes through.
     */
    static double smash(Blast blast, ServerLevel level, boolean griefing, double x0, double y0, double z0, double x1, double y1, double z1) {
        double cost = 0.0;
        Scars scars = Scars.of(level);
        for (int x = (int) Math.floor(x0); x <= (int) Math.floor(x1 - 1.0E-7); x++) {
            for (int y = (int) Math.floor(y0); y <= (int) Math.floor(y1 - 1.0E-7); y++) {
                for (int z = (int) Math.floor(z0); z <= (int) Math.floor(z1 - 1.0E-7); z++) {
                    net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z);
                    net.minecraft.world.level.block.state.BlockState state = level.m_8055_(pos);
                    if (state.m_60795_() || !state.m_60819_().m_76178_()) {
                        continue;
                    }
                    float hardness = state.m_60800_(level, pos);
                    if (hardness < 0.0F) {
                        return -1.0;
                    }
                    cost += ConquerorClashRules.breakCost(hardness);
                    if (griefing && scars.room()) {
                        level.m_46796_(2001, pos, net.minecraft.world.level.block.Block.m_49956_(state));
                        scars.tear(blast.owner, pos, java.util.List.of(), Craters.REPAIR);
                    }
                }
            }
        }
        return cost;
    }

    /** 4.8.1: the dust where a ploughing body came down, lingering {@link #DUST_TICKS} ticks. */
    static void dust(long now) {
        java.util.Iterator<Dust> it = DUSTS.iterator();
        while (it.hasNext()) {
            Dust dust = it.next();
            if (now >= dust.until()) {
                it.remove();
                continue;
            }
            if (now % 3 == 0) {
                dust.level().m_8767_(net.minecraft.core.particles.ParticleTypes.f_123796_, dust.x(), dust.y() + 0.3, dust.z(), 5, 1.6, 0.3, 1.6, 0.012);
                dust.level().m_8767_(net.minecraft.core.particles.ParticleTypes.f_123762_, dust.x(), dust.y() + 0.2, dust.z(), 3, 1.4, 0.2, 1.4, 0.01);
            }
        }
    }

    /** A body flying through everything is not hurt by the walls it passes (nor anything else while it flies). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void attacked(LivingAttackEvent event) {
        LivingEntity body = event.getEntity();
        if (body != null && !body.m_9236_().f_46443_ && BLASTS.containsKey(body.m_19879_())) {
            event.setCanceled(true);
        }
    }

    static void send(Clash clash, int phase) {
        S2CConquerorClash message = clash.message(phase);
        PieceNetwork.around(clash.a, message);
        if (clash.b.m_9236_() == clash.level && clash.a.m_20280_(clash.b) > 64.0 * 64.0) {
            PieceNetwork.around(clash.b, message);
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        CHARGING_SINCE.remove(event.getEntity().m_20148_());
        // 6.2.6: a party leaving ends its clash at once, the other released (the tick would find it gone; this is sooner and certain)
        Clash clash = BY_PLAYER.get(event.getEntity().m_20148_());
        if (clash != null && CLASHES.remove(clash.id, clash)) {
            release(clash);
            send(clash, S2CConquerorClash.GONE);
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        CLASHES.clear();
        BY_PLAYER.clear();
        BLASTS.clear();
        DUSTS.clear();
        CHARGING_SINCE.clear();
        SPARED.clear();
    }
}
