# 更新日志

## 0.5.4 - 2026-11-29

### 兼容性

- 适配 Paper 26.3：新增 `Paper263NmsCompatibility`，通过反射构造 26.3 的 6 参数 `ServerboundAcceptTeleportationPacket` record；兼容层探测改为按实际类签名能力匹配，保持单 Jar 兼容 Paper 1.21.11 / 26.1.2 / 26.2 / 26.3。
- 修复 Paper 26.3 中 `handleAcceptTeleportPacket` 新增位移校验与假人空 `tick()` 冲突的问题：在确认传送前后调用 `resetPosition()` 并过滤已移除实体，避免长距离传送误触发 `moved too quickly` 或回弹。
- 更新中英文 README 已验证 Paper 版本列表，补充 `26.3`。

## 0.5.3 - 2026-11-10

### 新增

- `place` 支持副手方块：优先使用主手，主手没有可放置方块时使用副手，无需交换双手物品。
- `use` 按原版优先级尝试主手和副手，每只手先进行方块交互、再进行普通物品使用；主手未处理时才尝试副手，成功或方块交互被拒绝时立即停止，避免重复执行或绕过保护。
- 挥手动画与物品消耗使用实际操作的手，副手物品变化同样会标记为待保存；更新中英文说明和无可放置方块提示。

## 0.5.2 - 2026-11-10

### 修复

- 修复 `use` 动作未触发目标方块右键交互、导致假人无法用斧头给原木去皮的问题；现在会对视线内 5 格范围的方块调用原版交互逻辑，同时支持铲土、锄地等操作，并保留原有持续使用物品的行为。重复执行时不会重新开始已在进行的物品使用，成功交互后的物品消耗与工具耐久会标记为待保存。

## 0.5.1 - 2026-10-27

### 修复

- 修复 `spawning: false` 的假人周围仍会刷出幻翼的问题。服务端的幻翼生成器不看区块刷怪数据，而是按玩家的“未睡觉天数”（`Stats.TIME_SINCE_REST`）判定，假人只要在 tick 该计时就会增长，因此原先仅取消 `PlayerNaturallySpawnCreaturesEvent` 无法覆盖这条路径。现在同时取消假人的 `PhantomPreSpawnEvent`，让两条以玩家为判据的刷怪路径都被拦截；真实玩家的刷怪与其它刷怪来源不受影响。

## 0.5.0 - 2026-10-24

> **升级须知（破坏性变更）**：假人配置项已重新整理，`ghost`（幽灵模式）被移除，改为 `invulnerable` / `collision` / `physics` / `chunk-loader` 四个独立开关；新增 `spawning`（默认关闭）与 `chunk-radius`（默认 `0`）。
> - 旧 `dummies.db` 会自动迁移：新增 `physics`、`spawning`、`chunk_radius` 三列，并把 `ghost = 1` 的行展开为原来的幽灵语义，无需手动操作。
> - 旧 `config.yml` 中的 `defaults.ghost: true` 仍会被识别并展开，但建议改用新键。
> - **既有假人的 `chunk-radius` 迁移后为 `0`**（只加载假人所在区块）。依赖假人挂机跑机器的存档请用 `/dummy config <name> chunk-radius <半径>` 或 GUI 调大，示例：`4` 覆盖 `9×9` 区块。
> - 建议删除 `plugins/Dummy/lang/*.yml` 让插件重新生成，否则新增配置项的 GUI 文案会显示为原始键名（如 `gui.physics`）。

### 新增

- 新增 `limits.max-chunk-radius`：假人加载半径上限（区块）。默认 `-1` 表示跟随各世界 `simulation-distance`，即与服务器自身的区块加载半径一致；填具体数值可固定上限，超出时会被收敛到 API 硬上限 `32`。命令超出上限时直接拒绝并提示当前上限。
- `/dummy spawn <name>` 支持控制台执行：控制台没有所在位置，会在主世界（首个加载的世界）出生点召唤假人，便于不登录客户端时测试。玩家执行时行为不变；`error.player-only-current-location` 消息随之移除。
- 配置 GUI 的加载半径项改为显示实际覆盖的区块范围（如 `加载范围：9×9 区块`），并在说明中标注当前上限，比只显示半径数值更直观。

