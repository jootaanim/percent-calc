#!/usr/bin/env python3
"""초간단 퍼센트 계산기 Play 스토어 피처 그래픽 (1024×500) 생성.

왼쪽: 앱 아이콘 + 이름 + 한 줄 소개 + 기능 태그
오른쪽: 실제 앱 화면 스크린샷(01_discount.png)을 휴대폰 목업 안에 넣어 보여 준다.
"""
import glob
import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
STORE = "/workspace/downloads/percent-calc-store-v1.0.0"
OUT = os.path.join(STORE, "feature-graphic-1024x500.png")
ICON = os.path.join(STORE, "icon-512.png")
SHOT = os.path.join(STORE, "screenshots", "01_discount.png")
# 작업 환경의 한글 폰트를 경로의 폴더 이름과 무관하게 찾는다
FONT = next(iter(glob.glob("/usr/share/fonts/*/NotoSansCJKkr-Regular.ttf")), "")
W, H = 1024, 500


def font(sz):
    return ImageFont.truetype(FONT, sz)


def text(draw, xy, s, size, fill, bold=0, anchor="la", spacing=8):
    f = font(size)
    if "\n" in s:
        lines = s.split("\n")
        y = xy[1]
        for line in lines:
            draw.text((xy[0], y), line, font=f, fill=fill, anchor=anchor, stroke_width=bold, stroke_fill=fill)
            y += size + spacing
    else:
        draw.text(xy, s, font=f, fill=fill, anchor=anchor, stroke_width=bold, stroke_fill=fill)


def rounded(draw, box, r, fill, outline=None, width=1):
    draw.rounded_rectangle(box, radius=r, fill=fill, outline=outline, width=width)


def main():
    img = Image.new("RGB", (W, H), (232, 243, 255))
    px = img.load()
    # #E8F3FF → #F7FAFF 부드러운 대각선 그라디언트
    for y in range(H):
        for x in range(W):
            t = (x / W) * 0.6 + (y / H) * 0.4
            r = int(232 + (247 - 232) * t)
            g = int(243 + (250 - 243) * t)
            b = int(255 + (255 - 255) * t)
            px[x, y] = (r, g, b)

    overlay = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay)
    od.ellipse([560, -170, 1120, 390], fill=(49, 130, 246, 30))
    od.ellipse([-140, 330, 280, 760], fill=(49, 130, 246, 16))
    od.ellipse([430, 320, 700, 590], fill=(240, 68, 82, 12))
    img = Image.alpha_composite(img.convert("RGBA"), overlay).convert("RGB")
    d = ImageDraw.Draw(img)

    # 앱 아이콘(라운드)
    icon = Image.open(ICON).convert("RGB").resize((104, 104), Image.LANCZOS)
    mask = Image.new("L", (104, 104), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, 103, 103], radius=26, fill=255)
    img.paste(icon, (58, 54), mask)
    d = ImageDraw.Draw(img)

    # 이름 (10개 언어 중 대표 한국어 + 영어 부제)
    text(d, (58, 176), "초간단 퍼센트 계산기", 58, (25, 31, 40), bold=2)
    text(d, (62, 252), "숫자만 넣으면 바로 계산", 27, (49, 130, 246), bold=1)
    text(d, (62, 292), "할인 · 비율 · 증감률 · 역산 · 본전 수익률\n한 화면에서 입력 즉시, 원탭 복사·기록 저장", 20, (78, 89, 104), bold=0, spacing=8)

    # 기능 태그
    rounded(d, [60, 398, 240, 438], 21, (49, 130, 246))
    text(d, (150, 418), "6가지 계산 모드", 16, (255, 255, 255), bold=1, anchor="mm")
    rounded(d, [250, 398, 430, 438], 21, (255, 255, 255), outline=(187, 214, 254), width=2)
    text(d, (340, 418), "원탭 복사·기록", 16, (27, 100, 218), bold=1, anchor="mm")
    rounded(d, [440, 398, 576, 438], 21, (255, 255, 255), outline=(229, 232, 235), width=2)
    text(d, (508, 418), "10개 언어", 16, (78, 89, 104), bold=1, anchor="mm")

    # ── 오른쪽: 휴대폰 목업 안에 실제 앱 화면 ──
    if os.path.isfile(SHOT):
        shot = Image.open(SHOT).convert("RGB")
        ph_w = 296
        ph_h = int(ph_w * shot.height / shot.width)
        top = 22
        px0, py0, px1, py1 = 694, top, 694 + ph_w, top + ph_h
        shadow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        sd = ImageDraw.Draw(shadow)
        sd.rounded_rectangle([px0 - 2, py0 + 12, px1 + 2, py1 + 12], radius=38, fill=(25, 31, 40, 46))
        shadow = shadow.filter(ImageFilter.GaussianBlur(18))
        img = Image.alpha_composite(img.convert("RGBA"), shadow).convert("RGB")
        d = ImageDraw.Draw(img)
        rounded(d, [px0 - 8, py0 - 6, px1 + 8, py1 + 8], 38, (25, 31, 40))
        screen = shot.resize((ph_w - 12, int((ph_w - 12) * shot.height / shot.width)), Image.LANCZOS)
        smask = Image.new("L", screen.size, 0)
        ImageDraw.Draw(smask).rounded_rectangle([0, 0, screen.size[0] - 1, screen.size[1] - 1], radius=30, fill=255)
        img.paste(screen, (px0 + 6, py0 + 2), smask)
        d = ImageDraw.Draw(img)
    img.save(OUT)
    print("saved", OUT, img.size)


if __name__ == "__main__":
    main()
