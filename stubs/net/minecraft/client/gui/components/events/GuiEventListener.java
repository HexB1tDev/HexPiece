// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.client.gui.components.events;

public interface GuiEventListener {
    /** mouseClicked */ default boolean m_6375_(double mouseX, double mouseY, int button) { throw new UnsupportedOperationException(); }
    /** mouseScrolled (1.3.41: the cookbook's pages turned by the wheel) */ default boolean m_6050_(double mouseX, double mouseY, double delta) { throw new UnsupportedOperationException(); }
    /** mouseReleased */ default boolean m_6348_(double mouseX, double mouseY, int button) { throw new UnsupportedOperationException(); }
    /** keyPressed */ default boolean m_7933_(int keyCode, int scanCode, int modifiers) { throw new UnsupportedOperationException(); }
    /** charTyped (5.0.5: a ship's name, a colour's hex) */ default boolean m_5534_(char codePoint, int modifiers) { throw new UnsupportedOperationException(); }
    /** mouseDragged (5.0.5: the colour picker, the flag's brush) */ default boolean m_7979_(double mouseX, double mouseY, int button, double dragX, double dragY) { throw new UnsupportedOperationException(); }
    /** keyReleased */ default boolean m_7920_(int keyCode, int scanCode, int modifiers) { throw new UnsupportedOperationException(); }
}
