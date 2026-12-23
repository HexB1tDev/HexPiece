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

import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.family.KibbleRules;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaNames;
import com.hexhaki.piece.npc.SeaTalk;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Love Kibble fed (family/KibbleRules). An operator right-clicks one of the sea's people with it in their main hand (before the talk
 * opens):
 * <ul>
 *   <li>a pirate, a marine or a townsperson: its trust in them at the most ({@link SeaBonds#MOST}), its name told, every topic told,
 *       DEVOTED (theirs whatever flag either flies: it talks with them as with its own side), married to them at once
 *       (server/FamilyServer.join); a fighter forgives every grudge and sails with them, following (their ally even under the other
 *       flag); a townsperson stops running;</li>
 *   <li>another player's partner or spouse (7.1.8): a friend for good, its trust at the most and every topic told, and no more than
 *       that: it stays theirs, and in their crew;</li>
 *   <li>their own child: its trust at the most, every lesson mastered (another's child will not take it).</li>
 * </ul>
 * Hearts burst over it, it munches; one kibble is eaten (none in creative). Anyone else (not an operator) is told it is not theirs to give.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class KibbleServer {
    private KibbleServer() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void kibbleFed(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        ItemStack held = player.m_21205_();
        if (held.m_41619_() || held.m_41720_() != PieceItems.LOVE_KIBBLE.get()) {
            return;
        }
        Entity target = event.getTarget();
        if (!(target instanceof SeaFighter) && !(target instanceof Civilian) && !(target instanceof Child)) {
            return;
        }
        // the talk does not open: the kibble is what this click does
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        LivingEntity npc = (LivingEntity) target;
        if (!npc.m_6084_()) {
            return;
        }
        if (!player.m_20310_(KibbleRules.ADMIN)) {
            return;
        }
        if (npc instanceof Child child && !child.parent().equals(player.m_20148_().toString())) {
            return;
        }
        if (!feed(player, npc)) {
            return;
        }
        if (!player.m_7500_()) {
            held.m_41774_(1);
        }
        if (player.m_9236_() instanceof ServerLevel level) {
            level.m_8767_(ParticleTypes.f_123750_, npc.m_20185_(), npc.m_20186_() + npc.m_20206_() + 0.3, npc.m_20189_(), KibbleRules.HEARTS,
                0.45, 0.35, 0.45, 0.05);
        }
        PieceSounds.play(npc, KibbleRules.SOUNDS[0], 1.0F, 1.0F);
        PieceSounds.play(npc, KibbleRules.SOUNDS[1], 0.8F, 1.0F);
    }

    /** {@code player} feeds {@code npc} the kibble: everything at its most (see the class); false if it is no one who takes it. */
    static boolean feed(ServerPlayer player, LivingEntity npc) {
        SeaTalk.Context c = SeaTalkServer.context(player, npc);
        if (c == null) {
            return false;
        }
        String uuid = player.m_20148_().toString();
        CompoundTag bond = SeaTalkServer.bond(npc, player, c.speaker(), c.player());
        bond.m_128405_("Regard", SeaBonds.MOST);
        bond.m_128379_("Asked", true);
        bond.m_128405_("Learned", KibbleRules.ALL_TOPICS);
        boolean taken = FamilyServer.taken(npc, player);
        bond.m_128379_(KibbleRules.DEVOTED, !taken);
        boolean child = npc instanceof Child;
        String name;
        if (npc instanceof Child kid) {
            kid.master();
            name = kid.given();
        } else {
            name = SeaNames.given(npc.m_20148_().hashCode(), c.female());
            if (npc instanceof SeaFighter fighter) {
                fighter.forgive();
                if (!taken) {
                    fighter.sail(uuid, true);
                }
            } else if (npc instanceof Civilian civilian) {
                civilian.calm();
            }
            FamilyServer.join(player, npc, FamilyServer.MARRIED);
        }
        Say.to(player, Say.Look.LOVE, name, KibbleRules.told(child, taken));
        return true;
    }
}
