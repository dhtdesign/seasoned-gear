package com.dhtdesign.toolleveling.client.trainingdummy;

import com.dhtdesign.toolleveling.client.IronSwitch;
import com.dhtdesign.toolleveling.client.trainingdummy.Steel.SteelButton;
import com.dhtdesign.toolleveling.config.ClientConfig;
import com.dhtdesign.toolleveling.network.trainingdummy.DummyArmorPayload;
import com.dhtdesign.toolleveling.network.trainingdummy.DummyChangePayload;
import com.dhtdesign.toolleveling.network.trainingdummy.DummyPaperPayload;
import com.dhtdesign.toolleveling.network.trainingdummy.DummyPosePayload;
import com.dhtdesign.toolleveling.network.trainingdummy.DummyStatePayload;
import com.dhtdesign.toolleveling.trainingdummy.DummyArmor;
import com.dhtdesign.toolleveling.trainingdummy.DummyMob;
import com.dhtdesign.toolleveling.trainingdummy.DummyPose;
import com.dhtdesign.toolleveling.trainingdummy.DummyPosture;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings;
import com.dhtdesign.toolleveling.trainingdummy.DummyShape;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings.MobType;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings.Preset;
import com.dhtdesign.toolleveling.trainingdummy.DummyStats;
import com.dhtdesign.toolleveling.trainingdummy.DummyWeapons;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.ToDoubleFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.HolderLookup;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The window of a Training Dummy. On the left a picture of what it looks like, and a big slider with three tabs:
 * - Statistics: what you did to this dummy, now and in the session before. Only yours.
 * - Target: how strong the dummy is. For everyone who uses it.
 * - Settings: what you see (saved on your own computer), and how this dummy behaves (for everyone).
 * The Target tab has a second page for custom armor (DummyArmorPage).
 * Every change is sent to the server, which checks it and sends the result back (DummyStatePayload).
 */
public class TrainingDummyScreen extends Screen {

    private enum Tab {
        STATISTICS("stats"), TARGET("target"), SETTINGS("settings");

        private final String key;

        Tab(String key) {
            this.key = key;
        }
    }

    static final int WINDOW_WIDTH = 288;
    /** A big GUI scale leaves 240 pixels on the smallest screens. */
    private static final int WINDOW_HEIGHT = 239;

    // The column on the left
    private static final int SIDE_X = 8;
    private static final int SIDE_WIDTH = 46;
    private static final int PREVIEW_HEIGHT = 75;
    private static final int TABS_Y = 88;
    private static final int TAB_HEIGHT = 47;

    // Everything else is right of it
    static final int X = 62;
    static final int WIDTH = 219;
    /** Two things next to each other. */
    private static final int HALF = 106;
    private static final int X2 = X + WIDTH - HALF;

    private static final int GOLD = 0xFFFFAA00;
    private static final int PURPLE = 0xFFD08BFF;

    /** Opens on the tab you used last. */
    private static Tab tab = Tab.STATISTICS;

    private int dummyId;
    private DummySettings settings;
    private boolean canChange;
    private boolean isOwner;
    private String ownerName;
    private DummyStats stats;
    /** The session before. */
    private DummyStats before;
    private DummyWeapons weapons;
    /** The grooves of the choices, with their places in the window: x, y, width, height. */
    private final List<int[]> grooves = new ArrayList<>();
    private final DummyPreview preview = new DummyPreview();
    private final DummyArmorPage armorPage = new DummyArmorPage(this);
    /** The page for custom armor is open, instead of the Target tab itself. */
    private boolean choosingArmor;
    private final DummyPosePage posePage = new DummyPosePage(this);
    /** The page with poses is open, instead of the Settings tab itself. */
    private boolean choosingPose;
    private int ticks;
    /** While you drag a slider, messages from the server don't move it. */
    private boolean dragging;
    /** Ticks since the dummy was last seen. */
    private int missing;
    /** For how many ticks it has looked like a dummy, although it should look like its mob. */
    private int noSpace;
    private int left;
    private int top;
    /** You hold the mouse between the two panels of the custom pose, to look around. */
    private boolean looking;

    public TrainingDummyScreen(DummyStatePayload state) {
        super(Component.translatable("entity.toolleveling.training_dummy"));
        read(state);
    }

    private void read(DummyStatePayload state) {
        dummyId = state.entityId();
        settings = state.settings();
        canChange = state.canChange();
        if (!canChange) choosingArmor = false;
        if (!canChange || !canPose()) choosingPose = false;
        isOwner = state.isOwner();
        ownerName = state.ownerName();
        stats = state.stats();
        before = state.before();
        weapons = state.weapons();
    }

    /** The server sent the dummy's state again. */
    void onState(DummyStatePayload state) {
        if (state.oldId() != dummyId) return;
        if (dragging) {
            dummyId = state.entityId();
            return;
        }
        read(state);
        rebuildWidgets();
    }

    /** @param before  only there when it changed
     *  @param weapons the same */
    void onStats(int entityId, DummyStats stats, Optional<DummyStats> before, Optional<DummyWeapons> weapons) {
        if (entityId != dummyId) return;
        this.stats = stats;
        before.ifPresent(session -> this.before = session);
        weapons.ifPresent(used -> this.weapons = used);
    }

    static MutableComponent text(String key, Object... values) {
        return Component.translatable("toolleveling.training_dummy." + key, values);
    }

