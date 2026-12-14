package com.justorm.witherstorm;

import com.justorm.witherstorm.entity.ModEntities;
import com.justorm.witherstorm.entity.WitherStormEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WitherStormMod implements ModInitializer {
    public static final String MOD_ID = "justorm_witherstorm";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModSounds.STORM_AMBIENCE.toString();
        ModEntities.register();
        FabricDefaultAttributeRegistry.register(
                ModEntities.WITHER_STORM,
                WitherStormEntity.createAttributes()
        );
        LOGGER.info("JUSTORM Wither Storm Fabric inicializado.");
    }
}
