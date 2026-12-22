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
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import jdk.internal.org.objectweb.asm.ClassReader;
import jdk.internal.org.objectweb.asm.Handle;
import jdk.internal.org.objectweb.asm.Opcodes;
import jdk.internal.org.objectweb.asm.Type;
import jdk.internal.org.objectweb.asm.tree.AbstractInsnNode;
import jdk.internal.org.objectweb.asm.tree.ClassNode;
import jdk.internal.org.objectweb.asm.tree.FieldInsnNode;
import jdk.internal.org.objectweb.asm.tree.InvokeDynamicInsnNode;
import jdk.internal.org.objectweb.asm.tree.JumpInsnNode;
import jdk.internal.org.objectweb.asm.tree.LineNumberNode;
import jdk.internal.org.objectweb.asm.tree.MethodInsnNode;
import jdk.internal.org.objectweb.asm.tree.MethodNode;
import jdk.internal.org.objectweb.asm.tree.TypeInsnNode;
import jdk.internal.org.objectweb.asm.tree.analysis.Analyzer;
import jdk.internal.org.objectweb.asm.tree.analysis.AnalyzerException;
import jdk.internal.org.objectweb.asm.tree.analysis.Frame;
import jdk.internal.org.objectweb.asm.tree.analysis.SourceInterpreter;
import jdk.internal.org.objectweb.asm.tree.analysis.SourceValue;

/**
 * No list is changed while it is gone through. A move that strikes everyone it holds can end itself from inside that loop: a blow that is
 * answered (thorns, a counter) kills the striker, the death lets go of the striker's fruit, and letting go empties the very list the loop
 * is on, which stops the server. Such a change is out of sight of the loop, behind the game's own events, so it is looked for here: every
 * loop over a collection held in a field, everything its body can reach through the mod's own calls and through the events the game raises
 * for what it does (a blow, a death, a removal, a new entity, a change of size or dimension), and whether any of that changes the same
 * collection. A loop over a copy is safe. The server's side of the jar is checked; the build fails on any it finds.
 *
 * <p>Usage: LoopVerify output.jar
 */
public final class LoopVerify {
    static final Map<String, ClassNode> CLASSES = new HashMap<>();
    static final Map<String, Set<String>> CALLS = new HashMap<>();
    static final Map<String, Set<String>> SUBCLASSES = new HashMap<>();
    static final Map<String, Set<String>> HANDLERS = new HashMap<>();
    /** What the game raises for a call of its own: hurt, die, kill, discard, remove, addFreshEntity, drop, refreshDimensions, heal, teleportTo. */
    static final Map<String, List<String>> RAISES = Map.of(
        "m_6469_", List.of("LivingAttackEvent", "LivingHurtEvent", "LivingDamageEvent", "LivingDeathEvent", "LivingKnockBackEvent"),
        "m_6667_", List.of("LivingDeathEvent"), "m_6074_", List.of("LivingDeathEvent"),
        "m_146870_", List.of("EntityLeaveLevelEvent"), "m_142687_", List.of("EntityLeaveLevelEvent"),
        "m_7967_", List.of("EntityJoinLevelEvent"), "m_36176_", List.of("ItemTossEvent"), "m_6210_", List.of("EntityEvent$Size"),
        "m_5634_", List.of("LivingHealEvent"), "m_8999_", List.of("PlayerEvent$PlayerChangedDimensionEvent"));
    static final Set<String> VIEWS = Set.of("iterator", "entrySet", "values", "keySet");
    static final Set<String> CHANGES = Set.of("remove", "clear", "put", "add", "addAll", "addLast", "addFirst", "removeAll", "retainAll",
        "computeIfAbsent", "putIfAbsent", "removeIf", "merge", "compute", "poll", "push", "pop", "offer", "removeFirst", "removeLast", "putAll");

    record Loop(String method, String field, Set<String> body, int line) {
    }

    static String declared(String owner, String key) {
        for (String at = owner; at != null && CLASSES.containsKey(at); at = CLASSES.get(at).superName) {
            for (MethodNode m : CLASSES.get(at).methods) {
                if ((m.name + m.desc).equals(key)) {
                    return at + "." + key;
                }
            }
        }
        return null;
    }

