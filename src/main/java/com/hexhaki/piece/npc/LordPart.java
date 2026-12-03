package com.hexhaki.piece.npc;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;

/**
 * 4.9.2 (the owner: "the sea beasts hitbox have to be the size of the entire body"): one stretch of a Lord of the Coast's body, a box
 * as thick as the body there (Forge's multipart parts, as the Ender Dragon's): its body trails sixty to ninety blocks behind its head,
 * but its own box is only round its head, so a blow at its body struck the water. Each part is laid along the way its head swam
 * (LordOfTheCoast.placeParts, both sides), is hit as any body is (it can be picked: a player's blow finds it) and passes every blow to
 * the Lord. It is never saved nor sent: its Lord makes and moves it.
 */
public final class LordPart extends net.minecraftforge.entity.PartEntity<LordOfTheCoast> {
    private EntityDimensions size;
    private float width;
    private float height;

    LordPart(LordOfTheCoast parent, float width, float height) {
        super(parent);
        this.width = width;
        this.height = height;
        this.size = EntityDimensions.m_20395_(width, height);
        this.m_6210_();
    }

    /** Its box made {@code width} by {@code height} (the body's thickness there). */
    void resize(float width, float height) {
        if (Math.abs(width - this.width) > 0.05F || Math.abs(height - this.height) > 0.05F) {
            this.width = width;
            this.height = height;
            this.size = EntityDimensions.m_20395_(width, height);
            this.m_6210_();
        }
    }

    @Override
    protected void m_8097_() {
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
    }

    @Override
    public boolean m_6087_() {
        return true;
    }

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        return this.getParent().m_6469_(source, amount);
    }

    @Override
    public boolean m_7306_(Entity other) {
        return this == other || this.getParent() == other;
    }

    @Override
    public EntityDimensions m_6972_(Pose pose) {
        return this.size;
    }
}
