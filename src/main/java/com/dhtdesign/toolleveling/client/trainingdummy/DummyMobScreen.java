package com.dhtdesign.toolleveling.client.trainingdummy;

import com.dhtdesign.toolleveling.trainingdummy.DummyMob;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.fml.ModList;

/**
 * The list of every hostile mob and animal in the game, also from other mods, with a search box. Opened from the Target tab of a Training Dummy.
 * Click a mob to choose it. Enter chooses the first one, Esc goes back. Below the list you can type the name of a player.
 */
public class DummyMobScreen extends Screen {

    private static final int HEIGHT = 234;
    /** Without the line for a player there is one more. */
    private static final int MOST_ROWS = 8;
    private static final int ROW = 20;
    private static final int LIST_X = 7;
    private static final int LIST_Y = 41;
    private static final int LIST_WIDTH = 266;
    private static final int PLAYER_Y = 184;
    private static final int BAR_X = 274;
    private static final int BAR_WIDTH = 7;

    private static final Identifier HEART = Identifier.withDefaultNamespace("hud/heart/full");
    private static final Identifier ARMOR = Identifier.withDefaultNamespace("hud/armor_full");

    /** @param mod the name of the mod it is from, empty for Minecraft's own */
    private record Entry(DummyMob mob, Component name, String mod, ItemStack icon, String searchText) {
    }

    private final TrainingDummyScreen parent;
    private final DummyMob current;
    /** The player it is now, or null. */
    private final String currentPlayer;
    /** The blacklist can have players too. */
    private final boolean playersAllowed = !DummyMob.player().isBlacklisted();
    private final ItemStack playerHead = new ItemStack(Items.PLAYER_HEAD);
    private final int rows = playersAllowed ? MOST_ROWS - 1 : MOST_ROWS;
    private final List<Entry> all;
    private List<Entry> shown;
    private EditBox search;
    private EditBox player;
    private Steel.SteelButton choosePlayer;
    /** The first row you see. */
    private int scroll;
    private boolean draggingBar;
    private int left;
    private int top;

    DummyMobScreen(TrainingDummyScreen parent, DummyMob current, String currentPlayer) {
        super(Component.translatable("toolleveling.training_dummy.choose_mob"));
        this.parent = parent;
        this.current = current;
        this.currentPlayer = currentPlayer;
        all = entries();
        shown = all;
    }

    TrainingDummyScreen parent() {
        return parent;
    }

