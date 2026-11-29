package com.mobhighlight;

import net.minecraft.client.KeyMapping;

public class KeyBindings {
    public static final String KEY_CATEGORY = "key.categories.mobhighlight";

    // GLFW_KEY_EQUAL is 61 ('=')
    public static final KeyMapping OPEN_GUI_KEY = new KeyMapping("key.mobhighlight.open_gui", 61, KEY_CATEGORY);

    // GLFW_KEY_H is 72 ('H')
    public static final KeyMapping HIGHLIGHT_MOBS_KEY = new KeyMapping("key.mobhighlight.highlight_mobs", 72, KEY_CATEGORY);
}
