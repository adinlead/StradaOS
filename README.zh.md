<div align="center">
<a href="https://stradaos.org/"><img src="docs/readme/en/banner.jpg" alt="StradaOS：让你的车载 Android 屏幕焕然一新" width="100%"></a>
<br><br>
<a href="https://play.google.com/store/apps/details?id=com.stradaos.launcher"><img src="docs/readme/google-play-en.svg" height="60" alt="在 Google Play 获取"></a>&nbsp;&nbsp;
<a href="https://github.com/lordnordic-debug/StradaOS/releases/latest"><img src="docs/readme/en/apk.png" height="60" alt="下载 GitHub APK"></a>
<br><br>
<a href="https://github.com/lordnordic-debug/StradaOS/releases"><img src="https://img.shields.io/github/v/release/lordnordic-debug/StradaOS?color=FE3211&labelColor=16181d&label=%E7%89%88%E6%9C%AC" alt=""></a>
<a href="https://github.com/lordnordic-debug/StradaOS/releases"><img src="https://img.shields.io/github/downloads/lordnordic-debug/StradaOS/total?color=FE3211&labelColor=16181d&label=%E4%B8%8B%E8%BD%BD" alt=""></a>
<a href="https://github.com/lordnordic-debug/StradaOS/stargazers"><img src="https://img.shields.io/github/stars/lordnordic-debug/StradaOS?color=FE3211&labelColor=16181d&label=%E6%98%9F%E6%A0%87" alt=""></a>
<img src="https://img.shields.io/badge/Android-4.1%2B-FE3211?labelColor=16181d&logo=android&logoColor=white" alt="Android 4.1+">
<a href="LICENSE"><img src="https://img.shields.io/github/license/lordnordic-debug/StradaOS?color=FE3211&labelColor=16181d&label=%E8%AE%B8%E5%8F%AF%E8%AF%81" alt=""></a>
<br><br>
<a href="README.md">Español</a> · <a href="README.en.md">English</a> · <b>中文</b> · <a href="README.md#português">Português</a> · <a href="README.md#türkçe">Türkçe</a> &nbsp;|&nbsp; <b><a href="https://stradaos.org/">stradaos.org</a></b>
</div>

**StradaOS** 是一个**免费、无广告、开源**的车载 Android 桌面（启动器）。它像普通应用一样安装，**无需刷机，也不改动系统**：如果不喜欢，卸载后一切恢复原样。它诞生于让那些标称 *“Android 6”*、实际运行 Android 4 的车机重获新生，在现代屏幕上同样适用。

<table>
<tr><td width="50%" align="center"><img src="docs/readme/antes.webp" alt="原厂菜单"><br><sub><b>之前：</b>原厂菜单</sub></td><td width="50%" align="center"><img src="docs/readme/en/despues.webp" alt="使用 Arco 主题的 StradaOS"><br><sub><b>之后：</b>StradaOS（免费主题 Arco）</sub></td></tr>
</table>

