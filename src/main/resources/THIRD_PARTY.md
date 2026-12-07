# THIRD_PARTY.md — 第三方内容清单

本项目整体许可为 **GNU GPL-3.0-only**（见 `LICENSE`）：代码与素材在 GPL-3.0 条款下开放使用、研究、修改与再分发，分发时须同样以 GPL-3.0 公开对应源码。下表中的组件各自仍按上游许可分发。许可全文见 `NOTICE.txt` 与 `licenses/`。

## 一、随 jar 分发的第三方组件

| 组件 | 位置 | 许可 | 版权 |
|---|---|---|---|
| Soar Client / Legacy-SoarClient v7.1.2 | `net/client/**` 中标注 Soar / 移植 / 照搬的类（界面、HUD、热键栏、主题色、点击特效、跳跃圆环、物品栏动画、名字标签等） | LGPL-3.0 | © EldoDebug 与 Soar Client 贡献者，上游 https://github.com/Soar-Client/Legacy-SoarClient |
| AppleSkin | 饥饿度 / 饱和度显示语义（经 Soar 的 AppleSkin 模块传入） | Unlicense（公共领域） | © squeek502 与 AppleSkin 贡献者，上游 https://github.com/squeek502/AppleSkin |
| JNA 5.17.0 | `META-INF/jars/jna-win-5.17.0.jar`（嵌套 jar，Windows 输入法修复用；**已裁剪**：只保留 `win32-x86` / `win32-x86-64` 的 `jnidispatch` 原生库（5.17.0 上游本身不含 Windows ARM64 产物），其余平台原生库与签名文件已删除，`.class` 未做任何改动） | Apache-2.0（上游为 Apache-2.0 / LGPL 双许可，本项目按 Apache-2.0 使用） | © 2007-2024 JNA 贡献者 |
| McPacks / FastPacks 1.0 | `com/mcpacks/**`、`assets/mcpacks/**`、`mcpacks.mixins.json`（上游 Forge 1.8.9 模组移植到 Legacy Fabric，已修改；移植版未单独公开发布，仅内置为本客户端资源包管理器） | MIT | © 2025 McPacks Team（Modrinth 所有者 Dulandor），上游 https://modrinth.com/mod/fastpacks |
| Roboto / Material Icons | `assets/md3/font/*.png`、`assets/md3/icon/material_icons.png`（构建期栅格化 + 子集化，已修改；原始 TTF 不分发） | Apache-2.0 | © 2011 Google Inc. / © 2014 Google Inc. |
| Blur（背景模糊） | `com/amethyst/blur/**`（tterrag1098/Blur 1.0.4 的 Legacy Fabric 移植，源文件与 `shaders/post/fade_in_blur.json`、`shaders/program/fade_in_blur.fsh` 逐字引入，未修改模糊算法） | MIT | © 2017 tterrag，上游 https://github.com/tterrag1098/Blur |
| Raw Mouse Input | `net/client/input/RawMouseInput.java`、`net/client/input/RawInputSupport.java`（awruff/RawMouseInput 移植并修改：换用本项目映射与方法名、增加小数累加与设备重扫、不支持平台回退原版） | GPL-3.0 | © awruff 与 RawMouseInput 贡献者，上游 https://github.com/awruff/RawMouseInput |
| OpenCheatBreaker（饰品子系统） | `net/amethystcos/**`、`assets/amethystcosmetics/**`、`amethystcosmetics.mixins.json`（披风 / 翅膀 / 帽子逐字移植并适配离线内置） | **上游未提供 LICENSE，未声明许可（默认保留所有权利）** | © OpenCheatBreaker contributors；原始 CheatBreaker 权利归原作者，上游 https://github.com/GzSakura1338/OpenCheatBreaker |
| Yes Steve Model（YSM）2.6.5 | `META-INF/jars/ysm-2.6.5-fabric+mc1.8.9.jar`（嵌套 mod，随主 jar 分发；`libs/` 内为构建输入） | MIT | © OpenYSM 与 Prodee1633 贡献者，上游 https://github.com/Prodee1633/YSM-1.8.9 |
| YSM 内置库 | YSM 嵌套 jar 内的 JNA 5.13.0、JOML 1.10.5、fastutil 8.5.6、JetBrains annotations 16.0.2、Concentus、`rip.ysm.zstd` | Apache-2.0 / MIT / BSD-3-Clause | 版权归各库贡献者；许可全文见 `licenses/` 与 YSM 上游 `META-INF/` |
| Noto Sans CJK 字形图集 | `assets/md3/font/*.png` 内的 CJK 字形（构建期从 Noto Sans CJK SC 栅格化 + 子集化，已修改；原始字体文件不分发） | SIL OFL 1.1 | © 2012 Google Inc. / © 2014-2021 Adobe |

