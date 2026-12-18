# 法术演示实测清单 · 2026-12-17

> [常速实机对照、修正结果与生命周期实测](VISUAL_LIFECYCLE_ZH.md) · [按法术筛选](VISUAL_SAMPLES_ZH.csv)。此前批次的结果保留作历史基线。

先看「默认模拟」找有证据的法术；想知道为什么需要特判，请看「专门适配」。「默认失败」说的是关闭处理时这次施法没完成，不等于开适配也失败。下表各专题允许重叠，汇总按版本与 ID 去重。带 * 的名称为参考译名，筛选表保留了客户端原名。未注册的规则不计入已装数量。

### 怎么判断

- 使用 Iron’s 3.16.4、Ponder 1.0.92 和各版锁定的附属，在独立静音隐藏客户端、全新平坦世界与集成服中测试最高配置等级。注册表以各组合并集为准。关闭实验性适配，并在开发测试进程移除内置施法适配，只保留三项世界安全限制。逐例从服务端会话检查实际 adapter 身份，只有 `DEFAULT` 且已完成、观察到靶怪实扣生命或明确对应的召唤物，才计入实测原生。仅完成、无崩溃、只有辅助实体或无法判断来源的结果不计入。
- 通用投影及视觉消息转发仍在运行；涉及独立视觉处理的法术另列。个别复施法术在默认路径能打出第一段，不能据此证明完整机制，故也不计原生。对照中出现的实体为采样记录，可能含延迟生成的上一场残留，不按实体数判定命中。掉血是服务端逐次同步间的生命下降量，不等于面板理论伤害。
- 为遍历注册表，批次用临时测试时钟将集成服目标间隔设为 4 毫秒，保留游戏 tick 顺序，客户端正常采样。时钟不进项目和发行包。启用规则的加速回归有 16 次未完成，改回正常时钟全部完成。以常速复测优先；筛选表保留加速失败和复测结果。`RENDERED_COMPLETE` 仅为施法流程完成；`CAST_FAILED` 为本次校验或施法失败，未断言原因。未逐帧核验所有视觉效果，未测多人、专服与全部等级。
- 来源以 `normal`、`slowExtra` 开头的是常速实机，`audit`、`compare` 是加速批测。默认对照仍失败的条目中，Forge 灾变法术书 5 条只有加速结果，NeoForge 的 Chunker 在施法时崩溃；其余 27 条常速仍未完成。表中「开启适配实测」为开启时的批测原始结果，复测与截图场景另列于「常速回归」。

### 变化与已知限制

- 本轮新增「连锁闪电」两只副靶；普通预览只有一个主靶。献祭沿用原专用召唤僵尸，在施法前绑定主人；羊、魔宠、观测者和法术自带召唤物仍按各自条件准备。T.O 的残月裂隙和腐朽降临两条武器适配来自前轮。附属适配默认关闭，需同时开启总开关与分项，且版本、路径和实现类均匹配。
- Forge 灾变法术书 1.2.9 搭配灾变 3.31，关闭启动兼容时在公共初始化缺 `Ancient_Remnant_Rework_Renderer`。独立测试仅保留启动期兼容，进世界后关闭附属开关再跑，全部不计纯原生。启动修补涵盖幽灵远古遗魂渲染、弹丸/粒子、激光伤害、药效、飞行护甲、引力牵引、托特之庇护、空袭；并非对每个法术单独改写。BielGG 组合此前因上游提前读配置无法启动；未列为已装注册表。T.O 7.2.0 独立搭配 Spell Lib 3.2.0；Forge 地术使用 3.0.0。
- NeoForge 地术 1.1.0 的 Chunker 在 `ChunkerSpell.onCast:84` 访问旧包 `com.gametechbc.spelllib.entity.GSLScreenShakeEntity`，Spell Lib 3.2.0 已将其移至 `entity.misc`。本次集成服崩溃，拆组续测；其余六个可能走旧实现的地术单列未测。NeoForge 的 T.O 已弃用，代码中保留但无适用版本。
- Forge 当前粒子桥仍有旧序号：大治疗出现视觉包 22 回放异常、吸血射线发包 23 与专用解码的 22 不同；传送、火墙和噬焰术的粒子亦须复核。此处只记录风险。通用缺渲染器过滤（如铁斩的 dash_stop）、投影迭代快照、通用粒子位置及事件转发不是按法术启用的适配器。

[按法术筛选的 CSV 表](PREVIEW_AUDIT_ZH.csv)

## 1.21.1 NeoForge

290 个注册 ID，107 个有明确默认效果；另列 28 条未注册的代码规则。

| 模组 | 注册 ID | 默认效果实测 | 默认失败 | 未测 | 待核 / 依赖专门处理 |
| --- | ---: | ---: | ---: | ---: | ---: |
| Ace 法术工具 | 2 | 0 | 0 | 2 | 0 |
| Alex 洞穴法术书 | 3 | 2 | 0 | 0 | 1 |
| Alshanex 魔宠 | 7 | 3 | 1 | 0 | 3 |
| GTBC 法术书 | 17 | 3 | 1 | 0 | 13 |
| Hazen | 38 | 20 | 0 | 0 | 18 |
| 传说法术书 | 30 | 12 | 2 | 0 | 16 |
| 地术扩展 | 12 | 1 | 1 | 6 | 4 |
| 幽暗魔法 | 4 | 4 | 0 | 0 | 0 |
| 灾变法术书 | 59 | 17 | 0 | 0 | 42 |
| 铁魔法 | 111 | 42 | 4 | 4 | 61 |
| 风之法术书 | 7 | 3 | 0 | 0 | 4 |

### 专门适配、投影与保护规则

