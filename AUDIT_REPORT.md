# 武道模组代码与内容审查报告

- 审查日期：2026-11-28
- 审查对象：`D:\programs\coding\java\wudao`
- 技术基线：Minecraft 1.21.1 / NeoForge 21.1.249 / Java 21
- 规模：141 个 Java 文件、约 16,677 行 Java；453 个资源文件；36 阶境界、52 部功法/武技
- 审查方式：静态代码审查、配置/数据表计算、现有运行验证结果复核
- 说明：本报告只做审查，未修改任何源文件；性能结论为静态代码分析，未运行 Spark/JFR 级别的线上 profiler。

> 2026-11-28 修复状态：本报告中的 P-01、P-02、P-03、P-05、P-06、P-07、P-08、S-01、S-02、S-03、S-04、S-05 与 B-09 已在后续 M8.23 中处理。原始审查证据保留，修复验证见 `PLAN.md` 的 M8.23 条目。

## 0. 结论摘要

整体工程质量处于“可运行、可扩展、以服务端为准”的状态。核心玩法（学习、突破、劲气、训练、教习、炼丹、Boss）的关键状态都由服务端重新计算，没有发现可直接远程利用的 RCE、任意文件访问或明显物品复制链。

当前最值得优先处理的不是“严重漏洞”，而是以下几类问题：

1. **每 tick 的劲气配置对象和属性 modifier 重建**，在多人服务器上会产生不必要的 GC 和属性同步开销。
2. **玩家附件每 10 tick 全量同步一次**，会把完整的已学功法、丹药历史等数据反复发送给客户端。
3. **客户端可主动触发的服务端重计算包缺少速率限制**，尤其是功法装备/切换会触发 modifier 全量重建。
4. **后期战斗数值过于偏斜**：满配玩家的神圣武技可以对 35 阶 Boss 形成 1~2 次攻击斩杀；劲气平方成长和格挡也在后期偏强。
5. **内容广度足够、深度偏薄**：目前只有 1 个 Boss、1 个 Boss 结构、5 种武技效果，内功/外功主要是属性包，NPC AI 形态较单一。

建议优先级：`P0` 无；`P1` 处理性能热点、包速率限制和 Boss/劲气平衡；`P2` 处理命令信息暴露、配置校验和内容深度。

## 1. 严重度说明

| 级别 | 含义 |
| --- | --- |
| 严重 | 可远程执行代码、稳定复制物品、稳定崩服或大范围数据破坏 |
| 高 | 明显影响服务器稳定性/公平性，或可被普通玩家稳定利用 |
| 中 | 多人环境下可感知的性能、安全或平衡问题，应在一个迭代内处理 |
| 低 | 加固、可维护性、边界场景或体验问题 |
| 信息 | 设计观察，不一定是缺陷 |

---

## 2. 性能审查

### P-01 每 tick 重建劲气配置对象与属性 modifier（中高）

证据：

- `src/main/java/com/lisheng/wudao/event/WudaoEvents.java:64-68`：每个 `ServerPlayer` 每 tick 调用 `WudaoPlayerService.tick`。
- `src/main/java/com/lisheng/wudao/player/WudaoPlayerService.java:250`：每 tick 调用 `JinQiAbilityService.tick`。
- `src/main/java/com/lisheng/wudao/jinqi/JinQiAbilityService.java:114-139`：`tick` 每 tick 无条件调用 `updateShieldModifiers`、`tickInnate`、`tickSustenance`，再根据附着状态调用 `updateInfusionModifiers`。
- `src/main/java/com/lisheng/wudao/jinqi/JinQiAbilityTable.java:58-108`：`settings()` 每次调用都会 `new Settings(...)`，并创建 `Shield`、`Infusion`、`Sustenance`、`Flight`、`Breath`、`Innate` 六个 record，同时读取约 30 个配置项。
- `src/main/java/com/lisheng/wudao/jinqi/JinQiAbilityService.java:368-379`、`438-456`：护体和附着 modifier 每 tick 重算。
- `src/main/java/com/lisheng/wudao/jinqi/JinQiAbilityService.java:459-470`：`setModifier` 在数值非零时每 tick 都新建 `AttributeModifier` 并调用 `addOrUpdateTransientModifier`，即使数值没有变化。

影响：

