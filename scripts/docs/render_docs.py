#!/usr/bin/env python3
"""Ubah dokumen Markdown menjadi kartu SVG beranimasi (gaya README Sonavia).

Sumber teks ada di blok <details> pada akhir tiap dokumen (ditandai SUMBER).
Jalankan dari akar repo:  python3 scripts/docs/render_docs.py
"""
import os, re, html

W = 640; PAD = 24; FS = 14.5; LH = 21; MONO = "'Courier New',Consolas,monospace"; SANS = "Arial,Helvetica,sans-serif"
TEXT_W = W - 2 * PAD - 24
DOCS = [
    ("docs/WIDGET-SYSTEM.md", "widget"), ("docs/SONAVIA-WRAPPED.md", "wrapped"), ("docs/AKUN.md", "akun"),
    ("docs/UJI.md", "uji"), ("docs/RILIS.md", "rilis"), ("docs/PRIVASI.md", "privasi"),
    ("docs/INTEGRATIONS.md", "integrasi"), ("docs/design/DESIGN.md", "desain"),
    ("docs/design/SCREENS.md", "layar"), ("NOTICE.md", "lisensi"),
]
BEGIN, END = "<!-- SUMBER", "<!-- /SUMBER -->"

def esc(t): return html.escape(t, quote=False)

# ---------- inline ----------
def runs(text):
    """-> list of (word, style) ; style in n,b,c,l,i"""
    out = []
    pat = re.compile(r"(\*\*[^*]+\*\*|`[^`]+`|\[[^\]]+\]\([^)]+\)|https?://[^\s)]+|\*[^*\s][^*]*\*)")
    pos = 0
    def add(seg, st):
        for w in re.findall(r"\S+|\s+", seg):
            out.append((w, st))
    for m in pat.finditer(text):
        add(text[pos:m.start()], "n"); t = m.group(0)
        if t.startswith("**"): add(t[2:-2], "b")
        elif t.startswith("`"): add(t[1:-1], "c")
        elif t.startswith("["): add(re.match(r"\[([^\]]+)\]", t).group(1), "l")
        elif t.startswith("http"): add(t, "l")
        else: add(t[1:-1], "i")
        pos = m.end()
    add(text[pos:], "n")
    return out

def cw(word, st, fs):
    f = 0.60 if st == "c" else (0.57 if st == "b" else 0.54)
    return len(word) * fs * f

def wrap(text, width, fs=FS):
    """-> list of lines; each line is list of (word, style)"""
    lines, cur, x = [], [], 0.0
    for w, st in runs(text):
        if w.isspace():
            if cur: cur.append((" ", st)); x += fs * 0.28
            continue
        wd = cw(w, st, fs)
        # break very long unbroken words
        while wd > width:
            n = max(1, int(width / (fs * 0.6)))
            if cur: lines.append(cur); cur, x = [], 0.0
            lines.append([(w[:n], st)]); w = w[n:]; wd = cw(w, st, fs)
        if x + wd > width and cur:
            while cur and cur[-1][0] == " ": cur.pop()
            lines.append(cur); cur, x = [], 0.0
        cur.append((w, st)); x += wd
    while cur and cur[-1][0] == " ": cur.pop()
    if cur: lines.append(cur)
    return lines or [[("", "n")]]

def line_svg(line, x, y, fs=FS, base="#D9D0BD"):
    spans = []
    for w, st in line:
        if st == "b": a = f' font-weight="700" fill="#F2EADA"'
        elif st == "c": a = f' font-family="{MONO}" fill="#E0B97A"'
        elif st == "l": a = ' fill="#E0B97A" text-decoration="underline"'
        elif st == "i": a = ' font-style="italic"'
        else: a = ""
        spans.append(f'<tspan{a}>{esc(w)}</tspan>')
    return (f'<text x="{x}" y="{y}" fill="{base}" font-family="{SANS}" font-size="{fs}" xml:space="preserve">'
            + "".join(spans) + "</text>")

