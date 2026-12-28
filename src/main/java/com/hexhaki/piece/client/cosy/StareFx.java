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

import com.hexhaki.piece.client.AbilityHud;
import com.hexhaki.piece.client.PieceClient;
import com.hexhaki.piece.client.PieceKeys;
import com.hexhaki.piece.client.dragon.DragonCamera;
import com.hexhaki.piece.client.family.FamilyClient;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.npc.CosyLook;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.cosy.CosyBody;
import com.hexhaki.piece.cosy.CosyJewels;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.cosy.DanceView;
import com.hexhaki.piece.cosy.StareArt;
import com.hexhaki.piece.cosy.StareFace;
import com.hexhaki.piece.cosy.StareScene;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.C2SStare;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CStare;
import com.hexhaki.piece.network.S2CStareWord;
import com.hexhaki.piece.npc.Blinks;
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.npc.SeaNames;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.server.FamilyServer;
import com.hexhaki.piece.stare.StareGame;
import com.hexhaki.piece.stare.StareMoment;
import com.hexhaki.piece.stare.StareTrick;
import com.hexhaki.piece.ui.StareHudView;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The staring contests around one (server/StareServer): the two bodies of each drawn from cosy/StareScene in place of their own, cross-legged
 * face to face, with what the partner's face does (cosy/StareFace) and what flies between them (cosy/StareArt). One's own is seen out of
 * one's own eyes, which drift off by themselves and are held on the partner's with the mouse; it is played here ({@link StareGame}), and what
 * was done in every tick of it goes to the server, which plays the same (network/C2SStare). The ability keys are the answers and the tricks
 * (ui/StareHudView).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class StareFx {
    static final double SEEN = 96.0;
    /** The server's word not heard for so long: over (ticks); one's own, played here, waits out a server that hangs. */
    static final int LOST = 70;
    static final int OWN_LOST = 600;
    /** The stop key is held so long (ticks). */
    static final int STOPS = 14;
    /** The server is told at least so often what was done (ticks). */
    static final int TOLD = 4;
    /** How much of the mouse's turn the eyes make, and how far off they can get (degrees). */
    static final double MOUSE = 0.35;
    static final double FARTHEST = 13.0;
    /** From beside them the mouse turns the view instead, and the look holds itself, not quite as well (tenths of a degree). */
    static final int BESIDE = 45;
    /** How fast the look drifts off by itself (degrees a tick): at first, late in a round, with no nerve left, while they try something. */
    static final double DRIFTS = 0.09;
    static final double LATE = 0.10;
    static final double WEARY = 0.12;
    static final double TRIED = 0.10;
    /** From beside them, the view goes round at this distance (blocks), this high. */
    static final double OFF = 2.9;
    static final double HIGH = 0.62;

    private static final ResourceLocation WHITE = ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png");
    private static final String OVERLAY = "hexpiece_stare";

    /** One contest. */
    static final class Run {
        final int player;
        final int npc;
        final float start;
        final long seed;
        final long born;
        long heard;
        /** One's own is played here; everybody else's is as the server says. */
        StareGame game;
        StareMoment moment = new StareMoment();
        final double[] c = new double[CosyScene.CHANNELS];
        final double[] legs = new double[CosyStand.LEGS];
        final double[] axes = new double[9];
        /** ... stood up for what flies about: right, up, back toward the player. */
        final double[] air = new double[9];
        final double[] at = new double[3];

        Run(S2CStare m, long now) {
            this.player = m.player();
            this.npc = m.npc();
            this.start = m.start();
            this.seed = m.seed();
            this.born = now;
            double a = Math.toRadians(m.start());
            double[] right = {-Math.cos(a), 0.0, -Math.sin(a)};
            double[] ahead = {-Math.sin(a), 0.0, Math.cos(a)};
            for (int i = 0; i < 3; i++) {
                this.axes[i] = right[i];
                this.axes[3 + i] = ahead[i];
                this.air[i] = right[i];
                this.air[6 + i] = -ahead[i];
            }
            this.axes[7] = 1.0;
            this.air[4] = 1.0;
        }

        int look() {
            return (int) (this.seed & 0x7FFFFFFF);
        }
    }

    /** By the players' ids. */
    private static final Map<Integer, Run> RUNS = new HashMap<>();
    private static final SceneInk INK = new SceneInk();
    private static final StareHudView.State HUD = new StareHudView.State();
    private static final java.util.Random WANDERS = new java.util.Random();
    private static long clock;
    private static Run mine;
    private static float yaw;
    private static float pitch;
    /** How far the look is off their eyes, right and down (degrees), now and a tick ago; from beside them, the view's own turn. */
    private static double offX;
    private static double offY;
    private static double wasX;
    private static double wasY;
    private static double way;
    private static float lookYaw;
    private static float lookPitch;
    /** The keys pressed and not yet played, a tick each; what was done and not yet told. */
    private static final ArrayDeque<Integer> PRESSED = new ArrayDeque<>();
    private static byte[] off = new byte[C2SStare.MOST];
    private static byte[] key = new byte[C2SStare.MOST];
    private static int done;
    private static int leaving;
    /** The view chosen before it: a contest begins out of the player's own eyes, and the other comes back after it. */
    private static CameraType chosen;
    private static long saidAt = -1000;
    private static long popAt = -1000;

    private StareFx() {
    }

    static Run own() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self == null || RUNS.isEmpty() ? null : RUNS.get(self.m_19879_());
    }

    /** Whether one is in the middle of a contest: the body is the scene's (client/BodyLock). */
    public static boolean holds() {
        return own() != null;
    }

    private static boolean inside() {
        return Minecraft.m_91087_().f_91066_.m_92176_() == CameraType.FIRST_PERSON;
    }

    // ------------------------------------------------------------------------------------------------------ the server's word

    public static void accept(S2CStare m) {
        if (!m.on()) {
            RUNS.remove(m.player());
            return;
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        Run run = RUNS.get(m.player());
        if (run == null || run.npc != m.npc() || run.seed != m.seed()) {
            run = new Run(m, clock);
            RUNS.put(run.player, run);
            if (self != null && self.m_19879_() == m.player()) {
                SeaTalk.Temper[] all = SeaTalk.Temper.values();
                run.game = new StareGame(all[Math.floorMod(m.temper(), all.length)], m.seed());
                HUD.said = "";
            }
        }
        run.heard = clock;
        if (run.game == null) {
            run.moment = m.moment(); // (one's own is ahead of it)
        }
    }

    public static void accept(S2CStareWord m) {
        HUD.said = m.said();
        saidAt = clock;
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level != null && minecraft.m_91104_()) {
            return;
        }
        clock++;
        if (level == null) {
            RUNS.clear();
        }
        if (RUNS.isEmpty()) {
            mine = null;
            back(minecraft);
            return;
        }
        RUNS.values().removeIf(run -> clock - run.heard > (run.game == null ? LOST : OWN_LOST) || level.m_6815_(run.player) == null);
        Run own = own();
        if (own != mine) {
            mine = own;
            if (own != null) {
                begins(minecraft, own);
            } else {
                back(minecraft);
            }
        }
        for (Run run : RUNS.values()) {
            if (run.game == null) {
                run.moment.tick();
            }
        }
        if (own != null && own.game != null) {
            plays(minecraft, own);
        }
    }

    /** A tick of one's own. */
    private static void plays(Minecraft minecraft, Run own) {
        StareGame game = own.game;
        if (game.phase() == StareGame.Phase.OVER) {
            return; // (the server's word of it is on its way)
        }
        drifts(own.moment);
        int pressed = PRESSED.isEmpty() ? -1 : PRESSED.poll();
        if (leaving > 0 && (++leaving > STOPS || game.phase() == StareGame.Phase.AGAIN)) {
            leaving = 0;
            pressed = StareGame.STOP;
        }
        int strays = inside() ? (int) Math.min(StareGame.FAR, Math.round(Math.hypot(offX, offY) * 10.0)) : BESIDE;
        int counts = game.counts();
        game.tick(strays, pressed);
        off[done] = (byte) strays;
        key[done] = (byte) pressed;
        if (++done >= TOLD || pressed >= 0 || game.phase() == StareGame.Phase.OVER) {
            PieceNetwork.toServer(new C2SStare(java.util.Arrays.copyOf(off, done), java.util.Arrays.copyOf(key, done)));
            done = 0;
        }
        if (counts != game.counts() && (counts == 45 || counts == 30 || counts == 15)) {
            sound(minecraft, "block.note_block.hat", 0.7F, 1.0F);
        }
        for (StareGame.Event what : game.events()) {
            came(minecraft, own, what);
        }
        game.moment(own.moment);
    }

    /** The eyes wander off: further the longer it goes, the wearier they are, and when the partner tries something. */
    private static void drifts(StareMoment m) {
        wasX = offX;
        wasY = offY;
        if (m.phase != StareGame.Phase.STARE || !inside()) {
            offX *= 0.86;
            offY *= 0.86;
            return;
        }
        way += (WANDERS.nextDouble() - 0.5) * 0.7;
        double speed = DRIFTS + LATE * Math.min(1.0, m.since / 500.0) + WEARY * (1.0 - m.nerve) + (m.theirs != StareTrick.NONE && m.answer <= 0 ? TRIED : 0.0);
        offX += Math.cos(way) * speed;
        offY += Math.sin(way) * speed * 0.75;
        keeps();
    }

    private static void keeps() {
        double far = Math.hypot(offX, offY);
        if (far > FARTHEST) {
            offX *= FARTHEST / far;
            offY *= FARTHEST / far;
        }
    }

    /** What has come of one's own game. */
    private static void came(Minecraft minecraft, Run own, StareGame.Event what) {
        String pop = StareHudView.pop(what);
        if (!pop.isEmpty()) {
            HUD.pop = pop;
            HUD.popInk = StareHudView.popInk(what);
            popAt = clock;
        }
        switch (what) {
            case GO -> {
                offX = 0.0;
                offY = 0.0;
                PRESSED.clear();
                sound(minecraft, "block.note_block.bell", 0.7F, 1.0F);
            }
            case TRIES -> {
                if (own.game.theirs() == StareTrick.BREEZE) {
                    sound(minecraft, "entity.player.breath", 0.9F, 1.2F);
                }
            }
            case HELD, SHARP -> sound(minecraft, "block.note_block.chime", 0.5F, what == StareGame.Event.SHARP ? 1.7F : 1.3F);
            case WRONG, MISSED -> sound(minecraft, "block.note_block.bass", 0.8F, 0.7F);
            case SOFT, GOTCHA -> sound(minecraft, "block.note_block.pling", 0.6F, what == StareGame.Event.GOTCHA ? 1.8F : 1.4F);
            case WAVERS -> sound(minecraft, "block.note_block.pling", 0.35F, 0.9F);
            case THEY_BLINK -> sound(minecraft, "block.note_block.bell", 0.8F, 1.6F);
            case I_BLINK -> sound(minecraft, "block.note_block.didgeridoo", 0.8F, 0.8F);
            default -> {
            }
        }
    }

    private static void sound(Minecraft minecraft, String name, float loud, float high) {
        SoundEvent sound = net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.m_214293_("minecraft", name));
        LocalPlayer self = minecraft.f_91074_;
        if (sound != null && self != null && minecraft.f_91073_ != null) {
            minecraft.f_91073_.m_7785_(self.m_20185_(), self.m_20186_() + 1.0, self.m_20189_(), sound, SoundSource.PLAYERS, loud, high, false);
        }
    }

    /** One's own begins: every key let go, the look straight into their eyes. */
    private static void begins(Minecraft minecraft, Run own) {
        offX = 0.0;
        offY = 0.0;
        wasX = 0.0;
        wasY = 0.0;
        lookYaw = 0.0F;
        lookPitch = 0.0F;
        yaw = minecraft.f_91074_.m_146908_();
        pitch = minecraft.f_91074_.m_146909_();
        PRESSED.clear();
        done = 0;
        leaving = 0;
        if (chosen == null) {
            chosen = minecraft.f_91066_.m_92176_();
        }
        minecraft.f_91066_.m_92157_(CameraType.FIRST_PERSON);
        way = WANDERS.nextDouble() * Math.PI * 2.0;
        HUD.pop = "";
        popAt = clock - 1000;
        LivingEntity npc = minecraft.f_91073_.m_6815_(own.npc) instanceof LivingEntity body ? body : null;
        HUD.name = npc == null ? "" : SeaNames.given(npc.m_20148_().hashCode(), FamilyServer.female(npc));
    }

    /** The view as it was chosen before it. */
    private static void back(Minecraft minecraft) {
        if (chosen != null) {
            minecraft.f_91066_.m_92157_(chosen);
            chosen = null;
        }
    }

    /** The mouse holds the look on their eyes; from beside the two of them it turns the view about them. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void frame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START || mine == null || !holds()) {
            return;
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        double right = Math.IEEEremainder(self.m_146908_() - yaw, 360.0);
        double down = self.m_146909_() - pitch;
        if (inside()) {
            double x = offX;
            double y = offY;
            offX += right * MOUSE;
            offY += down * MOUSE;
            keeps();
            wasX += offX - x;
            wasY += offY - y;
        } else {
            lookYaw = (float) Math.IEEEremainder(lookYaw + right, 360.0);
            lookPitch = Math.max(-8.0F, Math.min(60.0F, lookPitch + (float) down));
        }
        pitch = 0.0F; // (kept off the ends of the look, where the mouse would stop)
        self.m_146922_(yaw);
        self.f_19859_ = yaw;
        self.m_146926_(pitch);
        self.f_19860_ = pitch;
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    private static KeyMapping[] keys() {
        return new KeyMapping[] {PieceKeys.SPECIAL_A, PieceKeys.SPECIAL_B, PieceKeys.EXTRA_C, PieceKeys.EXTRA_V, PieceKeys.EXTRA_B, PieceKeys.FRUIT_N, PieceKeys.FRUIT_M};
    }

    @SubscribeEvent
    public static void key(InputEvent.Key event) {
        Run own = own();
        if (own == null || own.game == null || event.getAction() > 1) {
            return;
        }
        KeyMapping[] keys = keys();
        for (int i = 0; i < keys.length; i++) {
            if (!keys[i].m_90832_(event.getKey(), event.getScanCode())) {
                continue;
            }
            if (i == StareGame.STOP) {
                leaving = event.getAction() == 0 ? 0 : Minecraft.m_91087_().f_91080_ == null ? 1 : leaving;
            } else if (event.getAction() == 1 && Minecraft.m_91087_().f_91080_ == null && PRESSED.size() < 3) {
                PRESSED.add(i);
            }
            return;
        }
    }

    // ------------------------------------------------------------------------------------------------------ the moment

    /** Works out {@code run}'s moment and where it is now; false if either of them is not here to be drawn. */
    static boolean moment(Run run, float partial) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null || !(level.m_6815_(run.npc) instanceof LivingEntity npc) || !(level.m_6815_(run.player) instanceof AbstractClientPlayer player)) {
            return false;
        }
        Vec3 feet = player.m_20318_(partial);
        run.at[0] = feet.f_82479_;
        run.at[1] = feet.f_82480_;
        run.at[2] = feet.f_82481_;
        Build build = CosyLook.build(npc);
        StareScene.at(clock - run.born + partial, run.moment, partial, npc.m_20148_().hashCode(), build.easedWidth(1.0F), build.eased(1.0F), run.c, run.legs);
        return true;
    }

    private static Vec3 place(Run run, double r, double u, double h) {
        double[] a = run.axes;
        return new Vec3(run.at[0] + r * a[0] + u * a[3], run.at[1] + h, run.at[2] + r * a[2] + u * a[5]);
    }

    /** One's own camera now: its place, and yaw, pitch and roll (degrees); null when the view is not the scene's. */
    private static Object[] view(Entity entity, float partial) {
        Run own = own();
        if (own == null || entity == null || entity.m_19879_() != own.player || !moment(own, partial)) {
            return null;
        }
        double[] c = own.c;
        if (inside()) {
            double dr = c[CosyScene.AIM] - c[CosyScene.EYE];
            double du = c[CosyScene.AIM + 1] - c[CosyScene.EYE + 1];
            double dh = c[CosyScene.AIM + 2] - c[CosyScene.EYE + 2];
            // (the frame's right is the player's own: to look there is to turn clockwise)
            double about = own.start + Math.toDegrees(Math.atan2(dr, du)) + wasX + (offX - wasX) * partial;
            double nod = Math.toDegrees(Math.atan2(-dh, Math.hypot(dr, du))) + wasY + (offY - wasY) * partial;
            return new Object[] {place(own, c[CosyScene.EYE], c[CosyScene.EYE + 1], c[CosyScene.EYE + 2]),
                new double[] {about, nod, StareScene.roll(own.moment, partial, clock - own.born + partial)}};
        }
        boolean front = Minecraft.m_91087_().f_91066_.m_92176_() == CameraType.THIRD_PERSON_FRONT;
        double around = Math.toRadians(own.start + (front ? -70.0 : 70.0) + lookYaw);
        double down = Math.toRadians(12.0 + lookPitch);
        Vec3 aim = place(own, 0.0, StareScene.MIDDLE, HIGH);
        Vec3 cam = DragonCamera.shot(entity, aim, aim.m_82520_(Math.sin(around) * Math.cos(down) * OFF, Math.sin(down) * OFF, -Math.cos(around) * Math.cos(down) * OFF));
        Vec3 look = aim.m_82546_(cam);
        return new Object[] {cam, new double[] {Math.toDegrees(Math.atan2(-look.f_82479_, look.f_82481_)),
            Math.toDegrees(Math.atan2(-look.f_82480_, Math.hypot(look.f_82479_, look.f_82481_))), 0.0}};
    }

    /** client/dragon/DragonCamera: one's own camera through the contest, or null. */
    public static Vec3 camera(Entity entity, float partial) {
        Object[] v = view(entity, partial);
        return v == null ? null : (Vec3) v[0];
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Object[] v = view(Minecraft.m_91087_().f_91074_, (float) event.getPartialTick());
        if (v != null) {
            double[] a = (double[]) v[1];
            event.setYaw((float) a[0]);
            event.setPitch((float) a[1]);
            event.setRoll((float) a[2]);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void fov(ViewportEvent.ComputeFov event) {
        Run own = own();
        if (event.usedConfiguredFov() && own != null) {
            event.setFOV(inside() ? StareScene.view(own.moment, (float) event.getPartialTick()) : DanceView.FOV); // framed for it
        }
    }

    // ------------------------------------------------------------------------------------------------------ what gives way to it

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent event) {
        if (holds()) {
            event.setCanceled(true);
        }
    }

    /** The bars are out of the way; the chat and the contest's own stay. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void bars(RenderGuiOverlayEvent.Pre event) {
        if (holds() && event.getOverlay() != VanillaGuiOverlay.CHAT_PANEL.type() && !event.getOverlay().id().m_135815_().equals(OVERLAY)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void player(RenderPlayerEvent.Pre event) {
        Run run = RUNS.isEmpty() ? null : RUNS.get(event.getEntity().m_19879_());
        if (run != null && moment(run, 1.0F)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void partner(RenderLivingEvent.Pre<?, ?> event) {
        if (RUNS.isEmpty()) {
            return;
        }
        for (Run run : RUNS.values()) {
            if (run.npc == event.getEntity().m_19879_() && moment(run, 1.0F)) {
                event.setCanceled(true);
                return;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the scene

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        boolean bodies = event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES;
        Minecraft minecraft = Minecraft.m_91087_();
        if (RUNS.isEmpty() || !bodies && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || minecraft.f_91073_ == null) {
            return;
        }
        float partial = event.getPartialTick();
        Vec3 cam = event.getCamera().m_90583_();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        PoseStack.Pose pose = event.getPoseStack().m_85850_();
        try {
            for (Run run : RUNS.values()) {
                if (!moment(run, partial)) {
                    continue;
                }
                INK.x = run.at[0] - cam.f_82479_;
                INK.y = run.at[1] - cam.f_82480_;
                INK.z = run.at[2] - cam.f_82481_;
                if (INK.x * INK.x + INK.y * INK.y + INK.z * INK.z > SEEN * SEEN) {
                    continue;
                }
                INK.world = true;
                INK.axes = bodies ? run.axes : run.air;
                INK.matrix = pose.m_252922_();
                INK.normal = pose.m_252943_();
                double[] a = INK.axes;
                for (int i = 0; i < 3; i++) {
                    INK.eye[i] = -(INK.x * a[i * 3] + INK.y * a[i * 3 + 1] + INK.z * a[i * 3 + 2]);
                }
                if (bodies) {
                    bodies(minecraft, run, buffers, partial);
                    continue;
                }
                RenderType type = RenderType.m_269166_();
                INK.buffer = buffers.m_6299_(type);
                FireMesh.quality = Math.max(0.35, PieceFx.density());
                StareArt.draw(INK, run.c, run.moment, partial, INK.eye, run.look());
                buffers.m_109912_(type);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "StareFx.stage");
            RUNS.clear();
        }
        INK.buffer = null;
        INK.axes = null;
    }

    private static void bodies(Minecraft minecraft, Run run, MultiBufferSource.BufferSource buffers, float partial) {
        ClientLevel level = minecraft.f_91073_;
        LivingEntity npc = (LivingEntity) level.m_6815_(run.npc);
        AbstractClientPlayer player = (AbstractClientPlayer) level.m_6815_(run.player);
        double[] c = run.c;
        INK.light = minecraft.m_91290_().m_114394_(player, partial);
        ResourceLocation skin = CosyLook.worn(npc);
        if (skin != null) {
            Build build = CosyLook.build(npc);
            RenderType type = RenderType.m_110458_(skin);
            CosyBody.Figure hers = new CosyBody.Figure(build.shoulders(), build.hips(), build.chest(), FamilyClient.swell(npc.m_20148_()), true);
            body(run, CosyScene.HEAD, hers, INK.on(buffers, type, 0xFFFFFF));
            buffers.m_109912_(type);
            DuoFx.swimwear(INK, npc, c, run.legs, hers, buffers);
            // (nobody blinks in the middle of it)
            if (c[CosyScene.SHUT] > 0.5 || run.moment.phase != StareGame.Phase.STARE && Blinks.shut(npc.m_20148_().hashCode(), clock % 100_000 + partial)) {
                type = RenderType.m_110458_(CosyLook.shut(npc));
                CosyBody.head(c, CosyScene.HEAD, INK.on(buffers, type, 0xFFFFFF));
                buffers.m_109912_(type);
            }
            DuoFx.jewels(INK, npc, c, hers, buffers);
        }
        boolean woman = PieceClient.gender(player.m_19879_()).female();
        CosyBody.Figure figure = new CosyBody.Figure(1.0, woman ? 1.08 : 1.0, woman ? 1.0 : 0.0, woman ? FamilyClient.swell(player.m_20148_()) : 0.0,
            woman || player.m_108564_().equals("slim"));
        RenderType type = RenderType.m_110458_(player.m_108560_());
        INK.on(buffers, type, 0xFFFFFF);
        if (player == minecraft.f_91074_ && inside()) {
            CosyBody.own(c, figure, INK); // (their own body is never in their own way)
        } else {
            body(run, CosyScene.ME, figure, INK);
        }
        buffers.m_109912_(type);
        if (player == minecraft.f_91074_ && inside()) {
            int worn = com.hexhaki.piece.client.jewel.JewelLayer.worn(player);
            if (worn != 0) {
                type = RenderType.m_110458_(WHITE);
                INK.on(buffers, type, 0xFFFFFF);
                CosyJewels.own(worn, c, figure, DuoFx.paint(INK));
                buffers.m_109912_(type);
            }
        } else {
            DuoFx.jewels(INK, player, c, figure, false, buffers);
        }
        if (skin != null) {
            type = RenderType.m_110473_(WHITE);
            INK.on(buffers, type, 0xFF5A6E).alpha = 0.42 * c[CosyScene.BLUSH];
            INK.lit = false;
            float[] cheeks = CosyLook.cheeks(npc);
            CosyBody.blush(c, CosyScene.HEAD, cheeks, INK);
            StareFace.draw(c, cheeks, run.moment, partial, clock - run.born + partial, StareFx::paint);
            buffers.m_109912_(type);
        }
    }

    private static final double[] PLAIN = {0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5};

    private static void paint(double[] at, double nx, double ny, double nz, int rgb, double alpha) {
        INK.tint = rgb;
        INK.alpha = alpha;
        INK.quad(at, PLAIN, nx, ny, nz);
    }

    private static void body(Run run, int which, CosyBody.Figure figure, SceneInk ink) {
        CosyBody.torso(run.c, which, figure, ink);
        CosyBody.arms(run.c, which, figure, ink);
        CosyStand.legs(run.c, run.legs, which, figure, ink);
        CosyBody.head(run.c, which, ink);
    }

    // ------------------------------------------------------------------------------------------------------ the screen

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerStareOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll(OVERLAY, (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }

    static void draw(GuiGraphics graphics, int width, int height, float partial) {
        Run own = own();
        if (own == null || own.game == null) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        StareGame game = own.game;
        double time = clock - own.born + partial;
        if (inside()) {
            CosyFx.lids(graphics, width, height, StareScene.lids(own.moment, partial, time));
        }
        KeyMapping[] keys = keys();
        for (int i = 0; i < keys.length; i++) {
            HUD.keys[i] = AbilityHud.name(keys[i]);
        }
        HUD.moment = own.moment;
        HUD.partial = partial;
        HUD.off = inside() ? Math.hypot(wasX + (offX - wasX) * partial, wasY + (offY - wasY) * partial) * 10.0 : -1.0;
        HUD.wins = game.wins();
        HUD.theirWins = game.theirWins();
        HUD.counts = Math.max(0.0, game.counts() - partial);
        HUD.match = game.matches();
        HUD.ready = game.ready();
        for (int i = 0; i < 3; i++) {
            HUD.fresh[i] = game.fresh(3 + i);
            HUD.found[i] = game.found(3 + i);
        }
        HUD.saidFor = HUD.said.isEmpty() ? -1.0 : clock - saidAt + partial;
        HUD.popFor = HUD.pop.isEmpty() ? -1.0 : clock - popAt + partial;
        HUD.leaving = leaving == 0 ? 0.0 : Math.min(1.0, (leaving + partial) / STOPS);
        HUD.time = time;
        HUD.shown = Math.min(1.0, time / 14.0);
        StareHudView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width, height, HUD);
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RUNS.clear();
        mine = null;
        back(Minecraft.m_91087_());
    }
}
