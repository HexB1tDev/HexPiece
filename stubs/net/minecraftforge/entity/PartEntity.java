// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.entity;

/** Forge's part of a multipart entity (4.9.2: the Lord of the Coast's body). */
public abstract class PartEntity<T extends net.minecraft.world.entity.Entity> extends net.minecraft.world.entity.Entity {
    public PartEntity(T parent) {
        super(null, null);
        throw new UnsupportedOperationException();
    }

    public T getParent() {
        throw new UnsupportedOperationException();
    }
}
