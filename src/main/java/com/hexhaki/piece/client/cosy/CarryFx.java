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

import com.hexhaki.client.anim.HakiAnimations;
import com.hexhaki.piece.client.PieceClient;
import com.hexhaki.piece.client.family.FamilyClient;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.npc.Bubbles;
import com.hexhaki.piece.client.npc.CosyLook;
import com.hexhaki.piece.client.render.FemaleFigure;
import com.hexhaki.piece.cosy.CarryArt;
import com.hexhaki.piece.cosy.CarryScene;
import com.hexhaki.piece.cosy.CosyBody;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.cosy.CradleScene;
import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.family.ChildRules;
import com.hexhaki.piece.network.C2SCarry;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CCarry;
import com.hexhaki.piece.npc.Blinks;
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Stature;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * One in another's arms as every client sees them (server/CarryServer tells: S2CCarry). The player is drawn by the game, walking, running and
 * jumping, their arms held by a clip of the arms alone ({@link CarryScene#CLIP}); whoever lies in them is drawn here, from the player's own
 * place and the way their body faces, tick for tick (cosy/CarryScene). To the player's own eyes the arms are drawn here as well, and nothing
 * else of them; whoever they hold follows their look, a little behind it. A click at nothing in particular is a kiss, a sneaking one sets
 * them down; nothing is hit and nothing held is used meanwhile. A little one of theirs sits on their arm (cosy/CradleScene): it is drawn by
 * its own renderer, put where {@link #held} has it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class CarryFx {
    static final double SEEN = 96.0;
    /** The server's word not heard for so long: over (ticks). */
    static final int LOST = 70;
    /** To the player's own eyes: how far whoever they hold falls behind the look (degrees), and how fast they come round after it (a tick). */
    static final double BEHIND = 24.0;
    static final double AFTER = 0.14;

    private static final ResourceLocation WHITE = ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png");

    /** One of them in the other's arms. */
    static final class Run {
        final int player;
        final int npc;
        int seed;
        int age;
        int gone = -1;
        int kiss = -1;
        /** What the player's Conqueror's Haki is doing and for how long (CarryScene), and whether it answers its key. */
        int will;
        int since;
        boolean ready;
        /** How close they press for it, and how much they look at what it did; each as it was a tick before. */
        double close;
        double closeWas;
        double look;
        double lookWas;
        long heard;
        boolean clip;
        /** Where they stood when they were picked up, and will stand when they are set down, from the player's feet. */
        Vec3 from = Vec3.f_82478_;
        boolean near;
        /** The way they are held to the player's own eyes (degrees), and as it was a tick before. */
        double way;
        double was;
        final double[] c = new double[CosyScene.CHANNELS];
        final double[] legs = new double[CosyStand.LEGS];
        final double[] axes = new double[9];
        final double[] at = new double[3];
        /** Whether it is a little one, and its place in the arms (cosy/CradleScene). */
        final boolean little;
        final double[] place = new double[CradleScene.PLACE];

        Run(int player, int npc, boolean little) {
            this.player = player;
            this.npc = npc;
            this.little = little;
        }

        int rock() {
            return this.little ? CradleScene.ROCK : CarryScene.KISS;
        }
    }

    /** By the players' ids. */
    private static final Map<Integer, Run> RUNS = new HashMap<>();
    private static final SceneInk INK = new SceneInk();
    private static long clock;
    private static boolean upright;

    private CarryFx() {
    }

    static Run own() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self == null || RUNS.isEmpty() ? null : RUNS.get(self.m_19879_());
    }

    /** Whether one's own arms are full: no ability, no blow, nothing in the hands (client/BodyLock). */
    public static boolean holds() {
        return own() != null;
    }

    /** Whether one's own Conqueror's Haki answers its key with somebody in the arms (server/CarryServer.wills). */
    public static boolean ready() {
        Run own = own();
        return own != null && own.ready;
    }

    /** Whether {@code player}'s hands are full: nothing is drawn in them (mixin/client/FullHandsMixin, SwordLayer, GunLayer). */
    public static boolean full(Entity player) {
        return !RUNS.isEmpty() && RUNS.containsKey(player.m_19879_());
    }

    // ------------------------------------------------------------------------------------------------------ the server's word

    public static void accept(S2CCarry m) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        Run run = RUNS.get(m.player());
        if (!m.on()) {
            if (run != null && run.npc == m.npc()) {
                over(run);
                RUNS.remove(m.player());
            }
            return;
        }
        if (level == null) {
            return;
        }
        if (run == null || run.npc != m.npc()) {
            run = new Run(m.player(), m.npc(), level.m_6815_(m.npc()) instanceof Child);
            RUNS.put(run.player, run);
            if (m.age() < 3 && level.m_6815_(run.npc) instanceof LivingEntity npc && level.m_6815_(run.player) instanceof LivingEntity player) {
                run.from = npc.m_20182_().m_82546_(player.m_20182_());
                run.near = true;
            }
            if (level.m_6815_(run.player) instanceof LivingEntity player) {
                run.way = run.was = player.m_146908_();
            }
        }
        run.seed = m.seed();
        run.heard = clock;
        run.ready = m.ready();
        if (run.will != m.will() || Math.abs(run.since - m.since()) > 6) {
            run.will = m.will();
            run.since = m.since();
        }
        if (Math.abs(run.age - m.age()) > 6) {
            run.age = m.age();
        }
        if (run.gone < 0 && m.gone() >= 0) {
            run.gone = m.gone();
            run.near = false; // (where they will stand is where the server has them now)
            animate(run, "__clear__", (int) CarryScene.DOWN);
        }
        if (m.kiss() >= 0 && (run.kiss < 0 || Math.abs(run.kiss - m.kiss()) > 6)) {
            run.kiss = m.kiss();
        }
    }

    private static void animate(Run run, String clip, int fade) {
        HakiAnimations.playRemote(run.player, clip, fade);
    }

    private static void over(Run run) {
        if (run.clip && run.gone < 0) {
            animate(run, "__clear__", 5);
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
        }
        RUNS.values().removeIf(run -> {
            boolean lost = clock - run.heard > LOST || !(level.m_6815_(run.player) instanceof LivingEntity player) || !player.m_6084_();
            if (lost) {
                over(run);
            }
            return lost;
        });
        for (Run run : RUNS.values()) {
            LivingEntity player = (LivingEntity) level.m_6815_(run.player);
            run.age++;
            run.gone = run.gone < 0 ? -1 : run.gone + 1;
            run.kiss = run.kiss < 0 || run.kiss >= run.rock() ? -1 : run.kiss + 1;
            run.since++;
            run.closeWas = run.close;
            run.lookWas = run.look;
            run.close = CarryScene.eased(run.close, CarryScene.wantsClose(run.will, run.since));
            run.look = CarryScene.eased(run.look, CarryScene.wantsLook(run.will, run.since));
            LoveFx.play(level, level.m_6815_(run.npc), LoveSounds.carried(run.little, run.age, run.gone, run.kiss));
            if (!run.clip) {
                run.clip = true;
                animate(run, run.little ? CradleScene.CLIP : CarryScene.CLIP, 9);
            }
            run.was = run.way;
            run.way += Math.IEEEremainder(player.m_146908_() - run.way, 360.0) * AFTER;
            if (run.age <= CarryScene.UP || run.gone >= 0) {
                player.f_20883_ += (float) Math.IEEEremainder(player.m_146908_() - player.f_20883_, 360.0) * 0.5F; // square to them
            }
        }
        LocalPlayer self = minecraft.f_91074_;
        boolean stands = self != null && holds();
        if (self != null && stands != upright) {
            self.setForcedPose(stands ? Pose.STANDING : null);
        }
        upright = stands;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RUNS.clear();
        upright = false;
    }

    // ------------------------------------------------------------------------------------------------------ the clicks

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hands(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (!holds()) {
            return;
        }
        if (!event.isUseItem()) {
            event.setCanceled(true);
            event.setSwingHand(false);
        } else if (self.m_6144_()) {
            event.setCanceled(true);
            event.setSwingHand(false);
            PieceNetwork.toServer(new C2SCarry(C2SCarry.DOWN));
        }
    }

    /** What is left of a right click once a ship's beds and wheels had their say: a door is opened, anything else is a kiss. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void kiss(InputEvent.InteractionKeyMappingTriggered event) {
        Run own = own();
        Minecraft minecraft = Minecraft.m_91087_();
        if (own == null || !event.isUseItem() || event.isCanceled() || useful(minecraft)) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        if (own.kiss < 0 && own.gone < 0) {
            PieceNetwork.toServer(new C2SCarry(C2SCarry.KISS));
        }
    }

    /** Whether the look is on something a click is for: somebody, a bed, a door, a chest. */
    private static boolean useful(Minecraft minecraft) {
        HitResult hit = minecraft.f_91077_;
        if (hit == null || hit.m_6662_() == HitResult.Type.MISS || minecraft.f_91073_ == null) {
            return false;
        }
        if (!(hit instanceof BlockHitResult aimed)) {
            return true;
        }
        BlockState state = minecraft.f_91073_.m_8055_(aimed.m_82425_());
        return state.m_60734_() instanceof BedBlock || state.m_60734_() instanceof DoorBlock || state.m_60734_() instanceof TrapDoorBlock
            || state.m_60734_() instanceof FenceGateBlock || state.m_60750_(minecraft.f_91073_, aimed.m_82425_()) != null;
    }

    /** Nothing that is held is used. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void uses(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() == Minecraft.m_91087_().f_91074_ && holds()) {
            event.setUseItem(Event.Result.DENY);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void uses(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity() == Minecraft.m_91087_().f_91074_ && holds()) {
            event.setCanceled(true);
            event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the moment

    /** Works out {@code run}'s moment and where the player is now ({@code own}: to their own eyes); false if either is not here to be drawn. */
    static boolean moment(Run run, float partial, boolean own) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null || !(level.m_6815_(run.player) instanceof LivingEntity player) || !(level.m_6815_(run.npc) instanceof LivingEntity npc)) {
            return false;
        }
        Vec3 feet = player.m_20318_(partial);
        double yaw;
        if (own) {
            double look = player.f_19859_ + (player.m_146908_() - player.f_19859_) * partial;
            double off = Math.IEEEremainder(run.was + (run.way - run.was) * partial - look, 360.0);
            yaw = look + Math.max(-BEHIND, Math.min(BEHIND, off));
        } else {
            yaw = player.f_20884_ + Math.IEEEremainder(player.f_20883_ - player.f_20884_, 360.0) * partial;
        }
        double a = Math.toRadians(yaw);
        double sin = Math.sin(a);
        double cos = Math.cos(a);
        double[] x = run.axes;
        x[0] = -cos;
        x[1] = 0.0;
        x[2] = -sin;
        x[3] = -sin;
        x[4] = 0.0;
        x[5] = cos;
        x[6] = 0.0;
        x[7] = 1.0;
        x[8] = 0.0;
        // up from where they stood, and down to where they will stand
        double age = run.age + partial;
        double gone = run.gone < 0 ? -1.0 : run.gone + partial;
        double k = run.gone >= 0 ? CosyScene.smooth(gone / CarryScene.DOWN) : run.near ? 1.0 - CosyScene.smooth(age / (CarryScene.UP * 0.7)) : 0.0;
        if (run.gone >= 0) {
            run.from = npc.m_20318_(partial).m_82546_(feet);
        }
        run.at[0] = feet.f_82479_ + (run.from.f_82479_ + sin * CarryScene.BEFORE) * k;
        run.at[1] = feet.f_82480_ + run.from.f_82480_ * k;
        run.at[2] = feet.f_82481_ + (run.from.f_82481_ - cos * CarryScene.BEFORE) * k;
        if (npc instanceof Child child) {
            CradleScene.at(clock % 100_000 + partial, age, gone, run.kiss < 0 ? -1.0 : run.kiss + partial, run.closeWas + (run.close - run.closeWas) * partial, player.f_267362_.m_267590_(partial),
                Math.min(1.0, player.f_267362_.m_267711_(partial)), ChildRules.size(child.days()) * Stature.height(child.female()),
                CradleScene.sit(child.days(), Stature.height(child.female())), own,
                Math.floorMod(run.seed, 997), run.place, run.c);
            return true;
        }
        Build build = CosyLook.build(npc);
        CarryScene.at(clock % 100_000 + partial, age, gone, run.kiss < 0 ? -1.0 : run.kiss + partial, run.closeWas + (run.close - run.closeWas) * partial,
            run.lookWas + (run.look - run.lookWas) * partial, player.f_267362_.m_267590_(partial),
            Math.min(1.0, player.f_267362_.m_267711_(partial)), own, Math.floorMod(run.seed, 997), build.easedWidth(1.0F), build.eased(1.0F), run.c, run.legs);
        return true;
    }

    /** Whether {@code body} is in somebody's arms: drawn, and what it says with it, where they have it. */
    public static boolean carried(Entity body) {
        for (Run run : RUNS.values()) {
            if (run.npc == body.m_19879_()) {
                return true;
            }
        }
        return false;
    }

    /** Whether {@code run} is one's own, seen by one's own eyes. */
    private static boolean inside(Run run) {
        Minecraft minecraft = Minecraft.m_91087_();
        return run == own() && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON;
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    /** Their own renderer leaves whoever is carried to this one. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void partner(RenderLivingEvent.Pre<?, ?> event) {
        if (RUNS.isEmpty()) {
            return;
        }
        for (Run run : RUNS.values()) {
            if (run.npc == event.getEntity().m_19879_() && !run.little) {
                event.setCanceled(true);
                return;
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent event) {
        if (holds()) {
            event.setCanceled(true);
        }
    }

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
                boolean own = inside(run);
                if (!moment(run, partial, own)) {
                    continue;
                }
                if (own && !run.little) {
                    double by = CarryScene.nearer(minecraft.f_91074_.f_19860_ + (minecraft.f_91074_.m_146909_() - minecraft.f_91074_.f_19860_) * partial,
                        Math.toDegrees(Math.atan(1.0 / com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix().m11())))
                        * CarryScene.up(run.age + partial, run.gone < 0 ? -1.0 : run.gone + partial);
                    for (int i = 0; i < 3; i++) {
                        run.at[i] -= by * run.axes[3 + i];
                    }
                }
                double x = run.at[0] - cam.f_82479_;
                double y = run.at[1] - cam.f_82480_;
                double z = run.at[2] - cam.f_82481_;
                if (x * x + y * y + z * z > SEEN * SEEN) {
                    continue;
                }
                INK.world = true;
                INK.axes = run.axes;
                INK.matrix = pose.m_252922_();
                INK.normal = pose.m_252943_();
                INK.x = x;
                INK.y = y;
                INK.z = z;
                double[] a = run.axes;
                for (int i = 0; i < 3; i++) {
                    INK.eye[i] = -(x * a[i * 3] + y * a[i * 3 + 1] + z * a[i * 3 + 2]);
                }
                if (bodies) {
                    bodies(minecraft, run, buffers, partial, own);
                    says(run, event.getPoseStack(), cam, buffers, partial, own);
                } else if (run.kiss >= 0 && !run.little) {
                    RenderType type = RenderType.m_269166_();
                    INK.buffer = buffers.m_6299_(type);
                    FireMesh.quality = Math.max(0.35, PieceFx.density());
                    CarryArt.draw(INK, run.c, run.kiss + partial, own, INK.eye, run.seed);
                    buffers.m_109912_(type);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "CarryFx.stage");
            RUNS.clear();
        }
        INK.buffer = null;
        INK.axes = null;
    }

    private static void bodies(Minecraft minecraft, Run run, MultiBufferSource.BufferSource buffers, float partial, boolean own) {
        ClientLevel level = minecraft.f_91073_;
        LivingEntity npc = (LivingEntity) level.m_6815_(run.npc);
        LivingEntity player = (LivingEntity) level.m_6815_(run.player);
        double[] c = run.c;
        INK.light = minecraft.m_91290_().m_114394_(player, partial);
        if (run.little) {
            mine(run, buffers, player, own); // (the little one's own renderer draws it)
            return;
        }
        Build build = CosyLook.build(npc);
        ResourceLocation skin = CosyLook.worn(npc);
        if (skin == null) {
            return;
        }
        RenderType type = RenderType.m_110458_(skin);
        CosyBody.Figure figure = new CosyBody.Figure(build.shoulders(), build.hips(), build.chest(), FamilyClient.swell(npc.m_20148_()), true);
        if (build.woman()) {
            // carried, her chest goes with the steps, the leaps and the turns of whoever carries her
            figure = figure.swayed(FemaleFigure.sway(player, build.chest(), partial));
        }
        INK.on(buffers, type, 0xFFFFFF);
        CosyBody.torso(c, CosyScene.HEAD, figure, INK);
        CosyBody.arms(c, CosyScene.HEAD, figure, INK);
        CosyStand.legs(c, run.legs, CosyScene.HEAD, figure, INK);
        CosyBody.head(c, CosyScene.HEAD, INK);
        buffers.m_109912_(type);
        DuoFx.swimwear(INK, npc, c, run.legs, figure, buffers);
        if (c[CosyScene.SHUT] > 0.5 || Blinks.shut(run.seed, clock % 100_000 + partial)) {
            type = RenderType.m_110458_(CosyLook.shut(npc));
            CosyBody.head(c, CosyScene.HEAD, INK.on(buffers, type, 0xFFFFFF));
            buffers.m_109912_(type);
        }
        DuoFx.jewels(INK, npc, c, figure, buffers);
        mine(run, buffers, player, own);
        if (c[CosyScene.BLUSH] > 0.02) {
            type = RenderType.m_110473_(WHITE);
            INK.on(buffers, type, 0xFF5A6E).alpha = 0.42 * c[CosyScene.BLUSH];
            INK.lit = false;
            CosyBody.blush(c, CosyScene.HEAD, CosyLook.cheeks(npc), INK);
            buffers.m_109912_(type);
        }
    }

    /** One's own arms, to one's own eyes. */
    private static void mine(Run run, MultiBufferSource.BufferSource buffers, LivingEntity player, boolean own) {
        if (own && player instanceof AbstractClientPlayer mine) {
            boolean woman = PieceClient.gender(mine.m_19879_()).female();
            RenderType type = RenderType.m_110458_(mine.m_108560_());
            CosyBody.Figure figure = new CosyBody.Figure(1.0, 1.0, 0.0, 0.0, woman || mine.m_108564_().equals("slim"));
            CosyBody.arms(run.c, CosyScene.ME, figure, INK.on(buffers, type, 0xFFFFFF));
            buffers.m_109912_(type);
            DuoFx.jewels(INK, mine, run.c, figure, true, buffers);
        }
    }

    /**
     * One held in somebody's arms, for its own renderer: how far from its own place it is drawn (blocks), the way its body faces, how it leans
     * to its side and back (degrees), and how much it is being rocked (0 to 1).
     */
    public record Held(double x, double y, double z, float yaw, float roll, float lean, double rock) {
    }

    /** Where {@code child} is held at this moment, or null if it is not. */
    public static Held held(LivingEntity child, float partial) {
        for (Run run : RUNS.values()) {
            if (run.npc != child.m_19879_() || !run.little) {
                continue;
            }
            if (!moment(run, partial, inside(run))) {
                return null;
            }
            double[] a = run.axes;
            double[] p = run.place;
            Vec3 own = child.m_20318_(partial);
            double x = run.at[0] + p[CradleScene.R] * a[0] + p[CradleScene.U] * a[3] - own.f_82479_;
            double y = run.at[1] + p[CradleScene.H] - own.f_82480_;
            double z = run.at[2] + p[CradleScene.R] * a[2] + p[CradleScene.U] * a[5] - own.f_82481_;
            float faces = (float) Math.toDegrees(Math.atan2(a[3], -a[5])); // back at whoever holds it
            return new Held(x, y, z, faces, (float) p[CradleScene.ROLL], (float) p[CradleScene.LEAN], CradleScene.rocks(run.kiss < 0 ? -1.0 : run.kiss + partial));
        }
        return null;
    }

    /** What they say: over their own head, not over the player's; to the player's own eyes small and near it. */
    private static void says(Run run, PoseStack pose, Vec3 cam, MultiBufferSource.BufferSource buffers, float partial, boolean own) {
        if (run.little) {
            double[] a = run.axes;
            double[] p = run.place;
            double up = p[CradleScene.H] + (own ? 0.52 : 0.72);
            double by = own ? 0.30 : 0.0;
            Vec3 at = new Vec3(run.at[0] + (p[CradleScene.R] + by) * a[0] + p[CradleScene.U] * a[3], run.at[1] + up,
                run.at[2] + (p[CradleScene.R] + by) * a[2] + p[CradleScene.U] * a[5]);
            Bubbles.over(Minecraft.m_91087_().f_91073_.m_6815_(run.npc), at, own ? 0.2F : 1.0F, partial, cam, pose, buffers, INK.light);
            return;
        }
        Entity npc = Minecraft.m_91087_().f_91073_.m_6815_(run.npc);
        double r = own ? -0.12 : -0.45;
        double u = own ? 1.45 : 0.35;
        double h = own ? 1.92 : 1.98;
        double[] a = run.axes;
        Vec3 at = new Vec3(run.at[0] + r * a[0] + u * a[3], run.at[1] + h, run.at[2] + r * a[2] + u * a[5]);
        Bubbles.over(npc, at, own ? 0.2F : 1.0F, partial, cam, pose, buffers, INK.light);
    }
}
