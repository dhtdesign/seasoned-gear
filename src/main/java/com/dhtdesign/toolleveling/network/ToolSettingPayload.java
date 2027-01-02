package com.dhtdesign.toolleveling.network;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.armor.ArmorPiece;
import com.dhtdesign.toolleveling.armor.boots.BootsPerk;
import com.dhtdesign.toolleveling.armor.chestplate.ChestplatePerk;
import com.dhtdesign.toolleveling.armor.helmet.Helmet;
import com.dhtdesign.toolleveling.armor.leggings.Leggings;
import com.dhtdesign.toolleveling.tools.axe.AxePerk;
import com.dhtdesign.toolleveling.tools.axe.BarkStripper;
import com.dhtdesign.toolleveling.tools.bow.BowPerk;
import com.dhtdesign.toolleveling.tools.brush.BrushPerk;
import com.dhtdesign.toolleveling.tools.fishingrod.FishingPerk;
import com.dhtdesign.toolleveling.tools.hoe.HoePerk;
import com.dhtdesign.toolleveling.tools.pick.PickaxePerk;
import com.dhtdesign.toolleveling.tools.pick.VeinShape;
import com.dhtdesign.toolleveling.tools.shears.HedgeTrimmer;
import com.dhtdesign.toolleveling.tools.shears.ShearsPerk;
import com.dhtdesign.toolleveling.tools.shield.ShieldPerk;
import com.dhtdesign.toolleveling.tools.spear.SpearPerk;
import com.dhtdesign.toolleveling.tools.sword.SwordPerk;
import com.dhtdesign.toolleveling.tools.PerkSwitch;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiningMode;
import com.dhtdesign.toolleveling.upgrade.autosmelt.AutoSmelt;
import com.dhtdesign.toolleveling.upgrade.EnchantSwitch;
import com.dhtdesign.toolleveling.upgrade.flight.FlightEvents;
import com.dhtdesign.toolleveling.upgrade.magnet.Magnet;
import com.dhtdesign.toolleveling.upgrade.sniper.Sniper;
import com.dhtdesign.toolleveling.upgrade.diverslens.DiversLens;
import com.dhtdesign.toolleveling.upgrade.stepassist.StepAssist;
import com.dhtdesign.toolleveling.upgrade.magma.MagmaWalker;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent from the Tool Settings screen to the server when the player clicks a toggle button.
 * The server checks the held tool again before changing anything.
 *
 * Every switch has a number and one line in the list below. The button asks this list for its number and the server asks it what to do,
 * so a switch that isn't in the list gives an error right away, instead of a button that does nothing.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public record ToolSettingPayload(int setting) implements CustomPacketPayload {

    public static final int VEIN_MINER = 0;
    public static final int AREA_MINING = 1;
    public static final int LUMBERJACK = 2;
    public static final int ENCHANT_SWITCH = 3;
    public static final int MAGNET = 4;
    public static final int COLUMN_CLEARER = 5;
    public static final int AUTO_SMELT = 6;
    public static final int VOID_FILTER = 7;
    public static final int BARK_STRIPPER = 8;
    public static final int SNIPER_SWITCH = 13;
    public static final int FLIGHT = 33;
    /** Elytra or creative flight (with the Creative Flight card). */
    public static final int FLIGHT_MODE = 34;
    /** Hedge Trimmer's Shear / Break / Void button (Void only with the Void Filter card). */
    public static final int HEDGE_TRIMMER_MODE = 35;
    /** The key that goes to the next pattern. */
    public static final int AREA_MINING_NEXT = 79;
    /** Scrolling to another Vein Miner shape. */
    public static final int VEIN_SHAPE_NEXT = 80;
    public static final int VEIN_SHAPE_PREVIOUS = 81;
    public static final int AREA_HARVEST = 82;
    /** These two also have their own key. */
    public static final int NIGHT_VISION = 88;
    public static final int STEP_ASSIST = 89;
    private static final int DANGER_SENSE = 100;
    private static final int SWIFT_STRIDE = 101;
    public static final int DIVERS_LENS = 102;
    public static final int FROST_WALKER = 103;
    public static final int MAGMA_WALKER = 104;

    /** What the server does for each number. */
    private static final Map<Integer, Consumer<ServerPlayer>> ACTIONS = new HashMap<>();
    /** The numbers of perks and of 1x1, 3x3 and 5x5. */
    private static final Map<Object, Integer> NUMBERS = new HashMap<>();

    static {
        add(VEIN_MINER, ToolProgression::toggleVeinMiner);
        add(AREA_MINING, AreaMiner::toggle);
        add(LUMBERJACK, ToolProgression::toggleLumberjack);
        add(ENCHANT_SWITCH, EnchantSwitch::toggle);
        add(MAGNET, Magnet::toggle);
        add(COLUMN_CLEARER, ToolProgression::toggleColumnClearer);
        add(AUTO_SMELT, AutoSmelt::toggle);
        add(VOID_FILTER, VoidFilter::toggle);
        add(BARK_STRIPPER, BarkStripper::toggle);
        addPerks(9, ShearsPerk.values()); // to 12
        add(SNIPER_SWITCH, Sniper::toggle); // 13
        addPerks(14, SpearPerk.values()); // to 17
        addPerks(18, SwordPerk.values()); // to 22
        add(FLIGHT, FlightEvents::toggle); // 33
        add(FLIGHT_MODE, FlightEvents::toggleMode);
        add(HEDGE_TRIMMER_MODE, HedgeTrimmer::nextMode);
        addPerks(40, FishingPerk.values()); // to 45
        addPerks(46, BrushPerk.values()); // to 50
        addPerks(51, BootsPerk.values()); // to 55
        addPerks(56, AxePerk.values()); // to 59
        addPerks(65, BowPerk.values()); // to 70
        addPerks(71, PickaxePerk.values()); // to 75
        addAll(76, AreaMiningMode.values(), (mode, player) -> AreaMiner.choose(player, mode)); // to 78
        add(AREA_MINING_NEXT, AreaMiner::next); // 79
        add(VEIN_SHAPE_NEXT, player -> VeinShape.scroll(player, 1));
        add(VEIN_SHAPE_PREVIOUS, player -> VeinShape.scroll(player, -1));
        add(AREA_HARVEST, ToolProgression::toggleAreaHarvest);
        addPerks(83, HoePerk.values()); // to 87
        add(NIGHT_VISION, Helmet::toggleNightVisionSetting); // 88
        add(STEP_ASSIST, StepAssist::toggleSetting);
        addPerks(90, ChestplatePerk.values()); // to 94
        addPerks(95, ShieldPerk.values()); // to 99
        addArmorPerk(DANGER_SENSE, Helmet.INSTANCE, Helmet.DANGER_SENSE); // 100
        addArmorPerk(SWIFT_STRIDE, Leggings.INSTANCE, Leggings.SWIFT_STRIDE);
        add(DIVERS_LENS, DiversLens::toggleSetting);
        add(FROST_WALKER, player -> MagmaWalker.toggle(player, false));
        add(MAGMA_WALKER, player -> MagmaWalker.toggle(player, true));
    }

    private static void add(int number, Consumer<ServerPlayer> action) {
        if (ACTIONS.put(number, action) != null) throw new IllegalStateException("Two switches in Tool Settings have number " + number);
    }

    /** One number for each, in order, starting at first. */
    private static <T> void addAll(int first, T[] choices, BiConsumer<T, ServerPlayer> action) {
        for (int i = 0; i < choices.length; i++) {
            T choice = choices[i];
            add(first + i, player -> action.accept(choice, player));
            NUMBERS.put(choice, first + i);
        }
    }

    private static void addPerks(int first, PerkSwitch[] perks) {
        addAll(first, perks, PerkSwitch::toggle);
    }

    private static void addArmorPerk(int number, ArmorPiece piece, ArmorPiece.SwitchPerk perk) {
        add(number, player -> piece.toggle(player, perk));
        NUMBERS.put(perk, number);
    }

    public static int numberOf(PerkSwitch perk) {
        return find(perk);
    }

    public static int numberOf(ArmorPiece.SwitchPerk perk) {
        return find(perk);
    }

    public static int numberOf(AreaMiningMode mode) {
        return find(mode);
    }

    private static int find(Object choice) {
        Integer number = NUMBERS.get(choice);
        if (number == null) throw new IllegalArgumentException(choice + " has no line in ToolSettingPayload, so its button can't work");
        return number;
    }

    /** All numbers that do something. (For the test.) */
    static Set<Integer> numbers() {
        return Set.copyOf(ACTIONS.keySet());
    }

    public static final Type<ToolSettingPayload> TYPE =
            new Type<>(ToolLeveling.id("tool_setting"));

    public static final StreamCodec<ByteBuf, ToolSettingPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(ToolSettingPayload::new, ToolSettingPayload::setting);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            Consumer<ServerPlayer> action = ACTIONS.get(payload.setting());
            if (action != null) action.accept(player);
            else ToolLeveling.LOGGER.debug("Unknown number for a switch in Tool Settings: {}", payload.setting()); // another version of the mod
        });
    }
}