- 即使护体/附着都关闭，每 tick 仍会构造多次 `Settings` 对象，并执行多次 `removeModifier`。
- 开启附着时，每个玩家每 tick 会创建约 5 个 `AttributeModifier` 对象；20 TPS 下约 100 个对象/秒/玩家，100 名玩家时约 1 万个对象/秒。
- `setModifier` 可能在每次调用时触发属性实例的 modifier 更新，增加属性同步和客户端侧处理成本。
- `tickInnatePre` 还每 tick 读取一次完整 `Settings`，见 `JinQiAbilityService.java:142-151`。

建议：

1. 在配置重载时缓存不可变 `Settings` 快照，`/wudao reload` 或 datapack reload 后替换引用，而不是每 tick 构造 record。
2. 记录每个玩家上次应用过的 `shieldActive`、`infusionActive`、`stage`、`power`、`jump`、`reach` 等值；只有变化时才更新 modifier。
3. 把 `settings()` 调用移动到阶段/间隔判断之后：例如 `tickInnatePre` 先判断 stage，再读取配置；`tickSustenance` 先判断 `tickCount % interval`，再读取 `Settings`。
4. 把 `tickInnatePre` 与 `tickInnate` 中重复的 `setIsInPowderSnow(false)` / `setTicksFrozen(0)` 合并为一个 tick 钩子。
5. 可以保留每 10~20 tick 的“心跳校验”，但不要每 tick 重建所有属性对象。

### P-02 玩家附件每 10 tick 全量同步（中）

证据：

- `src/main/java/com/lisheng/wudao/player/WudaoPlayerService.java:289-291`：每 10 tick 无条件 `sync(player)`。
- `src/main/java/com/lisheng/wudao/player/WudaoPlayerService.java:472-474`：`sync` 通过 `player.syncData(ModAttachments.PLAYER_DATA)` 同步整个附件。
- `src/main/java/com/lisheng/wudao/player/PlayerWudaoData.java:129-169`：编码内容包括全部 `learned`、装备槽、冷却、丹药历史 `pillHistory`、训练计数 `trainingCounts`。
- `src/main/java/com/lisheng/wudao/player/PlayerWudaoData.java:70-71`：使用完整 `PlayerWudaoData` 的 `StreamCodec`。

影响：

- 正常在线时每名玩家每秒约 2 次全量同步；如果玩家学了十几门功法并积累丹药历史，单次 payload 会持续变大。
- 大多数 10 tick 周期内修为/劲气/冷却变化只影响 HUD，不需要同步整个已学功法表。
- 多人服务器上会放大带宽、序列化和客户端附件替换成本。

建议：

- 增加 dirty 标记：只有境界、功法、装备、冷却、丹药历史、训练计数等变化时才同步；HUD 需要的高频字段（修为、劲气、冷却）可以拆成轻量同步包，或按 1 秒节流。
- 未变化时不要每 10 tick 强制同步；客户端可以继续使用本地缓存。
- 如果保留定期同步，至少把 `learned` 和 `pillHistory` 从高频同步中分离。

### P-03 多个每 tick 玩家监听器与重复工作（中低）

证据：

- `src/main/java/com/lisheng/wudao/event/WudaoEvents.java:57-69`：`PlayerTickEvent.Pre` 和 `Post` 分别调用劲气/玩家服务。
- `src/main/java/com/lisheng/wudao/auxiliary/AuxiliaryEquipmentService.java:24-49`：每个 `ServerPlayer` 每 tick 读取装备槽和配置值，检查负重衣/绑腿 modifier。
- `src/main/java/com/lisheng/wudao/jinqi/JinQiAbilityService.java:142-151` 和 `162-167`：粉雪/霜冻状态在 Pre 与 Post 两处重复设置。

影响：

- 单玩家开销不大，但多个系统叠加后会让每个玩家的固定 tick 成本变高。
- 负重装备每 tick 查询 `getItemBySlot` 和配置，虽然只有穿戴变化时才需要更新 modifier。

建议：

- 用一个 `PlayerTickEvent.Post` 聚合玩家 tick 逻辑，按 1 tick / 5 tick / 20 tick 分层。
- 负重装备改为监听装备变化事件，或在 tick 中以 10 tick 间隔检查；只有装备/配置变化时才更新 modifier。
- Pre/Post 只保留真正需要“伤害前/后”处理的部分。

### P-04 练功框架每次方块放置扫描 5×5×5（低）

证据：

