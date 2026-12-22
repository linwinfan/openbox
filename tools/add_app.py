#!/usr/bin/env python3
"""开源百宝箱 · 应用发布工具

把一个新的开源应用加入 store/store.json：下载 APK、计算 md5/大小、
提取图标、更新索引，并同步一份到 App 内置种子（assets/store_seed.json）。

用法示例：
  # 直接给 APK 地址
  python3 tools/add_app.py --name "NewPipe" --source https://github.com/TeamNewPipe/NewPipe \
      --apk-url https://github.com/.../NewPipe_v0.29.3.apk --category 影音 --license GPL-3.0-only

  # 自动取 GitHub 最新 release 的 APK（--source 支持 owner/repo 或完整 URL）
  python3 tools/add_app.py --name "NewPipe" --source TeamNewPipe/NewPipe --from-release --category 影音

  # 额外指定图标 URL（APK 里提不到图标时用）
  python3 tools/add_app.py ... --icon-url https://example.com/icon.png
"""
import argparse
import hashlib
import io
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import urllib.request
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
STORE_JSON = os.path.join(ROOT, "store", "store.json")
SEED_JSON = os.path.join(ROOT, "app", "src", "main", "assets", "store_seed.json")
ICONS_DIR = os.path.join(ROOT, "store", "icons")
APKS_DIR = os.path.join(ROOT, "store", "apks")
UA = {"User-Agent": "openbox-add-app/1.0"}


def http_get(url: str, timeout: int = 120) -> bytes:
    req = urllib.request.Request(url, headers=UA)
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return resp.read()


def slugify(text: str) -> str:
    return re.sub(r"[^a-z0-9]+", "-", text.lower()).strip("-") or "app"


def git_remote_slug() -> str:
    """从本仓库 git remote origin 解析 owner/repo；失败退回 linwinfan/openbox。"""
    try:
        url = subprocess.run(
            ["git", "-C", ROOT, "remote", "get-url", "origin"],
            capture_output=True, text=True, check=True,
        ).stdout.strip()
        m = re.search(r"github\.com[/:]([^/]+)/([^/#]+?)(?:\.git)?/?$", url)
        if m:
            return f"{m.group(1)}/{m.group(2)}"
    except Exception:
        pass
    return "linwinfan/openbox"


def latest_release_apk(owner_repo: str):
    """返回 (tag, asset_name, download_url, size) 或 None"""
    api = f"https://api.github.com/repos/{owner_repo}/releases/latest"
    req = urllib.request.Request(api, headers=UA)
    with urllib.request.urlopen(req, timeout=60) as resp:
        data = json.load(resp)
    assets = [a for a in data.get("assets", []) if a["name"].lower().endswith(".apk")]
    if not assets:
        return None
    # 优先 universal/arm64 单包，其次最大
    assets.sort(key=lambda a: (not re.search(r"universal|arm64", a["name"], re.I), -a["size"]))
    best = assets[0]
    return data["tag_name"], best["name"], best["browser_download_url"], best["size"]


def md5_and_size(path: str):
    h = hashlib.md5()
    size = 0
    with open(path, "rb") as f:
        while True:
            chunk = f.read(1 << 20)
            if not chunk:
                break
            h.update(chunk)
            size += len(chunk)
    return h.hexdigest(), size


def extract_icon_from_apk(apk_path: str, out_path: str) -> bool:
    """从 APK 挑最大的正方形图片当图标（webp 自动转 png）。"""
    try:
        from PIL import Image
    except ImportError:
        return False
    best = None
    with zipfile.ZipFile(apk_path) as zf:
        for name in zf.namelist():
            low = name.lower()
            if not low.endswith((".png", ".webp")) or not low.startswith("res/"):
                continue
            try:
                data = zf.read(name)
                im = Image.open(io.BytesIO(data)).convert("RGBA")
            except Exception:
                continue
            if im.width != im.height or not (96 <= im.width <= 1500):
                continue
            area = im.width * im.height
            if best is None or area > best[0]:
                best = (area, im)
    if best is None:
        return False
    best[1].save(out_path)
    return True


