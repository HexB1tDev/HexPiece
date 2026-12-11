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
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.soru.BlockHomie;
import com.hexhaki.piece.soru.BlockHomieRules;
import com.hexhaki.piece.soru.SoruSounds;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.3.7: the soul-infused Block Homies, the server's half (the owner's spec, docs/handoff/soru-spec-5.2.8.md section 9: "The player can
 * use the existing Soul Sword to grant life to Minecraft blocks by interacting with them. Each successful infusion consumes one stored
 * soul ... Exclude containers, bedrock and protected blocks. Respect existing protection systems. Consume one soul only upon successful
 * creation").
 * <ul>
 *   <li><b>The infusion</b> ({@link #infuse}): a Soul-Soul eater in fruit mode sneaks and right-clicks a block (5.4.8: an empty hand
 *       too, and anything in the hand but a block; until 5.4.4 it took Napoleon in the hand: {@link #gesture}). Checked first, nothing taken: the block may live ({@link BlockHomieRules#eligible}: a whole block, no container, nothing
 *       unbreakable, not one a move put there for a while), the player may break it here (spawn protection, game mode, and any
 *       protection mod: {@link BlockEvent.BreakEvent} posted as the player), a soul to give, fewer than {@link BlockHomieRules#MOST}
 *       homies. Then the block leaves the world, the homie stands in its place (facing the player, its block kept as it would face
 *       south: {@link BlockHomieRules#quarters}), and only then the soul is taken.</li>
 *   <li><b>Its mind</b> ({@link #tick}): it wakes (still, squared to the grid), then follows its owner, fights the hostile creatures
 *       near, whoever strikes it or its owner, never its owner nor their friends; in its last ticks it walks into the cell it stands in,
 *       squares up and sits down.</li>
 *   <li><b>Its end</b> ({@link #finish}): its time up, killed, its owner gone (logged out, dead, in another dimension, the fruit lost):
 *       its block is put back where it stands if the cell is free and the place allows it ({@link BlockEvent.EntityPlaceEvent}), else
 *       dropped as its item. Once: {@link BlockHomie#give}.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BlockHomieServer {
    /** Ticks between two infusions (a held button sends a click every four). */
    static final long GAP = 10L;
    private static final Map<UUID, Long> NEXT = new HashMap<>();

    private BlockHomieServer() {
    }

    // ------------------------------------------------------------------------------------------------------ the infusion

    @SubscribeEvent
    public static void infuse(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND || !gesture(player)) {
            return;
        }
        // the click is the infusion's, whatever comes of it
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        infuse(player, event.getPos());
    }

    /**
     * 5.4.8 (the owner: "You can do it without anything in your hand ... just shift right click on any block, it'll give it a soul"):
     * the infusion of the block at {@code pos}. With an empty hand in fruit mode the original's fruit keys take the right click before
     * Minecraft sees it (com.hexhaki.fruit.client.FruitKeys: no block click is ever sent), so that click comes as the fruit's own use
     * (server/SoruMoves.barrage), which hands the block in sight here; with anything else in the hand it comes as the block click
     * above. Either way the same checks, the same homie.
     */
    static void infuse(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.m_284548_();
        long now = level.m_46467_();
        Long next = NEXT.get(player.m_20148_());
        if (next != null && now < next && now >= next - GAP) {
            return;
        }
        NEXT.put(player.m_20148_(), now + GAP);
        String no = refusal(player, level, pos, now);
        if (no != null) {
            if (!no.isEmpty()) {
            }
            return;
        }
        player.m_21011_(InteractionHand.MAIN_HAND, true);
    }

    /**
     * 5.4.5 (the owner: "It should just be shift right click on a block, any block, to turn them into a homie. Napoleon shouldn't be even
     * mentioned here ... while in fruit mode, shift right click on a block and it turns them into a homie"): the gesture is a Soul-Soul
     * eater's sneaking right click on a block in fruit mode (server/SoruMoves.out), with an empty hand (5.4.8: the fruit's use,
     * server/SoruMoves.barrage) or anything in it but a block (a block in the hand is placed as ever: building while sneaking stays).
     */
    public static boolean gesture(ServerPlayer player) {
        return player.m_6144_() && !(player.m_21205_().m_41720_() instanceof net.minecraft.world.item.BlockItem) && SoruMoves.out(player);
    }

    /** Why {@code player} cannot infuse the block at {@code pos} ("" for a silent no), or null: done, the homie stands. */
    static String refusal(ServerPlayer player, ServerLevel level, BlockPos pos, long now) {
        if (!player.m_6084_() || player.m_5833_() || Powers.off(player) || FruitServer.inSea(player) || SoruMoves.moving(player)) {
            return "";
        }
        BlockState state = level.m_8055_(pos);
        if (!eligible(level, pos, state)) {
            return "That block can't be given a soul";
        }
        if (!com.hexhaki.piece.soru.SoruRules.affords(SoruMoves.souls(player), BlockHomieRules.SOULS)) {
            return "A Block Homie needs a soul (you have none)";
        }
        if (homies(player, level).size() >= BlockHomieRules.MOST) {
            return "You have " + BlockHomieRules.MOST + " Block Homies already";
        }
        if (pos.m_123342_() <= level.m_141937_() || pos.m_123342_() >= level.m_151558_() - 1 || !level.m_7966_(player, pos)
            || !player.m_36326_()) {
            return "You can't give a soul to a block here";
        }
        BlockEvent.BreakEvent asked = new BlockEvent.BreakEvent(level, pos, state, player);
        MinecraftForge.EVENT_BUS.post(asked);
        if (asked.isCanceled()) {
            return "You can't give a soul to a block here"; // claimed, protected, or not theirs to break
        }
        // it faces the player, squared to the grid; its block kept as it would stand facing south
        Vec3 middle = new Vec3(pos.m_123341_() + 0.5, pos.m_123342_(), pos.m_123343_() + 0.5);
        float yaw = BlockHomieRules.square((float) Math.toDegrees(Math.atan2(-(player.m_20185_() - middle.f_82479_),
            player.m_20189_() - middle.f_82481_)));
        BlockState kept = turned(state, -BlockHomieRules.quarters(yaw));
        BlockHomie homie = PieceEntities.BLOCK_HOMIE.get().m_20615_(level);
        if (homie == null) {
            return "";
        }
        level.m_7731_(pos, Blocks.f_50016_.m_49966_(), 3); // the block leaves the world: the homie holds it now
        homie.m_7678_(middle.f_82479_, middle.f_82480_, middle.f_82481_, yaw, 0.0F);
        homie.m_5616_(yaw);
        homie.f_20883_ = yaw;
        homie.awaken(kept, player.m_20148_(), now, BlockHomieRules.health(state.m_60800_(level, pos)));
        if (!level.m_7967_(homie)) {
            level.m_7731_(pos, state, 3); // never: but if the world will not take it, the block is back as it was
            return "";
        }
        SoruMoves.pay(player, BlockHomieRules.SOULS); // the soul only now, the homie standing
        Vec3 from = player.m_146892_().m_82549_(player.m_20154_().m_82490_(0.9)).m_82520_(0.0, -0.35, 0.0);
        ItoMoves.fx(player, SoruMoves.INFUSE, homie.m_19879_(), middle.m_82520_(0.0, 0.5, 0.0), from, SoruMoves.INFUSE_GIVE, 0, 0,
            BlockHomieRules.INFUSE);
        ItoMoves.sound(player, middle, SoruSounds.TAKEN, 1.0F, 1.25F);
        HomieTalkServer.moment(player, com.hexhaki.piece.soru.HomieTalk.Moment.BLOCK); // 5.4.5
        return null;
    }

    /** Whether the block at {@code pos} may live ({@link BlockHomieRules#eligible}, with the world's own answers). */
    static boolean eligible(ServerLevel level, BlockPos pos, BlockState state) {
        return BlockHomieRules.eligible(state.m_60795_(), !state.m_60819_().m_76178_(), state.m_155947_(), state.m_60800_(level, pos),
            state.m_60838_(level, pos), state.m_60799_() == RenderShape.MODEL, !new ItemStack(state.m_60734_()).m_41619_(),
            Scars.holds(level, pos));
    }

    /** {@code state} turned {@code quarters} quarter turns clockwise (seen from above; negative: the other way). */
    static BlockState turned(BlockState state, int quarters) {
        int q = Math.floorMod(quarters, 4);
        return switch (q) {
            case 1 -> state.m_60717_(Rotation.CLOCKWISE_90);
            case 2 -> state.m_60717_(Rotation.CLOCKWISE_180);
            case 3 -> state.m_60717_(Rotation.COUNTERCLOCKWISE_90);
            default -> state;
        };
    }

    /** {@code player}'s living homies in {@code level} (within 96 blocks: a homie further off is lost and comes back). */
    static List<BlockHomie> homies(ServerPlayer player, ServerLevel level) {
        UUID id = player.m_20148_();
        return level.m_6443_(BlockHomie.class, player.m_20191_().m_82400_(96.0),
            h -> !h.given() && h.m_6084_() && id.equals(h.owner()));
    }

    /** Whether {@code body} is one of {@code player}'s own homies (never a foe of their moves). */
    public static boolean mine(Player player, net.minecraft.world.entity.Entity body) {
        return body instanceof BlockHomie homie && player.m_20148_().equals(homie.owner());
    }

    // ------------------------------------------------------------------------------------------------------ its mind

    public static void tick(BlockHomie homie, ServerLevel level) {
        if (homie.given()) {
            homie.m_146870_();
            return;
        }
        long now = level.m_46467_();
        if (homie.born() == Long.MIN_VALUE) {
            finish(homie, level); // never awakened (a hand-made one): back to its block at once
            return;
        }
        long age = now - homie.born();
        UUID id = homie.owner();
        Player found = id == null ? null : level.m_46003_(id);
        ServerPlayer owner = found instanceof ServerPlayer p && p.m_6084_() && FruitData.owns(p, Fruit.SORU) ? p : null;
        if (owner == null || age >= BlockHomieRules.LIFE) {
            finish(homie, level);
            return;
        }
        if (age == BlockHomieRules.TREMBLE + 3) {
            SoundType sounds = homie.state().m_60827_();
            level.m_6263_(null, homie.m_20185_(), homie.m_20186_(), homie.m_20189_(), sounds.m_56777_(), SoundSource.NEUTRAL,
                sounds.m_56773_(), sounds.m_56774_() * 1.2F);
        }
        if (age < BlockHomieRules.WAKE) {
            hold(homie, homie.m_146908_());
            return;
        }
        if (age >= BlockHomieRules.LIFE - BlockHomieRules.SETTLE) {
            settle(homie, level, age);
            return;
        }
        if (homie.punchAt() != Long.MIN_VALUE && BlockHomieRules.lands(now - homie.punchAt())) {
            land(owner, homie);
        }
        LivingEntity foe = foe(owner, homie, level, now);
        homie.foe(foe);
        double fromOwner = Math.sqrt(homie.m_20280_(owner));
        if (fromOwner > BlockHomieRules.LOST) {
            // left far behind: it is at its owner's side again
            Vec3 f = new Vec3(-Math.sin(Math.toRadians(owner.m_146908_())), 0, Math.cos(Math.toRadians(owner.m_146908_())));
            Vec3 at = owner.m_20182_().m_82549_(new Vec3(-f.f_82481_, 0, f.f_82479_).m_82490_(1.4));
            homie.m_6021_(at.f_82479_, at.f_82480_, at.f_82481_);
            homie.m_21573_().m_26573_();
            return;
        }
        if (foe != null) {
            homie.m_21563_().m_24960_(foe, 30.0F, 30.0F);
            double d = Math.sqrt(foe.m_20280_(homie));
            double reach = BlockHomieRules.REACH + (foe.m_20205_() + homie.m_20205_()) * 0.5;
            if (d > reach) {
                if (now % 5 == 0) {
                    homie.m_21573_().m_5624_(foe, BlockHomieRules.RUN);
                }
                return;
            }
            homie.m_21573_().m_26573_();
            face(homie, foe);
            if (now >= homie.nextPunch()) {
                homie.punchNow(now);
            }
            return;
        }
        if (fromOwner > BlockHomieRules.STRAY) {
            if (now % 10 == 0) {
                homie.m_21573_().m_5624_(owner, BlockHomieRules.RUN); // follows its owner
            }
        } else {
            homie.m_21563_().m_24960_(owner, 10.0F, 30.0F);
            if (now >= homie.nextWander() && homie.m_21573_().m_26571_()) {
                // potters about round its owner
                homie.nextWander(now + 60 + homie.m_217043_().m_188503_(80));
                double angle = homie.m_217043_().m_188500_() * Math.PI * 2;
                double reach = 1.8 + homie.m_217043_().m_188500_() * 2.4;
                homie.m_21573_().m_26519_(owner.m_20185_() + Math.cos(angle) * reach, owner.m_20186_(), owner.m_20189_() + Math.sin(angle) * reach,
                    0.85);
            }
        }
    }

    /** Held still facing {@code yaw} (waking: squared to the grid, as the block it was). */
    static void hold(BlockHomie homie, float yaw) {
        homie.m_21573_().m_26573_();
        homie.m_146922_(yaw);
        homie.m_5616_(yaw);
        homie.f_20883_ = yaw;
        homie.f_20884_ = yaw;
        homie.m_20256_(new Vec3(0.0, homie.m_20184_().f_82480_, 0.0));
    }

    static void face(BlockHomie homie, LivingEntity body) {
        double dx = body.m_20185_() - homie.m_20185_();
        double dz = body.m_20189_() - homie.m_20189_();
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        homie.m_146922_(yaw);
        homie.m_5616_(yaw);
        homie.f_20883_ = yaw;
    }

    /**
     * Who it fights: whoever it fights already while near and alive; else the nearest of the hostile creatures round it, those after its
     * owner or after it, whoever struck its owner lately. Never its owner, their friends, another homie, a soul being taken.
     */
    static LivingEntity foe(ServerPlayer owner, BlockHomie homie, ServerLevel level, long now) {
        LivingEntity foe = homie.foe();
        if (foe != null && (!foe.m_6084_() || foe.m_9236_() != level || foe.m_20280_(homie) > 20.0 * 20.0 || foe == owner
            || foe instanceof BlockHomie || !FruitUtil.foe(owner, foe))) {
            foe = null;
        }
        if (foe != null && now % 20 != 0) {
            return foe;
        }
        SoruMoves.State s = SoruMoves.state(owner);
        LivingEntity best = null;
        double nearest = Double.MAX_VALUE;
        for (LivingEntity body : level.m_6443_(LivingEntity.class, homie.m_20191_().m_82400_(BlockHomieRules.SEEK),
            e -> e != homie && e != owner && e.m_6084_() && !e.m_5833_() && !(e instanceof BlockHomie))) {
            if (!FruitUtil.foe(owner, body) || SoruMoves.taking(s, body)) {
                continue;
            }
            boolean after = ItoMoves.hostile(owner, body) || body instanceof Mob mob && mob.m_5448_() == homie;
            double d = body.m_20280_(homie);
            if (after && d < nearest && homie.m_142582_(body)) {
                nearest = d;
                best = body;
            }
        }
        return best != null && (foe == null || nearest < foe.m_20280_(homie) * 0.6) ? best : foe;
    }

    /** Its fist lands: its block's hardness in the blow, a little knock back, and the foe turns on it. */
    static void land(ServerPlayer owner, BlockHomie homie) {
        LivingEntity foe = homie.foe();
        if (foe == null || !foe.m_6084_()) {
            return;
        }
        double reach = BlockHomieRules.REACH + 0.5 + (foe.m_20205_() + homie.m_20205_()) * 0.5;
        if (foe.m_20280_(homie) > reach * reach) {
            return;
        }
        BlockState state = homie.state();
        float damage = BlockHomieRules.punch(state.m_60800_(homie.m_9236_(), homie.m_20183_()));
        if (foe.m_6469_(homie.m_269291_().m_269333_(homie), damage)) {
            double dx = homie.m_20185_() - foe.m_20185_();
            double dz = homie.m_20189_() - foe.m_20189_();
            double l = Math.sqrt(dx * dx + dz * dz);
            if (l > 1.0E-4) {
                foe.m_147240_(0.35, dx / l, dz / l);
            }
            SoundType sounds = state.m_60827_();
            homie.m_9236_().m_6263_(null, foe.m_20185_(), foe.m_20186_() + foe.m_20206_() * 0.5, foe.m_20189_(), sounds.m_56778_(),
                SoundSource.NEUTRAL, sounds.m_56773_() * 0.9F, sounds.m_56774_() * 0.8F);
            if (foe instanceof Mob mob && mob.m_6084_() && !(mob.m_5448_() instanceof Player)) {
                mob.m_6710_(homie); // it fights back (a creature after a player stays after the player)
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ its end

    /** Its last ticks: it walks into the cell it will be put in, turns square to the grid, and sits down. */
    static void settle(BlockHomie homie, ServerLevel level, long age) {
        if (homie.cell() == null) {
            BlockPos cell = cell(homie, level);
            homie.cell(cell == null ? homie.m_20183_() : cell, BlockHomieRules.square(homie.f_20883_));
        }
        homie.m_21573_().m_26573_();
        BlockPos cell = homie.cell();
        double left = BlockHomieRules.LIFE - age;
        double t = Math.min(1.0, 1.0 / Math.max(1.0, left - BlockHomieRules.SIT + 1.0));
        double x = homie.m_20185_() + (cell.m_123341_() + 0.5 - homie.m_20185_()) * t;
        double z = homie.m_20189_() + (cell.m_123343_() + 0.5 - homie.m_20189_()) * t;
        double y = left <= BlockHomieRules.SIT ? cell.m_123342_() : homie.m_20186_();
        homie.m_6034_(x, y, z);
        hold(homie, BlockHomieRules.turn(homie.f_20883_, homie.squareYaw(), (float) t));
    }

    /** The cell it will be put back in: the one it stands in, else the one over it; null if neither is free. */
    static BlockPos cell(BlockHomie homie, ServerLevel level) {
        BlockPos at = BlockPos.m_274561_(homie.m_20185_(), homie.m_20186_() + 0.5, homie.m_20189_());
        if (free(level, at, homie)) {
            return at;
        }
        BlockPos up = at.m_7918_(0, 1, 0);
        return free(level, up, homie) ? up : null;
    }

    /** Whether a block can be put at {@code pos}: in the world, loaded, air or something a block replaces, no one standing in it. */
    static boolean free(ServerLevel level, BlockPos pos, BlockHomie homie) {
        if (pos.m_123342_() <= level.m_141937_() || pos.m_123342_() >= level.m_151558_() || !level.m_46805_(pos)) {
            return false;
        }
        BlockState there = level.m_8055_(pos);
        if (!there.m_60795_() && !there.m_247087_()) {
            return false;
        }
        AABB box = new AABB(pos.m_123341_() + 0.02, pos.m_123342_() + 0.02, pos.m_123343_() + 0.02, pos.m_123341_() + 0.98,
            pos.m_123342_() + 0.98, pos.m_123343_() + 0.98);
        return level.m_6443_(LivingEntity.class, box, e -> e != homie && e.m_6084_() && !e.m_5833_()).isEmpty();
    }

    /**
     * Its block given back, once (the owner: "Upon expiration or death, return to their original block form, or drop the original block if
     * placement is obstructed. Prevent block duplication"): put in its cell, turned as it faces, if the cell is free and the place allows
     * it (protection asked as its owner, or as itself without one), else dropped as its item where it is. Then it is gone.
     */
    public static void finish(BlockHomie homie, ServerLevel level) {
        if (!homie.give()) {
            return;
        }
        BlockState kept = homie.state();
        Vec3 where = homie.m_20182_();
        if (!kept.m_60795_()) {
            BlockState state = turned(kept, BlockHomieRules.quarters(homie.f_20883_));
            BlockPos cell = homie.cell() != null && free(level, homie.cell(), homie) ? homie.cell() : cell(homie, level);
            boolean put = false;
            if (cell != null) {
                UUID id = homie.owner();
                Player owner = id == null ? null : level.m_46003_(id);
                BlockSnapshot before = BlockSnapshot.create(level.m_46472_(), level, cell);
                if (level.m_7731_(cell, state, 3)) {
                    if (ForgeEventFactory.onBlockPlace(owner != null ? owner : homie, before, Direction.UP)) {
                        level.m_7731_(cell, before.getReplacedBlock(), 3); // the place refused it: as it was, and the block dropped
                    } else {
                        put = true;
                        SoundType sounds = state.m_60827_();
                        level.m_6263_(null, cell.m_123341_() + 0.5, cell.m_123342_() + 0.5, cell.m_123343_() + 0.5, sounds.m_56777_(),
                            SoundSource.BLOCKS, sounds.m_56773_(), sounds.m_56774_() * 0.9F);
                    }
                }
            }
            if (!put) {
                Block.m_49840_(level, BlockPos.m_274561_(where.f_82479_, where.f_82480_ + 0.3, where.f_82481_), new ItemStack(kept.m_60734_()));
            }
        }
        // its soul leaves it, up and away
        PieceNetwork.around(homie, new S2CUoFx(SoruMoves.INFUSE, homie.m_19879_(), homie.m_19879_(), where.f_82479_, where.f_82480_ + 0.5,
            where.f_82481_, 0.0F, 0.0F, 0.0F, SoruMoves.INFUSE_GONE, 0.0F, 0, 0.0F, 14));
        homie.m_146870_();
    }

    /** A player gone: their homies turn back on their own next tick (their owner is not found). Kept here: the infusions' clock. */
    @SubscribeEvent
    public static void left(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        NEXT.remove(event.getEntity().m_20148_());
    }
}
