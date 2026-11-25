"""
Renders 6 brand-new, radically distinct creative visual paradigms using Microsoft Edge Headless:
12. NASA Apollo & Artemis Mission Control Telemetry (MOCR console slate, SLS rocket orange, phosphor CRT green)
13. Dune Arrakis Desert Sci-Fi (Basalt void, scorched sand ochre, electric cyan Spice Eyes of Ibad)
14. Dark Academia & Alchemical Grimoire (Tooled leather, antique gilt filigree, oxblood wax seal CTA)
15. Y2K Liquid Iridescent Chrome (Molten liquid chrome edges, holographic pastel sheen, starburst flares)
16. Architectural Brutalism (Tadao Ando board-formed concrete slabs, oxidized copper verdigris patina)
17. Memphis Milano 1980s Postmodernism (Laminate cream, terrazzo confetti, clashing canary & hot pink, 3px black strokes)
"""
import subprocess
import os

OUT_DIR = r"D:\android_Project\mockup_gallery"
os.makedirs(OUT_DIR, exist_ok=True)
EDGE_PATH = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"

THEMES = [
    {
        "id": "creative_12_nasa_telemetry",
        "title": "NASA Apollo & Artemis: Mission Control Telemetry",
        "subtitle": "Deep Space Void with Apollo MOCR Slate, SLS Booster Orange & Phosphor Green CRT",
        "badge": "Aerospace Telemetry • Flight Operations HUD",
        "font_family": "'Courier New', Courier, monospace",
        "css_extra": """
          .phone-frame {
            background: linear-gradient(180deg, #070A12 0%, #0E1424 50%, #070A12 100%);
            box-shadow: 0 0 0 1px rgba(0, 229, 255, 0.25), 0 30px 80px rgba(0,0,0,0.95), 0 0 60px rgba(252, 61, 33, 0.15);
            font-family: 'Space Mono', 'Courier New', monospace;
          }
          .custom-card {
            background: #0E1424;
            border: 1px solid #22314E;
            border-radius: 8px;
            padding: 18px;
            box-shadow: 0 12px 28px rgba(0,0,0,0.8);
          }
          .reticle-dot {
            position: absolute; width: 4px; height: 4px;
            background: #00E5FF; border-radius: 50%;
            box-shadow: 0 0 8px #00E5FF;
          }
        """,
        "particles": """
          <div class="reticle-dot" style="top:120px; left:60px; opacity:0.8;"></div>
          <div class="reticle-dot" style="top:280px; right:50px; width:6px; height:6px; opacity:0.9;"></div>
          <div class="reticle-dot" style="top:520px; left:40px; opacity:0.65;"></div>
          <div class="reticle-dot" style="top:740px; right:80px; opacity:0.75;"></div>
        """,
        "accent": "#FC3D21",
        "secondary_accent": "#00E676",
        "text_primary": "#F8FAFC",
        "text_muted": "#8B95A5",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px; font-family:monospace;">
            <span style="font-size:11px; font-weight:700; text-transform:uppercase; letter-spacing:1px; color:#00E5FF;">🛰️ MET: 04:18:22 // MOCR-2</span>
            <span style="padding:3px 10px; border-radius:4px; font-size:11px; font-weight:800; background:rgba(0,230,118,0.15); color:#00E676; border:1px solid #00E676;">COMM LOCK: NOMINAL</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:10px; font-family:monospace;">
            <span style="font-size:38px; font-weight:800; color:#F8FAFC; letter-spacing:-1px;">03:42:00</span>
            <span style="font-size:13px; color:#8B95A5;">/ 05:00:00 CAP</span>
          </div>
          <div style="height:8px; background:#172136; border:1px solid #22314E; border-radius:2px; overflow:hidden; margin-bottom:12px;">
            <div style="width:74%; height:100%; background:linear-gradient(90deg, #00E676 0%, #00E5FF 70%, #FC3D21 100%);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:12px; font-family:monospace; color:#8B95A5;">
            <span>RESERVE: <strong style="color:#00E676;">01:18:00</strong></span>
            <span>DELTA-V: <strong style="color:#FC3D21;">74% BURN</strong></span>
          </div>
        """
    },
    {
        "id": "creative_13_dune_arrakis",
        "title": "Dune Arrakis: Desert Sci-Fi & Melange",
        "subtitle": "Scorched Sandstone Ochre with Monolithic Basalt & Eyes of Ibad Spice Blue",
        "badge": "Brutalist Sci-Fi • Melange Spice Glow",
        "css_extra": """
          .phone-frame {
            background: linear-gradient(180deg, #0D0C0B 0%, #171513 40%, #0D0C0B 100%);
            box-shadow: 0 0 0 1px rgba(200, 125, 50, 0.3), 0 30px 80px rgba(0,0,0,0.95), 0 0 60px rgba(0, 240, 255, 0.15);
          }
          .custom-card {
            background: #1A1815;
            border: 1px solid #322E29;
            border-radius: 0px;
            padding: 20px;
            box-shadow: 0 16px 36px rgba(0,0,0,0.8);
          }
          .spice-particle {
            position: absolute; width: 4px; height: 4px;
            background: #00F0FF; border-radius: 50%;
            box-shadow: 0 0 10px #00F0FF;
          }
        """,
        "particles": """
          <div class="spice-particle" style="top:100px; right:70px; opacity:0.9;"></div>
          <div class="spice-particle" style="top:260px; left:50px; width:6px; height:6px; opacity:0.85;"></div>
          <div class="spice-particle" style="top:480px; right:40px; opacity:0.75;"></div>
          <div class="spice-particle" style="top:710px; left:90px; width:5px; height:5px; opacity:0.8;"></div>
        """,
        "accent": "#C87D32",
        "secondary_accent": "#00F0FF",
        "text_primary": "#F4EFEA",
        "text_muted": "#A89882",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:11px; font-weight:800; text-transform:uppercase; letter-spacing:2px; color:#C87D32;">✦ SIETCH TABR WATER QUOTA</span>
            <span style="padding:4px 10px; font-size:11px; font-weight:800; background:rgba(0,240,255,0.15); color:#00F0FF; border:1px solid #00F0FF; letter-spacing:1px;">SPICE ACTIVE</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:900; color:#F4EFEA; letter-spacing:0px;">3H 45M</span>
            <span style="font-size:14px; color:#A89882;">/ 5H 00M RATIO</span>
          </div>
          <div style="height:6px; background:#24201B; border:1px solid #322E29; margin-bottom:12px;">
            <div style="width:75%; height:100%; background:linear-gradient(90deg, #C87D32 0%, #D99B56 70%, #00F0FF 100%); box-shadow:0 0 16px rgba(0,240,255,0.5);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:12px; font-weight:700; color:#A89882; letter-spacing:0.5px;">
            <span>DISCIPLINE: <strong style="color:#C87D32;">1H 15M</strong></span>
            <span>MELANGE DENSITY: <strong style="color:#00F0FF;">75%</strong></span>
          </div>
        """
    },
    {
        "id": "creative_14_dark_academia",
        "title": "Dark Academia: Alchemical Grimoire",
        "subtitle": "Tooled Leather Folio with Antique Gilt Borders & Stamped Oxblood Wax Seal",
        "badge": "Classical Renaissance • Alchemical Codex",
        "css_extra": """
          .phone-frame {
            background: linear-gradient(180deg, #141210 0%, #1C1814 50%, #141210 100%);
            box-shadow: 0 0 0 1px rgba(197, 160, 89, 0.35), 0 30px 80px rgba(0,0,0,0.95), 0 0 60px rgba(92, 19, 29, 0.25);
          }
          .custom-card {
            background: #2B1D16;
            border: 1px solid rgba(197, 160, 89, 0.35);
            border-radius: 6px;
            padding: 20px;
            box-shadow: inset 0 1px 1px rgba(243, 206, 114, 0.15), 0 16px 36px rgba(0,0,0,0.8);
          }
          .astrolabe-mote {
            position: absolute; width: 4px; height: 4px;
            background: #F3CE72; border-radius: 50%;
            box-shadow: 0 0 8px #F3CE72;
          }
        """,
        "particles": """
          <div class="astrolabe-mote" style="top:110px; left:80px; opacity:0.8;"></div>
          <div class="astrolabe-mote" style="top:250px; right:60px; width:6px; height:6px; opacity:0.9;"></div>
          <div class="astrolabe-mote" style="top:490px; left:40px; opacity:0.7;"></div>
          <div class="astrolabe-mote" style="top:710px; right:90px; opacity:0.85;"></div>
        """,
        "accent": "#5C131D",
        "secondary_accent": "#F3CE72",
        "text_primary": "#D4C3A3",
        "text_muted": "#9E9282",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:1px; color:#F3CE72;">📜 CODEX FOLIO: HORARIUM</span>
            <span style="padding:4px 12px; border-radius:4px; font-size:11px; font-weight:700; background:#5C131D; color:#F3CE72; border:1px solid #F3CE72; box-shadow:0 2px 6px rgba(0,0,0,0.5);">SEAL AFFIXED</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#D4C3A3; letter-spacing:-0.5px;">III<span style="font-size:24px;">h</span> XL<span style="font-size:24px;">m</span></span>
            <span style="font-size:14px; color:#9E9282;">/ Vh Canonical Limit</span>
          </div>
          <div style="height:8px; background:#1A130F; border:1px solid rgba(197, 160, 89, 0.4); border-radius:2px; overflow:hidden; margin-bottom:12px;">
            <div style="width:73%; height:100%; background:linear-gradient(90deg, #F3CE72 0%, #C5A059 50%, #5C131D 100%);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:12px; color:#9E9282;">
            <span>Remaining Vellum: <strong style="color:#F3CE72;">1h 20m</strong></span>
            <span>73% Inscribed</span>
          </div>
        """
    },
    {
        "id": "creative_15_y2k_iridescent",
        "title": "Y2K Liquid Chrome & Holographic Foil",
        "subtitle": "Molten Liquid Chrome Edges with Dreamy Holographic Pastel Oil-Slick Sheen",
        "badge": "Y2K Dreamcore • Liquid Holo Sheen",
        "css_extra": """
          .phone-frame {
            background: radial-gradient(circle at 50% 10%, #1E2235 0%, #0B0F19 75%);
            box-shadow: 0 0 0 1px rgba(253, 207, 250, 0.35), 0 30px 80px rgba(0,0,0,0.9), 0 0 70px rgba(168, 251, 211, 0.2);
          }
          .custom-card {
            background: rgba(255, 255, 255, 0.06);
            border: 1px solid transparent;
            border-image: linear-gradient(135deg, #FFFFFF 0%, #FDCFFA 30%, #BCE7FD 60%, #A8FBD3 100%) 1;
            border-radius: 24px;
            padding: 20px;
            box-shadow: inset 0 1px 1px rgba(255, 255, 255, 0.3), 0 16px 36px rgba(0,0,0,0.7), 0 0 24px rgba(253, 207, 250, 0.12);
            backdrop-filter: blur(24px);
          }
          .holo-star {
            position: absolute; width: 8px; height: 8px;
            background: #FFFFFF; transform: rotate(45deg);
            box-shadow: 0 0 12px #FDCFFA, 0 0 20px #BCE7FD;
          }
        """,
        "particles": """
          <div class="holo-star" style="top:100px; right:70px; opacity:0.9;"></div>
          <div class="holo-star" style="top:270px; left:50px; width:10px; height:10px; opacity:0.85;"></div>
          <div class="holo-star" style="top:510px; right:40px; opacity:0.75;"></div>
          <div class="holo-star" style="top:730px; left:80px; width:8px; height:8px; opacity:0.9;"></div>
        """,
        "accent": "#FDCFFA",
        "secondary_accent": "#A8FBD3",
        "text_primary": "#FFFFFF",
        "text_muted": "#94A3B8",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:0.8px; color:#FDCFFA;">✨ Cyber Angel Quota</span>
            <span style="padding:4px 12px; border-radius:999px; font-size:11px; font-weight:800; background:linear-gradient(90deg, #FDCFFA, #A8FBD3); color:#0B0F19; box-shadow:0 0 12px rgba(253,207,250,0.5);">PRISM ACTIVE</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#FFFFFF; letter-spacing:-1px;">3h 15m</span>
            <span style="font-size:15px; color:#94A3B8;">/ 4h 30m limit</span>
          </div>
          <div style="height:10px; background:rgba(255,255,255,0.08); border-radius:999px; overflow:hidden; margin-bottom:12px;">
            <div style="width:72%; height:100%; background:linear-gradient(90deg, #FDCFFA 0%, #E5C6FF 30%, #BCE7FD 65%, #A8FBD3 100%); border-radius:999px; box-shadow:0 0 20px rgba(168,251,211,0.6);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:13px; color:#94A3B8;">
            <span>Remaining: <strong style="color:#A8FBD3;">1h 15m</strong></span>
            <span>72% consumed</span>
          </div>
        """
    },
    {
        "id": "creative_16_architectural_concrete",
        "title": "Architectural Concrete & Copper Verdigris",
        "subtitle": "Tadao Ando Board-Formed Concrete Slabs with Weathered Mineral Verdigris Patina",
        "badge": "Brutalist Architecture • Cast Slabs",
        "css_extra": """
          .phone-frame {
            background: linear-gradient(180deg, #17191A 0%, #202325 50%, #17191A 100%);
            box-shadow: 0 0 0 1px rgba(67, 179, 174, 0.3), 0 30px 80px rgba(0,0,0,0.9), 0 0 60px rgba(67, 179, 174, 0.15);
          }
          .custom-card {
            background: #2C2F31;
            border: 1px solid #3E4345;
            border-radius: 6px;
            padding: 20px;
            box-shadow: 3px 3px 0px #17191A, 0 16px 36px rgba(0,0,0,0.6);
          }
          .tie-rod-hole {
            position: absolute; width: 6px; height: 6px;
            background: #17191A; border-radius: 50%;
            border: 1px solid #5B6163;
          }
        """,
        "particles": """
          <div class="tie-rod-hole" style="top:80px; left:40px;"></div>
          <div class="tie-rod-hole" style="top:80px; right:40px;"></div>
          <div class="tie-rod-hole" style="bottom:80px; left:40px;"></div>
          <div class="tie-rod-hole" style="bottom:80px; right:40px;"></div>
        """,
        "accent": "#43B3AE",
        "secondary_accent": "#C26D45",
        "text_primary": "#F4F6F5",
        "text_muted": "#8E9698",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:700; text-transform:uppercase; letter-spacing:1px; color:#43B3AE;">🏛️ CAST SLAB 04 // MONOLITH</span>
            <span style="padding:4px 10px; border-radius:4px; font-size:11px; font-weight:700; background:rgba(67,179,174,0.18); color:#A8DFD5; border:1px solid #43B3AE;">VERDIGRIS ACTIVE</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:800; color:#F4F6F5; letter-spacing:-1px;">3h 30m</span>
            <span style="font-size:15px; color:#8E9698;">/ 5h 00m quota</span>
          </div>
          <div style="height:8px; background:#1E2122; border:1px solid #3E4345; border-radius:2px; overflow:hidden; margin-bottom:12px;">
            <div style="width:70%; height:100%; background:linear-gradient(90deg, #43B3AE 0%, #A8DFD5 70%, #C26D45 100%);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:13px; color:#8E9698;">
            <span>Remaining: <strong style="color:#43B3AE;">1h 30m</strong></span>
            <span>70% consumed</span>
          </div>
        """
    },
    {
        "id": "creative_17_memphis_milano",
        "title": "Memphis Milano: 1980s Postmodern",
        "subtitle": "Playful Laminate Cream with Terrazzo Confetti, Bacterio Hot Pink & Canary Yellow",
        "badge": "Ettore Sottsass • 80s Radical Italian",
        "css_extra": """
          .phone-frame {
            background: #FDFBF7;
            box-shadow: 0 0 0 3px #121212, 0 30px 80px rgba(0,0,0,0.35);
          }
          .custom-card {
            background: #FFFFFF;
            border: 2.5px solid #121212;
            border-radius: 18px 0px 18px 0px;
            padding: 20px;
            box-shadow: 5px 5px 0px #121212;
          }
          .terrazzo-chip {
            position: absolute; width: 10px; height: 6px;
            border-radius: 2px;
          }
        """,
        "particles": """
          <div class="terrazzo-chip" style="top:90px; right:50px; background:#FF337A; transform:rotate(25deg);"></div>
          <div class="terrazzo-chip" style="top:220px; left:40px; background:#00C2CB; width:8px; height:8px; border-radius:50%;"></div>
          <div class="terrazzo-chip" style="top:470px; right:35px; background:#FFDE59; width:12px; height:5px; transform:rotate(-45deg);"></div>
          <div class="terrazzo-chip" style="top:710px; left:60px; background:#2E41C2; transform:rotate(15deg);"></div>
        """,
        "accent": "#FF337A",
        "secondary_accent": "#00C2CB",
        "text_primary": "#121212",
        "text_muted": "#555555",
        "hero_card_content": """
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;">
            <span style="font-size:12px; font-weight:800; text-transform:uppercase; letter-spacing:0.5px; color:#121212;">⚡ POSTMODERN SCREEN TIME</span>
            <span style="padding:4px 10px; border:2px solid #121212; border-radius:0; font-size:11px; font-weight:800; background:#FFDE59; color:#121212; box-shadow:2px 2px 0px #121212;">SOTTSASS</span>
          </div>
          <div style="display:flex; align-items:baseline; gap:8px; margin-bottom:12px;">
            <span style="font-size:42px; font-weight:900; color:#121212; letter-spacing:-1px;">3H 25M</span>
            <span style="font-size:15px; font-weight:700; color:#555555;">/ 4H 45M</span>
          </div>
          <div style="height:12px; background:#FFD3DC; border:2px solid #121212; border-radius:6px; overflow:hidden; margin-bottom:12px;">
            <div style="width:72%; height:100%; background:linear-gradient(90deg, #00C2CB 0%, #FFDE59 50%, #FF337A 100%);"></div>
          </div>
          <div style="display:flex; justify-content:space-between; font-size:12px; font-weight:800; color:#121212;">
            <span>REMAINING: 1H 20M</span>
            <span>72% CONSUMED</span>
          </div>
        """
    }
]

def generate_html(theme):
    is_brutalist = "bauhaus" in theme["id"] or "memphis" in theme["id"] or "dune" in theme["id"]
    border_radius = "0px" if ("bauhaus" in theme["id"] or "dune" in theme["id"]) else ("18px 0px 18px 0px" if "memphis" in theme["id"] else "16px")
    pill_radius = "0px" if ("bauhaus" in theme["id"] or "dune" in theme["id"] or "memphis" in theme["id"]) else "999px"
    card_border = "border: 2.5px solid #121212; box-shadow: 4px 4px 0px #121212;" if "memphis" in theme["id"] else ("border: 1px solid #322E29;" if "dune" in theme["id"] else "border: 1px solid rgba(255,255,255,0.15);")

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
        <div style="width:36px; height:36px; border-radius:{border_radius}; background:{theme['accent']}; display:flex; align-items:center; justify-content:center; color:#000; font-weight:800; font-size:18px; {card_border if is_brutalist else ''}">🛡️</div>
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

        <div style="display:flex; justify-content:space-between; align-items:center; padding:10px 12px; background:{'#E3E3E0' if 'memphis' in theme['id'] else 'rgba(0,0,0,0.15)'}; border-radius:{border_radius}; margin-bottom:8px; {'border: 2px solid #121212;' if 'memphis' in theme['id'] else ''}">
          <div>
            <div style="font-size:14px; font-weight:700; color:{theme['text_primary']};">YouTube</div>
            <div style="font-size:11px; color:{theme['text_muted']};">Entertainment</div>
          </div>
          <div style="text-align:right;">
            <div style="font-size:14px; font-weight:700; color:{theme['text_primary']};">1h 12m</div>
            <div style="font-size:11px; color:{theme['accent']};">45m left</div>
          </div>
        </div>

        <div style="display:flex; justify-content:space-between; align-items:center; padding:10px 12px; background:{'#E3E3E0' if 'memphis' in theme['id'] else 'rgba(0,0,0,0.15)'}; border-radius:{border_radius}; {'border: 2px solid #121212;' if 'memphis' in theme['id'] else ''}">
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