def main():
    p = argparse.ArgumentParser(description="向 store.json 添加一个开源应用")
    p.add_argument("--name", required=True, help="应用显示名")
    p.add_argument("--source", help="源码仓库 URL 或 owner/repo")
    p.add_argument("--homepage")
    p.add_argument("--category", help="分类（会自动加入 categories 列表）")
    p.add_argument("--license", dest="lic")
    p.add_argument("--summary", help="一句话简介")
    p.add_argument("--description")
    p.add_argument("--apk-url", help="APK 直链")
    p.add_argument("--from-release", action="store_true", help="从 --source 仓库的最新 release 取 APK")
    p.add_argument("--icon-url", help="图标 URL（APK 提不到图标时用）")
    p.add_argument("--id", help="稳定 id（默认由仓库名生成）")
    p.add_argument("--min-sdk", type=int)
    p.add_argument("--package-name", help="应用包名（用于显示已安装版本）")
    p.add_argument("--copy-apk", action="store_true", help="同时把 APK 复制到 store/apks/")
    p.add_argument(
        "--to-release",
        action="store_true",
        help="上传 APK 到本仓库的滚动 release「apks」，apk 字段改指 release 直链（推荐）",
    )
    args = p.parse_args()

    # ---- 确定 id 与 APK 地址 ----
    repo_slug = None
    if args.source:
        m = re.search(r"github\.com[/:]([^/]+)/([^/#]+?)(?:\.git)?/?$", args.source)
        if m:
            repo_slug = f"{m.group(1)}/{m.group(2)}"
        elif "/" in args.source and "." not in args.source:
            repo_slug = args.source
    app_id = args.id or slugify(repo_slug.split("/")[-1] if repo_slug else args.name)

    apk_url = args.apk_url
    version_hint = None
    if not apk_url and args.from_release and repo_slug:
        rel = latest_release_apk(repo_slug)
        if not rel:
            sys.exit(f"错误：{repo_slug} 的最新 release 没有 APK 附件")
        tag, asset, apk_url, _ = rel
        version_hint = tag.lstrip("v")
        print(f"[release] {repo_slug} {tag} -> {asset}")
    if not apk_url:
        sys.exit("错误：需要 --apk-url 或 --from-release")

    # ---- 下载 APK ----
    tmpdir = tempfile.mkdtemp(prefix="openbox-")
    apk_path = os.path.join(tmpdir, os.path.basename(apk_url.split("?")[0]) or "app.apk")
    print(f"[download] {apk_url}")
    with open(apk_path, "wb") as f:
        f.write(http_get(apk_url, timeout=300))
    md5, size = md5_and_size(apk_path)
    print(f"[apk] md5={md5} size={size}")

    # ---- 可选：转存到本仓库 release 自托管 ----
    if args.to_release:
        repo_full = git_remote_slug()
        asset_name = f"{app_id}-{version_hint or 'latest'}.apk"
        staging = os.path.join(tmpdir, asset_name)
        shutil.copyfile(apk_path, staging)
        if subprocess.run(
            ["gh", "release", "view", "apks", "-R", repo_full],
            capture_output=True,
        ).returncode != 0:
            subprocess.run(
                ["gh", "release", "create", "apks", "-R", repo_full,
                 "--title", "商店 APK 自托管仓库",
                 "--notes", "开源百宝箱商店 APK 自托管发布；滚动更新用 --clobber 覆盖上传。"],
                check=True,
            )
        subprocess.run(
            ["gh", "release", "upload", "apks", staging, "--clobber", "-R", repo_full],
            check=True,
        )
        apk_url = f"https://github.com/{repo_full}/releases/download/apks/{asset_name}"
        print(f"[release] 已转存 {repo_full} -> {apk_url}")

    # ---- 图标 ----
    os.makedirs(ICONS_DIR, exist_ok=True)
    icon_path = os.path.join(ICONS_DIR, f"{app_id}.png")
    got_icon = False
    if args.icon_url:
        with open(icon_path, "wb") as f:
            f.write(http_get(args.icon_url))
        got_icon = True
        print(f"[icon] 使用 --icon-url -> {icon_path}")
    elif extract_icon_from_apk(apk_path, icon_path):
        got_icon = True
        print(f"[icon] 从 APK 提取 -> {icon_path}")
    else:
        print("[icon] 未提取到图标，详情里将显示首字母头像")

    # ---- 可选：APK 入库 ----
    if args.copy_apk:
        os.makedirs(APKS_DIR, exist_ok=True)
        dest = os.path.join(APKS_DIR, f"{app_id}.apk")
        with open(apk_path, "rb") as src, open(dest, "wb") as dst:
            dst.write(src.read())
        print(f"[apk] 已复制到 {dest}（仓库大文件建议配 Git LFS 或改传 Release）")

    # ---- 更新 store.json ----
    with open(STORE_JSON, encoding="utf-8") as f:
        store = json.load(f)
    entry = {
        "id": app_id,
        "name": args.name,
        "category": args.category,
        "summary": args.summary,
        "description": args.description,
        "license": args.lic,
        "source": args.source,
        "homepage": args.homepage,
        "package": args.package_name,
        "versionName": version_hint,
        "minSdk": args.min_sdk,
        "icon": f"icons/{app_id}.png" if got_icon else None,
        "apk": apk_url,
        "md5": md5,
        "size": size,
        "addedAt": __import__("datetime").date.today().isoformat(),
    }
    entry = {k: v for k, v in entry.items() if v is not None}
    store.setdefault("apps", [])
    store["apps"] = [a for a in store["apps"] if a.get("id") != app_id] + [entry]
    store["apps"].sort(key=lambda a: a.get("name", "").lower())
    store["updatedAt"] = entry["addedAt"]
    if args.category and args.category not in store.get("categories", []):
        store.setdefault("categories", []).append(args.category)

    for out in (STORE_JSON, SEED_JSON):
        with open(out, "w", encoding="utf-8") as f:
            json.dump(store, f, ensure_ascii=False, indent=2)
            f.write("\n")
        print(f"[write] {out}")

    print("\n完成。接下来：")
    print(f"  git add store/ app/src/main/assets/store_seed.json")
    print(f"  git commit -m \"store: 添加 {args.name}\" && git push")


if __name__ == "__main__":
    main()
