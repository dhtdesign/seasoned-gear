package com.dhtdesign.toolleveling.loot;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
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
 * Gear found in chests or caught while fishing already has a random level (5 to 20, stone and leather 0 to 3), with the perks and
 * durability of that level.
 * The numbers are in config/ToolConfig (section leveledLoot). Enchantments and everything else on the item stay as they are.
 *
 * Gear in chests can also have an upgrade card on it, see LootCards.
 *
 * Mob drops and piglin trades are left out on purpose: farms would give endless leveled gear.
 * Used by data/toolleveling/loot_modifiers/leveled_loot.json. Its low priority makes it run last, so gear that other
 * loot modifiers add to a chest gets a level too.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class LeveledLoot extends LootModifier {

    public static final MapCodec<LeveledLoot> CODEC =
            RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, LeveledLoot::new));

    public LeveledLoot(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    /** Registers the type name used in the json file: toolleveling:leveled_loot. */
    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                ToolLeveling.id("leveled_loot"), () -> CODEC);
    }

    /**
     * Fishing, and the chests, barrels and trial vaults of structures. Other mods are recognized by the name of their loot table:
     * nearly all of them put chest loot in a "chests" folder, like Minecraft does.
     */
    private static boolean givesLevels(Identifier lootTable) {
        String path = lootTable.getPath();
        return lootTable.equals(BuiltInLootTables.FISHING.identifier())
                || path.startsWith("chests/") || path.contains("/chests/") || path.startsWith("barrels/");
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        Identifier lootTable = context.getQueriedLootTableId();
        if (!givesLevels(lootTable)) return loot;
        for (ItemStack stack : loot) {
            if (!lootTable.equals(BuiltInLootTables.FISHING.identifier())) LootCards.maybeInstall(stack, lootTable, context.getRandom());
            if (!ToolConfig.LEVELED_LOOT_ENABLED.get()) continue;
            // Gear that already has a level or XP keeps it, for example when another mod or data pack set it.
            if (!ToolProgression.isLevelingTool(stack) || ToolProgression.hasProgress(stack)) continue;
            int level = randomLevel(stack.getItem(), context.getRandom());
            if (level > 0) {
                ToolProgression.setLevel(stack, level);
                stack.set(com.dhtdesign.toolleveling.registry.ModComponents.LEVELED_LOOT.get(), true);
            }
        }
        return loot;
    }

    /**
     * Every level between the lowest and highest has the same chance. The range stops at the item's own top level before rolling,
     * so copper gets 5 to 10 instead of being level 10 most of the time. Stone and leather only go up to level 5, so they start at 0.
     */
    private static int randomLevel(Item item, RandomSource random) {
        boolean stoneOrLeather = ToolProgression.tierIndex(item) == 0 && ToolProgression.nextTier(item) != null; // a shield is also tier 0, but has no next one
        int most = stoneOrLeather ? ToolConfig.LEVELED_LOOT_STONE_MAX_LEVEL.get() : ToolConfig.LEVELED_LOOT_MAX_LEVEL.get();
        int highest = Math.min(most, ToolProgression.tierMaxLevel(item));
        int lowest = stoneOrLeather ? 0 : Math.min(ToolConfig.LEVELED_LOOT_MIN_LEVEL.get(), highest);
        return lowest + random.nextInt(highest - lowest + 1);
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
