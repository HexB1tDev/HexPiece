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
package com.hexhaki.piece.client.yami;

import com.hexhaki.piece.client.FirstPersonLight;
import com.hexhaki.piece.client.haki.GustFx;
import com.hexhaki.piece.client.haki.HakiBolts;
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.haki.HakiColour;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.style.OwnArms;
import com.hexhaki.piece.style.StyleRig;
import com.hexhaki.piece.style.WalkLegs;
import com.hexhaki.piece.yami.DarkMoves;
import com.hexhaki.piece.yami.Ink;
import com.hexhaki.piece.yami.TremorArms;
import com.hexhaki.piece.yami.TremorArt;
import com.hexhaki.piece.yami.TremorBend;
import com.hexhaki.piece.yami.TremorClock;
import com.hexhaki.piece.yami.TremorHaki;
import com.hexhaki.piece.yami.TremorHorizon;
import com.hexhaki.piece.yami.TremorSea;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * The stolen tremor as every client sees it (server/TremorMoves sends S2CUoFx kinds {@link TremorClock#FX} to {@link TremorClock#LAST}): the
 * quake on the left fist, the air it breaks, the ground that breaks under it ({@link TremorGround}) and the end of everything ({@link TremorArt} has the
 * looks). Drawn with
 * the darkness, its glass after the ink, the Conqueror's lightning between them; {@link YamiFx} asks for both. Nothing of a blow of it is dark:
 * the only ink here is the arm that hauls somebody in and the hand of the idle. The three scenes are {@link TremorFilm}'s, which hands their looks
 * to this too.
 */
final class TremorFx {
    private static final double FAR = 220.0;
    private static final int MOST = 64;
    /** One break of the air, at a place of its own. */
    private static final class Spot {
        final int kind;
        final int seed;
        final Vec3 at;
        final Vec3 way;
        final double speed;
        final double wide;
        final double size;
        final int ticks;
        final long born = YamiFx.clock();
        final double floor;
        /** The colour of the lightning in it: its user's will's. */
        final int rim;
        /** What becomes of the ground under it, and how light the sea is that it lands on (-1: on none). */
        TremorGround ground;
        double water = -1.0;
        /** The land under each plate of the air ripped down (NaN: none). */
        double[] floors;

        Spot(S2CUoFx m, Vec3 at, Vec3 way, double floor) {
            this.kind = m.kind();
            this.seed = m.id();
            this.at = at;
            double l = way.m_82553_();
            this.way = m.kind() == TremorClock.END || l < 1.0E-6 ? way : way.m_82490_(1.0 / l);
            this.speed = Math.max(0.1, m.bx());
            this.wide = m.by();
            this.size = m.size();
            this.ticks = m.ticks();
            this.floor = floor;
            this.rim = rim(m.user());
        }

        double life() {
            return switch (this.kind) {
                case TremorClock.SHATTER -> TremorArt.SHATTER_LIFE + this.ticks;
                case TremorClock.SHOCK -> TremorArt.shockLife(this.size, this.speed) + this.ticks;
                case TremorClock.STAR -> TremorArt.RENT;
                case TremorClock.TEAR -> TremorHorizon.LIFE;
                case TremorClock.REND -> this.ground.life;
                case TremorClock.END -> Math.max(TremorArt.ENDS, this.ground.life);
                default -> 30.0;
            };
        }
    }

    /** What one eater has in their hands now (from when; -1: nothing). */
    private static final class Hands {
        long charge = -1;
        int full = TremorClock.FULL;
        long haul = -1;
        int body;
        int most = 1;
        long wind = -1;
        int winds = 1;
        /** The air the hand has hold of: since when, until when there is more of it, and its seed. */
        long seize = -1;
        int seizes = 1;
        int sky;

        boolean empty() {
            return this.charge < 0 && this.haul < 0 && this.wind < 0 && this.seize < 0;
        }
    }

    /** The Conqueror's lightning of everything here, gathered anew every frame. */
    static final TremorHaki HAKI = new TremorHaki();
    private static final GustFx.Writer DUST = new GustFx.Writer();
    private static final List<Spot> SPOTS = new ArrayList<>();
    private static final Map<Integer, Hands> HANDS = new HashMap<>();

    private TremorFx() {
    }

    static boolean idle() {
        return SPOTS.isEmpty() && HANDS.isEmpty() && TremorFilm.idle() && !TremorIdle.any();
    }

    static void clear() {
        SPOTS.clear();
        HANDS.clear();
        TremorFilm.clear();
        TremorIdle.clear();
        TremorPass.SINK.forget();
        HAKI.clear();
    }

    /** The colour of {@code user}'s Conqueror's Haki; the red of a will not found yet for somebody who is not here. */
    static int rim(int user) {
        Entity entity = YamiFx.entity(user);
        return entity == null ? HakiColour.CONQUEROR & 0xFFFFFF : HakiBolts.colorOf(entity);
    }

    /** The lightning gathered for this frame, before the glass that is drawn over it: in the world, or ({@code pose} null) in one's own hands. */
    static void haki(PoseStack pose, Matrix4f matrix, MultiBufferSource.BufferSource buffers, float partial) {
        ClientLevel level = YamiFx.level();
        if (level != null && !HAKI.bolts.isEmpty()) {
            if (pose != null) {
                HakiBolts.drawInView(pose, HAKI.bolts, HAKI.ages(), level, partial);
            } else {
                HakiBolts.drawInHand(matrix, buffers, HAKI.bolts, HAKI.ages(), level, partial);
            }
        }
        HAKI.clear();
    }

    // ------------------------------------------------------------------------------------------------------ what the server says

    static void accept(S2CUoFx m) {
        ClientLevel level = YamiFx.level();
        if (level == null) {
            return;
        }
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        long now = YamiFx.clock();
        switch (m.kind()) {
            case TremorClock.SHATTER -> add(m, at, a, YamiFx.floor(at, m.size() + 3.0));
            case TremorClock.STAR -> add(m, at, a, YamiFx.floor(at, m.size() + 3.0));
            case TremorClock.SHOCK -> add(m, at, a, at.f_82480_);
            case TremorClock.REND -> add(m, at, a, at.f_82480_).ground =
                new TremorGround(level, at, new TremorBend.Blow(m.ax(), m.az(), m.size(), m.bx(), m.by(), m.bz(), m.id()));
            case TremorClock.END -> {
                Spot end = add(m, at, a, at.f_82480_);
                end.water = TremorGround.water(level, at);
                end.ground = new TremorGround(level, at, TremorClock.ended(m.bx(), m.id()));
            }
            case TremorClock.CHARGE -> {
                Hands h = hands(m.user());
                h.charge = now;
                h.full = Math.max(1, m.ticks());
            }
            case TremorClock.CHARGE_OFF -> hands(m.user()).charge = -1;
            case TremorClock.HAUL -> {
                Hands h = hands(m.user());
                h.haul = now;
                h.body = m.id();
                h.most = Math.max(1, m.ticks());
            }
            case TremorClock.HAUL_OFF -> hands(m.user()).haul = -1;
            case TremorClock.WIND -> {
                Hands h = hands(m.user());
                h.wind = now;
                h.winds = Math.max(1, m.ticks());
            }
            case TremorClock.WIND_OFF -> hands(m.user()).wind = -1;
            case TremorClock.SEIZE -> {
                Hands h = hands(m.user());
                h.seize = now;
                h.seizes = Math.max(1, m.ticks());
                h.sky = m.id();
            }
            case TremorClock.SEIZE_OFF -> hands(m.user()).seize = -1;
            case TremorClock.TEAR -> {
                hands(m.user()).seize = -1;
                Spot torn = add(m, at, a, at.f_82480_);
                torn.floors = floors(torn);
            }
            default -> TremorFilm.accept(m, at, a);
        }
    }

    /** How far over and under the feet the land is looked for that the plates of the air come down on. */
    private static final double OVER = 8.0;
    private static final double UNDER = 20.0;

    private static double[] floors(Spot s) {
        double[] out = new double[TremorHorizon.plates()];
        for (int i = 0; i < out.length; i++) {
            double[] on = TremorHorizon.plate(i, s.way.f_82479_, s.way.f_82481_, s.size, s.speed);
            double y = YamiFx.floor(s.at.m_82520_(on[0], OVER, on[1]), OVER + UNDER);
            out[i] = y <= s.at.f_82480_ - UNDER + 0.01 ? Double.NaN : y;
        }
        return out;
    }

    private static Hands hands(int user) {
        return HANDS.computeIfAbsent(user, k -> new Hands());
    }

    private static Spot add(S2CUoFx m, Vec3 at, Vec3 way, double floor) {
        if (SPOTS.size() >= MOST) {
            SPOTS.remove(0);
        }
        Spot spot = new Spot(m, at, way, floor);
        SPOTS.add(spot);
        return spot;
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    static void tick() {
        long now = YamiFx.clock();
        SPOTS.removeIf(s -> now - s.born > s.life() + 1.0);
        for (Hands h : HANDS.values()) {
            h.charge = h.charge >= 0 && now - h.charge > h.full + 12 ? -1 : h.charge;
            h.haul = h.haul >= 0 && now - h.haul > TremorClock.BREAK_MOST + 40 ? -1 : h.haul;
            h.wind = h.wind >= 0 && now - h.wind > TremorClock.WIND_MOST + 20 ? -1 : h.wind;
            h.seize = h.seize >= 0 && now - h.seize > TremorClock.SEIZE_MOST + 20 ? -1 : h.seize;
        }
        HANDS.values().removeIf(Hands::empty);
        TremorFilm.tick();
        TremorIdle.tick();
    }

    /**
     * World's End has the local player's own body ({@link TremorFilm#flies}). Their own game moves them, as it moves every player; before it does,
     * this has the way. Whoever gathers a blow in the air hangs there with it ({@link TremorClock#sinks}).
     */
    static void carry(LocalPlayer self) {
        if (!self.m_6084_()) {
            return;
        }
        com.hexhaki.piece.fleet.Decks.state(self).passes = TremorFilm.passes(self);
        Vec3 to = TremorFilm.flies(self);
        if (to == null) {
            hangs(self, HANDS.isEmpty() ? null : HANDS.get(self.m_19879_()));
            return;
        }
        self.m_20256_(to.m_82546_(self.m_20182_()));
        self.f_19789_ = 0.0F;
    }

    /** The blows in the air: for their first moment the air still holds whoever struck them. */
    private static final Set<String> BLOWS = Set.of("yami_quake_sky_blow", "yami_quake_sky_down", "yami_quake_sky_rend", "yami_quake_sky_tear");

    private static void hangs(LocalPlayer self, Hands h) {
        String clip = YamiFx.EATERS.isEmpty() ? null : FirstPersonLight.playing(self);
        if (clip == null || !clip.startsWith("yami_quake_sky_") || self.m_20096_() || self.m_20069_() || self.m_150110_().f_35935_) {
            return;
        }
        Vec3 scene = TremorFilm.holdsAt();
        if (scene != null) { // (the full charge: they are where it began until the air has broken)
            self.m_20256_(scene.m_82546_(self.m_20182_()));
        } else {
            boolean gathers = h != null && (h.charge >= 0 || h.wind >= 0 || h.seize >= 0) || TremorFilm.holds();
            if (!gathers && (!BLOWS.contains(clip) || FirstPersonLight.into(self, 0.0F) >= TremorClock.HANGS)) {
                return;
            }
            Vec3 v = self.m_20184_();
            self.m_20334_(v.f_82479_ * 0.95, TremorClock.sinks(v.f_82480_), v.f_82481_ * 0.95);
        }
        self.f_19789_ = 0.0F;
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    static void draw(ClientLevel level, Ink ink, Matrix4f matrix, Vec3 cam, float partial, double time) {
        TremorPass glass = TremorPass.SINK;
        HAKI.clear();
        for (Spot s : SPOTS) {
            if (s.at.m_82557_(cam) < FAR * FAR) {
                HAKI.whose(s.rim);
                spot(glass, s, cam, YamiFx.clock() - s.born + partial, time);
            }
        }
        for (Map.Entry<Integer, Hands> e : HANDS.entrySet()) {
            if (level.m_6815_(e.getKey()) instanceof Player player && player.m_20182_().m_82557_(cam) < FAR * FAR) {
                HAKI.whose(rim(e.getKey()));
                hands(level, ink, glass, player, e.getValue(), cam, partial, time);
            }
        }
        TremorFilm.draw(level, ink, glass, cam, partial, time);
        TremorIdle.draw(level, ink, glass, cam, partial, time);
        TremorEyes.draw(glass, matrix, time);
    }

    /** The ground under the blows, before anything of them is drawn over it: what is thrown up, out of the world's own blocks, and its dust. */
    static void ground(PoseStack pose, MultiBufferSource.BufferSource buffers, BlockRenderDispatcher blocks, Vec3 cam, float partial) {
        int budget = TremorBend.DRAWN;
        boolean any = false;
        for (int i = SPOTS.size() - 1; i >= 0 && budget > 0; i--) { // (the newest first)
            Spot s = SPOTS.get(i);
            if (s.ground != null && s.at.m_82557_(cam) < FAR * FAR) {
                any = true;
                budget -= s.ground.blocks(pose, buffers, blocks, cam, YamiFx.clock() - s.born + partial, budget);
            }
        }
        if (!any) {
            return;
        }
        buffers.m_109911_();
        RenderType type = RenderType.m_269166_();
        DUST.matrix = pose.m_85850_().m_252922_();
        DUST.buffer = buffers.m_6299_(type);
        try {
            for (Spot s : SPOTS) {
                if (s.ground != null && s.at.m_82557_(cam) < FAR * FAR) {
                    s.ground.dust(DUST, cam, YamiFx.clock() - s.born + partial);
                }
            }
        } finally {
            DUST.buffer = null;
            buffers.m_109912_(type);
        }
    }

    private static void spot(TremorPass glass, Spot s, Vec3 cam, double age, double time) {
        double x = s.at.f_82479_ - cam.f_82479_;
        double y = s.at.f_82480_ - cam.f_82480_;
        double z = s.at.f_82481_ - cam.f_82481_;
        double floor = s.floor - cam.f_82480_;
        switch (s.kind) {
            case TremorClock.SHATTER -> TremorArt.shatter(HAKI, glass, x, y, z, s.way.f_82479_, s.way.f_82480_, s.way.f_82481_, s.size, s.ticks, age, floor, time, s.seed);
            case TremorClock.SHOCK -> {
                if (age >= s.ticks) {
                    TremorArt.shock(glass, x + s.way.f_82479_ * 0.4, y + s.way.f_82480_ * 0.4, z + s.way.f_82481_ * 0.4, s.way.f_82479_, s.way.f_82480_, s.way.f_82481_, s.size, s.speed,
                        s.wide, age - s.ticks, s.seed);
                }
            }
            case TremorClock.STAR -> TremorArt.rend(HAKI, glass, x, y, z, s.way.f_82479_, s.way.f_82480_, s.way.f_82481_, s.size, age, floor, time, s.seed);
            case TremorClock.REND -> s.ground.sea(glass, x, y, z, age);
            case TremorClock.TEAR -> {
                double[] floors = s.floors.clone();
                for (int i = 0; i < floors.length; i++) {
                    floors[i] -= cam.f_82480_;
                }
                TremorHorizon.torn(HAKI, glass, new double[] {x, y, z}, s.way.f_82479_, s.way.f_82481_, s.size, s.speed, s.wide, floors, age, time, s.seed);
            }
            case TremorClock.END -> {
                TremorArt.end(HAKI, glass, x + s.way.f_82479_, y + s.way.f_82480_, z + s.way.f_82481_, x, y, z, s.size, age, time, s.seed);
                s.ground.sea(glass, x, y, z, age);
                if (s.water >= 0.0) {
                    TremorSea.parted(glass, x, y, z, s.size, age, s.water, s.seed);
                }
            }
            default -> {
            }
        }
    }

    /** Where {@code player}'s left ({@code side} 1) or right (0) fist is, off {@code cam}, as the clip they play has it; null in none of the fruit's. */
    static double[] fist(Player player, int side, Vec3 cam, float partial) {
        Vec3 at = FirstPersonLight.arm(player, side == 0 ? StyleRig.RIGHT_ARM : StyleRig.LEFT_ARM, side == 0 ? 0.96 : TremorClock.FIST, YamiFx.CLIPS, partial);
        return at == null ? null : new double[] {at.f_82479_ - cam.f_82479_, at.f_82480_ + risen(player, partial) - cam.f_82480_, at.f_82481_ - cam.f_82481_};
    }

    /** Where one's own fist is seen high before the eye, off {@code cam} ({@link TremorArms#GRIP}). */
    private static double[] gripped(Player player, Vec3 cam, float partial) {
        Vec3 ahead = player.m_20252_(partial);
        double yaw = Math.toRadians(player.f_19859_ + Math.IEEEremainder(player.m_146908_() - player.f_19859_, 360.0) * partial);
        Vec3 right = new Vec3(-Math.cos(yaw), 0.0, -Math.sin(yaw));
        Vec3 at = player.m_20299_(partial).m_82546_(cam).m_82549_(right.m_82490_(TremorArms.GRIP[0])).m_82549_(right.m_82537_(ahead).m_82490_(TremorArms.GRIP[1]))
            .m_82549_(ahead.m_82490_(TremorArms.GRIP[2]));
        return new double[] {at.f_82479_, at.f_82480_, at.f_82481_};
    }

    /** How much of a stance's depth whoever is on the move has not (client/WalkingLegs: their legs are the walk's, and they stand at their own height). */
    private static double risen(Player player, float partial) {
        String clip = FirstPersonLight.playing(player);
        if (!WalkLegs.yields(clip)) {
            return 0.0;
        }
        float[][] pose = StylePoser.sample(clip, (float) FirstPersonLight.into(player, partial));
        double sunk = pose == null ? 0.0 : -pose[StyleRig.BODY][1] * pose[StyleRig.BODY][StylePoser.WEIGHT];
        return Math.max(0.0, sunk) * (player.m_20159_() ? 1.0 : WalkLegs.share(player.f_267362_.m_267711_(partial)));
    }

    private static void hands(ClientLevel level, Ink ink, TremorPass glass, Player player, Hands h, Vec3 cam, float partial, double time) {
        int id = player.m_19879_();
        int seed = id * 17 + 3;
        double now = YamiFx.clock() + partial;
        boolean own = YamiFx.firstPerson(id);
        double[] left = own ? null : fist(player, 1, cam, partial); // (one's own in the first person is in the hand's pass)
        double[] ball = own ? null : held(id, partial);
        if (ball != null && left != null) {
            TremorArt.bubble(HAKI, glass, left[0], left[1], left[2], ball[0], ball[1], time, seed);
        }
        if (h.seize >= 0) { // the air it has hold of, in the first person too: it hangs over everything ahead
            double[] grip = own ? gripped(player, cam, partial) : left;
            if (grip != null) {
                double k = Math.max(0.0, Math.min(1.0, (now - h.seize - TremorClock.SEIZE_LEAST) / Math.max(1.0, h.seizes - TremorClock.SEIZE_LEAST)));
                Vec3 feet = player.m_20318_(partial);
                double yaw = Math.toRadians(player.f_19859_ + Math.IEEEremainder(player.m_146908_() - player.f_19859_, 360.0) * partial);
                TremorHorizon.seized(HAKI, glass, grip, new double[] {feet.f_82479_ - cam.f_82479_, feet.f_82480_ - cam.f_82480_, feet.f_82481_ - cam.f_82481_}, -Math.sin(yaw), Math.cos(yaw), k,
                    now - h.seize - TremorClock.SEIZE_SHUTS, time, h.sky);
            }
        }
        if (h.haul >= 0 && now - h.haul < DarkMoves.REACH_LIFE && level.m_6815_(h.body) instanceof LivingEntity body) { // the arm of the darkness that brings them
            Vec3 at = body.m_20318_(partial);
            Vec3 hand = YamiFx.hand(player, partial);
            DarkMoves.reach(ink, hand.f_82479_ - cam.f_82479_, hand.f_82480_ - cam.f_82480_, hand.f_82481_ - cam.f_82481_, at.f_82479_ - cam.f_82479_,
                at.f_82480_ + body.m_20206_() * 0.6 - cam.f_82480_, at.f_82481_ - cam.f_82481_, now - h.haul, time, seed + 4);
        }
    }

    // ------------------------------------------------------------------------------------------------------ one's own hands

    /**
     * How big the quake on {@code id}'s left fist is, and how far it is charged; null: there is none. As the fist goes out it is pressed into the
     * knuckles and is gone before they land: it never touches whoever they land on.
     */
    static double[] held(int id, float partial) {
        Hands h = HANDS.isEmpty() ? null : HANDS.get(id);
        if (h == null || h.empty()) {
            return null;
        }
        double now = YamiFx.clock() + partial;
        double since = now - (h.charge >= 0 ? h.charge : h.wind >= 0 ? h.wind : h.seize >= 0 ? h.seize : h.haul);
        double k = Math.min(1.0, since / (h.charge >= 0 ? h.full : h.wind >= 0 ? h.winds : h.seize >= 0 ? h.seizes : h.most));
        boolean sky = h.charge < 0 && h.wind < 0 && h.seize >= 0;
        double big = h.charge >= 0 ? TremorClock.bubble(k) : sky ? TremorClock.grips(k) : TremorClock.waits(k);
        since -= h.charge >= 0 ? TremorClock.CLENCHED : sky ? TremorClock.SEIZE_SHUTS : 0.0; // (in the open palm there is none yet: the fist shuts on it)
        double left = 1.0;
        if (YamiFx.entity(id) instanceof Player player) {
            int lands = switch (TremorClock.grounded(String.valueOf(FirstPersonLight.playing(player)))) {
                case "yami_quake_blow", "yami_quake_jab" -> TremorClock.HITS;
                case "yami_quake_rend" -> TremorClock.RENDS;
                case "yami_quake_tear" -> TremorClock.TEARS;
                default -> -1;
            };
            left = lands < 0 ? 1.0 : (lands - 0.6 - FirstPersonLight.into(player, partial)) / 1.6;
        }
        double there = Math.max(0.0, Math.min(1.0, since / 3.0)) * Math.max(0.0, Math.min(1.0, left));
        return there < 0.05 ? null : new double[] {big * there, k};
    }

    /**
     * Both of one's own arms before one's own eyes ({@link TremorArms}): the black on the right one, {@code thick} and as far {@code up} it as
     * the Hoard has it, and whatever the left fist carries.
     */
    static void own(Ink ink, OwnArms.Seen arms, int id, double thick, double up, float partial, double time) {
        HAKI.clear();
        TremorArms.carried(ink, HAKI.whose(rim(id)), TremorPass.SINK, arms, thick, up, held(id, partial), time, id * 17 + 3);
    }

    /** How brightly {@code id}'s eyes burn red now (0 to 1): through everything done with the tremor. */
    static double eyes(Player player, float partial) {
        double scene = TremorFilm.eyes(player.m_19879_(), partial);
        if (scene >= 0.0) {
            return scene;
        }
        String clip = FirstPersonLight.playing(player);
        if (clip == null || !clip.startsWith("yami_quake")) {
            return TremorIdle.shown(player.m_19879_(), partial);
        }
        double into = FirstPersonLight.into(player, partial);
        double left = StylePoser.length(clip) - into;
        return Math.max(0.0, Math.min(1.0, Math.min((into + 1.0) / 4.0, left / 8.0)));
    }
}
