# 源码来源说明 / SOURCE NOTICES

本文件列出 Amethyst Client 源码包中移植、改写或参考了外部项目的代码与资源位置，便于
对照上游源码与许可。许可全文见 `src/main/resources/NOTICE.txt`、
`src/main/resources/THIRD_PARTY.md` 与 `src/main/resources/licenses/`。

本项目整体以 GPL-3.0-only 发布（见根目录 `LICENSE`）。下表中标注 LGPL-3.0 的上游组件
仍可从其上游以 LGPL-3.0 获取；LGPL-3.0 允许把基于它的作品整体以 GPL-3.0 分发，因此
本项目按 GPL-3.0 统一分发。`esp-addon/` 是独立的附属包工程，同样以 GPL-3.0-only 发布。

## 0. 源码包结构

| 路径 | 内容 | 是否并入主 jar |
|---|---|---|
| `src/main/java/net/client/**` | 主客户端：设置界面、HUD、输入、回放等 | 是 |
| `src/main/java/net/amethystcos/**` | 内置 CheatBreaker 饰品子系统与 YSM 面板桥 | 是 |
| `src/main/java/com/mcpacks/**` | 资源包管理器（FastPacks / McPacks 移植） | 是 |
| `src/main/java/com/amethyst/blur/**` | 背景模糊后处理（Blur 移植） | 是 |
| `esp-addon/**` | ESP 附属包（`net.amethystesp`，独立 Gradle 工程） | 否 |
| `libs/` | 构建输入：JNA 5.17.0、裁剪版 YSM 2.6.5 | 由构建脚本选择性嵌套 |
| `tools/trim_ysm.py` | 裁剪 YSM 嵌套 jar 的脚本（本项目自写） | 否 |

主端构建：`./gradlew build`。附属包构建：`cd esp-addon && ../gradlew build`（或直接用
自己的 Gradle 打开 `esp-addon/settings.gradle`）。附属包通过 `fabric.mod.json` 的
`depends.client` 依赖主端，运行时不打包主端代码。

## 1. Soar Client / Legacy-SoarClient v7.1.2

- 上游：https://github.com/Soar-Client/Legacy-SoarClient
- 许可：LGPL-3.0
- 版权：Copyright (c) EldoDebug and Soar Client contributors
- 说明：本项目是面向 Legacy Fabric 1.8.9 的独立重写/适配，不是 Soar 的官方分支。
  下列文件包含从 Soar 移植、改写或按其视觉参数重写的代码；文件头注释中标注
  「Soar」「移植」「照搬」的段落即为对应部分。

| 本地文件 | 对应的上游功能 / 说明 |
|---|---|
| `src/main/java/net/client/Client.java` | 客户端入口、模块注册表与初始化顺序参考 Soar |
| `src/main/java/net/client/ClientConfig.java` | 配置项命名与默认值大量沿用 Soar |
| `src/main/java/net/client/ClientScreen.java` | 设置主界面框架、分组/卡片布局与交互参考 Soar |
| `src/main/java/net/client/settings/SettingsSpec.java` | 设置项规格表（名称、分组、默认值）按 Soar 整理，并加入后续版本新增项 |
| `src/main/java/net/client/ui/SoarAccents.java` | 31 组 AccentColor 渐变，直接取自 Soar |
| `src/main/java/net/client/ui/ClientTheme.java` | 主题色/明暗主题状态机参考 Soar |
| `src/main/java/net/client/ui/md3/**` | MD3 界面套件的布局、动效与配色参数参考 Soar 的 Material 界面 |
| `src/main/java/net/client/util/HudTheme.java` | HUD 面板九种样式（渐变/发光/描边/原版黑等）移植自 Soar |
| `src/main/java/net/client/util/Anim.java`、`EaseBack.java` | 动画曲线与缓动函数移植自 Soar |
| `src/main/java/net/client/util/BlockHighlightRenderer.java` | 方块描边的填充/描边透明度与配色参数取自 Soar |
| `src/main/java/net/client/feature/ModernHotbar.java` | 现代化热键栏，按 Soar 的布局与动画重写 |
| `src/main/java/net/client/feature/HudExtras.java` | 按键显示等 HUD 扩展，格子尺寸与间距按 Soar 的参数 |
| `src/main/java/net/client/feature/ClickEffects.java` | 点击特效，移植自 Soar |
| `src/main/java/net/client/feature/JumpCircles.java` | 跳跃圆环，移植自 Soar |
| `src/main/java/net/client/feature/MotionBlur.java`、`UiParticles.java`、`Breadcrumbs.java`、`KillEffects.java`、`BloodParticles.java`、`CombatTarget.java`、`ClientBrand.java` | 对应 Soar 的同类玩法/渲染模块，按 1.8.9 映射重写 |
| `src/main/java/net/client/mixin/**` 中带 Soar 注释的类 | 为接通上述功能而编写的 Mixin，目标与注入点参考 Soar 对应实现；含聊天面板、旧版潜行/鱼竿动画、命中延迟、客户端品牌等 |

