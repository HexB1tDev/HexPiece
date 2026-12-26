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
package com.hexhaki.piece.client.allo;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.HexPiece;
import com.hexhaki.piece.allo.AlloArt;
import com.hexhaki.piece.allo.AlloBodies;
import com.hexhaki.piece.allo.AlloForm;
import com.hexhaki.piece.allo.AlloRules;
import com.hexhaki.piece.allo.AlloScene;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.gura.GuraFx;
import com.hexhaki.piece.client.gura.GuraFx.Lie;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.AlloMoves;
import com.hexhaki.piece.server.AlloServer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The Ryu Ryu no Mi on every client: each player in a form drawn as it (HexB1tDev's hybrid, ancient beast and transformation rig:
 * assets/hexhaki/allo, read by dragon/DragonModel, posed by allo/AlloForm and skinned on the CPU as the dragon is). The changes play on
 * the transformation rig, whose stand-in of the player wears that player's own skin (wide or slim arms, as the player's model has
 * them), so the body that hunches, swells and roars is the player's own until the allosaurus takes over. A form turns the way its
 * player looks (or holds the facing a move locked, X Calibur's own turns along its path added); its gait by how fast it goes, a move's
 * clip over it, a held clip while a move holds one, a flinch when hurt and, now and then at rest, one of its idle one-shots.
 * Extinction Event is drawn on the transformation rig in place, turned along its path, the user's own camera filming it in the third
 * person from beside the hunt. One's own camera pulled back to see the form whole, the hands hidden, the view kept in the third person.
 * The moves' effects (server/AlloMoves, S2CUoFx 832 to 849) as 3D geometry (allo/AlloArt), and the
 * Apex Predator's ferocity as a slim meter under the middle of the view.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class AlloFx {
    static final ResourceLocation ATLAS = new ResourceLocation("hexhaki", "textures/piece/allo/atlas.png");
    /** The models by AlloForm's MODEL_ numbers. */
    static final String[] FILES = {AlloScene.HYBRID, AlloScene.BEAST, AlloScene.SHIFT};
    /** One's own camera behind the form's eyes (blocks): the human's, the hybrid's, the beast's. */
    static final double BACK_HUMAN = 4.0;
    static final double BACK_HYBRID = 7.0;
    static final double BACK_BEAST = 17.0;
    static final double FAR = 128.0;
    static final int MOST = 48;

    /** One player seen in a form. */
    static final class Entry {
        int phase;
        long since;
        /** The facing the phase began on (Extinction Event's turns along its path are from it). */
        float sceneYaw;
        int action = -1;
        long actionStart;
        int hold = -1;
        /** The clip last held (it fades out once let go). */
        int lastHold = -1;
        float holdWeight;
        float holdWeightO;
        long holdStart;
        float faceYaw;
        long faceUntil = -1;
        long faceStart;
        boolean facePath;
        int idle;
        int extras;
        long nextLook = FIRST_EXTRA;
        float cycle;
        float cycleO;
        float speed;
        int hurtWas;
        final DragonPose[] poses = new DragonPose[3];
        final float[][][] pos = new float[3][][];
        final float[][][] nrm = new float[3][][];
    }

    record Ring(Vec3 at, Vec3 d, double size, long born, int seed) {
    }

    /** The tail's sweep, {@code rgb} the ground's colour under it (0: none, it is swung in the air). */
    record Sweep(Vec3 at, Vec3 d, double radius, double height, boolean upward, boolean left, int rgb, long born, int seed) {
    }

    /** A roar; the beast's all round, {@code lie} the ground it throws up (null: the hybrid's; no heights in it: nothing under the feet). */
    record Roar(Vec3 at, Vec3 d, double reach, double half, double charge, int sustain, Lie lie, long born, int seed) {
    }

    /** The ground broken by a blow driven into it, and how it lies there. */
    record Broken(Vec3 at, double radius, double strength, Lie lie, long born, int seed) {
    }

    /** Extinction Event's crater: how the ground lies over it and round its rim. */
    record Pit(Vec3 at, double radius, double life, Lie floor, Lie rim, long born, int seed) {
    }

    record Scar(Vec3 at, double facing, double arm, double charge, Lie lie, Lie rim, long born, int seed) {
    }

    record Claw(Vec3 at, Vec3 d, double tilt, double reach, double charge, long born, int seed) {
    }

    /** Dust kicked up off the ground {@code rgb}. */
    record Kick(Vec3 at, double radius, int rgb, long born, int seed) {
    }

    /** A foot of the charge come down. */
    record Stomp(Vec3 at, double radius, Lie lie, long born, int seed) {
    }

    /** Extinction Event filmed: where and which way it began, the one hunted (-1 none), when. */
    record Scene(Vec3 start, float yaw, int foe, long born) {
    }

    static final Map<Integer, Entry> ENTRIES = new HashMap<>();
    static final Map<Integer, Scene> SCENES = new HashMap<>();
    static final List<Ring> RINGS = new ArrayList<>();
    static final List<Ring> BREATHS = new ArrayList<>();
    static final List<Ring> BITES = new ArrayList<>();
    static final List<Sweep> SWEEPS = new ArrayList<>();
    static final List<Roar> ROARS = new ArrayList<>();
    static final List<Pit> PITS = new ArrayList<>();
    static final List<Scar> SCARS = new ArrayList<>();
    static final List<Claw> CLAWS = new ArrayList<>();
    static final List<Kick> KICKS = new ArrayList<>();
    static final List<Broken> BROKEN = new ArrayList<>();
    static final List<Stomp> STOMPS = new ArrayList<>();
    static long clock;
    /** One's own ferocity (0 to 100) as the server last told it, shown on the meter eased toward it. */
    static int ferocity;
    static float shown;
    static float shownO;
    private static boolean kitAdded;
    private static boolean fromFirstPerson;

    private AlloFx() {
    }

    /** A form's model, read once from the mod's own jar (null if it could not be). */
    static DragonModel model(int which) {
        return which < 0 || which >= FILES.length ? null : AlloScene.model(FILES[which]);
    }

    /** The form one's own player is in (the panel lists its moves; the style is locked away while it is out). */
    public static int selfPhase() {
        Player self = Minecraft.m_91087_().f_91074_;
        Entry e = self == null || ENTRIES.isEmpty() ? null : ENTRIES.get(self.m_19879_());
        return e == null ? AlloForm.HUMAN : e.phase;
    }

    static <T> void add(List<T> list, T item) {
        if (list.size() >= MOST) {
            list.remove(0);
        }
        list.add(item);
    }

    static Vec3 unit(Vec3 v) {
        return v.m_82556_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : v.m_82541_();
    }

    /** client/dragon/UoFx hands on the Ryu Ryu no Mi's messages (830 to 849). */
    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        Entry e = ENTRIES.get(m.user());
        switch (m.kind()) {
            case AlloServer.FORM -> form(m, at);
            case AlloServer.FEROCITY -> ferocity = Math.max(0, Math.min(100, m.id()));
            case AlloMoves.CLIP -> {
                if (e == null) {
                    return;
                }
                if (m.bx() > 0.5F) {
                    e.hold = m.id();
                    e.lastHold = m.id() >= 0 ? m.id() : e.lastHold;
                    e.holdStart = m.id() >= 0 ? clock : e.holdStart;
                } else {
                    e.action = m.id();
                    e.actionStart = clock;
                }
                e.idle = 0;
            }
            case AlloMoves.FACE -> {
                if (e != null) {
                    e.faceYaw = m.bx();
                    e.faceUntil = m.ticks() > 0 ? clock + m.ticks() : -1;
                    e.faceStart = clock;
                    e.facePath = m.id() == 1;
                }
            }
            case AlloMoves.RING -> add(RINGS, new Ring(at, unit(a), m.size(), clock, m.id()));
            case AlloMoves.SWEEP -> add(SWEEPS, new Sweep(at, unit(a), m.size(), m.bx(), m.by() > 0.5F, m.by() < -0.5F, under(at), clock, m.id()));
            case AlloMoves.ROAR -> {
                Lie lie = m.bx() > 0.0F ? null : under(at.m_82520_(0.0, -1.0, 0.0)) == 0 ? NONE
                    : GuraFx.lie(at.m_82520_(0.0, -1.0, 0.0), QuakeArt::waveSlab, QuakeArt.WAVE_SLABS, m.size(), m.id());
                add(ROARS, new Roar(at, unit(a), m.size(), m.bx(), m.by(), Math.max(0, m.ticks()), lie, clock, m.id()));
            }
            case AlloMoves.ROAR_RING -> add(BREATHS, new Ring(at, unit(a), m.size(), clock, m.id()));
            case AlloMoves.CRACK -> add(BROKEN, new Broken(at, m.size(), m.bx(), rim(at, m.size(), m.id()), clock, m.id()));
            case AlloMoves.CRATER -> add(PITS, new Pit(at, m.size(), m.ticks() > 0 ? m.ticks() : 200,
                GuraFx.lie(at, AlloArt::pitPoint, AlloArt.PIT_POINTS, m.size(), m.id()), rim(at, m.size(), m.id()), clock, m.id()));
            case AlloMoves.SCAR -> {
                double facing = Math.atan2(a.f_82481_, a.f_82479_);
                add(SCARS, new Scar(at, facing, m.size(), m.by(), GuraFx.lie(at, (seed, k, arm) -> AlloArt.scarPoint(facing, k, arm),
                    AlloArt.SCAR_POINTS, m.size(), m.id()), rim(at, m.size() * 0.95, m.id()), clock, m.id()));
            }
            case AlloMoves.CLAW -> add(CLAWS, new Claw(at, unit(a), m.bx(), m.size(), m.by(), clock, m.id()));
            case AlloMoves.BITE -> add(BITES, new Ring(at, unit(a), m.size(), clock, m.id()));
            case AlloMoves.DUST -> {
                int rgb = under(at);
                if (rgb != 0) {
                    add(KICKS, new Kick(at, m.size(), rgb, clock, m.id()));
                }
            }
            case AlloMoves.STOMP -> add(STOMPS, new Stomp(at, m.size(), GuraFx.lie(at, QuakeArt::blowSlab, QuakeArt.LAND_SLABS, m.size(), m.id()), clock, m.id()));
            case AlloMoves.SCENE -> SCENES.put(m.user(), new Scene(at, m.bx(), m.id(), clock - Math.max(0, m.ticks())));
            default -> {
            }
        }
    }

    /** No ground at all. */
    private static final Lie NONE = new Lie(new double[0], new int[0]);

    /** How the ground lies under the slabs a blow {@code radius} round throws open. */
    private static Lie rim(Vec3 at, double radius, int seed) {
        return GuraFx.lie(at, QuakeArt::blowSlab, QuakeArt.BLOW_SLABS, radius, seed);
    }

    /** The colour (its map colour) of the ground at or just under {@code at}, for its dust; 0: none there, or water. */
    static int under(Vec3 at) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return 0;
        }
        BlockPos pos = new BlockPos((int) Math.floor(at.f_82479_), (int) Math.floor(at.f_82480_ - 0.05), (int) Math.floor(at.f_82481_));
        for (int k = 0; k < 3; k++) {
            net.minecraft.world.level.block.state.BlockState state = level.m_8055_(pos);
            if (!level.m_6425_(pos).m_76178_()) {
                return 0;
            }
            int rgb = state.m_60795_() || state.m_60812_(level, pos).m_83281_() ? 0 : state.m_284242_(level, pos).f_283871_;
            if (rgb != 0) {
                return rgb;
            }
            pos = pos.m_7495_();
        }
        return 0;
    }

    /** A phase begun: the form seen (or let go), the body resized, one's own view kept in the third person while it is out. */
    static void form(S2CUoFx m, Vec3 at) {
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        int phase = m.id();
        boolean self = minecraft.f_91074_ != null && minecraft.f_91074_.m_19879_() == m.user();
        Entry e = ENTRIES.get(m.user());
        if (phase == AlloForm.HUMAN) {
            ENTRIES.remove(m.user());
            SCENES.remove(m.user());
        } else {
            if (e == null) {
                e = new Entry();
                ENTRIES.put(m.user(), e);
            }
            if (e.phase != phase) {
                e.action = -1;
                e.hold = -1;
                e.holdWeight = 0.0F;
                e.holdWeightO = 0.0F;
                e.faceUntil = -1;
            }
            e.phase = phase;
            e.since = clock - m.ticks();
            e.sceneYaw = m.ax();
            if (!AlloForm.extinction(phase)) {
                SCENES.remove(m.user());
            }
        }
        AlloBodies.client(m.user(), phase);
        Entity entity = level == null ? null : level.m_6815_(m.user());
        if (entity != null) {
            entity.m_6210_();
        }
        if (self) {
            if (phase == AlloForm.HUMAN) {
                ferocity = 0;
                if (fromFirstPerson && minecraft.f_91066_.m_92176_() == CameraType.THIRD_PERSON_BACK) {
                    minecraft.f_91066_.m_92157_(CameraType.FIRST_PERSON);
                }
                fromFirstPerson = false;
            } else if (minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
                minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
                fromFirstPerson = true;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the ticks

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        if (!kitAdded) {
            kitAdded = true;
            ClientKits.KITS.put(Fruit.RYU, new AlloClient());
        }
        if (biteAsked && !Minecraft.m_91087_().f_91066_.f_92096_.m_90857_()) {
            biteAsked = false; // the attack button let go: the next press bites again
        }
        shownO = shown;
        shown += (ferocity - shown) * 0.25F;
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        if (selfPhase() != AlloForm.HUMAN && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            // the forms are only ever seen from outside: the view key skips first person while one is out
            minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
        }
        Iterator<Map.Entry<Integer, Entry>> it = ENTRIES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Entry> en = it.next();
            Entry e = en.getValue();
            if (!(level.m_6815_(en.getKey()) instanceof Player player)) {
                AlloBodies.client(en.getKey(), AlloForm.HUMAN);
                SCENES.remove(en.getKey());
                it.remove();
                continue;
            }
            int length = AlloForm.length(e.phase);
            if (length > 0 && clock - e.since >= length) {
                int next = AlloForm.next(e.phase);
                if (next == AlloForm.HUMAN) {
                    if (clock - e.since >= length + 20) { // the server's word never came: let it go
                        AlloBodies.client(en.getKey(), AlloForm.HUMAN);
                        it.remove();
                    }
                    continue;
                }
                e.phase = next;
                e.since += length;
                e.action = -1;
                e.hold = -1;
                AlloBodies.client(en.getKey(), next);
                player.m_6210_();
            }
            motion(e, player);
        }
        SCENES.values().removeIf(s -> clock - s.born() > AlloForm.length(AlloForm.EXTINCTION) + 10);
        RINGS.removeIf(p -> clock - p.born() > AlloArt.IMPACT_LIFE);
        BREATHS.removeIf(p -> clock - p.born() > AlloArt.HOWL_LIFE);
        BITES.removeIf(p -> clock - p.born() > AlloArt.BITE_LIFE);
        SWEEPS.removeIf(p -> clock - p.born() > AlloArt.SWEEP_LIFE);
        ROARS.removeIf(p -> clock - p.born() > (p.half() > 0.0 ? p.sustain() + AlloArt.WAVE_LIFE + 1.0 : AlloArt.quakeLife(p.reach(), p.sustain())));
        PITS.removeIf(p -> clock - p.born() > p.life());
        SCARS.removeIf(p -> clock - p.born() > AlloArt.SCAR_LIFE);
        CLAWS.removeIf(p -> clock - p.born() > AlloArt.CLAW_LIFE);
        KICKS.removeIf(p -> clock - p.born() > AlloArt.KICK_LIFE);
        BROKEN.removeIf(p -> clock - p.born() > AlloArt.SLAM_LIFE);
        STOMPS.removeIf(p -> clock - p.born() > AlloArt.STOMP_LIFE);
    }

    /** Ticks at rest before a form's first idle one-shot, and the shortest and longest rest between two. */
    static final int FIRST_EXTRA = 80;
    static final int EXTRA_GAP = 160;
    static final int EXTRA_SPREAD = 180;

    /** One tick of a form's motion: its gait's cycle, the held clip's weight, the idle's one-shots now and then, a flinch when hurt. */
    static void motion(Entry e, Player player) {
        double dx = player.m_20185_() - player.f_19790_;
        double dz = player.m_20189_() - player.f_19792_;
        e.speed = (float) Math.sqrt(dx * dx + dz * dz);
        boolean beast = AlloForm.big(e.phase);
        float[] gaits = new float[3];
        float rate = AlloForm.gait(e.speed, beast, gaits);
        int lead = gaits[2] > gaits[1] ? AlloForm.RUN : AlloForm.WALK;
        float seconds = Math.max(0.2F, AlloForm.ticks(lead, beast) / 20.0F);
        e.cycleO = e.cycle;
        e.cycle += rate * 0.05F / seconds;
        if (e.cycle >= 1.0F) {
            e.cycle -= 1.0F;
            e.cycleO -= 1.0F;
        }
        e.holdWeightO = e.holdWeight;
        e.holdWeight = e.hold >= 0 ? Math.min(1.0F, e.holdWeight + 0.25F) : Math.max(0.0F, e.holdWeight - 0.2F);
        boolean extra = e.action >= 0 && AlloForm.extra(e.action);
        boolean busy = e.action >= 0 && !extra && clock - e.actionStart < AlloForm.ticks(e.action, beast) || e.hold >= 0;
        boolean settled = e.phase == AlloForm.HYBRID || e.phase == AlloForm.BEAST;
        e.idle = e.speed < 0.01F && !busy ? e.idle + 1 : 0;
        if (e.idle == 0) {
            e.nextLook = FIRST_EXTRA;
            if (extra && e.speed >= 0.01F) {
                e.action = -1; // a step cuts an idle one-shot short
            }
        } else if (e.idle >= e.nextLook && settled) {
            int[] pool = AlloForm.EXTRAS;
            int pick = pool[Math.floorMod(player.m_19879_() * 31 + e.extras * 7 + e.extras / pool.length, pool.length)];
            e.extras++;
            if (AlloForm.has(pick, beast)) {
                e.action = pick;
                e.actionStart = clock;
            }
            e.nextLook = e.idle + AlloForm.ticks(pick, beast) + EXTRA_GAP + Math.floorMod(player.m_19879_() * 97 + e.extras * 53, EXTRA_SPREAD);
        }
        if (player.f_20916_ > 0 && e.hurtWas == 0 && !busy && settled && AlloForm.has(AlloForm.HIT, beast)) {
            e.action = AlloForm.HIT;
            e.actionStart = clock;
        }
        e.hurtWas = player.f_20916_;
    }

    // ------------------------------------------------------------------------------------------------------ the forms drawn

    static float ticks(Entry e, float partial) {
        return clock - e.since + partial;
    }

    /** Whether one's own form's bite was asked for on this press of the attack button (once a press, never again while it is held). */
    private static boolean biteAsked;

    /**
     * In a form the attack button is the jaws' alone, whatever the hand holds: the game's own punch, swing and digging never run under
     * the allosaurus. The original's fruit keys hand the button to the fruit only from an empty hand (FruitKeys.interact cancels it and
     * sends it to the kit, server/AlloMoves.click); with anything held the press is cancelled here and the same message sent, once a
     * press (the game asks again every tick the button is held on a block).
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void formAttack(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack() || ENTRIES.isEmpty() || selfPhase() == AlloForm.HUMAN || !com.hexhaki.piece.client.PieceHooks.fruitButton(true)) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ == null || minecraft.f_91074_.m_21205_().m_41619_()) {
            return; // an empty hand: the original's own path
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        if (!biteAsked && com.hexhaki.piece.client.PieceHooks.fruitKeysActive()) {
            biteAsked = true;
            com.hexhaki.fruit.client.FruitKeys.send(2, 0, com.hexhaki.fruit.client.FruitKeys.flags(minecraft));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hideHuman(RenderPlayerEvent.Pre event) {
        if (ENTRIES.isEmpty()) {
            return;
        }
        Player player = event.getEntity();
        if (!ENTRIES.containsKey(player.m_19879_())) {
            return;
        }
        // in the world only (the inventory's portrait keeps the human)
        boolean world = com.hexhaki.fx.client.FxDraw.world(event.getPoseStack(), 0.0F, 0.0F, 0.0F).m_82554_(player.m_20318_(event.getPartialTick())
            .m_82546_(com.hexhaki.fx.client.FxDraw.camera().m_90583_())) < 8.0;
        if (world) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void hideHands(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ != null && !ENTRIES.isEmpty() && ENTRIES.containsKey(minecraft.f_91074_.m_19879_())) {
            event.setCanceled(true);
        }
    }

    static float wrap(float degrees) {
        float d = degrees % 360.0F;
        return d >= 180.0F ? d - 360.0F : d < -180.0F ? d + 360.0F : d;
    }

    /**
     * The yaw a form is drawn at: through Extinction Event its first facing turned along the scene's path; while a move holds the
     * facing, that (X Calibur's turned along its own path as well); else the way its player looks.
     */
    static float yaw(Entry e, Player player, float partial) {
        if (AlloForm.extinction(e.phase)) {
            return e.sceneYaw + (float) AlloScene.path(AlloScene.travelling(e.phase), ticks(e, partial))[3];
        }
        if (e.faceUntil >= 0 && clock + partial < e.faceUntil) {
            float turn = e.facePath ? (float) AlloScene.path(AlloScene.CALIBUR, clock - e.faceStart + partial)[3] : 0.0F;
            return e.faceYaw + turn;
        }
        return player.f_20886_ + wrap(player.f_20885_ - player.f_20886_) * partial;
    }

    /** Whether a stand-in's part is drawn in the player's skin for the arms its model has: the other arms' parts are left out. */
    static boolean wears(String name, boolean slim) {
        if (name.endsWith("_slim")) {
            return slim;
        }
        if (name.endsWith("_wide")) {
            return !slim;
        }
        return true;
    }

    private static final AlloForm.Motion NOW = new AlloForm.Motion();

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || ENTRIES.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        float partial = event.getPartialTick();
        Vec3 camera = event.getCamera().m_90583_();
        PoseStack stack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        boolean firstPerson = minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON;
        try {
            for (Map.Entry<Integer, Entry> en : ENTRIES.entrySet()) {
                if (!(level.m_6815_(en.getKey()) instanceof Player player)) {
                    continue;
                }
                if (player == minecraft.f_91074_ && firstPerson) {
                    continue; // the eye is inside the form: only the world is seen
                }
                if (player.m_20318_(partial).m_82557_(camera) > FAR * FAR) {
                    continue;
                }
                draw(en.getValue(), player, stack, buffers, camera, partial, level);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "AlloFx.render");
            ENTRIES.clear();
        }
    }

    static void draw(Entry e, Player player, PoseStack stack, MultiBufferSource.BufferSource buffers, Vec3 camera, float partial,
                     ClientLevel level) {
        float t = ticks(e, partial);
        int which = AlloForm.model(e.phase);
        DragonModel m = model(which);
        if (m == null) {
            return;
        }
        if (e.poses[which] == null) {
            e.poses[which] = new DragonPose(m);
            e.pos[which] = new float[m.parts.length][];
            e.nrm[which] = new float[m.parts.length][];
            for (int i = 0; i < m.parts.length; i++) {
                e.pos[which][i] = new float[m.parts[i].vertices() * 3];
                e.nrm[which][i] = new float[m.parts[i].vertices() * 3];
            }
        }
        DragonPose pose = e.poses[which];
        boolean rig = which == AlloForm.MODEL_SHIFT;
        if (rig) {
            AlloForm.shift(m, pose, e.phase, t);
        } else {
            boolean beast = which == AlloForm.MODEL_BEAST;
            AlloForm.Motion mo = NOW;
            AlloForm.gait(e.speed, beast, mo.gaits);
            mo.cycle = e.cycleO + (e.cycle - e.cycleO) * partial;
            if (mo.cycle < 0.0F) {
                mo.cycle += 1.0F;
            }
            mo.action = -1;
            mo.actionWeight = 0.0F;
            if (e.action >= 0) {
                float at = clock - e.actionStart + partial;
                float w = AlloForm.actionWeight(e.action, at, beast);
                if (w <= 0.0F && at > 1.0F) {
                    e.action = -1;
                } else {
                    mo.action = e.action;
                    mo.actionTicks = at;
                    mo.actionWeight = w;
                }
            }
            float hw = e.holdWeightO + (e.holdWeight - e.holdWeightO) * partial;
            mo.hold = hw > 0.001F && e.hold >= 0 ? e.hold : -1;
            mo.holdTicks = clock - e.holdStart + partial;
            mo.holdWeight = mo.hold >= 0 ? hw : 0.0F;
            mo.look = player.f_19860_ + (player.m_146909_() - player.f_19860_) * partial;
            mo.turn = 0.0F;
            AlloForm.pose(m, pose, mo, (clock + partial) / 20.0F + (player.m_19879_() % 7) * 0.4F);
        }
        double x = player.f_19790_ + (player.m_20185_() - player.f_19790_) * partial;
        double y = player.f_19791_ + (player.m_20186_() - player.f_19791_) * partial;
        double z = player.f_19792_ + (player.m_20189_() - player.f_19792_) * partial;
        float s = AlloForm.SCALE;
        float[] place = placement(x - camera.f_82479_, y - camera.f_82480_, z - camera.f_82481_, yaw(e, player, partial), s);
        Matrix4f view = stack.m_85850_().m_252922_();
        float[] mat = mul(view(view), place);
        float[] nm = normals(stack, place, s);
        int light = LevelRenderer.m_109541_(level, BlockPos.m_274561_(x, y + 1.6, z));
        int overlay = com.hexhaki.piece.client.FormHurt.of(player);
        RenderType bodyType = RenderType.m_110458_(ATLAS);
        VertexConsumer body = buffers.m_6299_(bodyType);
        boolean skinned = false;
        for (int i = 0; i < m.parts.length; i++) {
            DragonModel.Part part = m.parts[i];
            if (part.name.startsWith("p_")) {
                skinned |= rig && part.name.startsWith("p_skin");
                continue; // the stand-in: drawn in the player's own skin below
            }
            pose.skin(part, e.pos[which][i], e.nrm[which][i]);
            emit(body, part, e.pos[which][i], e.nrm[which][i], mat, nm, part.kind == DragonModel.GLOW ? 0xF000F0 : light, overlay, 1.0F, 1.0F,
                1.0F, 1.0F);
        }
        buffers.m_109912_(bodyType);
        if (skinned && player instanceof AbstractClientPlayer client) {
            boolean slim = "slim".equals(client.m_108564_());
            RenderType skinType = RenderType.m_110458_(client.m_108560_());
            VertexConsumer skin = buffers.m_6299_(skinType);
            for (int i = 0; i < m.parts.length; i++) {
                DragonModel.Part part = m.parts[i];
                if (!part.name.startsWith("p_skin") || !wears(part.name, slim)) {
                    continue;
                }
                pose.skin(part, e.pos[which][i], e.nrm[which][i]);
                emit(skin, part, e.pos[which][i], e.nrm[which][i], mat, nm, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
            }
            buffers.m_109912_(skinType);
        }
    }

    /** The place of a form (3 x 4, row-major): at the feet, turned to {@code yaw}, scaled; its model's front (-z) the way it faces. */
    static float[] placement(double x, double y, double z, float yaw, float s) {
        double a = Math.toRadians(180.0 - yaw);
        float c = (float) Math.cos(a);
        float sn = (float) Math.sin(a);
        return new float[] {c * s, 0.0F, sn * s, (float) x, 0.0F, s, 0.0F, (float) y, -sn * s, 0.0F, c * s, (float) z};
    }

    /** The view's 3 x 4, read through the calls the original makes. */
    static float[] view(Matrix4f view) {
        Vector3f o = view.transformPosition(new Vector3f(0.0F, 0.0F, 0.0F));
        Vector3f ax = view.transformDirection(new Vector3f(1.0F, 0.0F, 0.0F));
        Vector3f ay = view.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F));
        Vector3f az = view.transformDirection(new Vector3f(0.0F, 0.0F, 1.0F));
        return new float[] {ax.x, ay.x, az.x, o.x, ax.y, ay.y, az.y, o.y, ax.z, ay.z, az.z, o.z};
    }

    /** The normals' 3 x 3: the view's turn times the place's, its scale taken out. */
    static float[] normals(PoseStack stack, float[] p, float s) {
        org.joml.Matrix3f turn = stack.m_85850_().m_252943_();
        Vector3f nx = turn.transform(new Vector3f(1.0F, 0.0F, 0.0F));
        Vector3f ny = turn.transform(new Vector3f(0.0F, 1.0F, 0.0F));
        Vector3f nz = turn.transform(new Vector3f(0.0F, 0.0F, 1.0F));
        float[] n = {nx.x, ny.x, nz.x, nx.y, ny.y, nz.y, nx.z, ny.z, nz.z};
        float[] out = new float[9];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                out[r * 3 + c] = (n[r * 3] * p[c] + n[r * 3 + 1] * p[4 + c] + n[r * 3 + 2] * p[8 + c]) / Math.max(1.0E-6F, s);
            }
        }
        return out;
    }

    /** a x b, both 3 x 4 affine row-major. */
    static float[] mul(float[] a, float[] b) {
        float[] o = new float[12];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 4; c++) {
                o[r * 4 + c] = a[r * 4] * b[c] + a[r * 4 + 1] * b[4 + c] + a[r * 4 + 2] * b[8 + c] + (c == 3 ? a[r * 4 + 3] : 0.0F);
            }
        }
        return o;
    }

    static void emit(VertexConsumer out, DragonModel.Part part, float[] pos, float[] nrm, float[] m, float[] n, int light, int overlay, float r,
                     float g, float b, float a) {
        int[] q = part.quads;
        float[] uv = part.uv;
        for (int i = 0; i < q.length; i++) {
            int k = q[i];
            float x = pos[k * 3];
            float y = pos[k * 3 + 1];
            float z = pos[k * 3 + 2];
            float nx = nrm[k * 3];
            float ny = nrm[k * 3 + 1];
            float nz = nrm[k * 3 + 2];
            out.m_5954_(m[0] * x + m[1] * y + m[2] * z + m[3], m[4] * x + m[5] * y + m[6] * z + m[7], m[8] * x + m[9] * y + m[10] * z + m[11],
                r, g, b, a, uv[k * 2], uv[k * 2 + 1], overlay, light, n[0] * nx + n[1] * ny + n[2] * nz, n[3] * nx + n[4] * ny + n[5] * nz,
                n[6] * nx + n[7] * ny + n[8] * nz);
        }
    }

    // ------------------------------------------------------------------------------------------------------ one's own camera

    /**
     * One's own third-person camera in a form (client/dragon/DragonCamera.position asks): Extinction Event's film while it runs, else
     * behind the form's eyes along the look's own line, gliding out and in with the changes, stopping short of any block between;
     * null otherwise.
     */
    public static Vec3 camera(Entity entity, float partial) {
        Vec3 own = ownCamera(entity, partial);
        if (own == null) {
            return null;
        }
        Vec3[] f = film(entity, partial, own);
        return f == null ? own : com.hexhaki.piece.client.dragon.DragonCamera.shot(entity, f[1], f[0]);
    }

    /** How far behind the eyes one's own camera stands {@code t} ticks into {@code phase}: eased across each change. */
    static double back(int phase, float t) {
        double u = Math.max(0.0, Math.min(1.0, t / Math.max(1, AlloForm.length(phase))));
        u = u * u * (3.0 - 2.0 * u);
        return switch (phase) {
            case AlloForm.SHIFT -> BACK_HUMAN + (BACK_HYBRID - BACK_HUMAN) * u;
            case AlloForm.REVERT -> BACK_HYBRID + (BACK_HUMAN - BACK_HYBRID) * u;
            case AlloForm.GROW -> BACK_HYBRID + (BACK_BEAST - BACK_HYBRID) * u;
            case AlloForm.SHRINK -> BACK_BEAST + (BACK_HYBRID - BACK_BEAST) * u;
            case AlloForm.BEAST_REVERT -> BACK_BEAST + (BACK_HUMAN - BACK_BEAST) * u;
            case AlloForm.BEAST, AlloForm.EXTINCTION_BEAST -> BACK_BEAST;
            case AlloForm.HUMAN -> BACK_HUMAN;
            default -> BACK_HYBRID;
        };
    }

    /** One's own form camera, the film aside (null: not in a form, or the first person). */
    static Vec3 ownCamera(Entity entity, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (ENTRIES.isEmpty() || entity == null || entity != minecraft.f_91074_) {
            return null;
        }
        Entry e = ENTRIES.get(entity.m_19879_());
        CameraType type = minecraft.f_91066_.m_92176_();
        if (e == null || type == CameraType.FIRST_PERSON) {
            return null;
        }
        Vec3 eye = entity.m_20299_(partial);
        Vec3 look = entity.m_20252_(partial);
        if (type == CameraType.THIRD_PERSON_FRONT) {
            look = look.m_82490_(-1.0);
        }
        return com.hexhaki.piece.client.dragon.DragonCamera.shoulder(entity, eye, look, back(e.phase, ticks(e, partial)),
            type == CameraType.THIRD_PERSON_FRONT);
    }

    /**
     * Extinction Event's film, a shot at a time ({tick, forward, right, up of the camera from the middle of the hunt, how high over it
     * the camera looks}), along the facing it began on: behind the charge, beside the catch, drawn back and up as the beast takes over,
     * high over the rushes, low under the toss and the catch in the air, behind the crater's impact and round to the front for the roar.
     */
    static final double[][] SHOTS = {{0, -9, 5, 4, 2}, {24, -3, 11, 4.5, 3}, {56, -7, 16, 7, 5}, {80, 0, 24, 10, 5}, {125, -4, 26, 9, 6},
        {140, -8, 24, 9, 12}, {165, -6, 26, 11, 13}, {183, -12, 22, 12, 6}, {200, 16, 18, 8, 8}, {228, 16, 18, 8, 8}};

    static double smooth(double u) {
        double v = Math.max(0.0, Math.min(1.0, u));
        return v * v * (3.0 - 2.0 * v);
    }

    /** The film's shot at {@code t}: eased between its two neighbours. */
    static double[] shot(double t) {
        for (int i = 0; i + 1 < SHOTS.length; i++) {
            if (t <= SHOTS[i + 1][0]) {
                double u = smooth((t - SHOTS[i][0]) / Math.max(1.0, SHOTS[i + 1][0] - SHOTS[i][0]));
                double[] out = new double[4];
                for (int k = 0; k < 4; k++) {
                    out[k] = SHOTS[i][k + 1] + (SHOTS[i + 1][k + 1] - SHOTS[i][k + 1]) * u;
                }
                return out;
            }
        }
        double[] last = SHOTS[SHOTS.length - 1];
        return new double[] {last[1], last[2], last[3], last[4]};
    }

    /** {camera, looked at} through Extinction Event, eased in from and out to one's own camera; null when none is under way. */
    static Vec3[] film(Entity entity, float partial, Vec3 own) {
        Scene s = SCENES.isEmpty() ? null : SCENES.get(entity.m_19879_());
        if (s == null) {
            return null;
        }
        double t = clock - s.born() + partial;
        int length = AlloForm.length(AlloForm.EXTINCTION);
        if (t > length) {
            return null;
        }
        Vec3 feet = entity.m_20318_(partial);
        Vec3 middle = null;
        Entity foe = s.foe() < 0 || entity.m_9236_() == null ? null : entity.m_9236_().m_6815_(s.foe());
        if (foe != null && foe.m_20318_(partial).m_82557_(feet) < 40.0 * 40.0) {
            Vec3 at = foe.m_20318_(partial);
            middle = new Vec3((feet.f_82479_ + at.f_82479_) * 0.5, Math.min(feet.f_82480_, at.f_82480_), (feet.f_82481_ + at.f_82481_) * 0.5);
        }
        double r = Math.toRadians(s.yaw());
        Vec3 f = new Vec3(-Math.sin(r), 0.0, Math.cos(r));
        Vec3 right = new Vec3(-f.f_82481_, 0.0, f.f_82479_);
        if (middle == null) {
            middle = feet.m_82549_(f.m_82490_(5.0));
        }
        double[] k = shot(t);
        Vec3 cam = middle.m_82549_(f.m_82490_(k[0])).m_82549_(right.m_82490_(k[1])).m_82520_(0.0, k[2], 0.0);
        Vec3 look = middle.m_82520_(0.0, k[3], 0.0);
        Vec3 ownLook = entity.m_20299_(partial).m_82549_(entity.m_20252_(partial).m_82490_(8.0));
        double w = smooth(t / 10.0) * (1.0 - smooth((t - (length - 14)) / 14.0));
        return new Vec3[] {own.m_82549_(cam.m_82546_(own).m_82490_(w)), ownLook.m_82549_(look.m_82546_(ownLook).m_82490_(w))};
    }

    /** Whether Extinction Event's film is framing one's own body now (the aim's turn of the view stands aside). */
    public static boolean filming(Entity self) {
        return !SCENES.isEmpty() && SCENES.containsKey(self.m_19879_()) && clock - SCENES.get(self.m_19879_()).born()
            <= AlloForm.length(AlloForm.EXTINCTION);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (SCENES.isEmpty() || minecraft.f_91074_ == null || minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return;
        }
        Entity self = minecraft.f_91074_;
        float partial = (float) event.getPartialTick();
        Vec3 own = ownCamera(self, partial);
        if (own == null) {
            return;
        }
        Vec3[] f = film(self, partial, own);
        if (f == null) {
            return;
        }
        Vec3 cam = com.hexhaki.piece.client.dragon.DragonCamera.shot(self, f[1], f[0]);
        Vec3 to = f[1].m_82546_(cam);
        double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
        if (flat < 1.0E-4 && Math.abs(to.f_82480_) < 1.0E-4) {
            return;
        }
        event.setYaw((float) Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_)));
        event.setPitch((float) Math.max(-89.0, Math.min(89.0, -Math.toDegrees(Math.atan2(to.f_82480_, flat)))));
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ENTRIES.clear();
        SCENES.clear();
        AlloBodies.clear();
        RINGS.clear();
        BREATHS.clear();
        BITES.clear();
        SWEEPS.clear();
        ROARS.clear();
        PITS.clear();
        SCARS.clear();
        CLAWS.clear();
        KICKS.clear();
        BROKEN.clear();
        STOMPS.clear();
        ferocity = 0;
        shown = 0.0F;
        shownO = 0.0F;
        fromFirstPerson = false;
    }

    // ------------------------------------------------------------------------------------------------------ the ferocity meter

    /** The meter's width and height (GUI px) and how far under the middle of the view it sits. */
    static final int METER_W = 41;
    static final int METER_H = 3;
    static final int METER_DOWN = 13;

    /** Apex Predator's ferocity under the middle of the view while one's own form is out and any is built up. */
    static void meter(GuiGraphics graphics, int width, int height, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ == null || selfPhase() == AlloForm.HUMAN) {
            return;
        }
        float value = shownO + (shown - shownO) * partial;
        if (value < 0.5F) {
            return;
        }
        int x = (width - METER_W) / 2;
        int y = height / 2 + METER_DOWN;
        graphics.m_280509_(x - 1, y - 1, x + METER_W + 1, y + METER_H + 1, 0xB0101014);
        int fill = Math.round(METER_W * Math.min(1.0F, value / 100.0F));
        // amber climbing to a hot red as it fills
        float u = Math.min(1.0F, value / 100.0F);
        int red = 0xFF;
        int green = Math.round(0xB4 - 0x88 * u);
        int blue = Math.round(0x3C - 0x2C * u);
        graphics.m_280509_(x, y, x + fill, y + METER_H, 0xF0000000 | red << 16 | green << 8 | blue);
        for (int q = 1; q < 4; q++) {
            int tx = x + METER_W * q / 4;
            graphics.m_280509_(tx, y, tx + 1, y + METER_H, 0x60101014);
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerFerocity(RegisterGuiOverlaysEvent event) {
            event.registerBelowAll("hexpiece_allo_ferocity", (gui, graphics, partialTick, width, height) -> meter(graphics, width, height,
                partialTick));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the effects drawn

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

    static boolean empty() {
        return RINGS.isEmpty() && BREATHS.isEmpty() && BITES.isEmpty() && SWEEPS.isEmpty() && ROARS.isEmpty() && PITS.isEmpty() && SCARS.isEmpty()
            && CLAWS.isEmpty() && KICKS.isEmpty() && BROKEN.isEmpty() && STOMPS.isEmpty() && !charging();
    }

    /** Whether anybody seen is a beast at the charge. */
    private static boolean charging() {
        for (Entry e : ENTRIES.values()) {
            if (e.hold == AlloForm.STAMPEDE || e.lastHold == AlloForm.STAMPEDE && e.holdWeight > 0.0F) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || empty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        try {
            SINK.buffer = buffers.m_6299_(type);
            draw(event.getCamera().m_90583_(), event.getPartialTick());
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "AlloFx.stage");
        }
        FireMesh.palette(FireMesh.BAND);
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    static boolean far(Vec3 at, Vec3 cam) {
        return at.m_82557_(cam) > FAR * FAR;
    }

    static void draw(Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        // the ground first, under everything struck over it
        for (Pit p : PITS) {
            if (!far(p.at(), cam)) {
                AlloArt.crater(SINK, p.at().f_82479_ - cx, p.at().f_82480_ - cy, p.at().f_82481_ - cz, p.radius(), clock - p.born() + partial,
                    p.life(), p.seed(), p.floor().heights(), p.floor().colours(), p.rim().heights(), p.rim().colours());
            }
        }
        for (Scar s : SCARS) {
            if (!far(s.at(), cam)) {
                AlloArt.scar(SINK, s.at().f_82479_ - cx, s.at().f_82480_ - cy, s.at().f_82481_ - cz, s.facing(), s.arm(), s.charge(),
                    clock - s.born() + partial, s.seed(), s.lie().heights(), s.rim().heights(), s.rim().colours());
            }
        }
        for (Broken s : BROKEN) {
            if (!far(s.at(), cam)) {
                AlloArt.slam(SINK, s.at().f_82479_ - cx, s.at().f_82480_ - cy, s.at().f_82481_ - cz, s.radius(), s.strength(), clock - s.born() + partial,
                    s.seed(), s.lie().heights(), s.lie().colours());
            }
        }
        for (Stomp s : STOMPS) {
            if (!far(s.at(), cam)) {
                AlloArt.stomp(SINK, s.at().f_82479_ - cx, s.at().f_82480_ - cy, s.at().f_82481_ - cz, s.radius(), clock - s.born() + partial, s.seed(),
                    s.lie().heights(), s.lie().colours());
            }
        }
        for (Kick s : KICKS) {
            if (!far(s.at(), cam)) {
                AlloArt.kick(SINK, s.at().f_82479_ - cx, s.at().f_82480_ - cy, s.at().f_82481_ - cz, s.radius(), s.rgb(), clock - s.born() + partial,
                    s.seed());
            }
        }
        for (Sweep s : SWEEPS) {
            if (!far(s.at(), cam)) {
                AlloArt.sweep(SINK, s.at().f_82479_ - cx, s.at().f_82480_ - cy, s.at().f_82481_ - cz, s.d().f_82479_, s.d().f_82481_, s.radius(),
                    s.height(), s.upward(), s.left(), s.rgb(), clock - s.born() + partial, s.seed());
            }
        }
        for (Roar r : ROARS) {
            if (far(r.at(), cam)) {
                continue;
            }
            double age = clock - r.born() + partial;
            if (r.lie() != null) {
                // all round: the earthquake out of the beast's feet
                AlloArt.quake(SINK, r.at().f_82479_ - cx, r.at().f_82480_ - 1.0 - cy, r.at().f_82481_ - cz, r.reach(), r.charge(), r.sustain(),
                    age, r.seed(), r.lie().heights(), r.lie().colours());
            } else {
                // the hybrid's roar: fronts of pressure and breath rolling out of the jaws for as long as it sounds
                AlloArt.roar(SINK, r.at().f_82479_ - cx, r.at().f_82480_ - cy, r.at().f_82481_ - cz, r.d().f_82479_, r.d().f_82480_, r.d().f_82481_,
                    r.reach(), r.half(), r.charge(), r.sustain(), age, r.seed());
            }
        }
        bows(cx, cy, cz, partial);
        for (Ring r : BREATHS) {
            if (!far(r.at(), cam)) {
                AlloArt.howl(SINK, r.at().f_82479_ - cx, r.at().f_82480_ - cy, r.at().f_82481_ - cz, r.d().f_82479_, r.d().f_82480_, r.d().f_82481_,
                    r.size(), clock - r.born() + partial, r.seed());
            }
        }
        for (Claw c : CLAWS) {
            if (!far(c.at(), cam)) {
                AlloArt.claw(SINK, c.at().f_82479_ - cx, c.at().f_82480_ - cy, c.at().f_82481_ - cz, c.d().f_82479_, c.d().f_82480_, c.d().f_82481_,
                    c.tilt(), c.reach(), c.charge(), clock - c.born() + partial, c.seed());
            }
        }
        for (Ring b : BITES) {
            if (!far(b.at(), cam)) {
                AlloArt.bite(SINK, b.at().f_82479_ - cx, b.at().f_82480_ - cy, b.at().f_82481_ - cz, b.d().f_82479_, b.d().f_82481_, b.size(),
                    clock - b.born() + partial, b.seed());
            }
        }
        for (Ring r : RINGS) {
            if (!far(r.at(), cam)) {
                AlloArt.impact(SINK, r.at().f_82479_ - cx, r.at().f_82480_ - cy, r.at().f_82481_ - cz, r.d().f_82479_, r.d().f_82480_, r.d().f_82481_,
                    r.size(), clock - r.born() + partial, r.seed());
            }
        }
    }

    /** The wall of air ahead of every beast at the charge, as strong as it is fast. */
    private static void bows(double cx, double cy, double cz, float partial) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        for (Map.Entry<Integer, Entry> en : ENTRIES.entrySet()) {
            Entry e = en.getValue();
            if (e.lastHold != AlloForm.STAMPEDE || e.holdWeight <= 0.0F && e.holdWeightO <= 0.0F || !(level.m_6815_(en.getKey()) instanceof Player player)) {
                continue;
            }
            Vec3 feet = player.m_20318_(partial);
            double power = (e.holdWeightO + (e.holdWeight - e.holdWeightO) * partial) * Math.min(1.0, e.speed / (0.6 * AlloRules.STAMPEDE_SPEED));
            double r = Math.toRadians(yaw(e, player, partial));
            double[] jaws = AlloScene.bite(true, AlloForm.STAMPEDE, clock - e.holdStart + partial, true);
            double fx = -Math.sin(r);
            double fz = Math.cos(r);
            AlloArt.bow(SINK, feet.f_82479_ + fx * (jaws[0] + 1.0) - cx, feet.f_82480_ + jaws[1] - 0.8 - cy, feet.f_82481_ + fz * (jaws[0] + 1.0) - cz, fx, fz,
                AlloRules.BOW, power, clock - e.holdStart + partial, en.getKey());
        }
    }
}
