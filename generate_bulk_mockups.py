"""
Bulk Mockup Generator — 12 distinct premium design combos for ParentShield
Each generates a standalone 1080x2340 phone-frame PNG in D:/android_Project/mockup_gallery/
"""
from PIL import Image, ImageDraw, ImageFont
import os, math, colorsys

OUT = "D:/android_Project/mockup_gallery"
os.makedirs(OUT, exist_ok=True)

W, H = 1080, 2340
CORNER = 48

# ── Helpers ──────────────────────────────────────────────────────────────
def rounded_rect(draw, xy, fill, radius=24, outline=None, width=0):
    x0, y0, x1, y1 = xy
    draw.rounded_rectangle(xy, radius=radius, fill=fill, outline=outline, width=width)

def font(size, bold=False):
    for p in [
        "C:/Windows/Fonts/segoeui.ttf" if not bold else "C:/Windows/Fonts/segoeuib.ttf",
        "C:/Windows/Fonts/arial.ttf",
    ]:
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()

def draw_phone_frame(img, draw, bg):
    draw.rounded_rectangle([0, 0, W-1, H-1], radius=CORNER, fill=bg)
    # status bar
    draw.text((40, 16), "9:41", fill="#FFFFFF", font=font(28))
    draw.text((W-120, 16), "100%", fill="#FFFFFF", font=font(24))
    # bottom pill
    draw.rounded_rectangle([W//2-70, H-20, W//2+70, H-12], radius=4, fill=(255,255,255,80))

def lerp_color(c1, c2, t):
    r = int(c1[0] + (c2[0]-c1[0])*t)
    g = int(c1[1] + (c2[1]-c1[1])*t)
    b = int(c1[2] + (c2[2]-c1[2])*t)
    return (r, g, b)

def hex_to_rgb(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i+2], 16) for i in (0,2,4))

def draw_gradient_rect(draw, xy, c1, c2, radius=20, vertical=True):
    x0, y0, x1, y1 = [int(v) for v in xy]
    # Create a simple 2-color fill using the midpoint
    mid = lerp_color(hex_to_rgb(c1), hex_to_rgb(c2), 0.5)
    draw.rounded_rectangle(xy, radius=radius, fill=mid)

def draw_progress_ring(draw, cx, cy, r, progress, color, bg_color="#2A2A36", width=10):
    draw.arc([cx-r, cy-r, cx+r, cy+r], 0, 360, fill=bg_color, width=width)
    if progress > 0:
        draw.arc([cx-r, cy-r, cx+r, cy+r], -90, -90 + 360*progress, fill=color, width=width)

