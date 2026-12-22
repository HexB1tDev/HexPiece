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
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import jdk.internal.org.objectweb.asm.ClassReader;
import jdk.internal.org.objectweb.asm.Opcodes;
import jdk.internal.org.objectweb.asm.Type;
import jdk.internal.org.objectweb.asm.tree.AnnotationNode;
import jdk.internal.org.objectweb.asm.tree.ClassNode;
import jdk.internal.org.objectweb.asm.tree.FrameNode;
import jdk.internal.org.objectweb.asm.tree.InsnNode;
import jdk.internal.org.objectweb.asm.tree.LabelNode;
import jdk.internal.org.objectweb.asm.tree.LdcInsnNode;
import jdk.internal.org.objectweb.asm.tree.MethodInsnNode;
import jdk.internal.org.objectweb.asm.tree.MethodNode;
import jdk.internal.org.objectweb.asm.tree.TryCatchBlockNode;
import jdk.internal.org.objectweb.asm.tree.VarInsnNode;

/**
 * A failure inside the mod never stops the game: every handler of a game event, every creature's tick and every item's tick is given a
 * catch round it that reports the failure (com.hexhaki.piece.Guard) and goes on. The method keeps its name, its description and its
 * annotations and calls its old body, moved beside it as {@code name$body}. A creature built straight on one of the game's own that has no
 * tick of its own is given one, so what its goals and its movement throw is caught too.
 *
 * <p>Left as they are: the handlers of the drawing events (a picture given up half way leaves the renderer's state open, which fails worse
 * later) and of the start-up's registrations (a mod that could not register must say so at once).
 *
 * <p>Usage: Guarded classes-dir list.txt (guards the classes in place, their names added to the list) or Guarded --check output.jar.
 */
public final class Guarded implements Opcodes {
    static final String GUARD = "com/hexhaki/piece/Guard";
    static final String BODY = "$body";
    static final String SUBSCRIBE = "Lnet/minecraftforge/eventbus/api/SubscribeEvent;";
    /** Entity.tick, Mob.customServerAiStep, LivingEntity.aiStep. */
    static final Set<String> TICKS = Set.of("m_8119_()V", "m_8024_()V", "m_8107_()V");
    /** Item.inventoryTick(ItemStack, Level, Entity, int, boolean). */
    static final String CARRIED = "m_6883_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;IZ)V";
    /** The game's own creatures the mod's are built on. */
    static final Set<String> CREATURES = Set.of("net/minecraft/world/entity/PathfinderMob", "net/minecraft/world/entity/animal/WaterAnimal",
        "net/minecraft/world/entity/Mob", "net/minecraft/world/entity/monster/Monster", "net/minecraft/world/entity/animal/Animal",
        "net/minecraft/world/entity/TamableAnimal");

    /** Whether a handler of {@code event} (an internal name) is guarded. */
    static boolean guarded(String event) {
        if (event.startsWith("net/minecraftforge/event/TickEvent$")) {
            return !event.endsWith("$RenderTickEvent");
        }
        return event.startsWith("net/minecraftforge/event/entity/") && !event.endsWith("CreationEvent")
            || event.startsWith("net/minecraftforge/event/level/")
            || event.startsWith("net/minecraftforge/event/server/ServerStop")
            || event.startsWith("net/minecraftforge/client/event/ClientPlayerNetworkEvent$");
    }

    static boolean wanted(ClassNode node, MethodNode method) {
        if ((method.access & (ACC_ABSTRACT | ACC_NATIVE)) != 0 || !method.desc.endsWith(")V")) {
            return false;
        }
        if ((method.access & ACC_STATIC) == 0) {
            String key = method.name + method.desc;
            return TICKS.contains(key) || CARRIED.equals(key);
        }
        if (method.visibleAnnotations == null) {
            return false;
        }
        for (AnnotationNode annotation : method.visibleAnnotations) {
            Type[] taken = Type.getArgumentTypes(method.desc);
            if (annotation.desc.equals(SUBSCRIBE) && taken.length == 1 && taken[0].getSort() == Type.OBJECT) {
                return guarded(taken[0].getInternalName());
            }
        }
        return false;
    }

    static boolean has(ClassNode node, String name, String desc) {
        return node.methods.stream().anyMatch(m -> m.name.equals(name) && m.desc.equals(desc));
    }

    /** Guards {@code node}'s methods; how many were. */
    static int guard(ClassNode node) {
        if ((node.access & ACC_INTERFACE) != 0 || node.name.equals(GUARD)) {
            return 0;
        }
        if (CREATURES.contains(node.superName) && !has(node, "m_8119_", "()V")) {
            MethodNode tick = new MethodNode(ACC_PUBLIC, "m_8119_", "()V", null, null);
            tick.instructions.add(new VarInsnNode(ALOAD, 0));
            tick.instructions.add(new MethodInsnNode(INVOKESPECIAL, node.superName, "m_8119_", "()V", false));
            tick.instructions.add(new InsnNode(RETURN));
            tick.maxStack = tick.maxLocals = 1;
            node.methods.add(tick);
        }
        int count = 0;
        List<MethodNode> methods = new ArrayList<>();
        for (MethodNode method : node.methods) {
            if (wanted(node, method) && !has(node, method.name + BODY, method.desc)) {
                methods.add(outer(node, method));
                method.name += BODY;
                method.access = method.access & ~(ACC_PUBLIC | ACC_PROTECTED | ACC_FINAL) | ACC_PRIVATE | ACC_SYNTHETIC;
                method.visibleAnnotations = null;
                method.invisibleAnnotations = null;
                count++;
            }
            methods.add(method);
        }
        node.methods.clear();
        node.methods.addAll(methods);
        return count;
    }

