"""
Renders 5 distinct new creative visual paradigms using Microsoft Edge Headless:
1. Studio Ghibli "Spirit Forest" (Anime Nature with falling sakura leaves)
2. Makoto Shinkai "Twilight Comet" (Anime Kataware-doki sky & comet glow)
3. Cyberpunk "Neo-Tokyo HUD" (Sci-Fi FUI with chamfered brackets & neon cyan)
4. Japanese Zen "Wabi-Sabi Claymorphism" (Tactile 3D Matte Clay & Ceremonial Matcha)
5. Haute Horlogerie "Patek Philippe" (Skeuomorphic Guilloche & Brushed Titanium)
"""
import subprocess
import os

OUT_DIR = r"D:\android_Project\mockup_gallery"
os.makedirs(OUT_DIR, exist_ok=True)
EDGE_PATH = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"

THEMES = [
    {
        "id": "creative_1_ghibli_forest",
        "title": "Studio Ghibli: Spirit Forest",
        "subtitle": "Warm Gouache Canvas with Falling Leaves & Bathhouse Vermilion Accents",
        "badge": "Anime Aesthetic • Organic Hand-Drawn Warmth",
        "css_extra": """
          .phone-frame {
            background: linear-gradient(180deg, #1A161E 0%, #201A26 50%, #2A1F30 100%);
            box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1), 0 30px 80px rgba(0,0,0,0.8), 0 0 80px rgba(214, 69, 69, 0.2);
          }
          /* Falling leaves particles simulated */
          .leaf {
            position: absolute; width: 14px; height: 18px;
            background: linear-gradient(135deg, #E59DAE, #D64545);
            border-radius: 2px 14px 2px 14px;
            opacity: 0.65;
            filter: drop-shadow(0 4px 6px rgba(0,0,0,0.3));
          }
          .custom-card {
            background: rgba(39, 33, 45, 0.78);
            border: 1px solid rgba(229, 178, 93, 0.25);
            border-radius: 26px;
            padding: 20px;
            box-shadow: inset 0 1px 1px rgba(255, 255, 255, 0.15), 0 16px 32px rgba(0,0,0,0.4);
            backdrop-filter: blur(20px);
          }
        """,
        "particles": """
          <div class="leaf" style="top:90px; left:60px; transform:rotate(25deg);"></div>
          <div class="leaf" style="top:220px; right:40px; transform:rotate(-40deg); width:12px; height:15px; opacity:0.5;"></div>
          <div class="leaf" style="top:480px; left:30px; transform:rotate(65deg); opacity:0.75;"></div>
          <div class="leaf" style="top:650px; right:70px; transform:rotate(15deg); width:16px; height:20px;"></div>
          <div class="leaf" style="top:780px; left:120px; transform:rotate(-20deg); opacity:0.4;"></div>
        """,
        "accent": "#D64545",
        "secondary_accent": "#E5B25D",
        "text_primary": "#F7F4EB",
        "text_muted": "#948B99",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:0.6px; color:#E5B25D;">🍃 Spirit Garden Quota</span>
            <span style="padding:4px 12px; border-radius:999px; font-size:12px; font-weight:700; background:rgba(214,69,69,0.18); color:#FCA5A5; border:1px solid rgba(214,69,69,0.35);">REST ACTIVE</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#F7F4EB; letter-spacing:-1px;">3h 42m</span>
            <span style="font-size:15px; color:#948B99;">/ 5h 00m limit</span>
          </div>
          <div style="height:10px; background:rgba(255,255,255,0.08); border-radius:999px; overflow:hidden; margin-bottom:12px;">
            <div style="width:74%; height:100%; background:linear-gradient(90deg, #E5B25D 0%, #D64545 100%); border-radius:999px; box-shadow:0 0 16px rgba(214,69,69,0.5);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:13px; color:#948B99;">
            <span>Remaining: <strong style="color:#E5B25D;">1h 18m</strong></span>
            <span>74% consumed</span>
          </div>
        """
    },
    {
        "id": "creative_2_shinkai_twilight",
        "title": "Makoto Shinkai: Twilight Comet",
        "subtitle": "Magic Hour Sky Gradient with Glowing Comet Cyan & Horizon Magenta",
        "badge": "Cinematic Anime • Kataware-doki Sunset",
        "css_extra": """
          .phone-frame {
            background: linear-gradient(180deg, #0D1326 0%, #1C2541 40%, #4A3E72 70%, #C74D76 100%);
            box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.15), 0 30px 80px rgba(0,0,0,0.8), 0 0 100px rgba(56, 217, 214, 0.25);
          }
          /* Comet streak */
          .comet {
            position: absolute; top: 120px; right: 30px; width: 140px; height: 2px;
            background: linear-gradient(90deg, transparent 0%, rgba(56, 217, 214, 0.8) 70%, #FFFFFF 100%);
            transform: rotate(-35deg);
            box-shadow: 0 0 12px #38D9D6;
          }
          .custom-card {
            background: rgba(28, 37, 65, 0.72);
            border: 1px solid rgba(56, 217, 214, 0.25);
            border-radius: 26px;
            padding: 20px;
            box-shadow: inset 0 1px 1px rgba(255, 255, 255, 0.2), 0 16px 36px rgba(13, 19, 38, 0.7);
            backdrop-filter: blur(24px);
          }
        """,
        "particles": """
          <div class="comet"></div>
          <div style="position:absolute; top:80px; left:80px; width:3px; height:3px; border-radius:50%; background:#FFF; box-shadow:0 0 6px #FFF;"></div>
          <div style="position:absolute; top:180px; left:40px; width:2px; height:2px; border-radius:50%; background:#FFF; opacity:0.6;"></div>
          <div style="position:absolute; top:240px; right:90px; width:3px; height:3px; border-radius:50%; background:#38D9D6; box-shadow:0 0 8px #38D9D6;"></div>
        """,
        "accent": "#38D9D6",
        "secondary_accent": "#C74D76",
        "text_primary": "#EDF6F9",
        "text_muted": "#8E9BB4",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:0.6px; color:#38D9D6;">☄ Twilight Telemetry</span>
            <span style="padding:4px 12px; border-radius:999px; font-size:12px; font-weight:700; background:rgba(56,217,214,0.15); color:#38D9D6; border:1px solid rgba(56,217,214,0.35);">COMET ACTIVE</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#EDF6F9; letter-spacing:-1px;">3h 42m</span>
            <span style="font-size:15px; color:#8E9BB4;">/ 5h 00m limit</span>
          </div>
          <div style="height:10px; background:rgba(255,255,255,0.08); border-radius:999px; overflow:hidden; margin-bottom:12px;">
            <div style="width:74%; height:100%; background:linear-gradient(90deg, #C74D76 0%, #38D9D6 100%); border-radius:999px; box-shadow:0 0 16px rgba(56,217,214,0.6);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:13px; color:#8E9BB4;">
            <span>Remaining: <strong style="color:#38D9D6;">1h 18m</strong></span>
            <span>74% consumed</span>
          </div>
        """
    },
    {
        "id": "creative_3_cyberpunk_hud",
        "title": "Cyberpunk: Neo-Tokyo HUD",
        "subtitle": "Futuristic User Interface (FUI) with Chamfered Corners & Neon Synthetic Cyan",
        "badge": "Sci-Fi Cyberpunk HUD • Zero Generic Blur",
        "css_extra": """
          .phone-frame {
            background: #05050A;
            box-shadow: 0 0 0 1px rgba(0, 240, 255, 0.3), 0 30px 80px rgba(0,0,0,0.9), 0 0 100px rgba(0, 240, 255, 0.2);
            /* Scanline effect */
            background-image: repeating-linear-gradient(0deg, transparent 0px, transparent 2px, rgba(0, 240, 255, 0.015) 2px, rgba(0, 240, 255, 0.015) 4px);
          }
          .custom-card {
            background: rgba(13, 14, 21, 0.92);
            border: 1px solid #00F0FF;
            border-radius: 4px;
            padding: 20px;
            box-shadow: 0 0 14px rgba(0, 240, 255, 0.25), inset 0 0 10px rgba(0, 240, 255, 0.08);
            position: relative;
            clip-path: polygon(0 0, calc(100% - 14px) 0, 100% 14px, 100% 100%, 14px 100%, 0 calc(100% - 14px));
          }
          .custom-card::before {
            content: '┌ SYS_DATA ┐';
            position: absolute; top: 4px; right: 8px; font-size: 9px; font-family: monospace; color: #00F0FF; opacity: 0.7;
          }
        """,
        "particles": "",
        "accent": "#00F0FF",
        "secondary_accent": "#FF0055",
        "text_primary": "#E0F8FF",
        "text_muted": "#60738A",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:1px; color:#00F0FF; font-family:monospace;">[TELEMETRY_CORE]</span>
            <span style="padding:2px 8px; font-size:11px; font-weight:700; background:rgba(0,240,255,0.15); color:#00F0FF; border:1px solid #00F0FF; font-family:monospace;">GRID_ONLINE</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#E0F8FF; letter-spacing:-1px; font-family:monospace;">03:42:00</span>
            <span style="font-size:13px; color:#60738A; font-family:monospace;">/ 05:00:00 MAX</span>
          </div>
          <div style="height:8px; background:#141824; border:1px solid #1C2237; overflow:hidden; margin-bottom:12px;">
            <div style="width:74%; height:100%; background:#00F0FF; box-shadow:0 0 12px #00F0FF;"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:12px; color:#60738A; font-family:monospace;">
            <span>REMAINING: <strong style="color:#00F0FF;">01:18:00</strong></span>
            <span>QUOTA: 74.0%</span>
          </div>
        """
    },
    {
        "id": "creative_4_zen_claymorphism",
        "title": "Japanese Zen: Wabi-Sabi Claymorphism",
        "subtitle": "Tactile Matte 3D Clay with Ceremonial Matcha & Bizen Terracotta (No Glass)",
        "badge": "Tactile Claymorphism • Matte Physicality",
        "css_extra": """
          .phone-frame {
            background: #F4F0E8;
            box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.08), 0 30px 80px rgba(140, 130, 115, 0.3);
          }
          .custom-card {
            background-color: #E8DFD0;
            border-radius: 28px;
            padding: 22px;
            border: 1px solid rgba(255, 255, 255, 0.6);
            /* True Claymorphism: Matte 3D inner + outer highlights */
            box-shadow:
              0 16px 28px -6px rgba(140, 130, 115, 0.25),
              inset 4px 4px 8px rgba(255, 255, 255, 0.8),
              inset -6px -6px 12px rgba(184, 172, 155, 0.5);
          }
        """,
        "particles": "",
        "accent": "#5F6F52",
        "secondary_accent": "#C47A53",
        "text_primary": "#2C2F2B",
        "text_muted": "#8B887D",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:0.6px; color:#5F6F52;">🍵 Mindful Usage</span>
            <span style="padding:4px 14px; border-radius:999px; font-size:12px; font-weight:700; background:#5F6F52; color:#F4F0E8; box-shadow:0 4px 10px rgba(95,111,82,0.3), inset 2px 2px 4px rgba(255,255,255,0.3);">ZEN REST</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#2C2F2B; letter-spacing:-1px;">3h 42m</span>
            <span style="font-size:15px; color:#8B887D;">of 5h allowance</span>
          </div>
          <div style="height:12px; background:#D8CFBE; border-radius:999px; overflow:hidden; margin-bottom:12px; box-shadow:inset 2px 2px 4px rgba(0,0,0,0.15);">
            <div style="width:74%; height:100%; background:linear-gradient(90deg, #94A684 0%, #5F6F52 100%); border-radius:999px;"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:13px; color:#8B887D;">
            <span>Remaining: <strong style="color:#5F6F52;">1h 18m</strong></span>
            <span>74% mindfully used</span>
          </div>
        """
    },
    {
        "id": "creative_5_patek_horology",
        "title": "Haute Horlogerie: Patek Guilloché",
        "subtitle": "Skeuomorphic Luxury Dial with Engine-Turned Guilloché & Brushed Titanium",
        "badge": "High Horology Skeuomorphism • Physical Craftsmanship",
        "css_extra": """
          .phone-frame {
            background: #0B0C0D;
            box-shadow: 0 0 0 2px #4C5055, 0 30px 80px rgba(0,0,0,0.9), 0 0 80px rgba(229, 195, 120, 0.2);
          }
          .custom-card {
            background-color: #1A1C1E;
            /* Clous de Paris Guilloche hobnail pattern */
            background-image:
              linear-gradient(135deg, #2A2E33 25%, transparent 25%),
              linear-gradient(225deg, #2A2E33 25%, transparent 25%),
              linear-gradient(315deg, #101113 25%, transparent 25%),
              linear-gradient(45deg, #101113 25%, transparent 25%);
            background-size: 8px 8px;
            background-position: 0 0, 4px 0, 4px -4px, 0px 4px;
            border-radius: 24px;
            padding: 22px;
            border: 1px solid #3A3F45;
            box-shadow: inset 0 2px 4px rgba(255, 255, 255, 0.15), inset 0 -4px 8px rgba(0, 0, 0, 0.7), 0 20px 40px rgba(0,0,0,0.8);
          }
        """,
        "particles": "",
        "accent": "#E5C378",
        "secondary_accent": "#9BA1A6",
        "text_primary": "#FFF4D0",
        "text_muted": "#8F959C",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:1px; color:#E5C378;">CHRONOMETER DIAL</span>
            <span style="padding:4px 12px; border-radius:6px; font-size:11px; font-weight:700; background:linear-gradient(135deg, #E5C378, #C59B4B); color:#0B0C0D; box-shadow:0 2px 8px rgba(229,195,120,0.4);">SWISS CERTIFIED</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#FFF4D0; letter-spacing:-1px;">IIIh XLII m</span>
            <span style="font-size:14px; color:#8F959C;">/ 5h Reserve</span>
          </div>
          <div style="height:8px; background:#101113; border:1px solid #2B2D31; border-radius:4px; overflow:hidden; margin-bottom:12px;">
            <div style="width:74%; height:100%; background:linear-gradient(90deg, #9BA1A6 0%, #E5C378 100%); box-shadow:0 0 10px rgba(229,195,120,0.5);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:13px; color:#8F959C;">
            <span>Power Reserve Left: <strong style="color:#E5C378;">1h 18m</strong></span>
            <span>74% Escapement</span>
          </div>
        """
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
    display: flex; justify-content: center; align-items: center; min-height: 100vh; padding: 40px 20px;
  }}
  .canvas {{ display: flex; flex-direction: column; align-items: center; gap: 24px; }}
  .presentation-header {{ text-align: center; color: #F8FAFC; max-width: 560px; }}
  .badge {{
    display: inline-flex; align-items: center; gap: 6px; padding: 6px 14px; border-radius: 999px;
    font-size: 13px; font-weight: 600; letter-spacing: 0.5px;
    background: rgba(255, 255, 255, 0.08); border: 1px solid rgba(255, 255, 255, 0.15);
    color: {theme["accent"]}; margin-bottom: 12px; text-transform: uppercase;
  }}
  .presentation-header h1 {{
    font-size: 28px; font-weight: 700; letter-spacing: -0.5px; margin-bottom: 6px; color: #FFFFFF;
  }}
  .presentation-header p {{ font-size: 15px; color: #94A3B8; line-height: 1.5; }}

  .phone-frame {{
    width: 420px; height: 890px; border-radius: 54px; padding: 16px; position: relative; overflow: hidden;
  }}
  {theme["css_extra"]}

  .dynamic-island {{
    position: absolute; top: 22px; left: 50%; transform: translateX(-50%);
    width: 126px; height: 35px; background: #000; border-radius: 20px; z-index: 100;
  }}
  .status-bar {{
    display: flex; justify-content: space-between; align-items: center;
    padding: 10px 24px 0 24px; color: {theme["text_primary"]}; font-size: 14px; font-weight: 600; margin-bottom: 24px;
  }}
  .screen-content {{ padding: 0 12px; display: flex; flex-direction: column; gap: 16px; position: relative; z-index: 10; }}

  .app-bar {{
    display: flex; justify-content: space-between; align-items: center; padding: 4px 6px;
  }}
  .brand-text h2 {{ font-size: 17px; font-weight: 700; color: {theme["text_primary"]}; }}
  .brand-text span {{ font-size: 12px; color: {theme["text_muted"]}; }}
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
    <div class="dynamic-island"></div>
    {theme["particles"]}

    <div class="status-bar">
      <span>9:41</span>
      <div style="display:flex; gap:6px; align-items:center;">
        <span style="font-size:12px;">5G</span>
        <span style="font-size:12px;">100%</span>
      </div>
    </div>

    <div class="screen-content">
      <div class="app-bar">
        <div class="brand-text">
          <h2>ParentShield</h2>
          <span>Arjun's Galaxy S24 Ultra</span>
        </div>
        <div style="width:36px; height:36px; border-radius:50%; background:rgba(255,255,255,0.06); display:flex; align-items:center; justify-content:center; color:{theme['accent']}; font-size:16px;">
          ✦
        </div>
      </div>

      <!-- Hero Card -->
      <div class="custom-card">
        {theme["hero_card_content"]}
      </div>

      <!-- Bento Grid (2 Cards) -->
      <div style="display:grid; grid-template-columns:1fr 1fr; gap:12px;">
        <div class="custom-card" style="padding:16px; height:130px; display:flex; flex-direction:column; justify-content:space-between;">
          <div style="font-size:12px; font-weight:700; text-transform:uppercase; color:{theme['text_muted']};">Geofence</div>
          <div>
            <div style="font-size:18px; font-weight:700; color:{theme['text_primary']};">DPS Campus</div>
            <div style="font-size:11px; color:{theme['accent']};">Safe Boundary</div>
          </div>
          <span style="font-size:10px; color:{theme['text_muted']};">Verified 2m ago</span>
        </div>

        <div class="custom-card" style="padding:16px; height:130px; display:flex; flex-direction:column; justify-content:space-between;">
          <div style="font-size:12px; font-weight:700; text-transform:uppercase; color:{theme['text_muted']};">Shield Status</div>
          <div>
            <div style="font-size:18px; font-weight:700; color:{theme['text_primary']};">12 Blocked</div>
            <div style="font-size:11px; color:{theme['secondary_accent']};">Zero Overrides</div>
          </div>
          <span style="font-size:10px; color:{theme['text_muted']};">Strict Filter ON</span>
        </div>
      </div>

      <!-- App Rows -->
      <div class="custom-card" style="padding:16px;">
        <div style="display:flex; justify-content:space-between; margin-bottom:12px;">
          <span style="font-size:12px; font-weight:700; text-transform:uppercase; color:{theme['text_muted']};">App Usage</span>
          <span style="font-size:12px; font-weight:600; color:{theme['accent']};">Details &rarr;</span>
        </div>

        <div style="display:flex; justify-content:space-between; align-items:center; padding:10px 12px; background:rgba(0,0,0,0.15); border-radius:12px; margin-bottom:8px;">
          <div>
            <div style="font-size:14px; font-weight:600; color:{theme['text_primary']};">YouTube</div>
            <div style="font-size:11px; color:{theme['text_muted']};">Entertainment</div>
          </div>
          <div style="text-align:right;">
            <div style="font-size:14px; font-weight:700; color:{theme['text_primary']};">1h 12m</div>
            <div style="font-size:11px; color:{theme['accent']};">45m left</div>
          </div>
        </div>

        <div style="display:flex; justify-content:space-between; align-items:center; padding:10px 12px; background:rgba(0,0,0,0.15); border-radius:12px;">
          <div>
            <div style="font-size:14px; font-weight:600; color:{theme['text_primary']};">Instagram</div>
            <div style="font-size:11px; color:{theme['text_muted']};">Social Media</div>
          </div>
          <div style="text-align:right;">
            <div style="font-size:14px; font-weight:700; color:{theme['text_primary']};">48m</div>
            <div style="font-size:11px; color:{theme['text_muted']};">12m left</div>
          </div>
        </div>
      </div>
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
