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
package com.hexhaki.piece.client.itsumade;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.HexPiece;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.itsumade.ItsuForm;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.ItsuMoves;
import com.hexhaki.piece.server.ItsuSaint;
import com.hexhaki.piece.server.ItsuServer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 3.9.4 (the owner: "New Fruit ... Rarity: Mythical Type: Zoan ... Z - Transforms (DIsturbing progressive transformation)", "Fruit "????"
 * Renamed to "Itsumade"", "Size: 10 blocks tall, big wing span", "All fire should feel alive ... act like Tori Tori No Mi", "The fire
 * all of it also has to glow, black fire glows black, the rest glows orange"; then, of the shells round it: "This is not glow. This is
 * smoke ... I don't like it, and it's ugly": none now, its fire is bright on its own): the owner's Itsumade drawn over a player in its form
 * (server/ItsuServer), as the phoenix is (client/phoenix/PhoenixFx: the model skinned on the CPU each frame, written straight into the
 * game's entity buffers, drawn both sides): its own colours (a colour a vertex and its head's texture, tools/itsumade_bake.py) shaded by a
 * fixed light on its own form and by the world's light where it stands; its fire full bright, alive (ItsuForm.flow) and hot
 * (ItsuForm.heat). Its pose
 * follows how the player moves (ItsuForm.pose: hovering, flying slow and fast, gliding, diving, flaring to land, the touchdown, standing
 * level as a bird on the ground and stalking). The change (ItsuForm.change, size): it tears out of the convulsing human in lurches and
 * folds back into it. The human is hidden while it is out; one's own camera pulls back to see it whole.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ItsuFx {
    static final ResourceLocation TEXTURE = ResourceLocation.m_214293_("hexhaki", "textures/piece/itsumade/itsumade.png");
    static long clock;
    private static boolean kitAdded;
    private static boolean fromFirstPerson;
    private static DragonModel model;
    private static ItsuForm.Shape shape;
    /** After 4.8.2: its eyes from the player's feet standing and hovering (ItsuForm.eyeOffset), found once: the first-person camera. */
    private static final float[] EYE_GROUND = new float[3];
    private static final float[] EYE_AIR = new float[3];
    /** One's own first-person camera as last placed (world; null when not first person in it). */
    private static Vec3 firstEye;
    /** How high its chest stands over its feet (ItsuForm.chestHeight), found once. */
    private static float chestHeight = 3.0F;
    private static boolean failed;
    /** Its own shading: a light from above, ahead and to its left (model space), and how dark its shade side goes. */
    static final float[] LIGHT = {0.35F, 0.8F, -0.45F};
    static final float SHADE = 0.55F;

    /** One player's Itsumade on this client. */
    static final class Entry {
        int phase;
        long start;
        final ItsuForm.Motion motion = new ItsuForm.Motion();
        final ItsuForm.Motion was = new ItsuForm.Motion();
        float stride;
        float strideO;
        long landed = -100;
        boolean grounded;
        float yaw;
        float yawO;
        boolean turned;
        float bank;
        float bankO;
        double x;
        double y;
        double z;
        double vx;
        double vy;
        double vz;
        boolean placed;
        double fell;
        DragonPose pose;
        float[][] pos;
        float[][] nrm;
        float drawnScale;
        float alive;
        boolean shown;
        /** The human's model scaled this frame (RenderPlayerEvent.Pre pushed, Post pops). */
        boolean scaled;
        /** 3.9.7: its moves (server/ItsuMoves): when the gust and the bite began, the Bow's end, the beam's charge, the beam, the grip. */
        long gustFrom = -1000;
        long biteFrom = -1000;
        long bowUntil = -1;
        long chargeFrom = -1;
        long beamFrom = -1;
        int beamLife;
        double beamWidth;
        double beamLength;
        double beamCharge;
        double[] beamWay = new double[3];
        boolean gripping;
        float grip;
        /** Its mouth this frame (world) and points on its skin (world, 3 a point) for the Bow's bolts. */
        final double[] mouth = new double[3];
        final double[] mouthWay = new double[3];
        /** 4.1.2: how wide the beak gapes (blocks), for the charge's ball. */
        double gape;
        /** 4.1.4: when it last left the ground going up (client ticks; -1 never). */
        long takeoffFrom = -1;
        /** 4.1.4: when its talons last struck (M2; client ticks; -1 never). */
        long grabFrom = -1;
        double[] skin = new double[0];
        /** 4.0.5: points of its fire and of its black ribbon (world, 3 a point) as drawn last, for the change's particles. */
        double[] fire = new double[0];
        double[] ribbon = new double[0];
        /**
         * After 4.8.2: the remade fire's places as drawn last (world: itsumade/ItsuFlames over ItsuForm.flames), how far the change
         * has grown its fire and its arch, and whether its body was drawn this frame (not one's own in first person).
         */
        double[] arch = new double[0];
        double[] fireRoot = new double[0];
        double[] fireWay = new double[0];
        double[] fireSize = new double[0];
        float grownFire = 1.0F;
        float grownRibbon = 1.0F;
        boolean flamesDrawn;
    }

    static final Map<Integer, Entry> ENTRIES = new HashMap<>();
    /** 4.0.2: the Yokai Beam's fireballs burning (x, y, z, radius, the tick it began, its life, its user). */
    static final java.util.List<double[]> FIREBALLS = new java.util.ArrayList<>();
    /** Devil Embers in flight: x, y, z where it left, its step a tick, when, its life (ticks), its id, its user. */
    static final java.util.List<double[]> EMBERS = new java.util.ArrayList<>();
    /**
     * After 4.8.2: the new moves' fire under way (itsumade/ItsuOmen): {kind (1 a burst leaping on, 2 black fire on the ground, 3 the
     * eruption, 4 the skin gathering, 5 the nova, 6 a wisp's burst), x, y, z, ax, ay, az, start, life, seed, size, user}.
     */
    static final java.util.List<double[]> OMENS = new java.util.ArrayList<>();
    /** An ember's size (blocks round). */
    static final int FIREBALL_LIFE = 56;
    static final int HIT_LIFE = 22;

    private ItsuFx() {
    }

    static DragonModel model() {
        if (model == null && !failed) {
            try (InputStream in = ItsuFx.class.getResourceAsStream("/assets/hexhaki/itsumade/itsumade.sry")) {
                if (in == null) {
                    throw new java.io.IOException("assets/hexhaki/itsumade/itsumade.sry is missing");
                }
                model = DragonModel.read(in);
                shape = new ItsuForm.Shape(model);
                chestHeight = ItsuForm.chestHeight(model, shape);
                ItsuForm.eyeOffset(model, shape, new DragonPose(model), true, chestHeight, EYE_GROUND);
                ItsuForm.eyeOffset(model, shape, new DragonPose(model), false, chestHeight, EYE_AIR);
            } catch (java.io.IOException | RuntimeException e) {
                failed = true;
                HexPiece.LOGGER.error("HexPiece: the Itsumade's model could not be read", e);
            }
        }
        return model;
    }

    /** client/dragon/UoFx hands on the Itsumade's messages (server/ItsuServer: 440 to 459). */
    public static void accept(S2CUoFx m) {
        if (m.kind() >= com.hexhaki.piece.server.ItsuGates.FORM && m.kind() <= com.hexhaki.piece.server.ItsuGates.END) {
            ItsuGateFx.accept(m); // 3.9.9: Hellish Teleport
            return;
        }
        if (m.kind() >= ItsuSaint.STARE && m.kind() <= ItsuSaint.PULSE) {
            ItsuSaintFx.accept(m); // 3.9.8: the human's moves
            return;
        }
        if (m.kind() == ItsuMoves.HIT || m.kind() == ItsuMoves.FIREBALL) {
            // 4.0.2: the Yokai Beam's own fire where it strikes and its big ball of fire at its end (never the dragon's)
            FIREBALLS.add(new double[] {m.x(), m.y(), m.z(), m.size() * (m.kind() == ItsuMoves.FIREBALL ? 1.0 : 0.45), clock,
                m.kind() == ItsuMoves.FIREBALL ? FIREBALL_LIFE : HIT_LIFE, m.user()});
            return;
        }
        // after 4.8.2: the new moves' fire (itsumade/ItsuOmen): a burst leaping on, the black fire left on the ground, the eruption, the
        // skin gathering (following its Itsumade) and the nova; the swept beam's new way
        if (m.kind() == ItsuMoves.EMBER_CHAIN) {
            OMENS.add(new double[] {1, m.x(), m.y(), m.z(), m.ax(), m.ay(), m.az(), clock, m.ticks(), m.id(), 0, m.user()});
            return;
        }
        if (m.kind() == ItsuMoves.GROUND_FIRE) {
            OMENS.add(new double[] {2, m.x(), m.y(), m.z(), 0, 0, 0, clock, m.ticks(), m.id() * 7 + m.user(), m.size(), m.user()});
            return;
        }
        if (m.kind() == ItsuMoves.PLUNGE) {
            OMENS.add(new double[] {3, m.x(), m.y(), m.z(), 0, 0, 0, clock, m.ticks(), m.id(), m.size(), m.user()});
            return;
        }
        if (m.kind() == ItsuMoves.REBIRTH) {
            boolean nova = m.bx() > 0.5F;
            OMENS.add(new double[] {nova ? 5 : 4, m.x(), m.y(), m.z(), 0, 0, 0, clock, m.ticks(), m.user(), m.size(), m.user()});
            return;
        }
        if (m.kind() == ItsuMoves.BEAM_AIM) {
            Entry e = ENTRIES.get(m.user());
            double l = Math.sqrt(m.ax() * m.ax() + m.ay() * m.ay() + m.az() * m.az());
            if (e != null && l > 1.0E-6) {
                e.beamWay[0] = m.ax() / l;
                e.beamWay[1] = m.ay() / l;
                e.beamWay[2] = m.az() / l;
            }
            return;
        }
        if (m.kind() == ItsuMoves.EMBER) {
            // after 4.8.2, Ill Omen Swarm: a wisp told again as it turns on its foe: on from where it is drawn now, its new way
            for (double[] e : EMBERS) {
                if ((int) e[8] == m.id() && (int) e[9] == m.user()) {
                    double age = clock - e[6];
                    e[0] += e[3] * age;
                    e[1] += e[4] * age;
                    e[2] += e[5] * age;
                    e[3] = m.ax();
                    e[4] = m.ay();
                    e[5] = m.az();
                    e[6] = clock;
                    e[7] = m.ticks();
                    return;
                }
            }
            // Devil Embers: one small fireball out of the jaws, flying on until the first block in its way (or the server stops it)
            double vx = m.ax();
            double vy = m.ay();
            double vz = m.az();
            double speed = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
            double life = m.ticks();
            ClientLevel level = Minecraft.m_91087_().f_91073_;
            double ex = m.x();
            double ey = m.y();
            double ez = m.z();
            Minecraft mc = Minecraft.m_91087_();
            if (firstEye != null && mc.f_91074_ != null && m.user() == mc.f_91074_.m_19879_()
                && mc.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
                // after 4.8.2: one's own, in first person, out of the same place under the view as the beam (the beak is out of sight)
                Vec3 look = mc.f_91074_.m_20252_(1.0F);
                double[] at = underView(firstEye, new double[] {look.f_82479_, look.f_82480_, look.f_82481_});
                ex = at[0];
                ey = at[1];
                ez = at[2];
            }
            if (level != null) {
                Vec3 from = new Vec3(ex, ey, ez);
                net.minecraft.world.phys.BlockHitResult wall = level.m_45547_(new net.minecraft.world.level.ClipContext(from,
                    from.m_82520_(vx * life, vy * life, vz * life), net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.NONE, null));
                if (wall.m_6662_() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                    life = Math.min(life, wall.m_82450_().m_82554_(from) / speed);
                }
            }
            EMBERS.add(new double[] {ex, ey, ez, vx, vy, vz, clock, life, m.id(), m.user()});
            return;
        }
        if (m.kind() == ItsuMoves.EMBER_HIT) {
            EMBERS.removeIf(e -> (int) e[8] == m.id() && (int) e[9] == m.user());
            // after 4.8.2: a burst of black flame (ItsuOmen.burst)
            OMENS.add(new double[] {6, m.x(), m.y(), m.z(), 0, 0, 0, clock, com.hexhaki.piece.itsumade.ItsuOmen.BURST_LIFE, m.id(), 1.0, m.user()});
            return;
        }
        if (m.kind() == ItsuServer.SMOKE) {
            smoke(m.x(), m.y(), m.z(), m.bx());
            return;
        }
        if (m.kind() >= ItsuMoves.GUST && m.kind() <= ItsuMoves.GRIP) {
            move(m);
            return;
        }
        if (m.kind() != ItsuServer.PHASE) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        boolean self = minecraft.f_91074_ != null && minecraft.f_91074_.m_19879_() == m.user();
        int phase = Math.round(m.bx());
        Entry entry = ENTRIES.get(m.user());
        if (phase == ItsuForm.HUMAN) {
            ENTRIES.remove(m.user());
            if (self) {
                back(minecraft);
            }
            return;
        }
        long start = clock - m.ticks();
        if (entry == null) {
            entry = new Entry();
            ENTRIES.put(m.user(), entry);
        } else if (entry.phase == phase && Math.abs(entry.start - start) <= 2) {
            return; // told again (for whoever came near): nothing new
        }
        entry.phase = phase;
        entry.start = start;
        if (phase == ItsuForm.FORMING && m.ticks() == 0 && self) {
            out(minecraft);
        }
    }

    /**
     * 3.9.7 (the owner's passive: "he vanishes in a black smoke and appears somewhere safe 10 blocks away"): a burst of black smoke the
     * height of a body at the point: the dense dark smoke rolling out and up, thinner wisps round it.
     */
    static void smoke(double x, double y, double z, double height) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < 70; i++) {
            double a = random.nextDouble() * Math.PI * 2.0;
            double r = 0.15 + random.nextDouble() * 0.5;
            double h = random.nextDouble() * height;
            level.m_7106_(net.minecraft.core.particles.ParticleTypes.f_123796_, x + Math.cos(a) * r, y + h, z + Math.sin(a) * r,
                Math.cos(a) * 0.06, 0.03 + random.nextDouble() * 0.05, Math.sin(a) * 0.06);
        }
        for (int i = 0; i < 30; i++) {
            double a = random.nextDouble() * Math.PI * 2.0;
            level.m_7106_(net.minecraft.core.particles.ParticleTypes.f_123762_, x + Math.cos(a) * 0.4, y + random.nextDouble() * height,
                z + Math.sin(a) * 0.4, Math.cos(a) * 0.12, 0.05, Math.sin(a) * 0.12);
        }
    }

    /** 3.9.7: one of its moves (server/ItsuMoves) begun, struck or ended. */
    static void move(S2CUoFx m) {
        Entry entry = ENTRIES.get(m.user());
        Minecraft minecraft = Minecraft.m_91087_();
        if (entry == null || minecraft.f_91073_ == null) {
            return;
        }
        switch (m.kind()) {
            case ItsuMoves.GUST -> entry.gustFrom = clock;
            case ItsuMoves.BITE -> entry.biteFrom = clock;
            case ItsuMoves.BOW -> entry.bowUntil = m.id() == 1 ? clock + m.ticks() : -1;
            case ItsuMoves.CHARGE -> entry.chargeFrom = m.id() == 1 ? clock : -1;
            case ItsuMoves.BEAM -> {
                // 4.0.2 (the owner: "I asked not to be able to move or look around while firing it after releasing the beam")
                double hl = Math.sqrt(m.ax() * m.ax() + m.az() * m.az());
                // after 4.8.2, Calamity Sweep: the view follows the mouse, slowly (the beam turns after it as slowly on the server)
                com.hexhaki.piece.client.dragon.AimLock.sweep(m.user(), (float) Math.toDegrees(Math.atan2(-m.ax(), m.az())),
                    (float) -Math.toDegrees(Math.atan2(m.ay(), hl)), m.ticks(), ItsuMoves.SWEEP_TURN);
                entry.chargeFrom = -1;
                entry.beamFrom = clock;
                entry.beamLife = m.ticks();
                entry.beamWidth = m.bx();
                entry.beamLength = m.by();
                entry.beamCharge = m.size();
                double l = Math.sqrt(m.ax() * m.ax() + m.ay() * m.ay() + m.az() * m.az());
                entry.beamWay[0] = m.ax() / Math.max(1.0E-6, l);
                entry.beamWay[1] = m.ay() / Math.max(1.0E-6, l);
                entry.beamWay[2] = m.az() / Math.max(1.0E-6, l);
            }
            case ItsuMoves.BEAM_OFF -> entry.beamFrom = -1;
            case ItsuMoves.GRIP -> {
                // 4.1.4: every grab is a strike (the talons thrown forward and down, open, snapping shut); caught, it carries after it
                if (m.bx() > 1.5F) {
                    entry.grabFrom = clock;
                } else {
                    entry.gripping = m.bx() > 0.5F;
                    if (entry.gripping) {
                        entry.grabFrom = clock;
                    }
                }
            }
            case ItsuMoves.BOLT -> bolt(minecraft.f_91073_, entry, m.user(), m.x(), m.y(), m.z(), m.id());
            default -> {
            }
        }
    }

    /**
     * 3.9.7 (the owner's Bow: "THe lightning never comes from the inside of the transformation model"): one bolt of the Conqueror's
     * lightning from the point of its skin nearest the target (as it was drawn last) out to it.
     */
    static void bolt(ClientLevel level, Entry entry, int user, double tx, double ty, double tz, long seed) {
        double[] skin = entry.skin;
        if (skin.length < 3) {
            return;
        }
        int best = 0;
        double bestD = Double.MAX_VALUE;
        for (int k = 0; k < skin.length / 3; k++) {
            double dx = skin[k * 3] - tx;
            double dy = skin[k * 3 + 1] - ty;
            double dz = skin[k * 3 + 2] - tz;
            double d = dx * dx + dy * dy + dz * dz;
            if (d < bestD) {
                bestD = d;
                best = k;
            }
        }
        double bx = skin[best * 3];
        double by = skin[best * 3 + 1];
        double bz = skin[best * 3 + 2];
        net.minecraft.world.entity.Entity owner = level.m_6815_(user);
        // 4.0.2 (the owner: "the Conqueror Lightning is not the same as the one in the mod"): the release's very bolt
        com.hexhaki.piece.client.haki.HakiBolts.sparks(level, owner, bx, by, bz, com.hexhaki.piece.haki.ConquerorStorm.between(new double[3],
            new double[] {tx - bx, ty - by, tz - bz}, 1.0, 0.0F, seed), 0.0, 0.0F);
        com.hexhaki.piece.client.haki.HakiBolts.zap(level, tx, ty, tz, 0.7F);
    }

    /** One's own Itsumade came out: third person (if it was first). */
    static void out(Minecraft minecraft) {
        if (minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
            fromFirstPerson = true;
        }
    }

    /** It went back: first person again if that is where it came from. */
    static void back(Minecraft minecraft) {
        if (fromFirstPerson && minecraft.f_91066_.m_92176_() == CameraType.THIRD_PERSON_BACK) {
            minecraft.f_91066_.m_92157_(CameraType.FIRST_PERSON);
        }
        fromFirstPerson = false;
    }

    static float ticks(Entry entry, float partial) {
        return clock - entry.start + partial;
    }

    /** How far the player is the Itsumade now (0 to 1): its camera pulls back as it grows. */
    static float presence(Entry entry, float partial) {
        return Math.max(0.0F, Math.min(1.0F, ItsuForm.size(entry.phase, ticks(entry, partial))));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        if (!kitAdded) {
            kitAdded = true;
            ClientKits.KITS.put(Fruit.ITSU, new ItsuClient());
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || ENTRIES.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<Integer, Entry>> it = ENTRIES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Entry> e = it.next();
            if (!(level.m_6815_(e.getKey()) instanceof Player player)) {
                it.remove();
                continue;
            }
            follow(e.getValue(), player);
            changing(level, e.getValue(), player);
            if (clock - e.getValue().gustFrom == ItsuMoves.GUST_AT) {
                gust(level, player);
            }
        }
    }

    /**
     * 4.0.5 (the owner, of the transformation: "There's no particles on the transformation"): the change seen, beat by beat, as short
     * bursts (never a cloud left round it): the convulsing human smoking, embers flicking off it; at every crack of its bones (every
     * lurch) a burst of black smoke off the body; at the swap the creature tearing out of a great eruption of smoke; the black ribbon
     * smoking as it snaps alight; flames licking up off all its fire as it catches; at the scream a breath of smoke out of the beak; going
     * back, the fire dying into smoke and the body collapsing in bursts of smoke at each crack. Minecraft's own particles.
     */
    static void changing(ClientLevel level, Entry entry, Player player) {
        if (entry.phase != ItsuForm.FORMING && entry.phase != ItsuForm.UNFORMING) {
            return;
        }
        long t = clock - entry.start;
        java.util.Random random = new java.util.Random(clock * 31L + player.m_19879_());
        double x = player.m_20185_();
        double y = player.m_20186_();
        double z = player.m_20189_();
        boolean forming = entry.phase == ItsuForm.FORMING;
        float human = ItsuForm.humanScale(entry.phase, t);
        boolean hidden = ItsuForm.humanHidden(entry.phase, t);
        long[] cracks = forming ? com.hexhaki.piece.server.ItsuServer.CRACKS : com.hexhaki.piece.server.ItsuServer.CRACKS_BACK;
        boolean crack = false;
        for (long c : cracks) {
            crack |= c == t;
        }
        // the human convulsing: smoke wisps rising off it, an ember now and then
        if (!hidden && t % 2 == 0) {
            double h = 1.8 * human;
            for (int i = 0; i < 3; i++) {
                double a = random.nextDouble() * Math.PI * 2.0;
                double r = 0.3 * human;
                level.m_7106_(ParticleTypes.f_123762_, x + Math.cos(a) * r, y + random.nextDouble() * h, z + Math.sin(a) * r,
                    Math.cos(a) * 0.02, 0.05 + random.nextDouble() * 0.04, Math.sin(a) * 0.02);
            }
            if (random.nextInt(3) == 0) {
                level.m_7106_(ParticleTypes.f_175834_, x + (random.nextDouble() - 0.5) * 0.6 * human, y + random.nextDouble() * h,
                    z + (random.nextDouble() - 0.5) * 0.6 * human, 0.0, 0.04, 0.0);
            }
        }
        // every crack of its bones: a burst of black smoke off the body (the human's, or the creature's skin)
        if (crack) {
            burst(level, random, hidden ? entry.skin : null, x, y + 1.0 * human, z, 0.6 * human, 18, 0.12);
        }
        // the swap (and the way back's unswap): the creature tears out of a great eruption of smoke
        if (forming && t == (long) ItsuForm.SWAP || !forming && t == (long) ItsuForm.UNSWAP) {
            double size = ItsuForm.SCALE * ItsuForm.SWAP_SIZE * 4.0;
            for (int i = 0; i < 60; i++) {
                double a = random.nextDouble() * Math.PI * 2.0;
                double up = random.nextDouble();
                double sp = 0.15 + random.nextDouble() * 0.25;
                level.m_7106_(i % 3 == 0 ? ParticleTypes.f_123796_ : ParticleTypes.f_123755_, x + Math.cos(a) * 0.8, y + up * size,
                    z + Math.sin(a) * 0.8, Math.cos(a) * sp, 0.04 + up * 0.08, Math.sin(a) * sp);
            }
        }
        // the black ribbon smoking as it snaps alight
        if (forming && t >= 34 && t < 46 && entry.ribbon.length >= 3) {
            for (int i = 0; i < 4; i++) {
                int k = random.nextInt(entry.ribbon.length / 3) * 3;
                level.m_7106_(ParticleTypes.f_123755_, entry.ribbon[k], entry.ribbon[k + 1], entry.ribbon[k + 2],
                    (random.nextDouble() - 0.5) * 0.04, 0.03 + random.nextDouble() * 0.04, (random.nextDouble() - 0.5) * 0.04);
            }
        }
        // the fire catching: flames licking up off all of it; going back, dying into smoke
        if (entry.fire.length >= 3 && (forming && t >= 42 && t < 58 || !forming && t < 10)) {
            for (int i = 0; i < (forming ? 7 : 5); i++) {
                int k = random.nextInt(entry.fire.length / 3) * 3;
                level.m_7106_(forming ? ParticleTypes.f_175834_ : ParticleTypes.f_123762_, entry.fire[k], entry.fire[k + 1],
                    entry.fire[k + 2], (random.nextDouble() - 0.5) * 0.03, 0.05 + random.nextDouble() * 0.06, (random.nextDouble() - 0.5) * 0.03);
            }
        }
        // the scream: a breath of smoke out of the beak
        if (forming && t >= 48 && t < 56 && t % 2 == 0) {
            for (int i = 0; i < 6; i++) {
                double sp = 0.25 + random.nextDouble() * 0.3;
                level.m_7106_(ParticleTypes.f_123755_, entry.mouth[0], entry.mouth[1], entry.mouth[2],
                    entry.mouthWay[0] * sp + (random.nextDouble() - 0.5) * 0.08, entry.mouthWay[1] * sp + (random.nextDouble() - 0.5) * 0.08,
                    entry.mouthWay[2] * sp + (random.nextDouble() - 0.5) * 0.08);
            }
        }
    }

    /** A burst of black smoke off points of its skin (or round a point when there are none yet), thrown outward. */
    static void burst(ClientLevel level, java.util.Random random, double[] skin, double x, double y, double z, double r, int count,
                      double speed) {
        for (int i = 0; i < count; i++) {
            double px;
            double py;
            double pz;
            if (skin != null && skin.length >= 3) {
                int k = random.nextInt(skin.length / 3) * 3;
                px = skin[k];
                py = skin[k + 1];
                pz = skin[k + 2];
            } else {
                double a = random.nextDouble() * Math.PI * 2.0;
                px = x + Math.cos(a) * r;
                py = y + (random.nextDouble() - 0.3) * r * 2.0;
                pz = z + Math.sin(a) * r;
            }
            double dx = px - x;
            double dz = pz - z;
            double dl = Math.max(0.2, Math.sqrt(dx * dx + dz * dz));
            level.m_7106_(ParticleTypes.f_123755_, px, py, pz, dx / dl * speed, 0.02 + random.nextDouble() * 0.05, dz / dl * speed);
        }
    }

    /**
     * 3.9.7: the Wind Gust's wind as the wings come down: dust and air thrown out over the cone ahead (fifty degrees either side, the
     * gust's 24 blocks), fast near, slowing as it spreads.
     */
    static void gust(ClientLevel level, Player player) {
        Vec3 look = player.m_20154_();
        double yaw = Math.atan2(-look.f_82479_, look.f_82481_);
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < 90; i++) {
            double a = yaw + Math.toRadians((random.nextDouble() * 2.0 - 1.0) * 50.0);
            double fx = -Math.sin(a);
            double fz = Math.cos(a);
            double speed = 0.9 + random.nextDouble() * 1.4;
            double side = (random.nextDouble() * 2.0 - 1.0) * 6.0;
            double x = player.m_20185_() + fx * 3.0 - fz * side;
            double z = player.m_20189_() + fz * 3.0 + fx * side;
            double y = player.m_20186_() + 0.5 + random.nextDouble() * 6.0;
            level.m_7106_(net.minecraft.core.particles.ParticleTypes.f_123759_, x, y, z, fx * speed, -0.05 + random.nextDouble() * 0.1,
                fz * speed);
        }
    }

    /** How high over the ground (blocks) it starts to brake to land when dropping. */
    static final double FLARE_HEIGHT = 7.0;
    /** Blocks walked a stride (both feet) before the model is in: 5.8.4, the owner's Walk's own (ItsuForm.Shape.strideBlocks). */
    static final float STRIDE = 3.0F;

    /**
     * Its motion from how the player moves this tick (each eased): its speed, gliding when fast and level, diving when dropping fast,
     * standing and walking on the ground, flaring as it drops close over the ground, the touchdown; its facing turned toward the look
     * and banked into the turn.
     */
    static void follow(Entry entry, Player player) {
        double px = player.m_20185_();
        double py = player.m_20186_();
        double pz = player.m_20189_();
        if (entry.placed) {
            entry.vx = px - entry.x;
            entry.vy = py - entry.y;
            entry.vz = pz - entry.z;
        }
        entry.x = px;
        entry.y = py;
        entry.z = pz;
        entry.placed = true;
        ItsuForm.Motion mo = entry.motion;
        ItsuForm.Motion was = entry.was;
        was.speed = mo.speed;
        was.glide = mo.glide;
        was.dive = mo.dive;
        was.perch = mo.perch;
        was.walk = mo.walk;
        was.flare = mo.flare;
        double flat = Math.sqrt(entry.vx * entry.vx + entry.vz * entry.vz);
        boolean ground = player.m_20096_();
        float speed = ground ? 0.0F : (float) Math.min(1.0, flat / 0.9);
        float dive = ground ? 0.0F : (float) Math.max(0.0, Math.min(1.0, (-entry.vy - 0.35) / 0.45));
        // 4.3.4: gliding only coasting down at speed (level or climbing fast it beats: the owner's fast_forward_flight)
        float glide = !ground && speed > 0.55F && entry.vy < -0.04 && entry.vy > -0.35 ? 1.0F : 0.0F;
        float perch = ground ? 1.0F : 0.0F;
        float walk = ground ? (float) Math.min(1.0, flat / 0.18) : 0.0F;
        float flare = !ground && entry.vy < -0.05 && groundBelow(player) < FLARE_HEIGHT ? 1.0F : 0.0F;
        if (ground && !entry.grounded && entry.fell < -0.12) {
            entry.landed = clock;
        }
        // 4.1.4 (the owner: "I need a take off animation"): leaving the ground going up, the take-off runs
        if (!ground && entry.grounded && entry.vy > 0.02) {
            entry.takeoffFrom = clock;
            // 4.3.4: the beat counted from the take-off (its two great beats are the owner's flight's from the stroke's top; the
            // flight goes on from where they end)
            mo.springs.beat = 0.0F;
            mo.springs.beatO = 0.0F;
        }
        entry.grounded = ground;
        entry.fell = entry.vy;
        mo.speed += (speed - mo.speed) * 0.12F;
        mo.dive += (dive - mo.dive) * 0.1F;
        mo.glide += (glide - mo.glide) * (glide > mo.glide ? 0.025F : 0.12F);
        mo.perch += (perch - mo.perch) * (perch > mo.perch ? 0.25F : 0.18F);
        mo.walk += (walk - mo.walk) * 0.2F;
        mo.flare += (flare - mo.flare) * 0.2F;
        // 4.1.3: how far the ground is below (the hanging tail trails down to it, never through it: ItsuForm.floor)
        mo.below = ground ? 0.0F : (float) groundBelow(player, BELOW_REACH);
        entry.strideO = entry.stride;
        if (ground) {
            entry.stride += (float) (flat / (shape != null ? shape.strideBlocks : STRIDE) * 2.0 * Math.PI);
            if (entry.stride > 2000.0F * Math.PI) {
                entry.stride -= (float) (2000.0 * Math.PI);
                entry.strideO -= (float) (2000.0 * Math.PI);
            }
        }
        float look = player.m_146908_();
        entry.yawO = entry.yaw;
        if (!entry.turned) {
            entry.yaw = look;
            entry.yawO = look;
            entry.turned = true;
        }
        float turn = wrap(look - entry.yaw);
        entry.yaw += turn * (ground ? 0.25F : 0.35F);
        // 4.0.5: how fast it turns and climbs, for its tail and its mane to swing after (ItsuForm.step)
        mo.turnRate += (wrap(entry.yaw - entry.yawO) * 20.0F - mo.turnRate) * 0.5F;
        mo.climb += ((float) entry.vy * 20.0F - mo.climb) * 0.5F;
        ItsuForm.step(mo, 0.05F);
        entry.bankO = entry.bank;
        float bankTarget = Math.max(-35.0F, Math.min(35.0F, -turn * 0.9F * (0.3F + 0.7F * mo.speed) * (1.0F - mo.perch)));
        entry.bank += (bankTarget - entry.bank) * 0.18F;
    }

    static float wrap(float degrees) {
        float d = degrees % 360.0F;
        if (d >= 180.0F) {
            d -= 360.0F;
        }
        if (d < -180.0F) {
            d += 360.0F;
        }
        return d;
    }

    /** How far below the player's feet the ground is (blocks; more than 12: none near). */
    static double groundBelow(Player player) {
        return groundBelow(player, 12.0);
    }

    /** 4.1.3: how far the ground is under the player's feet (blocks), looking {@code reach} down; reach + 1 when none is near. */
    static double groundBelow(Player player, double reach) {
        Vec3 from = player.m_20182_();
        Vec3 to = from.m_82520_(0.0, -reach, 0.0);
        BlockHitResult hit = player.m_9236_().m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, player));
        return hit.m_6662_() == HitResult.Type.BLOCK ? from.f_82480_ - hit.m_82450_().f_82480_ : reach + 1.0;
    }

    /** 4.1.3: how far down the ground is looked for under it in the air (its tail hangs about 36 blocks). */
    static final double BELOW_REACH = 40.0;

    /** 4.6.7: whether {@code id} is the Itsumade now (the human hidden: client/FormPainSounds). */
    public static boolean inForm(int id) {
        Entry entry = ENTRIES.isEmpty() ? null : ENTRIES.get(id);
        return entry != null && ItsuForm.humanHidden(entry.phase, ticks(entry, 0.0F));
    }

    /** The human hidden once the creature is out (or more than half out of it). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hideHuman(RenderPlayerEvent.Pre event) {
        if (ENTRIES.isEmpty()) {
            return;
        }
        Entry entry = ENTRIES.get(event.getEntity().m_19879_());
        if (entry != null && ItsuForm.humanHidden(entry.phase, ticks(entry, event.getPartialTick()))) {
            event.setCanceled(true);
        }
    }

    /**
     * 3.9.5 (the owner: "Instead of like the player progressively transforming, no. Just coming out of me"): while it is still the
     * human, the human's own body swells in jolts (ItsuForm.humanScale: taller more than wider) as it convulses, until it is the
     * creature; going back, it shrinks back to itself. Last of the listeners (nothing cancels the drawing after it), undone in Post.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void swell(RenderPlayerEvent.Pre event) {
        if (ENTRIES.isEmpty()) {
            return;
        }
        Entry entry = ENTRIES.get(event.getEntity().m_19879_());
        if (entry == null || entry.scaled) {
            return;
        }
        float k = ItsuForm.humanScale(entry.phase, ticks(entry, event.getPartialTick()));
        if (k > 1.001F) {
            PoseStack pose = event.getPoseStack();
            pose.m_85836_();
            float wide = (float) Math.pow(k, 0.85);
            pose.m_85841_(wide, k, wide);
            entry.scaled = true;
        }
    }

    @SubscribeEvent
    public static void swellDone(RenderPlayerEvent.Post event) {
        if (ENTRIES.isEmpty()) {
            return;
        }
        Entry entry = ENTRIES.get(event.getEntity().m_19879_());
        if (entry != null && entry.scaled) {
            event.getPoseStack().m_85849_();
            entry.scaled = false;
        }
    }

    @SubscribeEvent
    public static void hideHands(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        Entry entry = minecraft.f_91074_ == null || ENTRIES.isEmpty() ? null : ENTRIES.get(minecraft.f_91074_.m_19879_());
        if (entry != null && ItsuForm.humanHidden(entry.phase, ticks(entry, event.getPartialTick()))) {
            event.setCanceled(true);
        }
    }

    private static final ItsuForm.Motion NOW = new ItsuForm.Motion();
    private static final float[] PLACE = new float[12];
    private static final float[] FOOT = new float[3];
    private static final float[] MOUTH = new float[6];

    /** The Itsumades, after the entities. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || ENTRIES.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        DragonModel m = model();
        if (level == null || m == null) {
            return;
        }
        float partial = event.getPartialTick();
        Vec3 camera = event.getCamera().m_90583_();
        PoseStack stack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        boolean firstPerson = minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON;
        try {
            RenderType body = RenderType.m_110458_(TEXTURE);
            VertexConsumer out = buffers.m_6299_(body);
            for (Map.Entry<Integer, Entry> e : ENTRIES.entrySet()) {
                Entry entry = e.getValue();
                if (!(level.m_6815_(e.getKey()) instanceof Player player)) {
                    continue;
                }
                com.hexhaki.piece.client.FormHurt.of(player);
                entry.shown = false;
                entry.flamesDrawn = false;
                if (player == minecraft.f_91074_ && firstPerson) {
                    firstPersonFx(entry, player, camera, partial); // the eye is inside it: only the world and its fire are seen
                    continue;
                }
                draw(m, entry, player, level, stack, out, camera, partial, e.getKey());
            }
            buffers.m_109912_(body);
        } catch (RuntimeException failure) {
            HexPiece.LOGGER.error("HexPiece: an Itsumade could not be drawn", failure);
            ENTRIES.clear();
        }
    }

    static void draw(DragonModel m, Entry entry, Player player, ClientLevel level, PoseStack stack, VertexConsumer out, Vec3 camera,
                     float partial, int id) {
        float t = ticks(entry, partial);
        float size = ItsuForm.size(entry.phase, t);
        if (size < 0.02F) {
            return;
        }
        if (entry.pose == null) {
            entry.pose = new DragonPose(m);
            entry.pos = new float[m.parts.length][];
            entry.nrm = new float[m.parts.length][];
            for (int i = 0; i < m.parts.length; i++) {
                entry.pos[i] = new float[m.parts[i].vertices() * 3];
                entry.nrm[i] = new float[m.parts[i].vertices() * 3];
            }
        }
        ItsuForm.Motion mo = NOW;
        ItsuForm.Motion a = entry.was;
        ItsuForm.Motion b = entry.motion;
        boolean changing = entry.phase == ItsuForm.FORMING || entry.phase == ItsuForm.UNFORMING;
        mo.speed = changing ? 0.0F : a.speed + (b.speed - a.speed) * partial;
        mo.glide = changing ? 0.0F : a.glide + (b.glide - a.glide) * partial;
        mo.dive = changing ? 0.0F : a.dive + (b.dive - a.dive) * partial;
        mo.perch = changing ? 1.0F : a.perch + (b.perch - a.perch) * partial;
        mo.walk = changing ? 0.0F : a.walk + (b.walk - a.walk) * partial;
        mo.flare = changing ? 0.0F : a.flare + (b.flare - a.flare) * partial;
        float sinceLand = clock + partial - entry.landed;
        mo.land = sinceLand < 0.0F || sinceLand > 16.0F ? 0.0F : (float) Math.sin(sinceLand / 16.0 * Math.PI);
        mo.stride = entry.strideO + (entry.stride - entry.strideO) * partial;
        mo.look = player.f_19860_ + (player.m_146909_() - player.f_19860_) * partial;
        float bodyYaw = entry.yawO + wrap(entry.yaw - entry.yawO) * partial;
        mo.turn = changing ? 0.0F : wrap(player.m_146908_() - bodyYaw);
        mo.mouth = -1.0F;
        float now = clock + partial;
        float bite = (now - entry.biteFrom) / ItsuMoves.BITE_TICKS;
        mo.bite = changing || bite <= 0.0F || bite >= 1.0F ? 0.0F : bite;
        float gust = (now - entry.gustFrom) / ItsuMoves.GUST_TICKS;
        mo.gust = changing || gust < 0.0F || gust > 1.0F ? -1.0F : gust;
        entry.grip += ((entry.gripping ? 1.0F : 0.0F) - entry.grip) * 0.2F;
        mo.grip = entry.grip;
        mo.charge = entry.chargeFrom < 0 ? 0.0F : Math.min(1.0F, (now - entry.chargeFrom) / 80.0F);
        // Devil Embers: the jaws open while they spit, as the beam's pour opens them
        mo.pour = entry.beamFrom >= 0 && now - entry.beamFrom < entry.beamLife || entry.bowUntil > now ? 1.0F : 0.0F;
        mo.springs = b.springs;
        b.springs.partial = partial; // the tail drawn between the last tick's swing and this one's (ItsuForm.Springs)
        mo.turnRate = b.turnRate;
        mo.climb = b.climb;
        mo.below = b.below; // 4.1.3: the ground below (ItsuForm.floor)
        float off = (now - entry.takeoffFrom) / ItsuForm.TAKEOFF_TICKS;
        mo.takeoff = changing || entry.takeoffFrom < 0 || off < 0.0F || off > 1.0F ? -1.0F : off;
        float strike = (now - entry.grabFrom) / ItsuForm.GRAB_TICKS;
        mo.grab = changing || entry.grabFrom < 0 || strike < 0.0F || strike > 1.0F ? -1.0F : strike;
        // 4.0.6: the beat's own phase, between the last tick's and this one's (never seconds x a rate: that jumped the wings)
        mo.beat = b.springs.beatO + (b.springs.beat - b.springs.beatO) * partial;
        ItsuForm.change(entry.phase, t, mo);
        float seconds = (clock + partial) / 20.0F + (id % 17) * 0.31F;
        ItsuForm.pose(m, shape, entry.pose, mo, seconds);
        double x = player.f_19790_ + (player.m_20185_() - player.f_19790_) * partial;
        double y = player.f_19791_ + (player.m_20186_() - player.f_19791_) * partial;
        double z = player.f_19792_ + (player.m_20189_() - player.f_19792_) * partial;
        float yaw = entry.yawO + wrap(entry.yaw - entry.yawO) * partial;
        if (changing) {
            yaw = player.f_20884_ + wrap(player.f_20883_ - player.f_20884_) * partial; // as the human's body faces
        }
        float bank = changing ? 0.0F : entry.bankO + (entry.bank - entry.bankO) * partial;
        // climbing and dropping tilt it with the look, at speed
        float tilt = -mo.look * 0.35F * mo.speed * (1.0F - mo.perch);
        float s = ItsuForm.SCALE * size;
        // the anchor (3.9.5, the owner: "when you're landing, you go into the ground"): on the ground its feet's middle on the player's
        // feet; in the air its chest held chestHeight over the player's feet (its heave left to show), so it lands on its feet
        float[] g = entry.pose.global;
        // 4.0.5: under its talons (ItsuForm.footing: the ground its toes stand on)
        ItsuForm.footing(shape, entry.pose, FOOT);
        float footY = FOOT[1];
        float ax = FOOT[0];
        float az = FOOT[2];
        float cx = g[shape.chest * 12 + 3];
        float cy = g[shape.chest * 12 + 7] - ItsuForm.heave(mo, seconds) - chestHeight;
        float cz = g[shape.chest * 12 + 11];
        float p = mo.perch;
        float[] anchor = {cx + (ax - cx) * p, cy + (footY - cy) * p, cz + (az - cz) * p};
        // 4.6.7: it flinches when hurt: rears back and shakes (FormPain; FormHurt set to this player by the caller)
        float flinch = com.hexhaki.piece.client.FormHurt.flinch(partial);
        tilt += com.hexhaki.piece.FormPain.REAR * flinch * com.hexhaki.piece.FormPain.rear(mo.perch);
        bank += com.hexhaki.piece.FormPain.SHAKE * flinch * com.hexhaki.piece.client.FormHurt.shake(partial);
        placement(x - camera.f_82479_, y - camera.f_82480_, z - camera.f_82481_, yaw, tilt, bank, s, anchor, PLACE);
        Matrix4f view = stack.m_85850_().m_252922_();
        Vector3f o = view.transformPosition(new Vector3f(0.0F, 0.0F, 0.0F));
        Vector3f vx = view.transformDirection(new Vector3f(1.0F, 0.0F, 0.0F));
        Vector3f vy = view.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F));
        Vector3f vz = view.transformDirection(new Vector3f(0.0F, 0.0F, 1.0F));
        float[] v = {vx.x, vy.x, vz.x, o.x, vx.y, vy.y, vz.y, o.y, vx.z, vy.z, vz.z, o.z};
        float[] mat = mul(v, PLACE);
        Matrix3f turn = stack.m_85850_().m_252943_();
        Vector3f up = turn.transform(new Vector3f(0.0F, 1.0F, 0.0F));
        // the world's light where it stands (its body), full bright for its fire and its black ribbon
        int light = LevelRenderer.m_109541_(level, BlockPos.m_274561_(x, y + 1.0, z));
        float alive = changing ? mo.grown[ItsuForm.G_FIRE] : 1.0F;
        float wind = (1.0F - mo.perch) * (0.3F + 0.7F * mo.speed) + mo.perch * mo.walk * 0.35F;
        for (int i = 0; i < m.parts.length; i++) {
            DragonModel.Part part = m.parts[i];
            entry.pose.skin(part, entry.pos[i], entry.nrm[i]);
            ItsuForm.fold(shape, entry.pose, mo, i, entry.pos[i], entry.nrm[i]);
            if (shape.hiddenPart[i]) {
                continue; // after 4.8.2: the file's fire and arch, remade (itsumade/ItsuFlames, drawn with the effects)
            }
            ItsuForm.flow(shape, i, entry.pos[i], entry.nrm[i], seconds, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, wind, alive);
            ItsuForm.ribbonGrown(shape, entry.pose, i, entry.pos[i], mo.grown[ItsuForm.G_RIBBON]);
            emit(out, i, part, entry.pos[i], entry.nrm[i], mat, up, light, seconds, alive);
        }
        entry.grownFire = changing ? mo.grown[ItsuForm.G_FIRE] : 1.0F;
        entry.grownRibbon = changing ? mo.grown[ItsuForm.G_RIBBON] : 1.0F;
        entry.flamesDrawn = true;
        entry.drawnScale = s;
        record(entry, m, camera);
        entry.gape = ItsuForm.gape(shape, entry.pose) * s;
        entry.alive = alive;
        entry.shown = true;
    }

    /**
     * After 4.8.2 (the owner: "The yokai beam ... You can't see the beam in your screen"): one's own Itsumade in first person is not
     * drawn, which left its mouth unknown and the charge and the beam undrawn; now its mouth is just under the middle of the view
     * (itsumade/ItsuView.underView: along the beam while it pours, the look held by client/dragon/AimLock; else along the look), so
     * the charge's ball and the beam are seen leaving from under the brow toward the crosshair.
     */
    static void firstPersonFx(Entry entry, Player player, Vec3 camera, float partial) {
        float size = ItsuForm.size(entry.phase, ticks(entry, partial));
        if (size < 0.02F) {
            return;
        }
        boolean pouring = entry.beamFrom >= 0 && clock + partial - entry.beamFrom < entry.beamLife + 6;
        Vec3 look = player.m_20252_(partial);
        double[] w = pouring ? entry.beamWay : new double[] {look.f_82479_, look.f_82480_, look.f_82481_};
        double[] at = underView(camera, w);
        for (int r = 0; r < 3; r++) {
            entry.mouth[r] = at[r];
            entry.mouthWay[r] = w[r];
        }
        entry.drawnScale = ItsuForm.SCALE * size;
        entry.gape = com.hexhaki.piece.itsumade.ItsuView.FIRST_GAPE;
        entry.shown = true;
    }

    /** The place under the view the fire leaves from in first person (ItsuView.underView). */
    static double[] underView(Vec3 eye, double[] w) {
        return com.hexhaki.piece.itsumade.ItsuView.underView(new double[] {eye.f_82479_, eye.f_82480_, eye.f_82481_}, w);
    }

    /** Skin points kept for the Bow's bolts (every this many vertices of the body's parts). */
    static final int SKIN_EVERY = 97;

    /** 3.9.7: where its mouth is (its head bone's place, out along the beak) and points of its skin, in the world, as drawn now. */
    static void record(Entry entry, DragonModel m, Vec3 camera) {
        // 4.0.5 (the owner: "The moves are not centered. Like, they're not in the beak"): between its jaws near the beak's tip,
        // out along the beak (ItsuForm.mouth)
        ItsuForm.mouth(shape, entry.pose, MOUTH);
        double mx = MOUTH[0];
        double my = MOUTH[1];
        double mz = MOUTH[2];
        double fx = MOUTH[3];
        double fy = MOUTH[4];
        double fz = MOUTH[5];
        double fl = Math.max(1.0E-6, Math.sqrt(fx * fx + fy * fy + fz * fz));
        for (int r = 0; r < 3; r++) {
            entry.mouth[r] = PLACE[r * 4] * mx + PLACE[r * 4 + 1] * my + PLACE[r * 4 + 2] * mz + PLACE[r * 4 + 3] + (r == 0 ? camera.f_82479_
                : r == 1 ? camera.f_82480_ : camera.f_82481_);
            entry.mouthWay[r] = (PLACE[r * 4] * fx + PLACE[r * 4 + 1] * fy + PLACE[r * 4 + 2] * fz) / fl;
        }
        double wl = Math.max(1.0E-6, Math.sqrt(entry.mouthWay[0] * entry.mouthWay[0] + entry.mouthWay[1] * entry.mouthWay[1]
            + entry.mouthWay[2] * entry.mouthWay[2]));
        for (int r = 0; r < 3; r++) {
            entry.mouthWay[r] /= wl;
        }
        flamesOf(entry, camera);
        boolean changing = entry.phase == ItsuForm.FORMING || entry.phase == ItsuForm.UNFORMING;
        if (entry.bowUntil < clock && !changing) {
            return;
        }
        entry.skin = points(entry, m, camera, ItsuForm.BODY, SKIN_EVERY);
        if (changing) {
            entry.fire = points(entry, m, camera, ItsuForm.FIRE, 11);
            entry.ribbon = points(entry, m, camera, ItsuForm.RIBBON, 23);
        }
    }

    private static float[] archScratch = new float[0];
    private static float[] rootScratch = new float[0];
    private static float[] wayScratch = new float[0];
    private static float[] sizeScratch = new float[0];

    /** After 4.8.2: the remade fire's places (ItsuForm.flames) as drawn now, into the world (as the mouth: PLACE, the camera). */
    static void flamesOf(Entry entry, Vec3 camera) {
        int na = shape.archBones.length;
        int nf = shape.fireBone.length;
        if (archScratch.length != na * 3 || rootScratch.length != nf * 3) {
            archScratch = new float[na * 3];
            rootScratch = new float[nf * 3];
            wayScratch = new float[nf * 3];
            sizeScratch = new float[nf];
        }
        if (entry.arch.length != na * 3 || entry.fireRoot.length != nf * 3) {
            entry.arch = new double[na * 3];
            entry.fireRoot = new double[nf * 3];
            entry.fireWay = new double[nf * 3];
            entry.fireSize = new double[nf];
        }
        ItsuForm.flames(shape, entry.pose, archScratch, rootScratch, wayScratch, sizeScratch);
        double[] cam = {camera.f_82479_, camera.f_82480_, camera.f_82481_};
        for (int i = 0; i < na; i++) {
            for (int r = 0; r < 3; r++) {
                entry.arch[i * 3 + r] = PLACE[r * 4] * archScratch[i * 3] + PLACE[r * 4 + 1] * archScratch[i * 3 + 1]
                    + PLACE[r * 4 + 2] * archScratch[i * 3 + 2] + PLACE[r * 4 + 3] + cam[r];
            }
        }
        double s = Math.max(1.0E-6, Math.sqrt(PLACE[0] * PLACE[0] + PLACE[4] * PLACE[4] + PLACE[8] * PLACE[8]));
        for (int i = 0; i < nf; i++) {
            double wl = 0.0;
            for (int r = 0; r < 3; r++) {
                entry.fireRoot[i * 3 + r] = PLACE[r * 4] * rootScratch[i * 3] + PLACE[r * 4 + 1] * rootScratch[i * 3 + 1]
                    + PLACE[r * 4 + 2] * rootScratch[i * 3 + 2] + PLACE[r * 4 + 3] + cam[r];
                double w = PLACE[r * 4] * wayScratch[i * 3] + PLACE[r * 4 + 1] * wayScratch[i * 3 + 1] + PLACE[r * 4 + 2] * wayScratch[i * 3 + 2];
                entry.fireWay[i * 3 + r] = w;
                wl += w * w;
            }
            wl = Math.max(1.0E-9, Math.sqrt(wl));
            for (int r = 0; r < 3; r++) {
                entry.fireWay[i * 3 + r] /= wl;
            }
            entry.fireSize[i] = sizeScratch[i] * s;
        }
    }

    private static double[] archEye = new double[0];
    private static double[] rootEye = new double[0];

    /** After 4.8.2: its remade fire (itsumade/ItsuFlames), eye-relative: the black arch, the orange tongues streaming in its wind. */
    static void flames(Entry entry, Vec3 camera, float now, int seed) {
        if (archEye.length != entry.arch.length || rootEye.length != entry.fireRoot.length) {
            archEye = new double[entry.arch.length];
            rootEye = new double[entry.fireRoot.length];
        }
        double[] cam = {camera.f_82479_, camera.f_82480_, camera.f_82481_};
        for (int i = 0; i < archEye.length; i++) {
            archEye[i] = entry.arch[i] - cam[i % 3];
        }
        for (int i = 0; i < rootEye.length; i++) {
            rootEye[i] = entry.fireRoot[i] - cam[i % 3];
        }
        com.hexhaki.piece.itsumade.ItsuFlames.arch(SINK, archEye, archEye.length / 3, entry.drawnScale, entry.grownRibbon, now, seed);
        com.hexhaki.piece.itsumade.ItsuFlames.fire(SINK, rootEye, entry.fireWay, entry.fireSize, shape.fireHot, entry.fireSize.length,
            entry.grownFire, -entry.vx, -entry.vy, -entry.vz, now, seed + 3);
    }

    /** Points of its parts of one kind as drawn now (world, 3 a point): every {@code every}th vertex. */
    static double[] points(Entry entry, DragonModel m, Vec3 camera, int kind, int every) {
        java.util.List<double[]> points = new java.util.ArrayList<>();
        for (int i = 0; i < m.parts.length; i++) {
            if (shape.kind[i] != kind) {
                continue;
            }
            float[] pos = entry.pos[i];
            for (int v = (i * 13) % every; v < pos.length / 3; v += every) {
                double[] w = new double[3];
                for (int r = 0; r < 3; r++) {
                    w[r] = PLACE[r * 4] * pos[v * 3] + PLACE[r * 4 + 1] * pos[v * 3 + 1] + PLACE[r * 4 + 2] * pos[v * 3 + 2] + PLACE[r * 4 + 3]
                        + (r == 0 ? camera.f_82479_ : r == 1 ? camera.f_82480_ : camera.f_82481_);
                }
                points.add(w);
            }
        }
        double[] out = new double[points.size() * 3];
        for (int k = 0; k < points.size(); k++) {
            System.arraycopy(points.get(k), 0, out, k * 3, 3);
        }
        return out;
    }

    /**
     * A part's corners: its own colour (the bake's) shaded by its model-space normal against {@link #LIGHT} (the fire and the black
     * ribbon unshaded, the fire hotter where its heat runs: toward white-gold), the world's light (the fire and the ribbon full bright),
     * every normal the world's up (the game's own lights shade no side of it again).
     */

    static void emit(VertexConsumer out, int index, DragonModel.Part part, float[] pos, float[] nrm, float[] m, Vector3f up, int light,
                     float seconds, float alive) {
        int[] q = part.quads;
        float[] uv = part.uv;
        float[] col = part.col;
        int kind = shape.kind[index];
        // 5.8.4: the fire and the owner's black flame arch burn (full bright); the arch shaded in its own colours as they made it
        boolean bright = kind == ItsuForm.FIRE || kind == ItsuForm.RIBBON;
        int lit = bright ? 0xF000F0 : light;
        for (int i = 0; i < q.length; i++) {
            int k = q[i];
            float r = col == null ? 1.0F : col[k * 3];
            float g = col == null ? 1.0F : col[k * 3 + 1];
            float b = col == null ? 1.0F : col[k * 3 + 2];
            if (kind == ItsuForm.FIRE) {
                // embers until it catches (the change), then its living fire
                float heat = 0.5F * alive * ItsuForm.heat(shape, index, k, seconds);
                float lit2 = 0.25F + 0.75F * alive;
                r = Math.min(1.0F, r * 1.1F * lit2 + heat);
                g = Math.min(1.0F, g * 1.1F * lit2 * lit2 + heat * 0.8F);
                b = Math.min(1.0F, b * 1.1F * lit2 * lit2 + heat * 0.35F);
            } else {
                float d = nrm[k * 3] * LIGHT[0] + nrm[k * 3 + 1] * LIGHT[1] + nrm[k * 3 + 2] * LIGHT[2];
                float shade = SHADE + (1.0F - SHADE) * Math.max(0.0F, d / 1.035F);
                r *= shade;
                g *= shade;
                b *= shade;
            }
            float x = pos[k * 3];
            float y = pos[k * 3 + 1];
            float z = pos[k * 3 + 2];
            out.m_5954_(m[0] * x + m[1] * y + m[2] * z + m[3], m[4] * x + m[5] * y + m[6] * z + m[7], m[8] * x + m[9] * y + m[10] * z + m[11],
                r, g, b, 1.0F, uv[k * 2], uv[k * 2 + 1], com.hexhaki.piece.client.FormHurt.overlay(), lit, up.x, up.y, up.z);
        }
    }

    /**
     * Model space to the camera's: the anchor (model point) lands on (x, y, z), turned to the game's {@code yaw} (the model faces -Z),
     * tilted nose up by {@code tilt}, banked by {@code bank}, scaled by {@code s}.
     */
    static void placement(double x, double y, double z, float yaw, float tilt, float bank, float s, float[] anchor, float[] out) {
        double ty = Math.toRadians(180.0 - yaw);
        double tx = Math.toRadians(tilt);
        double tz = Math.toRadians(bank);
        double cy = Math.cos(ty);
        double sy = Math.sin(ty);
        double cx = Math.cos(tx);
        double sx = Math.sin(tx);
        double cz = Math.cos(tz);
        double sz = Math.sin(tz);
        double[] ry = {cy, 0, sy, 0, 1, 0, -sy, 0, cy};
        double[] rx = {1, 0, 0, 0, cx, -sx, 0, sx, cx};
        double[] rz = {cz, -sz, 0, sz, cz, 0, 0, 0, 1};
        double[] r = mul3(ry, mul3(rx, rz));
        for (int i = 0; i < 3; i++) {
            out[i * 4] = (float) (r[i * 3] * s);
            out[i * 4 + 1] = (float) (r[i * 3 + 1] * s);
            out[i * 4 + 2] = (float) (r[i * 3 + 2] * s);
        }
        double[] at = {x, y, z};
        for (int i = 0; i < 3; i++) {
            out[i * 4 + 3] = (float) (at[i] - (r[i * 3] * anchor[0] + r[i * 3 + 1] * anchor[1] + r[i * 3 + 2] * anchor[2]) * s);
        }
    }

    static double[] mul3(double[] a, double[] b) {
        double[] o = new double[9];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                o[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j];
            }
        }
        return o;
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


    /** The house's fire quads (alpha blended, depth tested), camera-relative, through the game's own debugQuads type. */
    static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    static final Writer SINK = new Writer();

    /**
     * 3.9.7: the moves' fire, after the particles: the Yokai Beam's ball of white-hot fire gathering in the open jaws (bigger the longer
     * the charge), and the beam itself (the owner: "a beam of bright orange/black flames ... the
     * flames are super clean, beautiful effects like the dragon's breath but more intense"; 5.8.4: "its ONLY FIRE", and it goes through
     * blocks): a white-hot heart of orange fire along it wrapped in roaring flames, racing out from the jaws through whatever it meets,
     * a molten ring where it crosses into a wall, thinning away at its end.
     */
    @SubscribeEvent
    public static void effects(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ENTRIES.isEmpty() && FIREBALLS.isEmpty() && EMBERS.isEmpty()
            && OMENS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        float partial = event.getPartialTick();
        FIREBALLS.removeIf(f -> clock - (long) f[4] > (long) f[5]);
        EMBERS.removeIf(f -> clock - (long) f[6] > f[7] + 1.0);
        OMENS.removeIf(f -> clock - (long) f[7] > f[8] + 1.0);
        Vec3 camera = event.getCamera().m_90583_();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = event.getPoseStack().m_85850_().m_252922_();
        boolean any = false;
        try {
            SINK.buffer = buffers.m_6299_(type);
            float now = clock + partial;
            for (Map.Entry<Integer, Entry> e : ENTRIES.entrySet()) {
                Entry entry = e.getValue();
                if (!entry.shown) {
                    continue;
                }
                if (entry.flamesDrawn && shape != null) {
                    any = true;
                    flames(entry, camera, now, e.getKey());
                }
                double s = entry.drawnScale;
                double mx = entry.mouth[0] - camera.f_82479_;
                double my = entry.mouth[1] - camera.f_82480_;
                double mz = entry.mouth[2] - camera.f_82481_;
                if (entry.chargeFrom >= 0) {
                    any = true;
                    double c = Math.min(1.0, (now - entry.chargeFrom) / 80.0);
                    // 4.1.2 (the owner: "the beam is still off too"): in the open beak, its sun no wider than the gape
                    com.hexhaki.piece.itsumade.ItsuArt.ball(SINK, mx, my, mz, com.hexhaki.piece.itsumade.ItsuArt.ballRadius(s, c, entry.gape), now, e.getKey(),
                        entry.mouthWay[0], entry.mouthWay[1], entry.mouthWay[2], fromEye(e.getKey()));
                }
                if (entry.beamFrom >= 0 && now - entry.beamFrom < entry.beamLife + 6) {
                    any = true;
                    beam(level, entry, camera, mx, my, mz, now - entry.beamFrom, e.getKey());
                }
            }
            for (double[] f : EMBERS) {
                double age = now - f[6];
                if (age < 0.0 || age > f[7]) {
                    continue;
                }
                // after 4.8.2, Ill Omen Swarm: a wisp of orange fire trailing black flame (ItsuOmen.wisp)
                com.hexhaki.piece.itsumade.ItsuOmen.wisp(SINK, f[0] + f[3] * age - camera.f_82479_, f[1] + f[4] * age - camera.f_82480_,
                    f[2] + f[5] * age - camera.f_82481_, f[3], f[4], f[5], age, (int) f[8]);
            }
            for (double[] f : OMENS) {
                omen(level, f, now, partial, camera);
            }
            for (double[] f : FIREBALLS) {
                double k = (now - f[4]) / f[5];
                com.hexhaki.piece.itsumade.ItsuArt.fireball(SINK, f[0] - camera.f_82479_, f[1] - camera.f_82480_, f[2] - camera.f_82481_, f[3],
                    k, now, (int) f[6] * 31 + (int) f[4]);
            }
        } catch (RuntimeException failure) {
            HexPiece.LOGGER.error("HexPiece: an Itsumade's fire could not be drawn", failure);
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    /** After 4.8.2: one of the new moves' fires (OMENS), {@code now} the clock with the partial. */
    static void omen(ClientLevel level, double[] f, float now, float partial, Vec3 camera) {
        double age = now - f[7];
        if (age < 0.0 || age > f[8]) {
            return;
        }
        double k = age / Math.max(1.0, f[8]);
        int seed = (int) f[9];
        double x = f[1] - camera.f_82479_;
        double y = f[2] - camera.f_82480_;
        double z = f[3] - camera.f_82481_;
        switch ((int) f[0]) {
            case 1 -> com.hexhaki.piece.itsumade.ItsuOmen.chain(SINK, x, y, z, x + f[4], y + f[5], z + f[6], k, now, seed);
            case 2 -> com.hexhaki.piece.itsumade.ItsuOmen.groundFire(SINK, x, y, z, f[10], k, now, seed);
            case 3 -> com.hexhaki.piece.itsumade.ItsuOmen.eruption(SINK, x, y, z, f[10], k, now, seed);
            case 4 -> {
                // the skin gathering round its Itsumade's body (followed as it moves)
                Entry entry = ENTRIES.get((int) f[11]);
                net.minecraft.world.entity.Entity user = level.m_6815_((int) f[11]);
                if (user == null || entry == null) {
                    return;
                }
                double s = Math.max(0.3, entry.drawnScale / ItsuForm.SCALE);
                double ux = user.f_19790_ + (user.m_20185_() - user.f_19790_) * partial - camera.f_82479_;
                double uy = user.f_19791_ + (user.m_20186_() - user.f_19791_) * partial - camera.f_82480_ + 4.5 * s;
                double uz = user.f_19792_ + (user.m_20189_() - user.f_19792_) * partial - camera.f_82481_;
                com.hexhaki.piece.itsumade.ItsuOmen.gather(SINK, ux, uy, uz, 5.0 * s, k, now, seed);
            }
            case 5 -> com.hexhaki.piece.itsumade.ItsuOmen.nova(SINK, x, y, z, f[10], k, now, seed, !fromEye((int) f[11]));
            default -> com.hexhaki.piece.itsumade.ItsuOmen.burst(SINK, x, y, z, f[10], k, now, seed);
        }
    }

    /** The ball of fire gathering in the jaws: a white-hot sun, the orange halo round it (itsumade/ItsuArt). */
    static void ball(double x, double y, double z, double radius, float time, int seed) {
        com.hexhaki.piece.itsumade.ItsuArt.ball(SINK, x, y, z, radius, time, seed);
    }

    /** The beam out of the jaws along its way, through whatever is in it as far as its length, its front racing out. */
    static void beam(ClientLevel level, Entry entry, Vec3 camera, double mx, double my, double mz, float age, int seed) {
        // after 4.8.2: one's own in first person leaves from under the eye (firstPersonFx): its start kept clear of the view
        beamLine(level, camera, new Vec3(entry.mouth[0], entry.mouth[1], entry.mouth[2]), entry.beamWay, entry.beamLength, entry.beamWidth,
            entry.beamLife, age, seed, com.hexhaki.piece.dragon.UoFire.BEAM_SPEED, 4.0, fromEye(seed));
    }

    /** Whether {@code id} is one's own player seen in first person (its fire leaving from under the eye: firstPersonFx). */
    static boolean fromEye(int id) {
        Minecraft minecraft = Minecraft.m_91087_();
        return minecraft.f_91074_ != null && id == minecraft.f_91074_.m_19879_() && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON;
    }

    /**
     * 3.9.8: a beam of the Itsumade's fire from {@code from} (world) along {@code w} (unit), as far as {@code length} (5.8.4: straight
     * through whatever is in its way), its front racing out at {@code speed} blocks a tick, thin for its first {@code flare} blocks,
     * fading out over 6 ticks after {@code life}: a white-hot heart in yellow and orange fire (5.8.4, the owner: "its ONLY FIRE"). The
     * Yokai Beam's and the Yokai Blast's (client/itsumade/ItsuSaintFx); returns where it first goes into a wall or the ground (or its
     * front, if nowhere).
     */
    static double beamLine(ClientLevel level, Vec3 camera, Vec3 from, double[] w, double length, double widthAt, int life, float age, int seed,
                           double speed, double flare) {
        return beamLine(level, camera, from, w, length, widthAt, life, age, seed, speed, flare, false);
    }

    static double beamLine(ClientLevel level, Vec3 camera, Vec3 from, double[] w, double length, double widthAt, int life, float age, int seed,
                           double speed, double flare, boolean fromEye) {
        // 5.8.4 (the owner: "instead of explosing in the end it goes through blocks (like big mom's sword right click)"): never cut at
        // a block (server/Pierce bores the tunnel), drawn to its front, a molten ring wherever it goes into a wall or the ground
        double reach = Math.min(length, age * speed + 1.0);
        double fade = age > life ? Math.max(0.0, 1.0 - (age - life) / 6.0) : 1.0;
        double width = widthAt * fade * (0.9 + 0.1 * Math.sin(age * 1.7));
        net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();
        double[] crossings = com.hexhaki.piece.itsumade.ItsuArt.crossings(from.f_82479_, from.f_82480_, from.f_82481_, w, reach, widthAt,
            (x, y, z) -> solid(level, pos, x, y, z));
        com.hexhaki.piece.itsumade.ItsuArt.beam(SINK, from.f_82479_ - camera.f_82479_, from.f_82480_ - camera.f_82480_,
            from.f_82481_ - camera.f_82481_, w, reach, width, fade, age, seed, flare, fromEye, crossings);
        return crossings.length > 0 ? crossings[0] : reach;
    }

    /** Whether the block at ({@code x, y, z}) is loaded and stops a body (grass and flowers do not; water does not). */
    private static boolean solid(ClientLevel level, net.minecraft.core.BlockPos.MutableBlockPos pos, double x, double y, double z) {
        pos.m_122169_(x, y, z);
        if (!level.m_46805_(pos)) {
            return false;
        }
        net.minecraft.world.level.block.state.BlockState state = level.m_8055_(pos);
        return !state.m_60795_() && !state.m_60812_(level, pos).m_83281_();
    }

    /**
     * client/dragon/DragonCamera asks: one's own camera, in third person (back) while the Itsumade is out, pulled back and up so it is
     * seen whole (it is ten blocks tall), easing out as it grows and in as it goes; null otherwise.
     */
    public static Vec3 camera(Entity entity, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        CameraType type = minecraft.f_91066_.m_92176_();
        firstEye = null;
        if (ENTRIES.isEmpty() || entity != minecraft.f_91074_) {
            return null;
        }
        Entry entry = ENTRIES.get(entity.m_19879_());
        if (entry == null) {
            return null;
        }
        float out = presence(entry, partial);
        if (out <= 0.0F) {
            return null;
        }
        if (type == CameraType.FIRST_PERSON) {
            return firstEye = firstPerson(entity, entry, out, partial);
        }
        // 3.9.5 (the owner: "when you switch to one of the modes in third person, you're gonna see just his feet"): both views (behind
        // and in front, the look turned round), pulled back and raised to its body (its chest stands chestHeight over its feet)
        Vec3 eye = entity.m_20299_(partial);
        Vec3 look = entity.m_20252_(partial);
        if (type == CameraType.THIRD_PERSON_FRONT) {
            look = look.m_82490_(-1.0);
        }
        double back = 4.0 + 17.0 * out;
        double up = (chestHeight * ItsuForm.SCALE - 1.0) * out + 1.5 * out;
        Vec3 raised = com.hexhaki.piece.client.dragon.DragonCamera.clip(entity, eye, eye.m_82520_(0.0, up, 0.0));
        return com.hexhaki.piece.client.dragon.DragonCamera.clip(entity, raised, raised.m_82520_(-look.f_82479_ * back, -look.f_82480_ * back,
            -look.f_82481_ * back));
    }

    /**
     * After 4.8.2 (the owner: "when you're on the floor, you can clearly tell that the camera angle does not reflect the size of the
     * creature ... Take the example of the dragon. The dragon does it right"): one's own first-person eye is the Itsumade's (between its
     * eyes, ItsuForm.eyeOffset: 8 blocks up and 7.7 ahead of the feet standing, 9.5 up and 4.7 ahead hovering, eased between the two as
     * it lands and takes off), carried ahead of the body as the body faces (the look itself free, as a head at the end of its neck),
     * coming up out of the player's own eye as it grows, and kept off any block between that eye and it. Only the view moves: what the
     * player reaches and breaks is still the game's own (the block outline hidden here: {@link #noOutline}).
     */
    static Vec3 firstPerson(Entity entity, Entry entry, float out, float partial) {
        float perch = entry.was.perch + (entry.motion.perch - entry.was.perch) * partial;
        boolean changing = entry.phase == ItsuForm.FORMING || entry.phase == ItsuForm.UNFORMING;
        if (changing) {
            perch = 1.0F;
        }
        double ox = EYE_AIR[0] + (EYE_GROUND[0] - EYE_AIR[0]) * perch;
        double oy = EYE_AIR[1] + (EYE_GROUND[1] - EYE_AIR[1]) * perch;
        double oz = EYE_AIR[2] + (EYE_GROUND[2] - EYE_AIR[2]) * perch;
        float yaw = entry.yawO + wrap(entry.yaw - entry.yawO) * partial;
        if (changing && entity instanceof Player player) {
            yaw = player.f_20884_ + wrap(player.f_20883_ - player.f_20884_) * partial; // as the human's body faces (as draw turns it)
        }
        // turned by the body's facing as server/ItsuMoves.mouth turns the beak's offset
        double a = Math.toRadians(180.0 - yaw);
        double c = Math.cos(a);
        double sn = Math.sin(a);
        Vec3 feet = entity.m_20318_(partial);
        Vec3 eye = entity.m_20299_(partial);
        double tx = feet.f_82479_ + c * ox + sn * oz;
        double ty = feet.f_82480_ + oy;
        double tz = feet.f_82481_ - sn * ox + c * oz;
        tx = eye.f_82479_ + (tx - eye.f_82479_) * out;
        ty = eye.f_82480_ + (ty - eye.f_82480_) * out;
        tz = eye.f_82481_ + (tz - eye.f_82481_) * out;
        Vec3 raised = com.hexhaki.piece.client.dragon.DragonCamera.clip(entity, eye, new Vec3(eye.f_82479_, ty, eye.f_82481_));
        return com.hexhaki.piece.client.dragon.DragonCamera.clip(entity, raised, new Vec3(tx, raised.f_82480_, tz));
    }

    /** After 4.8.2: no block outline in one's own Itsumade's first person (the game still picks blocks from the player's own eye). */
    @SubscribeEvent
    public static void noOutline(net.minecraftforge.client.event.RenderHighlightEvent.Block event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON && selfOut()) {
            event.setCanceled(true);
        }
    }

    /** 5.8.5: whether the player with this entity id is the Itsumade (client/itsumade/ItsuSashFx: the creature wears no ribbon). */
    static boolean transformed(int id) {
        return ENTRIES.containsKey(id);
    }

    /** Whether one's own player is the Itsumade (from the change to the way back). */
    public static boolean selfOut() {
        Minecraft minecraft = Minecraft.m_91087_();
        return minecraft.f_91074_ != null && ENTRIES.containsKey(minecraft.f_91074_.m_19879_());
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ENTRIES.clear();
        FIREBALLS.clear();
        EMBERS.clear();
        OMENS.clear();
        fromFirstPerson = false;
    }
}