> 完整清单：`src/main/java/net/client/**` 下共 39 个文件头带 Soar 注释。物品栏开合
> 动画与名字标签渲染没有独立类，分别落在 `HandledScreenMixin.java`、
> `InventoryScreenMixin.java` 与 `EntityRendererMixin.java` 中。未列出的
> `net.client.replay.*`、账号、输入法修复等为本项目自行编写。

## 2. AppleSkin

- 上游：https://github.com/squeek502/AppleSkin
- 许可：The Unlicense（公共领域）
- 版权：Copyright (c) squeek502 and AppleSkin contributors
- 说明：本项目不直接包含 AppleSkin 的 Java 代码。饥饿度/饱和度/食物回复量的
  数值语义经由 Soar 的 AppleSkin 模块进入 `net/client/feature/AppleSkinOverlay.java`
  与 HUD 相关实现；该语义与 AppleSkin 一致。

## 3. McPacks / FastPacks

- 上游：https://modrinth.com/mod/fastpacks（Forge 1.8.9，作者 McPacks Team / Dulandor）
- 许可：MIT
- 版权：Copyright (c) 2025 McPacks Team（Modrinth 所有者 Dulandor）
- 本地位置：`src/main/java/com/mcpacks/**`、`src/main/resources/assets/mcpacks/**`、
  `src/main/resources/mcpacks.mixins.json`
- 说明：从 Forge 1.8.9 移植到 Legacy Fabric，已修改；仅作为内置资源包管理器，
  移植版未作为独立模组发布。

## 4. Blur

- 上游：https://github.com/tterrag1098/Blur
- 许可：MIT
- 版权：Copyright (c) 2017 tterrag
- 本地位置：`src/main/java/com/amethyst/blur/**`、
  `src/main/resources/shaders/post/fade_in_blur.json`、
  `src/main/resources/shaders/program/fade_in_blur.fsh`
- 说明：模糊着色器与四段式 pass 流程逐字移植；驱动改为自建乒乓帧缓冲。
  `src/main/resources/assets/minecraft/shaders/program/blur.fsh` 是原版着色器的
  兼容修复（把 GLSL 保留字 `sample` 改为 `texel`），不是 Blur 的上游文件。

## 5. 字体与图标

- Roboto / Material Icons：Apache-2.0，构建期栅格化进 `assets/md3` 图集
- Noto Sans CJK SC：SIL OFL 1.1，构建期栅格化进 `assets/md3/font` 图集
- 详见 `src/main/resources/licenses/MD3-THIRD-PARTY.md`

## 6. OpenCheatBreaker（CheatBreaker 饰品子系统）

- 上游：https://github.com/GzSakura1338/OpenCheatBreaker
- 许可：**上游仓库未提供 LICENSE 或 COPYING 文件，未声明开源许可（默认保留所有权利）**
- 版权：Copyright (c) OpenCheatBreaker contributors；原始 CheatBreaker 相关权利归原作者
- 本地位置：`src/main/java/net/amethystcos/**`、
  `src/main/resources/assets/amethystcosmetics/**`、
  `src/main/resources/amethystcosmetics.mixins.json`
- 说明：披风 / 翅膀 / 帽子三套饰品从 OpenCheatBreaker 的
  `com.cheatbreaker.client.cosmetic` 子系统逐字移植并适配为离线内置功能：
  不再依赖 CheatBreaker 的实例、事件总线与联机 player-assets 服务，数据全部来自
  jar 内置清单与贴图（205 披风 / 141 翅膀 / 9 帽子）。内置的饰品贴图与模型资源
  沿用其原始来源，版权归原作者。文件头注释标注「逐字移植 OCB」的段落即为对应部分。
- 注意：该子系统**没有可用的上游许可授权**。当前按上游公开源码移植并如实标注来源；
  如需公开发布，应先取得权利人授权，或以独立实现替换该子系统。

## 7. Raw Mouse Input（awruff）

- 上游：https://github.com/awruff/RawMouseInput
- 许可：GPL-3.0
- 版权：Copyright (c) awruff and RawMouseInput contributors
- 本地位置：`src/main/java/net/client/input/RawMouseInput.java`、
  `src/main/java/net/client/input/RawInputSupport.java`
