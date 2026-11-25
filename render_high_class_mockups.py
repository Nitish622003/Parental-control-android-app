"""
High-Class Web & Luxury Inspired Mockup Generator
Renders photorealistic mobile UI designs using Microsoft Edge Headless engine
with true CSS backdrop-filter blur, subtle gradient borders, ambient aurora glows,
and high-density modern typography.
"""
import subprocess
import os

OUT_DIR = r"D:\android_Project\mockup_gallery"
os.makedirs(OUT_DIR, exist_ok=True)
EDGE_PATH = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"

# SVG Icons
ICON_SHIELD = '''<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>'''
ICON_MAP = '''<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>'''
ICON_CLOCK = '''<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>'''
ICON_LOCK = '''<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>'''
ICON_BELL = '''<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>'''
ICON_SPARKLE = '''<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m12 3-1.9 5.8a2 2 0 0 1-1.3 1.3L3 12l5.8 1.9a2 2 0 0 1 1.3 1.3L12 21l1.9-5.8a2 2 0 0 1 1.3-1.3L21 12l-5.8-1.9a2 2 0 0 1-1.3-1.3Z"/></svg>'''
ICON_CHEVRON = '''<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"/></svg>'''

THEMES = [
    {
        "id": "combo_1_stripe_linear",
        "title": "Stripe & Linear Nocturne",
        "subtitle": "Deep Cosmic Slate with Bioluminescent Emerald & Electric Iris",
        "inspiration": "Stripe Infrastructure + Linear.app + Arc Browser",
        "bg_gradient": "radial-gradient(circle at 80% 10%, rgba(99, 102, 241, 0.18) 0%, transparent 40%), radial-gradient(circle at 10% 60%, rgba(16, 185, 129, 0.14) 0%, transparent 45%), #080B11",
        "card_bg": "rgba(17, 24, 39, 0.65)",
        "card_border": "rgba(255, 255, 255, 0.08)",
        "card_highlight": "rgba(99, 102, 241, 0.25)",
        "accent_primary": "#00E5A3",
        "accent_secondary": "#6366F1",
        "text_primary": "#F8FAFC",
        "text_muted": "#94A3B8",
        "surface_elevated": "rgba(30, 41, 59, 0.7)",
        "pill_bg": "rgba(99, 102, 241, 0.15)",
        "pill_border": "rgba(99, 102, 241, 0.35)",
        "pill_text": "#A5B4FC"
    },
    {
        "id": "combo_2_rolex_calm",
        "title": "Rolex & Calm Nordic Sage",
        "subtitle": "Deep Obsidian Forest with Frosted Sage Glass & Champagne Accents",
        "inspiration": "Rolex Luxury Showcase + Calm App + Scandinavian Minimalism",
        "bg_gradient": "radial-gradient(circle at 85% 15%, rgba(82, 183, 136, 0.16) 0%, transparent 45%), radial-gradient(circle at 15% 75%, rgba(212, 175, 55, 0.10) 0%, transparent 40%), #0A0D0B",
        "card_bg": "rgba(18, 26, 21, 0.7)",
        "card_border": "rgba(255, 255, 255, 0.07)",
        "card_highlight": "rgba(82, 183, 136, 0.25)",
        "accent_primary": "#52B788",
        "accent_secondary": "#D4AF37",
        "text_primary": "#F2F5F3",
        "text_muted": "#8A9E91",
        "surface_elevated": "rgba(26, 38, 31, 0.75)",
        "pill_bg": "rgba(82, 183, 136, 0.15)",
        "pill_border": "rgba(82, 183, 136, 0.35)",
        "pill_text": "#74C69D"
    },
    {
        "id": "combo_3_apple_pitch",
        "title": "Apple & Pitch Liquid Titanium",
        "subtitle": "Smoked Glass Monolith with Sapphire Micro-Glows & Pure White Typography",
        "inspiration": "Apple Vision Pro Spatial UI + Pitch.com + Vercel Noir",
        "bg_gradient": "radial-gradient(circle at 50% 0%, rgba(59, 130, 246, 0.15) 0%, transparent 50%), radial-gradient(circle at 90% 70%, rgba(168, 85, 247, 0.12) 0%, transparent 45%), #0A0A0E",
        "card_bg": "rgba(22, 22, 28, 0.65)",
        "card_border": "rgba(255, 255, 255, 0.10)",
        "card_highlight": "rgba(255, 255, 255, 0.20)",
        "accent_primary": "#3B82F6",
        "accent_secondary": "#A855F7",
        "text_primary": "#FFFFFF",
        "text_muted": "#A1A1AA",
        "surface_elevated": "rgba(32, 32, 40, 0.75)",
        "pill_bg": "rgba(59, 130, 246, 0.15)",
        "pill_border": "rgba(59, 130, 246, 0.35)",
        "pill_text": "#93C5FD"
    },
    {
        "id": "combo_4_awwwards_sunset",
        "title": "Awwwards Sunset Noir",
        "subtitle": "Deep Mulberry Velvet with Warm Amber Glow & Rose Specular Highlights",
        "inspiration": "Awwwards Site of the Year 2024 + Framer Luxury Showcase",
        "bg_gradient": "radial-gradient(circle at 80% 20%, rgba(245, 158, 11, 0.14) 0%, transparent 45%), radial-gradient(circle at 20% 65%, rgba(244, 63, 94, 0.15) 0%, transparent 45%), #0C0A12",
        "card_bg": "rgba(24, 18, 33, 0.65)",
        "card_border": "rgba(255, 255, 255, 0.08)",
        "card_highlight": "rgba(245, 158, 11, 0.25)",
        "accent_primary": "#F59E0B",
        "accent_secondary": "#FB7185",
        "text_primary": "#FAF7F5",
        "text_muted": "#A89EB5",
        "surface_elevated": "rgba(35, 27, 49, 0.75)",
        "pill_bg": "rgba(245, 158, 11, 0.15)",
        "pill_border": "rgba(245, 158, 11, 0.35)",
        "pill_text": "#FCD34D"
    }
]