    /** The mod's own methods {@code insn} can run: the one it names, those that override it, and the handlers of what it raises. */
    static Set<String> runs(AbstractInsnNode insn) {
        Set<String> out = new LinkedHashSet<>();
        if (insn instanceof MethodInsnNode call) {
            String key = call.name + call.desc;
            String named = declared(call.owner, key);
            if (named != null) {
                out.add(named);
            }
            if (call.getOpcode() != Opcodes.INVOKESTATIC && call.getOpcode() != Opcodes.INVOKESPECIAL && CLASSES.containsKey(call.owner)) {
                Deque<String> next = new ArrayDeque<>(List.of(call.owner));
                Set<String> seen = new HashSet<>();
                while (!next.isEmpty()) {
                    String at = next.poll();
                    if (seen.add(at)) {
                        for (MethodNode m : CLASSES.get(at).methods) {
                            if ((m.name + m.desc).equals(key)) {
                                out.add(at + "." + key);
                            }
                        }
                        next.addAll(SUBCLASSES.getOrDefault(at, Set.of()));
                    }
                }
            }
            for (String event : RAISES.getOrDefault(call.name, List.of())) {
                out.addAll(HANDLERS.getOrDefault(event, Set.of()));
            }
        } else if (insn instanceof InvokeDynamicInsnNode lambda) {
            for (Object arg : lambda.bsmArgs) {
                if (arg instanceof Handle handle) {
                    String named = declared(handle.getOwner(), handle.getName() + handle.getDesc());
                    if (named != null) {
                        out.add(named);
                    }
                }
            }
        }
        return out;
    }

    static final class Followed extends SourceInterpreter {
        Followed() {
            super(Opcodes.ASM8);
        }

        @Override
        public SourceValue copyOperation(AbstractInsnNode insn, SourceValue value) {
            return value;
        }

        @Override
        public SourceValue unaryOperation(AbstractInsnNode insn, SourceValue value) {
            return insn.getOpcode() == Opcodes.CHECKCAST ? value : super.unaryOperation(insn, value);
        }
    }

    /** The collection field the value at {@code at} of the stack was read from, or null; a field of an object made in this method is not held yet. */
    static String field(MethodNode method, Frame<SourceValue>[] frames, Frame<SourceValue> frame, int at) {
        for (AbstractInsnNode source : frame.getStack(at).insns) {
            if (!(source instanceof FieldInsnNode read) || !read.desc.startsWith("Ljava/util/")) {
                continue;
            }
            if (read.getOpcode() == Opcodes.GETSTATIC) {
                return read.owner + "." + read.name;
            }
            if (read.getOpcode() == Opcodes.GETFIELD) {
                Frame<SourceValue> then = frames[method.instructions.indexOf(read)];
                Set<AbstractInsnNode> owner = then == null ? Set.of() : then.getStack(then.getStackSize() - 1).insns;
                if (owner.isEmpty() || !owner.stream().allMatch(o -> o instanceof TypeInsnNode t && t.getOpcode() == Opcodes.NEW)) {
                    return read.owner + "." + read.name;
                }
            }
        }
        return null;
    }

    static String brief(String method) {
        String named = method.contains("(") ? method.substring(0, method.indexOf('(')) : method;
        return named.substring(named.lastIndexOf('/') + 1);
    }

