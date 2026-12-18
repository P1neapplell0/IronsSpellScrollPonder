# 底座、热门附属与资源回收 · 2026-12-17

## 口径

两版 Iron’s 3.16.4、Ponder 1.0.92，隔离开发客户端、集成服新平坦世界、正常游戏时钟，隐藏且不聚焦，主音量 0。以 [锁定配置](../../gradle/compat-test-lock.json) 及 [版本说明](DECEMBER_2026.md) 为准。关：发行默认，保留内置规则和安全策略，关闭可选适配。开：总开关与分项打开；Forge 灾变还需独立启动补丁。不是关闭全部规则的旧对照。

通过＝多帧中辨认到列出的主效果；状态、HP、坐标、投影实体和粒子计数作交叉证据。未证实包括取景不全、仅见次级效果或未验证主机制。失败指施法失败；阻塞指游戏未启动。每项仅代表所列版本与最高等级样本，不能外推整包。采样跨多轮，使用各项最近一次对照样本，非同一次完整遍历。

## 底座与渲染

逐版读取上游 `assets/ponder/ponder/debug/scene_1..9.nbt`，各 9/9 的 Y=0 使用雪块和白色混凝土；scene_2 各 18 块。对照原生 `PonderUI` 的场景光而非用黑块增加对比。Forge 用归一化 (-.2,1,.7)/(.2,1,-.7) 和未平移矩阵，NeoForge (.4,-1,.7)/(-.4,-.5,.7)。保留本工具 7×11 平台、左信息右场景、默认角度和手动控制，按升空、地术大阵列及巨型天体补偿取景。

## 热门范围与缺类

沿用项目下载总量 10 万的筛选门槛，复查已有候选的 CFWidget 快照（不是各文件下载量或全站排名）。Twilight Spellbooks 和 Ice and Fire Spellbooks 前次核查没有单独新增法术实现。

