#!/usr/bin/env python3
"""Bangun situs docs/ dari berkas markdown.

Pakai:  python3 docs/_build/build.py        (dari akar repo)
Butuh:  python3 dan pandoc (di Termux: pkg install python pandoc)

Sumber kebenaran tetap berkas .md. Skrip ini membuat pasangan .html di
sebelahnya, dan menyegarkan blok navigasi/footer di halaman HTML tulisan
tangan (privasi.html, hapus-akun.html). Isi halaman hukum tidak disentuh.
URL yang sudah terdaftar (privasi.html, hapus-akun.html) tidak boleh pindah.
"""
import html, os, re, subprocess, sys

DOCS = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
REPO = 'https://github.com/S-Muhardika/RuangKerjaRingkas'
SITE = 'Ruang Kerja Ringkas'

# navigasi lebar (desktop): (label, tujuan, kunci halaman aktif)
TEKNIS = ('ARSITEKTUR.html', 'KEPUTUSAN.html', 'audit/', 'riwayat/')
RILIS = ('VERIFIKASI_OAUTH_GOOGLE.html', 'PLAY_DATA_SAFETY.html', 'LOGIN_BARU_DASHBOARD.html')
NAV = [
    ('Privasi', 'privasi.html', ('privasi.html', 'hapus-akun.html')),
    ('Panduan', 'PANDUAN_PASANG_DAN_TES.html', ('PANDUAN_PASANG_DAN_TES.html', 'panduan/')),
    ('Teknis', 'index.html#teknis', TEKNIS),
    ('Rilis', 'index.html#rilis-publik', RILIS),
]
# menu HP: dikelompokkan menurut keperluan pembaca
MENU = [
    ('Untuk pengguna', [('Kebijakan Privasi', 'privasi.html', 'privasi.html'),
                        ('Hapus akun dan data', 'hapus-akun.html', 'hapus-akun.html')]),
    ('Panduan', [('Versi terbaru', 'PANDUAN_PASANG_DAN_TES.html', 'PANDUAN_PASANG_DAN_TES.html'),
                 ('APK rilis', 'panduan/apk-rilis.html', 'panduan/apk-rilis.html')]),
    ('Teknis', [('Arsitektur', 'ARSITEKTUR.html', 'ARSITEKTUR.html'),
                ('Catatan Keputusan', 'KEPUTUSAN.html', 'KEPUTUSAN.html'),
                ('Laporan audit', 'audit/index.html', 'audit/'),
                ('Riwayat perubahan', 'riwayat/index.html', 'riwayat/')]),
    ('Rilis publik', [('Verifikasi OAuth Google', 'VERIFIKASI_OAUTH_GOOGLE.html', 'VERIFIKASI_OAUTH_GOOGLE.html'),
                      ('Bahan Data Safety', 'PLAY_DATA_SAFETY.html', 'PLAY_DATA_SAFETY.html'),
                      ('Dashboard login', 'LOGIN_BARU_DASHBOARD.html', 'LOGIN_BARU_DASHBOARD.html')]),
]
SECTIONS = {'audit': ('Laporan audit', 'audit/index.html'),
            'panduan': ('Panduan', 'PANDUAN_PASANG_DAN_TES.html'),
            'riwayat': ('Riwayat perubahan', 'riwayat/index.html')}
SKIP_DIRS = {'_build', 'assets'}
TOC_MIN_H2 = 6
FAVICON = ("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'%3E"
           "%3Crect width='32' height='32' rx='7' fill='%230a6a49'/%3E"
           "%3Cpath d='M9 8h10a4 4 0 0 1 0 8H9zm0 8h8l6 8h-5l-5-6H9z' fill='%23fff'/%3E%3C/svg%3E")
ARROW_UP = ('<svg viewBox="0 0 20 20" fill="none" stroke="currentColor" stroke-width="2" '
            'stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M10 16V4M4.5 9.5 10 4l5.5 5.5"/></svg>')