| 模组 | 法术名 | 完整 ID | 规则类型 | 变更时间 | 原因与处理 | 限定条件 | 默认路径结论 | 开启适配实测 | 常速回归 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Alex 洞穴法术书 | 震地暴龙之相* | `alexs_caves_spellbooks:aspect_of_tremorsaurus` | 附属适配 | 已有 | 让目标启用 AI，等待 45 tick 展示恐惧逃跑 | 总开关＋分项；限定 1.2.1；核对实现类 | 有专门处理，不计原生 | 附属：CAST_FAILED | normal21 常速开启：RENDERED_COMPLETE |
| Alshanex 魔宠 | 颤栗音符 | `alshanex_familiars:default_note` | 未匹配规则 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次，末段为黑音符 | 总开关＋分项；限定 1.21.1_v5.0,1.21.1_v5.1；核对实现类 | 未测：未注册 | 未测 | — |
| Alshanex 魔宠 | 移形换位* | `alshanex_familiars:switcheroo` | 附属适配 | 已有 | 必须是施法者自己的魔宠，换法师宠物并校验主人 | 总开关＋分项；限定 1.21.1_v5.0,1.21.1_v5.1；核对实现类 | 失败：施法未完成 | 附属：CAST_FAILED | normal21 常速开启：RENDERED_COMPLETE |
| 灾变法术书 | 绽裂辉光* | `cataclysm_spellbooks:abyss_fireball` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.14-1.21,1.1.15-1.21；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| 灾变法术书 | 紫晶穿刺* | `cataclysm_spellbooks:amethyst_puncture` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.14-1.21,1.1.15-1.21；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| 灾变法术书 | 寒冰贯穿者 | `cataclysm_spellbooks:cryopiercer` | 未匹配规则 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.14-1.21,1.1.15-1.21；核对实现类 | 未测：未注册 | 未测 | — |
| 灾变法术书 | 瘫痪猛击* | `cataclysm_spellbooks:disabling_swipe` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.14-1.21,1.1.15-1.21；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| 灾变法术书 | 终焉裁决 | `cataclysm_spellbooks:final_rend` | 未匹配规则 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.14-1.21,1.1.15-1.21；核对实现类 | 未测：未注册 | 未测 | — |
| 灾变法术书 | 激光矢* | `cataclysm_spellbooks:laserbolt` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.14-1.21,1.1.15-1.21；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| 灾变法术书 | 流星喷涌* | `cataclysm_spellbooks:meteor_spew` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.14-1.21,1.1.15-1.21；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| 灾变法术书 | 导弹齐射* | `cataclysm_spellbooks:missile_launch` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.14-1.21,1.1.15-1.21；核对实现类 | 有专门处理，不计原生 | 附属：CAST_FAILED | normal21 常速开启：RENDERED_COMPLETE |
| 灾变法术书 | 幻影之刃* | `cataclysm_spellbooks:phantasmal_blade` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.14-1.21,1.1.15-1.21；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| 灾变法术书 | 穿刺骨矛* | `cataclysm_spellbooks:piercing_bone` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.14-1.21,1.1.15-1.21；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| 灾变法术书 | 强袭 | `cataclysm_spellbooks:quick_strike` | 未匹配规则 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.14-1.21,1.1.15-1.21；核对实现类 | 未测：未注册 | 未测 | — |
| 灾变法术书 | 机能重构* | `cataclysm_spellbooks:rewire` | 附属适配 | 已有 | 要求己方召唤物，换为观测者并绑定主人 | 总开关＋分项；限定 1.1.14-1.21,1.1.15-1.21；核对实现类 | 有专门处理，不计原生 | 附属：CAST_FAILED | normal21 常速开启：RENDERED_COMPLETE |
| GTBC 法术书 | 虚无耀斑* | `gametechbcs_spellbooks:nullflare` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 3.0.0-1.21.1；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| GTBC 法术书 | 心灵飞弹* | `gametechbcs_spellbooks:psychic_bolt` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 3.0.0-1.21.1；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| GTBC 法术书 | 反转* | `gametechbcs_spellbooks:reversal` | 附属适配 | 已有 | 持铁剑施法后由靶怪反击，触发逆转 | 总开关＋分项；限定 3.0.0-1.21.1；核对实现类 | 失败：施法未完成 | 附属：RENDERED_COMPLETE | — |
| 地术扩展 | 唤石造柱 | `gtbcs_geomancy_plus:geo_conductor` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 8 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.0-1.21.1；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| 地术扩展 | 震颤尖峰 | `gtbcs_geomancy_plus:tremor_spike` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 总开关＋分项；限定 1.1.0-1.21.1；核对实现类 | 未测：缺类风险 | 未测 | — |
| Hazen | 忍法帖•缭乱破魔 | `hazennstuff:dazzling_obliteration` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 12 tick 复施，最多 3 次 | 总开关＋分项；限定 1.4.0.14；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| Illage and Spell-age | 万手涌现* | `ias_spellbooks:handemic` | 未匹配规则 | 已有 | 旧版缺 OwnerGetter 会在召唤时崩溃，缺类时只显示说明；不限制 1.5.0 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| Illage and Spell-age | 灵魂之选* | `ias_spellbooks:spirits_chosen` | 未匹配规则 | 已有 | 旧版缺 OwnerGetter 会在召唤时崩溃，缺类时只显示说明；不限制 1.5.0 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| Illage and Spell-age | 毒性重生* | `ias_spellbooks:venomous_reborn` | 未匹配规则 | 已有 | 旧版缺 OwnerGetter 会在召唤时崩溃，缺类时只显示说明；不限制 1.5.0 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| 铁魔法 | 深渊庇佑 | `irons_spellbooks:abyssal_shroud` | 内置适配 | 已有 | 让靶怪打施法者以触发闪避 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 枯萎术 | `irons_spellbooks:blight` | 内置适配 | 已有 | 让被诅咒目标反击，展示伤害削弱 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：CAST_FAILED | normal21 常速开启：RENDERED_COMPLETE |
| 铁魔法 | 连锁闪电 | `irons_spellbooks:chain_lightning` | 内置适配 | 本轮新增 | 默认只有一靶，额外放两只僵尸演示跳跃 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：CAST_FAILED | normal21 常速开启：RENDERED_COMPLETE；常速独立场景：RENDERED_COMPLETE；三靶合计 44.28 |
| 铁魔法 | 再生云域 | `irons_spellbooks:cloud_of_regeneration` | 投影专用 | 已有 | 再生云粒子 | 通用投影始终可用 | 未测：配置禁用 | 未测 | — |
| 铁魔法 | 法术反制 | `irons_spellbooks:counterspell` | 内置适配 | 已有 | 预放静止魔法箭作为反制对象 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 回响打击 | `irons_spellbooks:echoing_strikes` | 内置适配 | 已有 | 增益后补一次近战以触发回响 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 邪术冲击波 | `irons_spellbooks:eldritch_blast` | 内置适配 | 已有 | 连发弹体，间隔 8 tick，最多 12 次 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 末影闪避 | `irons_spellbooks:evasion` | 内置适配 | 已有 | 让靶怪打施法者以触发闪现 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 唤魔尖牙 | `irons_spellbooks:fang_strike` | 投影专用 | 已有 | 獠牙攻击时序依赖实体事件 4 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | — |
| 铁魔法 | 尖牙漩涡 | `irons_spellbooks:fang_swirl` | 投影专用 | 已有 | 獠牙攻击时序依赖实体事件 4 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | — |
| 铁魔法 | 尖牙之环 | `irons_spellbooks:fang_ward` | 投影专用 | 已有 | 獠牙攻击时序依赖实体事件 4 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | — |
| 铁魔法 | 爆裂炽焰箭 | `irons_spellbooks:fire_arrow` | 投影专用 | 已有 | 跟踪通道转发火焰爆炸 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | — |
| 铁魔法 | 火球术 | `irons_spellbooks:fireball` | 投影专用 | 已有 | 跟踪通道转发火焰爆炸 | 通用投影始终可用 | 有专门处理，不计原生 | 默认：RENDERED_COMPLETE | 常速蓄力 0，命中 28.40，重播归零 |
| 铁魔法 | 炽焰追踪弹幕 | `irons_spellbooks:flaming_barrage` | 内置适配 | 已有 | 追踪弹幕，间隔 8 tick，最多 12 次 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | 常速独立场景：RENDERED_COMPLETE；6 次掉血共 34.49 |
| 铁魔法 | 神圣守护 | `irons_spellbooks:fortify` | 投影专用 | 已有 | 吸收与区域强化粒子 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | — |
| 铁魔法 | 霜步 | `irons_spellbooks:frost_step` | 投影专用 | 已有 | 冰霜步粒子双端点重定位 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | — |
| 铁魔法 | 冰浪 | `irons_spellbooks:frostwave` | 投影专用 | 已有 | 冲击波粒子转发 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | — |
| 铁魔法 | 暴食 | `irons_spellbooks:gluttony` | 内置适配 | 已有 | 吃熟牛肉以触发法力恢复 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 强效治疗 | `irons_spellbooks:greater_heal` | 投影专用 | 已有 | 治疗粒子 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | — |
| 铁魔法 | 曳光弹 | `irons_spellbooks:guiding_bolt` | 内置适配 | 已有 | 标记后发射偏轴魔法箭，展示追踪；标记追踪开始与结束消息 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 治疗 | `irons_spellbooks:heal` | 投影专用 | 已有 | 治疗粒子 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | — |
| 铁魔法 | 止心术 | `irons_spellbooks:heartstop` | 内置适配 | 已有 | 保护期间受伤并移除效果，结算暂存伤害 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 焰涌 | `irons_spellbooks:heat_surge` | 投影专用 | 已有 | 冲击波粒子转发 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | — |
| 铁魔法 | 隐身术 | `irons_spellbooks:invisibility` | 内置适配 | 已有 | 近战触发隐身解除 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 橡肤 | `irons_spellbooks:oakskin` | 内置适配 | 已有 | 靶怪攻击施法者以触发减伤；树皮粒子 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 口袋维度 | `irons_spellbooks:pocket_dimension` | 信息保护 | 已有 | 跨维度并写入持久管理器；仅显示说明 | 内置注册，不受附属开关影响 | 未测：安全限制 | 未测 | — |
| 铁魔法 | 传送门 | `irons_spellbooks:portal` | 信息保护 | 已有 | 创建持久传送门及配对状态；仅显示说明 | 内置注册，不受附属开关影响 | 未测：安全限制 | 未测 | — |
| 铁魔法 | 地狱浮现 | `irons_spellbooks:raise_hell` | 内置适配 | 已有 | 连续布置火焰，间隔 10 tick，最多 12 次 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 冰霜射线 | `irons_spellbooks:ray_of_frost` | 投影专用 | 已有 | 额外生成数据同步光束长度 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | 常速中文搜索切换，首击 17.71，后续累计 18.71 |
| 铁魔法 | 血吸光束 | `irons_spellbooks:ray_of_siphoning` | 投影专用 | 已有 | 专用吸血光束、粒子与端点 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | — |
| 铁魔法 | 回溯 | `irons_spellbooks:recall` | 信息保护 | 已有 | 依赖存档位置传送；仅显示说明 | 内置注册，不受附属开关影响 | 未测：安全限制 | 未测 | — |
| 铁魔法 | 献祭 | `irons_spellbooks:sacrifice` | 内置适配 | 已有，本轮修正归属时机 | 换为召唤僵尸；在施法校验前设置主人，供献祭判定 | 内置注册，不受附属开关影响 | 失败：施法未完成 | 内置：CAST_FAILED | normal21 常速开启：RENDERED_COMPLETE；常速独立场景：RENDERED_COMPLETE |
| 铁魔法 | 幽冥锤 | `irons_spellbooks:spectral_hammer` | 内置适配 | 已有 | 预置可开采的 5×5 石墙供锤击 | 内置注册，不受附属开关影响 | 失败：施法未完成 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 蛛毒之相 | `irons_spellbooks:spider_aspect` | 内置适配 | 已有 | 目标先中毒，再近战触发额外伤害 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 传送术 | `irons_spellbooks:teleport` | 投影专用 | 已有 | 传送粒子双端点重定位 | 通用投影始终可用 | 有专门处理，不计原生 | 未测 | — |
| 铁魔法 | 雷霆步* | `irons_spellbooks:thunder_step` | 未匹配规则 | 已有 | 等待雷球飞行，24 tick 后再施放，最多 3 次 | 内置注册，不受附属开关影响 | 未测：未注册 | 未测 | — |
| 铁魔法 | 点石成掘 | `irons_spellbooks:touch_dig` | 内置适配 | 已有 | 预置 5×5 石墙供采掘 | 内置注册，不受附属开关影响 | 失败：施法未完成 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 伏特打击 | `irons_spellbooks:volt_strike` | 内置适配 | 已有 | 向靶怪移动以触发碰撞 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 火墙术 | `irons_spellbooks:wall_of_fire` | 内置适配 | 已有 | 每 8 tick 转向 24° 再放锚点，最多 4 次 | 内置注册，不受附属开关影响 | 有专门处理，不计原生 | 内置：RENDERED_COMPLETE | — |
| 铁魔法 | 变色术* | `irons_spellbooks:wololo` | 内置适配 | 已有 | 换成可染色的羊 | 内置注册，不受附属开关影响 | 失败：施法未完成 | 内置：CAST_FAILED | normal21 常速开启：RENDERED_COMPLETE；常速独立场景：RENDERED_COMPLETE |
| 传说法术书 | 湮灭泉涌 | `legendary_spellbooks:annihilation_geyser` | 附属适配 | 已有 | 拒绝指令施法，改用法术书并装备湮灭协议，等待 65 tick | 总开关＋分项；限定 0.3.2,0.4.0；核对实现类 | 失败：施法未完成 | 附属：RENDERED_COMPLETE | — |
| 传说法术书 | 湮灭共振 | `legendary_spellbooks:annihilation_resonance` | 附属适配 | 已有 | 持铁剑模拟下落暴击，触发共振 | 总开关＋分项；限定 0.3.2,0.4.0；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| 传说法术书 | 天穹激光 | `legendary_spellbooks:energy_beam` | 附属适配 | 已有 | 拒绝指令施法，改用法术书并等待 80 tick | 总开关＋分项；限定 0.3.2,0.4.0；核对实现类 | 失败：施法未完成 | 附属：RENDERED_COMPLETE | — |
| 传说法术书 | 噬焰术 | `legendary_spellbooks:flame_eater` | 附属适配 | 已有 | 首发不展示完整连段；有剩余次数时每 5 tick 复施，最多 12 次 | 总开关＋分项；限定 0.3.2,0.4.0；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| 传说法术书 | 蔓生冲击波 | `legendary_spellbooks:overgrown_shockwave` | 附属适配 | 已有 | 石质大地面供冲击波延伸，间隔 8 tick 复施，最多 6 次 | 总开关＋分项；限定 0.3.2,0.4.0；核对实现类 | 有专门处理，不计原生 | 附属：RENDERED_COMPLETE | — |
| T.O / Travel Optics | 湮灭 | `traveloptics:annihilation` | 未匹配规则 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 巅峰收割 | `traveloptics:apex_harvest` | 未匹配规则 | 已有 | 校验主手专属武器，临时装备 traveloptics:cursed_wraithblade | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 猩红之嚎 | `traveloptics:blood_howl` | 未匹配规则 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 觐见死王 | `traveloptics:call_forth_the_dead_king` | 未匹配规则 | 已有 | 仅接受卷轴来源，改用 SCROLL | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 珊瑚弹幕 | `traveloptics:coral_barrage` | 未匹配规则 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 死灰斩 | `traveloptics:despair` | 未匹配规则 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 深渊回声 | `traveloptics:echo_of_the_abyss` | 未匹配规则 | 已有 | 水槽覆盖眼部，预热流体状态 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 灭绝 | `traveloptics:extinction` | 未匹配规则 | 已有 | 校验主手专属武器，临时装备 traveloptics:gauntlet_of_extinction | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 方铅碎击 | `traveloptics:galena_shatter` | 未匹配规则 | 已有 | 校验主手专属武器，临时装备 traveloptics:galenic_polarizer | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 螺旋斩 | `traveloptics:gyro_slash` | 未匹配规则 | 已有 | 校验主手专属武器，临时装备 traveloptics:infernal_devastator | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 蒸汽喷流 | `traveloptics:jet_steam` | 未匹配规则 | 已有 | 需要浸没并处于游泳状态 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 夜影幽群 | `traveloptics:nocturnal_swarm` | 未匹配规则 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 零炽 | `traveloptics:nullflare` | 未匹配规则 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 心灵飞弹 | `traveloptics:psychic_bolt` | 未匹配规则 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 逆转 | `traveloptics:reversal` | 未匹配规则 | 已有 | 持铁剑施法后由靶怪反击，触发逆转 | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 星流裁掠 | `traveloptics:shear_of_the_stars` | 未匹配规则 | 已有 | 校验主手专属武器，临时装备 traveloptics:stellothorn | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 刺裂苍穹 | `traveloptics:skypiercer` | 未匹配规则 | 已有 | 校验主手专属武器，临时装备 traveloptics:trident_of_the_eternal_maelstrom | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 超新星 | `traveloptics:supernova` | 未匹配规则 | 已有 | 校验主手专属武器，临时装备 traveloptics:wand_of_final_light | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 地壳裂隙* | `traveloptics:tectonic_rift` | 未匹配规则 | 已有 | 校验主手专属武器，临时装备 traveloptics:gauntlet_of_extinction | 该版无兼容版本 | 未测：未注册 | 未测 | — |
| T.O / Travel Optics | 虚空喷薄 | `traveloptics:void_eruption` | 未匹配规则 | 已有 | 首发不展示完整连段；有剩余次数时每 6 tick 复施，最多 12 次 | 该版无兼容版本 | 未测：未注册 | 未测 | — |

