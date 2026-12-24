package com.dhtdesign.toolleveling.tools.brush;

import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Artifact Hunter: makes the chance of rare artifacts in suspicious blocks bigger by a share of itself (0.40: 10% becomes 14%).
 * What counts as rare is the item tag toolleveling:rare_artifacts. Blocks whose loot table has nothing rare stay the same.
 * It works for every loot table of the type "archaeology", so also for those of other mods and data packs.
 *
 * Minecraft picks a block's item at the first stroke, so that is when this perk works.
 * How: if that item isn't rare, the table is rolled SAMPLES times to see how likely rare things are. With a rare chance p, the item is
 * then replaced with a rare one with a chance of bonus x p / (1 - p). An item isn't rare in (1 - p) of the blocks, so in total that
 * gives (1 - p) x bonus x p / (1 - p) = bonus x p extra rare artifacts: exactly the bonus.
 */
@EventBusSubscriber(modid = "toolleveling")
public class ArtifactHunterLoot extends LootModifier {

    public static final MapCodec<ArtifactHunterLoot> CODEC =
            RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, ArtifactHunterLoot::new));

    private static final TagKey<Item> RARE_ARTIFACTS =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("toolleveling", "rare_artifacts"));

    /** Only once per suspicious block, at the first stroke, so this many is no problem for the server. */
    private static final int SAMPLES = 200;

    /** True while we roll the table again, so that those rolls don't start this perk again. (Loot is only made on the server thread.) */
    private static boolean rolling = false;

    public ArtifactHunterLoot(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    /** Registers the type name used in the json file: toolleveling:artifact_hunter. */
    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                Identifier.fromNamespaceAndPath("toolleveling", "artifact_hunter"), () -> CODEC);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        // This runs for all loot in the game, so the quick checks come first.
        if (rolling || !(context.getOptional(LootContextParams.TOOL) instanceof ItemStack brush) || !ToolProgression.isBrush(brush)
                || !(context.getOptional(LootContextParams.THIS_ENTITY) instanceof LivingEntity user)) return loot;
        double bonus = BrushPerk.ARTIFACT_HUNTER.valueFor(brush);
        Identifier id = context.getQueriedLootTableId();
        if (bonus <= 0 || id == null || id.equals(BrushEvents.ANCIENT_DISCOVERY_LOOT.identifier()) || hasRare(loot)) return loot;
        LootTable table = context.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
        if (table.getParamSet() != LootContextParamSets.ARCHAEOLOGY) return loot;

        Vec3 origin = context.getOptional(LootContextParams.ORIGIN);
        LootParams again = BrushEvents.lootParams(context.getLevel(), origin == null ? user.position() : origin, user, brush, context.getLuck());
        rolling = true;
        try {
            List<ObjectArrayList<ItemStack>> rare = new ArrayList<>();
            for (int i = 0; i < SAMPLES; i++) {
                ObjectArrayList<ItemStack> next = table.getRandomItems(again);
                if (hasRare(next)) rare.add(next);
            }
            if (rare.isEmpty() || rare.size() == SAMPLES) return loot;
            double chance = bonus * rare.size() / (SAMPLES - rare.size());
            return context.getRandom().nextDouble() < chance ? rare.get(context.getRandom().nextInt(rare.size())) : loot;
        } finally {
            rolling = false;
        }
    }

    private static boolean hasRare(List<ItemStack> loot) {
        return loot.stream().anyMatch(item -> item.is(RARE_ARTIFACTS));
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
