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

import com.hexhaki.piece.Alignment;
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
 * HexPiece's one command, /hp: the few simple things an operator needs to set stats, fruits, wills, bounties and honor. The original's /hexpiece and /hp are gone (its registration, trampolined here by patch/PiecePatch, adds
 * nothing: {@link #original}); of its commands only Haki mastery, the fruit's mastery, respec and removal and op mode live on, under this
 * /hp. Every player: {@code board} (to their ship, server/ShipBoard). Operators only, everything else:
 * <ul>
 * <li>stats: {@code level}, {@code xp}, {@code respec} (the skill points), {@code haki <all|armament|observation|conqueror> <0-1000>},
 * {@code haki unlock [power]} (its quest chain done: phase 4's gates), {@code op on|off}, {@code style <0-1000>}, {@code alignment};</li>
 * <li>fruit: {@code fruit give <fruit>} (only a fruit the world still has free: ONE OF EACH DEVIL FRUIT PER WORLD), {@code remove},
 * {@code mastery}, {@code respec}, {@code list} (where each fruit is), {@code free <fruit>} (one freed by hand if ever stuck);</li>
 * <li>will: {@code will} (the questions now), {@code will set <good|strength|king|control|freedom|fury|ambition>}, {@code will reset};</li>
 * <li>bounty and honor: {@code bounty <millions>} (pirates), {@code honor <millions>} (Marines), {@code max} (the top of the side, the
 * style mastered), {@code wanted <0-5>}, {@code reset} (the start menu again: gender, flag, style);</li>
 * <li>what nothing else gives: {@code event} (a timed world event), {@code kraken}, {@code dragon} (the legendary bosses), {@code ground} (where one shows itself),
 * {@code warlord <name> [here|go]} (a warlord back in his stronghold at once; here: before the operator; go: the operator to his gate), {@code kibble} (the Love Kibble,
 * an operator's item), {@code ship forget <player>} (a ship stuck in a player's name struck off).</li>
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

    /**
     * The original's commands kept under /hp, by name, each with the children left out of it: the fruit's removal (its "give" is
     * HexPiece's {@link #fruitGive}, which keeps to the ledger; 5.7.0, the one power system: no mastery, no respec, no "haki" at all, the
     * owner: "/HP haki ... does not exist anymore. /HP haki set, to set the mastery does not exist anymore"), op mode.
     */
    static final java.util.Map<String, java.util.Set<String>> KEPT = java.util.Map.of("fruit",
        java.util.Set.of("on", "off", "give", "mastery", "respec", "status"), "op", java.util.Set.of());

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
        // stats: the level, its XP, the skill points given back (5.5.7)
        hp.then(Commands.m_82127_("level").requires(OPERATOR)
            .then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(1, 10_000)), context -> {
                ServerPlayer player = who(context);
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
        // 6.7.4: the held blade's own mastery set to a level (server/BladeServer)
        hp.then(Commands.m_82127_("blade").requires(OPERATOR)
            .then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(0, com.hexhaki.piece.sword.BladeMastery.MAX)), context -> {
                ServerPlayer player = who(context);
                com.hexhaki.piece.sword.Katana blade = com.hexhaki.piece.sword.KatanaItem.of(player.m_21205_());
                if (blade == null) {
                    say(context, player, "No blade in the main hand.");
                    return 0;
                }
                BladeServer.set(player, blade, IntegerArgumentType.getInteger(context, "value"));
                say(context, player, blade.display() + " mastery " + BladeServer.level(player, blade) + ".");
                return 1;
            })));
        hp.then(Commands.m_82127_("xp").requires(OPERATOR)
            .then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(1, 100_000_000)), context -> {
                ServerPlayer player = who(context);
                ProgressServer.award(player, IntegerArgumentType.getInteger(context, "value"), "/hp xp");
                if (named(context)) {
                    say(context, player, "level " + ProgressServer.level(player) + " after the XP.");
                }
                return 1;
            })));
        hp.then(anyone(Commands.m_82127_("respec").requires(OPERATOR), context -> {
            ServerPlayer player = who(context);
            ProgressServer.respec(player);
            say(context, player, "Every skill point given back: " + ProgressServer.free(player) + " to spend.");
            return 1;
        }));
        // the points in the masteries and the Haki, 0 to 100: /hp stats all <n> sets every one at once, /hp stats
        // <attribute> <n> one; /hp stats <n> stays as the short form of "all"; /hp stats alone lists them
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> stats = Commands.m_82127_("stats").requires(OPERATOR);
        stats.then(Commands.m_82127_("all").then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(0, 100)),
            context -> stats(context, null, IntegerArgumentType.getInteger(context, "value")))));
        stats.then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(0, 100)),
            context -> stats(context, null, IntegerArgumentType.getInteger(context, "value"))));
        for (com.hexhaki.piece.progress.Attribute a : com.hexhaki.piece.progress.Attribute.values()) {
            stats.then(Commands.m_82127_(a.name().toLowerCase(java.util.Locale.ROOT))
                .then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(0, 100)),
                    context -> stats(context, a, IntegerArgumentType.getInteger(context, "value")))));
        }
        hp.then(anyone(stats, PieceCommands::statsSay)); // the player after the values: a number is a value first, never a name
        // a Haki power's quest chain done (phase 4): the one way to open one without its quests
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> unlock = anyone(Commands.m_82127_("unlock").requires(OPERATOR),
            context -> hakiUnlock(context, null));
        for (String power : HAKI_POWERS) {
            unlock.then(anyone(Commands.m_82127_(power), context -> hakiUnlock(context, power)));
        }
        hp.then(unlock);
        if (kept.containsKey("op")) {
            hp.then(kept.get("op"));
        }
        hp.then(Commands.m_82127_("alignment").requires(OPERATOR).executes(PieceCommands::alignment)
            .then(anyone(Commands.m_82129_("value", IntegerArgumentType.integer(Alignment.MIN, Alignment.MAX)),
                context -> alignment(context, IntegerArgumentType.getInteger(context, "value"))))
            .then(ofPlayer(PieceCommands::alignment)));
        // the fruit: given only while the world has it free (ONE OF EACH DEVIL FRUIT PER WORLD), the original's mastery, respec, removal
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> give = Commands.m_82127_("give");
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> free = Commands.m_82127_("free");
        for (String key : com.hexhaki.piece.treasure.FruitLedger.keys()) {
            String name = key.toLowerCase(java.util.Locale.ROOT);
            give.then(anyone(Commands.m_82127_(name), context -> fruitGive(context, key)));
            free.then(Commands.m_82127_(name).executes(context -> fruitFree(context, key)));
        }
        hp.then(kept.getOrDefault("fruit", Commands.m_82127_("fruit").requires(OPERATOR)).then(give)
            .then(Commands.m_82127_("list").executes(PieceCommands::fruitList)).then(free));
        // the Conqueror's will (4.4.9): the questions now, a will given, the will cleared
        hp.then(Commands.m_82127_("will").requires(OPERATOR).executes(PieceCommands::willAsk)
            .then(Commands.m_82127_("set")
                .then(anyone(Commands.m_82127_("good"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.GOOD)))
                .then(anyone(Commands.m_82127_("strength"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.STRENGTH)))
                .then(anyone(Commands.m_82127_("king"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.KING)))
                .then(anyone(Commands.m_82127_("control"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.CONTROL)))
                .then(anyone(Commands.m_82127_("freedom"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.FREEDOM)))
                .then(anyone(Commands.m_82127_("fury"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.FURY)))
                .then(anyone(Commands.m_82127_("ambition"), context -> willSet(context, com.hexhaki.piece.haki.ConquerorWill.AMBITION))))
            .then(anyone(Commands.m_82127_("reset"), PieceCommands::willReset))
            .then(ofPlayer(PieceCommands::willAsk)));
        // bounty and honor (in millions), the top of the side, the wanted stars, the start menu again
        hp.then(Commands.m_82127_("bounty").requires(OPERATOR).then(anyone(Commands.m_82129_("millions", IntegerArgumentType.integer(0, 1_000_000)),
            context -> renown(context, Faction.PIRATE, IntegerArgumentType.getInteger(context, "millions")))));
        hp.then(Commands.m_82127_("honor").requires(OPERATOR).then(anyone(Commands.m_82129_("millions", IntegerArgumentType.integer(0, 1_000_000)),
            context -> renown(context, Faction.MARINE, IntegerArgumentType.getInteger(context, "millions")))));
        hp.then(anyone(Commands.m_82127_("awaken").requires(OPERATOR), PieceCommands::awaken));
        hp.then(anyone(Commands.m_82127_("rage").requires(OPERATOR), PieceCommands::rage));
        hp.then(anyone(Commands.m_82127_("slumber").requires(OPERATOR), PieceCommands::slumber));
        hp.then(anyone(Commands.m_82127_("max").requires(OPERATOR), PieceCommands::max));
        hp.then(Commands.m_82127_("wanted").requires(OPERATOR)
            .then(anyone(Commands.m_82129_("stars", IntegerArgumentType.integer(0, com.hexhaki.piece.wanted.WantedRules.STARS)),
                context -> wanted(context, IntegerArgumentType.getInteger(context, "stars")))));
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
        hp.then(events);
        // the legendary bosses: operators call one up before them
        hp.then(Commands.m_82127_("kraken").requires(OPERATOR).executes(context -> {
            ServerPlayer player = context.getSource().m_81375_();
            boolean up = player.m_9236_() instanceof net.minecraft.server.level.ServerLevel level && BossServer.kraken(level, player, true) != null;
            Say.to(player, Say.BOSS, "", up ? "The Kraken rises." : "No deep water ahead for it.");
            return up ? 1 : 0;
        }));
        hp.then(Commands.m_82127_("dragon").requires(OPERATOR).executes(context -> {
            ServerPlayer player = context.getSource().m_81375_();
            boolean up = player.m_9236_() instanceof net.minecraft.server.level.ServerLevel level && BossServer.dragon(level, player, true) != null;
            Say.to(player, Say.BOSS, "", up ? "Pyrrhax lands." : "No dry ground ahead for it.");
            return up ? 1 : 0;
        }));
        // a warlord back in his stronghold, before the operator, or the operator at his gate
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> warlord = Commands.m_82127_("warlord").requires(OPERATOR);
        for (com.hexhaki.piece.npc.WarlordRules.Who who : com.hexhaki.piece.npc.WarlordRules.Who.values()) {
            warlord.then(Commands.m_82127_(who.key).executes(context -> {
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
        hp.then(warlord);
        // a legend's ground opened within reach, as one opens by itself
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> ground = Commands.m_82127_("ground").requires(OPERATOR);
        for (String kind : new String[] {com.hexhaki.piece.boss.BossGrounds.KRAKEN, com.hexhaki.piece.boss.BossGrounds.DRAGON}) {
            ground.then(Commands.m_82127_(kind).executes(context -> {
                ServerPlayer player = context.getSource().m_81375_();
                boolean up = player.m_9236_() instanceof net.minecraft.server.level.ServerLevel level
                    && level.m_46472_() == net.minecraft.world.level.Level.f_46428_ && BossGroundServer.open(level, kind, player, level.m_46467_());
                if (!up) {
                    Say.to(player, Say.BOSS, "", "No place for " + com.hexhaki.piece.boss.BossGrounds.name(kind) + " within reach.");
                }
                return up ? 1 : 0;
            }));
        }
        hp.then(ground);
        hp.then(Commands.m_82127_("kibble").requires(OPERATOR).executes(context -> kibble(context, 1))
            .then(anyone(Commands.m_82129_("count", IntegerArgumentType.integer(1, com.hexhaki.piece.family.KibbleRules.STACK)),
                context -> kibble(context, IntegerArgumentType.getInteger(context, "count")))));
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

    /** The lines /hp alone shows: the board for every player, every command for an operator. */
    static final String[] HELP = {
        "§7A player's name at the end runs it for them, from the server's console too: §f/hp stats all 50 <player>§7, §f/hp fruit remove <player>",
        "§f/hp level <n>§7, §f/hp xp <n>§7, §f/hp respec§7: the level, the XP, every skill point back",
        "§f/hp stats all <0-100>§7: every mastery's and Haki's points at once, §f/hp stats <name> <n>§7: one, §f/hp stats§7: the list",
        "§f/hp unlock [power]§7: a Haki power's quests done (every one without a name)",
        "§f/hp op on|off§7: op mode: no cooldowns, no energy spent, every move and Haki open",
        "§f/hp alignment [-100..100]§7: good or evil",
        "§f/hp fruit give <fruit>§7 (only one the world has free), §fremove§7, §flist§7, §ffree <fruit>",
        "§f/hp awaken§7: the Nika fruit's awakening now, as at its user's first death, §f/hp slumber§7: the fruit asleep again until the next one",
        "§f/hp rage§7: the scene a death in the family begins, and the Rage it ends in (no one is harmed)",
        "§f/hp will§7 (the questions now), §f/hp will set good|strength|king|control|freedom|fury|ambition§7, §f/hp will reset",
        "§f/hp bounty <millions>§7 (pirates), §f/hp honor <millions>§7 (Marines), §f/hp max§7, §f/hp wanted <0-5>§7, §f/hp hexes <amount>§7, §f/hp reset§7 (the start menu)",
        "§f/hp event [name|stop]§7, §f/hp kraken§7, §f/hp dragon§7, §f/hp ground kraken|dragon§7 (its place on the map), §f/hp warlord <name> [here|go]§7, §f/hp kibble [count]§7, §f/hp ship forget <player>"};

    static int help(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().m_81375_();
        Say.to(player, Say.Look.NOTE, "/hp board", "back aboard, wherever the ship is");
        if (context.getSource().m_6761_(2)) {
            for (String line : HELP) {
                Say.raw(player, line);
            }
        }
        return 1;
    }

    /** The Nika fruit's awakening played now for its eater (server/NikaAwakening), awake already or not. */
    static int awaken(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        if (!com.hexhaki.devilfruit.data.GearData.hasFruit(player) || NikaAwakening.on(player)
            || com.hexhaki.devilfruit.data.GearData.flag(player, "gear5") || !player.m_6084_()) {
            say(context, player, "Only the Nika fruit's eater awakens, out of Gear 5.");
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

    /** The Nika fruit's rest over: its eater's next death awakens it. */
    static int slumber(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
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

    /** {@code /hp stats}: the player's points in each attribute, out of its cap. */
    static int statsSay(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        StringBuilder line = new StringBuilder("§eStats§7 (level " + ProgressServer.level(player) + "):");
        for (com.hexhaki.piece.progress.Attribute a : com.hexhaki.piece.progress.Attribute.values()) {
            line.append(' ').append(a.display).append(' ').append(ProgressServer.points(player, a)).append('/')
                .append(com.hexhaki.piece.progress.ProgressRules.cap(a)).append(a.ordinal() < com.hexhaki.piece.progress.Attribute.values().length - 1 ? "," : "");
        }
        say(context, player, line.toString());
        return 1;
    }

    /** {@code /hp stats all|<attribute> <n>}: those points set (each within its cap), whatever the level; every attribute's for "all". */
    static int stats(CommandContext<CommandSourceStack> context, com.hexhaki.piece.progress.Attribute a, int value) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        ProgressServer.setStats(player, a, value);
        statsSay(context);
        return 1;
    }

    /** The powers whose quest chains /hp unlock completes (quest/QuestBook: phase 4's Haki and, 6.7.2, Galaxy Impact). */
    static final String[] HAKI_POWERS = {com.hexhaki.piece.quest.QuestBook.ARMAMENT, com.hexhaki.piece.quest.QuestBook.OBSERVATION,
        com.hexhaki.piece.quest.QuestBook.CONQUEROR, com.hexhaki.piece.quest.QuestBook.RYOU, com.hexhaki.piece.quest.QuestBook.FUTURE_SIGHT,
        com.hexhaki.piece.quest.QuestBook.ADVANCED_CONQUEROR, com.hexhaki.piece.quest.QuestBook.GALAXY_IMPACT};

    /** {@code /hp unlock [power]}: that power's quest chain done (each one's without a name), unpaid: the power is open. */
    static int hakiUnlock(CommandContext<CommandSourceStack> context, String power) throws CommandSyntaxException {
        ServerPlayer player = who(context);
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

    /** 4.2.6: {@code /hp max}: the top of the player's side (King of the Pirates, Fleet Admiral). */
    static int max(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        com.hexhaki.piece.PieceProfile profile = ProfileServer.of(player);
        if (!profile.faction().choice()) {
            say(context, player, "No flag chosen yet: choose pirate or marine first (/hp reset).");
            return 0;
        }
        ProfileServer.setRenown(player, com.hexhaki.piece.PieceRules.top(profile.faction()));
        return 1;
    }

    /** 4.2.6: {@code /hp bounty|honor <millions>}: a pirate's bounty, a marine's honor (4.5.1), in millions. */
    static int renown(CommandContext<CommandSourceStack> context, Faction side, int value) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        Faction mine = ProfileServer.of(player).faction();
        if (!mine.choice()) {
            say(context, player, "No flag chosen yet: choose pirate or marine first (/hp reset).");
            return 0;
        }
        if (mine != side) {
            say(context, player, side == Faction.PIRATE ? "Marines have honor, not a bounty: /hp honor <millions>."
                : "Pirates have a bounty, not honor: /hp bounty <millions>.");
            return 0;
        }
        ProfileServer.setRenown(player, value * 1_000_000L);
        return 1;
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

    /** 4.2.9: {@code /hp wanted <0..5>}: the player's wanted stars on the island they are on (0: every island cleared). */
    static int wanted(CommandContext<CommandSourceStack> context, int stars) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        WantedServer.set(player, stars);
        say(context, player, stars <= 0 ? "No longer wanted anywhere." : "Wanted here: " + stars + " star" + (stars == 1 ? "" : "s")
            + ". The Marines are coming.");
        return 1;
    }

    /** 4.2.6: {@code /hp kibble [count]}: Love Kibbles into the player's inventory. */
    static int kibble(CommandContext<CommandSourceStack> context, int count) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(com.hexhaki.piece.PieceItems.LOVE_KIBBLE.get(), count);
        boolean given = player.m_150109_().m_36054_(stack);
        say(context, player, given ? count + " " + com.hexhaki.piece.family.KibbleRules.NAME + (count == 1 ? "" : "s")
            + ". Right-click one of the sea's people with it." : "No room in the inventory.");
        return given ? 1 : 0;
    }

    /** 2.4.6: {@code /hp alignment}: says where the player stands. */
    static int alignment(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        int value = ProfileServer.of(player).alignment();
        say(context, player, "Alignment: " + Alignment.label(value) + " (" + value + ")");
        return 1;
    }

    /** 2.4.6: {@code /hp alignment <-100..100>}: sets it (-100 pure evil, 0 neutral, 100 pure good). */
    static int alignment(CommandContext<CommandSourceStack> context, int value) throws CommandSyntaxException {
        ServerPlayer player = who(context);
        int set = ProfileServer.setAlignment(player, value);
        String sound = Alignment.evil(set) ? " The full-charge Conqueror's Haki now has the evil voice and roar."
            : Alignment.good(set) ? " (Good's own Conqueror sounds are to come.)" : "";
        say(context, player, "Alignment set: " + Alignment.label(set) + " (" + set + ")." + sound);
        return 1;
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