### 默认模拟：实测有明确效果（107）

| 模组 | 法术名 | 完整 ID | 默认路径结论 | 对照证据（只记观测，不代表归因） | 对照来源 |
| --- | --- | --- | --- | --- | --- |
| Alex 洞穴法术书 | 召唤洞穴角龙* | `alexs_caves_spellbooks:summon_grottoceratops` | 实测原生：召唤 | 实体 alexs_caves_spellbooks:summoned_grottoceratops | audit21 |
| Alex 洞穴法术书 | 召唤暮蝠* | `alexs_caves_spellbooks:summon_vesper` | 实测原生：召唤 | 实体 alexs_caves_spellbooks:summoned_vesper | audit21 |
| Alshanex 魔宠 | 火拳* | `alshanex_familiars:fire_fist` | 实测原生：掉血 | 靶怪掉血 11.84；实体 alshanex_familiars:hiken | audit21 |
| Alshanex 魔宠 | 冰河时代* | `alshanex_familiars:ice_age` | 实测原生：掉血 | 靶怪掉血 52.99 | audit21 |
| Alshanex 魔宠 | 暗影召唤 | `alshanex_familiars:summon_shadows` | 实测原生：召唤 | 实体 alshanex_familiars:summoned_shadow | audit21 |
| 灾变法术书 | 深渊烈火* | `cataclysm_spellbooks:abyssal_blast` | 实测原生：掉血 | 靶怪掉血 72.22；实体 cataclysm:screen_shake, cataclysm_spellbooks:extended_abyss_blast | audit21 |
| 灾变法术书 | 灰烬吐息* | `cataclysm_spellbooks:ashen_breath` | 实测原生：掉血 | 靶怪掉血 108.00；实体 cataclysm:ashen_breath | audit21 |
| 灾变法术书 | 原子激光* | `cataclysm_spellbooks:atomic_laser` | 实测原生：掉血 | 靶怪掉血 211.72；实体 cataclysm:screen_shake, cataclysm_spellbooks:extended_death_laser_beam | audit21 |
| 灾变法术书 | 骸骨风暴* | `cataclysm_spellbooks:bone_storm` | 实测原生：掉血 | 靶怪掉血 36.90；实体 cataclysm:blazing_bone | audit21 |
| 灾变法术书 | 构造:徘徊者* | `cataclysm_spellbooks:construct_prowler` | 实测原生：召唤 | 实体 cataclysm_spellbooks:summoned_prowler | audit21 |
| 灾变法术书 | 构造:观测者* | `cataclysm_spellbooks:construct_watchers` | 实测原生：召唤 | 实体 cataclysm_spellbooks:summoned_watcher | audit21 |
| 灾变法术书 | 荒漠之风* | `cataclysm_spellbooks:desert_winds` | 实测原生：掉血 | 靶怪掉血 39.36；实体 cataclysm:sandstorm_projectile | audit21 |
| 灾变法术书 | 维度裂隙* | `cataclysm_spellbooks:dimensional_rift` | 实测原生：掉血 | 靶怪掉血 20.00；实体 cataclysm:dimensional_rift | audit21 |
| 灾变法术书 | 地狱魔刃* | `cataclysm_spellbooks:hellish_blade` | 实测原生：掉血 | 靶怪掉血 2.91；实体 cataclysm_spellbooks:blazing_aoe, cataclysm_spellbooks:hellish_blade | audit21 |
| 灾变法术书 | 腾炎焚葬* | `cataclysm_spellbooks:incineration` | 实测原生：掉血 | 靶怪掉血 70.24；实体 cataclysm:flame_strike | audit21 |
| 灾变法术书 | 恶念战场* | `cataclysm_spellbooks:malevolent_battlefield` | 实测原生：掉血 | 靶怪掉血 156.00；实体 cataclysm:phantom_halberd, cataclysm:screen_shake | audit21 |
| 灾变法术书 | 方碑陨落* | `cataclysm_spellbooks:monolith_crash` | 实测原生：掉血 | 靶怪掉血 15.74；实体 cataclysm:ancient_desert_stele | audit21 |
| 灾变法术书 | 沙暴* | `cataclysm_spellbooks:sandstorm` | 实测原生：掉血 | 靶怪掉血 28.00；实体 cataclysm:sandstorm | audit21 |
| 灾变法术书 | 召唤：骸龙* | `cataclysm_spellbooks:summon_koboleton` | 实测原生：召唤 | 实体 cataclysm_spellbooks:summoned_koboleton | audit21 |
| 灾变法术书 | 地壳震颤* | `cataclysm_spellbooks:tectonic_tremble` | 实测原生：掉血 | 靶怪掉血 13.28；实体 cataclysm:flame_jet, cataclysm:screen_shake, irons_spellbooks:earthquake_aoe | audit21 |
| 灾变法术书 | 触腕撕裂* | `cataclysm_spellbooks:tidal_grab` | 实测原生：掉血 | 靶怪掉血 29.44；实体 cataclysm:tidal_tentacle | audit21 |
| 灾变法术书 | 魔法召唤:虚空符文* | `cataclysm_spellbooks:void_rune` | 实测原生：掉血 | 靶怪掉血 20.00；实体 cataclysm:void_rune | audit21 |
| 幽暗魔法 | 召唤幽匿蜈蚣* | `darkermagic:summoned_sculk_centipede` | 实测原生：召唤 | 实体 darkermagic:summoned_sculk_centipede | audit21 |
| 幽暗魔法 | 召唤幽匿啃咬者* | `darkermagic:summoned_sculk_snapper` | 实测原生：召唤 | 实体 darkermagic:summoned_sculk_snapper | audit21 |
| 幽暗魔法 | 召唤碎裂者* | `darkermagic:summoned_shattered` | 实测原生：召唤 | 实体 darkermagic:summoned_shattered | audit21 |
| 幽暗魔法 | 召唤监守者* | `darkermagic:summoned_warden` | 实测原生：召唤 | 实体 darkermagic:summoned_warden | audit21 |
| GTBC 法术书 | 灰烬吐息* | `gametechbcs_spellbooks:ashen_breath` | 实测原生：掉血 | 靶怪掉血 98.40；实体 gametechbcs_spellbooks:ashen_breath | audit21 |
| GTBC 法术书 | 猩红骤雨* | `gametechbcs_spellbooks:crimson_downpour` | 实测原生：掉血 | 靶怪掉血 14.76；实体 gametechbcs_spellbooks:blood_rain_aoe | audit21 |
| GTBC 法术书 | 破碎点* | `gametechbcs_spellbooks:shatterpoint` | 实测原生：掉血 | 靶怪掉血 31.49 | audit21 |
| 地术扩展 | 阳炎光线 | `gtbcs_geomancy_plus:solar_beam` | 实测原生：掉血 | 靶怪掉血 9.63；实体 gtbcs_geomancy_plus:extended_solar_beam | auditMore21 |
| Hazen | 奥秘卡牌 | `hazennstuff:arcane_cards` | 实测原生：掉血 | 靶怪掉血 31.00；实体 hazennstuff:club, hazennstuff:heart, hazennstuff:spade | auditMore21 |
| Hazen | 骨箭 | `hazennstuff:bone_bolt` | 实测原生：掉血 | 靶怪掉血 10.33；实体 hazennstuff:bone_bolt | auditMore21 |
| Hazen | 宇宙射弹 | `hazennstuff:cosmic_bolt` | 实测原生：掉血 | 靶怪掉血 8.36；实体 hazennstuff:cosmic_bolt | auditMore21 |
| Hazen | 死刑判决 | `hazennstuff:death_sentence` | 实测原生：掉血 | 靶怪掉血 12.60；实体 hazennstuff:death_sentence | auditMore21 |
| Hazen | 能量爆发 | `hazennstuff:energy_burst` | 实测原生：掉血 | 靶怪掉血 21.25 | auditMore21 |
| Hazen | 永恒彗星连射 | `hazennstuff:evercomet_barrage` | 实测原生：掉血 | 靶怪掉血 123.98；实体 hazennstuff:evercomet | auditMore21 |
| Hazen | 雹灾 | `hazennstuff:hailstorm` | 实测原生：掉血 | 靶怪掉血 51.18；实体 hazennstuff:ice_chunk_a, hazennstuff:ice_chunk_b, hazennstuff:ice_chunk_c | auditMore21 |
| Hazen | 角贝猛击 | `hazennstuff:horn_shell` | 实测原生：掉血 | 靶怪掉血 4.92；实体 hazennstuff:horn_shell | auditMore21 |
| Hazen | 冰箭 | `hazennstuff:ice_arrow` | 实测原生：掉血 | 靶怪掉血 19.68；实体 hazennstuff:ice_arrow, hazennstuff:ice_cloud | auditMore21 |
| Hazen | 利刃台风 | `hazennstuff:razorblade_typhoon` | 实测原生：掉血 | 靶怪掉血 4.92；实体 hazennstuff:razorblade_typhoon | auditMore21 |
| Hazen | 灼热斩击 | `hazennstuff:scorching_slash` | 实测原生：掉血 | 靶怪掉血 13.12 | auditMore21 |
| Hazen | 暗影掠夺者 | `hazennstuff:shadow_reaver` | 实测原生：掉血 | 靶怪掉血 34.44 | auditMore21 |
| Hazen | 灵魂火弹* | `hazennstuff:soul_flame_bolt` | 实测原生：掉血 | 靶怪掉血 15.19；实体 hazennstuff:soul_flame_bolt | auditMore21 |
| Hazen | 灵魂追寻者 | `hazennstuff:soul_seekers` | 实测原生：掉血 | 靶怪掉血 11.07；实体 hazennstuff:soul_seeker | auditMore21 |
| Hazen | 注射器齐射 | `hazennstuff:syringe_barrage` | 实测原生：掉血 | 靶怪掉血 26.60 | auditMore21 |
| Hazen | 泰拉棱镜飞击 | `hazennstuff:terraprismic_barrage` | 实测原生：掉血 | 靶怪掉血 15.74 | auditMore21 |
| Hazen | 荆棘飞轮 | `hazennstuff:thorn_chakram` | 实测原生：掉血 | 靶怪掉血 9.35；实体 hazennstuff:thorn_chakram | auditMore21 |
| Hazen | 三叉戟喷流 | `hazennstuff:trident_jetstream` | 实测原生：掉血 | 靶怪掉血 115.72；实体 hazennstuff:trident_jetstream | auditMore21 |
| Hazen | 呕心沥血 | `hazennstuff:violent_regurgitation` | 实测原生：掉血 | 靶怪掉血 29.52；实体 hazennstuff:flesh_chunk, hazennstuff:flesh_piece | auditMore21 |
| Hazen | 水弹 | `hazennstuff:water_bolt` | 实测原生：掉血 | 靶怪掉血 8.27；实体 hazennstuff:water_bolt | auditMore21 |
| 铁魔法 | 猩红刺狱 | `irons_spellbooks:acupuncture` | 实测原生：掉血 | 靶怪掉血 26.88 | auditMore21 |
| 铁魔法 | 万箭齐发 | `irons_spellbooks:arrow_volley` | 实测原生：掉血 | 靶怪掉血 11.52；实体 irons_spellbooks:arrow_volley, irons_spellbooks:small_magic_arrow | auditMore21 |
| 铁魔法 | 闪电球 | `irons_spellbooks:ball_lightning` | 实测原生：掉血 | 靶怪掉血 9.35；实体 irons_spellbooks:ball_lightning | auditMore21 |
| 铁魔法 | 烈焰风暴 | `irons_spellbooks:blaze_storm` | 实测原生：掉血 | 靶怪掉血 117.88；实体 irons_spellbooks:small_fireball | auditMore21 |
| 铁魔法 | 猩红斩击 | `irons_spellbooks:blood_slash` | 实测原生：掉血 | 靶怪掉血 13.78；实体 irons_spellbooks:blood_slash | auditMore21 |
| 铁魔法 | 苦力怕之环 | `irons_spellbooks:chain_creeper` | 实测原生：掉血 | 靶怪掉血 17.33；实体 irons_spellbooks:creeper_head | auditMore21 |
| 铁魔法 | 刺骨寒风 | `irons_spellbooks:cone_of_cold` | 实测原生：掉血 | 靶怪掉血 77.26；实体 irons_spellbooks:cone_of_cold | auditMore21 |
| 铁魔法 | 嗜血啃咬 | `irons_spellbooks:devour` | 实测原生：掉血 | 靶怪掉血 14.76；实体 irons_spellbooks:devour_jaw | auditMore21 |
| 铁魔法 | 龙息 | `irons_spellbooks:dragon_breath` | 实测原生：掉血 | 靶怪掉血 106.76；实体 irons_spellbooks:dragon_breath, irons_spellbooks:dragon_breath_pool | auditMore21 |
| 铁魔法 | 地震 | `irons_spellbooks:earthquake` | 实测原生：掉血 | 靶怪掉血 4.18；实体 irons_spellbooks:earthquake_aoe | auditMore21 |
| 铁魔法 | 电刑 | `irons_spellbooks:electrocute` | 实测原生：掉血 | 靶怪掉血 25.09；实体 irons_spellbooks:electrocute | auditMore21 |
| 铁魔法 | 火焰吐息 | `irons_spellbooks:fire_breath` | 实测原生：掉血 | 靶怪掉血 78.26；实体 irons_spellbooks:fire_breath | auditMore21 |
| 铁魔法 | 火焰箭 | `irons_spellbooks:firebolt` | 实测原生：掉血 | 靶怪掉血 12.33；实体 irons_spellbooks:firebolt | auditMore21 |
| 铁魔法 | 烟火四射 | `irons_spellbooks:firecracker` | 实测原生：掉血 | 靶怪掉血 12.79 | auditMore21 |
| 铁魔法 | 萤火虫群 | `irons_spellbooks:firefly_swarm` | 实测原生：掉血 | 靶怪掉血 14.76；实体 irons_spellbooks:firefly_swarm | auditMore21 |
| 铁魔法 | 霜降 | `irons_spellbooks:ice_block` | 实测原生：掉血 | 靶怪掉血 11.81；实体 irons_spellbooks:ice_block_projectile | auditMore21 |
| 铁魔法 | 冰锥 | `irons_spellbooks:icicle` | 实测原生：掉血 | 靶怪掉血 10.33；实体 irons_spellbooks:icicle | auditMore21 |
| 铁魔法 | 落雷 | `irons_spellbooks:lightning_bolt` | 实测原生：掉血 | 靶怪掉血 27.55 | auditMore21 |
| 铁魔法 | 雷鸣长枪 | `irons_spellbooks:lightning_lance` | 实测原生：掉血 | 靶怪掉血 31.49 | auditMore21 |
| 铁魔法 | 苦力怕迫击炮 | `irons_spellbooks:lob_creeper` | 实测原生：掉血 | 靶怪掉血 9.36 | auditMore21 |
| 铁魔法 | 魔法箭 | `irons_spellbooks:magic_arrow` | 实测原生：掉血 | 靶怪掉血 27.55；实体 irons_spellbooks:magic_arrow；常速复测（之前加速：RENDERED_COMPLETE） | normalOff21 |
| 铁魔法 | 魔法飞弹 | `irons_spellbooks:magic_missile` | 实测原生：掉血 | 靶怪掉血 10.33 | auditMore21 |
| 铁魔法 | 岩浆炸弹 | `irons_spellbooks:magma_bomb` | 实测原生：掉血 | 靶怪掉血 18.49；实体 irons_spellbooks:fire_field | auditMore21 |
| 铁魔法 | 毒箭射击 | `irons_spellbooks:poison_arrow` | 实测原生：掉血 | 靶怪掉血 23.84；实体 irons_spellbooks:poison_cloud | auditMore21 |
| 铁魔法 | 毒雾喷射 | `irons_spellbooks:poison_breath` | 实测原生：掉血 | 靶怪掉血 76.26；实体 irons_spellbooks:poison_breath | auditMore21 |
| 铁魔法 | 毒液飞溅 | `irons_spellbooks:poison_splash` | 实测原生：掉血 | 靶怪掉血 23.22；实体 irons_spellbooks:poison_cloud, irons_spellbooks:poison_splash | auditMore21 |
| 铁魔法 | 驱役亡灵 | `irons_spellbooks:raise_dead` | 实测原生：召唤 | 实体 irons_spellbooks:summoned_skeleton, irons_spellbooks:summoned_zombie；常速复测（之前加速：RENDERED_COMPLETE） | normalOff21 |
| 铁魔法 | 灼烧 | `irons_spellbooks:scorch` | 实测原生：掉血 | 靶怪掉血 24.84；实体 irons_spellbooks:fire_field, irons_spellbooks:target_area | auditMore21 |
| 铁魔法 | 幽匿之触 | `irons_spellbooks:sculk_tentacles` | 实测原生：掉血 | 靶怪掉血 23.62；实体 irons_spellbooks:sculk_tentacle | auditMore21 |
| 铁魔法 | 暗影斩击 | `irons_spellbooks:shadow_slash` | 实测原生：掉血 | 靶怪掉血 8.86 | auditMore21 |
| 铁魔法 | 震荡波 | `irons_spellbooks:shockwave` | 实测原生：掉血 | 靶怪掉血 15.01 | auditMore21 |
| 铁魔法 | 音爆 | `irons_spellbooks:sonic_boom` | 实测原生：掉血 | 靶怪掉血 35.42 | auditMore21 |
| 铁魔法 | 星海落瀑 | `irons_spellbooks:starfall` | 实测原生：掉血 | 靶怪掉血 100.37；实体 irons_spellbooks:comet | auditMore21 |
| 铁魔法 | 践踏 | `irons_spellbooks:stomp` | 实测原生：掉血 | 靶怪掉血 15.74；实体 irons_spellbooks:stomp_aoe | auditMore21 |
| 铁魔法 | 召唤骏马 | `irons_spellbooks:summon_horse` | 实测原生：召唤 | 实体 irons_spellbooks:spectral_steed | auditMore21 |
| 铁魔法 | 召唤北极熊 | `irons_spellbooks:summon_polar_bear` | 实测原生：召唤 | 实体 irons_spellbooks:summoned_polar_bear | auditMore21 |
| 铁魔法 | 召唤利剑 | `irons_spellbooks:summon_swords` | 实测原生：召唤 | 实体 irons_spellbooks:summoned_claymore, irons_spellbooks:summoned_rapier, irons_spellbooks:summoned_sword | auditMore21 |
| 铁魔法 | 召唤恼鬼 | `irons_spellbooks:summon_vex` | 实测原生：召唤 | 实体 irons_spellbooks:summoned_vex | auditMore21 |
| 铁魔法 | 烈阳射线 | `irons_spellbooks:sunbeam` | 实测原生：掉血 | 靶怪掉血 25.09；实体 irons_spellbooks:sunbeam | auditMore21 |
| 铁魔法 | 投掷 | `irons_spellbooks:throw` | 实测原生：掉血 | 靶怪掉血 4.92 | auditMore21 |
| 铁魔法 | 圣灵 | `irons_spellbooks:wisp` | 实测原生：掉血 | 靶怪掉血 13.78；实体 irons_spellbooks:wisp；常速复测（之前加速：CAST_FAILED） | normalOff21 |
| 铁魔法 | 凋灵之首 | `irons_spellbooks:wither_skull` | 实测原生：掉血 | 靶怪掉血 10.33 | auditMore21 |
| 传说法术书 | 湮灭箭 | `legendary_spellbooks:annihilation_arrow` | 实测原生：掉血 | 靶怪掉血 42.80；实体 legendary_spellbooks:spell_annihilation_explosion, legendary_spellbooks:spell_small_annihilation_bomb | auditMore21 |
| 传说法术书 | 湮灭冲击波 | `legendary_spellbooks:annihilation_shockwave` | 实测原生：掉血 | 靶怪掉血 47.72；实体 legendary_monsters:camera_shake, legendary_monsters:green_flame_strike | auditMore21 |
| 传说法术书 | 云环 | `legendary_spellbooks:cloud_ring` | 实测原生：掉血 | 靶怪掉血 13.78；实体 legendary_spellbooks:spell_cloud | auditMore21 |
| 传说法术书 | 覆灭王朝军团 | `legendary_spellbooks:collapsed_kingdoms_legion` | 实测原生：召唤 | 实体 legendary_spellbooks:summoned_fractured_apostle, legendary_spellbooks:summoned_haunted_guard, legendary_spellbooks:summoned_haunted_knight | auditMore21 |
| 传说法术书 | 积云冲击 | `legendary_spellbooks:cumulo_charge` | 实测原生：掉血 | 靶怪掉血 25.58；实体 legendary_spellbooks:cumulo_charge | auditMore21 |
| 传说法术书 | 化石狂怒 | `legendary_spellbooks:fossilized_fury` | 实测原生：召唤 | 实体 legendary_spellbooks:summoned_skeloraptor | auditMore21 |
| 传说法术书 | 冰川喷发 | `legendary_spellbooks:glacier_eruption` | 实测原生：掉血 | 靶怪掉血 17.71；实体 legendary_monsters:ice_spike | auditMore21 |
| 传说法术书 | 猩红血戟 | `legendary_spellbooks:hematite_trishula` | 实测原生：掉血 | 靶怪掉血 204.80；实体 legendary_monsters:soul_pillar_explosion | auditMore21 |
| 传说法术书 | 释放裂隙行者协议 | `legendary_spellbooks:release_riftwalker_predator` | 实测原生：召唤 | 实体 legendary_spellbooks:summoned_annihilation_pursuer | auditMore21 |
| 传说法术书 | 召唤淬焰骑士 | `legendary_spellbooks:summon_flameborn_knights` | 实测原生：召唤 | 实体 legendary_spellbooks:summoned_flameborn_guard, legendary_spellbooks:summoned_flameborn_warrior | auditMore21 |
| 传说法术书 | 雷霆扇形爆发 | `legendary_spellbooks:thunder_fanburst` | 实测原生：掉血 | 靶怪掉血 11.00；实体 legendary_monsters:electric_burst | auditMore21 |
| 传说法术书 | 三重雨云阵列 | `legendary_spellbooks:triple_nimbus_array` | 实测原生：掉血 | 靶怪掉血 33.00；实体 legendary_monsters:lightning_strike | auditMore21 |
| 风之法术书 | 风旋击 | `wind_spellbooks:aeropic` | 实测原生：掉血 | 靶怪掉血 4.92 | auditMore21 |
| 风之法术书 | 铁斩 | `wind_spellbooks:iron_slash` | 实测原生：掉血 | 靶怪掉血 13.78；实体 wind_spellbooks:dash_stop, wind_spellbooks:iron_slash, wind_spellbooks:slash_effect；常速复测（之前加速：RENDERED_COMPLETE） | normalOff21 |
| 风之法术书 | 风刃 | `wind_spellbooks:wind_blade` | 实测原生：掉血 | 靶怪掉血 9.35；实体 wind_spellbooks:wind_blade | auditMore21 |

