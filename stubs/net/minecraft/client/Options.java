// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.client;

public class Options {
    /** keyUse */ public KeyMapping f_92095_;
    /** keyJump (1.0.20: the launcher is M1 with jump held) */ public KeyMapping f_92089_;
    /** keyShift */ public KeyMapping f_92090_;
    /** keyAttack */ public KeyMapping f_92096_;
    /** keyUp (forward, W) */ public KeyMapping f_92085_;
    /** keySprint (1.0.29: Centipede Dominion rushes) */ public KeyMapping f_92091_;
    /** keyDown (back, S) */ public KeyMapping f_92087_;
    /** screenEffectScale (Distortion Effects) */ public OptionInstance<Double> m_231924_() { throw new UnsupportedOperationException(); }
    /** fovEffectScale */ public OptionInstance<Double> m_231925_() { throw new UnsupportedOperationException(); }
    /** particles (ParticleStatus: ALL, DECREASED, MINIMAL) */ public OptionInstance<?> m_231929_() { throw new UnsupportedOperationException(); }
    /** getSoundSourceVolume */ public float m_92147_(net.minecraft.sounds.SoundSource source) { throw new UnsupportedOperationException(); }
    /** getCameraType */ public CameraType m_92176_() { throw new UnsupportedOperationException(); }
    /** save: options.txt written (2.7.1: the key layout's migration) */ public void m_92169_() { throw new UnsupportedOperationException(); }
    /** setCameraType (2.7.0: the dragon's view) */ public void m_92157_(CameraType type) { throw new UnsupportedOperationException(); }
    /** keyInventory (6.9.2) */ public KeyMapping f_92092_;
    /** keySwapOffhand (6.9.2) */ public KeyMapping f_92093_;
    /** keyDrop (6.9.2) */ public KeyMapping f_92094_;
    /** keyPickItem (6.9.2) */ public KeyMapping f_92097_;
    /** keyHotbarSlots (6.9.2) */ public KeyMapping[] f_92056_;
    /** getEffectiveRenderDistance, in chunks (1.2.1) */ public int m_193772_() { throw new UnsupportedOperationException(); }
}
