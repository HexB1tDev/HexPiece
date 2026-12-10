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
 * player's own fighting style. 4.2.6: {@code max} (the top of the player's side, their style mastered), {@code renown <value>} (a
 * pirate's bounty or a marine's honor, in millions), {@code kibble [count]} (the Love Kibble). 4.4.9: {@code will} (the Conqueror's will's
 * questions now), {@code will set <good|strength|king>}, {@code will reset}. 4.5.2:
 * {@code poster} (a pirate's wanted poster now, the seagull with it).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class PieceCommands {
    private PieceCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        register(event.getDispatcher());
        hp(event.getDispatcher());
    }

    /**
     * 5.4.9: the original's own registration (com.hexhaki.command.HakiCommands.register, trampolined here by patch/PiecePatch): its
     * /hexpiece as ever (operators); its /hp is built into HexPiece's ({@link #hp}).
     */
    public static void original(RegisterCommandsEvent event) {
        // 5.5.2 (the owner: "/hp haki on (REMOVED)"): its "haki on|off" gone (Haki is on once a player has set sail: ProfileServer)
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> original = com.hexhaki.command.HakiCommands.root("hexpiece");
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> hexpiece = Commands.m_82127_("hexpiece").requires(OPERATOR);
        com.mojang.brigadier.Command<CommandSourceStack> list = original.getCommand();
        if (list != null) {
            hexpiece.executes(list);
        }
        for (com.mojang.brigadier.tree.CommandNode<CommandSourceStack> node : original.getArguments()) {
            if (!emptied(node)) {
                hexpiece.then(gated(node));
            }
        }
        event.getDispatcher().register(hexpiece);
    }

    /** 5.5.2: the original's commands left out of /hp and /hexpiece (child names under a command): Haki's switch. */
    static final java.util.Map<String, java.util.Set<String>> DROPPED = java.util.Map.of("haki", java.util.Set.of("on", "off"));

    /** Operators (permission level 2), as the original's whole /hp was. */
    static final java.util.function.Predicate<CommandSourceStack> OPERATOR = source -> source.m_6761_(2);

    /**
     * 5.4.9 (the owner: "/hp board (teleports the player to their ship whereever the ship is"): /hp, open to every player for
     * {@code board} (server/ShipBoard); every one of the original's /hp commands under it as before, each closed to all but operators
     * ({@link #gated}: the original closed its whole /hp); {@code ship forget <player>} (operators: a ship stuck in a player's name
     * struck off, server/ShipBerths). /hp alone: the original's list of commands for an operator, the board for anyone else.
     */
    static void hp(CommandDispatcher<CommandSourceStack> dispatcher) {
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> original = com.hexhaki.command.HakiCommands.root("hp");
        com.mojang.brigadier.Command<CommandSourceStack> list = original.getCommand();
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> board = Commands.m_82127_("board")
            .executes(context -> ShipBoard.board(context.getSource().m_81375_()));
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> hp = Commands.m_82127_("hp").executes(context -> {
            if (list != null && context.getSource().m_6761_(2)) {
                return list.run(context);
            }
            context.getSource().m_81375_().m_5661_(Component.m_237113_("/hp board: to your ship, wherever she is"), false);
            return 1;
        });
        for (com.mojang.brigadier.tree.CommandNode<CommandSourceStack> node : original.getArguments()) {
            if ("board".equals(node.getName())) {
                for (com.mojang.brigadier.tree.CommandNode<CommandSourceStack> child : node.getChildren()) {
                    board.then(gated(child)); // the original's "board on|off" (its HUD board) for operators
                }
                continue;
            }
            if (!emptied(node)) {
                hp.then(gated(node));
            }
        }
        hp.then(board);
        // 5.5.7 (the owner's Progression list; their /hp: "strictly basic things that are needed to cheat stats"): operators set a
        // level (points kept where they fit), give XP, and give every point back to spend again
        hp.then(Commands.m_82127_("level").requires(OPERATOR)
            .then(Commands.m_82129_("value", IntegerArgumentType.integer(1, 10_000)).executes(context -> {
                ServerPlayer player = context.getSource().m_81375_();
                ProgressServer.setLevel(player, IntegerArgumentType.getInteger(context, "value"));
                player.m_5661_(Component.m_237113_("Level " + ProgressServer.level(player) + ", " + ProgressServer.free(player)
                    + " skill points free."), false);
                return 1;
            })));
        hp.then(Commands.m_82127_("xp").requires(OPERATOR)
            .then(Commands.m_82129_("value", IntegerArgumentType.integer(1, 100_000_000)).executes(context -> {
                ProgressServer.award(context.getSource().m_81375_(), IntegerArgumentType.getInteger(context, "value"), "/hp xp");
                return 1;
            })));
        hp.then(Commands.m_82127_("respec").requires(OPERATOR).executes(context -> {
            ServerPlayer player = context.getSource().m_81375_();
            ProgressServer.respec(player);
            player.m_5661_(Component.m_237113_("Every skill point given back: " + ProgressServer.free(player) + " to spend."), false);
            return 1;
        }));
        hp.then(Commands.m_82127_("ship").requires(OPERATOR).then(Commands.m_82127_("forget")
            .then(Commands.m_82129_("player", net.minecraft.commands.arguments.EntityArgument.m_91466_())
                .executes(context -> ShipBoard.forget(net.minecraft.commands.arguments.EntityArgument.m_91474_(context, "player"),
                    context.getSource().m_81375_())))));
        // phase 6 (the owner's timed world events): an operator starts one now (by name, or one at random), or ends the one on
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> events = Commands.m_82127_("event").requires(OPERATOR)
            .executes(context -> worldEvent(context, null));
        for (com.hexhaki.piece.event.WorldEvent e : com.hexhaki.piece.event.WorldEvent.values()) {
            events.then(Commands.m_82127_(e.key()).executes(context -> worldEvent(context, e)));
        }
        events.then(Commands.m_82127_("stop").executes(context -> {
            boolean stopped = WorldEvents.stop(context.getSource().m_81375_());
            context.getSource().m_81375_().m_5661_(Component.m_237113_(stopped ? "The event is over." : "No event is on."), false);
            return stopped ? 1 : 0;
        }));
        hp.then(events);
        // the owner's legendary bosses ("it can be triggered with a special command ... /hp kraken"): operators call one up before them
        hp.then(Commands.m_82127_("kraken").requires(OPERATOR).executes(context -> {
            ServerPlayer player = context.getSource().m_81375_();
            boolean up = player.m_9236_() instanceof net.minecraft.server.level.ServerLevel level && BossServer.kraken(level, player, true) != null;
            player.m_5661_(Component.m_237113_(up ? "The Kraken rises." : "No deep water before you for it."), false);
            return up ? 1 : 0;
        }));
        hp.then(Commands.m_82127_("dragon").requires(OPERATOR).executes(context -> {
            ServerPlayer player = context.getSource().m_81375_();
            boolean up = player.m_9236_() instanceof net.minecraft.server.level.ServerLevel level && BossServer.dragon(level, player, true) != null;
            player.m_5661_(Component.m_237113_(up ? "Pyrrhax lands." : "No dry ground before you for it."), false);
            return up ? 1 : 0;
        }));
        dispatcher.register(hp);
    }

    /** A copy of {@code node} (its command, its children) closed to all but operators, as well as to whom it was closed before. */
    /** 5.5.2: a command with nothing left once its dropped children go (the original's "haki", all on|off): left out whole. */
    static boolean emptied(com.mojang.brigadier.tree.CommandNode<CommandSourceStack> node) {
        java.util.Set<String> dropped = DROPPED.get(node.getName());
        if (dropped == null || node.getCommand() != null) {
            return false;
        }
        for (com.mojang.brigadier.tree.CommandNode<CommandSourceStack> child : node.getChildren()) {
            if (!dropped.contains(child.getName())) {
                return false;
            }
        }
        return true;
    }

    static com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> gated(com.mojang.brigadier.tree.CommandNode<CommandSourceStack> node) {
        com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> copy = node.createBuilder();
        java.util.function.Predicate<CommandSourceStack> own = node.getRequirement();
        copy.requires(own == null ? OPERATOR : OPERATOR.and(own));
        java.util.Set<String> dropped = DROPPED.getOrDefault(node.getName(), java.util.Set.of());
        for (com.mojang.brigadier.tree.CommandNode<CommandSourceStack> child : node.getChildren()) {
            if (!dropped.contains(child.getName())) {
                copy.then(child);
            }
        }
        return copy;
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
                // 5.1.2: a shipwright who stays where they are put: their yard (the pack's prompt: "a placement mechanism for server operators")
                .then(Commands.m_82127_("shipwright").executes(PieceCommands::shipwright))
                // 5.4.7: a cook who stays where they are put: the day's menu of the owner's seafood and the cookbook
                .then(Commands.m_82127_("cook").executes(PieceCommands::cook))
                // 4.2.4: the Lord of the Coast in the water before the player (one at a time: it takes the place of any about); 5.4.6:
                // the Sea Cow, the Sea Lion, the Sea Zebra likewise
                .then(Commands.m_82127_("lordofthecoast").executes(context -> beast(context, com.hexhaki.piece.beast.BeastKind.LORD)))
                .then(Commands.m_82127_("sea_cow").executes(context -> beast(context, com.hexhaki.piece.beast.BeastKind.SEA_COW)))
                .then(Commands.m_82127_("sea_lion").executes(context -> beast(context, com.hexhaki.piece.beast.BeastKind.SEA_LION)))
                .then(Commands.m_82127_("sea_zebra").executes(context -> beast(context, com.hexhaki.piece.beast.BeastKind.SEA_ZEBRA))))
            // 5.3.8: one of the sea's own ships out ahead of the player (her side, and her size or a random one by the sea's odds)
            .then(Commands.m_82127_("seaship")
                .then(Commands.m_82127_("pirate").executes(context -> seaShip(context, true, 0))
                    .then(Commands.m_82129_("tier", IntegerArgumentType.integer(1, 3))
                        .executes(context -> seaShip(context, true, IntegerArgumentType.getInteger(context, "tier")))))
                .then(Commands.m_82127_("marine").executes(context -> seaShip(context, false, 0))
                    .then(Commands.m_82129_("tier", IntegerArgumentType.integer(1, 3))
                        .executes(context -> seaShip(context, false, IntegerArgumentType.getInteger(context, "tier"))))))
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
                    .executes(context -> mastery(context, IntegerArgumentType.getInteger(context, "value"))))))
            // 4.4.9: the Conqueror's will, to test it: the questions now (the will cleared), a will given, the will cleared
            .then(Commands.m_82127_("will").executes(PieceCommands::willAsk)
                .then(Commands.m_82127_("set")
                    .then(Commands.m_82127_("good").executes(context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.GOOD)))
                    .then(Commands.m_82127_("strength").executes(context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.STRENGTH)))
                    .then(Commands.m_82127_("king").executes(context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.KING))))
                .then(Commands.m_82127_("reset").executes(PieceCommands::willReset)))
            // 4.2.6 (the owner: "a command for becoming like max level or max like bounty, like to become king of the pirates"): the
            // top of the player's side (King of the Pirates, Fleet Admiral) and their style mastered; any standing to test the ranks by
            .then(Commands.m_82127_("max").executes(PieceCommands::max))
            // 4.5.2: a pirate's wanted poster published now, the seagull with it (to test it without waiting five days)
            .then(Commands.m_82127_("poster").executes(PieceCommands::poster))
            // 4.6.4 (the owner: "he is not spawnable by any means unless it's a command with his ID, which is just hex piece shanks")
            .then(Commands.m_82127_("shanks").executes(PieceCommands::shanks))
            .then(Commands.m_82127_("renown").then(Commands.m_82129_("value", IntegerArgumentType.integer(0, 1_000_000))
                .executes(context -> renown(context, IntegerArgumentType.getInteger(context, "value")))))
            // 4.3.0: an island event put on before the player
            .then(Commands.m_82127_("event")
                .then(Commands.m_82127_("ambush").executes(context -> event(context, com.hexhaki.piece.world.IslandEvents.Kind.AMBUSH)))
                .then(Commands.m_82127_("rivals").executes(context -> event(context, com.hexhaki.piece.world.IslandEvents.Kind.RIVALS)))
                .then(Commands.m_82127_("mugging").executes(context -> event(context, com.hexhaki.piece.world.IslandEvents.Kind.MUGGING)))
                .then(Commands.m_82127_("chase").executes(context -> event(context, com.hexhaki.piece.world.IslandEvents.Kind.CHASE))))
            // 4.2.9: the wanted stars on the island the player is on (0 clears every island)
            .then(Commands.m_82127_("wanted").then(Commands.m_82129_("stars", IntegerArgumentType.integer(0, com.hexhaki.piece.wanted.WantedRules.STARS))
                .executes(context -> wanted(context, IntegerArgumentType.getInteger(context, "stars")))))
            // 5.4.4: one of each devil fruit in the world: where each is (treasure/FruitLedger), and one freed by hand if ever stuck
            .then(fruits())
            // 4.2.6: the Love Kibble (family/KibbleRules: admin only, never dropped anywhere)
            .then(Commands.m_82127_("kibble").executes(context -> kibble(context, 1))
                .then(Commands.m_82129_("count", IntegerArgumentType.integer(1, com.hexhaki.piece.family.KibbleRules.STACK))
                    .executes(context -> kibble(context, IntegerArgumentType.getInteger(context, "count"))))));
    }

    /** 4.4.9: {@code /hexpiece will}: the will cleared and the questions asked now (awakened or not). */
    static int willAsk(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        if (!WillServer.open(player)) {
            player.m_5661_(Component.m_237113_("While the Itsumade is yours, its will rules yours: no questions."), false);
            return 0;
        }
        return 1;
    }

    /** 4.4.9: {@code /hexpiece will set <good|strength|king>}: that will, without the questions. */
    static int willSet(CommandContext<CommandSourceStack> context, com.hexhaki.piece.haki.ConquerorWill will) throws CommandSyntaxException {
        WillServer.force(context.getSource().m_81375_(), will);
        return 1;
    }

    /** 4.4.9: {@code /hexpiece will reset}: no will (the questions come again once the Conqueror's Haki has awakened). */
    static int willReset(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        WillServer.reset(player);
        player.m_5661_(Component.m_237113_("Your Conqueror's will is cleared: the questions come again once your Conqueror's Haki has "
            + "awakened."), false);
        return 1;
    }

    /** 4.5.2: {@code /hexpiece poster}: a pirate's poster now (their bounty published, the seagull bringing it). */
    static int poster(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        if (ProfileServer.of(player).faction() != Faction.PIRATE) {
            player.m_5661_(Component.m_237113_("Only pirates have wanted posters."), false);
            return 0;
        }
        BountyPosters.post(player);
        return 1;
    }

    /** 4.6.4: {@code /hexpiece shanks}: Shanks (npc/Shanks) a few blocks before the player, Gryphon at his side, never despawning. */
    static int shanks(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        com.hexhaki.piece.npc.Shanks shanks = com.hexhaki.piece.PieceEntities.SHANKS.get().m_20615_(player.m_284548_());
        if (shanks == null) {
            return 0;
        }
        double yaw = Math.toRadians(player.m_146908_());
        double x = player.m_20185_() - Math.sin(yaw) * 4.0;
        double z = player.m_20189_() + Math.cos(yaw) * 4.0;
        shanks.m_7678_(x, player.m_20186_(), z, player.m_146908_() + 180.0F, 0.0F);
        shanks.setup(com.hexhaki.piece.npc.Shanks.LOOK, com.hexhaki.piece.style.FightingStyle.SWORDSMAN, com.hexhaki.piece.sword.Katana.GRYPHON,
            com.hexhaki.piece.npc.Shanks.RANK);
        // (his name, the Emperor's tag before it: npc/Shanks.setup)
        shanks.getPersistentData().m_128379_("HexPieceStays", true);
        player.m_284548_().m_7967_(shanks);
        return 1;
    }

    /** 4.2.6: {@code /hexpiece max}: the top of the player's side (King of the Pirates, Fleet Admiral) and their own style mastered. */
    static int max(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        com.hexhaki.piece.PieceProfile profile = ProfileServer.of(player);
        if (!profile.faction().choice()) {
            player.m_5661_(Component.m_237113_("No flag chosen yet: choose pirate or marine first (/hexpiece reset)."), false);
            return 0;
        }
        ProfileServer.setRenown(player, com.hexhaki.piece.PieceRules.top(profile.faction()));
        if (profile.style().choice()) {
            ProfileServer.setMastery(player, profile.style(), com.hexhaki.piece.PieceRules.MAX_MASTERY);
            player.m_5661_(Component.m_237113_(profile.style().display() + " mastered."), false);
        }
        return 1;
    }

    /** 4.2.6: {@code /hexpiece renown <value>}: a pirate's bounty, a marine's honor (4.5.1), in millions. */
    static int renown(CommandContext<CommandSourceStack> context, int value) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        Faction side = ProfileServer.of(player).faction();
        if (!side.choice()) {
            player.m_5661_(Component.m_237113_("No flag chosen yet: choose pirate or marine first (/hexpiece reset)."), false);
            return 0;
        }
        ProfileServer.setRenown(player, value * 1_000_000L);
        return 1;
    }

    /** 4.3.0: {@code /hexpiece event <kind>}: that island event, in the player's sight. */
    static int event(CommandContext<CommandSourceStack> context, com.hexhaki.piece.world.IslandEvents.Kind kind) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        boolean staged = IslandEventServer.stage(level, player, kind, level.m_46467_());
        player.m_5661_(Component.m_237113_(staged ? kind.what + ", ahead of you." : "No room for it there: try on open ground."), false);
        return staged ? 1 : 0;
    }

    /** 5.4.4: {@code /hexpiece fruits} (the world's fruits, where each is) and {@code /hexpiece fruits free <fruit>}. */
    static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> fruits() {
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> free = Commands.m_82127_("free");
        for (String key : com.hexhaki.piece.treasure.FruitLedger.keys()) {
            free.then(Commands.m_82127_(key.toLowerCase(java.util.Locale.ROOT)).executes(context -> fruitFree(context, key)));
        }
        return Commands.m_82127_("fruits").executes(PieceCommands::fruitList).then(free);
    }

    static int fruitList(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        com.hexhaki.piece.treasure.FruitLedger ledger = TreasureServer.ledger(level);
        int out = 0;
        for (String key : com.hexhaki.piece.treasure.FruitLedger.keys()) {
            com.hexhaki.piece.treasure.FruitLedger.Entry e = ledger.entry(key);
            String where = switch (e.state()) {
                case com.hexhaki.piece.treasure.FruitLedger.MAPPED -> "§eburied§7 at " + e.x() + ", " + e.z() + (e.placed() ? "" : " (its chest not yet put in)");
                case com.hexhaki.piece.treasure.FruitLedger.ITEM -> "§6dug up§7: an item, somewhere";
                case com.hexhaki.piece.treasure.FruitLedger.EATEN -> "§ceaten§7 by " + eaterName(level, e.eater());
                default -> "§afree";
            };
            player.m_5661_(Component.m_237113_("§7" + key.toLowerCase(java.util.Locale.ROOT) + ": " + where), false);
            out++;
        }
        return out;
    }

    static String eaterName(ServerLevel level, java.util.UUID id) {
        net.minecraft.world.entity.player.Player p = id == null ? null : level.m_46003_(id);
        return p != null ? p.m_36316_().getName() : "a player not here (" + id + ")";
    }

    static int fruitFree(CommandContext<CommandSourceStack> context, String key) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        boolean freed = TreasureServer.ledger(level).forget(key);
        player.m_5661_(Component.m_237113_(freed ? "§7" + key.toLowerCase(java.util.Locale.ROOT) + " is free again: a new map may lead to it."
            : "§7" + key.toLowerCase(java.util.Locale.ROOT) + " was already free."), false);
        return freed ? 1 : 0;
    }

    /** 4.2.9: {@code /hexpiece wanted <0..5>}: the player's wanted stars on the island they are on (0: every island cleared). */
    static int wanted(CommandContext<CommandSourceStack> context, int stars) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        WantedServer.set(player, stars);
        player.m_5661_(Component.m_237113_(stars <= 0 ? "No longer wanted anywhere." : "Wanted here: " + stars + " star" + (stars == 1 ? "" : "s")
            + ". The Marines are coming."), false);
        return 1;
    }

    /** 4.2.6: {@code /hexpiece kibble [count]}: Love Kibbles into the player's inventory. */
    static int kibble(CommandContext<CommandSourceStack> context, int count) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(com.hexhaki.piece.PieceItems.LOVE_KIBBLE.get(), count);
        boolean given = player.m_150109_().m_36054_(stack);
        player.m_5661_(Component.m_237113_(given ? count + " " + com.hexhaki.piece.family.KibbleRules.NAME + (count == 1 ? "" : "s")
            + ". Right-click one of the sea's people with it." : "No room in your inventory."), false);
        return given ? 1 : 0;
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

    /** /hp event [name]: one started at once round the operator (its countdown skipped). */
    static int worldEvent(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context,
        com.hexhaki.piece.event.WorldEvent e) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        boolean on = WorldEvents.start(player, e);
        player.m_5661_(Component.m_237113_(on ? "The event has begun." : "No place for that event here (try nearer an island, or at sea)."), false);
        return on ? 1 : 0;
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

    /** 5.1.2: a shipwright before the player (they stay): their counter sells starters, launched at the nearest open water. */
    static int shipwright(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        double yaw = Math.toRadians(player.m_146908_());
        com.hexhaki.piece.npc.Civilian made = CivilianSpawner.place(level, player.m_20185_() - Math.sin(yaw) * 3.0,
            player.m_20189_() + Math.cos(yaw) * 3.0, com.hexhaki.piece.npc.CivilianRules.lookOf(com.hexhaki.piece.npc.SeaTalk.Trade.SHIPWRIGHT),
            true);
        player.m_5661_(Component.m_237113_(made != null ? "A shipwright stands before you: talk to them about ships. Their berth is the nearest"
            + " open water within " + com.hexhaki.piece.fleet.Shipyard.BERTH_RANGE + " blocks." : "No room to stand one there."), false);
        return made != null ? 1 : 0;
    }

    /** 5.4.7: a cook before the player (they stay): their menu sells the day's seafood and the cookbook for emeralds. */
    static int cook(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        double yaw = Math.toRadians(player.m_146908_());
        com.hexhaki.piece.npc.Civilian made = CivilianSpawner.place(level, player.m_20185_() - Math.sin(yaw) * 3.0,
            player.m_20189_() + Math.cos(yaw) * 3.0, com.hexhaki.piece.npc.CivilianRules.lookOf(com.hexhaki.piece.npc.SeaTalk.Trade.COOK)
                + level.m_213780_().m_188503_(2),
            true);
        player.m_5661_(Component.m_237113_(made != null ? "A cook stands before you: ask them what's cooking." : "No room to stand one there."),
            false);
        return made != null ? 1 : 0;
    }

    /** 4.2.4: the Lord of the Coast in deep water before the player; 5.4.6: any of the giant sea beasts. */
    static int beast(CommandContext<CommandSourceStack> context, com.hexhaki.piece.beast.BeastKind kind) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        com.hexhaki.piece.npc.SeaBeast made = SeaBeastServer.summon(player, kind);
        String name = kind == com.hexhaki.piece.beast.BeastKind.LORD ? "The Lord of the Coast" : kind == com.hexhaki.piece.beast.BeastKind.SEA_COW
            ? "A Sea Cow" : kind == com.hexhaki.piece.beast.BeastKind.SEA_LION ? "A Sea Lion" : "A Sea Zebra";
        player.m_5661_(Component.m_237113_(made != null ? name + " stirs in the water before you." : "No deep water ahead (12 blocks or "
            + "more under the surface, up to 100 blocks before you)."), false);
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

    /** 5.3.8: one of the sea's own ships (server/SeaShipsServer) out on open water ahead of the player, tier 0 by the sea's odds. */
    static int seaShip(CommandContext<CommandSourceStack> context, boolean pirate, int tier) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        com.hexhaki.piece.fleet.FleetShip ship = SeaShipsServer.ahead(level, player, pirate, tier);
        player.m_5661_(Component.m_237113_(ship == null ? "No open sea ahead deep and wide enough for her: look out over open water."
            : "The " + ship.name + " (" + ship.type.name + ") is out ahead, " + Math.round(Math.hypot(ship.frame.x - player.m_20185_(), ship.frame.z - player.m_20189_())) + " blocks off."), false);
        return ship == null ? 0 : 1;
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
