#!/usr/bin/env python3
"""초간단 퍼센트 계산기 런처 아이콘·스토어 아이콘 생성 (PIL).

아이콘 원본: downloads/percent-calc-icons/01-blue-glossy-percent.png
(파란 3D 라운드 사각형 + 흰 % 기호 — 사용자가 고른 1번 시안)

- 적응형 아이콘: foreground = 흰 % 글리프(깔끔하게 크롭), background = #3182F6 → #E8F3FF 그라디언트
- 레거시 ic_launcher: 원본 파란 라운드 사각형을 정사각 크롭
- 스토어 아이콘 512×512: 파란 배경 + 크롭 아이콘 합성(RGB, 투명 없음)
"""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")
OUT_STORE = "/workspace/downloads/percent-calc-store-v1.0.0"
SRC = "/workspace/downloads/percent-calc-icons/01-blue-glossy-percent.png"
PREVIEW_DIR = "/workspace/tmp/percent-calc-icon-preview"

# 원본에서 파란 라운드 사각형의 실측 경계 (left, top, right, bottom)
SQ_L, SQ_T, SQ_R, SQ_B = 205, 205, 819, 819
CORNER_FRAC = 0.236  # 라운드 모서리 반지름 / 한 변

ADAPTIVE_CANVAS_DP = 108.0
ADAPTIVE_GLYPH_DP = 58.0  # 안전 영역(지름 66dp) 안에 들어오도록

BG_START = "#3182F6"   # (49, 130, 246)
BG_END = "#E8F3FF"     # (232, 243, 255)
BG_START_RGB = (49, 130, 246)
BG_END_RGB = (232, 243, 255)


def load_square():
    im = Image.open(SRC).convert("RGB")
    return im.crop((SQ_L, SQ_T, SQ_R, SQ_B))


def rounded_mask(size, radius_frac=CORNER_FRAC, kind="rounded"):
    s4 = size * 4
    m = Image.new("L", (s4, s4), 0)
    d = ImageDraw.Draw(m)
    if kind == "circle":
        d.ellipse([0, 0, s4 - 1, s4 - 1], fill=255)
    else:
        d.rounded_rectangle([0, 0, s4 - 1, s4 - 1], radius=int(s4 * radius_frac), fill=255)
    return m.resize((size, size), Image.LANCZOS)


def make_legacy(square, size, kind="rounded"):
    img = square.resize((size, size), Image.LANCZOS).convert("RGBA")
    img.putalpha(rounded_mask(size, kind=kind))
    return img


def glyph_alpha(square, size):
    """파란 사각형 안의 흰 % 글리프만 알파로 뽑는다(테두리·모서리는 제외)."""
    im = square.resize((size, size), Image.LANCZOS).convert("RGB")
    a = np.asarray(im).astype(np.float32)
    mn = a.min(axis=2)
    # 내부 영역만 — 가장자리 하이라이트/모서리 여백을 잘라낸다
    inset = int(size * 0.105)
    inner = Image.new("L", (size, size), 0)
    ImageDraw.Draw(inner).rounded_rectangle(
        [inset, inset, size - 1 - inset, size - 1 - inset],
        radius=int(size * 0.19), fill=255,
    )
    inner_a = np.asarray(inner).astype(np.float32) / 255.0
    # 밝기(흰색에 가까울수록 1) — 파란 배경(최소 채널 ~50)과 그림자(최소 채널 ~25)는 0
    alpha = np.clip((mn - 140.0) / (205.0 - 140.0), 0.0, 1.0)
    alpha *= inner_a
    al = Image.fromarray((alpha * 255.0 + 0.5).astype(np.uint8), "L")
    # 미세 잡음 제거 + 가장자리 부드럽게
    al = al.filter(ImageFilter.MedianFilter(3))
    al = al.filter(ImageFilter.GaussianBlur(max(0.6, size / 600.0)))
    return al


def glyph_bbox(alpha):
    arr = np.asarray(alpha)
    ys, xs = np.where(arr > 24)
    if len(xs) == 0:
        return 0, 0, alpha.width, alpha.height
    return int(xs.min()), int(ys.min()), int(xs.max()) + 1, int(ys.max()) + 1


