"""
Scenario Expansion: Child Screen, Rules Management, Safety Radar, and Role Selection
Rendered with Microsoft Edge Headless with true backdrop blur, gradient borders, and luxury web styling.
"""
import subprocess
import os

OUT_DIR = r"D:\android_Project\mockup_gallery"
EDGE_PATH = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"

# Icons
ICON_SOS = '''<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#EF4444" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><polygon points="7.86 2 16.14 2 22 7.86 22 16.14 16.14 22 7.86 22 2 16.14 2 7.86 7.86 2"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>'''
ICON_PHONE = '''<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#3B82F6" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"/></svg>'''
ICON_PLUS = '''<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#F59E0B" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="16"/><line x1="8" y1="12" x2="16" y2="12"/></svg>'''
ICON_CHECK = '''<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#10B981" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>'''

SCENARIOS = [
    {
        "id": "scenario_child_companion",
        "title": "Child Companion — Friendly Focus Engine",
        "subtitle": "Soothing Dark Nebula with Concentric Time Ring & Emergency Safety Capsule",
        "badge": "Child Screen Experience • Safe & Respectful UX",
        "body_content": f"""
        <!-- Greeting -->
        <div style="display:flex; justify-content:space-between; align-items:center; padding:0 8px;">
          <div>
            <div style="font-size:13px; font-weight:600; color:#94A3B8; text-transform:uppercase; letter-spacing:0.5px;">Today's Journey</div>
            <h2 style="font-size:24px; font-weight:800; color:#FFFFFF; letter-spacing:-0.5px; margin-top:2px;">Hi, Arjun 👋</h2>
          </div>
          <div style="width:40px; height:40px; border-radius:50%; background:linear-gradient(135deg, #6366F1, #00E5A3); display:flex; align-items:center; justify-content:center; font-weight:700; color:#FFF; box-shadow:0 0 16px rgba(99,102,241,0.4);">A</div>
        </div>

        <!-- Remaining Time Hero Ring -->
        <div class="glass-card" style="text-align:center; padding:28px 20px;">
          <div style="position:relative; width:180px; height:180px; margin:0 auto 16px auto;">
            <svg width="180" height="180" viewBox="0 0 180 180">
              <circle cx="90" cy="90" r="76" fill="none" stroke="rgba(255,255,255,0.06)" stroke-width="14"/>
              <circle cx="90" cy="90" r="76" fill="none" stroke="url(#emeraldGrad)" stroke-width="14" stroke-linecap="round" stroke-dasharray="477" stroke-dashoffset="130" transform="rotate(-90 90 90)"/>
              <defs>
                <linearGradient id="emeraldGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" stop-color="#6366F1"/>
                  <stop offset="100%" stop-color="#00E5A3"/>
                </linearGradient>
              </defs>
            </svg>
            <div style="position:absolute; inset:0; display:flex; flex-direction:column; justify-content:center; align-items:center;">
              <span style="font-size:34px; font-weight:800; color:#FFFFFF; letter-spacing:-1px;">1h 18m</span>
              <span style="font-size:12px; font-weight:600; color:#94A3B8; text-transform:uppercase; letter-spacing:0.5px;">Time Remaining</span>
            </div>
          </div>
          <div style="font-size:13px; color:#94A3B8;">Daily Limit: <strong>5h 00m</strong> &bull; Bedtime at <strong>9:00 PM</strong></div>
        </div>

        <!-- Emergency & Request Capsule Grid -->
        <div style="display:grid; grid-template-columns:1fr 1fr; gap:12px;">
          <div class="glass-card" style="padding:16px; display:flex; align-items:center; gap:12px; border-color:rgba(239,68,68,0.3); background:rgba(239,68,68,0.06);">
            {ICON_SOS}
            <div>
              <div style="font-size:14px; font-weight:700; color:#FCA5A5;">SOS Call</div>
              <div style="font-size:11px; color:#F87171;">Emergency 112</div>
            </div>
          </div>
          <div class="glass-card" style="padding:16px; display:flex; align-items:center; gap:12px; border-color:rgba(245,158,11,0.3); background:rgba(245,158,11,0.06);">
            {ICON_PLUS}
            <div>
              <div style="font-size:14px; font-weight:700; color:#FDE68A;">+30m Extra</div>
              <div style="font-size:11px; color:#FBBF24;">Ask Parents</div>
            </div>
          </div>
        </div>

        <!-- Chores Card -->
        <div class="glass-card" style="padding:18px;">
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:0.5px; color:#94A3B8;">Active Quests</span>
            <span style="font-size:12px; color:#00E5A3; font-weight:600;">2 of 3 Done</span>
          </div>
          <div style="display:flex; flex-direction:column; gap:8px;">
            <div style="display:flex; align-items:center; gap:10px; padding:10px 12px; background:rgba(255,255,255,0.02); border-radius:10px; border:1px solid rgba(255,255,255,0.04);">
              {ICON_CHECK}
              <span style="font-size:13px; font-weight:500; color:#F8FAFC; text-decoration:line-through; opacity:0.6;">Math Homework (Chapter 4)</span>
            </div>
            <div style="display:flex; align-items:center; gap:10px; padding:10px 12px; background:rgba(255,255,255,0.02); border-radius:10px; border:1px solid rgba(255,255,255,0.04);">
              {ICON_CHECK}
              <span style="font-size:13px; font-weight:500; color:#F8FAFC; text-decoration:line-through; opacity:0.6;">Read Book for 20 Minutes</span>
            </div>
            <div style="display:flex; align-items:center; gap:10px; padding:10px 12px; background:rgba(255,255,255,0.03); border-radius:10px; border:1px solid rgba(255,255,255,0.08);">
              <div style="width:18px; height:18px; border-radius:6px; border:2px solid #64748B;"></div>
              <span style="font-size:13px; font-weight:600; color:#F8FAFC;">Pack School Bag for Tomorrow</span>
            </div>
          </div>
        </div>
        """
    },
    {
        "id": "scenario_rules_limits",
        "title": "Rules & Limits — High Precision Studio",
        "subtitle": "Nordic Obsidian with Quota Sliders, Category Badges & Strict Toggles",
        "badge": "Parental Governance UI • Low Cognitive Friction",
        "body_content": f"""
        <!-- Header -->
        <div style="display:flex; justify-content:space-between; align-items:center; padding:0 8px;">
          <div>
            <div style="font-size:13px; font-weight:600; color:#8A9E91; text-transform:uppercase; letter-spacing:0.5px;">Parental Control</div>
            <h2 style="font-size:24px; font-weight:800; color:#F2F5F3; letter-spacing:-0.5px; margin-top:2px;">Rules & Guardrails</h2>
          </div>
          <div style="padding:6px 14px; border-radius:999px; background:rgba(82,183,136,0.15); border:1px solid rgba(82,183,136,0.3); color:#52B788; font-size:12px; font-weight:700;">SAVED</div>
        </div>

        <!-- Master Schedules -->
        <div class="glass-card" style="padding:20px;">
          <div style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:0.5px; color:#8A9E91; margin-bottom:14px;">Master Time Quotas</div>

          <div style="display:flex; justify-content:space-between; align-items:center; padding:12px 0; border-bottom:1px solid rgba(255,255,255,0.06);">
            <div>
              <div style="font-size:15px; font-weight:600; color:#FFFFFF;">Weekday Screen Time</div>
              <div style="font-size:12px; color:#8A9E91;">Mon — Fri aggregate allowance</div>
            </div>
            <div style="font-size:17px; font-weight:700; color:#52B788;">3h 30m</div>
          </div>

          <div style="display:flex; justify-content:space-between; align-items:center; padding:12px 0; border-bottom:1px solid rgba(255,255,255,0.06);">
            <div>
              <div style="font-size:15px; font-weight:600; color:#FFFFFF;">Weekend Allowance</div>
              <div style="font-size:12px; color:#8A9E91;">Sat & Sun extended limit</div>
            </div>
            <div style="font-size:17px; font-weight:700; color:#D4AF37;">5h 00m</div>
          </div>

          <div style="display:flex; justify-content:space-between; align-items:center; padding:12px 0;">
            <div>
              <div style="font-size:15px; font-weight:600; color:#FFFFFF;">Bedtime Lockout</div>
              <div style="font-size:12px; color:#8A9E91;">All entertainment paused</div>
            </div>
            <div style="display:flex; align-items:center; gap:8px;">
              <span style="font-size:13px; font-weight:600; color:#F2F5F3;">9:00 PM</span>
              <div style="width:38px; height:22px; border-radius:12px; background:#52B788; position:relative;">
                <div style="position:absolute; right:2px; top:2px; width:18px; height:18px; border-radius:50%; background:#FFF;"></div>
              </div>
            </div>
          </div>
        </div>

        <!-- Category Restrictions -->
        <div class="glass-card" style="padding:20px;">
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:0.5px; color:#8A9E91;">Category Budgets</span>
            <span style="font-size:12px; color:#52B788; font-weight:600;">Edit Categories</span>
          </div>

          <div style="margin-bottom:14px;">
            <div style="display:flex; justify-content:space-between; font-size:13px; margin-bottom:6px;">
              <span style="color:#FFF; font-weight:600;">Gaming & Roblox</span>
              <span style="color:#8A9E91;">45m / 1h 00m</span>
            </div>
            <div style="height:6px; background:rgba(255,255,255,0.06); border-radius:4px; overflow:hidden;">
              <div style="width:75%; height:100%; background:linear-gradient(90deg, #52B788, #D4AF37); border-radius:4px;"></div>
            </div>
          </div>

          <div style="margin-bottom:14px;">
            <div style="display:flex; justify-content:space-between; font-size:13px; margin-bottom:6px;">
              <span style="color:#FFF; font-weight:600;">Social Media (Instagram/Snap)</span>
              <span style="color:#F87171; font-weight:600;">Limit Reached (1h)</span>
            </div>
            <div style="height:6px; background:rgba(255,255,255,0.06); border-radius:4px; overflow:hidden;">
              <div style="width:100%; height:100%; background:#EF4444; border-radius:4px;"></div>
            </div>
          </div>

          <div>
            <div style="display:flex; justify-content:space-between; font-size:13px; margin-bottom:6px;">
              <span style="color:#FFF; font-weight:600;">Learning & Education</span>
              <span style="color:#52B788;">Unlimited</span>
            </div>
            <div style="height:6px; background:rgba(255,255,255,0.06); border-radius:4px; overflow:hidden;">
              <div style="width:30%; height:100%; background:#52B788; border-radius:4px;"></div>
            </div>
          </div>
        </div>
        """
    },
    {
        "id": "scenario_safety_radar",
        "title": "Safety & Live Radar — Tactical Security",
        "subtitle": "Apple Titanium Glass with Real-time GPS Mesh & Boundary Telemetry",
        "badge": "Geofence Guardian • Millimeter Precision",
        "body_content": f"""
        <!-- Header -->
        <div style="display:flex; justify-content:space-between; align-items:center; padding:0 8px;">
          <div>
            <div style="font-size:13px; font-weight:600; color:#A1A1AA; text-transform:uppercase; letter-spacing:0.5px;">Live GPS Tracking</div>
            <h2 style="font-size:24px; font-weight:800; color:#FFFFFF; letter-spacing:-0.5px; margin-top:2px;">Child Location</h2>
          </div>
          <div style="display:flex; align-items:center; gap:6px; padding:6px 12px; border-radius:999px; background:rgba(16,185,129,0.12); border:1px solid rgba(16,185,129,0.25); color:#10B981; font-size:12px; font-weight:700;">
            <div style="width:6px; height:6px; border-radius:50%; background:#10B981; box-shadow:0 0 8px #10B981;"></div>
            LIVE
          </div>
        </div>

        <!-- Radar Map Mockup Card -->
        <div class="glass-card" style="padding:0; overflow:hidden; position:relative; height:240px; background:radial-gradient(circle at 50% 50%, #1E293B 0%, #0F172A 100%);">
          <!-- Grid lines -->
          <div style="position:absolute; inset:0; background-image:linear-gradient(rgba(255,255,255,0.04) 1px, transparent 1px), linear-gradient(90deg, rgba(255,255,255,0.04) 1px, transparent 1px); background-size:32px 32px;"></div>

          <!-- Concentric radar circles -->
          <div style="position:absolute; left:50%; top:50%; transform:translate(-50%, -50%); width:180px; height:180px; border-radius:50%; border:1px dashed rgba(59,130,246,0.3);"></div>
          <div style="position:absolute; left:50%; top:50%; transform:translate(-50%, -50%); width:100px; height:100px; border-radius:50%; border:1px solid rgba(59,130,246,0.4); background:rgba(59,130,246,0.06);"></div>

          <!-- Marker -->
          <div style="position:absolute; left:50%; top:50%; transform:translate(-50%, -50%); width:32px; height:32px; border-radius:50%; background:rgba(59,130,246,0.3); display:flex; align-items:center; justify-content:center; box-shadow:0 0 24px rgba(59,130,246,0.8);">
            <div style="width:14px; height:14px; border-radius:50%; background:#3B82F6; border:2px solid #FFFFFF;"></div>
          </div>

          <!-- Bottom floating overlay inside map -->
          <div style="position:absolute; bottom:12px; left:12px; right:12px; padding:10px 14px; border-radius:14px; background:rgba(15,23,42,0.85); backdrop-filter:blur(16px); border:1px solid rgba(255,255,255,0.1); display:flex; justify-content:space-between; align-items:center;">
            <div>
              <div style="font-size:14px; font-weight:700; color:#FFFFFF;">Delhi Public School, R.K. Puram</div>
              <div style="font-size:11px; color:#94A3B8;">Accuracy: &plusmn;4 meters &bull; Stationary for 42m</div>
            </div>
            <div style="font-size:18px;">📍</div>
          </div>
        </div>

        <!-- Geofence Details -->
        <div class="glass-card" style="padding:18px;">
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:0.5px; color:#A1A1AA;">Active Safe Zones</span>
            <span style="font-size:12px; color:#3B82F6; font-weight:600;">+ New Zone</span>
          </div>

          <div style="display:flex; align-items:center; justify-content:space-between; padding:10px 0; border-bottom:1px solid rgba(255,255,255,0.06);">
            <div style="display:flex; align-items:center; gap:10px;">
              <div style="width:32px; height:32px; border-radius:10px; background:rgba(16,185,129,0.15); display:flex; align-items:center; justify-content:center; color:#10B981; font-weight:700;">🏫</div>
              <div>
                <div style="font-size:14px; font-weight:600; color:#FFFFFF;">School Campus (500m radius)</div>
                <div style="font-size:11px; color:#10B981;">Currently Inside &bull; Entered 8:15 AM</div>
              </div>
            </div>
            <span style="font-size:12px; font-weight:600; color:#10B981;">SAFE</span>
          </div>

          <div style="display:flex; align-items:center; justify-content:space-between; padding:10px 0;">
            <div style="display:flex; align-items:center; gap:10px;">
              <div style="width:32px; height:32px; border-radius:10px; background:rgba(59,130,246,0.15); display:flex; align-items:center; justify-content:center; color:#3B82F6; font-weight:700;">🏡</div>
              <div>
                <div style="font-size:14px; font-weight:600; color:#FFFFFF;">Home Perimeter (200m radius)</div>
                <div style="font-size:11px; color:#94A3B8;">Automatic Alert on Arrival</div>
              </div>
            </div>
            <span style="font-size:12px; font-weight:600; color:#94A3B8;">STANDBY</span>
          </div>
        </div>
        """
    }
]

