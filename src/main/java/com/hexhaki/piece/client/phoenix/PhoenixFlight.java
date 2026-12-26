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
package com.hexhaki.piece.client.phoenix;

import com.hexhaki.HexHaki;
import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.phoenix.KickScene;
import com.hexhaki.piece.phoenix.PhoenixRules;
import com.hexhaki.piece.phoenix.SemiFlight;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The half form flies as it moves, on a layer of its own under the moves' clips (its clips tools/phoenix_anims.py): hanging in the air it
 * hovers (phoenix_semi_hover), and flying on its wings beat faster the faster it goes (phoenix_semi_fly, phoenix_semi_quick,
 * phoenix_semi_fast); never a still glide, never the walk's swinging legs. The whole body lies along its flight as an elytra's flier does
 * ({@link #lean}, SemiFlight.lean): upright hanging in the air, flat at speed, head first in a dive, banked into its turns. A new clip is taken only once it
 * has held {@link #SETTLE} ticks (no flicker between two), faded in over {@link #FADE}; the form gone, the layer fades out. Every client
 * picks and leans the same from the same movement.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class PhoenixFlight {
    static final ResourceLocation LAYER = HexHaki.id("piece_phoenix_flight");
    /** Under the moves' own clips (900: Majestic Kick's kick shows over the flight), over the fighting stance (850). */
    static final int PRIORITY = 870;
    static final int FADE = 6;
    static final int SETTLE = 4;
    /** The point it leans about (blocks over the feet: the middle of the body), and the most it banks into a turn (degrees). */
    static final double PIVOT = 0.9;
    static final double MOST_BANK = 30.0;

    private static final Map<Integer, String> PLAYING = new HashMap<>();
    private static final Map<Integer, String> WANTED = new HashMap<>();
    private static final Map<Integer, Integer> HELD = new HashMap<>();

    private PhoenixFlight() {
    }

    /** One's own half form's flight: where it was last tick (its travel since then is its speed). */
    private static double[] last;
    /** The camera's bank into a turn (degrees), eased. */
    private static float bank;
    private static float lastYaw;

    /** Whether {@code phase} flies on phoenix/SemiFlight while it is in the air: the half form, and the full phoenix (out or coming). */
    static boolean steered(int phase) {
        return phase == PhoenixRules.SEMI || phase == PhoenixRules.SEMI_IN || phase == PhoenixRules.FULL || phase == PhoenixRules.FULL_IN;
    }

    /**
     * One's own phoenix flies as a bird does (phoenix/SemiFlight), the half form and the full phoenix alike, not as a creative flier
     * hovers: the movement keys are read as the wings' controls and taken from the game's own flight, and the body is given its velocity
     * each tick from what it really travelled (a wall has stopped it already). The full phoenix lands and walks as before: only its
     * flight is steered.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void steer(MovementInputUpdateEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        net.minecraft.client.player.LocalPlayer self = minecraft.f_91074_;
        if (self == null || event.getEntity() != self) {
            return;
        }
        PhoenixFx.Entry e = PhoenixFx.ENTRIES.get(self.m_19879_());
        if (e != null && !self.m_20159_() && drive(self, e, event.getInput())) {
            return;
        }
        if (e == null || !steered(e.phase) || self.m_20159_() || !self.m_150110_().f_35935_) {
            last = null;
            return;
        }
        net.minecraft.client.player.Input in = event.getInput();
        boolean sprint = minecraft.f_91066_.f_92091_.m_90857_() || self.m_20142_();
        SemiFlight.Controls c = new SemiFlight.Controls(in.f_108567_, in.f_108566_, in.f_108572_, in.f_108573_, sprint);
        in.f_108567_ = 0.0F;
        in.f_108566_ = 0.0F;
        in.f_108572_ = false;
        in.f_108573_ = false;
        double[] here = {self.m_20185_(), self.m_20186_(), self.m_20189_()};
        double[] went = last == null ? new double[] {self.m_20184_().f_82479_, self.m_20184_().f_82480_, self.m_20184_().f_82481_}
            : new double[] {here[0] - last[0], here[1] - last[1], here[2] - last[2]};
        last = here;
        net.minecraft.world.phys.Vec3 look = self.m_20154_();
        double[] v = SemiFlight.step(went, look.f_82479_, look.f_82480_, look.f_82481_, c);
        self.m_20334_(v[0], v[1], v[2]);
    }

    /**
     * The moves that carry one's own body, flown here: the client moves its own player, so what a server pushes is lost to the wings'
     * steering a tick later. Majestic Kick has the body from the moment it is cast: stopped dead where it was, then along the scene's own
     * path (phoenix/KickScene.path) up over the target, down on it and back off it, turned to it throughout; Flame Rush flings it along
     * its line and lets it glide on; the tornado holds it in its heart and is carried the way it looks. Whether one of them has the body now.
     */
    static boolean drive(net.minecraft.client.player.LocalPlayer self, PhoenixFx.Entry e, net.minecraft.client.player.Input in) {
        PhoenixFx.Kick k = PhoenixFx.KICKS.get(self.m_19879_());
        double t = k == null ? -1.0 : k.time(0.0F);
        if (k != null && t < KickScene.OVER) {
            free(in);
            net.minecraft.world.phys.Vec3 at = self.m_20182_();
            if (!k.own) {
                k.own = true;
                k.from = at; // where its own client has it, not where the server last saw it: no step back as it stops
            }
            float turn = k.yaw() - self.m_146908_();
            turn -= 360.0F * Math.round(turn / 360.0F);
            self.m_146922_(self.m_146908_() + turn * 0.5F);
            self.m_146926_(self.m_146909_() * 0.7F);
            net.minecraft.world.entity.player.Abilities abilities = self.m_150110_();
            if (t >= KickScene.RISE && abilities.f_35936_ && !abilities.f_35935_) {
                abilities.f_35935_ = true; // off the ground on its wings
                ((net.minecraft.world.entity.player.Player) self).m_6885_();
            }
            net.minecraft.world.phys.Vec3 to = k.feet(t + 1.0);
            self.m_20256_(to == null ? net.minecraft.world.phys.Vec3.f_82478_ : to.m_82546_(at));
            last = null;
            return true;
        }
        // (never longer than the tornado can last, should the word of its end be lost)
        boolean turning = e.twisterUp >= 0 && e.twisterOver < 0 && PhoenixFx.clock - e.twisterUp <= PhoenixRules.TWISTER_MOST + 10;
        boolean gathering = e.gatherStart >= 0 && PhoenixFx.clock - e.gatherStart <= PhoenixRules.TWISTER_CHARGE + 10;
        if ((turning || gathering) && PhoenixRules.full(e.phase)) {
            // the tornado: hanging where it is while the wings gather it, then walking with it the way it looks
            free(in);
            self.m_20256_(turning ? self.m_20154_().m_82490_(PhoenixRules.TWISTER_DRIFT) : net.minecraft.world.phys.Vec3.f_82478_);
            last = null;
            return true;
        }
        double r = e.rushStart < 0 ? -1.0 : PhoenixFx.clock - e.rushStart;
        if (r >= 0.0 && r < PhoenixRules.RUSH_TICKS && PhoenixRules.full(e.phase)) {
            free(in);
            self.m_20256_(e.rushWay.m_82490_(PhoenixRules.rushStep(r)));
            // the wings take over at the speed it ends with
            net.minecraft.world.phys.Vec3 on = e.rushWay.m_82490_(PhoenixRules.rushStep(PhoenixRules.RUSH_TICKS - 1) * PhoenixRules.RUSH_CARRY);
            net.minecraft.world.phys.Vec3 end = self.m_20182_().m_82549_(self.m_20184_()).m_82546_(on);
            last = new double[] {end.f_82479_, end.f_82480_, end.f_82481_};
            return true;
        }
        return false;
    }

    /** The movement keys let go for this tick. */
    static void free(net.minecraft.client.player.Input in) {
        in.f_108567_ = 0.0F;
        in.f_108566_ = 0.0F;
        in.f_108572_ = false;
        in.f_108573_ = false;
    }

    /** The camera banks a little into the phoenix's turns in flight, the faster the turn the more (never past a few degrees), and levels out. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void bank(net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        net.minecraft.client.player.LocalPlayer self = minecraft.f_91074_;
        PhoenixFx.Entry e = self == null ? null : PhoenixFx.ENTRIES.get(self.m_19879_());
        float want = 0.0F;
        if (e != null && steered(e.phase) && last != null) {
            float yaw = self.m_146908_();
            float turn = yaw - lastYaw;
            turn = turn - 360.0F * Math.round(turn / 360.0F); // the shorter way round
            lastYaw = yaw;
            want = Math.max(-9.0F, Math.min(9.0F, turn * 0.9F));
        }
        bank += (want - bank) * 0.12F;
        if (Math.abs(bank) > 0.05F) {
            event.setRoll(event.getRoll() + bank);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            PLAYING.clear();
            WANTED.clear();
            HELD.clear();
            LEANS.clear();
            return;
        }
        if (PhoenixFx.ENTRIES.isEmpty() && PLAYING.isEmpty()) {
            return;
        }
        Set<Integer> flying = new HashSet<>();
        for (Map.Entry<Integer, PhoenixFx.Entry> e : PhoenixFx.ENTRIES.entrySet()) {
            int phase = e.getValue().phase;
            if (phase != PhoenixRules.SEMI_IN && phase != PhoenixRules.SEMI || !(level.m_6815_(e.getKey()) instanceof AbstractClientPlayer player)) {
                continue;
            }
            int id = e.getKey();
            flying.add(id);
            leanTick(player);
            String want = choose(player);
            if (!want.equals(WANTED.get(id))) {
                WANTED.put(id, want);
                HELD.put(id, 0);
            } else {
                HELD.merge(id, 1, Integer::sum);
            }
            String now = PLAYING.get(id);
            if (now == null || !now.equals(want) && HELD.getOrDefault(id, 0) >= SETTLE) {
                play(player, want);
                PLAYING.put(id, want);
            }
        }
        LEANS.keySet().retainAll(flying);
        for (Iterator<Map.Entry<Integer, String>> it = PLAYING.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Integer, String> e = it.next();
            if (!flying.contains(e.getKey())) {
                if (level.m_6815_(e.getKey()) instanceof AbstractClientPlayer player) {
                    layer(player).replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(FADE, Ease.INOUTQUAD), null);
                }
                WANTED.remove(e.getKey());
                HELD.remove(e.getKey());
                it.remove();
            }
        }
    }

    /** How {@code player} flies now, by its last tick's speed: hanging, flying on, quicker, fast. */
    static String choose(AbstractClientPlayer player) {
        double dx = player.m_20185_() - player.f_19790_;
        double dy = player.m_20186_() - player.f_19791_;
        double dz = player.m_20189_() - player.f_19792_;
        return clip(Math.sqrt(dx * dx + dy * dy + dz * dz));
    }

    /** The clip for a speed (blocks a tick): phoenix/SemiFlight's. */
    public static String clip(double speed) {
        return SemiFlight.clip(speed);
    }

    /**
     * Each flier's lean and bank (degrees, now and a tick ago), eased tick by tick from its movement; its wingbeat (beats flown, now and a
     * tick ago: each tick on by one over the beat's length at its speed, so a change of speed never jumps the stroke) and its pace
     * (SemiFlight.pace, eased; now and a tick ago).
     */
    static final Map<Integer, double[]> LEANS = new HashMap<>();

    /** The lean {@code id} was last flying with (degrees). */
    static double flown(int id) {
        double[] l = LEANS.get(id);
        return l == null ? 0.0 : l[0];
    }

    /** How far {@code id}'s body leans along its flight now (degrees, 0 upright, 90 flat), 0 if it is not flying as the half form. */
    static double leanOf(int id, float partial) {
        double[] l = LEANS.isEmpty() ? null : LEANS.get(id);
        if (l == null) {
            return 0.0;
        }
        PhoenixFx.Kick kick = PhoenixFx.KICKS.isEmpty() ? null : PhoenixFx.KICKS.get(id);
        double t = kick == null ? -1.0 : kick.time(partial);
        if (t < 0.0 || t >= KickScene.OVER) {
            return l[1] + (l[0] - l[1]) * partial;
        }
        // the kick turns the body itself, out of the lean it was flying with
        double lean = KickScene.lean(t) + kick.leaned * (1.0 - PhoenixFx.smooth(t / 5.0));
        return lean > 180.0 ? lean - 360.0 : lean;
    }

    static void leanTick(AbstractClientPlayer player) {
        double dx = player.m_20185_() - player.f_19790_;
        double dy = player.m_20186_() - player.f_19791_;
        double dz = player.m_20189_() - player.f_19792_;
        double[] l = LEANS.computeIfAbsent(player.m_19879_(), k -> new double[9]);
        l[1] = l[0];
        l[3] = l[2];
        PhoenixFx.Kick kick = PhoenixFx.KICKS.get(player.m_19879_());
        boolean kicking = kick != null && kick.time(0.0F) < KickScene.OVER;
        l[0] = kicking ? 0.0 : l[0] + (SemiFlight.lean(dx, dy, dz) - l[0]) * 0.25; // the kick's own lean: leanOf
        double speed = Math.sqrt(dx * dx + dy * dy + dz * dz);
        l[6] = l[5];
        l[5] += 1.0 / SemiFlight.beatTicks(speed);
        if (l[5] > 1.0E6) {
            l[5] -= Math.floor(l[5]);
            l[6] = l[5] - 1.0 / SemiFlight.beatTicks(speed);
        }
        l[8] = l[7];
        l[7] += (SemiFlight.pace(speed) - l[7]) * 0.25;
        float turn = player.f_20883_ - (float) l[4];
        turn -= 360.0F * Math.round(turn / 360.0F);
        l[4] = player.f_20883_;
        double fast = Math.min(1.0, l[0] / 90.0);
        l[2] += (Math.max(-MOST_BANK, Math.min(MOST_BANK, turn * 2.5)) * fast - l[2]) * 0.2;
    }

    /** The whole body laid along its flight and banked into its turns, about the middle of the body; undone after it is drawn. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void lean(net.minecraftforge.client.event.RenderPlayerEvent.Pre event) {
        double[] l = LEANS.isEmpty() || event.isCanceled() ? null : LEANS.get(event.getEntity().m_19879_());
        if (l == null) {
            return;
        }
        float partial = event.getPartialTick();
        double pitch = leanOf(event.getEntity().m_19879_(), partial);
        double roll = l[3] + (l[2] - l[3]) * partial;
        if (Math.abs(pitch) < 0.2 && Math.abs(roll) < 0.2) {
            return;
        }
        AbstractClientPlayer body = (AbstractClientPlayer) event.getEntity();
        float yaw = body.f_20884_ + (body.f_20883_ - body.f_20884_) * partial;
        com.mojang.blaze3d.vertex.PoseStack pose = event.getPoseStack();
        pose.m_85836_();
        pose.m_252880_(0.0F, (float) PIVOT, 0.0F);
        pose.m_252781_(com.mojang.math.Axis.f_252436_.m_252977_(-yaw));
        pose.m_252781_(com.mojang.math.Axis.f_252529_.m_252977_((float) pitch));
        pose.m_252781_(com.mojang.math.Axis.f_252403_.m_252977_((float) roll));
        pose.m_252781_(com.mojang.math.Axis.f_252436_.m_252977_(yaw));
        pose.m_252880_(0.0F, (float) -PIVOT, 0.0F);
        LEANT.add(body.m_19879_());
    }

    static final Set<Integer> LEANT = ClientMemory.of(new HashSet<>());

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void unlean(net.minecraftforge.client.event.RenderPlayerEvent.Post event) {
        if (!LEANT.isEmpty() && LEANT.remove(event.getEntity().m_19879_())) {
            event.getPoseStack().m_85849_();
        }
    }

    static void play(AbstractClientPlayer player, String name) {
        KeyframeAnimation data = PlayerAnimationRegistry.getAnimation(HexHaki.id(name));
        if (data == null) {
            return;
        }
        layer(player).replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(FADE, Ease.INOUTQUAD),
            new LookAhead(new KeyframeAnimationPlayer(data).setFirstPersonMode(FirstPersonMode.NONE), player.m_19879_()));
    }

    /**
     * The clip as it is (the legs and the body), with two things laid over it. The whole body laid along its flight ({@link #lean}) would
     * take the head, never keyed (the player's own look), over with it to look at the floor: the head is tipped back up by the lean at
     * that moment and the clip's own body pitch (added to the look, never replacing it, and never past what a neck turns), so a level look
     * looks ahead. And the arms, which carry the wings, are posed every frame by SemiFlight.wing for the lean at that moment: level with
     * the world, reaching forward, beating up and down across the line of flight, the feathers flat behind, however far the body leans.
     */
    static final class LookAhead implements IAnimation {
        private final IAnimation clip;
        private final int id;
        private final double[] arm = new double[3];

        LookAhead(IAnimation clip, int id) {
            this.clip = clip;
            this.id = id;
        }

        @Override
        public void tick() {
            this.clip.tick();
        }

        @Override
        public boolean isActive() {
            return this.clip.isActive();
        }

        @Override
        public Vec3f get3DTransform(String modelName, TransformType type, float tickDelta, Vec3f value0) {
            Vec3f value = this.clip.get3DTransform(modelName, type, tickDelta, value0);
            if (type != TransformType.ROTATION) {
                return value;
            }
            boolean right = "rightArm".equals(modelName);
            if (right || "leftArm".equals(modelName)) {
                double[] l = LEANS.get(this.id);
                if (l == null) {
                    return value;
                }
                double lean = l[1] + (l[0] - l[1]) * tickDelta;
                double beat = l[6] + (l[5] - l[6]) * tickDelta;
                double pace = l[8] + (l[7] - l[8]) * tickDelta;
                SemiFlight.wing(lean, beat, pace, this.arm);
                float side = right ? 1.0F : -1.0F;
                return new Vec3f((float) this.arm[0], side * (float) this.arm[1], side * (float) this.arm[2]);
            }
            if (!"head".equals(modelName)) {
                return value;
            }
            Vec3f body = this.clip.get3DTransform("body", TransformType.ROTATION, tickDelta, Vec3f.ZERO);
            double[] l = LEANS.get(this.id);
            float lean = l == null ? 0.0F : (float) Math.toRadians(Math.min(100.0, leanOf(this.id, tickDelta)));
            return new Vec3f(value.getX() + body.getX() - lean, value.getY(), value.getZ());
        }

        @Override
        public void setupAnim(float tickDelta) {
            this.clip.setupAnim(tickDelta);
        }
    }

    /** The player's flight layer, made once per player. */
    @SuppressWarnings("unchecked")
    static ModifierLayer<IAnimation> layer(AbstractClientPlayer player) {
        PlayerAnimationAccess.PlayerAssociatedAnimationData data = PlayerAnimationAccess.getPlayerAssociatedData(player);
        IAnimation existing = data.get(LAYER);
        if (existing instanceof ModifierLayer<?> layer) {
            return (ModifierLayer<IAnimation>) layer;
        }
        ModifierLayer<IAnimation> layer = new ModifierLayer<>();
        PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(PRIORITY, layer);
        data.set(LAYER, layer);
        return layer;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        PLAYING.clear();
        WANTED.clear();
        HELD.clear();
    }
}