def draw_bar(draw, x, y, w, h, progress, color, bg_color="#2A2A36"):
    draw.rounded_rectangle([x, y, x+w, y+h], radius=h//2, fill=bg_color)
    pw = int(w * progress)
    if pw > 0:
        draw.rounded_rectangle([x, y, x+pw, y+h], radius=h//2, fill=color)

def draw_nav_bar(draw, labels, active_idx, text_color, active_color, y_start):
    gap = W // len(labels)
    for i, lbl in enumerate(labels):
        cx = gap * i + gap // 2
        c = active_color if i == active_idx else text_color
        draw.text((cx - 30, y_start), lbl, fill=c, font=font(22), anchor="mm")
        if i == active_idx:
            draw.rounded_rectangle([cx-20, y_start+14, cx+20, y_start+18], radius=2, fill=active_color)

def draw_glass_card(draw, xy, bg_rgba, border_color, radius=24):
    """Simulated glass card with semi-transparent fill"""
    draw.rounded_rectangle(xy, radius=radius, fill=bg_rgba, outline=border_color, width=1)


# ════════════════════════════════════════════════════════════════════════
# STYLE 1: LINEAR TITANIUM DARK — Parent Overview
# ════════════════════════════════════════════════════════════════════════
def style1_parent_overview():
    bg = "#0E0F13"
    surface = "#18191F"
    surface2 = "#1F2028"
    border = "#2A2B33"
    text1 = "#EEEEF0"
    text2 = "#7C7D85"
    accent = "#5E6AD2"
    green = "#4ADE80"
    amber = "#FBBF24"
    red = "#F87171"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    draw_phone_frame(img, d, hex_to_rgb(bg))

    y = 70
    d.text((40, y), "ParentShield", fill=text1, font=font(36, True))
    d.text((W-160, y+4), "Settings ⚙", fill=text2, font=font(24))
    y += 60

    # Tab bar
    tabs = ["Overview", "Rules", "Safety", "Analytics"]
    tx = 40
    for i, t in enumerate(tabs):
        c = accent if i == 0 else text2
        d.text((tx, y), t, fill=c, font=font(26, i==0))
        if i == 0:
            d.line([(tx, y+36), (tx+120, y+36)], fill=accent, width=3)
        tx += 180
    y += 60

    # Hero stat card
    rounded_rect(d, [32, y, W-32, y+200], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+20), "Today's Screen Time", fill=text2, font=font(24))
    d.text((56, y+56), "3h 42m", fill=text1, font=font(52, True))
    d.text((320, y+70), "/ 5h limit", fill=text2, font=font(24))
    # Progress bar
    draw_bar(d, 56, y+130, W-120, 14, 0.74, accent, hex_to_rgb("#1F2028"))
    d.text((56, y+156), "74% of daily limit used", fill=text2, font=font(20))
    d.text((W-200, y+156), "1h 18m left", fill=green, font=font(20))
    y += 224

    # 2-column bento cards
    cw = (W - 32*3)//2
    # Card 1: Apps Today
    rounded_rect(d, [32, y, 32+cw, y+180], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
    d.text((52, y+16), "Top Apps", fill=text2, font=font(20))
    apps = [("YouTube", "1h 12m", red), ("Instagram", "48m", amber), ("Chrome", "32m", accent)]
    for i, (name, time, color) in enumerate(apps):
        ay = y + 52 + i*40
        d.rounded_rectangle([52, ay, 62, ay+10], radius=2, fill=color)
        d.text((72, ay-4), name, fill=text1, font=font(20))
        d.text((52+cw-80, ay-4), time, fill=text2, font=font(20))

    # Card 2: Safety Status
    rounded_rect(d, [32+cw+32, y, W-32, y+180], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
    sx = 32+cw+52
    d.text((sx, y+16), "Safety Status", fill=text2, font=font(20))
    d.text((sx, y+52), "● All Clear", fill=green, font=font(26, True))
    d.text((sx, y+92), "Location: School", fill=text2, font=font(20))
    d.text((sx, y+120), "Last check: 2m ago", fill=text2, font=font(18))
    d.text((sx, y+148), "Safe zone: ✓ Inside", fill=green, font=font(18))
    y += 204

    # Card 3: Activity Timeline
    rounded_rect(d, [32, y, W-32, y+200], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
    d.text((56, y+16), "Recent Activity", fill=text2, font=font(22))
    activities = [
        ("09:41", "Opened YouTube", text2),
        ("09:38", "Entered Safe Zone — School", green),
        ("09:15", "Device unlocked", text2),
        ("08:30", "Screen time started", accent),
    ]
    for i, (time, desc, color) in enumerate(activities):
        ay = y + 52 + i*36
        d.text((56, ay), time, fill=text2, font=font(18))
        d.text((160, ay), desc, fill=color, font=font(18))
    y += 224

    # Card 4: Weekly Summary
    rounded_rect(d, [32, y, W-32, y+180], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
    d.text((56, y+16), "This Week", fill=text2, font=font(22))
    days = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"]
    heights = [120, 95, 140, 80, 110, 160, 50]
    bw = 60
    for i, (day, h) in enumerate(zip(days, heights)):
        bx = 72 + i * (bw + 20)
        bar_top = y + 160 - h
        c = accent if i < 6 else hex_to_rgb(surface2)
        d.rounded_rectangle([bx, bar_top, bx+bw, y+160], radius=6, fill=c if isinstance(c, tuple) else hex_to_rgb(c))
        d.text((bx+15, y+164), day, fill=text2, font=font(16))
    y += 204

    # Bottom nav
    nav_y = H - 100
    rounded_rect(d, [0, nav_y-10, W, H], fill=hex_to_rgb("#0E0F13"), radius=0)
    nav_items = ["◉ Home", "◎ Rules", "◎ Safety", "◎ Profile"]
    gap = W // 4
    for i, item in enumerate(nav_items):
        c = accent if i == 0 else text2
        d.text((gap*i + gap//2 - 40, nav_y+16), item, fill=c, font=font(22))

    img.save(f"{OUT}/01_Linear_Titanium_Parent_Overview.png", "PNG")
    print("✓ 01")


# ════════════════════════════════════════════════════════════════════════
# STYLE 1B: LINEAR TITANIUM DARK — Rules Management
# ════════════════════════════════════════════════════════════════════════
def style1_rules():
    bg = "#0E0F13"
    surface = "#18191F"
    border = "#2A2B33"
    text1 = "#EEEEF0"
    text2 = "#7C7D85"
    accent = "#5E6AD2"
    green = "#4ADE80"
    amber = "#FBBF24"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    draw_phone_frame(img, d, hex_to_rgb(bg))

    y = 70
    d.text((40, y), "← Rules & Limits", fill=text1, font=font(32, True))
    y += 70

    # Screen Time Limits
    rounded_rect(d, [32, y, W-32, y+280], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+20), "DAILY SCREEN TIME", fill=text2, font=font(18))
    d.text((56, y+52), "Weekday Limit", fill=text1, font=font(24))
    d.text((W-160, y+52), "3 hours", fill=accent, font=font(24, True))
    d.line([(56, y+88), (W-56, y+88)], fill=hex_to_rgb(border), width=1)
    d.text((56, y+100), "Weekend Limit", fill=text1, font=font(24))
    d.text((W-160, y+100), "5 hours", fill=accent, font=font(24, True))
    d.line([(56, y+136), (W-56, y+136)], fill=hex_to_rgb(border), width=1)
    d.text((56, y+152), "Bedtime", fill=text1, font=font(24))
    d.text((W-230, y+152), "9:00 PM — 7:00 AM", fill=amber, font=font(22))
    d.line([(56, y+188), (W-56, y+188)], fill=hex_to_rgb(border), width=1)
    d.text((56, y+204), "School Hours Block", fill=text1, font=font(24))
    d.text((W-120, y+204), "ON", fill=green, font=font(24, True))
    # Toggle indicator
    d.rounded_rectangle([W-90, y+204, W-56, y+228], radius=12, fill=hex_to_rgb(green))
    d.ellipse([W-72, y+206, W-58, y+226], fill="#FFFFFF")
    y += 300

    # App Categories
    rounded_rect(d, [32, y, W-32, y+320], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+20), "APP CATEGORY LIMITS", fill=text2, font=font(18))
    cats = [
        ("Social Media", "1h / day", accent, 0.6),
        ("Games", "45m / day", "#F87171", 0.5),
        ("Video Streaming", "1h 30m / day", amber, 0.75),
        ("Education", "Unlimited", green, 1.0),
        ("Communication", "2h / day", "#60A5FA", 0.4),
    ]
    for i, (name, limit, color, prog) in enumerate(cats):
        cy = y + 60 + i*50
        d.text((56, cy), name, fill=text1, font=font(22))
        d.text((W-200, cy), limit, fill=text2, font=font(20))
        draw_bar(d, 56, cy+28, W-120, 8, prog, color, hex_to_rgb("#1F2028"))
    y += 344

    # Blocked Apps
    rounded_rect(d, [32, y, W-32, y+200], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+20), "BLOCKED APPS", fill=text2, font=font(18))
    blocked = ["TikTok", "Snapchat", "Telegram", "Reddit"]
    for i, app in enumerate(blocked):
        cy = y + 56 + i*34
        d.text((56, cy), "✕  " + app, fill="#F87171", font=font(22))
    y += 220

    # Website Filters
    rounded_rect(d, [32, y, W-32, y+150], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+20), "WEB CONTENT FILTER", fill=text2, font=font(18))
    filters = [("Safe Search", "Enforced", green), ("Adult Content", "Blocked", "#F87171"), ("Social Media Sites", "Limited", amber)]
    for i, (name, status, color) in enumerate(filters):
        cy = y + 56 + i*30
        d.text((56, cy), name, fill=text1, font=font(20))
        d.text((W-200, cy), status, fill=color, font=font(20))

    img.save(f"{OUT}/02_Linear_Titanium_Rules_Limits.png", "PNG")
    print("✓ 02")


# ════════════════════════════════════════════════════════════════════════
# STYLE 2: MERCURY INDIGO — Parent Overview
# ════════════════════════════════════════════════════════════════════════
def style2_mercury():
    bg = "#0D0D1A"
    surface = "#16162A"
    surface2 = "#1E1E3A"
    border = "#2A2A44"
    text1 = "#F0F0FF"
    text2 = "#8F8FA3"
    accent = "#6C5CE7"
    green = "#00D68F"
    amber = "#FFB84D"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    draw_phone_frame(img, d, hex_to_rgb(bg))

    y = 70
    d.text((40, y), "ParentShield", fill=text1, font=font(36, True))
    d.text((W-120, y+8), "PRO ✦", fill=accent, font=font(22, True))
    y += 60

    # Hero card with accent gradient simulation
    rounded_rect(d, [32, y, W-32, y+220], fill=hex_to_rgb(surface2), radius=24, outline=hex_to_rgb(border), width=1)
    # Accent line at top
    d.rounded_rectangle([32, y, W-32, y+6], radius=3, fill=hex_to_rgb(accent))
    d.text((56, y+28), "Arjun's Device", fill=text1, font=font(28, True))
    d.text((56, y+64), "Screen Time Today", fill=text2, font=font(22))

    # Ring
    cx, cy_ring = W-140, y+110
    draw_progress_ring(d, cx, cy_ring, 60, 0.74, accent, hex_to_rgb("#1E1E3A"), 12)
    d.text((cx-24, cy_ring-14), "74%", fill=text1, font=font(26, True))

    d.text((56, y+100), "3h 42m", fill=text1, font=font(48, True))
    d.text((56, y+152), "of 5 hour limit", fill=text2, font=font(22))
    d.text((56, y+184), "▼ 18% vs yesterday", fill=green, font=font(20))
    y += 244

    # Quick Actions row
    cw = (W - 32*4) // 3
    actions = [("🔒 Lock Now", "#F87171"), ("⏸ Pause", amber), ("📍 Locate", green)]
    for i, (label, color) in enumerate(actions):
        x0 = 32 + i*(cw+32)
        rounded_rect(d, [x0, y, x0+cw, y+56], fill=hex_to_rgb(surface), radius=12, outline=hex_to_rgb(border), width=1)
        d.text((x0+16, y+16), label, fill=color, font=font(22))
    y += 80

    # App Usage breakdown
    rounded_rect(d, [32, y, W-32, y+280], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+20), "App Usage Breakdown", fill=text2, font=font(20))
    apps = [
        ("YouTube", "1h 12m", 0.65, "#FF6B6B"),
        ("Instagram", "48m", 0.42, accent),
        ("WhatsApp", "32m", 0.28, green),
        ("Chrome", "26m", 0.23, amber),
        ("Spotify", "18m", 0.16, "#60A5FA"),
    ]
    for i, (name, time, prog, color) in enumerate(apps):
        ay = y + 56 + i*44
        d.text((56, ay), name, fill=text1, font=font(22))
        d.text((W-170, ay), time, fill=text2, font=font(20))
        draw_bar(d, 56, ay+28, W-120, 8, prog, color, hex_to_rgb(surface2))
    y += 304

    # Location Card
    rounded_rect(d, [32, y, W-32, y+160], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+20), "Current Location", fill=text2, font=font(20))
    d.text((56, y+52), "📍 Delhi Public School", fill=text1, font=font(26, True))
    d.text((56, y+88), "Safe Zone: School Campus", fill=green, font=font(20))
    d.text((56, y+116), "Since 8:15 AM  •  Battery: 72%", fill=text2, font=font(18))
    y += 184

    # Alerts
    rounded_rect(d, [32, y, W-32, y+140], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+20), "Recent Alerts", fill=text2, font=font(20))
    d.text((56, y+52), "⚠  Attempted blocked site access", fill=amber, font=font(20))
    d.text((56, y+80), "✓  Extension request approved (+30m)", fill=green, font=font(20))
    d.text((56, y+108), "ℹ  New app installed: Calculator", fill=text2, font=font(20))

    img.save(f"{OUT}/03_Mercury_Indigo_Parent_Overview.png", "PNG")
    print("✓ 03")