SPY = """<script>
(function(){var l=document.querySelectorAll('.rail a[href^="#"]');if(!l.length||!('IntersectionObserver'in window))return;
var m={};l.forEach(function(a){m[decodeURIComponent(a.hash.slice(1))]=a});var cur,r=document.querySelector('.rail');
var io=new IntersectionObserver(function(es){es.forEach(function(e){if(!e.isIntersecting)return;var a=m[e.target.id];if(!a)return;
if(cur)cur.removeAttribute('aria-current');a.setAttribute('aria-current','true');cur=a;
if(r.scrollHeight>r.clientHeight)r.scrollTop=a.offsetTop-r.clientHeight/3})},{rootMargin:'-70px 0px -70% 0px'});
document.querySelectorAll('main h2[id]').forEach(function(h){io.observe(h)})})();
</script>"""

PANDOC_TEMPLATE = '$body$\n'


def rel_root(relpath):
    d = os.path.dirname(relpath)
    return '../' * (len(d.split('/')) if d else 0)


def out_name(rel):
    base, _ = os.path.splitext(rel)
    d, name = os.path.split(base)
    if name in ('README', 'index'):
        name = 'index'
    return (d + '/' if d else '') + name + '.html'


def is_current(page, key):
    if isinstance(key, tuple):
        return any(is_current(page, k) for k in key)
    return page == key or (key.endswith('/') and page.startswith(key))


def nav_html(page, root):
    def a(label, path, key):
        cur = ' aria-current="page"' if is_current(page, key) else ''
        return f'<a href="{root}{path}"{cur}>{label}</a>'
    wide = ''.join(a(*n) for n in NAV)
    groups = ''.join(f'<p>{g}</p>' + ''.join(a(*i) for i in items) for g, items in MENU)
    return (f'<header class="site-header"><div class="bar"><a class="brand" href="{root}index.html">{SITE}</a>'
            f'<nav class="wide" aria-label="Navigasi situs">{wide}</nav>'
            f'<details class="menu"><summary>Menu</summary><nav class="menu-panel" aria-label="Menu situs">{groups}</nav></details>'
            f'</div></header>')


def footer_html(root):
    return (f'<footer class="site-footer"><div class="in">'
            f'<div><strong>Pengguna</strong><a href="{root}privasi.html">Kebijakan Privasi</a>'
            f'<a href="{root}hapus-akun.html">Hapus akun dan data</a></div>'
            f'<div><strong>Pengembang</strong><a href="{root}index.html">Semua dokumentasi</a>'
            f'<a href="{REPO}">Kode sumber (MIT)</a></div></div></footer>')


def rewrite_href(href, src_rel):
    """Ubah tautan relatif di markdown menjadi tautan yang hidup di situs."""
    if re.match(r'^([a-z][a-z0-9+.-]*:|#|//)', href, re.I):
        return href
    path, sep, frag = href.partition('#')
    if not path:
        return href
    tail = sep + frag if sep else ''
    src_dir = os.path.dirname(src_rel)
    target = os.path.normpath(os.path.join(src_dir, path))
    is_dir = path.endswith('/')
    if target.startswith('..'):                      # di luar docs/ -> repositori GitHub
        repo_path = os.path.normpath(os.path.join('docs', src_dir, path)).replace(os.sep, '/')
        return f'{REPO}/{"tree" if is_dir else "blob"}/HEAD/{repo_path.rstrip("/")}{tail}'
    if is_dir or os.path.isdir(os.path.join(DOCS, target)):
        return os.path.relpath(os.path.join(target, 'index.html'), src_dir or '.').replace(os.sep, '/') + tail
    if target.endswith('.md'):
        return os.path.relpath(out_name(target), src_dir or '.').replace(os.sep, '/') + tail
    return href


def plain(md):
    t = re.sub(r'```.*?```', '', md, flags=re.S)
    t = re.sub(r'!?\[([^\]]*)\]\([^)]*\)', r'\1', t)
    t = re.sub(r'[`*_>|#]', '', t)
    return re.sub(r'\s+', ' ', t).strip()


def meta_description(md):
    for block in re.split(r'\n\s*\n', md):
        b = block.strip()
        if b and not b.startswith(('#', '|', '<', '---', '-', '>')):
            d = plain(b)
            return d if len(d) <= 160 else d[:157].rsplit(' ', 1)[0] + '…'
    return SITE