def generate_html(theme):
    return f"""<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<style>
  * {{
    box-sizing: border-box;
    margin: 0;
    padding: 0;
    -webkit-font-smoothing: antialiased;
  }}
  body {{
    background: #030407;
    font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', 'Segoe UI', Roboto, 'Inter', sans-serif;
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100vh;
    padding: 40px 20px;
  }}

  /* Presentation Canvas */
  .canvas {{
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 24px;
  }}

  .presentation-header {{
    text-align: center;
    color: #F8FAFC;
    max-width: 540px;
  }}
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
  .presentation-header p {{
    font-size: 15px;
    color: {theme["text_muted"]};
    line-height: 1.5;
  }}

  /* Phone Chassis */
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

  /* Dynamic Island */
  .dynamic-island {{
    position: absolute;
    top: 22px;
    left: 50%;
    transform: translateX(-50%);
    width: 126px;
    height: 35px;
    background: #000000;
    border-radius: 20px;
    z-index: 100;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 12px;
  }}
  .camera-dot {{
    width: 11px;
    height: 11px;
    border-radius: 50%;
    background: #11141C;
    border: 1px solid #1C2230;
  }}
  .sensor-dot {{
    width: 7px;
    height: 7px;
    border-radius: 50%;
    background: #07090F;
  }}

  /* Status Bar */
  .status-bar {{
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 24px 0 24px;
    color: {theme["text_primary"]};
    font-size: 14px;
    font-weight: 600;
    letter-spacing: -0.2px;
    margin-bottom: 24px;
  }}

  /* Screen Content */
  .screen-content {{
    padding: 0 12px;
    display: flex;
    flex-direction: column;
    gap: 16px;
  }}

  /* App Bar */
  .app-bar {{
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 4px 6px;
  }}
  .brand-group {{
    display: flex;
    align-items: center;
    gap: 10px;
  }}
  .brand-icon {{
    width: 38px;
    height: 38px;
    border-radius: 12px;
    background: linear-gradient(135deg, {theme["accent_primary"]} 0%, {theme["accent_secondary"]} 100%);
    color: #FFFFFF;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 8px 16px -4px {theme["card_highlight"]};
  }}
  .brand-text h2 {{
    font-size: 17px;
    font-weight: 700;
    color: {theme["text_primary"]};
    letter-spacing: -0.3px;
  }}
  .brand-text span {{
    font-size: 12px;
    color: {theme["text_muted"]};
    display: block;
    margin-top: -1px;
  }}
  .icon-button {{
    width: 36px;
    height: 36px;
    border-radius: 50%;
    background: {theme["card_bg"]};
    border: 1px solid {theme["card_border"]};
    color: {theme["text_primary"]};
    display: flex;
    align-items: center;
    justify-content: center;
    backdrop-filter: blur(12px);
  }}

  /* Segmented Nav */
  .segmented-nav {{
    display: flex;
    background: {theme["card_bg"]};
    border: 1px solid {theme["card_border"]};
    border-radius: 14px;
    padding: 4px;
    backdrop-filter: blur(16px);
  }}
  .nav-item {{
    flex: 1;
    text-align: center;
    padding: 8px 0;
    font-size: 13px;
    font-weight: 600;
    color: {theme["text_muted"]};
    border-radius: 10px;
  }}
  .nav-item.active {{
    background: {theme["surface_elevated"]};
    color: {theme["text_primary"]};
    border: 1px solid rgba(255, 255, 255, 0.08);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  }}

  /* Glass Card Base */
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

  /* Hero Telemetry Card */
  .hero-card {{
    position: relative;
  }}
  .hero-card::before {{
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 2px;
    background: linear-gradient(90deg, transparent 0%, {theme["accent_primary"]} 50%, transparent 100%);
  }}
  .hero-header {{
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 16px;
  }}
  .hero-title {{
    font-size: 13px;
    font-weight: 600;
    text-transform: uppercase;
    letter-spacing: 0.6px;
    color: {theme["text_muted"]};
  }}
  .status-pill {{
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 4px 10px;
    border-radius: 999px;
    font-size: 12px;
    font-weight: 600;
    background: rgba(0, 229, 163, 0.12);
    color: {theme["accent_primary"]};
    border: 1px solid rgba(0, 229, 163, 0.25);
  }}
  .live-dot {{
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: {theme["accent_primary"]};
    box-shadow: 0 0 8px {theme["accent_primary"]};
  }}

  .hero-metrics {{
    display: flex;
    align-items: baseline;
    gap: 8px;
    margin-bottom: 12px;
  }}
  .hero-big-number {{
    font-size: 42px;
    font-weight: 800;
    letter-spacing: -1.5px;
    color: {theme["text_primary"]};
    font-feature-settings: 'tnum' on, 'lnum' on;
  }}
  .hero-limit {{
    font-size: 16px;
    font-weight: 500;
    color: {theme["text_muted"]};
  }}

  /* High Precision Progress Bar */
  .progress-track {{
    height: 8px;
    background: rgba(255, 255, 255, 0.06);
    border-radius: 999px;
    overflow: hidden;
    position: relative;
    margin-bottom: 12px;
  }}
  .progress-fill {{
    height: 100%;
    width: 74%;
    background: linear-gradient(90deg, {theme["accent_secondary"]} 0%, {theme["accent_primary"]} 100%);
    border-radius: 999px;
    box-shadow: 0 0 14px {theme["accent_primary"]};
  }}

  .hero-footer {{
    display: flex;
    justify-content: space-between;
    font-size: 13px;
    color: {theme["text_muted"]};
  }}
  .hero-footer strong {{
    color: {theme["accent_primary"]};
    font-weight: 600;
  }}

  /* Bento 2-Col Grid */
  .bento-grid {{
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
  }}
  .bento-card {{
    padding: 16px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    height: 135px;
  }}
  .bento-card-header {{
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 12px;
    font-weight: 600;
    text-transform: uppercase;
    letter-spacing: 0.5px;
    color: {theme["text_muted"]};
  }}
  .bento-icon {{
    color: {theme["accent_primary"]};
  }}
  .bento-value {{
    font-size: 20px;
    font-weight: 700;
    letter-spacing: -0.5px;
    color: {theme["text_primary"]};
    margin-top: 4px;
  }}
  .bento-desc {{
    font-size: 12px;
    color: {theme["text_muted"]};
    margin-top: 2px;
  }}
  .bento-tag {{
    font-size: 11px;
    font-weight: 600;
    padding: 3px 8px;
    border-radius: 6px;
    display: inline-block;
    align-self: flex-start;
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid rgba(255, 255, 255, 0.06);
    color: {theme["text_muted"]};
  }}

  /* Live Activity Stream */
  .list-card {{
    padding: 16px;
  }}
  .list-header {{
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 14px;
    padding: 0 4px;
  }}
  .list-title {{
    font-size: 13px;
    font-weight: 600;
    text-transform: uppercase;
    letter-spacing: 0.5px;
    color: {theme["text_muted"]};
  }}
  .list-link {{
    font-size: 12px;
    color: {theme["accent_primary"]};
    text-decoration: none;
    font-weight: 600;
  }}
  .app-row {{
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px 8px;
    border-radius: 12px;
    background: rgba(255, 255, 255, 0.02);
    border: 1px solid rgba(255, 255, 255, 0.03);
    margin-bottom: 8px;
  }}
  .app-left {{
    display: flex;
    align-items: center;
    gap: 12px;
  }}
  .app-dot {{
    width: 32px;
    height: 32px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    font-weight: 700;
    color: #FFFFFF;
  }}
  .app-meta h4 {{
    font-size: 14px;
    font-weight: 600;
    color: {theme["text_primary"]};
    letter-spacing: -0.2px;
  }}
  .app-meta span {{
    font-size: 11px;
    color: {theme["text_muted"]};
  }}
  .app-time {{
    font-size: 14px;
    font-weight: 700;
    font-feature-settings: 'tnum' on;
    color: {theme["text_primary"]};
    text-align: right;
  }}
  .app-time span {{
    display: block;
    font-size: 11px;
    font-weight: 500;
    color: {theme["accent_primary"]};
  }}

  /* Floating Control Capsule */
  .bottom-dock {{
    position: absolute;
    bottom: 20px;
    left: 20px;
    right: 20px;
    height: 64px;
    background: {theme["card_bg"]};
    border: 1px solid {theme["card_border"]};
    border-radius: 32px;
    backdrop-filter: blur(32px);
    -webkit-backdrop-filter: blur(32px);
    display: flex;
    justify-content: space-around;
    align-items: center;
    padding: 0 16px;
    box-shadow: 0 20px 40px rgba(0, 0, 0, 0.6);
  }}
  .dock-item {{
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
    color: {theme["text_muted"]};
    font-size: 10px;
    font-weight: 600;
  }}
  .dock-item.active {{
    color: {theme["accent_primary"]};
  }}
  .dock-item svg {{
    width: 22px;
    height: 22px;
  }}
</style>
</head>
<body>

<div class="canvas">
  <div class="presentation-header">
    <div class="badge">{theme["inspiration"]}</div>
    <h1>{theme["title"]}</h1>
    <p>{theme["subtitle"]}</p>
  </div>

  <div class="phone-frame">
    <!-- Dynamic Island -->
    <div class="dynamic-island">
      <div class="sensor-dot"></div>
      <div class="camera-dot"></div>
    </div>

    <!-- Status Bar -->
    <div class="status-bar">
      <span>9:41</span>
      <div style="display:flex; gap:6px; align-items:center;">
        <svg width="15" height="11" viewBox="0 0 18 12" fill="currentColor"><path d="M1 9.5C3.5 6.5 7.5 4.5 12 4.5c4.5 0 8.5 2 11 5M5 12c1.5-1.5 4-2.5 7-2.5s5.5 1 7 2.5"/></svg>
        <span style="font-size:12px;">5G</span>
        <svg width="22" height="11" viewBox="0 0 24 12" fill="currentColor"><rect x="1" y="1" width="19" height="10" rx="3" fill="none" stroke="currentColor" stroke-width="2"/><rect x="3" y="3" width="13" height="6" rx="1.5"/><path d="M22 4v4" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>
      </div>
    </div>

    <!-- Content -->
    <div class="screen-content">
      <!-- App Bar -->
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

      <!-- Segmented Nav -->
      <div class="segmented-nav">
        <div class="nav-item active">Overview</div>
        <div class="nav-item">Rules</div>
        <div class="nav-item">Safety</div>
        <div class="nav-item">Analytics</div>
      </div>

      <!-- Hero Telemetry Card -->
      <div class="glass-card hero-card">
        <div class="hero-header">
          <span class="hero-title">Daily Digital Quota</span>
          <div class="status-pill">
            <span class="live-dot"></span>
            ACTIVE MONITOR
          </div>
        </div>

        <div class="hero-metrics">
          <span class="hero-big-number">3h 42m</span>
          <span class="hero-limit">/ 5h 00m limit</span>
        </div>

        <div class="progress-track">
          <div class="progress-fill"></div>
        </div>

        <div class="hero-footer">
          <span>Remaining today: <strong>1h 18m</strong></span>
          <span>74% consumed</span>
        </div>
      </div>

      <!-- Bento Grid (2 Cards) -->
      <div class="bento-grid">
        <!-- Location Bento -->
        <div class="glass-card bento-card">
          <div class="bento-card-header">
            <span class="bento-icon">{ICON_MAP}</span>
            <span>Geofence</span>
          </div>
          <div>
            <div class="bento-value">DPS Campus</div>
            <div class="bento-desc">Inside Safe Zone</div>
          </div>
          <span class="bento-tag">Verified 2m ago</span>
        </div>

        <!-- Protection Bento -->
        <div class="glass-card bento-card">
          <div class="bento-card-header">
            <span class="bento-icon">{ICON_LOCK}</span>
            <span>Shield Mode</span>
          </div>
          <div>
            <div class="bento-value">12 Blocks</div>
            <div class="bento-desc">Zero Overrides</div>
          </div>
          <span class="bento-tag" style="color:{theme['accent_primary']};">Strict Filter ON</span>
        </div>
      </div>

      <!-- Top Usage Live Rows -->
      <div class="glass-card list-card">
        <div class="list-header">
          <span class="list-title">App Consumption</span>
          <span class="list-link">Live Telemetry</span>
        </div>

        <div class="app-row">
          <div class="app-left">
            <div class="app-dot" style="background:#EF4444;">▶</div>
            <div class="app-meta">
              <h4>YouTube</h4>
              <span>Streaming & Shorts</span>
            </div>
          </div>
          <div class="app-time">
            1h 12m
            <span>45m left</span>
          </div>
        </div>

        <div class="app-row">
          <div class="app-left">
            <div class="app-dot" style="background:{theme['accent_secondary']};">◈</div>
            <div class="app-meta">
              <h4>Instagram</h4>
              <span>Social Feed</span>
            </div>
          </div>
          <div class="app-time">
            48m
            <span style="color:{theme['text_muted']};">12m left</span>
          </div>
        </div>

        <div class="app-row" style="margin-bottom:0;">
          <div class="app-left">
            <div class="app-dot" style="background:#2563EB;">◉</div>
            <div class="app-meta">
              <h4>Chrome Mobile</h4>
              <span>Web Search</span>
            </div>
          </div>
          <div class="app-time">
            32m
            <span style="color:#10B981;">SafeSearch ON</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Bottom Dock -->
    <div class="bottom-dock">
      <div class="dock-item active">
        {ICON_SHIELD}
        <span>Overview</span>
      </div>
      <div class="dock-item">
        {ICON_CLOCK}
        <span>Limits</span>
      </div>
      <div class="dock-item">
        {ICON_MAP}
        <span>Safety</span>
      </div>
      <div class="dock-item">
        {ICON_SPARKLE}
        <span>Wellbeing</span>
      </div>
    </div>
  </div>
</div>

</body>
</html>"""

def main():
    print("Generating high-class HTML files and rendering via Microsoft Edge Headless...")
    for theme in THEMES:
        html_path = os.path.join(OUT_DIR, f"{theme['id']}.html")
        png_path = os.path.join(OUT_DIR, f"{theme['id']}.png")

        with open(html_path, "w", encoding="utf-8") as f:
            f.write(generate_html(theme))

        print(f"Rendering {theme['id']} to {png_path}...")
        cmd = [
            EDGE_PATH,
            "--headless=new",
            "--disable-gpu",
            "--hide-scrollbars",
            f"--screenshot={png_path}",
            "--window-size=900,1200",
            f"file:///{html_path.replace(os.sep, '/')}"
        ]
        res = subprocess.run(cmd, capture_output=True, text=True)
        if res.returncode == 0:
            print(f"  ✓ Successfully rendered {theme['id']}.png")
        else:
            print(f"  ✗ Error rendering {theme['id']}: {res.stderr}")

if __name__ == "__main__":
    main()
