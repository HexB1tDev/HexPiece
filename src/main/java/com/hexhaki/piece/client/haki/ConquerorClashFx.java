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
package com.hexhaki.piece.client.haki;

import com.hexhaki.piece.haki.BattleOfWills;
import com.hexhaki.piece.haki.BoltMesh;
import com.hexhaki.piece.haki.ClashArt;
import com.hexhaki.piece.haki.ClashFinale;
import com.hexhaki.piece.haki.ConquerorClashRules;
import com.hexhaki.piece.network.C2SConquerorTap;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CClash;
import com.hexhaki.piece.network.S2CConquerorClash;
import com.hexhaki.piece.ui.ClashBarView;
import com.hexhaki.piece.ui.ClashCutInView;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 3.8.2: the Conqueror's Haki clash on the clients (server/ConquerorClash, haki/ConquerorClashRules). The collision:
 * the impact frame on the two who clashed (as every clash: client/fx/ClashFx), both colours' lightning tearing out of the meeting point
 * (the one Haki lightning: HakiBolts.clash, again and again while it holds), the pressure wave; then at the meeting point the white-hot
 * impact ringed in black, each half flaring in its fighter's colour ({@link ClashArt#impact}), each fighter's Haki pouring into it
 * ({@link ClashArt#stream}), the bubble's wind ({@link ClashArt#bubble}), all drawn with the lightning (HakiBolts.draw calls
 * {@link #draw}). For the two: the bar (ui/ClashBarView) and, 6.2.6, the Battle of Wills' lane under it (haki/BattleOfWills): M1 a
 * numbered press sent instead of an attack ({@link #tap}), one's grades as the server's messages bring them ({@link #grades}).
 * 4.4.6 (haki/ClashFinale): the bar at a side, it shatters (for the two), the winner's cut-in plays for everyone who sees the clash
 * (ui/ClashCutInView, their picture: {@link ClashPortrait}), the winner's Haki swallows the bubble, which swells in their colour
 * ({@link ClashArt#swollen}); the server's END is its explosion ({@link ClashArt#explosion}), the winner's lightning thrown out of it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ConquerorClashFx {
    /** A clash as this client knows it. */
    static final class Entry {
        S2CConquerorClash last;
        long started;
        double v;
        double shownV;
        int won;
        long wonAt = -1;
        long endAt = -1;
        long lastBurst = -100;
        /** 4.4.6: when the struggle's next lightning bang cracks (client game tick). */
        long nextBang = Long.MAX_VALUE;
        /** 6.2.6: the Battle of Wills here: the next press's number, the opportunities pressed (and where in the lane), the grades seen. */
        int seq;
        final boolean[] pressed = new boolean[BattleOfWills.OPPORTUNITIES];
        final double[] pressedLane = new double[BattleOfWills.OPPORTUNITIES];
        int bits;
        /** The last grade of one's own that came (code), when (client tick) and where in the lane. */
        int popGrade;
        long popAt = -100;
        double popLane = 0.5;
        /** The contest ended even. */
        boolean draw;
    }

    static final Map<Integer, Entry> ENTRIES = new HashMap<>();
    static double tapLight;

    private ConquerorClashFx() {
    }

    public static boolean any() {
        return !ENTRIES.isEmpty();
    }

    public static void accept(S2CConquerorClash m) {
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        long now = level.m_46467_();
        Entry entry = ENTRIES.get(m.id());
        if (m.phase() == S2CConquerorClash.GONE) {
            ENTRIES.remove(m.id());
            return;
        }
        if (entry == null) {
            entry = new Entry();
            entry.started = now - m.age();
            entry.shownV = m.v();
            ENTRIES.put(m.id(), entry);
            if (m.phase() == S2CConquerorClash.START) {
                collide(level, m, now);
            }
            if (m.phase() != S2CConquerorClash.END) {
                // 4.4.6: the struggle heard at the bubble's heart: the raging wind and the arcs crackling under it, until it explodes
                Entry held = entry;
                int id = m.id();
                Vec3 heart = middle(m);
                java.util.function.BooleanSupplier on = () -> ENTRIES.get(id) == held && held.endAt < 0;
                if (m.phase() == S2CConquerorClash.START) {
                    // 5.1.8: the clash recording plays the moment the wills collide; once it has finished, if they still clash, the
                    // clash's sound as it was (its first collision, then the struggle going round); if the clash ends first, it was the
                    // only one (haki/LightningGate)
                    Vec3 meet = meeting(m, 0.0);
                    ClashStormSound.once(com.hexhaki.piece.haki.ConquerorMix.CLASH_OPEN, meet.f_82479_, meet.f_82480_, meet.f_82481_,
                        com.hexhaki.piece.haki.ConquerorMix.CLASH_OPEN_VOLUME);
                    ClashStormSound.onceWhenFree(com.hexhaki.piece.haki.ConquerorMix.CLASH_IMPACT, com.hexhaki.piece.haki.LightningGate.CONQUEROR,
                        meet.f_82479_, meet.f_82480_, meet.f_82481_, com.hexhaki.piece.haki.ConquerorMix.CLASH_OPEN_VOLUME, on);
                }
                java.util.function.DoubleSupplier swell = () -> held.won != 0 && held.wonAt >= 0 && minecraft.f_91073_ != null
                    ? ClashFinale.swell(minecraft.f_91073_.m_46467_() - held.wonAt) : 0.0;
                ClashStormSound.play(com.hexhaki.piece.haki.ConquerorMix.CLASH_WIND, heart.f_82479_, heart.f_82480_, heart.f_82481_, 2.2F, on,
                    swell);
                // 5.0.3: the clash's own two recordings alone, one into the other: no old crackle under it
                entry.nextBang = now + 12;
            }
        }
        entry.last = m;
        entry.v = m.v();
        grades(entry, m, now);
        if (m.phase() == S2CConquerorClash.DRAW && !entry.draw) {
            // 6.2.6: an even contest: both colours tear out of the meeting point, the bubble swells in both and bursts at END
            entry.draw = true;
            entry.wonAt = now;
            Vec3 meet = meeting(m, 0.0);
            HakiBolts.clash(level, meet.f_82479_, meet.f_82480_, meet.f_82481_, 1.3, 3.0F, m.colorA() & 0xFFFFFF, m.colorB() & 0xFFFFFF,
                m.id() * 37L + now);
        }
        if (m.phase() == S2CConquerorClash.WON && entry.won == 0) {
            entry.won = m.v() >= 0 ? 1 : -1;
            entry.wonAt = now;
            Vec3 meet = meeting(m, m.v());
            HakiBolts.clash(level, meet.f_82479_, meet.f_82480_, meet.f_82481_, 1.3, 3.0F, m.colorA() & 0xFFFFFF, m.colorB() & 0xFFFFFF,
                m.id() * 31L + now);
        }
        if (m.phase() == S2CConquerorClash.END && entry.endAt < 0 && entry.draw) {
            entry.endAt = now;
            Vec3 heart = middle(m);
            HakiBolts.clash(level, heart.f_82479_, heart.f_82480_, heart.f_82481_, 2.0, 3.0F, m.colorA() & 0xFFFFFF, m.colorB() & 0xFFFFFF,
                m.id() * 29L + now);
        }
        if (m.phase() == S2CConquerorClash.END && entry.endAt < 0) {
            entry.endAt = now;
            if (entry.won == 0) {
                entry.won = m.v() >= 0 ? 1 : -1;
            }
            Entity loser = level.m_6815_(entry.won > 0 ? m.b() : m.a());
            Vec3 at = loser != null ? loser.m_20182_().m_82520_(0.0, 1.2, 0.0) : meeting(m, entry.won);
            int winnerColor = (entry.won > 0 ? m.colorA() : m.colorB()) & 0xFFFFFF;
            HakiBolts.clash(level, at.f_82479_, at.f_82480_, at.f_82481_, 1.2, 3.0F, winnerColor, winnerColor, m.id() * 17L + now);
            // 4.4.6: the bubble explodes: the winner's lightning thrown out of its heart (the rest out of its skin over the next ticks)
            Vec3 heart = middle(m);
            HakiBolts.clash(level, heart.f_82479_, heart.f_82480_, heart.f_82481_, 2.0, 3.0F, winnerColor, winnerColor, m.id() * 29L + now);
        }
    }

    /** The collision: the impact frame on the two, both colours tearing out of the meeting point, the shock. */
    static void collide(ClientLevel level, S2CConquerorClash m, long now) {
        Vec3 meet = meeting(m, 0.0);
        float dx = (float) (m.bx() - m.ax());
        float dz = (float) (m.bz() - m.az());
        float l = (float) Math.max(1.0E-6, Math.hypot(dx, dz));
        try {
            com.hexhaki.piece.client.fx.ClashFx.accept(new S2CClash(0x4343_0000 | (m.id() & 0xFFFF), meet.f_82479_, meet.f_82480_, meet.f_82481_,
                dx / l, dz / l, 3.0F, m.colorA() | 0xFF000000, m.colorB() | 0xFF000000, m.a(), m.b(), S2CClash.CLASH | S2CClash.OVERWHELMED));
        } catch (RuntimeException failure) {
            // the frame never stops the clash
        }
        HakiBolts.clash(level, meet.f_82479_, meet.f_82480_, meet.f_82481_, 1.3, 3.0F, m.colorA() & 0xFFFFFF, m.colorB() & 0xFFFFFF,
            m.id() * 7L + now);
    }

    /** The bubble's heart (world): between the two, a block up. */
    static Vec3 middle(S2CConquerorClash m) {
        // 4.7.1: always the midpoint of the line between their eyes, however they stand
        return new Vec3((m.ax() + m.bx()) / 2.0, (eyeY(m, true) + eyeY(m, false)) / 2.0, (m.az() + m.bz()) / 2.0);
    }

    /** 4.7.1: a party's eyes' height (world y): where they stood plus their eye height (a player's 1.62 if not seen). */
    static double eyeY(S2CConquerorClash m, boolean a) {
        double feet = a ? m.ay() : m.by();
        Minecraft minecraft = Minecraft.m_91087_();
        Entity who = minecraft.f_91073_ == null ? null : minecraft.f_91073_.m_6815_(a ? m.a() : m.b());
        double eye = 1.62;
        if (who != null) {
            double h = who.m_146892_().f_82480_ - who.m_20186_();
            if (h > 0.2 && h < 4.0) {
                eye = h;
            }
        }
        return feet + eye;
    }

    /** The winner's colour (rgb), once there is one. */
    static int winnerColor(Entry e) {
        return (e.won >= 0 ? e.last.colorA() : e.last.colorB()) & 0xFFFFFF;
    }

    /** Where the two Haki meet with the bar at {@code v} (world). */
    static Vec3 meeting(S2CConquerorClash m, double v) {
        // 4.7.1: on the line between their eyes, always its middle (ConquerorClashRules.meeting)
        double t = ConquerorClashRules.meeting(v);
        double ya = eyeY(m, true);
        double yb = eyeY(m, false);
        return new Vec3(m.ax() + (m.bx() - m.ax()) * t, ya + (yb - ya) * t, m.az() + (m.bz() - m.az()) * t);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ENTRIES.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            ENTRIES.clear();
            return;
        }
        long now = level.m_46467_();
        tapLight = Math.max(0.0, tapLight - 0.18);
        Iterator<Entry> it = ENTRIES.values().iterator();
        while (it.hasNext()) {
            Entry e = it.next();
            S2CConquerorClash m = e.last;
            e.shownV += (e.v - e.shownV) * 0.35;
            if (e.endAt >= 0 && now - e.endAt > 30 || now - e.started > ConquerorClashRules.INTRO + ConquerorClashRules.GAME_MOST + 200) {
                it.remove();
                continue;
            }
            // both colours' lightning tearing out of the meeting point again and again while it holds (4.4.6: the winner's alone once
            // the bar is at a side, faster as the bubble swells)
            int gap = e.won == 0 ? 9 : 6;
            if (e.endAt < 0 && now - e.lastBurst >= gap && now - e.started >= 6) {
                e.lastBurst = now;
                Vec3 meet = meeting(m, e.shownV);
                int ca = e.won == 0 ? m.colorA() & 0xFFFFFF : winnerColor(e);
                int cb = e.won == 0 ? m.colorB() & 0xFFFFFF : winnerColor(e);
                HakiBolts.clash(level, meet.f_82479_, meet.f_82480_, meet.f_82481_, 1.3, 2.0F, ca, cb, m.id() * 131L + now);
            }
            // 5.0.3: no lightning bangs through the struggle (the clash's own recordings alone); 4.7.1: no bursts out of the bubble's
            // skin after its heart's: the centre's explosion and the one on the loser only
        }
    }

    // ------------------------------------------------------------------------------------------------------------------- after 4.8.2

    /**
     * While a clash holds, its two bodies cannot turn: both (players and NPCs) are drawn turned to the bubble's heart, their heads with them,
     * level, whatever they look at; only this frame's drawing (put back as soon as the body is drawn: the look itself is untouched).
     */
    private static final java.util.Map<LivingEntity, float[]> TURNED = new java.util.IdentityHashMap<>();

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void faceHeart(net.minecraftforge.client.event.RenderLivingEvent.Pre<?, ?> event) {
        if (ENTRIES.isEmpty() || event.isCanceled()) {
            return;
        }
        LivingEntity body = event.getEntity();
        int id = body.m_19879_();
        for (Entry e : ENTRIES.values()) {
            S2CConquerorClash m = e.last;
            if (m == null || e.endAt >= 0 || m.a() != id && m.b() != id) {
                continue;
            }
            Vec3 heart = middle(m);
            float yaw = (float) Math.toDegrees(Math.atan2(-(heart.f_82479_ - body.m_20185_()), heart.f_82481_ - body.m_20189_()));
            TURNED.put(body, new float[] {body.f_20883_, body.f_20884_, body.f_20885_, body.f_20886_, body.m_146909_(), body.f_19860_});
            body.f_20883_ = yaw;
            body.f_20884_ = yaw;
            body.f_20885_ = yaw;
            body.f_20886_ = yaw;
            body.m_146926_(0.0F);
            body.f_19860_ = 0.0F;
            return;
        }
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void faceBack(net.minecraftforge.client.event.RenderLivingEvent.Post<?, ?> event) {
        if (TURNED.isEmpty()) {
            return;
        }
        LivingEntity body = event.getEntity();
        float[] was = TURNED.remove(body);
        if (was != null) {
            body.f_20883_ = was[0];
            body.f_20884_ = was[1];
            body.f_20885_ = was[2];
            body.f_20886_ = was[3];
            body.m_146926_(was[4]);
            body.f_19860_ = was[5];
        }
    }

    /**
     * The clash of wills is felt: the view itself turned a little, lightly for the two in it, a little more for anyone near; never the HUD
     * or the clash's bar (ViewportEvent's roll and pitch: the world drawn shaken): for the two {@link #SHAKE_PARTY} degrees, for anyone near
     * {@link #SHAKE_NEAR} fading out by {@link #SHAKE_REACH} blocks; harder as the bubble swells and in the moment it explodes; all of it
     * times the player's own camera setting (client/fx/ClashCamera).
     */
    @SubscribeEvent
    public static void shake(net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles event) {
        if (ENTRIES.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ == null || minecraft.f_91073_ == null) {
            return;
        }
        int self = minecraft.f_91074_.m_19879_();
        Vec3 me = minecraft.f_91074_.m_20182_();
        double t = minecraft.f_91073_.m_46467_() + event.getPartialTick();
        double amp = 0.0;
        for (Entry e : ENTRIES.values()) {
            S2CConquerorClash m = e.last;
            if (m == null) {
                continue;
            }
            double after = e.endAt >= 0 ? t - e.endAt : -1.0;
            if (after > 14.0) {
                continue;
            }
            double a;
            if (m.a() == self || m.b() == self) {
                a = SHAKE_PARTY;
            } else {
                double d = me.m_82554_(middle(m));
                if (d > SHAKE_REACH) {
                    continue;
                }
                a = SHAKE_NEAR * (1.0 - 0.75 * d / SHAKE_REACH);
            }
            double swell = e.won != 0 && e.wonAt >= 0 ? ClashFinale.swell(t - e.wonAt) : 0.0;
            a *= 1.0 + 0.6 * swell;
            if (after >= 0.0) {
                a *= 2.2 * (1.0 - after / 14.0); // the explosion's jolt, dying away
            }
            amp = Math.max(amp, a);
        }
        amp *= com.hexhaki.piece.client.fx.ClashCamera.intensity(); // 6.2.6: the player's own camera setting
        if (amp > 0.0) {
            double roll = amp * (Math.sin(t * 2.9) + 0.5 * Math.sin(t * 6.7 + 1.1));
            double pitch = amp * 0.55 * (Math.sin(t * 3.7 + 0.4) + 0.4 * Math.sin(t * 8.3));
            event.setRoll(event.getRoll() + (float) roll);
            event.setPitch(Math.max(-90.0F, Math.min(90.0F, event.getPitch() + (float) pitch)));
        }
    }

    /** The shake's size (degrees) for the two in the clash and for those near it, and how far it reaches (blocks). */
    static final double SHAKE_PARTY = 0.9;
    static final double SHAKE_NEAR = 1.1;
    static final double SHAKE_REACH = 48.0;

    /** The clash this client's player is in, or null. */
    static Entry mine() {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ == null) {
            return null;
        }
        int self = minecraft.f_91074_.m_19879_();
        for (Entry e : ENTRIES.values()) {
            if (e.endAt < 0 && (e.last.a() == self || e.last.b() == self)) {
                return e;
            }
        }
        return null;
    }

    /** 4.6.9: whether this client's player is in a clash now (client/BodyLock locks them: no moving, no other ability, M1 a tap). */
    public static boolean inClash() {
        return !ENTRIES.isEmpty() && mine() != null;
    }

    /**
     * 6.2.6 (THE WILL OF BATTLE): one's own grades as the server's messages bring them: a grade newly come rises over the lane
     * ({@code ui/ClashBarView}) where it was pressed.
     */
    static void grades(Entry e, S2CConquerorClash m, long now) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ == null || m.results() == e.bits) {
            e.bits = m.results();
            return;
        }
        int self = minecraft.f_91074_.m_19879_();
        int side = m.a() == self ? 0 : m.b() == self ? 1 : -1;
        if (side >= 0) {
            for (int k = 0; k < BattleOfWills.OPPORTUNITIES; k++) {
                BattleOfWills.Grade before = BattleOfWills.unpack(e.bits, side, k);
                BattleOfWills.Grade after = BattleOfWills.unpack(m.results(), side, k);
                if (before == BattleOfWills.Grade.NONE && after != BattleOfWills.Grade.NONE) {
                    e.popGrade = after.ordinal();
                    e.popAt = now;
                    e.popLane = e.pressed[k] ? e.pressedLane[k] : BattleOfWills.target(m.seed(), k);
                }
            }
        }
        e.bits = m.results();
    }

    /** The contest time (ticks from its start) of a clash this client began seeing at {@code e.started}, at {@code now}. */
    static double contestTime(Entry e, double now) {
        return now - e.started - ConquerorClashRules.INTRO;
    }

    /**
     * M1 in a clash is a press of the Battle of Wills, never an attack. 4.6.9: client/BodyLock takes every M1 click first (at the tick's
     * start, before Minecraft or the original's fruit M1 sees it) and sends each here. 6.2.6: one press an opportunity is sent (the
     * server takes only the first anyway); it carries nothing but its number: the server times it.
     */
    public static void tap() {
        Entry e = ENTRIES.isEmpty() ? null : mine();
        if (e == null || e.won != 0 || e.draw) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null) {
            return;
        }
        double t = contestTime(e, minecraft.f_91073_.m_46467_() + minecraft.m_91296_());
        int k = BattleOfWills.opportunity(t);
        if (k < 0 || e.pressed[k]) {
            return;
        }
        e.pressed[k] = true;
        e.pressedLane[k] = BattleOfWills.indicator(t);
        PieceNetwork.toServer(new C2SConquerorTap(++e.seq));
        tapLight = 1.0;
    }

    /**
     * Drawn with the Haki lightning (HakiBolts.draw), eye-centred: the impact, the two streams, the bubble. 4.4.6: once the bar is at a
     * side, the loser's stream dies, the impact burns in the winner's colour and the bubble swells in it; then its explosion.
     */
    static void draw(Vec3 cam, ClientLevel level, float partial, double shine, BoltMesh.Sink sink) {
        long now = level.m_46467_();
        for (Entry e : ENTRIES.values()) {
            S2CConquerorClash m = e.last;
            double age = now - e.started + partial;
            double eyeA = eyeY(m, true);
            double eyeB = eyeY(m, false);
            double[] middle = {(m.ax() + m.bx()) / 2.0 - cam.f_82479_, (eyeA + eyeB) / 2.0 - cam.f_82480_,
                (m.az() + m.bz()) / 2.0 - cam.f_82481_};
            if (e.endAt >= 0) {
                if (e.draw) {
                    // 6.2.6: a draw bursts in both colours, neither replacing the other
                    ClashArt.explosion(middle, m.radius() * 0.8, now - e.endAt + partial, m.colorA() & 0xFFFFFF, shine, sink);
                    ClashArt.explosion(middle, m.radius() * 0.8, now - e.endAt + partial + 1.5, m.colorB() & 0xFFFFFF, shine, sink);
                    continue;
                }
                ClashArt.explosion(middle, m.radius(), now - e.endAt + partial, winnerColor(e), shine, sink);
                continue;
            }
            double since = (e.won != 0 || e.draw) && e.wonAt >= 0 ? now - e.wonAt + partial : -1.0;
            double swell = since >= 0 ? ClashFinale.swell(since) : 0.0;
            double gone = since >= 0 ? Math.min(1.0, since / 10.0) : 0.0;
            int colorA = m.colorA();
            int colorB = m.colorB();
            if (e.won != 0) {
                int w = winnerColor(e) | 0xFF000000;
                colorA = BoltMesh.mix(colorA | 0xFF000000, w, gone);
                colorB = BoltMesh.mix(colorB | 0xFF000000, w, gone);
            }
            Vec3 meet = meeting(m, e.shownV);
            double mx = meet.f_82479_ - cam.f_82479_;
            double my = meet.f_82480_ - cam.f_82480_;
            double mz = meet.f_82481_ - cam.f_82481_;
            double ax = m.ax() - meet.f_82479_;
            double ay = eyeA - meet.f_82480_;
            double az = m.az() - meet.f_82481_;
            double al = Math.max(1.0E-6, Math.sqrt(ax * ax + ay * ay + az * az));
            ClashArt.impact(mx, my, mz, ax / al, ay / al, az / al, age, colorA, colorB, shine, sink);
            double[] to = {mx, my, mz};
            double shineA = e.won < 0 ? shine * (1.0 - gone) : shine;
            double shineB = e.won > 0 ? shine * (1.0 - gone) : shine;
            if (shineA > 0.01) {
                ClashArt.stream(new double[] {m.ax() - cam.f_82479_, eyeA - cam.f_82480_, m.az() - cam.f_82481_}, to, age, m.colorA(),
                    shineA, sink);
            }
            if (shineB > 0.01) {
                ClashArt.stream(new double[] {m.bx() - cam.f_82479_, eyeB - cam.f_82480_, m.bz() - cam.f_82481_}, to, age, m.colorB(),
                    shineB, sink);
            }
            ClashArt.bubble(middle, m.radius() * (1.0 + ClashFinale.SWELL * swell), age, shine, sink);
            if (e.won != 0) {
                ClashArt.swollen(middle, m.radius(), age, swell, winnerColor(e), shine, sink);
            }
            // the pressure wave of the collision, standing square to the line between them, its foot racing out over the ground
            // its foot on the ground under the meeting point (their feet's height)
            double feet = meet.f_82480_ - (m.ay() + m.by()) / 2.0;
            ClashArt.wave(mx, my, mz, ax / al, ay / al, az / al, Math.max(0.5, feet), m.radius() * 1.6, age, m.colorA(), m.colorB(), shine, sink);
        }
    }

    /** The bar, for the two who clash; 4.4.6: the winner's cut-in, for everyone who sees it. */
    static void hud(net.minecraft.client.gui.GuiGraphics graphics, int width, int height, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null || minecraft.f_91074_ == null || ENTRIES.isEmpty()) {
            return;
        }
        long now = minecraft.f_91073_.m_46467_();
        int self = minecraft.f_91074_.m_19879_();
        com.hexhaki.piece.client.ui.GuiCanvas canvas = new com.hexhaki.piece.client.ui.GuiCanvas(graphics, minecraft.f_91062_, null);
        for (Entry x : ENTRIES.values()) {
            S2CConquerorClash m = x.last;
            if (x.won == 0 || x.wonAt < 0) {
                continue;
            }
            double since = now - x.wonAt + partial;
            if (ClashFinale.slide(since) <= 0.0) {
                continue;
            }
            boolean aWon = x.won > 0;
            Entity winner = minecraft.f_91073_.m_6815_(aWon ? m.a() : m.b());
            ClashCutInView.State c = new ClashCutInView.State();
            int align = aWon ? m.alignA() : m.alignB();
            c.look = ClashFinale.look(align);
            c.color = winnerColor(x) | 0xFF000000;
            c.name = name(winner);
            c.line = ClashFinale.line(com.hexhaki.piece.haki.ConquerorWill.byCode(aWon ? m.willA() : m.willB()), align, m.id());
            c.since = since;
            c.side = self == (aWon ? m.b() : m.a()) ? -1 : 1;
            net.minecraft.world.entity.LivingEntity who = winner instanceof net.minecraft.world.entity.LivingEntity l ? l : null;
            ClashCutInView.draw(canvas, width, height, c, (px, feet, scale, x0, y0, x1, y1, look, color) -> ClashPortrait.draw(graphics, who, px,
                feet, scale, x0, y0, x1, y1, look, color));
        }
        Entry e = mine();
        Entry ended = null;
        if (e == null) {
            for (Entry x : ENTRIES.values()) {
                if (x.endAt >= 0 && (x.last.a() == self || x.last.b() == self)) {
                    ended = x;
                }
            }
        }
        Entry show = e != null ? e : ended;
        if (show == null) {
            return;
        }
        S2CConquerorClash m = show.last;
        boolean meA = m.a() == self;
        double age = now - show.started + partial;
        ClashBarView.State s = new ClashBarView.State();
        s.mine = meA ? show.shownV : -show.shownV;
        s.myColor = (meA ? m.colorA() : m.colorB()) | 0xFF000000;
        s.foeColor = (meA ? m.colorB() : m.colorA()) | 0xFF000000;
        s.myName = minecraft.f_91074_.m_36316_().getName();
        Entity foe = minecraft.f_91073_.m_6815_(meA ? m.b() : m.a());
        s.foeName = name(foe);
        s.shown = Math.min(1.0, Math.max(0.0, (age - 10.0) / (ConquerorClashRules.INTRO - 10.0)));
        s.age = age;
        s.tap = tapLight;
        s.left = (int) Math.max(0, Math.ceil((ConquerorClashRules.INTRO + ConquerorClashRules.GAME_MOST - age) / 20.0));
        s.won = show.won == 0 ? 0 : (show.won > 0) == meA ? 1 : -1;
        s.since = show.won != 0 && show.wonAt >= 0 ? now - show.wonAt + partial : -1.0;
        s.draw = show.draw;
        // 6.2.6: the Battle of Wills' lane, from the contest's own schedule (haki/BattleOfWills) and the server's grades
        double t = contestTime(show, now + partial);
        int k = BattleOfWills.opportunity(t);
        if (t >= 0.0 && show.won == 0 && !show.draw) {
            int k0 = k < 0 ? BattleOfWills.OPPORTUNITIES - 1 : k;
            int mastery = meA ? m.masteryA() : m.masteryB();
            s.lane = true;
            s.indicator = k < 0 ? 1.0 : BattleOfWills.indicator(t);
            s.opportunity = k0;
            s.target = BattleOfWills.target(m.seed(), k0);
            s.perfect = BattleOfWills.perfect(mastery) / BattleOfWills.SWEEP;
            s.good = BattleOfWills.good(mastery) / BattleOfWills.SWEEP;
            for (int i = 0; i < BattleOfWills.OPPORTUNITIES; i++) {
                s.myGrades[i] = BattleOfWills.unpack(show.bits, meA ? 0 : 1, i).ordinal();
                s.foeGrades[i] = BattleOfWills.unpack(show.bits, meA ? 1 : 0, i).ordinal();
            }
            s.pressedAt = show.pressed[k0] ? show.pressedLane[k0] : -1.0;
            s.pressedGrade = s.myGrades[k0];
            s.popGrade = show.popGrade;
            s.popSince = now - show.popAt + partial;
            s.popAt = show.popLane;
        }
        ClashBarView.draw(canvas, width, height, s);
    }

    /** A party's name on the bar and the cut-in: a player's own; 4.6.5: Shanks's. */
    static String name(Entity party) {
        if (party instanceof net.minecraft.world.entity.player.Player p) {
            return p.m_36316_().getName();
        }
        return party instanceof com.hexhaki.piece.npc.Shanks ? "Shanks" : "?";
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ENTRIES.clear();
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerConquerorClashOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_conqueror_clash", (gui, graphics, partialTick, width, height) -> hud(graphics, width, height, partialTick));
        }
    }
}
