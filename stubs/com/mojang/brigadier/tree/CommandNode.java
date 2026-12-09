package com.mojang.brigadier.tree;

// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
public abstract class CommandNode<S> {
    public java.util.Collection<CommandNode<S>> getChildren() { throw new UnsupportedOperationException(); }
    public java.util.function.Predicate<S> getRequirement() { throw new UnsupportedOperationException(); }
    public com.mojang.brigadier.Command<S> getCommand() { throw new UnsupportedOperationException(); }
    public String getName() { throw new UnsupportedOperationException(); }
    public abstract com.mojang.brigadier.builder.ArgumentBuilder<S, ?> createBuilder();
}