- 说明：原始鼠标输入移植自该项目的 `RawMouseInput` / 环境探测逻辑，并做了适配：
  换成本项目映射下的 `net.minecraft.client.MouseInput#updateMouse()` 覆写点；
  采样从 int 截断改为带小数余量的累加（消除慢速移动死区）；增加设备失效重扫与
  「平台不支持则退回原版链路」的处理。该方法覆写只接管 x/y 增量赋值，
  按键与光标仍由客户端本身处理。运行时依赖的 JInput 由 Minecraft 1.8.9 自带库提供，
  不随本 jar 分发。

## 8. JNA 5.17.0（随 jar 分发）

- 上游：https://github.com/java-native-access/jna
- 许可：Apache-2.0（上游为 Apache-2.0 / LGPL-2.1 双许可，本项目选择 Apache-2.0）
- 版权：Copyright (c) 2007-2024 JNA contributors
- 本地位置：`libs/jna-win-5.17.0.jar`（构建输入）、
  `META-INF/jars/jna-win-5.17.0.jar`（主 jar 内嵌套）
- 说明：类文件未修改，只保留 Windows 三架构的 `jnidispatch` 原生库，其余平台的
  原生库与签名文件已裁剪。仅用于 Windows 下通过 IMM32 读取中文输入法组字串与
  候选窗位置；非 Windows 平台不会加载。

## 9. Yes Steve Model（YSM）2.6.5

- 上游：https://github.com/Prodee1633/YSM-1.8.9（Yes Steve Model 的 Legacy Fabric 1.8.9 移植）
- 许可：MIT（见上游 `fabric.mod.json` 的 `license` 字段）
- 版权：Copyright (c) OpenYSM and Prodee1633 contributors
- 本地位置：`libs/ysm-2.6.5-fabric+mc1.8.9-trimmed.jar`（构建输入）、
  主 jar 内 `META-INF/jars/ysm-2.6.5-fabric+mc1.8.9.jar`（嵌套 mod）
- 说明：以嵌套 mod 形式随主 jar 分发；`build.gradle` 只做原样打包。
  `tools/trim_ysm.py` 仅删除 YSM 自身字节码未引用的 fastutil 类并压缩 JSON，
  不删除任何模型、贴图、音效资源。客户端侧的 `YsmBridge.java`、`YsmModelsScreen.java`、
  `YsmDetailScreen.java` 是本项目自行编写的反射桥与界面，不是 YSM 上游代码。

YSM 嵌套 jar 内还打包了以下第三方库，随 YSM 一起分发：

| 库 | 许可 | 说明 |
|---|---|---|
| JNA 5.13.0 | Apache-2.0 / LGPL-2.1 | 与主 jar 的 JNA 5.17.0 相互独立；嵌套在 YSM 内 |
| JOML 1.10.5 | MIT | 数学库 |
| fastutil 8.5.6 | Apache-2.0 | 已按 `tools/trim_ysm.py` 删除未引用类 |
| JetBrains annotations 16.0.2 | Apache-2.0 | 编译期注解，运行时无行为 |
| Concentus（Opus Java 移植） | BSD-3-Clause | 音频解码，版权见 `licenses/CONCENTUS-BSD-3.txt` |
| `rip.ysm.zstd` | Apache-2.0 | YSM 自带的 zstd 解压实现 |

> YSM 为适配 1.8.9 还在自身 jar 内提供了少量 `net.minecraft.*` 兼容 shim
> （`Mth`、`Component`、`CameraType` 等），这些类由 YSM 移植方编写，不是 Mojang
> 原版游戏代码。

## 10. ESP 附属包（esp-addon）

- 本地位置：`esp-addon/**`（`net.amethystesp`）
- 许可：GPL-3.0-only（与本项目一致）
- 说明：本项目自行编写的独立附属包，提供实体/方块实体/矿物/床的透视覆盖与
  隐身玩家显示。编译期通过 `src/xstub/java/net/client/**` 的两个空壳类引用主端
  API，运行期通过 `fabric.mod.json` 的 `depends.client` 依赖主端；不并入主 jar。
  该工程不含本文档列出的第三方代码或资源。

## 11. 构建期依赖（不随 jar 分发）

Minecraft 1.8.9、Fabric Loader、Legacy Fabric API、Yarn 映射、Fabric Loom、ASM。
它们由游戏、加载器或构建工具链提供，不包含在本项目产物中。Legacy Fabric API 是
YSM 功能的运行期依赖，不在主 jar 内。
