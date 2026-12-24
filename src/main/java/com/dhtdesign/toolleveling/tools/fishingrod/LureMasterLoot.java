package com.dhtdesign.toolleveling.tools.fishingrod;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Lure Master: makes the treasure chance of fishing bigger by a share of itself (0.30: 20% becomes 26%).
 * It works after luck, and the extra chance is taken from fish and junk alike. It only looks at what the fishing loot table
 * really gives, so it also fits other mods and data packs that change the table, and treasure still needs open water.
 *
 * How: when the catch isn't treasure, the table is rolled again until it gives something that isn't treasure. If treasure has
 * chance p, that finds p / (1 - p) treasures on average. The catch is replaced with a chance of `bonus` per treasure found, so in
 * total (1 - p) x bonus x p / (1 - p) = bonus x p extra treasure: exactly the bonus.
 * Used for the table in data/toolleveling/loot_modifiers/lure_master.json.
 */
@EventBusSubscriber(modid = "toolleveling")
public class LureMasterLoot extends LootModifier {

    public static final MapCodec<LureMasterLoot> CODEC =
            RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, LureMasterLoot::new));

    /** Stops the rolling when a data pack makes everything treasure. */
    private static final int MAX_TREASURES = 20;

    /** True while we roll the table again, so that those rolls don't start this perk again. (Loot is only made on the server thread.) */
    private static boolean rolling = false;

    public LureMasterLoot(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    /** Registers the type name used in the json file: toolleveling:lure_master. */
    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                Identifier.fromNamespaceAndPath("toolleveling", "lure_master"), () -> CODEC);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (rolling || !(context.getOptional(LootContextParams.THIS_ENTITY) instanceof FishingHook hook)
                || !(context.getOptional(LootContextParams.TOOL) instanceof ItemStack rod)) return loot;
        double bonus = FishingPerk.LURE_MASTER.valueFor(rod);
        if (bonus <= 0 || hasTreasure(loot)) return loot;

        LootParams.Builder params = new LootParams.Builder(context.getLevel())
                .withParameter(LootContextParams.ORIGIN, hook.position())
                .withParameter(LootContextParams.TOOL, rod)
                .withParameter(LootContextParams.THIS_ENTITY, hook)
                .withLuck(context.getLuck());
        Entity angler = context.getOptional(LootContextParams.ATTACKING_ENTITY);
        if (angler != null) params.withParameter(LootContextParams.ATTACKING_ENTITY, angler);
        LootParams again = params.create(LootContextParamSets.FISHING);
        LootTable table = context.getLevel().getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING);

        rolling = true;
        try {
            ObjectArrayList<ItemStack> treasure = null;
            int found = 0;
            while (found < MAX_TREASURES) {
                ObjectArrayList<ItemStack> next = table.getRandomItems(again);
                if (!hasTreasure(next)) break;
                treasure = next;
                found++;
            }
            return treasure != null && context.getRandom().nextDouble() < bonus * found ? treasure : loot;
        } finally {
            rolling = false;
        }
    }

    private static boolean hasTreasure(List<ItemStack> loot) {
        return loot.stream().anyMatch(FishingEvents::isTreasure);
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
