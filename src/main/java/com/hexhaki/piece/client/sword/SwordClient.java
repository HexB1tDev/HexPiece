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
package com.hexhaki.piece.client.sword;

import com.hexhaki.HexHaki;
import com.hexhaki.piece.network.S2CSword;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.SwordAnims;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.4: every player's sword as the server says ({@link S2CSword}): the katana at their hip, what it is doing and since when. Its
 * animations play on a playerAnimator layer of their own (priority {@link #PRIORITY}: over the stance and the original's Haki layer,
 * under the fruits), in the third-person model's first-person mode with both arms shown, so a cut seen from one's own eyes is the same
 * cut, in the same rhythm, as everyone else sees. A new cut fades in over two ticks from wherever the last left the arms; sheathed, the
 * layer fades out and the arms are the game's again. While a cut, the charge or the quick draw plays, the player's body is turned to
 * where they look, so the cut lands where the server sweeps it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class SwordClient {
    static final ResourceLocation LAYER = HexHaki.id("piece_sword");
    static final int PRIORITY = 920;
    /**
     * 3.0.8 (the owner, with a screenshot of a player standing with Yoru drawn, held low at the side: "this pose is breaking every other
     * animation"): the guard and the idle (the sword held ready, not a move) on a layer of their own under every other move (the
     * original's Haki and style layer is 900, the fruits' 1100), so any move plays over them; the cuts, draws and sheathings stay on
     * {@link #PRIORITY}.
     */
    static final ResourceLocation STANCE_LAYER = HexHaki.id("piece_sword_stance");
    static final int STANCE_PRIORITY = 880;
    private static final Map<Integer, S2CSword> SEEN = new HashMap<>();
    private static final Map<Integer, Playing> PLAYING = new HashMap<>();
    /** 2.3.2: entity id -> the game tick it last moved (walked, jumped, crouched): the guard plays while moving, the idle when still. */
    private static final Map<Integer, Long> MOVED = new HashMap<>();
    /** Ticks a player stands still before the idle takes over from the guard (no flicker between steps). */
    static final int STILL_AFTER = 6;

    private record Playing(ModifierLayer<IAnimation> layer, int anim, int start, String name) {
    }

    private SwordClient() {
    }

    public static void accept(S2CSword message) {
        if (message.katana() < 0 && message.anim() == SwordAnims.NONE) {
            SEEN.remove(message.entity());
        } else {
            SEEN.put(message.entity(), message);
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level != null) {
            try {
                update(level, message.entity());
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "SwordClient.accept");
                PLAYING.remove(message.entity());
            }
        }
    }

    /** The katana at {@code entity}'s hip (null: none). */
    public static Katana katana(int entity) {
        S2CSword seen = SEEN.get(entity);
        return seen == null ? null : Katana.byOrdinal(seen.katana());
    }

    /** What {@code entity}'s sword is doing ({@link SwordAnims}). */
    public static int anim(int entity) {
        S2CSword seen = SEEN.get(entity);
        return seen == null ? SwordAnims.NONE : seen.anim();
    }

    /** Ticks into what it is doing, this frame. */
    public static float ticks(Entity entity, float partial) {
        S2CSword seen = SEEN.get(entity.m_19879_());
        if (seen == null || entity.m_9236_() == null) {
            return 0.0F;
        }
        long now = entity.m_9236_().m_46467_() & 0x3FFFFFFF;
        long elapsed = (now - seen.start()) & 0x3FFFFFFF;
        return elapsed + partial;
    }

    /** The player's sword layer, made once per player object. */
    static ModifierLayer<IAnimation> layer(AbstractClientPlayer player) {
        return layer(player, false);
    }

    /** 3.0.8: the player's sword layer ({@code stance}: the guard's and the idle's, under every other move), made once per player. */
    @SuppressWarnings("unchecked")
    static ModifierLayer<IAnimation> layer(AbstractClientPlayer player, boolean stance) {
        PlayerAnimationAccess.PlayerAssociatedAnimationData data = PlayerAnimationAccess.getPlayerAssociatedData(player);
        ResourceLocation key = stance ? STANCE_LAYER : LAYER;
        IAnimation existing = data.get(key);
        if (existing instanceof ModifierLayer<?> layer) {
            return (ModifierLayer<IAnimation>) layer;
        }
        ModifierLayer<IAnimation> layer = new ModifierLayer<>();
        PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(stance ? STANCE_PRIORITY : PRIORITY, layer);
        data.set(key, layer);
        return layer;
    }

    /**
     * The layer playing the sword now if it was made already (null otherwise), for reading its item channels: 3.0.8, the stance's
     * while the guard or the idle plays.
     */
    @SuppressWarnings("unchecked")
    static ModifierLayer<IAnimation> existing(AbstractClientPlayer player) {
        boolean stance = anim(player.m_19879_()) == SwordAnims.GUARD && !com.hexhaki.piece.client.soru.SoruClient.riding(player);
        IAnimation existing = PlayerAnimationAccess.getPlayerAssociatedData(player).get(stance ? STANCE_LAYER : LAYER);
        return existing instanceof ModifierLayer<?> layer ? (ModifierLayer<IAnimation>) layer : null;
    }

    static void update(ClientLevel level, int id) {
        Entity entity = level.m_6815_(id);
        if (!(entity instanceof AbstractClientPlayer player)) {
            PLAYING.remove(id);
            return;
        }
        S2CSword seen = SEEN.get(id);
        int anim = seen == null || com.hexhaki.piece.client.gear.NikaWakeFx.held(id)
            || com.hexhaki.piece.client.haki.RageFx.held(id) || com.hexhaki.piece.client.cosy.CarryFx.full(player) ? SwordAnims.NONE : seen.anim();
        int start = seen == null ? 0 : seen.start();
        Playing playing = PLAYING.get(id);
        // 5.3.7 (the owner: "whenever you're holding it, or any other weapon, when you're like on top of Zeus ... the animation has
        // priority in the sword. So the idle animation is gonna play while you're on top of Zeus, no matter what, if you're holding a
        // sword, including Napoleon himself"): riding Zeus with a blade out, its idle plays over the ride's pose (the moves' layer,
        // above the Haki layer the ride plays on), not the guard under it
        boolean zeus = anim == SwordAnims.GUARD && com.hexhaki.piece.client.soru.SoruClient.riding(player);
        boolean stance = anim == SwordAnims.GUARD && !zeus;
        ModifierLayer<IAnimation> layer = layer(player, stance);
        String name = SwordAnims.name(anim, katana(id));
        boolean baguaClip = name != null && (name.equals("sword_charge_mace") || name.equals("sword_release_mace"));
        // 5.3.3 (the owner: "The swings should be like slow, even in [Haki] mode, because it's a big sword"): Napoleon's cuts never
        // take the fast "_mace_haki" clips (server/SwordServer.fastMace)
        if (name != null && (SwordAnims.slowed(name) && SwordAnims.paced(katana(id)) || baguaClip)
            && (HakiDraw.haki(player) > 0 || baguaClip && katana(id) == com.hexhaki.piece.sword.Katana.NAPOLEON)
            && PlayerAnimationRegistry.getAnimation(HexHaki.id(name + "_haki")) != null) {
            // 5.3.2 (the owner: Napoleon's right click without Haki "do basically Kaido's thing ... still dash towards the entity"):
            // Napoleon's charge and release are always Thunder Bagua's (server/SwordServer.thunderBagua), his cuts the Kanabo's own
            // after 4.8.2 (the owner: "With Haki: M1, way faster M1s"): the mace's cut at a blade's pace (tools/mace_haki_clips.py), as
            // the server reads it with Armament on (server/SwordServer hakiMace); its charge and release Thunder Bagua's
            // (tools/sword_anims.py thunder_bagua; server/SwordServer.thunderBagua)
            name = name + "_haki";
        }
        if (anim == SwordAnims.GUARD && (zeus || still(level, player))) {
            name = SwordAnims.idle(katana(id));
        }
        name = napoleon(name, katana(id));
        name = naginata(name, katana(id));
        if (playing != null && playing.layer() == layer && playing.anim() == anim && (anim == SwordAnims.NONE || playing.start() == start)
            && java.util.Objects.equals(playing.name(), name)) {
            return;
        }
        if (playing == null && anim == SwordAnims.NONE) {
            return;
        }
        KeyframeAnimation data = name == null ? null : PlayerAnimationRegistry.getAnimation(HexHaki.id(name));
        KeyframeAnimationPlayer player2 = null;
        if (data != null) {
            // 2.3.3 (the owner, of the first-person view: "the left arm is showing for some reason. I don't need the left arm on the
            // screen", "the right arm shows weird ... It's not attached to the body"): the guard, the idle, the draws and the
            // sheathings leave first person to the game (its own hand). 2.3.5 (the owner: "Fix the first person of the swings being
            // lackluster"): a swing (every cut, the release, the quick draw and cut) is seen in first person as it is: the sword arm
            // and the blade sweeping across the view, the right arm only, never the left
            player2 = swing(anim)
                ? new KeyframeAnimationPlayer(data).setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL).setFirstPersonConfiguration(
                    new FirstPersonConfiguration().setShowRightArm(true).setShowLeftArm(false).setShowRightItem(true).setShowLeftItem(false))
                : new KeyframeAnimationPlayer(data).setFirstPersonMode(FirstPersonMode.NONE);
        }
        boolean swap = playing != null && playing.anim() == SwordAnims.GUARD && anim == SwordAnims.GUARD;
        int fade = anim == SwordAnims.NONE ? 4 : swap ? 6 : anim == SwordAnims.GUARD ? 3 : 2;
        if (playing != null && playing.layer() != layer) {
            // 3.0.8: from the stance's layer to the moves' (or back): the one left fades out as the other fades in
            playing.layer().replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(fade, Ease.INOUTQUAD), null);
        }
        layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(fade, Ease.INOUTQUAD), player2);
        if (anim == SwordAnims.NONE) {
            PLAYING.remove(id);
        } else {
            PLAYING.put(id, new Playing(layer, anim, start, name));
        }
    }

    /**
     * 5.3.3: Napoleon's own clip for a Kanabo's one when there is one (tools/napoleon_clips.py: the same move, his sword arm eased out so
     * his great guard, the worn hat's own size since 5.3.3, clears the head and the body); the server's cuts stay the Kanabo's.
     */
    static String napoleon(String name, com.hexhaki.piece.sword.Katana katana) {
        if (name == null || katana != com.hexhaki.piece.sword.Katana.NAPOLEON || !name.contains("_mace")) {
            return name;
        }
        String own = SwordAnims.napoleon(name);
        return PlayerAnimationRegistry.getAnimation(HexHaki.id(own)) != null ? own : name;
    }

    /**
     * 6.8.5: the naginata's own copy of one of Yoru's clips that take it off the back or put it back ("_yoru" to "_naginata",
     * tools/supreme_blades.py: the same moves, the grip held where the naginata hangs on the back); the server's timings stay Yoru's.
     */
    static String naginata(String name, com.hexhaki.piece.sword.Katana katana) {
        if (name == null || katana == null || katana.category() != com.hexhaki.piece.sword.Katana.Category.NAGINATA || !name.endsWith("_yoru")) {
            return name;
        }
        String own = name.substring(0, name.length() - "_yoru".length()) + "_naginata";
        return PlayerAnimationRegistry.getAnimation(HexHaki.id(own)) != null ? own : name;
    }

    /**
     * 2.3.5: a swing of the sword (a cut, the release, the quick draw or cut), seen in first person with the arm and the blade; 2.3.6:
     * the blade knocked back in a clash too.
     */
    static boolean swing(int anim) {
        return anim >= SwordAnims.MOVES || anim == SwordAnims.RELEASE || anim == SwordAnims.QUICK_DRAW || anim == SwordAnims.QUICK_CUT
            || anim == SwordAnims.CLASH;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (event.phase != TickEvent.Phase.END || level == null || SEEN.isEmpty() && PLAYING.isEmpty()) {
            return;
        }
        Set<Integer> ids = new HashSet<>(SEEN.keySet());
        ids.addAll(PLAYING.keySet());
        for (int id : ids) {
            try {
                update(level, id);
                face(level, id);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "SwordClient.tick");
                PLAYING.remove(id); // a sword never stops the game
            }
        }
    }

    /**
     * 2.3.2: has {@code player} stood still (on the ground, upright, not walking) for {@link #STILL_AFTER} ticks? The guard between cuts
     * is the right arm alone so walking and looking round stay the game's; standing still the whole body may breathe (the idle).
     */
    static boolean still(ClientLevel level, AbstractClientPlayer player) {
        long now = level.m_46467_();
        double dx = player.m_20185_() - player.f_19854_;
        double dz = player.m_20189_() - player.f_19856_;
        if (dx * dx + dz * dz > 0.0016 || !player.m_20096_() || player.m_20089_() != net.minecraft.world.entity.Pose.STANDING) {
            MOVED.put(player.m_19879_(), now);
            return false;
        }
        Long moved = MOVED.get(player.m_19879_());
        return moved == null || now - moved >= STILL_AFTER;
    }

    /** While a cut plays, the body turns to the look (a player's body otherwise lags it), so the cut is where the server sweeps it. */
    static void face(ClientLevel level, int id) {
        int anim = anim(id);
        if (anim == SwordAnims.NONE || anim == SwordAnims.GUARD || anim == SwordAnims.SHEATHE) {
            return;
        }
        if (level.m_6815_(id) instanceof AbstractClientPlayer player) {
            player.f_20883_ = player.f_20885_;
            player.f_20884_ = player.f_20886_;
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        HakiDraw.clear(); // 5.7.8
        SEEN.clear();
        PLAYING.clear();
        MOVED.clear();
        WifiPull.clear();
    }
}
