package com.lisheng.wudao.gongfa;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record GongfaProgress(int proficiency, double exp, int warnedLevel) {
    public static final Codec<GongfaProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("proficiency", 0).forGetter(GongfaProgress::proficiency),
            Codec.DOUBLE.optionalFieldOf("exp", 0.0D).forGetter(GongfaProgress::exp),
            Codec.INT.optionalFieldOf("warned_level", 0).forGetter(GongfaProgress::warnedLevel)
    ).apply(instance, GongfaProgress::new));

    public GongfaProgress(int proficiency, double exp) {
        this(proficiency, exp, 0);
    }

    public GongfaProgress {
        proficiency = Math.max(0, Math.min(GongfaProficiency.MAX_INDEX, proficiency));
        exp = Math.max(0.0D, exp);
        warnedLevel = Math.max(0, warnedLevel);
    }
}