### 变更

- 区块加载改用假人自身的 per-player 视距实现：删除逐区块 `addPluginChunkTicket`（每个假人最多 441 个票据）与每 20 tick 的票据刷新任务，改为 `setSimulationDistance` / `setViewDistance` / `setSendViewDistance` 一次设置，由服务端玩家区块加载器随假人移动自动跟随。
- 发包距离固定为 2，减少假人侧区块包的构造开销；`chunk-loader` 关闭时视距按 `0` 处理，只保留假人所在区块。
- 假人配置重新整理为 6 个独立开关 + 2 个界面项：`invulnerable`（无敌）、`collision`（碰撞）、`physics`（物理）、`spawning`（刷怪）、`chunk-loader`（区块加载）、`chunk-radius`（加载半径）、`show-in-tab`、`name-format`。
- 移除 `ghost`（幽灵模式）：原语义拆为 `invulnerable` + `collision` + `physics` + `chunk-loader` 四个显式开关组合。升级时 `dummies.db` 会自动把 `ghost = 1` 的行展开为这四项，并新增 `physics`、`spawning`、`chunk_radius` 三列，无需手动迁移。
- 新增 `spawning` 配置项并默认关闭：通过取消假人的 `PlayerNaturallySpawnCreaturesEvent`，让假人不再作为天然刷怪的“上下文玩家”。假人周围不会因为它的存在而刷怪，也不再计入附近刷怪上限；真实玩家、刷怪笼、繁殖与刷怪蛋等来源不受影响。
- 新增 `chunk-radius` 配置项（`0`-`32`，默认 `0`）：`0` 表示只加载假人所在区块，数值越大范围越大；`chunk-loader` 关闭时该项不生效。GUI 与命令均可调整。
- 「配置 GUI」重排：`10` 背包、`11` 无敌、`12` 碰撞、`13` 物理、`14` 刷怪、`15` 区块加载、`16` 加载半径（左键 +1 / 右键 -1 循环 `0`-`32`）、`22` 显示在 Tab。
- 布尔配置项在 GUI 中改为显示「开 / 关」。

### 修复

- 修复假人通过经验修补和经验球获得经验后未标记 dirty、导致周期自动保存无法落盘的问题。
- `DummyManager.save()` 不再是无操作的空方法，改为标记所有在线假人为 dirty。

### 文档与构建

- README 补充完整配置项表格、取值范围与相互依赖说明；修正数据文件仍写 `dummies.yml` 的错误（改为 SQLite `dummies.db` 并补充迁移说明）。
- 补充 Gradle Wrapper（固定 9.8.1），构建方式改为 `./gradlew clean build`；paperweight 2.0.0-SNAPSHOT 要求 Gradle 9.7.1 以上。
- 删除未被引用、只会打进 Jar 的 `messages.yml`。

## 0.4.2 - 2026-08-16

### 修复

- 修复假人无法乘坐矿车、船等非生物载具的问题。
- 修复假人无法将矿车和船作为 `look` / `attack` 目标的问题。
- 修复插件重载或重启后重复动作丢失的问题。
- 修复插件重载或重启后假人乘坐状态丢失的问题；载具恢复会按 UUID 最多重试 100 tick。
- 修复 `/dm remove` 移除正在乘坐载具的假人时，载具被一并删除的问题。

### 持久化与兼容性

- 重复动作的命令参数（动作、参数、间隔和持续时间）会随假人数据保存，并在启动时自动恢复。
- 保存假人当前载具的 UUID，并在载具重新加载后恢复乘客关系。
- `DummyStorage` 自动迁移已有 SQLite 数据库，为旧数据添加 `vehicle_uuid` 和 `active_actions` 列，无需手动执行迁移脚本。
- 载具在销毁假人前会被标记为持久实体并解除乘客关系，避免 `PlayerList.remove` / `discard` 的清理流程级联删除矿车或船。