# ---------- markdown -> blocks ----------
def parse(md):
    blocks, lines, i = [], md.split("\n"), 0
    while i < len(lines):
        l = lines[i]
        if not l.strip() or l.strip().startswith("<") or re.match(r"^-{3,}$", l.strip()): i += 1; continue
        m = re.match(r"^(#{1,4})\s+(.*)", l)
        if m: blocks.append(("h", len(m.group(1)), m.group(2).strip())); i += 1; continue
        if l.strip().startswith("```"):
            buf = []; i += 1
            while i < len(lines) and not lines[i].strip().startswith("```"): buf.append(lines[i]); i += 1
            i += 1; blocks.append(("code", buf)); continue
        if l.lstrip().startswith("|"):
            rows = []
            while i < len(lines) and lines[i].lstrip().startswith("|"):
                cells = [c.strip() for c in lines[i].strip().strip("|").split("|")]
                if not all(re.match(r"^:?-{2,}:?$", c) for c in cells): rows.append(cells)
                i += 1
            blocks.append(("table", rows)); continue
        if l.startswith(">"):
            buf = []
            while i < len(lines) and lines[i].startswith(">"): buf.append(lines[i].lstrip("> ").strip()); i += 1
            blocks.append(("quote", " ".join(buf))); continue
        if re.match(r"^\s*([-*]|\d+\.)\s+", l):
            items = []
            while i < len(lines):
                m = re.match(r"^(\s*)([-*]|\d+\.)\s+(.*)", lines[i])
                if m:
                    t = m.group(3); kind = "dot"
                    cb = re.match(r"^\[( |x)\]\s+(.*)", t)
                    if cb: kind = "box"; t = cb.group(2)
                    elif m.group(2)[0].isdigit(): kind = m.group(2)
                    items.append([t, kind, len(m.group(1)) >= 2]); i += 1
                elif lines[i].startswith("   ") and lines[i].strip() and items:
                    items[-1][0] += " " + lines[i].strip(); i += 1
                else: break
            blocks.append(("list", items)); continue
        buf = []
        while i < len(lines) and lines[i].strip() and not re.match(r"^(#{1,4}\s|```|\||>|\s*([-*]|\d+\.)\s)", lines[i]) and not lines[i].strip().startswith("<"):
            buf.append(lines[i].strip().rstrip("\\").strip()); i += 1
        if buf: blocks.append(("p", " ".join(buf)))
        else: i += 1
    return blocks

def sections(blocks, maxlevel=2):
    secs, cur = [], None
    for b in blocks:
        if b[0] == "h" and b[1] <= maxlevel:
            cur = {"title": b[2], "body": []}; secs.append(cur)
        elif b[0] == "h":
            if cur is None: cur = {"title": "", "body": []}; secs.append(cur)
            cur["body"].append(b)
        else:
            if cur is None: cur = {"title": "", "body": []}; secs.append(cur)
            cur["body"].append(b)
    return secs

# ---------- render ----------
class Card:
    def __init__(self): self.g = []; self.y = 0; self.n = 0
    def row(self, h, content):
        d = min(self.n * 0.07, 1.4); self.n += 1
        self.g.append(f'<g opacity="0"><animate attributeName="opacity" from="0" to="1" dur=".45s" begin="{d:.2f}s" fill="freeze"/>'
                      f'<animateTransform attributeName="transform" type="translate" from="-12 0" to="0 0" dur=".45s" begin="{d:.2f}s" fill="freeze"/>'
                      + content + '</g>')