### 默认对照失败（9）

| 模组 | 法术名 | 完整 ID | 默认路径结论 | 对照证据（只记观测，不代表归因） | 对照来源 |
| --- | --- | --- | --- | --- | --- |
| Alshanex 魔宠 | 移形换位* | `alshanex_familiars:switcheroo` | 失败：施法未完成 | CAST_FAILED；常速复测（之前加速：CAST_FAILED） | slowExtra21 |
| GTBC 法术书 | 反转* | `gametechbcs_spellbooks:reversal` | 失败：施法未完成 | CAST_FAILED；常速复测（之前加速：CAST_FAILED） | slowExtra21 |
| 地术扩展 | 磐土碾袭 | `gtbcs_geomancy_plus:chunker` | 失败：上游缺类 | ChunkerSpell.onCast:84 缺 GSLScreenShakeEntity；集成服务器崩溃 | audit21 |
| 铁魔法 | 献祭 | `irons_spellbooks:sacrifice` | 失败：施法未完成 | CAST_FAILED；常速复测（之前加速：CAST_FAILED） | slowExtra21 |
| 铁魔法 | 幽冥锤 | `irons_spellbooks:spectral_hammer` | 失败：施法未完成 | CAST_FAILED；常速复测（之前加速：CAST_FAILED） | slowExtra21 |
| 铁魔法 | 点石成掘 | `irons_spellbooks:touch_dig` | 失败：施法未完成 | CAST_FAILED；常速复测（之前加速：CAST_FAILED） | slowExtra21 |
| 铁魔法 | 变色术* | `irons_spellbooks:wololo` | 失败：施法未完成 | CAST_FAILED；常速复测（之前加速：CAST_FAILED） | slowExtra21 |
| 传说法术书 | 湮灭泉涌 | `legendary_spellbooks:annihilation_geyser` | 失败：施法未完成 | CAST_FAILED；常速复测（之前加速：CAST_FAILED） | slowExtra21 |
| 传说法术书 | 天穹激光 | `legendary_spellbooks:energy_beam` | 失败：施法未完成 | CAST_FAILED；常速复测（之前加速：CAST_FAILED） | slowExtra21 |

