#!/usr/bin/env python3
"""生成 Google Play 需要的商店素材：512x512 图标 + 1024x500 宣传图。"""
import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "play")
os.makedirs(OUT, exist_ok=True)

BG = (0, 105, 92, 255)
LID = (255, 179, 0, 255)
BODY = (255, 193, 7, 255)
STRAP = (93, 64, 55, 255)
CLASP = (255, 213, 79, 255)
KEYHOLE = (93, 64, 55, 255)
SPARK = (255, 248, 225, 255)


def draw_chest(d: ImageDraw.ImageDraw, x0: float, y0: float, size: float):
    """在 (x0,y0) 起、边长 size 的区域内画宝箱（设计坐标系 108x108 等比缩放）。"""
    s = size / 108.0

    def rect(a, b, c, e, color, radius=0):
        box = [x0 + a * s, y0 + b * s, x0 + c * s, y0 + e * s]
        if radius > 0:
            d.rounded_rectangle(box, radius=radius * s, fill=color)
        else:
            d.rectangle(box, fill=color)

    rect(30, 40, 78, 52, LID, radius=2)
    rect(30, 52, 78, 74, BODY, radius=2)
    rect(38, 40, 44, 74, STRAP)
    rect(64, 40, 70, 74, STRAP)
    rect(51, 48, 57, 60, CLASP, radius=1)
    rect(53, 52, 55, 56, KEYHOLE)
    for cx, cy, r in [(26, 28, 4), (82, 24, 4), (85.5, 34, 3)]:
        pts = [(x0 + cx * s, y0 + (cy - r) * s), (x0 + (cx + r) * s, y0 + cy * s),
               (x0 + cx * s, y0 + (cy + r) * s), (x0 + (cx - r) * s, y0 + cy * s)]
        d.polygon(pts, fill=SPARK)


def make_icon(path, px=512):
    img = Image.new("RGB", (px, px), BG[:3])
    d = ImageDraw.Draw(img)
    # 宝箱占图标 52% 居中（1024 设计框居中等比放大）
    draw_chest(d, px * 0.22, px * 0.18, px * 0.62)
    img.save(path)
    print("icon ->", path, img.size)


def make_feature(path):
    w, h = 1024, 500
    img = Image.new("RGB", (w, h), BG[:3])
    d = ImageDraw.Draw(img)
    # 渐变色块（右侧稍亮）
    for x in range(w):
        t = x / w
        col = (int(0 + 8 * t), int(105 + 25 * t), int(92 + 20 * t))
        d.line([(x, 0), (x, h)], fill=col)
    draw_chest(d, 40, 60, 380)
    font_path = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"
    try:
        f_title = ImageFont.truetype(font_path, 86)
        f_sub = ImageFont.truetype(font_path, 30)
    except Exception:
        f_title = ImageFont.load_default()
        f_sub = ImageFont.load_default()
    d.text((510, 150), "开源百宝箱", font=f_title, fill=(255, 255, 255))
    d.text((514, 272), "精选开源免费的 Android 应用", font=f_sub, fill=(178, 223, 219))
    d.text((514, 322), "一键下载 · 安全安装 · 无广告追踪", font=f_sub, fill=(178, 223, 219))
    img.save(path)
    print("feature ->", path, img.size)


if __name__ == "__main__":
    make_icon(os.path.join(OUT, "icon-512.png"))
    make_feature(os.path.join(OUT, "feature-1024x500.png"))
