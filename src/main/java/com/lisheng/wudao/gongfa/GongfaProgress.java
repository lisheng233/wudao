package com.lisheng.wudao.gongfa;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record GongfaProgress(int proficiency, double exp) {
    public static final Codec<GongfaProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("proficiency", 0).forGetter(GongfaProgress::proficiency),
            Codec.DOUBLE.optionalFieldOf("exp", 0.0D).forGetter(GongfaProgress::exp)
    ).apply(instance, GongfaProgress::new));

    public GongfaProgress {
        proficiency = Math.max(0, Math.min(GongfaProficiency.MAX_INDEX, proficiency));
        exp = Math.max(0.0D, exp);
    }
}