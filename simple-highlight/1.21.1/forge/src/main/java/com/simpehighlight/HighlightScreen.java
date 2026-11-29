package com.simpehighlight;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.core.registries.BuiltInRegistries;

public class HighlightScreen extends Screen implements Button.OnPress {
    private final Screen parent;

    // Dimensions
    private static final int PANEL_WIDTH = 400;
    private static final int PANEL_HEIGHT = 270;
    private static final int ITEMS_PER_PAGE = 5;

    // Two Clean Navigation Tabs: All Mobs and Whitelist
    public enum Tab {
        ALL, WHITELIST
    }
    private Tab currentTab = Tab.ALL;

    // Widgets
    private EditBox searchBox;
    private Button clearBtn;
    private Button fillBtn;
    private Button tabAllBtn;
    private Button tabWlBtn;
    private Button toggleHighlightBtn;
    private Button targetWlBtn;
    private Button prevBtn;
    private Button nextBtn;
    private Button rangeBtn;
    private Button doneBtn;

    // Dynamic row buttons and mapping
    private final List<Button> rowButtons = new ArrayList<>();
    private final Map<Button, String> rowButtonEntityMap = new HashMap<>();

    // Target mob in crosshair
    private ResourceLocation targetedMobId = null;
    private String targetedMobName = null;

    // Entity lists
    private final List<String> allEntityIds = new ArrayList<>();
    private final List<String> filteredList = new ArrayList<>();
    private int page = 0;

    public HighlightScreen(Screen parent) {
        super(Component.literal("Simple Highlight"));
        this.parent = parent;
    }

    @Override
    public void init() {
        super.init();
        this.clearWidgets();
        this.rowButtons.clear();
        this.rowButtonEntityMap.clear();

        // Detect targeted mob in crosshair
        this.detectTargetedMob();

        // Load all registered entity IDs once
        if (this.allEntityIds.isEmpty()) {
            for (ResourceLocation id : BuiltInRegistries.ENTITY_TYPE.keySet()) {
                if (id != null) {
                    this.allEntityIds.add(id.toString());
                }
            }
            Collections.sort(this.allEntityIds);
        }

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int left = centerX - PANEL_WIDTH / 2;
        int top = centerY - PANEL_HEIGHT / 2;

        // 1. Top Header: Highlight Toggle Switch
        boolean isHigh = MobHighlightHandler.isHighlighting();
        this.toggleHighlightBtn = this.addRenderableWidget(Button.builder(
            Component.literal(isHigh ? "§a● ACTIVE" : "§c○ PAUSED"),
            this
        ).bounds(left + PANEL_WIDTH - 84, top + 5, 74, 18).build());

        // 2. Target Mob Quick Whitelist Button
        if (this.targetedMobId != null) {
            String tid = this.targetedMobId.toString();
            boolean inWl = Config.entityWhitelist.contains(tid);

            this.targetWlBtn = this.addRenderableWidget(Button.builder(
                Component.literal(inWl ? "§a✔ In Whitelist" : "+ Whitelist"),
                this
            ).bounds(left + PANEL_WIDTH - 110, top + 33, 98, 18).build());
        }

        // 3. Navigation Tabs
        int tabY = top + 56;
        int tabWidth = (PANEL_WIDTH - 24) / 2;

        this.tabAllBtn = this.addRenderableWidget(Button.builder(
            Component.literal(getTabTitle(Tab.ALL)),
            this
        ).bounds(left + 10, tabY, tabWidth, 20).build());

        this.tabWlBtn = this.addRenderableWidget(Button.builder(
            Component.literal(getTabTitle(Tab.WHITELIST)),
            this
        ).bounds(left + 10 + tabWidth + 4, tabY, tabWidth, 20).build());

        // 4. Search Box with Clear & Tab Auto-fill buttons
        int searchY = top + 80;
        String prevQuery = this.searchBox != null ? this.searchBox.getValue() : "";
        int searchBoxWidth = PANEL_WIDTH - 20 - 22 - 54 - 6;

        this.searchBox = new EditBox(this.font, left + 10, searchY, searchBoxWidth, 20, Component.literal("Search"));
        this.searchBox.setValue(prevQuery);
        this.searchBox.setHint(Component.literal("Search mob or mod ID (e.g. cow, cataclysm)..."));
        this.searchBox.setResponder(this::onSearchQueryChanged);
        this.addRenderableWidget(this.searchBox);

        // Clear search text button [✕]
        this.clearBtn = this.addRenderableWidget(Button.builder(
            Component.literal("✕"),
            this
        ).bounds(left + 10 + searchBoxWidth + 3, searchY, 20, 20).build());

        // Fill top result button [⚡ Tab]
        this.fillBtn = this.addRenderableWidget(Button.builder(
            Component.literal("⚡ Tab"),
            this
        ).bounds(left + 10 + searchBoxWidth + 26, searchY, 52, 20).build());

        // Focus search box immediately
        this.setInitialFocus(this.searchBox);
        this.searchBox.setFocused(true);

        // 5. Pagination Buttons
        int pageY = top + 212;
        this.prevBtn = this.addRenderableWidget(Button.builder(
            Component.literal("◀ Prev"),
            this
        ).bounds(left + 10, pageY, 54, 18).build());

        this.nextBtn = this.addRenderableWidget(Button.builder(
            Component.literal("Next ▶"),
            this
        ).bounds(left + PANEL_WIDTH - 64, pageY, 54, 18).build());

        // 6. Bottom Settings Controls
        int bottomY = top + 234;
        this.rangeBtn = this.addRenderableWidget(Button.builder(
            Component.literal("Highlight Range: " + (int) Config.highlightRange + "m"),
            this
        ).bounds(left + 10, bottomY, 175, 20).build());

        this.doneBtn = this.addRenderableWidget(Button.builder(
            Component.literal("Save & Close"),
            this
        ).bounds(left + 195, bottomY, PANEL_WIDTH - 205, 20).build());

        // Update list & build initial rows
        this.updateFilteredList(prevQuery);
        this.refreshRowButtonsOnly();
    }