# ════════════════════════════════════════════════════════════════════════
# STYLE 3: REVOLUT PREMIUM — Dark Gradient Dashboard
# ════════════════════════════════════════════════════════════════════════
def style3_revolut():
    bg = "#0A0E1A"
    surface = "#131828"
    surface2 = "#1A2038"
    border = "#252D48"
    text1 = "#F5F5FF"
    text2 = "#7B84A3"
    accent = "#8B5CF6"
    gold = "#C5A44E"
    green = "#36B37E"
    red = "#FF5630"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    draw_phone_frame(img, d, hex_to_rgb(bg))

    y = 70
    d.text((40, y), "ParentShield", fill=text1, font=font(34, True))
    # Premium badge
    d.rounded_rectangle([W-180, y+2, W-40, y+34], radius=14, fill=hex_to_rgb("#2D1B69"))
    d.text((W-170, y+6), "★ PREMIUM", fill=gold, font=font(22, True))
    y += 70

    # Child selector
    rounded_rect(d, [32, y, W-32, y+80], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
    # Avatar circle
    d.ellipse([52, y+14, 104, y+66], fill=hex_to_rgb(accent))
    d.text((64, y+26), "A", fill="#FFF", font=font(28, True))
    d.text((120, y+18), "Arjun Sharma", fill=text1, font=font(26, True))
    d.text((120, y+48), "Online  •  School", fill=green, font=font(20))
    d.text((W-80, y+30), "→", fill=text2, font=font(28))
    y += 104

    # Screen time large display
    rounded_rect(d, [32, y, W-32, y+260], fill=hex_to_rgb(surface), radius=24, outline=hex_to_rgb(border), width=1)
    d.text((56, y+24), "SCREEN TIME", fill=text2, font=font(18))
    d.text((56, y+60), "3:42", fill=text1, font=font(72, True))
    d.text((280, y+88), "hours today", fill=text2, font=font(24))

    # Mini bar chart inside card
    days = ["M", "T", "W", "T", "F", "S", "S"]
    vals = [3.5, 2.8, 4.2, 3.0, 3.7, 5.1, 1.5]
    max_v = max(vals)
    chart_y = y + 150
    for i, (day, v) in enumerate(zip(days, vals)):
        bx = 72 + i * 128
        bh = int((v / max_v) * 80)
        c = accent if i < 5 else gold
        d.rounded_rectangle([bx, chart_y+80-bh, bx+64, chart_y+80], radius=6, fill=c)
        d.text((bx+22, chart_y+88), day, fill=text2, font=font(18))
    y += 284

    # Stats grid 2x2
    cw = (W - 96) // 2
    ch = 120
    stats = [
        ("Apps Blocked", "12", red, "today"),
        ("Safe Zones", "3 / 3", green, "active"),
        ("Web Filters", "Active", accent, "24 blocked"),
        ("Alerts", "2 new", gold, "pending"),
    ]
    for i, (title, val, color, sub) in enumerate(stats):
        col, row = i % 2, i // 2
        x0 = 32 + col * (cw + 32)
        y0 = y + row * (ch + 16)
        rounded_rect(d, [x0, y0, x0+cw, y0+ch], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
        d.text((x0+20, y0+16), title, fill=text2, font=font(18))
        d.text((x0+20, y0+44), val, fill=color, font=font(32, True))
        d.text((x0+20, y0+86), sub, fill=text2, font=font(16))
    y += 2*(ch+16) + 16

    # Timeline
    rounded_rect(d, [32, y, W-32, y+220], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+20), "LIVE FEED", fill=text2, font=font(18))
    events = [
        ("10:02", "YouTube opened", "2m ago", text2),
        ("09:58", "Safe zone entered", "6m ago", green),
        ("09:41", "Device unlocked", "23m ago", text2),
        ("09:15", "Blocked: tiktok.com", "49m ago", red),
    ]
    for i, (time, event, ago, color) in enumerate(events):
        ey = y + 52 + i*40
        d.text((56, ey), time, fill=text2, font=font(18))
        d.text((150, ey), event, fill=color, font=font(20))
        d.text((W-150, ey), ago, fill=text2, font=font(16))

    img.save(f"{OUT}/04_Revolut_Premium_Dashboard.png", "PNG")
    print("✓ 04")


# ════════════════════════════════════════════════════════════════════════
# STYLE 4: N26 TEAL MINIMAL — Clean Fintech Parent
# ════════════════════════════════════════════════════════════════════════
def style4_n26():
    bg = "#0C0C0F"
    surface = "#161619"
    border = "#232328"
    text1 = "#F2F2F5"
    text2 = "#8A8A92"
    teal = "#48C9A9"
    blue = "#0073E6"
    red = "#E05C5C"
    amber = "#FFB347"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    draw_phone_frame(img, d, hex_to_rgb(bg))

    y = 70
    d.text((40, y), "ParentShield", fill=text1, font=font(34, True))
    y += 70

    # Clean large time
    d.text((40, y), "Screen Time", fill=text2, font=font(22))
    y += 36
    d.text((40, y), "3h 42m", fill=text1, font=font(60, True))
    d.text((360, y+20), "today", fill=text2, font=font(24))
    y += 80
    # Progress
    draw_bar(d, 40, y, W-80, 12, 0.74, teal, hex_to_rgb("#1A1A1E"))
    d.text((40, y+22), "74% of 5h limit", fill=text2, font=font(18))
    y += 60

    # Horizontal divider
    d.line([(40, y), (W-40, y)], fill=hex_to_rgb(border), width=1)
    y += 24

    # Simple list cards
    items = [
        ("Location", "School Campus", teal, "Safe zone"),
        ("Battery", "72%", teal, "Charging"),
        ("Last Unlock", "9:41 AM", text2, "23 min ago"),
        ("Blocked Today", "12 attempts", red, "3 sites, 9 apps"),
        ("Pending Requests", "1 extension", amber, "+30 min YouTube"),
    ]
    for name, val, color, sub in items:
        rounded_rect(d, [32, y, W-32, y+88], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
        d.text((56, y+16), name, fill=text2, font=font(20))
        d.text((56, y+44), val, fill=color, font=font(26, True))
        d.text((W-280, y+50), sub, fill=text2, font=font(18))
        d.text((W-60, y+36), "→", fill=text2, font=font(24))
        y += 104

    # Quick actions
    y += 8
    cw = (W - 32*4)//3
    actions = [("Lock", red), ("Pause", amber), ("Locate", teal)]
    for i, (label, color) in enumerate(actions):
        x0 = 32 + i*(cw+32)
        rounded_rect(d, [x0, y, x0+cw, y+56], fill=hex_to_rgb(surface), radius=28, outline=hex_to_rgb(color), width=2)
        d.text((x0 + cw//2 - 30, y+16), label, fill=color, font=font(22, True))

    img.save(f"{OUT}/05_N26_Teal_Minimal.png", "PNG")
    print("✓ 05")


# ════════════════════════════════════════════════════════════════════════
# STYLE 5: GITHUB PRIMER — Developer-grade Dashboard
# ════════════════════════════════════════════════════════════════════════
def style5_github():
    bg = "#0D1117"
    surface = "#161B22"
    border = "#30363D"
    text1 = "#E6EDF3"
    text2 = "#8B949E"
    accent = "#58A6FF"
    green = "#3FB950"
    red = "#F85149"
    amber = "#D29922"
    purple = "#BC8CFF"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    draw_phone_frame(img, d, hex_to_rgb(bg))

    y = 70
    d.text((40, y), "ParentShield", fill=text1, font=font(34, True))
    d.text((W-120, y+8), "v2.1.0", fill=text2, font=font(18))
    y += 60

    # Contribution-graph style activity heatmap header
    d.text((40, y), "Device Activity — Last 7 days", fill=text2, font=font(20))
    y += 32
    # Heatmap grid
    cell = 36
    gap = 6
    import random
    random.seed(42)
    colors_map = ["#161B22", "#0E4429", "#006D32", "#26A641", "#39D353"]
    for row in range(4):
        for col in range(7):
            intensity = random.randint(0, 4)
            x0 = 40 + col * (cell + gap)
            y0 = y + row * (cell + gap)
            d.rounded_rectangle([x0, y0, x0+cell, y0+cell], radius=6, fill=hex_to_rgb(colors_map[intensity]))
    y += 4 * (cell + gap) + 16

    # Stats
    rounded_rect(d, [32, y, W-32, y+100], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
    # 3 columns
    cw = (W-64)//3
    stats = [("3h 42m", "Screen Time", accent), ("12", "Blocked", red), ("3", "Safe Zones", green)]
    for i, (val, label, color) in enumerate(stats):
        cx = 32 + i*cw + cw//2
        d.text((cx-40, y+16), val, fill=color, font=font(32, True))
        d.text((cx-40, y+56), label, fill=text2, font=font(18))
    y += 120

    # Issue-style alerts
    d.text((40, y), "Open Alerts", fill=text2, font=font(20))
    y += 32
    alerts = [
        ("●", "Blocked site attempt — tiktok.com", "10m", red),
        ("●", "Extension request pending — +30m YouTube", "23m", amber),
        ("●", "New app installed — Calculator Pro", "1h", purple),
    ]
    for dot, msg, time, color in alerts:
        rounded_rect(d, [32, y, W-32, y+64], fill=hex_to_rgb(surface), radius=12, outline=hex_to_rgb(border), width=1)
        d.text((52, y+20), dot, fill=color, font=font(20))
        d.text((80, y+20), msg, fill=text1, font=font(20))
        d.text((W-100, y+22), time, fill=text2, font=font(16))
        y += 76

    # App breakdown
    rounded_rect(d, [32, y, W-32, y+280], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
    d.text((56, y+16), "Top Apps Today", fill=text2, font=font(20))
    apps = [
        ("YouTube", "1h 12m", 0.65, red),
        ("Instagram", "48m", 0.42, purple),
        ("Chrome", "32m", 0.28, accent),
        ("WhatsApp", "26m", 0.23, green),
        ("Spotify", "18m", 0.16, amber),
    ]
    for i, (name, time, prog, color) in enumerate(apps):
        ay = y + 52 + i*44
        d.text((56, ay), name, fill=text1, font=font(20))
        d.text((W-170, ay), time, fill=text2, font=font(18))
        draw_bar(d, 56, ay+26, W-120, 8, prog, color, hex_to_rgb("#0D1117"))

    img.save(f"{OUT}/06_GitHub_Primer_Dashboard.png", "PNG")
    print("✓ 06")


# ════════════════════════════════════════════════════════════════════════
# STYLE 6: CYBER TACTICAL — Security Console
# ════════════════════════════════════════════════════════════════════════
def style6_cyber():
    bg = "#050810"
    surface = "#0B1120"
    border = "#1A2744"
    text1 = "#D4E5FF"
    text2 = "#5A7BA8"
    cyan = "#00E5FF"
    green = "#00FF88"
    red = "#FF3D57"
    amber = "#FFB300"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    draw_phone_frame(img, d, hex_to_rgb(bg))

    y = 70
    d.text((40, y), "SHIELD COMMAND", fill=cyan, font=font(30, True))
    d.text((W-160, y+4), "SYSTEM ACTIVE", fill=green, font=font(18))
    y += 56

    # Threat level bar
    rounded_rect(d, [32, y, W-32, y+72], fill=hex_to_rgb(surface), radius=12, outline=hex_to_rgb(border), width=1)
    d.text((56, y+10), "THREAT LEVEL", fill=text2, font=font(16))
    d.text((56, y+32), "■ ■ ■ ■ □  LOW", fill=green, font=font(26, True))
    d.text((W-150, y+36), "0 active", fill=text2, font=font(18))
    y += 92

    # Device status
    rounded_rect(d, [32, y, W-32, y+200], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
    d.text((56, y+16), "DEVICE STATUS", fill=text2, font=font(16))
    statuses = [
        ("FIREWALL", "ACTIVE", green),
        ("WEB FILTER", "ENFORCED", green),
        ("APP GUARD", "12 BLOCKED", red),
        ("GEOFENCE", "3 ZONES SET", cyan),
        ("COMMS MONITOR", "SCANNING", amber),
    ]
    for i, (name, status, color) in enumerate(statuses):
        sy = y + 44 + i*30
        d.text((56, sy), name, fill=text2, font=font(18))
        d.text((W-220, sy), status, fill=color, font=font(18, True))
    y += 220

    # Live telemetry
    rounded_rect(d, [32, y, W-32, y+180], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
    d.text((56, y+16), "LIVE TELEMETRY", fill=text2, font=font(16))
    d.text((56, y+48), "Screen Time:", fill=text2, font=font(20))
    d.text((260, y+48), "3h 42m / 5h", fill=cyan, font=font(20, True))
    draw_bar(d, 56, y+80, W-120, 10, 0.74, cyan, hex_to_rgb("#0A1428"))
    d.text((56, y+100), "Data Usage:", fill=text2, font=font(20))
    d.text((260, y+100), "1.2 GB / 3 GB", fill=amber, font=font(20, True))
    draw_bar(d, 56, y+130, W-120, 10, 0.4, amber, hex_to_rgb("#0A1428"))
    d.text((56, y+150), "Battery:", fill=text2, font=font(20))
    d.text((260, y+150), "72% ● Charging", fill=green, font=font(20, True))
    y += 200

    # Intercept log
    rounded_rect(d, [32, y, W-32, y+240], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
    d.text((56, y+16), "INTERCEPT LOG", fill=text2, font=font(16))
    logs = [
        ("10:02:14", "DNS QUERY", "youtube.com", "ALLOW", green),
        ("09:58:33", "GEOFENCE", "Entered: School", "LOGGED", cyan),
        ("09:45:07", "WEB BLOCK", "tiktok.com", "DENIED", red),
        ("09:41:22", "APP LAUNCH", "Instagram", "MONITOR", amber),
        ("09:15:01", "DEVICE", "Screen unlocked", "LOGGED", text2),
    ]
    for i, (time, cat, detail, status, color) in enumerate(logs):
        ly = y + 44 + i*38
        d.text((56, ly), time, fill=text2, font=font(16))
        d.text((200, ly), cat, fill=color, font=font(16, True))
        d.text((380, ly), detail, fill=text1, font=font(16))
        d.text((W-130, ly), status, fill=color, font=font(14))
    y += 260

    # Action buttons
    cw = (W-96)//3
    btns = [("LOCK", red), ("WIPE", red), ("LOCATE", cyan)]
    for i, (label, color) in enumerate(btns):
        x0 = 32 + i*(cw+16)
        rounded_rect(d, [x0, y, x0+cw, y+52], fill=hex_to_rgb(bg), radius=8, outline=hex_to_rgb(color), width=2)
        d.text((x0+cw//2-30, y+14), label, fill=color, font=font(22, True))

    img.save(f"{OUT}/07_Cyber_Tactical_Console.png", "PNG")
    print("✓ 07")


# ════════════════════════════════════════════════════════════════════════
# STYLE 7: APPLE SCREEN TIME INSPIRED — Warm Light
# ════════════════════════════════════════════════════════════════════════
def style7_apple_light():
    bg = "#F2F2F7"
    surface = "#FFFFFF"
    border = "#E5E5EA"
    text1 = "#1C1C1E"
    text2 = "#8E8E93"
    blue = "#007AFF"
    green = "#34C759"
    red = "#FF3B30"
    orange = "#FF9500"
    purple = "#AF52DE"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    # Light status bar
    d.text((40, 16), "9:41", fill=text1, font=font(28))
    d.text((W-120, 16), "100%", fill=text1, font=font(24))

    y = 70
    d.text((40, y), "Screen Time", fill=text1, font=font(36, True))
    y += 50

    # Ring chart card
    rounded_rect(d, [32, y, W-32, y+280], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+20), "DAILY AVERAGE  •  THIS WEEK", fill=text2, font=font(18))

    # Concentric rings (Apple style)
    cx, cy_r = W//2, y+160
    for r, prog, color in [(90, 0.74, blue), (65, 0.55, green), (40, 0.82, orange)]:
        draw_progress_ring(d, cx, cy_r, r, prog, color, hex_to_rgb(border), 14)

    d.text((cx-36, cy_r-16), "3h 42m", fill=text1, font=font(22, True))
    d.text((cx-28, cy_r+8), "today", fill=text2, font=font(16))

    d.text((56, y+248), "▼ 18% from last week", fill=green, font=font(18))
    y += 300

    # Category breakdown
    rounded_rect(d, [32, y, W-32, y+280], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+20), "MOST USED", fill=text2, font=font(18))
    cats = [
        ("Social Networking", "1h 48m", blue),
        ("Entertainment", "1h 12m", red),
        ("Productivity", "26m", green),
        ("Education", "12m", orange),
        ("Other", "4m", purple),
    ]
    for i, (name, time, color) in enumerate(cats):
        cy = y + 56 + i*44
        d.rounded_rectangle([56, cy+2, 68, cy+14], radius=4, fill=color)
        d.text((80, cy), name, fill=text1, font=font(22))
        d.text((W-170, cy), time, fill=text2, font=font(20))
    y += 300

    # Limits
    rounded_rect(d, [32, y, W-32, y+180], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+20), "APP LIMITS", fill=text2, font=font(18))
    limits = [
        ("Social Media", "1h / day", "32m left", green),
        ("Games", "45m / day", "Limit reached", red),
        ("YouTube", "1h / day", "48m left", orange),
    ]
    for i, (name, limit, status, color) in enumerate(limits):
        cy = y + 56 + i*40
        d.text((56, cy), name, fill=text1, font=font(22))
        d.text((W-240, cy), status, fill=color, font=font(18))

    img.save(f"{OUT}/08_Apple_ScreenTime_Light.png", "PNG")
    print("✓ 08")


# ════════════════════════════════════════════════════════════════════════
# STYLE 8: EDITORIAL ALABASTER — Scandinavian Light
# ════════════════════════════════════════════════════════════════════════
def style8_editorial():
    bg = "#F7F6F2"
    surface = "#FFFFFF"
    border = "#E8E6DF"
    text1 = "#1A1915"
    text2 = "#7A7868"
    bronze = "#A0785A"
    sage = "#6B8F71"
    terracotta = "#C17547"
    navy = "#2C3E50"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    d.text((40, 16), "9:41", fill=text1, font=font(28))

    y = 70
    d.text((40, y), "Family Dashboard", fill=text1, font=font(34, True))
    d.text((40, y+40), "Monday, November 24", fill=text2, font=font(22))
    y += 90

    # Child card
    rounded_rect(d, [32, y, W-32, y+120], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.ellipse([52, y+24, 104, y+76], fill=hex_to_rgb(sage))
    d.text((64, y+38), "A", fill="#FFF", font=font(26, True))
    d.text((124, y+28), "Arjun", fill=text1, font=font(28, True))
    d.text((124, y+60), "3h 42m today  •  At School", fill=text2, font=font(20))
    d.text((W-80, y+44), "→", fill=text2, font=font(28))
    y += 140

    # Minimal stats
    d.text((40, y), "TODAY AT A GLANCE", fill=text2, font=font(16))
    y += 32
    cw = (W-96)//3
    stats_data = [("3h 42m", "Screen", bronze), ("12", "Blocked", terracotta), ("● Safe", "Location", sage)]
    for i, (val, label, color) in enumerate(stats_data):
        x0 = 32 + i*(cw+16)
        rounded_rect(d, [x0, y, x0+cw, y+100], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(border), width=1)
        d.text((x0+20, y+20), val, fill=color, font=font(26, True))
        d.text((x0+20, y+60), label, fill=text2, font=font(18))
    y += 124

    # Timeline with editorial style
    d.text((40, y), "ACTIVITY", fill=text2, font=font(16))
    y += 28
    rounded_rect(d, [32, y, W-32, y+320], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    activities = [
        ("10:02 AM", "Opened YouTube", "Entertainment", text2),
        ("09:58 AM", "Arrived at School", "Geofence", sage),
        ("09:41 AM", "Device Unlocked", "Device", text2),
        ("09:15 AM", "Blocked: tiktok.com", "Web Filter", terracotta),
        ("08:30 AM", "Morning routine completed", "Chores ✓", sage),
        ("08:00 AM", "Alarm dismissed", "Device", text2),
    ]
    for i, (time, event, cat, color) in enumerate(activities):
        ay = y + 20 + i*48
        d.text((56, ay), time, fill=text2, font=font(18))
        d.text((220, ay), event, fill=text1, font=font(20))
        d.text((220, ay+24), cat, fill=color, font=font(16))
    y += 340

    # Simple actions
    rounded_rect(d, [32, y, W-32, y+56], fill=hex_to_rgb(surface), radius=28, outline=hex_to_rgb(bronze), width=2)
    d.text((W//2-80, y+14), "View Full Report →", fill=bronze, font=font(24, True))

    img.save(f"{OUT}/09_Editorial_Alabaster_Light.png", "PNG")
    print("✓ 09")


# ════════════════════════════════════════════════════════════════════════
# STYLE 9: SHADCN/VERCEL — Ultra-clean Dark
# ════════════════════════════════════════════════════════════════════════
def style9_vercel():
    bg = "#000000"
    surface = "#0A0A0A"
    surface2 = "#111111"
    border = "#1F1F1F"
    text1 = "#EDEDED"
    text2 = "#888888"
    accent = "#0070F3"
    green = "#50E3C2"
    red = "#EE0000"
    amber = "#F5A623"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    draw_phone_frame(img, d, hex_to_rgb(bg))

    y = 70
    d.text((40, y), "ParentShield", fill=text1, font=font(32, True))
    d.text((W-80, y+8), "▲", fill=text1, font=font(24))
    y += 60

    # Vercel-style deployment status card
    rounded_rect(d, [32, y, W-32, y+80], fill=hex_to_rgb(surface2), radius=12, outline=hex_to_rgb(border), width=1)
    d.text((56, y+12), "● Protection Active", fill=green, font=font(22, True))
    d.text((56, y+42), "All systems operational — Last sync 2m ago", fill=text2, font=font(18))
    y += 100

    # Big numbers
    d.text((40, y), "3h 42m", fill=text1, font=font(64, True))
    d.text((420, y+24), "/ 5h limit", fill=text2, font=font(24))
    y += 80
    draw_bar(d, 40, y, W-80, 6, 0.74, accent, hex_to_rgb(border))
    y += 30

    # Clean metric cards
    cw = (W - 96) // 2
    metrics = [
        ("Apps Blocked", "12", red),
        ("Safe Zones", "3 active", green),
        ("Web Requests", "247 today", text2),
        ("Alerts", "2 pending", amber),
    ]
    for i, (label, val, color) in enumerate(metrics):
        col, row = i%2, i//2
        x0 = 32 + col*(cw+32)
        y0 = y + row*96
        rounded_rect(d, [x0, y0, x0+cw, y0+80], fill=hex_to_rgb(surface2), radius=12, outline=hex_to_rgb(border), width=1)
        d.text((x0+16, y0+12), label, fill=text2, font=font(16))
        d.text((x0+16, y0+40), val, fill=color, font=font(26, True))
    y += 2*96 + 16

    # Table-style app list
    d.text((40, y), "Top Applications", fill=text2, font=font(18))
    y += 28
    rounded_rect(d, [32, y, W-32, y+280], fill=hex_to_rgb(surface2), radius=12, outline=hex_to_rgb(border), width=1)
    # Header
    d.text((56, y+12), "App", fill=text2, font=font(16))
    d.text((400, y+12), "Time", fill=text2, font=font(16))
    d.text((600, y+12), "Status", fill=text2, font=font(16))
    d.line([(56, y+36), (W-56, y+36)], fill=hex_to_rgb(border), width=1)

    apps = [
        ("YouTube", "1h 12m", "Limited", amber),
        ("Instagram", "48m", "Monitored", accent),
        ("Chrome", "32m", "Allowed", green),
        ("WhatsApp", "26m", "Allowed", green),
        ("TikTok", "0m", "Blocked", red),
    ]
    for i, (name, time, status, color) in enumerate(apps):
        ay = y + 48 + i*46
        d.text((56, ay), name, fill=text1, font=font(20))
        d.text((400, ay), time, fill=text2, font=font(20))
        d.rounded_rectangle([600, ay, 600+len(status)*10+20, ay+26], radius=6, fill=hex_to_rgb(bg), outline=hex_to_rgb(color), width=1)
        d.text((610, ay+3), status, fill=color, font=font(16))

    img.save(f"{OUT}/10_Vercel_Shadcn_Dark.png", "PNG")
    print("✓ 10")


# ════════════════════════════════════════════════════════════════════════
# STYLE 10: NOTION WARM — Warm Dark Mode
# ════════════════════════════════════════════════════════════════════════
def style10_notion():
    bg = "#191919"
    surface = "#202020"
    surface2 = "#2F2F2F"
    border = "#2F2F2F"
    text1 = "#E3E2E0"
    text2 = "#979A9B"
    red = "#FF7369"
    blue = "#529CCA"
    purple = "#9A6DD7"
    green = "#4DAB9A"
    yellow = "#DFAB01"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    draw_phone_frame(img, d, hex_to_rgb(bg))

    y = 70
    d.text((40, y), "🛡 ParentShield", fill=text1, font=font(32, True))
    y += 56

    # Notion-style page header
    d.text((40, y), "Arjun's Dashboard", fill=text1, font=font(28, True))
    d.text((40, y+36), "Overview of today's device activity and controls", fill=text2, font=font(20))
    y += 80

    # Callout box
    rounded_rect(d, [32, y, W-32, y+72], fill=hex_to_rgb(surface), radius=8)
    d.text((56, y+12), "💡", fill=yellow, font=font(28))
    d.text((100, y+16), "Screen time is 18% lower than yesterday", fill=green, font=font(20))
    d.text((100, y+42), "Great progress! Keep encouraging breaks.", fill=text2, font=font(18))
    y += 92

    # Database-style table
    d.text((40, y), "Quick Stats", fill=text2, font=font(18))
    y += 28
    rounded_rect(d, [32, y, W-32, y+200], fill=hex_to_rgb(surface), radius=8, outline=hex_to_rgb(border), width=1)
    # Header row
    d.text((56, y+12), "Metric", fill=text2, font=font(16))
    d.text((400, y+12), "Value", fill=text2, font=font(16))
    d.text((680, y+12), "Status", fill=text2, font=font(16))
    d.line([(56, y+38), (W-56, y+38)], fill=hex_to_rgb(surface2), width=1)

    rows = [
        ("Screen Time", "3h 42m", "●", blue),
        ("Location", "School", "●", green),
        ("Blocked Apps", "12", "●", red),
        ("Pending", "1 request", "●", yellow),
    ]
    for i, (metric, val, dot, color) in enumerate(rows):
        ry = y + 48 + i*38
        d.text((56, ry), metric, fill=text1, font=font(20))
        d.text((400, ry), val, fill=text1, font=font(20))
        d.text((680, ry), dot, fill=color, font=font(20))
        if i < 3:
            d.line([(56, ry+32), (W-56, ry+32)], fill=hex_to_rgb(surface2), width=1)
    y += 220

    # Toggle list
    d.text((40, y), "Controls", fill=text2, font=font(18))
    y += 28
    controls = [
        ("Web Filter", "Enabled", green),
        ("App Blocker", "12 apps blocked", red),
        ("Bedtime Mode", "9 PM — 7 AM", purple),
        ("Location Tracking", "Real-time", blue),
        ("Extension Requests", "1 pending", yellow),
    ]
    for name, val, color in controls:
        rounded_rect(d, [32, y, W-32, y+56], fill=hex_to_rgb(surface), radius=8, outline=hex_to_rgb(border), width=1)
        d.text((56, y+16), name, fill=text1, font=font(22))
        d.text((W-280, y+18), val, fill=color, font=font(20))
        y += 68

    img.save(f"{OUT}/11_Notion_Warm_Dark.png", "PNG")
    print("✓ 11")


# ════════════════════════════════════════════════════════════════════════
# STYLE 11: CHILD COMPANION — Friendly Dark
# ════════════════════════════════════════════════════════════════════════
def style11_child():
    bg = "#0F1118"
    surface = "#171B26"
    border = "#252A38"
    text1 = "#F0F2FF"
    text2 = "#7A80A0"
    blue = "#4D7CFE"
    green = "#4ADE80"
    red = "#F87171"
    amber = "#FBBF24"
    purple = "#A78BFA"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    draw_phone_frame(img, d, hex_to_rgb(bg))

    y = 70
    d.text((40, y), "Hi, Arjun! 👋", fill=text1, font=font(36, True))
    y += 50

    # Time remaining hero
    rounded_rect(d, [32, y, W-32, y+280], fill=hex_to_rgb(surface), radius=28, outline=hex_to_rgb(border), width=1)
    d.text((W//2-100, y+24), "Time Remaining", fill=text2, font=font(22))

    # Big ring
    cx = W//2
    cy_r = y+150
    draw_progress_ring(d, cx, cy_r, 80, 0.26, green, hex_to_rgb("#1A1E2E"), 16)
    d.text((cx-50, cy_r-20), "1h 18m", fill=text1, font=font(36, True))
    d.text((cx-20, cy_r+16), "left", fill=text2, font=font(20))
    d.text((W//2-80, y+248), "of 5 hours today", fill=text2, font=font(20))
    y += 304

    # Quick action pills
    cw = (W-96)//2
    actions = [
        ("🆘  Emergency SOS", red),
        ("📞  Call Parents", blue),
        ("⏰  Request +30m", amber),
        ("✅  My Chores", green),
    ]
    for i, (label, color) in enumerate(actions):
        col, row = i%2, i//2
        x0 = 32 + col*(cw+32)
        y0 = y + row*72
        rounded_rect(d, [x0, y0, x0+cw, y0+56], fill=hex_to_rgb(surface), radius=16, outline=hex_to_rgb(color), width=2)
        d.text((x0+20, y0+16), label, fill=color, font=font(22))
    y += 2*72 + 16

    # Today's usage
    rounded_rect(d, [32, y, W-32, y+200], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+16), "Today's Apps", fill=text2, font=font(20))
    apps = [
        ("YouTube", "1h 12m", 0.65, red),
        ("Instagram", "48m", 0.42, purple),
        ("Chrome", "32m", 0.28, blue),
    ]
    for i, (name, time, prog, color) in enumerate(apps):
        ay = y + 52 + i*48
        d.text((56, ay), name, fill=text1, font=font(22))
        d.text((W-170, ay), time, fill=text2, font=font(20))
        draw_bar(d, 56, ay+28, W-120, 8, prog, color, hex_to_rgb("#0F1118"))
    y += 220

    # Chores
    rounded_rect(d, [32, y, W-32, y+180], fill=hex_to_rgb(surface), radius=20, outline=hex_to_rgb(border), width=1)
    d.text((56, y+16), "🎯  Today's Chores", fill=text2, font=font(20))
    chores = [
        ("Make bed", True, green),
        ("Homework — Math", True, green),
        ("Read 20 minutes", False, text2),
        ("Clean room", False, text2),
    ]
    for i, (name, done, color) in enumerate(chores):
        cy = y + 52 + i*30
        check = "☑" if done else "☐"
        d.text((56, cy), f"{check}  {name}", fill=color, font=font(20))

    img.save(f"{OUT}/12_Child_Companion_Dark.png", "PNG")
    print("✓ 12")


# ════════════════════════════════════════════════════════════════════════
# STYLE 12: ROLE SELECTION — Entry Screen
# ════════════════════════════════════════════════════════════════════════
def style12_entry():
    bg = "#0A0B10"
    surface = "#14161E"
    border = "#252836"
    text1 = "#F0F0F8"
    text2 = "#7A7D90"
    accent = "#5E6AD2"
    green = "#4ADE80"

    img = Image.new("RGBA", (W, H), hex_to_rgb(bg))
    d = ImageDraw.Draw(img)
    draw_phone_frame(img, d, hex_to_rgb(bg))

    # Centered hero
    cy = 400
    d.text((W//2-180, cy), "ParentShield", fill=text1, font=font(48, True))
    d.text((W//2-140, cy+56), "Protect what matters", fill=text2, font=font(26))

    cy = 600
    d.text((W//2-80, cy), "Who are you?", fill=text2, font=font(24))

    # Parent Card
    cy = 680
    rounded_rect(d, [64, cy, W-64, cy+260], fill=hex_to_rgb(surface), radius=24, outline=hex_to_rgb(border), width=1)
    d.text((100, cy+32), "🛡", fill=accent, font=font(48))
    d.text((170, cy+36), "I'm a Parent", fill=text1, font=font(32, True))
    d.text((100, cy+88), "Set up monitoring, screen time\nlimits, location tracking, and\ncontent filtering for your child.", fill=text2, font=font(22))
    rounded_rect(d, [100, cy+190, W-100, cy+236], fill=hex_to_rgb(accent), radius=12)
    d.text((W//2-70, cy+198), "Get Started", fill="#FFFFFF", font=font(24, True))

    # Child Card
    cy = 980
    rounded_rect(d, [64, cy, W-64, cy+260], fill=hex_to_rgb(surface), radius=24, outline=hex_to_rgb(border), width=1)
    d.text((100, cy+32), "👦", fill=green, font=font(48))
    d.text((170, cy+36), "I'm a Child", fill=text1, font=font(32, True))
    d.text((100, cy+88), "Connect to your parent's device,\nview your screen time, complete\nchores, and request extensions.", fill=text2, font=font(22))
    rounded_rect(d, [100, cy+190, W-100, cy+236], fill=hex_to_rgb(bg), radius=12, outline=hex_to_rgb(green), width=2)
    d.text((W//2-70, cy+198), "Connect", fill=green, font=font(24, True))

    # Footer
    d.text((W//2-130, H-120), "By continuing, you agree to our", fill=text2, font=font(18))
    d.text((W//2-100, H-96), "Terms of Service & Privacy Policy", fill=accent, font=font(18))

    img.save(f"{OUT}/13_Role_Selection_Entry.png", "PNG")
    print("✓ 13")


# ════════════════════════════════════════════════════════════════════════
# RUN ALL
# ════════════════════════════════════════════════════════════════════════
if __name__ == "__main__":
    print(f"Generating mockups in {OUT}...")
    style1_parent_overview()
    style1_rules()
    style2_mercury()
    style3_revolut()
    style4_n26()
    style5_github()
    style6_cyber()
    style7_apple_light()
    style8_editorial()
    style9_vercel()
    style10_notion()
    style11_child()
    style12_entry()
    print(f"\n✅ All 13 mockups generated in {OUT}/")
