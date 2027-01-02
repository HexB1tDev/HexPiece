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

import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.fx.Impact;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.clash.ClashHooks;
import com.hexhaki.piece.clash.ClashMight;
import com.hexhaki.piece.fist.KingArt;
import com.hexhaki.piece.fist.KingRules;
import com.hexhaki.piece.fist.KingRules.Coat;
import com.hexhaki.piece.fist.MeetPath;
import com.hexhaki.piece.fist.MeetRules;
import com.hexhaki.piece.haki.ConquerorClashRules;
import com.hexhaki.piece.ironfist.IronSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CFistClash;
import com.hexhaki.piece.npc.Warlord;
import com.hexhaki.piece.npc.WarlordWill;
import java.util.ArrayList;
import java.util.HashMap;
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
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Two Kingbreakers thrown at each other ({@link Kingbreaker} finds the two): the fists meet (fist/MeetRules has the clock and the numbers).
 * Both gather, run at each other and strike fist to fist, and the taps of M1 decide whose goes through. Each brings the strongest Armament
 * Haki they have, whatever was on: what it is, its mastery and its Legend ranks weigh their taps. The loser takes the winner's punch in
 * full, never the last of their health, and is thrown as far as the first wall (server/Crashes). A draw throws both back.
 *
 * <p>Where both stand is laid as it begins ({@link #lay}) and sent to every client, which places both bodies by it (client/fist/MeetFx); a
 * player's own game moves them, the server only sees to it that they are there. Nobody else's blow lands on either meanwhile. A warlord with
 * his fists free answers a held punch the same way.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class FistClash {
    /** How far a player may be from where they should stand before they are set there (blocks). */
    static final double ASTRAY = 3.0;
    /** The bystanders this near the touch are pushed out of it (blocks, before its might). */
    static final double SHOVES = 4.5;
    /** The ground flies up at this many places round the end of it, this far out (blocks). */
    static final int BURSTS = 4;
    static final double BURST_OUT = 1.5;

    static final class Meeting {
        final int id;
        final ServerLevel level;
        final LivingEntity a;
        final LivingEntity b;
        final MeetPath path;
        final long start;
        final int tierA;
        final int tierB;
        final int strengthA;
        final int strengthB;
        final int colorA;
        final int colorB;
        final double might;
        double v;
        int tapsA;
        int tapsB;
        long lastA = ConquerorClashRules.NEVER;
        long lastB = ConquerorClashRules.NEVER;
        final double[] carry = {0.0};
        /** The clips begun so far: 0 the leap back, 1 the charge, 2 its last stride and the swing. */
        int act;
        boolean touched;
        /** 1 A won, -1 B, 0 still on; {@code decided}: at which age (-1 not yet), a draw too. */
        int won;
        long decided = -1;

        Meeting(int id, ServerLevel level, LivingEntity a, LivingEntity b, MeetPath path) {
            this.id = id;
            this.level = level;
            this.a = a;
            this.b = b;
            this.path = path;
            this.start = level.m_46467_();
            this.tierA = tier(a);
            this.tierB = tier(b);
            this.strengthA = strength(a, this.tierA);
            this.strengthB = strength(b, this.tierB);
            this.colorA = KingArt.rgb(coat(this.tierA), ConquerorClash.color(a) & 0xFFFFFF);
            this.colorB = KingArt.rgb(coat(this.tierB), ConquerorClash.color(b) & 0xFFFFFF);
            this.might = MeetRules.might(this.strengthA, this.strengthB);
        }

        long age() {
            return this.level.m_46467_() - this.start;
        }

        S2CFistClash message(int phase, boolean whole) {
            return new S2CFistClash(this.id, phase, this.a.m_19879_(), this.b.m_19879_(), (int) this.age(), (float) this.v, this.tierA, this.tierB,
                this.strengthA, this.strengthB, this.colorA, this.colorB, whole ? this.path : null);
        }

        /** The middle of the two fists now. */
        Vec3 fists() {
            double along = MeetRules.given(this.v);
            return new Vec3(this.path.mx() + this.path.ux() * along, this.path.height(along) + 1.27, this.path.mz() + this.path.uz() * along);
        }
    }

    private static final Map<Integer, Meeting> MEETINGS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Meeting> BY_BODY = WorldMemory.of(new HashMap<>());
    /** Whom the winner's fist is going through this moment: it leaves them their last health. */
    private static int spared = -1;
    private static int next = 1;

    private FistClash() {
    }

    /** Whether {@code body} is in a meeting of fists. */
    public static boolean busy(Entity body) {
        return body != null && !BY_BODY.isEmpty() && BY_BODY.containsKey(body.m_20148_());
    }

    static int tier(LivingEntity party) {
        return party instanceof ServerPlayer player ? Kingbreaker.tier(player) : MeetRules.CONQUEROR;
    }

    static int strength(LivingEntity party, int tier) {
        return party instanceof ServerPlayer player ? Kingbreaker.strength(player, tier)
            : MeetRules.strength(tier, party instanceof Warlord w ? WarlordWill.mastery(w.who()) : 0, 0.0);
    }

    /** What a tier looks like on the fist. */
    static Coat coat(int tier) {
        return tier >= MeetRules.RYOU ? Coat.RYOU : tier == MeetRules.ARMAMENT ? Coat.ARMAMENT : Coat.BARE;
    }

    // ------------------------------------------------------------------------------------------------------ the beginning

    /** {@code player}'s punch and {@code foe}'s meet; false where there is no room for it. */
    static boolean begin(ServerPlayer player, LivingEntity foe) {
        if (!(player.m_9236_() instanceof ServerLevel level) || foe.m_9236_() != level || ConquerorClash.busy(player) || ConquerorClash.busy(foe)
            || ConquerorClash.apart(player) || foe instanceof ServerPlayer held && ConquerorClash.apart(held)) {
            return false;
        }
        MeetPath path = lay(level, player, foe);
        if (path == null) {
            return false;
        }
        Kingbreaker.taken(player);
        CarryServer.shelters(player);
        if (foe instanceof ServerPlayer other) {
            Kingbreaker.taken(other);
            CarryServer.shelters(other);
        }
        Meeting m = new Meeting(next++, level, player, foe, path);
        MEETINGS.put(m.id, m);
        BY_BODY.put(player.m_20148_(), m);
        BY_BODY.put(foe.m_20148_(), m);
        clip(m.a, "fist_gather", 2);
        clip(m.b, "fist_gather", 2);
        send(m, S2CFistClash.START, true);
        IronFist.sound(player, m.fists(), IronSounds.CHARGE, 1.1F, 0.9F);
        return true;
    }

    /**
     * The line the two run along: its middle between them, each leaping back to {@link MeetRules#APART} apart as far as there is room and
     * ground, and the height of the feet along it: the ground's where they stand on it, else the straight line between them. Null when they are
     * all but one above the other.
     */
    private static MeetPath lay(ServerLevel level, LivingEntity a, LivingEntity b) {
        Vec3 at = a.m_20182_();
        Vec3 to = b.m_20182_();
        double dx = to.f_82479_ - at.f_82479_;
        double dz = to.f_82481_ - at.f_82481_;
        double gap = Math.hypot(dx, dz);
        if (Math.abs(to.f_82480_ - at.f_82480_) > Math.max(2.5, gap * 0.6)) {
            return null;
        }
        if (gap < 0.05) {
            Vec3 look = a.m_20154_();
            dx = look.f_82479_;
            dz = look.f_82481_;
        }
        double l = Math.max(1.0E-6, Math.hypot(dx, dz));
        double ux = dx / l;
        double uz = dz / l;
        double mx = (at.f_82479_ + to.f_82479_) / 2.0;
        double mz = (at.f_82481_ + to.f_82481_) / 2.0;
        double half = gap / 2.0;
        double restA = MeetRules.REACH / 2.0 * size(a);
        double restB = MeetRules.REACH / 2.0 * size(b);
        double backA = Math.max(restA, room(level, a, mx, mz, -ux, -uz, half));
        double backB = Math.max(restB, room(level, b, mx, mz, ux, uz, half));
        float[] heights = new float[MeetPath.HEIGHTS];
        for (int k = 0; k < heights.length; k++) {
            double along = MeetPath.place(k, backA, backB);
            double u = half < 0.05 ? 0.5 : Math.max(0.0, Math.min(1.0, (along + half) / (2.0 * half)));
            double line = at.f_82480_ + (to.f_82480_ - at.f_82480_) * u;
            Vec3 g = MaguMoves.ground(level, new Vec3(mx + ux * along, line, mz + uz * along), 1.4, 1.6);
            heights[k] = (float) (g != null ? g.f_82480_ : line);
        }
        // a step at a time, never a wall: what stands higher than a leap over the one before it is run through, not up
        for (int k = 1; k < heights.length; k++) {
            heights[k] = Math.min(heights[k], heights[k - 1] + 1.3F);
        }
        return new MeetPath(mx, mz, ux, uz, half, backA, restA, half, backB, restB, MeetRules.run(2.0 * Math.max(backA, backB)), heights);
    }

    private static double size(LivingEntity body) {
        return body instanceof Warlord w ? w.who().size : 1.0;
    }

    /** How far out of the middle {@code body} may leap back, from {@code half} out: open air for it, and ground under it if it stands on some. */
    private static double room(ServerLevel level, LivingEntity body, double mx, double mz, double ux, double uz, double half) {
        double back = half;
        double want = MeetRules.APART / 2.0;
        boolean stands = body.m_20096_();
        AABB box = body.m_20191_();
        Vec3 at = body.m_20182_();
        while (back < want) {
            double to = Math.min(want, back + 0.5);
            double x = mx + ux * to;
            double z = mz + uz * to;
            Vec3 g = stands ? MaguMoves.ground(level, new Vec3(x, at.f_82480_, z), 1.2, 1.2) : at;
            if (g == null || !level.m_45756_(body, box.m_82386_(x - at.f_82479_, g.f_82480_ - at.f_82480_ + 0.05, z - at.f_82481_))) {
                break;
            }
            back = to;
        }
        return back;
    }

    /** M1 tapped by {@code player}: counted from the fists' touch, at most one a tick. */
    static void tap(ServerPlayer player) {
        Meeting m = BY_BODY.get(player.m_20148_());
        if (m == null || m.decided >= 0 || m.age() < m.path.meets() + MeetRules.TELLS) {
            return;
        }
        long now = m.level.m_46467_();
        if (player == m.a && ConquerorClashRules.counts(now, m.lastA)) {
            m.lastA = now;
            m.tapsA++;
        } else if (player == m.b && ConquerorClashRules.counts(now, m.lastB)) {
            m.lastB = now;
            m.tapsB++;
        }
    }

    // ------------------------------------------------------------------------------------------------------ its ticks

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || MEETINGS.isEmpty()) {
            return;
        }
        for (Meeting m : new ArrayList<>(MEETINGS.values())) {
            if (MEETINGS.get(m.id) != m) {
                continue; // cut short by what came of another one this tick
            }
            boolean done;
            try {
                done = step(m);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "FistClash.tick");
                free(m); // one that fails ends, never the server
                done = true;
            }
            if (done) {
                MEETINGS.remove(m.id);
                BY_BODY.remove(m.a.m_20148_(), m);
                BY_BODY.remove(m.b.m_20148_(), m);
            }
        }
    }

    /** The meeting {@code body} is in, if any, is over as it stands: whoever else is in it is let go of. */
    static void cut(LivingEntity body) {
        Meeting m = BY_BODY.get(body.m_20148_());
        if (m != null && MEETINGS.remove(m.id, m)) {
            free(m);
            send(m, S2CFistClash.GONE, false);
        }
    }

    private static boolean step(Meeting m) {
        long age = m.age();
        if (!here(m, m.a) || !here(m, m.b) || age < 0) {
            free(m);
            send(m, S2CFistClash.GONE, false);
            return true;
        }
        place(m, m.a, true, age);
        place(m, m.b, false, age);
        int meets = m.path.meets();
        if (m.act == 0 && age >= MeetRules.GATHER) {
            m.act = 1;
            launch(m);
        }
        if (m.act == 1 && age >= meets - MeetRules.SWING) {
            m.act = 2;
            clip(m.a, "fist_swing", 1);
            clip(m.b, "fist_swing", 1);
            sound(m, m.fists(), IronSounds.SWING, 1.2F, 0.7F);
        }
        if (!m.touched && age >= meets) {
            m.touched = true;
            touch(m);
        }
        if (m.decided < 0) {
            if (age >= meets + MeetRules.TELLS) {
                if (m.b instanceof Warlord) {
                    m.tapsB += WarlordWill.taps(m.carry, WarlordWill.rate(-m.v));
                }
                m.v = MeetRules.step(m.v, m.tapsA, m.tapsB, m.strengthA, m.strengthB);
                m.tapsA = 0;
                m.tapsB = 0;
                boolean over = age >= meets + MeetRules.TELLS + MeetRules.GAME_MOST;
                int won = MeetRules.winner(m.v, over);
                if (won != 0 || over) {
                    m.won = won;
                    m.decided = age;
                    m.v = won;
                    if (won != 0) {
                        clip(won > 0 ? m.a : m.b, "fist_win", 2);
                        clip(won > 0 ? m.b : m.a, "fist_give", 2);
                    }
                    send(m, won == 0 ? S2CFistClash.DRAW : S2CFistClash.WON, true);
                    return false;
                }
            }
            if (age % 2 == 0 && age >= meets) {
                send(m, S2CFistClash.TUG, age % 20 == 0);
            }
            return false;
        }
        if (age - m.decided < MeetRules.BREAKS) {
            return false;
        }
        BY_BODY.remove(m.a.m_20148_(), m);
        BY_BODY.remove(m.b.m_20148_(), m);
        if (m.won == 0) {
            drawn(m);
        } else {
            through(m, m.won > 0 ? m.a : m.b, m.won > 0 ? m.b : m.a);
        }
        send(m, S2CFistClash.END, false);
        return true;
    }

    /** {@code party} where it stands now: a warlord is set there, a player's own game carries them (set there only once far off it). */
    private static void place(Meeting m, LivingEntity party, boolean a, long age) {
        double[] feet = new double[3];
        m.path.feet(a, age, m.v, feet);
        party.f_19789_ = 0.0F;
        if (party instanceof ServerPlayer player) {
            Vec3 at = player.m_20182_();
            if (at.m_82557_(new Vec3(feet[0], feet[1], feet[2])) > ASTRAY * ASTRAY) {
                player.m_8999_(m.level, feet[0], feet[1], feet[2], m.path.yaw(a), 0.0F);
            }
            // (up in the air for longer than a server lets anybody float)
            IronFist.State s = IronFist.state(player);
            s.busyUntil = Math.max(s.busyUntil, m.level.m_46467_() + 2L);
            if (!s.lifting) {
                IronFist.fly(player, s, true);
            }
            return;
        }
        float yaw = m.path.yaw(a);
        party.m_7678_(feet[0], feet[1], feet[2], yaw, 0.0F);
        party.f_20883_ = yaw;
        party.f_20885_ = yaw;
        party.m_20256_(Vec3.f_82478_);
    }

    /** Both off at each other: the ground kicked away behind them. */
    private static void launch(Meeting m) {
        for (LivingEntity party : new LivingEntity[] {m.a, m.b}) {
            clip(party, "fist_dash", 1);
            Vec3 at = party.m_20182_();
            sound(m, at, IronSounds.DASH, 1.2F, 0.75F);
            sound(m, at, IronSounds.SLAM, (float) (0.5 + 0.3 * m.might), 1.15F);
            Impact.quake(m.level, at, 16.0 + 10.0 * m.might, (float) (0.25 + 0.2 * m.might), 7);
        }
    }

    /** The fists meet: the shock of it, and whoever stands too near pushed out of it. */
    private static void touch(Meeting m) {
        clip(m.a, "fist_press", 1);
        clip(m.b, "fist_press", 1);
        Vec3 at = m.fists();
        send(m, S2CFistClash.TUG, true);
        Impact.quake(m.level, at, 30.0 + 26.0 * m.might, (float) (0.7 + 0.4 * m.might), 14 + (int) (10 * m.might));
        sound(m, at, IronSounds.HEAVY, 1.5F, 0.8F);
        sound(m, at, IronSounds.BOOM, (float) (1.0 + 0.6 * m.might), 0.8F);
        if (m.tierA > MeetRules.NONE || m.tierB > MeetRules.NONE) {
            sound(m, at, IronSounds.HAKI, 1.2F, 0.75F);
        }
        double reach = SHOVES * (1.0 + 0.4 * m.might);
        List<LivingEntity> near = m.level.m_6443_(LivingEntity.class, new AABB(at.f_82479_, at.f_82480_, at.f_82481_, at.f_82479_, at.f_82480_, at.f_82481_).m_82400_(reach), e -> e.m_6084_() && !e.m_5833_() && e != m.a && e != m.b);
        for (LivingEntity body : near) {
            Vec3 way = body.m_20182_().m_82546_(at);
            double flat = Math.hypot(way.f_82479_, way.f_82481_);
            if (flat > reach || BossGuard.immovable(body) || ConquerorClash.busy(body) || Kin.spares(m.a, body) || Kin.spares(m.b, body)) {
                continue;
            }
            double push = 1.1 * (1.0 - 0.5 * flat / reach);
            StyleCombat.push(body, new Vec3(flat < 1.0E-3 ? push : way.f_82479_ / flat * push, 0.32, flat < 1.0E-3 ? 0.0 : way.f_82481_ / flat * push));
            ConquerorClash.spare(body, ConquerorClash.SPARE_AFTER);
        }
    }

    /** The winner's fist goes through: the loser struck, thrown and felled, the ground broken under it. */
    private static void through(Meeting m, LivingEntity winner, LivingEntity loser) {
        Vec3 at = m.fists();
        double way = winner == m.a ? 1.0 : -1.0;
        double ux = m.path.ux() * way;
        double uz = m.path.uz() * way;
        Impact.quake(m.level, at, 40.0 + 30.0 * m.might, (float) (0.9 + 0.5 * m.might), 20 + (int) (14 * m.might));
        sound(m, at, IronSounds.BOOM, (float) (1.3 + 0.7 * m.might), 0.65F);
        sound(m, at, IronSounds.SMASH, 1.4F, 0.8F);
        sound(m, at, IronSounds.RUMBLE, (float) (0.8 + 0.6 * m.might), 0.6F);
        double beyond = MeetRules.beyond(m.might);
        burst(m, winner, at, at.m_82520_(ux * beyond, 0.0, uz * beyond));
        ConquerorClash.spare(winner, ConquerorClash.SPARE_AFTER);
        float deals = MeetRules.blow(KingRules.damage(false, 1.0, coat(winner == m.a ? m.tierA : m.tierB)), loser.m_21223_());
        spared = loser.m_19879_();
        try {
            loser.f_19802_ = 0;
            loser.m_6469_(winner instanceof ServerPlayer p ? StyleCombat.style(p) : WarlordMoves.source((Warlord) winner), deals);
        } finally {
            spared = -1;
        }
        boolean players = winner instanceof ServerPlayer && loser instanceof ServerPlayer;
        if (!BossGuard.immovable(loser) && loser.m_6084_()) {
            double speed = MeetRules.THROWN * ClashMight.hurled(m.might);
            ConquerorClash.fling(m.level, loser, winner, ux * speed, uz * speed, MeetRules.DOWN);
            ConquerorRelease.hold(m.level, loser, MeetRules.DOWN);
        }
        if (players) {
            ClashHooks.protect(loser, winner, ConquerorClashRules.PLOUGH_MOST + MeetRules.DOWN + ConquerorClashRules.PROTECT);
        }
        if (winner instanceof Warlord w) {
            WarlordHaki.fistWon(w);
        }
        if (loser instanceof Warlord w) {
            WarlordHaki.fistLost(w);
        }
    }

    /** Neither gave way: both thrown back. */
    private static void drawn(Meeting m) {
        Vec3 at = m.fists();
        Impact.quake(m.level, at, 36.0 + 26.0 * m.might, (float) (0.8 + 0.4 * m.might), 18);
        sound(m, at, IronSounds.BOOM, (float) (1.2 + 0.6 * m.might), 0.7F);
        burst(m, m.a, at, at);
        double speed = MeetRules.DRAWN * ClashMight.hurled(m.might);
        for (LivingEntity party : new LivingEntity[] {m.a, m.b}) {
            double way = party == m.a ? -1.0 : 1.0;
            ConquerorClash.spare(party, ConquerorClash.SPARE_AFTER);
            if (!BossGuard.immovable(party)) {
                int down = ClashHooks.control(party == m.a ? m.b : m.a, party, ConquerorClashRules.DRAW_DOWN);
                ConquerorClash.launch(m.level, party, m.path.ux() * way * speed, m.path.uz() * way * speed, ConquerorClashRules.DRAW_TICKS, Math.max(1, down));
            } else if (party instanceof Warlord w) {
                WarlordHaki.fistDrawn(w);
            }
        }
    }

    /** What the end leaves: the ground torn out round {@code hole}, and the Conqueror's lightning thrown out of {@code at}. */
    private static void burst(Meeting m, LivingEntity winner, Vec3 at, Vec3 hole) {
        ServerPlayer player = winner instanceof ServerPlayer p ? p : m.a instanceof ServerPlayer p ? p : null;
        if (player == null) {
            return;
        }
        Vec3 ground = MaguMoves.ground(m.level, hole, 1.0, 3.5);
        if (ground != null) {
            Craters.open(m.level, player, ground, MeetRules.crater(m.might));
            for (int k = 0; k < BURSTS; k++) {
                double a = Math.PI * 2.0 * (k + 0.5) / BURSTS;
                IronFist.debris(player, ground.m_82520_(Math.cos(a) * BURST_OUT, 0.0, Math.sin(a) * BURST_OUT), 6.0 + 4.0 * m.might, 0.8 + 0.4 * m.might,
                    4 + (int) (3 * m.might));
            }
        }
        ConquerorAura.lightning(player, m.level, at, 5.0 + 3.0 * m.might);
    }

    /** Cut short (one of them gone): whoever is still here is let go of at once. */
    private static void free(Meeting m) {
        for (LivingEntity party : new LivingEntity[] {m.a, m.b}) {
            BY_BODY.remove(party.m_20148_(), m);
            if (!party.m_6084_() || party.m_213877_()) {
                continue;
            }
            ConquerorClash.spare(party, ConquerorClash.SPARE_AFTER);
            if (party instanceof ServerPlayer player) {
                FruitUtil.animate(player, "__clear__", 3);
            } else if (party instanceof Warlord w) {
                WarlordHaki.fistDrawn(w);
            }
        }
    }

    private static boolean here(Meeting m, LivingEntity party) {
        return party.m_6084_() && !party.m_213877_() && party.m_9236_() == m.level && !party.m_5833_();
    }

    private static void clip(LivingEntity party, String name, int fade) {
        if (party instanceof ServerPlayer player) {
            FruitUtil.animate(player, name, fade);
        } else if (party instanceof Warlord w) {
            w.will(switch (name) {
                case "fist_gather" -> Warlord.FISTED;
                case "fist_dash" -> Warlord.RUSHING;
                case "fist_swing" -> Warlord.SWINGING;
                case "fist_press" -> Warlord.PRESSING;
                default -> w.act();
            });
        }
    }

    private static void sound(Meeting m, Vec3 at, String name, float volume, float pitch) {
        PieceSounds.playAt(m.a, at.f_82479_, at.f_82480_, at.f_82481_, name, volume, pitch);
    }

    private static void send(Meeting m, int phase, boolean whole) {
        S2CFistClash message = m.message(phase, whole);
        PieceNetwork.around(m.a, message);
        // (cut short, A may be out of this world: nobody follows them any more, and whoever is left hears it from B's side)
        if (phase == S2CFistClash.GONE || m.b instanceof ServerPlayer && m.b.m_20280_(m.a) > 64.0 * 64.0) {
            PieceNetwork.around(m.b, message);
        }
    }

    // ------------------------------------------------------------------------------------------------------ between the two alone

    /** Nobody else's blow lands on either while they are at it. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attacked(LivingAttackEvent event) {
        if (!BY_BODY.isEmpty() && busy(event.getEntity()) && !event.getSource().m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_)) {
            event.setCanceled(true);
        }
    }

    /** The winner's punch never takes the last of the loser's health. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void spares(LivingDamageEvent event) {
        LivingEntity body = event.getEntity();
        if (spared >= 0 && body.m_19879_() == spared) {
            event.setAmount(Math.max(0.0F, Math.min(event.getAmount(), body.m_21223_() - 1.0F)));
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        MEETINGS.clear();
        BY_BODY.clear();
    }
}
