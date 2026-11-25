import math
import os
from PIL import Image, ImageDraw, ImageFont

CANVAS_W = 1920
CANVAS_H = 1080
canvas = Image.new("RGB", (CANVAS_W, CANVAS_H), (10, 12, 16))
draw = ImageDraw.Draw(canvas)

try:
    font_hero = ImageFont.truetype("arial.ttf", 44)
    font_h1 = ImageFont.truetype("arial.ttf", 26)
    font_h2 = ImageFont.truetype("arial.ttf", 20)
    font_body = ImageFont.truetype("arial.ttf", 15)
    font_mono = ImageFont.truetype("consola.ttf", 16)
    font_small = ImageFont.truetype("arial.ttf", 13)
    font_tag = ImageFont.truetype("arial.ttf", 11)
except Exception:
    font_hero = font_h1 = font_h2 = font_body = font_mono = font_small = font_tag = ImageFont.load_default()

for r in range(400, 0, -10):
    alpha = int(25 * (1.0 - r / 400.0))
    draw.ellipse([CANVAS_W // 2 - r, -r // 2, CANVAS_W // 2 + r, r // 2], fill=(22, 27, 34))

draw.text((80, 50), "PARENTAL GUARD — INDUSTRIAL PRECISION & QUIET LUXURY UI", font=font_h1, fill=(241, 243, 245))
draw.text((80, 85), "Pixel-Perfect Architectural Mockups • Linear / Raycast / Apple Bento System • Zero Cartoon Blur", font=font_body, fill=(142, 144, 153))

def draw_phone_frame(ox, oy, w, h, title):
    draw.rounded_rectangle([ox, oy, ox + w, oy + h], radius=44, fill=(15, 18, 23), outline=(43, 49, 61), width=2)
    sx, sy, sw, sh = ox + 14, oy + 14, w - 28, h - 28
    draw.rounded_rectangle([sx, sy, sx + sw, sy + sh], radius=32, fill=(9, 10, 13))
    draw.rounded_rectangle([sx + sw // 2 - 50, sy + 10, sx + sw // 2 + 50, sy + 32], radius=11, fill=(15, 18, 23))
    draw.text((sx + 24, sy + 14), "9:41", font=font_tag, fill=(180, 186, 197))
    draw.text((sx + sw - 60, sy + 14), "5G  84%", font=font_tag, fill=(180, 186, 197))
    draw.text((ox + w // 2 - 120, oy + h + 15), title, font=font_h2, fill=(212, 175, 55))
    return sx, sy, sw, sh

# SCREEN 1: PARENT OVERVIEW
sx1, sy1, sw1, sh1 = draw_phone_frame(120, 140, 430, 860, "SCREEN 1: PARENT OVERVIEW")
draw.text((sx1 + 20, sy1 + 50), "GUARDIAN CONSOLE", font=font_tag, fill=(212, 175, 55))
draw.text((sx1 + 20, sy1 + 66), "Fleet Overview", font=font_h2, fill=(241, 243, 245))
draw.rounded_rectangle([sx1 + sw1 - 120, sy1 + 58, sx1 + sw1 - 20, sy1 + 84], radius=13, fill=(16, 28, 22), outline=(16, 185, 129), width=1)
draw.ellipse([sx1 + sw1 - 108, sy1 + 68, sx1 + sw1 - 100, sy1 + 76], fill=(16, 185, 129))
draw.text((sx1 + sw1 - 92, sy1 + 64), "LIVE SYNC", font=font_tag, fill=(16, 185, 129))

hy = sy1 + 105
hw = sw1 - 40
hh = 210
draw.rounded_rectangle([sx1 + 20, hy, sx1 + 20 + hw, hy + hh], radius=20, fill=(18, 22, 29), outline=(39, 46, 58), width=1)
draw.line([sx1 + 40, hy, sx1 + hw, hy], fill=(255, 255, 255), width=1)
draw.text((sx1 + 40, hy + 20), "TODAY'S SCREEN TIME", font=font_tag, fill=(142, 144, 153))
draw.text((sx1 + 40, hy + 38), "Alex's Galaxy S24", font=font_h2, fill=(241, 243, 245))

arc_cx, arc_cy, arc_r = sx1 + hw - 75, hy + 105, 55
draw.arc([arc_cx - arc_r, arc_cy - arc_r, arc_cx + arc_r, arc_cy + arc_r], 140, 400, fill=(35, 43, 59), width=10)
draw.arc([arc_cx - arc_r, arc_cy - arc_r, arc_cx + arc_r, arc_cy + arc_r], 140, 320, fill=(212, 175, 55), width=10)
draw.text((arc_cx - 24, arc_cy - 12), "68%", font=font_h2, fill=(241, 243, 245))

draw.text((sx1 + 40, hy + 80), "2h 45m", font=font_hero, fill=(241, 243, 245))
draw.text((sx1 + 40, hy + 135), "of 4h 00m daily limit  •  1h 15m left", font=font_small, fill=(142, 144, 153))
draw.rounded_rectangle([sx1 + 36, hy + 160, sx1 + hw + 4, hy + 195], radius=10, fill=(24, 30, 40), outline=(43, 52, 68), width=1)
draw.text((sx1 + 50, hy + 170), "Allowance:  30m    1h    2h   [4h]   6h", font=font_mono, fill=(212, 175, 55))

by = hy + hh + 16
bw = (hw - 12) // 2
bh = 120
draw.rounded_rectangle([sx1 + 20, by, sx1 + 20 + bw, by + bh], radius=16, fill=(18, 22, 29), outline=(39, 46, 58), width=1)
draw.text((sx1 + 34, by + 16), "DEVICE HEALTH", font=font_tag, fill=(142, 144, 153))
draw.text((sx1 + 34, by + 34), "84% Battery", font=font_h2, fill=(241, 243, 245))
draw.text((sx1 + 34, by + 60), "Charging • 18W", font=font_small, fill=(16, 185, 129))
draw.text((sx1 + 34, by + 86), "Home Wi-Fi (5GHz)", font=font_small, fill=(142, 144, 153))

draw.rounded_rectangle([sx1 + 20 + bw + 12, by, sx1 + 20 + hw, by + bh], radius=16, fill=(18, 22, 29), outline=(39, 46, 58), width=1)
draw.text((sx1 + 34 + bw + 12, by + 16), "FOCUS MODE", font=font_tag, fill=(142, 144, 153))
draw.text((sx1 + 34 + bw + 12, by + 34), "Study Preset", font=font_h2, fill=(241, 243, 245))
draw.rounded_rectangle([sx1 + 34 + bw + 12, by + 70, sx1 + hw + 6, by + 104], radius=8, fill=(35, 43, 59))
draw.text((sx1 + 44 + bw + 12, by + 79), "ACTIVATE 45m", font=font_tag, fill=(241, 243, 245))

ay = by + bh + 16
ah = 175
draw.rounded_rectangle([sx1 + 20, ay, sx1 + 20 + hw, ay + ah], radius=18, fill=(18, 22, 29), outline=(39, 46, 58), width=1)
draw.text((sx1 + 36, ay + 16), "TOP FOREGROUND APPS TODAY", font=font_tag, fill=(142, 144, 153))

apps = [
    ("YouTube", "1h 12m", 0.65, (239, 68, 68)),
    ("Duolingo", "48m", 0.42, (16, 185, 129)),
    ("Minecraft", "45m", 0.38, (245, 158, 11))
]
for i, (name, dur, pct, color) in enumerate(apps):
    row_y = ay + 42 + i * 42
    draw.rounded_rectangle([sx1 + 36, row_y, sx1 + 68, row_y + 32], radius=8, fill=(28, 35, 48))
    draw.text((sx1 + 46, row_y + 6), name[0], font=font_h2, fill=color)
    draw.text((sx1 + 80, row_y + 4), name, font=font_body, fill=(241, 243, 245))
    draw.text((sx1 + hw - 40, row_y + 4), dur, font=font_mono, fill=(180, 186, 197))
    draw.rounded_rectangle([sx1 + 80, row_y + 24, sx1 + hw - 5, row_y + 28], radius=2, fill=(35, 43, 59))
    draw.rounded_rectangle([sx1 + 80, row_y + 24, sx1 + 80 + int((hw - 85) * pct), row_y + 28], radius=2, fill=color)

ny = sy1 + sh1 - 70
draw.rounded_rectangle([sx1 + 30, ny, sx1 + sw1 - 30, ny + 56], radius=28, fill=(18, 22, 29), outline=(43, 52, 68), width=1)
nav_items = ["Overview", "Rules", "Safety", "Live", "More"]
for i, item in enumerate(nav_items):
    ix = sx1 + 40 + i * 66
    if i == 0:
        draw.rounded_rectangle([ix - 6, ny + 10, ix + 56, ny + 46], radius=18, fill=(35, 43, 59))
        draw.text((ix + 2, ny + 20), item, font=font_tag, fill=(212, 175, 55))
    else:
        draw.text((ix + 2, ny + 20), item, font=font_tag, fill=(142, 144, 153))

# SCREEN 2: CHILD COMPANION
sx2, sy2, sw2, sh2 = draw_phone_frame(600, 140, 430, 860, "SCREEN 2: CHILD COMPANION")
draw.text((sx2 + 20, sy2 + 50), "ACTIVE SHIELD", font=font_tag, fill=(16, 185, 129))
draw.text((sx2 + 20, sy2 + 66), "Protected Companion", font=font_h2, fill=(241, 243, 245))

cy = sy2 + 105
cw = sw2 - 40
ch = 190
draw.rounded_rectangle([sx2 + 20, cy, sx2 + 20 + cw, cy + ch], radius=22, fill=(16, 26, 20), outline=(22, 64, 46), width=1)
draw.ellipse([sx2 + cw // 2 - 10, cy + 20, sx2 + cw // 2 + 50, cy + 80], outline=(16, 185, 129), width=2)
draw.text((sx2 + cw // 2 + 10, cy + 38), "OK", font=font_h1, fill=(16, 185, 129))
draw.text((sx2 + cw // 2 - 90, cy + 95), "Device Monitored & Safe", font=font_h2, fill=(241, 243, 245))
draw.text((sx2 + cw // 2 - 100, cy + 125), "Managed by: parent@family.com", font=font_small, fill=(142, 180, 160))
draw.text((sx2 + cw // 2 - 110, cy + 150), "Tamper-Proof • Anti-Uninstall Active", font=font_tag, fill=(16, 185, 129))

ty = cy + ch + 16
th = 135
draw.rounded_rectangle([sx2 + 20, ty, sx2 + 20 + cw, ty + th], radius=18, fill=(18, 22, 29), outline=(39, 46, 58), width=1)
draw.text((sx2 + 36, ty + 16), "MY SCREEN TIME REMAINING", font=font_tag, fill=(142, 144, 153))
draw.text((sx2 + 36, ty + 36), "1h 15m Left", font=font_h1, fill=(241, 243, 245))
draw.text((sx2 + cw - 65, ty + 42), "of 4h 00m", font=font_small, fill=(142, 144, 153))
draw.rounded_rectangle([sx2 + 36, ty + 75, sx2 + cw + 4, ty + 87], radius=6, fill=(35, 43, 59))
draw.rounded_rectangle([sx2 + 36, ty + 75, sx2 + 36 + int((cw - 32) * 0.68), ty + 87], radius=6, fill=(212, 175, 55))
draw.text((sx2 + 36, ty + 102), "Bedtime Lock will activate at 9:30 PM", font=font_small, fill=(142, 144, 153))

ey = ty + th + 16
eh = 125
draw.rounded_rectangle([sx2 + 20, ey, sx2 + 20 + cw, ey + eh], radius=18, fill=(32, 16, 18), outline=(80, 28, 32), width=1)
draw.rounded_rectangle([sx2 + 36, ey + 18, sx2 + cw + 4, ey + 64], radius=14, fill=(225, 29, 72))
draw.text((sx2 + cw // 2 - 95, ey + 28), "EMERGENCY SOS ALERT", font=font_h2, fill=(255, 255, 255))
draw.rounded_rectangle([sx2 + 36, ey + 74, sx2 + cw + 4, ey + 110], radius=10, fill=(24, 28, 36), outline=(225, 29, 72), width=1)
draw.text((sx2 + cw // 2 - 60, ey + 82), "Direct Call (112)", font=font_body, fill=(251, 113, 133))

ky = ey + eh + 16
kh = 140
draw.rounded_rectangle([sx2 + 20, ky, sx2 + 20 + cw, ky + kh], radius=18, fill=(18, 22, 29), outline=(39, 46, 58), width=1)
draw.text((sx2 + 36, ky + 16), "REQUEST EXTENSION & CHORES", font=font_tag, fill=(142, 144, 153))
draw.text((sx2 + 36, ky + 36), "Need time for schoolwork?", font=font_body, fill=(241, 243, 245))
chips = ["+15 mins", "+30 mins", "+1 hour"]
for i, chip in enumerate(chips):
    cx = sx2 + 36 + i * 95
    draw.rounded_rectangle([cx, ky + 65, cx + 85, ky + 95], radius=8, fill=(28, 35, 48), outline=(43, 52, 68), width=1)
    draw.text((cx + 12, ky + 72), chip, font=font_tag, fill=(212, 175, 55))
draw.rounded_rectangle([sx2 + 36, ky + 105, sx2 + cw + 4, ky + 130], radius=6, fill=(35, 43, 59))
draw.text((sx2 + 48, ky + 110), "Completed: Finished math assignment (+30m reward)", font=font_tag, fill=(16, 185, 129))

# RIGHT COLUMN DETAILS
px = 1080
py = 140
pw = 760
ph = 860
draw.rounded_rectangle([px, py, px + pw, py + ph], radius=28, fill=(15, 18, 23), outline=(43, 49, 61), width=1)
draw.text((px + 36, py + 36), "THE 4 CORE DESIGN TENETS", font=font_h2, fill=(212, 175, 55))

tenets = [
    ("1. High-Density Bento Grid Hierarchy", "Asymmetrical modular cards (2-column mobile structure) with strict visual hierarchy. Replaces monotonous single-column text dumps with distinct data modules (Hero Metric, 2-column Telemetry, Foreground App List)."),
    ("2. Real Materials: Carbon, Slate & Hairline Titanium", "Eliminates cartoonish bright mesh blurs and childish plastic overlays. Surfaces use cold dark slate (#0F1217, #161B22) with 1px razor-sharp titanium borders (rgba(255,255,255,0.08)) and directional light catches."),
    ("3. Strict Optical Spacing & Typography Calibration", "Engineered 4pt/8pt spatial rhythm (12px dense gaps, 16px card padding, 24px section margins). Typography uses tight letter-spacing (-0.02em for display headers) and tabular monospaced numbers for stats."),
    ("4. Calibrated Semantic Signals (WCAG AAA)", "Restrained color discipline: 90% of the UI remains in balanced Slate and Titanium. Gold/Emerald/Crimson are reserved strictly for active telemetry, battery health, and emergency alerts.")
]

for i, (head, desc) in enumerate(tenets):
    ty = py + 80 + i * 115
    draw.text((px + 36, ty), head, font=font_h2, fill=(241, 243, 245))
    words = desc.split(" ")
    lines = []
    cur = ""
    for w in words:
        if len(cur + " " + w) < 70:
            cur += " " + w
        else:
            lines.append(cur.strip())
            cur = w
    if cur:
        lines.append(cur.strip())
    for j, line in enumerate(lines):
        draw.text((px + 36, ty + 30 + j * 20), line, font=font_body, fill=(142, 144, 153))

draw.text((px + 36, py + 560), "5 ULTRA-LUXURY PALETTES INCLUDED", font=font_h2, fill=(212, 175, 55))
palettes = [
    ("Obsidian & Champagne", "Private Client / Ultra Banking", [(9, 10, 13), (22, 27, 34), (212, 175, 55), (142, 144, 153)]),
    ("Abyssal Pine & Mint", "Bioluminescent Forest Wealth", [(5, 14, 11), (12, 28, 22), (46, 230, 155), (134, 168, 150)]),
    ("Titanium Slate & Cobalt", "Institutional Tech Precision", [(6, 10, 20), (14, 23, 43), (59, 130, 246), (150, 170, 210)]),
    ("Cosmic Royal Violet", "Linear-style Cyber-Luxury", [(8, 4, 18), (22, 11, 40), (167, 139, 250), (188, 165, 230)]),
    ("Alabaster Cashmere & Bronze", "Editorial Light Mode Minimal", [(247, 246, 242), (239, 236, 230), (150, 120, 80), (20, 19, 18)])
]

for i, (pname, pvibe, colors) in enumerate(palettes):
    prow_y = py + 605 + i * 46
    draw.text((px + 36, prow_y), pname, font=font_body, fill=(241, 243, 245))
    draw.text((px + 36, prow_y + 18), pvibe, font=font_tag, fill=(142, 144, 153))
    for k, col in enumerate(colors):
        draw.rounded_rectangle([px + 450 + k * 42, prow_y + 4, px + 482 + k * 42, prow_y + 32], radius=6, fill=col, outline=(43, 52, 68), width=1)

output_path = "Industrial-Precision-Mockup.png"
canvas.save(output_path, "PNG")
print(f"Mockup image saved to {output_path}")
