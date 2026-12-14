package com.justorm.witherstorm;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Registry;

public final class ModSounds {
    private static final Identifier STORM_AMBIENCE_ID =
            Identifier.fromNamespaceAndPath(WitherStormMod.MOD_ID, "storm_ambience");

    public static final ResourceKey<SoundEvent> STORM_AMBIENCE_KEY =
            ResourceKey.create(Registries.SOUND_EVENT, STORM_AMBIENCE_ID);

    public static final SoundEvent STORM_AMBIENCE = Registry.register(
            BuiltInRegistries.SOUND_EVENT,
            STORM_AMBIENCE_KEY,
            SoundEvent.createVariableRangeEvent(STORM_AMBIENCE_ID)
    );

    private ModSounds() {}
}
