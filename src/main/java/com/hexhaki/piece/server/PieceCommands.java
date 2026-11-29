package com.hexhaki.piece.server;

import com.hexhaki.piece.Alignment;
import com.hexhaki.piece.Faction;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.style.FightingStyle;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.1: /hexpiece (operators): {@code reset} lets the player choose gender, flag and style again on the start menu;
 * {@code spawn pirate|marine [rank]} stands a fighter (0 grunt, 1 officer, 2 captain) where they are, who stays;
 * {@code patrol pirate|marine} sends a patrol nearby; 2.4.6: {@code alignment [value]} shows or sets the player's alignment
 * ({@link Alignment}: -100 pure evil, 0 neutral, 100 pure good); 3.4.8: {@code style mastery [0..1000]} shows or sets the mastery of the
 * player's own fighting style.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class PieceCommands {
    private PieceCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.m_82127_("hexpiece").requires(source -> source.m_6761_(2))
            .then(Commands.m_82127_("reset").executes(PieceCommands::reset))
            .then(Commands.m_82127_("spawn")
                .then(Commands.m_82127_("pirate").executes(context -> spawn(context, Faction.PIRATE, 0))
                    .then(Commands.m_82129_("rank", IntegerArgumentType.integer(0, 2))
                        .executes(context -> spawn(context, Faction.PIRATE, IntegerArgumentType.getInteger(context, "rank")))))
                .then(Commands.m_82127_("marine").executes(context -> spawn(context, Faction.MARINE, 0))
                    .then(Commands.m_82129_("rank", IntegerArgumentType.integer(0, 2))
                        .executes(context -> spawn(context, Faction.MARINE, IntegerArgumentType.getInteger(context, "rank")))))
                // 4.1.9: a townsperson (CivilianSpawner.place), to talk with
                .then(Commands.m_82127_("civilian").executes(PieceCommands::civilian))
                // 4.2.4: the Lord of the Coast in the water before the player (one at a time: it takes the place of any about)
                .then(Commands.m_82127_("lordofthecoast").executes(PieceCommands::lord)))
            // 4.2.0: testing a family: a pregnancy brought to its last seconds, children a day older, a player free again
            .then(Commands.m_82127_("family")
                .then(Commands.m_82127_("hurry").executes(PieceCommands::familyHurry))
                .then(Commands.m_82127_("grow").executes(PieceCommands::familyGrow))
                .then(Commands.m_82127_("reset").executes(PieceCommands::familyReset)))
            .then(Commands.m_82127_("patrol")
                .then(Commands.m_82127_("pirate").executes(context -> patrol(context, Faction.PIRATE)))
                .then(Commands.m_82127_("marine").executes(context -> patrol(context, Faction.MARINE))))
            // 2.4.6 (the owner: "a command to set your alignment, 100 is pure good, 0 is neutal, -100 pure evil")
            .then(Commands.m_82127_("alignment").executes(PieceCommands::alignment)
                .then(Commands.m_82129_("value", IntegerArgumentType.integer(Alignment.MIN, Alignment.MAX))
                    .executes(context -> alignment(context, IntegerArgumentType.getInteger(context, "value")))))
            // 3.4.8 (the owner: "a mastery command for the styles so I can test the moves ... hex piece space style space mastery space
            // then the number"): the player's own fighting style's mastery
            .then(Commands.m_82127_("style").then(Commands.m_82127_("mastery").executes(PieceCommands::mastery)
                .then(Commands.m_82129_("value", IntegerArgumentType.integer(0, com.hexhaki.piece.PieceRules.MAX_MASTERY))
                    .executes(context -> mastery(context, IntegerArgumentType.getInteger(context, "value")))))));
    }

    /** 2.4.6: {@code /hexpiece alignment}: says where the player stands. */
    static int alignment(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        int value = ProfileServer.of(player).alignment();
        player.m_5661_(Component.m_237113_("Alignment: " + Alignment.label(value) + " (" + value + ")"), false);
        return 1;
    }

    /** 2.4.6: {@code /hexpiece alignment <-100..100>}: sets it (-100 pure evil, 0 neutral, 100 pure good). */
    static int alignment(CommandContext<CommandSourceStack> context, int value) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        int set = ProfileServer.setAlignment(player, value);
        String sound = Alignment.evil(set) ? " Your full-charge Conqueror's Haki now has the evil voice and roar."
            : Alignment.good(set) ? " (Good's own Conqueror sounds are to come.)" : "";
        player.m_5661_(Component.m_237113_("Alignment set: " + Alignment.label(set) + " (" + set + ")." + sound), false);
        return 1;
    }

    /** 3.4.8: {@code /hexpiece style mastery}: says the player's style and its mastery. */
    static int mastery(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        com.hexhaki.piece.PieceProfile profile = ProfileServer.of(player);
        if (!profile.style().choice()) {
            player.m_5661_(Component.m_237113_("No fighting style chosen yet."), false);
            return 0;
        }
        player.m_5661_(Component.m_237113_(profile.style().display() + " mastery: " + profile.mastery(profile.style()) + " / "
            + com.hexhaki.piece.PieceRules.MAX_MASTERY), false);
        return 1;
    }

    /** 3.4.8: {@code /hexpiece style mastery <0..1000>}: sets the player's own style's mastery (every move it opens announced). */
    static int mastery(CommandContext<CommandSourceStack> context, int value) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        FightingStyle style = ProfileServer.of(player).style();
        if (!style.choice()) {
            player.m_5661_(Component.m_237113_("No fighting style chosen yet: choose one first (/hexpiece reset)."), false);
            return 0;
        }
        int set = ProfileServer.setMastery(player, style, value);
        player.m_5661_(Component.m_237113_(style.display() + " mastery set to " + set + "."), false);
        return 1;
    }

    static int reset(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        ProfileServer.reset(player);
        player.m_5661_(Component.m_237113_("Choose again: the start menu is open."), false);
        return 1;
    }

    static int spawn(CommandContext<CommandSourceStack> context, Faction side, int rank) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        FightingStyle[] styles = SeaRules.styles(side);
        int look = SeaRules.look(rank, level.m_213780_().m_188503_(16));
        double ahead = 3.0;
        double yaw = Math.toRadians(player.m_146908_());
        boolean made = SeaSpawner.place(level, side, player.m_20185_() - Math.sin(yaw) * ahead, player.m_20189_() + Math.cos(yaw) * ahead, look,
            styles[level.m_213780_().m_188503_(styles.length)], true) != null;
        player.m_5661_(Component.m_237113_(made ? SeaRules.title(side, rank) + " stands before you." : "No room to stand one there."), false);
        return made ? 1 : 0;
    }

    /** 4.1.9: a townsperson before the player (it stays). */
    static int civilian(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        double yaw = Math.toRadians(player.m_146908_());
        com.hexhaki.piece.npc.Civilian made = CivilianSpawner.place(level, player.m_20185_() - Math.sin(yaw) * 3.0,
            player.m_20189_() + Math.cos(yaw) * 3.0, level.m_213780_().m_188503_(com.hexhaki.piece.npc.CivilianRules.LOOKS.length), true);
        player.m_5661_(Component.m_237113_(made != null ? "A townsperson stands before you. Right-click to talk." : "No room to stand one there."),
            false);
        return made != null ? 1 : 0;
    }

    /** 4.2.4: the Lord of the Coast in deep water before the player. */
    static int lord(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        com.hexhaki.piece.npc.LordOfTheCoast made = LordServer.summon(player);
        player.m_5661_(Component.m_237113_(made != null ? "The Lord of the Coast rises in the water before you." : "No deep water ahead (14 blocks or "
            + "more under the surface, 30 to 90 blocks before you)."), false);
        return made != null ? 1 : 0;
    }

    /** 4.2.0: the player's pregnancy and their partner's (near them) brought to five seconds before the birth. */
    static int familyHurry(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        int hurried = FamilyServer.hurry(player, 100L);
        player.m_5661_(Component.m_237113_(hurried > 0 ? "The baby is coming any moment now." : "No one in your family is expecting."), false);
        return hurried;
    }

    /** 4.2.0: the player's children near them a day older. */
    static int familyGrow(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        int grown = FamilyServer.grow(player, 1.0);
        player.m_5661_(Component.m_237113_(grown > 0 ? grown + (grown == 1 ? " child is" : " children are") + " a day older."
            : "None of your children are near you."), false);
        return grown;
    }

    /** 4.2.0: the player free again: no partner, nothing carried. */
    static int familyReset(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        FamilyServer.reset(player);
        player.m_5661_(Component.m_237113_("Your family ties are cleared."), false);
        return 1;
    }

    static int patrol(CommandContext<CommandSourceStack> context, Faction side) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        double yaw = Math.toRadians(player.m_146908_());
        int placed = SeaSpawner.patrol(level, side, player.m_20185_() - Math.sin(yaw) * 12, player.m_20189_() + Math.cos(yaw) * 12,
            SeaRules.patrol(level.m_213780_().m_188500_(), 1.0), level.m_213780_());
        player.m_5661_(Component.m_237113_(placed + " " + (side == Faction.MARINE ? "marines" : "pirates") + " on patrol ahead."), false);
        return placed;
    }
}