    /** The method under {@code method}'s name: its body called inside a catch that hands what it throws to the guard. */
    static MethodNode outer(ClassNode node, MethodNode method) {
        MethodNode outer = new MethodNode(method.access & ~ACC_SYNTHETIC, method.name, method.desc, method.signature,
            method.exceptions == null ? null : method.exceptions.toArray(String[]::new));
        outer.visibleAnnotations = method.visibleAnnotations;
        outer.invisibleAnnotations = method.invisibleAnnotations;
        boolean fixed = (method.access & ACC_STATIC) != 0;
        LabelNode start = new LabelNode();
        LabelNode end = new LabelNode();
        LabelNode caught = new LabelNode();
        outer.instructions.add(start);
        int slot = 0;
        if (!fixed) {
            outer.instructions.add(new VarInsnNode(ALOAD, slot++));
        }
        for (Type type : Type.getArgumentTypes(method.desc)) {
            outer.instructions.add(new VarInsnNode(type.getOpcode(ILOAD), slot));
            slot += type.getSize();
        }
        outer.instructions.add(new MethodInsnNode(fixed ? INVOKESTATIC : INVOKESPECIAL, node.name, method.name + BODY, method.desc, false));
        outer.instructions.add(end);
        outer.instructions.add(new InsnNode(RETURN));
        outer.instructions.add(caught);
        outer.instructions.add(new FrameNode(F_SAME1, 0, null, 1, new Object[] {"java/lang/Throwable"}));
        outer.instructions.add(new LdcInsnNode(node.name.substring(node.name.lastIndexOf('/') + 1) + "." + method.name));
        outer.instructions.add(new MethodInsnNode(INVOKESTATIC, GUARD, "failed", "(Ljava/lang/Throwable;Ljava/lang/String;)V", false));
        outer.instructions.add(new InsnNode(RETURN));
        outer.tryCatchBlocks.add(new TryCatchBlockNode(start, end, caught, "java/lang/Throwable"));
        outer.maxLocals = slot;
        outer.maxStack = Math.max(2, slot);
        return outer;
    }

    static ClassNode read(byte[] bytes) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        return node;
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            throw new IllegalArgumentException("Usage: Guarded classes-dir list.txt | Guarded --check output.jar");
        }
        if (args[0].equals("--check")) {
            check(Path.of(args[1]));
            return;
        }
        Path root = Path.of(args[0]);
        Path list = Path.of(args[1]);
        Set<String> names = new TreeSet<>(Files.exists(list) ? Files.readAllLines(list) : List.of());
        int[] total = {0};
        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(p -> p.toString().endsWith(".class")).toList();
        }
        for (Path file : files) {
            byte[] bytes = Files.readAllBytes(file);
            int[] count = {0};
            byte[] out = PiecePatch.transform(bytes, node -> count[0] = guard(node));
            if (count[0] > 0) {
                Files.write(file, out);
                names.add(root.relativize(file).toString().replace('\\', '/'));
                total[0] += count[0];
            }
        }
        Files.write(list, names);
        System.out.println("Guarded: " + total[0] + " of the expansion's handlers and ticks report a failure and go on");
    }

    /** Fails if anything that must be guarded in the built jar is not. */
    static void check(Path jar) throws IOException {
        List<String> open = new ArrayList<>();
        int closed = 0;
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            for (ZipEntry entry : java.util.Collections.list(zip.entries())) {
                if (!entry.getName().startsWith("com/hexhaki/") || !entry.getName().endsWith(".class")) {
                    continue;
                }
                ClassNode node = read(zip.getInputStream(entry).readAllBytes());
                if (CREATURES.contains(node.superName) && !has(node, "m_8119_", "()V")) {
                    open.add(node.name + " (no tick of its own)");
                }
                for (MethodNode method : node.methods) {
                    if (wanted(node, method)) {
                        if (has(node, method.name + BODY, method.desc) && method.tryCatchBlocks.size() == 1) {
                            closed++;
                        } else {
                            open.add(node.name + "." + method.name);
                        }
                    }
                }
            }
        }
        if (!open.isEmpty() || closed == 0) {
            throw new AssertionError(open.size() + " handler(s) or tick(s) could stop the game (" + closed + " guarded):\n  "
                + String.join("\n  ", open));
        }
        System.out.println("Guarded: " + closed + " handlers and ticks in the jar cannot stop the game");
    }
}
