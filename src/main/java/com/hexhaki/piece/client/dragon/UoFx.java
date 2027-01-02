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
package com.hexhaki.piece.client.dragon;

import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.gura.GuraFx;
import com.hexhaki.piece.client.mera.MeraFx;
import com.hexhaki.piece.dragon.DragonForm;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.dragon.UoFire;
import com.hexhaki.piece.dragon.UoRules;
import com.hexhaki.piece.dragon.UoSounds;
import com.hexhaki.piece.dragon.WyrmArt;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.network.S2CUoFx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Uo Uo no Mi's moves as every client sees them (server/UoMoves sends {@link S2CUoFx}). Every move is 3D geometry (dragon/WyrmArt and
 * UoFire over dragon/FireMesh: flames in flat cel bands, wind in smooth fronts and crescents), drawn once a frame after the particles
 * through the game's own debugQuads type (alpha blended, no culling, sorted far to near: phones and integrated graphics included),
 * eye-centred; Photon (client/fx/PieceFx) adds glowing embers and sparks with bloom. Where a shot is and each ember's arc are worked out
 * from what the server sent, the tornado is told where it stands every other tick and drawn between. The dragon's fire leaves the inside
 * of its open mouth (DragonForm.mouth, as DragonRenderer last drew it), its breath sweeps after the aim as a stream does (the last ticks'
 * aims are kept), and spreads over a wall; whoever its jaws hold is put between the teeth as they are drawn.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class UoFx {
    static final Random RANDOM = new Random();
    private static final Map<Integer, Shot> SHOTS = new HashMap<>();
    /** The tornadoes and the embers in the air, by their own numbers. */
    private static final Map<Integer, Storm> STORMS = new HashMap<>();
    private static final Map<Integer, Ember> EMBERS = new HashMap<>();
    private static final List<Bang> BANGS = new ArrayList<>();
    /** Per player: their dragon's breath (since when), its charge (since when), its bite (since when). */
    static final Map<Integer, Long> FLAMES = new HashMap<>();
    static final Map<Integer, Long> CHARGES = new HashMap<>();
    /** Per player: whom their dragon's jaws hold. */
    static final Map<Integer, Integer> HELD = new HashMap<>();
    /** When the charge's held loop takes over from its build-up (ticks; the build-up is 8.5 s, fading over its last 0.6 s). */
    static final int CHARGE_HOLD_AT = 156;
    static final Map<Integer, Long> BITES = new HashMap<>();
    /** Per player, their beam of fire (Blast Breath): when it began, its life, width, length, whether the dragon's. */
    /** A beam of fire: since when, how long, how wide, how far, whose mouth, and the way it burns (the server's, null: the user's aim). */
    record FireBeam(long born, int life, double width, double length, boolean dragon, Vec3 way) {
    }

    static final Map<Integer, FireBeam> BEAMS = new HashMap<>();
    /** Per player: their breath, kept after it stops until its last fire has flown out. */
    private static final Map<Integer, Breath> BREATHS = new HashMap<>();
    /** Per player: their dragon's last aims (for the breath's sweep). */
    private static final Map<Integer, Track> TRACKS = new HashMap<>();
    private static long clock;
    /** Beyond this (blocks) from the eye a move is not drawn. */
    static final double FAR = 160.0;

    /** A shot in flight: from {@code start} at {@code velocity} a tick for {@code life} ticks. */
    record Shot(int kind, Vec3 start, Vec3 velocity, double size, int life, long born) {
    }

    /**
     * A tornado: where its foot was and is (a tick apart), where the server last put it and its step, how long it has left, whether it is
     * alight (and since when), the colour of the ground it stands on. The whirlwind a dragon comes out of is one that never moves.
     */
    static final class Storm {
        final long born;
        final int seed;
        Vec3 was;
        Vec3 is;
        Vec3 told;
        Vec3 step;
        long until;
        long lit = -1;
        int dust = DUST;

        Storm(Vec3 at, Vec3 step, long born, int life, int seed) {
            this.was = at;
            this.is = at;
            this.told = at;
            this.step = step;
            this.born = born;
            this.until = born + life;
            this.seed = seed;
        }
    }

    static final int DUST = 0x9A8F78;

    /** One of Dragon Embers' fireballs: its flight (dragon/UoRules.ember), whom it follows (an entity's id, -1: nobody). */
    static final class Ember {
        final double[] from;
        final double[] top;
        final double[] land;
        final double[] first;
        final int delay;
        final int rise;
        final int fall;
        final long born;
        int mark;

        Ember(Vec3 from, Vec3 top, Vec3 land, int mark, int flight, long born) {
            this.from = new double[] {from.f_82479_, from.f_82480_, from.f_82481_};
            this.top = new double[] {top.f_82479_, top.f_82480_, top.f_82481_};
            this.land = new double[] {land.f_82479_, land.f_82480_, land.f_82481_};
            this.first = this.land.clone();
            this.mark = mark;
            this.delay = flight >> 16 & 255;
            this.rise = flight >> 8 & 255;
            this.fall = flight & 255;
            this.born = born;
        }

        Vec3 at(double age) {
            double[] p = UoRules.ember(this.from, this.top, this.land, this.rise, this.fall, age, new double[3]);
            return new Vec3(p[0], p[1], p[2]);
        }
    }

    /** A burst going off; the ground broken under it ({@code lie}, null: none near), the heights its fires burn at (the bomb's). */
    record Bang(Vec3 at, Vec3 dir, double radius, int kind, long born, int seed, GuraFx.Lie lie, double floor, double[] fires) {
    }

    /** A breath: when it began and stopped (-1 still on), and how far it reaches before a wall. */
    static final class Breath {
        final long start;
        long stop = -1;
        double range = 35.0;
        boolean stopped;

        Breath(long start) {
            this.start = start;
        }
    }

    /** A dragon's last {@link #TRACK} aims, one a tick: the inside of the mouth, the look, the mouth's way (9 numbers each). */
    static final int TRACK = 24;

    static final class Track {
        final double[] at = new double[TRACK * 9];
        long first = -1;
        long last = -1;
    }

    private UoFx() {
    }

    public static void accept(S2CUoFx m) {
        if (m.kind() >= com.hexhaki.piece.npc.Kiss.FX && m.kind() <= com.hexhaki.piece.npc.Kiss.NEWS) {
            com.hexhaki.piece.client.npc.KissFx.accept(m); // a kiss or a hug, for the two in it (1020 to 1022)
            return;
        }
        if (m.kind() >= com.hexhaki.piece.server.Kingbreaker.HOLD && m.kind() <= com.hexhaki.piece.server.Kingbreaker.STRUCK) {
            com.hexhaki.piece.client.fist.KingFx.accept(m); // Kingbreaker held and thrown (1060 to 1062)
            return;
        }
        if (m.kind() == com.hexhaki.piece.haki.CrashRules.FX) {
            com.hexhaki.piece.client.haki.CrashFx.accept(m); // somebody thrown into a wall (1070)
            return;
        }
        if (m.kind() >= com.hexhaki.piece.server.WarlordMoves.FX && m.kind() <= com.hexhaki.piece.server.WarlordMoves.LAST) {
            com.hexhaki.piece.client.npc.WarlordFx.accept(m); // the warlords' blows (1040 to 1049)
            return;
        }
        if (m.kind() >= com.hexhaki.piece.haki.RageScene.FX && m.kind() <= com.hexhaki.piece.haki.RageScene.RAGING) {
            com.hexhaki.piece.client.haki.RageFx.accept(m); // a death in the family, and the Rage it leaves (1030 to 1032)
            return;
        }
        if (m.kind() >= com.hexhaki.piece.gear.BoltClock.FELL && m.kind() <= com.hexhaki.piece.gear.BoltClock.GONE) {
            com.hexhaki.piece.client.gear.BoltFx.accept(m); // the storm's lightning in Gear 5's hands (1015 to 1018, inside the next range)
            return;
        }
        if (m.kind() >= com.hexhaki.piece.gomu.GomuClock.FX && m.kind() <= com.hexhaki.piece.gomu.GomuClock.LAST) {
            com.hexhaki.piece.client.gomu.GomuFx.accept(m); // 6.9.1: the Nika fruit's base form's (1000 to 1019)
            return;
        }
        if (m.kind() >= com.hexhaki.piece.gear.NikaWake.FX && m.kind() <= com.hexhaki.piece.gear.NikaWake.LAST) {
            com.hexhaki.piece.client.gear.NikaWakeFx.accept(m); // the Nika fruit's awakening (990 to 994)
            return;
        }
        if (m.kind() >= com.hexhaki.piece.bajrang.BajrangClock.FX && m.kind() < com.hexhaki.piece.bajrang.BajrangClock.FX + 10) {
            com.hexhaki.piece.client.bajrang.BajrangFx.accept(m); // 6.8.9: the Bajrang Gun's (980 to 989)
            return;
        }
        if (m.kind() >= com.hexhaki.piece.jiki.ForgeClock.PUNCH && m.kind() <= com.hexhaki.piece.jiki.ForgeClock.BORE) {
            com.hexhaki.piece.client.jiki.JikiFx.accept(m); // the Jiki Jiki no Mi's (920 to 938)
            return;
        }
        if (m.kind() >= 860 && m.kind() < 880) {
            com.hexhaki.piece.client.suna.SunaFx.accept(m); // 6.7.6: the Suna Suna no Mi's (860 to 878)
            return;
        }
        if (m.kind() >= 830 && m.kind() < 850) {
            com.hexhaki.piece.client.allo.AlloFx.accept(m); // 6.6.7: the Ryu Ryu no Mi's (830 to 849)
            return;
        }
        if (m.kind() >= com.hexhaki.piece.yami.YamiClock.FX && m.kind() <= com.hexhaki.piece.yami.YamiClock.LAST) {
            com.hexhaki.piece.client.yami.YamiFx.accept(m); // the Yami Yami no Mi's (1100 to 1139)
            return;
        }
        if (m.kind() >= com.hexhaki.piece.yami.TremorClock.FX && m.kind() <= com.hexhaki.piece.yami.TremorClock.LAST) {
            com.hexhaki.piece.client.yami.YamiFx.tremor(m); // the tremor it stole (1140 to 1169)
            return;
        }
        if (m.kind() >= 800 && m.kind() < 830) {
            com.hexhaki.piece.client.mera.MeraFx.accept(m); // 6.5.7: the Mera Mera no Mi's (800 to 829)
            return;
        }
        if (m.kind() >= 780 && m.kind() < 800) {
            com.hexhaki.piece.client.lucci.LucciFx.accept(m); // 6.2.8: the Neko Neko no Mi's (780 to 799)
            return;
        }
        if (m.kind() >= 760 && m.kind() < 780) {
            com.hexhaki.piece.client.ushi.UshiFx.accept(m); // 6.2.7: the Ushi Ushi no Mi's (760 to 779)
            return;
        }
        if (m.kind() >= 120 && m.kind() < 160) {
            com.hexhaki.piece.client.hie.HieFx.accept(m); // 3.1.9: the Ice fruit's moves (120 to 159 since 3.2.2)
            return;
        }
        if (m.kind() >= 100 && m.kind() < 120) {
            com.hexhaki.piece.client.magu.MaguFx.accept(m); // 3.1.3: the Magma fruit's moves (100 to 119)
            return;
        }
        if (m.kind() >= 180 && m.kind() < 200) {
            com.hexhaki.piece.client.noro.NoroFx.accept(m); // 3.3.4: the Noro fruit's (180 to 199)
            return;
        }
        if (m.kind() >= 200 && m.kind() < 220) {
            com.hexhaki.piece.client.supa.SupaFx.accept(m); // 3.3.5: the Supa fruit's (200 to 219)
            return;
        }
        if (m.kind() >= 220 && m.kind() < 240) {
            com.hexhaki.piece.client.horo.HoroFx.accept(m); // 3.3.6: the Horo fruit's (220 to 239)
            return;
        }
        if (m.kind() >= 400 && m.kind() < 420) {
            com.hexhaki.piece.client.phoenix.PhoenixFx.accept(m); // 3.6.9: the Phoenix fruit's (400 to 419)
            return;
        }
        if (m.kind() >= 480 && m.kind() < 500) {
            com.hexhaki.piece.client.lesser.LesserFx.accept(m); // 5.0.8: the lesser fruits' (480 to 499)
            return;
        }
        if (m.kind() >= 700 && m.kind() < 720) {
            com.hexhaki.piece.client.blackleg.LegFx.accept(m); // Black Leg's Diable Jambe (700 to 719)
            return;
        }
        if (m.kind() >= 680 && m.kind() < 700) {
            com.hexhaki.piece.client.sixpowers.SixFx.accept(m); // the Six Powers' own (680 to 699)
            return;
        }
        if (m.kind() >= 460 && m.kind() < 465) {
            com.hexhaki.piece.client.haki.GateFx.accept(m); // the Gates of Control (460 to 464)
            return;
        }
        if (m.kind() >= 320 && m.kind() < 340) {
            com.hexhaki.piece.client.ironfist.IronFx.accept(m); // 3.5.8: Iron Fist
            return;
        }
        if (m.kind() >= 256 && m.kind() < 320) {
            com.hexhaki.piece.client.mochi.MochiFx.accept(m); // 3.5.5: the Mochi fruit's (256 to 319: the kind is two bytes now)
            return;
        }
        if (m.kind() >= 240 && m.kind() < 256) {
            com.hexhaki.piece.client.ito.ItoFx.accept(m); // the Ito fruit's (240 to 254)
            return;
        }
        if (m.kind() == com.hexhaki.piece.server.NikaJump.LAND) {
            com.hexhaki.piece.client.gear.RubberWorldDraw.accept(m); // 3.3.2: Gear 5's jump turning the ground to rubber
            return;
        }
        if (m.kind() == com.hexhaki.piece.server.NikaPistol.POW) {
            com.hexhaki.piece.client.gear.NikaPow.accept(m); // 3.3.9: Dawn Pistol's cartoon POW where it lands
            return;
        }
        if (m.kind() >= com.hexhaki.piece.server.NikaWhip.GOOF && m.kind() <= com.hexhaki.piece.server.GiantThrow.CRASH) {
            // 3.4.4: Goof Ball and Dawn Whip (165 to 172); 3.4.7: the Giant's throw, its flight and its crash (173, 174)
            com.hexhaki.piece.client.gear.NikaWhipClient.accept(m);
            return;
        }
        if (m.kind() >= 160 && m.kind() < 180) {
            com.hexhaki.piece.client.gear.NikaHoldClient.accept(m); // 3.2.8: the Nika fruit's (160 to 179): the Giant's hold
            return;
        }
        if (m.kind() >= 520 && m.kind() < 580) {
            com.hexhaki.piece.client.soru.SoruFx.accept(m); // 5.2.8: the Soru fruit's (520 to 579)
            return;
        }
        if (m.kind() >= com.hexhaki.piece.server.ConquerorAura.SPARKS) {
            com.hexhaki.piece.client.haki.ConquerorSparksClient.accept(m); // 2.9.1: the Conqueror's lightning off its user
            return;
        }
        if (m.kind() == com.hexhaki.piece.server.BrokenBones.XRAY) {
            com.hexhaki.piece.client.gura.BonesOverlay.accept(m); // 3.4.5: the Gura ultimate's X-ray on one's own screen
            return;
        }
        if (m.kind() >= 60 && m.kind() < 80) {
            com.hexhaki.piece.client.gura.GuraFx.accept(m); // 3.1.1: the Gura fruit's moves (60 to 79) share it too
            return;
        }
        if (m.kind() >= 32) {
            com.hexhaki.piece.client.pika.PikaFx.accept(m); // 2.7.8: the Light fruit's moves share this message
            return;
        }
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        switch (m.kind()) {
            case S2CUoFx.AIR, S2CUoFx.PYRE -> SHOTS.put(m.id(), new Shot(m.kind(), at, a, m.size(), m.ticks(), clock));
            case S2CUoFx.BURST -> burst(m, at);
            case S2CUoFx.TORNADO -> STORMS.put(m.id(), new Storm(at, a, clock, m.ticks(), m.id()));
            case S2CUoFx.TORNADO_AT -> {
                Storm storm = STORMS.get(m.id());
                if (storm == null) {
                    storm = new Storm(at, a, clock - 20, 20, m.id()); // it came into sight on its way
                    STORMS.put(m.id(), storm);
                }
                storm.told = at;
                storm.step = a;
                storm.until = clock + m.ticks();
                if (m.size() > 0.5F && storm.lit < 0) {
                    storm.lit = clock;
                }
            }
            case S2CUoFx.WHIRL -> {
                // the whirlwind the dragon comes out of, or goes back into: the ground it stood on broken by the one it breaks out of
                STORMS.put(-2 - m.user(), new Storm(at, Vec3.f_82478_, clock, m.ticks(), m.user()));
                if (m.ax() > 0.5F) {
                    bang(at, new Vec3(0, 1, 0), UoRules.FORM_RADIUS, S2CUoFx.WHIRL);
                }
            }
            case S2CUoFx.EMBER -> EMBERS.put(m.id(), new Ember(at, a, new Vec3(m.bx(), m.by(), m.bz()), (int) m.size(), m.ticks(), clock));
            case S2CUoFx.EMBER_AT -> {
                Ember ember = EMBERS.get(m.id());
                if (ember != null) {
                    ember.mark = (int) m.size();
                    double[] land = {m.bx(), m.by(), m.bz()};
                    System.arraycopy(land, 0, ember.land, 0, 3);
                    System.arraycopy(land, 0, ember.first, 0, 3);
                }
            }
            case S2CUoFx.JAWS -> {
                if ((int) m.bz() == S2CUoFx.JAWS_HOLD) {
                    HELD.put(m.user(), m.id());
                } else {
                    HELD.remove(m.user());
                }
                if ((int) m.bz() == S2CUoFx.JAWS_SPIT) {
                    // a breath cut short, and what it blows up
                    Breath spit = new Breath(clock);
                    spit.stop = clock + m.ticks();
                    spit.range = 14.0;
                    BREATHS.put(m.user(), spit);
                    bang(at, a, m.size(), S2CUoFx.BLAST);
                    sparks(at, m.size(), S2CUoFx.BLAST);
                }
            }
            case S2CUoFx.FLAME_ON -> {
                FLAMES.put(m.user(), clock);
                BREATHS.put(m.user(), new Breath(clock));
            }
            case S2CUoFx.FLAME_OFF -> {
                FLAMES.remove(m.user());
                Breath breath = BREATHS.get(m.user());
                if (breath != null && breath.stop < 0) {
                    breath.stop = clock;
                }
            }
            case S2CUoFx.CHARGE_ON -> {
                CHARGES.put(m.user(), clock);
                // the charging sound never ends abruptly: the build-up, then (CHARGE_HOLD_AT) its
                // height held round and round until the key comes up, each fading out then, never cut off
                ClientLevel world = Minecraft.m_91087_().f_91073_;
                Entity user = world == null ? null : world.m_6815_(m.user());
                int id = m.user();
                long since = clock;
                com.hexhaki.piece.client.LoopSound.play(UoSounds.GATHER, user, 2.4F, 1.0F, false, false, DragonForm.HEAD_HEIGHT,
                    () -> CHARGES.get(id) != null && CHARGES.get(id) == since);
            }
            case S2CUoFx.CHARGE_OFF -> CHARGES.remove(m.user());
            case S2CUoFx.BITE -> BITES.put(m.user(), clock);
            case S2CUoFx.FIRE_BEAM -> {
                BEAMS.put(m.user(), new FireBeam(clock, m.ticks(), m.size(), m.ax(), m.id() == 1,
                    m.bx() == 0.0F && m.by() == 0.0F && m.bz() == 0.0F ? null : new Vec3(m.bx(), m.by(), m.bz()).m_82541_()));
                AimLock.beam(m.user(), (float) m.x(), (float) m.y(), m.ticks()); // one's own aim held until it ends
            }
            case S2CUoFx.FIRE_BEAM_OFF -> {
                AimLock.off(m.user());
                FireBeam beam = BEAMS.get(m.user());
                if (beam != null) {
                    // cut short: it thins away over its last 6 ticks from now
                    BEAMS.put(m.user(), new FireBeam(beam.born, (int) Math.min(beam.life, clock - beam.born + 6), beam.width, beam.length,
                        beam.dragon, beam.way));
                }
            }
            default -> {
            }
        }
    }

    /** Something of theirs bursting (or a tornado, an ember, over quietly). */
    private static void burst(S2CUoFx m, Vec3 at) {
        SHOTS.remove(m.id());
        int kind = (int) m.bz();
        Vec3 dir = new Vec3(m.ax(), m.ay(), m.az());
        if (kind == S2CUoFx.TORNADO) {
            STORMS.remove(m.id());
            if (m.ay() < 0.5F) {
                return;
            }
            boolean lit = m.ax() > 0.5F;
            bang(at, dir, m.size(), S2CUoFx.TORNADO);
            if (lit) {
                bang(at.m_82520_(0.0, 1.2, 0.0), new Vec3(0, 1, 0), m.size(), S2CUoFx.BLAST);
            }
            sparks(at.m_82520_(0.0, 2.0, 0.0), m.size(), lit ? S2CUoFx.BLAST : S2CUoFx.AIR);
            return;
        }
        if (kind == S2CUoFx.EMBER) {
            EMBERS.remove(m.id());
            if (m.size() <= 0.0F) {
                return;
            }
        }
        bang(at, dir, m.size(), kind);
        sparks(at, m.size(), kind);
    }

    /** How high under {@code at} the ground is looked for (blocks): a blast higher up breaks none. */
    private static final double GROUND_NEAR = 3.0;

    /** A burst begun: the ground close under it looked up once (its height, how its slabs lie, where fires can burn). */
    private static void bang(Vec3 at, Vec3 dir, double radius, int kind) {
        int seed = (int) (clock * 31 + BANGS.size() * 7);
        double floor = Double.NaN;
        GuraFx.Lie lie = null;
        double[] fires = null;
        double broken = brokenBy(kind, radius);
        if (broken > 0.0) {
            floor = MeraFx.floor(at);
            if (Double.isNaN(floor) || floor < -GROUND_NEAR - radius * 0.3) {
                floor = Double.NaN;
            } else {
                lie = GuraFx.lie(at.m_82520_(0.0, floor, 0.0), QuakeArt::blowSlab, QuakeArt.BLOW_SLABS, broken, seed);
            }
        }
        if (kind == S2CUoFx.BOMB) {
            fires = new double[WyrmArt.FIRES];
            double base = Double.isNaN(floor) ? 0.0 : floor;
            for (int k = 0; k < fires.length; k++) {
                double[] p = WyrmArt.firePlace(seed, k, radius);
                fires[k] = MeraFx.floor(at.m_82520_(Math.cos(p[0]) * p[1], base + 1.0, Math.sin(p[0]) * p[1])) + base + 1.0;
            }
        }
        BANGS.add(new Bang(at, dir, radius, kind, clock, seed, lie, floor, fires));
    }

    /** How wide a burst of {@code kind} breaks the ground under it (0: wind, and what bursts in the air, break none). */
    private static double brokenBy(int kind, double radius) {
        return kind == S2CUoFx.AIR || kind == S2CUoFx.TORNADO ? 0.0 : kind == S2CUoFx.BOMB ? radius * 1.25 : kind == S2CUoFx.WHIRL ? radius * 0.8 : radius * 0.9;
    }

    /** How long a burst goes on (ticks). */
    private static double lasts(Bang bang) {
        double art = switch (bang.kind) {
            case S2CUoFx.AIR -> WyrmArt.GUST_LIFE;
            case S2CUoFx.TORNADO -> WyrmArt.UNWOUND_LIFE;
            case S2CUoFx.BOMB -> UoFire.BOMB_LIFE;
            case S2CUoFx.WHIRL -> WyrmArt.GUST_LIFE;
            default -> WyrmArt.blastLife(bang.radius * FIRE_SIZE);
        };
        return bang.lie == null ? art : Math.max(art, QuakeArt.BLOW_LIFE);
    }

    /** A blast's flames as a share of the blocks it strikes in. */
    static final double FIRE_SIZE = 0.75;

    // ------------------------------------------------------------------------------------------------------ for the dragon's pose

    /** How far a dragon's jaw is open now (its breath, its charge): thrown wide (DragonForm's roar). */
    static float mouth(int id, float partial) {
        float open = 0.0F;
        Long flame = FLAMES.get(id);
        if (flame != null) {
            open = Math.max(open, DragonForm.smooth((clock - flame + partial) / 4.0F));
        }
        Breath breath = BREATHS.get(id);
        if (flame == null && breath != null && breath.stop >= 0) {
            open = Math.max(open, 1.0F - DragonForm.smooth((clock - breath.stop + partial) / 6.0F)); // (a spat blast's stop lies ahead)
        }
        FireBeam beam = BEAMS.get(id);
        if (beam != null && beam.dragon) {
            open = Math.max(open, 1.0F - DragonForm.smooth((clock - beam.born + partial - beam.life + 4) / 6.0F));
        }
        Long charge = CHARGES.get(id);
        if (charge != null) {
            open = Math.max(open, 0.6F + 0.4F * DragonForm.smooth((clock - charge + partial) / 30.0F));
        }
        if (HELD.containsKey(id)) {
            open = Math.max(open, 0.24F + 0.05F * (float) Math.sin((clock + partial) * 0.55)); // round whoever they hold, working at them
        }
        return open;
    }

    /** How far into its bite a dragon is (0 to 1), or -1. */
    static float bite(int id, float partial) {
        Long bite = BITES.get(id);
        if (bite == null) {
            return -1.0F;
        }
        float t = (clock - bite + partial) / BITE_TICKS;
        return t > 1.0F ? -1.0F : t;
    }

    /** The bite's length (ticks): the jaws shut on the server's tick 7 (0.45 to 0.6 of it). */
    static final float BITE_TICKS = 14.0F;

    // ------------------------------------------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.m_91104_()) {
            return;
        }
        SHOTS.values().removeIf(shot -> clock - shot.born > shot.life + 3);
        BANGS.removeIf(bang -> clock - bang.born > lasts(bang) + 1);
        STORMS.values().removeIf(storm -> clock > storm.until + 4);
        for (Storm storm : STORMS.values()) {
            // on after the server's word: a step of its own, and a third of the way to where it was told to be
            storm.told = storm.told.m_82549_(storm.step);
            storm.was = storm.is;
            Vec3 on = storm.is.m_82549_(storm.step);
            storm.is = on.m_82549_(storm.told.m_82546_(on).m_82490_(0.35));
            if ((clock + storm.seed) % 8 == 0) {
                storm.dust = dust(level, storm.is);
            }
            if (storm.lit >= 0 && clock % 2 == 0) {
                double angle = RANDOM.nextDouble() * Math.PI * 2.0;
                double h = RANDOM.nextDouble() * UoRules.WIND_TALL;
                double out = UoRules.windRadius(h);
                ember(storm.is.m_82520_(Math.cos(angle) * out, h, Math.sin(angle) * out), new Vec3(Math.sin(angle) * 0.4, 0.15, -Math.cos(angle) * 0.4), 18);
            }
        }
        EMBERS.values().removeIf(e -> clock - e.born - e.delay > UoRules.landing(e.rise, e.fall) + 10);
        for (Ember e : EMBERS.values()) {
            double age = clock - e.born - e.delay;
            Entity mark = e.mark < 0 ? null : level.m_6815_(e.mark);
            if (mark != null && age <= UoRules.landing(e.rise, e.fall) - UoRules.EMBER_LOCK) {
                UoRules.follow(e.land, e.first, mark.m_20185_(), mark.m_20186_(), mark.m_20189_());
            }
            if (age >= 0 && age <= UoRules.landing(e.rise, e.fall) && RANDOM.nextInt(2) == 0) {
                ember(e.at(age), new Vec3(r(0.08), 0.06, r(0.08)), 10);
            }
        }
        for (Map.Entry<Integer, Integer> held : HELD.entrySet()) {
            hold(level, held.getKey(), held.getValue());
        }
        BITES.entrySet().removeIf(e -> clock - e.getValue() > BITE_TICKS + 2);
        BEAMS.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().life + 1);
        for (Map.Entry<Integer, FireBeam> e : BEAMS.entrySet()) {
            if (level.m_6815_(e.getKey()) instanceof Player player) {
                FireBeam beam = e.getValue();
                if (beam.dragon) {
                    record(player);
                }
                // embers off the beam all along it
                double[] m = beam.dragon ? mouthWay(player, 1.0F) : humanMouth(player, 1.0F);
                double[] aim = aimed(player, m, 1.0F, beam.length);
                if (beam.way != null) {
                    aim = new double[] {beam.way.f_82479_, beam.way.f_82480_, beam.way.f_82481_, beam.length, 0.0, 0.0};
                }
                Vec3 from = new Vec3(m[0], m[1], m[2]);
                Vec3 way = new Vec3(aim[0], aim[1], aim[2]);
                for (int i = 0; i < PieceFx.count(beam.dragon ? 8 : 4); i++) {
                    double d = RANDOM.nextDouble() * Math.min(beam.length, aim[3]);
                    double spread = beam.width * 1.2;
                    ember(from.m_82549_(way.m_82490_(d)).m_82520_(r(spread), r(spread), r(spread)),
                        way.m_82490_(0.3).m_82520_(r(0.2), 0.12, r(0.2)), 16 + RANDOM.nextInt(12));
                }
            }
        }
        BREATHS.entrySet().removeIf(e -> e.getValue().stop >= 0 && clock - e.getValue().stop > UoFire.BREATH_LIFE + 2);
        // the dragons' aims, and their breaths' reach
        for (Map.Entry<Integer, Breath> e : BREATHS.entrySet()) {
            if (level.m_6815_(e.getKey()) instanceof Player player) {
                record(player);
                Breath breath = e.getValue();
                if (breath.stop < 0) {
                    double[] mouth = mouthWay(player, 1.0F);
                    double[] aim = aimed(player, mouth, 1.0F, 35.0);
                    double reach = aim[4] > 0.0 ? Math.max(4.0, aim[3] + 0.5) : 35.0;
                    breath.stopped = aim[4] > 0.0 && aim[3] < 34.0;
                    breath.range += (reach - breath.range) * 0.5;
                    embers(player, breath);
                }
            }
        }
        for (Map.Entry<Integer, Long> charge : CHARGES.entrySet()) {
            int id = charge.getKey();
            if (level.m_6815_(id) instanceof Player player) {
                if (clock - charge.getValue() == CHARGE_HOLD_AT) {
                    long since = charge.getValue();
                    com.hexhaki.piece.client.LoopSound.play(UoSounds.CHARGE_HOLD, player, 2.4F, 1.0F, true, true, DragonForm.HEAD_HEIGHT,
                        () -> CHARGES.get(id) != null && CHARGES.get(id) == since);
                }
                record(player);
                if (clock % 2 == 0) {
                    Vec3 mouth = mouthOf(player);
                    spark(mouth.m_82520_(r(2.5), r(2.5), r(2.5)), new Vec3(r(0.1), 0.08, r(0.1)), 0xFFFFD27A, 12);
                }
            }
        }
        for (Integer id : BITES.keySet()) {
            if (level.m_6815_(id) instanceof Player player) {
                record(player);
            }
        }
        HELD.keySet().removeIf(id -> !DragonClient.ENTRIES.containsKey(id));
        TRACKS.keySet().removeIf(id -> !BREATHS.containsKey(id) && !CHARGES.containsKey(id) && !BITES.containsKey(id) && !BEAMS.containsKey(id));
    }

    /**
     * Whoever {@code id}'s jaws hold put between their teeth as they are drawn (the server holds them near enough there; a player is moved
     * by the server alone).
     */
    static void hold(ClientLevel level, int id, int body) {
        Entity held = level.m_6815_(body);
        if (held == null || held instanceof Player || !(level.m_6815_(id) instanceof Player player)) {
            return;
        }
        double[] m = drawnMouth(player);
        if (m == null) {
            return;
        }
        double x = m[0] + m[3] * 1.2;
        double y = m[1] + m[4] * 1.2 - held.m_20206_() * 0.5;
        double z = m[2] + m[5] * 1.2;
        // drawn on from where it was put a tick ago (what its own tick moved it by since is dropped)
        boolean near = Math.abs(held.f_19854_ - x) + Math.abs(held.f_19855_ - y) + Math.abs(held.f_19856_ - z) < 6.0;
        held.m_6034_(x, y, z);
        held.f_19790_ = held.f_19854_ = near ? held.f_19854_ : x;
        held.f_19791_ = held.f_19855_ = near ? held.f_19855_ : y;
        held.f_19792_ = held.f_19856_ = near ? held.f_19856_ : z;
    }

    /** The colour of the ground at {@code at}, for the dust a tornado drives round its foot. */
    static int dust(ClientLevel level, Vec3 at) {
        for (int down = 0; down < 3; down++) {
            net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.m_274561_(at.f_82479_, at.f_82480_ - 0.1 - down, at.f_82481_);
            net.minecraft.world.level.block.state.BlockState state = level.m_8055_(pos);
            if (!state.m_60795_()) {
                int rgb = state.m_284242_(level, pos).f_283871_;
                return rgb == 0 ? DUST : FireMesh.mix(rgb, DUST, 0.35);
            }
        }
        return DUST;
    }

    /** This tick's aim of {@code player}'s dragon onto its track. */
    static void record(Player player) {
        Track track = TRACKS.computeIfAbsent(player.m_19879_(), k -> new Track());
        double[] m = mouthWay(player, 1.0F);
        double[] aim = aimed(player, m, 1.0F, 35.0);
        Vec3 look = new Vec3(aim[0], aim[1], aim[2]);
        int o = Math.floorMod(clock, TRACK) * 9;
        track.at[o] = m[0];
        track.at[o + 1] = m[1];
        track.at[o + 2] = m[2];
        track.at[o + 3] = look.f_82479_;
        track.at[o + 4] = look.f_82480_;
        track.at[o + 5] = look.f_82481_;
        track.at[o + 6] = m[3];
        track.at[o + 7] = m[4];
        track.at[o + 8] = m[5];
        if (track.first < 0 || track.last < clock - 1) {
            track.first = clock; // a fresh track (or one left a while): nothing older is kept
        }
        track.last = clock;
    }

    /** Glowing embers thrown off a breath (Photon, with bloom), all along it. */
    static void embers(Player player, Breath breath) {
        double[] m = mouthWay(player, 1.0F);
        Vec3 mouth = new Vec3(m[0], m[1], m[2]);
        double[] aim = aimed(player, m, 1.0F, 35.0);
        Vec3 look = new Vec3(aim[0], aim[1], aim[2]);
        int n = PieceFx.count(5);
        for (int i = 0; i < n; i++) {
            double d = 3.0 + RANDOM.nextDouble() * Math.min(breath.range, UoFire.reach(clock - breath.start, breath.range));
            double spread = 0.4 + d * 0.16;
            Vec3 p = mouth.m_82549_(look.m_82490_(d)).m_82520_(r(spread), r(spread), r(spread));
            ember(p, look.m_82490_(0.3 + RANDOM.nextDouble() * 0.4).m_82520_(r(0.15), 0.08 + RANDOM.nextDouble() * 0.1, r(0.15)),
                14 + RANDOM.nextInt(10));
        }
    }

    /** A burst's sparks and embers (Photon, with bloom: a light the geometry alone has not). */
    static void sparks(Vec3 at, double radius, int kind) {
        int n = PieceFx.count(kind == S2CUoFx.AIR ? 6 : (float) Math.min(40, 10 + radius * 3));
        for (int i = 0; i < n; i++) {
            Vec3 out = new Vec3(r(1), r(0.6) + 0.45, r(1)).m_82541_();
            double speed = (0.3 + RANDOM.nextDouble() * 0.6) * Math.sqrt(Math.max(1.0, radius));
            if (kind == S2CUoFx.AIR) {
                spark(at, out.m_82490_(speed * 0.6), 0xFFFFFFFF, 8);
            } else {
                spark(at, out.m_82490_(speed), RANDOM.nextBoolean() ? 0xFFFFD27A : 0xFFFF9A3A, 14 + RANDOM.nextInt(10));
                ember(at.m_82549_(out.m_82490_(radius * 0.4)), out.m_82490_(speed * 0.35).m_82520_(0.0, 0.1, 0.0), 22 + RANDOM.nextInt(16));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the dragons' mouths

    /** A dragon's mouth: the inside of its gape where the renderer last drew it, or near enough before it has been drawn. */
    static Vec3 mouthOf(Player player) {
        double[] m = mouthWay(player, 1.0F);
        return new Vec3(m[0], m[1], m[2]);
    }

    /** In first person the fire leaves from under the middle of the view: this far ahead of the eye and below its line (blocks). */
    static final double FIRST_AHEAD = 4.0;
    static final double FIRST_UNDER = 1.5;

    /**
     * The inside of a dragon's mouth and the mouth's way out (6 numbers). In the first person the fire and
     * the shots leave at the eye's height, not above it: the player's own dragon seen in first person is not
     * drawn (the eye is inside it), so its fire leaves from just under the middle of the view, held to the eye as it moves.
     */
    static double[] mouthWay(Player player, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (player == minecraft.f_91074_ && minecraft.f_91066_.m_92176_() == net.minecraft.client.CameraType.FIRST_PERSON) {
            Vec3 eye = player.m_20299_(partial);
            double pitch = Math.toRadians(player.f_19860_ + (player.m_146909_() - player.f_19860_) * partial);
            double yaw = Math.toRadians(player.f_19859_ + (player.m_146908_() - player.f_19859_) * partial);
            double lx = -Math.sin(yaw) * Math.cos(pitch);
            double ly = -Math.sin(pitch);
            double lz = Math.cos(yaw) * Math.cos(pitch);
            // the view's up: the look turned a quarter up
            double ux = -Math.sin(yaw) * Math.sin(pitch);
            double uy = Math.cos(pitch);
            double uz = Math.cos(yaw) * Math.sin(pitch);
            return new double[] {eye.f_82479_ + lx * FIRST_AHEAD - ux * FIRST_UNDER, eye.f_82480_ + ly * FIRST_AHEAD - uy * FIRST_UNDER,
                eye.f_82481_ + lz * FIRST_AHEAD - uz * FIRST_UNDER, lx, ly, lz};
        }
        double[] drawn = drawnMouth(player);
        if (drawn != null) {
            return drawn;
        }
        Vec3 look = player.m_20252_(1.0F);
        Vec3 at = player.m_20182_().m_82520_(0.0, DragonForm.HEAD_HEIGHT - 0.6, 0.0).m_82549_(look.m_82490_(2.6));
        return new double[] {at.f_82479_, at.f_82480_, at.f_82481_, look.f_82479_, look.f_82480_, look.f_82481_};
    }

    /** The mouth as the renderer last drew it, or null when it has not lately. */
    static double[] drawnMouth(Player player) {
        DragonClient.Entry entry = DragonClient.ENTRIES.get(player.m_19879_());
        return entry != null && entry.mouthAge >= 0 && clock - entry.mouthAge < 4 ? entry.mouth.clone() : null;
    }

    /** What a dragon's player last aimed at, kept for the frame: it is asked for several times in one. */
    private static int seenBy;
    private static long seenAt = -1;
    private static float seenPartial;
    private static double seenRange;
    private static Vec3 seen;
    private static double seenOn;

    /**
     * What a dragon's player aims at (UoMoves.aim): the first body or block on its line over the crown (dragon/DragonSight), or the line's
     * end; into {@link #seen}, and {@link #seenOn}: 0 nothing, 1 a block, 2 a body.
     */
    private static void see(Player player, float partial, double range) {
        if (seenAt == clock && seenBy == player.m_19879_() && seenPartial == partial && seenRange == range) {
            return;
        }
        seenAt = clock;
        seenBy = player.m_19879_();
        seenPartial = partial;
        seenRange = range;
        Vec3 look = player.m_20252_(partial);
        com.hexhaki.piece.dragon.DragonSight.Line sight = com.hexhaki.piece.dragon.DragonSight.line(player, player.m_20299_(partial), look);
        Vec3 from = sight.from();
        Vec3 end = from.m_82549_(look.m_82490_(sight.head() + range));
        BlockHitResult wall = Hulls.clip(player.m_9236_(), from, end, player);
        boolean hit = wall.m_6662_() == HitResult.Type.BLOCK;
        seen = hit ? wall.m_82450_() : end;
        seenOn = hit ? 1.0 : 0.0;
        com.hexhaki.piece.client.FormAim.Found on = com.hexhaki.piece.client.FormAim.body(player.m_9236_(), player, from, seen, sight.head());
        if (on != null) {
            seen = on.at();
            seenOn = 2.0;
        }
    }

    /**
     * Where a dragon's fire goes, as the server aims it (UoMoves.toward): from the mouth onto the first body or block on its player's line
     * (the crosshair) within {@code range}, or that line's end; the look when that point is too near or too far round to turn to. Returns
     * the way (unit), how far that point is from the mouth, 1 if a block stops the line (else 0), and 1 if a body does. A human's is the
     * eye's own line.
     */
    static double[] aimed(Player player, double[] mouth, float partial, double range) {
        Vec3 look = player.m_20252_(partial);
        DragonClient.Entry entry = DragonClient.entry(player);
        boolean dragon = entry != null && entry.phase == DragonForm.DRAGON;
        Vec3 to;
        double on;
        if (dragon) {
            see(player, partial, range);
            to = seen;
            on = seenOn;
        } else {
            Vec3 eye = player.m_20299_(partial);
            Vec3 end = eye.m_82549_(look.m_82490_(range));
            BlockHitResult wall = Hulls.clip(player.m_9236_(), eye, end, player);
            boolean hit = wall.m_6662_() == HitResult.Type.BLOCK;
            to = hit ? wall.m_82450_() : end;
            on = hit ? 1.0 : 0.0;
        }
        double wx = to.f_82479_ - mouth[0];
        double wy = to.f_82480_ - mouth[1];
        double wz = to.f_82481_ - mouth[2];
        double length = Math.sqrt(wx * wx + wy * wy + wz * wz);
        double block = on == 1.0 ? 1.0 : 0.0;
        double body = on == 2.0 ? 1.0 : 0.0;
        if (length < (dragon ? UoRules.NEAREST_DRAGON : UoRules.NEAREST) || (wx * look.f_82479_ + wy * look.f_82480_ + wz * look.f_82481_) / length
            < (dragon ? UoRules.ROUND_DRAGON : UoRules.ROUND)) {
            return new double[] {look.f_82479_, look.f_82480_, look.f_82481_, length, block, body};
        }
        return new double[] {wx / length, wy / length, wz / length, length, block, body};
    }

    /** The human form's mouth (UoMoves.humanMouth), in first person a little under the middle of the view. */
    static double[] humanMouth(Player player, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        Vec3 eye = player.m_20299_(partial);
        Vec3 look = player.m_20252_(partial);
        boolean first = player == minecraft.f_91074_ && minecraft.f_91066_.m_92176_() == net.minecraft.client.CameraType.FIRST_PERSON;
        Vec3 at = first ? eye.m_82549_(look.m_82490_(1.6)).m_82520_(0.0, -0.55, 0.0) : eye.m_82549_(look.m_82490_(0.5)).m_82520_(0.0, -0.12, 0.0);
        return new double[] {at.f_82479_, at.f_82480_, at.f_82481_, look.f_82479_, look.f_82480_, look.f_82481_};
    }

    static long clock() {
        return clock;
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SHOTS.isEmpty() && BANGS.isEmpty() && STORMS.isEmpty()
            && BEAMS.isEmpty()
            && EMBERS.isEmpty() && BREATHS.isEmpty() && CHARGES.isEmpty() && BITES.isEmpty()
            && System.currentTimeMillis() - com.hexhaki.piece.npc.RedDragon.clientBreathAt > 400L) {
            return; // Pyrrhax's fire breath is always drawn here, whatever the players do
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.buffer = buffers.m_6299_(type);
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density()); // fewer faces with fewer particles
        try {
            draw(level, event.getCamera().m_90583_(), event.getPartialTick());
        } catch (RuntimeException failure) {
            // a move's look never stops the game
            com.hexhaki.piece.Guard.failed(failure, "UoFx.stage");
            SHOTS.clear();
            BANGS.clear();
            STORMS.clear();
            EMBERS.clear();
            BREATHS.clear();
        }
        buffers.m_109912_(type);
        SINK.buffer = null;
    }

    /** Writes FireMesh's quads straight into the game's buffer, through the view. */
    static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (com.hexhaki.piece.client.fx.Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    static final Writer SINK = new Writer();

    static boolean far(Vec3 at, Vec3 cam) {
        return at.m_82557_(cam) > FAR * FAR;
    }

    static void draw(ClientLevel level, Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        for (Map.Entry<Integer, Shot> e : SHOTS.entrySet()) {
            Shot shot = e.getValue();
            double age = Math.min(shot.life, clock - shot.born + partial);
            Vec3 v = shot.velocity;
            Vec3 at = shot.start.m_82549_(v.m_82490_(age));
            if (far(at, cam)) {
                continue;
            }
            double x = at.f_82479_ - cx;
            double y = at.f_82480_ - cy;
            double z = at.f_82481_ - cz;
            double travelled = v.m_82553_() * age;
            switch (shot.kind) {
                case S2CUoFx.AIR -> WyrmArt.gale(SINK, x, y, z, v.f_82479_, v.f_82480_, v.f_82481_, shot.size, age, travelled, e.getKey());
                // Pyrrhax's fireball, big and slow, its flames streaming behind it
                case S2CUoFx.PYRE -> UoFire.fireball(SINK, x, y, z, v.f_82479_, v.f_82480_, v.f_82481_, shot.size, age, Math.min(travelled, 8.0), true, e.getKey());
                default -> {
                }
            }
        }
        double quality = FireMesh.quality;
        if (BANGS.size() > 5) {
            FireMesh.quality = Math.max(0.35, quality * 5.0 / BANGS.size()); // a rain of embers bursting at once: fewer faces each
        }
        for (Bang bang : BANGS) {
            if (bang.at.m_82557_(cam) <= (bang.kind == S2CUoFx.BOMB ? 300.0 * 300.0 : FAR * FAR)) { // the bomb's cloud is seen from far off
                bang(bang, cx, cy, cz, clock - bang.born + partial);
            }
        }
        FireMesh.quality = quality;
        for (Storm storm : STORMS.values()) {
            Vec3 foot = storm.was.m_82549_(storm.is.m_82546_(storm.was).m_82490_(partial));
            if (far(foot, cam)) {
                continue;
            }
            double age = clock - storm.born + partial;
            double lit = storm.lit < 0 ? 0.0 : Math.min(1.0, (clock - storm.lit + partial) / 6.0);
            WyrmArt.cyclone(SINK, foot.f_82479_ - cx, foot.f_82480_ - cy, foot.f_82481_ - cz, age, UoRules.windShare(age, storm.until - clock - partial), lit, storm.dust,
                storm.seed);
        }
        for (Map.Entry<Integer, Ember> each : EMBERS.entrySet()) {
            Ember e = each.getValue();
            double age = clock - e.born - e.delay + partial;
            if (age < 0.0) {
                continue;
            }
            Vec3 now = e.at(age);
            if (far(now, cam)) {
                continue;
            }
            Vec3 v = now.m_82546_(e.at(Math.max(0.0, age - 1.0)));
            WyrmArt.comet(SINK, now.f_82479_ - cx, now.f_82480_ - cy, now.f_82481_ - cz, v.f_82479_, v.f_82480_ + 1.0E-3, v.f_82481_, 0.55, age, age * 1.2, each.getKey());
        }
        // Pyrrhax the Red Dragon breathes the dragon fruit's own fire, from its fire socket: ahead of it on the ground, poured down
        // from the air (looked for only while a boss is loaded)
        List<com.hexhaki.piece.npc.RedDragon> dragons = com.hexhaki.piece.client.boss.BossWatch.none() ? List.of()
            : level.m_6443_(com.hexhaki.piece.npc.RedDragon.class,
                new net.minecraft.world.phys.AABB(cx - FAR, cy - FAR, cz - FAR, cx + FAR, cy + FAR, cz + FAR), d -> d.m_6084_());
        for (com.hexhaki.piece.npc.RedDragon dragon : dragons) {
            double[] b = dragon.breath(partial);
            if (b == null) {
                continue;
            }
            BOSS_AIM.set(dragon, cam, partial, b[2] > 0.0);
            WyrmArt.breath(SINK, BOSS_AIM, b[0], b[1], b[2] > 0.0 ? com.hexhaki.piece.boss.BossRules.SKY_BREATH_LENGTH
                : com.hexhaki.piece.boss.BossRules.BREATH_LENGTH, false, dragon.m_19879_());
        }
        for (Map.Entry<Integer, Breath> e : BREATHS.entrySet()) {
            if (!(level.m_6815_(e.getKey()) instanceof Player player) || far(player.m_20182_(), cam)) {
                continue;
            }
            Breath breath = e.getValue();
            AIM.set(player, cam, partial);
            double on = clock - breath.start + partial;
            double off = breath.stop >= 0 && clock >= breath.stop ? clock - breath.stop + partial : -1.0;
            WyrmArt.breath(SINK, AIM, on, off, breath.range, breath.stopped, e.getKey());
        }
        for (Map.Entry<Integer, Long> e : CHARGES.entrySet()) {
            if (!(level.m_6815_(e.getKey()) instanceof Player player) || far(player.m_20182_(), cam)) {
                continue;
            }
            AIM.set(player, cam, partial);
            double age = clock - e.getValue() + partial;
            UoFire.orb(SINK, AIM, age, Math.min(1.0, age / 60.0), e.getKey());
        }
        for (Map.Entry<Integer, FireBeam> e : BEAMS.entrySet()) {
            if (!(level.m_6815_(e.getKey()) instanceof Player player) || far(player.m_20182_(), cam)) {
                continue;
            }
            FireBeam beam = e.getValue();
            double age = clock - beam.born + partial;
            if (beam.dragon) {
                AIM.set(player, cam, partial);
            } else {
                AIM.human(player, cam, partial, beam.length);
            }
            if (beam.way != null) {
                AIM.fixed(beam.way);
            }
            // as far as the first block on its way (as the server burns it)
            double reach = beam.length;
            Vec3 from = new Vec3(AIM.now[0], AIM.now[1], AIM.now[2]);
            Vec3 way = new Vec3(AIM.now[3], AIM.now[4], AIM.now[5]);
            BlockHitResult wall = Hulls.clip(level, from, from.m_82549_(way.m_82490_(beam.length)), player);
            if (wall.m_6662_() == HitResult.Type.BLOCK) {
                reach = Math.max(2.0, wall.m_82450_().m_82554_(from));
            }
            WyrmArt.beam(SINK, AIM, age, beam.life, beam.width, reach, e.getKey());
        }
        for (Map.Entry<Integer, Long> e : BITES.entrySet()) {
            if (!(level.m_6815_(e.getKey()) instanceof Player player) || far(player.m_20182_(), cam)) {
                continue;
            }
            AIM.set(player, cam, partial);
            if (aimed(player, mouthWay(player, partial), partial, UoRules.BITE_SEEN)[5] <= 0.0) {
                AIM.fixed(player.m_20252_(partial)); // nobody under the crosshair: it lunges along the look (UoMoves.bite)
            }
            double t = clock - e.getValue() + partial;
            double x = AIM.now[0] - cx;
            double y = AIM.now[1] - cy;
            double z = AIM.now[2] - cz;
            WyrmArt.lunge(SINK, x, y, z, AIM.now[3], AIM.now[4], AIM.now[5], 1.5, t / (UoRules.BITE_SHUT + 1.0), e.getKey());
            WyrmArt.snap(SINK, x + AIM.now[3] * 1.2, y + AIM.now[4] * 1.2, z + AIM.now[5] * 1.2, AIM.now[3], AIM.now[4], AIM.now[5], 2.6, t - UoRules.BITE_SHUT, e.getKey());
        }
    }

    /** One burst, {@code age} ticks into it: the ground broken under it first, then what bursts. */
    private static void bang(Bang bang, double cx, double cy, double cz, double age) {
        double x = bang.at.f_82479_ - cx;
        double y = bang.at.f_82480_ - cy;
        double z = bang.at.f_82481_ - cz;
        if (bang.lie != null) {
            QuakeArt.blow(SINK, x, y + bang.floor, z, brokenBy(bang.kind, bang.radius), bang.kind == S2CUoFx.BOMB ? 1.0 : 0.6, age, bang.seed, bang.lie.heights(),
                bang.lie.colours());
        }
        switch (bang.kind) {
            case S2CUoFx.BOMB -> WyrmArt.bomb(SINK, x, y, z, bang.radius, age, bang.fires, bang.seed);
            case S2CUoFx.AIR -> {
                Vec3 d = bang.dir.m_82556_() < 1.0E-6 ? new Vec3(0, 1, 0) : bang.dir.m_82541_();
                WyrmArt.gust(SINK, x, y, z, d.f_82479_, d.f_82480_, d.f_82481_, bang.radius, age, bang.seed);
            }
            case S2CUoFx.WHIRL -> WyrmArt.gust(SINK, x, y + 1.0, z, 0.0, 1.0, 0.0, bang.radius * 0.7, age, bang.seed);
            case S2CUoFx.TORNADO -> WyrmArt.unwound(SINK, x, y, z, bang.radius, age, bang.dir.f_82479_, bang.seed);
            default -> {
                boolean low = !Double.isNaN(bang.floor) && bang.floor > -1.2;
                WyrmArt.blast(SINK, x, low ? y + bang.floor + 0.1 : y, z, bang.radius * FIRE_SIZE, age, low, bang.seed);
            }
        }
    }

    /** A dragon's aim for UoFire, eye-centred: now (as the renderer last drew the mouth), or off its track for a while ago. */
    static final class Aimer implements UoFire.Aim {
        double[] now = new double[9];
        Track track;
        double cx;
        double cy;
        double cz;
        float partial;

        void set(Player player, Vec3 cam, float partial) {
            double[] m = mouthWay(player, partial);
            double[] aim = aimed(player, m, partial, 35.0);
            this.now[0] = m[0];
            this.now[1] = m[1];
            this.now[2] = m[2];
            this.now[3] = aim[0];
            this.now[4] = aim[1];
            this.now[5] = aim[2];
            this.now[6] = m[3];
            this.now[7] = m[4];
            this.now[8] = m[5];
            this.track = TRACKS.get(player.m_19879_());
            this.cx = cam.f_82479_;
            this.cy = cam.f_82480_;
            this.cz = cam.f_82481_;
            this.partial = partial;
        }

        @Override
        public void at(double ago, double[] out) {
            // ago, counted from this frame: the track's sample k ticks back is (k + partial) ago
            double back = ago - this.partial;
            if (this.track == null || back <= 0.0 || this.track.last < 0) {
                System.arraycopy(this.now, 0, out, 0, 9);
            } else {
                int k0 = (int) Math.floor(back);
                double f = back - k0;
                int k1 = k0 + 1;
                int span = (int) Math.min(TRACK - 1, this.track.last - this.track.first);
                k0 = Math.min(k0, span);
                k1 = Math.min(k1, span);
                int o0 = Math.floorMod(this.track.last - k0, TRACK) * 9;
                int o1 = Math.floorMod(this.track.last - k1, TRACK) * 9;
                for (int i = 0; i < 9; i++) {
                    out[i] = this.track.at[o0 + i] + (this.track.at[o1 + i] - this.track.at[o0 + i]) * f;
                }
                // the newest sample blends into now, so the stream never jumps at the mouth
                if (k0 == 0) {
                    for (int i = 0; i < 9; i++) {
                        out[i] = this.now[i] + (out[i] - this.now[i]) * Math.min(1.0, back);
                    }
                }
            }
            out[0] -= this.cx;
            out[1] -= this.cy;
            out[2] -= this.cz;
            normal(out, 3);
            normal(out, 6);
        }

        /** Along {@code way}, whatever the mouth and the look do: a beam let go keeps its aim. */
        void fixed(Vec3 way) {
            this.now[3] = way.f_82479_;
            this.now[4] = way.f_82480_;
            this.now[5] = way.f_82481_;
            this.track = null;
        }

        /** The human form's beam: from its mouth (first person: under the middle of the view), onto the crosshair, straight. */
        void human(Player player, Vec3 cam, float partial, double range) {
            double[] m = humanMouth(player, partial);
            double[] aim = aimed(player, m, partial, range);
            System.arraycopy(m, 0, this.now, 0, 3);
            this.now[3] = aim[0];
            this.now[4] = aim[1];
            this.now[5] = aim[2];
            this.now[6] = aim[0];
            this.now[7] = aim[1];
            this.now[8] = aim[2];
            this.track = null;
            this.cx = cam.f_82479_;
            this.cy = cam.f_82480_;
            this.cz = cam.f_82481_;
            this.partial = partial;
        }

        static void normal(double[] v, int o) {
            double l = Math.sqrt(v[o] * v[o] + v[o + 1] * v[o + 1] + v[o + 2] * v[o + 2]);
            if (l > 1.0E-9) {
                v[o] /= l;
                v[o + 1] /= l;
                v[o + 2] /= l;
            }
        }
    }

    static final Aimer AIM = new Aimer();

    /** Pyrrhax's breath's aim: out of its fire socket along its head's way (from the air, poured down at the ground). */
    static final class BossAim implements UoFire.Aim {
        final double[] now = new double[9];
        double cx;
        double cy;
        double cz;

        void set(com.hexhaki.piece.npc.RedDragon dragon, Vec3 cam, float partial, boolean air) {
            double[] socket = dragon.boneNow("fire_socket", partial);
            double[] head = dragon.boneNow("head", partial);
            float yaw = dragon.f_19859_ + (float) com.hexhaki.piece.npc.RedDragon.wrap(dragon.m_146908_() - dragon.f_19859_) * partial;
            double[] at = new double[3];
            double[] way = new double[3];
            com.hexhaki.piece.beast.BeastBody.world(socket[0], socket[1], socket[2], yaw, 0.0, at);
            com.hexhaki.piece.beast.BeastBody.world(socket[0] - head[0], socket[1] - head[1], socket[2] - head[2], yaw, 0.0, way);
            Aimer.normal(way, 0);
            double x = dragon.f_19790_ + (dragon.m_20185_() - dragon.f_19790_) * partial;
            double y = dragon.f_19791_ + (dragon.m_20186_() - dragon.f_19791_) * partial;
            double z = dragon.f_19792_ + (dragon.m_20189_() - dragon.f_19792_) * partial;
            this.now[0] = x + at[0];
            this.now[1] = y + at[1];
            this.now[2] = z + at[2];
            // its flame goes from its fire socket toward its foe (npc/RedDragon's mark: the server burns the same line), from its hover too;
            // its head stays where its own clips hold it
            double[] aim = {way[0], way[1], way[2]};
            if (dragon.reach() > 0.0) {
                net.minecraft.world.phys.Vec3 to = dragon.markWorld(partial);
                aim = new double[] {to.f_82479_ - this.now[0], to.f_82480_ - this.now[1], to.f_82481_ - this.now[2]};
            }
            Aimer.normal(aim, 0);
            System.arraycopy(aim, 0, this.now, 3, 3);
            System.arraycopy(way, 0, this.now, 6, 3);
            this.cx = cam.f_82479_;
            this.cy = cam.f_82480_;
            this.cz = cam.f_82481_;
        }

        @Override
        public void at(double ago, double[] out) {
            System.arraycopy(this.now, 0, out, 0, 9);
            out[0] -= this.cx;
            out[1] -= this.cy;
            out[2] -= this.cz;
        }
    }

    static final BossAim BOSS_AIM = new BossAim();

    // ------------------------------------------------------------------------------------------------------ Photon

    /** A glowing spark (Photon, bloomed). */
    static void spark(Vec3 at, Vec3 v, int argb, int life) {
        if (PieceFx.near(at, 64.0)) {
            PieceFx.at(PieceFx.SPARK, true, life, at).velocity(v).colors(argb, argb & 0x00FFFFFF).size(0.16, 0.02).drag(0.86).fall(0.02)
                .bloom(life).spawn();
        }
    }

    /** A glowing ember drifting up and out (Photon, bloomed): yellow-white going to red. */
    static void ember(Vec3 at, Vec3 v, int life) {
        if (PieceFx.near(at, 64.0)) {
            PieceFx.at(PieceFx.EMBER, true, life, at).velocity(v).colors(0xFFFFE9A0, 0x00FF4A14).size(0.18, 0.04).drag(0.93).fall(-0.006)
                .wander(0.02).bloom(life).spawn();
        }
    }

    static double r(double spread) {
        return (RANDOM.nextDouble() * 2.0 - 1.0) * spread;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        SHOTS.clear();
        STORMS.clear();
        EMBERS.clear();
        BANGS.clear();
        HELD.clear();
        FLAMES.clear();
        CHARGES.clear();
        BITES.clear();
        BREATHS.clear();
        TRACKS.clear();
        BEAMS.clear();
    }
}
