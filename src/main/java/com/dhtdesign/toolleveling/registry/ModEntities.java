package com.dhtdesign.toolleveling.registry;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings.MobType;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The mod's entities. Register it in the main class constructor:
 *   ModEntities.ENTITIES.register(modEventBus);
 *
 * The Training Dummy has one entity type for each mob type. The tags in data/minecraft/tags/entity_type make them undead, arthropod
 * and aquatic for Smite, Bane of Arthropods and Impaling. Their drawing is in client/trainingdummy/TrainingDummyRenderer.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class ModEntities {

    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(ToolLeveling.MODID);

    private static final Map<MobType, DeferredHolder<EntityType<?>, EntityType<TrainingDummy>>> TRAINING_DUMMIES = new EnumMap<>(MobType.class);

    static {
        dummy("training_dummy", MobType.NORMAL);
        dummy("training_dummy_undead", MobType.UNDEAD);
        dummy("training_dummy_arthropod", MobType.ARTHROPOD);
        dummy("training_dummy_aquatic", MobType.AQUATIC);
    }

    /** MISC: it never spawns by itself, and doesn't count as a monster for the mob cap. */
    private static void dummy(String name, MobType mobType) {
        TRAINING_DUMMIES.put(mobType, ENTITIES.registerEntityType(name, TrainingDummy::new, MobCategory.MISC,
                builder -> builder.sized(0.75F, 2.0F).eyeHeight(1.75F).clientTrackingRange(8).noLootTable()));
    }

    public static EntityType<TrainingDummy> trainingDummy(MobType mobType) {
        return TRAINING_DUMMIES.get(mobType).get();
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        for (MobType mobType : MobType.values()) event.put(trainingDummy(mobType), TrainingDummy.attributes());
    }
}