def status_class(text):
    t = text.lower()
    if 'belum dikonfirmasi' in t:
        return 'warn'
    if any(k in t for k in ('belum dites', 'belum dilaporkan', 'ditunda')):
        return 'pend'
    return 'ok'


def decorate_versions(body):
    """Panduan: h2 'vX — judul (status)' dipecah jadi penanda versi, judul, dan chip status."""
    def fix(m):
        hid, inner = m.group(1), m.group(2)
        vm = re.match(r'(v[\d.]+)\s+—\s+(.*)$', inner, re.S)
        if not vm:
            return m.group(0)
        ver, rest = vm.groups()
        sm = re.search(r'\s*\(([^()]*(?:\([^()]*\)[^()]*)*)\)\s*$', rest)
        chip = ''
        if sm:
            st = sm.group(1)
            if st.isupper():
                st = st.capitalize()
            chip = f'<span class="chip {status_class(sm.group(1))}">{st}</span>'
            rest = rest[:sm.start()]
        return f'<h2 id="{hid}"><span class="ver">{ver}</span><span class="ttl">{rest}</span>{chip}</h2>'
    return re.sub(r'<h2 id="([^"]+)">(.*?)</h2>', fix, body, flags=re.S)


def add_anchors(body):
    return re.sub(r'<h([23]) id="([^"]+)">(.*?)</h\1>',
                  lambda m: f'<h{m.group(1)} id="{m.group(2)}">{m.group(3)}<a class="anchor" href="#{m.group(2)}" aria-label="Tautan ke bagian ini">#</a></h{m.group(1)}>',
                  body, flags=re.S)


def toc_items(body):
    items = []
    for m in re.finditer(r'<h2 id="([^"]+)">(.*?)</h2>', body, flags=re.S):
        text = re.sub(r"<[^>]+>", "", m.group(2)).strip()
        short = re.sub(r'\s*\([^()]*(?:\([^()]*\)[^()]*)*\)\s*$', '', text) or text
        items.append(f'<li><a href="#{m.group(1)}" title="{html.escape(text, quote=True)}"><span class="c">{short}</span></a></li>')
    return '<ul>' + ''.join(items) + '</ul>'


def build_home(body):
    """Beranda: hero bergaris buku catatan + daftar entri berbentuk daftar isi."""
    hm = re.match(r'\s*(<h1[^>]*>.*?</h1>)\s*(<p>.*?</p>)\s*', body, flags=re.S)
    hero, rest = '', body
    if hm:
        hero = f'<section class="hero"><div class="in">{hm.group(1)}{hm.group(2)}</div></section>'
        rest = body[hm.end():]

    def entry(m):
        d = m.group(3).strip()
        d = d[:1].upper() + d[1:]
        return f'<li><a class="entry" href="{m.group(1)}"><span class="t">{m.group(2)}</span><span class="d">{d}</span></a></li>'
    rest = re.sub(r'<li><strong><a href="([^"]+)">(.*?)</a></strong>:\s*(.*?)</li>', entry, rest, flags=re.S)
    rest = rest.replace('<ul>', '<ul class="entries">')
    rest = rest.replace('<ul class="entries">', '<ul class="entries primary">', 1)
    return hero, f'<div class="home-body">{rest}</div>'