### 未测与安全限制（40）

| 模组 | 法术名 | 完整 ID | 默认路径结论 | 对照证据（只记观测，不代表归因） | 对照来源 |
| --- | --- | --- | --- | --- | --- |
| Ace 法术工具 | 高级法术示例* | `aces_spell_utils:example_advanced_spells` | 未测：配置禁用 | — | — |
| Ace 法术工具 | 高级传送示例* | `aces_spell_utils:example_advanced_tp` | 未测：配置禁用 | — | — |
| Alshanex 魔宠 | 颤栗音符 | `alshanex_familiars:default_note` | 未测：未注册 | — | — |
| 灾变法术书 | 寒冰贯穿者 | `cataclysm_spellbooks:cryopiercer` | 未测：未注册 | — | — |
| 灾变法术书 | 终焉裁决 | `cataclysm_spellbooks:final_rend` | 未测：未注册 | — | — |
| 灾变法术书 | 强袭 | `cataclysm_spellbooks:quick_strike` | 未测：未注册 | — | — |
| 地术扩展 | 侵蚀土砾 | `gtbcs_geomancy_plus:eroding_boulder` | 未测：缺类风险 | 同一旧版地术依赖风险；未发起施法 | — |
| 地术扩展 | 崩地岩刺 | `gtbcs_geomancy_plus:fissure` | 未测：缺类风险 | 同一旧版地术依赖风险；未发起施法 | — |
| 地术扩展 | 坚壁锢禁 | `gtbcs_geomancy_plus:petrivise` | 未测：缺类风险 | 同一旧版地术依赖风险；未发起施法 | — |
| 地术扩展 | 共振巨柱 | `gtbcs_geomancy_plus:pillar_of_the_resounding_earth` | 未测：缺类风险 | 同一旧版地术依赖风险；未发起施法 | — |
| 地术扩展 | 漫游飞岩 | `gtbcs_geomancy_plus:seismic_surf` | 未测：缺类风险 | 同一旧版地术依赖风险；未发起施法 | — |
| 地术扩展 | 震颤尖峰 | `gtbcs_geomancy_plus:tremor_spike` | 未测：缺类风险 | 同一旧版地术依赖风险；未发起施法 | — |
| Illage and Spell-age | 万手涌现* | `ias_spellbooks:handemic` | 未测：未注册 | — | — |
| Illage and Spell-age | 灵魂之选* | `ias_spellbooks:spirits_chosen` | 未测：未注册 | — | — |
| Illage and Spell-age | 毒性重生* | `ias_spellbooks:venomous_reborn` | 未测：未注册 | — | — |
| 铁魔法 | 再生云域 | `irons_spellbooks:cloud_of_regeneration` | 未测：配置禁用 | MISSING_OR_DISABLED_SPELL | auditMore21 |
| 铁魔法 | 口袋维度 | `irons_spellbooks:pocket_dimension` | 未测：安全限制 | SKIPPED_BY_SAFETY_POLICY | auditMore21 |
| 铁魔法 | 传送门 | `irons_spellbooks:portal` | 未测：安全限制 | SKIPPED_BY_SAFETY_POLICY | auditMore21 |
| 铁魔法 | 回溯 | `irons_spellbooks:recall` | 未测：安全限制 | SKIPPED_BY_SAFETY_POLICY | auditMore21 |
| 铁魔法 | 雷霆步* | `irons_spellbooks:thunder_step` | 未测：未注册 | — | — |
| T.O / Travel Optics | 湮灭 | `traveloptics:annihilation` | 未测：未注册 | — | — |
| T.O / Travel Optics | 巅峰收割 | `traveloptics:apex_harvest` | 未测：未注册 | — | — |
| T.O / Travel Optics | 猩红之嚎 | `traveloptics:blood_howl` | 未测：未注册 | — | — |
| T.O / Travel Optics | 觐见死王 | `traveloptics:call_forth_the_dead_king` | 未测：未注册 | — | — |
| T.O / Travel Optics | 珊瑚弹幕 | `traveloptics:coral_barrage` | 未测：未注册 | — | — |
| T.O / Travel Optics | 死灰斩 | `traveloptics:despair` | 未测：未注册 | — | — |
| T.O / Travel Optics | 深渊回声 | `traveloptics:echo_of_the_abyss` | 未测：未注册 | — | — |
| T.O / Travel Optics | 灭绝 | `traveloptics:extinction` | 未测：未注册 | — | — |
| T.O / Travel Optics | 方铅碎击 | `traveloptics:galena_shatter` | 未测：未注册 | — | — |
| T.O / Travel Optics | 螺旋斩 | `traveloptics:gyro_slash` | 未测：未注册 | — | — |
| T.O / Travel Optics | 蒸汽喷流 | `traveloptics:jet_steam` | 未测：未注册 | — | — |
| T.O / Travel Optics | 夜影幽群 | `traveloptics:nocturnal_swarm` | 未测：未注册 | — | — |
| T.O / Travel Optics | 零炽 | `traveloptics:nullflare` | 未测：未注册 | — | — |
| T.O / Travel Optics | 心灵飞弹 | `traveloptics:psychic_bolt` | 未测：未注册 | — | — |
| T.O / Travel Optics | 逆转 | `traveloptics:reversal` | 未测：未注册 | — | — |
| T.O / Travel Optics | 星流裁掠 | `traveloptics:shear_of_the_stars` | 未测：未注册 | — | — |
| T.O / Travel Optics | 刺裂苍穹 | `traveloptics:skypiercer` | 未测：未注册 | — | — |
| T.O / Travel Optics | 超新星 | `traveloptics:supernova` | 未测：未注册 | — | — |
| T.O / Travel Optics | 地壳裂隙* | `traveloptics:tectonic_rift` | 未测：未注册 | — | — |
| T.O / Travel Optics | 虚空喷薄 | `traveloptics:void_eruption` | 未测：未注册 | — | — |

