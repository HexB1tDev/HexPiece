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
package com.hexhaki.piece.client.soru;

import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.SoruMoves;
import com.hexhaki.piece.soru.IkokuMesh;
import com.hexhaki.piece.soru.IkokuRules;
import com.hexhaki.piece.sword.NapoleonItem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.3.5, Ikoku Sovereignty as every client sees it (server/IkokuServer's messages, S2CUoFx {@link SoruMoves#IKOKU}, handed here by
 * SoruFx). The item never moves (nothing can be duplicated by it): through the move Napoleon is drawn in the hand as soru/IkokuRules
 * says (client/sword/SwordLayer, client/sword/NapoleonDraw.ikoku), and what the hand really holds and the hat really worn are hidden
 * from the player's drawing meanwhile (taken out of the drawn player's inventory as the player is drawn, and put back the moment after:
 * {@link #hide}, {@link #show}). The shockwave (soru/IkokuMesh) flies at the server's pace, kicking up dust from the ground under it;
 * where it cuts someone, a spray of sparks; where a wall breaks it, it spreads and fades in a puff. Drawn once a frame after the
 * particles through the game's debugQuads type (sorted far to near by the game), eye-centred, as every fruit's 3D art is.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class IkokuFx {
    /** Napoleon in someone's hand through the move: since when (the world's clock), from where, his dye, the move's length, and whether
     * the move is 5.3.6's Maser Cannon (soru/MaserRules' timeline) rather than Ikoku Sovereignty. */
    record Ghost(long start, int from, int dye, int ticks, boolean maser) {
    }

    /** One shockwave: whose, its id, where it left and its way, its width, life, since when (this class's clock); broken (blocks along, -1
     * not), since when. */
    static final class Wave {
        final int user;
        final int id;
        final Vec3 from;
        final Vec3 dir;
        final double width;
        final int life;
        final long born;
        final int seed;
        double stopped = -1.0;
        long endAt = -1;
        boolean broke;

        Wave(int user, int id, Vec3 from, Vec3 dir, double width, int life, long born, int seed) {
            this.user = user;
            this.id = id;
            this.from = from;
            this.dir = dir;
            this.width = width;
            this.life = life;
            this.born = born;
            this.seed = seed;
        }

        double along(double age) {
            return IkokuRules.travelled(age, this.stopped);
        }
    }

    static final Map<Integer, Ghost> GHOSTS = new HashMap<>();
    static final List<Wave> WAVES = new ArrayList<>();
    static final int MOST = 16;
    static final double FAR = 160.0;
    static final SoruFx.Writer SINK = new SoruFx.Writer();
    private static final java.util.Random RANDOM = new java.util.Random();
    private static long clock;

    private IkokuFx() {
    }

    public static void accept(S2CUoFx m) {
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        int phase = Math.round(m.bx());
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        switch (phase) {
            case SoruMoves.IKOKU_START -> start(m.user(), level.m_46467_(), Math.round(m.size()), Math.round(m.ax()), Math.max(1, m.ticks()),
                false);
            case SoruMoves.IKOKU_WAVE -> {
                if (WAVES.size() < MOST) {
                    Vec3 dir = new Vec3(m.ax(), 0.0, m.az());
                    dir = dir.m_82553_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : dir.m_82541_();
                    WAVES.add(new Wave(m.user(), m.id(), at, dir, Math.max(1.0, m.size()), Math.max(1, m.ticks()), clock,
                        (int) (clock * 37L + m.id() * 11L + m.user())));
                }
            }
            case SoruMoves.IKOKU_HIT -> {
                // a spray of sparks where it cut them
                int n = PieceFx.density() < 0.5 ? 4 : 9;
                for (int k = 0; k < n; k++) {
                    double h = Math.max(0.6, m.size());
                    level.m_7106_(ParticleTypes.f_123797_, m.x() + (RANDOM.nextDouble() - 0.5) * 0.6,
                        m.y() + (RANDOM.nextDouble() - 0.5) * h * 0.6, m.z() + (RANDOM.nextDouble() - 0.5) * 0.6,
                        m.ax() * 0.6 + (RANDOM.nextDouble() - 0.5) * 0.5, 0.15 + RANDOM.nextDouble() * 0.3,
                        m.az() * 0.6 + (RANDOM.nextDouble() - 0.5) * 0.5);
                }
            }
            case SoruMoves.IKOKU_STOP -> {
                Wave w = find(m.user(), m.id());
                if (w != null && w.endAt < 0) {
                    w.stopped = Math.max(0.0, at.m_82546_(w.from).m_82526_(w.dir));
                    w.endAt = clock;
                    w.broke = true;
                    int n = PieceFx.density() < 0.5 ? 6 : 14;
                    for (int k = 0; k < n; k++) {
                        double s = (k / (double) Math.max(1, n - 1) - 0.5) * w.width * 0.8;
                        level.m_7106_(ParticleTypes.f_123759_, at.f_82479_ - w.dir.f_82481_ * s, at.f_82480_ + (RANDOM.nextDouble() - 0.5),
                            at.f_82481_ + w.dir.f_82479_ * s, -w.dir.f_82479_ * 0.08, 0.04, -w.dir.f_82481_ * 0.08);
                    }
                }
            }
            default -> GHOSTS.remove(m.user()); // IKOKU_END: broken off, Napoleon back where he is at once
        }
    }

    /** Napoleon drawn in {@code user}'s hand from {@code start} (the world's clock) for {@code ticks} (5.3.6: Maser Cannon's too). */
    static void start(int user, long start, int from, int dye, int ticks, boolean maser) {
        GHOSTS.put(user, new Ghost(start, from, dye, ticks, maser));
    }

    /** Broken off: Napoleon back where he is at once. */
    static void stop(int user) {
        GHOSTS.remove(user);
    }

    static Wave find(int user, int id) {
        for (Wave w : WAVES) {
            if (w.user == user && w.id == id) {
                return w;
            }
        }
        return null;
    }

    /** How many ticks into Ikoku Sovereignty entity {@code entity} is this frame (Napoleon drawn in their hand), or -1 (not in it). */
    public static double ghost(int entity, float partial) {
        if (GHOSTS.isEmpty()) {
            return -1.0;
        }
        Ghost g = GHOSTS.get(entity);
        Minecraft minecraft = Minecraft.m_91087_();
        if (g == null || minecraft.f_91073_ == null) {
            return -1.0;
        }
        double age = minecraft.f_91073_.m_46467_() - g.start() + partial;
        return age < 0.0 || age >= g.ticks() ? -1.0 : age;
    }

    /** Where entity {@code entity}'s Napoleon came from (soru/IkokuRules FROM_*), while {@link #ghost} is not -1. */
    public static int from(int entity) {
        Ghost g = GHOSTS.get(entity);
        return g == null ? IkokuRules.FROM_BLADE : g.from();
    }

    /** Whether entity {@code entity}'s Napoleon is drawn on 5.3.6's Maser Cannon's timeline (soru/MaserRules), while {@link #ghost} is not
     * -1. */
    public static boolean maser(int entity) {
        Ghost g = GHOSTS.get(entity);
        return g != null && g.maser();
    }

    /** Entity {@code entity}'s Napoleon's dye, while {@link #ghost} is not -1. */
    public static int dye(int entity) {
        Ghost g = GHOSTS.get(entity);
        return g == null ? -1 : g.dye();
    }

    // ------------------------------------------------------------------------------------------------------ what is hidden meanwhile

    /** What was taken out of the drawn player's inventory for this frame: the player, the slot, the stack. */
    record Hidden(Player player, int slot, ItemStack stack) {
    }

    private static final List<Hidden> HIDDEN = new ArrayList<>();

    /**
     * Napoleon is drawn in the hand: whatever the hand really holds is not drawn (taken out of the inventory the player is drawn from
     * for this one drawing), nor the hat on the head while he is off it. Last of everyone's (another mod's own can cancel the drawing
     * before, never after); put back at once in {@link #show}, and before anything else if a drawing never ended.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hide(RenderPlayerEvent.Pre event) {
        if (GHOSTS.isEmpty()) {
            return;
        }
        restore();
        Player player = event.getEntity();
        double age = ghost(player.m_19879_(), event.getPartialTick());
        if (age < 0.0) {
            return;
        }
        Inventory inventory = player.m_150109_();
        ItemStack held = player.m_21205_();
        if (!held.m_41619_()) {
            for (int slot = 0; slot < 9; slot++) {
                if (inventory.m_8020_(slot) == held) {
                    take(player, inventory, slot, held);
                    break;
                }
            }
        }
        if (from(player.m_19879_()) == IkokuRules.FROM_HEAD) {
            ItemStack head = inventory.m_8020_(39);
            if (NapoleonItem.is(head)) {
                take(player, inventory, 39, head);
            }
        }
    }

    static void take(Player player, Inventory inventory, int slot, ItemStack stack) {
        HIDDEN.add(new Hidden(player, slot, stack));
        inventory.m_6836_(slot, ItemStack.f_41583_);
    }

    @SubscribeEvent
    public static void show(RenderPlayerEvent.Post event) {
        restore();
    }

    /** Everything hidden put back where it was (only into a slot still left empty: nothing is ever overwritten). */
    static void restore() {
        if (HIDDEN.isEmpty()) {
            return;
        }
        for (Hidden h : HIDDEN) {
            Inventory inventory = h.player().m_150109_();
            if (inventory.m_8020_(h.slot()).m_41619_()) {
                inventory.m_6836_(h.slot(), h.stack());
            }
        }
        HIDDEN.clear();
    }

    // ------------------------------------------------------------------------------------------------------ the shockwave

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        restore(); // never left hidden past a frame
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            GHOSTS.clear();
            WAVES.clear();
            return;
        }
        if (!GHOSTS.isEmpty()) {
            long now = level.m_46467_();
            GHOSTS.values().removeIf(g -> now - g.start() > g.ticks() + 2 || now < g.start() - 40);
        }
        if (minecraft.m_91104_() || WAVES.isEmpty()) {
            return;
        }
        clock++;
        Vec3 cam = minecraft.f_91063_.m_109153_().m_90583_();
        Iterator<Wave> it = WAVES.iterator();
        while (it.hasNext()) {
            Wave w = it.next();
            long age = clock - w.born;
            if (w.endAt >= 0 ? clock - w.endAt > IkokuMesh.BREAK + 1 : age > w.life + 3) {
                it.remove();
                continue;
            }
            if (w.endAt < 0 && age >= 1) {
                dust(level, w, age, cam);
            }
        }
    }

    /** Dust kicked up off the ground under it as it passes (only where the ground is near). */
    static void dust(ClientLevel level, Wave w, long age, Vec3 cam) {
        Vec3 middle = w.from.m_82549_(w.dir.m_82490_(w.along(age)));
        if (middle.m_82554_(cam) > FAR * 0.6) {
            return;
        }
        int n = PieceFx.density() < 0.5 ? 2 : 4;
        for (int k = 0; k < n; k++) {
            double s = (FireMesh.rand(w.seed, (int) age * 7 + k) - 0.5) * w.width * 0.9;
            double x = middle.f_82479_ - w.dir.f_82481_ * s - w.dir.f_82479_ * IkokuRules.bow(2.0 * s / w.width);
            double z = middle.f_82481_ + w.dir.f_82479_ * s - w.dir.f_82481_ * IkokuRules.bow(2.0 * s / w.width);
            double y = middle.f_82480_ - IkokuRules.HEIGHT;
            net.minecraft.core.BlockPos below = net.minecraft.core.BlockPos.m_274561_(x, y - 0.5, z);
            if (level.m_8055_(below).m_60795_()) {
                continue; // no ground under it there
            }
            level.m_7106_(ParticleTypes.f_123796_, x, y + 0.1, z, w.dir.f_82479_ * 0.12 - w.dir.f_82481_ * Math.signum(s) * 0.1, 0.06,
                w.dir.f_82481_ * 0.12 + w.dir.f_82479_ * Math.signum(s) * 0.1);
        }
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || WAVES.isEmpty()) {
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
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            SINK.buffer = buffers.m_6299_(type);
            for (Wave w : WAVES) {
                draw(w, cam, partial);
            }
            buffers.m_109912_(type);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "IkokuFx.stage");
            buffers.m_109912_(type);
            WAVES.clear(); // never stops the game
        }
    }

    static void draw(Wave w, Vec3 cam, float partial) {
        double age = clock - w.born + partial;
        double end = w.endAt < 0 ? Math.min(1.0, (w.life + 1 - age) / 3.0) : 1.0 - (clock - w.endAt + partial) / IkokuMesh.BREAK;
        double spread = w.endAt < 0 ? 0.0 : Math.min(1.0, (clock - w.endAt + partial) / IkokuMesh.BREAK);
        double fade = Math.max(0.0, Math.min(Math.min(1.0, age / 1.5 + 0.3), end));
        Vec3 middle = w.from.m_82549_(w.dir.m_82490_(w.along(age)));
        if (fade > 0.01 && middle.m_82554_(cam) < FAR) {
            IkokuMesh.wave(SINK, middle.f_82479_ - cam.f_82479_, middle.f_82480_ - cam.f_82480_, middle.f_82481_ - cam.f_82481_,
                w.dir.f_82479_, w.dir.f_82481_, w.width, age, fade, spread, w.seed);
        }
    }
}
