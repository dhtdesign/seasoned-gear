package com.dhtdesign.toolleveling.upgrade.soulbound;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Puts the Soulbound card in chests: soulboundChestChance (config) per chest.
 * Which chests is set in data/toolleveling/loot_modifiers/soulbound_card.json (Ancient City only).
 * It adds to the chest's normal loot, so it also works when other mods or data packs change that loot.
 */
@EventBusSubscriber(modid = "toolleveling")
public class SoulboundLoot extends LootModifier {

    public static final MapCodec<SoulboundLoot> CODEC =
            RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, SoulboundLoot::new));

    public SoulboundLoot(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    /** Registers the type name used in the json file: toolleveling:soulbound_card. */
    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                Identifier.fromNamespaceAndPath("toolleveling", "soulbound_card"), () -> CODEC);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (context.getRandom().nextDouble() < ToolConfig.SOULBOUND_CHEST_CHANCE.get()) {
            loot.add(new ItemStack(ModItems.SOULBOUND_CARD.get()));
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
