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
package com.hexhaki.piece.server;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitKit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.LesserSounds;
import com.hexhaki.piece.lesser.LesserBursts;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CFukuForm;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 5.0.9: the Fuku Fuku no Mi (Garb-Garb Fruit, Common), clothing and disguises made out of nothing. Protective Clothing (Z: reinforced
 * clothes, more damage resistance for a while), Disguise (X: civilian clothes; ordinary pirates and Marines take no notice of the user
 * for a while: npc/SeaFighter.foe), Quick Change ("Transform into any mob/player/entity/ block they're looking at, clicking the key again
 * untransforms": C; every client near draws the looked-at creature, person or block in the user's place, client/lesser/FukuForms, told by
 * S2CFukuForm and again every 2 seconds while it lasts).
 */
public final class FukuKit extends FruitKit {
    public static final FruitMove PROTECT = new FruitMove("Protective Clothing", "[Z]", 0, "fuku_protect",
        "Sew yourself reinforced clothes in a puff of smoke: for 15 seconds blows hurt you less.");
    public static final FruitMove DISGUISE = new FruitMove("Disguise", "[X]", 0, "fuku_disguise",
        "Slip into plain civilian clothes for 30 seconds: ordinary pirates and Marines take no notice of you (their captains see through"
            + " it, and anyone already fighting you keeps at it).");
    public static final FruitMove CHANGE = new FruitMove("Quick Change", "[C]", 0, "fuku_change",
        "Become the creature, person or block you are looking at; press again to be yourself.");
    public static final List<FruitMove> MOVES = List.of(PROTECT, DISGUISE, CHANGE);

    public static final int PROTECT_TICKS = 300;
    public static final int DISGUISE_TICKS = 600;
    static final double CHANGE_REACH = 24.0;
    /** How often the form is told again (for whoever comes near later), ticks. */
    static final int RESEND = 40;

    @Override
    public Fruit fruit() {
        return Fruit.FUKU;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind != 0 || Lesser.busy(player)) {
            return;
        }
        if (ability == PROTECT.slot()) {
            protect(player);
        } else if (ability == DISGUISE.slot()) {
            disguise(player);
        } else if (ability == CHANGE.slot()) {
            change(player);
        }
    }

    /** Whether {@code player} is in their civilian disguise now (npc/SeaFighter.foe asks). */
    public static boolean disguised(ServerPlayer player) {
        Lesser.State s = Lesser.peek(player);
        return s != null && Lesser.now(player) < s.disguiseUntil && FruitData.fruit(player) == Fruit.FUKU;
    }

    static void smoke(ServerPlayer player) {
        Lesser.puff(player, ParticleTypes.f_123796_, StyleCombat.middle(player), 18, 0.5, 0.03);
        Lesser.puff(player, ParticleTypes.f_123759_, StyleCombat.middle(player), 10, 0.4, 0.02);
        Lesser.burst(player, LesserBursts.FUKU_POOF, StyleCombat.middle(player), Vec3.f_82478_, 1.0);
    }

    /** New clothes sewn on: ribbons of cloth wound in round the body. */
    static void sew(ServerPlayer player) {
        Lesser.burst(player, LesserBursts.FUKU_CLOTH, player.m_20182_(), Vec3.f_82478_, 1.0);
    }

    static void protect(ServerPlayer player) {
        if (!Lesser.ready(player, PROTECT)) {
            return;
        }
        player.m_7292_(new MobEffectInstance(MobEffects.f_19606_, PROTECT_TICKS, 0, false, false, true));
        Lesser.animate(player, "hie_partisan_launch"); // arms out
        Lesser.sound(player, player.m_20182_(), LesserSounds.FUKU_SEW, 1.0F, 1.0F);
        smoke(player);
        sew(player);
        Lesser.cool(player, PROTECT, 600);
    }

    static void disguise(ServerPlayer player) {
        if (!Lesser.ready(player, DISGUISE)) {
            return;
        }
        Lesser.state(player).disguiseUntil = Lesser.now(player) + DISGUISE_TICKS;
        Lesser.animate(player, "hie_partisan_raise", 20); // one arm raised for the stitch
        Lesser.sound(player, player.m_20182_(), LesserSounds.FUKU_SEW, 1.0F, 1.3F);
        smoke(player);
        sew(player);
        Lesser.cool(player, DISGUISE, 900);
    }

    static void change(ServerPlayer player) {
        Lesser.State s = Lesser.state(player);
        if (s.form != null) {
            become(player, s, null); // back to themself (never on a cooldown)
            return;
        }
        if (!Lesser.ready(player, CHANGE)) {
            return;
        }
        String form = looked(player);
        if (form == null) {
            return;
        }
        become(player, s, form);
        Lesser.cool(player, CHANGE, 100);
    }

    /** What the player looks at as a form: the nearest creature or person on their look, else the block, else null. */
    static String looked(ServerPlayer player) {
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        Vec3 end = eye.m_82549_(look.m_82490_(CHANGE_REACH));
        BlockHitResult block = player.m_9236_().m_45547_(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double reach = block.m_6662_() == HitResult.Type.BLOCK ? block.m_82450_().m_82554_(eye) : CHANGE_REACH;
        LivingEntity best = null;
        double bestAlong = reach;
        for (LivingEntity body : player.m_9236_().m_6443_(LivingEntity.class, UoMoves.box(eye, eye.m_82549_(look.m_82490_(reach))).m_82400_(1.5),
            e -> e != player && e.m_6084_())) {
            Vec3 rel = StyleCombat.middle(body).m_82546_(eye);
            double along = rel.m_82526_(look);
            if (along > 0 && along < bestAlong && rel.m_82546_(look.m_82490_(along)).m_82553_() < body.m_20205_() * 0.5 + 0.6) {
                bestAlong = along;
                best = body;
            }
        }
        if (best instanceof Player other) {
            return "player:" + other.m_20148_();
        }
        if (best != null) {
            ResourceLocation id = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(best.m_6095_());
            return id == null ? null : "entity:" + id;
        }
        if (block.m_6662_() == HitResult.Type.BLOCK) {
            BlockState state = player.m_9236_().m_8055_(block.m_82425_());
            ResourceLocation id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.m_60734_());
            return id == null ? null : "block:" + id;
        }
        return null;
    }

    static void become(ServerPlayer player, Lesser.State s, String form) {
        s.form = form;
        s.formSent = Lesser.now(player);
        PieceNetwork.around(player, new S2CFukuForm(player.m_19879_(), form == null ? "" : form));
        Lesser.animate(player, "magu_erupt"); // both arms up, briefly
        Lesser.sound(player, player.m_20182_(), LesserSounds.FUKU_CHANGE, 1.0F, form == null ? 1.2F : 1.0F);
        smoke(player);
    }

    /** The form told again now and then (whoever came near since sees it too). */
    static void tick(ServerPlayer player, Lesser.State s, long now) {
        if (s.form != null && now - s.formSent >= RESEND) {
            s.formSent = now;
            PieceNetwork.around(player, new S2CFukuForm(player.m_19879_(), s.form));
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        Lesser.tick(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        Lesser.State s = Lesser.peek(player);
        if (s != null && s.form != null) {
            PieceNetwork.around(player, new S2CFukuForm(player.m_19879_(), ""));
        }
        Lesser.forget(player);
    }

    @Override
    public void cancel(ServerPlayer player) {
    }

    @Override
    public void reset() {
        Lesser.clear();
    }
}