    private static Tooltip hover(String key) {
        return Tooltip.create(text(key));
    }

    // ---------------- Changing things ----------------

    /** Shows the change at once. The server answers with what it really became. */
    private void change(DummySettings wanted) {
        if (!canChange) return;
        settings = wanted;
        ClientPacketDistributor.sendToServer(DummyChangePayload.change(dummyId, wanted));
        rebuildWidgets();
    }

    /** From the page for custom armor. The server makes the copies, so the window changes when its answer is there. */
    void changeArmor(boolean copy, int slot) {
        if (canChange) ClientPacketDistributor.sendToServer(new DummyArmorPayload(dummyId, copy, slot));
    }

    /** From the page with poses. The server copies the item for the hand. */
    void changePose(DummyPose pose, int slot) {
        if (canChange) ClientPacketDistributor.sendToServer(new DummyPosePayload(dummyId, pose, slot));
    }

    /** The same with the numbers of the custom pose, and for one of both hands. */
    void changePose(DummyPose pose, DummyShape shape, int slot, boolean offhand) {
        if (canChange) ClientPacketDistributor.sendToServer(new DummyPosePayload(dummyId, pose, Optional.of(shape), slot, offhand));
    }

    /** Sends the custom pose as the window shows it. */
    void changeShape() {
        changePose(DummyPose.CUSTOM, settings.posture().shape(), DummyPosePayload.SAME_ITEM, false);
    }

    /** Only in the window, until it is sent. */
    void showPosture(DummyPosture posture) {
        settings = settings.withPosture(posture);
    }

    void saveOnPaper(String name) {
        if (canChange) ClientPacketDistributor.sendToServer(new DummyPaperPayload(dummyId, name));
    }

    /** While it is true, messages from the server don't change what you are changing yourself. */
    void keepMine(boolean dragging) {
        this.dragging = dragging;
    }

    /** The custom pose has a panel on the left and on the right, and between them you see the dummy itself. */
    boolean isSplit() {
        return showsPosePage() && posePage.isSplit();
    }

    /** The pose while you are changing it on that page. The server doesn't know it yet. Null for all other dummies. */
    static DummyPosture movingOn(TrainingDummy dummy) {
        return Minecraft.getInstance().gui.screen() instanceof TrainingDummyScreen screen && screen.isSplit() && dummy.getId() == screen.dummyId
                ? screen.settings.posture() : null;
    }

    /** The dummy in the world, or null. */
    TrainingDummy dummy() {
        Level level = Minecraft.getInstance().level;
        return level != null && level.getEntity(dummyId) instanceof TrainingDummy dummy ? dummy : null;
    }

    private boolean canPose() {
        return settings.decoration() && settings.player().isPresent();
    }

    DummySettings settings() {
        return settings;
    }

    /** From the list of mobs. */
    void chooseMob(DummyMob mob) {
        change(settings.withMob(mob));
    }

    void choosePlayer(String name) {
        change(settings.withPlayer(name));
    }

    /** From the list of mobs, which stays open. */
    void changeCape() {
        change(settings.withCape(!settings.cape()));
    }

    /** What is special about a mob, for hover texts. */
    static List<Component> describe(DummyMob mob) {
        List<Component> lines = new ArrayList<>();
        lines.add(mob.type().getDescription());
        lines.add(text("armor_health", shorten(mob.armor()), mob.health()).withStyle(ChatFormatting.GRAY));
        if (mob.mobType() != MobType.NORMAL) lines.add(text("mob." + mob.mobType().getSerializedName()).withStyle(ChatFormatting.GRAY));
        if (mob.type().fireImmune()) lines.add(text("no_fire").withStyle(ChatFormatting.GRAY));
        if (mob.knockbackResistance() >= 1) lines.add(text("no_knockback").withStyle(ChatFormatting.GRAY));
        addRules(lines, mob);
        return lines;
    }

