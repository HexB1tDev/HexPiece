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

import com.hexhaki.piece.Faction;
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
 * HexPiece's one command, /hp. Every player has {@code board} (to their ship, server/ShipBoard); everything else is an operator's, and a
 * player's name at a line's end runs it for them, from the server's console too:
 * <ul>
 * <li>{@code op [on|off]}: everything unlocked as if it always had been, and back again ({@link OpMode});</li>
 * <li>{@code stats}: all a player has, menu by menu ({@link StatsSheet}); {@code stats all|<name> <0-100>} the points, {@code stats blade
 * <0-10>} the held blade's mastery, {@code stats reset} every point given back; {@code level}, {@code xp}, {@code unlock [power]};</li>
 * <li>{@code fruit}: {@code give} (only one the world has free: one of each a world), {@code remove}, {@code list}, {@code free},
 * {@code awaken} and {@code rest} (the Nika fruit's); {@code will} (the questions, one given, none);</li>
 * <li>{@code bounty <millions>|max} {@code heat <0-100>}, {@code warship}, {@code shell}, {@code hexes <amount>}, {@code reset} (the start
 * menu);</li>
 * <li>the world: {@code boss <name>}, {@code event [name|stop]}, {@code island claim|free}, {@code ship forget}.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class PieceCommands {
    private PieceCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        hp(event.getDispatcher());
    }

    /**
     * The original's own registration (com.hexhaki.command.HakiCommands.register, trampolined here by patch/PiecePatch): nothing. Its
     * /hexpiece and /hp are gone; the few of its commands kept are under HexPiece's ({@link #hp}).
     */
    public static void original(RegisterCommandsEvent event) {
        // (/hp is HexPiece's own)
    }

    /** The original's command kept under /hp, with the children left out of it: the fruit's removal. */
    static final java.util.Map<String, java.util.Set<String>> KEPT = java.util.Map.of("fruit",
        java.util.Set.of("on", "off", "give", "mastery", "respec", "status"));

    /** Operators (permission level 2), as the original's whole /hp was. */
    static final java.util.function.Predicate<CommandSourceStack> OPERATOR = source -> source.m_6761_(2);

    static void hp(CommandDispatcher<CommandSourceStack> dispatcher) {
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> hp = Commands.m_82127_("hp").executes(PieceCommands::help);
        hp.then(Commands.m_82127_("board").executes(context -> ShipBoard.board(context.getSource().m_81375_())));
        java.util.Map<String, com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?>> kept = new java.util.HashMap<>();
        for (com.mojang.brigadier.tree.CommandNode<CommandSourceStack> node : com.hexhaki.command.HakiCommands.root("hp").getArguments()) {
            java.util.Set<String> dropped = KEPT.get(node.getName());
            if (dropped != null) {
                kept.put(node.getName(), gated(node, dropped));
            }
        }
        hp.then(Commands.m_82127_("op").requires(OPERATOR).executes(context -> op(context, null))
            .then(anyone(Commands.m_82127_("on"), context -> op(context, true)))
            .then(anyone(Commands.m_82127_("off"), context -> op(context, false)))
            .then(anyone(Commands.m_82127_("solve"), PieceCommands::solve))
            .then(ofPlayer(context -> op(context, null))));
        hp.then(Commands.m_82127_("level").requires(OPERATOR)
            .then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(1, 10_000)), context -> {
                ServerPlayer player = who(context);
                if (full(context, player)) {
                    return 0;
                }
                ProgressServer.setLevel(player, IntegerArgumentType.getInteger(context, "value"));
                say(context, player, "Level " + ProgressServer.level(player) + ", " + ProgressServer.free(player) + " skill points free.");
                return 1;
            })));
        // the Hexes in the purse set to an amount (server/HexServer)
        hp.then(Commands.m_82127_("hexes").requires(OPERATOR)
            .then(anyone(Commands.m_82129_("amount", IntegerArgumentType.integer(0, 1_000_000_000)), context -> {
                ServerPlayer player = who(context);
                HexServer.set(player, IntegerArgumentType.getInteger(context, "amount"));
                say(context, player, com.hexhaki.piece.hexes.HexRules.say(HexServer.purse(player)) + " in the purse.");
                return 1;
            })));
        // the island stood on made the player's own, or no one's again (server/Realm)
        hp.then(Commands.m_82127_("island").requires(OPERATOR)
            .then(anyone(Commands.m_82127_("claim"), context -> {
                ServerPlayer player = who(context);
                boolean done = Realm.claim(player);
                say(context, player, done ? "The island is " + player.m_36316_().getName() + "'s." : "No island here.");
                return done ? 1 : 0;
            }))
            .then(anyone(Commands.m_82127_("free"), context -> {
                ServerPlayer player = who(context);
                boolean done = Realm.free(player);
                say(context, player, done ? "The island is no one's again." : "This island is no one's.");
                return done ? 1 : 0;
            })));
        hp.then(Commands.m_82127_("xp").requires(OPERATOR)
            .then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(1, 100_000_000)), context -> {
                ServerPlayer player = who(context);
                if (full(context, player)) {
                    return 0;
                }
                ProgressServer.award(player, IntegerArgumentType.getInteger(context, "value"), "/hp xp");
                if (named(context)) {
                    say(context, player, "level " + ProgressServer.level(player) + " after the XP.");
                }
                return 1;
            })));
        // the points in the masteries and the Haki, 0 to 100: /hp stats all <n> sets every one at once, /hp stats
        // <attribute> <n> one (a Haki past 100: its Legend ranks); /hp stats <n> stays as the short form of "all"; /hp stats alone lists them
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> stats = Commands.m_82127_("stats").requires(OPERATOR);
        stats.then(Commands.m_82127_("all").then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(0, 100)),
            context -> stats(context, null, IntegerArgumentType.getInteger(context, "value")))));
        stats.then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(0, 100)),
            context -> stats(context, null, IntegerArgumentType.getInteger(context, "value"))));
        for (com.hexhaki.piece.progress.Attribute a : com.hexhaki.piece.progress.Attribute.values()) {
            stats.then(Commands.m_82127_(a.name().toLowerCase(java.util.Locale.ROOT))
                .then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(0, a.haki() ? ProgressServer.MOST : 100)),
                    context -> stats(context, a, IntegerArgumentType.getInteger(context, "value")))));
        }
        // the held blade's own mastery set to a level (server/BladeServer), every point given back
        stats.then(Commands.m_82127_("blade")
            .then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(0, com.hexhaki.piece.sword.BladeMastery.MAX)), context -> {
                ServerPlayer player = who(context);
                com.hexhaki.piece.sword.Katana blade = com.hexhaki.piece.sword.KatanaItem.of(player.m_21205_());
                if (blade == null) {
                    say(context, player, "No blade in the main hand.");
                    return 0;
                }
                if (full(context, player)) {
                    return 0;
                }
                BladeServer.set(player, blade, IntegerArgumentType.getInteger(context, "value"));
                say(context, player, blade.display() + " mastery " + BladeServer.level(player, blade) + ".");
                return 1;
            })));
        stats.then(anyone(Commands.m_82127_("reset"), context -> {
            ServerPlayer player = who(context);
            if (full(context, player)) {
                return 0;
            }
            ProgressServer.respec(player);
            say(context, player, "Every skill point given back: " + ProgressServer.free(player) + " to spend.");
            return 1;
        }));
        hp.then(anyone(stats, PieceCommands::statsSay)); // the player after the values: a number is a value first, never a name
        // a Haki's Legend rank: /hp legend armament 50, or all 50; /hp legend alone says them
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> legend = Commands.m_82127_("legend").requires(OPERATOR);
        legend.then(ranked("all", null)).then(ranked("observation", com.hexhaki.piece.progress.Attribute.VISUAL));
        for (com.hexhaki.piece.progress.Attribute a : com.hexhaki.piece.progress.Attribute.HAKI) {
            legend.then(ranked(a.name().toLowerCase(java.util.Locale.ROOT), a));
        }
        hp.then(anyone(legend, PieceCommands::legendSay));
        // a Haki power's quest chain done (phase 4): the one way to open one without its quests
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> unlock = anyone(Commands.m_82127_("unlock").requires(OPERATOR),
            context -> hakiUnlock(context, null));
        for (String power : HAKI_POWERS) {
            unlock.then(anyone(Commands.m_82127_(power), context -> hakiUnlock(context, power)));
        }
        hp.then(unlock);
        // the fruit: given only while the world has it free (ONE OF EACH DEVIL FRUIT PER WORLD), the original's mastery, respec, removal
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> give = Commands.m_82127_("give");
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> free = Commands.m_82127_("free");
        for (String key : com.hexhaki.piece.treasure.FruitLedger.keys()) {
            String name = key.toLowerCase(java.util.Locale.ROOT);
            give.then(anyone(Commands.m_82127_(name), context -> fruitGive(context, key)));
            free.then(Commands.m_82127_(name).executes(context -> fruitFree(context, key)));
        }
        hp.then(kept.getOrDefault("fruit", Commands.m_82127_("fruit").requires(OPERATOR)).then(give)
            .then(Commands.m_82127_("list").executes(PieceCommands::fruitList)).then(free)
            .then(anyone(Commands.m_82127_("awaken"), PieceCommands::awaken))
            .then(anyone(Commands.m_82127_("rest"), PieceCommands::rest)));
        // the Conqueror's will (4.4.9): the questions now, a will given, the will cleared
        hp.then(Commands.m_82127_("will").requires(OPERATOR).executes(PieceCommands::willAsk)
            .then(Commands.m_82127_("set")
                .then(anyone(Commands.m_82127_("protector"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.GOOD)))
                .then(anyone(Commands.m_82127_("strength"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.STRENGTH)))
                .then(anyone(Commands.m_82127_("king"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.KING)))
                .then(anyone(Commands.m_82127_("control"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.CONTROL)))
                .then(anyone(Commands.m_82127_("freedom"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.FREEDOM)))
                .then(anyone(Commands.m_82127_("fury"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.FURY)))
                .then(anyone(Commands.m_82127_("ambition"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.AMBITION))))
            .then(anyone(Commands.m_82127_("reset"), PieceCommands::willReset))
            .then(ofPlayer(PieceCommands::willAsk)));
        // the bounty (in millions, or the most there is), the heat, a warship, the start menu again
        hp.then(Commands.m_82127_("bounty").requires(OPERATOR)
            .then(anyone(Commands.m_82129_("millions", IntegerArgumentType.integer(0, 1_000_000)),
                context -> renown(context, IntegerArgumentType.getInteger(context, "millions") * 1_000_000L)))
            .then(anyone(Commands.m_82127_("max"), context -> renown(context, -1L))));
        hp.then(Commands.m_82127_("heat").requires(OPERATOR)
            .then(anyone(Commands.m_82129_("percent", IntegerArgumentType.integer(0, 100)),
                context -> heat(context, IntegerArgumentType.getInteger(context, "percent")))));
        hp.then(anyone(Commands.m_82127_("warship").requires(OPERATOR), PieceCommands::warship));
        hp.then(anyone(Commands.m_82127_("shell").requires(OPERATOR), PieceCommands::shell));
        hp.then(anyone(Commands.m_82127_("reset").requires(OPERATOR), PieceCommands::reset));
        // timed world events: an operator starts one now (by name, or one at random), or ends the one on
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> events = Commands.m_82127_("event").requires(OPERATOR)
            .executes(context -> worldEvent(context, null));
        for (com.hexhaki.piece.event.WorldEvent e : com.hexhaki.piece.event.WorldEvent.values()) {
            events.then(Commands.m_82127_(e.key()).executes(context -> worldEvent(context, e)));
        }
        events.then(Commands.m_82127_("stop").executes(context -> {
            boolean stopped = WorldEvents.stop(context.getSource().m_81375_());
            Say.to(context.getSource().m_81375_(), Say.Look.NOTE, "", stopped ? "The event is over." : "No event is on.");
            return stopped ? 1 : 0;
        }));
        events.then(anyone(Commands.m_82127_("rage"), PieceCommands::rage));
        hp.then(events);
        // a boss called up before the operator, or its ground opened on the map; a warlord back in his stronghold, here, or gone to
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> boss = Commands.m_82127_("boss").requires(OPERATOR);
        boss.then(Commands.m_82127_("kraken").executes(context -> {
            ServerPlayer player = context.getSource().m_81375_();
            boolean up = player.m_9236_() instanceof net.minecraft.server.level.ServerLevel level && BossServer.kraken(level, player, true) != null;
            Say.to(player, Say.BOSS, "", up ? "The Kraken rises." : "No deep water ahead for it.");
            return up ? 1 : 0;
        }).then(ground(com.hexhaki.piece.boss.BossGrounds.KRAKEN)));
        boss.then(Commands.m_82127_("dragon").executes(context -> {
            ServerPlayer player = context.getSource().m_81375_();
            boolean up = player.m_9236_() instanceof net.minecraft.server.level.ServerLevel level && BossServer.dragon(level, player, true) != null;
            Say.to(player, Say.BOSS, "", up ? "Pyrrhax lands." : "No dry ground ahead for it.");
            return up ? 1 : 0;
        }).then(ground(com.hexhaki.piece.boss.BossGrounds.DRAGON)));
        for (com.hexhaki.piece.npc.WarlordRules.Who who : com.hexhaki.piece.npc.WarlordRules.Who.lords()) {
            boss.then(Commands.m_82127_(who.key).executes(context -> {
                ServerPlayer player = context.getSource().m_81375_();
                com.hexhaki.piece.world.Strongholds.Site site = WarlordServer.back(player.m_284548_(), who);
                Say.to(player, Say.BOSS, "", site == null ? who.label + " has no stronghold in this world."
                    : who.label + " holds the stronghold at " + site.x() + ", " + site.z() + ".");
                return site == null ? 0 : 1;
            }).then(Commands.m_82127_("here").executes(context -> {
                ServerPlayer player = context.getSource().m_81375_();
                boolean up = WarlordServer.here(player, who);
                Say.to(player, Say.BOSS, "", up ? who.label + " stands here." : "No level ground ahead for " + who.label + ".");
                return up ? 1 : 0;
            })).then(Commands.m_82127_("go").executes(context -> {
                ServerPlayer player = context.getSource().m_81375_();
                com.hexhaki.piece.world.Strongholds.Site site = WarlordServer.back(player.m_284548_(), who);
                if (site == null) {
                    Say.to(player, Say.BOSS, "", who.label + " has no stronghold in this world.");
                    return 0;
                }
                WarlordServer.go(player, site);
                return 1;
            })));
        }
        hp.then(boss);
        // what the old world left near the operator; or one of its finds, gone to
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> find = Commands.m_82127_("find").requires(OPERATOR).executes(context -> {
            ServerPlayer player = context.getSource().m_81375_();
            java.util.List<String[]> near = new java.util.ArrayList<>(TownWorks.told(player));
            near.addAll(RuinServer.about(player));
            for (String[] line : near) {
                Say.to(player, Say.Look.NOTE, line[0], line[1]);
            }
            if (near.isEmpty()) {
                Say.to(player, Say.Look.NOTE, "", "Nothing of the old world is known near here yet.");
            }
            return near.size();
        });
        find.then(Commands.m_82127_("town").executes(context -> {
            TownWorks.go(context.getSource().m_81375_());
            return 1;
        }));
        find.then(Commands.m_82127_("small").executes(context -> WaysideServer.go(context.getSource().m_81375_(), false)));
        find.then(Commands.m_82127_("treasure").executes(context -> WaysideServer.go(context.getSource().m_81375_(), true)));
        for (com.hexhaki.piece.ruin.Find one : com.hexhaki.piece.ruin.Find.values()) {
            find.then(Commands.m_82127_(one.key()).executes(context -> {
                RuinServer.go(context.getSource().m_81375_(), one);
                return 1;
            }));
        }
        hp.then(find);
        hp.then(Commands.m_82127_("ship").requires(OPERATOR).then(Commands.m_82127_("forget")
            .then(Commands.m_82129_("player", net.minecraft.commands.arguments.EntityArgument.m_91466_())
                .executes(context -> ShipBoard.forget(net.minecraft.commands.arguments.EntityArgument.m_91474_(context, "player"),
                    context.getSource().m_81375_())))));
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> guarded = Commands.m_82127_("hp")
            .executes(context -> run(PieceCommands::help, context, "hp"));
        for (com.mojang.brigadier.tree.CommandNode<CommandSourceStack> child : hp.getArguments()) {
            guarded.then(safe(child, "hp"));
        }
        dispatcher.register(guarded);
    }

    /** The lines /hp alone shows an operator: the command, then what it does. */
    static final String[][] HELP = {
        {"/hp op", "everything unlocked, every Haki a Legend, no cooldowns, no Energy spent, the puzzles near you solved; again to have it as it was"},
        {"/hp op solve", "every puzzle near you solves itself: a vault's door and its trials"},
        {"/hp stats", "all you have \u00a77(set it: stats all 50, stats strength 80, stats blade 10, stats reset)"},
        {"/hp legend all 50", "each Haki's Legend rank \u00a77(or armament, visual, conqueror; op sets them all to 100)"},
        {"/hp level 50", "a level \u00a77(or xp 5000)"},
        {"/hp unlock", "every Haki power \u00a77(or one by its name)"},
        {"/hp fruit give", "a Devil Fruit the world has free \u00a77(remove, list, free, awaken, rest)"},
        {"/hp will", "the Conqueror's questions \u00a77(will set king, will reset)"},
        {"/hp bounty 500", "a bounty or honor, in millions \u00a77(or max; heat 0 to 100)"},
        {"/hp hexes 5000", "the purse"},
        {"/hp boss kraken", "a boss before you \u00a77(dragon, or a warlord's name, then here or go; kraken ground marks its place)"},
        {"/hp event", "a world event now \u00a77(or one by its name, stop, rage)"},
        {"/hp find", "what the old world left near you, and the town \u00a77(or find skull, find town, find small, find treasure: taken to the nearest one)"},
        {"/hp island claim", "this island is yours \u00a77(or free)"},
        {"/hp reset", "the start menu again \u00a77(also: ship forget)"},
    };

    static int help(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        Say.to(player, Say.Look.NOTE, "/hp board", "back aboard, wherever the ship is");
        if (context.getSource().m_6761_(2)) {
            for (String[] line : HELP) {
                Say.to(player, Say.Look.NOTE, line[0], line[1]);
            }
            Say.to(player, Say.Look.NOTE, "", "\u00a77A player's name at the end of a line runs it for them.");
        }
        return 1;
    }

    /** The Nika fruit's awakening played now for its eater (server/NikaAwakening), awake already or not; the Yami fruit's: the theft of the tremor, on a stranger. */
    static int awaken(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        if (YamiMoves.eater(player) && player.m_6084_()) {
            if (!TremorTheft.show(player)) {
                say(context, player, "The Tremor is taken on solid ground, with room for somebody to stand before you.");
                return 0;
            }
            return 1;
        }
        if (!com.hexhaki.devilfruit.data.GearData.hasFruit(player) || NikaAwakening.on(player)
            || com.hexhaki.devilfruit.data.GearData.flag(player, "gear5") || !player.m_6084_()) {
            say(context, player, "Only the Nika fruit's eater awakens, out of Gear 5, and the Yami fruit's.");
            return 0;
        }
        NikaAwakening.begin(player);
        return 1;
    }

    /** The scene of a death in the family played now, with the nearest of them if one is near, and the Rage it ends in (server/Rage). */
    static int rage(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        if (!Rage.show(player)) {
            say(context, player, "Rage begins on foot, on dry land, in one's own body.");
            return 0;
        }
        return 1;
    }

    /** The Nika fruit's rest over: its eater's next death awakens it; the stolen tremor gone from the Yami fruit's. */
    static int rest(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        if (Tremor.leave(player)) {
            say(context, player, "The Tremor has left the darkness.");
            return 1;
        }
        if (!com.hexhaki.devilfruit.data.GearData.hasFruit(player) || NikaAwakening.on(player)) {
            say(context, player, "Only the Nika fruit sleeps, in whoever has eaten it.");
            return 0;
        }
        NikaAwakening.sleep(player);
        say(context, player, "The Nika fruit is rested: the next death awakens it.");
        return 1;
    }

    /** {@code node} running {@code command} for whoever types it, or with a player's name after it for that player. */
    static <T extends com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, T>> T anyone(T node,
        com.mojang.brigadier.Command<CommandSourceStack> command) {
        return node.executes(command).then(ofPlayer(command));
    }

    /** The name of a player on the server, {@code command} run for them. */
    static com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> ofPlayer(com.mojang.brigadier.Command<CommandSourceStack> command) {
        return Commands.m_82129_(PLAYER, net.minecraft.commands.arguments.EntityArgument.m_91466_()).executes(command);
    }

    static final String PLAYER = "player";

    /** The player a command is for: the one named after it, or (none named) whoever typed it. */
    static ServerPlayer who(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            return net.minecraft.commands.arguments.EntityArgument.m_91474_(context, PLAYER);
        } catch (IllegalArgumentException nobodyNamed) {
            return context.getSource().m_81375_();
        }
    }

    /** Whether a player is named after the command. */
    static boolean named(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            return net.minecraft.commands.arguments.EntityArgument.m_91474_(context, PLAYER) != null;
        } catch (IllegalArgumentException nobodyNamed) {
            return false;
        }
    }

    /** What a command has to say, told to whoever typed it (the server's console too); with a player named, their name first. */
    static void say(CommandContext<CommandSourceStack> context, ServerPlayer player, String text) throws CommandSyntaxException {
        if (named(context)) {
            Component line = Component.m_237113_("§e" + player.m_36316_().getName() + "§r: " + text);
            context.getSource().m_288197_(() -> line, false);
        } else {
            Say.to(player, Say.Look.NOTE, "", text);
        }
    }

    /** {@code /hp op [on|off]}: op mode turned over, on or off ({@link OpMode}); one line, nothing announced. */
    static int op(CommandContext<CommandSourceStack> context, Boolean on) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        boolean want = on == null ? !OpMode.on(player) : on;
        OpMode.set(player, want);
        int puzzles = want ? VaultServer.solve(player) : 0;
        say(context, player, want ? "Op on \u00a77(/hp op off: everything as it was)" + (puzzles > 0 ? "\u00a7r. " + solving(puzzles) : "") : "Op off: everything as it was.");
        return 1;
    }

    /** {@code /hp op solve}: every puzzle near the player does itself (server/VaultServer). */
    static int solve(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        int puzzles = VaultServer.solve(player);
        say(context, player, puzzles > 0 ? solving(puzzles) : "No puzzle near: stand by a vault or in it.");
        return puzzles;
    }

    private static String solving(int puzzles) {
        return puzzles == 1 ? "The puzzle near you solves itself." : "The " + puzzles + " puzzles near you solve themselves, one after another.";
    }

    /** Whether op mode has everything at its top, so that nothing can be set under it (said to whoever tried). */
    static boolean full(CommandContext<CommandSourceStack> context, ServerPlayer player) throws CommandSyntaxException {
        if (!OpMode.on(player)) {
            return false;
        }
        say(context, player, "Op is on and everything at its top: /hp op off first (a Haki's Legend: /hp legend all 50).");
        return true;
    }

    /** {@code /hp stats}: all the player has, menu by menu ({@link StatsSheet}). */
    static int statsSay(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        boolean named = named(context);
        if (named) {
            say(context, player, "");
        }
        for (String line : StatsSheet.lines(player)) {
            if (named) {
                Component shown = com.hexhaki.piece.chat.Chat.of(line);
                context.getSource().m_288197_(() -> shown, false);
            } else {
                Say.raw(player, line);
            }
        }
        return 1;
    }

    /** {@code /hp stats all|<attribute> <n>}: those points set (each within its cap), whatever the level; every attribute's for "all". */
    static int stats(CommandContext<CommandSourceStack> context, com.hexhaki.piece.progress.Attribute a, int value) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        if (full(context, player)) {
            return 0;
        }
        ProgressServer.setStats(player, a, value);
        statsSay(context);
        return 1;
    }

    /** {@code /hp legend <name> <rank>}: {@code a}'s Legend rank set (every Haki's: null). */
    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> ranked(String name, com.hexhaki.piece.progress.Attribute a) {
        return Commands.m_82127_(name).then(anyone(Commands.m_82129_("rank", IntegerArgumentType.integer(0, ProgressServer.RANKS)), context -> {
            ProgressServer.setLegend(who(context), a, IntegerArgumentType.getInteger(context, "rank"));
            return legendSay(context);
        }));
    }

    /** {@code /hp legend}: the Legend rank of each Haki, and what it is worth. */
    static int legendSay(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        StringBuilder out = new StringBuilder();
        for (com.hexhaki.piece.progress.Attribute a : com.hexhaki.piece.progress.Attribute.HAKI) {
            int rank = com.hexhaki.piece.progress.ProgressRules.legend(a, ProgressServer.points(player, a));
            out.append(out.isEmpty() ? "" : ", ").append(a.display).append(' ')
                .append(rank > 0 ? "\u00a76Legend " + com.hexhaki.piece.progress.ProgressRules.numeral(rank) + "\u00a7f (" + rank + ")" : "no Legend yet");
        }
        say(context, player, out + (OpMode.on(player) ? ", as long as op is on." : "."));
        return 1;
    }

    /** The powers whose quest chains /hp unlock completes (quest/QuestBook: phase 4's Haki and Kingbreaker). */
    static final String[] HAKI_POWERS = {com.hexhaki.piece.quest.QuestBook.ARMAMENT, com.hexhaki.piece.quest.QuestBook.OBSERVATION,
        com.hexhaki.piece.quest.QuestBook.CONQUEROR, com.hexhaki.piece.quest.QuestBook.RYOU, com.hexhaki.piece.quest.QuestBook.FUTURE_SIGHT,
        com.hexhaki.piece.quest.QuestBook.ADVANCED_CONQUEROR, com.hexhaki.piece.quest.QuestBook.KINGBREAKER};

    /** {@code /hp unlock [power]}: that power's quest chain done (each one's without a name), unpaid: the power is open. */
    static int hakiUnlock(CommandContext<CommandSourceStack> context, String power) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        if (full(context, player)) {
            return 0;
        }
        int done = 0;
        for (String p : HAKI_POWERS) {
            if (power == null || power.equals(p)) {
                done += Quests.grant(player, p);
            }
        }
        say(context, player, done == 0 ? "Already open." : (power == null ? "Every power" : power.replace('_', ' '))
            + " open: " + done + " quest" + (done == 1 ? "" : "s") + " marked done.");
        return done;
    }

    /**
     * {@code /hp fruit give <fruit>}: the fruit eaten now, only if the world has it free (treasure/FruitLedger: ONE OF EACH DEVIL FRUIT PER
     * WORLD, "this is one rule that cannot pass at all"), claimed for the player at once; the original's own giving (its kit granted).
     */
    static int fruitGive(CommandContext<CommandSourceStack> context, String key) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        String name = key.toLowerCase(java.util.Locale.ROOT);
        String mine = TreasureServer.held(player);
        if (mine != null) {
            say(context, player, "§7Already has the " + mine.toLowerCase(java.util.Locale.ROOT) + " fruit: /hp fruit remove first.");
            return 0;
        }
        com.hexhaki.piece.treasure.FruitLedger ledger = TreasureServer.ledger(level);
        if (!ledger.claim(key, player.m_20148_())) {
            say(context, player, "§7There is only one of each Devil Fruit, and " + name + " is " + where(level, ledger.entry(key))
                + "§7. /hp fruit free " + name + " first to take it back.");
            return 0;
        }
        if (com.hexhaki.piece.treasure.FruitLedger.NIKA.equals(key)) {
            com.hexhaki.command.HakiCommands.setHasFruit(context.getSource(), player, true);
        } else {
            com.hexhaki.command.HakiCommands.giveFruit(context.getSource(), player, com.hexhaki.fruit.Fruit.valueOf(key));
        }
        return 1;
    }

    /** 4.4.9: {@code /hp will}: the will cleared and the questions asked now (awakened or not). */
    static int willAsk(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        WillServer.open(player);
        return 1;
    }

    /** {@code /hp will set <will>}: that will, without the questions. */
    static int willSet(CommandContext<CommandSourceStack> context, com.hexhaki.piece.haki.ConquerorWill will) throws CommandSyntaxException {
        WillServer.force(who(context), will);
        return 1;
    }

    /** 4.4.9: {@code /hp will reset}: no will (the questions come again once the Conqueror's Haki has awakened). */
    static int willReset(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        WillServer.reset(player);
        say(context, player, "The Conqueror's will is cleared: the questions come again once the Conqueror's Haki has "
            + "awakened.");
        return 1;
    }

    /** {@code /hp bounty <millions>|max}: the bounty ({@code value} under 0: the most there is). */
    static int renown(CommandContext<CommandSourceStack> context, long value) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        Faction side = ProfileServer.of(player).faction();
        if (!side.choice()) {
            say(context, player, "Not at sea yet: the start menu comes first (/hp reset opens it).");
            return 0;
        }
        ProfileServer.setRenown(player, value < 0 ? com.hexhaki.piece.PieceRules.top(side) : value);
        return 1;
    }

    /** {@code /hp boss kraken|dragon ground}: its ground opened within reach, as one opens by itself. */
    static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> ground(String kind) {
        return Commands.m_82127_("ground").executes(context -> {
            ServerPlayer player = context.getSource().m_81375_();
            boolean up = player.m_9236_() instanceof net.minecraft.server.level.ServerLevel level
                && level.m_46472_() == net.minecraft.world.level.Level.f_46428_ && BossGroundServer.open(level, kind, player, level.m_46467_());
            if (!up) {
                Say.to(player, Say.BOSS, "", "No place for " + com.hexhaki.piece.boss.BossGrounds.name(kind) + " within reach.");
            }
            return up ? 1 : 0;
        });
    }

    /** {@code /hp fruit list}: every fruit of the world and where it is (treasure/FruitLedger). */
    static int fruitList(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        com.hexhaki.piece.treasure.FruitLedger ledger = TreasureServer.ledger(level);
        int out = 0;
        for (String key : com.hexhaki.piece.treasure.FruitLedger.keys()) {
            Say.to(player, Say.Look.FRUIT, key.toLowerCase(java.util.Locale.ROOT), where(level, ledger.entry(key)));
            out++;
        }
        return out;
    }

    /** Where a fruit is, in a line. */
    static String where(ServerLevel level, com.hexhaki.piece.treasure.FruitLedger.Entry e) {
        return switch (e.state()) {
            case com.hexhaki.piece.treasure.FruitLedger.MAPPED -> "§eburied§7 at " + e.x() + ", " + e.z() + (e.placed() ? "" : " (its chest not yet put in)");
            case com.hexhaki.piece.treasure.FruitLedger.ITEM -> "§6dug up§7: an item, somewhere";
            case com.hexhaki.piece.treasure.FruitLedger.EATEN -> "§ceaten§7 by " + eaterName(level, e.eater());
            default -> "§afree";
        };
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
        Say.to(player, Say.Look.FRUIT, key.toLowerCase(java.util.Locale.ROOT), freed ? "free again: a new map may lead to it" : "already free");
        return freed ? 1 : 0;
    }

    /** {@code /hp heat <0..100>}: how hot the island they are on is for the player (0: every island cooled). */
    static int heat(CommandContext<CommandSourceStack> context, int percent) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        WantedServer.set(player, percent);
        say(context, player, percent <= 0 ? "No longer wanted anywhere." : "The heat here: " + percent + "%.");
        return 1;
    }

    /** {@code /hp warship}: a Marine warship sent for the player now, if there is a shore she can lie at. */
    static int warship(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        String no = LandingServer.order(player);
        say(context, player, no.isEmpty() ? "A warship is on her way." : no);
        return no.isEmpty() ? 1 : 0;
    }

    /** {@code /hp shell}: the warships off the shore shell where the player was last seen, now. */
    static int shell(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        String no = BlockadeServer.order(player);
        say(context, player, no.isEmpty() ? "The guns are being laid." : no);
        return no.isEmpty() ? 1 : 0;
    }

    /** /hp event [name]: one started at once round the operator (its countdown skipped). */
    static int worldEvent(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context,
        com.hexhaki.piece.event.WorldEvent e) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        boolean on = WorldEvents.start(player, e);
        Say.to(player, Say.EVENT, "", on ? "The event has begun." : "No place for that event here (try nearer an island, or at sea).");
        return on ? 1 : 0;
    }

    static int reset(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        ProfileServer.reset(player);
        say(context, player, "Choose again: the start menu is open.");
        return 1;
    }

    /**
     * {@code node} and everything under it with each command inside a catch (com.hexhaki.piece.Guard). The game catches a command's
     * exceptions but not its errors (a call without end, a class that cannot be linked), and those stop the server.
     */
    static com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> safe(com.mojang.brigadier.tree.CommandNode<CommandSourceStack> node,
        String path) {
        com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> copy = node.createBuilder();
        String at = path + " " + node.getName();
        com.mojang.brigadier.Command<CommandSourceStack> own = node.getCommand();
        if (own != null) {
            copy.executes(context -> run(own, context, at));
        }
        for (com.mojang.brigadier.tree.CommandNode<CommandSourceStack> child : node.getChildren()) {
            copy.then(safe(child, at));
        }
        return copy;
    }

    /** Runs {@code command}; what fails is reported to the log and to whoever ran it, and changes nothing for anyone else. */
    static int run(com.mojang.brigadier.Command<CommandSourceStack> command, CommandContext<CommandSourceStack> context, String path)
        throws CommandSyntaxException {
        try {
            return command.run(context);
        } catch (RuntimeException | Error failure) {
            com.hexhaki.piece.Guard.failed(failure, "/" + path);
            try {
                context.getSource().m_81352_(Component.m_237113_("/" + path + " failed; the cause is in the server's log."));
            } catch (RuntimeException unheard) {
                // whoever ran it is gone: the log has it
            }
            return 0;
        }
    }

    /** A copy of the original's {@code node} (its command, its children but {@code dropped}) closed to all but operators. */
    static com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> gated(com.mojang.brigadier.tree.CommandNode<CommandSourceStack> node,
        java.util.Set<String> dropped) {
        com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> copy = node.createBuilder();
        java.util.function.Predicate<CommandSourceStack> own = node.getRequirement();
        copy.requires(own == null ? OPERATOR : OPERATOR.and(own));
        for (com.mojang.brigadier.tree.CommandNode<CommandSourceStack> child : node.getChildren()) {
            if (!dropped.contains(child.getName())) {
                copy.then(child);
            }
        }
        return copy;
    }
}
