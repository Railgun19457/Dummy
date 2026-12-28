# Dummy

语言 / Language: 简体中文 | [English](README.en_US.md)

![:Dummy](https://count.getloli.com/@railgun19457_Dummy?name=railgun19457_Dummy&theme=minecraft&padding=6&offset=0&align=top&scale=1&pixelated=1&darkmode=auto)

Dummy 是一个面向高版本 Paper 服务端的假人插件，通过服务端真实假玩家实体提供背包、装备、经验、动作、皮肤、持久化和区块加载能力。

## 功能特性

- 基于 Paper + NMS 创建真实 `ServerPlayer` 假人
- 支持召唤、移除、列表、重载和传送管理
- 支持右键假人打开 GUI，管理背包、装备栏和副手栏
- 支持假人配置：无敌、碰撞、物理、刷怪、区块加载、加载半径、Tab 显示和名字格式
- 支持默认继承召唤者皮肤，并可按正版玩家名拉取皮肤
- 支持皮肤缓存，减少重复请求 Mojang API
- 支持假人背包、装备、副手、经验、皮肤、配置和位置持久化
- 支持移除后保留假人数据，同名重新召唤可恢复已保存资料
- 支持按假人自身视距加载周围区块（半径 `0`-`32` 可配），用于红石和实体挂机场景；关闭时只保留假人所在区块
- 支持 `zh_CN` 和 `en_US` 双语消息
- 支持 `/dummy` 和 `/dm` 命令别名

## 支持列表

| 项目 | 支持范围 |
| --- | --- |
| Java | 21+ |
| 服务端 | Paper |
| 已验证 Paper 版本 | 1.21.11、26.1.2、26.2、26.3 |
| 签名已核对 Paper 版本 | 26.4 / 26.4.1（与 26.3 签名一致，复用同一兼容层） |

## 安装

1. 从 Release 下载插件 Jar（或本地构建）。
2. 放入 Paper 服务端的 `plugins` 目录。
3. 启动服务端，首次启动会自动生成配置文件：
   - `plugins/Dummy/config.yml`
   - `plugins/Dummy/lang/zh_CN.yml`
   - `plugins/Dummy/lang/en_US.yml`
   - `plugins/Dummy/dummies.db`
   - `plugins/Dummy/skins.yml`

## 命令

| 命令 | 说明 | 权限节点 |
| --- | --- | --- |
| `/dummy` | 显示插件帮助信息 | `dummy.command` |
| `/dm` | `/dummy` 的别名 | `dummy.command` |
| `/dummy spawn <name> [count]` | 在当前位置召唤单个或批量假人（自动命名为 `<name>_1`、`<name>_2`...，单次最多 `50` 个）；控制台执行时在主世界出生点召唤 | `dummy.command.spawn` |
| `/dummy remove <name>` | 移除指定假人 | `dummy.command.remove` |
| `/dummy remove all` | 移除自己可管理的全部假人 | `dummy.command.remove` |
| `/dummy delete <name>` | 移除假人并删除保存数据 | `dummy.command.delete` |
| `/dummy list` | 查看当前假人列表 | `dummy.command.list` |
| `/dummy reload` | 重载配置和语言文件 | `dummy.command.reload` |
| `/dummy config <name> [key] [value]` | 打开配置 GUI 或修改假人配置 | `dummy.command.config` |
| `/dummy skin <name> set <playerName>` | 使用指定正版玩家皮肤 | `dummy.command.skin` |
| `/dummy skin <name> clear` | 清除假人皮肤 | `dummy.command.skin` |
| `/dummy exp <name> <amount\|all>` |将假人经验转移给执行命令的玩家 | `dummy.command.exp` |
| `/dummy inv <name>` | 打开假人背包、装备栏和副手栏 | `dummy.command.inv` |
| `/dummy tpto <name>` | 将玩家传送到假人处 | `dummy.command.tpto` |
| `/dummy tphere <name>` | 将假人传送到玩家当前位置 | `dummy.command.tphere` |
| `/dummy tps <name>` | 交换玩家和假人的位置 | `dummy.command.tps` |
| `/dummy actions <name>` | 查看假人当前正在执行的重复动作 | `dummy.command.actions` |
| `/dummy actions <name> <action> ...` | 控制假人执行动作 | `dummy.command.actions` |

## 动作

可用动作：

- `attack` 攻击当前锁定目标；没有锁定目标时攻击视线指向的可见实体，并受距离、冷却和视线遮挡限制；可用 `actions.attack.auto-target-nearest-visible` 开启最近可见实体 fallback
- `chat <message>` 发送聊天消息
- `clean [all|物品ID]` 清空并朝前方丢出假人主背包（0-35 格）内全部或指定物品，不丢弃装备和副手，支持 `repeat`
- `command <command>` 以假人身份执行命令
- `craft <产物物品ID> [amount|all] [drop]` 使用主背包材料合成指定物品；3×3 配方要求假人视线或 5 格内有工作台，支持 `drop` 与 `repeat`
- `drop` 丢弃当前物品
- `hold <0-8>` 切换快捷栏槽位
- `jump` 跳跃
- `look direction <east|west|north|south>` 朝向固定方向
- `look entity [player [玩家名]|monster]` 看向实体目标；不指定类型时默认最近可见实体，`player` 不指定玩家名时默认最近可见玩家，`monster` 为最近可见敌对生物
- `look angle <yaw|~> <pitch|~>` 转向指定角度，`~` 表示保持当前 yaw 或 pitch，重复执行实体追踪时会平滑转向并忽略被方块遮挡的目标
- `lookat <x> <y> <z>` 看向指定方块坐标，支持 `~`、`~1`、`~-1`
- `mine` 挖掘视线内方块
- `mount` 骑乘或离开附近可骑乘实体
- `move [speed|slow|walk|sprint]` 朝当前视线方向移动，速度范围为 `0` 到正常疾跑速度，默认正常行走速度，速度/缓慢药水会额外叠加
- `place` 使用手持方块对视线内目标方块进行放置；优先主手，主手没有可放置方块时使用副手，不交换双手物品
- `sneak [toggle|on|off]` 切换潜行状态
- `sorting <物品ID|other>:<east|west|north|south|up|down> ...` 按规则将假人主背包内不同物品朝指定方向丢出，支持 `repeat` 自动分拣
- `stonecutting <产物物品ID> [amount|all] [drop]` 在假人视线或 5 格内有切石机时批量切石，支持 `drop` 与 `repeat`
- `swap` 交换主手和副手物品
- `trade list` 查看假人视线指向或 5 格内最近村民/流浪商人的全部交易项及序号（1-based）
- `trade [序号] [物品ID] [amount|all] [drop]` 参考 Carpet Org Addition 的交易习惯：序号从 `1` 开始，与视线指向或 5 格内最近的可见村民/流浪商人交易（默认序号 `1`、次数 `1`）；可指定物品 ID（如 `emerald`、`minecraft:enchanted_book`）锁定交易产物种类，带序号时还会校验产物是否一致；带 `drop` 时直接将交易产物朝前方丢出（方便漏斗/水流收集），支持 `repeat` 自动交易
- `use` 按主手、副手顺序使用物品；每只手先尝试右键视线内 5 格范围的目标方块，再尝试普通物品使用，主手均未处理时才尝试副手。支持副手放置、斧头去皮、铲土、锄地和持续使用物品；方块交互被拒绝时不会改用另一只手绕过限制
- `stop [action]` 停止全部动作或指定动作

### 动作示例

```text
/dummy actions bot attack
/dummy actions bot attack repeat interval:20
/dummy actions bot attack repeat interval:20 duration:1200
/dummy actions bot use
/dummy actions bot use repeat interval:20
/dummy actions bot trade list
/dummy actions bot trade 1
/dummy actions bot trade 1 all drop
/dummy actions bot trade emerald all drop
/dummy actions bot trade 1 emerald repeat interval:20
/dummy actions bot trade 1 drop repeat interval:20
/dummy actions bot place
/dummy actions bot place repeat interval:20
/dummy actions bot look entity player repeat interval:1
/dummy actions bot lookat ~ ~ ~5
/dummy actions bot move repeat
/dummy actions bot move sprint repeat duration:100
/dummy actions bot jump repeat
/dummy actions bot
/dummy actions bot stop
/dummy actions bot stop attack
```

动作模式说明：

- 未指定模式时执行一次。
- `repeat interval:<ticks> duration:<ticks>` 表示重复执行，`interval:` 和 `duration:` 均可省略。
- 省略 `interval:` 时使用动作默认周期，例如 `move repeat` 为持续行走，`jump repeat` 为正常连续跳跃。
- `jump` 的循环周期最短为一次完整跳跃所需的正常周期。
- 重复动作默认会在假人死亡、移除、退出时暂停，并在同 UUID 假人重新出现后继续，可通过 `actions.preserve-on-lifecycle` 关闭。

## 权限

| 权限节点 | 说明 | 默认 |
| --- | --- | --- |
| `dummy.command` | 允许使用基础命令 | 所有玩家 |
| `dummy.command.manage-all` | 允许管理其他玩家召唤的假人 | OP |
| `dummy.command.spawn` | 允许召唤假人 | 所有玩家 |
| `dummy.command.remove` | 允许移除单个假人 | 所有玩家 |
| `dummy.command.delete` | 允许移除假人并删除保存数据 | 所有玩家 |
| `dummy.command.list` | 允许查看假人列表 | 所有玩家 |
| `dummy.command.reload` | 允许重载配置 | OP |
| `dummy.command.config` | 允许修改假人配置 | 所有玩家 |
| `dummy.command.skin` | 允许修改假人皮肤 | 所有玩家 |
| `dummy.command.exp` | 允许转移假人经验 | 所有玩家 |
| `dummy.command.inv` | 允许打开假人背包 | 所有玩家 |
| `dummy.command.tpto` | 允许传送到假人 | 所有玩家 |
| `dummy.command.tphere` | 允许将假人传送到当前位置 | 所有玩家 |
| `dummy.command.tps` | 允许交换位置 | 所有玩家 |
| `dummy.command.actions` | 允许控制假人动作 | 所有玩家 |

普通玩家默认只能在列表、补全、配置、背包、传送、经验、动作、移除和删除命令中操作自己召唤的假人。拥有 `dummy.command.manage-all` 的玩家可操作全部假人；`/dummy remove all` 会移除当前玩家可管理的全部假人。

## 配置概览

`config.yml` 主要分区：

- `language`：语言文件，内置 `zh_CN`、`en_US`
- `defaults`：新建假人的默认配置
- `limits`：全服假人数量上限、单玩家假人数量上限和假人加载半径上限，`-1` 表示无限制（加载半径上限的 `-1` 表示跟随世界 `simulation-distance`）
- `storage`：启动恢复和移除后保留数据
- `inventory`：假人移除或插件关闭时是否掉落背包、装备和副手物品
- `commands`：假人创建前后由控制台执行的命令
- `death`：假人死亡后是否自动重新召唤
- `actions`：动作系统配置，例如生命周期保留动作、攻击 fallback 和骑乘搜索范围

可通过命令修改的假人配置项（默认值为新建假人的默认配置）：

| 配置项 | 默认 | 说明 |
| --- | --- | --- |
| `invulnerable` | `false` | 是否无敌 |
| `collision` | `true` | 是否与其它实体碰撞、互相推挤 |
| `physics` | `true` | 是否启用地心引力与方块碰撞；关闭后假人不会下落，可以穿墙 |
| `spawning` | `false` | 是否作为刷怪上下文玩家；关闭后假人周围不会因为它的存在而刷怪 |
| `chunk-loader` | `true` | 是否按 `chunk-radius` 加载并 tick 假人周围区块 |
| `chunk-radius` | `0` | 加载半径（区块，`0`-`32`）；实际覆盖范围为 `(2r+1)×(2r+1)` 区块，例如 `4` 覆盖 `9×9`。`0` 只加载假人所在区块，半径 ≥1 才有随机刻（作物、火焰蔓延）。上限由 `limits.max-chunk-radius` 决定 |
| `show-in-tab` | `false` | 是否显示在 Tab 列表 |
| `name-format` | `%name%` | 假人显示名格式，支持 `%name%` |

命令用法：`/dummy config <name> <key> [value]`；`chunk-radius` 取值 `0`-上限，其余为 `true`/`false`。GUI 中「加载范围」左键 +1、右键 -1，在 `0`-上限之间循环，显示的是区块范围（如 `9×9 区块`）。

`limits.max-chunk-radius`：假人加载半径上限，默认 `-1` 表示跟随各世界的 `simulation-distance`（即服务器自身的区块加载半径）；填具体数值则固定上限，但仍会被收敛到 API 硬上限 `32`。超出上限时命令会直接拒绝并提示当前上限，而不是静默收敛。

配置项之间相互独立：关闭 `chunk-loader` 时 `chunk-radius` 不生效（等价于 `0`，即只保留假人所在区块）。

### 刷怪语义

假人是服务端真实 `ServerPlayer`，默认会被服务端当作“刷怪上下文玩家”，使其 128 格内的区块成为刷怪候选区。`spawning: false`（默认）通过取消假人的 `PlayerNaturallySpawnCreaturesEvent` 把它从该判定中剔除：

- 假人周围不会再因为它而刷怪，也不再计入附近的刷怪上限统计；
- 真实玩家走到附近时，其自身的刷怪判定不受影响；
- 刷怪笼、繁殖、刷怪蛋、结构生成等其它来源不会被拦截（`spawning: true` 则完全保持服务端默认行为）；
- 实现上是每 tick 一次的哈希查表，不遍历实体、不拦截刷怪结果。

### 区块加载语义

假人是服务端的真实 `ServerPlayer`，服务端的玩家区块加载器本来就会按其**自身视距**加载并 tick 周围区块。Dummy 不再逐区块挂插件票据，而是直接设置假人自身的视距：

| 设置 | 效果 |
| --- | --- |
| `chunk-loader: true` + `chunk-radius: n` | tick 范围 = 以假人所在区块为中心、边长 `(2n+1)` 的正方形（`n=4` 时 `9×9`）；加载范围再向外扩 1 圈（API 视距下限为 2） |
| `chunk-loader: false` | 按 `n = 0` 处理：只 tick 假人所在区块 |
| 发包距离 | 固定为 2：假人不接收有效数据包，压到最小可省下区块包的构造开销 |

需要注意：

- `chunk-radius: 0` 时只有假人所在区块会 tick，**不会**发生随机刻（作物生长、火焰蔓延、冰雪），需要随机刻请使用半径 ≥1。
- 关闭 `chunk-loader` 并不会让假人"完全不加载区块"——假人必须存在于某个已加载的区块中，该区块及最小加载范围仍会保留。
- 半径只影响该假人自己，不会改变世界 `simulation-distance` 或真实玩家的视距。

创建前后命令支持的占位符：

- `%dummy%`：假人名称
- `%uuid%`：假人 UUID
- `%creator%`：创建者名称
- `%creator_uuid%`：创建者 UUID
- `%world%`：召唤世界
- `%x%`：召唤 X 坐标
- `%y%`：召唤 Y 坐标
- `%z%`：召唤 Z 坐标

## 数据文件

- `dummies.db`：SQLite 数据库，保存当前假人和已移除假人的数据；启用 WAL 模式，物品以 Bukkit 序列化的 BLOB 存储
- `skins.yml`：保存通过玩家名拉取到的皮肤缓存
- `lang/zh_CN.yml`：中文消息文件
- `lang/en_US.yml`：英文消息文件

升级提示：从 0.3.x 升级时，首次启动会自动把旧 `dummies.yml` 迁移到 `dummies.db`（仅在数据库为空时执行），并把原文件重命名为 `dummies.yml.bak`。可通过 `storage.migrate-from-yml` 关闭迁移。

## 本地构建

需要 JDK 21 或更高版本，请使用仓库自带的 Gradle Wrapper（已固定为 9.8.1；paperweight 2.0.0-SNAPSHOT 要求 Gradle 9.7.1 以上）：

```bash
./gradlew clean build
```

Windows 下使用：

```bat
gradlew.bat clean build
```

构建产物位于：

- `build/libs/Dummy-<version>.jar`
