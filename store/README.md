# store/ —— 商店数据（仓库即后端）

App 端通过 `gradle.properties` 的 `storeJsonUrl` 拉取本目录的 `store.json`，
图标走 `store/icons/` 相对路径解析，APK 走 `apk` 字段直链。

## store.json 字段

| 字段 | 必填 | 说明 |
|---|---|---|
| `id` | 是 | 稳定唯一标识（下载文件名、去重键） |
| `name` | 是 | 显示名 |
| `category` | 否 | 分类名（自动进入顶部分类筛选） |
| `summary` / `description` | 否 | 简介 / 详情 |
| `license` | 建议 | 开源许可证（SPDX 标识，如 GPL-3.0-only） |
| `source` | 建议 | 源码仓库链接（详情里"源码仓库"按钮） |
| `homepage` | 否 | 应用主页 |
| `package` | 否 | 应用包名（已安装时显示"已安装 vxxx"） |
| `versionName` | 建议 | 版本号（列表与详情展示） |
| `minSdk` | 否 | 最低 Android API（详情提示） |
| `icon` | 否 | 图标：相对本目录的路径（如 `icons/xxx.png`）或绝对 URL |
| `apk` | 是 | APK 下载地址（直链）。**当前自托管**：指向本仓库滚动 release `apks` 的资产直链 |
| `md5` | 否 | 下载后校验（强烈建议填） |
| `size` | 否 | 字节数（详情展示"大小"） |
| `addedAt` | 否 | 上架日期 |

顶层还有 `updatedAt`（索引更新时间）、`notice`（横幅公告）、`categories`（分类列表）。

## 加应用

用 `tools/add_app.py`（见根 README），或手工编辑本文件后同步
`app/src/main/assets/store_seed.json`（两者保持一致）。
