# 源码来源说明 / SOURCE NOTICES

本文件列出 Amethyst Client 中移植、改写或参考了外部项目的源码位置，便于对照上游
源码与许可。许可全文见 `src/main/resources/NOTICE.txt`、`src/main/resources/THIRD_PARTY.md`
与 `src/main/resources/licenses/`。

本项目整体以 GPL-3.0-only 发布（见 `LICENSE`）。下表中标注 LGPL-3.0 的上游组件
仍可从其上游以 LGPL-3.0 获取；LGPL-3.0 本身允许把基于它的作品整体以 GPL-3.0 分发，
因此本项目按 GPL-3.0 统一分发。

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
| `src/main/java/net/client/settings/SettingsSpec.java` | 设置项规格表（名称、分组、默认值）按 Soar 整理并新增 1.0.3 项 |
| `src/main/java/net/client/ui/SoarAccents.java` | 31 组 AccentColor 渐变，直接取自 Soar |
| `src/main/java/net/client/ui/ClientTheme.java` | 主题色/明暗主题状态机参考 Soar |
| `src/main/java/net/client/ui/md3/**` | MD3 界面套件的布局、动效与配色参数参考 Soar 的 Material 界面 |
| `src/main/java/net/client/util/HudTheme.java` | HUD 面板九种样式（渐变/发光/描边/原版黑等）移植自 Soar |
| `src/main/java/net/client/util/Anim.java`、`EaseBack.java` | 动画曲线与缓动函数移植自 Soar |
| `src/main/java/net/client/feature/ModernHotbar.java` | 现代化热键栏，按 Soar 的布局与动画重写 |
| `src/main/java/net/client/feature/ClickEffects.java` | 点击特效，移植自 Soar |
| `src/main/java/net/client/feature/JumpCircles.java` | 跳跃圆环，移植自 Soar |
| `src/main/java/net/client/feature/MotionBlur.java`、`UiParticles.java`、`Breadcrumbs.java`、`KillEffects.java`、`BloodParticles.java`、`CombatTarget.java`、`ClientBrand.java` | 对应 Soar 的同类玩法/渲染模块，按 1.8.9 映射重写 |
| `src/main/java/net/client/mixin/**` 中带 Soar 注释的类 | 为接通上述功能而编写的 Mixin，目标与注入点参考 Soar 对应实现 |

> 说明：上表为实际存在的文件。物品栏开合动画与名字标签渲染没有独立类，分别落在
> `net/client/mixin/HandledScreenMixin.java`、`InventoryScreenMixin.java` 与
> `EntityRendererMixin.java` 中。未列出的 `net.client.replay.*`、账号、输入法修复等
> 为本项目自行编写。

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
- 本地位置：`src/main/java/com/mcpacks/**`、`src/main/resources/assets/mcpacks/**`、
  `src/main/resources/mcpacks.mixins.json`
- 说明：从 Forge 1.8.9 移植到 Legacy Fabric，已修改；仅作为内置资源包管理器。

## 4. Blur

- 上游：https://github.com/tterrag1098/Blur
- 许可：MIT
- 本地位置：`src/main/java/com/amethyst/blur/**`、`src/main/resources/shaders/**`
- 说明：模糊着色器与四段式 pass 流程逐字移植；驱动改为自建乒乓帧缓冲。

## 5. 字体与图标

- Roboto / Material Icons：Apache-2.0，构建期栅格化进 `assets/md3` 图集
- Noto Sans CJK SC：SIL OFL 1.1，构建期栅格化进 `assets/md3/font` 图集
- 详见 `src/main/resources/licenses/MD3-THIRD-PARTY.md`

## 6. 构建期依赖（不随 jar 分发）

Minecraft 1.8.9、Fabric Loader、Fabric API、Yarn、Fabric Loom、ASM。它们由游戏、
加载器或构建工具链提供，不包含在本项目产物中。

## 7. OpenCheatBreaker

- 上游：https://github.com/GzSakura1338/OpenCheatBreaker
- 本地位置：`src/main/java/net/amethystcos/**`、
  `src/main/resources/assets/amethystcosmetics/**`、
  `src/main/resources/amethystcosmetics.mixins.json`
- 说明：披风 / 翅膀 / 帽子三套饰品从 OpenCheatBreaker 的
  `com.cheatbreaker.client.cosmetic` 子系统逐字移植并适配为离线内置功能：
  不再依赖 CheatBreaker 的实例、事件总线与联机 player-assets 服务，数据全部来自
  jar 内置清单与贴图。内置的饰品贴图与模型资源沿用其原始来源，版权归原作者。
  文件头注释标注「逐字移植 OCB」的段落即为对应部分。


## 8. Raw Mouse Input（awruff）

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