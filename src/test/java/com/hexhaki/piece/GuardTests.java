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
package com.hexhaki.piece;

import com.hexhaki.piece.server.GuardedCommand;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * A failure inside the mod never reaches the game: every guarded handler of the built classes is really called with nothing to work on
 * (the worst it can be given) and none may throw; a command that never ends or cannot be linked is reported and ends; what nothing can go
 * on from is still thrown on.
 */
public final class GuardTests {
    private static final List<String> REPORTS = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        Guard.report = (text, failure) -> REPORTS.add(text + " " + failure);
        reports();
        handlers();
        commands();
        silences();
        messages();
        borrowed();
        Check.done("GuardTests");
    }

    /** A creature reduced to what can be borrowed from it. */
    private static class Body extends net.minecraft.world.entity.Mob {
        final java.util.Set<String> marks = new java.util.HashSet<>();
        boolean weightless;
        boolean mindless;

        @Override
        public boolean m_20068_() {
            return this.weightless;
        }

        @Override
        public void m_20242_(boolean weightless) {
            this.weightless = weightless;
        }

        @Override
        public boolean m_21525_() {
            return this.mindless;
        }

        @Override
        public void m_21557_(boolean mindless) {
            this.mindless = mindless;
        }

        @Override
        public net.minecraft.nbt.CompoundTag getPersistentData() {
            return new net.minecraft.nbt.CompoundTag() {
                @Override
                public void m_128379_(String key, boolean value) {
                    Body.this.marks.add(key);
                }

                @Override
                public boolean m_128471_(String key) {
                    return Body.this.marks.contains(key);
                }

                @Override
                public void m_128473_(String key) {
                    Body.this.marks.remove(key);
                }
            };
        }
    }

    /**
     * What a move takes from a body (its weight, its mind) is saved with the body, so it is marked while it is owed and given back however the
     * move ends; a body that never had it is left as it was; and no move takes either in any other way.
     */
    private static void borrowed() throws Exception {
        Body boss = new Body() {
            @Override
            public void m_20242_(boolean weightless) {
            }
        };
        com.hexhaki.piece.server.Borrowed.weight(boss);
        Check.that(boss.marks.isEmpty(), "a boss refuses, and is owed nothing");
        for (boolean own : new boolean[] {false, true}) {
            Body body = new Body();
            body.weightless = body.mindless = own;
            com.hexhaki.piece.server.Borrowed.weight(body);
            com.hexhaki.piece.server.Borrowed.weight(body);
            com.hexhaki.piece.server.Borrowed.mind(body);
            Check.that(body.weightless && body.mindless && body.marks.size() == (own ? 0 : 2), "held, and marked for as long as it is owed: " + body.marks);
            com.hexhaki.piece.server.Borrowed.weightBack(body);
            com.hexhaki.piece.server.Borrowed.mindBack(body);
            Check.that(body.weightless == own && body.mindless == own && body.marks.isEmpty(), "given back what was its own: " + own);
        }
        List<String> others = new ArrayList<>();
        try (Stream<Path> files = Files.walk(Path.of("src/main/java/com/hexhaki/piece"))) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                String name = file.getFileName().toString();
                // the landing party's own marks and its own way of clearing them (server/LandingServer.MARK); a body may set itself as it likes, and
                // a warlord, who is never saved, is carried through his leap by his own moves;
                // what a client does to its own copy of a body is never saved
                if (name.equals("Borrowed.java") || name.equals("LandingServer.java")
                    || name.equals("WarlordMoves.java") || file.toString().contains("/client/")) {
                    continue;
                }
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?<!this)(?<!super)\\.(m_20242_|m_21557_)\\(").matcher(Files.readString(file));
                while (m.find()) {
                    others.add(name + " " + m.group(1));
                }
            }
        }
        Check.that(others.isEmpty(), "taken without a mark: " + others);
        String text = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/Borrowed.java"));
        Check.that(text.contains("PlayerLoggedOutEvent") && text.contains("EntityJoinLevelEvent"), "given back as a player leaves and as a body comes in");
    }

    /**
     * Where a failure may pass without a word: what is read may simply not be there (a setting before it is loaded, one bad line of a
     * save, another mod's part), and the code goes on with its plain answer.
     */
    private static final java.util.Set<String> QUIET = java.util.Set.of("PieceConfig", "OpMode", "Powers", "BossGuard", "Town", "Growth", "Market",
        "Atlas", "Deeds", "LoadedRecipes", "PieceCommands", "ArmourFollowsBody", "HolsterHand", "FinisherFx", "DodgeGhosts", "RyouAura", "FormView",
        "WillServer", "HakiSkin", "LightningSounds", "AirFx", "StyleVfx", "OuterLayers");

    /** Read or set once, or given up on once it has failed: these may write to the log themselves. */
    private static final java.util.Set<String> ONCE = java.util.Set.of("KeyLayout", "CookbookScreen", "ShipTextures", "SolidPixels", "GunRenderer",
        "KatanaRenderer", "FukuForms", "AuraFx", "PieceHooks", "BlowFx");

    /**
     * A move, a drawing or a tick that fails says so in the log (Guard.failed, once a minute at most): it never just stops, and what is
     * drawn never writes the same failure at every frame.
     */
    static void silences() throws Exception {
        java.util.regex.Pattern caught = java.util.regex.Pattern.compile("catch \\((?:final )?RuntimeException(?: \\| \\w+)*\\s+(\\w+)\\) \\{");
        List<String> silent = new ArrayList<>();
        List<String> floods = new ArrayList<>();
        int[] said = {0};
        try (java.util.stream.Stream<java.nio.file.Path> files = java.nio.file.Files.walk(java.nio.file.Path.of("src/main/java/com/hexhaki/piece"))) {
            for (java.nio.file.Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                String text = java.nio.file.Files.readString(file);
                String name = file.getFileName().toString().replace(".java", "");
                java.util.regex.Matcher m = caught.matcher(text);
                while (m.find()) {
                    int depth = 1;
                    int end = m.end();
                    while (depth > 0) {
                        char c = text.charAt(end++);
                        depth += c == '{' ? 1 : c == '}' ? -1 : 0;
                    }
                    String body = text.substring(m.end(), end - 1).replaceAll("//.*", "");
                    if (java.util.regex.Pattern.compile("\\b" + m.group(1) + "\\b").matcher(body).find() || body.contains("LOGGER") || body.contains("throw ")) {
                        said[0]++;
                        if (body.contains("LOGGER") && file.toString().contains("/client/") && !ONCE.contains(name)) {
                            floods.add(name + ":" + text.substring(0, m.start()).lines().count());
                        }
                    } else if (!QUIET.contains(name)) {
                        silent.add(name + ":" + text.substring(0, m.start()).lines().count());
                    }
                }
            }
        }
        Check.that(silent.isEmpty(), "a failure is said in the log, never swallowed: " + silent);
        Check.that(floods.isEmpty(), "a drawing that fails is written once a minute, not at every frame: " + floods);
        Check.that(said[0] > 150, "the rule reads the sources (" + said[0] + " that say so)");
    }

    static void reports() {
        Check.that(Guard.reported(1) && !Guard.reported(2) && !Guard.reported(1199) && Guard.reported(1200), "a place failing every tick is"
            + " written once a minute");
        for (int i = 0; i < 1200; i++) {
            Guard.failed(new IllegalStateException("again"), "a tick");
        }
        Check.that(REPORTS.size() == 2 && REPORTS.get(0).contains("a tick") && REPORTS.get(0).contains("again"), "the place and the cause"
            + " are in the report: " + REPORTS);
        Check.that(!Guard.fatal(new StackOverflowError()) && !Guard.fatal(new NoClassDefFoundError()) && Guard.fatal(new OutOfMemoryError()),
            "a call without end and a missing class are left undone; out of memory is not hidden");
        boolean thrown = false;
        try {
            Guard.failed(new OutOfMemoryError("test"), "memory");
        } catch (OutOfMemoryError e) {
            thrown = true;
        }
        Check.that(thrown, "out of memory is thrown on");
        REPORTS.clear();
    }

    /** Every {@code name$body} the build made has its handler called with nulls. */
    static void handlers() throws Exception {
        int called = 0;
        int unstarted = 0;
        for (String root : List.of("com/hexhaki/piece/Guard.class", "com/hexhaki/fruit/FruitServer.class")) {
            for (String name : classes(root)) {
                Class<?> type;
                try {
                    type = Class.forName(name, false, GuardTests.class.getClassLoader());
                    for (Method body : type.getDeclaredMethods()) {
                        if (!body.getName().endsWith("$body") || !Modifier.isStatic(body.getModifiers())) {
                            continue;
                        }
                        Method handler = type.getDeclaredMethod(body.getName().substring(0, body.getName().length() - 5), body.getParameterTypes());
                        handler.setAccessible(true);
                        try {
                            handler.invoke(null, new Object[handler.getParameterCount()]);
                            called++;
                        } catch (InvocationTargetException e) {
                            throw new AssertionError(name + "." + handler.getName() + " lets a failure out", e.getCause());
                        } catch (ExceptionInInitializerError | NoClassDefFoundError e) {
                            unstarted++; // its class starts only inside the game
                        }
                    }
                } catch (NoClassDefFoundError e) {
                    unstarted++; // built on a class the tests do not have
                }
            }
        }
        System.out.println("  " + called + " handlers called with nothing, " + REPORTS.size() + " reported, " + unstarted + " start only in the game");
        Check.that(called > 250, "the build's handlers are guarded and were called: " + called);
        Check.that(REPORTS.size() > 150, "those that had to fail did, and said so: " + REPORTS.size());
        Check.that(REPORTS.stream().anyMatch(r -> r.contains("UoMoves.uoTick")), "each report names its place");
        REPORTS.clear();
    }

    /** The names of the classes beside {@code known}, in its directory or jar, under com/hexhaki and outside the client's packages. */
    static List<String> classes(String known) throws Exception {
        URI uri = GuardTests.class.getClassLoader().getResource(known).toURI();
        if (uri.getScheme().equals("jar")) {
            try (FileSystem jar = FileSystems.newFileSystem(uri, java.util.Map.of())) {
                return names(jar.getPath("/com/hexhaki"), jar.getPath("/"));
            }
        }
        Path root = Path.of(uri);
        for (int i = 0; i < known.split("/").length; i++) {
            root = root.getParent();
        }
        return names(root.resolve("com/hexhaki"), root);
    }

    static List<String> names(Path under, Path root) throws Exception {
        try (Stream<Path> walk = Files.walk(under)) {
            return walk.map(p -> root.relativize(p).toString().replace('\\', '/')).filter(n -> n.endsWith(".class") && !n.contains("/client/"))
                .map(n -> n.substring(0, n.length() - 6).replace('/', '.')).sorted().toList();
        }
    }

    static void commands() throws Exception {
        Check.that(GuardedCommand.run(context -> 7) == 7, "a command that works answers as it did");
        Check.that(GuardedCommand.run(context -> endless(1)) == 0, "a command that calls itself without end ends");
        Check.that(GuardedCommand.run(context -> {
            throw new NoSuchMethodError("test");
        }) == 0, "a command that cannot be linked ends");
        Check.that(GuardedCommand.run(context -> {
            throw new IllegalStateException("test");
        }) == 0, "a command that fails ends");
        Check.that(REPORTS.size() == 1 && REPORTS.get(0).contains("/hp test") && REPORTS.get(0).contains("StackOverflowError"), "the log names"
            + " the command and the cause: " + REPORTS);
    }

    static int endless(int n) {
        return endless(n + 1) + 1;
    }

    /** Every message's work goes through PieceNetwork.work, which says what fails in it: the game's own queue keeps a failure to itself. */
    static void messages() throws Exception {
        List<String> past = new ArrayList<>();
        int through = 0;
        try (Stream<Path> files = Files.walk(Path.of("src/main/java/com/hexhaki/piece"))) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                String text = Files.readString(file);
                if (text.contains("enqueueWork(") && !file.endsWith("PieceNetwork.java")) {
                    past.add(file.getFileName().toString());
                }
                through += text.split("PieceNetwork\\.work\\(", -1).length - 1;
            }
        }
        Check.that(past.isEmpty(), "a message's work that fails is reported: " + past + " hand theirs to the game's queue themselves");
        Check.that(through > 100, "the rule reads the messages (" + through + ")");
    }
}