- `src/main/java/com/lisheng/wudao/event/TrainingStructureEvents.java:15-23`：每次方块放置都提交 `TrainingStructure.trySpawn`。
- `src/main/java/com/lisheng/wudao/auxiliary/TrainingStructure.java:97-108`：遍历 `changedPos` 周围 `[-2,2]` 的 125 个位置。
- 每个候选中心还会执行 `isComplete` 的 7 次方块查询，见 `TrainingStructure.java:83-95`。

影响：

- 普通建房频率下成本很低；但快速批量放置（建筑机、命令、连续搭框架）会产生较多方块查询。
- 目前先对 `variant.matches(changedPos)` 做了判断，已经减少了一部分调用，但仍会重复扫描所有中心和变体。

建议：

- 只检查“本次放置方块可能作为框架中心”的少量候选位置，或者让框架方块记录中心候选。
- 可以在方块放置事件里仅检查 `changedPos` 周围 2 格内、与本次方块相同的中心，并缓存最近检查结果。

### P-05 炼丹炉空闲时每 tick 重新匹配配方（低中）

证据：

- `src/main/java/com/lisheng/wudao/medicine/MedicineCauldronBlockEntity.java:51-60`：服务端每 tick 调用 `tickIdle` 或 `tickCrafting`。
- `MedicineCauldronBlockEntity.java:62-108`：`tickIdle` 每 tick 取丹方、取药材、调用 `match`、检查燃料。
- `MedicineCauldronBlockEntity.java:181-185`：每 tick 新建 `ItemStack[]`。
- `src/main/java/com/lisheng/wudao/medicine/MedicineRecipeTable.java:49-77`：匹配会遍历配方并做材料分配，`Match` 还会 clone 槽位数组。

影响：

- 单个炼丹炉的开销很小；但大量炼丹炉（自动化厨房、多人基地）会持续做无意义的重复匹配。
- 输出槽有物品、缺燃料、缺丹方等状态下仍每 tick 重新判断。

建议：

- 在库存、丹方、燃料变化时重新计算“当前可炼配方”，缓存到 BlockEntity；tick 只推进进度。
- 输出满、缺燃料、缺丹方等状态可以直接短路，不再每 tick 构造 `ItemStack[]` 和 `Match`。

### P-06 客户端 HUD/角色面板的每帧分配（低）

证据：

- `src/main/java/com/lisheng/wudao/client/WudaoHudLayer.java:48-143`：每帧取配置、构造 `Component.translatable(...).getString()`、格式化数值。
- `src/main/java/com/lisheng/wudao/client/WudaoCharacterScreen.java:227-260`：打开角色面板时每帧 `collectEntries`，见 `487-500` 的 list 创建和排序。

影响：

- 客户端 HUD 每帧做字符串翻译/格式化会造成浮动 GC；角色面板每帧排序已学功法数量不大，但完全可以缓存。
- 现有实现不会造成明显卡顿，属于优化项。

建议：

- HUD 文本按 5~10 tick 缓存，或监听数据包/附件变化时失效。
- 角色面板只在打开、滚动、鼠标移动需要 tooltip 时重建列表；滚动时也可以复用已排序列表。

### P-07 培训木桩的玩家记录没有清理（低）

证据：

- `src/main/java/com/lisheng/wudao/auxiliary/TrainingDummyEntity.java:42`：`Map<UUID, Integer> lastHits`。
- `TrainingDummyEntity.java:190-195`：每次命中写入玩家 UUID。
- 没有看到玩家退出、木桩重建或长时间未命中时的清理逻辑。

影响：

- 单个木桩的 map 可能随着大量不同玩家访问而增长；木桩生命周期有限，通常不是大问题。
- 长期运行的公共服务器上属于可避免的小内存累积。

建议：在玩家退出时清理，或按分钟周期清理超过一定时间未命中的 UUID。

### P-08 Boss 技能目标判断重复（低）

证据：

- `src/main/java/com/lisheng/wudao/npc/BossSkillGoal.java:17-35`：`canUse`、`canContinueToUse`、`tick` 都会触发 `BossEntity.canCastSkill`/`tryCastSkill`。
- `src/main/java/com/lisheng/wudao/npc/BossEntity.java:111-132`：每次判断会遍历技能、检查距离和视线。

影响：单个 Boss 的开销可接受；如果后续增加多个 Boss/召唤物，会有重复计算。

