package com.baritoneminegui;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.registries.BuiltInRegistries;
import org.lwjgl.glfw.GLFW;

public class MineGuiScreen extends Screen implements Button.OnPress {
    private static final int PANEL_WIDTH = 420;
    private static final int PANEL_HEIGHT = 282;
    private static final int ITEMS_PER_PAGE = 5;
    private static final int ROW_HEIGHT = 24;

    public enum Tab {
        ALL, SELECTED
    }

    private static class BlockEntry {
        final String id;
        final String displayName;
        final String searchKey;
        final Block block;
        final ItemStack icon;

        BlockEntry(String id, Block block) {
            this.id = id;
            this.block = block;
            String name = block.getName().getString();
            this.displayName = (name == null || name.isEmpty()) ? id : name;
            this.searchKey = (this.displayName + " " + id).toLowerCase(Locale.ROOT);
            Item item = block.asItem();
            this.icon = (item != null && item != Items.AIR) ? new ItemStack(item) : ItemStack.EMPTY;
        }
    }

    private final Screen parent;
    private Tab currentTab = Tab.ALL;

    private EditBox searchBox;
    private Button clearSearchBtn;
    private Button quickToggleTopBtn;
    private Button tabAllBtn;
    private Button tabSelectedBtn;
    private Button startStopBtn;
    private Button targetBlockBtn;
    private Button prevBtn;
    private Button nextBtn;
    private Button clearSelectedBtn;
    private Button doneBtn;

    private final List<Button> rowButtons = new ArrayList<>();
    private final Map<Button, String> rowButtonBlockMap = new HashMap<>();

    private final List<BlockEntry> allBlocks = new ArrayList<>();
    private final List<BlockEntry> filteredBlocks = new ArrayList<>();
    private final List<BlockEntry> currentPageEntries = new ArrayList<>();
    private int page = 0;

    private String targetedBlockId = null;
    private String targetedBlockName = null;
    private ItemStack targetedBlockIcon = ItemStack.EMPTY;

