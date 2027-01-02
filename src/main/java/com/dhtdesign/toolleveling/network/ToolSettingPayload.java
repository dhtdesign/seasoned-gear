package com.dhtdesign.toolleveling.network;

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
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent from the Tool Settings screen to the server when the player clicks a toggle button.
 * The server checks the held tool again before changing anything.
 */
@EventBusSubscriber(modid = "toolleveling")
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
    /** The four shears perks: 9 to 12, in the order of ShearsPerk. */
    private static final int FIRST_SHEARS_PERK = 9;

    /** 13: the first number after the shears perks. */
    public static final int SNIPER_SWITCH = 13;

    /** The four spear perks: 14 to 17, in the order of SpearPerk. */
    private static final int FIRST_SPEAR_PERK = 14;

    /** The five sword perks: 18 to 22, in the order of SwordPerk. */
    private static final int FIRST_SWORD_PERK = 18;

    public static int swordPerk(SwordPerk perk) {
        return FIRST_SWORD_PERK + perk.ordinal();
    }

    public static final int FLIGHT = 33;
    /** Elytra or creative flight (with the Creative Flight card). */
    public static final int FLIGHT_MODE = 34;
    /** Hedge Trimmer's Shear / Break / Void button (Void only with the Void Filter card). */
    public static final int HEDGE_TRIMMER_MODE = 35;

    /** The six fishing rod perks: 40 to 45, in the order of FishingPerk. */
    private static final int FIRST_FISHING_PERK = 40;

    /** The five brush perks: 46 to 50, in the order of BrushPerk. */
    private static final int FIRST_BRUSH_PERK = 46;

    /** The five boots perks: 51 to 55, in the order of BootsPerk. */
    private static final int FIRST_BOOTS_PERK = 51;

    /** The four forestry perks of axes: 56 to 59, in the order of AxePerk. */
    private static final int FIRST_AXE_PERK = 56;

    /** The six bow perks: 65 to 70, in the order of BowPerk. */
    private static final int FIRST_BOW_PERK = 65;

    /** The five pickaxe perks: 71 to 75, in the order of PickaxePerk. (Vein Miner is 0.) */
    private static final int FIRST_PICKAXE_PERK = 71;

    /** 1x1, 3x3 or 5x5, for a tool with the 5x5 card: 76 to 78, in the order of AreaMiningMode. */
    private static final int FIRST_AREA_MINING_MODE = 76;

    /** The key that goes to the next pattern. */
    public static final int AREA_MINING_NEXT = 79;

    /** Scrolling to another Vein Miner shape. */
    public static final int VEIN_SHAPE_NEXT = 80;
    public static final int VEIN_SHAPE_PREVIOUS = 81;

    public static final int AREA_HARVEST = 82;

    /** The five newer hoe perks: 83 to 87, in the order of HoePerk. */
    private static final int FIRST_HOE_PERK = 83;

    /** These two also have their own key. */
    public static final int NIGHT_VISION = 88;
    public static final int STEP_ASSIST = 89;

    /** The five chestplate perks: 90 to 94, in the order of ChestplatePerk. */
    private static final int FIRST_CHESTPLATE_PERK = 90;

    /** The five shield perks: 95 to 99, in the order of ShieldPerk. */
    private static final int FIRST_SHIELD_PERK = 95;

    public static final int DANGER_SENSE = 100;
    public static final int SWIFT_STRIDE = 101;
    public static final int DIVERS_LENS = 102;
    public static final int FROST_WALKER = 103;
    public static final int MAGMA_WALKER = 104;

    public static int shieldPerk(ShieldPerk perk) {
        return FIRST_SHIELD_PERK + perk.ordinal();
    }

    public static int hoePerk(HoePerk perk) {
        return FIRST_HOE_PERK + perk.ordinal();
    }

    public static int areaMiningMode(AreaMiningMode mode) {
        return FIRST_AREA_MINING_MODE + mode.ordinal();
    }

    public static int pickaxePerk(PickaxePerk perk) {
        return FIRST_PICKAXE_PERK + perk.ordinal();
    }

    public static int bowPerk(BowPerk perk) {
        return FIRST_BOW_PERK + perk.ordinal();
    }

    public static int axePerk(AxePerk perk) {
        return FIRST_AXE_PERK + perk.ordinal();
    }

    public static int bootsPerk(BootsPerk perk) {
        return FIRST_BOOTS_PERK + perk.ordinal();
    }

    public static int brushPerk(BrushPerk perk) {
        return FIRST_BRUSH_PERK + perk.ordinal();
    }

    public static int fishingPerk(FishingPerk perk) {
        return FIRST_FISHING_PERK + perk.ordinal();
    }

    public static int chestplatePerk(ChestplatePerk perk) {
        return FIRST_CHESTPLATE_PERK + perk.ordinal();
    }

    public static int spearPerk(SpearPerk perk) {
        return FIRST_SPEAR_PERK + perk.ordinal();
    }

    public static int shearsPerk(ShearsPerk perk) {
        return FIRST_SHEARS_PERK + perk.ordinal();
    }

    public static final Type<ToolSettingPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "tool_setting"));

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
            switch (payload.setting()) {
                case VEIN_MINER -> ToolProgression.toggleVeinMiner(player);
                case AREA_MINING -> AreaMiner.toggle(player);
                case AREA_MINING_NEXT -> AreaMiner.next(player);
                case VEIN_SHAPE_NEXT -> VeinShape.scroll(player, 1);
                case VEIN_SHAPE_PREVIOUS -> VeinShape.scroll(player, -1);
                case LUMBERJACK -> ToolProgression.toggleLumberjack(player);
                case BARK_STRIPPER -> BarkStripper.toggle(player);
                case ENCHANT_SWITCH -> EnchantSwitch.toggle(player);
                case COLUMN_CLEARER -> ToolProgression.toggleColumnClearer(player);
                case AREA_HARVEST -> ToolProgression.toggleAreaHarvest(player);
                case MAGNET -> Magnet.toggle(player);
                case AUTO_SMELT -> AutoSmelt.toggle(player);
                case SNIPER_SWITCH -> Sniper.toggle(player);
                case VOID_FILTER -> VoidFilter.toggle(player);
                case FLIGHT -> FlightEvents.toggle(player);
                case FLIGHT_MODE -> FlightEvents.toggleMode(player);
                case NIGHT_VISION -> Helmet.toggleNightVisionSetting(player);
                case DANGER_SENSE -> Helmet.INSTANCE.toggle(player, Helmet.DANGER_SENSE);
                case SWIFT_STRIDE -> Leggings.INSTANCE.toggle(player, Leggings.SWIFT_STRIDE);
                case STEP_ASSIST -> StepAssist.toggleSetting(player);
                case FROST_WALKER -> MagmaWalker.toggle(player, false);
                case MAGMA_WALKER -> MagmaWalker.toggle(player, true);
                case DIVERS_LENS -> DiversLens.toggleSetting(player);
                case HEDGE_TRIMMER_MODE -> HedgeTrimmer.nextMode(player);
                default -> {
                    for (AreaMiningMode mode : AreaMiningMode.values()) {
                        if (payload.setting() == areaMiningMode(mode)) AreaMiner.choose(player, mode);
                    }
                    for (ShearsPerk perk : ShearsPerk.values()) {
                        if (payload.setting() == shearsPerk(perk)) perk.toggle(player);
                    }
                    for (ChestplatePerk perk : ChestplatePerk.values()) {
                        if (payload.setting() == chestplatePerk(perk)) perk.toggle(player);
                    }
                    for (ShieldPerk perk : ShieldPerk.values()) {
                        if (payload.setting() == shieldPerk(perk)) perk.toggle(player);
                    }
                    for (BootsPerk perk : BootsPerk.values()) {
                        if (payload.setting() == bootsPerk(perk)) perk.toggle(player);
                    }
                    for (PickaxePerk perk : PickaxePerk.values()) {
                        if (payload.setting() == pickaxePerk(perk)) perk.toggle(player);
                    }
                    for (HoePerk perk : HoePerk.values()) {
                        if (payload.setting() == hoePerk(perk)) perk.toggle(player);
                    }
                    for (AxePerk perk : AxePerk.values()) {
                        if (payload.setting() == axePerk(perk)) perk.toggle(player);
                    }
                    for (SpearPerk perk : SpearPerk.values()) {
                        if (payload.setting() == spearPerk(perk)) perk.toggle(player);
                    }
                    for (BowPerk perk : BowPerk.values()) {
                        if (payload.setting() == bowPerk(perk)) perk.toggle(player);
                    }
                    for (FishingPerk perk : FishingPerk.values()) {
                        if (payload.setting() == fishingPerk(perk)) perk.toggle(player);
                    }
                    for (BrushPerk perk : BrushPerk.values()) {
                        if (payload.setting() == brushPerk(perk)) perk.toggle(player);
                    }
                    for (SwordPerk perk : SwordPerk.values()) {
                        if (payload.setting() == swordPerk(perk)) perk.toggle(player);
                    }
                }
            }
        });
    }
}