建议：把最近一次目标、距离、视线结果缓存到 Boss 的短生命周期字段，或在 `canUse` 通过后复用结果。

---

## 3. 安全审查

### S-01 客户端可无速率限制触发服务端重计算（中）

证据：

- `src/main/java/com/lisheng/wudao/network/GongfaEquipPayload.java:25-28`：客户端包直接调用 `GongfaService.toggleEquip`。
- `src/main/java/com/lisheng/wudao/gongfa/GongfaService.java:122-157`：每次切换会 `reapplyModifiers`。
- `GongfaService.java:320-358`：`reapplyModifiers` 会清理被动/流派 modifier、遍历所有已学功法、重新应用属性，并可能同步。
- 其他服务端包（`ToggleJinQiAbilityPayload`、`PlayerBlockPayload`、`BreakthroughPayload` 等）也没有显式的每玩家包频率限制。

影响：

- 恶意客户端可以高频发送 `gongfa_equip`，反复触发 modifier 全量重建和附件同步，放大 CPU/网络开销。
- 普通玩家误触或宏也可能产生不必要的重复请求。

建议：

- 对服务端包增加每玩家短冷却/令牌桶，至少对 `gongfa_equip`、`toggle_*`、`player_block` 做 100~250ms 去抖。
- `reapplyModifiers` 增加“状态未变化则直接返回”的短路；例如同一功法再次选择、装备槽未变时不要重建。
- 记录非法包来源/IP（仅在服务端日志）便于定位滥用。

### S-02 命令信息暴露（低）

证据：

- `src/main/java/com/lisheng/wudao/command/WudaoCommand.java:69-86`：`realm get <target>` 没有权限要求。
- `WudaoCommand.java:82-98`、`100-117`：`neili get <target>`、`cultivation get <target>` 没有权限要求。
- `WudaoCommand.java:119-123`：`gongfa list <target>` 没有权限要求。

影响：任何玩家都能查询其他玩家的境界、劲气、修为和已学功法；在 PvP/竞技服属于信息泄露。

建议：这些 target 查询至少要求 `hasPermission(2)`，或限制为“只能查自己”，除非明确需要社交展示。

### S-03 教习包只校验距离，不校验视线/存活（低）

证据：

- `src/main/java/com/lisheng/wudao/network/TrainerLearnPayload.java:28-37`：只检查实体类型和 `distanceToSqr <= 64`。
- `src/main/java/com/lisheng/wudao/network/TrainerConsultPayload.java:28-37`：同样只检查距离。
- `src/main/java/com/lisheng/wudao/npc/TrainerEntity.java` 的 `teach`/`consult` 没有再次检查训练师是否存活或被移除。

影响：玩家可以隔着墙在 8 格内打开/完成教习交易；属于低危交互完整性问题，不是经济复制。

建议：增加 `trainer.isAlive()`、`player.hasLineOfSight(trainer)` 或复用服务端 `mobInteract` 打开的会话标记。

### S-04 服务端字符串包解码缺少界限和容错（低）

证据：

- `src/main/java/com/lisheng/wudao/network/TrainerLearnPayload.java:21`：`ResourceLocation.parse(buf.readUtf())`。
- `TrainerConsultPayload.java:21` 同样。
- `src/main/java/com/lisheng/wudao/network/GongfaEquipPayload.java:18`：同样。
- 这些 `readUtf()` 使用默认长度上限，`ResourceLocation.parse` 遇到非法字符串会抛异常。

影响：恶意客户端可以发送大字符串/非法 ID，造成每包临时分配或解析异常；通常只会导致该玩家断线，属于低危 DoS/健壮性问题。

建议：使用 `buf.readUtf(128)` 等明确上限，改用 `ResourceLocation.tryParse`，非法值直接拒绝并记录限频日志。

### S-05 配置/数据表数值缺少有限性校验（低）

证据：

- `src/main/java/com/lisheng/wudao/npc/BossConfig.java:75-83`：多项 `Math.max` 直接处理 JSON double。
- `src/main/java/com/lisheng/wudao/realm/RealmAttributeTable.java:166-168`：属性增量只做 `Math.max(0, value)`。
- `src/main/java/com/lisheng/wudao/gongfa/GongfaTable.java:270-290`：武技 power/range 等只做下限钳制。

影响：

