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
package com.hexhaki.piece.client.gear;

import com.hexhaki.piece.client.BodyLock;
import com.hexhaki.piece.client.dragon.DragonCamera;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.fx.Tumbles;
import com.hexhaki.piece.client.haki.HakiBolts;
import com.hexhaki.piece.gear.NikaWake;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Nika fruit's awakening as every client sees it (server/NikaAwakening tells when it begins, S2CUoFx kinds {@link NikaWake#FX} and
 * on; {@link NikaWake} has its beats). On every screen: the body lying where it fell, rippling and swelling like rubber (client/gear/
 * RubberBody), a strand of the Conqueror's lightning at a time breaking out of it in the colour of its owner's will, then stretched
 * upright and crouched in steam with the blood in its skin; all it wears and holds is left out of the picture from the death until Gear 5
 * has taken hold. On its owner's own: through the body's own eyes, falling over backwards and closing on the sky, then filmed
 * from outside; the keys, the look and the screens held, the bars out of the way.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class NikaWakeFx {
    private static final Random RANDOM = new Random();
    /** One body: whose, the way it faces, when its fall began (on {@link #clock}). */
    record Run(int user, float yaw, long born) {
    }

    private static final Map<Integer, Run> RUNS = new HashMap<>();
    /** Bodies Gear 5 burst out of with no awakening seen before it: when (on {@link #clock}). */
    private static final Map<Integer, Long> ALONE = new HashMap<>();
    private static long clock;
    /** The player's own camera, before this one took over. */
    private static CameraType saved;
    /** The faint blood-warm white of the steam. */
    static final int STEAM_FROM = 0x8CFFF1EC;
    static final int STEAM_TO = 0x00FFFFFF;
    static final int DUST_FROM = 0x73CFC3AE;
    static final int DUST_TO = 0x00CFC3AE;

    private NikaWakeFx() {
    }

    public static void accept(S2CUoFx m) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (m.kind() == NikaWake.BURST) {
            com.hexhaki.piece.client.gomu.GomuFx.turned(m.user(), new Vec3(m.x(), m.y(), m.z()), m.ticks());
            if (!RUNS.containsKey(m.user())) {
                ALONE.put(m.user(), clock);
            }
            return;
        }
        if (m.kind() == NikaWake.SONG_FX) {
            NikaSong.accept(m);
            return;
        }
        if (m.kind() != NikaWake.FX || minecraft.f_91073_ == null) {
            return;
        }
        boolean self = minecraft.f_91074_ != null && minecraft.f_91074_.m_19879_() == m.user();
        if (m.bx() > 0.0F) {
            RUNS.remove(m.user());
            if (self) {
                restore();
            }
            return;
        }
        Tumbles.stand(m.user());
        RUNS.put(m.user(), new Run(m.user(), m.ax(), clock - m.ticks()));
        if (self) {
            BodyLock.free();
            cinema(minecraft);
        }
    }

    static Run own() {
        Minecraft minecraft = Minecraft.m_91087_();
        return RUNS.isEmpty() || minecraft.f_91074_ == null ? null : RUNS.get(minecraft.f_91074_.m_19879_());
    }

    /** Whether one's own body is held by its awakening: no key does anything (client/BodyLock). */
    public static boolean holds() {
        Run own = own();
        return own != null && clock - own.born < NikaWake.OVER;
    }

    /** Whether the body {@code id} is awakening: it holds neither a sword's guard nor a gun's. */
    public static boolean held(int id) {
        return !RUNS.isEmpty() && RUNS.containsKey(id);
    }

    static double time(Run run, float partial) {
        return clock - run.born + partial;
    }

    /**
     * patch/PiecePatch, before each return of {@code GearJacketSkin.progress(player)}: how far Gear 5's white and its clothes have come
     * over {@code player}. Gear 5 takes hold in one burst, so the original's own answer ({@code whole}) jumps from none to all: through
     * the awakening it is spread over its beats instead ({@link NikaWake#white}), and a body already in Gear 5 keeps all of it.
     */
    public static float whitened(float whole, net.minecraft.client.player.AbstractClientPlayer player) {
        if (RUNS.isEmpty() && ALONE.isEmpty()) {
            return whole;
        }
        float partial = Minecraft.m_91087_().m_91296_();
        Run run = RUNS.get(player.m_19879_());
        if (run != null) {
            double t = time(run, partial);
            return whole > 0.0F || t < NikaWake.TURN ? NikaWake.white(t) : 0.0F;
        }
        Long burst = whole > 0.0F ? ALONE.get(player.m_19879_()) : null;
        return burst == null ? whole : Math.min(whole, NikaWake.whiteAlone(clock - burst + partial));
    }

    /** How far shut one's own eyes are (0 open, 1 shut). */
    public static double lids(float partial) {
        Run own = own();
        return own == null ? 0.0 : NikaWake.lids(time(own, partial));
    }

    // -------------------------------------------------------------------------------------------------- the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (event.phase == TickEvent.Phase.START) {
            if (!RUNS.isEmpty() && level != null) {
                still(minecraft);
            }
            return;
        }
        if (level == null || minecraft.m_91104_()) {
            return;
        }
        clock++;
        ALONE.values().removeIf(at -> clock - at > NikaWake.whiteOver());
        if (RUNS.isEmpty()) {
            restore();
            return;
        }
        RUNS.values().removeIf(run -> clock - run.born > NikaWake.OVER || clock < run.born || level.m_6815_(run.user) == null);
        for (Run run : RUNS.values()) {
            if (level.m_6815_(run.user) instanceof Player player) {
                show(level, player, run, (int) (clock - run.born));
            }
        }
        cinema(minecraft);
    }

    /** What is seen around the body on this tick of it. */
    static void show(ClientLevel level, Player player, Run run, int t) {
        Vec3 feet = player.m_20182_();
        Random seeded = new Random(run.user * 31L + run.born);
        if (t == NikaWake.LANDS) {
            double a = Math.toRadians(run.yaw);
            for (int i = 0; i < PieceFx.count(16); i++) {
                double round = RANDOM.nextDouble() * Math.PI * 2.0;
                double back = 0.2 + RANDOM.nextDouble() * 1.4;
                Vec3 at = feet.m_82520_(Math.sin(a) * back + Math.cos(round) * 0.4, 0.08, -Math.cos(a) * back + Math.sin(round) * 0.4);
                PieceFx.at(PieceFx.PUFF, false, 14 + RANDOM.nextInt(10), at)
                    .velocity(new Vec3(Math.cos(round) * 0.07, 0.015 + RANDOM.nextDouble() * 0.02, Math.sin(round) * 0.07))
                    .colors(DUST_FROM, DUST_TO).size(0.18, 0.55).drag(0.88).bloom(2).spawn();
            }
        }
        for (int i = 0; i < NikaWake.STRANDS.length; i++) {
            long seed = seeded.nextLong();
            if (t == NikaWake.STRANDS[i]) {
                HakiBolts.sparks(level, player, feet.f_82479_, feet.f_82480_ + 0.35, feet.f_82481_, ConquerorStorm.blast(5.0, 2, -0.35, seed, 0.8), 0.0,
                    0.6F + 0.1F * i);
            }
        }
        if (t >= NikaWake.CROUCH && t < NikaWake.TURN + 3) {
            double hot = NikaWake.flushed(t);
            steam(feet, PieceFx.count((float) (0.5 + 2.0 * hot)), 0.03 + 0.03 * hot);
            for (int pump : NikaWake.PUMPS) {
                if (t == pump + 1) {
                    steam(feet, PieceFx.count(22), 0.11);
                }
            }
        }
    }

    /** {@code n} wisps of steam off a crouched body, let go at {@code speed}. */
    static void steam(Vec3 feet, int n, double speed) {
        for (int i = 0; i < n; i++) {
            double a = RANDOM.nextDouble() * Math.PI * 2.0;
            double out = 0.25 + RANDOM.nextDouble() * 0.35;
            Vec3 at = feet.m_82520_(Math.cos(a) * out, 0.2 + RANDOM.nextDouble() * 1.1, Math.sin(a) * out);
            PieceFx.at(PieceFx.STEAM, false, 16 + RANDOM.nextInt(16), at)
                .velocity(new Vec3(Math.cos(a) * speed, 0.03 + RANDOM.nextDouble() * 0.05, Math.sin(a) * speed))
                .colors(STEAM_FROM, STEAM_TO).size(0.14 + RANDOM.nextDouble() * 0.12, 0.6 + RANDOM.nextDouble() * 0.4).drag(0.91).wander(0.004)
                .bloom(3).spawn();
        }
    }

    // -------------------------------------------------------------------------------------------------- one's own body

    /** One's own body neither turns nor slides. */
    static void still(Minecraft minecraft) {
        Run own = own();
        LocalPlayer self = minecraft.f_91074_;
        if (own == null || self == null || !holds()) {
            return;
        }
        Vec3 motion = self.m_20184_();
        self.m_20334_(0.0, motion.f_82480_, 0.0);
        face(self, own.yaw);
    }

    static void face(LocalPlayer self, float yaw) {
        self.m_146922_(yaw);
        self.f_19859_ = yaw;
        self.m_146926_(0.0F);
        self.f_19860_ = 0.0F;
    }

    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            Run own = own();
            if (own != null && holds()) {
                face(Minecraft.m_91087_().f_91074_, own.yaw);
            }
        } else if (!BARE.isEmpty()) {
            // a body begun and never finished (another mod left it out): everything back where it was
            for (Player player : new ArrayList<>(BARE.keySet())) {
                dress(player);
            }
            RubberBody.end();
        }
    }

    // -------------------------------------------------------------------------------------------------- the camera

    /** Through the body's own eyes, then from outside; the player's own camera back at the end. */
    static void cinema(Minecraft minecraft) {
        Run own = own();
        if (own == null || !holds()) {
            restore();
            return;
        }
        if (saved == null) {
            saved = minecraft.f_91066_.m_92176_();
        }
        CameraType now = NikaWake.within(clock - own.born) ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK;
        if (minecraft.f_91066_.m_92176_() != now) {
            minecraft.f_91066_.m_92157_(now);
        }
    }

    static void restore() {
        if (saved != null) {
            Minecraft.m_91087_().f_91066_.m_92157_(saved);
            saved = null;
        }
    }

    public static boolean filming() {
        return holds();
    }

    private static final double[] CAM = new double[3];
    private static final double[] AIM = new double[3];
    private static final double[] EYE = new double[4];

    static Vec3 place(Vec3 feet, float yaw, double right, double up, double ahead) {
        double a = Math.toRadians(yaw);
        return feet.m_82520_(-Math.cos(a) * right - Math.sin(a) * ahead, up, -Math.sin(a) * right + Math.cos(a) * ahead);
    }

    /** One's own camera's place and what it looks at (null from within: the eye's own angles count), or null when it is the player's own. */
    static Vec3[] current(Entity entity, float partial) {
        Run own = own();
        if (own == null || entity == null || entity.m_19879_() != own.user || !holds()) {
            return null;
        }
        double t = time(own, partial);
        Vec3 feet = entity.m_20318_(partial);
        if (NikaWake.within(clock - own.born)) {
            NikaWake.eye(Math.min(t, NikaWake.SHUT), EYE);
            return new Vec3[] {DragonCamera.shot(entity, feet.m_82520_(0.0, 0.6, 0.0), place(feet, own.yaw, 0.0, EYE[1], -EYE[0])), null};
        }
        NikaWake.shot(t, CAM, AIM);
        Vec3 aim = place(feet, own.yaw, AIM[0], AIM[1], AIM[2]);
        return new Vec3[] {DragonCamera.shot(entity, aim, place(feet, own.yaw, CAM[0], CAM[1], CAM[2])), aim};
    }

    /** client/dragon/DragonCamera: one's own camera through the awakening, or null. */
    public static Vec3 camera(Entity entity, float partial) {
        Vec3[] shot = current(entity, partial);
        return shot == null ? null : shot[0];
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Run own = own();
        float partial = (float) event.getPartialTick();
        Vec3[] shot = own == null ? null : current(Minecraft.m_91087_().f_91074_, partial);
        if (shot == null) {
            return;
        }
        if (shot[1] == null) {
            event.setYaw(own.yaw);
            event.setPitch((float) EYE[2]);
            event.setRoll((float) EYE[3]);
            return;
        }
        Vec3 to = shot[1].m_82546_(shot[0]);
        double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
        if (flat < 1.0E-4) {
            return;
        }
        double t = time(own, partial);
        double shaken = NikaWake.shock(t) * 1.6;
        event.setYaw((float) (Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_)) + shaken * Math.sin(t * 2.7)));
        event.setPitch((float) Math.max(-89.0, Math.min(89.0, -Math.toDegrees(Math.atan2(to.f_82480_, flat)) + shaken * Math.sin(t * 3.4 + 1.0))));
        event.setRoll((float) (shaken * 0.7 * Math.sin(t * 2.2 + 2.0)));
    }

    /** No hand in the closing eyes. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent event) {
        if (holds()) {
            event.setCanceled(true);
        }
    }

    /** The bars, the hotbar and the panels are out of the way; the eyelids and the chat stay. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void bars(RenderGuiOverlayEvent.Pre event) {
        if (!holds()) {
            return;
        }
        if (event.getOverlay() != VanillaGuiOverlay.CHAT_PANEL.type() && !event.getOverlay().id().m_135815_().equals("hexpiece_daze")) {
            event.setCanceled(true);
        }
    }

    // -------------------------------------------------------------------------------------------------- the body

    /** What a body wears and holds, kept while it is drawn without it, and the way it was turned. */
    record Bare(List<ItemStack> armour, List<ItemStack> hand, int slot, List<ItemStack> off, float[] turns) {
    }

    private static final Map<Player, Bare> BARE = new IdentityHashMap<>();

    /** {@code things} taken out of their places, in order. */
    public static List<ItemStack> take(List<ItemStack> places) {
        List<ItemStack> things = new ArrayList<>(places);
        for (int i = 0; i < places.size(); i++) {
            places.set(i, ItemStack.f_41583_);
        }
        return things;
    }

    /** Those {@code things} back where they came from. */
    public static void put(List<ItemStack> places, List<ItemStack> things) {
        for (int i = 0; i < things.size() && i < places.size(); i++) {
            places.set(i, things.get(i));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void before(RenderPlayerEvent.Pre event) {
        if (RUNS.isEmpty()) {
            return;
        }
        Player player = event.getEntity();
        Run run = RUNS.get(player.m_19879_());
        if (run == null || BARE.containsKey(player)) {
            return;
        }
        double t = time(run, event.getPartialTick());
        if (t >= NikaWake.OVER) {
            return;
        }
        Inventory pack = player.m_150109_();
        int slot = pack.f_35977_;
        List<ItemStack> hand = slot >= 0 && slot < pack.f_35974_.size() ? pack.f_35974_.subList(slot, slot + 1) : List.of();
        BARE.put(player, new Bare(take(pack.f_35975_), take(hand), slot, take(pack.f_35976_), new float[] {player.f_20883_, player.f_20884_,
            player.f_20885_, player.f_20886_, player.m_146909_(), player.f_19860_}));
        player.f_20883_ = run.yaw;
        player.f_20884_ = run.yaw;
        player.f_20885_ = run.yaw;
        player.f_20886_ = run.yaw;
        player.m_146926_(0.0F);
        player.f_19860_ = 0.0F;
        RubberBody.begin(event.getPoseStack(), run.yaw, NikaWake.rubber(t) ? point -> NikaWake.warp(t, point) : null, NikaWake.flushed(t));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void after(RenderPlayerEvent.Post event) {
        if (BARE.containsKey(event.getEntity())) {
            dress(event.getEntity());
            RubberBody.end();
        }
    }

    private static void dress(Player player) {
        Bare bare = BARE.remove(player);
        if (bare == null) {
            return;
        }
        Inventory pack = player.m_150109_();
        put(pack.f_35975_, bare.armour);
        put(pack.f_35976_, bare.off);
        if (bare.slot >= 0 && bare.slot < pack.f_35974_.size()) {
            put(pack.f_35974_.subList(bare.slot, bare.slot + 1), bare.hand);
        }
        player.f_20883_ = bare.turns[0];
        player.f_20884_ = bare.turns[1];
        player.f_20885_ = bare.turns[2];
        player.f_20886_ = bare.turns[3];
        player.m_146926_(bare.turns[4]);
        player.f_19860_ = bare.turns[5];
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RUNS.clear();
        ALONE.clear();
        restore();
    }
}