def generate_scenario_html(scen):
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
    background: rgba(99, 102, 241, 0.15);
    border: 1px solid rgba(99, 102, 241, 0.35);
    color: #A5B4FC;
    margin-bottom: 12px;
    text-transform: uppercase;
  }}
  .presentation-header h1 {{
    font-size: 28px;
    font-weight: 700;
    letter-spacing: -0.5px;
    margin-bottom: 6px;
    background: linear-gradient(180deg, #FFFFFF 0%, #94A3B8 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }}
  .presentation-header p {{ font-size: 15px; color: #94A3B8; line-height: 1.5; }}
  .phone-frame {{
    width: 420px;
    height: 890px;
    background: radial-gradient(circle at 80% 10%, rgba(99, 102, 241, 0.18) 0%, transparent 40%), radial-gradient(circle at 10% 60%, rgba(16, 185, 129, 0.14) 0%, transparent 45%), #080B11;
    border-radius: 54px;
    padding: 16px;
    position: relative;
    box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.12), 0 0 0 5px #1E222B, 0 30px 80px -15px rgba(0, 0, 0, 0.8);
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
    padding: 10px 24px 0 24px; color: #FFF; font-size: 14px; font-weight: 600; margin-bottom: 24px;
  }}
  .screen-content {{ padding: 0 12px; display: flex; flex-direction: column; gap: 16px; }}
  .glass-card {{
    background: rgba(17, 24, 39, 0.65);
    backdrop-filter: blur(28px);
    -webkit-backdrop-filter: blur(28px);
    border: 1px solid rgba(255, 255, 255, 0.08);
    border-radius: 24px;
    box-shadow: inset 0 1px 1px rgba(255, 255, 255, 0.1), 0 16px 36px -10px rgba(0, 0, 0, 0.5);
    overflow: hidden;
  }}
</style>
</head>
<body>
<div class="canvas">
  <div class="presentation-header">
    <div class="badge">{scen["badge"]}</div>
    <h1>{scen["title"]}</h1>
    <p>{scen["subtitle"]}</p>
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
      {scen["body_content"]}
    </div>
  </div>
</div>
</body>
</html>"""

def main():
    for scen in SCENARIOS:
        html_p = os.path.join(OUT_DIR, f"{scen['id']}.html")
        png_p = os.path.join(OUT_DIR, f"{scen['id']}.png")
        with open(html_p, "w", encoding="utf-8") as f:
            f.write(generate_scenario_html(scen))

        print(f"Rendering scenario {scen['id']} to {png_p}...")
        subprocess.run([
            EDGE_PATH, "--headless=new", "--disable-gpu", "--hide-scrollbars",
            f"--screenshot={png_p}", "--window-size=900,1200",
            f"file:///{html_p.replace(os.sep, '/')}"
        ], capture_output=True)
        print(f"  ✓ Rendered {scen['id']}.png")

if __name__ == "__main__":
    main()
