"""
Generates Wellness (Calm/Headspace/Hatch) and Neo-Fintech (Wise/Monzo/Nubank)
high-class mockups using Microsoft Edge Headless engine.
"""
import subprocess
import os

OUT_DIR = r"D:\android_Project\mockup_gallery"
EDGE_PATH = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"

ICON_SHIELD = '''<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>'''
ICON_MAP = '''<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>'''
ICON_MOON = '''<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>'''
ICON_HEART = '''<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>'''
ICON_BELL = '''<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>'''

THEMES = [
    {
        "id": "combo_5_calm_hatch",
        "title": "Calm & Hatch Midnight Sanctuary",
        "subtitle": "Nocturnal Navy with Warm Amber Nightlight Glow & Serene Seafoam Accents",
        "badge": "Wellness & Sleep Psychology • Ocular Fatigue Zero",
        "bg_gradient": "radial-gradient(circle at 85% 15%, rgba(78, 186, 168, 0.16) 0%, transparent 45%), radial-gradient(circle at 15% 70%, rgba(244, 162, 97, 0.12) 0%, transparent 45%), #0B0E14",
        "card_bg": "rgba(20, 26, 36, 0.68)",
        "card_border": "rgba(255, 255, 255, 0.08)",
        "card_highlight": "rgba(78, 186, 168, 0.25)",
        "accent_primary": "#4EBAA8",     # Serene Seafoam
        "accent_secondary": "#F4A261",   # Mindful Peach / Amber
        "accent_tertiary": "#9B8EE8",    # Muted Lavender
        "text_primary": "#F1F5F9",
        "text_muted": "#8E9CAE",
        "surface_elevated": "rgba(30, 38, 54, 0.75)",
        "pill_bg": "rgba(78, 186, 168, 0.15)",
        "pill_border": "rgba(78, 186, 168, 0.35)",
        "pill_text": "#7EE5D5"
    },
    {
        "id": "combo_6_wise_monzo",
        "title": "Wise & Monzo Neo-Fintech",
        "subtitle": "Organic Forest Charcoal with Fast Green Metrics & Soft Coral Accents",
        "badge": "High-Density Fintech Architecture • High Contrast",
        "bg_gradient": "radial-gradient(circle at 80% 10%, rgba(159, 232, 112, 0.14) 0%, transparent 45%), radial-gradient(circle at 20% 75%, rgba(255, 84, 73, 0.10) 0%, transparent 45%), #0C120C",
        "card_bg": "rgba(20, 29, 20, 0.70)",
        "card_border": "rgba(255, 255, 255, 0.08)",
        "card_highlight": "rgba(159, 232, 112, 0.22)",
        "accent_primary": "#9FE870",     # Wise Fast Green
        "accent_secondary": "#FF5449",   # Monzo Hot Coral
        "accent_tertiary": "#00C2A8",    # Growth Teal
        "text_primary": "#F6F8F5",
        "text_muted": "#879B87",
        "surface_elevated": "rgba(29, 42, 29, 0.75)",
        "pill_bg": "rgba(159, 232, 112, 0.15)",
        "pill_border": "rgba(159, 232, 112, 0.35)",
        "pill_text": "#B6F48D"
    }
]