## 二、许可全文

| 组件 | 许可全文（英文原文） |
|---|---|
| Soar Client / Legacy-SoarClient | `licenses/SOAR-LGPL-3.0.txt`（与 `LICENSE` 同一 LGPL-3.0 文本） |
| AppleSkin | `licenses/APPLESKIN-UNLICENSE.txt` |
| JNA | `licenses/APACHE-2.0.txt` |
| McPacks / FastPacks 1.0 | `licenses/FASTPACKS-MIT.txt` |
| Blur | `licenses/BLUR-MIT.txt` |
| Roboto / Material Icons | `licenses/APACHE-2.0.txt` |
| Noto Sans / Noto Sans CJK | `licenses/NOTO-OFL-1.1.txt` |
| Raw Mouse Input | `licenses/GPL-3.0.txt`（与本项目 `LICENSE` 同一许可） |
| OpenCheatBreaker | 上游未提供许可全文；授权状态见上表与 `SOURCE_NOTICES.md` 第 6 节 |
| Yes Steve Model（YSM） | `licenses/YSM-MIT.txt` |
| YSM 内置库 | JNA / fastutil / annotations / zstd → `licenses/APACHE-2.0.txt`；JOML → `licenses/JOML-MIT.txt`；Concentus → `licenses/CONCENTUS-BSD-3.txt` |
| 本项目自身 | `LICENSE` |

## 三、说明

1. **Soar Client**：本项目面向 Legacy Fabric 1.8.9，在 Soar Client v7.1.2（Legacy-SoarClient，LGPL-3.0）的界面与部分玩法实现基础上重写、适配并新增功能。`net/client` 中标注「Soar / 移植 / 照搬」的类属于 Soar 的修改版本，按 LGPL-3.0 分发；修改后的对应源码随本项目源码包提供，上游源码见 https://github.com/Soar-Client/Legacy-SoarClient。
2. **AppleSkin**：Soar 的 AppleSkin 模块参考了 AppleSkin 的食物数值与饥饿覆盖层做法，本项目沿用同一套数值语义。AppleSkin 以 Unlicense 发布（公共领域），不要求保留版权声明；此处仍按上游惯例致谢并附全文。
3. **其余自研部分**：`net.client` 中未标注 Soar 的 Java 代码（客户端设置界面、账号、输入法修复、MD3 界面套件，以及 `net.client.replay.*` 回放子系统）为本项目自行编写；回放子系统不含 ReplayMod 代码。`net.amethystcos` 中的 YSM 面板桥（`YsmBridge`、`YsmModelsScreen`、`YsmDetailScreen`）为本项目自写，饰品子系统来自 OpenCheatBreaker（上游未附许可，见上表）。`com.mcpacks` 为 FastPacks/McPacks 的修改版移植（MIT），`com.amethyst.blur` 为 Blur 的移植（MIT）。
4. **资源**：`assets/md3` 图集内烘焙的 Roboto、Material Icons、Noto 字形/图标按上表各自的宽松许可分发；`assets/amethystcosmetics` 的饰品贴图/模型资源来自 OpenCheatBreaker，版权归原作者。
5. **YSM**：2.6.5 以 MIT 许可作为嵌套 mod 分发，其 jar 内自带 JNA、JOML、fastutil、annotations、Concentus 与 zstd 实现，按各自许可分发；主 jar 不修改其代码，只做打包与 fastutil 无损裁剪。

## 四、维护规则

1. 新增任何来自外部的代码或资源，必须先在上表登记，再合入。
2. 宽松许可（**MIT / BSD / Apache-2.0 / OFL / Zlib / Unlicense**）可直接合入；GPL 系等 copyleft 许可需确认与本项目 GPL-3.0 兼容后再合入，并同步登记；GPL 与本项目不兼容的许可、以及无许可的代码一律不得新进入本仓库。历史遗留的 OpenCheatBreaker 饰品子系统是当前唯一例外（上游未附许可），公开发布前必须取得授权或以独立实现替换。
3. 复用了他人源码或资源的，文件头保留上游版权行，并在 `NOTICE.txt` 增加条目、附许可全文；仅自行实现的通用功能，不写来源声明。
4. `NOTICE.txt`、`licenses/` 与本文件必须与实际 jar 内容一致，发版前核对一次。
5. 新增许可时只放英文原文，不再附带中文参考译文（译文不属于分发内容，也不再随包携带）。
6. `licenses/` 里不得保留与实际 jar 内容不符的过期条目。
