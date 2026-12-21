import sys; sys.path.insert(0, __import__('os').path.dirname(__file__))
from paths import *
RES = '/home/claude/articleone/app/src/main/res/drawable/'
def vector(size, scale, widths, colors, comment):
    tx = size/2 - CENTER[0]*scale; ty = size/2 - CENTER[1]*scale
    bw, lw, ow = widths; n, o = colors
    def p(d, c, w): return f'''        <path
            android:pathData="{d}"
            android:strokeColor="{c}"
            android:strokeWidth="{w}"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />'''
    return f'''<?xml version="1.0" encoding="utf-8"?>
<!-- {comment}
     Generated from the ArticleOne logo (open book, three lines, "1"); see docs/logo/. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="{size}dp"
    android:height="{size}dp"
    android:viewportWidth="{size}"
    android:viewportHeight="{size}">
    <group
        android:translateX="{tx:.3f}"
        android:translateY="{ty:.3f}"
        android:scaleX="{scale}"
        android:scaleY="{scale}">
{p(BOOK, n, bw)}
{p(LINES, o, lw)}
{p(ONE, n, ow)}
    </group>
</vector>
'''
open(RES+'ic_launcher_foreground.xml','w').write(vector(108, 0.4, (4.6,4,7), (NAVY, ORANGE), 'Launcher icon foreground: navy book, orange lines, inside the 66dp safe zone.'))
open(RES+'ic_launcher_monochrome.xml','w').write(vector(108, 0.4, (4.6,4,7), ('#FFFFFFFF','#FFFFFFFF'), 'Themed (monochrome) launcher icon, Android 13+.'))
open(RES+'ic_notification.xml','w').write(vector(24, 0.165, (8,7,10), ('#FFFFFFFF','#FFFFFFFF'), 'Status-bar icon: the logo in white.'))
open(RES+'ic_launcher_background.xml','w').write('''<?xml version="1.0" encoding="utf-8"?>
<!-- Launcher icon background: plain white, as in the logo. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M0,0h108v108h-108z" />
</vector>
''')
# Store icon 512 and previews
import subprocess
def svg(w, scale, bg, widths, colors, mask=None):
    tx = w/2 - CENTER[0]*scale; ty = w/2 - CENTER[1]*scale
    bw,lw,ow = widths; n,o = colors
    clip = f'<clipPath id="m"><circle cx="{w/2}" cy="{w/2}" r="{w/2}"/></clipPath>' if mask=='circle' else ''
    cp = 'clip-path="url(#m)"' if mask else ''
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{w}" viewBox="0 0 {w} {w}"><defs>{clip}</defs>
<g {cp}><rect width="{w}" height="{w}" fill="{bg}"/>
<g transform="translate({tx},{ty}) scale({scale})" fill="none" stroke-linecap="round" stroke-linejoin="round">
<path d="{BOOK}" stroke="{n}" stroke-width="{bw}"/><path d="{LINES}" stroke="{o}" stroke-width="{lw}"/><path d="{ONE}" stroke="{n}" stroke-width="{ow}"/></g></g></svg>'''
import os; os.makedirs('/home/claude/articleone/docs/logo', exist_ok=True)
open('/home/claude/articleone/docs/logo/articleone-logo.svg','w').write(svg(512, 512/108*0.4*1.35, '#FFFFFF', (4.6,4,7), (NAVY,ORANGE)))
subprocess.run(['rsvg-convert','/home/claude/articleone/docs/logo/articleone-logo.svg','-o','/home/claude/articleone/docs/logo/play-store-icon-512.png'],check=True)
# launcher preview: 108dp canvas at 4x, circle-masked to the visible 72dp
for name, bg, cols, sc in [('prev_launcher.svg','#FFFFFF',(NAVY,ORANGE),0.4)]:
    w=432; open(name,'w').write(svg(w, w/108*sc, bg, (4.6,4,7), cols, 'circle'))
open('prev_notif.svg','w').write(svg(96, 96/24*0.165, '#222222', (8,7,10), ('#FFFFFF','#FFFFFF')))
