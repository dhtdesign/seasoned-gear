package com.dhtdesign.toolleveling.advancement;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.author.Author;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.registry.ModVillagers;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltItem;
import com.dhtdesign.toolleveling.toolbelt.ToolBelts;
import com.dhtdesign.toolleveling.toolkit.UtilityToolkitItem;
import com.dhtdesign.toolleveling.toolkit.Workstation;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.othergear.OtherGear;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import com.dhtdesign.toolleveling.upgrade.diverslens.DiversLens;
import com.dhtdesign.toolleveling.upgrade.flight.FlightEvents;
import com.dhtdesign.toolleveling.upgrade.ocean.OceanCard;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Decides when a player gets the mod's advancements.
 * Most of them only look at what you have or wear, every 2 seconds. So levels and items from before the advancements existed count too.
 * The others happen at one moment and are given there: ToolProgression.tryUpgrade (Moving Up), Lumberjack (Timber!),
 * Soulbound (Never Letting Go), LunchBoxEvents (Balanced Diet) and TrainingDummy (Stop Hitting Yourself, One Punch).
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class AdvancementEvents {

    private static final int CHECK_INTERVAL = 40; // ticks
    private static final int OLD_RELIABLE_LEVEL = 25;
    private static final int TOP_LEVEL = 50;
    /** The size of the tree for Timber!, with the log you chop yourself. */
    public static final int TIMBER_LOGS = 40;
    private static final float ONE_PUNCH_DAMAGE = 100;
    /** How close you must be to the author of this mod for Met the Maker, in blocks. */
    private static final double MEETING_DISTANCE = 16;

    private static final Map<String, TagKey<Item>> TRADES = Map.of(
            "pickaxe", ItemTags.PICKAXES, "axe", ItemTags.AXES, "shovel", ItemTags.SHOVELS, "hoe", ItemTags.HOES, "sword", ItemTags.SWORDS);

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !ToolConfig.isLoaded()) return;
        if ((player.tickCount + player.getId()) % CHECK_INTERVAL != 0 || !player.isAlive() || player.isSpectator()) return;
        checkItems(player);
        checkWorn(player);
        checkMeeting(player);
    }

    private static void checkMeeting(ServerPlayer player) {
        ServerPlayer author = player.level().getServer().getPlayerList().getPlayer(Author.ID);
        if (author == null || author == player || author.isSpectator() || author.level() != player.level()) return;
        if (author.distanceToSqr(player) <= MEETING_DISTANCE * MEETING_DISTANCE) ModAdvancement.MET_THE_MAKER.award(player);
    }

    /** Everything the player carries, and the tools in their Tool Belts. */
    private static void checkItems(ServerPlayer player) {
        List<ItemStack> belts = ToolBelts.carried(player);
        List<ItemStack> items = new ArrayList<>();
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (!inventory.getItem(slot).isEmpty()) items.add(inventory.getItem(slot));
        }
        for (ItemStack belt : belts) items.addAll(ToolBeltItem.data(belt).allItems());

        int highest = 0;
        int cards = 0;
        for (ItemStack stack : items) {
            int level = ToolProgression.getLevel(stack);
            highest = Math.max(highest, level);
            if (level >= TOP_LEVEL) {
                TRADES.forEach((name, tag) -> {
                    if (stack.is(tag)) ModAdvancement.JACK_OF_ALL_TRADES.award(player, name);
                });
            }
            // Smithed into netherite, or upgraded before the mod had advancements: found netherite gear has a lower level.
            if (level >= ToolProgression.tierMaxLevelAt(ToolProgression.DIAMOND_TIER) && ToolProgression.tierIndex(stack.getItem()) > ToolProgression.DIAMOND_TIER) {
                ModAdvancement.MOVING_UP.award(player);
            }
            if (ToolProgression.isBroken(stack)) ModAdvancement.BUTTERFINGERS.award(player);
            if (stack.getMaxStackSize() == 1) cards = Math.max(cards, UpgradeCards.installed(stack).size());

            if (stack.is(ModItems.ANCIENT_TOME.get())) ModAdvancement.LOST_KNOWLEDGE.award(player);
            if (UtilityToolkitItem.isToolkit(stack)) checkToolkit(player, stack);
        }
        if (highest >= 1) ModAdvancement.ROOT.award(player);
        if (highest >= OLD_RELIABLE_LEVEL) ModAdvancement.OLD_RELIABLE.award(player);
        if (highest >= TOP_LEVEL) ModAdvancement.FULLY_SEASONED.award(player);
        if (cards >= 1) ModAdvancement.HOUSE_RULES.award(player);
        ModAdvancement.FULL_HAND.awardCount(player, Math.min(cards, 5));

        for (ItemStack belt : belts) {
            int tools = ToolBeltItem.data(belt).count();
            // A server can give belts fewer slots: then a full one is enough.
            ModAdvancement.TOOL_TIME.awardCount(player, tools >= ToolBeltItem.openSlots() ? 9 : tools);
        }
    }

    /** One criterion for each workstation. The ones a server turned off can't be unlocked, so they count too. */
    private static void checkToolkit(ServerPlayer player, ItemStack toolkit) {
        for (Workstation station : Workstation.values()) {
            if (UtilityToolkitItem.data(toolkit).has(station) || !station.isEnabled()) {
                ModAdvancement.WORKSHOP_IN_A_POCKET.award(player, station.getSerializedName());
            }
        }
    }

    private static void checkWorn(ServerPlayer player) {
        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            ItemStack piece = player.getItemBySlot(slot);
            if (ToolProgression.getLevel(piece) >= TOP_LEVEL && (ToolProgression.isArmor(piece) || OtherGear.isArmor(piece))) {
                ModAdvancement.DRESSED_TO_IMPRESS.award(player, slot.getSerializedName());
            }
        }
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (player.isUnderWater() && OceanCard.hasUpgrade(helmet) && DiversLens.hasUpgrade(helmet)) ModAdvancement.CLEAR_WATERS.award(player);

        ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
        if (player.getAbilities().flying && !player.isCreative() && FlightEvents.isCreativeMode(chestplate) && FlightEvents.isOn(chestplate)) {
            ModAdvancement.NO_ELYTRA_NEEDED.award(player);
        }
    }

    @SubscribeEvent
    public static void onTrade(TradeWithVillagerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getAbstractVillager() instanceof Villager villager
                && villager.getVillagerData().profession().is(ModVillagers.GEARSMITH.getId())) {
            ModAdvancement.TRADE_SECRETS.award(player);
        }
    }

    /** Called by the Training Dummy for every hit, with the damage it shows. Fire, poison and wither don't count. */
    public static void onDummyHit(ServerPlayer player, TrainingDummy dummy, float damage) {
        if (dummy.playerName().equalsIgnoreCase(player.getGameProfile().name())) ModAdvancement.STOP_HITTING_YOURSELF.award(player);
        if (damage >= ONE_PUNCH_DAMAGE) ModAdvancement.ONE_PUNCH.award(player);
    }
}
