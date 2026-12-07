# Amethyst Client

## 运行要求
- Minecraft：1.8.9
- 加载器：Legacy Fabric 0.20.1 与 Legacy Fabric API
- Java：Java 21 及以上

## 注意！！！
由于大部分由ai生成，你可能会看到ai胡言乱语

## 介绍
Amethyst Client 是面向 Minecraft 1.8.9（Legacy Fabric）的客户端增强模组。它在不改动原版玩法逻辑的前提下，提供 Material 3 风格的设置界面、PVP相关渲染与操作优化、多账号管理、高清字体与原版界面清理，并内置回放录制系统与移植版资源包浏览器等功能。

## 源码结构
- 根目录：主客户端工程，包含 `net.client`、`com.mcpacks`、`com.amethyst.blur` 与内置的 `net.amethystcos`（饰品 / YSM 面板）。
- `esp-addon/`：独立的 ESP 附属包工程（`net.amethystesp`），有自己的 `settings.gradle`，产物不并入主 jar。
- `libs/`：构建输入，含 JNA 5.17.0 与裁剪版 YSM；`tools/trim_ysm.py` 用于重新生成裁剪版。
- 构建：主端 `./gradlew build`；附属包 `cd esp-addon && ../gradlew build`。

## 快捷键
| 按键 | 作用
| ---- | ----
| Right Shift（右 Shift） | 游戏内打开/关闭客户端设置
| Esc | 关闭设置界面、返回上一级
| 鼠标滚轮 / 拖拽 | 设置列表滚动
| 自由视角 | 按键可在设置中自行绑定
| F1 | 回放播放器内：隐藏/恢复手臂、物品栏、全部HUD；游戏内为原版F1行为
| F7 | 开始录制回放
| F8 | 停止录制并保存回放文件

## 许可证与第三方许可说明

### 本项目许可
- 本项目整体以 **GPL-3.0-only** 发布（见 `LICENSE`）。
- 逐项来源与许可全文另见仓库根目录 `SOURCE_NOTICES.md`，以及 `src/main/resources/NOTICE.txt`、`src/main/resources/THIRD_PARTY.md`、`src/main/resources/licenses/`。
- 标注 **LGPL-3.0** 的上游组件仍可从其上游以 LGPL-3.0 获取；LGPL-3.0 允许把基于它的作品整体以 GPL-3.0 分发，因此本项目按 GPL-3.0 统一分发。

### 第三方组件

| 项目 
| ---- 
| **Soar Client / Legacy-SoarClient v7.1.2**（[主页](https://github.com/Soar-Client/Legacy-SoarClient)）
| **AppleSkin**（[主页](https://github.com/squeek502/AppleSkin)）
| **FastPacks / McPacks**（[主页](https://modrinth.com/mod/fastpacks)）
| **Blur**（[主页](https://github.com/tterrag1098/Blur)）
| **OpenCheatBreaker**（[主页](https://github.com/GzSakura1338/OpenCheatBreaker)）
| **Raw Mouse Input（awruff）**（[主页](https://github.com/awruff/RawMouseInput)）
| **JNA**（[主页](https://github.com/java-native-access/jna)） 
| **Noto Sans / Noto Sans CJK SC**（[主页](https://github.com/notofonts/noto-cjk)）
| **Roboto / Material Icons**（[主页](https://github.com/googlefonts)）
| **YSM-1.8.9**（[主页](http://github.com/Prodee1633/YSM-1.8.9)）

> OpenCheatBreaker 上游未附 LICENSE，未声明开源许可；公开发布前应先取得权利人授权，或以独立实现替换该饰品子系统。

### 构建期依赖（不随 jar 分发）
Minecraft 1.8.9、Fabric Loader、Fabric API、Yarn、Fabric Loom、ASM 由游戏、加载器或构建工具链提供，不包含在本项目产物中。

### 旧版 Amethyst Client（指Releases中的LegacyXClient）曾使用组件
> 以下组件仅存在旧测试版本，**Amethyst Client 1.0.1 开始不再包含，不再提供对应功能**：


| 项目
| ----
| **JInput**（[主页](https://github.com/jinput/jinput)）
| **Modern Font Pack**（[主页](https://modrinth.com/resourcepack/modern-font-pack)）

## 说明
本项目与 Mojang、Microsoft 无关联，不属于官方产品。