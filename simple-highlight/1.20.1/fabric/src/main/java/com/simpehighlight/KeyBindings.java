package com.simpehighlight;

import net.minecraft.client.KeyMapping;

public class KeyBindings {
    public static final String KEY_CATEGORY = "key.categories.simpehighlight";

    // GLFW_KEY_EQUAL is 61 ('=')
    public static final KeyMapping OPEN_GUI_KEY = new KeyMapping("key.simpehighlight.open_gui", 61, KEY_CATEGORY);

    // GLFW_KEY_H is 72 ('H')
    public static final KeyMapping HIGHLIGHT_MOBS_KEY = new KeyMapping("key.simpehighlight.highlight_mobs", 72, KEY_CATEGORY);
}