- Java 的 `Math.max(0, NaN)` 仍然是 `NaN`；如果配置文件或数据包写入 `NaN`/超大值，可能污染属性、伤害、AI 距离等。
- 这些文件通常由管理员维护，不是远程输入，所以定为低危；但配置错误会导致难排查的战斗异常。

建议：统一使用 `Double.isFinite` 校验，非法值回退默认并写入 issues；对 attack、health、range、multiplier、qi 等关键字段设置合理上限。

### S-06 受击外功经验的结算时点（中，完整性/平衡）

证据：

- `src/main/java/com/lisheng/wudao/gongfa/GongfaEvents.java:29-35`：在 `LivingIncomingDamageEvent` 中以 `event.getAmount()` 增加外功经验。
- `src/main/java/com/lisheng/wudao/event/PlayerBlockEvents.java:15-18`：格挡在后续 `LivingDamageEvent.Pre` 中才扣减伤害。
- 护甲、劲气护体也在后续事件中处理。

影响：

- 玩家按住格挡、穿高护甲或被劲气护体吸收伤害时，外功经验仍按原始攻击量结算。
- 可以站在原地承受高频弱攻击，在不掉血或几乎不掉血的情况下快速训练外功；这是可被稳定利用的进度完整性漏洞。

建议：改用伤害实际发生后的事件（`LivingDamageEvent.Post` 或类似），并按最终损失生命/实际承伤结算；至少排除格挡成功、完全吸收和取消的伤害。

### S-07 客户端状态包的设计边界（信息）

`PlayerBlockPayload` 允许客户端决定是否进入格挡状态，服务端只在伤害结算时验证饥饿和方向。这不是远程代码执行问题，但如果未来把格挡扩展为“免伤/反弹”，必须继续把最终判定留在服务端，不能信任客户端布尔值。

---

## 4. 内容丰富度

### 4.1 现有内容盘点

| 系统 | 当前数量/形态 | 评价 |
| --- | --- | --- |
| 境界 | 36 阶，凡体 + 6 大境 × 5 + 见神 5 | 完整，数据驱动 |
| 功法 | 52 部：内功 12、外功 14、武技 26 | 广度足够，武技形态重复度较高 |
| 武技效果 | 5 种：STRIKE / SWEEP / PROJECTILE / PIERCE / SMASH | 缺少位移、控制、治疗、增益、召唤等主动玩法 |
| 功法流派 | 5 个：体/气/剑/箭/拳 | 以属性二/三件套为主 |
| 丹药 | 8 种丹药 + 8 张丹方 | 效果覆盖治疗、回气、修为、突破、抗性、清负面 |
| 药材 | 8 种，按年份分 5 档 | 分布和炼丹循环完整 |
| 兵器 | 4 档 × 斧/剑/弓 = 12 件 | 没有自制弩、长兵、软兵等类别 |
| 护甲 | 4 档 × 4 部位 + 精钢练功套 + 负重套 | 逐部位数值化，但属性是线性叠加 |
| NPC | 散修、教习、山匪、Boss | 教习有社交/经济，其他 NPC 主要是近战 AI |
| Boss | 1 个：玄冥老祖 | 有血条、技能池、剧情和掉落，但只有一场 |
| 结构 | 5 个 NBT：武馆/大武馆、山寨/大山寨、玄冥古殿 | 玄冥古殿是唯一 Boss 结构 |
| 进度/成就 | 12 个 advancement | 集中在境界、物品、Boss |

### 4.2 内容优点

- 36 阶 + 五流派 + 三类功法形成了一个完整的“境界—功法—熟练度—突破”闭环。
- 药材、丹方、炼丹炉、药浴、练功设施、教习、山匪、玄冥古殿已经构成从采集到战斗的完整链条。
- 大量数值放在 JSON/TOML 中，新增功法、丹方、Boss、流派不需要改 Java，扩展性良好。
- 游戏内 11 页路引和中英文翻译覆盖了主要系统。

### 4.3 内容丰富度缺口

