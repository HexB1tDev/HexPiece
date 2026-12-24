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
package com.hexhaki.piece.client.cosy;

import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.C2SStars;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2COwnStars;
import com.hexhaki.piece.network.S2CStars;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyScene.Act;
import com.hexhaki.piece.stars.OwnStars;
import com.hexhaki.piece.stars.StarFigure;
import com.hexhaki.piece.stars.StarGame;
import com.hexhaki.piece.stars.StarSky;
import com.hexhaki.piece.ui.CosyHudView;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The player's own night under the stars (server/StarServer runs it; {@link CosyFx} has the two of them on their quilt): where they look,
 * at the sky or at the partner beside them; the hand that draws from star to star as the look goes over them; the sky itself
 * (stars/StarSky). The night's game runs here as well so that a star answers the moment the hand is on it, and the server's word puts it
 * right. The figure a couple has named is in their sky on every clear night after.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class StarFx {
    /** How far to either side of ahead one looks, and how far down and up (degrees). */
    static final double ROUND = 82.0;
    static final double LOW = 2.0;
    static final double HIGH = 84.0;
    /** The figures are drawn so near (blocks) that nothing but the partner is before them; the sky itself behind everything. */
    static final double NEAR = 3.4;
    /** Ticks a star joined here stands before the server's word replaces it. */
    static final int GUESS = 16;
    /** Where the couple's own figure is at midnight (degrees round, and up). */
    static final double OWN_YAW = 205.0;
    static final double OWN_UP = 58.0;

    private static StarGame game;
    private static final StarSky.State SKY = new StarSky.State();
    private static OwnStars own = OwnStars.NONE;
    /** Whether the sky is what one looks at (else the partner), and how much of the view it has. */
    private static boolean skyward;
    private static double turned;
    private static double turnedBefore;
    private static double yaw;
    private static double up;
    private static boolean drawing;
    private static int guess;
    private static int clock;

    private StarFx() {
    }

    // ------------------------------------------------------------------------------------------------------ the server's word

    public static void accept(S2COwnStars m) {
        own = m.stars();
    }

    public static void accept(S2CStars m) {
        if (!CosyFx.holds()) {
            return;
        }
        if (game == null || game.seed() != m.seed()) {
            game = new StarGame(m.seed(), m.own());
            guess = 0;
            fresh();
        }
        StarGame.Phase next = StarGame.Phase.byOrdinal(m.phase());
        if (clock < guess && game.index() == m.index() && next == StarGame.Phase.TRACE && (game.phase() == StarGame.Phase.TOLD || game.reached() > m.reached())) {
            return; // the hand is ahead of the word of it
        }
        boolean same = next == game.phase() && m.index() == game.index();
        if (next == StarGame.Phase.DRAW && !same) {
            fresh();
        }
        game.sync(next, same && Math.abs(game.since() - m.since()) <= 6 ? game.since() : m.since(), Math.abs(game.at() - m.at()) <= 6 ? game.at() : m.at(), m.index(),
            m.reached(), m.back(), m.shower(), m.wished());
    }

    private static void fresh() {
        SKY.joined = 0;
        drawing = false;
    }

    // ------------------------------------------------------------------------------------------------------ one's own night

    /** One's own scene begins: under the open sky ({@code sky}) with the look up at it. */
    static void begins(boolean sky) {
        skyward = sky;
        turned = turnedBefore = 0.0;
        yaw = 0.0;
        up = StarSky.UP;
        if (!sky) {
            game = null;
        }
        fresh();
    }

    static void tick(CosyFx.Run run) {
        clock++;
        if (!run.last.sky()) {
            game = null;
            return;
        }
        turnedBefore = turned;
        double to = up(run) ? 1.0 : 0.0;
        turned += Math.max(-0.07, Math.min(0.07, to - turned));
        if (game != null) {
            game.passes();
            if (game.phase() != StarGame.Phase.TRACE && game.phase() != StarGame.Phase.DRAW) {
                drawing = false;
            }
        }
    }

    /** Whether it is the sky one looks at now: a kiss turns the look to the partner while it lasts. */
    static boolean up(CosyFx.Run run) {
        return run.last.sky() && skyward && !((run.act == Act.KISS || run.act == Act.NOSE) && run.gone < 0);
    }

    /** How much of the view the sky has (0: the partner has it). */
    static double sky(float partial) {
        return CosyScene.smooth(turnedBefore + (turned - turnedBefore) * partial);
    }

    static double yaw() {
        return yaw;
    }

    static double pitch() {
        return -up;
    }

    /** The mouse turned the look by so many degrees; what stars it went over, the hand has. */
    static void looks(CosyFx.Run run, double right, double down) {
        double was = yaw;
        double wasUp = up;
        // high up the look goes round faster: as fast as the hand
        yaw = Math.max(-ROUND, Math.min(ROUND, yaw + right / Math.max(0.35, Math.cos(Math.toRadians(up)))));
        up = Math.max(LOW, Math.min(HIGH, up - down));
        if (game == null || !drawing || turned < 0.9) {
            return;
        }
        if (game.phase() == StarGame.Phase.TRACE) {
            int star = StarSky.under(StarSky.figure(game.figure(), game.index()), was, wasUp, yaw, up);
            if (star >= 0) {
                int before = game.index();
                if (game.trace(star)) {
                    guess = clock + GUESS;
                    chime(game.phase() == StarGame.Phase.TOLD ? StarFigure.values().length : game.reached(), game.phase() == StarGame.Phase.TOLD);
                    PieceNetwork.toServer(new C2SStars(C2SStars.TRACE, star));
                    if (game.phase() == StarGame.Phase.TOLD && before == game.index()) {
                        drawing = false;
                    }
                }
            }
        } else if (game.phase() == StarGame.Phase.DRAW) {
            int star = StarSky.under(StarSky.own(game.seed(), true), was, wasUp, yaw, up);
            if (star >= 0 && SKY.joined < OwnStars.MOST && OwnStars.joins(SKY.stroke, SKY.joined, star)) {
                SKY.stroke[SKY.joined++] = (byte) star;
                chime(SKY.joined, false);
                if (SKY.joined == OwnStars.MOST) {
                    let();
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    /** The first key goes down: the hand is on the stars, or another figure is asked for. */
    static void draw(CosyFx.Run run) {
        if (game == null) {
            return;
        }
        if (game.phase() == StarGame.Phase.FREE) {
            PieceNetwork.toServer(new C2SStars(C2SStars.ANOTHER, 0));
        } else if (game.phase() == StarGame.Phase.TRACE || game.phase() == StarGame.Phase.DRAW) {
            drawing = true;
            if (game.phase() == StarGame.Phase.DRAW) {
                SKY.joined = 0;
            }
            looks(run, 0.0, 0.0);
        }
    }

    /** The hand lets go: a figure of their own is done, if it is one. */
    static void let() {
        if (!drawing) {
            return;
        }
        drawing = false;
        if (game == null || game.phase() != StarGame.Phase.DRAW) {
            return;
        }
        byte[] path = java.util.Arrays.copyOf(SKY.stroke, SKY.joined);
        if (OwnStars.drawn(path)) {
            PieceNetwork.toServer(new C2SStars(C2SStars.DRAWN, 0, path));
            chime(StarFigure.values().length, true);
        } else {
            SKY.joined = 0;
        }
    }

    static void wish() {
        int star = game == null ? -1 : game.wishing();
        if (star >= 0) {
            PieceNetwork.toServer(new C2SStars(C2SStars.WISH, star));
            chime(4, true);
        }
    }

    /** From the sky to the partner, or back. */
    static void turns(boolean toSky) {
        let();
        skyward = toSky;
        if (!toSky) {
            PieceNetwork.toServer(new C2SStars(C2SStars.LOOK, 0));
        }
    }

    static boolean skyward() {
        return skyward;
    }

    private static final int[] SCALE = {0, 2, 4, 7, 9, 12, 14, 16, 19, 21, 24};

    /** A bell for the {@code n}th star joined, each higher than the last; {@code whole}: the chord of a figure done. */
    private static void chime(int n, boolean whole) {
        for (int i = 0; i < (whole ? 3 : 1); i++) {
            int note = SCALE[Math.max(0, Math.min(SCALE.length - 1, whole ? i * 2 + 2 : n - 1))];
            sound(whole ? "block.note_block.bell" : "block.note_block.chime", whole ? 0.35F : 0.5F, (float) (0.63 * Math.pow(2.0, note / 12.0)));
        }
    }

    private static void sound(String id, float loud, float pitch) {
        Minecraft minecraft = Minecraft.m_91087_();
        SoundEvent sound = net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.m_214293_("minecraft", id));
        if (sound != null && minecraft.f_91073_ != null && minecraft.f_91074_ != null) {
            minecraft.f_91073_.m_7785_(minecraft.f_91074_.m_20185_(), minecraft.f_91074_.m_20186_() + 1.0, minecraft.f_91074_.m_20189_(), sound, SoundSource.PLAYERS, loud,
                Math.min(2.0F, pitch), false);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the screen

    static void hud(CosyHudView.State hud, boolean inside, float partial) {
        hud.sky = game != null;
        hud.draws = hud.another = hud.wish = hud.drawing = false;
        hud.hand = 0.0;
        hud.titleFor = -1.0;
        if (game == null) {
            return;
        }
        StarGame.Phase phase = game.phase();
        hud.draws = inside && (phase == StarGame.Phase.TRACE || phase == StarGame.Phase.DRAW);
        hud.another = phase == StarGame.Phase.FREE;
        hud.wish = game.wishing() >= 0;
        hud.drawing = drawing;
        hud.hand = hud.draws ? sky(partial) : 0.0;
        boolean ours = (phase == StarGame.Phase.NAMED || phase == StarGame.Phase.REMEMBER) && own.there();
        if (ours || phase == StarGame.Phase.TOLD) {
            hud.title = ours ? own.name() : game.figure().title;
            hud.below = ours ? hud.name.isEmpty() ? "" : "yours and " + hud.name + "'s" : game.index() < StarGame.ROUNDS ? game.index() + 1 + " of " + StarGame.ROUNDS : "";
            hud.titleFor = game.since() + partial;
        }
    }

    // ------------------------------------------------------------------------------------------------------ the sky

    /** What is up there, drawn about the eyes: its x to the right, y up and z ahead turned into the world's ways. */
    private static final class Ink implements FireMesh.Sink {
        Matrix4f matrix;
        VertexConsumer buffer;
        /** Right and ahead on the level, and how far the whole of it has turned about the world's own z (radians). */
        double rx;
        double rz;
        double ax;
        double az;
        double cos = 1.0;
        double sin;
        private final double[] at = new double[12];

        /** Ahead is ({@code x}, {@code z}) in the world, and right is right of it (the other way about, every figure would be its mirror image). */
        void ahead(double x, double z) {
            this.ax = x;
            this.az = z;
            this.rx = -z;
            this.rz = x;
        }

        @Override
        public void quad(double[] xyz, int[] argb) {
            for (int i = 0; i < 4; i++) {
                double x = xyz[i * 3] * this.rx + xyz[i * 3 + 2] * this.ax;
                double y = xyz[i * 3 + 1];
                this.at[i * 3] = x * this.cos - y * this.sin;
                this.at[i * 3 + 1] = x * this.sin + y * this.cos;
                this.at[i * 3 + 2] = xyz[i * 3] * this.rz + xyz[i * 3 + 2] * this.az;
            }
            if (Glow.take(this.matrix, this.at, argb)) {
                return;
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) this.at[k * 3], (float) this.at[k * 3 + 1], (float) this.at[k * 3 + 2])
                    .m_85950_((c >>> 16 & 255) / 255.0F, (c >>> 8 & 255) / 255.0F, (c & 255) / 255.0F, (c >>> 24 & 255) / 255.0F).m_5752_();
            }
        }
    }

    private static final Ink INK = new Ink();

    /** Behind everything of the world, before the end of what the game draws. */
    private static double deep(Minecraft minecraft) {
        return minecraft.f_91066_.m_193772_() * 16 * 2.6;
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || level == null) {
            return;
        }
        CosyFx.Run run = CosyFx.own();
        boolean here = run != null && run.last.sky() && game != null;
        float partial = event.getPartialTick();
        if (!here && (!own.there() || run != null || level.m_46472_() != Level.f_46428_)) {
            return;
        }
        double lit = here ? 1.0 : 1.5 * level.m_104811_(partial) * (1.0 - level.m_46722_(partial));
        if (lit < 0.03) {
            return;
        }
        RenderType type = RenderType.m_269166_();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        INK.matrix = event.getPoseStack().m_85850_().m_252922_();
        INK.buffer = buffers.m_6299_(type);
        if (here) {
            if (!CosyFx.inside(run)) {
                buffers.m_109912_(type);
                return;
            }
            double[] a = run.axes;
            double n = Math.max(1.0E-6, Math.hypot(a[6], a[8]));
            INK.ahead(-a[6] / n, -a[8] / n);
            INK.cos = 1.0;
            INK.sin = 0.0;
            SKY.game = game;
            SKY.partial = partial;
            SKY.shown = Math.min(1.0, (game.at() + partial) / 60.0);
            SKY.yaw = yaw;
            SKY.up = up;
            SKY.drawing = drawing;
            SKY.own = own;
            SKY.layout = game.seed();
            SKY.time = game.at() + partial;
            StarSky.draw(INK, SKY, deep(minecraft), NEAR);
        } else {
            // up in the east as it gets dark, down in the west before the day, as all of them
            double a = (level.m_46942_(partial) - 0.5) * Math.PI * 2.0;
            INK.ahead(0.0, 1.0);
            INK.cos = Math.cos(a);
            INK.sin = Math.sin(a);
            StarSky.own(INK, own, OWN_YAW, OWN_UP, Math.min(0.62, lit), deep(minecraft), level.m_46467_() % 24000L + partial);
        }
        buffers.m_109912_(type);
        INK.buffer = null;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        game = null;
        own = OwnStars.NONE;
        fresh();
    }
}