def render(rel):
    src = os.path.join(DOCS, rel)
    md = open(src, encoding='utf-8').read()
    m = re.search(r'^#\s+(.+)$', md, re.M)
    title = plain(m.group(1)) if m else SITE
    tpl = os.path.join(DOCS, '_build', '.pandoc-template.html')
    open(tpl, 'w', encoding='utf-8').write(PANDOC_TEMPLATE)
    body = subprocess.run(['pandoc', '-f', 'gfm', '-t', 'html5', '--template', tpl, '--wrap=none'],
                          input=md, capture_output=True, text=True, check=True).stdout

    body = re.sub(r'href="([^"]*)"', lambda mm: 'href="%s"' % html.escape(rewrite_href(html.unescape(mm.group(1)), rel), quote=True), body)
    body = body.replace('<table>', '<div class="tablewrap" tabindex="0" role="region" aria-label="Tabel"><table>').replace('</table>', '</table></div>')

    out = out_name(rel)
    root = rel_root(out)
    is_home = out == 'index.html'
    n_h2 = len(re.findall(r'<h2 id=', body))
    toc = toc_items(body) if (n_h2 >= TOC_MIN_H2 and not is_home) else ''
    if os.path.basename(rel) == 'PANDUAN_PASANG_DAN_TES.md' or rel.startswith('panduan/'):
        body = decorate_versions(body)
    body = add_anchors(body)

    crumbs = ''
    top = out.split('/')[0] if '/' in out else None
    if not is_home:
        parts = [f'<a href="{root}index.html">Beranda</a>']
        if top in SECTIONS and os.path.basename(out) != 'index.html':
            parts.append(f'<a href="{root}{SECTIONS[top][1]}">{SECTIONS[top][0]}</a>')
        crumbs = '<p class="crumbs">' + ' › '.join(parts) + '</p>\n'

    extras = ''
    if is_home:
        hero, rest = build_home(body)
        main = f'<main id="isi" class="home">\n{hero}\n{rest}\n</main>'
        layout_open = layout_close = ''
    else:
        if toc:
            body = body.replace('</h1>', f'</h1>\n<details class="toc-inline"><summary>Di halaman ini</summary><nav aria-label="Di halaman ini">{toc}</nav></details>', 1)
            rail = f'<aside class="rail" aria-label="Di halaman ini"><p class="rail-title">Di halaman ini</p><nav>{toc}</nav></aside>\n'
            layout_open = f'<div class="layout has-rail">\n{rail}'
            extras = f'<a class="totop" href="#isi" aria-label="Ke atas halaman">{ARROW_UP}</a>\n{SPY}\n'
        else:
            layout_open = '<div class="layout">\n'
        layout_close = '\n</div>'
        main = f'<main id="isi">\n{crumbs}{body}</main>'

    page = f'''<!doctype html>
<html lang="id">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="color-scheme" content="light dark">
<meta name="theme-color" content="#fbfcfb" media="(prefers-color-scheme: light)">
<meta name="theme-color" content="#0f1512" media="(prefers-color-scheme: dark)">
<title>{html.escape(title)} — {SITE}</title>
<meta name="description" content="{html.escape(meta_description(md), quote=True)}">
<link rel="icon" href="{FAVICON}">
<link rel="stylesheet" href="{root}assets/site.css">
</head>
<body>
<a class="skip" href="#isi">Lewati ke isi</a>
{nav_html(out, root)}
{layout_open}{main}{layout_close}
{footer_html(root)}
{extras}</body>
</html>
'''
    open(os.path.join(DOCS, out), 'w', encoding='utf-8').write(page)
    return out


def refresh_handwritten(rel):
    """Segarkan blok navigasi/footer di halaman HTML tulisan tangan; isi tidak disentuh."""
    p = os.path.join(DOCS, rel)
    t = open(p, encoding='utf-8').read()
    root = rel_root(rel)
    nav = f'<!--nav-->\n<a class="skip" href="#isi">Lewati ke isi</a>\n{nav_html(rel, root)}\n<!--/nav-->'
    foot = f'<!--footer-->\n{footer_html(root)}\n<!--/footer-->'
    t = re.sub(r'<!--nav-->.*?<!--/nav-->', lambda _: nav, t, flags=re.S)
    t = re.sub(r'<!--footer-->.*?<!--/footer-->', lambda _: foot, t, flags=re.S)
    open(p, 'w', encoding='utf-8').write(t)


def main():
    built = []
    for dirpath, dirs, files in os.walk(DOCS):
        dirs[:] = sorted(d for d in dirs if d not in SKIP_DIRS and not d.startswith('.'))
        for f in sorted(files):
            if f.endswith('.md'):
                built.append(render(os.path.relpath(os.path.join(dirpath, f), DOCS).replace(os.sep, '/')))
    for rel in ('privasi.html', 'hapus-akun.html'):
        refresh_handwritten(rel)
    tpl = os.path.join(DOCS, '_build', '.pandoc-template.html')
    if os.path.exists(tpl):
        os.remove(tpl)
    print(f'{len(built)} halaman dibangun, 2 halaman tulisan tangan disegarkan')


if __name__ == '__main__':
    sys.exit(main())