    @Override
    public void onPress(Button button) {
        if (button == this.toggleHighlightBtn) {
            boolean next = !MobHighlightHandler.isHighlighting();
            MobHighlightHandler.setHighlighting(next);
            this.toggleHighlightBtn.setMessage(Component.literal(next ? "§a● ACTIVE" : "§c○ PAUSED"));
        } else if (button == this.targetWlBtn) {
            if (this.targetedMobId != null) {
                String tid = this.targetedMobId.toString();
                Config.toggleWhitelist(tid);
                updateTargetButtons();
                refreshListAndRows();
            }
        } else if (button == this.tabAllBtn) {
            switchTab(Tab.ALL);
        } else if (button == this.tabWlBtn) {
            switchTab(Tab.WHITELIST);
        } else if (button == this.clearBtn) {
            if (this.searchBox != null) {
                this.searchBox.setValue("");
                this.setInitialFocus(this.searchBox);
                this.searchBox.setFocused(true);
            }
        } else if (button == this.fillBtn) {
            autoFillTopResult();
        } else if (button == this.prevBtn) {
            if (this.page > 0) {
                this.page--;
                refreshRowButtonsOnly();
            }
        } else if (button == this.nextBtn) {
            int maxPages = getMaxPages();
            if (this.page < maxPages - 1) {
                this.page++;
                refreshRowButtonsOnly();
            }
        } else if (button == this.rangeBtn) {
            this.cycleRange();
            this.rangeBtn.setMessage(Component.literal("Highlight Range: " + (int) Config.highlightRange + "m"));
        } else if (button == this.doneBtn) {
            Config.saveConfig();
            this.onClose();
        } else {
            String entityId = this.rowButtonEntityMap.get(button);
            if (entityId != null) {
                Config.toggleWhitelist(entityId);
                updateTargetButtons();
                refreshListAndRows();
            }
        }
    }

    private String getTabTitle(Tab tab) {
        if (tab == Tab.WHITELIST) {
            return (this.currentTab == Tab.WHITELIST ? "§a" : "") + "Whitelist (" + Config.entityWhitelist.size() + ")";
        }
        return (this.currentTab == Tab.ALL ? "§6" : "") + "All Mobs (" + this.allEntityIds.size() + ")";
    }

    private void switchTab(Tab tab) {
        this.currentTab = tab;
        this.page = 0;
        this.tabAllBtn.setMessage(Component.literal(getTabTitle(Tab.ALL)));
        this.tabWlBtn.setMessage(Component.literal(getTabTitle(Tab.WHITELIST)));
        this.refreshListAndRows();
    }

    private void autoFillTopResult() {
        if (!this.filteredList.isEmpty()) {
            this.searchBox.setValue(this.filteredList.get(0));
            this.setInitialFocus(this.searchBox);
            this.searchBox.setFocused(true);
        }
    }

    private void updateTargetButtons() {
        if (this.targetedMobId != null) {
            String tid = this.targetedMobId.toString();
            boolean inWl = Config.entityWhitelist.contains(tid);
            if (this.targetWlBtn != null) {
                this.targetWlBtn.setMessage(Component.literal(inWl ? "§a✔ In Whitelist" : "+ Whitelist"));
            }
        }
        if (this.tabWlBtn != null) {
            this.tabWlBtn.setMessage(Component.literal(getTabTitle(Tab.WHITELIST)));
        }
    }