    static void read(Path jar) throws Exception {
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            for (ZipEntry entry : java.util.Collections.list(zip.entries())) {
                if (entry.getName().endsWith(".class")) {
                    ClassNode node = new ClassNode();
                    new ClassReader(zip.getInputStream(entry).readAllBytes()).accept(node, 0);
                    CLASSES.put(node.name, node);
                }
            }
        }
        for (ClassNode node : CLASSES.values()) {
            SUBCLASSES.computeIfAbsent(node.superName, k -> new HashSet<>()).add(node.name);
            for (String above : node.interfaces) {
                SUBCLASSES.computeIfAbsent(above, k -> new HashSet<>()).add(node.name);
            }
            for (MethodNode method : node.methods) {
                Type[] taken = Type.getArgumentTypes(method.desc);
                if (method.visibleAnnotations != null && taken.length == 1 && taken[0].getSort() == Type.OBJECT
                    && method.visibleAnnotations.stream().anyMatch(a -> a.desc.equals(Guarded.SUBSCRIBE))) {
                    String event = taken[0].getInternalName();
                    HANDLERS.computeIfAbsent(event.substring(event.lastIndexOf('/') + 1), k -> new LinkedHashSet<>())
                        .add(node.name + "." + method.name + method.desc);
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        read(Path.of(args[0]));
        Map<String, Set<String>> changed = new HashMap<>();
        List<Loop> loops = new ArrayList<>();
        for (ClassNode node : CLASSES.values()) {
            for (MethodNode method : node.methods) {
                scan(node, method, changed, loops);
            }
        }
        Set<String> found = new TreeSet<>();
        int checked = 0;
        for (Loop loop : loops) {
            if (!loop.method.contains("/client/")) {
                checked++;
                follow(loop, changed, found);
            }
        }
        if (checked < 100) {
            throw new AssertionError("only " + checked + " loops over held collections found: the check no longer sees them");
        }
        if (!found.isEmpty()) {
            throw new AssertionError(found.size() + " loop(s) whose own body can change what they go through (loop over a copy):\n  "
                + String.join("\n  ", found));
        }
        System.out.println("LoopVerify: " + checked + " loops over held collections, none changed from inside");
    }

    static void scan(ClassNode node, MethodNode method, Map<String, Set<String>> changed, List<Loop> loops) {
        String id = node.name + "." + method.name + method.desc;
        Set<String> calls = CALLS.computeIfAbsent(id, k -> new LinkedHashSet<>());
        for (AbstractInsnNode insn : method.instructions) {
            calls.addAll(runs(insn));
        }
        Frame<SourceValue>[] frames;
        try {
            frames = new Analyzer<>(new Followed()).analyze(node.name, method);
        } catch (AnalyzerException e) {
            throw new AssertionError(id + " cannot be read", e);
        }
        int line = 0;
        for (int k = 0; k < method.instructions.size(); k++) {
            AbstractInsnNode insn = method.instructions.get(k);
            if (insn instanceof LineNumberNode number) {
                line = number.line;
            }
            if (frames[k] == null || !(insn instanceof MethodInsnNode call) || call.getOpcode() == Opcodes.INVOKESTATIC
                || !call.owner.startsWith("java/util/")) {
                continue;
            }
            int at = frames[k].getStackSize() - 1 - Type.getArgumentTypes(call.desc).length;
            String field = at < 0 ? null : field(method, frames, frames[k], at);
            if (field == null) {
                continue;
            }
            if (CHANGES.contains(call.name)) {
                changed.computeIfAbsent(id, z -> new TreeSet<>()).add(field);
            }
            if (call.name.equals("forEach") || call.name.equals("removeIf")) {
                Set<String> body = new LinkedHashSet<>();
                for (AbstractInsnNode source : frames[k].getStack(frames[k].getStackSize() - 1).insns) {
                    body.addAll(runs(source));
                }
                loops.add(new Loop(id, field, body, line));
            } else if (VIEWS.contains(call.name)) {
                Set<String> body = body(method, k);
                if (body != null) {
                    loops.add(new Loop(id, field, body, line));
                }
            }
        }
    }

    /** What the loop the view at {@code k} feeds can run, or null if it feeds none (or a copy of it is gone through instead). */
    static Set<String> body(MethodNode method, int k) {
        int head = -1;
        for (int j = k + 1; j < method.instructions.size() && j < k + 14 && head < 0; j++) {
            if (method.instructions.get(j) instanceof MethodInsnNode call) {
                if (call.name.equals("hasNext")) {
                    head = j;
                } else if (call.name.equals("<init>") || call.name.equals("copyOf") || call.name.equals("addAll")) {
                    return null;
                }
            }
        }
        if (head < 0) {
            return null;
        }
        int end = head;
        for (int j = head; j < method.instructions.size(); j++) {
            if (method.instructions.get(j) instanceof JumpInsnNode jump) {
                int to = method.instructions.indexOf(jump.label);
                if (to <= head && to > k) {
                    end = j;
                }
            }
        }
        Set<String> body = new LinkedHashSet<>();
        for (int j = head; j < end; j++) {
            body.addAll(runs(method.instructions.get(j)));
        }
        return body;
    }

    static void follow(Loop loop, Map<String, Set<String>> changed, Set<String> found) {
        Map<String, String> from = new HashMap<>();
        Deque<String> next = new ArrayDeque<>();
        for (String first : loop.body) {
            if (from.putIfAbsent(first, "") == null) {
                next.add(first);
            }
        }
        while (!next.isEmpty()) {
            String at = next.poll();
            if (changed.getOrDefault(at, Set.of()).contains(loop.field)) {
                StringBuilder way = new StringBuilder();
                for (String step = at; !step.isEmpty(); step = from.get(step)) {
                    way.insert(0, " > " + brief(step));
                }
                found.add(brief(loop.method) + ":" + loop.line + " over " + brief(loop.field) + way);
                return;
            }
            for (String call : CALLS.getOrDefault(at, Set.of())) {
                if (from.putIfAbsent(call, at) == null) {
                    next.add(call);
                }
            }
        }
    }
}