def render_section(sec):
    c = Card(); y = 84 if sec["title"] else 20
    for b in sec["body"]:
        k = b[0]
        if k == "h":
            y += 8
            c.row(24, f'<text x="{PAD}" y="{y+16}" fill="#E0B97A" font-family="{SANS}" font-size="16" font-weight="700">{esc(b[2])}</text>'); y += 30
        elif k == "p":
            ls = wrap(b[1], TEXT_W + 12); h = len(ls) * LH + 6
            c.row(h, "".join(line_svg(l, PAD + 4, y + 16 + i * LH) for i, l in enumerate(ls))); y += h + 8
        elif k == "quote":
            ls = wrap(b[1], TEXT_W - 10); h = len(ls) * LH + 18
            c.row(h, f'<rect x="{PAD}" y="{y}" width="{W-2*PAD}" height="{h}" rx="12" fill="#17130D" stroke="#2A2419"/><rect x="{PAD}" y="{y}" width="4" height="{h}" rx="2" fill="#C9A96A"/>'
                  + "".join(line_svg(l, PAD + 18, y + 22 + i * LH, base="#C9BFA8") for i, l in enumerate(ls))); y += h + 10
        elif k == "code":
            cl = []
            for raw in b[1]:
                cl += [raw[i:i + 58] for i in range(0, max(len(raw), 1), 58)]
            h = len(cl) * 19 + 20
            c.row(h, f'<rect x="{PAD}" y="{y}" width="{W-2*PAD}" height="{h}" rx="12" fill="#100D09" stroke="#2A2419"/>'
                  + "".join(f'<text x="{PAD+14}" y="{y+23+i*19}" fill="#E0B97A" font-family="{MONO}" font-size="13" xml:space="preserve">{esc(t)}</text>' for i, t in enumerate(cl))); y += h + 10
        elif k == "list":
            for t, kind, sub in b[1]:
                ind = 18 if sub else 0
                ls = wrap(t, TEXT_W - 34 - ind); h = max(36, len(ls) * LH + 14)
                if kind == "box": mark = f'<rect x="{PAD+14+ind}" y="{y+h/2-6}" width="12" height="12" rx="3" fill="none" stroke="#C9A96A" stroke-width="1.6"/>'
                elif kind == "dot": mark = f'<circle cx="{PAD+20+ind}" cy="{y+h/2}" r="3.5" fill="#C9A96A"/>'
                else: mark = f'<text x="{PAD+14+ind}" y="{y+h/2+5}" fill="#C9A96A" font-family="{SANS}" font-size="13" font-weight="700">{esc(kind)}</text>'
                c.row(h, f'<rect x="{PAD+ind}" y="{y}" width="{W-2*PAD-ind}" height="{h}" rx="11" fill="#15120D" stroke="#2A2419"/>' + mark
                      + "".join(line_svg(l, PAD + 38 + ind, y + 22 + i * LH) for i, l in enumerate(ls))); y += h + 6
            y += 6
        elif k == "table":
            rows = b[1]; ncol = max(len(r) for r in rows)
            def clean(x): return re.sub(r"[`*]|\[([^\]]+)\]\([^)]*\)", r"\1", x)
            minw, want = [], []
            for j in range(ncol):
                col = [clean(r[j]) for r in rows if j < len(r)]
                longest = min(max((len(w) for c_ in col for w in c_.split()), default=1), 22)
                minw.append(longest * 13.5 * 0.64 + 20)
                want.append(min(max((len(c_) for c_ in col), default=1), 40))
            inner = W - 2 * PAD - 20
            extra = max(inner - sum(minw), 0); tw = sum(want)
            wd = [m + extra * w_ / tw for m, w_ in zip(minw, want)]
            sc = inner / sum(wd); wd = [x * sc for x in wd]
            for ri, r in enumerate(rows):
                cells = [wrap(r[j] if j < len(r) else "", wd[j] - 14, 13.5) for j in range(ncol)]
                h = max(len(x) for x in cells) * 19 + 16
                head = ri == 0
                xs = PAD + 10; parts = [f'<rect x="{PAD}" y="{y}" width="{W-2*PAD}" height="{h}" rx="10" fill="{"#241D12" if head else "#15120D"}" stroke="#2A2419"/>']
                for j, ls in enumerate(cells):
                    for li, l in enumerate(ls):
                        if head: l = [(w, "b") for w, _ in l]
                        parts.append(line_svg(l, xs + 4, y + 22 + li * 19, 13.5, "#E0B97A" if head else "#D9D0BD"))
                    xs += wd[j]
                c.row(h, "".join(parts)); y += h + 5
            y += 8
    H = y + 18
    head = ""
    if sec["title"]:
        head = (f'<path d="M{PAD} 24V58" stroke="#E0B97A" stroke-width="4" stroke-linecap="round"/>'
                f'<text x="{PAD+20}" y="48" fill="#EFE8DA" font-family="{SANS}" font-size="22" font-weight="700">{esc(sec["title"][:46])}</text>'
                f'<rect x="{PAD}" y="68" width="110" height="2" fill="url(#sh)"><animate attributeName="x" values="{PAD};{W-PAD-110};{PAD}" dur="6s" repeatCount="indefinite"/></rect>')
    label = esc(sec["title"] or "Pengantar")
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}" role="img" aria-label="{label}">'
            '<defs><linearGradient id="sh" x1="0" x2="1"><stop offset="0" stop-color="#C9A96A" stop-opacity="0"/><stop offset=".5" stop-color="#C9A96A" stop-opacity=".9"/><stop offset="1" stop-color="#C9A96A" stop-opacity="0"/></linearGradient></defs>'
            f'<rect width="{W}" height="{H}" rx="20" fill="#0A0907"/><rect x=".5" y=".5" width="{W-1}" height="{H-1}" rx="19.5" fill="none" stroke="#2C261C"/>'
            + head + "".join(c.g) + '</svg>')

def build(path, slug):
    t = open(path, encoding="utf-8").read()
    if BEGIN in t:
        src = t[t.index(BEGIN):]; src = src[src.index("-->") + 3:src.index(END)]
        src = re.sub(r"^\s*<details>.*?</summary>", "", src, flags=re.S).replace("</details>", "")
        head = t[:t.index("<!-- CARDS")] if "<!-- CARDS" in t else t[:t.index(BEGIN)]
        md = src.strip("\n")
    else:
        md = t
        m = re.search(r'alt=""></div>\n\n', t)
        head = t[:m.end()] if m else ""
        md = t[m.end():] if m else t
    rel = os.path.relpath("assets", os.path.dirname(path) or ".")
    outdir = f"assets/docs/{slug}"; os.makedirs(outdir, exist_ok=True)
    for f in os.listdir(outdir): os.remove(os.path.join(outdir, f))
    cards = []
    for n, sec in enumerate(sections(parse(md)), 1):
        if not sec["body"] and not sec["title"]: continue
        fn = f"{n:02d}.svg"; open(f"{outdir}/{fn}", "w", encoding="utf-8").write(render_section(sec))
        cards.append(f'<img src="{rel}/docs/{slug}/{fn}" width="100%" alt="{html.escape(sec["title"] or "Pengantar")}">')
    body = ('<!-- CARDS -->\n<div align="center">\n' + "\n".join(cards) + '\n</div>\n\n'
            + f'{BEGIN} (teks asli; dipakai skrip scripts/docs/render_docs.py untuk membuat ulang kartu) -->\n<details>\n<summary>Teks biasa</summary>\n\n'
            + md.strip("\n") + f'\n\n</details>\n{END}\n')
    open(path, "w", encoding="utf-8").write(head.rstrip("\n") + "\n\n" + body)
    print(path, len(cards), "kartu")

if __name__ == "__main__":
    for p, s in DOCS: build(p, s)
