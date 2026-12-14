package com.justorm.witherstorm.entity;

import com.justorm.witherstorm.WitherStormMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.core.Registry;

public final class ModEntities {
    public static final ResourceKey<EntityType<?>> WITHER_STORM_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE,
                    Identifier.fromNamespaceAndPath(WitherStormMod.MOD_ID, "wither_storm"));

    public static final EntityType<WitherStormEntity> WITHER_STORM =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    WITHER_STORM_KEY,
                    EntityType.Builder.<WitherStormEntity>of(WitherStormEntity::new, MobCategory.MONSTER)
                            .sized(4.0F, 8.0F)
                            .clientTrackingRange(16)
                            .updateInterval(2)
                            .build(WITHER_STORM_KEY)
            );

    public static void register() {
        // Referencing this class triggers the static registry entry.
    }

    private ModEntities() {}
}