> [!WARNING]
> **StradaOS 是免费的，并不出售。** 官方来源只有 [Google Play](https://play.google.com/store/apps/details?id=com.stradaos.launcher)、本仓库和 [stradaos.org](https://stradaos.org/)。**stradaos.com 不是我们的**，尽管它自称官网并以“StradaOS Pro”收费。如果有人向你收取了 StradaOS 的费用，那不是我们：[请告诉我们](https://github.com/lordnordic-debug/StradaOS/issues)。

**目录：** [功能](#-功能) · [主题](#-主题) · [StradaOS Link](#-stradaos-link-把手机投到车机屏幕上) · [安装](#-安装) · [兼容性](#-兼容性) · [常见问题](#-常见问题) · [支持项目](#-支持项目)

## ✨ 功能

<table>
<tr><td width="50%"><img src="docs/readme/en/navegacion.webp" alt="StradaOS 中的引导导航"><br><sub>图中为 Cristal 主题。所有主题都支持导航。</sub></td><td width="50%"><h3>🧭 地图与导航，离线也能用</h3>免费下载你所在国家的地图（OpenStreetMap），断网也能使用。引导导航可选：语音、备选路线、3D 视角以及偏航重算。地图带有数据时会显示道路限速，并提示测速摄像头、收费站和减速带。</td></tr>
<tr><td width="50%"><h3>🔧 实时发动机数据</h3>配合 ELM327 OBD-II 扫描器（蓝牙、Wi-Fi 或 USB），查看水温、电压、转速和油耗，支持语音警报和故障码解释。可在任意主题下把最多 4 项数据固定到顶部栏。</td><td width="50%"><img src="docs/readme/en/obd.webp" alt="OBD-II 扫描器面板"></td></tr>
</table>

<table>
<tr><td width="30%">🎵 <b>你的音乐</b></td><td>标题、艺术家、封面和大尺寸控制按钮，适用于蓝牙、Android Auto 或屏幕上的音乐应用。</td></tr>
<tr><td width="30%">📲 <b>Android Auto 与 CarPlay</b></td><td>一键直达，可使用车机自带应用或 <a href="https://github.com/andreknieriem/headunit-revived">Open Headunit</a>。</td></tr>
<tr><td width="30%">🧩 <b>自定义快捷方式</b></td><td>每个按钮都能打开你想要的应用或功能。还支持原厂应用的独立界面（收音机、均衡器）以及其他应用的快捷入口。</td></tr>
<tr><td width="30%">🛠️ <b>保养提醒</b></td><td>机油、滤芯、保险以及你自建的提醒，最近的最先显示。</td></tr>
<tr><td width="30%">⏱️ <b>车速表与天气</b></td><td>基于 GPS，支持 km/h 或 mph，可开启超速提醒。</td></tr>
<tr><td width="30%">🌗 <b>浅色或深色</b></td><td>手动、按时间、按日出日落，或跟随系统。</td></tr>
<tr><td width="30%">📐 <b>横屏与竖屏</b></td><td>普通、紧凑或侧边栏布局，播放器可放在左侧或右侧。</td></tr>
<tr><td width="30%">💾 <b>备份</b></td><td>把设置导出为一个文件，保存在车机或 U 盘上。不用云端。</td></tr>
<tr><td width="30%">🌍 <b>13 种语言</b></td><td>西班牙语、英语、葡萄牙语、法语、意大利语、德语、马来语、阿拉伯语、土耳其语、中文、匈牙利语、波兰语和俄语。</td></tr>
</table>

👉 各个版本的更新内容见 [Releases](https://github.com/lordnordic-debug/StradaOS/releases)。

## 🎨 主题

所有主题都有浅色和深色版本。付费主题是可选的：它们帮助维持 StradaOS 的开发，没有任何基础功能依赖它们。

<table>
<tr><td width="50%" align="center"><img src="docs/readme/en/tema-clasico.webp" alt="经典"><br><b>经典</b> · 免费<br><sub>最初的样子：三列布局和 10 种颜色</sub></td><td width="50%" align="center"><img src="docs/readme/en/tema-aurora.webp" alt="Aurora"><br><b>Aurora</b> · 免费<br><sub>渐变色彩和大号时钟</sub></td></tr>
<tr><td width="50%" align="center"><img src="docs/readme/en/tema-cobalto.webp" alt="钴蓝"><br><b>钴蓝</b> · 免费<br><sub>午夜蓝三列布局</sub></td><td width="50%" align="center"><img src="docs/readme/en/tema-arco.webp" alt="Arco"><br><b>Arco</b> · 免费<br><sub>带光迹的圆弧车速表</sub></td></tr>
<tr><td width="50%" align="center"><img src="docs/readme/en/tema-faro.webp" alt="Faro"><br><b>Faro</b> · 付费<br><sub>俯视你的爱车，车灯亮起</sub></td><td width="50%" align="center"><img src="docs/readme/en/tema-carbono.webp" alt="Carbono"><br><b>Carbono</b> · 付费<br><sub>大尺寸爱车和清爽卡片</sub></td></tr>
<tr><td width="50%" align="center"><img src="docs/readme/en/tema-cards.webp" alt="Premium Cards"><br><b>Premium Cards</b> · 付费<br><sub>简洁卡片和可隐藏的播放器</sub></td><td width="50%" align="center"><img src="docs/readme/en/tema-cockpit.webp" alt="Sport Cockpit"><br><b>Sport Cockpit</b> · 付费<br><sub>运动仪表配上圆形地图</sub></td></tr>
<tr><td width="50%" align="center"><img src="docs/readme/en/tema-mirage.webp" alt="Mirage Glass"><br><b>Mirage Glass</b> · 付费<br><sub>玻璃卡片，手机放在一旁</sub></td><td width="50%" align="center"><img src="docs/readme/en/tema-cristal.webp" alt="Cristal"><br><b>Cristal</b> · 付费<br><sub>玻璃面板下的全屏地图</sub></td></tr>
<tr><td colspan="2" align="center"><img src="docs/readme/en/tema-halo.webp" alt="Halo" width="50%"><br><b>Halo</b> · 付费<br><sub>居中车速表和两张卡片，用于地图、视频或应用</sub></td></tr>
</table>

**如何解锁付费主题：** 在 **Google Play** 上，可在应用内逐个购买。在 **GitHub 版本** 上，可通过 [Ko-fi](https://ko-fi.com/stradaos) 捐赠或在 [GitHub Sponsors](https://github.com/sponsors/lordnordic-debug) 一次性支持：1 个主题 5 美元，或 2 个 8 美元。

## 📱 StradaOS Link: 把手机投到车机屏幕上

<img src="docs/play/link/feature-en.png" alt="StradaOS Link：手机把屏幕投射到车机上" width="100%">

通过 **Wi-Fi 把 Android 手机屏幕投到车机，不用数据线，也不经过互联网**。在大屏上查看地图或音乐，用按钮旋转手机画面，还可以直接触摸车机屏幕来操控手机。

1. 在车机上安装 **StradaOS**，在手机上安装 **StradaOS Link**（Android 5 及以上）。
2. 把车机连接到手机的 Wi-Fi 热点。
3. 在 StradaOS Link 中滑动 **开始使用** 并选择你的车机屏幕。

<a href="https://play.google.com/store/apps/details?id=com.stradaos.link"><img src="docs/readme/google-play-en.svg" height="60" alt="在 Google Play 获取 StradaOS Link"></a>&nbsp;&nbsp;
<a href="https://github.com/lordnordic-debug/StradaOS/releases/latest/download/StradaOS-Link.apk"><img src="docs/readme/en/apk.png" height="60" alt="下载 StradaOS Link APK"></a>

免费且无广告；其源码不开源（见 [`link/`](link/)）。驾驶时请仅用于地图、音乐和电话。

<sub>图中为付费主题 Mirage Glass。手机面板在免费主题下同样可用。</sub>

## 📥 安装

| | Google Play | GitHub APK |
|---|---|---|
| **适合** | Android 6 及以上且带 Play 商店的屏幕 | 任意屏幕，从 Android 4.1 起 |
| **更新** | 由 Google Play 安装 | StradaOS 会通过二维码提醒你 |
| **下载** | [在 Google Play 打开](https://play.google.com/store/apps/details?id=com.stradaos.launcher) | [最新版本](https://github.com/lordnordic-debug/StradaOS/releases/latest) |

**使用 APK：**
1. 下载 **`StradaOS-x.y.z.apk`** 并复制到车机（如果用 U 盘，请先复制到内部存储）。
2. 打开 **设置 → 安全 → 未知来源** 并安装。
3. 按 **主页**，选择 **StradaOS → 始终**。向导会帮你完成其余设置。

**已经在用 GitHub 版本？** 可以无损切换到 Google Play，主题和设置都不会丢：不要卸载，等 Play 上出现比你的更新的版本后，点 **更新** 即可。详细步骤见 [stradaos.org](https://stradaos.org/preguntas.html)。

**在不自带 Android Auto 的屏幕上使用：** 安装 [Open Headunit](https://github.com/andreknieriem/headunit-revived/releases)，用 USB 连接手机，然后点 **Android Auto**。

## 📋 兼容性

| 最低要求 | 已测试 |
|---|---|
| Android 4.1（API 16），横屏或竖屏。体积不到 4 MB。 | Android 4.2 的 Autochips AC8227 车机、Android 10 和 12 的平板，以及 Android 17 的手机。每个版本还会在 Android 4.1、4.2、6 和 14 上检查。 |

非 Android 的 MP5 车机不可用。在其他屏幕上试过？欢迎在 [issue](https://github.com/lordnordic-debug/StradaOS/issues) 中告诉我们。

## ❓ 常见问题

<details><summary><b>为什么叫 StradaOS，它又不是一个操作系统？</b></summary>
因为 “OS” 来自 <b>Open Source</b>（开源）。StradaOS 是一个启动器：它不替换 Android，也不改动系统，只改变你在车机屏幕上看到的内容。“Strada” 在意大利语中是“道路”的意思。一个为道路而生的自由启动器。
</details>

<details><summary><b>开机后出现的是原厂菜单，而不是 StradaOS</b></summary>
把 StradaOS 设为默认桌面：<b>设置 → 系统 → 主屏幕</b>。如果车机每次开机都回到自己的菜单，请在那里打开 <b>“开机时打开 StradaOS”</b>。
</details>

<details><summary><b>为什么蓝牙播放音乐没有封面？</b></summary>
手机与车机之间的蓝牙只传送标题、艺术家和时间，不传送图片。Android Auto 和车机上安装的音乐应用可以显示封面。你也可以在 <b>设置 → 音乐</b> 中打开 <b>在线搜索封面</b>。
</details>

<details><summary><b>蓝牙音乐断断续续或没有声音</b></summary>
用 <b>主页</b> 退出蓝牙应用，而不是返回键。检查 <b>设置 → 音乐 → 蓝牙音频</b>；那里还有“蓝牙音乐断续或没有显示？”的帮助说明。
</details>

<details><summary><b>地图加载不出来，或者没有显示我的位置</b></summary>
实时地图需要联网；离线地图不需要。如果显示“无 GPS 信号”，请检查车机的 GPS 天线是否接好。长按地图可查看诊断信息。
</details>

<details><summary><b>如何不再使用 StradaOS？</b></summary>
在 <b>设置 → 系统</b> 中可以回到原厂菜单或卸载。如果屏幕变黑，请重启车机（按 <b>RES</b> 键，或关闭再启动汽车）。
</details>

更多解答和指南见 [stradaos.org](https://stradaos.org/preguntas.html)。

## 🔒 隐私

应用没有账号、广告或统计分析。你的位置只用于你看到的内容，例如地图、天气和路线。详情见 [PRIVACY.md](PRIVACY.md)。

## ☕ 支持项目

StradaOS 现在和将来都免费。如果它对你有帮助，你可以：
- 给本仓库点一个 ⭐，或在 [Google Play](https://play.google.com/store/apps/details?id=com.stradaos.launcher) 分享你的使用体验；
- 在 **[Ko-fi](https://ko-fi.com/stradaos)**（银行卡或 PayPal，无需账号）或 **[GitHub Sponsors](https://github.com/sponsors/lordnordic-debug)** 支持项目；
- 报告问题、提出建议或参与翻译：请阅读 [CONTRIBUTING.md](CONTRIBUTING.md)。

### 👥 让这一切成为可能的人

StradaOS 由 [lordnordic-debug](https://github.com/lordnordic-debug) 创建并维护，并有以下贡献者参与：

<table>
<tr><td align="center" width="25%"><a href="https://github.com/linorks-maker"><img src="https://avatars.githubusercontent.com/u/22517034?v=4&s=120" width="72" height="72" alt="linorks-maker"><br><b>linorks-maker</b></a><br><sub>地图、3D 导航和图标</sub></td><td align="center" width="25%"><a href="https://github.com/Jaacern"><img src="https://avatars.githubusercontent.com/u/135047165?v=4&s=120" width="72" height="72" alt="Jaacern"><br><b>Jaacern</b></a><br><sub>OBD-II 扫描器和视频</sub></td><td align="center" width="25%"><a href="https://github.com/nothanks91"><img src="https://avatars.githubusercontent.com/u/21056650?v=4&s=120" width="72" height="72" alt="nothanks91"><br><b>nothanks91</b></a><br><sub>引导导航</sub></td><td align="center" width="25%"><a href="https://github.com/mryusufcan"><img src="https://avatars.githubusercontent.com/u/36123888?v=4&s=120" width="72" height="72" alt="mryusufcan"><br><b>mryusufcan</b></a><br><sub>土耳其语</sub></td></tr>
<tr><td align="center" width="25%"><a href="https://github.com/imccyu"><img src="https://avatars.githubusercontent.com/u/276526105?v=4&s=120" width="72" height="72" alt="imccyu"><br><b>imccyu</b></a><br><sub>土耳其语和语言校对</sub></td><td align="center" width="25%"><a href="https://github.com/iznDev"><img src="https://avatars.githubusercontent.com/u/121131018?v=4&s=120" width="72" height="72" alt="iznDev"><br><b>iznDev</b></a><br><sub>在线封面</sub></td><td align="center" width="25%"><a href="https://github.com/darlo-Pl"><img src="https://avatars.githubusercontent.com/u/357112707?v=4&s=120" width="72" height="72" alt="darlo-Pl"><br><b>darlo-Pl</b></a><br><sub>波兰语</sub></td><td align="center" width="25%"><a href="https://github.com/9M2PJU"><img src="https://avatars.githubusercontent.com/u/991353?v=4&s=120" width="72" height="72" alt="9M2PJU"><br><b>9M2PJU</b></a><br><sub>马来语</sub></td></tr>
<tr><td align="center" width="25%"><a href="https://github.com/MartinDean07"><img src="https://avatars.githubusercontent.com/u/81487973?v=4&s=120" width="72" height="72" alt="MartinDean07"><br><b>MartinDean07</b></a><br><sub>阿拉伯语</sub></td><td align="center" width="25%"><a href="https://github.com/gugezhushou789-dotcom"><img src="https://avatars.githubusercontent.com/u/304327512?v=4&s=120" width="72" height="72" alt="gugezhushou789-dotcom"><br><b>gugezhushou789-dotcom</b></a><br><sub>中文</sub></td><td align="center" width="25%"><a href="https://github.com/solovey1"><img src="https://github.com/solovey1.png?size=120" width="72" height="72" alt="solovey1"><br><b>solovey1</b></a><br><sub>俄语</sub></td><td align="center" width="25%"><a href="https://github.com/jadjer"><img src="https://github.com/jadjer.png?size=120" width="72" height="72" alt="jadjer"><br><b>jadjer</b></a><br><sub>俄语</sub></td></tr>
<tr><td align="center" width="25%"><a href="https://github.com/vickoc911"><img src="https://github.com/vickoc911.png?size=120" width="72" height="72" alt="vickoc911"><br><b>vickoc911</b></a><br><sub>地图更平稳</sub></td><td align="center" width="25%"><a href="https://github.com/small2cats"><img src="https://github.com/small2cats.png?size=120" width="72" height="72" alt="small2cats"><br><b>small2cats</b></a><br><sub>地图地名</sub></td><td align="center" width="25%"><a href="https://github.com/wsx79"><img src="https://avatars.githubusercontent.com/u/68690475?v=4&s=120" width="72" height="72" alt="wsx79"><br><b>wsx79</b></a><br><sub>全屏和车速表</sub></td><td align="center" width="25%"><a href="https://github.com/marcellomazzini"><img src="https://github.com/marcellomazzini.png?size=120" width="72" height="72" alt="marcellomazzini"><br><b>marcellomazzini</b></a><br><sub>Arco 主题草图</sub></td></tr>
</table>

也感谢每一位报告问题、在各自车机上帮忙测试每个版本的人。

## 🗺️ 本版本更新：地图来源

本版本新增了自定义地图来源（适合中国地图）：

- **地图来源：** 在 **设置 → 地图和天气** 中，可选择 **默认**（系统提供的源，OSM 等）、**自定义**（填自己的瓦片 URL，支持 `{z}/{x}/{y}`）或已导入的源。
- **导入源：** 在“地图来源”窗口中点 **导入**，选择 `.json` 文件（例如 [`maps/tianditu-tencent.json`](maps/tianditu-tencent.json)，内含 7 个源：天地图、腾讯和高德）。长按已导入的源可将其删除。
- **坐标系统：** WGS-84（OSM 及大多数源）、GCJ-02（高德/Amap）、GCJ-02 TMS（腾讯）和 BD-09（百度），用于校正中国地图上箭头、路线和图钉的偏移。
- **源文件格式：** [`docs/tile/tile-source-plugin-config-format-v1.0.0.md`](docs/tile/tile-source-plugin-config-format-v1.0.0.md)（v1.0.0）。

## 📄 许可证与致谢

[GNU GPL v3.0](LICENSE)。地图 © [OpenStreetMap 贡献者](https://www.openstreetmap.org/copyright)、OpenTopoMap 和 Esri；离线地图使用改编自 [mapsforge](https://github.com/mapsforge/mapsforge)（LGPL-3.0）的读取器，地图来自 [download.mapsforge.org](https://download.mapsforge.org/)。天气：[Open-Meteo](https://open-meteo.com)。Android Auto 使用 [Open Headunit](https://github.com/andreknieriem/headunit-revived)（GPL-3.0）。二维码来自 [Project Nayuki](https://github.com/nayuki/QR-Code-generator)（MIT）。图标：[Material Symbols](https://fonts.google.com/icons)（Apache 2.0）。

StradaOS 是一个独立项目，与 Google、Apple 或任何车厂无关。*Android Auto* 和 *Google Play* 是 Google LLC 的商标，*CarPlay* 是 Apple Inc. 的商标。请勿在驾驶时操作。

<br>
<a href="https://stradaos.org/"><img src="docs/readme/en/cierre.jpg" alt="StradaOS：为道路而生的自由启动器" width="100%"></a>
