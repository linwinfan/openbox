# 开源百宝箱 · 候选应用清单（2026-12-22 调研）

GitHub 搜索 + 逐仓库验证（星级 / 许可证 / 最新 release 是否带 APK）。
入库方式：`python3 tools/add_app.py --name X --source owner/repo --from-release --to-release --category Y`

## 已验证可入库（APK 齐全）

| 应用 | 仓库 | 星级 | 许可证 | 建议分类 | APK 大小 |
|---|---|---|---|---|---|
| LocalSend | localsend/localsend | 105.5k | Apache-2.0 | 文件 | 37-44M |
| Termux | termux/termux-app | 67.6k | GPL-3.0 | 工具 | 33M |
| Obtainium | ImranR98/Obtainium | 22.9k | GPL-3.0 | 工具 | 32M |
| RTranslator | niedev/RTranslator | 10.8k | Apache-2.0 | 工具 | 93M |
| venera | venera-app/venera | 11.7k | GPL-3.0 | 漫画 | 17M |
| SimpMusic | maxrave-dev/SimpMusic | 15.0k | GPL-3.0 | 影音 | 28M |
| Musify | gokadzev/Musify | 4.6k | GPL-3.0 | 影音 | 12-32M |
| mpv-android | mpv-android/mpv-android | 3.8k | MIT | 影音 | 12M |
| SkyTube | SkyTubeTeam/SkyTube | 2.8k | GPL-3.0 | 影音 | 8-9M |
| Markor | gsantner/markor | 6.6k | GPL-3.0 | 笔记 | 11M |
| Butterfly | LinwoodDev/Butterfly | 2.2k | AGPL-3.0 | 笔记 | 24M |
| FairEmail | M66B/FairEmail | 4.9k | GPL-3.0 | 邮件 | 27M |
| Element | element-hq/element-android | 3.7k | AGPL-3.0 | 社交 | 69M |
| StreetComplete | streetcomplete/StreetComplete | 5.2k | GPL-3.0 | 地图 | 78M |
| rethink | celzero/rethink-app | 6.2k | Apache-2.0 | 工具 | 30M |
| 揪咪 Jiumi | ybblab/Jiumi | 3.4k | Apache-2.0 | 工具 | 5M |
| Moonlight | moonlight-stream/moonlight-android | 7.9k | GPL-3.0 | 游戏 | 10M |
| Lemuroid | Swordfish90/Lemuroid | 4.6k | GPL-3.0 | 模拟器 | 11M |
| RikkaHub | rikkahub/rikkahub | 9.7k | AGPL-3.0 | AI | 16M |
| Podroid | ExTV/Podroid | 4.0k | GPL-2.0 | 工具 | 310M |
| Wikipedia | wikimedia/apps-android-wikipedia | 3.1k | Apache-2.0 | 阅读 | 104M |
| mytv-android | mytv-android/mytv-android | 3.5k | AGPL-3.0 | 影音 | 37M |

## 中文社区好评向（第二轮调研，2026-12-22）

信源：V2EX / 酷安 / 掘金 / 阿里云开发者社区的口碑帖（见各链接），
再逐仓库验证 GitHub 星级 / 许可证 / release APK。

### 验证通过（GitHub release 直接有 APK）

| 应用 | 仓库 | 星级 | 许可证 | 建议分类 | APK | 口碑出处 |
|---|---|---|---|---|---|---|
| 椒盐音乐 Salt Player | Moriafly/SaltPlayerSource | 7.9k | NOASSERTION | 影音 | 14M | 酷安/异次元口碑，百万用户，本地播放无广告 |
| fcitx5-android | fcitx5-android/fcitx5-android | 6.0k | LGPL-2.1 | 输入法 | 43M | 安卓上最活跃的 Rime/中州韵输入法 |
| Bangumi 番组计划 | czy0729/Bangumi | 6.4k | MIT | 漫画/记录 | 33M | 中文 ACMG 社区标配追番客户端 |
| Pixiv-Shaft | CeuiLiSA/Pixiv-Shaft | 8.7k | GPL-2.0 | 漫画 | 28M | 酷安人气 Pixiv 第三方客户端 |
| EhViewer | EhViewer-NekoInverter/EhViewer | 3.9k | GPL-3.0 | 漫画 | 3M | 老牌 Eh 客户端 fork |
| 涛声 TaoSheng | 0xCoach/TaoSheng | 604 | NOASSERTION（文章标 MIT） | AI/效率 | 128M | 全天录音转文字+声纹，本地离线 |
| V2EX-Android | xinghelee/v2ex-android | 64 | NOASSERTION | 社区 | 2M | V2EX 帖 1238073，Kotlin+Compose |

### 验证通过但 APK 不在 GitHub release（入库前需另找分发渠道）

| 应用 | 仓库 | 星级 | 许可证 | 说明 |
|---|---|---|---|---|
| 阅读 Legado | gedoor/legado | **47.4k** | NOASSERTION | 中文开源阅读器天花板；仓库无任何 release，APK 走酷安/官网渠道待查 |
| Yuedu | XIU2/Yuedu | 12.9k | GPL-3.0 | Legado 人气衍生版；同样无 release |
| 拷贝漫画 copymanga | fumiama/copymanga | 4.5k | GPL-3.0 | 最新 release 仅 1M web 壳 APK，主包在更早 release 或另渠道 |
| CloudReader 云阅 | youlookwhat/CloudReader | 5.0k | Apache-2.0 | 网易云音乐 UI 客户端；release 无 APK |

### 口碑好但暂不入库（体积/活跃度/渠道原因）

- Mika（端侧 PhoneAgent，8.6k★/3 周）：仓库在 wangzan101 名下找不到，疑删除或改名
- ZorvAI（Quor-a/ZorvAI 127★）：APK 914M，太重
- X-OmniClaw（OPPO-Mente-Lab，268★）：无 release
- 紫罗兰工具箱/Smart Tool（酷安刷机工具箱）：仓库待定位
- Mi Step / OneStep / Van Step：LSPosed 模块形态，非独立 APK

### 信源链接

- 椒盐音乐：https://juejin.cn/post/7702895830291005467
- 涛声：https://developer.aliyun.com/article/1785350
- Mika：https://cloud.tencent.com.cn/developer/article/2788956
- ZorvAI/X-OmniClaw 清单：https://juejin.cn/post/7672391884245450790
- V2EX 客户端帖：https://cn.v2ex.com/t/1238073
- 紫罗兰工具箱：https://www.coolapk.com/feed/73697381

## 备注

- 商店现有：F-Droid、NewPipe、Organic Maps（store/store.json）
- SpotiFlyer（11.3k★）最新 release 无 APK，暂不入库
- ppscn/SmsForwarder（29.7k★）仓库 404（疑似改名/迁移），待查
- 大 APK（Podroid 310M / Wikipedia 104M / RTranslator 93M / StreetComplete 78M）
  入库无技术障碍（release 资产上限 2GB），但用户侧下载耗时明显，酌情
- 许可证为 NOASSERTION 的仓库（Termux / Markor）按上游 README 标注为 GPL-3.0