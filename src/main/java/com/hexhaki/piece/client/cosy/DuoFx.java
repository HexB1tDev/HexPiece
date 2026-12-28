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
import com.hexhaki.piece.client.npc.CosyLook;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.cosy.CosyBody;
import com.hexhaki.piece.cosy.CosyJewels;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.cosy.DuoProps;
import com.hexhaki.piece.cosy.DuoScene;
import com.hexhaki.piece.cosy.DuoView;
import com.hexhaki.piece.duo.Duo;
import com.hexhaki.piece.duo.DuoCues;
import com.hexhaki.piece.duo.DuoGame;
import com.hexhaki.piece.duo.DuoMove;
import com.hexhaki.piece.fleet.DecorCues;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.network.C2SDuo;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CDuo;
import com.hexhaki.piece.network.S2CDuoWord;
import com.hexhaki.piece.npc.Blinks;
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.npc.Kiss;
import com.hexhaki.piece.npc.SeaNames;
import com.hexhaki.piece.server.FamilyServer;
import com.hexhaki.piece.ui.DuoHudView;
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
import net.minecraft.core.particles.ParticleTypes;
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
 * The things two do at a ship's decorations (server/DuoServer): the two bodies of each drawn from cosy/DuoScene in place of their own, with
 * what they hold (cosy/DuoProps), where they stand in the ship's own frame, so that they sail with her. In one's own the camera looks at the
 * two of them from their open side (cosy/DuoView), the ability keys are what they do (ui/DuoHudView), and the game is run here as well as
 * on the server, so that a move begins the moment its key goes down.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class DuoFx {
    static final double SEEN = 96.0;
    static final double HEARD = 20.0;
    /** The server's word not heard for so long: over (ticks). */
    static final int LOST = 70;
    /** A key's move may be so far ahead of the server's word of it (ticks). */
    static final int AHEAD = 24;
    /** The key that ends it is held so long (ticks). */
    static final int STOPS = 12;
    /** The camera comes to the scene over so many ticks. */
    static final double COMES = 16.0;
    /** They come to their places over so much of the beginning. */
    static final double WALKS = 20.0;

    private static final ResourceLocation WHITE = ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png");
    private static final String OVERLAY = "hexpiece_duo";
    private static final double[] UV = {0.25, 0.25, 0.75, 0.25, 0.75, 0.75, 0.25, 0.75};

    /** One scene. */
    static final class Run {
        final int player;
        final int npc;
        final S2CDuo at;
        final DuoGame game;
        final long born;
        long heard;
        long pressed = -1000;
        /** Where the player and the partner stood as it began, from their places in it: right, ahead, turned (degrees). */
        final double[][] came = new double[2][];
        double way = Double.NaN;
        DuoMove heardMove = DuoMove.NONE;
        int cue;
        final double[] c = new double[CosyScene.CHANNELS];
        final double[] legs = new double[CosyStand.LEGS];
        final double[] axes = new double[9];
        final double[] from = new double[3];
        final Frame frame = new Frame();
        float facing;

        Run(S2CDuo m, Duo scene, long now) {
            this.player = m.player();
            this.npc = m.npc();
            this.at = m;
            this.game = new DuoGame(scene, m.seed(), m.side()).follows();
            this.game.high = m.high();
            this.born = now;
        }
    }

    /** By the players' ids. */
    private static final Map<Integer, Run> RUNS = new HashMap<>();
    private static final SceneInk INK = new SceneInk();
    private static final DuoHudView.State HUD = new DuoHudView.State();
    private static final double[] VIEW = new double[4];
    private static long clock;
    private static Run mine;
    private static float yaw;
    private static float pitch;
    private static float lookYaw;
    private static float lookPitch;
    private static long saidAt = -1000;
    private static long popAt = -1000;
    private static int leaving;
    /** Who of theirs is close enough aboard to do something together with (an entity's id, -1 nobody). */
    private static int near = -1;

    private DuoFx() {
    }

    static Run own() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self == null || RUNS.isEmpty() ? null : RUNS.get(self.m_19879_());
    }

    /** Whether one is in the middle of one: the body is the scene's (client/BodyLock). */
    public static boolean holds() {
        return own() != null;
    }

    /** The name of the partner who is near enough to do something together with, null if nobody is. */
    public static String near() {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return near >= 0 && level != null && level.m_6815_(near) instanceof LivingEntity npc ? SeaNames.given(npc.m_20148_().hashCode(), FamilyServer.female(npc)) : null;
    }

    // ------------------------------------------------------------------------------------------------------ the server's word

    public static void accept(S2CDuoWord m) {
        if (m.near() != S2CDuoWord.SAID) {
            near = m.near();
        } else if (!m.said().isEmpty()) {
            HUD.said = m.said();
            saidAt = clock;
        }
    }

    public static void accept(S2CDuo m) {
        if (!m.on()) {
            RUNS.remove(m.player());
            return;
        }
        Duo scene = Duo.byOrdinal(m.scene());
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (scene == null || level == null) {
            return;
        }
        Run run = RUNS.get(m.player());
        if (run == null || run.npc != m.npc() || run.game.scene != scene || run.game.seed != m.seed()) {
            run = new Run(m, scene, clock);
            as(run, m);
            if (m.since() < DuoGame.INTRO) {
                came(run, level);
            }
            RUNS.put(run.player, run);
        }
        run.heard = clock;
        DuoGame g = run.game;
        boolean ahead = clock - run.pressed < AHEAD; // (one's own keys are ahead of it)
        DuoMove move = DuoMove.byOrdinal(m.move());
        if (!ahead && (g.move() != move || Math.abs(g.age() - m.age()) > 10 && move != DuoMove.NONE || g.flags() != m.flags()) || g.gone() < 0 != m.gone() < 0) {
            as(run, m);
        }
        g.heard(m.warmth(), DuoMove.byOrdinal(m.wish()), m.waited());
    }

    private static void as(Run run, S2CDuo m) {
        run.game.put(m.since(), m.gone(), DuoMove.byOrdinal(m.move()), m.age(), m.end(), m.flags(), m.warmth());
    }

    /** Where both of them stand as it begins: they go from there to their places. */
    private static void came(Run run, ClientLevel level) {
        if (!framed(run, level, 1.0F)) {
            return;
        }
        double[] off = DuoScene.partner(run.game.scene);
        boolean low = run.game.scene.stance == Duo.Stance.SEATED;
        int side = run.game.side;
        double[][] places = {{low ? -off[0] * side : 0.0, 0.0, 0.0}, {off[0] * side, off[1], run.game.scene.stance == Duo.Stance.FACE ? 180.0 : 0.0}};
        int[] who = {run.player, run.npc};
        for (int i = 0; i < 2; i++) {
            if (level.m_6815_(who[i]) instanceof LivingEntity body) {
                double dx = body.m_20185_() - run.from[0];
                double dz = body.m_20189_() - run.from[2];
                double r = dx * run.axes[0] + dz * run.axes[2];
                double u = dx * run.axes[3] + dz * run.axes[5];
                double turn = Math.IEEEremainder(run.facing + places[i][2] - body.f_20883_, 360.0);
                if (Math.hypot(r - places[i][0], u - places[i][1]) < 5.0) {
                    run.came[i] = new double[] {r - places[i][0], u - places[i][1], turn};
                }
            }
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
        if (level == null) {
            RUNS.clear();
            near = -1;
        }
        if (RUNS.isEmpty()) {
            mine = null;
            return;
        }
        RUNS.values().removeIf(run -> clock - run.heard > LOST || level.m_6815_(run.player) == null || !(level.m_6815_(run.at.ship()) instanceof FleetShip));
        Run own = own();
        if (own != mine) {
            mine = own;
            if (own != null) {
                begins(minecraft, own);
            }
        }
        for (Run run : RUNS.values()) {
            run.game.tick();
            for (DuoGame.Event what : run.game.events()) {
                came(level, run, what);
            }
            sounds(minecraft, level, run);
            if (run.game.move() == DuoMove.KISS && run.game.age() < run.game.end() && level.m_213780_().m_188501_() < 0.05 + 0.3 * Kiss.heat(run.game.age() - 12.0)) {
                hearts(level, run, 1); // (held on, it grows)
            }
        }
        if (own != null && own.game.warmth() >= 1.0 && HUD.warmth < 1.0) {
            came(level, own, DuoGame.Event.FULL);
        }
        if (own != null) {
            HUD.warmth = own.game.warmth();
            if (leaving > 0 && ++leaving > STOPS) {
                leaving = 0;
                PieceNetwork.toServer(new C2SDuo(C2SDuo.LEAVE, 0, ""));
            }
        }
    }

    /** What has come of a scene: hearts about them, a word beside one's own. */
    private static void came(ClientLevel level, Run run, DuoGame.Event what) {
        int hearts = what == DuoGame.Event.FULL ? 7 : what == DuoGame.Event.GRANTED ? 3 : what == DuoGame.Event.WARMED && run.game.move().near() ? 1 : 0;
        hearts(level, run, hearts);
        String pop = run == mine ? DuoHudView.pop(what) : "";
        if (!pop.isEmpty()) {
            HUD.pop = pop;
            popAt = clock;
        }
    }

    /** So many hearts about the two of them. */
    private static void hearts(ClientLevel level, Run run, int hearts) {
        for (int i = 0; i < hearts; i++) {
            var random = level.m_213780_();
            double u = DuoScene.middle(run.game.scene);
            level.m_7106_(ParticleTypes.f_123750_, run.from[0] + run.axes[3] * u + (random.m_188500_() - 0.5) * 1.1,
                run.from[1] + (run.game.scene.stance == Duo.Stance.SEATED ? 0.95 : 1.75) + random.m_188500_() * 0.35,
                run.from[2] + run.axes[5] * u + (random.m_188500_() - 0.5) * 1.1, 0.0, 0.0, 0.0);
        }
    }

    private static void sounds(Minecraft minecraft, ClientLevel level, Run run) {
        DuoGame g = run.game;
        if (g.move() == DuoMove.NONE || minecraft.f_91074_ == null || minecraft.f_91074_.m_20275_(run.from[0], run.from[1], run.from[2]) > HEARD * HEARD) {
            run.heardMove = g.move();
            run.cue = 0;
            return;
        }
        if (run.heardMove != g.move() || g.age() <= 1) {
            run.heardMove = g.move();
            run.cue = 0;
        }
        var cues = DuoCues.of(g.move());
        while (run.cue < cues.size() && cues.get(run.cue).tick() <= g.age()) {
            play(level, run.from, cues.get(run.cue++));
        }
        DecorCues.Cue on = g.age() < g.end() ? DuoCues.again(g.move(), g.age()) : null;
        if (on != null) {
            play(level, run.from, on);
        }
        if (g.age() == g.end() + 2) {
            play(level, run.from, DuoCues.let(g.move()));
        }
    }

    static void play(ClientLevel level, double[] at, DecorCues.Cue cue) {
        LoveFx.play(level, at[0], at[1] + 1.1, at[2], cue);
    }

    /** One's own begins: every key let go. */
    private static void begins(Minecraft minecraft, Run own) {
        lookYaw = 0.0F;
        lookPitch = 0.0F;
        yaw = minecraft.f_91074_.m_146908_();
        pitch = minecraft.f_91074_.m_146909_();
        leaving = 0;
        HUD.pop = "";
        HUD.scene = own.game.scene;
        HUD.warmth = own.game.warmth();
        popAt = clock - 1000;
        LivingEntity npc = minecraft.f_91073_.m_6815_(own.npc) instanceof LivingEntity body ? body : null;
        HUD.name = npc == null ? "" : SeaNames.given(npc.m_20148_().hashCode(), FamilyServer.female(npc));
        if (Double.isNaN(own.way) && framed(own, minecraft.f_91073_, 1.0F)) {
            own.way = way(own, minecraft.f_91074_);
        }
    }

    /** Which way round them has the most room for the camera. */
    private static double way(Run run, Entity eye) {
        double[] ways = DuoView.ways(run.game.scene, run.game.side);
        double best = ways[0];
        double most = -99.0;
        for (int i = 0; i < ways.length; i++) {
            DuoView.at(run.game.scene, run.facing, ways[i], 0.0, DuoMove.NONE, 0.0, 0.0, 0.0, VIEW);
            Vec3 aim = aim(run, VIEW[3]);
            double worth = DuoView.worth(room(run, eye, aim, arm(VIEW, DuoView.distance())), i);
            if (worth > most) {
                most = worth;
                best = ways[i];
            }
        }
        return best;
    }

    private static Vec3 aim(Run run, double high) {
        double u = DuoScene.middle(run.game.scene);
        return new Vec3(run.from[0] + run.axes[3] * u, run.from[1] + high, run.from[2] + run.axes[5] * u);
    }

    /** From what it looks at to the camera. */
    private static Vec3 arm(double[] view, double off) {
        double way = Math.toRadians(view[0]);
        double down = Math.toRadians(view[1]);
        return new Vec3(-Math.sin(way) * Math.cos(down) * off, Math.sin(down) * off, Math.cos(way) * Math.cos(down) * off);
    }

    /** How far along {@code arm} from {@code aim} nothing of the ship or the world is in the way (blocks). */
    private static double room(Run run, Entity eye, Vec3 aim, Vec3 arm) {
        double all = arm.m_82553_();
        double free = all;
        if (eye.m_9236_().m_6815_(run.at.ship()) instanceof FleetShip ship) {
            double[] a = new double[3];
            double[] b = new double[3];
            run.frame.toLocal(aim.f_82479_, aim.f_82480_, aim.f_82481_, a);
            run.frame.toLocal(aim.f_82479_ + arm.f_82479_, aim.f_82480_ + arm.f_82480_, aim.f_82481_ + arm.f_82481_, b);
            double met = ship.met().wallMet(a[0], a[1], a[2], b[0], b[1], b[2], 0.16);
            if (met > 0.0) {
                free = Math.max(0.0, met * all - 0.08);
            }
        }
        Vec3 clipped = DragonCamera.clip(eye, aim, aim.m_82549_(arm.m_82490_(free / Math.max(1.0E-6, all))));
        return Math.min(free, clipped.m_82554_(aim));
    }

    /** The mouse turns the view about the two of them; the body stays the scene's. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void frame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START || mine == null || !holds()) {
            return;
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        lookYaw = (float) Math.IEEEremainder(lookYaw + Math.IEEEremainder(self.m_146908_() - yaw, 360.0), 360.0);
        lookPitch = Math.max(-18.0F, Math.min(50.0F, lookPitch + self.m_146909_() - pitch));
        pitch = 0.0F; // (kept off the ends of the look, where the mouse would stop)
        yaw = mine.facing;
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
        if (own == null || event.getAction() > 1) {
            return;
        }
        KeyMapping[] keys = keys();
        for (int i = 0; i < keys.length; i++) {
            if (!keys[i].m_90832_(event.getKey(), event.getScanCode())) {
                continue;
            }
            boolean down = event.getAction() == 1;
            if (i == Duo.LEAVE) {
                leaving = down && Minecraft.m_91087_().f_91080_ == null && own.game.gone() < 0 ? 1 : 0;
                return;
            }
            DuoMove move = own.game.scene.move(i);
            if (!down) {
                own.game.let(move);
                PieceNetwork.toServer(new C2SDuo(C2SDuo.LET, move.ordinal(), ""));
            } else if (Minecraft.m_91087_().f_91080_ == null && own.game.press(move)) {
                own.pressed = clock;
                PieceNetwork.toServer(new C2SDuo(C2SDuo.PRESS, move.ordinal(), ""));
            }
            return;
        }
    }

    // ------------------------------------------------------------------------------------------------------ the moment

    /** Where {@code run} is now, on the ship as she is drawn; false if she is not here. */
    private static boolean framed(Run run, ClientLevel level, float partial) {
        if (level == null || !(level.m_6815_(run.at.ship()) instanceof FleetShip ship)) {
            return false;
        }
        run.frame.set(ship.before.x + (ship.frame.x - ship.before.x) * partial, ship.before.y + (ship.frame.y - ship.before.y) * partial,
            ship.before.z + (ship.frame.z - ship.before.z) * partial, ship.before.yaw + (ship.frame.yaw - ship.before.yaw) * partial);
        run.frame.toWorld(run.at.x(), run.at.y(), run.at.z(), run.from);
        run.facing = (float) (run.at.yaw() + Math.toDegrees(run.frame.yaw));
        double way = Math.toRadians(run.facing);
        double sin = Math.sin(way);
        double cos = Math.cos(way);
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
        return true;
    }

    /** Works out {@code run}'s moment and where it is now; false if either of them is not here to be drawn. */
    static boolean moment(Run run, float partial) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null || !(level.m_6815_(run.npc) instanceof LivingEntity npc) || !(level.m_6815_(run.player) instanceof AbstractClientPlayer) || !framed(run, level, partial)) {
            return false;
        }
        Build build = CosyLook.build(npc);
        DuoScene.at(run.game, partial, build.easedWidth(1.0F), build.eased(1.0F), run.c, run.legs);
        double t = run.game.since() + partial;
        double k = 1.0 - CosyScene.smooth(t / WALKS);
        if (k > 0.0) {
            for (int i = 0; i < 2; i++) {
                double[] came = run.came[i];
                if (came != null) {
                    DuoScene.moved(run.c, run.legs, i == 0 ? CosyScene.ME : CosyScene.HEAD, came[0] * k, came[1] * k, came[2] * k, t);
                }
            }
        }
        return true;
    }

    /** One's own camera now: its place, and yaw and pitch (degrees); null when the view is not the scene's. */
    private static Object[] view(Entity entity, float partial) {
        Run own = own();
        if (own == null || entity == null || entity.m_19879_() != own.player || !moment(own, partial)) {
            return null;
        }
        if (Double.isNaN(own.way)) {
            own.way = way(own, entity);
        }
        DuoGame g = own.game;
        double k = g.move() == DuoMove.NONE ? 0.0 : DuoScene.weight(g.age() + partial, g.end());
        double[] v = DuoView.at(g.scene, own.facing, own.way, g.since() + partial, g.move(), k, lookYaw, lookPitch, VIEW);
        Vec3 aim = aim(own, v[3]);
        double off = v[2] * (0.45 + 0.55 * CosyScene.smooth((clock - own.born + partial) / COMES));
        Vec3 arm = arm(v, off);
        double free = Math.max(0.35, room(own, entity, aim, arm));
        Vec3 cam = aim.m_82549_(arm.m_82490_(Math.min(1.0, free / off)));
        Vec3 look = aim.m_82546_(cam);
        return new Object[] {cam, new double[] {Math.toDegrees(Math.atan2(-look.f_82479_, look.f_82481_)),
            Math.toDegrees(Math.atan2(-look.f_82480_, Math.hypot(look.f_82479_, look.f_82481_)))}};
    }

    /** client/dragon/DragonCamera: one's own camera through it, or null. */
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
            event.setFOV(DuoView.FOV); // framed for it
        }
    }

    // ------------------------------------------------------------------------------------------------------ what gives way to it

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent event) {
        if (holds()) {
            event.setCanceled(true);
        }
    }

    /** The bars are out of the way; the chat and the scene's own stay. */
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
        Minecraft minecraft = Minecraft.m_91087_();
        if (RUNS.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || minecraft.f_91073_ == null) {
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
                INK.x = run.from[0] - cam.f_82479_;
                INK.y = run.from[1] - cam.f_82480_;
                INK.z = run.from[2] - cam.f_82481_;
                if (INK.x * INK.x + INK.y * INK.y + INK.z * INK.z > SEEN * SEEN) {
                    continue;
                }
                INK.world = true;
                INK.axes = run.axes;
                INK.matrix = pose.m_252922_();
                INK.normal = pose.m_252943_();
                bodies(minecraft, run, buffers, partial);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "DuoFx.stage");
            RUNS.clear();
        }
        INK.buffer = null;
        INK.axes = null;
    }

    private static void bodies(Minecraft minecraft, Run run, MultiBufferSource.BufferSource buffers, float partial) {
        ClientLevel level = minecraft.f_91073_;
        LivingEntity npc = (LivingEntity) level.m_6815_(run.npc);
        AbstractClientPlayer player = (AbstractClientPlayer) level.m_6815_(run.player);
        INK.light = minecraft.m_91290_().m_114394_(player, partial);
        partner(INK, npc, run.c, run.legs, run.game.seed, clock % 100_000 + partial, buffers);
        boolean woman = PieceClient.gender(player.m_19879_()).female();
        RenderType type = RenderType.m_110458_(player.m_108560_());
        CosyBody.Figure mine = new CosyBody.Figure(1.0, woman ? 1.08 : 1.0, woman ? 1.0 : 0.0, woman ? FamilyClient.swell(player.m_20148_()) : 0.0,
            woman || player.m_108564_().equals("slim"));
        body(run.c, run.legs, CosyScene.ME, mine, INK.on(buffers, type, 0xFFFFFF));
        buffers.m_109912_(type);
        jewels(INK, player, run.c, mine, false, buffers);
        type = RenderType.m_110458_(WHITE);
        INK.on(buffers, type, 0xFFFFFF);
        DuoProps.draw(run.game, partial, run.c, paint(INK));
        buffers.m_109912_(type);
        blush(INK, npc, run.c, buffers);
    }

    /** What is held, a face of one colour at a time. */
    static DuoProps.Paint paint(SceneInk ink) {
        return (rgb, at, nx, ny, nz) -> {
            ink.tint = rgb;
            ink.quad(at, UV, nx, ny, nz);
        };
    }

    /** One of the sea's people as posed in {@code c}: the skin, the lids over it as they blink. */
    static void partner(SceneInk ink, LivingEntity npc, double[] c, double[] legs, int seed, double time, MultiBufferSource.BufferSource buffers) {
        ResourceLocation skin = CosyLook.worn(npc);
        if (skin == null) {
            return;
        }
        Build build = CosyLook.build(npc);
        RenderType type = RenderType.m_110458_(skin);
        CosyBody.Figure figure = new CosyBody.Figure(build.shoulders(), build.hips(), build.chest(), FamilyClient.swell(npc.m_20148_()), true);
        body(c, legs, CosyScene.HEAD, figure, ink.on(buffers, type, 0xFFFFFF));
        buffers.m_109912_(type);
        swimwear(ink, npc, c, legs, figure, buffers);
        if (c[CosyScene.SHUT] > 0.5 || Blinks.shut(seed, (float) time)) {
            type = RenderType.m_110458_(CosyLook.shut(npc));
            CosyBody.head(c, CosyScene.HEAD, ink.on(buffers, type, 0xFFFFFF));
            buffers.m_109912_(type);
        }
        jewels(ink, npc, c, figure, buffers);
    }

    /** What the partner {@code npc} wears, on them as {@code figure}. */
    static void jewels(SceneInk ink, LivingEntity npc, double[] c, CosyBody.Figure figure, MultiBufferSource.BufferSource buffers) {
        if (npc instanceof com.hexhaki.piece.npc.Bathes one) {
            jewels(ink, one.jewels(), 0, c, CosyScene.HEAD, figure, buffers);
        }
    }

    /** What {@code player} wears; {@code own}: through their own eyes, where only the arms are. */
    static void jewels(SceneInk ink, AbstractClientPlayer player, double[] c, CosyBody.Figure figure, boolean own, MultiBufferSource.BufferSource buffers) {
        com.hexhaki.piece.jewel.Trove trove = own ? null : com.hexhaki.piece.jewel.Trove.coded(com.hexhaki.piece.client.jewel.JewelLayer.trove(player) & com.hexhaki.piece.jewel.Trove.OPEN - 1);
        int over = trove == null || trove.spot.over == null ? 0 : com.hexhaki.piece.jewel.Worn.bit(trove.spot.over);
        jewels(ink, com.hexhaki.piece.client.jewel.JewelLayer.worn(player), own ? CosyJewels.OWN : over, c, CosyScene.ME, figure, buffers);
        if (trove != null && com.hexhaki.piece.jewel.TroveArt.close(trove)) {
            RenderType type = RenderType.m_110458_(WHITE);
            ink.on(buffers, type, 0xFFFFFF);
            DuoProps.Paint paint = paint(ink);
            int light = ink.light;
            CosyJewels.trove(trove, player.f_19797_ / 20.0 + net.minecraft.client.Minecraft.m_91087_().m_91296_() / 20.0, c, CosyScene.ME, figure, (rgb, at, nx, ny, nz) -> {
                boolean shines = (rgb & com.hexhaki.piece.jewel.JewelMesh.LIT) != 0;
                ink.light = shines ? 0xF000F0 : light;
                ink.lit = !shines;
                paint.face(rgb & 0xFFFFFF, at, nx, ny, nz);
            });
            ink.light = light;
            ink.lit = true;
            buffers.m_109912_(type);
        }
    }

    private static void jewels(SceneInk ink, int worn, int but, double[] c, int body, CosyBody.Figure figure, MultiBufferSource.BufferSource buffers) {
        if (worn == 0) {
            return;
        }
        RenderType type = RenderType.m_110458_(WHITE);
        ink.on(buffers, type, 0xFFFFFF);
        CosyJewels.draw(worn, but, c, body, figure, paint(ink));
        buffers.m_109912_(type);
    }

    /** What {@code npc} has on for the water, over the skin just drawn as {@code figure}; nothing in clothes of their own. */
    static void swimwear(SceneInk ink, LivingEntity npc, double[] c, double[] legs, CosyBody.Figure figure, MultiBufferSource.BufferSource buffers) {
        ResourceLocation sheet = CosyLook.swimwear(npc);
        if (sheet == null) {
            return;
        }
        RenderType type = RenderType.m_110473_(sheet);
        ink.on(buffers, type, CosyLook.swimColour(npc));
        CosyBody.torso(c, CosyScene.HEAD, figure, ink);
        CosyStand.legs(c, legs, CosyScene.HEAD, figure, ink);
        buffers.m_109912_(type);
    }

    static void blush(SceneInk ink, LivingEntity npc, double[] c, MultiBufferSource.BufferSource buffers) {
        if (c[CosyScene.BLUSH] <= 0.02 || CosyLook.skin(npc) == null) {
            return;
        }
        RenderType type = RenderType.m_110473_(WHITE);
        ink.on(buffers, type, 0xFF5A6E).alpha = 0.42 * c[CosyScene.BLUSH];
        ink.lit = false;
        CosyBody.blush(c, CosyScene.HEAD, CosyLook.cheeks(npc), ink);
        buffers.m_109912_(type);
    }

    private static void body(double[] c, double[] legs, int which, CosyBody.Figure figure, SceneInk ink) {
        CosyBody.torso(c, which, figure, ink);
        CosyBody.arms(c, which, figure, ink);
        CosyStand.legs(c, legs, which, figure, ink);
        CosyBody.head(c, which, ink);
    }

    // ------------------------------------------------------------------------------------------------------ the screen

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerDuoOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll(OVERLAY, (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }

    static void draw(GuiGraphics graphics, int width, int height, float partial) {
        Run own = own();
        if (own == null) {
            return;
        }
        KeyMapping[] keys = keys();
        for (int i = 0; i < keys.length; i++) {
            HUD.keys[i] = AbilityHud.name(keys[i]);
        }
        DuoGame g = own.game;
        HUD.move = g.move();
        HUD.holding = g.held();
        HUD.wish = g.wish();
        HUD.wishLeft = g.wishLeft();
        HUD.saidFor = HUD.said.isEmpty() ? -1.0 : clock - saidAt + partial;
        HUD.popFor = HUD.pop.isEmpty() ? -1.0 : clock - popAt + partial;
        HUD.leaving = leaving == 0 ? 0.0 : Math.min(1.0, (leaving + partial) / STOPS);
        HUD.time = clock - own.born + partial;
        HUD.shown = Math.min(1.0, (HUD.time - 10.0) / 12.0) * (g.gone() < 0 ? 1.0 : Math.max(0.0, 1.0 - (g.gone() + partial) / 10.0));
        DuoHudView.draw(new GuiCanvas(graphics, Minecraft.m_91087_().f_91062_, null), width, height, HUD);
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RUNS.clear();
        mine = null;
        near = -1;
    }
}