def make_glyph_layer(canvas_px, color=(255, 255, 255)):
    """108dp 캔버스 가운데에 % 글리프를 58dp 크기로 배치."""
    # 큰 해상도에서 글리프 알파를 뽑은 뒤 잘라 크기를 맞춘다
    work = 1024
    sq = load_square().resize((work, work), Image.LANCZOS)
    al = glyph_alpha(sq, work)
    x0, y0, x1, y1 = glyph_bbox(al)
    crop = al.crop((x0, y0, x1, y1))
    gw, gh = crop.size
    target = int(round(canvas_px * ADAPTIVE_GLYPH_DP / ADAPTIVE_CANVAS_DP))
    scale = target / max(gw, gh)
    nw, nh = max(1, int(round(gw * scale))), max(1, int(round(gh * scale)))
    crop = crop.resize((nw, nh), Image.LANCZOS)
    out = Image.new("RGBA", (canvas_px, canvas_px), (0, 0, 0, 0))
    layer = Image.new("RGBA", (nw, nh), color + (255,))
    layer.putalpha(crop)
    out.alpha_composite(layer, ((canvas_px - nw) // 2, (canvas_px - nh) // 2))
    return out


def bg_gradient(size):
    """ic_launcher_background.xml 과 같은 대각선 그라디언트(앞 절반 #3182F6 → 뒤 절반 #E8F3FF)."""
    c0 = np.array(BG_START_RGB, dtype=np.float32)
    c1 = np.array(BG_END_RGB, dtype=np.float32)
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    t = (xx + yy) / (2.0 * (size - 1))
    u = np.clip((t - 0.5) / 0.5, 0.0, 1.0)
    arr = c0 + (c1 - c0) * u[..., None]
    return Image.fromarray(arr.clip(0, 255).astype(np.uint8), "RGB").convert("RGBA")


def write_adaptive_xml():
    xml = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome" />
</adaptive-icon>
"""
    d = os.path.join(RES, "mipmap-anydpi-v26")
    os.makedirs(d, exist_ok=True)
    for name in ("ic_launcher.xml", "ic_launcher_round.xml"):
        with open(os.path.join(d, name), "w", encoding="utf-8") as f:
            f.write(xml)

    bg = f"""<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <!-- 파란 그라디언트(확정 아이콘 팔레트): 좌상단·중앙 {BG_START} → 우하단 {BG_END} -->
    <path android:pathData="M0,0h108v108h-108z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="linear"
                android:startX="0"
                android:startY="0"
                android:centerX="54"
                android:centerY="54"
                android:endX="108"
                android:endY="108"
                android:startColor="{BG_START}"
                android:centerColor="{BG_START}"
                android:endColor="{BG_END}" />
        </aapt:attr>
    </path>
</vector>
"""
    dd = os.path.join(RES, "drawable")
    os.makedirs(dd, exist_ok=True)
    with open(os.path.join(dd, "ic_launcher_background.xml"), "w", encoding="utf-8") as f:
        f.write(bg)


def main():
    square = load_square()
    densities = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
    for name, scale in densities.items():
        folder = os.path.join(RES, f"mipmap-{name}")
        os.makedirs(folder, exist_ok=True)
        legacy = int(round(48 * scale))
        fg = int(round(ADAPTIVE_CANVAS_DP * scale))
        make_legacy(square, legacy, "rounded").save(os.path.join(folder, "ic_launcher.png"), optimize=True)
        make_legacy(square, legacy, "circle").save(os.path.join(folder, "ic_launcher_round.png"), optimize=True)
        make_glyph_layer(fg).save(os.path.join(folder, "ic_launcher_foreground.png"), optimize=True)
        make_glyph_layer(fg).save(os.path.join(folder, "ic_launcher_monochrome.png"), optimize=True)

    write_adaptive_xml()

    # Play 스토어 512 아이콘 — 파란 배경 위에 크롭 아이콘(모서리는 같은 파랑으로 채운 정사각, 투명 없음)
    os.makedirs(OUT_STORE, exist_ok=True)
    bg512 = Image.new("RGBA", (512, 512), BG_START_RGB + (255,))
    icon = make_legacy(square, 512, "rounded")
    icon512 = Image.alpha_composite(bg512, icon).convert("RGB")
    icon512.save(os.path.join(OUT_STORE, "icon-512.png"), optimize=True)
    docs_icon = os.path.join(ROOT, "docs", "icon-512.png")
    if os.path.isdir(os.path.dirname(docs_icon)):
        icon512.save(docs_icon, optimize=True)

    # 미리보기(라운드·원형·모노크롬)
    os.makedirs(PREVIEW_DIR, exist_ok=True)
    canvas = 432
    bg = bg_gradient(canvas)
    fg_layer = make_glyph_layer(canvas)
    comp = Image.alpha_composite(bg, fg_layer)
    for kind in ("rounded", "circle"):
        m = rounded_mask(canvas, kind=kind)
        out = Image.new("RGBA", (canvas, canvas), (242, 244, 246, 255))
        out.paste(comp, (0, 0), m)
        out.save(os.path.join(PREVIEW_DIR, f"preview_{kind}.png"))
    out = Image.new("RGBA", (canvas, canvas), (24, 24, 28, 255))
    tint = Image.new("RGBA", (canvas, canvas), (214, 232, 255, 255))
    tint.putalpha(fg_layer.split()[3])
    Image.alpha_composite(out, tint).save(os.path.join(PREVIEW_DIR, "preview_monochrome.png"))
    # 레거시 48dp 미리보기
    make_legacy(square, 192, "rounded").save(os.path.join(PREVIEW_DIR, "preview_legacy.png"))
    print("icons done")


if __name__ == "__main__":
    main()
