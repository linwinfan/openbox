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

## 备注

- 商店现有：F-Droid、NewPipe、Organic Maps（store/store.json）
- SpotiFlyer（11.3k★）最新 release 无 APK，暂不入库
- ppscn/SmsForwarder（29.7k★）仓库 404（疑似改名/迁移），待查
- 大 APK（Podroid 310M / Wikipedia 104M / RTranslator 93M / StreetComplete 78M）
  入库无技术障碍（release 资产上限 2GB），但用户侧下载耗时明显，酌情
- 许可证为 NOASSERTION 的仓库（Termux / Markor）按上游 README 标注为 GPL-3.0