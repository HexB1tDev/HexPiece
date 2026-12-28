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
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.cosy.DanceArt;
import com.hexhaki.piece.cosy.DanceScene;
import com.hexhaki.piece.cosy.DanceView;
import com.hexhaki.piece.dance.DanceGame;
import com.hexhaki.piece.dance.DanceMove;
import com.hexhaki.piece.dance.DanceSong;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.C2SDance;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CDance;
import com.hexhaki.piece.network.S2CDanceWord;
import com.hexhaki.piece.npc.Blinks;
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.npc.SeaNames;
import com.hexhaki.piece.server.FamilyServer;
import com.hexhaki.piece.ui.DanceHudView;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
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
 * The slow dances around one (server/DanceServer): the two bodies of each drawn from cosy/DanceScene in place of their own, its song played
 * on the game's note blocks, note for note as it goes, and what floats about them (cosy/DanceArt). In one's own the camera goes round the
 * two of them, the ability keys are the moves (ui/DanceHudView), and the game is run here as well as on the server, so that a move begins
 * the moment its key goes down.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class DanceFx {
    static final double SEEN = 96.0;
    /** The song is heard so far off (blocks). */
    static final double HEARD = 32.0;
    /** The server's word not heard for so long: over (ticks). */
    static final int LOST = 70;
    /** One's own song may be so far from the server's (ticks) before it waits or hurries. */
    static final int DRIFTS = 12;
    /** The stop key is held so long (ticks). */
    static final int STOPS = 14;
    /** The camera comes to the scene and goes back over so many ticks. */
    static final double COMES = 14.0;

    private static final ResourceLocation WHITE = ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png");
    private static final String OVERLAY = "hexpiece_dance";

    /** One dance. */
    static final class Run {
        final int player;
        final int npc;
        final DanceSong song;
        final float start;
        final int seed;
        final long born;
        S2CDance last;
        long heard;
        /** One's own is played here; everybody else's is as the server says. */
        DanceGame game;
        int tick;
        DanceMove move = DanceMove.NONE;
        int age;
        int end;
        double turn;
        double turnBefore;
        int note;
        long right = -1000;
        long loved = -1000;
        final double[] c = new double[CosyScene.CHANNELS];
        final double[] legs = new double[CosyStand.LEGS];
        final double[] axes = new double[9];
        final double[] at = new double[3];
        /** The middle between the two of them, which they turn about. */
        final double[] middle = new double[3];

        Run(S2CDance m, long now) {
            this.player = m.player();
            this.npc = m.npc();
            this.song = DanceSong.byOrdinal(m.song());
            this.start = m.start();
            this.seed = m.seed();
            this.born = now;
            this.tick = m.tick();
            this.turn = m.turn();
            this.turnBefore = this.turn;
            while (this.note < this.song.notes.size() && this.song.notes.get(this.note).tick() < this.tick) {
                this.note++; // (come upon in the middle: from here on)
            }
        }

        double weight(double partial) {
            return this.move == DanceMove.NONE ? 0.0 : DanceScene.weight(this.age + partial, this.end);
        }
    }

    /** By the players' ids. */
    private static final Map<Integer, Run> RUNS = new HashMap<>();
    private static final SceneInk INK = new SceneInk();
    private static final DanceHudView.State HUD = new DanceHudView.State();
    private static final double[] VIEW = new double[4];
    private static long clock;
    private static long ticked;
    private static Run mine;
    private static float yaw;
    private static float pitch;
    private static float lookYaw;
    private static float lookPitch;
    private static long saidAt = -1000;
    private static long popAt = -1000;
    private static long cardAt = -1000;
    private static int held = -1;
    private static int leaving;

    private DanceFx() {
    }

    static Run own() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self == null || RUNS.isEmpty() ? null : RUNS.get(self.m_19879_());
    }

    /** Whether one is in the middle of a dance: the body is the scene's (client/BodyLock). */
    public static boolean holds() {
        return own() != null;
    }

    // ------------------------------------------------------------------------------------------------------ the server's word

    public static void accept(S2CDance m) {
        if (!m.on()) {
            RUNS.remove(m.player());
            return;
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        Run run = RUNS.get(m.player());
        if (run == null || run.npc != m.npc() || run.song.ordinal() != m.song()) {
            run = new Run(m, clock);
            RUNS.put(run.player, run);
            if (self != null && self.m_19879_() == m.player()) {
                run.game = new DanceGame(run.song, DanceMove.byOrdinal(m.favourite()), 0);
            }
        }
        run.last = m;
        run.heard = clock;
        if (run.game != null) {
            return; // one's own keys are ahead of it
        }
        if (Math.abs(run.tick - m.tick()) > 6) {
            run.tick = m.tick();
        }
        DanceMove move = DanceMove.byOrdinal(m.move());
        if (run.move != move || Math.abs(run.age - m.age()) > 6) {
            if (move != DanceMove.NONE && move != DanceMove.STUMBLE && move != DanceMove.FINALE) {
                run.right = clock;
            }
            run.move = move;
            run.age = m.age();
        }
        run.end = m.end();
        run.turn += Math.max(-4.0, Math.min(4.0, m.turn() - run.turn));
    }

    public static void accept(S2CDanceWord m) {
        if (m.result() >= 0) {
            HUD.result = m.result() / 100.0;
            HUD.best = m.best();
            cardAt = clock;
        }
        if (!m.said().isEmpty()) {
            HUD.said = m.said();
            saidAt = clock;
        }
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
        ticked = System.nanoTime();
        if (level == null) {
            RUNS.clear();
        }
        if (RUNS.isEmpty()) {
            mine = null;
            return;
        }
        RUNS.values().removeIf(run -> clock - run.heard > LOST || level.m_6815_(run.player) == null);
        Run own = own();
        if (own != mine) {
            mine = own;
            if (own != null) {
                begins(minecraft, own);
            }
        }
        for (Run run : RUNS.values()) {
            if (run.game == null) {
                goes(run);
                continue;
            }
            // with the server's own time: it waits for it, or makes up for what it lost
            double off = run.game.at() - (run.last.tick() + (clock - run.heard));
            for (int i = off > DRIFTS ? 0 : off < -DRIFTS ? 3 : 1; i > 0; i--) {
                plays(run);
            }
        }
        for (Run run : RUNS.values()) {
            sounds(minecraft, level, run);
        }
        if (own != null && leaving > 0 && ++leaving > STOPS) {
            leaving = 0;
            PieceNetwork.toServer(new C2SDance(C2SDance.STOP, 0, 0.0F));
        }
    }

    /** A tick of somebody else's. */
    private static void goes(Run run) {
        run.turnBefore = run.turn;
        run.turn += DanceScene.turning(run.song.beat, run.move, run.age, run.end);
        run.tick++;
        if (run.move != DanceMove.NONE && ++run.age >= run.end + DanceMove.OUT) {
            run.move = DanceMove.NONE;
        }
    }

    /** A tick of one's own. */
    private static void plays(Run run) {
        DanceGame game = run.game;
        run.turnBefore = run.turn;
        run.turn += DanceScene.turning(run.song.beat, game.move(), game.age(), game.end());
        if (game.at() < run.song.ticks()) {
            game.tick();
        }
        came(run);
    }

    /** What has come of one's own game since. */
    private static void came(Run run) {
        DanceGame game = run.game;
        for (DanceGame.Event what : game.events()) {
            String pop = DanceHudView.pop(what);
            if (!pop.isEmpty()) {
                HUD.pop = pop;
                HUD.popInk = DanceHudView.popInk(what);
                popAt = clock;
            }
            if (DanceArt.blooms(what)) {
                run.right = clock;
            }
            if (what == DanceGame.Event.FAVOURITE) {
                run.loved = clock;
            }
        }
        run.tick = game.at();
        run.move = game.move();
        run.age = game.age();
        run.end = game.end();
        if (!game.holding()) {
            held = -1;
        }
    }

    /** The notes that fall in this tick, from where the two of them are. */
    private static void sounds(Minecraft minecraft, ClientLevel level, Run run) {
        while (run.note < run.song.notes.size() && run.song.notes.get(run.note).tick() <= run.tick) {
            DanceSong.Note note = run.song.notes.get(run.note++);
            Entity player = level.m_6815_(run.player);
            if (player == null || minecraft.f_91074_ == null || player.m_20280_(minecraft.f_91074_) > HEARD * HEARD || run.tick - note.tick() > 4) {
                continue;
            }
            SoundEvent sound = net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.m_214293_("minecraft", "block.note_block." + note.voice().sound));
            if (sound != null) {
                level.m_7785_(player.m_20185_(), player.m_20186_() + 1.2, player.m_20189_(), sound, SoundSource.RECORDS, note.loud() * 1.6F, note.pitch(), false);
            }
        }
    }

    /** One's own begins: every key let go, the game's own music quiet. */
    private static void begins(Minecraft minecraft, Run own) {
        lookYaw = 0.0F;
        lookPitch = 0.0F;
        yaw = minecraft.f_91074_.m_146908_();
        pitch = minecraft.f_91074_.m_146909_();
        held = -1;
        leaving = 0;
        HUD.pop = "";
        HUD.song = own.song;
        popAt = clock - 1000;
        cardAt = clock - 1000;
        LivingEntity npc = minecraft.f_91073_.m_6815_(own.npc) instanceof LivingEntity body ? body : null;
        HUD.name = npc == null ? "" : SeaNames.given(npc.m_20148_().hashCode(), FamilyServer.female(npc));
        minecraft.m_91397_().m_120186_();
    }

    /** The mouse turns the view about the two of them; the body dances. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void frame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START || mine == null || !holds()) {
            return;
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        lookYaw = (float) Math.IEEEremainder(lookYaw + Math.IEEEremainder(self.m_146908_() - yaw, 360.0), 360.0);
        lookPitch = Math.max(-22.0F, Math.min(50.0F, lookPitch + self.m_146909_() - pitch));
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

    /** How far into the song one is this very moment (ticks). */
    private static double now(Run own) {
        return own.game.at() + Math.max(0.0, Math.min(1.0, (System.nanoTime() - ticked) / 5.0E7));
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
            if (event.getAction() == 0) {
                up(own, i);
            } else if (Minecraft.m_91087_().f_91080_ == null) {
                down(own, i);
            }
            return;
        }
    }

    private static void down(Run own, int key) {
        double at = now(own);
        if (key == 6) {
            leaving = 1;
        } else if (key == 5) {
            if (own.game.whisper()) {
                PieceNetwork.toServer(new C2SDance(C2SDance.WHISPER, 0, (float) at));
            }
        } else {
            DanceMove move = DanceMove.key(key);
            if (own.game.press(move, at)) {
                held = own.game.holding() ? key : -1;
                PieceNetwork.toServer(new C2SDance(C2SDance.PRESS, move.ordinal(), (float) at));
            }
        }
        came(own);
    }

    private static void up(Run own, int key) {
        if (key == 6) {
            leaving = 0;
        }
        if (key == held) {
            double at = now(own);
            held = -1;
            if (own.game.let(at)) {
                PieceNetwork.toServer(new C2SDance(C2SDance.LET, 0, (float) at));
            }
            came(own);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the moment

    /** Works out {@code run}'s moment and where it is now; false if either of them is not here to be drawn. */
    static boolean moment(Run run, float partial) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null || !(level.m_6815_(run.npc) instanceof LivingEntity npc) || !(level.m_6815_(run.player) instanceof AbstractClientPlayer player)) {
            return false;
        }
        double turned = Math.toRadians(run.start + run.turnBefore + (run.turn - run.turnBefore) * partial);
        double began = Math.toRadians(run.start);
        double sin = Math.sin(turned);
        double cos = Math.cos(turned);
        Vec3 feet = player.m_20318_(partial);
        run.middle[0] = feet.f_82479_ - Math.sin(began) * DanceScene.MIDDLE;
        run.middle[1] = feet.f_82480_;
        run.middle[2] = feet.f_82481_ + Math.cos(began) * DanceScene.MIDDLE;
        run.at[0] = run.middle[0] + sin * DanceScene.MIDDLE;
        run.at[1] = run.middle[1];
        run.at[2] = run.middle[2] - cos * DanceScene.MIDDLE;
        double[] a = run.axes;
        a[0] = -cos;
        a[1] = 0.0;
        a[2] = -sin;
        a[3] = -sin;
        a[4] = 0.0;
        a[5] = cos;
        a[6] = 0.0;
        a[7] = 1.0;
        a[8] = 0.0;
        Build build = CosyLook.build(npc);
        DanceScene.at((run.tick + partial) / run.song.beat, run.move, run.age + partial, run.end, run.seed, build.easedWidth(1.0F), build.eased(1.0F), run.c, run.legs);
        return true;
    }

    /** One's own camera now: its place, and yaw and pitch (degrees); null when the view is not the scene's. */
    private static Object[] view(Entity entity, float partial) {
        Run own = own();
        if (own == null || entity == null || entity.m_19879_() != own.player || !moment(own, partial)) {
            return null;
        }
        double facing = own.start + own.turnBefore + (own.turn - own.turnBefore) * partial;
        double[] v = DanceView.at(own.tick + partial, own.start, facing, own.move, own.weight(partial), lookYaw, lookPitch, VIEW);
        double way = Math.toRadians(v[0]);
        double down = Math.toRadians(v[1]);
        double off = v[2] * (0.35 + 0.65 * CosyScene.smooth((clock - own.born + partial) / COMES));
        Vec3 aim = new Vec3(own.middle[0], own.middle[1] + v[3], own.middle[2]);
        Vec3 cam = DragonCamera.shot(entity, aim, aim.m_82520_(-Math.sin(way) * Math.cos(down) * off, Math.sin(down) * off, Math.cos(way) * Math.cos(down) * off));
        Vec3 look = aim.m_82546_(cam);
        return new Object[] {cam, new double[] {Math.toDegrees(Math.atan2(-look.f_82479_, look.f_82481_)),
            Math.toDegrees(Math.atan2(-look.f_82480_, Math.hypot(look.f_82479_, look.f_82481_)))}};
    }

    /** client/dragon/DragonCamera: one's own camera through the dance, or null. */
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
            event.setRoll(0.0F);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void fov(ViewportEvent.ComputeFov event) {
        if (event.usedConfiguredFov() && holds()) {
            event.setFOV(DanceView.FOV); // framed for it
        }
    }

    // ------------------------------------------------------------------------------------------------------ what gives way to it

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent event) {
        if (holds()) {
            event.setCanceled(true);
        }
    }

    /** The bars are out of the way; the chat and the dance's own stay. */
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
                double[] from = bodies ? run.at : run.middle;
                INK.x = from[0] - cam.f_82479_;
                INK.y = from[1] - cam.f_82480_;
                INK.z = from[2] - cam.f_82481_;
                if (INK.x * INK.x + INK.y * INK.y + INK.z * INK.z > SEEN * SEEN) {
                    continue;
                }
                INK.world = true;
                INK.axes = bodies ? run.axes : AIR;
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
                DanceArt.draw(INK, run.tick + partial, run.move, run.age + partial, run.weight(partial), since(run.right, partial), since(run.loved, partial), INK.eye, run.seed);
                buffers.m_109912_(type);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "DanceFx.stage");
            RUNS.clear();
        }
        INK.buffer = null;
        INK.axes = null;
    }

    /** The world's own ways: what floats about them does not turn with them. */
    private static final double[] AIR = {1.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 1.0};

    private static double since(long at, float partial) {
        return clock - at > 400 ? -1.0 : clock - at + partial;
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
            if (c[CosyScene.SHUT] > 0.5 || Blinks.shut(run.seed, clock % 100_000 + partial)) {
                type = RenderType.m_110458_(CosyLook.shut(npc));
                CosyBody.head(c, CosyScene.HEAD, INK.on(buffers, type, 0xFFFFFF));
                buffers.m_109912_(type);
            }
            DuoFx.jewels(INK, npc, c, hers, buffers);
        }
        boolean woman = PieceClient.gender(player.m_19879_()).female();
        RenderType type = RenderType.m_110458_(player.m_108560_());
        CosyBody.Figure mine = new CosyBody.Figure(1.0, woman ? 1.08 : 1.0, woman ? 1.0 : 0.0, woman ? FamilyClient.swell(player.m_20148_()) : 0.0,
            woman || player.m_108564_().equals("slim"));
        body(run, CosyScene.ME, mine, INK.on(buffers, type, 0xFFFFFF));
        buffers.m_109912_(type);
        DuoFx.jewels(INK, player, c, mine, false, buffers);
        if (skin != null && c[CosyScene.BLUSH] > 0.02) {
            type = RenderType.m_110473_(WHITE);
            INK.on(buffers, type, 0xFF5A6E).alpha = 0.42 * c[CosyScene.BLUSH];
            INK.lit = false;
            CosyBody.blush(c, CosyScene.HEAD, CosyLook.cheeks(npc), INK);
            buffers.m_109912_(type);
        }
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
        public static void registerDanceOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll(OVERLAY, (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }

    static void draw(GuiGraphics graphics, int width, int height, float partial) {
        Run own = own();
        Minecraft minecraft = Minecraft.m_91087_();
        if (own == null || own.game == null) {
            if (clock - cardAt < DanceHudView.CARD) {
                HUD.cardFor = clock - cardAt + partial;
                HUD.time = HUD.cardFor;
                HUD.saidFor = -1.0; // (they say it themselves)
                DanceHudView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width, height, HUD);
            }
            return;
        }
        KeyMapping[] keys = keys();
        for (int i = 0; i < keys.length; i++) {
            HUD.keys[i] = AbilityHud.name(keys[i]);
        }
        DanceGame game = own.game;
        HUD.cardFor = -1.0;
        HUD.tick = game.at() + partial;
        HUD.next = game.next();
        HUD.move = game.move();
        HUD.age = game.age() + partial;
        HUD.end = game.end();
        HUD.holding = game.holding();
        HUD.row = game.row();
        HUD.grace = game.grace();
        HUD.saidFor = HUD.said.isEmpty() ? -1.0 : clock - saidAt + partial;
        HUD.popFor = HUD.pop.isEmpty() ? -1.0 : clock - popAt + partial;
        HUD.leaving = leaving == 0 ? 0.0 : Math.min(1.0, (leaving + partial) / STOPS);
        HUD.time = clock - own.born + partial;
        HUD.shown = Math.min(1.0, HUD.time / 14.0);
        DanceHudView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width, height, HUD);
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RUNS.clear();
        mine = null;
        cardAt = -1000;
    }
}