    public MineGuiScreen(Screen parent) {
        super(Component.literal("Baritone Mine GUI"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        this.rebuildWidgets();
        this.rowButtons.clear();
        this.rowButtonBlockMap.clear();

        this.detectTargetedBlock();
        this.ensureBlockListLoaded();

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int left = centerX - PANEL_WIDTH / 2;
        int top = centerY - PANEL_HEIGHT / 2;

        // 1. Start / Stop Mining Button (top right)
        this.startStopBtn = this.addRenderableWidget(Button.builder(
            Component.literal(""),
            this
        ).bounds(left + PANEL_WIDTH - 118, top + 6, 108, 20).build());
        this.updateStartStopButton();

        // 2. Target Block Quick Select Button
        if (this.targetedBlockId != null) {
            boolean selected = MineConfig.selectedBlocks.contains(this.targetedBlockId);
            this.targetBlockBtn = this.addRenderableWidget(Button.builder(
                Component.literal(selected ? "\u00a7a\u2714 Selected" : "+ Select"),
                this
            ).bounds(left + PANEL_WIDTH - 100, top + 34, 90, 18).build());
        } else {
            this.targetBlockBtn = null;
        }

        // 3. Tabs
        int tabY = top + 58;
        int tabWidth = (PANEL_WIDTH - 24) / 2;
        this.tabAllBtn = this.addRenderableWidget(Button.builder(
            Component.literal(getTabTitle(Tab.ALL)),
            this
        ).bounds(left + 10, tabY, tabWidth, 20).build());

        this.tabSelectedBtn = this.addRenderableWidget(Button.builder(
            Component.literal(getTabTitle(Tab.SELECTED)),
            this
        ).bounds(left + 10 + tabWidth + 4, tabY, tabWidth, 20).build());

        // 4. Search Box + Clear + Quick Select Top
        int searchY = top + 82;
        String prevQuery = this.searchBox != null ? this.searchBox.getValue() : "";
        int searchBoxWidth = PANEL_WIDTH - 20 - 22 - 74 - 6;

        this.searchBox = new EditBox(this.font, left + 10, searchY, searchBoxWidth, 20, Component.literal("Search"));
        this.searchBox.setValue(prevQuery);
        this.searchBox.setHint(Component.literal("Search block name or mod ID (e.g. terramity, diamond)..."));
        this.searchBox.setResponder(this::onSearchQueryChanged);
        this.addRenderableWidget(this.searchBox);

        this.clearSearchBtn = this.addRenderableWidget(Button.builder(
            Component.literal("\u2715"),
            this
        ).bounds(left + 10 + searchBoxWidth + 3, searchY, 20, 20).build());

        this.quickToggleTopBtn = this.addRenderableWidget(Button.builder(
            Component.literal("\u26a1 Toggle 1st"),
            this
        ).bounds(left + 10 + searchBoxWidth + 26, searchY, 74, 20).build());

        this.setInitialFocus(this.searchBox);
        this.searchBox.setFocused(true);

        // 5. Pagination
        int pageY = top + 230;
        this.prevBtn = this.addRenderableWidget(Button.builder(
            Component.literal("\u25c0 Prev"),
            this
        ).bounds(left + 10, pageY, 56, 18).build());

        this.nextBtn = this.addRenderableWidget(Button.builder(
            Component.literal("Next \u25b6"),
            this
        ).bounds(left + PANEL_WIDTH - 66, pageY, 56, 18).build());

        // 6. Footer: Clear All & Done
        int footerY = top + 254;
        this.clearSelectedBtn = this.addRenderableWidget(Button.builder(
            Component.literal("Clear All"),
            this
        ).bounds(left + 10, footerY, 80, 20).build());

        this.doneBtn = this.addRenderableWidget(Button.builder(
            Component.literal("Done"),
            this
        ).bounds(left + PANEL_WIDTH - 90, footerY, 80, 20).build());

        this.rebuildFilter();
    }

    private void ensureBlockListLoaded() {
        if (!this.allBlocks.isEmpty()) {
            return;
        }
        for (Map.Entry<net.minecraft.resources.ResourceKey<Block>, Block> entry : BuiltInRegistries.BLOCK.entrySet()) {
            ResourceLocation id = entry.getKey().location();
            Block block = entry.getValue();
            if (id != null && block != null && block != Blocks.AIR) {
                this.allBlocks.add(new BlockEntry(id.toString(), block));
            }
        }
        this.allBlocks.sort(Comparator.comparing(e -> e.id));
    }

    private void detectTargetedBlock() {
        this.targetedBlockId = null;
        this.targetedBlockName = null;
        this.targetedBlockIcon = ItemStack.EMPTY;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.hitResult instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
            Block block = mc.level.getBlockState(bhr.getBlockPos()).getBlock();
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (id != null && block != Blocks.AIR) {
                this.targetedBlockId = id.toString();
                this.targetedBlockName = block.getName().getString();
                Item item = block.asItem();
                if (item != null && item != Items.AIR) {
                    this.targetedBlockIcon = new ItemStack(item);
                }
            }
        }
    }

    private boolean isBaritoneMining() {
        try {
            IBaritone baritone = BaritoneAPI.getProvider().getPrimaryBaritone();
            if (baritone == null) {
                return false;
            }
            return baritone.getMineProcess().isActive() || baritone.getPathingBehavior().isPathing();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void updateStartStopButton() {
        if (this.startStopBtn == null) {
            return;
        }
        if (this.isBaritoneMining()) {
            this.startStopBtn.setMessage(Component.literal("\u00a7c\u25a0 Stop Mining"));
            this.startStopBtn.active = true;
        } else {
            int count = MineConfig.selectedBlocks.size();
            this.startStopBtn.setMessage(Component.literal(count > 0 ? "\u00a7a\u25b6 Start (" + count + ")" : "\u00a77\u25b6 Start (0)"));
            this.startStopBtn.active = count > 0;
        }
    }

    private String getTabTitle(Tab tab) {
        if (tab == Tab.ALL) {
            String base = "All Blocks (" + this.allBlocks.size() + ")";
            return this.currentTab == Tab.ALL ? "\u00a7e\u00a7l" + base : "\u00a77" + base;
        } else {
            String base = "Selected (" + MineConfig.selectedBlocks.size() + ")";
            return this.currentTab == Tab.SELECTED ? "\u00a7a\u00a7l" + base : "\u00a77" + base;
        }
    }

    private void onSearchQueryChanged(String query) {
        this.page = 0;
        this.rebuildFilter();
    }

    private void rebuildFilter() {
        String query = this.searchBox != null ? this.searchBox.getValue().trim().toLowerCase(Locale.ROOT) : "";
        this.filteredBlocks.clear();

        for (BlockEntry entry : this.allBlocks) {
            if (this.currentTab == Tab.SELECTED && !MineConfig.selectedBlocks.contains(entry.id)) {
                continue;
            }
            if (query.isEmpty() || entry.searchKey.contains(query)) {
                this.filteredBlocks.add(entry);
            }
        }

        int totalPages = Math.max(1, (int) Math.ceil(this.filteredBlocks.size() / (double) ITEMS_PER_PAGE));
        if (this.page >= totalPages) {
            this.page = totalPages - 1;
        }
        if (this.page < 0) {
            this.page = 0;
        }

        this.rebuildRowButtons();
        this.updateTabAndNavButtons();
    }

    private void rebuildRowButtons() {
        if (this.rowButtons.isEmpty()) {
            int centerX = this.width / 2;
            int centerY = this.height / 2;
            int left = centerX - PANEL_WIDTH / 2;
            int top = centerY - PANEL_HEIGHT / 2;
            int listStartY = top + 106;
            for (int i = 0; i < ITEMS_PER_PAGE; i++) {
                int y = listStartY + i * ROW_HEIGHT + 2;
                Button btn = this.addRenderableWidget(Button.builder(
                    Component.literal("+ Select"),
                    this
                ).bounds(left + PANEL_WIDTH - 92, y, 80, 18).build());
                this.rowButtons.add(btn);
            }
        }

        this.currentPageEntries.clear();
        this.rowButtonBlockMap.clear();
        int start = this.page * ITEMS_PER_PAGE;
        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            Button btn = this.rowButtons.get(i);
            int idx = start + i;
            if (idx < this.filteredBlocks.size()) {
                BlockEntry entry = this.filteredBlocks.get(idx);
                this.currentPageEntries.add(entry);
                this.rowButtonBlockMap.put(btn, entry.id);
                boolean selected = MineConfig.selectedBlocks.contains(entry.id);
                btn.setMessage(Component.literal(selected ? "\u00a7a\u2714 Selected" : "+ Select"));
                btn.active = true;
                btn.visible = true;
            } else {
                btn.active = false;
                btn.visible = false;
            }
        }
    }

    private void updateTabAndNavButtons() {
        if (this.tabAllBtn != null) {
            this.tabAllBtn.setMessage(Component.literal(getTabTitle(Tab.ALL)));
        }
        if (this.tabSelectedBtn != null) {
            this.tabSelectedBtn.setMessage(Component.literal(getTabTitle(Tab.SELECTED)));
        }
        if (this.targetBlockBtn != null && this.targetedBlockId != null) {
            boolean selected = MineConfig.selectedBlocks.contains(this.targetedBlockId);
            this.targetBlockBtn.setMessage(Component.literal(selected ? "\u00a7a\u2714 Selected" : "+ Select"));
        }
        int totalPages = Math.max(1, (int) Math.ceil(this.filteredBlocks.size() / (double) ITEMS_PER_PAGE));
        if (this.prevBtn != null) {
            this.prevBtn.active = this.page > 0;
        }
        if (this.nextBtn != null) {
            this.nextBtn.active = this.page < totalPages - 1;
        }
        if (this.clearSelectedBtn != null) {
            this.clearSelectedBtn.active = !MineConfig.selectedBlocks.isEmpty();
        }
        this.updateStartStopButton();
    }

    private void toggleBlockSelection(String id) {
        if (MineConfig.selectedBlocks.contains(id)) {
            MineConfig.selectedBlocks.remove(id);
        } else {
            MineConfig.selectedBlocks.add(id);
        }
        MineConfig.save();
        this.rebuildFilter();
    }

    private void startMining() {
        List<Block> blocks = new ArrayList<>();
        for (String idStr : MineConfig.selectedBlocks) {
            ResourceLocation rl = ResourceLocation.tryParse(idStr);
            if (rl != null && BuiltInRegistries.BLOCK.containsKey(rl)) {
                Block block = BuiltInRegistries.BLOCK.get(rl);
                if (block != null && block != Blocks.AIR) {
                    blocks.add(block);
                }
            }
        }
        if (blocks.isEmpty()) {
            return;
        }
        IBaritone baritone = BaritoneAPI.getProvider().getPrimaryBaritone();
        if (baritone != null) {
            baritone.getPathingBehavior().cancelEverything();
            baritone.getMineProcess().mine(blocks.toArray(new Block[0]));
        }
        this.onClose();
    }

    private void stopMining() {
        IBaritone baritone = BaritoneAPI.getProvider().getPrimaryBaritone();
        if (baritone != null) {
            baritone.getMineProcess().cancel();
            baritone.getPathingBehavior().cancelEverything();
        }
        this.updateStartStopButton();
    }

    @Override
    public void onPress(Button btn) {
        if (btn == this.startStopBtn) {
            if (this.isBaritoneMining()) {
                this.stopMining();
            } else {
                this.startMining();
            }
            return;
        }
        if (btn == this.targetBlockBtn && this.targetedBlockId != null) {
            this.toggleBlockSelection(this.targetedBlockId);
            return;
        }
        if (btn == this.tabAllBtn) {
            this.currentTab = Tab.ALL;
            this.page = 0;
            this.rebuildFilter();
            return;
        }
        if (btn == this.tabSelectedBtn) {
            this.currentTab = Tab.SELECTED;
            this.page = 0;
            this.rebuildFilter();
            return;
        }
        if (btn == this.clearSearchBtn) {
            if (this.searchBox != null) {
                this.searchBox.setValue("");
                this.setInitialFocus(this.searchBox);
                this.searchBox.setFocused(true);
            }
            return;
        }
        if (btn == this.quickToggleTopBtn) {
            if (!this.filteredBlocks.isEmpty()) {
                this.toggleBlockSelection(this.filteredBlocks.get(0).id);
            }
            return;
        }
        if (btn == this.prevBtn) {
            if (this.page > 0) {
                this.page--;
                this.rebuildFilter();
            }
            return;
        }
        if (btn == this.nextBtn) {
            int totalPages = Math.max(1, (int) Math.ceil(this.filteredBlocks.size() / (double) ITEMS_PER_PAGE));
            if (this.page < totalPages - 1) {
                this.page++;
                this.rebuildFilter();
            }
            return;
        }
        if (btn == this.clearSelectedBtn) {
            MineConfig.selectedBlocks.clear();
            MineConfig.save();
            this.rebuildFilter();
            return;
        }
        if (btn == this.doneBtn) {
            this.onClose();
            return;
        }

        String blockId = this.rowButtonBlockMap.get(btn);
        if (blockId != null) {
            this.toggleBlockSelection(blockId);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.onClose();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_TAB && !this.filteredBlocks.isEmpty()) {
            this.toggleBlockSelection(this.filteredBlocks.get(0).id);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.updateStartStopButton();

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int left = centerX - PANEL_WIDTH / 2;
        int top = centerY - PANEL_HEIGHT / 2;

        // Dim background
        g.fill(0, 0, this.width, this.height, 0x88000000);

        // Panel background & border
        g.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xEE181A20);
        g.fill(left, top, left + PANEL_WIDTH, top + 1, 0xFF4A5060);
        g.fill(left, top + PANEL_HEIGHT - 1, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF4A5060);
        g.fill(left, top, left + 1, top + PANEL_HEIGHT, 0xFF4A5060);
        g.fill(left + PANEL_WIDTH - 1, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF4A5060);

        // Title & Baritone status
        boolean mining = this.isBaritoneMining();
        String statusText = mining ? "\u00a7a\u25cf MINING" : "\u00a77\u25cb IDLE";
        g.drawString(this.font, "\u00a7lBaritone Mine GUI  " + statusText, left + 12, top + 12, 0xFFFFFF);

        // Target block bar
        g.fill(left + 10, top + 31, left + PANEL_WIDTH - 10, top + 54, 0x66252833);
        if (this.targetedBlockId != null) {
            if (!this.targetedBlockIcon.isEmpty()) {
                g.renderItem(this.targetedBlockIcon, left + 14, top + 35);
            }
            String label = "\u00a77Target: \u00a7f" + this.targetedBlockName + " \u00a78(" + this.targetedBlockId + ")";
            if (label.length() > 54) {
                label = label.substring(0, 51) + "...";
            }
            g.drawString(this.font, label, left + 35, top + 39, 0xFFFFFF);
        } else {
            g.drawString(this.font, "\u00a78Target: Look at a block to quick-select it", left + 16, top + 39, 0xAAAAAA);
        }

        // Row backgrounds + block icons + names
        int listStartY = top + 106;
        for (int i = 0; i < this.currentPageEntries.size(); i++) {
            BlockEntry entry = this.currentPageEntries.get(i);
            int rowY = listStartY + i * ROW_HEIGHT;
            boolean selected = MineConfig.selectedBlocks.contains(entry.id);

            int bgColor = selected ? 0x661E3A28 : 0x55222530;
            g.fill(left + 10, rowY, left + PANEL_WIDTH - 10, rowY + ROW_HEIGHT - 2, bgColor);

            // Render actual block icon
            if (!entry.icon.isEmpty()) {
                g.renderItem(entry.icon, left + 14, rowY + 3);
            } else {
                g.fill(left + 14, rowY + 3, left + 30, rowY + 19, 0xFF3A3F4B);
                g.drawString(this.font, "?", left + 20, rowY + 7, 0xAAAAAA);
            }

            // Block name + ID
            String nameLine = (selected ? "\u00a7a" : "\u00a7f") + entry.displayName;
            if (nameLine.length() > 42) {
                nameLine = nameLine.substring(0, 39) + "...";
            }
            g.drawString(this.font, nameLine, left + 36, rowY + 2, 0xFFFFFF);

            String idLine = "\u00a77" + entry.id;
            if (idLine.length() > 48) {
                idLine = idLine.substring(0, 45) + "...";
            }
            g.drawString(this.font, idLine, left + 36, rowY + 12, 0xAAAAAA);
        }

        if (this.currentPageEntries.isEmpty()) {
            g.drawCenteredString(this.font, "\u00a78No blocks found", centerX, listStartY + 50, 0x888888);
        }

        // Page label
        int totalPages = Math.max(1, (int) Math.ceil(this.filteredBlocks.size() / (double) ITEMS_PER_PAGE));
        g.drawCenteredString(this.font, "Page " + (this.page + 1) + " / " + totalPages + "  (" + this.filteredBlocks.size() + " blocks)", centerX, top + 235, 0xCCCCCC);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