1. **Boss 与终局内容过少**：只有玄冥老祖一个 Boss、一个 Boss 结构。满级后没有重复挑战、阶段 Boss、世界事件或高难副本。
2. **武技动作深度不足**：26 个武技分摊到 5 种 effect，很多差异只体现在 power/range/qi/cooldown 数值上；缺少位移、击倒、封穴、吸血、护盾、召唤、持续伤害等机制。
3. **内功/外功只是属性包**：目前主要提供属性与运功/药浴熟练度，没有主动内功技能、经脉、心法切换代价或走火入魔等系统。
4. **NPC 行为单一**：散修、山匪、教习都以近战为主；没有弓手、队长、巡逻队、阵营冲突、任务或据点防守 AI。
5. **装备深度有限**：护甲是线性护甲/韧性/击退抗性；兵器只有斧/剑/弓，且没有套装效果、词条、强化/附魔路径。
6. **药材/丹药深度有限**：8 种药材主要按年份和配方组合区分，没有炮制、药性冲突、丹毒累积导致的额外策略。
7. **世界生成仍偏代码判断**：药材群系池按 biome 字符串匹配，新增群系/模组群系不会自动获得合适药材；矿石/结构分布也没有数据驱动的统一表。
8. **缺少可重复的社交/经济循环**：教习之外没有交易市场、门派任务、声望、护送、悬赏等长期目标；绿宝石和战利品容易堆积。

建议按“深度优先”扩展，而不是只增加功法数量：

- 先增加 3~5 个武技 effect（位移、控制、持续伤害、护盾/吸血、召唤），复用现有 `MartialSkillService`。
- 增加 2~3 个 Boss（不同阶段/机制）和 2~3 个古殿变体，加入阶段转换、破盾或环境机制。
- 给内功/外功增加 1 个主动技能或“运功姿态”，让“主修”不只是熟练度倍率。
- 教习之外增加门派/悬赏循环，给绿宝石、药材、秘籍一个长期消耗口。
- 把药材群系、矿石、结构分布逐步迁移到数据表，减少新增群系时的硬编码。

---

## 5. 平衡性审查

以下数值来自默认配置和 `realm_attributes.json`、`gongfa/*.json`、`bosses.json`，未计入药水、队友、临时增益和附魔。

### B-01 满配玩家对 35 阶 Boss 的爆发过高（高）

证据：

- `src/main/java/com/lisheng/wudao/martial/MartialSkillService.java:115-121`：武技伤害为 `攻击力 × 武技 power × 熟练倍率`。
- `src/main/resources/wudao_defaults/realm_attributes.json`：35 阶累计攻击力 213.5、生命 390、护甲 52.6。
- 功法满熟练度时，武技状态倍率可以为 `power × (1 + 3 × proficiency_power)`；例如 3.2 power、0.15 proficiency_power 时为 4.64 倍。
- `src/main/resources/data/wudao/wudao/gongfa/hundun_yijian.json`、`jintian_sheri.json`：神圣武技 power 3.0/3.2。
- `src/main/resources/wudao_defaults/bosses.json`：玄冥老祖 35 阶，生命/护甲/韧性/攻击各 2.0 倍；实测生命 780、护甲 30、韧性 20、攻击 440。

按满内功/外功、陨铁武器和正确流派估算，玩家攻击力约为 270~280；神圣武技满熟练度原始伤害约 1.2k，经过 Boss 30 护甲/20 韧性后仍约 900~980。Boss 生命 780，因此 **2 次甚至 1 次技能即可击杀**；而 Boss 的崩拳/震岳掌原始伤害约 422/669，战斗会变成“谁先命中”的爆发对拼。

建议：

- 为 Boss 增加单次最大承伤比例、阶段减伤或护盾机制，避免被单次高倍率武技直接秒杀。
- 把 Boss 生命从固定 2 倍改成“按玩家境界/参战人数缩放”，或提高到能承受 3~5 次满熟练神圣武技。
- 给神圣武技增加更长的前置/蓄力/命中条件，而不是只靠冷却。

### B-02 劲气平方成长在后期偏强（中高）

证据：

- `src/main/java/com/lisheng/wudao/config/WudaoConfig.java:390-392`：`powerExponent` 默认 2.0。
- `src/main/java/com/lisheng/wudao/jinqi/JinQiAbilityService.java:236-239`：护体吸收 = 基础 10 + `(power-1)^2 × 30`。
- `JinQiAbilityService.java:278-280`：附着附伤 = 基础 3 + `(power-1)^2 × 20`。
- 35 阶 `neili_power` 为 4.38，`neili_max` 为 48,875。

按默认值：

