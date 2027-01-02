package com.dhtdesign.toolleveling.trading;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.registry.ModItems;
import java.util.Optional;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Every wandering trader sells one Mastery Tome for 5 bottles o' enchanting and 1 echo shard, on top of its normal trades.
 * The numbers are in config/ToolConfig (section wanderingTrader).
 *
 * The trade is added just before a player opens the trades for the first time, and the game saves it with the trader.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class TraderTome {

    @SubscribeEvent
    public static void onTalkToTrader(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide() || !(event.getTarget() instanceof WanderingTrader trader)) return;
        // Not while someone is trading: their window counts on the order of the offers.
        if (!trader.isAlive() || trader.isTrading()) return;
        addTome(trader);
    }

    /** Adds the tome, unless this trader already got it. */
    static void addTome(WanderingTrader trader) {
        if (ToolConfig.TRADER_TOME_STOCK.get() <= 0 || !ToolConfig.MASTERY_TOME_ENABLED.get()) return;
        if (trader.getData(ModAttachments.TRADER_OFFERS_ADDED)) return;
        trader.setData(ModAttachments.TRADER_OFFERS_ADDED, true);

        ItemCost bottles = new ItemCost(Items.EXPERIENCE_BOTTLE, ToolConfig.TRADER_TOME_BOTTLES.get());
        int shards = ToolConfig.TRADER_TOME_ECHO_SHARDS.get();
        Optional<ItemCost> echoShards = shards > 0 ? Optional.of(new ItemCost(Items.ECHO_SHARD, shards)) : Optional.empty();
        // At the top of the list, so you see it without scrolling. The last two numbers: villager XP
        // (wandering traders don't use it) and how much the price moves (0 = never).
        trader.getOffers().add(0, new MerchantOffer(bottles, echoShards, new ItemStack(ModItems.MASTERY_TOME.get()),
                ToolConfig.TRADER_TOME_STOCK.get(), 1, 0.0F));
    }
}
