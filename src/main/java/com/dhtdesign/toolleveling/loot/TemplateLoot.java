package com.dhtdesign.toolleveling.loot;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Puts the first Upgrade Smithing Template in the chests of village blacksmiths: always in the weaponsmith's, sometimes in the
 * toolsmith's and armorer's (config section upgradeTemplate). After that, players copy it in a crafting table.
 * Which chests is set in data/toolleveling/loot_modifiers/upgrade_template.json.
 * It adds to the chest's normal loot, so it also works when other mods or data packs change that loot.
 */
@EventBusSubscriber(modid = "toolleveling")
public class TemplateLoot extends LootModifier {

    public static final MapCodec<TemplateLoot> CODEC =
            RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, TemplateLoot::new));

    public TemplateLoot(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    /** Registers the type name used in the json file: toolleveling:upgrade_template. */
    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                Identifier.fromNamespaceAndPath("toolleveling", "upgrade_template"), () -> CODEC);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        boolean weaponsmith = context.getQueriedLootTableId().equals(BuiltInLootTables.VILLAGE_WEAPONSMITH.identifier());
        double chance = weaponsmith ? ToolConfig.TEMPLATE_WEAPONSMITH_CHANCE.get() : ToolConfig.TEMPLATE_OTHER_SMITH_CHANCE.get();
        if (context.getRandom().nextDouble() < chance) loot.add(new ItemStack(ModItems.UPGRADE_TEMPLATE.get()));
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
