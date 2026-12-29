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
import jdk.internal.org.objectweb.asm.tree.FieldInsnNode;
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
 * <p>So is everything else the game calls the mod by in the middle of its own work: how a creature or a ship is written and read (a failure
 * there and the game lets go of it for good), struck, falls and carries its riders, what an item, an effect, a sound, a mote and a posed
 * player's animation do, and what a menu hears. What gives an answer gives the harmless one: not hurt, not handled, the stack as it was.
 *
 * <p>Everything that is drawn (a renderer, a layer, a menu, an overlay, a drawing event) is marked before it begins and put back to that mark
 * when it fails (com.hexhaki.piece.client.DrawGuard): a picture given up half way leaves the renderer's state open, which fails worse later.
 *
 * <p>Left as they are: the handlers of the start-up's registrations (a mod that could not register must say so at once).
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
    static final String DRAW_GUARD = "com/hexhaki/piece/client/DrawGuard";
    private static final String POSES = "Lcom/mojang/blaze3d/vertex/PoseStack;";
    private static final String GRAPHICS = "Lnet/minecraft/client/gui/GuiGraphics;";
    private static final String STACK = "Lnet/minecraft/world/item/ItemStack;";
    /**
     * What else the game calls that gives no answer, by name and the end of its description: Entity's addAdditionalSaveData, readAdditionalSaveData,
     * positionRider, removePassenger and push, LivingEntity's die, tickDeath, dropCustomDeathLoot and pushEntities, MobEffect.applyEffectTick, a
     * container's stopOpen, a sound's and a particle's tick, a screen's init, tick, onClose and removed, an item's tooltip, a posed player's tick and
     * set up.
     */
    static final Set<String> CALLED = Set.of("m_7380_(Lnet/minecraft/nbt/CompoundTag;)V", "m_7378_(Lnet/minecraft/nbt/CompoundTag;)V",
        "m_19956_(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity$MoveFunction;)V", "m_20351_(Lnet/minecraft/world/entity/Entity;)V",
        "m_7340_(Lnet/minecraft/world/entity/Entity;)V", "m_6667_(Lnet/minecraft/world/damagesource/DamageSource;)V", "m_6153_()V",
        "m_7472_(Lnet/minecraft/world/damagesource/DamageSource;IZ)V", "m_6138_()V", "m_6742_(Lnet/minecraft/world/entity/LivingEntity;I)V",
        "m_5785_(Lnet/minecraft/world/entity/player/Player;)V", "m_7788_()V", "m_5989_()V", "m_7856_()V", "m_86600_()V", "m_7379_()V", "m_7861_()V",
        "m_7373_(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Ljava/util/List;Lnet/minecraft/world/item/TooltipFlag;)V");
    /** What it calls for an answer: Entity.hurt and interact, Item.finishUsingItem and use, what a menu hears of keys and clicks, a pose. */
    static final Set<String> ASKED = Set.of("m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z",
        "m_6096_(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
        "m_5922_(" + STACK + "Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)" + STACK,
        "m_7203_(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)"
            + "Lnet/minecraft/world/InteractionResultHolder;", "m_5534_(CI)Z", "m_6050_(DDD)Z", "m_6348_(DDI)Z", "m_6375_(DDI)Z", "m_7933_(III)Z", "m_7979_(DDIDD)Z",
        "get3DTransform(Ljava/lang/String;Ldev/kosmx/playerAnim/api/TransformType;FLdev/kosmx/playerAnim/core/util/Vec3f;)"
            + "Ldev/kosmx/playerAnim/core/util/Vec3f;");
    /** What is drawn: EntityRenderer.render and renderNameTag, RenderLayer.render, renderByItem, a screen's and an overlay's render. */
    static final Set<String> DRAWN = Set.of("m_7392_", "m_7649_", "m_6494_", "m_108829_", "m_88315_");
    private static final String OVERLAY = "Lnet/minecraftforge/client/gui/overlay/ForgeGui;" + GRAPHICS + "FII)V";
    /** The drawing events, and those of the client that draw nothing. */
    static final Set<String> DRAWING = Set.of("RenderLevelStageEvent", "RenderHandEvent", "RenderArmEvent", "RenderNameTagEvent", "RenderPlayerEvent",
        "RenderLivingEvent", "RenderGuiOverlayEvent", "RenderGuiEvent", "CustomizeGuiOverlayEvent");
    static final Set<String> HEARD = Set.of("ClientPlayerNetworkEvent", "InputEvent", "MovementInputUpdateEvent", "ViewportEvent", "ComputeFovModifierEvent",
        "ScreenEvent", "ClientChatReceivedEvent");
    /** The game's own creatures the mod's are built on. */
    static final Set<String> CREATURES = Set.of("net/minecraft/world/entity/PathfinderMob", "net/minecraft/world/entity/animal/WaterAnimal",
        "net/minecraft/world/entity/Mob", "net/minecraft/world/entity/monster/Monster", "net/minecraft/world/entity/animal/Animal",
        "net/minecraft/world/entity/TamableAnimal");

    /** Whether a handler of {@code event} (an internal name) is guarded. */
    static boolean guarded(String event) {
        if (event.startsWith("net/minecraftforge/event/TickEvent$")) {
            return true;
        }
        if (event.startsWith("net/minecraftforge/client/event/sound/")) {
            return !event.endsWith("/SoundEngineLoadEvent");
        }
        String client = client(event);
        return event.startsWith("net/minecraftforge/event/entity/") && !event.endsWith("CreationEvent")
            || event.startsWith("net/minecraftforge/event/level/")
            || event.startsWith("net/minecraftforge/event/server/Server")
            || HEARD.contains(client) || DRAWING.contains(client);
    }

    /** The client event {@code event} is, or is one of: its outermost class's plain name; empty for any other. */
    private static String client(String event) {
        String from = "net/minecraftforge/client/event/";
        String name = event.startsWith(from) ? event.substring(from.length()) : "";
        return name.contains("$") ? name.substring(0, name.indexOf('$')) : name;
    }

    /** Whether {@code method} draws, so that where it began is marked and what it leaves open is closed. */
    static boolean draws(MethodNode method) {
        if (method.desc.endsWith(OVERLAY)) {
            return true;
        }
        if ((method.access & ACC_STATIC) == 0) {
            return DRAWN.contains(method.name) && (method.desc.contains(POSES) || method.desc.contains(GRAPHICS));
        }
        Type[] taken = Type.getArgumentTypes(method.desc);
        return taken.length == 1 && taken[0].getSort() == Type.OBJECT && (DRAWING.contains(client(taken[0].getInternalName()))
            || taken[0].getInternalName().equals("net/minecraftforge/event/TickEvent$RenderTickEvent"));
    }

    /** Whether {@code node} is an animation a player is posed by (the library's own names, which others bear too). */
    private static boolean poses(ClassNode node) {
        return node.superName != null && node.superName.startsWith("dev/kosmx/playerAnim/")
            || node.interfaces.stream().anyMatch(name -> name.startsWith("dev/kosmx/playerAnim/api/layered/"));
    }

    static boolean wanted(ClassNode node, MethodNode method) {
        if ((method.access & (ACC_ABSTRACT | ACC_NATIVE | ACC_BRIDGE)) != 0 || method.name.endsWith(BODY) || node.name.equals(DRAW_GUARD)
            || node.superName != null && node.superName.startsWith("net/minecraft/client/particle/")) {
            return false; // (a speck of blood only falls and fades)
        }
        String key = method.name + method.desc;
        if (method.desc.endsWith(OVERLAY)) {
            return true;
        }
        if ((method.access & ACC_STATIC) == 0) {
            return TICKS.contains(key) || CARRIED.equals(key) || CALLED.contains(key) || ASKED.contains(key) || draws(method)
                || poses(node) && (key.equals("tick()V") || key.equals("setupAnim(F)V"));
        }
        if (!method.desc.endsWith(")V")) {
            return false;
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

    /**
     * The method under {@code method}'s name: its body called inside a catch that hands what it throws to the guard. A drawn one marks where it
     * begins, and hands that on too.
     */
    static MethodNode outer(ClassNode node, MethodNode method) {
        MethodNode outer = new MethodNode(method.access & ~(method.name.startsWith("lambda$") ? 0 : ACC_SYNTHETIC), method.name, method.desc, method.signature,
            method.exceptions == null ? null : method.exceptions.toArray(String[]::new));
        outer.visibleAnnotations = method.visibleAnnotations;
        outer.invisibleAnnotations = method.invisibleAnnotations;
        boolean fixed = (method.access & ACC_STATIC) != 0;
        boolean drawn = draws(method);
        Type[] taken = Type.getArgumentTypes(method.desc);
        Type gives = Type.getReturnType(method.desc);
        List<Object> locals = new ArrayList<>();
        int[] slots = new int[taken.length];
        int slot = 0;
        if (!fixed) {
            locals.add(node.name);
            slot++;
        }
        int canvas = -1;
        for (int k = 0; k < taken.length; k++) {
            slots[k] = slot;
            slot += taken[k].getSize();
            locals.add(kind(taken[k]));
            if (canvas < 0 && (taken.length == 1 || taken[k].getDescriptor().equals(POSES) || taken[k].getDescriptor().equals(GRAPHICS))) {
                canvas = slots[k];
            }
        }
        int mark = slot;
        LabelNode start = new LabelNode();
        LabelNode end = new LabelNode();
        LabelNode caught = new LabelNode();
        if (drawn) {
            outer.instructions.add(new VarInsnNode(ALOAD, canvas));
            outer.instructions.add(new MethodInsnNode(INVOKESTATIC, DRAW_GUARD, "mark", "(Ljava/lang/Object;)Ljava/lang/Object;", false));
            outer.instructions.add(new VarInsnNode(ASTORE, mark));
            locals.add("java/lang/Object");
            slot++;
        }
        outer.instructions.add(start);
        if (!fixed) {
            outer.instructions.add(new VarInsnNode(ALOAD, 0));
        }
        for (int k = 0; k < taken.length; k++) {
            outer.instructions.add(new VarInsnNode(taken[k].getOpcode(ILOAD), slots[k]));
        }
        outer.instructions.add(new MethodInsnNode(fixed ? INVOKESTATIC : INVOKESPECIAL, node.name, method.name + BODY, method.desc, false));
        outer.instructions.add(end);
        outer.instructions.add(new InsnNode(gives.getOpcode(IRETURN)));
        outer.instructions.add(caught);
        outer.instructions.add(drawn ? new FrameNode(F_FULL, locals.size(), locals.toArray(), 1, new Object[] {"java/lang/Throwable"})
            : new FrameNode(F_SAME1, 0, null, 1, new Object[] {"java/lang/Throwable"}));
        outer.instructions.add(new LdcInsnNode(node.name.substring(node.name.lastIndexOf('/') + 1) + "." + method.name));
        if (drawn) {
            outer.instructions.add(new VarInsnNode(ALOAD, canvas));
            outer.instructions.add(new VarInsnNode(ALOAD, mark));
            outer.instructions.add(new MethodInsnNode(INVOKESTATIC, DRAW_GUARD, "failed",
                "(Ljava/lang/Throwable;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V", false));
        } else {
            outer.instructions.add(new MethodInsnNode(INVOKESTATIC, GUARD, "failed", "(Ljava/lang/Throwable;Ljava/lang/String;)V", false));
        }
        answer(outer, gives, taken, slots);
        outer.instructions.add(new InsnNode(gives.getOpcode(IRETURN)));
        outer.tryCatchBlocks.add(new TryCatchBlockNode(start, end, caught, "java/lang/Throwable"));
        outer.maxLocals = slot;
        outer.maxStack = Math.max(4, slot);
        return outer;
    }

    /** How a frame names an argument of {@code type}. */
    private static Object kind(Type type) {
        return switch (type.getSort()) {
            case Type.BOOLEAN, Type.CHAR, Type.BYTE, Type.SHORT, Type.INT -> INTEGER;
            case Type.FLOAT -> FLOAT;
            case Type.LONG -> LONG;
            case Type.DOUBLE -> DOUBLE;
            default -> type.getInternalName();
        };
    }

    /** The harmless answer of a method that failed: false, an argument given back (the stack used, the pose as it came), or the game's "pass". */
    private static void answer(MethodNode outer, Type gives, Type[] taken, int[] slots) {
        if (gives.getSort() == Type.VOID) {
            return;
        }
        if (gives.getSort() == Type.BOOLEAN) {
            outer.instructions.add(new InsnNode(ICONST_0));
            return;
        }
        String result = "net/minecraft/world/InteractionResult";
        if (gives.getInternalName().equals(result)) {
            outer.instructions.add(new FieldInsnNode(GETSTATIC, result, "PASS", "L" + result + ";"));
            return;
        }
        if (gives.getInternalName().equals(result + "Holder")) {
            outer.instructions.add(new VarInsnNode(ALOAD, slots[1]));
            outer.instructions.add(new VarInsnNode(ALOAD, slots[2]));
            outer.instructions.add(new MethodInsnNode(INVOKESTATIC, GUARD, "passed",
                "(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)L" + result + "Holder;", false));
            return;
        }
        for (int k = 0; k < taken.length; k++) {
            if (taken[k].equals(gives)) {
                outer.instructions.add(new VarInsnNode(ALOAD, slots[k]));
                return;
            }
        }
        throw new AssertionError("no harmless answer for " + gives);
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
