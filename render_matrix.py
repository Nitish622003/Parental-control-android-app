import math
import os
from PIL import Image, ImageDraw, ImageFont

# Set up ultra-wide presentation board: 3840 x 2160 (4K resolution)
# Shows 5 distinct screens across 4 distinct design archetypes and multiple scenarios!
CANVAS_W = 3840
CANVAS_H = 2160
canvas = Image.new("RGB", (CANVAS_W, CANVAS_H), (10, 12, 16))
draw = ImageDraw.Draw(canvas)

# Fonts
try:
    font_hero_big = ImageFont.truetype("arial.ttf", 64)
    font_hero = ImageFont.truetype("arial.ttf", 44)
    font_h1 = ImageFont.truetype("arial.ttf", 30)
    font_h2 = ImageFont.truetype("arial.ttf", 22)
    font_body = ImageFont.truetype("arial.ttf", 16)
    font_mono = ImageFont.truetype("consola.ttf", 18)
    font_small = ImageFont.truetype("arial.ttf", 14)
    font_tag = ImageFont.truetype("arial.ttf", 12)
except Exception:
    font_hero_big = font_hero = font_h1 = font_h2 = font_body = font_mono = font_small = font_tag = ImageFont.load_default()

# ═══════════════════════════════════════════════════════════════
# BOARD HEADER
# ═══════════════════════════════════════════════════════════════
draw.text((100, 60), "PARENTAL GUARD — MULTI-SCENARIO & MULTI-STYLE ARCHITECTURAL MATRIX", font=font_hero_big, fill=(241, 243, 245))
draw.text((100, 140), "Compare 4 Distinct Design Styles & 5 Real-World Scenarios • Choose Your Preferred Visual Direction", font=font_h1, fill=(142, 144, 153))

