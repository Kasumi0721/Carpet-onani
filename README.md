# Carpet OnaniAddon

[中文](#中文) | [English](#english)

---

## 中文

Carpet OnaniAddon 是一个基于 [Fabric Carpet](https://github.com/gnembon/fabric-carpet) 的服务端附加组件，提供按玩家隐藏盔甲和“合法旁观”两套功能。同一份源码可以同时构建 26.2 与 26.3 两个版本。

### 支持的版本

| Minecraft | Carpet | Jar |
| --- | --- | --- |
| 26.2 | 26.2 | `Carpet-Onani-26.2-1.0.0.jar` |
| 26.3 | 26.3 | `Carpet-Onani-26.3-1.0.0.jar` |

依赖：

- Java 25
- Fabric Loader 0.19.5 及以上
- 对应版本的 Fabric Carpet

只需要装在服务端，客户端无需安装。

### 功能

#### hideArmor

`/carpet hideArmor true|false`（默认 `false`）

开启后，每个玩家可以自己选择隐藏哪些部位的盔甲。被隐藏的部位对其他玩家不可见，但自己看自己不受影响；每个人的隐藏设置互相独立。

| 指令 | 说明 |
| --- | --- |
| `/hidearmor helmet` | 切换头盔的隐藏状态 |
| `/hidearmor chestplate` | 切换胸甲的隐藏状态 |
| `/hidearmor leggings` | 切换护腿的隐藏状态 |
| `/hidearmor boots` | 切换靴子的隐藏状态 |
| `/hidearmor <部位> true` | 直接设为隐藏 |
| `/hidearmor <部位> false` | 直接设为显示 |
| `/hidearmor` | 查看当前隐藏了哪些部位 |
| `/hidearmor show` | 恢复显示全部盔甲 |

实现方式是在服务端改写发给其他玩家的装备数据包，因此其他玩家看到的是空槽位，装备本身不受影响，也不会被卸下。

#### legitspectatorcommand

`/carpet legitspectatorcommand true|false`（默认 `false`）

| 指令 | 说明 |
| --- | --- |
| `/spec` | 第一次使用：记录当前位置、维度、朝向和游戏模式，并切换为旁观者 |
| `/spec` | 第二次使用：传送回记录的坐标和维度，恢复原来的游戏模式 |

规则关闭时，正在旁观的玩家会被自动还原回原位置。位置数据保存在存档中，服务器重启后依然有效。

### 构建

需要 JDK 25。

```bash
./gradlew build
```

一次构建会产出所有版本：

```
versions/26.2/build/libs/Carpet-Onani-26.2-1.0.0.jar
versions/26.3/build/libs/Carpet-Onani-26.3-1.0.0.jar
```

jar 命名规则为 `Carpet-Onani-{minecraft 版本}-{mod 版本}`，mod 版本在 `gradle.properties` 的 `mod_version` 中修改。

### 数据文件

保存在存档根目录：

- `onani_hidden_armor.json`：每个玩家隐藏的盔甲部位
- `onani_spectator.json`：使用 `/spec` 前的位置记录

### 许可

GPLv3，详见 [LICENSE](LICENSE)。

---

## English

Carpet OnaniAddon is a server-side addon for [Fabric Carpet](https://github.com/gnembon/fabric-carpet). It adds per-player armor hiding and a legit spectator toggle. The same sources build for both 26.2 and 26.3.

### Supported versions

| Minecraft | Carpet | Jar |
| --- | --- | --- |
| 26.2 | 26.2 | `Carpet-Onani-26.2-1.0.0.jar` |
| 26.3 | 26.3 | `Carpet-Onani-26.3-1.0.0.jar` |

Requirements:

- Java 25
- Fabric Loader 0.19.5 or newer
- The matching Fabric Carpet version

Server-side only. Clients do not need this mod.

### Features

#### hideArmor

`/carpet hideArmor true|false` (default `false`)

When enabled, each player can choose which armor slots to hide from everyone else. Hidden slots are invisible to other players but stay visible to the owner, and every player has their own independent setting.

| Command | Description |
| --- | --- |
| `/hidearmor helmet` | Toggle the helmet |
| `/hidearmor chestplate` | Toggle the chestplate |
| `/hidearmor leggings` | Toggle the leggings |
| `/hidearmor boots` | Toggle the boots |
| `/hidearmor <slot> true` | Hide the slot |
| `/hidearmor <slot> false` | Show the slot |
| `/hidearmor` | Show which slots are hidden |
| `/hidearmor show` | Make all armor visible again |

The mod rewrites the equipment packets sent to other players, so they see an empty slot. The armor itself is untouched and never removed.

#### legitspectatorcommand

`/carpet legitspectatorcommand true|false` (default `false`)

| Command | Description |
| --- | --- |
| `/spec` | First use: saves position, dimension, rotation and game mode, then switches to spectator |
| `/spec` | Second use: teleports back to the saved position and dimension and restores the previous game mode |

Turning the rule off restores any player who is currently spectating. Saved positions persist across server restarts.

### Building

JDK 25 is required.

```bash
./gradlew build
```

A single build produces every version:

```
versions/26.2/build/libs/Carpet-Onani-26.2-1.0.0.jar
versions/26.3/build/libs/Carpet-Onani-26.3-1.0.0.jar
```

Jars are named `Carpet-Onani-{minecraft version}-{mod version}`. The mod version lives in `mod_version` inside `gradle.properties`.

### Data files

Stored in the world root:

- `onani_hidden_armor.json`: hidden armor slots per player
- `onani_spectator.json`: saved positions from `/spec`

### License

GPLv3. See [LICENSE](LICENSE).