    /** Armor and health are not the same for every player: you choose them. */
    private static List<Component> describePlayer(DummyMob mob, String name) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(name));
        addRules(lines, mob);
        return lines;
    }

    private static void addRules(List<Component> lines, DummyMob mob) {
        String rule = "toolleveling.training_dummy.rule." + mob.id().toLanguageKey();
        for (int line = 1; Language.getInstance().has(rule + "." + line); line++) lines.add(Component.translatable(rule + "." + line).withStyle(ChatFormatting.GOLD));
    }

    private void flip(ModConfigSpec.BooleanValue setting) {
        setting.set(!setting.get());
        ClientConfig.SPEC.save();
        rebuildWidgets();
    }

    // ---------------- The widgets of each tab ----------------

    @Override
    protected void init() {
        left = (width - WINDOW_WIDTH) / 2;
        top = Math.max(0, (height - WINDOW_HEIGHT) / 2);
        grooves.clear();
        if (!isSplit()) for (Tab each : Tab.values()) addRenderableWidget(new SideTab(each));
        switch (tab) {
            case STATISTICS -> {
                button(X, 211, 119, 20, text("reset"), () -> ClientPacketDistributor.sendToServer(DummyChangePayload.resetStatistics(dummyId)));
                done(184, 211, 97);
            }
            case TARGET -> {
                if (choosingArmor) armorPage.init();
                else initTarget();
            }
            case SETTINGS -> {
                if (choosingPose) posePage.init();
                else initSettings();
            }
        }
    }

    private void initTarget() {
        Preset current = settings.preset();
        DummyMob mob = settings.mob().map(DummyMob::of).orElse(null);
        String player = settings.player().orElse(null);
        List<Choice> presets = new ArrayList<>();
        for (Preset preset : Preset.values()) {
            Choice choice = new Choice(text("preset." + preset.key), preset == current, () -> change(settings.withPreset(preset)));
            choice.setTooltip(Tooltip.create(text("preset." + preset.key + (player == null ? ".hover" : ".player")).append("\n")
                    .append(text("armor_toughness", shorten(preset.armor(player != null)), shorten(preset.toughness)))));
            presets.add(choice);
        }
        Choice custom = new Choice(text("custom_button"), current == null && (mob == null || player != null), () -> showArmorPage(true));
        custom.setTooltip(hover("preset.custom.hover"));
        custom.opens = true;
        presets.add(custom);
        choices(24, 17, presets.subList(0, 3));
        choices(43, 17, presets.subList(3, 6));
        SteelButton mobs = button(X, 62, WIDTH, 17, mob == null ? text("choose_mob_button") : player != null ? text("like_player", player) : text("like_mob", mob.type().getDescription()),
                () -> Minecraft.getInstance().gui.setScreen(new DummyMobScreen(this, mob, player)));
        mobs.active = canChange;
        mobs.setTooltip(mob == null ? hover("choose_mob.hover") : Tooltip.create(CommonComponents.joinLines(player == null ? describe(mob) : describePlayer(mob, player))));

        // With custom armor these three only show what the pieces give.
        DummyArmor worn = settings.worn();
        boolean locked = !worn.isEmpty();
        double armor = locked ? worn.total(Attributes.ARMOR, settings.armor()) : settings.armor();
        double toughness = locked ? worn.total(Attributes.ARMOR_TOUGHNESS, settings.toughness()) : settings.toughness();
        int protection = locked ? worn.protection(registries()) : settings.protection();
        Slider armorSlider = slider(X, 84, "armor", armor, 0, Math.max(DummySettings.MAX_ARMOR, armor), 1, value -> settings = settings.withArmor((float) value, settings.toughness()));
        Slider toughnessSlider = slider(X2, 84, "toughness", toughness, 0, Math.max(DummySettings.MAX_TOUGHNESS, toughness), 0.5, value -> settings = settings.withArmor(settings.armor(), (float) value));
        Slider protectionSlider = slider(X, 108, "protection", protection, 0, Math.max(DummySettings.MAX_PROTECTION, protection), 1, value -> settings = settings.withProtection((int) value));
        protectionSlider.setTooltip(hover("protection.hover"));
        if (locked) for (Slider slider : List.of(armorSlider, toughnessSlider, protectionSlider)) slider.lock();
        SteelButton resistance = button(X2, 109, HALF, 18, text("resistance", settings.resistance() == 0 ? text("none") : Component.translatable("enchantment.level." + settings.resistance())),
                () -> change(settings.withResistance((settings.resistance() + 1) % (DummySettings.MAX_RESISTANCE + 1))));
        resistance.active = canChange;
        resistance.setTooltip(hover("resistance.hover"));

        List<Choice> types = new ArrayList<>();
        for (MobType type : MobType.values()) {
            Choice choice = new Choice(text("mob." + type.getSerializedName()), type == settings.mobType(), () -> change(settings.withMobType(type)));
            choice.setTooltip(hover("mob." + type.getSerializedName() + ".hover"));
            types.add(choice);
        }
        choices(144, 17, types);

        Choice unlimited = new Choice(text("unlimited"), !settings.simulated(), () -> change(settings.withHealth(false, settings.health())));
        unlimited.bar = 1;
        unlimited.barColor = 0xFF6DB84A;
        unlimited.setTooltip(hover("unlimited.hover"));
        Choice simulated = new Choice(text("simulated"), settings.simulated(), () -> change(settings.withHealth(true, settings.health())));
        simulated.bar = 0.45F;
        simulated.barColor = 0xFFE2463C;
        simulated.setTooltip(hover("simulated.hover"));
        choices(167, 22, List.of(unlimited, simulated));

        slider(X, 197, "health", settings.health(), Math.min(DummySettings.MIN_HEALTH, settings.health()), Math.max(DummySettings.MAX_HEALTH, settings.health()), 10,
                value -> settings = settings.withHealth(settings.simulated(), (int) value)).active = canChange && settings.simulated();
        done(X2, 198, HALF);
    }

    private void initSettings() {
        boolean numbers = ClientConfig.DUMMY_NUMBERS.get();
        toggle(30, "numbers", numbers, true, () -> flip(ClientConfig.DUMMY_NUMBERS));
        smallToggles(numbers);
        toggle(66, "show_dps", ClientConfig.DUMMY_DPS.get(), true, () -> flip(ClientConfig.DUMMY_DPS));

        toggle(96, "decoration", settings.decoration(), canChange, () -> change(settings.withDecoration(!settings.decoration()))).setTooltip(hover("decoration.hover"));
        toggle(114, "look", settings.lookLikeMob(), canChange, () -> change(settings.withLookLikeMob(!settings.lookLikeMob()))).setTooltip(hover("look.hover"));
        if (settings.decoration()) {
            Slider size = slider(X, 137, "size", settings.size(), DummySettings.MIN_SIZE, DummySettings.MAX_SIZE, 5, value -> settings = settings.withSize((int) value));
            size.setWidth(WIDTH);
            size.unit = "%";
            size.middle = 100; // the real size
            size.setTooltip(hover("size.hover"));
            if (canPose()) {
                SteelButton pose = button(X, 170, WIDTH, 18, text("pose", text("pose." + settings.posture().pose().getSerializedName())), () -> showPosePage(true));
                pose.active = canChange && settings.lookLikeMob();
                pose.setTooltip(hover(settings.lookLikeMob() ? "pose.hover" : "pose.no_look"));
            }
        } else {
            toggle(132, "knockback", settings.knockback(), canChange, () -> change(settings.withKnockback(!settings.knockback()))).setTooltip(hover("knockback.hover"));
            toggle(150, "perks", settings.perks(), canChange, () -> change(settings.withPerks(!settings.perks()))).setTooltip(hover("perks.hover"));
            toggle(168, "durability", settings.durability(), canChange, () -> change(settings.withDurability(!settings.durability()))).setTooltip(hover("durability.hover"));
            Slider signal = slider(X, 189, "signal", settings.fullSignal(), DummySettings.MIN_SIGNAL, DummySettings.MAX_SIGNAL, 5, value -> settings = settings.withFullSignal((int) value));
            signal.setWidth(WIDTH);
            signal.unit = " " + text("signal.unit").getString();
            signal.middle = DummySettings.NORMAL_SIGNAL;
            signal.setTooltip(hover("signal.hover"));
        }
        SteelButton who = button(X, 211, 142, 20, text("who", text(settings.everyone() ? "everyone" : isOwner ? "only_me" : "only_owner")),
                () -> change(settings.withEveryone(!settings.everyone())));
        who.active = isOwner;
        who.setTooltip(Tooltip.create(text("who.hover").append("\n").append(ownerName.isEmpty() ? text("no_owner") : text("owner", ownerName))));
        done(207, 211, 74);
    }

    // ---------------- Making widgets, with places from the window's corner ----------------

    SteelButton button(int x, int y, int width, int height, Component text, Runnable onClick) {
        return addRenderableWidget(new SteelButton(left + x, top + y, width, height, text, onClick));
    }

    void showArmorPage(boolean show) {
        choosingArmor = show;
        rebuildWidgets();
    }

    void showPosePage(boolean show) {
        if (!show) posePage.close();
        choosingPose = show;
        if (show) posePage.open();
        rebuildWidgets();
    }

    void rebuild() {
        rebuildWidgets();
    }

    <T extends AbstractWidget> T add(T widget) {
        return addRenderableWidget(widget);
    }

    int left() {
        return left;
    }

    int top() {
        return top;
    }

    /** For looking up enchantments. */
    static HolderLookup.Provider registries() {
        return Minecraft.getInstance().level.registryAccess();
    }

    private void done(int x, int y, int width) {
        button(x, y, width, 20, CommonComponents.GUI_DONE, this::onClose);
    }

    /** A groove as wide as the window's right side. The steel handle is on the selected one. Longer names get more of the width. */
    private void choices(int y, int height, List<Choice> choices) {
        grooves.add(new int[]{X, y + 1, WIDTH, height - 2});
        int names = 0;
        for (Choice choice : choices) names += font.width(choice.getMessage());
        float extra = (float) (WIDTH - names) / choices.size();
        int done = 0;
        boolean lineBefore = false;
        for (int i = 0; i < choices.size(); i++) {
            Choice choice = choices.get(i);
            int start = Math.round(done + extra * i);
            done += font.width(choice.getMessage());
            int end = Math.round(done + extra * (i + 1));
            choice.setRectangle(end - start, height, left + X + start, top + y);
            choice.active = canChange;
            choice.line = lineBefore && !choice.selected;
            lineBefore = !choice.selected;
            addRenderableWidget(choice);
        }
    }

    private Slider slider(int x, int y, String key, double value, double lowest, double highest, double step, DoubleConsumer onMove) {
        Slider slider = new Slider(left + x, top + y, text(key), value, lowest, highest, step, onMove);
        slider.active = canChange;
        return addRenderableWidget(slider);
    }

    private Toggle toggle(int y, String key, boolean on, boolean active, Runnable onClick) {
        return toggle(X, y, WIDTH, text(key), Steel.PALE, on, active, onClick);
    }

    private Toggle toggle(int x, int y, int width, Component text, int color, boolean on, boolean active, Runnable onClick) {
        Toggle toggle = new Toggle(left + x, top + y, width, text, color, on, onClick);
        toggle.active = active;
        return addRenderableWidget(toggle);
    }

    /** Which damage numbers you see. */
    private void smallToggles(boolean active) {
        String[] keys = {"normal", "critical", "perk"};
        int[] colors = {Steel.WHITE, GOLD, PURPLE};
        List<ModConfigSpec.BooleanValue> values = List.of(ClientConfig.DUMMY_NORMAL_NUMBERS, ClientConfig.DUMMY_CRITICAL_NUMBERS, ClientConfig.DUMMY_PERK_NUMBERS);
        int names = 0;
        for (String key : keys) names += font.width(text("numbers." + key));
        float extra = (WIDTH - names) / 3F;
        int done = 0;
        for (int i = 0; i < keys.length; i++) {
            ModConfigSpec.BooleanValue value = values.get(i);
            Component name = text("numbers." + keys[i]);
            int start = Math.round(done + extra * i);
            done += font.width(name);
            toggle(X + start, 48, Math.round(done + extra * (i + 1)) - start, name, colors[i], value.get(), active, () -> flip(value));
        }
    }

    // ---------------- Drawing ----------------

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (isSplit()) { // no blur, so you see the dummy
            Minecraft.getInstance().gui.hud.extractDeferredSubtitles();
            posePage.draw(graphics, partialTick);
            return;
        }
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        Steel.window(graphics, left, top, WINDOW_WIDTH, WINDOW_HEIGHT);
        drawPreview(graphics, mouseX, mouseY, partialTick);
        Steel.slot(graphics, left + SIDE_X, top + TABS_Y, SIDE_WIDTH, 3 * TAB_HEIGHT + 3);
        for (int[] groove : grooves) Steel.slot(graphics, left + groove[0], top + groove[1], groove[2], groove[3]);
        label(graphics, heading(), X, 8, Steel.TITLE);
        Component summary = summary();
        label(graphics, summary, X + WIDTH - font.width(summary), 8, showsNoSpace() ? Steel.LABEL_RED : Steel.LABEL_GREEN);
        switch (tab) {
            case STATISTICS -> drawStatistics(graphics, mouseX, mouseY);
            case TARGET -> {
                if (choosingArmor) {
                    armorPage.draw(graphics, mouseX, mouseY);
                    return;
                }
                label(graphics, text("mob"), X, 134, Steel.LABEL);
                if (!canChange) centered(graphics, text("only_owner_hint"), 222);
            }
            case SETTINGS -> {
                if (choosingPose) {
                    posePage.draw(graphics, partialTick);
                    return;
                }
                label(graphics, text("for_you"), X, 21, Steel.LABEL);
                label(graphics, text("this_dummy"), X, 87, Steel.LABEL);
                if (settings.decoration() && !canPose()) {
                    centered(graphics, text("decoration.info"), 168);
                    centered(graphics, text("decoration.info_2"), 180);
                }
            }
        }
    }

    /** What the dummy looks like with these settings. */
    private void drawPreview(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int x = left + SIDE_X;
        int y = top + 8;
        Steel.rect(graphics, x, y, SIDE_WIDTH, PREVIEW_HEIGHT, Steel.OUTLINE);
        Steel.rect(graphics, x + 1, y + 1, SIDE_WIDTH - 2, PREVIEW_HEIGHT - 2, Steel.DARKER);
        Steel.rect(graphics, x + 1, y + 60, SIDE_WIDTH - 2, PREVIEW_HEIGHT - 61, Steel.DARK);
        Steel.rect(graphics, x + 1, y + 60, SIDE_WIDTH - 2, 1, Steel.SLOT_LOW);
        Level level = Minecraft.getInstance().level;
        TrainingDummy dummy = dummy();
        preview.setName(dummy == null ? null : dummy.getCustomName());
        if (level != null) preview.draw(graphics, level, settings, ticks, x + 1, y + 1, SIDE_WIDTH - 2, PREVIEW_HEIGHT - 2, mouseX, mouseY, partialTick);
    }

    /** It should look like its mob, but has no space for it. */
    boolean showsNoSpace() {
        return noSpace > 10 && tab != Tab.STATISTICS;
    }

    private boolean showsArmorPage() {
        return choosingArmor && tab == Tab.TARGET;
    }

    private boolean showsPosePage() {
        return choosingPose && tab == Tab.SETTINGS;
    }

    private Component heading() {
        if (showsPosePage()) return posePage.heading();
        return showsArmorPage() ? text("custom_armor") : title;
    }

    /** Fits next to the title. */
    private Component summary() {
        if (showsNoSpace()) return noSpace();
        if (showsPosePage()) return posePage.summary();
        if (settings.decoration()) return text("decoration.summary");
        Preset preset = settings.preset();
        Component target = settings.player().isPresent() ? Component.literal(settings.player().get()) : settings.mob().isPresent() ? DummyMob.of(settings.mob().get()).type().getDescription()
                : showsArmorPage() && !settings.worn().isEmpty() ? EntityTypes.ZOMBIE.getDescription() : text("preset." + (preset == null ? "custom" : preset.key));
        Component whole = summary(target);
        int room = WIDTH - font.width(heading()) - 8;
        if (font.width(whole) <= room) return whole;
        int rest = font.width(whole) - font.width(target) + font.width("...");
        return summary(Component.literal(font.plainSubstrByWidth(target.getString(), Math.max(0, room - rest)).trim() + "..."));
    }

    Component noSpace() {
        return text(settings.lookLikeMob() && settings.mob().isPresent() ? "no_space" : "no_space_size");
    }

    private Component summary(Component target) {
        return settings.simulated() ? text("summary_simulated", target, settings.health()) : text("summary_unlimited", target);
    }

    // ---------------- Statistics ----------------

    /** Whether more is better. */
    private enum Better {
        MORE, LESS, NEITHER
    }

    private void drawStatistics(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Steel.box(graphics, left + X, top + 22, WIDTH, 185);
        Steel.rect(graphics, left + X + 1, top + 23, WIDTH - 2, 28, Steel.SLOT_LOW);
        write(graphics, text("session"), X + 6, 41, Steel.PALE);
        right(graphics, text("now"), NOW, 41, Steel.WHITE);
        right(graphics, text("before"), BEFORE, 41, Steel.GRAY);
        weapon(graphics, weapons.now(), NOW, mouseX, mouseY);
        weapon(graphics, weapons.before(), BEFORE, mouseX, mouseY);

        // After a session the current DPS is 0, which says nothing about how good it was.
        row(graphics, 0, "current_dps", Steel.GREEN, stats.active() ? Better.MORE : Better.NEITHER, DummyStats::currentDps, DummyClient::number);
        row(graphics, 1, "highest_dps", Steel.WHITE, Better.MORE, DummyStats::highestDps, DummyClient::number);
        row(graphics, 2, "average_dps", Steel.WHITE, Better.MORE, DummyStats::averageDps, DummyClient::number);
        row(graphics, 3, "last_hit", Steel.WHITE, Better.MORE, DummyStats::lastHit, DummyClient::number);
        row(graphics, 4, "highest_hit", Steel.WHITE, Better.MORE, DummyStats::highestHit, DummyClient::number);
        row(graphics, 5, "average_hit", Steel.WHITE, Better.MORE, DummyStats::averageHit, DummyClient::number);
        row(graphics, 6, "total_damage", Steel.WHITE, Better.MORE, DummyStats::totalDamage, DummyClient::number);
        row(graphics, 7, "perk_damage", PURPLE, Better.MORE, DummyStats::perkDamage, DummyClient::number);
        row(graphics, 8, "total_hits", Steel.WHITE, Better.MORE, DummyStats::hits, TrainingDummyScreen::shorten);
        row(graphics, 9, "critical_hits", GOLD, Better.MORE, DummyStats::crits, crits -> shorten(crits) + (crits == 0 ? "" : " (" + DummyClient.number(100 * crits / stats.hits()) + "%)"));
        row(graphics, 10, "session_time", Steel.WHITE, Better.NEITHER, session -> session.sessionTicks() / 20.0, TrainingDummyScreen::seconds);
        row(graphics, 11, "time_to_kill", Steel.WHITE, Better.LESS, session -> session.killTicks() < 0 ? -1 : session.killTicks() / 20.0, TrainingDummyScreen::seconds);
        row(graphics, 12, "hits_to_kill", Steel.WHITE, Better.LESS, session -> session.killTicks() < 0 ? -1 : session.killHits(), TrainingDummyScreen::shorten);
        row(graphics, 13, "kills", Steel.WHITE, Better.MORE, session -> session.killTicks() < 0 && !settings.simulated() ? -1 : session.kills(), TrainingDummyScreen::shorten);
    }

    /** Where the numbers end. */
    private static final int NOW = X + 144;
    private static final int BEFORE = X + 188;
    private static final int BEFORE_WIDTH = 41;

    /** Above the name of its column. Two swords can look the same, so you can hover over them. */
    private void weapon(GuiGraphicsExtractor graphics, ItemStack weapon, int end, int mouseX, int mouseY) {
        if (weapon.isEmpty()) return;
        int x = left + end - 16;
        int y = top + 24;
        graphics.item(weapon, x, y);
        if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) graphics.setTooltipForNextFrame(font, weapon, mouseX, mouseY);
    }

    /** @param value below 0 = there is none */
    private void row(GuiGraphicsExtractor graphics, int line, String key, int color, Better better, ToDoubleFunction<DummyStats> value, DoubleFunction<String> show) {
        int y = 53 + line * 11;
        if (line > 0) Steel.rect(graphics, left + X + 5, top + y - 2, WIDTH - 10, 1, Steel.LINE);
        write(graphics, text(key), X + 6, y, Steel.GRAY);
        double now = value.applyAsDouble(stats);
        double old = value.applyAsDouble(before);
        boolean hadOne = before.hits() > 0 && old >= 0;
        right(graphics, Component.literal(now < 0 ? "-" : show.apply(now)), NOW, y, color);
        if (key.equals("critical_hits")) show = TrainingDummyScreen::shorten; // the percentage only fits once
        String was = !hadOne ? "-" : show.apply(old);
        if (font.width(was) > BEFORE_WIDTH) was = shorten(Math.floor(old / 1000)) + "k";
        right(graphics, Component.literal(was), BEFORE, y, Steel.GRAY);
        if (!hadOne || now < 0 || stats.hits() == 0 || better == Better.NEITHER) return;

        int x = left + X + WIDTH - 14;
        if (show.apply(now).equals(show.apply(old))) {
            Steel.rect(graphics, x - 3, top + y + 3, 7, 1, Steel.GRAY);
            return;
        }
        boolean up = now > old;
        int arrow = up == (better == Better.MORE) ? Steel.GREEN : Steel.RED;
        for (int i = 0; i < 4; i++) Steel.rect(graphics, x - i, top + y + (up ? 1 + i : 5 - i), 1 + 2 * i, 1, arrow);
    }

    private static String seconds(double value) {
        return DummyClient.number(value) + " s";
    }

    // ---------------- Texts ----------------

    /** Text right on the light window. */
    void label(GuiGraphicsExtractor graphics, Component text, int x, int y, int color) {
        graphics.text(font, text, left + x, top + y, color, false);
    }

    /** Text on a dark box. */
    void write(GuiGraphicsExtractor graphics, Component text, int x, int y, int color) {
        graphics.text(font, text, left + x, top + y, color, color != Steel.GRAY);
    }

    void right(GuiGraphicsExtractor graphics, Component text, int end, int y, int color) {
        write(graphics, text, end - font.width(text), y, color);
    }

    private void centered(GuiGraphicsExtractor graphics, Component text, int y) {
        label(graphics, text, X + (WIDTH - font.width(text)) / 2, y, Steel.LABEL);
    }

    /** 15 instead of 15.0, but 13.2 stays 13.2. */
    static String shorten(double value) {
        return value == Math.rint(value) ? String.valueOf((int) value) : String.format(Locale.ROOT, "%.1f", value);
    }

    /** Closes when the dummy is gone or you walked away. */
    @Override
    public void tick() {
        Minecraft game = Minecraft.getInstance();
        if (game.player == null || game.level == null) return;
        ticks++;
        if (showsPosePage()) posePage.tick();
        if (game.level.getEntity(dummyId) instanceof TrainingDummy dummy) {
            missing = 0;
            boolean wrongLook = settings.lookLikeMob() && settings.mob().isPresent() && dummy.look() == null;
            boolean wrongSize = !dragging && settings.decoration() && Math.round(dummy.getScale() * 100) != settings.size();
            noSpace = wrongLook || wrongSize ? noSpace + 1 : 0; // it takes a moment to change
            if (dummy.distanceToSqr(game.player) > 32 * 32) super.onClose();
        } else if (++missing > 20) { // another mob type makes it another entity, which can take a moment to arrive
            super.onClose();
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return showsPosePage() && posePage.scrollBy(scrollY) || super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        boolean button = event.button() == InputConstants.MOUSE_BUTTON_LEFT || event.button() == InputConstants.MOUSE_BUTTON_RIGHT;
        if (!button || !isSplit() || posePage.isOnPanel(event.x(), event.y())) return false;
        looking = true;
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double x, double y) {
        if (!looking || !isSplit()) return super.mouseDragged(event, x, y);
        DummyWalk.look(x, y);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        looking = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return !event.isEscape() && isSplit() && DummyWalk.isWalkingKey(event) || super.keyPressed(event);
    }

    /** Esc goes back from the armor page or the poses first. */
    @Override
    public void onClose() {
        if (showsArmorPage()) showArmorPage(false);
        else if (showsPosePage()) {
            if (!posePage.back()) showPosePage(false);
        }
        else super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---------------- The widgets ----------------

    /** A tab on the left. The handle of the big slider is on the open one. */
    private class SideTab extends AbstractButton {

        private final Tab opens;

        SideTab(Tab opens) {
            super(left + SIDE_X, top + TABS_Y + 1 + opens.ordinal() * TAB_HEIGHT, SIDE_WIDTH, TAB_HEIGHT, text(opens.key));
            this.opens = opens;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            if (tab == opens && !choosingArmor && !choosingPose) return;
            if (choosingPose) posePage.close();
            tab = opens;
            choosingArmor = false;
            choosingPose = false;
            rebuildWidgets();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            boolean open = tab == opens;
            boolean bright = open || isHoveredOrFocused();
            if (open) Steel.knob(graphics, getX() - 2, getY(), getWidth() + 4, getHeight(), true, false);
            int x = getX() + 16;
            int y = getY() + 7;
            int color = open ? Steel.INK : bright ? Steel.WHITE : Steel.PALE;
            switch (opens) {
                case STATISTICS -> {
                    for (int i = 0; i < 3; i++) Steel.rect(graphics, x + i * 5, y + 8 - i * 4, 4, 5 + i * 4, color);
                }
                case TARGET -> {
                    Steel.rect(graphics, x, y - 1, 15, 15, Steel.OUTLINE);
                    for (int i = 0; i < 3; i++) Steel.rect(graphics, x + 1 + i * 2, y + i * 2, 13 - i * 4, 13 - i * 4, i == 1 ? Steel.WHITE : 0xFFE2463C);
                }
                case SETTINGS -> {
                    int[] handles = {3, 9, 5};
                    for (int i = 0; i < 3; i++) {
                        Steel.rect(graphics, x, y + 1 + i * 5, 14, 2, color);
                        Steel.rect(graphics, x + handles[i], y + i * 5, 3, 4, i == 1 ? 0xFFE2463C : 0xFF35C24A);
                    }
                }
            }
            graphics.text(font, getMessage(), getX() + (getWidth() - font.width(getMessage()) + 1) / 2, y + 19, color, !open);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** One of a few choices in a groove. The selected one is the steel handle. The health modes have a small bar in them. */
    private class Choice extends AbstractButton {

        private final boolean selected;
        private final Runnable onClick;
        /** It opens a page, also when it is selected already. */
        private boolean opens;
        /** A line between this one and the one before it. */
        private boolean line;
        private float bar = -1;
        private int barColor;

        Choice(Component name, boolean selected, Runnable onClick) {
            super(0, 0, 0, 0, name);
            this.selected = selected;
            this.onClick = onClick;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            if (!selected || opens) onClick.run();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            boolean hovered = active && !selected && isHoveredOrFocused();
            if (selected) Steel.knob(graphics, getX(), getY(), getWidth(), getHeight(), active, opens && active && isHoveredOrFocused());
            else if (hovered) Steel.rect(graphics, getX() + 1, getY() + 2, getWidth() - 2, getHeight() - 4, Steel.RIDGE);
            if (line) Steel.rect(graphics, getX(), getY() + 4, 1, getHeight() - 8, Steel.DARK);
            int color = selected ? active ? Steel.INK : Steel.INK_OFF : hovered ? Steel.WHITE : active ? Steel.PALE : Steel.GRAY;
            int textY = getY() + (getHeight() - 8) / 2 - (bar >= 0 ? 3 : 0);
            graphics.text(font, getMessage(), getX() + (getWidth() - font.width(getMessage()) + 1) / 2, textY, color, !selected);
            if (bar >= 0) {
                Steel.rect(graphics, getX() + 7, getBottom() - 6, getWidth() - 14, 3, Steel.DARK);
                Steel.rect(graphics, getX() + 7, getBottom() - 6, (int) ((getWidth() - 14) * bar), 3, barColor);
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** A row with a name and an iron switch. Click anywhere on it. */
    static class Toggle extends AbstractButton {

        private final int color;
        private final boolean on;
        private final Runnable onClick;

        Toggle(int x, int y, int width, Component name, int color, boolean on, Runnable onClick) {
            super(x, y, width, 17, name);
            this.color = color;
            this.on = on;
            this.onClick = onClick;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            onClick.run();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            Steel.box(graphics, getX(), getY(), getWidth(), getHeight());
            graphics.text(Minecraft.getInstance().font, getMessage(), getX() + 6, getY() + 5, color, true);
            IronSwitch.draw(graphics, getRight() - IronSwitch.WIDTH - 4, getY() + 2, on, active, active && isHoveredOrFocused());
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** A name, a value and a thin slider under them, green up to its handle. The server only hears of it when you let go. */
    private class Slider extends AbstractWidget {

        private static final int HANDLE = 11;

        private final Component name;
        private final double lowest;
        private final double highest;
        private final double step;
        private final DoubleConsumer onMove;
        private double value;
        private String unit = "";
        /** The value in the middle of the slider. */
        private double middle;
        /** The value comes from custom armor. */
        private boolean locked;

        Slider(int x, int y, Component name, double value, double lowest, double highest, double step, DoubleConsumer onMove) {
            super(x, y, HALF, 20, name);
            this.name = name;
            this.value = value;
            this.lowest = lowest;
            this.highest = highest;
            this.middle = (lowest + highest) / 2;
            this.step = step;
            this.onMove = onMove;
        }

        private void lock() {
            locked = true;
            active = false;
            setTooltip(hover("locked.hover"));
        }

        private void moveTo(double wanted) {
            value = Mth.clamp(Math.round(wanted / step) * step, lowest, highest);
            onMove.accept(value);
        }

        private void moveToMouse(MouseButtonEvent event) {
            double share = Mth.clamp((event.x() - getX() - HANDLE / 2.0) / (getWidth() - HANDLE), 0, 1);
            moveTo(share < 0.5 ? Mth.lerp(share * 2, lowest, middle) : Mth.lerp(share * 2 - 1, middle, highest));
        }

        /** Where the handle is, 0 to 1. */
        private double share() {
            return value < middle ? (value - lowest) / (middle - lowest) / 2 : 0.5 + (value - middle) / (highest - middle) / 2;
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            dragging = true;
            moveToMouse(event);
        }

        @Override
        protected void onDrag(MouseButtonEvent event, double x, double y) {
            if (dragging) moveToMouse(event);
        }

        @Override
        public void onRelease(MouseButtonEvent event) {
            if (!dragging) return;
            dragging = false;
            change(settings);
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            if (!active || !event.isLeft() && !event.isRight()) return false;
            moveTo(value + (event.isLeft() ? -step : step));
            change(settings);
            return true;
        }

        private static void drawLock(GuiGraphicsExtractor graphics, int x, int y) {
            Steel.rect(graphics, x + 2, y, 4, 1, Steel.LABEL_OFF);
            Steel.rect(graphics, x + 1, y + 1, 1, 2, Steel.LABEL_OFF);
            Steel.rect(graphics, x + 6, y + 1, 1, 2, Steel.LABEL_OFF);
            Steel.rect(graphics, x, y + 3, 8, 5, Steel.LABEL_OFF);
            Steel.rect(graphics, x + 3, y + 5, 2, 1, Steel.WINDOW);
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int textColor = active ? Steel.TITLE : Steel.LABEL_OFF;
            String number = shorten(value) + unit;
            graphics.text(font, name, getX(), getY(), textColor, false);
            graphics.text(font, number, getRight() - font.width(number), getY(), textColor, false);
            if (locked) drawLock(graphics, getX() + font.width(name) + 4, getY() - 1);
            Steel.slot(graphics, getX(), getY() + 11, getWidth(), 7);
            int handle = (int) Math.round(share() * (getWidth() - HANDLE));
            if (active) {
                Steel.rect(graphics, getX() + 1, getY() + 12, handle, 5, 0xFF3FAE4E);
                Steel.rect(graphics, getX() + 1, getY() + 12, handle, 1, 0xFF2C7A38);
                Steel.rect(graphics, getX() + 1, getY() + 13, handle, 1, Steel.GREEN);
            }
            int x = getX() + handle;
            Steel.knob(graphics, x, getY() + 9, HANDLE, 11, active, active && isHoveredOrFocused());
            for (int i = 0; i < 3; i++) Steel.rect(graphics, x + 3 + i * 2, getY() + 12, 1, 5, active ? Steel.RIDGE : Steel.SLOT);
            handleCursor(graphics);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
