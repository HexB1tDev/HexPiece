// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.client.event;

public abstract class ViewportEvent extends net.minecraftforge.eventbus.api.Event {
    public double getPartialTick() { throw new UnsupportedOperationException(); }
    /** 3.6.8 */ public net.minecraft.client.Camera getCamera() { throw new UnsupportedOperationException(); }

    public static class ComputeCameraAngles extends ViewportEvent {
        public float getYaw() { throw new UnsupportedOperationException(); }
        public void setYaw(float yaw) { throw new UnsupportedOperationException(); }
        public float getPitch() { throw new UnsupportedOperationException(); }
        public void setPitch(float pitch) { throw new UnsupportedOperationException(); }
        public float getRoll() { throw new UnsupportedOperationException(); }
        public void setRoll(float roll) { throw new UnsupportedOperationException(); }
    }

    /** 2.3.6: the field of view this frame (the original's ImpactClient reads and sets it). */
    public static class ComputeFov extends ViewportEvent {
        public double getFOV() { throw new UnsupportedOperationException(); }
        /** 2.3.6: the world's view (true) or the hand's (false) */ public boolean usedConfiguredFov() { throw new UnsupportedOperationException(); }
        /** 3.4.3: Sky Road's view a little wider at speed (proven in verify/hexghoul-allowlist.txt) */ public void setFOV(double fov) { throw new UnsupportedOperationException(); }
    }

    /** The fog's and the horizon's colour this frame. */
    public static class ComputeFogColor extends ViewportEvent {
        public float getRed() { throw new UnsupportedOperationException(); }
        public void setRed(float red) { throw new UnsupportedOperationException(); }
        public float getGreen() { throw new UnsupportedOperationException(); }
        public void setGreen(float green) { throw new UnsupportedOperationException(); }
        public float getBlue() { throw new UnsupportedOperationException(); }
        public void setBlue(float blue) { throw new UnsupportedOperationException(); }
    }

    /** 1.3.40: Clear Sight pushes the fog back (cancelled for the change to take). */
    public static class RenderFog extends ViewportEvent {
        public net.minecraft.world.level.material.FogType getType() { throw new UnsupportedOperationException(); }
        public float getFarPlaneDistance() { throw new UnsupportedOperationException(); }
        public void setFarPlaneDistance(float distance) { throw new UnsupportedOperationException(); }
    }
}
