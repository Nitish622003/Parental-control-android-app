"""
Renders 6 brand-new, ultra-distinct creative visual paradigms using Microsoft Edge Headless:
6. Japanese Kintsugi & Urushi Lacquerware (Roiro black lacquer, gold repair seams, cinnabar vermilion)
7. Mariana Trench Bioluminescence (Abyssal void, translucent jellyfish bell glass, hyper-neon aqua & cyan)
8. Nordic Glacial Aurora (Polar abyss, crystalline ice borders, boreal emerald & solar violet waves)
9. Retro 1984 Outrun Synthwave (Deep void violet, wireframe perspective grid, neon hot pink & sun gold)
10. Solarpunk Botanical Greenhouse (Lush botanical canopy, Art Nouveau polished brass, sunlit amber)
11. Bauhaus Neo-Brutalism (Paper cream canvas, 3px solid black borders, 5px hard drop shadows, physical stickers)
"""
import subprocess
import os

OUT_DIR = r"D:\android_Project\mockup_gallery"
os.makedirs(OUT_DIR, exist_ok=True)
EDGE_PATH = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"

THEMES = [
    {
        "id": "creative_6_kintsugi_urushi",
        "title": "Japanese Kintsugi & Urushi Lacquerware",
        "subtitle": "Glossy Roiro Black Lacquer with Hairline Gold Seams & Cinnabar Vermilion",
        "badge": "Japanese Heritage • Maki-e Gold & Cinnabar",
        "css_extra": """
          .phone-frame {
            background: linear-gradient(180deg, #0E0E10 0%, #151417 50%, #0E0E10 100%);
            box-shadow: 0 0 0 1px rgba(212, 175, 55, 0.25), 0 30px 80px rgba(0,0,0,0.9), 0 0 60px rgba(212, 175, 55, 0.15);
          }
          .custom-card {
            background: linear-gradient(180deg, #1A191C 0%, #131214 100%);
            border: 1px solid transparent;
            border-image: linear-gradient(135deg, #ECC86A 0%, #D4AF37 50%, #997D3D 100%) 1;
            border-radius: 20px;
            padding: 20px;
            box-shadow: inset 0 1px 1px rgba(255, 255, 255, 0.12), 0 16px 36px rgba(0,0,0,0.7);
          }
          .gold-dust {
            position: absolute; width: 4px; height: 4px;
            background: #ECC86A; border-radius: 50%;
            box-shadow: 0 0 8px #D4AF37;
          }
        """,
        "particles": """
          <div class="gold-dust" style="top:110px; left:80px; opacity:0.8;"></div>
          <div class="gold-dust" style="top:250px; right:50px; width:6px; height:6px; opacity:0.9;"></div>
          <div class="gold-dust" style="top:490px; left:40px; opacity:0.6;"></div>
          <div class="gold-dust" style="top:680px; right:90px; opacity:0.75;"></div>
          <div class="gold-dust" style="top:820px; left:160px; width:5px; height:5px; opacity:0.85;"></div>
        """,
        "accent": "#C83E2B",
        "secondary_accent": "#D4AF37",
        "text_primary": "#F4F1EA",
        "text_muted": "#8F8A85",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:1px; color:#D4AF37;">⛩️ Kinrande Daily Quota</span>
            <span style="padding:4px 12px; border-radius:999px; font-size:12px; font-weight:700; background:rgba(200,62,43,0.2); color:#FCA5A5; border:1px solid rgba(200,62,43,0.4);">REST SECURE</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#F4F1EA; letter-spacing:-1px;">3h 45m</span>
            <span style="font-size:15px; color:#8F8A85;">/ 5h 00m limit</span>
          </div>
          <div style="height:8px; background:rgba(255,255,255,0.06); border-radius:999px; overflow:hidden; margin-bottom:12px;">
            <div style="width:75%; height:100%; background:linear-gradient(90deg, #D4AF37 0%, #C83E2B 100%); border-radius:999px; box-shadow:0 0 16px rgba(212,175,55,0.6);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:13px; color:#8F8A85;">
            <span>Remaining: <strong style="color:#D4AF37;">1h 15m</strong></span>
            <span>75% consumed</span>
          </div>
        """
    },
    {
        "id": "creative_7_mariana_abyss",
        "title": "Mariana Trench: Bioluminescent Abyss",
        "subtitle": "Abyssal Pelagic Void with Translucent Jellyfish Bell Cards & Electric Aqua Glow",
        "badge": "Deep Ocean • Organic Luminescence",
        "css_extra": """
          .phone-frame {
            background: radial-gradient(circle at 80% 20%, rgba(0, 242, 255, 0.12) 0%, transparent 50%),
                        linear-gradient(180deg, #02070D 0%, #06121E 50%, #02070D 100%);
            box-shadow: 0 0 0 1px rgba(0, 242, 255, 0.2), 0 30px 80px rgba(0,0,0,0.95), 0 0 70px rgba(0, 255, 163, 0.2);
          }
          .custom-card {
            background: linear-gradient(135deg, rgba(11, 30, 50, 0.60) 0%, rgba(6, 18, 30, 0.40) 100%);
            border: 1px solid rgba(0, 242, 255, 0.22);
            border-radius: 24px;
            padding: 20px;
            box-shadow: inset 0 1px 1px rgba(255, 255, 255, 0.15), 0 16px 36px rgba(0,0,0,0.5), 0 0 24px rgba(0, 242, 255, 0.12);
            backdrop-filter: blur(20px);
          }
          .biolum-bubble {
            position: absolute; width: 12px; height: 12px;
            background: radial-gradient(circle, #00FFA3 0%, rgba(0, 242, 255, 0.4) 60%, transparent 100%);
            border-radius: 50%;
            box-shadow: 0 0 14px #00FFA3;
          }
        """,
        "particles": """
          <div class="biolum-bubble" style="top:120px; right:70px; opacity:0.85;"></div>
          <div class="biolum-bubble" style="top:290px; left:50px; width:16px; height:16px; opacity:0.7;"></div>
          <div class="biolum-bubble" style="top:520px; right:40px; width:10px; height:10px; opacity:0.9;"></div>
          <div class="biolum-bubble" style="top:740px; left:80px; width:14px; height:14px; opacity:0.6;"></div>
        """,
        "accent": "#00FFA3",
        "secondary_accent": "#00F2FF",
        "text_primary": "#E0F7FA",
        "text_muted": "#7DA0B5",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:0.8px; color:#00FFA3;">🪼 Abyssal Depth Monitor</span>
            <span style="padding:4px 12px; border-radius:999px; font-size:12px; font-weight:700; background:rgba(0,255,163,0.18); color:#A7F3D0; border:1px solid rgba(0,255,163,0.4);">OPTIMAL DEPTH</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#E0F7FA; letter-spacing:-1px;">2h 50m</span>
            <span style="font-size:15px; color:#7DA0B5;">/ 4h 30m quota</span>
          </div>
          <div style="height:10px; background:rgba(255,255,255,0.08); border-radius:999px; overflow:hidden; margin-bottom:12px;">
            <div style="width:63%; height:100%; background:linear-gradient(90deg, #00FFA3 0%, #00F2FF 100%); border-radius:999px; box-shadow:0 0 20px rgba(0,255,163,0.6);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:13px; color:#7DA0B5;">
            <span>Remaining: <strong style="color:#00FFA3;">1h 40m</strong></span>
            <span>63% consumed</span>
          </div>
        """
    },
    {
        "id": "creative_8_nordic_aurora",
        "title": "Nordic Aurora: Glacial Ionosphere",
        "subtitle": "Polar Abyss with Crystalline Ice Borders & Shifting Emerald-Violet Light Waves",
        "badge": "Arctic Ethereal • Crystalline Frost",
        "css_extra": """
          .phone-frame {
            background: radial-gradient(circle at 20% 15%, rgba(5, 255, 161, 0.16) 0%, transparent 45%),
                        radial-gradient(circle at 85% 60%, rgba(158, 104, 255, 0.14) 0%, transparent 50%),
                        linear-gradient(180deg, #050A14 0%, #0D1929 60%, #050A14 100%);
            box-shadow: 0 0 0 1px rgba(0, 229, 255, 0.25), 0 30px 80px rgba(0,0,0,0.9), 0 0 70px rgba(5, 255, 161, 0.2);
          }
          .custom-card {
            background: rgba(13, 25, 41, 0.65);
            border: 1px solid rgba(151, 178, 200, 0.22);
            border-radius: 22px;
            padding: 20px;
            box-shadow: inset 0 1px 1px rgba(255, 255, 255, 0.2), 0 16px 36px rgba(0,0,0,0.6), 0 0 20px rgba(0, 229, 255, 0.1);
            backdrop-filter: blur(24px);
          }
          .ice-crystal {
            position: absolute; width: 6px; height: 6px;
            background: #F2FBFD; transform: rotate(45deg);
            box-shadow: 0 0 10px #00E5FF;
          }
        """,
        "particles": """
          <div class="ice-crystal" style="top:100px; left:90px; opacity:0.85;"></div>
          <div class="ice-crystal" style="top:270px; right:60px; width:8px; height:8px; opacity:0.9;"></div>
          <div class="ice-crystal" style="top:510px; left:45px; opacity:0.65;"></div>
          <div class="ice-crystal" style="top:710px; right:85px; width:7px; height:7px; opacity:0.75;"></div>
        """,
        "accent": "#05FFA1",
        "secondary_accent": "#9E68FF",
        "text_primary": "#F2FBFD",
        "text_muted": "#97B2C8",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:0.8px; color:#05FFA1;">🌌 Polar Sanctuary Quota</span>
            <span style="padding:4px 12px; border-radius:999px; font-size:12px; font-weight:700; background:rgba(5,255,161,0.18); color:#A7F3D0; border:1px solid rgba(5,255,161,0.35);">AURORA ACTIVE</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#F2FBFD; letter-spacing:-1px;">3h 15m</span>
            <span style="font-size:15px; color:#97B2C8;">/ 4h 30m limit</span>
          </div>
          <div style="height:10px; background:rgba(255,255,255,0.08); border-radius:999px; overflow:hidden; margin-bottom:12px;">
            <div style="width:72%; height:100%; background:linear-gradient(90deg, #05FFA1 0%, #00E5FF 50%, #9E68FF 100%); border-radius:999px; box-shadow:0 0 20px rgba(5,255,161,0.6);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:13px; color:#97B2C8;">
            <span>Remaining: <strong style="color:#05FFA1;">1h 15m</strong></span>
            <span>72% consumed</span>
          </div>
        """
    },
    {
        "id": "creative_9_outrun_synthwave",
        "title": "Retro 1984: Outrun Synthwave",
        "subtitle": "Deep Void Violet with Sunset Horizon Neon & Perspective Wireframe Grid",
        "badge": "80s Cyber Nostalgia • Neon Horizon",
        "css_extra": """
          .phone-frame {
            background: linear-gradient(180deg, #08020F 0%, #130826 40%, #21103D 75%, #3C1B66 100%);
            box-shadow: 0 0 0 1px rgba(255, 0, 127, 0.35), 0 30px 80px rgba(0,0,0,0.9), 0 0 80px rgba(255, 0, 127, 0.25);
          }
          .custom-card {
            background: rgba(19, 8, 38, 0.75);
            border: 1px solid rgba(255, 0, 127, 0.35);
            border-radius: 18px;
            padding: 20px;
            box-shadow: inset 0 1px 1px rgba(255, 255, 255, 0.15), 0 16px 36px rgba(0,0,0,0.7), 0 0 20px rgba(255, 0, 127, 0.15);
            backdrop-filter: blur(16px);
          }
          .neon-star {
            position: absolute; width: 4px; height: 4px;
            background: #00F0FF; border-radius: 50%;
            box-shadow: 0 0 8px #00F0FF;
          }
        """,
        "particles": """
          <div class="neon-star" style="top:90px; right:80px; opacity:0.9;"></div>
          <div class="neon-star" style="top:220px; left:60px; width:5px; height:5px; opacity:0.8;"></div>
          <div class="neon-star" style="top:470px; right:40px; opacity:0.75;"></div>
          <div class="neon-star" style="top:710px; left:90px; width:6px; height:6px; opacity:0.85;"></div>
        """,
        "accent": "#FF007F",
        "secondary_accent": "#FFD214",
        "text_primary": "#F4F9FF",
        "text_muted": "#B4C3D4",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:1px; color:#FF007F;">🕹️ Turbo Screen Quota</span>
            <span style="padding:4px 12px; border-radius:999px; font-size:12px; font-weight:700; background:rgba(255,0,127,0.2); color:#FF80BF; border:1px solid rgba(255,0,127,0.4);">OVERDRIVE ACTIVE</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#F4F9FF; letter-spacing:-1px;">4h 10m</span>
            <span style="font-size:15px; color:#B4C3D4;">/ 5h 00m limit</span>
          </div>
          <div style="height:10px; background:rgba(255,255,255,0.08); border-radius:999px; overflow:hidden; margin-bottom:12px;">
            <div style="width:83%; height:100%; background:linear-gradient(90deg, #FFD214 0%, #FF6C00 50%, #FF007F 100%); border-radius:999px; box-shadow:0 0 20px rgba(255,0,127,0.7);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:13px; color:#B4C3D4;">
            <span>Remaining: <strong style="color:#FFD214;">50m</strong></span>
            <span>83% consumed</span>
          </div>
        """
    },
    {
        "id": "creative_10_solarpunk_botanical",
        "title": "Solarpunk: Botanical Metropolis",
        "subtitle": "Deep Greenhouse Canopy with Polished Brass Hardware & Sunlit Amber Accents",
        "badge": "Lush Solarpunk • Sustainable Future",
        "css_extra": """
          .phone-frame {
            background: linear-gradient(180deg, #122617 0%, #1A3621 40%, #122617 100%);
            box-shadow: 0 0 0 1px rgba(212, 163, 89, 0.3), 0 30px 80px rgba(0,0,0,0.8), 0 0 70px rgba(78, 135, 82, 0.25);
          }
          .custom-card {
            background: rgba(22, 48, 29, 0.72);
            border: 1px solid rgba(212, 163, 89, 0.35);
            border-radius: 24px;
            padding: 20px;
            box-shadow: inset 0 1px 1px rgba(255, 255, 255, 0.15), 0 16px 36px rgba(0,0,0,0.5);
            backdrop-filter: blur(20px);
          }
          .sunbeam-mote {
            position: absolute; width: 6px; height: 6px;
            background: #F5D061; border-radius: 50%;
            box-shadow: 0 0 12px #F5D061;
          }
        """,
        "particles": """
          <div class="sunbeam-mote" style="top:110px; left:80px; opacity:0.8;"></div>
          <div class="sunbeam-mote" style="top:260px; right:50px; width:8px; height:8px; opacity:0.85;"></div>
          <div class="sunbeam-mote" style="top:500px; left:40px; opacity:0.65;"></div>
          <div class="sunbeam-mote" style="top:730px; right:80px; width:7px; height:7px; opacity:0.75;"></div>
        """,
        "accent": "#D4A359",
        "secondary_accent": "#4E8752",
        "text_primary": "#F7F8F4",
        "text_muted": "#8EA092",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:0.8px; color:#D4A359;">🌿 Greenhouse Energy Quota</span>
            <span style="padding:4px 12px; border-radius:999px; font-size:12px; font-weight:700; background:rgba(212,163,89,0.2); color:#FDE68A; border:1px solid rgba(212,163,89,0.4);">PHOTOSYNTHESIS</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#F7F8F4; letter-spacing:-1px;">3h 20m</span>
            <span style="font-size:15px; color:#8EA092;">/ 5h 00m limit</span>
          </div>
          <div style="height:10px; background:rgba(255,255,255,0.08); border-radius:999px; overflow:hidden; margin-bottom:12px;">
            <div style="width:67%; height:100%; background:linear-gradient(90deg, #4E8752 0%, #D4A359 100%); border-radius:999px; box-shadow:0 0 18px rgba(212,163,89,0.5);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:13px; color:#8EA092;">
            <span>Remaining: <strong style="color:#D4A359;">1h 40m</strong></span>
            <span>67% consumed</span>
          </div>
        """
    },
    {
        "id": "creative_11_bauhaus_brutalism",
        "title": "Bauhaus Neo-Brutalism: Raw Modernism",
        "subtitle": "Paper Cream Canvas with Solid 3px Black Borders, Hard Drop Shadows & Physical Stickers",
        "badge": "Neo-Brutalism • Zero Blur Tactile",
        "css_extra": """
          .phone-frame {
            background: #F5F2EB;
            box-shadow: 0 0 0 3px #000000, 0 30px 80px rgba(0,0,0,0.3);
          }
          .custom-card {
            background: #FFFFFF;
            border: 3px solid #000000;
            border-radius: 0px;
            padding: 20px;
            box-shadow: 5px 5px 0px #000000;
          }
          .sticker-tag {
            position: absolute;
            background: #FFE500;
            color: #000000;
            font-weight: 800;
            font-size: 11px;
            text-transform: uppercase;
            padding: 4px 8px;
            border: 2px solid #000000;
            box-shadow: 2px 2px 0px #000000;
            transform: rotate(-4deg);
          }
        """,
        "particles": """
          <div class="sticker-tag" style="top:110px; right:45px;">VERIFIED</div>
          <div class="sticker-tag" style="top:460px; left:35px; transform:rotate(3deg); background:#00F0A0;">SHIELD 100%</div>
        """,
        "accent": "#FF3B30",
        "secondary_accent": "#1040E0",
        "text_primary": "#000000",
        "text_muted": "#555555",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:800; text-transform:uppercase; letter-spacing:0.5px; color:#000000;">📐 DAILY QUOTA STATUS</span>
            <span style="padding:4px 10px; border:2px solid #000; font-size:11px; font-weight:800; background:#FFE500; color:#000; box-shadow:2px 2px 0px #000;">STRICT</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:900; color:#000000; letter-spacing:-1px;">3H 30M</span>
            <span style="font-size:15px; font-weight:700; color:#555555;">/ 5H 00M</span>
          </div>
          <div style="height:12px; background:#E3E3E0; border:2px solid #000; margin-bottom:12px;">
            <div style="width:70%; height:100%; background:#FF3B30;"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:12px; font-weight:800; color:#000000;">
            <span>REMAINING: 1H 30M</span>
            <span>70% USED</span>
          </div>
        """
    }
]

def generate_html(theme):
    is_brutalist = "bauhaus" in theme["id"]
    border_radius = "0px" if is_brutalist else "16px"
    pill_radius = "0px" if is_brutalist else "999px"
    card_border = "border: 3px solid #000; box-shadow: 4px 4px 0px #000;" if is_brutalist else "border: 1px solid rgba(255,255,255,0.15);"

    return f"""<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<style>
  * {{ box-sizing: border-box; margin: 0; padding: 0; font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; }}
  body {{
    background: #050608;
    color: #F8FAFC;
    min-height: 100vh;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 30px;
  }}
  .showcase-header {{
    text-align: center;
    margin-bottom: 24px;
    max-width: 600px;
  }}
  .badge {{
    display: inline-block;
    padding: 6px 16px;
    border-radius: {pill_radius};
    font-size: 12px;
    font-weight: 700;
    text-transform: uppercase;
    letter-spacing: 0.8px;
    background: rgba(255, 255, 255, 0.08);
    color: {theme['accent']};
    border: 1px solid rgba(255, 255, 255, 0.15);
    margin-bottom: 12px;
  }}
  h1 {{
    font-size: 28px;
    font-weight: 800;
    letter-spacing: -0.5px;
    margin-bottom: 8px;
    color: #FFFFFF;
  }}
  p.subtitle {{
    font-size: 14px;
    color: #94A3B8;
  }}
  .phone-frame {{
    width: 412px;
    height: 892px;
    border-radius: {border_radius if is_brutalist else "44px"};
    padding: 24px;
    display: flex;
    flex-direction: column;
    position: relative;
    overflow: hidden;
  }}
  .notch {{
    width: 120px;
    height: 28px;
    background: #000000;
    border-radius: 0 0 16px 16px;
    margin: -24px auto 16px auto;
  }}
  {theme["css_extra"]}
</style>
</head>
<body>

<div class="showcase-header">
  <div class="badge">{theme["badge"]}</div>
  <h1>{theme["title"]}</h1>
  <p class="subtitle">{theme["subtitle"]}</p>
</div>

<div class="phone-frame">
  {theme["particles"]}
  <div class="notch"></div>

  <!-- Content Container -->
  <div style="flex:1; display:flex; flex-direction:column; justify-content:space-between; z-index:2; position:relative;">

    <!-- Top Bar -->
    <div style="display:flex; justify-content:space-between; align-items:center;">
      <div style="display:flex; align-items:center; gap:10px;">
        <div style="width:36px; height:36px; border-radius:{border_radius if is_brutalist else "10px"}; background:{theme['accent']}; display:flex; align-items:center; justify-content:center; color:#000; font-weight:800; font-size:18px; {card_border if is_brutalist else ''}">🛡️</div>
        <div>
          <div style="font-size:16px; font-weight:700; color:{theme['text_primary']};">Parental Guard</div>
          <div style="font-size:11px; color:{theme['text_muted']};">Active Protection</div>
        </div>
      </div>
      <div style="padding:6px 14px; border-radius:{pill_radius}; font-size:12px; font-weight:700; background:rgba(0,0,0,0.2); color:{theme['text_primary']}; border:1px solid rgba(255,255,255,0.15); {card_border if is_brutalist else ''}">Child: Aarav</div>
    </div>

    <!-- Main Stack -->
    <div style="display:flex; flex-direction:column; gap:16px; margin:auto 0;">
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

        <div style="display:flex; justify-content:space-between; align-items:center; padding:10px 12px; background:{'#E3E3E0' if is_brutalist else 'rgba(0,0,0,0.15)'}; border-radius:{border_radius if is_brutalist else '12px'}; margin-bottom:8px; {'border: 2px solid #000;' if is_brutalist else ''}">
          <div>
            <div style="font-size:14px; font-weight:700; color:{theme['text_primary']};">YouTube</div>
            <div style="font-size:11px; color:{theme['text_muted']};">Entertainment</div>
          </div>
          <div style="text-align:right;">
            <div style="font-size:14px; font-weight:700; color:{theme['text_primary']};">1h 12m</div>
            <div style="font-size:11px; color:{theme['accent']};">45m left</div>
          </div>
        </div>

        <div style="display:flex; justify-content:space-between; align-items:center; padding:10px 12px; background:{'#E3E3E0' if is_brutalist else 'rgba(0,0,0,0.15)'}; border-radius:{border_radius if is_brutalist else '12px'}; {'border: 2px solid #000;' if is_brutalist else ''}">
          <div>
            <div style="font-size:14px; font-weight:700; color:{theme['text_primary']};">Instagram</div>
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