    private void onSearchQueryChanged(String query) {
        this.page = 0;
        this.updateFilteredList(query);
        this.refreshRowButtonsOnly();
    }

    private void refreshListAndRows() {
        String query = this.searchBox != null ? this.searchBox.getValue() : "";
        this.updateFilteredList(query);
        this.refreshRowButtonsOnly();
    }

    private void updateFilteredList(String query) {
        this.filteredList.clear();
        String q = query != null ? query.trim().toLowerCase() : "";

        List<String> source = (this.currentTab == Tab.WHITELIST) ? Config.entityWhitelist : this.allEntityIds;

        if (q.isEmpty()) {
            this.filteredList.addAll(source);
            return;
        }

        List<String> prefixMatches = new ArrayList<>();
        List<String> otherMatches = new ArrayList<>();

        for (String id : source) {
            String lower = id.toLowerCase();
            String path = lower.contains(":") ? lower.substring(lower.indexOf(':') + 1) : lower;

            if (lower.startsWith(q) || path.startsWith(q)) {
                prefixMatches.add(id);
            } else if (lower.contains(q) || path.contains(q)) {
                otherMatches.add(id);
            }
        }

        this.filteredList.addAll(prefixMatches);
        this.filteredList.addAll(otherMatches);
    }

    private int getMaxPages() {
        return Math.max(1, (int) Math.ceil((double) this.filteredList.size() / ITEMS_PER_PAGE));
    }

    private void refreshRowButtonsOnly() {
        for (Button b : this.rowButtons) {
            this.removeWidget(b);
        }
        this.rowButtons.clear();
        this.rowButtonEntityMap.clear();

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int left = centerX - PANEL_WIDTH / 2;
        int top = centerY - PANEL_HEIGHT / 2;

        int listStartY = top + 104;
        int startIndex = this.page * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, this.filteredList.size());

        for (int i = startIndex; i < endIndex; i++) {
            String id = this.filteredList.get(i);
            int rowY = listStartY + (i - startIndex) * 21;

            boolean inWl = Config.entityWhitelist.contains(id);

            // Single clean action button per row!
            Button wlBtn = Button.builder(
                Component.literal(inWl ? "§a✔ Whitelisted" : "+ Add to WL"),
                this
            ).bounds(left + PANEL_WIDTH - 110, rowY + 1, 98, 18).build();

            this.rowButtonEntityMap.put(wlBtn, id);
            this.rowButtons.add(wlBtn);
            this.addRenderableWidget(wlBtn);
        }

