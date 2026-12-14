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
package com.hexhaki.piece.client.sandworm;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.HexPiece;
import com.hexhaki.piece.sandworm.WormForm;
import com.hexhaki.piece.client.FormBubbleFx;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.WormMoves;
import com.hexhaki.piece.server.WormServer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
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
 * The SandWorm on every client: its model (assets/hexhaki/sandworm/sandworm.sry, baked by tools/sandworm_bake.py) drawn over each player
 * who is the SandWorm, posed by sandworm/WormForm: its slither (idle, slow, fast) crossfaded and played as fast as it moves over the
 * ground, the clip of the move it makes over that, its skull turned toward where its rider looks; not drawn while it runs under the
 * ground (the Sand Dive: the bulge of sand over it is, client/sandworm/WormMoveFx). The human is hidden once the bubble closes over it
 * (FormBubble; client/FormBubbleFx draws the bubble), and the camera pulled back and up to see the long body whole.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class WormFx {
    static final ResourceLocation TEXTURE = ResourceLocation.m_214293_("hexhaki", "textures/piece/sandworm/sandworm.png");
    /** The bake's kind for the ribbon's mesh (drawn full bright, as the Itsumade's arch). */
    static final int RIBBON = 3;
    static final float[] LIGHT = {0.35F, 0.8F, -0.45F};
    static final float SHADE = 0.55F;
    /** The middle of its maw at rest (model units): carried by its skull's bone as it is posed. */
    static final float[] SNOUT = {0.0F, 4.0F, -5.5F};

    static final class Entry {
        int phase;
        long start;
        double x;
        double y;
        double z;
        boolean placed;
        float speed;
        final float[] gaits = {1.0F, 0.0F, 0.0F};
        final float[] gaitsO = {1.0F, 0.0F, 0.0F};
        float cycle;
        float cycleO;
        float yaw;
        float yawO;
        boolean turned;
        int action = -1;
        long actionFrom;
        DragonPose pose;
        float[][] pos;
        float[][] nrm;
        boolean shown;
        /** Its jaws' tip this frame (world), when it was drawn. */
        final double[] mouth = new double[3];
    }

    static final Map<Integer, Entry> ENTRIES = new HashMap<>();
    static long clock;
    private static DragonModel model;
    private static boolean failed;
    private static boolean kitAdded;
    private static boolean fromFirstPerson;

    private WormFx() {
    }

    static DragonModel model() {
        if (model == null && !failed) {
            try (InputStream in = WormFx.class.getResourceAsStream("/assets/hexhaki/sandworm/sandworm.sry")) {
                if (in == null) {
                    throw new java.io.IOException("assets/hexhaki/sandworm/sandworm.sry is missing");
                }
                model = DragonModel.read(in);
            } catch (java.io.IOException | RuntimeException e) {
                failed = true;
                HexPiece.LOGGER.error("HexPiece: the SandWorm's model could not be read", e);
            }
        }
        return model;
    }

    /** client/dragon/UoFx hands on the SandWorm's messages (server/WormServer and WormMoves: 640 to 679). */
    public static void accept(S2CUoFx m) {
        if (m.kind() == WormServer.PHASE) {
            phase(m);
            return;
        }
        if (m.kind() == WormServer.CLIP) {
            Entry entry = ENTRIES.get(m.user());
            if (entry != null) {
                entry.action = Math.round(m.bx());
                entry.actionFrom = clock - m.ticks();
            }
            return;
        }
        WormMoveFx.accept(m, clock);
    }

    static void phase(S2CUoFx m) {
        Minecraft minecraft = Minecraft.m_91087_();
        boolean self = minecraft.f_91074_ != null && minecraft.f_91074_.m_19879_() == m.user();
        int phase = Math.round(m.bx());
        Entry entry = ENTRIES.get(m.user());
        if (phase == WormForm.HUMAN) {
            ENTRIES.remove(m.user());
            FormBubbleFx.stop(m.user());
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
        if (phase == WormForm.FORMING || phase == WormForm.UNFORMING) {
            FormBubbleFx.start(m.user(), phase == WormForm.FORMING, WormForm.BUBBLE, m.ticks());
        }
        if (phase == WormForm.FORMING && m.ticks() == 0 && self) {
            out(minecraft);
        }
    }

    /** One's own SandWorm came out: third person (if it was first). */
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

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        if (!kitAdded) {
            kitAdded = true;
            ClientKits.KITS.put(Fruit.WORM, new WormClient());
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        WormMoveFx.tick(level, clock);
        if (ENTRIES.isEmpty()) {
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
        }
    }

    /** Where it goes this tick: how fast over the ground, its gaits and their shared cycle, and its body turned the way it goes. */
    static void follow(Entry entry, Player player) {
        double px = player.m_20185_();
        double py = player.m_20186_();
        double pz = player.m_20189_();
        double vx = entry.placed ? px - entry.x : 0.0;
        double vz = entry.placed ? pz - entry.z : 0.0;
        entry.x = px;
        entry.y = py;
        entry.z = pz;
        entry.placed = true;
        float flat = (float) Math.sqrt(vx * vx + vz * vz);
        entry.speed += (flat - entry.speed) * 0.35F;
        System.arraycopy(entry.gaits, 0, entry.gaitsO, 0, 3);
        float[] target = new float[3];
        float rate = WormForm.gait(entry.speed, target);
        for (int g = 0; g < 3; g++) {
            entry.gaits[g] += (target[g] - entry.gaits[g]) * 0.3F;
        }
        int dominant = 0;
        for (int g = 1; g < 3; g++) {
            if (entry.gaits[g] > entry.gaits[dominant]) {
                dominant = g;
            }
        }
        entry.cycleO = entry.cycle;
        if (dominant > 0) {
            int clip = dominant == 1 ? WormForm.SLITHER : WormForm.SLITHER_FAST;
            entry.cycle += rate / WormForm.TICKS[clip];
            if (entry.cycle >= 1.0F) {
                entry.cycle -= 1.0F;
                entry.cycleO -= 1.0F;
            }
        }
        // its body turns the way it goes when it moves, else slowly toward the look (the heaviest of the forms: slower to turn)
        float want = player.m_146908_();
        if (flat > 0.02F) {
            want = (float) Math.toDegrees(Math.atan2(-vx, vz));
        }
        entry.yawO = entry.yaw;
        if (!entry.turned) {
            entry.yaw = want;
            entry.yawO = want;
            entry.turned = true;
        }
        float turn = wrap(want - entry.yaw);
        entry.yaw += turn * (flat > 0.02F ? 0.2F : 0.08F);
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

    /**
     * Where {@code player}'s breath leaves (x, y, z, then its way: the look) into {@code out}: its jaws' tip as it was drawn this frame,
     * or (one's own in first person, where it is not drawn) just under the middle of the view. False when it is not the SandWorm.
     */
    public static boolean mouth(Player player, float partial, double[] out) {
        Entry entry = ENTRIES.isEmpty() ? null : ENTRIES.get(player.m_19879_());
        if (entry == null) {
            return false;
        }
        Vec3 look = player.m_20252_(partial);
        if (entry.shown) {
            out[0] = entry.mouth[0];
            out[1] = entry.mouth[1];
            out[2] = entry.mouth[2];
        } else {
            Vec3 eye = camera(player, partial); // its own eye, where the camera is
            if (eye == null) {
                eye = player.m_20299_(partial);
            }
            out[0] = eye.f_82479_ + look.f_82479_ * 1.6;
            out[1] = eye.f_82480_ + look.f_82480_ * 1.6 - 0.7;
            out[2] = eye.f_82481_ + look.f_82481_ * 1.6;
        }
        out[3] = look.f_82479_;
        out[4] = look.f_82480_;
        out[5] = look.f_82481_;
        return true;
    }

    /** Whether {@code id} is the SandWorm now (the human hidden). */
    public static boolean inForm(int id) {
        Entry entry = ENTRIES.isEmpty() ? null : ENTRIES.get(id);
        return entry != null && WormForm.humanHidden(entry.phase, ticks(entry, 0.0F));
    }

    /** Whether the player with this entity id is the SandWorm or changing. */
    public static boolean transformed(int id) {
        return ENTRIES.containsKey(id);
    }

    /** Whether one's own player is the SandWorm (from the change to the way back). */
    public static boolean selfOut() {
        Minecraft minecraft = Minecraft.m_91087_();
        return minecraft.f_91074_ != null && ENTRIES.containsKey(minecraft.f_91074_.m_19879_());
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hideHuman(RenderPlayerEvent.Pre event) {
        if (ENTRIES.isEmpty()) {
            return;
        }
        Entry entry = ENTRIES.get(event.getEntity().m_19879_());
        if (entry != null && WormForm.humanHidden(entry.phase, ticks(entry, event.getPartialTick()))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void hideHands(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        Entry entry = minecraft.f_91074_ == null || ENTRIES.isEmpty() ? null : ENTRIES.get(minecraft.f_91074_.m_19879_());
        if (entry != null && WormForm.humanHidden(entry.phase, ticks(entry, event.getPartialTick()))) {
            event.setCanceled(true);
        }
    }

    private static final WormForm.Motion NOW = new WormForm.Motion();
    private static final float[] PLACE = new float[12];

    /** The SandWorms, after the entities. */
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
                entry.shown = false;
                if (!(level.m_6815_(e.getKey()) instanceof Player player)) {
                    continue;
                }
                if (player == minecraft.f_91074_ && firstPerson) {
                    continue; // the eye is inside it
                }
                com.hexhaki.piece.client.FormHurt.of(player);
                draw(m, entry, player, level, stack, out, camera, partial, e.getKey());
            }
            buffers.m_109912_(body);
        } catch (RuntimeException failure) {
            HexPiece.LOGGER.error("HexPiece: a SandWorm could not be drawn", failure);
            ENTRIES.clear();
        }
    }

    static void draw(DragonModel m, Entry entry, Player player, ClientLevel level, PoseStack stack, VertexConsumer out, Vec3 camera,
                     float partial, int id) {
        float t = ticks(entry, partial);
        if (!WormForm.shown(entry.phase, t)) {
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
        boolean changing = entry.phase == WormForm.FORMING || entry.phase == WormForm.UNFORMING;
        if (entry.action == WormForm.HORROR_TRAVEL && !changing) {
            return; // under the ground: only the bulge of sand over it shows (WormMoveFx)
        }
        WormForm.Motion mo = NOW;
        for (int g = 0; g < 3; g++) {
            mo.gaits[g] = changing ? (g == 0 ? 1.0F : 0.0F) : entry.gaitsO[g] + (entry.gaits[g] - entry.gaitsO[g]) * partial;
        }
        float cycle = entry.cycleO + (entry.cycle - entry.cycleO) * partial;
        mo.cycle = cycle - (float) Math.floor(cycle);
        float now = clock + partial;
        mo.action = entry.action;
        mo.actionTicks = now - entry.actionFrom;
        mo.actionWeight = WormForm.actionWeight(entry.action, mo.actionTicks);
        float bodyYaw = entry.yawO + wrap(entry.yaw - entry.yawO) * partial;
        mo.look = player.f_19860_ + (player.m_146909_() - player.f_19860_) * partial;
        mo.turn = changing ? 0.0F : wrap(player.m_146908_() - bodyYaw);
        float seconds = now / 20.0F + (id % 17) * 0.31F;
        WormForm.pose(m, entry.pose, mo, seconds);
        double x = player.f_19790_ + (player.m_20185_() - player.f_19790_) * partial;
        double y = player.f_19791_ + (player.m_20186_() - player.f_19791_) * partial;
        double z = player.f_19792_ + (player.m_20189_() - player.f_19792_) * partial;
        float yaw = changing ? player.f_20884_ + wrap(player.f_20883_ - player.f_20884_) * partial : bodyYaw;
        float flinch = com.hexhaki.piece.client.FormHurt.flinch(partial);
        float tilt = com.hexhaki.piece.FormPain.REAR * flinch * com.hexhaki.piece.FormPain.rear(1.0F);
        float bank = com.hexhaki.piece.FormPain.SHAKE * flinch * com.hexhaki.piece.client.FormHurt.shake(partial);
        com.hexhaki.piece.client.itsumade.ItsuFx.placement(x - camera.f_82479_, y - camera.f_82480_, z - camera.f_82481_, yaw, tilt, bank,
            WormForm.SCALE, WormForm.ANCHOR, PLACE);
        Matrix4f view = stack.m_85850_().m_252922_();
        Vector3f o = view.transformPosition(new Vector3f(0.0F, 0.0F, 0.0F));
        Vector3f vx = view.transformDirection(new Vector3f(1.0F, 0.0F, 0.0F));
        Vector3f vy = view.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F));
        Vector3f vz = view.transformDirection(new Vector3f(0.0F, 0.0F, 1.0F));
        float[] v = {vx.x, vy.x, vz.x, o.x, vx.y, vy.y, vz.y, o.y, vx.z, vy.z, vz.z, o.z};
        float[] mat = com.hexhaki.piece.client.itsumade.ItsuFx.mul(v, PLACE);
        Matrix3f turn = stack.m_85850_().m_252943_();
        Vector3f up = turn.transform(new Vector3f(0.0F, 1.0F, 0.0F));
        int light = LevelRenderer.m_109541_(level, BlockPos.m_274561_(x, y + 1.0, z));
        for (int i = 0; i < m.parts.length; i++) {
            DragonModel.Part part = m.parts[i];
            entry.pose.skin(part, entry.pos[i], entry.nrm[i]);
            emit(out, part, entry.pos[i], entry.nrm[i], mat, up, part.kind == RIBBON ? 0xF000F0 : light);
        }
        // its jaws' tip: the snout's rest point through the skull's skinning matrix, then placed in the world
        int skull = m.bone("Skull");
        if (skull >= 0) {
            float[] k = entry.pose.skin;
            int b = skull * 12;
            float sx = k[b] * SNOUT[0] + k[b + 1] * SNOUT[1] + k[b + 2] * SNOUT[2] + k[b + 3];
            float sy = k[b + 4] * SNOUT[0] + k[b + 5] * SNOUT[1] + k[b + 6] * SNOUT[2] + k[b + 7];
            float sz = k[b + 8] * SNOUT[0] + k[b + 9] * SNOUT[1] + k[b + 10] * SNOUT[2] + k[b + 11];
            entry.mouth[0] = camera.f_82479_ + PLACE[0] * sx + PLACE[1] * sy + PLACE[2] * sz + PLACE[3];
            entry.mouth[1] = camera.f_82480_ + PLACE[4] * sx + PLACE[5] * sy + PLACE[6] * sz + PLACE[7];
            entry.mouth[2] = camera.f_82481_ + PLACE[8] * sx + PLACE[9] * sy + PLACE[10] * sz + PLACE[11];
        }
        entry.shown = true;
    }

    static void emit(VertexConsumer out, DragonModel.Part part, float[] pos, float[] nrm, float[] m, Vector3f up, int light) {
        int[] q = part.quads;
        float[] uv = part.uv;
        float[] col = part.col;
        boolean bright = part.kind == RIBBON;
        for (int i = 0; i < q.length; i++) {
            int k = q[i];
            float r = col == null ? 1.0F : col[k * 3];
            float g = col == null ? 1.0F : col[k * 3 + 1];
            float b = col == null ? 1.0F : col[k * 3 + 2];
            if (!bright) {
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
                r, g, b, 1.0F, uv[k * 2], uv[k * 2 + 1], com.hexhaki.piece.client.FormHurt.overlay(), light, up.x, up.y, up.z);
        }
    }

    /**
     * One's own camera as the SandWorm (client/dragon/DragonCamera.position), on the aim's line: its eye ({@link WormForm#aimEye}: over
     * its crown, ahead along the look) is where first person looks from, and third person sits {@link WormForm#CAMERA_BACK} blocks back
     * along the look from it (in front of it, looking back, for the front view), so the crosshair lies on the very line every aimed move
     * follows (server/WormMoves.aimed) and never on its own skull. It eases out of the player's eye over the change and is kept off any
     * block between them. Null otherwise.
     */
    public static Vec3 camera(Entity entity, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (ENTRIES.isEmpty() || entity != minecraft.f_91074_) {
            return null;
        }
        Entry entry = ENTRIES.get(entity.m_19879_());
        if (entry == null) {
            return null;
        }
        float t = ticks(entry, partial);
        float out = presence(entry.phase, t);
        if (out <= 0.0F) {
            return null;
        }
        Vec3 eye = entity.m_20299_(partial);
        Vec3 feet = entity.m_20318_(partial);
        float yaw = entity.f_19859_ + wrap(entity.m_146908_() - entity.f_19859_) * partial;
        WormForm.aimEye(feet.f_82479_, feet.f_82480_, feet.f_82481_, yaw, AIM);
        Vec3 aim = new Vec3(eye.f_82479_ + (AIM[0] - eye.f_82479_) * out, eye.f_82480_ + (AIM[1] - eye.f_82480_) * out,
            eye.f_82481_ + (AIM[2] - eye.f_82481_) * out);
        Vec3 raised = com.hexhaki.piece.client.dragon.DragonCamera.clip(entity, eye, new Vec3(eye.f_82479_, aim.f_82480_, eye.f_82481_));
        Vec3 over = com.hexhaki.piece.client.dragon.DragonCamera.clip(entity, raised, new Vec3(aim.f_82479_, raised.f_82480_, aim.f_82481_));
        CameraType type = minecraft.f_91066_.m_92176_();
        if (type == CameraType.FIRST_PERSON) {
            return over;
        }
        Vec3 look = entity.m_20252_(partial);
        if (type == CameraType.THIRD_PERSON_FRONT) {
            look = look.m_82490_(-1.0);
        }
        double back = 4.0 + (WormForm.CAMERA_BACK - 4.0) * out;
        return com.hexhaki.piece.client.dragon.DragonCamera.clip(entity, over, over.m_82520_(-look.f_82479_ * back, -look.f_82480_ * back,
            -look.f_82481_ * back));
    }

    static final double[] AIM = new double[3];

    /** How far its camera is the creature's (0 to 1): out as the bubble bursts, back in as it closes going back. */
    static float presence(int phase, float t) {
        return switch (phase) {
            case WormForm.WORM -> 1.0F;
            case WormForm.FORMING -> Math.max(0.0F, Math.min(1.0F, (t - com.hexhaki.piece.FormBubble.GROW) / 14.0F));
            case WormForm.UNFORMING -> Math.max(0.0F, Math.min(1.0F, 1.0F - (t - com.hexhaki.piece.FormBubble.GROW) / 14.0F));
            default -> 0.0F;
        };
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ENTRIES.clear();
        WormMoveFx.clear();
        fromFirstPerson = false;
    }
}
