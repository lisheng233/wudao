import json
from pathlib import Path

base = Path('src/main/resources/data/wudao/wudao/gongfa')


def write(name, data):
    (base / (name + '.json')).write_text(
        json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


write('xueqi_jue', {
    'type': 'internal', 'grade': 'unranked',
    'name_key': 'gongfa.wudao.xueqi_jue', 'description_key': 'gongfa.wudao.xueqi_jue.desc',
    'requirements': {'realm': 1, 'comprehension': 1.0}, 'exp_rate': 1.05,
    'bonuses': [
        {'max_health': 2, 'neili_max': 10},
        {'max_health': 5, 'neili_max': 30, 'attack_damage': 0.5},
        {'max_health': 10, 'neili_max': 60, 'attack_damage': 1.0},
        {'max_health': 18, 'neili_max': 100, 'attack_damage': 1.5, 'neili_regen': 0.1}
    ]
})
write('hunyuan_zhuang', {
    'type': 'internal', 'grade': 'third',
    'name_key': 'gongfa.wudao.hunyuan_zhuang', 'description_key': 'gongfa.wudao.hunyuan_zhuang.desc',
    'requirements': {'realm': 6, 'comprehension': 1.05}, 'exp_rate': 1.1,
    'prerequisite': 'wudao:xueqi_jue',
    'bonuses': [
        {'max_health': 4, 'armor': 1},
        {'max_health': 8, 'armor': 2, 'neili_max': 30},
        {'max_health': 14, 'armor': 3, 'neili_max': 60, 'knockback_resistance': 0.08},
        {'max_health': 22, 'armor': 5, 'neili_max': 100, 'knockback_resistance': 0.15}
    ]
})
write('guiyuan_yangqi', {
    'type': 'internal', 'grade': 'second',
    'name_key': 'gongfa.wudao.guiyuan_yangqi', 'description_key': 'gongfa.wudao.guiyuan_yangqi.desc',
    'requirements': {'realm': 11, 'comprehension': 1.15}, 'exp_rate': 1.2,
    'prerequisite': 'wudao:hunyuan_zhuang',
    'bonuses': [
        {'max_health': 8, 'neili_max': 50, 'neili_regen': 0.2},
        {'max_health': 16, 'neili_max': 100, 'neili_regen': 0.4, 'armor': 2},
        {'max_health': 28, 'neili_max': 180, 'neili_regen': 0.7, 'armor': 3},
        {'max_health': 45, 'neili_max': 300, 'neili_regen': 1.1, 'armor': 5}
    ]
})
write('longxiang_zhenyu', {
    'type': 'internal', 'grade': 'top',
    'name_key': 'gongfa.wudao.longxiang_zhenyu', 'description_key': 'gongfa.wudao.longxiang_zhenyu.desc',
    'requirements': {'realm': 31, 'comprehension': 1.45}, 'exp_rate': 1.0,
    'prerequisite': 'wudao:jingang_busui',
    'bonuses': [
        {'max_health': 20, 'armor': 3, 'attack_damage': 1, 'neili_max': 100},
        {'max_health': 40, 'armor': 6, 'attack_damage': 2, 'neili_max': 200},
        {'max_health': 70, 'armor': 10, 'attack_damage': 3, 'neili_max': 350, 'knockback_resistance': 0.1},
        {'max_health': 110, 'armor': 16, 'attack_damage': 5, 'neili_max': 600,
         'knockback_resistance': 0.2, 'attack_speed': 0.05}
    ]
})
write('tiegu_jing', {
    'type': 'external', 'grade': 'third',
    'name_key': 'gongfa.wudao.tiegu_jing', 'description_key': 'gongfa.wudao.tiegu_jing.desc',
    'requirements': {'realm': 6, 'comprehension': 1.05}, 'exp_rate': 1.0,
    'prerequisite': 'wudao:duanti_jue',
    'bonuses': [
        {'max_health': 6, 'armor': 1, 'knockback_resistance': 0.03},
        {'max_health': 12, 'armor': 2, 'knockback_resistance': 0.06},
        {'max_health': 20, 'armor': 4, 'knockback_resistance': 0.1},
        {'max_health': 32, 'armor': 6, 'knockback_resistance': 0.15}
    ]
})
write('tongpi_tiegu', {
    'type': 'external', 'grade': 'second',
    'name_key': 'gongfa.wudao.tongpi_tiegu', 'description_key': 'gongfa.wudao.tongpi_tiegu.desc',
    'requirements': {'realm': 11, 'comprehension': 1.15}, 'exp_rate': 0.9,
    'prerequisite': 'wudao:tiegu_jing',
    'bonuses': [
        {'max_health': 10, 'armor': 2, 'armor_toughness': 1, 'knockback_resistance': 0.05},
        {'max_health': 20, 'armor': 4, 'armor_toughness': 2, 'knockback_resistance': 0.1},
        {'max_health': 32, 'armor': 6, 'armor_toughness': 4, 'knockback_resistance': 0.15},
        {'max_health': 48, 'armor': 9, 'armor_toughness': 6, 'knockback_resistance': 0.2}
    ]
})
write('luohan_fumo', {
    'type': 'external', 'grade': 'first',
    'name_key': 'gongfa.wudao.luohan_fumo', 'description_key': 'gongfa.wudao.luohan_fumo.desc',
    'requirements': {'realm': 21, 'comprehension': 1.3}, 'exp_rate': 1.0,
    'prerequisite': 'wudao:jingang_busui',
    'bonuses': [
        {'max_health': 15, 'armor': 3, 'armor_toughness': 1, 'attack_damage': 1},
        {'max_health': 30, 'armor': 6, 'armor_toughness': 3, 'attack_damage': 2,
         'knockback_resistance': 0.08},
        {'max_health': 50, 'armor': 9, 'armor_toughness': 5, 'attack_damage': 3,
         'knockback_resistance': 0.15},
        {'max_health': 75, 'armor': 14, 'armor_toughness': 8, 'attack_damage': 5,
         'knockback_resistance': 0.2}
    ]
})
write('bawang_duanti', {
    'type': 'external', 'grade': 'top',
    'name_key': 'gongfa.wudao.bawang_duanti', 'description_key': 'gongfa.wudao.bawang_duanti.desc',
    'requirements': {'realm': 31, 'comprehension': 1.45}, 'exp_rate': 0.7,
    'prerequisite': 'wudao:xisui_jing',
    'bonuses': [
        {'max_health': 25, 'armor': 4, 'armor_toughness': 2, 'attack_damage': 1},
        {'max_health': 50, 'armor': 8, 'armor_toughness': 5, 'attack_damage': 3,
         'attack_speed': 0.02},
        {'max_health': 85, 'armor': 14, 'armor_toughness': 9, 'attack_damage': 5,
         'attack_speed': 0.05, 'knockback_resistance': 0.15},
        {'max_health': 130, 'armor': 22, 'armor_toughness': 14, 'attack_damage': 8,
         'attack_speed': 0.12, 'knockback_resistance': 0.25}
    ]
})
write('tieshan_kao', {
    'type': 'martial', 'grade': 'unranked',
    'name_key': 'gongfa.wudao.tieshan_kao', 'description_key': 'gongfa.wudao.tieshan_kao.desc',
    'requirements': {'realm': 1, 'comprehension': 1.0}, 'exp_rate': 1.0,
    'weapon': 'unarmed', 'effect': 'strike', 'power': 1.6, 'qi_cost': 12,
    'cooldown': 45, 'range': 2.5, 'knockback': 0.7, 'proficiency_power': 0.15,
    'hit_exp': 6, 'miss_exp': 2
})
write('fuhu_quan', {
    'type': 'martial', 'grade': 'third',
    'name_key': 'gongfa.wudao.fuhu_quan', 'description_key': 'gongfa.wudao.fuhu_quan.desc',
    'requirements': {'realm': 6, 'comprehension': 1.0}, 'exp_rate': 1.0,
    'weapon': 'unarmed', 'effect': 'sweep', 'power': 1.35, 'qi_cost': 22,
    'cooldown': 80, 'range': 3.2, 'knockback': 0.45, 'proficiency_power': 0.15,
    'hit_exp': 6, 'miss_exp': 2
})
write('suigu_tui', {
    'type': 'martial', 'grade': 'third',
    'name_key': 'gongfa.wudao.suigu_tui', 'description_key': 'gongfa.wudao.suigu_tui.desc',
    'requirements': {'realm': 6, 'comprehension': 1.05}, 'exp_rate': 1.0,
    'weapon': 'unarmed', 'effect': 'strike', 'power': 1.8, 'qi_cost': 18,
    'cooldown': 60, 'range': 2.5, 'knockback': 0.4, 'proficiency_power': 0.18,
    'hit_exp': 6, 'miss_exp': 2
})
write('jingang_zhang', {
    'type': 'martial', 'grade': 'second',
    'name_key': 'gongfa.wudao.jingang_zhang', 'description_key': 'gongfa.wudao.jingang_zhang.desc',
    'requirements': {'realm': 11, 'comprehension': 1.1}, 'exp_rate': 1.0,
    'weapon': 'unarmed', 'effect': 'strike', 'power': 2.0, 'qi_cost': 28,
    'cooldown': 100, 'range': 3.0, 'knockback': 0.55, 'proficiency_power': 0.16,
    'hit_exp': 7, 'miss_exp': 2
})
write('zhenyue_zhang', {
    'type': 'martial', 'grade': 'first',
    'name_key': 'gongfa.wudao.zhenyue_zhang', 'description_key': 'gongfa.wudao.zhenyue_zhang.desc',
    'requirements': {'realm': 16, 'comprehension': 1.2}, 'exp_rate': 1.0,
    'weapon': 'unarmed', 'effect': 'smash', 'power': 1.9, 'qi_cost': 35,
    'cooldown': 120, 'range': 3.8, 'knockback': 0.8, 'proficiency_power': 0.18,
    'hit_exp': 8, 'miss_exp': 3
})
print('created', len(list(base.glob('*.json'))), 'gongfa files')