def generate_html(theme):
    return f"""<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<style>
  * {{ box-sizing: border-box; margin: 0; padding: 0; -webkit-font-smoothing: antialiased; }}
  body {{
    background: #030407;
    font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', 'Segoe UI', Roboto, 'Inter', sans-serif;
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100vh;
    padding: 40px 20px;
  }}
  .canvas {{ display: flex; flex-direction: column; align-items: center; gap: 24px; }}
  .presentation-header {{ text-align: center; color: #F8FAFC; max-width: 540px; }}
  .badge {{
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 6px 14px;
    border-radius: 999px;
    font-size: 13px;
    font-weight: 600;
    letter-spacing: 0.5px;
    background: {theme["pill_bg"]};
    border: 1px solid {theme["pill_border"]};
    color: {theme["pill_text"]};
    margin-bottom: 12px;
    text-transform: uppercase;
  }}
  .presentation-header h1 {{
    font-size: 28px;
    font-weight: 700;
    letter-spacing: -0.5px;
    margin-bottom: 6px;
    background: linear-gradient(180deg, #FFFFFF 0%, {theme["text_muted"]} 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }}
  .presentation-header p {{ font-size: 15px; color: {theme["text_muted"]}; line-height: 1.5; }}

  .phone-frame {{
    width: 420px;
    height: 890px;
    background: {theme["bg_gradient"]};
    border-radius: 54px;
    padding: 16px;
    position: relative;
    box-shadow:
      0 0 0 1px rgba(255, 255, 255, 0.12),
      0 0 0 5px #1E222B,
      0 30px 80px -15px rgba(0, 0, 0, 0.8),
      0 0 100px -20px {theme["card_highlight"]};
    overflow: hidden;
  }}

  .dynamic-island {{
    position: absolute; top: 22px; left: 50%; transform: translateX(-50%);
    width: 126px; height: 35px; background: #000; border-radius: 20px; z-index: 100;
    display: flex; align-items: center; justify-content: space-between; padding: 0 12px;
  }}
  .camera-dot {{ width: 11px; height: 11px; border-radius: 50%; background: #11141C; border: 1px solid #1C2230; }}
  .sensor-dot {{ width: 7px; height: 7px; border-radius: 50%; background: #07090F; }}

  .status-bar {{
    display: flex; justify-content: space-between; align-items: center;
    padding: 10px 24px 0 24px; color: {theme["text_primary"]}; font-size: 14px; font-weight: 600; margin-bottom: 24px;
  }}
  .screen-content {{ padding: 0 12px; display: flex; flex-direction: column; gap: 16px; }}

  .app-bar {{
    display: flex; justify-content: space-between; align-items: center; padding: 4px 6px;
  }}
  .brand-group {{ display: flex; align-items: center; gap: 10px; }}
  .brand-icon {{
    width: 38px; height: 38px; border-radius: 12px;
    background: linear-gradient(135deg, {theme["accent_primary"]} 0%, {theme["accent_secondary"]} 100%);
    color: #FFF; display: flex; align-items: center; justify-content: center;
    box-shadow: 0 8px 16px -4px {theme["card_highlight"]};
  }}
  .brand-text h2 {{ font-size: 17px; font-weight: 700; color: {theme["text_primary"]}; }}
  .brand-text span {{ font-size: 12px; color: {theme["text_muted"]}; }}
  .icon-button {{
    width: 36px; height: 36px; border-radius: 50%; background: {theme["card_bg"]};
    border: 1px solid {theme["card_border"]}; color: {theme["text_primary"]};
    display: flex; align-items: center; justify-content: center;
  }}

  .segmented-nav {{
    display: flex; background: {theme["card_bg"]}; border: 1px solid {theme["card_border"]};
    border-radius: 14px; padding: 4px; backdrop-filter: blur(16px);
  }}
  .nav-item {{
    flex: 1; text-align: center; padding: 8px 0; font-size: 13px; font-weight: 600;
    color: {theme["text_muted"]}; border-radius: 10px;
  }}
  .nav-item.active {{
    background: {theme["surface_elevated"]}; color: {theme["text_primary"]};
    border: 1px solid rgba(255, 255, 255, 0.08); box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  }}

  .glass-card {{
    background: {theme["card_bg"]};
    backdrop-filter: blur(28px);
    -webkit-backdrop-filter: blur(28px);
    border: 1px solid {theme["card_border"]};
    border-radius: 24px;
    padding: 20px;
    position: relative;
    box-shadow:
      inset 0 1px 1px rgba(255, 255, 255, 0.1),
      0 16px 36px -10px rgba(0, 0, 0, 0.5);
    overflow: hidden;
  }}
  .glass-card::before {{
    content: ''; position: absolute; top: 0; left: 0; right: 0; height: 2px;
    background: linear-gradient(90deg, transparent 0%, {theme["accent_primary"]} 50%, transparent 100%);
  }}

  .bento-grid {{ display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }}
  .bento-card {{ padding: 16px; display: flex; flex-direction: column; justify-content: space-between; height: 135px; }}
  .bento-title {{ font-size: 12px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px; color: {theme["text_muted"]}; display: flex; align-items: center; gap: 6px; }}
  .bento-val {{ font-size: 20px; font-weight: 700; color: {theme["text_primary"]}; margin-top: 4px; }}
  .bento-sub {{ font-size: 12px; color: {theme["text_muted"]}; }}
  .bento-tag {{
    font-size: 11px; font-weight: 600; padding: 3px 8px; border-radius: 6px;
    background: rgba(255, 255, 255, 0.05); color: {theme["accent_primary"]};
    display: inline-block; align-self: flex-start;
  }}

  .bottom-dock {{
    position: absolute; bottom: 20px; left: 20px; right: 20px; height: 64px;
    background: {theme["card_bg"]}; border: 1px solid {theme["card_border"]};
    border-radius: 32px; backdrop-filter: blur(32px); display: flex;
    justify-content: space-around; align-items: center; padding: 0 16px;
    box-shadow: 0 20px 40px rgba(0, 0, 0, 0.6);
  }}
  .dock-item {{ display: flex; flex-direction: column; align-items: center; gap: 4px; color: {theme["text_muted"]}; font-size: 10px; font-weight: 600; }}
  .dock-item.active {{ color: {theme["accent_primary"]}; }}
</style>
</head>
<body>

<div class="canvas">
  <div class="presentation-header">
    <div class="badge">{theme["badge"]}</div>
    <h1>{theme["title"]}</h1>
    <p>{theme["subtitle"]}</p>
  </div>

  <div class="phone-frame">
    <div class="dynamic-island"><div class="sensor-dot"></div><div class="camera-dot"></div></div>

    <div class="status-bar">
      <span>9:41</span>
      <div style="display:flex; gap:6px; align-items:center;">
        <span style="font-size:12px;">5G</span>
        <svg width="22" height="11" viewBox="0 0 24 12" fill="currentColor"><rect x="1" y="1" width="19" height="10" rx="3" fill="none" stroke="currentColor" stroke-width="2"/><rect x="3" y="3" width="13" height="6" rx="1.5"/></svg>
      </div>
    </div>

    <div class="screen-content">
      <div class="app-bar">
        <div class="brand-group">
          <div class="brand-icon">{ICON_SHIELD}</div>
          <div class="brand-text">
            <h2>ParentShield</h2>
            <span>Arjun's Galaxy S24 Ultra</span>
          </div>
        </div>
        <div class="icon-button">{ICON_BELL}</div>
      </div>

      <div class="segmented-nav">
        <div class="nav-item active">Overview</div>
        <div class="nav-item">Rules</div>
        <div class="nav-item">Safety</div>
        <div class="nav-item">Analytics</div>
      </div>

      <!-- Hero Telemetry Card -->
      <div class="glass-card">
        <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
          <span style="font-size:13px; font-weight:600; text-transform:uppercase; letter-spacing:0.6px; color:{theme['text_muted']};">Daily Digital Quota</span>
          <span style="padding:4px 10px; border-radius:999px; font-size:12px; font-weight:700; background:{theme['pill_bg']}; color:{theme['accent_primary']};">ACTIVE REST</span>
        </div>

        <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
          <span style="font-size:42px; font-weight:800; color:{theme['text_primary']}; letter-spacing:-1.5px;">3h 42m</span>
          <span style="font-size:16px; color:{theme['text_muted']};">/ 5h 00m limit</span>
        </div>

        <div style="height:8px; background:rgba(255,255,255,0.06); border-radius:999px; overflow:hidden; margin-bottom:12px;">
          <div style="width:74%; height:100%; background:linear-gradient(90deg, {theme['accent_secondary']} 0%, {theme['accent_primary']} 100%); border-radius:999px; box-shadow:0 0 14px {theme['accent_primary']};"></div>
        </div>

        <div style="display:flex; justify-content:space-between; font-size:13px; color:{theme['text_muted']};">
          <span>Remaining: <strong style="color:{theme['accent_primary']};">1h 18m</strong></span>
          <span>74% consumed</span>
        </div>
      </div>

      <!-- Bento Grid -->
      <div class="bento-grid">
        <div class="glass-card bento-card">
          <div class="bento-title">{ICON_MAP} Safe Zone</div>
          <div>
            <div class="bento-val">DPS Campus</div>
            <div class="bento-sub">Campus Geofence</div>
          </div>
          <span class="bento-tag">Verified 2m ago</span>
        </div>

        <div class="glass-card bento-card">
          <div class="bento-title">{ICON_MOON} Bedtime</div>
          <div>
            <div class="bento-val">9:00 PM</div>
            <div class="bento-sub">Wind-down active</div>
          </div>
          <span class="bento-tag" style="color:{theme['accent_secondary']};">Gentle Lock</span>
        </div>
      </div>

      <!-- Live Rows -->
      <div class="glass-card" style="padding:16px;">
        <div style="display:flex; justify-content:space-between; margin-bottom:12px;">
          <span style="font-size:13px; font-weight:600; text-transform:uppercase; letter-spacing:0.5px; color:{theme['text_muted']};">Active Quotas</span>
          <span style="font-size:12px; color:{theme['accent_primary']}; font-weight:600;">Manage Limits</span>
        </div>

        <div style="display:flex; justify-content:space-between; align-items:center; padding:10px 12px; background:rgba(255,255,255,0.02); border-radius:12px; border:1px solid rgba(255,255,255,0.04); margin-bottom:8px;">
          <div style="display:flex; align-items:center; gap:10px;">
            <div style="width:30px; height:30px; border-radius:8px; background:#EF4444; color:#FFF; display:flex; align-items:center; justify-content:center; font-size:12px; font-weight:700;">▶</div>
            <div>
              <div style="font-size:14px; font-weight:600; color:{theme['text_primary']};">YouTube</div>
              <div style="font-size:11px; color:{theme['text_muted']};">Entertainment</div>
            </div>
          </div>
          <div style="text-align:right;">
            <div style="font-size:14px; font-weight:700; color:{theme['text_primary']};">1h 12m</div>
            <div style="font-size:11px; color:{theme['accent_primary']};">45m left</div>
          </div>
        </div>

        <div style="display:flex; justify-content:space-between; align-items:center; padding:10px 12px; background:rgba(255,255,255,0.02); border-radius:12px; border:1px solid rgba(255,255,255,0.04);">
          <div style="display:flex; align-items:center; gap:10px;">
            <div style="width:30px; height:30px; border-radius:8px; background:{theme['accent_secondary']}; color:#FFF; display:flex; align-items:center; justify-content:center; font-size:12px; font-weight:700;">◈</div>
            <div>
              <div style="font-size:14px; font-weight:600; color:{theme['text_primary']};">Instagram</div>
              <div style="font-size:11px; color:{theme['text_muted']};">Social Media</div>
            </div>
          </div>
          <div style="text-align:right;">
            <div style="font-size:14px; font-weight:700; color:{theme['text_primary']};">48m</div>
            <div style="font-size:11px; color:{theme['text_muted']};">12m left</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Bottom Dock -->
    <div class="bottom-dock">
      <div class="dock-item active">{ICON_SHIELD}<span>Overview</span></div>
      <div class="dock-item">{ICON_MOON}<span>Rules</span></div>
      <div class="dock-item">{ICON_MAP}<span>Safety</span></div>
      <div class="dock-item">{ICON_HEART}<span>Wellbeing</span></div>
    </div>
  </div>
</div>

</body>
</html>"""

def main():
    for theme in THEMES:
        html_p = os.path.join(OUT_DIR, f"{theme['id']}.html")
        png_p = os.path.join(OUT_DIR, f"{theme['id']}.png")
        with open(html_p, "w", encoding="utf-8") as f:
            f.write(generate_html(theme))

        print(f"Rendering {theme['id']} to {png_p}...")
        subprocess.run([
            EDGE_PATH, "--headless=new", "--disable-gpu", "--hide-scrollbars",
            f"--screenshot={png_p}", "--window-size=900,1200",
            f"file:///{html_p.replace(os.sep, '/')}"
        ], capture_output=True)
        print(f"  ✓ Rendered {theme['id']}.png")

if __name__ == "__main__":
    main()
