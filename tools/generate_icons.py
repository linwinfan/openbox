#!/usr/bin/env python3
"""生成开源百宝箱的传统 PNG 启动图标（API 24/25 用；26+ 走 adaptive icon）。

用法：python3 tools/generate_icons.py
输出：app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher{,_round}.png
"""
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")

SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}

BG = (0, 105, 92, 255)        # 墨绿 #00695C
LID = (255, 179, 0, 255)      # 箱盖 #FFB300
BODY = (255, 193, 7, 255)     # 箱体 #FFC107
STRAP = (93, 64, 55, 255)     # 箍带 #5D4037
CLASP = (255, 213, 79, 255)   # 锁 #FFD54F
KEYHOLE = (93, 64, 55, 255)
SPARK = (255, 248, 225, 255)  # 星光 #FFF8E1


def draw_icon(px: int) -> Image.Image:
    """在 px x px 画布上画一个扁平宝箱图标（与 ic_launcher_foreground.xml 同设计）。"""
    img = Image.new("RGBA", (px, px), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    s = px / 108.0  # 设计坐标系 108x108

    def rect(x0, y0, x1, y1, color, radius=0):
        box = [x0 * s, y0 * s, x1 * s, y1 * s]
        if radius > 0:
            d.rounded_rectangle(box, radius=radius * s, fill=color)
        else:
            d.rectangle(box, fill=color)

    # 圆角背景
    d.rounded_rectangle([0, 0, px - 1, px - 1], radius=px * 0.18, fill=BG)
    # 箱盖 / 箱体
    rect(30, 40, 78, 52, LID, radius=2)
    rect(30, 52, 78, 74, BODY, radius=2)
    # 箍带
    rect(38, 40, 44, 74, STRAP)
    rect(64, 40, 70, 74, STRAP)
    # 锁 + 锁孔
    rect(51, 48, 57, 60, CLASP, radius=1)
    rect(53, 52, 55, 56, KEYHOLE)
    # 星光（菱形）
    for cx, cy, r in [(26, 28, 4), (82, 24, 4), (85.5, 34, 3)]:
        pts = [(cx * s, (cy - r) * s), ((cx + r) * s, cy * s),
               (cx * s, (cy + r) * s), ((cx - r) * s, cy * s)]
        d.polygon(pts, fill=SPARK)
    return img


def main():
    for density, px in SIZES.items():
        out_dir = os.path.join(RES, f"mipmap-{density}")
        os.makedirs(out_dir, exist_ok=True)
        icon = draw_icon(px)
        for name in ("ic_launcher.png", "ic_launcher_round.png"):
            icon.save(os.path.join(out_dir, name))
        print(f"mipmap-{density}: {px}x{px} ok")


if __name__ == "__main__":
    main()
