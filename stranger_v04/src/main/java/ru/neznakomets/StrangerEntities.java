package ru.neznakomets;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.core.Registry;

public final class StrangerEntities {
    public static final ResourceKey<EntityType<?>> STRANGER_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE, StrangerMod.id("stranger")
    );

    public static final EntityType<StrangerEntity> STRANGER = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            STRANGER_KEY,
            EntityType.Builder.of(StrangerEntity::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.8f)
                    .clientTrackingRange(10)
                    .build(STRANGER_KEY)
    );

    private StrangerEntities() {}

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(STRANGER, StrangerEntity.createAttributes());
    }
}