### 已跑但需复核（114）

| 模组 | 法术名 | 完整 ID | 默认路径结论 | 对照证据（只记观测，不代表归因） | 对照来源 |
| --- | --- | --- | --- | --- | --- |
| Alshanex 魔宠 | 末地浩劫* | `alshanex_familiars:end_mayhem` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| Alshanex 魔宠 | 冰室* | `alshanex_familiars:ice_chamber` | 待核：归因不清 | 靶怪掉血 14.76 | audit21 |
| Alshanex 魔宠 | 雷雨* | `alshanex_familiars:megido` | 待核：归因不清 | 靶怪掉血 29.52；实体 irons_spellbooks:ball_lightning, irons_spellbooks:chain_lightning；常速复测（之前加速：CAST_FAILED） | slowExtra21 |
| 灾变法术书 | 深渊捕食者* | `cataclysm_spellbooks:abyssal_predator` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 潮汐之泪* | `cataclysm_spellbooks:abyssal_slash` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 空袭* | `cataclysm_spellbooks:aerial_assault` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 彗星阵雨* | `cataclysm_spellbooks:comet_shower` | 待核：归因不清 | 靶怪掉血 8.89；实体 cataclysm:flame_jet, cataclysm:flare_bomb | audit21 |
| 灾变法术书 | 召唤：紫水晶巨蟹* | `cataclysm_spellbooks:conjure_amethyst_crab` | 待核：归因不清 | 靶怪掉血 25.66；实体 cataclysm:flame_jet, cataclysm_spellbooks:summoned_amethyst_crab | audit21 |
| 灾变法术书 | 燃焰援军* | `cataclysm_spellbooks:conjure_ignited_reinforcement` | 待核：归因不清 | 靶怪掉血 15.78；实体 cataclysm:flame_jet, cataclysm:flare_bomb, cataclysm_spellbooks:summoned_ignited_berserker, cataclysm_spellbooks:summoned_ignited_revenant | audit21 |
| 灾变法术书 | 召唤：骸龙斗士* | `cataclysm_spellbooks:conjure_koboldiator` | 待核：归因不清 | 靶怪掉血 19.78；实体 cataclysm:flame_jet, cataclysm:flare_bomb, cataclysm_spellbooks:summoned_kobolediator | audit21 |
| 灾变法术书 | 召唤：亡灵仆从* | `cataclysm_spellbooks:conjure_thralls` | 待核：归因不清 | 靶怪掉血 10.89；实体 cataclysm:flame_jet, cataclysm:flare_bomb, cataclysm_spellbooks:summoned_draugr, cataclysm_spellbooks:summoned_elite_draugr, cataclysm_spellbooks:summoned_royal_draugr | audit21 |
| 灾变法术书 | 诅咒冲锋* | `cataclysm_spellbooks:cursed_rush` | 待核：效果未证实 | 实体 cataclysm:phantom_halberd | audit21 |
| 灾变法术书 | Ddos攻击* | `cataclysm_spellbooks:ddos` | 待核：效果未证实 | 实体 cataclysm:screen_shake | audit21 |
| 灾变法术书 | 深水炸弹* | `cataclysm_spellbooks:depth_charge` | 待核：效果未证实 | 实体 cataclysm:abyss_mine | audit21 |
| 灾变法术书 | 蜂群攻击* | `cataclysm_spellbooks:dos_swarm` | 待核：归因不清 | 实体 cataclysm_spellbooks:summoned_watcher, irons_spellbooks:target_area | audit21 |
| 灾变法术书 | 电磁脉冲* | `cataclysm_spellbooks:emp_blast` | 待核：归因不清 | 实体 cataclysm:screen_shake, cataclysm_spellbooks:summoned_watcher | audit21 |
| 灾变法术书 | 闪光弹* | `cataclysm_spellbooks:flash_bang` | 待核：效果未证实 | 实体 cataclysm_spellbooks:flash_bang | audit21 |
| 灾变法术书 | 往昔狂怒* | `cataclysm_spellbooks:forgone_rage` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 换挡* | `cataclysm_spellbooks:gear_shift` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 引力牵引* | `cataclysm_spellbooks:gravitation_pull` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 重力风暴* | `cataclysm_spellbooks:gravity_storm` | 待核：效果未证实 | 实体 cataclysm:void_vortex | audit21 |
| 灾变法术书 | 核心升级* | `cataclysm_spellbooks:hardware_update` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 劫持* | `cataclysm_spellbooks:hijack` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 炼狱打击* | `cataclysm_spellbooks:infernal_strike` | 待核：效果未证实 | 实体 cataclysm_spellbooks:infernal_blade | audit21 |
| 灾变法术书 | 入侵防御系统* | `cataclysm_spellbooks:intrusion_prevention_system` | 待核：效果未证实 | 实体 irons_spellbooks:target_area | audit21 |
| 灾变法术书 | 锁定目标* | `cataclysm_spellbooks:lock_on` | 待核：效果未证实 | 仅完成，未检出可归因效果；常速复测（之前加速：CAST_FAILED） | slowExtra21 |
| 灾变法术书 | 超载过载* | `cataclysm_spellbooks:overcharged` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 法老之怒* | `cataclysm_spellbooks:pharaohs_wrath` | 待核：效果未证实 | 实体 cataclysm:sandstorm | audit21 |
| 灾变法术书 | 窃取* | `cataclysm_spellbooks:pilfer` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 重启* | `cataclysm_spellbooks:reboot` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 截停* | `cataclysm_spellbooks:shutdown` | 待核：效果未证实 | 仅完成，未检出可归因效果；常速复测（之前加速：CAST_FAILED） | slowExtra21 |
| 灾变法术书 | 软件更新* | `cataclysm_spellbooks:software_update` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 构装：侦察无人机* | `cataclysm_spellbooks:surveillance_drone` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 灾变法术书 | 托特之庇护* | `cataclysm_spellbooks:thoths_witness` | 待核：归因不清 | 实体 cataclysm_spellbooks:phantom_ancient_remnant, irons_spellbooks:earthquake_aoe | audit21 |
| 灾变法术书 | 深渊激光束* | `cataclysm_spellbooks:void_beam` | 待核：效果未证实 | 实体 cataclysm:abyss_mark；常速复测（之前加速：CAST_FAILED） | slowExtra21 |
| 灾变法术书 | 虚空壁垒* | `cataclysm_spellbooks:void_bulwark` | 待核：归因不清 | 靶怪掉血 24.00；实体 cataclysm:void_rune | audit21 |
| GTBC 法术书 | 酸雨* | `gametechbcs_spellbooks:acid_rain` | 待核：效果未证实 | 实体 gametechbcs_spellbooks:acid_rain_aoe, irons_spellbooks:target_area | audit21 |
| GTBC 法术书 | 空中崩塌* | `gametechbcs_spellbooks:aerial_collapse` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| GTBC 法术书 | 星界感知* | `gametechbcs_spellbooks:astral_sense` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| GTBC 法术书 | 暗幕* | `gametechbcs_spellbooks:blackout` | 待核：效果未证实 | 实体 gametechbcs_spellbooks:blackout_anti_magic_field | audit21 |
| GTBC 法术书 | 召唤亡灵国王* | `gametechbcs_spellbooks:call_forth_the_dead_king` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| GTBC 法术书 | 置换* | `gametechbcs_spellbooks:displacement` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| GTBC 法术书 | 束缚* | `gametechbcs_spellbooks:ensnare` | 待核：效果未证实 | 实体 gametechbcs_spellbooks:ensnare | audit21 |
| GTBC 法术书 | 浴火重生* | `gametechbcs_spellbooks:flames_reborn` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| GTBC 法术书 | 余威* | `gametechbcs_spellbooks:lingering_strain` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| GTBC 法术书 | 陨石风暴* | `gametechbcs_spellbooks:meteor_storm` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| GTBC 法术书 | 幻影闪现* | `gametechbcs_spellbooks:spectral_blink` | 待核：效果未证实 | 仅完成，未检出可归因效果 | audit21 |
| 地术扩展 | 石锥飞弹 | `gtbcs_geomancy_plus:dripstone_bolt` | 待核：效果未证实 | 实体 gtbcs_geomancy_plus:dripstone_bolt | auditMore21 |
| 地术扩展 | 阳炎天暴 | `gtbcs_geomancy_plus:solar_storm` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 地术扩展 | 震颤步 | `gtbcs_geomancy_plus:tremor_step` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| Hazen | 召唤泰拉棱镜 | `hazennstuff:call_forth_terraprisma` | 待核：效果未证实 | 实体 hazennstuff:terraprisma | auditMore21 |
| Hazen | 灰烬之步 | `hazennstuff:cinderous_step` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| Hazen | 蜘蛛百合 | `hazennstuff:counterspell_spider_lily` | 待核：归因不清 | 靶怪掉血 34.44；实体 irons_spellbooks:poison_cloud | auditMore21 |
| Hazen | 龙之陨石 | `hazennstuff:endraconic_meteor` | 待核：效果未证实 | 实体 hazennstuff:endraconic_meteor | auditMore21 |
| Hazen | 烈火飞刀 | `hazennstuff:fiery_dagger` | 待核：效果未证实 | 实体 hazennstuff:fiery_dagger_magic_projectile | auditMore21 |
| Hazen | 黄金雨 | `hazennstuff:golden_shower` | 待核：效果未证实 | 实体 hazennstuff:ichor_stream | auditMore21 |
| Hazen | 高压水箭 | `hazennstuff:hydrobullet` | 待核：效果未证实 | 实体 hazennstuff:hydrobullet | auditMore21 |
| Hazen | 等离子斩击 | `hazennstuff:ionic_slash` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| Hazen | 月光之吻 | `hazennstuff:moonkissed` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| Hazen | 永夜斩击 | `hazennstuff:nights_edge_strike` | 待核：效果未证实 | 实体 hazennstuff:nights_edge_after_slash | auditMore21 |
| Hazen | 招架 | `hazennstuff:parry` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| Hazen | 棱镜位移 | `hazennstuff:prismatic_shift` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| Hazen | 碎剑斩 | `hazennstuff:shard_sword` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| Hazen | 星射 | `hazennstuff:shooting_star` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| Hazen | 灵魂烈焰击* | `hazennstuff:soul_flaming_strike` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| Hazen | 光谱斧 | `hazennstuff:spectral_axe` | 待核：效果未证实 | 实体 hazennstuff:spectral_axe | auditMore21 |
| Hazen | 暗影位移 | `hazennstuff:umbrashift_barrage` | 待核：效果未证实 | 实体 hazennstuff:shadow_dagger | auditMore21 |
| 铁魔法 | 腐蚀喷吐 | `irons_spellbooks:acid_orb` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 天使之翼 | `irons_spellbooks:angel_wing` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 奥术镣铐 | `irons_spellbooks:arcane_shackle` | 待核：效果未证实 | 实体 irons_spellbooks:ender_chain | auditMore21 |
| 铁魔法 | 飞升 | `irons_spellbooks:ascension` | 待核：效果未证实 | 实体 minecraft:lightning_bolt | auditMore21 |
| 铁魔法 | 黑洞 | `irons_spellbooks:black_hole` | 待核：效果未证实 | 实体 irons_spellbooks:black_hole | auditMore21 |
| 铁魔法 | 生命祝福 | `irons_spellbooks:blessing_of_life` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 暴风雪 | `irons_spellbooks:blizzard` | 待核：效果未证实 | 实体 irons_spellbooks:blizzard_aoe | auditMore21 |
| 铁魔法 | 猩红之刺 | `irons_spellbooks:blood_needles` | 待核：效果未证实 | 实体 irons_spellbooks:blood_needle | auditMore21 |
| 铁魔法 | 血步 | `irons_spellbooks:blood_step` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 烈焰冲锋 | `irons_spellbooks:burning_dash` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 超负荷 | `irons_spellbooks:charge` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 净化 | `irons_spellbooks:cleanse` | 待核：效果未证实 | 实体 irons_spellbooks:target_area | auditMore21 |
| 铁魔法 | 神圣打击 | `irons_spellbooks:divine_smite` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 炽焰斩击 | `irons_spellbooks:flaming_strike` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 霜噬 | `irons_spellbooks:frostbite` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 引力分裂 | `irons_spellbooks:gravity_fissure` | 待核：效果未证实 | 实体 irons_spellbooks:black_hole | auditMore21 |
| 铁魔法 | 呼啸之风 | `irons_spellbooks:gust` | 待核：效果未证实 | 实体 irons_spellbooks:gust | auditMore21 |
| 铁魔法 | 急迫 | `irons_spellbooks:haste` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 治愈之环 | `irons_spellbooks:healing_circle` | 待核：效果未证实 | 实体 irons_spellbooks:healing_aoe, irons_spellbooks:target_area | auditMore21 |
| 铁魔法 | 冰霜尖刺 | `irons_spellbooks:ice_spikes` | 待核：效果未证实 | 实体 irons_spellbooks:ice_spike | auditMore21 |
| 铁魔法 | 冰霜之墓 | `irons_spellbooks:ice_tomb` | 待核：效果未证实 | 实体 irons_spellbooks:ice_tomb | auditMore21 |
| 铁魔法 | 位面视觉 | `irons_spellbooks:planar_sight` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 纠缠根须 | `irons_spellbooks:root` | 待核：效果未证实 | 实体 irons_spellbooks:root | auditMore21 |
| 铁魔法 | 替罪羊 | `irons_spellbooks:scapegoat` | 待核：效果未证实 | 实体 irons_spellbooks:scapegoat | auditMore21 |
| 铁魔法 | 护盾术 | `irons_spellbooks:shield` | 待核：效果未证实 | 实体 irons_spellbooks:shield | auditMore21 |
| 铁魔法 | 迟缓 | `irons_spellbooks:slow` | 待核：效果未证实 | 仅完成，未检出可归因效果；常速复测（之前加速：CAST_FAILED） | normalOff21 |
| 铁魔法 | 雪球术 | `irons_spellbooks:snowball` | 待核：效果未证实 | 实体 irons_spellbooks:frost_field, irons_spellbooks:snowball | auditMore21 |
| 铁魔法 | 召唤末影箱 | `irons_spellbooks:summon_ender_chest` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 念力 | `irons_spellbooks:telekinesis` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 铁魔法 | 雷暴 | `irons_spellbooks:thunderstorm` | 待核：效果未证实 | 实体 irons_spellbooks:lightning_strike | auditMore21 |
| 传说法术书 | 伏击荆棘 | `legendary_spellbooks:ambush_thorns` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 传说法术书 | 湮灭光束 | `legendary_spellbooks:annihilation_beam` | 待核：归因不清 | 靶怪掉血 219.60；实体 legendary_monsters:camera_shake, legendary_spellbooks:spell_annihilation_beam, legendary_spellbooks:spell_annihilation_explosion, legendary_spellbooks:spell_small_annihilation_bomb | auditMore21 |
| 传说法术书 | 湮灭炸弹 | `legendary_spellbooks:annihilation_bomb` | 待核：效果未证实 | 实体 legendary_spellbooks:spell_annihilation_bomb | auditMore21 |
| 传说法术书 | 云轨 | `legendary_spellbooks:cloud_rail` | 待核：效果未证实 | 实体 legendary_spellbooks:spell_cloud | auditMore21 |
| 传说法术书 | 烈焰环射 | `legendary_spellbooks:flame_sector` | 待核：归因不清 | 靶怪掉血 94.46；实体 legendary_spellbooks:spell_fire_column | auditMore21 |
| 传说法术书 | 淬焰冲刺 | `legendary_spellbooks:flameborn_drift` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 传说法术书 | 冰川环爆 | `legendary_spellbooks:glacier_ringburst` | 待核：效果未证实 | 实体 legendary_monsters:ice_spike | auditMore21 |
| 传说法术书 | 雨云阵列 | `legendary_spellbooks:nimbus_array` | 待核：效果未证实 | 实体 legendary_monsters:lightning_strike | auditMore21 |
| 传说法术书 | 堕落魂刃 | `legendary_spellbooks:possessed_soul_blade` | 待核：效果未证实 | 实体 legendary_monsters:camera_shake, legendary_monsters:underground_soul_blade | auditMore21 |
| 传说法术书 | 恶魔之翼 | `legendary_spellbooks:possessed_wing` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 传说法术书 | 四重龙卷风 | `legendary_spellbooks:quad_tornado` | 待核：效果未证实 | 实体 legendary_monsters:tornado | auditMore21 |
| 传说法术书 | 哨兵饱和轰炸 | `legendary_spellbooks:sentinel_saturation` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 传说法术书 | 龙卷风 | `legendary_spellbooks:tornado` | 待核：效果未证实 | 实体 legendary_monsters:tornado | auditMore21 |
| 风之法术书 | 全能推击 | `wind_spellbooks:almighty_push` | 待核：效果未证实 | 实体 wind_spellbooks:almighty_push | auditMore21 |
| 风之法术书 | 顺风 | `wind_spellbooks:tailwind` | 待核：效果未证实 | 仅完成，未检出可归因效果 | auditMore21 |
| 风之法术书 | 龙卷风 | `wind_spellbooks:tornado` | 待核：效果未证实 | 实体 wind_spellbooks:tornado | auditMore21 |
| 风之法术书 | 风跃 | `wind_spellbooks:wind_jump` | 待核：效果未证实 | 实体 irons_spellbooks:gust | auditMore21 |
