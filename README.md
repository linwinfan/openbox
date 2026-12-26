# 开源百宝箱（OpenBox）

聚合优质开源免费 Android 应用的极简商店：**仓库即后端**，不需要任何服务器。

- App 端：Kotlin + Jetpack Compose，一个视图浏览、搜索、下载、安装。
- 后端：一个 GitHub 仓库里的 `store.json` 索引 + `store/icons/` 图标 + APK 直链
  （参考 [z0brk/netamade-releases](https://github.com/z0brk/netamade-releases/tree/appstore) 的模式：
  JSON 当 API、raw 链接直连、GitHub 托管 APK）。

## 目录结构

```
openbox/
├── app/                      # Android 工程（Kotlin + Compose）
│   └── src/main/
│       ├── assets/store_seed.json   # 内置种子索引（离线兜底）
│       └── java/io/github/linwinfan/openbox/
│           ├── data/                # store.json 模型 + 三级降级加载
│           ├── download/            # APK 下载（md5 校验）+ 调起安装
│           └── ui/                  # 主视图 / 详情弹层 / 主题
├── store/                    # 商店数据（即"后端"）
│   ├── store.json            # 应用索引（App 启动时拉取的就是它）
│   ├── icons/                # 各应用图标
│   └── apks/                 # （可选）本地托管的 APK
├── tools/
│   ├── add_app.py            # 发布新应用：下载/校验/提图标/更新索引
│   └── generate_icons.py     # 重新生成本 App 的启动图标
└── gradle.properties         # storeJsonUrl：商店索引地址配置
```

## 工作原理

1. App 启动拉取 `gradle.properties` 里 `storeJsonUrl` 指向的 `store.json`
   （默认指向本仓库 `main` 分支的 `store/store.json`）。
2. 网络失败 → 读本地缓存 → 再失败 → 用内置种子 `store_seed.json`，永不空手。
3. 网格展示应用（图标/名称/版本），支持搜索与分类筛选。
4. 点按 → 详情弹层 → 下载（进度条 + 可选 MD5 校验）→ 调起系统安装器。
5. 每个应用附源码仓库链接，尊重开源精神。

## 发布一个新应用

```bash
# 自动取 GitHub 最新 release 的 APK
python3 tools/add_app.py \
  --name "NewPipe" --source TeamNewPipe/NewPipe \
  --from-release --category 影音 --license GPL-3.0-only \
  --summary "YouTube 第三方客户端"

# 或直接给 APK 地址
python3 tools/add_app.py --name "F-Droid" --source https://gitlab.com/fdroid/fdroidclient \
  --apk-url https://f-droid.org/F-Droid.apk --category 工具
```

脚本会：下载 APK → 计算 md5/大小 → 提取图标到 `store/icons/` →
更新 `store/store.json` 与内置种子 → 打印 git 提交命令。

> **APK 托管**：本商店采用**自托管**——APK 上传到本仓库的滚动 GitHub Release
> 「[apks](https://github.com/linwinfan/openbox/releases/tag/apks)」，`store.json` 的
> `apk` 字段指向 release 直链（美式哪咤同款做法；Releases 资产无 LFS 带宽配额，
> 比 Git LFS 更适合分发）。上游出新版时：
> `python3 tools/add_app.py ... --from-release --to-release` 一键拉取+转存+更新索引。
> 不用 LFS 的原因：免费额度 1GB/月带宽会被 APK 下载迅速耗尽；
> 若仍想把 APK 留在仓库树里，可 `git lfs install` 后用 `--copy-apk` 入 `store/apks/`。

## 换商店源

改 `gradle.properties` 的 `storeJsonUrl` 后重新构建即可，例如换成独立仓库：

```
storeJsonUrl=https://raw.githubusercontent.com/<用户名>/<商店仓库>/main/store.json
```

注意：**仓库必须公开**——App 匿名拉 raw 文件，私有仓库的 raw 链接需要 token。

## 广告（Google AdMob）

原生版已接入 Google Mobile Ads SDK（`com.google.android.gms:play-services-ads`）：

- **横幅广告**：主界面底部（`ui/AdBanner.kt`）
- **插屏广告**：应用下载完成后展示一次（`ads/Ads.kt`）
- 初始化：`OpenBoxApp.onCreate` 调 `MobileAds.initialize`

配置在 `gradle.properties`，默认是 Google 官方**测试 ID**，上线前替换成你在
[AdMob 后台](https://admob.google.com/) 创建的真实 ID：

```
admobAppId=ca-app-pub-xxxxxxxx~xxxxxxxx     # App ID（对应 manifest 的 APPLICATION_ID meta-data）
admobBannerUnitId=ca-app-pub-xxxxxxxx/yyyy  # 横幅广告位
admobInterstitialUnitId=ca-app-pub-xxxxxxxx/zzzz  # 插屏广告位
```

> 国内无 Google Play 服务的设备上 AdMob 可能不填充；需确保设备装有 Google Play 服务。

## 构建

```bash
./gradlew :app:assembleDebug          # debug APK
./gradlew :app:assembleRelease        # release APK（未配签名，需先配 keystore）
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

环境：JDK 17+、Android SDK（`local.properties` 里 `sdk.dir`）。
