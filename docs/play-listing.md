# Google Play 上架清单 · 开源百宝箱（OpenBox）

> 包名 `io.github.linwinfan.openbox` · 应用名（Play 标题）**开源百宝箱 - 开源应用商店**
> 版本 0.2.0（versionCode 2）· 分类：工具（Tools）· 内容分级：全年龄

## 1. 应用标题（≤30 字符）

```
开源百宝箱 - 开源应用商店
```

## 2. 简短说明（≤80 字符）

```
精选优质开源免费 Android 应用，一键下载安装，无需账号，安全无追踪。
```

## 3. 完整说明（≤4000 字符）

```
开源百宝箱（OpenBox）是一个聚合优质开源免费 Android 应用的小而美的商店。

【精选开源应用】
只收录真正开源、免费、无广告追踪的应用（如 F-Droid、NewPipe、Organic Maps 等），
每个条目都标注许可证与源码仓库，随时可追溯到上游。

【一键下载与安装】
点击应用即可下载 APK，校验完整性后调起系统安装器安装；
安装过程完全透明，是否安装由你决定。下载完成前不需要 Google Play 账号。

【轻量、干净、可自托管】
- 应用目录就是一份公开的 JSON（GitHub 仓库即后端），没有任何私有服务器
- 无需注册登录，不收集个人信息
- 目录不可达时自动回退到内置清单，离线也能看到列表

【关于开源】
本应用本身也是开源的：https://github.com/linwinfan/openbox
商店仓库：https://github.com/linwinfan/openbox（store/store.json）
欢迎提交你喜欢的开源应用。

【说明】
- 应用列表中的应用由各自的开源项目发布，安装前请确认来源可信
- 应用包含少量 Google AdMob 横幅广告以支持开发
- 需要 Android 7.0 及以上

联系邮箱：lichunguo@cecgw.cn
```

## 4. 素材

| 素材 | 文件 |
|---|---|
| 应用图标 512×512 | `play/icon-512.png` |
| 宣传图 1024×500 | `play/feature-1024x500.png` |
| 手机截图（1080×2340） | `play/screenshots/`（≥2 张） |
| 隐私政策 URL | https://linwinfan.github.io/openbox/privacy.html |
| 开发者网站 | https://linwinfan.github.io/ |
| app-ads.txt | https://linwinfan.github.io/app-ads.txt |

## 5. Play Console · App content 表单建议答案

- **隐私政策**：https://linwinfan.github.io/openbox/privacy.html
- **应用访问**：不需要特殊访问（无登录）
- **广告**：包含广告 ✅
- **数据安全（Data safety）**：
  - 数据收集：是（通过 AdMob）
  - 数据类型：设备或其它 ID（广告 ID）、应用活动（广告互动）、位置（大致位置/IP 推断）
  - 用途：广告或营销、分析
  - 是否共享：是（AdMob）
  - 传输加密：是
  - 可选数据：否
  - 数据删除：本地数据可通过系统清除应用数据删除；联系邮箱 lichunguo@cecgw.cn
- **内容分级**：完成 IARC 问卷（应用本身无暴力/色情/赌博内容；可能涉及外部链接与应用下载）
- **目标受众**：13 岁及以上（或全年龄）
- **REQUEST_INSTALL_PACKAGES 权限声明**：应用核心功能为分发开源应用 APK，用户
  点击「安装」时经系统安装器安装；用于应用商店核心功能。
- **开发者网站**：https://linwinfan.github.io/
- **隐私政策**：同上
- **联系邮箱**：lichunguo@cecgw.cn

## 6. 上架步骤

1. 注册 Google Play 开发者账号（$25 一次性；个人账号需身份验证，新账号需完成 12 人×14 天闭合测试才能上生产）
2. Play Console → 创建应用（名称「开源百宝箱」，默认语言 中文简体，免费，含广告）
3. 填写商品详情（文本 + 图标/宣传图/截图）
4. App content 各表单
5. 生产发布 → 上传 `app/build/outputs/bundle/release/app-release.aab`（Play App Signing 使用上传密钥签名）
6. 提交审核