|候选（元数据）|项目总下载|
|---|---:|
|[T.O Magic 'n Extras - Iron's Spells Addon](https://api.cfwidget.com/1046916)|9,557,562|
|[GTBC's Geomancy Plus - Iron's Spells Addon](https://api.cfwidget.com/1352485)|6,852,646|
|[Alshanex's Familiars](https://api.cfwidget.com/1171602)|6,408,362|
|[Cataclysm: Spellbooks](https://api.cfwidget.com/1099461)|4,299,746|
|[Hazen 'N Stuff](https://api.cfwidget.com/1231627)|4,027,978|
|[Illage and Spell-age: Iron's Spells Addon](https://api.cfwidget.com/1152648)|2,214,110|
|[GTBC's Spellbooks - Iron's Spells Addon](https://api.cfwidget.com/1125198)|2,149,938|
|[Wind's Spellbooks : Iron's Spells 'n Spellbooks Addon](https://api.cfwidget.com/1519158)|757,480|
|[Deeper and Darker: Spellbooks](https://api.cfwidget.com/1432746)|670,864|
|[Alex's Caves: Spellbooks](https://api.cfwidget.com/1429793)|537,498|
|[Legendary Spellbooks](https://api.cfwidget.com/1478875)|506,241|
|[BielGG's Spells Addon](https://api.cfwidget.com/1591540)|148,008|

- NeoForge 地术 1.1.0 使用 `entity.GSLScreenShakeEntity`，Spell Lib 3.x 移至 `entity.misc`。测试锁改用 [2.2.0](https://www.curseforge.com/minecraft/mc-mods/gtbcs-spelllib/files/8824651)，与 GTBC Spellbooks 3.0.0 同开。只改测试依赖，安装其他版本的整合包仍须自行匹配。
- Forge 灾变法术书 1.2.9 + 灾变 3.31 缺 `Ancient_Remnant_Rework_Renderer`，发行默认启动失败。未将开补丁的结果混入默认。BielGG 1.7-2-Hotfix2 在 common_setup 提前读取配置，不能进世界。T.O 的 NeoForge 版本上游已弃用；Hazen 的 Forge 精简版无对应法术类。
- 两版 Legendary Monsters 2.2.4 资源加载仍警告部分 geyser 与 black_hole 精灵缺失；可见涡旋不代表所有纹理完整。NeoForge 还记录过灾变战利品 JSON 警告。

## 主效果核验

67 个附属版本×法术：默认通过31、未证实10、阻塞6、失败19、上游阻塞1；开启兼容通过65、上游阻塞1、投影通过1。另 18 个本体样本两模式各通过 16、主动限制 2。投影通过仅指客户端骑乘与升空，单列，不计服务端骑乘。上游阻塞是已施加状态但实际机制有上游问题，区别于启动阻塞。

### 七项复核与实现依据

下列均为隔离实机、最高配置等级；其余样本沿用上次常速对照。NeoForge 三项复跑默认与开启，Forge 四项复跑开启并沿用此前发行默认对照。对照均保留内置规则。状态栏读取施法者生命变化和主目标真实可见效果，不以完成提示代替机制。

- Forge 灾变法术书 1.2.9：`ServerEvents.onLivingDamageEvent` 检查攻击者。截停后才生成一名无 AI 村民，8 tick 后由僵尸正常挥击。双方有受击动画，但村民生命保持 20、僵尸受反伤约 0.94。普通场景仍为单靶。启动另需灾变旧 API 补丁。
- NeoForge 灾变法术书 1.1.15：`ServerEvents.onLivingAttackEvent` 检查受害者而非攻击者。临时对照中，僵尸已中截停，村民仍从 20 掉至 17。`onItemUseEvent` 向 `getDamageSource` 传 null，举盾重试在 Iron’s 3.16.4 抛空指针。隔离器停用该处理后客户端继续运行；最终移除触发操作，两种模式均为 DEFAULT，只显示真实状态。未验证玩家施法拦截。
- Forge Illage 1.5.0：`RestorativeRainSpell` 使用治疗喷溅药水。新规则只对这个版本和实现类生效，施法者饥饿值 16、半血，给药水额外 48 tick 落地；旧版 1.1.0 的三条安全限制不扩展。默认场景施法者满血，只能看到药水雨；未另测第三方友军。
- Forge T.O 7.2.0：`AsteroidEntity` 从靶上方 120 格以 1.8 格/tick 下降，跨过目标高度才命中。相对施法者横向始终 (0,5)，原撞击点在地面下约 0.6 格，符合 `applyImpactDamage` 的视线受阻条件。使用悬空一格的僵尸，冲击点变为地面上 0.4 格；伤害来自附属。画面中的偏心熔坑是上游环形造坑在小平台上的局部，不是横向脱靶。
- 同版 `DyingStarEntity` 要到约 214 tick 才爆炸并生成黑洞，超新星跟随窗口从 120 增至 250 tick。两项均在原武器适配内扩大取景，落体从画外进入，未伪造事件。默认无专武，均被原施法条件拒绝。
- NeoForge 地术 1.1.0：`PetrivisePillarEntity` 旧尾帧只播到竖墙。增加 36 tick 跟随，按生成时大型阵列纵深适配取景，手动控制保留。`SeismicSurfSpell` 只生成岩板，`SeismicRideEntity` 需召唤者交互并在约 100 tick 后上升。仅交互成功的岩板标记为投影坐骑，投影玩家通过客户端 `startRiding` 与岩板自身的 `positionRider` 随其升空，Y 3.45→15.41。保留 NeoForge `FakePlayer.startRiding=false`；不改真实游戏或延长 400 tick 总上限，未播到上游第 360 tick 后的前进和降落。

高负载下曾复现首个靶子未入世界可见索引，施法找不到目标，关屏又按 UUID 找不到它。下一次螺旋斩误中两只僵尸共 42.71。两版改为按会话直接持有和释放目标，首发前等待目标入索引并开始 tick（最多额外 100 tick，仍受总时限约束），未打开时不轮询。复测螺旋斩单靶 21.36。

### 1.20.1 · 47 项

发行默认：通过21、未证实4、阻塞6、限制1、失败15。开启兼容：通过46、限制1。

|模组|完整 ID|默认|开启|观察（默认不同则单列）|
|---|---|---|---|---|
|Alex 洞穴法术书|`alexs_caves_spellbooks:summon_vesper`|通过|通过|红黑蝙蝠群|
|Alshanex 魔宠|`alshanex_familiars:default_note`|未证实|通过|默认：未看清首发音符，也未进入末段；开：连续金色音符，七段末尾出现黑音符|
|Alshanex 魔宠|`alshanex_familiars:summon_shadows`|通过|通过|成组暗影随从出现|
|灾变法术书|`cataclysm_spellbooks:construct_watchers`|阻塞|通过|多只机械守卫出现|
|灾变法术书|`cataclysm_spellbooks:hellish_blade`|阻塞|通过|巨剑落下，火柱和周围火焰|
|灾变法术书|`cataclysm_spellbooks:lock_on`|阻塞|通过|红色锁定环绕靶|
|灾变法术书|`cataclysm_spellbooks:missile_launch`|阻塞|通过|复施后可见多枚导弹、尾烟及撞击|
|灾变法术书|`cataclysm_spellbooks:shutdown`|阻塞|通过|截停后僵尸向村民挥击，村民仍为 20，僵尸 1024→1023.06；需启动补丁|
|灾变法术书|`cataclysm_spellbooks:thoths_witness`|阻塞|通过|召出巨型远古幻象|
|幽暗魔法|`darkermagic:summoned_warden`|通过|通过|从板下出土直至主体露出|
|地术扩展|`gtbcs_geomancy_plus:chunker`|通过|通过|大土块升起并抛出|
|地术扩展|`gtbcs_geomancy_plus:geo_conductor`|未证实|通过|默认：仅首发，未捕获可辨认的主效果；开：分落点出现共鸣器|
|地术扩展|`gtbcs_geomancy_plus:tremor_spike`|通过|通过|地刺成片升起，开启后可见复施波次|
|Illage and Spell-age|`ias_spellbooks:handemic`|通过|通过|侧面浮现手掌|
|Illage and Spell-age|`ias_spellbooks:restorative_rain`|未证实|通过|默认：可见药水雨；未证实对受伤友军的治疗；开：可见药水雨；半血施法者生命 10→20，已排除自然回血|
|Illage and Spell-age|`ias_spellbooks:spirits_chosen`|通过|通过|环绕红色小灵体，随后冲向靶|
|Illage and Spell-age|`ias_spellbooks:venomous_reborn`|通过|通过|黑色粒子后出现巨蛛|
|铁魔法|`irons_spellbooks:fireball`|通过|通过|火球、爆炸与命中；另测重播和切换|
|铁魔法|`irons_spellbooks:frost_step`|通过|通过|换位，原地冰像、雪花|
|铁魔法|`irons_spellbooks:greater_heal`|通过|通过|施法前10血，施法后20血和红色粒子|
|铁魔法|`irons_spellbooks:heal`|通过|通过|心形粒子环，施法者10→20血|
|铁魔法|`irons_spellbooks:oakskin`|通过|通过|树皮碎屑环，服务端有树皮增益|
|铁魔法|`irons_spellbooks:portal`|限制|限制|传送门安全策略禁止模拟|
|铁魔法|`irons_spellbooks:ray_of_siphoning`|通过|通过|靶与施法者之间持续红色血束，分段伤害|
|铁魔法|`irons_spellbooks:teleport`|通过|通过|施法者移到靶侧，紫粒子两端出现|
|铁魔法|`irons_spellbooks:wall_of_fire`|通过|通过|三次落点，龙焰墙持续灼烧|
|传说法术书|`legendary_spellbooks:annihilation_beam`|通过|通过|绿色光束、圆环；远端延伸出画|
|传说法术书|`legendary_spellbooks:annihilation_geyser`|失败|通过|绿色地表涡旋成片升起，部分出画|
|传说法术书|`legendary_spellbooks:energy_beam`|失败|通过|升空、可见白色电束连靶、多段伤害|
|传说法术书|`legendary_spellbooks:flame_eater`|未证实|通过|默认：仅首发，未捕获可辨认的主效果；开：七次施法形成七个火柱，靶上火焰与烟雾|
|传说法术书|`legendary_spellbooks:summon_flameborn_knights`|通过|通过|战士和守卫成组出现|
|T.O / Travel Optics|`traveloptics:apex_harvest`|失败|通过|青绿色镰光|
|T.O / Travel Optics|`traveloptics:aqua_missiles`|通过|通过|蓝色水弹弹道|
|T.O / Travel Optics|`traveloptics:call_forth_the_dead_king`|失败|通过|长蓄力后闪电和亡灵王实体|
|T.O / Travel Optics|`traveloptics:descent_of_decay`|失败|通过|巨大腐化树和范围冲击，边缘出画|
|T.O / Travel Optics|`traveloptics:echo_of_the_abyss`|失败|通过|出现大型海兽，部分出画|
|T.O / Travel Optics|`traveloptics:extinction`|失败|通过|陨石直落靶心，冲击环、火花与熔坑；抬高靶位后实际伤害 64.11|
|T.O / Travel Optics|`traveloptics:galena_shatter`|失败|通过|红蓝电场|
|T.O / Travel Optics|`traveloptics:gyro_slash`|失败|通过|近身火弧、余烬、目标受击|
|T.O / Travel Optics|`traveloptics:jet_steam`|失败|通过|气泡水流，施法者上浮并获得状态|
|T.O / Travel Optics|`traveloptics:magnetron_deployment`|通过|通过|召唤磁力实体|
|T.O / Travel Optics|`traveloptics:reversal`|失败|通过|幽绿色火焰，反制无敌状态短暂出现|
|T.O / Travel Optics|`traveloptics:rift_of_the_waning_moon`|失败|通过|白色月裂与波浪，边缘出画|
|T.O / Travel Optics|`traveloptics:shear_of_the_stars`|失败|通过|紫色斩波，部分出画|
|T.O / Travel Optics|`traveloptics:skypiercer`|失败|通过|蓝色三叉戟与雷击|
|T.O / Travel Optics|`traveloptics:supernova`|失败|通过|星体坍缩爆炸形成黑洞；6 次掉血合计 95.58，未验证完整吸附期|
|风之法术书|`wind_spellbooks:iron_slash`|通过|通过|施法者突进越靶；动作过快，后段出画|

### 1.21.1 · 38 项

发行默认：通过26、失败4、未证实6、上游阻塞1、限制1。开启兼容：通过35、上游阻塞1、投影通过1、限制1。

|模组|完整 ID|默认|开启|观察（默认不同则单列）|
|---|---|---|---|---|
|Alex 洞穴法术书|`alexs_caves_spellbooks:summon_vesper`|通过|通过|红黑蝙蝠群|
|Alshanex 魔宠|`alshanex_familiars:summon_shadows`|通过|通过|成组暗影随从出现|
|Alshanex 魔宠|`alshanex_familiars:switcheroo`|失败|通过|蓝色宠物与施法者对调位置，紫色粒子|
|灾变法术书|`cataclysm_spellbooks:construct_watchers`|通过|通过|多只机械守卫出现|
|灾变法术书|`cataclysm_spellbooks:hellish_blade`|通过|通过|巨剑落下，火柱和周围火焰|
|灾变法术书|`cataclysm_spellbooks:lock_on`|通过|通过|红色锁定环绕靶|
|灾变法术书|`cataclysm_spellbooks:missile_launch`|未证实|通过|默认：仅首发，未捕获可辨认的主效果；开：复施后可见多枚导弹、尾烟及撞击|
|灾变法术书|`cataclysm_spellbooks:shutdown`|上游阻塞|上游阻塞|默认：有真实截停状态，但攻击与用物受上游阻塞；开：只展示真实截停状态与粒子；该版攻击未被拦截，重试使用物品触发上游空指针|
|灾变法术书|`cataclysm_spellbooks:thoths_witness`|通过|通过|召出巨型远古幻象|
|幽暗魔法|`darkermagic:summoned_warden`|通过|通过|从板下出土直至主体露出|
|GTBC 法术书|`gametechbcs_spellbooks:displacement`|通过|通过|紫环扩散并抬起目标|
|GTBC 法术书|`gametechbcs_spellbooks:psychic_bolt`|未证实|通过|默认：仅首发，未捕获可辨认的主效果；开：黑青粒子弹道穿过目标|
|GTBC 法术书|`gametechbcs_spellbooks:reversal`|失败|通过|施法者周围灵魂粒子、短暂反制状态；未测全部反伤量|
|地术扩展|`gtbcs_geomancy_plus:chunker`|通过|通过|大土块升起并抛出|
|地术扩展|`gtbcs_geomancy_plus:eroding_boulder`|通过|通过|目标前出现扩张冲击环与地表碎屑|
|地术扩展|`gtbcs_geomancy_plus:fissure`|通过|通过|裂隙与岩刺|
|地术扩展|`gtbcs_geomancy_plus:geo_conductor`|未证实|通过|默认：仅首发，未捕获可辨认的主效果；开：分落点出现共鸣器|
|地术扩展|`gtbcs_geomancy_plus:petrivise`|未证实|通过|默认：可见双墙，合击前结束，伤害 0；开：两侧共 40 根石柱向中心合拢后碎裂，实伤 29.52|
|地术扩展|`gtbcs_geomancy_plus:pillar_of_the_resounding_earth`|通过|通过|可见岩柱升起|
|地术扩展|`gtbcs_geomancy_plus:seismic_surf`|未证实|投影通过|默认：生成岩板和计时状态，未挂载或升空；开：客户端投影真实乘上岩板并升空；服务端假玩家禁止骑乘，未演示巡航与降落|
|地术扩展|`gtbcs_geomancy_plus:tremor_spike`|通过|通过|地刺成片升起，开启后可见复施波次|
|Hazen|`hazennstuff:dazzling_obliteration`|通过|通过|蓝白闪电和飞刃，部分出画|
|Hazen|`hazennstuff:ice_arrow`|通过|通过|白色寒雾、雪花与冰云；单独箭体未逐帧核实|
|铁魔法|`irons_spellbooks:fireball`|通过|通过|火球、爆炸与命中；另测重播和切换|
|铁魔法|`irons_spellbooks:frost_step`|通过|通过|换位，原地冰像、雪花|
|铁魔法|`irons_spellbooks:greater_heal`|通过|通过|施法前10血，施法后20血和红色粒子|
|铁魔法|`irons_spellbooks:heal`|通过|通过|心形粒子环，施法者10→20血|
|铁魔法|`irons_spellbooks:oakskin`|通过|通过|树皮碎屑环，服务端有树皮增益|
|铁魔法|`irons_spellbooks:portal`|限制|限制|传送门安全策略禁止模拟|
|铁魔法|`irons_spellbooks:ray_of_siphoning`|通过|通过|靶与施法者之间持续红色血束，分段伤害|
|铁魔法|`irons_spellbooks:teleport`|通过|通过|施法者移到靶侧，紫粒子两端出现|
|铁魔法|`irons_spellbooks:wall_of_fire`|通过|通过|三次落点，龙焰墙持续灼烧|
|传说法术书|`legendary_spellbooks:annihilation_beam`|通过|通过|绿色光束、圆环；远端延伸出画|
|传说法术书|`legendary_spellbooks:annihilation_geyser`|失败|通过|绿色地表涡旋成片升起，部分出画|
|传说法术书|`legendary_spellbooks:energy_beam`|失败|通过|升空、可见白色电束连靶、多段伤害|
|传说法术书|`legendary_spellbooks:flame_eater`|未证实|通过|默认：仅首发，未捕获可辨认的主效果；开：七次施法形成七个火柱，靶上火焰与烟雾|
|传说法术书|`legendary_spellbooks:summon_flameborn_knights`|通过|通过|战士和守卫成组出现|
|风之法术书|`wind_spellbooks:iron_slash`|通过|通过|施法者突进越靶；动作过快，后段出画|

## 生命周期对照

同版、同 smoke + wind 开兼容、同一火球 V、禁用循环、相同窗口配置和采样时序，原始单次对照保留供追溯，后续多轮数据见末节。改前指上一轮生命周期修改前的工作树，不是没有安装模组。堆是整个 JVM 已用 MiB，只有闲置、稳定后在采样前请求 GC；中途高低不代表保留量。帧为客户端渲染结束事件间隔，服务端为集成服 tick 首尾事件间隔，均为中位/P95 毫秒。隐藏窗口约 30 FPS，不能由此推断前台帧率、GPU 耗时或纯模组开销。

|MC|版本|阶段|堆 MiB|帧 ms|服 tick ms|会话/实体/有票区块/加载区块|投影/区段缓存|
|---|---|---|---:|---:|---:|---:|---:|
|1.20.1|改前|未打开|647|33.85/35.62|3.34/8.11|0/0/0/0|0/0|
|1.20.1|改前|播放|540|33.86/38.70|3.45/11.14|1/2/81/1369|2/5|
|1.20.1|改前|结束留屏|804|34.05/35.57|2.37/2.70|1/2/81/1369|2/5|
|1.20.1|改前|关闭|452|34.08/35.23|2.16/30.59|0/0/0/0|0/5|
|1.20.1|改前|再开关5轮|632|33.95/35.27|2.44/3.98|0/0/0/0|0/30|
|1.20.1|改前|稳定后|615|34.04/35.04|2.10/2.44|0/0/0/0|0/30|
|1.20.1|改后|未打开|646|34.04/35.38|3.04/3.81|0/0/0/0|0/0|
|1.20.1|改后|播放|1133|33.88/35.58|3.20/6.24|1/2/81/1369|2/5|
|1.20.1|改后|结束留屏|922|34.00/35.39|2.27/2.79|0/0/0/0|2/5|
|1.20.1|改后|关闭|985|33.77/35.45|2.12/2.36|0/0/0/0|0/0|
|1.20.1|改后|再开关5轮|470|33.98/35.42|2.52/5.49|0/0/0/0|0/0|
|1.20.1|改后|稳定后|620|34.07/35.20|2.33/2.83|0/0/0/0|0/0|
|1.21.1|改前|未打开|416|34.08/35.37|1.38/1.84|0/0/0/0|0/0|
|1.21.1|改前|播放|610|34.14/36.05|2.06/4.83|1/2/81/1225|2/5|
|1.21.1|改前|结束留屏|726|34.08/36.36|1.69/3.83|1/2/81/1225|2/5|
|1.21.1|改前|关闭|569|33.61/35.52|1.46/49.03|0/0/0/0|0/5|
|1.21.1|改前|再开关5轮|477|34.11/35.62|1.80/4.88|0/0/0/0|0/30|
|1.21.1|改前|稳定后|439|33.94/35.35|1.37/1.76|0/0/0/0|0/30|
|1.21.1|改后|未打开|417|34.07/37.08|1.78/4.02|0/0/0/0|0/0|
|1.21.1|改后|播放|616|34.07/39.21|3.54/11.57|1/2/81/1225|2/5|
|1.21.1|改后|结束留屏|603|34.10/35.46|1.48/4.36|0/0/0/0|2/5|
|1.21.1|改后|关闭|623|33.98/35.31|1.37/1.67|0/0/0/0|0/0|
|1.21.1|改后|再开关5轮|620|34.00/35.35|1.76/3.66|0/0/0/0|0/0|
|1.21.1|改后|稳定后|428|34.08/35.21|1.32/1.67|0/0/0/0|0/0|

有票区块为 `DistanceManager.tickets` 键数，不是票数；强加载集合始终为空。缓存是 Ponder 世界区段缓存项，不代表显存。未打开时不建台、不预建模拟玩家，空会话 tick 快速返回；全局事件订阅、注册表与维度仍存在。静帧留屏时服务器仅保留重播参数，停止模拟和投影同步；客户端保留可旋转场景和最终渲染对象，不继续场景 tick。结束等待普通 20 tick、出土 90 tick 尾帧；长施法/复施上限 400 tick，超时标失败。默认循环会再开新一轮。

关闭、切换、登出、换维度、停服与异常有清理路径；区块票由假玩家移除后原版卸载，非立即同步回收。客户端按场景键逐层失效，清除跟踪和实体，不清其他 Ponder 场景。未单独压测异常退出、远程网络中断、跨世界、专服多人、长时间运行、第三方自建监听器/任务和场外修改；没有逐包网络统计或堆支配树。

## 同场景预热与释放复测

独立 JVM，种子 0 的新平坦世界，smoke + wind、开启兼容、5 级火球、关自动循环、未加速、隐藏窗口约 30 FPS。每次先按上表的 6 阶段采一遍，再在同一世界做完整开关循环，每轮 180 客户端 tick；第 0 轮另列作预热。每个播放窗口约 66 个服务端 tick，以服务端 Pre→Post 时长排序取索引 floor(0.95N)，窗口含启动、加载和施法。整轮不是单个模组方法自耗时。

|批次|首播 P95 (ms)|第 0 轮|后续各轮 P95 (ms)|后续轮中位|后续帧 P95 中位 (ms)|
|---|---:|---:|---|---:|---:|
|warmA21|9.02|5.12|4.41、62.79、3.44、136.69、8.52、4.89|6.71|36.99|
|warmB21|4.93|2.25|3.17、3.50、3.71、2.69、2.56、2.48|2.93|35.34|
|warmD21|4.17|2.67|2.22、2.16、2.62、2.47、2.06|2.22|35.29|
|warmD20|9.61|3.59|3.80|3.80|35.15|

A/B 为本轮改动前的 NeoForge，D 为本轮靶子生命周期修复后，尾号 20/21 分别为 Forge/NeoForge。上一轮 4.83→11.57 ms 是两次首播；本轮没有上一轮最初代码的同条件预热样本，不能换算净回归比例。A 同时出现关屏后服务端 P95 218/419 ms、帧 P95 386/1068 ms 的全局卡顿；这些离群值保留。B 同流程无同量级尖峰。另两次只完成原六阶段的 C 组保留首播结果：NeoForge 6.74 ms，Forge 19.69 ms。

|最终批次|阶段|堆 MiB|帧中位/P95 ms|服 tick 中位/P95 ms|会话/实体/有票区块/已加载区块|投影/缓存/重播|
|---|---|---:|---|---|---|---|
|warmD21|idle|411|33.80/35.69|1.45/2.14|0/0/0/0|0/0/0|
|warmD21|playing|608|34.05/35.70|2.20/4.17|1/2/81/1225|2/5/1|
|warmD21|finished|399|34.07/35.80|1.66/7.57|0/0/0/0|2/5/1|
|warmD21|closed|421|33.88/35.16|1.39/1.84|0/0/0/0|0/0/0|
|warmD21|cycles|573|34.00/35.79|1.77/4.29|0/0/0/0|0/0/0|
|warmD21|settled|434|34.01/35.31|1.47/1.77|0/0/0/0|0/0/0|
|warmD21|beforeDisconnect|467|33.99/35.36|1.48/2.62|1/2/81/1225|2/5/1|
|warmD20|idle|652|33.91/35.35|3.26/4.20|0/0/0/0|0/0/0|
|warmD20|playing|1139|33.88/36.08|3.64/9.61|1/2/81/1369|2/5/1|
|warmD20|finished|918|33.99/35.18|2.22/4.52|0/0/0/0|2/5/1|
|warmD20|closed|980|34.12/35.13|1.98/2.42|0/0/0/0|0/0/0|
|warmD20|cycles|1025|33.98/48.66|4.15/39.51|0/0/0/0|0/0/0|
|warmD20|settled|616|34.11/35.14|2.47/3.54|0/0/0/0|0/0/0|
|warmD20|beforeDisconnect|1154|34.22/35.10|2.26/3.49|1/2/81/1369|2/5/1|

播放结束保留客户端静帧 2 实体、5 缓存和服务器 1 条重播参数；关闭及 5 轮开关后均为 0。每组最后重新播放中主动断开集成服，断开返回后再次读取客户端 active=false、投影 0、缓存 0，服务端会话和重播表均 0；这时预览世界已卸载，不再读区块票。未打开、结束和关屏计数取自存活的预览世界；强加载集合为 0。堆是整个 JVM 的瞬时占用，settled 阶段请求过 GC，非专属常驻内存。

复测入口：开发客户端在已配置隔离世界与自动化测试的情况下增加 `-PcompatPerf=true -PcompatWarmRounds=5`。计时和日志位于测试源集，未启用该模式时不运行。