- 护体单次吸收约 `10 + 3.38² × 30 ≈ 353` 点，耗气约 403；48,875 气池可以连续承受大量攻击。
- 附着每次额外伤害约 `3 + 3.38² × 20 ≈ 231.5`，对 780 生命的 Boss 相当于每次普攻额外打掉 30% 生命。
- 这与 B-01 的武技爆发叠加后，满级战斗容错过高；Boss 技能 422~669 的伤害又可能被护体吸收掉很大一部分。

建议：

- 增加护体单次吸收上限（例如不超过最大生命的 20%~25%），或让吸收量随境界改为次线性。
- 给附着附伤加“每次攻击最多触发一次/每 N tick 一次”的限制，避免高频攻击无限叠加。
- 把劲气消耗与吸收/附伤同步提高，或让 Boss 对护体有专门的破盾机制。

### B-03 兵器档位对最终伤害的贡献过低（中）

证据：

- `src/main/java/com/lisheng/wudao/weapon/WeaponTier.java:12-16`：四档攻击力加成为 4/6/8/10（JSON 中为 4/5/6/7）。
- `realm_attributes.json`：35 阶累计攻击力 213.5。
- `MartialSkillService.java:118-121`：武技伤害直接乘总攻击力。

影响：

- 精钢到陨铁的武器攻击加成只有 3~6 点，相对于后期 200+ 的攻击力不到 3%；高 tier 主要只提供耐久和挖掘速度。
- 玩家升级到陨铁后，近战伤害提升远小于境界/功法提升，装备追求感较弱。

建议：

- 把武器 tier 改为乘法或“武技倍率”加成，例如 `weaponTierMultiplier`，而不是只加固定攻击力。
- 或者降低境界表对攻击力的直接贡献，把一部分成长转移到兵器/功法上。
- 对弓 tier 的射速/弹道收益已经比较明显，近战 tier 需要单独补偿。

### B-04 外功训练结算在减伤前（中，已列 S-06）

格挡、护甲、劲气护体都能减少伤害，但 `GongfaEvents.onIncomingDamage` 仍按原始 `event.getAmount()` 给外功经验。结果是“越能抗，越能刷外功”，而且可以用格挡/护体实现几乎无伤训练。建议改为实际承伤后结算，并排除完全抵消/取消的伤害。

### B-05 后期突破 RNG 与时间成本偏高（中）

证据：

- `realm_attributes.json` 的总突破修为约为 3,675,080。
- 34 阶突破基础概率 0.43，失败损失 30% 当前修为并进入 1200 tick 冷却（`WudaoConfig.java:185-190`）。
- 运功单次最长 300 秒，结束后沉淀 24,000 tick（20 分钟），见 `WudaoConfig.java:164-168`。
- 最高阶默认内功 + 满熟练度下，理论持续运功速率约 70~75 修为/秒；即使不考虑沉淀与失败，单角色从零到 34 阶也需要约 14~15 小时纯运功，考虑沉淀、采集和失败后实际会高得多。

这可能是“硬核修仙”的刻意设计，但从可玩性看，后期 RNG 失败会让数小时进度一次性损失很大，且缺少保底/可视化补偿。

建议：

- 为连续失败增加保底、失败累积成功率，或降低高阶段失败损失。
- 在突破面板清楚显示失败损失、成功率和保底进度。
- 重新评估沉淀 20 分钟与单次运功 5 分钟的比例，避免玩家只能挂机等待。

### B-06 格挡是“按攻击力免伤”（中低）

证据：

- `src/main/java/com/lisheng/wudao/combat/PlayerBlockService.java:73-83`：减伤量 = 玩家攻击力 × `damageMultiplier`，默认为 1.0。
- 35 阶玩家攻击力 213.5，单次格挡可以抵消最高 213 点伤害，只消耗 1 点饥饿。

影响：对普通怪物几乎完全免伤，对 Boss 也有很强的削峰能力；格挡强度随攻击力成长，但饥饿成本固定，后期性价比过高。

建议：把格挡减伤改为“最大生命/固定百分比 + 攻击力系数”的组合，或对单次格挡设置上限/冷却，并让高伤攻击消耗更多饥饿。

### B-07 NPC 固定倍率与玩家功法堆叠不匹配（中低）

证据：

- `wudao-common.toml` 默认 NPC 四维倍率 1.5；Boss 为 2.0。
- 玩家可以学习最多约 18 门内外功，所有被动叠加；`GongfaService.applyPassiveBonuses` 会把所有已学功法的属性相加。
- 玩家还可以获得流派二/三件套。

