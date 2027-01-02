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
import com.hexhaki.piece.haki.ClashFinale;
import com.hexhaki.piece.haki.ConquerorClashRules;
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.haki.ConquerorMix;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CConquerorClash;
import com.hexhaki.piece.npc.Warlord;
import com.hexhaki.piece.npc.WarlordWill;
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
 * <p>The contest between them is the tug of M1 taps (haki/ConquerorClashRules): each tap counted here ({@link #tap}, at most one a
 * tick), an NPC side tapping by its own rule; decided by the server alone, a draw only when dead even at the end.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ConquerorClash {
    /** One clash. A let the release out; B was charging. */
    static final class Clash {
        final int id;
        final ServerLevel level;
        /** a player, or a warlord (npc/Warlord: server/WarlordHaki); A let the release out (always a player), B was charging. */
        final LivingEntity a;
        final LivingEntity b;
        final Vec3 atA;
        final Vec3 atB;
        final Vec3 middle;
        final double radius;
        final long start;
        /** How mighty the two wills are (clash/ClashMight.wills): how big all of it is. */
        final double might;
        final int masteryA;
        final int masteryB;
        final int colorA;
        final int colorB;
        /** Each one's Conqueror's will (haki/ConquerorWill code: the winner's line and the look of their picture, haki/ClashFinale). */
        final int willA;
        final int willB;
        double v;
        /** The tug: each side's counted taps this tick and the tick of its last that counted; an NPC side's taps not yet whole. */
        int tapsA;
        int tapsB;
        long lastTapA = ConquerorClashRules.NEVER;
        long lastTapB = ConquerorClashRules.NEVER;
        final double[] carryA = {0.0};
        final double[] carryB = {0.0};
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
            this.masteryA = mastery(a);
            this.masteryB = mastery(b);
            this.might = com.hexhaki.piece.clash.ClashMight.wills(this.masteryA, this.masteryB);
            this.radius = ConquerorClashRules.bubble(this.atA.m_82554_(this.atB)) * com.hexhaki.piece.clash.ClashMight.bubble(this.might);
            this.start = level.m_46467_();
            this.colorA = color(a);
            this.colorB = color(b);
            this.willA = will(a);
            this.willB = will(b);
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
                this.colorA, this.colorB, (int) this.age(), this.willA, this.willB, 0L,
                (short) this.masteryA, (short) this.masteryB, 0);
        }
    }

    /**
     * A body sent flying: the loser of a clash, both of a drawn one, whoever stands in the bubble's wind. It flies level, over steps, and goes
     * through nothing: a wall stops it (haki/CrashRules, server/Crashes). Only a hurled one ({@link #hurl}) ploughs through what it can break.
     */
    static final class Blast {
        final Entity body;
        final ServerLevel level;
        final double dx;
        final double dz;
        /** The height it flies at: where it was thrown from, and higher by every step it goes over. */
        double y;
        int left;
        /** Its speed now (blocks a tick), and the share of it left after a tick (1: as fast to the end of its time). */
        double speed;
        double keeps = 1.0;
        /** Whether it crashes into a wall with dust and a shake (the two who clashed), or is only stopped by it (whoever stood about). */
        boolean crashes;
        /** Who hurled it through what is in the way (null: walls stop it); whose the crater is where it comes down. */
        LivingEntity owner;
        LivingEntity by;
        /** After 4.8.2: told where it came down (Thunder Bagua's blast: server/SwordServer.thunderBagua), or null. */
        java.util.function.Consumer<Vec3> landed;

        Blast(Entity body, ServerLevel level, double dx, double dz, int ticks) {
            this.body = body;
            this.level = level;
            this.dx = dx;
            this.dz = dz;
            this.y = body.m_20186_();
            this.left = ticks;
            this.speed = Math.sqrt(dx * dx + dz * dz);
        }
    }

    /** 4.8.1: where a thrown body came down: dust lingering there a while. */
    record Dust(ServerLevel level, double x, double y, double z, long until) {
    }

    static final java.util.List<Dust> DUSTS = WorldMemory.of(new java.util.ArrayList<>());
    static final int DUST_TICKS = 50;

    static final Map<Integer, Clash> CLASHES = WorldMemory.of(new HashMap<>());
    static final Map<UUID, Clash> BY_PLAYER = WorldMemory.of(new HashMap<>());
    static final Map<Integer, Blast> BLASTS = WorldMemory.of(new HashMap<>());
    /** When each charging player began to charge (game tick). */
    static final Map<UUID, Long> CHARGING_SINCE = WorldMemory.of(new HashMap<>());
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

    /** What a party's will weighs: its Conqueror's mastery (a player's own, more with its Legend ranks; a warlord's: npc/WarlordWill.mastery). */
    static int mastery(LivingEntity party) {
        if (party instanceof ServerPlayer player) {
            return com.hexhaki.piece.progress.ProgressRules.will(HakiData.mastery(player, HakiType.CONQUEROR),
                ProgressServer.points(player, com.hexhaki.piece.progress.Attribute.CONQUEROR));
        }
        return party instanceof Warlord w ? WarlordWill.mastery(w.who()) : 0;
    }

    /** A party's Haki colour, its will's. */
    static int color(LivingEntity party) {
        return party instanceof ServerPlayer player ? RyouServer.color(player)
            : 0xFF000000 | (party instanceof Warlord w ? WarlordWill.will(w.who()).haki : com.hexhaki.piece.haki.HakiColour.RED).rim;
    }

    /** A party's will (haki/ConquerorWill code: a player's; a warlord's his own, with his own lines). */
    static int will(LivingEntity party) {
        if (party instanceof ServerPlayer player) {
            return WillServer.will(player).ordinal();
        }
        return party instanceof Warlord w ? WarlordWill.will(w.who()).ordinal() : 0;
    }

    /** A clip of the clash's on a party (a player's through the original's animations; a warlord's on his model). */
    static void clip(LivingEntity party, String name, int fade) {
        if (party instanceof ServerPlayer player) {
            // after 4.8.2: with a weapon (anything) in hand the clash moves the body and the legs only, the arms left to the
            // blade's own animations (the clips' _armed copies: tools/clash_armed_clips.py)
            ConquerorRelease.clashClip(player, player.m_21205_().m_41619_() ? name : name + "_armed", fade);
        } else if (party instanceof Warlord w) {
            int state = WarlordWill.state(name);
            w.will(state);
            w.hakiUntil = w.m_9236_().m_46467_() + WarlordHaki.after(state);
        }
    }

    /**
     * True while {@code player} is in a clash of wills or of fists (server/FistClash): their release is swallowed by it, they are held where
     * it has them, nothing else takes them.
     */
    public static boolean busy(Entity player) {
        return player != null && (BY_PLAYER.containsKey(player.m_20148_()) || FistClash.busy(player));
    }

    /** Whether {@code player} is held in a scene of another kind (a theft, an awakening, a cutscene's grip): no clash begins with them meanwhile. */
    static boolean apart(ServerPlayer player) {
        return com.hexhaki.piece.boss.BossGuard.immovable(player) || Pins.pinned(player, player.m_9236_().m_46467_());
    }

    /**
     * {@code player} lets their radial release out ({@code power} 0..1), G held {@code releaseHeld} ticks: a clash with another player
     * charging near, if there is one ({@link ConquerorClashRules#clashes}); true if it began (the release is then swallowed by it).
     */
    static boolean begin(ServerPlayer player, float power, long releaseHeld) {
        if (!(player.m_9236_() instanceof ServerLevel level) || busy(player) || apart(player)
            || releaseHeld < ConquerorClashRules.HOLD_LEAST) {
            return false;
        }
        double radius = ConquerorLightningPath.radius(HakiData.mastery(player, HakiType.CONQUEROR), power);
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (ServerPlayer other : level.m_6907_()) {
            if (other == player || !other.m_6084_() || other.m_5833_() || busy(other) || apart(other) || !HakiData.flag(other, "conquerorCharging")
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
        // a warlord charging (server/WarlordHaki) clashes as a player charging would
        for (Warlord w : WarlordHaki.chargers(level, player.m_20182_(), radius + 2.0)) {
            if (busy(w)) {
                continue;
            }
            double distance = w.m_20182_().m_82554_(player.m_20182_());
            double theirs = ConquerorLightningPath.radius(WarlordWill.mastery(w.who()), WarlordHaki.power(w));
            if (ConquerorClashRules.clashes(releaseHeld, WarlordHaki.held(w), distance, radius, theirs) && distance < bestDistance) {
                best = w;
                bestDistance = distance;
            }
        }
        if (best == null) {
            return false;
        }
        // nobody is carried through a clash: whoever is in either's arms stands behind them
        CarryServer.shelters(player);
        if (best instanceof ServerPlayer other) {
            CarryServer.shelters(other);
        }
        // the other's charge goes into the clash: it is let go of without a release of its own
        if (best instanceof ServerPlayer other) {
            try {
                HakiData.flag(other, "conquerorCharging", false);
                HakiData.integer(other, "conquerorCharge", 0);
                HakiData.integer(other, "conquerorChargeTicks", 0);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "ConquerorClash.begin");
                // the charge is the original's; the clash goes on
            }
        } else if (best instanceof Warlord w) {
            WarlordHaki.taken(w, player);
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
            com.hexhaki.fx.Impact.quake(level, meet, clash.radius * 2.5, shaken(clash, 1.0F), 30);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorClash.begin");
            // the shake is the original's
        }
        return true;
    }

    /** The ground's shake at {@code strength}, up to half as hard again the mightier the two wills (clash/ClashMight). */
    static float shaken(Clash clash, float strength) {
        return (float) (strength * (1.0 + 0.3 * clash.might));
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
            com.hexhaki.piece.Guard.failed(failure, "ConquerorClash.hostile");
            return true;
        }
    }

    /**
     * M1 tapped by {@code player} in their clash (C2SConquerorTap): whoever taps the faster pushes the bar to the other side. A tap counts
     * from the end of the collision's introduction, at most one a tick (twenty a second, whatever clicks faster); {@code seq} is kept for
     * the message's shape only.
     */
    public static void tap(ServerPlayer player, int seq) {
        Clash clash = BY_PLAYER.get(player.m_20148_());
        if (clash == null) {
            FistClash.tap(player);
            return;
        }
        if (clash.won != 0 || clash.draw || clash.age() < ConquerorClashRules.INTRO) {
            return;
        }
        long now = clash.level.m_46467_();
        if (player == clash.a && ConquerorClashRules.counts(now, clash.lastTapA)) {
            clash.lastTapA = now;
            clash.tapsA++;
        } else if (player == clash.b && ConquerorClashRules.counts(now, clash.lastTapB)) {
            clash.lastTapB = now;
            clash.tapsB++;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        for (Clash clash : new java.util.ArrayList<>(CLASHES.values())) {
            if (CLASHES.get(clash.id) != clash) {
                continue; // cut short by what came of another one this tick
            }
            boolean done;
            try {
                done = step(clash);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "ConquerorClash.tick");
                done = true; // a clash that fails ends, never the server
            }
            if (done) {
                CLASHES.remove(clash.id, clash);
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
                com.hexhaki.piece.Guard.failed(failure, "ConquerorClash.tick");
                blasts.remove();
            }
        }
    }

    /** 5.5.3: ticks after a Conqueror's throw lands, or its gust's push, that a fall never hurts its body. */
    public static final int SPARE_AFTER = 100;
    /** 5.5.3: bodies whose falls do not hurt, by entity id: until which game tick. */
    static final Map<Integer, Long> SPARED = WorldMemory.of(new HashMap<>());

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
                // a warlord taps at his own rate, harder as the bar comes against him (npc/WarlordWill)
                if (!(clash.a instanceof ServerPlayer)) {
                    clash.tapsA += WarlordWill.taps(clash.carryA, WarlordWill.rate(clash.v));
                }
                if (!(clash.b instanceof ServerPlayer)) {
                    clash.tapsB += WarlordWill.taps(clash.carryB, WarlordWill.rate(-clash.v));
                }
                clash.v = ConquerorClashRules.step(clash.v, clash.tapsA, clash.tapsB, clash.masteryA, clash.masteryB);
                clash.tapsA = 0;
                clash.tapsB = 0;
                boolean over = age >= ConquerorClashRules.INTRO + ConquerorClashRules.GAME_MOST;
                int decided = ConquerorClashRules.winner(clash.v, over);
                if (decided != 0 || over) {
                    clash.won = decided;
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
                    clip(winner, ClashFinale.winClip(ClashFinale.look(ConquerorWill.byCode(clash.won > 0 ? clash.willA : clash.willB))), 3);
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
            com.hexhaki.fx.Impact.quake(clash.level, mid, clash.radius * 3.0, shaken(clash, 1.4F), 36 + (int) (14 * clash.might));
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorClash.step");
            // the shake is the original's
        }
        double dx = loser.m_20185_() - winner.m_20185_();
        double dz = loser.m_20189_() - winner.m_20189_();
        double l = Math.max(1.0E-6, Math.hypot(dx, dz));
        // a player who loses, to a player or to a warlord, is down no longer than ConquerorClashRules.PVP_STUN (ConquerorRelease.hold is where
        // the shared crowd-control ladder applies to it), then briefly protected from another player's follow-ups; a warlord waits it out
        boolean pvp = winner instanceof ServerPlayer && loser instanceof ServerPlayer;
        BY_PLAYER.remove(loser.m_20148_(), clash);
        int stun = com.hexhaki.piece.boss.BossGuard.immovable(loser) ? 0 : ConquerorClashRules.loserStun(pvp || winner instanceof Warlord);
        // 5.5.3: the winner's blow does not hurt the loser; the loser is thrown, felled and spared its fall
        // far, until its momentum is spent, or as far as the first wall: it crashes into that (server/Crashes)
        double thrown = ConquerorClashRules.THROW_SPEED * com.hexhaki.piece.clash.ClashMight.hurled(clash.might);
        fling(clash.level, loser, winner, dx / l * thrown, dz / l * thrown, Math.max(1, stun));
        if (stun > 0) {
            ConquerorRelease.hold(clash.level, loser, stun);
        }
        if (pvp) {
            com.hexhaki.piece.clash.ClashHooks.protect(loser, winner, ConquerorClashRules.PLOUGH_MOST + stun + ConquerorClashRules.PROTECT);
        }
        send(clash, S2CConquerorClash.END);
        if (winner instanceof Warlord w) {
            WarlordHaki.won(w); // he waits on the one he beat
        }
        if (loser instanceof Warlord w) {
            WarlordHaki.lost(w, winner); // he stands where he is (boss/BossGuard), his will broken, open to every blow
        }
        return true;
    }

    /**
     * 6.2.6: a drawn Battle of Wills: the bar shatters at its middle, the bubble swells in both colours and bursts, and both are thrown
     * apart level, as far as a wall lets them, briefly down, neither stunned nor protected; both released.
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
            com.hexhaki.fx.Impact.quake(clash.level, mid, clash.radius * 2.5, shaken(clash, 1.1F), 28 + (int) (14 * clash.might));
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorClash.drawn");
            // the shake is the original's
        }
        double dx = clash.b.m_20185_() - clash.a.m_20185_();
        double dz = clash.b.m_20189_() - clash.a.m_20189_();
        double l = Math.max(1.0E-6, Math.hypot(dx, dz));
        BY_PLAYER.remove(clash.a.m_20148_(), clash);
        BY_PLAYER.remove(clash.b.m_20148_(), clash);
        int downA = com.hexhaki.piece.clash.ClashHooks.control(clash.b, clash.a, ConquerorClashRules.DRAW_DOWN);
        int downB = com.hexhaki.piece.clash.ClashHooks.control(clash.a, clash.b, ConquerorClashRules.DRAW_DOWN);
        double thrown = ConquerorClashRules.DRAW_SPEED * com.hexhaki.piece.clash.ClashMight.hurled(clash.might);
        launch(clash.level, clash.a, -dx / l * thrown, -dz / l * thrown, ConquerorClashRules.DRAW_TICKS, Math.max(1, downA));
        launch(clash.level, clash.b, dx / l * thrown, dz / l * thrown, ConquerorClashRules.DRAW_TICKS, Math.max(1, downB));
        spare(clash.a, SPARE_AFTER);
        spare(clash.b, SPARE_AFTER);
        send(clash, S2CConquerorClash.END);
        for (LivingEntity party : new LivingEntity[] {clash.a, clash.b}) {
            if (party instanceof Warlord w) {
                WarlordHaki.parted(w);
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
                    com.hexhaki.piece.Guard.failed(failure, "ConquerorClash.release");
                    // the pose is the original's
                }
            } else if (party instanceof Warlord w && w.m_6084_()) {
                WarlordHaki.parted(w);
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
                || com.hexhaki.piece.boss.BossGuard.immovable(e) || Kin.of(clash.a, e) || Kin.of(clash.b, e)) {
                continue; // a boss stands in the clash's wind; it parts round the family of either of the two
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
            blow(clash.level, e, dx / l * ConquerorClashRules.BLAST_SPEED, dz / l * ConquerorClashRules.BLAST_SPEED,
                ConquerorClashRules.BLAST_TICKS, ConquerorClashRules.BLAST_DOWN);
        }
    }

    /**
     * Thunder Bagua's throw (server/SwordServer.thunderBagua) and the Phoenix's talon kick's: {@code body} hurled level at ({@code dx},
     * {@code dz}) a tick, ploughing through the blocks it can break until its momentum is spent ({@link #plough}), felled for {@code down};
     * {@code landed} told where it comes down (or where it died on the way).
     */
    static void hurl(ServerLevel level, Entity body, LivingEntity owner, double dx, double dz, int down, java.util.function.Consumer<Vec3> landed) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            landed.accept(body.m_20182_()); // a boss is never thrown: the landing's blast comes where it stands
            return;
        }
        Blast blast = blow(level, body, dx, dz, ConquerorClashRules.PLOUGH_MOST, down);
        if (blast != null) {
            blast.owner = owner;
            blast.by = owner;
            blast.keeps = ConquerorClashRules.PLOUGH_DRAG;
            blast.landed = landed;
        }
    }

    /**
     * The loser of a clash thrown by {@code winner} level at ({@code dx}, {@code dz}) a tick until its momentum is spent, or into the first
     * wall, felled for {@code down}.
     */
    static void fling(ServerLevel level, Entity body, LivingEntity winner, double dx, double dz, int down) {
        Blast blast = blow(level, body, dx, dz, ConquerorClashRules.PLOUGH_MOST, down);
        if (blast != null) {
            blast.by = winner;
            blast.keeps = ConquerorClashRules.PLOUGH_DRAG;
            blast.crashes = true;
        }
    }

    /** One of the two in a clash sent flying level at ({@code dx}, {@code dz}) a tick for {@code ticks}, or into the first wall; felled for {@code down}. */
    static void launch(ServerLevel level, Entity body, double dx, double dz, int ticks, int down) {
        Blast blast = blow(level, body, dx, dz, ticks, down);
        if (blast != null) {
            blast.crashes = true;
        }
    }

    /** {@code body} sent flying level, a body that lives felled for {@code down}: its flight, or null when nothing moves it. */
    private static Blast blow(ServerLevel level, Entity body, double dx, double dz, int ticks, int down) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return null; // a boss is never sent flying (boss/BossGuard)
        }
        Blast blast = new Blast(body, level, dx, dz, ticks);
        BLASTS.put(body.m_19879_(), blast);
        body.m_20256_(new Vec3(dx, 0.0, dz));
        body.f_19864_ = true;
        if (body instanceof LivingEntity living) {
            HakiFalls.knockDown(level, living, down, false);
        }
        return blast;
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
        double length = Math.max(1.0E-6, Math.sqrt(blast.dx * blast.dx + blast.dz * blast.dz));
        double ux = blast.dx / length;
        double uz = blast.dz / length;
        Crashes.Thrown thrown = new Crashes.Thrown(body);
        double sunk = blast.y - body.m_20186_();
        if (sunk > 0.0 && sunk < SINKS_MOST) {
            thrown.move(0.0, sunk, 0.0); // what its own weight took it down since the last tick
        }
        com.hexhaki.piece.haki.CrashRules.Went went = com.hexhaki.piece.haki.CrashRules.go(thrown, ux, uz, blast.speed);
        blast.y = body.m_20186_();
        if (body instanceof ServerPlayer) {
            body.m_6021_(body.m_20185_(), body.m_20186_(), body.m_20189_()); // their own game is told
        }
        double speed = blast.speed;
        blast.speed = Math.max(0.0, speed * blast.keeps - went.climbed() * com.hexhaki.piece.haki.CrashRules.CLIMB_COST);
        if (went.crashed()) {
            Crashes.into(blast.level, body, ux, uz, blast.crashes ? speed : 0.0);
            body.m_20256_(Vec3.f_82478_); // down off the wall by its own weight
            body.f_19864_ = true;
            return true;
        }
        if (--blast.left > 0 && blast.speed > ConquerorClashRules.PLOUGH_STOP) {
            body.m_20256_(new Vec3(ux * blast.speed, 0.0, uz * blast.speed));
            body.f_19864_ = true;
            return false;
        }
        if (blast.keeps < 1.0) {
            spent(blast);
        }
        double slides = Math.min(blast.speed, 0.3);
        body.m_20256_(new Vec3(ux * slides, 0.0, uz * slides));
        body.f_19864_ = true;
        return true;
    }

    /** More than this below its height (blocks) a body is no longer let sink back up to it: something else moved it. */
    private static final double SINKS_MOST = 0.6;
    /** How far under a body whose momentum is spent the ground is still what it came down on (blocks). */
    private static final double LANDS = 1.5;

    /** A body's momentum spent over the ground: down in a small crater, in a burst of dust that lingers. */
    private static void spent(Blast blast) {
        Entity body = blast.body;
        ServerLevel level = blast.level;
        AABB box = body.m_20191_();
        if (level.m_45756_(body, new AABB(box.f_82288_, box.f_82289_ - LANDS, box.f_82290_, box.f_82291_, box.f_82292_, box.f_82293_))) {
            return; // in the air: it falls from here
        }
        Vec3 at = body.m_20182_();
        if (blast.by != null && level.m_46469_().m_46207_(net.minecraft.world.level.GameRules.f_46132_)) {
            Craters.open(level, blast.by, at.m_82520_(0.0, 0.4, 0.0), 1.6);
        }
        level.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123796_, at.f_82479_, at.f_82480_ + 0.4, at.f_82481_, 40, 1.3, 0.4, 1.3, 0.09);
        level.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123759_, at.f_82479_, at.f_82480_ + 0.5, at.f_82481_, 24, 0.9, 0.5, 0.9, 0.06);
        level.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123755_, at.f_82479_, at.f_82480_ + 0.3, at.f_82481_, 12, 1.0, 0.3, 1.0, 0.03);
        DUSTS.add(new Dust(level, at.f_82479_, at.f_82480_, at.f_82481_, level.m_46467_() + DUST_TICKS));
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
        // 5.0.3: no borrowed quake boom where a hurled body comes down (Thunder Bagua's own blast is heard there: SwordServer.baguaBlast)
        spent(blast);
        if (blast.landed != null) {
            blast.landed.accept(body.m_20182_()); // after 4.8.2: Thunder Bagua's blast where it came down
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

    /** 4.8.1: the dust where a thrown body came down, lingering {@link #DUST_TICKS} ticks. */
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

    /** Whether {@code body} is in the air of a throw that carries it by hand ({@link #fly}). */
    static boolean flying(Entity body) {
        return !BLASTS.isEmpty() && BLASTS.containsKey(body.m_19879_());
    }

    /**
     * Nothing hurts a body while it flies, nor the wall it comes to; and a clash of wills is between the two alone: nobody else's blow,
     * ball, star or lightning touches either of them while it lasts, and neither touches anybody.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void attacked(LivingAttackEvent event) {
        LivingEntity body = event.getEntity();
        if (body == null || body.m_9236_().f_46443_) {
            return;
        }
        if (flying(body) || !BY_PLAYER.isEmpty() && !event.getSource().m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_)
            && (BY_PLAYER.containsKey(body.m_20148_()) || event.getSource().m_7639_() != null && BY_PLAYER.containsKey(event.getSource().m_7639_().m_20148_()))) {
            event.setCanceled(true);
        }
    }

    static void send(Clash clash, int phase) {
        S2CConquerorClash message = clash.message(phase);
        PieceNetwork.around(clash.a, message);
        // (cut short, A may be out of this world: nobody follows them any more, and whoever is left hears it from B's side)
        if (phase == S2CConquerorClash.GONE || clash.b.m_9236_() == clash.level && clash.a.m_20280_(clash.b) > 64.0 * 64.0) {
            PieceNetwork.around(clash.b, message);
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        CHARGING_SINCE.remove(event.getEntity().m_20148_());
        // 6.2.6: a party leaving ends its clash at once, the other released (the tick would find it gone; this is sooner and certain)
        cut(event.getEntity());
    }

    /** The clash {@code player} is in, of wills or of fists, is over as it stands: the other is let go of, nobody wins. */
    static void cut(LivingEntity player) {
        FistClash.cut(player);
        Clash clash = BY_PLAYER.get(player.m_20148_());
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