# Phone frame renderer
def draw_phone_frame(ox, oy, w, h, style_tag, screen_title, bg_color=(9, 10, 13), border_color=(43, 49, 61), is_light=False):
    # Outer device bezel
    draw.rounded_rectangle([ox, oy, ox + w, oy + h], radius=48, fill=(18, 22, 28) if not is_light else (225, 225, 230), outline=border_color, width=2)
    sx, sy, sw, sh = ox + 14, oy + 14, w - 28, h - 28
    draw.rounded_rectangle([sx, sy, sx + sw, sy + sh], radius=36, fill=bg_color)

    # Dynamic Island / Notch
    island_col = (18, 22, 28) if not is_light else (200, 200, 205)
    draw.rounded_rectangle([sx + sw // 2 - 55, sy + 12, sx + sw // 2 + 55, sy + 36], radius=12, fill=island_col)

    # Status bar
    txt_col = (180, 186, 197) if not is_light else (80, 85, 95)
    draw.text((sx + 26, sy + 16), "9:41", font=font_tag, fill=txt_col)
    draw.text((sx + sw - 65, sy + 16), "5G  84%", font=font_tag, fill=txt_col)

    # Header tag above phone
    draw.text((ox + 10, oy - 45), style_tag, font=font_tag, fill=(212, 175, 55) if not is_light else (150, 120, 80))
    draw.text((ox + 10, oy - 25), screen_title, font=font_h2, fill=(241, 243, 245))
    return sx, sy, sw, sh

# 5 Devices across top and bottom rows
# Device width = 450, height = 900
DW = 450
DH = 900

# ═══════════════════════════════════════════════════════════════
# DESIGN STYLE 1: "LINEAR / RAYCAST" OBSIDIAN BENTO (Parent Dashboard)
# ═══════════════════════════════════════════════════════════════
sx1, sy1, sw1, sh1 = draw_phone_frame(100, 270, DW, DH, "STYLE 1: INDUSTRIAL PRECISION (LINEAR / RAYCAST)", "Scenario A: Parent Fleet Overview")

draw.text((sx1 + 24, sy1 + 52), "PARENT PORTAL", font=font_tag, fill=(212, 175, 55))
draw.text((sx1 + 24, sy1 + 68), "Executive Console", font=font_h2, fill=(241, 243, 245))
# Online Status Pill
draw.rounded_rectangle([sx1 + sw1 - 125, sy1 + 60, sx1 + sw1 - 24, sy1 + 86], radius=13, fill=(16, 28, 22), outline=(16, 185, 129), width=1)
draw.ellipse([sx1 + sw1 - 112, sy1 + 70, sx1 + sw1 - 104, sy1 + 78], fill=(16, 185, 129))
draw.text((sx1 + sw1 - 96, sy1 + 66), "LIVE SYNC", font=font_tag, fill=(16, 185, 129))

# Hero Screen Time Bento
hy = sy1 + 108
hw = sw1 - 48
hh = 215
draw.rounded_rectangle([sx1 + 24, hy, sx1 + 24 + hw, hy + hh], radius=20, fill=(18, 22, 29), outline=(39, 46, 58), width=1)
draw.line([sx1 + 44, hy, sx1 + hw, hy], fill=(255, 255, 255), width=1)
draw.text((sx1 + 42, hy + 20), "TODAY'S SCREEN TIME", font=font_tag, fill=(142, 144, 153))
draw.text((sx1 + 42, hy + 38), "Alex's Galaxy S24 Ultra", font=font_h2, fill=(241, 243, 245))

# Progress Arc
arc_cx, arc_cy, arc_r = sx1 + hw - 75, hy + 105, 55
draw.arc([arc_cx - arc_r, arc_cy - arc_r, arc_cx + arc_r, arc_cy + arc_r], 140, 400, fill=(35, 43, 59), width=11)
draw.arc([arc_cx - arc_r, arc_cy - arc_r, arc_cx + arc_r, arc_cy + arc_r], 140, 320, fill=(212, 175, 55), width=11)
draw.text((arc_cx - 24, arc_cy - 12), "68%", font=font_h2, fill=(241, 243, 245))

draw.text((sx1 + 42, hy + 82), "2h 45m", font=font_hero, fill=(241, 243, 245))
draw.text((sx1 + 42, hy + 138), "of 4h 00m limit  •  1h 15m left", font=font_small, fill=(142, 144, 153))

draw.rounded_rectangle([sx1 + 38, hy + 165, sx1 + hw + 8, hy + 200], radius=10, fill=(24, 30, 40), outline=(43, 52, 68), width=1)
draw.text((sx1 + 52, hy + 175), "Allowance:  30m    1h    2h   [4h]   6h", font=font_mono, fill=(212, 175, 55))

# 2-Col Bento Row
by = hy + hh + 16
bw = (hw - 12) // 2
bh = 125
draw.rounded_rectangle([sx1 + 24, by, sx1 + 24 + bw, by + bh], radius=16, fill=(18, 22, 29), outline=(39, 46, 58), width=1)
draw.text((sx1 + 38, by + 16), "DEVICE HEALTH", font=font_tag, fill=(142, 144, 153))
draw.text((sx1 + 38, by + 34), "84% Battery", font=font_h2, fill=(241, 243, 245))
draw.text((sx1 + 38, by + 62), "Fast Charging (18W)", font=font_small, fill=(16, 185, 129))
draw.text((sx1 + 38, by + 88), "Home 5GHz Wi-Fi", font=font_small, fill=(142, 144, 153))

draw.rounded_rectangle([sx1 + 24 + bw + 12, by, sx1 + 24 + hw, by + bh], radius=16, fill=(18, 22, 29), outline=(39, 46, 58), width=1)
draw.text((sx1 + 38 + bw + 12, by + 16), "STUDY FOCUS", font=font_tag, fill=(142, 144, 153))
draw.text((sx1 + 38 + bw + 12, by + 34), "Distraction Lock", font=font_h2, fill=(241, 243, 245))
draw.rounded_rectangle([sx1 + 38 + bw + 12, by + 74, sx1 + hw + 10, by + 108], radius=8, fill=(35, 43, 59))
draw.text((sx1 + 48 + bw + 12, by + 83), "LOCK PHONE 45m", font=font_tag, fill=(241, 243, 245))

# Top Apps Row
ay = by + bh + 16
ah = 180
draw.rounded_rectangle([sx1 + 24, ay, sx1 + 24 + hw, ay + ah], radius=18, fill=(18, 22, 29), outline=(39, 46, 58), width=1)
draw.text((sx1 + 40, ay + 16), "ACTIVE FOREGROUND USAGE", font=font_tag, fill=(142, 144, 153))
apps = [("YouTube", "1h 12m", 0.65, (239, 68, 68)), ("Duolingo", "48m", 0.42, (16, 185, 129)), ("Roblox", "45m", 0.38, (245, 158, 11))]
for i, (name, dur, pct, color) in enumerate(apps):
    ry = ay + 42 + i * 44
    draw.rounded_rectangle([sx1 + 40, ry, sx1 + 72, ry + 32], radius=8, fill=(28, 35, 48))
    draw.text((sx1 + 50, ry + 6), name[0], font=font_h2, fill=color)
    draw.text((sx1 + 84, ry + 4), name, font=font_body, fill=(241, 243, 245))
    draw.text((sx1 + hw - 35, ry + 4), dur, font=font_mono, fill=(180, 186, 197))
    draw.rounded_rectangle([sx1 + 84, ry + 25, sx1 + hw + 2, ry + 29], radius=2, fill=(35, 43, 59))
    draw.rounded_rectangle([sx1 + 84, ry + 25, sx1 + 84 + int((hw - 85) * pct), ry + 29], radius=2, fill=color)

# Bottom Nav
ny = sy1 + sh1 - 74
draw.rounded_rectangle([sx1 + 30, ny, sx1 + sw1 - 30, ny + 58], radius=28, fill=(18, 22, 29), outline=(43, 52, 68), width=1)
nav_items = ["Overview", "Rules", "Safety", "Live", "More"]
for i, item in enumerate(nav_items):
    ix = sx1 + 44 + i * 70
    if i == 0:
        draw.rounded_rectangle([ix - 6, ny + 10, ix + 58, ny + 48], radius=18, fill=(35, 43, 59))
        draw.text((ix + 2, ny + 22), item, font=font_tag, fill=(212, 175, 55))
    else:
        draw.text((ix + 2, ny + 22), item, font=font_tag, fill=(142, 144, 153))


# ═══════════════════════════════════════════════════════════════
# DESIGN STYLE 2: "DEEP CYBER-LUXURY" (Rules & App Manager)
# ═══════════════════════════════════════════════════════════════
sx2, sy2, sw2, sh2 = draw_phone_frame(600, 270, DW, DH, "STYLE 2: CYBER-SECURITY OBSIDIAN", "Scenario B: Rules & App Restrictions", bg_color=(8, 10, 18), border_color=(38, 48, 70))

draw.text((sx2 + 24, sy2 + 52), "SECURITY RULES", font=font_tag, fill=(59, 130, 246))
draw.text((sx2 + 24, sy2 + 68), "App & Category Policy", font=font_h2, fill=(241, 243, 245))

# Category Allowance Carousel Card
ry = sy2 + 108
rw = sw2 - 48
rh = 150
draw.rounded_rectangle([sx2 + 24, ry, sx2 + 24 + rw, ry + rh], radius=20, fill=(14, 18, 32), outline=(32, 45, 75), width=1)
draw.text((sx2 + 40, ry + 18), "CATEGORY QUOTAS (DAILY CAP)", font=font_tag, fill=(140, 160, 200))

cats = [("Gaming", "45m / 1h", (244, 63, 94)), ("Social Media", "30m / 30m [MAX]", (239, 68, 68)), ("Education", "1h 10m / 2h", (16, 185, 129))]
for i, (cname, climit, ccol) in enumerate(cats):
    cy = ry + 44 + i * 32
    draw.text((sx2 + 40, cy), cname, font=font_body, fill=(241, 243, 245))
    draw.text((sx2 + rw - 75, cy), climit, font=font_mono, fill=ccol)

# Web Safety & SafeSearch Card
wy = ry + rh + 16
wh = 145
draw.rounded_rectangle([sx2 + 24, wy, sx2 + 24 + rw, wy + wh], radius=20, fill=(14, 18, 32), outline=(32, 45, 75), width=1)
draw.text((sx2 + 40, wy + 18), "SAFE BROWSER FILTERING", font=font_tag, fill=(140, 160, 200))
draw.text((sx2 + 40, wy + 38), "Strict Google & YouTube SafeSearch", font=font_h2, fill=(241, 243, 245))
# Toggle
draw.rounded_rectangle([sx2 + rw - 25, wy + 38, sx2 + rw + 20, wy + 62], radius=12, fill=(16, 185, 129))
draw.ellipse([sx2 + rw - 2, wy + 41, sx2 + rw + 17, wy + 59], fill=(255, 255, 255))
draw.text((sx2 + 40, wy + 72), "Blacklist: 24 URLs blocked (Adult, Gambling, Violence)", font=font_small, fill=(142, 144, 153))
draw.rounded_rectangle([sx2 + 40, wy + 98, sx2 + rw + 10, wy + 128], radius=8, fill=(20, 26, 46))
draw.text((sx2 + 55, wy + 106), "+ Add Blocked Domain (e.g. tiktok.com)", font=font_tag, fill=(59, 130, 246))

# App List with Instant Block Toggles
ly = wy + wh + 16
lh = 260
draw.rounded_rectangle([sx2 + 24, ly, sx2 + 24 + rw, ly + lh], radius=20, fill=(14, 18, 32), outline=(32, 45, 75), width=1)
draw.text((sx2 + 40, ly + 18), "DETECTED INSTALLED APPS (42)", font=font_tag, fill=(140, 160, 200))

app_items = [
    ("Instagram", "Social", "BLOCKED", (244, 63, 94), False),
    ("Roblox", "Game", "30m Limit", (245, 158, 11), True),
    ("Duolingo", "Edu", "Unlimited", (16, 185, 129), True),
    ("Discord", "Chat", "BLOCKED", (244, 63, 94), False),
]
for i, (aname, acat, astat, acol, aactive) in enumerate(app_items):
    ay = ly + 46 + i * 50
    draw.rounded_rectangle([sx2 + 40, ay, sx2 + 74, ay + 36], radius=8, fill=(24, 32, 56))
    draw.text((sx2 + 52, ay + 8), aname[0], font=font_h2, fill=(241, 243, 245))
    draw.text((sx2 + 86, ay + 4), aname, font=font_body, fill=(241, 243, 245))
    draw.text((sx2 + 86, ay + 22), acat + " • " + astat, font=font_tag, fill=acol)
    # Switch
    sw_col = (16, 185, 129) if aactive else (80, 28, 32)
    draw.rounded_rectangle([sx2 + rw - 15, ay + 6, sx2 + rw + 20, ay + 28], radius=11, fill=sw_col)
    knob_x = (sx2 + rw + 2) if aactive else (sx2 + rw - 12)
    draw.ellipse([knob_x, ay + 9, knob_x + 16, ay + 25], fill=(255, 255, 255))


# ═══════════════════════════════════════════════════════════════
# DESIGN STYLE 3: "TACTICAL AVIONICS / RADAR" (Live GPS & Geofencing)
# ═══════════════════════════════════════════════════════════════
sx3, sy3, sw3, sh3 = draw_phone_frame(1100, 270, DW, DH, "STYLE 3: TACTICAL AVIONICS & RADAR", "Scenario C: Live Safety Map & Overspeed", bg_color=(6, 14, 18), border_color=(20, 52, 60))

draw.text((sx3 + 24, sy3 + 52), "REAL-TIME TELEMETRY", font=font_tag, fill=(6, 182, 212))
draw.text((sx3 + 24, sy3 + 68), "Live GPS & Driving Safety", font=font_h2, fill=(241, 243, 245))

# Simulated Map Viewport Card
my = sy3 + 108
mw = sw3 - 48
mh = 310
draw.rounded_rectangle([sx3 + 24, my, sx3 + 24 + mw, my + mh], radius=20, fill=(10, 22, 28), outline=(24, 60, 72), width=1)

# Map gridlines
for gx in range(sx3 + 50, sx3 + mw, 60):
    draw.line([gx, my + 10, gx, my + mh - 10], fill=(16, 36, 46), width=1)
for gy in range(my + 30, my + mh, 60):
    draw.line([sx3 + 34, gy, sx3 + mw + 14, gy], fill=(16, 36, 46), width=1)

# Geofence Circle (Home Safe Zone)
draw.ellipse([sx3 + 80, my + 60, sx3 + 220, my + 200], fill=(6, 182, 212, 30), outline=(6, 182, 212), width=2)
draw.text((sx3 + 105, my + 120), "Home Safe Zone", font=font_tag, fill=(6, 182, 212))

# Child Pin (School)
draw.ellipse([sx3 + 260, my + 140, sx3 + 300, my + 180], fill=(244, 63, 94))
draw.ellipse([sx3 + 272, my + 152, sx3 + 288, my + 168], fill=(255, 255, 255))
draw.text((sx3 + 245, my + 190), "Lincoln Middle School", font=font_tag, fill=(241, 243, 245))
draw.text((sx3 + 265, my + 208), "Inside Safe Zone", font=font_tag, fill=(16, 185, 129))

# Live Speed Badge
draw.rounded_rectangle([sx3 + 40, my + 250, sx3 + 210, my + 295], radius=12, fill=(15, 32, 42), outline=(32, 80, 96), width=1)
draw.text((sx3 + 55, my + 258), "SPEED: 0 km/h (Stationary)", font=font_tag, fill=(6, 182, 212))
draw.text((sx3 + 55, my + 274), "Accuracy: ±4 meters (GPS Locked)", font=font_tag, fill=(142, 144, 153))

# Driving & Overspeed Alert Card
dy = my + mh + 16
dh = 160
draw.rounded_rectangle([sx3 + 24, dy, sx3 + 24 + mw, dy + dh], radius=20, fill=(10, 22, 28), outline=(24, 60, 72), width=1)
draw.text((sx3 + 40, dy + 18), "HIGH-SPEED DETECTION SHIELD", font=font_tag, fill=(244, 63, 94))
draw.text((sx3 + 40, dy + 36), "Over-Speed Alert Threshold", font=font_h2, fill=(241, 243, 245))
draw.text((sx3 + 40, dy + 62), "Trigger parent notification if phone travels > 80 km/h", font=font_small, fill=(142, 144, 153))

# Stepper Box
draw.rounded_rectangle([sx3 + 40, dy + 90, sx3 + mw + 8, dy + 138], radius=12, fill=(16, 36, 46))
draw.text((sx3 + 60, dy + 104), "Threshold:   40    60   [80 km/h]   100   120", font=font_mono, fill=(6, 182, 212))


# ═══════════════════════════════════════════════════════════════
# DESIGN STYLE 4: "ZERO-FLUFF TAMPER-PROOF" (Child Companion)
# ═══════════════════════════════════════════════════════════════
sx4, sy4, sw4, sh4 = draw_phone_frame(1600, 270, DW, DH, "STYLE 4: TACTILE GUARDIAN (CHILD COMPANION)", "Scenario D: Child Protected Device")

draw.text((sx4 + 24, sy4 + 52), "PROTECTED NODE", font=font_tag, fill=(16, 185, 129))
draw.text((sx4 + 24, sy4 + 68), "Child Companion Shield", font=font_h2, fill=(241, 243, 245))

# Active Monolith
py = sy4 + 108
pw = sw4 - 48
ph = 195
draw.rounded_rectangle([sx4 + 24, py, sx4 + 24 + pw, py + ph], radius=22, fill=(12, 24, 18), outline=(20, 60, 42), width=1)
draw.ellipse([sx4 + pw // 2, py + 22, sx4 + pw // 2 + 56, py + 78], fill=(16, 185, 129, 30), outline=(16, 185, 129), width=2)
draw.text((sx4 + pw // 2 + 18, py + 38), "OK", font=font_h1, fill=(16, 185, 129))
draw.text((sx4 + pw // 2 - 80, py + 95), "Device Protected & Linked", font=font_h2, fill=(241, 243, 245))
draw.text((sx4 + pw // 2 - 95, py + 125), "Managed by: parent@family.com", font=font_small, fill=(140, 180, 160))
draw.text((sx4 + pw // 2 - 110, py + 152), "Device Admin Active • Tamper-Proof", font=font_tag, fill=(16, 185, 129))

# Remaining Screen Time Card
ty = py + ph + 16
th = 135
draw.rounded_rectangle([sx4 + 24, ty, sx4 + 24 + pw, ty + th], radius=18, fill=(18, 22, 29), outline=(39, 46, 58), width=1)
draw.text((sx4 + 40, ty + 16), "REMAINING SCREEN TIME TODAY", font=font_tag, fill=(142, 144, 153))
draw.text((sx4 + 40, ty + 36), "1h 15m Left", font=font_h1, fill=(241, 243, 245))
draw.text((sx4 + pw - 60, ty + 42), "of 4h 00m", font=font_small, fill=(142, 144, 153))

draw.rounded_rectangle([sx4 + 40, ty + 75, sx4 + pw + 8, ty + 87], radius=6, fill=(35, 43, 59))
draw.rounded_rectangle([sx4 + 40, ty + 75, sx4 + 40 + int((pw - 32) * 0.68), ty + 87], radius=6, fill=(212, 175, 55))
draw.text((sx4 + 40, ty + 102), "Bedtime lock activates automatically at 9:30 PM", font=font_small, fill=(142, 144, 153))

# Big Tactical SOS & 112
ey = ty + th + 16
eh = 125
draw.rounded_rectangle([sx4 + 24, ey, sx4 + 24 + pw, ey + eh], radius=18, fill=(30, 14, 18), outline=(75, 24, 30), width=1)
draw.rounded_rectangle([sx4 + 38, ey + 18, sx4 + pw + 10, ey + 64], radius=14, fill=(225, 29, 72))
draw.text((sx4 + pw // 2 - 95, ey + 28), "EMERGENCY SOS ALERT", font=font_h2, fill=(255, 255, 255))
draw.rounded_rectangle([sx4 + 38, ey + 74, sx4 + pw + 10, ey + 110], radius=10, fill=(24, 28, 36), outline=(225, 29, 72), width=1)
draw.text((sx4 + pw // 2 - 60, ey + 82), "Direct Emergency (112)", font=font_body, fill=(251, 113, 133))

# Extension & Chores
ky = ey + eh + 16
kh = 135
draw.rounded_rectangle([sx4 + 24, ky, sx4 + 24 + pw, ky + kh], radius=18, fill=(18, 22, 29), outline=(39, 46, 58), width=1)
draw.text((sx4 + 40, ky + 16), "ASK PARENTS FOR EXTRA STUDY TIME", font=font_tag, fill=(142, 144, 153))
chips = ["+15 mins", "+30 mins", "+1 hour"]
for i, chip in enumerate(chips):
    cx = sx4 + 40 + i * 105
    draw.rounded_rectangle([cx, ky + 45, cx + 95, ky + 78], radius=8, fill=(28, 35, 48), outline=(43, 52, 68), width=1)
    draw.text((cx + 18, ky + 54), chip, font=font_tag, fill=(212, 175, 55))
draw.rounded_rectangle([sx4 + 40, ky + 92, sx4 + pw + 8, ky + 120], radius=6, fill=(35, 43, 59))
draw.text((sx4 + 52, ky + 98), "Chore: Cleaned study room (+30m earned)", font=font_tag, fill=(16, 185, 129))


# ═══════════════════════════════════════════════════════════════
# DESIGN STYLE 5: "SCANDINAVIAN ALABASTER & BRONZE" (Editorial Light Mode)
# ═══════════════════════════════════════════════════════════════
sx5, sy5, sw5, sh5 = draw_phone_frame(2100, 270, DW, DH, "STYLE 5: SCANDINAVIAN ALABASTER & BRONZE", "Scenario E: Editorial Light Mode Luxury", bg_color=(247, 246, 242), border_color=(210, 205, 195), is_light=True)

draw.text((sx5 + 24, sy5 + 52), "PRIVATE WEALTH ADVISORY", font=font_tag, fill=(150, 120, 80))
draw.text((sx5 + 24, sy5 + 68), "Family Wellbeing", font=font_h2, fill=(20, 19, 18))

# Hero Light Bento
ly5 = sy5 + 108
lw5 = sw5 - 48
lh5 = 210
draw.rounded_rectangle([sx5 + 24, ly5, sx5 + 24 + lw5, ly5 + lh5], radius=20, fill=(255, 255, 255), outline=(225, 220, 210), width=1)
draw.text((sx5 + 40, ly5 + 20), "DAILY DIGITAL WELLBEING", font=font_tag, fill=(130, 125, 115))
draw.text((sx5 + 40, ly5 + 38), "Optimal Balance Achieved", font=font_h2, fill=(20, 19, 18))

arc_cx5, arc_cy5, arc_r5 = sx5 + lw5 - 75, ly5 + 105, 55
draw.arc([arc_cx5 - arc_r5, arc_cy5 - arc_r5, arc_cx5 + arc_r5, arc_cy5 + arc_r5], 140, 400, fill=(235, 230, 220), width=11)
draw.arc([arc_cx5 - arc_r5, arc_cy5 - arc_r5, arc_cx5 + arc_r5, arc_cy5 + arc_r5], 140, 320, fill=(150, 120, 80), width=11)
draw.text((arc_cx5 - 24, arc_cy5 - 12), "68%", font=font_h2, fill=(20, 19, 18))

draw.text((sx5 + 40, ly5 + 82), "2h 45m", font=font_hero, fill=(20, 19, 18))
draw.text((sx5 + 40, ly5 + 138), "Target: Under 4h 00m  •  On track", font=font_small, fill=(130, 125, 115))

draw.rounded_rectangle([sx5 + 38, ly5 + 165, sx5 + lw5 + 8, ly5 + 200], radius=10, fill=(245, 242, 236), outline=(225, 220, 210), width=1)
draw.text((sx5 + 52, ly5 + 175), "Allowance:  30m    1h    2h   [4h]   6h", font=font_mono, fill=(150, 120, 80))

# Light Bento Row
by5 = ly5 + lh5 + 16
bw5 = (lw5 - 12) // 2
bh5 = 125
draw.rounded_rectangle([sx5 + 24, by5, sx5 + 24 + bw5, by5 + bh5], radius=16, fill=(255, 255, 255), outline=(225, 220, 210), width=1)
draw.text((sx5 + 38, by5 + 16), "BATTERY & CHARGE", font=font_tag, fill=(130, 125, 115))
draw.text((sx5 + 38, by5 + 34), "84% Charged", font=font_h2, fill=(20, 19, 18))
draw.text((sx5 + 38, by5 + 62), "Fast Charging (18W)", font=font_small, fill=(42, 90, 68))
draw.text((sx5 + 38, by5 + 88), "Home 5GHz Wi-Fi", font=font_small, fill=(130, 125, 115))

draw.rounded_rectangle([sx5 + 24 + bw5 + 12, by5, sx5 + 24 + lw5, by5 + bh5], radius=16, fill=(255, 255, 255), outline=(225, 220, 210), width=1)
draw.text((sx5 + 38 + bw5 + 12, by5 + 16), "STUDY QUIET MODE", font=font_tag, fill=(130, 125, 115))
draw.text((sx5 + 38 + bw5 + 12, by5 + 34), "Active Policy", font=font_h2, fill=(20, 19, 18))
draw.rounded_rectangle([sx5 + 38 + bw5 + 12, by5 + 74, sx5 + lw5 + 10, by5 + 108], radius=8, fill=(235, 230, 220))
draw.text((sx5 + 48 + bw5 + 12, by5 + 83), "LOCK PHONE 45m", font=font_tag, fill=(20, 19, 18))


# ═══════════════════════════════════════════════════════════════
# COMPARISON MATRIX & SPECIFICATION SUMMARY (Far Right Panel)
# ═══════════════════════════════════════════════════════════════
mx = 2600
my = 270
mw = 1140
mh = 1750

draw.rounded_rectangle([mx, my, mx + mw, my + mh], radius=32, fill=(15, 18, 24), outline=(43, 49, 61), width=2)
draw.text((mx + 50, my + 50), "DESIGN SYSTEM COMPARISON & ARCHITECTURE MATRIX", font=font_h1, fill=(212, 175, 55))

sections = [
    ("STYLE 1: INDUSTRIAL PRECISION (Linear / Raycast Bento)", [
        "Visual Language: Deep obsidian canvas (#090A0D) with 1px razor-sharp titanium hairlines.",
        "Component Geometry: Asymmetric 2-column bento modules with strict 4pt/8pt spatial cadence.",
        "Typography: Negative letter-spacing (-0.02em) on bold display headers with monospace tabular data.",
        "Best Suited For: The primary Parent Dashboard Overview tab & Executive Fleet analytics."
    ]),
    ("STYLE 2: CYBER-SECURITY OBSIDIAN (Deep Blue Titanium)", [
        "Visual Language: Cold navy slate (#080A12) with electric cobalt (#3B82F6) interactive highlights.",
        "Component Geometry: Dense list modules with tactile hardware switch toggles and category chips.",
        "Typography: Technical metadata hierarchy with distinct status badges (Blocked, Allowed, Quota).",
        "Best Suited For: Rules Tab, App Permissions, Web Filtering & Blacklist Management."
    ]),
    ("STYLE 3: TACTICAL AVIONICS & RADAR (Cyan Telemetry)", [
        "Visual Language: Dark oceanic slate (#060E12) with crisp radar cyan (#06B6D4) telemetry indicators.",
        "Component Geometry: Full-viewport map display with live geofence perimeters and overspeed stepper.",
        "Typography: Monospace speed and GPS lock readouts with micro accuracy metrics.",
        "Best Suited For: Safety Tab, Live GPS Map, Speed Tracking & Geofence Boundary creation."
    ]),
    ("STYLE 4: TACTILE GUARDIAN (Child Companion Shield)", [
        "Visual Language: High-contrast dark spruce (#0C1812) with emerald verified shield and ruby emergency triggers.",
        "Component Geometry: Large tactile touch targets, full-width time allowance bar, and prominent SOS/112 buttons.",
        "Typography: Friendly, clear, unambiguous labels ensuring zero confusion during distress.",
        "Best Suited For: Child Companion screen, Screen Time Requests & Completed Chore submissions."
    ]),
    ("STYLE 5: SCANDINAVIAN ALABASTER & BRONZE (Editorial Light Mode)", [
        "Visual Language: Warm cream canvas (#F7F6F2) with pure white elevated cards and cognac bronze (#967850) accents.",
        "Component Geometry: Ultra-clean card edges with delicate, soft shadow depth (zero glare).",
        "Typography: High-contrast espresso umber (#141312) copy with elegant spacing.",
        "Best Suited For: Users who prefer light mode without sacrificing luxury or readability."
    ])
]

cur_y = my + 110
for title, points in sections:
    draw.text((mx + 50, cur_y), title, font=font_h2, fill=(241, 243, 245))
    cur_y += 36
    for pt in points:
        draw.text((mx + 70, cur_y), "•  " + pt, font=font_body, fill=(142, 144, 153))
        cur_y += 28
    cur_y += 24

# Save high-res multi-scenario matrix
out_path = "Multi-Scenario-Architectural-Matrix.png"
canvas.save(out_path, "PNG")
print(f"Matrix image successfully rendered to {out_path}")
