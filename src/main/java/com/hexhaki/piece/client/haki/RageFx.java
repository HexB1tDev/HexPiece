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

import com.hexhaki.HexHaki;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.client.BodyLock;
import com.hexhaki.piece.client.dragon.DragonCamera;
import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.gear.NikaWakeFx;
import com.hexhaki.piece.client.render.Bulk;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.family.ChildRules;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.RageArt;
import com.hexhaki.piece.haki.RageScene;
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.style.StyleShow;
import com.hexhaki.piece.ui.RageView;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A death in the family as it is seen (haki/RageScene, server/Rage), and the Rage it leaves. The scene is filmed from outside from its first
 * tick to its last, the player's own keys, look and hands held through it (client/BodyLock); the game's own body of the lost one is not
 * drawn, theirs is (haki/RageArt), and nothing of the world is heard until it breaks out. In Rage the Conqueror's lightning leaps off the
 * body at random and the head twitches, on every screen; one's own view jerks a little with it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class RageFx {
    private static final Random RANDOM = new Random();
    /** Everything of it is seen from this near (blocks). */
    static final double SEEN = 96.0;
    /** In Rage: the lightning's shortest and longest wait (ticks). */
    static final int SOONEST = 14;
    static final int LATEST = 62;

    /** One scene: whose, who died and where, the way the player faces, when it began (on {@link #clock}). */
    static final class Run {
        final int user;
        final int lost;
        final float yaw;
        final long born;
        final int seed;
        final int who;
        final Vec3 at;
        final float turned;
        /** The lost one as they look: their skin (null: no one to be seen), their arms, their size, their name. */
        ResourceLocation skin;
        boolean slim = true;
        double size = 1.0;
        String name = "";
        int rock = 0x7A6A55;

        Run(S2CUoFx m) {
            this.user = m.user();
            this.lost = m.id();
            this.yaw = m.ax();
            this.born = clock - Math.round(m.size());
            this.seed = m.ticks();
            this.who = Math.round(m.bx());
            this.at = new Vec3(m.x(), m.y(), m.z());
            this.turned = m.ay();
        }

        double time(float partial) {
            return clock - this.born + partial;
        }
    }

    private static final Map<Integer, Run> RUNS = new HashMap<>();
    /** Those in Rage, and when the lightning next leaps off each. */
    private static final Map<Integer, Long> RAGING = new HashMap<>();
    private static long clock;
    /** The player's own camera, before the scene took it over. */
    private static CameraType saved;

    private RageFx() {
    }

    // -------------------------------------------------------------------------------------------------- the server's word

    public static void accept(S2CUoFx m) {
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        if (m.kind() == RageScene.RAGING) {
            if (m.ticks() <= 0) {
                RAGING.remove(m.user());
            } else if (RAGING.putIfAbsent(m.user(), clock + LATEST) != null || m.id() > 0) {
                if (m.id() > 0 && level.m_6815_(m.user()) instanceof Player player) {
                    leap(level, player, 9.0, 9, 0.7, 1.0F);
                }
            }
            return;
        }
        boolean self = minecraft.f_91074_ != null && minecraft.f_91074_.m_19879_() == m.user();
        if (m.kind() == RageScene.OFF) {
            RUNS.remove(m.user());
            if (self) {
                restore();
            }
            return;
        }
        Run run = new Run(m);
        if (level.m_6815_(run.lost) instanceof LivingEntity lost) {
            look(minecraft, run, lost);
        }
        Entity body = level.m_6815_(run.user);
        if (body != null) {
            BlockPos under = body.m_20183_().m_7495_();
            int c = level.m_8055_(under).m_284242_(level, under).f_283871_;
            run.rock = c == 0 ? run.rock : c;
        }
        RUNS.put(run.user, run);
        if (self) {
            BodyLock.free();
            minecraft.m_91106_().m_120386_(null, null); // everything falls silent
            cinema(minecraft);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void look(Minecraft minecraft, Run run, LivingEntity lost) {
        EntityRenderer renderer = minecraft.m_91290_().m_114382_(lost);
        run.skin = renderer == null ? null : renderer.m_5478_(lost);
        run.slim = !(lost instanceof Child);
        run.size = lost instanceof Child child ? ChildRules.height(child.days()) / 2.0F * com.hexhaki.piece.npc.Stature.height(child.female()) : 1.0;
        run.name = lost.m_7755_().getString();
    }

    static Run own() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return RUNS.isEmpty() || self == null ? null : RUNS.get(self.m_19879_());
    }

    /** Whether one's own body is held by the scene: no key does anything (client/BodyLock), and the camera is the scene's. */
    public static boolean holds() {
        Run own = own();
        return own != null && clock - own.born < RageScene.OVER;
    }

    /** Whether the body {@code id} is in the scene: it holds neither a sword's guard nor a gun's. */
    public static boolean held(int id) {
        return !RUNS.isEmpty() && RUNS.containsKey(id);
    }

    // -------------------------------------------------------------------------------------------------- the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        dressed();
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (event.phase == TickEvent.Phase.START || level == null || minecraft.m_91104_()) {
            return;
        }
        clock++;
        for (int id : new HashSet<>(RAGING.keySet())) {
            rages(level, id);
        }
        if (RUNS.isEmpty()) {
            restore();
            return;
        }
        RUNS.values().removeIf(run -> clock - run.born > RageScene.OVER || clock < run.born || level.m_6815_(run.user) == null);
        for (Run run : RUNS.values()) {
            if (level.m_6815_(run.user) instanceof Player player) {
                show(level, player, run, (int) (clock - run.born));
            }
        }
        cinema(minecraft);
    }

    /** The lightning off a body in Rage, now and then; and the layer its head twitches on. */
    static void rages(ClientLevel level, int id) {
        if (!(level.m_6815_(id) instanceof AbstractClientPlayer player)) {
            return; // out of sight: it goes on once it is back
        }
        twitching(player);
        long next = RAGING.getOrDefault(id, clock);
        if (clock < next || held(id) || !player.m_6084_() || player.m_5833_()) {
            return;
        }
        RAGING.put(id, clock + SOONEST + RANDOM.nextInt(LATEST - SOONEST));
        boolean hard = RANDOM.nextInt(5) == 0;
        leap(level, player, hard ? 6.0 : 3.6, hard ? 3 : 1, hard ? 0.45 : 0.3, hard ? 0.55F : 0.3F);
    }

    static void leap(ClientLevel level, Player player, double far, int count, double size, float loud) {
        HakiBolts.sparks(level, player, player.m_20185_(), player.m_20186_() + RageScene.CHEST, player.m_20189_(),
            ConquerorStorm.blast(far, count, -RageScene.CHEST, RANDOM.nextLong(), size), 0.0, loud);
    }

    /** What is let go round the body on this tick of the scene. */
    static void show(ClientLevel level, Player player, Run run, int t) {
        boolean self = player == Minecraft.m_91087_().f_91074_;
        if (self) {
            for (double[] beat : RageScene.HEART) {
                if (t == (int) beat[0]) {
                    SoundEvent heart = net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(HEART);
                    if (heart != null) {
                        level.m_7785_(player.m_20185_(), player.m_20186_() + 1.0, player.m_20189_(), heart, SoundSource.PLAYERS, (float) (1.6 * beat[1]), 0.85F, false);
                    }
                }
            }
        }
        for (int i = 0; i < RageScene.BOLTS.length; i++) {
            if (t == (int) RageScene.BOLTS[i][0]) {
                double size = RageScene.BOLTS[i][3];
                HakiBolts.sparks(level, player, player.m_20185_(), player.m_20186_() + RageScene.CHEST, player.m_20189_(),
                    RageScene.bolts(i, away(player, run), Math.toRadians(run.yaw), run.seed), size > 0.55 ? 2.2 * size : 0.0, (float) Math.min(1.0, 0.35 + size));
            }
        }
        if (t == RageScene.SCREAM + 1 || t == RageScene.SURGE + 1) {
            dust(player, run, t > RageScene.SURGE ? 0.34 : 0.22, PieceFx.count(t > RageScene.SURGE ? 46 : 26));
        }
    }

    /** The dust the wind takes off the ground: thin, soft and quickly gone. */
    private static void dust(Player player, Run run, double speed, int n) {
        Vec3 feet = player.m_20182_();
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + RANDOM.nextDouble()) / n;
            double out = 0.8 + RANDOM.nextDouble() * 0.8;
            double go = speed * (0.6 + 0.7 * RANDOM.nextDouble());
            PieceFx.at(PieceFx.PUFF, false, 16 + RANDOM.nextInt(14), feet.m_82520_(Math.cos(a) * out, 0.1 + RANDOM.nextDouble() * 0.3, Math.sin(a) * out))
                .velocity(new Vec3(Math.cos(a) * go, 0.02 + RANDOM.nextDouble() * 0.05, Math.sin(a) * go)).colors(0x66CFC3AE, 0x00CFC3AE).size(0.3, 1.1).drag(0.9)
                .bloom(2).spawn();
        }
    }

    /** How far ahead of the player the lost one lay (blocks); out of sight, where they would have. */
    static double away(Entity player, Run run) {
        return run.skin == null ? 2.6 : Math.hypot(run.at.f_82479_ - player.m_20185_(), run.at.f_82481_ - player.m_20189_());
    }

    // -------------------------------------------------------------------------------------------------- nothing is heard

    static final ResourceLocation HEART = ResourceLocation.m_214293_("minecraft", "entity.warden.heartbeat");

    static final ResourceLocation SNAP = HexHaki.id("piece.hie.crack");

    /** Until it breaks out only the heart is heard (and what snaps). */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void silence(PlaySoundEvent event) {
        Run own = own();
        if (own != null && RageScene.hushed(own.time(0.0F)) && event.getSound() != null && !HEART.equals(event.getSound().m_7904_())
            && !SNAP.equals(event.getSound().m_7904_())) {
            event.setSound(null);
        }
    }

    // -------------------------------------------------------------------------------------------------- one's own body

    /** One's own body neither turns nor slides. */
    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent event) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (event.phase != TickEvent.Phase.START || self == null || !holds()) {
            return;
        }
        float yaw = own().yaw;
        Vec3 motion = self.m_20184_();
        self.m_20334_(0.0, motion.f_82480_, 0.0);
        self.m_146922_(yaw);
        self.f_19859_ = yaw;
        self.m_146926_(0.0F);
        self.f_19860_ = 0.0F;
    }

    /** What a body in the scene holds, out of the picture while it is drawn, and the way it was turned. */
    record Bare(List<ItemStack> hand, int slot, List<ItemStack> off, float[] turns) {
    }

    private static final Map<Player, Bare> BARE = new IdentityHashMap<>();

    /** Its hands empty, the whole body turned to the one it lost. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void before(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        Run run = RUNS.isEmpty() ? null : RUNS.get(player.m_19879_());
        if (run == null || BARE.containsKey(player) || run.time(event.getPartialTick()) >= RageScene.OVER) {
            return;
        }
        Inventory pack = player.m_150109_();
        int slot = pack.f_35977_;
        List<ItemStack> hand = slot >= 0 && slot < pack.f_35974_.size() ? pack.f_35974_.subList(slot, slot + 1) : List.of();
        BARE.put(player, new Bare(NikaWakeFx.take(hand), slot, NikaWakeFx.take(pack.f_35976_), new float[] {player.f_20883_, player.f_20884_, player.f_20885_,
            player.f_20886_, player.m_146909_(), player.f_19860_}));
        player.f_20883_ = run.yaw;
        player.f_20884_ = run.yaw;
        player.f_20885_ = run.yaw;
        player.f_20886_ = run.yaw;
        player.m_146926_(0.0F);
        player.f_19860_ = 0.0F;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void after(RenderPlayerEvent.Post event) {
        dress(event.getEntity());
    }

    private static void dress(Player player) {
        Bare bare = BARE.remove(player);
        if (bare == null) {
            return;
        }
        Inventory pack = player.m_150109_();
        NikaWakeFx.put(pack.f_35976_, bare.off);
        if (bare.slot >= 0 && bare.slot < pack.f_35974_.size()) {
            NikaWakeFx.put(pack.f_35974_.subList(bare.slot, bare.slot + 1), bare.hand);
        }
        player.f_20883_ = bare.turns[0];
        player.f_20884_ = bare.turns[1];
        player.f_20885_ = bare.turns[2];
        player.f_20886_ = bare.turns[3];
        player.m_146926_(bare.turns[4]);
        player.f_19860_ = bare.turns[5];
    }

    /** Whatever drew a body and never came to its end is put right before anything else reads it. */
    static void dressed() {
        if (!BARE.isEmpty()) {
            List.copyOf(BARE.keySet()).forEach(RageFx::dress);
        }
    }

    /** The game's own body of the lost one is out of the picture while the scene has them. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void lost(RenderLivingEvent.Pre<?, ?> event) {
        if (!RUNS.isEmpty()) {
            int id = event.getEntity().m_19879_();
            for (Run run : RUNS.values()) {
                if (run.lost == id && run.skin != null) {
                    event.setCanceled(true);
                    return;
                }
            }
        }
    }

    // -------------------------------------------------------------------------------------------------- the camera

    static void cinema(Minecraft minecraft) {
        if (!holds()) {
            restore();
            return;
        }
        if (saved == null) {
            saved = minecraft.f_91066_.m_92176_();
        }
        if (minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK) {
            minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
        }
    }

    static void restore() {
        if (saved != null) {
            Minecraft.m_91087_().f_91066_.m_92157_(saved);
            saved = null;
        }
    }

    private static final double[] CAM = new double[3];
    private static final double[] AIM = new double[3];

    static Vec3 place(Vec3 feet, float yaw, double[] at) {
        double a = Math.toRadians(yaw);
        return feet.m_82520_(-Math.cos(a) * at[0] - Math.sin(a) * at[2], at[1], -Math.sin(a) * at[0] + Math.cos(a) * at[2]);
    }

    /** One's own camera's place and what it looks at, or null when it is the player's own. */
    static Vec3[] current(Entity entity, float partial) {
        Run own = own();
        if (own == null || entity == null || entity.m_19879_() != own.user || !holds()) {
            return null;
        }
        RageScene.camera(own.time(partial), away(entity, own), CAM, AIM);
        Vec3 feet = entity.m_20318_(partial);
        Vec3 aim = place(feet, own.yaw, AIM);
        return new Vec3[] {DragonCamera.shot(entity, aim, place(feet, own.yaw, CAM)), aim};
    }

    /** client/dragon/DragonCamera: one's own camera through the scene, or null. */
    public static Vec3 camera(Entity entity, float partial) {
        Vec3[] shot = current(entity, partial);
        return shot == null ? null : shot[0];
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        float partial = (float) event.getPartialTick();
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        Vec3[] shot = current(self, partial);
        if (shot == null) {
            if (self != null && RAGING.containsKey(self.m_19879_()) && self.m_9236_() != null
                && RageScene.twitch(self.m_19879_(), self.m_9236_().m_46467_() + partial, JERK)) {
                event.setRoll(event.getRoll() + (float) (0.22 * JERK[2])); // one's own look is never turned, only jolted
            }
            return;
        }
        Vec3 to = shot[1].m_82546_(shot[0]);
        double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
        if (flat < 1.0E-4) {
            return;
        }
        double t = own().time(partial);
        double shaken = RageScene.shaken(t) * 2.2;
        event.setYaw((float) (Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_)) + shaken * Math.sin(t * 2.7)));
        event.setPitch((float) Math.max(-89.0, Math.min(89.0, -Math.toDegrees(Math.atan2(to.f_82480_, flat)) + shaken * Math.sin(t * 3.4 + 1.0))));
        event.setRoll((float) (shaken * 0.7 * Math.sin(t * 2.2 + 2.0)));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent event) {
        if (holds()) {
            event.setCanceled(true);
        }
    }

    /** The bars, the hotbar and the panels are out of the way; the picture's own frame and the chat stay. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void bars(RenderGuiOverlayEvent.Pre event) {
        if (holds() && event.getOverlay() != VanillaGuiOverlay.CHAT_PANEL.type() && !event.getOverlay().id().m_135815_().equals("hexpiece_rage")) {
            event.setCanceled(true);
        }
    }

    // -------------------------------------------------------------------------------------------------- the head's twitch

    private static final ResourceLocation LAYER = HexHaki.id("piece_twitch");
    /** Over every clip's own layer: it adds to whatever the head does. */
    private static final int PRIORITY = 4200;
    private static final double[] JERK = new double[3];

    /** Rage's jerk of the head, added to where the game and the clips have it. */
    static final class Twitch implements IAnimation {
        private final AbstractClientPlayer player;
        private final double[] out = new double[3];

        Twitch(AbstractClientPlayer player) {
            this.player = player;
        }

        private boolean now(float partial) {
            int id = this.player.m_19879_();
            return RAGING.containsKey(id) && !held(id) && this.player.m_9236_() != null
                && RageScene.twitch(id, this.player.m_9236_().m_46467_() + partial, this.out);
        }

        @Override
        public void tick() {
        }

        @Override
        public boolean isActive() {
            return this.now(0.0F) || this.now(1.0F);
        }

        @Override
        public Vec3f get3DTransform(String part, TransformType type, float partial, Vec3f value) {
            if (type != TransformType.ROTATION || !"head".equals(part) || !this.now(partial)) {
                return value;
            }
            return new Vec3f(value.getX() + (float) Math.toRadians(this.out[1]), value.getY() + (float) Math.toRadians(this.out[0]),
                value.getZ() + (float) Math.toRadians(this.out[2]));
        }

        @Override
        public void setupAnim(float partial) {
        }
    }

    /** {@code player}'s twitch layer, made once per player object. */
    static void twitching(AbstractClientPlayer player) {
        PlayerAnimationAccess.PlayerAssociatedAnimationData data = PlayerAnimationAccess.getPlayerAssociatedData(player);
        if (data.get(LAYER) == null) {
            ModifierLayer<IAnimation> layer = new ModifierLayer<>();
            layer.setAnimation(new Twitch(player));
            PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(PRIORITY, layer);
            data.set(LAYER, layer);
        }
    }

    // -------------------------------------------------------------------------------------------------- what is drawn

    private static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        org.joml.Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    /** The lost one's skin through the game's own see-through body type, lit as the ground they stood on is. */
    private static final class Skin implements AstralArt.Skin {
        final float[] m = new float[12];
        final float[] n = new float[9];
        VertexConsumer out;
        int light;
        boolean shaded;

        @Override
        public void quad(double[] xyz, float[] uv, int argb, double nx, double ny, double nz) {
            for (int k = 0; k < 4; k++) {
                Bulk.vertex(this.out, this.m, this.n, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2], ((argb >>> 16) & 255) / 255.0F,
                    ((argb >>> 8) & 255) / 255.0F, (argb & 255) / 255.0F, ((argb >>> 24) & 255) / 255.0F, uv[k * 2], uv[k * 2 + 1],
                    net.minecraft.client.renderer.texture.OverlayTexture.f_118083_, this.light, this.shaded ? (float) nx : 0.0F, this.shaded ? (float) ny : 1.0F,
                    this.shaded ? (float) nz : 0.0F);
            }
        }
    }

    private static final Writer SINK = new Writer();
    private static final Skin SKIN = new Skin();
    private static final float[][] POSE = new float[8][8];

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || RUNS.isEmpty() || level == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            for (Run run : RUNS.values()) {
                Entity player = level.m_6815_(run.user);
                if (player == null || player.m_20238_(cam) > SEEN * SEEN) {
                    continue;
                }
                double t = run.time(partial);
                Vec3 at = player.m_20318_(partial).m_82546_(cam);
                double yaw = Math.toRadians(run.yaw);
                Vec3 body = run.at.m_82546_(cam);
                double before = RageArt.before(run.size);
                StyleShow.Place lies = new StyleShow.Place(body.f_82479_, body.f_82480_, body.f_82481_, Math.toRadians(run.turned));
                StyleShow.Place stands = new StyleShow.Place(at.f_82479_ - Math.sin(yaw) * before, at.f_82480_, at.f_82481_ + Math.cos(yaw) * before, yaw + Math.PI);
                AstralArt.slim = run.slim;
                // the skins first, their type ended before the light's is asked for: the game's shared builder holds one at a time
                if (run.skin != null && t < RageScene.GONE) {
                    RenderType type = RenderType.m_110473_(run.skin);
                    Bulk.read(pose.m_85850_(), SKIN.m, SKIN.n);
                    SKIN.out = buffers.m_6299_(type);
                    SKIN.light = light(level, run.at);
                    SKIN.shaded = true;
                    RageArt.lost(SKIN, lies, t, run.size, POSE);
                    SKIN.light = 0xF000F0;
                    SKIN.shaded = false;
                    RageArt.memory(SKIN, null, stands, t, run.size, POSE);
                    buffers.m_109912_(type);
                    SKIN.out = null;
                }
                RenderType type = RenderType.m_269166_();
                SINK.buffer = buffers.m_6299_(type);
                if (run.skin != null) {
                    RageArt.memory(null, SINK, stands, t, run.size, POSE);
                    RageArt.motes(SINK, lies.x(), lies.y(), lies.z(), lies.yaw(), stands.x(), stands.y(), stands.z(), t, run.size, run.seed & 0xFFFF);
                }
                RageArt.tears(SINK, at.f_82479_, at.f_82480_, at.f_82481_, yaw, t, run.seed & 0xFFFF);
                RageArt.rocks(SINK, at.f_82479_, at.f_82480_, at.f_82481_, t, run.rock, run.seed & 0xFFFF);
                RageArt.wind(SINK, at.f_82479_, at.f_82480_, at.f_82481_, t, RageScene.wind(t), run.seed & 0xFFFF);
                RageArt.burst(SINK, at.f_82479_, at.f_82480_, at.f_82481_, t - RageScene.SCREAM, 0.7, run.seed & 0xFFFF);
                RageArt.burst(SINK, at.f_82479_, at.f_82480_, at.f_82481_, t - RageScene.SURGE, 1.0, (run.seed & 0xFFFF) + 1);
                buffers.m_109912_(type);
                SINK.buffer = null;
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a player's grief could not be drawn", failure);
            RUNS.clear();
        } finally {
            AstralArt.slim = false;
        }
    }

    /** The light where the lost one stood. */
    private static int light(ClientLevel level, Vec3 at) {
        return net.minecraft.client.renderer.LevelRenderer.m_109541_(level, BlockPos.m_274561_(at.f_82479_, at.f_82480_ + 0.6, at.f_82481_));
    }

    // -------------------------------------------------------------------------------------------------- the picture's frame

    static void draw(net.minecraft.client.gui.GuiGraphics graphics, int width, int height, float partial) {
        Run own = own();
        if (own != null && holds()) {
            RageView.paint(new com.hexhaki.piece.client.ui.GuiCanvas(graphics, Minecraft.m_91087_().f_91062_, null), width, height, own.time(partial), own.name,
                own.skin == null ? "" : RageScene.line(own.who, own.seed));
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerRageOverlay(RegisterGuiOverlaysEvent event) {
            event.registerBelowAll("hexpiece_rage", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RUNS.clear();
        RAGING.clear();
        restore();
    }
}
