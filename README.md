# 武道（Wudao）

> 万载寒狱，一炷残香。

一个面向 Minecraft **1.21.1 / NeoForge** 的中国古武修行模组：从凡体起，历明劲、暗劲、化劲、抱丹、内罡、外罡，直至见神，共 **36 阶境界**。

修为不靠挂机：打坐要乘船静修并受沉淀期约束，突破要看劲气充盈、身体康健与内功火候，功法武技有学习上限与悟性门槛。

## 环境

| 组件 | 版本 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.249 及以上 |
| Java | 21 |

## 安装

1. 安装 Minecraft 1.21.1 与对应 NeoForge；
2. 把构建产物 `build/libs/wudao-1.21.1-0.2.0fix.jar` 放入 `mods/`；
3. 首次进入世界会获得《武道路引》，右键打开游戏内指引。

## 主要内容

- **境界与属性**：36 阶境界驱动生命、攻击、护甲、移速、跳跃、劲气等属性，按阶累加；
- **劲气体系**：劲气护体、劲气附着、辟谷、见神飞行，全部可在配置中调整；
- **功法武技**：52 部内功/外功/武技，四档熟练度、悟性门槛、流派协同与教习请教；
- **丹药与药材**：8 种药材按年份定品阶，炼丹炉 + 丹方炼制 8 种丹药，药浴桶逐株投药；
- **武者 NPC**：散修、武馆教习、山匪三种身份，教习授课与请教受好感度约束；达到劲气护体境界的 NPC/Boss 会自动以劲气抵挡伤害；
- **结构与 Boss**：武馆、山寨、玄冥古殿，以及数据驱动、带劲气护体的玄冥老祖；玄冥棺为可召唤 Boss 的 2 格长棺体。
- **练功设施**：木人桩、沙袋、高级练功桩，支持 X/Z 双平面框架、每日限额、耐久与修复。

## 常用命令

```text
/wudao info            查看自身境界、劲气、修为与冷却
/wudao validate        校验境界表、功法、流派、Boss 与教习配置
/wudao reload          重载配置并刷新在线玩家
/wudao realm get|set <阶> [玩家]
/wudao cultivation get|add|set
/wudao gongfa list|learn|forget|equip|exp|manual
/wudao boss spawn [id]
/wudao npc spawn <wanderer|trainer|bandit|boss> [境界]
```

## 配置

大部分数值走数据包与配置文件：

| 路径 | 内容 |
| --- | --- |
| `config/wudao-common.toml` | 修炼、突破、劲气、格挡、境界被动、HUD、NPC、丹药 |
| `config/wudao/realm_attributes.json` | 36 阶身份、突破条件与属性增量 |
| `config/wudao/gongfa_proficiency.json` | 熟练度阈值、学习上限、熟练悟性门槛 |
| `config/wudao/schools.json` | 流派协同加成 |
| `config/wudao/trainer.json` | 教习好感、价格与配额 |
| `config/wudao/bosses.json` | Boss 境界、倍率、武技与掉落 |
| `data/wudao/wudao/gongfa/*.json` | 功法与武技定义（数据包，可用 `"override": true` 覆盖） |

配置文件首次启动自动生成，之后不会被模组覆盖，升级后如需新默认值请手动核对。

## 构建

```bash
./gradlew build
```

产物位于 `build/libs/`。

## 文档

- [游戏内指南](guide.md)：按键、境界、劲气、格挡、丹药、教习与命令的完整说明
- [更新日志](CHANGELOG.md)：0.2.0fix-1.21.1 / 0.2.0 / 0.1.0 的变更

## 作者

- lisheng233
- DeepSeek

## 许可

[GNU General Public License v3.0](LICENSE)（GPL-3.0-only）。