        int maxPages = getMaxPages();
        if (this.prevBtn != null) {
            this.prevBtn.active = this.page > 0;
        }
        if (this.nextBtn != null) {
            this.nextBtn.active = this.page < maxPages - 1;
        }
    }

    private void detectTargetedMob() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;

        Entity target = null;
        if (mc.crosshairPickEntity != null) {
            target = mc.crosshairPickEntity;
        } else if (mc.hitResult instanceof EntityHitResult hit) {
            target = hit.getEntity();
        }

        if (target != null) {
            EntityType<?> type = target.getType();
            this.targetedMobId = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            this.targetedMobName = target.getName() != null ? target.getName().getString() : type.getDescription().getString();
        }
    }

    private void cycleRange() {
        if (Config.highlightRange < 32) Config.highlightRange = 32;
        else if (Config.highlightRange < 64) Config.highlightRange = 64;
        else if (Config.highlightRange < 96) Config.highlightRange = 96;
        else if (Config.highlightRange < 128) Config.highlightRange = 128;
        else if (Config.highlightRange < 256) Config.highlightRange = 256;
        else Config.highlightRange = 16;
        Config.saveConfig();
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Intentionally no-op to prevent duplicate overlay inside super.render()
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // 1. Draw backdrop blur once
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int left = centerX - PANEL_WIDTH / 2;
        int top = centerY - PANEL_HEIGHT / 2;
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        // 2. 100% Solid Opaque Panel Frame
        guiGraphics.fill(left - 3, top - 3, right + 3, bottom + 3, 0xFF080B10);
        guiGraphics.fill(left, top, right, bottom, 0xFF121620);

        // Frame border lines
        guiGraphics.fill(left, top, right, top + 1, 0xFF4A5A72);
        guiGraphics.fill(left, top, left + 1, bottom, 0xFF4A5A72);
        guiGraphics.fill(right - 1, top, right, bottom, 0xFF1D2633);
        guiGraphics.fill(left, bottom - 1, right, bottom, 0xFF1D2633);

        // 3. Header Bar (top + 0 to top + 28)
        guiGraphics.fill(left, top, right, top + 28, 0xFF192230);
        guiGraphics.fill(left, top + 28, right, top + 29, 0xFF2F3C50);
        int activeCount = MobHighlightHandler.getActiveGlowingCount();
        String headerTitle = "§6§l✦ SIMPLE HIGHLIGHT ✦ §7(v1.1.0) §a[" + activeCount + " Glowing]";
        guiGraphics.drawString(this.font, headerTitle, left + 12, top + 10, 0xFFFFFF, false);

        // 4. Target Mob Banner (top + 32 to top + 52)
        guiGraphics.fill(left + 10, top + 32, right - 10, top + 52, 0xFF18202C);
        if (this.targetedMobId != null) {
            String nameStr = "🎯 §e" + this.targetedMobName + " §7(" + this.targetedMobId + ")";
            if (this.font.width(nameStr) > 260) {
                nameStr = "🎯 §e" + this.targetedMobName;
            }
            guiGraphics.drawString(this.font, nameStr, left + 16, top + 38, 0xEEEEEE, false);
        } else {
            guiGraphics.drawString(this.font, "§7🎯 Crosshair: §8Look at any mob in-game to 1-click add here", left + 16, top + 38, 0x8899AA, false);
        }

        // 5. Active Tab Indicator Underline
        int tabWidth = (PANEL_WIDTH - 24) / 2;
        int tabY = top + 56;
        int activeLineX = left + 10;
        if (this.currentTab == Tab.WHITELIST) {
            activeLineX += tabWidth + 4;
        }
        guiGraphics.fill(activeLineX, tabY + 19, activeLineX + tabWidth, tabY + 21, 0xFF5894F7);

        // 6. Entity Rows Backgrounds & High Contrast Text (top + 104 to top + 208)
        int listStartY = top + 104;
        int startIndex = this.page * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, this.filteredList.size());

        if (this.filteredList.isEmpty()) {
            String emptyMsg = (this.currentTab == Tab.WHITELIST) ? 
                "§7(Your Whitelist is currently empty - add mobs to highlight them!)" : 
                "§8(No entities found matching search)";
            guiGraphics.drawCenteredString(this.font, emptyMsg, centerX, top + 145, 0x8899AA);
        } else {
            for (int i = startIndex; i < endIndex; i++) {
                String id = this.filteredList.get(i);
                int rowY = listStartY + (i - startIndex) * 21;

                boolean inWl = Config.entityWhitelist.contains(id);

                // Row background
                int bgColor = inWl ? 0xFF163426 : ((i % 2 == 0) ? 0xFF1C2432 : 0xFF161E2A);
                guiGraphics.fill(left + 10, rowY, right - 10, rowY + 20, bgColor);

                // Left color status stripe
                int stripeColor = inWl ? 0xFF00E676 : 0xFF354458;
                guiGraphics.fill(left + 10, rowY, left + 13, rowY + 20, stripeColor);

                // Entity name and ID formatting
                String prefix = inWl ? "§a✔ " : "§7• ";
                String formatted = id;
                if (id.contains(":")) {
                    String[] parts = id.split(":", 2);
                    formatted = "§b" + parts[0] + ":§f" + parts[1];
                }
                String line = prefix + formatted;
                if (this.font.width(line) > 265) {
                    String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
                    line = prefix + "§f" + path;
                }
                guiGraphics.drawString(this.font, line, left + 18, rowY + 6, 0xFFFFFF, false);
            }
        }

        // 7. Pagination Label (top + 212 to top + 230)
        int maxPages = getMaxPages();
        String pageInfo = "Page " + (this.page + 1) + " / " + maxPages + "  (" + this.filteredList.size() + " mobs)";
        guiGraphics.drawCenteredString(this.font, pageInfo, centerX, top + 217, 0x99AABB);

        // 8. Helper Subtitle INSIDE card container (top + 256)
        guiGraphics.drawString(this.font, "§aℹ Only mobs added to your Whitelist will glow. Everything else is ignored.", left + 14, top + 257, 0x99AABB, false);

        // 9. Render Screen Widgets on top
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (this.searchBox != null && this.searchBox.isFocused()) {
            if (this.searchBox.charTyped(codePoint, modifiers)) {
                return true;
            }
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Tab key = 258 -> autofill top match!
        if (keyCode == 258) {
            autoFillTopResult();
            return true;
        }

        if (this.searchBox != null && this.searchBox.isFocused()) {
            if (this.searchBox.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        Config.saveConfig();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}