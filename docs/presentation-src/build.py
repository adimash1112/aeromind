import json, pathlib

root = pathlib.Path(__file__).resolve().parent
stats = json.load(open(root / "stats.json"))
months = ["жел", "қаң", "ақп", "нау", "сәу", "мам", "мау", "шіл", "там", "қыр", "қаз", "қар"]
vals = list(stats["monthly"].values())
assert len(vals) == 12

W, H = 1680, 470
L, R, T, B = 80, 250, 40, 60
pw, ph = W - L - R, H - T - B
ymax = 40
slot = pw / 12
bw = 62
ink, muted, line, warn = "#0F1B15", "#5C6B63", "#E1E4DC", "#C9573C"

def y(v): return T + ph - v / ymax * ph

parts = [f'<svg width="{W}" height="{H}" viewBox="0 0 {W} {H}" xmlns="http://www.w3.org/2000/svg" font-family="Helvetica Neue, Arial, sans-serif">']
for g in (0, 10, 20, 30, 40):
    parts.append(f'<line x1="{L}" x2="{L+pw}" y1="{y(g):.1f}" y2="{y(g):.1f}" stroke="{line}" stroke-width="2"/>')
    parts.append(f'<text x="{L-16}" y="{y(g)+8:.1f}" font-size="22" fill="{muted}" text-anchor="end">{g}</text>')
parts.append(f'<text x="{L-16}" y="{T-14}" font-size="22" fill="{muted}" text-anchor="end">мкг/м³</text>')

for i, v in enumerate(vals):
    x = L + i * slot + (slot - bw) / 2
    top = y(v)
    h = L and (T + ph - top)
    r = 4
    parts.append(
        f'<path d="M{x:.1f} {T+ph:.1f} V{top+r:.1f} Q{x:.1f} {top:.1f} {x+r:.1f} {top:.1f} H{x+bw-r:.1f} '
        f'Q{x+bw:.1f} {top:.1f} {x+bw:.1f} {top+r:.1f} V{T+ph:.1f} Z" fill="{warn}"/>'
    )
    parts.append(f'<text x="{x+bw/2:.1f}" y="{T+ph+34}" font-size="24" fill="{muted}" text-anchor="middle">{months[i]}</text>')
    if i in (0, 1):
        parts.append(f'<text x="{x+bw/2:.1f}" y="{T+ph+60}" font-size="20" fill="{muted}" text-anchor="middle">{2025 if i == 0 else 2026}</text>')

# подписи только у максимума и минимума
imax = vals.index(max(vals)); imin = vals.index(min(vals))
for i in (imax, imin):
    x = L + i * slot + slot / 2
    s = f"{vals[i]:.1f}".replace(".", ",")
    ty = y(vals[i]) - 12
    parts.append(f'<text x="{x:.1f}" y="{ty:.1f}" font-size="28" font-weight="700" fill="{ink}" text-anchor="middle">{s}</text>')

# норма ВОЗ: линия поверх столбцов и подпись справа
yw = y(15)
parts.append(f'<line x1="{L}" x2="{L+pw+24}" y1="{yw:.1f}" y2="{yw:.1f}" stroke="{ink}" stroke-width="3" stroke-dasharray="10 8"/>')
parts.append(f'<text x="{L+pw+36}" y="{yw-6:.1f}" font-size="26" font-weight="700" fill="{ink}">ДДҰ нормасы</text>')
parts.append(f'<text x="{L+pw+36}" y="{yw+26:.1f}" font-size="22" fill="{muted}">тәулігіне 15 мкг/м³</text>')
parts.append("</svg>")
chart = "\n".join(parts)

arrow = ('<svg width="34" height="24" viewBox="0 0 34 24" fill="none"><path d="M2 12H30M20 3l10 9-10 9" '
         'stroke="#5C6B63" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/></svg>')

html = (root / "index.template.html").read_text(encoding="utf-8")
html = html.replace("<!--CHART-->", chart).replace("<!--ARROW-->", arrow)
map_png = root / "assets" / "map.png"
mapblock = ('<div><div class="phone crop"><img src="assets/map.png" alt=""></div><div class="cap">Датчиктер картасы</div></div>'
            if map_png.exists() else "")
html = html.replace("<!--MAP-->", mapblock)
(root / "index.html").write_text(html, encoding="utf-8")
print("ok", len(html), "map:", map_png.exists())
