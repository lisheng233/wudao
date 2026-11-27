package com.lisheng.wudao.martial;

public record MartialData(MartialWeaponType weapon, double power, double qiCost, int cooldown,
                          double range, MartialEffect effect, double knockback,
                          double proficiencyPower, double hitExp, double missExp) {
}