## 0.4.1 - 2026-08-16

### 修复

- 修复玩家上线后假人间歇性不可见的问题。

### 变更

- 皮肤切换改用 Paper `PlayerProfile` API（`Player.setPlayerProfile`），由 Paper 原子广播 `ClientboundPlayerInfoUpdatePacket`，不再手动重建实体追踪。
- 玩家上线时只同步 PlayerInfo 的 listed 标志（`updateListed`），实体显示交由 vanilla `ChunkMap` 自动处理。
- 移除手动实体追踪状态机及其兼容性 fallback，简化假人的上线和换肤同步流程。

## 0.4.0 - 2026-08-15

### 新增

- 持久化后端从 `dummies.yml` 切换到 SQLite，数据库位于 `plugins/Dummy/dummies.db`。
- SQLite 启用 WAL 模式；`ItemStack[]` 使用 Bukkit 序列化后保存为 BLOB，以兼容跨版本数据。
- 首次启动时自动将旧 `dummies.yml` 迁移到 SQLite，并将原文件重命名为 `dummies.yml.bak`。
- 引入 dirty 标记和周期性异步保存，默认每 600 tick（30 秒）保存一次。

### 优化

- 使用单行 upsert 替代全量重写，减少高频写盘造成的主线程卡顿。
- `mine repeat`、`place repeat` 和 `move repeat` 不再在每个 tick 阻塞主线程写盘。
- 动作和 GUI 操作改为标记数据变更，由统一的异步保存流程处理。
- `DummyManager.shutdown` 和 `/dummy reload` 会先同步 `flushNow`，确保关机和重载前数据落盘。

### 修复

- 修复假人被 `/kick` 或 NMS 强制断开时未按 `storage.keep-removed-data` 保存数据，导致同名假人重新召唤后背包、装备和经验无法恢复的问题。

## 0.3.1 - 2026-06-05

### 修复

- 修复 AstrBotAdapter 代理模式误选 Dummy 假人为 `astrbot:proxy` 插件消息载体时，后端认证、心跳和上报信道可能中断的问题。
- Dummy 假连接现在会将 `astrbot:proxy` 插件消息转交给真实在线玩家连接，避免假连接吞掉代理通信数据。

## 0.3.0 - 2026-05-22

### 变更

- 重构假人皮肤的获取、缓存和持久化，保存 signed textures、模型部件及获取时间。
- 根据真实皮肤数据和玩家客户端的皮肤部件设置控制披风显示。
- 使用 Paper/NMS 实体追踪器刷新假人，修复首次生成或换肤后客户端不可见的问题。

## 0.2.9 - 2026-05-22

### 新增

- 新增 `/dummy delete <name>`，移除假人的同时删除同名保存数据。
- `/dummy actions <name>` 现在会显示假人当前正在执行的重复动作列表。

### 变更

- 移除 `once` 动作模式；未指定 `repeat` 时默认执行一次。

## 0.2.8 - 2026-05-21

### 新增

- 重组 `look` 动作为 `direction` / `entity` / `angle` 三类参数，支持固定方向、角度 `~` 和实体分类追踪。
- `look entity` 支持玩家、指定玩家、敌对生物和默认实体目标，并在重复执行时平滑转向。
- 新增视线遮挡检测和目标锁定；`attack` 会优先攻击锁定目标，并校验距离、冷却和视线。
- 新增 `actions.attack.auto-target-nearest-visible` 配置项，默认关闭 `attack` 自动选择最近可见实体的 fallback。

## 0.2.7 - 2026-05-20

### 变更

- 移除独立的 `sprint` 动作；`move` 现在通过 `slow` / `walk` / `sprint` 或数值参数控制移动速度，并限制在正常疾跑速度以内。
- 重构重复动作参数为 `repeat interval:<ticks> duration:<ticks>`；省略时使用动作默认周期，`jump` 循环限制为完整跳跃周期。
- 优化假人管理权限：普通玩家只能管理自己召唤的假人，`dummy.command.manage-all` 可管理全部假人。
- `/dummy remove all` 改为移除当前玩家可管理的全部假人，不再使用独立的 `dummy.command.remove-all` 权限节点。

