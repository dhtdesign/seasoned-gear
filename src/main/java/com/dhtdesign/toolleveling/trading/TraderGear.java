package com.dhtdesign.toolleveling.trading;

import com.dhtdesign.toolleveling.armor.ArmorPiece;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Wandering traders sell leveled gear: 2 random pieces, level 30, 64 emeralds each, on top of their normal trades.
 * The numbers are in config/ToolConfig (section wanderingTrader).
 *
 * The gear is added just before a player opens the trades for the first time. The game saves a trader's offers,
 * so the same trader always shows the same two pieces. Traders that were already in the world get them too.
 */
@EventBusSubscriber(modid = "toolleveling")
public class TraderGear {

    /** Everything a trader can sell: the diamond version of each tool, weapon and armor piece, and the gear that has no tiers. */
    private static List<Item> pool() {
        List<List<Item>> kinds = new ArrayList<>(List.of(
                ToolProgression.PICKAXE_TIERS, ToolProgression.AXE_TIERS, ToolProgression.SHOVEL_TIERS, ToolProgression.HOE_TIERS,
                ToolProgression.SWORD_TIERS, ToolProgression.SPEAR_TIERS));
        for (ArmorPiece piece : ArmorPiece.all()) kinds.add(piece.tiers());

        List<Item> pool = new ArrayList<>();
        for (List<Item> tiers : kinds) pool.add(tiers.get(ToolProgression.DIAMOND_TIER));
        // No diamond version. Remove a line's item here if traders shouldn't sell it.
        pool.addAll(List.of(Items.BOW, Items.CROSSBOW, Items.SHIELD, Items.FISHING_ROD, Items.SHEARS, Items.BRUSH, Items.TRIDENT));
        return pool;
    }

    @SubscribeEvent
    public static void onTalkToTrader(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide() || !(event.getTarget() instanceof WanderingTrader trader)) return;
        // Not while someone is trading: their window counts on the order of the offers.
        if (!trader.isAlive() || trader.isTrading()) return;
        if (ToolConfig.TRADER_GEAR_OFFERS.get() <= 0 || trader.getData(ModAttachments.TRADER_GEAR_ADDED)) return;

        trader.setData(ModAttachments.TRADER_GEAR_ADDED, true);
        addGear(trader);
    }

    private static void addGear(WanderingTrader trader) {
        MerchantOffers offers = trader.getOffers(); // creates the normal trades if the trader has none yet
        List<Item> pool = pool();
        for (int i = 0; i < ToolConfig.TRADER_GEAR_OFFERS.get() && !pool.isEmpty(); i++) {
            // Taken out of the pool, so the pieces are always different.
            ItemStack gear = new ItemStack(pool.remove(trader.getRandom().nextInt(pool.size())));
            ToolProgression.setLevel(gear, ToolConfig.TRADER_GEAR_LEVEL.get()); // level, perks and extra durability
            // At the top of the list, so you see the gear without scrolling. The last two numbers: villager XP
            // (wandering traders don't use it) and how much the price moves (0 = never).
            offers.add(i, new MerchantOffer(new ItemCost(Items.EMERALD, ToolConfig.TRADER_GEAR_PRICE.get()), gear,
                    ToolConfig.TRADER_GEAR_STOCK.get(), 1, 0.0f));
        }
    }
}
