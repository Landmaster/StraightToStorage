package com.landmaster.straight_to_storage.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Locale;

public record StraightToStorageEffect(int interdimensionalLevelThreshold) {
    public static final Codec<StraightToStorageEffect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("interdimensionalLevelThreshold", Integer.MAX_VALUE).forGetter(StraightToStorageEffect::interdimensionalLevelThreshold)
    ).apply(instance, StraightToStorageEffect::new));

    public enum Magnitude {
        NONE, LOCAL, INTERDIMENSIONAL;

        @Override
        public String toString() {
            return name().toLowerCase(Locale.US);
        }
    }
}