### 修复

- 修复切换 Tab 显示、换肤和重新进入服务器时假人可能不可见的问题，改用 packet-only 的 PlayerInfo、listed 和实体同步状态机。
- 延后玩家加入后的假人同步，减少客户端登录阶段丢弃实体包导致首次进服不可见的问题。

## 0.2.6 - 2026-05-19

### 变更

- 移除 `/dummy revive` 原地复活逻辑；假人死亡后改为按配置在重生点重新召唤。

### 修复

- 修复假人背包中使用 shift 快捷移动物品时可能无法正确移动的问题。
- 修复假人换肤后客户端可能需要重新进入服务器才显示新皮肤的问题。

## 0.2.5 - 2026-05-18

### 新增

- 新增 `actions.preserve-on-lifecycle` 配置项，默认启用。
- 默认保留假人死亡、移除和退出等生命周期中的重复动作，并在同 UUID 假人重新出现后继续执行。
- 新增 `place` 动作，假人可使用主手方块对视线内目标方块进行放置。
- `/dummy config <name>` 现在会直接打开与右键假人一致的配置 GUI。

### 变更

- `skin` 指令子命令调整为 `set` / `clear`；`set` 支持补全在线玩家名和不在线的正版玩家名。

## 0.2.4 - 2026-05-18

### 修复

- 修复假人死亡后仍保留在普通操作补全中，导致 `revive` 命令可能误报成功的问题。
- 修复关闭 Tab 显示的假人在玩家重新进入后可能不可见的问题。

### 变更

- 假人移除时会广播玩家离开提示。

## 0.2.3 - 2026-05-18

### 修复

- 修复假人拾取经验球时，带经验修补的装备可能无法正常修复的问题。
- 假人经验修补后会同步保存数据，避免重启或移除后装备耐久回退。

## 0.2.2 - 2026-05-18

### 新增

- 接入 ProxyTab 通用虚拟玩家协议 `proxytab:virtual_players`，让启用 Tab 显示的假人可由代理端统一格式化、排序和分组。

### 变更

- Tab 显隐改为使用 Paper `listPlayer` / `unlistPlayer` API，减少手动 NMS PlayerInfo 包带来的状态不一致。

### 修复

- 修复玩家重新进入服务器后，已关闭 Tab 显示的假人仍出现在 Tab 列表的问题。
- 修复假人刷新皮肤时可能重新强制显示在 Tab 列表的问题。

## 0.2.1 - 2026-05-15

### 新增

- 新增独立权限节点 `dummy.command.remove-all`，用于控制 `/dummy remove all`。

### 变更

- 调整默认权限：普通命令默认所有玩家可用，`reload` 和 `remove all` 仍默认 OP。
- 将中英文 README 的支持版本、命令和权限说明改为表格形式。

## 0.2.0 - 2026-05-15

### 兼容性

- 兼容 Paper 26.1.2 的 `ClientboundSetEntityMotionPacket` record accessor。
- 修复 Paper 26.1.2 下假人连接监听器未完全替换导致的重力异常。
- 修复 Paper 26.1.2 下假人受击后速度被服务端恢复覆盖，导致击退不生效的问题。

### 变更

- 改进假人移除流程，显式移除实体、Tab 列表项并关闭 fake connection。
- 为 fake channel / connection 增加关闭状态，避免移除后仍被视为连接中。
- 忽略 IDE 和 Java 输出目录 `bin/`。

## 0.1.0-SNAPSHOT - 2026-05-15

### 初始功能

- 实现基于 Paper + NMS `ServerPlayer` 的假人创建、移除、列表、复活和传送。
- 实现背包、装备、副手、经验、皮肤、动作、持久化、GUI 和区块加载。
- 提供 `zh_CN` / `en_US` 双语消息和中英文 README。