影响：同阶 NPC 只有境界表 ×1.5，而玩家境界表 + 多门功法 + 装备 + 流派，后期玩家会明显压制普通 NPC；Boss 只有 2 倍，容易形成 B-01 的爆发问题。

建议：让精英 NPC/山匪头目按“已学功法/装备”获得额外倍率，或按玩家境界动态调整 NPC 倍率；Boss 使用独立的阶段化倍率而不是简单 2.0。

### B-08 药材/丹药经济的两端体验（低中）

证据：

- `HerbSpecies.java`：雪莲/血参最高年份 1500/2000，洗髓丹需要 1000 年灵芝、雪莲、血参、何首乌各一。
- `HerbPatchFeature.java:15-34`：不同群系有不同药材池；年龄分布约 40%/30%/18%/9%/3%。
- `MedicineRecipeTable`：丹方失败率 10%~35%，高年份药材失败后仍消耗。

影响：终局丹药需要大量高年份药材，采集和失败成本很高；而低阶丹药又比较容易量产。两端体验差距大，可能造成前期资源过剩、后期重复采集。

建议：增加药材加工/保底/药渣回收，或让高年份药材有稳定的定向获取途径；给高难度丹方提供失败保护。

### B-09 种植会丢失药材年份（低中，体验/平衡）

证据：

- `src/main/java/com/lisheng/wudao/herb/HerbItem.java:35-49`：右键种植时使用 `state(0)`，不会继承当前 `HerbStacks.years`。

影响：

- 玩家把 1000 年药材种下后会变成 0 年龄的新植株，原年份价值消失；如果玩家误操作，损失很大。
- 如果这是刻意设计（“种植重置年份”），需要在 tooltip/路引中明确提示；如果不是，应保存年份或返还部分价值。

建议：种植前在 tooltip 显示“将重置为幼株”，或保留年份/按比例降级，避免误操作损失。

---

## 6. 建议优先级

### P1（建议下一迭代）

1. 缓存 `JinQiAbilityTable.Settings`，只在配置 reload 时重建；劲气 modifier 改为变化时更新。
2. 玩家附件改为 dirty 同步，拆出 HUD 轻量字段。
3. 给 `gongfa_equip` 等客户端包增加每玩家冷却/去抖，并让 `reapplyModifiers` 在状态未变化时短路。
4. 外功经验改为实际承伤结算，排除格挡/护体完全吸收。
5. 调整 Boss 承伤上限/阶段机制与劲气护体上限，先用实际战斗回放验证。

### P2（后续迭代）

1. 把命令 target 查询加权限或限制为本人。
2. 教习包增加视线/存活检查，字符串包加长度上限。
3. 配置/数据表统一 `isFinite` 校验和上限。
4. 优化炼丹炉空闲匹配、练功框架扫描、木桩 UUID 清理。
5. 增加 GameTest/JUnit：突破概率、学习上限、丹方匹配、payload 边界、劲气/武技伤害公式。

### P3（内容扩展）

1. 先补武技 effect 类型和 2~3 个新 Boss，再扩功法数量。
2. 增加门派/悬赏/交易循环，给资源提供长期消耗。
3. 把药材群系、矿石、结构分布数据化。
4. 增加内功/外功主动技能或运功姿态，提升“主修”决策深度。

---

## 7. 结论

- **安全性**：未发现可直接远程利用的严重漏洞；核心玩法以服务端状态为准，命令和 Boss/炼丹/训练等关键路径有边界检查。需要加固的是客户端包限频、命令 target 权限、教习视线/存活检查和配置有限性。
- **性能**：没有发现单点崩服级热点；最明显的可优化项是每 tick 劲气配置/属性重建、10 tick 全量附件同步和客户端包触发的 modifier 重算。
- **内容丰富度**：系统骨架完整、数据驱动程度高，但终局内容和武技/内功/ NPC 的机制深度不足；当前更像“完整的系统原型”，还不是长期可重复游玩的终局循环。
- **平衡性**：最大风险集中在后期爆发（Boss 可被满配神圣武技秒杀）、劲气平方成长、武器档位收益过低和外功减伤前结算；这些比新增内容更影响实际体验，建议先处理。

> 本报告未修改源代码。若需要，我可以按 P1 顺序直接实施缓存、限频、外功结算修正和 Boss 承伤/劲气上限调整，并为每一项补充可重复的运行时验证。