    private static List<Entry> entries() {
        Map<EntityType<?>, ItemStack> eggs = new HashMap<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (!(item instanceof SpawnEggItem) || item.components().get(DataComponents.ENTITY_DATA) == null) continue;
            eggs.putIfAbsent(item.components().get(DataComponents.ENTITY_DATA).type(), new ItemStack(item));
        }
        List<Entry> entries = new ArrayList<>();
        for (DummyMob mob : DummyMob.all()) {
            Component name = mob.type().getDescription();
            String namespace = mob.id().getNamespace();
            String mod = namespace.equals(Identifier.DEFAULT_NAMESPACE) ? "" : modName(namespace);
            entries.add(new Entry(mob, name, mod, eggs.getOrDefault(mob.type(), ItemStack.EMPTY),
                    (name.getString() + " " + mod + " " + mob.id()).toLowerCase(Locale.ROOT)));
        }
        entries.sort(Comparator.comparing(entry -> entry.name().getString(), String.CASE_INSENSITIVE_ORDER));
        return entries;
    }

    private static String modName(String namespace) {
        return ModList.get().getModContainerById(namespace).map(mod -> mod.getModInfo().getDisplayName()).orElse(namespace);
    }

    @Override
    protected void init() {
        left = (width - TrainingDummyScreen.WINDOW_WIDTH) / 2;
        top = Math.max(0, (height - HEIGHT) / 2);
        String text = search == null ? "" : search.getValue();
        search = new EditBox(font, left + 7, top + 20, 274, 18, Component.translatable("toolleveling.training_dummy.search"));
        search.setHint(Component.translatable("toolleveling.training_dummy.search").withStyle(EditBox.SEARCH_HINT_STYLE));
        search.setValue(text);
        search.setResponder(this::filter);
        addRenderableWidget(search);
        setInitialFocus(search);
        if (playersAllowed) {
            String name = player != null ? player.getValue() : currentPlayer == null ? "" : currentPlayer;
            player = new EditBox(font, left + 28, top + PLAYER_Y, 161, 18, Component.translatable("toolleveling.training_dummy.player_name"));
            player.setHint(Component.translatable("toolleveling.training_dummy.player_name").withStyle(EditBox.SEARCH_HINT_STYLE));
            player.setMaxLength(16); // no name is longer
            player.setValue(name);
            player.setResponder(typed -> choosePlayer.active = DummySettings.isPlayerName(typed));
            addRenderableWidget(player);
            choosePlayer = new Steel.SteelButton(left + 193, top + PLAYER_Y - 1, 88, 20, Component.translatable("toolleveling.training_dummy.choose_player"), this::choosePlayer);
            choosePlayer.active = DummySettings.isPlayerName(name);
            choosePlayer.setTooltip(Tooltip.create(Component.translatable("toolleveling.training_dummy.choose_player.hover")));
            addRenderableWidget(choosePlayer);
        }
        if (!playersAllowed) {
            addRenderableWidget(new Steel.SteelButton(left + 79, top + 207, 130, 20, CommonComponents.GUI_CANCEL, this::onClose));
            return;
        }
        TrainingDummyScreen.Toggle cape = new TrainingDummyScreen.Toggle(left + 7, top + 208, 182, Component.translatable("toolleveling.training_dummy.cape"), Steel.PALE, parent.settings().cape(), this::changeCape);
        cape.setTooltip(Tooltip.create(Component.translatable("toolleveling.training_dummy.cape.hover")));
        addRenderableWidget(cape);
        addRenderableWidget(new Steel.SteelButton(left + 193, top + 207, 88, 20, CommonComponents.GUI_CANCEL, this::onClose));
    }

    /** Every word must be somewhere in the mob's name, its mod or its ID. */
    private void filter(String text) {
        String[] words = text.toLowerCase(Locale.ROOT).trim().split("\\s+");
        shown = all.stream().filter(entry -> {
            for (String word : words) {
                if (!entry.searchText().contains(word)) return false;
            }
            return true;
        }).toList();
        scroll = 0;
    }

    private void choose(Entry entry) {
        Minecraft.getInstance().gui.setScreen(parent);
        parent.chooseMob(entry.mob());
    }

    /** Counts at once, for the player it is now and for the next one. */
    private void changeCape() {
        parent.changeCape();
        rebuildWidgets();
    }

    private void choosePlayer() {
        Minecraft.getInstance().gui.setScreen(parent);
        parent.choosePlayer(player.getValue());
    }

    // ---------------- Mouse and keys ----------------

    private int mostScroll() {
        return Math.max(0, shown.size() - rows);
    }

    private Entry entryAt(double mouseX, double mouseY) {
        double x = mouseX - left - LIST_X;
        double y = mouseY - top - LIST_Y;
        if (x < 0 || x >= LIST_WIDTH || y < 0 || y >= rows * ROW) return null;
        int index = scroll + (int) (y / ROW);
        return index < shown.size() ? shown.get(index) : null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            Entry entry = entryAt(event.x(), event.y());
            if (entry != null) {
                choose(entry);
                return true;
            }
            double x = event.x() - left - BAR_X;
            double y = event.y() - top - LIST_Y;
            if (x >= 0 && x < BAR_WIDTH && y >= 0 && y < rows * ROW) {
                draggingBar = true;
                scrollTo(event.y());
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!draggingBar) return super.mouseDragged(event, dx, dy);
        scrollTo(event.y());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingBar = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll = Mth.clamp(scroll - (int) Math.signum(scrollY) * 2, 0, mostScroll());
        return true;
    }

    /** The middle of the handle goes to the mouse. */
    private void scrollTo(double mouseY) {
        int handle = handleHeight();
        double share = (mouseY - top - LIST_Y - handle / 2.0) / Math.max(1, rows * ROW - handle);
        scroll = Mth.clamp((int) Math.round(share * mostScroll()), 0, mostScroll());
    }

    private int handleHeight() {
        return shown.size() <= rows ? rows * ROW : Math.max(12, rows * ROW * rows / shown.size());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation() && getFocused() == search && !shown.isEmpty()) {
            choose(shown.getFirst());
            return true;
        }
        if (event.isConfirmation() && player != null && getFocused() == player && choosePlayer.active) {
            choosePlayer();
            return true;
        }
        return super.keyPressed(event);
    }

    // ---------------- Drawing ----------------

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        Steel.window(graphics, left, top, TrainingDummyScreen.WINDOW_WIDTH, HEIGHT);
        graphics.text(font, title, left + 8, top + 8, Steel.TITLE, false);
        Component count = Component.translatable("toolleveling.training_dummy.mob_count", shown.size());
        graphics.text(font, count, left + 280 - font.width(count), top + 8, Steel.LABEL, false);

        Entry hovered = entryAt(mouseX, mouseY);
        for (int row = 0; row < rows; row++) {
            int index = scroll + row;
            if (index < shown.size()) drawRow(graphics, shown.get(index), left + LIST_X, top + LIST_Y + row * ROW, shown.get(index) == hovered);
        }
        if (shown.isEmpty()) {
            Component nothing = Component.translatable("toolleveling.training_dummy.no_mobs");
            graphics.text(font, nothing, left + 144 - font.width(nothing) / 2, top + LIST_Y + 40, Steel.LABEL, false);
        }
        drawScrollBar(graphics);
        if (playersAllowed) graphics.item(playerHead, left + 9, top + PLAYER_Y + 1);
        if (hovered != null) graphics.setComponentTooltipForNextFrame(font, TrainingDummyScreen.describe(hovered.mob()), mouseX, mouseY);
    }

    private void drawRow(GuiGraphicsExtractor graphics, Entry entry, int x, int y, boolean hovered) {
        boolean chosen = entry.mob().equals(current);
        if (chosen) Steel.knob(graphics, x, y, LIST_WIDTH, ROW - 1, true, hovered);
        else Steel.box(graphics, x, y, LIST_WIDTH, ROW - 1);
        if (hovered && !chosen) {
            Steel.rect(graphics, x, y, LIST_WIDTH, ROW - 1, Steel.WHITE);
            Steel.rect(graphics, x + 1, y + 1, LIST_WIDTH - 2, ROW - 3, Steel.SLOT_LOW);
        }
        int color = chosen ? Steel.INK : Steel.PALE;
        if (!entry.icon().isEmpty()) graphics.item(entry.icon(), x + 3, y + 1);

        int right = drawNumber(graphics, HEART, String.valueOf(entry.mob().health()), x + LIST_WIDTH - 40, y, color);
        if (entry.mob().armor() > 0) right = drawNumber(graphics, ARMOR, TrainingDummyScreen.shorten(entry.mob().armor()), x + LIST_WIDTH - 76, y, color);

        int room = right - x - 26;
        String name = font.plainSubstrByWidth(entry.name().getString(), room);
        graphics.text(font, name, x + 23, y + 6, color, !chosen);
        room -= font.width(name) + 6;
        if (!entry.mod().isEmpty() && room > 20) graphics.text(font, font.plainSubstrByWidth(entry.mod(), room), x + 29 + font.width(name), y + 6, chosen ? Steel.INK_OFF : Steel.GRAY, false);
    }

    /** Returns where it starts. */
    private int drawNumber(GuiGraphicsExtractor graphics, Identifier icon, String number, int x, int y, int color) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, icon, x, y + 5, 9, 9);
        graphics.text(font, number, x + 12, y + 6, color, color != Steel.INK);
        return x;
    }

    private void drawScrollBar(GuiGraphicsExtractor graphics) {
        int x = left + BAR_X;
        int y = top + LIST_Y;
        int length = rows * ROW - 1;
        Steel.slot(graphics, x, y, BAR_WIDTH, length);
        if (mostScroll() == 0) return;
        int handle = handleHeight();
        int handleY = (length - handle) * scroll / mostScroll();
        Steel.knob(graphics, x, y + handleY, BAR_WIDTH, Math.min(length - handleY, handle), true, draggingBar);
    }

    // ---------------- Closing ----------------

    /** The window behind it closes both when the dummy is gone or you walked away. */
    @Override
    public void tick() {
        parent.tick();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
